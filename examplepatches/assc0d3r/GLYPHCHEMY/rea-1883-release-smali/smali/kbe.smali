.class public final Lkbe;
.super Lojv;
.source "PG"

# interfaces
.implements Lrjr;
.implements Lnzf;
.implements Lkaq;


# static fields
.field public static final a:Lxhg;

.field public static final b:Locc;

.field public static final c:Lomh;

.field private static final s:Lomh;

.field private static final t:Lrfe;


# instance fields
.field private final A:Lphe;

.field private final B:Lpmi;

.field private final C:Ljava/lang/Runnable;

.field private D:J

.field public d:Lkbd;

.field public final e:Lkao;

.field public f:Z

.field public g:Lpfg;

.field public final h:Ljava/util/function/ToIntFunction;

.field public i:Lrli;

.field public final j:Lqzm;

.field public k:Z

.field public l:Lrjs;

.field public final m:Lqhw;

.field public final n:Lkar;

.field public o:Z

.field public p:Ljava/lang/Integer;

.field public q:Z

.field public r:I

.field private u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

.field private v:Landroid/view/View;

.field private w:Landroid/view/View;

.field private volatile x:Z

.field private y:Z

.field private final z:Lqpd;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkbe;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Locc;

    .line 10
    .line 11
    const-string v1, "StylusModule"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lkbe;->b:Locc;

    .line 17
    .line 18
    const-string v0, "avoid_show_vk_timeout"

    .line 19
    .line 20
    const-wide/16 v1, 0x3e8

    .line 21
    .line 22
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lkbe;->s:Lomh;

    .line 27
    .line 28
    const-string v0, "dynamicColorApps"

    .line 29
    .line 30
    const-string v1, "com.google.*,com.android.*"

    .line 31
    .line 32
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Lkbe;->c:Lomh;

    .line 37
    .line 38
    invoke-static {v0}, Lrfe;->a(Lomh;)Lrfe;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Lkbe;->t:Lrfe;

    .line 43
    .line 44
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lkai;

    .line 5
    .line 6
    const/4 v1, 0x5

    .line 7
    invoke-direct {v0, p0, v1}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    new-instance v2, Lkai;

    .line 11
    .line 12
    invoke-direct {v2, p0, v1}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    sget-object v3, Lrjw;->a:Lqpc;

    .line 16
    .line 17
    invoke-static {v0, v2, v3}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iput-object v0, p0, Lkbe;->z:Lqpd;

    .line 22
    .line 23
    new-instance v0, Lkbb;

    .line 24
    .line 25
    invoke-direct {v0, p0}, Lkbb;-><init>(Lkbe;)V

    .line 26
    .line 27
    .line 28
    iput-object v0, p0, Lkbe;->A:Lphe;

    .line 29
    .line 30
    new-instance v0, Lkbc;

    .line 31
    .line 32
    invoke-direct {v0, p0}, Lkbc;-><init>(Lkbe;)V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Lkbe;->B:Lpmi;

    .line 36
    .line 37
    new-instance v0, Lkar;

    .line 38
    .line 39
    invoke-direct {v0, p0}, Lkar;-><init>(Lkaq;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lkbe;->n:Lkar;

    .line 43
    .line 44
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    iput-object v0, p0, Lkbe;->m:Lqhw;

    .line 49
    .line 50
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-static {p1}, Lhjb;->a(Landroid/content/Context;)Lhjb;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    new-instance v3, Lkao;

    .line 59
    .line 60
    new-instance v4, Lacjv;

    .line 61
    .line 62
    invoke-direct {v4, p0}, Lacjv;-><init>(Lkbe;)V

    .line 63
    .line 64
    .line 65
    iget-object v2, v2, Lhjb;->f:Lhjf;

    .line 66
    .line 67
    invoke-direct {v3, p1, v0, v4, v2}, Lkao;-><init>(Landroid/content/Context;Lqhw;Lacjv;Lhjf;)V

    .line 68
    .line 69
    .line 70
    iput-object v3, p0, Lkbe;->e:Lkao;

    .line 71
    .line 72
    new-instance v0, Lgbz;

    .line 73
    .line 74
    invoke-direct {v0, v1}, Lgbz;-><init>(I)V

    .line 75
    .line 76
    .line 77
    iput-object v0, p0, Lkbe;->h:Ljava/util/function/ToIntFunction;

    .line 78
    .line 79
    new-instance v0, Lkai;

    .line 80
    .line 81
    const/4 v1, 0x6

    .line 82
    invoke-direct {v0, p0, v1}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    iput-object v0, p0, Lkbe;->C:Ljava/lang/Runnable;

    .line 86
    .line 87
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    iput-object p1, p0, Lkbe;->j:Lqzm;

    .line 92
    .line 93
    return-void
.end method

.method private static G(Landroid/content/Context;)Lbmt;
    .locals 2

    .line 1
    const-class v0, Landroid/view/WindowManager;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/view/WindowManager;

    .line 8
    .line 9
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowManager;)Landroid/view/WindowMetrics;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowMetrics;)Landroid/graphics/Rect;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowMetrics;)Landroid/graphics/Rect;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    new-instance v1, Lbmt;

    .line 38
    .line 39
    invoke-direct {v1, v0, p0}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    return-object v1
.end method

