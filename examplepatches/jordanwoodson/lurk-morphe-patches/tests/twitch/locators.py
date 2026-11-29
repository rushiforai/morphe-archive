"""The obfuscated names the patches matched in a patched APK, from its assets/lurk/locators.json.

Keys look like twitch.match.spade_event; values are smali descriptors: a type (Ljn0;), a method
(Ljn0;->d(Ljava/lang/String;)V) or a field (Lgd9;->m:Log9;). Nothing falls back to a name written into a verifier:
an APK or apktool directory without the file, and a key it doesn't have, end the run with a message.
"""
import json
import re
import zipfile
from pathlib import Path


class Locators:
    def __init__(self, source):
        """[source] is a patched APK or its apktool output directory."""
        self.source = Path(source)
        self.values = None
        if self.source.is_dir():
            asset = self.source / "assets/lurk/locators.json"
            if asset.is_file():
                self.values = json.loads(asset.read_text())
        elif zipfile.is_zipfile(self.source):
            with zipfile.ZipFile(self.source) as z:
                if "assets/lurk/locators.json" in z.namelist():
                    self.values = json.loads(z.read("assets/lurk/locators.json"))
        if self.values is None:
            raise SystemExit(f"error: {self.source} has no assets/lurk/locators.json: not a Lurk build with its settings patch")

    def describe(self):
        return f"{len(self.values)} names from the APK's locators"

    def value(self, key):
        if key not in self.values:
            raise SystemExit(f"error: no locator {key} in {self.source}: the APK lacks the patch that records it, "
                             "or the patch no longer does")
        return self.values[key]

    def type(self, key):
        """The class of [key] (a type, or a member's defining class) without L and ;, as in smali paths."""
        return self.value(key).split("->")[0][1:-1]

    def method(self, key):
        """(class, name(parameters)return) of the method locator [key]."""
        value = self.value(key)
        if "->" not in value or "(" not in value:
            raise SystemExit(f"error: locator {key} is {value}, not a method")
        owner, signature = value.split("->", 1)
        return owner[1:-1], signature

    def field(self, key):
        """The field name of the field locator [key]."""
        value = self.value(key)
        if "->" not in value or ":" not in value:
            raise SystemExit(f"error: locator {key} is {value}, not a field")
        return value.split("->", 1)[1].split(":", 1)[0]

    def fields(self, prefix):
        """The field names of every locator under [prefix], sorted."""
        names = sorted(value.split("->", 1)[1].split(":", 1)[0] for key, value in self.values.items()
                       if key.startswith(prefix + ".") and "->" in value)
        if not names:
            raise SystemExit(f"error: no locator under {prefix} in {self.source}")
        return names

    def classes(self):
        """Every class a locator names, as its owner, a parameter or a type."""
        return {name for value in self.values.values() for name in re.findall(r"L([\w/$]+);", value)}
