.class public final Lfgp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final Z:Lomh;

.field public static final a:Lxhg;

.field private static final aa:Lomh;

.field private static final ab:Lomh;

.field private static final ac:Lomh;

.field private static final ad:Lomh;

.field private static final ae:Lomh;

.field private static final af:Lomh;

.field private static final ag:Lomh;

.field private static final ah:Lomh;

.field private static final ai:Lrfe;

.field public static final b:Lomh;

.field static final c:Lomh;

.field public static final d:Lomh;


# instance fields
.field public A:Lcom/google/android/libraries/signlanguage/LandmarksRenderer;

.field public final B:Lfed;

.field public C:I

.field public final D:Lfeg;

.field public final E:Ljava/lang/Runnable;

.field public F:Landroid/animation/ValueAnimator;

.field public G:Lfgn;

.field public H:Z

.field public I:Z

.field public J:Z

.field public final K:Lfhg;

.field final L:I

.field public final M:Ljava/util/concurrent/atomic/AtomicLong;

.field final N:Ljava/lang/Runnable;

.field public final O:Ljava/lang/Runnable;

.field final P:Landroid/view/accessibility/AccessibilityManager$AccessibilityStateChangeListener;

.field final Q:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

.field public final R:Lfhb;

.field public S:Landroid/view/inputmethod/CursorAnchorInfo;

.field public T:Z

.field final U:Z

.field public V:Ljava/lang/String;

.field public W:I

.field public final X:Loki;

.field public final Y:Ldir;

.field private aj:I

.field private ak:F

.field private al:F

.field private am:F

.field private final an:Landroid/view/OrientationEventListener;

.field private ao:Ljava/lang/Runnable;

.field private final ap:Lpgl;

.field private aq:Landroid/view/View;

.field private final ar:Lsgf;

.field private as:Lgvf;

.field public e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

.field public f:Landroid/view/View;

.field public g:Landroid/view/View;

.field public h:Landroid/view/View;

.field public i:Landroid/view/inputmethod/EditorInfo;

.field public j:Z

.field public final k:Lqhw;

.field public final l:Lvjf;

.field public final m:Lffr;

.field final n:Landroid/content/Context;

.field public final o:Lfgo;

.field public p:Z

.field public q:Lj$/time/Instant;

.field public r:I

.field public s:I

.field t:I

.field public u:I

.field public v:I

.field public w:I

.field final x:Z

.field public y:I

