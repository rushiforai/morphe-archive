.class public final Lacpg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacqy;


# static fields
.field private static final d:Ljava/util/logging/Logger;


# instance fields
.field public final a:Lacpf;

.field public final b:Lacqy;

.field public final c:Laaqh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-class v0, Lacpx;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/util/logging/Logger;->getLogger(Ljava/lang/String;)Ljava/util/logging/Logger;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lacpg;->d:Ljava/util/logging/Logger;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lacpf;Lacqy;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Laaqh;

    .line 5
    .line 6
    sget-object v1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 7
    .line 8
    const-class v2, Lacpx;

    .line 9
    .line 10
    invoke-direct {v0, v1, v2}, Laaqh;-><init>(Ljava/util/logging/Level;Ljava/lang/Class;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lacpg;->c:Laaqh;

    .line 14
    .line 15
    iput-object p1, p0, Lacpg;->a:Lacpf;

    .line 16
    .line 17
    iput-object p2, p0, Lacpg;->b:Lacqy;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b(ZILadzg;I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final c()V
    .locals 1

    .line 1
    :try_start_0
    iget-object v0, p0, Lacpg;->b:Lacqy;

    .line 2
    .line 3
    invoke-interface {v0}, Lacqy;->c()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :catch_0
    move-exception v0

    .line 8
    iget-object p0, p0, Lacpg;->a:Lacpf;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Lacpf;->e(Ljava/lang/Throwable;)V

    .line 11
    .line 12
    .line 13
    :goto_0
    return-void
.end method

.method public final close()V
    .locals 6

    .line 1
    :try_start_0
    iget-object p0, p0, Lacpg;->b:Lacqy;

    .line 2
    .line 3
    invoke-interface {p0}, Lacqy;->close()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    goto :goto_1

    .line 7
    :catch_0
    move-exception v0

    .line 8
    move-object p0, v0

    .line 9
    move-object v5, p0

    .line 10
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    sget-object v0, Lacpg;->d:Ljava/util/logging/Logger;

    .line 15
    .line 16
    const-class v1, Ljava/io/IOException;

    .line 17
    .line 18
    invoke-virtual {p0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    sget-object p0, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p0, Ljava/util/logging/Level;->INFO:Ljava/util/logging/Level;

    .line 28
    .line 29
    :goto_0
    move-object v1, p0

    .line 30
    const-string v3, "close"

    .line 31
    .line 32
    const-string v4, "Failed closing connection"

    .line 33
    .line 34
    const-string v2, "io.grpc.okhttp.ExceptionHandlingFrameWriter"

    .line 35
    .line 36
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    :goto_1
    return-void
.end method

.method public final d(ZII)V
    .locals 7

    .line 1
    int-to-long v0, p2

    .line 2
    int-to-long v2, p3

    .line 3
    const/16 v4, 0x20

    .line 4
    .line 5
    shl-long/2addr v0, v4

    .line 6
    const-wide v4, 0xffffffffL

    .line 7
    .line 8
    .line 9
    .line 10
    .line 11
    and-long/2addr v2, v4

    .line 12
    iget-object v4, p0, Lacpg;->c:Laaqh;

    .line 13
    .line 14
    const/4 v5, 0x2

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    invoke-virtual {v4}, Laaqh;->a()Z

    .line 18
    .line 19
    .line 20
    move-result v6

    .line 21
    if-eqz v6, :cond_1

    .line 22
    .line 23
    or-long/2addr v0, v2

    .line 24
    iget-object v2, v4, Laaqh;->b:Ljava/lang/Object;

    .line 25
    .line 26
    iget-object v3, v4, Laaqh;->a:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-static {v5}, Lzvx;->f(I)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    new-instance v5, Ljava/lang/StringBuilder;

    .line 33
    .line 34
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const-string v4, " PING: ack=true bytes="

    .line 41
    .line 42
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v5, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v3, Ljava/util/logging/Level;

    .line 53
    .line 54
    check-cast v2, Ljava/util/logging/Logger;

    .line 55
    .line 56
    const-string v1, "io.grpc.okhttp.OkHttpFrameLogger"

    .line 57
    .line 58
    const-string v4, "logPingAck"

    .line 59
    .line 60
    invoke-virtual {v2, v3, v1, v4, v0}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    or-long/2addr v0, v2

    .line 65
    invoke-virtual {v4, v5, v0, v1}, Laaqh;->d(IJ)V

    .line 66
    .line 67
    .line 68
    :cond_1
    :goto_0
    :try_start_0
    iget-object v0, p0, Lacpg;->b:Lacqy;

    .line 69
    .line 70
    if-eqz p1, :cond_2

    .line 71
    .line 72
    move-object v1, v0

    .line 73
    check-cast v1, Lacph;

    .line 74
    .line 75
    iget-object v1, v1, Lacph;->b:Lacpe;

    .line 76
    .line 77
    iget v2, v1, Lacpe;->h:I

    .line 78
    .line 79
    add-int/lit8 v2, v2, 0x1

    .line 80
    .line 81
    iput v2, v1, Lacpe;->h:I

    .line 82
    .line 83
    :cond_2
    check-cast v0, Lacph;

    .line 84
    .line 85
    iget-object v0, v0, Lacph;->a:Lacqy;

    .line 86
    .line 87
    invoke-interface {v0, p1, p2, p3}, Lacqy;->d(ZII)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 88
    .line 89
    .line 90
    goto :goto_1

    .line 91
    :catch_0
    move-exception p1

    .line 92
    iget-object p0, p0, Lacpg;->a:Lacpf;

    .line 93
    .line 94
    invoke-interface {p0, p1}, Lacpf;->e(Ljava/lang/Throwable;)V

    .line 95
    .line 96
    .line 97
    :goto_1
    return-void
.end method

.method public final e(ILacqx;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lacpg;->c:Laaqh;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-virtual {v0, v1, p1, p2}, Laaqh;->e(IILacqx;)V

    .line 5
    .line 6
    .line 7
    :try_start_0
    iget-object v0, p0, Lacpg;->b:Lacqy;

    .line 8
    .line 9
    move-object v1, v0

    .line 10
    check-cast v1, Lacph;

    .line 11
    .line 12
    iget-object v1, v1, Lacph;->b:Lacpe;

    .line 13
    .line 14
    iget v2, v1, Lacpe;->h:I

    .line 15
    .line 16
    add-int/lit8 v2, v2, 0x1

    .line 17
    .line 18
    iput v2, v1, Lacpe;->h:I

    .line 19
    .line 20
    check-cast v0, Lacph;

    .line 21
    .line 22
    iget-object v0, v0, Lacph;->a:Lacqy;

    .line 23
    .line 24
    invoke-interface {v0, p1, p2}, Lacqy;->e(ILacqx;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception p1

    .line 29
    iget-object p0, p0, Lacpg;->a:Lacpf;

    .line 30
    .line 31
    invoke-interface {p0, p1}, Lacpf;->e(Ljava/lang/Throwable;)V

    .line 32
    .line 33
    .line 34
    :goto_0
    return-void
.end method

.method public final f(IJ)V
    .locals 2

    .line 1
    iget-object v0, p0, Lacpg;->c:Laaqh;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-virtual {v0, v1, p1, p2, p3}, Laaqh;->f(IIJ)V

    .line 5
    .line 6
    .line 7
    :try_start_0
    iget-object v0, p0, Lacpg;->b:Lacqy;

    .line 8
    .line 9
    check-cast v0, Lacph;

    .line 10
    .line 11
    iget-object v0, v0, Lacph;->a:Lacqy;

    .line 12
    .line 13
    invoke-interface {v0, p1, p2, p3}, Lacqy;->f(IJ)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :catch_0
    move-exception p1

    .line 18
    iget-object p0, p0, Lacpg;->a:Lacpf;

    .line 19
    .line 20
    invoke-interface {p0, p1}, Lacpf;->e(Ljava/lang/Throwable;)V

    .line 21
    .line 22
    .line 23
    :goto_0
    return-void
.end method

.method public final g(Lacqx;[B)V
    .locals 4

    .line 1
    sget-object v0, Ladzj;->a:Ladzj;

    .line 2
    .line 3
    iget-object v0, p0, Lacpg;->c:Laaqh;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {p2}, Ladzx;->g([B)Ladzj;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    const/4 v3, 0x2

    .line 11
    invoke-virtual {v0, v3, v1, p1, v2}, Laaqh;->c(IILacqx;Ladzj;)V

    .line 12
    .line 13
    .line 14
    :try_start_0
    iget-object v0, p0, Lacpg;->b:Lacqy;

    .line 15
    .line 16
    move-object v1, v0

    .line 17
    check-cast v1, Lacph;

    .line 18
    .line 19
    iget-object v1, v1, Lacph;->a:Lacqy;

    .line 20
    .line 21
    invoke-interface {v1, p1, p2}, Lacqy;->g(Lacqx;[B)V

    .line 22
    .line 23
    .line 24
    invoke-interface {v0}, Lacqy;->c()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception p1

    .line 29
    iget-object p0, p0, Lacpg;->a:Lacpf;

    .line 30
    .line 31
    invoke-interface {p0, p1}, Lacpf;->e(Ljava/lang/Throwable;)V

    .line 32
    .line 33
    .line 34
    :goto_0
    return-void
.end method

.method public final h(ZILjava/util/List;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final i(Laejl;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final j(Laejl;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
