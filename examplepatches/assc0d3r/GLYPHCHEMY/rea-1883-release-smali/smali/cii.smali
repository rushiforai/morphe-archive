.class public synthetic Lcii;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static a:J

.field public static b:Lcii;

.field private static c:Ljava/lang/reflect/Method;

.field private static d:Ljava/lang/reflect/Method;

.field private static e:Ljava/lang/reflect/Method;

.field private static f:Ljava/lang/reflect/Method;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static A()Ljava/lang/reflect/Method;
    .locals 1

    .line 1
    sget-object v0, Lcli;->c:Lacth;

    .line 2
    .line 3
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/reflect/Method;

    .line 8
    .line 9
    return-object v0
.end method

.method public static B()Ljava/lang/reflect/Method;
    .locals 1

    .line 1
    sget-object v0, Lcli;->b:Lacth;

    .line 2
    .line 3
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/reflect/Method;

    .line 8
    .line 9
    return-object v0
.end method

.method public static C(Landroid/content/Context;)Lclb;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Lclb;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lclb;-><init>(Landroid/content/Context;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public static D(Lxyt;Landroid/database/sqlite/SQLiteDatabase;)Lcli;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "refHolder"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string v0, "sqLiteDatabase"

    .line 9
    .line 10
    if-nez p1, :cond_1

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    iget-object v1, p0, Lxyt;->a:Ljava/lang/Object;

    .line 16
    .line 17
    if-eqz v1, :cond_3

    .line 18
    .line 19
    if-nez p1, :cond_2

    .line 20
    .line 21
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    :cond_2
    check-cast v1, Lcli;

    .line 25
    .line 26
    iget-object v0, v1, Lcli;->d:Landroid/database/sqlite/SQLiteDatabase;

    .line 27
    .line 28
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-nez v0, :cond_4

    .line 33
    .line 34
    :cond_3
    new-instance v1, Lcli;

    .line 35
    .line 36
    invoke-direct {v1, p1}, Lcli;-><init>(Landroid/database/sqlite/SQLiteDatabase;)V

    .line 37
    .line 38
    .line 39
    iput-object v1, p0, Lxyt;->a:Ljava/lang/Object;

    .line 40
    .line 41
    :cond_4
    return-object v1
.end method

.method private static E(Lcig;Lacxw;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    new-instance v0, Ladbs;

    .line 2
    .line 3
    invoke-static {p2}, Lzws;->D(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/4 v2, 0x1

    .line 8
    invoke-direct {v0, v1, v2}, Ladbs;-><init>(Lacvx;I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Ladbs;->A()V

    .line 12
    .line 13
    .line 14
    :try_start_0
    iget-object v1, p0, Lcig;->d:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    const-string v1, "internalTransactionExecutor"

    .line 19
    .line 20
    invoke-static {v1}, Lacyo;->j(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    :cond_0
    new-instance v2, Lpf;

    .line 25
    .line 26
    const/16 v3, 0x10

    .line 27
    .line 28
    invoke-direct {v2, v0, p0, p1, v3}, Lpf;-><init>(Ladbr;Lcig;Lacxw;I)V

    .line 29
    .line 30
    .line 31
    invoke-interface {v1, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :catch_0
    move-exception p0

    .line 36
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 37
    .line 38
    const-string v1, "Unable to acquire a thread to perform the database transaction."

    .line 39
    .line 40
    invoke-direct {p1, v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    invoke-interface {v0, p1}, Ladbr;->m(Ljava/lang/Throwable;)V

    .line 44
    .line 45
    .line 46
    :goto_0
    invoke-virtual {v0}, Ladbs;->n()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    sget-object p1, Lacwf;->a:Lacwf;

    .line 51
    .line 52
    if-ne p0, p1, :cond_1

    .line 53
    .line 54
    const-string p1, "frame"

    .line 55
    .line 56
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    :cond_1
    return-object p0
.end method

.method private static F(Ljava/lang/Exception;)V
    .locals 1

    .line 1
    instance-of v0, p0, Ljava/lang/reflect/InvocationTargetException;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    check-cast p0, Ljava/lang/reflect/InvocationTargetException;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/reflect/InvocationTargetException;->getCause()Ljava/lang/Throwable;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    instance-of v0, p0, Ljava/lang/RuntimeException;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    throw p0

    .line 16
    :cond_0
    new-instance v0, Ljava/lang/RuntimeException;

    .line 17
    .line 18
    invoke-direct {v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    throw v0

    .line 22
    :cond_1
    return-void
.end method

.method public static b(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcig;->t()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcig;->v()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lcig;->u()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-interface {p1, p2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sget-object v1, Ladfj;->b:Ladfj;

    .line 29
    .line 30
    invoke-interface {v0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    if-nez v0, :cond_1

    .line 35
    .line 36
    invoke-interface {p1, p2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    invoke-static {p0, p1, p2}, Lcii;->d(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    :goto_0
    return-object p0
.end method

.method public static c(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    new-instance v0, Lcih;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, p0, p1, v1, v2}, Lcih;-><init>(Lcig;Lacxs;Lacvx;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0, v0, p2}, Lcii;->d(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public static d(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    new-instance v0, Lcka;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, p1, v2, v1}, Lcka;-><init>(Lacxs;Lacvx;I)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    sget-object v1, Lcio;->a:Lcin;

    .line 13
    .line 14
    invoke-interface {p1, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Lcio;

    .line 19
    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    iget-object v2, p1, Lcio;->b:Lacvy;

    .line 23
    .line 24
    :cond_0
    if-eqz v2, :cond_1

    .line 25
    .line 26
    invoke-static {v2, v0, p2}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    invoke-static {p0, v0, p2}, Lcii;->E(Lcig;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_0
    return-object p0
.end method

.method public static g(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "room_table_modification_trigger_"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 9
    .line 10
    .line 11
    const/16 p0, 0x5f

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public static h(Lchx;Ljava/lang/String;Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lcir;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lcir;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-interface {p0, p1, v0, p2}, Lchx;->a(Ljava/lang/String;Lacxs;Lacvx;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    sget-object p1, Lacwf;->a:Lacwf;

    .line 12
    .line 13
    if-eq p0, p1, :cond_0

    .line 14
    .line 15
    sget-object p0, Lactx;->a:Lactx;

    .line 16
    .line 17
    :cond_0
    return-object p0
.end method

.method public static i(Ljava/io/File;)I
    .locals 7

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "databaseFile"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Ljava/io/FileInputStream;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/io/FileInputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 p0, 0x4

    .line 22
    :try_start_0
    invoke-static {p0}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const-wide/16 v4, 0x4

    .line 27
    .line 28
    const/4 v6, 0x1

    .line 29
    const-wide/16 v2, 0x3c

    .line 30
    .line 31
    invoke-virtual/range {v1 .. v6}, Ljava/nio/channels/FileChannel;->tryLock(JJZ)Ljava/nio/channels/FileLock;

    .line 32
    .line 33
    .line 34
    const-wide/16 v2, 0x3c

    .line 35
    .line 36
    invoke-virtual {v1, v2, v3}, Ljava/nio/channels/FileChannel;->position(J)Ljava/nio/channels/FileChannel;

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1, v0}, Ljava/nio/channels/FileChannel;->read(Ljava/nio/ByteBuffer;)I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-ne v2, p0, :cond_1

    .line 44
    .line 45
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 49
    .line 50
    .line 51
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    const/4 v0, 0x0

    .line 53
    invoke-static {v1, v0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 54
    .line 55
    .line 56
    return p0

    .line 57
    :cond_1
    :try_start_1
    new-instance p0, Ljava/io/IOException;

    .line 58
    .line 59
    const-string v0, "Bad database header, unable to read 4 bytes at offset 60"

    .line 60
    .line 61
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 65
    :catchall_0
    move-exception v0

    .line 66
    move-object p0, v0

    .line 67
    :try_start_2
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 68
    :catchall_1
    move-exception v0

    .line 69
    invoke-static {v1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 70
    .line 71
    .line 72
    throw v0
.end method

.method public static j(Lcig;ZLacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    sget-object v0, Lcio;->a:Lcin;

    .line 6
    .line 7
    invoke-interface {p2, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    check-cast p2, Lcio;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    if-eqz p2, :cond_0

    .line 15
    .line 16
    iget-object p2, p2, Lcio;->b:Lacvy;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move-object p2, v0

    .line 20
    :goto_0
    invoke-virtual {p0}, Lcig;->t()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_4

    .line 25
    .line 26
    if-eqz p2, :cond_1

    .line 27
    .line 28
    invoke-virtual {p0}, Lcig;->l()Lacwc;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-interface {p0, p2}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    goto :goto_1

    .line 37
    :cond_1
    if-eqz p1, :cond_3

    .line 38
    .line 39
    iget-object p0, p0, Lcig;->b:Lacwc;

    .line 40
    .line 41
    if-nez p0, :cond_2

    .line 42
    .line 43
    const-string p0, "transactionContext"

    .line 44
    .line 45
    invoke-static {p0}, Lacyo;->j(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_2
    move-object v0, p0

    .line 50
    goto :goto_1

    .line 51
    :cond_3
    invoke-virtual {p0}, Lcig;->l()Lacwc;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    goto :goto_1

    .line 56
    :cond_4
    invoke-virtual {p0}, Lcig;->l()Lacwc;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    if-nez p2, :cond_5

    .line 61
    .line 62
    sget-object p2, Lacwd;->a:Lacwd;

    .line 63
    .line 64
    :cond_5
    invoke-interface {p0, p2}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    :goto_1
    return-object v0
.end method

.method public static k(Lcig;ZZLacxs;)Ljava/lang/Object;
    .locals 7

    .line 1
    invoke-virtual {p0}, Lcig;->n()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcig;->t()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    invoke-virtual {p0}, Lcig;->u()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lcig;->g:Ljava/lang/ThreadLocal;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lacwc;

    .line 23
    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    sget-object v1, Lcio;->a:Lcin;

    .line 27
    .line 28
    invoke-interface {v0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lcio;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const/4 v0, 0x0

    .line 36
    :goto_0
    if-eqz v0, :cond_1

    .line 37
    .line 38
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 39
    .line 40
    const-string p1, "Cannot access database on a different coroutine context inherited from a suspending transaction."

    .line 41
    .line 42
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    throw p0

    .line 46
    :cond_1
    iget-object v0, p0, Lcig;->g:Ljava/lang/ThreadLocal;

    .line 47
    .line 48
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v0, Lacwc;

    .line 53
    .line 54
    if-nez v0, :cond_2

    .line 55
    .line 56
    sget-object v0, Lacwd;->a:Lacwd;

    .line 57
    .line 58
    :cond_2
    move-object v1, v0

    .line 59
    new-instance v0, Lcjy;

    .line 60
    .line 61
    const/4 v6, 0x0

    .line 62
    move-object v2, p0

    .line 63
    move v4, p1

    .line 64
    move v3, p2

    .line 65
    move-object v5, p3

    .line 66
    invoke-direct/range {v0 .. v6}, Lcjy;-><init>(Lacwc;Lcig;ZZLacxs;Lacvx;)V

    .line 67
    .line 68
    .line 69
    invoke-static {v0}, Lcii;->o(Lacxw;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    return-object p0
.end method

.method public static l(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;
    .locals 13

    .line 1
    instance-of v0, p2, Lcjz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lcjz;

    .line 7
    .line 8
    iget v1, v0, Lcjz;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lcjz;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lcjz;

    .line 21
    .line 22
    invoke-direct {v0, p2}, Lacwo;-><init>(Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lcjz;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lcjz;->c:I

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    const/4 v4, 0x2

    .line 33
    const/4 v5, 0x4

    .line 34
    const/4 v6, 0x1

    .line 35
    const/4 v7, 0x0

    .line 36
    if-eqz v2, :cond_3

    .line 37
    .line 38
    if-eq v2, v6, :cond_2

    .line 39
    .line 40
    if-eq v2, v4, :cond_2

    .line 41
    .line 42
    if-eq v2, v3, :cond_1

    .line 43
    .line 44
    if-eq v2, v5, :cond_2

    .line 45
    .line 46
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 47
    .line 48
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 49
    .line 50
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_1
    iget-object p1, v0, Lcjz;->a:Ljava/lang/Object;

    .line 55
    .line 56
    iget-object p0, v0, Lcjz;->d:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase_Impl;

    .line 57
    .line 58
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    goto :goto_3

    .line 66
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0}, Lcig;->t()Z

    .line 70
    .line 71
    .line 72
    move-result p2

    .line 73
    if-eqz p2, :cond_4

    .line 74
    .line 75
    new-instance v7, Lcih;

    .line 76
    .line 77
    const/4 v11, 0x2

    .line 78
    const/4 v12, 0x0

    .line 79
    const/4 v10, 0x0

    .line 80
    move-object v8, p0

    .line 81
    move-object v9, p1

    .line 82
    invoke-direct/range {v7 .. v12}, Lcih;-><init>(Lcig;Lacxs;Lacvx;I[B)V

    .line 83
    .line 84
    .line 85
    iput v6, v0, Lcjz;->c:I

    .line 86
    .line 87
    invoke-static {v8, v7, v0}, Lcii;->d(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    if-ne p2, v1, :cond_7

    .line 92
    .line 93
    goto :goto_2

    .line 94
    :cond_4
    move-object v8, p0

    .line 95
    move-object v9, p1

    .line 96
    invoke-virtual {v8}, Lcig;->t()Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    if-eqz p0, :cond_5

    .line 101
    .line 102
    invoke-virtual {v8}, Lcig;->v()Z

    .line 103
    .line 104
    .line 105
    move-result p0

    .line 106
    if-eqz p0, :cond_5

    .line 107
    .line 108
    invoke-virtual {v8}, Lcig;->u()Z

    .line 109
    .line 110
    .line 111
    move-result p0

    .line 112
    if-eqz p0, :cond_5

    .line 113
    .line 114
    new-instance p0, Lckb;

    .line 115
    .line 116
    const/4 p1, 0x0

    .line 117
    invoke-direct {p0, v8, v7, v9, p1}, Lckb;-><init>(Lcig;Lacvx;Lacxs;I)V

    .line 118
    .line 119
    .line 120
    iput v4, v0, Lcjz;->c:I

    .line 121
    .line 122
    invoke-virtual {v8, p0, v0}, Lcig;->y(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object p2

    .line 126
    if-ne p2, v1, :cond_7

    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_5
    move-object p0, v8

    .line 130
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase_Impl;

    .line 131
    .line 132
    iput-object p0, v0, Lcjz;->d:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase_Impl;

    .line 133
    .line 134
    iput-object v9, v0, Lcjz;->a:Ljava/lang/Object;

    .line 135
    .line 136
    iput v3, v0, Lcjz;->c:I

    .line 137
    .line 138
    invoke-static {v8, v6, v0}, Lcii;->j(Lcig;ZLacvx;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object p2

    .line 142
    if-eq p2, v1, :cond_6

    .line 143
    .line 144
    move-object p0, v8

    .line 145
    move-object p1, v9

    .line 146
    :goto_1
    check-cast p2, Lacwc;

    .line 147
    .line 148
    new-instance v2, Lwi;

    .line 149
    .line 150
    invoke-direct {v2, v7, p0, p1, v5}, Lwi;-><init>(Lacvx;Lcig;Lacxs;I)V

    .line 151
    .line 152
    .line 153
    iput-object v7, v0, Lcjz;->d:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase_Impl;

    .line 154
    .line 155
    iput-object v7, v0, Lcjz;->a:Ljava/lang/Object;

    .line 156
    .line 157
    iput v5, v0, Lcjz;->c:I

    .line 158
    .line 159
    invoke-static {p2, v2, v0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object p2

    .line 163
    if-ne p2, v1, :cond_7

    .line 164
    .line 165
    :cond_6
    :goto_2
    move-object p2, v1

    .line 166
    :cond_7
    :goto_3
    return-object p2
.end method

.method public static m(Lcig;ZZLacxs;Lacvx;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p4

    .line 2
    .line 3
    instance-of v1, v0, Lckd;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    move-object v1, v0

    .line 8
    check-cast v1, Lckd;

    .line 9
    .line 10
    iget v2, v1, Lckd;->f:I

    .line 11
    .line 12
    const/high16 v3, -0x80000000

    .line 13
    .line 14
    and-int v4, v2, v3

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    iput v2, v1, Lckd;->f:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v1, Lckd;

    .line 23
    .line 24
    invoke-direct {v1, v0}, Lacwo;-><init>(Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    move-object v7, v1

    .line 28
    iget-object v0, v7, Lckd;->e:Ljava/lang/Object;

    .line 29
    .line 30
    sget-object v8, Lacwf;->a:Lacwf;

    .line 31
    .line 32
    iget v1, v7, Lckd;->f:I

    .line 33
    .line 34
    const/4 v2, 0x3

    .line 35
    const/4 v3, 0x2

    .line 36
    const/4 v9, 0x1

    .line 37
    if-eqz v1, :cond_3

    .line 38
    .line 39
    if-eq v1, v9, :cond_2

    .line 40
    .line 41
    if-eq v1, v3, :cond_1

    .line 42
    .line 43
    if-eq v1, v2, :cond_2

    .line 44
    .line 45
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 48
    .line 49
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw v0

    .line 53
    :cond_1
    iget-boolean v1, v7, Lckd;->d:Z

    .line 54
    .line 55
    iget-boolean v3, v7, Lckd;->c:Z

    .line 56
    .line 57
    iget-object v4, v7, Lckd;->b:Ljava/lang/Object;

    .line 58
    .line 59
    iget-object v5, v7, Lckd;->a:Ljava/lang/Object;

    .line 60
    .line 61
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    move v12, v3

    .line 65
    move-object v14, v4

    .line 66
    move-object v3, v0

    .line 67
    move-object v0, v5

    .line 68
    goto :goto_1

    .line 69
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    goto :goto_3

    .line 73
    :cond_3
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual/range {p0 .. p0}, Lcig;->t()Z

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    if-eqz v0, :cond_4

    .line 81
    .line 82
    invoke-virtual/range {p0 .. p0}, Lcig;->v()Z

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    if-eqz v0, :cond_4

    .line 87
    .line 88
    invoke-virtual/range {p0 .. p0}, Lcig;->u()Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-eqz v0, :cond_4

    .line 93
    .line 94
    new-instance v0, Lcke;

    .line 95
    .line 96
    const/4 v4, 0x0

    .line 97
    const/4 v6, 0x0

    .line 98
    move-object/from16 v3, p0

    .line 99
    .line 100
    move/from16 v2, p1

    .line 101
    .line 102
    move/from16 v1, p2

    .line 103
    .line 104
    move-object/from16 v5, p3

    .line 105
    .line 106
    invoke-direct/range {v0 .. v6}, Lcke;-><init>(ZZLcig;Lacvx;Lacxs;I)V

    .line 107
    .line 108
    .line 109
    move-object v1, v0

    .line 110
    move-object v0, v3

    .line 111
    iput v9, v7, Lckd;->f:I

    .line 112
    .line 113
    invoke-virtual {v0, v1, v7}, Lcig;->y(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    if-ne v0, v8, :cond_6

    .line 118
    .line 119
    goto :goto_2

    .line 120
    :cond_4
    move-object/from16 v0, p0

    .line 121
    .line 122
    move/from16 v1, p2

    .line 123
    .line 124
    iput-object v0, v7, Lckd;->a:Ljava/lang/Object;

    .line 125
    .line 126
    move-object/from16 v5, p3

    .line 127
    .line 128
    iput-object v5, v7, Lckd;->b:Ljava/lang/Object;

    .line 129
    .line 130
    move/from16 v4, p1

    .line 131
    .line 132
    iput-boolean v4, v7, Lckd;->c:Z

    .line 133
    .line 134
    iput-boolean v1, v7, Lckd;->d:Z

    .line 135
    .line 136
    iput v3, v7, Lckd;->f:I

    .line 137
    .line 138
    invoke-static {v0, v1, v7}, Lcii;->j(Lcig;ZLacvx;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    if-eq v3, v8, :cond_5

    .line 143
    .line 144
    move v12, v4

    .line 145
    move-object v14, v5

    .line 146
    :goto_1
    move v13, v1

    .line 147
    check-cast v3, Lacwc;

    .line 148
    .line 149
    new-instance v9, Lckc;

    .line 150
    .line 151
    move-object v11, v0

    .line 152
    check-cast v11, Lcig;

    .line 153
    .line 154
    const/4 v15, 0x0

    .line 155
    const/4 v10, 0x0

    .line 156
    invoke-direct/range {v9 .. v15}, Lckc;-><init>(Lacvx;Lcig;ZZLacxs;I)V

    .line 157
    .line 158
    .line 159
    const/4 v0, 0x0

    .line 160
    iput-object v0, v7, Lckd;->a:Ljava/lang/Object;

    .line 161
    .line 162
    iput-object v0, v7, Lckd;->b:Ljava/lang/Object;

    .line 163
    .line 164
    iput v2, v7, Lckd;->f:I

    .line 165
    .line 166
    invoke-static {v3, v9, v7}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v0

    .line 170
    if-ne v0, v8, :cond_6

    .line 171
    .line 172
    :cond_5
    :goto_2
    move-object v0, v8

    .line 173
    :cond_6
    :goto_3
    return-object v0
.end method

.method public static n(Lcig;Lacxs;)Lycb;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcig;->m()Ladci;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lbvc;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x4

    .line 9
    invoke-direct {v1, p0, p1, v2, v3}, Lbvc;-><init>(Lcig;Lacxs;Lacvx;I)V

    .line 10
    .line 11
    .line 12
    const/4 p0, 0x3

    .line 13
    const/4 p1, 0x0

    .line 14
    invoke-static {v0, p1, v1, p0}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public static o(Lacxw;)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 2
    .line 3
    .line 4
    new-instance v0, Lcjx;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x1

    .line 8
    invoke-direct {v0, p0, v1, v2}, Lcjx;-><init>(Lacxw;Lacvx;I)V

    .line 9
    .line 10
    .line 11
    sget-object p0, Lacwd;->a:Lacwd;

    .line 12
    .line 13
    invoke-static {p0, v0}, Lacyz;->h(Lacwc;Lacxw;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public static p(Lcig;Z[Ljava/lang/String;Lacxs;)Ladhd;
    .locals 6

    .line 1
    invoke-virtual {p0}, Lcig;->b()Lchs;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    array-length v1, p2

    .line 6
    invoke-static {p2, v1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p2

    .line 10
    check-cast p2, [Ljava/lang/String;

    .line 11
    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    const-string v1, "tables"

    .line 15
    .line 16
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v1, v0, Lchs;->b:Lcjd;

    .line 20
    .line 21
    invoke-virtual {v1, p2}, Lcjd;->f([Ljava/lang/String;)Lactk;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    iget-object v2, p2, Lactk;->a:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object p2, p2, Lactk;->b:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v2, [Ljava/lang/String;

    .line 30
    .line 31
    check-cast p2, [I

    .line 32
    .line 33
    if-nez v2, :cond_1

    .line 34
    .line 35
    const-string v3, "resolvedTableNames"

    .line 36
    .line 37
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    if-nez p2, :cond_2

    .line 41
    .line 42
    const-string v3, "tableIds"

    .line 43
    .line 44
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    :cond_2
    new-instance v3, Lciv;

    .line 48
    .line 49
    const/4 v4, 0x0

    .line 50
    invoke-direct {v3, v1, p2, v2, v4}, Lciv;-><init>(Lcjd;[I[Ljava/lang/String;Lacvx;)V

    .line 51
    .line 52
    .line 53
    new-instance p2, Ladgv;

    .line 54
    .line 55
    invoke-direct {p2, v3}, Ladgv;-><init>(Lacxw;)V

    .line 56
    .line 57
    .line 58
    iget-object v1, v0, Lchs;->i:Lbov;

    .line 59
    .line 60
    new-instance v1, Ltkx;

    .line 61
    .line 62
    const/4 v2, 0x1

    .line 63
    invoke-direct {v1, v0, v4, v2}, Ltkx;-><init>(Lchs;Lacvx;I)V

    .line 64
    .line 65
    .line 66
    new-instance v3, Ladhm;

    .line 67
    .line 68
    const/4 v5, 0x0

    .line 69
    invoke-direct {v3, v1, p2, v5}, Ladhm;-><init>(Lacxw;Ladhd;I)V

    .line 70
    .line 71
    .line 72
    new-instance p2, Lchq;

    .line 73
    .line 74
    invoke-direct {p2, v0, v4}, Lchq;-><init>(Lchs;Lacvx;)V

    .line 75
    .line 76
    .line 77
    new-instance v0, Ladhm;

    .line 78
    .line 79
    invoke-direct {v0, v3, p2, v2}, Ladhm;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    const/4 p2, -0x1

    .line 83
    invoke-static {v0, p2}, Laegz;->y(Ladhd;I)Ladhd;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    new-instance v0, Lcjh;

    .line 88
    .line 89
    invoke-direct {v0, p2, p0, p1, p3}, Lcjh;-><init>(Ladhd;Lcig;ZLacxs;)V

    .line 90
    .line 91
    .line 92
    return-object v0
.end method

.method public static q(Ljava/util/Map;)Lcvl;
    .locals 1

    .line 1
    new-instance v0, Lcvl;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lcvl;-><init>(Ljava/util/Map;)V

    .line 4
    .line 5
    .line 6
    invoke-static {v0}, Lbou;->Z(Lcvl;)[B

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public static r(Ljava/util/Map;Ljava/util/Map;)V
    .locals 7

    .line 1
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_a

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Ljava/util/Map$Entry;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Ljava/lang/String;

    .line 26
    .line 27
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    if-nez v1, :cond_0

    .line 32
    .line 33
    const-string v2, "key"

    .line 34
    .line 35
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    if-nez v0, :cond_1

    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    goto/16 :goto_7

    .line 42
    .line 43
    :cond_1
    sget v2, Lacyy;->a:I

    .line 44
    .line 45
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    new-instance v3, Lacyj;

    .line 50
    .line 51
    invoke-direct {v3, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 52
    .line 53
    .line 54
    sget-object v2, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 55
    .line 56
    new-instance v4, Lacyj;

    .line 57
    .line 58
    invoke-direct {v4, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 59
    .line 60
    .line 61
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    if-nez v2, :cond_9

    .line 66
    .line 67
    sget-object v2, Ljava/lang/Byte;->TYPE:Ljava/lang/Class;

    .line 68
    .line 69
    new-instance v4, Lacyj;

    .line 70
    .line 71
    invoke-direct {v4, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 72
    .line 73
    .line 74
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result v2

    .line 78
    if-nez v2, :cond_9

    .line 79
    .line 80
    sget-object v2, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 81
    .line 82
    new-instance v4, Lacyj;

    .line 83
    .line 84
    invoke-direct {v4, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 85
    .line 86
    .line 87
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    if-nez v2, :cond_9

    .line 92
    .line 93
    sget-object v2, Ljava/lang/Long;->TYPE:Ljava/lang/Class;

    .line 94
    .line 95
    new-instance v4, Lacyj;

    .line 96
    .line 97
    invoke-direct {v4, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 98
    .line 99
    .line 100
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    if-nez v2, :cond_9

    .line 105
    .line 106
    sget-object v2, Ljava/lang/Float;->TYPE:Ljava/lang/Class;

    .line 107
    .line 108
    new-instance v4, Lacyj;

    .line 109
    .line 110
    invoke-direct {v4, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 111
    .line 112
    .line 113
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    if-nez v2, :cond_9

    .line 118
    .line 119
    sget-object v2, Ljava/lang/Double;->TYPE:Ljava/lang/Class;

    .line 120
    .line 121
    new-instance v4, Lacyj;

    .line 122
    .line 123
    invoke-direct {v4, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 124
    .line 125
    .line 126
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    move-result v2

    .line 130
    if-nez v2, :cond_9

    .line 131
    .line 132
    new-instance v2, Lacyj;

    .line 133
    .line 134
    const-class v4, Ljava/lang/String;

    .line 135
    .line 136
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 137
    .line 138
    .line 139
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    if-nez v2, :cond_9

    .line 144
    .line 145
    new-instance v2, Lacyj;

    .line 146
    .line 147
    const-class v4, [Ljava/lang/Boolean;

    .line 148
    .line 149
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 150
    .line 151
    .line 152
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 153
    .line 154
    .line 155
    move-result v2

    .line 156
    if-nez v2, :cond_9

    .line 157
    .line 158
    new-instance v2, Lacyj;

    .line 159
    .line 160
    const-class v4, [Ljava/lang/Byte;

    .line 161
    .line 162
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 163
    .line 164
    .line 165
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    move-result v2

    .line 169
    if-nez v2, :cond_9

    .line 170
    .line 171
    new-instance v2, Lacyj;

    .line 172
    .line 173
    const-class v4, [Ljava/lang/Integer;

    .line 174
    .line 175
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 176
    .line 177
    .line 178
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 179
    .line 180
    .line 181
    move-result v2

    .line 182
    if-nez v2, :cond_9

    .line 183
    .line 184
    new-instance v2, Lacyj;

    .line 185
    .line 186
    const-class v4, [Ljava/lang/Long;

    .line 187
    .line 188
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 189
    .line 190
    .line 191
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    move-result v2

    .line 195
    if-nez v2, :cond_9

    .line 196
    .line 197
    new-instance v2, Lacyj;

    .line 198
    .line 199
    const-class v4, [Ljava/lang/Float;

    .line 200
    .line 201
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 202
    .line 203
    .line 204
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result v2

    .line 208
    if-nez v2, :cond_9

    .line 209
    .line 210
    new-instance v2, Lacyj;

    .line 211
    .line 212
    const-class v4, [Ljava/lang/Double;

    .line 213
    .line 214
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 215
    .line 216
    .line 217
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 218
    .line 219
    .line 220
    move-result v2

    .line 221
    if-nez v2, :cond_9

    .line 222
    .line 223
    new-instance v2, Lacyj;

    .line 224
    .line 225
    const-class v4, [Ljava/lang/String;

    .line 226
    .line 227
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 228
    .line 229
    .line 230
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    move-result v2

    .line 234
    if-nez v2, :cond_9

    .line 235
    .line 236
    new-instance v2, Lacyj;

    .line 237
    .line 238
    const-class v4, [Z

    .line 239
    .line 240
    invoke-direct {v2, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 241
    .line 242
    .line 243
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 244
    .line 245
    .line 246
    move-result v2

    .line 247
    const/4 v4, 0x0

    .line 248
    if-eqz v2, :cond_2

    .line 249
    .line 250
    check-cast v0, [Z

    .line 251
    .line 252
    array-length v2, v0

    .line 253
    sget-object v3, Lcvm;->a:Ljava/lang/String;

    .line 254
    .line 255
    new-array v3, v2, [Ljava/lang/Boolean;

    .line 256
    .line 257
    :goto_1
    if-ge v4, v2, :cond_7

    .line 258
    .line 259
    aget-boolean v5, v0, v4

    .line 260
    .line 261
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 262
    .line 263
    .line 264
    move-result-object v5

    .line 265
    aput-object v5, v3, v4

    .line 266
    .line 267
    add-int/lit8 v4, v4, 0x1

    .line 268
    .line 269
    goto :goto_1

    .line 270
    :cond_2
    new-instance v2, Lacyj;

    .line 271
    .line 272
    const-class v5, [B

    .line 273
    .line 274
    invoke-direct {v2, v5}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 275
    .line 276
    .line 277
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 278
    .line 279
    .line 280
    move-result v2

    .line 281
    if-eqz v2, :cond_3

    .line 282
    .line 283
    check-cast v0, [B

    .line 284
    .line 285
    array-length v2, v0

    .line 286
    sget-object v3, Lcvm;->a:Ljava/lang/String;

    .line 287
    .line 288
    new-array v3, v2, [Ljava/lang/Byte;

    .line 289
    .line 290
    :goto_2
    if-ge v4, v2, :cond_7

    .line 291
    .line 292
    aget-byte v5, v0, v4

    .line 293
    .line 294
    invoke-static {v5}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 295
    .line 296
    .line 297
    move-result-object v5

    .line 298
    aput-object v5, v3, v4

    .line 299
    .line 300
    add-int/lit8 v4, v4, 0x1

    .line 301
    .line 302
    goto :goto_2

    .line 303
    :cond_3
    new-instance v2, Lacyj;

    .line 304
    .line 305
    const-class v5, [I

    .line 306
    .line 307
    invoke-direct {v2, v5}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 308
    .line 309
    .line 310
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 311
    .line 312
    .line 313
    move-result v2

    .line 314
    if-eqz v2, :cond_4

    .line 315
    .line 316
    check-cast v0, [I

    .line 317
    .line 318
    array-length v2, v0

    .line 319
    sget-object v3, Lcvm;->a:Ljava/lang/String;

    .line 320
    .line 321
    new-array v3, v2, [Ljava/lang/Integer;

    .line 322
    .line 323
    :goto_3
    if-ge v4, v2, :cond_7

    .line 324
    .line 325
    aget v5, v0, v4

    .line 326
    .line 327
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 328
    .line 329
    .line 330
    move-result-object v5

    .line 331
    aput-object v5, v3, v4

    .line 332
    .line 333
    add-int/lit8 v4, v4, 0x1

    .line 334
    .line 335
    goto :goto_3

    .line 336
    :cond_4
    new-instance v2, Lacyj;

    .line 337
    .line 338
    const-class v5, [J

    .line 339
    .line 340
    invoke-direct {v2, v5}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 341
    .line 342
    .line 343
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 344
    .line 345
    .line 346
    move-result v2

    .line 347
    if-eqz v2, :cond_5

    .line 348
    .line 349
    check-cast v0, [J

    .line 350
    .line 351
    array-length v2, v0

    .line 352
    sget-object v3, Lcvm;->a:Ljava/lang/String;

    .line 353
    .line 354
    new-array v3, v2, [Ljava/lang/Long;

    .line 355
    .line 356
    :goto_4
    if-ge v4, v2, :cond_7

    .line 357
    .line 358
    aget-wide v5, v0, v4

    .line 359
    .line 360
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 361
    .line 362
    .line 363
    move-result-object v5

    .line 364
    aput-object v5, v3, v4

    .line 365
    .line 366
    add-int/lit8 v4, v4, 0x1

    .line 367
    .line 368
    goto :goto_4

    .line 369
    :cond_5
    new-instance v2, Lacyj;

    .line 370
    .line 371
    const-class v5, [F

    .line 372
    .line 373
    invoke-direct {v2, v5}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 374
    .line 375
    .line 376
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 377
    .line 378
    .line 379
    move-result v2

    .line 380
    if-eqz v2, :cond_6

    .line 381
    .line 382
    check-cast v0, [F

    .line 383
    .line 384
    array-length v2, v0

    .line 385
    sget-object v3, Lcvm;->a:Ljava/lang/String;

    .line 386
    .line 387
    new-array v3, v2, [Ljava/lang/Float;

    .line 388
    .line 389
    :goto_5
    if-ge v4, v2, :cond_7

    .line 390
    .line 391
    aget v5, v0, v4

    .line 392
    .line 393
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 394
    .line 395
    .line 396
    move-result-object v5

    .line 397
    aput-object v5, v3, v4

    .line 398
    .line 399
    add-int/lit8 v4, v4, 0x1

    .line 400
    .line 401
    goto :goto_5

    .line 402
    :cond_6
    new-instance v2, Lacyj;

    .line 403
    .line 404
    const-class v5, [D

    .line 405
    .line 406
    invoke-direct {v2, v5}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 407
    .line 408
    .line 409
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 410
    .line 411
    .line 412
    move-result v2

    .line 413
    if-eqz v2, :cond_8

    .line 414
    .line 415
    check-cast v0, [D

    .line 416
    .line 417
    array-length v2, v0

    .line 418
    sget-object v3, Lcvm;->a:Ljava/lang/String;

    .line 419
    .line 420
    new-array v3, v2, [Ljava/lang/Double;

    .line 421
    .line 422
    :goto_6
    if-ge v4, v2, :cond_7

    .line 423
    .line 424
    aget-wide v5, v0, v4

    .line 425
    .line 426
    invoke-static {v5, v6}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 427
    .line 428
    .line 429
    move-result-object v5

    .line 430
    aput-object v5, v3, v4

    .line 431
    .line 432
    add-int/lit8 v4, v4, 0x1

    .line 433
    .line 434
    goto :goto_6

    .line 435
    :cond_7
    move-object v0, v3

    .line 436
    goto :goto_7

    .line 437
    :cond_8
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 438
    .line 439
    new-instance p1, Ljava/lang/StringBuilder;

    .line 440
    .line 441
    const-string v0, "Key "

    .line 442
    .line 443
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 444
    .line 445
    .line 446
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 447
    .line 448
    .line 449
    const-string v0, " has invalid type "

    .line 450
    .line 451
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 452
    .line 453
    .line 454
    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 455
    .line 456
    .line 457
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object p1

    .line 461
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 462
    .line 463
    .line 464
    throw p0

    .line 465
    :cond_9
    :goto_7
    invoke-interface {p1, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 466
    .line 467
    .line 468
    goto/16 :goto_0

    .line 469
    .line 470
    :cond_a
    return-void
.end method

.method public static s(Ljava/lang/String;Ljava/lang/Object;Ljava/util/Map;)V
    .locals 0

    .line 1
    invoke-interface {p2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static t(Ljava/lang/String;ZLjava/util/Map;)V
    .locals 0

    .line 1
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p0, p1, p2}, Lcii;->s(Ljava/lang/String;Ljava/lang/Object;Ljava/util/Map;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static u(Ljava/lang/String;I)V
    .locals 8

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0, p1}, Lck$$ExternalSyntheticApiModelOutline0;->m$1(Ljava/lang/String;I)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    :try_start_0
    sget-object v0, Lcii;->d:Ljava/lang/reflect/Method;

    .line 20
    .line 21
    const/4 v1, 0x2

    .line 22
    const/4 v2, 0x1

    .line 23
    const/4 v3, 0x0

    .line 24
    const/4 v4, 0x3

    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    const-class v0, Landroid/os/Trace;

    .line 28
    .line 29
    const-string v5, "asyncTraceBegin"

    .line 30
    .line 31
    new-array v6, v4, [Ljava/lang/Class;

    .line 32
    .line 33
    sget-object v7, Ljava/lang/Long;->TYPE:Ljava/lang/Class;

    .line 34
    .line 35
    aput-object v7, v6, v3

    .line 36
    .line 37
    const-class v7, Ljava/lang/String;

    .line 38
    .line 39
    aput-object v7, v6, v2

    .line 40
    .line 41
    sget-object v7, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 42
    .line 43
    aput-object v7, v6, v1

    .line 44
    .line 45
    invoke-virtual {v0, v5, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sput-object v0, Lcii;->d:Ljava/lang/reflect/Method;

    .line 50
    .line 51
    :cond_1
    if-eqz v0, :cond_2

    .line 52
    .line 53
    sget-wide v5, Lcii;->a:J

    .line 54
    .line 55
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 56
    .line 57
    .line 58
    move-result-object v5

    .line 59
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    new-array v4, v4, [Ljava/lang/Object;

    .line 64
    .line 65
    aput-object v5, v4, v3

    .line 66
    .line 67
    aput-object p0, v4, v2

    .line 68
    .line 69
    aput-object p1, v4, v1

    .line 70
    .line 71
    const/4 p0, 0x0

    .line 72
    invoke-virtual {v0, p0, v4}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_2
    const-string p0, "Required value was null."

    .line 77
    .line 78
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 79
    .line 80
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    throw p1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 84
    :catch_0
    move-exception p0

    .line 85
    invoke-static {p0}, Lcii;->F(Ljava/lang/Exception;)V

    .line 86
    .line 87
    .line 88
    :goto_0
    return-void
.end method

.method public static v(Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static w(Ljava/lang/String;I)V
    .locals 8

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0, p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/String;I)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    :try_start_0
    sget-object v0, Lcii;->e:Ljava/lang/reflect/Method;

    .line 20
    .line 21
    const/4 v1, 0x2

    .line 22
    const/4 v2, 0x1

    .line 23
    const/4 v3, 0x0

    .line 24
    const/4 v4, 0x3

    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    const-class v0, Landroid/os/Trace;

    .line 28
    .line 29
    const-string v5, "asyncTraceEnd"

    .line 30
    .line 31
    new-array v6, v4, [Ljava/lang/Class;

    .line 32
    .line 33
    sget-object v7, Ljava/lang/Long;->TYPE:Ljava/lang/Class;

    .line 34
    .line 35
    aput-object v7, v6, v3

    .line 36
    .line 37
    const-class v7, Ljava/lang/String;

    .line 38
    .line 39
    aput-object v7, v6, v2

    .line 40
    .line 41
    sget-object v7, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 42
    .line 43
    aput-object v7, v6, v1

    .line 44
    .line 45
    invoke-virtual {v0, v5, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sput-object v0, Lcii;->e:Ljava/lang/reflect/Method;

    .line 50
    .line 51
    :cond_1
    if-eqz v0, :cond_2

    .line 52
    .line 53
    sget-wide v5, Lcii;->a:J

    .line 54
    .line 55
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 56
    .line 57
    .line 58
    move-result-object v5

    .line 59
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    new-array v4, v4, [Ljava/lang/Object;

    .line 64
    .line 65
    aput-object v5, v4, v3

    .line 66
    .line 67
    aput-object p0, v4, v2

    .line 68
    .line 69
    aput-object p1, v4, v1

    .line 70
    .line 71
    const/4 p0, 0x0

    .line 72
    invoke-virtual {v0, p0, v4}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_2
    const-string p0, "Required value was null."

    .line 77
    .line 78
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 79
    .line 80
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    throw p1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 84
    :catch_0
    move-exception p0

    .line 85
    invoke-static {p0}, Lcii;->F(Ljava/lang/Exception;)V

    .line 86
    .line 87
    .line 88
    :goto_0
    return-void
.end method

.method public static x(Ljava/lang/String;I)V
    .locals 8

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    int-to-long v0, p1

    .line 12
    invoke-static {p0, v0, v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/String;J)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :try_start_0
    sget-object v0, Lcii;->f:Ljava/lang/reflect/Method;

    .line 21
    .line 22
    const/4 v1, 0x2

    .line 23
    const/4 v2, 0x1

    .line 24
    const/4 v3, 0x0

    .line 25
    const/4 v4, 0x3

    .line 26
    if-nez v0, :cond_1

    .line 27
    .line 28
    const-class v0, Landroid/os/Trace;

    .line 29
    .line 30
    const-string v5, "traceCounter"

    .line 31
    .line 32
    new-array v6, v4, [Ljava/lang/Class;

    .line 33
    .line 34
    sget-object v7, Ljava/lang/Long;->TYPE:Ljava/lang/Class;

    .line 35
    .line 36
    aput-object v7, v6, v3

    .line 37
    .line 38
    const-class v7, Ljava/lang/String;

    .line 39
    .line 40
    aput-object v7, v6, v2

    .line 41
    .line 42
    sget-object v7, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 43
    .line 44
    aput-object v7, v6, v1

    .line 45
    .line 46
    invoke-virtual {v0, v5, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    sput-object v0, Lcii;->f:Ljava/lang/reflect/Method;

    .line 51
    .line 52
    :cond_1
    if-eqz v0, :cond_2

    .line 53
    .line 54
    sget-wide v5, Lcii;->a:J

    .line 55
    .line 56
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    new-array v4, v4, [Ljava/lang/Object;

    .line 65
    .line 66
    aput-object v5, v4, v3

    .line 67
    .line 68
    aput-object p0, v4, v2

    .line 69
    .line 70
    aput-object p1, v4, v1

    .line 71
    .line 72
    const/4 p0, 0x0

    .line 73
    invoke-virtual {v0, p0, v4}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_2
    const-string p0, "Required value was null."

    .line 78
    .line 79
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 80
    .line 81
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw p1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 85
    :catch_0
    move-exception p0

    .line 86
    invoke-static {p0}, Lcii;->F(Ljava/lang/Exception;)V

    .line 87
    .line 88
    .line 89
    :goto_0
    return-void
.end method

.method public static y()Z
    .locals 7

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline0;->m()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    :try_start_0
    sget-object v1, Lcii;->c:Ljava/lang/reflect/Method;

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    const/4 v3, 0x0

    .line 17
    if-nez v1, :cond_1

    .line 18
    .line 19
    const-class v1, Landroid/os/Trace;

    .line 20
    .line 21
    const-string v4, "TRACE_TAG_APP"

    .line 22
    .line 23
    invoke-virtual {v1, v4}, Ljava/lang/Class;->getField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-virtual {v4, v3}, Ljava/lang/reflect/Field;->getLong(Ljava/lang/Object;)J

    .line 28
    .line 29
    .line 30
    move-result-wide v4

    .line 31
    sput-wide v4, Lcii;->a:J

    .line 32
    .line 33
    const-string v4, "isTagEnabled"

    .line 34
    .line 35
    new-array v5, v2, [Ljava/lang/Class;

    .line 36
    .line 37
    sget-object v6, Ljava/lang/Long;->TYPE:Ljava/lang/Class;

    .line 38
    .line 39
    aput-object v6, v5, v0

    .line 40
    .line 41
    invoke-virtual {v1, v4, v5}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    sput-object v1, Lcii;->c:Ljava/lang/reflect/Method;

    .line 46
    .line 47
    :cond_1
    if-eqz v1, :cond_3

    .line 48
    .line 49
    sget-wide v4, Lcii;->a:J

    .line 50
    .line 51
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    new-array v2, v2, [Ljava/lang/Object;

    .line 56
    .line 57
    aput-object v4, v2, v0

    .line 58
    .line 59
    invoke-virtual {v1, v3, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    const-string v2, "null cannot be cast to non-null type kotlin.Boolean"

    .line 64
    .line 65
    if-nez v1, :cond_2

    .line 66
    .line 67
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    :cond_2
    check-cast v1, Ljava/lang/Boolean;

    .line 71
    .line 72
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    goto :goto_0

    .line 77
    :cond_3
    const-string v1, "Required value was null."

    .line 78
    .line 79
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 80
    .line 81
    invoke-direct {v2, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw v2
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 85
    :catch_0
    move-exception v1

    .line 86
    invoke-static {v1}, Lcii;->F(Ljava/lang/Exception;)V

    .line 87
    .line 88
    .line 89
    :goto_0
    return v0
.end method

.method public static z(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/16 v1, 0x7f

    .line 6
    .line 7
    if-le v0, v1, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    const-string v0, "substring(...)"

    .line 15
    .line 16
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-object p0
.end method


# virtual methods
.method public a(Lckz;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public e(Lckz;)V
    .locals 0

    .line 1
    return-void
.end method

.method public f(Lckz;)V
    .locals 0

    .line 1
    return-void
.end method
