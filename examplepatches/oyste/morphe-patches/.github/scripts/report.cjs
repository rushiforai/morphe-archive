// Only manage issues opened by this monitor. No APK contents or logs in issues.
module.exports = async function report(github, context, env) {
  const { RESULT, TARGET, REAL, VERIFIED } = env
  const repo = context.repo
  const issues = github.rest.issues
  const marker = '<!-- slack-android-monitor -->'
  const open = (await github.paginate(issues.listForRepo, {
    ...repo, state: 'open', creator: 'github-actions[bot]', per_page: 100
  })).filter(i => !i.pull_request && i.user.login === 'github-actions[bot]' && i.body?.startsWith(marker))

  if (RESULT === 'success') {
    for (const issue of open) {
      await issues.update({ ...repo, issue_number: issue.number, state: 'closed', state_reason: 'completed' })
    }
    return
  }

  let title = 'Slack Android compatibility check blocked'
  let detail = 'The release notes, build or test APK check failed before Slack could be tested.'
  if (REAL === 'failure') {
    if (VERIFIED) {
      title = 'Slack Android patch compatibility check failed'
      detail = 'Morphe or the output checks failed on a verified Slack build. Check the emoji provider and side-by-side package changes.'
    } else {
      detail = 'Could not obtain a verified Slack APK matching the release notes. Check mirror availability, version and signing certificate.'
    }
  }

  const version = VERIFIED || TARGET || 'unknown'
  if (!/^\d{2}\.\d{2}\.\d{1,3}(\.\d+)?$/.test(version) && version !== 'unknown') {
    throw new Error('Unexpected Slack version')
  }
  const summary = [marker, `Slack Android version **${version}**`, detail].join('\n\n')
  const run = `https://github.com/${repo.owner}/${repo.repo}/actions/runs/${context.runId}`
  const body = `${summary}\n\n[Failed workflow run](${run}). Publication is paused. The daily check will retry and close this issue after a pass.`
  const current = open.find(i => i.title === title)
  if (!current) {
    await issues.create({ ...repo, title, body })
  } else if (!current.body.startsWith(summary)) {
    await issues.update({ ...repo, issue_number: current.number, body })
  }
}
