"""Attach the common value formatter to the native settings refresh."""
from pathlib import Path
import re

HERE = Path(__file__).resolve().parent
STYLE = 'Le/e/a/SettingsValueStyle246;'
PREF = 'Landroid/preference/Preference;'
ACTIVITY = 'Landroid/preference/PreferenceActivity;'
PREFS = 'Landroid/content/SharedPreferences;'


def once(raw, old, new):
    if raw.count(old) != 1:
        raise ValueError(old)
    return raw.replace(old, new)


def apply(root):
    tree = root / 'helpers.mpe.src'
    pkg = tree / 'e/e/a'
    for path in pkg.glob('*.smali'):
        raw = path.read_text()
        code = re.sub(r'invoke-virtual(/range)? (\{[^}]+\}), Landroid/preference/\w+;->setDefaultValue\(Ljava/lang/Object;\)V',
                      lambda m: f'invoke-static{m[1] or ""} {m[2]}, {STYLE}->setDefault({PREF}Ljava/lang/Object;)V', raw)
        if code != raw:
            path.write_text(code)
    display = pkg / 'SettingsDisplay216.smali'
    code = display.read_text()
    begin = code.index('    .line 169\n',code.index('.method private static visit('))
    end = code.index('    instance-of v0, p1,',begin)
    code = code[:begin] + f"""    invoke-static {{p1}}, Le/e/a/SettingsDisplay216;->description({PREF})Ljava/lang/String;
    move-result-object v0
    const/4 v1, 0x0
    const/4 v2, 0x0
    if-eqz v0, :prepare
    invoke-static {{p2, p1}}, Le/e/a/SettingsDisplay216;->current({PREFS}{PREF})Ljava/lang/String;
    move-result-object v2
    :prepare
    invoke-static {{p1, p3, v0, v2}}, {STYLE}->prepare({PREF}Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;)V
""" + code[end:]
    previous = f'visit({ACTIVITY}{PREF}{PREFS})V'
    code = code.replace(previous, f'visit({ACTIVITY}{PREF}{PREFS}Ljava/util/Map;)V')
    code = once(code, '    invoke-static {p0, v0, v1}, Le/e/a/SettingsDisplay216;->visit',
                f"""    invoke-interface {{v1}}, {PREFS}->getAll()Ljava/util/Map;
    move-result-object v2
    invoke-static {{p0, v0, v1, v2}}, Le/e/a/SettingsDisplay216;->visit""")
    code = once(code, '    invoke-static {p0, v0, p2},', '    invoke-static {p0, v0, p2, p3},')
    start = code.index('.method private static refresh(')
    stop = code.index('.end method',start)
    body = code[start:stop].replace('.registers 3','.registers 4')
    body = once(body, '    .line 193\n    return-void',
                f'    invoke-static {{p0}}, {STYLE}->bind({ACTIVITY})V\n    return-void')
    display.write_text(code[:start]+body+code[stop:])

    live = pkg / 'LiveSettings.smali'
    code = live.read_text()
    start = code.index('.method private static choice(')
    stop = code.index('.end method',start)
    body = code[start:stop]
    # Capture the translated labels, actual preference key, and authoritative
    # int/boolean default used by the live settings builder.
    body = once(body, '.registers 26', '.registers 32')
    point = '    new-instance v1, Ljava/lang/StringBuilder;\n\n    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V\n\n    aget-object v8, v3, v4'
    body = once(body, point, f"""    move-object/from16 v17, v15
    move-object/from16 v18, v7
    move-object/from16 v19, v0
    move-object/from16 v20, v3
    move-object/from16 v21, v6
    move/from16 v22, v12
    invoke-static/range {{v17 .. v22}}, {STYLE}->choice({PREF}Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;[II)V

{point}""")
    live.write_text(code[:start]+body+code[stop:])
    # Reuse the runtime speed normalization and original translation. Refresh
    # from preferences even when a reset bypasses the slider's listener.
    code = display.read_text()
    marker = '    :prepare\n'
    code = once(code, marker, marker + f"""    invoke-virtual {{p1}}, {PREF}->getKey()Ljava/lang/String;
    move-result-object v3
    const-string v1, "hold_playback_speed"
    invoke-virtual {{v1, v3}}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v3
    const/4 v1, 0x0
    if-eqz v3, :regular
    invoke-virtual {{p1}}, {PREF}->getContext()Landroid/content/Context;
    move-result-object v3
    invoke-static {{v3}}, Le/e/a/HoldSpeed;->configured(Landroid/content/Context;)F
    move-result v3
    invoke-static {{v3}}, Le/e/a/HoldSpeed;->summary(F)Ljava/lang/String;
    move-result-object v2
    invoke-static {{p1, v3, v2}}, {STYLE}->hold({PREF}FLjava/lang/String;)V
    :regular
""")
    display.write_text(code)
    sliders = pkg/'CommentOptions.smali'
    code = sliders.read_text()
    marker = '    invoke-virtual {v10, v0}, Landroid/preference/Preference;->setSummary(Ljava/lang/CharSequence;)V'
    code = once(code, marker, marker + f"""
    move/from16 v2, p4
    move/from16 v3, p5
    move/from16 v5, p6
    move-object/from16 v6, p8
    invoke-static {{v10, v2, v3, v5, v6}}, {STYLE}->slider({PREF}IIILjava/lang/String;)V""")
    # The formatter reuses the existing value normalization and label logic.
    code = code.replace('.method private static label(', '.method static label(')
    sliders.write_text(code)
    theme = pkg/'ThemeChoice.smali'
    with theme.open('a') as stream:
        stream.write("""
.method static displayName(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
    .registers 4
    invoke-static {p1}, Le/e/a/ThemeChoice;->index(Ljava/lang/String;)I
    move-result v0
    sget-object v1, Le/e/a/ThemeChoice;->LABELS:[Ljava/lang/String;
    aget-object v0, v1, v0
    invoke-static {v0}, Le/e/a/UiStrings;->translate(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method
""")
    for path in (HERE/'smali/e/e/a').glob('*.smali'):
        target = pkg / path.name
        if target.exists():
            raise ValueError(target)
        target.write_bytes(path.read_bytes())


