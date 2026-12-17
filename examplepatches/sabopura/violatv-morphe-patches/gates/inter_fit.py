"""Inter fit (gate F1): Twitch's views with a width made for Roobert that Inter, Nocturne's type, no longer fits.

Nocturne lays Inter over Twitch's Roobert font resources (appearance/Nocturne.java, whose FONTS this tool reads). Inter
is a little wider, so a one-line text whose width Twitch fixed (in ems, by a most, by a width, or by its parent's width)
can hold a text in Roobert and cut it in Inter. Nocturne answers that at run time (appearance/NocturneFit.java) for the
views in appearance/InterFitTable.java, which this tool writes, not a person, with the scripts letter spacing must not
move (UNSPACED). A cut view NocturneFit can't find (no id) or whose width it doesn't read (its `case`s), or an id with
two kinds of width, fails the gate.

It reads the app itself: every layout's text views (Twitch's own classes too, whose type and size their constructors
set: read from the dex), what fixes each one's width and type, the texts each shows (from the layout, and for the
views Twitch fills in code, the strings and numbers in TEXTS) in every language, and measures each in Roobert and in
Inter with the APK's own fonts (advances and kerning) at font sizes 1.0, 1.3 and 2.0, the way Android does on one
line (measured on the emulator, Android 17, 2026-12-01): each letter's advance is whole pixels (a TextView's text is
not positioned by subpixels) and kerning is not, the line height is the font's ascent and descent each rounded, a size
in sp from a layout is whole pixels, letter spacing goes to each cluster but the line's first and last, Arabic and
Devanagari (and the other scripts Minikin won't space) take none, and a bold Android makes up is no wider. A view is on
one line where its layout says at most one line, or gives it a height short of two lines (more wraps, not cuts).

A view (with an id) that holds one of Twitch's own texts in Roobert and cuts it in Inter goes in the table, with how
its width is set. Each such cut, with the widths NocturneFit may measure (the text, and for a number each form of it
with every digit the same: NocturneFit measures the one with its widest digit), goes in the extension's test resources
(inter-fit-cuts.json), where NocturneFitTableTest runs NocturneFit's own code on every one: the cuts it leaves must be
the ones inter-fit-left-cut.txt lists.

usage: python -I gates/inter_fit.py <twitch-versions.json> <folder of APKMs> <out dir> [--write] [--fonts <dir>]
         Each declared version: a report in <out dir>/<version>/inter-fit.md; the table and the cuts for all of them
         are compared with the extension's (exit 1 when they differ, when a cut view has no id, or when a view shows
         text this tool doesn't know); --write writes them into the extension instead.
       python -I gates/inter_fit.py <Twitch .apkm or .apk> <out dir> [--fonts <dir>]   (one APK: the report only)
  --fonts: a folder of Android's system fonts (Roboto and the Noto fonts), the fallback for letters Roobert or Inter
           lack; without it, VIOLATV_TOOLS/fonts/android, else Android Studio's layoutlib fonts.
Exit 0: all as it should be; 1: not; 2: nothing could be measured.
"""
from concurrent.futures import ThreadPoolExecutor
import hashlib
import io
import json
import math
import os
import pathlib
import re
import struct
import subprocess
import sys
import tempfile
import threading
import unicodedata
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "gates"))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)

from fontTools.ttLib import TTFont  # noqa: E402

SCALES = (1.0, 1.3, 2.0)
DENSITY = 2.625  # a 420 dpi phone; widths are compared in pixels as Android does
# The repository whose extension this tool reads and writes: its own, or the one VIOLATV_REPO names (a copy of gates/
# that gates/regressions.py runs elsewhere).
REPO = pathlib.Path(os.environ.get("VIOLATV_REPO", ROOT))
EXTENSION = REPO / "extensions" / "extension" / "src"
APPEARANCE = EXTENSION / "main" / "java" / "io" / "github" / "sabopura" / "violatv" / "appearance"
TABLE = APPEARANCE / "InterFitTable.java"
CUTS = EXTENSION / "test" / "resources" / "io" / "github" / "sabopura" / "violatv" / "appearance" / "inter-fit-cuts.json"



def nocturne_fonts(source=APPEARANCE / "Nocturne.java"):
    """Roobert's resources and the Inter Nocturne puts in their place, as Nocturne.FONTS says."""
    text = source.read_text(encoding="utf-8")
    block = text[text.index("String[][] FONTS"):]
    return dict(re.findall(r'\{"(roobert_\w+)", "(inter_\w+)"\}', block[:block.index("};")]))


def kinds_read(source=APPEARANCE / "NocturneFit.java"):
    """The kinds of width NocturneFit.room reads (its cases)."""
    text = source.read_text(encoding="utf-8")
    body = text[text.index("static int room("):]
    return set(re.findall(r'case "(\w+)":', body[:body.index("default:")]))


INTER_FOR = nocturne_fonts()

# Views whose text Twitch sets in code: their id, and what it puts there. "@name" is a string resource (every
# language), "#pattern" a number at its widest ("9" stands for each digit in turn), and "!" a text the user or a
# stream writes (names, titles): Twitch takes its ellipsis on purpose there, so such a text never puts a view in the
# table. A "@name" none of the declared versions has fails the gate (a renamed string would leave a view unmeasured).
TEXTS = {
    # The time live (Chronometer: h:mm:ss, mm:ss under an hour), and the time a Galaxy Z Fold7 showed cut (2026-11-30).
    "stream_uptime_label": ["#9:99:99", "#99:99:99", "#99:99", "#3:35:55"],
    # A callout's call to action above chat (the callout's own string: these are the short ones).
    "pc_cta_button_as_text": ["@follow", "@share", "@subscribe", "@private_callout_drop_ins_cta", "@private_callout_mod_view_open",
                              "@private_callout_claim_community_moment", "@creator_shoutout_callout_send_cta", "@recap_callout_edit_cta",
                              "@stream_manager_callout_cta"],
    # Its icon twin shows a drawable and no text.
    "pc_cta_button_as_icon": [],
    "subscribe_text": ["@subscribe", "@subscribed", "@gift_a_sub"],
    "follow_text": ["@follow", "@following", "@unfollow"],
    "contributor_name": ["!"],
    # A broadcaster's alerts over their game (GameBroadcastService): who followed or subscribed, and what they wrote.
    "bubble_message_text": ["!"],
    "sort_and_filter_badge": ["#9", "#99"],
    "ad_timer": ["#(99)", "#(999)"],
    # The user education card (UserEducationDialogConfig: Continue unless a card names its own, Skip).
    "education_cta": ["@continue_button"],
    "education_continue": ["@continue_button"],
    "education_skip": ["@skip"],
    "ad_in_progress_label": ["@cast_ad_label"],
    # Views without an id, by their layout: the date picker's days, years and weekdays, the fast scroll's letter.
    "layout/mtrl_calendar_day": ["#99"],
    "layout/mtrl_calendar_year": ["#9999"],
    "layout/mtrl_calendar_day_of_week": ["!W"],
    "layout/fastscroll__default_bubble": ["!W"],
    # Buttons that show only an icon in the layouts they sit in.
    "layout/mtrl_calendar_month_navigation#month_navigation_next": [],
    "layout/mtrl_calendar_month_navigation#month_navigation_previous": [],
    "layout/mtrl_picker_header_fullscreen#cancel_button": [],
}
# Names a viewer or streamer writes, made up, from short to the length that fills a narrow column.
NAMES = ["nightowl", "pixel_moth", "QuietLantern", "mossy_roadside", "aurora_tide_77", "WanderingKettle", "ember_and_willow"]


