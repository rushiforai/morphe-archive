.class public final Lkwc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable$Creator;


# virtual methods
.method public final bridge synthetic createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;
    .locals 43

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    invoke-static {v0}, Llqe;->P(Landroid/os/Parcel;)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v4, -0x1

    .line 9
    const/high16 v5, 0x3f800000    # 1.0f

    .line 10
    .line 11
    const/4 v6, 0x0

    .line 12
    move v7, v2

    .line 13
    move v8, v7

    .line 14
    move v9, v8

    .line 15
    move v10, v9

    .line 16
    move v11, v10

    .line 17
    move v13, v11

    .line 18
    move v14, v13

    .line 19
    move/from16 v19, v14

    .line 20
    .line 21
    move/from16 v28, v19

    .line 22
    .line 23
    move/from16 v29, v28

    .line 24
    .line 25
    move/from16 v32, v29

    .line 26
    .line 27
    move/from16 v36, v32

    .line 28
    .line 29
    move/from16 v40, v36

    .line 30
    .line 31
    move/from16 v42, v40

    .line 32
    .line 33
    move/from16 v35, v4

    .line 34
    .line 35
    move/from16 v37, v35

    .line 36
    .line 37
    move/from16 v38, v37

    .line 38
    .line 39
    move/from16 v30, v5

    .line 40
    .line 41
    move/from16 v31, v30

    .line 42
    .line 43
    move/from16 v34, v31

    .line 44
    .line 45
    move v15, v6

    .line 46
    move/from16 v16, v15

    .line 47
    .line 48
    move/from16 v21, v16

    .line 49
    .line 50
    move/from16 v22, v21

    .line 51
    .line 52
    move/from16 v33, v22

    .line 53
    .line 54
    const/4 v4, 0x0

    .line 55
    const/4 v12, 0x0

    .line 56
    const/16 v17, 0x0

    .line 57
    .line 58
    const/16 v18, 0x0

    .line 59
    .line 60
    const/16 v20, 0x0

    .line 61
    .line 62
    const/16 v23, 0x0

    .line 63
    .line 64
    const/16 v24, 0x0

    .line 65
    .line 66
    const/16 v25, 0x0

    .line 67
    .line 68
    const/16 v27, 0x0

    .line 69
    .line 70
    const/16 v39, 0x0

    .line 71
    .line 72
    move/from16 v5, v42

    .line 73
    .line 74
    move v6, v5

    .line 75
    :goto_0
    invoke-virtual {v0}, Landroid/os/Parcel;->dataPosition()I

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    if-ge v3, v1, :cond_0

    .line 80
    .line 81
    invoke-virtual {v0}, Landroid/os/Parcel;->readInt()I

    .line 82
    .line 83
    .line 84
    move-result v3

    .line 85
    move/from16 v26, v2

    .line 86
    .line 87
    int-to-char v2, v3

    .line 88
    packed-switch v2, :pswitch_data_0

    .line 89
    .line 90
    .line 91
    invoke-static {v0, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 92
    .line 93
    .line 94
    goto/16 :goto_1

    .line 95
    .line 96
    :pswitch_0
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    move/from16 v42, v2

    .line 101
    .line 102
    goto/16 :goto_1

    .line 103
    .line 104
    :pswitch_1
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    goto/16 :goto_2

    .line 109
    .line 110
    :pswitch_2
    invoke-static {v0, v3}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    move/from16 v40, v2

    .line 115
    .line 116
    goto/16 :goto_1

    .line 117
    .line 118
    :pswitch_3
    invoke-static {v0, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v39

    .line 122
    goto/16 :goto_1

    .line 123
    .line 124
    :pswitch_4
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 125
    .line 126
    .line 127
    move-result v2

    .line 128
    move/from16 v38, v2

    .line 129
    .line 130
    goto/16 :goto_1

    .line 131
    .line 132
    :pswitch_5
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    move/from16 v37, v2

    .line 137
    .line 138
    goto/16 :goto_1

    .line 139
    .line 140
    :pswitch_6
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 141
    .line 142
    .line 143
    move-result v2

    .line 144
    move/from16 v36, v2

    .line 145
    .line 146
    goto/16 :goto_1

    .line 147
    .line 148
    :pswitch_7
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 149
    .line 150
    .line 151
    move-result v2

    .line 152
    move/from16 v35, v2

    .line 153
    .line 154
    goto/16 :goto_1

    .line 155
    .line 156
    :pswitch_8
    invoke-static {v0, v3}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 157
    .line 158
    .line 159
    move-result v2

    .line 160
    move/from16 v34, v2

    .line 161
    .line 162
    goto/16 :goto_1

    .line 163
    .line 164
    :pswitch_9
    invoke-static {v0, v3}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    move/from16 v33, v2

    .line 169
    .line 170
    goto/16 :goto_1

    .line 171
    .line 172
    :pswitch_a
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 173
    .line 174
    .line 175
    move-result v2

    .line 176
    move/from16 v32, v2

    .line 177
    .line 178
    goto/16 :goto_1

    .line 179
    .line 180
    :pswitch_b
    invoke-static {v0, v3}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 181
    .line 182
    .line 183
    move-result v2

    .line 184
    move/from16 v31, v2

    .line 185
    .line 186
    goto/16 :goto_1

    .line 187
    .line 188
    :pswitch_c
    invoke-static {v0, v3}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 189
    .line 190
    .line 191
    move-result v2

    .line 192
    move/from16 v30, v2

    .line 193
    .line 194
    goto/16 :goto_1

    .line 195
    .line 196
    :pswitch_d
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 197
    .line 198
    .line 199
    move-result v2

    .line 200
    move/from16 v29, v2

    .line 201
    .line 202
    goto/16 :goto_1

    .line 203
    .line 204
    :pswitch_e
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 205
    .line 206
    .line 207
    move-result v2

    .line 208
    move/from16 v28, v2

    .line 209
    .line 210
    goto/16 :goto_1

    .line 211
    .line 212
    :pswitch_f
    sget-object v2, Landroid/graphics/drawable/Icon;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 213
    .line 214
    invoke-static {v0, v3, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    move-object/from16 v27, v2

    .line 219
    .line 220
    check-cast v27, Landroid/graphics/drawable/Icon;

    .line 221
    .line 222
    goto/16 :goto_1

    .line 223
    .line 224
    :pswitch_10
    invoke-static {v0, v3}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 225
    .line 226
    .line 227
    move-result-object v4

    .line 228
    goto/16 :goto_1

    .line 229
    .line 230
    :pswitch_11
    invoke-static {v0, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v25

    .line 234
    goto/16 :goto_1

    .line 235
    .line 236
    :pswitch_12
    invoke-static {v0, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v24

    .line 240
    goto/16 :goto_1

    .line 241
    .line 242
    :pswitch_13
    invoke-static {v0, v3}, Llqe;->S(Landroid/os/Parcel;I)Landroid/os/IBinder;

    .line 243
    .line 244
    .line 245
    move-result-object v23

    .line 246
    goto/16 :goto_1

    .line 247
    .line 248
    :pswitch_14
    invoke-static {v0, v3}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 249
    .line 250
    .line 251
    move-result v2

    .line 252
    move/from16 v22, v2

    .line 253
    .line 254
    goto/16 :goto_1

    .line 255
    .line 256
    :pswitch_15
    invoke-static {v0, v3}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 257
    .line 258
    .line 259
    move-result v2

    .line 260
    move/from16 v21, v2

    .line 261
    .line 262
    goto/16 :goto_1

    .line 263
    .line 264
    :pswitch_16
    invoke-static {v0, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object v20

    .line 268
    goto/16 :goto_1

    .line 269
    .line 270
    :pswitch_17
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 271
    .line 272
    .line 273
    move-result v2

    .line 274
    move/from16 v19, v2

    .line 275
    .line 276
    goto/16 :goto_1

    .line 277
    .line 278
    :pswitch_18
    invoke-static {v0, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v18

    .line 282
    goto/16 :goto_1

    .line 283
    .line 284
    :pswitch_19
    sget-object v2, Landroid/graphics/drawable/Icon;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 285
    .line 286
    invoke-static {v0, v3, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 287
    .line 288
    .line 289
    move-result-object v2

    .line 290
    move-object/from16 v17, v2

    .line 291
    .line 292
    check-cast v17, Landroid/graphics/drawable/Icon;

    .line 293
    .line 294
    goto :goto_1

    .line 295
    :pswitch_1a
    invoke-static {v0, v3}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 296
    .line 297
    .line 298
    move-result v2

    .line 299
    move/from16 v16, v2

    .line 300
    .line 301
    goto :goto_1

    .line 302
    :pswitch_1b
    invoke-static {v0, v3}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 303
    .line 304
    .line 305
    move-result v2

    .line 306
    move v15, v2

    .line 307
    goto :goto_1

    .line 308
    :pswitch_1c
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 309
    .line 310
    .line 311
    move-result v2

    .line 312
    move v14, v2

    .line 313
    goto :goto_1

    .line 314
    :pswitch_1d
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 315
    .line 316
    .line 317
    move-result v2

    .line 318
    move v13, v2

    .line 319
    goto :goto_1

    .line 320
    :pswitch_1e
    sget-object v2, Landroid/graphics/drawable/Icon;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 321
    .line 322
    invoke-static {v0, v3, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 323
    .line 324
    .line 325
    move-result-object v2

    .line 326
    move-object v12, v2

    .line 327
    check-cast v12, Landroid/graphics/drawable/Icon;

    .line 328
    .line 329
    goto :goto_1

    .line 330
    :pswitch_1f
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 331
    .line 332
    .line 333
    move-result v2

    .line 334
    move v11, v2

    .line 335
    goto :goto_1

    .line 336
    :pswitch_20
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 337
    .line 338
    .line 339
    move-result v2

    .line 340
    move v10, v2

    .line 341
    goto :goto_1

    .line 342
    :pswitch_21
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 343
    .line 344
    .line 345
    move-result v2

    .line 346
    move v9, v2

    .line 347
    goto :goto_1

    .line 348
    :pswitch_22
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 349
    .line 350
    .line 351
    move-result v2

    .line 352
    move v8, v2

    .line 353
    goto :goto_1

    .line 354
    :pswitch_23
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 355
    .line 356
    .line 357
    move-result v2

    .line 358
    move v7, v2

    .line 359
    goto :goto_1

    .line 360
    :pswitch_24
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 361
    .line 362
    .line 363
    move-result v2

    .line 364
    move v6, v2

    .line 365
    goto :goto_1

    .line 366
    :pswitch_25
    invoke-static {v0, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 367
    .line 368
    .line 369
    move-result v2

    .line 370
    move v5, v2

    .line 371
    :goto_1
    move/from16 v2, v26

    .line 372
    .line 373
    :goto_2
    goto/16 :goto_0

    .line 374
    .line 375
    :cond_0
    move/from16 v26, v2

    .line 376
    .line 377
    invoke-static {v0, v1}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 378
    .line 379
    .line 380
    new-instance v0, Lkwb;

    .line 381
    .line 382
    if-eqz v4, :cond_1

    .line 383
    .line 384
    const-string v1, "accessibility_pane_title"

    .line 385
    .line 386
    invoke-virtual {v4, v1}, Landroid/os/Bundle;->getCharSequence(Ljava/lang/String;)Ljava/lang/CharSequence;

    .line 387
    .line 388
    .line 389
    move-result-object v3

    .line 390
    goto :goto_3

    .line 391
    :cond_1
    const/4 v3, 0x0

    .line 392
    :goto_3
    if-nez v26, :cond_2

    .line 393
    .line 394
    move/from16 v41, v11

    .line 395
    .line 396
    goto :goto_4

    .line 397
    :cond_2
    move/from16 v41, v26

    .line 398
    .line 399
    :goto_4
    move-object v4, v0

    .line 400
    move-object/from16 v26, v3

    .line 401
    .line 402
    invoke-direct/range {v4 .. v42}, Lkwb;-><init>(IIIIIIILandroid/graphics/drawable/Icon;IIFFLandroid/graphics/drawable/Icon;Ljava/lang/String;ILjava/lang/String;FFLandroid/os/IBinder;Ljava/lang/String;Ljava/lang/String;Ljava/lang/CharSequence;Landroid/graphics/drawable/Icon;IIFFIFFIIIILjava/lang/String;ZII)V

    .line 403
    .line 404
    .line 405
    return-object v4

    .line 406
    nop

    .line 407
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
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

.method public final synthetic newArray(I)[Ljava/lang/Object;
    .locals 0

    .line 1
    new-array p0, p1, [Lkwb;

    .line 2
    .line 3
    return-object p0
.end method
