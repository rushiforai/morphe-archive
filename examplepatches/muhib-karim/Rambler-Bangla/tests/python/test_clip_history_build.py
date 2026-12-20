"""Synthetic hook/ZIP fixtures for the clipboard-history build: no Google implementation or binary required."""
import hashlib, tempfile, unittest, zipfile
from pathlib import Path
import _test_support as ts

SCRIPT = ts.ROOT / "scripts/clip_history_build.py"
build = ts.load_module("clip_history_build", "scripts/clip_history_build.py")
HOOK = "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerClipHistory;"
rule_for = lambda m, edits: {"method": m.splitlines()[0].split()[-1], "sha256": hashlib.sha256(m.encode()).hexdigest(), "edits": edits}


class ClipHistoryBuildTests(unittest.TestCase):
    def test_guarded_hook_and_double_patch_rejection(self):
        src = ".class public Lfixture;\n.super Ljava/lang/Object;\n.method public run()V\n    .registers 1\n    return-void\n.end method\n"
        rule = rule_for(src[src.index(".method"):], [{"anchor": "    return-void", "position": "before", "code": "    invoke-static {}, Lfixture/History;->attach()V"}])
        changed = build.patch_method(src, rule); self.assertIn("->attach()V\n    return-void", changed)
        for bad in (changed, src.replace(".registers 1", ".registers 2")): self.assertRaises(ValueError, build.patch_method, bad, rule)

    def test_missing_and_ambiguous_anchor_fail_closed(self):
        for body, anchor in [("    return-void\n", "missing"), ("    nop\n    nop\n    return-void\n", "    nop")]:
            m = f".method public run()V\n    .registers 1\n{body}.end method\n"
            self.assertRaises(ValueError, build.patch_method, m, rule_for(m, [{"anchor": anchor, "position": "before", "code": "    nop"}]))

    def test_hook_targets_must_exist_as_public_static_with_matching_arity(self):
        with tempfile.TemporaryDirectory() as temp:
            rt = Path(temp); target = rt / "com/akshaykadam/pixelboard/extension/rambler/GboardRamblerClipHistory.smali"
            target.parent.mkdir(parents=True)
            target.write_text(".method public static attach(Ljava/lang/Object;)V\n.end method\n"
                              ".method public static capture(Ljava/lang/Object;JLjava/lang/String;)V\n.end method\n"
                              ".method static hidden()V\n.end method\n")
            rules = lambda *code: [{"edits": [{"code": line} for line in code]}]
            for ok in (f"    invoke-static {{v0}}, {HOOK}->attach(Ljava/lang/Object;)V", f"    invoke-static/range {{p0 .. p0}}, {HOOK}->attach(Ljava/lang/Object;)V",
                       f"    invoke-static/range {{v2 .. v5}}, {HOOK}->capture(Ljava/lang/Object;JLjava/lang/String;)V"):
                build.verify_hook_targets(rules(ok), rt)
            for bad in (f"    invoke-static {{}}, {HOOK}->missing()V", f"    invoke-static {{}}, {HOOK}->hidden()V",
                        f"    invoke-static {{v0}}, {HOOK}->attach(Ljava/lang/String;)V", f"    invoke-static {{v0, v1}}, {HOOK}->attach(Ljava/lang/Object;)V",
                        f"    invoke-static {{v0, v1, v2}}, {HOOK}->capture(Ljava/lang/Object;JLjava/lang/String;)V", "    invoke-static {}, Lcom/absent/Hook;->attach()V"):
                with self.assertRaises(ValueError, msg=bad): build.verify_hook_targets(rules(bad), rt)

    def test_runtime_reflection_contract_fails_closed(self):
        with tempfile.TemporaryDirectory() as temp:
            smali = Path(temp); (smali / "kvw.smali").write_text(".class public final Lkvw;\n.method private final v()Z\n.end method\n")
            ok = [{"dex": "classes2.dex", "path": "kvw.smali", "line": ".method private final v()Z"}]
            build.verify_contract(ok, "classes2.dex", smali); build.verify_contract(ok, "classes3.dex", smali)
            for bad in ([dict(ok[0], line=".method public final v()Z")], [dict(ok[0], path="absent.smali")]): self.assertRaises(ValueError, build.verify_contract, bad, "classes2.dex", smali)
        prof = ts.load_json("legacy/fingerprints/clipboard-history-rc4.json")
        self.assertTrue(prof["contract"]); self.assertTrue({i["dex"] for i in prof["contract"]} <= {r["dex"] for r in prof["hooks"]})

    def test_roundtrip_rejects_lost_hook_changed_method_and_class_set(self):
        hook = f"    invoke-static {{}}, {HOOK}->finish()V"; stock = ".method public run()V\n    .registers 1\n    return-void\n.end method\n"
        patched, other = stock.replace("    return-void", hook + "\n    return-void"), ".method public other()V\n    .registers 1\n    return-void\n.end method\n"
        rules = [{"path": "a.smali", "method": "run()V", "edits": [{"code": hook}]}]
        with tempfile.TemporaryDirectory() as temp:
            for case, after, broken in [
                ("ok", {"a.smali": patched + other, "b.smali": other}, False), ("hook lost", {"a.smali": stock + other, "b.smali": other}, True),
                ("untouched method", {"a.smali": patched + other.replace("return-void", "nop\n    return-void"), "b.smali": other}, True),
                ("untouched class", {"a.smali": patched + other, "b.smali": other + "\n"}, True), ("class set", {"a.smali": patched + other}, True),
            ]:
                before, rebuilt = Path(temp) / (case + "-before"), Path(temp) / (case + "-after"); before.mkdir(); rebuilt.mkdir()
                for n, t in {"a.smali": patched + other, "b.smali": other}.items(): (before / n).write_text(t)
                for n, t in after.items(): (rebuilt / n).write_text(t)
                if broken:
                    with self.assertRaises(ValueError, msg=case): build.verify_roundtrip(before, rebuilt, rules)
                else: build.verify_roundtrip(before, rebuilt, rules)

    def test_pinned_profile_hooks_resolve_against_runtime_sources(self):
        prof = ts.load_json("legacy/fingerprints/clipboard-history-rc4.json")
        src = ts.read_text("legacy/extension-src/com/akshaykadam/pixelboard/extension/rambler/GboardRamblerClipHistory.java")
        for r in prof["hooks"]:
            for e in r["edits"]:
                for line in e["code"].splitlines():
                    if "invoke-static" in line: self.assertIn(f"public static void {line.split('->')[1].split('(')[0]}(", src)

    def test_repack_preserves_payloads_and_compression(self):
        with tempfile.TemporaryDirectory() as temp:
            base, out = Path(temp) / "base.zip", Path(temp) / "out.zip"
            with zipfile.ZipFile(base, "w") as z:
                z.writestr("resources.arsc", b"resources", compress_type=zipfile.ZIP_STORED); z.writestr("lib/arm64-v8a/libfixture.so", b"library", compress_type=zipfile.ZIP_STORED)
                z.writestr("AndroidManifest.xml", b"manifest", compress_type=zipfile.ZIP_DEFLATED); z.writestr("classes.dex", b"old", compress_type=zipfile.ZIP_DEFLATED)
                for n in ("META-INF/TEST.RSA", "META-INF/TEST.SF", "META-INF/MANIFEST.MF"): z.writestr(n, b"signature")
                z.writestr("META-INF/services/fixture", b"provider")
            build.repack(base, out, {"classes.dex": b"new", "classes2.dex": b"extra"})
            with zipfile.ZipFile(out) as z:
                self.assertEqual((z.read("classes.dex"), z.read("classes2.dex"), z.read("AndroidManifest.xml"), z.read("META-INF/services/fixture")), (b"new", b"extra", b"manifest", b"provider"))
                for n in ("resources.arsc", "lib/arm64-v8a/libfixture.so"): self.assertEqual(z.getinfo(n).compress_type, zipfile.ZIP_STORED)
                for n in ("META-INF/TEST.RSA", "META-INF/TEST.SF", "META-INF/MANIFEST.MF"): self.assertNotIn(n, z.namelist())

    def test_wrong_base_leaves_existing_output_untouched(self):
        with tempfile.TemporaryDirectory() as temp:
            base, output = Path(temp) / "wrong.apk", Path(temp) / "existing.apk"
            base.write_bytes(b"synthetic wrong base"); output.write_bytes(b"keep existing output")
            self.assertRaises(ValueError, build.validate_base, base)
            proc = ts.run_subproc(SCRIPT, str(base), str(output))
            self.assertEqual(proc.returncode, 2); self.assertIn("Build refused", proc.stderr); self.assertEqual(output.read_bytes(), b"keep existing output")


if __name__ == "__main__":
    unittest.main()
