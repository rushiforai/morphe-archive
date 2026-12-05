#!/usr/bin/env python3
"""Check Lurk's translations against the texts Lurk shows.

    python3 tests/shared/test_strings.py            # check every language (host suite)
    python3 tests/shared/test_strings.py --update   # add the texts a language lacks, drop what nothing uses

A language is one file, patches/src/main/resources/lurk/strings/<tag>.json:

    {"language": "Español",
     "screen":   {"Save": "Guardar", ...},
     "settings": {"Disable analytics": "Desactivar análisis", ...}}

Both lists are keyed by the English text. "screen" is every text the extension shows itself: each literal
passed to Strings.t, Strings.format or Strings.later under extensions/. "settings" is every title, summary,
section and choice label in the registries of the three apps (tests/shared/registry/*.json, refreshed with
tests/shared/test_settings.py --update); a text the extension also passes to Strings is listed under "screen"
only. A text with no word in it ("720p", "1.5×") and a language's own name need no entry.

The check fails, naming each text, when for any language:
- a text has no translation (missing, or still "" after --update);
- an entry is used by nothing any more, or sits in the wrong list;
- a translation's placeholders (%s, %d, %1$s, %%) or line breaks differ from the English.
It also fails when a Strings call mixes a literal with other code (use Strings.format and a placeholder), and
when Translations.kt's LANGUAGES doesn't list exactly the files.

--update rewrites every language file in one order (the extension's texts as the code has them, then the
registries' in screen order), keeps the translations there are, adds each missing text with "" and drops
unused ones. Fill in the "" entries; the check lists them until then.
"""
import json
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
STRINGS = ROOT / 'patches/src/main/resources/lurk/strings'
REGISTRIES = HERE / 'registry'
EXTENSIONS = ROOT / 'extensions'
TRANSLATIONS_KT = ROOT / 'patches/src/main/kotlin/io/github/jordanwoodson/patches/shared/settings/Translations.kt'

CALL = re.compile(r'\bStrings\s*\.\s*(t|format|later)\s*\(')
PLACEHOLDER = re.compile(r'%(?:(\d+)\$)?([sd%])')
WORD = re.compile(r'[^\W\d_]{2}')
ESCAPES = {'n': '\n', 't': '\t', 'r': '\r', 'b': '\b', 'f': '\f', '"': '"', "'": "'", '\\': '\\', '0': '\0', 's': ' '}


class Problem(Exception):
    pass


def needs_entry(text):
    """A text with a word in it. "720p" and "1.5×" read the same in every language."""
    return bool(WORD.search(text))


def first_argument(source, start, where):
    """The call's first argument from `start` (after the opening parenthesis): its text when it is string
    literals joined by +, None when it has no literal (a variable), and a Problem when it mixes both."""
    at, parts, other, depth = start, [], False, 0
    while at < len(source):
        char = source[at]
        if char == '"':
            at += 1
            text = []
            while source[at] != '"':
                if source[at] == '\\':
                    at += 1
                    if source[at] == 'u':
                        text.append(chr(int(source[at + 1:at + 5], 16)))
                        at += 4
                    elif source[at] in ESCAPES:
                        text.append(ESCAPES[source[at]])
                    else:
                        raise Problem(f'{where}: unknown escape \\{source[at]}')
                elif source[at] == '\n':
                    raise Problem(f'{where}: unterminated string')
                else:
                    text.append(source[at])
                at += 1
            parts.append(''.join(text))
        elif source.startswith('//', at):
            at = source.index('\n', at)
        elif source.startswith('/*', at):
            at = source.index('*/', at) + 1
        elif char in '([{':
            depth += 1
            other = True
        elif char in ')]}':
            if depth == 0:
                break
            depth -= 1
        elif char == ',' and depth == 0:
            break
        elif char == "'":
            at += 2 if source[at + 1] != '\\' else 3
            other = True
        elif not char.isspace() and char != '+':
            other = True
        at += 1
    if parts and other:
        raise Problem(f'{where}: a Strings call mixes a literal with other code. Put the whole English text in '
                      'the literal, with a placeholder for the rest: Strings.format("Restart %s", app)')
    return ''.join(parts) if parts else None


