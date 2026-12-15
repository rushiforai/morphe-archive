.class public final synthetic Lsxb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lsxb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 8

    .line 1
    iget p0, p0, Lsxb;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const-string v1, ")\n        "

    .line 5
    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    return-object v0

    .line 10
    :pswitch_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 11
    .line 12
    .line 13
    move-result-wide v0

    .line 14
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    return-object v0

    .line 19
    :pswitch_1
    sget-object p0, Lwjs;->a:[I

    .line 20
    .line 21
    new-instance p0, Lsfb;

    .line 22
    .line 23
    const/4 v1, 0x3

    .line 24
    invoke-direct {p0, v0, v1, v0}, Lsfb;-><init>(Lacvx;I[S)V

    .line 25
    .line 26
    .line 27
    invoke-static {p0}, Lacyz;->i(Lacxw;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    move-object v0, p0

    .line 32
    check-cast v0, Landroid/graphics/BitmapShader;

    .line 33
    .line 34
    return-object v0

    .line 35
    :pswitch_2
    sget-object p0, Lvkj;->a:Lywl;

    .line 36
    .line 37
    invoke-static {}, Lpz$$ExternalSyntheticApiModelOutline6;->m()Landroid/os/Parcelable$Creator;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const-string v0, "CREATOR"

    .line 42
    .line 43
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    const-string v0, "AttributionSource"

    .line 47
    .line 48
    invoke-static {v0, p0}, Lyxc;->c(Ljava/lang/String;Landroid/os/Parcelable$Creator;)Lywl;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    return-object v0

    .line 53
    :pswitch_3
    sget-object p0, Lsxe;->a:Lsxc;

    .line 54
    .line 55
    new-instance v0, Laday;

    .line 56
    .line 57
    sget-object p0, Lsxe;->l:Ljava/util/Map;

    .line 58
    .line 59
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    const/4 v5, 0x0

    .line 64
    const/16 v6, 0x3e

    .line 65
    .line 66
    const-string v2, "\\b|\\b"

    .line 67
    .line 68
    const/4 v3, 0x0

    .line 69
    const/4 v4, 0x0

    .line 70
    invoke-static/range {v1 .. v6}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    new-instance v1, Ljava/lang/StringBuilder;

    .line 75
    .line 76
    const-string v2, "(?:.*)(\\b"

    .line 77
    .line 78
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    const-string p0, "\\b)(?:.*)"

    .line 85
    .line 86
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-direct {v0, p0}, Laday;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    return-object v0

    .line 97
    :pswitch_4
    sget-object p0, Lsxe;->a:Lsxc;

    .line 98
    .line 99
    new-instance v0, Laday;

    .line 100
    .line 101
    const-string p0, "\n        (.*)\n        (?:\\s*)(agregar|agreg\u00e1|agrega|agregas|a\u00f1ada|a\u00f1adir|a\u00f1ade|insert\u00e1|inserta|insertes|inserte|insertar|insert\u00e1)(?:\\s*)\n        (.*)\n        (?:\\s*)(lista)(?:\\s*)\n        (.*)\n        "

    .line 102
    .line 103
    invoke-static {p0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    invoke-direct {v0, p0}, Laday;-><init>(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    return-object v0

    .line 111
    :pswitch_5
    sget-object p0, Lsxe;->a:Lsxc;

    .line 112
    .line 113
    new-instance v0, Laday;

    .line 114
    .line 115
    const-string p0, "\n        (?:a\u00f1adir|a\u00f1ade|a\u00f1ada|a\u00f1ad\u00e1|insertar|inserta|inserte|insert\u00e1)(?:\\s)*\n        (?:el |la |los |las |un |una |unos |unas )?(?:\\s)*\n        (.+)(?:\\s)*\n        "

    .line 116
    .line 117
    invoke-static {p0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    invoke-direct {v0, p0}, Laday;-><init>(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    return-object v0

    .line 125
    :pswitch_6
    sget-object p0, Lsxe;->a:Lsxc;

    .line 126
    .line 127
    new-instance v0, Laday;

    .line 128
    .line 129
    sget-object p0, Lsxe;->i:Ljava/util/Map;

    .line 130
    .line 131
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 132
    .line 133
    .line 134
    move-result-object v2

    .line 135
    const/4 v6, 0x0

    .line 136
    const/16 v7, 0x3e

    .line 137
    .line 138
    const-string v3, "|"

    .line 139
    .line 140
    const/4 v4, 0x0

    .line 141
    const/4 v5, 0x0

    .line 142
    invoke-static/range {v2 .. v7}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    new-instance v2, Ljava/lang/StringBuilder;

    .line 147
    .line 148
    const-string v3, "\n          (?:borrar)\n          (?:\\s)+\n          ("

    .line 149
    .line 150
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-static {p0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    invoke-direct {v0, p0}, Laday;-><init>(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    return-object v0

    .line 171
    :pswitch_7
    sget-object p0, Lsxe;->a:Lsxc;

    .line 172
    .line 173
    new-instance v0, Laday;

    .line 174
    .line 175
    sget-object p0, Lsxe;->i:Ljava/util/Map;

    .line 176
    .line 177
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 178
    .line 179
    .line 180
    move-result-object v2

    .line 181
    const/4 v6, 0x0

    .line 182
    const/16 v7, 0x3e

    .line 183
    .line 184
    const-string v3, "|"

    .line 185
    .line 186
    const/4 v4, 0x0

    .line 187
    const/4 v5, 0x0

    .line 188
    invoke-static/range {v2 .. v7}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    new-instance v2, Ljava/lang/StringBuilder;

    .line 193
    .line 194
    const-string v3, "\n        (?:a\u00f1adir|a\u00f1ade|a\u00f1ada|a\u00f1ad\u00e1|insertar|inserta|inserte|insert\u00e1)(?:\\s)+\n        (.*)\n        (?: al| a la| como)(?:\\s)*\n        (?:campo)?(?:\\s)*\n        ("

    .line 195
    .line 196
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 200
    .line 201
    .line 202
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 203
    .line 204
    .line 205
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    invoke-static {p0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    invoke-direct {v0, p0}, Laday;-><init>(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    return-object v0

    .line 217
    :pswitch_8
    sget-object p0, Lsxe;->a:Lsxc;

    .line 218
    .line 219
    new-instance v0, Laday;

    .line 220
    .line 221
    sget-object p0, Lsxe;->i:Ljava/util/Map;

    .line 222
    .line 223
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 224
    .line 225
    .line 226
    move-result-object v1

    .line 227
    const/4 v5, 0x0

    .line 228
    const/16 v6, 0x3e

    .line 229
    .line 230
    const-string v2, "|"

    .line 231
    .line 232
    const/4 v3, 0x0

    .line 233
    const/4 v4, 0x0

    .line 234
    invoke-static/range {v1 .. v6}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    new-instance v1, Ljava/lang/StringBuilder;

    .line 239
    .line 240
    const-string v2, "\n        (?:el|la|un|una)?(?:\\s)*\n        (?:nuevo|nueva)?(?:\\s)*\n        (?:campo)?(?:\\s)*\n        ("

    .line 241
    .line 242
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 246
    .line 247
    .line 248
    const-string p0, ")(?:\\s)*\n        (?: es | ser\u00e1 )(?:\\s)*\n        (.*)\n        "

    .line 249
    .line 250
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 251
    .line 252
    .line 253
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    invoke-static {p0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    invoke-direct {v0, p0}, Laday;-><init>(Ljava/lang/String;)V

    .line 262
    .line 263
    .line 264
    goto :goto_0

    .line 265
    :pswitch_9
    sget-object p0, Lsxe;->a:Lsxc;

    .line 266
    .line 267
    new-instance v0, Laday;

    .line 268
    .line 269
    sget-object p0, Lsxe;->i:Ljava/util/Map;

    .line 270
    .line 271
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 272
    .line 273
    .line 274
    move-result-object v2

    .line 275
    const/4 v6, 0x0

    .line 276
    const/16 v7, 0x3e

    .line 277
    .line 278
    const-string v3, "|"

    .line 279
    .line 280
    const/4 v4, 0x0

    .line 281
    const/4 v5, 0x0

    .line 282
    invoke-static/range {v2 .. v7}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    new-instance v2, Ljava/lang/StringBuilder;

    .line 287
    .line 288
    const-string v3, "\n        (?:poner|pon|ponga|pon\u00e9|mover|mueve|mueva|mov\u00e9|moverse|mu\u00e9vete|mu\u00e9vase|enfocar|enfoca|\n        enfoque|enfoc\u00e1|a\u00f1adir|a\u00f1ade|a\u00f1ada|a\u00f1ad\u00e1|insertar|inserta|inserte|insert\u00e1)(?:\\s)*\n        (?:el|al|la|a la)?(?:\\s)*\n        (?:campo)?(?:\\s)*\n        ("

    .line 289
    .line 290
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 294
    .line 295
    .line 296
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 297
    .line 298
    .line 299
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 300
    .line 301
    .line 302
    move-result-object p0

    .line 303
    invoke-static {p0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    invoke-direct {v0, p0}, Laday;-><init>(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    goto :goto_0

    .line 311
    :pswitch_a
    sget-object p0, Lsxe;->a:Lsxc;

    .line 312
    .line 313
    new-instance v0, Laday;

    .line 314
    .line 315
    sget-object p0, Lsxe;->i:Ljava/util/Map;

    .line 316
    .line 317
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 318
    .line 319
    .line 320
    move-result-object v1

    .line 321
    const/4 v5, 0x0

    .line 322
    const/16 v6, 0x3e

    .line 323
    .line 324
    const-string v2, "|"

    .line 325
    .line 326
    const/4 v3, 0x0

    .line 327
    const/4 v4, 0x0

    .line 328
    invoke-static/range {v1 .. v6}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    new-instance v1, Ljava/lang/StringBuilder;

    .line 333
    .line 334
    const-string v2, "\n        (?:poner|pon|ponga|pon\u00e9|actualizar|actualiza|actualice|actualiz\u00e1|cambiar|cambia|cambie|\n        cambi\u00e1|reemplazar|reemplaza|reemplace|reemplaz\u00e1|establecer|establece|establezca|establec\u00e9)(?:\\s)*\n        (?:el|la|un|una)?(?:\\s)*\n        (?:nuevo|nueva)?(?:\\s)*\n        (?:campo)?(?:\\s)*\n        ("

    .line 335
    .line 336
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 340
    .line 341
    .line 342
    const-string p0, ")(?:\\s)+\n        (?:a |por |con )?(?:\\s)*\n        (.*)\n        "

    .line 343
    .line 344
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 345
    .line 346
    .line 347
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    invoke-static {p0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    invoke-direct {v0, p0}, Laday;-><init>(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    :goto_0
    return-object v0

    .line 359
    :pswitch_data_0
    .packed-switch 0x0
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
