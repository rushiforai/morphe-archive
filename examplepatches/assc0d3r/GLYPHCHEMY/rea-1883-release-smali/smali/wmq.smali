.class abstract Lwmq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwnp;


# instance fields
.field private final a:Lwnp;

.field private final b:Ljava/util/UUID;

.field private final c:Ljava/lang/String;

.field private d:Ljava/lang/String;

.field private e:Ljava/lang/Thread;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/util/UUID;Ljava/lang/String;Lwno;)V
    .locals 0

    .line 35
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwmq;->c:Ljava/lang/String;

    const/4 p1, 0x0

    iput-object p1, p0, Lwmq;->a:Lwnp;

    iput-object p2, p0, Lwmq;->b:Ljava/util/UUID;

    iput-object p3, p0, Lwmq;->d:Ljava/lang/String;

    iget-object p1, p4, Lwno;->c:Ljava/lang/Object;

    .line 36
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    move-result-object p1

    iput-object p1, p0, Lwmq;->e:Ljava/lang/Thread;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lwnp;Lwno;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwmq;->c:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lwmq;->a:Lwnp;

    .line 7
    .line 8
    invoke-interface {p2}, Lwnp;->f()Ljava/util/UUID;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iput-object p1, p0, Lwmq;->b:Ljava/util/UUID;

    .line 13
    .line 14
    instance-of p1, p2, Lwmq;

    .line 15
    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    check-cast p2, Lwmq;

    .line 19
    .line 20
    iget-object p1, p2, Lwmq;->d:Ljava/lang/String;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p1, 0x0

    .line 24
    :goto_0
    iput-object p1, p0, Lwmq;->d:Ljava/lang/String;

    .line 25
    .line 26
    iget-object p1, p3, Lwno;->c:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    iput-object p1, p0, Lwmq;->e:Ljava/lang/Thread;

    .line 33
    .line 34
    return-void
.end method

.method public static jp(Ljava/util/UUID;)Ljava/lang/String;
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/util/UUID;->getLeastSignificantBits()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const/4 p0, 0x1

    .line 6
    ushr-long/2addr v0, p0

    .line 7
    const/16 p0, 0x24

    .line 8
    .line 9
    invoke-static {v0, v1, p0}, Ljava/lang/Long;->toString(JI)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const-string v0, "tk-trace-id: "

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method


