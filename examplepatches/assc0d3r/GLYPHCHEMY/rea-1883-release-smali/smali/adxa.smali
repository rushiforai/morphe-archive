.class public final Ladxa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;


# static fields
.field public static final a:Ljava/util/logging/Logger;


# instance fields
.field public final b:Ladzi;

.field private final c:Ladwz;

.field private final d:Ladwk;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-class v0, Ladwn;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/util/logging/Logger;->getLogger(Ljava/lang/String;)Ljava/util/logging/Logger;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "getLogger(...)"

    .line 12
    .line 13
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Ladxa;->a:Ljava/util/logging/Logger;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Ladzi;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladxa;->b:Ladzi;

    .line 5
    .line 6
    new-instance v0, Ladwz;

    .line 7
    .line 8
    invoke-direct {v0, p1}, Ladwz;-><init>(Ladzi;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Ladxa;->c:Ladwz;

    .line 12
    .line 13
    new-instance p1, Ladwk;

    .line 14
    .line 15
    invoke-direct {p1, v0}, Ladwk;-><init>(Laeao;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Ladxa;->d:Ladwk;

    .line 19
    .line 20
    return-void
.end method

.method private final b(IIII)Ljava/util/List;
    .locals 1

    .line 1
    iget-object v0, p0, Ladxa;->c:Ladwz;

    .line 2
    .line 3
    iput p1, v0, Ladwz;->c:I

    .line 4
    .line 5
    iput p2, v0, Ladwz;->d:I

    .line 6
    .line 7
    iput p3, v0, Ladwz;->a:I

    .line 8
    .line 9
    iput p4, v0, Ladwz;->b:I

    .line 10
    .line 11
    :goto_0
    iget-object p1, p0, Ladxa;->d:Ladwk;

    .line 12
    .line 13
    iget-object p2, p1, Ladwk;->d:Ladzi;

    .line 14
    .line 15
    invoke-interface {p2}, Ladzi;->C()Z

    .line 16
    .line 17
    .line 18
    move-result p3

    .line 19
    if-nez p3, :cond_c

    .line 20
    .line 21
    invoke-interface {p2}, Ladzi;->d()B

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    sget p3, Ladto;->a:I

    .line 26
    .line 27
    and-int/lit16 p3, p2, 0xff

    .line 28
    .line 29
    const/16 p4, 0x80

    .line 30
    .line 31
    if-eq p3, p4, :cond_b

    .line 32
    .line 33
    and-int/lit16 v0, p2, 0x80

    .line 34
    .line 35
    if-ne v0, p4, :cond_3

    .line 36
    .line 37
    const/16 p2, 0x7f

    .line 38
    .line 39
    invoke-virtual {p1, p3, p2}, Ladwk;->b(II)I

    .line 40
    .line 41
    .line 42
    move-result p2

    .line 43
    add-int/lit8 p3, p2, -0x1

    .line 44
    .line 45
    invoke-static {p3}, Ladwk;->i(I)Z

    .line 46
    .line 47
    .line 48
    move-result p4

    .line 49
    if-eqz p4, :cond_0

    .line 50
    .line 51
    sget-object p2, Ladwm;->a:[Ladwj;

    .line 52
    .line 53
    sget-object p2, Ladwm;->a:[Ladwj;

    .line 54
    .line 55
    aget-object p2, p2, p3

    .line 56
    .line 57
    invoke-virtual {p1, p2}, Ladwk;->e(Ladwj;)V

    .line 58
    .line 59
    .line 60
    goto/16 :goto_1

    .line 61
    .line 62
    :cond_0
    sget-object p3, Ladwm;->a:[Ladwj;

    .line 63
    .line 64
    sget-object p3, Ladwm;->a:[Ladwj;

    .line 65
    .line 66
    array-length p3, p3

    .line 67
    add-int/lit8 p3, p2, -0x3e

    .line 68
    .line 69
    invoke-virtual {p1, p3}, Ladwk;->a(I)I

    .line 70
    .line 71
    .line 72
    move-result p3

    .line 73
    if-ltz p3, :cond_2

    .line 74
    .line 75
    iget-object p4, p1, Ladwk;->e:[Ladwj;

    .line 76
    .line 77
    array-length v0, p4

    .line 78
    if-ge p3, v0, :cond_2

    .line 79
    .line 80
    aget-object p2, p4, p3

    .line 81
    .line 82
    if-nez p2, :cond_1

    .line 83
    .line 84
    invoke-static {}, Lacyo;->g()V

    .line 85
    .line 86
    .line 87
    :cond_1
    invoke-virtual {p1, p2}, Ladwk;->e(Ladwj;)V

    .line 88
    .line 89
    .line 90
    goto/16 :goto_1

    .line 91
    .line 92
    :cond_2
    new-instance p0, Ljava/io/IOException;

    .line 93
    .line 94
    new-instance p1, Ljava/lang/StringBuilder;

    .line 95
    .line 96
    const-string p3, "Header index too large "

    .line 97
    .line 98
    invoke-direct {p1, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0

    .line 112
    :cond_3
    const/16 p4, 0x40

    .line 113
    .line 114
    if-ne p3, p4, :cond_4

    .line 115
    .line 116
    sget-object p2, Ladwm;->a:[Ladwj;

    .line 117
    .line 118
    invoke-virtual {p1}, Ladwk;->d()Ladzj;

    .line 119
    .line 120
    .line 121
    move-result-object p2

    .line 122
    invoke-static {p2}, Ladwm;->a(Ladzj;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {p1}, Ladwk;->d()Ladzj;

    .line 126
    .line 127
    .line 128
    move-result-object p3

    .line 129
    new-instance p4, Ladwj;

    .line 130
    .line 131
    invoke-direct {p4, p2, p3}, Ladwj;-><init>(Ladzj;Ladzj;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p1, p4}, Ladwk;->h(Ladwj;)V

    .line 135
    .line 136
    .line 137
    goto/16 :goto_1

    .line 138
    .line 139
    :cond_4
    and-int/lit8 v0, p2, 0x40

    .line 140
    .line 141
    if-ne v0, p4, :cond_5

    .line 142
    .line 143
    const/16 p2, 0x3f

    .line 144
    .line 145
    invoke-virtual {p1, p3, p2}, Ladwk;->b(II)I

    .line 146
    .line 147
    .line 148
    move-result p2

    .line 149
    add-int/lit8 p2, p2, -0x1

    .line 150
    .line 151
    invoke-virtual {p1, p2}, Ladwk;->c(I)Ladzj;

    .line 152
    .line 153
    .line 154
    move-result-object p2

    .line 155
    invoke-virtual {p1}, Ladwk;->d()Ladzj;

    .line 156
    .line 157
    .line 158
    move-result-object p3

    .line 159
    new-instance p4, Ladwj;

    .line 160
    .line 161
    invoke-direct {p4, p2, p3}, Ladwj;-><init>(Ladzj;Ladzj;)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {p1, p4}, Ladwk;->h(Ladwj;)V

    .line 165
    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_5
    and-int/lit8 p2, p2, 0x20

    .line 169
    .line 170
    const/16 p4, 0x20

    .line 171
    .line 172
    if-ne p2, p4, :cond_8

    .line 173
    .line 174
    const/16 p2, 0x1f

    .line 175
    .line 176
    invoke-virtual {p1, p3, p2}, Ladwk;->b(II)I

    .line 177
    .line 178
    .line 179
    move-result p2

    .line 180
    iput p2, p1, Ladwk;->a:I

    .line 181
    .line 182
    if-ltz p2, :cond_7

    .line 183
    .line 184
    const/16 p3, 0x1000

    .line 185
    .line 186
    if-gt p2, p3, :cond_7

    .line 187
    .line 188
    iget p3, p1, Ladwk;->g:I

    .line 189
    .line 190
    if-ge p2, p3, :cond_a

    .line 191
    .line 192
    if-nez p2, :cond_6

    .line 193
    .line 194
    invoke-virtual {p1}, Ladwk;->f()V

    .line 195
    .line 196
    .line 197
    goto :goto_1

    .line 198
    :cond_6
    sub-int/2addr p3, p2

    .line 199
    invoke-virtual {p1, p3}, Ladwk;->g(I)V

    .line 200
    .line 201
    .line 202
    goto :goto_1

    .line 203
    :cond_7
    new-instance p0, Ljava/io/IOException;

    .line 204
    .line 205
    const-string p1, "Invalid dynamic table size update "

    .line 206
    .line 207
    invoke-static {p2, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object p1

    .line 211
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    throw p0

    .line 215
    :cond_8
    const/16 p2, 0x10

    .line 216
    .line 217
    if-eq p3, p2, :cond_9

    .line 218
    .line 219
    if-eqz p3, :cond_9

    .line 220
    .line 221
    const/16 p2, 0xf

    .line 222
    .line 223
    invoke-virtual {p1, p3, p2}, Ladwk;->b(II)I

    .line 224
    .line 225
    .line 226
    move-result p2

    .line 227
    add-int/lit8 p2, p2, -0x1

    .line 228
    .line 229
    invoke-virtual {p1, p2}, Ladwk;->c(I)Ladzj;

    .line 230
    .line 231
    .line 232
    move-result-object p2

    .line 233
    invoke-virtual {p1}, Ladwk;->d()Ladzj;

    .line 234
    .line 235
    .line 236
    move-result-object p3

    .line 237
    new-instance p4, Ladwj;

    .line 238
    .line 239
    invoke-direct {p4, p2, p3}, Ladwj;-><init>(Ladzj;Ladzj;)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {p1, p4}, Ladwk;->e(Ladwj;)V

    .line 243
    .line 244
    .line 245
    goto :goto_1

    .line 246
    :cond_9
    sget-object p2, Ladwm;->a:[Ladwj;

    .line 247
    .line 248
    invoke-virtual {p1}, Ladwk;->d()Ladzj;

    .line 249
    .line 250
    .line 251
    move-result-object p2

    .line 252
    invoke-static {p2}, Ladwm;->a(Ladzj;)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {p1}, Ladwk;->d()Ladzj;

    .line 256
    .line 257
    .line 258
    move-result-object p3

    .line 259
    new-instance p4, Ladwj;

    .line 260
    .line 261
    invoke-direct {p4, p2, p3}, Ladwj;-><init>(Ladzj;Ladzj;)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {p1, p4}, Ladwk;->e(Ladwj;)V

    .line 265
    .line 266
    .line 267
    :cond_a
    :goto_1
    goto/16 :goto_0

    .line 268
    .line 269
    :cond_b
    new-instance p0, Ljava/io/IOException;

    .line 270
    .line 271
    const-string p1, "index == 0"

    .line 272
    .line 273
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    throw p0

    .line 277
    :cond_c
    iget-object p0, p1, Ladwk;->b:Ljava/util/List;

    .line 278
    .line 279
    invoke-static {p0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 280
    .line 281
    .line 282
    move-result-object p2

    .line 283
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 284
    .line 285
    .line 286
    const-wide/16 p3, 0x0

    .line 287
    .line 288
    iput-wide p3, p1, Ladwk;->c:J

    .line 289
    .line 290
    return-object p2
.end method

.method private final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Ladxa;->b:Ladzi;

    .line 2
    .line 3
    invoke-interface {p0}, Ladzi;->f()I

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ladzi;->d()B

    .line 7
    .line 8
    .line 9
    sget p0, Ladto;->a:I

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(ZLadww;)Z
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    :try_start_0
    iget-object v3, v0, Ladxa;->b:Ladzi;

    .line 7
    .line 8
    const-wide/16 v4, 0x9

    .line 9
    .line 10
    invoke-interface {v3, v4, v5}, Ladzi;->A(J)V
    :try_end_0
    .catch Ljava/io/EOFException; {:try_start_0 .. :try_end_0} :catch_1

    .line 11
    .line 12
    .line 13
    iget-object v3, v0, Ladxa;->b:Ladzi;

    .line 14
    .line 15
    invoke-static {v3}, Ladto;->g(Ladzi;)I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    const/16 v5, 0x4000

    .line 20
    .line 21
    if-gt v4, v5, :cond_3c

    .line 22
    .line 23
    invoke-interface {v3}, Ladzi;->d()B

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    and-int/lit16 v6, v6, 0xff

    .line 28
    .line 29
    invoke-interface {v3}, Ladzi;->d()B

    .line 30
    .line 31
    .line 32
    move-result v7

    .line 33
    and-int/lit16 v8, v7, 0xff

    .line 34
    .line 35
    invoke-interface {v3}, Ladzi;->f()I

    .line 36
    .line 37
    .line 38
    move-result v9

    .line 39
    const v10, 0x7fffffff

    .line 40
    .line 41
    .line 42
    and-int v13, v9, v10

    .line 43
    .line 44
    const/16 v11, 0x8

    .line 45
    .line 46
    const/4 v12, 0x1

    .line 47
    if-eq v6, v11, :cond_0

    .line 48
    .line 49
    sget-object v14, Ladxa;->a:Ljava/util/logging/Logger;

    .line 50
    .line 51
    sget-object v15, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 52
    .line 53
    invoke-virtual {v14, v15}, Ljava/util/logging/Logger;->isLoggable(Ljava/util/logging/Level;)Z

    .line 54
    .line 55
    .line 56
    move-result v15

    .line 57
    if-eqz v15, :cond_0

    .line 58
    .line 59
    sget-object v15, Ladwn;->a:Ladzj;

    .line 60
    .line 61
    invoke-static {v12, v13, v4, v6, v8}, Ladwn;->b(ZIIII)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v15

    .line 65
    invoke-virtual {v14, v15}, Ljava/util/logging/Logger;->fine(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    :cond_0
    const/4 v14, 0x4

    .line 69
    if-eqz p1, :cond_1

    .line 70
    .line 71
    if-eq v6, v14, :cond_1

    .line 72
    .line 73
    new-instance v0, Ljava/io/IOException;

    .line 74
    .line 75
    sget-object v1, Ladwn;->a:Ladzj;

    .line 76
    .line 77
    invoke-static {v6}, Ladwn;->a(I)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    const-string v2, "Expected a SETTINGS frame but was "

    .line 86
    .line 87
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    throw v0

    .line 95
    :cond_1
    move/from16 v16, v10

    .line 96
    .line 97
    const/4 v10, 0x3

    .line 98
    const/4 v5, 0x2

    .line 99
    const-wide/16 v17, 0x0

    .line 100
    .line 101
    const/16 v15, 0x5b

    .line 102
    .line 103
    packed-switch v6, :pswitch_data_0

    .line 104
    .line 105
    .line 106
    move v5, v12

    .line 107
    iget-object v0, v0, Ladxa;->b:Ladzi;

    .line 108
    .line 109
    int-to-long v1, v4

    .line 110
    invoke-interface {v0, v1, v2}, Ladzi;->B(J)V

    .line 111
    .line 112
    .line 113
    goto/16 :goto_c

    .line 114
    .line 115
    :pswitch_0
    if-ne v4, v14, :cond_5

    .line 116
    .line 117
    :try_start_1
    invoke-interface {v3}, Ladzi;->f()I

    .line 118
    .line 119
    .line 120
    move-result v0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 121
    int-to-long v2, v0

    .line 122
    const-wide/32 v5, 0x7fffffff

    .line 123
    .line 124
    .line 125
    and-long/2addr v2, v5

    .line 126
    cmp-long v0, v2, v17

    .line 127
    .line 128
    if-eqz v0, :cond_4

    .line 129
    .line 130
    sget-object v0, Ladxa;->a:Ljava/util/logging/Logger;

    .line 131
    .line 132
    sget-object v4, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 133
    .line 134
    invoke-virtual {v0, v4}, Ljava/util/logging/Logger;->isLoggable(Ljava/util/logging/Level;)Z

    .line 135
    .line 136
    .line 137
    move-result v4

    .line 138
    if-eqz v4, :cond_2

    .line 139
    .line 140
    sget-object v4, Ladwn;->a:Ladzj;

    .line 141
    .line 142
    invoke-static {v12, v13, v2, v3}, Ladwn;->c(ZIJ)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v4

    .line 146
    invoke-virtual {v0, v4}, Ljava/util/logging/Logger;->fine(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    :cond_2
    if-nez v13, :cond_3

    .line 150
    .line 151
    iget-object v1, v1, Ladww;->a:Ladwx;

    .line 152
    .line 153
    monitor-enter v1

    .line 154
    :try_start_2
    iget-wide v4, v1, Ladwx;->t:J

    .line 155
    .line 156
    add-long/2addr v4, v2

    .line 157
    iput-wide v4, v1, Ladwx;->t:J

    .line 158
    .line 159
    invoke-virtual {v1}, Ljava/lang/Object;->notifyAll()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 160
    .line 161
    .line 162
    monitor-exit v1

    .line 163
    goto/16 :goto_4

    .line 164
    .line 165
    :catchall_0
    move-exception v0

    .line 166
    monitor-exit v1

    .line 167
    throw v0

    .line 168
    :cond_3
    iget-object v0, v1, Ladww;->a:Ladwx;

    .line 169
    .line 170
    invoke-virtual {v0, v13}, Ladwx;->a(I)Ladxe;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    if-eqz v1, :cond_2a

    .line 175
    .line 176
    monitor-enter v1

    .line 177
    :try_start_3
    invoke-virtual {v1, v2, v3}, Ladxe;->d(J)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 178
    .line 179
    .line 180
    monitor-exit v1

    .line 181
    goto/16 :goto_4

    .line 182
    .line 183
    :catchall_1
    move-exception v0

    .line 184
    monitor-exit v1

    .line 185
    throw v0

    .line 186
    :cond_4
    :try_start_4
    new-instance v0, Ljava/io/IOException;

    .line 187
    .line 188
    const-string v1, "windowSizeIncrement was 0"

    .line 189
    .line 190
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    throw v0

    .line 194
    :cond_5
    new-instance v0, Ljava/io/IOException;

    .line 195
    .line 196
    const-string v1, "TYPE_WINDOW_UPDATE length !=4: "

    .line 197
    .line 198
    invoke-static {v4, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    throw v0
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    .line 206
    :catch_0
    move-exception v0

    .line 207
    sget-object v1, Ladxa;->a:Ljava/util/logging/Logger;

    .line 208
    .line 209
    sget-object v2, Ladwn;->a:Ladzj;

    .line 210
    .line 211
    invoke-static {v12, v13, v4, v11, v8}, Ladwn;->b(ZIIII)Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    invoke-virtual {v1, v2}, Ljava/util/logging/Logger;->fine(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    throw v0

    .line 219
    :pswitch_1
    if-lt v4, v11, :cond_b

    .line 220
    .line 221
    if-nez v13, :cond_a

    .line 222
    .line 223
    add-int/lit8 v4, v4, -0x8

    .line 224
    .line 225
    invoke-interface {v3}, Ladzi;->f()I

    .line 226
    .line 227
    .line 228
    move-result v0

    .line 229
    invoke-interface {v3}, Ladzi;->f()I

    .line 230
    .line 231
    .line 232
    move-result v5

    .line 233
    invoke-static {v5}, Ladcl;->u(I)Ladwh;

    .line 234
    .line 235
    .line 236
    move-result-object v6

    .line 237
    if-eqz v6, :cond_9

    .line 238
    .line 239
    sget-object v5, Ladzj;->a:Ladzj;

    .line 240
    .line 241
    if-lez v4, :cond_6

    .line 242
    .line 243
    int-to-long v4, v4

    .line 244
    invoke-interface {v3, v4, v5}, Ladzi;->t(J)Ladzj;

    .line 245
    .line 246
    .line 247
    move-result-object v5

    .line 248
    :cond_6
    if-nez v5, :cond_7

    .line 249
    .line 250
    const-string v3, "debugData"

    .line 251
    .line 252
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    :cond_7
    invoke-virtual {v5}, Ladzj;->c()I

    .line 256
    .line 257
    .line 258
    iget-object v3, v1, Ladww;->a:Ladwx;

    .line 259
    .line 260
    monitor-enter v3

    .line 261
    :try_start_5
    iget-object v4, v3, Ladwx;->c:Ljava/util/Map;

    .line 262
    .line 263
    invoke-interface {v4}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 264
    .line 265
    .line 266
    move-result-object v4

    .line 267
    new-array v5, v2, [Ladxe;

    .line 268
    .line 269
    invoke-interface {v4, v5}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v4

    .line 273
    iput-boolean v12, v3, Ladwx;->g:Z
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 274
    .line 275
    monitor-exit v3

    .line 276
    check-cast v4, [Ladxe;

    .line 277
    .line 278
    array-length v3, v4

    .line 279
    :goto_0
    if-ge v2, v3, :cond_2a

    .line 280
    .line 281
    aget-object v5, v4, v2

    .line 282
    .line 283
    iget v6, v5, Ladxe;->a:I

    .line 284
    .line 285
    if-le v6, v0, :cond_8

    .line 286
    .line 287
    invoke-virtual {v5}, Ladxe;->m()Z

    .line 288
    .line 289
    .line 290
    move-result v7

    .line 291
    if-eqz v7, :cond_8

    .line 292
    .line 293
    sget-object v7, Ladwh;->h:Ladwh;

    .line 294
    .line 295
    invoke-virtual {v5, v7}, Ladxe;->j(Ladwh;)V

    .line 296
    .line 297
    .line 298
    iget-object v5, v1, Ladww;->a:Ladwx;

    .line 299
    .line 300
    invoke-virtual {v5, v6}, Ladwx;->b(I)Ladxe;

    .line 301
    .line 302
    .line 303
    :cond_8
    add-int/lit8 v2, v2, 0x1

    .line 304
    .line 305
    goto :goto_0

    .line 306
    :catchall_2
    move-exception v0

    .line 307
    monitor-exit v3

    .line 308
    throw v0

    .line 309
    :cond_9
    const-string v0, "TYPE_GOAWAY unexpected error code: "

    .line 310
    .line 311
    new-instance v1, Ljava/io/IOException;

    .line 312
    .line 313
    invoke-static {v5, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    throw v1

    .line 321
    :cond_a
    new-instance v0, Ljava/io/IOException;

    .line 322
    .line 323
    const-string v1, "TYPE_GOAWAY streamId != 0"

    .line 324
    .line 325
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    throw v0

    .line 329
    :cond_b
    const-string v0, "TYPE_GOAWAY length < 8: "

    .line 330
    .line 331
    new-instance v1, Ljava/io/IOException;

    .line 332
    .line 333
    invoke-static {v4, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v0

    .line 337
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    throw v1

    .line 341
    :pswitch_2
    if-ne v4, v11, :cond_11

    .line 342
    .line 343
    if-nez v13, :cond_10

    .line 344
    .line 345
    and-int/2addr v7, v12

    .line 346
    invoke-interface {v3}, Ladzi;->f()I

    .line 347
    .line 348
    .line 349
    move-result v0

    .line 350
    invoke-interface {v3}, Ladzi;->f()I

    .line 351
    .line 352
    .line 353
    move-result v2

    .line 354
    if-eqz v7, :cond_f

    .line 355
    .line 356
    iget-object v1, v1, Ladww;->a:Ladwx;

    .line 357
    .line 358
    monitor-enter v1

    .line 359
    const-wide/16 v2, 0x1

    .line 360
    .line 361
    if-eq v0, v12, :cond_d

    .line 362
    .line 363
    if-eq v0, v5, :cond_c

    .line 364
    .line 365
    if-ne v0, v10, :cond_e

    .line 366
    .line 367
    :try_start_6
    iget-wide v4, v1, Ladwx;->o:J

    .line 368
    .line 369
    add-long/2addr v4, v2

    .line 370
    iput-wide v4, v1, Ladwx;->o:J

    .line 371
    .line 372
    invoke-virtual {v1}, Ljava/lang/Object;->notifyAll()V

    .line 373
    .line 374
    .line 375
    goto :goto_1

    .line 376
    :cond_c
    iget-wide v4, v1, Ladwx;->n:J

    .line 377
    .line 378
    add-long/2addr v4, v2

    .line 379
    iput-wide v4, v1, Ladwx;->n:J

    .line 380
    .line 381
    goto :goto_1

    .line 382
    :cond_d
    iget-wide v4, v1, Ladwx;->l:J

    .line 383
    .line 384
    add-long/2addr v4, v2

    .line 385
    iput-wide v4, v1, Ladwx;->l:J
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 386
    .line 387
    :cond_e
    :goto_1
    monitor-exit v1

    .line 388
    goto/16 :goto_4

    .line 389
    .line 390
    :catchall_3
    move-exception v0

    .line 391
    monitor-exit v1

    .line 392
    throw v0

    .line 393
    :cond_f
    iget-object v1, v1, Ladww;->a:Ladwx;

    .line 394
    .line 395
    new-instance v3, Ladwu;

    .line 396
    .line 397
    invoke-direct {v3, v1, v0, v2}, Ladwu;-><init>(Ladwx;II)V

    .line 398
    .line 399
    .line 400
    iget-object v0, v1, Ladwx;->d:Ljava/lang/String;

    .line 401
    .line 402
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object v0

    .line 406
    iget-object v1, v1, Ladwx;->i:Ladue;

    .line 407
    .line 408
    const-string v2, " ping"

    .line 409
    .line 410
    invoke-virtual {v0, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 411
    .line 412
    .line 413
    move-result-object v0

    .line 414
    invoke-virtual {v1, v0, v3}, Ladue;->e(Ljava/lang/String;Lacxh;)V

    .line 415
    .line 416
    .line 417
    goto/16 :goto_4

    .line 418
    .line 419
    :cond_10
    new-instance v0, Ljava/io/IOException;

    .line 420
    .line 421
    const-string v1, "TYPE_PING streamId != 0"

    .line 422
    .line 423
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 424
    .line 425
    .line 426
    throw v0

    .line 427
    :cond_11
    const-string v0, "TYPE_PING length != 8: "

    .line 428
    .line 429
    new-instance v1, Ljava/io/IOException;

    .line 430
    .line 431
    invoke-static {v4, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    throw v1

    .line 439
    :pswitch_3
    if-eqz v13, :cond_15

    .line 440
    .line 441
    and-int/2addr v7, v11

    .line 442
    if-eqz v7, :cond_12

    .line 443
    .line 444
    invoke-interface {v3}, Ladzi;->d()B

    .line 445
    .line 446
    .line 447
    move-result v2

    .line 448
    and-int/lit16 v2, v2, 0xff

    .line 449
    .line 450
    :cond_12
    invoke-interface {v3}, Ladzi;->f()I

    .line 451
    .line 452
    .line 453
    move-result v3

    .line 454
    and-int v3, v3, v16

    .line 455
    .line 456
    add-int/lit8 v4, v4, -0x4

    .line 457
    .line 458
    invoke-static {v4, v8, v2}, Ladzx;->q(III)I

    .line 459
    .line 460
    .line 461
    move-result v4

    .line 462
    invoke-direct {v0, v4, v2, v8, v13}, Ladxa;->b(IIII)Ljava/util/List;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    if-nez v0, :cond_13

    .line 467
    .line 468
    const-string v2, "requestHeaders"

    .line 469
    .line 470
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 471
    .line 472
    .line 473
    const-string v2, "requestHeaders"

    .line 474
    .line 475
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 476
    .line 477
    .line 478
    :cond_13
    iget-object v1, v1, Ladww;->a:Ladwx;

    .line 479
    .line 480
    monitor-enter v1

    .line 481
    :try_start_7
    iget-object v2, v1, Ladwx;->w:Ljava/util/Set;

    .line 482
    .line 483
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 484
    .line 485
    .line 486
    move-result-object v4

    .line 487
    invoke-interface {v2, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 488
    .line 489
    .line 490
    move-result v5

    .line 491
    if-eqz v5, :cond_14

    .line 492
    .line 493
    sget-object v0, Ladwh;->b:Ladwh;

    .line 494
    .line 495
    invoke-virtual {v1, v3, v0}, Ladwx;->k(ILadwh;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 496
    .line 497
    .line 498
    monitor-exit v1

    .line 499
    goto/16 :goto_4

    .line 500
    .line 501
    :cond_14
    :try_start_8
    invoke-interface {v2, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 502
    .line 503
    .line 504
    monitor-exit v1

    .line 505
    iget-object v2, v1, Ladwx;->j:Ladue;

    .line 506
    .line 507
    iget-object v4, v1, Ladwx;->d:Ljava/lang/String;

    .line 508
    .line 509
    new-instance v5, Ljava/lang/StringBuilder;

    .line 510
    .line 511
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 512
    .line 513
    .line 514
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 515
    .line 516
    .line 517
    invoke-virtual {v5, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 518
    .line 519
    .line 520
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 521
    .line 522
    .line 523
    const-string v4, "] onRequest"

    .line 524
    .line 525
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 526
    .line 527
    .line 528
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 529
    .line 530
    .line 531
    move-result-object v4

    .line 532
    new-instance v5, Lrof;

    .line 533
    .line 534
    invoke-direct {v5, v1, v3, v0, v10}, Lrof;-><init>(Ladwx;ILjava/lang/Object;I)V

    .line 535
    .line 536
    .line 537
    invoke-virtual {v2, v4, v5}, Ladue;->e(Ljava/lang/String;Lacxh;)V

    .line 538
    .line 539
    .line 540
    goto/16 :goto_4

    .line 541
    .line 542
    :catchall_4
    move-exception v0

    .line 543
    monitor-exit v1

    .line 544
    throw v0

    .line 545
    :cond_15
    new-instance v0, Ljava/io/IOException;

    .line 546
    .line 547
    const-string v1, "PROTOCOL_ERROR: TYPE_PUSH_PROMISE streamId == 0"

    .line 548
    .line 549
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    throw v0

    .line 553
    :pswitch_4
    if-nez v13, :cond_1f

    .line 554
    .line 555
    and-int/2addr v7, v12

    .line 556
    if-eqz v7, :cond_16

    .line 557
    .line 558
    if-eqz v4, :cond_2a

    .line 559
    .line 560
    new-instance v0, Ljava/io/IOException;

    .line 561
    .line 562
    const-string v1, "FRAME_SIZE_ERROR ack frame should be empty!"

    .line 563
    .line 564
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 565
    .line 566
    .line 567
    throw v0

    .line 568
    :cond_16
    rem-int/lit8 v0, v4, 0x6

    .line 569
    .line 570
    if-nez v0, :cond_1e

    .line 571
    .line 572
    new-instance v0, Ladxk;

    .line 573
    .line 574
    invoke-direct {v0}, Ladxk;-><init>()V

    .line 575
    .line 576
    .line 577
    add-int/lit8 v4, v4, -0x1

    .line 578
    .line 579
    new-instance v6, Laczp;

    .line 580
    .line 581
    invoke-direct {v6, v2, v4}, Laczp;-><init>(II)V

    .line 582
    .line 583
    .line 584
    const/4 v2, 0x6

    .line 585
    invoke-static {v6, v2}, Lacyo;->z(Laczn;I)Laczn;

    .line 586
    .line 587
    .line 588
    move-result-object v2

    .line 589
    iget v4, v2, Laczn;->a:I

    .line 590
    .line 591
    iget v6, v2, Laczn;->b:I

    .line 592
    .line 593
    iget v2, v2, Laczn;->c:I

    .line 594
    .line 595
    if-lez v2, :cond_17

    .line 596
    .line 597
    if-le v4, v6, :cond_18

    .line 598
    .line 599
    :cond_17
    if-gez v2, :cond_1d

    .line 600
    .line 601
    if-gt v6, v4, :cond_1d

    .line 602
    .line 603
    :cond_18
    :goto_2
    invoke-interface {v3}, Ladzi;->x()S

    .line 604
    .line 605
    .line 606
    move-result v7

    .line 607
    int-to-char v7, v7

    .line 608
    invoke-interface {v3}, Ladzi;->f()I

    .line 609
    .line 610
    .line 611
    move-result v8

    .line 612
    if-eq v7, v5, :cond_1b

    .line 613
    .line 614
    if-eq v7, v14, :cond_1a

    .line 615
    .line 616
    const/4 v9, 0x5

    .line 617
    if-ne v7, v9, :cond_1c

    .line 618
    .line 619
    const/16 v9, 0x4000

    .line 620
    .line 621
    if-lt v8, v9, :cond_19

    .line 622
    .line 623
    const v11, 0xffffff

    .line 624
    .line 625
    .line 626
    if-le v8, v11, :cond_1c

    .line 627
    .line 628
    :cond_19
    const-string v0, "PROTOCOL_ERROR SETTINGS_MAX_FRAME_SIZE: "

    .line 629
    .line 630
    new-instance v1, Ljava/io/IOException;

    .line 631
    .line 632
    invoke-static {v8, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 637
    .line 638
    .line 639
    throw v1

    .line 640
    :cond_1a
    if-gez v8, :cond_1c

    .line 641
    .line 642
    new-instance v0, Ljava/io/IOException;

    .line 643
    .line 644
    const-string v1, "PROTOCOL_ERROR SETTINGS_INITIAL_WINDOW_SIZE > 2^31 - 1"

    .line 645
    .line 646
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 647
    .line 648
    .line 649
    throw v0

    .line 650
    :cond_1b
    if-eqz v8, :cond_1c

    .line 651
    .line 652
    if-eq v8, v12, :cond_1c

    .line 653
    .line 654
    new-instance v0, Ljava/io/IOException;

    .line 655
    .line 656
    const-string v1, "PROTOCOL_ERROR SETTINGS_ENABLE_PUSH != 0 or 1"

    .line 657
    .line 658
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 659
    .line 660
    .line 661
    throw v0

    .line 662
    :cond_1c
    invoke-virtual {v0, v7, v8}, Ladxk;->g(II)V

    .line 663
    .line 664
    .line 665
    if-eq v4, v6, :cond_1d

    .line 666
    .line 667
    add-int/2addr v4, v2

    .line 668
    goto :goto_2

    .line 669
    :cond_1d
    iget-object v2, v1, Ladww;->a:Ladwx;

    .line 670
    .line 671
    new-instance v3, Lczk;

    .line 672
    .line 673
    const/4 v4, 0x0

    .line 674
    invoke-direct {v3, v1, v0, v10, v4}, Lczk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 675
    .line 676
    .line 677
    iget-object v0, v2, Ladwx;->d:Ljava/lang/String;

    .line 678
    .line 679
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 680
    .line 681
    .line 682
    move-result-object v0

    .line 683
    iget-object v1, v2, Ladwx;->i:Ladue;

    .line 684
    .line 685
    const-string v2, " applyAndAckSettings"

    .line 686
    .line 687
    invoke-virtual {v0, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 688
    .line 689
    .line 690
    move-result-object v0

    .line 691
    invoke-virtual {v1, v0, v3}, Ladue;->e(Ljava/lang/String;Lacxh;)V

    .line 692
    .line 693
    .line 694
    goto/16 :goto_4

    .line 695
    .line 696
    :cond_1e
    const-string v0, "TYPE_SETTINGS length % 6 != 0: "

    .line 697
    .line 698
    new-instance v1, Ljava/io/IOException;

    .line 699
    .line 700
    invoke-static {v4, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 701
    .line 702
    .line 703
    move-result-object v0

    .line 704
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 705
    .line 706
    .line 707
    throw v1

    .line 708
    :cond_1f
    new-instance v0, Ljava/io/IOException;

    .line 709
    .line 710
    const-string v1, "TYPE_SETTINGS streamId != 0"

    .line 711
    .line 712
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 713
    .line 714
    .line 715
    throw v0

    .line 716
    :pswitch_5
    if-ne v4, v14, :cond_23

    .line 717
    .line 718
    if-eqz v13, :cond_22

    .line 719
    .line 720
    invoke-interface {v3}, Ladzi;->f()I

    .line 721
    .line 722
    .line 723
    move-result v0

    .line 724
    invoke-static {v0}, Ladcl;->u(I)Ladwh;

    .line 725
    .line 726
    .line 727
    move-result-object v3

    .line 728
    if-eqz v3, :cond_21

    .line 729
    .line 730
    iget-object v0, v1, Ladww;->a:Ladwx;

    .line 731
    .line 732
    and-int/2addr v9, v12

    .line 733
    if-nez v9, :cond_20

    .line 734
    .line 735
    iget-object v1, v0, Ladwx;->j:Ladue;

    .line 736
    .line 737
    iget-object v3, v0, Ladwx;->d:Ljava/lang/String;

    .line 738
    .line 739
    new-instance v4, Ljava/lang/StringBuilder;

    .line 740
    .line 741
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 742
    .line 743
    .line 744
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 745
    .line 746
    .line 747
    invoke-virtual {v4, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 748
    .line 749
    .line 750
    invoke-virtual {v4, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 751
    .line 752
    .line 753
    const-string v3, "] onReset"

    .line 754
    .line 755
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 756
    .line 757
    .line 758
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 759
    .line 760
    .line 761
    move-result-object v3

    .line 762
    new-instance v4, Ladwq;

    .line 763
    .line 764
    invoke-direct {v4, v0, v13, v2}, Ladwq;-><init>(Ljava/lang/Object;II)V

    .line 765
    .line 766
    .line 767
    invoke-virtual {v1, v3, v4}, Ladue;->e(Ljava/lang/String;Lacxh;)V

    .line 768
    .line 769
    .line 770
    goto/16 :goto_4

    .line 771
    .line 772
    :cond_20
    invoke-virtual {v0, v13}, Ladwx;->b(I)Ladxe;

    .line 773
    .line 774
    .line 775
    move-result-object v0

    .line 776
    if-eqz v0, :cond_2a

    .line 777
    .line 778
    invoke-virtual {v0, v3}, Ladxe;->j(Ladwh;)V

    .line 779
    .line 780
    .line 781
    goto/16 :goto_4

    .line 782
    .line 783
    :cond_21
    const-string v1, "TYPE_RST_STREAM unexpected error code: "

    .line 784
    .line 785
    new-instance v2, Ljava/io/IOException;

    .line 786
    .line 787
    invoke-static {v0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 788
    .line 789
    .line 790
    move-result-object v0

    .line 791
    invoke-direct {v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 792
    .line 793
    .line 794
    throw v2

    .line 795
    :cond_22
    new-instance v0, Ljava/io/IOException;

    .line 796
    .line 797
    const-string v1, "TYPE_RST_STREAM streamId == 0"

    .line 798
    .line 799
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 800
    .line 801
    .line 802
    throw v0

    .line 803
    :cond_23
    const-string v0, "TYPE_RST_STREAM length: "

    .line 804
    .line 805
    const-string v1, " != 4"

    .line 806
    .line 807
    new-instance v2, Ljava/io/IOException;

    .line 808
    .line 809
    invoke-static {v4, v0, v1}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 810
    .line 811
    .line 812
    move-result-object v0

    .line 813
    invoke-direct {v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 814
    .line 815
    .line 816
    throw v2

    .line 817
    :pswitch_6
    const/4 v9, 0x5

    .line 818
    if-ne v4, v9, :cond_25

    .line 819
    .line 820
    if-eqz v13, :cond_24

    .line 821
    .line 822
    invoke-direct {v0}, Ladxa;->c()V

    .line 823
    .line 824
    .line 825
    goto :goto_4

    .line 826
    :cond_24
    new-instance v0, Ljava/io/IOException;

    .line 827
    .line 828
    const-string v1, "TYPE_PRIORITY streamId == 0"

    .line 829
    .line 830
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 831
    .line 832
    .line 833
    throw v0

    .line 834
    :cond_25
    const-string v0, "TYPE_PRIORITY length: "

    .line 835
    .line 836
    const-string v1, " != 5"

    .line 837
    .line 838
    new-instance v2, Ljava/io/IOException;

    .line 839
    .line 840
    invoke-static {v4, v0, v1}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 841
    .line 842
    .line 843
    move-result-object v0

    .line 844
    invoke-direct {v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 845
    .line 846
    .line 847
    throw v2

    .line 848
    :pswitch_7
    if-eqz v13, :cond_2f

    .line 849
    .line 850
    and-int/lit8 v6, v7, 0x1

    .line 851
    .line 852
    and-int/lit8 v10, v7, 0x8

    .line 853
    .line 854
    if-eqz v10, :cond_26

    .line 855
    .line 856
    invoke-interface {v3}, Ladzi;->d()B

    .line 857
    .line 858
    .line 859
    move-result v3

    .line 860
    and-int/lit16 v3, v3, 0xff

    .line 861
    .line 862
    goto :goto_3

    .line 863
    :cond_26
    move v3, v2

    .line 864
    :goto_3
    and-int/lit8 v7, v7, 0x20

    .line 865
    .line 866
    if-eqz v7, :cond_27

    .line 867
    .line 868
    invoke-direct {v0}, Ladxa;->c()V

    .line 869
    .line 870
    .line 871
    add-int/lit8 v4, v4, -0x5

    .line 872
    .line 873
    :cond_27
    invoke-static {v4, v8, v3}, Ladzx;->q(III)I

    .line 874
    .line 875
    .line 876
    move-result v4

    .line 877
    invoke-direct {v0, v4, v3, v8, v13}, Ladxa;->b(IIII)Ljava/util/List;

    .line 878
    .line 879
    .line 880
    move-result-object v0

    .line 881
    if-nez v0, :cond_28

    .line 882
    .line 883
    const-string v3, "headerBlock"

    .line 884
    .line 885
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 886
    .line 887
    .line 888
    :cond_28
    iget-object v1, v1, Ladww;->a:Ladwx;

    .line 889
    .line 890
    and-int/2addr v9, v12

    .line 891
    if-nez v9, :cond_2b

    .line 892
    .line 893
    if-nez v0, :cond_29

    .line 894
    .line 895
    const-string v2, "requestHeaders"

    .line 896
    .line 897
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 898
    .line 899
    .line 900
    :cond_29
    iget-object v2, v1, Ladwx;->j:Ladue;

    .line 901
    .line 902
    iget-object v3, v1, Ladwx;->d:Ljava/lang/String;

    .line 903
    .line 904
    new-instance v4, Ljava/lang/StringBuilder;

    .line 905
    .line 906
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 907
    .line 908
    .line 909
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 910
    .line 911
    .line 912
    invoke-virtual {v4, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 913
    .line 914
    .line 915
    invoke-virtual {v4, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 916
    .line 917
    .line 918
    const-string v3, "] onHeaders"

    .line 919
    .line 920
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 921
    .line 922
    .line 923
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 924
    .line 925
    .line 926
    move-result-object v3

    .line 927
    new-instance v4, Lrof;

    .line 928
    .line 929
    invoke-direct {v4, v1, v13, v0, v14}, Lrof;-><init>(Ladwx;ILjava/lang/Object;I)V

    .line 930
    .line 931
    .line 932
    invoke-virtual {v2, v3, v4}, Ladue;->e(Ljava/lang/String;Lacxh;)V

    .line 933
    .line 934
    .line 935
    :cond_2a
    :goto_4
    move v5, v12

    .line 936
    goto/16 :goto_c

    .line 937
    .line 938
    :cond_2b
    monitor-enter v1

    .line 939
    :try_start_9
    invoke-virtual {v1, v13}, Ladwx;->a(I)Ladxe;

    .line 940
    .line 941
    .line 942
    move-result-object v3

    .line 943
    move v4, v15

    .line 944
    if-eq v12, v6, :cond_2c

    .line 945
    .line 946
    move v15, v2

    .line 947
    goto :goto_5

    .line 948
    :cond_2c
    move v15, v12

    .line 949
    :goto_5
    if-nez v3, :cond_2e

    .line 950
    .line 951
    iget-boolean v3, v1, Ladwx;->g:Z

    .line 952
    .line 953
    if-nez v3, :cond_2d

    .line 954
    .line 955
    iget v3, v1, Ladwx;->e:I

    .line 956
    .line 957
    if-le v13, v3, :cond_2d

    .line 958
    .line 959
    iget v3, v1, Ladwx;->f:I

    .line 960
    .line 961
    rem-int/2addr v3, v5

    .line 962
    if-eq v9, v3, :cond_2d

    .line 963
    .line 964
    invoke-static {v0}, Ladtq;->h(Ljava/util/List;)Ladsq;

    .line 965
    .line 966
    .line 967
    move-result-object v16

    .line 968
    new-instance v11, Ladxe;
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_6

    .line 969
    .line 970
    const/4 v14, 0x0

    .line 971
    move v0, v4

    .line 972
    move v5, v12

    .line 973
    move v12, v13

    .line 974
    move-object v13, v1

    .line 975
    :try_start_a
    invoke-direct/range {v11 .. v16}, Ladxe;-><init>(ILadwx;ZZLadsq;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 976
    .line 977
    .line 978
    move v13, v12

    .line 979
    :try_start_b
    iput v13, v1, Ladwx;->e:I

    .line 980
    .line 981
    iget-object v3, v1, Ladwx;->c:Ljava/util/Map;

    .line 982
    .line 983
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 984
    .line 985
    .line 986
    move-result-object v4

    .line 987
    invoke-interface {v3, v4, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 988
    .line 989
    .line 990
    iget-object v3, v1, Ladwx;->h:Laduf;

    .line 991
    .line 992
    invoke-virtual {v3}, Laduf;->b()Ladue;

    .line 993
    .line 994
    .line 995
    move-result-object v3

    .line 996
    iget-object v4, v1, Ladwx;->d:Ljava/lang/String;

    .line 997
    .line 998
    new-instance v6, Ljava/lang/StringBuilder;

    .line 999
    .line 1000
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 1001
    .line 1002
    .line 1003
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1004
    .line 1005
    .line 1006
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 1007
    .line 1008
    .line 1009
    invoke-virtual {v6, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1010
    .line 1011
    .line 1012
    const-string v0, "] onStream"

    .line 1013
    .line 1014
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1015
    .line 1016
    .line 1017
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1018
    .line 1019
    .line 1020
    move-result-object v0

    .line 1021
    new-instance v4, Ladwv;

    .line 1022
    .line 1023
    invoke-direct {v4, v1, v11, v2}, Ladwv;-><init>(Ladwx;Ladxe;I)V

    .line 1024
    .line 1025
    .line 1026
    invoke-virtual {v3, v0, v4}, Ladue;->e(Ljava/lang/String;Lacxh;)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_6

    .line 1027
    .line 1028
    .line 1029
    goto :goto_6

    .line 1030
    :catchall_5
    move-exception v0

    .line 1031
    move-object v1, v13

    .line 1032
    goto :goto_7

    .line 1033
    :cond_2d
    move v5, v12

    .line 1034
    :goto_6
    monitor-exit v1

    .line 1035
    goto/16 :goto_c

    .line 1036
    .line 1037
    :cond_2e
    move v5, v12

    .line 1038
    monitor-exit v1

    .line 1039
    invoke-static {v0}, Ladtq;->h(Ljava/util/List;)Ladsq;

    .line 1040
    .line 1041
    .line 1042
    move-result-object v0

    .line 1043
    invoke-virtual {v3, v0, v15}, Ladxe;->i(Ladsq;Z)V

    .line 1044
    .line 1045
    .line 1046
    goto/16 :goto_c

    .line 1047
    .line 1048
    :catchall_6
    move-exception v0

    .line 1049
    :goto_7
    monitor-exit v1

    .line 1050
    throw v0

    .line 1051
    :cond_2f
    new-instance v0, Ljava/io/IOException;

    .line 1052
    .line 1053
    const-string v1, "PROTOCOL_ERROR: TYPE_HEADERS streamId == 0"

    .line 1054
    .line 1055
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1056
    .line 1057
    .line 1058
    throw v0

    .line 1059
    :pswitch_8
    move v5, v12

    .line 1060
    move v0, v15

    .line 1061
    if-eqz v13, :cond_3b

    .line 1062
    .line 1063
    and-int/lit8 v6, v7, 0x1

    .line 1064
    .line 1065
    and-int/lit8 v10, v7, 0x20

    .line 1066
    .line 1067
    if-nez v10, :cond_3a

    .line 1068
    .line 1069
    and-int/2addr v7, v11

    .line 1070
    if-eqz v7, :cond_30

    .line 1071
    .line 1072
    invoke-interface {v3}, Ladzi;->d()B

    .line 1073
    .line 1074
    .line 1075
    move-result v2

    .line 1076
    and-int/lit16 v2, v2, 0xff

    .line 1077
    .line 1078
    :cond_30
    invoke-static {v4, v8, v2}, Ladzx;->q(III)I

    .line 1079
    .line 1080
    .line 1081
    move-result v15

    .line 1082
    iget-object v12, v1, Ladww;->a:Ladwx;

    .line 1083
    .line 1084
    and-int/2addr v9, v5

    .line 1085
    if-nez v9, :cond_31

    .line 1086
    .line 1087
    int-to-long v6, v15

    .line 1088
    new-instance v14, Ladzg;

    .line 1089
    .line 1090
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 1091
    .line 1092
    .line 1093
    invoke-interface {v3, v6, v7}, Ladzi;->A(J)V

    .line 1094
    .line 1095
    .line 1096
    invoke-interface {v3, v14, v6, v7}, Ladzi;->b(Ladzg;J)J

    .line 1097
    .line 1098
    .line 1099
    iget-object v1, v12, Ladwx;->j:Ladue;

    .line 1100
    .line 1101
    iget-object v4, v12, Ladwx;->d:Ljava/lang/String;

    .line 1102
    .line 1103
    new-instance v6, Ljava/lang/StringBuilder;

    .line 1104
    .line 1105
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 1106
    .line 1107
    .line 1108
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1109
    .line 1110
    .line 1111
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 1112
    .line 1113
    .line 1114
    invoke-virtual {v6, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1115
    .line 1116
    .line 1117
    const-string v0, "] onData"

    .line 1118
    .line 1119
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1120
    .line 1121
    .line 1122
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1123
    .line 1124
    .line 1125
    move-result-object v0

    .line 1126
    new-instance v11, Ladwo;

    .line 1127
    .line 1128
    const/16 v16, 0x0

    .line 1129
    .line 1130
    invoke-direct/range {v11 .. v16}, Ladwo;-><init>(Ladwx;ILadzg;II)V

    .line 1131
    .line 1132
    .line 1133
    invoke-virtual {v1, v0, v11}, Ladue;->e(Ljava/lang/String;Lacxh;)V

    .line 1134
    .line 1135
    .line 1136
    goto/16 :goto_b

    .line 1137
    .line 1138
    :cond_31
    invoke-virtual {v12, v13}, Ladwx;->a(I)Ladxe;

    .line 1139
    .line 1140
    .line 1141
    move-result-object v0

    .line 1142
    if-nez v0, :cond_32

    .line 1143
    .line 1144
    int-to-long v0, v15

    .line 1145
    sget-object v4, Ladwh;->b:Ladwh;

    .line 1146
    .line 1147
    invoke-virtual {v12, v13, v4}, Ladwx;->k(ILadwh;)V

    .line 1148
    .line 1149
    .line 1150
    invoke-virtual {v12, v0, v1}, Ladwx;->g(J)V

    .line 1151
    .line 1152
    .line 1153
    invoke-interface {v3, v0, v1}, Ladzi;->B(J)V

    .line 1154
    .line 1155
    .line 1156
    goto/16 :goto_b

    .line 1157
    .line 1158
    :cond_32
    sget-object v1, Ladtq;->a:Ljava/util/TimeZone;

    .line 1159
    .line 1160
    int-to-long v7, v15

    .line 1161
    iget-object v1, v0, Ladxe;->g:Ladxc;

    .line 1162
    .line 1163
    iget-object v4, v1, Ladxc;->f:Ladxe;

    .line 1164
    .line 1165
    move-wide v9, v7

    .line 1166
    :goto_8
    cmp-long v11, v9, v17

    .line 1167
    .line 1168
    if-lez v11, :cond_38

    .line 1169
    .line 1170
    monitor-enter v4

    .line 1171
    :try_start_c
    iget-boolean v11, v1, Ladxc;->b:Z

    .line 1172
    .line 1173
    iget-object v12, v1, Ladxc;->d:Ladzg;

    .line 1174
    .line 1175
    iget-wide v13, v12, Ladzg;->b:J

    .line 1176
    .line 1177
    add-long/2addr v13, v9

    .line 1178
    move/from16 p0, v6

    .line 1179
    .line 1180
    iget-wide v5, v1, Ladxc;->a:J
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_8

    .line 1181
    .line 1182
    monitor-exit v4

    .line 1183
    cmp-long v5, v13, v5

    .line 1184
    .line 1185
    if-lez v5, :cond_33

    .line 1186
    .line 1187
    invoke-interface {v3, v9, v10}, Ladzi;->B(J)V

    .line 1188
    .line 1189
    .line 1190
    iget-object v1, v1, Ladxc;->f:Ladxe;

    .line 1191
    .line 1192
    sget-object v4, Ladwh;->d:Ladwh;

    .line 1193
    .line 1194
    invoke-virtual {v1, v4}, Ladxe;->h(Ladwh;)V

    .line 1195
    .line 1196
    .line 1197
    goto :goto_a

    .line 1198
    :cond_33
    if-eqz v11, :cond_34

    .line 1199
    .line 1200
    invoke-interface {v3, v9, v10}, Ladzi;->B(J)V

    .line 1201
    .line 1202
    .line 1203
    goto :goto_a

    .line 1204
    :cond_34
    iget-object v5, v1, Ladxc;->c:Ladzg;

    .line 1205
    .line 1206
    invoke-interface {v3, v5, v9, v10}, Ladzi;->b(Ladzg;J)J

    .line 1207
    .line 1208
    .line 1209
    move-result-wide v13

    .line 1210
    const-wide/16 v15, -0x1

    .line 1211
    .line 1212
    cmp-long v6, v13, v15

    .line 1213
    .line 1214
    if-eqz v6, :cond_37

    .line 1215
    .line 1216
    sub-long/2addr v9, v13

    .line 1217
    monitor-enter v4

    .line 1218
    :try_start_d
    iget-boolean v6, v1, Ladxc;->e:Z

    .line 1219
    .line 1220
    if-eqz v6, :cond_35

    .line 1221
    .line 1222
    invoke-virtual {v5}, Ladzg;->z()V

    .line 1223
    .line 1224
    .line 1225
    goto :goto_9

    .line 1226
    :cond_35
    iget-wide v13, v12, Ladzg;->b:J

    .line 1227
    .line 1228
    invoke-virtual {v12, v5}, Ladzg;->M(Laeao;)V

    .line 1229
    .line 1230
    .line 1231
    cmp-long v5, v13, v17

    .line 1232
    .line 1233
    if-nez v5, :cond_36

    .line 1234
    .line 1235
    invoke-virtual {v4}, Ljava/lang/Object;->notifyAll()V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_7

    .line 1236
    .line 1237
    .line 1238
    :cond_36
    :goto_9
    monitor-exit v4

    .line 1239
    move/from16 v6, p0

    .line 1240
    .line 1241
    goto :goto_8

    .line 1242
    :catchall_7
    move-exception v0

    .line 1243
    monitor-exit v4

    .line 1244
    throw v0

    .line 1245
    :cond_37
    new-instance v0, Ljava/io/EOFException;

    .line 1246
    .line 1247
    invoke-direct {v0}, Ljava/io/EOFException;-><init>()V

    .line 1248
    .line 1249
    .line 1250
    throw v0

    .line 1251
    :catchall_8
    move-exception v0

    .line 1252
    monitor-exit v4

    .line 1253
    throw v0

    .line 1254
    :cond_38
    move/from16 p0, v6

    .line 1255
    .line 1256
    invoke-virtual {v1, v7, v8}, Ladxc;->c(J)V

    .line 1257
    .line 1258
    .line 1259
    iget-object v4, v1, Ladxc;->f:Ladxe;

    .line 1260
    .line 1261
    iget-object v1, v1, Ladxc;->d:Ladzg;

    .line 1262
    .line 1263
    :goto_a
    if-eqz p0, :cond_39

    .line 1264
    .line 1265
    sget-object v1, Ladsq;->a:Ladsq;

    .line 1266
    .line 1267
    const/4 v5, 0x1

    .line 1268
    invoke-virtual {v0, v1, v5}, Ladxe;->i(Ladsq;Z)V

    .line 1269
    .line 1270
    .line 1271
    goto :goto_b

    .line 1272
    :cond_39
    const/4 v5, 0x1

    .line 1273
    :goto_b
    int-to-long v0, v2

    .line 1274
    invoke-interface {v3, v0, v1}, Ladzi;->B(J)V

    .line 1275
    .line 1276
    .line 1277
    goto :goto_c

    .line 1278
    :cond_3a
    new-instance v0, Ljava/io/IOException;

    .line 1279
    .line 1280
    const-string v1, "PROTOCOL_ERROR: FLAG_COMPRESSED without SETTINGS_COMPRESS_DATA"

    .line 1281
    .line 1282
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1283
    .line 1284
    .line 1285
    throw v0

    .line 1286
    :cond_3b
    new-instance v0, Ljava/io/IOException;

    .line 1287
    .line 1288
    const-string v1, "PROTOCOL_ERROR: TYPE_DATA streamId == 0"

    .line 1289
    .line 1290
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1291
    .line 1292
    .line 1293
    throw v0

    .line 1294
    :goto_c
    move v2, v5

    .line 1295
    goto :goto_d

    .line 1296
    :cond_3c
    const-string v0, "FRAME_SIZE_ERROR: "

    .line 1297
    .line 1298
    new-instance v1, Ljava/io/IOException;

    .line 1299
    .line 1300
    invoke-static {v4, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 1301
    .line 1302
    .line 1303
    move-result-object v0

    .line 1304
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1305
    .line 1306
    .line 1307
    throw v1

    .line 1308
    :catch_1
    :goto_d
    return v2

    .line 1309
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Ladxa;->b:Ladzi;

    .line 2
    .line 3
    invoke-interface {p0}, Ladzi;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
