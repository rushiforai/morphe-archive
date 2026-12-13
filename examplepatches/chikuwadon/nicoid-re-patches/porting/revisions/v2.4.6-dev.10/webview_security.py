"""Apply shared WebView policy and guard the API-21 mixed-content call."""
from pathlib import Path
import re


POLICY = 'Le/e/a/WebViewSecurityPolicy;->apply(Landroid/webkit/WebView;)V'
MIXED_CALL = 'Landroid/webkit/WebSettings;->setMixedContentMode(I)V'
SKIP_LABEL = ':nicoid_webview_api21_skip'


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one WebView security insertion point')
    return text.replace(old, new, 1)


def patch_nicoad(method):
    if POLICY in method:
        raise ValueError('Nico-ad WebView policy already applied')
    if SKIP_LABEL in method:
        raise ValueError('Nico-ad API guard already applied')

    get_settings = re.search(
        r'(?m)^(?P<indent>    )invoke-virtual \{(?P<web>v\d+)\}, '
        r'Landroid/webkit/WebView;->getSettings\(\)Landroid/webkit/WebSettings;\n'
        r'(?:[ \t]*\n)*[ \t]*'
        r'[ \t]*move-result-object (?P<settings>v\d+)$', method)
    if get_settings is None:
        raise ValueError('Unexpected Nico-ad WebView settings setup')
    web = get_settings.group('web')
    setup_end = get_settings.end()
    method = method[:setup_end] + '\n\n' + get_settings.group('indent') + \
        'invoke-static {' + web + '}, ' + POLICY + method[setup_end:]

    calls = list(re.finditer(
        r'(?m)^(?P<indent>    )invoke-virtual \{(?P<settings>v\d+), (?P<mode>v\d+)\}, '
        + re.escape(MIXED_CALL) + r'$', method))
    if len(calls) != 1:
        raise ValueError('Expected exactly one Nico-ad mixed-content call')
    call = calls[0]
    following = method[call.end():]
    api26 = re.search(
        r'(?m)^\s*sget (?P<api>v\d+), Landroid/os/Build\$VERSION;->SDK_INT:I\n'
        r'(?:[ \t]*\n)*[ \t]*const/16 (?P<level>v\d+), 0x1a\n'
        r'(?:[ \t]*\n)*[ \t]*'
        r'\s*if-lt (?P=api), (?P=level), :[A-Za-z0-9_]+$', following)
    if api26 is None:
        raise ValueError('Could not reuse the verified API-26 scratch registers')
    gap = following[:api26.start()]
    if any(line.strip() and not line.lstrip().startswith(('.line ', '#')) for line in gap.splitlines()):
        raise ValueError('Unexpected instructions before the API-26 Safe Browsing guard')
    api, level = api26.group('api', 'level')
    guarded_call = (
        f'{call.group("indent")}sget {api}, Landroid/os/Build$VERSION;->SDK_INT:I\n'
        f'{call.group("indent")}const/16 {level}, 0x15\n'
        f'{call.group("indent")}if-lt {api}, {level}, {SKIP_LABEL}\n'
        f'{call.group("indent")}invoke-virtual {{{call.group("settings")}, {call.group("mode")}}}, {MIXED_CALL}\n'
        f'{call.group("indent")}{SKIP_LABEL}'
    )
    return method[:call.start()] + guarded_call + method[call.end():]


def apply(root):
    path = root / 'helpers.mpe.src/e/e/a/Nicoad190.smali'
    text = path.read_text()
    signature = '.method static open(Landroid/content/Context;Ljava/lang/String;)V'
    if text.count(signature) != 1:
        raise ValueError('Unexpected Nico-ad open method')
    begin = text.index(signature)
    end = text.index('.end method', begin)
    method = text[begin:end]
    text = text[:begin] + patch_nicoad(method) + text[end:]
    path.write_text(text)
