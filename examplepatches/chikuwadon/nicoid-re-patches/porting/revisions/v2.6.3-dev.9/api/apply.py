#!/usr/bin/env python3
"""Apply exact Android API28 capability guards to four reviewed dev.8 types.

Input is the combined targeted smali tree: three helper classes and one
Cast sdk-3 class. No runtime/library, resource, protocol or game changes.
"""
from pathlib import Path
import re,sys
root=Path(sys.argv[1])/'e/e/a'
names=('DownloadUi115','PlayerActions281$OpenPicker','Mp4Transfer115','Mp3Audio214')

def once(s,a,b):
    if s.count(a)!=1:raise ValueError(f"expected exact anchor once: {a!r}, got {s.count(a)}")
    return s.replace(a,b,1)

def method(s,signature,edit):
    pattern=r'^\.method [^\n]*'+re.escape(signature)+r'\n.*?^\.end method'
    hits=list(re.finditer(pattern,s,re.M|re.S))
    if len(hits)!=1:raise ValueError(signature)
    a=hits[0]
    return s[:a.start()]+edit(a.group())+s[a.end():]

def heading(s,signature,view,flag,sdk,tmp,label):
    call=f'    invoke-virtual {{{view}, {flag}}}, Landroid/widget/TextView;->setAccessibilityHeading(Z)V'
    guard=f'''    sget {sdk}, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 {tmp}, 0x1c

    if-lt {sdk}, {tmp}, :{label}

{call}

    :{label}'''
    if label in s:raise ValueError('already patched')
    return method(s,signature,lambda m:once(m,call,guard))

def mp4(m):
    before='''    iget-object v11, v15, Le/e/a/Mp4Transfer115$Track;->extractor:Landroid/media/MediaExtractor;

    invoke-virtual {v11}, Landroid/media/MediaExtractor;->getSampleSize()J

    move-result-wide v16

    int-to-long v12, v8

    cmp-long v11, v16, v12

    if-gtz v11, :cond_105

    iget-object v11, v15, Le/e/a/Mp4Transfer115$Track;->extractor:Landroid/media/MediaExtractor;'''
    after='''    sget v11, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v12, 0x1c

    if-lt v11, v12, :qa9_mp4_read

'''+before.rsplit('\n\n    iget-object',1)[0]+'''

    :qa9_mp4_read
    iget-object v11, v15, Le/e/a/Mp4Transfer115$Track;->extractor:Landroid/media/MediaExtractor;'''
    m=once(m,before,after)
    m=once(m,'''    move-result v17

    if-ltz v17, :cond_fc

    iget-object v11, v15, Le/e/a/Mp4Transfer115$Track;->extractor:Landroid/media/MediaExtractor;''','''    move-result v17

    if-ltz v17, :cond_fc

    move/from16 v11, v17

    if-gt v11, v8, :cond_105

    iget-object v11, v15, Le/e/a/Mp4Transfer115$Track;->extractor:Landroid/media/MediaExtractor;''')
    return m

def mp3(m):
    before='''    invoke-virtual {v1}, Landroid/media/MediaExtractor;->getSampleSize()J'''
    m=once(m,before,'''    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v9, 0x1c

    if-lt v7, v9, :qa9_mp3_read

'''+before)
    m=once(m,'''    if-gtz v7, :cond_b2

    .line 170''','''    if-gtz v7, :cond_b2

    :qa9_mp3_read
    .line 170''')
    m=once(m,'''    move-result v8

    if-gez v8, :cond_92

    :cond_7d''',r'''    move-result v8

    if-ltz v8, :qa9_mp3_truncated

    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    move-result v7

    if-gt v8, v7, :cond_b2

    goto :cond_92

    :qa9_mp3_truncated
    new-instance v7, Ljava/io/IOException;

    const-string/jumbo v9, "\u97f3\u58f0\u30c7\u30fc\u30bf\u304c\u9014\u4e2d\u3067\u7d42\u4e86\u3057\u307e\u3057\u305f"

    invoke-direct {v7, v9}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw v7

    :cond_7d''')
    return m

patches={}
for n in names:
    p=root/(n+'.smali')
    s=p.read_text()
    if n=='DownloadUi115':
        patched=heading(s,'show(Landroid/app/Activity;)V','v3','v5','v6','v8','qa9_download_heading_done')
    elif n=='PlayerActions281$OpenPicker':
        patched=heading(s,'onClick(Landroid/view/View;)V','v7','v5','v8','v10','qa9_cast_heading_done')
    elif n=='Mp4Transfer115':
        patched=method(s,'platformMux(Ljava/util/List;Ljava/io/File;)V',mp4)
    else:
        patched=method(s,'muxPlatform(Le/e/a/Mp4Transfer115;Ljava/io/File;Ljava/io/File;)V',mp3)
    if patched==s:raise ValueError(n+' unchanged')
    patches[p]=patched
# Validate all exact anchors before writing any file.
for p,s in patches.items():p.write_text(s)
print('PASS 4 exact API28 guard types (helpers 3, Cast sdk-3 1)')