# ---- fonts -----------------------------------------------------------------------------------------------------


def rounded(value):
    """Skia's SkScalarRoundToInt, and Android's rounding of a dimension to whole pixels."""
    return int(math.floor(value + 0.5))


# Scripts whose letters join or that Minikin leaves unspaced (isScriptOkForLetterspacing): Arabic (with its
# supplements, extensions and presentation forms), Syriac (and its supplement), Thaana, NKo, Mandaic, Devanagari (and
# its extensions), Bengali, Gurmukhi, Ogham, Mongolian (and its supplement), Syloti Nagri, Phags-pa, Psalter Pahlavi,
# Hanifi Rohingya, Sharada, Tirhuta, Modi, Adlam. The table carries them to NocturneFit.spaceable.
UNSPACED = ((0x0600, 0x06FF), (0x0700, 0x074F), (0x0750, 0x077F), (0x0780, 0x07BF), (0x07C0, 0x07FF), (0x0840, 0x085F),
            (0x0860, 0x086F), (0x0870, 0x08FF), (0x0900, 0x097F), (0x0980, 0x09FF), (0x0A00, 0x0A7F), (0x1680, 0x169F),
            (0x1800, 0x18AF), (0xA800, 0xA82F), (0xA840, 0xA87F), (0xA8E0, 0xA8FF), (0xFB50, 0xFDFF), (0xFE70, 0xFEFF),
            (0x10B80, 0x10BAF), (0x10D00, 0x10D3F), (0x10EC0, 0x10EFF), (0x11180, 0x111DF), (0x11480, 0x114DF),
            (0x11600, 0x1165F), (0x11660, 0x1167F), (0x11B00, 0x11B5F), (0x1E900, 0x1E95F), (0x1EE00, 0x1EEFF))
INVISIBLE = "​‌‍‎‏⁦⁧⁨⁩‪‫‬‭‮"


def spaceable(text):
    """Whether letter spacing moves [text]'s letters: no right-to-left letter, no joining or unspaced script."""
    for char in text:
        if unicodedata.bidirectional(char) in ("R", "AL"):
            return False
        point = ord(char)
        if any(low <= point <= high for low, high in UNSPACED):
            return False
    return True


def units(text):
    """How many letter spacings a line of [text] takes: one per cluster (a letter with its marks) but the line's ends."""
    if not spaceable(text):
        return 0
    clusters = sum(1 for c in text if c not in INVISIBLE and unicodedata.category(c) not in ("Mn", "Mc", "Me", "Cf"))
    return max(0, clusters - 1)


def decimal(char):
    """[char]'s value as a decimal digit of any script (Java's Character.isDigit), or None."""
    return unicodedata.decimal(char, None)


class Font:
    """A font file's advances, pair kerning and line height: enough to measure one line as Android draws it."""

    def __init__(self, data, name):
        self.name = name
        font = TTFont(io.BytesIO(data), lazy=True)
        try:
            self.upem = font["head"].unitsPerEm
            self.cmap = dict(font.getBestCmap() or {})
            self.advance = {g: m[0] for g, m in font["hmtx"].metrics.items()}
            hhea, os2 = font["hhea"], font["OS/2"]
            if os2.fsSelection & (1 << 7):
                self.ascent, self.descent = os2.sTypoAscender, -os2.sTypoDescender
            else:
                self.ascent, self.descent = hhea.ascent, -hhea.descent
            self.weight = os2.usWeightClass
            self.pairs = []  # (first glyph -> {second glyph: value}) or class based (cov, class1, class2, values)
            if "GPOS" in font:
                self._read_kerning(font["GPOS"].table)
        finally:
            font.close()

    def _read_kerning(self, gpos):
        if not gpos.FeatureList:
            return
        lookups = set()
        for record in gpos.FeatureList.FeatureRecord:
            if record.FeatureTag == "kern":
                lookups.update(record.Feature.LookupListIndex)
        for index in sorted(lookups):
            lookup = gpos.LookupList.Lookup[index]
            for sub in lookup.SubTable:
                if lookup.LookupType == 9:
                    sub = sub.ExtSubTable
                if getattr(sub, "LookupType", 2) != 2 and lookup.LookupType != 9:
                    continue
                if not hasattr(sub, "Format") or not hasattr(sub, "Coverage"):
                    continue
                if sub.Format == 1:
                    table = {}
                    for first, pairset in zip(sub.Coverage.glyphs, sub.PairSet):
                        table[first] = {p.SecondGlyph: (p.Value1.XAdvance if p.Value1 and hasattr(p.Value1, "XAdvance") else 0)
                                        for p in pairset.PairValueRecord}
                    self.pairs.append(("glyphs", table))
                elif sub.Format == 2:
                    covered = set(sub.Coverage.glyphs)
                    class1 = sub.ClassDef1.classDefs if sub.ClassDef1 else {}
                    class2 = sub.ClassDef2.classDefs if sub.ClassDef2 else {}
                    values = [[(r.Value1.XAdvance if r.Value1 and hasattr(r.Value1, "XAdvance") else 0) for r in c1.Class2Record]
                              for c1 in sub.Class1Record]
                    self.pairs.append(("classes", (covered, class1, class2, values)))

    def kern(self, first, second):
        for kind, table in self.pairs:
            if kind == "glyphs":
                row = table.get(first)
                if row is not None and second in row:
                    return row[second]
                if row is not None:
                    continue
            else:
                covered, class1, class2, values = table
                if first not in covered:
                    continue
                return values[class1.get(first, 0)][class2.get(second, 0)]
        return 0

    def glyph(self, char):
        return self.cmap.get(ord(char))

    def line_height(self, px):
        """TextView's line height at a text size of [px]: Paint.getFontMetricsInt rounds the ascent and the descent."""
        return rounded(self.descent * px / self.upem) - rounded(-self.ascent * px / self.upem)


def cjk(char):
    point = ord(char)
    return (0x2E80 <= point <= 0x9FFF or 0xAC00 <= point <= 0xD7AF or 0xF900 <= point <= 0xFAFF or 0xFF00 <= point <= 0xFF60
            or 0x3000 <= point <= 0x303F)


class Type:
    """A font and the system's fallbacks, measuring a line as Minikin does: each run of letters in the first font
    that has them, each letter's advance in whole pixels, kerned within the run, plus the letter spacing for each
    cluster but the line's ends."""

    def __init__(self, font, fallbacks):
        self.font = font
        self.fallbacks = fallbacks

    def width(self, text, px, spacing=0.0):
        total = 0.0
        last = None
        for char in text:
            if char in INVISIBLE:
                continue
            owner = self.font if self.font.glyph(char) else next((f for f in self.fallbacks if f.glyph(char)), None)
            if owner is None:
                # Noto Sans CJK's letters are a full em; another letter no font here has is the same on both sides.
                total += rounded((1.0 if cjk(char) else 0.6) * px)
                last = None
                continue
            glyph = owner.glyph(char)
            total += rounded(owner.advance.get(glyph, 0) * px / owner.upem)
            if last is not None and last[0] is owner:
                total += owner.kern(last[1], glyph) * px / owner.upem
            last = (owner, glyph)
        return total + units(text) * spacing * px


