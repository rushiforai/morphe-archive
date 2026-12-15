.class public final synthetic Lvnk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lvnn;

.field public final synthetic b:J


# direct methods
.method public synthetic constructor <init>(Lvnn;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvnk;->a:Lvnn;

    .line 5
    .line 6
    iput-wide p2, p0, Lvnk;->b:J

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 5

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Lvnk;->a:Lvnn;

    .line 4
    .line 5
    iget-wide v0, p0, Lvnk;->b:J

    .line 6
    .line 7
    :try_start_0
    iget-object p0, p1, Lvnn;->e:Lysr;

    .line 8
    .line 9
    iget-object v2, p1, Lvnn;->a:Landroid/net/Uri;

    .line 10
    .line 11
    new-instance v3, Lvnv;

    .line 12
    .line 13
    const/4 v4, 0x2

    .line 14
    invoke-direct {v3, v4}, Lvnv;-><init>(I)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, v2, v3}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Ljava/io/RandomAccessFile;

    .line 22
    .line 23
    new-instance v2, Lvmy;

    .line 24
    .line 25
    invoke-direct {v2, p0}, Lvmy;-><init>(Ljava/io/Closeable;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    .line 28
    :try_start_1
    iget-object p0, v2, Lvmy;->a:Ljava/io/Closeable;

    .line 29
    .line 30
    check-cast p0, Ljava/io/RandomAccessFile;

    .line 31
    .line 32
    invoke-virtual {p0}, Ljava/io/RandomAccessFile;->getChannel()Ljava/nio/channels/FileChannel;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-static {v3}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    invoke-virtual {v3, v0, v1}, Ljava/nio/channels/FileChannel;->position(J)Ljava/nio/channels/FileChannel;

    .line 41
    .line 42
    .line 43
    invoke-static {v3}, Ljava/nio/channels/Channels;->newOutputStream(Ljava/nio/channels/WritableByteChannel;)Ljava/io/OutputStream;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    iget-object p1, p1, Lvnn;->d:Lvon;

    .line 48
    .line 49
    invoke-virtual {p1, v0}, Lvon;->b(Ljava/io/OutputStream;)Ljava/util/List;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    const/4 v0, 0x0

    .line 54
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p1, Ljava/io/OutputStream;

    .line 59
    .line 60
    invoke-static {p1}, Ljava/nio/channels/Channels;->newChannel(Ljava/io/OutputStream;)Ljava/nio/channels/WritableByteChannel;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    const/4 v0, 0x0

    .line 65
    iput-object v0, v2, Lvmy;->a:Ljava/io/Closeable;

    .line 66
    .line 67
    new-instance v0, Lvno;

    .line 68
    .line 69
    invoke-direct {v0, p1, p0}, Lvno;-><init>(Ljava/nio/channels/WritableByteChannel;Ljava/io/RandomAccessFile;)V

    .line 70
    .line 71
    .line 72
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 73
    .line 74
    .line 75
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 76
    :try_start_2
    invoke-virtual {v2}, Lvmy;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 77
    .line 78
    .line 79
    goto :goto_1

    .line 80
    :catchall_0
    move-exception p0

    .line 81
    :try_start_3
    invoke-virtual {v2}, Lvmy;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :catchall_1
    move-exception p1

    .line 86
    :try_start_4
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 87
    .line 88
    .line 89
    :goto_0
    throw p0
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 90
    :catch_0
    move-exception p0

    .line 91
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    :goto_1
    return-object p0
.end method