.field public final z:Lfhc;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfgp;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "signboard_auth_key"

    .line 10
    .line 11
    const-string v1, ""

    .line 12
    .line 13
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lfgp;->Z:Lomh;

    .line 18
    .line 19
    const-string v0, "not_use_hands_in_signing_space_endpointing"

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lfgp;->aa:Lomh;

    .line 27
    .line 28
    const-string v0, "signboard_max_frame_per_session"

    .line 29
    .line 30
    const-wide/16 v3, 0x1e0

    .line 31
    .line 32
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Lfgp;->ab:Lomh;

    .line 37
    .line 38
    const-string v0, "signboard_min_detections_per_request"

    .line 39
    .line 40
    const-wide/16 v3, 0xf

    .line 41
    .line 42
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    sput-object v0, Lfgp;->ac:Lomh;

    .line 47
    .line 48
    const-string v0, "use_track_lost_end_pointing"

    .line 49
    .line 50
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    sput-object v0, Lfgp;->ad:Lomh;

    .line 55
    .line 56
    const-string v0, "hand_in_space_draw_border_timeout_ms"

    .line 57
    .line 58
    const-wide/32 v3, 0xc350

    .line 59
    .line 60
    .line 61
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    sput-object v0, Lfgp;->b:Lomh;

    .line 66
    .line 67
    const-string v0, "signboard_source_language"

    .line 68
    .line 69
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    sput-object v0, Lfgp;->ae:Lomh;

    .line 74
    .line 75
    const-string v0, "signboard_target_language"

    .line 76
    .line 77
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    sput-object v0, Lfgp;->af:Lomh;

    .line 82
    .line 83
    const-string v0, "signboard_appid_suffix"

    .line 84
    .line 85
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    sput-object v0, Lfgp;->ag:Lomh;

    .line 90
    .line 91
    const-string v0, "signboard_use_tpu"

    .line 92
    .line 93
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    sput-object v0, Lfgp;->c:Lomh;

    .line 98
    .line 99
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->a:Lomh;

    .line 100
    .line 101
    sput-object v0, Lfgp;->d:Lomh;

    .line 102
    .line 103
    const-string v0, "signboard_autoclose_deny_list"

    .line 104
    .line 105
    const-string v1, "com.google.audio.hearing.visualization.accessibility.scribe,com.google.android.apps.dynamite,com.google.android.apps.tachyon"

    .line 106
    .line 107
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    sput-object v0, Lfgp;->ah:Lomh;

    .line 112
    .line 113
    invoke-static {v0}, Lrfe;->a(Lomh;)Lrfe;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    sput-object v0, Lfgp;->ai:Lrfe;

    .line 118
    .line 119
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Loki;Lffr;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v1, p2

    .line 6
    .line 7
    move-object/from16 v10, p3

    .line 8
    .line 9
    move-object/from16 v3, p4

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    new-instance v4, Ldir;

    .line 15
    .line 16
    const/4 v5, 0x0

    .line 17
    invoke-direct {v4, v5}, Ldir;-><init>([B)V

    .line 18
    .line 19
    .line 20
    iput-object v4, v0, Lfgp;->Y:Ldir;

    .line 21
    .line 22
    const/4 v4, -0x1

    .line 23
    iput v4, v0, Lfgp;->aj:I

    .line 24
    .line 25
    iput v4, v0, Lfgp;->C:I

    .line 26
    .line 27
    new-instance v5, Lfeg;

    .line 28
    .line 29
    invoke-direct {v5}, Lfeg;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object v5, v0, Lfgp;->D:Lfeg;

    .line 33
    .line 34
    new-instance v5, Lffl;

    .line 35
    .line 36
    const/16 v6, 0x8

    .line 37
    .line 38
    invoke-direct {v5, v0, v6}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    iput-object v5, v0, Lfgp;->E:Ljava/lang/Runnable;

    .line 42
    .line 43
    new-instance v5, Ljava/util/concurrent/atomic/AtomicLong;

    .line 44
    .line 45
    invoke-direct {v5}, Ljava/util/concurrent/atomic/AtomicLong;-><init>()V

    .line 46
    .line 47
    .line 48
    iput-object v5, v0, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 49
    .line 50
    new-instance v5, Lffl;

    .line 51
    .line 52
    const/16 v6, 0x9

    .line 53
    .line 54
    invoke-direct {v5, v0, v6}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    iput-object v5, v0, Lfgp;->N:Ljava/lang/Runnable;

    .line 58
    .line 59
    new-instance v5, Lffl;

    .line 60
    .line 61
    const/16 v6, 0xa

    .line 62
    .line 63
    invoke-direct {v5, v0, v6}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    iput-object v5, v0, Lfgp;->O:Ljava/lang/Runnable;

    .line 67
    .line 68
    new-instance v5, Lfqc;

    .line 69
    .line 70
    const/4 v6, 0x1

    .line 71
    invoke-direct {v5, v0, v6}, Lfqc;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    iput-object v5, v0, Lfgp;->P:Landroid/view/accessibility/AccessibilityManager$AccessibilityStateChangeListener;

    .line 75
    .line 76
    new-instance v5, Lmqz;

    .line 77
    .line 78
    invoke-direct {v5, v0, v6}, Lmqz;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    iput-object v5, v0, Lfgp;->Q:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 82
    .line 83
    new-instance v5, Lfgh;

    .line 84
    .line 85
    invoke-direct {v5, v0}, Lfgh;-><init>(Lfgp;)V

    .line 86
    .line 87
    .line 88
    iput-object v5, v0, Lfgp;->ap:Lpgl;

    .line 89
    .line 90
    const-string v5, ""

    .line 91
    .line 92
    iput-object v5, v0, Lfgp;->V:Ljava/lang/String;

    .line 93
    .line 94
    iput v4, v0, Lfgp;->W:I

    .line 95
    .line 96
    sget-object v4, Lfgp;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v5

    .line 102
    check-cast v5, Lxhd;

    .line 103
    .line 104
    const/16 v7, 0x1b9

    .line 105
    .line 106
    const-string v8, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup"

    .line 107
    .line 108
    const-string v9, "<init>"

    .line 109
    .line 110
    const-string v11, "SignboardPopup.java"

    .line 111
    .line 112
    invoke-interface {v5, v8, v9, v7, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v5

    .line 116
    check-cast v5, Lxhd;

    .line 117
    .line 118
    const-string v7, "SignboardPopup created"

    .line 119
    .line 120
    invoke-interface {v5, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    iput-object v10, v0, Lfgp;->X:Loki;

    .line 124
    .line 125
    iput-object v1, v0, Lfgp;->k:Lqhw;

    .line 126
    .line 127
    iput-object v3, v0, Lfgp;->m:Lffr;

    .line 128
    .line 129
    new-instance v5, Lfed;

    .line 130
    .line 131
    invoke-direct {v5, v2}, Lfed;-><init>(Landroid/content/Context;)V

    .line 132
    .line 133
    .line 134
    iput-object v5, v0, Lfgp;->B:Lfed;

    .line 135
    .line 136
    iput-object v2, v0, Lfgp;->n:Landroid/content/Context;

    .line 137
    .line 138
    new-instance v5, Lfgi;

    .line 139
    .line 140
    invoke-direct {v5, v0, v2}, Lfgi;-><init>(Lfgp;Landroid/content/Context;)V

    .line 141
    .line 142
    .line 143
    iput-object v5, v0, Lfgp;->an:Landroid/view/OrientationEventListener;

    .line 144
    .line 145
    new-instance v5, Lfhc;

    .line 146
    .line 147
    invoke-direct {v5}, Lfhc;-><init>()V

    .line 148
    .line 149
    .line 150
    iput-object v5, v0, Lfgp;->z:Lfhc;

    .line 151
    .line 152
    const-class v5, Lsgi;

    .line 153
    .line 154
    invoke-static {v2, v5}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v5

    .line 158
    check-cast v5, Lsgi;

    .line 159
    .line 160
    invoke-interface {v5}, Lsgi;->bh()Lsgf;

    .line 161
    .line 162
    .line 163
    move-result-object v5

    .line 164
    iput-object v5, v0, Lfgp;->ar:Lsgf;

    .line 165
    .line 166
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 167
    .line 168
    .line 169
    move-result-object v5

    .line 170
    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 171
    .line 172
    .line 173
    move-result-object v5

    .line 174
    iget v5, v5, Landroid/util/DisplayMetrics;->density:F

    .line 175
    .line 176
    const/high16 v7, 0x41f00000    # 30.0f

    .line 177
    .line 178
    mul-float/2addr v5, v7

    .line 179
    float-to-int v5, v5

    .line 180
    iput v5, v0, Lfgp;->L:I

    .line 181
    .line 182
    new-instance v5, Lfhg;

    .line 183
    .line 184
    new-instance v7, Lgoq;

    .line 185
    .line 186
    invoke-direct {v7, v1, v6}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 187
    .line 188
    .line 189
    new-instance v12, Lffl;

    .line 190
    .line 191
    const/4 v13, 0x2

    .line 192
    invoke-direct {v12, v1, v13}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 193
    .line 194
    .line 195
    invoke-direct {v5, v7, v12}, Lfhg;-><init>(Ljava/util/function/BiConsumer;Ljava/lang/Runnable;)V

    .line 196
    .line 197
    .line 198
    iput-object v5, v0, Lfgp;->K:Lfhg;

    .line 199
    .line 200
    invoke-virtual {v2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 201
    .line 202
    .line 203
    move-result-object v1

    .line 204
    const-class v5, Lfha;

    .line 205
    .line 206
    invoke-static {v1, v5}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v1

    .line 210
    check-cast v1, Lfha;

    .line 211
    .line 212
    invoke-interface {v1}, Lfha;->d()Lfhb;

    .line 213
    .line 214
    .line 215
    move-result-object v1

    .line 216
    iput-object v1, v0, Lfgp;->R:Lfhb;

    .line 217
    .line 218
    new-instance v5, Lffl;

    .line 219
    .line 220
    const/4 v7, 0x3

    .line 221
    invoke-direct {v5, v0, v7}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 222
    .line 223
    .line 224
    iput-object v5, v1, Lfhb;->c:Ljava/lang/Runnable;

    .line 225
    .line 226
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 231
    .line 232
    .line 233
    move-result-object v1

    .line 234
    iget v1, v1, Landroid/content/res/Configuration;->orientation:I

    .line 235
    .line 236
    const/4 v5, 0x0

    .line 237
    if-ne v1, v13, :cond_0

    .line 238
    .line 239
    move v1, v6

    .line 240
    goto :goto_0

    .line 241
    :cond_0
    move v1, v5

    .line 242
    :goto_0
    iput-boolean v1, v0, Lfgp;->x:Z

    .line 243
    .line 244
    new-instance v7, Lfgo;

    .line 245
    .line 246
    invoke-direct {v7, v0}, Lfgo;-><init>(Lfgp;)V

    .line 247
    .line 248
    .line 249
    iput-object v7, v0, Lfgp;->o:Lfgo;

    .line 250
    .line 251
    new-instance v7, Lffk;

    .line 252
    .line 253
    invoke-direct {v7, v13}, Lffk;-><init>(I)V

    .line 254
    .line 255
    .line 256
    sget-object v12, Lfgp;->c:Lomh;

    .line 257
    .line 258
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v13

    .line 262
    check-cast v13, Ljava/lang/Boolean;

    .line 263
    .line 264
    invoke-virtual {v13}, Ljava/lang/Boolean;->booleanValue()Z

    .line 265
    .line 266
    .line 267
    move-result v13

    .line 268
    if-eqz v13, :cond_1

    .line 269
    .line 270
    iget-boolean v13, v3, Lffr;->E:Z

    .line 271
    .line 272
    if-eqz v13, :cond_1

    .line 273
    .line 274
    move v5, v6

    .line 275
    :cond_1
    iput-boolean v5, v0, Lfgp;->U:Z

    .line 276
    .line 277
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 278
    .line 279
    .line 280
    move-result-object v4

    .line 281
    check-cast v4, Lxhd;

    .line 282
    .line 283
    const/16 v13, 0x1fb

    .line 284
    .line 285
    invoke-interface {v4, v8, v9, v13, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 286
    .line 287
    .line 288
    move-result-object v4

    .line 289
    check-cast v4, Lxhd;

    .line 290
    .line 291
    if-eq v6, v5, :cond_2

    .line 292
    .line 293
    const-string v8, "GPU"

    .line 294
    .line 295
    goto :goto_1

    .line 296
    :cond_2
    const-string v8, "TPU"

    .line 297
    .line 298
    :goto_1
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move-result-object v9

    .line 302
    iget-boolean v11, v3, Lffr;->E:Z

    .line 303
    .line 304
    invoke-static {v11}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 305
    .line 306
    .line 307
    move-result-object v11

    .line 308
    const-string v12, "SignboardPopup using %s model (signboardUseTpu=%b, tpuFeatureInstalled=%b)"

    .line 309
    .line 310
    invoke-interface {v4, v12, v8, v9, v11}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 311
    .line 312
    .line 313
    new-instance v4, Lvjf;

    .line 314
    .line 315
    move-object v8, v4

    .line 316
    new-instance v4, Lvqp;

    .line 317
    .line 318
    invoke-direct {v4, v0, v3, v2}, Lvqp;-><init>(Lfgp;Lffr;Landroid/content/Context;)V

    .line 319
    .line 320
    .line 321
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    invoke-virtual {v3}, Lnqa;->f()Lycf;

    .line 326
    .line 327
    .line 328
    move-result-object v3

    .line 329
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 330
    .line 331
    .line 332
    move-result-object v9

    .line 333
    iget-object v9, v9, Lnqa;->d:Lycf;

    .line 334
    .line 335
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 336
    .line 337
    .line 338
    move-result-object v11

    .line 339
    invoke-virtual {v11}, Lnqa;->d()Lycf;

    .line 340
    .line 341
    .line 342
    move-result-object v11

    .line 343
    move-object v12, v8

    .line 344
    sget-object v8, Lnqi;->a:Lnqi;

    .line 345
    .line 346
    new-instance v13, Landroid/util/Size;

    .line 347
    .line 348
    const/16 v14, 0x1e0

    .line 349
    .line 350
    const/16 v15, 0x280

    .line 351
    .line 352
    invoke-direct {v13, v14, v15}, Landroid/util/Size;-><init>(II)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {v2}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    new-instance v13, Landroid/util/Size;

    .line 359
    .line 360
    if-ne v6, v1, :cond_3

    .line 361
    .line 362
    move v14, v15

    .line 363
    :cond_3
    if-ne v6, v1, :cond_4

    .line 364
    .line 365
    const/16 v15, 0x1e0

    .line 366
    .line 367
    :cond_4
    invoke-direct {v13, v14, v15}, Landroid/util/Size;-><init>(II)V

    .line 368
    .line 369
    .line 370
    invoke-static {v2}, Lffr;->t(Landroid/content/Context;)Ljava/lang/String;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    invoke-virtual {v2}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object v6

    .line 378
    move-object v14, v9

    .line 379
    new-instance v9, Lvjg;

    .line 380
    .line 381
    invoke-direct {v9, v13, v5, v1, v6}, Lvjg;-><init>(Landroid/util/Size;ZLjava/lang/String;Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    move-object v5, v3

    .line 385
    move-object v3, v7

    .line 386
    move-object v7, v11

    .line 387
    move-object v1, v12

    .line 388
    move-object v6, v14

    .line 389
    invoke-direct/range {v1 .. v9}, Lvjf;-><init>(Landroid/content/Context;Ljava/util/function/Consumer;Lvqp;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/util/concurrent/ExecutorService;Ljava/util/concurrent/Executor;Lvjg;)V

    .line 390
    .line 391
    .line 392
    iput-object v12, v0, Lfgp;->l:Lvjf;

    .line 393
    .line 394
    new-instance v1, Lfgk;

    .line 395
    .line 396
    invoke-direct {v1, v0, v10}, Lfgk;-><init>(Lfgp;Loki;)V

    .line 397
    .line 398
    .line 399
    iget-object v0, v12, Lvjf;->g:Lvis;

    .line 400
    .line 401
    iput-object v1, v0, Lvis;->j:Ljava/util/function/Consumer;

    .line 402
    .line 403
    return-void
.end method

.method public static C(Ljava/lang/String;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-virtual {p0, v0}, Ljava/lang/String;->codePointBefore(I)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    invoke-static {p0}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-nez p0, :cond_0

    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    :cond_0
    return v1
.end method

.method private final E(Z)V
    .locals 11

    .line 1
    iget-object v0, p0, Lfgp;->X:Loki;

    .line 2
    .line 3
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lfgp;->aq:Landroid/view/View;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    const-string v3, "window"

    .line 11
    .line 12
    const-string v9, "SignboardPopup.java"

    .line 13
    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    if-nez v1, :cond_2

    .line 17
    .line 18
    iget-object p1, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 19
    .line 20
    if-eqz p1, :cond_2

    .line 21
    .line 22
    new-instance p1, Landroid/view/View;

    .line 23
    .line 24
    invoke-direct {p1, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Lfgp;->aq:Landroid/view/View;

    .line 28
    .line 29
    invoke-virtual {v0, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Landroid/view/WindowManager;

    .line 34
    .line 35
    if-eqz p1, :cond_2

    .line 36
    .line 37
    new-instance v0, Landroid/view/WindowManager$LayoutParams;

    .line 38
    .line 39
    const/16 v1, 0x3ea

    .line 40
    .line 41
    invoke-direct {v0, v1}, Landroid/view/WindowManager$LayoutParams;-><init>(I)V

    .line 42
    .line 43
    .line 44
    const/16 v1, 0x98

    .line 45
    .line 46
    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->flags:I

    .line 47
    .line 48
    iget-object v1, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 49
    .line 50
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getWindowToken()Landroid/os/IBinder;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    iput-object v1, v0, Landroid/view/WindowManager$LayoutParams;->token:Landroid/os/IBinder;

    .line 55
    .line 56
    const/4 v1, 0x1

    .line 57
    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->width:I

    .line 58
    .line 59
    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->height:I

    .line 60
    .line 61
    const/4 v1, -0x1

    .line 62
    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->x:I

    .line 63
    .line 64
    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 65
    .line 66
    :try_start_0
    iget-object v1, p0, Lfgp;->aq:Landroid/view/View;

    .line 67
    .line 68
    invoke-interface {p1, v1, v0}, Landroid/view/WindowManager;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    :try_end_0
    .catch Landroid/view/WindowManager$BadTokenException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 69
    .line 70
    .line 71
    goto :goto_3

    .line 72
    :catch_0
    move-exception v0

    .line 73
    goto :goto_0

    .line 74
    :catch_1
    move-exception v0

    .line 75
    goto :goto_0

    .line 76
    :catch_2
    move-exception v0

    .line 77
    :goto_0
    move-object p1, v0

    .line 78
    move-object v10, p1

    .line 79
    sget-object p1, Lfgp;->a:Lxhg;

    .line 80
    .line 81
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    const-string v7, "setKeepScreenOn"

    .line 86
    .line 87
    const/16 v8, 0x507

    .line 88
    .line 89
    const-string v5, "Failed to add keepScreenOnWindow"

    .line 90
    .line 91
    const-string v6, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup"

    .line 92
    .line 93
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 94
    .line 95
    .line 96
    iput-object v2, p0, Lfgp;->aq:Landroid/view/View;

    .line 97
    .line 98
    goto :goto_3

    .line 99
    :cond_0
    if-eqz v1, :cond_2

    .line 100
    .line 101
    invoke-virtual {v0, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    check-cast p1, Landroid/view/WindowManager;

    .line 106
    .line 107
    if-eqz p1, :cond_1

    .line 108
    .line 109
    :try_start_1
    iget-object v0, p0, Lfgp;->aq:Landroid/view/View;

    .line 110
    .line 111
    invoke-interface {p1, v0}, Landroid/view/WindowManager;->removeViewImmediate(Landroid/view/View;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_3

    .line 112
    .line 113
    .line 114
    goto :goto_2

    .line 115
    :catch_3
    move-exception v0

    .line 116
    goto :goto_1

    .line 117
    :catch_4
    move-exception v0

    .line 118
    :goto_1
    move-object p1, v0

    .line 119
    move-object v10, p1

    .line 120
    sget-object p1, Lfgp;->a:Lxhg;

    .line 121
    .line 122
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object v4

    .line 126
    const-string v7, "setKeepScreenOn"

    .line 127
    .line 128
    const/16 v8, 0x512

    .line 129
    .line 130
    const-string v5, "Failed to remove keepScreenOnWindow"

    .line 131
    .line 132
    const-string v6, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup"

    .line 133
    .line 134
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 135
    .line 136
    .line 137
    :cond_1
    :goto_2
    iput-object v2, p0, Lfgp;->aq:Landroid/view/View;

    .line 138
    .line 139
    :cond_2
    :goto_3
    return-void
.end method

.method private final F()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfgp;->an:Landroid/view/OrientationEventListener;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/OrientationEventListener;->disable()V

    .line 4
    .line 5
    .line 6
    const/4 v0, -0x1

    .line 7
    iput v0, p0, Lfgp;->C:I

    .line 8
    .line 9
    return-void
.end method

.method private final G()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lfgp;->p:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lfgp;->A()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    :goto_0
    return p0
.end method

.method public static d()Lpfx;
    .locals 1

    .line 1
    invoke-static {}, Lpgm;->c()Lpfx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :cond_0
    return-object v0
.end method

.method public static e()Ljava/lang/String;
    .locals 1

    .line 1
    invoke-static {}, Lfgp;->d()Lpfx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const-string v0, ""

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {v0}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    :goto_0
    return-object v0
.end method


# virtual methods
.method final A()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lfgp;->q:Lj$/time/Instant;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const-wide/16 v1, 0x1f4

    .line 10
    .line 11
    invoke-virtual {v0, v1, v2}, Lj$/time/Instant;->minusMillis(J)Lj$/time/Instant;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object p0, p0, Lfgp;->q:Lj$/time/Instant;

    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public final B()Z
    .locals 7

    .line 1
    iget-object v0, p0, Lfgp;->f:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/view/View;->isAccessibilityFocused()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_3

    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lfgp;->g:Landroid/view/View;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-virtual {v0}, Landroid/view/View;->isAccessibilityFocused()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-nez v0, :cond_3

    .line 21
    .line 22
    :cond_1
    iget-object v0, p0, Lfgp;->X:Loki;

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    invoke-virtual {v0}, Loki;->dB()Lmrd;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-interface {v0}, Lmrd;->v()Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    if-nez v3, :cond_3

    .line 36
    .line 37
    invoke-interface {v0}, Lmrd;->t()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-nez v0, :cond_3

    .line 42
    .line 43
    invoke-virtual {p0}, Lfgp;->D()J

    .line 44
    .line 45
    .line 46
    move-result-wide v3

    .line 47
    const-wide/16 v5, 0xbb8

    .line 48
    .line 49
    cmp-long p0, v3, v5

    .line 50
    .line 51
    if-gtz p0, :cond_3

    .line 52
    .line 53
    :cond_2
    move v1, v2

    .line 54
    :cond_3
    return v1
.end method

.method final D()J
    .locals 2

    .line 1
    iget-object p0, p0, Lfgp;->X:Loki;

    .line 2
    .line 3
    const-wide/16 v0, 0xbb8

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Loki;->dB()Lmrd;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-interface {p0, v0}, Lmrd;->C(Lj$/time/Duration;)Lj$/time/Duration;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 20
    .line 21
    .line 22
    move-result-wide v0

    .line 23
    :cond_0
    return-wide v0
.end method

.method public final a()I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lfgp;->x:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lfgp;->v:I

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget p0, p0, Lfgp;->w:I

    .line 9
    .line 10
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lfgp;->x:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lfgp;->w:I

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget p0, p0, Lfgp;->v:I

    .line 9
    .line 10
    :goto_0
    return p0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget-object p0, p0, Lfgp;->X:Loki;

    .line 2
    .line 3
    invoke-virtual {p0}, Loki;->j()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lnig;->e(Landroid/content/Context;)Landroid/view/Display;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0}, Landroid/view/Display;->getRotation()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final f()V
    .locals 3

    .line 1
    sget-object v0, Lnqi;->a:Lnqi;

    .line 2
    .line 3
    new-instance v1, Lffl;

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    invoke-direct {v1, p0, v2}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final g()V
    .locals 8

    .line 1
    const-string v0, "Mediapipe error: "

    .line 2
    .line 3
    const-string v1, "FrameProcessor"

    .line 4
    .line 5
    const-string v2, "SignboardPopup.destroy"

    .line 6
    .line 7
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const-string v2, "SignboardPopup.java"

    .line 11
    .line 12
    :try_start_0
    iget-boolean v3, p0, Lfgp;->T:Z

    .line 13
    .line 14
    if-nez v3, :cond_8

    .line 15
    .line 16
    const/4 v3, 0x1

    .line 17
    iput-boolean v3, p0, Lfgp;->T:Z

    .line 18
    .line 19
    sget-object v4, Lfgp;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    check-cast v4, Lxhd;

    .line 26
    .line 27
    const-string v5, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup"

    .line 28
    .line 29
    const-string v6, "destroy"

    .line 30
    .line 31
    const/16 v7, 0x2cb

    .line 32
    .line 33
    invoke-interface {v4, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Lxhd;

    .line 38
    .line 39
    const-string v4, "SignboardPopup destroyed"

    .line 40
    .line 41
    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iget-object v2, p0, Lfgp;->as:Lgvf;

    .line 45
    .line 46
    const/4 v4, 0x0

    .line 47
    const/4 v5, 0x0

    .line 48
    if-eqz v2, :cond_0

    .line 49
    .line 50
    invoke-virtual {v2, v4}, Lgvf;->e(Z)V

    .line 51
    .line 52
    .line 53
    iput-object v5, p0, Lfgp;->as:Lgvf;

    .line 54
    .line 55
    :cond_0
    invoke-direct {p0}, Lfgp;->F()V

    .line 56
    .line 57
    .line 58
    iget-object v2, p0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 59
    .line 60
    if-eqz v2, :cond_1

    .line 61
    .line 62
    invoke-static {v2}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 63
    .line 64
    .line 65
    iput-object v5, p0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 66
    .line 67
    :cond_1
    invoke-virtual {p0}, Lfgp;->v()V

    .line 68
    .line 69
    .line 70
    iget-object v2, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 71
    .line 72
    if-eqz v2, :cond_2

    .line 73
    .line 74
    iget-object v6, p0, Lfgp;->E:Ljava/lang/Runnable;

    .line 75
    .line 76
    invoke-virtual {v2, v6}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 77
    .line 78
    .line 79
    :cond_2
    iget-object v2, p0, Lfgp;->O:Ljava/lang/Runnable;

    .line 80
    .line 81
    invoke-static {v2}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {p0}, Lfgp;->f()V

    .line 85
    .line 86
    .line 87
    invoke-direct {p0, v4}, Lfgp;->E(Z)V

    .line 88
    .line 89
    .line 90
    iget-object v2, p0, Lfgp;->D:Lfeg;

    .line 91
    .line 92
    iput-object v5, v2, Lfeg;->a:Ljava/lang/Runnable;

    .line 93
    .line 94
    invoke-virtual {v2}, Lfeg;->a()V

    .line 95
    .line 96
    .line 97
    iget-object v2, p0, Lfgp;->ap:Lpgl;

    .line 98
    .line 99
    invoke-virtual {v2}, Lpgl;->j()V

    .line 100
    .line 101
    .line 102
    invoke-virtual {p0}, Lfgp;->w()V

    .line 103
    .line 104
    .line 105
    iget-object v2, p0, Lfgp;->l:Lvjf;

    .line 106
    .line 107
    iget-boolean v4, v2, Lvjf;->s:Z

    .line 108
    .line 109
    if-nez v4, :cond_7

    .line 110
    .line 111
    invoke-virtual {v2}, Lvjf;->a()V

    .line 112
    .line 113
    .line 114
    iput-boolean v3, v2, Lvjf;->s:Z

    .line 115
    .line 116
    iput-object v5, v2, Lvjf;->t:Landroid/content/Context;

    .line 117
    .line 118
    iget-object v3, v2, Lvjf;->e:Lvix;

    .line 119
    .line 120
    iput-object v5, v3, Lvix;->n:Ljava/lang/Runnable;

    .line 121
    .line 122
    iput-object v5, v3, Lvix;->o:Ljava/lang/Runnable;

    .line 123
    .line 124
    invoke-virtual {v3}, Lvix;->a()V

    .line 125
    .line 126
    .line 127
    iget-object v3, v2, Lvjf;->g:Lvis;

    .line 128
    .line 129
    iget-object v4, v3, Lvis;->g:Lzwi;

    .line 130
    .line 131
    if-eqz v4, :cond_3

    .line 132
    .line 133
    iget-object v6, v4, Lzwi;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 134
    .line 135
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 136
    .line 137
    .line 138
    move-result v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 139
    if-eqz v6, :cond_3

    .line 140
    .line 141
    :try_start_1
    iget-object v6, v4, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    .line 142
    .line 143
    invoke-virtual {v6}, Lcom/google/mediapipe/framework/Graph;->e()V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v6}, Lcom/google/mediapipe/framework/Graph;->l()V
    :try_end_1
    .catch Lcom/google/mediapipe/framework/MediaPipeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 147
    .line 148
    .line 149
    goto :goto_0

    .line 150
    :catch_0
    move-exception v6

    .line 151
    :try_start_2
    invoke-static {v1, v0, v6}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 152
    .line 153
    .line 154
    :goto_0
    :try_start_3
    iget-object v4, v4, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    .line 155
    .line 156
    invoke-virtual {v4}, Lcom/google/mediapipe/framework/Graph;->k()V
    :try_end_3
    .catch Lcom/google/mediapipe/framework/MediaPipeException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 157
    .line 158
    .line 159
    goto :goto_1

    .line 160
    :catch_1
    move-exception v4

    .line 161
    :try_start_4
    invoke-static {v1, v0, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 162
    .line 163
    .line 164
    :cond_3
    :goto_1
    iget-object v0, v3, Lvis;->e:Lzwl;

    .line 165
    .line 166
    if-eqz v0, :cond_4

    .line 167
    .line 168
    invoke-virtual {v0}, Lzwl;->c()V

    .line 169
    .line 170
    .line 171
    :cond_4
    iget-object v0, v2, Lvjf;->v:Lcdc;

    .line 172
    .line 173
    iget-object v1, v0, Lcdc;->c:Lcdb;

    .line 174
    .line 175
    sget-object v3, Lcdb;->b:Lcdb;

    .line 176
    .line 177
    if-ne v1, v3, :cond_5

    .line 178
    .line 179
    sget-object v1, Lcdb;->c:Lcdb;

    .line 180
    .line 181
    invoke-virtual {v0, v1}, Lcdc;->d(Lcdb;)V

    .line 182
    .line 183
    .line 184
    :cond_5
    iget-object v1, v0, Lcdc;->c:Lcdb;

    .line 185
    .line 186
    sget-object v3, Lcdb;->c:Lcdb;

    .line 187
    .line 188
    invoke-virtual {v1, v3}, Lcdb;->a(Lcdb;)Z

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    if-eqz v1, :cond_6

    .line 193
    .line 194
    sget-object v1, Lcdb;->a:Lcdb;

    .line 195
    .line 196
    invoke-virtual {v0, v1}, Lcdc;->d(Lcdb;)V

    .line 197
    .line 198
    .line 199
    :cond_6
    iget-object v0, v2, Lvjf;->c:Landroid/view/TextureView;

    .line 200
    .line 201
    if-eqz v0, :cond_7

    .line 202
    .line 203
    invoke-virtual {v0, v5}, Landroid/view/TextureView;->setSurfaceTextureListener(Landroid/view/TextureView$SurfaceTextureListener;)V

    .line 204
    .line 205
    .line 206
    :cond_7
    iget v0, p0, Lfgp;->aj:I

    .line 207
    .line 208
    if-ltz v0, :cond_8

    .line 209
    .line 210
    const-string v1, "SIGNBOARD_MODEL"

    .line 211
    .line 212
    invoke-static {v1, v0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 213
    .line 214
    .line 215
    const/4 v0, -0x1

    .line 216
    iput v0, p0, Lfgp;->aj:I
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 217
    .line 218
    :cond_8
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 219
    .line 220
    .line 221
    return-void

    .line 222
    :catchall_0
    move-exception p0

    .line 223
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 224
    .line 225
    .line 226
    throw p0
.end method

.method public final h()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfgp;->J:Z

    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Lfgp;->V:Ljava/lang/String;

    .line 7
    .line 8
    iget-object p0, p0, Lfgp;->X:Loki;

    .line 9
    .line 10
    const v0, -0xc3502

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 19
    .line 20
    .line 21
    invoke-static {p0}, Lpjh;->H(Loki;)Lpfg;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p0}, Lpfg;->b()V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final i(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lfgp;->l:Lvjf;

    .line 2
    .line 3
    iget-boolean v1, v0, Lvjf;->l:Z

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Lvjf;->g()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0, p1}, Lfgp;->j(Z)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lfgp;->B:Lfed;

    .line 14
    .line 15
    iget-object p1, p0, Lfed;->b:Landroid/content/Context;

    .line 16
    .line 17
    const-class v0, Landroid/hardware/SensorManager;

    .line 18
    .line 19
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Landroid/hardware/SensorManager;

    .line 24
    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    const/4 v0, 0x5

    .line 28
    invoke-virtual {p1, v0}, Landroid/hardware/SensorManager;->getDefaultSensor(I)Landroid/hardware/Sensor;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    iget-object p0, p0, Lfed;->c:Landroid/hardware/SensorEventListener;

    .line 35
    .line 36
    invoke-virtual {p1, p0}, Landroid/hardware/SensorManager;->unregisterListener(Landroid/hardware/SensorEventListener;)V

    .line 37
    .line 38
    .line 39
    :cond_1
    return-void
.end method

.method public final j(Z)V
    .locals 11

    .line 1
    invoke-direct {p0}, Lfgp;->F()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 15
    .line 16
    if-nez v0, :cond_1

    .line 17
    .line 18
    iget-object p0, p0, Lfgp;->l:Lvjf;

    .line 19
    .line 20
    invoke-virtual {p0}, Lvjf;->a()V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :cond_1
    invoke-virtual {p0}, Lfgp;->v()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Lfgp;->h()V

    .line 28
    .line 29
    .line 30
    iget-object v2, p0, Lfgp;->R:Lfhb;

    .line 31
    .line 32
    invoke-virtual {v2}, Lfhb;->c()V

    .line 33
    .line 34
    .line 35
    iget-object v2, p0, Lfgp;->ap:Lpgl;

    .line 36
    .line 37
    invoke-virtual {v2}, Lpgl;->j()V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0}, Lfgp;->w()V

    .line 41
    .line 42
    .line 43
    iget-object v2, p0, Lfgp;->D:Lfeg;

    .line 44
    .line 45
    iput-object v1, v2, Lfeg;->a:Ljava/lang/Runnable;

    .line 46
    .line 47
    invoke-virtual {v2}, Lfeg;->a()V

    .line 48
    .line 49
    .line 50
    iget-object v2, p0, Lfgp;->E:Ljava/lang/Runnable;

    .line 51
    .line 52
    invoke-virtual {v0, v2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0}, Lfgp;->f()V

    .line 56
    .line 57
    .line 58
    const/4 v2, 0x0

    .line 59
    invoke-direct {p0, v2}, Lfgp;->E(Z)V

    .line 60
    .line 61
    .line 62
    iget-object v3, p0, Lfgp;->X:Loki;

    .line 63
    .line 64
    invoke-virtual {v3}, Loki;->E()Lqxf;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    if-eqz p1, :cond_3

    .line 69
    .line 70
    iget-object v4, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 71
    .line 72
    const/4 v5, 0x2

    .line 73
    if-eqz v4, :cond_2

    .line 74
    .line 75
    iget-object v6, v4, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->c:Landroid/animation/AnimatorSet;

    .line 76
    .line 77
    invoke-virtual {v6}, Landroid/animation/AnimatorSet;->cancel()V

    .line 78
    .line 79
    .line 80
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 81
    .line 82
    const/16 v7, 0x21

    .line 83
    .line 84
    if-lt v6, v7, :cond_2

    .line 85
    .line 86
    iget-object v6, v4, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d:Lhwv;

    .line 87
    .line 88
    if-eqz v6, :cond_2

    .line 89
    .line 90
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->e()V

    .line 91
    .line 92
    .line 93
    iput v2, v4, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->p:I

    .line 94
    .line 95
    invoke-virtual {v6, v2}, Lhwv;->g(I)V

    .line 96
    .line 97
    .line 98
    const/16 v7, 0xff

    .line 99
    .line 100
    invoke-virtual {v6, v7}, Lhwv;->setAlpha(I)V

    .line 101
    .line 102
    .line 103
    iget-object v7, v4, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->o:Landroid/animation/ValueAnimator;

    .line 104
    .line 105
    invoke-virtual {v7}, Landroid/animation/ValueAnimator;->cancel()V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->isAttachedToWindow()Z

    .line 109
    .line 110
    .line 111
    move-result v8

    .line 112
    if-eqz v8, :cond_2

    .line 113
    .line 114
    iget-object v6, v6, Lhwv;->b:Landroid/animation/ValueAnimator;

    .line 115
    .line 116
    invoke-virtual {v6}, Landroid/animation/ValueAnimator;->start()V

    .line 117
    .line 118
    .line 119
    new-array v6, v5, [F

    .line 120
    .line 121
    fill-array-data v6, :array_0

    .line 122
    .line 123
    .line 124
    invoke-virtual {v7, v6}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v7}, Landroid/animation/ValueAnimator;->start()V

    .line 128
    .line 129
    .line 130
    :cond_2
    new-array v5, v5, [F

    .line 131
    .line 132
    fill-array-data v5, :array_1

    .line 133
    .line 134
    .line 135
    invoke-static {v5}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 136
    .line 137
    .line 138
    move-result-object v5

    .line 139
    const-wide/16 v6, 0x96

    .line 140
    .line 141
    invoke-virtual {v5, v6, v7}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 142
    .line 143
    .line 144
    invoke-virtual {v5, v6, v7}, Landroid/animation/ValueAnimator;->setStartDelay(J)V

    .line 145
    .line 146
    .line 147
    new-instance v6, Landroid/view/animation/PathInterpolator;

    .line 148
    .line 149
    const v7, 0x3f4ccccd    # 0.8f

    .line 150
    .line 151
    .line 152
    const v8, 0x3f2e147b    # 0.68f

    .line 153
    .line 154
    .line 155
    const v9, 0x3e99999a    # 0.3f

    .line 156
    .line 157
    .line 158
    const/4 v10, 0x0

    .line 159
    invoke-direct {v6, v9, v10, v7, v8}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v5, v6}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 163
    .line 164
    .line 165
    new-instance v6, Lmd;

    .line 166
    .line 167
    const/16 v7, 0xa

    .line 168
    .line 169
    invoke-direct {v6, v4, v7, v1}, Lmd;-><init>(Ljava/lang/Object;I[B)V

    .line 170
    .line 171
    .line 172
    invoke-virtual {v5, v6}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 173
    .line 174
    .line 175
    goto :goto_0

    .line 176
    :cond_3
    move-object v5, v1

    .line 177
    :goto_0
    const/4 v4, 0x1

    .line 178
    invoke-interface {v3, v0, v5, v4}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 179
    .line 180
    .line 181
    iget-object v0, p0, Lfgp;->l:Lvjf;

    .line 182
    .line 183
    invoke-virtual {v0}, Lvjf;->a()V

    .line 184
    .line 185
    .line 186
    iget-object v0, p0, Lfgp;->K:Lfhg;

    .line 187
    .line 188
    invoke-virtual {v0}, Lfhg;->g()V

    .line 189
    .line 190
    .line 191
    iget-object v0, p0, Lfgp;->k:Lqhw;

    .line 192
    .line 193
    sget-object v3, Lfhh;->b:Lfhh;

    .line 194
    .line 195
    new-array v5, v2, [Ljava/lang/Object;

    .line 196
    .line 197
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 198
    .line 199
    .line 200
    iget-object v0, p0, Lfgp;->as:Lgvf;

    .line 201
    .line 202
    if-eqz v0, :cond_4

    .line 203
    .line 204
    invoke-virtual {v0, v2}, Lgvf;->e(Z)V

    .line 205
    .line 206
    .line 207
    :cond_4
    iput-object v1, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 208
    .line 209
    iput-object v1, p0, Lfgp;->f:Landroid/view/View;

    .line 210
    .line 211
    iput-object v1, p0, Lfgp;->g:Landroid/view/View;

    .line 212
    .line 213
    iput-object v1, p0, Lfgp;->h:Landroid/view/View;

    .line 214
    .line 215
    iput-boolean v2, p0, Lfgp;->I:Z

    .line 216
    .line 217
    iget-object v0, p0, Lfgp;->O:Ljava/lang/Runnable;

    .line 218
    .line 219
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 220
    .line 221
    .line 222
    if-eqz p1, :cond_5

    .line 223
    .line 224
    iput-boolean v2, p0, Lfgp;->p:Z

    .line 225
    .line 226
    invoke-virtual {p0}, Lfgp;->p()V

    .line 227
    .line 228
    .line 229
    :cond_5
    iget-object p0, p0, Lfgp;->m:Lffr;

    .line 230
    .line 231
    iget-object v0, p0, Lffr;->p:Lfgu;

    .line 232
    .line 233
    if-eqz v0, :cond_6

    .line 234
    .line 235
    invoke-virtual {v0, v1, v1}, Lfgu;->c(Landroid/view/View;Lqgi;)V

    .line 236
    .line 237
    .line 238
    :cond_6
    iget-object v0, p0, Lffr;->e:Lfem;

    .line 239
    .line 240
    if-eqz v0, :cond_8

    .line 241
    .line 242
    iput-boolean v2, v0, Lfem;->k:Z

    .line 243
    .line 244
    iget-boolean v3, v0, Lfem;->l:Z

    .line 245
    .line 246
    if-eqz v3, :cond_7

    .line 247
    .line 248
    iget-object v3, v0, Lfem;->i:Ljava/lang/Runnable;

    .line 249
    .line 250
    invoke-static {v3}, Lvmf;->e(Ljava/lang/Runnable;)V

    .line 251
    .line 252
    .line 253
    goto :goto_1

    .line 254
    :cond_7
    invoke-virtual {v0}, Lfem;->e()V

    .line 255
    .line 256
    .line 257
    :goto_1
    iget-object v3, v0, Lfem;->c:Lmvx;

    .line 258
    .line 259
    invoke-virtual {v3}, Lmvx;->d()V

    .line 260
    .line 261
    .line 262
    iget-object v5, v0, Lfem;->e:Lmvx;

    .line 263
    .line 264
    invoke-virtual {v5}, Lmvx;->d()V

    .line 265
    .line 266
    .line 267
    iget-object v5, v0, Lfem;->d:Lmvx;

    .line 268
    .line 269
    invoke-virtual {v5}, Lmvx;->d()V

    .line 270
    .line 271
    .line 272
    iget-object v0, v0, Lfem;->j:Lffv;

    .line 273
    .line 274
    invoke-virtual {v0}, Lffv;->a()V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v3}, Lmvx;->b()V

    .line 278
    .line 279
    .line 280
    invoke-static {}, Lmtq;->C()Z

    .line 281
    .line 282
    .line 283
    move-result v0

    .line 284
    if-eqz v0, :cond_8

    .line 285
    .line 286
    invoke-static {}, Lmtq;->h()V

    .line 287
    .line 288
    .line 289
    :cond_8
    iget-object v0, p0, Lffr;->p:Lfgu;

    .line 290
    .line 291
    if-eqz v0, :cond_9

    .line 292
    .line 293
    iput-object v1, v0, Lfgu;->f:Ljava/lang/String;

    .line 294
    .line 295
    iget-object v3, v0, Lfgu;->a:Lpvz;

    .line 296
    .line 297
    sget-object v5, Lqgi;->a:Lqgi;

    .line 298
    .line 299
    check-cast v3, Lpwo;

    .line 300
    .line 301
    const v6, 0x7f0b2a43

    .line 302
    .line 303
    .line 304
    invoke-virtual {v3, v1, v5, v6}, Lpwo;->A(Lqge;Lqgi;I)V

    .line 305
    .line 306
    .line 307
    sget-object v5, Lqgi;->d:Lqgi;

    .line 308
    .line 309
    invoke-virtual {v3, v1, v5, v6}, Lpwo;->A(Lqge;Lqgi;I)V

    .line 310
    .line 311
    .line 312
    iget-object v3, v0, Lfgu;->c:Lkab;

    .line 313
    .line 314
    invoke-virtual {v3, v4}, Lkab;->b(Z)V

    .line 315
    .line 316
    .line 317
    iget-object v3, v0, Lfgu;->d:Lkab;

    .line 318
    .line 319
    invoke-virtual {v3, v4}, Lkab;->b(Z)V

    .line 320
    .line 321
    .line 322
    invoke-virtual {v0, v4}, Lfgu;->b(Z)V

    .line 323
    .line 324
    .line 325
    :cond_9
    if-eqz p1, :cond_a

    .line 326
    .line 327
    iput-boolean v4, p0, Lffr;->w:Z

    .line 328
    .line 329
    :cond_a
    iget-object p1, p0, Lffr;->L:Lfgt;

    .line 330
    .line 331
    invoke-virtual {p1, v2}, Lfgt;->b(Z)V

    .line 332
    .line 333
    .line 334
    iput-boolean v2, p0, Lffr;->s:Z

    .line 335
    .line 336
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 337
    .line 338
    .line 339
    move-result-object p1

    .line 340
    const/16 v0, -0x2800

    .line 341
    .line 342
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 343
    .line 344
    invoke-static {v0, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    invoke-virtual {p1, v0}, Loki;->O(Lojj;)V

    .line 349
    .line 350
    .line 351
    invoke-virtual {p0}, Lffr;->F()Z

    .line 352
    .line 353
    .line 354
    move-result p1

    .line 355
    if-eqz p1, :cond_b

    .line 356
    .line 357
    iget-object p1, p0, Lffr;->f:Lfgp;

    .line 358
    .line 359
    invoke-virtual {p1}, Lfgp;->g()V

    .line 360
    .line 361
    .line 362
    iput-object v1, p0, Lffr;->f:Lfgp;

    .line 363
    .line 364
    :cond_b
    return-void

    .line 365
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data

    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    :array_1
    .array-data 4
        0x3f800000    # 1.0f
        0x3e4ccccd    # 0.2f
    .end array-data
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 4

    .line 1
    if-eqz p2, :cond_2

    .line 2
    .line 3
    iget-boolean p2, p0, Lfgp;->T:Z

    .line 4
    .line 5
    if-nez p2, :cond_2

    .line 6
    .line 7
    iput-object p1, p0, Lfgp;->i:Landroid/view/inputmethod/EditorInfo;

    .line 8
    .line 9
    iget-object p2, p0, Lfgp;->R:Lfhb;

    .line 10
    .line 11
    invoke-static {p1}, Lodi;->a(Landroid/view/inputmethod/EditorInfo;)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iput v0, p2, Lfhb;->d:I

    .line 16
    .line 17
    iget-object p2, p0, Lfgp;->l:Lvjf;

    .line 18
    .line 19
    iget-object v0, p0, Lfgp;->n:Landroid/content/Context;

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    sget-object v2, Lfgp;->ag:Lomh;

    .line 26
    .line 27
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Ljava/lang/String;

    .line 32
    .line 33
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    check-cast v1, Ljava/lang/String;

    .line 50
    .line 51
    iget-object v2, p2, Lvjf;->e:Lvix;

    .line 52
    .line 53
    iput-object v1, v2, Lvix;->h:Ljava/lang/String;

    .line 54
    .line 55
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    iget-object v1, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 60
    .line 61
    invoke-virtual {v0, v1}, Lqjq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Ljava/lang/String;

    .line 70
    .line 71
    iput-object v0, v2, Lvix;->i:Ljava/lang/String;

    .line 72
    .line 73
    iget p1, p1, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 74
    .line 75
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    const/4 v0, 0x1

    .line 80
    new-array v1, v0, [Ljava/lang/Object;

    .line 81
    .line 82
    const/4 v3, 0x0

    .line 83
    aput-object p1, v1, v3

    .line 84
    .line 85
    const-string p1, "_%X"

    .line 86
    .line 87
    invoke-static {p1, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    sget-object p1, Lfgp;->aa:Lomh;

    .line 91
    .line 92
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    check-cast p1, Ljava/lang/Boolean;

    .line 97
    .line 98
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 99
    .line 100
    .line 101
    move-result p1

    .line 102
    xor-int/2addr p1, v0

    .line 103
    invoke-virtual {p2, p1}, Lvjf;->e(Z)V

    .line 104
    .line 105
    .line 106
    iget-object p1, p0, Lfgp;->X:Loki;

    .line 107
    .line 108
    invoke-virtual {p1}, Loki;->j()Landroid/content/Context;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    const v0, 0x7f1408fc

    .line 117
    .line 118
    .line 119
    invoke-virtual {p1, v0, v3}, Lcgm;->x(IZ)Z

    .line 120
    .line 121
    .line 122
    move-result p1

    .line 123
    invoke-virtual {p2, p1}, Lvjf;->c(Z)V

    .line 124
    .line 125
    .line 126
    sget-object p1, Lfgp;->ab:Lomh;

    .line 127
    .line 128
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    check-cast p1, Ljava/lang/Long;

    .line 133
    .line 134
    invoke-virtual {p1}, Ljava/lang/Long;->intValue()I

    .line 135
    .line 136
    .line 137
    move-result p1

    .line 138
    iget-object v0, p2, Lvjf;->f:Lviq;

    .line 139
    .line 140
    invoke-virtual {v0, p1}, Lviq;->f(I)V

    .line 141
    .line 142
    .line 143
    sget-object p1, Lfgp;->ac:Lomh;

    .line 144
    .line 145
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    check-cast p1, Ljava/lang/Long;

    .line 150
    .line 151
    invoke-virtual {p1}, Ljava/lang/Long;->intValue()I

    .line 152
    .line 153
    .line 154
    move-result p1

    .line 155
    invoke-virtual {v0, p1}, Lviq;->g(I)V

    .line 156
    .line 157
    .line 158
    sget-object p1, Lfgp;->ad:Lomh;

    .line 159
    .line 160
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    check-cast p1, Ljava/lang/Boolean;

    .line 165
    .line 166
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 167
    .line 168
    .line 169
    move-result p1

    .line 170
    invoke-virtual {p2, p1}, Lvjf;->f(Z)V

    .line 171
    .line 172
    .line 173
    sget-object p1, Lfgp;->ae:Lomh;

    .line 174
    .line 175
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    check-cast p1, Ljava/lang/String;

    .line 180
    .line 181
    iput-object p1, v2, Lvix;->j:Ljava/lang/String;

    .line 182
    .line 183
    sget-object p1, Lfgp;->af:Lomh;

    .line 184
    .line 185
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object p1

    .line 189
    check-cast p1, Ljava/lang/String;

    .line 190
    .line 191
    iput-object p1, v2, Lvix;->k:Ljava/lang/String;

    .line 192
    .line 193
    invoke-virtual {p0}, Lfgp;->z()Z

    .line 194
    .line 195
    .line 196
    move-result p1

    .line 197
    if-eqz p1, :cond_0

    .line 198
    .line 199
    invoke-virtual {p0}, Lfgp;->o()V

    .line 200
    .line 201
    .line 202
    :cond_0
    invoke-direct {p0}, Lfgp;->G()Z

    .line 203
    .line 204
    .line 205
    move-result p1

    .line 206
    if-eqz p1, :cond_1

    .line 207
    .line 208
    invoke-virtual {p0, v3}, Lfgp;->q(Z)V

    .line 209
    .line 210
    .line 211
    :cond_1
    iput-boolean v3, p0, Lfgp;->p:Z

    .line 212
    .line 213
    :cond_2
    return-void
.end method

.method public final l(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lfgp;->T:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lfgp;->S:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-static {p1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    iget-object p1, p0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-object v0, p0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 20
    .line 21
    sget-object p0, Lnqi;->a:Lnqi;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final m(Ljava/lang/Runnable;)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lfgp;->T:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lfgp;->ar:Lsgf;

    .line 6
    .line 7
    const-string v1, "signboard"

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lfgp;->l:Lvjf;

    .line 13
    .line 14
    iput-object p1, v0, Lvjf;->r:Ljava/lang/Runnable;

    .line 15
    .line 16
    iget-object p0, p0, Lfgp;->n:Landroid/content/Context;

    .line 17
    .line 18
    iget-object p1, v0, Lvjf;->t:Landroid/content/Context;

    .line 19
    .line 20
    if-nez p1, :cond_0

    .line 21
    .line 22
    iput-object p0, v0, Lvjf;->t:Landroid/content/Context;

    .line 23
    .line 24
    :cond_0
    sget-object p1, Lvjf;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Lxhd;

    .line 31
    .line 32
    const/16 v1, 0x2b9

    .line 33
    .line 34
    const-string v2, "SignLanguageClient.java"

    .line 35
    .line 36
    const-string v3, "com/google/android/libraries/signlanguage/SignLanguageClient"

    .line 37
    .line 38
    const-string v4, "warmup"

    .line 39
    .line 40
    invoke-interface {p1, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Lxhd;

    .line 45
    .line 46
    const-string v1, "SignLanguageClient: warmup"

    .line 47
    .line 48
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    iget-object p1, v0, Lvjf;->j:Ljava/util/concurrent/Executor;

    .line 52
    .line 53
    new-instance v1, Lvja;

    .line 54
    .line 55
    invoke-direct {v1, v0, p0}, Lvja;-><init>(Lvjf;Landroid/content/Context;)V

    .line 56
    .line 57
    .line 58
    invoke-interface {p1, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 59
    .line 60
    .line 61
    :cond_1
    return-void
.end method

.method public final n(Ljava/lang/String;Z)V
    .locals 7

    .line 1
    sget-object v0, Lnqi;->a:Lnqi;

    .line 2
    .line 3
    new-instance v1, Lfjf;

    .line 4
    .line 5
    const/4 v5, 0x1

    .line 6
    const/4 v6, 0x0

    .line 7
    move-object v2, p0

    .line 8
    move-object v3, p1

    .line 9
    move v4, p2

    .line 10
    invoke-direct/range {v1 .. v6}, Lfjf;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI[B)V

    .line 11
    .line 12
    .line 13
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method final o()V
    .locals 2

    .line 1
    invoke-static {}, Lfgp;->e()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lfgp;->C(Ljava/lang/String;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iput-boolean v1, p0, Lfgp;->H:Z

    .line 10
    .line 11
    iget-object v1, p0, Lfgp;->l:Lvjf;

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Lvjf;->d(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 17
    .line 18
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method final p()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lfgp;->r:I

    .line 3
    .line 4
    iput v0, p0, Lfgp;->s:I

    .line 5
    .line 6
    iput v0, p0, Lfgp;->v:I

    .line 7
    .line 8
    iput v0, p0, Lfgp;->w:I

    .line 9
    .line 10
    return-void
.end method

.method public final q(Z)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lfgp;->T:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lfgp;->ar:Lsgf;

    .line 6
    .line 7
    const-string v1, "signboard"

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lfgp;->X:Loki;

    .line 13
    .line 14
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {v0}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Lfgg;

    .line 23
    .line 24
    invoke-direct {v1, p0, p1}, Lfgg;-><init>(Lfgp;Z)V

    .line 25
    .line 26
    .line 27
    const-string v2, "android.permission.CAMERA"

    .line 28
    .line 29
    invoke-virtual {v0, v2, v1}, Lqte;->l(Ljava/lang/String;Lqtb;)Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-eqz v0, :cond_0

    .line 34
    .line 35
    const/4 v0, 0x0

    .line 36
    invoke-virtual {p0, p1, v0}, Lfgp;->r(ZZ)V

    .line 37
    .line 38
    .line 39
    :cond_0
    return-void
.end method

.method public final r(ZZ)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "SignboardPopup.showInternal"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :try_start_0
    iget-boolean v1, v0, Lfgp;->T:Z

    .line 9
    .line 10
    if-nez v1, :cond_2d

    .line 11
    .line 12
    iget-object v1, v0, Lfgp;->i:Landroid/view/inputmethod/EditorInfo;

    .line 13
    .line 14
    if-eqz v1, :cond_2d

    .line 15
    .line 16
    iget-object v1, v0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    invoke-static {v1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    iget-object v1, v0, Lfgp;->S:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 24
    .line 25
    const/4 v2, 0x2

    .line 26
    if-nez v1, :cond_1

    .line 27
    .line 28
    if-nez p2, :cond_1

    .line 29
    .line 30
    new-instance v1, Lefj;

    .line 31
    .line 32
    move/from16 v3, p1

    .line 33
    .line 34
    invoke-direct {v1, v0, v3, v2}, Lefj;-><init>(Ljava/lang/Object;ZI)V

    .line 35
    .line 36
    .line 37
    iput-object v1, v0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 38
    .line 39
    const-wide/16 v2, 0xc8

    .line 40
    .line 41
    invoke-static {v1, v2, v3}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 42
    .line 43
    .line 44
    goto/16 :goto_e

    .line 45
    .line 46
    :cond_1
    move/from16 v3, p1

    .line 47
    .line 48
    const/4 v1, 0x0

    .line 49
    iput-object v1, v0, Lfgp;->ao:Ljava/lang/Runnable;

    .line 50
    .line 51
    iget v4, v0, Lfgp;->aj:I

    .line 52
    .line 53
    if-gez v4, :cond_2

    .line 54
    .line 55
    const-string v4, "SIGNBOARD_MODEL"

    .line 56
    .line 57
    invoke-static {v4}, Lrxk;->a(Ljava/lang/String;)I

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    iput v4, v0, Lfgp;->aj:I

    .line 62
    .line 63
    :cond_2
    const/4 v4, 0x0

    .line 64
    iput-boolean v4, v0, Lfgp;->j:Z

    .line 65
    .line 66
    iget-object v5, v0, Lfgp;->k:Lqhw;

    .line 67
    .line 68
    sget-object v6, Lfhi;->a:Lfhi;

    .line 69
    .line 70
    invoke-interface {v5, v6}, Lqhw;->e(Lqif;)Lqib;

    .line 71
    .line 72
    .line 73
    move-result-object v5

    .line 74
    iget-object v6, v0, Lfgp;->l:Lvjf;

    .line 75
    .line 76
    new-instance v7, Leqe;

    .line 77
    .line 78
    const/16 v8, 0x9

    .line 79
    .line 80
    invoke-direct {v7, v0, v5, v8}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 81
    .line 82
    .line 83
    iput-object v7, v6, Lvjf;->m:Ljava/lang/Runnable;

    .line 84
    .line 85
    sget-object v5, Lfgp;->Z:Lomh;

    .line 86
    .line 87
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    check-cast v5, Ljava/lang/String;

    .line 92
    .line 93
    iget-object v7, v6, Lvjf;->e:Lvix;

    .line 94
    .line 95
    iput-object v5, v7, Lvix;->g:Ljava/lang/String;

    .line 96
    .line 97
    iget-object v5, v0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 98
    .line 99
    const/4 v8, 0x1

    .line 100
    if-eqz v5, :cond_3

    .line 101
    .line 102
    iget-object v5, v0, Lfgp;->X:Loki;

    .line 103
    .line 104
    invoke-virtual {v5}, Loki;->E()Lqxf;

    .line 105
    .line 106
    .line 107
    move-result-object v5

    .line 108
    iget-object v9, v0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 109
    .line 110
    invoke-interface {v5, v9, v1, v8}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 111
    .line 112
    .line 113
    :cond_3
    iget-object v5, v0, Lfgp;->X:Loki;

    .line 114
    .line 115
    invoke-virtual {v5}, Loki;->E()Lqxf;

    .line 116
    .line 117
    .line 118
    move-result-object v9

    .line 119
    const v10, 0x7f0e06da

    .line 120
    .line 121
    .line 122
    invoke-interface {v9, v10}, Lqxf;->c(I)Landroid/view/View;

    .line 123
    .line 124
    .line 125
    move-result-object v9

    .line 126
    check-cast v9, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 127
    .line 128
    iput-object v9, v0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 129
    .line 130
    invoke-virtual {v9}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getResources()Landroid/content/res/Resources;

    .line 131
    .line 132
    .line 133
    move-result-object v10

    .line 134
    const v11, 0x7f0708d6

    .line 135
    .line 136
    .line 137
    invoke-virtual {v10, v11}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 138
    .line 139
    .line 140
    move-result v11

    .line 141
    iput v11, v0, Lfgp;->t:I

    .line 142
    .line 143
    const v11, 0x7f0708d7

    .line 144
    .line 145
    .line 146
    invoke-virtual {v10, v11}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 147
    .line 148
    .line 149
    move-result v11

    .line 150
    iput v11, v0, Lfgp;->u:I

    .line 151
    .line 152
    const v11, 0x7f0708d2

    .line 153
    .line 154
    .line 155
    invoke-virtual {v10, v11}, Landroid/content/res/Resources;->getDimension(I)F

    .line 156
    .line 157
    .line 158
    move-result v11

    .line 159
    iput v11, v0, Lfgp;->ak:F

    .line 160
    .line 161
    const v11, 0x7f0708d3

    .line 162
    .line 163
    .line 164
    invoke-virtual {v10, v11}, Landroid/content/res/Resources;->getDimension(I)F

    .line 165
    .line 166
    .line 167
    move-result v11

    .line 168
    iput v11, v0, Lfgp;->al:F

    .line 169
    .line 170
    const v11, 0x7f0708d0

    .line 171
    .line 172
    .line 173
    invoke-virtual {v10, v11}, Landroid/content/res/Resources;->getDimension(I)F

    .line 174
    .line 175
    .line 176
    move-result v11

    .line 177
    iput v11, v0, Lfgp;->am:F

    .line 178
    .line 179
    const v11, 0x7f0708d1

    .line 180
    .line 181
    .line 182
    invoke-virtual {v10, v11}, Landroid/content/res/Resources;->getDimension(I)F

    .line 183
    .line 184
    .line 185
    const v11, 0x7f0708d8

    .line 186
    .line 187
    .line 188
    invoke-virtual {v10, v11}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 189
    .line 190
    .line 191
    move-result v10

    .line 192
    iput v10, v0, Lfgp;->y:I

    .line 193
    .line 194
    invoke-virtual {v9, v8}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setEnabled(Z)V

    .line 195
    .line 196
    .line 197
    invoke-virtual {v9, v8}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setClickable(Z)V

    .line 198
    .line 199
    .line 200
    new-instance v10, Lfgn;

    .line 201
    .line 202
    iget-object v11, v0, Lfgp;->n:Landroid/content/Context;

    .line 203
    .line 204
    invoke-virtual {v11}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 205
    .line 206
    .line 207
    move-result-object v12

    .line 208
    const v13, 0x7f0708d4

    .line 209
    .line 210
    .line 211
    invoke-virtual {v12, v13}, Landroid/content/res/Resources;->getDimension(I)F

    .line 212
    .line 213
    .line 214
    move-result v12

    .line 215
    invoke-direct {v10, v0, v12}, Lfgn;-><init>(Lfgp;F)V

    .line 216
    .line 217
    .line 218
    iput-object v10, v0, Lfgp;->G:Lfgn;

    .line 219
    .line 220
    invoke-virtual {v9, v10}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 221
    .line 222
    .line 223
    new-instance v10, Lfei;

    .line 224
    .line 225
    invoke-direct {v10, v0, v9}, Lfei;-><init>(Lfgp;Landroid/view/View;)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v9, v10}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 229
    .line 230
    .line 231
    const v10, 0x7f0b292e

    .line 232
    .line 233
    .line 234
    invoke-virtual {v9, v10}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->findViewById(I)Landroid/view/View;

    .line 235
    .line 236
    .line 237
    move-result-object v10

    .line 238
    check-cast v10, Landroid/view/TextureView;

    .line 239
    .line 240
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 241
    .line 242
    .line 243
    move-result-object v12

    .line 244
    invoke-virtual {v12}, Ltsh;->s()I

    .line 245
    .line 246
    .line 247
    move-result v13

    .line 248
    invoke-virtual {v12}, Ltsh;->r()I

    .line 249
    .line 250
    .line 251
    move-result v12

    .line 252
    iget v14, v0, Lfgp;->u:I

    .line 253
    .line 254
    invoke-static {v12, v13}, Ljava/lang/Math;->min(II)I

    .line 255
    .line 256
    .line 257
    move-result v15

    .line 258
    const/4 v1, 0x5

    .line 259
    div-int/2addr v15, v1

    .line 260
    invoke-static {v14, v15}, Ljava/lang/Math;->max(II)I

    .line 261
    .line 262
    .line 263
    move-result v14

    .line 264
    iput v14, v0, Lfgp;->u:I

    .line 265
    .line 266
    iget v15, v0, Lfgp;->t:I

    .line 267
    .line 268
    invoke-static {v14, v15}, Ljava/lang/Math;->max(II)I

    .line 269
    .line 270
    .line 271
    move-result v14

    .line 272
    iput v14, v0, Lfgp;->t:I

    .line 273
    .line 274
    iget-object v15, v0, Lfgp;->m:Lffr;

    .line 275
    .line 276
    iget v1, v15, Lffr;->A:I

    .line 277
    .line 278
    const/4 v4, -0x1

    .line 279
    if-eq v1, v4, :cond_6

    .line 280
    .line 281
    iget v2, v15, Lffr;->B:I

    .line 282
    .line 283
    if-eq v2, v4, :cond_6

    .line 284
    .line 285
    iget-boolean v4, v0, Lfgp;->x:Z

    .line 286
    .line 287
    if-eq v8, v4, :cond_4

    .line 288
    .line 289
    move v8, v1

    .line 290
    goto :goto_0

    .line 291
    :cond_4
    move v8, v2

    .line 292
    :goto_0
    iput v8, v0, Lfgp;->v:I

    .line 293
    .line 294
    const/4 v8, 0x1

    .line 295
    if-eq v8, v4, :cond_5

    .line 296
    .line 297
    move v1, v2

    .line 298
    :cond_5
    iput v1, v0, Lfgp;->w:I

    .line 299
    .line 300
    :cond_6
    iget v1, v0, Lfgp;->v:I

    .line 301
    .line 302
    if-nez v1, :cond_7

    .line 303
    .line 304
    iput v14, v0, Lfgp;->v:I

    .line 305
    .line 306
    int-to-float v1, v14

    .line 307
    const/high16 v2, 0x40800000    # 4.0f

    .line 308
    .line 309
    mul-float/2addr v1, v2

    .line 310
    const/high16 v2, 0x40400000    # 3.0f

    .line 311
    .line 312
    div-float/2addr v1, v2

    .line 313
    float-to-int v1, v1

    .line 314
    iput v1, v0, Lfgp;->w:I

    .line 315
    .line 316
    :cond_7
    iget v1, v15, Lffr;->y:I

    .line 317
    .line 318
    const/4 v2, -0x1

    .line 319
    if-eq v1, v2, :cond_8

    .line 320
    .line 321
    iget v4, v15, Lffr;->z:I

    .line 322
    .line 323
    if-eq v4, v2, :cond_8

    .line 324
    .line 325
    iput v1, v0, Lfgp;->r:I

    .line 326
    .line 327
    iput v4, v0, Lfgp;->s:I

    .line 328
    .line 329
    :cond_8
    iget v1, v0, Lfgp;->r:I

    .line 330
    .line 331
    if-nez v1, :cond_f

    .line 332
    .line 333
    iget v1, v0, Lfgp;->s:I

    .line 334
    .line 335
    if-nez v1, :cond_e

    .line 336
    .line 337
    invoke-static {}, Lmtq;->y()Z

    .line 338
    .line 339
    .line 340
    move-result v1

    .line 341
    if-eqz v1, :cond_9

    .line 342
    .line 343
    invoke-virtual {v5}, Loki;->k()Landroid/view/View;

    .line 344
    .line 345
    .line 346
    move-result-object v1

    .line 347
    goto :goto_1

    .line 348
    :cond_9
    invoke-virtual {v5}, Loki;->A()Lpvz;

    .line 349
    .line 350
    .line 351
    move-result-object v1

    .line 352
    sget-object v2, Lqgi;->d:Lqgi;

    .line 353
    .line 354
    invoke-interface {v1, v2}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 355
    .line 356
    .line 357
    move-result-object v1

    .line 358
    :goto_1
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 359
    .line 360
    .line 361
    move-result-object v2

    .line 362
    iget-object v2, v2, Ltsh;->d:Landroid/graphics/Rect;

    .line 363
    .line 364
    iget v2, v2, Landroid/graphics/Rect;->top:I

    .line 365
    .line 366
    sub-int v4, v12, v2

    .line 367
    .line 368
    if-eqz v1, :cond_a

    .line 369
    .line 370
    const/4 v5, 0x2

    .line 371
    new-array v4, v5, [I

    .line 372
    .line 373
    invoke-virtual {v1, v4}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 374
    .line 375
    .line 376
    const/16 v18, 0x1

    .line 377
    .line 378
    aget v1, v4, v18

    .line 379
    .line 380
    sub-int v4, v1, v2

    .line 381
    .line 382
    :cond_a
    invoke-virtual {v0}, Lfgp;->b()I

    .line 383
    .line 384
    .line 385
    move-result v1

    .line 386
    sub-int/2addr v13, v1

    .line 387
    iget v1, v0, Lfgp;->y:I

    .line 388
    .line 389
    sub-int/2addr v13, v1

    .line 390
    iput v13, v0, Lfgp;->r:I

    .line 391
    .line 392
    invoke-virtual {v11}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 393
    .line 394
    .line 395
    move-result-object v1

    .line 396
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 397
    .line 398
    .line 399
    move-result-object v1

    .line 400
    iget v1, v1, Landroid/util/DisplayMetrics;->density:F

    .line 401
    .line 402
    const/high16 v5, 0x41400000    # 12.0f

    .line 403
    .line 404
    mul-float/2addr v5, v1

    .line 405
    const/high16 v8, 0x42f00000    # 120.0f

    .line 406
    .line 407
    mul-float/2addr v1, v8

    .line 408
    invoke-virtual {v0}, Lfgp;->a()I

    .line 409
    .line 410
    .line 411
    move-result v8

    .line 412
    float-to-int v1, v1

    .line 413
    float-to-int v5, v5

    .line 414
    sub-int/2addr v4, v8

    .line 415
    sub-int/2addr v1, v2

    .line 416
    invoke-virtual {v0}, Lfgp;->a()I

    .line 417
    .line 418
    .line 419
    move-result v8

    .line 420
    sub-int/2addr v4, v5

    .line 421
    sub-int v5, v4, v8

    .line 422
    .line 423
    if-ge v5, v1, :cond_b

    .line 424
    .line 425
    invoke-virtual {v0}, Lfgp;->a()I

    .line 426
    .line 427
    .line 428
    move-result v4

    .line 429
    sub-int v4, v12, v4

    .line 430
    .line 431
    :cond_b
    iget-object v5, v0, Lfgp;->S:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 432
    .line 433
    invoke-static {v11, v5}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 434
    .line 435
    .line 436
    move-result v5

    .line 437
    if-eqz v5, :cond_d

    .line 438
    .line 439
    iget-object v5, v0, Lfgp;->S:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 440
    .line 441
    if-eqz v5, :cond_d

    .line 442
    .line 443
    const/4 v8, 0x3

    .line 444
    invoke-static {v5, v8}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 445
    .line 446
    .line 447
    move-result-object v5

    .line 448
    invoke-virtual {v5}, Landroid/graphics/Rect;->centerY()I

    .line 449
    .line 450
    .line 451
    move-result v5

    .line 452
    sub-int/2addr v5, v2

    .line 453
    invoke-virtual {v0}, Lfgp;->a()I

    .line 454
    .line 455
    .line 456
    move-result v2

    .line 457
    const/16 v17, 0x2

    .line 458
    .line 459
    div-int/lit8 v2, v2, 0x2

    .line 460
    .line 461
    add-int/2addr v2, v4

    .line 462
    invoke-virtual {v0}, Lfgp;->a()I

    .line 463
    .line 464
    .line 465
    move-result v8

    .line 466
    div-int/lit8 v8, v8, 0x2

    .line 467
    .line 468
    add-int/2addr v8, v1

    .line 469
    sub-int/2addr v2, v5

    .line 470
    invoke-static {v2}, Ljava/lang/Math;->abs(I)I

    .line 471
    .line 472
    .line 473
    move-result v2

    .line 474
    sub-int/2addr v8, v5

    .line 475
    invoke-static {v8}, Ljava/lang/Math;->abs(I)I

    .line 476
    .line 477
    .line 478
    move-result v5

    .line 479
    if-lt v2, v5, :cond_c

    .line 480
    .line 481
    iput v4, v0, Lfgp;->s:I

    .line 482
    .line 483
    goto :goto_2

    .line 484
    :cond_c
    iput v1, v0, Lfgp;->s:I

    .line 485
    .line 486
    goto :goto_2

    .line 487
    :cond_d
    iput v4, v0, Lfgp;->s:I

    .line 488
    .line 489
    goto :goto_2

    .line 490
    :cond_e
    invoke-virtual {v0}, Lfgp;->b()I

    .line 491
    .line 492
    .line 493
    move-result v1

    .line 494
    sub-int/2addr v13, v1

    .line 495
    iget v1, v0, Lfgp;->y:I

    .line 496
    .line 497
    sub-int/2addr v13, v1

    .line 498
    iput v13, v0, Lfgp;->r:I

    .line 499
    .line 500
    :cond_f
    :goto_2
    invoke-virtual {v9}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 501
    .line 502
    .line 503
    move-result-object v1

    .line 504
    if-nez v1, :cond_10

    .line 505
    .line 506
    new-instance v1, Landroid/view/ViewGroup$LayoutParams;

    .line 507
    .line 508
    invoke-virtual {v0}, Lfgp;->b()I

    .line 509
    .line 510
    .line 511
    move-result v2

    .line 512
    invoke-virtual {v0}, Lfgp;->a()I

    .line 513
    .line 514
    .line 515
    move-result v4

    .line 516
    invoke-direct {v1, v2, v4}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 517
    .line 518
    .line 519
    goto :goto_3

    .line 520
    :cond_10
    invoke-virtual {v0}, Lfgp;->b()I

    .line 521
    .line 522
    .line 523
    move-result v2

    .line 524
    iput v2, v1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 525
    .line 526
    invoke-virtual {v0}, Lfgp;->a()I

    .line 527
    .line 528
    .line 529
    move-result v2

    .line 530
    iput v2, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 531
    .line 532
    :goto_3
    invoke-virtual {v9, v1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 533
    .line 534
    .line 535
    iput-object v10, v6, Lvjf;->c:Landroid/view/TextureView;

    .line 536
    .line 537
    iget-object v1, v6, Lvjf;->t:Landroid/content/Context;

    .line 538
    .line 539
    if-nez v1, :cond_11

    .line 540
    .line 541
    invoke-virtual {v10}, Landroid/view/TextureView;->getContext()Landroid/content/Context;

    .line 542
    .line 543
    .line 544
    move-result-object v1

    .line 545
    iput-object v1, v6, Lvjf;->t:Landroid/content/Context;

    .line 546
    .line 547
    :cond_11
    iget-boolean v1, v6, Lvjf;->u:Z

    .line 548
    .line 549
    if-nez v1, :cond_12

    .line 550
    .line 551
    iget-object v2, v6, Lvjf;->c:Landroid/view/TextureView;

    .line 552
    .line 553
    const/16 v4, 0x8

    .line 554
    .line 555
    invoke-virtual {v2, v4}, Landroid/view/TextureView;->setVisibility(I)V

    .line 556
    .line 557
    .line 558
    iget-object v2, v6, Lvjf;->c:Landroid/view/TextureView;

    .line 559
    .line 560
    new-instance v4, Lvjd;

    .line 561
    .line 562
    invoke-direct {v4, v6}, Lvjd;-><init>(Lvjf;)V

    .line 563
    .line 564
    .line 565
    invoke-virtual {v2, v4}, Landroid/view/TextureView;->setSurfaceTextureListener(Landroid/view/TextureView$SurfaceTextureListener;)V

    .line 566
    .line 567
    .line 568
    :cond_12
    const v2, 0x7f0b075d

    .line 569
    .line 570
    .line 571
    invoke-virtual {v9, v2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->findViewById(I)Landroid/view/View;

    .line 572
    .line 573
    .line 574
    move-result-object v2

    .line 575
    check-cast v2, Lcom/google/android/libraries/signlanguage/LandmarksRenderer;

    .line 576
    .line 577
    iput-object v2, v0, Lfgp;->A:Lcom/google/android/libraries/signlanguage/LandmarksRenderer;

    .line 578
    .line 579
    if-eqz v2, :cond_13

    .line 580
    .line 581
    const/4 v4, 0x0

    .line 582
    invoke-virtual {v2, v4}, Lcom/google/android/libraries/signlanguage/LandmarksRenderer;->setVisibility(I)V

    .line 583
    .line 584
    .line 585
    :cond_13
    iget-object v2, v0, Lfgp;->A:Lcom/google/android/libraries/signlanguage/LandmarksRenderer;

    .line 586
    .line 587
    iget-object v4, v6, Lvjf;->f:Lviq;

    .line 588
    .line 589
    invoke-virtual {v4, v2}, Lviq;->l(Lcom/google/android/libraries/signlanguage/LandmarksRenderer;)V

    .line 590
    .line 591
    .line 592
    new-instance v2, Lght;

    .line 593
    .line 594
    const/4 v8, 0x1

    .line 595
    invoke-direct {v2, v0, v9, v8}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 596
    .line 597
    .line 598
    iget-object v5, v6, Lvjf;->g:Lvis;

    .line 599
    .line 600
    iput-object v2, v5, Lvis;->l:Ljava/util/function/Consumer;

    .line 601
    .line 602
    invoke-virtual {v0}, Lfgp;->u()V

    .line 603
    .line 604
    .line 605
    invoke-virtual {v9}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getContext()Landroid/content/Context;

    .line 606
    .line 607
    .line 608
    move-result-object v2

    .line 609
    const v8, 0x7f140d3f

    .line 610
    .line 611
    .line 612
    invoke-virtual {v2, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 613
    .line 614
    .line 615
    move-result-object v2

    .line 616
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 617
    .line 618
    const/16 v10, 0x1c

    .line 619
    .line 620
    if-lt v8, v10, :cond_14

    .line 621
    .line 622
    invoke-virtual {v9, v2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setAccessibilityPaneTitle(Ljava/lang/CharSequence;)V

    .line 623
    .line 624
    .line 625
    :cond_14
    invoke-virtual {v9, v2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 626
    .line 627
    .line 628
    new-instance v2, Lfgl;

    .line 629
    .line 630
    invoke-direct {v2, v0}, Lfgl;-><init>(Lfgp;)V

    .line 631
    .line 632
    .line 633
    invoke-static {v9, v2}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 634
    .line 635
    .line 636
    invoke-virtual/range {p0 .. p1}, Lfgp;->t(Z)V

    .line 637
    .line 638
    .line 639
    invoke-static {v11}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 640
    .line 641
    .line 642
    move-result-object v2

    .line 643
    const-string v3, "signboard_15fps"

    .line 644
    .line 645
    const/4 v8, 0x0

    .line 646
    invoke-virtual {v2, v3, v8, v8}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 647
    .line 648
    .line 649
    move-result v2

    .line 650
    const/4 v8, 0x1

    .line 651
    if-eq v8, v2, :cond_15

    .line 652
    .line 653
    const/16 v2, 0x1e

    .line 654
    .line 655
    goto :goto_4

    .line 656
    :cond_15
    const/16 v2, 0xf

    .line 657
    .line 658
    :goto_4
    iget-object v3, v6, Lvjf;->h:Lvim;

    .line 659
    .line 660
    if-eqz v3, :cond_16

    .line 661
    .line 662
    iput v2, v3, Lvim;->g:I

    .line 663
    .line 664
    :cond_16
    iget-object v2, v0, Lfgp;->o:Lfgo;

    .line 665
    .line 666
    const/4 v8, 0x1

    .line 667
    iput-boolean v8, v2, Lfgo;->a:Z

    .line 668
    .line 669
    const/4 v3, 0x0

    .line 670
    iput-object v3, v2, Lfgo;->b:Lqib;

    .line 671
    .line 672
    new-instance v2, Lfgf;

    .line 673
    .line 674
    const/4 v8, 0x0

    .line 675
    invoke-direct {v2, v0, v8}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 676
    .line 677
    .line 678
    iput-object v2, v6, Lvjf;->p:Ljava/util/function/Supplier;

    .line 679
    .line 680
    invoke-static {}, Lfgp;->e()Ljava/lang/String;

    .line 681
    .line 682
    .line 683
    move-result-object v2

    .line 684
    invoke-static {v2}, Lfgp;->C(Ljava/lang/String;)Z

    .line 685
    .line 686
    .line 687
    move-result v3

    .line 688
    iput-boolean v3, v0, Lfgp;->H:Z

    .line 689
    .line 690
    invoke-virtual {v6, v2}, Lvjf;->d(Ljava/lang/String;)V

    .line 691
    .line 692
    .line 693
    invoke-virtual {v0}, Lfgp;->c()I

    .line 694
    .line 695
    .line 696
    move-result v13

    .line 697
    iput v13, v0, Lfgp;->C:I

    .line 698
    .line 699
    const-string v2, "SignLanguageClient.java"

    .line 700
    .line 701
    iget-boolean v3, v6, Lvjf;->s:Z

    .line 702
    .line 703
    if-eqz v3, :cond_17

    .line 704
    .line 705
    sget-object v1, Lvjf;->a:Lxhg;

    .line 706
    .line 707
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 708
    .line 709
    .line 710
    move-result-object v1

    .line 711
    check-cast v1, Lxhd;

    .line 712
    .line 713
    const-string v3, "com/google/android/libraries/signlanguage/SignLanguageClient"

    .line 714
    .line 715
    const-string v4, "onActivate"

    .line 716
    .line 717
    const/16 v5, 0xf8

    .line 718
    .line 719
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 720
    .line 721
    .line 722
    move-result-object v1

    .line 723
    check-cast v1, Lxhd;

    .line 724
    .line 725
    const-string v2, "SignLanguageClient: onActivate called after destroy"

    .line 726
    .line 727
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 728
    .line 729
    .line 730
    goto/16 :goto_b

    .line 731
    .line 732
    :cond_17
    iget-object v3, v6, Lvjf;->q:Lycb;

    .line 733
    .line 734
    if-eqz v3, :cond_18

    .line 735
    .line 736
    const/4 v8, 0x0

    .line 737
    invoke-interface {v3, v8}, Lycb;->cancel(Z)Z

    .line 738
    .line 739
    .line 740
    const/4 v3, 0x0

    .line 741
    iput-object v3, v6, Lvjf;->q:Lycb;

    .line 742
    .line 743
    :cond_18
    invoke-virtual {v4}, Lviq;->d()V

    .line 744
    .line 745
    .line 746
    iget-object v3, v6, Lvjf;->p:Ljava/util/function/Supplier;

    .line 747
    .line 748
    if-eqz v3, :cond_19

    .line 749
    .line 750
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 751
    .line 752
    .line 753
    move-result-object v3

    .line 754
    check-cast v3, Lvin;

    .line 755
    .line 756
    goto :goto_5

    .line 757
    :cond_19
    const/4 v3, 0x0

    .line 758
    :goto_5
    iput-object v3, v6, Lvjf;->o:Lvin;

    .line 759
    .line 760
    iget-object v3, v6, Lvjf;->o:Lvin;

    .line 761
    .line 762
    if-eqz v3, :cond_1a

    .line 763
    .line 764
    iput-object v3, v7, Lvix;->b:Lvin;

    .line 765
    .line 766
    :cond_1a
    iput v13, v6, Lvjf;->n:I

    .line 767
    .line 768
    invoke-virtual {v7}, Lvix;->c()V

    .line 769
    .line 770
    .line 771
    const/4 v8, 0x1

    .line 772
    invoke-virtual {v5, v8}, Lvis;->f(Z)V

    .line 773
    .line 774
    .line 775
    if-eqz v1, :cond_1c

    .line 776
    .line 777
    iget-object v3, v6, Lvjf;->c:Landroid/view/TextureView;

    .line 778
    .line 779
    if-eqz v3, :cond_1b

    .line 780
    .line 781
    new-instance v4, Lvjb;

    .line 782
    .line 783
    const/4 v8, 0x0

    .line 784
    invoke-direct {v4, v6, v3, v8}, Lvjb;-><init>(Lvjf;Landroid/view/TextureView;I)V

    .line 785
    .line 786
    .line 787
    goto :goto_6

    .line 788
    :cond_1b
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 789
    .line 790
    const-string v1, "previewDisplayView must be non-null in TPU mode"

    .line 791
    .line 792
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 793
    .line 794
    .line 795
    throw v0

    .line 796
    :cond_1c
    const/4 v4, 0x0

    .line 797
    :goto_6
    if-eqz v1, :cond_1d

    .line 798
    .line 799
    const/4 v8, 0x1

    .line 800
    new-array v3, v8, [J

    .line 801
    .line 802
    const-wide/16 v7, 0x0

    .line 803
    .line 804
    const/16 v16, 0x0

    .line 805
    .line 806
    aput-wide v7, v3, v16

    .line 807
    .line 808
    new-instance v7, Lviz;

    .line 809
    .line 810
    invoke-direct {v7, v6, v3}, Lviz;-><init>(Lvjf;[J)V

    .line 811
    .line 812
    .line 813
    move-object v12, v7

    .line 814
    goto :goto_7

    .line 815
    :cond_1d
    const/4 v12, 0x0

    .line 816
    :goto_7
    if-nez v1, :cond_20

    .line 817
    .line 818
    iget-object v1, v6, Lvjf;->w:Laaqm;

    .line 819
    .line 820
    if-eqz v1, :cond_1e

    .line 821
    .line 822
    invoke-virtual {v1}, Laaqm;->a()V

    .line 823
    .line 824
    .line 825
    :cond_1e
    new-instance v1, Laaqm;

    .line 826
    .line 827
    iget-object v3, v5, Lvis;->e:Lzwl;

    .line 828
    .line 829
    if-nez v3, :cond_1f

    .line 830
    .line 831
    const/4 v3, 0x0

    .line 832
    goto :goto_8

    .line 833
    :cond_1f
    iget-object v3, v3, Lzwl;->c:Ljavax/microedition/khronos/egl/EGLContext;

    .line 834
    .line 835
    :goto_8
    invoke-direct {v1, v3}, Laaqm;-><init>(Ljavax/microedition/khronos/egl/EGLContext;)V

    .line 836
    .line 837
    .line 838
    iput-object v1, v6, Lvjf;->w:Laaqm;

    .line 839
    .line 840
    iget-object v1, v6, Lvjf;->w:Laaqm;

    .line 841
    .line 842
    iget-object v1, v1, Laaqm;->a:Ljava/lang/Object;

    .line 843
    .line 844
    move-object v3, v1

    .line 845
    check-cast v3, Lzwh;

    .line 846
    .line 847
    iget-object v3, v3, Lzwh;->g:Lzwn;

    .line 848
    .line 849
    const/4 v8, 0x1

    .line 850
    iput-boolean v8, v3, Lzwn;->k:Z

    .line 851
    .line 852
    iget-object v3, v5, Lvis;->g:Lzwi;

    .line 853
    .line 854
    check-cast v1, Lzwh;

    .line 855
    .line 856
    iget-object v1, v1, Lzwh;->c:Ljava/util/List;

    .line 857
    .line 858
    monitor-enter v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 859
    :try_start_1
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 860
    .line 861
    .line 862
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 863
    .line 864
    .line 865
    monitor-exit v1

    .line 866
    goto :goto_a

    .line 867
    :goto_9
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 868
    :try_start_2
    throw v0

    .line 869
    :catchall_0
    move-exception v0

    .line 870
    goto :goto_9

    .line 871
    :cond_20
    :goto_a
    iget-object v1, v6, Lvjf;->w:Laaqm;

    .line 872
    .line 873
    iget-object v3, v6, Lvjf;->v:Lcdc;

    .line 874
    .line 875
    iget-object v5, v3, Lcdc;->c:Lcdb;

    .line 876
    .line 877
    sget-object v7, Lcdb;->b:Lcdb;

    .line 878
    .line 879
    if-ne v5, v7, :cond_21

    .line 880
    .line 881
    sget-object v5, Lcdb;->c:Lcdb;

    .line 882
    .line 883
    invoke-virtual {v3, v5}, Lcdc;->d(Lcdb;)V

    .line 884
    .line 885
    .line 886
    :cond_21
    sget-object v5, Lcdb;->d:Lcdb;

    .line 887
    .line 888
    invoke-virtual {v3, v5}, Lcdc;->d(Lcdb;)V

    .line 889
    .line 890
    .line 891
    sget-object v5, Lcdb;->e:Lcdb;

    .line 892
    .line 893
    invoke-virtual {v3, v5}, Lcdc;->d(Lcdb;)V

    .line 894
    .line 895
    .line 896
    iget-object v11, v6, Lvjf;->h:Lvim;

    .line 897
    .line 898
    new-instance v14, Lvjc;

    .line 899
    .line 900
    const/4 v8, 0x0

    .line 901
    invoke-direct {v14, v6, v4, v1, v8}, Lvjc;-><init>(Lvjf;Lamw;Laaqm;I)V

    .line 902
    .line 903
    .line 904
    iget-object v1, v11, Lvim;->d:Landroid/content/Context;

    .line 905
    .line 906
    invoke-static {v1}, Layk;->b(Landroid/content/Context;)Lycb;

    .line 907
    .line 908
    .line 909
    move-result-object v1

    .line 910
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 911
    .line 912
    .line 913
    move-result-object v1

    .line 914
    new-instance v10, Lixb;

    .line 915
    .line 916
    const/4 v15, 0x4

    .line 917
    invoke-direct/range {v10 .. v15}, Lixb;-><init>(Lvim;Lall;ILbmr;I)V

    .line 918
    .line 919
    .line 920
    iget-object v3, v11, Lvim;->c:Ljava/util/concurrent/Executor;

    .line 921
    .line 922
    invoke-virtual {v1, v10, v3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 923
    .line 924
    .line 925
    move-result-object v1

    .line 926
    iput-object v1, v6, Lvjf;->q:Lycb;

    .line 927
    .line 928
    sget-object v1, Lvjf;->a:Lxhg;

    .line 929
    .line 930
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 931
    .line 932
    .line 933
    move-result-object v1

    .line 934
    check-cast v1, Lxhd;

    .line 935
    .line 936
    const-string v3, "com/google/android/libraries/signlanguage/SignLanguageClient"

    .line 937
    .line 938
    const-string v4, "onActivate"

    .line 939
    .line 940
    const/16 v5, 0x122

    .line 941
    .line 942
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 943
    .line 944
    .line 945
    move-result-object v1

    .line 946
    check-cast v1, Lxhd;

    .line 947
    .line 948
    const-string v2, "SignLanguageClient: active w/ camera"

    .line 949
    .line 950
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 951
    .line 952
    .line 953
    :goto_b
    iget-object v1, v0, Lfgp;->l:Lvjf;

    .line 954
    .line 955
    invoke-virtual {v1}, Lvjf;->g()V

    .line 956
    .line 957
    .line 958
    iget-object v1, v0, Lfgp;->k:Lqhw;

    .line 959
    .line 960
    sget-object v2, Lfhh;->a:Lfhh;

    .line 961
    .line 962
    const/4 v8, 0x0

    .line 963
    new-array v3, v8, [Ljava/lang/Object;

    .line 964
    .line 965
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 966
    .line 967
    .line 968
    invoke-virtual {v0}, Lfgp;->B()Z

    .line 969
    .line 970
    .line 971
    move-result v1

    .line 972
    const/4 v8, 0x1

    .line 973
    if-eq v8, v1, :cond_22

    .line 974
    .line 975
    const/4 v1, 0x4

    .line 976
    goto :goto_c

    .line 977
    :cond_22
    const/4 v1, 0x0

    .line 978
    :goto_c
    const v2, 0x7f0b07c1

    .line 979
    .line 980
    .line 981
    invoke-virtual {v9, v2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->findViewById(I)Landroid/view/View;

    .line 982
    .line 983
    .line 984
    move-result-object v2

    .line 985
    iput-object v2, v0, Lfgp;->g:Landroid/view/View;

    .line 986
    .line 987
    if-eqz v2, :cond_23

    .line 988
    .line 989
    invoke-virtual {v2, v1}, Landroid/view/View;->setVisibility(I)V

    .line 990
    .line 991
    .line 992
    iget-object v2, v0, Lfgp;->g:Landroid/view/View;

    .line 993
    .line 994
    new-instance v3, Lfft;

    .line 995
    .line 996
    const/16 v4, 0xb

    .line 997
    .line 998
    invoke-direct {v3, v0, v4}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 999
    .line 1000
    .line 1001
    invoke-virtual {v2, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 1002
    .line 1003
    .line 1004
    :cond_23
    const v2, 0x7f0b01bb

    .line 1005
    .line 1006
    .line 1007
    invoke-virtual {v9, v2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->findViewById(I)Landroid/view/View;

    .line 1008
    .line 1009
    .line 1010
    move-result-object v2

    .line 1011
    iput-object v2, v0, Lfgp;->f:Landroid/view/View;

    .line 1012
    .line 1013
    if-eqz v2, :cond_24

    .line 1014
    .line 1015
    invoke-virtual {v2, v1}, Landroid/view/View;->setVisibility(I)V

    .line 1016
    .line 1017
    .line 1018
    iget-object v1, v0, Lfgp;->f:Landroid/view/View;

    .line 1019
    .line 1020
    new-instance v2, Lfft;

    .line 1021
    .line 1022
    const/16 v3, 0xc

    .line 1023
    .line 1024
    invoke-direct {v2, v0, v3}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 1025
    .line 1026
    .line 1027
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 1028
    .line 1029
    .line 1030
    :cond_24
    const v1, 0x7f0b0784

    .line 1031
    .line 1032
    .line 1033
    invoke-virtual {v9, v1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->findViewById(I)Landroid/view/View;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v1

    .line 1037
    iput-object v1, v0, Lfgp;->h:Landroid/view/View;

    .line 1038
    .line 1039
    if-eqz v1, :cond_25

    .line 1040
    .line 1041
    const/4 v8, 0x0

    .line 1042
    invoke-virtual {v1, v8}, Landroid/view/View;->setVisibility(I)V

    .line 1043
    .line 1044
    .line 1045
    :cond_25
    iget-object v1, v0, Lfgp;->X:Loki;

    .line 1046
    .line 1047
    if-eqz v1, :cond_26

    .line 1048
    .line 1049
    invoke-virtual {v1}, Loki;->dB()Lmrd;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v1

    .line 1053
    iget-object v2, v0, Lfgp;->P:Landroid/view/accessibility/AccessibilityManager$AccessibilityStateChangeListener;

    .line 1054
    .line 1055
    invoke-interface {v1, v2}, Lmrd;->n(Landroid/view/accessibility/AccessibilityManager$AccessibilityStateChangeListener;)V

    .line 1056
    .line 1057
    .line 1058
    iget-object v2, v0, Lfgp;->Q:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 1059
    .line 1060
    invoke-interface {v1, v2}, Lmrd;->o(Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;)V

    .line 1061
    .line 1062
    .line 1063
    :cond_26
    iget-object v1, v0, Lfgp;->B:Lfed;

    .line 1064
    .line 1065
    iget-object v2, v1, Lfed;->b:Landroid/content/Context;

    .line 1066
    .line 1067
    const-class v3, Landroid/hardware/SensorManager;

    .line 1068
    .line 1069
    invoke-virtual {v2, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 1070
    .line 1071
    .line 1072
    move-result-object v2

    .line 1073
    check-cast v2, Landroid/hardware/SensorManager;

    .line 1074
    .line 1075
    if-eqz v2, :cond_27

    .line 1076
    .line 1077
    const/4 v3, 0x5

    .line 1078
    invoke-virtual {v2, v3}, Landroid/hardware/SensorManager;->getDefaultSensor(I)Landroid/hardware/Sensor;

    .line 1079
    .line 1080
    .line 1081
    move-result-object v4

    .line 1082
    if-eqz v4, :cond_27

    .line 1083
    .line 1084
    iget-object v1, v1, Lfed;->c:Landroid/hardware/SensorEventListener;

    .line 1085
    .line 1086
    const v3, 0xf4240

    .line 1087
    .line 1088
    .line 1089
    invoke-virtual {v2, v1, v4, v3}, Landroid/hardware/SensorManager;->registerListener(Landroid/hardware/SensorEventListener;Landroid/hardware/Sensor;I)Z

    .line 1090
    .line 1091
    .line 1092
    :cond_27
    iget-object v1, v0, Lfgp;->an:Landroid/view/OrientationEventListener;

    .line 1093
    .line 1094
    invoke-virtual {v1}, Landroid/view/OrientationEventListener;->canDetectOrientation()Z

    .line 1095
    .line 1096
    .line 1097
    move-result v2

    .line 1098
    if-eqz v2, :cond_28

    .line 1099
    .line 1100
    invoke-virtual {v1}, Landroid/view/OrientationEventListener;->enable()V

    .line 1101
    .line 1102
    .line 1103
    :cond_28
    const/4 v8, 0x1

    .line 1104
    invoke-direct {v0, v8}, Lfgp;->E(Z)V

    .line 1105
    .line 1106
    .line 1107
    iget-object v1, v0, Lfgp;->m:Lffr;

    .line 1108
    .line 1109
    invoke-virtual {v1}, Lojv;->aj()Loki;

    .line 1110
    .line 1111
    .line 1112
    move-result-object v2

    .line 1113
    const/16 v3, -0x2752

    .line 1114
    .line 1115
    const/4 v4, 0x0

    .line 1116
    invoke-static {v3, v4}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v3

    .line 1120
    invoke-virtual {v2, v3}, Loki;->O(Lojj;)V

    .line 1121
    .line 1122
    .line 1123
    iget-object v2, v1, Lffr;->p:Lfgu;

    .line 1124
    .line 1125
    if-eqz v2, :cond_29

    .line 1126
    .line 1127
    iget-object v3, v1, Lffr;->I:Landroid/view/View;

    .line 1128
    .line 1129
    iget-object v4, v1, Lffr;->J:Lqgi;

    .line 1130
    .line 1131
    invoke-virtual {v2, v3, v4}, Lfgu;->c(Landroid/view/View;Lqgi;)V

    .line 1132
    .line 1133
    .line 1134
    :cond_29
    const/4 v8, 0x0

    .line 1135
    iput-boolean v8, v1, Lffr;->w:Z

    .line 1136
    .line 1137
    iget-object v2, v1, Lffr;->e:Lfem;

    .line 1138
    .line 1139
    if-eqz v2, :cond_2a

    .line 1140
    .line 1141
    iput-boolean v8, v2, Lfem;->l:Z

    .line 1142
    .line 1143
    iget-object v3, v2, Lfem;->i:Ljava/lang/Runnable;

    .line 1144
    .line 1145
    invoke-static {v3}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 1146
    .line 1147
    .line 1148
    iget-object v3, v2, Lfem;->a:Lmvx;

    .line 1149
    .line 1150
    invoke-virtual {v3}, Lmvx;->c()V

    .line 1151
    .line 1152
    .line 1153
    iget-object v3, v2, Lfem;->b:Lmvx;

    .line 1154
    .line 1155
    invoke-virtual {v3}, Lmvx;->c()V

    .line 1156
    .line 1157
    .line 1158
    const/4 v8, 0x1

    .line 1159
    iput-boolean v8, v2, Lfem;->k:Z

    .line 1160
    .line 1161
    iget-object v3, v2, Lfem;->c:Lmvx;

    .line 1162
    .line 1163
    invoke-virtual {v3}, Lmvx;->d()V

    .line 1164
    .line 1165
    .line 1166
    iget-object v3, v2, Lfem;->e:Lmvx;

    .line 1167
    .line 1168
    invoke-virtual {v3}, Lmvx;->d()V

    .line 1169
    .line 1170
    .line 1171
    iget-object v3, v2, Lfem;->d:Lmvx;

    .line 1172
    .line 1173
    invoke-virtual {v3}, Lmvx;->d()V

    .line 1174
    .line 1175
    .line 1176
    iget-object v2, v2, Lfem;->f:Lmvx;

    .line 1177
    .line 1178
    invoke-virtual {v2}, Lmvx;->c()V

    .line 1179
    .line 1180
    .line 1181
    invoke-static {}, Lmtq;->C()Z

    .line 1182
    .line 1183
    .line 1184
    move-result v2

    .line 1185
    if-eqz v2, :cond_2a

    .line 1186
    .line 1187
    invoke-static {}, Lmtq;->n()V

    .line 1188
    .line 1189
    .line 1190
    :cond_2a
    iget-object v2, v1, Lffr;->l:Lycb;

    .line 1191
    .line 1192
    const/4 v8, 0x0

    .line 1193
    invoke-interface {v2, v8}, Lycb;->cancel(Z)Z

    .line 1194
    .line 1195
    .line 1196
    iget-object v2, v1, Lffr;->p:Lfgu;

    .line 1197
    .line 1198
    if-eqz v2, :cond_2b

    .line 1199
    .line 1200
    invoke-virtual {v1}, Lojv;->aj()Loki;

    .line 1201
    .line 1202
    .line 1203
    move-result-object v3

    .line 1204
    invoke-virtual {v3}, Loki;->j()Landroid/content/Context;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v3

    .line 1208
    const v4, 0x7f140d42

    .line 1209
    .line 1210
    .line 1211
    invoke-virtual {v3, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 1212
    .line 1213
    .line 1214
    move-result-object v3

    .line 1215
    iput-object v3, v2, Lfgu;->f:Ljava/lang/String;

    .line 1216
    .line 1217
    sget-object v3, Lpvy;->b:Lpvy;

    .line 1218
    .line 1219
    iput-object v3, v2, Lfgu;->e:Lpvy;

    .line 1220
    .line 1221
    iget-object v3, v2, Lfgu;->c:Lkab;

    .line 1222
    .line 1223
    iget-object v4, v2, Lfgu;->f:Ljava/lang/String;

    .line 1224
    .line 1225
    iget-object v5, v2, Lfgu;->e:Lpvy;

    .line 1226
    .line 1227
    invoke-virtual {v3, v4, v5}, Lkab;->e(Ljava/lang/CharSequence;Lpvy;)V

    .line 1228
    .line 1229
    .line 1230
    iget-object v3, v2, Lfgu;->a:Lpvz;

    .line 1231
    .line 1232
    iget-object v4, v2, Lfgu;->h:Lpvv;

    .line 1233
    .line 1234
    sget-object v5, Lqgi;->a:Lqgi;

    .line 1235
    .line 1236
    move-object v6, v3

    .line 1237
    check-cast v6, Lpwo;

    .line 1238
    .line 1239
    const v7, 0x7f0b2a43

    .line 1240
    .line 1241
    .line 1242
    const/4 v8, 0x0

    .line 1243
    invoke-virtual {v6, v8, v5, v7, v4}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 1244
    .line 1245
    .line 1246
    iget-object v5, v2, Lfgu;->d:Lkab;

    .line 1247
    .line 1248
    iget-object v6, v2, Lfgu;->f:Ljava/lang/String;

    .line 1249
    .line 1250
    iget-object v8, v2, Lfgu;->e:Lpvy;

    .line 1251
    .line 1252
    invoke-virtual {v5, v6, v8}, Lkab;->e(Ljava/lang/CharSequence;Lpvy;)V

    .line 1253
    .line 1254
    .line 1255
    sget-object v5, Lqgi;->d:Lqgi;

    .line 1256
    .line 1257
    check-cast v3, Lpwo;

    .line 1258
    .line 1259
    const/4 v8, 0x0

    .line 1260
    invoke-virtual {v3, v8, v5, v7, v4}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 1261
    .line 1262
    .line 1263
    const/4 v8, 0x0

    .line 1264
    invoke-virtual {v2, v8}, Lfgu;->b(Z)V

    .line 1265
    .line 1266
    .line 1267
    :cond_2b
    iget-object v2, v1, Lffr;->L:Lfgt;

    .line 1268
    .line 1269
    const/4 v8, 0x1

    .line 1270
    invoke-virtual {v2, v8}, Lfgt;->b(Z)V

    .line 1271
    .line 1272
    .line 1273
    iget-object v2, v1, Lffr;->N:Lnrb;

    .line 1274
    .line 1275
    if-eqz v2, :cond_2c

    .line 1276
    .line 1277
    invoke-virtual {v2}, Lnrb;->c()V

    .line 1278
    .line 1279
    .line 1280
    const/4 v3, 0x0

    .line 1281
    iput-object v3, v1, Lffr;->N:Lnrb;

    .line 1282
    .line 1283
    const-string v2, "signboard_move_ap_prompt"

    .line 1284
    .line 1285
    const/4 v4, 0x0

    .line 1286
    invoke-static {v2, v4, v8}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 1287
    .line 1288
    .line 1289
    new-instance v2, Lfcw;

    .line 1290
    .line 1291
    const/16 v3, 0x10

    .line 1292
    .line 1293
    invoke-direct {v2, v1, v3}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 1294
    .line 1295
    .line 1296
    const-wide/16 v3, 0x64

    .line 1297
    .line 1298
    invoke-static {v2, v3, v4}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 1299
    .line 1300
    .line 1301
    goto :goto_d

    .line 1302
    :cond_2c
    invoke-virtual {v1}, Lffr;->w()V

    .line 1303
    .line 1304
    .line 1305
    :goto_d
    iget-object v1, v0, Lfgp;->D:Lfeg;

    .line 1306
    .line 1307
    new-instance v2, Lffl;

    .line 1308
    .line 1309
    const/4 v3, 0x5

    .line 1310
    invoke-direct {v2, v0, v3}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 1311
    .line 1312
    .line 1313
    iput-object v2, v1, Lfeg;->a:Ljava/lang/Runnable;

    .line 1314
    .line 1315
    iget-object v0, v0, Lfgp;->ap:Lpgl;

    .line 1316
    .line 1317
    sget-object v1, Lnqi;->a:Lnqi;

    .line 1318
    .line 1319
    invoke-virtual {v0, v1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 1320
    .line 1321
    .line 1322
    :cond_2d
    :goto_e
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1323
    .line 1324
    .line 1325
    return-void

    .line 1326
    :catchall_1
    move-exception v0

    .line 1327
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1328
    .line 1329
    .line 1330
    throw v0
.end method

.method final s()V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lfgp;->T:Z

    .line 2
    .line 3
    if-nez v0, :cond_c

    .line 4
    .line 5
    iget-object v0, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 6
    .line 7
    if-eqz v0, :cond_c

    .line 8
    .line 9
    invoke-virtual {p0}, Lfgp;->v()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lfgp;->as:Lgvf;

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lfgp;->n:Landroid/content/Context;

    .line 17
    .line 18
    iget-object v1, p0, Lfgp;->X:Loki;

    .line 19
    .line 20
    new-instance v2, Lgvf;

    .line 21
    .line 22
    invoke-virtual {v1}, Loki;->E()Lqxf;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    new-instance v3, Lacjv;

    .line 27
    .line 28
    invoke-direct {v3, p0}, Lacjv;-><init>(Lfgp;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {v2, v0, v1, v3}, Lgvf;-><init>(Landroid/content/Context;Lqxf;Lacjv;)V

    .line 32
    .line 33
    .line 34
    iput-object v2, p0, Lfgp;->as:Lgvf;

    .line 35
    .line 36
    move-object v1, v2

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    move-object v1, v0

    .line 39
    :goto_0
    const/4 p0, 0x0

    .line 40
    invoke-virtual {v1, p0}, Lgvf;->e(Z)V

    .line 41
    .line 42
    .line 43
    iget-object p0, v1, Lgvf;->d:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object v0, v1, Lgvf;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast v0, Landroid/content/Context;

    .line 48
    .line 49
    const v2, 0x7f0e06d9

    .line 50
    .line 51
    .line 52
    invoke-interface {p0, v0, v2}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    const/4 p0, 0x1

    .line 57
    invoke-virtual {v4, p0}, Landroid/view/View;->setEnabled(Z)V

    .line 58
    .line 59
    .line 60
    iput-object v4, v1, Lgvf;->c:Ljava/lang/Object;

    .line 61
    .line 62
    const p0, 0x7f0b07ed

    .line 63
    .line 64
    .line 65
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    const p0, 0x7f0b07ee

    .line 70
    .line 71
    .line 72
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    const p0, 0x7f0b07ef

    .line 77
    .line 78
    .line 79
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    const v0, 0x7f0b07e7

    .line 84
    .line 85
    .line 86
    invoke-virtual {v4, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 87
    .line 88
    .line 89
    move-result-object v6

    .line 90
    if-eqz v6, :cond_1

    .line 91
    .line 92
    new-instance v0, Lfdn;

    .line 93
    .line 94
    const/4 v5, 0x4

    .line 95
    invoke-direct/range {v0 .. v5}, Lfdn;-><init>(Lgvf;Landroid/view/View;Landroid/view/View;Landroid/view/View;I)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v6, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 99
    .line 100
    .line 101
    :cond_1
    const v0, 0x7f0b07e8

    .line 102
    .line 103
    .line 104
    invoke-virtual {v4, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 105
    .line 106
    .line 107
    move-result-object v6

    .line 108
    if-eqz v6, :cond_2

    .line 109
    .line 110
    new-instance v0, Lfdn;

    .line 111
    .line 112
    const/4 v5, 0x5

    .line 113
    move-object v3, p0

    .line 114
    invoke-direct/range {v0 .. v5}, Lfdn;-><init>(Lgvf;Landroid/view/View;Landroid/view/View;Landroid/view/View;I)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v6, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 118
    .line 119
    .line 120
    :cond_2
    const p0, 0x7f0b07e4

    .line 121
    .line 122
    .line 123
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    if-eqz p0, :cond_3

    .line 128
    .line 129
    new-instance v0, Lfft;

    .line 130
    .line 131
    const/4 v2, 0x4

    .line 132
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 136
    .line 137
    .line 138
    :cond_3
    const p0, 0x7f0b07eb

    .line 139
    .line 140
    .line 141
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    if-eqz p0, :cond_4

    .line 146
    .line 147
    new-instance v0, Lfft;

    .line 148
    .line 149
    const/4 v2, 0x5

    .line 150
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 154
    .line 155
    .line 156
    :cond_4
    const p0, 0x7f0b07ea

    .line 157
    .line 158
    .line 159
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    if-eqz p0, :cond_5

    .line 164
    .line 165
    new-instance v0, Lfft;

    .line 166
    .line 167
    const/4 v2, 0x6

    .line 168
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 172
    .line 173
    .line 174
    :cond_5
    const p0, 0x7f0b07e3

    .line 175
    .line 176
    .line 177
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    if-eqz p0, :cond_6

    .line 182
    .line 183
    new-instance v0, Lfft;

    .line 184
    .line 185
    const/4 v2, 0x7

    .line 186
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 190
    .line 191
    .line 192
    :cond_6
    const p0, 0x7f0b07e2

    .line 193
    .line 194
    .line 195
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    if-eqz p0, :cond_7

    .line 200
    .line 201
    new-instance v0, Lfft;

    .line 202
    .line 203
    const/16 v2, 0x8

    .line 204
    .line 205
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 209
    .line 210
    .line 211
    :cond_7
    const p0, 0x7f0b07e5

    .line 212
    .line 213
    .line 214
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    if-eqz p0, :cond_8

    .line 219
    .line 220
    new-instance v0, Lfft;

    .line 221
    .line 222
    const/16 v2, 0x9

    .line 223
    .line 224
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 228
    .line 229
    .line 230
    :cond_8
    const p0, 0x7f0b07e6

    .line 231
    .line 232
    .line 233
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    if-eqz p0, :cond_9

    .line 238
    .line 239
    new-instance v0, Lfft;

    .line 240
    .line 241
    const/16 v2, 0xa

    .line 242
    .line 243
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 247
    .line 248
    .line 249
    :cond_9
    const p0, 0x7f0b07e9

    .line 250
    .line 251
    .line 252
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    if-eqz p0, :cond_a

    .line 257
    .line 258
    new-instance v0, Lfft;

    .line 259
    .line 260
    const/4 v2, 0x2

    .line 261
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 265
    .line 266
    .line 267
    :cond_a
    const p0, 0x7f0b07ec

    .line 268
    .line 269
    .line 270
    invoke-virtual {v4, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    if-eqz p0, :cond_b

    .line 275
    .line 276
    new-instance v0, Lfft;

    .line 277
    .line 278
    const/4 v2, 0x3

    .line 279
    invoke-direct {v0, v1, v2}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 283
    .line 284
    .line 285
    :cond_b
    invoke-virtual {v1, v4}, Lgvf;->f(Landroid/view/View;)V

    .line 286
    .line 287
    .line 288
    iget-object p0, v1, Lgvf;->b:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast p0, Lacjv;

    .line 291
    .line 292
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast p0, Lfgp;

    .line 295
    .line 296
    invoke-virtual {p0}, Lfgp;->v()V

    .line 297
    .line 298
    .line 299
    :cond_c
    return-void
.end method

.method public final t(Z)V
    .locals 11

    .line 1
    iget-object v0, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 2
    .line 3
    if-eqz v0, :cond_8

    .line 4
    .line 5
    iget-object v1, p0, Lfgp;->Y:Ldir;

    .line 6
    .line 7
    invoke-virtual {v1}, Ldir;->l()V

    .line 8
    .line 9
    .line 10
    iget v1, p0, Lfgp;->v:I

    .line 11
    .line 12
    int-to-float v1, v1

    .line 13
    iget v2, p0, Lfgp;->t:I

    .line 14
    .line 15
    int-to-float v2, v2

    .line 16
    iget v3, p0, Lfgp;->ak:F

    .line 17
    .line 18
    iget v4, p0, Lfgp;->al:F

    .line 19
    .line 20
    div-float/2addr v1, v2

    .line 21
    const/high16 v2, -0x40800000    # -1.0f

    .line 22
    .line 23
    add-float/2addr v1, v2

    .line 24
    mul-float/2addr v1, v4

    .line 25
    add-float/2addr v3, v1

    .line 26
    iget-object v1, p0, Lfgp;->A:Lcom/google/android/libraries/signlanguage/LandmarksRenderer;

    .line 27
    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    iget-object v1, v1, Lcom/google/android/libraries/signlanguage/LandmarksRenderer;->a:Landroid/graphics/Paint;

    .line 31
    .line 32
    invoke-virtual {v1, v3}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 33
    .line 34
    .line 35
    iget-object v1, p0, Lfgp;->A:Lcom/google/android/libraries/signlanguage/LandmarksRenderer;

    .line 36
    .line 37
    iget v2, p0, Lfgp;->am:F

    .line 38
    .line 39
    add-float/2addr v2, v2

    .line 40
    iput v2, v1, Lcom/google/android/libraries/signlanguage/LandmarksRenderer;->b:F

    .line 41
    .line 42
    iget-object v1, v1, Lcom/google/android/libraries/signlanguage/LandmarksRenderer;->a:Landroid/graphics/Paint;

    .line 43
    .line 44
    new-instance v4, Landroid/graphics/CornerPathEffect;

    .line 45
    .line 46
    invoke-direct {v4, v2}, Landroid/graphics/CornerPathEffect;-><init>(F)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v1, v4}, Landroid/graphics/Paint;->setPathEffect(Landroid/graphics/PathEffect;)Landroid/graphics/PathEffect;

    .line 50
    .line 51
    .line 52
    :cond_0
    iget-object v1, p0, Lfgp;->G:Lfgn;

    .line 53
    .line 54
    if-eqz v1, :cond_1

    .line 55
    .line 56
    iget v2, p0, Lfgp;->ak:F

    .line 57
    .line 58
    add-float/2addr v3, v2

    .line 59
    iget-object v2, v1, Lfgn;->a:Landroid/graphics/Paint;

    .line 60
    .line 61
    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v1}, Lfgn;->invalidateSelf()V

    .line 65
    .line 66
    .line 67
    :cond_1
    const/high16 v1, 0x3f800000    # 1.0f

    .line 68
    .line 69
    const/4 v2, 0x0

    .line 70
    const/4 v3, 0x0

    .line 71
    if-eqz p1, :cond_3

    .line 72
    .line 73
    invoke-virtual {p0}, Lfgp;->z()Z

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    if-nez p1, :cond_3

    .line 78
    .line 79
    iget-object p1, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 80
    .line 81
    const v4, 0x3e4ccccd    # 0.2f

    .line 82
    .line 83
    .line 84
    if-eqz p1, :cond_2

    .line 85
    .line 86
    invoke-virtual {p1, v4}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->c(F)V

    .line 87
    .line 88
    .line 89
    :cond_2
    const/4 v5, 0x2

    .line 90
    new-array v6, v5, [F

    .line 91
    .line 92
    fill-array-data v6, :array_0

    .line 93
    .line 94
    .line 95
    invoke-static {v6}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    const-wide/16 v7, 0xfa

    .line 100
    .line 101
    invoke-virtual {v6, v7, v8}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 102
    .line 103
    .line 104
    new-instance v7, Landroid/view/animation/PathInterpolator;

    .line 105
    .line 106
    const v8, 0x3e2e147b    # 0.17f

    .line 107
    .line 108
    .line 109
    const v9, 0x3f4ccccd    # 0.8f

    .line 110
    .line 111
    .line 112
    invoke-direct {v7, v8, v8, v9, v1}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v6, v7}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 116
    .line 117
    .line 118
    new-instance v7, Lmd;

    .line 119
    .line 120
    const/16 v8, 0x9

    .line 121
    .line 122
    invoke-direct {v7, p1, v8, v2}, Lmd;-><init>(Ljava/lang/Object;I[B)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v6, v7}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 126
    .line 127
    .line 128
    new-array v7, v5, [F

    .line 129
    .line 130
    fill-array-data v7, :array_1

    .line 131
    .line 132
    .line 133
    invoke-static {v7}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 134
    .line 135
    .line 136
    move-result-object v7

    .line 137
    const-wide/16 v8, 0x3e8

    .line 138
    .line 139
    invoke-virtual {v7, v8, v9}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 140
    .line 141
    .line 142
    new-instance v8, Landroid/view/animation/PathInterpolator;

    .line 143
    .line 144
    const/4 v9, 0x0

    .line 145
    const v10, 0x3ecccccd    # 0.4f

    .line 146
    .line 147
    .line 148
    invoke-direct {v8, v4, v9, v10, v1}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v7, v8}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 152
    .line 153
    .line 154
    new-instance v4, Lmd;

    .line 155
    .line 156
    const/16 v8, 0xb

    .line 157
    .line 158
    invoke-direct {v4, p1, v8, v2}, Lmd;-><init>(Ljava/lang/Object;I[B)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v7, v4}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 162
    .line 163
    .line 164
    new-instance v2, Landroid/animation/AnimatorSet;

    .line 165
    .line 166
    invoke-direct {v2}, Landroid/animation/AnimatorSet;-><init>()V

    .line 167
    .line 168
    .line 169
    new-array p1, v5, [Landroid/animation/Animator;

    .line 170
    .line 171
    aput-object v6, p1, v3

    .line 172
    .line 173
    const/4 v4, 0x1

    .line 174
    aput-object v7, p1, v4

    .line 175
    .line 176
    invoke-virtual {v2, p1}, Landroid/animation/AnimatorSet;->playSequentially([Landroid/animation/Animator;)V

    .line 177
    .line 178
    .line 179
    :cond_3
    if-nez v2, :cond_4

    .line 180
    .line 181
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->c(F)V

    .line 182
    .line 183
    .line 184
    :cond_4
    iget-object p1, p0, Lfgp;->X:Loki;

    .line 185
    .line 186
    invoke-virtual {p1}, Loki;->E()Lqxf;

    .line 187
    .line 188
    .line 189
    move-result-object v1

    .line 190
    invoke-static {}, Lqyi;->v()Lqye;

    .line 191
    .line 192
    .line 193
    move-result-object v4

    .line 194
    invoke-virtual {v4, v0}, Lqye;->F(Landroid/view/View;)V

    .line 195
    .line 196
    .line 197
    invoke-virtual {p1}, Loki;->E()Lqxf;

    .line 198
    .line 199
    .line 200
    move-result-object p1

    .line 201
    invoke-interface {p1}, Lqxf;->a()Landroid/view/View;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    invoke-virtual {v4, p1}, Lqye;->e(Landroid/view/View;)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {v4}, Lqye;->R()V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v4}, Lqye;->T()V

    .line 212
    .line 213
    .line 214
    iget p1, p0, Lfgp;->r:I

    .line 215
    .line 216
    invoke-virtual {v4, p1}, Lqye;->K(I)V

    .line 217
    .line 218
    .line 219
    iget p1, p0, Lfgp;->s:I

    .line 220
    .line 221
    invoke-virtual {v4, p1}, Lqye;->L(I)V

    .line 222
    .line 223
    .line 224
    sget-object p1, Lqyf;->a:Lqyf;

    .line 225
    .line 226
    iput-object p1, v4, Lqye;->i:Lqyf;

    .line 227
    .line 228
    iput-object p1, v4, Lqye;->j:Lqyf;

    .line 229
    .line 230
    iput-object v2, v4, Lqye;->c:Landroid/animation/Animator;

    .line 231
    .line 232
    invoke-virtual {v4}, Lqye;->c()Lqyi;

    .line 233
    .line 234
    .line 235
    move-result-object p1

    .line 236
    invoke-interface {v1, p1}, Lqxf;->v(Lqyi;)V

    .line 237
    .line 238
    .line 239
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getParent()Landroid/view/ViewParent;

    .line 240
    .line 241
    .line 242
    move-result-object p1

    .line 243
    instance-of v1, p1, Landroid/view/ViewGroup;

    .line 244
    .line 245
    if-eqz v1, :cond_5

    .line 246
    .line 247
    check-cast p1, Landroid/view/ViewGroup;

    .line 248
    .line 249
    invoke-virtual {p1, v3}, Landroid/view/ViewGroup;->setClipChildren(Z)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {p1, v3}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 253
    .line 254
    .line 255
    :cond_5
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 256
    .line 257
    const/16 v1, 0x1d

    .line 258
    .line 259
    if-lt p1, v1, :cond_8

    .line 260
    .line 261
    invoke-static {}, Ltsh;->w()I

    .line 262
    .line 263
    .line 264
    move-result p1

    .line 265
    invoke-virtual {p0}, Lfgp;->b()I

    .line 266
    .line 267
    .line 268
    move-result v1

    .line 269
    invoke-virtual {p0}, Lfgp;->a()I

    .line 270
    .line 271
    .line 272
    move-result v2

    .line 273
    iget v4, p0, Lfgp;->r:I

    .line 274
    .line 275
    div-int/lit8 v5, v1, 0x2

    .line 276
    .line 277
    add-int/2addr v4, v5

    .line 278
    if-gez v4, :cond_6

    .line 279
    .line 280
    iget p0, p0, Lfgp;->L:I

    .line 281
    .line 282
    sub-int p0, v1, p0

    .line 283
    .line 284
    new-instance p1, Landroid/graphics/Rect;

    .line 285
    .line 286
    invoke-direct {p1, p0, v3, v1, v2}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 287
    .line 288
    .line 289
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setSystemGestureExclusionRects(Ljava/util/List;)V

    .line 294
    .line 295
    .line 296
    goto :goto_0

    .line 297
    :cond_6
    if-le v4, p1, :cond_7

    .line 298
    .line 299
    iget p0, p0, Lfgp;->L:I

    .line 300
    .line 301
    new-instance p1, Landroid/graphics/Rect;

    .line 302
    .line 303
    invoke-direct {p1, v3, v3, p0, v2}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 304
    .line 305
    .line 306
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setSystemGestureExclusionRects(Ljava/util/List;)V

    .line 311
    .line 312
    .line 313
    goto :goto_0

    .line 314
    :cond_7
    sget-object p0, Lxed;->a:Lwyx;

    .line 315
    .line 316
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setSystemGestureExclusionRects(Ljava/util/List;)V

    .line 317
    .line 318
    .line 319
    :cond_8
    :goto_0
    return-void

    .line 320
    nop

    .line 321
    :array_0
    .array-data 4
        0x3e4ccccd    # 0.2f
        0x3f8f5c29    # 1.12f
    .end array-data

    .line 322
    .line 323
    .line 324
    .line 325
    .line 326
    .line 327
    .line 328
    .line 329
    :array_1
    .array-data 4
        0x3f8f5c29    # 1.12f
        0x3f800000    # 1.0f
    .end array-data
.end method

.method public final u()V
    .locals 4

    .line 1
    iget-object v0, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 2
    .line 3
    iget-boolean v1, p0, Lfgp;->T:Z

    .line 4
    .line 5
    if-nez v1, :cond_1

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-boolean v1, p0, Lfgp;->I:Z

    .line 10
    .line 11
    if-nez v1, :cond_1

    .line 12
    .line 13
    iget-object v1, p0, Lfgp;->as:Lgvf;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object v1, v1, Lgvf;->c:Ljava/lang/Object;

    .line 18
    .line 19
    if-nez v1, :cond_1

    .line 20
    .line 21
    :cond_0
    iget-object v1, p0, Lfgp;->N:Ljava/lang/Runnable;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lfgp;->i:Landroid/view/inputmethod/EditorInfo;

    .line 27
    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    sget-object v2, Lfgp;->ai:Lrfe;

    .line 31
    .line 32
    invoke-static {p0}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-virtual {v2, p0}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-nez p0, :cond_1

    .line 41
    .line 42
    sget-object p0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 43
    .line 44
    const-wide/16 v2, 0x4e20

    .line 45
    .line 46
    invoke-virtual {v0, v1, v2, v3}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 47
    .line 48
    .line 49
    :cond_1
    return-void
.end method

.method public final v()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lfgp;->N:Ljava/lang/Runnable;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method final w()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfgp;->X:Loki;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lfgp;->P:Landroid/view/accessibility/AccessibilityManager$AccessibilityStateChangeListener;

    .line 6
    .line 7
    invoke-virtual {v0}, Loki;->dB()Lmrd;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-interface {v0, v1}, Lmrd;->p(Landroid/view/accessibility/AccessibilityManager$AccessibilityStateChangeListener;)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lfgp;->Q:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 15
    .line 16
    invoke-interface {v0, p0}, Lmrd;->q(Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final x()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lfgp;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Lfgp;->O:Ljava/lang/Runnable;

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    invoke-static {v1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lfgp;->f:Landroid/view/View;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object v0, p0, Lfgp;->g:Landroid/view/View;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 25
    .line 26
    .line 27
    :cond_1
    iget-object p0, p0, Lfgp;->h:Landroid/view/View;

    .line 28
    .line 29
    if-eqz p0, :cond_3

    .line 30
    .line 31
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_2
    if-eqz v1, :cond_3

    .line 36
    .line 37
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 38
    .line 39
    .line 40
    :cond_3
    :goto_0
    return-void
.end method

.method public final y()Z
    .locals 0

    .line 1
    invoke-direct {p0}, Lfgp;->G()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final z()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->isShown()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