def extension_texts():
    """{English text: [(where, helper)]} for every literal the extension passes to Strings, in source order."""
    texts = {}
    for path in sorted(EXTENSIONS.rglob('*.java')):
        source = path.read_text(encoding='utf-8')
        name = path.relative_to(ROOT).as_posix()
        for match in CALL.finditer(source):
            line = source.count('\n', 0, match.start()) + 1
            # Javadoc and comments name the helpers too.
            before = source[source.rfind('\n', 0, match.start()) + 1:match.start()]
            if before.lstrip().startswith(('*', '//', '/*')):
                continue
            text = first_argument(source, match.end(), f'{name}:{line}')
            if text is None:
                continue
            if not text:
                raise Problem(f'{name}:{line}: an empty text')
            texts.setdefault(text, []).append((f'{path.name}:{line}', match.group(1)))
    return texts


def registry_texts(root):
    """{English text: where} for one registry: sections, titles, summaries and choice labels, in screen order."""
    texts = {}
    for entry in root['settings']:
        key = entry['key']
        texts.setdefault(entry['section'], f'{root["app"]}: section of {key}')
        texts.setdefault(entry['title'], f'{root["app"]}: title of {key}')
        if entry['summary']:
            texts.setdefault(entry['summary'], f'{root["app"]}: summary of {key}')
        for label, _ in entry.get('choices', []):
            texts.setdefault(label, f'{root["app"]}: a choice of {key}')
    return texts


def registries():
    roots = {}
    for path in sorted(REGISTRIES.glob('*.json')):
        roots[path.stem] = json.loads(path.read_text(encoding='utf-8'))
    assert set(roots) == {'twitch', 'kick', 'rumble'}, f'stored registries: {sorted(roots)}'
    return roots


def languages():
    """{tag: parsed file}, with duplicate keys refused (json would silently keep the last)."""
    def pairs(items):
        keys = [key for key, _ in items]
        twice = sorted({key for key in keys if keys.count(key) > 1})
        if twice:
            raise Problem(f'listed twice: {twice}')
        return dict(items)

    found = {}
    for path in sorted(STRINGS.glob('*.json')):
        try:
            found[path.stem] = json.loads(path.read_text(encoding='utf-8'), object_pairs_hook=pairs)
        except (ValueError, Problem) as e:
            raise Problem(f'{path.relative_to(ROOT)}: {e}')
    return found


def app_table(language, registry):
    """What the settings patch writes to assets/lurk/strings-<tag>.json for the app with this registry
    (SettingsScreen.strings in Translations.kt): the screen's texts and the registered settings' texts."""
    table = {english: translated for english, translated in language['screen'].items() if translated}
    for english in registry_texts(registry):
        translated = language['settings'].get(english)
        if translated:
            table[english] = translated
    return table


def placeholders(text):
    """The text's placeholders as {(position, type)}: unnumbered ones count up from 1. Raises on a mix."""
    found = [(match.group(1), match.group(2)) for match in PLACEHOLDER.finditer(text) if match.group(2) != '%']
    numbered = [index for index, _ in found if index]
    if numbered and len(numbered) != len(found):
        raise Problem('mixes numbered (%1$s) and unnumbered (%s) placeholders')
    return {(int(index) if index else position, kind) for position, (index, kind) in enumerate(found, 1)}


def stray_percent(text):
    return bool(re.search(r'%', PLACEHOLDER.sub('', text)))


def compare(english, translated, is_format):
    """Why `translated` can't stand in for `english`, or None."""
    try:
        want, got = placeholders(english), placeholders(translated)
    except Problem as e:
        return str(e)
    if want != got:
        show = lambda found: ' '.join(f'%{i}${k}' for i, k in sorted(found)) or 'none'
        return f'placeholders differ: English has {show(want)}, the translation {show(got)}'
    if not PLACEHOLDER.search(english) and len(PLACEHOLDER.findall(translated)) != 0:
        return 'the translation has a placeholder the English lacks'
    if is_format and stray_percent(translated):
        return 'a lone % in a text that is formatted: write %%'
    if english.count('%%') and not translated.count('%%'):
        return 'the English has %% (a literal percent sign), the translation has none'
    if english.count('\n') != translated.count('\n'):
        return f'line breaks differ: {english.count(chr(10))} in English, {translated.count(chr(10))} in the translation'
    if (english[:1].isspace(), english[-1:].isspace()) != (translated[:1].isspace(), translated[-1:].isspace()):
        return 'spaces at the start or end differ from the English'
    return None


def needed():
    """({screen text: uses}, {settings text: where}) in file order, and the names languages go by."""
    screen = extension_texts()
    settings = {}
    for root in registries().values():
        for text, where in registry_texts(root).items():
            if text not in screen and needs_entry(text):
                settings.setdefault(text, where)
    return screen, settings


