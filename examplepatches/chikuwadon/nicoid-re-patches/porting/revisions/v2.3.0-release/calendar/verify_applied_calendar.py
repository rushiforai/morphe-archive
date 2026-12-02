"""Verify the shown date dialog invokes only the new layout hook in the applied APK."""
from pathlib import Path
import re
import sys

dex, before = map(Path, sys.argv[1:])
applied, = dex.glob('*/e/e/a/SearchRange.smali')
data = applied.read_text()
pattern = re.compile(r'(?ms)^\.method [^\n]*\bpicker\(Landroid/content/Context;JLjava/util/function/LongConsumer;\)V\n.+?^\.end method')
picker, = pattern.findall(data)
signatures = (
    'Landroid/app/DatePickerDialog;-><init>',
    'Landroid/app/DatePickerDialog;->show()V',
    'Le/e/a/UiDialogs;->style(Landroid/app/AlertDialog;)V',
    'Le/e/a/SearchRange;->fitCalendar(Landroid/app/DatePickerDialog;)V',
)
assert sorted(signatures, key=picker.index) == list(signatures)
assert all(picker.count(signature) == 1 for signature in signatures)
assert data.count('Le/e/a/SearchRange;->picker(Landroid/content/Context;JLjava/util/function/LongConsumer;)V') == 2
owners = sorted(
    p.relative_to(dex).as_posix().split('/', 1)[1]
    for p in dex.rglob('*.smali')
    if 'Landroid/app/DatePickerDialog;-><init>' in p.read_text())
assert owners == ['e/e/a/SearchRange.smali'], owners
assert 'Le/e/a/SearchRange;->fitCalendar(' not in before.read_text()
print('PASS production APK: both date boundaries use the styled platform picker, then apply the isolated layout fix')
