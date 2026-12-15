.class public final Lley;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable$Creator;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lley;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static a(Llmz;Landroid/os/Parcel;I)V
    .locals 3

    .line 1
    const/16 v0, 0x4f45

    .line 2
    .line 3
    invoke-static {p1, v0}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0x40001

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 11
    .line 12
    .line 13
    iget v1, p0, Llmz;->c:I

    .line 14
    .line 15
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 16
    .line 17
    .line 18
    const v1, 0x40002

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 22
    .line 23
    .line 24
    iget v1, p0, Llmz;->d:I

    .line 25
    .line 26
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 27
    .line 28
    .line 29
    const v1, 0x40003

    .line 30
    .line 31
    .line 32
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 33
    .line 34
    .line 35
    iget v1, p0, Llmz;->e:I

    .line 36
    .line 37
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 38
    .line 39
    .line 40
    iget-object v1, p0, Llmz;->f:Ljava/lang/String;

    .line 41
    .line 42
    if-eqz v1, :cond_0

    .line 43
    .line 44
    const/4 v2, 0x4

    .line 45
    invoke-static {p1, v2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-static {p1, v2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 53
    .line 54
    .line 55
    :cond_0
    iget-object v1, p0, Llmz;->g:Landroid/os/IBinder;

    .line 56
    .line 57
    if-eqz v1, :cond_1

    .line 58
    .line 59
    const/4 v2, 0x5

    .line 60
    invoke-static {p1, v2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 65
    .line 66
    .line 67
    invoke-static {p1, v2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 68
    .line 69
    .line 70
    :cond_1
    const/4 v1, 0x6

    .line 71
    iget-object v2, p0, Llmz;->h:[Lcom/google/android/gms/common/api/Scope;

    .line 72
    .line 73
    invoke-static {p1, v1, v2, p2}, Llqe;->J(Landroid/os/Parcel;I[Landroid/os/Parcelable;I)V

    .line 74
    .line 75
    .line 76
    iget-object v1, p0, Llmz;->i:Landroid/os/Bundle;

    .line 77
    .line 78
    if-eqz v1, :cond_2

    .line 79
    .line 80
    const/4 v2, 0x7

    .line 81
    invoke-static {p1, v2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 82
    .line 83
    .line 84
    move-result v2

    .line 85
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeBundle(Landroid/os/Bundle;)V

    .line 86
    .line 87
    .line 88
    invoke-static {p1, v2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 89
    .line 90
    .line 91
    :cond_2
    const/16 v1, 0x8

    .line 92
    .line 93
    iget-object v2, p0, Llmz;->j:Landroid/accounts/Account;

    .line 94
    .line 95
    invoke-static {p1, v1, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 96
    .line 97
    .line 98
    const/16 v1, 0xa

    .line 99
    .line 100
    iget-object v2, p0, Llmz;->k:[Llhz;

    .line 101
    .line 102
    invoke-static {p1, v1, v2, p2}, Llqe;->J(Landroid/os/Parcel;I[Landroid/os/Parcelable;I)V

    .line 103
    .line 104
    .line 105
    const/16 v1, 0xb

    .line 106
    .line 107
    iget-object v2, p0, Llmz;->l:[Llhz;

    .line 108
    .line 109
    invoke-static {p1, v1, v2, p2}, Llqe;->J(Landroid/os/Parcel;I[Landroid/os/Parcelable;I)V

    .line 110
    .line 111
    .line 112
    iget-boolean p2, p0, Llmz;->m:Z

    .line 113
    .line 114
    const v1, 0x4000c

    .line 115
    .line 116
    .line 117
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p1, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 121
    .line 122
    .line 123
    iget p2, p0, Llmz;->n:I

    .line 124
    .line 125
    const v1, 0x4000d

    .line 126
    .line 127
    .line 128
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {p1, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 132
    .line 133
    .line 134
    iget-boolean p2, p0, Llmz;->o:Z

    .line 135
    .line 136
    const v1, 0x4000e

    .line 137
    .line 138
    .line 139
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 140
    .line 141
    .line 142
    invoke-virtual {p1, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 143
    .line 144
    .line 145
    iget-object p0, p0, Llmz;->p:Ljava/lang/String;

    .line 146
    .line 147
    if-eqz p0, :cond_3

    .line 148
    .line 149
    const/16 p2, 0xf

    .line 150
    .line 151
    invoke-static {p1, p2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 152
    .line 153
    .line 154
    move-result p2

    .line 155
    invoke-virtual {p1, p0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-static {p1, p2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 159
    .line 160
    .line 161
    :cond_3
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 162
    .line 163
    .line 164
    return-void
.end method


# virtual methods
.method public final synthetic createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v0, v0, Lley;->$cid:I

    .line 6
    .line 7
    const/4 v2, 0x5

    .line 8
    const/4 v3, -0x1

    .line 9
    const-wide/16 v4, 0x0

    .line 10
    .line 11
    const/4 v6, 0x3

    .line 12
    const/4 v7, 0x2

    .line 13
    const/4 v8, 0x4

    .line 14
    const/4 v9, 0x1

    .line 15
    const/4 v10, 0x0

    .line 16
    const/4 v11, 0x0

    .line 17
    packed-switch v0, :pswitch_data_0

    .line 18
    .line 19
    .line 20
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    move-object v2, v11

    .line 25
    goto/16 :goto_35

    .line 26
    .line 27
    :pswitch_0
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    :goto_0
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-ge v2, v0, :cond_1

    .line 36
    .line 37
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    int-to-char v4, v2

    .line 42
    if-eq v4, v9, :cond_0

    .line 43
    .line 44
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_0
    invoke-static {v1, v2, v8}, Llqe;->ad(Landroid/os/Parcel;II)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    move v3, v2

    .line 56
    :goto_1
    goto :goto_0

    .line 57
    :cond_1
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 58
    .line 59
    .line 60
    new-instance v0, Lmbx;

    .line 61
    .line 62
    invoke-direct {v0, v3}, Lmbx;-><init>(I)V

    .line 63
    .line 64
    .line 65
    return-object v0

    .line 66
    :pswitch_1
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    move v3, v10

    .line 71
    move v6, v3

    .line 72
    move-object/from16 p0, v11

    .line 73
    .line 74
    move-object/from16 v7, p0

    .line 75
    .line 76
    move-object v8, v7

    .line 77
    move-object v12, v8

    .line 78
    move-object v13, v12

    .line 79
    move-object v14, v13

    .line 80
    move-object v15, v14

    .line 81
    move-object/from16 v16, v15

    .line 82
    .line 83
    move-wide v9, v4

    .line 84
    move v4, v6

    .line 85
    move-object/from16 v5, v16

    .line 86
    .line 87
    :goto_2
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    if-ge v2, v0, :cond_2

    .line 92
    .line 93
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    move/from16 v17, v3

    .line 98
    .line 99
    int-to-char v3, v2

    .line 100
    packed-switch v3, :pswitch_data_1

    .line 101
    .line 102
    .line 103
    :pswitch_2
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 104
    .line 105
    .line 106
    move-object/from16 v2, p0

    .line 107
    .line 108
    goto/16 :goto_5

    .line 109
    .line 110
    :pswitch_3
    invoke-static {v1, v2}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 111
    .line 112
    .line 113
    move-result-object v2

    .line 114
    move-object/from16 v16, v2

    .line 115
    .line 116
    goto/16 :goto_3

    .line 117
    .line 118
    :pswitch_4
    invoke-static {v1, v2}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 119
    .line 120
    .line 121
    move-result-object v2

    .line 122
    move-object v15, v2

    .line 123
    goto :goto_3

    .line 124
    :pswitch_5
    sget-object v3, Landroid/net/Uri;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 125
    .line 126
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 127
    .line 128
    .line 129
    move-result-object v2

    .line 130
    check-cast v2, Landroid/net/Uri;

    .line 131
    .line 132
    move-object v14, v2

    .line 133
    goto :goto_3

    .line 134
    :pswitch_6
    invoke-static {v1, v2}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    move-object v13, v2

    .line 139
    goto :goto_3

    .line 140
    :pswitch_7
    sget-object v3, Llui;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 141
    .line 142
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    check-cast v2, Llui;

    .line 147
    .line 148
    move-object v12, v2

    .line 149
    goto :goto_3

    .line 150
    :pswitch_8
    sget-object v3, Landroid/net/Uri;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 151
    .line 152
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 153
    .line 154
    .line 155
    move-result-object v2

    .line 156
    check-cast v2, Landroid/net/Uri;

    .line 157
    .line 158
    move-object v11, v2

    .line 159
    goto :goto_3

    .line 160
    :pswitch_9
    invoke-static {v1, v2}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 161
    .line 162
    .line 163
    move-result-wide v2

    .line 164
    move-wide v9, v2

    .line 165
    goto :goto_3

    .line 166
    :pswitch_a
    sget-object v3, Lluf;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 167
    .line 168
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    check-cast v2, Lluf;

    .line 173
    .line 174
    move-object v8, v2

    .line 175
    goto :goto_3

    .line 176
    :pswitch_b
    sget-object v3, Landroid/net/Uri;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 177
    .line 178
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    check-cast v2, Landroid/net/Uri;

    .line 183
    .line 184
    move-object v7, v2

    .line 185
    goto :goto_3

    .line 186
    :pswitch_c
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 187
    .line 188
    .line 189
    move-result v2

    .line 190
    move v6, v2

    .line 191
    goto :goto_3

    .line 192
    :pswitch_d
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    move-object v5, v2

    .line 197
    goto :goto_3

    .line 198
    :pswitch_e
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 199
    .line 200
    .line 201
    move-result v2

    .line 202
    move v4, v2

    .line 203
    :goto_3
    move/from16 v3, v17

    .line 204
    .line 205
    goto :goto_4

    .line 206
    :pswitch_f
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 207
    .line 208
    .line 209
    move-result v2

    .line 210
    move v3, v2

    .line 211
    :goto_4
    move-object/from16 v2, p0

    .line 212
    .line 213
    goto :goto_6

    .line 214
    :pswitch_10
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    :goto_5
    move/from16 v3, v17

    .line 219
    .line 220
    :goto_6
    move-object/from16 p0, v2

    .line 221
    .line 222
    goto/16 :goto_2

    .line 223
    .line 224
    :cond_2
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 225
    .line 226
    .line 227
    new-instance v1, Llue;

    .line 228
    .line 229
    move-object/from16 v2, p0

    .line 230
    .line 231
    invoke-direct/range {v1 .. v16}, Llue;-><init>(Ljava/lang/String;IZLjava/lang/String;ILandroid/net/Uri;Lluf;JLandroid/net/Uri;Llui;[BLandroid/net/Uri;Landroid/os/Bundle;[B)V

    .line 232
    .line 233
    .line 234
    goto/16 :goto_2d

    .line 235
    .line 236
    :pswitch_11
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 237
    .line 238
    .line 239
    move-result v0

    .line 240
    move-object v2, v11

    .line 241
    move-object v3, v2

    .line 242
    :goto_7
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 243
    .line 244
    .line 245
    move-result v4

    .line 246
    if-ge v4, v0, :cond_7

    .line 247
    .line 248
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 249
    .line 250
    .line 251
    move-result v4

    .line 252
    int-to-char v5, v4

    .line 253
    if-eq v5, v9, :cond_6

    .line 254
    .line 255
    if-eq v5, v7, :cond_5

    .line 256
    .line 257
    if-eq v5, v6, :cond_4

    .line 258
    .line 259
    if-eq v5, v8, :cond_3

    .line 260
    .line 261
    invoke-static {v1, v4}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 262
    .line 263
    .line 264
    goto :goto_8

    .line 265
    :cond_3
    invoke-static {v1, v4}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 266
    .line 267
    .line 268
    move-result-object v3

    .line 269
    goto :goto_8

    .line 270
    :cond_4
    invoke-static {v1, v4}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object v2

    .line 274
    goto :goto_8

    .line 275
    :cond_5
    invoke-static {v1, v4}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 276
    .line 277
    .line 278
    move-result v4

    .line 279
    move v10, v4

    .line 280
    goto :goto_8

    .line 281
    :cond_6
    sget-object v5, Llhz;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 282
    .line 283
    invoke-static {v1, v4, v5}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 284
    .line 285
    .line 286
    move-result-object v4

    .line 287
    move-object v11, v4

    .line 288
    :goto_8
    goto :goto_7

    .line 289
    :cond_7
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 290
    .line 291
    .line 292
    new-instance v0, Llpf;

    .line 293
    .line 294
    invoke-direct {v0, v11, v10, v2, v3}, Llpf;-><init>(Ljava/util/List;ZLjava/lang/String;Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    return-object v0

    .line 298
    :pswitch_12
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 299
    .line 300
    .line 301
    move-result v0

    .line 302
    move v2, v10

    .line 303
    :goto_9
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 304
    .line 305
    .line 306
    move-result v3

    .line 307
    if-ge v3, v0, :cond_a

    .line 308
    .line 309
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 310
    .line 311
    .line 312
    move-result v3

    .line 313
    int-to-char v4, v3

    .line 314
    if-eq v4, v9, :cond_9

    .line 315
    .line 316
    if-eq v4, v7, :cond_8

    .line 317
    .line 318
    invoke-static {v1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 319
    .line 320
    .line 321
    goto :goto_a

    .line 322
    :cond_8
    invoke-static {v1, v3, v8}, Llqe;->ad(Landroid/os/Parcel;II)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 326
    .line 327
    .line 328
    move-result v2

    .line 329
    goto :goto_a

    .line 330
    :cond_9
    invoke-static {v1, v3}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 331
    .line 332
    .line 333
    move-result v3

    .line 334
    move v10, v3

    .line 335
    :goto_a
    goto :goto_9

    .line 336
    :cond_a
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 337
    .line 338
    .line 339
    new-instance v0, Lloy;

    .line 340
    .line 341
    invoke-direct {v0, v10, v2}, Lloy;-><init>(ZI)V

    .line 342
    .line 343
    .line 344
    return-object v0

    .line 345
    :pswitch_13
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 346
    .line 347
    .line 348
    move-result v0

    .line 349
    :goto_b
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 350
    .line 351
    .line 352
    move-result v2

    .line 353
    if-ge v2, v0, :cond_d

    .line 354
    .line 355
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 356
    .line 357
    .line 358
    move-result v2

    .line 359
    int-to-char v3, v2

    .line 360
    if-eq v3, v9, :cond_c

    .line 361
    .line 362
    if-eq v3, v7, :cond_b

    .line 363
    .line 364
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 365
    .line 366
    .line 367
    goto :goto_c

    .line 368
    :cond_b
    sget-object v3, Llnu;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 369
    .line 370
    invoke-static {v1, v2, v3}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 371
    .line 372
    .line 373
    move-result-object v2

    .line 374
    move-object v11, v2

    .line 375
    goto :goto_c

    .line 376
    :cond_c
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 377
    .line 378
    .line 379
    move-result v2

    .line 380
    move v10, v2

    .line 381
    :goto_c
    goto :goto_b

    .line 382
    :cond_d
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 383
    .line 384
    .line 385
    new-instance v0, Llod;

    .line 386
    .line 387
    invoke-direct {v0, v10, v11}, Llod;-><init>(ILjava/util/List;)V

    .line 388
    .line 389
    .line 390
    return-object v0

    .line 391
    :pswitch_14
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 392
    .line 393
    .line 394
    move-result v0

    .line 395
    move v11, v10

    .line 396
    move v12, v11

    .line 397
    move v13, v12

    .line 398
    move v14, v13

    .line 399
    move v15, v14

    .line 400
    :goto_d
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 401
    .line 402
    .line 403
    move-result v3

    .line 404
    if-ge v3, v0, :cond_13

    .line 405
    .line 406
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 407
    .line 408
    .line 409
    move-result v3

    .line 410
    int-to-char v4, v3

    .line 411
    if-eq v4, v9, :cond_12

    .line 412
    .line 413
    if-eq v4, v7, :cond_11

    .line 414
    .line 415
    if-eq v4, v6, :cond_10

    .line 416
    .line 417
    if-eq v4, v8, :cond_f

    .line 418
    .line 419
    if-eq v4, v2, :cond_e

    .line 420
    .line 421
    invoke-static {v1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 422
    .line 423
    .line 424
    goto :goto_e

    .line 425
    :cond_e
    invoke-static {v1, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 426
    .line 427
    .line 428
    move-result v3

    .line 429
    move v15, v3

    .line 430
    goto :goto_e

    .line 431
    :cond_f
    invoke-static {v1, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 432
    .line 433
    .line 434
    move-result v3

    .line 435
    move v14, v3

    .line 436
    goto :goto_e

    .line 437
    :cond_10
    invoke-static {v1, v3}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 438
    .line 439
    .line 440
    move-result v3

    .line 441
    move v13, v3

    .line 442
    goto :goto_e

    .line 443
    :cond_11
    invoke-static {v1, v3}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 444
    .line 445
    .line 446
    move-result v3

    .line 447
    move v12, v3

    .line 448
    goto :goto_e

    .line 449
    :cond_12
    invoke-static {v1, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 450
    .line 451
    .line 452
    move-result v3

    .line 453
    move v11, v3

    .line 454
    :goto_e
    goto :goto_d

    .line 455
    :cond_13
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 456
    .line 457
    .line 458
    new-instance v10, Llob;

    .line 459
    .line 460
    invoke-direct/range {v10 .. v15}, Llob;-><init>(IZZII)V

    .line 461
    .line 462
    .line 463
    goto/16 :goto_32

    .line 464
    .line 465
    :pswitch_15
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 466
    .line 467
    .line 468
    move-result v0

    .line 469
    move v12, v3

    .line 470
    move-wide v7, v4

    .line 471
    move v2, v10

    .line 472
    move v3, v2

    .line 473
    move-object v9, v11

    .line 474
    move-wide v5, v7

    .line 475
    move v4, v3

    .line 476
    move v11, v4

    .line 477
    move-object v10, v9

    .line 478
    :goto_f
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 479
    .line 480
    .line 481
    move-result v13

    .line 482
    if-ge v13, v0, :cond_14

    .line 483
    .line 484
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 485
    .line 486
    .line 487
    move-result v13

    .line 488
    int-to-char v14, v13

    .line 489
    packed-switch v14, :pswitch_data_2

    .line 490
    .line 491
    .line 492
    invoke-static {v1, v13}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 493
    .line 494
    .line 495
    goto :goto_10

    .line 496
    :pswitch_16
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 497
    .line 498
    .line 499
    move-result v12

    .line 500
    goto :goto_10

    .line 501
    :pswitch_17
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 502
    .line 503
    .line 504
    move-result v11

    .line 505
    goto :goto_10

    .line 506
    :pswitch_18
    invoke-static {v1, v13}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 507
    .line 508
    .line 509
    move-result-object v10

    .line 510
    goto :goto_10

    .line 511
    :pswitch_19
    invoke-static {v1, v13}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 512
    .line 513
    .line 514
    move-result-object v9

    .line 515
    goto :goto_10

    .line 516
    :pswitch_1a
    invoke-static {v1, v13}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 517
    .line 518
    .line 519
    move-result-wide v7

    .line 520
    goto :goto_10

    .line 521
    :pswitch_1b
    invoke-static {v1, v13}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 522
    .line 523
    .line 524
    move-result-wide v5

    .line 525
    goto :goto_10

    .line 526
    :pswitch_1c
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 527
    .line 528
    .line 529
    move-result v4

    .line 530
    goto :goto_10

    .line 531
    :pswitch_1d
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 532
    .line 533
    .line 534
    move-result v3

    .line 535
    goto :goto_10

    .line 536
    :pswitch_1e
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 537
    .line 538
    .line 539
    move-result v2

    .line 540
    :goto_10
    goto :goto_f

    .line 541
    :cond_14
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 542
    .line 543
    .line 544
    new-instance v1, Llnu;

    .line 545
    .line 546
    invoke-direct/range {v1 .. v12}, Llnu;-><init>(IIIJJLjava/lang/String;Ljava/lang/String;II)V

    .line 547
    .line 548
    .line 549
    goto/16 :goto_2d

    .line 550
    .line 551
    :pswitch_1f
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 552
    .line 553
    .line 554
    move-result v0

    .line 555
    sget-object v2, Llmz;->a:[Lcom/google/android/gms/common/api/Scope;

    .line 556
    .line 557
    new-instance v3, Landroid/os/Bundle;

    .line 558
    .line 559
    invoke-direct {v3}, Landroid/os/Bundle;-><init>()V

    .line 560
    .line 561
    .line 562
    sget-object v4, Llmz;->b:[Llhz;

    .line 563
    .line 564
    move-object v7, v2

    .line 565
    move-object v8, v3

    .line 566
    move/from16 p0, v10

    .line 567
    .line 568
    move/from16 v3, p0

    .line 569
    .line 570
    move v12, v3

    .line 571
    move v13, v12

    .line 572
    move v14, v13

    .line 573
    move-object v5, v11

    .line 574
    move-object v6, v5

    .line 575
    move-object v9, v6

    .line 576
    move-object v15, v9

    .line 577
    move-object v10, v4

    .line 578
    move-object v11, v10

    .line 579
    move v4, v14

    .line 580
    :goto_11
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 581
    .line 582
    .line 583
    move-result v2

    .line 584
    if-ge v2, v0, :cond_15

    .line 585
    .line 586
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 587
    .line 588
    .line 589
    move-result v2

    .line 590
    move/from16 v16, v3

    .line 591
    .line 592
    int-to-char v3, v2

    .line 593
    packed-switch v3, :pswitch_data_3

    .line 594
    .line 595
    .line 596
    :pswitch_20
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 597
    .line 598
    .line 599
    move/from16 v2, p0

    .line 600
    .line 601
    goto/16 :goto_14

    .line 602
    .line 603
    :pswitch_21
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 604
    .line 605
    .line 606
    move-result-object v2

    .line 607
    move-object v15, v2

    .line 608
    goto :goto_12

    .line 609
    :pswitch_22
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 610
    .line 611
    .line 612
    move-result v2

    .line 613
    move v14, v2

    .line 614
    goto :goto_12

    .line 615
    :pswitch_23
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 616
    .line 617
    .line 618
    move-result v2

    .line 619
    move v13, v2

    .line 620
    goto :goto_12

    .line 621
    :pswitch_24
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 622
    .line 623
    .line 624
    move-result v2

    .line 625
    move v12, v2

    .line 626
    goto :goto_12

    .line 627
    :pswitch_25
    sget-object v3, Llhz;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 628
    .line 629
    invoke-static {v1, v2, v3}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 630
    .line 631
    .line 632
    move-result-object v2

    .line 633
    check-cast v2, [Llhz;

    .line 634
    .line 635
    move-object v11, v2

    .line 636
    goto :goto_12

    .line 637
    :pswitch_26
    sget-object v3, Llhz;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 638
    .line 639
    invoke-static {v1, v2, v3}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 640
    .line 641
    .line 642
    move-result-object v2

    .line 643
    check-cast v2, [Llhz;

    .line 644
    .line 645
    move-object v10, v2

    .line 646
    goto :goto_12

    .line 647
    :pswitch_27
    sget-object v3, Landroid/accounts/Account;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 648
    .line 649
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 650
    .line 651
    .line 652
    move-result-object v2

    .line 653
    check-cast v2, Landroid/accounts/Account;

    .line 654
    .line 655
    move-object v9, v2

    .line 656
    goto :goto_12

    .line 657
    :pswitch_28
    invoke-static {v1, v2}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 658
    .line 659
    .line 660
    move-result-object v2

    .line 661
    move-object v8, v2

    .line 662
    goto :goto_12

    .line 663
    :pswitch_29
    sget-object v3, Lcom/google/android/gms/common/api/Scope;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 664
    .line 665
    invoke-static {v1, v2, v3}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 666
    .line 667
    .line 668
    move-result-object v2

    .line 669
    check-cast v2, [Lcom/google/android/gms/common/api/Scope;

    .line 670
    .line 671
    move-object v7, v2

    .line 672
    goto :goto_12

    .line 673
    :pswitch_2a
    invoke-static {v1, v2}, Llqe;->S(Landroid/os/Parcel;I)Landroid/os/IBinder;

    .line 674
    .line 675
    .line 676
    move-result-object v2

    .line 677
    move-object v6, v2

    .line 678
    goto :goto_12

    .line 679
    :pswitch_2b
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 680
    .line 681
    .line 682
    move-result-object v2

    .line 683
    move-object v5, v2

    .line 684
    goto :goto_12

    .line 685
    :pswitch_2c
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 686
    .line 687
    .line 688
    move-result v2

    .line 689
    move v4, v2

    .line 690
    :goto_12
    move/from16 v3, v16

    .line 691
    .line 692
    goto :goto_13

    .line 693
    :pswitch_2d
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 694
    .line 695
    .line 696
    move-result v2

    .line 697
    move v3, v2

    .line 698
    :goto_13
    move/from16 v2, p0

    .line 699
    .line 700
    goto :goto_15

    .line 701
    :pswitch_2e
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 702
    .line 703
    .line 704
    move-result v2

    .line 705
    :goto_14
    move/from16 v3, v16

    .line 706
    .line 707
    :goto_15
    move/from16 p0, v2

    .line 708
    .line 709
    goto/16 :goto_11

    .line 710
    .line 711
    :cond_15
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 712
    .line 713
    .line 714
    new-instance v1, Llmz;

    .line 715
    .line 716
    move/from16 v2, p0

    .line 717
    .line 718
    invoke-direct/range {v1 .. v15}, Llmz;-><init>(IIILjava/lang/String;Landroid/os/IBinder;[Lcom/google/android/gms/common/api/Scope;Landroid/os/Bundle;Landroid/accounts/Account;[Llhz;[Llhz;ZIZLjava/lang/String;)V

    .line 719
    .line 720
    .line 721
    goto/16 :goto_2d

    .line 722
    .line 723
    :pswitch_2f
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 724
    .line 725
    .line 726
    move-result v0

    .line 727
    move-object v2, v11

    .line 728
    :goto_16
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 729
    .line 730
    .line 731
    move-result v3

    .line 732
    if-ge v3, v0, :cond_1a

    .line 733
    .line 734
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 735
    .line 736
    .line 737
    move-result v3

    .line 738
    int-to-char v4, v3

    .line 739
    if-eq v4, v9, :cond_16

    .line 740
    .line 741
    invoke-static {v1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 742
    .line 743
    .line 744
    goto :goto_19

    .line 745
    :cond_16
    sget-object v2, Lmbx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 746
    .line 747
    invoke-static {v1, v3}, Llqe;->O(Landroid/os/Parcel;I)I

    .line 748
    .line 749
    .line 750
    move-result v3

    .line 751
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 752
    .line 753
    .line 754
    move-result v4

    .line 755
    if-nez v3, :cond_17

    .line 756
    .line 757
    move-object v2, v11

    .line 758
    goto :goto_19

    .line 759
    :cond_17
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 760
    .line 761
    .line 762
    move-result v5

    .line 763
    new-instance v6, Landroid/util/SparseArray;

    .line 764
    .line 765
    invoke-direct {v6}, Landroid/util/SparseArray;-><init>()V

    .line 766
    .line 767
    .line 768
    move v7, v10

    .line 769
    :goto_17
    if-ge v7, v5, :cond_19

    .line 770
    .line 771
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 772
    .line 773
    .line 774
    move-result v8

    .line 775
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 776
    .line 777
    .line 778
    move-result v12

    .line 779
    if-eqz v12, :cond_18

    .line 780
    .line 781
    invoke-interface {v2, v1}, Landroid/os/Parcelable$Creator;->createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 782
    .line 783
    .line 784
    move-result-object v12

    .line 785
    goto :goto_18

    .line 786
    :cond_18
    move-object v12, v11

    .line 787
    :goto_18
    invoke-virtual {v6, v8, v12}, Landroid/util/SparseArray;->append(ILjava/lang/Object;)V

    .line 788
    .line 789
    .line 790
    add-int/lit8 v7, v7, 0x1

    .line 791
    .line 792
    goto :goto_17

    .line 793
    :cond_19
    add-int/2addr v4, v3

    .line 794
    invoke-virtual {v1, v4}, Landroid/os/Parcel;->setDataPosition(I)V

    .line 795
    .line 796
    .line 797
    move-object v2, v6

    .line 798
    :goto_19
    goto :goto_16

    .line 799
    :cond_1a
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 800
    .line 801
    .line 802
    new-instance v0, Llmu;

    .line 803
    .line 804
    invoke-direct {v0, v2}, Llmu;-><init>(Landroid/util/SparseArray;)V

    .line 805
    .line 806
    .line 807
    return-object v0

    .line 808
    :pswitch_30
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 809
    .line 810
    .line 811
    move-result v0

    .line 812
    move v4, v10

    .line 813
    move-object v2, v11

    .line 814
    move-object v3, v2

    .line 815
    move-object v5, v3

    .line 816
    move-object v6, v5

    .line 817
    move-object v7, v6

    .line 818
    :goto_1a
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 819
    .line 820
    .line 821
    move-result v9

    .line 822
    if-ge v9, v0, :cond_1b

    .line 823
    .line 824
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 825
    .line 826
    .line 827
    move-result v9

    .line 828
    int-to-char v10, v9

    .line 829
    packed-switch v10, :pswitch_data_4

    .line 830
    .line 831
    .line 832
    invoke-static {v1, v9}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 833
    .line 834
    .line 835
    goto :goto_1b

    .line 836
    :pswitch_31
    invoke-static {v1, v9}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 837
    .line 838
    .line 839
    move-result-object v7

    .line 840
    goto :goto_1b

    .line 841
    :pswitch_32
    sget-object v6, Llmu;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 842
    .line 843
    invoke-static {v1, v9, v6}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 844
    .line 845
    .line 846
    move-result-object v6

    .line 847
    check-cast v6, Llmu;

    .line 848
    .line 849
    goto :goto_1b

    .line 850
    :pswitch_33
    sget-object v5, Llmt;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 851
    .line 852
    invoke-static {v1, v9, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 853
    .line 854
    .line 855
    move-result-object v5

    .line 856
    check-cast v5, Llmt;

    .line 857
    .line 858
    goto :goto_1b

    .line 859
    :pswitch_34
    invoke-static {v1, v9, v8}, Llqe;->ad(Landroid/os/Parcel;II)V

    .line 860
    .line 861
    .line 862
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 863
    .line 864
    .line 865
    move-result v4

    .line 866
    goto :goto_1b

    .line 867
    :pswitch_35
    sget-object v3, Llhz;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 868
    .line 869
    invoke-static {v1, v9, v3}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 870
    .line 871
    .line 872
    move-result-object v3

    .line 873
    check-cast v3, [Llhz;

    .line 874
    .line 875
    goto :goto_1b

    .line 876
    :pswitch_36
    invoke-static {v1, v9}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 877
    .line 878
    .line 879
    move-result-object v2

    .line 880
    :goto_1b
    goto :goto_1a

    .line 881
    :cond_1b
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 882
    .line 883
    .line 884
    new-instance v1, Llms;

    .line 885
    .line 886
    invoke-direct/range {v1 .. v7}, Llms;-><init>(Landroid/os/Bundle;[Llhz;ILlmt;Llmu;Ljava/lang/String;)V

    .line 887
    .line 888
    .line 889
    goto/16 :goto_2d

    .line 890
    .line 891
    :pswitch_37
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 892
    .line 893
    .line 894
    move-result v0

    .line 895
    move-object v2, v11

    .line 896
    move-object v3, v2

    .line 897
    :goto_1c
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 898
    .line 899
    .line 900
    move-result v4

    .line 901
    if-ge v4, v0, :cond_20

    .line 902
    .line 903
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 904
    .line 905
    .line 906
    move-result v4

    .line 907
    int-to-char v5, v4

    .line 908
    if-eq v5, v9, :cond_1f

    .line 909
    .line 910
    if-eq v5, v7, :cond_1e

    .line 911
    .line 912
    if-eq v5, v6, :cond_1d

    .line 913
    .line 914
    if-eq v5, v8, :cond_1c

    .line 915
    .line 916
    invoke-static {v1, v4}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 917
    .line 918
    .line 919
    goto :goto_1d

    .line 920
    :cond_1c
    sget-object v3, Llhx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 921
    .line 922
    invoke-static {v1, v4, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 923
    .line 924
    .line 925
    move-result-object v3

    .line 926
    check-cast v3, Llhx;

    .line 927
    .line 928
    goto :goto_1d

    .line 929
    :cond_1d
    sget-object v2, Landroid/app/PendingIntent;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 930
    .line 931
    invoke-static {v1, v4, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 932
    .line 933
    .line 934
    move-result-object v2

    .line 935
    check-cast v2, Landroid/app/PendingIntent;

    .line 936
    .line 937
    goto :goto_1d

    .line 938
    :cond_1e
    invoke-static {v1, v4}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 939
    .line 940
    .line 941
    move-result-object v4

    .line 942
    move-object v11, v4

    .line 943
    goto :goto_1d

    .line 944
    :cond_1f
    invoke-static {v1, v4, v8}, Llqe;->ad(Landroid/os/Parcel;II)V

    .line 945
    .line 946
    .line 947
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 948
    .line 949
    .line 950
    move-result v4

    .line 951
    move v10, v4

    .line 952
    :goto_1d
    goto :goto_1c

    .line 953
    :cond_20
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 954
    .line 955
    .line 956
    new-instance v0, Lcom/google/android/gms/common/api/Status;

    .line 957
    .line 958
    invoke-direct {v0, v10, v11, v2, v3}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 959
    .line 960
    .line 961
    return-object v0

    .line 962
    :pswitch_38
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 963
    .line 964
    .line 965
    move-result v0

    .line 966
    const-wide/16 v2, -0x1

    .line 967
    .line 968
    move-wide v13, v2

    .line 969
    move v12, v10

    .line 970
    move v15, v12

    .line 971
    :goto_1e
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 972
    .line 973
    .line 974
    move-result v2

    .line 975
    if-ge v2, v0, :cond_25

    .line 976
    .line 977
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 978
    .line 979
    .line 980
    move-result v2

    .line 981
    int-to-char v3, v2

    .line 982
    if-eq v3, v9, :cond_24

    .line 983
    .line 984
    if-eq v3, v7, :cond_23

    .line 985
    .line 986
    if-eq v3, v6, :cond_22

    .line 987
    .line 988
    if-eq v3, v8, :cond_21

    .line 989
    .line 990
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 991
    .line 992
    .line 993
    goto :goto_1f

    .line 994
    :cond_21
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 995
    .line 996
    .line 997
    move-result v2

    .line 998
    move v15, v2

    .line 999
    goto :goto_1f

    .line 1000
    :cond_22
    const/16 v3, 0x8

    .line 1001
    .line 1002
    invoke-static {v1, v2, v3}, Llqe;->ad(Landroid/os/Parcel;II)V

    .line 1003
    .line 1004
    .line 1005
    invoke-virtual {v1}, Landroid/os/Parcel;->readLong()J

    .line 1006
    .line 1007
    .line 1008
    move-result-wide v2

    .line 1009
    move-wide v13, v2

    .line 1010
    goto :goto_1f

    .line 1011
    :cond_23
    invoke-static {v1, v2, v8}, Llqe;->ad(Landroid/os/Parcel;II)V

    .line 1012
    .line 1013
    .line 1014
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1015
    .line 1016
    .line 1017
    move-result v2

    .line 1018
    move v12, v2

    .line 1019
    goto :goto_1f

    .line 1020
    :cond_24
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v2

    .line 1024
    move-object v11, v2

    .line 1025
    :goto_1f
    goto :goto_1e

    .line 1026
    :cond_25
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1027
    .line 1028
    .line 1029
    new-instance v10, Llhz;

    .line 1030
    .line 1031
    invoke-direct/range {v10 .. v15}, Llhz;-><init>(Ljava/lang/String;IJZ)V

    .line 1032
    .line 1033
    .line 1034
    goto/16 :goto_32

    .line 1035
    .line 1036
    :pswitch_39
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1037
    .line 1038
    .line 1039
    move-result v0

    .line 1040
    move v2, v10

    .line 1041
    move v3, v2

    .line 1042
    move-object v4, v11

    .line 1043
    move-object v5, v4

    .line 1044
    move-object v6, v5

    .line 1045
    move-object v7, v6

    .line 1046
    :goto_20
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1047
    .line 1048
    .line 1049
    move-result v8

    .line 1050
    if-ge v8, v0, :cond_26

    .line 1051
    .line 1052
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1053
    .line 1054
    .line 1055
    move-result v8

    .line 1056
    int-to-char v9, v8

    .line 1057
    packed-switch v9, :pswitch_data_5

    .line 1058
    .line 1059
    .line 1060
    invoke-static {v1, v8}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1061
    .line 1062
    .line 1063
    goto :goto_21

    .line 1064
    :pswitch_3a
    invoke-static {v1, v8}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 1065
    .line 1066
    .line 1067
    move-result-object v7

    .line 1068
    goto :goto_21

    .line 1069
    :pswitch_3b
    invoke-static {v1, v8}, Llqe;->W(Landroid/os/Parcel;I)Ljava/lang/Integer;

    .line 1070
    .line 1071
    .line 1072
    move-result-object v6

    .line 1073
    goto :goto_21

    .line 1074
    :pswitch_3c
    invoke-static {v1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1075
    .line 1076
    .line 1077
    move-result-object v5

    .line 1078
    goto :goto_21

    .line 1079
    :pswitch_3d
    sget-object v4, Landroid/app/PendingIntent;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1080
    .line 1081
    invoke-static {v1, v8, v4}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v4

    .line 1085
    check-cast v4, Landroid/app/PendingIntent;

    .line 1086
    .line 1087
    goto :goto_21

    .line 1088
    :pswitch_3e
    invoke-static {v1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1089
    .line 1090
    .line 1091
    move-result v3

    .line 1092
    goto :goto_21

    .line 1093
    :pswitch_3f
    invoke-static {v1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1094
    .line 1095
    .line 1096
    move-result v2

    .line 1097
    :goto_21
    goto :goto_20

    .line 1098
    :cond_26
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1099
    .line 1100
    .line 1101
    new-instance v1, Llhx;

    .line 1102
    .line 1103
    invoke-direct/range {v1 .. v7}, Llhx;-><init>(IILandroid/app/PendingIntent;Ljava/lang/String;Ljava/lang/Integer;Landroid/os/Bundle;)V

    .line 1104
    .line 1105
    .line 1106
    goto/16 :goto_2d

    .line 1107
    .line 1108
    :pswitch_40
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1109
    .line 1110
    .line 1111
    move-result v0

    .line 1112
    move v6, v9

    .line 1113
    move v3, v10

    .line 1114
    move v4, v3

    .line 1115
    move v8, v4

    .line 1116
    move v9, v8

    .line 1117
    move v12, v9

    .line 1118
    move-object v2, v11

    .line 1119
    move-object v5, v2

    .line 1120
    move-object v7, v5

    .line 1121
    move v11, v12

    .line 1122
    move-object v10, v7

    .line 1123
    :goto_22
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1124
    .line 1125
    .line 1126
    move-result v13

    .line 1127
    if-ge v13, v0, :cond_27

    .line 1128
    .line 1129
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1130
    .line 1131
    .line 1132
    move-result v13

    .line 1133
    int-to-char v14, v13

    .line 1134
    packed-switch v14, :pswitch_data_6

    .line 1135
    .line 1136
    .line 1137
    :pswitch_41
    invoke-static {v1, v13}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1138
    .line 1139
    .line 1140
    goto :goto_23

    .line 1141
    :pswitch_42
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1142
    .line 1143
    .line 1144
    move-result v12

    .line 1145
    goto :goto_23

    .line 1146
    :pswitch_43
    invoke-static {v1, v13}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 1147
    .line 1148
    .line 1149
    move-result v11

    .line 1150
    goto :goto_23

    .line 1151
    :pswitch_44
    invoke-static {v1, v13}, Llqe;->W(Landroid/os/Parcel;I)Ljava/lang/Integer;

    .line 1152
    .line 1153
    .line 1154
    move-result-object v10

    .line 1155
    goto :goto_23

    .line 1156
    :pswitch_45
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1157
    .line 1158
    .line 1159
    move-result v9

    .line 1160
    goto :goto_23

    .line 1161
    :pswitch_46
    invoke-static {v1, v13}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 1162
    .line 1163
    .line 1164
    move-result v8

    .line 1165
    goto :goto_23

    .line 1166
    :pswitch_47
    invoke-static {v1, v13}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1167
    .line 1168
    .line 1169
    move-result-object v7

    .line 1170
    goto :goto_23

    .line 1171
    :pswitch_48
    invoke-static {v1, v13}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 1172
    .line 1173
    .line 1174
    move-result v6

    .line 1175
    goto :goto_23

    .line 1176
    :pswitch_49
    invoke-static {v1, v13}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1177
    .line 1178
    .line 1179
    move-result-object v5

    .line 1180
    goto :goto_23

    .line 1181
    :pswitch_4a
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1182
    .line 1183
    .line 1184
    move-result v4

    .line 1185
    goto :goto_23

    .line 1186
    :pswitch_4b
    invoke-static {v1, v13}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1187
    .line 1188
    .line 1189
    move-result v3

    .line 1190
    goto :goto_23

    .line 1191
    :pswitch_4c
    invoke-static {v1, v13}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1192
    .line 1193
    .line 1194
    move-result-object v2

    .line 1195
    :goto_23
    goto :goto_22

    .line 1196
    :cond_27
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1197
    .line 1198
    .line 1199
    new-instance v1, Llhp;

    .line 1200
    .line 1201
    invoke-direct/range {v1 .. v12}, Llhp;-><init>(Ljava/lang/String;IILjava/lang/String;ZLjava/lang/String;ZILjava/lang/Integer;ZI)V

    .line 1202
    .line 1203
    .line 1204
    goto/16 :goto_2d

    .line 1205
    .line 1206
    :pswitch_4d
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1207
    .line 1208
    .line 1209
    move-result v0

    .line 1210
    move v2, v10

    .line 1211
    :goto_24
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1212
    .line 1213
    .line 1214
    move-result v3

    .line 1215
    if-ge v3, v0, :cond_2b

    .line 1216
    .line 1217
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1218
    .line 1219
    .line 1220
    move-result v3

    .line 1221
    int-to-char v4, v3

    .line 1222
    if-eq v4, v9, :cond_2a

    .line 1223
    .line 1224
    if-eq v4, v7, :cond_29

    .line 1225
    .line 1226
    if-eq v4, v6, :cond_28

    .line 1227
    .line 1228
    invoke-static {v1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1229
    .line 1230
    .line 1231
    goto :goto_25

    .line 1232
    :cond_28
    invoke-static {v1, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1233
    .line 1234
    .line 1235
    move-result v2

    .line 1236
    goto :goto_25

    .line 1237
    :cond_29
    invoke-static {v1, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1238
    .line 1239
    .line 1240
    move-result v3

    .line 1241
    move v10, v3

    .line 1242
    goto :goto_25

    .line 1243
    :cond_2a
    invoke-static {v1, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1244
    .line 1245
    .line 1246
    move-result-object v3

    .line 1247
    move-object v11, v3

    .line 1248
    :goto_25
    goto :goto_24

    .line 1249
    :cond_2b
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1250
    .line 1251
    .line 1252
    new-instance v0, Llhn;

    .line 1253
    .line 1254
    invoke-direct {v0, v11, v10, v2}, Llhn;-><init>(Ljava/lang/String;II)V

    .line 1255
    .line 1256
    .line 1257
    return-object v0

    .line 1258
    :pswitch_4e
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1259
    .line 1260
    .line 1261
    move-result v0

    .line 1262
    :goto_26
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1263
    .line 1264
    .line 1265
    move-result v2

    .line 1266
    if-ge v2, v0, :cond_2d

    .line 1267
    .line 1268
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1269
    .line 1270
    .line 1271
    move-result v2

    .line 1272
    int-to-char v3, v2

    .line 1273
    if-eq v3, v9, :cond_2c

    .line 1274
    .line 1275
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1276
    .line 1277
    .line 1278
    goto :goto_27

    .line 1279
    :cond_2c
    sget-object v3, Llhn;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1280
    .line 1281
    invoke-static {v1, v2, v3}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 1282
    .line 1283
    .line 1284
    move-result-object v2

    .line 1285
    move-object v11, v2

    .line 1286
    :goto_27
    goto :goto_26

    .line 1287
    :cond_2d
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1288
    .line 1289
    .line 1290
    new-instance v0, Llhe;

    .line 1291
    .line 1292
    invoke-direct {v0, v11}, Llhe;-><init>(Ljava/util/List;)V

    .line 1293
    .line 1294
    .line 1295
    return-object v0

    .line 1296
    :pswitch_4f
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1297
    .line 1298
    .line 1299
    move-result v0

    .line 1300
    move v8, v9

    .line 1301
    move-object/from16 p0, v11

    .line 1302
    .line 1303
    move-object/from16 v3, p0

    .line 1304
    .line 1305
    move-object v4, v3

    .line 1306
    move-object v5, v4

    .line 1307
    move-object v6, v5

    .line 1308
    move-object v7, v6

    .line 1309
    move-object v9, v7

    .line 1310
    move-object v12, v9

    .line 1311
    move-object v13, v12

    .line 1312
    move-object v14, v13

    .line 1313
    move-object v15, v14

    .line 1314
    move v11, v10

    .line 1315
    move-object v10, v15

    .line 1316
    :goto_28
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1317
    .line 1318
    .line 1319
    move-result v2

    .line 1320
    if-ge v2, v0, :cond_2e

    .line 1321
    .line 1322
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1323
    .line 1324
    .line 1325
    move-result v2

    .line 1326
    move-object/from16 v16, v3

    .line 1327
    .line 1328
    int-to-char v3, v2

    .line 1329
    packed-switch v3, :pswitch_data_7

    .line 1330
    .line 1331
    .line 1332
    :pswitch_50
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1333
    .line 1334
    .line 1335
    move-object/from16 v2, p0

    .line 1336
    .line 1337
    goto/16 :goto_2b

    .line 1338
    .line 1339
    :pswitch_51
    invoke-static {v1, v2}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 1340
    .line 1341
    .line 1342
    move-result-object v2

    .line 1343
    move-object v15, v2

    .line 1344
    goto :goto_29

    .line 1345
    :pswitch_52
    invoke-static {v1, v2}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 1346
    .line 1347
    .line 1348
    move-result-object v2

    .line 1349
    move-object v14, v2

    .line 1350
    goto :goto_29

    .line 1351
    :pswitch_53
    sget-object v3, Llhe;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1352
    .line 1353
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v2

    .line 1357
    check-cast v2, Llhe;

    .line 1358
    .line 1359
    move-object v13, v2

    .line 1360
    goto :goto_29

    .line 1361
    :pswitch_54
    sget-object v3, Llhj;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1362
    .line 1363
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1364
    .line 1365
    .line 1366
    move-result-object v2

    .line 1367
    check-cast v2, Llhj;

    .line 1368
    .line 1369
    move-object v12, v2

    .line 1370
    goto :goto_29

    .line 1371
    :pswitch_55
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1372
    .line 1373
    .line 1374
    move-result v2

    .line 1375
    move v11, v2

    .line 1376
    goto :goto_29

    .line 1377
    :pswitch_56
    invoke-static {v1, v2}, Llqe;->ak(Landroid/os/Parcel;I)[Ljava/lang/String;

    .line 1378
    .line 1379
    .line 1380
    move-result-object v2

    .line 1381
    move-object v10, v2

    .line 1382
    goto :goto_29

    .line 1383
    :pswitch_57
    sget-object v3, Lmel;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1384
    .line 1385
    invoke-static {v1, v2, v3}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 1386
    .line 1387
    .line 1388
    move-result-object v2

    .line 1389
    check-cast v2, [Lmel;

    .line 1390
    .line 1391
    move-object v9, v2

    .line 1392
    goto :goto_29

    .line 1393
    :pswitch_58
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 1394
    .line 1395
    .line 1396
    move-result v2

    .line 1397
    move v8, v2

    .line 1398
    goto :goto_29

    .line 1399
    :pswitch_59
    invoke-static {v1, v2}, Llqe;->al(Landroid/os/Parcel;I)[[B

    .line 1400
    .line 1401
    .line 1402
    move-result-object v2

    .line 1403
    move-object v7, v2

    .line 1404
    goto :goto_29

    .line 1405
    :pswitch_5a
    invoke-static {v1, v2}, Llqe;->ah(Landroid/os/Parcel;I)[I

    .line 1406
    .line 1407
    .line 1408
    move-result-object v2

    .line 1409
    move-object v6, v2

    .line 1410
    goto :goto_29

    .line 1411
    :pswitch_5b
    invoke-static {v1, v2}, Llqe;->ak(Landroid/os/Parcel;I)[Ljava/lang/String;

    .line 1412
    .line 1413
    .line 1414
    move-result-object v2

    .line 1415
    move-object v5, v2

    .line 1416
    goto :goto_29

    .line 1417
    :pswitch_5c
    invoke-static {v1, v2}, Llqe;->ah(Landroid/os/Parcel;I)[I

    .line 1418
    .line 1419
    .line 1420
    move-result-object v2

    .line 1421
    move-object v4, v2

    .line 1422
    :goto_29
    move-object/from16 v3, v16

    .line 1423
    .line 1424
    goto :goto_2a

    .line 1425
    :pswitch_5d
    invoke-static {v1, v2}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 1426
    .line 1427
    .line 1428
    move-result-object v2

    .line 1429
    move-object v3, v2

    .line 1430
    :goto_2a
    move-object/from16 v2, p0

    .line 1431
    .line 1432
    goto :goto_2c

    .line 1433
    :pswitch_5e
    sget-object v3, Llhp;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1434
    .line 1435
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1436
    .line 1437
    .line 1438
    move-result-object v2

    .line 1439
    check-cast v2, Llhp;

    .line 1440
    .line 1441
    :goto_2b
    move-object/from16 v3, v16

    .line 1442
    .line 1443
    :goto_2c
    move-object/from16 p0, v2

    .line 1444
    .line 1445
    goto/16 :goto_28

    .line 1446
    .line 1447
    :cond_2e
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1448
    .line 1449
    .line 1450
    new-instance v1, Llgy;

    .line 1451
    .line 1452
    move-object/from16 v2, p0

    .line 1453
    .line 1454
    invoke-direct/range {v1 .. v15}, Llgy;-><init>(Llhp;[B[I[Ljava/lang/String;[I[[BZ[Lmel;[Ljava/lang/String;ILlhj;Llhe;[BLjava/lang/Long;)V

    .line 1455
    .line 1456
    .line 1457
    :goto_2d
    move-object v0, v1

    .line 1458
    return-object v0

    .line 1459
    :pswitch_5f
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1460
    .line 1461
    .line 1462
    move-result v0

    .line 1463
    move-object v2, v11

    .line 1464
    move-object v3, v2

    .line 1465
    :goto_2e
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1466
    .line 1467
    .line 1468
    move-result v4

    .line 1469
    if-ge v4, v0, :cond_32

    .line 1470
    .line 1471
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1472
    .line 1473
    .line 1474
    move-result v4

    .line 1475
    int-to-char v5, v4

    .line 1476
    if-eq v5, v9, :cond_31

    .line 1477
    .line 1478
    if-eq v5, v7, :cond_30

    .line 1479
    .line 1480
    if-eq v5, v6, :cond_2f

    .line 1481
    .line 1482
    invoke-static {v1, v4}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1483
    .line 1484
    .line 1485
    goto :goto_2f

    .line 1486
    :cond_2f
    invoke-static {v1, v4}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1487
    .line 1488
    .line 1489
    move-result-object v3

    .line 1490
    goto :goto_2f

    .line 1491
    :cond_30
    invoke-static {v1, v4}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1492
    .line 1493
    .line 1494
    move-result-object v2

    .line 1495
    goto :goto_2f

    .line 1496
    :cond_31
    invoke-static {v1, v4}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1497
    .line 1498
    .line 1499
    move-result-object v4

    .line 1500
    move-object v11, v4

    .line 1501
    :goto_2f
    goto :goto_2e

    .line 1502
    :cond_32
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1503
    .line 1504
    .line 1505
    new-instance v0, Llfc;

    .line 1506
    .line 1507
    invoke-direct {v0, v11, v2, v3}, Llfc;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 1508
    .line 1509
    .line 1510
    return-object v0

    .line 1511
    :pswitch_60
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1512
    .line 1513
    .line 1514
    move-result v0

    .line 1515
    move v14, v10

    .line 1516
    move v15, v14

    .line 1517
    move-object v12, v11

    .line 1518
    move-object v13, v12

    .line 1519
    :goto_30
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1520
    .line 1521
    .line 1522
    move-result v3

    .line 1523
    if-ge v3, v0, :cond_38

    .line 1524
    .line 1525
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1526
    .line 1527
    .line 1528
    move-result v3

    .line 1529
    int-to-char v4, v3

    .line 1530
    if-eq v4, v9, :cond_37

    .line 1531
    .line 1532
    if-eq v4, v7, :cond_36

    .line 1533
    .line 1534
    if-eq v4, v6, :cond_35

    .line 1535
    .line 1536
    if-eq v4, v8, :cond_34

    .line 1537
    .line 1538
    if-eq v4, v2, :cond_33

    .line 1539
    .line 1540
    invoke-static {v1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1541
    .line 1542
    .line 1543
    goto :goto_31

    .line 1544
    :cond_33
    invoke-static {v1, v3}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 1545
    .line 1546
    .line 1547
    move-result v3

    .line 1548
    move v15, v3

    .line 1549
    goto :goto_31

    .line 1550
    :cond_34
    invoke-static {v1, v3}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 1551
    .line 1552
    .line 1553
    move-result v3

    .line 1554
    move v14, v3

    .line 1555
    goto :goto_31

    .line 1556
    :cond_35
    invoke-static {v1, v3}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 1557
    .line 1558
    .line 1559
    move-result-object v3

    .line 1560
    move-object v13, v3

    .line 1561
    goto :goto_31

    .line 1562
    :cond_36
    invoke-static {v1, v3}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 1563
    .line 1564
    .line 1565
    move-result-object v3

    .line 1566
    move-object v12, v3

    .line 1567
    goto :goto_31

    .line 1568
    :cond_37
    invoke-static {v1, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1569
    .line 1570
    .line 1571
    move-result-object v3

    .line 1572
    move-object v11, v3

    .line 1573
    :goto_31
    goto :goto_30

    .line 1574
    :cond_38
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1575
    .line 1576
    .line 1577
    new-instance v10, Llew;

    .line 1578
    .line 1579
    invoke-direct/range {v10 .. v15}, Llew;-><init>(Ljava/lang/String;Ljava/util/List;Ljava/util/List;ZZ)V

    .line 1580
    .line 1581
    .line 1582
    :goto_32
    move-object v0, v10

    .line 1583
    goto :goto_37

    .line 1584
    :pswitch_61
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1585
    .line 1586
    .line 1587
    move-result v0

    .line 1588
    move-object v2, v11

    .line 1589
    :goto_33
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1590
    .line 1591
    .line 1592
    move-result v3

    .line 1593
    if-ge v3, v0, :cond_3b

    .line 1594
    .line 1595
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1596
    .line 1597
    .line 1598
    move-result v3

    .line 1599
    int-to-char v4, v3

    .line 1600
    if-eq v4, v9, :cond_3a

    .line 1601
    .line 1602
    if-eq v4, v7, :cond_39

    .line 1603
    .line 1604
    invoke-static {v1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1605
    .line 1606
    .line 1607
    goto :goto_34

    .line 1608
    :cond_39
    sget-object v2, Ller;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1609
    .line 1610
    invoke-static {v1, v3, v2}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 1611
    .line 1612
    .line 1613
    move-result-object v2

    .line 1614
    goto :goto_34

    .line 1615
    :cond_3a
    sget-object v4, Llfc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1616
    .line 1617
    invoke-static {v1, v3, v4}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 1618
    .line 1619
    .line 1620
    move-result-object v3

    .line 1621
    move-object v11, v3

    .line 1622
    :goto_34
    goto :goto_33

    .line 1623
    :cond_3b
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1624
    .line 1625
    .line 1626
    new-instance v0, Llex;

    .line 1627
    .line 1628
    invoke-direct {v0, v11, v2}, Llex;-><init>(Ljava/util/List;Ljava/util/List;)V

    .line 1629
    .line 1630
    .line 1631
    goto :goto_37

    .line 1632
    :goto_35
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 1633
    .line 1634
    .line 1635
    move-result v3

    .line 1636
    if-ge v3, v0, :cond_3f

    .line 1637
    .line 1638
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1639
    .line 1640
    .line 1641
    move-result v3

    .line 1642
    int-to-char v4, v3

    .line 1643
    if-eq v4, v7, :cond_3e

    .line 1644
    .line 1645
    if-eq v4, v6, :cond_3d

    .line 1646
    .line 1647
    if-eq v4, v8, :cond_3c

    .line 1648
    .line 1649
    invoke-static {v1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1650
    .line 1651
    .line 1652
    goto :goto_36

    .line 1653
    :cond_3c
    invoke-static {v1, v3}, Llqe;->ak(Landroid/os/Parcel;I)[Ljava/lang/String;

    .line 1654
    .line 1655
    .line 1656
    move-result-object v2

    .line 1657
    goto :goto_36

    .line 1658
    :cond_3d
    sget-object v4, Lmeo;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1659
    .line 1660
    invoke-static {v1, v3, v4}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 1661
    .line 1662
    .line 1663
    move-result-object v3

    .line 1664
    check-cast v3, [Lmeo;

    .line 1665
    .line 1666
    move-object v11, v3

    .line 1667
    goto :goto_36

    .line 1668
    :cond_3e
    invoke-static {v1, v3, v8}, Llqe;->ad(Landroid/os/Parcel;II)V

    .line 1669
    .line 1670
    .line 1671
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 1672
    .line 1673
    .line 1674
    move-result v3

    .line 1675
    move v10, v3

    .line 1676
    :goto_36
    goto :goto_35

    .line 1677
    :cond_3f
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1678
    .line 1679
    .line 1680
    new-instance v0, Lmeg;

    .line 1681
    .line 1682
    invoke-direct {v0, v10, v11, v2}, Lmeg;-><init>(I[Lmeo;[Ljava/lang/String;)V

    .line 1683
    .line 1684
    .line 1685
    :goto_37
    return-object v0

    .line 1686
    nop

    .line 1687
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_61
        :pswitch_60
        :pswitch_5f
        :pswitch_4f
        :pswitch_4e
        :pswitch_4d
        :pswitch_40
        :pswitch_39
        :pswitch_38
        :pswitch_37
        :pswitch_30
        :pswitch_2f
        :pswitch_1f
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 1688
    .line 1689
    .line 1690
    .line 1691
    .line 1692
    .line 1693
    .line 1694
    .line 1695
    .line 1696
    .line 1697
    .line 1698
    .line 1699
    .line 1700
    .line 1701
    .line 1702
    .line 1703
    .line 1704
    .line 1705
    .line 1706
    .line 1707
    .line 1708
    .line 1709
    .line 1710
    .line 1711
    .line 1712
    .line 1713
    .line 1714
    .line 1715
    .line 1716
    .line 1717
    .line 1718
    .line 1719
    .line 1720
    .line 1721
    .line 1722
    .line 1723
    .line 1724
    .line 1725
    .line 1726
    .line 1727
    .line 1728
    .line 1729
    .line 1730
    .line 1731
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_2
        :pswitch_2
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
    .end packed-switch

    .line 1732
    .line 1733
    .line 1734
    .line 1735
    .line 1736
    .line 1737
    .line 1738
    .line 1739
    .line 1740
    .line 1741
    .line 1742
    .line 1743
    .line 1744
    .line 1745
    .line 1746
    .line 1747
    .line 1748
    .line 1749
    .line 1750
    .line 1751
    .line 1752
    .line 1753
    .line 1754
    .line 1755
    .line 1756
    .line 1757
    .line 1758
    .line 1759
    .line 1760
    .line 1761
    .line 1762
    .line 1763
    .line 1764
    .line 1765
    .line 1766
    .line 1767
    :pswitch_data_2
    .packed-switch 0x1
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
    .end packed-switch

    .line 1768
    .line 1769
    .line 1770
    .line 1771
    .line 1772
    .line 1773
    .line 1774
    .line 1775
    .line 1776
    .line 1777
    .line 1778
    .line 1779
    .line 1780
    .line 1781
    .line 1782
    .line 1783
    .line 1784
    .line 1785
    .line 1786
    .line 1787
    .line 1788
    .line 1789
    :pswitch_data_3
    .packed-switch 0x1
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_20
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
    .end packed-switch

    .line 1790
    .line 1791
    .line 1792
    .line 1793
    .line 1794
    .line 1795
    .line 1796
    .line 1797
    .line 1798
    .line 1799
    .line 1800
    .line 1801
    .line 1802
    .line 1803
    .line 1804
    .line 1805
    .line 1806
    .line 1807
    .line 1808
    .line 1809
    .line 1810
    .line 1811
    .line 1812
    .line 1813
    .line 1814
    .line 1815
    .line 1816
    .line 1817
    .line 1818
    .line 1819
    .line 1820
    .line 1821
    .line 1822
    .line 1823
    :pswitch_data_4
    .packed-switch 0x1
        :pswitch_36
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
    .end packed-switch

    .line 1824
    .line 1825
    .line 1826
    .line 1827
    .line 1828
    .line 1829
    .line 1830
    .line 1831
    .line 1832
    .line 1833
    .line 1834
    .line 1835
    .line 1836
    .line 1837
    .line 1838
    .line 1839
    :pswitch_data_5
    .packed-switch 0x1
        :pswitch_3f
        :pswitch_3e
        :pswitch_3d
        :pswitch_3c
        :pswitch_3b
        :pswitch_3a
    .end packed-switch

    .line 1840
    .line 1841
    .line 1842
    .line 1843
    .line 1844
    .line 1845
    .line 1846
    .line 1847
    .line 1848
    .line 1849
    .line 1850
    .line 1851
    .line 1852
    .line 1853
    .line 1854
    .line 1855
    :pswitch_data_6
    .packed-switch 0x2
        :pswitch_4c
        :pswitch_4b
        :pswitch_4a
        :pswitch_49
        :pswitch_41
        :pswitch_48
        :pswitch_47
        :pswitch_46
        :pswitch_45
        :pswitch_44
        :pswitch_43
        :pswitch_42
    .end packed-switch

    .line 1856
    .line 1857
    .line 1858
    .line 1859
    .line 1860
    .line 1861
    .line 1862
    .line 1863
    .line 1864
    .line 1865
    .line 1866
    .line 1867
    .line 1868
    .line 1869
    .line 1870
    .line 1871
    .line 1872
    .line 1873
    .line 1874
    .line 1875
    .line 1876
    .line 1877
    .line 1878
    .line 1879
    .line 1880
    .line 1881
    .line 1882
    .line 1883
    :pswitch_data_7
    .packed-switch 0x2
        :pswitch_5e
        :pswitch_5d
        :pswitch_5c
        :pswitch_5b
        :pswitch_5a
        :pswitch_59
        :pswitch_58
        :pswitch_57
        :pswitch_50
        :pswitch_50
        :pswitch_56
        :pswitch_55
        :pswitch_54
        :pswitch_53
        :pswitch_52
        :pswitch_51
    .end packed-switch
.end method

.method public final synthetic newArray(I)[Ljava/lang/Object;
    .locals 0

    .line 1
    iget p0, p0, Lley;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-array p0, p1, [Lmeg;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_0
    new-array p0, p1, [Lmbx;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_1
    new-array p0, p1, [Llue;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_2
    new-array p0, p1, [Llpf;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_3
    new-array p0, p1, [Lloy;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_4
    new-array p0, p1, [Llod;

    .line 22
    .line 23
    return-object p0

    .line 24
    :pswitch_5
    new-array p0, p1, [Llob;

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_6
    new-array p0, p1, [Llnu;

    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_7
    new-array p0, p1, [Llmz;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_8
    new-array p0, p1, [Llmu;

    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_9
    new-array p0, p1, [Llms;

    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_a
    new-array p0, p1, [Lcom/google/android/gms/common/api/Status;

    .line 40
    .line 41
    return-object p0

    .line 42
    :pswitch_b
    new-array p0, p1, [Llhz;

    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_c
    new-array p0, p1, [Llhx;

    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_d
    new-array p0, p1, [Llhp;

    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_e
    new-array p0, p1, [Llhn;

    .line 52
    .line 53
    return-object p0

    .line 54
    :pswitch_f
    new-array p0, p1, [Llhe;

    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_10
    new-array p0, p1, [Llgy;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_11
    new-array p0, p1, [Llfc;

    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_12
    new-array p0, p1, [Llew;

    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_13
    new-array p0, p1, [Llex;

    .line 67
    .line 68
    return-object p0

    .line 69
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
