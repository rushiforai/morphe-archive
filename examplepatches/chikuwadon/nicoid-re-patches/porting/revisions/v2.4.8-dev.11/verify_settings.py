from pathlib import Path
from hashlib import sha256
import re

HERE = Path(__file__).resolve().parent
PACKAGE = Path('e/e/a')
CATEGORIES = 'SettingsCategories241.smali'
ROW = 'VideoTabLinkSettings248.smali'
LISTENER = 'VideoTabLinkSettings248$1.smali'
STYLE = 'SettingsValueStyle246.smali'
OLD = {
    CATEGORIES:'f4dc21fd9ab8b1550d0c70fa64873d09edf002f49c3c45f1553b79d429207311',
    ROW:'d9a0a0f0ee21459ea67096fc7582d3cd51a0f30d1340a7243517a768d3093380',
    LISTENER:'9d082ac4a230cb31a00b2b31f24b0016b92812522adc9474e9b958ab0303969c',
    STYLE:'a6d738722e64cace56c733880835bd0d13657273b71774c140f7fd758d20a450',
}
NEW = {
    ROW:'a875df02be5ee8c816a9be42ed7dec67c1880dc42d2523dd8ce58153f320b215',
    LISTENER:'9170c29630542e21655ca72a03a8c82c292b659c15dbf581ecca5b25bc6fb5d9',
}
LOCATE = '.method private static locate(Landroid/preference/Preference;)[I'
ROW_PIN = '06f836e61be74eeecd05a9ab50a56d40c34dd010cf714ff785989c8041edf5df'
LOCATE_PIN = 'e4389beafb0ec390c0a10c84f526a4604cfe0128f1900922b5c42e9e6ed3040e'


def check(ok, message):
    if not ok:
        raise ValueError(message)


def digest(text):
    return sha256(text.encode()).hexdigest()


def canonical(source):
    """Allow only jumbo string widening and its branch-offset/label renumbering.
    All instructions, targets, debug lines, strings and register flows remain pinned.
    """
    def norm_method(match):
        labels = {}
        def label(m):
            token = m.group()
            return labels.setdefault(token, ':L'+str(len(labels)))
        return re.sub(r':(?:(?:cond|goto|try_start|try_end|catch)_[a-f0-9]+|vt248_not_target)\b',
                      label, match.group().replace('const-string/jumbo ', 'const-string '))
    return re.sub(r'(?ms)^\.method .*?^\.end method', norm_method, source)


def locator(category):
    check(category.count(LOCATE)==1, 'Unexpected location method')
    start = category.index(LOCATE)
    return category[start:category.index('\n.end method',start)+len('\n.end method')]


def verify(category, row):
    # Provenance pins cover the single saved key, 5:5 category before fallback,
    # same/new/ask/legacy entries, same default, 2-item per-video prompt,
    # explicit legacy read + attach, existing theme, dependency and listener.
    check(category.count('"nicoid_video_tab_link_target"')==1 and
          digest(canonical(locator(category))) == LOCATE_PIN, 'Unexpected settings category or fallback')
    check(digest(canonical(row)) == ROW_PIN, 'Unexpected VideoTabLinkSettings248 code or labels')
    return True


def verify_files(group):
    verify((group/CATEGORIES).read_text(), (group/ROW).read_text())
    check(digest((group/LISTENER).read_text()) == NEW[LISTENER], 'Unexpected settings click listener')
    return True
