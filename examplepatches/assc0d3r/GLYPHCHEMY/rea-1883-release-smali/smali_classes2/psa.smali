.class public final synthetic Lpsa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpsa;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpsa;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 3

    .line 1
    iget v0, p0, Lpsa;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Lpux;

    .line 9
    .line 10
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {p0}, Lptl;->m()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0

    .line 23
    :pswitch_0
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lpsj;

    .line 26
    .line 27
    iget-object v0, p0, Lpsj;->l:Lptv;

    .line 28
    .line 29
    invoke-virtual {v0}, Lptv;->K()Lpnt;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {p0, v0}, Lpsj;->C(Lpnt;)F

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    float-to-int p0, p0

    .line 38
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0

    .line 43
    :pswitch_1
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 44
    .line 45
    return-object p0

    .line 46
    :pswitch_2
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast p0, Lpsj;

    .line 49
    .line 50
    iget-boolean p0, p0, Lpsj;->n:Z

    .line 51
    .line 52
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0

    .line 57
    :pswitch_3
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lpsj;

    .line 60
    .line 61
    invoke-virtual {p0}, Lpsj;->I()Lpsi;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    iget p0, p0, Lpsi;->c:I

    .line 66
    .line 67
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    return-object p0

    .line 72
    :pswitch_4
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Lpsj;

    .line 75
    .line 76
    iget-object v0, p0, Lpsj;->e:Landroid/graphics/Rect;

    .line 77
    .line 78
    iget-object p0, p0, Lpsj;->j:Lpsu;

    .line 79
    .line 80
    invoke-interface {p0, v0}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    return-object p0

    .line 85
    :pswitch_5
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast p0, Lpsj;

    .line 88
    .line 89
    invoke-virtual {p0}, Lpsj;->I()Lpsi;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    iget p0, p0, Lpsi;->e:I

    .line 94
    .line 95
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    return-object p0

    .line 100
    :pswitch_6
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast p0, Lpsj;

    .line 103
    .line 104
    invoke-virtual {p0}, Lpsj;->I()Lpsi;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    iget-object p0, p0, Lpsi;->b:Landroid/view/ViewOutlineProvider;

    .line 109
    .line 110
    return-object p0

    .line 111
    :pswitch_7
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p0, Lpsj;

    .line 114
    .line 115
    invoke-virtual {p0}, Lpsj;->H()I

    .line 116
    .line 117
    .line 118
    move-result p0

    .line 119
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    return-object p0

    .line 124
    :pswitch_8
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast p0, Lpsj;

    .line 127
    .line 128
    invoke-virtual {p0}, Lpsj;->D()F

    .line 129
    .line 130
    .line 131
    move-result p0

    .line 132
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    return-object p0

    .line 137
    :pswitch_9
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast p0, Lpsj;

    .line 140
    .line 141
    invoke-virtual {p0}, Lpsj;->D()F

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    return-object p0

    .line 150
    :pswitch_a
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast p0, Lpsj;

    .line 153
    .line 154
    invoke-virtual {p0}, Lpsj;->F()I

    .line 155
    .line 156
    .line 157
    move-result p0

    .line 158
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    return-object p0

    .line 163
    :pswitch_b
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast p0, Lpsj;

    .line 166
    .line 167
    invoke-virtual {p0}, Lpsj;->G()I

    .line 168
    .line 169
    .line 170
    move-result p0

    .line 171
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    return-object p0

    .line 176
    :pswitch_c
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 177
    .line 178
    move-object v0, p0

    .line 179
    check-cast v0, Lpsd;

    .line 180
    .line 181
    iget-object v0, v0, Lpsd;->p:Lpjl;

    .line 182
    .line 183
    if-eqz v0, :cond_0

    .line 184
    .line 185
    invoke-interface {v0}, Lpjl;->g()Z

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    if-eqz v1, :cond_0

    .line 190
    .line 191
    invoke-interface {v0}, Lpjl;->a()F

    .line 192
    .line 193
    .line 194
    move-result p0

    .line 195
    goto :goto_0

    .line 196
    :cond_0
    check-cast p0, Lpux;

    .line 197
    .line 198
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    invoke-virtual {p0}, Lptl;->b()F

    .line 203
    .line 204
    .line 205
    move-result p0

    .line 206
    :goto_0
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    return-object p0

    .line 211
    :pswitch_d
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast p0, Lpux;

    .line 214
    .line 215
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    invoke-virtual {p0}, Lptl;->i()I

    .line 220
    .line 221
    .line 222
    move-result p0

    .line 223
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    return-object p0

    .line 228
    :pswitch_e
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 229
    .line 230
    check-cast p0, Lpux;

    .line 231
    .line 232
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    invoke-virtual {p0}, Lptl;->m()I

    .line 237
    .line 238
    .line 239
    move-result p0

    .line 240
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    goto :goto_2

    .line 245
    :pswitch_f
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 246
    .line 247
    check-cast p0, Landroid/graphics/Point;

    .line 248
    .line 249
    iget p0, p0, Landroid/graphics/Point;->x:I

    .line 250
    .line 251
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    goto :goto_2

    .line 256
    :pswitch_10
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast p0, Lptv;

    .line 259
    .line 260
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    goto :goto_2

    .line 265
    :pswitch_11
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 266
    .line 267
    check-cast p0, Lpsd;

    .line 268
    .line 269
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 270
    .line 271
    invoke-virtual {v0}, Lptv;->K()Lpnt;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    invoke-virtual {p0, v0}, Lpsd;->C(Lpnt;)F

    .line 276
    .line 277
    .line 278
    move-result p0

    .line 279
    float-to-int p0, p0

    .line 280
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    goto :goto_2

    .line 285
    :pswitch_12
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 286
    .line 287
    move-object v0, p0

    .line 288
    check-cast v0, Lpsd;

    .line 289
    .line 290
    iget-object v1, v0, Lpsd;->p:Lpjl;

    .line 291
    .line 292
    if-eqz v1, :cond_1

    .line 293
    .line 294
    invoke-interface {v1}, Lpjl;->g()Z

    .line 295
    .line 296
    .line 297
    move-result v2

    .line 298
    if-eqz v2, :cond_1

    .line 299
    .line 300
    invoke-interface {v1}, Lpjl;->b()I

    .line 301
    .line 302
    .line 303
    move-result p0

    .line 304
    goto :goto_1

    .line 305
    :cond_1
    iget-boolean v0, v0, Lpsd;->s:Z

    .line 306
    .line 307
    if-eqz v0, :cond_2

    .line 308
    .line 309
    check-cast p0, Lpux;

    .line 310
    .line 311
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    invoke-virtual {p0}, Lptl;->h()I

    .line 316
    .line 317
    .line 318
    move-result p0

    .line 319
    goto :goto_1

    .line 320
    :cond_2
    check-cast p0, Lpux;

    .line 321
    .line 322
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    invoke-virtual {v0}, Lptl;->h()I

    .line 327
    .line 328
    .line 329
    move-result v0

    .line 330
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 331
    .line 332
    .line 333
    move-result-object v1

    .line 334
    invoke-virtual {v1}, Lptl;->r()I

    .line 335
    .line 336
    .line 337
    move-result v1

    .line 338
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    invoke-virtual {p0}, Lptl;->n()I

    .line 343
    .line 344
    .line 345
    move-result p0

    .line 346
    invoke-static {v0, v1, p0}, Lbou;->r(III)I

    .line 347
    .line 348
    .line 349
    move-result p0

    .line 350
    :goto_1
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    goto :goto_2

    .line 355
    :pswitch_13
    iget-object p0, p0, Lpsa;->a:Ljava/lang/Object;

    .line 356
    .line 357
    check-cast p0, Lpsd;

    .line 358
    .line 359
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    iget-object p0, p0, Lpsc;->b:Landroid/view/ViewOutlineProvider;

    .line 364
    .line 365
    :goto_2
    return-object p0

    .line 366
    nop

    .line 367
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
