// Compares the latest Cho Tot version on Google Play with the versions listed in
// COMPATIBILITY_CHOTOT (AppTarget(version = "...")) and opens one issue per new version.
// Run by .github/workflows/check_app_version.yml through actions/github-script.
import fs from 'node:fs';
import gplay from 'google-play-scraper';

const PACKAGE = 'com.chotot.vn';
const CONSTANTS = 'patches/src/main/kotlin/app/dan/patches/chotot/shared/Constants.kt';
const LABEL = 'app-update';

export default async function run({ github, context, core }) {
  const source = fs.readFileSync(CONSTANTS, 'utf8');
  const targets = [...source.matchAll(/AppTarget\(\s*version\s*=\s*"([^"]+)"/g)].map((m) => m[1]);
  core.info(`Patch targets: ${targets.join(', ') || '(none)'}`);

  let app;
  try {
    app = await gplay.app({ appId: PACKAGE, lang: 'vi', country: 'vn' });
  } catch (error) {
    // Google Play changes its page often; a scraper failure must not look like a new version.
    core.warning(`Could not read Google Play: ${error.message}`);
    return;
  }

  const latest = (app.version || '').trim();
  if (!/^\d+(\.\d+)+$/.test(latest)) {
    core.warning(`Google Play returned no usable version ("${latest}"), skipping.`);
    return;
  }
  core.info(`Google Play: ${latest} (updated ${new Date(app.updated).toISOString()})`);

  if (targets.includes(latest)) {
    core.info('Already supported, nothing to do.');
    return;
  }

  const title = `Cho Tot ${latest} is out (patches target ${targets.join(', ')})`;
  const { owner, repo } = context.repo;

  // One issue per version, open or closed.
  const existing = await github.paginate(github.rest.issues.listForRepo, {
    owner, repo, state: 'all', labels: LABEL, per_page: 100,
  });
  if (existing.some((issue) => issue.title.startsWith(`Cho Tot ${latest} `))) {
    core.info(`Issue for ${latest} already exists.`);
    return;
  }

  try {
    await github.rest.issues.createLabel({ owner, repo, name: LABEL, color: 'FFBA00',
      description: 'New Cho Tot version on Google Play' });
  } catch {
    // Label already exists.
  }

  const body = [
    `Google Play now serves **${PACKAGE} ${latest}** (updated ${new Date(app.updated).toISOString().slice(0, 10)}).`,
    `\`COMPATIBILITY_CHOTOT\` targets: ${targets.map((v) => `\`${v}\``).join(', ')}.`,
    '',
    'Checklist:',
    `- [ ] Pull the new APK from a phone (\`adb shell pm path ${PACKAGE}\`), patch it with the current .mpp and check every fingerprint matches`,
    '- [ ] Re-check register counts of the hooked methods',
    '- [ ] Test on device: ads, bottom nav, dark mode, Account → Khác → Cài đặt patch, viewed ads, floating buttons, telemetry',
    `- [ ] Add \`AppTarget(version = "${latest}")\` to Constants.kt and commit as \`bump: Support Cho Tot ${latest}\``,
  ].join('\n');

  const issue = await github.rest.issues.create({ owner, repo, title, body, labels: [LABEL] });
  core.notice(`Opened #${issue.data.number}: ${title}`);
}
