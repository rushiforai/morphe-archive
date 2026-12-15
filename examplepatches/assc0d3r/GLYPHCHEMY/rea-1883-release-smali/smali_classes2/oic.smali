.class public final synthetic Loic;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;II)V
    .locals 0

    .line 1
    iput p4, p0, Loic;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Loic;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Loic;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput p3, p0, Loic;->a:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Loic;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Loic;->b:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    new-array v3, v3, [Lj$/util/stream/Stream;

    .line 11
    .line 12
    sget-object v4, Lxed;->a:Lwyx;

    .line 13
    .line 14
    check-cast v0, Lorm;

    .line 15
    .line 16
    invoke-virtual {v0, v4}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lwyx;

    .line 21
    .line 22
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    aput-object v0, v3, v2

    .line 27
    .line 28
    iget-object v0, p0, Loic;->c:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v0, Lorm;

    .line 31
    .line 32
    invoke-virtual {v0, v4}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lwyx;

    .line 37
    .line 38
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    aput-object v0, v3, v1

    .line 43
    .line 44
    invoke-static {v3}, Lxlq;->b([Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 49
    .line 50
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Lwyx;

    .line 55
    .line 56
    iget p0, p0, Loic;->a:I

    .line 57
    .line 58
    invoke-static {v0, p0}, Lnvg;->b(Lwyx;I)Lwyx;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    return-object p0

    .line 63
    :cond_0
    iget-object v0, p0, Loic;->c:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v3, p0, Loic;->b:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 68
    .line 69
    .line 70
    move-result-object v4

    .line 71
    const-string v5, "EmojiSearchJniImpl.java"

    .line 72
    .line 73
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 74
    .line 75
    .line 76
    move-result v6

    .line 77
    if-eqz v6, :cond_3

    .line 78
    .line 79
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    check-cast v6, Ljava/lang/String;

    .line 84
    .line 85
    new-instance v7, Ljava/io/File;

    .line 86
    .line 87
    invoke-direct {v7, v6}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 91
    .line 92
    .line 93
    move-result v8

    .line 94
    if-eqz v8, :cond_2

    .line 95
    .line 96
    invoke-virtual {v7}, Ljava/io/File;->isFile()Z

    .line 97
    .line 98
    .line 99
    move-result v7

    .line 100
    if-eqz v7, :cond_1

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 104
    .line 105
    new-array v0, v1, [Ljava/lang/Object;

    .line 106
    .line 107
    aput-object v6, v0, v2

    .line 108
    .line 109
    const-string v1, "filePath: %s is not a file"

    .line 110
    .line 111
    invoke-static {v1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    throw p0

    .line 119
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 120
    .line 121
    new-array v0, v1, [Ljava/lang/Object;

    .line 122
    .line 123
    aput-object v6, v0, v2

    .line 124
    .line 125
    const-string v1, "filePath: %s doesn\'t exist"

    .line 126
    .line 127
    invoke-static {v1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    throw p0

    .line 135
    :cond_3
    invoke-static {}, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->b()V

    .line 136
    .line 137
    .line 138
    sget-boolean v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->b:Z

    .line 139
    .line 140
    if-eqz v1, :cond_a

    .line 141
    .line 142
    sget-object v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 143
    .line 144
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    invoke-virtual {v4}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->lock()V

    .line 149
    .line 150
    .line 151
    :try_start_0
    move-object v4, v3

    .line 152
    check-cast v4, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;

    .line 153
    .line 154
    iget v4, v4, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->g:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 155
    .line 156
    iget p0, p0, Loic;->a:I

    .line 157
    .line 158
    if-eq v4, p0, :cond_4

    .line 159
    .line 160
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    goto/16 :goto_4

    .line 165
    .line 166
    :cond_4
    :try_start_1
    new-instance p0, Ljava/util/ArrayList;

    .line 167
    .line 168
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 169
    .line 170
    .line 171
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 176
    .line 177
    .line 178
    move-result v4

    .line 179
    if-eqz v4, :cond_6

    .line 180
    .line 181
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v4

    .line 185
    check-cast v4, Ljava/lang/String;

    .line 186
    .line 187
    sget-object v6, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->e:Ljava/util/Set;

    .line 188
    .line 189
    invoke-interface {v6, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 190
    .line 191
    .line 192
    move-result v6

    .line 193
    if-nez v6, :cond_5

    .line 194
    .line 195
    invoke-interface {p0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    :cond_5
    goto :goto_1

    .line 199
    :cond_6
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 200
    .line 201
    .line 202
    move-result v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 203
    if-nez v1, :cond_7

    .line 204
    .line 205
    :try_start_2
    new-array v1, v2, [Ljava/lang/String;

    .line 206
    .line 207
    invoke-interface {p0, v1}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object v1

    .line 211
    check-cast v1, [Ljava/lang/String;

    .line 212
    .line 213
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->nativeLoadData([Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    sget-object v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->e:Ljava/util/Set;

    .line 217
    .line 218
    invoke-interface {v1, p0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 219
    .line 220
    .line 221
    invoke-static {}, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->a()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 222
    .line 223
    .line 224
    goto :goto_2

    .line 225
    :catch_0
    move-exception v1

    .line 226
    :try_start_3
    sget-object v2, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->a:Lxhg;

    .line 227
    .line 228
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 229
    .line 230
    .line 231
    move-result-object v2

    .line 232
    check-cast v2, Lxhd;

    .line 233
    .line 234
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object v1

    .line 238
    check-cast v1, Lxhd;

    .line 239
    .line 240
    const-string v2, "com/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl"

    .line 241
    .line 242
    const-string v4, "activate"

    .line 243
    .line 244
    const/16 v6, 0x82

    .line 245
    .line 246
    invoke-interface {v1, v2, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    check-cast v1, Lxhd;

    .line 251
    .line 252
    const-string v2, "Unexpected exception while loading emoji data: %s"

    .line 253
    .line 254
    invoke-interface {v1, v2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 255
    .line 256
    .line 257
    :cond_7
    :goto_2
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 262
    .line 263
    .line 264
    move-result v0

    .line 265
    if-eqz v0, :cond_9

    .line 266
    .line 267
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    check-cast v0, Ljava/lang/String;

    .line 272
    .line 273
    sget-object v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->e:Ljava/util/Set;

    .line 274
    .line 275
    invoke-interface {v1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 276
    .line 277
    .line 278
    move-result v1

    .line 279
    if-eqz v1, :cond_8

    .line 280
    .line 281
    sget-object v1, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->f:Ljava/util/Map;

    .line 282
    .line 283
    new-instance v2, Lnve;

    .line 284
    .line 285
    const/16 v4, 0x9

    .line 286
    .line 287
    invoke-direct {v2, v4}, Lnve;-><init>(I)V

    .line 288
    .line 289
    .line 290
    invoke-static {v1, v0, v2}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    check-cast v0, Ljava/util/Set;

    .line 295
    .line 296
    invoke-interface {v0, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 297
    .line 298
    .line 299
    :cond_8
    goto :goto_3

    .line 300
    :cond_9
    sget-object p0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 301
    .line 302
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    :goto_4
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 307
    .line 308
    .line 309
    :cond_a
    const/4 p0, 0x0

    .line 310
    return-object p0

    .line 311
    :catchall_0
    move-exception p0

    .line 312
    sget-object v0, Lcom/google/android/libraries/inputmethod/emoji/search/EmojiSearchJniImpl;->c:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 313
    .line 314
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 319
    .line 320
    .line 321
    throw p0
.end method
