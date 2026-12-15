.class public final Ledd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwd;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ledd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ledd;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;IILdwb;)Ldyk;
    .locals 9

    .line 1
    iget v0, p0, Ledd;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_2

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq v0, v2, :cond_1

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq v0, v2, :cond_0

    .line 14
    .line 15
    check-cast p1, Ldvg;

    .line 16
    .line 17
    invoke-interface {p1}, Ldvg;->a()Landroid/graphics/Bitmap;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iget-object p0, p0, Ledd;->a:Ljava/lang/Object;

    .line 22
    .line 23
    invoke-static {p1, p0}, Ledc;->g(Landroid/graphics/Bitmap;Ldys;)Ledc;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    check-cast p1, Ljava/io/InputStream;

    .line 29
    .line 30
    invoke-static {p1, v1}, Legx;->b(Ljava/io/InputStream;Z)Ljava/nio/ByteBuffer;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Ljava/nio/ByteBuffer;)Landroid/graphics/ImageDecoder$Source;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-static {p0, p2, p3, p4}, Lgna;->s(Landroid/graphics/ImageDecoder$Source;IILdwb;)Ldyk;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    goto :goto_0

    .line 43
    :cond_1
    check-cast p1, Ljava/nio/ByteBuffer;

    .line 44
    .line 45
    invoke-static {p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Ljava/nio/ByteBuffer;)Landroid/graphics/ImageDecoder$Source;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-static {p0, p2, p3, p4}, Lgna;->s(Landroid/graphics/ImageDecoder$Source;IILdwb;)Ldyk;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    goto :goto_0

    .line 54
    :cond_2
    check-cast p1, Ljava/nio/ByteBuffer;

    .line 55
    .line 56
    iget-object p0, p0, Ledd;->a:Ljava/lang/Object;

    .line 57
    .line 58
    move-object v3, p0

    .line 59
    check-cast v3, Leco;

    .line 60
    .line 61
    iget-object p0, v3, Leco;->j:Llhc;

    .line 62
    .line 63
    if-eqz p0, :cond_3

    .line 64
    .line 65
    const-class v0, Ldtq;

    .line 66
    .line 67
    invoke-virtual {p0, v0}, Llhc;->s(Ljava/lang/Class;)Z

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    if-eqz p0, :cond_3

    .line 72
    .line 73
    move v1, v2

    .line 74
    :cond_3
    iget-object p0, v3, Leco;->h:Ljava/util/List;

    .line 75
    .line 76
    iget-object v0, v3, Leco;->i:Ldyz;

    .line 77
    .line 78
    new-instance v4, Lecy;

    .line 79
    .line 80
    invoke-direct {v4, p1, p0, v0, v1}, Lecy;-><init>(Ljava/nio/ByteBuffer;Ljava/util/List;Ldyz;Z)V

    .line 81
    .line 82
    .line 83
    sget-object v8, Leco;->g:Lecn;

    .line 84
    .line 85
    move v5, p2

    .line 86
    move v6, p3

    .line 87
    move-object v7, p4

    .line 88
    invoke-virtual/range {v3 .. v8}, Leco;->a(Leda;IILdwb;Lecn;)Ldyk;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    goto :goto_0

    .line 93
    :cond_4
    move v4, p2

    .line 94
    move v5, p3

    .line 95
    move-object v6, p4

    .line 96
    check-cast p1, Landroid/os/ParcelFileDescriptor;

    .line 97
    .line 98
    iget-object p0, p0, Ledd;->a:Ljava/lang/Object;

    .line 99
    .line 100
    new-instance v3, Lecz;

    .line 101
    .line 102
    move-object v2, p0

    .line 103
    check-cast v2, Leco;

    .line 104
    .line 105
    iget-object p0, v2, Leco;->h:Ljava/util/List;

    .line 106
    .line 107
    iget-object p2, v2, Leco;->i:Ldyz;

    .line 108
    .line 109
    invoke-direct {v3, p1, p0, p2, v1}, Lecz;-><init>(Landroid/os/ParcelFileDescriptor;Ljava/util/List;Ldyz;I)V

    .line 110
    .line 111
    .line 112
    sget-object v7, Leco;->g:Lecn;

    .line 113
    .line 114
    invoke-virtual/range {v2 .. v7}, Leco;->a(Leda;IILdwb;Lecn;)Ldyk;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    :goto_0
    return-object p0
.end method

.method public final synthetic b(Ljava/lang/Object;Ldwb;)Z
    .locals 2

    .line 1
    iget p2, p0, Ledd;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p2, :cond_3

    .line 5
    .line 6
    if-eq p2, v0, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq p2, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq p2, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Ldvg;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    check-cast p1, Ljava/io/InputStream;

    .line 18
    .line 19
    iget-object p0, p0, Ledd;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lgna;

    .line 22
    .line 23
    iget-object p2, p0, Lgna;->b:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object p0, p0, Lgna;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Ldyz;

    .line 28
    .line 29
    invoke-static {p2, p1, p0}, Lfhf;->V(Ljava/util/List;Ljava/io/InputStream;Ldyz;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-static {p0}, Lgna;->t(Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    check-cast p1, Ljava/nio/ByteBuffer;

    .line 39
    .line 40
    iget-object p0, p0, Ledd;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lgna;

    .line 43
    .line 44
    iget-object p0, p0, Lgna;->b:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-static {p0, p1}, Lfhf;->P(Ljava/util/List;Ljava/nio/ByteBuffer;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-static {p0}, Lgna;->t(Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    goto :goto_0

    .line 55
    :cond_2
    check-cast p1, Ljava/nio/ByteBuffer;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_3
    check-cast p1, Landroid/os/ParcelFileDescriptor;

    .line 59
    .line 60
    invoke-static {p1}, Lfhf;->B(Landroid/os/ParcelFileDescriptor;)Z

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    if-eqz p0, :cond_4

    .line 65
    .line 66
    invoke-static {}, Ldwy;->d()Z

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    if-nez p0, :cond_5

    .line 71
    .line 72
    :cond_4
    const/4 v0, 0x0

    .line 73
    :cond_5
    :goto_0
    return v0
.end method
