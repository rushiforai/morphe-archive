.class final Lvmp;
.super Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;
.source "PG"


# instance fields
.field private final a:Landroid/app/blob/BlobStoreManager$Session;

.field private b:Z


# direct methods
.method public constructor <init>(Landroid/os/ParcelFileDescriptor;Landroid/app/blob/BlobStoreManager$Session;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;-><init>(Landroid/os/ParcelFileDescriptor;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    iput-boolean p1, p0, Lvmp;->b:Z

    .line 6
    .line 7
    iput-object p2, p0, Lvmp;->a:Landroid/app/blob/BlobStoreManager$Session;

    .line 8
    .line 9
    return-void
.end method

.method private final a()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lvmp;->b:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    iput-boolean v0, p0, Lvmp;->b:Z

    .line 8
    .line 9
    :try_start_0
    new-instance v0, Ljava/util/concurrent/CompletableFuture;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/util/concurrent/CompletableFuture;-><init>()V

    .line 12
    .line 13
    .line 14
    iget-object v2, p0, Lvmp;->a:Landroid/app/blob/BlobStoreManager$Session;

    .line 15
    .line 16
    sget-object v3, Lyav;->a:Lyav;

    .line 17
    .line 18
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    new-instance v4, Lvmo;

    .line 22
    .line 23
    invoke-direct {v4, v0}, Lvmo;-><init>(Ljava/util/concurrent/CompletableFuture;)V

    .line 24
    .line 25
    .line 26
    invoke-static {v2, v3, v4}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/blob/BlobStoreManager$Session;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V

    .line 27
    .line 28
    .line 29
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/concurrent/CompletableFuture;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Ljava/lang/Integer;

    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result v0
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    goto :goto_1

    .line 40
    :catch_0
    move-exception v0

    .line 41
    goto :goto_0

    .line 42
    :catch_1
    move-exception v0

    .line 43
    goto :goto_0

    .line 44
    :catch_2
    move-exception v0

    .line 45
    :goto_0
    move-object v1, v0

    .line 46
    const/4 v0, -0x1

    .line 47
    goto :goto_1

    .line 48
    :cond_0
    const/4 v0, 0x0

    .line 49
    :goto_1
    iget-object p0, p0, Lvmp;->a:Landroid/app/blob/BlobStoreManager$Session;

    .line 50
    .line 51
    if-nez v0, :cond_2

    .line 52
    .line 53
    if-eqz p0, :cond_1

    .line 54
    .line 55
    invoke-static {p0}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/blob/BlobStoreManager$Session;)V

    .line 56
    .line 57
    .line 58
    :cond_1
    return-void

    .line 59
    :cond_2
    :try_start_1
    new-instance v0, Ljava/io/IOException;

    .line 60
    .line 61
    const-string v2, "Commit operation failed"

    .line 62
    .line 63
    invoke-direct {v0, v2, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 64
    .line 65
    .line 66
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 67
    :catchall_0
    move-exception v0

    .line 68
    if-eqz p0, :cond_3

    .line 69
    .line 70
    :try_start_2
    invoke-static {p0}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/blob/BlobStoreManager$Session;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 71
    .line 72
    .line 73
    goto :goto_2

    .line 74
    :catchall_1
    move-exception p0

    .line 75
    invoke-virtual {v0, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 76
    .line 77
    .line 78
    :cond_3
    :goto_2
    throw v0
.end method


# virtual methods
.method public final close()V
    .locals 1

    .line 1
    :try_start_0
    invoke-super {p0}, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lvmp;->a()V

    .line 5
    .line 6
    .line 7
    return-void

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    invoke-direct {p0}, Lvmp;->a()V

    .line 10
    .line 11
    .line 12
    throw v0
.end method
