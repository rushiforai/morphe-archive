.class public final synthetic Lyij;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyky;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lyij;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lydf;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Lyij;->$cid:I

    .line 2
    .line 3
    const-string v0, "Unknown key class: "

    .line 4
    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Lyki;

    .line 9
    .line 10
    sget-object p0, Lyeb;->a:Lyeb;

    .line 11
    .line 12
    invoke-virtual {p1, p0}, Lyki;->d(Lyeb;)Laalr;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    iget-object v0, p0, Laalr;->c:Ljava/lang/Object;

    .line 17
    .line 18
    sget-object v1, Lykc;->a:Lykc;

    .line 19
    .line 20
    check-cast v0, Ljava/lang/String;

    .line 21
    .line 22
    const-class v2, Lydr;

    .line 23
    .line 24
    invoke-virtual {v1, v0, v2}, Lykc;->a(Ljava/lang/String;Ljava/lang/Class;)Lydg;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iget-object v1, p0, Laalr;->e:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v1, Laawg;

    .line 31
    .line 32
    invoke-interface {v0, v1}, Lydg;->c(Laawg;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lydr;

    .line 37
    .line 38
    iget-object p0, p0, Laalr;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p0, Lydv;

    .line 41
    .line 42
    invoke-static {p0}, Ltre;->s(Lydv;)I

    .line 43
    .line 44
    .line 45
    invoke-virtual {p1}, Lyki;->b()Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-static {p0, p1}, Ltre;->o(Lydv;Ljava/lang/Integer;)Lypt;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-virtual {p0}, Lypt;->c()[B

    .line 54
    .line 55
    .line 56
    new-instance p0, Lymn;

    .line 57
    .line 58
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 59
    .line 60
    .line 61
    return-object p0

    .line 62
    :pswitch_0
    check-cast p1, Lyma;

    .line 63
    .line 64
    new-instance p0, Lypr;

    .line 65
    .line 66
    invoke-direct {p0, p1}, Lypr;-><init>(Lyma;)V

    .line 67
    .line 68
    .line 69
    return-object p0

    .line 70
    :pswitch_1
    new-instance p0, Lyml;

    .line 71
    .line 72
    check-cast p1, Lyma;

    .line 73
    .line 74
    const/4 p1, 0x0

    .line 75
    invoke-direct {p0, p1}, Lyml;-><init>([B)V

    .line 76
    .line 77
    .line 78
    return-object p0

    .line 79
    :pswitch_2
    check-cast p1, Lylt;

    .line 80
    .line 81
    iget-object p0, p1, Lylt;->a:Lylx;

    .line 82
    .line 83
    invoke-static {p0}, Lylv;->a(Lylx;)V

    .line 84
    .line 85
    .line 86
    new-instance p0, Lypr;

    .line 87
    .line 88
    invoke-direct {p0, p1}, Lypr;-><init>(Lylt;)V

    .line 89
    .line 90
    .line 91
    return-object p0

    .line 92
    :pswitch_3
    check-cast p1, Lylt;

    .line 93
    .line 94
    iget-object p0, p1, Lylt;->a:Lylx;

    .line 95
    .line 96
    invoke-static {p0}, Lylv;->a(Lylx;)V

    .line 97
    .line 98
    .line 99
    invoke-static {p1}, Lyml;->a(Lylt;)Lyly;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    return-object p0

    .line 104
    :pswitch_4
    check-cast p1, Lyih;

    .line 105
    .line 106
    invoke-static {p1}, Lyjg;->a(Lyih;)Lyde;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    return-object p0

    .line 111
    :pswitch_5
    check-cast p1, Lyif;

    .line 112
    .line 113
    invoke-static {p1}, Lyja;->b(Lyif;)Lydd;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    return-object p0

    .line 118
    :pswitch_6
    check-cast p1, Lyki;

    .line 119
    .line 120
    sget-object p0, Lyeb;->a:Lyeb;

    .line 121
    .line 122
    invoke-virtual {p1, p0}, Lyki;->d(Lyeb;)Laalr;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    iget-object v0, p0, Laalr;->c:Ljava/lang/Object;

    .line 127
    .line 128
    sget-object v1, Lykc;->a:Lykc;

    .line 129
    .line 130
    check-cast v0, Ljava/lang/String;

    .line 131
    .line 132
    const-class v2, Lyde;

    .line 133
    .line 134
    invoke-virtual {v1, v0, v2}, Lykc;->a(Ljava/lang/String;Ljava/lang/Class;)Lydg;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    iget-object v1, p0, Laalr;->e:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast v1, Laawg;

    .line 141
    .line 142
    invoke-interface {v0, v1}, Lydg;->c(Laawg;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    check-cast v0, Lyde;

    .line 147
    .line 148
    iget-object p0, p0, Laalr;->a:Ljava/lang/Object;

    .line 149
    .line 150
    invoke-virtual {p1}, Lyki;->b()Ljava/lang/Integer;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p0, Lydv;

    .line 155
    .line 156
    invoke-static {p0, p1}, Ltre;->o(Lydv;Ljava/lang/Integer;)Lypt;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    invoke-virtual {p0}, Lypt;->c()[B

    .line 161
    .line 162
    .line 163
    new-instance p0, Lyjg;

    .line 164
    .line 165
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 166
    .line 167
    .line 168
    return-object p0

    .line 169
    :pswitch_7
    check-cast p1, Lyki;

    .line 170
    .line 171
    sget-object p0, Lyeb;->a:Lyeb;

    .line 172
    .line 173
    invoke-virtual {p1, p0}, Lyki;->d(Lyeb;)Laalr;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    iget-object v0, p0, Laalr;->c:Ljava/lang/Object;

    .line 178
    .line 179
    sget-object v1, Lykc;->a:Lykc;

    .line 180
    .line 181
    check-cast v0, Ljava/lang/String;

    .line 182
    .line 183
    const-class v2, Lydd;

    .line 184
    .line 185
    invoke-virtual {v1, v0, v2}, Lykc;->a(Ljava/lang/String;Ljava/lang/Class;)Lydg;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    iget-object v1, p0, Laalr;->e:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast v1, Laawg;

    .line 192
    .line 193
    invoke-interface {v0, v1}, Lydg;->c(Laawg;)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    check-cast v0, Lydd;

    .line 198
    .line 199
    iget-object p0, p0, Laalr;->a:Ljava/lang/Object;

    .line 200
    .line 201
    invoke-virtual {p1}, Lyki;->b()Ljava/lang/Integer;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    check-cast p0, Lydv;

    .line 206
    .line 207
    invoke-static {p0, p1}, Ltre;->o(Lydv;Ljava/lang/Integer;)Lypt;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    invoke-virtual {p0}, Lypt;->c()[B

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    new-instance p1, Lyjf;

    .line 216
    .line 217
    invoke-direct {p1, v0, p0}, Lyjf;-><init>(Lydd;[B)V

    .line 218
    .line 219
    .line 220
    move-object p0, p1

    .line 221
    return-object p0

    .line 222
    :pswitch_8
    check-cast p1, Lyki;

    .line 223
    .line 224
    invoke-static {p1}, Lyim;->b(Lyki;)Lydf;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    instance-of p1, p0, Lyhx;

    .line 229
    .line 230
    if-eqz p1, :cond_0

    .line 231
    .line 232
    check-cast p0, Lyhx;

    .line 233
    .line 234
    invoke-static {p0}, Lype;->b(Lyhx;)Lydd;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    goto :goto_0

    .line 239
    :cond_0
    instance-of p1, p0, Lyif;

    .line 240
    .line 241
    if-eqz p1, :cond_1

    .line 242
    .line 243
    check-cast p0, Lyif;

    .line 244
    .line 245
    invoke-static {p0}, Lyja;->b(Lyif;)Lydd;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    goto :goto_0

    .line 250
    :cond_1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 255
    .line 256
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    throw p1

    .line 272
    :pswitch_9
    check-cast p1, Lyki;

    .line 273
    .line 274
    invoke-static {p1}, Lyim;->b(Lyki;)Lydf;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    instance-of p1, p0, Lyhy;

    .line 279
    .line 280
    if-eqz p1, :cond_2

    .line 281
    .line 282
    check-cast p0, Lyhy;

    .line 283
    .line 284
    invoke-static {p0}, Lypf;->a(Lyhy;)Lyde;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    goto :goto_0

    .line 289
    :cond_2
    instance-of p1, p0, Lyih;

    .line 290
    .line 291
    if-eqz p1, :cond_3

    .line 292
    .line 293
    check-cast p0, Lyih;

    .line 294
    .line 295
    invoke-static {p0}, Lyjg;->a(Lyih;)Lyde;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    goto :goto_0

    .line 300
    :cond_3
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 305
    .line 306
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 315
    .line 316
    .line 317
    move-result-object p0

    .line 318
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    throw p1

    .line 322
    :pswitch_a
    check-cast p1, Lyih;

    .line 323
    .line 324
    invoke-static {p1}, Lyjg;->a(Lyih;)Lyde;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    goto :goto_0

    .line 329
    :pswitch_b
    check-cast p1, Lyif;

    .line 330
    .line 331
    invoke-static {p1}, Lyja;->b(Lyif;)Lydd;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    goto :goto_0

    .line 336
    :pswitch_c
    check-cast p1, Lyhx;

    .line 337
    .line 338
    invoke-static {p1}, Lype;->b(Lyhx;)Lydd;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    goto :goto_0

    .line 343
    :pswitch_d
    check-cast p1, Lyhy;

    .line 344
    .line 345
    invoke-static {p1}, Lypf;->a(Lyhy;)Lyde;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    :goto_0
    return-object p0

    .line 350
    nop

    .line 351
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
