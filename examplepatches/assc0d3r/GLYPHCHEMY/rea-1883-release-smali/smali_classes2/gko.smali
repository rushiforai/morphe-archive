.class public final synthetic Lgko;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwrm;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lgko;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    iget p0, p0, Lgko;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Lnod;

    .line 9
    .line 10
    if-eqz p1, :cond_5

    .line 11
    .line 12
    iget-boolean p0, p1, Lnod;->p:Z

    .line 13
    .line 14
    if-eqz p0, :cond_5

    .line 15
    .line 16
    goto/16 :goto_2

    .line 17
    .line 18
    :pswitch_0
    check-cast p1, Lnhm;

    .line 19
    .line 20
    sget-object p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->a:Lxaf;

    .line 21
    .line 22
    goto/16 :goto_2

    .line 23
    .line 24
    :pswitch_1
    check-cast p1, Lufm;

    .line 25
    .line 26
    iget p0, p1, Lufm;->c:I

    .line 27
    .line 28
    const/16 v2, 0xd

    .line 29
    .line 30
    if-ne p0, v2, :cond_0

    .line 31
    .line 32
    iget-object p0, p1, Lufm;->d:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Lufi;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    sget-object p0, Lufi;->a:Lufi;

    .line 38
    .line 39
    :goto_0
    iget-object p0, p0, Lufi;->g:Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    if-nez p0, :cond_5

    .line 46
    .line 47
    goto/16 :goto_2

    .line 48
    .line 49
    :pswitch_2
    check-cast p1, Lufm;

    .line 50
    .line 51
    iget p0, p1, Lufm;->c:I

    .line 52
    .line 53
    const/4 p1, 0x4

    .line 54
    if-ne p0, p1, :cond_5

    .line 55
    .line 56
    goto/16 :goto_2

    .line 57
    .line 58
    :pswitch_3
    check-cast p1, Lufm;

    .line 59
    .line 60
    goto/16 :goto_2

    .line 61
    .line 62
    :pswitch_4
    check-cast p1, Lorg/chromium/net/CronetProvider;

    .line 63
    .line 64
    invoke-virtual {p1}, Lorg/chromium/net/CronetProvider;->isEnabled()Z

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    if-eqz p0, :cond_5

    .line 69
    .line 70
    invoke-virtual {p1}, Lorg/chromium/net/CronetProvider;->getName()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    const-string p1, "Fallback-Cronet-Provider"

    .line 75
    .line 76
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    move-result p0

    .line 80
    if-nez p0, :cond_5

    .line 81
    .line 82
    goto/16 :goto_2

    .line 83
    .line 84
    :pswitch_5
    check-cast p1, Ljava/lang/String;

    .line 85
    .line 86
    invoke-static {p1}, Lslv;->j(Ljava/lang/CharSequence;)Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    return v0

    .line 91
    :pswitch_6
    check-cast p1, Ljava/lang/String;

    .line 92
    .line 93
    move p0, v0

    .line 94
    :goto_1
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    if-ge p0, v2, :cond_5

    .line 99
    .line 100
    invoke-virtual {p1, p0}, Ljava/lang/String;->charAt(I)C

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    invoke-static {v2}, Ljava/lang/Character;->isLetterOrDigit(C)Z

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    if-nez v2, :cond_4

    .line 109
    .line 110
    add-int/lit8 p0, p0, 0x1

    .line 111
    .line 112
    goto :goto_1

    .line 113
    :pswitch_7
    check-cast p1, Ljava/lang/String;

    .line 114
    .line 115
    sget-object p0, Likl;->b:Lxaf;

    .line 116
    .line 117
    invoke-virtual {p0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    if-nez p0, :cond_5

    .line 122
    .line 123
    sget-object p0, Likl;->c:Lwyx;

    .line 124
    .line 125
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    new-instance v2, Lima;

    .line 133
    .line 134
    invoke-direct {v2, p1, v1}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 135
    .line 136
    .line 137
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->noneMatch(Ljava/util/function/Predicate;)Z

    .line 138
    .line 139
    .line 140
    move-result p0

    .line 141
    if-eqz p0, :cond_5

    .line 142
    .line 143
    goto/16 :goto_2

    .line 144
    .line 145
    :pswitch_8
    check-cast p1, Ligq;

    .line 146
    .line 147
    iget-boolean v0, p1, Ligq;->c:Z

    .line 148
    .line 149
    return v0

    .line 150
    :pswitch_9
    check-cast p1, Limy;

    .line 151
    .line 152
    sget p0, Lhjf;->d:I

    .line 153
    .line 154
    goto/16 :goto_2

    .line 155
    .line 156
    :pswitch_a
    check-cast p1, Limy;

    .line 157
    .line 158
    sget p0, Lhjf;->d:I

    .line 159
    .line 160
    iget-object p0, p1, Limy;->c:Ljava/lang/Object;

    .line 161
    .line 162
    iget-object p1, p1, Limy;->a:Ljava/lang/Object;

    .line 163
    .line 164
    check-cast p0, Lhjh;

    .line 165
    .line 166
    iget-object v0, p0, Lhjh;->c:Ljava/lang/String;

    .line 167
    .line 168
    iget-object p0, p0, Lhjh;->d:Ljava/lang/String;

    .line 169
    .line 170
    filled-new-array {v0, p0}, [Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    check-cast p1, Lfyv;

    .line 175
    .line 176
    invoke-static {p1, p0}, Lhjf;->b(Lfyv;[Ljava/lang/String;)Z

    .line 177
    .line 178
    .line 179
    move-result v0

    .line 180
    return v0

    .line 181
    :pswitch_b
    check-cast p1, Limy;

    .line 182
    .line 183
    sget p0, Lhjf;->d:I

    .line 184
    .line 185
    iget-object p0, p1, Limy;->c:Ljava/lang/Object;

    .line 186
    .line 187
    iget-object p1, p1, Limy;->a:Ljava/lang/Object;

    .line 188
    .line 189
    check-cast p0, Lhjh;

    .line 190
    .line 191
    iget-object v0, p0, Lhjh;->c:Ljava/lang/String;

    .line 192
    .line 193
    iget-object v1, p0, Lhjh;->d:Ljava/lang/String;

    .line 194
    .line 195
    iget-object p0, p0, Lhjh;->e:Ljava/lang/String;

    .line 196
    .line 197
    filled-new-array {v0, v1, p0}, [Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p1, Lfyv;

    .line 202
    .line 203
    invoke-static {p1, p0}, Lhjf;->b(Lfyv;[Ljava/lang/String;)Z

    .line 204
    .line 205
    .line 206
    move-result v0

    .line 207
    goto :goto_3

    .line 208
    :pswitch_c
    check-cast p1, Ljava/lang/String;

    .line 209
    .line 210
    sget-object p0, Lhat;->a:Lxhg;

    .line 211
    .line 212
    const-string p0, "StickerService/SearchStickers"

    .line 213
    .line 214
    invoke-virtual {p1, p0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 215
    .line 216
    .line 217
    move-result v0

    .line 218
    goto :goto_3

    .line 219
    :pswitch_d
    check-cast p1, Ljava/lang/String;

    .line 220
    .line 221
    sget-object p0, Lhat;->a:Lxhg;

    .line 222
    .line 223
    const-string p0, "StickerService/SuggestStickerQueries"

    .line 224
    .line 225
    invoke-virtual {p1, p0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 226
    .line 227
    .line 228
    move-result v0

    .line 229
    goto :goto_3

    .line 230
    :pswitch_e
    check-cast p1, Ljava/lang/String;

    .line 231
    .line 232
    sget-object p0, Lhat;->a:Lxhg;

    .line 233
    .line 234
    const-string p0, "StickerService/ListStickerPacks"

    .line 235
    .line 236
    invoke-virtual {p1, p0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 237
    .line 238
    .line 239
    move-result v0

    .line 240
    goto :goto_3

    .line 241
    :pswitch_f
    check-cast p1, Lrpa;

    .line 242
    .line 243
    sget-object p0, Lgqt;->b:Lomh;

    .line 244
    .line 245
    if-eqz p1, :cond_4

    .line 246
    .line 247
    iget-object p0, p1, Lrpa;->a:Lwyx;

    .line 248
    .line 249
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 250
    .line 251
    .line 252
    move-result p0

    .line 253
    if-eqz p0, :cond_5

    .line 254
    .line 255
    goto :goto_2

    .line 256
    :pswitch_10
    check-cast p1, Lwyx;

    .line 257
    .line 258
    sget-object p0, Lgqt;->b:Lomh;

    .line 259
    .line 260
    if-eqz p1, :cond_4

    .line 261
    .line 262
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 263
    .line 264
    .line 265
    move-result p0

    .line 266
    if-eqz p0, :cond_5

    .line 267
    .line 268
    goto :goto_2

    .line 269
    :pswitch_11
    check-cast p1, Lzeg;

    .line 270
    .line 271
    iget p0, p1, Lzeg;->d:I

    .line 272
    .line 273
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 274
    .line 275
    .line 276
    move-result-object p0

    .line 277
    if-nez p0, :cond_1

    .line 278
    .line 279
    sget-object p0, Lzdq;->a:Lzdq;

    .line 280
    .line 281
    :cond_1
    sget-object p1, Lzdq;->H:Lzdq;

    .line 282
    .line 283
    if-ne p0, p1, :cond_5

    .line 284
    .line 285
    goto :goto_2

    .line 286
    :pswitch_12
    check-cast p1, Lzeg;

    .line 287
    .line 288
    sget p0, Lgkd;->a:I

    .line 289
    .line 290
    iget p0, p1, Lzeg;->d:I

    .line 291
    .line 292
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    if-nez p0, :cond_2

    .line 297
    .line 298
    sget-object p0, Lzdq;->a:Lzdq;

    .line 299
    .line 300
    :cond_2
    sget-object p1, Lzdq;->y:Lzdq;

    .line 301
    .line 302
    if-ne p0, p1, :cond_5

    .line 303
    .line 304
    goto :goto_2

    .line 305
    :pswitch_13
    check-cast p1, Lzeg;

    .line 306
    .line 307
    iget p0, p1, Lzeg;->d:I

    .line 308
    .line 309
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 310
    .line 311
    .line 312
    move-result-object p0

    .line 313
    if-nez p0, :cond_3

    .line 314
    .line 315
    sget-object p0, Lzdq;->a:Lzdq;

    .line 316
    .line 317
    :cond_3
    sget-object p1, Lzdq;->y:Lzdq;

    .line 318
    .line 319
    if-ne p0, p1, :cond_5

    .line 320
    .line 321
    :cond_4
    :goto_2
    move v0, v1

    .line 322
    :cond_5
    :goto_3
    return v0

    .line 323
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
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
