.class public final Ldeg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/Map;

.field private static final b:Ljava/util/Set;

.field private static final c:[B

.field private static final d:[B


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ldeg;->a:Ljava/util/Map;

    .line 7
    .line 8
    new-instance v0, Ljava/util/HashSet;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Ldeg;->b:Ljava/util/Set;

    .line 14
    .line 15
    const/4 v0, 0x4

    .line 16
    new-array v0, v0, [B

    .line 17
    .line 18
    fill-array-data v0, :array_0

    .line 19
    .line 20
    .line 21
    sput-object v0, Ldeg;->c:[B

    .line 22
    .line 23
    const/4 v0, 0x3

    .line 24
    new-array v0, v0, [B

    .line 25
    .line 26
    fill-array-data v0, :array_1

    .line 27
    .line 28
    .line 29
    sput-object v0, Ldeg;->d:[B

    .line 30
    .line 31
    return-void

    .line 32
    nop

    .line 33
    :array_0
    .array-data 1
        0x50t
        0x4bt
        0x3t
        0x4t
    .end array-data

    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    .line 39
    :array_1
    .array-data 1
        0x1ft
        -0x75t
        0x8t
    .end array-data
.end method

.method public static a(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ldet;
    .locals 2

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    sget-object v0, Ldgy;->a:Ldgy;

    .line 6
    .line 7
    invoke-virtual {v0, p2}, Ldgy;->a(Ljava/lang/String;)Ldec;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    if-eqz v0, :cond_1

    .line 12
    .line 13
    new-instance p0, Ldet;

    .line 14
    .line 15
    invoke-direct {p0, v0}, Ldet;-><init>(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_1
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0, p1}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-static {p1}, Ladzx;->c(Ljava/io/InputStream;)Laeao;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-static {p1}, Laegz;->o(Laeao;)Ladzi;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    sget-object v0, Ldeg;->c:[B

    .line 36
    .line 37
    invoke-static {p1, v0}, Ldeg;->n(Ladzi;[B)Ljava/lang/Boolean;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_2

    .line 46
    .line 47
    new-instance v0, Ljava/util/zip/ZipInputStream;

    .line 48
    .line 49
    new-instance v1, Laeah;

    .line 50
    .line 51
    check-cast p1, Laeai;

    .line 52
    .line 53
    invoke-direct {v1, p1}, Laeah;-><init>(Laeai;)V

    .line 54
    .line 55
    .line 56
    invoke-direct {v0, v1}, Ljava/util/zip/ZipInputStream;-><init>(Ljava/io/InputStream;)V

    .line 57
    .line 58
    .line 59
    invoke-static {p0, v0, p2}, Ldeg;->j(Landroid/content/Context;Ljava/util/zip/ZipInputStream;Ljava/lang/String;)Ldet;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    goto :goto_1

    .line 64
    :cond_2
    invoke-static {p1}, Ldeg;->m(Ladzi;)Ljava/lang/Boolean;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    if-eqz p0, :cond_3

    .line 73
    .line 74
    new-instance p0, Ljava/util/zip/GZIPInputStream;

    .line 75
    .line 76
    new-instance v0, Laeah;

    .line 77
    .line 78
    check-cast p1, Laeai;

    .line 79
    .line 80
    invoke-direct {v0, p1}, Laeah;-><init>(Laeai;)V

    .line 81
    .line 82
    .line 83
    invoke-direct {p0, v0}, Ljava/util/zip/GZIPInputStream;-><init>(Ljava/io/InputStream;)V

    .line 84
    .line 85
    .line 86
    invoke-static {p0, p2}, Ldeg;->i(Ljava/io/InputStream;Ljava/lang/String;)Ldet;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_1

    .line 91
    :cond_3
    new-instance p0, Laeah;

    .line 92
    .line 93
    check-cast p1, Laeai;

    .line 94
    .line 95
    invoke-direct {p0, p1}, Laeah;-><init>(Laeai;)V

    .line 96
    .line 97
    .line 98
    invoke-static {p0, p2}, Ldeg;->i(Ljava/io/InputStream;Ljava/lang/String;)Ldet;

    .line 99
    .line 100
    .line 101
    move-result-object p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 102
    goto :goto_1

    .line 103
    :catch_0
    move-exception p0

    .line 104
    new-instance p1, Ldet;

    .line 105
    .line 106
    invoke-direct {p1, p0}, Ldet;-><init>(Ljava/lang/Throwable;)V

    .line 107
    .line 108
    .line 109
    move-object p0, p1

    .line 110
    :goto_1
    return-object p0
.end method

.method public static b(Landroid/content/Context;I)Ldet;
    .locals 1

    .line 1
    invoke-static {p0, p1}, Ldeg;->h(Landroid/content/Context;I)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0, p1, v0}, Ldeg;->c(Landroid/content/Context;ILjava/lang/String;)Ldet;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static c(Landroid/content/Context;ILjava/lang/String;)Ldet;
    .locals 2

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    sget-object v0, Ldgy;->a:Ldgy;

    .line 6
    .line 7
    invoke-virtual {v0, p2}, Ldgy;->a(Ljava/lang/String;)Ldec;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    if-eqz v0, :cond_1

    .line 12
    .line 13
    new-instance p0, Ldet;

    .line 14
    .line 15
    invoke-direct {p0, v0}, Ldet;-><init>(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    goto :goto_2

    .line 19
    :cond_1
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-static {p1}, Ladzx;->c(Ljava/io/InputStream;)Laeao;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    new-instance v0, Laeai;

    .line 32
    .line 33
    invoke-direct {v0, p1}, Laeai;-><init>(Laeao;)V

    .line 34
    .line 35
    .line 36
    sget-object p1, Ldeg;->c:[B

    .line 37
    .line 38
    invoke-static {v0, p1}, Ldeg;->n(Ladzi;[B)Ljava/lang/Boolean;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    if-eqz p1, :cond_2

    .line 47
    .line 48
    new-instance p1, Ljava/util/zip/ZipInputStream;

    .line 49
    .line 50
    new-instance v1, Laeah;

    .line 51
    .line 52
    invoke-direct {v1, v0}, Laeah;-><init>(Laeai;)V

    .line 53
    .line 54
    .line 55
    invoke-direct {p1, v1}, Ljava/util/zip/ZipInputStream;-><init>(Ljava/io/InputStream;)V

    .line 56
    .line 57
    .line 58
    invoke-static {p0, p1, p2}, Ldeg;->j(Landroid/content/Context;Ljava/util/zip/ZipInputStream;Ljava/lang/String;)Ldet;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    goto :goto_2

    .line 63
    :cond_2
    invoke-static {v0}, Ldeg;->m(Ladzi;)Ljava/lang/Boolean;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 68
    .line 69
    .line 70
    move-result p0
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_1

    .line 71
    const/4 p1, 0x1

    .line 72
    if-eqz p0, :cond_3

    .line 73
    .line 74
    :try_start_1
    new-instance p0, Ljava/util/zip/GZIPInputStream;

    .line 75
    .line 76
    new-instance v1, Laeah;

    .line 77
    .line 78
    invoke-direct {v1, v0}, Laeah;-><init>(Laeai;)V

    .line 79
    .line 80
    .line 81
    invoke-direct {p0, v1}, Ljava/util/zip/GZIPInputStream;-><init>(Ljava/io/InputStream;)V

    .line 82
    .line 83
    .line 84
    invoke-static {p0}, Ladzx;->c(Ljava/io/InputStream;)Laeao;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    new-instance v0, Laeai;

    .line 89
    .line 90
    invoke-direct {v0, p0}, Laeai;-><init>(Laeao;)V

    .line 91
    .line 92
    .line 93
    sget-object p0, Ldka;->a:[Ljava/lang/String;

    .line 94
    .line 95
    new-instance p0, Ldkb;

    .line 96
    .line 97
    invoke-direct {p0, v0}, Ldkb;-><init>(Ladzi;)V

    .line 98
    .line 99
    .line 100
    invoke-static {p0, p2, p1}, Ldeg;->l(Ldka;Ljava/lang/String;Z)Ldet;

    .line 101
    .line 102
    .line 103
    move-result-object p0
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_1 .. :try_end_1} :catch_1

    .line 104
    goto :goto_2

    .line 105
    :catch_0
    move-exception p0

    .line 106
    :try_start_2
    new-instance p1, Ldet;

    .line 107
    .line 108
    invoke-direct {p1, p0}, Ldet;-><init>(Ljava/lang/Throwable;)V

    .line 109
    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_3
    new-instance p0, Laeah;

    .line 113
    .line 114
    invoke-direct {p0, v0}, Laeah;-><init>(Laeai;)V

    .line 115
    .line 116
    .line 117
    invoke-static {p0}, Ladzx;->c(Ljava/io/InputStream;)Laeao;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    new-instance v0, Laeai;

    .line 122
    .line 123
    invoke-direct {v0, p0}, Laeai;-><init>(Laeao;)V

    .line 124
    .line 125
    .line 126
    sget-object p0, Ldka;->a:[Ljava/lang/String;

    .line 127
    .line 128
    new-instance p0, Ldkb;

    .line 129
    .line 130
    invoke-direct {p0, v0}, Ldkb;-><init>(Ladzi;)V

    .line 131
    .line 132
    .line 133
    invoke-static {p0, p2, p1}, Ldeg;->l(Ldka;Ljava/lang/String;Z)Ldet;

    .line 134
    .line 135
    .line 136
    move-result-object p0
    :try_end_2
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_2 .. :try_end_2} :catch_1

    .line 137
    goto :goto_2

    .line 138
    :catch_1
    move-exception p0

    .line 139
    new-instance p1, Ldet;

    .line 140
    .line 141
    invoke-direct {p1, p0}, Ldet;-><init>(Ljava/lang/Throwable;)V

    .line 142
    .line 143
    .line 144
    :goto_1
    move-object p0, p1

    .line 145
    :goto_2
    return-object p0
.end method

.method public static d(Ljava/lang/String;Ljava/util/concurrent/Callable;Ljava/lang/Runnable;)Ldev;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p0, :cond_0

    .line 3
    .line 4
    move-object v1, v0

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    sget-object v1, Ldgy;->a:Ldgy;

    .line 7
    .line 8
    invoke-virtual {v1, p0}, Ldgy;->a(Ljava/lang/String;)Ldec;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    :goto_0
    if-eqz v1, :cond_1

    .line 13
    .line 14
    new-instance v0, Ldev;

    .line 15
    .line 16
    invoke-direct {v0, v1}, Ldev;-><init>(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    :cond_1
    if-eqz p0, :cond_2

    .line 20
    .line 21
    sget-object v1, Ldeg;->a:Ljava/util/Map;

    .line 22
    .line 23
    invoke-interface {v1, p0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_2

    .line 28
    .line 29
    invoke-interface {v1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Ldev;

    .line 34
    .line 35
    :cond_2
    if-eqz v0, :cond_3

    .line 36
    .line 37
    if-eqz p2, :cond_4

    .line 38
    .line 39
    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_3
    new-instance v0, Ldev;

    .line 44
    .line 45
    const/4 p2, 0x0

    .line 46
    invoke-direct {v0, p1, p2}, Ldev;-><init>(Ljava/util/concurrent/Callable;Z)V

    .line 47
    .line 48
    .line 49
    if-eqz p0, :cond_4

    .line 50
    .line 51
    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 52
    .line 53
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 54
    .line 55
    .line 56
    new-instance v1, Lded;

    .line 57
    .line 58
    const/4 v2, 0x1

    .line 59
    invoke-direct {v1, p0, p1, v2}, Lded;-><init>(Ljava/lang/String;Ljava/util/concurrent/atomic/AtomicBoolean;I)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0, v1}, Ldev;->d(Ldep;)V

    .line 63
    .line 64
    .line 65
    new-instance v1, Lded;

    .line 66
    .line 67
    invoke-direct {v1, p0, p1, p2}, Lded;-><init>(Ljava/lang/String;Ljava/util/concurrent/atomic/AtomicBoolean;I)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ldev;->c(Ldep;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    if-nez p1, :cond_4

    .line 78
    .line 79
    sget-object p1, Ldeg;->a:Ljava/util/Map;

    .line 80
    .line 81
    invoke-interface {p1, p0, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    invoke-interface {p1}, Ljava/util/Map;->size()I

    .line 85
    .line 86
    .line 87
    move-result p0

    .line 88
    if-ne p0, v2, :cond_4

    .line 89
    .line 90
    invoke-static {}, Ldeg;->k()V

    .line 91
    .line 92
    .line 93
    :cond_4
    :goto_1
    return-object v0
.end method

.method public static e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ldev;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lftq;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, p0, p1, p2, v1}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    invoke-static {p2, v0, p0}, Ldeg;->d(Ljava/lang/String;Ljava/util/concurrent/Callable;Ljava/lang/Runnable;)Ldev;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static f(Landroid/content/Context;ILjava/lang/String;)Ldev;
    .locals 6

    .line 1
    new-instance v1, Ljava/lang/ref/WeakReference;

    .line 2
    .line 3
    invoke-direct {v1, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    new-instance v0, Lijj;

    .line 11
    .line 12
    const/4 v5, 0x1

    .line 13
    move v3, p1

    .line 14
    move-object v4, p2

    .line 15
    invoke-direct/range {v0 .. v5}, Lijj;-><init>(Ljava/lang/ref/WeakReference;Landroid/content/Context;ILjava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    invoke-static {v4, v0, p0}, Ldeg;->d(Ljava/lang/String;Ljava/util/concurrent/Callable;Ljava/lang/Runnable;)Ldev;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public static g(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ldev;
    .locals 1

    .line 1
    new-instance v0, Ldee;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2}, Ldee;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    invoke-static {p2, v0, p0}, Ldeg;->d(Ljava/lang/String;Ljava/util/concurrent/Callable;Ljava/lang/Runnable;)Ldev;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static h(Landroid/content/Context;I)Ljava/lang/String;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget p0, p0, Landroid/content/res/Configuration;->uiMode:I

    .line 10
    .line 11
    and-int/lit8 p0, p0, 0x30

    .line 12
    .line 13
    new-instance v0, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v1, "rawRes"

    .line 16
    .line 17
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const/16 v1, 0x20

    .line 21
    .line 22
    if-eq p0, v1, :cond_0

    .line 23
    .line 24
    const-string p0, "_day_"

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const-string p0, "_night_"

    .line 28
    .line 29
    :goto_0
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0
.end method

.method public static i(Ljava/io/InputStream;Ljava/lang/String;)Ldet;
    .locals 1

    .line 1
    invoke-static {p0}, Ladzx;->c(Ljava/io/InputStream;)Laeao;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Laeai;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Laeai;-><init>(Laeao;)V

    .line 8
    .line 9
    .line 10
    sget-object p0, Ldka;->a:[Ljava/lang/String;

    .line 11
    .line 12
    new-instance p0, Ldkb;

    .line 13
    .line 14
    invoke-direct {p0, v0}, Ldkb;-><init>(Ladzi;)V

    .line 15
    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    invoke-static {p0, p1, v0}, Ldeg;->l(Ldka;Ljava/lang/String;Z)Ldet;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method public static j(Landroid/content/Context;Ljava/util/zip/ZipInputStream;Ljava/lang/String;)Ldet;
    .locals 12

    .line 1
    :try_start_0
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/HashMap;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 9
    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    move-object v3, v2

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    :try_start_1
    sget-object v3, Ldgy;->a:Ldgy;

    .line 17
    .line 18
    invoke-virtual {v3, p2}, Ldgy;->a(Ljava/lang/String;)Ldec;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    :goto_0
    if-eqz v3, :cond_1

    .line 23
    .line 24
    new-instance v2, Ldet;

    .line 25
    .line 26
    invoke-direct {v2, v3}, Ldet;-><init>(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    goto/16 :goto_c

    .line 30
    .line 31
    :cond_1
    invoke-virtual {p1}, Ljava/util/zip/ZipInputStream;->getNextEntry()Ljava/util/zip/ZipEntry;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    move-object v4, v2

    .line 36
    :goto_1
    const/4 v5, 0x0

    .line 37
    if-eqz v3, :cond_9

    .line 38
    .line 39
    invoke-virtual {v3}, Ljava/util/zip/ZipEntry;->getName()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    const-string v7, "__MACOSX"

    .line 44
    .line 45
    invoke-virtual {v6, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 46
    .line 47
    .line 48
    move-result v7

    .line 49
    if-eqz v7, :cond_2

    .line 50
    .line 51
    invoke-virtual {p1}, Ljava/util/zip/ZipInputStream;->closeEntry()V

    .line 52
    .line 53
    .line 54
    goto/16 :goto_5

    .line 55
    .line 56
    :cond_2
    invoke-virtual {v3}, Ljava/util/zip/ZipEntry;->getName()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v7

    .line 60
    const-string v8, "manifest.json"

    .line 61
    .line 62
    invoke-virtual {v7, v8}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 63
    .line 64
    .line 65
    move-result v7

    .line 66
    if-eqz v7, :cond_3

    .line 67
    .line 68
    invoke-virtual {p1}, Ljava/util/zip/ZipInputStream;->closeEntry()V

    .line 69
    .line 70
    .line 71
    goto/16 :goto_5

    .line 72
    .line 73
    :cond_3
    invoke-virtual {v3}, Ljava/util/zip/ZipEntry;->getName()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    const-string v7, ".json"

    .line 78
    .line 79
    invoke-virtual {v3, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    if-eqz v3, :cond_4

    .line 84
    .line 85
    invoke-static {p1}, Ladzx;->c(Ljava/io/InputStream;)Laeao;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    invoke-static {v3}, Laegz;->o(Laeao;)Ladzi;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    sget-object v4, Ldka;->a:[Ljava/lang/String;

    .line 94
    .line 95
    new-instance v4, Ldkb;

    .line 96
    .line 97
    invoke-direct {v4, v3}, Ldkb;-><init>(Ladzi;)V

    .line 98
    .line 99
    .line 100
    invoke-static {v4, v2, v5}, Ldeg;->l(Ldka;Ljava/lang/String;Z)Ldet;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    iget-object v4, v3, Ldet;->a:Ljava/lang/Object;

    .line 105
    .line 106
    goto/16 :goto_5

    .line 107
    .line 108
    :cond_4
    const-string v3, ".png"

    .line 109
    .line 110
    invoke-virtual {v6, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 111
    .line 112
    .line 113
    move-result v3
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 114
    const-string v7, "/"

    .line 115
    .line 116
    const/4 v8, -0x1

    .line 117
    if-nez v3, :cond_8

    .line 118
    .line 119
    :try_start_2
    const-string v3, ".webp"

    .line 120
    .line 121
    invoke-virtual {v6, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 122
    .line 123
    .line 124
    move-result v3

    .line 125
    if-nez v3, :cond_8

    .line 126
    .line 127
    const-string v3, ".jpg"

    .line 128
    .line 129
    invoke-virtual {v6, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 130
    .line 131
    .line 132
    move-result v3

    .line 133
    if-nez v3, :cond_8

    .line 134
    .line 135
    const-string v3, ".jpeg"

    .line 136
    .line 137
    invoke-virtual {v6, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 138
    .line 139
    .line 140
    move-result v3

    .line 141
    if-nez v3, :cond_8

    .line 142
    .line 143
    const-string v3, ".ttf"

    .line 144
    .line 145
    invoke-virtual {v6, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 146
    .line 147
    .line 148
    move-result v3

    .line 149
    if-nez v3, :cond_5

    .line 150
    .line 151
    const-string v3, ".otf"

    .line 152
    .line 153
    invoke-virtual {v6, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 154
    .line 155
    .line 156
    move-result v3

    .line 157
    if-nez v3, :cond_5

    .line 158
    .line 159
    invoke-virtual {p1}, Ljava/util/zip/ZipInputStream;->closeEntry()V

    .line 160
    .line 161
    .line 162
    goto/16 :goto_5

    .line 163
    .line 164
    :cond_5
    invoke-virtual {v6, v7}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    array-length v6, v3

    .line 169
    add-int/2addr v6, v8

    .line 170
    aget-object v3, v3, v6

    .line 171
    .line 172
    const-string v6, "\\."

    .line 173
    .line 174
    invoke-virtual {v3, v6}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v6

    .line 178
    aget-object v6, v6, v5

    .line 179
    .line 180
    new-instance v7, Ljava/io/File;

    .line 181
    .line 182
    invoke-virtual {p0}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 183
    .line 184
    .line 185
    move-result-object v9

    .line 186
    invoke-direct {v7, v9, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    new-instance v9, Ljava/io/FileOutputStream;

    .line 190
    .line 191
    invoke-direct {v9, v7}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 192
    .line 193
    .line 194
    :try_start_3
    new-instance v9, Ljava/io/FileOutputStream;

    .line 195
    .line 196
    invoke-direct {v9, v7}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 197
    .line 198
    .line 199
    const/16 v10, 0x1000

    .line 200
    .line 201
    :try_start_4
    new-array v10, v10, [B

    .line 202
    .line 203
    :goto_2
    invoke-virtual {p1, v10}, Ljava/util/zip/ZipInputStream;->read([B)I

    .line 204
    .line 205
    .line 206
    move-result v11

    .line 207
    if-eq v11, v8, :cond_6

    .line 208
    .line 209
    invoke-virtual {v9, v10, v5, v11}, Ljava/io/OutputStream;->write([BII)V

    .line 210
    .line 211
    .line 212
    goto :goto_2

    .line 213
    :cond_6
    invoke-virtual {v9}, Ljava/io/OutputStream;->flush()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 214
    .line 215
    .line 216
    :try_start_5
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 217
    .line 218
    .line 219
    goto :goto_4

    .line 220
    :catchall_0
    move-exception v5

    .line 221
    :try_start_6
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 222
    .line 223
    .line 224
    goto :goto_3

    .line 225
    :catchall_1
    move-exception v8

    .line 226
    :try_start_7
    invoke-virtual {v5, v8}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 227
    .line 228
    .line 229
    :goto_3
    throw v5
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 230
    :catchall_2
    move-exception v5

    .line 231
    :try_start_8
    new-instance v8, Ljava/lang/StringBuilder;

    .line 232
    .line 233
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 234
    .line 235
    .line 236
    const-string v9, "Unable to save font "

    .line 237
    .line 238
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 239
    .line 240
    .line 241
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 242
    .line 243
    .line 244
    const-string v9, " to the temporary file: "

    .line 245
    .line 246
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 247
    .line 248
    .line 249
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 250
    .line 251
    .line 252
    const-string v3, ". "

    .line 253
    .line 254
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 255
    .line 256
    .line 257
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object v3

    .line 261
    invoke-static {v3, v5}, Ldkf;->b(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 262
    .line 263
    .line 264
    :goto_4
    invoke-static {v7}, Landroid/graphics/Typeface;->createFromFile(Ljava/io/File;)Landroid/graphics/Typeface;

    .line 265
    .line 266
    .line 267
    move-result-object v3

    .line 268
    invoke-virtual {v7}, Ljava/io/File;->delete()Z

    .line 269
    .line 270
    .line 271
    move-result v5

    .line 272
    if-nez v5, :cond_7

    .line 273
    .line 274
    invoke-virtual {v7}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v5

    .line 278
    new-instance v7, Ljava/lang/StringBuilder;

    .line 279
    .line 280
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 281
    .line 282
    .line 283
    const-string v8, "Failed to delete temp font file "

    .line 284
    .line 285
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 286
    .line 287
    .line 288
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 289
    .line 290
    .line 291
    const/16 v5, 0x2e

    .line 292
    .line 293
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 294
    .line 295
    .line 296
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object v5

    .line 300
    invoke-static {v5}, Ldkf;->a(Ljava/lang/String;)V

    .line 301
    .line 302
    .line 303
    :cond_7
    invoke-interface {v1, v6, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    goto :goto_5

    .line 307
    :cond_8
    invoke-virtual {v6, v7}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v3

    .line 311
    array-length v5, v3

    .line 312
    add-int/2addr v5, v8

    .line 313
    aget-object v3, v3, v5

    .line 314
    .line 315
    invoke-static {p1}, Landroid/graphics/BitmapFactory;->decodeStream(Ljava/io/InputStream;)Landroid/graphics/Bitmap;

    .line 316
    .line 317
    .line 318
    move-result-object v5

    .line 319
    invoke-interface {v0, v3, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    :goto_5
    invoke-virtual {p1}, Ljava/util/zip/ZipInputStream;->getNextEntry()Ljava/util/zip/ZipEntry;

    .line 323
    .line 324
    .line 325
    move-result-object v3
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_1
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 326
    goto/16 :goto_1

    .line 327
    .line 328
    :cond_9
    if-nez v4, :cond_a

    .line 329
    .line 330
    :try_start_9
    new-instance v2, Ldet;

    .line 331
    .line 332
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 333
    .line 334
    const-string p2, "Unable to parse composition"

    .line 335
    .line 336
    invoke-direct {p0, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    invoke-direct {v2, p0}, Ldet;-><init>(Ljava/lang/Throwable;)V

    .line 340
    .line 341
    .line 342
    goto/16 :goto_c

    .line 343
    .line 344
    :cond_a
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 349
    .line 350
    .line 351
    move-result-object p0

    .line 352
    :goto_6
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 353
    .line 354
    .line 355
    move-result v3

    .line 356
    if-eqz v3, :cond_e

    .line 357
    .line 358
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v3

    .line 362
    check-cast v3, Ljava/util/Map$Entry;

    .line 363
    .line 364
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object v6

    .line 368
    check-cast v6, Ljava/lang/String;

    .line 369
    .line 370
    move-object v7, v4

    .line 371
    check-cast v7, Ldec;

    .line 372
    .line 373
    invoke-virtual {v7}, Ldec;->d()Ljava/util/Map;

    .line 374
    .line 375
    .line 376
    move-result-object v7

    .line 377
    invoke-interface {v7}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 378
    .line 379
    .line 380
    move-result-object v7

    .line 381
    invoke-interface {v7}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 382
    .line 383
    .line 384
    move-result-object v7

    .line 385
    :goto_7
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 386
    .line 387
    .line 388
    move-result v8

    .line 389
    if-eqz v8, :cond_b

    .line 390
    .line 391
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object v8

    .line 395
    check-cast v8, Ldeo;

    .line 396
    .line 397
    iget-object v9, v8, Ldeo;->d:Ljava/lang/String;

    .line 398
    .line 399
    invoke-virtual {v9, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 400
    .line 401
    .line 402
    move-result v9

    .line 403
    if-nez v9, :cond_c

    .line 404
    .line 405
    goto :goto_7

    .line 406
    :cond_b
    move-object v8, v2

    .line 407
    :cond_c
    if-eqz v8, :cond_d

    .line 408
    .line 409
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v3

    .line 413
    check-cast v3, Landroid/graphics/Bitmap;

    .line 414
    .line 415
    iget v6, v8, Ldeo;->a:I

    .line 416
    .line 417
    iget v7, v8, Ldeo;->b:I

    .line 418
    .line 419
    invoke-static {v3, v6, v7}, Ldkn;->c(Landroid/graphics/Bitmap;II)Landroid/graphics/Bitmap;

    .line 420
    .line 421
    .line 422
    move-result-object v3

    .line 423
    iput-object v3, v8, Ldeo;->f:Landroid/graphics/Bitmap;

    .line 424
    .line 425
    :cond_d
    goto :goto_6

    .line 426
    :cond_e
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 427
    .line 428
    .line 429
    move-result-object p0

    .line 430
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 431
    .line 432
    .line 433
    move-result-object p0

    .line 434
    :goto_8
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 435
    .line 436
    .line 437
    move-result v1

    .line 438
    const/4 v3, 0x1

    .line 439
    if-eqz v1, :cond_12

    .line 440
    .line 441
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    move-result-object v1

    .line 445
    check-cast v1, Ljava/util/Map$Entry;

    .line 446
    .line 447
    move-object v6, v4

    .line 448
    check-cast v6, Ldec;

    .line 449
    .line 450
    iget-object v6, v6, Ldec;->d:Ljava/util/Map;

    .line 451
    .line 452
    invoke-interface {v6}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 453
    .line 454
    .line 455
    move-result-object v6

    .line 456
    invoke-interface {v6}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 457
    .line 458
    .line 459
    move-result-object v6

    .line 460
    move v7, v5

    .line 461
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 462
    .line 463
    .line 464
    move-result v8

    .line 465
    if-eqz v8, :cond_10

    .line 466
    .line 467
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 468
    .line 469
    .line 470
    move-result-object v8

    .line 471
    check-cast v8, Ldgu;

    .line 472
    .line 473
    iget-object v9, v8, Ldgu;->a:Ljava/lang/String;

    .line 474
    .line 475
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    move-result-object v10

    .line 479
    invoke-virtual {v9, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 480
    .line 481
    .line 482
    move-result v9

    .line 483
    if-eqz v9, :cond_f

    .line 484
    .line 485
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 486
    .line 487
    .line 488
    move-result-object v7

    .line 489
    check-cast v7, Landroid/graphics/Typeface;

    .line 490
    .line 491
    iput-object v7, v8, Ldgu;->d:Landroid/graphics/Typeface;

    .line 492
    .line 493
    move v7, v3

    .line 494
    :cond_f
    goto :goto_9

    .line 495
    :cond_10
    if-nez v7, :cond_11

    .line 496
    .line 497
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 498
    .line 499
    .line 500
    move-result-object v1

    .line 501
    check-cast v1, Ljava/lang/String;

    .line 502
    .line 503
    new-instance v3, Ljava/lang/StringBuilder;

    .line 504
    .line 505
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 506
    .line 507
    .line 508
    const-string v6, "Parsed font for "

    .line 509
    .line 510
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 511
    .line 512
    .line 513
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 514
    .line 515
    .line 516
    const-string v1, " however it was not found in the animation."

    .line 517
    .line 518
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 519
    .line 520
    .line 521
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 522
    .line 523
    .line 524
    move-result-object v1

    .line 525
    invoke-static {v1}, Ldkf;->a(Ljava/lang/String;)V

    .line 526
    .line 527
    .line 528
    :cond_11
    goto :goto_8

    .line 529
    :cond_12
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 530
    .line 531
    .line 532
    move-result p0

    .line 533
    if-eqz p0, :cond_14

    .line 534
    .line 535
    move-object p0, v4

    .line 536
    check-cast p0, Ldec;

    .line 537
    .line 538
    invoke-virtual {p0}, Ldec;->d()Ljava/util/Map;

    .line 539
    .line 540
    .line 541
    move-result-object p0

    .line 542
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 543
    .line 544
    .line 545
    move-result-object p0

    .line 546
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 547
    .line 548
    .line 549
    move-result-object p0

    .line 550
    :goto_a
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 551
    .line 552
    .line 553
    move-result v0

    .line 554
    if-eqz v0, :cond_14

    .line 555
    .line 556
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    check-cast v0, Ljava/util/Map$Entry;

    .line 561
    .line 562
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 563
    .line 564
    .line 565
    move-result-object v0

    .line 566
    check-cast v0, Ldeo;

    .line 567
    .line 568
    if-eqz v0, :cond_16

    .line 569
    .line 570
    iget-object v1, v0, Ldeo;->d:Ljava/lang/String;

    .line 571
    .line 572
    new-instance v6, Landroid/graphics/BitmapFactory$Options;

    .line 573
    .line 574
    invoke-direct {v6}, Landroid/graphics/BitmapFactory$Options;-><init>()V

    .line 575
    .line 576
    .line 577
    iput-boolean v3, v6, Landroid/graphics/BitmapFactory$Options;->inScaled:Z

    .line 578
    .line 579
    const/16 v7, 0xa0

    .line 580
    .line 581
    iput v7, v6, Landroid/graphics/BitmapFactory$Options;->inDensity:I

    .line 582
    .line 583
    const-string v7, "data:"

    .line 584
    .line 585
    invoke-virtual {v1, v7}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 586
    .line 587
    .line 588
    move-result v7

    .line 589
    if-eqz v7, :cond_13

    .line 590
    .line 591
    const-string v7, "base64,"

    .line 592
    .line 593
    invoke-virtual {v1, v7}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 594
    .line 595
    .line 596
    move-result v7
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 597
    if-lez v7, :cond_13

    .line 598
    .line 599
    const/16 v7, 0x2c

    .line 600
    .line 601
    :try_start_a
    invoke-virtual {v1, v7}, Ljava/lang/String;->indexOf(I)I

    .line 602
    .line 603
    .line 604
    move-result v7

    .line 605
    add-int/2addr v7, v3

    .line 606
    invoke-virtual {v1, v7}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 607
    .line 608
    .line 609
    move-result-object v1

    .line 610
    invoke-static {v1, v5}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 611
    .line 612
    .line 613
    move-result-object v1
    :try_end_a
    .catch Ljava/lang/IllegalArgumentException; {:try_start_a .. :try_end_a} :catch_0
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 614
    :try_start_b
    array-length v7, v1

    .line 615
    invoke-static {v1, v5, v7, v6}, Landroid/graphics/BitmapFactory;->decodeByteArray([BIILandroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 616
    .line 617
    .line 618
    move-result-object v1

    .line 619
    iget v6, v0, Ldeo;->a:I

    .line 620
    .line 621
    iget v7, v0, Ldeo;->b:I

    .line 622
    .line 623
    invoke-static {v1, v6, v7}, Ldkn;->c(Landroid/graphics/Bitmap;II)Landroid/graphics/Bitmap;

    .line 624
    .line 625
    .line 626
    move-result-object v1

    .line 627
    iput-object v1, v0, Ldeo;->f:Landroid/graphics/Bitmap;

    .line 628
    .line 629
    goto :goto_b

    .line 630
    :catch_0
    move-exception p0

    .line 631
    const-string p2, "data URL did not have correct base64 format."

    .line 632
    .line 633
    invoke-static {p2, p0}, Ldkf;->b(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 634
    .line 635
    .line 636
    goto :goto_c

    .line 637
    :cond_13
    :goto_b
    goto :goto_a

    .line 638
    :cond_14
    if-eqz p2, :cond_15

    .line 639
    .line 640
    sget-object p0, Ldgy;->a:Ldgy;

    .line 641
    .line 642
    move-object v0, v4

    .line 643
    check-cast v0, Ldec;

    .line 644
    .line 645
    invoke-virtual {p0, p2, v0}, Ldgy;->b(Ljava/lang/String;Ldec;)V

    .line 646
    .line 647
    .line 648
    :cond_15
    new-instance v2, Ldet;

    .line 649
    .line 650
    invoke-direct {v2, v4}, Ldet;-><init>(Ljava/lang/Object;)V

    .line 651
    .line 652
    .line 653
    goto :goto_c

    .line 654
    :catch_1
    move-exception p0

    .line 655
    new-instance v2, Ldet;

    .line 656
    .line 657
    invoke-direct {v2, p0}, Ldet;-><init>(Ljava/lang/Throwable;)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 658
    .line 659
    .line 660
    :cond_16
    :goto_c
    sget-object p0, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 661
    .line 662
    invoke-static {p1}, Lrfl;->W(Ljava/io/Closeable;)V

    .line 663
    .line 664
    .line 665
    return-object v2

    .line 666
    :catchall_3
    move-exception p0

    .line 667
    sget-object p2, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 668
    .line 669
    invoke-static {p1}, Lrfl;->W(Ljava/io/Closeable;)V

    .line 670
    .line 671
    .line 672
    throw p0
.end method

.method public static k()V
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    sget-object v1, Ldeg;->b:Ljava/util/Set;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    :goto_0
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-ge v1, v2, :cond_0

    .line 14
    .line 15
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    check-cast v2, Ldew;

    .line 20
    .line 21
    invoke-interface {v2}, Ldew;->a()V

    .line 22
    .line 23
    .line 24
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-void
.end method

.method private static l(Ldka;Ljava/lang/String;Z)Ldet;
    .locals 32

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    move-object v3, v2

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    :try_start_0
    sget-object v3, Ldgy;->a:Ldgy;

    .line 11
    .line 12
    invoke-virtual {v3, v0}, Ldgy;->a(Ljava/lang/String;)Ldec;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    :goto_0
    if-eqz v3, :cond_1

    .line 17
    .line 18
    new-instance v0, Ldet;

    .line 19
    .line 20
    invoke-direct {v0, v3}, Ldet;-><init>(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    goto/16 :goto_1e

    .line 24
    .line 25
    :cond_1
    sget-object v3, Ldjl;->a:Lgna;

    .line 26
    .line 27
    sget-object v3, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 28
    .line 29
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    iget v3, v3, Landroid/util/DisplayMetrics;->density:F

    .line 38
    .line 39
    new-instance v4, Lbah;

    .line 40
    .line 41
    const/16 v5, 0xa

    .line 42
    .line 43
    invoke-direct {v4, v5}, Lbah;-><init>(I)V

    .line 44
    .line 45
    .line 46
    new-instance v6, Ljava/util/ArrayList;

    .line 47
    .line 48
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 49
    .line 50
    .line 51
    new-instance v7, Ljava/util/HashMap;

    .line 52
    .line 53
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    .line 54
    .line 55
    .line 56
    new-instance v8, Ljava/util/HashMap;

    .line 57
    .line 58
    invoke-direct {v8}, Ljava/util/HashMap;-><init>()V

    .line 59
    .line 60
    .line 61
    new-instance v9, Ljava/util/HashMap;

    .line 62
    .line 63
    invoke-direct {v9}, Ljava/util/HashMap;-><init>()V

    .line 64
    .line 65
    .line 66
    new-instance v10, Ljava/util/ArrayList;

    .line 67
    .line 68
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 69
    .line 70
    .line 71
    new-instance v11, Lbas;

    .line 72
    .line 73
    invoke-direct {v11, v2}, Lbas;-><init>([B)V

    .line 74
    .line 75
    .line 76
    new-instance v12, Ldec;

    .line 77
    .line 78
    invoke-direct {v12}, Ldec;-><init>()V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v1}, Ldka;->h()V

    .line 82
    .line 83
    .line 84
    const/4 v2, 0x0

    .line 85
    const/4 v13, 0x0

    .line 86
    const/4 v15, 0x0

    .line 87
    const/16 v16, 0x0

    .line 88
    .line 89
    const/16 v17, 0x0

    .line 90
    .line 91
    :goto_1
    invoke-virtual {v1}, Ldka;->n()Z

    .line 92
    .line 93
    .line 94
    move-result v18

    .line 95
    if-eqz v18, :cond_29

    .line 96
    .line 97
    sget-object v5, Ldjl;->a:Lgna;

    .line 98
    .line 99
    invoke-virtual {v1, v5}, Ldka;->q(Lgna;)I

    .line 100
    .line 101
    .line 102
    move-result v5

    .line 103
    const/4 v14, 0x4

    .line 104
    packed-switch v5, :pswitch_data_0

    .line 105
    .line 106
    .line 107
    move/from16 v23, v3

    .line 108
    .line 109
    move/from16 v24, v13

    .line 110
    .line 111
    move/from16 v31, v15

    .line 112
    .line 113
    invoke-virtual {v1}, Ldka;->l()V

    .line 114
    .line 115
    .line 116
    goto/16 :goto_1a

    .line 117
    .line 118
    :pswitch_0
    invoke-virtual {v1}, Ldka;->g()V

    .line 119
    .line 120
    .line 121
    :goto_2
    invoke-virtual {v1}, Ldka;->n()Z

    .line 122
    .line 123
    .line 124
    move-result v5

    .line 125
    if-eqz v5, :cond_6

    .line 126
    .line 127
    invoke-virtual {v1}, Ldka;->h()V

    .line 128
    .line 129
    .line 130
    const/4 v5, 0x0

    .line 131
    const/4 v14, 0x0

    .line 132
    :goto_3
    invoke-virtual {v1}, Ldka;->n()Z

    .line 133
    .line 134
    .line 135
    move-result v20

    .line 136
    move/from16 v23, v3

    .line 137
    .line 138
    if-eqz v20, :cond_5

    .line 139
    .line 140
    sget-object v3, Ldjl;->d:Lgna;

    .line 141
    .line 142
    invoke-virtual {v1, v3}, Ldka;->q(Lgna;)I

    .line 143
    .line 144
    .line 145
    move-result v3

    .line 146
    if-eqz v3, :cond_4

    .line 147
    .line 148
    const/4 v0, 0x1

    .line 149
    if-eq v3, v0, :cond_3

    .line 150
    .line 151
    const/4 v0, 0x2

    .line 152
    if-eq v3, v0, :cond_2

    .line 153
    .line 154
    invoke-virtual {v1}, Ldka;->l()V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v1}, Ldka;->m()V

    .line 158
    .line 159
    .line 160
    goto :goto_4

    .line 161
    :cond_2
    invoke-virtual {v1}, Ldka;->a()D

    .line 162
    .line 163
    .line 164
    :goto_4
    move v0, v13

    .line 165
    goto :goto_5

    .line 166
    :cond_3
    move v0, v13

    .line 167
    invoke-virtual {v1}, Ldka;->a()D

    .line 168
    .line 169
    .line 170
    move-result-wide v13

    .line 171
    double-to-float v14, v13

    .line 172
    goto :goto_5

    .line 173
    :cond_4
    move v0, v13

    .line 174
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v5

    .line 178
    :goto_5
    move v13, v0

    .line 179
    move/from16 v3, v23

    .line 180
    .line 181
    goto :goto_3

    .line 182
    :cond_5
    move v0, v13

    .line 183
    invoke-virtual {v1}, Ldka;->j()V

    .line 184
    .line 185
    .line 186
    new-instance v3, Lvbh;

    .line 187
    .line 188
    invoke-direct {v3, v5, v14}, Lvbh;-><init>(Ljava/lang/String;F)V

    .line 189
    .line 190
    .line 191
    invoke-interface {v10, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    move v13, v0

    .line 195
    move/from16 v3, v23

    .line 196
    .line 197
    goto :goto_2

    .line 198
    :cond_6
    move/from16 v23, v3

    .line 199
    .line 200
    move v0, v13

    .line 201
    invoke-virtual {v1}, Ldka;->i()V

    .line 202
    .line 203
    .line 204
    goto/16 :goto_c

    .line 205
    .line 206
    :pswitch_1
    move/from16 v23, v3

    .line 207
    .line 208
    move v0, v13

    .line 209
    invoke-virtual {v1}, Ldka;->g()V

    .line 210
    .line 211
    .line 212
    :goto_6
    invoke-virtual {v1}, Ldka;->n()Z

    .line 213
    .line 214
    .line 215
    move-result v3

    .line 216
    if-eqz v3, :cond_11

    .line 217
    .line 218
    sget-object v3, Ldjc;->a:Lgna;

    .line 219
    .line 220
    new-instance v3, Ljava/util/ArrayList;

    .line 221
    .line 222
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v1}, Ldka;->h()V

    .line 226
    .line 227
    .line 228
    const-wide/16 v24, 0x0

    .line 229
    .line 230
    move-wide/from16 v27, v24

    .line 231
    .line 232
    const/16 v26, 0x0

    .line 233
    .line 234
    const/16 v29, 0x0

    .line 235
    .line 236
    const/16 v30, 0x0

    .line 237
    .line 238
    :goto_7
    invoke-virtual {v1}, Ldka;->n()Z

    .line 239
    .line 240
    .line 241
    move-result v5

    .line 242
    if-eqz v5, :cond_10

    .line 243
    .line 244
    sget-object v5, Ldjc;->a:Lgna;

    .line 245
    .line 246
    invoke-virtual {v1, v5}, Ldka;->q(Lgna;)I

    .line 247
    .line 248
    .line 249
    move-result v5

    .line 250
    if-eqz v5, :cond_f

    .line 251
    .line 252
    const/4 v13, 0x1

    .line 253
    if-eq v5, v13, :cond_e

    .line 254
    .line 255
    const/4 v13, 0x2

    .line 256
    if-eq v5, v13, :cond_d

    .line 257
    .line 258
    const/4 v13, 0x3

    .line 259
    if-eq v5, v13, :cond_c

    .line 260
    .line 261
    if-eq v5, v14, :cond_b

    .line 262
    .line 263
    const/4 v13, 0x5

    .line 264
    if-eq v5, v13, :cond_7

    .line 265
    .line 266
    invoke-virtual {v1}, Ldka;->l()V

    .line 267
    .line 268
    .line 269
    invoke-virtual {v1}, Ldka;->m()V

    .line 270
    .line 271
    .line 272
    goto :goto_b

    .line 273
    :cond_7
    invoke-virtual {v1}, Ldka;->h()V

    .line 274
    .line 275
    .line 276
    :goto_8
    invoke-virtual {v1}, Ldka;->n()Z

    .line 277
    .line 278
    .line 279
    move-result v5

    .line 280
    if-eqz v5, :cond_a

    .line 281
    .line 282
    sget-object v5, Ldjc;->b:Lgna;

    .line 283
    .line 284
    invoke-virtual {v1, v5}, Ldka;->q(Lgna;)I

    .line 285
    .line 286
    .line 287
    move-result v5

    .line 288
    if-eqz v5, :cond_8

    .line 289
    .line 290
    invoke-virtual {v1}, Ldka;->l()V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v1}, Ldka;->m()V

    .line 294
    .line 295
    .line 296
    goto :goto_a

    .line 297
    :cond_8
    invoke-virtual {v1}, Ldka;->g()V

    .line 298
    .line 299
    .line 300
    :goto_9
    invoke-virtual {v1}, Ldka;->n()Z

    .line 301
    .line 302
    .line 303
    move-result v5

    .line 304
    if-eqz v5, :cond_9

    .line 305
    .line 306
    invoke-static {v1, v12}, Ldiy;->a(Ldka;Ldec;)Ldho;

    .line 307
    .line 308
    .line 309
    move-result-object v5

    .line 310
    check-cast v5, Ldia;

    .line 311
    .line 312
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    goto :goto_9

    .line 316
    :cond_9
    invoke-virtual {v1}, Ldka;->i()V

    .line 317
    .line 318
    .line 319
    :goto_a
    goto :goto_8

    .line 320
    :cond_a
    invoke-virtual {v1}, Ldka;->j()V

    .line 321
    .line 322
    .line 323
    goto :goto_b

    .line 324
    :cond_b
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object v30

    .line 328
    goto :goto_b

    .line 329
    :cond_c
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object v29

    .line 333
    goto :goto_b

    .line 334
    :cond_d
    invoke-virtual {v1}, Ldka;->a()D

    .line 335
    .line 336
    .line 337
    move-result-wide v24

    .line 338
    move-wide/from16 v27, v24

    .line 339
    .line 340
    goto :goto_b

    .line 341
    :cond_e
    invoke-virtual {v1}, Ldka;->a()D

    .line 342
    .line 343
    .line 344
    goto :goto_b

    .line 345
    :cond_f
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 346
    .line 347
    .line 348
    move-result-object v5

    .line 349
    const/4 v13, 0x0

    .line 350
    invoke-virtual {v5, v13}, Ljava/lang/String;->charAt(I)C

    .line 351
    .line 352
    .line 353
    move-result v5

    .line 354
    move/from16 v26, v5

    .line 355
    .line 356
    :goto_b
    goto :goto_7

    .line 357
    :cond_10
    invoke-virtual {v1}, Ldka;->j()V

    .line 358
    .line 359
    .line 360
    new-instance v24, Ldgv;

    .line 361
    .line 362
    move-object/from16 v25, v3

    .line 363
    .line 364
    invoke-direct/range {v24 .. v30}, Ldgv;-><init>(Ljava/util/List;CDLjava/lang/String;Ljava/lang/String;)V

    .line 365
    .line 366
    .line 367
    move-object/from16 v3, v24

    .line 368
    .line 369
    invoke-virtual {v3}, Ldgv;->hashCode()I

    .line 370
    .line 371
    .line 372
    move-result v5

    .line 373
    invoke-virtual {v11, v5, v3}, Lbas;->d(ILjava/lang/Object;)V

    .line 374
    .line 375
    .line 376
    goto/16 :goto_6

    .line 377
    .line 378
    :cond_11
    invoke-virtual {v1}, Ldka;->i()V

    .line 379
    .line 380
    .line 381
    :goto_c
    move/from16 v24, v0

    .line 382
    .line 383
    goto/16 :goto_12

    .line 384
    .line 385
    :pswitch_2
    move/from16 v23, v3

    .line 386
    .line 387
    move v0, v13

    .line 388
    invoke-virtual {v1}, Ldka;->h()V

    .line 389
    .line 390
    .line 391
    :goto_d
    invoke-virtual {v1}, Ldka;->n()Z

    .line 392
    .line 393
    .line 394
    move-result v3

    .line 395
    if-eqz v3, :cond_19

    .line 396
    .line 397
    sget-object v3, Ldjl;->c:Lgna;

    .line 398
    .line 399
    invoke-virtual {v1, v3}, Ldka;->q(Lgna;)I

    .line 400
    .line 401
    .line 402
    move-result v3

    .line 403
    if-eqz v3, :cond_12

    .line 404
    .line 405
    invoke-virtual {v1}, Ldka;->l()V

    .line 406
    .line 407
    .line 408
    invoke-virtual {v1}, Ldka;->m()V

    .line 409
    .line 410
    .line 411
    move/from16 v24, v0

    .line 412
    .line 413
    goto :goto_11

    .line 414
    :cond_12
    invoke-virtual {v1}, Ldka;->g()V

    .line 415
    .line 416
    .line 417
    :goto_e
    invoke-virtual {v1}, Ldka;->n()Z

    .line 418
    .line 419
    .line 420
    move-result v3

    .line 421
    if-eqz v3, :cond_18

    .line 422
    .line 423
    sget-object v3, Ldjd;->a:Lgna;

    .line 424
    .line 425
    invoke-virtual {v1}, Ldka;->h()V

    .line 426
    .line 427
    .line 428
    const/4 v3, 0x0

    .line 429
    const/4 v5, 0x0

    .line 430
    const/4 v13, 0x0

    .line 431
    :goto_f
    invoke-virtual {v1}, Ldka;->n()Z

    .line 432
    .line 433
    .line 434
    move-result v14

    .line 435
    if-eqz v14, :cond_17

    .line 436
    .line 437
    sget-object v14, Ldjd;->a:Lgna;

    .line 438
    .line 439
    invoke-virtual {v1, v14}, Ldka;->q(Lgna;)I

    .line 440
    .line 441
    .line 442
    move-result v14

    .line 443
    if-eqz v14, :cond_16

    .line 444
    .line 445
    move/from16 v24, v0

    .line 446
    .line 447
    const/4 v0, 0x1

    .line 448
    if-eq v14, v0, :cond_15

    .line 449
    .line 450
    const/4 v0, 0x2

    .line 451
    if-eq v14, v0, :cond_14

    .line 452
    .line 453
    const/4 v0, 0x3

    .line 454
    if-eq v14, v0, :cond_13

    .line 455
    .line 456
    invoke-virtual {v1}, Ldka;->l()V

    .line 457
    .line 458
    .line 459
    invoke-virtual {v1}, Ldka;->m()V

    .line 460
    .line 461
    .line 462
    goto :goto_10

    .line 463
    :cond_13
    invoke-virtual {v1}, Ldka;->a()D

    .line 464
    .line 465
    .line 466
    goto :goto_10

    .line 467
    :cond_14
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 468
    .line 469
    .line 470
    move-result-object v13

    .line 471
    goto :goto_10

    .line 472
    :cond_15
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 473
    .line 474
    .line 475
    move-result-object v5

    .line 476
    goto :goto_10

    .line 477
    :cond_16
    move/from16 v24, v0

    .line 478
    .line 479
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 480
    .line 481
    .line 482
    move-result-object v3

    .line 483
    :goto_10
    move/from16 v0, v24

    .line 484
    .line 485
    goto :goto_f

    .line 486
    :cond_17
    move/from16 v24, v0

    .line 487
    .line 488
    invoke-virtual {v1}, Ldka;->j()V

    .line 489
    .line 490
    .line 491
    new-instance v0, Ldgu;

    .line 492
    .line 493
    invoke-direct {v0, v3, v5, v13}, Ldgu;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 494
    .line 495
    .line 496
    iget-object v3, v0, Ldgu;->b:Ljava/lang/String;

    .line 497
    .line 498
    invoke-interface {v9, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    move/from16 v0, v24

    .line 502
    .line 503
    goto :goto_e

    .line 504
    :cond_18
    move/from16 v24, v0

    .line 505
    .line 506
    invoke-virtual {v1}, Ldka;->i()V

    .line 507
    .line 508
    .line 509
    :goto_11
    move/from16 v0, v24

    .line 510
    .line 511
    goto :goto_d

    .line 512
    :cond_19
    move/from16 v24, v0

    .line 513
    .line 514
    invoke-virtual {v1}, Ldka;->j()V

    .line 515
    .line 516
    .line 517
    :goto_12
    move/from16 v31, v15

    .line 518
    .line 519
    goto/16 :goto_1b

    .line 520
    .line 521
    :pswitch_3
    move/from16 v23, v3

    .line 522
    .line 523
    move/from16 v24, v13

    .line 524
    .line 525
    invoke-virtual {v1}, Ldka;->g()V

    .line 526
    .line 527
    .line 528
    :goto_13
    invoke-virtual {v1}, Ldka;->n()Z

    .line 529
    .line 530
    .line 531
    move-result v0

    .line 532
    if-eqz v0, :cond_23

    .line 533
    .line 534
    new-instance v0, Ljava/util/ArrayList;

    .line 535
    .line 536
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 537
    .line 538
    .line 539
    new-instance v3, Lbah;

    .line 540
    .line 541
    const/16 v5, 0xa

    .line 542
    .line 543
    invoke-direct {v3, v5}, Lbah;-><init>(I)V

    .line 544
    .line 545
    .line 546
    invoke-virtual {v1}, Ldka;->h()V

    .line 547
    .line 548
    .line 549
    const/16 v26, 0x0

    .line 550
    .line 551
    const/16 v27, 0x0

    .line 552
    .line 553
    const/16 v28, 0x0

    .line 554
    .line 555
    const/16 v29, 0x0

    .line 556
    .line 557
    const/16 v30, 0x0

    .line 558
    .line 559
    :goto_14
    invoke-virtual {v1}, Ldka;->n()Z

    .line 560
    .line 561
    .line 562
    move-result v13

    .line 563
    if-eqz v13, :cond_21

    .line 564
    .line 565
    sget-object v13, Ldjl;->b:Lgna;

    .line 566
    .line 567
    invoke-virtual {v1, v13}, Ldka;->q(Lgna;)I

    .line 568
    .line 569
    .line 570
    move-result v13

    .line 571
    if-eqz v13, :cond_20

    .line 572
    .line 573
    const/4 v5, 0x1

    .line 574
    if-eq v13, v5, :cond_1e

    .line 575
    .line 576
    const/4 v5, 0x2

    .line 577
    if-eq v13, v5, :cond_1d

    .line 578
    .line 579
    const/4 v5, 0x3

    .line 580
    if-eq v13, v5, :cond_1c

    .line 581
    .line 582
    if-eq v13, v14, :cond_1b

    .line 583
    .line 584
    const/4 v5, 0x5

    .line 585
    if-eq v13, v5, :cond_1a

    .line 586
    .line 587
    invoke-virtual {v1}, Ldka;->l()V

    .line 588
    .line 589
    .line 590
    invoke-virtual {v1}, Ldka;->m()V

    .line 591
    .line 592
    .line 593
    goto :goto_15

    .line 594
    :cond_1a
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 595
    .line 596
    .line 597
    move-result-object v30

    .line 598
    goto :goto_15

    .line 599
    :cond_1b
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 600
    .line 601
    .line 602
    move-result-object v29

    .line 603
    goto :goto_15

    .line 604
    :cond_1c
    invoke-virtual {v1}, Ldka;->b()I

    .line 605
    .line 606
    .line 607
    move-result v13

    .line 608
    move/from16 v27, v13

    .line 609
    .line 610
    goto :goto_15

    .line 611
    :cond_1d
    invoke-virtual {v1}, Ldka;->b()I

    .line 612
    .line 613
    .line 614
    move-result v13

    .line 615
    move/from16 v26, v13

    .line 616
    .line 617
    :goto_15
    move/from16 v31, v15

    .line 618
    .line 619
    goto :goto_17

    .line 620
    :cond_1e
    invoke-virtual {v1}, Ldka;->g()V

    .line 621
    .line 622
    .line 623
    :goto_16
    invoke-virtual {v1}, Ldka;->n()Z

    .line 624
    .line 625
    .line 626
    move-result v13

    .line 627
    if-eqz v13, :cond_1f

    .line 628
    .line 629
    invoke-static {v1, v12}, Ldjk;->a(Ldka;Ldec;)Ldii;

    .line 630
    .line 631
    .line 632
    move-result-object v13

    .line 633
    move/from16 v31, v15

    .line 634
    .line 635
    iget-wide v14, v13, Ldii;->d:J

    .line 636
    .line 637
    invoke-virtual {v3, v14, v15, v13}, Lbah;->g(JLjava/lang/Object;)V

    .line 638
    .line 639
    .line 640
    invoke-interface {v0, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 641
    .line 642
    .line 643
    move/from16 v15, v31

    .line 644
    .line 645
    goto :goto_16

    .line 646
    :cond_1f
    move/from16 v31, v15

    .line 647
    .line 648
    invoke-virtual {v1}, Ldka;->i()V

    .line 649
    .line 650
    .line 651
    goto :goto_17

    .line 652
    :cond_20
    move/from16 v31, v15

    .line 653
    .line 654
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 655
    .line 656
    .line 657
    move-result-object v28

    .line 658
    :goto_17
    move/from16 v15, v31

    .line 659
    .line 660
    const/4 v14, 0x4

    .line 661
    goto :goto_14

    .line 662
    :cond_21
    move/from16 v31, v15

    .line 663
    .line 664
    invoke-virtual {v1}, Ldka;->j()V

    .line 665
    .line 666
    .line 667
    if-eqz v29, :cond_22

    .line 668
    .line 669
    new-instance v25, Ldeo;

    .line 670
    .line 671
    invoke-direct/range {v25 .. v30}, Ldeo;-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 672
    .line 673
    .line 674
    move-object/from16 v0, v25

    .line 675
    .line 676
    iget-object v3, v0, Ldeo;->c:Ljava/lang/String;

    .line 677
    .line 678
    invoke-interface {v8, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 679
    .line 680
    .line 681
    goto :goto_18

    .line 682
    :cond_22
    move-object/from16 v3, v28

    .line 683
    .line 684
    invoke-interface {v7, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 685
    .line 686
    .line 687
    :goto_18
    move/from16 v15, v31

    .line 688
    .line 689
    const/4 v14, 0x4

    .line 690
    goto/16 :goto_13

    .line 691
    .line 692
    :cond_23
    move/from16 v31, v15

    .line 693
    .line 694
    invoke-virtual {v1}, Ldka;->i()V

    .line 695
    .line 696
    .line 697
    goto/16 :goto_1b

    .line 698
    .line 699
    :pswitch_4
    move/from16 v23, v3

    .line 700
    .line 701
    move/from16 v24, v13

    .line 702
    .line 703
    move/from16 v31, v15

    .line 704
    .line 705
    invoke-virtual {v1}, Ldka;->g()V

    .line 706
    .line 707
    .line 708
    const/4 v0, 0x0

    .line 709
    :goto_19
    invoke-virtual {v1}, Ldka;->n()Z

    .line 710
    .line 711
    .line 712
    move-result v3

    .line 713
    if-eqz v3, :cond_26

    .line 714
    .line 715
    invoke-static {v1, v12}, Ldjk;->a(Ldka;Ldec;)Ldii;

    .line 716
    .line 717
    .line 718
    move-result-object v3

    .line 719
    iget v5, v3, Ldii;->t:I

    .line 720
    .line 721
    const/4 v13, 0x3

    .line 722
    if-ne v5, v13, :cond_24

    .line 723
    .line 724
    add-int/lit8 v0, v0, 0x1

    .line 725
    .line 726
    :cond_24
    invoke-interface {v6, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 727
    .line 728
    .line 729
    iget-wide v14, v3, Ldii;->d:J

    .line 730
    .line 731
    invoke-virtual {v4, v14, v15, v3}, Lbah;->g(JLjava/lang/Object;)V

    .line 732
    .line 733
    .line 734
    const/4 v3, 0x4

    .line 735
    if-le v0, v3, :cond_25

    .line 736
    .line 737
    new-instance v3, Ljava/lang/StringBuilder;

    .line 738
    .line 739
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 740
    .line 741
    .line 742
    const-string v5, "You have "

    .line 743
    .line 744
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 745
    .line 746
    .line 747
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 748
    .line 749
    .line 750
    const-string v5, " images. Lottie should primarily be used with shapes. If you are using Adobe Illustrator, convert the Illustrator layers to shape layers."

    .line 751
    .line 752
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 753
    .line 754
    .line 755
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 756
    .line 757
    .line 758
    move-result-object v3

    .line 759
    invoke-static {v3}, Ldkf;->a(Ljava/lang/String;)V

    .line 760
    .line 761
    .line 762
    :cond_25
    goto :goto_19

    .line 763
    :cond_26
    invoke-virtual {v1}, Ldka;->i()V

    .line 764
    .line 765
    .line 766
    goto/16 :goto_1b

    .line 767
    .line 768
    :pswitch_5
    move/from16 v23, v3

    .line 769
    .line 770
    move/from16 v24, v13

    .line 771
    .line 772
    move/from16 v31, v15

    .line 773
    .line 774
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 775
    .line 776
    .line 777
    move-result-object v0

    .line 778
    const-string v3, "\\."

    .line 779
    .line 780
    invoke-virtual {v0, v3}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 781
    .line 782
    .line 783
    move-result-object v0

    .line 784
    const/16 v19, 0x0

    .line 785
    .line 786
    aget-object v3, v0, v19

    .line 787
    .line 788
    invoke-static {v3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 789
    .line 790
    .line 791
    move-result v3

    .line 792
    const/16 v22, 0x1

    .line 793
    .line 794
    aget-object v5, v0, v22

    .line 795
    .line 796
    invoke-static {v5}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 797
    .line 798
    .line 799
    move-result v5

    .line 800
    const/16 v21, 0x2

    .line 801
    .line 802
    aget-object v0, v0, v21

    .line 803
    .line 804
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 805
    .line 806
    .line 807
    move-result v0

    .line 808
    const/4 v13, 0x4

    .line 809
    if-lt v3, v13, :cond_27

    .line 810
    .line 811
    if-gt v3, v13, :cond_28

    .line 812
    .line 813
    if-lt v5, v13, :cond_27

    .line 814
    .line 815
    if-gt v5, v13, :cond_28

    .line 816
    .line 817
    if-gez v0, :cond_28

    .line 818
    .line 819
    :cond_27
    const-string v0, "Lottie only supports bodymovin >= 4.4.0"

    .line 820
    .line 821
    invoke-virtual {v12, v0}, Ldec;->e(Ljava/lang/String;)V

    .line 822
    .line 823
    .line 824
    goto :goto_1b

    .line 825
    :pswitch_6
    move/from16 v23, v3

    .line 826
    .line 827
    move/from16 v24, v13

    .line 828
    .line 829
    move/from16 v31, v15

    .line 830
    .line 831
    invoke-virtual {v1}, Ldka;->a()D

    .line 832
    .line 833
    .line 834
    move-result-wide v13

    .line 835
    double-to-float v0, v13

    .line 836
    move/from16 v17, v0

    .line 837
    .line 838
    goto :goto_1b

    .line 839
    :pswitch_7
    move/from16 v23, v3

    .line 840
    .line 841
    move/from16 v24, v13

    .line 842
    .line 843
    move/from16 v31, v15

    .line 844
    .line 845
    invoke-virtual {v1}, Ldka;->a()D

    .line 846
    .line 847
    .line 848
    move-result-wide v13

    .line 849
    double-to-float v0, v13

    .line 850
    const v3, -0x43dc28f6    # -0.01f

    .line 851
    .line 852
    .line 853
    add-float v16, v0, v3

    .line 854
    .line 855
    goto :goto_1b

    .line 856
    :pswitch_8
    move/from16 v23, v3

    .line 857
    .line 858
    move/from16 v31, v15

    .line 859
    .line 860
    invoke-virtual {v1}, Ldka;->a()D

    .line 861
    .line 862
    .line 863
    move-result-wide v13

    .line 864
    double-to-float v13, v13

    .line 865
    goto :goto_1c

    .line 866
    :pswitch_9
    move/from16 v23, v3

    .line 867
    .line 868
    move/from16 v24, v13

    .line 869
    .line 870
    move/from16 v31, v15

    .line 871
    .line 872
    invoke-virtual {v1}, Ldka;->b()I

    .line 873
    .line 874
    .line 875
    move-result v2

    .line 876
    goto :goto_1b

    .line 877
    :pswitch_a
    move/from16 v23, v3

    .line 878
    .line 879
    move/from16 v24, v13

    .line 880
    .line 881
    invoke-virtual {v1}, Ldka;->b()I

    .line 882
    .line 883
    .line 884
    move-result v15

    .line 885
    move/from16 v13, v24

    .line 886
    .line 887
    goto :goto_1d

    .line 888
    :goto_1a
    invoke-virtual {v1}, Ldka;->m()V

    .line 889
    .line 890
    .line 891
    :cond_28
    :goto_1b
    move/from16 v13, v24

    .line 892
    .line 893
    :goto_1c
    move/from16 v15, v31

    .line 894
    .line 895
    :goto_1d
    move/from16 v3, v23

    .line 896
    .line 897
    goto/16 :goto_1

    .line 898
    .line 899
    :cond_29
    move/from16 v23, v3

    .line 900
    .line 901
    move/from16 v24, v13

    .line 902
    .line 903
    move v14, v15

    .line 904
    int-to-float v0, v14

    .line 905
    mul-float v0, v0, v23

    .line 906
    .line 907
    int-to-float v2, v2

    .line 908
    mul-float v2, v2, v23

    .line 909
    .line 910
    new-instance v3, Landroid/graphics/Rect;

    .line 911
    .line 912
    float-to-int v2, v2

    .line 913
    float-to-int v0, v0

    .line 914
    const/4 v13, 0x0

    .line 915
    invoke-direct {v3, v13, v13, v0, v2}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 916
    .line 917
    .line 918
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 919
    .line 920
    .line 921
    move-result-object v0

    .line 922
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 923
    .line 924
    .line 925
    move-result-object v0

    .line 926
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    .line 927
    .line 928
    iput-object v3, v12, Ldec;->i:Landroid/graphics/Rect;

    .line 929
    .line 930
    move/from16 v13, v24

    .line 931
    .line 932
    iput v13, v12, Ldec;->j:F

    .line 933
    .line 934
    move/from16 v13, v16

    .line 935
    .line 936
    iput v13, v12, Ldec;->k:F

    .line 937
    .line 938
    move/from16 v13, v17

    .line 939
    .line 940
    iput v13, v12, Ldec;->l:F

    .line 941
    .line 942
    iput-object v6, v12, Ldec;->h:Ljava/util/List;

    .line 943
    .line 944
    iput-object v4, v12, Ldec;->g:Lbah;

    .line 945
    .line 946
    iput-object v7, v12, Ldec;->a:Ljava/util/Map;

    .line 947
    .line 948
    iput-object v8, v12, Ldec;->b:Ljava/util/Map;

    .line 949
    .line 950
    iput v0, v12, Ldec;->c:F

    .line 951
    .line 952
    iput-object v11, v12, Ldec;->f:Lbas;

    .line 953
    .line 954
    iput-object v9, v12, Ldec;->d:Ljava/util/Map;

    .line 955
    .line 956
    iput-object v10, v12, Ldec;->e:Ljava/util/List;

    .line 957
    .line 958
    if-eqz p1, :cond_2a

    .line 959
    .line 960
    sget-object v0, Ldgy;->a:Ldgy;

    .line 961
    .line 962
    move-object/from16 v2, p1

    .line 963
    .line 964
    invoke-virtual {v0, v2, v12}, Ldgy;->b(Ljava/lang/String;Ldec;)V

    .line 965
    .line 966
    .line 967
    :cond_2a
    new-instance v0, Ldet;

    .line 968
    .line 969
    invoke-direct {v0, v12}, Ldet;-><init>(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 970
    .line 971
    .line 972
    goto :goto_1e

    .line 973
    :catch_0
    move-exception v0

    .line 974
    :try_start_1
    new-instance v2, Ldet;

    .line 975
    .line 976
    invoke-direct {v2, v0}, Ldet;-><init>(Ljava/lang/Throwable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 977
    .line 978
    .line 979
    move-object v0, v2

    .line 980
    :goto_1e
    if-eqz p2, :cond_2b

    .line 981
    .line 982
    sget-object v2, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 983
    .line 984
    :try_start_2
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1

    .line 985
    .line 986
    .line 987
    :catch_1
    :cond_2b
    return-object v0

    .line 988
    :catchall_0
    move-exception v0

    .line 989
    if-eqz p2, :cond_2c

    .line 990
    .line 991
    sget-object v2, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 992
    .line 993
    :try_start_3
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_3

    .line 994
    .line 995
    .line 996
    goto :goto_1f

    .line 997
    :catch_2
    move-exception v0

    .line 998
    throw v0

    .line 999
    :catch_3
    :cond_2c
    :goto_1f
    throw v0

    .line 1000
    nop

    .line 1001
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private static m(Ladzi;)Ljava/lang/Boolean;
    .locals 1

    .line 1
    sget-object v0, Ldeg;->d:[B

    .line 2
    .line 3
    invoke-static {p0, v0}, Ldeg;->n(Ladzi;[B)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method private static n(Ladzi;[B)Ljava/lang/Boolean;
    .locals 4

    .line 1
    :try_start_0
    new-instance v0, Laeab;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Laeab;-><init>(Ladzi;)V

    .line 4
    .line 5
    .line 6
    invoke-static {v0}, Laegz;->o(Laeao;)Ladzi;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    array-length v0, p1

    .line 11
    const/4 v1, 0x0

    .line 12
    :goto_0
    if-ge v1, v0, :cond_1

    .line 13
    .line 14
    aget-byte v2, p1, v1

    .line 15
    .line 16
    invoke-interface {p0}, Ladzi;->d()B

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    if-eq v3, v2, :cond_0

    .line 21
    .line 22
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 23
    .line 24
    goto :goto_1

    .line 25
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    invoke-interface {p0}, Ladzi;->close()V

    .line 29
    .line 30
    .line 31
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    :try_end_0
    .catch Ljava/lang/NoSuchMethodError; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 32
    .line 33
    goto :goto_1

    .line 34
    :catch_0
    sget p0, Ldkf;->a:I

    .line 35
    .line 36
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :catch_1
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 40
    .line 41
    :goto_1
    return-object p0
.end method