.method private static H(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 2

    .line 1
    const-string v0, "accessoryInputMode"

    .line 2
    .line 3
    invoke-static {v0, p0}, Lodi;->ap(Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x0

    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 11
    .line 12
    invoke-virtual {p0, v1}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p0}, Lmsa;->a(Ljava/lang/String;)Lmsa;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    sget-object v1, Lmsa;->a:Lmsa;

    .line 21
    .line 22
    if-ne p0, v1, :cond_0

    .line 23
    .line 24
    const/4 v0, 0x1

    .line 25
    :cond_0
    return v0
.end method

.method private final I(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lkbe;->e:Lkao;

    .line 6
    .line 7
    iget-object v3, v0, Lkbe;->g:Lpfg;

    .line 8
    .line 9
    iput-object v3, v2, Lkao;->i:Lpfg;

    .line 10
    .line 11
    iget-boolean v3, v0, Lkbe;->k:Z

    .line 12
    .line 13
    invoke-virtual {v2, v1, v3}, Lkao;->o(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const-string v3, "startStylusHandwritingInternal"

    .line 18
    .line 19
    const-string v4, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 20
    .line 21
    const/4 v5, 0x0

    .line 22
    const-string v6, "StylusModule.java"

    .line 23
    .line 24
    if-nez v2, :cond_0

    .line 25
    .line 26
    sget-object v0, Lkbe;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lxhd;

    .line 33
    .line 34
    const/16 v1, 0x207

    .line 35
    .line 36
    invoke-interface {v0, v4, v3, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    check-cast v0, Lxhd;

    .line 41
    .line 42
    const-string v1, "failed to activate handwriting event handler."

    .line 43
    .line 44
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    return v5

    .line 48
    :cond_0
    invoke-virtual {v0}, Lojv;->af()Landroid/content/Context;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    const-string v7, "disableStylusHandwriting"

    .line 53
    .line 54
    invoke-static {v2, v7, v1}, Lodi;->w(Landroid/content/Context;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-nez v2, :cond_f

    .line 59
    .line 60
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    invoke-virtual {v2}, Loki;->j()Landroid/content/Context;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    const-string v7, "layout_inflater"

    .line 69
    .line 70
    invoke-virtual {v2, v7}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v7

    .line 74
    check-cast v7, Landroid/view/LayoutInflater;

    .line 75
    .line 76
    if-nez v7, :cond_1

    .line 77
    .line 78
    sget-object v0, Lkbe;->a:Lxhg;

    .line 79
    .line 80
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    check-cast v0, Lxhd;

    .line 85
    .line 86
    const/16 v1, 0x212

    .line 87
    .line 88
    invoke-interface {v0, v4, v3, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    check-cast v0, Lxhd;

    .line 93
    .line 94
    const-string v1, "failed to get inflater"

    .line 95
    .line 96
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    return v5

    .line 100
    :cond_1
    invoke-static {v2}, Lkbe;->G(Landroid/content/Context;)Lbmt;

    .line 101
    .line 102
    .line 103
    move-result-object v8

    .line 104
    iget-object v9, v8, Lbmt;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v9, Ljava/lang/Integer;

    .line 107
    .line 108
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 109
    .line 110
    .line 111
    move-result v9

    .line 112
    iget-object v8, v8, Lbmt;->b:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v8, Ljava/lang/Integer;

    .line 115
    .line 116
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 117
    .line 118
    .line 119
    move-result v8

    .line 120
    iget-object v10, v0, Lkbe;->v:Landroid/view/View;

    .line 121
    .line 122
    if-nez v10, :cond_2

    .line 123
    .line 124
    new-instance v10, Landroid/widget/FrameLayout;

    .line 125
    .line 126
    invoke-direct {v10, v2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 127
    .line 128
    .line 129
    const v2, 0x7f0e07a8

    .line 130
    .line 131
    .line 132
    invoke-virtual {v7, v2, v10, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 133
    .line 134
    .line 135
    move-result-object v10

    .line 136
    const v2, 0x7f0b2912

    .line 137
    .line 138
    .line 139
    invoke-virtual {v10, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 140
    .line 141
    .line 142
    move-result-object v2

    .line 143
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 144
    .line 145
    if-eqz v2, :cond_2

    .line 146
    .line 147
    iget-object v7, v0, Lkbe;->u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 148
    .line 149
    if-eqz v7, :cond_2

    .line 150
    .line 151
    invoke-virtual {v7, v2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->o(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 152
    .line 153
    .line 154
    :cond_2
    move-object v11, v10

    .line 155
    new-instance v2, Landroid/view/ViewGroup$LayoutParams;

    .line 156
    .line 157
    invoke-direct {v2, v9, v8}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 158
    .line 159
    .line 160
    iget-object v12, v0, Lkbe;->w:Landroid/view/View;

    .line 161
    .line 162
    iget-object v7, v0, Lkbe;->u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 163
    .line 164
    if-eqz v7, :cond_3

    .line 165
    .line 166
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->d()V

    .line 167
    .line 168
    .line 169
    :cond_3
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 170
    .line 171
    .line 172
    move-result-object v7

    .line 173
    invoke-virtual {v7}, Loki;->E()Lqxf;

    .line 174
    .line 175
    .line 176
    move-result-object v10

    .line 177
    iget-boolean v7, v0, Lkbe;->o:Z

    .line 178
    .line 179
    const/4 v13, 0x1

    .line 180
    if-eqz v7, :cond_4

    .line 181
    .line 182
    if-eqz v12, :cond_4

    .line 183
    .line 184
    invoke-static {v11}, Ltrw;->w(Landroid/view/View;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v11, v2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 188
    .line 189
    .line 190
    const/4 v15, 0x0

    .line 191
    const/16 v16, 0x0

    .line 192
    .line 193
    move v2, v13

    .line 194
    const v13, 0x8100

    .line 195
    .line 196
    .line 197
    const/4 v14, 0x0

    .line 198
    move v7, v2

    .line 199
    invoke-static/range {v10 .. v16}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 200
    .line 201
    .line 202
    new-instance v2, Leyp;

    .line 203
    .line 204
    const/16 v10, 0x9

    .line 205
    .line 206
    invoke-direct {v2, v0, v10}, Leyp;-><init>(Ljava/lang/Object;I)V

    .line 207
    .line 208
    .line 209
    invoke-virtual {v11, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 210
    .line 211
    .line 212
    goto :goto_1

    .line 213
    :cond_4
    move v7, v13

    .line 214
    iget-object v10, v0, Lkbe;->l:Lrjs;

    .line 215
    .line 216
    if-eqz v10, :cond_8

    .line 217
    .line 218
    invoke-interface {v10}, Lrjs;->getStylusHandwritingWindow()Landroid/view/Window;

    .line 219
    .line 220
    .line 221
    move-result-object v10

    .line 222
    invoke-virtual {v11}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 223
    .line 224
    .line 225
    move-result-object v12

    .line 226
    if-eqz v12, :cond_5

    .line 227
    .line 228
    iget v13, v12, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 229
    .line 230
    iget v14, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 231
    .line 232
    if-ne v13, v14, :cond_5

    .line 233
    .line 234
    iget v12, v12, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 235
    .line 236
    iget v13, v2, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 237
    .line 238
    if-ne v12, v13, :cond_5

    .line 239
    .line 240
    move v13, v5

    .line 241
    goto :goto_0

    .line 242
    :cond_5
    move v13, v7

    .line 243
    :goto_0
    if-eqz v10, :cond_6

    .line 244
    .line 245
    invoke-virtual {v11}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 246
    .line 247
    .line 248
    move-result-object v12

    .line 249
    invoke-virtual {v10}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 250
    .line 251
    .line 252
    move-result-object v14

    .line 253
    invoke-virtual {v14}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 254
    .line 255
    .line 256
    move-result-object v14

    .line 257
    if-ne v12, v14, :cond_7

    .line 258
    .line 259
    :cond_6
    if-eqz v13, :cond_8

    .line 260
    .line 261
    :cond_7
    invoke-static {v11}, Ltrw;->w(Landroid/view/View;)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v10, v11, v2}, Landroid/view/Window;->setContentView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 265
    .line 266
    .line 267
    :cond_8
    :goto_1
    iput-object v11, v0, Lkbe;->v:Landroid/view/View;

    .line 268
    .line 269
    const/high16 v2, 0x40000000    # 2.0f

    .line 270
    .line 271
    invoke-static {v9, v2}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 272
    .line 273
    .line 274
    move-result v10

    .line 275
    invoke-static {v8, v2}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 276
    .line 277
    .line 278
    move-result v2

    .line 279
    invoke-virtual {v11, v10, v2}, Landroid/view/View;->measure(II)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v11, v5, v5, v9, v8}, Landroid/view/View;->layout(IIII)V

    .line 283
    .line 284
    .line 285
    const v2, 0x7f0b03aa

    .line 286
    .line 287
    .line 288
    invoke-virtual {v11, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 289
    .line 290
    .line 291
    move-result-object v2

    .line 292
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/stylus/LowLatencyHandwritingOverlayView;

    .line 293
    .line 294
    if-eqz v2, :cond_e

    .line 295
    .line 296
    iget-object v8, v2, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;->b:Landroid/widget/ImageView;

    .line 297
    .line 298
    const/4 v9, 0x0

    .line 299
    invoke-virtual {v8, v9}, Landroid/widget/ImageView;->setImageBitmap(Landroid/graphics/Bitmap;)V

    .line 300
    .line 301
    .line 302
    iget-object v8, v0, Lkbe;->p:Ljava/lang/Integer;

    .line 303
    .line 304
    if-eqz v8, :cond_9

    .line 305
    .line 306
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 307
    .line 308
    .line 309
    move-result v8

    .line 310
    invoke-static {v8}, Landroid/graphics/Color;->alpha(I)I

    .line 311
    .line 312
    .line 313
    move-result v8

    .line 314
    const/16 v9, 0x33

    .line 315
    .line 316
    if-lt v8, v9, :cond_9

    .line 317
    .line 318
    iget-object v1, v0, Lkbe;->p:Ljava/lang/Integer;

    .line 319
    .line 320
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 321
    .line 322
    .line 323
    move-result v1

    .line 324
    goto/16 :goto_3

    .line 325
    .line 326
    :cond_9
    invoke-virtual {v0}, Lojv;->af()Landroid/content/Context;

    .line 327
    .line 328
    .line 329
    move-result-object v8

    .line 330
    const v9, 0x1060024

    .line 331
    .line 332
    .line 333
    if-eqz v1, :cond_c

    .line 334
    .line 335
    sget-object v10, Lkbe;->t:Lrfe;

    .line 336
    .line 337
    invoke-static {v1}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v1

    .line 341
    invoke-virtual {v10, v1}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 342
    .line 343
    .line 344
    move-result v1

    .line 345
    if-eqz v1, :cond_c

    .line 346
    .line 347
    sget-object v1, Lrjt;->b:Lomh;

    .line 348
    .line 349
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v1

    .line 353
    check-cast v1, Ljava/lang/Boolean;

    .line 354
    .line 355
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 356
    .line 357
    .line 358
    move-result v1

    .line 359
    if-eqz v1, :cond_a

    .line 360
    .line 361
    new-instance v1, Landroid/view/ContextThemeWrapper;

    .line 362
    .line 363
    const v5, 0x7f150be7

    .line 364
    .line 365
    .line 366
    invoke-direct {v1, v8, v5}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 367
    .line 368
    .line 369
    const v5, 0x7f0404b9

    .line 370
    .line 371
    .line 372
    invoke-virtual {v8, v9}, Landroid/content/Context;->getColor(I)I

    .line 373
    .line 374
    .line 375
    move-result v8

    .line 376
    invoke-static {v1, v5, v8}, Lrrl;->a(Landroid/content/Context;II)I

    .line 377
    .line 378
    .line 379
    move-result v1

    .line 380
    goto :goto_3

    .line 381
    :cond_a
    new-instance v1, Landroid/view/ContextThemeWrapper;

    .line 382
    .line 383
    const v9, 0x10302e3

    .line 384
    .line 385
    .line 386
    invoke-direct {v1, v8, v9}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 387
    .line 388
    .line 389
    const v8, 0x1010590

    .line 390
    .line 391
    .line 392
    filled-new-array {v8}, [I

    .line 393
    .line 394
    .line 395
    move-result-object v8

    .line 396
    invoke-virtual {v1, v8}, Landroid/content/Context;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    .line 397
    .line 398
    .line 399
    move-result-object v8

    .line 400
    invoke-virtual {v8, v5, v7}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 401
    .line 402
    .line 403
    move-result v5

    .line 404
    invoke-virtual {v8}, Landroid/content/res/TypedArray;->recycle()V

    .line 405
    .line 406
    .line 407
    if-eq v7, v5, :cond_b

    .line 408
    .line 409
    const v5, 0x106003b

    .line 410
    .line 411
    .line 412
    goto :goto_2

    .line 413
    :cond_b
    const v5, 0x106003f

    .line 414
    .line 415
    .line 416
    :goto_2
    invoke-virtual {v1, v5}, Landroid/view/ContextThemeWrapper;->getColor(I)I

    .line 417
    .line 418
    .line 419
    move-result v1

    .line 420
    goto :goto_3

    .line 421
    :cond_c
    sget-object v1, Lrjt;->b:Lomh;

    .line 422
    .line 423
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object v1

    .line 427
    check-cast v1, Ljava/lang/Boolean;

    .line 428
    .line 429
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 430
    .line 431
    .line 432
    move-result v1

    .line 433
    if-eq v7, v1, :cond_d

    .line 434
    .line 435
    const v9, 0x106003d

    .line 436
    .line 437
    .line 438
    :cond_d
    invoke-virtual {v8, v9}, Landroid/content/Context;->getColor(I)I

    .line 439
    .line 440
    .line 441
    move-result v1

    .line 442
    :goto_3
    invoke-virtual {v2, v1}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;->c(I)V

    .line 443
    .line 444
    .line 445
    :cond_e
    sget-object v1, Lkbe;->a:Lxhg;

    .line 446
    .line 447
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 448
    .line 449
    .line 450
    move-result-object v1

    .line 451
    check-cast v1, Lxhd;

    .line 452
    .line 453
    const/16 v2, 0x232

    .line 454
    .line 455
    invoke-interface {v1, v4, v3, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 456
    .line 457
    .line 458
    move-result-object v1

    .line 459
    check-cast v1, Lxhd;

    .line 460
    .line 461
    const-string v2, "handwriting started"

    .line 462
    .line 463
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 464
    .line 465
    .line 466
    sget-object v1, Lrjw;->b:Lqpc;

    .line 467
    .line 468
    invoke-static {v1}, Lqpg;->g(Lqpc;)Z

    .line 469
    .line 470
    .line 471
    const/4 v1, 0x2

    .line 472
    iput v1, v0, Lkbe;->r:I

    .line 473
    .line 474
    const-wide/16 v1, 0x7d0

    .line 475
    .line 476
    invoke-virtual {v0, v1, v2}, Lkbe;->y(J)V

    .line 477
    .line 478
    .line 479
    move v5, v7

    .line 480
    :cond_f
    return v5
.end method


# virtual methods
.method public final A()V
    .locals 2

    .line 1
    iget-object p0, p0, Lkbe;->j:Lqzm;

    .line 2
    .line 3
    const v0, 0x7f140921

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lmtw;->a()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    invoke-static {}, Lmtq;->o()V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final B()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkbe;->C:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-static {p0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final C()V
    .locals 3

    .line 1
    invoke-static {}, Lrjw;->a()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lkbe;->j:Lqzm;

    .line 9
    .line 10
    const v2, 0x7f140967

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v2, v1}, Lcgm;->x(IZ)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    :cond_0
    iput-boolean v1, p0, Lkbe;->x:Z

    .line 21
    .line 22
    iget-boolean p0, p0, Lkbe;->x:Z

    .line 23
    .line 24
    if-nez p0, :cond_1

    .line 25
    .line 26
    invoke-static {}, Lmtq;->i()V

    .line 27
    .line 28
    .line 29
    :cond_1
    return-void
.end method

.method public final D(Landroid/view/MotionEvent;)Z
    .locals 3

    .line 1
    iget-boolean v0, p0, Lkbe;->x:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getToolType(I)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v2, 0x2

    .line 11
    if-ne v0, v2, :cond_4

    .line 12
    .line 13
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getAction()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    const/16 v2, 0x9

    .line 18
    .line 19
    if-eq v0, v2, :cond_4

    .line 20
    .line 21
    const/4 v2, 0x7

    .line 22
    if-eq v0, v2, :cond_4

    .line 23
    .line 24
    const/16 v2, 0xa

    .line 25
    .line 26
    if-eq v0, v2, :cond_4

    .line 27
    .line 28
    const/16 v2, 0xb

    .line 29
    .line 30
    if-eq v0, v2, :cond_4

    .line 31
    .line 32
    const/16 v2, 0xc

    .line 33
    .line 34
    if-eq v0, v2, :cond_4

    .line 35
    .line 36
    invoke-virtual {p0}, Lkbe;->B()V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lkbe;->u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 40
    .line 41
    if-eqz v0, :cond_0

    .line 42
    .line 43
    invoke-virtual {v0, p1}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->g(Landroid/view/MotionEvent;)V

    .line 44
    .line 45
    .line 46
    :cond_0
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    const/4 v0, 0x1

    .line 51
    if-nez p1, :cond_1

    .line 52
    .line 53
    iget-object p0, p0, Lkbe;->m:Lqhw;

    .line 54
    .line 55
    sget-object p1, Lrlj;->h:Lrlj;

    .line 56
    .line 57
    new-array v1, v1, [Ljava/lang/Object;

    .line 58
    .line 59
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    const/4 v2, 0x3

    .line 64
    if-eq p1, v2, :cond_2

    .line 65
    .line 66
    if-eq p1, v0, :cond_2

    .line 67
    .line 68
    const/4 v2, 0x6

    .line 69
    if-ne p1, v2, :cond_3

    .line 70
    .line 71
    :cond_2
    iget-object p0, p0, Lkbe;->m:Lqhw;

    .line 72
    .line 73
    sget-object p1, Lrlj;->i:Lrlj;

    .line 74
    .line 75
    new-array v1, v1, [Ljava/lang/Object;

    .line 76
    .line 77
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    :cond_3
    :goto_0
    move v1, v0

    .line 81
    :cond_4
    return v1
.end method

.method public final E(Landroid/view/inputmethod/EditorInfo;ILandroid/view/inputmethod/CursorAnchorInfo;)Z
    .locals 5

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    new-instance v1, Lkba;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, p1, v2}, Lkba;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    const-string v4, "onStartConnectionlessStylusHandwriting(EditorInfo{%s}, %d)"

    .line 14
    .line 15
    invoke-virtual {v0, v4, v1, v3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    new-instance v0, Landroid/view/inputmethod/EditorInfo;

    .line 19
    .line 20
    invoke-direct {v0}, Landroid/view/inputmethod/EditorInfo;-><init>()V

    .line 21
    .line 22
    .line 23
    iget-object p1, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 24
    .line 25
    iput-object p1, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 26
    .line 27
    iput p2, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 28
    .line 29
    sget-object p1, Lkbe;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    check-cast p1, Lxhd;

    .line 36
    .line 37
    const/16 p2, 0x3b6

    .line 38
    .line 39
    const-string v1, "StylusModule.java"

    .line 40
    .line 41
    const-string v3, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 42
    .line 43
    const-string v4, "onStartConnectionlessStylusHandwriting"

    .line 44
    .line 45
    invoke-interface {p1, v3, v4, p2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Lxhd;

    .line 50
    .line 51
    invoke-interface {p1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    const/4 p1, 0x1

    .line 55
    iput-boolean p1, p0, Lkbe;->k:Z

    .line 56
    .line 57
    iget-boolean p2, p0, Lkbe;->x:Z

    .line 58
    .line 59
    if-eqz p2, :cond_1

    .line 60
    .line 61
    invoke-direct {p0, v0}, Lkbe;->I(Landroid/view/inputmethod/EditorInfo;)Z

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    if-eqz p2, :cond_1

    .line 66
    .line 67
    if-eqz p3, :cond_0

    .line 68
    .line 69
    invoke-virtual {p0, p3}, Lkbe;->z(Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 70
    .line 71
    .line 72
    :cond_0
    move v2, p1

    .line 73
    :cond_1
    return v2
.end method

.method public final F(Lpfg;)Z
    .locals 7

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onStartStylusHandwriting(<inputConnectionOperator>)"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v1, 0x0

    .line 13
    if-nez v0, :cond_2

    .line 14
    .line 15
    sget-object v0, Lkbe;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Lxhd;

    .line 22
    .line 23
    const/16 v3, 0x1f4

    .line 24
    .line 25
    const-string v4, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 26
    .line 27
    const-string v5, "onStartStylusHandwriting"

    .line 28
    .line 29
    const-string v6, "StylusModule.java"

    .line 30
    .line 31
    invoke-interface {v2, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Lxhd;

    .line 36
    .line 37
    invoke-interface {v2}, Lxhd;->r()V

    .line 38
    .line 39
    .line 40
    iget-boolean v2, p0, Lkbe;->x:Z

    .line 41
    .line 42
    if-nez v2, :cond_0

    .line 43
    .line 44
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lxhd;

    .line 49
    .line 50
    const/16 p1, 0x1f6

    .line 51
    .line 52
    invoke-interface {p0, v4, v5, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    check-cast p0, Lxhd;

    .line 57
    .line 58
    const-string p1, "Stylus handwriting is not enabled!"

    .line 59
    .line 60
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    iget-object v0, p0, Lkbe;->i:Lrli;

    .line 65
    .line 66
    if-eqz v0, :cond_1

    .line 67
    .line 68
    invoke-interface {v0}, Lrli;->w()V

    .line 69
    .line 70
    .line 71
    :cond_1
    iput-object p1, p0, Lkbe;->g:Lpfg;

    .line 72
    .line 73
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {v0, p0}, Loki;->b(Lnzf;)V

    .line 78
    .line 79
    .line 80
    invoke-interface {p1}, Lpfg;->l()Landroid/view/inputmethod/EditorInfo;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    iput-boolean v1, p0, Lkbe;->k:Z

    .line 85
    .line 86
    invoke-direct {p0, p1}, Lkbe;->I(Landroid/view/inputmethod/EditorInfo;)Z

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    :cond_2
    :goto_0
    return v1
.end method

.method public final a()V
    .locals 5

    .line 1
    sget-object v0, Lkbe;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x266

    .line 10
    .line 11
    const-string v2, "StylusModule.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 14
    .line 15
    const-string v4, "onFinishStylusHandwriting"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    sget-object v0, Lkbe;->b:Locc;

    .line 27
    .line 28
    const-string v1, "onFinishStylusHandwriting()"

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-nez v0, :cond_6

    .line 38
    .line 39
    iget-object v0, p0, Lkbe;->i:Lrli;

    .line 40
    .line 41
    if-eqz v0, :cond_0

    .line 42
    .line 43
    invoke-interface {v0}, Lrli;->u()V

    .line 44
    .line 45
    .line 46
    :cond_0
    iget-object v0, p0, Lkbe;->e:Lkao;

    .line 47
    .line 48
    iget-object v1, v0, Lkao;->x:Ljava/lang/Runnable;

    .line 49
    .line 50
    invoke-static {v1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    iget-object v2, v0, Lkao;->p:Lqzm;

    .line 54
    .line 55
    const v3, 0x7f1409a3

    .line 56
    .line 57
    .line 58
    const/4 v4, 0x0

    .line 59
    invoke-virtual {v2, v3, v4}, Lqzm;->B(II)I

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    int-to-long v2, v2

    .line 64
    invoke-static {v1, v2, v3}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 65
    .line 66
    .line 67
    const/4 v1, 0x0

    .line 68
    iput-object v1, v0, Lkao;->i:Lpfg;

    .line 69
    .line 70
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-virtual {v0}, Loki;->E()Lqxf;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    iget-object v2, p0, Lkbe;->v:Landroid/view/View;

    .line 79
    .line 80
    if-eqz v2, :cond_1

    .line 81
    .line 82
    iget-boolean v3, p0, Lkbe;->o:Z

    .line 83
    .line 84
    if-eqz v3, :cond_1

    .line 85
    .line 86
    invoke-interface {v0, v2, v1, v4}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 87
    .line 88
    .line 89
    :cond_1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-virtual {v0, p0}, Loki;->d(Lnzf;)V

    .line 94
    .line 95
    .line 96
    iget-object v0, p0, Lkbe;->u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 97
    .line 98
    if-eqz v0, :cond_2

    .line 99
    .line 100
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i:Lhhu;

    .line 101
    .line 102
    const/4 v2, -0x1

    .line 103
    iput v2, v0, Lhhu;->e:I

    .line 104
    .line 105
    iput v2, v0, Lhhu;->f:I

    .line 106
    .line 107
    iget-object v0, v0, Lhhu;->g:Lhhs;

    .line 108
    .line 109
    invoke-interface {v0, v1}, Lhhs;->g(Landroid/graphics/Point;)V

    .line 110
    .line 111
    .line 112
    :cond_2
    iget-boolean v0, p0, Lkbe;->f:Z

    .line 113
    .line 114
    if-eqz v0, :cond_3

    .line 115
    .line 116
    invoke-static {}, Lmtq;->y()Z

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    if-nez v0, :cond_4

    .line 121
    .line 122
    :cond_3
    const/4 v0, 0x2

    .line 123
    iput v0, p0, Lkbe;->r:I

    .line 124
    .line 125
    invoke-virtual {p0}, Lkbe;->A()V

    .line 126
    .line 127
    .line 128
    :cond_4
    iput-boolean v4, p0, Lkbe;->o:Z

    .line 129
    .line 130
    iget-object v0, p0, Lkbe;->u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 131
    .line 132
    if-eqz v0, :cond_5

    .line 133
    .line 134
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->f()V

    .line 135
    .line 136
    .line 137
    :cond_5
    sget-object v0, Lrjw;->b:Lqpc;

    .line 138
    .line 139
    invoke-static {v0}, Lqpg;->h(Lqpc;)Z

    .line 140
    .line 141
    .line 142
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 143
    .line 144
    .line 145
    move-result-wide v0

    .line 146
    iput-wide v0, p0, Lkbe;->D:J

    .line 147
    .line 148
    :cond_6
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onDestroyExtension()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lkbe;->u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 9
    .line 10
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lkbe;->z:Lqpd;

    .line 14
    .line 15
    invoke-virtual {v0}, Lqpd;->g()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lkbe;->e:Lkao;

    .line 19
    .line 20
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lkbe;->A:Lphe;

    .line 24
    .line 25
    invoke-virtual {v0}, Lphe;->h()V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lkbe;->B:Lpmi;

    .line 29
    .line 30
    invoke-virtual {v0}, Lpmi;->g()V

    .line 31
    .line 32
    .line 33
    invoke-static {}, Lmtq;->i()V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Lkbe;->l:Lrjs;

    .line 37
    .line 38
    if-eqz v0, :cond_0

    .line 39
    .line 40
    invoke-interface {v0}, Lrjs;->y()V

    .line 41
    .line 42
    .line 43
    const/4 v0, 0x0

    .line 44
    iput-object v0, p0, Lkbe;->l:Lrjs;

    .line 45
    .line 46
    :cond_0
    return-void
.end method

.method public final d(Landroid/view/MotionEvent;)V
    .locals 4

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    new-instance v2, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v3, "onStylusHandwritingEvent("

    .line 10
    .line 11
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const/16 v1, 0x29

    .line 18
    .line 19
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-virtual {v0, v1}, Locc;->e(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-nez v0, :cond_0

    .line 34
    .line 35
    iget-boolean v0, p0, Lkbe;->x:Z

    .line 36
    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lkbe;->D(Landroid/view/MotionEvent;)Z

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public final e(Landroid/view/View;Lpfg;Lqxf;)V
    .locals 2

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onEnteringInternalEditor()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    iput-object p1, p0, Lkbe;->w:Landroid/view/View;

    .line 15
    .line 16
    iget-object v0, p0, Lkbe;->n:Lkar;

    .line 17
    .line 18
    invoke-virtual {v0, p1, p3}, Lkar;->c(Landroid/view/View;Lqxf;)V

    .line 19
    .line 20
    .line 21
    iput-object p2, p0, Lkbe;->g:Lpfg;

    .line 22
    .line 23
    const/4 p1, 0x1

    .line 24
    iput-boolean p1, p0, Lkbe;->f:Z

    .line 25
    .line 26
    iget-object p0, p0, Lkbe;->m:Lqhw;

    .line 27
    .line 28
    sget-object p1, Lrlj;->e:Lrlj;

    .line 29
    .line 30
    const/4 p2, 0x0

    .line 31
    new-array p2, p2, [Ljava/lang/Object;

    .line 32
    .line 33
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method public final if()V
    .locals 3

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onCreateExtension()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    const-class v2, Lrli;

    .line 17
    .line 18
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lrli;

    .line 23
    .line 24
    iput-object v1, p0, Lkbe;->i:Lrli;

    .line 25
    .line 26
    new-instance v1, Lkbd;

    .line 27
    .line 28
    invoke-direct {v1, p0, v0}, Lkbd;-><init>(Lkbe;Landroid/content/Context;)V

    .line 29
    .line 30
    .line 31
    iput-object v1, p0, Lkbe;->d:Lkbd;

    .line 32
    .line 33
    new-instance v1, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 34
    .line 35
    iget-object v2, p0, Lkbe;->d:Lkbd;

    .line 36
    .line 37
    invoke-direct {v1, v0, v2}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Lkbe;->u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 41
    .line 42
    const v0, 0x7f140a5f

    .line 43
    .line 44
    .line 45
    iput v0, v1, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->m:I

    .line 46
    .line 47
    const/4 v0, 0x1

    .line 48
    iput-boolean v0, v1, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->k:Z

    .line 49
    .line 50
    iput-boolean v0, v1, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->j:Z

    .line 51
    .line 52
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->y()V

    .line 53
    .line 54
    .line 55
    iget-object v0, p0, Lkbe;->z:Lqpd;

    .line 56
    .line 57
    sget-object v1, Lnqi;->a:Lnqi;

    .line 58
    .line 59
    invoke-virtual {v0, v1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0}, Lkbe;->C()V

    .line 63
    .line 64
    .line 65
    iget-object v0, p0, Lkbe;->A:Lphe;

    .line 66
    .line 67
    invoke-virtual {v0, v1}, Lphe;->f(Ljava/util/concurrent/Executor;)V

    .line 68
    .line 69
    .line 70
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    iget-object p0, p0, Lkbe;->B:Lpmi;

    .line 75
    .line 76
    const-class v2, Lpmj;

    .line 77
    .line 78
    invoke-virtual {v0, p0, v2, v1}, Lqpm;->f(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 79
    .line 80
    .line 81
    return-void
.end method

.method public final t()V
    .locals 4

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onExitingInternalEditor()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lkbe;->m:Lqhw;

    .line 15
    .line 16
    sget-object v1, Lrlj;->f:Lrlj;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    new-array v3, v2, [Ljava/lang/Object;

    .line 20
    .line 21
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iput-boolean v2, p0, Lkbe;->f:Z

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Lkbe;->w:Landroid/view/View;

    .line 28
    .line 29
    iget-object v1, p0, Lkbe;->n:Lkar;

    .line 30
    .line 31
    invoke-virtual {v1, v0, v0}, Lkar;->c(Landroid/view/View;Lqxf;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lkbe;->g:Lpfg;

    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method public final u()V
    .locals 5

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onPrepareStylusHandwriting()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    sget-object v0, Lkbe;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lxhd;

    .line 21
    .line 22
    const/16 v1, 0x1d7

    .line 23
    .line 24
    const-string v2, "StylusModule.java"

    .line 25
    .line 26
    const-string v3, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 27
    .line 28
    const-string v4, "onPrepareStylusHandwriting"

    .line 29
    .line 30
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lxhd;

    .line 35
    .line 36
    invoke-interface {v0}, Lxhd;->r()V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {v0}, Lkbe;->G(Landroid/content/Context;)Lbmt;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    iget-object v1, p0, Lkbe;->e:Lkao;

    .line 52
    .line 53
    iget-object v2, v0, Lbmt;->a:Ljava/lang/Object;

    .line 54
    .line 55
    new-instance v3, Landroid/graphics/RectF;

    .line 56
    .line 57
    check-cast v2, Ljava/lang/Integer;

    .line 58
    .line 59
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    int-to-float v2, v2

    .line 64
    iget-object v0, v0, Lbmt;->b:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v0, Ljava/lang/Integer;

    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    int-to-float v0, v0

    .line 73
    const/4 v4, 0x0

    .line 74
    invoke-direct {v3, v4, v4, v2, v0}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v1, v3}, Lkao;->i(Landroid/graphics/RectF;)V

    .line 78
    .line 79
    .line 80
    sget-object v0, Lxed;->a:Lwyx;

    .line 81
    .line 82
    invoke-virtual {v1, v0}, Lkao;->j(Ljava/util/List;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    invoke-virtual {v0, p0}, Loki;->b(Lnzf;)V

    .line 90
    .line 91
    .line 92
    :cond_0
    return-void
.end method

.method public final v(Landroid/view/inputmethod/EditorInfo;Lpfg;Z)V
    .locals 5

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    new-instance v1, Lkba;

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    invoke-direct {v1, p1, v2}, Lkba;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    invoke-static {p3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    const-string v4, "onStartInputView(EditorInfo{%s}, %b)"

    .line 14
    .line 15
    invoke-virtual {v0, v4, v1, v3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_5

    .line 23
    .line 24
    iget-boolean v0, p0, Lkbe;->x:Z

    .line 25
    .line 26
    if-eqz v0, :cond_5

    .line 27
    .line 28
    invoke-static {p1}, Lkbe;->H(Landroid/view/inputmethod/EditorInfo;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    iget-boolean v1, p0, Lkbe;->y:Z

    .line 33
    .line 34
    iget-object v3, p0, Lkbe;->e:Lkao;

    .line 35
    .line 36
    invoke-virtual {v3, p1}, Lkao;->k(Landroid/view/inputmethod/EditorInfo;)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    iput-boolean v4, p0, Lkbe;->y:Z

    .line 41
    .line 42
    if-eqz v0, :cond_0

    .line 43
    .line 44
    sget-object p2, Lkbe;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p2

    .line 50
    check-cast p2, Lxhd;

    .line 51
    .line 52
    const/16 p3, 0x2f3

    .line 53
    .line 54
    const-string v0, "StylusModule.java"

    .line 55
    .line 56
    const-string v1, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 57
    .line 58
    const-string v2, "onStartInputView"

    .line 59
    .line 60
    invoke-interface {p2, v1, v2, p3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    check-cast p2, Lxhd;

    .line 65
    .line 66
    const-string p3, "Editor info enforces \'STYLUS\' input mode"

    .line 67
    .line 68
    invoke-interface {p2, p3}, Lxhd;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-static {}, Lmtq;->o()V

    .line 72
    .line 73
    .line 74
    const/4 p2, 0x1

    .line 75
    iput-boolean p2, p0, Lkbe;->q:Z

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_0
    iget-boolean v0, p0, Lkbe;->q:Z

    .line 79
    .line 80
    if-nez v0, :cond_1

    .line 81
    .line 82
    if-eqz p3, :cond_1

    .line 83
    .line 84
    if-eq v1, v4, :cond_3

    .line 85
    .line 86
    :cond_1
    const/4 p3, 0x0

    .line 87
    iput-boolean p3, p0, Lkbe;->q:Z

    .line 88
    .line 89
    iget p3, p0, Lkbe;->r:I

    .line 90
    .line 91
    if-ne p3, v2, :cond_2

    .line 92
    .line 93
    invoke-virtual {v3, p1}, Lkao;->n(Landroid/view/inputmethod/EditorInfo;)Z

    .line 94
    .line 95
    .line 96
    move-result p3

    .line 97
    if-eqz p3, :cond_4

    .line 98
    .line 99
    iput-object p2, v3, Lkao;->i:Lpfg;

    .line 100
    .line 101
    invoke-virtual {p0}, Lkbe;->A()V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_2
    if-nez p3, :cond_4

    .line 106
    .line 107
    invoke-virtual {v3, p1}, Lkao;->k(Landroid/view/inputmethod/EditorInfo;)Z

    .line 108
    .line 109
    .line 110
    move-result p2

    .line 111
    if-eqz p2, :cond_4

    .line 112
    .line 113
    :cond_3
    :goto_0
    iget-object p0, p0, Lkbe;->i:Lrli;

    .line 114
    .line 115
    if-eqz p0, :cond_5

    .line 116
    .line 117
    invoke-interface {p0, p1}, Lrli;->t(Landroid/view/inputmethod/EditorInfo;)V

    .line 118
    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_4
    invoke-static {}, Lmtq;->i()V

    .line 122
    .line 123
    .line 124
    invoke-static {}, Lmtq;->j()V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v3}, Lkao;->g()V

    .line 128
    .line 129
    .line 130
    :cond_5
    :goto_1
    return-void
.end method

.method public final w(I)V
    .locals 10

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onUpdateToolType(%d)"

    .line 4
    .line 5
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v0, v1, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_3

    .line 17
    .line 18
    invoke-static {}, Lmtq;->A()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_3

    .line 23
    .line 24
    sget-object v0, Lkbe;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Lxhd;

    .line 31
    .line 32
    const/16 v2, 0x321

    .line 33
    .line 34
    const-string v3, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 35
    .line 36
    const-string v4, "onUpdateToolType"

    .line 37
    .line 38
    const-string v5, "StylusModule.java"

    .line 39
    .line 40
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Lxhd;

    .line 45
    .line 46
    const-string v2, "Update tool type = %d"

    .line 47
    .line 48
    invoke-interface {v1, v2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 49
    .line 50
    .line 51
    iput p1, p0, Lkbe;->r:I

    .line 52
    .line 53
    iget-boolean v1, p0, Lkbe;->x:Z

    .line 54
    .line 55
    if-eqz v1, :cond_3

    .line 56
    .line 57
    iget-object v1, p0, Lkbe;->v:Landroid/view/View;

    .line 58
    .line 59
    if-eqz v1, :cond_0

    .line 60
    .line 61
    invoke-virtual {v1}, Landroid/view/View;->isShown()Z

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-nez v1, :cond_3

    .line 66
    .line 67
    :cond_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 68
    .line 69
    .line 70
    move-result-wide v1

    .line 71
    iget-wide v6, p0, Lkbe;->D:J

    .line 72
    .line 73
    sget-object v8, Lkbe;->s:Lomh;

    .line 74
    .line 75
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    check-cast v8, Ljava/lang/Long;

    .line 80
    .line 81
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 82
    .line 83
    .line 84
    move-result-wide v8

    .line 85
    add-long/2addr v6, v8

    .line 86
    cmp-long v1, v1, v6

    .line 87
    .line 88
    if-ltz v1, :cond_3

    .line 89
    .line 90
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    if-eqz v1, :cond_3

    .line 95
    .line 96
    invoke-static {v1}, Lkbe;->H(Landroid/view/inputmethod/EditorInfo;)Z

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    if-eqz v2, :cond_1

    .line 101
    .line 102
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    check-cast p0, Lxhd;

    .line 107
    .line 108
    const/16 p1, 0x333

    .line 109
    .line 110
    invoke-interface {p0, v3, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, Lxhd;

    .line 115
    .line 116
    const-string p1, "Editor info enforces \'STYLUS\' input mode"

    .line 117
    .line 118
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    invoke-static {}, Lmtq;->o()V

    .line 122
    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_1
    const/4 v0, 0x1

    .line 126
    if-eq p1, v0, :cond_2

    .line 127
    .line 128
    iget-object v0, p0, Lkbe;->e:Lkao;

    .line 129
    .line 130
    invoke-virtual {v0, v1}, Lkao;->k(Landroid/view/inputmethod/EditorInfo;)Z

    .line 131
    .line 132
    .line 133
    move-result v2

    .line 134
    if-eqz v2, :cond_2

    .line 135
    .line 136
    const/4 v2, 0x2

    .line 137
    if-ne p1, v2, :cond_3

    .line 138
    .line 139
    invoke-virtual {v0, v1}, Lkao;->n(Landroid/view/inputmethod/EditorInfo;)Z

    .line 140
    .line 141
    .line 142
    move-result p1

    .line 143
    if-eqz p1, :cond_3

    .line 144
    .line 145
    invoke-static {}, Lmtq;->A()Z

    .line 146
    .line 147
    .line 148
    move-result p1

    .line 149
    if-nez p1, :cond_3

    .line 150
    .line 151
    invoke-virtual {p0}, Lkbe;->A()V

    .line 152
    .line 153
    .line 154
    iget-object p1, p0, Lkbe;->i:Lrli;

    .line 155
    .line 156
    if-eqz p1, :cond_3

    .line 157
    .line 158
    iget-boolean p0, p0, Lkbe;->f:Z

    .line 159
    .line 160
    if-nez p0, :cond_3

    .line 161
    .line 162
    invoke-interface {p1, v1}, Lrli;->t(Landroid/view/inputmethod/EditorInfo;)V

    .line 163
    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_2
    invoke-static {}, Lmtq;->i()V

    .line 167
    .line 168
    .line 169
    iget-object p0, p0, Lkbe;->e:Lkao;

    .line 170
    .line 171
    invoke-virtual {p0}, Lkao;->g()V

    .line 172
    .line 173
    .line 174
    :cond_3
    :goto_0
    return-void
.end method

.method public final x(Lrjs;)V
    .locals 2

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "setDelegate()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lkbe;->l:Lrjs;

    .line 9
    .line 10
    return-void
.end method

.method public final y(J)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkbe;->C:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-static {p0, p1, p2}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 6

    .line 1
    sget-object v0, Lkbe;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onUpdateCursorAnchorInfo()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_5

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lkbe;->p:Ljava/lang/Integer;

    .line 16
    .line 17
    const/4 v0, 0x3

    .line 18
    :try_start_0
    invoke-static {p1, v0}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-gtz v1, :cond_0

    .line 27
    .line 28
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerY()I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-lez v1, :cond_1

    .line 33
    .line 34
    :cond_0
    iget-object v1, p0, Lkbe;->u:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;

    .line 35
    .line 36
    if-eqz v1, :cond_1

    .line 37
    .line 38
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerY()I

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingMotionEventHandler;->i:Lhhu;

    .line 47
    .line 48
    iput v2, v1, Lhhu;->e:I

    .line 49
    .line 50
    iput v0, v1, Lhhu;->f:I

    .line 51
    .line 52
    iget-object v1, v1, Lhhu;->g:Lhhs;

    .line 53
    .line 54
    new-instance v3, Landroid/graphics/Point;

    .line 55
    .line 56
    invoke-direct {v3, v2, v0}, Landroid/graphics/Point;-><init>(II)V

    .line 57
    .line 58
    .line 59
    invoke-interface {v1, v3}, Lhhs;->g(Landroid/graphics/Point;)V

    .line 60
    .line 61
    .line 62
    :cond_1
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    invoke-static {p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Landroid/view/inputmethod/EditorBoundsInfo;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    if-eqz v1, :cond_2

    .line 71
    .line 72
    new-instance v2, Landroid/graphics/RectF;

    .line 73
    .line 74
    invoke-static {v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorBoundsInfo;)Landroid/graphics/RectF;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    invoke-direct {v2, v1}, Landroid/graphics/RectF;-><init>(Landroid/graphics/RectF;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v2}, Landroid/graphics/RectF;->isEmpty()Z

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    if-nez v1, :cond_2

    .line 86
    .line 87
    invoke-virtual {v0, v2}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 88
    .line 89
    .line 90
    iget-object v1, p0, Lkbe;->e:Lkao;

    .line 91
    .line 92
    invoke-virtual {v1, v2}, Lkao;->i(Landroid/graphics/RectF;)V

    .line 93
    .line 94
    .line 95
    :cond_2
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 96
    .line 97
    const/16 v2, 0x22

    .line 98
    .line 99
    if-lt v1, v2, :cond_5

    .line 100
    .line 101
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Ljava/util/List;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    if-eqz v1, :cond_4

    .line 106
    .line 107
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    if-nez v2, :cond_4

    .line 112
    .line 113
    new-instance v2, Ljava/util/ArrayList;

    .line 114
    .line 115
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 116
    .line 117
    .line 118
    move-result v3

    .line 119
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 120
    .line 121
    .line 122
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 127
    .line 128
    .line 129
    move-result v3

    .line 130
    if-eqz v3, :cond_3

    .line 131
    .line 132
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    check-cast v3, Landroid/graphics/RectF;

    .line 137
    .line 138
    new-instance v4, Landroid/graphics/RectF;

    .line 139
    .line 140
    invoke-direct {v4, v3}, Landroid/graphics/RectF;-><init>(Landroid/graphics/RectF;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v0, v4}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 144
    .line 145
    .line 146
    invoke-virtual {v2, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    goto :goto_0

    .line 150
    :cond_3
    iget-object v0, p0, Lkbe;->e:Lkao;

    .line 151
    .line 152
    invoke-virtual {v0, v2}, Lkao;->j(Ljava/util/List;)V

    .line 153
    .line 154
    .line 155
    :cond_4
    sget-object v0, Lrjt;->b:Lomh;

    .line 156
    .line 157
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    check-cast v0, Ljava/lang/Boolean;

    .line 162
    .line 163
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 164
    .line 165
    .line 166
    move-result v0

    .line 167
    if-eqz v0, :cond_5

    .line 168
    .line 169
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/CursorAnchorInfo;)Landroid/view/inputmethod/TextAppearanceInfo;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    if-eqz p1, :cond_5

    .line 174
    .line 175
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 176
    .line 177
    .line 178
    move-result p1

    .line 179
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    iput-object p1, p0, Lkbe;->p:Ljava/lang/Integer;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 184
    .line 185
    goto :goto_1

    .line 186
    :catch_0
    move-exception v0

    .line 187
    move-object p0, v0

    .line 188
    move-object v5, p0

    .line 189
    sget-object p0, Lkbe;->a:Lxhg;

    .line 190
    .line 191
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    const/16 v3, 0x2b8

    .line 196
    .line 197
    const-string v4, "StylusModule.java"

    .line 198
    .line 199
    const-string v1, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 200
    .line 201
    const-string v2, "onUpdateCursorAnchorInfo"

    .line 202
    .line 203
    invoke-static/range {v0 .. v5}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 204
    .line 205
    .line 206
    :cond_5
    :goto_1
    return-void
.end method
