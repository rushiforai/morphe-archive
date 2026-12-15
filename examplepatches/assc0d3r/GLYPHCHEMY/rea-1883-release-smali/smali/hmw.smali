.class public final Lhmw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lotc;


# static fields
.field public static final a:Lxhg;

.field private static final d:Lj$/time/Duration;

.field private static final e:Lwyx;


# instance fields
.field public b:Landroid/content/Context;

.field public c:Z

.field private final f:Lqhw;

.field private g:Z

.field private volatile h:Losd;

.field private i:Lycb;

.field private j:Lycb;

.field private k:Lj$/time/Instant;

.field private final l:Lqpl;

.field private final m:Lpmi;

.field private final n:Lphe;

.field private final o:Lomj;

.field private final p:Lqzl;

.field private final q:Lgqi;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/hybridgenai/HybridGenAi"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhmw;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lhmw;->d:Lj$/time/Duration;

    .line 16
    .line 17
    sget-object v0, Livs;->a:Lomh;

    .line 18
    .line 19
    sget-object v1, Loum;->j:Lomh;

    .line 20
    .line 21
    sget-object v2, Lhmz;->j:Lona;

    .line 22
    .line 23
    invoke-static {v0, v1, v2}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lhmw;->e:Lwyx;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 3

    .line 1
    new-instance v0, Lgqi;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    sget-object v1, Losd;->a:Losd;

    .line 10
    .line 11
    iput-object v1, p0, Lhmw;->h:Losd;

    .line 12
    .line 13
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    iput-object v2, p0, Lhmw;->i:Lycb;

    .line 20
    .line 21
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    iput-object v1, p0, Lhmw;->j:Lycb;

    .line 26
    .line 27
    sget-object v1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 28
    .line 29
    iput-object v1, p0, Lhmw;->k:Lj$/time/Instant;

    .line 30
    .line 31
    new-instance v1, Lhod;

    .line 32
    .line 33
    const/4 v2, 0x1

    .line 34
    invoke-direct {v1, p0, v2}, Lhod;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    iput-object v1, p0, Lhmw;->l:Lqpl;

    .line 38
    .line 39
    new-instance v1, Lhmu;

    .line 40
    .line 41
    invoke-direct {v1, p0}, Lhmu;-><init>(Lhmw;)V

    .line 42
    .line 43
    .line 44
    iput-object v1, p0, Lhmw;->m:Lpmi;

    .line 45
    .line 46
    new-instance v1, Lhmv;

    .line 47
    .line 48
    invoke-direct {v1, p0}, Lhmv;-><init>(Lhmw;)V

    .line 49
    .line 50
    .line 51
    iput-object v1, p0, Lhmw;->n:Lphe;

    .line 52
    .line 53
    new-instance v1, Lhmt;

    .line 54
    .line 55
    const/4 v2, 0x0

    .line 56
    invoke-direct {v1, p0, v2}, Lhmt;-><init>(Ljava/lang/Object;I)V

    .line 57
    .line 58
    .line 59
    iput-object v1, p0, Lhmw;->o:Lomj;

    .line 60
    .line 61
    new-instance v1, Lfio;

    .line 62
    .line 63
    const/16 v2, 0x8

    .line 64
    .line 65
    invoke-direct {v1, p0, v2}, Lfio;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    iput-object v1, p0, Lhmw;->p:Lqzl;

    .line 69
    .line 70
    iput-object p1, p0, Lhmw;->f:Lqhw;

    .line 71
    .line 72
    iput-object v0, p0, Lhmw;->q:Lgqi;

    .line 73
    .line 74
    return-void
.end method