def forms(text):
    """[text] with every digit as the same digit of its own script, each of the ten (none without digits): one of them
    is the form NocturneFit measures a number by, its digits at their widest."""
    if not any(decimal(c) is not None for c in text):
        return []
    return ["".join(c if decimal(c) is None else chr(ord(c) - decimal(c) + d) for c in text) for d in range(10)]


# ---- the APK's resources ---------------------------------------------------------------------------------------


def aapt2():
    tools = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ.get("LOCALAPPDATA", "")) / "Android" / "Sdk")) / "build-tools"
    found = sorted((p for p in tools.glob("*/aapt2*") if p.suffix in ("", ".exe")), key=lambda p: [int(x) if x.isdigit() else 0 for x in p.parent.name.split(".")])
    if not found:
        raise SystemExit("inter_fit: no aapt2 under ANDROID_HOME/build-tools")
    return str(found[-1])


def platform_jar():
    platforms = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ.get("LOCALAPPDATA", "")) / "Android" / "Sdk")) / "platforms"
    jars = sorted(platforms.glob("android-*/android.jar"), key=lambda p: [int(x) if x.isdigit() else 0 for x in re.split(r"[-.]", p.parent.name)])
    if not jars:
        raise SystemExit("inter_fit: no android.jar under ANDROID_HOME/platforms")
    return str(jars[-1])


RESOURCE = re.compile(r"^    resource (0x[0-9a-f]{8}) (\w+)/(\S+)")
CONFIG = re.compile(r"^      \(([^)]*)\) (.*)$")
ITEM = re.compile(r"^        (?:(\w+)\()?(0x[0-9a-f]{8})\)?=(.*)$")


def unquote(value):
    if value.startswith("(file) "):
        return value[len("(file) "):].split(" type=")[0]
    if value.startswith("(styled string) "):
        value = value[len("(styled string) "):]
        value = value[:value.rfind('"') + 1] if '"' in value else value
    if len(value) >= 2 and value[0] == '"' and value[-1] == '"':
        value = value[1:-1].replace('\\"', '"').replace("\\n", "\n").replace("\\'", "'").replace("\\\\", "\\")
    return value


class Resources:
    """The app's resource table as aapt2 prints it: names by id, values by configuration, styles with their parents."""

    def __init__(self, dump, framework_dump):
        self.name_of = {}  # id -> "type/name"
        self.values = {}  # "type/name" -> {config: value}
        self.styles = {}  # "style/name" -> (parent "style/name" or None, {attr name: value})
        self.attr_name = {}  # attr id -> name (framework and app)
        for line in framework_dump.splitlines():
            m = RESOURCE.match(line)
            if m and m.group(2) == "attr":
                self.attr_name[int(m.group(1), 16)] = m.group(3)
        current = None
        style = None
        for line in dump.splitlines():
            m = RESOURCE.match(line)
            if m:
                current = f"{m.group(2)}/{m.group(3)}"
                self.name_of[int(m.group(1), 16)] = current
                if m.group(2) == "attr":
                    self.attr_name[int(m.group(1), 16)] = m.group(3)
                self.values.setdefault(current, {})
                style = None
                continue
            m = CONFIG.match(line)
            if m and current:
                config, value = m.group(1), m.group(2)
                if value.startswith("(style)"):
                    parent = re.search(r"parent=(style/\S+)", value)
                    style = {}
                    if config == "":
                        self.styles[current] = (parent.group(1) if parent else None, style)
                    else:
                        style = {}  # night or other configurations: Twitch's widths are the same in both
                    continue
                style = None
                self.values[current][config] = unquote(value)
                continue
            m = ITEM.match(line)
            if m and style is not None:
                attr = self.attr_name.get(int(m.group(2), 16), m.group(1) or m.group(2))
                style.setdefault(attr, m.group(3))

    def style_chain(self, name):
        seen = 0
        while name and name in self.styles and seen < 40:
            yield name
            name = self.styles[name][0]
            seen += 1

    def style_value(self, name, attr):
        for style in self.style_chain(name):
            items = self.styles[style][1]
            if attr in items:
                return items[attr]
        return None

    def default(self, name):
        """[name]'s value in the default configuration (or the first one)."""
        values = self.values.get(name, {})
        if "" in values:
            return values[""]
        return next(iter(values.values()), None)

    def dimension(self, value, scale):
        """[value] in pixels at font scale [scale]: "12.000000sp", "@dimen/x", or None."""
        seen = 0
        while value and value.startswith("@") and seen < 10:
            value = self.default(value[1:])
            seen += 1
        if not value:
            return None
        m = re.match(r"^(-?[\d.]+)(sp|dp|dip|px)$", value)
        if not m:
            return None
        number = float(m.group(1))
        if m.group(2) == "sp":
            return number * scale * DENSITY
        if m.group(2) == "px":
            return number
        return number * DENSITY

    def pixels(self, value, scale):
        """[value] in whole pixels, as Android's getDimensionPixelSize rounds it (a size that isn't 0 is at least 1)."""
        px = self.dimension(value, scale) if value else None
        if px is None:
            return None
        whole = rounded(px) if px >= 0 else -rounded(-px)
        return whole if whole != 0 or px == 0 else (1 if px > 0 else -1)

    def strings(self, name):
        """Every language's text of the string [name] ({config: text})."""
        return {config: text for config, text in self.values.get(f"string/{name}", {}).items() if config == "" or re.fullmatch(r"[a-z]{2,3}(-r[A-Z]{2}|-[a-zA-Z]+)?", config)}


# ---- binary XML -----------------------------------------------------------------------------------------------


def string_pool(data, offset):
    _, header, size = struct.unpack_from("<HHI", data, offset)
    count, _, flags, start, _ = struct.unpack_from("<IIIII", data, offset + 8)
    utf8 = flags & 0x100
    offsets = struct.unpack_from(f"<{count}I", data, offset + header)
    strings = []
    base = offset + start
    for o in offsets:
        p = base + o
        if utf8:
            n = data[p]
            p += 2 if n & 0x80 else 1
            n = data[p]
            if n & 0x80:
                n = ((n & 0x7F) << 8) | data[p + 1]
                p += 2
            else:
                p += 1
            strings.append(data[p:p + n].decode("utf-8", "replace"))
        else:
            n = struct.unpack_from("<H", data, p)[0]
            p += 2
            if n & 0x8000:
                n = ((n & 0x7FFF) << 16) | struct.unpack_from("<H", data, p)[0]
                p += 2
            strings.append(data[p:p + 2 * n].decode("utf-16-le", "replace"))
    return strings, offset + size


RADIX = (1.0 / 256, 1.0 / 32768, 1.0 / 8388608, 1.0 / 2147483648)
UNITS = ("px", "dp", "sp", "pt", "in", "mm")


def value_text(kind, data, strings, raw, resources):
    if kind == 0x03:
        return strings[raw] if raw != 0xFFFFFFFF else ""
    if kind == 0x01:
        return "@" + resources.name_of.get(data, f"0x{data:08x}") if data else "@null"
    if kind == 0x02:
        return "?" + resources.name_of.get(data, f"0x{data:08x}")
    if kind == 0x05:
        signed = data - (1 << 32) if data & 0x80000000 else data
        return f"{(signed & ~0xFF) * RADIX[(data >> 4) & 3]:.6f}{UNITS[data & 0xF]}"
    if kind == 0x12:
        return "true" if data else "false"
    if kind in (0x10,):
        return str(data - (1 << 32) if data & 0x80000000 else data)
    if kind == 0x04:
        return str(struct.unpack("<f", struct.pack("<I", data))[0])
    return f"0x{data:08x}"


