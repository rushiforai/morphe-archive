.class public final Lqmd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lqmg;
.implements Lqzl;


# static fields
.field public static final synthetic s:I

.field private static final t:J


# instance fields
.field private A:Lj$/time/Duration;

.field private B:Z

.field private final C:Lqmc;

.field private final D:Lriv;

.field public a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

.field public final b:Landroid/content/Context;

.field public final c:Lqzm;

.field public final d:Lqml;

.field public e:I

.field public f:I

.field public g:I

.field public h:I

.field public i:I

.field public final j:I

.field public k:Z

.field public l:Z

.field public m:Z

.field public final n:Lqmb;

.field public final o:Lqmh;

.field public p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public q:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field public r:I

.field private final u:F

.field private final v:F

.field private final w:F

.field private final x:F

.field private final y:F

.field private z:Lj$/time/Duration;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    invoke-static {}, Landroid/view/ViewConfiguration;->getDoubleTapTimeout()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-long v0, v0

    .line 6
    sput-wide v0, Lqmd;->t:J

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqmb;Lqml;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lski;->i:Lj$/time/Duration;

    .line 5
    .line 6
    iput-object v0, p0, Lqmd;->z:Lj$/time/Duration;

    .line 7
    .line 8
    sget-object v0, Lski;->j:Lj$/time/Duration;

    .line 9
    .line 10
    iput-object v0, p0, Lqmd;->A:Lj$/time/Duration;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Lqmd;->k:Z

    .line 14
    .line 15
    iput-boolean v0, p0, Lqmd;->l:Z

    .line 16
    .line 17
    new-instance v1, Lqmc;

    .line 18
    .line 19
    invoke-direct {v1}, Landroid/os/Handler;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Lqmd;->C:Lqmc;

    .line 23
    .line 24
    iput-object p1, p0, Lqmd;->b:Landroid/content/Context;

    .line 25
    .line 26
    iput-object p2, p0, Lqmd;->n:Lqmb;

    .line 27
    .line 28
    iput-object p3, p0, Lqmd;->d:Lqml;

    .line 29
    .line 30
    new-instance p2, Lqmh;

    .line 31
    .line 32
    invoke-direct {p2, p1, p0}, Lqmh;-><init>(Landroid/content/Context;Lqmg;)V

    .line 33
    .line 34
    .line 35
    iput-object p2, p0, Lqmd;->o:Lqmh;

    .line 36
    .line 37
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    iput-object p2, p0, Lqmd;->c:Lqzm;

    .line 42
    .line 43
    const p3, 0x7f140960

    .line 44
    .line 45
    .line 46
    invoke-virtual {p2, p3, v0}, Lcgm;->x(IZ)Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    iput-boolean v2, p0, Lqmd;->B:Z

    .line 51
    .line 52
    const v2, 0x7f140942

    .line 53
    .line 54
    .line 55
    invoke-virtual {p2, v2, v0}, Lcgm;->x(IZ)Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    iput-boolean v0, p0, Lqmd;->m:Z

    .line 60
    .line 61
    new-instance v0, Lqma;

    .line 62
    .line 63
    invoke-direct {v0, p0}, Lqma;-><init>(Lqmd;)V

    .line 64
    .line 65
    .line 66
    iput-object v0, p0, Lqmd;->D:Lriv;

    .line 67
    .line 68
    sget-object v3, Lnqi;->b:Lnqi;

    .line 69
    .line 70
    invoke-virtual {v0, v3}, Lriv;->d(Ljava/util/concurrent/Executor;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    iget v3, v0, Landroid/util/DisplayMetrics;->ydpi:F

    .line 82
    .line 83
    iget v0, v0, Landroid/util/DisplayMetrics;->xdpi:F

    .line 84
    .line 85
    add-float/2addr v3, v0

    .line 86
    const/high16 v0, 0x40000000    # 2.0f

    .line 87
    .line 88
    div-float/2addr v3, v0

    .line 89
    float-to-int v0, v3

    .line 90
    int-to-float v0, v0

    .line 91
    const v3, 0x3e99999a    # 0.3f

    .line 92
    .line 93
    .line 94
    mul-float/2addr v0, v3

    .line 95
    float-to-int v0, v0

    .line 96
    iput v0, p0, Lqmd;->j:I

    .line 97
    .line 98
    iput-object p0, v1, Lqmc;->a:Lqmd;

    .line 99
    .line 100
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    const v0, 0x7f0708d9

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    iput v0, p0, Lqmd;->u:F

    .line 112
    .line 113
    const v0, 0x7f0708da

    .line 114
    .line 115
    .line 116
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    iput v0, p0, Lqmd;->v:F

    .line 121
    .line 122
    const v0, 0x7f0708dd

    .line 123
    .line 124
    .line 125
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    iput v0, p0, Lqmd;->w:F

    .line 130
    .line 131
    const v0, 0x7f0708db

    .line 132
    .line 133
    .line 134
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    iput v0, p0, Lqmd;->x:F

    .line 139
    .line 140
    const v0, 0x7f0708dc

    .line 141
    .line 142
    .line 143
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 144
    .line 145
    .line 146
    move-result p1

    .line 147
    iput p1, p0, Lqmd;->y:F

    .line 148
    .line 149
    invoke-virtual {p0}, Lqmd;->n()V

    .line 150
    .line 151
    .line 152
    invoke-virtual {p0}, Lqmd;->m()V

    .line 153
    .line 154
    .line 155
    const p1, 0x7f1409b6

    .line 156
    .line 157
    .line 158
    const v0, 0x7f1409fe

    .line 159
    .line 160
    .line 161
    filled-new-array {p1, v0, p3, v2}, [I

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    invoke-virtual {p2, p0, p1}, Lqzm;->ab(Lqzl;[I)V

    .line 166
    .line 167
    .line 168
    return-void
.end method

.method private static s(Lqmf;Landroid/view/MotionEvent;I)V
    .locals 13

    .line 1
    const-string v0, "TouchActionBundle.handleActionUp"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0, p1}, Lqmf;->x(Landroid/view/MotionEvent;)V

    .line 7
    .line 8
    .line 9
    iget v0, p0, Lqmf;->b:I

    .line 10
    .line 11
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-ltz v0, :cond_8

    .line 16
    .line 17
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    iput v1, p0, Lqmf;->e:F

    .line 22
    .line 23
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getY(I)F

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    iput v1, p0, Lqmf;->f:F

    .line 28
    .line 29
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPressure(I)F

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    iput v1, p0, Lqmf;->g:F

    .line 34
    .line 35
    iget-object v1, p0, Lqmf;->w:Ljava/util/ArrayList;

    .line 36
    .line 37
    if-eqz v1, :cond_0

    .line 38
    .line 39
    iget-wide v2, p0, Lqmf;->x:J

    .line 40
    .line 41
    invoke-static {p1, v0, v2, v3}, Lqgm;->a(Landroid/view/MotionEvent;IJ)Lqgm;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    invoke-virtual {v1, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    :cond_0
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    if-eqz v1, :cond_8

    .line 53
    .line 54
    sget-object v2, Lqmf;->a:Lomh;

    .line 55
    .line 56
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    check-cast v2, Ljava/lang/Boolean;

    .line 61
    .line 62
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-eqz v2, :cond_1

    .line 67
    .line 68
    invoke-virtual {p0}, Lqmf;->j()Lqdz;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    sget-object v3, Lqdz;->b:Lqdz;

    .line 73
    .line 74
    if-ne v2, v3, :cond_1

    .line 75
    .line 76
    iget-object v2, p0, Lqmf;->j:Lqdz;

    .line 77
    .line 78
    if-eq v2, v3, :cond_1

    .line 79
    .line 80
    iget-wide v2, p0, Lqmf;->y:J

    .line 81
    .line 82
    const-wide/16 v4, 0x0

    .line 83
    .line 84
    cmp-long v2, v2, v4

    .line 85
    .line 86
    if-ltz v2, :cond_1

    .line 87
    .line 88
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 89
    .line 90
    .line 91
    move-result-wide v2

    .line 92
    iget-wide v4, p0, Lqmf;->y:J

    .line 93
    .line 94
    cmp-long v2, v2, v4

    .line 95
    .line 96
    if-ltz v2, :cond_1

    .line 97
    .line 98
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 99
    .line 100
    .line 101
    move-result-wide v2

    .line 102
    iget-wide v4, p0, Lqmf;->y:J

    .line 103
    .line 104
    sub-long/2addr v2, v4

    .line 105
    invoke-virtual {p0, v1}, Lqmf;->f(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)J

    .line 106
    .line 107
    .line 108
    move-result-wide v4

    .line 109
    cmp-long v2, v2, v4

    .line 110
    .line 111
    if-gez v2, :cond_1

    .line 112
    .line 113
    invoke-virtual {p0}, Lqmf;->m()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    iput-object v2, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 118
    .line 119
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 120
    .line 121
    .line 122
    move-result-wide v2

    .line 123
    invoke-virtual {p0, v2, v3}, Lqmf;->u(J)V

    .line 124
    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_1
    invoke-virtual {p0, p1, v1, v0, p2}, Lqmf;->I(Landroid/view/MotionEvent;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;II)Z

    .line 128
    .line 129
    .line 130
    move-result v2

    .line 131
    if-nez v2, :cond_8

    .line 132
    .line 133
    :goto_0
    invoke-virtual {p0}, Lqmf;->j()Lqdz;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    if-ne v0, p2, :cond_2

    .line 138
    .line 139
    iget p2, p0, Lqmf;->e:F

    .line 140
    .line 141
    iget v0, p0, Lqmf;->f:F

    .line 142
    .line 143
    invoke-virtual {p0, p2, v0, v2}, Lqmf;->i(FFLqdz;)Lqdz;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    :cond_2
    invoke-virtual {p0, v2}, Lqmf;->k(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    const/4 p2, 0x0

    .line 152
    const/4 v0, 0x1

    .line 153
    if-eqz v4, :cond_3

    .line 154
    .line 155
    iget-object v3, v4, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 156
    .line 157
    sget-object v5, Lqdz;->a:Lqdz;

    .line 158
    .line 159
    if-ne v3, v5, :cond_3

    .line 160
    .line 161
    iget-boolean v3, p0, Lqmf;->l:Z

    .line 162
    .line 163
    if-nez v3, :cond_3

    .line 164
    .line 165
    move v9, p2

    .line 166
    goto :goto_1

    .line 167
    :cond_3
    move v9, v0

    .line 168
    :goto_1
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 169
    .line 170
    .line 171
    move-result-object v5

    .line 172
    invoke-virtual {p0}, Lqmf;->g()J

    .line 173
    .line 174
    .line 175
    move-result-wide v6

    .line 176
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 177
    .line 178
    .line 179
    move-result-wide v10

    .line 180
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 181
    .line 182
    .line 183
    move-result v12

    .line 184
    const/4 v8, 0x0

    .line 185
    move-object v3, p0

    .line 186
    invoke-virtual/range {v3 .. v12}, Lqmf;->w(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZJI)V

    .line 187
    .line 188
    .line 189
    iget-object p0, v3, Lqmf;->j:Lqdz;

    .line 190
    .line 191
    const/4 v4, 0x0

    .line 192
    if-eqz p0, :cond_6

    .line 193
    .line 194
    sget-object v5, Lqme;->a:[Lqdz;

    .line 195
    .line 196
    sget-object v6, Lqme;->b:[Z

    .line 197
    .line 198
    const-string v7, "SLIDE_DOWN"

    .line 199
    .line 200
    invoke-static {p0, v5, v6, p2, v7}, Lqua;->f(Lqdz;[Lqdz;[ZILjava/lang/String;)Z

    .line 201
    .line 202
    .line 203
    move-result v5

    .line 204
    if-eqz v5, :cond_4

    .line 205
    .line 206
    iget-object p0, v3, Lqmf;->G:Lqlw;

    .line 207
    .line 208
    if-eqz p0, :cond_6

    .line 209
    .line 210
    invoke-virtual {p0}, Lqlw;->a()V

    .line 211
    .line 212
    .line 213
    iput-object v4, v3, Lqmf;->G:Lqlw;

    .line 214
    .line 215
    goto :goto_2

    .line 216
    :cond_4
    sget-object v5, Lqme;->a:[Lqdz;

    .line 217
    .line 218
    const-string v7, "PRESS"

    .line 219
    .line 220
    invoke-static {p0, v5, v6, v0, v7}, Lqua;->f(Lqdz;[Lqdz;[ZILjava/lang/String;)Z

    .line 221
    .line 222
    .line 223
    move-result v5

    .line 224
    if-eqz v5, :cond_5

    .line 225
    .line 226
    iget-object p0, v3, Lqmf;->s:Lqmg;

    .line 227
    .line 228
    iget-object v5, v3, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 229
    .line 230
    iget v6, v3, Lqmf;->k:I

    .line 231
    .line 232
    move-object v7, p0

    .line 233
    check-cast v7, Lqmd;

    .line 234
    .line 235
    invoke-direct {v7}, Lqmd;->t()V

    .line 236
    .line 237
    .line 238
    if-eqz v5, :cond_6

    .line 239
    .line 240
    move-object v7, p0

    .line 241
    check-cast v7, Lqmd;

    .line 242
    .line 243
    iget-object v7, v7, Lqmd;->C:Lqmc;

    .line 244
    .line 245
    invoke-virtual {v7, v0}, Lqmc;->obtainMessage(I)Landroid/os/Message;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    sget-wide v8, Lqmd;->t:J

    .line 250
    .line 251
    invoke-virtual {v7, v0, v8, v9}, Lqmc;->sendMessageDelayed(Landroid/os/Message;J)Z

    .line 252
    .line 253
    .line 254
    move-object v0, p0

    .line 255
    check-cast v0, Lqmd;

    .line 256
    .line 257
    iput-object v5, v0, Lqmd;->q:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 258
    .line 259
    check-cast p0, Lqmd;

    .line 260
    .line 261
    iput v6, p0, Lqmd;->r:I

    .line 262
    .line 263
    goto :goto_2

    .line 264
    :cond_5
    sget-object v0, Lqme;->a:[Lqdz;

    .line 265
    .line 266
    const-string v5, "DOUBLE_TAP"

    .line 267
    .line 268
    const/4 v7, 0x2

    .line 269
    invoke-static {p0, v0, v6, v7, v5}, Lqua;->f(Lqdz;[Lqdz;[ZILjava/lang/String;)Z

    .line 270
    .line 271
    .line 272
    move-result p0

    .line 273
    if-eqz p0, :cond_6

    .line 274
    .line 275
    iget-object p0, v3, Lqmf;->s:Lqmg;

    .line 276
    .line 277
    iget-object v0, v3, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 278
    .line 279
    move-object v5, p0

    .line 280
    check-cast v5, Lqmd;

    .line 281
    .line 282
    iget-object v5, v5, Lqmd;->q:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 283
    .line 284
    if-eqz v5, :cond_6

    .line 285
    .line 286
    if-ne v0, v5, :cond_6

    .line 287
    .line 288
    check-cast p0, Lqmd;

    .line 289
    .line 290
    invoke-direct {p0}, Lqmd;->t()V

    .line 291
    .line 292
    .line 293
    :cond_6
    :goto_2
    iget-object p0, v3, Lqmf;->D:Lycb;

    .line 294
    .line 295
    invoke-interface {p0}, Lycb;->isDone()Z

    .line 296
    .line 297
    .line 298
    move-result p0

    .line 299
    if-nez p0, :cond_7

    .line 300
    .line 301
    iget-object p0, v3, Lqmf;->D:Lycb;

    .line 302
    .line 303
    invoke-interface {p0, p2}, Lycb;->cancel(Z)Z

    .line 304
    .line 305
    .line 306
    iget-object p0, v3, Lqmf;->E:Ljava/lang/Runnable;

    .line 307
    .line 308
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 309
    .line 310
    .line 311
    goto :goto_3

    .line 312
    :cond_7
    invoke-virtual {v3, v1, v2}, Lqmf;->y(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;Lqdz;)V

    .line 313
    .line 314
    .line 315
    :goto_3
    iput-object v4, v3, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 316
    .line 317
    iput-boolean p2, v3, Lqmf;->p:Z

    .line 318
    .line 319
    iput-boolean p2, v3, Lqmf;->q:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 320
    .line 321
    goto :goto_4

    .line 322
    :cond_8
    move-object v3, p0

    .line 323
    :goto_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 324
    .line 325
    .line 326
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 327
    .line 328
    .line 329
    move-result-wide v0

    .line 330
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 331
    .line 332
    .line 333
    move-result p0

    .line 334
    invoke-virtual {v3, v0, v1, p0}, Lqmf;->C(JI)V

    .line 335
    .line 336
    .line 337
    return-void

    .line 338
    :catchall_0
    move-exception v0

    .line 339
    move-object p0, v0

    .line 340
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 341
    .line 342
    .line 343
    throw p0
.end method

.method private final t()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqmd;->C:Lqmc;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Lqmc;->removeMessages(I)V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Lqmd;->q:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput v0, p0, Lqmd;->r:I

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lqmd;->d:Lqml;

    .line 2
    .line 3
    invoke-interface {p0}, Lqml;->dB()Lmrd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c(Landroid/view/MotionEvent;Z)Lqmf;
    .locals 9

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget-object v2, p0, Lqmd;->o:Lqmh;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v2}, Lqmh;->d()V

    .line 14
    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    iget-object v1, v2, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 18
    .line 19
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_3

    .line 28
    .line 29
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Lqmf;

    .line 34
    .line 35
    invoke-virtual {v2}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    if-eqz v3, :cond_1

    .line 40
    .line 41
    iget-boolean v3, v3, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    .line 42
    .line 43
    if-nez v3, :cond_1

    .line 44
    .line 45
    invoke-static {v2, p1, v0}, Lqmd;->s(Lqmf;Landroid/view/MotionEvent;I)V

    .line 46
    .line 47
    .line 48
    :cond_1
    iget-object v2, p0, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 49
    .line 50
    if-nez v2, :cond_2

    .line 51
    .line 52
    const/4 p0, 0x0

    .line 53
    goto :goto_2

    .line 54
    :cond_2
    goto :goto_0

    .line 55
    :cond_3
    :goto_1
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 56
    .line 57
    invoke-virtual {p0, p1, v0}, Lqmh;->b(Landroid/view/MotionEvent;I)Lqmf;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    const-string p0, "TouchActionBundle.handleActionDown"

    .line 62
    .line 63
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    :try_start_0
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    iput p0, v1, Lqmf;->e:F

    .line 71
    .line 72
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getY(I)F

    .line 73
    .line 74
    .line 75
    move-result p0

    .line 76
    iput p0, v1, Lqmf;->f:F

    .line 77
    .line 78
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPressure(I)F

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    iput p0, v1, Lqmf;->g:F

    .line 83
    .line 84
    invoke-virtual {v1, p1, v0}, Lqmf;->H(Landroid/view/MotionEvent;I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v1}, Lqmf;->m()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    iget-object p0, v1, Lqmf;->s:Lqmg;

    .line 92
    .line 93
    invoke-interface {p0}, Lqmg;->r()Z

    .line 94
    .line 95
    .line 96
    move-result v3

    .line 97
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 98
    .line 99
    .line 100
    move-result-wide v6

    .line 101
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 102
    .line 103
    .line 104
    move-result v8

    .line 105
    const/4 v4, 0x0

    .line 106
    move v5, p2

    .line 107
    invoke-virtual/range {v1 .. v8}, Lqmf;->o(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;ZZZJI)V

    .line 108
    .line 109
    .line 110
    iget-object p1, v1, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 111
    .line 112
    move-object p2, p0

    .line 113
    check-cast p2, Lqmd;

    .line 114
    .line 115
    iget-object p2, p2, Lqmd;->q:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 116
    .line 117
    if-eqz p2, :cond_4

    .line 118
    .line 119
    if-eq p1, p2, :cond_4

    .line 120
    .line 121
    check-cast p0, Lqmd;

    .line 122
    .line 123
    invoke-direct {p0}, Lqmd;->t()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 124
    .line 125
    .line 126
    :cond_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 127
    .line 128
    .line 129
    move-object p0, v1

    .line 130
    :goto_2
    return-object p0

    .line 131
    :catchall_0
    move-exception v0

    .line 132
    move-object p0, v0

    .line 133
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 134
    .line 135
    .line 136
    throw p0
.end method

.method public final close()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 3
    .line 4
    iget-object v1, p0, Lqmd;->C:Lqmc;

    .line 5
    .line 6
    iput-object v0, v1, Lqmc;->a:Lqmd;

    .line 7
    .line 8
    const v0, 0x7f140960

    .line 9
    .line 10
    .line 11
    const v1, 0x7f140942

    .line 12
    .line 13
    .line 14
    const v2, 0x7f1409b6

    .line 15
    .line 16
    .line 17
    const v3, 0x7f1409fe

    .line 18
    .line 19
    .line 20
    filled-new-array {v2, v3, v0, v1}, [I

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iget-object v1, p0, Lqmd;->c:Lqzm;

    .line 25
    .line 26
    invoke-virtual {v1, p0, v0}, Lqzm;->aj(Lqzl;[I)V

    .line 27
    .line 28
    .line 29
    iget-object p0, p0, Lqmd;->D:Lriv;

    .line 30
    .line 31
    invoke-virtual {p0}, Lriv;->f()V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final d()Lqxf;
    .locals 0

    .line 1
    iget-object p0, p0, Lqmd;->d:Lqml;

    .line 2
    .line 3
    invoke-interface {p0}, Lqml;->l()Lqxf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final e()Lj$/time/Duration;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lqmd;->a()Lmrd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Lmrd;->v()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lqmd;->a()Lmrd;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-interface {v0}, Lmrd;->w()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    iget-object p0, p0, Lqmd;->A:Lj$/time/Duration;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object p0, p0, Lqmd;->z:Lj$/time/Duration;

    .line 25
    .line 26
    :goto_0
    return-object p0
.end method

.method public final f(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqmd;->n:Lqmb;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p13}, Lqmb;->h(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g()V
    .locals 0

    .line 1
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqmh;->d()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final gp(Lqzm;Ljava/lang/String;)V
    .locals 2

    .line 1
    const v0, 0x7f1409fe

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p2, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lqmd;->n()V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const v0, 0x7f1409b6

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1, p2, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    invoke-virtual {p0}, Lqmd;->m()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    const v0, 0x7f140960

    .line 28
    .line 29
    .line 30
    invoke-virtual {p1, p2, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    const/4 v1, 0x0

    .line 35
    if-eqz v0, :cond_2

    .line 36
    .line 37
    invoke-virtual {p1, p2, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    iput-boolean p1, p0, Lqmd;->B:Z

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_2
    const v0, 0x7f140942

    .line 45
    .line 46
    .line 47
    invoke-virtual {p1, p2, v0}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_3

    .line 52
    .line 53
    invoke-virtual {p1, p2, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    iput-boolean p1, p0, Lqmd;->m:Z

    .line 58
    .line 59
    :cond_3
    :goto_0
    return-void
.end method

.method public final h(Landroid/view/MotionEvent;)V
    .locals 10

    .line 1
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 2
    .line 3
    iget-object p0, p0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_d

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lqmf;

    .line 20
    .line 21
    const-string v1, "TouchActionBundle.handleActionMove"

    .line 22
    .line 23
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    :try_start_0
    invoke-virtual {v0, p1}, Lqmf;->x(Landroid/view/MotionEvent;)V

    .line 27
    .line 28
    .line 29
    iget v1, v0, Lqmf;->b:I

    .line 30
    .line 31
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-ltz v1, :cond_c

    .line 36
    .line 37
    iget-object v2, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 38
    .line 39
    invoke-virtual {v0, p1, v1}, Lqmf;->v(Landroid/view/MotionEvent;I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0}, Lqmf;->O()Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    if-eqz v3, :cond_c

    .line 47
    .line 48
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getX(I)F

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    iput v3, v0, Lqmf;->e:F

    .line 53
    .line 54
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getY(I)F

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    iput v3, v0, Lqmf;->f:F

    .line 59
    .line 60
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getPressure(I)F

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    iput v3, v0, Lqmf;->g:F

    .line 65
    .line 66
    iget-object v3, v0, Lqmf;->w:Ljava/util/ArrayList;

    .line 67
    .line 68
    if-eqz v3, :cond_0

    .line 69
    .line 70
    iget-wide v4, v0, Lqmf;->x:J

    .line 71
    .line 72
    invoke-static {p1, v1, v4, v5}, Lqgm;->a(Landroid/view/MotionEvent;IJ)Lqgm;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    invoke-virtual {v3, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    :cond_0
    iget-object v3, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 80
    .line 81
    const/4 v8, 0x0

    .line 82
    if-ne v3, v2, :cond_1

    .line 83
    .line 84
    iget-object v2, v0, Lqmf;->r:Lqwg;

    .line 85
    .line 86
    if-eqz v2, :cond_1

    .line 87
    .line 88
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getX(I)F

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getY(I)F

    .line 93
    .line 94
    .line 95
    move-result v4

    .line 96
    invoke-virtual {v2, v3, v4, v8}, Lqwg;->c(FFZ)Z

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    if-nez v2, :cond_c

    .line 101
    .line 102
    :cond_1
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getX(I)F

    .line 103
    .line 104
    .line 105
    move-result v2

    .line 106
    float-to-int v2, v2

    .line 107
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getY(I)F

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    float-to-int v1, v1

    .line 112
    invoke-virtual {v0}, Lqmf;->j()Lqdz;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    int-to-float v1, v1

    .line 117
    int-to-float v2, v2

    .line 118
    invoke-virtual {v0, v2, v1, v3}, Lqmf;->i(FFLqdz;)Lqdz;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    invoke-virtual {v0, v1}, Lqmf;->k(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    iget-object v9, v0, Lqmf;->s:Lqmg;

    .line 127
    .line 128
    invoke-interface {v9}, Lqmg;->r()Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 133
    .line 134
    .line 135
    move-result-wide v5

    .line 136
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 137
    .line 138
    .line 139
    move-result v7

    .line 140
    const/4 v3, 0x1

    .line 141
    const/4 v4, 0x0

    .line 142
    invoke-virtual/range {v0 .. v7}, Lqmf;->o(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;ZZZJI)V

    .line 143
    .line 144
    .line 145
    iget-object v1, v0, Lqmf;->F:Lqlp;

    .line 146
    .line 147
    iget-boolean v2, v1, Lqlp;->c:Z

    .line 148
    .line 149
    if-eqz v2, :cond_9

    .line 150
    .line 151
    iget-boolean v2, v1, Lqlp;->d:Z

    .line 152
    .line 153
    const/4 v3, 0x1

    .line 154
    if-nez v2, :cond_2

    .line 155
    .line 156
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 157
    .line 158
    .line 159
    move-result v2

    .line 160
    iput v2, v1, Lqlp;->g:F

    .line 161
    .line 162
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 163
    .line 164
    .line 165
    move-result-wide v4

    .line 166
    iput-wide v4, v1, Lqlp;->h:J

    .line 167
    .line 168
    iput-boolean v3, v1, Lqlp;->d:Z

    .line 169
    .line 170
    goto :goto_2

    .line 171
    :cond_2
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 172
    .line 173
    .line 174
    move-result-wide v4

    .line 175
    iget-wide v6, v1, Lqlp;->h:J

    .line 176
    .line 177
    sub-long/2addr v4, v6

    .line 178
    iget v2, v1, Lqlp;->b:F

    .line 179
    .line 180
    long-to-float v4, v4

    .line 181
    cmpl-float v2, v4, v2

    .line 182
    .line 183
    if-lez v2, :cond_3

    .line 184
    .line 185
    iput-boolean v8, v1, Lqlp;->c:Z

    .line 186
    .line 187
    goto :goto_2

    .line 188
    :cond_3
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 189
    .line 190
    .line 191
    move-result v2

    .line 192
    iget v4, v1, Lqlp;->g:F

    .line 193
    .line 194
    sub-float/2addr v2, v4

    .line 195
    iget v4, v1, Lqlp;->f:I

    .line 196
    .line 197
    if-nez v4, :cond_5

    .line 198
    .line 199
    iget v4, v1, Lqlp;->a:F

    .line 200
    .line 201
    neg-float v5, v4

    .line 202
    cmpg-float v5, v2, v5

    .line 203
    .line 204
    if-gez v5, :cond_4

    .line 205
    .line 206
    iput-boolean v3, v1, Lqlp;->e:Z

    .line 207
    .line 208
    iput v3, v1, Lqlp;->f:I

    .line 209
    .line 210
    goto :goto_2

    .line 211
    :cond_4
    cmpl-float v2, v2, v4

    .line 212
    .line 213
    if-lez v2, :cond_9

    .line 214
    .line 215
    iput-boolean v3, v1, Lqlp;->e:Z

    .line 216
    .line 217
    const/4 v2, 0x2

    .line 218
    iput v2, v1, Lqlp;->f:I

    .line 219
    .line 220
    goto :goto_2

    .line 221
    :cond_5
    if-ne v4, v3, :cond_6

    .line 222
    .line 223
    iget v4, v1, Lqlp;->a:F

    .line 224
    .line 225
    neg-float v5, v4

    .line 226
    cmpg-float v5, v2, v5

    .line 227
    .line 228
    if-ltz v5, :cond_7

    .line 229
    .line 230
    cmpl-float v2, v2, v4

    .line 231
    .line 232
    if-lez v2, :cond_9

    .line 233
    .line 234
    goto :goto_1

    .line 235
    :cond_6
    iget v4, v1, Lqlp;->a:F

    .line 236
    .line 237
    cmpl-float v5, v2, v4

    .line 238
    .line 239
    if-lez v5, :cond_8

    .line 240
    .line 241
    :cond_7
    iput-boolean v3, v1, Lqlp;->e:Z

    .line 242
    .line 243
    goto :goto_2

    .line 244
    :cond_8
    neg-float v3, v4

    .line 245
    cmpg-float v2, v2, v3

    .line 246
    .line 247
    if-gez v2, :cond_9

    .line 248
    .line 249
    :goto_1
    iput-boolean v8, v1, Lqlp;->c:Z

    .line 250
    .line 251
    :cond_9
    :goto_2
    iget-boolean v2, v1, Lqlp;->c:Z

    .line 252
    .line 253
    if-eqz v2, :cond_c

    .line 254
    .line 255
    iget-boolean v2, v1, Lqlp;->e:Z

    .line 256
    .line 257
    if-eqz v2, :cond_c

    .line 258
    .line 259
    invoke-virtual {v0}, Lqmf;->e()I

    .line 260
    .line 261
    .line 262
    move-result v2

    .line 263
    move-object v3, v9

    .line 264
    check-cast v3, Lqmd;

    .line 265
    .line 266
    iget-boolean v3, v3, Lqmd;->k:Z

    .line 267
    .line 268
    if-eqz v3, :cond_a

    .line 269
    .line 270
    const/16 v3, 0x3e

    .line 271
    .line 272
    if-ne v2, v3, :cond_a

    .line 273
    .line 274
    iget-object v2, v0, Lqmf;->C:Lycb;

    .line 275
    .line 276
    invoke-interface {v2}, Lycb;->isDone()Z

    .line 277
    .line 278
    .line 279
    move-result v2

    .line 280
    if-nez v2, :cond_a

    .line 281
    .line 282
    invoke-virtual {v0}, Lqmf;->p()V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v0}, Lqmf;->A()V

    .line 286
    .line 287
    .line 288
    :cond_a
    invoke-virtual {v0}, Lqmf;->e()I

    .line 289
    .line 290
    .line 291
    move-result v2

    .line 292
    check-cast v9, Lqmd;

    .line 293
    .line 294
    iget-boolean v3, v9, Lqmd;->l:Z

    .line 295
    .line 296
    if-eqz v3, :cond_b

    .line 297
    .line 298
    const/16 v3, 0x43

    .line 299
    .line 300
    if-ne v2, v3, :cond_b

    .line 301
    .line 302
    iget-object v2, v0, Lqmf;->A:Lycb;

    .line 303
    .line 304
    invoke-interface {v2}, Lycb;->isDone()Z

    .line 305
    .line 306
    .line 307
    move-result v2

    .line 308
    if-nez v2, :cond_b

    .line 309
    .line 310
    invoke-virtual {v0}, Lqmf;->q()V

    .line 311
    .line 312
    .line 313
    invoke-virtual {v0}, Lqmf;->B()V

    .line 314
    .line 315
    .line 316
    :cond_b
    iget-boolean v0, v1, Lqlp;->c:Z

    .line 317
    .line 318
    if-eqz v0, :cond_c

    .line 319
    .line 320
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 321
    .line 322
    .line 323
    move-result v0

    .line 324
    iput v0, v1, Lqlp;->g:F

    .line 325
    .line 326
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 327
    .line 328
    .line 329
    move-result-wide v2

    .line 330
    iput-wide v2, v1, Lqlp;->h:J

    .line 331
    .line 332
    iput-boolean v8, v1, Lqlp;->e:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 333
    .line 334
    :cond_c
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 335
    .line 336
    .line 337
    goto/16 :goto_0

    .line 338
    .line 339
    :catchall_0
    move-exception v0

    .line 340
    move-object p0, v0

    .line 341
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 342
    .line 343
    .line 344
    throw p0

    .line 345
    :cond_d
    return-void
.end method

.method public final i(Landroid/view/MotionEvent;)V
    .locals 5

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 14
    .line 15
    invoke-virtual {p0, v2}, Lqmh;->a(I)Lqmf;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    if-eqz v2, :cond_1

    .line 20
    .line 21
    invoke-virtual {v2, p1, v0}, Lqmf;->Q(Landroid/view/MotionEvent;I)Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-eqz v3, :cond_0

    .line 26
    .line 27
    invoke-static {v2, p1, v0}, Lqmd;->s(Lqmf;Landroid/view/MotionEvent;I)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 32
    .line 33
    .line 34
    move-result-wide v3

    .line 35
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    invoke-virtual {v2, v3, v4, p1}, Lqmf;->C(JI)V

    .line 40
    .line 41
    .line 42
    :cond_1
    :goto_0
    const/4 p1, 0x1

    .line 43
    if-ne v1, p1, :cond_2

    .line 44
    .line 45
    invoke-virtual {p0}, Lqmh;->d()V

    .line 46
    .line 47
    .line 48
    :cond_2
    return-void
.end method

.method public final j(Lqmf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lqmh;->c(Lqmf;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final k(Lqey;)V
    .locals 1

    .line 1
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p0, p0, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget p1, p1, Lqey;->c:I

    .line 12
    .line 13
    :goto_0
    invoke-interface {v0, p0, p1}, Lpxm;->g(Landroid/view/View;I)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final l()V
    .locals 7

    .line 1
    iget-object v0, p0, Lqmd;->o:Lqmh;

    .line 2
    .line 3
    iget-object v1, v0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    check-cast v2, Lqmf;

    .line 20
    .line 21
    iget-object v3, v2, Lqmf;->s:Lqmg;

    .line 22
    .line 23
    invoke-interface {v3, v2}, Lqmg;->o(Lqmf;)V

    .line 24
    .line 25
    .line 26
    const-wide/16 v4, 0x0

    .line 27
    .line 28
    const/high16 v6, -0x80000000

    .line 29
    .line 30
    invoke-virtual {v2, v4, v5, v6}, Lqmf;->t(JI)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v2}, Lqmf;->E()V

    .line 34
    .line 35
    .line 36
    invoke-interface {v3, v2}, Lqmg;->j(Lqmf;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    iget-object v1, v0, Lqmh;->b:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 41
    .line 42
    invoke-virtual {v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-eqz v2, :cond_1

    .line 51
    .line 52
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    check-cast v2, Lqmf;

    .line 57
    .line 58
    invoke-virtual {v0, v2}, Lqmh;->c(Lqmf;)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_1
    invoke-direct {p0}, Lqmd;->t()V

    .line 63
    .line 64
    .line 65
    return-void
.end method

.method public final m()V
    .locals 4

    .line 1
    sget-object v0, Lski;->i:Lj$/time/Duration;

    .line 2
    .line 3
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    long-to-int v0, v0

    .line 8
    iget-object v1, p0, Lqmd;->c:Lqzm;

    .line 9
    .line 10
    const v2, 0x7f1409b6

    .line 11
    .line 12
    .line 13
    invoke-virtual {v1, v2, v0}, Lqzm;->B(II)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    int-to-long v2, v0

    .line 18
    invoke-static {v2, v3}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Lqmd;->z:Lj$/time/Duration;

    .line 23
    .line 24
    sget-object v0, Lski;->j:Lj$/time/Duration;

    .line 25
    .line 26
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 27
    .line 28
    .line 29
    move-result-wide v2

    .line 30
    long-to-int v0, v2

    .line 31
    const v2, 0x7f1409b7

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1, v2, v0}, Lqzm;->B(II)I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    int-to-long v0, v0

    .line 39
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    iput-object v0, p0, Lqmd;->A:Lj$/time/Duration;

    .line 44
    .line 45
    return-void
.end method

.method public final n()V
    .locals 3

    .line 1
    iget-object v0, p0, Lqmd;->b:Landroid/content/Context;

    .line 2
    .line 3
    iget-object v1, p0, Lqmd;->c:Lqzm;

    .line 4
    .line 5
    const v2, 0x7f1409fe

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const/high16 v2, 0x3f800000    # 1.0f

    .line 13
    .line 14
    invoke-virtual {v1, v0, v2}, Lqzm;->A(Ljava/lang/String;F)F

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    iget v1, p0, Lqmd;->u:F

    .line 19
    .line 20
    mul-float/2addr v1, v0

    .line 21
    float-to-int v1, v1

    .line 22
    iput v1, p0, Lqmd;->e:I

    .line 23
    .line 24
    iget v1, p0, Lqmd;->v:F

    .line 25
    .line 26
    mul-float/2addr v1, v0

    .line 27
    float-to-int v1, v1

    .line 28
    iput v1, p0, Lqmd;->f:I

    .line 29
    .line 30
    iget v1, p0, Lqmd;->w:F

    .line 31
    .line 32
    mul-float/2addr v1, v0

    .line 33
    float-to-int v1, v1

    .line 34
    iput v1, p0, Lqmd;->g:I

    .line 35
    .line 36
    iget v1, p0, Lqmd;->x:F

    .line 37
    .line 38
    mul-float/2addr v1, v0

    .line 39
    float-to-int v0, v1

    .line 40
    iput v0, p0, Lqmd;->h:I

    .line 41
    .line 42
    iget v0, p0, Lqmd;->y:F

    .line 43
    .line 44
    float-to-int v0, v0

    .line 45
    iput v0, p0, Lqmd;->i:I

    .line 46
    .line 47
    return-void
.end method

.method public final o(Lqmf;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 2
    .line 3
    iget-object v0, p0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lqmh;->b:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final p()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 2
    .line 3
    iget-object p0, p0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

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

.method public final q()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqmd;->n:Lqmb;

    .line 2
    .line 3
    invoke-interface {p0}, Lqmb;->p()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final r()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lqmd;->B:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lqmd;->a()Lmrd;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0}, Lmrd;->v()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method
