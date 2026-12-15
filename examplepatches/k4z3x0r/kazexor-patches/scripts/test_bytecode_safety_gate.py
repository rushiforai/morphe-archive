"""Keep receiver checks separate from the other parameter registers."""

from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from bytecode_safety_gate import scan_patches


class ReceiverCheckTests(unittest.TestCase):
    def scan(self, guard, registers="p0, v0"):
        with TemporaryDirectory() as directory:
            root = Path(directory)
            (root / "Return.kt").write_text(
                f"""fun hook(method: MutableMethod) {{
    {guard}
    val sites = instructions.filter {{ it.opcode == Opcode.RETURN }}
    method.addInstructions(index, \"\"\"
        invoke-static {{ {registers} }}, Lexample/Helper;->read(Ljava/lang/Object;I)I
    \"\"\")
}}""", encoding="utf-8")
            return scan_patches(root)

    def test_only_checked_receiver_is_guarded(self):
        check = "if (!method.isParamIntact(0)) return false"
        self.assertEqual(self.scan(check)["guarded_count"], 1)
        self.assertEqual(self.scan(check, "p0, p1")["high_risk_count"], 1)
        self.assertEqual(self.scan("// " + check)["medium_risk_count"], 1)
        self.assertEqual(self.scan(check + "\n}\nfun other() {")["medium_risk_count"], 1)


if __name__ == "__main__":
    unittest.main()
