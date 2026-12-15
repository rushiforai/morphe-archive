.class public final Ladrx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;
.implements Ljava/io/Flushable;


# static fields
.field public static final synthetic d:I


# instance fields
.field public final a:Ladua;

.field public b:I

.field public c:I

.field private e:I

.field private f:I

.field private g:I


# direct methods
.method public constructor <init>(Ljava/io/File;J)V
    .locals 6

    .line 1
    sget-object v1, Ladzn;->a:Ladzn;

    .line 2
    .line 3
    sget-object v0, Laeaa;->a:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {p1}, Lzzn;->d(Ljava/io/File;)Laeaa;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    const-string p1, "fileSystem"

    .line 10
    .line 11
    invoke-static {v1, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    sget-object v5, Laduf;->a:Laduf;

    .line 15
    .line 16
    invoke-static {v1, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const-string p1, "taskRunner"

    .line 20
    .line 21
    invoke-static {v5, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    new-instance v0, Ladua;

    .line 28
    .line 29
    move-wide v3, p2

    .line 30
    invoke-direct/range {v0 .. v5}, Ladua;-><init>(Ladzn;Laeaa;JLaduf;)V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Ladrx;->a:Ladua;

    .line 34
    .line 35
    return-void
.end method


# virtual methods
.method public final a(Ladtu;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    :try_start_0
    invoke-virtual {p1}, Ladtu;->b()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    :catch_0
    :cond_0
    return-void
.end method

.method public final b(Ladsz;)V
    .locals 0

    .line 1
    iget-object p1, p1, Ladsz;->a:Ladss;

    .line 2
    .line 3
    iget-object p0, p0, Ladrx;->a:Ladua;

    .line 4
    .line 5
    invoke-static {p1}, Lzzj;->c(Ladss;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p0, p1}, Ladua;->i(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final declared-synchronized c()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Ladrx;->f:I

    .line 3
    .line 4
    add-int/lit8 v0, v0, 0x1

    .line 5
    .line 6
    iput v0, p0, Ladrx;->f:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    monitor-exit p0

    .line 9
    return-void

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw v0

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    goto :goto_0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Ladrx;->a:Ladua;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladua;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final declared-synchronized d(Lzwy;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Ladrx;->g:I

    .line 3
    .line 4
    add-int/lit8 v0, v0, 0x1

    .line 5
    .line 6
    iput v0, p0, Ladrx;->g:I

    .line 7
    .line 8
    iget-object v0, p1, Lzwy;->b:Ljava/lang/Object;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object p1, p1, Lzwy;->a:Ljava/lang/Object;

    .line 13
    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    iget p1, p0, Ladrx;->f:I

    .line 17
    .line 18
    add-int/lit8 p1, p1, 0x1

    .line 19
    .line 20
    iput p1, p0, Ladrx;->f:I

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget p1, p0, Ladrx;->e:I

    .line 24
    .line 25
    add-int/lit8 p1, p1, 0x1

    .line 26
    .line 27
    iput p1, p0, Ladrx;->e:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    :cond_1
    :goto_0
    monitor-exit p0

    .line 30
    return-void

    .line 31
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    throw p1

    .line 33
    :catchall_0
    move-exception p1

    .line 34
    goto :goto_1
.end method

.method public final flush()V
    .locals 0

    .line 1
    iget-object p0, p0, Ladrx;->a:Ladua;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladua;->flush()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