class Element:
    def __init__(self, tag, attrs, parent):
        self.tag = tag
        self.attrs = attrs
        self.parent = parent
        self.children = []


def read_layout(data, resources):
    """The root element of the compiled layout [data], each attribute by name with its value as aapt2 writes it."""
    strings, ids = [], []
    offset = 8
    root = None
    stack = []
    while offset < len(data):
        kind, header, size = struct.unpack_from("<HHI", data, offset)
        if kind == 0x0001:
            strings, _ = string_pool(data, offset)
        elif kind == 0x0180:
            ids = struct.unpack_from(f"<{(size - header) // 4}I", data, offset + header)
        elif kind == 0x0102:
            _, name, start, attr_size, count = struct.unpack_from("<IIHHH", data, offset + 16)
            attrs = {}
            for i in range(count):
                p = offset + 16 + start + i * attr_size
                _, attr, raw, _, _, vkind, vdata = struct.unpack_from("<IIIHBBI", data, p)
                attr_id = ids[attr] if attr < len(ids) else 0
                key = resources.attr_name.get(attr_id, strings[attr] if attr < len(strings) else str(attr))
                attrs[key] = value_text(vkind, vdata, strings, raw, resources)
            element = Element(strings[name], attrs, stack[-1] if stack else None)
            if stack:
                stack[-1].children.append(element)
            else:
                root = element
            stack.append(element)
        elif kind == 0x0103:
            stack.pop()
        offset += size
    return root


# ---- the dex: Twitch's own text views ---------------------------------------------------------------------------


def uleb(data, p):
    result = shift = 0
    while True:
        byte = data[p]
        p += 1
        result |= (byte & 0x7F) << shift
        if byte < 0x80:
            return result, p
        shift += 7


# The framework's and AndroidX's text views a class of Twitch's may extend (EditText is not one: it is typed in).
TEXT_BASES = {"Landroid/widget/TextView;", "Landroid/widget/Button;", "Landroid/widget/Chronometer;", "Landroid/widget/CheckBox;",
              "Landroid/widget/RadioButton;", "Landroid/widget/Switch;", "Landroidx/appcompat/widget/AppCompatTextView;",
              "Landroidx/appcompat/widget/AppCompatButton;", "Landroidx/appcompat/widget/AppCompatCheckBox;",
              "Landroidx/appcompat/widget/AppCompatRadioButton;", "Landroidx/appcompat/widget/SwitchCompat;",
              "Lcom/google/android/material/button/MaterialButton;", "Lcom/google/android/material/textview/MaterialTextView;",
              "Lcom/google/android/material/chip/Chip;"}


class Dex:
    """The classes of an APK's dex files: each one's superclass, and what its constructors load (a font resource,
    and the dimension it hands setTextSize), read from their code's constants and calls."""

    def __init__(self, apk_zip, resources):
        self.supers = {}
        self.made = {}  # class descriptor -> {"font": name or None, "size": "dimen/name" or None}
        for name in sorted(n for n in apk_zip.namelist() if re.fullmatch(r"classes\d*\.dex", n)):
            self._read(apk_zip.read(name), resources)

    def _read(self, data, resources):
        (string_size, string_off, type_size, type_off, _, _, _, _, method_size, method_off, class_size, class_off) = \
            struct.unpack_from("<12I", data, 0x38)

        def string(i):
            p = struct.unpack_from("<I", data, string_off + 4 * i)[0]
            _, p = uleb(data, p)
            return data[p:data.index(b"\0", p)].decode("utf-8", "replace")

        def type_name(i):
            return string(struct.unpack_from("<I", data, type_off + 4 * i)[0])

        def method_name(i):
            return string(struct.unpack_from("<I", data, method_off + 8 * i + 4)[0])

        for c in range(class_size):
            class_idx, _, super_idx, _, _, _, data_off, _ = struct.unpack_from("<8I", data, class_off + 32 * c)
            descriptor = type_name(class_idx)
            if super_idx != 0xFFFFFFFF:
                self.supers[descriptor] = type_name(super_idx)
            if not data_off:
                continue
            p = data_off
            statics, p = uleb(data, p)
            instances, p = uleb(data, p)
            directs, p = uleb(data, p)
            _, p = uleb(data, p)
            for _ in range(2 * (statics + instances)):
                _, p = uleb(data, p)
            method = 0
            found = {"font": None, "size": None}
            for _ in range(directs):
                diff, p = uleb(data, p)
                _, p = uleb(data, p)
                code, p = uleb(data, p)
                method += diff
                if not code or method_name(method) != "<init>":
                    continue
                size = struct.unpack_from("<I", data, code + 12)[0]
                insns = struct.unpack_from(f"<{size}H", data, code + 16)
                dimens, sets_size = [], False
                for i, unit in enumerate(insns):
                    op = unit & 0xFF
                    if op == 0x14 and i + 2 < len(insns):  # const vAA, #+BBBBBBBB
                        named = resources.name_of.get(insns[i + 1] | insns[i + 2] << 16, "")
                        if named.startswith("font/") and found["font"] is None:
                            found["font"] = named[len("font/"):]
                        elif named.startswith("dimen/"):
                            dimens.append(named)
                    elif 0x6E <= op <= 0x72 and i + 1 < len(insns) and insns[i + 1] < method_size:  # invoke-kind
                        sets_size |= method_name(insns[i + 1]) == "setTextSize"
                if sets_size and len(set(dimens)) == 1:
                    found["size"] = dimens[0]
            if found["font"] or found["size"]:
                self.made[descriptor] = found

    def text_class(self, tag):
        """Whether the class [tag] of a layout is a text view (and not one the user types in)."""
        descriptor = "L" + tag.replace(".", "/") + ";"
        for _ in range(20):
            if descriptor in TEXT_BASES:
                return True
            if descriptor is None or "EditText" in descriptor:
                return False
            descriptor = self.supers.get(descriptor)
        return False

    def own(self, tag, what):
        """What the constructors of [tag] (or of its nearest superclass of Twitch's that sets it) load: "font" or "size"."""
        descriptor = "L" + tag.replace(".", "/") + ";"
        for _ in range(20):
            if descriptor is None:
                return None
            value = self.made.get(descriptor, {}).get(what)
            if value:
                return value
            descriptor = self.supers.get(descriptor)
        return None


# ---- views ------------------------------------------------------------------------------------------------------


TEXT_CLASSES = re.compile(r"^(TextView|Button|Chronometer|CheckBox|RadioButton|Switch)$")
# Buttons that hold an image, not text.
IMAGE_CLASSES = re.compile(r"(ImageButton|MediaRouteButton|FloatingActionButton|ExpandCollapseButton)$")
WRAP, MATCH = "-2", "-1"


