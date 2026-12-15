.class public final Leom;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable$Creator;


# virtual methods
.method public final bridge synthetic createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;
    .locals 23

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
    move-object v4, v2

    .line 10
    move-object v5, v4

    .line 11
    move-object v6, v5

    .line 12
    move-object v7, v6

    .line 13
    move-object v8, v7

    .line 14
    move-object v9, v8

    .line 15
    move-object v10, v9

    .line 16
    move-object v11, v10

    .line 17
    move-object v12, v11

    .line 18
    move-object v13, v12

    .line 19
    move-object v14, v13

    .line 20
    move-object v15, v14

    .line 21
    move-object/from16 v16, v15

    .line 22
    .line 23
    move-object/from16 v17, v16

    .line 24
    .line 25
    move-object/from16 v18, v17

    .line 26
    .line 27
    move-object/from16 v19, v18

    .line 28
    .line 29
    move-object/from16 v20, v19

    .line 30
    .line 31
    move-object/from16 v21, v20

    .line 32
    .line 33
    move-object/from16 v22, v21

    .line 34
    .line 35
    :goto_0
    invoke-virtual {v0}, Landroid/os/Parcel;->dataPosition()I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-ge v2, v1, :cond_0

    .line 40
    .line 41
    invoke-virtual {v0}, Landroid/os/Parcel;->readInt()I

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    move/from16 p0, v3

    .line 46
    .line 47
    int-to-char v3, v2

    .line 48
    packed-switch v3, :pswitch_data_0

    .line 49
    .line 50
    .line 51
    invoke-static {v0, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 52
    .line 53
    .line 54
    move/from16 v3, p0

    .line 55
    .line 56
    goto/16 :goto_1

    .line 57
    .line 58
    :pswitch_0
    invoke-static {v0, v2}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    move/from16 v3, p0

    .line 63
    .line 64
    move-object/from16 v22, v2

    .line 65
    .line 66
    goto/16 :goto_1

    .line 67
    .line 68
    :pswitch_1
    invoke-static {v0, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    move/from16 v3, p0

    .line 73
    .line 74
    move-object/from16 v21, v2

    .line 75
    .line 76
    goto/16 :goto_1

    .line 77
    .line 78
    :pswitch_2
    invoke-static {v0, v2}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    move/from16 v3, p0

    .line 83
    .line 84
    move-object/from16 v20, v2

    .line 85
    .line 86
    goto/16 :goto_1

    .line 87
    .line 88
    :pswitch_3
    sget-object v3, Leol;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 89
    .line 90
    invoke-static {v0, v2, v3}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    move/from16 v3, p0

    .line 95
    .line 96
    move-object/from16 v19, v2

    .line 97
    .line 98
    goto/16 :goto_1

    .line 99
    .line 100
    :pswitch_4
    invoke-static {v0, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    move/from16 v3, p0

    .line 105
    .line 106
    move-object/from16 v18, v2

    .line 107
    .line 108
    goto/16 :goto_1

    .line 109
    .line 110
    :pswitch_5
    invoke-static {v0, v2}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 111
    .line 112
    .line 113
    move-result-object v2

    .line 114
    move/from16 v3, p0

    .line 115
    .line 116
    move-object/from16 v17, v2

    .line 117
    .line 118
    goto/16 :goto_1

    .line 119
    .line 120
    :pswitch_6
    invoke-static {v0, v2}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    move/from16 v3, p0

    .line 125
    .line 126
    move-object/from16 v16, v2

    .line 127
    .line 128
    goto/16 :goto_1

    .line 129
    .line 130
    :pswitch_7
    invoke-static {v0, v2}, Llqe;->V(Landroid/os/Parcel;I)Ljava/lang/Double;

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    move/from16 v3, p0

    .line 135
    .line 136
    move-object v15, v2

    .line 137
    goto/16 :goto_1

    .line 138
    .line 139
    :pswitch_8
    invoke-static {v0, v2}, Llqe;->V(Landroid/os/Parcel;I)Ljava/lang/Double;

    .line 140
    .line 141
    .line 142
    move-result-object v2

    .line 143
    move/from16 v3, p0

    .line 144
    .line 145
    move-object v14, v2

    .line 146
    goto/16 :goto_1

    .line 147
    .line 148
    :pswitch_9
    invoke-static {v0, v2}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    move/from16 v3, p0

    .line 153
    .line 154
    move-object v13, v2

    .line 155
    goto/16 :goto_1

    .line 156
    .line 157
    :pswitch_a
    invoke-static {v0, v2}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    move/from16 v3, p0

    .line 162
    .line 163
    move-object v12, v2

    .line 164
    goto :goto_1

    .line 165
    :pswitch_b
    invoke-static {v0, v2}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    move/from16 v3, p0

    .line 170
    .line 171
    move-object v11, v2

    .line 172
    goto :goto_1

    .line 173
    :pswitch_c
    invoke-static {v0, v2}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 174
    .line 175
    .line 176
    move-result-object v2

    .line 177
    move/from16 v3, p0

    .line 178
    .line 179
    move-object v10, v2

    .line 180
    goto :goto_1

    .line 181
    :pswitch_d
    invoke-static {v0, v2}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 182
    .line 183
    .line 184
    move-result-object v2

    .line 185
    move/from16 v3, p0

    .line 186
    .line 187
    move-object v9, v2

    .line 188
    goto :goto_1

    .line 189
    :pswitch_e
    sget-object v3, Leol;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 190
    .line 191
    invoke-static {v0, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 192
    .line 193
    .line 194
    move-result-object v2

    .line 195
    check-cast v2, Leol;

    .line 196
    .line 197
    move/from16 v3, p0

    .line 198
    .line 199
    move-object v8, v2

    .line 200
    goto :goto_1

    .line 201
    :pswitch_f
    invoke-static {v0, v2}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 202
    .line 203
    .line 204
    move-result-object v2

    .line 205
    move/from16 v3, p0

    .line 206
    .line 207
    move-object v7, v2

    .line 208
    goto :goto_1

    .line 209
    :pswitch_10
    invoke-static {v0, v2}, Llqe;->U(Landroid/os/Parcel;I)Ljava/lang/Boolean;

    .line 210
    .line 211
    .line 212
    move-result-object v2

    .line 213
    move/from16 v3, p0

    .line 214
    .line 215
    move-object v6, v2

    .line 216
    goto :goto_1

    .line 217
    :pswitch_11
    invoke-static {v0, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v2

    .line 221
    move/from16 v3, p0

    .line 222
    .line 223
    move-object v5, v2

    .line 224
    goto :goto_1

    .line 225
    :pswitch_12
    invoke-static {v0, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v2

    .line 229
    move/from16 v3, p0

    .line 230
    .line 231
    move-object v4, v2

    .line 232
    goto :goto_1

    .line 233
    :pswitch_13
    invoke-static {v0, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 234
    .line 235
    .line 236
    move-result v2

    .line 237
    move v3, v2

    .line 238
    :goto_1
    goto/16 :goto_0

    .line 239
    .line 240
    :cond_0
    invoke-static {v0, v1}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 241
    .line 242
    .line 243
    new-instance v2, Leol;

    .line 244
    .line 245
    invoke-direct/range {v2 .. v22}, Leol;-><init>(ILjava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/util/List;Leol;Ljava/lang/Long;Ljava/lang/Long;Ljava/util/List;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Landroid/os/Bundle;)V

    .line 246
    .line 247
    .line 248
    return-object v2

    .line 249
    :pswitch_data_0
    .packed-switch 0x1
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
    new-array p0, p1, [Leol;

    .line 2
    .line 3
    return-object p0
.end method
