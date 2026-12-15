.class public final Lgmh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lulk;


# instance fields
.field private final synthetic $cid:I

.field private final a:Landroid/content/Context;

.field private final b:Lskp;

.field private final c:Lysr;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lskp;Lyce;I)V
    .locals 0

    .line 19
    iput p4, p0, Lgmh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgmh;->a:Landroid/content/Context;

    iput-object p2, p0, Lgmh;->b:Lskp;

    new-instance p1, Lysr;

    const/4 p2, 0x0

    invoke-direct {p1, p3, p2}, Lysr;-><init>(Lyce;Ljava/lang/String;)V

    iput-object p1, p0, Lgmh;->c:Lysr;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lskp;Lyce;I[B)V
    .locals 0

    .line 1
    iput p4, p0, Lgmh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgmh;->a:Landroid/content/Context;

    .line 7
    .line 8
    iput-object p2, p0, Lgmh;->b:Lskp;

    .line 9
    .line 10
    new-instance p1, Lysr;

    .line 11
    .line 12
    const/4 p2, 0x0

    .line 13
    invoke-direct {p1, p3, p2}, Lysr;-><init>(Lyce;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lgmh;->c:Lysr;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(Lulo;)Lulh;
    .locals 6

    .line 1
    iget v0, p0, Lgmh;->$cid:I

    .line 2
    .line 3
    const-string v1, "compressedSize"

    .line 4
    .line 5
    const-string v2, "bundled_emoji"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    if-eqz v0, :cond_2

    .line 9
    .line 10
    invoke-virtual {p1}, Lulo;->j()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v0, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_4

    .line 19
    .line 20
    sget-object v0, Lhbo;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {p1}, Lulo;->n()Lukc;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const-string v2, "locales"

    .line 27
    .line 28
    const-string v4, ""

    .line 29
    .line 30
    invoke-virtual {v0, v2, v4}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-nez v2, :cond_4

    .line 39
    .line 40
    iget-object p0, p0, Lgmh;->a:Landroid/content/Context;

    .line 41
    .line 42
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    const v2, 0x7f03000b

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0, v2}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    array-length v2, p0

    .line 54
    const/4 v4, 0x0

    .line 55
    :goto_0
    if-ge v4, v2, :cond_4

    .line 56
    .line 57
    aget-object v5, p0, v4

    .line 58
    .line 59
    invoke-static {v0, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    if-eqz v5, :cond_1

    .line 64
    .line 65
    invoke-virtual {p1}, Lulo;->c()J

    .line 66
    .line 67
    .line 68
    move-result-wide v2

    .line 69
    invoke-virtual {p1}, Lulo;->k()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    sget p1, Luju;->a:I

    .line 74
    .line 75
    if-eqz p0, :cond_0

    .line 76
    .line 77
    invoke-static {p0}, Luju;->e(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    :cond_0
    new-instance p1, Lulh;

    .line 81
    .line 82
    invoke-static {v1, v2, v3}, Lulc;->n(Ljava/lang/String;J)V

    .line 83
    .line 84
    .line 85
    invoke-direct {p1, v2, v3, p0}, Lulh;-><init>(JLjava/lang/String;)V

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_2
    invoke-virtual {p1}, Lulo;->e()Luld;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    if-eqz p0, :cond_4

    .line 97
    .line 98
    invoke-virtual {p0}, Luld;->b()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-static {p0, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 103
    .line 104
    .line 105
    move-result p0

    .line 106
    if-eqz p0, :cond_4

    .line 107
    .line 108
    invoke-virtual {p1}, Lulo;->j()Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    const-string v0, "manifests"

    .line 113
    .line 114
    invoke-static {p0, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 115
    .line 116
    .line 117
    move-result p0

    .line 118
    if-eqz p0, :cond_4

    .line 119
    .line 120
    invoke-virtual {p1}, Lulo;->c()J

    .line 121
    .line 122
    .line 123
    move-result-wide v2

    .line 124
    invoke-virtual {p1}, Lulo;->k()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    sget p1, Luju;->a:I

    .line 129
    .line 130
    if-eqz p0, :cond_3

    .line 131
    .line 132
    invoke-static {p0}, Luju;->e(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    :cond_3
    new-instance p1, Lulh;

    .line 136
    .line 137
    invoke-static {v1, v2, v3}, Lulc;->n(Ljava/lang/String;J)V

    .line 138
    .line 139
    .line 140
    invoke-direct {p1, v2, v3, p0}, Lulh;-><init>(JLjava/lang/String;)V

    .line 141
    .line 142
    .line 143
    :goto_1
    move-object v3, p1

    .line 144
    :cond_4
    return-object v3
.end method

.method public final b(Lukd;)Lycb;
    .locals 1

    .line 1
    iget v0, p0, Lgmh;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lgmh;->c:Lysr;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lysr;->r(Ljava/lang/Object;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0, p1}, Lysr;->r(Ljava/lang/Object;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    return-object p0
.end method

.method public final c(Lulo;Luli;Ljava/io/File;)Lycb;
    .locals 3

    .line 1
    iget p2, p0, Lgmh;->$cid:I

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    new-instance p2, Lgmw;

    .line 10
    .line 11
    iget-object v0, p0, Lgmh;->a:Landroid/content/Context;

    .line 12
    .line 13
    iget-object v1, p0, Lgmh;->b:Lskp;

    .line 14
    .line 15
    const-string v2, "emoji_en_us_20250115185814.zip"

    .line 16
    .line 17
    invoke-direct {p2, v0, v1, v2, p3}, Lgmw;-><init>(Landroid/content/Context;Lskp;Ljava/lang/String;Ljava/io/File;)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lgmh;->c:Lysr;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p2}, Lysr;->s(Ljava/lang/Object;Lukz;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    new-instance p2, Lgmw;

    .line 32
    .line 33
    iget-object v0, p0, Lgmh;->a:Landroid/content/Context;

    .line 34
    .line 35
    iget-object v1, p0, Lgmh;->b:Lskp;

    .line 36
    .line 37
    const-string v2, "emoji_superpacks_manifest_20250115185814.json"

    .line 38
    .line 39
    invoke-direct {p2, v0, v1, v2, p3}, Lgmw;-><init>(Landroid/content/Context;Lskp;Ljava/lang/String;Ljava/io/File;)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Lgmh;->c:Lysr;

    .line 43
    .line 44
    invoke-virtual {p0, p1, p2}, Lysr;->s(Ljava/lang/Object;Lukz;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    :goto_0
    return-object p0
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lgmh;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "BundledEmojiDataFetcher"

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const-string p0, "BundledEmojiMetadataFetcher"

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method
