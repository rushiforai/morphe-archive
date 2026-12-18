#!/usr/bin/env python3
"""#23 static trace against the *unmodified* Discord 355.10 dex and Hermes bundle.

Requires work/issue23-dex/classes*.dex, work/tools/morphe.jar,
work/issue23-dexinspect.jar and work/new/assets/index.android.bundle. Inspector:
  work/tools/kotlinc/bin/kotlinc -cp work/tools/morphe.jar scripts/hbc/DexInspect.kt -d work/issue23-dexinspect.jar
These checks verify code paths, not Android drawing, server unfurls or screenshot provenance.
"""
import pathlib, subprocess, sys
ROOT = pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'scripts/hbc'))
from hbc import Bundle

def body(cls, method):
    p = subprocess.run(['java', '-Xmx768m', '-cp', 'work/issue23-dexinspect.jar:work/tools/morphe.jar',
                        'DexInspectKt', 'body', 'work/issue23-dex', cls, method], cwd=ROOT,
                       capture_output=True, text=True, check=True)
    if not p.stdout.startswith('== '): raise AssertionError(f'method not found: {cls} {method}')
    return p.stdout

def main():
    b = Bundle(str(ROOT / 'work/new/assets/index.android.bundle'))
    assert b.path(9372) == 'modules/markup_v2/native/transformNativeMarkupEmoji.tsx'
    assert 'transformNativeEmoji' in b.exports(9372)
    assert b.path(9385) == 'modules/messages/native/renderer/transformEmbeds.tsx'
    assert b.path(15606) == 'modules/messages/native/renderer/transformStickers.tsx'
    emoji = body('Lcom/facebook/imagepipeline/nativecode/b;', 'M')
    assert 'Lio/sentry/config/a;->H(' in emoji and 'Lzc/d;-><init>' in emoji
    cb = body('Lzc/d;', 'invoke')
    assert 'Lcom/facebook/imagepipeline/nativecode/b;->z(' in cb
    span = body('Lio/sentry/config/a;', 'H')
    setup = body('Lcom/facebook/imagepipeline/nativecode/b;', 'z')
    # A local static observation, not proof that no other layer/source rounds a native emoji.
    for method in (span, setup):
        assert 'Lbm/d;->a(F)' not in method and 'setClipToOutline' not in method
    model = body('Lbc/i;', 'toString')
    assert ', radiusPx=' in model and 'Lbc/i;->i:I' in model
    holder = body('Lzb/o;', 'f')
    assert 'Lbc/i;->i:I' in holder and 'Lfc/u;->b(' in holder
    embed = body('Lfc/u;', 'b')
    assert 'Lxg/c;->b(Landroid/view/View;I)V' in embed
    assert 'Lcom/discord/chat/presentation/message/view/EmbedViewResizingMediaView;' in embed
    clip = body('Lxg/c;', 'b')
    outline = body('Lxg/b;', 'getOutline')
    assert 'setClipToOutline(Z)' in clip and 'setOutlineProvider' in clip
    assert 'setRoundRect(IIIIF)' in outline
    print('PASS #23 static trace: custom emoji span and rounded embed-preview paths are distinct')
    print('LIMIT: not a rendering test; cannot identify which path generated the issue screenshot.')

if __name__ == '__main__': main()
