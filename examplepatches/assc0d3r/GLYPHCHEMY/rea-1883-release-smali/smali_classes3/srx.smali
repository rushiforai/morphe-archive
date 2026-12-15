.class public final Lsrx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvgg;


# static fields
.field public static final a:Lswa;

.field private static final b:Lxhg;

.field private static final c:Lkxz;

.field private static final d:Laawq;


# instance fields
.field private final e:Ladci;

.field private final f:Ljava/util/Locale;

.field private final g:Lacsc;

.field private final h:Ltad;

.field private final i:Ltev;

.field private final j:Ltgq;

.field private final k:Ltjz;

.field private final l:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lswa;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsrx;->a:Lswa;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/execution/performer/SendPerformer"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lsrx;->b:Lxhg;

    .line 15
    .line 16
    sget-object v0, Lkxz;->a:Lkxz;

    .line 17
    .line 18
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v1, Lkxz;

    .line 28
    .line 29
    const/16 v2, 0x42

    .line 30
    .line 31
    iput v2, v1, Lkxz;->b:I

    .line 32
    .line 33
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    const-string v1, "build(...)"

    .line 38
    .line 39
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    check-cast v0, Lkxz;

    .line 43
    .line 44
    sput-object v0, Lsrx;->c:Lkxz;

    .line 45
    .line 46
    sget-object v0, Laawq;->a:Laawq;

    .line 47
    .line 48
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    const-string v2, "builder"

    .line 53
    .line 54
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v0}, Laawz;->O()V

    .line 58
    .line 59
    .line 60
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 61
    .line 62
    check-cast v2, Laawq;

    .line 63
    .line 64
    const v3, 0x1dcd6500

    .line 65
    .line 66
    .line 67
    iput v3, v2, Laawq;->c:I

    .line 68
    .line 69
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    check-cast v0, Laawq;

    .line 77
    .line 78
    sput-object v0, Lsrx;->d:Laawq;

    .line 79
    .line 80
    return-void
.end method

