.class public final Lthk;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxw;[BLacvx;I)V
    .locals 0

    .line 1
    iput p4, p0, Lthk;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lthk;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lthk;->c:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lj$/time/Duration;Luel;Lacvx;I)V
    .locals 0

    .line 12
    iput p4, p0, Lthk;->$cid:I

    iput-object p1, p0, Lthk;->c:Ljava/lang/Object;

    iput-object p2, p0, Lthk;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ltcr;Ltbx;Lacvx;I)V
    .locals 0

    .line 13
    iput p4, p0, Lthk;->$cid:I

    iput-object p1, p0, Lthk;->c:Ljava/lang/Object;

    iput-object p2, p0, Lthk;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ltkw;Ljava/util/Collection;Lacvx;I)V
    .locals 0

    .line 14
    iput p4, p0, Lthk;->$cid:I

    iput-object p1, p0, Lthk;->b:Ljava/lang/Object;

    iput-object p2, p0, Lthk;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ltkw;Ljava/util/Locale;Lacvx;I)V
    .locals 0

    .line 15
    iput p4, p0, Lthk;->$cid:I

    iput-object p1, p0, Lthk;->b:Ljava/lang/Object;

    iput-object p2, p0, Lthk;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Luel;Luea;Lacvx;I)V
    .locals 0

    .line 16
    iput p4, p0, Lthk;->$cid:I

    iput-object p1, p0, Lthk;->c:Ljava/lang/Object;

    iput-object p2, p0, Lthk;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lthk;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    check-cast p1, Ladci;

    .line 18
    .line 19
    check-cast p2, Lacvx;

    .line 20
    .line 21
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    sget-object p1, Lactx;->a:Lactx;

    .line 26
    .line 27
    check-cast p0, Lthk;

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lthk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    check-cast p1, Ladci;

    .line 35
    .line 36
    check-cast p2, Lacvx;

    .line 37
    .line 38
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    sget-object p1, Lactx;->a:Lactx;

    .line 43
    .line 44
    check-cast p0, Lthk;

    .line 45
    .line 46
    invoke-virtual {p0, p1}, Lthk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :cond_1
    check-cast p1, Ladci;

    .line 52
    .line 53
    check-cast p2, Lacvx;

    .line 54
    .line 55
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    sget-object p1, Lactx;->a:Lactx;

    .line 60
    .line 61
    check-cast p0, Lthk;

    .line 62
    .line 63
    invoke-virtual {p0, p1}, Lthk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    goto :goto_0

    .line 68
    :cond_2
    check-cast p1, Ladci;

    .line 69
    .line 70
    check-cast p2, Lacvx;

    .line 71
    .line 72
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    sget-object p1, Lactx;->a:Lactx;

    .line 77
    .line 78
    check-cast p0, Lthk;

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Lthk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    goto :goto_0

    .line 85
    :cond_3
    check-cast p1, Ladci;

    .line 86
    .line 87
    check-cast p2, Lacvx;

    .line 88
    .line 89
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    sget-object p1, Lactx;->a:Lactx;

    .line 94
    .line 95
    check-cast p0, Lthk;

    .line 96
    .line 97
    invoke-virtual {p0, p1}, Lthk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    goto :goto_0

    .line 102
    :cond_4
    check-cast p1, Ladci;

    .line 103
    .line 104
    check-cast p2, Lacvx;

    .line 105
    .line 106
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    sget-object p1, Lactx;->a:Lactx;

    .line 111
    .line 112
    check-cast p0, Lthk;

    .line 113
    .line 114
    invoke-virtual {p0, p1}, Lthk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lthk;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_d

    .line 5
    .line 6
    if-eq v0, v1, :cond_b

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    const/4 v3, 0x0

    .line 10
    if-eq v0, v2, :cond_8

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq v0, v2, :cond_7

    .line 14
    .line 15
    const/4 v2, 0x4

    .line 16
    if-eq v0, v2, :cond_0

    .line 17
    .line 18
    sget-object v0, Lacwf;->a:Lacwf;

    .line 19
    .line 20
    iget v2, p0, Lthk;->a:I

    .line 21
    .line 22
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    if-nez v2, :cond_12

    .line 26
    .line 27
    iget-object p1, p0, Lthk;->c:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object v2, p0, Lthk;->b:Ljava/lang/Object;

    .line 30
    .line 31
    iput v1, p0, Lthk;->a:I

    .line 32
    .line 33
    check-cast v2, Luea;

    .line 34
    .line 35
    check-cast p1, Luel;

    .line 36
    .line 37
    invoke-static {p1, v2, p0}, Luel;->b(Luel;Luea;Lacvx;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    if-ne p1, v0, :cond_12

    .line 42
    .line 43
    goto/16 :goto_2

    .line 44
    .line 45
    :cond_0
    sget-object v0, Lacwf;->a:Lacwf;

    .line 46
    .line 47
    iget v2, p0, Lthk;->a:I

    .line 48
    .line 49
    if-eqz v2, :cond_1

    .line 50
    .line 51
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    :try_start_1
    iget-object p1, p0, Lthk;->c:Ljava/lang/Object;

    .line 59
    .line 60
    iput v1, p0, Lthk;->a:I

    .line 61
    .line 62
    sget-object v1, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 63
    .line 64
    move-object v2, p1

    .line 65
    check-cast v2, Lj$/time/Duration;

    .line 66
    .line 67
    invoke-virtual {v2, v1}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-gtz v1, :cond_2

    .line 72
    .line 73
    const-wide/16 v1, 0x0

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_2
    sget-object v1, Lj$/time/temporal/ChronoUnit;->MILLIS:Lj$/time/temporal/ChronoUnit;

    .line 77
    .line 78
    invoke-virtual {v1}, Lj$/time/temporal/ChronoUnit;->getDuration()Lj$/time/Duration;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    move-object v2, p1

    .line 83
    check-cast v2, Lj$/time/Duration;

    .line 84
    .line 85
    invoke-virtual {v2, v1}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    if-gtz v1, :cond_3

    .line 90
    .line 91
    const-wide/16 v1, 0x1

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_3
    move-object v1, p1

    .line 95
    check-cast v1, Lj$/time/Duration;

    .line 96
    .line 97
    invoke-virtual {v1}, Lj$/time/Duration;->getSeconds()J

    .line 98
    .line 99
    .line 100
    move-result-wide v1

    .line 101
    const-wide v3, 0x20c49ba5e353f7L

    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    cmp-long v1, v1, v3

    .line 107
    .line 108
    if-ltz v1, :cond_5

    .line 109
    .line 110
    move-object v1, p1

    .line 111
    check-cast v1, Lj$/time/Duration;

    .line 112
    .line 113
    invoke-virtual {v1}, Lj$/time/Duration;->getSeconds()J

    .line 114
    .line 115
    .line 116
    move-result-wide v1

    .line 117
    cmp-long v1, v1, v3

    .line 118
    .line 119
    const-wide v2, 0x7fffffffffffffffL

    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    if-nez v1, :cond_4

    .line 125
    .line 126
    move-object v1, p1

    .line 127
    check-cast v1, Lj$/time/Duration;

    .line 128
    .line 129
    invoke-virtual {v1}, Lj$/time/Duration;->getNano()I

    .line 130
    .line 131
    .line 132
    move-result v1

    .line 133
    const v4, 0x3019d7c0

    .line 134
    .line 135
    .line 136
    if-lt v1, v4, :cond_5

    .line 137
    .line 138
    :cond_4
    move-wide v1, v2

    .line 139
    goto :goto_0

    .line 140
    :cond_5
    check-cast p1, Lj$/time/Duration;

    .line 141
    .line 142
    invoke-virtual {p1}, Lj$/time/Duration;->toMillis()J

    .line 143
    .line 144
    .line 145
    move-result-wide v1

    .line 146
    :goto_0
    invoke-static {v1, v2, p0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    if-eq p1, v0, :cond_6

    .line 151
    .line 152
    sget-object p1, Lactx;->a:Lactx;
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0

    .line 153
    .line 154
    :cond_6
    if-eq p1, v0, :cond_f

    .line 155
    .line 156
    :goto_1
    sget-object p1, Luel;->a:Lxhg;

    .line 157
    .line 158
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    const/16 v0, 0x1c5

    .line 163
    .line 164
    const-string v1, "PrivateArateaClientImpl.kt"

    .line 165
    .line 166
    const-string v2, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl"

    .line 167
    .line 168
    const-string v3, "resetIdleTimer$<anonymous>$<anonymous>"

    .line 169
    .line 170
    invoke-interface {p1, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    check-cast p1, Lxhd;

    .line 175
    .line 176
    iget-object v0, p0, Lthk;->c:Ljava/lang/Object;

    .line 177
    .line 178
    const-string v1, "Idle timer for PrivateArateaClient expired after %s. Closing session."

    .line 179
    .line 180
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    iget-object p0, p0, Lthk;->b:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast p0, Luel;

    .line 186
    .line 187
    invoke-virtual {p0}, Luel;->f()V

    .line 188
    .line 189
    .line 190
    sget-object p1, Lactx;->a:Lactx;

    .line 191
    .line 192
    return-object p1

    .line 193
    :catch_0
    sget-object p1, Lactx;->a:Lactx;

    .line 194
    .line 195
    return-object p1

    .line 196
    :cond_7
    sget-object v0, Lacwf;->a:Lacwf;

    .line 197
    .line 198
    iget v2, p0, Lthk;->a:I

    .line 199
    .line 200
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    if-nez v2, :cond_a

    .line 204
    .line 205
    iget-object p1, p0, Lthk;->b:Ljava/lang/Object;

    .line 206
    .line 207
    iget-object v2, p0, Lthk;->c:Ljava/lang/Object;

    .line 208
    .line 209
    iput v1, p0, Lthk;->a:I

    .line 210
    .line 211
    check-cast p1, Ltkw;

    .line 212
    .line 213
    invoke-virtual {p1, v2, p0}, Ltkw;->b(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    if-ne p0, v0, :cond_a

    .line 218
    .line 219
    goto :goto_2

    .line 220
    :cond_8
    sget-object v0, Lacwf;->a:Lacwf;

    .line 221
    .line 222
    iget v2, p0, Lthk;->a:I

    .line 223
    .line 224
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    if-nez v2, :cond_a

    .line 228
    .line 229
    iget-object p1, p0, Lthk;->b:Ljava/lang/Object;

    .line 230
    .line 231
    iget-object v2, p0, Lthk;->c:Ljava/lang/Object;

    .line 232
    .line 233
    iput v1, p0, Lthk;->a:I

    .line 234
    .line 235
    invoke-static {v2}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 236
    .line 237
    .line 238
    move-result-object v1

    .line 239
    check-cast p1, Ltkw;

    .line 240
    .line 241
    invoke-virtual {p1, v1, p0}, Ltkw;->b(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    if-eq p0, v0, :cond_9

    .line 246
    .line 247
    sget-object p0, Lactx;->a:Lactx;

    .line 248
    .line 249
    :cond_9
    if-eq p0, v0, :cond_f

    .line 250
    .line 251
    :cond_a
    move-object p1, v3

    .line 252
    goto :goto_4

    .line 253
    :cond_b
    sget-object v0, Lacwf;->a:Lacwf;

    .line 254
    .line 255
    iget v2, p0, Lthk;->a:I

    .line 256
    .line 257
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 258
    .line 259
    .line 260
    if-nez v2, :cond_c

    .line 261
    .line 262
    iget-object p1, p0, Lthk;->c:Ljava/lang/Object;

    .line 263
    .line 264
    iget-object v2, p0, Lthk;->b:Ljava/lang/Object;

    .line 265
    .line 266
    iput v1, p0, Lthk;->a:I

    .line 267
    .line 268
    check-cast v2, Ltbx;

    .line 269
    .line 270
    check-cast p1, Ltcr;

    .line 271
    .line 272
    invoke-virtual {p1, v2, p0}, Ltcr;->e(Ltbx;Lacvx;)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    move-result-object p1

    .line 276
    if-eq p1, v0, :cond_f

    .line 277
    .line 278
    :cond_c
    check-cast p1, Ljava/util/Collection;

    .line 279
    .line 280
    invoke-static {p1}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 281
    .line 282
    .line 283
    move-result-object p1

    .line 284
    goto :goto_4

    .line 285
    :cond_d
    sget-object v0, Lacwf;->a:Lacwf;

    .line 286
    .line 287
    iget v2, p0, Lthk;->a:I

    .line 288
    .line 289
    if-eqz v2, :cond_e

    .line 290
    .line 291
    :try_start_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1

    .line 292
    .line 293
    .line 294
    goto :goto_3

    .line 295
    :cond_e
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 296
    .line 297
    .line 298
    :try_start_3
    iget-object p1, p0, Lthk;->b:Ljava/lang/Object;

    .line 299
    .line 300
    iget-object v2, p0, Lthk;->c:Ljava/lang/Object;

    .line 301
    .line 302
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 303
    .line 304
    .line 305
    iput v1, p0, Lthk;->a:I

    .line 306
    .line 307
    invoke-interface {p1, v2, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 308
    .line 309
    .line 310
    move-result-object p0
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1

    .line 311
    if-ne p0, v0, :cond_11

    .line 312
    .line 313
    :cond_f
    :goto_2
    move-object p1, v0

    .line 314
    goto :goto_4

    .line 315
    :catch_1
    move-exception p0

    .line 316
    instance-of p1, p0, Ljava/util/concurrent/CancellationException;

    .line 317
    .line 318
    if-nez p1, :cond_10

    .line 319
    .line 320
    instance-of p1, p0, Ladgm;

    .line 321
    .line 322
    if-nez p1, :cond_10

    .line 323
    .line 324
    sget-object p1, Lthm;->a:Lxhg;

    .line 325
    .line 326
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 327
    .line 328
    .line 329
    move-result-object p1

    .line 330
    check-cast p1, Lxhd;

    .line 331
    .line 332
    invoke-interface {p1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object p0

    .line 336
    const/16 p1, 0x63

    .line 337
    .line 338
    const-string v0, "LibOggOpusEncoder.kt"

    .line 339
    .line 340
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/audio/LibOggOpusEncoder"

    .line 341
    .line 342
    const-string v2, "encode$<anonymous>$<anonymous>"

    .line 343
    .line 344
    invoke-interface {p0, v1, v2, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    check-cast p0, Lxhd;

    .line 349
    .line 350
    const-string p1, "Failed to emit flushed OggOpus bytes. [SD]"

    .line 351
    .line 352
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    goto :goto_3

    .line 356
    :cond_10
    sget-object p0, Lthm;->a:Lxhg;

    .line 357
    .line 358
    :cond_11
    :goto_3
    sget-object p1, Lactx;->a:Lactx;

    .line 359
    .line 360
    :cond_12
    :goto_4
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget p1, p0, Lthk;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_4

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_3

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p1, v0, :cond_2

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p1, v0, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Lthk;->c:Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    if-eq p1, v1, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lthk;->b:Ljava/lang/Object;

    .line 20
    .line 21
    new-instance p1, Lthk;

    .line 22
    .line 23
    check-cast p0, Luea;

    .line 24
    .line 25
    check-cast v0, Luel;

    .line 26
    .line 27
    const/4 v1, 0x5

    .line 28
    invoke-direct {p1, v0, p0, p2, v1}, Lthk;-><init>(Luel;Luea;Lacvx;I)V

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    iget-object p0, p0, Lthk;->b:Ljava/lang/Object;

    .line 33
    .line 34
    new-instance p1, Lthk;

    .line 35
    .line 36
    check-cast p0, Luel;

    .line 37
    .line 38
    check-cast v0, Lj$/time/Duration;

    .line 39
    .line 40
    invoke-direct {p1, v0, p0, p2, v1}, Lthk;-><init>(Lj$/time/Duration;Luel;Lacvx;I)V

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_1
    iget-object p1, p0, Lthk;->b:Ljava/lang/Object;

    .line 45
    .line 46
    iget-object p0, p0, Lthk;->c:Ljava/lang/Object;

    .line 47
    .line 48
    new-instance v1, Lthk;

    .line 49
    .line 50
    check-cast p1, Ltkw;

    .line 51
    .line 52
    invoke-direct {v1, p1, p0, p2, v0}, Lthk;-><init>(Ltkw;Ljava/util/Collection;Lacvx;I)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    iget-object p1, p0, Lthk;->b:Ljava/lang/Object;

    .line 57
    .line 58
    iget-object p0, p0, Lthk;->c:Ljava/lang/Object;

    .line 59
    .line 60
    new-instance v1, Lthk;

    .line 61
    .line 62
    check-cast p0, Ljava/util/Locale;

    .line 63
    .line 64
    check-cast p1, Ltkw;

    .line 65
    .line 66
    invoke-direct {v1, p1, p0, p2, v0}, Lthk;-><init>(Ltkw;Ljava/util/Locale;Lacvx;I)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_3
    iget-object p1, p0, Lthk;->c:Ljava/lang/Object;

    .line 71
    .line 72
    iget-object p0, p0, Lthk;->b:Ljava/lang/Object;

    .line 73
    .line 74
    new-instance v1, Lthk;

    .line 75
    .line 76
    check-cast p0, Ltbx;

    .line 77
    .line 78
    check-cast p1, Ltcr;

    .line 79
    .line 80
    invoke-direct {v1, p1, p0, p2, v0}, Lthk;-><init>(Ltcr;Ltbx;Lacvx;I)V

    .line 81
    .line 82
    .line 83
    :goto_0
    move-object p1, v1

    .line 84
    goto :goto_1

    .line 85
    :cond_4
    new-instance p1, Lthk;

    .line 86
    .line 87
    iget-object v0, p0, Lthk;->b:Ljava/lang/Object;

    .line 88
    .line 89
    iget-object p0, p0, Lthk;->c:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, [B

    .line 92
    .line 93
    const/4 v1, 0x0

    .line 94
    invoke-direct {p1, v0, p0, p2, v1}, Lthk;-><init>(Lacxw;[BLacvx;I)V

    .line 95
    .line 96
    .line 97
    :goto_1
    return-object p1
.end method
