.class public final Lfsu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:I

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;ILwyx;Lfsw;I)V
    .locals 0

    .line 18
    iput p5, p0, Lfsu;->$cid:I

    iput p2, p0, Lfsu;->a:I

    iput-object p3, p0, Lfsu;->b:Ljava/lang/Object;

    iput-object p4, p0, Lfsu;->c:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfsu;->d:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;Lfsw;ILfqz;I)V
    .locals 0

    .line 1
    iput p5, p0, Lfsu;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lfsu;->d:Ljava/lang/Object;

    .line 4
    .line 5
    iput p3, p0, Lfsu;->a:I

    .line 6
    .line 7
    iput-object p4, p0, Lfsu;->c:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lfsu;->b:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Liur;Ljava/lang/String;Ljava/io/File;II)V
    .locals 0

    .line 20
    iput p5, p0, Lfsu;->$cid:I

    iput-object p2, p0, Lfsu;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfsu;->d:Ljava/lang/Object;

    iput p4, p0, Lfsu;->a:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfsu;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Liur;Ljava/lang/String;Lrmc;II)V
    .locals 0

    .line 19
    iput p5, p0, Lfsu;->$cid:I

    iput-object p2, p0, Lfsu;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfsu;->d:Ljava/lang/Object;

    iput p4, p0, Lfsu;->a:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfsu;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget v0, p0, Lfsu;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    iget p0, p0, Lfsu;->a:I

    .line 9
    .line 10
    const-string p1, "OnDeviceProofread.GenerateResponse"

    .line 11
    .line 12
    const/4 v1, 0x2

    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    invoke-static {p1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-static {p1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    iget-object v0, p0, Lfsu;->d:Ljava/lang/Object;

    .line 24
    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    move-object v1, v0

    .line 28
    check-cast v1, Lfsw;

    .line 29
    .line 30
    iget-boolean v2, v1, Lfsw;->c:Z

    .line 31
    .line 32
    if-nez v2, :cond_2

    .line 33
    .line 34
    iget-boolean v1, v1, Lfsw;->d:Z

    .line 35
    .line 36
    if-eqz v1, :cond_3

    .line 37
    .line 38
    :cond_2
    iget-object v1, p0, Lfsu;->b:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v2, p0, Lfsu;->c:Ljava/lang/Object;

    .line 41
    .line 42
    iget p0, p0, Lfsu;->a:I

    .line 43
    .line 44
    check-cast v2, Lfqz;

    .line 45
    .line 46
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 47
    .line 48
    check-cast v0, Lfsw;

    .line 49
    .line 50
    invoke-virtual {v1, v2, p0, v0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->X(Lfqz;ILfsw;)V

    .line 51
    .line 52
    .line 53
    :cond_3
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->a:Lxhg;

    .line 54
    .line 55
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    const/16 v4, 0x46c

    .line 60
    .line 61
    const-string v5, "ClipboardKeyboard.java"

    .line 62
    .line 63
    const-string v1, "Failed to get entity items."

    .line 64
    .line 65
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard$2"

    .line 66
    .line 67
    const-string v3, "onFailure"

    .line 68
    .line 69
    move-object v6, p1

    .line 70
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_4
    move-object v6, p1

    .line 75
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    const/16 v4, 0x4a5

    .line 82
    .line 83
    const-string v5, "ClipboardKeyboard.java"

    .line 84
    .line 85
    const-string v1, "failed to insert item."

    .line 86
    .line 87
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard$3"

    .line 88
    .line 89
    const-string v3, "onFailure"

    .line 90
    .line 91
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 92
    .line 93
    .line 94
    :goto_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 9

    .line 1
    iget v0, p0, Lfsu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_7

    .line 7
    .line 8
    if-eq v0, v3, :cond_3

    .line 9
    .line 10
    const-string v2, "OnDeviceProofread.GenerateResponse"

    .line 11
    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    check-cast p1, Lwyx;

    .line 15
    .line 16
    invoke-static {p1}, Livf;->g(Lwyx;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    iget-object v0, p0, Lfsu;->c:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v1, p0, Lfsu;->d:Ljava/lang/Object;

    .line 25
    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    const-string v1, ""

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    check-cast v1, Ljava/io/File;

    .line 32
    .line 33
    invoke-virtual {v1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    :goto_0
    check-cast v0, Liur;

    .line 38
    .line 39
    iget-object v0, v0, Liur;->g:Livf;

    .line 40
    .line 41
    iget-object v3, p0, Lfsu;->b:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v3, Ljava/lang/String;

    .line 44
    .line 45
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-virtual {v3, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    iget-object v0, v0, Livf;->a:Landroid/util/LruCache;

    .line 54
    .line 55
    invoke-virtual {v0, v1, p1}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    :cond_1
    iget p0, p0, Lfsu;->a:I

    .line 59
    .line 60
    invoke-static {v2, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :cond_2
    iget-object v0, p0, Lfsu;->d:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p1, Lwyx;

    .line 67
    .line 68
    iget-object v1, p0, Lfsu;->b:Ljava/lang/Object;

    .line 69
    .line 70
    iget-object v3, p0, Lfsu;->c:Ljava/lang/Object;

    .line 71
    .line 72
    sget-object v4, Lovu;->e:Lovu;

    .line 73
    .line 74
    check-cast v3, Liur;

    .line 75
    .line 76
    iget-object v3, v3, Liur;->g:Livf;

    .line 77
    .line 78
    check-cast v1, Ljava/lang/String;

    .line 79
    .line 80
    check-cast v0, Lrmc;

    .line 81
    .line 82
    invoke-virtual {v3, v1, v4, v0, p1}, Livf;->d(Ljava/lang/String;Lovu;Lrmc;Lwyx;)V

    .line 83
    .line 84
    .line 85
    iget p0, p0, Lfsu;->a:I

    .line 86
    .line 87
    invoke-static {v2, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 88
    .line 89
    .line 90
    return-void

    .line 91
    :cond_3
    iget-object v0, p0, Lfsu;->d:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast p1, Lwyx;

    .line 94
    .line 95
    if-eqz v0, :cond_4

    .line 96
    .line 97
    move-object v4, v0

    .line 98
    check-cast v4, Lfsw;

    .line 99
    .line 100
    iget-boolean v5, v4, Lfsw;->c:Z

    .line 101
    .line 102
    if-nez v5, :cond_4

    .line 103
    .line 104
    iget-boolean v4, v4, Lfsw;->d:Z

    .line 105
    .line 106
    if-eqz v4, :cond_11

    .line 107
    .line 108
    :cond_4
    if-eqz p1, :cond_6

    .line 109
    .line 110
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 111
    .line 112
    .line 113
    move-result v4

    .line 114
    if-nez v4, :cond_6

    .line 115
    .line 116
    iget v4, p0, Lfsu;->a:I

    .line 117
    .line 118
    iget-object p0, p0, Lfsu;->b:Ljava/lang/Object;

    .line 119
    .line 120
    if-ne v4, v3, :cond_5

    .line 121
    .line 122
    invoke-virtual {p1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    check-cast p1, Lfqz;

    .line 127
    .line 128
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 129
    .line 130
    check-cast v0, Lfsw;

    .line 131
    .line 132
    invoke-virtual {p0, p1, v3, v0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->X(Lfqz;ILfsw;)V

    .line 133
    .line 134
    .line 135
    return-void

    .line 136
    :cond_5
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 137
    .line 138
    check-cast v0, Lfsw;

    .line 139
    .line 140
    invoke-virtual {p0, p1, v1, v0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->Y(Lwyx;ILfsw;)V

    .line 141
    .line 142
    .line 143
    return-void

    .line 144
    :cond_6
    iget-object p1, p0, Lfsu;->b:Ljava/lang/Object;

    .line 145
    .line 146
    iget-object v1, p0, Lfsu;->c:Ljava/lang/Object;

    .line 147
    .line 148
    iget p0, p0, Lfsu;->a:I

    .line 149
    .line 150
    check-cast v1, Lfqz;

    .line 151
    .line 152
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 153
    .line 154
    check-cast v0, Lfsw;

    .line 155
    .line 156
    invoke-virtual {p1, v1, p0, v0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->X(Lfqz;ILfsw;)V

    .line 157
    .line 158
    .line 159
    return-void

    .line 160
    :cond_7
    check-cast p1, Ljava/lang/Void;

    .line 161
    .line 162
    iget p1, p0, Lfsu;->a:I

    .line 163
    .line 164
    add-int/lit8 p1, p1, -0x1

    .line 165
    .line 166
    iget-object v0, p0, Lfsu;->d:Ljava/lang/Object;

    .line 167
    .line 168
    if-eqz p1, :cond_f

    .line 169
    .line 170
    iget-object p1, p0, Lfsu;->b:Ljava/lang/Object;

    .line 171
    .line 172
    iget-object p0, p0, Lfsu;->c:Ljava/lang/Object;

    .line 173
    .line 174
    const/4 v4, 0x4

    .line 175
    if-eqz p0, :cond_b

    .line 176
    .line 177
    move-object v5, p0

    .line 178
    check-cast v5, Lfsw;

    .line 179
    .line 180
    iget-boolean v6, v5, Lfsw;->d:Z

    .line 181
    .line 182
    if-nez v6, :cond_b

    .line 183
    .line 184
    iget-boolean v5, v5, Lfsw;->c:Z

    .line 185
    .line 186
    if-nez v5, :cond_b

    .line 187
    .line 188
    new-instance v1, Lwys;

    .line 189
    .line 190
    invoke-direct {v1, v4}, Lwym;-><init>(I)V

    .line 191
    .line 192
    .line 193
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 194
    .line 195
    .line 196
    move-result v3

    .line 197
    :goto_1
    if-ge v2, v3, :cond_a

    .line 198
    .line 199
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object v4

    .line 203
    check-cast v4, Lfqz;

    .line 204
    .line 205
    move-object v5, v0

    .line 206
    check-cast v5, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 207
    .line 208
    iget-object v6, v5, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->g:Lfsw;

    .line 209
    .line 210
    iget-object v5, v5, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->f:Ljava/util/Set;

    .line 211
    .line 212
    iget-wide v7, v4, Lfqz;->d:J

    .line 213
    .line 214
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 215
    .line 216
    .line 217
    move-result-object v7

    .line 218
    invoke-interface {v5, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 219
    .line 220
    .line 221
    move-result v5

    .line 222
    if-nez v5, :cond_9

    .line 223
    .line 224
    if-eqz v6, :cond_8

    .line 225
    .line 226
    if-eq v6, p0, :cond_8

    .line 227
    .line 228
    iget-boolean v5, v6, Lfsw;->c:Z

    .line 229
    .line 230
    if-eqz v5, :cond_8

    .line 231
    .line 232
    iget-object v5, v6, Lfsw;->a:Ljava/util/Set;

    .line 233
    .line 234
    invoke-interface {v5, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 235
    .line 236
    .line 237
    move-result v5

    .line 238
    if-nez v5, :cond_9

    .line 239
    .line 240
    :cond_8
    invoke-virtual {v1, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    :cond_9
    add-int/lit8 v2, v2, 0x1

    .line 244
    .line 245
    goto :goto_1

    .line 246
    :cond_a
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 251
    .line 252
    .line 253
    move-result p1

    .line 254
    if-nez p1, :cond_11

    .line 255
    .line 256
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 257
    .line 258
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->O(Lwyx;)V

    .line 259
    .line 260
    .line 261
    return-void

    .line 262
    :cond_b
    move-object v5, p1

    .line 263
    check-cast v5, Lwyx;

    .line 264
    .line 265
    invoke-virtual {v5, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v5

    .line 269
    check-cast v5, Lfqz;

    .line 270
    .line 271
    move-object v6, v0

    .line 272
    check-cast v6, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 273
    .line 274
    iget-object v7, v6, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->z:Lpnq;

    .line 275
    .line 276
    if-eqz v7, :cond_d

    .line 277
    .line 278
    invoke-virtual {v5}, Lfqz;->i()Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v7

    .line 282
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 283
    .line 284
    .line 285
    move-result v7

    .line 286
    if-nez v7, :cond_c

    .line 287
    .line 288
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 289
    .line 290
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eX()Lqhw;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    sget-object v4, Lfty;->k:Lfty;

    .line 295
    .line 296
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 297
    .line 298
    .line 299
    move-result-object v1

    .line 300
    new-array v3, v3, [Ljava/lang/Object;

    .line 301
    .line 302
    aput-object v1, v3, v2

    .line 303
    .line 304
    invoke-interface {v0, v4, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 305
    .line 306
    .line 307
    goto :goto_2

    .line 308
    :cond_c
    invoke-virtual {v5}, Lfqz;->j()Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object v1

    .line 312
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 313
    .line 314
    .line 315
    move-result v1

    .line 316
    if-nez v1, :cond_d

    .line 317
    .line 318
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 319
    .line 320
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eX()Lqhw;

    .line 321
    .line 322
    .line 323
    move-result-object v0

    .line 324
    sget-object v1, Lfty;->k:Lfty;

    .line 325
    .line 326
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 327
    .line 328
    .line 329
    move-result-object v4

    .line 330
    new-array v3, v3, [Ljava/lang/Object;

    .line 331
    .line 332
    aput-object v4, v3, v2

    .line 333
    .line 334
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 335
    .line 336
    .line 337
    :cond_d
    :goto_2
    if-eqz p0, :cond_e

    .line 338
    .line 339
    check-cast p0, Lfsw;

    .line 340
    .line 341
    iget-boolean v0, p0, Lfsw;->d:Z

    .line 342
    .line 343
    if-nez v0, :cond_e

    .line 344
    .line 345
    invoke-virtual {v6}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->V()Z

    .line 346
    .line 347
    .line 348
    move-result v0

    .line 349
    if-eqz v0, :cond_e

    .line 350
    .line 351
    iget-object p0, p0, Lfsw;->b:Ljava/util/List;

    .line 352
    .line 353
    invoke-interface {p0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 354
    .line 355
    .line 356
    :cond_e
    invoke-virtual {v6}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->F()V

    .line 357
    .line 358
    .line 359
    goto :goto_3

    .line 360
    :cond_f
    iget-object p0, p0, Lfsu;->b:Ljava/lang/Object;

    .line 361
    .line 362
    check-cast p0, Lwyx;

    .line 363
    .line 364
    invoke-virtual {p0, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object p0

    .line 368
    check-cast p0, Lfqz;

    .line 369
    .line 370
    move-object p1, v0

    .line 371
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 372
    .line 373
    iget-object v1, p1, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->z:Lpnq;

    .line 374
    .line 375
    if-eqz v1, :cond_10

    .line 376
    .line 377
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 378
    .line 379
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eX()Lqhw;

    .line 380
    .line 381
    .line 382
    move-result-object v0

    .line 383
    sget-object v1, Lfty;->k:Lfty;

    .line 384
    .line 385
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 386
    .line 387
    .line 388
    move-result-object v4

    .line 389
    new-array v3, v3, [Ljava/lang/Object;

    .line 390
    .line 391
    aput-object v4, v3, v2

    .line 392
    .line 393
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 394
    .line 395
    .line 396
    const/16 v0, 0xc

    .line 397
    .line 398
    invoke-virtual {p1, v0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->H(I)V

    .line 399
    .line 400
    .line 401
    :cond_10
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->c:Lfsc;

    .line 402
    .line 403
    if-eqz p1, :cond_11

    .line 404
    .line 405
    invoke-virtual {p1, p0}, Lfsc;->I(Lfqz;)V

    .line 406
    .line 407
    .line 408
    :cond_11
    :goto_3
    return-void
.end method
