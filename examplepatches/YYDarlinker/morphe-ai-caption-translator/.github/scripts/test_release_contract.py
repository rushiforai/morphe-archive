import json, os, subprocess, sys, tempfile, unittest
import re
from pathlib import Path
from datetime import datetime
ROOT=Path(__file__).resolve().parents[2]
SCRIPT=ROOT/".github/scripts/validate_morphe_metadata.py"
class ReleaseContractTest(unittest.TestCase):
    def test_version_gate_before_prepare(self):
        workflow = (ROOT / ".github/workflows/release.yml").read_text(encoding="utf-8")
        self.assertIn("EXPECTED_RELEASE_VERSION: ${{ inputs.expected_version }}", workflow)
        plugins = json.loads((ROOT / ".releaserc").read_text(encoding="utf-8"))["plugins"]
        config = next(p[1] for p in plugins if p[0] == "@semantic-release/exec")
        self.assertEqual(config["verifyReleaseCmd"],
                         'python3 .github/scripts/verify_expected_version.py "${nextRelease.version}"')
        for expected, actual, ok in [
            ("2.1.0", "2.1.0", True), ("2.1.0", "3.0.0", False),
            ("2.1.0", "2.0.4", False), ("", "2.1.0", False),
            ("v2.1.0", "2.1.0", False), ("2.1.0", "2.1.0-dev.1", False),
        ]:
            with self.subTest(expected=expected, actual=actual):
                result = subprocess.run(
                    [sys.executable, str(SCRIPT.with_name("verify_expected_version.py")), actual],
                    env=dict(os.environ, EXPECTED_RELEASE_VERSION=expected), capture_output=True)
                self.assertEqual(result.returncode, 0 if ok else 1, result.stderr)
                if not ok:
                    self.assertTrue(result.stdout)

    def validate(self, mutate=None, mutate_files=None, mode='release'):
        temporary=ROOT/'work/temp'
        temporary.mkdir(parents=True,exist_ok=True)
        with tempfile.TemporaryDirectory(dir=temporary) as tmp:
            dst=Path(tmp)
            for name in ("patches-bundle.json","patches-list.json","gradle.properties","CHANGELOG.md"):
                (dst/name).write_bytes((ROOT/name).read_bytes())
            data=json.loads((dst/"patches-bundle.json").read_text(encoding="utf-8"))
            version=data["version"]
            patch_list=dst/'patches-list.json'
            patches=json.loads(patch_list.read_text(encoding='utf-8'))
            patches['version']=version
            patch_list.write_text(json.dumps(patches),encoding='utf-8')
            prop=dst/'gradle.properties'
            prop.write_text(re.sub(r'^[ \t]*version[ \t]*=.*$', 'version='+version, prop.read_text(), flags=re.M),encoding='utf-8')
            if mutate: mutate(data)
            (dst/"patches-bundle.json").write_text(json.dumps(data),encoding="utf-8")
            if mutate_files: mutate_files(dst)
            env=dict(os.environ,GITHUB_REPOSITORY="YYDarlinker/morphe-ai-caption-translator")
            return subprocess.run([sys.executable,str(SCRIPT),version,'--mode',mode],cwd=dst,env=env,capture_output=True).returncode
    def test_coherent_release_fixture(self): self.assertEqual(0,self.validate())
    def test_prepare_persists_the_release_identity_for_later_gradle_publish(self):
        with tempfile.TemporaryDirectory(dir=ROOT/'work/temp') as tmp:
            dst=Path(tmp)
            (dst/'patches-bundle.json').write_text(json.dumps({'version':'1.5.9','created_at':'2026-10-30T03:00:00Z'}),encoding='utf-8')
            properties='version = 1.5.9\ncaptionBuildId = local-1.5.8-reading1\norg.gradle.caching = true\n'
            (dst/'gradle.properties').write_text(properties,encoding='utf-8')
            result=subprocess.run([sys.executable,str(ROOT/'.github/scripts/normalize_release_metadata.py'),'1.5.9'],cwd=dst,capture_output=True)
            self.assertEqual(0,result.returncode,result.stderr.decode())
            # The publisher launches a separate Gradle process without prepare's -P override.
            self.assertEqual(properties.replace('local-1.5.8-reading1','release-1.5.9'),(dst/'gradle.properties').read_text(encoding='utf-8'))
            self.assertEqual('2026-10-30T03:00:00',json.loads((dst/'patches-bundle.json').read_text())['created_at'])
    def test_published_allows_newer_local_source(self):
        self.assertEqual(0,self.validate(mutate_files=lambda p:(p/'gradle.properties').write_text('version=9.9.9\n'),mode='published'))
    def test_release_rejects_newer_local_source(self):
        self.assertNotEqual(0,self.validate(mutate_files=lambda p:(p/'gradle.properties').write_text('version=9.9.9\n')))
    def test_reject_duplicate_patch_names(self):
        def duplicate(dst):
            p=dst/"patches-list.json";data=json.loads(p.read_text(encoding="utf-8"));data["patches"].append(data["patches"][0]);p.write_text(json.dumps(data),encoding="utf-8")
        self.assertNotEqual(0,self.validate(mutate_files=duplicate))
    def test_reject_second_public_patch(self):
        def second(dst):
            p=dst/"patches-list.json";data=json.loads(p.read_text(encoding="utf-8"));extra=json.loads(json.dumps(data["patches"][0]));extra["name"]="Remember caption selection";data["patches"].append(extra);p.write_text(json.dumps(data),encoding="utf-8")
        self.assertNotEqual(0,self.validate(mutate_files=second))
    def test_reject_utc_suffix(self): self.assertNotEqual(0,self.validate(lambda d:d.update(created_at=d["created_at"]+"Z")))
    def test_reject_old_repository(self): self.assertNotEqual(0,self.validate(lambda d:d.update(download_url=d["download_url"].replace("morphe-ai-caption-translator","youtube-ai-caption-translator"))))
    def test_reject_mismatched_version(self): self.assertNotEqual(0,self.validate(lambda d:d.update(version="9.9.9")))
    def test_reject_missing_download(self): self.assertNotEqual(0,self.validate(lambda d:d.pop("download_url")))
    def test_reject_conflict(self):
        self.assertNotEqual(0,self.validate(mutate_files=lambda p:(p/"gradle.properties").write_text("<<<<<<< HEAD\nversion = 1.0.6\n=======\nversion = 1.0.6\n>>>>>>> other\n")))
    def test_reject_duplicate_version(self):
        self.assertNotEqual(0,self.validate(mutate_files=lambda p:(p/"gradle.properties").write_text((p/"gradle.properties").read_text()+"\nversion = 1.0.6\n")))
    def test_reject_stale_changelog(self):
        self.assertNotEqual(0,self.validate(mutate_files=lambda p:(p/"CHANGELOG.md").write_text("## [0.0.0] stale\n")))
    def test_reject_literal_newline(self):
        self.assertNotEqual(0,self.validate(lambda d:d.update(description=d["description"]+"`n")))
    def test_reject_impossible_date(self):
        self.assertNotEqual(0,self.validate(lambda d:d.update(created_at="2026-02-31T12:00:00")))
if __name__=="__main__": unittest.main()
