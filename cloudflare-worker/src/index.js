const JSON_HEADERS = {
  "content-type": "application/json; charset=utf-8",
  "cache-control": "no-store"
};

function json(data, status = 200, origin = "*") {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      ...JSON_HEADERS,
      "access-control-allow-origin": origin,
      "access-control-allow-methods": "GET, POST, OPTIONS",
      "access-control-allow-headers": "content-type"
    }
  });
}

function cleanText(value, maxLength) {
  return typeof value === "string" ? value.trim().slice(0, maxLength) : "";
}

function extractJson(content) {
  const cleaned = content.replace(/^\s*```(?:json)?\s*/i, "").replace(/\s*```\s*$/, "").trim();
  const start = cleaned.indexOf("{");
  const end = cleaned.lastIndexOf("}");
  if (start < 0 || end <= start) throw new Error("Invalid JSON from AI provider");
  return JSON.parse(cleaned.slice(start, end + 1));
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") {
      return new Response(null, {
        status: 204,
        headers: {
          "access-control-allow-origin": "*",
          "access-control-allow-methods": "GET, POST, OPTIONS",
          "access-control-allow-headers": "content-type",
          "access-control-max-age": "86400"
        }
      });
    }

    if (url.pathname === "/api/health" && request.method === "GET") {
      return json({
        ok: true,
        service: "HASSAN VIDEO AI backend",
        aiConfigured: Boolean(env.AGNES_API_KEY)
      });
    }

    if (url.pathname !== "/api/projects/outline" || request.method !== "POST") {
      return json({ error: "Route not found." }, 404);
    }

    if (!env.AGNES_API_KEY) {
      return json({ error: "AI service is not configured on the server yet." }, 503);
    }

    const contentLength = Number(request.headers.get("content-length") || 0);
    if (contentLength > 8192) return json({ error: "Request is too large." }, 413);

    let body;
    try {
      body = await request.json();
    } catch {
      return json({ error: "Invalid JSON request." }, 400);
    }

    const topic = cleanText(body?.topic, 1200);
    const durationMinutes = Number(body?.durationMinutes);
    const language = body?.language === "HA" ? "HA" : "FR";

    if (topic.length < 8) return json({ error: "Please provide a topic with at least 8 characters." }, 400);
    if (![2, 3].includes(durationMinutes)) return json({ error: "Duration must be 2 or 3 minutes." }, 400);

    const languageName = language === "HA" ? "Hausa" : "French";
    const baseUrl = (env.AGNES_BASE_URL || "https://apihub.agnes-ai.com/v1").replace(/\/$/, "");
    const model = env.AGNES_TEXT_MODEL || "agnes-2.5-flash";
    const systemPrompt = [
      "You are a professional educational and social-video scriptwriter.",
      "Create a complete, coherent video plan for a 2–3 minute video.",
      "Return only valid JSON. Do not use Markdown or code fences.",
      'Use this exact schema: {"title":"string","hook":"string","estimatedDurationSeconds":120,"scenes":[{"number":1,"durationSeconds":10,"narration":"string","visualPrompt":"string","onScreenText":"string"}],"closingCallToAction":"string"}',
      "Make scene durations add up to the requested duration in seconds.",
      "Use concise narration suitable for voice-over. Do not invent factual claims.",
      "All user-facing text, narration and on-screen text must be in " + languageName + ".",
      "Visual prompts may be in English for better image-model compatibility."
    ].join(" ");

    try {
      const upstream = await fetch(baseUrl + "/chat/completions", {
        method: "POST",
        headers: {
          "authorization": "Bearer " + env.AGNES_API_KEY,
          "content-type": "application/json"
        },
        body: JSON.stringify({
          model,
          temperature: 0.7,
          messages: [
            { role: "system", content: systemPrompt },
            { role: "user", content: "Topic: " + topic + "\nDuration: " + durationMinutes +
              " minutes (" + durationMinutes * 60 + " seconds). Language: " + languageName + "." }
          ]
        }),
        signal: AbortSignal.timeout(90000)
      });

      if (!upstream.ok) {
        return json({
          error: upstream.status === 429
            ? "The AI service is temporarily rate-limited. Please try again later."
            : "The AI provider could not complete this request."
        }, upstream.status === 429 ? 429 : 502);
      }

      const data = await upstream.json();
      const content = data?.choices?.[0]?.message?.content;
      if (typeof content !== "string" || !content.trim()) {
        return json({ error: "The AI provider returned an empty response." }, 502);
      }

      const outline = extractJson(content);
      if (!Array.isArray(outline.scenes) || outline.scenes.length === 0) {
        return json({ error: "The AI response did not contain a valid scene list." }, 502);
      }

      const totalSeconds = outline.scenes.reduce((sum, scene) => sum + Number(scene.durationSeconds || 0), 0);
      if (totalSeconds !== durationMinutes * 60) {
        return json({ error: "The AI returned a scene plan with an incorrect duration. Please try again." }, 502);
      }

      return json({ ok: true, outline });
    } catch {
      return json({ error: "The AI service could not be reached or returned an invalid response." }, 502);
    }
  }
};
