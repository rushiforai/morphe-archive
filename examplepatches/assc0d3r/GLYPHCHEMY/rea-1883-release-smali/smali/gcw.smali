.class public final Lgcw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# static fields
.field private static final a:Lxin;


# instance fields
.field private final b:Lgef;

.field private final c:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

.field private final d:Lqzm;

.field private final e:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "Delight5Facilitator"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgcw;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lgef;Lqzm;Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgcw;->e:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lgcw;->b:Lgef;

    .line 7
    .line 8
    iput-object p4, p0, Lgcw;->c:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 9
    .line 10
    iput-object p3, p0, Lgcw;->d:Lqzm;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 15

    .line 1
    sget-object v0, Lgcw;->a:Lxin;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxij;

    .line 8
    .line 9
    const/16 v2, 0x30

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/PersonalLanguageModelLoader"

    .line 12
    .line 13
    const-string v4, "call"

    .line 14
    .line 15
    const-string v5, "PersonalLanguageModelLoader.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxij;

    .line 22
    .line 23
    const-string v2, "Running personal language model loader"

    .line 24
    .line 25
    invoke-interface {v1, v2}, Lxij;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lgcw;->d:Lqzm;

    .line 29
    .line 30
    iget-object v2, p0, Lgcw;->c:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 31
    .line 32
    iget-object v6, v2, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->s:Lwyx;

    .line 33
    .line 34
    const v7, 0x7f140970

    .line 35
    .line 36
    .line 37
    const/4 v8, 0x0

    .line 38
    invoke-virtual {v1, v7, v8}, Lcgm;->x(IZ)Z

    .line 39
    .line 40
    .line 41
    move-result v9

    .line 42
    const/4 v10, 0x0

    .line 43
    const/4 v11, 0x1

    .line 44
    if-eqz v9, :cond_6

    .line 45
    .line 46
    invoke-static {}, Lrjb;->b()Z

    .line 47
    .line 48
    .line 49
    move-result v9

    .line 50
    if-nez v9, :cond_6

    .line 51
    .line 52
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    move v1, v8

    .line 57
    :goto_0
    if-ge v1, v0, :cond_0

    .line 58
    .line 59
    invoke-interface {v6, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    check-cast v3, Ljava/util/Locale;

    .line 64
    .line 65
    iget-object v4, p0, Lgcw;->b:Lgef;

    .line 66
    .line 67
    invoke-virtual {v4, v3}, Lgef;->a(Ljava/util/Locale;)Lzin;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    invoke-virtual {v2, v3, v11}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->x(Lzin;Z)V

    .line 72
    .line 73
    .line 74
    add-int/lit8 v1, v1, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_0
    iget-object v0, p0, Lgcw;->b:Lgef;

    .line 78
    .line 79
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eqz v3, :cond_2

    .line 88
    .line 89
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    check-cast v3, Ljava/util/Locale;

    .line 94
    .line 95
    invoke-virtual {v0, v3}, Lgef;->c(Ljava/util/Locale;)Ljava/io/File;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    .line 100
    .line 101
    .line 102
    move-result v4

    .line 103
    if-eqz v4, :cond_1

    .line 104
    .line 105
    iget-object v4, v0, Lgef;->c:Ljava/util/Map;

    .line 106
    .line 107
    invoke-interface {v4, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    if-eqz v3, :cond_1

    .line 112
    .line 113
    goto :goto_1

    .line 114
    :cond_1
    iget-object p0, p0, Lgcw;->e:Landroid/content/Context;

    .line 115
    .line 116
    invoke-static {p0}, Lqtv;->D(Landroid/content/Context;)Lqtv;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    invoke-virtual {p0}, Lnqz;->A()V

    .line 121
    .line 122
    .line 123
    sget-object p0, Lybx;->a:Lycb;

    .line 124
    .line 125
    return-object p0

    .line 126
    :cond_2
    new-instance p0, Ljava/util/ArrayList;

    .line 127
    .line 128
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    add-int/2addr v1, v11

    .line 133
    invoke-direct {p0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 134
    .line 135
    .line 136
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    move v3, v8

    .line 141
    :goto_2
    if-ge v3, v1, :cond_4

    .line 142
    .line 143
    invoke-interface {v6, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v4

    .line 147
    check-cast v4, Ljava/util/Locale;

    .line 148
    .line 149
    invoke-virtual {v0, v4}, Lgef;->a(Ljava/util/Locale;)Lzin;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    sget-object v5, Lzil;->a:Lzil;

    .line 154
    .line 155
    invoke-virtual {v2, v4, v5}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->A(Lzin;Lzil;)Z

    .line 156
    .line 157
    .line 158
    move-result v5

    .line 159
    if-eqz v5, :cond_3

    .line 160
    .line 161
    sget-object v5, Lzil;->b:Lzil;

    .line 162
    .line 163
    invoke-virtual {v2, v4, v5}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->y(Lzin;Lzil;)V

    .line 164
    .line 165
    .line 166
    iget-object v5, v2, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 167
    .line 168
    invoke-virtual {v5, v4}, Lgba;->c(Lzin;)Lycb;

    .line 169
    .line 170
    .line 171
    move-result-object v4

    .line 172
    invoke-interface {p0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    :cond_3
    add-int/lit8 v3, v3, 0x1

    .line 176
    .line 177
    goto :goto_2

    .line 178
    :cond_4
    invoke-virtual {v0, v6}, Lgef;->b(Ljava/util/List;)Lzjl;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    if-eqz v0, :cond_5

    .line 183
    .line 184
    iget-object v1, v2, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 185
    .line 186
    invoke-virtual {v1, v0}, Lgba;->d(Lzjl;)Lycb;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 191
    .line 192
    .line 193
    :cond_5
    sget-object v0, Lorm;->a:Lxhg;

    .line 194
    .line 195
    new-instance v0, Llut;

    .line 196
    .line 197
    new-instance v1, Laccp;

    .line 198
    .line 199
    invoke-static {p0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    invoke-direct {v1, v8, p0}, Laccp;-><init>(ZLwyx;)V

    .line 204
    .line 205
    .line 206
    invoke-direct {v0, v1, v10}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 207
    .line 208
    .line 209
    invoke-virtual {v0}, Llut;->n()Lorm;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    goto :goto_4

    .line 214
    :cond_6
    new-instance v9, Ljava/util/ArrayList;

    .line 215
    .line 216
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 217
    .line 218
    .line 219
    move-result v12

    .line 220
    add-int/2addr v12, v11

    .line 221
    invoke-direct {v9, v12}, Ljava/util/ArrayList;-><init>(I)V

    .line 222
    .line 223
    .line 224
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 225
    .line 226
    .line 227
    move-result v11

    .line 228
    move v12, v8

    .line 229
    :goto_3
    if-ge v12, v11, :cond_7

    .line 230
    .line 231
    invoke-interface {v6, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    move-result-object v13

    .line 235
    check-cast v13, Ljava/util/Locale;

    .line 236
    .line 237
    iget-object v14, p0, Lgcw;->b:Lgef;

    .line 238
    .line 239
    invoke-virtual {v14, v13}, Lgef;->a(Ljava/util/Locale;)Lzin;

    .line 240
    .line 241
    .line 242
    move-result-object v13

    .line 243
    iget-object v14, v2, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 244
    .line 245
    invoke-virtual {v14, v13}, Lgba;->e(Lzin;)Lycb;

    .line 246
    .line 247
    .line 248
    move-result-object v14

    .line 249
    invoke-virtual {v9, v14}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 250
    .line 251
    .line 252
    invoke-virtual {v2, v13, v8}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->x(Lzin;Z)V

    .line 253
    .line 254
    .line 255
    add-int/lit8 v12, v12, 0x1

    .line 256
    .line 257
    goto :goto_3

    .line 258
    :cond_7
    iget-object p0, v2, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 259
    .line 260
    sget-object v2, Lzjl;->a:Lzjl;

    .line 261
    .line 262
    invoke-virtual {p0, v2}, Lgba;->d(Lzjl;)Lycb;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    invoke-virtual {v9, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 270
    .line 271
    .line 272
    move-result-object p0

    .line 273
    check-cast p0, Lxij;

    .line 274
    .line 275
    const/16 v0, 0x46

    .line 276
    .line 277
    invoke-interface {p0, v3, v4, v0, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    check-cast p0, Lxij;

    .line 282
    .line 283
    invoke-virtual {v1, v7, v8}, Lcgm;->x(IZ)Z

    .line 284
    .line 285
    .line 286
    move-result v0

    .line 287
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    sget-object v1, Lrjb;->b:Lqpc;

    .line 292
    .line 293
    invoke-static {v1}, Lqpg;->f(Lqpc;)Z

    .line 294
    .line 295
    .line 296
    move-result v1

    .line 297
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    invoke-static {}, Lrjb;->b()Z

    .line 302
    .line 303
    .line 304
    move-result v2

    .line 305
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 306
    .line 307
    .line 308
    move-result-object v2

    .line 309
    const-string v3, "Personal language model is unloaded: enablePersonalization=%s, deviceLocked=%s, blockPersonalData=%s"

    .line 310
    .line 311
    invoke-interface {p0, v3, v0, v1, v2}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 312
    .line 313
    .line 314
    sget-object p0, Lorm;->a:Lxhg;

    .line 315
    .line 316
    new-instance p0, Llut;

    .line 317
    .line 318
    new-instance v0, Laccp;

    .line 319
    .line 320
    invoke-static {v9}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 321
    .line 322
    .line 323
    move-result-object v1

    .line 324
    invoke-direct {v0, v8, v1}, Laccp;-><init>(ZLwyx;)V

    .line 325
    .line 326
    .line 327
    invoke-direct {p0, v0, v10}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 328
    .line 329
    .line 330
    invoke-virtual {p0}, Llut;->n()Lorm;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    :goto_4
    return-object p0
.end method