class View:
    """One text view of a layout with what decides its width and type, resolved as TextView would."""

    def __init__(self, layout, element, resources, theme, dex):
        self.layout = layout
        self.element = element
        self.r = resources
        self.theme = theme
        self.dex = dex
        self.id = element.attrs.get("id", "")[len("@id/"):] if element.attrs.get("id", "").startswith("@id/") else ""
        self.style = element.attrs.get("style", "")[1:] if element.attrs.get("style", "").startswith("@style/") else None

    def get(self, attr, text_appearance=True):
        """[attr] as TextView reads it: the view's own, its style's, then its text appearance's, then the theme's."""
        if attr in self.element.attrs:
            return self.element.attrs[attr]
        if self.style:
            value = self.r.style_value(self.style, attr)
            if value is not None:
                return value
        if text_appearance:
            appearance = self.get("textAppearance", text_appearance=False)
            if appearance and appearance.startswith("@style/"):
                value = self.r.style_value(appearance[1:], attr)
                if value is not None:
                    return value
        return self.r.style_value(self.theme, attr) if attr in ("fontFamily",) else None

    def font(self):
        """The font resource this view's text takes ("roobert_semibold", "inter_regular", ...) or None for the system's.
        A class of Twitch's that loads a font in its constructor sets it over the layout's."""
        own = self.dex.own(self.element.tag, "font") if "." in self.element.tag else None
        if own:
            return own
        value = self.get("fontFamily")
        return value[len("@font/"):] if value and value.startswith("@font/") else None

    def text_size(self, scale):
        """The text size in pixels: a layout's or style's in whole pixels (TextView reads getDimensionPixelSize), a
        constructor's as it is (setTextSize with getDimension)."""
        own = self.dex.own(self.element.tag, "size") if "." in self.element.tag else None
        if own:
            return self.r.dimension("@" + own, scale)
        value = self.get("textSize")
        return float(self.r.pixels(value, scale) if value else rounded(14 * scale * DENSITY))

    def single_line(self):
        if self.get("singleLine") == "true":
            return True
        return any(self.get(attr) == "1" for attr in ("maxLines", "lines"))

    def height(self, scale):
        """The view's height in pixels at font scale [scale] where its layout fixes one, else 0."""
        value = self.element.attrs.get("layout_height", "")
        px = self.r.pixels(value, scale) if value not in (MATCH, WRAP, "") else None
        return px if px and px > 0 else 0

    def one_line(self, scale, line_height):
        """Whether its text shows on one line at [scale]: at most one line, or a height short of two of [line_height]
        (a taller one wraps a long text rather than cut it, as NocturneFit.qualifies reads it)."""
        return self.single_line() or 0 < self.height(scale) < 2 * line_height

    def paddings(self):
        """Its left and right padding in pixels as View reads them: padding over all, else paddingHorizontal over
        paddingLeft and paddingRight, and paddingStart and paddingEnd over those (left to right)."""
        def px(attr):
            value = self.get(attr, text_appearance=False)
            return self.r.pixels(value, 1.0) if value is not None else None
        every, across = px("padding"), px("paddingHorizontal")
        if every is not None:
            return every, every
        left = across if across is not None else px("paddingLeft") or 0
        right = across if across is not None else px("paddingRight") or 0
        start, end = px("paddingStart"), px("paddingEnd")
        return (start if start is not None else left), (end if end is not None else right)

    def compound(self, drawables):
        """Its compound padding on the left and right: its padding, and a drawable and its padding on that side."""
        left, right = self.paddings()
        gap = self.r.pixels(self.get("drawablePadding", text_appearance=False) or "", 1.0) or 0
        for side, attrs in ((0, ("drawableStart", "drawableLeft")), (1, ("drawableEnd", "drawableRight"))):
            for attr in attrs:
                value = self.get(attr, text_appearance=False)
                if value and value.startswith("@drawable/"):
                    width = drawables(value[len("@drawable/"):]) + gap
                    left, right = (left + width, right) if side == 0 else (left, right + width)
                    break
        return left, right

    def margins(self):
        def px(attr):
            value = self.element.attrs.get(attr)
            return self.r.pixels(value, 1.0) if value is not None else None
        across = px("layout_marginHorizontal")
        left = across if across is not None else px("layout_marginLeft") or 0
        right = across if across is not None else px("layout_marginRight") or 0
        start, end = px("layout_marginStart"), px("layout_marginEnd")
        return (start if start is not None else left), (end if end is not None else right)

    def width(self, scale, line_height, drawables):
        """How the layout fixes the width (a kind of InterFitTable), the room for the text in pixels at font scale
        [scale] (with [line_height] for ems), and the numbers the room comes from; or (None, None, None)."""
        left, right = self.compound(drawables)
        own = {"padding": [left, right]}
        value = self.element.attrs.get("layout_width", "")
        px = self.r.pixels(value, scale) if value and value not in (MATCH, WRAP) else None
        if px and px > 0:
            return "width", px - left - right, {**own, "width": px}
        for attr in ("ems", "maxEms"):
            value = self.get(attr, text_appearance=False)
            if value and value.lstrip("-").isdigit() and int(value) > 0:
                return "ems", int(value) * line_height - left - right, {**own, "ems": int(value), "line": line_height}
        value = self.get("maxWidth", text_appearance=False)
        px = self.r.pixels(value, scale) if value else None
        if px and px > 0:
            return "maxWidth", px - left - right, {**own, "maxWidth": px}
        value = self.element.attrs.get("layout_constraintWidth_max")
        px = self.r.pixels(value, scale) if value else None
        if px and px > 0:
            return "constraintMax", px - left - right, {**own, "constraintMax": px}
        parent = self.element.parent
        if parent is not None and self.element.attrs.get("layout_width", "") in (MATCH, WRAP, "0.000000dp", "0.000000px"):
            width = parent.attrs.get("layout_width", "")
            px = self.r.pixels(width, scale) if width not in (MATCH, WRAP, "") else None
            # The text has its parent's whole width only where nothing beside it shares the width.
            alone = len(parent.children) == 1 or parent.tag.endswith("FrameLayout") or (
                parent.tag.endswith("LinearLayout") and parent.attrs.get("orientation") == "1")
            if px and px > 0 and alone:
                outer = View(self.layout, parent, self.r, self.theme, self.dex).paddings()
                margins = self.margins()
                room = px - outer[0] - outer[1] - margins[0] - margins[1] - left - right
                return "parent", room, own
        return None, None, None

    def spacing(self):
        value = self.get("letterSpacing")
        try:
            return float(value) if value else 0.0
        except ValueError:
            return 0.0

    def all_caps(self):
        return self.get("textAllCaps") == "true"


def texts_of(view, resources):
    """The texts [view] shows: (label, {config: text}) for each, and the strings it names that the APK hasn't; or
    (None, []) when Twitch sets them in code and TEXTS doesn't say."""
    text = view.element.attrs.get("text")
    known = TEXTS.get(f"{view.layout}#{view.id}", TEXTS.get(view.id)) if view.id else TEXTS.get(view.layout)
    if text:
        own = [(text[1:], resources.strings(text[len("@string/"):]))] if text.startswith("@string/") else [(repr(text), {"": text})]
        extra = [e for e in known or [] if not text.startswith("@string/") or e != "@" + text[len("@string/"):]]
        more, missing = texts_of_entries(extra, resources)
        return own + more, missing
    if known is None and view.element.tag in ("CheckBox", "RadioButton"):
        return [], []  # a box without a label
    if known is None:
        return None, []
    return texts_of_entries(known, resources)


