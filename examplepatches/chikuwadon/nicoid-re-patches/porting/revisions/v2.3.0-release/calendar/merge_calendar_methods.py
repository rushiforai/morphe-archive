"""Update the SearchRange calendar layout methods from their compiled Java source."""
from pathlib import Path
import re
import sys

original, compiled = map(Path, sys.argv[1:])
source = original.read_text()
new_code = compiled.read_text()
methods = (
    'centeredHorizontally(I)I',
    'fitCalendar(Landroid/app/DatePickerDialog;)V',
)
for name in methods:
    regex = re.compile(r'(?ms)^\.method private static ' + re.escape(name) + r'\n.*?^\.end method\n')
    method, = regex.findall(new_code)
    source, count = regex.subn('', source)
    if count > 1:
        raise ValueError(f'Duplicate method: {name}')
    source = source.rstrip() + '\n\n' + method
style = '    invoke-static {v7}, Le/e/a/UiDialogs;->style(Landroid/app/AlertDialog;)V\n'
layout = '    invoke-static {v7}, Le/e/a/SearchRange;->fitCalendar(Landroid/app/DatePickerDialog;)V\n'
if source.count(style) != 1 or source.count(layout) > 1:
    raise ValueError('Unexpected SearchRange.picker call sites')
if layout not in source:
    source = source.replace(style, style + '\n' + layout)
original.write_text(source)
