import { appendFileSync } from "node:fs";
import semanticRelease from "semantic-release";

const outputPath = process.env.GITHUB_OUTPUT;
if (!outputPath) {
  throw new Error("GITHUB_OUTPUT is required to report the release result.");
}

const result = await semanticRelease();
const outputs = result?.nextRelease
  ? `new_release_published=true\nnew_release_git_tag=${result.nextRelease.gitTag}\n`
  : "new_release_published=false\n";
appendFileSync(outputPath, outputs);
