from pathlib import Path
import subprocess
import tempfile
import unittest


class LayoutTests(unittest.TestCase):
    def test_feed_layout(self):
        with tempfile.TemporaryDirectory() as classes:
            root = Path(__file__).resolve().parents[1]
            subprocess.run(["javac", "--release", "8", "-d", classes,
                            root / "extensions/extension/src/main/java/local/ozon/FeedLayout.java",
                            root / "tests/FeedLayoutTest.java"], check=True)
            subprocess.run(["java", "-cp", classes, "local.ozon.FeedLayoutTest"], check=True)
