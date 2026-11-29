"""This computer's settings for the gates, kept out of Git: gates/local.env holds NAME=value lines (folders such as
VIOLATV_TOOLS, VIOLATV_TWITCH_APKM, BUILD_TEMP and GRADLE_USER_HOME). A variable already set in the environment wins.
VIOLATV_BUNDLE_KEY names the private key that signs the patches file; its text goes to MORPHE_SIGNING_KEY, where
Morphe's build looks for it. Importing this module reads the file once."""
import os
import pathlib

FILE = pathlib.Path(__file__).resolve().parent / "local.env"


def load(file=FILE):
    if not file.exists():
        return
    for line in file.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#") and "=" in line:
            name, value = line.split("=", 1)
            os.environ.setdefault(name.strip(), value.strip())
    key = pathlib.Path(os.environ.get("VIOLATV_BUNDLE_KEY", ""))
    if os.environ.get("VIOLATV_BUNDLE_KEY") and key.is_file():
        os.environ.setdefault("MORPHE_SIGNING_KEY", key.read_text(encoding="utf-8").strip())


load()
