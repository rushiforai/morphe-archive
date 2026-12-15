.class public final Livf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lomh;


# instance fields
.field public final a:Landroid/util/LruCache;

.field private final c:Landroid/util/LruCache;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "disable_genai_cache"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Livf;->b:Lomh;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/LruCache;

    .line 5
    .line 6
    const/16 v1, 0xa

    .line 7
    .line 8
    invoke-direct {v0, v1}, Landroid/util/LruCache;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Livf;->c:Landroid/util/LruCache;

    .line 12
    .line 13
    new-instance v0, Landroid/util/LruCache;

    .line 14
    .line 15
    invoke-direct {v0, v1}, Landroid/util/LruCache;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Livf;->a:Landroid/util/LruCache;

    .line 19
    .line 20
    return-void
.end method

.method public static c(Ljava/lang/String;Lzpg;Ljava/io/File;)Ljava/lang/String;
    .locals 5

    .line 1
    :try_start_0
    const-string v0, "SHA-256"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/security/MessageDigest;->getInstance(Ljava/lang/String;)Ljava/security/MessageDigest;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 8
    .line 9
    invoke-virtual {p0, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-virtual {v0, p0}, Ljava/security/MessageDigest;->digest([B)[B

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {v0}, Ljava/security/MessageDigest;->reset()V

    .line 18
    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    invoke-virtual {p1}, Laavp;->j()[B

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-virtual {v0}, Ljava/security/MessageDigest;->reset()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move-object p1, v1

    .line 32
    :goto_0
    if-eqz p2, :cond_1

    .line 33
    .line 34
    invoke-virtual {p2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 39
    .line 40
    invoke-virtual {p2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    invoke-virtual {v0, p2}, Ljava/security/MessageDigest;->digest([B)[B

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    invoke-virtual {v0}, Ljava/security/MessageDigest;->reset()V

    .line 49
    .line 50
    .line 51
    :cond_1
    invoke-virtual {v0, p0}, Ljava/security/MessageDigest;->update([B)V

    .line 52
    .line 53
    .line 54
    if-eqz p1, :cond_2

    .line 55
    .line 56
    invoke-virtual {v0, p1}, Ljava/security/MessageDigest;->update([B)V

    .line 57
    .line 58
    .line 59
    :cond_2
    if-eqz v1, :cond_3

    .line 60
    .line 61
    invoke-virtual {v0, v1}, Ljava/security/MessageDigest;->update([B)V

    .line 62
    .line 63
    .line 64
    :cond_3
    invoke-virtual {v0}, Ljava/security/MessageDigest;->digest()[B

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    new-instance p1, Ljava/util/Formatter;

    .line 69
    .line 70
    invoke-direct {p1}, Ljava/util/Formatter;-><init>()V

    .line 71
    .line 72
    .line 73
    array-length p2, p0

    .line 74
    const/4 v0, 0x0

    .line 75
    move v1, v0

    .line 76
    :goto_1
    if-ge v1, p2, :cond_4

    .line 77
    .line 78
    aget-byte v2, p0, v1

    .line 79
    .line 80
    const-string v3, "%02x"

    .line 81
    .line 82
    invoke-static {v2}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    const/4 v4, 0x1

    .line 87
    new-array v4, v4, [Ljava/lang/Object;

    .line 88
    .line 89
    aput-object v2, v4, v0

    .line 90
    .line 91
    invoke-virtual {p1, v3, v4}, Ljava/util/Formatter;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/util/Formatter;

    .line 92
    .line 93
    .line 94
    add-int/lit8 v1, v1, 0x1

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_4
    invoke-virtual {p1}, Ljava/util/Formatter;->toString()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    invoke-virtual {p1}, Ljava/util/Formatter;->close()V
    :try_end_0
    .catch Ljava/security/NoSuchAlgorithmException; {:try_start_0 .. :try_end_0} :catch_0

    .line 102
    .line 103
    .line 104
    goto :goto_2

    .line 105
    :catch_0
    const-string p0, ""

    .line 106
    .line 107
    :goto_2
    return-object p0
.end method

.method public static g(Lwyx;)Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_1

    .line 7
    .line 8
    sget-object v0, Livf;->b:Lomh;

    .line 9
    .line 10
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {p0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lovv;

    .line 27
    .line 28
    iget-object p0, p0, Lovv;->h:Lovw;

    .line 29
    .line 30
    invoke-virtual {p0}, Lovw;->ordinal()I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    const/4 v0, 0x1

    .line 35
    if-eqz p0, :cond_0

    .line 36
    .line 37
    if-eq p0, v0, :cond_0

    .line 38
    .line 39
    const/4 v2, 0x2

    .line 40
    if-eq p0, v2, :cond_0

    .line 41
    .line 42
    const/16 v2, 0x12

    .line 43
    .line 44
    if-eq p0, v2, :cond_0

    .line 45
    .line 46
    const/16 v2, 0x15

    .line 47
    .line 48
    if-ne p0, v2, :cond_1

    .line 49
    .line 50
    :cond_0
    move v1, v0

    .line 51
    :cond_1
    return v1
.end method

.method private static h(Ljava/lang/String;Lovu;Lrmc;Lwyx;)Lxmb;
    .locals 6

    .line 1
    sget v0, Lxmf;->a:I

    .line 2
    .line 3
    sget-object v0, Lxme;->a:Lxmc;

    .line 4
    .line 5
    invoke-interface {v0}, Lxmc;->f()Lxmd;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v1, p0}, Livf;->i(Lxmd;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1}, Lovu;->name()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {v1, p0}, Livf;->i(Lxmd;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    const/4 p1, 0x0

    .line 21
    if-eqz p2, :cond_0

    .line 22
    .line 23
    move v2, p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move v2, p1

    .line 26
    :goto_0
    move-object v3, v1

    .line 27
    check-cast v3, Lxls;

    .line 28
    .line 29
    invoke-virtual {v3, v2}, Lxls;->b(B)V

    .line 30
    .line 31
    .line 32
    if-eqz p2, :cond_4

    .line 33
    .line 34
    invoke-interface {v0}, Lxmc;->f()Lxmd;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    iget-object v3, p2, Lrmc;->b:Ljava/lang/String;

    .line 39
    .line 40
    if-nez v3, :cond_1

    .line 41
    .line 42
    move p0, p1

    .line 43
    :cond_1
    move-object v4, v2

    .line 44
    check-cast v4, Lxls;

    .line 45
    .line 46
    invoke-virtual {v4, p0}, Lxls;->b(B)V

    .line 47
    .line 48
    .line 49
    if-eqz v3, :cond_2

    .line 50
    .line 51
    invoke-static {v2, v3}, Lkwf;->K(Lxmd;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    :cond_2
    iget-object p0, p2, Lrmc;->a:Ljava/util/List;

    .line 55
    .line 56
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 57
    .line 58
    .line 59
    move-result p2

    .line 60
    invoke-interface {v2, p2}, Lxmd;->j(I)V

    .line 61
    .line 62
    .line 63
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 68
    .line 69
    .line 70
    move-result p2

    .line 71
    if-eqz p2, :cond_3

    .line 72
    .line 73
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p2

    .line 77
    check-cast p2, Lrmd;

    .line 78
    .line 79
    invoke-interface {v0}, Lxmc;->f()Lxmd;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    iget-boolean v4, p2, Lrmd;->a:Z

    .line 84
    .line 85
    move-object v5, v3

    .line 86
    check-cast v5, Lxls;

    .line 87
    .line 88
    invoke-virtual {v5, v4}, Lxls;->b(B)V

    .line 89
    .line 90
    .line 91
    iget-object v4, p2, Lrmd;->b:Ljava/lang/String;

    .line 92
    .line 93
    invoke-static {v3, v4}, Lkwf;->K(Lxmd;Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    iget-object v4, p2, Lrmd;->c:Ljava/lang/String;

    .line 97
    .line 98
    invoke-static {v3, v4}, Lkwf;->K(Lxmd;Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    iget-object p2, p2, Lrmd;->d:Ljava/lang/String;

    .line 102
    .line 103
    invoke-static {v3, p2}, Lkwf;->K(Lxmd;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v3}, Lxmd;->p()Lxmb;

    .line 107
    .line 108
    .line 109
    move-result-object p2

    .line 110
    invoke-virtual {p2}, Lxmb;->e()[B

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    invoke-interface {v2, p2}, Lxmd;->k([B)V

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_3
    invoke-interface {v2}, Lxmd;->p()Lxmb;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    invoke-virtual {p0}, Lxmb;->e()[B

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    invoke-interface {v1, p0}, Lxmd;->k([B)V

    .line 127
    .line 128
    .line 129
    :cond_4
    move-object p0, p3

    .line 130
    check-cast p0, Lxed;

    .line 131
    .line 132
    iget p0, p0, Lxed;->d:I

    .line 133
    .line 134
    invoke-interface {v1, p0}, Lxmd;->j(I)V

    .line 135
    .line 136
    .line 137
    :goto_2
    if-ge p1, p0, :cond_5

    .line 138
    .line 139
    invoke-interface {p3, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object p2

    .line 143
    check-cast p2, Landroid/graphics/Bitmap;

    .line 144
    .line 145
    invoke-static {p2}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 146
    .line 147
    .line 148
    move-result v0

    .line 149
    invoke-interface {v1, v0}, Lxmd;->j(I)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {p2}, Landroid/graphics/Bitmap;->getGenerationId()I

    .line 153
    .line 154
    .line 155
    move-result p2

    .line 156
    invoke-interface {v1, p2}, Lxmd;->j(I)V

    .line 157
    .line 158
    .line 159
    add-int/lit8 p1, p1, 0x1

    .line 160
    .line 161
    goto :goto_2

    .line 162
    :cond_5
    invoke-interface {v1}, Lxmd;->p()Lxmb;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    return-object p0
.end method

.method private static i(Lxmd;Ljava/lang/String;)V
    .locals 1

    .line 1
    sget-object v0, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    array-length v0, p1

    .line 8
    invoke-interface {p0, v0}, Lxmd;->j(I)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p0, p1}, Lxmd;->k([B)V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Lovu;Lrmc;)Lwyx;
    .locals 1

    .line 1
    sget-object v0, Lxed;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3, v0}, Livf;->b(Ljava/lang/String;Lovu;Lrmc;Lwyx;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Ljava/lang/String;Lovu;Lrmc;Lwyx;)Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Livf;->c:Landroid/util/LruCache;

    .line 2
    .line 3
    invoke-static {p1, p2, p3, p4}, Livf;->h(Ljava/lang/String;Lovu;Lrmc;Lwyx;)Lxmb;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lwyx;

    .line 12
    .line 13
    return-object p0
.end method

.method public final d(Ljava/lang/String;Lovu;Lrmc;Lwyx;)V
    .locals 6

    .line 1
    sget-object v4, Lxed;->a:Lwyx;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    move-object v1, p1

    .line 5
    move-object v2, p2

    .line 6
    move-object v3, p3

    .line 7
    move-object v5, p4

    .line 8
    invoke-virtual/range {v0 .. v5}, Livf;->e(Ljava/lang/String;Lovu;Lrmc;Lwyx;Lwyx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final e(Ljava/lang/String;Lovu;Lrmc;Lwyx;Lwyx;)V
    .locals 1

    .line 1
    invoke-static {p5}, Livf;->g(Lwyx;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Livf;->c:Landroid/util/LruCache;

    .line 8
    .line 9
    invoke-static {p1, p2, p3, p4}, Livf;->h(Ljava/lang/String;Lovu;Lrmc;Lwyx;)Lxmb;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-virtual {p0, p1, p5}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object v0, p0, Livf;->c:Landroid/util/LruCache;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/util/LruCache;->evictAll()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Livf;->a:Landroid/util/LruCache;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/util/LruCache;->evictAll()V

    .line 9
    .line 10
    .line 11
    return-void
.end method
