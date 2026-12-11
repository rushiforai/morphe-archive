import { execSync } from 'child_process';
import { writeFileSync, readFileSync } from 'fs';

const repoRoot = process.cwd();

function run(cmd) {
  console.log(`> ${cmd}`);
  execSync(cmd, { stdio: 'inherit', cwd: repoRoot });
}

function syncVersionSources(nextVersion) {
  const propFile = `${repoRoot}/gradle.properties`;
  const propContent = readFileSync(propFile, 'utf8');
  const updatedProp = propContent.replace(/^version=.*/m, `version=${nextVersion}`);
  writeFileSync(propFile, updatedProp);
  console.log(`Updated gradle.properties version → ${nextVersion}`);

  const buildInfoFile = `${repoRoot}/src/main/kotlin/dev/jason/gboardpatches/patches/shared/PatchBuildInfo.kt`;
  let buildInfoContent = readFileSync(buildInfoFile, 'utf8');
  buildInfoContent = buildInfoContent.replace(/const val VERSION = ".*?"/, `const val VERSION = "${nextVersion}"`);
  writeFileSync(buildInfoFile, buildInfoContent);
  console.log(`Updated PatchBuildInfo.kt version → ${nextVersion}`);
}

function regenerateInventory(nextVersion) {
  const mppPath = `dist/patches-${nextVersion}.mpp`;
  const outPath = `${repoRoot}/patches-list.json`;
  // Windows classpath separator is ; not :
  const classpath = process.platform === 'win32' ? ';' : ':';
  run(`java -cp "libs/morphe-cli.jar${classpath}libs/gson.jar" tools/bindings/Inventory.java "${mppPath}" "${nextVersion}" "${outPath}"`);
  console.log(`Regenerated patches-list.json from ${mppPath}`);

  const bundleFile = `${repoRoot}/patches-bundle.json`;
  let bundleContent = readFileSync(bundleFile, 'utf8');
  const bundle = JSON.parse(bundleContent);
  bundle.version = nextVersion;
  bundle.download_url = `https://github.com/${process.env.GITHUB_REPOSITORY || 'assc0d3r/GLYPHCHEMY'}/releases/download/v${nextVersion}/patches-${nextVersion}.mpp`;
  bundle.created_at = new Date().toISOString().replace(/\.\d{3}Z$/, 'Z');
  writeFileSync(bundleFile, JSON.stringify(bundle, null, 2) + '\n');
  console.log(`Updated patches-bundle.json version → ${nextVersion}, created_at → ${bundle.created_at}`);
}

export async function prepare(_pluginConfig, context) {
  const nextVersion = context.nextRelease.version;
  console.log(`Preparing release ${nextVersion}...`);

  // Clean stale .mpp files to avoid glob matching multiple files
  run('rm -f dist/patches-*.mpp');

  syncVersionSources(nextVersion);
  run('./build.sh');
  regenerateInventory(nextVersion);

  console.log(`Prepare complete for ${nextVersion}`);
}
