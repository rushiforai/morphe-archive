import { spawnSync } from "node:child_process";
import { existsSync, mkdirSync, readFileSync, readdirSync, statSync, writeFileSync } from "node:fs";
import { join, resolve } from "node:path";

const REPO_ROOT = resolve(".");
const OUT_DIR = resolve(process.env.OUT_DIR ?? "e2e-cloud/out/morphe");
const CLI_JAR = resolve(process.env.MORPHE_CLI_JAR ?? "work/morphe-cli.jar");
mkdirSync(OUT_DIR, { recursive: true });

function findMpp() {
  if (process.env.MPP_PATH && existsSync(process.env.MPP_PATH)) return resolve(process.env.MPP_PATH);
  const libsDir = join(REPO_ROOT, "patches/build/libs");
  if (!existsSync(libsDir)) return null;
  const candidates = readdirSync(libsDir)
    .filter((f) => f.endsWith(".mpp") && !f.includes("-sources") && !f.includes("-javadoc"))
    .sort((a, b) => statSync(join(libsDir, b)).mtimeMs - statSync(join(libsDir, a)).mtimeMs);
  return candidates[0] ? join(libsDir, candidates[0]) : null;
}

function runCmd(cmd, args, extraEnv = {}) {
  const proc = spawnSync(cmd, args, {
    cwd: REPO_ROOT,
    env: { ...process.env, ...extraEnv },
    encoding: "utf8",
    timeout: 60_000,
  });
  return {
    cmd: [cmd, ...args],
    status: proc.status,
    stdout: proc.stdout || "",
    stderr: proc.stderr || "",
    error: proc.error ? String(proc.error) : null,
  };
}

const checks = [];
const findings = [];
const transcripts = [];

const mppPath = findMpp();
if (!mppPath) {
  findings.push({
    severity: "high",
    category: "build-artifact",
    title: "Built .mpp patch bundle not found under patches/build/libs/",
    details: "Expected ./gradlew :patches:buildAndroid to produce patches-*.mpp",
  });
}

// 1. Metadata & cross-surface documentation consistency
const patchesList = JSON.parse(readFileSync(join(REPO_ROOT, "patches-list.json"), "utf8"));
const patchesBundle = JSON.parse(readFileSync(join(REPO_ROOT, "patches-bundle.json"), "utf8"));
const readme = readFileSync(join(REPO_ROOT, "README.md"), "utf8");
const patchesMd = readFileSync(join(REPO_ROOT, "PATCHES.md"), "utf8");
const siteHtml = readFileSync(join(REPO_ROOT, "docs/site/index.html"), "utf8");

const catalogPatches = patchesList.patches || [];
const patchCount = catalogPatches.length;
const hasGPhotos = catalogPatches.every((p) =>
  (p.compatiblePackages || []).some((k) => k.packageName === "com.google.android.apps.photos")
);

checks.push({
  name: "patches_list_non_empty",
  ok: patchCount >= 22 && hasGPhotos,
  detail: `patches-list.json contains ${patchCount} patches (version ${patchesList.version}), all targeting Google Photos=${hasGPhotos}`,
});
if (patchCount < 22 || !hasGPhotos) {
  findings.push({
    severity: "high",
    category: "catalog",
    title: `patches-list.json count (${patchCount}) or target check failed`,
    details: `version=${patchesList.version} hasGPhotos=${hasGPhotos}`,
  });
}

