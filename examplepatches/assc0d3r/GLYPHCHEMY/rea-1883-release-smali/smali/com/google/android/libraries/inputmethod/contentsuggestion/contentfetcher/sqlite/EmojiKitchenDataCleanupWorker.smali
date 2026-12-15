.class public final Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;
.super Lcom/google/android/libraries/inputmethod/work/ImeWorker;
.source "PG"


# static fields
.field public static final d:Lxhg;

.field static final e:Lomh;

.field public static final f:Lluk;


# instance fields
.field private final h:Lqzm;

.field private final i:Landroid/content/Context;

.field private final j:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 8
    .line 9
    const-string v0, "require_device_idle_for_emoji_kitchen_data_cleanup"

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->e:Lomh;

    .line 17
    .line 18
    new-instance v1, Lcvz;

    .line 19
    .line 20
    const-class v2, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;

    .line 21
    .line 22
    invoke-direct {v1, v2}, Lcwk;-><init>(Ljava/lang/Class;)V

    .line 23
    .line 24
    .line 25
    const-string v2, "emoji_kitchen_data_cleanup_work"

    .line 26
    .line 27
    invoke-virtual {v1, v2}, Lcwk;->b(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v1, v2}, Lcwk;->f(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    new-instance v2, Lcvh;

    .line 34
    .line 35
    invoke-direct {v2}, Lcvh;-><init>()V

    .line 36
    .line 37
    .line 38
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Ljava/lang/Boolean;

    .line 43
    .line 44
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    iput-boolean v0, v2, Lcvh;->b:Z

    .line 49
    .line 50
    invoke-virtual {v2}, Lcvh;->a()Lcvj;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-virtual {v1, v0}, Lcwk;->d(Lcvj;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v1}, Lcwk;->g()Lluk;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    sput-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->f:Lluk;

    .line 62
    .line 63
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroidx/work/WorkerParameters;)V
    .locals 1

    .line 1
    const-string v0, "emoji_kitchen_data_cleanup_work"

    .line 2
    .line 3
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/libraries/inputmethod/work/ImeWorker;-><init>(Landroid/content/Context;Landroidx/work/WorkerParameters;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p2, Lnuo;->a:Lxhg;

    .line 7
    .line 8
    const-string p2, "emoji_kitchen_data"

    .line 9
    .line 10
    invoke-static {p1, p2}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->h:Lqzm;

    .line 15
    .line 16
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->i:Landroid/content/Context;

    .line 17
    .line 18
    invoke-static {}, Lqht;->b()Lqhw;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->j:Lqhw;

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final d()V
    .locals 5

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xaa

    .line 10
    .line 11
    const-string v2, "EmojiKitchenDataCleanupWorker.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker"

    .line 14
    .line 15
    const-string v4, "onStopped"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Emoji kitchen data cleanup work stopped."

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lntv;->b:Lntv;

    .line 29
    .line 30
    const/4 v1, 0x1

    .line 31
    new-array v1, v1, [Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v2, Lntq;->g:Lntq;

    .line 34
    .line 35
    const/4 v3, 0x0

    .line 36
    aput-object v2, v1, v3

    .line 37
    .line 38
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->j:Lqhw;

    .line 39
    .line 40
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public final k()Lbou;
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Lxhd;

    .line 10
    .line 11
    const/16 v3, 0x41

    .line 12
    .line 13
    const-string v4, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker"

    .line 14
    .line 15
    const-string v5, "doWorkInner"

    .line 16
    .line 17
    const-string v6, "EmojiKitchenDataCleanupWorker.java"

    .line 18
    .line 19
    invoke-interface {v2, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Lxhd;

    .line 24
    .line 25
    const-string v3, "Starting emoji kitchen data cleanup work."

    .line 26
    .line 27
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    sget-object v2, Lntv;->b:Lntv;

    .line 31
    .line 32
    const/4 v3, 0x1

    .line 33
    new-array v7, v3, [Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v8, Lntq;->c:Lntq;

    .line 36
    .line 37
    const/4 v9, 0x0

    .line 38
    aput-object v8, v7, v9

    .line 39
    .line 40
    iget-object v8, v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->j:Lqhw;

    .line 41
    .line 42
    invoke-interface {v8, v2, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    sget-object v7, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->e:Lomh;

    .line 46
    .line 47
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    check-cast v7, Ljava/lang/Boolean;

    .line 52
    .line 53
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 54
    .line 55
    .line 56
    move-result v7

    .line 57
    if-eqz v7, :cond_0

    .line 58
    .line 59
    iget-object v7, v1, Lcvx;->a:Landroid/content/Context;

    .line 60
    .line 61
    invoke-static {v7}, Lskm;->l(Landroid/content/Context;)Z

    .line 62
    .line 63
    .line 64
    move-result v7

    .line 65
    if-eqz v7, :cond_0

    .line 66
    .line 67
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    check-cast v0, Lxhd;

    .line 72
    .line 73
    const/16 v1, 0x47

    .line 74
    .line 75
    invoke-interface {v0, v4, v5, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast v0, Lxhd;

    .line 80
    .line 81
    const-string v1, "Device in interactive state, rescheduling task"

    .line 82
    .line 83
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    new-array v0, v3, [Ljava/lang/Object;

    .line 87
    .line 88
    sget-object v1, Lntq;->h:Lntq;

    .line 89
    .line 90
    aput-object v1, v0, v9

    .line 91
    .line 92
    invoke-interface {v8, v2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    new-instance v0, Lcvv;

    .line 96
    .line 97
    invoke-direct {v0}, Lcvv;-><init>()V

    .line 98
    .line 99
    .line 100
    return-object v0

    .line 101
    :cond_0
    iget-object v7, v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->h:Lqzm;

    .line 102
    .line 103
    sget-object v10, Lnuo;->a:Lxhg;

    .line 104
    .line 105
    const-string v10, "pref_emoji_kitchen_data_version"

    .line 106
    .line 107
    const/4 v11, -0x1

    .line 108
    invoke-virtual {v7, v10, v11}, Lcgm;->b(Ljava/lang/String;I)I

    .line 109
    .line 110
    .line 111
    move-result v10

    .line 112
    if-ne v10, v11, :cond_1

    .line 113
    .line 114
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast v0, Lxhd;

    .line 119
    .line 120
    const/16 v1, 0x4f

    .line 121
    .line 122
    invoke-interface {v0, v4, v5, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    check-cast v0, Lxhd;

    .line 127
    .line 128
    const-string v1, "Found the invalid current version, stopping the work."

    .line 129
    .line 130
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    new-array v0, v3, [Ljava/lang/Object;

    .line 134
    .line 135
    sget-object v1, Lntq;->f:Lntq;

    .line 136
    .line 137
    aput-object v1, v0, v9

    .line 138
    .line 139
    invoke-interface {v8, v2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    new-instance v0, Lcvw;

    .line 143
    .line 144
    invoke-direct {v0}, Lcvw;-><init>()V

    .line 145
    .line 146
    .line 147
    return-object v0

    .line 148
    :cond_1
    sget-object v0, Lnuo;->b:Lwsg;

    .line 149
    .line 150
    const-string v2, "pref_emoji_kitchen_data_versions_to_delete"

    .line 151
    .line 152
    const-string v8, ""

    .line 153
    .line 154
    invoke-virtual {v7, v2, v8}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v7

    .line 158
    invoke-virtual {v0, v7}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    new-instance v7, Lxad;

    .line 163
    .line 164
    invoke-direct {v7}, Lxad;-><init>()V

    .line 165
    .line 166
    .line 167
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 168
    .line 169
    .line 170
    move-result-object v8

    .line 171
    const-string v11, "EmojiKitchenDatabaseUtils.java"

    .line 172
    .line 173
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 174
    .line 175
    .line 176
    move-result v0

    .line 177
    if-eqz v0, :cond_3

    .line 178
    .line 179
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    move-object v13, v0

    .line 184
    check-cast v13, Ljava/lang/String;

    .line 185
    .line 186
    :try_start_0
    invoke-static {v13}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 187
    .line 188
    .line 189
    move-result v0

    .line 190
    if-ne v0, v10, :cond_2

    .line 191
    .line 192
    sget-object v12, Lnuo;->a:Lxhg;

    .line 193
    .line 194
    invoke-virtual {v12}, Lxgw;->b()Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v12

    .line 198
    check-cast v12, Lxhd;

    .line 199
    .line 200
    const-string v14, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabaseUtils"

    .line 201
    .line 202
    const-string v15, "getVersionsForCleanup"
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_1

    .line 203
    .line 204
    move/from16 v19, v9

    .line 205
    .line 206
    const/16 v9, 0xa7

    .line 207
    .line 208
    :try_start_1
    invoke-interface {v12, v14, v15, v9, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v9

    .line 212
    check-cast v9, Lxhd;

    .line 213
    .line 214
    const-string v12, "Skipping version %d in emoji kitchen data cleanup work, which is the same as the current version."

    .line 215
    .line 216
    invoke-interface {v9, v12, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 217
    .line 218
    .line 219
    goto :goto_1

    .line 220
    :cond_2
    move/from16 v19, v9

    .line 221
    .line 222
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    invoke-virtual {v7, v0}, Lxad;->h(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_0

    .line 227
    .line 228
    .line 229
    :goto_1
    move-object/from16 v17, v11

    .line 230
    .line 231
    goto :goto_3

    .line 232
    :catch_0
    move-exception v0

    .line 233
    goto :goto_2

    .line 234
    :catch_1
    move-exception v0

    .line 235
    move/from16 v19, v9

    .line 236
    .line 237
    :goto_2
    move-object/from16 v18, v0

    .line 238
    .line 239
    sget-object v0, Lnuo;->a:Lxhg;

    .line 240
    .line 241
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    const-string v12, "Failed to parse version for emoji kitchen data cleanup work: %s"

    .line 246
    .line 247
    const/16 v16, 0xaf

    .line 248
    .line 249
    const-string v14, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabaseUtils"

    .line 250
    .line 251
    const-string v15, "getVersionsForCleanup"

    .line 252
    .line 253
    move-object/from16 v17, v11

    .line 254
    .line 255
    move-object v11, v0

    .line 256
    invoke-static/range {v11 .. v18}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 257
    .line 258
    .line 259
    :goto_3
    move-object/from16 v11, v17

    .line 260
    .line 261
    move/from16 v9, v19

    .line 262
    .line 263
    goto :goto_0

    .line 264
    :cond_3
    move/from16 v19, v9

    .line 265
    .line 266
    invoke-virtual {v7}, Lxad;->g()Lxaf;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    invoke-virtual {v0}, Lwyn;->g()Lwyx;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 275
    .line 276
    .line 277
    move-result v7

    .line 278
    if-eqz v7, :cond_4

    .line 279
    .line 280
    iget-object v0, v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->j:Lqhw;

    .line 281
    .line 282
    sget-object v1, Lntv;->b:Lntv;

    .line 283
    .line 284
    new-array v2, v3, [Ljava/lang/Object;

    .line 285
    .line 286
    sget-object v3, Lntq;->e:Lntq;

    .line 287
    .line 288
    aput-object v3, v2, v19

    .line 289
    .line 290
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 291
    .line 292
    .line 293
    new-instance v0, Lcvw;

    .line 294
    .line 295
    invoke-direct {v0}, Lcvw;-><init>()V

    .line 296
    .line 297
    .line 298
    return-object v0

    .line 299
    :cond_4
    new-instance v7, Lwys;

    .line 300
    .line 301
    const/4 v8, 0x4

    .line 302
    invoke-direct {v7, v8}, Lwym;-><init>(I)V

    .line 303
    .line 304
    .line 305
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 306
    .line 307
    .line 308
    move-result v9

    .line 309
    move/from16 v11, v19

    .line 310
    .line 311
    :goto_4
    if-ge v11, v9, :cond_a

    .line 312
    .line 313
    invoke-interface {v0, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object v12

    .line 317
    check-cast v12, Ljava/lang/Integer;

    .line 318
    .line 319
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 320
    .line 321
    .line 322
    move-result v13

    .line 323
    invoke-static {v13}, Lnuo;->a(I)Ljava/lang/String;

    .line 324
    .line 325
    .line 326
    move-result-object v14

    .line 327
    iget-object v15, v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->i:Landroid/content/Context;

    .line 328
    .line 329
    invoke-virtual {v15, v14}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 330
    .line 331
    .line 332
    move-result-object v14

    .line 333
    move/from16 v16, v8

    .line 334
    .line 335
    sget-object v8, Lskp;->b:Lskp;

    .line 336
    .line 337
    const/4 v3, 0x0

    .line 338
    invoke-virtual {v8, v14, v3}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 339
    .line 340
    .line 341
    move-result v14

    .line 342
    const-string v3, "deleteDatabaseFiles"

    .line 343
    .line 344
    if-nez v14, :cond_5

    .line 345
    .line 346
    sget-object v14, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 347
    .line 348
    invoke-virtual {v14}, Lxgw;->d()Lxhu;

    .line 349
    .line 350
    .line 351
    move-result-object v14

    .line 352
    check-cast v14, Lxhd;

    .line 353
    .line 354
    move-object/from16 v20, v0

    .line 355
    .line 356
    const/16 v0, 0x8c

    .line 357
    .line 358
    invoke-interface {v14, v4, v3, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    check-cast v0, Lxhd;

    .line 363
    .line 364
    const-string v14, "Failed to delete emoji kitchen database file with version: %d"

    .line 365
    .line 366
    invoke-interface {v0, v14, v13}, Lxhd;->u(Ljava/lang/String;I)V

    .line 367
    .line 368
    .line 369
    move/from16 v0, v19

    .line 370
    .line 371
    goto :goto_5

    .line 372
    :cond_5
    move-object/from16 v20, v0

    .line 373
    .line 374
    const/4 v0, 0x1

    .line 375
    :goto_5
    const-string v14, ".db-journal"

    .line 376
    .line 377
    move/from16 v21, v0

    .line 378
    .line 379
    const-string v0, "emoji_kitchen_"

    .line 380
    .line 381
    invoke-static {v13, v0, v14}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 382
    .line 383
    .line 384
    move-result-object v14

    .line 385
    invoke-virtual {v15, v14}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 386
    .line 387
    .line 388
    move-result-object v14

    .line 389
    move/from16 v22, v9

    .line 390
    .line 391
    const/4 v9, 0x0

    .line 392
    invoke-virtual {v8, v14, v9}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 393
    .line 394
    .line 395
    move-result v14

    .line 396
    if-nez v14, :cond_6

    .line 397
    .line 398
    sget-object v9, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 399
    .line 400
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 401
    .line 402
    .line 403
    move-result-object v9

    .line 404
    check-cast v9, Lxhd;

    .line 405
    .line 406
    const/16 v14, 0x93

    .line 407
    .line 408
    invoke-interface {v9, v4, v3, v14, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 409
    .line 410
    .line 411
    move-result-object v9

    .line 412
    check-cast v9, Lxhd;

    .line 413
    .line 414
    const-string v14, "Failed to delete emoji kitchen database journal file with version: %d"

    .line 415
    .line 416
    invoke-interface {v9, v14, v13}, Lxhd;->u(Ljava/lang/String;I)V

    .line 417
    .line 418
    .line 419
    move/from16 v21, v19

    .line 420
    .line 421
    :cond_6
    const-string v9, ".db-shm"

    .line 422
    .line 423
    invoke-static {v13, v0, v9}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 424
    .line 425
    .line 426
    move-result-object v9

    .line 427
    invoke-virtual {v15, v9}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 428
    .line 429
    .line 430
    move-result-object v9

    .line 431
    const/4 v14, 0x0

    .line 432
    invoke-virtual {v8, v9, v14}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 433
    .line 434
    .line 435
    move-result v9

    .line 436
    if-nez v9, :cond_7

    .line 437
    .line 438
    sget-object v9, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 439
    .line 440
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 441
    .line 442
    .line 443
    move-result-object v9

    .line 444
    check-cast v9, Lxhd;

    .line 445
    .line 446
    const/16 v14, 0x9a

    .line 447
    .line 448
    invoke-interface {v9, v4, v3, v14, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 449
    .line 450
    .line 451
    move-result-object v9

    .line 452
    check-cast v9, Lxhd;

    .line 453
    .line 454
    const-string v14, "Failed to delete emoji kitchen database shm file with version: %d"

    .line 455
    .line 456
    invoke-interface {v9, v14, v13}, Lxhd;->u(Ljava/lang/String;I)V

    .line 457
    .line 458
    .line 459
    move/from16 v21, v19

    .line 460
    .line 461
    :cond_7
    const-string v9, ".db-wal"

    .line 462
    .line 463
    invoke-static {v13, v0, v9}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 464
    .line 465
    .line 466
    move-result-object v0

    .line 467
    invoke-virtual {v15, v0}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 468
    .line 469
    .line 470
    move-result-object v0

    .line 471
    const/4 v9, 0x0

    .line 472
    invoke-virtual {v8, v0, v9}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 473
    .line 474
    .line 475
    move-result v0

    .line 476
    if-nez v0, :cond_8

    .line 477
    .line 478
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 479
    .line 480
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 481
    .line 482
    .line 483
    move-result-object v0

    .line 484
    check-cast v0, Lxhd;

    .line 485
    .line 486
    const/16 v8, 0xa1

    .line 487
    .line 488
    invoke-interface {v0, v4, v3, v8, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    check-cast v0, Lxhd;

    .line 493
    .line 494
    const-string v3, "Failed to delete emoji kitchen database wal file with version: %d"

    .line 495
    .line 496
    invoke-interface {v0, v3, v13}, Lxhd;->u(Ljava/lang/String;I)V

    .line 497
    .line 498
    .line 499
    move/from16 v21, v19

    .line 500
    .line 501
    :cond_8
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 502
    .line 503
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 504
    .line 505
    .line 506
    move-result-object v3

    .line 507
    invoke-static/range {v21 .. v21}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 508
    .line 509
    .line 510
    move-result-object v8

    .line 511
    const/4 v9, 0x1

    .line 512
    new-array v14, v9, [Ljava/lang/Object;

    .line 513
    .line 514
    aput-object v8, v14, v19

    .line 515
    .line 516
    const-string v8, "Cleaned up old database files (dataVersion=%d, currentDataVersion=%d, success=%s)."

    .line 517
    .line 518
    invoke-virtual {v0, v8, v12, v3, v14}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 519
    .line 520
    .line 521
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 522
    .line 523
    if-nez v21, :cond_9

    .line 524
    .line 525
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 526
    .line 527
    .line 528
    move-result-object v0

    .line 529
    check-cast v0, Lxhd;

    .line 530
    .line 531
    const/16 v3, 0x66

    .line 532
    .line 533
    invoke-interface {v0, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 534
    .line 535
    .line 536
    move-result-object v0

    .line 537
    check-cast v0, Lxhd;

    .line 538
    .line 539
    const-string v3, "Failed to delete emoji kitchen database version: %d"

    .line 540
    .line 541
    invoke-interface {v0, v3, v13}, Lxhd;->u(Ljava/lang/String;I)V

    .line 542
    .line 543
    .line 544
    iget-object v0, v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->j:Lqhw;

    .line 545
    .line 546
    sget-object v3, Lntv;->a:Lntv;

    .line 547
    .line 548
    sget-object v8, Lxqg;->a:Lxqg;

    .line 549
    .line 550
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 551
    .line 552
    .line 553
    move-result-object v8

    .line 554
    invoke-virtual {v8}, Laawz;->O()V

    .line 555
    .line 556
    .line 557
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 558
    .line 559
    check-cast v9, Lxqg;

    .line 560
    .line 561
    iget v14, v9, Lxqg;->b:I

    .line 562
    .line 563
    const/16 v17, 0x1

    .line 564
    .line 565
    or-int/lit8 v14, v14, 0x1

    .line 566
    .line 567
    iput v14, v9, Lxqg;->b:I

    .line 568
    .line 569
    iput v13, v9, Lxqg;->c:I

    .line 570
    .line 571
    invoke-virtual {v8}, Laawz;->O()V

    .line 572
    .line 573
    .line 574
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 575
    .line 576
    check-cast v9, Lxqg;

    .line 577
    .line 578
    const/4 v13, 0x7

    .line 579
    iput v13, v9, Lxqg;->d:I

    .line 580
    .line 581
    iget v13, v9, Lxqg;->b:I

    .line 582
    .line 583
    or-int/lit8 v13, v13, 0x2

    .line 584
    .line 585
    iput v13, v9, Lxqg;->b:I

    .line 586
    .line 587
    invoke-virtual {v8}, Laawz;->O()V

    .line 588
    .line 589
    .line 590
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 591
    .line 592
    check-cast v9, Lxqg;

    .line 593
    .line 594
    const/4 v13, 0x5

    .line 595
    iput v13, v9, Lxqg;->e:I

    .line 596
    .line 597
    iget v13, v9, Lxqg;->b:I

    .line 598
    .line 599
    or-int/lit8 v13, v13, 0x4

    .line 600
    .line 601
    iput v13, v9, Lxqg;->b:I

    .line 602
    .line 603
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 604
    .line 605
    .line 606
    move-result-object v8

    .line 607
    const/4 v9, 0x1

    .line 608
    new-array v13, v9, [Ljava/lang/Object;

    .line 609
    .line 610
    aput-object v8, v13, v19

    .line 611
    .line 612
    invoke-interface {v0, v3, v13}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 613
    .line 614
    .line 615
    invoke-virtual {v7, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 616
    .line 617
    .line 618
    goto :goto_6

    .line 619
    :cond_9
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 620
    .line 621
    .line 622
    move-result-object v0

    .line 623
    check-cast v0, Lxhd;

    .line 624
    .line 625
    const/16 v3, 0x70

    .line 626
    .line 627
    invoke-interface {v0, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 628
    .line 629
    .line 630
    move-result-object v0

    .line 631
    check-cast v0, Lxhd;

    .line 632
    .line 633
    const-string v3, "Successfully deleted emoji kitchen database version: %d"

    .line 634
    .line 635
    invoke-interface {v0, v3, v13}, Lxhd;->u(Ljava/lang/String;I)V

    .line 636
    .line 637
    .line 638
    iget-object v0, v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->j:Lqhw;

    .line 639
    .line 640
    sget-object v3, Lntv;->a:Lntv;

    .line 641
    .line 642
    sget-object v8, Lxqg;->a:Lxqg;

    .line 643
    .line 644
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 645
    .line 646
    .line 647
    move-result-object v8

    .line 648
    invoke-virtual {v8}, Laawz;->O()V

    .line 649
    .line 650
    .line 651
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 652
    .line 653
    check-cast v9, Lxqg;

    .line 654
    .line 655
    iget v12, v9, Lxqg;->b:I

    .line 656
    .line 657
    const/16 v17, 0x1

    .line 658
    .line 659
    or-int/lit8 v12, v12, 0x1

    .line 660
    .line 661
    iput v12, v9, Lxqg;->b:I

    .line 662
    .line 663
    iput v13, v9, Lxqg;->c:I

    .line 664
    .line 665
    invoke-virtual {v8}, Laawz;->O()V

    .line 666
    .line 667
    .line 668
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 669
    .line 670
    check-cast v9, Lxqg;

    .line 671
    .line 672
    const/4 v12, 0x6

    .line 673
    iput v12, v9, Lxqg;->d:I

    .line 674
    .line 675
    iget v12, v9, Lxqg;->b:I

    .line 676
    .line 677
    or-int/lit8 v12, v12, 0x2

    .line 678
    .line 679
    iput v12, v9, Lxqg;->b:I

    .line 680
    .line 681
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 682
    .line 683
    .line 684
    move-result-object v8

    .line 685
    const/4 v9, 0x1

    .line 686
    new-array v12, v9, [Ljava/lang/Object;

    .line 687
    .line 688
    aput-object v8, v12, v19

    .line 689
    .line 690
    invoke-interface {v0, v3, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 691
    .line 692
    .line 693
    :goto_6
    add-int/lit8 v11, v11, 0x1

    .line 694
    .line 695
    move/from16 v8, v16

    .line 696
    .line 697
    move-object/from16 v0, v20

    .line 698
    .line 699
    move/from16 v9, v22

    .line 700
    .line 701
    goto/16 :goto_4

    .line 702
    .line 703
    :cond_a
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 704
    .line 705
    .line 706
    move-result-object v0

    .line 707
    iget-object v3, v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->h:Lqzm;

    .line 708
    .line 709
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 710
    .line 711
    .line 712
    move-result-object v4

    .line 713
    new-instance v5, Lmrx;

    .line 714
    .line 715
    const/16 v6, 0x10

    .line 716
    .line 717
    invoke-direct {v5, v6}, Lmrx;-><init>(I)V

    .line 718
    .line 719
    .line 720
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 721
    .line 722
    .line 723
    move-result-object v4

    .line 724
    const-string v5, ","

    .line 725
    .line 726
    invoke-static {v5}, Lj$/util/stream/Collectors;->joining(Ljava/lang/CharSequence;)Lj$/util/stream/Collector;

    .line 727
    .line 728
    .line 729
    move-result-object v5

    .line 730
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 731
    .line 732
    .line 733
    move-result-object v4

    .line 734
    invoke-virtual {v3, v2, v4}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 735
    .line 736
    .line 737
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 738
    .line 739
    .line 740
    move-result v0

    .line 741
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->j:Lqhw;

    .line 742
    .line 743
    if-eqz v0, :cond_b

    .line 744
    .line 745
    sget-object v0, Lntv;->b:Lntv;

    .line 746
    .line 747
    const/4 v9, 0x1

    .line 748
    new-array v2, v9, [Ljava/lang/Object;

    .line 749
    .line 750
    sget-object v3, Lntq;->d:Lntq;

    .line 751
    .line 752
    aput-object v3, v2, v19

    .line 753
    .line 754
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 755
    .line 756
    .line 757
    new-instance v0, Lcvw;

    .line 758
    .line 759
    invoke-direct {v0}, Lcvw;-><init>()V

    .line 760
    .line 761
    .line 762
    goto :goto_7

    .line 763
    :cond_b
    const/4 v9, 0x1

    .line 764
    sget-object v0, Lntv;->b:Lntv;

    .line 765
    .line 766
    new-array v2, v9, [Ljava/lang/Object;

    .line 767
    .line 768
    sget-object v3, Lntq;->i:Lntq;

    .line 769
    .line 770
    aput-object v3, v2, v19

    .line 771
    .line 772
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 773
    .line 774
    .line 775
    new-instance v0, Lcvv;

    .line 776
    .line 777
    invoke-direct {v0}, Lcvv;-><init>()V

    .line 778
    .line 779
    .line 780
    :goto_7
    return-object v0
.end method
