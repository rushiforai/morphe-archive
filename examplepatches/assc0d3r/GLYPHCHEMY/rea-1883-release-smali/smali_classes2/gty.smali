.class public final Lgty;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lona;

.field static final b:Lona;

.field public static final c:Lxaf;

.field private static final d:Lxhg;


# instance fields
.field private final e:Landroid/content/Context;

.field private final f:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/image/WhatsAppWebpConverter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgty;->d:Lxhg;

    .line 8
    .line 9
    sget-object v0, Labyq;->a:Labyq;

    .line 10
    .line 11
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v1, Labyq;

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    iput v2, v1, Labyq;->i:I

    .line 24
    .line 25
    iget v3, v1, Labyq;->b:I

    .line 26
    .line 27
    or-int/lit16 v3, v3, 0x200

    .line 28
    .line 29
    iput v3, v1, Labyq;->b:I

    .line 30
    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v1, Labyq;

    .line 37
    .line 38
    iget v3, v1, Labyq;->b:I

    .line 39
    .line 40
    or-int/lit8 v3, v3, 0x20

    .line 41
    .line 42
    iput v3, v1, Labyq;->b:I

    .line 43
    .line 44
    iput-boolean v2, v1, Labyq;->f:Z

    .line 45
    .line 46
    invoke-virtual {v0}, Laawz;->O()V

    .line 47
    .line 48
    .line 49
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 50
    .line 51
    check-cast v1, Labyq;

    .line 52
    .line 53
    iget v3, v1, Labyq;->b:I

    .line 54
    .line 55
    or-int/lit16 v3, v3, 0x80

    .line 56
    .line 57
    iput v3, v1, Labyq;->b:I

    .line 58
    .line 59
    const/high16 v3, 0x428c0000    # 70.0f

    .line 60
    .line 61
    iput v3, v1, Labyq;->g:F

    .line 62
    .line 63
    invoke-virtual {v0}, Laawz;->O()V

    .line 64
    .line 65
    .line 66
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 67
    .line 68
    check-cast v1, Labyq;

    .line 69
    .line 70
    iget v3, v1, Labyq;->b:I

    .line 71
    .line 72
    or-int/lit16 v3, v3, 0x100

    .line 73
    .line 74
    iput v3, v1, Labyq;->b:I

    .line 75
    .line 76
    const/4 v3, 0x5

    .line 77
    iput v3, v1, Labyq;->h:I

    .line 78
    .line 79
    sget-object v1, Lnie;->b:Lnie;

    .line 80
    .line 81
    const-wide/16 v3, 0x64

    .line 82
    .line 83
    invoke-virtual {v1, v3, v4}, Lnie;->a(J)J

    .line 84
    .line 85
    .line 86
    move-result-wide v3

    .line 87
    long-to-int v1, v3

    .line 88
    invoke-virtual {v0}, Laawz;->O()V

    .line 89
    .line 90
    .line 91
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 92
    .line 93
    check-cast v3, Labyq;

    .line 94
    .line 95
    iget v4, v3, Labyq;->c:I

    .line 96
    .line 97
    or-int/lit8 v4, v4, 0x4

    .line 98
    .line 99
    iput v4, v3, Labyq;->c:I

    .line 100
    .line 101
    iput v1, v3, Labyq;->k:I

    .line 102
    .line 103
    sget-object v1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 104
    .line 105
    invoke-virtual {v0}, Laawz;->O()V

    .line 106
    .line 107
    .line 108
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 109
    .line 110
    check-cast v1, Labyq;

    .line 111
    .line 112
    iget v3, v1, Labyq;->c:I

    .line 113
    .line 114
    const/4 v4, 0x2

    .line 115
    or-int/2addr v3, v4

    .line 116
    iput v3, v1, Labyq;->c:I

    .line 117
    .line 118
    const/16 v3, 0x3a98

    .line 119
    .line 120
    iput v3, v1, Labyq;->j:I

    .line 121
    .line 122
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    check-cast v0, Labyq;

    .line 127
    .line 128
    const-string v1, "webp_sticker_static_options"

    .line 129
    .line 130
    invoke-static {v1, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    sput-object v0, Lgty;->a:Lona;

    .line 135
    .line 136
    sget-object v0, Labyq;->a:Labyq;

    .line 137
    .line 138
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    invoke-virtual {v0}, Laawz;->O()V

    .line 143
    .line 144
    .line 145
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 146
    .line 147
    check-cast v1, Labyq;

    .line 148
    .line 149
    iput v2, v1, Labyq;->i:I

    .line 150
    .line 151
    iget v5, v1, Labyq;->b:I

    .line 152
    .line 153
    or-int/lit16 v5, v5, 0x200

    .line 154
    .line 155
    iput v5, v1, Labyq;->b:I

    .line 156
    .line 157
    invoke-virtual {v0}, Laawz;->O()V

    .line 158
    .line 159
    .line 160
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 161
    .line 162
    check-cast v1, Labyq;

    .line 163
    .line 164
    iget v5, v1, Labyq;->b:I

    .line 165
    .line 166
    or-int/lit8 v5, v5, 0x20

    .line 167
    .line 168
    iput v5, v1, Labyq;->b:I

    .line 169
    .line 170
    iput-boolean v2, v1, Labyq;->f:Z

    .line 171
    .line 172
    invoke-virtual {v0}, Laawz;->O()V

    .line 173
    .line 174
    .line 175
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 176
    .line 177
    check-cast v1, Labyq;

    .line 178
    .line 179
    iget v2, v1, Labyq;->b:I

    .line 180
    .line 181
    or-int/lit16 v2, v2, 0x80

    .line 182
    .line 183
    iput v2, v1, Labyq;->b:I

    .line 184
    .line 185
    const/high16 v2, 0x41c80000    # 25.0f

    .line 186
    .line 187
    iput v2, v1, Labyq;->g:F

    .line 188
    .line 189
    invoke-virtual {v0}, Laawz;->O()V

    .line 190
    .line 191
    .line 192
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 193
    .line 194
    check-cast v1, Labyq;

    .line 195
    .line 196
    iget v2, v1, Labyq;->b:I

    .line 197
    .line 198
    or-int/lit16 v2, v2, 0x100

    .line 199
    .line 200
    iput v2, v1, Labyq;->b:I

    .line 201
    .line 202
    iput v4, v1, Labyq;->h:I

    .line 203
    .line 204
    invoke-virtual {v0}, Laawz;->O()V

    .line 205
    .line 206
    .line 207
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 208
    .line 209
    check-cast v1, Labyq;

    .line 210
    .line 211
    iget v2, v1, Labyq;->b:I

    .line 212
    .line 213
    or-int/2addr v2, v4

    .line 214
    iput v2, v1, Labyq;->b:I

    .line 215
    .line 216
    const/16 v2, 0x9

    .line 217
    .line 218
    iput v2, v1, Labyq;->d:I

    .line 219
    .line 220
    invoke-virtual {v0}, Laawz;->O()V

    .line 221
    .line 222
    .line 223
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 224
    .line 225
    check-cast v1, Labyq;

    .line 226
    .line 227
    iget v2, v1, Labyq;->b:I

    .line 228
    .line 229
    or-int/lit8 v2, v2, 0x4

    .line 230
    .line 231
    iput v2, v1, Labyq;->b:I

    .line 232
    .line 233
    const/16 v2, 0x11

    .line 234
    .line 235
    iput v2, v1, Labyq;->e:I

    .line 236
    .line 237
    sget-object v1, Lnie;->b:Lnie;

    .line 238
    .line 239
    const-wide/16 v5, 0x1f4

    .line 240
    .line 241
    invoke-virtual {v1, v5, v6}, Lnie;->a(J)J

    .line 242
    .line 243
    .line 244
    move-result-wide v1

    .line 245
    long-to-int v1, v1

    .line 246
    invoke-virtual {v0}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v2, Labyq;

    .line 252
    .line 253
    iget v5, v2, Labyq;->c:I

    .line 254
    .line 255
    or-int/lit8 v5, v5, 0x4

    .line 256
    .line 257
    iput v5, v2, Labyq;->c:I

    .line 258
    .line 259
    iput v1, v2, Labyq;->k:I

    .line 260
    .line 261
    sget-object v1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 262
    .line 263
    invoke-virtual {v0}, Laawz;->O()V

    .line 264
    .line 265
    .line 266
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 267
    .line 268
    check-cast v1, Labyq;

    .line 269
    .line 270
    iget v2, v1, Labyq;->c:I

    .line 271
    .line 272
    or-int/2addr v2, v4

    .line 273
    iput v2, v1, Labyq;->c:I

    .line 274
    .line 275
    iput v3, v1, Labyq;->j:I

    .line 276
    .line 277
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    check-cast v0, Labyq;

    .line 282
    .line 283
    const-string v1, "webp_sticker_animated_options"

    .line 284
    .line 285
    invoke-static {v1, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 286
    .line 287
    .line 288
    move-result-object v0

    .line 289
    sput-object v0, Lgty;->b:Lona;

    .line 290
    .line 291
    const-string v0, "image/png"

    .line 292
    .line 293
    const-string v1, "image/gif"

    .line 294
    .line 295
    const-string v2, "image/jpeg"

    .line 296
    .line 297
    invoke-static {v2, v0, v1}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 298
    .line 299
    .line 300
    move-result-object v0

    .line 301
    sput-object v0, Lgty;->c:Lxaf;

    .line 302
    .line 303
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgty;->e:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lgty;->f:Lqhw;

    .line 7
    .line 8
    return-void
.end method

.method public static b(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 2

    .line 1
    invoke-static {p0}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "com.whatsapp"

    .line 6
    .line 7
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    const-string v1, "com.whatsapp.w4b"

    .line 14
    .line 15
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    :cond_0
    if-nez v0, :cond_1

    .line 23
    .line 24
    const/4 p0, 0x0

    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const-string v0, "image/webp.wasticker"

    .line 27
    .line 28
    invoke-static {p0, v0}, Lodi;->r(Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;)Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    :goto_0
    return p0
.end method

.method private final c(Ljava/io/File;ZLjava/lang/String;)Ljava/io/File;
    .locals 21

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move-object/from16 v0, p0

    .line 4
    .line 5
    iget-object v0, v0, Lgty;->e:Landroid/content/Context;

    .line 6
    .line 7
    const-string v2, "image/webp.wasticker"

    .line 8
    .line 9
    invoke-static {v2}, Lsld;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    move-object/from16 v3, p3

    .line 14
    .line 15
    invoke-static {v0, v3, v2}, Lgtv;->b(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    :try_start_0
    sget-object v0, Lgty;->b:Lona;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    sget-object v0, Lgty;->a:Lona;

    .line 25
    .line 26
    :goto_0
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Labyq;

    .line 31
    .line 32
    move-object v3, v0

    .line 33
    new-instance v0, Lyzp;

    .line 34
    .line 35
    invoke-direct {v0}, Lyzp;-><init>()V

    .line 36
    .line 37
    .line 38
    const-string v4, "file"

    .line 39
    .line 40
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_6
    .catch Ljava/lang/Error; {:try_start_0 .. :try_end_0} :catch_5

    .line 41
    .line 42
    .line 43
    const/4 v4, 0x0

    .line 44
    :try_start_1
    const-string v5, "file"

    .line 45
    .line 46
    invoke-static {v1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    new-instance v5, Ljava/io/BufferedInputStream;

    .line 50
    .line 51
    new-instance v6, Ljava/io/FileInputStream;

    .line 52
    .line 53
    invoke-direct {v6, v1}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 54
    .line 55
    .line 56
    invoke-direct {v5, v6}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_6
    .catch Ljava/lang/Error; {:try_start_1 .. :try_end_1} :catch_5

    .line 57
    .line 58
    .line 59
    :try_start_2
    invoke-interface {v0, v5}, Lyzu;->b(Ljava/io/InputStream;)Lyzs;

    .line 60
    .line 61
    .line 62
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 63
    :try_start_3
    invoke-static {v5, v4}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_6
    .catch Ljava/lang/Error; {:try_start_3 .. :try_end_3} :catch_5

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :catchall_0
    move-exception v0

    .line 68
    move-object v6, v0

    .line 69
    :try_start_4
    throw v6
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 70
    :catchall_1
    move-exception v0

    .line 71
    :try_start_5
    invoke-static {v5, v6}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 72
    .line 73
    .line 74
    throw v0
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_6
    .catch Ljava/lang/Error; {:try_start_5 .. :try_end_5} :catch_5

    .line 75
    :catch_0
    move-object v0, v4

    .line 76
    :goto_1
    const/4 v6, 0x1

    .line 77
    if-eqz v0, :cond_1c

    .line 78
    .line 79
    :try_start_6
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    new-instance v7, Ljava/lang/String;
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_6
    .catch Ljava/lang/Error; {:try_start_6 .. :try_end_6} :catch_5

    .line 84
    .line 85
    :try_start_7
    sget-object v8, Lddc;->a:Lcsv;

    .line 86
    .line 87
    new-instance v8, Lddi;

    .line 88
    .line 89
    invoke-direct {v8}, Lddi;-><init>()V

    .line 90
    .line 91
    .line 92
    const-string v9, "http://ns.adobe.com/photoshop/1.0/"

    .line 93
    .line 94
    const-string v10, "DateCreated"

    .line 95
    .line 96
    iget-object v11, v0, Lyzs;->a:Lj$/time/Instant;

    .line 97
    .line 98
    sget-object v12, Lj$/time/temporal/ChronoUnit;->SECONDS:Lj$/time/temporal/ChronoUnit;

    .line 99
    .line 100
    invoke-virtual {v11, v12}, Lj$/time/Instant;->truncatedTo(Lj$/time/temporal/TemporalUnit;)Lj$/time/Instant;

    .line 101
    .line 102
    .line 103
    move-result-object v11

    .line 104
    sget-object v12, Lj$/time/ZoneOffset;->UTC:Lj$/time/ZoneOffset;

    .line 105
    .line 106
    invoke-virtual {v11, v12}, Lj$/time/Instant;->atOffset(Lj$/time/ZoneOffset;)Lj$/time/OffsetDateTime;

    .line 107
    .line 108
    .line 109
    move-result-object v11

    .line 110
    sget-object v12, Lj$/time/format/DateTimeFormatter;->ISO_DATE_TIME:Lj$/time/format/DateTimeFormatter;

    .line 111
    .line 112
    invoke-virtual {v11, v12}, Lj$/time/OffsetDateTime;->format(Lj$/time/format/DateTimeFormatter;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v11

    .line 116
    invoke-virtual {v8, v9, v10, v11}, Lddi;->d(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    const-string v9, "http://ns.adobe.com/photoshop/1.0/"

    .line 120
    .line 121
    const-string v10, "Credit"

    .line 122
    .line 123
    iget-object v0, v0, Lyzs;->b:Lyzr;

    .line 124
    .line 125
    iget-object v11, v0, Lyzr;->e:Ljava/lang/String;

    .line 126
    .line 127
    invoke-virtual {v8, v9, v10, v11}, Lddi;->d(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    const-string v9, "http://iptc.org/std/Iptc4xmpExt/2008-02-29/"

    .line 131
    .line 132
    const-string v10, "DigitalSourceType"

    .line 133
    .line 134
    iget-object v0, v0, Lyzr;->d:Ljava/lang/String;

    .line 135
    .line 136
    invoke-virtual {v8, v9, v10, v0}, Lddi;->d(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_7
    .catch Ldda; {:try_start_7 .. :try_end_7} :catch_4
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_6
    .catch Ljava/lang/Error; {:try_start_7 .. :try_end_7} :catch_5

    .line 137
    .line 138
    .line 139
    :try_start_8
    new-instance v11, Lddv;

    .line 140
    .line 141
    invoke-direct {v11}, Lddv;-><init>()V

    .line 142
    .line 143
    .line 144
    const/16 v0, 0x40

    .line 145
    .line 146
    invoke-virtual {v11, v0, v6}, Ldds;->e(IZ)V

    .line 147
    .line 148
    .line 149
    const/16 v0, 0x10

    .line 150
    .line 151
    const/4 v14, 0x0

    .line 152
    invoke-virtual {v11, v0, v14}, Ldds;->e(IZ)V

    .line 153
    .line 154
    .line 155
    const/16 v15, 0x20

    .line 156
    .line 157
    invoke-virtual {v11, v15, v6}, Ldds;->e(IZ)V

    .line 158
    .line 159
    .line 160
    new-instance v9, Ljava/io/ByteArrayOutputStream;

    .line 161
    .line 162
    const/16 v10, 0x800

    .line 163
    .line 164
    invoke-direct {v9, v10}, Ljava/io/ByteArrayOutputStream;-><init>(I)V

    .line 165
    .line 166
    .line 167
    const/16 v10, 0x2000

    .line 168
    .line 169
    invoke-virtual {v11, v10}, Ldds;->g(I)Z

    .line 170
    .line 171
    .line 172
    move-result v10

    .line 173
    if-eqz v10, :cond_1

    .line 174
    .line 175
    iget-object v10, v8, Lddi;->a:Lddl;

    .line 176
    .line 177
    invoke-virtual {v10}, Lddl;->r()V

    .line 178
    .line 179
    .line 180
    :cond_1
    sget v10, Lddo;->b:I
    :try_end_8
    .catch Ldda; {:try_start_8 .. :try_end_8} :catch_3
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_6
    .catch Ljava/lang/Error; {:try_start_8 .. :try_end_8} :catch_5

    .line 181
    .line 182
    :try_start_9
    new-instance v12, Lddd;

    .line 183
    .line 184
    invoke-direct {v12, v9}, Lddd;-><init>(Ljava/io/OutputStream;)V

    .line 185
    .line 186
    .line 187
    new-instance v10, Ljava/io/OutputStreamWriter;

    .line 188
    .line 189
    invoke-virtual {v11}, Lddv;->b()Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object v13

    .line 193
    invoke-direct {v10, v12, v13}, Ljava/io/OutputStreamWriter;-><init>(Ljava/io/OutputStream;Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    iget v10, v11, Lddv;->b:I

    .line 197
    .line 198
    new-instance v13, Ljava/io/OutputStreamWriter;

    .line 199
    .line 200
    const/16 p0, 0x2

    .line 201
    .line 202
    invoke-virtual {v11}, Lddv;->b()Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v5

    .line 206
    invoke-direct {v13, v12, v5}, Ljava/io/OutputStreamWriter;-><init>(Ljava/io/OutputStream;Ljava/lang/String;)V

    .line 207
    .line 208
    .line 209
    invoke-virtual {v11}, Lddv;->c()Z

    .line 210
    .line 211
    .line 212
    move-result v5

    .line 213
    invoke-virtual {v11}, Lddv;->h()Z

    .line 214
    .line 215
    .line 216
    move-result v16

    .line 217
    or-int v5, v5, v16

    .line 218
    .line 219
    if-eq v6, v5, :cond_2

    .line 220
    .line 221
    move-object v5, v9

    .line 222
    move-object v9, v12

    .line 223
    move v12, v6

    .line 224
    goto :goto_2

    .line 225
    :cond_2
    move-object v5, v9

    .line 226
    move-object v9, v12

    .line 227
    move/from16 v12, p0

    .line 228
    .line 229
    :goto_2
    const/16 v6, 0x200

    .line 230
    .line 231
    invoke-virtual {v11, v6}, Ldds;->g(I)Z

    .line 232
    .line 233
    .line 234
    move-result v16

    .line 235
    const/16 v6, 0x67

    .line 236
    .line 237
    const/16 v4, 0x100

    .line 238
    .line 239
    if-eqz v16, :cond_4

    .line 240
    .line 241
    invoke-virtual {v11, v0}, Ldds;->g(I)Z

    .line 242
    .line 243
    .line 244
    move-result v16

    .line 245
    invoke-virtual {v11, v4}, Ldds;->g(I)Z

    .line 246
    .line 247
    .line 248
    move-result v4

    .line 249
    or-int v16, v16, v4

    .line 250
    .line 251
    if-nez v16, :cond_3

    .line 252
    .line 253
    iget v4, v11, Lddv;->b:I

    .line 254
    .line 255
    add-int/lit8 v16, v12, -0x1

    .line 256
    .line 257
    and-int v4, v4, v16

    .line 258
    .line 259
    if-eqz v4, :cond_a

    .line 260
    .line 261
    new-instance v0, Ldda;

    .line 262
    .line 263
    const-string v1, "Exact size must be a multiple of the Unicode element"

    .line 264
    .line 265
    invoke-direct {v0, v1, v6}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 266
    .line 267
    .line 268
    throw v0

    .line 269
    :cond_3
    new-instance v0, Ldda;

    .line 270
    .line 271
    const-string v1, "Inconsistent options for exact size serialize"

    .line 272
    .line 273
    invoke-direct {v0, v1, v6}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 274
    .line 275
    .line 276
    throw v0

    .line 277
    :cond_4
    invoke-virtual {v11, v15}, Ldds;->g(I)Z

    .line 278
    .line 279
    .line 280
    move-result v16

    .line 281
    if-eqz v16, :cond_5

    .line 282
    .line 283
    invoke-virtual {v11, v0}, Ldds;->g(I)Z

    .line 284
    .line 285
    .line 286
    move-result v10

    .line 287
    invoke-virtual {v11, v4}, Ldds;->g(I)Z

    .line 288
    .line 289
    .line 290
    move-result v4

    .line 291
    or-int/2addr v10, v4

    .line 292
    if-eqz v10, :cond_6

    .line 293
    .line 294
    new-instance v0, Ldda;

    .line 295
    .line 296
    const-string v1, "Inconsistent options for read-only packet"

    .line 297
    .line 298
    invoke-direct {v0, v1, v6}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 299
    .line 300
    .line 301
    throw v0

    .line 302
    :cond_5
    invoke-virtual {v11, v0}, Ldds;->g(I)Z

    .line 303
    .line 304
    .line 305
    move-result v16

    .line 306
    if-eqz v16, :cond_8

    .line 307
    .line 308
    invoke-virtual {v11, v4}, Ldds;->g(I)Z

    .line 309
    .line 310
    .line 311
    move-result v4

    .line 312
    if-nez v4, :cond_7

    .line 313
    .line 314
    :cond_6
    move v15, v14

    .line 315
    goto :goto_3

    .line 316
    :cond_7
    new-instance v0, Ldda;

    .line 317
    .line 318
    const-string v1, "Inconsistent options for non-packet serialize"

    .line 319
    .line 320
    invoke-direct {v0, v1, v6}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 321
    .line 322
    .line 323
    throw v0

    .line 324
    :cond_8
    if-nez v10, :cond_9

    .line 325
    .line 326
    shl-int/lit8 v10, v12, 0xb

    .line 327
    .line 328
    :cond_9
    invoke-virtual {v11, v4}, Ldds;->g(I)Z

    .line 329
    .line 330
    .line 331
    move-result v4

    .line 332
    if-eqz v4, :cond_a

    .line 333
    .line 334
    const-string v4, "http://ns.adobe.com/xap/1.0/"

    .line 335
    .line 336
    const-string v6, "Thumbnails"
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_2
    .catch Ldda; {:try_start_9 .. :try_end_9} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_6
    .catch Ljava/lang/Error; {:try_start_9 .. :try_end_9} :catch_5

    .line 337
    .line 338
    :try_start_a
    invoke-static {v4}, Lfhf;->aG(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    invoke-static {v4, v6}, Lfhf;->av(Ljava/lang/String;Ljava/lang/String;)Lddp;

    .line 342
    .line 343
    .line 344
    move-result-object v4

    .line 345
    iget-object v6, v8, Lddi;->a:Lddl;

    .line 346
    .line 347
    const/4 v15, 0x0

    .line 348
    invoke-static {v6, v4, v14, v15}, Lfhf;->ay(Lddl;Lddp;ZLddu;)Lddl;

    .line 349
    .line 350
    .line 351
    move-result-object v4
    :try_end_a
    .catch Ldda; {:try_start_a .. :try_end_a} :catch_1
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_6
    .catch Ljava/lang/Error; {:try_start_a .. :try_end_a} :catch_5

    .line 352
    if-nez v4, :cond_a

    .line 353
    .line 354
    :catch_1
    mul-int/lit16 v4, v12, 0x2710

    .line 355
    .line 356
    add-int/2addr v10, v4

    .line 357
    :cond_a
    move v15, v10

    .line 358
    :goto_3
    :try_start_b
    invoke-virtual {v11, v0}, Ldds;->g(I)Z

    .line 359
    .line 360
    .line 361
    move-result v4

    .line 362
    if-nez v4, :cond_b

    .line 363
    .line 364
    invoke-static {v14, v13, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 365
    .line 366
    .line 367
    const-string v4, "<?xpacket begin=\"\ufeff\" id=\"W5M0MpCehiHzreSzNTczkc9d\"?>"

    .line 368
    .line 369
    invoke-virtual {v13, v4}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 370
    .line 371
    .line 372
    invoke-static {v13, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 373
    .line 374
    .line 375
    :cond_b
    const/16 v4, 0x1000

    .line 376
    .line 377
    invoke-virtual {v11, v4}, Ldds;->g(I)Z

    .line 378
    .line 379
    .line 380
    move-result v6

    .line 381
    if-nez v6, :cond_c

    .line 382
    .line 383
    invoke-static {v14, v13, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 384
    .line 385
    .line 386
    const-string v6, "<x:xmpmeta xmlns:x=\"adobe:ns:meta/\" x:xmptk=\""

    .line 387
    .line 388
    invoke-virtual {v13, v6}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    invoke-static {}, Lddc;->a()Lddb;

    .line 392
    .line 393
    .line 394
    move-result-object v6

    .line 395
    iget-object v6, v6, Lddb;->a:Ljava/lang/String;

    .line 396
    .line 397
    invoke-virtual {v13, v6}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 398
    .line 399
    .line 400
    const-string v6, "\">"

    .line 401
    .line 402
    invoke-virtual {v13, v6}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 403
    .line 404
    .line 405
    invoke-static {v13, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 406
    .line 407
    .line 408
    const/4 v6, 0x1

    .line 409
    goto :goto_4

    .line 410
    :cond_c
    move v6, v14

    .line 411
    :goto_4
    invoke-static {v6, v13, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 412
    .line 413
    .line 414
    const-string v10, "<rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\">"

    .line 415
    .line 416
    invoke-virtual {v13, v10}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    invoke-static {v13, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 420
    .line 421
    .line 422
    const/16 v10, 0x80

    .line 423
    .line 424
    invoke-virtual {v11, v10}, Ldds;->g(I)Z

    .line 425
    .line 426
    .line 427
    move-result v17

    .line 428
    if-eqz v17, :cond_10

    .line 429
    .line 430
    iget-object v14, v8, Lddi;->a:Lddl;

    .line 431
    .line 432
    invoke-virtual {v14}, Lddl;->a()I

    .line 433
    .line 434
    .line 435
    move-result v18

    .line 436
    if-lez v18, :cond_f

    .line 437
    .line 438
    add-int/lit8 v4, v6, 0x1

    .line 439
    .line 440
    invoke-static {v4, v13, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 441
    .line 442
    .line 443
    const-string v10, "<rdf:Description rdf:about="

    .line 444
    .line 445
    invoke-static {v10, v13}, Lddo;->g(Ljava/lang/String;Ljava/io/OutputStreamWriter;)V

    .line 446
    .line 447
    .line 448
    move-object v10, v13

    .line 449
    move v13, v15

    .line 450
    const/16 v19, 0x80

    .line 451
    .line 452
    invoke-static/range {v8 .. v13}, Lddo;->d(Lddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 453
    .line 454
    .line 455
    move v15, v12

    .line 456
    move-object v12, v9

    .line 457
    new-instance v9, Ljava/util/HashSet;

    .line 458
    .line 459
    invoke-direct {v9}, Ljava/util/HashSet;-><init>()V

    .line 460
    .line 461
    .line 462
    const-string v1, "xml"

    .line 463
    .line 464
    invoke-interface {v9, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 465
    .line 466
    .line 467
    const-string v1, "rdf"

    .line 468
    .line 469
    invoke-interface {v9, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 470
    .line 471
    .line 472
    move/from16 v16, v13

    .line 473
    .line 474
    move-object v13, v10

    .line 475
    add-int/lit8 v10, v6, 0x3

    .line 476
    .line 477
    move-object v1, v11

    .line 478
    move-object v11, v8

    .line 479
    move-object v8, v14

    .line 480
    move-object v14, v1

    .line 481
    move/from16 v1, v19

    .line 482
    .line 483
    invoke-static/range {v8 .. v16}, Lddo;->a(Lddl;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 484
    .line 485
    .line 486
    move-object v9, v12

    .line 487
    move-object v10, v13

    .line 488
    move v12, v15

    .line 489
    move-object v13, v8

    .line 490
    move-object v8, v11

    .line 491
    move-object v11, v14

    .line 492
    const/16 v14, 0x3e

    .line 493
    .line 494
    invoke-static {v14, v10}, Lddo;->f(ILjava/io/OutputStreamWriter;)V

    .line 495
    .line 496
    .line 497
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 498
    .line 499
    .line 500
    invoke-virtual {v13}, Lddl;->h()Ljava/util/Iterator;

    .line 501
    .line 502
    .line 503
    move-result-object v18

    .line 504
    :goto_5
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->hasNext()Z

    .line 505
    .line 506
    .line 507
    move-result v13

    .line 508
    if-eqz v13, :cond_e

    .line 509
    .line 510
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    move-result-object v13

    .line 514
    check-cast v13, Lddl;

    .line 515
    .line 516
    invoke-virtual {v13}, Lddl;->h()Ljava/util/Iterator;

    .line 517
    .line 518
    .line 519
    move-result-object v19

    .line 520
    :goto_6
    invoke-interface/range {v19 .. v19}, Ljava/util/Iterator;->hasNext()Z

    .line 521
    .line 522
    .line 523
    move-result v13

    .line 524
    if-eqz v13, :cond_d

    .line 525
    .line 526
    invoke-interface/range {v19 .. v19}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 527
    .line 528
    .line 529
    move-result-object v13

    .line 530
    check-cast v13, Lddl;

    .line 531
    .line 532
    move v15, v12

    .line 533
    move-object v12, v8

    .line 534
    move-object v8, v13

    .line 535
    move-object v13, v9

    .line 536
    invoke-virtual {v11, v1}, Ldds;->g(I)Z

    .line 537
    .line 538
    .line 539
    move-result v9

    .line 540
    move-object v14, v11

    .line 541
    add-int/lit8 v11, v6, 0x2

    .line 542
    .line 543
    move/from16 v17, v16

    .line 544
    .line 545
    move/from16 v16, v15

    .line 546
    .line 547
    move-object v15, v14

    .line 548
    move-object v14, v10

    .line 549
    const/4 v10, 0x0

    .line 550
    invoke-static/range {v8 .. v17}, Lddo;->b(Lddl;ZZILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 551
    .line 552
    .line 553
    move-object v8, v12

    .line 554
    move-object v9, v13

    .line 555
    move-object v10, v14

    .line 556
    move-object v11, v15

    .line 557
    move/from16 v12, v16

    .line 558
    .line 559
    move/from16 v13, v17

    .line 560
    .line 561
    move/from16 v16, v13

    .line 562
    .line 563
    goto :goto_6

    .line 564
    :cond_d
    goto :goto_5

    .line 565
    :cond_e
    move/from16 v13, v16

    .line 566
    .line 567
    invoke-static {v4, v10, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 568
    .line 569
    .line 570
    const-string v1, "</rdf:Description>"

    .line 571
    .line 572
    invoke-static {v1, v10}, Lddo;->g(Ljava/lang/String;Ljava/io/OutputStreamWriter;)V

    .line 573
    .line 574
    .line 575
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 576
    .line 577
    .line 578
    goto/16 :goto_a

    .line 579
    .line 580
    :cond_f
    move-object v10, v13

    .line 581
    move v13, v15

    .line 582
    add-int/lit8 v1, v6, 0x1

    .line 583
    .line 584
    invoke-static {v1, v10, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 585
    .line 586
    .line 587
    const-string v1, "<rdf:Description rdf:about="

    .line 588
    .line 589
    invoke-static {v1, v10}, Lddo;->g(Ljava/lang/String;Ljava/io/OutputStreamWriter;)V

    .line 590
    .line 591
    .line 592
    invoke-static/range {v8 .. v13}, Lddo;->d(Lddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 593
    .line 594
    .line 595
    const-string v1, "/>"

    .line 596
    .line 597
    invoke-static {v1, v10}, Lddo;->g(Ljava/lang/String;Ljava/io/OutputStreamWriter;)V

    .line 598
    .line 599
    .line 600
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 601
    .line 602
    .line 603
    goto/16 :goto_a

    .line 604
    .line 605
    :cond_10
    move-object v10, v13

    .line 606
    move v13, v15

    .line 607
    add-int/lit8 v1, v6, 0x1

    .line 608
    .line 609
    invoke-static {v1, v10, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 610
    .line 611
    .line 612
    const-string v4, "<rdf:Description rdf:about="

    .line 613
    .line 614
    invoke-static {v4, v10}, Lddo;->g(Ljava/lang/String;Ljava/io/OutputStreamWriter;)V

    .line 615
    .line 616
    .line 617
    invoke-static/range {v8 .. v13}, Lddo;->d(Lddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 618
    .line 619
    .line 620
    move v15, v12

    .line 621
    move-object v12, v9

    .line 622
    new-instance v9, Ljava/util/HashSet;

    .line 623
    .line 624
    invoke-direct {v9}, Ljava/util/HashSet;-><init>()V

    .line 625
    .line 626
    .line 627
    const-string v4, "xml"

    .line 628
    .line 629
    invoke-interface {v9, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 630
    .line 631
    .line 632
    const-string v4, "rdf"

    .line 633
    .line 634
    invoke-interface {v9, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 635
    .line 636
    .line 637
    iget-object v4, v8, Lddi;->a:Lddl;

    .line 638
    .line 639
    invoke-virtual {v4}, Lddl;->h()Ljava/util/Iterator;

    .line 640
    .line 641
    .line 642
    move-result-object v17

    .line 643
    :goto_7
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->hasNext()Z

    .line 644
    .line 645
    .line 646
    move-result v14

    .line 647
    if-eqz v14, :cond_11

    .line 648
    .line 649
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    move-result-object v14

    .line 653
    check-cast v14, Lddl;

    .line 654
    .line 655
    move/from16 v16, v13

    .line 656
    .line 657
    move-object v13, v10

    .line 658
    add-int/lit8 v10, v6, 0x3

    .line 659
    .line 660
    move-object/from16 v20, v11

    .line 661
    .line 662
    move-object v11, v8

    .line 663
    move-object v8, v14

    .line 664
    move-object/from16 v14, v20

    .line 665
    .line 666
    invoke-static/range {v8 .. v16}, Lddo;->a(Lddl;Ljava/util/Set;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 667
    .line 668
    .line 669
    move-object v8, v11

    .line 670
    move-object v10, v13

    .line 671
    move-object v11, v14

    .line 672
    move/from16 v13, v16

    .line 673
    .line 674
    move-object v14, v9

    .line 675
    move-object v9, v12

    .line 676
    move v12, v15

    .line 677
    move v15, v12

    .line 678
    move-object v12, v9

    .line 679
    move-object v9, v14

    .line 680
    goto :goto_7

    .line 681
    :cond_11
    move-object v9, v12

    .line 682
    move v12, v15

    .line 683
    invoke-virtual {v4}, Lddl;->h()Ljava/util/Iterator;

    .line 684
    .line 685
    .line 686
    move-result-object v16

    .line 687
    const/16 v17, 0x1

    .line 688
    .line 689
    :goto_8
    invoke-interface/range {v16 .. v16}, Ljava/util/Iterator;->hasNext()Z

    .line 690
    .line 691
    .line 692
    move-result v14

    .line 693
    if-eqz v14, :cond_12

    .line 694
    .line 695
    invoke-interface/range {v16 .. v16}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 696
    .line 697
    .line 698
    move-result-object v14

    .line 699
    check-cast v14, Lddl;

    .line 700
    .line 701
    move-object v15, v11

    .line 702
    move-object v11, v9

    .line 703
    add-int/lit8 v9, v6, 0x2

    .line 704
    .line 705
    move-object/from16 v20, v10

    .line 706
    .line 707
    move-object v10, v8

    .line 708
    move-object v8, v14

    .line 709
    move v14, v12

    .line 710
    move-object/from16 v12, v20

    .line 711
    .line 712
    move-object/from16 v20, v15

    .line 713
    .line 714
    move v15, v13

    .line 715
    move-object/from16 v13, v20

    .line 716
    .line 717
    invoke-static/range {v8 .. v15}, Lddo;->e(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)Z

    .line 718
    .line 719
    .line 720
    move-result v8

    .line 721
    move-object v9, v12

    .line 722
    move-object v12, v10

    .line 723
    move-object v10, v9

    .line 724
    move-object v9, v11

    .line 725
    move-object v11, v13

    .line 726
    move v13, v15

    .line 727
    move v15, v14

    .line 728
    and-int v17, v17, v8

    .line 729
    .line 730
    move-object v8, v12

    .line 731
    move v12, v15

    .line 732
    goto :goto_8

    .line 733
    :cond_12
    move v15, v12

    .line 734
    move-object v12, v8

    .line 735
    if-nez v17, :cond_14

    .line 736
    .line 737
    const/16 v14, 0x3e

    .line 738
    .line 739
    invoke-static {v14, v10}, Lddo;->f(ILjava/io/OutputStreamWriter;)V

    .line 740
    .line 741
    .line 742
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 743
    .line 744
    .line 745
    invoke-virtual {v4}, Lddl;->h()Ljava/util/Iterator;

    .line 746
    .line 747
    .line 748
    move-result-object v4

    .line 749
    :goto_9
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 750
    .line 751
    .line 752
    move-result v8

    .line 753
    if-eqz v8, :cond_13

    .line 754
    .line 755
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 756
    .line 757
    .line 758
    move-result-object v8

    .line 759
    check-cast v8, Lddl;

    .line 760
    .line 761
    move-object v14, v11

    .line 762
    move-object v11, v9

    .line 763
    add-int/lit8 v9, v6, 0x2

    .line 764
    .line 765
    move-object/from16 v20, v12

    .line 766
    .line 767
    move-object v12, v10

    .line 768
    move-object/from16 v10, v20

    .line 769
    .line 770
    move/from16 v20, v15

    .line 771
    .line 772
    move v15, v13

    .line 773
    move-object v13, v14

    .line 774
    move/from16 v14, v20

    .line 775
    .line 776
    invoke-static/range {v8 .. v15}, Lddo;->c(Lddl;ILddi;Lddd;Ljava/io/OutputStreamWriter;Lddv;II)V

    .line 777
    .line 778
    .line 779
    move-object v8, v10

    .line 780
    move-object v9, v11

    .line 781
    move-object v10, v12

    .line 782
    move-object v11, v13

    .line 783
    move v12, v14

    .line 784
    move v13, v15

    .line 785
    move v15, v12

    .line 786
    move-object v12, v8

    .line 787
    goto :goto_9

    .line 788
    :cond_13
    move v12, v15

    .line 789
    invoke-static {v1, v10, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 790
    .line 791
    .line 792
    const-string v1, "</rdf:Description>"

    .line 793
    .line 794
    invoke-static {v1, v10}, Lddo;->g(Ljava/lang/String;Ljava/io/OutputStreamWriter;)V

    .line 795
    .line 796
    .line 797
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 798
    .line 799
    .line 800
    goto :goto_a

    .line 801
    :cond_14
    move v12, v15

    .line 802
    const-string v1, "/>"

    .line 803
    .line 804
    invoke-static {v1, v10}, Lddo;->g(Ljava/lang/String;Ljava/io/OutputStreamWriter;)V

    .line 805
    .line 806
    .line 807
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 808
    .line 809
    .line 810
    :goto_a
    invoke-static {v6, v10, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 811
    .line 812
    .line 813
    const-string v1, "</rdf:RDF>"

    .line 814
    .line 815
    invoke-virtual {v10, v1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 816
    .line 817
    .line 818
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 819
    .line 820
    .line 821
    const/16 v1, 0x1000

    .line 822
    .line 823
    invoke-virtual {v11, v1}, Ldds;->g(I)Z

    .line 824
    .line 825
    .line 826
    move-result v1

    .line 827
    if-nez v1, :cond_15

    .line 828
    .line 829
    add-int/lit8 v6, v6, -0x1

    .line 830
    .line 831
    invoke-static {v6, v10, v11}, Lddo;->i(ILjava/io/OutputStreamWriter;Lddv;)V

    .line 832
    .line 833
    .line 834
    const-string v1, "</x:xmpmeta>"

    .line 835
    .line 836
    invoke-virtual {v10, v1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 837
    .line 838
    .line 839
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 840
    .line 841
    .line 842
    :cond_15
    const-string v1, ""

    .line 843
    .line 844
    invoke-virtual {v11, v0}, Ldds;->g(I)Z

    .line 845
    .line 846
    .line 847
    move-result v4

    .line 848
    if-nez v4, :cond_17

    .line 849
    .line 850
    const-string v4, "<?xpacket end=\""

    .line 851
    .line 852
    invoke-virtual {v1, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 853
    .line 854
    .line 855
    move-result-object v1

    .line 856
    const/16 v4, 0x20

    .line 857
    .line 858
    invoke-virtual {v11, v4}, Ldds;->g(I)Z

    .line 859
    .line 860
    .line 861
    move-result v4

    .line 862
    const/4 v6, 0x1

    .line 863
    if-eq v6, v4, :cond_16

    .line 864
    .line 865
    const/16 v4, 0x77

    .line 866
    .line 867
    goto :goto_b

    .line 868
    :cond_16
    const/16 v4, 0x72

    .line 869
    .line 870
    :goto_b
    new-instance v6, Ljava/lang/StringBuilder;

    .line 871
    .line 872
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 873
    .line 874
    .line 875
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 876
    .line 877
    .line 878
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 879
    .line 880
    .line 881
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 882
    .line 883
    .line 884
    move-result-object v1

    .line 885
    const-string v4, "\"?>"

    .line 886
    .line 887
    invoke-virtual {v1, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 888
    .line 889
    .line 890
    move-result-object v1

    .line 891
    :cond_17
    invoke-virtual {v10}, Ljava/io/OutputStreamWriter;->flush()V

    .line 892
    .line 893
    .line 894
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 895
    .line 896
    .line 897
    move-result v4

    .line 898
    const/16 v6, 0x200

    .line 899
    .line 900
    invoke-virtual {v11, v6}, Ldds;->g(I)Z

    .line 901
    .line 902
    .line 903
    move-result v6

    .line 904
    if-eqz v6, :cond_19

    .line 905
    .line 906
    iget v6, v9, Lddd;->a:I

    .line 907
    .line 908
    mul-int/2addr v4, v12

    .line 909
    add-int/2addr v6, v4

    .line 910
    if-gt v6, v13, :cond_18

    .line 911
    .line 912
    sub-int v15, v13, v6

    .line 913
    .line 914
    goto :goto_c

    .line 915
    :cond_18
    new-instance v0, Ldda;

    .line 916
    .line 917
    const-string v1, "Can\'t fit into specified packet size"

    .line 918
    .line 919
    const/16 v3, 0x6b

    .line 920
    .line 921
    invoke-direct {v0, v1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 922
    .line 923
    .line 924
    throw v0

    .line 925
    :cond_19
    move v15, v13

    .line 926
    :goto_c
    div-int/2addr v15, v12

    .line 927
    iget-object v4, v11, Lddv;->c:Ljava/lang/String;

    .line 928
    .line 929
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 930
    .line 931
    .line 932
    if-lez v15, :cond_1b

    .line 933
    .line 934
    add-int/lit8 v15, v15, -0x1

    .line 935
    .line 936
    :goto_d
    const/16 v4, 0x65

    .line 937
    .line 938
    if-lt v15, v4, :cond_1a

    .line 939
    .line 940
    const/16 v4, 0x64

    .line 941
    .line 942
    invoke-static {v4, v10}, Lddo;->h(ILjava/io/OutputStreamWriter;)V

    .line 943
    .line 944
    .line 945
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 946
    .line 947
    .line 948
    add-int/lit8 v15, v15, -0x65

    .line 949
    .line 950
    goto :goto_d

    .line 951
    :cond_1a
    invoke-static {v15, v10}, Lddo;->h(ILjava/io/OutputStreamWriter;)V

    .line 952
    .line 953
    .line 954
    invoke-static {v10, v11}, Lddo;->j(Ljava/io/OutputStreamWriter;Lddv;)V

    .line 955
    .line 956
    .line 957
    goto :goto_e

    .line 958
    :cond_1b
    invoke-static {v15, v10}, Lddo;->h(ILjava/io/OutputStreamWriter;)V

    .line 959
    .line 960
    .line 961
    :goto_e
    invoke-virtual {v10, v1}, Ljava/io/OutputStreamWriter;->write(Ljava/lang/String;)V

    .line 962
    .line 963
    .line 964
    invoke-virtual {v10}, Ljava/io/OutputStreamWriter;->flush()V

    .line 965
    .line 966
    .line 967
    invoke-virtual {v9}, Lddd;->close()V
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_2
    .catch Ldda; {:try_start_b .. :try_end_b} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_6
    .catch Ljava/lang/Error; {:try_start_b .. :try_end_b} :catch_5

    .line 968
    .line 969
    .line 970
    :try_start_c
    invoke-virtual {v5}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 971
    .line 972
    .line 973
    move-result-object v1

    .line 974
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V
    :try_end_c
    .catch Ldda; {:try_start_c .. :try_end_c} :catch_3
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_6
    .catch Ljava/lang/Error; {:try_start_c .. :try_end_c} :catch_5

    .line 975
    .line 976
    .line 977
    :try_start_d
    sget-object v4, Ladan;->a:Ljava/nio/charset/Charset;

    .line 978
    .line 979
    invoke-direct {v7, v1, v4}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 980
    .line 981
    .line 982
    invoke-virtual {v3}, Laawz;->O()V

    .line 983
    .line 984
    .line 985
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 986
    .line 987
    check-cast v1, Labyq;

    .line 988
    .line 989
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 990
    .line 991
    .line 992
    iget v4, v1, Labyq;->c:I

    .line 993
    .line 994
    or-int/2addr v4, v0

    .line 995
    iput v4, v1, Labyq;->c:I

    .line 996
    .line 997
    iput-object v7, v1, Labyq;->l:Ljava/lang/String;

    .line 998
    .line 999
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1000
    .line 1001
    .line 1002
    move-result-object v0

    .line 1003
    move-object v3, v0

    .line 1004
    check-cast v3, Labyq;
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_d} :catch_6
    .catch Ljava/lang/Error; {:try_start_d .. :try_end_d} :catch_5

    .line 1005
    .line 1006
    goto :goto_f

    .line 1007
    :catch_2
    :try_start_e
    const-string v0, "Error writing to the OutputStream"

    .line 1008
    .line 1009
    new-instance v1, Ldda;

    .line 1010
    .line 1011
    const/4 v3, 0x0

    .line 1012
    invoke-direct {v1, v0, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 1013
    .line 1014
    .line 1015
    throw v1
    :try_end_e
    .catch Ldda; {:try_start_e .. :try_end_e} :catch_3
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_e .. :try_end_e} :catch_6
    .catch Ljava/lang/Error; {:try_start_e .. :try_end_e} :catch_5

    .line 1016
    :catch_3
    move-exception v0

    .line 1017
    :try_start_f
    new-instance v1, Ljava/lang/AssertionError;

    .line 1018
    .line 1019
    const-string v3, "Failed to serialize XMP"

    .line 1020
    .line 1021
    invoke-direct {v1, v3, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1022
    .line 1023
    .line 1024
    throw v1

    .line 1025
    :catch_4
    move-exception v0

    .line 1026
    new-instance v1, Ljava/lang/AssertionError;

    .line 1027
    .line 1028
    const-string v3, "Failed to create XMP metadata"

    .line 1029
    .line 1030
    invoke-direct {v1, v3, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1031
    .line 1032
    .line 1033
    throw v1

    .line 1034
    :cond_1c
    const/16 p0, 0x2

    .line 1035
    .line 1036
    :goto_f
    sget-boolean v0, Lcom/google/android/libraries/inputmethod/webp/WebPJni;->a:Z

    .line 1037
    .line 1038
    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->getCanonicalFile()Ljava/io/File;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v0

    .line 1042
    invoke-virtual {v2}, Ljava/io/File;->getCanonicalFile()Ljava/io/File;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v1

    .line 1046
    invoke-static {v0}, Lsld;->e(Ljava/io/File;)Ljava/lang/String;

    .line 1047
    .line 1048
    .line 1049
    move-result-object v4

    .line 1050
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 1051
    .line 1052
    .line 1053
    move-result v5

    .line 1054
    if-eqz v5, :cond_1f

    .line 1055
    .line 1056
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 1057
    .line 1058
    .line 1059
    move-result v4

    .line 1060
    if-eqz v4, :cond_1e

    .line 1061
    .line 1062
    new-instance v4, Landroid/graphics/BitmapFactory$Options;

    .line 1063
    .line 1064
    invoke-direct {v4}, Landroid/graphics/BitmapFactory$Options;-><init>()V

    .line 1065
    .line 1066
    .line 1067
    const/4 v6, 0x1

    .line 1068
    iput-boolean v6, v4, Landroid/graphics/BitmapFactory$Options;->inJustDecodeBounds:Z

    .line 1069
    .line 1070
    invoke-virtual {v0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 1071
    .line 1072
    .line 1073
    move-result-object v5

    .line 1074
    invoke-static {v5, v4}, Landroid/graphics/BitmapFactory;->decodeFile(Ljava/lang/String;Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 1075
    .line 1076
    .line 1077
    iget-object v5, v4, Landroid/graphics/BitmapFactory$Options;->outMimeType:Ljava/lang/String;

    .line 1078
    .line 1079
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1080
    .line 1081
    .line 1082
    move-result v5

    .line 1083
    if-nez v5, :cond_1d

    .line 1084
    .line 1085
    iget-object v4, v4, Landroid/graphics/BitmapFactory$Options;->outMimeType:Ljava/lang/String;

    .line 1086
    .line 1087
    goto :goto_10

    .line 1088
    :cond_1d
    new-instance v0, Lcom/google/android/libraries/inputmethod/webp/WebPDecodeException;

    .line 1089
    .line 1090
    const-string v1, "Failed to decode file mime-type"

    .line 1091
    .line 1092
    invoke-direct {v0, v1}, Lcom/google/android/libraries/inputmethod/webp/WebPDecodeException;-><init>(Ljava/lang/String;)V

    .line 1093
    .line 1094
    .line 1095
    throw v0

    .line 1096
    :cond_1e
    new-instance v1, Ljava/io/FileNotFoundException;

    .line 1097
    .line 1098
    invoke-virtual {v0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 1099
    .line 1100
    .line 1101
    move-result-object v0

    .line 1102
    const-string v3, "Failed to open "

    .line 1103
    .line 1104
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1105
    .line 1106
    .line 1107
    move-result-object v0

    .line 1108
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v0

    .line 1112
    invoke-direct {v1, v0}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 1113
    .line 1114
    .line 1115
    throw v1

    .line 1116
    :cond_1f
    :goto_10
    sget-object v5, Labyr;->a:Labyr;

    .line 1117
    .line 1118
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 1119
    .line 1120
    .line 1121
    move-result-object v5

    .line 1122
    invoke-virtual {v5}, Laawz;->O()V

    .line 1123
    .line 1124
    .line 1125
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 1126
    .line 1127
    check-cast v6, Labyr;

    .line 1128
    .line 1129
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1130
    .line 1131
    .line 1132
    iget v7, v6, Labyr;->b:I

    .line 1133
    .line 1134
    const/4 v8, 0x1

    .line 1135
    or-int/2addr v7, v8

    .line 1136
    iput v7, v6, Labyr;->b:I

    .line 1137
    .line 1138
    iput-object v4, v6, Labyr;->e:Ljava/lang/String;

    .line 1139
    .line 1140
    invoke-virtual {v0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 1141
    .line 1142
    .line 1143
    move-result-object v0

    .line 1144
    invoke-virtual {v5}, Laawz;->O()V

    .line 1145
    .line 1146
    .line 1147
    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 1148
    .line 1149
    check-cast v4, Labyr;

    .line 1150
    .line 1151
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1152
    .line 1153
    .line 1154
    const/4 v6, 0x1

    .line 1155
    iput v6, v4, Labyr;->c:I

    .line 1156
    .line 1157
    iput-object v0, v4, Labyr;->d:Ljava/lang/Object;

    .line 1158
    .line 1159
    invoke-virtual {v1}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 1160
    .line 1161
    .line 1162
    move-result-object v0

    .line 1163
    invoke-virtual {v5}, Laawz;->O()V

    .line 1164
    .line 1165
    .line 1166
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 1167
    .line 1168
    check-cast v1, Labyr;

    .line 1169
    .line 1170
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1171
    .line 1172
    .line 1173
    iget v4, v1, Labyr;->b:I

    .line 1174
    .line 1175
    or-int/lit8 v4, v4, 0x2

    .line 1176
    .line 1177
    iput v4, v1, Labyr;->b:I

    .line 1178
    .line 1179
    iput-object v0, v1, Labyr;->f:Ljava/lang/String;

    .line 1180
    .line 1181
    invoke-virtual {v5}, Laawz;->O()V

    .line 1182
    .line 1183
    .line 1184
    iget-object v0, v5, Laawz;->b:Laaxe;

    .line 1185
    .line 1186
    check-cast v0, Labyr;

    .line 1187
    .line 1188
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1189
    .line 1190
    .line 1191
    iput-object v3, v0, Labyr;->g:Labyq;

    .line 1192
    .line 1193
    iget v1, v0, Labyr;->b:I

    .line 1194
    .line 1195
    or-int/lit8 v1, v1, 0x4

    .line 1196
    .line 1197
    iput v1, v0, Labyr;->b:I

    .line 1198
    .line 1199
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 1200
    .line 1201
    .line 1202
    move-result-object v0

    .line 1203
    check-cast v0, Labyr;

    .line 1204
    .line 1205
    invoke-virtual {v0}, Laavp;->j()[B

    .line 1206
    .line 1207
    .line 1208
    move-result-object v0

    .line 1209
    const-string v1, "Expected not in UI thread, but is."

    .line 1210
    .line 1211
    invoke-static {v1}, Lpjh;->aB(Ljava/lang/String;)V

    .line 1212
    .line 1213
    .line 1214
    sget-boolean v1, Lcom/google/android/libraries/inputmethod/webp/WebPJni;->a:Z

    .line 1215
    .line 1216
    if-nez v1, :cond_21

    .line 1217
    .line 1218
    const-class v1, Lcom/google/android/libraries/inputmethod/webp/WebPJni;

    .line 1219
    .line 1220
    monitor-enter v1
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_f .. :try_end_f} :catch_6
    .catch Ljava/lang/Error; {:try_start_f .. :try_end_f} :catch_5

    .line 1221
    :try_start_10
    sget-boolean v3, Lcom/google/android/libraries/inputmethod/webp/WebPJni;->a:Z

    .line 1222
    .line 1223
    if-nez v3, :cond_20

    .line 1224
    .line 1225
    const-string v3, "jni_webp"

    .line 1226
    .line 1227
    const/4 v6, 0x1

    .line 1228
    invoke-static {v3, v6}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 1229
    .line 1230
    .line 1231
    sput-boolean v6, Lcom/google/android/libraries/inputmethod/webp/WebPJni;->a:Z

    .line 1232
    .line 1233
    :cond_20
    monitor-exit v1

    .line 1234
    goto :goto_12

    .line 1235
    :goto_11
    monitor-exit v1
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_2

    .line 1236
    :try_start_11
    throw v0

    .line 1237
    :catchall_2
    move-exception v0

    .line 1238
    goto :goto_11

    .line 1239
    :cond_21
    :goto_12
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/webp/WebPJni;->nativeEncodeForWhatsApp([B)V
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_11 .. :try_end_11} :catch_6
    .catch Ljava/lang/Error; {:try_start_11 .. :try_end_11} :catch_5

    .line 1240
    .line 1241
    .line 1242
    return-object v2

    .line 1243
    :catch_5
    move-exception v0

    .line 1244
    goto :goto_13

    .line 1245
    :catch_6
    move-exception v0

    .line 1246
    goto :goto_13

    .line 1247
    :catch_7
    move-exception v0

    .line 1248
    :goto_13
    invoke-virtual {v2}, Ljava/io/File;->delete()Z

    .line 1249
    .line 1250
    .line 1251
    move-result v1

    .line 1252
    if-nez v1, :cond_22

    .line 1253
    .line 1254
    sget-object v1, Lgty;->d:Lxhg;

    .line 1255
    .line 1256
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 1257
    .line 1258
    .line 1259
    move-result-object v1

    .line 1260
    check-cast v1, Lxhd;

    .line 1261
    .line 1262
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/image/WhatsAppWebpConverter"

    .line 1263
    .line 1264
    const-string v3, "convertToWebpWithLibwebp"

    .line 1265
    .line 1266
    const/16 v4, 0xdf

    .line 1267
    .line 1268
    const-string v5, "WhatsAppWebpConverter.java"

    .line 1269
    .line 1270
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1271
    .line 1272
    .line 1273
    move-result-object v1

    .line 1274
    check-cast v1, Lxhd;

    .line 1275
    .line 1276
    const-string v2, "Failed to cleanup webp file"

    .line 1277
    .line 1278
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1279
    .line 1280
    .line 1281
    :cond_22
    throw v0
.end method


# virtual methods
.method public final a(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;
    .locals 6

    .line 1
    const-string v0, "image/gif"

    .line 2
    .line 3
    invoke-static {p1}, Lsld;->e(Ljava/io/File;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object v1, Lgtq;->c:Lgtq;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object v1, Lgtq;->b:Lgtq;

    .line 17
    .line 18
    :goto_0
    iget-object v2, p0, Lgty;->f:Lqhw;

    .line 19
    .line 20
    invoke-interface {v2, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    sget-object v3, Lgti;->b:Lgti;

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_1
    sget-object v3, Lgti;->a:Lgti;

    .line 30
    .line 31
    :goto_1
    const/4 v4, 0x0

    .line 32
    const/4 v5, 0x1

    .line 33
    :try_start_0
    invoke-direct {p0, p1, v0, p2}, Lgty;->c(Ljava/io/File;ZLjava/lang/String;)Ljava/io/File;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    new-array v0, v5, [Ljava/lang/Object;

    .line 42
    .line 43
    aput-object p2, v0, v4

    .line 44
    .line 45
    invoke-interface {v2, v3, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Error; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    .line 47
    .line 48
    invoke-interface {v1}, Lqib;->b()V

    .line 49
    .line 50
    .line 51
    return-object p1

    .line 52
    :catch_0
    move-exception p1

    .line 53
    goto :goto_2

    .line 54
    :catch_1
    move-exception p1

    .line 55
    :goto_2
    :try_start_1
    instance-of p2, p1, Ljava/lang/RuntimeException;

    .line 56
    .line 57
    if-nez p2, :cond_3

    .line 58
    .line 59
    instance-of p2, p1, Ljava/lang/OutOfMemoryError;

    .line 60
    .line 61
    if-eqz p2, :cond_2

    .line 62
    .line 63
    const/16 p2, 0xa

    .line 64
    .line 65
    goto :goto_3

    .line 66
    :cond_2
    const/16 p2, 0xc

    .line 67
    .line 68
    goto :goto_3

    .line 69
    :cond_3
    const/16 p2, 0xb

    .line 70
    .line 71
    :goto_3
    iget-object p0, p0, Lgty;->f:Lqhw;

    .line 72
    .line 73
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 74
    .line 75
    .line 76
    move-result-object p2

    .line 77
    new-array v0, v5, [Ljava/lang/Object;

    .line 78
    .line 79
    aput-object p2, v0, v4

    .line 80
    .line 81
    invoke-interface {p0, v3, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    throw p1

    .line 85
    :catch_2
    move-exception p1

    .line 86
    instance-of p2, p1, Lcom/google/android/libraries/inputmethod/webp/WebPFileTooLargeException;

    .line 87
    .line 88
    if-nez p2, :cond_6

    .line 89
    .line 90
    instance-of p2, p1, Lcom/google/android/libraries/inputmethod/webp/WebPTimeoutException;

    .line 91
    .line 92
    if-nez p2, :cond_5

    .line 93
    .line 94
    instance-of p2, p1, Ljava/io/FileNotFoundException;

    .line 95
    .line 96
    if-nez p2, :cond_4

    .line 97
    .line 98
    instance-of p2, p1, Lgtf;

    .line 99
    .line 100
    const/4 v0, 0x7

    .line 101
    if-nez p2, :cond_7

    .line 102
    .line 103
    instance-of p2, p1, Lcom/google/android/libraries/inputmethod/webp/WebPDecodeException;

    .line 104
    .line 105
    if-nez p2, :cond_7

    .line 106
    .line 107
    const/4 v0, 0x4

    .line 108
    goto :goto_4

    .line 109
    :cond_4
    const/16 v0, 0x9

    .line 110
    .line 111
    goto :goto_4

    .line 112
    :cond_5
    const/16 v0, 0x8

    .line 113
    .line 114
    goto :goto_4

    .line 115
    :cond_6
    const/4 v0, 0x5

    .line 116
    :cond_7
    :goto_4
    iget-object p0, p0, Lgty;->f:Lqhw;

    .line 117
    .line 118
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 119
    .line 120
    .line 121
    move-result-object p2

    .line 122
    new-array v0, v5, [Ljava/lang/Object;

    .line 123
    .line 124
    aput-object p2, v0, v4

    .line 125
    .line 126
    invoke-interface {p0, v3, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 130
    :catchall_0
    move-exception p0

    .line 131
    invoke-interface {v1}, Lqib;->b()V

    .line 132
    .line 133
    .line 134
    throw p0
.end method