def texts_of_entries(known, resources):
    out, missing = [], []
    for entry in known:
        if entry.startswith("@"):
            strings = resources.strings(entry[1:])
            if strings:
                out.append((entry, strings))
            else:
                missing.append(entry)
        elif entry.startswith("#"):
            out.append((entry, {"": entry[1:]}))
        elif entry == "!":
            out += [("!name", {"": name}) for name in NAMES]
        elif entry.startswith("!"):
            out.append(("!", {"": entry[1:]}))
    return out, missing


# ---- measuring ------------------------------------------------------------------------------------------------


def fits(width, room):
    """Whether a line [width] wide fits [room] whole pixels: BoringLayout takes the width's ceiling."""
    return math.ceil(round(width, 3)) <= room


def measure(view, label, config, text, scale, roobert, inter, drawables):
    size = view.text_size(scale)
    if view.all_caps():
        text = text.upper()
    spacing = view.spacing()
    kind, room_r, _ = view.width(scale, roobert.font.line_height(size), drawables)
    _, room_i, made = view.width(scale, inter.font.line_height(size), drawables)
    if kind is None or not view.one_line(scale, inter.font.line_height(size)):
        return None
    width_r = roobert.width(text, size, spacing)
    width_i = inter.width(text, size, spacing)
    row = {
        "layout": view.layout, "id": view.id or "(no id)", "kind": kind, "font": view.font(), "label": label,
        "config": config or "default", "text": text, "scale": scale, "size": size, "spacing": spacing,
        "room_roobert": room_r, "room": room_i, "roobert": round(width_r, 2), "inter": round(width_i, 2),
        "fits_roobert": fits(width_r, room_r), "fits_inter": fits(width_i, room_i), "spaceable": spaceable(text),
        "user": label.startswith("!"),
        "maxLines": 1 if view.single_line() else 0, "height": view.height(scale), "line": inter.font.line_height(size), **made,
    }
    if row["fits_roobert"] and not row["fits_inter"]:
        # What NocturneFit may measure for this text: the text, or its forms (each a width without spacing and the
        # spacings it takes), and the digits it picks the widest of.
        widths = {each: [round(inter.width(each, size), 4), units(each)] for each in [text] + forms(text)}
        digits = {}
        for char in text:
            value = decimal(char)
            if value is not None:
                zero = ord(char) - value
                digits.update({chr(zero + d): round(inter.width(chr(zero + d), size), 4) for d in range(10)})
        row["widths"] = widths
        row["digits"] = digits
        row["closer"] = round((width_i - room_i) / (size * max(1, units(text))), 4)
    return row


def load(apk_path):
    if apk_path.suffix == ".apkm":
        with zipfile.ZipFile(apk_path) as bundle:
            return bundle.read("base.apk")
    return apk_path.read_bytes()


STUDIO_FONTS = pathlib.Path("C:/Program Files/Android/Android Studio/plugins/design-tools/resources/layoutlib/data/fonts")
# Android's fallbacks for the letters a font lacks, in the order the system tries them (Roboto first; CJK is
# measured as a full em, as Noto Sans CJK draws it).
FALLBACKS = ("Roboto-Regular.ttf", "NotoNaskhArabic-Regular.ttf", "NotoSansHebrew-Regular.ttf", "NotoSansThai-Regular.ttf",
             "NotoSansDevanagari-VF.ttf", "NotoSansBengali-VF.ttf", "NotoSansTamil-VF.ttf", "NotoSansArmenian-VF.ttf",
             "NotoSansGeorgian-VF.ttf", "NotoSansKhmer-VF.ttf", "NotoSansLao-Regular.ttf", "NotoSansMyanmar-Regular.otf",
             "NotoSansSinhala-VF.ttf", "NotoSansTelugu-VF.ttf", "NotoSansKannada-VF.ttf", "NotoSansMalayalam-VF.ttf",
             "NotoSansGujarati-Regular.ttf", "NotoSansGurmukhi-VF.ttf", "NotoSansEthiopic-VF.ttf")


class System:
    """Android's fallback fonts from [folder], each variable one at the weight of the font that falls back to it."""

    def __init__(self, folder, cache_dir=None):
        self.folder = folder
        self.by_weight = {}
        self._lock = threading.Lock()
        if cache_dir is not None:
            self.cache_dir = pathlib.Path(cache_dir) if cache_dir else None
        elif os.environ.get("VIOLATV_NO_FONT_CACHE"):
            self.cache_dir = None
        else:
            self.cache_dir = pathlib.Path(os.environ.get("BUILD_TEMP", ROOT / "build" / "tmp")) / "violatv-inter-fit-fonts"

    def _instantiated_bytes(self, raw, weight):
        digest = hashlib.sha256(raw).hexdigest()[:16]
        cached = self.cache_dir / f"{digest}-w{weight}.ttf" if self.cache_dir else None
        if cached and cached.is_file() and cached.stat().st_size > 0:
            return cached.read_bytes()
        font = TTFont(io.BytesIO(raw), lazy=True)
        try:
            from fontTools.varLib import instancer
            axes = {a.axisTag: a.defaultValue for a in font["fvar"].axes}
            if "wght" in axes:
                low, high = [(a.minValue, a.maxValue) for a in font["fvar"].axes if a.axisTag == "wght"][0]
                axes["wght"] = min(high, max(low, weight))
            inst = instancer.instantiateVariableFont(font, axes)
            buffer = io.BytesIO()
            inst.save(buffer)
            data = buffer.getvalue()
        finally:
            font.close()
        if cached:
            self.cache_dir.mkdir(parents=True, exist_ok=True)
            tmp = self.cache_dir / f".{cached.name}.{os.getpid()}.{threading.get_ident()}"
            tmp.write_bytes(data)
            try:
                os.replace(tmp, cached)
            except OSError:
                tmp.unlink(missing_ok=True)
        return data

    def at(self, weight):
        with self._lock:
            if weight not in self.by_weight:
                fonts = []
                for name in FALLBACKS:
                    path = self.folder / name if self.folder else None
                    if not path or not path.exists():
                        continue
                    raw = path.read_bytes()
                    probe = TTFont(io.BytesIO(raw), lazy=True)
                    has_fvar = "fvar" in probe
                    probe.close()
                    if has_fvar:
                        fonts.append(Font(self._instantiated_bytes(raw, weight), name))
                    else:
                        fonts.append(Font(raw, name))
                self.by_weight[weight] = fonts
            return self.by_weight[weight]


def system_folder(given):
    for folder in (given, pathlib.Path(os.environ.get("VIOLATV_TOOLS", ROOT.parent / "violatv-tools")) / "fonts" / "android", STUDIO_FONTS):
        if folder and (folder / "Roboto-Regular.ttf").exists():
            return folder
    return None


def dump_of(apk, tool, temp):
    """aapt2's dump of [apk]'s resources, read from a copy in a folder of this call's own under [temp]: two gate runs
    at the same moment share BUILD_TEMP."""
    with tempfile.TemporaryDirectory(prefix="inter-fit-", dir=temp) as work:
        base = pathlib.Path(work) / "base.apk"
        base.write_bytes(apk)
        return subprocess.run([tool, "dump", "resources", str(base)], capture_output=True, text=True, encoding="utf-8", check=True).stdout


