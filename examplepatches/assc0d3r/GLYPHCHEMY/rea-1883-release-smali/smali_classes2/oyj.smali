.class public final Loyj;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:B

.field public c:Ljava/lang/Object;

.field public d:Ljava/lang/Object;

.field public e:Ljava/lang/Object;

.field public f:Ljava/lang/Object;

.field public g:Ljava/lang/Object;

.field private h:I

.field private i:Z

.field private j:Ljava/lang/Object;

.field private k:Ljava/lang/Object;

.field private l:Ljava/lang/Object;

.field private m:Ljava/lang/Object;

.field private n:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 60
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Loyl;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Loyl;->a:Ljava/lang/Runnable;

    .line 5
    .line 6
    iput-object v0, p0, Loyj;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iget-object v0, p1, Loyl;->b:Ljava/lang/Runnable;

    .line 9
    .line 10
    iput-object v0, p0, Loyj;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v0, p1, Loyl;->c:Ljava/lang/Runnable;

    .line 13
    .line 14
    iput-object v0, p0, Loyj;->e:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v0, p1, Loyl;->d:Ljava/lang/Runnable;

    .line 17
    .line 18
    iput-object v0, p0, Loyj;->f:Ljava/lang/Object;

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-object v0, p0, Loyj;->j:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v0, p1, Loyl;->e:Lj$/time/Instant;

    .line 24
    .line 25
    iput-object v0, p0, Loyj;->k:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v0, p1, Loyl;->f:Lj$/time/Instant;

    .line 28
    .line 29
    iput-object v0, p0, Loyj;->l:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object v0, p1, Loyl;->g:Ljava/lang/String;

    .line 32
    .line 33
    iput-object v0, p0, Loyj;->g:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v0, p1, Loyl;->h:Lj$/time/Duration;

    .line 36
    .line 37
    iput-object v0, p0, Loyj;->m:Ljava/lang/Object;

    .line 38
    .line 39
    iget-object v0, p1, Loyl;->i:Ljava/lang/CharSequence;

    .line 40
    .line 41
    iput-object v0, p0, Loyj;->n:Ljava/lang/Object;

    .line 42
    .line 43
    iget v0, p1, Loyl;->j:I

    .line 44
    .line 45
    iput v0, p0, Loyj;->h:I

    .line 46
    .line 47
    iget v0, p1, Loyl;->k:I

    .line 48
    .line 49
    iput v0, p0, Loyj;->a:I

    .line 50
    .line 51
    iget-boolean p1, p1, Loyl;->l:Z

    .line 52
    .line 53
    iput-boolean p1, p0, Loyj;->i:Z

    .line 54
    .line 55
    const/16 p1, 0x7f

    .line 56
    .line 57
    iput-byte p1, p0, Loyj;->b:B

    .line 58
    .line 59
    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 61
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object p1, Lwpr;->a:Lwpr;

    iput-object p1, p0, Loyj;->e:Ljava/lang/Object;

    iput-object p1, p0, Loyj;->d:Ljava/lang/Object;

    iput-object p1, p0, Loyj;->f:Ljava/lang/Object;

    iput-object p1, p0, Loyj;->k:Ljava/lang/Object;

    iput-object p1, p0, Loyj;->n:Ljava/lang/Object;

    iput-object p1, p0, Loyj;->l:Ljava/lang/Object;

    iput-object p1, p0, Loyj;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Loyl;
    .locals 13

    .line 1
    iget-object v0, p0, Loyj;->m:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_14

    .line 4
    .line 5
    check-cast v0, Lj$/time/Duration;

    .line 6
    .line 7
    invoke-virtual {v0}, Lj$/time/Duration;->isNegative()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_13

    .line 12
    .line 13
    iget-object v0, p0, Loyj;->n:Ljava/lang/Object;

    .line 14
    .line 15
    if-eqz v0, :cond_12

    .line 16
    .line 17
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    iget-byte v0, p0, Loyj;->b:B

    .line 24
    .line 25
    and-int/lit8 v0, v0, 0x2

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget v0, p0, Loyj;->h:I

    .line 30
    .line 31
    if-nez v0, :cond_1

    .line 32
    .line 33
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 34
    .line 35
    const-string v0, "Notice must have a label or label res"

    .line 36
    .line 37
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0

    .line 41
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string v0, "Property \"labelRes\" has not been set"

    .line 44
    .line 45
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :cond_1
    iget-object v0, p0, Loyj;->g:Ljava/lang/Object;

    .line 50
    .line 51
    if-eqz v0, :cond_11

    .line 52
    .line 53
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-nez v0, :cond_10

    .line 58
    .line 59
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    if-eqz v5, :cond_f

    .line 64
    .line 65
    iput-object v5, p0, Loyj;->k:Ljava/lang/Object;

    .line 66
    .line 67
    iget-byte v0, p0, Loyj;->b:B

    .line 68
    .line 69
    const/16 v1, 0x7f

    .line 70
    .line 71
    if-ne v0, v1, :cond_2

    .line 72
    .line 73
    if-eqz v5, :cond_2

    .line 74
    .line 75
    iget-object v0, p0, Loyj;->l:Ljava/lang/Object;

    .line 76
    .line 77
    if-eqz v0, :cond_2

    .line 78
    .line 79
    iget-object v1, p0, Loyj;->g:Ljava/lang/Object;

    .line 80
    .line 81
    if-eqz v1, :cond_2

    .line 82
    .line 83
    iget-object v2, p0, Loyj;->m:Ljava/lang/Object;

    .line 84
    .line 85
    if-eqz v2, :cond_2

    .line 86
    .line 87
    iget-object v9, p0, Loyj;->n:Ljava/lang/Object;

    .line 88
    .line 89
    if-eqz v9, :cond_2

    .line 90
    .line 91
    move-object v3, v0

    .line 92
    new-instance v0, Loyl;

    .line 93
    .line 94
    move-object v4, v1

    .line 95
    iget-object v1, p0, Loyj;->c:Ljava/lang/Object;

    .line 96
    .line 97
    move-object v6, v2

    .line 98
    iget-object v2, p0, Loyj;->d:Ljava/lang/Object;

    .line 99
    .line 100
    move-object v7, v3

    .line 101
    iget-object v3, p0, Loyj;->e:Ljava/lang/Object;

    .line 102
    .line 103
    move-object v8, v4

    .line 104
    iget-object v4, p0, Loyj;->f:Ljava/lang/Object;

    .line 105
    .line 106
    iget v10, p0, Loyj;->h:I

    .line 107
    .line 108
    iget v11, p0, Loyj;->a:I

    .line 109
    .line 110
    iget-boolean v12, p0, Loyj;->i:Z

    .line 111
    .line 112
    move-object p0, v6

    .line 113
    check-cast p0, Lj$/time/Duration;

    .line 114
    .line 115
    move-object v6, v8

    .line 116
    check-cast v6, Ljava/lang/String;

    .line 117
    .line 118
    check-cast v7, Lj$/time/Instant;

    .line 119
    .line 120
    move-object v8, v5

    .line 121
    check-cast v8, Lj$/time/Instant;

    .line 122
    .line 123
    move-object v8, v7

    .line 124
    move-object v7, v6

    .line 125
    move-object v6, v8

    .line 126
    move-object v8, p0

    .line 127
    invoke-direct/range {v0 .. v12}, Loyl;-><init>(Ljava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Runnable;Lj$/time/Instant;Lj$/time/Instant;Ljava/lang/String;Lj$/time/Duration;Ljava/lang/CharSequence;IIZ)V

    .line 128
    .line 129
    .line 130
    return-object v0

    .line 131
    :cond_2
    new-instance v0, Ljava/lang/StringBuilder;

    .line 132
    .line 133
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 134
    .line 135
    .line 136
    iget-object v1, p0, Loyj;->k:Ljava/lang/Object;

    .line 137
    .line 138
    if-nez v1, :cond_3

    .line 139
    .line 140
    const-string v1, " creationTime"

    .line 141
    .line 142
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 143
    .line 144
    .line 145
    :cond_3
    iget-object v1, p0, Loyj;->l:Ljava/lang/Object;

    .line 146
    .line 147
    if-nez v1, :cond_4

    .line 148
    .line 149
    const-string v1, " initialDisplayTime"

    .line 150
    .line 151
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    :cond_4
    iget-object v1, p0, Loyj;->g:Ljava/lang/Object;

    .line 155
    .line 156
    if-nez v1, :cond_5

    .line 157
    .line 158
    const-string v1, " tag"

    .line 159
    .line 160
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    :cond_5
    iget-byte v1, p0, Loyj;->b:B

    .line 164
    .line 165
    and-int/lit8 v1, v1, 0x1

    .line 166
    .line 167
    if-nez v1, :cond_6

    .line 168
    .line 169
    const-string v1, " iconId"

    .line 170
    .line 171
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 172
    .line 173
    .line 174
    :cond_6
    iget-object v1, p0, Loyj;->m:Ljava/lang/Object;

    .line 175
    .line 176
    if-nez v1, :cond_7

    .line 177
    .line 178
    const-string v1, " timeout"

    .line 179
    .line 180
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 181
    .line 182
    .line 183
    :cond_7
    iget-object v1, p0, Loyj;->n:Ljava/lang/Object;

    .line 184
    .line 185
    if-nez v1, :cond_8

    .line 186
    .line 187
    const-string v1, " label"

    .line 188
    .line 189
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    :cond_8
    iget-byte v1, p0, Loyj;->b:B

    .line 193
    .line 194
    and-int/lit8 v1, v1, 0x2

    .line 195
    .line 196
    if-nez v1, :cond_9

    .line 197
    .line 198
    const-string v1, " labelRes"

    .line 199
    .line 200
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    :cond_9
    iget-byte v1, p0, Loyj;->b:B

    .line 204
    .line 205
    and-int/lit8 v1, v1, 0x4

    .line 206
    .line 207
    if-nez v1, :cond_a

    .line 208
    .line 209
    const-string v1, " importance"

    .line 210
    .line 211
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 212
    .line 213
    .line 214
    :cond_a
    iget-byte v1, p0, Loyj;->b:B

    .line 215
    .line 216
    and-int/lit8 v1, v1, 0x8

    .line 217
    .line 218
    if-nez v1, :cond_b

    .line 219
    .line 220
    const-string v1, " timeoutPolicy"

    .line 221
    .line 222
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 223
    .line 224
    .line 225
    :cond_b
    iget-byte v1, p0, Loyj;->b:B

    .line 226
    .line 227
    and-int/lit8 v1, v1, 0x10

    .line 228
    .line 229
    if-nez v1, :cond_c

    .line 230
    .line 231
    const-string v1, " layoutId"

    .line 232
    .line 233
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 234
    .line 235
    .line 236
    :cond_c
    iget-byte v1, p0, Loyj;->b:B

    .line 237
    .line 238
    and-int/lit8 v1, v1, 0x20

    .line 239
    .line 240
    if-nez v1, :cond_d

    .line 241
    .line 242
    const-string v1, " isDismissible"

    .line 243
    .line 244
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 245
    .line 246
    .line 247
    :cond_d
    iget-byte p0, p0, Loyj;->b:B

    .line 248
    .line 249
    and-int/lit8 p0, p0, 0x40

    .line 250
    .line 251
    if-nez p0, :cond_e

    .line 252
    .line 253
    const-string p0, " hasBeenDisplayed"

    .line 254
    .line 255
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 256
    .line 257
    .line 258
    :cond_e
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 259
    .line 260
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    const-string v1, "Missing required properties:"

    .line 265
    .line 266
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    throw p0

    .line 274
    :cond_f
    new-instance p0, Ljava/lang/NullPointerException;

    .line 275
    .line 276
    const-string v0, "Null creationTime"

    .line 277
    .line 278
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 279
    .line 280
    .line 281
    throw p0

    .line 282
    :cond_10
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 283
    .line 284
    const-string v0, "Notice must have a tag"

    .line 285
    .line 286
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 287
    .line 288
    .line 289
    throw p0

    .line 290
    :cond_11
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 291
    .line 292
    const-string v0, "Property \"tag\" has not been set"

    .line 293
    .line 294
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    throw p0

    .line 298
    :cond_12
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 299
    .line 300
    const-string v0, "Property \"label\" has not been set"

    .line 301
    .line 302
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    throw p0

    .line 306
    :cond_13
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 307
    .line 308
    const-string v0, "Notice timeout must be zero or positive"

    .line 309
    .line 310
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    throw p0

    .line 314
    :cond_14
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 315
    .line 316
    const-string v0, "Property \"timeout\" has not been set"

    .line 317
    .line 318
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    throw p0
.end method