# virtual methods
.method public final a()Lwnp;
    .locals 0

    .line 1
    iget-object p0, p0, Lwmq;->a:Lwnp;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lwmq;->c:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final close()V
    .locals 4

    .line 1
    sget-object v0, Lwmz;->c:Lwmy;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwmy;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lwno;

    .line 8
    .line 9
    iget-object v1, v0, Lwno;->b:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    if-ne p0, v1, :cond_0

    .line 14
    .line 15
    invoke-interface {v1}, Lwnp;->a()Lwnp;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget-object v2, v0, Lwno;->c:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-static {v0, v1}, Lwmz;->c(Lwno;Lwnp;)Lwnp;

    .line 22
    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    iput-object v0, p0, Lwmq;->e:Ljava/lang/Thread;

    .line 26
    .line 27
    return-void

    .line 28
    :cond_0
    invoke-interface {p0}, Lwnp;->c()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-interface {v1}, Lwnp;->c()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    new-instance v1, Lwmx;

    .line 37
    .line 38
    new-instance v2, Ljava/lang/StringBuilder;

    .line 39
    .line 40
    const-string v3, "Tried to end span "

    .line 41
    .line 42
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    const-string p0, ", but that span is not the current span. The current span is "

    .line 49
    .line 50
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    const/16 p0, 0x2e

    .line 57
    .line 58
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-direct {v1, p0}, Lwmx;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw v1

    .line 69
    :cond_1
    invoke-interface {p0}, Lwnp;->c()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    new-instance v0, Lwmw;

    .line 74
    .line 75
    new-instance v1, Ljava/lang/StringBuilder;

    .line 76
    .line 77
    const-string v2, "Tried to end ["

    .line 78
    .line 79
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    const-string p0, "], but no trace was active. This is caused by mismatched or missing calls to beginSpan."

    .line 86
    .line 87
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 88
    .line 89
    .line 90
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    invoke-direct {v0, p0}, Lwmw;-><init>(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    throw v0
.end method

.method public final d()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object v0, p0, Lwmq;->d:Ljava/lang/String;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lwmq;->a:Lwnp;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-interface {v0}, Lwnp;->d()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v0, p0, Lwmq;->b:Ljava/util/UUID;

    .line 15
    .line 16
    invoke-static {v0}, Lwmq;->jp(Ljava/util/UUID;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    :goto_0
    iput-object v0, p0, Lwmq;->d:Ljava/lang/String;

    .line 21
    .line 22
    :cond_1
    return-object v0
.end method

.method public final e()Ljava/lang/Thread;
    .locals 0

    .line 1
    iget-object p0, p0, Lwmq;->e:Ljava/lang/Thread;

    .line 2
    .line 3
    return-object p0
.end method

.method public final f()Ljava/util/UUID;
    .locals 0

    .line 1
    iget-object p0, p0, Lwmq;->b:Ljava/util/UUID;

    .line 2
    .line 3
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 20

    .line 1
    sget-object v0, Lwmz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    const/4 v2, 0x0

    .line 4
    const/4 v3, 0x0

    .line 5
    move-object/from16 v1, p0

    .line 6
    .line 7
    :goto_0
    if-eqz v1, :cond_1

    .line 8
    .line 9
    add-int/lit8 v2, v2, 0x1

    .line 10
    .line 11
    invoke-interface {v1}, Lwnp;->c()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    add-int/2addr v3, v4

    .line 20
    invoke-interface {v1}, Lwnp;->a()Lwnp;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    add-int/lit8 v3, v3, 0x4

    .line 27
    .line 28
    :cond_0
    goto :goto_0

    .line 29
    :cond_1
    const/16 v1, 0xfa

    .line 30
    .line 31
    const/4 v4, 0x4

    .line 32
    const-string v5, " -> "

    .line 33
    .line 34
    if-le v2, v1, :cond_1b

    .line 35
    .line 36
    add-int/lit8 v1, v2, -0x1

    .line 37
    .line 38
    new-array v6, v2, [Ljava/lang/String;

    .line 39
    .line 40
    move-object/from16 v7, p0

    .line 41
    .line 42
    :goto_1
    if-ltz v1, :cond_2

    .line 43
    .line 44
    invoke-interface {v7}, Lwnp;->c()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v8

    .line 48
    aput-object v8, v6, v1

    .line 49
    .line 50
    invoke-interface {v7}, Lwnp;->a()Lwnp;

    .line 51
    .line 52
    .line 53
    move-result-object v7

    .line 54
    add-int/lit8 v1, v1, -0x1

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_2
    new-instance v1, Lwza;

    .line 58
    .line 59
    invoke-direct {v1, v4}, Lwza;-><init>(I)V

    .line 60
    .line 61
    .line 62
    invoke-static {v6}, Lxaf;->o([Ljava/lang/Object;)Lxaf;

    .line 63
    .line 64
    .line 65
    move-result-object v7

    .line 66
    invoke-virtual {v7}, Lxaf;->k()Lxfo;

    .line 67
    .line 68
    .line 69
    move-result-object v7

    .line 70
    const/4 v8, 0x0

    .line 71
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v9

    .line 75
    if-eqz v9, :cond_3

    .line 76
    .line 77
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v9

    .line 81
    add-int/lit8 v10, v8, 0x1

    .line 82
    .line 83
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 84
    .line 85
    .line 86
    move-result-object v8

    .line 87
    invoke-virtual {v1, v9, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    move v8, v10

    .line 91
    goto :goto_2

    .line 92
    :cond_3
    const/4 v7, 0x1

    .line 93
    invoke-virtual {v1, v7}, Lwza;->f(Z)Lwze;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    move-object v8, v1

    .line 98
    check-cast v8, Lxei;

    .line 99
    .line 100
    iget v8, v8, Lxei;->d:I

    .line 101
    .line 102
    shr-int/lit8 v9, v2, 0x2

    .line 103
    .line 104
    if-gt v8, v9, :cond_15

    .line 105
    .line 106
    add-int/lit8 v11, v2, 0x1

    .line 107
    .line 108
    new-array v12, v11, [I

    .line 109
    .line 110
    const/4 v13, 0x0

    .line 111
    :goto_3
    if-ge v13, v2, :cond_4

    .line 112
    .line 113
    aget-object v14, v6, v13

    .line 114
    .line 115
    invoke-virtual {v1, v14}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v14

    .line 119
    check-cast v14, Ljava/lang/Integer;

    .line 120
    .line 121
    invoke-virtual {v14}, Ljava/lang/Integer;->intValue()I

    .line 122
    .line 123
    .line 124
    move-result v14

    .line 125
    aput v14, v12, v13

    .line 126
    .line 127
    add-int/lit8 v13, v13, 0x1

    .line 128
    .line 129
    goto :goto_3

    .line 130
    :cond_4
    aput v8, v12, v2

    .line 131
    .line 132
    new-instance v1, Lwnn;

    .line 133
    .line 134
    invoke-direct {v1, v12}, Lwnn;-><init>([I)V

    .line 135
    .line 136
    .line 137
    const/4 v8, 0x0

    .line 138
    :goto_4
    const/4 v12, -0x1

    .line 139
    if-ge v8, v11, :cond_d

    .line 140
    .line 141
    iget v13, v1, Lwnn;->f:I

    .line 142
    .line 143
    add-int/2addr v13, v7

    .line 144
    iput v13, v1, Lwnn;->f:I

    .line 145
    .line 146
    iget-object v13, v1, Lwnn;->a:[I

    .line 147
    .line 148
    aget v14, v13, v8

    .line 149
    .line 150
    const/4 v15, 0x0

    .line 151
    :goto_5
    iget v10, v1, Lwnn;->f:I

    .line 152
    .line 153
    if-lez v10, :cond_c

    .line 154
    .line 155
    iget v10, v1, Lwnn;->e:I

    .line 156
    .line 157
    iget-object v4, v1, Lwnn;->c:Lwnl;

    .line 158
    .line 159
    move/from16 v16, v7

    .line 160
    .line 161
    const/high16 v7, 0x40000000    # 2.0f

    .line 162
    .line 163
    if-nez v10, :cond_8

    .line 164
    .line 165
    iget-object v4, v4, Lwnl;->d:Ljava/util/Map;

    .line 166
    .line 167
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 168
    .line 169
    .line 170
    move-result-object v10

    .line 171
    invoke-interface {v4, v10}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 172
    .line 173
    .line 174
    move-result v4

    .line 175
    if-nez v4, :cond_6

    .line 176
    .line 177
    new-instance v4, Lwnl;

    .line 178
    .line 179
    invoke-direct {v4, v8, v7}, Lwnl;-><init>(II)V

    .line 180
    .line 181
    .line 182
    iget-object v7, v1, Lwnn;->c:Lwnl;

    .line 183
    .line 184
    iget-object v7, v7, Lwnl;->d:Ljava/util/Map;

    .line 185
    .line 186
    invoke-interface {v7, v10, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    if-eqz v15, :cond_5

    .line 190
    .line 191
    iget-object v4, v1, Lwnn;->c:Lwnl;

    .line 192
    .line 193
    iput-object v4, v15, Lwnl;->c:Lwnl;

    .line 194
    .line 195
    :cond_5
    iget v4, v1, Lwnn;->f:I

    .line 196
    .line 197
    add-int/2addr v4, v12

    .line 198
    iput v4, v1, Lwnn;->f:I

    .line 199
    .line 200
    invoke-virtual {v1}, Lwnn;->a()V

    .line 201
    .line 202
    .line 203
    move/from16 v18, v12

    .line 204
    .line 205
    const/4 v15, 0x0

    .line 206
    goto/16 :goto_6

    .line 207
    .line 208
    :cond_6
    if-eqz v15, :cond_7

    .line 209
    .line 210
    iget-object v4, v1, Lwnn;->c:Lwnl;

    .line 211
    .line 212
    iput-object v4, v15, Lwnl;->c:Lwnl;

    .line 213
    .line 214
    :cond_7
    iput v8, v1, Lwnn;->d:I

    .line 215
    .line 216
    iget v4, v1, Lwnn;->e:I

    .line 217
    .line 218
    add-int/lit8 v4, v4, 0x1

    .line 219
    .line 220
    iput v4, v1, Lwnn;->e:I

    .line 221
    .line 222
    invoke-virtual {v1}, Lwnn;->b()V

    .line 223
    .line 224
    .line 225
    goto/16 :goto_7

    .line 226
    .line 227
    :cond_8
    iget-object v4, v4, Lwnl;->d:Ljava/util/Map;

    .line 228
    .line 229
    iget v10, v1, Lwnn;->d:I

    .line 230
    .line 231
    aget v10, v13, v10

    .line 232
    .line 233
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 234
    .line 235
    .line 236
    move-result-object v10

    .line 237
    invoke-interface {v4, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object v4

    .line 241
    check-cast v4, Lwnl;

    .line 242
    .line 243
    iget v4, v4, Lwnl;->a:I

    .line 244
    .line 245
    iget v10, v1, Lwnn;->e:I

    .line 246
    .line 247
    add-int/2addr v4, v10

    .line 248
    aget v4, v13, v4

    .line 249
    .line 250
    if-ne v4, v14, :cond_a

    .line 251
    .line 252
    if-eqz v15, :cond_9

    .line 253
    .line 254
    iget-object v4, v1, Lwnn;->c:Lwnl;

    .line 255
    .line 256
    iput-object v4, v15, Lwnl;->c:Lwnl;

    .line 257
    .line 258
    :cond_9
    add-int/lit8 v10, v10, 0x1

    .line 259
    .line 260
    iput v10, v1, Lwnn;->e:I

    .line 261
    .line 262
    invoke-virtual {v1}, Lwnn;->b()V

    .line 263
    .line 264
    .line 265
    goto :goto_7

    .line 266
    :cond_a
    iget-object v4, v1, Lwnn;->c:Lwnl;

    .line 267
    .line 268
    iget-object v4, v4, Lwnl;->d:Ljava/util/Map;

    .line 269
    .line 270
    iget v10, v1, Lwnn;->d:I

    .line 271
    .line 272
    aget v10, v13, v10

    .line 273
    .line 274
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 275
    .line 276
    .line 277
    move-result-object v10

    .line 278
    invoke-interface {v4, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v4

    .line 282
    check-cast v4, Lwnl;

    .line 283
    .line 284
    new-instance v10, Lwnl;

    .line 285
    .line 286
    iget v0, v4, Lwnl;->a:I

    .line 287
    .line 288
    move/from16 v18, v12

    .line 289
    .line 290
    iget v12, v1, Lwnn;->e:I

    .line 291
    .line 292
    add-int/2addr v12, v0

    .line 293
    add-int/lit8 v12, v12, -0x1

    .line 294
    .line 295
    invoke-direct {v10, v0, v12}, Lwnl;-><init>(II)V

    .line 296
    .line 297
    .line 298
    iget-object v0, v1, Lwnn;->c:Lwnl;

    .line 299
    .line 300
    iget-object v0, v0, Lwnl;->d:Ljava/util/Map;

    .line 301
    .line 302
    iget v12, v1, Lwnn;->d:I

    .line 303
    .line 304
    aget v12, v13, v12

    .line 305
    .line 306
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 307
    .line 308
    .line 309
    move-result-object v12

    .line 310
    invoke-interface {v0, v12, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    iget-object v0, v10, Lwnl;->d:Ljava/util/Map;

    .line 314
    .line 315
    iget v12, v10, Lwnl;->b:I

    .line 316
    .line 317
    add-int/lit8 v12, v12, 0x1

    .line 318
    .line 319
    aget v19, v13, v12

    .line 320
    .line 321
    invoke-static/range {v19 .. v19}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 322
    .line 323
    .line 324
    move-result-object v7

    .line 325
    invoke-interface {v0, v7, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    iput v12, v4, Lwnl;->a:I

    .line 329
    .line 330
    if-eqz v15, :cond_b

    .line 331
    .line 332
    iput-object v10, v15, Lwnl;->c:Lwnl;

    .line 333
    .line 334
    :cond_b
    new-instance v4, Lwnl;

    .line 335
    .line 336
    const/high16 v7, 0x40000000    # 2.0f

    .line 337
    .line 338
    invoke-direct {v4, v8, v7}, Lwnl;-><init>(II)V

    .line 339
    .line 340
    .line 341
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 342
    .line 343
    .line 344
    move-result-object v7

    .line 345
    invoke-interface {v0, v7, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    iget v0, v1, Lwnn;->f:I

    .line 349
    .line 350
    add-int/lit8 v0, v0, -0x1

    .line 351
    .line 352
    iput v0, v1, Lwnn;->f:I

    .line 353
    .line 354
    invoke-virtual {v1}, Lwnn;->a()V

    .line 355
    .line 356
    .line 357
    move-object v15, v10

    .line 358
    :goto_6
    move/from16 v7, v16

    .line 359
    .line 360
    move/from16 v12, v18

    .line 361
    .line 362
    goto/16 :goto_5

    .line 363
    .line 364
    :cond_c
    move/from16 v16, v7

    .line 365
    .line 366
    :goto_7
    add-int/lit8 v8, v8, 0x1

    .line 367
    .line 368
    move/from16 v7, v16

    .line 369
    .line 370
    goto/16 :goto_4

    .line 371
    .line 372
    :cond_d
    move/from16 v16, v7

    .line 373
    .line 374
    move/from16 v18, v12

    .line 375
    .line 376
    new-instance v0, Ljava/util/ArrayDeque;

    .line 377
    .line 378
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 379
    .line 380
    .line 381
    new-instance v4, Lwnk;

    .line 382
    .line 383
    iget-object v7, v1, Lwnn;->b:Lwnl;

    .line 384
    .line 385
    move/from16 v8, v18

    .line 386
    .line 387
    const/4 v10, 0x0

    .line 388
    invoke-direct {v4, v7, v10, v8, v8}, Lwnk;-><init>(Lwnl;III)V

    .line 389
    .line 390
    .line 391
    invoke-virtual {v0, v4}, Ljava/util/ArrayDeque;->push(Ljava/lang/Object;)V

    .line 392
    .line 393
    .line 394
    :goto_8
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 395
    .line 396
    .line 397
    move-result v8

    .line 398
    if-nez v8, :cond_13

    .line 399
    .line 400
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->pop()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v8

    .line 404
    check-cast v8, Lwnk;

    .line 405
    .line 406
    iget-object v10, v8, Lwnk;->d:Ljava/lang/Object;

    .line 407
    .line 408
    check-cast v10, Lwnl;

    .line 409
    .line 410
    iget-object v10, v10, Lwnl;->d:Ljava/util/Map;

    .line 411
    .line 412
    invoke-interface {v10}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 413
    .line 414
    .line 415
    move-result-object v10

    .line 416
    invoke-interface {v10}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 417
    .line 418
    .line 419
    move-result-object v10

    .line 420
    :goto_9
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 421
    .line 422
    .line 423
    move-result v11

    .line 424
    if-eqz v11, :cond_12

    .line 425
    .line 426
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object v11

    .line 430
    check-cast v11, Lwnl;

    .line 431
    .line 432
    iget v12, v8, Lwnk;->b:I

    .line 433
    .line 434
    iget v13, v8, Lwnk;->c:I

    .line 435
    .line 436
    iget v14, v11, Lwnl;->a:I

    .line 437
    .line 438
    iget v15, v11, Lwnl;->b:I

    .line 439
    .line 440
    invoke-virtual {v1, v12, v13, v14, v15}, Lwnn;->c(IIII)Z

    .line 441
    .line 442
    .line 443
    move-result v14

    .line 444
    if-nez v14, :cond_10

    .line 445
    .line 446
    iget-object v14, v11, Lwnl;->d:Ljava/util/Map;

    .line 447
    .line 448
    invoke-interface {v14}, Ljava/util/Map;->isEmpty()Z

    .line 449
    .line 450
    .line 451
    move-result v14

    .line 452
    if-eqz v14, :cond_e

    .line 453
    .line 454
    iget v14, v11, Lwnl;->a:I

    .line 455
    .line 456
    add-int v18, v14, v13

    .line 457
    .line 458
    move-object/from16 v19, v7

    .line 459
    .line 460
    sub-int v7, v18, v12

    .line 461
    .line 462
    invoke-virtual {v1, v12, v13, v14, v7}, Lwnn;->c(IIII)Z

    .line 463
    .line 464
    .line 465
    move-result v7

    .line 466
    if-eqz v7, :cond_f

    .line 467
    .line 468
    goto :goto_a

    .line 469
    :cond_e
    move-object/from16 v19, v7

    .line 470
    .line 471
    :cond_f
    new-instance v7, Lwnk;

    .line 472
    .line 473
    iget v12, v11, Lwnl;->a:I

    .line 474
    .line 475
    move/from16 v14, v16

    .line 476
    .line 477
    invoke-direct {v7, v11, v14, v12, v15}, Lwnk;-><init>(Lwnl;III)V

    .line 478
    .line 479
    .line 480
    goto :goto_b

    .line 481
    :cond_10
    move-object/from16 v19, v7

    .line 482
    .line 483
    :goto_a
    move/from16 v14, v16

    .line 484
    .line 485
    new-instance v7, Lwnk;

    .line 486
    .line 487
    iget v15, v8, Lwnk;->a:I

    .line 488
    .line 489
    add-int/2addr v15, v14

    .line 490
    invoke-direct {v7, v11, v15, v12, v13}, Lwnk;-><init>(Lwnl;III)V

    .line 491
    .line 492
    .line 493
    :goto_b
    iget v11, v4, Lwnk;->a:I

    .line 494
    .line 495
    iget v12, v7, Lwnk;->a:I

    .line 496
    .line 497
    if-ge v11, v12, :cond_11

    .line 498
    .line 499
    move-object v4, v7

    .line 500
    :cond_11
    invoke-virtual {v0, v7}, Ljava/util/ArrayDeque;->push(Ljava/lang/Object;)V

    .line 501
    .line 502
    .line 503
    move-object/from16 v7, v19

    .line 504
    .line 505
    const/16 v16, 0x1

    .line 506
    .line 507
    goto :goto_9

    .line 508
    :cond_12
    const/16 v16, 0x1

    .line 509
    .line 510
    goto :goto_8

    .line 511
    :cond_13
    move-object/from16 v19, v7

    .line 512
    .line 513
    iget-object v0, v1, Lwnn;->a:[I

    .line 514
    .line 515
    iget v1, v4, Lwnk;->c:I

    .line 516
    .line 517
    const/16 v16, 0x1

    .line 518
    .line 519
    add-int/lit8 v1, v1, 0x1

    .line 520
    .line 521
    array-length v7, v0

    .line 522
    invoke-static {v7, v1}, Ljava/lang/Math;->min(II)I

    .line 523
    .line 524
    .line 525
    move-result v1

    .line 526
    move-object/from16 v8, v19

    .line 527
    .line 528
    const/4 v10, 0x0

    .line 529
    :goto_c
    iget v11, v4, Lwnk;->b:I

    .line 530
    .line 531
    sub-int v12, v1, v11

    .line 532
    .line 533
    rem-int v13, v10, v12

    .line 534
    .line 535
    add-int/2addr v13, v11

    .line 536
    aget v13, v0, v13

    .line 537
    .line 538
    iget-object v8, v8, Lwnl;->d:Ljava/util/Map;

    .line 539
    .line 540
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 541
    .line 542
    .line 543
    move-result-object v13

    .line 544
    invoke-interface {v8, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 545
    .line 546
    .line 547
    move-result-object v8

    .line 548
    check-cast v8, Lwnl;

    .line 549
    .line 550
    if-eqz v8, :cond_14

    .line 551
    .line 552
    iget v13, v8, Lwnl;->a:I

    .line 553
    .line 554
    :goto_d
    iget v14, v8, Lwnl;->b:I

    .line 555
    .line 556
    const/16 v16, 0x1

    .line 557
    .line 558
    add-int/lit8 v14, v14, 0x1

    .line 559
    .line 560
    if-ge v13, v14, :cond_1a

    .line 561
    .line 562
    if-ge v13, v7, :cond_1a

    .line 563
    .line 564
    rem-int v14, v10, v12

    .line 565
    .line 566
    add-int/2addr v14, v11

    .line 567
    aget v14, v0, v14

    .line 568
    .line 569
    aget v15, v0, v13

    .line 570
    .line 571
    if-ne v14, v15, :cond_14

    .line 572
    .line 573
    add-int/lit8 v10, v10, 0x1

    .line 574
    .line 575
    add-int/lit8 v13, v13, 0x1

    .line 576
    .line 577
    goto :goto_d

    .line 578
    :cond_14
    new-instance v0, Lwnm;

    .line 579
    .line 580
    div-int/2addr v10, v12

    .line 581
    invoke-direct {v0, v11, v1, v10}, Lwnm;-><init>(III)V

    .line 582
    .line 583
    .line 584
    iget v1, v0, Lwnm;->c:I

    .line 585
    .line 586
    iget v4, v0, Lwnm;->b:I

    .line 587
    .line 588
    iget v7, v0, Lwnm;->a:I

    .line 589
    .line 590
    sub-int/2addr v4, v7

    .line 591
    mul-int/2addr v1, v4

    .line 592
    if-ge v1, v9, :cond_16

    .line 593
    .line 594
    :cond_15
    const/4 v10, 0x0

    .line 595
    goto :goto_e

    .line 596
    :cond_16
    move-object v10, v0

    .line 597
    :goto_e
    const-string v0, ""

    .line 598
    .line 599
    if-eqz v10, :cond_19

    .line 600
    .line 601
    iget v1, v10, Lwnm;->a:I

    .line 602
    .line 603
    if-lez v1, :cond_17

    .line 604
    .line 605
    invoke-static {v6, v1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 606
    .line 607
    .line 608
    move-result-object v4

    .line 609
    invoke-static {v5, v4}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;[Ljava/lang/Object;)Ljava/lang/String;

    .line 610
    .line 611
    .line 612
    move-result-object v4

    .line 613
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 614
    .line 615
    .line 616
    move-result-object v4

    .line 617
    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 618
    .line 619
    .line 620
    move-result-object v4

    .line 621
    goto :goto_f

    .line 622
    :cond_17
    move-object v4, v0

    .line 623
    :goto_f
    iget v7, v10, Lwnm;->b:I

    .line 624
    .line 625
    iget v8, v10, Lwnm;->c:I

    .line 626
    .line 627
    sub-int v9, v7, v1

    .line 628
    .line 629
    mul-int/2addr v9, v8

    .line 630
    add-int/2addr v9, v1

    .line 631
    if-ge v9, v2, :cond_18

    .line 632
    .line 633
    invoke-static {v6, v9, v2}, Ljava/util/Arrays;->copyOfRange([Ljava/lang/Object;II)[Ljava/lang/Object;

    .line 634
    .line 635
    .line 636
    move-result-object v0

    .line 637
    invoke-static {v5, v0}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;[Ljava/lang/Object;)Ljava/lang/String;

    .line 638
    .line 639
    .line 640
    move-result-object v0

    .line 641
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 642
    .line 643
    .line 644
    move-result-object v0

    .line 645
    invoke-virtual {v5, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 646
    .line 647
    .line 648
    move-result-object v0

    .line 649
    :cond_18
    invoke-static {v6, v1, v7}, Ljava/util/Arrays;->copyOfRange([Ljava/lang/Object;II)[Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    move-result-object v1

    .line 653
    invoke-static {v5, v1}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;[Ljava/lang/Object;)Ljava/lang/String;

    .line 654
    .line 655
    .line 656
    move-result-object v1

    .line 657
    const/4 v2, 0x4

    .line 658
    new-array v6, v2, [Ljava/lang/Object;

    .line 659
    .line 660
    const/16 v16, 0x1

    .line 661
    .line 662
    aput-object v1, v6, v16

    .line 663
    .line 664
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 665
    .line 666
    .line 667
    move-result-object v1

    .line 668
    const/16 v17, 0x0

    .line 669
    .line 670
    aput-object v4, v6, v17

    .line 671
    .line 672
    const/4 v2, 0x2

    .line 673
    aput-object v1, v6, v2

    .line 674
    .line 675
    const/4 v1, 0x3

    .line 676
    aput-object v0, v6, v1

    .line 677
    .line 678
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 679
    .line 680
    const-string v1, "%s{%s}x%d%s"

    .line 681
    .line 682
    invoke-static {v0, v1, v6}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    :cond_19
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 687
    .line 688
    .line 689
    move-result v1

    .line 690
    if-eqz v1, :cond_1e

    .line 691
    .line 692
    goto :goto_10

    .line 693
    :cond_1a
    goto/16 :goto_c

    .line 694
    .line 695
    :cond_1b
    :goto_10
    new-array v0, v3, [C

    .line 696
    .line 697
    move-object/from16 v1, p0

    .line 698
    .line 699
    :goto_11
    if-eqz v1, :cond_1d

    .line 700
    .line 701
    invoke-interface {v1}, Lwnp;->c()Ljava/lang/String;

    .line 702
    .line 703
    .line 704
    move-result-object v2

    .line 705
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 706
    .line 707
    .line 708
    move-result v4

    .line 709
    sub-int/2addr v3, v4

    .line 710
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 711
    .line 712
    .line 713
    move-result v4

    .line 714
    const/4 v10, 0x0

    .line 715
    invoke-virtual {v2, v10, v4, v0, v3}, Ljava/lang/String;->getChars(II[CI)V

    .line 716
    .line 717
    .line 718
    invoke-interface {v1}, Lwnp;->a()Lwnp;

    .line 719
    .line 720
    .line 721
    move-result-object v1

    .line 722
    if-eqz v1, :cond_1c

    .line 723
    .line 724
    add-int/lit8 v3, v3, -0x4

    .line 725
    .line 726
    const/4 v2, 0x4

    .line 727
    invoke-virtual {v5, v10, v2, v0, v3}, Ljava/lang/String;->getChars(II[CI)V

    .line 728
    .line 729
    .line 730
    :cond_1c
    goto :goto_11

    .line 731
    :cond_1d
    new-instance v1, Ljava/lang/String;

    .line 732
    .line 733
    invoke-direct {v1, v0}, Ljava/lang/String;-><init>([C)V

    .line 734
    .line 735
    .line 736
    move-object v0, v1

    .line 737
    :cond_1e
    return-object v0
.end method
