.class public final Ltri;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private static A(Ljava/math/BigInteger;ZLjava/security/spec/EllipticCurve;)Ljava/math/BigInteger;
    .locals 10

    .line 1
    invoke-static {p2}, Lyjz;->d(Ljava/security/spec/EllipticCurve;)Ljava/math/BigInteger;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p2}, Ljava/security/spec/EllipticCurve;->getA()Ljava/math/BigInteger;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {p2}, Ljava/security/spec/EllipticCurve;->getB()Ljava/math/BigInteger;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-virtual {p0, p0}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v2, v1}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1, p0}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-virtual {p0, p2}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {p0, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-virtual {v0}, Ljava/math/BigInteger;->signum()I

    .line 34
    .line 35
    .line 36
    move-result p2

    .line 37
    const/4 v1, 0x1

    .line 38
    if-ne p2, v1, :cond_b

    .line 39
    .line 40
    invoke-virtual {p0, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    sget-object p2, Ljava/math/BigInteger;->ZERO:Ljava/math/BigInteger;

    .line 45
    .line 46
    invoke-virtual {p0, p2}, Ljava/math/BigInteger;->equals(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result p2

    .line 50
    const/4 v2, 0x0

    .line 51
    if-eqz p2, :cond_0

    .line 52
    .line 53
    sget-object p0, Ljava/math/BigInteger;->ZERO:Ljava/math/BigInteger;

    .line 54
    .line 55
    goto/16 :goto_4

    .line 56
    .line 57
    :cond_0
    invoke-virtual {v0, v2}, Ljava/math/BigInteger;->testBit(I)Z

    .line 58
    .line 59
    .line 60
    move-result p2

    .line 61
    if-eqz p2, :cond_1

    .line 62
    .line 63
    invoke-virtual {v0, v1}, Ljava/math/BigInteger;->testBit(I)Z

    .line 64
    .line 65
    .line 66
    move-result p2

    .line 67
    if-eqz p2, :cond_1

    .line 68
    .line 69
    sget-object p2, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 70
    .line 71
    invoke-virtual {v0, p2}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    const/4 v1, 0x2

    .line 76
    invoke-virtual {p2, v1}, Ljava/math/BigInteger;->shiftRight(I)Ljava/math/BigInteger;

    .line 77
    .line 78
    .line 79
    move-result-object p2

    .line 80
    invoke-virtual {p0, p2, v0}, Ljava/math/BigInteger;->modPow(Ljava/math/BigInteger;Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 81
    .line 82
    .line 83
    move-result-object p2

    .line 84
    move-object v3, p2

    .line 85
    goto/16 :goto_3

    .line 86
    .line 87
    :cond_1
    invoke-virtual {v0, v2}, Ljava/math/BigInteger;->testBit(I)Z

    .line 88
    .line 89
    .line 90
    move-result p2

    .line 91
    const/4 v3, 0x0

    .line 92
    if-eqz p2, :cond_8

    .line 93
    .line 94
    invoke-virtual {v0, v1}, Ljava/math/BigInteger;->testBit(I)Z

    .line 95
    .line 96
    .line 97
    move-result p2

    .line 98
    if-nez p2, :cond_8

    .line 99
    .line 100
    sget-object p2, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 101
    .line 102
    sget-object v3, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 103
    .line 104
    invoke-virtual {v0, v3}, Ljava/math/BigInteger;->subtract(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    invoke-virtual {v3, v1}, Ljava/math/BigInteger;->shiftRight(I)Ljava/math/BigInteger;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    move v4, v2

    .line 113
    :goto_0
    invoke-virtual {p2, p2}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 114
    .line 115
    .line 116
    move-result-object v5

    .line 117
    invoke-virtual {v5, p0}, Ljava/math/BigInteger;->subtract(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 118
    .line 119
    .line 120
    move-result-object v5

    .line 121
    invoke-virtual {v5, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 122
    .line 123
    .line 124
    move-result-object v5

    .line 125
    sget-object v6, Ljava/math/BigInteger;->ZERO:Ljava/math/BigInteger;

    .line 126
    .line 127
    invoke-virtual {v5, v6}, Ljava/math/BigInteger;->equals(Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    move-result v6

    .line 131
    if-nez v6, :cond_7

    .line 132
    .line 133
    invoke-virtual {v5, v3, v0}, Ljava/math/BigInteger;->modPow(Ljava/math/BigInteger;Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 134
    .line 135
    .line 136
    move-result-object v6

    .line 137
    sget-object v7, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 138
    .line 139
    invoke-virtual {v6, v7}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 140
    .line 141
    .line 142
    move-result-object v7

    .line 143
    invoke-virtual {v7, v0}, Ljava/math/BigInteger;->equals(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result v7

    .line 147
    if-eqz v7, :cond_4

    .line 148
    .line 149
    sget-object v3, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 150
    .line 151
    invoke-virtual {v0, v3}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    invoke-virtual {v3, v1}, Ljava/math/BigInteger;->shiftRight(I)Ljava/math/BigInteger;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    sget-object v3, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 160
    .line 161
    invoke-virtual {v1}, Ljava/math/BigInteger;->bitLength()I

    .line 162
    .line 163
    .line 164
    move-result v4

    .line 165
    add-int/lit8 v4, v4, -0x2

    .line 166
    .line 167
    move-object v6, p2

    .line 168
    :goto_1
    if-ltz v4, :cond_3

    .line 169
    .line 170
    invoke-virtual {v6, v3}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 171
    .line 172
    .line 173
    move-result-object v7

    .line 174
    invoke-virtual {v6, v6}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 175
    .line 176
    .line 177
    move-result-object v6

    .line 178
    invoke-virtual {v3, v3}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 179
    .line 180
    .line 181
    move-result-object v3

    .line 182
    invoke-virtual {v3, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    invoke-virtual {v3, v5}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 187
    .line 188
    .line 189
    move-result-object v3

    .line 190
    invoke-virtual {v6, v3}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 191
    .line 192
    .line 193
    move-result-object v3

    .line 194
    invoke-virtual {v3, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    invoke-virtual {v7, v7}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 199
    .line 200
    .line 201
    move-result-object v6

    .line 202
    invoke-virtual {v6, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 203
    .line 204
    .line 205
    move-result-object v6

    .line 206
    invoke-virtual {v1, v4}, Ljava/math/BigInteger;->testBit(I)Z

    .line 207
    .line 208
    .line 209
    move-result v7

    .line 210
    if-eqz v7, :cond_2

    .line 211
    .line 212
    invoke-virtual {v3, p2}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 213
    .line 214
    .line 215
    move-result-object v7

    .line 216
    invoke-virtual {v6, v5}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 217
    .line 218
    .line 219
    move-result-object v8

    .line 220
    invoke-virtual {v7, v8}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 221
    .line 222
    .line 223
    move-result-object v7

    .line 224
    invoke-virtual {v7, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 225
    .line 226
    .line 227
    move-result-object v7

    .line 228
    invoke-virtual {p2, v6}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 229
    .line 230
    .line 231
    move-result-object v6

    .line 232
    invoke-virtual {v6, v3}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 233
    .line 234
    .line 235
    move-result-object v3

    .line 236
    invoke-virtual {v3, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 237
    .line 238
    .line 239
    move-result-object v3

    .line 240
    move-object v6, v7

    .line 241
    goto :goto_2

    .line 242
    :cond_2
    move-object v9, v6

    .line 243
    move-object v6, v3

    .line 244
    move-object v3, v9

    .line 245
    :goto_2
    add-int/lit8 v4, v4, -0x1

    .line 246
    .line 247
    goto :goto_1

    .line 248
    :cond_3
    move-object v3, v6

    .line 249
    goto :goto_3

    .line 250
    :cond_4
    sget-object v5, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 251
    .line 252
    invoke-virtual {v6, v5}, Ljava/math/BigInteger;->equals(Ljava/lang/Object;)Z

    .line 253
    .line 254
    .line 255
    move-result v5

    .line 256
    const-string v6, "p is not prime"

    .line 257
    .line 258
    if-eqz v5, :cond_6

    .line 259
    .line 260
    sget-object v5, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 261
    .line 262
    invoke-virtual {p2, v5}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 263
    .line 264
    .line 265
    move-result-object p2

    .line 266
    add-int/2addr v4, v1

    .line 267
    const/16 v5, 0x80

    .line 268
    .line 269
    if-ne v4, v5, :cond_5

    .line 270
    .line 271
    const/16 v5, 0x50

    .line 272
    .line 273
    invoke-virtual {v0, v5}, Ljava/math/BigInteger;->isProbablePrime(I)Z

    .line 274
    .line 275
    .line 276
    move-result v5

    .line 277
    if-nez v5, :cond_5

    .line 278
    .line 279
    new-instance p0, Ljava/security/InvalidAlgorithmParameterException;

    .line 280
    .line 281
    invoke-direct {p0, v6}, Ljava/security/InvalidAlgorithmParameterException;-><init>(Ljava/lang/String;)V

    .line 282
    .line 283
    .line 284
    throw p0

    .line 285
    :cond_5
    goto/16 :goto_0

    .line 286
    .line 287
    :cond_6
    new-instance p0, Ljava/security/InvalidAlgorithmParameterException;

    .line 288
    .line 289
    invoke-direct {p0, v6}, Ljava/security/InvalidAlgorithmParameterException;-><init>(Ljava/lang/String;)V

    .line 290
    .line 291
    .line 292
    throw p0

    .line 293
    :cond_7
    move-object p0, p2

    .line 294
    goto :goto_4

    .line 295
    :cond_8
    :goto_3
    if-eqz v3, :cond_9

    .line 296
    .line 297
    invoke-virtual {v3, v3}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 298
    .line 299
    .line 300
    move-result-object p2

    .line 301
    invoke-virtual {p2, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 302
    .line 303
    .line 304
    move-result-object p2

    .line 305
    invoke-virtual {p2, p0}, Ljava/math/BigInteger;->compareTo(Ljava/math/BigInteger;)I

    .line 306
    .line 307
    .line 308
    move-result p0

    .line 309
    if-eqz p0, :cond_9

    .line 310
    .line 311
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 312
    .line 313
    const-string p1, "Could not find a modular square root"

    .line 314
    .line 315
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    throw p0

    .line 319
    :cond_9
    move-object p0, v3

    .line 320
    :goto_4
    invoke-virtual {p0, v2}, Ljava/math/BigInteger;->testBit(I)Z

    .line 321
    .line 322
    .line 323
    move-result p2

    .line 324
    if-eq p1, p2, :cond_a

    .line 325
    .line 326
    invoke-virtual {v0, p0}, Ljava/math/BigInteger;->subtract(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    invoke-virtual {p0, v0}, Ljava/math/BigInteger;->mod(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    :cond_a
    return-object p0

    .line 335
    :cond_b
    new-instance p0, Ljava/security/InvalidAlgorithmParameterException;

    .line 336
    .line 337
    const-string p1, "p must be positive"

    .line 338
    .line 339
    invoke-direct {p0, p1}, Ljava/security/InvalidAlgorithmParameterException;-><init>(Ljava/lang/String;)V

    .line 340
    .line 341
    .line 342
    throw p0
.end method

.method public static final a(Landroid/text/SpannableStringBuilder;Ljava/lang/CharSequence;)V
    .locals 5

    .line 1
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/4 v0, 0x0

    .line 12
    const/4 v1, 0x1

    .line 13
    invoke-static {p0, p1, v0, v1}, Lacyo;->ab(Ljava/lang/CharSequence;Ljava/lang/String;IZ)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    :goto_0
    if-ltz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Landroid/text/SpannableStringBuilder;->length()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    add-int/2addr v3, v0

    .line 28
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    new-instance v3, Landroid/text/style/StyleSpan;

    .line 33
    .line 34
    invoke-direct {v3, v1}, Landroid/text/style/StyleSpan;-><init>(I)V

    .line 35
    .line 36
    .line 37
    const/16 v4, 0x21

    .line 38
    .line 39
    invoke-virtual {p0, v3, v0, v2, v4}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    add-int/2addr v0, v2

    .line 47
    invoke-static {p0, p1, v0, v1}, Lacyo;->ab(Ljava/lang/CharSequence;Ljava/lang/String;IZ)I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    return-void
.end method

.method public static final b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
    .locals 4

    .line 1
    instance-of v0, p0, Landroid/text/Spanned;

    .line 2
    .line 3
    const-string v1, " "

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    sget-object v0, Lcom/google/android/libraries/inputmethod/widgets/text/SnippetTextView;->a:Laday;

    .line 12
    .line 13
    invoke-virtual {v0, p0, v1}, Laday;->a(Ljava/lang/CharSequence;Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_1

    .line 18
    :cond_0
    new-instance v0, Landroid/text/SpannableStringBuilder;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Lcom/google/android/libraries/inputmethod/widgets/text/SnippetTextView;->a:Laday;

    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/text/SpannableStringBuilder;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {p0, v2}, Laday;->g(Ljava/lang/CharSequence;)Ladah;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-static {p0}, Lzyr;->f(Ladah;)Ljava/util/List;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-static {p0}, Lzws;->aY(Ljava/lang/Iterable;)Ljava/util/List;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    if-eqz v2, :cond_1

    .line 50
    .line 51
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    check-cast v2, Ladas;

    .line 56
    .line 57
    invoke-interface {v2}, Ladas;->c()Laczp;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    iget v3, v3, Laczn;->a:I

    .line 62
    .line 63
    invoke-interface {v2}, Ladas;->c()Laczp;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    iget v2, v2, Laczn;->b:I

    .line 68
    .line 69
    add-int/lit8 v2, v2, 0x1

    .line 70
    .line 71
    invoke-virtual {v0, v3, v2, v1}, Landroid/text/SpannableStringBuilder;->replace(IILjava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_1
    move-object p0, v0

    .line 76
    :goto_1
    return-object p0
.end method

.method public static c(Ljava/lang/Iterable;)Ljava/nio/ByteBuffer;
    .locals 9

    .line 1
    const-string v0, "Buffer underflow. A message may have an invalid serialized form or has been concurrently modified."

    .line 2
    .line 3
    const-string v1, "ProtoLiteUtil"

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    const-wide/16 v3, 0x0

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    move v6, v5

    .line 13
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v7

    .line 17
    if-eqz v7, :cond_0

    .line 18
    .line 19
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v7

    .line 23
    check-cast v7, Laayi;

    .line 24
    .line 25
    invoke-interface {v7}, Laayi;->m()I

    .line 26
    .line 27
    .line 28
    move-result v7

    .line 29
    add-int/lit8 v7, v7, 0xc

    .line 30
    .line 31
    int-to-long v7, v7

    .line 32
    add-long/2addr v3, v7

    .line 33
    add-int/lit8 v6, v6, 0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    if-eqz v6, :cond_5

    .line 37
    .line 38
    long-to-int v2, v3

    .line 39
    const/4 v6, 0x0

    .line 40
    :try_start_0
    invoke-static {v2}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 41
    .line 42
    .line 43
    move-result-object v2
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_3

    .line 44
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->array()[B

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-eqz v4, :cond_1

    .line 57
    .line 58
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    check-cast v4, Laayi;

    .line 63
    .line 64
    invoke-interface {v4}, Laayi;->m()I

    .line 65
    .line 66
    .line 67
    move-result v7

    .line 68
    :try_start_1
    invoke-virtual {v2, v7}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;
    :try_end_1
    .catch Ljava/nio/BufferOverflowException; {:try_start_1 .. :try_end_1} :catch_2

    .line 69
    .line 70
    .line 71
    add-int/lit8 v5, v5, 0x4

    .line 72
    .line 73
    :try_start_2
    new-instance v8, Laawl;

    .line 74
    .line 75
    invoke-direct {v8, v3, v5, v7}, Laawl;-><init>([BII)V

    .line 76
    .line 77
    .line 78
    invoke-interface {v4, v8}, Laayi;->O(Laawo;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 79
    .line 80
    .line 81
    goto :goto_2

    .line 82
    :catch_0
    move-exception v4

    .line 83
    const-string v8, "Exception while writing to buffer."

    .line 84
    .line 85
    invoke-static {v1, v8, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 86
    .line 87
    .line 88
    :goto_2
    :try_start_3
    invoke-virtual {v2, v3, v5, v7}, Ljava/nio/ByteBuffer;->put([BII)Ljava/nio/ByteBuffer;
    :try_end_3
    .catch Ljava/nio/BufferOverflowException; {:try_start_3 .. :try_end_3} :catch_1

    .line 89
    .line 90
    .line 91
    add-int/2addr v5, v7

    .line 92
    sub-int v4, v5, v7

    .line 93
    .line 94
    new-instance v8, Ljava/util/zip/CRC32;

    .line 95
    .line 96
    invoke-direct {v8}, Ljava/util/zip/CRC32;-><init>()V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v8, v3, v4, v7}, Ljava/util/zip/CRC32;->update([BII)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v8}, Ljava/util/zip/CRC32;->getValue()J

    .line 103
    .line 104
    .line 105
    move-result-wide v7

    .line 106
    invoke-virtual {v2, v7, v8}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 107
    .line 108
    .line 109
    add-int/lit8 v5, v5, 0x8

    .line 110
    .line 111
    goto :goto_1

    .line 112
    :catch_1
    move-exception p0

    .line 113
    invoke-static {v1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 114
    .line 115
    .line 116
    return-object v6

    .line 117
    :catch_2
    move-exception p0

    .line 118
    invoke-static {v1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 119
    .line 120
    .line 121
    goto :goto_4

    .line 122
    :cond_1
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 123
    .line 124
    .line 125
    move-object v6, v2

    .line 126
    goto :goto_4

    .line 127
    :catch_3
    move-exception p0

    .line 128
    const-wide/32 v7, 0x40000000

    .line 129
    .line 130
    .line 131
    cmp-long v0, v3, v7

    .line 132
    .line 133
    const/4 v2, 0x1

    .line 134
    if-lez v0, :cond_2

    .line 135
    .line 136
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 137
    .line 138
    long-to-double v3, v3

    .line 139
    const-wide/high16 v7, 0x41d0000000000000L    # 1.073741824E9

    .line 140
    .line 141
    div-double/2addr v3, v7

    .line 142
    invoke-static {v3, v4}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    new-array v4, v2, [Ljava/lang/Object;

    .line 147
    .line 148
    aput-object v3, v4, v5

    .line 149
    .line 150
    const-string v3, "%.2fGB"

    .line 151
    .line 152
    invoke-static {v0, v3, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    goto :goto_3

    .line 157
    :cond_2
    const-wide/32 v7, 0x100000

    .line 158
    .line 159
    .line 160
    cmp-long v0, v3, v7

    .line 161
    .line 162
    if-lez v0, :cond_3

    .line 163
    .line 164
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 165
    .line 166
    long-to-double v3, v3

    .line 167
    const-wide/high16 v7, 0x4130000000000000L    # 1048576.0

    .line 168
    .line 169
    div-double/2addr v3, v7

    .line 170
    invoke-static {v3, v4}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 171
    .line 172
    .line 173
    move-result-object v3

    .line 174
    new-array v4, v2, [Ljava/lang/Object;

    .line 175
    .line 176
    aput-object v3, v4, v5

    .line 177
    .line 178
    const-string v3, "%.2fMB"

    .line 179
    .line 180
    invoke-static {v0, v3, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    goto :goto_3

    .line 185
    :cond_3
    const-wide/16 v7, 0x400

    .line 186
    .line 187
    cmp-long v0, v3, v7

    .line 188
    .line 189
    if-lez v0, :cond_4

    .line 190
    .line 191
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 192
    .line 193
    long-to-double v3, v3

    .line 194
    const-wide/high16 v7, 0x4090000000000000L    # 1024.0

    .line 195
    .line 196
    div-double/2addr v3, v7

    .line 197
    invoke-static {v3, v4}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 198
    .line 199
    .line 200
    move-result-object v3

    .line 201
    new-array v4, v2, [Ljava/lang/Object;

    .line 202
    .line 203
    aput-object v3, v4, v5

    .line 204
    .line 205
    const-string v3, "%.2fKB"

    .line 206
    .line 207
    invoke-static {v0, v3, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    goto :goto_3

    .line 212
    :cond_4
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 213
    .line 214
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 215
    .line 216
    .line 217
    move-result-object v3

    .line 218
    new-array v4, v2, [Ljava/lang/Object;

    .line 219
    .line 220
    aput-object v3, v4, v5

    .line 221
    .line 222
    const-string v3, "%d Bytes"

    .line 223
    .line 224
    invoke-static {v0, v3, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    :goto_3
    new-array v2, v2, [Ljava/lang/Object;

    .line 229
    .line 230
    aput-object v0, v2, v5

    .line 231
    .line 232
    const-string v0, "Too big to serialize, %s"

    .line 233
    .line 234
    invoke-static {v0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    invoke-static {v1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 239
    .line 240
    .line 241
    goto :goto_4

    .line 242
    :cond_5
    invoke-static {v5}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 243
    .line 244
    .line 245
    move-result-object v6

    .line 246
    :goto_4
    return-object v6
.end method

.method public static d(Ljava/nio/ByteBuffer;Ljava/lang/Class;Laayo;)Ljava/util/List;
    .locals 14

    .line 1
    const-string v1, "ProtoLiteUtil"

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/Class;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v2

    .line 7
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->limit()I

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    new-instance v4, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->limit()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    div-int/lit16 v0, v0, 0x3e8

    .line 18
    .line 19
    const/4 v5, 0x1

    .line 20
    add-int/2addr v0, v5

    .line 21
    invoke-direct {v4, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 22
    .line 23
    .line 24
    :goto_0
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->position()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-ge v0, v3, :cond_4

    .line 29
    .line 30
    const/4 v6, 0x0

    .line 31
    const/4 v7, 0x0

    .line 32
    :try_start_0
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 33
    .line 34
    .line 35
    move-result v8
    :try_end_0
    .catch Ljava/nio/BufferUnderflowException; {:try_start_0 .. :try_end_0} :catch_1

    .line 36
    const/4 v0, 0x2

    .line 37
    if-gez v8, :cond_0

    .line 38
    .line 39
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    new-array v0, v0, [Ljava/lang/Object;

    .line 44
    .line 45
    aput-object p0, v0, v7

    .line 46
    .line 47
    aput-object v2, v0, v5

    .line 48
    .line 49
    const-string p0, "Invalid message size: %d. May have given the wrong message type: %s"

    .line 50
    .line 51
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-static {v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 56
    .line 57
    .line 58
    goto/16 :goto_2

    .line 59
    .line 60
    :cond_0
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->position()I

    .line 61
    .line 62
    .line 63
    move-result v9

    .line 64
    add-int/2addr v9, v8

    .line 65
    add-int/lit8 v9, v9, 0x8

    .line 66
    .line 67
    if-ge v3, v9, :cond_1

    .line 68
    .line 69
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    new-array v0, v0, [Ljava/lang/Object;

    .line 74
    .line 75
    aput-object p0, v0, v7

    .line 76
    .line 77
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    aput-object p0, v0, v5

    .line 82
    .line 83
    const-string p0, "Invalid message size: %d (buffer end is %d)"

    .line 84
    .line 85
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-static {v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 90
    .line 91
    .line 92
    return-object v4

    .line 93
    :cond_1
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->position()I

    .line 94
    .line 95
    .line 96
    move-result v9

    .line 97
    add-int/2addr v9, v8

    .line 98
    invoke-virtual {p0, v9}, Ljava/nio/ByteBuffer;->getLong(I)J

    .line 99
    .line 100
    .line 101
    move-result-wide v9

    .line 102
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->array()[B

    .line 103
    .line 104
    .line 105
    move-result-object v11

    .line 106
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->arrayOffset()I

    .line 107
    .line 108
    .line 109
    move-result v12

    .line 110
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->position()I

    .line 111
    .line 112
    .line 113
    move-result v13

    .line 114
    add-int/2addr v12, v13

    .line 115
    new-instance v13, Ljava/util/zip/CRC32;

    .line 116
    .line 117
    invoke-direct {v13}, Ljava/util/zip/CRC32;-><init>()V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v13, v11, v12, v8}, Ljava/util/zip/CRC32;->update([BII)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v13}, Ljava/util/zip/CRC32;->getValue()J

    .line 124
    .line 125
    .line 126
    move-result-wide v11

    .line 127
    cmp-long v13, v11, v9

    .line 128
    .line 129
    if-nez v13, :cond_2

    .line 130
    .line 131
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->array()[B

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->arrayOffset()I

    .line 136
    .line 137
    .line 138
    move-result v7

    .line 139
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->position()I

    .line 140
    .line 141
    .line 142
    move-result v9

    .line 143
    add-int/2addr v7, v9

    .line 144
    :try_start_1
    sget-object v9, Laawt;->a:Laawt;

    .line 145
    .line 146
    move-object/from16 v13, p2

    .line 147
    .line 148
    invoke-interface {v13, v0, v7, v8, v9}, Laayo;->k([BIILaawt;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v0
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    .line 152
    goto :goto_1

    .line 153
    :catch_0
    move-exception v0

    .line 154
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v7

    .line 158
    const-string v9, "Cannot deserialize message of type "

    .line 159
    .line 160
    invoke-virtual {v9, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v7

    .line 164
    invoke-static {v1, v7, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 165
    .line 166
    .line 167
    move-object v0, v6

    .line 168
    :goto_1
    if-eqz v0, :cond_3

    .line 169
    .line 170
    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 171
    .line 172
    .line 173
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->position()I

    .line 174
    .line 175
    .line 176
    move-result v0

    .line 177
    add-int/2addr v0, v8

    .line 178
    add-int/lit8 v0, v0, 0x8

    .line 179
    .line 180
    invoke-virtual {p0, v0}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 181
    .line 182
    .line 183
    goto/16 :goto_0

    .line 184
    .line 185
    :cond_2
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    new-array v0, v0, [Ljava/lang/Object;

    .line 190
    .line 191
    aput-object p0, v0, v7

    .line 192
    .line 193
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    aput-object p0, v0, v5

    .line 198
    .line 199
    const-string p0, "Corrupt protobuf data, expected CRC: %d computed CRC: %d"

    .line 200
    .line 201
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    invoke-static {v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 206
    .line 207
    .line 208
    goto :goto_3

    .line 209
    :catch_1
    move-exception v0

    .line 210
    move-object p0, v0

    .line 211
    new-array v0, v5, [Ljava/lang/Object;

    .line 212
    .line 213
    aput-object v2, v0, v7

    .line 214
    .line 215
    const-string v2, "Buffer underflow. May have given the wrong message type: %s"

    .line 216
    .line 217
    invoke-static {v2, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-static {v1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 222
    .line 223
    .line 224
    :cond_3
    :goto_2
    move-object v4, v6

    .line 225
    :cond_4
    :goto_3
    return-object v4
.end method

.method public static e(Ljava/lang/Object;)Landroid/animation/ObjectAnimator;
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [F

    .line 3
    .line 4
    const/high16 v1, 0x3f800000    # 1.0f

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    aput v1, v0, v2

    .line 8
    .line 9
    const-string v1, "growScale"

    .line 10
    .line 11
    invoke-static {p0, v1, v0}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object v0, Ltvn;->a:Landroid/view/animation/Interpolator;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 18
    .line 19
    .line 20
    const-wide/16 v0, 0x1f4

    .line 21
    .line 22
    invoke-virtual {p0, v0, v1}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 23
    .line 24
    .line 25
    return-object p0
.end method

.method public static f(Ljava/lang/Object;)Landroid/animation/ObjectAnimator;
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [F

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x0

    .line 6
    aput v1, v0, v2

    .line 7
    .line 8
    const-string v1, "growScale"

    .line 9
    .line 10
    invoke-static {p0, v1, v0}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    sget-object v0, Ltvn;->a:Landroid/view/animation/Interpolator;

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 17
    .line 18
    .line 19
    const-wide/16 v0, 0x1f4

    .line 20
    .line 21
    invoke-virtual {p0, v0, v1}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 22
    .line 23
    .line 24
    return-object p0
.end method

.method public static g([B[B)[B
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    array-length v2, v0

    .line 6
    const/16 v3, 0x20

    .line 7
    .line 8
    if-ne v2, v3, :cond_d

    .line 9
    .line 10
    const/16 v2, 0xb

    .line 11
    .line 12
    new-array v4, v2, [J

    .line 13
    .line 14
    invoke-static {v0, v3}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const/4 v5, 0x0

    .line 19
    aget-byte v6, v0, v5

    .line 20
    .line 21
    and-int/lit16 v6, v6, 0xf8

    .line 22
    .line 23
    int-to-byte v6, v6

    .line 24
    aput-byte v6, v0, v5

    .line 25
    .line 26
    const/16 v6, 0x1f

    .line 27
    .line 28
    aget-byte v7, v0, v6

    .line 29
    .line 30
    and-int/lit8 v7, v7, 0x7f

    .line 31
    .line 32
    int-to-byte v8, v7

    .line 33
    aput-byte v8, v0, v6

    .line 34
    .line 35
    or-int/lit8 v7, v7, 0x40

    .line 36
    .line 37
    int-to-byte v7, v7

    .line 38
    aput-byte v7, v0, v6

    .line 39
    .line 40
    sget-object v7, Lyjx;->a:[[B

    .line 41
    .line 42
    array-length v7, v1

    .line 43
    if-ne v7, v3, :cond_c

    .line 44
    .line 45
    invoke-static {v1, v3}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 46
    .line 47
    .line 48
    move-result-object v7

    .line 49
    aget-byte v8, v7, v6

    .line 50
    .line 51
    and-int/lit8 v8, v8, 0x7f

    .line 52
    .line 53
    int-to-byte v8, v8

    .line 54
    aput-byte v8, v7, v6

    .line 55
    .line 56
    move v6, v5

    .line 57
    :goto_0
    const/4 v8, 0x7

    .line 58
    if-ge v6, v8, :cond_1

    .line 59
    .line 60
    sget-object v8, Lyjx;->a:[[B

    .line 61
    .line 62
    aget-object v9, v8, v6

    .line 63
    .line 64
    invoke-static {v9, v7}, Ljava/security/MessageDigest;->isEqual([B[B)Z

    .line 65
    .line 66
    .line 67
    move-result v9

    .line 68
    if-nez v9, :cond_0

    .line 69
    .line 70
    add-int/lit8 v6, v6, 0x1

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_0
    new-instance v0, Ljava/security/InvalidKeyException;

    .line 74
    .line 75
    aget-object v1, v8, v6

    .line 76
    .line 77
    invoke-static {v1}, Ltri;->j([B)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    const-string v2, "Banned public key: "

    .line 82
    .line 83
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    invoke-direct {v0, v1}, Ljava/security/InvalidKeyException;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    throw v0

    .line 91
    :cond_1
    sget-object v6, Lyka;->a:[I

    .line 92
    .line 93
    const/16 v6, 0xa

    .line 94
    .line 95
    new-array v8, v6, [J

    .line 96
    .line 97
    move v9, v5

    .line 98
    :goto_1
    const/16 v10, 0x8

    .line 99
    .line 100
    if-ge v9, v6, :cond_2

    .line 101
    .line 102
    sget-object v11, Lyka;->a:[I

    .line 103
    .line 104
    aget v11, v11, v9

    .line 105
    .line 106
    aget-byte v12, v7, v11

    .line 107
    .line 108
    and-int/lit16 v12, v12, 0xff

    .line 109
    .line 110
    add-int/lit8 v13, v11, 0x1

    .line 111
    .line 112
    aget-byte v13, v7, v13

    .line 113
    .line 114
    and-int/lit16 v13, v13, 0xff

    .line 115
    .line 116
    int-to-long v13, v13

    .line 117
    shl-long/2addr v13, v10

    .line 118
    add-int/lit8 v10, v11, 0x2

    .line 119
    .line 120
    aget-byte v10, v7, v10

    .line 121
    .line 122
    and-int/lit16 v10, v10, 0xff

    .line 123
    .line 124
    add-int/lit8 v11, v11, 0x3

    .line 125
    .line 126
    aget-byte v11, v7, v11

    .line 127
    .line 128
    and-int/lit16 v11, v11, 0xff

    .line 129
    .line 130
    sget-object v15, Lyka;->b:[I

    .line 131
    .line 132
    aget v15, v15, v9

    .line 133
    .line 134
    int-to-long v2, v10

    .line 135
    move/from16 p0, v5

    .line 136
    .line 137
    int-to-long v5, v12

    .line 138
    or-long/2addr v5, v13

    .line 139
    int-to-long v10, v11

    .line 140
    const/16 v12, 0x10

    .line 141
    .line 142
    shl-long/2addr v2, v12

    .line 143
    or-long/2addr v5, v2

    .line 144
    const/16 v2, 0x18

    .line 145
    .line 146
    shl-long/2addr v10, v2

    .line 147
    or-long/2addr v5, v10

    .line 148
    shr-long/2addr v5, v15

    .line 149
    sget-object v2, Lyka;->c:[I

    .line 150
    .line 151
    and-int/lit8 v3, v9, 0x1

    .line 152
    .line 153
    aget v2, v2, v3

    .line 154
    .line 155
    int-to-long v2, v2

    .line 156
    and-long/2addr v5, v2

    .line 157
    aput-wide v5, v8, v9

    .line 158
    .line 159
    add-int/lit8 v9, v9, 0x1

    .line 160
    .line 161
    const/16 v6, 0xa

    .line 162
    .line 163
    move/from16 v5, p0

    .line 164
    .line 165
    goto :goto_1

    .line 166
    :cond_2
    move/from16 p0, v5

    .line 167
    .line 168
    const/16 v2, 0x13

    .line 169
    .line 170
    new-array v3, v2, [J

    .line 171
    .line 172
    new-array v5, v2, [J

    .line 173
    .line 174
    const-wide/16 v6, 0x1

    .line 175
    .line 176
    aput-wide v6, v5, p0

    .line 177
    .line 178
    new-array v9, v2, [J

    .line 179
    .line 180
    aput-wide v6, v9, p0

    .line 181
    .line 182
    new-array v11, v2, [J

    .line 183
    .line 184
    new-array v12, v2, [J

    .line 185
    .line 186
    new-array v13, v2, [J

    .line 187
    .line 188
    aput-wide v6, v13, p0

    .line 189
    .line 190
    new-array v14, v2, [J

    .line 191
    .line 192
    new-array v15, v2, [J

    .line 193
    .line 194
    aput-wide v6, v15, p0

    .line 195
    .line 196
    const/16 v7, 0xa

    .line 197
    .line 198
    move/from16 v6, p0

    .line 199
    .line 200
    invoke-static {v8, v6, v3, v6, v7}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 201
    .line 202
    .line 203
    const/4 v6, 0x0

    .line 204
    const/16 v7, 0x20

    .line 205
    .line 206
    :goto_2
    if-ge v6, v7, :cond_4

    .line 207
    .line 208
    rsub-int/lit8 v16, v6, 0x1f

    .line 209
    .line 210
    aget-byte v7, v0, v16

    .line 211
    .line 212
    and-int/lit16 v7, v7, 0xff

    .line 213
    .line 214
    move-object/from16 v17, v15

    .line 215
    .line 216
    move-object v15, v14

    .line 217
    move-object v14, v13

    .line 218
    move-object v13, v12

    .line 219
    move-object v12, v11

    .line 220
    move-object v11, v9

    .line 221
    const/4 v9, 0x0

    .line 222
    :goto_3
    if-ge v9, v10, :cond_3

    .line 223
    .line 224
    rsub-int/lit8 v16, v9, 0x7

    .line 225
    .line 226
    shr-int v16, v7, v16

    .line 227
    .line 228
    and-int/lit8 v10, v16, 0x1

    .line 229
    .line 230
    invoke-static {v11, v3, v10}, Lyjx;->a([J[JI)V

    .line 231
    .line 232
    .line 233
    invoke-static {v12, v5, v10}, Lyjx;->a([J[JI)V

    .line 234
    .line 235
    .line 236
    move-object/from16 v16, v0

    .line 237
    .line 238
    const/16 v0, 0xa

    .line 239
    .line 240
    invoke-static {v11, v0}, Ljava/util/Arrays;->copyOf([JI)[J

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    new-array v0, v2, [J

    .line 245
    .line 246
    move/from16 v18, v6

    .line 247
    .line 248
    new-array v6, v2, [J

    .line 249
    .line 250
    move/from16 v19, v7

    .line 251
    .line 252
    new-array v7, v2, [J

    .line 253
    .line 254
    move/from16 v20, v9

    .line 255
    .line 256
    new-array v9, v2, [J

    .line 257
    .line 258
    move-object/from16 v21, v4

    .line 259
    .line 260
    new-array v4, v2, [J

    .line 261
    .line 262
    move/from16 v22, v10

    .line 263
    .line 264
    new-array v10, v2, [J

    .line 265
    .line 266
    move-object/from16 v23, v0

    .line 267
    .line 268
    new-array v0, v2, [J

    .line 269
    .line 270
    invoke-static {v11, v11, v12}, Lyka;->i([J[J[J)V

    .line 271
    .line 272
    .line 273
    invoke-static {v12, v1, v12}, Lyka;->h([J[J[J)V

    .line 274
    .line 275
    .line 276
    const/16 v1, 0xa

    .line 277
    .line 278
    invoke-static {v3, v1}, Ljava/util/Arrays;->copyOf([JI)[J

    .line 279
    .line 280
    .line 281
    move-result-object v2

    .line 282
    invoke-static {v3, v3, v5}, Lyka;->i([J[J[J)V

    .line 283
    .line 284
    .line 285
    invoke-static {v5, v2, v5}, Lyka;->h([J[J[J)V

    .line 286
    .line 287
    .line 288
    invoke-static {v9, v3, v12}, Lyka;->b([J[J[J)V

    .line 289
    .line 290
    .line 291
    invoke-static {v4, v11, v5}, Lyka;->b([J[J[J)V

    .line 292
    .line 293
    .line 294
    invoke-static {v9}, Lyka;->e([J)V

    .line 295
    .line 296
    .line 297
    invoke-static {v9}, Lyka;->d([J)V

    .line 298
    .line 299
    .line 300
    invoke-static {v4}, Lyka;->e([J)V

    .line 301
    .line 302
    .line 303
    invoke-static {v4}, Lyka;->d([J)V

    .line 304
    .line 305
    .line 306
    move-object/from16 v24, v3

    .line 307
    .line 308
    const/4 v3, 0x0

    .line 309
    invoke-static {v9, v3, v2, v3, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 310
    .line 311
    .line 312
    invoke-static {v9, v9, v4}, Lyka;->i([J[J[J)V

    .line 313
    .line 314
    .line 315
    invoke-static {v4, v2, v4}, Lyka;->h([J[J[J)V

    .line 316
    .line 317
    .line 318
    invoke-static {v0, v9}, Lyka;->g([J[J)V

    .line 319
    .line 320
    .line 321
    invoke-static {v10, v4}, Lyka;->g([J[J)V

    .line 322
    .line 323
    .line 324
    invoke-static {v4, v10, v8}, Lyka;->b([J[J[J)V

    .line 325
    .line 326
    .line 327
    invoke-static {v4}, Lyka;->e([J)V

    .line 328
    .line 329
    .line 330
    invoke-static {v4}, Lyka;->d([J)V

    .line 331
    .line 332
    .line 333
    invoke-static {v0, v3, v13, v3, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 334
    .line 335
    .line 336
    invoke-static {v4, v3, v14, v3, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 337
    .line 338
    .line 339
    invoke-static {v6, v11}, Lyka;->g([J[J)V

    .line 340
    .line 341
    .line 342
    invoke-static {v7, v12}, Lyka;->g([J[J)V

    .line 343
    .line 344
    .line 345
    invoke-static {v15, v6, v7}, Lyka;->b([J[J[J)V

    .line 346
    .line 347
    .line 348
    invoke-static {v15}, Lyka;->e([J)V

    .line 349
    .line 350
    .line 351
    invoke-static {v15}, Lyka;->d([J)V

    .line 352
    .line 353
    .line 354
    invoke-static {v7, v6, v7}, Lyka;->h([J[J[J)V

    .line 355
    .line 356
    .line 357
    const/16 v0, 0x12

    .line 358
    .line 359
    const-wide/16 v2, 0x0

    .line 360
    .line 361
    move-object/from16 v4, v23

    .line 362
    .line 363
    invoke-static {v4, v1, v0, v2, v3}, Ljava/util/Arrays;->fill([JIIJ)V

    .line 364
    .line 365
    .line 366
    const-wide/32 v0, 0x1db41

    .line 367
    .line 368
    .line 369
    invoke-static {v4, v7, v0, v1}, Lyka;->f([J[JJ)V

    .line 370
    .line 371
    .line 372
    invoke-static {v4}, Lyka;->d([J)V

    .line 373
    .line 374
    .line 375
    invoke-static {v4, v4, v6}, Lyka;->i([J[J[J)V

    .line 376
    .line 377
    .line 378
    move-object/from16 v0, v17

    .line 379
    .line 380
    invoke-static {v0, v7, v4}, Lyka;->b([J[J[J)V

    .line 381
    .line 382
    .line 383
    invoke-static {v0}, Lyka;->e([J)V

    .line 384
    .line 385
    .line 386
    invoke-static {v0}, Lyka;->d([J)V

    .line 387
    .line 388
    .line 389
    move/from16 v1, v22

    .line 390
    .line 391
    invoke-static {v15, v13, v1}, Lyjx;->a([J[JI)V

    .line 392
    .line 393
    .line 394
    invoke-static {v0, v14, v1}, Lyjx;->a([J[JI)V

    .line 395
    .line 396
    .line 397
    add-int/lit8 v9, v20, 0x1

    .line 398
    .line 399
    move-object v1, v14

    .line 400
    move-object v14, v5

    .line 401
    move-object v5, v1

    .line 402
    move-object v1, v15

    .line 403
    move-object v15, v11

    .line 404
    move-object v11, v1

    .line 405
    move-object/from16 v17, v12

    .line 406
    .line 407
    move-object v3, v13

    .line 408
    move/from16 v6, v18

    .line 409
    .line 410
    move/from16 v7, v19

    .line 411
    .line 412
    move-object/from16 v4, v21

    .line 413
    .line 414
    move-object/from16 v13, v24

    .line 415
    .line 416
    const/16 v2, 0x13

    .line 417
    .line 418
    const/16 v10, 0x8

    .line 419
    .line 420
    move-object v12, v0

    .line 421
    move-object/from16 v0, v16

    .line 422
    .line 423
    goto/16 :goto_3

    .line 424
    .line 425
    :cond_3
    move-object/from16 v16, v0

    .line 426
    .line 427
    move/from16 v18, v6

    .line 428
    .line 429
    move-object/from16 v0, v17

    .line 430
    .line 431
    add-int/lit8 v6, v18, 0x1

    .line 432
    .line 433
    move-object v9, v11

    .line 434
    move-object v11, v12

    .line 435
    move-object v12, v13

    .line 436
    move-object v13, v14

    .line 437
    move-object v14, v15

    .line 438
    const/16 v2, 0x13

    .line 439
    .line 440
    const/16 v10, 0x8

    .line 441
    .line 442
    move-object v15, v0

    .line 443
    move-object/from16 v0, v16

    .line 444
    .line 445
    const/16 v7, 0x20

    .line 446
    .line 447
    goto/16 :goto_2

    .line 448
    .line 449
    :cond_4
    move-object/from16 v21, v4

    .line 450
    .line 451
    const/16 v0, 0xa

    .line 452
    .line 453
    new-array v1, v0, [J

    .line 454
    .line 455
    new-array v2, v0, [J

    .line 456
    .line 457
    new-array v4, v0, [J

    .line 458
    .line 459
    new-array v6, v0, [J

    .line 460
    .line 461
    new-array v7, v0, [J

    .line 462
    .line 463
    new-array v10, v0, [J

    .line 464
    .line 465
    new-array v12, v0, [J

    .line 466
    .line 467
    new-array v13, v0, [J

    .line 468
    .line 469
    new-array v14, v0, [J

    .line 470
    .line 471
    new-array v15, v0, [J

    .line 472
    .line 473
    move-object/from16 v16, v3

    .line 474
    .line 475
    new-array v3, v0, [J

    .line 476
    .line 477
    invoke-static {v2, v11}, Lyka;->g([J[J)V

    .line 478
    .line 479
    .line 480
    invoke-static {v3, v2}, Lyka;->g([J[J)V

    .line 481
    .line 482
    .line 483
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 484
    .line 485
    .line 486
    invoke-static {v4, v15, v11}, Lyka;->a([J[J[J)V

    .line 487
    .line 488
    .line 489
    invoke-static {v6, v4, v2}, Lyka;->a([J[J[J)V

    .line 490
    .line 491
    .line 492
    invoke-static {v15, v6}, Lyka;->g([J[J)V

    .line 493
    .line 494
    .line 495
    invoke-static {v7, v15, v4}, Lyka;->a([J[J[J)V

    .line 496
    .line 497
    .line 498
    invoke-static {v15, v7}, Lyka;->g([J[J)V

    .line 499
    .line 500
    .line 501
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 502
    .line 503
    .line 504
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 505
    .line 506
    .line 507
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 508
    .line 509
    .line 510
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 511
    .line 512
    .line 513
    invoke-static {v10, v15, v7}, Lyka;->a([J[J[J)V

    .line 514
    .line 515
    .line 516
    invoke-static {v15, v10}, Lyka;->g([J[J)V

    .line 517
    .line 518
    .line 519
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 520
    .line 521
    .line 522
    const/4 v0, 0x2

    .line 523
    move v2, v0

    .line 524
    const/16 v7, 0xa

    .line 525
    .line 526
    :goto_4
    if-ge v2, v7, :cond_5

    .line 527
    .line 528
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 529
    .line 530
    .line 531
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 532
    .line 533
    .line 534
    add-int/lit8 v2, v2, 0x2

    .line 535
    .line 536
    const/16 v7, 0xa

    .line 537
    .line 538
    goto :goto_4

    .line 539
    :cond_5
    invoke-static {v12, v3, v10}, Lyka;->a([J[J[J)V

    .line 540
    .line 541
    .line 542
    invoke-static {v15, v12}, Lyka;->g([J[J)V

    .line 543
    .line 544
    .line 545
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 546
    .line 547
    .line 548
    move v2, v0

    .line 549
    :goto_5
    const/16 v4, 0x14

    .line 550
    .line 551
    if-ge v2, v4, :cond_6

    .line 552
    .line 553
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 554
    .line 555
    .line 556
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 557
    .line 558
    .line 559
    add-int/lit8 v2, v2, 0x2

    .line 560
    .line 561
    goto :goto_5

    .line 562
    :cond_6
    invoke-static {v15, v3, v12}, Lyka;->a([J[J[J)V

    .line 563
    .line 564
    .line 565
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 566
    .line 567
    .line 568
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 569
    .line 570
    .line 571
    move v2, v0

    .line 572
    const/16 v7, 0xa

    .line 573
    .line 574
    :goto_6
    if-ge v2, v7, :cond_7

    .line 575
    .line 576
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 577
    .line 578
    .line 579
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 580
    .line 581
    .line 582
    add-int/lit8 v2, v2, 0x2

    .line 583
    .line 584
    const/16 v7, 0xa

    .line 585
    .line 586
    goto :goto_6

    .line 587
    :cond_7
    invoke-static {v13, v15, v10}, Lyka;->a([J[J[J)V

    .line 588
    .line 589
    .line 590
    invoke-static {v15, v13}, Lyka;->g([J[J)V

    .line 591
    .line 592
    .line 593
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 594
    .line 595
    .line 596
    move v2, v0

    .line 597
    :goto_7
    const/16 v4, 0x32

    .line 598
    .line 599
    if-ge v2, v4, :cond_8

    .line 600
    .line 601
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 602
    .line 603
    .line 604
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 605
    .line 606
    .line 607
    add-int/lit8 v2, v2, 0x2

    .line 608
    .line 609
    goto :goto_7

    .line 610
    :cond_8
    invoke-static {v14, v3, v13}, Lyka;->a([J[J[J)V

    .line 611
    .line 612
    .line 613
    invoke-static {v3, v14}, Lyka;->g([J[J)V

    .line 614
    .line 615
    .line 616
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 617
    .line 618
    .line 619
    move v2, v0

    .line 620
    :goto_8
    const/16 v7, 0x64

    .line 621
    .line 622
    if-ge v2, v7, :cond_9

    .line 623
    .line 624
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 625
    .line 626
    .line 627
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 628
    .line 629
    .line 630
    add-int/lit8 v2, v2, 0x2

    .line 631
    .line 632
    goto :goto_8

    .line 633
    :cond_9
    invoke-static {v3, v15, v14}, Lyka;->a([J[J[J)V

    .line 634
    .line 635
    .line 636
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 637
    .line 638
    .line 639
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 640
    .line 641
    .line 642
    :goto_9
    if-ge v0, v4, :cond_a

    .line 643
    .line 644
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 645
    .line 646
    .line 647
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 648
    .line 649
    .line 650
    add-int/lit8 v0, v0, 0x2

    .line 651
    .line 652
    goto :goto_9

    .line 653
    :cond_a
    invoke-static {v15, v3, v13}, Lyka;->a([J[J[J)V

    .line 654
    .line 655
    .line 656
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 657
    .line 658
    .line 659
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 660
    .line 661
    .line 662
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 663
    .line 664
    .line 665
    invoke-static {v15, v3}, Lyka;->g([J[J)V

    .line 666
    .line 667
    .line 668
    invoke-static {v3, v15}, Lyka;->g([J[J)V

    .line 669
    .line 670
    .line 671
    invoke-static {v1, v3, v6}, Lyka;->a([J[J[J)V

    .line 672
    .line 673
    .line 674
    move-object/from16 v0, v21

    .line 675
    .line 676
    invoke-static {v0, v9, v1}, Lyka;->a([J[J[J)V

    .line 677
    .line 678
    .line 679
    const/16 v7, 0xa

    .line 680
    .line 681
    new-array v1, v7, [J

    .line 682
    .line 683
    new-array v2, v7, [J

    .line 684
    .line 685
    const/16 v3, 0xb

    .line 686
    .line 687
    new-array v4, v3, [J

    .line 688
    .line 689
    new-array v6, v3, [J

    .line 690
    .line 691
    new-array v3, v3, [J

    .line 692
    .line 693
    invoke-static {v1, v8, v0}, Lyka;->a([J[J[J)V

    .line 694
    .line 695
    .line 696
    invoke-static {v2, v8, v0}, Lyka;->i([J[J[J)V

    .line 697
    .line 698
    .line 699
    new-array v7, v7, [J

    .line 700
    .line 701
    const-wide/32 v8, 0x76d06

    .line 702
    .line 703
    .line 704
    const/4 v10, 0x0

    .line 705
    aput-wide v8, v7, v10

    .line 706
    .line 707
    invoke-static {v6, v2, v7}, Lyka;->i([J[J[J)V

    .line 708
    .line 709
    .line 710
    invoke-static {v6, v6, v5}, Lyka;->a([J[J[J)V

    .line 711
    .line 712
    .line 713
    move-object/from16 v7, v16

    .line 714
    .line 715
    invoke-static {v6, v6, v7}, Lyka;->i([J[J[J)V

    .line 716
    .line 717
    .line 718
    invoke-static {v6, v6, v1}, Lyka;->a([J[J[J)V

    .line 719
    .line 720
    .line 721
    invoke-static {v6, v6, v7}, Lyka;->a([J[J[J)V

    .line 722
    .line 723
    .line 724
    const-wide/16 v8, 0x4

    .line 725
    .line 726
    invoke-static {v4, v6, v8, v9}, Lyka;->f([J[JJ)V

    .line 727
    .line 728
    .line 729
    invoke-static {v4}, Lyka;->d([J)V

    .line 730
    .line 731
    .line 732
    invoke-static {v6, v1, v5}, Lyka;->a([J[J[J)V

    .line 733
    .line 734
    .line 735
    invoke-static {v6, v6, v5}, Lyka;->h([J[J[J)V

    .line 736
    .line 737
    .line 738
    invoke-static {v3, v2, v7}, Lyka;->a([J[J[J)V

    .line 739
    .line 740
    .line 741
    invoke-static {v6, v6, v3}, Lyka;->i([J[J[J)V

    .line 742
    .line 743
    .line 744
    invoke-static {v6, v6}, Lyka;->g([J[J)V

    .line 745
    .line 746
    .line 747
    invoke-static {v4}, Lyka;->j([J)[B

    .line 748
    .line 749
    .line 750
    move-result-object v1

    .line 751
    invoke-static {v6}, Lyka;->j([J)[B

    .line 752
    .line 753
    .line 754
    move-result-object v2

    .line 755
    invoke-static {v1, v2}, Ljava/security/MessageDigest;->isEqual([B[B)Z

    .line 756
    .line 757
    .line 758
    move-result v1

    .line 759
    if-eqz v1, :cond_b

    .line 760
    .line 761
    invoke-static {v0}, Lyka;->j([J)[B

    .line 762
    .line 763
    .line 764
    move-result-object v0

    .line 765
    return-object v0

    .line 766
    :cond_b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 767
    .line 768
    invoke-static/range {p1 .. p1}, Ltri;->j([B)Ljava/lang/String;

    .line 769
    .line 770
    .line 771
    move-result-object v1

    .line 772
    const-string v2, "Arithmetic error in curve multiplication with the public key: "

    .line 773
    .line 774
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 775
    .line 776
    .line 777
    move-result-object v1

    .line 778
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 779
    .line 780
    .line 781
    throw v0

    .line 782
    :cond_c
    new-instance v0, Ljava/security/InvalidKeyException;

    .line 783
    .line 784
    const-string v1, "Public key length is not 32-byte"

    .line 785
    .line 786
    invoke-direct {v0, v1}, Ljava/security/InvalidKeyException;-><init>(Ljava/lang/String;)V

    .line 787
    .line 788
    .line 789
    throw v0

    .line 790
    :cond_d
    new-instance v0, Ljava/security/InvalidKeyException;

    .line 791
    .line 792
    const-string v1, "Private key must have 32 bytes."

    .line 793
    .line 794
    invoke-direct {v0, v1}, Ljava/security/InvalidKeyException;-><init>(Ljava/lang/String;)V

    .line 795
    .line 796
    .line 797
    throw v0
.end method

.method public static h([B)[B
    .locals 3

    .line 1
    array-length v0, p0

    .line 2
    const/16 v1, 0x20

    .line 3
    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    new-array v0, v1, [B

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const/16 v2, 0x9

    .line 10
    .line 11
    aput-byte v2, v0, v1

    .line 12
    .line 13
    invoke-static {p0, v0}, Ltri;->g([B[B)[B

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0

    .line 18
    :cond_0
    new-instance p0, Ljava/security/InvalidKeyException;

    .line 19
    .line 20
    const-string v0, "Private key must have 32 bytes."

    .line 21
    .line 22
    invoke-direct {p0, v0}, Ljava/security/InvalidKeyException;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    throw p0
.end method

.method public static i()Z
    .locals 2

    .line 1
    const-string v0, "The Android Project"

    .line 2
    .line 3
    const-string v1, "java.vendor"

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/System;->getProperty(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    return v0
.end method

.method public static j([B)Ljava/lang/String;
    .locals 6

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    array-length v1, p0

    .line 4
    shl-int/lit8 v2, v1, 0x1

    .line 5
    .line 6
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 7
    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    :goto_0
    if-ge v2, v1, :cond_0

    .line 11
    .line 12
    aget-byte v3, p0, v2

    .line 13
    .line 14
    and-int/lit16 v4, v3, 0xff

    .line 15
    .line 16
    shr-int/lit8 v4, v4, 0x4

    .line 17
    .line 18
    const-string v5, "0123456789abcdef"

    .line 19
    .line 20
    invoke-virtual {v5, v4}, Ljava/lang/String;->charAt(I)C

    .line 21
    .line 22
    .line 23
    move-result v4

    .line 24
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    and-int/lit8 v3, v3, 0xf

    .line 28
    .line 29
    invoke-virtual {v5, v3}, Ljava/lang/String;->charAt(I)C

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    add-int/lit8 v2, v2, 0x1

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0
.end method

.method public static k(Ljava/lang/String;)[B
    .locals 6

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    and-int/lit8 v0, v0, 0x1

    .line 6
    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    shr-int/lit8 v0, v0, 0x1

    .line 14
    .line 15
    new-array v1, v0, [B

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    :goto_0
    if-ge v2, v0, :cond_1

    .line 19
    .line 20
    shl-int/lit8 v3, v2, 0x1

    .line 21
    .line 22
    invoke-virtual {p0, v3}, Ljava/lang/String;->charAt(I)C

    .line 23
    .line 24
    .line 25
    move-result v4

    .line 26
    const/16 v5, 0x10

    .line 27
    .line 28
    invoke-static {v4, v5}, Ljava/lang/Character;->digit(CI)I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    add-int/lit8 v3, v3, 0x1

    .line 33
    .line 34
    invoke-virtual {p0, v3}, Ljava/lang/String;->charAt(I)C

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    invoke-static {v3, v5}, Ljava/lang/Character;->digit(CI)I

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    const/4 v5, -0x1

    .line 43
    if-eq v4, v5, :cond_0

    .line 44
    .line 45
    if-eq v3, v5, :cond_0

    .line 46
    .line 47
    shl-int/lit8 v4, v4, 0x4

    .line 48
    .line 49
    add-int/2addr v4, v3

    .line 50
    int-to-byte v3, v4

    .line 51
    aput-byte v3, v1, v2

    .line 52
    .line 53
    add-int/lit8 v2, v2, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 57
    .line 58
    const-string v0, "input is not hexadecimal"

    .line 59
    .line 60
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw p0

    .line 64
    :cond_1
    return-object v1

    .line 65
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 66
    .line 67
    const-string v0, "Expected a string of even length"

    .line 68
    .line 69
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    throw p0
.end method

.method public static l(Ljava/security/spec/EllipticCurve;)I
    .locals 1

    .line 1
    invoke-static {p0}, Lyjz;->d(Ljava/security/spec/EllipticCurve;)Ljava/math/BigInteger;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/math/BigInteger;->subtract(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0}, Ljava/math/BigInteger;->bitLength()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public static m(Ljava/security/spec/ECParameterSpec;)Ljava/security/KeyPair;
    .locals 2

    .line 1
    sget-object v0, Lypj;->d:Lypj;

    .line 2
    .line 3
    const-string v1, "EC"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/security/KeyPairGenerator;

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Ljava/security/KeyPairGenerator;->initialize(Ljava/security/spec/AlgorithmParameterSpec;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/security/KeyPairGenerator;->generateKeyPair()Ljava/security/KeyPair;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public static n(Lypg;[B)Ljava/security/interfaces/ECPrivateKey;
    .locals 2

    .line 1
    invoke-static {p0}, Ltri;->p(Lypg;)Ljava/security/spec/ECParameterSpec;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Ljava/math/BigInteger;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, v1, p1}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 9
    .line 10
    .line 11
    new-instance p1, Ljava/security/spec/ECPrivateKeySpec;

    .line 12
    .line 13
    invoke-direct {p1, v0, p0}, Ljava/security/spec/ECPrivateKeySpec;-><init>(Ljava/math/BigInteger;Ljava/security/spec/ECParameterSpec;)V

    .line 14
    .line 15
    .line 16
    sget-object p0, Lypj;->e:Lypj;

    .line 17
    .line 18
    const-string v0, "EC"

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Ljava/security/KeyFactory;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Ljava/security/KeyFactory;->generatePrivate(Ljava/security/spec/KeySpec;)Ljava/security/PrivateKey;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Ljava/security/interfaces/ECPrivateKey;

    .line 31
    .line 32
    return-object p0
.end method

.method public static o(Ljava/security/spec/ECParameterSpec;Lyph;[B)Ljava/security/interfaces/ECPublicKey;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/security/spec/ECParameterSpec;->getCurve()Ljava/security/spec/EllipticCurve;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0, p1, p2}, Ltri;->q(Ljava/security/spec/EllipticCurve;Lyph;[B)Ljava/security/spec/ECPoint;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    new-instance p2, Ljava/security/spec/ECPublicKeySpec;

    .line 10
    .line 11
    invoke-direct {p2, p1, p0}, Ljava/security/spec/ECPublicKeySpec;-><init>(Ljava/security/spec/ECPoint;Ljava/security/spec/ECParameterSpec;)V

    .line 12
    .line 13
    .line 14
    sget-object p0, Lypj;->e:Lypj;

    .line 15
    .line 16
    const-string p1, "EC"

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Ljava/security/KeyFactory;

    .line 23
    .line 24
    invoke-virtual {p0, p2}, Ljava/security/KeyFactory;->generatePublic(Ljava/security/spec/KeySpec;)Ljava/security/PublicKey;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Ljava/security/interfaces/ECPublicKey;

    .line 29
    .line 30
    return-object p0
.end method

.method public static p(Lypg;)Ljava/security/spec/ECParameterSpec;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lypg;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_1

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    sget-object p0, Lyjz;->c:Ljava/security/spec/ECParameterSpec;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance v0, Ljava/security/NoSuchAlgorithmException;

    .line 17
    .line 18
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string v1, "curve not implemented:"

    .line 23
    .line 24
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-direct {v0, p0}, Ljava/security/NoSuchAlgorithmException;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw v0

    .line 32
    :cond_1
    sget-object p0, Lyjz;->b:Ljava/security/spec/ECParameterSpec;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_2
    sget-object p0, Lyjz;->a:Ljava/security/spec/ECParameterSpec;

    .line 36
    .line 37
    :goto_0
    return-object p0
.end method

.method public static q(Ljava/security/spec/EllipticCurve;Lyph;[B)Ljava/security/spec/ECPoint;
    .locals 6

    .line 1
    invoke-static {p0}, Ltri;->l(Ljava/security/spec/EllipticCurve;)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v0, v0, 0x7

    .line 6
    .line 7
    div-int/lit8 v0, v0, 0x8

    .line 8
    .line 9
    invoke-virtual {p1}, Lyph;->ordinal()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const-string v2, "invalid point size"

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    const/4 v4, 0x1

    .line 17
    if-eqz v1, :cond_7

    .line 18
    .line 19
    const/4 v5, 0x2

    .line 20
    if-eq v1, v4, :cond_2

    .line 21
    .line 22
    if-ne v1, v5, :cond_1

    .line 23
    .line 24
    shl-int/lit8 p1, v0, 0x1

    .line 25
    .line 26
    array-length v1, p2

    .line 27
    if-ne v1, p1, :cond_0

    .line 28
    .line 29
    new-instance p1, Ljava/math/BigInteger;

    .line 30
    .line 31
    invoke-static {p2, v0}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-direct {p1, v4, v2}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 36
    .line 37
    .line 38
    new-instance v2, Ljava/math/BigInteger;

    .line 39
    .line 40
    invoke-static {p2, v0, v1}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    invoke-direct {v2, v4, p2}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 45
    .line 46
    .line 47
    new-instance p2, Ljava/security/spec/ECPoint;

    .line 48
    .line 49
    invoke-direct {p2, p1, v2}, Ljava/security/spec/ECPoint;-><init>(Ljava/math/BigInteger;Ljava/math/BigInteger;)V

    .line 50
    .line 51
    .line 52
    invoke-static {p2, p0}, Lyjz;->f(Ljava/security/spec/ECPoint;Ljava/security/spec/EllipticCurve;)V

    .line 53
    .line 54
    .line 55
    return-object p2

    .line 56
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 57
    .line 58
    invoke-direct {p0, v2}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw p0

    .line 62
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 63
    .line 64
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    const-string p2, "invalid format:"

    .line 69
    .line 70
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw p0

    .line 78
    :cond_2
    add-int/2addr v0, v4

    .line 79
    invoke-static {p0}, Lyjz;->d(Ljava/security/spec/EllipticCurve;)Ljava/math/BigInteger;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    array-length v1, p2

    .line 84
    if-ne v1, v0, :cond_6

    .line 85
    .line 86
    aget-byte v0, p2, v3

    .line 87
    .line 88
    if-eq v0, v5, :cond_3

    .line 89
    .line 90
    const/4 v2, 0x3

    .line 91
    if-ne v0, v2, :cond_5

    .line 92
    .line 93
    move v3, v4

    .line 94
    :cond_3
    new-instance v0, Ljava/math/BigInteger;

    .line 95
    .line 96
    invoke-static {p2, v4, v1}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 97
    .line 98
    .line 99
    move-result-object p2

    .line 100
    invoke-direct {v0, v4, p2}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0}, Ljava/math/BigInteger;->signum()I

    .line 104
    .line 105
    .line 106
    move-result p2

    .line 107
    const/4 v1, -0x1

    .line 108
    if-eq p2, v1, :cond_4

    .line 109
    .line 110
    invoke-virtual {v0, p1}, Ljava/math/BigInteger;->compareTo(Ljava/math/BigInteger;)I

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    if-gez p1, :cond_4

    .line 115
    .line 116
    invoke-static {v0, v3, p0}, Ltri;->A(Ljava/math/BigInteger;ZLjava/security/spec/EllipticCurve;)Ljava/math/BigInteger;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    new-instance p2, Ljava/security/spec/ECPoint;

    .line 121
    .line 122
    invoke-direct {p2, v0, p0}, Ljava/security/spec/ECPoint;-><init>(Ljava/math/BigInteger;Ljava/math/BigInteger;)V

    .line 123
    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_4
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 127
    .line 128
    const-string p1, "x is out of range"

    .line 129
    .line 130
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    throw p0

    .line 134
    :cond_5
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 135
    .line 136
    const-string p1, "invalid format"

    .line 137
    .line 138
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    throw p0

    .line 142
    :cond_6
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 143
    .line 144
    const-string p1, "compressed point has wrong length"

    .line 145
    .line 146
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    throw p0

    .line 150
    :cond_7
    shl-int/lit8 p1, v0, 0x1

    .line 151
    .line 152
    array-length v1, p2

    .line 153
    add-int/2addr p1, v4

    .line 154
    if-ne v1, p1, :cond_9

    .line 155
    .line 156
    aget-byte p1, p2, v3

    .line 157
    .line 158
    const/4 v2, 0x4

    .line 159
    if-ne p1, v2, :cond_8

    .line 160
    .line 161
    add-int/2addr v0, v4

    .line 162
    new-instance p1, Ljava/math/BigInteger;

    .line 163
    .line 164
    invoke-static {p2, v4, v0}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 165
    .line 166
    .line 167
    move-result-object v2

    .line 168
    invoke-direct {p1, v4, v2}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 169
    .line 170
    .line 171
    new-instance v2, Ljava/math/BigInteger;

    .line 172
    .line 173
    invoke-static {p2, v0, v1}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 174
    .line 175
    .line 176
    move-result-object p2

    .line 177
    invoke-direct {v2, v4, p2}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 178
    .line 179
    .line 180
    new-instance p2, Ljava/security/spec/ECPoint;

    .line 181
    .line 182
    invoke-direct {p2, p1, v2}, Ljava/security/spec/ECPoint;-><init>(Ljava/math/BigInteger;Ljava/math/BigInteger;)V

    .line 183
    .line 184
    .line 185
    invoke-static {p2, p0}, Lyjz;->f(Ljava/security/spec/ECPoint;Ljava/security/spec/EllipticCurve;)V

    .line 186
    .line 187
    .line 188
    :goto_0
    return-object p2

    .line 189
    :cond_8
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 190
    .line 191
    const-string p1, "invalid point format"

    .line 192
    .line 193
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    throw p0

    .line 197
    :cond_9
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 198
    .line 199
    invoke-direct {p0, v2}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    throw p0
.end method

.method public static r(Ljava/security/interfaces/ECPrivateKey;Ljava/security/interfaces/ECPublicKey;)[B
    .locals 4

    .line 1
    :try_start_0
    invoke-interface {p1}, Ljava/security/interfaces/ECPublicKey;->getParams()Ljava/security/spec/ECParameterSpec;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {p0}, Ljava/security/interfaces/ECPrivateKey;->getParams()Ljava/security/spec/ECParameterSpec;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v0, v1}, Lyjz;->g(Ljava/security/spec/ECParameterSpec;Ljava/security/spec/ECParameterSpec;)Z

    .line 10
    .line 11
    .line 12
    move-result v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_1

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-interface {p1}, Ljava/security/interfaces/ECPublicKey;->getW()Ljava/security/spec/ECPoint;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {p0}, Ljava/security/interfaces/ECPrivateKey;->getParams()Ljava/security/spec/ECParameterSpec;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0}, Ljava/security/spec/ECParameterSpec;->getCurve()Ljava/security/spec/EllipticCurve;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-static {p1, v0}, Lyjz;->f(Ljava/security/spec/ECPoint;Ljava/security/spec/EllipticCurve;)V

    .line 28
    .line 29
    .line 30
    invoke-interface {p0}, Ljava/security/interfaces/ECPrivateKey;->getParams()Ljava/security/spec/ECParameterSpec;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    new-instance v1, Ljava/security/spec/ECPublicKeySpec;

    .line 35
    .line 36
    invoke-direct {v1, p1, v0}, Ljava/security/spec/ECPublicKeySpec;-><init>(Ljava/security/spec/ECPoint;Ljava/security/spec/ECParameterSpec;)V

    .line 37
    .line 38
    .line 39
    sget-object p1, Lypj;->e:Lypj;

    .line 40
    .line 41
    const-string v0, "EC"

    .line 42
    .line 43
    invoke-virtual {p1, v0}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    check-cast p1, Ljava/security/KeyFactory;

    .line 48
    .line 49
    invoke-virtual {p1, v1}, Ljava/security/KeyFactory;->generatePublic(Ljava/security/spec/KeySpec;)Ljava/security/PublicKey;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    sget-object v0, Lypj;->c:Lypj;

    .line 54
    .line 55
    const-string v1, "ECDH"

    .line 56
    .line 57
    invoke-virtual {v0, v1}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Ljavax/crypto/KeyAgreement;

    .line 62
    .line 63
    invoke-virtual {v0, p0}, Ljavax/crypto/KeyAgreement;->init(Ljava/security/Key;)V

    .line 64
    .line 65
    .line 66
    const/4 v1, 0x1

    .line 67
    :try_start_1
    invoke-virtual {v0, p1, v1}, Ljavax/crypto/KeyAgreement;->doPhase(Ljava/security/Key;Z)Ljava/security/Key;

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0}, Ljavax/crypto/KeyAgreement;->generateSecret()[B

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-interface {p0}, Ljava/security/interfaces/ECPrivateKey;->getParams()Ljava/security/spec/ECParameterSpec;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    invoke-virtual {p0}, Ljava/security/spec/ECParameterSpec;->getCurve()Ljava/security/spec/EllipticCurve;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    new-instance v0, Ljava/math/BigInteger;

    .line 83
    .line 84
    invoke-direct {v0, v1, p1}, Ljava/math/BigInteger;-><init>(I[B)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Ljava/math/BigInteger;->signum()I

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    const/4 v3, -0x1

    .line 92
    if-eq v2, v3, :cond_0

    .line 93
    .line 94
    invoke-static {p0}, Lyjz;->d(Ljava/security/spec/EllipticCurve;)Ljava/math/BigInteger;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    invoke-virtual {v0, v2}, Ljava/math/BigInteger;->compareTo(Ljava/math/BigInteger;)I

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    if-gez v2, :cond_0

    .line 103
    .line 104
    invoke-static {v0, v1, p0}, Ltri;->A(Ljava/math/BigInteger;ZLjava/security/spec/EllipticCurve;)Ljava/math/BigInteger;

    .line 105
    .line 106
    .line 107
    return-object p1

    .line 108
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 109
    .line 110
    const-string p1, "shared secret is out of range"

    .line 111
    .line 112
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    throw p0
    :try_end_1
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_0

    .line 116
    :catch_0
    move-exception p0

    .line 117
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 118
    .line 119
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/Throwable;)V

    .line 120
    .line 121
    .line 122
    throw p1

    .line 123
    :cond_1
    :try_start_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 124
    .line 125
    const-string p1, "invalid public key spec"

    .line 126
    .line 127
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    throw p0
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/lang/NullPointerException; {:try_start_2 .. :try_end_2} :catch_1

    .line 131
    :catch_1
    move-exception p0

    .line 132
    goto :goto_0

    .line 133
    :catch_2
    move-exception p0

    .line 134
    :goto_0
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 135
    .line 136
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/Throwable;)V

    .line 137
    .line 138
    .line 139
    throw p1
.end method

.method public static final s(Ljava/nio/ByteBuffer;Ljava/nio/ByteBuffer;Ljava/nio/ByteBuffer;I)V
    .locals 3

    .line 1
    if-ltz p3, :cond_1

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->remaining()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-lt v0, p3, :cond_1

    .line 8
    .line 9
    invoke-virtual {p2}, Ljava/nio/ByteBuffer;->remaining()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-lt v0, p3, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-lt v0, p3, :cond_1

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    :goto_0
    if-ge v0, p3, :cond_0

    .line 23
    .line 24
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->get()B

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    invoke-virtual {p2}, Ljava/nio/ByteBuffer;->get()B

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    xor-int/2addr v1, v2

    .line 33
    int-to-byte v1, v1

    .line 34
    invoke-virtual {p0, v1}, Ljava/nio/ByteBuffer;->put(B)Ljava/nio/ByteBuffer;

    .line 35
    .line 36
    .line 37
    add-int/lit8 v0, v0, 0x1

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    return-void

    .line 41
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 42
    .line 43
    const-string p1, "That combination of buffers, offsets and length to xor result in out-of-bond accesses."

    .line 44
    .line 45
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0
.end method

.method public static varargs t([[B)[B
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    move v2, v1

    .line 4
    :goto_0
    array-length v3, p0

    .line 5
    if-ge v1, v3, :cond_1

    .line 6
    .line 7
    aget-object v3, p0, v1

    .line 8
    .line 9
    array-length v3, v3

    .line 10
    const v4, 0x7fffffff

    .line 11
    .line 12
    .line 13
    sub-int/2addr v4, v3

    .line 14
    if-gt v2, v4, :cond_0

    .line 15
    .line 16
    add-int/2addr v2, v3

    .line 17
    add-int/lit8 v1, v1, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 21
    .line 22
    const-string v0, "exceeded size limit"

    .line 23
    .line 24
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :cond_1
    new-array v1, v2, [B

    .line 29
    .line 30
    move v2, v0

    .line 31
    move v4, v2

    .line 32
    :goto_1
    if-ge v2, v3, :cond_2

    .line 33
    .line 34
    aget-object v5, p0, v2

    .line 35
    .line 36
    array-length v6, v5

    .line 37
    invoke-static {v5, v0, v1, v4, v6}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 38
    .line 39
    .line 40
    add-int/2addr v4, v6

    .line 41
    add-int/lit8 v2, v2, 0x1

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_2
    return-object v1
.end method

.method public static final u([B[B)[B
    .locals 2

    .line 1
    array-length v0, p0

    .line 2
    array-length v1, p1

    .line 3
    if-ne v0, v1, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {p0, v1, p1, v0}, Ltri;->v([BI[BI)[B

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0

    .line 11
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 12
    .line 13
    const-string p1, "The lengths of x and y should match."

    .line 14
    .line 15
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw p0
.end method

.method public static final v([BI[BI)[B
    .locals 4

    .line 1
    array-length v0, p0

    .line 2
    sub-int/2addr v0, p3

    .line 3
    if-lt v0, p1, :cond_1

    .line 4
    .line 5
    array-length v0, p2

    .line 6
    sub-int/2addr v0, p3

    .line 7
    if-ltz v0, :cond_1

    .line 8
    .line 9
    new-array v0, p3, [B

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    :goto_0
    if-ge v1, p3, :cond_0

    .line 13
    .line 14
    add-int v2, v1, p1

    .line 15
    .line 16
    aget-byte v2, p0, v2

    .line 17
    .line 18
    aget-byte v3, p2, v1

    .line 19
    .line 20
    xor-int/2addr v2, v3

    .line 21
    int-to-byte v2, v2

    .line 22
    aput-byte v2, v0, v1

    .line 23
    .line 24
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-object v0

    .line 28
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 29
    .line 30
    const-string p1, "That combination of buffers, offsets and length to xor result in out-of-bond accesses."

    .line 31
    .line 32
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    throw p0
.end method

.method public static w(I)I
    .locals 0

    .line 1
    invoke-static {p0}, La;->an(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public static x(I)I
    .locals 0

    .line 1
    invoke-static {p0}, La;->am(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public static y([B)[B
    .locals 2

    .line 1
    array-length v0, p0

    .line 2
    const/16 v1, 0x10

    .line 3
    .line 4
    if-ge v0, v1, :cond_0

    .line 5
    .line 6
    invoke-static {p0, v1}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    const/16 v1, -0x80

    .line 11
    .line 12
    aput-byte v1, p0, v0

    .line 13
    .line 14
    return-object p0

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 16
    .line 17
    const-string v0, "x must be smaller than a block."

    .line 18
    .line 19
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0
.end method

.method public static z([B)[B
    .locals 7

    .line 1
    array-length v0, p0

    .line 2
    const/16 v1, 0x10

    .line 3
    .line 4
    if-ne v0, v1, :cond_2

    .line 5
    .line 6
    new-array v0, v1, [B

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    move v3, v2

    .line 10
    :goto_0
    const/16 v4, 0xf

    .line 11
    .line 12
    if-ge v3, v1, :cond_1

    .line 13
    .line 14
    add-int/lit8 v5, v3, 0x1

    .line 15
    .line 16
    aget-byte v6, p0, v3

    .line 17
    .line 18
    shl-int/lit8 v6, v6, 0x1

    .line 19
    .line 20
    and-int/lit16 v6, v6, 0xfe

    .line 21
    .line 22
    int-to-byte v6, v6

    .line 23
    aput-byte v6, v0, v3

    .line 24
    .line 25
    if-ge v3, v4, :cond_0

    .line 26
    .line 27
    aget-byte v4, p0, v5

    .line 28
    .line 29
    shr-int/lit8 v4, v4, 0x7

    .line 30
    .line 31
    and-int/lit8 v4, v4, 0x1

    .line 32
    .line 33
    or-int/2addr v6, v4

    .line 34
    int-to-byte v4, v6

    .line 35
    aput-byte v4, v0, v3

    .line 36
    .line 37
    :cond_0
    move v3, v5

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    aget-byte v1, v0, v4

    .line 40
    .line 41
    aget-byte p0, p0, v2

    .line 42
    .line 43
    shr-int/lit8 p0, p0, 0x7

    .line 44
    .line 45
    and-int/lit16 p0, p0, 0x87

    .line 46
    .line 47
    int-to-byte p0, p0

    .line 48
    xor-int/2addr v1, p0

    .line 49
    int-to-byte p0, v1

    .line 50
    aput-byte p0, v0, v4

    .line 51
    .line 52
    return-object v0

    .line 53
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 54
    .line 55
    const-string v0, "value must be a block."

    .line 56
    .line 57
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw p0
.end method