.method public final b(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyj;->i:Z

    .line 2
    .line 3
    iget-byte p1, p0, Loyj;->b:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Loyj;->b:B

    .line 9
    .line 10
    return-void
.end method

.method public final c(Lj$/time/Instant;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Loyj;->l:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null initialDisplayTime"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d(Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Loyj;->n:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null label"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final e(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyj;->h:I

    .line 2
    .line 3
    iget-byte p1, p0, Loyj;->b:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Loyj;->b:B

    .line 9
    .line 10
    return-void
.end method

.method public final f(Lj$/time/Duration;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Loyj;->m:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null timeout"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final g()Lgtl;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-byte v1, v0, Loyj;->b:B

    .line 4
    .line 5
    const/4 v2, 0x7

    .line 6
    if-ne v1, v2, :cond_2

    .line 7
    .line 8
    iget-object v1, v0, Loyj;->m:Ljava/lang/Object;

    .line 9
    .line 10
    if-eqz v1, :cond_2

    .line 11
    .line 12
    iget-object v2, v0, Loyj;->j:Ljava/lang/Object;

    .line 13
    .line 14
    if-eqz v2, :cond_2

    .line 15
    .line 16
    iget-object v3, v0, Loyj;->g:Ljava/lang/Object;

    .line 17
    .line 18
    if-eqz v3, :cond_2

    .line 19
    .line 20
    new-instance v4, Lgtl;

    .line 21
    .line 22
    iget v6, v0, Loyj;->h:I

    .line 23
    .line 24
    iget-boolean v8, v0, Loyj;->i:Z

    .line 25
    .line 26
    iget-object v5, v0, Loyj;->e:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object v7, v0, Loyj;->d:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object v9, v0, Loyj;->f:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object v10, v0, Loyj;->k:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v11, v0, Loyj;->n:Ljava/lang/Object;

    .line 35
    .line 36
    iget-object v12, v0, Loyj;->l:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v13, v0, Loyj;->c:Ljava/lang/Object;

    .line 39
    .line 40
    iget v0, v0, Loyj;->a:I

    .line 41
    .line 42
    move-object/from16 v16, v13

    .line 43
    .line 44
    check-cast v16, Lwrk;

    .line 45
    .line 46
    move-object v15, v12

    .line 47
    check-cast v15, Lwrk;

    .line 48
    .line 49
    move-object v14, v11

    .line 50
    check-cast v14, Lwrk;

    .line 51
    .line 52
    move-object v13, v10

    .line 53
    check-cast v13, Lwrk;

    .line 54
    .line 55
    move-object v12, v9

    .line 56
    check-cast v12, Lwrk;

    .line 57
    .line 58
    move-object v11, v7

    .line 59
    check-cast v11, Lwrk;

    .line 60
    .line 61
    move-object v10, v5

    .line 62
    check-cast v10, Lwrk;

    .line 63
    .line 64
    move-object v9, v3

    .line 65
    check-cast v9, Lxsj;

    .line 66
    .line 67
    move-object v7, v2

    .line 68
    check-cast v7, Landroid/view/inputmethod/EditorInfo;

    .line 69
    .line 70
    move-object v5, v1

    .line 71
    check-cast v5, Lozf;

    .line 72
    .line 73
    move/from16 v17, v0

    .line 74
    .line 75
    invoke-direct/range {v4 .. v17}, Lgtl;-><init>(Lozf;ILandroid/view/inputmethod/EditorInfo;ZLxsj;Lwrk;Lwrk;Lwrk;Lwrk;Lwrk;Lwrk;Lwrk;I)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v4}, Lgtl;->c()Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-eqz v0, :cond_1

    .line 83
    .line 84
    iget-object v0, v4, Lgtl;->f:Lwrk;

    .line 85
    .line 86
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    if-eqz v0, :cond_0

    .line 91
    .line 92
    iget-object v0, v4, Lgtl;->e:Lwrk;

    .line 93
    .line 94
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-nez v0, :cond_1

    .line 99
    .line 100
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 101
    .line 102
    const-string v1, "Either local file or shareable uri should be presented for successful shares"

    .line 103
    .line 104
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw v0

    .line 108
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 109
    .line 110
    const-string v1, "Mime-type should be provided for successful shares"

    .line 111
    .line 112
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    throw v0

    .line 116
    :cond_1
    return-object v4

    .line 117
    :cond_2
    new-instance v1, Ljava/lang/StringBuilder;

    .line 118
    .line 119
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 120
    .line 121
    .line 122
    iget-object v2, v0, Loyj;->m:Ljava/lang/Object;

    .line 123
    .line 124
    if-nez v2, :cond_3

    .line 125
    .line 126
    const-string v2, " image"

    .line 127
    .line 128
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    :cond_3
    iget-byte v2, v0, Loyj;->b:B

    .line 132
    .line 133
    and-int/lit8 v2, v2, 0x1

    .line 134
    .line 135
    if-nez v2, :cond_4

    .line 136
    .line 137
    const-string v2, " position"

    .line 138
    .line 139
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    :cond_4
    iget-object v2, v0, Loyj;->j:Ljava/lang/Object;

    .line 143
    .line 144
    if-nez v2, :cond_5

    .line 145
    .line 146
    const-string v2, " editorInfo"

    .line 147
    .line 148
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    :cond_5
    iget-byte v2, v0, Loyj;->b:B

    .line 152
    .line 153
    and-int/lit8 v2, v2, 0x2

    .line 154
    .line 155
    if-nez v2, :cond_6

    .line 156
    .line 157
    const-string v2, " incognito"

    .line 158
    .line 159
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 160
    .line 161
    .line 162
    :cond_6
    iget-object v2, v0, Loyj;->g:Ljava/lang/Object;

    .line 163
    .line 164
    if-nez v2, :cond_7

    .line 165
    .line 166
    const-string v2, " insertResult"

    .line 167
    .line 168
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 169
    .line 170
    .line 171
    :cond_7
    iget-byte v0, v0, Loyj;->b:B

    .line 172
    .line 173
    and-int/lit8 v0, v0, 0x4

    .line 174
    .line 175
    if-nez v0, :cond_8

    .line 176
    .line 177
    const-string v0, " contentTypeLabelRes"

    .line 178
    .line 179
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    :cond_8
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 183
    .line 184
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    const-string v2, "Missing required properties:"

    .line 189
    .line 190
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object v1

    .line 194
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    throw v0
.end method

.method public final h(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyj;->a:I

    .line 2
    .line 3
    iget-byte p1, p0, Loyj;->b:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Loyj;->b:B

    .line 9
    .line 10
    return-void
.end method

.method public final i(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Loyj;->i:Z

    .line 2
    .line 3
    iget-byte p1, p0, Loyj;->b:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Loyj;->b:B

    .line 9
    .line 10
    return-void
.end method

.method public final j(Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Loyj;->f:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final k(I)V
    .locals 0

    .line 1
    iput p1, p0, Loyj;->h:I

    .line 2
    .line 3
    iget-byte p1, p0, Loyj;->b:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Loyj;->b:B

    .line 9
    .line 10
    return-void
.end method

.method public final l(Landroid/net/Uri;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Loyj;->d:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final m(Lgtk;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lgtk;->a:Lozf;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    iput-object v0, p0, Loyj;->m:Ljava/lang/Object;

    .line 6
    .line 7
    iget v0, p1, Lgtk;->b:I

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Loyj;->k(I)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p1, Lgtk;->c:Landroid/view/inputmethod/EditorInfo;

    .line 13
    .line 14
    if-eqz v0, :cond_4

    .line 15
    .line 16
    iput-object v0, p0, Loyj;->j:Ljava/lang/Object;

    .line 17
    .line 18
    iget-boolean v0, p1, Lgtk;->d:Z

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Loyj;->i(Z)V

    .line 21
    .line 22
    .line 23
    iget v0, p1, Lgtk;->k:I

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Loyj;->h(I)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p1, Lgtk;->g:Lj$/util/Optional;

    .line 29
    .line 30
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    iput-object v0, p0, Loyj;->k:Ljava/lang/Object;

    .line 45
    .line 46
    :cond_0
    iget-object v0, p1, Lgtk;->h:Lj$/util/Optional;

    .line 47
    .line 48
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-eqz v1, :cond_1

    .line 53
    .line 54
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    iput-object v0, p0, Loyj;->n:Ljava/lang/Object;

    .line 63
    .line 64
    :cond_1
    iget-object v0, p1, Lgtk;->i:Lj$/util/Optional;

    .line 65
    .line 66
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    if-eqz v1, :cond_2

    .line 71
    .line 72
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    iput-object v0, p0, Loyj;->l:Ljava/lang/Object;

    .line 81
    .line 82
    :cond_2
    iget-object p1, p1, Lgtk;->j:Lj$/util/Optional;

    .line 83
    .line 84
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    if-eqz v0, :cond_3

    .line 89
    .line 90
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    iput-object p1, p0, Loyj;->c:Ljava/lang/Object;

    .line 99
    .line 100
    :cond_3
    return-void

    .line 101
    :cond_4
    new-instance p0, Ljava/lang/NullPointerException;

    .line 102
    .line 103
    const-string p1, "Null editorInfo"

    .line 104
    .line 105
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p0

    .line 109
    :cond_5
    new-instance p0, Ljava/lang/NullPointerException;

    .line 110
    .line 111
    const-string p1, "Null image"

    .line 112
    .line 113
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    throw p0
.end method