.method private static m(Losd;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Losd;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lrcj;->f:Lqpc;

    .line 8
    .line 9
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sget-object v0, Lrcj;->f:Lqpc;

    .line 14
    .line 15
    invoke-static {v0}, Lqpg;->h(Lqpc;)Z

    .line 16
    .line 17
    .line 18
    :goto_0
    invoke-virtual {p0}, Losd;->a()Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_1

    .line 23
    .line 24
    sget-object p0, Lrcj;->e:Lqpc;

    .line 25
    .line 26
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 27
    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_1
    sget-object p0, Lrcj;->e:Lqpc;

    .line 31
    .line 32
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 33
    .line 34
    .line 35
    :goto_1
    return-void
.end method


# virtual methods
.method public final a()Losd;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhmw;->c()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lhmw;->h:Losd;

    .line 5
    .line 6
    return-object p0
.end method

.method public final b(Lqhw;)Lotf;
    .locals 12

    .line 1
    sget-object v0, Livs;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance v0, Liur;

    .line 17
    .line 18
    invoke-direct {v0, p1}, Liur;-><init>(Lqhw;)V

    .line 19
    .line 20
    .line 21
    move-object v4, v0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    move-object v4, v1

    .line 24
    :goto_0
    invoke-static {}, Loum;->c()Louy;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    invoke-virtual {v0}, Louy;->ordinal()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    const/4 v3, 0x2

    .line 33
    if-eq v2, v3, :cond_3

    .line 34
    .line 35
    const/4 v3, 0x3

    .line 36
    if-eq v2, v3, :cond_2

    .line 37
    .line 38
    const/4 v3, 0x4

    .line 39
    if-eq v2, v3, :cond_1

    .line 40
    .line 41
    sget-object v2, Lhmw;->a:Lxhg;

    .line 42
    .line 43
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    check-cast v2, Lxhd;

    .line 48
    .line 49
    const/16 v3, 0x126

    .line 50
    .line 51
    const-string v5, "HybridGenAi.java"

    .line 52
    .line 53
    const-string v6, "com/google/android/apps/inputmethod/libs/hybridgenai/HybridGenAi"

    .line 54
    .line 55
    const-string v7, "createHandler"

    .line 56
    .line 57
    invoke-interface {v2, v6, v7, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    check-cast v2, Lxhd;

    .line 62
    .line 63
    invoke-virtual {v0}, Louy;->name()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    const-string v3, "Unsupported backend type: %s, fallback to AiCore"

    .line 68
    .line 69
    invoke-interface {v2, v3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    new-instance v0, Losv;

    .line 73
    .line 74
    iget-object v2, p0, Lhmw;->b:Landroid/content/Context;

    .line 75
    .line 76
    invoke-direct {v0, v2, p1}, Losv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 77
    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_1
    new-instance v0, Losk;

    .line 81
    .line 82
    iget-object v2, p0, Lhmw;->b:Landroid/content/Context;

    .line 83
    .line 84
    invoke-static {v2, p1}, Losz;->h(Landroid/content/Context;Lqhw;)Losz;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    new-instance v3, Losv;

    .line 89
    .line 90
    iget-object v5, p0, Lhmw;->b:Landroid/content/Context;

    .line 91
    .line 92
    invoke-direct {v3, v5, p1}, Losv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 93
    .line 94
    .line 95
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    iget-object v5, v5, Lnqa;->c:Lycf;

    .line 100
    .line 101
    invoke-direct {v0, v2, v3, v5, p1}, Losk;-><init>(Lotg;Lotg;Ljava/util/concurrent/Executor;Lqhw;)V

    .line 102
    .line 103
    .line 104
    goto :goto_1

    .line 105
    :cond_2
    iget-object v0, p0, Lhmw;->b:Landroid/content/Context;

    .line 106
    .line 107
    invoke-static {v0, p1}, Losz;->h(Landroid/content/Context;Lqhw;)Losz;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    goto :goto_1

    .line 112
    :cond_3
    new-instance v0, Losv;

    .line 113
    .line 114
    iget-object v2, p0, Lhmw;->b:Landroid/content/Context;

    .line 115
    .line 116
    invoke-direct {v0, v2, p1}, Losv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 117
    .line 118
    .line 119
    :goto_1
    move-object v3, v0

    .line 120
    sget-object v0, Lhmz;->j:Lona;

    .line 121
    .line 122
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    check-cast v2, Lhni;

    .line 127
    .line 128
    iget-boolean v2, v2, Lhni;->c:Z

    .line 129
    .line 130
    const/4 v5, 0x1

    .line 131
    if-nez v2, :cond_4

    .line 132
    .line 133
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-static {v0, v1}, Lzyp;->a(Ljava/lang/Integer;Laasy;)Laasz;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    goto :goto_2

    .line 142
    :cond_4
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    check-cast v0, Lhni;

    .line 147
    .line 148
    iget-object v0, v0, Lhni;->d:Lhms;

    .line 149
    .line 150
    if-nez v0, :cond_5

    .line 151
    .line 152
    sget-object v0, Lhms;->a:Lhms;

    .line 153
    .line 154
    :cond_5
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    iget v5, v0, Lhms;->b:I

    .line 159
    .line 160
    iget-wide v6, v0, Lhms;->c:J

    .line 161
    .line 162
    invoke-static {v6, v7}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 163
    .line 164
    .line 165
    move-result-object v6

    .line 166
    if-eqz v6, :cond_8

    .line 167
    .line 168
    iget-wide v7, v0, Lhms;->d:J

    .line 169
    .line 170
    invoke-static {v7, v8}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 171
    .line 172
    .line 173
    move-result-object v7

    .line 174
    if-eqz v7, :cond_7

    .line 175
    .line 176
    iget-wide v8, v0, Lhms;->e:J

    .line 177
    .line 178
    invoke-static {v8, v9}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    new-instance v8, Laasy;

    .line 183
    .line 184
    invoke-direct {v8, v5, v6, v7, v0}, Laasy;-><init>(ILj$/time/Duration;Lj$/time/Duration;Lj$/time/Duration;)V

    .line 185
    .line 186
    .line 187
    invoke-static {v2, v8}, Lzyp;->a(Ljava/lang/Integer;Laasy;)Laasz;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    :goto_2
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 192
    .line 193
    const/16 v5, 0x21

    .line 194
    .line 195
    if-lt v2, v5, :cond_6

    .line 196
    .line 197
    :try_start_0
    iget-object v2, p0, Lhmw;->b:Landroid/content/Context;

    .line 198
    .line 199
    new-instance v5, Laapd;

    .line 200
    .line 201
    invoke-direct {v5, v2, v0}, Laapd;-><init>(Landroid/content/Context;Laasz;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 202
    .line 203
    .line 204
    goto :goto_3

    .line 205
    :catch_0
    move-exception v0

    .line 206
    move-object v11, v0

    .line 207
    sget-object v0, Lhmw;->a:Lxhg;

    .line 208
    .line 209
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v5

    .line 213
    const/16 v9, 0x150

    .line 214
    .line 215
    const-string v10, "HybridGenAi.java"

    .line 216
    .line 217
    const-string v6, "Failed to initialize hybrid routing service; falling back to cloud routing."

    .line 218
    .line 219
    const-string v7, "com/google/android/apps/inputmethod/libs/hybridgenai/HybridGenAi"

    .line 220
    .line 221
    const-string v8, "createRoutingService"

    .line 222
    .line 223
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 224
    .line 225
    .line 226
    :cond_6
    move-object v5, v1

    .line 227
    :goto_3
    new-instance v2, Lhnh;

    .line 228
    .line 229
    new-instance v7, Lacjv;

    .line 230
    .line 231
    invoke-direct {v7, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    iget-object v8, p0, Lhmw;->b:Landroid/content/Context;

    .line 235
    .line 236
    move-object v6, p1

    .line 237
    invoke-direct/range {v2 .. v8}, Lhnh;-><init>(Lotf;Liur;Laapd;Lqhw;Lacjv;Landroid/content/Context;)V

    .line 238
    .line 239
    .line 240
    return-object v2

    .line 241
    :cond_7
    new-instance p0, Ljava/lang/NullPointerException;

    .line 242
    .line 243
    const-string p1, "Null fallbackDuration"

    .line 244
    .line 245
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    throw p0

    .line 249
    :cond_8
    new-instance p0, Ljava/lang/NullPointerException;

    .line 250
    .line 251
    const-string p1, "Null failureWindow"

    .line 252
    .line 253
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    throw p0
.end method

.method public final c()V
    .locals 2

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lhmw;->k:Lj$/time/Instant;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lhmw;->e()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final d(Losd;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhmw;->h:Losd;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lhmw;->h:Losd;

    .line 6
    .line 7
    invoke-static {p1}, Lhmw;->m(Losd;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhmw;->h:Losd;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string p2, "Hybrid GenAi status: "

    .line 12
    .line 13
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 21
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()V
    .locals 6

    .line 1
    iget-object v0, p0, Lhmw;->i:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Lhmw;->g:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sget-object v1, Lhmw;->d:Lj$/time/Duration;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iput-object v0, p0, Lhmw;->k:Lj$/time/Instant;

    .line 24
    .line 25
    iget-object v0, p0, Lhmw;->f:Lqhw;

    .line 26
    .line 27
    invoke-static {}, Losq;->c()Losq;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-virtual {v1, v0}, Losq;->d(Lqhw;)Lotg;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iget-object v1, p0, Lhmw;->b:Landroid/content/Context;

    .line 36
    .line 37
    invoke-interface {v0, v1}, Lotf;->b(Landroid/content/Context;)Lycb;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    new-instance v2, Lfnv;

    .line 46
    .line 47
    const/4 v3, 0x5

    .line 48
    const/4 v4, 0x0

    .line 49
    invoke-direct {v2, p0, v0, v3, v4}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 50
    .line 51
    .line 52
    sget-object v3, Lnqi;->b:Lnqi;

    .line 53
    .line 54
    invoke-virtual {v1, v2, v3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    new-instance v2, Lfnv;

    .line 59
    .line 60
    const/4 v5, 0x6

    .line 61
    invoke-direct {v2, p0, v0, v5, v4}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 62
    .line 63
    .line 64
    const-class v0, Ljava/lang/Throwable;

    .line 65
    .line 66
    invoke-virtual {v1, v0, v2, v3}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    iput-object v0, p0, Lhmw;->i:Lycb;

    .line 71
    .line 72
    :cond_0
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    invoke-static {}, Lpmj;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-boolean v0, p0, Lhmw;->c:Z

    .line 9
    .line 10
    invoke-virtual {p0}, Lhmw;->e()V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x1

    .line 15
    iput-boolean v0, p0, Lhmw;->c:Z

    .line 16
    .line 17
    :goto_0
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p2, "HybridGenAi.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iput-object p1, p0, Lhmw;->b:Landroid/content/Context;

    .line 7
    .line 8
    iget-boolean p2, p0, Lhmw;->g:Z

    .line 9
    .line 10
    if-nez p2, :cond_0

    .line 11
    .line 12
    invoke-static {}, Losq;->c()Losq;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    invoke-virtual {p2, p0}, Losq;->f(Lotc;)V

    .line 17
    .line 18
    .line 19
    iget-object p2, p0, Lhmw;->h:Losd;

    .line 20
    .line 21
    invoke-static {p2}, Lhmw;->m(Losd;)V

    .line 22
    .line 23
    .line 24
    const/4 p2, 0x4

    .line 25
    invoke-static {p2}, Lrcj;->c(I)V

    .line 26
    .line 27
    .line 28
    const/4 p2, 0x1

    .line 29
    iput-boolean p2, p0, Lhmw;->g:Z

    .line 30
    .line 31
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    iget-object v0, p0, Lhmw;->l:Lqpl;

    .line 36
    .line 37
    const-class v1, Lrji;

    .line 38
    .line 39
    sget-object v2, Lnqi;->b:Lnqi;

    .line 40
    .line 41
    invoke-virtual {p2, v0, v1, v2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 42
    .line 43
    .line 44
    iget-object p2, p0, Lhmw;->m:Lpmi;

    .line 45
    .line 46
    invoke-virtual {p2, v2}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    iget-object p2, p0, Lhmw;->n:Lphe;

    .line 50
    .line 51
    invoke-virtual {p2, v2}, Lphe;->f(Ljava/util/concurrent/Executor;)V

    .line 52
    .line 53
    .line 54
    iget-object p2, p0, Lhmw;->o:Lomj;

    .line 55
    .line 56
    sget-object v0, Lhmw;->e:Lwyx;

    .line 57
    .line 58
    invoke-static {p2, v0}, Lomk;->j(Lomj;Ljava/util/Collection;)V

    .line 59
    .line 60
    .line 61
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    iget-object p2, p0, Lhmw;->p:Lqzl;

    .line 66
    .line 67
    const v0, 0x7f140ac0

    .line 68
    .line 69
    .line 70
    invoke-virtual {p1, p2, v0}, Lqzm;->Z(Lqzl;I)V

    .line 71
    .line 72
    .line 73
    sget-object p1, Lotn;->b:Lotn;

    .line 74
    .line 75
    iget-object p2, p0, Lhmw;->b:Landroid/content/Context;

    .line 76
    .line 77
    invoke-virtual {p1, p2}, Lotn;->e(Landroid/content/Context;)V

    .line 78
    .line 79
    .line 80
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 85
    .line 86
    new-instance p2, Lhex;

    .line 87
    .line 88
    const/16 v0, 0x13

    .line 89
    .line 90
    invoke-direct {p2, p0, v0}, Lhex;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    invoke-interface {p1, p2}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 94
    .line 95
    .line 96
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :catchall_0
    move-exception p0

    .line 101
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 102
    .line 103
    .line 104
    throw p0
.end method

.method public final gc()V
    .locals 3

    .line 1
    const-string v0, "HybridGenAi.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-boolean v0, p0, Lhmw;->g:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-static {}, Losq;->c()Losq;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-class v1, Lhmw;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Losq;->g(Ljava/lang/Class;)V

    .line 17
    .line 18
    .line 19
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iget-object v1, p0, Lhmw;->l:Lqpl;

    .line 24
    .line 25
    const-class v2, Lrji;

    .line 26
    .line 27
    invoke-virtual {v0, v1, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lhmw;->m:Lpmi;

    .line 31
    .line 32
    invoke-virtual {v0}, Lpmi;->g()V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Lhmw;->n:Lphe;

    .line 36
    .line 37
    invoke-virtual {v0}, Lphe;->h()V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Lhmw;->o:Lomj;

    .line 41
    .line 42
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 43
    .line 44
    .line 45
    iget-object v0, p0, Lhmw;->b:Landroid/content/Context;

    .line 46
    .line 47
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    iget-object v1, p0, Lhmw;->p:Lqzl;

    .line 52
    .line 53
    const v2, 0x7f140ac0

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, v1, v2}, Lqzm;->ah(Lqzl;I)V

    .line 57
    .line 58
    .line 59
    const/4 v0, 0x0

    .line 60
    iput-boolean v0, p0, Lhmw;->g:Z

    .line 61
    .line 62
    const/4 p0, 0x4

    .line 63
    invoke-static {p0}, Lrcj;->d(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    .line 65
    .line 66
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 67
    .line 68
    .line 69
    return-void

    .line 70
    :catchall_0
    move-exception p0

    .line 71
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 72
    .line 73
    .line 74
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "HybridGenAi"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()V
    .locals 4

    .line 1
    iget-object v0, p0, Lhmw;->j:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    iget-object v0, p0, Lhmw;->f:Lqhw;

    .line 10
    .line 11
    invoke-static {}, Losq;->c()Losq;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1, v0}, Losq;->d(Lqhw;)Lotg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    move-object v1, v0

    .line 20
    check-cast v1, Losp;

    .line 21
    .line 22
    iget-object v2, v1, Losp;->a:Lotf;

    .line 23
    .line 24
    instance-of v3, v2, Lhnh;

    .line 25
    .line 26
    if-eqz v3, :cond_1

    .line 27
    .line 28
    check-cast v2, Lhnh;

    .line 29
    .line 30
    invoke-virtual {v2}, Lhnh;->t()Z

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    if-eqz v3, :cond_0

    .line 35
    .line 36
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    iget-object v0, p0, Lhmw;->b:Landroid/content/Context;

    .line 41
    .line 42
    invoke-virtual {v2, v0}, Lhnh;->h(Landroid/content/Context;)Lycb;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iput-object v0, p0, Lhmw;->j:Lycb;

    .line 47
    .line 48
    new-instance v2, Lfkj;

    .line 49
    .line 50
    const/16 v3, 0x8

    .line 51
    .line 52
    invoke-direct {v2, p0, v1, v3}, Lfkj;-><init>(Lhmw;Losp;I)V

    .line 53
    .line 54
    .line 55
    sget-object p0, Lnqi;->b:Lnqi;

    .line 56
    .line 57
    invoke-static {v0, v2, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 62
    .line 63
    .line 64
    :cond_2
    :goto_0
    return-void
.end method

.method public final j()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final k()Z
    .locals 3

    .line 1
    invoke-static {}, Losq;->c()Losq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p0, p0, Lhmw;->f:Lqhw;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Losq;->d(Lqhw;)Lotg;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :try_start_0
    move-object v0, p0

    .line 12
    check-cast v0, Losp;

    .line 13
    .line 14
    iget-object v0, v0, Losp;->a:Lotf;

    .line 15
    .line 16
    instance-of v1, v0, Lhnh;

    .line 17
    .line 18
    const/4 v2, 0x1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    check-cast v0, Lhnh;

    .line 22
    .line 23
    iget-object v0, v0, Lhnh;->i:Losd;

    .line 24
    .line 25
    sget-object v1, Losd;->b:Losd;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    if-ne v0, v1, :cond_0

    .line 28
    .line 29
    const/4 v2, 0x0

    .line 30
    :cond_0
    check-cast p0, Losp;

    .line 31
    .line 32
    invoke-virtual {p0}, Losp;->close()V

    .line 33
    .line 34
    .line 35
    return v2

    .line 36
    :catchall_0
    move-exception v0

    .line 37
    :try_start_1
    check-cast p0, Losp;

    .line 38
    .line 39
    invoke-virtual {p0}, Losp;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :catchall_1
    move-exception p0

    .line 44
    invoke-virtual {v0, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    throw v0
.end method

.method public final l()I
    .locals 0

    .line 1
    const/4 p0, 0x3

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
