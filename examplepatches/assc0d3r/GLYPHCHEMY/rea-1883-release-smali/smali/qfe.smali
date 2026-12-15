.class public final Lqfe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqeo;


# static fields
.field public static final a:[J

.field public static final b:Lwsg;

.field public static final g:Lqev;


# instance fields
.field public c:Landroid/util/SparseArray;

.field public d:Landroid/util/SparseArray;

.field public final e:Landroid/util/SparseArray;

.field public f:Lqej;

.field private final h:Landroid/util/SparseArray;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lqfe;->g:Lqev;

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    new-array v0, v0, [J

    .line 11
    .line 12
    const-wide/16 v1, 0x0

    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    aput-wide v1, v0, v3

    .line 16
    .line 17
    sput-object v0, Lqfe;->a:[J

    .line 18
    .line 19
    const/16 v0, 0x2c

    .line 20
    .line 21
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lqfe;->b:Lwsg;

    .line 30
    .line 31
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqfe;->c:Landroid/util/SparseArray;

    .line 10
    .line 11
    new-instance v0, Landroid/util/SparseArray;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lqfe;->d:Landroid/util/SparseArray;

    .line 17
    .line 18
    new-instance v0, Landroid/util/SparseArray;

    .line 19
    .line 20
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lqfe;->h:Landroid/util/SparseArray;

    .line 24
    .line 25
    new-instance v0, Landroid/util/SparseArray;

    .line 26
    .line 27
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lqfe;->e:Landroid/util/SparseArray;

    .line 31
    .line 32
    return-void
.end method

.method private static final h(Landroid/util/SparseArray;)Landroid/util/SparseArray;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v1, Landroid/util/SparseArray;

    .line 4
    .line 5
    invoke-direct {v1}, Landroid/util/SparseArray;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    const/4 v4, 0x0

    .line 13
    :goto_0
    if-ge v4, v2, :cond_12

    .line 14
    .line 15
    invoke-virtual {v0, v4}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v5

    .line 19
    check-cast v5, Lqha;

    .line 20
    .line 21
    iget-object v6, v5, Lqha;->b:Ljava/util/List;

    .line 22
    .line 23
    invoke-interface {v6}, Ljava/util/Collection;->isEmpty()Z

    .line 24
    .line 25
    .line 26
    move-result v7

    .line 27
    if-nez v7, :cond_11

    .line 28
    .line 29
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 30
    .line 31
    .line 32
    move-result-object v7

    .line 33
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 34
    .line 35
    .line 36
    move-result v8

    .line 37
    if-eqz v8, :cond_11

    .line 38
    .line 39
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v8

    .line 43
    check-cast v8, Lqfm;

    .line 44
    .line 45
    instance-of v9, v8, Lqfk;

    .line 46
    .line 47
    if-eqz v9, :cond_10

    .line 48
    .line 49
    check-cast v8, Lqfk;

    .line 50
    .line 51
    iget-object v8, v8, Lqfk;->a:Ljava/lang/Object;

    .line 52
    .line 53
    instance-of v9, v8, [Ljava/lang/Object;

    .line 54
    .line 55
    if-eqz v9, :cond_0

    .line 56
    .line 57
    check-cast v8, [Ljava/lang/Object;

    .line 58
    .line 59
    array-length v8, v8

    .line 60
    if-nez v8, :cond_1

    .line 61
    .line 62
    goto/16 :goto_9

    .line 63
    .line 64
    :cond_0
    if-eqz v8, :cond_10

    .line 65
    .line 66
    :cond_1
    invoke-virtual {v0, v4}, Landroid/util/SparseArray;->keyAt(I)I

    .line 67
    .line 68
    .line 69
    move-result v7

    .line 70
    iget-object v8, v5, Lqha;->a:Ljava/util/List;

    .line 71
    .line 72
    invoke-static {v8}, Lzws;->bo(Ljava/util/Collection;)[J

    .line 73
    .line 74
    .line 75
    move-result-object v8

    .line 76
    iget-object v9, v5, Lqha;->c:Lqej;

    .line 77
    .line 78
    if-eqz v9, :cond_2

    .line 79
    .line 80
    invoke-virtual {v9, v8}, Lqej;->d([J)[J

    .line 81
    .line 82
    .line 83
    move-result-object v9

    .line 84
    if-eqz v9, :cond_2

    .line 85
    .line 86
    move-object v8, v9

    .line 87
    :cond_2
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 88
    .line 89
    .line 90
    move-result v9

    .line 91
    new-array v10, v9, [Lqfm;

    .line 92
    .line 93
    const/4 v11, 0x0

    .line 94
    :goto_2
    if-ge v11, v9, :cond_b

    .line 95
    .line 96
    invoke-interface {v6, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v12

    .line 100
    check-cast v12, Lqfm;

    .line 101
    .line 102
    if-eqz v12, :cond_9

    .line 103
    .line 104
    iget-object v14, v5, Lqha;->c:Lqej;

    .line 105
    .line 106
    if-eqz v14, :cond_a

    .line 107
    .line 108
    iget-object v15, v14, Lqej;->d:Ljava/lang/Object;

    .line 109
    .line 110
    move-object v3, v15

    .line 111
    check-cast v3, Ljava/util/HashMap;

    .line 112
    .line 113
    invoke-virtual {v3, v12}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    instance-of v13, v3, Lqfm;

    .line 118
    .line 119
    if-eqz v13, :cond_3

    .line 120
    .line 121
    move-object v13, v3

    .line 122
    check-cast v13, Lqfm;

    .line 123
    .line 124
    goto :goto_3

    .line 125
    :cond_3
    const/4 v13, 0x0

    .line 126
    :goto_3
    if-eqz v13, :cond_4

    .line 127
    .line 128
    move-object v12, v13

    .line 129
    goto :goto_5

    .line 130
    :cond_4
    instance-of v3, v12, Lqfk;

    .line 131
    .line 132
    if-eqz v3, :cond_5

    .line 133
    .line 134
    check-cast v12, Lqfk;

    .line 135
    .line 136
    iget-object v3, v12, Lqfk;->a:Ljava/lang/Object;

    .line 137
    .line 138
    instance-of v13, v3, [Ljava/lang/Object;

    .line 139
    .line 140
    if-eqz v13, :cond_7

    .line 141
    .line 142
    check-cast v3, [Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 143
    .line 144
    invoke-virtual {v14, v3}, Lqej;->e([Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)[Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 145
    .line 146
    .line 147
    move-result-object v13

    .line 148
    if-eq v13, v3, :cond_7

    .line 149
    .line 150
    new-instance v3, Lqfk;

    .line 151
    .line 152
    invoke-direct {v3, v13}, Lqfk;-><init>(Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    move-object v12, v3

    .line 156
    goto :goto_4

    .line 157
    :cond_5
    instance-of v3, v12, Lqfl;

    .line 158
    .line 159
    if-eqz v3, :cond_6

    .line 160
    .line 161
    check-cast v12, Lqfl;

    .line 162
    .line 163
    iget-object v3, v12, Lqfl;->b:[J

    .line 164
    .line 165
    invoke-virtual {v14, v3}, Lqej;->d([J)[J

    .line 166
    .line 167
    .line 168
    move-result-object v13

    .line 169
    if-eq v13, v3, :cond_7

    .line 170
    .line 171
    iget-object v3, v12, Lqfl;->a:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 172
    .line 173
    new-instance v12, Lqfl;

    .line 174
    .line 175
    invoke-direct {v12, v3, v13}, Lqfl;-><init>(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;[J)V

    .line 176
    .line 177
    .line 178
    goto :goto_4

    .line 179
    :cond_6
    instance-of v3, v12, Lqfj;

    .line 180
    .line 181
    if-eqz v3, :cond_8

    .line 182
    .line 183
    :cond_7
    :goto_4
    invoke-interface {v15, v12, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    goto :goto_5

    .line 187
    :cond_8
    new-instance v0, Lacti;

    .line 188
    .line 189
    invoke-direct {v0}, Lacti;-><init>()V

    .line 190
    .line 191
    .line 192
    throw v0

    .line 193
    :cond_9
    const/4 v12, 0x0

    .line 194
    :cond_a
    :goto_5
    aput-object v12, v10, v11

    .line 195
    .line 196
    add-int/lit8 v11, v11, 0x1

    .line 197
    .line 198
    goto :goto_2

    .line 199
    :cond_b
    sget-object v3, Lqgd;->a:Lxhg;

    .line 200
    .line 201
    if-nez v8, :cond_c

    .line 202
    .line 203
    const-string v3, "states"

    .line 204
    .line 205
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    :cond_c
    array-length v3, v8

    .line 209
    const-wide/16 v5, 0x0

    .line 210
    .line 211
    const/4 v11, 0x0

    .line 212
    :goto_6
    if-ge v11, v3, :cond_d

    .line 213
    .line 214
    aget-wide v12, v8, v11

    .line 215
    .line 216
    or-long/2addr v5, v12

    .line 217
    add-int/lit8 v11, v11, 0x1

    .line 218
    .line 219
    goto :goto_6

    .line 220
    :cond_d
    const/4 v3, 0x0

    .line 221
    :goto_7
    if-ge v3, v9, :cond_f

    .line 222
    .line 223
    aget-object v11, v10, v3

    .line 224
    .line 225
    instance-of v12, v11, Lqfl;

    .line 226
    .line 227
    if-eqz v12, :cond_e

    .line 228
    .line 229
    check-cast v11, Lqfl;

    .line 230
    .line 231
    iget-object v11, v11, Lqfl;->b:[J

    .line 232
    .line 233
    array-length v12, v11

    .line 234
    const/4 v13, 0x0

    .line 235
    :goto_8
    if-ge v13, v12, :cond_e

    .line 236
    .line 237
    aget-wide v14, v11, v13

    .line 238
    .line 239
    or-long/2addr v5, v14

    .line 240
    add-int/lit8 v13, v13, 0x1

    .line 241
    .line 242
    goto :goto_8

    .line 243
    :cond_e
    add-int/lit8 v3, v3, 0x1

    .line 244
    .line 245
    goto :goto_7

    .line 246
    :cond_f
    new-instance v3, Lqhc;

    .line 247
    .line 248
    invoke-direct {v3, v8, v10, v5, v6}, Lqhc;-><init>([J[Lqfm;J)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v1, v7, v3}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    goto :goto_a

    .line 255
    :cond_10
    :goto_9
    goto/16 :goto_1

    .line 256
    .line 257
    :cond_11
    :goto_a
    add-int/lit8 v4, v4, 0x1

    .line 258
    .line 259
    goto/16 :goto_0

    .line 260
    .line 261
    :cond_12
    return-object v1
.end method


# virtual methods
.method public final a()Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;
    .locals 2

    .line 1
    iget-object v0, p0, Lqfe;->e:Landroid/util/SparseArray;

    .line 2
    .line 3
    iget-object p0, p0, Lqfe;->h:Landroid/util/SparseArray;

    .line 4
    .line 5
    new-instance v1, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 6
    .line 7
    invoke-static {p0}, Lqfe;->h(Landroid/util/SparseArray;)Landroid/util/SparseArray;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {v0}, Lqfe;->h(Landroid/util/SparseArray;)Landroid/util/SparseArray;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-direct {v1, p0, v0}, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;-><init>(Landroid/util/SparseArray;Landroid/util/SparseArray;)V

    .line 16
    .line 17
    .line 18
    return-object v1
.end method

.method public final b(I)Lqha;
    .locals 3

    .line 1
    iget-object v0, p0, Lqfe;->h:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lqha;

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    new-instance v1, Lqha;

    .line 12
    .line 13
    new-instance v2, Lqfd;

    .line 14
    .line 15
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-direct {v1, v2}, Lqha;-><init>(Lqgz;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lqfe;->f:Lqej;

    .line 22
    .line 23
    iput-object p0, v1, Lqha;->c:Lqej;

    .line 24
    .line 25
    invoke-virtual {v0, p1, v1}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-object v1
.end method

.method public final c(Lqej;)V
    .locals 5

    .line 1
    iput-object p1, p0, Lqfe;->f:Lqej;

    .line 2
    .line 3
    iget-object v0, p0, Lqfe;->h:Landroid/util/SparseArray;

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    move v3, v2

    .line 11
    :goto_0
    if-ge v3, v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    check-cast v4, Lqha;

    .line 18
    .line 19
    iput-object p1, v4, Lqha;->c:Lqej;

    .line 20
    .line 21
    add-int/lit8 v3, v3, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object p0, p0, Lqfe;->e:Landroid/util/SparseArray;

    .line 25
    .line 26
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    :goto_1
    if-ge v2, v0, :cond_1

    .line 31
    .line 32
    invoke-virtual {p0, v2}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Lqha;

    .line 37
    .line 38
    iput-object p1, v1, Lqha;->c:Lqej;

    .line 39
    .line 40
    add-int/lit8 v2, v2, 0x1

    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_1
    return-void
.end method

.method public final bridge synthetic d()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final varargs e(ILcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;[J)V
    .locals 3

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    const-string v0, "states"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-eqz p2, :cond_1

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lqfe;->b(I)Lqha;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    array-length p1, p3

    .line 15
    const/4 v0, 0x0

    .line 16
    :goto_0
    if-ge v0, p1, :cond_1

    .line 17
    .line 18
    aget-wide v1, p3, v0

    .line 19
    .line 20
    invoke-virtual {p0, v1, v2, p2}, Lqha;->a(JLjava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    add-int/lit8 v0, v0, 0x1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    return-void
.end method

.method public final f(I)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    .locals 5

    .line 1
    const v0, 0x7f0b0fcd

    .line 2
    .line 3
    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    sget-object p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->c:Lacth;

    .line 7
    .line 8
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 13
    .line 14
    goto :goto_1

    .line 15
    :cond_0
    iget-object p0, p0, Lqfe;->c:Landroid/util/SparseArray;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 22
    .line 23
    if-nez p0, :cond_2

    .line 24
    .line 25
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const/16 v1, 0x22f

    .line 32
    .line 33
    const-string v2, "KeyMappingDef.kt"

    .line 34
    .line 35
    const-string v3, "com/google/android/libraries/inputmethod/metadata/KeyMappingDef$Builder"

    .line 36
    .line 37
    const-string v4, "findSoftKeyDef"

    .line 38
    .line 39
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    sget-object v1, Lslj;->a:Ljava/util/Map;

    .line 46
    .line 47
    if-nez p1, :cond_1

    .line 48
    .line 49
    const-string v1, "0"

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    invoke-static {p1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    const-string v2, "#0x"

    .line 61
    .line 62
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    :goto_0
    const-string v2, "SoftKeyDef 0x%x (%s) has not been defined."

    .line 67
    .line 68
    invoke-interface {v0, v2, p1, v1}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    :cond_2
    :goto_1
    return-object p0
.end method

.method public final g()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lqfe;->c(Lqej;)V

    .line 3
    .line 4
    .line 5
    iget-object v0, p0, Lqfe;->h:Landroid/util/SparseArray;

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/util/SparseArray;->clear()V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lqfe;->e:Landroid/util/SparseArray;

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/util/SparseArray;->clear()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final bridge synthetic t(Ltux;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
