// Release-time guard for the Gradle files the semantic-release exec hooks operate on. It runs
// during verifyConditions so a checkout that is missing the wrapper or the version property fails
// before the release notes are generated; plain `test` would make the same check Linux-only.
import fs from 'node:fs';

const requiredFiles = ['gradlew', 'gradle.properties'];
const missing = requiredFiles.filter((file) => !fs.existsSync(file));
if (missing.length > 0) {
  console.error(`Missing required release file(s): ${missing.join(', ')}`);
  process.exit(1);
}

const properties = fs.readFileSync('gradle.properties', 'utf8');
if (!/^version\s*=/m.test(properties)) {
  console.error('gradle.properties has no version property');
  process.exit(1);
}
