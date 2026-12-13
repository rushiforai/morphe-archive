"""Connect both list menus to the existing preferences and uploader pages."""
from pathlib import Path
import settings_language

NEW = ('UploaderMenu277', 'UploaderMenu277$Deliver')
OWNER = 'Le/e/a/UploaderMenu277;'


def once(text, start, replacement):
    if text.count(start) != 1:
        raise ValueError(start)
    return text.replace(start, replacement)


def edit(root):
    pkg = root/'helpers.mpe.src/e/e/a'
    def method(owner, signature, change):
        p = pkg/(owner+'.smali')
        raw = p.read_text()
        begin = raw.index(signature)
        end = raw.index('.end method', begin)
        p.write_text(raw[:begin] + change(raw[begin:end]) + raw[end:])

    settings_language.edit(method, once)
    method('VideoMenu274', '.method static publish(', lambda raw: once(raw,
        '    invoke-interface {p1, v0}, Ljava/util/List;->sort(Ljava/util/Comparator;)V',
        '    invoke-interface {p1, v0}, Ljava/util/List;->sort(Ljava/util/Comparator;)V'
        f'\n    invoke-static {{p1}}, {OWNER}->placeAfterDetails(Ljava/util/List;)V'))
    method('MenuEditor120', '.method static order(', lambda raw: once(raw,
        '    return-object p0',
        f'    invoke-static {{p0}}, {OWNER}->placeInOrder(Ljava/util/List;)V\n\n    return-object p0'))
    method('DownloadActions116', '.method private static addQueueAction(', lambda raw: once(raw,
        '    invoke-static {v0}, Le/e/a/UiStrings;->translate(Ljava/lang/String;)Ljava/lang/String;',
        '    invoke-static {p2, p4, v0}, Le/e/a/VideoTitleOverrides;->actionLabel(Landroid/content/Context;ILjava/lang/CharSequence;)Ljava/lang/CharSequence;'))
    method('DownloadActions116', '.method static normalize(', lambda raw: once(raw,
        '    const-string v1, "title"',
        f'    invoke-static {{p0, p1, p2, v0}}, {OWNER}->add(Landroid/view/Menu;Ljava/util/List;Landroid/app/Activity;Ljava/lang/String;)V\n\n    const-string v1, "title"'))
    method('MenuOptions119', '.method static constructor <clinit>', lambda raw: once(raw,
        '    const/16 v1, 0x9\n',
        '''    const/16 v1, 0x46e5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    const-string/jumbo v2, "\\u6295\\u7a3f\\u8005\\u60c5\\u5831"
    invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    sget-object v0, Le/e/a/MenuOptions119;->LABELS:Ljava/util/LinkedHashMap;

    const/16 v1, 0x9
'''))
    method('VideoTitleOverrides', '.method static insertNewOptions(', lambda raw: once(raw,
        '    return-void', '''    const/4 v0, 0x6
    const/16 v1, 0x46e5
    invoke-static {p0, v0, v1}, Le/e/a/VideoTitleOverrides;->insertAfter(Ljava/util/List;II)V
    return-void'''))
    method('VideoTitleOverrides', '.method static actionLabel(', lambda raw: once(raw,
        '    const/16 v0, 0x8', f'''    const/16 v0, 0x46e5
    if-ne p1, v0, :existing
    invoke-static {{p0}}, {OWNER}->label(Landroid/content/Context;)Ljava/lang/String;
    move-result-object p0
    return-object p0
    :existing
    const/16 v0, 0x8'''))
    method('VideoInfoUi', '.method public static bindStatistics(', lambda raw: once(raw,
        '    invoke-static {p0, p1}, Le/e/a/VideoDetails;->bind(Ljava/lang/Object;Landroid/view/View;)V',
        '    invoke-static {p0, p1}, Le/e/a/VideoDetails;->bind(Ljava/lang/Object;Landroid/view/View;)V'
        f'\n    invoke-static {{p0, p1}}, {OWNER}->onDetails(Ljava/lang/Object;Landroid/view/View;)V'))
    p = pkg/'VideoDetails.smali'
    p.write_text(once(p.read_text(), '.method private static open(Landroid/content/Context;Ljava/lang/String;)V',
                      '.method static open(Landroid/content/Context;Ljava/lang/String;)V'))


def allow_audited_classes(raw):
    lines = ''.join(f'  "Le/e/a/{name};",\n' for name in NEW)
    return once(raw, '  "Le/e/a/SettingsValueStyle246;",',
                lines + '  "Le/e/a/SettingsValueStyle246;",')


def expected_classes():
    return {Path(f'e/e/a/{name}.smali') for name in NEW}