def audit_source(raw):
    """Extend the immutable historical build input only for this candidate."""
    inventory = """ // The development settings overlay supplies this exact, independently audited set.
 private static final List<String> SETTINGS246=Arrays.asList(
  "Le/e/a/SettingsValueStyle246;",
  "Le/e/a/SettingsValueStyle246$Api28;",
  "Le/e/a/SettingsValueStyle246$Choice;",
  "Le/e/a/SettingsValueStyle246$Row;",
  "Le/e/a/SettingsValueStyle246$Slider;",
  "Le/e/a/SettingsValueStyle246$TextStyle;");
 private static int settingsCount(Collection<String> names){
  if(Collections.disjoint(names,SETTINGS246))return 0;
  if(!names.containsAll(SETTINGS246))throw new IllegalStateException("Incomplete settings display helpers");
  return SETTINGS246.size();
 }
"""
    raw = once(raw, ' private static Set<String> baseNames', inventory + ' private static Set<String> baseNames')
    raw = once(raw, '  base.removeAll(ADDED221);',
               '  if(settingsCount(base)!=0)base.removeAll(SETTINGS246);\n  base.removeAll(ADDED221);')
    raw = once(raw, 'return names.size()-ADDED221.size()+RETIRED223.size();',
               'return names.size()-ADDED221.size()+RETIRED223.size()-settingsCount(names);')
    raw = once(raw, 'if(map.size()==16925){',
               'if(baseCount((Collection<String>)map.keySet())==16914){')
    raw = once(raw, '2d38109d28fb9642ffb84bbece6ac8d32a6154d0a9e34c8c1bf45738b4ac3629"',
               '2d38109d28fb9642ffb84bbece6ac8d32a6154d0a9e34c8c1bf45738b4ac3629 378aee149550ce63928d1d228e096de27b64c7a7e23a59577bb154a229951409"')
    return raw