.method public constructor <init>(Ladci;Ljava/util/Locale;Lacsc;Lacjv;Ltjz;Ltad;Ltev;Ltgq;)V
    .locals 1

    .line 1
    const-string v0, "lightweightScope"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "requests"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "dictationController"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "keyboardUiManager"

    .line 17
    .line 18
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string v0, "orationLogger"

    .line 22
    .line 23
    invoke-static {p7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string v0, "orationRequestUtil"

    .line 27
    .line 28
    invoke-static {p8, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object p1, p0, Lsrx;->e:Ladci;

    .line 35
    .line 36
    iput-object p2, p0, Lsrx;->f:Ljava/util/Locale;

    .line 37
    .line 38
    iput-object p3, p0, Lsrx;->g:Lacsc;

    .line 39
    .line 40
    iput-object p4, p0, Lsrx;->l:Lacjv;

    .line 41
    .line 42
    iput-object p5, p0, Lsrx;->k:Ltjz;

    .line 43
    .line 44
    iput-object p6, p0, Lsrx;->h:Ltad;

    .line 45
    .line 46
    iput-object p7, p0, Lsrx;->i:Ltev;

    .line 47
    .line 48
    iput-object p8, p0, Lsrx;->j:Ltgq;

    .line 49
    .line 50
    return-void
.end method


# virtual methods
.method public final a(Lwoh;)Lycb;
    .locals 3

    .line 1
    const-string v0, "clientOp"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lrkp;

    .line 7
    .line 8
    const/16 v1, 0x10

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-direct {v0, p0, p1, v2, v1}, Lrkp;-><init>(Lsrx;Lwoh;Lacvx;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lsrx;->e:Ladci;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    const/4 v1, 0x3

    .line 18
    invoke-static {p0, v2, p1, v0, v1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-static {p0}, Lacyz;->p(Ladco;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public final b(Lwoh;Lacvx;)Ljava/lang/Object;
    .locals 13

    .line 1
    instance-of v0, p2, Lsrw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lsrw;

    .line 7
    .line 8
    iget v1, v0, Lsrw;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsrw;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsrw;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lsrw;-><init>(Lsrx;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lsrw;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsrw;->c:I

    .line 30
    .line 31
    const-string v3, "ok(...)"

    .line 32
    .line 33
    const/4 v4, 0x4

    .line 34
    const/4 v5, 0x3

    .line 35
    const/4 v6, 0x2

    .line 36
    const/4 v7, 0x1

    .line 37
    const-string v8, "performCoroutine"

    .line 38
    .line 39
    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/execution/performer/SendPerformer"

    .line 40
    .line 41
    const-string v10, "SendPerformer.kt"

    .line 42
    .line 43
    if-eqz v2, :cond_5

    .line 44
    .line 45
    if-eq v2, v7, :cond_4

    .line 46
    .line 47
    if-eq v2, v6, :cond_3

    .line 48
    .line 49
    if-eq v2, v5, :cond_2

    .line 50
    .line 51
    if-ne v2, v4, :cond_1

    .line 52
    .line 53
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    goto/16 :goto_5

    .line 57
    .line 58
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 59
    .line 60
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 61
    .line 62
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0

    .line 66
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    goto/16 :goto_2

    .line 70
    .line 71
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    goto/16 :goto_3

    .line 75
    .line 76
    :cond_4
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    goto/16 :goto_1

    .line 80
    .line 81
    :cond_5
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    iget-object p2, p0, Lsrx;->k:Ltjz;

    .line 85
    .line 86
    invoke-virtual {p2}, Ltjz;->j()Z

    .line 87
    .line 88
    .line 89
    move-result v2

    .line 90
    if-nez v2, :cond_6

    .line 91
    .line 92
    sget-object p2, Lsrx;->b:Lxhg;

    .line 93
    .line 94
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    const/16 v0, 0x3f

    .line 99
    .line 100
    invoke-interface {p2, v9, v8, v0, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object p2

    .line 104
    check-cast p2, Lxhd;

    .line 105
    .line 106
    const-string v0, "text.SEND operation not supported [SD]"

    .line 107
    .line 108
    invoke-interface {p2, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    iget-object p2, p0, Lsrx;->i:Ltev;

    .line 112
    .line 113
    invoke-interface {p2, p1}, Ltev;->m(Lwoh;)V

    .line 114
    .line 115
    .line 116
    iget-object p0, p0, Lsrx;->h:Ltad;

    .line 117
    .line 118
    invoke-interface {p0}, Ltad;->A()V

    .line 119
    .line 120
    .line 121
    sget-object v1, Lvgh;->a:Lwoi;

    .line 122
    .line 123
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    return-object v1

    .line 127
    :cond_6
    invoke-virtual {p2}, Ltjz;->d()Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    const-string p2, "com.google.android.apps.messaging"

    .line 132
    .line 133
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result p1

    .line 137
    if-eqz p1, :cond_8

    .line 138
    .line 139
    iget-object p1, p0, Lsrx;->f:Ljava/util/Locale;

    .line 140
    .line 141
    invoke-virtual {p1}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    sget-object p2, Lyye;->c:Lyye;

    .line 146
    .line 147
    iget-object p2, p2, Lyye;->d:Ljava/lang/String;

    .line 148
    .line 149
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 150
    .line 151
    .line 152
    move-result p1

    .line 153
    if-eqz p1, :cond_8

    .line 154
    .line 155
    sget-object p1, Lsrx;->b:Lxhg;

    .line 156
    .line 157
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    const/16 p2, 0x4a

    .line 162
    .line 163
    invoke-interface {p1, v9, v8, p2, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    check-cast p1, Lxhd;

    .line 168
    .line 169
    sget-object p2, Lsrx;->d:Laawq;

    .line 170
    .line 171
    iget-wide v11, p2, Laawq;->b:J

    .line 172
    .line 173
    new-instance v2, Luug;

    .line 174
    .line 175
    invoke-direct {v2, v11, v12}, Luug;-><init>(J)V

    .line 176
    .line 177
    .line 178
    const-string v11, "Delaying send keyboard action by %s [SD]"

    .line 179
    .line 180
    invoke-interface {p1, v11, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    invoke-static {p2}, Laats;->d(Laawq;)Lj$/time/Duration;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    iput v7, v0, Lsrw;->c:I

    .line 188
    .line 189
    invoke-virtual {p1}, Lj$/time/Duration;->getSeconds()J

    .line 190
    .line 191
    .line 192
    move-result-wide v11

    .line 193
    sget-object p2, Ladbc;->d:Ladbc;

    .line 194
    .line 195
    invoke-static {v11, v12, p2}, Lacyo;->N(JLadbc;)J

    .line 196
    .line 197
    .line 198
    move-result-wide v11

    .line 199
    invoke-virtual {p1}, Lj$/time/Duration;->getNano()I

    .line 200
    .line 201
    .line 202
    move-result p1

    .line 203
    sget-object p2, Ladbc;->a:Ladbc;

    .line 204
    .line 205
    invoke-static {p1, p2}, Lacyo;->M(ILadbc;)J

    .line 206
    .line 207
    .line 208
    move-result-wide p1

    .line 209
    invoke-static {v11, v12, p1, p2}, Ladba;->g(JJ)J

    .line 210
    .line 211
    .line 212
    move-result-wide p1

    .line 213
    invoke-static {p1, p2, v0}, Lacyo;->aU(JLacvx;)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object p1

    .line 217
    if-eq p1, v1, :cond_7

    .line 218
    .line 219
    sget-object p1, Lactx;->a:Lactx;

    .line 220
    .line 221
    :cond_7
    if-eq p1, v1, :cond_a

    .line 222
    .line 223
    :cond_8
    :goto_1
    iget-object p1, p0, Lsrx;->k:Ltjz;

    .line 224
    .line 225
    invoke-virtual {p1}, Ltjz;->k()Z

    .line 226
    .line 227
    .line 228
    move-result p1

    .line 229
    sget-object p2, Lsrx;->b:Lxhg;

    .line 230
    .line 231
    if-nez p1, :cond_9

    .line 232
    .line 233
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object p1

    .line 237
    const/16 p2, 0x59

    .line 238
    .line 239
    invoke-interface {p1, v9, v8, p2, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 240
    .line 241
    .line 242
    move-result-object p1

    .line 243
    check-cast p1, Lxhd;

    .line 244
    .line 245
    const-string p2, "Performing SEND command via IME action [SD]"

    .line 246
    .line 247
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    iget-object p1, p0, Lsrx;->j:Ltgq;

    .line 251
    .line 252
    const/16 p2, 0x8

    .line 253
    .line 254
    iget-object v2, p0, Lsrx;->g:Lacsc;

    .line 255
    .line 256
    invoke-virtual {p1, p2, v2}, Ltgq;->c(ILacsc;)Lycb;

    .line 257
    .line 258
    .line 259
    move-result-object p1

    .line 260
    iput v5, v0, Lsrw;->c:I

    .line 261
    .line 262
    invoke-static {p1, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object p2

    .line 266
    if-eq p2, v1, :cond_a

    .line 267
    .line 268
    :goto_2
    check-cast p2, Ljava/lang/Void;

    .line 269
    .line 270
    goto :goto_4

    .line 271
    :cond_9
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object p1

    .line 275
    const/16 p2, 0x56

    .line 276
    .line 277
    invoke-interface {p1, v9, v8, p2, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 278
    .line 279
    .line 280
    move-result-object p1

    .line 281
    check-cast p1, Lxhd;

    .line 282
    .line 283
    const-string p2, "Performing SEND command via enter-key-press [SD]"

    .line 284
    .line 285
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 286
    .line 287
    .line 288
    iget-object p1, p0, Lsrx;->j:Ltgq;

    .line 289
    .line 290
    iget-object p2, p0, Lsrx;->g:Lacsc;

    .line 291
    .line 292
    sget-object v2, Lsrx;->c:Lkxz;

    .line 293
    .line 294
    invoke-virtual {p1, v2, p2}, Ltgq;->b(Lkxz;Lacsc;)Lycb;

    .line 295
    .line 296
    .line 297
    move-result-object p1

    .line 298
    iput v6, v0, Lsrw;->c:I

    .line 299
    .line 300
    invoke-static {p1, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object p2

    .line 304
    if-eq p2, v1, :cond_a

    .line 305
    .line 306
    :goto_3
    check-cast p2, Ljava/lang/Void;

    .line 307
    .line 308
    :goto_4
    iget-object p0, p0, Lsrx;->l:Lacjv;

    .line 309
    .line 310
    sget-object p1, Labat;->k:Labat;

    .line 311
    .line 312
    invoke-virtual {p0, p1}, Lacjv;->C(Labat;)Lycb;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    iput v4, v0, Lsrw;->c:I

    .line 317
    .line 318
    invoke-static {p0, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object p0

    .line 322
    if-eq p0, v1, :cond_a

    .line 323
    .line 324
    :goto_5
    sget-object v1, Lvgh;->a:Lwoi;

    .line 325
    .line 326
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    :cond_a
    return-object v1
.end method
