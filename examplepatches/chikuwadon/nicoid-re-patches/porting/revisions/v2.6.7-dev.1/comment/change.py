"""Apply scoped, guarded changes to v2.6.6's real disassembled definitions."""
from pathlib import Path
import re


def replace(text,old,new):
    if text.count(old)!=1:
        raise ValueError('expected one current instruction sequence: '+repr(old[:100]))
    return text.replace(old,new)


def method(text,sig,transform,required=()):
    pattern=r'^\.method [^\n]* '+re.escape(sig)+r'\n[\s\S]*?^\.end method'
    hits=re.findall(pattern,text,re.M)
    if len(hits)!=1:
        raise ValueError('current method drift: '+sig)
    original=hits[0]
    if any(x not in original for x in required):
        raise ValueError('current method anchors missing: '+sig)
    return replace(text,original,transform(original))


FPS='''.method public static fps(Ljava/lang/Object;)I
    .registers 9

    :try_start_fps
    check-cast p0, Landroid/view/View;
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v1
    invoke-static {v1}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
    move-result-object v2
    const-string v3, "comment_fps"
    const-string v4, "60"
    invoke-interface {v2, v3, v4}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v3
    const-string v4, "0"
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v4
    if-eqz v4, :fps_numeric
    const/4 v0, 0x0
    goto :fps_cast

    :fps_numeric
    invoke-static {v3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I
    move-result v0
    const/16 v3, 0x78
    invoke-static {v3, v0}, Ljava/lang/Math;->min(II)I
    move-result v0
    const/4 v3, 0x1
    invoke-static {v3, v0}, Ljava/lang/Math;->max(II)I
    move-result v0

    :fps_cast
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v3
    invoke-virtual {v3}, Ljava/lang/Class;->getName()Ljava/lang/String;
    move-result-object v3
    const-string v4, "ChormecastSenderService"
    invoke-virtual {v3, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v3
    if-eqz v3, :fps_request
    const-string v3, "comment_cast_min"
    const/4 v4, 0x1
    invoke-interface {v2, v3, v4}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v3
    if-eqz v3, :fps_request
    const/16 v3, 0x1e
    if-nez v0, :fps_cast_cap
    move v0, v3
    goto :fps_request
    :fps_cast_cap
    invoke-static {v3, v0}, Ljava/lang/Math;->min(II)I
    move-result v0

    :fps_request
    # Zero clears the app's refresh-rate preference, not a request for a
    # higher display mode. Only the TextureView Choreographer accepts zero.
    invoke-static {p0, v0}, Le/e/a/CommentDisplay;->request(Landroid/view/View;I)V
    if-nez v0, :fps_done
    instance-of v3, p0, Landroid/view/TextureView;
    if-nez v3, :fps_done
    invoke-static {p0}, Le/e/a/CommentMotion;->legacyRate(Landroid/view/View;)I
    move-result v0
    :fps_done
    :try_end_fps
    .catch Ljava/lang/Exception; {:try_start_fps .. :try_end_fps} :fps_failure
    return v0

    :fps_failure
    move-exception v1
    const/16 v0, 0x3c
    return v0
.end method'''

LEGACY='''.method private static legacyRate(Landroid/view/View;)I
    .registers 4

    :try_start_legacy
    invoke-virtual {p0}, Landroid/view/View;->getDisplay()Landroid/view/Display;
    move-result-object p0
    if-eqz p0, :legacy_default
    invoke-virtual {p0}, Landroid/view/Display;->getRefreshRate()F
    move-result v0
    invoke-static {v0}, Ljava/lang/Math;->round(F)I
    move-result v0
    const/4 v1, 0x1
    if-lt v0, v1, :legacy_default
    const/16 v1, 0x3e8
    if-gt v0, v1, :legacy_default
    return v0
    :try_end_legacy
    .catch Ljava/lang/Exception; {:try_start_legacy .. :try_end_legacy} :legacy_error
    :legacy_error
    move-exception v0
    :legacy_default
    const/16 v0, 0x3c
    return v0
.end method'''

RELATIVE='''.method public static relativePosition(Ljava/lang/Object;)F
    .registers 2
    invoke-static {p0}, Le/e/a/CommentMotion;->state(Ljava/lang/Object;)Le/e/a/CommentMotionRules;
    move-result-object p0
    invoke-virtual {p0}, Le/e/a/CommentMotionRules;->relativePosition()F
    move-result v0
    return v0
.end method'''


