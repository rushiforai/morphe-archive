.class public final synthetic Lpto;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacjt;Lacho;ZI)V
    .locals 0

    .line 1
    iput p4, p0, Lpto;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lpto;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-boolean p3, p0, Lpto;->a:Z

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lpto;->b:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public synthetic constructor <init>(Lkrr;Landroid/view/inputmethod/EditorInfo;ZI)V
    .locals 0

    .line 19
    iput p4, p0, Lpto;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpto;->b:Ljava/lang/Object;

    iput-object p2, p0, Lpto;->c:Ljava/lang/Object;

    iput-boolean p3, p0, Lpto;->a:Z

    return-void
.end method

.method public synthetic constructor <init>(Lptv;ZLandroid/view/inputmethod/EditorInfo;I)V
    .locals 0

    .line 16
    iput p4, p0, Lpto;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpto;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Lpto;->a:Z

    iput-object p3, p0, Lpto;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lqip;Ljava/lang/String;ZI)V
    .locals 0

    .line 17
    iput p4, p0, Lpto;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpto;->c:Ljava/lang/Object;

    iput-object p2, p0, Lpto;->b:Ljava/lang/Object;

    iput-boolean p3, p0, Lpto;->a:Z

    return-void
.end method

.method public synthetic constructor <init>(Ltbk;ZLabat;I)V
    .locals 0

    .line 18
    iput p4, p0, Lpto;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpto;->c:Ljava/lang/Object;

    iput-boolean p2, p0, Lpto;->a:Z

    iput-object p3, p0, Lpto;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget v0, p0, Lpto;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_8

    .line 7
    .line 8
    if-eq v0, v3, :cond_6

    .line 9
    .line 10
    if-eq v0, v2, :cond_3

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    iget-boolean v0, p0, Lpto;->a:Z

    .line 16
    .line 17
    iget-object v1, p0, Lpto;->c:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object p0, p0, Lpto;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lacjt;

    .line 22
    .line 23
    iget-object p0, p0, Lacjt;->m:Lacji;

    .line 24
    .line 25
    invoke-virtual {p0, v1, v0}, Lacji;->c(Ljava/lang/Object;Z)V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :cond_0
    sget-object v0, Lkxk;->a:Lkxk;

    .line 30
    .line 31
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-static {v0}, Lktq;->h(Laawz;)Llhc;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sget-object v2, Lkxx;->a:Lkxx;

    .line 40
    .line 41
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    if-nez v2, :cond_1

    .line 46
    .line 47
    const-string v3, "builder"

    .line 48
    .line 49
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    iget-object v3, p0, Lpto;->b:Ljava/lang/Object;

    .line 53
    .line 54
    iget-boolean v4, p0, Lpto;->a:Z

    .line 55
    .line 56
    invoke-virtual {v2}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 60
    .line 61
    check-cast v5, Lkxx;

    .line 62
    .line 63
    iput-boolean v4, v5, Lkxx;->b:Z

    .line 64
    .line 65
    invoke-virtual {v2}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v4, Lkxx;

    .line 71
    .line 72
    check-cast v3, Labat;

    .line 73
    .line 74
    invoke-virtual {v3}, Labat;->a()I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    iput v3, v4, Lkxx;->c:I

    .line 79
    .line 80
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    const-string v3, "build(...)"

    .line 85
    .line 86
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    check-cast v2, Lkxx;

    .line 90
    .line 91
    if-nez v2, :cond_2

    .line 92
    .line 93
    const-string v3, "value"

    .line 94
    .line 95
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    :cond_2
    iget-object p0, p0, Lpto;->c:Ljava/lang/Object;

    .line 99
    .line 100
    iget-object v3, v0, Llhc;->a:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v3, Laawz;

    .line 103
    .line 104
    invoke-virtual {v3}, Laawz;->O()V

    .line 105
    .line 106
    .line 107
    iget-object v3, v3, Laawz;->b:Laaxe;

    .line 108
    .line 109
    check-cast v3, Lkxk;

    .line 110
    .line 111
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    iput-object v2, v3, Lkxk;->c:Ljava/lang/Object;

    .line 115
    .line 116
    iput v1, v3, Lkxk;->b:I

    .line 117
    .line 118
    invoke-virtual {v0}, Llhc;->d()Lkxk;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    check-cast p0, Ltbk;

    .line 123
    .line 124
    iget-object p0, p0, Ltbk;->g:Llhc;

    .line 125
    .line 126
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast p0, Ltkh;

    .line 129
    .line 130
    invoke-virtual {p0, v0}, Ltkh;->b(Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    return-void

    .line 134
    :cond_3
    iget-object v0, p0, Lpto;->c:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast v0, Lqip;

    .line 137
    .line 138
    iget-object v0, v0, Lqip;->e:Llgt;

    .line 139
    .line 140
    iget-object v2, v0, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 141
    .line 142
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 143
    .line 144
    .line 145
    move-result-object v4

    .line 146
    invoke-virtual {v4}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->lock()V

    .line 147
    .line 148
    .line 149
    iget-object v4, p0, Lpto;->b:Ljava/lang/Object;

    .line 150
    .line 151
    :try_start_0
    iget-object v5, v0, Llgt;->i:Ljava/util/Map;

    .line 152
    .line 153
    invoke-interface {v5, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v5

    .line 157
    check-cast v5, Llgj;

    .line 158
    .line 159
    if-nez v5, :cond_4

    .line 160
    .line 161
    new-instance v2, Lhnm;

    .line 162
    .line 163
    const/4 v5, 0x4

    .line 164
    invoke-direct {v2, v0, v4, v5, v1}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 165
    .line 166
    .line 167
    check-cast v4, Ljava/lang/String;

    .line 168
    .line 169
    invoke-virtual {v0, v4, v2}, Llgt;->b(Ljava/lang/String;Lwsj;)Llgj;

    .line 170
    .line 171
    .line 172
    move-result-object v1

    .line 173
    move-object v5, v1

    .line 174
    check-cast v5, Llgl;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 175
    .line 176
    iget-object v0, v0, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 177
    .line 178
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    goto :goto_0

    .line 183
    :cond_4
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    :goto_0
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 188
    .line 189
    .line 190
    iget-boolean p0, p0, Lpto;->a:Z

    .line 191
    .line 192
    check-cast v5, Llgl;

    .line 193
    .line 194
    sget-object v0, Llgt;->b:Llgo;

    .line 195
    .line 196
    if-eq v3, p0, :cond_5

    .line 197
    .line 198
    const-wide/16 v1, 0x0

    .line 199
    .line 200
    goto :goto_1

    .line 201
    :cond_5
    const-wide/16 v1, 0x1

    .line 202
    .line 203
    :goto_1
    invoke-virtual {v5, v1, v2, v0}, Llgj;->a(JLlgo;)V

    .line 204
    .line 205
    .line 206
    goto :goto_2

    .line 207
    :catchall_0
    move-exception p0

    .line 208
    iget-object v0, v0, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 209
    .line 210
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 215
    .line 216
    .line 217
    throw p0

    .line 218
    :cond_6
    iget-object v0, p0, Lpto;->b:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast v0, Lkrr;

    .line 221
    .line 222
    iget-object v1, v0, Lkrr;->c:Lsmk;

    .line 223
    .line 224
    iget-boolean v2, p0, Lpto;->a:Z

    .line 225
    .line 226
    iget-object p0, p0, Lpto;->c:Ljava/lang/Object;

    .line 227
    .line 228
    if-eqz v1, :cond_7

    .line 229
    .line 230
    move-object v3, p0

    .line 231
    check-cast v3, Landroid/view/inputmethod/EditorInfo;

    .line 232
    .line 233
    invoke-interface {v1, v3, v2}, Lsmk;->a(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 234
    .line 235
    .line 236
    :cond_7
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 237
    .line 238
    iput-object p0, v0, Lkrr;->d:Landroid/view/inputmethod/EditorInfo;

    .line 239
    .line 240
    iput-boolean v2, v0, Lkrr;->e:Z

    .line 241
    .line 242
    goto :goto_2

    .line 243
    :cond_8
    iget-object v0, p0, Lpto;->c:Ljava/lang/Object;

    .line 244
    .line 245
    iget-boolean v4, p0, Lpto;->a:Z

    .line 246
    .line 247
    if-ne v3, v4, :cond_9

    .line 248
    .line 249
    move-object v1, v0

    .line 250
    :cond_9
    iget-object p0, p0, Lpto;->b:Ljava/lang/Object;

    .line 251
    .line 252
    if-eqz v1, :cond_a

    .line 253
    .line 254
    move-object v0, p0

    .line 255
    check-cast v0, Lptv;

    .line 256
    .line 257
    check-cast v1, Landroid/view/inputmethod/EditorInfo;

    .line 258
    .line 259
    iput-object v1, v0, Lptv;->h:Landroid/view/inputmethod/EditorInfo;

    .line 260
    .line 261
    :cond_a
    invoke-static {}, Lriw;->f()Z

    .line 262
    .line 263
    .line 264
    move-result v0

    .line 265
    check-cast p0, Lptv;

    .line 266
    .line 267
    iput-boolean v0, p0, Lptv;->q:Z

    .line 268
    .line 269
    invoke-virtual {p0}, Lptv;->al()Z

    .line 270
    .line 271
    .line 272
    invoke-virtual {p0}, Lptv;->ac()V

    .line 273
    .line 274
    .line 275
    invoke-virtual {p0}, Lptv;->Z()V

    .line 276
    .line 277
    .line 278
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 279
    .line 280
    if-eqz v0, :cond_b

    .line 281
    .line 282
    iget-boolean v1, p0, Lptv;->g:Z

    .line 283
    .line 284
    if-nez v1, :cond_b

    .line 285
    .line 286
    iget-object v1, p0, Lptv;->d:Lpss;

    .line 287
    .line 288
    invoke-interface {v0}, Lpsr;->af()Lpmq;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    invoke-interface {v1, v0}, Lpss;->O(Lpmq;)V

    .line 293
    .line 294
    .line 295
    :cond_b
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 296
    .line 297
    if-eqz v0, :cond_c

    .line 298
    .line 299
    iget-boolean v1, p0, Lptv;->g:Z

    .line 300
    .line 301
    if-nez v1, :cond_c

    .line 302
    .line 303
    invoke-interface {v0}, Lpsr;->w()V

    .line 304
    .line 305
    .line 306
    :cond_c
    invoke-virtual {p0, v3}, Lptv;->W(Z)V

    .line 307
    .line 308
    .line 309
    iget-object v0, p0, Lptv;->v:Loki;

    .line 310
    .line 311
    if-eqz v0, :cond_d

    .line 312
    .line 313
    iget-object p0, p0, Lptv;->t:Lojl;

    .line 314
    .line 315
    invoke-virtual {v0, p0, v2}, Loki;->Y(Lojl;I)V

    .line 316
    .line 317
    .line 318
    :cond_d
    :goto_2
    return-void
.end method
