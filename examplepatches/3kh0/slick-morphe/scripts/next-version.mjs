import { appendFileSync } from 'node:fs'
import semanticRelease from 'semantic-release'

// Plan the release so only the signing step needs access to the private keys.
const result = await semanticRelease({ dryRun: true })
if (result) appendFileSync(process.env.GITHUB_OUTPUT, `version=${result.nextRelease.version}\n`)
