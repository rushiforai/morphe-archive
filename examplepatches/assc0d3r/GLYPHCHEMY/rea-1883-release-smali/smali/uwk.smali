.class public final Luwk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;

.field private final e:Labug;

.field private final f:Labug;

.field private final g:Labug;

.field private final h:Labug;

.field private final i:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;I)V
    .locals 0

    .line 1
    iput p10, p0, Luwk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luwk;->a:Labug;

    .line 7
    .line 8
    iput-object p2, p0, Luwk;->b:Labug;

    .line 9
    .line 10
    iput-object p3, p0, Luwk;->c:Labug;

    .line 11
    .line 12
    iput-object p4, p0, Luwk;->d:Labug;

    .line 13
    .line 14
    iput-object p5, p0, Luwk;->e:Labug;

    .line 15
    .line 16
    iput-object p6, p0, Luwk;->f:Labug;

    .line 17
    .line 18
    iput-object p7, p0, Luwk;->g:Labug;

    .line 19
    .line 20
    iput-object p8, p0, Luwk;->h:Labug;

    .line 21
    .line 22
    iput-object p9, p0, Luwk;->i:Labug;

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;I[B)V
    .locals 0

    .line 25
    iput p10, p0, Luwk;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luwk;->d:Labug;

    iput-object p2, p0, Luwk;->i:Labug;

    iput-object p3, p0, Luwk;->h:Labug;

    iput-object p4, p0, Luwk;->a:Labug;

    iput-object p5, p0, Luwk;->c:Labug;

    iput-object p6, p0, Luwk;->e:Labug;

    iput-object p7, p0, Luwk;->g:Labug;

    iput-object p8, p0, Luwk;->f:Labug;

    iput-object p9, p0, Luwk;->b:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;I[C)V
    .locals 0

    .line 26
    iput p10, p0, Luwk;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luwk;->d:Labug;

    iput-object p2, p0, Luwk;->a:Labug;

    iput-object p3, p0, Luwk;->f:Labug;

    iput-object p4, p0, Luwk;->b:Labug;

    iput-object p5, p0, Luwk;->h:Labug;

    iput-object p6, p0, Luwk;->i:Labug;

    iput-object p7, p0, Luwk;->c:Labug;

    iput-object p8, p0, Luwk;->e:Labug;

    iput-object p9, p0, Luwk;->g:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Luwk;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Luwk;->f:Labug;

    .line 9
    .line 10
    iget-object v1, p0, Luwk;->a:Labug;

    .line 11
    .line 12
    iget-object v2, p0, Luwk;->d:Labug;

    .line 13
    .line 14
    check-cast v2, Luwh;

    .line 15
    .line 16
    invoke-virtual {v2}, Luwh;->a()Lvet;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    check-cast v1, Luch;

    .line 21
    .line 22
    invoke-virtual {v1}, Luch;->a()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    move-object v5, v0

    .line 31
    check-cast v5, Luur;

    .line 32
    .line 33
    iget-object v0, p0, Luwk;->b:Labug;

    .line 34
    .line 35
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    move-object v6, v0

    .line 40
    check-cast v6, Lycf;

    .line 41
    .line 42
    iget-object v0, p0, Luwk;->e:Labug;

    .line 43
    .line 44
    iget-object v1, p0, Luwk;->i:Labug;

    .line 45
    .line 46
    iget-object v2, p0, Luwk;->h:Labug;

    .line 47
    .line 48
    invoke-static {v2}, Labua;->a(Labug;)Labso;

    .line 49
    .line 50
    .line 51
    move-result-object v7

    .line 52
    invoke-static {v1}, Labua;->a(Labug;)Labso;

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    move-object v10, v0

    .line 61
    check-cast v10, Ljava/util/concurrent/Executor;

    .line 62
    .line 63
    iget-object v0, p0, Luwk;->g:Labug;

    .line 64
    .line 65
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    move-object v11, v0

    .line 70
    check-cast v11, Lucn;

    .line 71
    .line 72
    iget-object v9, p0, Luwk;->c:Labug;

    .line 73
    .line 74
    new-instance v2, Luzz;

    .line 75
    .line 76
    invoke-direct/range {v2 .. v11}, Luzz;-><init>(Lvet;Landroid/content/Context;Luur;Lycf;Labso;Labso;Lactd;Ljava/util/concurrent/Executor;Lucn;)V

    .line 77
    .line 78
    .line 79
    return-object v2

    .line 80
    :cond_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    iget-object v1, v0, Lnqa;->b:Lycf;

    .line 85
    .line 86
    iget-object v0, p0, Luwk;->d:Labug;

    .line 87
    .line 88
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    move-object v2, v0

    .line 93
    check-cast v2, Ltas;

    .line 94
    .line 95
    iget-object v0, p0, Luwk;->i:Labug;

    .line 96
    .line 97
    iget-object v3, p0, Luwk;->h:Labug;

    .line 98
    .line 99
    iget-object v4, p0, Luwk;->a:Labug;

    .line 100
    .line 101
    iget-object v5, p0, Luwk;->c:Labug;

    .line 102
    .line 103
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-static {v3}, Labua;->a(Labug;)Labso;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    invoke-static {v4}, Labua;->a(Labug;)Labso;

    .line 112
    .line 113
    .line 114
    move-result-object v4

    .line 115
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    move-object v6, v5

    .line 120
    check-cast v6, Ltba;

    .line 121
    .line 122
    iget-object v5, p0, Luwk;->e:Labug;

    .line 123
    .line 124
    iget-object v7, p0, Luwk;->g:Labug;

    .line 125
    .line 126
    iget-object v8, p0, Luwk;->f:Labug;

    .line 127
    .line 128
    iget-object p0, p0, Luwk;->b:Labug;

    .line 129
    .line 130
    invoke-static {v5}, Labua;->a(Labug;)Labso;

    .line 131
    .line 132
    .line 133
    move-result-object v5

    .line 134
    invoke-static {v7}, Labua;->a(Labug;)Labso;

    .line 135
    .line 136
    .line 137
    move-result-object v7

    .line 138
    invoke-static {v8}, Labua;->a(Labug;)Labso;

    .line 139
    .line 140
    .line 141
    move-result-object v9

    .line 142
    invoke-static {p0}, Labua;->a(Labug;)Labso;

    .line 143
    .line 144
    .line 145
    move-result-object v10

    .line 146
    sget p0, Lqht;->a:I

    .line 147
    .line 148
    sget-object p0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 149
    .line 150
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    move-object v11, p0

    .line 155
    check-cast v11, Lqhw;

    .line 156
    .line 157
    const-string p0, "get(...)"

    .line 158
    .line 159
    invoke-static {v11, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    if-eqz v11, :cond_1

    .line 163
    .line 164
    move-object v8, v7

    .line 165
    move-object v7, v5

    .line 166
    move-object v5, v4

    .line 167
    move-object v4, v3

    .line 168
    move-object v3, v0

    .line 169
    new-instance v0, Ltai;

    .line 170
    .line 171
    invoke-direct/range {v0 .. v11}, Ltai;-><init>(Ljava/util/concurrent/Executor;Ltas;Labso;Labso;Labso;Ltba;Labso;Labso;Labso;Labso;Lqhw;)V

    .line 172
    .line 173
    .line 174
    move-object v2, v0

    .line 175
    goto :goto_0

    .line 176
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 177
    .line 178
    const-string v0, "Cannot return null from a non-@Nullable @Provides method"

    .line 179
    .line 180
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    throw p0

    .line 184
    :cond_2
    iget-object v0, p0, Luwk;->b:Labug;

    .line 185
    .line 186
    iget-object v1, p0, Luwk;->a:Labug;

    .line 187
    .line 188
    check-cast v1, Luch;

    .line 189
    .line 190
    invoke-virtual {v1}, Luch;->a()Landroid/content/Context;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    move-object v3, v0

    .line 199
    check-cast v3, Lwrk;

    .line 200
    .line 201
    iget-object v0, p0, Luwk;->g:Labug;

    .line 202
    .line 203
    check-cast v0, Labuc;

    .line 204
    .line 205
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 206
    .line 207
    iget-object v1, p0, Luwk;->f:Labug;

    .line 208
    .line 209
    iget-object v4, p0, Luwk;->c:Labug;

    .line 210
    .line 211
    check-cast v4, Luwm;

    .line 212
    .line 213
    invoke-virtual {v4}, Luwm;->a()Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object v4

    .line 217
    check-cast v1, Luvz;

    .line 218
    .line 219
    invoke-virtual {v1}, Luvz;->a()Lya;

    .line 220
    .line 221
    .line 222
    move-result-object v7

    .line 223
    move-object v8, v0

    .line 224
    check-cast v8, Lwrk;

    .line 225
    .line 226
    iget-object v0, p0, Luwk;->h:Labug;

    .line 227
    .line 228
    check-cast v0, Labuc;

    .line 229
    .line 230
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 231
    .line 232
    move-object v9, v0

    .line 233
    check-cast v9, Lwrk;

    .line 234
    .line 235
    iget-object v0, p0, Luwk;->i:Labug;

    .line 236
    .line 237
    check-cast v0, Labuc;

    .line 238
    .line 239
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 240
    .line 241
    move-object v10, v0

    .line 242
    check-cast v10, Lwrk;

    .line 243
    .line 244
    iget-object v6, p0, Luwk;->e:Labug;

    .line 245
    .line 246
    iget-object v5, p0, Luwk;->d:Labug;

    .line 247
    .line 248
    new-instance v1, Luwj;

    .line 249
    .line 250
    invoke-direct/range {v1 .. v10}, Luwj;-><init>(Landroid/content/Context;Lwrk;Ljava/lang/String;Lactd;Lactd;Lya;Lwrk;Lwrk;Lwrk;)V

    .line 251
    .line 252
    .line 253
    move-object v2, v1

    .line 254
    :goto_0
    return-object v2
.end method
