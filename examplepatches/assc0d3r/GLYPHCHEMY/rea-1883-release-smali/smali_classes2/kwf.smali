.class public Lkwf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Lacce;

.field public static volatile b:Lacce;


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static A(Landroid/content/Context;Landroid/content/ServiceConnection;)V
    .locals 0

    .line 1
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    .line 8
    :catch_0
    return-void
.end method

.method public static B(Landroid/content/Context;)I
    .locals 2

    .line 1
    const v0, 0x7f04011b

    .line 2
    .line 3
    .line 4
    const/4 v1, -0x1

    .line 5
    invoke-static {p0, v0, v1}, Lslw;->j(Landroid/content/Context;II)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    const/4 v0, 0x1

    .line 10
    if-eqz p0, :cond_2

    .line 11
    .line 12
    const/4 v1, 0x2

    .line 13
    if-eq p0, v0, :cond_1

    .line 14
    .line 15
    if-ne p0, v1, :cond_0

    .line 16
    .line 17
    const/4 v0, 0x3

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 20
    .line 21
    const-string v0, "Context theme does not provide a value for ExpressionKeyboardLayoutType. Is this an application or activity context?"

    .line 22
    .line 23
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw p0

    .line 27
    :cond_1
    move v0, v1

    .line 28
    :cond_2
    :goto_0
    return v0
.end method

