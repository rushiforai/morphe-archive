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

function runCli(args) {
  const proc = spawnSync("java", ["-jar", CLI_JAR, ...args], {
    encoding: "utf8",
    timeout: 60_000,
  });
  return {
    args,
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
    details: "Expected ./gradlew buildAndroid to produce patches-*.mpp",
  });
}

// 1. Metadata & cross-surface documentation consistency
const patchesList = JSON.parse(readFileSync(join(REPO_ROOT, "patches-list.json"), "utf8"));
const patchesBundle = JSON.parse(readFileSync(join(REPO_ROOT, "patches-bundle.json"), "utf8"));
const readme = readFileSync(join(REPO_ROOT, "README.md"), "utf8");
const installMd = readFileSync(join(REPO_ROOT, "docs/INSTALL.md"), "utf8");
const siteHtml = readFileSync(join(REPO_ROOT, "docs/site/index.html"), "utf8");

const catalogPatches = patchesList.patches || [];
const patchCount = catalogPatches.length;

checks.push({
  name: "patches_list_non_empty",
  ok: patchCount >= 79,
  detail: `patches-list.json contains ${patchCount} patches (version ${patchesList.version})`,
});
if (patchCount < 79) {
  findings.push({
    severity: "high",
    category: "catalog",
    title: `patches-list.json patch count (${patchCount}) below expected 79`,
    details: `patches-list.json version=${patchesList.version}`,
  });
}

const expectedAddSource = "morphe.software/add-source?github=mjyoke1111/x-enhanced";
const docsHaveAddSource = readme.includes(expectedAddSource) && installMd.includes(expectedAddSource) && siteHtml.includes(expectedAddSource);
checks.push({
  name: "add_source_deeplink_consistent",
  ok: docsHaveAddSource,
  detail: `README=${readme.includes(expectedAddSource)}, INSTALL=${installMd.includes(expectedAddSource)}, site=${siteHtml.includes(expectedAddSource)}`,
});
if (!docsHaveAddSource) {
  findings.push({
    severity: "high",
    category: "docs-parity",
    title: "Morphe add-source deep link inconsistent across README, INSTALL.md, and Pages site",
    details: checks[checks.length - 1].detail,
  });
}

// Check docs patch count mentions match catalog count
const countDrift = [];
if (!readme.includes(`${patchCount}`)) countDrift.push("README.md");
if (!installMd.includes(`${patchCount}`)) countDrift.push("docs/INSTALL.md");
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

// 2. Verify live download URL in patches-bundle.json is reachable
try {
  const head = await fetch(patchesBundle.download_url, { method: "HEAD", redirect: "follow", signal: AbortSignal.timeout(20_000) });
  const ok = head.ok;
  checks.push({
    name: "latest_release_download_reachable",
    ok,
    detail: `HEAD ${patchesBundle.download_url} -> ${head.status}`,
  });
  if (!ok) {
    findings.push({
      severity: "high",
      category: "release-distribution",
      title: `patches-bundle.json download_url returned HTTP ${head.status}`,
      details: patchesBundle.download_url,
    });
  }
} catch (err) {
  checks.push({
    name: "latest_release_download_reachable",
    ok: false,
    detail: String(err),
  });
  findings.push({
    severity: "high",
    category: "release-distribution",
    title: "patches-bundle.json download_url unreachable",
    details: `${patchesBundle.download_url}: ${String(err)}`,
  });
}

// 3. Real Morphe CLI consumer journeys (requires MORPHE_CLI_JAR in CI)
if (existsSync(CLI_JAR)) {
  const helpRes = runCli(["--help"]);
  transcripts.push(helpRes);
  checks.push({
    name: "morphe_cli_help",
    ok: helpRes.status === 0 && (helpRes.stdout + helpRes.stderr).toLowerCase().includes("patch"),
    detail: `exit=${helpRes.status}`,
  });

  if (mppPath) {
    // Try documented CLI command forms (`list-patches` or `list`)
    let listRes = runCli(["list-patches", "--patches", mppPath]);
    if (listRes.status !== 0 && (listRes.stderr + listRes.stdout).includes("Unmatched")) {
      listRes = runCli(["list-patches", "-p", mppPath]);
    }
    if (listRes.status !== 0 && (listRes.stderr + listRes.stdout).includes("Unmatched")) {
      listRes = runCli(["list", mppPath]);
    }
    transcripts.push(listRes);
    const combinedList = listRes.stdout + "\n" + listRes.stderr;
    const translatorListed = combinedList.includes("Translator") || combinedList.includes("NewX");
    const listOk = listRes.status === 0 && translatorListed;
    checks.push({
      name: "morphe_cli_list_patches_on_built_bundle",
      ok: listOk,
      detail: `args=${JSON.stringify(listRes.args)} exit=${listRes.status} matchedTranslator=${translatorListed}`,
    });
    if (!listOk) {
      findings.push({
        severity: "high",
        category: "cli-journey",
        title: "Morphe CLI could not list patches from built .mpp bundle",
        details: `exit=${listRes.status}, output=${combinedList.slice(0, 400)}`,
      });
    }

    // Error recovery: user forgets APK or passes missing APK path
    const missingApkRes = runCli(["patch", "-p", mppPath, "/tmp/nonexistent-stock-x.apk"]);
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
  checks.push({
    name: "morphe_cli_present",
    ok: false,
    detail: `CLI jar missing at ${CLI_JAR}`,
  });
  findings.push({
    severity: "high",
    category: "ci-harness",
    title: "morphe-cli.jar missing in CI job",
    details: CLI_JAR,
  });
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
  "### Morphe Bundle & CLI Consumer Journey",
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