const extractDeeplinks = (text) =>
  Array.from(new Set((text.replace(/&amp;/g, "&").match(/https:\/\/morphe\.software\/add-source\?[^\s"'<>)]+/g) || [])));
const readmeLinks = extractDeeplinks(readme);
const siteLinks = extractDeeplinks(siteHtml);
const allLinks = Array.from(new Set([...readmeLinks, ...siteLinks]));
const linksMatchExactly = readmeLinks.length > 0 && siteLinks.length > 0 && allLinks.length === 1;

checks.push({
  name: "add_source_deeplink_consistent",
  ok: linksMatchExactly,
  detail: `README=${JSON.stringify(readmeLinks)} | site=${JSON.stringify(siteLinks)}`,
});
if (!linksMatchExactly) {
  findings.push({
    severity: "high",
    category: "docs-parity",
    title: "Morphe add-source deep link inconsistent across README.md and Pages site",
    details: `README=${JSON.stringify(readmeLinks)} vs docs/site/index.html=${JSON.stringify(siteLinks)}`,
  });
}

const countDrift = [];
if (!readme.includes(`${patchCount}`)) countDrift.push("README.md");
if (!patchesMd.includes(`${patchCount}`)) countDrift.push("PATCHES.md");
if (!siteHtml.includes(`${patchCount}`)) countDrift.push("docs/site/index.html");
checks.push({
  name: "patch_count_consistent_across_surfaces",
  ok: countDrift.length === 0,
  detail: countDrift.length ? `missing ${patchCount} in ${countDrift.join(", ")}` : `all docs match ${patchCount}`,
});
if (countDrift.length > 0) {
  findings.push({
    severity: "medium",
    category: "docs-parity",
    title: "Patch count documentation drift across surfaces",
    details: checks[checks.length - 1].detail,
  });
}

// 2. Live download URL check
try {
  const head = await fetch(patchesBundle.download_url, { method: "HEAD", redirect: "follow", signal: AbortSignal.timeout(20_000) });
  checks.push({
    name: "latest_release_download_reachable",
    ok: head.ok,
    detail: `HEAD ${patchesBundle.download_url} -> ${head.status}`,
  });
  if (!head.ok) {
    findings.push({
      severity: "high",
      category: "release-distribution",
      title: `patches-bundle.json download_url returned HTTP ${head.status}`,
      details: patchesBundle.download_url,
    });
  }
} catch (err) {
  checks.push({ name: "latest_release_download_reachable", ok: false, detail: String(err) });
  findings.push({
    severity: "high",
    category: "release-distribution",
    title: "patches-bundle.json download_url unreachable",
    details: `${patchesBundle.download_url}: ${String(err)}`,
  });
}

// 3. Real Morphe CLI consumer journeys
if (existsSync(CLI_JAR)) {
  const helpRes = runCmd("java", ["-jar", CLI_JAR, "--help"]);
  transcripts.push(helpRes);
  checks.push({
    name: "morphe_cli_help",
    ok: helpRes.status === 0 && (helpRes.stdout + helpRes.stderr).toLowerCase().includes("patch"),
    detail: `exit=${helpRes.status}`,
  });

  if (mppPath) {
    let listRes = runCmd("java", ["-jar", CLI_JAR, "list-patches", "--patches", mppPath]);
    if (listRes.status !== 0 && (listRes.stderr + listRes.stdout).includes("Unmatched")) {
      listRes = runCmd("java", ["-jar", CLI_JAR, "list-patches", "-p", mppPath]);
    }
    if (listRes.status !== 0 && (listRes.stderr + listRes.stdout).includes("Unmatched")) {
      listRes = runCmd("java", ["-jar", CLI_JAR, "list", mppPath]);
    }
    transcripts.push(listRes);
    const combinedList = listRes.stdout + "\n" + listRes.stderr;
    const gphotosListed = combinedList.includes("Spoof features") || combinedList.includes("Full-Speed Background Network");
    const listOk = listRes.status === 0 && gphotosListed;
    checks.push({
      name: "morphe_cli_list_patches_on_built_bundle",
      ok: listOk,
      detail: `args=${JSON.stringify(listRes.cmd)} exit=${listRes.status} matchedGPhotos=${gphotosListed}`,
    });
    if (!listOk) {
      findings.push({
        severity: "high",
        category: "cli-journey",
        title: "Morphe CLI could not list GPhotos patches from built .mpp bundle",
        details: `exit=${listRes.status}, output=${combinedList.slice(0, 400)}`,
      });
    }

    const missingApkRes = runCmd("java", ["-jar", CLI_JAR, "patch", "-p", mppPath, "/tmp/nonexistent-stock-photos.apk"]);
    transcripts.push(missingApkRes);
    const errorMsg = (missingApkRes.stdout + "\n" + missingApkRes.stderr).trim();
    const errHandledCleanly = missingApkRes.status !== 0 && errorMsg.length > 0;
    checks.push({
      name: "morphe_cli_missing_apk_error_recovery",
      ok: errHandledCleanly,
      detail: `exit=${missingApkRes.status}, msg=${errorMsg.slice(0, 140)}`,
    });
    if (!errHandledCleanly) {
      findings.push({
        severity: "high",
        category: "cli-error-handling",
        title: "Morphe CLI silently succeeded or gave blank error for missing APK",
        details: `exit=${missingApkRes.status}`,
      });
    }
  }
} else {
  checks.push({ name: "morphe_cli_present", ok: false, detail: `CLI jar missing at ${CLI_JAR}` });
  findings.push({
    severity: "high",
    category: "ci-harness",
    title: "morphe-cli.jar missing in CI job",
    details: CLI_JAR,
  });
}

// 4. Helper CLI script validation (verify-bindings.sh, align-toolkit.sh, colab_e2e.py)
const syntaxVerify = runCmd("bash", ["-n", "scripts/verify-bindings.sh"]);
const syntaxAlign = runCmd("bash", ["-n", "scripts/align-toolkit.sh"]);
const syntaxColab = runCmd("python3", ["-m", "py_compile", "scripts/e2e/colab_e2e.py"]);
transcripts.push(syntaxVerify, syntaxAlign, syntaxColab);
checks.push({
  name: "helper_scripts_syntax",
  ok: syntaxVerify.status === 0 && syntaxAlign.status === 0 && syntaxColab.status === 0,
  detail: `verify-bindings=${syntaxVerify.status}, align-toolkit=${syntaxAlign.status}, colab_e2e=${syntaxColab.status}`,
});

const missingCliVerify = runCmd("bash", ["scripts/verify-bindings.sh"], { MORPHE_CLI: "/nonexistent/morphe-cli" });
transcripts.push(missingCliVerify);
const verifyErrTxt = (missingCliVerify.stdout + missingCliVerify.stderr).trim();
const verifyErrOk = missingCliVerify.status !== 0 && verifyErrTxt.includes("morphe-cli not found");
checks.push({
  name: "verify_bindings_missing_cli_error",
  ok: verifyErrOk,
  detail: `exit=${missingCliVerify.status}, msg=${verifyErrTxt.slice(0, 120)}`,
});

const missingApkAlign = runCmd("bash", ["scripts/align-toolkit.sh", "/tmp/nonexistent-photos.apk"]);
transcripts.push(missingApkAlign);
const alignErrTxt = (missingApkAlign.stdout + missingApkAlign.stderr).trim();
const alignErrOk = missingApkAlign.status !== 0 && alignErrTxt.length > 0;
checks.push({
  name: "align_toolkit_missing_apk_error",
  ok: alignErrOk,
  detail: `exit=${missingApkAlign.status}, msg=${alignErrTxt.slice(0, 120)}`,
});

for (const c of checks.slice(-3)) {
  if (!c.ok) {
    findings.push({
      severity: "high",
      category: "cli-scripts",
      title: `Helper script journey check failed: ${c.name}`,
      details: c.detail,
    });
  }
}

const passedChecks = checks.filter((c) => c.ok).length;
const failedChecks = checks.length - passedChecks;

const report = {
  generatedAt: new Date().toISOString(),
  mppPath,
  cliJar: CLI_JAR,
  totalChecks: checks.length,
  passedChecks,
  failedChecks,
  checks,
  findings,
};

writeFileSync(join(OUT_DIR, "morphe-report.json"), JSON.stringify(report, null, 2));
writeFileSync(join(OUT_DIR, "cli-transcripts.json"), JSON.stringify(transcripts, null, 2));

const md = [
  "### Morphe Bundle, CLI & Helper Scripts Consumer Journey",
  "",
  `Checks passed: ${passedChecks}/${checks.length}`,
  "",
  "| Check | Result | Detail |",
  "|---|---|---|",
  ...checks.map((c) => `| \`${c.name}\` | ${c.ok ? "PASS" : "FAIL"} | ${c.detail.replace(/\|/g, "/").slice(0, 140)} |`),
].join("\n");

writeFileSync(join(OUT_DIR, "morphe-report.md"), md);
console.log(md);

if (failedChecks > 0) process.exitCode = 1;
