"""Generates Strings.java from strings.tsv.

strings.tsv: first line = language codes, first column = German source text (the key Tr.t() gets).
A literal \\n in a cell stands for a line break. Run: python i18n/gen_strings.py (from patches/).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
TSV = os.path.join(HERE, 'strings.tsv')
OUT = os.path.join(HERE, '..', 'extensions', 'extension', 'src', 'main', 'java',
                   'app', 'larptok', 'extension', 'i18n', 'Strings.java')


def java(text):
    out = []
    for c in text:
        if c == '\\':
            out.append('\\\\')
        elif c == '"':
            out.append('\\"')
        elif c == '\n':
            out.append('\\n')
        elif c == '\t':
            out.append('\\t')
        elif ord(c) > 126:
            out.append('\\u%04x' % ord(c))
        else:
            out.append(c)
    return ''.join(out)


def main():
    lines = open(TSV, encoding='utf-8').read().split('\n')
    lines = [l.rstrip('\r') for l in lines if l.strip()]
    languages = lines[0].split('\t')
    rows, seen = [], set()
    for number, line in enumerate(lines[1:], 2):
        cells = [c.replace('\\n', '\n') for c in line.split('\t')]
        if len(cells) != len(languages):
            sys.exit('strings.tsv line %d: %d cells, expected %d' % (number, len(cells), len(languages)))
        if cells[0] in seen:
            sys.exit('strings.tsv line %d: duplicate key %r' % (number, cells[0]))
        seen.add(cells[0])
        rows.append('\t'.join(cells))
    body = ',\n'.join('            "%s"' % java(r) for r in rows)
    src = ('package app.larptok.extension.i18n;\n\n'
           '/** Generated from i18n/strings.tsv by i18n/gen_strings.py, do not edit by hand. */\n'
           'final class Strings {\n'
           '    static final String[] LANGUAGES = {%s};\n'
           '    static final String[] ROWS = {\n%s\n    };\n\n'
           '    private Strings() {\n    }\n}\n') % (', '.join('"%s"' % l for l in languages), body)
    open(OUT, 'w', encoding='utf-8', newline='\n').write(src)
    print('%d rows, %d languages -> %s' % (len(rows), len(languages), os.path.normpath(OUT)))


if __name__ == '__main__':
    main()