def scan(apk, fallbacks, framework=None):
    """Every text view of [apk] in a Roobert Nocturne replaces, whose width the layout fixes and that shows one line:
    (rows of view, text and font scale; views of unknown text; strings named but missing; views seen)."""
    tool = aapt2()
    temp = pathlib.Path(os.environ.get("BUILD_TEMP", ROOT / "build" / "tmp"))
    temp.mkdir(parents=True, exist_ok=True)
    dump = dump_of(apk, tool, temp)
    if framework is None:
        framework = subprocess.run([tool, "dump", "resources", platform_jar()], capture_output=True, text=True, encoding="utf-8").stdout
    resources = Resources(dump, framework)
    fonts = {}
    with zipfile.ZipFile(io.BytesIO(apk)) as z:
        dex = Dex(z, resources)

        def font(name):
            if name not in fonts:
                path = resources.default(f"font/{name}")
                fonts[name] = Font(z.read(path), name) if path and not path.endswith(".xml") else None
            return fonts[name]

        def drawables(name):
            path = resources.default(f"drawable/{name}")
            if not path or not path.endswith(".xml"):
                return 0
            pending = [read_layout(z.read(path), resources)]
            while pending:
                element = pending.pop(0)
                if "width" in element.attrs:
                    return resources.pixels(element.attrs["width"], 1.0) or 0
                pending.extend(element.children)
            return 0

        theme = "style/Theme.TwitchBase"
        rows, unknown, missing, seen = [], [], [], []
        for name in sorted(n for n in z.namelist() if re.match(r"res/layout[^/]*/[^/]+\.xml$", n)):
            root = read_layout(z.read(name), resources)
            layout = name[len("res/"):-len(".xml")]
            pending = [root]
            while pending:
                element = pending.pop()
                pending.extend(element.children)
                tag = element.tag
                if IMAGE_CLASSES.search(tag) or "EditText" in tag:
                    continue
                if not (TEXT_CLASSES.match(tag) if "." not in tag else dex.text_class(tag)):
                    continue
                view = View(layout, element, resources, theme, dex)
                family = view.font()
                if family not in INTER_FOR or not (view.single_line() or view.height(1.0)):
                    continue
                kind, _, _ = view.width(1.0, 40, drawables)
                if kind is None:
                    continue
                texts, absent = texts_of(view, resources)
                where = {"layout": layout, "id": view.id or "(no id)", "font": family, "kind": kind}
                seen.append({**where, "texts": "set in code, unknown" if texts is None else ", ".join(label for label, _ in texts) or "none (an icon)"})
                missing += [{**where, "string": entry} for entry in absent]
                if texts is None:
                    unknown.append(where)
                    continue
                roobert = Type(font(family), fallbacks.at(font(family).weight))
                inter = Type(font(INTER_FOR[family]), fallbacks.at(font(INTER_FOR[family]).weight))
                for label, strings in texts:
                    for config, text in strings.items():
                        # A number: each of its digits as each digit in turn ("1:11:11" to "9:99:99").
                        shown = list(dict.fromkeys(text.replace("9", str(d)) for d in range(10))) if label.startswith("#") else [text]
                        for each in shown:
                            for scale in SCALES:
                                row = measure(view, label, config, each, scale, roobert, inter, drawables)
                                if row:
                                    rows.append(row)
    return rows, unknown, missing, seen


def cuts_of(rows):
    """The rows that fit in Roobert and are cut in Inter."""
    return [r for r in rows if r["fits_roobert"] and not r["fits_inter"]]


def table_of(rows):
    """The table's views: (id, kind) of each view with a cut of one of Twitch's own texts."""
    return sorted({(r["id"], r["kind"]) for r in cuts_of(rows) if not r["user"] and r["id"] != "(no id)"})


def problems_of(rows, unknown, read=None):
    """What fails the gate: a view of unknown text, a cut view that can't be named or whose width NocturneFit doesn't
    read ([read]: NocturneFit.room's kinds), and an id the table would give two kinds of width (NocturneFit keeps one)."""
    read = kinds_read() if read is None else read
    found = [f"{u['layout']} {u['id']}: Twitch sets its text in code; TEXTS doesn't say what" for u in unknown]
    for r in cuts_of(rows):
        if r["user"]:
            continue
        if r["id"] == "(no id)":
            found.append(f"{r['layout']}: a view without an id cuts {r['text']!r} in Inter, and NocturneFit finds views by id")
        elif r["kind"] not in read:
            found.append(f"{r['layout']} {r['id']}: its width is fixed by {r['kind']}, which NocturneFit.room doesn't read")
    table = table_of(rows)
    for id_ in sorted({i for i, _ in table}):
        kinds = [k for i, k in table if i == id_]
        if len(kinds) > 1:
            found.append(f"{id_}: its width is fixed by {' and by '.join(kinds)} where it is cut, and NocturneFit reads one kind")
    return sorted(set(found))


def missing_everywhere(absent, names):
    """The strings TEXTS names that none of the versions has ([absent]: each version's (layout, id, string) missing).
    A string one version lacks may be newer or older than it; one that none of them has is a name gone wrong."""
    gone = set.intersection(*absent) if absent else set()
    return [f"{layout} {id_}: {string} is in none of Twitch {', '.join(names)} (TEXTS names it)" for layout, id_, string in sorted(gone)]


