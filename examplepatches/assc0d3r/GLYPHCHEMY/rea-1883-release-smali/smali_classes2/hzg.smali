.class public final synthetic Lhzg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;JI)V
    .locals 0

    .line 1
    iput p4, p0, Lhzg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhzg;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-wide p2, p0, Lhzg;->a:J

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lhzg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_7

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_6

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq v0, v2, :cond_2

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq v0, v2, :cond_1

    .line 14
    .line 15
    const/4 v2, 0x4

    .line 16
    if-eq v0, v2, :cond_0

    .line 17
    .line 18
    check-cast p1, Lj$/util/Optional;

    .line 19
    .line 20
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_8

    .line 25
    .line 26
    iget-wide v2, p0, Lhzg;->a:J

    .line 27
    .line 28
    iget-object p0, p0, Lhzg;->b:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Ltbk;

    .line 31
    .line 32
    iget-object v0, p0, Ltbk;->c:Ljava/util/concurrent/atomic/AtomicLong;

    .line 33
    .line 34
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 35
    .line 36
    .line 37
    move-result-wide v4

    .line 38
    cmp-long v0, v2, v4

    .line 39
    .line 40
    if-nez v0, :cond_8

    .line 41
    .line 42
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Ltbq;

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Ltbk;->k(Ltbq;)V

    .line 49
    .line 50
    .line 51
    return-object v1

    .line 52
    :cond_0
    check-cast p1, [B

    .line 53
    .line 54
    iget-wide v0, p0, Lhzg;->a:J

    .line 55
    .line 56
    iget-object p0, p0, Lhzg;->b:Ljava/lang/Object;

    .line 57
    .line 58
    new-instance v2, Lsjg;

    .line 59
    .line 60
    check-cast p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 61
    .line 62
    invoke-direct {v2, p0, p1, v0, v1}, Lsjg;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;[BJ)V

    .line 63
    .line 64
    .line 65
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->c:Lnka;

    .line 66
    .line 67
    invoke-virtual {p0, v2}, Lnka;->a(Lnjv;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    move-object v1, p0

    .line 72
    check-cast v1, [B

    .line 73
    .line 74
    return-object v1

    .line 75
    :cond_1
    check-cast p1, Lwze;

    .line 76
    .line 77
    invoke-virtual {p1}, Lwze;->d()Lwyn;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    sget-object p1, Lpis;->f:Lpis;

    .line 86
    .line 87
    iget-wide v2, p0, Lhzg;->a:J

    .line 88
    .line 89
    iget-object p0, p0, Lhzg;->b:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Lphv;

    .line 92
    .line 93
    invoke-virtual {p0, p1, v2, v3}, Lphv;->c(Lqif;J)V

    .line 94
    .line 95
    .line 96
    return-object v1

    .line 97
    :cond_2
    check-cast p1, Lsft;

    .line 98
    .line 99
    const/4 v0, 0x0

    .line 100
    if-eqz p1, :cond_5

    .line 101
    .line 102
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    move v2, v0

    .line 107
    :goto_0
    iget-wide v3, p0, Lhzg;->a:J

    .line 108
    .line 109
    int-to-long v5, v0

    .line 110
    cmp-long v3, v5, v3

    .line 111
    .line 112
    if-gtz v3, :cond_4

    .line 113
    .line 114
    const-string v3, "now"

    .line 115
    .line 116
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {p1}, Lsft;->f()Lj$/time/Instant;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    invoke-static {v3}, Lnrp;->R(Lj$/time/Instant;)J

    .line 124
    .line 125
    .line 126
    move-result-wide v3

    .line 127
    invoke-static {v1}, Lnrp;->R(Lj$/time/Instant;)J

    .line 128
    .line 129
    .line 130
    move-result-wide v5

    .line 131
    sub-long/2addr v5, v3

    .line 132
    iget-object v3, p1, Lsft;->a:Lsgo;

    .line 133
    .line 134
    iget-object v3, v3, Lsgo;->i:Laaxl;

    .line 135
    .line 136
    const-string v4, "getDailyCountersList(...)"

    .line 137
    .line 138
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    long-to-int v4, v5

    .line 142
    sub-int v4, v0, v4

    .line 143
    .line 144
    invoke-static {v3, v4}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v3

    .line 148
    check-cast v3, Ljava/lang/Integer;

    .line 149
    .line 150
    if-eqz v3, :cond_3

    .line 151
    .line 152
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 153
    .line 154
    .line 155
    move-result v3

    .line 156
    if-lez v3, :cond_3

    .line 157
    .line 158
    add-int/lit8 v2, v2, 0x1

    .line 159
    .line 160
    :cond_3
    add-int/lit8 v0, v0, 0x1

    .line 161
    .line 162
    goto :goto_0

    .line 163
    :cond_4
    move v0, v2

    .line 164
    :cond_5
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 165
    .line 166
    .line 167
    move-result-object v1

    .line 168
    goto :goto_1

    .line 169
    :cond_6
    iget-object v0, p0, Lhzg;->b:Ljava/lang/Object;

    .line 170
    .line 171
    check-cast v0, Lgsq;

    .line 172
    .line 173
    iget-object v0, v0, Lgsq;->d:Lgtb;

    .line 174
    .line 175
    move-object v1, p1

    .line 176
    check-cast v1, Lwyx;

    .line 177
    .line 178
    iget-wide p0, p0, Lhzg;->a:J

    .line 179
    .line 180
    invoke-virtual {v0, v1, p0, p1}, Lgtb;->c(Lwyx;J)V

    .line 181
    .line 182
    .line 183
    goto :goto_1

    .line 184
    :cond_7
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 185
    .line 186
    sget-object v0, Lhzh;->a:Lxhg;

    .line 187
    .line 188
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    check-cast v0, Lxhd;

    .line 193
    .line 194
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    check-cast p1, Lxhd;

    .line 199
    .line 200
    const/16 v0, 0x1db

    .line 201
    .line 202
    const-string v2, "JarvisPromptHandlerImpl.java"

    .line 203
    .line 204
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptHandlerImpl"

    .line 205
    .line 206
    const-string v4, "getGenAiResponseForPrompt"

    .line 207
    .line 208
    invoke-interface {p1, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object p1

    .line 212
    check-cast p1, Lxhd;

    .line 213
    .line 214
    const-string v0, "GenAi request timed out (%d ms)"

    .line 215
    .line 216
    iget-wide v2, p0, Lhzg;->a:J

    .line 217
    .line 218
    invoke-interface {p1, v0, v2, v3}, Lxhd;->v(Ljava/lang/String;J)V

    .line 219
    .line 220
    .line 221
    iget-object p0, p0, Lhzg;->b:Ljava/lang/Object;

    .line 222
    .line 223
    check-cast p0, Lhzh;

    .line 224
    .line 225
    iput-object v1, p0, Lhzh;->m:Lycb;

    .line 226
    .line 227
    new-instance p0, Lhzc;

    .line 228
    .line 229
    invoke-static {}, Lovv;->r()Lovt;

    .line 230
    .line 231
    .line 232
    move-result-object p1

    .line 233
    sget-object v0, Lovw;->e:Lovw;

    .line 234
    .line 235
    invoke-virtual {p1, v0}, Lovt;->c(Lovw;)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {p1}, Lovt;->a()Lovv;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    sget-object v0, Louk;->a:Louk;

    .line 243
    .line 244
    sget-object v1, Lxed;->a:Lwyx;

    .line 245
    .line 246
    invoke-direct {p0, p1, v0, v1}, Lhzc;-><init>(Lovv;Louk;Lwyx;)V

    .line 247
    .line 248
    .line 249
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 250
    .line 251
    .line 252
    move-result-object v1

    .line 253
    :cond_8
    :goto_1
    return-object v1
.end method
