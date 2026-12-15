.class public Lwph;
.super Lwox;
.source "PG"


# static fields
.field public static final b:Lj$/time/Duration;

.field public static final c:Lj$/time/Duration;

.field public static final d:Lwze;

.field private static final serialVersionUID:J = 0x3f3d7d7ae9a55157L


# instance fields
.field public final e:Ljava/lang/Object;

.field public volatile f:Lwpe;

.field public transient g:Lwpg;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-wide/16 v0, 0x3

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v2

    .line 7
    sput-object v2, Lwph;->b:Lj$/time/Duration;

    .line 8
    .line 9
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const-wide/16 v1, 0x2d

    .line 14
    .line 15
    invoke-virtual {v0, v1, v2}, Lj$/time/Duration;->plusSeconds(J)Lj$/time/Duration;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lwph;->c:Lj$/time/Duration;

    .line 20
    .line 21
    sget-object v0, Lxei;->b:Lwze;

    .line 22
    .line 23
    sput-object v0, Lwph;->d:Lwze;

    .line 24
    .line 25
    return-void
.end method

.method protected constructor <init>()V
    .locals 3

    .line 55
    sget-object v0, Lwph;->c:Lj$/time/Duration;

    sget-object v1, Lwph;->b:Lj$/time/Duration;

    const/4 v2, 0x0

    invoke-direct {p0, v2, v0, v1}, Lwph;-><init>(Lwoz;Lj$/time/Duration;Lj$/time/Duration;)V

    return-void
.end method

.method public constructor <init>(Lwoz;Lj$/time/Duration;Lj$/time/Duration;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lwox;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    new-array v0, v0, [B

    .line 6
    .line 7
    iput-object v0, p0, Lwph;->e:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lwph;->f:Lwpe;

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    sget-object v0, Lwph;->d:Lwze;

    .line 15
    .line 16
    invoke-static {p1, v0}, Lwpe;->a(Lwoz;Ljava/util/Map;)Lwpe;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Lwph;->f:Lwpe;

    .line 21
    .line 22
    :cond_0
    const-string p0, "refreshMargin"

    .line 23
    .line 24
    invoke-static {p2, p0}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p2}, Lj$/time/Duration;->isNegative()Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    xor-int/lit8 p0, p0, 0x1

    .line 32
    .line 33
    const-string p1, "refreshMargin can\'t be negative"

    .line 34
    .line 35
    invoke-static {p0, p1}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    const-string p0, "expirationMargin"

    .line 39
    .line 40
    invoke-static {p3, p0}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p3}, Lj$/time/Duration;->isNegative()Z

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    xor-int/lit8 p0, p0, 0x1

    .line 48
    .line 49
    const-string p1, "expirationMargin can\'t be negative"

    .line 50
    .line 51
    invoke-static {p0, p1}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method private final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Lwph;->f:Lwpe;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x3

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x1

    .line 8
    :goto_0
    return p0
.end method

