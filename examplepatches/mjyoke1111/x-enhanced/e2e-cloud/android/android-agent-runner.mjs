// Cloud Android Emulator Agent Runner using callstack/agent-device + adb + optional LLM vision loop.
// Executes ONLY inside GitHub Actions KVM emulator runners when a stock X APK/APKM is provided via secrets.
import { spawn, spawnSync } from "node:child_process";
import { mkdirSync, readFileSync, writeFileSync, appendFileSync } from "node:fs";
import { join, resolve } from "node:path";
import { callChatJson } from "../agents/llm-client.mjs";

const PKG = process.env.ANDROID_PKG || "com.twitter.android.xenhanced";
const SETTINGS_ACTIVITY = process.env.ANDROID_SETTINGS_ACTIVITY || "app.morphe.extension.newx.settings.NewXSettingsActivity";
const PERSONA = process.env.ANDROID_PERSONA || "pixel7-en-dark";
const OUT_DIR = resolve(process.env.OUT_DIR ?? `e2e-cloud/out/android/${PERSONA}`);
mkdirSync(OUT_DIR, { recursive: true });

function adb(args, check = true) {
  const res = spawnSync("adb", args, { encoding: "utf8", timeout: 45_000 });
  if (check && res.status !== 0) {
    throw new Error(`adb ${args.join(" ")} failed (${res.status}): ${res.stderr || res.stdout}`);
  }
  return res;
}

function runAgentDevice(args) {
  const res = spawnSync("npx", ["--yes", "agent-device", ...args], {
    encoding: "utf8",
    timeout: 45_000,
  });
  return {
    ok: res.status === 0,
    stdout: res.stdout || "",
    stderr: res.stderr || "",
  };
}

function configurePersona(personaId) {
  if (personaId.includes("small-phone")) {
    adb(["shell", "wm", "size", "720x1280"], false);
    adb(["shell", "wm", "density", "320"], false);
    adb(["shell", "settings", "put", "system", "font_scale", "1.5"], false);
  } else if (personaId.includes("tablet")) {
    adb(["shell", "wm", "size", "1600x2560"], false);
    adb(["shell", "wm", "density", "320"], false);
    adb(["shell", "settings", "put", "system", "font_scale", "1.0"], false);
  } else {
    adb(["shell", "wm", "size", "reset"], false);
    adb(["shell", "wm", "density", "reset"], false);
    adb(["shell", "settings", "put", "system", "font_scale", "1.0"], false);
  }
  if (personaId.includes("dark")) {
    adb(["shell", "cmd", "uimode", "night", "yes"], false);
  } else if (personaId.includes("light")) {
    adb(["shell", "cmd", "uimode", "night", "no"], false);
  }
}

async function callAndroidLlm(goal, snapshotText, pngBase64) {
  const res = await callChatJson({
    systemPrompt:
      'You are an Android QA tester using agent-device. Reply with JSON: {"action": "press"|"back"|"scroll_down"|"finish", "ref": string|null, "goal_completed": boolean, "findings": [{"severity": "high"|"medium", "title": string, "details": string}]}.',
    userText: `Goal: ${goal}\nAccessibility snapshot:\n${snapshotText.slice(0, 6000)}`,
    imageBase64Jpeg: pngBase64 || null,
    maxTokens: 450,
  });
  return res.status === "ok" ? res.data : { error: res.error || res.status };
}

async function main() {
  const findings = [];
  const logPath = join(OUT_DIR, "action-log.jsonl");
  writeFileSync(logPath, "");
  const log = (o) => appendFileSync(logPath, JSON.stringify({ ts: new Date().toISOString(), ...o }) + "\n");

  configurePersona(PERSONA);
  adb(["logcat", "-c"], false);

  const recProc = spawn("adb", ["shell", "screenrecord", "--time-limit", "120", "/sdcard/qa-run.mp4"], {
    stdio: "ignore",
  });

  try {
    // 1. Cold-launch X Enhanced main app
    adb(["shell", "am", "force-stop", PKG], false);
    const openRes = runAgentDevice(["open", PKG, "--platform", "android"]);
    log({ step: "open_app", openRes });
    await new Promise((r) => setTimeout(r, 8000));

    const pidRes = adb(["shell", "pidof", PKG], false);
    const pid = (pidRes.stdout || "").trim();
    if (!pid) {
      findings.push({
        severity: "high",
        category: "android-crash",
        title: `Patched app ${PKG} died within 8s of cold launch`,
        details: "pidof returned empty after launch",
      });
    }

    // 2. Launch NewXSettingsActivity directly to explore Translator / Filter / Appearance / Withheld / Updates without X login wall
    adb(["shell", "am", "start", "-n", `${PKG}/${SETTINGS_ACTIVITY}`], false);
    await new Promise((r) => setTimeout(r, 3000));

    for (let turn = 1; turn <= 5; turn++) {
      const snap = runAgentDevice(["snapshot", "--interactive-only", "--platform", "android"]);
      const shotFile = join(OUT_DIR, `step-${turn}.png`);
      runAgentDevice(["screenshot", shotFile]);
      let pngB64 = "";
      try {
        pngB64 = readFileSync(shotFile).toString("base64");
      } catch {
        adb(["exec-out", "screencap", "-p"], false);
      }

      const decision = await callAndroidLlm(
        "Explore X Enhanced Settings (Translation, Bilingual mode, Timeline filter, Privacy, App updates), check layout and labels.",
        snap.stdout,
        pngB64,
      );
      log({ turn, snapshotOk: snap.ok, decision });

      if (!decision || decision.error || decision.action === "finish") {
        if (Array.isArray(decision?.findings)) findings.push(...decision.findings);
        break;
      }
      if (Array.isArray(decision.findings)) findings.push(...decision.findings);
      if (decision.action === "press" && decision.ref) {
        runAgentDevice(["press", decision.ref, "--settle"]);
      } else if (decision.action === "back") {
        adb(["shell", "input", "keyevent", "4"], false);
      } else if (decision.action === "scroll_down") {
        adb(["shell", "input", "swipe", "500", "1400", "500", "400", "300"], false);
      }
      await new Promise((r) => setTimeout(r, 1000));
    }

    // 3. Scan logcat for crashes
    const logcat = adb(["logcat", "-d", "-v", "time"], false).stdout || "";
    writeFileSync(join(OUT_DIR, "logcat.txt"), logcat);
    const fatalLines = logcat
      .split("\n")
      .filter((l) => l.includes("FATAL EXCEPTION") || l.includes("ANR in " + PKG));
    if (fatalLines.length > 0) {
      findings.push({
        severity: "high",
        category: "android-crash",
        title: `Crash / ANR detected in logcat for ${PKG}`,
        details: fatalLines.slice(0, 5).join(" | "),
      });
    }
  } finally {
    recProc.kill("SIGINT");
    await new Promise((r) => setTimeout(r, 2000));
    adb(["pull", "/sdcard/qa-run.mp4", join(OUT_DIR, "recording.mp4")], false);
    adb(["shell", "wm", "size", "reset"], false);
    adb(["shell", "wm", "density", "reset"], false);
  }

  writeFileSync(join(OUT_DIR, "android-report.json"), JSON.stringify({ persona: PERSONA, pkg: PKG, findings }, null, 2));
  if (findings.some((f) => f.severity === "high")) process.exitCode = 1;
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
