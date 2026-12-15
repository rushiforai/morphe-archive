.class public final Leod;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable$Creator;


# virtual methods
.method public final bridge synthetic createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;
    .locals 29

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
    const/4 v3, 0x0

    .line 9
    const/high16 v4, 0x3f800000    # 1.0f

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    move-object v6, v2

    .line 13
    move-object v9, v6

    .line 14
    move-object v12, v9

    .line 15
    move-object v15, v12

    .line 16
    move-object/from16 v16, v15

    .line 17
    .line 18
    move-object/from16 v18, v16

    .line 19
    .line 20
    move-object/from16 v20, v18

    .line 21
    .line 22
    move-object/from16 v23, v20

    .line 23
    .line 24
    move-object/from16 v25, v23

    .line 25
    .line 26
    move-object/from16 v26, v25

    .line 27
    .line 28
    move-object/from16 v28, v26

    .line 29
    .line 30
    move v7, v3

    .line 31
    move v8, v7

    .line 32
    move v10, v8

    .line 33
    move v11, v10

    .line 34
    move v13, v11

    .line 35
    move v14, v13

    .line 36
    move/from16 v17, v14

    .line 37
    .line 38
    move/from16 v19, v17

    .line 39
    .line 40
    move/from16 v21, v19

    .line 41
    .line 42
    move/from16 v24, v21

    .line 43
    .line 44
    move/from16 v27, v24

    .line 45
    .line 46
    move/from16 v22, v4

    .line 47
    .line 48
    move v4, v5

    .line 49
    move-object/from16 v3, v28

    .line 50
    .line 51
    move/from16 v5, v27

    .line 52
    .line 53
    :goto_0
    invoke-virtual {v0}, Landroid/os/Parcel;->dataPosition()I

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    if-ge v2, v1, :cond_0

    .line 58
    .line 59
    invoke-virtual {v0}, Landroid/os/Parcel;->readInt()I

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    move-object/from16 p0, v3

    .line 64
    .line 65
    int-to-char v3, v2

    .line 66
    packed-switch v3, :pswitch_data_0

    .line 67
    .line 68
    .line 69
    invoke-static {v0, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 70
    .line 71
    .line 72
    move-object/from16 v3, p0

    .line 73
    .line 74
    goto/16 :goto_1

    .line 75
    .line 76
    :pswitch_0
    sget-object v3, Leov;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 77
    .line 78
    invoke-static {v0, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    check-cast v2, Leov;

    .line 83
    .line 84
    move-object/from16 v3, p0

    .line 85
    .line 86
    move-object/from16 v28, v2

    .line 87
    .line 88
    goto/16 :goto_1

    .line 89
    .line 90
    :pswitch_1
    invoke-static {v0, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    move-object/from16 v3, p0

    .line 95
    .line 96
    move/from16 v27, v2

    .line 97
    .line 98
    goto/16 :goto_1

    .line 99
    .line 100
    :pswitch_2
    sget-object v3, Leou;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 101
    .line 102
    invoke-static {v0, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    check-cast v2, Leou;

    .line 107
    .line 108
    move-object/from16 v3, p0

    .line 109
    .line 110
    move-object/from16 v26, v2

    .line 111
    .line 112
    goto/16 :goto_1

    .line 113
    .line 114
    :pswitch_3
    sget-object v3, Lemy;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 115
    .line 116
    invoke-static {v0, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    check-cast v2, Lemy;

    .line 121
    .line 122
    move-object/from16 v3, p0

    .line 123
    .line 124
    move-object/from16 v25, v2

    .line 125
    .line 126
    goto/16 :goto_1

    .line 127
    .line 128
    :pswitch_4
    invoke-static {v0, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    move-object/from16 v3, p0

    .line 133
    .line 134
    move/from16 v24, v2

    .line 135
    .line 136
    goto/16 :goto_1

    .line 137
    .line 138
    :pswitch_5
    sget-object v3, Leol;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 139
    .line 140
    invoke-static {v0, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    check-cast v2, Leol;

    .line 145
    .line 146
    move-object/from16 v3, p0

    .line 147
    .line 148
    move-object/from16 v23, v2

    .line 149
    .line 150
    goto/16 :goto_1

    .line 151
    .line 152
    :pswitch_6
    invoke-static {v0, v2}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 153
    .line 154
    .line 155
    move-result v2

    .line 156
    move-object/from16 v3, p0

    .line 157
    .line 158
    move/from16 v22, v2

    .line 159
    .line 160
    goto/16 :goto_1

    .line 161
    .line 162
    :pswitch_7
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 163
    .line 164
    .line 165
    move-result v2

    .line 166
    move-object/from16 v3, p0

    .line 167
    .line 168
    move/from16 v21, v2

    .line 169
    .line 170
    goto/16 :goto_1

    .line 171
    .line 172
    :pswitch_8
    sget-object v3, Leoa;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 173
    .line 174
    invoke-static {v0, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    check-cast v2, Leoa;

    .line 179
    .line 180
    move-object/from16 v3, p0

    .line 181
    .line 182
    move-object/from16 v20, v2

    .line 183
    .line 184
    goto/16 :goto_1

    .line 185
    .line 186
    :pswitch_9
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 187
    .line 188
    .line 189
    move-result v2

    .line 190
    move-object/from16 v3, p0

    .line 191
    .line 192
    move/from16 v19, v2

    .line 193
    .line 194
    goto/16 :goto_1

    .line 195
    .line 196
    :pswitch_a
    sget-object v3, Leox;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 197
    .line 198
    invoke-static {v0, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    check-cast v2, Leox;

    .line 203
    .line 204
    move-object/from16 v3, p0

    .line 205
    .line 206
    move-object/from16 v18, v2

    .line 207
    .line 208
    goto/16 :goto_1

    .line 209
    .line 210
    :pswitch_b
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 211
    .line 212
    .line 213
    move-result v2

    .line 214
    move-object/from16 v3, p0

    .line 215
    .line 216
    move/from16 v17, v2

    .line 217
    .line 218
    goto/16 :goto_1

    .line 219
    .line 220
    :pswitch_c
    invoke-static {v0, v2}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 221
    .line 222
    .line 223
    move-result-object v2

    .line 224
    move-object/from16 v3, p0

    .line 225
    .line 226
    move-object/from16 v16, v2

    .line 227
    .line 228
    goto/16 :goto_1

    .line 229
    .line 230
    :pswitch_d
    invoke-static {v0, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v2

    .line 234
    move-object/from16 v3, p0

    .line 235
    .line 236
    move-object v15, v2

    .line 237
    goto/16 :goto_1

    .line 238
    .line 239
    :pswitch_e
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 240
    .line 241
    .line 242
    move-result v2

    .line 243
    move-object/from16 v3, p0

    .line 244
    .line 245
    move v14, v2

    .line 246
    goto/16 :goto_1

    .line 247
    .line 248
    :pswitch_f
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 249
    .line 250
    .line 251
    move-result v2

    .line 252
    move-object/from16 v3, p0

    .line 253
    .line 254
    move v13, v2

    .line 255
    goto/16 :goto_1

    .line 256
    .line 257
    :pswitch_10
    invoke-static {v0, v2}, Llqe;->S(Landroid/os/Parcel;I)Landroid/os/IBinder;

    .line 258
    .line 259
    .line 260
    move-result-object v2

    .line 261
    move-object/from16 v3, p0

    .line 262
    .line 263
    move-object v12, v2

    .line 264
    goto :goto_1

    .line 265
    :pswitch_11
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 266
    .line 267
    .line 268
    move-result v2

    .line 269
    move-object/from16 v3, p0

    .line 270
    .line 271
    move v11, v2

    .line 272
    goto :goto_1

    .line 273
    :pswitch_12
    invoke-static {v0, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 274
    .line 275
    .line 276
    move-result v2

    .line 277
    move-object/from16 v3, p0

    .line 278
    .line 279
    move v10, v2

    .line 280
    goto :goto_1

    .line 281
    :pswitch_13
    invoke-static {v0, v2}, Llqe;->S(Landroid/os/Parcel;I)Landroid/os/IBinder;

    .line 282
    .line 283
    .line 284
    move-result-object v2

    .line 285
    move-object/from16 v3, p0

    .line 286
    .line 287
    move-object v9, v2

    .line 288
    goto :goto_1

    .line 289
    :pswitch_14
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 290
    .line 291
    .line 292
    move-result v2

    .line 293
    move-object/from16 v3, p0

    .line 294
    .line 295
    move v8, v2

    .line 296
    goto :goto_1

    .line 297
    :pswitch_15
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 298
    .line 299
    .line 300
    move-result v2

    .line 301
    move-object/from16 v3, p0

    .line 302
    .line 303
    move v7, v2

    .line 304
    goto :goto_1

    .line 305
    :pswitch_16
    invoke-static {v0, v2}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 306
    .line 307
    .line 308
    move-result-object v2

    .line 309
    move-object/from16 v3, p0

    .line 310
    .line 311
    move-object v6, v2

    .line 312
    goto :goto_1

    .line 313
    :pswitch_17
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 314
    .line 315
    .line 316
    move-result v2

    .line 317
    move-object/from16 v3, p0

    .line 318
    .line 319
    move v5, v2

    .line 320
    goto :goto_1

    .line 321
    :pswitch_18
    invoke-static {v0, v2}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 322
    .line 323
    .line 324
    move-result v2

    .line 325
    move-object/from16 v3, p0

    .line 326
    .line 327
    move v4, v2

    .line 328
    goto :goto_1

    .line 329
    :pswitch_19
    sget-object v3, Lenz;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 330
    .line 331
    invoke-static {v0, v2, v3}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 332
    .line 333
    .line 334
    move-result-object v2

    .line 335
    move-object v3, v2

    .line 336
    :goto_1
    goto/16 :goto_0

    .line 337
    .line 338
    :cond_0
    invoke-static {v0, v1}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 339
    .line 340
    .line 341
    new-instance v2, Leoc;

    .line 342
    .line 343
    invoke-direct/range {v2 .. v28}, Leoc;-><init>(Ljava/util/List;FILjava/util/List;IILandroid/os/IBinder;ZILandroid/os/IBinder;IILjava/lang/String;Landroid/os/Bundle;ILeox;ILeoa;IFLeol;ZLemy;Leou;ZLeov;)V

    .line 344
    .line 345
    .line 346
    return-object v2

    .line 347
    :pswitch_data_0
    .packed-switch 0x1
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
    new-array p0, p1, [Leoc;

    .line 2
    .line 3
    return-object p0
.end method
