.class public final synthetic Lnit;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lactd;Lgkp;Lgkd;I)V
    .locals 0

    .line 1
    iput p4, p0, Lnit;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnit;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnit;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lnit;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lnit;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnit;->a:Ljava/lang/Object;

    iput-object p2, p0, Lnit;->b:Ljava/lang/Object;

    iput-object p3, p0, Lnit;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lqfy;Landroid/content/Context;Lqfx;I)V
    .locals 0

    .line 14
    iput p4, p0, Lnit;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnit;->c:Ljava/lang/Object;

    iput-object p2, p0, Lnit;->a:Ljava/lang/Object;

    iput-object p3, p0, Lnit;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lnit;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lnit;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v0, Ltte;

    .line 17
    .line 18
    iget-object v0, v0, Ltte;->a:Lucg;

    .line 19
    .line 20
    invoke-virtual {v0}, Lucg;->C()Lya;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sget-object v1, Lttp;->a:Lttp;

    .line 25
    .line 26
    const-class v1, Llcs;

    .line 27
    .line 28
    new-instance v6, Landroid/os/Bundle;

    .line 29
    .line 30
    invoke-virtual {v1}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    invoke-direct {v6, v1}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 35
    .line 36
    .line 37
    const-string v1, "key"

    .line 38
    .line 39
    iget-object v2, p0, Lnit;->b:Ljava/lang/Object;

    .line 40
    .line 41
    const-string v3, "java.lang.String"

    .line 42
    .line 43
    sget-object v4, Lttp;->b:Llcs;

    .line 44
    .line 45
    invoke-static {v3}, Llct;->a(Ljava/lang/String;)Llct;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    invoke-interface {v4, v6, v1, v2, v3}, Llcs;->c(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V

    .line 50
    .line 51
    .line 52
    const-string v1, "value"

    .line 53
    .line 54
    iget-object p0, p0, Lnit;->c:Ljava/lang/Object;

    .line 55
    .line 56
    const-string v2, "java.lang.String"

    .line 57
    .line 58
    invoke-static {v2}, Llct;->a(Ljava/lang/String;)Llct;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    invoke-interface {v4, v6, v1, p0, v2}, Llcs;->c(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V

    .line 63
    .line 64
    .line 65
    const-string p0, "java.lang.Void"

    .line 66
    .line 67
    invoke-static {p0}, Llct;->a(Ljava/lang/String;)Llct;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    new-instance v7, Llce;

    .line 72
    .line 73
    invoke-direct {v7, v4, p0}, Llce;-><init>(Llcs;Llct;)V

    .line 74
    .line 75
    .line 76
    iget-object p0, v0, Lya;->a:Ljava/lang/Object;

    .line 77
    .line 78
    iget-object v8, v7, Llce;->c:Lyco;

    .line 79
    .line 80
    check-cast p0, Llbv;

    .line 81
    .line 82
    invoke-virtual {p0}, Llbv;->a()Llcd;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    const-wide v3, -0x3098796f114221f1L    # -3.325297910010015E74

    .line 87
    .line 88
    .line 89
    .line 90
    .line 91
    const/4 v5, 0x5

    .line 92
    invoke-virtual/range {v2 .. v8}, Llcd;->p(JILandroid/os/Bundle;Llce;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    return-object v8

    .line 96
    :cond_0
    iget-object v0, p0, Lnit;->b:Ljava/lang/Object;

    .line 97
    .line 98
    iget-object v1, p0, Lnit;->a:Ljava/lang/Object;

    .line 99
    .line 100
    new-instance v2, Lgkv;

    .line 101
    .line 102
    iget-object p0, p0, Lnit;->c:Ljava/lang/Object;

    .line 103
    .line 104
    const/4 v3, 0x5

    .line 105
    invoke-direct {v2, p0, v1, v0, v3}, Lgkv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    check-cast p0, Lqfy;

    .line 109
    .line 110
    iget-object p0, p0, Lqfy;->f:Lyce;

    .line 111
    .line 112
    invoke-interface {p0, v2}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 113
    .line 114
    .line 115
    move-result-object v8

    .line 116
    return-object v8

    .line 117
    :cond_1
    iget-object v0, p0, Lnit;->a:Ljava/lang/Object;

    .line 118
    .line 119
    new-instance v8, Ljava/io/File;

    .line 120
    .line 121
    new-instance v1, Ljava/io/File;

    .line 122
    .line 123
    new-instance v2, Ljava/io/File;

    .line 124
    .line 125
    check-cast v0, Landroid/content/Context;

    .line 126
    .line 127
    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    iget-object v3, p0, Lnit;->b:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast v3, Ljava/lang/String;

    .line 134
    .line 135
    invoke-direct {v2, v0, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    iget-object p0, p0, Lnit;->c:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Ljava/lang/String;

    .line 141
    .line 142
    invoke-direct {v1, v2, p0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    invoke-static {v1}, Lnzx;->a(Ljava/io/File;)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    invoke-direct {v8, p0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    return-object v8

    .line 153
    :cond_2
    iget-object v0, p0, Lnit;->c:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast v0, Lgjj;

    .line 156
    .line 157
    invoke-virtual {v0}, Lgjj;->a()Ljava/lang/Boolean;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 162
    .line 163
    .line 164
    move-result v0

    .line 165
    iget-object v1, p0, Lnit;->a:Ljava/lang/Object;

    .line 166
    .line 167
    iget-object p0, p0, Lnit;->b:Ljava/lang/Object;

    .line 168
    .line 169
    if-eqz v0, :cond_3

    .line 170
    .line 171
    invoke-static {p0, v1}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 172
    .line 173
    .line 174
    move-result-object v8

    .line 175
    goto :goto_2

    .line 176
    :cond_3
    invoke-static {v1, p0}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 177
    .line 178
    .line 179
    move-result-object v8

    .line 180
    goto :goto_2

    .line 181
    :cond_4
    iget-object v0, p0, Lnit;->b:Ljava/lang/Object;

    .line 182
    .line 183
    iget-object v1, p0, Lnit;->a:Ljava/lang/Object;

    .line 184
    .line 185
    monitor-enter v1

    .line 186
    :try_start_0
    move-object v2, v1

    .line 187
    check-cast v2, Lniu;

    .line 188
    .line 189
    iget-object v2, v2, Lniu;->b:Lbar;

    .line 190
    .line 191
    invoke-virtual {v2, v0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    check-cast v0, Lwze;

    .line 196
    .line 197
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 198
    const/4 v8, 0x0

    .line 199
    if-eqz v0, :cond_7

    .line 200
    .line 201
    invoke-virtual {v0}, Lwze;->js()Lxaf;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 210
    .line 211
    .line 212
    move-result v2

    .line 213
    if-eqz v2, :cond_7

    .line 214
    .line 215
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object v2

    .line 219
    check-cast v2, Ljava/util/Map$Entry;

    .line 220
    .line 221
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v3

    .line 225
    check-cast v3, Lwze;

    .line 226
    .line 227
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 228
    .line 229
    .line 230
    move-result-object v3

    .line 231
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 232
    .line 233
    .line 234
    move-result-object v3

    .line 235
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 236
    .line 237
    .line 238
    move-result v4

    .line 239
    if-eqz v4, :cond_5

    .line 240
    .line 241
    iget-object v4, p0, Lnit;->c:Ljava/lang/Object;

    .line 242
    .line 243
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v5

    .line 247
    check-cast v5, Ljava/util/Map$Entry;

    .line 248
    .line 249
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v6

    .line 253
    check-cast v6, Ljava/lang/String;

    .line 254
    .line 255
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v5

    .line 259
    check-cast v5, Ljava/lang/String;

    .line 260
    .line 261
    const-string v7, "<unregistered>"

    .line 262
    .line 263
    invoke-static {v4, v6, v7}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v4

    .line 267
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 268
    .line 269
    .line 270
    move-result v4

    .line 271
    if-eqz v4, :cond_6

    .line 272
    .line 273
    goto :goto_1

    .line 274
    :cond_5
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v2

    .line 278
    check-cast v2, Ljava/lang/String;

    .line 279
    .line 280
    move-object v3, v1

    .line 281
    check-cast v3, Lniu;

    .line 282
    .line 283
    iget-object v3, v3, Lniu;->a:Lnjj;

    .line 284
    .line 285
    invoke-virtual {v3, v2}, Lnjj;->b(Ljava/lang/String;)Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    if-eqz v2, :cond_6

    .line 290
    .line 291
    move-object v8, v2

    .line 292
    goto :goto_2

    .line 293
    :cond_6
    goto :goto_0

    .line 294
    :cond_7
    :goto_2
    return-object v8

    .line 295
    :goto_3
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 296
    throw p0

    .line 297
    :catchall_0
    move-exception v0

    .line 298
    move-object p0, v0

    .line 299
    goto :goto_3
.end method
