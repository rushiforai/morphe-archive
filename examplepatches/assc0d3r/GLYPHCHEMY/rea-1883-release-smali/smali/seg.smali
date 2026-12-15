.class public final Lseg;
.super Lojv;
.source "PG"

# interfaces
.implements Lseb;


# static fields
.field public static final a:Ljava/util/Map;

.field public static final b:Ljava/util/Map;

.field public static final g:Lqev;

.field private static final h:Lxhg;


# instance fields
.field public final c:Lseu;

.field public d:Lpfx;

.field public final e:Lsev;

.field public f:Z

.field private final i:Lqhw;

.field private j:Ljava/lang/String;

.field private final k:Lpgl;

.field private final l:Lsef;

.field private final m:Lojl;


# direct methods
.method static constructor <clinit>()V
    .locals 3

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
    sput-object v0, Lseg;->g:Lqev;

    .line 8
    .line 9
    const-string v0, "com/google/android/libraries/inputmethod/undo/UndoExtension"

    .line 10
    .line 11
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lseg;->h:Lxhg;

    .line 16
    .line 17
    sget-object v0, Lpga;->b:Lpga;

    .line 18
    .line 19
    new-instance v1, Lactk;

    .line 20
    .line 21
    const-string v2, "undo_sub_reason"

    .line 22
    .line 23
    invoke-direct {v1, v2, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    invoke-static {v1}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sput-object v0, Lseg;->a:Ljava/util/Map;

    .line 31
    .line 32
    sget-object v0, Lpga;->a:Lpga;

    .line 33
    .line 34
    new-instance v1, Lactk;

    .line 35
    .line 36
    invoke-direct {v1, v2, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    invoke-static {v1}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    sput-object v0, Lseg;->b:Ljava/util/Map;

    .line 44
    .line 45
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "metrics"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Lojv;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lseg;->i:Lqhw;

    .line 12
    .line 13
    new-instance p1, Lseu;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-direct {p1, v0}, Lseu;-><init>([B)V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lseg;->c:Lseu;

    .line 20
    .line 21
    new-instance p1, Lsev;

    .line 22
    .line 23
    new-instance v0, Lkmn;

    .line 24
    .line 25
    const/4 v1, 0x3

    .line 26
    invoke-direct {v0, p0, v1}, Lkmn;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-direct {p1, v0}, Lsev;-><init>(Lacxw;)V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Lseg;->e:Lsev;

    .line 33
    .line 34
    new-instance p1, Lsee;

    .line 35
    .line 36
    invoke-direct {p1, p0}, Lsee;-><init>(Lseg;)V

    .line 37
    .line 38
    .line 39
    iput-object p1, p0, Lseg;->k:Lpgl;

    .line 40
    .line 41
    new-instance p1, Lsef;

    .line 42
    .line 43
    invoke-direct {p1, p0}, Lsef;-><init>(Lseg;)V

    .line 44
    .line 45
    .line 46
    iput-object p1, p0, Lseg;->l:Lsef;

    .line 47
    .line 48
    new-instance p1, Lifz;

    .line 49
    .line 50
    const/4 v0, 0x6

    .line 51
    invoke-direct {p1, p0, v0}, Lifz;-><init>(Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    iput-object p1, p0, Lseg;->m:Lojl;

    .line 55
    .line 56
    return-void
.end method

.method public static final w(Loki;Ljava/util/Map;)Lpfg;
    .locals 4

    .line 1
    sget-object v0, Lpgb;->h:Lpgb;

    .line 2
    .line 3
    new-instance v1, Lwza;

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 7
    .line 8
    .line 9
    const-string v2, "model_interface"

    .line 10
    .line 11
    const-class v3, Lseb;

    .line 12
    .line 13
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_0

    .line 29
    .line 30
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Ljava/util/Map$Entry;

    .line 35
    .line 36
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Ljava/lang/String;

    .line 41
    .line 42
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-virtual {v1, v3, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    invoke-static {v0, v1}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-virtual {p0, p1}, Loki;->w(Lpgc;)Lpfg;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    const-string p1, "getAppInputConnectionOperator(...)"

    .line 59
    .line 60
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    return-object p0
.end method

.method private final x(Landroid/view/inputmethod/EditorInfo;)V
    .locals 3

    .line 1
    invoke-static {p1}, Lodi;->i(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lseg;->j:Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {v1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_1

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    iput-object v1, p0, Lseg;->d:Lpfx;

    .line 15
    .line 16
    iget-object v1, p0, Lseg;->c:Lseu;

    .line 17
    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    const-string v2, "editorInfo"

    .line 21
    .line 22
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    invoke-virtual {v1}, Lseu;->a()Lsei;

    .line 26
    .line 27
    .line 28
    iput-object p1, v1, Lseu;->e:Landroid/view/inputmethod/EditorInfo;

    .line 29
    .line 30
    sget-object p1, Lsei;->a:Lsei;

    .line 31
    .line 32
    invoke-static {p1}, Lqev;->P(Lsei;)V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Lseg;->j:Ljava/lang/String;

    .line 36
    .line 37
    :cond_1
    return-void
.end method


# virtual methods
.method protected final c()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->hp()V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lseg;->l:Lsef;

    .line 11
    .line 12
    invoke-virtual {v0}, Lpmi;->g()V

    .line 13
    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    iput-object v0, p0, Lseg;->d:Lpfx;

    .line 17
    .line 18
    iget-object p0, p0, Lseg;->c:Lseu;

    .line 19
    .line 20
    invoke-virtual {p0}, Lseu;->a()Lsei;

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final e(Lpfg;Ljava/util/List;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "Needs 2+ contents but got "

    .line 6
    .line 7
    const-string v3, "UndoExtension.applyContents$java_com_google_android_libraries_inputmethod_undo_undo"

    .line 8
    .line 9
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "UndoExtension.kt"

    .line 13
    .line 14
    const-string v4, "<this>"

    .line 15
    .line 16
    :try_start_0
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const-string v4, "sequence"

    .line 20
    .line 21
    move-object/from16 v5, p2

    .line 22
    .line 23
    invoke-static {v5, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    const/4 v6, 0x2

    .line 31
    if-ge v4, v6, :cond_0

    .line 32
    .line 33
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    new-instance v1, Ljava/lang/StringBuilder;

    .line 38
    .line 39
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sget-object v1, Lseg;->h:Lxhg;

    .line 50
    .line 51
    sget-object v2, Lood;->a:Lood;

    .line 52
    .line 53
    invoke-virtual {v1, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    const-string v2, "com/google/android/libraries/inputmethod/undo/UndoExtension"

    .line 58
    .line 59
    const-string v4, "applyContents"

    .line 60
    .line 61
    const/16 v5, 0x14e

    .line 62
    .line 63
    invoke-interface {v1, v2, v4, v5, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    check-cast v1, Lxhd;

    .line 68
    .line 69
    const-string v2, "%s"

    .line 70
    .line 71
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    goto/16 :goto_7

    .line 75
    .line 76
    :cond_0
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 77
    .line 78
    .line 79
    invoke-interface {v1}, Lpfg;->n()V

    .line 80
    .line 81
    .line 82
    invoke-interface {v1}, Lpfg;->b()V

    .line 83
    .line 84
    .line 85
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    const/4 v4, 0x0

    .line 94
    if-eqz v3, :cond_d

    .line 95
    .line 96
    new-instance v3, Ljava/util/ArrayList;

    .line 97
    .line 98
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 99
    .line 100
    .line 101
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v5

    .line 105
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 106
    .line 107
    .line 108
    move-result v6

    .line 109
    if-eqz v6, :cond_d

    .line 110
    .line 111
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v6

    .line 115
    move-object v7, v6

    .line 116
    check-cast v7, Lsdz;

    .line 117
    .line 118
    check-cast v5, Lsdz;

    .line 119
    .line 120
    invoke-virtual {v5, v7}, Lsdz;->e(Lsdz;)Z

    .line 121
    .line 122
    .line 123
    move-result v8

    .line 124
    const/4 v9, 0x1

    .line 125
    if-eqz v8, :cond_1

    .line 126
    .line 127
    invoke-virtual {v7}, Lsdz;->a()I

    .line 128
    .line 129
    .line 130
    move-result v8

    .line 131
    invoke-virtual {v7}, Lsdz;->a()I

    .line 132
    .line 133
    .line 134
    move-result v10

    .line 135
    invoke-interface {v1, v8, v10}, Lpfg;->F(II)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v5}, Lsdz;->a()I

    .line 139
    .line 140
    .line 141
    invoke-virtual {v7}, Lsdz;->a()I

    .line 142
    .line 143
    .line 144
    iget-object v5, v0, Lseg;->i:Lqhw;

    .line 145
    .line 146
    sget-object v7, Lsez;->e:Lsez;

    .line 147
    .line 148
    new-array v8, v9, [Ljava/lang/Object;

    .line 149
    .line 150
    sget-object v9, Lxwh;->b:Lxwh;

    .line 151
    .line 152
    aput-object v9, v8, v4

    .line 153
    .line 154
    invoke-interface {v5, v7, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    goto/16 :goto_6

    .line 158
    .line 159
    :cond_1
    invoke-virtual {v5, v7}, Lsdz;->d(Lsdz;)Lactk;

    .line 160
    .line 161
    .line 162
    move-result-object v8

    .line 163
    const-string v10, "convertTo"

    .line 164
    .line 165
    invoke-static {v7, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v5, v7}, Lsdz;->f(Lsdz;)Z

    .line 169
    .line 170
    .line 171
    move-result v10

    .line 172
    const v11, 0x7fffffff

    .line 173
    .line 174
    .line 175
    if-eqz v10, :cond_2

    .line 176
    .line 177
    new-instance v10, Lactk;

    .line 178
    .line 179
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 180
    .line 181
    .line 182
    move-result-object v12

    .line 183
    invoke-direct {v10, v12, v12}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    goto/16 :goto_4

    .line 187
    .line 188
    :cond_2
    iget-boolean v10, v5, Lsdz;->f:Z

    .line 189
    .line 190
    if-nez v10, :cond_3

    .line 191
    .line 192
    iget-boolean v10, v7, Lsdz;->f:Z

    .line 193
    .line 194
    if-nez v10, :cond_6

    .line 195
    .line 196
    iget-object v10, v5, Lsdz;->h:Lsec;

    .line 197
    .line 198
    iget-object v12, v7, Lsdz;->h:Lsec;

    .line 199
    .line 200
    invoke-static {v10, v12}, Lnrp;->aw(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)I

    .line 201
    .line 202
    .line 203
    move-result v13

    .line 204
    new-instance v14, Lactk;

    .line 205
    .line 206
    invoke-virtual {v10}, Lsec;->a()I

    .line 207
    .line 208
    .line 209
    move-result v10

    .line 210
    sub-int/2addr v10, v13

    .line 211
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 212
    .line 213
    .line 214
    move-result-object v10

    .line 215
    invoke-virtual {v12}, Lsec;->a()I

    .line 216
    .line 217
    .line 218
    move-result v12

    .line 219
    sub-int/2addr v12, v13

    .line 220
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 221
    .line 222
    .line 223
    move-result-object v12

    .line 224
    invoke-direct {v14, v10, v12}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    goto/16 :goto_3

    .line 228
    .line 229
    :cond_3
    iget-boolean v10, v7, Lsdz;->f:Z

    .line 230
    .line 231
    if-nez v10, :cond_4

    .line 232
    .line 233
    new-instance v10, Lactk;

    .line 234
    .line 235
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 236
    .line 237
    .line 238
    move-result-object v12

    .line 239
    iget-object v13, v7, Lsdz;->h:Lsec;

    .line 240
    .line 241
    invoke-virtual {v13}, Lsec;->a()I

    .line 242
    .line 243
    .line 244
    move-result v13

    .line 245
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 246
    .line 247
    .line 248
    move-result-object v13

    .line 249
    invoke-direct {v10, v12, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 250
    .line 251
    .line 252
    goto/16 :goto_4

    .line 253
    .line 254
    :cond_4
    iget-object v10, v5, Lsdz;->h:Lsec;

    .line 255
    .line 256
    invoke-virtual {v10}, Lsec;->a()I

    .line 257
    .line 258
    .line 259
    move-result v13

    .line 260
    sget-object v14, Lseh;->d:Lomh;

    .line 261
    .line 262
    invoke-interface {v14}, Lomh;->g()Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v15

    .line 266
    check-cast v15, Ljava/lang/Number;

    .line 267
    .line 268
    invoke-virtual {v15}, Ljava/lang/Number;->longValue()J

    .line 269
    .line 270
    .line 271
    move-result-wide v11

    .line 272
    long-to-int v11, v11

    .line 273
    if-lt v13, v11, :cond_6

    .line 274
    .line 275
    invoke-interface {v14}, Lomh;->g()Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v11

    .line 279
    check-cast v11, Ljava/lang/Number;

    .line 280
    .line 281
    invoke-virtual {v11}, Ljava/lang/Number;->longValue()J

    .line 282
    .line 283
    .line 284
    move-result-wide v11

    .line 285
    long-to-int v11, v11

    .line 286
    invoke-static {v10, v11}, Lsdz;->h(Ljava/lang/CharSequence;I)Ljava/lang/CharSequence;

    .line 287
    .line 288
    .line 289
    move-result-object v11

    .line 290
    if-eqz v11, :cond_5

    .line 291
    .line 292
    iget-object v12, v7, Lsdz;->h:Lsec;

    .line 293
    .line 294
    invoke-virtual {v11}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 295
    .line 296
    .line 297
    move-result-object v13

    .line 298
    invoke-static {v12, v13}, Lacyo;->aB(Ljava/lang/CharSequence;Ljava/lang/String;)I

    .line 299
    .line 300
    .line 301
    move-result v12

    .line 302
    goto :goto_1

    .line 303
    :cond_5
    const/4 v12, -0x1

    .line 304
    :goto_1
    if-ltz v12, :cond_6

    .line 305
    .line 306
    invoke-virtual {v10}, Lsec;->a()I

    .line 307
    .line 308
    .line 309
    move-result v13

    .line 310
    invoke-static {v11}, Lacyo;->c(Ljava/lang/Object;)V

    .line 311
    .line 312
    .line 313
    invoke-interface {v11}, Ljava/lang/CharSequence;->length()I

    .line 314
    .line 315
    .line 316
    move-result v14

    .line 317
    sub-int/2addr v13, v14

    .line 318
    invoke-static {v10, v13}, Lacyo;->az(Ljava/lang/CharSequence;I)Ljava/lang/CharSequence;

    .line 319
    .line 320
    .line 321
    move-result-object v13

    .line 322
    iget-object v14, v7, Lsdz;->h:Lsec;

    .line 323
    .line 324
    invoke-static {v14, v12}, Lacyo;->az(Ljava/lang/CharSequence;I)Ljava/lang/CharSequence;

    .line 325
    .line 326
    .line 327
    move-result-object v14

    .line 328
    invoke-static {v13, v14}, Lnrp;->aw(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)I

    .line 329
    .line 330
    .line 331
    move-result v13

    .line 332
    new-instance v14, Lactk;

    .line 333
    .line 334
    invoke-virtual {v10}, Lsec;->a()I

    .line 335
    .line 336
    .line 337
    move-result v10

    .line 338
    sub-int/2addr v10, v13

    .line 339
    invoke-interface {v11}, Ljava/lang/CharSequence;->length()I

    .line 340
    .line 341
    .line 342
    move-result v11

    .line 343
    sub-int/2addr v10, v11

    .line 344
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 345
    .line 346
    .line 347
    move-result-object v10

    .line 348
    sub-int/2addr v12, v13

    .line 349
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 350
    .line 351
    .line 352
    move-result-object v11

    .line 353
    invoke-direct {v14, v10, v11}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 354
    .line 355
    .line 356
    goto :goto_3

    .line 357
    :cond_6
    iget-boolean v10, v7, Lsdz;->f:Z

    .line 358
    .line 359
    const/4 v11, 0x0

    .line 360
    if-eqz v10, :cond_8

    .line 361
    .line 362
    iget-object v10, v7, Lsdz;->h:Lsec;

    .line 363
    .line 364
    invoke-virtual {v10}, Lsec;->a()I

    .line 365
    .line 366
    .line 367
    move-result v12

    .line 368
    sget-object v13, Lseh;->d:Lomh;

    .line 369
    .line 370
    invoke-interface {v13}, Lomh;->g()Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object v14

    .line 374
    check-cast v14, Ljava/lang/Number;

    .line 375
    .line 376
    invoke-virtual {v14}, Ljava/lang/Number;->longValue()J

    .line 377
    .line 378
    .line 379
    move-result-wide v14

    .line 380
    long-to-int v14, v14

    .line 381
    if-lt v12, v14, :cond_8

    .line 382
    .line 383
    invoke-interface {v13}, Lomh;->g()Ljava/lang/Object;

    .line 384
    .line 385
    .line 386
    move-result-object v12

    .line 387
    check-cast v12, Ljava/lang/Number;

    .line 388
    .line 389
    invoke-virtual {v12}, Ljava/lang/Number;->longValue()J

    .line 390
    .line 391
    .line 392
    move-result-wide v12

    .line 393
    long-to-int v12, v12

    .line 394
    invoke-static {v10, v12}, Lsdz;->h(Ljava/lang/CharSequence;I)Ljava/lang/CharSequence;

    .line 395
    .line 396
    .line 397
    move-result-object v12

    .line 398
    if-eqz v12, :cond_7

    .line 399
    .line 400
    iget-object v13, v5, Lsdz;->h:Lsec;

    .line 401
    .line 402
    invoke-virtual {v12}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object v14

    .line 406
    invoke-static {v13, v14}, Lacyo;->aB(Ljava/lang/CharSequence;Ljava/lang/String;)I

    .line 407
    .line 408
    .line 409
    move-result v13

    .line 410
    goto :goto_2

    .line 411
    :cond_7
    const/4 v13, -0x1

    .line 412
    :goto_2
    if-ltz v13, :cond_8

    .line 413
    .line 414
    invoke-virtual {v10}, Lsec;->a()I

    .line 415
    .line 416
    .line 417
    move-result v11

    .line 418
    invoke-static {v12}, Lacyo;->c(Ljava/lang/Object;)V

    .line 419
    .line 420
    .line 421
    invoke-interface {v12}, Ljava/lang/CharSequence;->length()I

    .line 422
    .line 423
    .line 424
    move-result v14

    .line 425
    sub-int/2addr v11, v14

    .line 426
    invoke-static {v10, v11}, Lacyo;->az(Ljava/lang/CharSequence;I)Ljava/lang/CharSequence;

    .line 427
    .line 428
    .line 429
    move-result-object v11

    .line 430
    iget-object v14, v5, Lsdz;->h:Lsec;

    .line 431
    .line 432
    invoke-static {v14, v13}, Lacyo;->az(Ljava/lang/CharSequence;I)Ljava/lang/CharSequence;

    .line 433
    .line 434
    .line 435
    move-result-object v14

    .line 436
    invoke-static {v11, v14}, Lnrp;->aw(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)I

    .line 437
    .line 438
    .line 439
    move-result v11

    .line 440
    new-instance v14, Lactk;

    .line 441
    .line 442
    sub-int/2addr v13, v11

    .line 443
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 444
    .line 445
    .line 446
    move-result-object v13

    .line 447
    invoke-virtual {v10}, Lsec;->a()I

    .line 448
    .line 449
    .line 450
    move-result v10

    .line 451
    sub-int/2addr v10, v11

    .line 452
    invoke-interface {v12}, Ljava/lang/CharSequence;->length()I

    .line 453
    .line 454
    .line 455
    move-result v11

    .line 456
    sub-int/2addr v10, v11

    .line 457
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 458
    .line 459
    .line 460
    move-result-object v10

    .line 461
    invoke-direct {v14, v13, v10}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 462
    .line 463
    .line 464
    :goto_3
    move-object v10, v14

    .line 465
    goto :goto_4

    .line 466
    :cond_8
    move-object v10, v11

    .line 467
    :goto_4
    if-eqz v8, :cond_9

    .line 468
    .line 469
    if-eqz v10, :cond_9

    .line 470
    .line 471
    iget-object v11, v8, Lactk;->a:Ljava/lang/Object;

    .line 472
    .line 473
    check-cast v11, Ljava/lang/Number;

    .line 474
    .line 475
    invoke-virtual {v11}, Ljava/lang/Number;->intValue()I

    .line 476
    .line 477
    .line 478
    move-result v11

    .line 479
    iget-object v8, v8, Lactk;->b:Ljava/lang/Object;

    .line 480
    .line 481
    check-cast v8, Ljava/lang/Number;

    .line 482
    .line 483
    invoke-virtual {v8}, Ljava/lang/Number;->intValue()I

    .line 484
    .line 485
    .line 486
    move-result v8

    .line 487
    iget-object v12, v10, Lactk;->a:Ljava/lang/Object;

    .line 488
    .line 489
    check-cast v12, Ljava/lang/Number;

    .line 490
    .line 491
    invoke-virtual {v12}, Ljava/lang/Number;->intValue()I

    .line 492
    .line 493
    .line 494
    move-result v12

    .line 495
    iget-object v10, v10, Lactk;->b:Ljava/lang/Object;

    .line 496
    .line 497
    check-cast v10, Ljava/lang/Number;

    .line 498
    .line 499
    invoke-virtual {v10}, Ljava/lang/Number;->intValue()I

    .line 500
    .line 501
    .line 502
    move-result v10

    .line 503
    invoke-virtual {v5}, Lsdz;->a()I

    .line 504
    .line 505
    .line 506
    move-result v13

    .line 507
    invoke-virtual {v5}, Lsdz;->a()I

    .line 508
    .line 509
    .line 510
    move-result v14

    .line 511
    invoke-interface {v1, v13, v14}, Lpfg;->F(II)V

    .line 512
    .line 513
    .line 514
    invoke-virtual {v7, v8, v10}, Lsdz;->c(II)Ljava/lang/String;

    .line 515
    .line 516
    .line 517
    move-result-object v8

    .line 518
    invoke-interface {v1, v11, v12, v8}, Lpfg;->i(IILjava/lang/CharSequence;)Z

    .line 519
    .line 520
    .line 521
    invoke-virtual {v7}, Lsdz;->a()I

    .line 522
    .line 523
    .line 524
    move-result v8

    .line 525
    invoke-virtual {v7}, Lsdz;->a()I

    .line 526
    .line 527
    .line 528
    move-result v7

    .line 529
    invoke-interface {v1, v8, v7}, Lpfg;->F(II)V

    .line 530
    .line 531
    .line 532
    invoke-virtual {v5}, Lsdz;->a()I

    .line 533
    .line 534
    .line 535
    iget-object v5, v0, Lseg;->i:Lqhw;

    .line 536
    .line 537
    sget-object v7, Lsez;->e:Lsez;

    .line 538
    .line 539
    new-array v8, v9, [Ljava/lang/Object;

    .line 540
    .line 541
    sget-object v9, Lxwh;->c:Lxwh;

    .line 542
    .line 543
    aput-object v9, v8, v4

    .line 544
    .line 545
    invoke-interface {v5, v7, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 546
    .line 547
    .line 548
    goto :goto_6

    .line 549
    :cond_9
    iget-object v5, v0, Lseg;->i:Lqhw;

    .line 550
    .line 551
    sget-object v11, Lsez;->f:Lsez;

    .line 552
    .line 553
    new-instance v12, Lacvd;

    .line 554
    .line 555
    const/16 v13, 0xa

    .line 556
    .line 557
    invoke-direct {v12, v13}, Lacvd;-><init>(I)V

    .line 558
    .line 559
    .line 560
    if-nez v8, :cond_a

    .line 561
    .line 562
    sget-object v8, Lxwi;->b:Lxwi;

    .line 563
    .line 564
    invoke-interface {v12, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 565
    .line 566
    .line 567
    :cond_a
    if-nez v10, :cond_b

    .line 568
    .line 569
    sget-object v8, Lxwi;->c:Lxwi;

    .line 570
    .line 571
    invoke-interface {v12, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 572
    .line 573
    .line 574
    :cond_b
    invoke-virtual {v12}, Lacvd;->f()Ljava/util/List;

    .line 575
    .line 576
    .line 577
    move-result-object v8

    .line 578
    new-array v10, v9, [Ljava/lang/Object;

    .line 579
    .line 580
    aput-object v8, v10, v4

    .line 581
    .line 582
    invoke-interface {v5, v11, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 583
    .line 584
    .line 585
    invoke-virtual {v7}, Lsdz;->a()I

    .line 586
    .line 587
    .line 588
    move-result v8

    .line 589
    invoke-virtual {v7}, Lsdz;->a()I

    .line 590
    .line 591
    .line 592
    move-result v10

    .line 593
    invoke-interface {v1, v8, v10}, Lpfg;->F(II)V

    .line 594
    .line 595
    .line 596
    iget-boolean v8, v7, Lsdz;->f:Z

    .line 597
    .line 598
    if-eqz v8, :cond_c

    .line 599
    .line 600
    iget-object v8, v7, Lsdz;->h:Lsec;

    .line 601
    .line 602
    invoke-virtual {v8}, Lsec;->a()I

    .line 603
    .line 604
    .line 605
    move-result v11

    .line 606
    goto :goto_5

    .line 607
    :cond_c
    const v11, 0x7fffffff

    .line 608
    .line 609
    .line 610
    :goto_5
    invoke-virtual {v7}, Lsdz;->b()I

    .line 611
    .line 612
    .line 613
    move-result v8

    .line 614
    iget-object v10, v7, Lsdz;->c:Ljava/lang/String;

    .line 615
    .line 616
    invoke-interface {v1, v8, v11, v10}, Lpfg;->i(IILjava/lang/CharSequence;)Z

    .line 617
    .line 618
    .line 619
    invoke-virtual {v7}, Lsdz;->b()I

    .line 620
    .line 621
    .line 622
    sget-object v8, Lsez;->e:Lsez;

    .line 623
    .line 624
    new-array v9, v9, [Ljava/lang/Object;

    .line 625
    .line 626
    sget-object v10, Lxwh;->d:Lxwh;

    .line 627
    .line 628
    aput-object v10, v9, v4

    .line 629
    .line 630
    invoke-interface {v5, v8, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 631
    .line 632
    .line 633
    invoke-virtual {v7}, Lsdz;->a()I

    .line 634
    .line 635
    .line 636
    move-result v5

    .line 637
    invoke-virtual {v7}, Lsdz;->a()I

    .line 638
    .line 639
    .line 640
    move-result v7

    .line 641
    invoke-interface {v1, v5, v7}, Lpfg;->F(II)V

    .line 642
    .line 643
    .line 644
    :goto_6
    sget-object v5, Lactx;->a:Lactx;

    .line 645
    .line 646
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 647
    .line 648
    .line 649
    move-object v5, v6

    .line 650
    goto/16 :goto_0

    .line 651
    .line 652
    :cond_d
    invoke-interface {v1}, Lpfg;->u()V

    .line 653
    .line 654
    .line 655
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 656
    .line 657
    .line 658
    move-result-object v0

    .line 659
    new-instance v1, Lqgp;

    .line 660
    .line 661
    invoke-direct {v1}, Lqgp;-><init>()V

    .line 662
    .line 663
    .line 664
    invoke-virtual {v1, v4}, Lqgp;->c(I)V

    .line 665
    .line 666
    .line 667
    invoke-virtual {v1, v4}, Lqgp;->b(I)V

    .line 668
    .line 669
    .line 670
    const-string v2, ""

    .line 671
    .line 672
    invoke-virtual {v1, v2}, Lqgp;->d(Ljava/lang/CharSequence;)V

    .line 673
    .line 674
    .line 675
    invoke-virtual {v1}, Lqgp;->a()Lqgq;

    .line 676
    .line 677
    .line 678
    move-result-object v1

    .line 679
    const/16 v2, -0x279d

    .line 680
    .line 681
    invoke-static {v2, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 682
    .line 683
    .line 684
    move-result-object v1

    .line 685
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 686
    .line 687
    .line 688
    :goto_7
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 689
    .line 690
    .line 691
    return-void

    .line 692
    :catchall_0
    move-exception v0

    .line 693
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 694
    .line 695
    .line 696
    throw v0
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "editorInfo"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p2}, Lseg;->x(Landroid/view/inputmethod/EditorInfo;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p2, p3}, Lsff;->a(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-nez p1, :cond_1

    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iget-object p2, p0, Lseg;->m:Lojl;

    .line 27
    .line 28
    const/16 p3, 0x44c

    .line 29
    .line 30
    invoke-virtual {p1, p2, p3}, Loki;->Y(Lojl;I)V

    .line 31
    .line 32
    .line 33
    iget-object p1, p0, Lseg;->k:Lpgl;

    .line 34
    .line 35
    sget-object p2, Lnqi;->b:Lnqi;

    .line 36
    .line 37
    invoke-virtual {p1, p2}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 38
    .line 39
    .line 40
    iget-object p0, p0, Lseg;->e:Lsev;

    .line 41
    .line 42
    const-string p1, "getDeferredUiExecutor(...)"

    .line 43
    .line 44
    invoke-static {p2, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0, p2}, Lsev;->c(Ljava/util/concurrent/Executor;)V

    .line 48
    .line 49
    .line 50
    const/4 p0, 0x1

    .line 51
    :goto_0
    return p0
.end method

.method public final hp()V
    .locals 2

    .line 1
    iget-object v0, p0, Lseg;->e:Lsev;

    .line 2
    .line 3
    invoke-virtual {v0}, Lsev;->d()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lseg;->k:Lpgl;

    .line 7
    .line 8
    invoke-virtual {v0}, Lpgl;->j()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v1, p0, Lseg;->m:Lojl;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Loki;->ak(Lojl;)V

    .line 18
    .line 19
    .line 20
    invoke-super {p0}, Lojv;->hp()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method protected final if()V
    .locals 1

    .line 1
    iget-object p0, p0, Lseg;->l:Lsef;

    .line 2
    .line 3
    sget-object v0, Lnqi;->a:Lnqi;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    const-string v0, "editorInfo"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lseg;->x(Landroid/view/inputmethod/EditorInfo;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string v0, "getDelegate(...)"

    .line 16
    .line 17
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-static {p1, p2}, Lsff;->a(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    invoke-static {p0, p1}, Lsff;->b(Loki;Z)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t(Lpfx;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    new-instance v2, Lkmn;

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    invoke-direct {v2, v0, v3}, Lkmn;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    const-string v3, "UndoStack.offer"

    .line 12
    .line 13
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    :try_start_0
    iget-object v3, v1, Lpfx;->b:Lpgc;

    .line 17
    .line 18
    iget-object v4, v3, Lpgc;->i:Lpgb;

    .line 19
    .line 20
    sget-object v5, Lpgb;->h:Lpgb;

    .line 21
    .line 22
    if-ne v4, v5, :cond_0

    .line 23
    .line 24
    const-string v5, "model_interface"

    .line 25
    .line 26
    const-class v7, Ljava/lang/Class;

    .line 27
    .line 28
    invoke-virtual {v3, v5, v7}, Lpgc;->e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v5

    .line 32
    const-class v7, Lseb;

    .line 33
    .line 34
    invoke-static {v5, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v5

    .line 38
    if-eqz v5, :cond_0

    .line 39
    .line 40
    const-string v5, "undo_sub_reason"

    .line 41
    .line 42
    const-class v7, Lpga;

    .line 43
    .line 44
    invoke-virtual {v3, v5, v7}, Lpgc;->e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    check-cast v5, Lpga;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    const/4 v5, 0x0

    .line 52
    :goto_0
    sget-object v7, Lpga;->a:Lpga;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 53
    .line 54
    iget-object v8, v0, Lseg;->c:Lseu;

    .line 55
    .line 56
    const/4 v10, 0x0

    .line 57
    if-ne v5, v7, :cond_1

    .line 58
    .line 59
    :try_start_1
    invoke-virtual {v8}, Lseu;->b()Lsei;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    const/16 v17, 0x1

    .line 64
    .line 65
    goto/16 :goto_18

    .line 66
    .line 67
    :cond_1
    invoke-virtual {v8}, Lseu;->c()Lser;

    .line 68
    .line 69
    .line 70
    move-result-object v7

    .line 71
    sget-object v11, Lsdz;->i:Lqev;

    .line 72
    .line 73
    iget-object v12, v8, Lseu;->e:Landroid/view/inputmethod/EditorInfo;

    .line 74
    .line 75
    invoke-virtual {v11, v1, v12}, Lqev;->R(Lpfx;Landroid/view/inputmethod/EditorInfo;)Lsdz;

    .line 76
    .line 77
    .line 78
    move-result-object v11

    .line 79
    iget-object v12, v8, Lseu;->d:Ljava/lang/Integer;

    .line 80
    .line 81
    iget-object v13, v8, Lseu;->c:Lacul;

    .line 82
    .line 83
    iget v14, v13, Lacul;->a:I

    .line 84
    .line 85
    const/4 v15, -0x1

    .line 86
    add-int/2addr v14, v15

    .line 87
    if-eqz v12, :cond_3

    .line 88
    .line 89
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 90
    .line 91
    .line 92
    move-result v12

    .line 93
    if-ne v12, v14, :cond_3

    .line 94
    .line 95
    if-eqz v7, :cond_2

    .line 96
    .line 97
    iget-object v12, v7, Lser;->d:Lseq;

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_2
    const/4 v12, 0x0

    .line 101
    :goto_1
    sget-object v14, Lsel;->a:Lsel;

    .line 102
    .line 103
    invoke-static {v12, v14}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v12

    .line 107
    if-nez v12, :cond_4

    .line 108
    .line 109
    :cond_3
    if-eqz v7, :cond_a

    .line 110
    .line 111
    iget-object v12, v7, Lser;->b:Lsdz;

    .line 112
    .line 113
    invoke-virtual {v11, v12}, Lsdz;->g(Lsdz;)Z

    .line 114
    .line 115
    .line 116
    move-result v14

    .line 117
    if-nez v14, :cond_5

    .line 118
    .line 119
    :cond_4
    move/from16 v16, v15

    .line 120
    .line 121
    const/4 v6, 0x0

    .line 122
    const/16 v17, 0x1

    .line 123
    .line 124
    goto/16 :goto_4

    .line 125
    .line 126
    :cond_5
    iget-object v14, v11, Lsdz;->h:Lsec;

    .line 127
    .line 128
    invoke-virtual {v14}, Lsec;->a()I

    .line 129
    .line 130
    .line 131
    move-result v6

    .line 132
    move/from16 v16, v15

    .line 133
    .line 134
    iget-object v15, v12, Lsdz;->h:Lsec;

    .line 135
    .line 136
    const/16 v17, 0x1

    .line 137
    .line 138
    invoke-virtual {v15}, Lsec;->a()I

    .line 139
    .line 140
    .line 141
    move-result v9

    .line 142
    if-le v6, v9, :cond_6

    .line 143
    .line 144
    new-instance v6, Lactk;

    .line 145
    .line 146
    iget-boolean v9, v11, Lsdz;->f:Z

    .line 147
    .line 148
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 149
    .line 150
    .line 151
    move-result-object v9

    .line 152
    invoke-direct {v6, v11, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    goto :goto_3

    .line 156
    :cond_6
    invoke-virtual {v14}, Lsec;->a()I

    .line 157
    .line 158
    .line 159
    move-result v6

    .line 160
    invoke-virtual {v15}, Lsec;->a()I

    .line 161
    .line 162
    .line 163
    move-result v9

    .line 164
    if-ge v6, v9, :cond_7

    .line 165
    .line 166
    new-instance v6, Lactk;

    .line 167
    .line 168
    iget-boolean v9, v12, Lsdz;->f:Z

    .line 169
    .line 170
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 171
    .line 172
    .line 173
    move-result-object v9

    .line 174
    invoke-direct {v6, v12, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    goto :goto_3

    .line 178
    :cond_7
    new-instance v6, Lactk;

    .line 179
    .line 180
    iget-boolean v9, v11, Lsdz;->f:Z

    .line 181
    .line 182
    if-eqz v9, :cond_8

    .line 183
    .line 184
    iget-boolean v9, v12, Lsdz;->f:Z

    .line 185
    .line 186
    if-eqz v9, :cond_8

    .line 187
    .line 188
    move/from16 v9, v17

    .line 189
    .line 190
    goto :goto_2

    .line 191
    :cond_8
    move v9, v10

    .line 192
    :goto_2
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 193
    .line 194
    .line 195
    move-result-object v9

    .line 196
    invoke-direct {v6, v11, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 197
    .line 198
    .line 199
    :goto_3
    iget-object v9, v6, Lactk;->a:Ljava/lang/Object;

    .line 200
    .line 201
    check-cast v9, Lsdz;

    .line 202
    .line 203
    iget-object v6, v6, Lactk;->b:Ljava/lang/Object;

    .line 204
    .line 205
    check-cast v6, Ljava/lang/Boolean;

    .line 206
    .line 207
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 208
    .line 209
    .line 210
    move-result v6

    .line 211
    iget-object v14, v11, Lsdz;->g:Lsec;

    .line 212
    .line 213
    invoke-virtual {v14}, Lsec;->a()I

    .line 214
    .line 215
    .line 216
    move-result v14

    .line 217
    iget-object v15, v12, Lsdz;->g:Lsec;

    .line 218
    .line 219
    invoke-virtual {v15}, Lsec;->a()I

    .line 220
    .line 221
    .line 222
    move-result v15

    .line 223
    if-le v14, v15, :cond_9

    .line 224
    .line 225
    move-object v12, v11

    .line 226
    :cond_9
    new-instance v14, Ljava/lang/StringBuilder;

    .line 227
    .line 228
    invoke-direct {v14}, Ljava/lang/StringBuilder;-><init>()V

    .line 229
    .line 230
    .line 231
    iget-object v15, v12, Lsdz;->g:Lsec;

    .line 232
    .line 233
    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 234
    .line 235
    .line 236
    iget-object v9, v9, Lsdz;->h:Lsec;

    .line 237
    .line 238
    invoke-virtual {v14, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 239
    .line 240
    .line 241
    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 242
    .line 243
    .line 244
    move-result-object v9

    .line 245
    iget v14, v12, Lsdz;->d:I

    .line 246
    .line 247
    iget v12, v12, Lsdz;->e:I

    .line 248
    .line 249
    invoke-static {v9, v14, v12, v6}, Lqev;->S(Ljava/lang/String;IIZ)Lsdz;

    .line 250
    .line 251
    .line 252
    move-result-object v6

    .line 253
    goto :goto_4

    .line 254
    :cond_a
    move/from16 v16, v15

    .line 255
    .line 256
    const/16 v17, 0x1

    .line 257
    .line 258
    const/4 v6, 0x0

    .line 259
    :goto_4
    if-eqz v6, :cond_d

    .line 260
    .line 261
    new-instance v1, Lser;

    .line 262
    .line 263
    if-nez v7, :cond_b

    .line 264
    .line 265
    invoke-static {}, Lacyo;->g()V

    .line 266
    .line 267
    .line 268
    :cond_b
    iget v2, v7, Lser;->a:I

    .line 269
    .line 270
    iget-object v4, v7, Lser;->c:Ljava/util/List;

    .line 271
    .line 272
    invoke-static {v4, v3}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 273
    .line 274
    .line 275
    move-result-object v4

    .line 276
    iget-object v5, v7, Lser;->d:Lseq;

    .line 277
    .line 278
    invoke-direct {v1, v2, v6, v4, v5}, Lser;-><init>(ILsdz;Ljava/util/List;Lseq;)V

    .line 279
    .line 280
    .line 281
    iget-object v2, v8, Lseu;->d:Ljava/lang/Integer;

    .line 282
    .line 283
    if-nez v2, :cond_c

    .line 284
    .line 285
    invoke-static {}, Lacyo;->g()V

    .line 286
    .line 287
    .line 288
    :cond_c
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 289
    .line 290
    .line 291
    move-result v2

    .line 292
    invoke-virtual {v13, v2, v1}, Lacul;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    invoke-virtual {v8}, Lseu;->b()Lsei;

    .line 296
    .line 297
    .line 298
    move-result-object v1

    .line 299
    goto/16 :goto_18

    .line 300
    .line 301
    :cond_d
    sget-object v6, Lpga;->b:Lpga;

    .line 302
    .line 303
    if-ne v5, v6, :cond_e

    .line 304
    .line 305
    invoke-virtual {v8}, Lseu;->b()Lsei;

    .line 306
    .line 307
    .line 308
    move-result-object v1

    .line 309
    goto/16 :goto_18

    .line 310
    .line 311
    :cond_e
    if-eqz v7, :cond_10

    .line 312
    .line 313
    iget-object v5, v7, Lser;->b:Lsdz;

    .line 314
    .line 315
    invoke-virtual {v5}, Lsdz;->a()I

    .line 316
    .line 317
    .line 318
    move-result v6

    .line 319
    iget v9, v11, Lsdz;->e:I

    .line 320
    .line 321
    if-lt v6, v9, :cond_f

    .line 322
    .line 323
    invoke-virtual {v5}, Lsdz;->a()I

    .line 324
    .line 325
    .line 326
    move-result v6

    .line 327
    iget-object v12, v11, Lsdz;->c:Ljava/lang/String;

    .line 328
    .line 329
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 330
    .line 331
    .line 332
    move-result v12

    .line 333
    add-int/2addr v9, v12

    .line 334
    if-le v6, v9, :cond_10

    .line 335
    .line 336
    :cond_f
    invoke-virtual {v1}, Lpfx;->b()I

    .line 337
    .line 338
    .line 339
    move-result v6

    .line 340
    invoke-virtual {v5}, Lsdz;->a()I

    .line 341
    .line 342
    .line 343
    move-result v9

    .line 344
    sub-int/2addr v6, v9

    .line 345
    invoke-static {v10, v6}, Ljava/lang/Math;->max(II)I

    .line 346
    .line 347
    .line 348
    move-result v6

    .line 349
    invoke-virtual {v5}, Lsdz;->a()I

    .line 350
    .line 351
    .line 352
    move-result v5

    .line 353
    invoke-virtual {v1}, Lpfx;->a()I

    .line 354
    .line 355
    .line 356
    move-result v9

    .line 357
    sub-int/2addr v5, v9

    .line 358
    invoke-static {v10, v5}, Ljava/lang/Math;->max(II)I

    .line 359
    .line 360
    .line 361
    move-result v5

    .line 362
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 363
    .line 364
    .line 365
    move-result-object v6

    .line 366
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 367
    .line 368
    .line 369
    move-result-object v5

    .line 370
    invoke-interface {v2, v6, v5}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    :cond_10
    if-eqz v7, :cond_11

    .line 374
    .line 375
    iget-object v2, v7, Lser;->b:Lsdz;

    .line 376
    .line 377
    goto :goto_5

    .line 378
    :cond_11
    const/4 v2, 0x0

    .line 379
    :goto_5
    const-string v5, "UndoStack.kt"

    .line 380
    .line 381
    sget-object v6, Lpgb;->f:Lpgb;

    .line 382
    .line 383
    if-ne v4, v6, :cond_12

    .line 384
    .line 385
    const-string v6, "reload_sub_reason"

    .line 386
    .line 387
    const-class v9, Lpfy;

    .line 388
    .line 389
    invoke-virtual {v3, v6, v9}, Lpgc;->e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 390
    .line 391
    .line 392
    move-result-object v6

    .line 393
    sget-object v9, Lpfy;->a:Lpfy;

    .line 394
    .line 395
    if-ne v6, v9, :cond_12

    .line 396
    .line 397
    invoke-virtual {v1}, Lpfx;->n()Z

    .line 398
    .line 399
    .line 400
    move-result v6

    .line 401
    if-eqz v6, :cond_12

    .line 402
    .line 403
    invoke-virtual {v8}, Lseu;->a()Lsei;

    .line 404
    .line 405
    .line 406
    goto/16 :goto_7

    .line 407
    .line 408
    :cond_12
    sget-object v6, Lpgb;->e:Lpgb;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 409
    .line 410
    const-string v9, "InputContext %s with content updates to clear undo"

    .line 411
    .line 412
    const-string v12, "offer$mayClearStack"

    .line 413
    .line 414
    const-string v14, "com/google/android/libraries/inputmethod/undo/UndoStack"

    .line 415
    .line 416
    if-ne v4, v6, :cond_15

    .line 417
    .line 418
    if-eqz v2, :cond_14

    .line 419
    .line 420
    :try_start_2
    invoke-static {}, Lpjh;->aA()Landroid/content/ClipData;

    .line 421
    .line 422
    .line 423
    move-result-object v6

    .line 424
    if-eqz v6, :cond_14

    .line 425
    .line 426
    invoke-virtual {v6}, Landroid/content/ClipData;->getItemCount()I

    .line 427
    .line 428
    .line 429
    move-result v15

    .line 430
    if-eqz v15, :cond_14

    .line 431
    .line 432
    invoke-virtual {v6, v10}, Landroid/content/ClipData;->getItemAt(I)Landroid/content/ClipData$Item;

    .line 433
    .line 434
    .line 435
    move-result-object v6

    .line 436
    invoke-virtual {v6}, Landroid/content/ClipData$Item;->getText()Ljava/lang/CharSequence;

    .line 437
    .line 438
    .line 439
    move-result-object v6

    .line 440
    if-eqz v6, :cond_13

    .line 441
    .line 442
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 443
    .line 444
    .line 445
    move-result-object v6

    .line 446
    goto :goto_6

    .line 447
    :cond_13
    const/4 v6, 0x0

    .line 448
    :goto_6
    if-eqz v6, :cond_14

    .line 449
    .line 450
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 451
    .line 452
    .line 453
    move-result v15

    .line 454
    if-eqz v15, :cond_14

    .line 455
    .line 456
    invoke-virtual {v2, v11}, Lsdz;->d(Lsdz;)Lactk;

    .line 457
    .line 458
    .line 459
    move-result-object v15

    .line 460
    if-eqz v15, :cond_14

    .line 461
    .line 462
    iget-object v10, v15, Lactk;->a:Ljava/lang/Object;

    .line 463
    .line 464
    check-cast v10, Ljava/lang/Number;

    .line 465
    .line 466
    invoke-virtual {v10}, Ljava/lang/Number;->intValue()I

    .line 467
    .line 468
    .line 469
    move-result v10

    .line 470
    iget-object v15, v15, Lactk;->b:Ljava/lang/Object;

    .line 471
    .line 472
    check-cast v15, Ljava/lang/Number;

    .line 473
    .line 474
    invoke-virtual {v15}, Ljava/lang/Number;->intValue()I

    .line 475
    .line 476
    .line 477
    move-result v15

    .line 478
    if-nez v10, :cond_14

    .line 479
    .line 480
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 481
    .line 482
    .line 483
    move-result v10

    .line 484
    if-ne v15, v10, :cond_14

    .line 485
    .line 486
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 487
    .line 488
    .line 489
    move-result v10

    .line 490
    const/4 v15, 0x0

    .line 491
    invoke-virtual {v11, v10, v15}, Lsdz;->c(II)Ljava/lang/String;

    .line 492
    .line 493
    .line 494
    move-result-object v10

    .line 495
    invoke-static {v6, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 496
    .line 497
    .line 498
    move-result v6

    .line 499
    if-nez v6, :cond_15

    .line 500
    .line 501
    :cond_14
    sget-object v1, Lseu;->a:Lxhg;

    .line 502
    .line 503
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 504
    .line 505
    .line 506
    move-result-object v1

    .line 507
    const/16 v2, 0x16e

    .line 508
    .line 509
    invoke-interface {v1, v14, v12, v2, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 510
    .line 511
    .line 512
    move-result-object v1

    .line 513
    check-cast v1, Lxhd;

    .line 514
    .line 515
    invoke-interface {v1, v9, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 516
    .line 517
    .line 518
    invoke-virtual {v8}, Lseu;->a()Lsei;

    .line 519
    .line 520
    .line 521
    goto :goto_7

    .line 522
    :cond_15
    sget-object v6, Lpgb;->d:Lpgb;

    .line 523
    .line 524
    if-ne v4, v6, :cond_17

    .line 525
    .line 526
    if-eqz v2, :cond_16

    .line 527
    .line 528
    invoke-virtual {v2, v11}, Lsdz;->e(Lsdz;)Z

    .line 529
    .line 530
    .line 531
    move-result v2

    .line 532
    if-eqz v2, :cond_16

    .line 533
    .line 534
    invoke-virtual {v1}, Lpfx;->e()I

    .line 535
    .line 536
    .line 537
    move-result v2

    .line 538
    invoke-virtual {v1}, Lpfx;->d()I

    .line 539
    .line 540
    .line 541
    move-result v1

    .line 542
    if-eq v2, v1, :cond_17

    .line 543
    .line 544
    sget-object v1, Lseu;->a:Lxhg;

    .line 545
    .line 546
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 547
    .line 548
    .line 549
    move-result-object v1

    .line 550
    const/16 v2, 0x183

    .line 551
    .line 552
    invoke-interface {v1, v14, v12, v2, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 553
    .line 554
    .line 555
    move-result-object v1

    .line 556
    check-cast v1, Lxhd;

    .line 557
    .line 558
    const-string v2, "Selection range to clear undo"

    .line 559
    .line 560
    invoke-interface {v1, v2, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 561
    .line 562
    .line 563
    invoke-virtual {v8}, Lseu;->a()Lsei;

    .line 564
    .line 565
    .line 566
    goto :goto_7

    .line 567
    :cond_16
    sget-object v1, Lseu;->a:Lxhg;

    .line 568
    .line 569
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 570
    .line 571
    .line 572
    move-result-object v1

    .line 573
    const/16 v2, 0x17a

    .line 574
    .line 575
    invoke-interface {v1, v14, v12, v2, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 576
    .line 577
    .line 578
    move-result-object v1

    .line 579
    check-cast v1, Lxhd;

    .line 580
    .line 581
    invoke-interface {v1, v9, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 582
    .line 583
    .line 584
    invoke-virtual {v8}, Lseu;->a()Lsei;

    .line 585
    .line 586
    .line 587
    :goto_7
    const/4 v6, 0x0

    .line 588
    goto :goto_8

    .line 589
    :cond_17
    move-object v6, v7

    .line 590
    :goto_8
    if-eqz v6, :cond_20

    .line 591
    .line 592
    iget-object v1, v6, Lser;->b:Lsdz;

    .line 593
    .line 594
    invoke-virtual {v1, v11}, Lsdz;->e(Lsdz;)Z

    .line 595
    .line 596
    .line 597
    move-result v2

    .line 598
    if-eqz v2, :cond_18

    .line 599
    .line 600
    sget-object v1, Lseo;->a:Lseo;

    .line 601
    .line 602
    goto/16 :goto_c

    .line 603
    .line 604
    :cond_18
    invoke-virtual {v1, v11}, Lsdz;->d(Lsdz;)Lactk;

    .line 605
    .line 606
    .line 607
    move-result-object v2

    .line 608
    if-eqz v2, :cond_19

    .line 609
    .line 610
    iget-object v5, v2, Lactk;->a:Ljava/lang/Object;

    .line 611
    .line 612
    check-cast v5, Ljava/lang/Number;

    .line 613
    .line 614
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 615
    .line 616
    .line 617
    move-result v5

    .line 618
    iget-object v2, v2, Lactk;->b:Ljava/lang/Object;

    .line 619
    .line 620
    check-cast v2, Ljava/lang/Number;

    .line 621
    .line 622
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 623
    .line 624
    .line 625
    move-result v2

    .line 626
    if-nez v5, :cond_1d

    .line 627
    .line 628
    if-lez v2, :cond_1c

    .line 629
    .line 630
    iget v1, v11, Lsdz;->d:I

    .line 631
    .line 632
    sub-int v5, v1, v2

    .line 633
    .line 634
    if-gez v5, :cond_1a

    .line 635
    .line 636
    :cond_19
    sget-object v1, Lsep;->a:Lsep;

    .line 637
    .line 638
    goto :goto_c

    .line 639
    :cond_1a
    iget-object v7, v11, Lsdz;->c:Ljava/lang/String;

    .line 640
    .line 641
    invoke-virtual {v7, v5}, Ljava/lang/String;->codePointAt(I)I

    .line 642
    .line 643
    .line 644
    move-result v9

    .line 645
    invoke-static {v9}, Lnrp;->T(I)I

    .line 646
    .line 647
    .line 648
    move-result v10

    .line 649
    invoke-static {v9}, Ljava/lang/Character;->charCount(I)I

    .line 650
    .line 651
    .line 652
    move-result v9

    .line 653
    if-ne v2, v9, :cond_1b

    .line 654
    .line 655
    move v1, v10

    .line 656
    goto :goto_9

    .line 657
    :cond_1b
    invoke-static {v7, v5, v1}, Lnrp;->U(Ljava/lang/String;II)I

    .line 658
    .line 659
    .line 660
    move-result v1

    .line 661
    :goto_9
    new-instance v2, Lsen;

    .line 662
    .line 663
    invoke-direct {v2, v10, v1}, Lsen;-><init>(II)V

    .line 664
    .line 665
    .line 666
    goto :goto_b

    .line 667
    :cond_1c
    const/4 v5, 0x0

    .line 668
    :cond_1d
    if-lez v5, :cond_20

    .line 669
    .line 670
    if-nez v2, :cond_20

    .line 671
    .line 672
    iget v2, v1, Lsdz;->d:I

    .line 673
    .line 674
    sub-int v7, v2, v5

    .line 675
    .line 676
    if-gez v7, :cond_1e

    .line 677
    .line 678
    sget-object v1, Lsep;->a:Lsep;

    .line 679
    .line 680
    goto :goto_c

    .line 681
    :cond_1e
    iget-object v1, v1, Lsdz;->c:Ljava/lang/String;

    .line 682
    .line 683
    invoke-virtual {v1, v7}, Ljava/lang/String;->codePointAt(I)I

    .line 684
    .line 685
    .line 686
    move-result v9

    .line 687
    invoke-static {v9}, Lnrp;->T(I)I

    .line 688
    .line 689
    .line 690
    move-result v10

    .line 691
    invoke-static {v9}, Ljava/lang/Character;->charCount(I)I

    .line 692
    .line 693
    .line 694
    move-result v9

    .line 695
    if-ne v5, v9, :cond_1f

    .line 696
    .line 697
    move v1, v10

    .line 698
    goto :goto_a

    .line 699
    :cond_1f
    invoke-static {v1, v7, v2}, Lnrp;->U(Ljava/lang/String;II)I

    .line 700
    .line 701
    .line 702
    move-result v1

    .line 703
    :goto_a
    new-instance v2, Lsem;

    .line 704
    .line 705
    invoke-direct {v2, v10, v1}, Lsem;-><init>(II)V

    .line 706
    .line 707
    .line 708
    :goto_b
    move-object v1, v2

    .line 709
    goto :goto_c

    .line 710
    :cond_20
    sget-object v1, Lsep;->a:Lsep;

    .line 711
    .line 712
    :goto_c
    if-eqz v6, :cond_26

    .line 713
    .line 714
    invoke-virtual {v13}, Lacul;->isEmpty()Z

    .line 715
    .line 716
    .line 717
    move-result v2

    .line 718
    if-nez v2, :cond_26

    .line 719
    .line 720
    sget-object v2, Lseh;->h:Lomh;

    .line 721
    .line 722
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 723
    .line 724
    .line 725
    move-result-object v2

    .line 726
    check-cast v2, Ljava/lang/Boolean;

    .line 727
    .line 728
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 729
    .line 730
    .line 731
    move-result v2

    .line 732
    if-eqz v2, :cond_23

    .line 733
    .line 734
    iget-object v2, v6, Lser;->d:Lseq;

    .line 735
    .line 736
    instance-of v4, v1, Lseo;

    .line 737
    .line 738
    if-eqz v4, :cond_21

    .line 739
    .line 740
    instance-of v4, v2, Lseo;

    .line 741
    .line 742
    if-nez v4, :cond_25

    .line 743
    .line 744
    :cond_21
    instance-of v4, v1, Lsen;

    .line 745
    .line 746
    if-eqz v4, :cond_22

    .line 747
    .line 748
    instance-of v4, v2, Lsen;

    .line 749
    .line 750
    if-eqz v4, :cond_22

    .line 751
    .line 752
    invoke-virtual {v11}, Lsdz;->a()I

    .line 753
    .line 754
    .line 755
    move-result v4

    .line 756
    iget-object v5, v6, Lser;->b:Lsdz;

    .line 757
    .line 758
    invoke-virtual {v5}, Lsdz;->a()I

    .line 759
    .line 760
    .line 761
    move-result v7

    .line 762
    sub-int/2addr v4, v7

    .line 763
    move-object v7, v1

    .line 764
    check-cast v7, Lsen;

    .line 765
    .line 766
    iget v7, v7, Lsen;->a:I

    .line 767
    .line 768
    check-cast v2, Lsen;

    .line 769
    .line 770
    iget v2, v2, Lsen;->b:I

    .line 771
    .line 772
    if-ne v7, v2, :cond_26

    .line 773
    .line 774
    invoke-virtual {v5}, Lsdz;->a()I

    .line 775
    .line 776
    .line 777
    move-result v2

    .line 778
    invoke-virtual {v11}, Lsdz;->a()I

    .line 779
    .line 780
    .line 781
    move-result v5

    .line 782
    sub-int/2addr v5, v4

    .line 783
    if-ne v2, v5, :cond_26

    .line 784
    .line 785
    goto :goto_e

    .line 786
    :cond_22
    instance-of v4, v1, Lsem;

    .line 787
    .line 788
    if-eqz v4, :cond_26

    .line 789
    .line 790
    instance-of v4, v2, Lsem;

    .line 791
    .line 792
    if-eqz v4, :cond_26

    .line 793
    .line 794
    iget-object v4, v6, Lser;->b:Lsdz;

    .line 795
    .line 796
    invoke-virtual {v4}, Lsdz;->a()I

    .line 797
    .line 798
    .line 799
    move-result v5

    .line 800
    invoke-virtual {v11}, Lsdz;->a()I

    .line 801
    .line 802
    .line 803
    move-result v7

    .line 804
    sub-int/2addr v5, v7

    .line 805
    move-object v7, v1

    .line 806
    check-cast v7, Lsem;

    .line 807
    .line 808
    iget v7, v7, Lsem;->b:I

    .line 809
    .line 810
    check-cast v2, Lsem;

    .line 811
    .line 812
    iget v2, v2, Lsem;->a:I

    .line 813
    .line 814
    if-ne v7, v2, :cond_26

    .line 815
    .line 816
    invoke-virtual {v4}, Lsdz;->a()I

    .line 817
    .line 818
    .line 819
    move-result v2

    .line 820
    invoke-virtual {v11}, Lsdz;->a()I

    .line 821
    .line 822
    .line 823
    move-result v4

    .line 824
    add-int/2addr v4, v5

    .line 825
    if-ne v2, v4, :cond_26

    .line 826
    .line 827
    goto :goto_e

    .line 828
    :cond_23
    sget-object v2, Lpgb;->c:Lpgb;

    .line 829
    .line 830
    if-ne v4, v2, :cond_26

    .line 831
    .line 832
    iget-object v4, v6, Lser;->c:Ljava/util/List;

    .line 833
    .line 834
    new-instance v5, Ljava/util/ArrayList;

    .line 835
    .line 836
    const/16 v7, 0xa

    .line 837
    .line 838
    invoke-static {v4, v7}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 839
    .line 840
    .line 841
    move-result v7

    .line 842
    invoke-direct {v5, v7}, Ljava/util/ArrayList;-><init>(I)V

    .line 843
    .line 844
    .line 845
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 846
    .line 847
    .line 848
    move-result-object v4

    .line 849
    :goto_d
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 850
    .line 851
    .line 852
    move-result v7

    .line 853
    if-eqz v7, :cond_24

    .line 854
    .line 855
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 856
    .line 857
    .line 858
    move-result-object v7

    .line 859
    check-cast v7, Lpgc;

    .line 860
    .line 861
    iget-object v7, v7, Lpgc;->i:Lpgb;

    .line 862
    .line 863
    invoke-interface {v5, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 864
    .line 865
    .line 866
    goto :goto_d

    .line 867
    :cond_24
    invoke-interface {v5, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 868
    .line 869
    .line 870
    move-result v2

    .line 871
    if-eqz v2, :cond_26

    .line 872
    .line 873
    iget-object v2, v6, Lser;->d:Lseq;

    .line 874
    .line 875
    sget-object v4, Lsel;->a:Lsel;

    .line 876
    .line 877
    invoke-static {v2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 878
    .line 879
    .line 880
    move-result v2

    .line 881
    if-nez v2, :cond_26

    .line 882
    .line 883
    :cond_25
    :goto_e
    move/from16 v2, v17

    .line 884
    .line 885
    goto :goto_f

    .line 886
    :cond_26
    const/4 v2, 0x0

    .line 887
    :goto_f
    iget v4, v13, Lacul;->a:I

    .line 888
    .line 889
    iget-object v5, v8, Lseu;->d:Ljava/lang/Integer;

    .line 890
    .line 891
    if-eqz v5, :cond_27

    .line 892
    .line 893
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 894
    .line 895
    .line 896
    move-result v5

    .line 897
    goto :goto_10

    .line 898
    :cond_27
    move/from16 v5, v16

    .line 899
    .line 900
    :goto_10
    sub-int/2addr v4, v5

    .line 901
    add-int/lit8 v4, v4, -0x1

    .line 902
    .line 903
    const/4 v5, 0x0

    .line 904
    :goto_11
    if-ge v5, v4, :cond_28

    .line 905
    .line 906
    invoke-virtual {v13}, Lacul;->removeLast()Ljava/lang/Object;

    .line 907
    .line 908
    .line 909
    add-int/lit8 v5, v5, 0x1

    .line 910
    .line 911
    goto :goto_11

    .line 912
    :cond_28
    if-eqz v2, :cond_29

    .line 913
    .line 914
    if-eqz v6, :cond_29

    .line 915
    .line 916
    iget-object v4, v6, Lser;->c:Ljava/util/List;

    .line 917
    .line 918
    invoke-static {v4, v3}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 919
    .line 920
    .line 921
    move-result-object v4

    .line 922
    goto :goto_12

    .line 923
    :cond_29
    invoke-static {v3}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 924
    .line 925
    .line 926
    move-result-object v4

    .line 927
    const-string v5, "singletonList(...)"

    .line 928
    .line 929
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 930
    .line 931
    .line 932
    :goto_12
    if-eqz v2, :cond_2b

    .line 933
    .line 934
    if-eqz v6, :cond_2b

    .line 935
    .line 936
    iget-object v5, v6, Lser;->d:Lseq;

    .line 937
    .line 938
    instance-of v6, v1, Lsen;

    .line 939
    .line 940
    if-eqz v6, :cond_2a

    .line 941
    .line 942
    instance-of v6, v5, Lsen;

    .line 943
    .line 944
    if-eqz v6, :cond_2a

    .line 945
    .line 946
    new-instance v6, Lsen;

    .line 947
    .line 948
    check-cast v5, Lsen;

    .line 949
    .line 950
    iget v5, v5, Lsen;->a:I

    .line 951
    .line 952
    check-cast v1, Lsen;

    .line 953
    .line 954
    iget v1, v1, Lsen;->b:I

    .line 955
    .line 956
    invoke-direct {v6, v5, v1}, Lsen;-><init>(II)V

    .line 957
    .line 958
    .line 959
    goto :goto_13

    .line 960
    :cond_2a
    instance-of v6, v1, Lsem;

    .line 961
    .line 962
    if-eqz v6, :cond_2b

    .line 963
    .line 964
    instance-of v6, v5, Lsem;

    .line 965
    .line 966
    if-eqz v6, :cond_2b

    .line 967
    .line 968
    new-instance v6, Lsem;

    .line 969
    .line 970
    check-cast v1, Lsem;

    .line 971
    .line 972
    iget v1, v1, Lsem;->a:I

    .line 973
    .line 974
    check-cast v5, Lsem;

    .line 975
    .line 976
    iget v5, v5, Lsem;->b:I

    .line 977
    .line 978
    invoke-direct {v6, v1, v5}, Lsem;-><init>(II)V

    .line 979
    .line 980
    .line 981
    :goto_13
    move-object v1, v6

    .line 982
    :cond_2b
    if-eqz v2, :cond_2c

    .line 983
    .line 984
    invoke-virtual {v13}, Lacul;->removeLast()Ljava/lang/Object;

    .line 985
    .line 986
    .line 987
    :cond_2c
    sget-object v2, Lseu;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 988
    .line 989
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 990
    .line 991
    .line 992
    move-result v2

    .line 993
    invoke-virtual {v13}, Lacul;->isEmpty()Z

    .line 994
    .line 995
    .line 996
    move-result v5

    .line 997
    if-nez v5, :cond_2d

    .line 998
    .line 999
    invoke-virtual {v13}, Lacul;->d()Ljava/lang/Object;

    .line 1000
    .line 1001
    .line 1002
    move-result-object v5

    .line 1003
    check-cast v5, Lser;

    .line 1004
    .line 1005
    iget v5, v5, Lser;->a:I

    .line 1006
    .line 1007
    if-lt v5, v2, :cond_2d

    .line 1008
    .line 1009
    const/4 v15, 0x0

    .line 1010
    goto :goto_14

    .line 1011
    :cond_2d
    move/from16 v15, v17

    .line 1012
    .line 1013
    :goto_14
    const-string v5, "Chunk ID must be monotonically incremental"

    .line 1014
    .line 1015
    const/4 v6, 0x0

    .line 1016
    new-array v7, v6, [Ljava/lang/Object;

    .line 1017
    .line 1018
    invoke-static {v15, v5, v7}, Lskj;->k(ZLjava/lang/String;[Ljava/lang/Object;)V

    .line 1019
    .line 1020
    .line 1021
    new-instance v5, Lser;

    .line 1022
    .line 1023
    invoke-direct {v5, v2, v11, v4, v1}, Lser;-><init>(ILsdz;Ljava/util/List;Lseq;)V

    .line 1024
    .line 1025
    .line 1026
    invoke-virtual {v13, v5}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 1027
    .line 1028
    .line 1029
    iget v1, v13, Lacul;->a:I

    .line 1030
    .line 1031
    int-to-long v1, v1

    .line 1032
    sget-object v4, Lseh;->a:Lomh;

    .line 1033
    .line 1034
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 1035
    .line 1036
    .line 1037
    move-result-object v4

    .line 1038
    const-string v5, "getValue(...)"

    .line 1039
    .line 1040
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1041
    .line 1042
    .line 1043
    check-cast v4, Ljava/lang/Number;

    .line 1044
    .line 1045
    invoke-virtual {v4}, Ljava/lang/Number;->longValue()J

    .line 1046
    .line 1047
    .line 1048
    move-result-wide v4

    .line 1049
    sub-long/2addr v1, v4

    .line 1050
    const/4 v15, 0x0

    .line 1051
    :goto_15
    long-to-int v4, v1

    .line 1052
    if-ge v15, v4, :cond_2e

    .line 1053
    .line 1054
    invoke-virtual {v13}, Lacul;->removeFirst()Ljava/lang/Object;

    .line 1055
    .line 1056
    .line 1057
    add-int/lit8 v15, v15, 0x1

    .line 1058
    .line 1059
    goto :goto_15

    .line 1060
    :cond_2e
    iget v1, v13, Lacul;->a:I

    .line 1061
    .line 1062
    add-int/lit8 v1, v1, -0x1

    .line 1063
    .line 1064
    const/4 v15, 0x0

    .line 1065
    :goto_16
    if-ltz v1, :cond_30

    .line 1066
    .line 1067
    invoke-virtual {v13, v1}, Lacul;->get(I)Ljava/lang/Object;

    .line 1068
    .line 1069
    .line 1070
    move-result-object v2

    .line 1071
    check-cast v2, Lser;

    .line 1072
    .line 1073
    iget-object v2, v2, Lser;->b:Lsdz;

    .line 1074
    .line 1075
    iget-object v2, v2, Lsdz;->c:Ljava/lang/String;

    .line 1076
    .line 1077
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 1078
    .line 1079
    .line 1080
    move-result v2

    .line 1081
    add-int/2addr v15, v2

    .line 1082
    const/high16 v2, 0x10000

    .line 1083
    .line 1084
    if-le v15, v2, :cond_2f

    .line 1085
    .line 1086
    iget v2, v13, Lacul;->a:I

    .line 1087
    .line 1088
    add-int/lit8 v2, v2, -0x2

    .line 1089
    .line 1090
    if-ge v1, v2, :cond_2f

    .line 1091
    .line 1092
    add-int/lit8 v1, v1, 0x1

    .line 1093
    .line 1094
    const/4 v15, 0x0

    .line 1095
    :goto_17
    if-ge v15, v1, :cond_30

    .line 1096
    .line 1097
    invoke-virtual {v13}, Lacul;->removeFirst()Ljava/lang/Object;

    .line 1098
    .line 1099
    .line 1100
    add-int/lit8 v15, v15, 0x1

    .line 1101
    .line 1102
    goto :goto_17

    .line 1103
    :cond_2f
    add-int/lit8 v1, v1, -0x1

    .line 1104
    .line 1105
    goto :goto_16

    .line 1106
    :cond_30
    iget v1, v13, Lacul;->a:I

    .line 1107
    .line 1108
    add-int/lit8 v1, v1, -0x1

    .line 1109
    .line 1110
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v1

    .line 1114
    iput-object v1, v8, Lseu;->d:Ljava/lang/Integer;

    .line 1115
    .line 1116
    invoke-virtual {v8}, Lseu;->b()Lsei;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 1120
    :goto_18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1121
    .line 1122
    .line 1123
    invoke-static {v1}, Lqev;->P(Lsei;)V

    .line 1124
    .line 1125
    .line 1126
    sget-object v1, Lsez;->d:Lsez;

    .line 1127
    .line 1128
    move/from16 v2, v17

    .line 1129
    .line 1130
    new-array v2, v2, [Ljava/lang/Object;

    .line 1131
    .line 1132
    const/16 v18, 0x0

    .line 1133
    .line 1134
    aput-object v3, v2, v18

    .line 1135
    .line 1136
    iget-object v0, v0, Lseg;->i:Lqhw;

    .line 1137
    .line 1138
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1139
    .line 1140
    .line 1141
    return-void

    .line 1142
    :catchall_0
    move-exception v0

    .line 1143
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1144
    .line 1145
    .line 1146
    throw v0
.end method

.method public final u(I)V
    .locals 9

    .line 1
    invoke-static {}, Lqev;->O()Lsei;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lsei;->a:Lsei;

    .line 8
    .line 9
    :cond_0
    iget-object v1, p0, Lseg;->c:Lseu;

    .line 10
    .line 11
    new-instance v2, Lqda;

    .line 12
    .line 13
    const/16 v3, 0xa

    .line 14
    .line 15
    invoke-direct {v2, p0, v3}, Lqda;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iget-object v4, v1, Lseu;->d:Ljava/lang/Integer;

    .line 19
    .line 20
    const/4 v5, 0x0

    .line 21
    if-eqz v4, :cond_6

    .line 22
    .line 23
    iget-object v6, v1, Lseu;->c:Lacul;

    .line 24
    .line 25
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    iget v7, v6, Lacul;->a:I

    .line 30
    .line 31
    invoke-interface {v6, v7}, Ljava/util/List;->listIterator(I)Ljava/util/ListIterator;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    :goto_0
    invoke-interface {v7}, Ljava/util/ListIterator;->hasPrevious()Z

    .line 36
    .line 37
    .line 38
    move-result v8

    .line 39
    if-eqz v8, :cond_2

    .line 40
    .line 41
    invoke-interface {v7}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v8

    .line 45
    check-cast v8, Lser;

    .line 46
    .line 47
    iget v8, v8, Lser;->a:I

    .line 48
    .line 49
    if-ne v8, p1, :cond_1

    .line 50
    .line 51
    invoke-interface {v7}, Ljava/util/ListIterator;->nextIndex()I

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    goto :goto_1

    .line 56
    :cond_1
    goto :goto_0

    .line 57
    :cond_2
    const/4 p1, -0x1

    .line 58
    :goto_1
    if-ltz p1, :cond_6

    .line 59
    .line 60
    if-eq v4, p1, :cond_4

    .line 61
    .line 62
    invoke-static {v6, v4, p1}, Lseu;->f(Ljava/util/List;II)Ljava/util/List;

    .line 63
    .line 64
    .line 65
    move-result-object v7

    .line 66
    if-eqz v7, :cond_6

    .line 67
    .line 68
    new-instance v5, Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-static {v7, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    invoke-direct {v5, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 75
    .line 76
    .line 77
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v7

    .line 85
    if-eqz v7, :cond_3

    .line 86
    .line 87
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v7

    .line 91
    check-cast v7, Lser;

    .line 92
    .line 93
    iget-object v7, v7, Lser;->b:Lsdz;

    .line 94
    .line 95
    invoke-interface {v5, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    goto :goto_2

    .line 99
    :cond_3
    invoke-interface {v2, v5}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    :cond_4
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    iput-object v2, v1, Lseu;->d:Ljava/lang/Integer;

    .line 107
    .line 108
    invoke-virtual {v1}, Lseu;->b()Lsei;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    invoke-static {v6, v4, p1}, Lseu;->e(Ljava/util/List;II)Ljava/util/List;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    new-instance v2, Ljava/util/ArrayList;

    .line 117
    .line 118
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 119
    .line 120
    .line 121
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 126
    .line 127
    .line 128
    move-result v3

    .line 129
    if-eqz v3, :cond_5

    .line 130
    .line 131
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    check-cast v3, Lser;

    .line 136
    .line 137
    iget-object v3, v3, Lser;->c:Ljava/util/List;

    .line 138
    .line 139
    invoke-static {v2, v3}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 140
    .line 141
    .line 142
    goto :goto_3

    .line 143
    :cond_5
    new-instance v5, Lses;

    .line 144
    .line 145
    invoke-direct {v5, v1, v2}, Lses;-><init>(Lsei;Ljava/util/List;)V

    .line 146
    .line 147
    .line 148
    :cond_6
    if-eqz v5, :cond_7

    .line 149
    .line 150
    iget-object p1, v5, Lses;->a:Lsei;

    .line 151
    .line 152
    invoke-static {p1}, Lqev;->P(Lsei;)V

    .line 153
    .line 154
    .line 155
    iget-object p0, p0, Lseg;->i:Lqhw;

    .line 156
    .line 157
    iget v0, v0, Lsei;->d:I

    .line 158
    .line 159
    iget p1, p1, Lsei;->d:I

    .line 160
    .line 161
    sub-int/2addr p1, v0

    .line 162
    sget-object v0, Lsez;->c:Lsez;

    .line 163
    .line 164
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 165
    .line 166
    .line 167
    move-result-object p1

    .line 168
    const/4 v1, 0x2

    .line 169
    new-array v1, v1, [Ljava/lang/Object;

    .line 170
    .line 171
    const/4 v2, 0x0

    .line 172
    aput-object p1, v1, v2

    .line 173
    .line 174
    iget-object p1, v5, Lses;->b:Ljava/util/List;

    .line 175
    .line 176
    const/4 v2, 0x1

    .line 177
    aput-object p1, v1, v2

    .line 178
    .line 179
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    :cond_7
    return-void
.end method

.method public final v(I)V
    .locals 7

    .line 1
    new-instance v0, Lqda;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lqda;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lseg;->c:Lseu;

    .line 9
    .line 10
    iget-object v2, v1, Lseu;->d:Ljava/lang/Integer;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    if-eqz v2, :cond_3

    .line 14
    .line 15
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    add-int v4, v2, p1

    .line 20
    .line 21
    if-eq v2, v4, :cond_1

    .line 22
    .line 23
    iget-object v5, v1, Lseu;->c:Lacul;

    .line 24
    .line 25
    invoke-static {v5, v2, v4}, Lseu;->f(Ljava/util/List;II)Ljava/util/List;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    if-eqz v5, :cond_3

    .line 30
    .line 31
    new-instance v3, Ljava/util/ArrayList;

    .line 32
    .line 33
    const/16 v6, 0xa

    .line 34
    .line 35
    invoke-static {v5, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    invoke-direct {v3, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v6

    .line 50
    if-eqz v6, :cond_0

    .line 51
    .line 52
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v6

    .line 56
    check-cast v6, Lser;

    .line 57
    .line 58
    iget-object v6, v6, Lser;->b:Lsdz;

    .line 59
    .line 60
    invoke-interface {v3, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    invoke-interface {v0, v3}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    :cond_1
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    iput-object v0, v1, Lseu;->d:Ljava/lang/Integer;

    .line 72
    .line 73
    invoke-virtual {v1}, Lseu;->b()Lsei;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    iget-object v1, v1, Lseu;->c:Lacul;

    .line 78
    .line 79
    invoke-static {v1, v2, v4}, Lseu;->e(Ljava/util/List;II)Ljava/util/List;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    new-instance v2, Ljava/util/ArrayList;

    .line 84
    .line 85
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 86
    .line 87
    .line 88
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 93
    .line 94
    .line 95
    move-result v3

    .line 96
    if-eqz v3, :cond_2

    .line 97
    .line 98
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    check-cast v3, Lser;

    .line 103
    .line 104
    iget-object v3, v3, Lser;->c:Ljava/util/List;

    .line 105
    .line 106
    invoke-static {v2, v3}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_2
    new-instance v3, Lses;

    .line 111
    .line 112
    invoke-direct {v3, v0, v2}, Lses;-><init>(Lsei;Ljava/util/List;)V

    .line 113
    .line 114
    .line 115
    :cond_3
    if-eqz v3, :cond_4

    .line 116
    .line 117
    iget-object v0, v3, Lses;->a:Lsei;

    .line 118
    .line 119
    invoke-static {v0}, Lqev;->P(Lsei;)V

    .line 120
    .line 121
    .line 122
    iget-object p0, p0, Lseg;->i:Lqhw;

    .line 123
    .line 124
    sget-object v0, Lsez;->c:Lsez;

    .line 125
    .line 126
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    const/4 v1, 0x2

    .line 131
    new-array v1, v1, [Ljava/lang/Object;

    .line 132
    .line 133
    const/4 v2, 0x0

    .line 134
    aput-object p1, v1, v2

    .line 135
    .line 136
    iget-object p1, v3, Lses;->b:Ljava/util/List;

    .line 137
    .line 138
    const/4 v2, 0x1

    .line 139
    aput-object p1, v1, v2

    .line 140
    .line 141
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    :cond_4
    return-void
.end method
