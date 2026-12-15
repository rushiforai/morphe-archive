.class public final Lflb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkti;


# instance fields
.field public a:Lfla;

.field public b:Z

.field public c:Lsna;

.field public d:Z

.field public e:Z

.field public f:Z

.field public g:Z

.field public h:Z

.field public i:I

.field public final j:Laawz;

.field private final k:Lqhw;

.field private l:Lktn;


# direct methods
.method public constructor <init>(Lqhw;II)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxsf;->a:Lxsf;

    .line 5
    .line 6
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lflb;->j:Laawz;

    .line 11
    .line 12
    iput-object p1, p0, Lflb;->k:Lqhw;

    .line 13
    .line 14
    invoke-virtual {v0}, Laawz;->O()V

    .line 15
    .line 16
    .line 17
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 18
    .line 19
    check-cast p0, Lxsf;

    .line 20
    .line 21
    add-int/lit8 p2, p2, -0x1

    .line 22
    .line 23
    iput p2, p0, Lxsf;->c:I

    .line 24
    .line 25
    iget p1, p0, Lxsf;->b:I

    .line 26
    .line 27
    or-int/lit8 p1, p1, 0x1

    .line 28
    .line 29
    iput p1, p0, Lxsf;->b:I

    .line 30
    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast p0, Lxsf;

    .line 37
    .line 38
    iget p1, p0, Lxsf;->b:I

    .line 39
    .line 40
    or-int/lit8 p1, p1, 0x4

    .line 41
    .line 42
    iput p1, p0, Lxsf;->b:I

    .line 43
    .line 44
    iput p3, p0, Lxsf;->e:I

    .line 45
    .line 46
    return-void
.end method

