import { existsSync, mkdirSync, readFileSync, readdirSync, writeFileSync } from "node:fs";
import { join, resolve } from "node:path";

import { callChatText } from "./llm-client.mjs";

const INPUT_ROOT = resolve(process.env.QA_ARTIFACTS_DIR ?? "e2e-cloud/out");
const OUT_DIR = resolve(process.env.TRIAGE_OUT_DIR ?? join(INPUT_ROOT, "triaged"));
mkdirSync(OUT_DIR, { recursive: true });

function readJsonIfExists(path) {
  if (!existsSync(path)) return null;
  try {
    return JSON.parse(readFileSync(path, "utf8"));
  } catch (err) {
    return { _parseError: String(err), _path: path };
  }
}

function findFiles(dir, targetName) {
  const found = [];
  if (!existsSync(dir)) return found;
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, entry.name);
    if (entry.isDirectory()) found.push(...findFiles(p, targetName));
    else if (entry.name === targetName) found.push(p);
  }
  return found;
}

function isFalsePositive(finding) {
  const text = `${finding.title || ""} ${finding.details || ""}`.toLowerCase();
  // Headless browser clipboard writeText denial when page handles fallback cleanly ("Copy manually")
  if (text.includes("clipboard") && text.includes("copy manually")) {
    return "Graceful headless clipboard fallback observed (UI updates to 'Copy manually')";
  }
  // External font CDN failures in isolated/throttled test runs
  if (text.includes("fonts.googleapis.com") || text.includes("fonts.gstatic.com")) {
    return "External Google Fonts CDN request does not break functionality";
  }
  return null;
}

