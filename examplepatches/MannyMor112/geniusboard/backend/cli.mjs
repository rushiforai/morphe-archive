#!/usr/bin/env node
/**
 * GeniusBoard CLI helper for Termux / Linux.
 *
 * Commands:
 *   start [--port 8765]         Start the local LLM backend server
 *   status [--port 8765]        Check if the backend is running & show provider auth status
 *   login <openai|claude|gemini> Launch the agent CLI login flow
 *   test <text>                 Send a live autocomplete/autocorrect request
 */

import { spawn } from "node:child_process";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const args = process.argv.slice(2);
const cmd = args[0] || "help";

function getFlag(name, fallback) {
  const idx = args.indexOf(name);
  if (idx !== -1 && args[idx + 1]) return args[idx + 1];
  return fallback;
}

const port = getFlag("--port", process.env.GENIUSBOARD_PORT || "8765");
const baseUrl = `http://127.0.0.1:${port}`;

async function main() {
  if (cmd === "start") {
    const child = spawn(process.execPath, [path.join(__dirname, "server.mjs")], {
      stdio: "inherit",
      env: { ...process.env, GENIUSBOARD_PORT: String(port) },
    });
    child.on("exit", (code) => process.exit(code ?? 0));
    return;
  }

  if (cmd === "status") {
    try {
      const res = await fetch(`${baseUrl}/health`);
      const data = await res.json();
      console.log(JSON.stringify(data, null, 2));
    } catch (e) {
      console.error(`Backend not reachable at ${baseUrl}: ${e.message}`);
      process.exit(1);
    }
    return;
  }

  if (cmd === "login") {
    const provider = (args[1] || "").toLowerCase();
    const loginCommands = {
      openai: ["codex", ["login"]],
      claude: ["claude", ["login"]],
      gemini: ["gemini", []],
    };
    const entry = loginCommands[provider];
    if (!entry) {
      console.error("Usage: cli.mjs login <openai|claude|gemini>");
      process.exit(1);
    }
    const [bin, binArgs] = entry;
    console.log(`Launching ${bin} ${binArgs.join(" ")}...`);
    const child = spawn(bin, binArgs, { stdio: "inherit" });
    child.on("error", (err) => {
      console.error(`Failed to launch '${bin}': ${err.message}`);
      process.exit(1);
    });
    child.on("exit", (code) => process.exit(code ?? 0));
    return;
  }

  if (cmd === "test") {
    const provider = getFlag("--provider", "");
    const model = getFlag("--model", "");
    const textParts = args.slice(1).filter((a, i, arr) => {
      if (a === "--provider" || a === "--model" || a === "--port") return false;
      if (i > 0 && ["--provider", "--model", "--port"].includes(arr[i - 1])) return false;
      return true;
    });
    const textBefore = textParts.join(" ") || "I am goign to the stor";
    const res = await fetch(`${baseUrl}/suggest`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        textBefore,
        provider: provider || undefined,
        model: model || undefined,
      }),
    });
    const data = await res.json();
    console.log(JSON.stringify(data, null, 2));
    return;
  }

  console.log(`GeniusBoard CLI
Usage:
  node backend/cli.mjs start [--port 8765]
  node backend/cli.mjs status [--port 8765]
  node backend/cli.mjs login <openai|claude|gemini>
  node backend/cli.mjs test [--provider openai] [--model gpt-6-luna] "<text>"`);
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