def motion(text):
    text=method(text,'fps(Ljava/lang/Object;)I',lambda _: FPS,('"comment_fps"','"60"','0x78','"comment_cast_min"','CommentDisplay;->request'))
    def frame(body):
        body=replace(body,'.registers 8','.registers 12')
        body=replace(body,
            'invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J\n\n    move-result-wide v1',
            'invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J\n\n'
            '    move-result-wide v7\n\n    const-wide/32 v9, 0xf4240\n\n    div-long v1, v7, v9')
        return replace(body,'invoke-virtual/range {v0 .. v6}, Le/e/a/CommentMotionRules;->frame(JIFZZ)V',
            'move-wide v1, v7\n\n    invoke-virtual/range {v0 .. v6}, Le/e/a/CommentMotionRules;->frameNanos(JIFZZ)V')
    text=method(text,'frame(Ljava/lang/Object;)V',frame)
    def period(body):
        return replace(body,
            'move-result p0\n\n    int-to-long v0, p0',
            'move-result v0\n\n    if-nez v0, :period_numeric\n\n    check-cast p0, Landroid/view/View;\n\n'
            '    invoke-static {p0}, Le/e/a/CommentMotion;->legacyRate(Landroid/view/View;)I\n\n    move-result v0\n\n'
            '    :period_numeric\n    int-to-long v0, v0')
    text=method(text,'period(Ljava/lang/Object;)J',period)
    return text+'\n\n'+LEGACY+'\n\n'+RELATIVE+'\n'


def frames(text):
    def ctor(body):
        body=replace(body,'const/16 p1, 0x78',
            'if-nez p3, :fixed_period\n\n    const-wide/16 v0, 0x0\n\n    goto :store_period\n\n    :fixed_period\n    const/16 p1, 0x78')
        return replace(body,'iput-wide v0, p0, Le/e/a/CommentFrames;->periodNs:J',
            ':store_period\n    iput-wide v0, p0, Le/e/a/CommentFrames;->periodNs:J')
    text=method(text,'<init>(Landroid/view/TextureView;Ljava/lang/Runnable;I)V',ctor)
    # Zero stays the unthrottled VSync sentinel.  nextDueNs=0 means
    # eligible; doFrame already owns visibility, cancellation and repost.
    return method(text,'nextDeadline(JJJ)J',lambda body:replace(body,
        'const-wide/16 v0, 0x0\n\n    cmp-long v2, p0, v0',
        'const-wide/16 v0, 0x0\n\n    cmp-long v2, p4, v0\n\n    if-lez v2, :vsync_due\n\n'
        '    cmp-long v2, p0, v0') .replace('    :goto_1b\n    return-wide p0','    :goto_1b\n    return-wide p0\n\n    :vsync_due\n    return-wide v0'))


def state(text):
    # Keep all flags already present; only add subpixel text to both paints.
    text=replace(text,'const/4 v1, 0x1\n\n    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V',
        'const/16 v1, 0x81\n\n    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V')
    return replace(text,'iput-object v0, p0, Le/e/a/ScrollingComments267$State;->outline:Landroid/graphics/Paint;',
        'iput-object v0, p0, Le/e/a/ScrollingComments267$State;->outline:Landroid/graphics/Paint;\n\n    const/4 v1, 0x1')


def live(text):
    text=replace(text,'const/4 v1, 0x3\n\n    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V',
        'const/16 v1, 0x83\n\n    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V')
    # v1 is subsequently the array dimension, not a Paint flag.
    return replace(text,'iput-object v0, p0, Le/e/a/NicoliveCommentsView;->outline:Landroid/graphics/Paint;\n\n    const/4 v2, 0x2',
        'iput-object v0, p0, Le/e/a/NicoliveCommentsView;->outline:Landroid/graphics/Paint;\n\n    const/4 v1, 0x3\n\n    const/4 v2, 0x2')


def literal(s):
    return '"'+s.encode('unicode_escape').decode('ascii').replace('\\U','\\u')+'"'


