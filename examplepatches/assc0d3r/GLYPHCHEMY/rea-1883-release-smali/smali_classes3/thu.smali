.class final Lthu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field final synthetic a:Ljava/lang/Long;

.field final synthetic b:Ladhe;

.field final synthetic c:Lacyu;

.field final synthetic d:Lthw;


# direct methods
.method public constructor <init>(Ljava/lang/Long;Ladhe;Lacyu;Lthw;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lthu;->a:Ljava/lang/Long;

    .line 2
    .line 3
    iput-object p2, p0, Lthu;->b:Ladhe;

    .line 4
    .line 5
    iput-object p3, p0, Lthu;->c:Lacyu;

    .line 6
    .line 7
    iput-object p4, p0, Lthu;->d:Lthw;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lvgi;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lthu;->b(Lvgi;Lacvx;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Lvgi;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p2, Ltht;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ltht;

    .line 7
    .line 8
    iget v1, v0, Ltht;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ltht;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltht;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ltht;-><init>(Lthu;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ltht;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltht;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p1, v0, Ltht;->d:Lvgi;

    .line 37
    .line 38
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto/16 :goto_2

    .line 42
    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    iget-object p2, p0, Lthu;->a:Ljava/lang/Long;

    .line 55
    .line 56
    if-eqz p2, :cond_3

    .line 57
    .line 58
    iget-object v2, p0, Lthu;->d:Lthw;

    .line 59
    .line 60
    invoke-virtual {p2}, Ljava/lang/Number;->longValue()J

    .line 61
    .line 62
    .line 63
    move-result-wide v4

    .line 64
    iget-object p2, v2, Lthw;->g:Lmph;

    .line 65
    .line 66
    invoke-interface {p2}, Lmph;->a()J

    .line 67
    .line 68
    .line 69
    move-result-wide v6

    .line 70
    sub-long/2addr v6, v4

    .line 71
    invoke-static {v6, v7}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    goto :goto_1

    .line 76
    :cond_3
    const/4 p2, 0x0

    .line 77
    :goto_1
    iget-object v2, p0, Lthu;->b:Ladhe;

    .line 78
    .line 79
    sget-object v4, Lthw;->a:Lxhg;

    .line 80
    .line 81
    iget-object v4, p1, Lvgi;->c:Laawg;

    .line 82
    .line 83
    const-string v5, "getBytes(...)"

    .line 84
    .line 85
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    const-string v5, "audioPayload"

    .line 89
    .line 90
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    sget-object v5, Labjf;->a:Labjf;

    .line 94
    .line 95
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    check-cast v5, Laaxb;

    .line 100
    .line 101
    invoke-static {v5}, Lzzp;->a(Laaxb;)Laaql;

    .line 102
    .line 103
    .line 104
    move-result-object v5

    .line 105
    sget-object v6, Labix;->d:Laegx;

    .line 106
    .line 107
    const-string v7, "audioData"

    .line 108
    .line 109
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    sget-object v7, Labix;->a:Labix;

    .line 113
    .line 114
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 115
    .line 116
    .line 117
    move-result-object v7

    .line 118
    const-string v8, "builder"

    .line 119
    .line 120
    invoke-static {v7, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    const-string v8, "value"

    .line 124
    .line 125
    invoke-static {v4, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v7}, Laawz;->O()V

    .line 129
    .line 130
    .line 131
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 132
    .line 133
    check-cast v8, Labix;

    .line 134
    .line 135
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    iget v9, v8, Labix;->b:I

    .line 139
    .line 140
    or-int/2addr v9, v3

    .line 141
    iput v9, v8, Labix;->b:I

    .line 142
    .line 143
    iput-object v4, v8, Labix;->c:Laawg;

    .line 144
    .line 145
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 146
    .line 147
    .line 148
    move-result-object v4

    .line 149
    const-string v7, "build(...)"

    .line 150
    .line 151
    invoke-static {v4, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    check-cast v4, Labix;

    .line 155
    .line 156
    invoke-virtual {v5, v6, v4}, Laaql;->b(Laegx;Ljava/lang/Object;)V

    .line 157
    .line 158
    .line 159
    if-eqz p2, :cond_4

    .line 160
    .line 161
    sget-object v4, Labiy;->g:Laegx;

    .line 162
    .line 163
    const-string v6, "audioInfo"

    .line 164
    .line 165
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    sget-object v6, Labiy;->a:Labiy;

    .line 169
    .line 170
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 171
    .line 172
    .line 173
    move-result-object v6

    .line 174
    invoke-static {v6}, Lzzn;->a(Laawz;)Laaqk;

    .line 175
    .line 176
    .line 177
    move-result-object v6

    .line 178
    iget-object v7, v6, Laaqk;->a:Ljava/lang/Object;

    .line 179
    .line 180
    invoke-virtual {p2}, Lj$/time/Duration;->toMillis()J

    .line 181
    .line 182
    .line 183
    move-result-wide v8

    .line 184
    check-cast v7, Laawz;

    .line 185
    .line 186
    invoke-virtual {v7}, Laawz;->O()V

    .line 187
    .line 188
    .line 189
    iget-object p2, v7, Laawz;->b:Laaxe;

    .line 190
    .line 191
    check-cast p2, Labiy;

    .line 192
    .line 193
    iget v7, p2, Labiy;->b:I

    .line 194
    .line 195
    or-int/lit16 v7, v7, 0x80

    .line 196
    .line 197
    iput v7, p2, Labiy;->b:I

    .line 198
    .line 199
    iput-wide v8, p2, Labiy;->f:J

    .line 200
    .line 201
    invoke-virtual {v6}, Laaqk;->a()Labiy;

    .line 202
    .line 203
    .line 204
    move-result-object p2

    .line 205
    invoke-virtual {v5, v4, p2}, Laaql;->b(Laegx;Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    :cond_4
    invoke-virtual {v5}, Laaql;->a()Labjf;

    .line 209
    .line 210
    .line 211
    move-result-object p2

    .line 212
    iput-object p1, v0, Ltht;->d:Lvgi;

    .line 213
    .line 214
    iput v3, v0, Ltht;->c:I

    .line 215
    .line 216
    invoke-interface {v2, p2, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object p2

    .line 220
    if-eq p2, v1, :cond_6

    .line 221
    .line 222
    :goto_2
    iget-object p0, p0, Lthu;->c:Lacyu;

    .line 223
    .line 224
    iget-boolean p2, p0, Lacyu;->a:Z

    .line 225
    .line 226
    const-string v0, "s3RequestFlow$<anonymous>$<anonymous>"

    .line 227
    .line 228
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/connection/S3AsrConnectionImpl"

    .line 229
    .line 230
    const-string v2, "S3AsrConnectionImpl.kt"

    .line 231
    .line 232
    if-nez p2, :cond_5

    .line 233
    .line 234
    iput-boolean v3, p0, Lacyu;->a:Z

    .line 235
    .line 236
    sget-object p0, Lthw;->a:Lxhg;

    .line 237
    .line 238
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    const/16 p2, 0x6c

    .line 243
    .line 244
    invoke-interface {p0, v1, v0, p2, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object p0

    .line 248
    check-cast p0, Lxhd;

    .line 249
    .line 250
    iget-object p1, p1, Lvgi;->c:Laawg;

    .line 251
    .line 252
    invoke-virtual {p1}, Laawg;->c()I

    .line 253
    .line 254
    .line 255
    move-result p1

    .line 256
    const-string p2, "#s3RequestFlow Sent first audio (%d bytes) [SD]"

    .line 257
    .line 258
    invoke-interface {p0, p2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 259
    .line 260
    .line 261
    goto :goto_3

    .line 262
    :cond_5
    sget-object p0, Lthw;->a:Lxhg;

    .line 263
    .line 264
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    check-cast p0, Lxhd;

    .line 269
    .line 270
    sget-object p2, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 271
    .line 272
    invoke-interface {p0, v3, p2}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 273
    .line 274
    .line 275
    move-result-object p0

    .line 276
    const/16 p2, 0x71

    .line 277
    .line 278
    invoke-interface {p0, v1, v0, p2, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    check-cast p0, Lxhd;

    .line 283
    .line 284
    iget-object p1, p1, Lvgi;->c:Laawg;

    .line 285
    .line 286
    invoke-virtual {p1}, Laawg;->c()I

    .line 287
    .line 288
    .line 289
    move-result p1

    .line 290
    const-string p2, "#s3RequestFlow Sent audio (%d bytes) [SD]"

    .line 291
    .line 292
    invoke-interface {p0, p2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 293
    .line 294
    .line 295
    :goto_3
    sget-object v1, Lactx;->a:Lactx;

    .line 296
    .line 297
    :cond_6
    return-object v1
.end method