.method public static C(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    const-string v0, "all:"

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static D(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    const-string v0, "ae:"

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static E(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    const-string v0, "cek:"

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static F(Ljava/lang/String;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sparse-switch v0, :sswitch_data_0

    .line 6
    .line 7
    .line 8
    goto/16 :goto_0

    .line 9
    .line 10
    :sswitch_0
    const-string v0, "location"

    .line 11
    .line 12
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    const/16 p0, 0xb

    .line 19
    .line 20
    return p0

    .line 21
    :sswitch_1
    const-string v0, "datetime"

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-eqz p0, :cond_0

    .line 28
    .line 29
    const/4 p0, 0x7

    .line 30
    return p0

    .line 31
    :sswitch_2
    const-string v0, "organization"

    .line 32
    .line 33
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-eqz p0, :cond_0

    .line 38
    .line 39
    const/16 p0, 0xc

    .line 40
    .line 41
    return p0

    .line 42
    :sswitch_3
    const-string v0, "musician"

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    if-eqz p0, :cond_0

    .line 49
    .line 50
    const/16 p0, 0x14

    .line 51
    .line 52
    return p0

    .line 53
    :sswitch_4
    const-string v0, "webref_location"

    .line 54
    .line 55
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-eqz p0, :cond_0

    .line 60
    .line 61
    const/16 p0, 0x11

    .line 62
    .line 63
    return p0

    .line 64
    :sswitch_5
    const-string v0, "webref_art"

    .line 65
    .line 66
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    if-eqz p0, :cond_0

    .line 71
    .line 72
    const/16 p0, 0xe

    .line 73
    .line 74
    return p0

    .line 75
    :sswitch_6
    const-string v0, "phone"

    .line 76
    .line 77
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    if-eqz p0, :cond_0

    .line 82
    .line 83
    const/4 p0, 0x3

    .line 84
    return p0

    .line 85
    :sswitch_7
    const-string v0, "event"

    .line 86
    .line 87
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    if-eqz p0, :cond_0

    .line 92
    .line 93
    const/16 p0, 0xa

    .line 94
    .line 95
    return p0

    .line 96
    :sswitch_8
    const-string v0, "email"

    .line 97
    .line 98
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result p0

    .line 102
    if-eqz p0, :cond_0

    .line 103
    .line 104
    const/4 p0, 0x2

    .line 105
    return p0

    .line 106
    :sswitch_9
    const-string v0, "date"

    .line 107
    .line 108
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result p0

    .line 112
    if-eqz p0, :cond_0

    .line 113
    .line 114
    const/4 p0, 0x6

    .line 115
    goto :goto_1

    .line 116
    :sswitch_a
    const-string v0, "url"

    .line 117
    .line 118
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    move-result p0

    .line 122
    if-eqz p0, :cond_0

    .line 123
    .line 124
    const/4 p0, 0x1

    .line 125
    goto :goto_1

    .line 126
    :sswitch_b
    const-string v0, "art"

    .line 127
    .line 128
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result p0

    .line 132
    if-eqz p0, :cond_0

    .line 133
    .line 134
    const/16 p0, 0x8

    .line 135
    .line 136
    goto :goto_1

    .line 137
    :sswitch_c
    const-string v0, "webref_person"

    .line 138
    .line 139
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    move-result p0

    .line 143
    if-eqz p0, :cond_0

    .line 144
    .line 145
    const/16 p0, 0x13

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :sswitch_d
    const-string v0, "consumer_good"

    .line 149
    .line 150
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 151
    .line 152
    .line 153
    move-result p0

    .line 154
    if-eqz p0, :cond_0

    .line 155
    .line 156
    const/16 p0, 0x9

    .line 157
    .line 158
    goto :goto_1

    .line 159
    :sswitch_e
    const-string v0, "athlete"

    .line 160
    .line 161
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 162
    .line 163
    .line 164
    move-result p0

    .line 165
    if-eqz p0, :cond_0

    .line 166
    .line 167
    const/16 p0, 0x15

    .line 168
    .line 169
    goto :goto_1

    .line 170
    :sswitch_f
    const-string v0, "person"

    .line 171
    .line 172
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    if-eqz p0, :cond_0

    .line 177
    .line 178
    const/16 p0, 0xd

    .line 179
    .line 180
    goto :goto_1

    .line 181
    :sswitch_10
    const-string v0, "number"

    .line 182
    .line 183
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 184
    .line 185
    .line 186
    move-result p0

    .line 187
    if-eqz p0, :cond_0

    .line 188
    .line 189
    const/4 p0, 0x4

    .line 190
    goto :goto_1

    .line 191
    :sswitch_11
    const-string v0, "address"

    .line 192
    .line 193
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result p0

    .line 197
    if-eqz p0, :cond_0

    .line 198
    .line 199
    const/4 p0, 0x5

    .line 200
    goto :goto_1

    .line 201
    :sswitch_12
    const-string v0, "webref_organization"

    .line 202
    .line 203
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 204
    .line 205
    .line 206
    move-result p0

    .line 207
    if-eqz p0, :cond_0

    .line 208
    .line 209
    const/16 p0, 0x12

    .line 210
    .line 211
    goto :goto_1

    .line 212
    :sswitch_13
    const-string v0, "webref_event"

    .line 213
    .line 214
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result p0

    .line 218
    if-eqz p0, :cond_0

    .line 219
    .line 220
    const/16 p0, 0x10

    .line 221
    .line 222
    goto :goto_1

    .line 223
    :sswitch_14
    const-string v0, "webref_consumer_good"

    .line 224
    .line 225
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 226
    .line 227
    .line 228
    move-result p0

    .line 229
    if-eqz p0, :cond_0

    .line 230
    .line 231
    const/16 p0, 0xf

    .line 232
    .line 233
    goto :goto_1

    .line 234
    :cond_0
    :goto_0
    const/4 p0, 0x0

    .line 235
    :goto_1
    return p0

    .line 236
    nop

    .line 237
    :sswitch_data_0
    .sparse-switch
        -0x77e3ec1a -> :sswitch_14
        -0x6c25b8e6 -> :sswitch_13
        -0x496ef74d -> :sswitch_12
        -0x4468640c -> :sswitch_11
        -0x3da724b7 -> :sswitch_10
        -0x3b1c64ab -> :sswitch_f
        -0x28e53641 -> :sswitch_e
        -0x111b409a -> :sswitch_d
        -0x6b5a92b -> :sswitch_c
        0x17a63 -> :sswitch_b
        0x1c56f -> :sswitch_a
        0x2eefae -> :sswitch_9
        0x5c24b9c -> :sswitch_8
        0x5c6729a -> :sswitch_7
        0x65b3d6e -> :sswitch_6
        0x12006ee3 -> :sswitch_5
        0x26f57b35 -> :sswitch_4
        0x324cba11 -> :sswitch_3
        0x4644ed33 -> :sswitch_2
        0x6ae9bb7b -> :sswitch_1
        0x714f9fb5 -> :sswitch_0
    .end sparse-switch
.end method

.method public static G(Lrmg;)Lkwb;
    .locals 40

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "<this>"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lkwb;

    .line 9
    .line 10
    iget v2, v0, Lrmg;->I:I

    .line 11
    .line 12
    iget v3, v0, Lrmg;->E:I

    .line 13
    .line 14
    iget v4, v0, Lrmg;->F:I

    .line 15
    .line 16
    iget v5, v0, Lrmg;->G:I

    .line 17
    .line 18
    iget-object v6, v0, Lrmg;->H:Ljava/lang/String;

    .line 19
    .line 20
    iget-object v7, v0, Lrmg;->u:Ljava/lang/CharSequence;

    .line 21
    .line 22
    iget-object v8, v0, Lrmg;->v:Landroid/graphics/drawable/Icon;

    .line 23
    .line 24
    iget v9, v0, Lrmg;->w:I

    .line 25
    .line 26
    iget v10, v0, Lrmg;->x:I

    .line 27
    .line 28
    iget v11, v0, Lrmg;->y:F

    .line 29
    .line 30
    iget v12, v0, Lrmg;->z:F

    .line 31
    .line 32
    iget v13, v0, Lrmg;->A:I

    .line 33
    .line 34
    iget v14, v0, Lrmg;->B:F

    .line 35
    .line 36
    iget v15, v0, Lrmg;->C:F

    .line 37
    .line 38
    move-object/from16 v16, v1

    .line 39
    .line 40
    iget v1, v0, Lrmg;->D:I

    .line 41
    .line 42
    move/from16 v31, v1

    .line 43
    .line 44
    iget v1, v0, Lrmg;->a:I

    .line 45
    .line 46
    move/from16 v37, v2

    .line 47
    .line 48
    iget v2, v0, Lrmg;->b:I

    .line 49
    .line 50
    move/from16 v32, v3

    .line 51
    .line 52
    iget v3, v0, Lrmg;->c:I

    .line 53
    .line 54
    move/from16 v33, v4

    .line 55
    .line 56
    iget v4, v0, Lrmg;->d:I

    .line 57
    .line 58
    move/from16 v34, v5

    .line 59
    .line 60
    iget v5, v0, Lrmg;->e:I

    .line 61
    .line 62
    move-object/from16 v35, v6

    .line 63
    .line 64
    iget v6, v0, Lrmg;->f:I

    .line 65
    .line 66
    move-object/from16 v22, v7

    .line 67
    .line 68
    iget v7, v0, Lrmg;->g:I

    .line 69
    .line 70
    move-object/from16 v23, v8

    .line 71
    .line 72
    iget-object v8, v0, Lrmg;->h:Landroid/graphics/drawable/Icon;

    .line 73
    .line 74
    move/from16 v24, v9

    .line 75
    .line 76
    iget v9, v0, Lrmg;->i:I

    .line 77
    .line 78
    move/from16 v25, v10

    .line 79
    .line 80
    iget v10, v0, Lrmg;->j:I

    .line 81
    .line 82
    move/from16 v26, v11

    .line 83
    .line 84
    iget v11, v0, Lrmg;->k:F

    .line 85
    .line 86
    move/from16 v27, v12

    .line 87
    .line 88
    iget v12, v0, Lrmg;->l:F

    .line 89
    .line 90
    move/from16 v28, v13

    .line 91
    .line 92
    iget-object v13, v0, Lrmg;->m:Landroid/graphics/drawable/Icon;

    .line 93
    .line 94
    move/from16 v29, v14

    .line 95
    .line 96
    iget-object v14, v0, Lrmg;->n:Ljava/lang/String;

    .line 97
    .line 98
    move/from16 v30, v15

    .line 99
    .line 100
    iget v15, v0, Lrmg;->o:I

    .line 101
    .line 102
    move/from16 v17, v1

    .line 103
    .line 104
    iget-object v1, v0, Lrmg;->p:Ljava/lang/String;

    .line 105
    .line 106
    move-object/from16 v18, v1

    .line 107
    .line 108
    iget v1, v0, Lrmg;->q:F

    .line 109
    .line 110
    move/from16 v19, v1

    .line 111
    .line 112
    iget v1, v0, Lrmg;->r:F

    .line 113
    .line 114
    move/from16 v20, v1

    .line 115
    .line 116
    iget-object v1, v0, Lrmg;->s:Landroid/os/IBinder;

    .line 117
    .line 118
    iget-object v0, v0, Lrmg;->t:Ljava/lang/String;

    .line 119
    .line 120
    const/16 v36, 0x1

    .line 121
    .line 122
    const/16 v38, 0x0

    .line 123
    .line 124
    const/16 v21, 0x0

    .line 125
    .line 126
    move/from16 v39, v20

    .line 127
    .line 128
    move-object/from16 v20, v0

    .line 129
    .line 130
    move-object/from16 v0, v16

    .line 131
    .line 132
    move-object/from16 v16, v18

    .line 133
    .line 134
    move/from16 v18, v39

    .line 135
    .line 136
    move/from16 v39, v19

    .line 137
    .line 138
    move-object/from16 v19, v1

    .line 139
    .line 140
    move/from16 v1, v17

    .line 141
    .line 142
    move/from16 v17, v39

    .line 143
    .line 144
    invoke-direct/range {v0 .. v38}, Lkwb;-><init>(IIIIIIILandroid/graphics/drawable/Icon;IIFFLandroid/graphics/drawable/Icon;Ljava/lang/String;ILjava/lang/String;FFLandroid/os/IBinder;Ljava/lang/String;Ljava/lang/String;Ljava/lang/CharSequence;Landroid/graphics/drawable/Icon;IIFFIFFIIIILjava/lang/String;ZII)V

    .line 145
    .line 146
    .line 147
    return-object v0
.end method

.method public static H(Landroid/content/Context;Lj$/util/Optional;)V
    .locals 1

    .line 1
    const-string v0, "keyboardContext"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "conversationData"

    .line 7
    .line 8
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public static I(Landroid/content/Context;)Landroid/content/res/ColorStateList;
    .locals 2

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    const-string v0, ".icon.for-access-point-icon.non-linear-scale"

    .line 11
    .line 12
    const/high16 v1, -0x1000000

    .line 13
    .line 14
    invoke-interface {p0, v0, v1}, Lnin;->e(Ljava/lang/String;I)Landroid/content/res/ColorStateList;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const-string v0, "inflateColorFromTag(...)"

    .line 19
    .line 20
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    return-object p0
.end method

.method public static J(Lmvg;)Ljava/lang/String;
    .locals 1

    .line 1
    const-string v0, "holderPosition"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lmvg;->b:Lmvg;

    .line 7
    .line 8
    if-ne p0, v0, :cond_0

    .line 9
    .line 10
    const-string p0, ".access-point-item-background.item-ripple.on-surface"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sget-object v0, Lmvg;->c:Lmvg;

    .line 14
    .line 15
    if-ne p0, v0, :cond_1

    .line 16
    .line 17
    const-string p0, ".access-point-menu-icon.background-icon.header-icon-item-ripple"

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    const-string p0, ".access-point-bar-item-ripple-background.item-ripple"

    .line 21
    .line 22
    :goto_0
    return-object p0
.end method

.method public static K(Lxmd;Ljava/lang/String;)V
    .locals 1

    .line 1
    sget-object v0, Ladan;->a:Ljava/nio/charset/Charset;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const-string v0, "getBytes(...)"

    .line 8
    .line 9
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    array-length v0, p1

    .line 13
    invoke-interface {p0, v0}, Lxmd;->j(I)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0, p1}, Lxmd;->k([B)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public static L(Lkvt;)Lrmc;
    .locals 11

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    iget-object v2, p0, Lkvt;->a:Ljava/util/List;

    .line 9
    .line 10
    const/16 v3, 0xa

    .line 11
    .line 12
    invoke-static {v2, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    invoke-direct {v1, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    if-eqz v4, :cond_0

    .line 28
    .line 29
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    check-cast v4, Lkwa;

    .line 34
    .line 35
    invoke-static {v4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-boolean v5, v4, Lkwa;->a:Z

    .line 39
    .line 40
    iget-object v6, v4, Lkwa;->b:Ljava/lang/String;

    .line 41
    .line 42
    iget-object v7, v4, Lkwa;->d:Ljava/lang/String;

    .line 43
    .line 44
    iget-object v4, v4, Lkwa;->e:Ljava/lang/String;

    .line 45
    .line 46
    new-instance v8, Lrmd;

    .line 47
    .line 48
    invoke-direct {v8, v5, v6, v7, v4}, Lrmd;-><init>(ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    invoke-interface {v1, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    iget-object p0, p0, Lkvt;->b:Ljava/lang/String;

    .line 56
    .line 57
    const-string v2, "com.facebook.orca"

    .line 58
    .line 59
    invoke-static {p0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    const-string v4, "next(...)"

    .line 64
    .line 65
    const-string v5, "message"

    .line 66
    .line 67
    const/4 v6, 0x0

    .line 68
    if-eqz v2, :cond_5

    .line 69
    .line 70
    new-instance v2, Ljava/util/ArrayList;

    .line 71
    .line 72
    invoke-static {v1, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 77
    .line 78
    .line 79
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eqz v3, :cond_4

    .line 88
    .line 89
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    check-cast v3, Lrmd;

    .line 94
    .line 95
    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    const/16 v7, 0x7c

    .line 99
    .line 100
    invoke-static {v7}, Lwsg;->b(C)Lwsg;

    .line 101
    .line 102
    .line 103
    move-result-object v7

    .line 104
    invoke-virtual {v7}, Lwsg;->a()Lwsg;

    .line 105
    .line 106
    .line 107
    move-result-object v7

    .line 108
    sget-object v8, Lrme;->k:Lomh;

    .line 109
    .line 110
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v8

    .line 114
    check-cast v8, Ljava/lang/CharSequence;

    .line 115
    .line 116
    invoke-virtual {v7, v8}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 117
    .line 118
    .line 119
    move-result-object v7

    .line 120
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 121
    .line 122
    .line 123
    move-result-object v7

    .line 124
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 125
    .line 126
    .line 127
    move-result v8

    .line 128
    if-eqz v8, :cond_3

    .line 129
    .line 130
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v8

    .line 134
    invoke-static {v8, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    check-cast v8, Ljava/lang/String;

    .line 138
    .line 139
    iget-object v9, v3, Lrmd;->d:Ljava/lang/String;

    .line 140
    .line 141
    invoke-static {v9, v8, v6}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 142
    .line 143
    .line 144
    move-result v10

    .line 145
    if-eqz v10, :cond_2

    .line 146
    .line 147
    invoke-static {v9, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    const-string v7, "delimiter"

    .line 151
    .line 152
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    const-string v7, "missingDelimiterValue"

    .line 156
    .line 157
    invoke-static {v9, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    invoke-static {v9, v8, v6, v6}, Lacyo;->ab(Ljava/lang/CharSequence;Ljava/lang/String;IZ)I

    .line 161
    .line 162
    .line 163
    move-result v7

    .line 164
    const/4 v8, -0x1

    .line 165
    if-eq v7, v8, :cond_1

    .line 166
    .line 167
    invoke-virtual {v9, v6, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object v9

    .line 171
    const-string v7, "substring(...)"

    .line 172
    .line 173
    invoke-static {v9, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    :cond_1
    invoke-static {v9}, Lacyo;->ac(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 177
    .line 178
    .line 179
    move-result-object v7

    .line 180
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object v7

    .line 184
    iget-boolean v8, v3, Lrmd;->a:Z

    .line 185
    .line 186
    iget-object v9, v3, Lrmd;->b:Ljava/lang/String;

    .line 187
    .line 188
    iget-object v3, v3, Lrmd;->c:Ljava/lang/String;

    .line 189
    .line 190
    const-string v10, "title"

    .line 191
    .line 192
    invoke-static {v9, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    const-string v10, "contactName"

    .line 196
    .line 197
    invoke-static {v3, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    const-string v10, "text"

    .line 201
    .line 202
    invoke-static {v7, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    new-instance v10, Lrmd;

    .line 206
    .line 207
    invoke-direct {v10, v8, v9, v3, v7}, Lrmd;-><init>(ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    move-object v3, v10

    .line 211
    goto :goto_3

    .line 212
    :cond_2
    goto :goto_2

    .line 213
    :cond_3
    :goto_3
    invoke-interface {v2, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 214
    .line 215
    .line 216
    goto/16 :goto_1

    .line 217
    .line 218
    :cond_4
    move-object v1, v2

    .line 219
    goto :goto_6

    .line 220
    :cond_5
    const-string v0, "com.instagram.android"

    .line 221
    .line 222
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 223
    .line 224
    .line 225
    move-result v0

    .line 226
    if-eqz v0, :cond_9

    .line 227
    .line 228
    new-instance v0, Ljava/util/ArrayList;

    .line 229
    .line 230
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 231
    .line 232
    .line 233
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 238
    .line 239
    .line 240
    move-result v2

    .line 241
    if-eqz v2, :cond_8

    .line 242
    .line 243
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v2

    .line 247
    move-object v3, v2

    .line 248
    check-cast v3, Lrmd;

    .line 249
    .line 250
    sget-object v7, Lrlx;->a:Lwsg;

    .line 251
    .line 252
    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    sget-object v7, Lrlx;->a:Lwsg;

    .line 256
    .line 257
    sget-object v8, Lrme;->l:Lomh;

    .line 258
    .line 259
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object v8

    .line 263
    check-cast v8, Ljava/lang/CharSequence;

    .line 264
    .line 265
    invoke-virtual {v7, v8}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 266
    .line 267
    .line 268
    move-result-object v7

    .line 269
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 270
    .line 271
    .line 272
    move-result-object v7

    .line 273
    :goto_5
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 274
    .line 275
    .line 276
    move-result v8

    .line 277
    if-eqz v8, :cond_6

    .line 278
    .line 279
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v8

    .line 283
    invoke-static {v8, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    check-cast v8, Ljava/lang/String;

    .line 287
    .line 288
    iget-object v9, v3, Lrmd;->d:Ljava/lang/String;

    .line 289
    .line 290
    invoke-static {v9, v8, v6}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 291
    .line 292
    .line 293
    move-result v8

    .line 294
    if-nez v8, :cond_7

    .line 295
    .line 296
    goto :goto_5

    .line 297
    :cond_6
    invoke-interface {v0, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    :cond_7
    goto :goto_4

    .line 301
    :cond_8
    move-object v1, v0

    .line 302
    :cond_9
    :goto_6
    new-instance v0, Lrmc;

    .line 303
    .line 304
    invoke-direct {v0, v1, p0}, Lrmc;-><init>(Ljava/util/List;Ljava/lang/String;)V

    .line 305
    .line 306
    .line 307
    return-object v0
.end method

.method public static M(Landroid/widget/TextView;I)F
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    add-int/lit8 v0, p1, 0x1

    .line 7
    .line 8
    invoke-static {p0, p1}, Lkwf;->N(Landroid/widget/TextView;I)F

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    invoke-static {p0, v0}, Lkwf;->N(Landroid/widget/TextView;I)F

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    add-float/2addr p1, p0

    .line 17
    const/high16 p0, 0x40000000    # 2.0f

    .line 18
    .line 19
    div-float/2addr p1, p0

    .line 20
    return p1
.end method

.method public static N(Landroid/widget/TextView;I)F
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {v0, p1}, Landroid/text/Layout;->getPrimaryHorizontal(I)F

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    invoke-virtual {p0}, Landroid/widget/TextView;->getScrollX()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    int-to-float v0, v0

    .line 19
    cmpl-float v0, p1, v0

    .line 20
    .line 21
    if-ltz v0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Landroid/widget/TextView;->getScrollX()I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    int-to-float p0, p0

    .line 28
    sub-float/2addr p1, p0

    .line 29
    :cond_0
    return p1
.end method

.method public static O(Landroid/view/View;)I
    .locals 2

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/view/View;->getPaddingStart()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    instance-of v1, p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    check-cast p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 19
    .line 20
    invoke-virtual {p0}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginStart()I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    add-int/2addr v0, p0

    .line 27
    return v0
.end method

.method public static P(Landroid/view/ViewGroup;Landroid/view/View;)Landroid/graphics/Rect;
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "childView"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/view/View;->getDrawingRect(Landroid/graphics/Rect;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0, p1, v0}, Landroid/view/ViewGroup;->offsetDescendantRectToMyCoords(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public static Q(Landroid/widget/TextView;II)Landroid/graphics/RectF;
    .locals 2

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Landroid/graphics/RectF;

    .line 7
    .line 8
    invoke-static {p0, p1}, Lkwf;->N(Landroid/widget/TextView;I)F

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    invoke-static {p0, p2}, Lkwf;->N(Landroid/widget/TextView;I)F

    .line 13
    .line 14
    .line 15
    move-result p2

    .line 16
    invoke-virtual {p0}, Landroid/widget/TextView;->getHeight()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    int-to-float p0, p0

    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-direct {v0, p1, v1, p2, p0}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/graphics/RectF;->sort()V

    .line 26
    .line 27
    .line 28
    return-object v0
.end method

.method public static R(Landroid/widget/EditText;)V
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-interface {v0}, Landroid/text/Editable;->length()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    :goto_0
    invoke-virtual {p0, v0}, Landroid/widget/EditText;->setSelection(I)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public static S(Landroid/view/View;)[I
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    new-array v0, v0, [I

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public static T(FFZ)Lmqo;
    .locals 7

    .line 1
    new-instance v0, Lmqo;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, v1}, Lmqo;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v1, Landroid/graphics/PointF;

    .line 8
    .line 9
    if-eqz p2, :cond_0

    .line 10
    .line 11
    move v2, p1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    neg-float v2, p1

    .line 14
    :goto_0
    neg-float v3, p0

    .line 15
    const/high16 v4, 0x40000000    # 2.0f

    .line 16
    .line 17
    div-float/2addr v3, v4

    .line 18
    invoke-direct {v1, v3, v2}, Landroid/graphics/PointF;-><init>(FF)V

    .line 19
    .line 20
    .line 21
    new-instance v2, Landroid/graphics/PointF;

    .line 22
    .line 23
    const/4 v3, 0x0

    .line 24
    invoke-direct {v2, v3, v3}, Landroid/graphics/PointF;-><init>(FF)V

    .line 25
    .line 26
    .line 27
    const-wide/16 v5, 0xc8

    .line 28
    .line 29
    invoke-static {v1, v2, v5, v6}, Lppj;->o(Landroid/graphics/PointF;Landroid/graphics/PointF;J)Lmqn;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {v0, v1}, Lmqo;->add(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    new-instance v1, Landroid/graphics/PointF;

    .line 37
    .line 38
    invoke-direct {v1, v3, v3}, Landroid/graphics/PointF;-><init>(FF)V

    .line 39
    .line 40
    .line 41
    div-float/2addr p0, v4

    .line 42
    new-instance v2, Landroid/graphics/PointF;

    .line 43
    .line 44
    if-nez p2, :cond_1

    .line 45
    .line 46
    neg-float p1, p1

    .line 47
    :cond_1
    invoke-direct {v2, p0, p1}, Landroid/graphics/PointF;-><init>(FF)V

    .line 48
    .line 49
    .line 50
    invoke-static {v1, v2, v5, v6}, Lppj;->o(Landroid/graphics/PointF;Landroid/graphics/PointF;J)Lmqn;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-virtual {v0, p0}, Lmqo;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    return-object v0
.end method

.method public static U(Lcom/google/android/material/bottomsheet/BottomSheetBehavior;)V
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->x:Z

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    invoke-virtual {p0, v0}, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->X(I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public static V(Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;)Landroidx/preference/PreferenceScreen;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcgs;->n()Landroidx/preference/PreferenceScreen;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcgs;->b:Lcgx;

    .line 8
    .line 9
    invoke-virtual {p0}, Lac;->E()Laf;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    new-instance v2, Landroidx/preference/PreferenceScreen;

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    invoke-direct {v2, v1, v3}, Landroidx/preference/PreferenceScreen;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v2, v0}, Landroidx/preference/Preference;->E(Lcgx;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v2}, Lcgs;->aA(Landroidx/preference/PreferenceScreen;)V

    .line 23
    .line 24
    .line 25
    move-object v0, v2

    .line 26
    :cond_0
    return-object v0
.end method

.method public static W(Luci;Ljava/lang/String;Landroid/content/ContentValues;)V
    .locals 4

    .line 1
    invoke-virtual {p0, p1, p2}, Luci;->e(Ljava/lang/String;Landroid/content/ContentValues;)J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/16 v2, -0x1

    .line 6
    .line 7
    cmp-long p0, v0, v2

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    return-void

    .line 12
    :cond_0
    const-string p0, "Failed to insert into "

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    new-instance p1, Landroid/database/sqlite/SQLiteException;

    .line 19
    .line 20
    invoke-direct {p1, p0}, Landroid/database/sqlite/SQLiteException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p1
.end method

.method public static X(Luci;Luci;)I
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Luci;->k(Luci;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    new-array v0, p1, [Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {}, Luci;->d()V

    .line 8
    .line 9
    .line 10
    const-string v1, "SELECT Changes()"

    .line 11
    .line 12
    const-string v2, "Query: SELECT Changes()"

    .line 13
    .line 14
    invoke-static {v2}, Lwcs;->L(Ljava/lang/String;)Lwnf;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    :try_start_0
    iget-object v3, p0, Luci;->b:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object p0, p0, Luci;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Landroid/os/CancellationSignal;

    .line 23
    .line 24
    check-cast v3, Landroid/database/sqlite/SQLiteDatabase;

    .line 25
    .line 26
    invoke-virtual {v3, v1, v0, p0}, Landroid/database/sqlite/SQLiteDatabase;->rawQuery(Ljava/lang/String;[Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;

    .line 27
    .line 28
    .line 29
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 30
    invoke-virtual {v2}, Lwnf;->close()V

    .line 31
    .line 32
    .line 33
    :try_start_1
    invoke-interface {p0}, Landroid/database/Cursor;->moveToNext()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    invoke-interface {p0, p1}, Landroid/database/Cursor;->getInt(I)I

    .line 40
    .line 41
    .line 42
    move-result p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 43
    :cond_0
    if-eqz p0, :cond_1

    .line 44
    .line 45
    invoke-interface {p0}, Landroid/database/Cursor;->close()V

    .line 46
    .line 47
    .line 48
    :cond_1
    return p1

    .line 49
    :catchall_0
    move-exception p1

    .line 50
    if-eqz p0, :cond_2

    .line 51
    .line 52
    :try_start_2
    invoke-interface {p0}, Landroid/database/Cursor;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :catchall_1
    move-exception p0

    .line 57
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 58
    .line 59
    .line 60
    :cond_2
    :goto_0
    throw p1

    .line 61
    :catchall_2
    move-exception p0

    .line 62
    :try_start_3
    invoke-virtual {v2}, Lwnf;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :catchall_3
    move-exception p1

    .line 67
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 68
    .line 69
    .line 70
    :goto_1
    throw p0
.end method

.method public static Y(Luci;Luci;)Lrin;
    .locals 9

    .line 1
    invoke-static {}, Luci;->d()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Luci;->b:Ljava/lang/Object;

    .line 5
    .line 6
    const-string v1, "Query: "

    .line 7
    .line 8
    move-object v2, v0

    .line 9
    check-cast v2, Ljava/lang/String;

    .line 10
    .line 11
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {v1}, Lwcs;->L(Ljava/lang/String;)Lwnf;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    :try_start_0
    iget-object v2, p0, Luci;->b:Ljava/lang/Object;

    .line 20
    .line 21
    new-instance v4, Lvpw;

    .line 22
    .line 23
    iget-object p1, p1, Luci;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p1, [Ljava/lang/Object;

    .line 26
    .line 27
    invoke-direct {v4, p1}, Lvpw;-><init>([Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Luci;->a:Ljava/lang/Object;

    .line 31
    .line 32
    move-object v8, p0

    .line 33
    check-cast v8, Landroid/os/CancellationSignal;

    .line 34
    .line 35
    move-object v3, v2

    .line 36
    check-cast v3, Landroid/database/sqlite/SQLiteDatabase;

    .line 37
    .line 38
    move-object v5, v0

    .line 39
    check-cast v5, Ljava/lang/String;

    .line 40
    .line 41
    const/4 v6, 0x0

    .line 42
    const/4 v7, 0x0

    .line 43
    invoke-virtual/range {v3 .. v8}, Landroid/database/sqlite/SQLiteDatabase;->rawQueryWithFactory(Landroid/database/sqlite/SQLiteDatabase$CursorFactory;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;

    .line 44
    .line 45
    .line 46
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    invoke-virtual {v1}, Lwnf;->close()V

    .line 48
    .line 49
    .line 50
    new-instance p1, Lrin;

    .line 51
    .line 52
    const/4 v0, 0x0

    .line 53
    invoke-direct {p1, p0, v0}, Lrin;-><init>(Landroid/database/Cursor;Landroid/content/ContentProviderClient;)V

    .line 54
    .line 55
    .line 56
    return-object p1

    .line 57
    :catchall_0
    move-exception v0

    .line 58
    move-object p0, v0

    .line 59
    :try_start_1
    invoke-virtual {v1}, Lwnf;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :catchall_1
    move-exception v0

    .line 64
    move-object p1, v0

    .line 65
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 66
    .line 67
    .line 68
    :goto_0
    throw p0
.end method

.method public static a(Labza;)Lkwe;
    .locals 2

    .line 1
    new-instance v0, Lkwd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lkwd;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0, p0}, Lkwe;->c(Lacrr;Labza;)Lacrs;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lkwe;

    .line 12
    .line 13
    return-object p0
.end method

.method public static b(I)I
    .locals 2

    .line 1
    const/4 v0, 0x4

    .line 2
    if-eqz p0, :cond_2

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    if-eq p0, v1, :cond_1

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    if-eq p0, v1, :cond_1

    .line 9
    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x3

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    move v0, v1

    .line 17
    :cond_2
    :goto_0
    return v0
.end method

.method public static c(I)I
    .locals 2

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_2

    .line 5
    .line 6
    const/4 v0, 0x3

    .line 7
    const/4 v1, 0x2

    .line 8
    if-eq p0, v1, :cond_2

    .line 9
    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    move v0, v1

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const/4 v0, 0x4

    .line 17
    :cond_2
    :goto_0
    return v0
.end method

.method public static d(Llji;ZLljx;Z)Lljg;
    .locals 1

    .line 1
    new-instance v0, Lljg;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2}, Lljg;-><init>(Llji;ZLljx;)V

    .line 4
    .line 5
    .line 6
    iput-boolean p3, v0, Lljg;->e:Z

    .line 7
    .line 8
    return-object v0
.end method

.method public static e(I)I
    .locals 4

    .line 1
    invoke-static {}, Laakf;->n()[I

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    const/4 v2, 0x6

    .line 7
    if-ge v1, v2, :cond_1

    .line 8
    .line 9
    aget v2, v0, v1

    .line 10
    .line 11
    add-int/lit8 v3, v2, -0x1

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    if-eq v3, p0, :cond_2

    .line 16
    .line 17
    add-int/lit8 v1, v1, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    throw p0

    .line 22
    :cond_1
    const/4 v2, 0x1

    .line 23
    :cond_2
    return v2
.end method

.method public static f(I)I
    .locals 4

    .line 1
    invoke-static {}, Laakf;->o()[I

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    const/4 v2, 0x3

    .line 7
    if-ge v1, v2, :cond_1

    .line 8
    .line 9
    aget v2, v0, v1

    .line 10
    .line 11
    add-int/lit8 v3, v2, -0x1

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    if-eq v3, p0, :cond_2

    .line 16
    .line 17
    add-int/lit8 v1, v1, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    throw p0

    .line 22
    :cond_1
    const/4 v2, 0x1

    .line 23
    :cond_2
    return v2
.end method

.method public static h(Lmnd;Ljava/lang/String;)Lmnn;
    .locals 1

    .line 1
    const-string v0, "name"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lmnn;

    .line 7
    .line 8
    invoke-direct {v0, p1, p0}, Lmnn;-><init>(Ljava/lang/String;Lmnd;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method public static i(Lmnd;Lmnd;)Lmnd;
    .locals 3

    .line 1
    new-instance v0, Lmnf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lmnf;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    const-string v1, "AnimSet:\n  - "

    .line 8
    .line 9
    const-string v2, "\n  - "

    .line 10
    .line 11
    invoke-static {p1, p0, v1, v2}, Ldkc;->b(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-static {v0, p0}, Lkwf;->h(Lmnd;Ljava/lang/String;)Lmnn;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public static j(Lmnd;Lmnd;Lmnd;)Lmnd;
    .locals 3

    .line 1
    new-instance v0, Lmne;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2}, Lmne;-><init>(Lmnd;Lmnd;Lmnd;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    new-instance v1, Ljava/lang/StringBuilder;

    .line 19
    .line 20
    const-string v2, "AnimSet:\n  - "

    .line 21
    .line 22
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    const-string p0, "\n  - "

    .line 29
    .line 30
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-static {v0, p0}, Lkwf;->h(Lmnd;Ljava/lang/String;)Lmnn;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0
.end method

.method public static synthetic k(I)Ljava/lang/String;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    :pswitch_0
    const-string p0, "null"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :pswitch_1
    const-string p0, "UNKNOWN_ERROR"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_2
    const-string p0, "MMAP_FAILURE"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_3
    const-string p0, "DATA_BROKEN"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :pswitch_4
    const-string p0, "DATA_MISSING"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_5
    const-string p0, "ENGINE_VERSION_MISMATCH"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_6
    const-string p0, "ALREADY_RUNNING"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_7
    const-string p0, "RELOADED"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :pswitch_8
    const-string p0, "RELOAD_READY"

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_9
    const-string p0, "ACCEPTED"

    .line 32
    .line 33
    :goto_0
    return-object p0

    .line 34
    nop

    .line 35
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_0
        :pswitch_1
    .end packed-switch
.end method

.method public static l(I)I
    .locals 1

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x7

    .line 4
    if-gt p0, v0, :cond_0

    .line 5
    .line 6
    add-int/lit8 p0, p0, 0x1

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/16 v0, 0x9

    .line 10
    .line 11
    if-eq p0, v0, :cond_1

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    const/16 p0, 0xa

    .line 16
    .line 17
    :goto_0
    return p0
.end method

.method public static m(I)I
    .locals 2

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    const/16 v0, 0xf

    .line 4
    .line 5
    if-gt p0, v0, :cond_0

    .line 6
    .line 7
    add-int/lit8 p0, p0, 0x1

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/16 v0, 0x11

    .line 11
    .line 12
    if-eq p0, v0, :cond_6

    .line 13
    .line 14
    const/16 v0, 0x13

    .line 15
    .line 16
    if-eq p0, v0, :cond_5

    .line 17
    .line 18
    const/16 v0, 0x1b

    .line 19
    .line 20
    if-eq p0, v0, :cond_4

    .line 21
    .line 22
    const/16 v0, 0x1e

    .line 23
    .line 24
    if-eq p0, v0, :cond_3

    .line 25
    .line 26
    const/16 v0, 0x20

    .line 27
    .line 28
    const/16 v1, 0x21

    .line 29
    .line 30
    if-eq p0, v0, :cond_2

    .line 31
    .line 32
    if-eq p0, v1, :cond_1

    .line 33
    .line 34
    const/4 p0, 0x0

    .line 35
    goto :goto_0

    .line 36
    :cond_1
    const/16 p0, 0x22

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_2
    move p0, v1

    .line 40
    goto :goto_0

    .line 41
    :cond_3
    const/16 p0, 0x1f

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    const/16 p0, 0x1c

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_5
    const/16 p0, 0x14

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_6
    const/16 p0, 0x12

    .line 51
    .line 52
    :goto_0
    return p0
.end method

.method public static n(Lmgt;)Lmgt;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lmgt;->f()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    invoke-virtual {p0}, Lmgt;->g()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_2

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    check-cast v0, Lmgy;

    .line 15
    .line 16
    iget-boolean v0, v0, Lmgy;->c:Z

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-static {}, Lpjh;->bq()Lmgt;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-virtual {p0}, Lmgt;->d()Ljava/lang/Exception;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    invoke-static {p0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 37
    .line 38
    const-string v0, "Task was not successful or canceled, but exception is null"

    .line 39
    .line 40
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-static {p0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    :goto_0
    return-object p0

    .line 48
    :cond_2
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 49
    .line 50
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    const-string v1, "Task is successful:"

    .line 55
    .line 56
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw v0

    .line 64
    :cond_3
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 65
    .line 66
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    const-string v1, "Task is not complete:"

    .line 71
    .line 72
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    throw v0
.end method

.method public static synthetic o(JJ)J
    .locals 4

    .line 1
    not-long v0, p0

    .line 2
    invoke-static {p0, p1}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 3
    .line 4
    .line 5
    move-result v2

    .line 6
    invoke-static {v0, v1}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    add-int/2addr v2, v0

    .line 11
    invoke-static {p2, p3}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    add-int/2addr v2, v0

    .line 16
    not-long v0, p2

    .line 17
    invoke-static {v0, v1}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    add-int/2addr v2, v0

    .line 22
    const/16 v0, 0x41

    .line 23
    .line 24
    if-le v2, v0, :cond_0

    .line 25
    .line 26
    mul-long/2addr p0, p2

    .line 27
    goto :goto_1

    .line 28
    :cond_0
    const/16 v0, 0x40

    .line 29
    .line 30
    if-lt v2, v0, :cond_3

    .line 31
    .line 32
    const-wide/16 v0, 0x0

    .line 33
    .line 34
    cmp-long v0, p0, v0

    .line 35
    .line 36
    not-int v1, v0

    .line 37
    ushr-int/lit8 v1, v1, 0x1f

    .line 38
    .line 39
    const-wide/high16 v2, -0x8000000000000000L

    .line 40
    .line 41
    cmp-long v2, p2, v2

    .line 42
    .line 43
    if-eqz v2, :cond_1

    .line 44
    .line 45
    const/4 v2, 0x1

    .line 46
    goto :goto_0

    .line 47
    :cond_1
    const/4 v2, 0x0

    .line 48
    :goto_0
    or-int/2addr v1, v2

    .line 49
    if-eqz v1, :cond_3

    .line 50
    .line 51
    mul-long v1, p0, p2

    .line 52
    .line 53
    if-eqz v0, :cond_2

    .line 54
    .line 55
    div-long p0, v1, p0

    .line 56
    .line 57
    cmp-long p0, p0, p2

    .line 58
    .line 59
    if-nez p0, :cond_3

    .line 60
    .line 61
    :cond_2
    move-wide p0, v1

    .line 62
    :goto_1
    return-wide p0

    .line 63
    :cond_3
    new-instance p0, Ljava/lang/ArithmeticException;

    .line 64
    .line 65
    invoke-direct {p0}, Ljava/lang/ArithmeticException;-><init>()V

    .line 66
    .line 67
    .line 68
    throw p0
.end method

.method public static p(I)Ljava/lang/String;
    .locals 4

    .line 1
    invoke-static {p0}, Landroid/graphics/Color;->red(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p0}, Landroid/graphics/Color;->green(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-static {p0}, Landroid/graphics/Color;->blue(I)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    new-instance v2, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v3, "#"

    .line 16
    .line 17
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const/16 v0, 0x2c

    .line 24
    .line 25
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    return-object p0
.end method

.method public static q(Landroid/content/Context;ZLandroid/view/inputmethod/TextAppearanceInfo;)Loop;
    .locals 25

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move/from16 v0, p1

    .line 4
    .line 5
    const-string v2, "context"

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const v2, 0x7f0600f7

    .line 11
    .line 12
    .line 13
    const v3, 0x7f0600fa

    .line 14
    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    move v4, v2

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move v4, v3

    .line 21
    :goto_0
    const v5, 0x1010351

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, v4}, Landroid/content/Context;->getColor(I)I

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    invoke-static {v1, v5, v4}, Lvxv;->f(Landroid/content/Context;II)I

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    const/4 v11, 0x1

    .line 33
    if-eq v11, v0, :cond_1

    .line 34
    .line 35
    const v4, 0x7f0600f9

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_1
    const v4, 0x7f0600f6

    .line 40
    .line 41
    .line 42
    :goto_1
    const v6, 0x7f0404c8

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1, v4}, Landroid/content/Context;->getColor(I)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    invoke-static {v1, v6, v4}, Lvxv;->f(Landroid/content/Context;II)I

    .line 50
    .line 51
    .line 52
    move-result v8

    .line 53
    if-eq v11, v0, :cond_2

    .line 54
    .line 55
    const v4, 0x7f0600f8

    .line 56
    .line 57
    .line 58
    goto :goto_2

    .line 59
    :cond_2
    const v4, 0x7f0600f5

    .line 60
    .line 61
    .line 62
    :goto_2
    const v6, 0x7f0404e4

    .line 63
    .line 64
    .line 65
    invoke-virtual {v1, v4}, Landroid/content/Context;->getColor(I)I

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    invoke-static {v1, v6, v4}, Lvxv;->f(Landroid/content/Context;II)I

    .line 70
    .line 71
    .line 72
    move-result v7

    .line 73
    new-instance v4, Loop;

    .line 74
    .line 75
    const/4 v12, 0x0

    .line 76
    invoke-static {v12}, Landroid/graphics/Typeface;->defaultFromStyle(I)Landroid/graphics/Typeface;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    const-string v9, "defaultFromStyle(...)"

    .line 81
    .line 82
    invoke-static {v6, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    const/4 v9, 0x0

    .line 86
    const/4 v10, 0x0

    .line 87
    invoke-direct/range {v4 .. v10}, Loop;-><init>(ILandroid/graphics/Typeface;IILjava/lang/Integer;I)V

    .line 88
    .line 89
    .line 90
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 91
    .line 92
    const/16 v6, 0x22

    .line 93
    .line 94
    if-lt v5, v6, :cond_3

    .line 95
    .line 96
    if-eqz p2, :cond_3

    .line 97
    .line 98
    invoke-static/range {p2 .. p2}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    goto :goto_3

    .line 103
    :cond_3
    if-eqz v0, :cond_4

    .line 104
    .line 105
    invoke-virtual {v1, v2}, Landroid/content/Context;->getColor(I)I

    .line 106
    .line 107
    .line 108
    move-result v2

    .line 109
    goto :goto_3

    .line 110
    :cond_4
    invoke-virtual {v1, v3}, Landroid/content/Context;->getColor(I)I

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    :goto_3
    invoke-static {v2}, Lkwf;->p(I)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    new-instance v3, Labpj;

    .line 118
    .line 119
    invoke-direct {v3, v2}, Labpj;-><init>(I)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v4}, Loop;->b()Labpj;

    .line 123
    .line 124
    .line 125
    move-result-object v5

    .line 126
    invoke-static {v3, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    move-result v7

    .line 130
    if-eqz v7, :cond_5

    .line 131
    .line 132
    const-wide/high16 v8, 0x3ff0000000000000L    # 1.0

    .line 133
    .line 134
    const-wide/high16 v17, 0x4008000000000000L    # 3.0

    .line 135
    .line 136
    goto :goto_4

    .line 137
    :cond_5
    const-wide/high16 v15, 0x3ff0000000000000L    # 1.0

    .line 138
    .line 139
    iget-wide v8, v3, Labpj;->a:D

    .line 140
    .line 141
    const-wide/high16 v17, 0x4008000000000000L    # 3.0

    .line 142
    .line 143
    iget-wide v13, v5, Labpj;->a:D

    .line 144
    .line 145
    sub-double/2addr v8, v13

    .line 146
    invoke-static {v8, v9}, Ljava/lang/Math;->abs(D)D

    .line 147
    .line 148
    .line 149
    move-result-wide v7

    .line 150
    const-wide v9, 0x4066800000000000L    # 180.0

    .line 151
    .line 152
    .line 153
    .line 154
    .line 155
    cmpl-double v13, v7, v9

    .line 156
    .line 157
    if-lez v13, :cond_6

    .line 158
    .line 159
    const-wide v13, 0x4076800000000000L    # 360.0

    .line 160
    .line 161
    .line 162
    .line 163
    .line 164
    sub-double v7, v13, v7

    .line 165
    .line 166
    :cond_6
    iget-wide v13, v3, Labpj;->b:D

    .line 167
    .line 168
    move-wide/from16 v19, v9

    .line 169
    .line 170
    iget-wide v9, v5, Labpj;->b:D

    .line 171
    .line 172
    move-wide/from16 v21, v7

    .line 173
    .line 174
    iget-wide v6, v3, Labpj;->c:D

    .line 175
    .line 176
    iget-wide v11, v5, Labpj;->c:D

    .line 177
    .line 178
    div-double v19, v21, v19

    .line 179
    .line 180
    sub-double v21, v13, v9

    .line 181
    .line 182
    invoke-static/range {v21 .. v22}, Ljava/lang/Math;->abs(D)D

    .line 183
    .line 184
    .line 185
    move-result-wide v21

    .line 186
    move-wide/from16 v23, v9

    .line 187
    .line 188
    const-wide v8, 0x4062c00000000000L    # 150.0

    .line 189
    .line 190
    .line 191
    .line 192
    .line 193
    div-double v21, v21, v8

    .line 194
    .line 195
    sub-double/2addr v6, v11

    .line 196
    invoke-static {v6, v7}, Ljava/lang/Math;->abs(D)D

    .line 197
    .line 198
    .line 199
    move-result-wide v6

    .line 200
    const-wide/high16 v10, 0x4059000000000000L    # 100.0

    .line 201
    .line 202
    div-double/2addr v6, v10

    .line 203
    invoke-static {v13, v14, v8, v9}, Ljava/lang/Math;->min(DD)D

    .line 204
    .line 205
    .line 206
    move-result-wide v10

    .line 207
    div-double/2addr v10, v8

    .line 208
    move-wide/from16 v12, v23

    .line 209
    .line 210
    invoke-static {v12, v13, v8, v9}, Ljava/lang/Math;->min(DD)D

    .line 211
    .line 212
    .line 213
    move-result-wide v12

    .line 214
    div-double/2addr v12, v8

    .line 215
    invoke-static {v10, v11, v12, v13}, Ljava/lang/Math;->min(DD)D

    .line 216
    .line 217
    .line 218
    move-result-wide v8

    .line 219
    mul-double v10, v8, v19

    .line 220
    .line 221
    mul-double/2addr v10, v8

    .line 222
    mul-double v10, v10, v19

    .line 223
    .line 224
    mul-double v21, v21, v21

    .line 225
    .line 226
    add-double v10, v10, v21

    .line 227
    .line 228
    mul-double/2addr v6, v6

    .line 229
    add-double/2addr v10, v6

    .line 230
    div-double v10, v10, v17

    .line 231
    .line 232
    invoke-static {v10, v11}, Ljava/lang/Math;->sqrt(D)D

    .line 233
    .line 234
    .line 235
    move-result-wide v6

    .line 236
    sub-double v6, v15, v6

    .line 237
    .line 238
    const-wide/16 v8, 0x0

    .line 239
    .line 240
    const-wide/high16 v10, 0x3ff0000000000000L    # 1.0

    .line 241
    .line 242
    invoke-static/range {v6 .. v11}, Lacyo;->o(DDD)D

    .line 243
    .line 244
    .line 245
    move-result-wide v8

    .line 246
    :goto_4
    iget-wide v6, v3, Labpj;->c:D

    .line 247
    .line 248
    invoke-virtual {v4}, Loop;->a()Labpj;

    .line 249
    .line 250
    .line 251
    move-result-object v3

    .line 252
    iget-wide v10, v3, Labpj;->c:D

    .line 253
    .line 254
    const-wide v12, 0x3fe6666666666666L    # 0.7

    .line 255
    .line 256
    .line 257
    .line 258
    .line 259
    cmpl-double v3, v8, v12

    .line 260
    .line 261
    invoke-static {v6, v7, v10, v11}, Lzzt;->c(DD)D

    .line 262
    .line 263
    .line 264
    move-result-wide v8

    .line 265
    if-lez v3, :cond_7

    .line 266
    .line 267
    cmpl-double v3, v8, v17

    .line 268
    .line 269
    if-lez v3, :cond_7

    .line 270
    .line 271
    new-instance v3, Lactp;

    .line 272
    .line 273
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 274
    .line 275
    .line 276
    move-result-object v2

    .line 277
    iget v6, v4, Loop;->f:I

    .line 278
    .line 279
    iget v4, v4, Loop;->e:I

    .line 280
    .line 281
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 286
    .line 287
    .line 288
    move-result-object v4

    .line 289
    invoke-direct {v3, v2, v6, v4}, Lactp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    goto :goto_6

    .line 293
    :cond_7
    new-instance v3, Labpf;

    .line 294
    .line 295
    new-instance v8, Labpj;

    .line 296
    .line 297
    invoke-direct {v8, v2}, Labpj;-><init>(I)V

    .line 298
    .line 299
    .line 300
    invoke-direct {v3, v8, v0}, Labpf;-><init>(Labpj;Z)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {v3}, Labpf;->r()I

    .line 304
    .line 305
    .line 306
    move-result v8

    .line 307
    sget-object v9, Loop;->a:Ljava/util/Map;

    .line 308
    .line 309
    invoke-interface {v9}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 310
    .line 311
    .line 312
    move-result-object v9

    .line 313
    invoke-interface {v9}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 314
    .line 315
    .line 316
    move-result-object v9

    .line 317
    :goto_5
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 318
    .line 319
    .line 320
    move-result v10

    .line 321
    if-eqz v10, :cond_9

    .line 322
    .line 323
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v10

    .line 327
    check-cast v10, Ljava/util/Map$Entry;

    .line 328
    .line 329
    invoke-interface {v10}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object v11

    .line 333
    check-cast v11, Lacxs;

    .line 334
    .line 335
    invoke-interface {v11, v3}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v11

    .line 339
    check-cast v11, Ljava/lang/Number;

    .line 340
    .line 341
    invoke-virtual {v11}, Ljava/lang/Number;->intValue()I

    .line 342
    .line 343
    .line 344
    move-result v11

    .line 345
    new-instance v12, Labpj;

    .line 346
    .line 347
    invoke-direct {v12, v11}, Labpj;-><init>(I)V

    .line 348
    .line 349
    .line 350
    iget-wide v13, v12, Labpj;->c:D

    .line 351
    .line 352
    invoke-static {v6, v7, v13, v14}, Lzzt;->c(DD)D

    .line 353
    .line 354
    .line 355
    move-result-wide v13

    .line 356
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    cmpl-double v10, v13, v17

    .line 360
    .line 361
    if-lez v10, :cond_8

    .line 362
    .line 363
    new-instance v3, Lactp;

    .line 364
    .line 365
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 366
    .line 367
    .line 368
    move-result-object v2

    .line 369
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 370
    .line 371
    .line 372
    move-result-object v4

    .line 373
    iget v6, v12, Labpj;->d:I

    .line 374
    .line 375
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 376
    .line 377
    .line 378
    move-result-object v6

    .line 379
    invoke-direct {v3, v2, v4, v6}, Lactp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 380
    .line 381
    .line 382
    goto :goto_6

    .line 383
    :cond_8
    goto :goto_5

    .line 384
    :cond_9
    iget v2, v4, Loop;->c:I

    .line 385
    .line 386
    iget v3, v4, Loop;->f:I

    .line 387
    .line 388
    iget v4, v4, Loop;->e:I

    .line 389
    .line 390
    new-instance v6, Lactp;

    .line 391
    .line 392
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 393
    .line 394
    .line 395
    move-result-object v2

    .line 396
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 397
    .line 398
    .line 399
    move-result-object v3

    .line 400
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 401
    .line 402
    .line 403
    move-result-object v4

    .line 404
    invoke-direct {v6, v2, v3, v4}, Lactp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 405
    .line 406
    .line 407
    move-object v3, v6

    .line 408
    :goto_6
    iget-object v2, v3, Lactp;->a:Ljava/lang/Object;

    .line 409
    .line 410
    check-cast v2, Ljava/lang/Number;

    .line 411
    .line 412
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 413
    .line 414
    .line 415
    move-result v7

    .line 416
    iget-object v2, v3, Lactp;->b:Ljava/lang/Object;

    .line 417
    .line 418
    check-cast v2, Ljava/lang/Number;

    .line 419
    .line 420
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 421
    .line 422
    .line 423
    move-result v10

    .line 424
    iget-object v2, v3, Lactp;->c:Ljava/lang/Object;

    .line 425
    .line 426
    check-cast v2, Ljava/lang/Number;

    .line 427
    .line 428
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 429
    .line 430
    .line 431
    move-result v9

    .line 432
    new-instance v2, Labpf;

    .line 433
    .line 434
    new-instance v3, Labpj;

    .line 435
    .line 436
    invoke-direct {v3, v7}, Labpj;-><init>(I)V

    .line 437
    .line 438
    .line 439
    invoke-direct {v2, v3, v0}, Labpf;-><init>(Labpj;Z)V

    .line 440
    .line 441
    .line 442
    sget-object v0, Loou;->af:Lomh;

    .line 443
    .line 444
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 445
    .line 446
    .line 447
    move-result-object v0

    .line 448
    const-string v3, "getValue(...)"

    .line 449
    .line 450
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    move-object v4, v0

    .line 454
    check-cast v4, Ljava/lang/String;

    .line 455
    .line 456
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 457
    .line 458
    .line 459
    move-result v0

    .line 460
    const/4 v6, 0x0

    .line 461
    if-eqz v0, :cond_b

    .line 462
    .line 463
    const-string v0, "#"

    .line 464
    .line 465
    const/4 v8, 0x0

    .line 466
    invoke-static {v4, v0, v8}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 467
    .line 468
    .line 469
    move-result v0

    .line 470
    if-eqz v0, :cond_a

    .line 471
    .line 472
    :try_start_0
    invoke-static {v4}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I

    .line 473
    .line 474
    .line 475
    move-result v0

    .line 476
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 477
    .line 478
    .line 479
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 480
    goto :goto_8

    .line 481
    :catch_0
    move-exception v0

    .line 482
    sget-object v2, Loqe;->a:Lxhg;

    .line 483
    .line 484
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 485
    .line 486
    .line 487
    move-result-object v2

    .line 488
    check-cast v2, Lxhd;

    .line 489
    .line 490
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 491
    .line 492
    .line 493
    move-result-object v0

    .line 494
    const/16 v2, 0x1a5

    .line 495
    .line 496
    const-string v8, "DecoratorAppearance.kt"

    .line 497
    .line 498
    const-string v11, "com/google/android/libraries/inputmethod/freecursor/DecoratorAppearance$Companion"

    .line 499
    .line 500
    const-string v12, "parseColor"

    .line 501
    .line 502
    invoke-interface {v0, v11, v12, v2, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 503
    .line 504
    .line 505
    move-result-object v0

    .line 506
    check-cast v0, Lxhd;

    .line 507
    .line 508
    const-string v2, "Invalid color string: %s"

    .line 509
    .line 510
    invoke-interface {v0, v2, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 511
    .line 512
    .line 513
    goto :goto_7

    .line 514
    :cond_a
    sget-object v0, Loop;->b:Ljava/util/Map;

    .line 515
    .line 516
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 517
    .line 518
    .line 519
    move-result-object v0

    .line 520
    check-cast v0, Lacxs;

    .line 521
    .line 522
    if-eqz v0, :cond_b

    .line 523
    .line 524
    invoke-interface {v0, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 525
    .line 526
    .line 527
    move-result-object v0

    .line 528
    check-cast v0, Ljava/lang/Integer;

    .line 529
    .line 530
    goto :goto_8

    .line 531
    :cond_b
    :goto_7
    move-object v0, v6

    .line 532
    :goto_8
    sget-object v2, Loou;->ae:Lomh;

    .line 533
    .line 534
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    move-result-object v2

    .line 538
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 539
    .line 540
    .line 541
    check-cast v2, Ljava/lang/Number;

    .line 542
    .line 543
    invoke-virtual {v2}, Ljava/lang/Number;->doubleValue()D

    .line 544
    .line 545
    .line 546
    move-result-wide v2

    .line 547
    const/4 v5, 0x1

    .line 548
    invoke-static {v2, v3, v1, v5}, Loqe;->d(DLandroid/content/Context;I)D

    .line 549
    .line 550
    .line 551
    move-result-wide v1

    .line 552
    invoke-static {v1, v2}, Ljava/lang/Double;->isNaN(D)Z

    .line 553
    .line 554
    .line 555
    move-result v3

    .line 556
    if-nez v3, :cond_12

    .line 557
    .line 558
    const-wide v3, 0x41dfffffffc00000L    # 2.147483647E9

    .line 559
    .line 560
    .line 561
    .line 562
    .line 563
    cmpl-double v3, v1, v3

    .line 564
    .line 565
    if-lez v3, :cond_c

    .line 566
    .line 567
    const v1, 0x7fffffff

    .line 568
    .line 569
    .line 570
    goto :goto_9

    .line 571
    :cond_c
    const-wide/high16 v3, -0x3e20000000000000L    # -2.147483648E9

    .line 572
    .line 573
    cmpg-double v3, v1, v3

    .line 574
    .line 575
    if-gez v3, :cond_d

    .line 576
    .line 577
    const/high16 v1, -0x80000000

    .line 578
    .line 579
    goto :goto_9

    .line 580
    :cond_d
    invoke-static {v1, v2}, Ljava/lang/Math;->round(D)J

    .line 581
    .line 582
    .line 583
    move-result-wide v1

    .line 584
    long-to-int v1, v1

    .line 585
    :goto_9
    move v12, v1

    .line 586
    move-object v1, v6

    .line 587
    new-instance v6, Loop;

    .line 588
    .line 589
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 590
    .line 591
    const/16 v3, 0x22

    .line 592
    .line 593
    if-lt v2, v3, :cond_10

    .line 594
    .line 595
    if-eqz p2, :cond_10

    .line 596
    .line 597
    invoke-static/range {p2 .. p2}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextAppearanceInfo;)Ljava/lang/String;

    .line 598
    .line 599
    .line 600
    move-result-object v2

    .line 601
    if-eqz v2, :cond_e

    .line 602
    .line 603
    invoke-static/range {p2 .. p2}, Low$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 604
    .line 605
    .line 606
    move-result v3

    .line 607
    invoke-static {v2, v3}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    .line 608
    .line 609
    .line 610
    move-result-object v2

    .line 611
    goto :goto_a

    .line 612
    :cond_e
    invoke-static/range {p2 .. p2}, Low$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 613
    .line 614
    .line 615
    move-result v2

    .line 616
    invoke-static {v2}, Landroid/graphics/Typeface;->defaultFromStyle(I)Landroid/graphics/Typeface;

    .line 617
    .line 618
    .line 619
    move-result-object v2

    .line 620
    :goto_a
    invoke-static/range {p2 .. p2}, Low$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/view/inputmethod/TextAppearanceInfo;)I

    .line 621
    .line 622
    .line 623
    move-result v3

    .line 624
    const/4 v4, -0x1

    .line 625
    const/4 v8, 0x0

    .line 626
    if-ne v3, v4, :cond_f

    .line 627
    .line 628
    invoke-static {v2, v8}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 629
    .line 630
    .line 631
    move-result-object v2

    .line 632
    goto :goto_b

    .line 633
    :cond_f
    invoke-static {v2, v3, v8}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface;IZ)Landroid/graphics/Typeface;

    .line 634
    .line 635
    .line 636
    move-result-object v2

    .line 637
    :goto_b
    const-string v3, "let(...)"

    .line 638
    .line 639
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 640
    .line 641
    .line 642
    goto :goto_c

    .line 643
    :cond_10
    sget-object v2, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    .line 644
    .line 645
    const-string v3, "DEFAULT"

    .line 646
    .line 647
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 648
    .line 649
    .line 650
    :goto_c
    move-object v8, v2

    .line 651
    if-gtz v12, :cond_11

    .line 652
    .line 653
    move-object v11, v1

    .line 654
    goto :goto_d

    .line 655
    :cond_11
    move-object v11, v0

    .line 656
    :goto_d
    invoke-direct/range {v6 .. v12}, Loop;-><init>(ILandroid/graphics/Typeface;IILjava/lang/Integer;I)V

    .line 657
    .line 658
    .line 659
    return-object v6

    .line 660
    :cond_12
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 661
    .line 662
    const-string v1, "Cannot round NaN value."

    .line 663
    .line 664
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 665
    .line 666
    .line 667
    throw v0
.end method

.method public static r(Landroid/graphics/PointF;Landroid/graphics/PointF;)F
    .locals 2

    .line 1
    iget v0, p0, Landroid/graphics/PointF;->x:F

    .line 2
    .line 3
    iget v1, p1, Landroid/graphics/PointF;->x:F

    .line 4
    .line 5
    sub-float/2addr v0, v1

    .line 6
    iget p0, p0, Landroid/graphics/PointF;->y:F

    .line 7
    .line 8
    iget p1, p1, Landroid/graphics/PointF;->y:F

    .line 9
    .line 10
    sub-float/2addr p0, p1

    .line 11
    float-to-double v0, v0

    .line 12
    float-to-double p0, p0

    .line 13
    invoke-static {v0, v1, p0, p1}, Ljava/lang/Math;->hypot(DD)D

    .line 14
    .line 15
    .line 16
    move-result-wide p0

    .line 17
    double-to-float p0, p0

    .line 18
    return p0
.end method

.method public static synthetic s(Laawz;)Lons;
    .locals 1

    .line 1
    const-string v0, "builder"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lons;

    .line 7
    .line 8
    invoke-direct {v0, p0}, Lons;-><init>(Laawz;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method public static t([B)Labao;
    .locals 4

    .line 1
    :try_start_0
    sget-object v0, Labao;->a:Labao;

    .line 2
    .line 3
    invoke-static {v0, p0}, Laaxe;->u(Laaxe;[B)Laaxe;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Labao;

    .line 8
    .line 9
    const-string v2, "parseFrom(...)"

    .line 10
    .line 11
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    iget-object v2, v1, Labao;->b:Laaxl;

    .line 15
    .line 16
    const-string v3, "getElementList(...)"

    .line 17
    .line 18
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-nez v3, :cond_0

    .line 26
    .line 27
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v3, Labao;

    .line 37
    .line 38
    invoke-virtual {v3}, Labao;->b()V

    .line 39
    .line 40
    .line 41
    iget-object v3, v3, Labao;->b:Laaxl;

    .line 42
    .line 43
    invoke-static {v2, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Labao;

    .line 51
    .line 52
    invoke-virtual {v0}, Laavp;->j()[B

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-static {v0, p0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 57
    .line 58
    .line 59
    move-result p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 60
    if-nez p0, :cond_1

    .line 61
    .line 62
    :catch_0
    :cond_0
    const/4 v1, 0x0

    .line 63
    :cond_1
    return-object v1
.end method

.method public static u([B)Labap;
    .locals 4

    .line 1
    :try_start_0
    sget-object v0, Labap;->a:Labap;

    .line 2
    .line 3
    invoke-static {v0, p0}, Laaxe;->u(Laaxe;[B)Laaxe;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Labap;

    .line 8
    .line 9
    const-string v2, "parseFrom(...)"

    .line 10
    .line 11
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    iget-object v2, v1, Labap;->b:Laaxo;

    .line 15
    .line 16
    const-string v3, "getElementList(...)"

    .line 17
    .line 18
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-nez v3, :cond_0

    .line 26
    .line 27
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v3, Labap;

    .line 37
    .line 38
    invoke-virtual {v3}, Labap;->b()V

    .line 39
    .line 40
    .line 41
    iget-object v3, v3, Labap;->b:Laaxo;

    .line 42
    .line 43
    invoke-static {v2, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Labap;

    .line 51
    .line 52
    invoke-virtual {v0}, Laavp;->j()[B

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-static {v0, p0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 57
    .line 58
    .line 59
    move-result p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 60
    if-nez p0, :cond_1

    .line 61
    .line 62
    :catch_0
    :cond_0
    const/4 v1, 0x0

    .line 63
    :cond_1
    return-object v1
.end method

.method public static v([B)Labaq;
    .locals 7

    .line 1
    const-string v0, "getElementList(...)"

    .line 2
    .line 3
    :try_start_0
    sget-object v1, Labaq;->a:Labaq;

    .line 4
    .line 5
    invoke-static {v1, p0}, Laaxe;->u(Laaxe;[B)Laaxe;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Labaq;

    .line 10
    .line 11
    const-string v3, "parseFrom(...)"

    .line 12
    .line 13
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-object v3, v2, Labaq;->b:Laaxu;

    .line 17
    .line 18
    invoke-static {v3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    if-nez v4, :cond_5

    .line 26
    .line 27
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-virtual {v1}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v4, Labaq;

    .line 37
    .line 38
    invoke-virtual {v4}, Labaq;->b()V

    .line 39
    .line 40
    .line 41
    iget-object v4, v4, Labaq;->b:Laaxu;

    .line 42
    .line 43
    invoke-static {v3, v4}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Labaq;

    .line 51
    .line 52
    invoke-virtual {v1}, Laavp;->j()[B

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    invoke-static {v1, p0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_5

    .line 61
    .line 62
    iget-object p0, v2, Labaq;->b:Laaxu;

    .line 63
    .line 64
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    instance-of v1, p0, Ljava/util/Collection;

    .line 68
    .line 69
    const/4 v3, 0x0

    .line 70
    if-eqz v1, :cond_0

    .line 71
    .line 72
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    if-nez v1, :cond_2

    .line 77
    .line 78
    :cond_0
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    if-eqz v1, :cond_2

    .line 87
    .line 88
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    check-cast v1, Ljava/lang/String;

    .line 93
    .line 94
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    if-lez v4, :cond_5

    .line 102
    .line 103
    move v4, v3

    .line 104
    :goto_1
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 105
    .line 106
    .line 107
    move-result v5

    .line 108
    if-ge v4, v5, :cond_1

    .line 109
    .line 110
    invoke-interface {v1, v4}, Ljava/lang/CharSequence;->charAt(I)C

    .line 111
    .line 112
    .line 113
    move-result v5

    .line 114
    invoke-static {v5}, Ljava/lang/Character;->isISOControl(C)Z

    .line 115
    .line 116
    .line 117
    move-result v6

    .line 118
    if-nez v6, :cond_5

    .line 119
    .line 120
    const v6, 0xfffd

    .line 121
    .line 122
    .line 123
    if-eq v5, v6, :cond_5

    .line 124
    .line 125
    add-int/lit8 v4, v4, 0x1

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_1
    goto :goto_0

    .line 129
    :cond_2
    iget-object p0, v2, Labaq;->b:Laaxu;

    .line 130
    .line 131
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    instance-of v0, p0, Ljava/util/Collection;

    .line 135
    .line 136
    if-eqz v0, :cond_3

    .line 137
    .line 138
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 139
    .line 140
    .line 141
    move-result v0

    .line 142
    if-nez v0, :cond_5

    .line 143
    .line 144
    :cond_3
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 149
    .line 150
    .line 151
    move-result v0

    .line 152
    if-eqz v0, :cond_5

    .line 153
    .line 154
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    check-cast v0, Ljava/lang/String;

    .line 159
    .line 160
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    move v1, v3

    .line 164
    :goto_3
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 165
    .line 166
    .line 167
    move-result v4

    .line 168
    if-ge v1, v4, :cond_4

    .line 169
    .line 170
    invoke-interface {v0, v1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 171
    .line 172
    .line 173
    move-result v4

    .line 174
    invoke-static {v4}, Ljava/lang/Character;->isLetterOrDigit(C)Z

    .line 175
    .line 176
    .line 177
    move-result v4
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 178
    if-nez v4, :cond_6

    .line 179
    .line 180
    add-int/lit8 v1, v1, 0x1

    .line 181
    .line 182
    goto :goto_3

    .line 183
    :cond_4
    goto :goto_2

    .line 184
    :catch_0
    :cond_5
    const/4 v2, 0x0

    .line 185
    :cond_6
    return-object v2
.end method

.method public static w(Ljava/lang/Object;)Ljava/lang/String;
    .locals 10

    .line 1
    const-string v0, "value"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    instance-of v0, p0, [B

    .line 7
    .line 8
    if-eqz v0, :cond_4

    .line 9
    .line 10
    check-cast p0, [B

    .line 11
    .line 12
    const-string v0, "bytes"

    .line 13
    .line 14
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    array-length v0, p0

    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    const-string p0, "[]"

    .line 21
    .line 22
    return-object p0

    .line 23
    :cond_0
    invoke-static {p0}, Lkwf;->v([B)Labaq;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const/16 v1, 0x5d

    .line 28
    .line 29
    const-string v2, "["

    .line 30
    .line 31
    const-string v3, "getElementList(...)"

    .line 32
    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    iget-object v4, v0, Labaq;->b:Laaxu;

    .line 36
    .line 37
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const/4 v8, 0x0

    .line 41
    const/16 v9, 0x3e

    .line 42
    .line 43
    const-string v5, ", "

    .line 44
    .line 45
    const/4 v6, 0x0

    .line 46
    const/4 v7, 0x0

    .line 47
    invoke-static/range {v4 .. v9}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    new-instance v0, Ljava/lang/StringBuilder;

    .line 52
    .line 53
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_0

    .line 67
    :cond_1
    invoke-static {p0}, Lkwf;->t([B)Labao;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    if-eqz v0, :cond_2

    .line 72
    .line 73
    iget-object v4, v0, Labao;->b:Laaxl;

    .line 74
    .line 75
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    const/4 v8, 0x0

    .line 79
    const/16 v9, 0x3e

    .line 80
    .line 81
    const-string v5, ", "

    .line 82
    .line 83
    const/4 v6, 0x0

    .line 84
    const/4 v7, 0x0

    .line 85
    invoke-static/range {v4 .. v9}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    new-instance v0, Ljava/lang/StringBuilder;

    .line 90
    .line 91
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    goto :goto_0

    .line 105
    :cond_2
    invoke-static {p0}, Lkwf;->u([B)Labap;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    if-eqz v0, :cond_3

    .line 110
    .line 111
    iget-object v4, v0, Labap;->b:Laaxo;

    .line 112
    .line 113
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    const/4 v8, 0x0

    .line 117
    const/16 v9, 0x3e

    .line 118
    .line 119
    const-string v5, ", "

    .line 120
    .line 121
    const/4 v6, 0x0

    .line 122
    const/4 v7, 0x0

    .line 123
    invoke-static/range {v4 .. v9}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    new-instance v0, Ljava/lang/StringBuilder;

    .line 128
    .line 129
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 133
    .line 134
    .line 135
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    goto :goto_0

    .line 143
    :cond_3
    sget-object v0, Lxnn;->d:Lxnn;

    .line 144
    .line 145
    invoke-virtual {v0, p0}, Lxnn;->j([B)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    goto :goto_0

    .line 150
    :cond_4
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    :goto_0
    return-object p0
.end method

.method public static x(Landroid/content/Context;ZLjava/lang/String;)Llsl;
    .locals 1

    .line 1
    xor-int/lit8 v0, p1, 0x1

    .line 2
    .line 3
    invoke-static {p0, p1, v0}, Lkwf;->y(Landroid/content/Context;ZZ)Llsl;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    iput-object p2, p0, Llsl;->b:Ljava/lang/String;

    .line 8
    .line 9
    return-object p0
.end method

.method public static y(Landroid/content/Context;ZZ)Llsl;
    .locals 2

    .line 1
    invoke-static {p0}, Lncg;->a(Landroid/content/Context;)Lnch;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Llsl;

    .line 6
    .line 7
    invoke-direct {v1, p0}, Llsl;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    iput-boolean p1, v1, Llsl;->c:Z

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    const-string p0, "anonymous"

    .line 15
    .line 16
    iput-object p0, v1, Llsl;->a:Ljava/lang/String;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-interface {v0}, Lnch;->b()Lnci;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    iget-object p0, p0, Lnci;->a:Lnbs;

    .line 26
    .line 27
    iget-object p0, p0, Lnbs;->a:Ljava/util/List;

    .line 28
    .line 29
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    if-nez p1, :cond_1

    .line 34
    .line 35
    const/4 p1, 0x0

    .line 36
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    check-cast p0, Llfc;

    .line 41
    .line 42
    iget-object p0, p0, Llfc;->c:Ljava/lang/String;

    .line 43
    .line 44
    iput-object p0, v1, Llsl;->a:Ljava/lang/String;

    .line 45
    .line 46
    if-eqz p2, :cond_1

    .line 47
    .line 48
    new-instance p0, Loly;

    .line 49
    .line 50
    invoke-direct {p0}, Loly;-><init>()V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v1, p0}, Llsl;->b(Lppj;)V

    .line 54
    .line 55
    .line 56
    :cond_1
    :goto_0
    return-object v1
.end method

.method public static z(Landroid/content/Context;Llsl;)V
    .locals 2

    .line 1
    invoke-static {p0}, Lpna;->d(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Llsi;->a:Lktq;

    .line 8
    .line 9
    new-instance v0, Lmfl;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-direct {v0, p0, v1, v1}, Lmfl;-><init>(Landroid/content/Context;[B[B)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p1}, Llsl;->a()Llsm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {v0, p0}, Lmfl;->e(Llsm;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method


# virtual methods
.method public final g(Lmnd;)Lmnh;
    .locals 3

    .line 1
    new-instance v0, Lmnh;

    .line 2
    .line 3
    new-instance v1, Labql;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, v2, v2}, Labql;-><init>([S[B)V

    .line 7
    .line 8
    .line 9
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    invoke-direct {v0, v1, p1, v2}, Lmnh;-><init>(Labql;Lmnd;Lmng;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method
