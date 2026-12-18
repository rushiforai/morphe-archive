const { execFileSync } = require('node:child_process');
const { readFileSync, writeFileSync } = require('node:fs');
const { resolve } = require('node:path');

const wikiPath = 'docs/wiki.md';
const stableTag = /^\d+\.\d+\.\d+$/;
const releaseBase = 'https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/';

function renderWiki(tag, notes) {
    const body = notes.replace(/\r\n/g, '\n')
        .replace(/^# Haiagaru [^\n]+\n+/, '')
        .trim();
    const sections = body.split(/^## 更新内容\s*$/m);
    const changes = (sections.length > 1 ? sections.slice(1).join('\n') :
        body.split(/^## 謝辞\s*$/m)[0]).trim();
    return `# Haiagaru 日本語Wiki

- [導入と使い方](../使い方.md)
- [よくある質問](faq.md)
- [更新履歴](../CHANGELOG.md)

## 最新の正式版

[Haiagaru ${tag}](${releaseBase}${tag})

${changes}
`;
}

function success(_options, { branch, cwd, env, nextRelease, releases, logger }) {
    const { gitTag, notes } = nextRelease;
    if (branch.name !== 'master' || !stableTag.test(gitTag)
            || !releases.some(release => release.url === releaseBase + gitTag)) return;

    const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
    // Preserve any commits that arrive after the release workflow starts.
    git('fetch', 'origin', 'master:refs/remotes/origin/master');
    if (git('rev-parse', 'HEAD') !== git('rev-parse', 'origin/master')) {
        throw new Error('master changed before the Japanese Wiki update');
    }

    const path = resolve(cwd, wikiPath);
    const wiki = renderWiki(gitTag, notes);
    if (readFileSync(path, 'utf8').replace(/\r\n/g, '\n') === wiki) return;
    writeFileSync(path, wiki, 'utf8');
    git('commit', '--only', '-m', `docs: 日本語WikiをHaiagaru ${gitTag}に更新 [skip ci]`, '--', wikiPath);
    git('push', 'origin', 'HEAD:refs/heads/master');
    logger.log('Updated the Japanese Wiki for %s', gitTag);
}

module.exports = { renderWiki, success };
