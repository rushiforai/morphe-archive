// Same semantic-release flow as the GitHub project, using GitLab assets.
function configuration(branch) {
  if (!['main','dev','integration/main','integration/dev'].includes(branch)) throw Error('Unexpected release branch');
  const integration=branch.startsWith('integration/');
  const stable=integration?'integration/main':'main';
  const dev=integration?'integration/dev':'dev';
  return {
    branches:[stable,{name:dev,prerelease:'dev'}],
    ...(integration ? {tagFormat:'integration-v${version}'} : {}),
    plugins:[
      './tools/semantic-analyzer.cjs',
      ['@semantic-release/release-notes-generator',{preset:'conventionalcommits'}],
      ['@semantic-release/exec',{prepareCmd:'python -B tools/semantic_prepare.py ${nextRelease.version}'}],
      ['@semantic-release/git',{assets:['gradle.properties','patches-list.json','patches-bundle.json','README.md'],message:'chore: release ${nextRelease.gitTag}'}],
      ['@semantic-release/gitlab',{useJobToken:true,assets:[{path:'patches/build/libs/patches-${nextRelease.version}.mpp',label:'patches-${nextRelease.version}.mpp',target:'generic_package',packageName:integration?'gin-integration-release':'gin-patches'}]}],
      ['@cleyrop-org/semantic-release-backmerge',{backmergeBranches:[{from:stable,to:dev}],clearWorkspace:true,backmergeStrategy:'merge'}]
    ]
  };
}
module.exports={configuration};
if(require.main===module)(async()=>{
  const {default:release}=await import('semantic-release');
  await release(configuration(process.env.CI_COMMIT_BRANCH));
})().catch(error=>{console.error(error);process.exitCode=1});
