const http = require("node:http");

const PORT = Number(process.env.PORT || 8080);
const OPENAI_API_KEY = process.env.OPENAI_API_KEY;
const MODEL = process.env.OPENAI_MODEL || "gpt-6.2-astra";
const MAX_BODY_BYTES = 1024 * 1024;
const MAX_INPUT_CHARS = 12000;
const WINDOW_MS = 5 * 60 * 1000;
const MAX_REQUESTS_PER_WINDOW = 20;
const requests = new Map();

function send(res, status, data) {
  res.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Cache-Control": "no-store",
    "X-Content-Type-Options": "nosniff"
  });
  res.end(JSON.stringify(data));
}

function allowedByRateLimit(ip) {
  const now = Date.now();
  const old = requests.get(ip) || [];
  const recent = old.filter((time) => now - time < WINDOW_MS);
  if (recent.length >= MAX_REQUESTS_PER_WINDOW) {
    requests.set(ip, recent);
    return false;
  }
  recent.push(now);
  requests.set(ip, recent);
  return true;
}

function readJson(req) {
  return new Promise((resolve, reject) => {
    let size = 0;
    let raw = "";
    req.on("data", (chunk) => {
      size += chunk.length;
      if (size > MAX_BODY_BYTES) {
        reject(new Error("BODY_TOO_LARGE"));
        req.destroy();
        return;
      }
      raw += chunk.toString("utf8");
    });
    req.on("end", () => {
      try {
        resolve(JSON.parse(raw || "{}"));
      } catch {
        reject(new Error("INVALID_JSON"));
      }
    });
    req.on("error", reject);
  });
}

const server = http.createServer(async (req, res) => {
  if (req.method === "GET" && req.url === "/health") {
    return send(res, 200, { ok: true, service: "XXX AI backend" });
  }

  if (req.method !== "POST" || req.url !== "/api/chat") {
    return send(res, 404, { error: "Not found" });
  }

  if (!OPENAI_API_KEY) {
    return send(res, 503, { error: "Server AI belum dikonfigurasi." });
  }

  const ip = req.socket.remoteAddress || "unknown";
  if (!allowedByRateLimit(ip)) {
    return send(res, 429, { error: "Terlalu banyak permintaan. Coba lagi beberapa menit." });
  }

  try {
    const body = await readJson(req);
    const message = typeof body.message === "string" ? body.message.trim() : "";
    if (!message) return send(res, 400, { error: "Pesan tidak boleh kosong." });
    if (message.length > MAX_INPUT_CHARS) {
      return send(res, 413, { error: "Pesan terlalu panjang." });
    }

    const upstream = await fetch("https://api.openai.com/v1/responses", {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${OPENAI_API_KEY}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model: MODEL,
        store: false,
        instructions: "Kamu adalah XXX AI, asisten yang ramah, jelas, dan membantu. Jawab dalam bahasa yang digunakan pengguna. Jika tidak yakin, katakan dengan jujur.",
        input: message,
        max_output_tokens: 1200
      }),
      signal: AbortSignal.timeout(60000)
    });

    const result = await upstream.json().catch(() => ({}));
    if (!upstream.ok) {
      console.error("OpenAI request failed:", upstream.status, result.error?.type || "unknown");
      return send(res, 502, { error: "Layanan AI sedang bermasalah. Coba lagi nanti." });
    }

    const answer = typeof result.output_text === "string" ? result.output_text.trim() : "";
    if (!answer) return send(res, 502, { error: "AI belum mengirim jawaban. Coba lagi." });
    return send(res, 200, { answer });
  } catch (error) {
    if (error.message === "BODY_TOO_LARGE") {
      return send(res, 413, { error: "Ukuran permintaan terlalu besar." });
    }
    if (error.message === "INVALID_JSON") {
      return send(res, 400, { error: "Format permintaan tidak valid." });
    }
    console.error("Backend error:", error.name || "Error");
    return send(res, 500, { error: "Terjadi kesalahan pada server." });
  }
});

server.listen(PORT, "0.0.0.0", () => {
  console.log(`XXX AI backend listening on port ${PORT}`);
});
