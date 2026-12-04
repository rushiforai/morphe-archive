import http from "node:http";
import fs from "node:fs";
import path from "node:path";

const PORT = Number(process.env.PORT || 3000);
const HOST = "0.0.0.0";
const ROOT = process.cwd();

function escapeHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function readJsonSafe(filename, fallback) {
  try {
    return JSON.parse(fs.readFileSync(path.join(ROOT, filename), "utf8"));
  } catch {
    return fallback;
  }
}

function renderHtml() {
  const bundle = readJsonSafe("patches-bundle.json", {});
  const patches = readJsonSafe("patches-list.json", []);
  const version = escapeHtml(bundle.version || "dev");
  const description = escapeHtml(
    bundle.description || "Standalone Morphe patch bundle for YouTube Music, YouTube, and Instagram."
  );

  const items = Array.isArray(patches)
    ? patches
        .map((p) => {
          const name = escapeHtml(p?.name || "Patch");
          const desc = escapeHtml(p?.description || "");
          return `<li><strong>${name}</strong>${desc ? `<span>${desc}</span>` : ""}</li>`;
        })
        .join("")
    : "";

  return `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>M3-Redesign — Morphe Patch Bundle</title>
  <style>
    :root { color-scheme: dark; }
    body {
      margin: 0;
      font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      background: #0e1013;
      color: #e8eaed;
      padding: 32px 20px;
      line-height: 1.5;
    }
    main { max-width: 720px; margin: 0 auto; }
    h1 { margin: 0 0 6px; font-size: 1.75rem; font-weight: 700; }
    .meta { color: #9aa0a6; font-size: 0.92rem; margin-bottom: 24px; }
    ul { list-style: none; padding: 0; margin: 0; display: grid; gap: 12px; }
    li {
      background: #171a1f;
      border: 1px solid #262b33;
      border-radius: 12px;
      padding: 14px 16px;
    }
    li strong { display: block; font-size: 1rem; margin-bottom: 4px; color: #f1f3f4; }
    li span { display: block; font-size: 0.88rem; color: #bdc1c6; }
  </style>
</head>
<body>
  <main>
    <h1>M3-Redesign</h1>
    <p class="meta">Morphe Android patch bundle (v${version}) — ${description}</p>
    ${items ? `<ul>${items}</ul>` : "<p class=\"meta\">Ready to build via GitHub Actions or scripts/build-local.sh.</p>"}
  </main>
</body>
</html>`;
}

const server = http.createServer((req, res) => {
  if (req.url === "/healthz") {
    res.writeHead(200, { "Content-Type": "text/plain; charset=utf-8" });
    res.end("ok");
    return;
  }
  const html = renderHtml();
  res.writeHead(200, {
    "Content-Type": "text/html; charset=utf-8",
    "Cache-Control": "no-store"
  });
  res.end(html);
});

server.listen(PORT, HOST, () => {
  console.log(`M3-Redesign preview server listening on http://${HOST}:${PORT}`);
});

for (const sig of ["SIGINT", "SIGTERM"]) {
  process.on(sig, () => {
    server.close(() => process.exit(0));
  });
}