def report(version, rows, unknown, missing, seen, out):
    cuts = cuts_of(rows)
    ours = [r for r in cuts if not r["user"]]
    parts = sorted({(r["layout"], r["id"]) for r in ours})
    left = [r for r in ours if not r["spaceable"]]
    lines = [
        f"# Inter fit: Twitch {version}",
        "",
        f"Views in a Roobert that Nocturne replaces, of a width the layout fixes, on one line: {len(seen)}. Pairs of view and "
        f"text measured (every language, font scale {', '.join(str(s) for s in SCALES)}): {len(rows)}.",
        f"Fit in Roobert and cut in Inter: {len(ours)} of Twitch's own texts in {len(parts)} views (the table), and "
        f"{len(cuts) - len(ours)} names or titles people write (Twitch's ellipsis, left as it is). Of those in the table, "
        f"{len(left)} are right to left or in a script letter spacing can't close (Twitch's spacing stays: they may be cut).",
        f"Views whose text Twitch sets in code and this tool doesn't know: {len(unknown)}. Strings named but missing: {len(missing)}.",
        "",
        "Widths in pixels at 420 dpi; room is the width for the text (padding and drawables taken off); closer is the",
        "spacing in ems a cut needs at the least. NocturneFitTableTest runs NocturneFit's own code on each: it fits all but",
        "those inter-fit-left-cut.txt lists (a number is fitted by its form, every digit its widest).",
        "",
        "## Cut in Inter",
        "",
        "| view | width | text | scale | room | Roobert | Inter | closer |",
        "|---|---|---|---|---|---|---|---|",
    ]
    for r in sorted(cuts, key=lambda r: (r["user"], r["layout"], r["id"], r["label"], r["config"], r["scale"])):
        note = "" if r["spaceable"] else " (stays)"
        lines.append(f"| {r['layout']} `{r['id']}` | {r['kind']} | {r['label']} ({r['config']}) \"{r['text']}\"{' (a name)' if r['user'] else ''} | "
                     f"{r['scale']} | {r['room']} | {r['roobert']} | {r['inter']} | {r.get('closer', '')}{note} |")
    lines += ["", "## Views measured", "", "| view | font | width | texts |", "|---|---|---|---|"]
    for v in sorted(seen, key=lambda v: (v["layout"], v["id"])):
        lines.append(f"| {v['layout']} `{v['id']}` | {v['font']} | {v['kind']} | {v['texts'][:160]} |")
    if unknown or missing:
        lines += ["", "## Unknown", ""]
        lines += [f"- {u['layout']} `{u['id']}`: text set in code" for u in unknown]
        lines += [f"- {m['layout']} `{m['id']}`: {m['string']} missing" for m in missing]
    out.mkdir(parents=True, exist_ok=True)
    (out / "inter-fit.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    (out / "inter-fit.json").write_text(json.dumps({"rows": rows, "unknown": unknown, "missing": missing}, ensure_ascii=False, indent=1), encoding="utf-8")


def table_source(views, versions):
    entries = "\n".join(f'        "{id_}", "{kind}",' for id_, kind in views)
    ranges = "\n".join("        " + " ".join(f"0x{low:04X}, 0x{high:04X}," for low, high in UNSPACED[i:i + 4])
                       for i in range(0, len(UNSPACED), 4))
    return f"""package io.github.sabopura.violatv.appearance;

/**
 * Written by gates/inter_fit.py from Twitch {", ".join(versions)}, not by hand (gate F1 fails while it differs from what
 * the tool writes for the versions the patches declare).
 */
final class InterFitTable {{
    private InterFitTable() {{
    }}

    /** Twitch's views that cut one of Twitch's own texts in Inter: each one's id, and what fixes its width (NocturneFit.room). */
    static final String[] VIEWS = {{
{entries}
    }};

    /** The first and last code point of each script whose letters join or that Android won't space apart. */
    static final int[] UNSPACED = {{
{ranges}
    }};
}}
"""


FIXTURE_KEYS = ("id", "kind", "text", "scale", "size", "spacing", "room", "padding", "ems", "line", "maxWidth", "width",
                "maxLines", "height", "widths", "digits", "spaceable")


def cuts_source(rows, versions):
    """Each cut of the table's views once, with what NocturneFitTableTest needs to run NocturneFit on it."""
    seen, out = set(), []
    for r in sorted(cuts_of(rows), key=lambda r: (r["id"], r["kind"], r["text"], r["scale"], r["layout"], r["label"], r["config"])):
        if r["user"] or r["id"] == "(no id)":
            continue
        row = {k: r[k] for k in FIXTURE_KEYS if k in r}
        key = json.dumps(row, sort_keys=True, ensure_ascii=False)
        if key in seen:
            continue
        seen.add(key)
        out.append({"view": f"{r['layout']}#{r['id']}", "label": f"{r['label']} ({r['config']})", **row})
    return json.dumps({"versions": versions, "cuts": out}, ensure_ascii=False, indent=1, sort_keys=True) + "\n"


def single(apk, out, folder):
    rows, unknown, missing, seen = scan(load(apk), System(folder))
    if not rows:
        print(f"inter_fit: {apk.name}: nothing measured")
        return 2
    report(apk.stem, rows, unknown, missing, seen, out)
    print(f"inter_fit: {apk.name}: {len(seen)} views, {len(rows)} pairs; {len(cuts_of(rows))} cut in Inter; table {table_of(rows)} -> {out / 'inter-fit.md'}")
    return 0


def declared(versions_json, folder_of_apkms, out, fonts, write):
    """F1 for each declared version: the table and cuts of them all, compared with the extension's (or written)."""
    import versions as versions_tool
    found = versions_tool.apkms(folder_of_apkms)
    entries = json.loads(pathlib.Path(versions_json).read_text(encoding="utf-8"))
    if not entries:
        print(f"inter_fit: {versions_json} declares no Twitch version")
        return 2
    apks = []
    for entry in entries:
        apk = found.get(versions_tool.version_of(entry["version"]))
        if apk is None:
            print(f"inter_fit: no APKM of Twitch {entry['version']} in {folder_of_apkms}")
            return 2
        apks.append((entry, apk))
    framework = subprocess.run([aapt2(), "dump", "resources", platform_jar()], capture_output=True, text=True, encoding="utf-8").stdout
    if len(apks) <= 1:
        scanned = [scan(load(apk), fonts, framework=framework) for _, apk in apks]
    else:
        with ThreadPoolExecutor(max_workers=len(apks)) as pool:
            futs = [pool.submit(lambda p=apk: scan(load(p), fonts, framework=framework)) for _, apk in apks]
            scanned = [f.result() for f in futs]
    names, every, problems, absent = [], [], [], []
    for (entry, _), (rows, unknown, missing, seen) in zip(apks, scanned):
        if not rows:
            print(f"inter_fit: Twitch {entry['version']}: nothing measured")
            return 2
        report(entry["version"], rows, unknown, missing, seen, out / entry["version"])
        names.append(entry["version"])
        every += rows
        problems += [f"{entry['version']}: {p}" for p in problems_of(rows, unknown)]
        absent.append({(m["layout"], m["id"], m["string"]) for m in missing})
        print(f"inter_fit: Twitch {entry['version']}: {len(seen)} views, {len(rows)} pairs, {len(cuts_of(rows))} cut in Inter, "
              f"table {table_of(rows)} -> {out / entry['version'] / 'inter-fit.md'}")
    problems += missing_everywhere(absent, names)
    # One id with two kinds of width across the versions.
    problems += [p for p in problems_of(every, []) if p.endswith("reads one kind")]
    table, cuts = table_source(table_of(every), names), cuts_source(every, names)
    (out / "InterFitTable.java").write_text(table, encoding="utf-8")
    (out / "inter-fit-cuts.json").write_text(cuts, encoding="utf-8")
    if write:
        TABLE.write_text(table, encoding="utf-8")
        CUTS.parent.mkdir(parents=True, exist_ok=True)
        CUTS.write_text(cuts, encoding="utf-8")
        print(f"inter_fit: wrote {TABLE.relative_to(REPO)} and {CUTS.relative_to(REPO)}")
    else:
        for made, kept in ((table, TABLE), (cuts, CUTS)):
            if not kept.exists() or kept.read_text(encoding="utf-8") != made:
                problems.append(f"{kept.relative_to(REPO).as_posix()} differs from what Twitch {', '.join(names)} make: "
                                f"run python -I gates/inter_fit.py {versions_json} {folder_of_apkms} {out} --write, and look at the change")
    for problem in problems:
        print(f"inter_fit: {problem}")
    return 1 if problems else 0


def main(argv):
    args = list(argv)
    fonts_dir = None
    write = "--write" in args
    if write:
        args.remove("--write")
    if "--fonts" in args:
        i = args.index("--fonts")
        fonts_dir = pathlib.Path(args[i + 1])
        del args[i:i + 2]
    if len(args) not in (2, 3):
        print(__doc__)
        return 2
    folder = system_folder(fonts_dir)
    if folder is None:
        print("inter_fit: no Android fonts (Roboto-Regular.ttf) for the letters Roobert lacks; give --fonts")
        return 2
    if len(args) == 2:
        return single(pathlib.Path(args[0]), pathlib.Path(args[1]), folder)
    return declared(args[0], args[1], pathlib.Path(args[2]), System(folder), write)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