def review(text):
    def update(body):
        body=replace(body,'const/4 v2, 0x5\n\n    new-array v4, v2, [Ljava/lang/CharSequence;',
            'const/4 v2, 0x6\n\n    new-array v4, v2, [Ljava/lang/CharSequence;')
        body=replace(body,'aput-object v5, v4, v9\n\n    invoke-virtual {v1, v4}, Landroid/preference/ListPreference;->setEntries',
            'aput-object v5, v4, v9\n\n'
            '    const-string/jumbo v5, '+literal('無制限')+'\n\n    const-string v6, "Unlimited"\n\n    const-string/jumbo v7, '+literal('無限制')+
            '\n\n    invoke-static {p0, v5, v6, v7}, Le/e/a/Review181;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;'
            '\n\n    move-result-object v5\n\n    const/4 v6, 0x5\n\n    aput-object v5, v4, v6\n\n    const/4 v6, 0x1\n\n    const/4 v7, 0x2\n\n'
            '    invoke-virtual {v1, v4}, Landroid/preference/ListPreference;->setEntries')
        body=replace(body,'aput-object v4, v2, v9\n\n    invoke-virtual {v1, v2}, Landroid/preference/ListPreference;->setEntryValues',
            'aput-object v4, v2, v9\n\n    const-string v4, "0"\n\n    const/4 v5, 0x5\n\n    aput-object v4, v2, v5\n\n    invoke-virtual {v1, v2}, Landroid/preference/ListPreference;->setEntryValues')
        body=replace(body,'    .line 30\n    const-string v2,', '    invoke-static {}, Le/e/a/SettingsBackupData;->registerCommentFps()V\n\n    .line 30\n    const-string v2,')
        body=replace(body,literal('Set the comment-rendering frame-rate limit. Actual performance depends on the device and display refresh rate.'),
            literal('Choose comment FPS. Unlimited draws at the display refresh rate. Actual performance depends on the device.'))
        body=replace(body,literal('設定留言繪製的幀率上限。實際幀率取決於裝置效能與螢幕更新率。'),literal('設定留言繪製的幀率上限。無限制: 配合螢幕更新率繪製。實際幀率取決於裝置效能。'))
        return replace(body,literal('コメント描画の上限を選択します。実際のフレームレートは端末性能と画面の更新頻度に依存します。'),
            literal('コメント描画の上限を選択します。無制限: ディスプレイのリフレッシュレートに合わせて描画。実際のフレームレートは端末性能に依存します。'))
    return method(text,'settings(Landroid/preference/PreferenceActivity;)V',update)


def description(text):
    text=replace(text,literal('Choose the drawing frame rate for on-screen comments'),literal('Choose comment FPS. Unlimited draws at the display refresh rate.'))
    text=replace(text,literal('設定畫面留言的繪製影格率'),literal('設定畫面留言的繪製影格率。無限制: 配合螢幕更新率繪製'))
    return replace(text,literal('画面に表示するコメントの描画フレームレートを設定します'),literal('コメントの描画フレームレートを選択します。無制限: ディスプレイのリフレッシュレートに合わせて描画'))


def backup(text):
    method_body=""".method static registerCommentFps()V
    .registers 3
    sget-object v0, Le/e/a/SettingsBackupData;->TYPES:Ljava/util/Map;
    const-string v1, "comment_fps"
    const-string v2, "string"
    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    new-instance v0, Ljava/util/HashSet;
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V
"""
    for choice in ('25','30','60','90','120','0'):
        method_body+=f'    const-string v2, "{choice}"\n    invoke-interface {{v0, v2}}, Ljava/util/Set;->add(Ljava/lang/Object;)Z\n'
    method_body+="""    sget-object v2, Le/e/a/SettingsBackupData;->VALUES:Ljava/util/Map;
    invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method
"""
    text=method(text,'<clinit>()V',lambda body:replace(body,'    return-void\n.end method',
        '    invoke-static {}, Le/e/a/SettingsBackupData;->registerCommentFps()V\n\n    return-void\n.end method'))
    return text+'\n\n'+method_body


def apply(roots):
    root=Path(roots['helper'])/'e/e/a'
    transformations={
        'CommentMotion':motion,'CommentFrames':frames,
        'ScrollingComments267':lambda text:replace(text,'CommentMotion;->position(Ljava/lang/Object;)F','CommentMotion;->relativePosition(Ljava/lang/Object;)F'),
        'ScrollingComments267$State':state,'NicoliveCommentsView':live,'Review181':review,
        'SettingsDisplay216':description,'SettingsBackupData':backup}
    for name,fn in transformations.items():
        p=root/(name+'.smali')
        p.write_text(fn(p.read_text(encoding='utf8')),encoding='utf8')
