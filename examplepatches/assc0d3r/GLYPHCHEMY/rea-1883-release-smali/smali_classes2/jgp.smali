.class public final Ljgp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lpnq;

.field private final c:Landroid/content/Context;

.field private final d:Lgsq;

.field private final e:Lqhw;

.field private final f:Lqge;

.field private g:Lizl;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerKeyboardCommon"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljgp;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lpnq;Landroid/content/Context;Lqge;)V
    .locals 2

    .line 1
    invoke-static {p2}, Lgta;->a(Landroid/content/Context;)Lgta;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lgta;->e:Lgsq;

    .line 6
    .line 7
    invoke-interface {p1}, Lpnq;->D()Lqhw;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Ljgp;->b:Lpnq;

    .line 15
    .line 16
    iput-object p2, p0, Ljgp;->c:Landroid/content/Context;

    .line 17
    .line 18
    iput-object p3, p0, Ljgp;->f:Lqge;

    .line 19
    .line 20
    iput-object v0, p0, Ljgp;->d:Lgsq;

    .line 21
    .line 22
    iput-object v1, p0, Ljgp;->e:Lqhw;

    .line 23
    .line 24
    return-void
.end method

.method private static f(I)Lxqk;
    .locals 0

    .line 1
    invoke-static {p0}, Loge;->s(I)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lxqk;->b:Lxqk;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object p0, Lxqk;->a:Lxqk;

    .line 11
    .line 12
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()Logi;
    .locals 4

    .line 1
    invoke-static {}, Logi;->a()Logh;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Ljeu;->a:Lwyx;

    .line 6
    .line 7
    new-instance v1, Ljhy;

    .line 8
    .line 9
    iget-object p0, p0, Ljgp;->c:Landroid/content/Context;

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-direct {v1, p0, v2, v3}, Ljhy;-><init>(Landroid/content/Context;I[B)V

    .line 14
    .line 15
    .line 16
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iput-object v1, v0, Logh;->b:Lwyx;

    .line 21
    .line 22
    invoke-static {}, Lrjb;->d()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    invoke-virtual {v0, v1}, Logh;->d(Z)V

    .line 27
    .line 28
    .line 29
    invoke-static {p0}, Lhac;->c(Landroid/content/Context;)Lhac;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    iput-object p0, v0, Logh;->c:Loen;

    .line 34
    .line 35
    invoke-virtual {v0}, Logh;->a()Logi;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0
.end method

.method public final b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;I)Logw;
    .locals 1

    .line 1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->z()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    int-to-float p1, p1

    .line 6
    iget-object v0, p0, Ljgp;->b:Lpnq;

    .line 7
    .line 8
    iget-object p0, p0, Ljgp;->c:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {p0, p1, p2, v0}, Ljeu;->a(Landroid/content/Context;FILpnq;)Logw;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final c(Landroid/view/inputmethod/EditorInfo;Lqzm;Landroid/view/View;Ljava/lang/Object;Ljava/util/function/Supplier;)V
    .locals 8

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    sget-object p0, Ljgp;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lxhd;

    .line 10
    .line 11
    const/16 p1, 0x7a

    .line 12
    .line 13
    const-string p3, "EmojiPickerKeyboardCommon.java"

    .line 14
    .line 15
    const-string p4, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerKeyboardCommon"

    .line 16
    .line 17
    const-string p5, "prepareAndRunCorpusChangeAnimation"

    .line 18
    .line 19
    invoke-interface {p0, p4, p5, p1, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const-string p1, "Container view is null, cannot run corpus selector animation."

    .line 26
    .line 27
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object v0, p0, Ljgp;->g:Lizl;

    .line 32
    .line 33
    if-nez v0, :cond_1

    .line 34
    .line 35
    iget-object v0, p0, Ljgp;->f:Lqge;

    .line 36
    .line 37
    new-instance v1, Lizl;

    .line 38
    .line 39
    invoke-direct {v1, v0}, Lizl;-><init>(Lqge;)V

    .line 40
    .line 41
    .line 42
    iput-object v1, p0, Ljgp;->g:Lizl;

    .line 43
    .line 44
    move-object v0, v1

    .line 45
    :cond_1
    iget-object p0, p0, Ljgp;->b:Lpnq;

    .line 46
    .line 47
    invoke-interface {p0}, Lpnq;->as()Z

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    new-instance v4, Ljfl;

    .line 55
    .line 56
    const/16 v1, 0x9

    .line 57
    .line 58
    invoke-direct {v4, p0, v1}, Ljfl;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    new-instance v7, Lhpt;

    .line 65
    .line 66
    const/16 v1, 0xa

    .line 67
    .line 68
    invoke-direct {v7, p0, v1}, Lhpt;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    move-object v1, p1

    .line 72
    move-object v2, p3

    .line 73
    move-object v5, p4

    .line 74
    move-object v6, p5

    .line 75
    invoke-virtual/range {v0 .. v7}, Lizl;->a(Landroid/view/inputmethod/EditorInfo;Landroid/view/View;ZLjava/util/function/Consumer;Ljava/lang/Object;Ljava/util/function/Supplier;Ljava/util/function/Supplier;)V

    .line 76
    .line 77
    .line 78
    :goto_0
    const-class p0, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiSearchExtension;

    .line 79
    .line 80
    invoke-static {p2, p0}, Lgzo;->b(Lqzm;Ljava/lang/Class;)V

    .line 81
    .line 82
    .line 83
    return-void
.end method

.method public final d(Loge;Loip;ZZLjava/lang/String;)V
    .locals 7

    .line 1
    iget-object v0, p0, Ljgp;->b:Lpnq;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    if-eqz p1, :cond_2

    .line 6
    .line 7
    iget-object p1, p2, Loip;->b:Ljava/lang/String;

    .line 8
    .line 9
    new-instance v1, Lqey;

    .line 10
    .line 11
    sget-object v2, Lqex;->c:Lqex;

    .line 12
    .line 13
    const v3, 0x7fffffff

    .line 14
    .line 15
    .line 16
    const/16 v4, -0x272b

    .line 17
    .line 18
    invoke-direct {v1, v4, v2, p1, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 26
    .line 27
    .line 28
    move-result-wide v2

    .line 29
    iput-wide v2, v1, Lojj;->j:J

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 32
    .line 33
    .line 34
    iget v1, p2, Loip;->d:I

    .line 35
    .line 36
    invoke-static {v1}, Loge;->r(I)I

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    invoke-static {v1}, Ljgp;->f(I)Lxqk;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    sget-object v3, Lxui;->a:Lxui;

    .line 45
    .line 46
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    invoke-virtual {v3}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast v4, Lxui;

    .line 56
    .line 57
    const/4 v5, 0x1

    .line 58
    iput v5, v4, Lxui;->c:I

    .line 59
    .line 60
    iget v6, v4, Lxui;->b:I

    .line 61
    .line 62
    or-int/2addr v6, v5

    .line 63
    iput v6, v4, Lxui;->b:I

    .line 64
    .line 65
    invoke-virtual {v3}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v4, Lxui;

    .line 71
    .line 72
    iget v6, v4, Lxui;->b:I

    .line 73
    .line 74
    or-int/lit8 v6, v6, 0x4

    .line 75
    .line 76
    iput v6, v4, Lxui;->b:I

    .line 77
    .line 78
    iput-boolean p3, v4, Lxui;->e:Z

    .line 79
    .line 80
    sget-object p3, Lxqp;->a:Lxqp;

    .line 81
    .line 82
    invoke-virtual {p3}, Laaxe;->n()Laawz;

    .line 83
    .line 84
    .line 85
    move-result-object p3

    .line 86
    invoke-virtual {p3}, Laawz;->O()V

    .line 87
    .line 88
    .line 89
    iget-object v4, p3, Laawz;->b:Laaxe;

    .line 90
    .line 91
    check-cast v4, Lxqp;

    .line 92
    .line 93
    iput v5, v4, Lxqp;->c:I

    .line 94
    .line 95
    iget v6, v4, Lxqp;->b:I

    .line 96
    .line 97
    or-int/2addr v6, v5

    .line 98
    iput v6, v4, Lxqp;->b:I

    .line 99
    .line 100
    invoke-virtual {p3}, Laawz;->O()V

    .line 101
    .line 102
    .line 103
    iget-object v4, p3, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast v4, Lxqp;

    .line 106
    .line 107
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 108
    .line 109
    .line 110
    move-result-object v6

    .line 111
    check-cast v6, Lxui;

    .line 112
    .line 113
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    iput-object v6, v4, Lxqp;->m:Lxui;

    .line 117
    .line 118
    iget v6, v4, Lxqp;->b:I

    .line 119
    .line 120
    or-int/lit16 v6, v6, 0x800

    .line 121
    .line 122
    iput v6, v4, Lxqp;->b:I

    .line 123
    .line 124
    const/4 v4, 0x2

    .line 125
    if-eqz p4, :cond_0

    .line 126
    .line 127
    if-eqz p5, :cond_0

    .line 128
    .line 129
    sget-object p4, Lxqo;->c:Lxqo;

    .line 130
    .line 131
    invoke-virtual {p3}, Laawz;->O()V

    .line 132
    .line 133
    .line 134
    iget-object v6, p3, Laawz;->b:Laaxe;

    .line 135
    .line 136
    check-cast v6, Lxqp;

    .line 137
    .line 138
    iget p4, p4, Lxqo;->w:I

    .line 139
    .line 140
    iput p4, v6, Lxqp;->d:I

    .line 141
    .line 142
    iget p4, v6, Lxqp;->b:I

    .line 143
    .line 144
    or-int/2addr p4, v4

    .line 145
    iput p4, v6, Lxqp;->b:I

    .line 146
    .line 147
    invoke-virtual {p3}, Laawz;->O()V

    .line 148
    .line 149
    .line 150
    iget-object p4, p3, Laawz;->b:Laaxe;

    .line 151
    .line 152
    check-cast p4, Lxqp;

    .line 153
    .line 154
    invoke-static {p5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    iget v6, p4, Lxqp;->b:I

    .line 158
    .line 159
    or-int/lit16 v6, v6, 0x400

    .line 160
    .line 161
    iput v6, p4, Lxqp;->b:I

    .line 162
    .line 163
    iput-object p5, p4, Lxqp;->l:Ljava/lang/String;

    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_0
    sget-object p4, Lxqo;->b:Lxqo;

    .line 167
    .line 168
    invoke-virtual {p3}, Laawz;->O()V

    .line 169
    .line 170
    .line 171
    iget-object p5, p3, Laawz;->b:Laaxe;

    .line 172
    .line 173
    check-cast p5, Lxqp;

    .line 174
    .line 175
    iget p4, p4, Lxqo;->w:I

    .line 176
    .line 177
    iput p4, p5, Lxqp;->d:I

    .line 178
    .line 179
    iget p4, p5, Lxqp;->b:I

    .line 180
    .line 181
    or-int/2addr p4, v4

    .line 182
    iput p4, p5, Lxqp;->b:I

    .line 183
    .line 184
    :goto_0
    sget-object p4, Lxql;->a:Lxql;

    .line 185
    .line 186
    invoke-virtual {p4}, Laaxe;->n()Laawz;

    .line 187
    .line 188
    .line 189
    move-result-object p4

    .line 190
    invoke-virtual {p4}, Laawz;->O()V

    .line 191
    .line 192
    .line 193
    iget-object p5, p4, Laawz;->b:Laaxe;

    .line 194
    .line 195
    check-cast p5, Lxql;

    .line 196
    .line 197
    iget v6, p5, Lxql;->b:I

    .line 198
    .line 199
    or-int/lit8 v6, v6, 0x4

    .line 200
    .line 201
    iput v6, p5, Lxql;->b:I

    .line 202
    .line 203
    iput v2, p5, Lxql;->e:I

    .line 204
    .line 205
    invoke-virtual {p4}, Laawz;->O()V

    .line 206
    .line 207
    .line 208
    iget-object p5, p4, Laawz;->b:Laaxe;

    .line 209
    .line 210
    check-cast p5, Lxql;

    .line 211
    .line 212
    iget v2, v1, Lxqk;->t:I

    .line 213
    .line 214
    iput v2, p5, Lxql;->f:I

    .line 215
    .line 216
    iget v2, p5, Lxql;->b:I

    .line 217
    .line 218
    or-int/lit8 v2, v2, 0x8

    .line 219
    .line 220
    iput v2, p5, Lxql;->b:I

    .line 221
    .line 222
    sget-object p5, Lxqk;->c:Lxqk;

    .line 223
    .line 224
    if-ne v1, p5, :cond_1

    .line 225
    .line 226
    iget p5, p2, Loip;->c:I

    .line 227
    .line 228
    invoke-virtual {v3}, Laawz;->O()V

    .line 229
    .line 230
    .line 231
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 232
    .line 233
    check-cast v1, Lxui;

    .line 234
    .line 235
    iget v2, v1, Lxui;->b:I

    .line 236
    .line 237
    or-int/2addr v2, v4

    .line 238
    iput v2, v1, Lxui;->b:I

    .line 239
    .line 240
    iput p5, v1, Lxui;->d:I

    .line 241
    .line 242
    iget p2, p2, Loip;->e:I

    .line 243
    .line 244
    invoke-virtual {p4}, Laawz;->O()V

    .line 245
    .line 246
    .line 247
    iget-object p5, p4, Laawz;->b:Laaxe;

    .line 248
    .line 249
    check-cast p5, Lxql;

    .line 250
    .line 251
    iget v1, p5, Lxql;->b:I

    .line 252
    .line 253
    or-int/lit8 v1, v1, 0x10

    .line 254
    .line 255
    iput v1, p5, Lxql;->b:I

    .line 256
    .line 257
    iput p2, p5, Lxql;->g:I

    .line 258
    .line 259
    :cond_1
    invoke-virtual {p3}, Laawz;->O()V

    .line 260
    .line 261
    .line 262
    iget-object p2, p3, Laawz;->b:Laaxe;

    .line 263
    .line 264
    check-cast p2, Lxqp;

    .line 265
    .line 266
    invoke-virtual {p4}, Laawz;->J()Laaxe;

    .line 267
    .line 268
    .line 269
    move-result-object p4

    .line 270
    check-cast p4, Lxql;

    .line 271
    .line 272
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    iput-object p4, p2, Lxqp;->f:Lxql;

    .line 276
    .line 277
    iget p4, p2, Lxqp;->b:I

    .line 278
    .line 279
    or-int/lit8 p4, p4, 0x8

    .line 280
    .line 281
    iput p4, p2, Lxqp;->b:I

    .line 282
    .line 283
    invoke-interface {v0}, Lpnq;->D()Lqhw;

    .line 284
    .line 285
    .line 286
    move-result-object p2

    .line 287
    sget-object p4, Lojn;->a:Lojn;

    .line 288
    .line 289
    invoke-virtual {p3}, Laawz;->J()Laaxe;

    .line 290
    .line 291
    .line 292
    move-result-object p3

    .line 293
    new-array p5, v4, [Ljava/lang/Object;

    .line 294
    .line 295
    const/4 v0, 0x0

    .line 296
    aput-object p1, p5, v0

    .line 297
    .line 298
    aput-object p3, p5, v5

    .line 299
    .line 300
    invoke-interface {p2, p4, p5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 301
    .line 302
    .line 303
    iget-object p0, p0, Ljgp;->d:Lgsq;

    .line 304
    .line 305
    invoke-virtual {p0, p1}, Lgsq;->d(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    :cond_2
    return-void
.end method

.method public final e(Lpnp;IILoge;)V
    .locals 7

    .line 1
    const-string v0, "changedActiveCategory"

    .line 2
    .line 3
    const-string v1, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerKeyboardCommon"

    .line 4
    .line 5
    const-string v2, "EmojiPickerKeyboardCommon.java"

    .line 6
    .line 7
    if-nez p4, :cond_0

    .line 8
    .line 9
    sget-object p0, Ljgp;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 p1, 0x96

    .line 18
    .line 19
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const-string p1, "Emoji picker controller is null"

    .line 26
    .line 27
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :cond_0
    sget-object p4, Lqgd;->O:Lwyx;

    .line 32
    .line 33
    move-object v3, p4

    .line 34
    check-cast v3, Lxed;

    .line 35
    .line 36
    iget v3, v3, Lxed;->d:I

    .line 37
    .line 38
    if-gt v3, p2, :cond_1

    .line 39
    .line 40
    sget-object p0, Ljgp;->a:Lxhg;

    .line 41
    .line 42
    sget-object p1, Lood;->a:Lood;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    const/16 p1, 0x9a

    .line 49
    .line 50
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lxhd;

    .line 55
    .line 56
    const-string p1, "Invalid categoryIndex: %s out of %s"

    .line 57
    .line 58
    invoke-interface {p0, p1, p2, v3}, Lxhd;->z(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :cond_1
    sget-wide v0, Lqgd;->s:J

    .line 63
    .line 64
    const/4 v2, 0x0

    .line 65
    invoke-interface {p1, v0, v1, v2}, Lpnp;->eE(JZ)V

    .line 66
    .line 67
    .line 68
    invoke-static {p2}, Loge;->r(I)I

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    invoke-virtual {p4, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p4

    .line 76
    check-cast p4, Ljava/lang/Long;

    .line 77
    .line 78
    invoke-virtual {p4}, Ljava/lang/Long;->longValue()J

    .line 79
    .line 80
    .line 81
    move-result-wide v3

    .line 82
    const/4 p4, 0x1

    .line 83
    invoke-interface {p1, v3, v4, p4}, Lpnp;->eE(JZ)V

    .line 84
    .line 85
    .line 86
    iget-object p0, p0, Ljgp;->e:Lqhw;

    .line 87
    .line 88
    invoke-static {p2}, Ljgp;->f(I)Lxqk;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    sget-object p2, Lgyn;->B:Lgyn;

    .line 93
    .line 94
    sget-object v1, Lxqp;->a:Lxqp;

    .line 95
    .line 96
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    invoke-virtual {v1}, Laawz;->O()V

    .line 101
    .line 102
    .line 103
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast v3, Lxqp;

    .line 106
    .line 107
    iput p4, v3, Lxqp;->c:I

    .line 108
    .line 109
    iget v4, v3, Lxqp;->b:I

    .line 110
    .line 111
    or-int/2addr v4, p4

    .line 112
    iput v4, v3, Lxqp;->b:I

    .line 113
    .line 114
    sget-object v3, Lxqo;->b:Lxqo;

    .line 115
    .line 116
    invoke-virtual {v1}, Laawz;->O()V

    .line 117
    .line 118
    .line 119
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 120
    .line 121
    check-cast v4, Lxqp;

    .line 122
    .line 123
    iget v3, v3, Lxqo;->w:I

    .line 124
    .line 125
    iput v3, v4, Lxqp;->d:I

    .line 126
    .line 127
    iget v3, v4, Lxqp;->b:I

    .line 128
    .line 129
    const/4 v5, 0x2

    .line 130
    or-int/2addr v3, v5

    .line 131
    iput v3, v4, Lxqp;->b:I

    .line 132
    .line 133
    sget-object v3, Lxql;->a:Lxql;

    .line 134
    .line 135
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    add-int/lit8 p3, p3, -0x1

    .line 140
    .line 141
    const/4 v4, 0x4

    .line 142
    if-eq p3, p4, :cond_3

    .line 143
    .line 144
    const/4 v6, 0x3

    .line 145
    if-eq p3, v5, :cond_4

    .line 146
    .line 147
    if-eq p3, v6, :cond_2

    .line 148
    .line 149
    const/4 v6, 0x5

    .line 150
    goto :goto_0

    .line 151
    :cond_2
    move v6, v4

    .line 152
    goto :goto_0

    .line 153
    :cond_3
    move v6, v5

    .line 154
    :cond_4
    :goto_0
    invoke-virtual {v3}, Laawz;->O()V

    .line 155
    .line 156
    .line 157
    iget-object p3, v3, Laawz;->b:Laaxe;

    .line 158
    .line 159
    check-cast p3, Lxql;

    .line 160
    .line 161
    add-int/lit8 v6, v6, -0x1

    .line 162
    .line 163
    iput v6, p3, Lxql;->d:I

    .line 164
    .line 165
    iget v6, p3, Lxql;->b:I

    .line 166
    .line 167
    or-int/2addr v6, v5

    .line 168
    iput v6, p3, Lxql;->b:I

    .line 169
    .line 170
    invoke-virtual {v3}, Laawz;->O()V

    .line 171
    .line 172
    .line 173
    iget-object p3, v3, Laawz;->b:Laaxe;

    .line 174
    .line 175
    check-cast p3, Lxql;

    .line 176
    .line 177
    iget v5, p3, Lxql;->b:I

    .line 178
    .line 179
    or-int/2addr v5, v4

    .line 180
    iput v5, p3, Lxql;->b:I

    .line 181
    .line 182
    iput v0, p3, Lxql;->e:I

    .line 183
    .line 184
    invoke-virtual {v3}, Laawz;->O()V

    .line 185
    .line 186
    .line 187
    iget-object p3, v3, Laawz;->b:Laaxe;

    .line 188
    .line 189
    check-cast p3, Lxql;

    .line 190
    .line 191
    iget p1, p1, Lxqk;->t:I

    .line 192
    .line 193
    iput p1, p3, Lxql;->f:I

    .line 194
    .line 195
    iget p1, p3, Lxql;->b:I

    .line 196
    .line 197
    or-int/lit8 p1, p1, 0x8

    .line 198
    .line 199
    iput p1, p3, Lxql;->b:I

    .line 200
    .line 201
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    check-cast p1, Lxql;

    .line 206
    .line 207
    invoke-virtual {v1}, Laawz;->O()V

    .line 208
    .line 209
    .line 210
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 211
    .line 212
    check-cast p3, Lxqp;

    .line 213
    .line 214
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    iput-object p1, p3, Lxqp;->f:Lxql;

    .line 218
    .line 219
    iget p1, p3, Lxqp;->b:I

    .line 220
    .line 221
    or-int/lit8 p1, p1, 0x8

    .line 222
    .line 223
    iput p1, p3, Lxqp;->b:I

    .line 224
    .line 225
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    new-array p3, p4, [Ljava/lang/Object;

    .line 230
    .line 231
    aput-object p1, p3, v2

    .line 232
    .line 233
    invoke-interface {p0, p2, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    return-void
.end method
