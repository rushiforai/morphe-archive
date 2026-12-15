.class public final Lfsl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/ClipboardManager$OnPrimaryClipChangedListener;


# static fields
.field private static final B:[Ljava/lang/String;

.field public static final a:Lxhg;


# instance fields
.field public A:Loki;

.field public b:Landroid/content/Context;

.field public c:Landroid/content/ClipboardManager;

.field public d:Lomf;

.field public volatile e:Z

.field public final f:Ljava/util/concurrent/atomic/AtomicInteger;

.field public volatile g:Lycb;

.field public h:Lqzl;

.field public i:Lqzl;

.field public j:Lqzl;

.field public k:Lfqx;

.field public l:Lfrk;

.field public m:Lpho;

.field public n:Landroid/view/inputmethod/EditorInfo;

.field public o:Lqta;

.field public p:Landroid/database/ContentObserver;

.field public volatile q:Ljava/lang/String;

.field public r:Z

.field public s:Lqzm;

.field public final t:Ljava/util/Set;

.field public final u:Lqki;

.field public final v:Ljava/util/ArrayList;

.field public w:Z

.field public final x:Lqhw;

.field public final y:Lyce;

.field public final z:Lyce;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfsl;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "timestamp"

    .line 10
    .line 11
    const-string v1, "uri"

    .line 12
    .line 13
    const-string v2, "_id"

    .line 14
    .line 15
    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lfsl;->B:[Ljava/lang/String;

    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 4

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x2

    .line 6
    invoke-virtual {v0, v1}, Lnqa;->b(I)Lycf;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-virtual {v1}, Lnqa;->c()Lycf;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    new-instance v2, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 22
    .line 23
    const v3, 0x7fffffff

    .line 24
    .line 25
    .line 26
    invoke-direct {v2, v3}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 27
    .line 28
    .line 29
    iput-object v2, p0, Lfsl;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    iput-boolean v2, p0, Lfsl;->r:Z

    .line 33
    .line 34
    new-instance v2, Ljava/util/concurrent/CopyOnWriteArraySet;

    .line 35
    .line 36
    invoke-direct {v2}, Ljava/util/concurrent/CopyOnWriteArraySet;-><init>()V

    .line 37
    .line 38
    .line 39
    iput-object v2, p0, Lfsl;->t:Ljava/util/Set;

    .line 40
    .line 41
    new-instance v2, Lfsi;

    .line 42
    .line 43
    invoke-direct {v2, p0}, Lfsi;-><init>(Lfsl;)V

    .line 44
    .line 45
    .line 46
    iput-object v2, p0, Lfsl;->u:Lqki;

    .line 47
    .line 48
    new-instance v2, Ljava/util/ArrayList;

    .line 49
    .line 50
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 51
    .line 52
    .line 53
    iput-object v2, p0, Lfsl;->v:Ljava/util/ArrayList;

    .line 54
    .line 55
    iput-object p1, p0, Lfsl;->x:Lqhw;

    .line 56
    .line 57
    iput-object v0, p0, Lfsl;->y:Lyce;

    .line 58
    .line 59
    iput-object v1, p0, Lfsl;->z:Lyce;

    .line 60
    .line 61
    return-void
.end method

.method private final A(Landroid/net/Uri;I)Landroid/database/Cursor;
    .locals 6

    .line 1
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string p0, "timestamp"

    .line 8
    .line 9
    const-string v1, "uri"

    .line 10
    .line 11
    const-string v2, "_id"

    .line 12
    .line 13
    filled-new-array {v2, p0, v1}, [Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-static {p2}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    filled-new-array {p0}, [Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    const-string v5, "timestamp DESC"

    .line 26
    .line 27
    const-string v3, "item_type = ?"

    .line 28
    .line 29
    move-object v1, p1

    .line 30
    invoke-virtual/range {v0 .. v5}, Landroid/content/ContentResolver;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0
.end method

.method private final B(Landroid/database/Cursor;)V
    .locals 3

    .line 1
    const-string v0, "uri"

    .line 2
    .line 3
    invoke-interface {p1, v0}, Landroid/database/Cursor;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-interface {p1, v0}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 18
    .line 19
    const-string v1, "timestamp"

    .line 20
    .line 21
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getLong(I)J

    .line 26
    .line 27
    .line 28
    move-result-wide v1

    .line 29
    invoke-static {p0, v1, v2, v0}, Lfsr;->i(Landroid/content/Context;JLjava/lang/String;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method private final C(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const-string v0, "clipboard_primary_uri"

    .line 9
    .line 10
    invoke-virtual {p0, v0, p1}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public static a(Landroid/content/Context;)J
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    const-string v0, "clipboard_primary_timestamp"

    .line 7
    .line 8
    const-wide/16 v1, 0x0

    .line 9
    .line 10
    invoke-virtual {p0, v0, v1, v2}, Lcgm;->c(Ljava/lang/String;J)J

    .line 11
    .line 12
    .line 13
    move-result-wide v0

    .line 14
    return-wide v0
.end method

.method public static bridge synthetic z(Lfsl;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfsl;->g:Lycb;

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final b(Landroid/content/Context;Landroid/content/ClipData;Landroid/content/ClipDescription;Z)Lfqz;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    if-eqz v2, :cond_9

    .line 11
    .line 12
    if-eqz v3, :cond_9

    .line 13
    .line 14
    const/4 v5, 0x0

    .line 15
    invoke-virtual {v2, v5}, Landroid/content/ClipData;->getItemAt(I)Landroid/content/ClipData$Item;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v2}, Landroid/content/ClipData$Item;->getText()Ljava/lang/CharSequence;

    .line 20
    .line 21
    .line 22
    move-result-object v6

    .line 23
    invoke-virtual {v2}, Landroid/content/ClipData$Item;->getHtmlText()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v7

    .line 27
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 28
    .line 29
    .line 30
    move-result v8

    .line 31
    const/4 v9, 0x1

    .line 32
    if-nez v8, :cond_0

    .line 33
    .line 34
    iget-object v8, v0, Lfsl;->x:Lqhw;

    .line 35
    .line 36
    sget-object v10, Lfty;->i:Lfty;

    .line 37
    .line 38
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v11

    .line 42
    new-array v12, v9, [Ljava/lang/Object;

    .line 43
    .line 44
    aput-object v11, v12, v5

    .line 45
    .line 46
    invoke-interface {v8, v10, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    instance-of v8, v6, Landroid/text/Spanned;

    .line 51
    .line 52
    if-eqz v8, :cond_1

    .line 53
    .line 54
    iget-object v8, v0, Lfsl;->x:Lqhw;

    .line 55
    .line 56
    sget-object v10, Lfty;->i:Lfty;

    .line 57
    .line 58
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 59
    .line 60
    .line 61
    move-result-object v11

    .line 62
    new-array v12, v9, [Ljava/lang/Object;

    .line 63
    .line 64
    aput-object v11, v12, v5

    .line 65
    .line 66
    invoke-interface {v8, v10, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    :cond_1
    :goto_0
    invoke-virtual {v2}, Landroid/content/ClipData$Item;->getUri()Landroid/net/Uri;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 74
    .line 75
    .line 76
    move-result-object v8

    .line 77
    invoke-virtual {v8}, Lj$/time/Instant;->toEpochMilli()J

    .line 78
    .line 79
    .line 80
    move-result-wide v10

    .line 81
    invoke-static {v3}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/ClipDescription;)J

    .line 82
    .line 83
    .line 84
    move-result-wide v12

    .line 85
    const-wide/16 v14, 0x0

    .line 86
    .line 87
    cmp-long v8, v12, v14

    .line 88
    .line 89
    if-lez v8, :cond_2

    .line 90
    .line 91
    move-wide v10, v12

    .line 92
    :cond_2
    if-eqz v6, :cond_4

    .line 93
    .line 94
    sget-object v8, Lftu;->b:Lomh;

    .line 95
    .line 96
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    check-cast v8, Ljava/lang/Long;

    .line 101
    .line 102
    invoke-virtual {v8}, Ljava/lang/Long;->intValue()I

    .line 103
    .line 104
    .line 105
    move-result v8

    .line 106
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 107
    .line 108
    .line 109
    move-result v12

    .line 110
    if-le v12, v8, :cond_3

    .line 111
    .line 112
    invoke-interface {v6, v5, v8}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 113
    .line 114
    .line 115
    move-result-object v7

    .line 116
    invoke-interface {v7}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v7

    .line 120
    move-object v8, v4

    .line 121
    goto :goto_1

    .line 122
    :cond_3
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v8

    .line 126
    move-object/from16 v16, v8

    .line 127
    .line 128
    move-object v8, v7

    .line 129
    move-object/from16 v7, v16

    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_4
    move-object v8, v7

    .line 133
    move-object v7, v4

    .line 134
    :goto_1
    sget-object v12, Lfqz;->a:Lfqz;

    .line 135
    .line 136
    new-instance v12, Lfqy;

    .line 137
    .line 138
    invoke-direct {v12}, Lfqy;-><init>()V

    .line 139
    .line 140
    .line 141
    iput-wide v10, v12, Lfqy;->a:J

    .line 142
    .line 143
    invoke-virtual {v12, v7}, Lfqy;->f(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v12, v8}, Lfqy;->b(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v12, v5}, Lfqy;->d(I)V

    .line 150
    .line 151
    .line 152
    invoke-static {v10, v11}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 153
    .line 154
    .line 155
    move-result-object v7

    .line 156
    iput-object v7, v12, Lfqy;->b:Lj$/time/Instant;

    .line 157
    .line 158
    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 159
    .line 160
    const/16 v8, 0x21

    .line 161
    .line 162
    if-lt v7, v8, :cond_5

    .line 163
    .line 164
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/ClipDescription;)Landroid/os/PersistableBundle;

    .line 165
    .line 166
    .line 167
    move-result-object v7

    .line 168
    if-eqz v7, :cond_5

    .line 169
    .line 170
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/ClipDescription;)Landroid/os/PersistableBundle;

    .line 171
    .line 172
    .line 173
    move-result-object v7

    .line 174
    const-string v8, "android.content.extra.IS_SENSITIVE"

    .line 175
    .line 176
    invoke-virtual {v7, v8}, Landroid/os/PersistableBundle;->getBoolean(Ljava/lang/String;)Z

    .line 177
    .line 178
    .line 179
    move-result v7

    .line 180
    invoke-virtual {v12, v7}, Lfqy;->c(Z)V

    .line 181
    .line 182
    .line 183
    :cond_5
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 184
    .line 185
    .line 186
    move-result v7

    .line 187
    if-nez v7, :cond_6

    .line 188
    .line 189
    iget-object v0, v0, Lfsl;->x:Lqhw;

    .line 190
    .line 191
    sget-object v1, Lfty;->h:Lfty;

    .line 192
    .line 193
    new-array v2, v5, [Ljava/lang/Object;

    .line 194
    .line 195
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 196
    .line 197
    .line 198
    sget-object v1, Lfty;->w:Lfty;

    .line 199
    .line 200
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    int-to-long v2, v2

    .line 205
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 206
    .line 207
    .line 208
    move-result-object v2

    .line 209
    new-array v3, v9, [Ljava/lang/Object;

    .line 210
    .line 211
    aput-object v2, v3, v5

    .line 212
    .line 213
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    new-instance v4, Lfqz;

    .line 217
    .line 218
    invoke-direct {v4, v12}, Lfqz;-><init>(Lfqy;)V

    .line 219
    .line 220
    .line 221
    goto :goto_2

    .line 222
    :cond_6
    if-eqz v2, :cond_9

    .line 223
    .line 224
    invoke-virtual {v2}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    const-string v6, "content://"

    .line 229
    .line 230
    invoke-virtual {v0, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 231
    .line 232
    .line 233
    move-result v0

    .line 234
    if-eqz v0, :cond_9

    .line 235
    .line 236
    invoke-static {v1, v2}, Lfsr;->k(Landroid/content/Context;Landroid/net/Uri;)Z

    .line 237
    .line 238
    .line 239
    move-result v0

    .line 240
    if-nez v0, :cond_9

    .line 241
    .line 242
    invoke-virtual {v3}, Landroid/content/ClipDescription;->getMimeTypeCount()I

    .line 243
    .line 244
    .line 245
    move-result v0

    .line 246
    if-eqz v0, :cond_9

    .line 247
    .line 248
    invoke-virtual {v3, v5}, Landroid/content/ClipDescription;->getMimeType(I)Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    const-string v3, "image"

    .line 253
    .line 254
    invoke-virtual {v0, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 255
    .line 256
    .line 257
    move-result v5

    .line 258
    if-eqz v5, :cond_9

    .line 259
    .line 260
    invoke-static {v2}, Lsld;->d(Landroid/net/Uri;)Ljava/lang/String;

    .line 261
    .line 262
    .line 263
    move-result-object v5

    .line 264
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 265
    .line 266
    .line 267
    move-result v6

    .line 268
    if-nez v6, :cond_7

    .line 269
    .line 270
    invoke-virtual {v5, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 271
    .line 272
    .line 273
    move-result v3

    .line 274
    if-eqz v3, :cond_9

    .line 275
    .line 276
    :cond_7
    if-eqz p4, :cond_8

    .line 277
    .line 278
    invoke-static {v0}, Lsld;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v3

    .line 282
    invoke-static {v1, v2, v10, v11, v3}, Lfsr;->b(Landroid/content/Context;Landroid/net/Uri;JLjava/lang/String;)Landroid/net/Uri;

    .line 283
    .line 284
    .line 285
    move-result-object v1

    .line 286
    if-eqz v1, :cond_9

    .line 287
    .line 288
    invoke-virtual {v12, v1}, Lfqy;->g(Landroid/net/Uri;)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {v12, v0}, Lfqy;->e(Ljava/lang/String;)V

    .line 292
    .line 293
    .line 294
    new-instance v4, Lfqz;

    .line 295
    .line 296
    invoke-direct {v4, v12}, Lfqz;-><init>(Lfqy;)V

    .line 297
    .line 298
    .line 299
    goto :goto_2

    .line 300
    :cond_8
    invoke-static {v1, v4}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 301
    .line 302
    .line 303
    move-result-object v0

    .line 304
    const-string v2, "clipboard_primary_uri"

    .line 305
    .line 306
    const-string v3, ""

    .line 307
    .line 308
    invoke-virtual {v0, v2, v3}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 313
    .line 314
    .line 315
    move-result v2

    .line 316
    if-nez v2, :cond_9

    .line 317
    .line 318
    invoke-static {v1, v0}, Lfsr;->g(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 319
    .line 320
    .line 321
    move-result-object v1

    .line 322
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    invoke-virtual {v12, v0}, Lfqy;->g(Landroid/net/Uri;)V

    .line 327
    .line 328
    .line 329
    invoke-virtual {v12, v1}, Lfqy;->e(Ljava/lang/String;)V

    .line 330
    .line 331
    .line 332
    new-instance v4, Lfqz;

    .line 333
    .line 334
    invoke-direct {v4, v12}, Lfqz;-><init>(Lfqy;)V

    .line 335
    .line 336
    .line 337
    :cond_9
    :goto_2
    return-object v4
.end method

.method public final c(Lfqz;Lyce;)Lycb;
    .locals 6

    .line 1
    iget-object p0, p0, Lfsl;->l:Lfrk;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1}, Lfqz;->i()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    iget-object v3, p0, Lfrk;->b:Lwze;

    .line 16
    .line 17
    if-eqz v3, :cond_1

    .line 18
    .line 19
    invoke-virtual {v3}, Lwze;->js()Lxaf;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-eqz v3, :cond_0

    .line 32
    .line 33
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    check-cast v3, Ljava/util/Map$Entry;

    .line 38
    .line 39
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    check-cast v4, Loji;

    .line 44
    .line 45
    iget-object v5, p0, Lfrk;->a:Landroid/content/Context;

    .line 46
    .line 47
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    check-cast v3, [Ljava/lang/String;

    .line 52
    .line 53
    invoke-interface {v4, v5, v2, v3, p2}, Loji;->b(Landroid/content/Context;Ljava/lang/String;[Ljava/lang/String;Lyce;)Lycb;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    invoke-static {v1}, Lxku;->ae(Ljava/lang/Iterable;)Lycb;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    new-instance v1, Lgql;

    .line 66
    .line 67
    const/4 v3, 0x1

    .line 68
    invoke-direct {v1, p0, p1, v2, v3}, Lgql;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    invoke-static {v0, v1, p2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    :cond_1
    return-object v0
.end method

.method public final d()Lyce;
    .locals 0

    .line 1
    iget-boolean p0, p0, Lfsl;->e:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget-object p0, p0, Lnqa;->b:Lycf;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    iget-object p0, p0, Lnqa;->c:Lycf;

    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final e()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const-string v0, "clipboard_primary_uri"

    .line 9
    .line 10
    const-string v1, ""

    .line 11
    .line 12
    invoke-virtual {p0, v0, v1}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lfsl;->k:Lfqx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, v0, Lfqx;->k:Lwyx;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/16 v1, 0xa

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lfqx;->d(I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object p0, p0, Lfsl;->v:Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    const/4 v1, 0x0

    .line 21
    :goto_0
    if-ge v1, v0, :cond_1

    .line 22
    .line 23
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Lfte;

    .line 28
    .line 29
    invoke-interface {v2}, Lfte;->b()V

    .line 30
    .line 31
    .line 32
    add-int/lit8 v1, v1, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    return-void
.end method

.method public final g()V
    .locals 3

    .line 1
    new-instance v0, Ldef;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, p0, v1}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lfsl;->y:Lyce;

    .line 8
    .line 9
    invoke-interface {v1, v0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Lfzc;

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    invoke-direct {v1, p0, v2}, Lfzc;-><init>(Lfsl;I)V

    .line 17
    .line 18
    .line 19
    sget-object p0, Lnqi;->a:Lnqi;

    .line 20
    .line 21
    new-instance v2, Lybp;

    .line 22
    .line 23
    invoke-direct {v2, v0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v0, v2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method final h()V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lfsl;->b:Landroid/content/Context;

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const-wide/16 v3, -0x1

    .line 7
    .line 8
    invoke-static {v1, v2, v3, v4}, Lfsg;->d(Landroid/content/Context;IJ)Landroid/net/Uri;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const/4 v2, 0x1

    .line 13
    :try_start_0
    invoke-direct {v0, v1, v2}, Lfsl;->A(Landroid/net/Uri;I)Landroid/database/Cursor;

    .line 14
    .line 15
    .line 16
    move-result-object v3
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    const/4 v4, 0x0

    .line 18
    :try_start_1
    invoke-direct {v0, v1, v4}, Lfsl;->A(Landroid/net/Uri;I)Landroid/database/Cursor;

    .line 19
    .line 20
    .line 21
    move-result-object v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 22
    if-nez v3, :cond_0

    .line 23
    .line 24
    move v5, v4

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    :try_start_2
    invoke-interface {v3}, Landroid/database/Cursor;->getCount()I

    .line 27
    .line 28
    .line 29
    move-result v5

    .line 30
    :goto_0
    if-nez v1, :cond_1

    .line 31
    .line 32
    move v6, v4

    .line 33
    goto :goto_1

    .line 34
    :cond_1
    invoke-interface {v1}, Landroid/database/Cursor;->getCount()I

    .line 35
    .line 36
    .line 37
    move-result v6

    .line 38
    :goto_1
    iget-object v7, v0, Lfsl;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 39
    .line 40
    add-int v8, v5, v6

    .line 41
    .line 42
    invoke-virtual {v7, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 43
    .line 44
    .line 45
    const-string v8, "_id"

    .line 46
    .line 47
    if-eqz v1, :cond_4

    .line 48
    .line 49
    :try_start_3
    invoke-interface {v1}, Landroid/database/Cursor;->isClosed()Z

    .line 50
    .line 51
    .line 52
    move-result v9

    .line 53
    if-nez v9, :cond_4

    .line 54
    .line 55
    invoke-interface {v1}, Landroid/database/Cursor;->getCount()I

    .line 56
    .line 57
    .line 58
    move-result v9

    .line 59
    if-eqz v9, :cond_4

    .line 60
    .line 61
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 62
    .line 63
    .line 64
    move-result-object v10

    .line 65
    iget-object v11, v0, Lfsl;->b:Landroid/content/Context;

    .line 66
    .line 67
    invoke-static {v11}, Lfsg;->a(Landroid/content/Context;)J

    .line 68
    .line 69
    .line 70
    move-result-wide v11

    .line 71
    invoke-virtual {v10, v11, v12}, Lj$/time/Instant;->minusMillis(J)Lj$/time/Instant;

    .line 72
    .line 73
    .line 74
    move-result-object v10

    .line 75
    invoke-virtual {v10}, Lj$/time/Instant;->toEpochMilli()J

    .line 76
    .line 77
    .line 78
    move-result-wide v10

    .line 79
    iget-object v12, v0, Lfsl;->b:Landroid/content/Context;

    .line 80
    .line 81
    invoke-static {v12}, Lfsl;->a(Landroid/content/Context;)J

    .line 82
    .line 83
    .line 84
    move-result-wide v12

    .line 85
    new-instance v14, Ljava/util/ArrayList;

    .line 86
    .line 87
    invoke-direct {v14, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 88
    .line 89
    .line 90
    invoke-interface {v1}, Landroid/database/Cursor;->moveToFirst()Z

    .line 91
    .line 92
    .line 93
    :goto_2
    invoke-interface {v1}, Landroid/database/Cursor;->isAfterLast()Z

    .line 94
    .line 95
    .line 96
    move-result v9

    .line 97
    if-nez v9, :cond_3

    .line 98
    .line 99
    const-string v9, "timestamp"

    .line 100
    .line 101
    invoke-interface {v1, v9}, Landroid/database/Cursor;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 102
    .line 103
    .line 104
    move-result v9

    .line 105
    invoke-interface {v1, v9}, Landroid/database/Cursor;->getLong(I)J

    .line 106
    .line 107
    .line 108
    move-result-wide v15

    .line 109
    cmp-long v9, v15, v10

    .line 110
    .line 111
    if-gez v9, :cond_2

    .line 112
    .line 113
    cmp-long v9, v15, v12

    .line 114
    .line 115
    if-eqz v9, :cond_2

    .line 116
    .line 117
    invoke-interface {v1, v8}, Landroid/database/Cursor;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 118
    .line 119
    .line 120
    move-result v9

    .line 121
    invoke-interface {v1, v9}, Landroid/database/Cursor;->getLong(I)J

    .line 122
    .line 123
    .line 124
    move-result-wide v15

    .line 125
    invoke-static/range {v15 .. v16}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    invoke-interface {v14, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    invoke-direct {v0, v1}, Lfsl;->B(Landroid/database/Cursor;)V

    .line 133
    .line 134
    .line 135
    :cond_2
    invoke-interface {v1}, Landroid/database/Cursor;->moveToNext()Z

    .line 136
    .line 137
    .line 138
    goto :goto_2

    .line 139
    :cond_3
    iget-object v9, v0, Lfsl;->b:Landroid/content/Context;

    .line 140
    .line 141
    invoke-static {v9, v14}, Lfsg;->h(Landroid/content/Context;Ljava/util/List;)V

    .line 142
    .line 143
    .line 144
    invoke-interface {v14}, Ljava/util/List;->size()I

    .line 145
    .line 146
    .line 147
    move-result v9

    .line 148
    goto :goto_3

    .line 149
    :cond_4
    move v9, v4

    .line 150
    :goto_3
    neg-int v10, v9

    .line 151
    invoke-virtual {v7, v10}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndAdd(I)I

    .line 152
    .line 153
    .line 154
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 155
    .line 156
    .line 157
    move-result v10
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 158
    const/16 v11, 0x78

    .line 159
    .line 160
    if-ge v10, v11, :cond_6

    .line 161
    .line 162
    if-eqz v1, :cond_5

    .line 163
    .line 164
    :try_start_4
    invoke-interface {v1}, Landroid/database/Cursor;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 165
    .line 166
    .line 167
    :cond_5
    if-eqz v3, :cond_e

    .line 168
    .line 169
    goto :goto_5

    .line 170
    :cond_6
    const/16 v10, 0x63

    .line 171
    .line 172
    if-le v5, v10, :cond_a

    .line 173
    .line 174
    sub-int/2addr v6, v9

    .line 175
    if-gtz v6, :cond_7

    .line 176
    .line 177
    move v2, v4

    .line 178
    :cond_7
    :try_start_5
    invoke-interface {v3}, Landroid/database/Cursor;->isClosed()Z

    .line 179
    .line 180
    .line 181
    move-result v5

    .line 182
    if-nez v5, :cond_9

    .line 183
    .line 184
    invoke-interface {v3}, Landroid/database/Cursor;->getCount()I

    .line 185
    .line 186
    .line 187
    move-result v4

    .line 188
    new-instance v5, Ljava/util/ArrayList;

    .line 189
    .line 190
    add-int/lit8 v4, v4, -0x64

    .line 191
    .line 192
    add-int/2addr v4, v2

    .line 193
    invoke-direct {v5, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 194
    .line 195
    .line 196
    sub-int/2addr v10, v2

    .line 197
    invoke-interface {v3, v10}, Landroid/database/Cursor;->moveToPosition(I)Z

    .line 198
    .line 199
    .line 200
    :goto_4
    invoke-interface {v3}, Landroid/database/Cursor;->moveToNext()Z

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    if-eqz v2, :cond_8

    .line 205
    .line 206
    invoke-interface {v3, v8}, Landroid/database/Cursor;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 207
    .line 208
    .line 209
    move-result v2

    .line 210
    invoke-interface {v3, v2}, Landroid/database/Cursor;->getLong(I)J

    .line 211
    .line 212
    .line 213
    move-result-wide v9

    .line 214
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    invoke-interface {v5, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 219
    .line 220
    .line 221
    invoke-direct {v0, v3}, Lfsl;->B(Landroid/database/Cursor;)V

    .line 222
    .line 223
    .line 224
    goto :goto_4

    .line 225
    :cond_8
    iget-object v0, v0, Lfsl;->b:Landroid/content/Context;

    .line 226
    .line 227
    invoke-static {v0, v5}, Lfsg;->h(Landroid/content/Context;Ljava/util/List;)V

    .line 228
    .line 229
    .line 230
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 231
    .line 232
    .line 233
    move-result v4

    .line 234
    :cond_9
    neg-int v0, v4

    .line 235
    invoke-virtual {v7, v0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndAdd(I)I
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 236
    .line 237
    .line 238
    :cond_a
    if-eqz v1, :cond_b

    .line 239
    .line 240
    :try_start_6
    invoke-interface {v1}, Landroid/database/Cursor;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 241
    .line 242
    .line 243
    :cond_b
    if-eqz v3, :cond_e

    .line 244
    .line 245
    :goto_5
    :try_start_7
    invoke-interface {v3}, Landroid/database/Cursor;->close()V
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_0

    .line 246
    .line 247
    .line 248
    goto :goto_8

    .line 249
    :catchall_0
    move-exception v0

    .line 250
    move-object v2, v0

    .line 251
    if-eqz v1, :cond_c

    .line 252
    .line 253
    :try_start_8
    invoke-interface {v1}, Landroid/database/Cursor;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 254
    .line 255
    .line 256
    goto :goto_6

    .line 257
    :catchall_1
    move-exception v0

    .line 258
    :try_start_9
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 259
    .line 260
    .line 261
    :cond_c
    :goto_6
    throw v2
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 262
    :catchall_2
    move-exception v0

    .line 263
    move-object v1, v0

    .line 264
    if-eqz v3, :cond_d

    .line 265
    .line 266
    :try_start_a
    invoke-interface {v3}, Landroid/database/Cursor;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 267
    .line 268
    .line 269
    goto :goto_7

    .line 270
    :catchall_3
    move-exception v0

    .line 271
    :try_start_b
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 272
    .line 273
    .line 274
    :cond_d
    :goto_7
    throw v1
    :try_end_b
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_0

    .line 275
    :catch_0
    move-exception v0

    .line 276
    move-object v6, v0

    .line 277
    sget-object v0, Lfsl;->a:Lxhg;

    .line 278
    .line 279
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    const/16 v4, 0x402

    .line 284
    .line 285
    const-string v5, "ClipboardDataHandler.java"

    .line 286
    .line 287
    const-string v1, "Failed to delete items"

    .line 288
    .line 289
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 290
    .line 291
    const-string v3, "deleteExpiredItemsInternal"

    .line 292
    .line 293
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 294
    .line 295
    .line 296
    :cond_e
    :goto_8
    return-void
.end method

.method public final i(Ljava/lang/String;)V
    .locals 8

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lfsl;->b:Landroid/content/Context;

    .line 8
    .line 9
    const/4 v1, 0x2

    .line 10
    const-wide/16 v2, -0x1

    .line 11
    .line 12
    invoke-static {v0, v1, v2, v3}, Lfsg;->d(Landroid/content/Context;IJ)Landroid/net/Uri;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    :try_start_0
    iget-object v0, p0, Lfsl;->b:Landroid/content/Context;

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    sget-object v2, Lfsl;->B:[Ljava/lang/String;

    .line 23
    .line 24
    const-string v3, "uri = ?"

    .line 25
    .line 26
    filled-new-array {p1}, [Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    const/4 v5, 0x0

    .line 31
    invoke-virtual/range {v0 .. v5}, Landroid/content/ContentResolver;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 32
    .line 33
    .line 34
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    const/4 v0, 0x0

    .line 36
    if-eqz v1, :cond_0

    .line 37
    .line 38
    :try_start_1
    invoke-interface {v1}, Landroid/database/Cursor;->moveToFirst()Z

    .line 39
    .line 40
    .line 41
    move-result v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 42
    if-eqz v2, :cond_0

    .line 43
    .line 44
    const/4 v0, 0x1

    .line 45
    goto :goto_1

    .line 46
    :catchall_0
    move-exception v0

    .line 47
    move-object v2, v0

    .line 48
    :try_start_2
    invoke-interface {v1}, Landroid/database/Cursor;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :catchall_1
    move-exception v0

    .line 53
    :try_start_3
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 54
    .line 55
    .line 56
    :goto_0
    throw v2

    .line 57
    :cond_0
    :goto_1
    if-eqz v1, :cond_1

    .line 58
    .line 59
    invoke-interface {v1}, Landroid/database/Cursor;->close()V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 60
    .line 61
    .line 62
    :cond_1
    if-eqz v0, :cond_2

    .line 63
    .line 64
    sget-object p0, Lfsl;->a:Lxhg;

    .line 65
    .line 66
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    check-cast p0, Lxhd;

    .line 71
    .line 72
    const/16 v0, 0x38d

    .line 73
    .line 74
    const-string v1, "ClipboardDataHandler.java"

    .line 75
    .line 76
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 77
    .line 78
    const-string v3, "deleteImageFileIfNotInDatabase"

    .line 79
    .line 80
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    check-cast p0, Lxhd;

    .line 85
    .line 86
    const-string v0, "Skip deleting image files for %s because it is stored in database."

    .line 87
    .line 88
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    goto :goto_4

    .line 92
    :cond_2
    move-object v2, p1

    .line 93
    goto :goto_2

    .line 94
    :catch_0
    move-exception v0

    .line 95
    move-object v7, v0

    .line 96
    sget-object v0, Lfsl;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    const/16 v5, 0x368

    .line 103
    .line 104
    const-string v6, "ClipboardDataHandler.java"

    .line 105
    .line 106
    const-string v1, "Failed to query clipboard database for uri: %s"

    .line 107
    .line 108
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 109
    .line 110
    const-string v4, "isItemInDatabase"

    .line 111
    .line 112
    move-object v2, p1

    .line 113
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 114
    .line 115
    .line 116
    :goto_2
    iget-object p1, p0, Lfsl;->b:Landroid/content/Context;

    .line 117
    .line 118
    invoke-static {p1, v2}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 119
    .line 120
    .line 121
    move-result v0

    .line 122
    if-eqz v0, :cond_3

    .line 123
    .line 124
    :try_start_4
    invoke-static {v2}, Lxku;->H(Ljava/lang/String;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    invoke-static {v0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 129
    .line 130
    .line 131
    move-result-wide v0

    .line 132
    invoke-static {p1, v0, v1, v2}, Lfsr;->i(Landroid/content/Context;JLjava/lang/String;)V
    :try_end_4
    .catch Ljava/lang/NumberFormatException; {:try_start_4 .. :try_end_4} :catch_1

    .line 133
    .line 134
    .line 135
    goto :goto_3

    .line 136
    :catch_1
    move-exception v0

    .line 137
    move-object v7, v0

    .line 138
    sget-object v0, Lfsr;->a:Lxhg;

    .line 139
    .line 140
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    const/16 v5, 0x7f

    .line 145
    .line 146
    const-string v6, "ClipboardImageFileProviderUtils.java"

    .line 147
    .line 148
    const-string v1, "Unexpected image uri format: %s"

    .line 149
    .line 150
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 151
    .line 152
    const-string v4, "deleteImageFiles"

    .line 153
    .line 154
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 155
    .line 156
    .line 157
    invoke-static {p1, v2}, Lfsr;->h(Landroid/content/Context;Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    :cond_3
    :goto_3
    sget-object p1, Lnqi;->a:Lnqi;

    .line 161
    .line 162
    new-instance v0, Lfmk;

    .line 163
    .line 164
    const/16 v1, 0xa

    .line 165
    .line 166
    invoke-direct {v0, p0, v2, v1}, Lfmk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 167
    .line 168
    .line 169
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 170
    .line 171
    .line 172
    :goto_4
    return-void
.end method

.method public final j(Lfqz;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, v0}, Lfsl;->k(Lwyx;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lfsl;->x()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p1}, Lfqz;->j()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    iget-object v0, p0, Lfsl;->b:Landroid/content/Context;

    .line 25
    .line 26
    invoke-static {v0, p1}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    invoke-direct {p0, p1}, Lfsl;->C(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final k(Lwyx;)V
    .locals 13

    .line 1
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_9

    .line 6
    .line 7
    iget-object v0, p0, Lfsl;->k:Lfqx;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    const/4 v2, 0x0

    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    xor-int/lit8 v4, v3, 0x1

    .line 18
    .line 19
    if-nez v3, :cond_0

    .line 20
    .line 21
    invoke-virtual {p1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    check-cast v3, Lfqz;

    .line 26
    .line 27
    iget-object v3, v3, Lfqz;->e:Lj$/time/Instant;

    .line 28
    .line 29
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 30
    .line 31
    .line 32
    move-result-wide v5

    .line 33
    iget-object v3, v0, Lfqx;->d:Landroid/content/Context;

    .line 34
    .line 35
    invoke-static {v3}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    const v7, 0x7f14090d

    .line 40
    .line 41
    .line 42
    const-wide/16 v8, 0x0

    .line 43
    .line 44
    invoke-virtual {v3, v7, v8, v9}, Lcgm;->m(IJ)J

    .line 45
    .line 46
    .line 47
    move-result-wide v7

    .line 48
    cmp-long v3, v5, v7

    .line 49
    .line 50
    if-lez v3, :cond_3

    .line 51
    .line 52
    :cond_0
    iget-object v3, v0, Lfqx;->k:Lwyx;

    .line 53
    .line 54
    if-eqz v3, :cond_1

    .line 55
    .line 56
    iget-object v3, v0, Lfqx;->e:Lqhw;

    .line 57
    .line 58
    sget-object v5, Lfty;->n:Lfty;

    .line 59
    .line 60
    const/16 v6, 0x8

    .line 61
    .line 62
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    new-array v7, v1, [Ljava/lang/Object;

    .line 67
    .line 68
    aput-object v6, v7, v2

    .line 69
    .line 70
    invoke-interface {v3, v5, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    if-eq v1, v4, :cond_2

    .line 74
    .line 75
    const/4 v3, 0x0

    .line 76
    goto :goto_0

    .line 77
    :cond_2
    move-object v3, p1

    .line 78
    :goto_0
    iput-object v3, v0, Lfqx;->k:Lwyx;

    .line 79
    .line 80
    iput-boolean v2, v0, Lfqx;->n:Z

    .line 81
    .line 82
    iput-boolean v2, v0, Lfqx;->s:Z

    .line 83
    .line 84
    invoke-virtual {v0}, Lfqx;->c()V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Lfqx;->j()V

    .line 88
    .line 89
    .line 90
    :cond_3
    invoke-virtual {p0}, Lfsl;->x()Z

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    if-eqz v0, :cond_9

    .line 95
    .line 96
    invoke-virtual {p1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    check-cast v0, Lfqz;

    .line 101
    .line 102
    invoke-virtual {v0}, Lfqz;->i()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    if-eqz v0, :cond_4

    .line 111
    .line 112
    invoke-virtual {p0, p1}, Lfsl;->l(Ljava/util/List;)V

    .line 113
    .line 114
    .line 115
    return-void

    .line 116
    :cond_4
    iget-object v0, p0, Lfsl;->b:Landroid/content/Context;

    .line 117
    .line 118
    invoke-static {v0}, Lfsg;->f(Landroid/content/Context;)Lwyx;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    new-instance v3, Lwys;

    .line 123
    .line 124
    const/4 v4, 0x4

    .line 125
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    .line 126
    .line 127
    .line 128
    new-instance v4, Ljava/util/HashSet;

    .line 129
    .line 130
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 131
    .line 132
    .line 133
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 134
    .line 135
    .line 136
    move-result v5

    .line 137
    move v6, v2

    .line 138
    :goto_1
    if-ge v6, v5, :cond_8

    .line 139
    .line 140
    invoke-interface {p1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v7

    .line 144
    check-cast v7, Lfqz;

    .line 145
    .line 146
    invoke-virtual {v7}, Lfqz;->i()Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v8

    .line 150
    invoke-interface {v4, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 151
    .line 152
    .line 153
    move-result v8

    .line 154
    if-eqz v8, :cond_7

    .line 155
    .line 156
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 157
    .line 158
    .line 159
    move-result v8

    .line 160
    move v9, v2

    .line 161
    :goto_2
    if-ge v9, v8, :cond_6

    .line 162
    .line 163
    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v10

    .line 167
    check-cast v10, Lfqz;

    .line 168
    .line 169
    invoke-virtual {v7}, Lfqz;->i()Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object v11

    .line 173
    invoke-virtual {v10}, Lfqz;->i()Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object v12

    .line 177
    invoke-static {v11, v12}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 178
    .line 179
    .line 180
    move-result v11

    .line 181
    if-eqz v11, :cond_5

    .line 182
    .line 183
    invoke-virtual {v7}, Lfqz;->h()Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    move-result-object v11

    .line 187
    invoke-virtual {v10}, Lfqz;->h()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v12

    .line 191
    invoke-static {v11, v12}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    move-result v11

    .line 195
    if-eqz v11, :cond_5

    .line 196
    .line 197
    invoke-virtual {v7}, Lfqz;->j()Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object v11

    .line 201
    invoke-virtual {v10}, Lfqz;->j()Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object v10

    .line 205
    invoke-static {v11, v10}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 206
    .line 207
    .line 208
    move-result v10

    .line 209
    if-eqz v10, :cond_5

    .line 210
    .line 211
    sget-object v8, Lfsl;->a:Lxhg;

    .line 212
    .line 213
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object v8

    .line 217
    check-cast v8, Lxhd;

    .line 218
    .line 219
    const/16 v9, 0x2a9

    .line 220
    .line 221
    const-string v10, "ClipboardDataHandler.java"

    .line 222
    .line 223
    const-string v11, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 224
    .line 225
    const-string v12, "handleClipItems"

    .line 226
    .line 227
    invoke-interface {v8, v11, v12, v9, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object v8

    .line 231
    check-cast v8, Lxhd;

    .line 232
    .line 233
    const-string v9, "This copied item is a duplicate of an item that is already pinned."

    .line 234
    .line 235
    invoke-interface {v8, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v7, v1}, Lfqz;->k(Z)V

    .line 239
    .line 240
    .line 241
    goto :goto_3

    .line 242
    :cond_5
    add-int/lit8 v9, v9, 0x1

    .line 243
    .line 244
    goto :goto_2

    .line 245
    :cond_6
    invoke-virtual {v7, v2}, Lfqz;->k(Z)V

    .line 246
    .line 247
    .line 248
    :goto_3
    invoke-virtual {v3, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    :cond_7
    add-int/lit8 v6, v6, 0x1

    .line 252
    .line 253
    goto :goto_1

    .line 254
    :cond_8
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 255
    .line 256
    .line 257
    move-result-object p1

    .line 258
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 259
    .line 260
    .line 261
    move-result v0

    .line 262
    if-nez v0, :cond_9

    .line 263
    .line 264
    invoke-virtual {p0, p1}, Lfsl;->l(Ljava/util/List;)V

    .line 265
    .line 266
    .line 267
    :cond_9
    return-void
.end method

.method final l(Ljava/util/List;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lfsl;->d()Lyce;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lgbc;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    invoke-direct {v1, p0, p1, v2}, Lgbc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-interface {v0, v1}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Lfkj;

    .line 16
    .line 17
    const/4 v2, 0x5

    .line 18
    invoke-direct {v1, p0, p1, v2}, Lfkj;-><init>(Lfsl;Ljava/util/List;I)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0}, Lfsl;->d()Lyce;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    new-instance v1, Lfkj;

    .line 29
    .line 30
    const/4 v2, 0x6

    .line 31
    const/4 v3, 0x0

    .line 32
    invoke-direct {v1, p0, p1, v2, v3}, Lfkj;-><init>(Lfsl;Ljava/util/List;I[B)V

    .line 33
    .line 34
    .line 35
    sget-object p0, Lnqi;->a:Lnqi;

    .line 36
    .line 37
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final m()V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfsl;->w:Z

    .line 3
    .line 4
    iget-object v0, p0, Lfsl;->v:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 10
    .line 11
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-class v1, Lfte;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-virtual {p0, v1, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e(Ljava/lang/Class;Ljava/util/function/BiConsumer;)Lxaf;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_1

    .line 31
    .line 32
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Ljava/lang/Class;

    .line 37
    .line 38
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    instance-of v3, v2, Lfte;

    .line 43
    .line 44
    if-eqz v3, :cond_0

    .line 45
    .line 46
    check-cast v2, Lfte;

    .line 47
    .line 48
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    :cond_0
    goto :goto_0

    .line 52
    :cond_1
    sget-object p0, Lfsl;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lxhd;

    .line 59
    .line 60
    const/16 v1, 0x25f

    .line 61
    .line 62
    const-string v2, "ClipboardDataHandler.java"

    .line 63
    .line 64
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 65
    .line 66
    const-string v4, "loadClipItemConsumers"

    .line 67
    .line 68
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lxhd;

    .line 73
    .line 74
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    const-string v1, "%d clip item consumer(s) loaded"

    .line 79
    .line 80
    invoke-interface {p0, v1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 81
    .line 82
    .line 83
    return-void
.end method

.method public final n()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lfsl;->e()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    const-string v1, ""

    .line 12
    .line 13
    invoke-direct {p0, v1}, Lfsl;->C(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-object v1, p0, Lfsl;->b:Landroid/content/Context;

    .line 17
    .line 18
    invoke-static {v1, v0}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 29
    .line 30
    new-instance v2, Lfmk;

    .line 31
    .line 32
    const/16 v3, 0xb

    .line 33
    .line 34
    invoke-direct {v2, p0, v0, v3}, Lfmk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-interface {v1, v2}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 38
    .line 39
    .line 40
    :cond_0
    return-void
.end method

.method public final o(J)V
    .locals 1

    .line 1
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const-string v0, "clipboard_primary_timestamp"

    .line 9
    .line 10
    invoke-virtual {p0, v0, p1, p2}, Lcgm;->h(Ljava/lang/String;J)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final onPrimaryClipChanged()V
    .locals 1

    .line 1
    invoke-static {}, Lpmj;->f()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lfsl;->g()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final p(Lomh;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Ljava/lang/Boolean;

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    iget-object v0, p0, Lfsl;->u:Lqki;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    sget-object p0, Lnqi;->a:Lnqi;

    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lqki;->c(Ljava/util/concurrent/Executor;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {v0}, Lqki;->d()V

    .line 22
    .line 23
    .line 24
    const/4 p1, 0x0

    .line 25
    iput-boolean p1, p0, Lfsl;->w:Z

    .line 26
    .line 27
    iget-object p0, p0, Lfsl;->v:Ljava/util/ArrayList;

    .line 28
    .line 29
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 30
    .line 31
    .line 32
    :goto_0
    return-void
.end method

.method public final q(Landroid/net/Uri;)V
    .locals 12

    .line 1
    iget-object v0, p0, Lfsl;->b:Landroid/content/Context;

    .line 2
    .line 3
    const-wide/16 v1, -0x1

    .line 4
    .line 5
    const/4 v3, 0x2

    .line 6
    invoke-static {v0, v3, v1, v2}, Lfsg;->d(Landroid/content/Context;IJ)Landroid/net/Uri;

    .line 7
    .line 8
    .line 9
    move-result-object v5

    .line 10
    const/4 v1, 0x0

    .line 11
    :try_start_0
    iget-object v0, p0, Lfsl;->b:Landroid/content/Context;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    sget-object v6, Lfsl;->B:[Ljava/lang/String;

    .line 18
    .line 19
    const-string v7, "uri = ?"

    .line 20
    .line 21
    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    filled-new-array {v0}, [Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v8

    .line 29
    const/4 v9, 0x0

    .line 30
    invoke-virtual/range {v4 .. v9}, Landroid/content/ContentResolver;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 31
    .line 32
    .line 33
    move-result-object v2
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 34
    if-eqz v2, :cond_0

    .line 35
    .line 36
    :try_start_1
    invoke-interface {v2}, Landroid/database/Cursor;->moveToFirst()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    invoke-direct {p0, v2}, Lfsl;->B(Landroid/database/Cursor;)V

    .line 43
    .line 44
    .line 45
    iget-object v0, p0, Lfsl;->b:Landroid/content/Context;

    .line 46
    .line 47
    const-string v4, "_id"

    .line 48
    .line 49
    invoke-interface {v2, v4}, Landroid/database/Cursor;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    invoke-interface {v2, v4}, Landroid/database/Cursor;->getLong(I)J

    .line 54
    .line 55
    .line 56
    move-result-wide v4

    .line 57
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 58
    .line 59
    .line 60
    move-result-object v4

    .line 61
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 62
    .line 63
    .line 64
    move-result-object v4

    .line 65
    invoke-static {v0, v4}, Lfsg;->h(Landroid/content/Context;Ljava/util/List;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 66
    .line 67
    .line 68
    const/4 v0, 0x1

    .line 69
    move v1, v0

    .line 70
    goto :goto_1

    .line 71
    :catchall_0
    move-exception v0

    .line 72
    move-object v4, v0

    .line 73
    :try_start_2
    invoke-interface {v2}, Landroid/database/Cursor;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :catchall_1
    move-exception v0

    .line 78
    :try_start_3
    invoke-virtual {v4, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 79
    .line 80
    .line 81
    :goto_0
    throw v4

    .line 82
    :cond_0
    :goto_1
    if-eqz v2, :cond_1

    .line 83
    .line 84
    invoke-interface {v2}, Landroid/database/Cursor;->close()V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 85
    .line 86
    .line 87
    :cond_1
    move-object v6, p1

    .line 88
    goto :goto_2

    .line 89
    :catch_0
    move-exception v0

    .line 90
    move-object v11, v0

    .line 91
    sget-object v0, Lfsl;->a:Lxhg;

    .line 92
    .line 93
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object v4

    .line 97
    const/16 v9, 0x1e4

    .line 98
    .line 99
    const-string v10, "ClipboardDataHandler.java"

    .line 100
    .line 101
    const-string v5, "Permission Denial. Failed to delete the screenshot item %s."

    .line 102
    .line 103
    const-string v7, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 104
    .line 105
    const-string v8, "removeDeletedScreenshotItem"

    .line 106
    .line 107
    move-object v6, p1

    .line 108
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 109
    .line 110
    .line 111
    :goto_2
    sget-object p1, Lnqi;->a:Lnqi;

    .line 112
    .line 113
    new-instance v0, Lfjf;

    .line 114
    .line 115
    invoke-direct {v0, p0, v6, v1, v3}, Lfjf;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 116
    .line 117
    .line 118
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 119
    .line 120
    .line 121
    return-void
.end method

.method public final r()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lfsl;->n()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, 0x0

    .line 5
    .line 6
    invoke-virtual {p0, v0, v1}, Lfsl;->o(J)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Lfsl;->f()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final s()V
    .locals 5

    .line 1
    iget-object v0, p0, Lfsl;->p:Landroid/database/ContentObserver;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-object v1, p0, Lfsl;->p:Landroid/database/ContentObserver;

    .line 7
    .line 8
    iget-object v2, p0, Lfsl;->z:Lyce;

    .line 9
    .line 10
    new-instance v3, Lbwq;

    .line 11
    .line 12
    const/4 v4, 0x7

    .line 13
    invoke-direct {v3, p0, v0, v4, v1}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 14
    .line 15
    .line 16
    invoke-interface {v2, v3}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final t()V
    .locals 4

    .line 1
    iget-object v0, p0, Lfsl;->s:Lqzm;

    .line 2
    .line 3
    const v1, 0x7f140923

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lfqx;

    .line 14
    .line 15
    iget-object v1, p0, Lfsl;->b:Landroid/content/Context;

    .line 16
    .line 17
    iget-object v2, p0, Lfsl;->x:Lqhw;

    .line 18
    .line 19
    invoke-direct {v0, v1, v2}, Lfqx;-><init>(Landroid/content/Context;Lqhw;)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lfsl;->k:Lfqx;

    .line 23
    .line 24
    iget-object v1, p0, Lfsl;->m:Lpho;

    .line 25
    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    iget-object v2, p0, Lfsl;->A:Loki;

    .line 29
    .line 30
    iget-object v3, p0, Lfsl;->n:Landroid/view/inputmethod/EditorInfo;

    .line 31
    .line 32
    iget-boolean p0, p0, Lfsl;->r:Z

    .line 33
    .line 34
    invoke-virtual {v0, v2, v1, v3, p0}, Lfqx;->s(Loki;Lpho;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-object v0, p0, Lfsl;->k:Lfqx;

    .line 39
    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0}, Lfqx;->k()V

    .line 43
    .line 44
    .line 45
    const/4 v0, 0x0

    .line 46
    iput-object v0, p0, Lfsl;->k:Lfqx;

    .line 47
    .line 48
    :cond_1
    :goto_0
    return-void
.end method

.method public final u()V
    .locals 3

    .line 1
    iget-object v0, p0, Lfsl;->s:Lqzm;

    .line 2
    .line 3
    const v1, 0x7f140940

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lfrk;

    .line 14
    .line 15
    iget-object v1, p0, Lfsl;->b:Landroid/content/Context;

    .line 16
    .line 17
    invoke-direct {v0, v1}, Lfrk;-><init>(Landroid/content/Context;)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lfsl;->l:Lfrk;

    .line 21
    .line 22
    invoke-virtual {v0}, Lfrk;->b()V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Lfsl;->l:Lfrk;

    .line 28
    .line 29
    :goto_0
    return-void
.end method

.method public final v(Z)V
    .locals 6

    .line 1
    sget-object v0, Lfsl;->a:Lxhg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "updateScreenshotsContentObserver"

    .line 5
    .line 6
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 7
    .line 8
    const/4 v4, 0x1

    .line 9
    const-string v5, "ClipboardDataHandler.java"

    .line 10
    .line 11
    if-eqz p1, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Lxhd;

    .line 18
    .line 19
    const/16 v0, 0x14e

    .line 20
    .line 21
    invoke-interface {p1, v3, v2, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Lxhd;

    .line 26
    .line 27
    const-string v0, "Enable the feature of handling screenshots in the clipboard."

    .line 28
    .line 29
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Lfsl;->b:Landroid/content/Context;

    .line 33
    .line 34
    const/4 v0, 0x0

    .line 35
    invoke-static {p1, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    const-string v2, "clipboard_screenshot_enabled_at_least_once"

    .line 40
    .line 41
    invoke-virtual {p1, v2, v4}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 42
    .line 43
    .line 44
    iget-object p1, p0, Lfsl;->p:Landroid/database/ContentObserver;

    .line 45
    .line 46
    if-nez p1, :cond_0

    .line 47
    .line 48
    new-instance p1, Lfsk;

    .line 49
    .line 50
    invoke-direct {p1, p0}, Lfsk;-><init>(Lfsl;)V

    .line 51
    .line 52
    .line 53
    iput-object p1, p0, Lfsl;->p:Landroid/database/ContentObserver;

    .line 54
    .line 55
    iget-object v2, p0, Lfsl;->z:Lyce;

    .line 56
    .line 57
    new-instance v3, Lfmk;

    .line 58
    .line 59
    const/16 v5, 0x9

    .line 60
    .line 61
    invoke-direct {v3, p0, p1, v5, v0}, Lfmk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 62
    .line 63
    .line 64
    invoke-interface {v2, v3}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 65
    .line 66
    .line 67
    :cond_0
    iget-object p0, p0, Lfsl;->x:Lqhw;

    .line 68
    .line 69
    sget-object p1, Lfty;->m:Lfty;

    .line 70
    .line 71
    const/4 v0, 0x4

    .line 72
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    new-array v2, v4, [Ljava/lang/Object;

    .line 77
    .line 78
    aput-object v0, v2, v1

    .line 79
    .line 80
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    check-cast p1, Lxhd;

    .line 89
    .line 90
    const/16 v0, 0x156

    .line 91
    .line 92
    invoke-interface {p1, v3, v2, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    check-cast p1, Lxhd;

    .line 97
    .line 98
    const-string v0, "Disable the feature of handling screenshots in the clipboard."

    .line 99
    .line 100
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p0}, Lfsl;->s()V

    .line 104
    .line 105
    .line 106
    iget-object p0, p0, Lfsl;->x:Lqhw;

    .line 107
    .line 108
    sget-object p1, Lfty;->m:Lfty;

    .line 109
    .line 110
    const/4 v0, 0x5

    .line 111
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    new-array v2, v4, [Ljava/lang/Object;

    .line 116
    .line 117
    aput-object v0, v2, v1

    .line 118
    .line 119
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    :goto_0
    return-void
.end method

.method public final w()V
    .locals 5

    .line 1
    iget-object v0, p0, Lfsl;->k:Lfqx;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, v0, Lfqx;->k:Lwyx;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    iget-object v1, v0, Lfqx;->k:Lwyx;

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    invoke-virtual {v1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lfqz;

    .line 24
    .line 25
    invoke-virtual {v1}, Lfqz;->j()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    iget-object v0, v0, Lfqx;->d:Landroid/content/Context;

    .line 30
    .line 31
    invoke-static {v0, v1}, Lfsr;->m(Landroid/content/Context;Lfqz;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    move-object v0, v2

    .line 43
    :goto_0
    if-eqz v0, :cond_1

    .line 44
    .line 45
    invoke-virtual {p0}, Lfsl;->y()Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_1

    .line 50
    .line 51
    iget-object v1, p0, Lfsl;->z:Lyce;

    .line 52
    .line 53
    new-instance v3, Lbwq;

    .line 54
    .line 55
    const/4 v4, 0x6

    .line 56
    invoke-direct {v3, p0, v0, v4, v2}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 57
    .line 58
    .line 59
    invoke-interface {v1, v3}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 60
    .line 61
    .line 62
    :cond_1
    return-void
.end method

.method public final x()Z
    .locals 2

    .line 1
    iget-object p0, p0, Lfsl;->s:Lqzm;

    .line 2
    .line 3
    const v0, 0x7f14090f

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final y()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {}, Lqtj;->b()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    filled-new-array {v0}, [Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p0, v0}, Lqtj;->c(Landroid/content/Context;[Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method
