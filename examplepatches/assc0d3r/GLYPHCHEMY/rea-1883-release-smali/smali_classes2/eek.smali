.class public final Leek;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwd;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/util/List;

.field private final b:Ldwd;

.field private final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/util/List;Ldwd;Ldyz;I)V
    .locals 0

    .line 25
    iput p4, p0, Leek;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Leek;->a:Ljava/util/List;

    iput-object p2, p0, Leek;->b:Ldwd;

    iput-object p3, p0, Leek;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/List;Ldyz;I)V
    .locals 1

    .line 1
    iput p3, p0, Leek;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance p3, Lebv;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    invoke-direct {p3, v0}, Lebv;-><init>(Z)V

    .line 10
    .line 11
    .line 12
    iput-object p3, p0, Leek;->b:Ldwd;

    .line 13
    .line 14
    iput-object p1, p0, Leek;->a:Ljava/util/List;

    .line 15
    .line 16
    new-instance p3, Lgna;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    invoke-direct {p3, p1, p2, v0}, Lgna;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 20
    .line 21
    .line 22
    iput-object p3, p0, Leek;->c:Ljava/lang/Object;

    .line 23
    .line 24
    return-void
.end method

.method private static c(Landroid/content/res/AssetFileDescriptor;)Ljava/nio/ByteBuffer;
    .locals 8

    .line 1
    new-instance v0, Ljava/io/FileInputStream;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/res/AssetFileDescriptor;->getFileDescriptor()Ljava/io/FileDescriptor;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {v0, v1}, Ljava/io/FileInputStream;-><init>(Ljava/io/FileDescriptor;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/io/FileInputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v0}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {p0}, Landroid/content/res/AssetFileDescriptor;->getStartOffset()J

    .line 19
    .line 20
    .line 21
    move-result-wide v2

    .line 22
    invoke-virtual {p0}, Landroid/content/res/AssetFileDescriptor;->getDeclaredLength()J

    .line 23
    .line 24
    .line 25
    move-result-wide v4

    .line 26
    const-wide/16 v6, -0x1

    .line 27
    .line 28
    cmp-long p0, v4, v6

    .line 29
    .line 30
    if-nez p0, :cond_0

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/nio/channels/FileChannel;->size()J

    .line 33
    .line 34
    .line 35
    move-result-wide v4

    .line 36
    sub-long/2addr v4, v2

    .line 37
    :cond_0
    sget-object v1, Ljava/nio/channels/FileChannel$MapMode;->READ_ONLY:Ljava/nio/channels/FileChannel$MapMode;

    .line 38
    .line 39
    const-wide/32 v6, 0x500000

    .line 40
    .line 41
    .line 42
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->min(JJ)J

    .line 43
    .line 44
    .line 45
    move-result-wide v4

    .line 46
    const-wide/16 v6, 0x0

    .line 47
    .line 48
    invoke-static {v6, v7, v4, v5}, Ljava/lang/Math;->max(JJ)J

    .line 49
    .line 50
    .line 51
    move-result-wide v4

    .line 52
    invoke-virtual/range {v0 .. v5}, Ljava/nio/channels/FileChannel;->map(Ljava/nio/channels/FileChannel$MapMode;JJ)Ljava/nio/MappedByteBuffer;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;IILdwb;)Ldyk;
    .locals 5

    .line 1
    iget v0, p0, Leek;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Landroid/content/res/AssetFileDescriptor;

    .line 6
    .line 7
    invoke-static {p1}, Leek;->c(Landroid/content/res/AssetFileDescriptor;)Ljava/nio/ByteBuffer;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v1, p0, Leek;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v1, Lgna;

    .line 14
    .line 15
    invoke-virtual {v1, v0, p4}, Lgna;->u(Ljava/nio/ByteBuffer;Ldwb;)Ldwb;

    .line 16
    .line 17
    .line 18
    move-result-object p4

    .line 19
    new-instance v0, Ldef;

    .line 20
    .line 21
    const/4 v1, 0x2

    .line 22
    invoke-direct {v0, p1, v1}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/concurrent/Callable;)Landroid/graphics/ImageDecoder$Source;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    iget-object p0, p0, Leek;->b:Ldwd;

    .line 30
    .line 31
    check-cast p0, Lebv;

    .line 32
    .line 33
    invoke-virtual {p0, p1, p2, p3, p4}, Lebv;->c(Landroid/graphics/ImageDecoder$Source;IILdwb;)Ldyk;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_2

    .line 38
    :cond_0
    check-cast p1, Ljava/io/InputStream;

    .line 39
    .line 40
    new-instance v0, Ljava/io/ByteArrayOutputStream;

    .line 41
    .line 42
    const/16 v1, 0x4000

    .line 43
    .line 44
    invoke-direct {v0, v1}, Ljava/io/ByteArrayOutputStream;-><init>(I)V

    .line 45
    .line 46
    .line 47
    const/4 v2, 0x0

    .line 48
    :try_start_0
    new-array v1, v1, [B

    .line 49
    .line 50
    :goto_0
    invoke-virtual {p1, v1}, Ljava/io/InputStream;->read([B)I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    const/4 v4, -0x1

    .line 55
    if-eq v3, v4, :cond_1

    .line 56
    .line 57
    const/4 v4, 0x0

    .line 58
    invoke-virtual {v0, v1, v4, v3}, Ljava/io/ByteArrayOutputStream;->write([BII)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_1
    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->flush()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 63
    .line 64
    .line 65
    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    goto :goto_1

    .line 70
    :catch_0
    move-exception p1

    .line 71
    const/4 v0, 0x5

    .line 72
    const-string v1, "StreamGifDecoder"

    .line 73
    .line 74
    invoke-static {v1, v0}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    if-eqz v0, :cond_2

    .line 79
    .line 80
    const-string v0, "Error reading data from stream"

    .line 81
    .line 82
    invoke-static {v1, v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 83
    .line 84
    .line 85
    :cond_2
    move-object p1, v2

    .line 86
    :goto_1
    if-nez p1, :cond_3

    .line 87
    .line 88
    move-object p0, v2

    .line 89
    goto :goto_2

    .line 90
    :cond_3
    iget-object p0, p0, Leek;->b:Ldwd;

    .line 91
    .line 92
    invoke-static {p1}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    invoke-interface {p0, p1, p2, p3, p4}, Ldwd;->a(Ljava/lang/Object;IILdwb;)Ldyk;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    :goto_2
    return-object p0
.end method

.method public final synthetic b(Ljava/lang/Object;Ldwb;)Z
    .locals 2

    .line 1
    iget v0, p0, Leek;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Landroid/content/res/AssetFileDescriptor;

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/content/res/AssetFileDescriptor;->getParcelFileDescriptor()Landroid/os/ParcelFileDescriptor;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-static {p2}, Lfhf;->A(Ldwb;)Z

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    if-nez p2, :cond_1

    .line 19
    .line 20
    invoke-static {v0}, Lfhf;->B(Landroid/os/ParcelFileDescriptor;)Z

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    if-eqz p2, :cond_1

    .line 25
    .line 26
    iget-object p0, p0, Leek;->a:Ljava/util/List;

    .line 27
    .line 28
    invoke-static {p1}, Leek;->c(Landroid/content/res/AssetFileDescriptor;)Ljava/nio/ByteBuffer;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    invoke-static {p0, p1}, Lfhf;->P(Ljava/util/List;Ljava/nio/ByteBuffer;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-static {p0}, Lfhf;->C(Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    check-cast p1, Ljava/io/InputStream;

    .line 42
    .line 43
    sget-object v0, Leej;->b:Ldwa;

    .line 44
    .line 45
    invoke-virtual {p2, v0}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p2

    .line 49
    check-cast p2, Ljava/lang/Boolean;

    .line 50
    .line 51
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    if-nez p2, :cond_1

    .line 56
    .line 57
    iget-object p2, p0, Leek;->a:Ljava/util/List;

    .line 58
    .line 59
    iget-object p0, p0, Leek;->c:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Ldyz;

    .line 62
    .line 63
    invoke-static {p2, p1, p0}, Lfhf;->V(Ljava/util/List;Ljava/io/InputStream;Ldyz;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    sget-object p1, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->GIF:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 68
    .line 69
    if-ne p0, p1, :cond_1

    .line 70
    .line 71
    const/4 v1, 0x1

    .line 72
    :cond_1
    :goto_0
    return v1
.end method
