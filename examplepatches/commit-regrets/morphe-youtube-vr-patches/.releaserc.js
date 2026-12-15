/**
 * semantic-release config (JS because the release-notes preset is a wrapper module:
 * .github/scripts/changelog-preset.mjs labels entries by app/patch, hides housekeeping and
 * internal scopes, and renders a concise body detail -- the notes are read in Morphe
 * Desktop's "Patch notes" viewer, not only on GitHub; see the wrapper's header for the design).
 *
 * The release-trigger rules and every other plugin block are byte-equal to the JSON
 * .releaserc this file replaced.
 */
export default {
  branches: [
    'main',
    {
      name: 'develop',
      prerelease: true,
    },
  ],
  plugins: [
    [
      '@semantic-release/commit-analyzer',
      {
        releaseRules: [
          { type: 'fix', release: 'patch' },
          { type: 'feat', release: 'minor' },
          { type: 'bump', release: 'patch' },
          { type: 'perf', release: 'patch' },
          { type: 'build', scope: 'Needs bump', release: 'patch' },
        ],
      },
    ],
    [
      '@semantic-release/release-notes-generator',
      {
        config: './.github/scripts/changelog-preset.mjs',
      },
    ],
    // Appends the "Supported app versions" section (from Constants.kt) to the notes. Everything
    // downstream of generateNotes -- the GitHub release body, CHANGELOG.md, the version-bump
    // commit message, and patches-bundle.json's description, which Morphe Desktop's "Patch notes"
    // viewer renders -- carries the concatenated text.
    './.github/scripts/supported-versions-notes.mjs',
    [
      '@MorpheApp/changelog',
      {
        releaseJson: {
          path: 'patches-bundle.json',
          downloadUrlTemplate:
            'https://github.com/${owner}/${repo}/releases/download/v${version}/patches-${version}.mpp',
          signatureUrlTemplate: '',
        },
      },
    ],
    // The old gradle-semantic-release-plugin is gone: its latest release (1.10.3) peers only
    // semantic-release ^24 || ^25, so it cannot install with semantic-release 26. It did two
    // jobs, both handled here now: prepareCmd stamps gradle.properties (and greps it back to
    // prove the stamp landed) before generatePatchesList; publishCmd runs the Gradle publish
    // task that assembles the bundle.
    [
      '@semantic-release/exec',
      {
        verifyConditionsCmd: 'node .github/scripts/verify-release-gradle.mjs',
        prepareCmd:
          'sed -i -E \'s/^version[[:space:]]*=.*/version = ${nextRelease.version}/\' gradle.properties ' +
          '&& grep -q \'^version = ${nextRelease.version}$\' gradle.properties ' +
          '&& ./gradlew generatePatchesList ' +
          '&& jq \'.version="${nextRelease.version}"\' patches-list.json > patches-list.json.tmp && mv patches-list.json.tmp patches-list.json ' +
          '&& python3 .github/scripts/generate_patches_readme.py $GITHUB_REPOSITORY $GITHUB_REF_NAME patches-list.json README.md',
        publishCmd: './gradlew publish -q',
      },
    ],
    [
      '@semantic-release/git',
      {
        assets: [
          'CHANGELOG.md',
          'gradle.properties',
          'patches-bundle.json',
          'patches-list.json',
          'README.md',
        ],
        message:
          'chore: Release v${nextRelease.version} [skip ci]\n\n${nextRelease.notes}',
      },
    ],
    [
      '@semantic-release/github',
      {
        assets: [
          {
            path: 'patches/build/libs/patches-!(*sources*|*javadoc*).mpp?(.asc)',
          },
        ],
        successCommentCondition: false,
      },
    ],
    [
      // Cleyrop's 6.2.0 imports semantic-release/lib/get-git-auth-url.js, an internal path that
      // vanished in 26. The maintained Kilian Paquier plugin supports the 26 tree; its config
      // calls the target list `targets` and enforces backmerge in its success hook.
      '@kilianpaquier/semantic-release-backmerge',
      {
        targets: [{ from: 'main', to: 'develop' }],
        platform: 'github',
      },
    ],
  ],
};
