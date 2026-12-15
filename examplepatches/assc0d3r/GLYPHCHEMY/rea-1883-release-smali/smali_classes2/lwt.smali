.class public final Llwt;
.super Leml;
.source "PG"

# interfaces
.implements Llwu;


# instance fields
.field final synthetic a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;


# direct methods
.method public constructor <init>(Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llwt;->a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    .line 5
    .line 6
    const-string p1, "com.google.android.gms.learning.dynamite.training.IInAppTrainingController"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 18

    .line 1
    move/from16 v0, p1

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const-string v3, "com.google.android.gms.learning.dynamite.training.IInAppTrainingResultCallback"

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    if-eq v0, v1, :cond_a

    .line 9
    .line 10
    const/4 v1, 0x3

    .line 11
    if-eq v0, v1, :cond_9

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    if-eq v0, v1, :cond_6

    .line 15
    .line 16
    const/4 v1, 0x6

    .line 17
    if-eq v0, v1, :cond_5

    .line 18
    .line 19
    const/4 v1, 0x7

    .line 20
    if-eq v0, v1, :cond_0

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    return v2

    .line 24
    :cond_0
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v6

    .line 28
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v7

    .line 32
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v8

    .line 36
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readInt()I

    .line 37
    .line 38
    .line 39
    move-result v9

    .line 40
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    if-nez v0, :cond_1

    .line 45
    .line 46
    move-object v10, v4

    .line 47
    goto :goto_1

    .line 48
    :cond_1
    invoke-interface {v0, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    instance-of v3, v1, Llwx;

    .line 53
    .line 54
    if-eqz v3, :cond_2

    .line 55
    .line 56
    check-cast v1, Llwx;

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_2
    new-instance v1, Llwv;

    .line 60
    .line 61
    invoke-direct {v1, v0}, Llwv;-><init>(Landroid/os/IBinder;)V

    .line 62
    .line 63
    .line 64
    :goto_0
    move-object v10, v1

    .line 65
    :goto_1
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readLong()J

    .line 66
    .line 67
    .line 68
    move-result-wide v11

    .line 69
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 70
    .line 71
    .line 72
    move-result-object v13

    .line 73
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    if-eqz v0, :cond_4

    .line 78
    .line 79
    const-string v1, "com.google.android.gms.learning.dynamite.proxy.IExampleStoreProxy"

    .line 80
    .line 81
    invoke-interface {v0, v1}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    instance-of v3, v1, Llvw;

    .line 86
    .line 87
    if-eqz v3, :cond_3

    .line 88
    .line 89
    move-object v4, v1

    .line 90
    check-cast v4, Llvw;

    .line 91
    .line 92
    goto :goto_2

    .line 93
    :cond_3
    new-instance v4, Llvu;

    .line 94
    .line 95
    invoke-direct {v4, v0}, Llvu;-><init>(Landroid/os/IBinder;)V

    .line 96
    .line 97
    .line 98
    :cond_4
    :goto_2
    move-object v14, v4

    .line 99
    invoke-static/range {p2 .. p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 100
    .line 101
    .line 102
    move-object/from16 v5, p0

    .line 103
    .line 104
    invoke-virtual/range {v5 .. v14}, Llwt;->h(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILlwx;J[BLlvw;)V

    .line 105
    .line 106
    .line 107
    return v2

    .line 108
    :cond_5
    invoke-virtual/range {p3 .. p3}, Landroid/os/Parcel;->writeNoException()V

    .line 109
    .line 110
    .line 111
    sget v0, Lemm;->a:I

    .line 112
    .line 113
    move-object/from16 v0, p3

    .line 114
    .line 115
    invoke-virtual {v0, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 116
    .line 117
    .line 118
    return v2

    .line 119
    :cond_6
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v6

    .line 123
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 124
    .line 125
    .line 126
    move-result-object v7

    .line 127
    invoke-static/range {p2 .. p2}, Lemm;->e(Landroid/os/Parcel;)Z

    .line 128
    .line 129
    .line 130
    move-result v8

    .line 131
    invoke-static/range {p2 .. p2}, Lemm;->e(Landroid/os/Parcel;)Z

    .line 132
    .line 133
    .line 134
    move-result v9

    .line 135
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 136
    .line 137
    .line 138
    move-result-object v10

    .line 139
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    if-eqz v0, :cond_8

    .line 144
    .line 145
    invoke-interface {v0, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 146
    .line 147
    .line 148
    move-result-object v1

    .line 149
    instance-of v3, v1, Llwx;

    .line 150
    .line 151
    if-eqz v3, :cond_7

    .line 152
    .line 153
    move-object v4, v1

    .line 154
    check-cast v4, Llwx;

    .line 155
    .line 156
    goto :goto_3

    .line 157
    :cond_7
    new-instance v4, Llwv;

    .line 158
    .line 159
    invoke-direct {v4, v0}, Llwv;-><init>(Landroid/os/IBinder;)V

    .line 160
    .line 161
    .line 162
    :cond_8
    :goto_3
    move-object v11, v4

    .line 163
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readLong()J

    .line 164
    .line 165
    .line 166
    move-result-wide v12

    .line 167
    invoke-static/range {p2 .. p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 168
    .line 169
    .line 170
    move-object/from16 v5, p0

    .line 171
    .line 172
    invoke-virtual/range {v5 .. v13}, Llwt;->g(Ljava/lang/String;[BZZ[BLlwx;J)V

    .line 173
    .line 174
    .line 175
    goto :goto_5

    .line 176
    :cond_9
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readLong()J

    .line 177
    .line 178
    .line 179
    move-result-wide v0

    .line 180
    invoke-static/range {p2 .. p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 181
    .line 182
    .line 183
    move-object/from16 v5, p0

    .line 184
    .line 185
    invoke-virtual {v5, v0, v1}, Llwt;->e(J)V

    .line 186
    .line 187
    .line 188
    goto :goto_5

    .line 189
    :cond_a
    move-object/from16 v5, p0

    .line 190
    .line 191
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object v6

    .line 195
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object v7

    .line 199
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v8

    .line 203
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readInt()I

    .line 204
    .line 205
    .line 206
    move-result v9

    .line 207
    invoke-static/range {p2 .. p2}, Lemm;->e(Landroid/os/Parcel;)Z

    .line 208
    .line 209
    .line 210
    move-result v10

    .line 211
    invoke-static/range {p2 .. p2}, Lemm;->e(Landroid/os/Parcel;)Z

    .line 212
    .line 213
    .line 214
    move-result v11

    .line 215
    invoke-static/range {p2 .. p2}, Lemm;->e(Landroid/os/Parcel;)Z

    .line 216
    .line 217
    .line 218
    move-result v12

    .line 219
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 220
    .line 221
    .line 222
    move-result-object v13

    .line 223
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    if-eqz v0, :cond_c

    .line 228
    .line 229
    invoke-interface {v0, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    instance-of v3, v1, Llwx;

    .line 234
    .line 235
    if-eqz v3, :cond_b

    .line 236
    .line 237
    move-object v4, v1

    .line 238
    check-cast v4, Llwx;

    .line 239
    .line 240
    goto :goto_4

    .line 241
    :cond_b
    new-instance v4, Llwv;

    .line 242
    .line 243
    invoke-direct {v4, v0}, Llwv;-><init>(Landroid/os/IBinder;)V

    .line 244
    .line 245
    .line 246
    :cond_c
    :goto_4
    move-object v14, v4

    .line 247
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->readLong()J

    .line 248
    .line 249
    .line 250
    move-result-wide v15

    .line 251
    invoke-virtual/range {p2 .. p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 252
    .line 253
    .line 254
    move-result-object v17

    .line 255
    invoke-static/range {p2 .. p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual/range {v5 .. v17}, Llwt;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZZZ[BLlwx;J[B)V

    .line 259
    .line 260
    .line 261
    :goto_5
    return v2
.end method

.method public final e(J)V
    .locals 0

    .line 1
    iget-object p0, p0, Llwt;->a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c(J)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZZZ[BLlwx;J[B)V
    .locals 11

    .line 1
    iget-object v0, p0, Llwt;->a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    iget-object p0, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    invoke-interface {p0}, Llty;->aS()Z

    move-result p0

    const/4 v1, 0x1

    if-nez p0, :cond_0

    iget-object p0, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    iget-object v2, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->e:Ljava/lang/String;

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v2, 0x2f

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    .line 2
    invoke-static {v2, p2}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    .line 3
    invoke-interface {p0, v2}, Llty;->an(Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_0

    const/4 p0, 0x0

    goto :goto_0

    :cond_0
    move p0, v1

    .line 4
    :goto_0
    sget-object v2, Lufk;->a:Lufk;

    .line 5
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    xor-int/2addr p0, v1

    .line 6
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 7
    check-cast v1, Lufk;

    iput-boolean p0, v1, Lufk;->d:Z

    .line 8
    invoke-static/range {p5 .. p5}, Laavw;->b(Z)Laavw;

    move-result-object p0

    .line 9
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 10
    check-cast v1, Lufk;

    .line 11
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p0, v1, Lufk;->g:Laavw;

    iget p0, v1, Lufk;->b:I

    or-int/lit8 p0, p0, 0x2

    iput p0, v1, Lufk;->b:I

    .line 12
    invoke-virtual {v2}, Laawz;->O()V

    iget-object p0, v2, Laawz;->b:Laaxe;

    .line 13
    check-cast p0, Lufk;

    move/from16 v1, p6

    iput-boolean v1, p0, Lufk;->e:Z

    .line 14
    invoke-virtual {v2}, Laawz;->O()V

    iget-object p0, v2, Laawz;->b:Laaxe;

    .line 15
    check-cast p0, Lufk;

    move/from16 v1, p7

    iput-boolean v1, p0, Lufk;->f:Z

    .line 16
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object p0

    move-object v5, p0

    check-cast v5, Lufk;

    invoke-static {p4}, Luff;->b(I)Luff;

    move-result-object v4

    move-object v1, p1

    move-object v2, p2

    move-object v3, p3

    move-object/from16 v6, p8

    move-object/from16 v7, p9

    move-wide/from16 v8, p10

    move-object/from16 v10, p12

    .line 17
    invoke-virtual/range {v0 .. v10}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->runFlTraining(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Luff;Lufk;[BLlwx;J[B)V

    return-void
.end method

.method public final g(Ljava/lang/String;[BZZ[BLlwx;J)V
    .locals 12

    .line 1
    iget-object v0, p0, Llwt;->a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    .line 2
    .line 3
    iget-object p0, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 4
    .line 5
    invoke-interface {p0}, Llty;->aS()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    const/4 v1, 0x0

    .line 10
    const/4 v11, 0x1

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    iget-object p0, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 14
    .line 15
    iget-object v2, v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->e:Ljava/lang/String;

    .line 16
    .line 17
    new-instance v3, Ljava/lang/StringBuilder;

    .line 18
    .line 19
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    const/16 v2, 0x2f

    .line 26
    .line 27
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    const-string v3, ""

    .line 38
    .line 39
    invoke-static {v2, v3}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-interface {p0, v2}, Llty;->an(Ljava/lang/String;)Z

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    if-nez p0, :cond_0

    .line 48
    .line 49
    move p0, v1

    .line 50
    goto :goto_0

    .line 51
    :cond_0
    move p0, v11

    .line 52
    :goto_0
    sget-object v2, Lufk;->a:Lufk;

    .line 53
    .line 54
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    xor-int/2addr p0, v11

    .line 59
    invoke-virtual {v2}, Laawz;->O()V

    .line 60
    .line 61
    .line 62
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 63
    .line 64
    check-cast v3, Lufk;

    .line 65
    .line 66
    iput-boolean p0, v3, Lufk;->d:Z

    .line 67
    .line 68
    invoke-static {p3}, Laavw;->b(Z)Laavw;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-virtual {v2}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object p3, v2, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast p3, Lufk;

    .line 78
    .line 79
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    iput-object p0, p3, Lufk;->g:Laavw;

    .line 83
    .line 84
    iget p0, p3, Lufk;->b:I

    .line 85
    .line 86
    or-int/lit8 p0, p0, 0x2

    .line 87
    .line 88
    iput p0, p3, Lufk;->b:I

    .line 89
    .line 90
    invoke-virtual {v2}, Laawz;->O()V

    .line 91
    .line 92
    .line 93
    iget-object p0, v2, Laawz;->b:Laaxe;

    .line 94
    .line 95
    check-cast p0, Lufk;

    .line 96
    .line 97
    move/from16 p3, p4

    .line 98
    .line 99
    iput-boolean p3, p0, Lufk;->e:Z

    .line 100
    .line 101
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    move-object v4, p0

    .line 106
    check-cast v4, Lufk;

    .line 107
    .line 108
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    sget-object p3, Lufi;->a:Lufi;

    .line 113
    .line 114
    invoke-static {p3, p2, p0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    check-cast p0, Lufi;

    .line 119
    .line 120
    invoke-static {p0}, Lqua;->u(Lufi;)Llxp;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    const-string v3, ""

    .line 125
    .line 126
    new-array v9, v1, [B

    .line 127
    .line 128
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 129
    .line 130
    .line 131
    move-result-object v10

    .line 132
    move-object v1, p1

    .line 133
    move-object/from16 v5, p5

    .line 134
    .line 135
    move-object/from16 v6, p6

    .line 136
    .line 137
    move-wide/from16 v7, p7

    .line 138
    .line 139
    invoke-virtual/range {v0 .. v10}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->e(Ljava/lang/String;Llxp;Ljava/lang/String;Lufk;[BLlwx;J[BLj$/util/Optional;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 140
    .line 141
    .line 142
    goto :goto_1

    .line 143
    :catch_0
    new-instance p0, Llxc;

    .line 144
    .line 145
    move-object/from16 v6, p6

    .line 146
    .line 147
    invoke-direct {p0, v6, v11}, Llxc;-><init>(Llwx;I)V

    .line 148
    .line 149
    .line 150
    move-wide/from16 v7, p7

    .line 151
    .line 152
    invoke-virtual {v0, v7, v8, p0}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d(JLlxf;)V

    .line 153
    .line 154
    .line 155
    :goto_1
    return-void
.end method

.method public final h(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILlwx;J[BLlvw;)V
    .locals 11

    .line 1
    invoke-static {p4}, Luff;->b(I)Luff;

    .line 2
    .line 3
    .line 4
    move-result-object p4

    .line 5
    invoke-static {p2, p4}, Lppj;->y(Ljava/lang/String;Luff;)Llxp;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    sget-object p2, Lufk;->a:Lufk;

    .line 10
    .line 11
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    invoke-virtual {p2}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object p4, p2, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast p4, Lufk;

    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    iput-boolean v0, p4, Lufk;->d:Z

    .line 24
    .line 25
    invoke-static {v0}, Laavw;->b(Z)Laavw;

    .line 26
    .line 27
    .line 28
    move-result-object p4

    .line 29
    invoke-virtual {p2}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v1, p2, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v1, Lufk;

    .line 35
    .line 36
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    iput-object p4, v1, Lufk;->g:Laavw;

    .line 40
    .line 41
    iget p4, v1, Lufk;->b:I

    .line 42
    .line 43
    or-int/lit8 p4, p4, 0x2

    .line 44
    .line 45
    iput p4, v1, Lufk;->b:I

    .line 46
    .line 47
    invoke-virtual {p2}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object p4, p2, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast p4, Lufk;

    .line 53
    .line 54
    iput-boolean v0, p4, Lufk;->e:Z

    .line 55
    .line 56
    invoke-virtual {p2}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object p4, p2, Laawz;->b:Laaxe;

    .line 60
    .line 61
    check-cast p4, Lufk;

    .line 62
    .line 63
    iput-boolean v0, p4, Lufk;->f:Z

    .line 64
    .line 65
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    move-object v4, p2

    .line 70
    check-cast v4, Lufk;

    .line 71
    .line 72
    iget-object p0, p0, Llwt;->a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    .line 73
    .line 74
    new-array v5, v0, [B

    .line 75
    .line 76
    invoke-static/range {p9 .. p9}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 77
    .line 78
    .line 79
    move-result-object v10

    .line 80
    move-object v0, p0

    .line 81
    move-object v1, p1

    .line 82
    move-object v3, p3

    .line 83
    move-object/from16 v6, p5

    .line 84
    .line 85
    move-wide/from16 v7, p6

    .line 86
    .line 87
    move-object/from16 v9, p8

    .line 88
    .line 89
    invoke-virtual/range {v0 .. v10}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->e(Ljava/lang/String;Llxp;Ljava/lang/String;Lufk;[BLlwx;J[BLj$/util/Optional;)V

    .line 90
    .line 91
    .line 92
    return-void
.end method

.method public final i()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
