# HASSAN VIDEO AI — backend starter

This is a server-side starter for the Android application. It is not deployed yet.

## What it does

- `GET /api/health`: confirms the server is running and reports whether an Agnes key is configured (never returns the key).
- `POST /api/projects/outline`: asks Agnes AI to prepare a French or Hausa script and scene plan for a 2- or 3-minute video.

## Required environment variables

- `AGNES_API_KEY`: secret Agnes API key. Set this only in the hosting provider's encrypted environment/secrets settings.
- `AGNES_BASE_URL`: optional; defaults to `https://apihub.agnes-ai.com/v1`.
- `AGNES_TEXT_MODEL`: optional; defaults to `agnes-2.5-flash`.
- `PORT`: optional; defaults to `8080`.
- `ALLOWED_ORIGINS`: optional comma-separated browser origins. Native Android requests do not normally send an Origin header.

Never put the API key in Android code, APK assets, GitHub source, GitHub Actions build variables, screenshots, or chat messages. Do not commit a `.env` file.

## Local development

Requires Node.js 20 or newer.

```sh
cd backend
npm install
AGNES_API_KEY='set-this-only-in-your-private-shell' npm run dev
```

Health check:

```sh
curl http://localhost:8080/api/health
```

Generate an outline:

```sh
curl -X POST http://localhost:8080/api/projects/outline \
  -H 'Content-Type: application/json' \
  -d '{"topic":"Les avantages de l’intelligence artificielle pour les jeunes","durationMinutes":2,"language":"FR"}'
```

## Important before public deployment

This starter is for preparation and local testing only. Before exposing it to multiple users, add real user authentication, per-user quotas, abuse monitoring, and persistent job storage. The current in-memory rate limiter is only a basic safeguard and is not a substitute for authentication or production quota controls.

Video and image generation are not wired yet. This first endpoint creates the script and scene plan. The next backend stages will add image generation, narration, subtitles, video assembly, and asynchronous job status.
