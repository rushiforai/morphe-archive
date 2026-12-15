.class public final synthetic Lmey;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lmey;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmey;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lmey;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lljl;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Lmey;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmey;->a:Ljava/lang/Object;

    iput-object p2, p0, Lmey;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lmgt;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lmey;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x2

    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    if-eq v0, v2, :cond_2

    .line 9
    .line 10
    if-eq v0, v3, :cond_1

    .line 11
    .line 12
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    iget-object v2, p0, Lmey;->b:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object p0, p0, Lmey;->a:Ljava/lang/Object;

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lmia;

    .line 27
    .line 28
    new-instance p1, Lmig;

    .line 29
    .line 30
    sget-object v0, Lyav;->a:Lyav;

    .line 31
    .line 32
    new-instance v1, Lmhx;

    .line 33
    .line 34
    new-instance v3, Lusg;

    .line 35
    .line 36
    const-string v4, "ShareableTimeSignalSupplierAdapter"

    .line 37
    .line 38
    invoke-direct {v3, v4}, Lusg;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-direct {v1, v0, v3}, Lmhx;-><init>(Ljava/util/concurrent/Executor;Lusg;)V

    .line 42
    .line 43
    .line 44
    check-cast v2, Lmih;

    .line 45
    .line 46
    invoke-direct {p1, v2, p0, v1}, Lmig;-><init>(Lmih;Lmia;Lmhx;)V

    .line 47
    .line 48
    .line 49
    invoke-static {p1}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    return-object p1

    .line 54
    :cond_0
    invoke-interface {p0}, Lmhv;->a()Lmgt;

    .line 55
    .line 56
    .line 57
    move-object p0, v2

    .line 58
    check-cast p0, Lmih;

    .line 59
    .line 60
    iget-object v0, p0, Lmih;->b:Ljava/lang/Object;

    .line 61
    .line 62
    monitor-enter v0

    .line 63
    :try_start_0
    move-object p0, v2

    .line 64
    check-cast p0, Lmih;

    .line 65
    .line 66
    const/4 v3, 0x0

    .line 67
    iput-object v3, p0, Lmih;->c:Lmgt;

    .line 68
    .line 69
    check-cast v2, Lmih;

    .line 70
    .line 71
    iput v1, v2, Lmih;->d:I

    .line 72
    .line 73
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 74
    invoke-static {p1}, Lkwf;->n(Lmgt;)Lmgt;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    return-object p1

    .line 79
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 80
    throw p0

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    goto :goto_0

    .line 83
    :cond_1
    iget-object v0, p0, Lmey;->b:Ljava/lang/Object;

    .line 84
    .line 85
    iget-object p0, p0, Lmey;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast p0, Lmhs;

    .line 88
    .line 89
    invoke-virtual {p0, p1, v0}, Lmhs;->c(Lmgt;Ljava/util/concurrent/Executor;)Lmgt;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    return-object p1

    .line 94
    :cond_2
    sget-object v0, Llhh;->a:Llhu;

    .line 95
    .line 96
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 97
    .line 98
    .line 99
    move-result v0

    .line 100
    if-nez v0, :cond_3

    .line 101
    .line 102
    invoke-virtual {p1}, Lmgt;->d()Ljava/lang/Exception;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    const-string v0, "ClearcutLoggerApiImpl"

    .line 107
    .line 108
    const-string v1, "Error resolving compliance data."

    .line 109
    .line 110
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 111
    .line 112
    .line 113
    goto :goto_3

    .line 114
    :cond_3
    iget-object p1, p0, Lmey;->a:Ljava/lang/Object;

    .line 115
    .line 116
    iget-object p0, p0, Lmey;->b:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-interface {p0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    move-object p1, p0

    .line 123
    check-cast p1, Lmgt;

    .line 124
    .line 125
    goto :goto_3

    .line 126
    :cond_4
    invoke-virtual {p1}, Lmgt;->d()Ljava/lang/Exception;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    if-eqz v0, :cond_a

    .line 131
    .line 132
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    :goto_1
    iget-object v4, p0, Lmey;->b:Ljava/lang/Object;

    .line 136
    .line 137
    iget-object v5, p0, Lmey;->a:Ljava/lang/Object;

    .line 138
    .line 139
    const/4 v6, 0x4

    .line 140
    invoke-static {v1, v6}, Lj$/util/Objects;->checkIndex(II)I

    .line 141
    .line 142
    .line 143
    if-eqz v1, :cond_5

    .line 144
    .line 145
    if-eq v1, v2, :cond_6

    .line 146
    .line 147
    if-eq v1, v3, :cond_8

    .line 148
    .line 149
    goto :goto_3

    .line 150
    :cond_5
    instance-of v1, v0, Lljy;

    .line 151
    .line 152
    if-eqz v1, :cond_6

    .line 153
    .line 154
    check-cast v0, Lljy;

    .line 155
    .line 156
    check-cast v4, Lvdi;

    .line 157
    .line 158
    iget-object p0, v4, Lvdi;->c:Ljava/lang/String;

    .line 159
    .line 160
    check-cast v5, Lmfb;

    .line 161
    .line 162
    invoke-virtual {v5, p0}, Lmfb;->a(Ljava/lang/String;)Lmgt;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    goto :goto_3

    .line 167
    :cond_6
    instance-of v1, v0, Lljf;

    .line 168
    .line 169
    if-eqz v1, :cond_8

    .line 170
    .line 171
    move-object v1, v0

    .line 172
    check-cast v1, Lljf;

    .line 173
    .line 174
    invoke-virtual {v1}, Lljf;->b()I

    .line 175
    .line 176
    .line 177
    move-result v1

    .line 178
    const/16 v6, 0x734a

    .line 179
    .line 180
    if-eq v1, v6, :cond_7

    .line 181
    .line 182
    move v1, v3

    .line 183
    goto :goto_2

    .line 184
    :cond_7
    check-cast v4, Lvdi;

    .line 185
    .line 186
    iget-object p0, v4, Lvdi;->c:Ljava/lang/String;

    .line 187
    .line 188
    check-cast v5, Lmfb;

    .line 189
    .line 190
    invoke-virtual {v5, p0}, Lmfb;->a(Ljava/lang/String;)Lmgt;

    .line 191
    .line 192
    .line 193
    move-result-object p1

    .line 194
    goto :goto_3

    .line 195
    :cond_8
    instance-of v1, v0, Lljf;

    .line 196
    .line 197
    if-eqz v1, :cond_a

    .line 198
    .line 199
    move-object v1, v0

    .line 200
    check-cast v1, Lljf;

    .line 201
    .line 202
    invoke-virtual {v1}, Lljf;->b()I

    .line 203
    .line 204
    .line 205
    move-result v6

    .line 206
    const/16 v7, 0x11

    .line 207
    .line 208
    if-eq v6, v7, :cond_9

    .line 209
    .line 210
    const/4 v1, 0x3

    .line 211
    :goto_2
    goto :goto_1

    .line 212
    :cond_9
    iget-object p0, v1, Lljf;->a:Lcom/google/android/gms/common/api/Status;

    .line 213
    .line 214
    iget-object p0, p0, Lcom/google/android/gms/common/api/Status;->i:Llhx;

    .line 215
    .line 216
    if-eqz p0, :cond_a

    .line 217
    .line 218
    iget p0, p0, Llhx;->c:I

    .line 219
    .line 220
    const/16 v0, 0x1a

    .line 221
    .line 222
    if-ne p0, v0, :cond_a

    .line 223
    .line 224
    check-cast v4, Lvdi;

    .line 225
    .line 226
    iget-object p0, v4, Lvdi;->c:Ljava/lang/String;

    .line 227
    .line 228
    check-cast v5, Lmfb;

    .line 229
    .line 230
    invoke-virtual {v5, p0}, Lmfb;->a(Ljava/lang/String;)Lmgt;

    .line 231
    .line 232
    .line 233
    move-result-object p1

    .line 234
    :cond_a
    :goto_3
    return-object p1
.end method