function collectPlaywrightReplaySummary(reportJsonPath) {
  const data = readJsonIfExists(reportJsonPath);
  if (!data || data._parseError) {
    return { available: false, passed: 0, failed: 0, specs: [], error: data?._parseError || "missing" };
  }
  const specs = [];
  function walk(suite) {
    for (const s of suite.specs || []) {
      for (const t of s.tests || []) {
        const last = (t.results || [])[t.results.length - 1];
        specs.push({
          title: s.title,
          file: s.file,
          project: t.projectName,
          status: last?.status || t.status || "unknown",
          errors: (last?.errors || []).map((e) => (e.message || "").replace(/\u001b\[[0-9;]*m/g, "").split("\n").slice(0, 4).join(" ")),
        });
      }
    }
    for (const child of suite.suites || []) walk(child);
  }
  for (const s of data.suites || []) walk(s);
  const passed = specs.filter((x) => x.status === "passed").length;
  const failed = specs.filter((x) => x.status !== "passed" && x.status !== "skipped").length;
  return { available: true, passed, failed, specs };
}

async function judgeWithOptionalLlm(findings) {
  if (findings.length === 0) return { usedLlm: false, provider: "none", model: null, notes: null };
  const compact = findings.slice(0, 20).map((f) => ({
    surface: f.surface,
    severity: f.severity,
    title: String(f.title || "").slice(0, 120),
    details: String(f.details || "").slice(0, 180),
  }));
  return await callChatText({
    systemPrompt:
      "You are a senior QA Judge reviewing triaged findings from autonomous end-user tests. Write 3-5 concise bullet points summarizing root themes across web UX/a11y, relay cross-surface parity, and CLI consumer journeys.",
    userText: JSON.stringify(compact),
    maxTokens: 400,
  });
}

async function main() {
  const rawFindings = [];
  const surfaceSummaries = {};

  // 1. Web Persona Replay (pierridotite/web-agent-testers)
  const replayFiles = findFiles(INPUT_ROOT, "report.json").filter((p) => !p.includes("relay") && !p.includes("morphe"));
  if (replayFiles.length > 0) {
    const replay = collectPlaywrightReplaySummary(replayFiles[0]);
    surfaceSummaries.webPersonaReplay = replay;
    for (const s of replay.specs) {
      if (s.status !== "passed" && s.status !== "skipped") {
        rawFindings.push({
          surface: "web-persona-replay",
          severity: "high",
          category: "end-user-journey",
          title: `[${s.project}] ${s.title}`,
          details: s.errors.join(" | ") || "Persona replay assertion failed",
        });
      }
    }
  } else {
    surfaceSummaries.webPersonaReplay = { available: false };
  }

  // 2. Web Autonomous Agent + Axe-core + Experience Probes
  const webAgentFiles = findFiles(INPUT_ROOT, "results.json");
  if (webAgentFiles.length > 0) {
    const webAgent = readJsonIfExists(webAgentFiles[0]);
    const personas = webAgent?.personas || [];
    surfaceSummaries.webAutonomousAgent = {
      available: true,
      baseUrl: webAgent?.baseUrl,
      runMode: webAgent?.runMode,
      llmProvider: webAgent?.llmProvider || "unknown",
      llmModel: webAgent?.llmModel || null,
      personasCount: personas.length,
      totalTurnsExecuted: personas.reduce((acc, p) => acc + (p.turnsExecuted || 0), 0),
      llmStatuses: personas.map((p) => `${p.persona}:${p.llmStatus}(${p.turnsExecuted || 0}t)`),
    };
    for (const p of personas) {
      if (p.llmStatus !== "ok" && p.llmStatus !== "disabled") {
        rawFindings.push({
          surface: "web-autonomous-agent",
          severity: "medium",
          category: "llm-runner",
          title: `[${p.persona}] LLM explorer status: ${p.llmStatus}`,
          details: p.confusionReason || "LLM endpoint unavailable during exploration",
        });
      } else if (p.llmStatus === "ok" && !p.goalCompleted) {
        rawFindings.push({
          surface: "web-autonomous-agent",
          severity: p.llmProvider === "ollama" ? "medium" : "high",
          category: "ux-confusion",
          title: `[${p.persona}] Agent could not complete end-user goal`,
          details: p.confusionReason || "Goal remained incomplete after exploration turns",
        });
      }
      for (const f of p.findings || []) {
        rawFindings.push({
          surface: "web-autonomous-agent",
          persona: p.persona,
          ...f,
        });
      }
    }
  } else {
    surfaceSummaries.webAutonomousAgent = { available: false };
  }

  // 3. Relay Cross-Surface Parity (Cloudflare Worker vs AWS Lambda vs Deno Deploy)
  const relayFile = findFiles(INPUT_ROOT, "relay-report.json")[0];
  if (relayFile) {
    const relay = readJsonIfExists(relayFile);
    surfaceSummaries.relayCrossSurfaceParity = {
      available: true,
      totalScenarios: relay?.totalScenarios || 0,
      passedScenarios: relay?.passedScenarios || 0,
      failedScenarios: relay?.failedScenarios || 0,
    };
    for (const f of relay?.findings || []) {
      rawFindings.push({
        surface: "relay-cross-surface",
        ...f,
      });
    }
  } else {
    surfaceSummaries.relayCrossSurfaceParity = { available: false };
  }

  // 4. Morphe Bundle & CLI Consumer Journey
  const morpheFile = findFiles(INPUT_ROOT, "morphe-report.json")[0];
  if (morpheFile) {
    const morphe = readJsonIfExists(morpheFile);
    surfaceSummaries.morpheCliConsumer = {
      available: true,
      totalChecks: morphe?.totalChecks || 0,
      passedChecks: morphe?.passedChecks || 0,
      failedChecks: morphe?.failedChecks || 0,
    };
    for (const f of morphe?.findings || []) {
      rawFindings.push({
        surface: "morphe-cli-consumer",
        ...f,
      });
    }
  } else {
    surfaceSummaries.morpheCliConsumer = { available: false };
  }

  // Deduplicate & triage into High-Confidence Product Bugs / UX Friction / False Positives
  const deduped = new Map();
  for (const f of rawFindings) {
    const key = `${f.surface}|${f.title}`;
    if (!deduped.has(key)) deduped.set(key, f);
  }

  const highConfidenceBugs = [];
  const mediumFriction = [];
  const falsePositives = [];

  for (const f of deduped.values()) {
    const fpReason = isFalsePositive(f);
    if (fpReason) {
      falsePositives.push({ ...f, dismissedReason: fpReason });
    } else if (f.severity === "high" || f.severity === "critical") {
      highConfidenceBugs.push(f);
    } else {
      mediumFriction.push(f);
    }
  }

  const judgeNotes = await judgeWithOptionalLlm([...highConfidenceBugs, ...mediumFriction]);

  const missingSurfaces = Object.entries(surfaceSummaries)
    .filter(([, v]) => !v.available)
    .map(([k]) => k);

  const passedGate = highConfidenceBugs.length === 0 && missingSurfaces.length === 0;

  const lines = [
    `## Cloud End-User Agent QA Report — ${passedGate ? "PASSED" : "BLOCKING FINDINGS DETECTED"}`,
    "",
    "| Surface | Coverage & Outcome | Status |",
    "|---|---|---|",
    `| Web Persona Replay (Chromium, WebKit, Firefox) | ${surfaceSummaries.webPersonaReplay.available ? `${surfaceSummaries.webPersonaReplay.passed} passed / ${surfaceSummaries.webPersonaReplay.failed} failed` : "missing report"} | ${surfaceSummaries.webPersonaReplay.available && surfaceSummaries.webPersonaReplay.failed === 0 ? "PASS" : "FAIL"} |`,
    `| Web Autonomous Agent & WCAG 2.1 AA | ${surfaceSummaries.webAutonomousAgent.available ? `${surfaceSummaries.webAutonomousAgent.personasCount} personas (${surfaceSummaries.webAutonomousAgent.llmStatuses.join(", ")})` : "missing report"} | ${surfaceSummaries.webAutonomousAgent.available ? (highConfidenceBugs.some((b) => b.surface === "web-autonomous-agent") ? "FINDINGS" : "PASS") : "FAIL"} |`,
    `| Withheld Relay 3-Runtime Parity (CF Worker / Lambda / Deno) | ${surfaceSummaries.relayCrossSurfaceParity.available ? `${surfaceSummaries.relayCrossSurfaceParity.passedScenarios}/${surfaceSummaries.relayCrossSurfaceParity.totalScenarios} scenarios aligned` : "missing report"} | ${surfaceSummaries.relayCrossSurfaceParity.available && surfaceSummaries.relayCrossSurfaceParity.failedScenarios === 0 ? "PASS" : "FAIL"} |`,
    `| Morphe Bundle & CLI Consumer Journey | ${surfaceSummaries.morpheCliConsumer.available ? `${surfaceSummaries.morpheCliConsumer.passedChecks}/${surfaceSummaries.morpheCliConsumer.totalChecks} checks passed` : "missing report"} | ${surfaceSummaries.morpheCliConsumer.available && surfaceSummaries.morpheCliConsumer.failedChecks === 0 ? "PASS" : "FAIL"} |`,
    "",
  ];

  if (highConfidenceBugs.length > 0) {
    lines.push(`### High-Confidence Product / Experience Bugs (${highConfidenceBugs.length})`, "");
    for (const b of highConfidenceBugs) {
      lines.push(`- **[${b.surface}] ${b.title}** — ${b.details}`);
    }
    lines.push("");
  }

  if (mediumFriction.length > 0) {
    lines.push(`### Medium UX / Accessibility Friction (${mediumFriction.length})`, "");
    for (const m of mediumFriction) {
      lines.push(`- **[${m.surface}] ${m.title}** — ${m.details}`);
    }
    lines.push("");
  }

  if (falsePositives.length > 0) {
    lines.push(`### Dismissed False Positives (${falsePositives.length})`, "");
    for (const fp of falsePositives) {
      lines.push(`- ~~${fp.title}~~ — *${fp.dismissedReason}*`);
    }
    lines.push("");
  }

  if (judgeNotes.notes) {
    const label = judgeNotes.usedLlm ? ` (${judgeNotes.provider}/${judgeNotes.model})` : "";
    lines.push(`### Judge Summary${label}`, "", judgeNotes.notes, "");
  }

  if (missingSurfaces.length > 0) {
    lines.push(`### Missing Surface Reports`, "", `- Missing: ${missingSurfaces.join(", ")}`, "");
  }

  const reportJson = {
    generatedAt: new Date().toISOString(),
    passedGate,
    missingSurfaces,
    surfaceSummaries,
    highConfidenceBugs,
    mediumFriction,
    falsePositives,
    judgeNotes,
  };
  const markdown = lines.join("\n");

  writeFileSync(join(OUT_DIR, "triaged-report.json"), JSON.stringify(reportJson, null, 2));
  writeFileSync(join(OUT_DIR, "triaged-report.md"), markdown);
  if (process.env.GITHUB_STEP_SUMMARY) {
    writeFileSync(process.env.GITHUB_STEP_SUMMARY, markdown + "\n", { flag: "a" });
  }

  console.log(markdown);
  if (!passedGate) {
    process.exitCode = 1;
  }
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