.method private static i(Lktk;)Lxsc;
    .locals 9

    .line 1
    sget-object v0, Lxsc;->a:Lxsc;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lktk;->a:Lktl;

    .line 8
    .line 9
    invoke-virtual {v1}, Lktl;->ordinal()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/16 v2, 0x8

    .line 14
    .line 15
    const/4 v3, 0x3

    .line 16
    const/4 v4, 0x4

    .line 17
    const/4 v5, 0x0

    .line 18
    const/4 v6, 0x2

    .line 19
    packed-switch v1, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    new-instance p0, Ljava/lang/RuntimeException;

    .line 23
    .line 24
    invoke-direct {p0, v5, v5}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :pswitch_0
    move v1, v2

    .line 29
    goto :goto_0

    .line 30
    :pswitch_1
    const/4 v1, 0x7

    .line 31
    goto :goto_0

    .line 32
    :pswitch_2
    const/4 v1, 0x6

    .line 33
    goto :goto_0

    .line 34
    :pswitch_3
    const/4 v1, 0x5

    .line 35
    goto :goto_0

    .line 36
    :pswitch_4
    move v1, v4

    .line 37
    goto :goto_0

    .line 38
    :pswitch_5
    move v1, v3

    .line 39
    goto :goto_0

    .line 40
    :pswitch_6
    move v1, v6

    .line 41
    :goto_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object v7, v0, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v7, Lxsc;

    .line 47
    .line 48
    add-int/lit8 v1, v1, -0x1

    .line 49
    .line 50
    iput v1, v7, Lxsc;->c:I

    .line 51
    .line 52
    iget v1, v7, Lxsc;->b:I

    .line 53
    .line 54
    const/4 v8, 0x1

    .line 55
    or-int/2addr v1, v8

    .line 56
    iput v1, v7, Lxsc;->b:I

    .line 57
    .line 58
    iget-object v1, p0, Lktk;->b:Lktj;

    .line 59
    .line 60
    if-eqz v1, :cond_3

    .line 61
    .line 62
    invoke-virtual {v1}, Lktj;->ordinal()I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-eqz v1, :cond_1

    .line 67
    .line 68
    if-eq v1, v8, :cond_2

    .line 69
    .line 70
    if-ne v1, v6, :cond_0

    .line 71
    .line 72
    move v3, v4

    .line 73
    goto :goto_1

    .line 74
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 75
    .line 76
    invoke-direct {p0, v5, v5}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 77
    .line 78
    .line 79
    throw p0

    .line 80
    :cond_1
    move v3, v6

    .line 81
    :cond_2
    :goto_1
    invoke-virtual {v0}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast v1, Lxsc;

    .line 87
    .line 88
    add-int/lit8 v3, v3, -0x1

    .line 89
    .line 90
    iput v3, v1, Lxsc;->d:I

    .line 91
    .line 92
    iget v3, v1, Lxsc;->b:I

    .line 93
    .line 94
    or-int/2addr v3, v6

    .line 95
    iput v3, v1, Lxsc;->b:I

    .line 96
    .line 97
    :cond_3
    iget-object v1, p0, Lktk;->c:Lj$/time/Duration;

    .line 98
    .line 99
    if-eqz v1, :cond_4

    .line 100
    .line 101
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    .line 102
    .line 103
    .line 104
    move-result-wide v5

    .line 105
    invoke-virtual {v0}, Laawz;->O()V

    .line 106
    .line 107
    .line 108
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 109
    .line 110
    check-cast v1, Lxsc;

    .line 111
    .line 112
    iget v3, v1, Lxsc;->b:I

    .line 113
    .line 114
    or-int/2addr v3, v4

    .line 115
    iput v3, v1, Lxsc;->b:I

    .line 116
    .line 117
    iput-wide v5, v1, Lxsc;->e:J

    .line 118
    .line 119
    :cond_4
    iget-object v1, p0, Lktk;->d:Lj$/time/Duration;

    .line 120
    .line 121
    if-eqz v1, :cond_5

    .line 122
    .line 123
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    .line 124
    .line 125
    .line 126
    move-result-wide v3

    .line 127
    invoke-virtual {v0}, Laawz;->O()V

    .line 128
    .line 129
    .line 130
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 131
    .line 132
    check-cast v1, Lxsc;

    .line 133
    .line 134
    iget v5, v1, Lxsc;->b:I

    .line 135
    .line 136
    or-int/2addr v5, v2

    .line 137
    iput v5, v1, Lxsc;->b:I

    .line 138
    .line 139
    iput-wide v3, v1, Lxsc;->f:J

    .line 140
    .line 141
    :cond_5
    iget-object p0, p0, Lktk;->e:Lkte;

    .line 142
    .line 143
    if-eqz p0, :cond_6

    .line 144
    .line 145
    invoke-virtual {p0}, Lkte;->a()Lsna;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    invoke-static {p0}, Lsmt;->e(Lsna;)I

    .line 150
    .line 151
    .line 152
    move-result p0

    .line 153
    invoke-virtual {v0}, Laawz;->O()V

    .line 154
    .line 155
    .line 156
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 157
    .line 158
    check-cast v1, Lxsc;

    .line 159
    .line 160
    add-int/lit8 p0, p0, -0x1

    .line 161
    .line 162
    iput p0, v1, Lxsc;->g:I

    .line 163
    .line 164
    iget p0, v1, Lxsc;->b:I

    .line 165
    .line 166
    or-int/lit8 p0, p0, 0x10

    .line 167
    .line 168
    iput p0, v1, Lxsc;->b:I

    .line 169
    .line 170
    :cond_6
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    check-cast p0, Lxsc;

    .line 175
    .line 176
    return-object p0

    .line 177
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private final j()V
    .locals 11

    .line 1
    iget v0, p0, Lflb;->i:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lflb;->f:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lflb;->d()V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x1

    .line 13
    iput-boolean v0, p0, Lflb;->h:Z

    .line 14
    .line 15
    iget-object v1, p0, Lflb;->j:Laawz;

    .line 16
    .line 17
    iget-boolean v2, p0, Lflb;->f:Z

    .line 18
    .line 19
    const/4 v3, 0x6

    .line 20
    const/4 v4, 0x4

    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    move v2, v3

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    iget v2, p0, Lflb;->i:I

    .line 26
    .line 27
    if-nez v2, :cond_3

    .line 28
    .line 29
    iget-boolean v2, p0, Lflb;->d:Z

    .line 30
    .line 31
    if-eq v0, v2, :cond_2

    .line 32
    .line 33
    const/4 v2, 0x7

    .line 34
    goto :goto_0

    .line 35
    :cond_2
    move v2, v4

    .line 36
    :cond_3
    :goto_0
    invoke-virtual {v1}, Laawz;->O()V

    .line 37
    .line 38
    .line 39
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 40
    .line 41
    check-cast v5, Lxsf;

    .line 42
    .line 43
    sget-object v6, Lxsf;->a:Lxsf;

    .line 44
    .line 45
    const/4 v6, 0x0

    .line 46
    if-eqz v2, :cond_e

    .line 47
    .line 48
    add-int/lit8 v2, v2, -0x1

    .line 49
    .line 50
    iput v2, v5, Lxsf;->f:I

    .line 51
    .line 52
    iget v2, v5, Lxsf;->b:I

    .line 53
    .line 54
    or-int/lit8 v2, v2, 0x8

    .line 55
    .line 56
    iput v2, v5, Lxsf;->b:I

    .line 57
    .line 58
    iget-object v2, p0, Lflb;->c:Lsna;

    .line 59
    .line 60
    if-eqz v2, :cond_4

    .line 61
    .line 62
    invoke-static {v2}, Lsmt;->e(Lsna;)I

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    invoke-virtual {v1}, Laawz;->O()V

    .line 67
    .line 68
    .line 69
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 70
    .line 71
    check-cast v5, Lxsf;

    .line 72
    .line 73
    add-int/lit8 v2, v2, -0x1

    .line 74
    .line 75
    iput v2, v5, Lxsf;->k:I

    .line 76
    .line 77
    iget v2, v5, Lxsf;->b:I

    .line 78
    .line 79
    or-int/lit16 v2, v2, 0x100

    .line 80
    .line 81
    iput v2, v5, Lxsf;->b:I

    .line 82
    .line 83
    :cond_4
    iget-boolean v2, p0, Lflb;->b:Z

    .line 84
    .line 85
    const/4 v5, 0x0

    .line 86
    if-eqz v2, :cond_d

    .line 87
    .line 88
    iget-object v2, p0, Lflb;->l:Lktn;

    .line 89
    .line 90
    invoke-virtual {v1}, Laawz;->O()V

    .line 91
    .line 92
    .line 93
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 94
    .line 95
    check-cast v7, Lxsf;

    .line 96
    .line 97
    iget v8, v7, Lxsf;->b:I

    .line 98
    .line 99
    and-int/lit8 v8, v8, -0x3

    .line 100
    .line 101
    iput v8, v7, Lxsf;->b:I

    .line 102
    .line 103
    iput v5, v7, Lxsf;->d:I

    .line 104
    .line 105
    if-nez v2, :cond_5

    .line 106
    .line 107
    sget-object v2, Lxsd;->a:Lxsd;

    .line 108
    .line 109
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    invoke-virtual {v2}, Laawz;->O()V

    .line 114
    .line 115
    .line 116
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 117
    .line 118
    check-cast v4, Lxsd;

    .line 119
    .line 120
    iput v3, v4, Lxsd;->c:I

    .line 121
    .line 122
    iget v3, v4, Lxsd;->b:I

    .line 123
    .line 124
    or-int/2addr v3, v0

    .line 125
    iput v3, v4, Lxsd;->b:I

    .line 126
    .line 127
    invoke-virtual {v1}, Laawz;->O()V

    .line 128
    .line 129
    .line 130
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 131
    .line 132
    check-cast v3, Lxsf;

    .line 133
    .line 134
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    check-cast v2, Lxsd;

    .line 139
    .line 140
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    iput-object v2, v3, Lxsf;->l:Lxsd;

    .line 144
    .line 145
    iget v2, v3, Lxsf;->b:I

    .line 146
    .line 147
    or-int/lit16 v2, v2, 0x200

    .line 148
    .line 149
    iput v2, v3, Lxsf;->b:I

    .line 150
    .line 151
    goto/16 :goto_3

    .line 152
    .line 153
    :cond_5
    iget-object v7, v2, Lktn;->c:Lktm;

    .line 154
    .line 155
    invoke-virtual {v7}, Lktm;->ordinal()I

    .line 156
    .line 157
    .line 158
    move-result v8

    .line 159
    const/4 v9, 0x2

    .line 160
    if-eqz v8, :cond_6

    .line 161
    .line 162
    if-ne v8, v0, :cond_7

    .line 163
    .line 164
    sget-object v8, Lxwq;->p:Lxwq;

    .line 165
    .line 166
    invoke-virtual {v1}, Laawz;->O()V

    .line 167
    .line 168
    .line 169
    iget-object v10, v1, Laawz;->b:Laaxe;

    .line 170
    .line 171
    check-cast v10, Lxsf;

    .line 172
    .line 173
    iget v8, v8, Lxwq;->q:I

    .line 174
    .line 175
    iput v8, v10, Lxsf;->d:I

    .line 176
    .line 177
    iget v8, v10, Lxsf;->b:I

    .line 178
    .line 179
    or-int/2addr v8, v9

    .line 180
    iput v8, v10, Lxsf;->b:I

    .line 181
    .line 182
    goto :goto_1

    .line 183
    :cond_6
    sget-object v8, Lxwq;->o:Lxwq;

    .line 184
    .line 185
    invoke-virtual {v1}, Laawz;->O()V

    .line 186
    .line 187
    .line 188
    iget-object v10, v1, Laawz;->b:Laaxe;

    .line 189
    .line 190
    check-cast v10, Lxsf;

    .line 191
    .line 192
    iget v8, v8, Lxwq;->q:I

    .line 193
    .line 194
    iput v8, v10, Lxsf;->d:I

    .line 195
    .line 196
    iget v8, v10, Lxsf;->b:I

    .line 197
    .line 198
    or-int/2addr v8, v9

    .line 199
    iput v8, v10, Lxsf;->b:I

    .line 200
    .line 201
    :cond_7
    :goto_1
    sget-object v8, Lxsd;->a:Lxsd;

    .line 202
    .line 203
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 204
    .line 205
    .line 206
    move-result-object v8

    .line 207
    invoke-virtual {v7}, Lktm;->ordinal()I

    .line 208
    .line 209
    .line 210
    move-result v7

    .line 211
    if-eqz v7, :cond_b

    .line 212
    .line 213
    const/4 v10, 0x3

    .line 214
    if-eq v7, v0, :cond_a

    .line 215
    .line 216
    if-eq v7, v9, :cond_9

    .line 217
    .line 218
    if-eq v7, v10, :cond_8

    .line 219
    .line 220
    if-eq v7, v4, :cond_c

    .line 221
    .line 222
    new-instance p0, Ljava/lang/RuntimeException;

    .line 223
    .line 224
    invoke-direct {p0, v6, v6}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 225
    .line 226
    .line 227
    throw p0

    .line 228
    :cond_8
    const/4 v3, 0x5

    .line 229
    goto :goto_2

    .line 230
    :cond_9
    move v3, v4

    .line 231
    goto :goto_2

    .line 232
    :cond_a
    move v3, v10

    .line 233
    goto :goto_2

    .line 234
    :cond_b
    move v3, v9

    .line 235
    :cond_c
    :goto_2
    invoke-virtual {v8}, Laawz;->O()V

    .line 236
    .line 237
    .line 238
    iget-object v6, v8, Laawz;->b:Laaxe;

    .line 239
    .line 240
    check-cast v6, Lxsd;

    .line 241
    .line 242
    add-int/lit8 v3, v3, -0x1

    .line 243
    .line 244
    iput v3, v6, Lxsd;->c:I

    .line 245
    .line 246
    iget v3, v6, Lxsd;->b:I

    .line 247
    .line 248
    or-int/2addr v3, v0

    .line 249
    iput v3, v6, Lxsd;->b:I

    .line 250
    .line 251
    iget-object v3, v2, Lktn;->a:Lktk;

    .line 252
    .line 253
    invoke-static {v3}, Lflb;->i(Lktk;)Lxsc;

    .line 254
    .line 255
    .line 256
    move-result-object v3

    .line 257
    invoke-virtual {v8}, Laawz;->O()V

    .line 258
    .line 259
    .line 260
    iget-object v6, v8, Laawz;->b:Laaxe;

    .line 261
    .line 262
    check-cast v6, Lxsd;

    .line 263
    .line 264
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 265
    .line 266
    .line 267
    iput-object v3, v6, Lxsd;->d:Lxsc;

    .line 268
    .line 269
    iget v3, v6, Lxsd;->b:I

    .line 270
    .line 271
    or-int/2addr v3, v9

    .line 272
    iput v3, v6, Lxsd;->b:I

    .line 273
    .line 274
    iget-object v2, v2, Lktn;->b:Lktk;

    .line 275
    .line 276
    invoke-static {v2}, Lflb;->i(Lktk;)Lxsc;

    .line 277
    .line 278
    .line 279
    move-result-object v2

    .line 280
    invoke-virtual {v8}, Laawz;->O()V

    .line 281
    .line 282
    .line 283
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 284
    .line 285
    check-cast v3, Lxsd;

    .line 286
    .line 287
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    iput-object v2, v3, Lxsd;->e:Lxsc;

    .line 291
    .line 292
    iget v2, v3, Lxsd;->b:I

    .line 293
    .line 294
    or-int/2addr v2, v4

    .line 295
    iput v2, v3, Lxsd;->b:I

    .line 296
    .line 297
    invoke-virtual {v1}, Laawz;->O()V

    .line 298
    .line 299
    .line 300
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 301
    .line 302
    check-cast v2, Lxsf;

    .line 303
    .line 304
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 305
    .line 306
    .line 307
    move-result-object v3

    .line 308
    check-cast v3, Lxsd;

    .line 309
    .line 310
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    iput-object v3, v2, Lxsf;->l:Lxsd;

    .line 314
    .line 315
    iget v3, v2, Lxsf;->b:I

    .line 316
    .line 317
    or-int/lit16 v3, v3, 0x200

    .line 318
    .line 319
    iput v3, v2, Lxsf;->b:I

    .line 320
    .line 321
    :cond_d
    :goto_3
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 322
    .line 323
    .line 324
    move-result-object v1

    .line 325
    check-cast v1, Lxsf;

    .line 326
    .line 327
    iget-object p0, p0, Lflb;->k:Lqhw;

    .line 328
    .line 329
    sget-object v2, Lfkv;->b:Lfkv;

    .line 330
    .line 331
    new-array v0, v0, [Ljava/lang/Object;

    .line 332
    .line 333
    aput-object v1, v0, v5

    .line 334
    .line 335
    invoke-interface {p0, v2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 336
    .line 337
    .line 338
    return-void

    .line 339
    :cond_e
    throw v6
.end method


# virtual methods
.method public final a(Lktn;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lflb;->h:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Lflb;->b:Z

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lflb;->l:Lktn;

    .line 10
    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    iput-object p1, p0, Lflb;->l:Lktn;

    .line 14
    .line 15
    iget-object p1, p1, Lktn;->c:Lktm;

    .line 16
    .line 17
    sget-object v0, Lktm;->d:Lktm;

    .line 18
    .line 19
    if-ne p1, v0, :cond_0

    .line 20
    .line 21
    iget p1, p0, Lflb;->i:I

    .line 22
    .line 23
    if-nez p1, :cond_0

    .line 24
    .line 25
    const/4 p1, 0x1

    .line 26
    iput-boolean p1, p0, Lflb;->f:Z

    .line 27
    .line 28
    :cond_0
    invoke-virtual {p0}, Lflb;->g()Z

    .line 29
    .line 30
    .line 31
    :cond_1
    return-void
.end method

.method final b()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lflb;->h:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lflb;->j()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final c(Lsna;Lj$/time/Duration;Lxwq;)V
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-virtual {p0, v0, p2, p3}, Lflb;->h(ILj$/time/Duration;Lxwq;)Z

    .line 3
    .line 4
    .line 5
    move-result p2

    .line 6
    if-eqz p2, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lflb;->j:Laawz;

    .line 9
    .line 10
    invoke-static {p1}, Lsmt;->e(Lsna;)I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    invoke-virtual {p0}, Laawz;->O()V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 18
    .line 19
    check-cast p0, Lxsf;

    .line 20
    .line 21
    sget-object p2, Lxsf;->a:Lxsf;

    .line 22
    .line 23
    add-int/lit8 p1, p1, -0x1

    .line 24
    .line 25
    iput p1, p0, Lxsf;->j:I

    .line 26
    .line 27
    iget p1, p0, Lxsf;->b:I

    .line 28
    .line 29
    or-int/lit16 p1, p1, 0x80

    .line 30
    .line 31
    iput p1, p0, Lxsf;->b:I

    .line 32
    .line 33
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 3

    .line 1
    iget-object v0, p0, Lflb;->a:Lfla;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, v0, Lfla;->a:Lsna;

    .line 6
    .line 7
    iget-object v2, v0, Lfla;->b:Lj$/time/Duration;

    .line 8
    .line 9
    iget-object v0, v0, Lfla;->c:Lxwq;

    .line 10
    .line 11
    invoke-virtual {p0, v1, v2, v0}, Lflb;->c(Lsna;Lj$/time/Duration;Lxwq;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final e(Lj$/time/Duration;)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lflb;->h:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lflb;->j:Laawz;

    .line 6
    .line 7
    invoke-virtual {p1}, Lj$/time/Duration;->toMillis()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    invoke-virtual {p0}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast p0, Lxsf;

    .line 17
    .line 18
    sget-object p1, Lxsf;->a:Lxsf;

    .line 19
    .line 20
    iget p1, p0, Lxsf;->b:I

    .line 21
    .line 22
    or-int/lit16 p1, p1, 0x400

    .line 23
    .line 24
    iput p1, p0, Lxsf;->b:I

    .line 25
    .line 26
    iput-wide v0, p0, Lxsf;->m:J

    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method public final f(Lxwq;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lflb;->j:Laawz;

    .line 2
    .line 3
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 4
    .line 5
    check-cast v0, Lxsf;

    .line 6
    .line 7
    iget v0, v0, Lxsf;->b:I

    .line 8
    .line 9
    and-int/lit8 v0, v0, 0x2

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Laawz;->O()V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 17
    .line 18
    check-cast p0, Lxsf;

    .line 19
    .line 20
    iget p1, p1, Lxwq;->q:I

    .line 21
    .line 22
    iput p1, p0, Lxsf;->d:I

    .line 23
    .line 24
    iget p1, p0, Lxsf;->b:I

    .line 25
    .line 26
    or-int/lit8 p1, p1, 0x2

    .line 27
    .line 28
    iput p1, p0, Lxsf;->b:I

    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final g()Z
    .locals 2

    .line 1
    iget-boolean v0, p0, Lflb;->h:Z

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    iget-boolean v0, p0, Lflb;->b:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lflb;->l:Lktn;

    .line 10
    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    :cond_0
    iget v0, p0, Lflb;->i:I

    .line 14
    .line 15
    if-nez v0, :cond_1

    .line 16
    .line 17
    iget-boolean v0, p0, Lflb;->f:Z

    .line 18
    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    iget-boolean v0, p0, Lflb;->g:Z

    .line 22
    .line 23
    if-nez v0, :cond_1

    .line 24
    .line 25
    iget-object v0, p0, Lflb;->l:Lktn;

    .line 26
    .line 27
    if-eqz v0, :cond_2

    .line 28
    .line 29
    iget-object v0, v0, Lktn;->c:Lktm;

    .line 30
    .line 31
    invoke-virtual {v0}, Lktm;->ordinal()I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_2

    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    if-eq v0, v1, :cond_2

    .line 39
    .line 40
    const/4 v1, 0x2

    .line 41
    if-eq v0, v1, :cond_2

    .line 42
    .line 43
    const/4 v1, 0x3

    .line 44
    if-eq v0, v1, :cond_1

    .line 45
    .line 46
    const/4 v1, 0x4

    .line 47
    if-eq v0, v1, :cond_1

    .line 48
    .line 49
    new-instance p0, Ljava/lang/RuntimeException;

    .line 50
    .line 51
    const/4 v0, 0x0

    .line 52
    invoke-direct {p0, v0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 53
    .line 54
    .line 55
    throw p0

    .line 56
    :cond_1
    invoke-direct {p0}, Lflb;->j()V

    .line 57
    .line 58
    .line 59
    :cond_2
    iget-boolean p0, p0, Lflb;->h:Z

    .line 60
    .line 61
    return p0
.end method

.method public final h(ILj$/time/Duration;Lxwq;)Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lflb;->h:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget v0, p0, Lflb;->i:I

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-boolean v0, p0, Lflb;->f:Z

    .line 10
    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    iput p1, p0, Lflb;->i:I

    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    iput-object p1, p0, Lflb;->a:Lfla;

    .line 17
    .line 18
    invoke-virtual {p0, p3}, Lflb;->f(Lxwq;)V

    .line 19
    .line 20
    .line 21
    if-eqz p2, :cond_0

    .line 22
    .line 23
    iget-object p0, p0, Lflb;->j:Laawz;

    .line 24
    .line 25
    invoke-virtual {p2}, Lj$/time/Duration;->toMillis()J

    .line 26
    .line 27
    .line 28
    move-result-wide p1

    .line 29
    invoke-virtual {p0}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast p0, Lxsf;

    .line 35
    .line 36
    sget-object p3, Lxsf;->a:Lxsf;

    .line 37
    .line 38
    iget p3, p0, Lxsf;->b:I

    .line 39
    .line 40
    or-int/lit8 p3, p3, 0x10

    .line 41
    .line 42
    iput p3, p0, Lxsf;->b:I

    .line 43
    .line 44
    iput-wide p1, p0, Lxsf;->g:J

    .line 45
    .line 46
    :cond_0
    const/4 p0, 0x1

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    const/4 p0, 0x0

    .line 49
    :goto_0
    return p0
.end method
