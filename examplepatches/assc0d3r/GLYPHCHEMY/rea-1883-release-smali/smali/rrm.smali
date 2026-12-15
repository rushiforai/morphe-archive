.class public final Lrrm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrri;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:Lrxd;

.field private final d:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/BuiltinThemePackage"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrrm;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;Lrxd;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrrm;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lrrm;->c:Lrxd;

    .line 7
    .line 8
    iput-object p3, p0, Lrrm;->d:Ljava/lang/String;

    .line 9
    .line 10
    return-void
.end method

.method public static e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Lrrm;
    .locals 10

    .line 1
    const/4 v1, 0x0

    .line 2
    :try_start_0
    sget-object v0, Lrrh;->a:Lxhg;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 3
    .line 4
    :try_start_1
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const-string v2, "theme/"

    .line 9
    .line 10
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-virtual {v2, v0}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    .line 19
    .line 20
    .line 21
    move-result-object v2
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 22
    :try_start_2
    sget-object v0, Lrxd;->a:Lrxd;

    .line 23
    .line 24
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    invoke-static {}, Laawt;->a()Laawt;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    invoke-virtual {v0, v2, v3}, Laavo;->F(Ljava/io/InputStream;Laawt;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 33
    .line 34
    .line 35
    if-eqz v2, :cond_0

    .line 36
    .line 37
    :try_start_3
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_0
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1

    .line 38
    .line 39
    .line 40
    :cond_0
    move-object v4, p1

    .line 41
    goto :goto_1

    .line 42
    :catchall_0
    move-exception v0

    .line 43
    move-object v3, v0

    .line 44
    if-eqz v2, :cond_1

    .line 45
    .line 46
    :try_start_4
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :catchall_1
    move-exception v0

    .line 51
    :try_start_5
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 52
    .line 53
    .line 54
    :cond_1
    :goto_0
    throw v3
    :try_end_5
    .catch Laaya; {:try_start_5 .. :try_end_5} :catch_0
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1

    .line 55
    :catch_0
    move-exception v0

    .line 56
    move-object p0, v0

    .line 57
    move-object v4, p1

    .line 58
    goto/16 :goto_4

    .line 59
    .line 60
    :catch_1
    move-exception v0

    .line 61
    move-object v9, v0

    .line 62
    sget-object v0, Lrrm;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    const/16 v7, 0x5b

    .line 69
    .line 70
    const-string v8, "BuiltinThemePackage.java"

    .line 71
    .line 72
    const-string v3, "Failed to read metadata: %s"

    .line 73
    .line 74
    const-string v5, "com/google/android/libraries/inputmethod/theme/inflater/BuiltinThemePackage"

    .line 75
    .line 76
    const-string v6, "readThemePackageMetadata"

    .line 77
    .line 78
    move-object v4, p1

    .line 79
    invoke-static/range {v2 .. v9}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 80
    .line 81
    .line 82
    move-object v0, v1

    .line 83
    :goto_1
    if-eqz v0, :cond_6

    .line 84
    .line 85
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    const v1, 0x7f03000a

    .line 90
    .line 91
    .line 92
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    array-length v1, p1

    .line 97
    and-int/lit8 v2, v1, 0x1

    .line 98
    .line 99
    if-nez v2, :cond_7

    .line 100
    .line 101
    shr-int/lit8 v2, v1, 0x1

    .line 102
    .line 103
    new-instance v3, Lazo;

    .line 104
    .line 105
    invoke-direct {v3, v2}, Lbar;-><init>(I)V

    .line 106
    .line 107
    .line 108
    const/4 v2, 0x0

    .line 109
    :goto_2
    if-ge v2, v1, :cond_2

    .line 110
    .line 111
    aget-object v5, p1, v2

    .line 112
    .line 113
    add-int/lit8 v6, v2, 0x1

    .line 114
    .line 115
    aget-object v6, p1, v6

    .line 116
    .line 117
    invoke-interface {v3, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    add-int/lit8 v2, v2, 0x2

    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_2
    invoke-interface {v3, p2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    check-cast p1, Ljava/lang/String;

    .line 128
    .line 129
    const-string p2, ""

    .line 130
    .line 131
    if-nez p1, :cond_3

    .line 132
    .line 133
    move-object p1, p2

    .line 134
    :cond_3
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    if-nez v1, :cond_4

    .line 139
    .line 140
    invoke-virtual {v0}, Laawz;->O()V

    .line 141
    .line 142
    .line 143
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 144
    .line 145
    check-cast v1, Lrxd;

    .line 146
    .line 147
    sget-object v2, Lrxd;->a:Lrxd;

    .line 148
    .line 149
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    iget v2, v1, Lrxd;->b:I

    .line 153
    .line 154
    or-int/lit8 v2, v2, 0x2

    .line 155
    .line 156
    iput v2, v1, Lrxd;->b:I

    .line 157
    .line 158
    iput-object p1, v1, Lrxd;->f:Ljava/lang/String;

    .line 159
    .line 160
    :cond_4
    new-instance v1, Lrrm;

    .line 161
    .line 162
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    check-cast p1, Lrxd;

    .line 167
    .line 168
    const-string v0, "theme_package_metadata_"

    .line 169
    .line 170
    invoke-virtual {v4, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 171
    .line 172
    .line 173
    move-result v0

    .line 174
    if-eqz v0, :cond_5

    .line 175
    .line 176
    const/16 v0, 0x17

    .line 177
    .line 178
    invoke-virtual {v4, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    goto :goto_3

    .line 183
    :cond_5
    sget-object v0, Lrrm;->a:Lxhg;

    .line 184
    .line 185
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    check-cast v0, Lxhd;

    .line 190
    .line 191
    const/16 v2, 0x48

    .line 192
    .line 193
    const-string v3, "BuiltinThemePackage.java"

    .line 194
    .line 195
    const-string v5, "com/google/android/libraries/inputmethod/theme/inflater/BuiltinThemePackage"

    .line 196
    .line 197
    const-string v6, "createCacheKey"

    .line 198
    .line 199
    invoke-interface {v0, v5, v6, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    check-cast v0, Lxhd;

    .line 204
    .line 205
    const-string v2, "Unexpected metadata name: %s"

    .line 206
    .line 207
    invoke-interface {v0, v2, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 208
    .line 209
    .line 210
    move-object v0, v4

    .line 211
    :goto_3
    sget-object v2, Lrrh;->a:Lxhg;

    .line 212
    .line 213
    const-string v2, "builtin_"

    .line 214
    .line 215
    invoke-static {v0, v2, p2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object p2

    .line 219
    invoke-direct {v1, p0, p1, p2}, Lrrm;-><init>(Landroid/content/Context;Lrxd;Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    :cond_6
    return-object v1

    .line 223
    :cond_7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 224
    .line 225
    const-string p1, "array size should be multiple of 2."

    .line 226
    .line 227
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 228
    .line 229
    .line 230
    throw p0

    .line 231
    :catch_2
    move-exception v0

    .line 232
    move-object v4, p1

    .line 233
    move-object p0, v0

    .line 234
    :goto_4
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object p1

    .line 238
    new-instance p2, Ljava/lang/IllegalStateException;

    .line 239
    .line 240
    const-string v0, "Invalid pb file in assets: "

    .line 241
    .line 242
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 243
    .line 244
    .line 245
    move-result-object p1

    .line 246
    invoke-direct {p2, p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 247
    .line 248
    .line 249
    throw p2
.end method

.method public static f(Landroid/content/Context;Ljava/util/List;Lrwu;)Lrwu;
    .locals 1

    .line 1
    const-string v0, "BuiltinThemePackage.readStyleSheet"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p2}, Laaxe;->q()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object p2

    .line 10
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/lang/String;

    .line 25
    .line 26
    invoke-static {p0, p2, v0}, Lrvl;->n(Landroid/content/Context;Laawz;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lrwu;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 37
    .line 38
    .line 39
    return-object p0

    .line 40
    :catchall_0
    move-exception p0

    .line 41
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 42
    .line 43
    .line 44
    throw p0
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/String;II)Landroid/graphics/Bitmap;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final b(Ljava/util/Set;Lrwu;)Lrwu;
    .locals 1

    .line 1
    iget-object v0, p0, Lrrm;->b:Landroid/content/Context;

    .line 2
    .line 3
    iget-object p0, p0, Lrrm;->c:Lrxd;

    .line 4
    .line 5
    invoke-static {v0, p0, p1}, Lpjh;->bz(Landroid/content/Context;Lrxd;Ljava/util/Set;)Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {v0, p0, p2}, Lrrm;->f(Landroid/content/Context;Ljava/util/List;Lrwu;)Lrwu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final c()Lrxd;
    .locals 0

    .line 1
    iget-object p0, p0, Lrrm;->c:Lrxd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lrrm;->d:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
