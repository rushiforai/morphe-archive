.class public final Ledl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwd;


# instance fields
.field private final synthetic $cid:I

.field private final a:Z

.field private final b:Ljava/lang/Object;

.field private final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;ZI)V
    .locals 1

    .line 27
    iput p3, p0, Ledl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p3, Lebv;

    const/4 v0, 0x0

    invoke-direct {p3, v0}, Lebv;-><init>(Z)V

    iput-object p3, p0, Ledl;->c:Ljava/lang/Object;

    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object p1

    iput-object p1, p0, Ledl;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Ledl;->a:Z

    return-void
.end method

.method public constructor <init>(Ljava/util/List;Ldyz;ZZI)V
    .locals 0

    .line 1
    iput p5, p0, Ledl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-boolean p4, p0, Ledl;->a:Z

    .line 7
    .line 8
    const/4 p4, 0x0

    .line 9
    if-eqz p3, :cond_0

    .line 10
    .line 11
    new-instance p5, Lgna;

    .line 12
    .line 13
    invoke-direct {p5, p1, p2, p4}, Lgna;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 14
    .line 15
    .line 16
    move-object p4, p5

    .line 17
    :cond_0
    iput-object p4, p0, Ledl;->c:Ljava/lang/Object;

    .line 18
    .line 19
    new-instance p1, Lebv;

    .line 20
    .line 21
    invoke-direct {p1, p3}, Lebv;-><init>(Z)V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Ledl;->b:Ljava/lang/Object;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;IILdwb;)Ldyk;
    .locals 1

    .line 1
    iget v0, p0, Ledl;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    check-cast p1, Ljava/nio/ByteBuffer;

    .line 6
    .line 7
    iget-object v0, p0, Ledl;->c:Ljava/lang/Object;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast v0, Lgna;

    .line 12
    .line 13
    invoke-virtual {v0, p1, p4}, Lgna;->u(Ljava/nio/ByteBuffer;Ldwb;)Ldwb;

    .line 14
    .line 15
    .line 16
    move-result-object p4

    .line 17
    :cond_0
    invoke-static {p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Ljava/nio/ByteBuffer;)Landroid/graphics/ImageDecoder$Source;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iget-object p0, p0, Ledl;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lebv;

    .line 24
    .line 25
    invoke-virtual {p0, p1, p2, p3, p4}, Lebv;->c(Landroid/graphics/ImageDecoder$Source;IILdwb;)Ldyk;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    check-cast p1, Landroid/net/Uri;

    .line 31
    .line 32
    iget-object v0, p0, Ledl;->b:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v0, Landroid/content/Context;

    .line 35
    .line 36
    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-static {v0, p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/ContentResolver;Landroid/net/Uri;)Landroid/graphics/ImageDecoder$Source;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    iget-object p0, p0, Ledl;->c:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lebv;

    .line 47
    .line 48
    invoke-virtual {p0, p1, p2, p3, p4}, Lebv;->c(Landroid/graphics/ImageDecoder$Source;IILdwb;)Ldyk;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    :goto_0
    return-object p0
.end method

.method public final synthetic b(Ljava/lang/Object;Ldwb;)Z
    .locals 7

    .line 1
    iget v0, p0, Ledl;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Ljava/nio/ByteBuffer;

    .line 8
    .line 9
    iget-boolean p0, p0, Ledl;->a:Z

    .line 10
    .line 11
    if-eqz p0, :cond_8

    .line 12
    .line 13
    invoke-static {p2}, Lfhf;->A(Ldwb;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_8

    .line 18
    .line 19
    goto/16 :goto_0

    .line 20
    .line 21
    :cond_0
    check-cast p1, Landroid/net/Uri;

    .line 22
    .line 23
    iget-boolean v0, p0, Ledl;->a:Z

    .line 24
    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-static {p2}, Lfhf;->A(Ldwb;)Z

    .line 28
    .line 29
    .line 30
    move-result p2

    .line 31
    if-eqz p2, :cond_2

    .line 32
    .line 33
    goto/16 :goto_0

    .line 34
    .line 35
    :cond_1
    sget-object v0, Ledr;->a:Ldwa;

    .line 36
    .line 37
    invoke-virtual {p2, v0}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    check-cast p2, Ljava/lang/Long;

    .line 42
    .line 43
    if-eqz p2, :cond_2

    .line 44
    .line 45
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 46
    .line 47
    .line 48
    move-result-wide v3

    .line 49
    const-wide/16 v5, -0x1

    .line 50
    .line 51
    cmp-long p2, v3, v5

    .line 52
    .line 53
    if-nez p2, :cond_7

    .line 54
    .line 55
    :cond_2
    invoke-virtual {p1}, Landroid/net/Uri;->getScheme()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    const-string v0, "content"

    .line 60
    .line 61
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    const-string v3, "android.resource"

    .line 66
    .line 67
    if-nez v0, :cond_3

    .line 68
    .line 69
    const-string v0, "file"

    .line 70
    .line 71
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    if-nez v0, :cond_3

    .line 76
    .line 77
    invoke-virtual {v3, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_7

    .line 82
    .line 83
    :cond_3
    invoke-virtual {p1}, Landroid/net/Uri;->getLastPathSegment()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    if-eqz v0, :cond_4

    .line 88
    .line 89
    const/16 v4, 0x2e

    .line 90
    .line 91
    invoke-virtual {v0, v4}, Ljava/lang/String;->lastIndexOf(I)I

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    const/4 v5, -0x1

    .line 96
    if-eq v4, v5, :cond_4

    .line 97
    .line 98
    add-int/2addr v4, v1

    .line 99
    invoke-virtual {v0, v4}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    invoke-static {}, Landroid/webkit/MimeTypeMap;->getSingleton()Landroid/webkit/MimeTypeMap;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 108
    .line 109
    invoke-virtual {v0, v5}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    invoke-virtual {v4, v0}, Landroid/webkit/MimeTypeMap;->getMimeTypeFromExtension(Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    if-nez v0, :cond_5

    .line 118
    .line 119
    :cond_4
    iget-object p0, p0, Ledl;->b:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast p0, Landroid/content/Context;

    .line 122
    .line 123
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    invoke-virtual {p0, p1}, Landroid/content/ContentResolver;->getType(Landroid/net/Uri;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    :cond_5
    if-nez v0, :cond_6

    .line 132
    .line 133
    invoke-virtual {v3, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v1

    .line 137
    goto :goto_1

    .line 138
    :cond_6
    const-string p0, "image/"

    .line 139
    .line 140
    invoke-virtual {v0, p0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 141
    .line 142
    .line 143
    move-result p0

    .line 144
    if-eqz p0, :cond_7

    .line 145
    .line 146
    const-string p0, "image/gif"

    .line 147
    .line 148
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 149
    .line 150
    .line 151
    move-result p0

    .line 152
    if-eqz p0, :cond_8

    .line 153
    .line 154
    :cond_7
    :goto_0
    move v1, v2

    .line 155
    :cond_8
    :goto_1
    return v1
.end method