.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->defaultReadObject()V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    iput-object p1, p0, Lwph;->g:Lwpg;

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public a(Ljava/util/concurrent/Executor;Lacdr;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Lwph;->b()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lwph;->f:Lwpe;

    .line 9
    .line 10
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    goto/16 :goto_2

    .line 15
    .line 16
    :cond_0
    iget-object v0, p0, Lwph;->e:Ljava/lang/Object;

    .line 17
    .line 18
    monitor-enter v0

    .line 19
    :try_start_0
    invoke-direct {p0}, Lwph;->b()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-eq v2, v1, :cond_2

    .line 24
    .line 25
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 26
    :try_start_1
    iget-object v2, p0, Lwph;->g:Lwpg;

    .line 27
    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    new-instance v1, Lwpc;

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    invoke-direct {v1, v2, v3}, Lwpc;-><init>(Lwpg;Z)V

    .line 34
    .line 35
    .line 36
    monitor-exit v0

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    new-instance v2, Lduy;

    .line 39
    .line 40
    const/4 v3, 0x4

    .line 41
    invoke-direct {v2, p0, v3}, Lduy;-><init>(Lwph;I)V

    .line 42
    .line 43
    .line 44
    new-instance v3, Lycc;

    .line 45
    .line 46
    invoke-direct {v3, v2}, Lycc;-><init>(Ljava/util/concurrent/Callable;)V

    .line 47
    .line 48
    .line 49
    new-instance v2, Lwpg;

    .line 50
    .line 51
    new-instance v4, Ldxz;

    .line 52
    .line 53
    const/4 v5, 0x2

    .line 54
    invoke-direct {v4, p0, v3, v5}, Ldxz;-><init>(Lwph;Lycc;I)V

    .line 55
    .line 56
    .line 57
    invoke-direct {v2, p0, v3, v4}, Lwpg;-><init>(Lwph;Lycc;Ldxz;)V

    .line 58
    .line 59
    .line 60
    iput-object v2, p0, Lwph;->g:Lwpg;

    .line 61
    .line 62
    new-instance v2, Lwpc;

    .line 63
    .line 64
    iget-object v3, p0, Lwph;->g:Lwpg;

    .line 65
    .line 66
    invoke-direct {v2, v3, v1}, Lwpc;-><init>(Lwpg;Z)V

    .line 67
    .line 68
    .line 69
    monitor-exit v0

    .line 70
    move-object v1, v2

    .line 71
    goto :goto_1

    .line 72
    :goto_0
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 73
    :try_start_2
    throw p0

    .line 74
    :catchall_0
    move-exception p0

    .line 75
    goto :goto_0

    .line 76
    :cond_2
    const/4 v1, 0x0

    .line 77
    :goto_1
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 78
    if-eqz v1, :cond_3

    .line 79
    .line 80
    iget-boolean v0, v1, Lwpc;->b:Z

    .line 81
    .line 82
    if-eqz v0, :cond_3

    .line 83
    .line 84
    iget-object v0, v1, Lwpc;->a:Lwpg;

    .line 85
    .line 86
    invoke-interface {p1, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 87
    .line 88
    .line 89
    :cond_3
    iget-object p1, p0, Lwph;->e:Ljava/lang/Object;

    .line 90
    .line 91
    monitor-enter p1

    .line 92
    :try_start_3
    invoke-direct {p0}, Lwph;->b()I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    const/4 v2, 0x3

    .line 97
    if-eq v0, v2, :cond_4

    .line 98
    .line 99
    iget-object p0, p0, Lwph;->f:Lwpe;

    .line 100
    .line 101
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    monitor-exit p1

    .line 106
    goto :goto_2

    .line 107
    :cond_4
    if-eqz v1, :cond_5

    .line 108
    .line 109
    iget-object p0, v1, Lwpc;->a:Lwpg;

    .line 110
    .line 111
    monitor-exit p1

    .line 112
    goto :goto_2

    .line 113
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 114
    .line 115
    const-string v0, "Credentials expired, but there is no task to refresh"

    .line 116
    .line 117
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    monitor-exit p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 125
    :goto_2
    new-instance p1, Lwpd;

    .line 126
    .line 127
    invoke-direct {p1, p2}, Lwpd;-><init>(Lacdr;)V

    .line 128
    .line 129
    .line 130
    sget-object p2, Lyav;->a:Lyav;

    .line 131
    .line 132
    invoke-static {p0, p1, p2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 133
    .line 134
    .line 135
    return-void

    .line 136
    :goto_3
    :try_start_4
    monitor-exit p1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 137
    throw p0

    .line 138
    :catchall_1
    move-exception p0

    .line 139
    goto :goto_3

    .line 140
    :goto_4
    :try_start_5
    monitor-exit v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 141
    throw p0

    .line 142
    :catchall_2
    move-exception p0

    .line 143
    goto :goto_4
.end method

.method public c()Lwoz;
    .locals 1

    .line 1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 2
    .line 3
    const-string v0, "OAuth2Credentials instance does not support refreshing the access token. An instance with a new access token should be used, or a derived type that supports refreshing."

    .line 4
    .line 5
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lwph;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    check-cast p1, Lwph;

    .line 8
    .line 9
    iget-object p0, p0, Lwph;->f:Lwpe;

    .line 10
    .line 11
    iget-object p1, p1, Lwph;->f:Lwpe;

    .line 12
    .line 13
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    :goto_0
    return p0
.end method

.method public hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lwph;->f:Lwpe;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lwph;->f:Lwpe;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, v0, Lwpe;->b:Ljava/util/Map;

    .line 6
    .line 7
    iget-object v0, v0, Lwpe;->a:Lwoz;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v1, 0x0

    .line 11
    move-object v0, v1

    .line 12
    :goto_0
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-string v2, "requestMetadata"

    .line 17
    .line 18
    invoke-virtual {p0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    const-string v1, "temporaryAccess"

    .line 22
    .line 23
    invoke-virtual {p0, v1, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lwrj;->toString()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method
