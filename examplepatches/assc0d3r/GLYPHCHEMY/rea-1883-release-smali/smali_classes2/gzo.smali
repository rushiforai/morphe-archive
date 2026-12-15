.class public final Lgzo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lqge;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lqzm;

.field public final e:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/navbar/ExpressionCorpusManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgzo;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lqge;->e:Lqge;

    .line 10
    .line 11
    sput-object v0, Lgzo;->b:Lqge;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lqzm;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgzo;->c:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p3, p0, Lgzo;->d:Lqzm;

    .line 7
    .line 8
    iput-object p2, p0, Lgzo;->e:Lqhw;

    .line 9
    .line 10
    return-void
.end method

.method public static b(Lqzm;Ljava/lang/Class;)V
    .locals 1

    .line 1
    const-string v0, "PREF_LAST_ACTIVE_TAB"

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, v0, p1}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/inputmethod/EditorInfo;Z)Lwyx;
    .locals 11

    .line 1
    iget-object v0, p0, Lgzo;->c:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lgzm;->b:Lomh;

    .line 8
    .line 9
    const/16 v1, 0x2c

    .line 10
    .line 11
    invoke-static {v1}, Lwsg;->b(C)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1}, Lwsg;->h()Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-virtual {v1}, Lwsg;->a()Lwsg;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    sget-object v2, Lgzm;->a:Lomh;

    .line 24
    .line 25
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Ljava/lang/CharSequence;

    .line 30
    .line 31
    invoke-virtual {v1, v2}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-static {v1}, Lxaf;->j(Ljava/lang/Iterable;)Lxaf;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    new-instance v2, Lgja;

    .line 44
    .line 45
    const/16 v3, 0xf

    .line 46
    .line 47
    invoke-direct {v2, v3}, Lgja;-><init>(I)V

    .line 48
    .line 49
    .line 50
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 55
    .line 56
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    check-cast v1, Lwyx;

    .line 61
    .line 62
    new-instance v3, Lwza;

    .line 63
    .line 64
    const/4 v4, 0x4

    .line 65
    invoke-direct {v3, v4}, Lwza;-><init>(I)V

    .line 66
    .line 67
    .line 68
    const-class v4, Lojt;

    .line 69
    .line 70
    const/4 v5, 0x0

    .line 71
    invoke-virtual {v0, v4, v5}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e(Ljava/lang/Class;Ljava/util/function/BiConsumer;)Lxaf;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 80
    .line 81
    .line 82
    move-result v5

    .line 83
    const-string v6, "ExpressionCorpusManager.java"

    .line 84
    .line 85
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/navbar/ExpressionCorpusManager"

    .line 86
    .line 87
    if-eqz v5, :cond_3

    .line 88
    .line 89
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v5

    .line 93
    check-cast v5, Ljava/lang/Class;

    .line 94
    .line 95
    invoke-virtual {v0, v5}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->c(Ljava/lang/Class;)Lqkv;

    .line 96
    .line 97
    .line 98
    move-result-object v8

    .line 99
    if-nez v8, :cond_0

    .line 100
    .line 101
    sget-object v8, Lgzo;->a:Lxhg;

    .line 102
    .line 103
    invoke-virtual {v8}, Lxgw;->c()Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v8

    .line 107
    check-cast v8, Lxhd;

    .line 108
    .line 109
    const-string v9, "getAvailableCorpusModules"

    .line 110
    .line 111
    const/16 v10, 0x9f

    .line 112
    .line 113
    invoke-interface {v8, v7, v9, v10, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v6

    .line 117
    check-cast v6, Lxhd;

    .line 118
    .line 119
    const-string v7, "No module def for corpus module %s"

    .line 120
    .line 121
    invoke-interface {v6, v7, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_0
    const-string v6, "default_keyboard"

    .line 126
    .line 127
    const-class v7, Lqge;

    .line 128
    .line 129
    invoke-virtual {v8, v6, v7}, Lqkv;->m(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v6

    .line 133
    check-cast v6, Lqge;

    .line 134
    .line 135
    if-eqz v6, :cond_2

    .line 136
    .line 137
    const-string v7, "expression_corpus_selector_provider"

    .line 138
    .line 139
    const-class v9, Loju;

    .line 140
    .line 141
    invoke-virtual {v8, v7, v9}, Lqkv;->m(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v7

    .line 145
    check-cast v7, Loju;

    .line 146
    .line 147
    if-eqz v7, :cond_1

    .line 148
    .line 149
    new-instance v8, Lgzn;

    .line 150
    .line 151
    invoke-direct {v8, v5, v7, v6}, Lgzn;-><init>(Ljava/lang/Class;Loju;Lqge;)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {v3, v6, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    :goto_1
    goto :goto_0

    .line 158
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 159
    .line 160
    const-string p1, "Expression corpus modules must specify a corpus item provider"

    .line 161
    .line 162
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    throw p0

    .line 166
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 167
    .line 168
    const-string p1, "Expression corpus modules must specify a default keyboard"

    .line 169
    .line 170
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    throw p0

    .line 174
    :cond_3
    const/4 v0, 0x1

    .line 175
    invoke-virtual {v3, v0}, Lwza;->f(Z)Lwze;

    .line 176
    .line 177
    .line 178
    move-result-object v3

    .line 179
    new-instance v4, Lxad;

    .line 180
    .line 181
    invoke-direct {v4}, Lxad;-><init>()V

    .line 182
    .line 183
    .line 184
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 185
    .line 186
    .line 187
    move-result v5

    .line 188
    const/4 v8, 0x0

    .line 189
    :goto_2
    if-ge v8, v5, :cond_5

    .line 190
    .line 191
    invoke-interface {v1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v9

    .line 195
    check-cast v9, Lqge;

    .line 196
    .line 197
    invoke-virtual {v3, v9}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v9

    .line 201
    check-cast v9, Lgzn;

    .line 202
    .line 203
    if-eqz v9, :cond_4

    .line 204
    .line 205
    invoke-virtual {v4, v9}, Lxad;->h(Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    :cond_4
    add-int/lit8 v8, v8, 0x1

    .line 209
    .line 210
    goto :goto_2

    .line 211
    :cond_5
    invoke-virtual {v4}, Lxad;->g()Lxaf;

    .line 212
    .line 213
    .line 214
    move-result-object v1

    .line 215
    invoke-virtual {v1}, Lwyn;->g()Lwyx;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    sget-object v4, Lgzo;->a:Lxhg;

    .line 220
    .line 221
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 222
    .line 223
    .line 224
    move-result-object v4

    .line 225
    check-cast v4, Lxhd;

    .line 226
    .line 227
    const-string v5, "getEnabledCorpusModules"

    .line 228
    .line 229
    const/16 v8, 0x90

    .line 230
    .line 231
    invoke-interface {v4, v7, v5, v8, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 232
    .line 233
    .line 234
    move-result-object v4

    .line 235
    check-cast v4, Lxhd;

    .line 236
    .line 237
    invoke-virtual {v3}, Lwze;->d()Lwyn;

    .line 238
    .line 239
    .line 240
    move-result-object v3

    .line 241
    const-string v5, "available=%s; enabled=%s"

    .line 242
    .line 243
    invoke-interface {v4, v5, v3, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 244
    .line 245
    .line 246
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    new-instance v3, Lmsy;

    .line 251
    .line 252
    invoke-direct {v3, p0, p1, p2, v0}, Lmsy;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 253
    .line 254
    .line 255
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    new-instance p1, Lgts;

    .line 260
    .line 261
    const/4 p2, 0x3

    .line 262
    invoke-direct {p1, p2}, Lgts;-><init>(I)V

    .line 263
    .line 264
    .line 265
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 266
    .line 267
    .line 268
    move-result-object p0

    .line 269
    new-instance p1, Lgja;

    .line 270
    .line 271
    const/16 p2, 0x10

    .line 272
    .line 273
    invoke-direct {p1, p2}, Lgja;-><init>(I)V

    .line 274
    .line 275
    .line 276
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    check-cast p0, Lwyx;

    .line 285
    .line 286
    return-object p0
.end method
