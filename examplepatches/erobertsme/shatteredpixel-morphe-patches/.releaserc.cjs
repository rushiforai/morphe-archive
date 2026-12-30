const releaseRules = [
	{ breaking: true, release: "major" },
	{ type: "fix", release: "patch" },
	{ type: "feat", release: "minor" },
	{ type: "bump", release: "patch" },
	{ type: "perf", release: "patch" },
	{ type: "build", scope: "Needs bump", release: "patch" },
];

/**
 * Dev builds keep one version for the whole cycle between main releases, the patch after the last main release, and only their
 * dev number goes up. Main still works out the real version from every commit since its last release.
 */
const onDev = process.env.GITHUB_REF_NAME === "dev";
const rules = onDev ? releaseRules.map((rule) => ({ ...rule, release: "patch" })) : releaseRules;

module.exports = {
	branches: ["main", { name: "dev", prerelease: true }],
	plugins: [
		["@semantic-release/commit-analyzer", { releaseRules: rules }],
		[
			"@semantic-release/release-notes-generator",
			{
				preset: "conventionalcommits",
				presetConfig: {
					types: [
						{ type: "feat", section: "✨ New Features", hidden: false },
						{ type: "perf", section: "🔧 Improvements", hidden: false },
						{ type: "fix", section: "🐛 Bug Fixes", hidden: false },
						{ type: "bump", section: "🚀 Updated App Support", hidden: false },
						{ type: "build", hidden: true },
					],
				},
			},
		],
		[
			"@MorpheApp/changelog",
			{
				releaseJson: {
					path: "patches-bundle.json",
					downloadUrlTemplate: "https://github.com/${owner}/${repo}/releases/download/v${version}/patches-${version}.mpp",
					signatureUrlTemplate: "",
					publicKeyPath: "morphe-signing.pub",
				},
			},
		],
		"gradle-semantic-release-plugin",
		[
			"@semantic-release/exec",
			{
				prepareCmd: [
					"./gradlew generatePatchesList",
					"jq '.version=\"${nextRelease.version}\"' patches-list.json > patches-list.json.tmp",
					"mv patches-list.json.tmp patches-list.json",
					"python3 .github/scripts/generate_patches_readme.py $GITHUB_REPOSITORY $GITHUB_REF_NAME patches-list.json README.md",
				].join(" && "),
			},
		],
		[
			"@semantic-release/git",
			{
				assets: ["CHANGELOG.md", "gradle.properties", "patches-bundle.json", "patches-list.json", "README.md"],
				message: "chore: Release v${nextRelease.version} [skip ci]\n\n${nextRelease.notes}",
			},
		],
		[
			"@semantic-release/github",
			{
				assets: [{ path: "patches/build/libs/patches-!(*sources*|*javadoc*).mpp?(.asc)" }],
				successComment: false,
			},
		],
		[
			"@cleyrop-org/semantic-release-backmerge",
			{
				backmergeBranches: [{ from: "main", to: "dev" }],
				clearWorkspace: true,
			},
		],
	],
};