def declared_languages():
    match = re.search(r'val LANGUAGES = listOf\(([^)]*)\)', TRANSLATIONS_KT.read_text(encoding='utf-8'))
    assert match, f'{TRANSLATIONS_KT.name}: no LANGUAGES list'
    return re.findall(r'"([^"]+)"', match.group(1))


def check():
    screen, settings = needed()
    found = languages()
    failures = []
    declared = declared_languages()
    if sorted(declared) != sorted(found):
        failures.append(f'Translations.kt lists the languages {sorted(declared)}, the files in '
                        f'{STRINGS.relative_to(ROOT)} are {sorted(found)}: add the tag to LANGUAGES, or the file')
    names = {'English'} | {language.get('language') for language in found.values()}
    settings = {text: where for text, where in settings.items() if text not in names}
    formats = {text for text, uses in screen.items() if any(helper == 'format' for _, helper in uses)}
    for text in sorted(formats):
        try:
            placeholders(text)
        except Problem as e:
            failures.append(f'"{text}" ({screen[text][0][0]}): {e}')
        if stray_percent(text):
            failures.append(f'"{text}" ({screen[text][0][0]}): a lone % in a text passed to Strings.format: write %%')
    for tag, language in found.items():
        file = f'{STRINGS.relative_to(ROOT)}/{tag}.json'
        if not isinstance(language.get('language'), str) or not language['language'].strip():
            failures.append(f'{file}: "language" should be the language\'s own name, such as "Español"')
        missing, unused, wrong = [], [], []
        for group, wanted, where in (('screen', screen, lambda t: ', '.join(use for use, _ in screen[t][:3])),
                                     ('settings', settings, lambda t: settings[t])):
            entries = language.get(group)
            if not isinstance(entries, dict):
                failures.append(f'{file}: no "{group}" list')
                continue
            other = language.get('settings' if group == 'screen' else 'screen') or {}
            for text in wanted:
                if not isinstance(entries.get(text), str) or not entries[text]:
                    hint = f'; it is under "{"settings" if group == "screen" else "screen"}", move it' if other.get(text) else ''
                    missing.append(f'  {group}: {json.dumps(text, ensure_ascii=False)}   ({where(text)}{hint})')
                    continue
                problem = compare(text, entries[text], group == 'screen' and text in formats)
                if problem:
                    wrong.append(f'  {group}: {json.dumps(text, ensure_ascii=False)}\n      {problem}')
            for text in entries:
                if text not in wanted:
                    unused.append(f'  {group}: {json.dumps(text, ensure_ascii=False)}')
        if missing:
            failures.append(f'{file}: {len(missing)} texts have no translation. Add each under the list named '
                            f'(or run this script with --update and fill in the ""):\n' + '\n'.join(missing))
        if wrong:
            failures.append(f'{file}: {len(wrong)} translations don\'t fit their English:\n' + '\n'.join(wrong))
        if unused:
            failures.append(f'{file}: {len(unused)} entries are used by nothing (a text changed or went away; '
                            f'--update drops them):\n' + '\n'.join(unused))
    if failures:
        print('\n\n'.join(failures))
        raise SystemExit(1)
    for tag, language in found.items():
        print(f'PASS {tag} ({language["language"]}): {len(screen)} texts of the extension and {len(settings)} of '
              f'the settings are translated, placeholders and line breaks match')


def update():
    screen, settings = needed()
    found = languages()
    names = {'English'} | {language.get('language') for language in found.values()}
    settings = {text: where for text, where in settings.items() if text not in names}
    for tag, language in found.items():
        old = {**language.get('settings', {}), **language.get('screen', {})}
        new = {'language': language.get('language', ''),
               'screen': {text: old.get(text, '') for text in screen},
               'settings': {text: old.get(text, '') for text in settings}}
        kept = set(new['screen']) | set(new['settings'])
        dropped = [text for text in old if text not in kept]
        empty = [text for group in ('screen', 'settings') for text, value in new[group].items() if not value]
        path = STRINGS / f'{tag}.json'
        path.write_text(json.dumps(new, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
        print(f'wrote {path.relative_to(ROOT)}: {len(new["screen"])} + {len(new["settings"])} texts, '
              f'{len(dropped)} dropped, {len(empty)} to translate')
        for text in dropped:
            print(f'  dropped: {json.dumps(text, ensure_ascii=False)}')
        for text in empty:
            print(f'  to translate: {json.dumps(text, ensure_ascii=False)}')


def main(argv):
    try:
        if argv == ['--update']:
            update()
        elif not argv:
            check()
        else:
            raise SystemExit(__doc__)
    except Problem as e:
        print(e)
        raise SystemExit(1)


if __name__ == '__main__':
    main(sys.argv[1:])
