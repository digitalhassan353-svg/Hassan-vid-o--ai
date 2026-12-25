import express from "express";
import cors from "cors";
import helmet from "helmet";
import rateLimit from "express-rate-limit";

const app = express();
const port = Number(process.env.PORT || 8080);
const apiKey = process.env.AGNES_API_KEY;
const baseUrl = (process.env.AGNES_BASE_URL || "https://apihub.agnes-ai.com/v1").replace(/\/$/, "");
const textModel = process.env.AGNES_TEXT_MODEL || "agnes-2.5-flash";
const allowedOrigins = (process.env.ALLOWED_ORIGINS || "")
  .split(",")
  .map((value) => value.trim())
  .filter(Boolean);

app.disable("x-powered-by");
app.use(helmet());
app.use(express.json({ limit: "32kb" }));
app.use(cors({
  origin(origin, callback) {
    // Native Android requests normally have no Origin header.
    if (!origin || allowedOrigins.length === 0 || allowedOrigins.includes(origin)) {
      return callback(null, true);
    }
    return callback(new Error("Origin not allowed"));
  }
}));

app.use("/api/", rateLimit({
  windowMs: 60 * 1000,
  limit: 10,
  standardHeaders: "draft-7",
  legacyHeaders: false
}));

app.get("/api/health", (_req, res) => {
  res.json({ ok: true, service: "HASSAN VIDEO AI backend", aiConfigured: Boolean(apiKey) });
});

function cleanText(value, maxLength) {
  return typeof value === "string" ? value.trim().slice(0, maxLength) : "";
}

function extractJson(content) {
  const cleaned = content
    .replace(/^\s*```(?:json)?\s*/i, "")
    .replace(/\s*```\s*$/, "")
    .trim();
  const start = cleaned.indexOf("{");
  const end = cleaned.lastIndexOf("}");
  if (start < 0 || end <= start) throw new Error("The AI response was not valid JSON.");
  return JSON.parse(cleaned.slice(start, end + 1));
}

app.post("/api/projects/outline", async (req, res) => {
  if (!apiKey) {
    return res.status(503).json({ error: "AI service is not configured on the server yet." });
  }

  const topic = cleanText(req.body?.topic, 1200);
  const durationMinutes = Number(req.body?.durationMinutes);
  const language = req.body?.language === "HA" ? "HA" : "FR";

  if (topic.length < 8) {
    return res.status(400).json({ error: "Please provide a topic with at least 8 characters." });
  }
  if (![2, 3].includes(durationMinutes)) {
    return res.status(400).json({ error: "Duration must be 2 or 3 minutes." });
  }

  const languageName = language === "HA" ? "Hausa" : "French";
  const systemPrompt = [
    "You are a professional educational and social-video scriptwriter.",
    "Create a complete, coherent video plan for a 2–3 minute video.",
    "Return only valid JSON. Do not use Markdown or code fences.",
    "Use this exact schema:",
    '{"title":"string","hook":"string","estimatedDurationSeconds":120,"scenes":[{"number":1,"durationSeconds":10,"narration":"string","visualPrompt":"string","onScreenText":"string"}],"closingCallToAction":"string"}',
    "Make scene durations add up to the requested duration in seconds.",
    "Use concise narration suitable for voice-over. Do not invent factual claims.",
    "All user-facing text, narration and on-screen text must be in " + languageName + ".",
    "Visual prompts may be in English for better image-model compatibility."
  ].join(" ");

  try {
    const response = await fetch(baseUrl + "/chat/completions", {
      method: "POST",
      headers: {
        "Authorization": "Bearer " + apiKey,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model: textModel,
        temperature: 0.7,
        messages: [
          { role: "system", content: systemPrompt },
          {
            role: "user",
            content: "Topic: " + topic + "\nDuration: " + durationMinutes +
              " minutes (" + durationMinutes * 60 + " seconds). Language: " + languageName + "."
          }
        ]
      }),
      signal: AbortSignal.timeout(90000)
    });

    if (!response.ok) {
      // Do not return provider response bodies; they may contain sensitive diagnostics.
      const status = response.status;
      return res.status(status === 429 ? 429 : 502).json({
        error: status === 429
          ? "The AI service is temporarily rate-limited. Please try again later."
          : "The AI provider could not complete this request."
      });
    }

    const data = await response.json();
    const content = data?.choices?.[0]?.message?.content;
    if (typeof content !== "string" || !content.trim()) {
      return res.status(502).json({ error: "The AI provider returned an empty response." });
    }

    const outline = extractJson(content);
    if (!Array.isArray(outline.scenes) || outline.scenes.length === 0) {
      return res.status(502).json({ error: "The AI response did not contain a valid scene list." });
    }

    return res.json({
      ok: true,
      language,
      durationMinutes,
      outline
    });
  } catch (_error) {
    return res.status(502).json({ error: "Could not contact the AI service or parse its response." });
  }
});

app.use((error, _req, res, _next) => {
  if (error?.type === "entity.too.large") {
    return res.status(413).json({ error: "Request is too large." });
  }
  return res.status(400).json({ error: "Invalid request." });
});

app.listen(port, "0.0.0.0", () => {
  console.log("HASSAN VIDEO AI backend listening on port " + port);
});
