.class public final Laduj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladvc;
.implements Ladvr;


# instance fields
.field public final a:Ladtg;

.field public final b:Ljava/util/List;

.field public c:Ljava/net/Socket;

.field private final d:Laduf;

.field private final e:Laduy;

.field private final f:I

.field private final g:I

.field private final h:I

.field private final i:I

.field private final j:Z

.field private final k:Laduv;

.field private final l:Laduz;

.field private final m:Ladsz;

.field private final n:I

.field private final o:Z

.field private final p:Ladvk;

.field private volatile q:Z

.field private r:Ljava/net/Socket;

.field private s:Ladsp;

.field private t:Ladsx;

.field private u:Laduw;

.field private v:Ladug;


# direct methods
.method public constructor <init>(Laduf;Laduy;IIIIZLaduv;Laduz;Ladtg;Ljava/util/List;Ladsz;IZLadvk;)V
    .locals 1

    if-nez p1, :cond_0

    .line 1
    const-string v0, "taskRunner"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    if-nez p10, :cond_1

    const-string v0, "route"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laduj;->d:Laduf;

    iput-object p2, p0, Laduj;->e:Laduy;

    iput p3, p0, Laduj;->f:I

    iput p4, p0, Laduj;->g:I

    iput p5, p0, Laduj;->h:I

    iput p6, p0, Laduj;->i:I

    iput-boolean p7, p0, Laduj;->j:Z

    iput-object p8, p0, Laduj;->k:Laduv;

    iput-object p9, p0, Laduj;->l:Laduz;

    iput-object p10, p0, Laduj;->a:Ladtg;

    iput-object p11, p0, Laduj;->b:Ljava/util/List;

    iput-object p12, p0, Laduj;->m:Ladsz;

    iput p13, p0, Laduj;->n:I

    iput-boolean p14, p0, Laduj;->o:Z

    move-object/from16 p1, p15

    iput-object p1, p0, Laduj;->p:Ladvk;

    return-void
.end method

.method static synthetic j(Laduj;Ladtg;IZLadvk;I)Laduj;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    and-int/lit8 v1, p5, 0x1

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object v1, v0, Laduj;->a:Ladtg;

    .line 8
    .line 9
    move-object v10, v1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move-object/from16 v10, p1

    .line 12
    .line 13
    :goto_0
    and-int/lit8 v1, p5, 0x4

    .line 14
    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    iget-object v1, v0, Laduj;->m:Ladsz;

    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_1
    const/4 v1, 0x0

    .line 21
    :goto_1
    move-object v12, v1

    .line 22
    and-int/lit8 v1, p5, 0x8

    .line 23
    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    iget v1, v0, Laduj;->n:I

    .line 27
    .line 28
    move v13, v1

    .line 29
    goto :goto_2

    .line 30
    :cond_2
    move/from16 v13, p2

    .line 31
    .line 32
    :goto_2
    and-int/lit8 v1, p5, 0x10

    .line 33
    .line 34
    if-eqz v1, :cond_3

    .line 35
    .line 36
    iget-boolean v1, v0, Laduj;->o:Z

    .line 37
    .line 38
    move v14, v1

    .line 39
    goto :goto_3

    .line 40
    :cond_3
    move/from16 v14, p3

    .line 41
    .line 42
    :goto_3
    and-int/lit8 v1, p5, 0x20

    .line 43
    .line 44
    if-eqz v1, :cond_4

    .line 45
    .line 46
    iget-object v1, v0, Laduj;->p:Ladvk;

    .line 47
    .line 48
    move-object v15, v1

    .line 49
    goto :goto_4

    .line 50
    :cond_4
    move-object/from16 v15, p4

    .line 51
    .line 52
    :goto_4
    iget-object v1, v0, Laduj;->d:Laduf;

    .line 53
    .line 54
    iget-object v2, v0, Laduj;->e:Laduy;

    .line 55
    .line 56
    iget v3, v0, Laduj;->f:I

    .line 57
    .line 58
    iget v4, v0, Laduj;->g:I

    .line 59
    .line 60
    iget v5, v0, Laduj;->h:I

    .line 61
    .line 62
    iget v6, v0, Laduj;->i:I

    .line 63
    .line 64
    iget-boolean v7, v0, Laduj;->j:Z

    .line 65
    .line 66
    iget-object v8, v0, Laduj;->k:Laduv;

    .line 67
    .line 68
    iget-object v9, v0, Laduj;->l:Laduz;

    .line 69
    .line 70
    iget-object v11, v0, Laduj;->b:Ljava/util/List;

    .line 71
    .line 72
    new-instance v0, Laduj;

    .line 73
    .line 74
    invoke-direct/range {v0 .. v15}, Laduj;-><init>(Laduf;Laduy;IIIIZLaduv;Laduz;Ladtg;Ljava/util/List;Ladsz;IZLadvk;)V

    .line 75
    .line 76
    .line 77
    return-object v0
.end method

.method private final k(Ljava/util/List;Ljavax/net/ssl/SSLSocket;)Laduj;
    .locals 8

    .line 1
    iget v0, p0, Laduj;->n:I

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    add-int/lit8 v2, v0, 0x1

    .line 8
    .line 9
    move v4, v2

    .line 10
    :goto_0
    if-ge v4, v1, :cond_5

    .line 11
    .line 12
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Ladsg;

    .line 17
    .line 18
    if-nez p2, :cond_0

    .line 19
    .line 20
    const-string v3, "socket"

    .line 21
    .line 22
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    iget-boolean v3, v2, Ladsg;->c:Z

    .line 26
    .line 27
    if-eqz v3, :cond_2

    .line 28
    .line 29
    iget-object v3, v2, Ladsg;->f:[Ljava/lang/String;

    .line 30
    .line 31
    if-eqz v3, :cond_1

    .line 32
    .line 33
    invoke-virtual {p2}, Ljavax/net/ssl/SSLSocket;->getEnabledProtocols()[Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    sget-object v6, Lacvp;->a:Lacvp;

    .line 38
    .line 39
    invoke-static {v3, v5, v6}, Ladto;->m([Ljava/lang/String;[Ljava/lang/String;Ljava/util/Comparator;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_2

    .line 44
    .line 45
    :cond_1
    iget-object v2, v2, Ladsg;->e:[Ljava/lang/String;

    .line 46
    .line 47
    if-eqz v2, :cond_3

    .line 48
    .line 49
    invoke-virtual {p2}, Ljavax/net/ssl/SSLSocket;->getEnabledCipherSuites()[Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    sget-object v5, Ladse;->a:Ljava/util/Comparator;

    .line 54
    .line 55
    invoke-static {v2, v3, v5}, Ladto;->m([Ljava/lang/String;[Ljava/lang/String;Ljava/util/Comparator;)Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    if-nez v2, :cond_3

    .line 60
    .line 61
    :cond_2
    add-int/lit8 v4, v4, 0x1

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_3
    const/4 p1, -0x1

    .line 65
    if-eq v0, p1, :cond_4

    .line 66
    .line 67
    const/4 p1, 0x1

    .line 68
    goto :goto_1

    .line 69
    :cond_4
    const/4 p1, 0x0

    .line 70
    :goto_1
    move v5, p1

    .line 71
    const/4 v6, 0x0

    .line 72
    const/16 v7, 0x27

    .line 73
    .line 74
    const/4 v3, 0x0

    .line 75
    move-object v2, p0

    .line 76
    invoke-static/range {v2 .. v7}, Laduj;->j(Laduj;Ladtg;IZLadvk;I)Laduj;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_2

    .line 81
    :cond_5
    const/4 p0, 0x0

    .line 82
    :goto_2
    return-object p0
.end method

.method private final l()V
    .locals 4

    .line 1
    iget-object v0, p0, Laduj;->a:Ladtg;

    .line 2
    .line 3
    iget-object v1, v0, Ladtg;->b:Ljava/net/Proxy;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/net/Proxy;->type()Ljava/net/Proxy$Type;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    sget-object v3, Ladui;->a:[I

    .line 12
    .line 13
    invoke-virtual {v2}, Ljava/net/Proxy$Type;->ordinal()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    aget v2, v3, v2

    .line 18
    .line 19
    const/4 v3, 0x1

    .line 20
    if-eq v2, v3, :cond_1

    .line 21
    .line 22
    const/4 v3, 0x2

    .line 23
    if-eq v2, v3, :cond_1

    .line 24
    .line 25
    :cond_0
    new-instance v2, Ljava/net/Socket;

    .line 26
    .line 27
    invoke-direct {v2, v1}, Ljava/net/Socket;-><init>(Ljava/net/Proxy;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    iget-object v1, v0, Ladtg;->a:Ladrp;

    .line 32
    .line 33
    iget-object v1, v1, Ladrp;->b:Ljavax/net/SocketFactory;

    .line 34
    .line 35
    invoke-virtual {v1}, Ljavax/net/SocketFactory;->createSocket()Ljava/net/Socket;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    if-nez v2, :cond_2

    .line 40
    .line 41
    invoke-static {}, Lacyo;->g()V

    .line 42
    .line 43
    .line 44
    :cond_2
    :goto_0
    iput-object v2, p0, Laduj;->r:Ljava/net/Socket;

    .line 45
    .line 46
    iget-boolean v1, p0, Laduj;->q:Z

    .line 47
    .line 48
    if-nez v1, :cond_6

    .line 49
    .line 50
    iget v1, p0, Laduj;->i:I

    .line 51
    .line 52
    invoke-virtual {v2, v1}, Ljava/net/Socket;->setSoTimeout(I)V

    .line 53
    .line 54
    .line 55
    :try_start_0
    sget-object v1, Ladxs;->c:Ladxs;

    .line 56
    .line 57
    iget-object v0, v0, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 58
    .line 59
    iget v3, p0, Laduj;->h:I

    .line 60
    .line 61
    invoke-virtual {v1, v2, v0, v3}, Ladxs;->l(Ljava/net/Socket;Ljava/net/InetSocketAddress;I)V
    :try_end_0
    .catch Ljava/net/ConnectException; {:try_start_0 .. :try_end_0} :catch_1

    .line 62
    .line 63
    .line 64
    const-string v0, "<this>"

    .line 65
    .line 66
    if-nez v2, :cond_3

    .line 67
    .line 68
    :try_start_1
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    :cond_3
    if-nez v2, :cond_4

    .line 72
    .line 73
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :cond_4
    new-instance v0, Laeax;

    .line 77
    .line 78
    invoke-direct {v0, v2}, Laeax;-><init>(Ljava/net/Socket;)V

    .line 79
    .line 80
    .line 81
    new-instance v1, Ladug;

    .line 82
    .line 83
    invoke-direct {v1, v0}, Ladug;-><init>(Laean;)V

    .line 84
    .line 85
    .line 86
    iput-object v1, p0, Laduj;->v:Ladug;
    :try_end_1
    .catch Ljava/lang/NullPointerException; {:try_start_1 .. :try_end_1} :catch_0

    .line 87
    .line 88
    goto :goto_1

    .line 89
    :catch_0
    move-exception p0

    .line 90
    invoke-virtual {p0}, Ljava/lang/NullPointerException;->getMessage()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    const-string v1, "throw with null exception"

    .line 95
    .line 96
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    move-result v0

    .line 100
    if-nez v0, :cond_5

    .line 101
    .line 102
    :goto_1
    return-void

    .line 103
    :cond_5
    new-instance v0, Ljava/io/IOException;

    .line 104
    .line 105
    invoke-direct {v0, p0}, Ljava/io/IOException;-><init>(Ljava/lang/Throwable;)V

    .line 106
    .line 107
    .line 108
    throw v0

    .line 109
    :catch_1
    move-exception v0

    .line 110
    iget-object p0, p0, Laduj;->a:Ladtg;

    .line 111
    .line 112
    new-instance v1, Ljava/net/ConnectException;

    .line 113
    .line 114
    iget-object p0, p0, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 115
    .line 116
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    const-string v2, "Failed to connect to "

    .line 124
    .line 125
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    invoke-direct {v1, p0}, Ljava/net/ConnectException;-><init>(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {v1, v0}, Ljava/net/ConnectException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 133
    .line 134
    .line 135
    throw v1

    .line 136
    :cond_6
    new-instance p0, Ljava/io/IOException;

    .line 137
    .line 138
    const-string v0, "canceled"

    .line 139
    .line 140
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    throw p0
.end method


# virtual methods
.method public final a()Ladtg;
    .locals 0

    .line 1
    iget-object p0, p0, Laduj;->a:Ladtg;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Laduw;
    .locals 4

    .line 1
    iget-object v0, p0, Laduj;->k:Laduv;

    .line 2
    .line 3
    iget-object v1, v0, Laduv;->a:Ladsw;

    .line 4
    .line 5
    iget-object v1, v1, Ladsw;->B:Lzxb;

    .line 6
    .line 7
    iget-object v2, p0, Laduj;->a:Ladtg;

    .line 8
    .line 9
    invoke-virtual {v1, v2}, Lzxb;->E(Ladtg;)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Laduj;->u:Laduw;

    .line 13
    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    invoke-static {}, Lacyo;->g()V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v3, v1, Laduw;->f:Laduk;

    .line 20
    .line 21
    if-nez v1, :cond_1

    .line 22
    .line 23
    const-string v3, "connection"

    .line 24
    .line 25
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    :cond_1
    if-nez v2, :cond_2

    .line 29
    .line 30
    const-string v2, "route"

    .line 31
    .line 32
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    :cond_2
    iget-object v2, p0, Laduj;->l:Laduz;

    .line 36
    .line 37
    iget-object v3, p0, Laduj;->b:Ljava/util/List;

    .line 38
    .line 39
    invoke-virtual {v2, p0, v3}, Laduz;->b(Laduj;Ljava/util/List;)Ladva;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    if-eqz v2, :cond_3

    .line 44
    .line 45
    iget-object v1, v2, Ladva;->a:Laduw;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_3
    monitor-enter v1

    .line 49
    :try_start_0
    iget-object v2, p0, Laduj;->e:Laduy;

    .line 50
    .line 51
    const-string v3, "connection"

    .line 52
    .line 53
    if-nez v1, :cond_4

    .line 54
    .line 55
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    :cond_4
    sget-object v3, Ladtq;->a:Ljava/util/TimeZone;

    .line 59
    .line 60
    iget-object v3, v2, Laduy;->d:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v3, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 63
    .line 64
    invoke-virtual {v3, v1}, Lj$/util/concurrent/ConcurrentLinkedQueue;->add(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2}, Laduy;->a()V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0, v1}, Laduv;->h(Laduw;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 71
    .line 72
    .line 73
    monitor-exit v1

    .line 74
    iget-object p0, p0, Laduj;->k:Laduv;

    .line 75
    .line 76
    iget-object p0, p0, Laduv;->c:Ladso;

    .line 77
    .line 78
    if-nez v1, :cond_5

    .line 79
    .line 80
    const-string p0, "connection"

    .line 81
    .line 82
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    :cond_5
    iget-object p0, v1, Laduw;->f:Laduk;

    .line 86
    .line 87
    if-nez v1, :cond_6

    .line 88
    .line 89
    const-string p0, "connection"

    .line 90
    .line 91
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    :cond_6
    :goto_0
    return-object v1

    .line 95
    :catchall_0
    move-exception p0

    .line 96
    monitor-exit v1

    .line 97
    throw p0
.end method

.method public final c()Ladvb;
    .locals 9

    .line 1
    const-string v0, "route"

    .line 2
    .line 3
    iget-object v1, p0, Laduj;->r:Ljava/net/Socket;

    .line 4
    .line 5
    if-nez v1, :cond_7

    .line 6
    .line 7
    iget-object v1, p0, Laduj;->k:Laduv;

    .line 8
    .line 9
    iget-object v2, v1, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 10
    .line 11
    invoke-interface {v2, p0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    const/4 v3, 0x0

    .line 16
    :try_start_0
    iget-object v1, v1, Laduv;->c:Ladso;

    .line 17
    .line 18
    iget-object v1, p0, Laduj;->a:Ladtg;

    .line 19
    .line 20
    iget-object v4, v1, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 21
    .line 22
    iget-object v5, v1, Ladtg;->b:Ljava/net/Proxy;

    .line 23
    .line 24
    const-string v6, "inetSocketAddress"

    .line 25
    .line 26
    if-nez v4, :cond_0

    .line 27
    .line 28
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    const-string v4, "proxy"

    .line 32
    .line 33
    if-nez v5, :cond_1

    .line 34
    .line 35
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    if-nez v1, :cond_2

    .line 39
    .line 40
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :cond_2
    invoke-direct {p0}, Laduj;->l()V

    .line 44
    .line 45
    .line 46
    const/4 v2, 0x1

    .line 47
    new-instance v1, Ladvb;

    .line 48
    .line 49
    invoke-direct {v1, p0, v3, v3}, Ladvb;-><init>(Ladvc;Ladvc;Ljava/lang/Throwable;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    .line 51
    .line 52
    iget-object v0, p0, Laduj;->k:Laduv;

    .line 53
    .line 54
    iget-object v0, v0, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 55
    .line 56
    invoke-interface {v0, p0}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :catch_0
    move-exception v1

    .line 61
    :try_start_1
    iget-object v4, p0, Laduj;->a:Ladtg;

    .line 62
    .line 63
    iget-object v5, v4, Ladtg;->a:Ladrp;

    .line 64
    .line 65
    iget-object v6, v5, Ladrp;->g:Ljava/net/Proxy;

    .line 66
    .line 67
    if-nez v6, :cond_3

    .line 68
    .line 69
    iget-object v6, v4, Ladtg;->b:Ljava/net/Proxy;

    .line 70
    .line 71
    invoke-virtual {v6}, Ljava/net/Proxy;->type()Ljava/net/Proxy$Type;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    sget-object v8, Ljava/net/Proxy$Type;->DIRECT:Ljava/net/Proxy$Type;

    .line 76
    .line 77
    if-eq v7, v8, :cond_3

    .line 78
    .line 79
    iget-object v7, v5, Ladrp;->h:Ljava/net/ProxySelector;

    .line 80
    .line 81
    iget-object v5, v5, Ladrp;->i:Ladss;

    .line 82
    .line 83
    invoke-virtual {v5}, Ladss;->f()Ljava/net/URI;

    .line 84
    .line 85
    .line 86
    move-result-object v5

    .line 87
    invoke-virtual {v6}, Ljava/net/Proxy;->address()Ljava/net/SocketAddress;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    invoke-virtual {v7, v5, v6, v1}, Ljava/net/ProxySelector;->connectFailed(Ljava/net/URI;Ljava/net/SocketAddress;Ljava/io/IOException;)V

    .line 92
    .line 93
    .line 94
    :cond_3
    iget-object v5, p0, Laduj;->k:Laduv;

    .line 95
    .line 96
    iget-object v5, v5, Laduv;->c:Ladso;

    .line 97
    .line 98
    iget-object v6, v4, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 99
    .line 100
    iget-object v7, v4, Ladtg;->b:Ljava/net/Proxy;

    .line 101
    .line 102
    invoke-virtual {v5, v6, v7}, Ladso;->c(Ljava/net/InetSocketAddress;Ljava/net/Proxy;)V

    .line 103
    .line 104
    .line 105
    if-nez v4, :cond_4

    .line 106
    .line 107
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    :cond_4
    new-instance v0, Ladvb;

    .line 111
    .line 112
    invoke-direct {v0, p0, v3, v1}, Ladvb;-><init>(Ladvc;Ladvc;Ljava/lang/Throwable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 113
    .line 114
    .line 115
    iget-object v1, p0, Laduj;->k:Laduv;

    .line 116
    .line 117
    iget-object v1, v1, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 118
    .line 119
    invoke-interface {v1, p0}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 120
    .line 121
    .line 122
    if-nez v2, :cond_5

    .line 123
    .line 124
    iget-object p0, p0, Laduj;->r:Ljava/net/Socket;

    .line 125
    .line 126
    if-eqz p0, :cond_5

    .line 127
    .line 128
    invoke-static {p0}, Ladtq;->i(Ljava/net/Socket;)V

    .line 129
    .line 130
    .line 131
    :cond_5
    move-object v1, v0

    .line 132
    :goto_0
    return-object v1

    .line 133
    :catchall_0
    move-exception v0

    .line 134
    iget-object v1, p0, Laduj;->k:Laduv;

    .line 135
    .line 136
    iget-object v1, v1, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 137
    .line 138
    invoke-interface {v1, p0}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    if-nez v2, :cond_6

    .line 142
    .line 143
    iget-object p0, p0, Laduj;->r:Ljava/net/Socket;

    .line 144
    .line 145
    if-eqz p0, :cond_6

    .line 146
    .line 147
    invoke-static {p0}, Ladtq;->i(Ljava/net/Socket;)V

    .line 148
    .line 149
    .line 150
    :cond_6
    throw v0

    .line 151
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 152
    .line 153
    const-string v0, "TCP already connected"

    .line 154
    .line 155
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    throw p0
.end method

.method public final d()Ladvb;
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v0, "Unable to find acceptable protocols. isFallback="

    .line 4
    .line 5
    const-string v2, "Unexpected response code for CONNECT: "

    .line 6
    .line 7
    iget-object v6, v1, Laduj;->r:Ljava/net/Socket;

    .line 8
    .line 9
    if-eqz v6, :cond_50

    .line 10
    .line 11
    invoke-virtual {v1}, Laduj;->i()Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-nez v3, :cond_4f

    .line 16
    .line 17
    iget-object v3, v1, Laduj;->a:Ladtg;

    .line 18
    .line 19
    iget-object v4, v3, Ladtg;->a:Ladrp;

    .line 20
    .line 21
    iget-object v5, v4, Ladrp;->k:Ljava/util/List;

    .line 22
    .line 23
    iget-object v7, v1, Laduj;->k:Laduv;

    .line 24
    .line 25
    iget-object v8, v7, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 26
    .line 27
    invoke-interface {v8, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    const/4 v12, 0x0

    .line 31
    const/4 v13, 0x0

    .line 32
    :try_start_0
    iget-object v8, v1, Laduj;->m:Ladsz;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_8
    .catchall {:try_start_0 .. :try_end_0} :catchall_9

    .line 33
    .line 34
    const/4 v14, 0x1

    .line 35
    if-eqz v8, :cond_8

    .line 36
    .line 37
    :try_start_1
    iget-object v9, v4, Ladrp;->i:Ladss;

    .line 38
    .line 39
    invoke-static {v9, v14}, Ladtq;->e(Ladss;Z)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v9

    .line 43
    const-string v10, "CONNECT "

    .line 44
    .line 45
    const-string v11, " HTTP/1.1"

    .line 46
    .line 47
    invoke-static {v9, v10, v11}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v9

    .line 51
    new-instance v10, Ladwf;

    .line 52
    .line 53
    iget-object v11, v1, Laduj;->v:Ladug;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_7
    .catchall {:try_start_1 .. :try_end_1} :catchall_9

    .line 54
    .line 55
    if-nez v11, :cond_0

    .line 56
    .line 57
    :try_start_2
    const-string v11, "socket"

    .line 58
    .line 59
    invoke-static {v11}, Lacyo;->j(Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_8
    .catchall {:try_start_2 .. :try_end_2} :catchall_9

    .line 60
    .line 61
    .line 62
    move-object v11, v13

    .line 63
    :cond_0
    :try_start_3
    invoke-direct {v10, v13, v1, v11}, Ladwf;-><init>(Ladsw;Ladvr;Ladug;)V

    .line 64
    .line 65
    .line 66
    iget-object v11, v1, Laduj;->v:Ladug;
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_7
    .catchall {:try_start_3 .. :try_end_3} :catchall_9

    .line 67
    .line 68
    if-nez v11, :cond_1

    .line 69
    .line 70
    :try_start_4
    const-string v11, "socket"

    .line 71
    .line 72
    invoke-static {v11}, Lacyo;->j(Ljava/lang/String;)V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_8
    .catchall {:try_start_4 .. :try_end_4} :catchall_9

    .line 73
    .line 74
    .line 75
    move-object v11, v13

    .line 76
    :cond_1
    :try_start_5
    iget-object v11, v11, Ladug;->b:Ladzi;

    .line 77
    .line 78
    invoke-interface {v11}, Ladzi;->jV()Laeaq;

    .line 79
    .line 80
    .line 81
    move-result-object v11

    .line 82
    iget v15, v1, Laduj;->f:I

    .line 83
    .line 84
    int-to-long v14, v15

    .line 85
    sget-object v13, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 86
    .line 87
    invoke-virtual {v11, v14, v15, v13}, Laeaq;->f(JLjava/util/concurrent/TimeUnit;)Laeaq;

    .line 88
    .line 89
    .line 90
    iget-object v11, v1, Laduj;->v:Ladug;

    .line 91
    .line 92
    if-nez v11, :cond_2

    .line 93
    .line 94
    const-string v11, "socket"

    .line 95
    .line 96
    invoke-static {v11}, Lacyo;->j(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    const/4 v11, 0x0

    .line 100
    :cond_2
    iget-object v11, v11, Ladug;->c:Ladzh;

    .line 101
    .line 102
    invoke-interface {v11}, Ladzh;->jV()Laeaq;

    .line 103
    .line 104
    .line 105
    move-result-object v11

    .line 106
    iget v13, v1, Laduj;->g:I

    .line 107
    .line 108
    int-to-long v13, v13

    .line 109
    sget-object v15, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 110
    .line 111
    invoke-virtual {v11, v13, v14, v15}, Laeaq;->f(JLjava/util/concurrent/TimeUnit;)Laeaq;

    .line 112
    .line 113
    .line 114
    iget-object v11, v8, Ladsz;->c:Ladsq;

    .line 115
    .line 116
    invoke-virtual {v10, v11, v9}, Ladwf;->m(Ladsq;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {v10}, Ladwf;->h()V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v10, v12}, Ladwf;->b(Z)Ladtc;

    .line 123
    .line 124
    .line 125
    move-result-object v9

    .line 126
    if-nez v9, :cond_3

    .line 127
    .line 128
    invoke-static {}, Lacyo;->g()V

    .line 129
    .line 130
    .line 131
    :cond_3
    invoke-virtual {v9, v8}, Ladtc;->g(Ladsz;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v9}, Ladtc;->a()Ladtd;

    .line 135
    .line 136
    .line 137
    move-result-object v8

    .line 138
    invoke-static {v8}, Ladtq;->a(Ladtd;)J

    .line 139
    .line 140
    .line 141
    move-result-wide v13

    .line 142
    const-wide/16 v17, -0x1

    .line 143
    .line 144
    cmp-long v9, v13, v17

    .line 145
    .line 146
    if-eqz v9, :cond_4

    .line 147
    .line 148
    iget-object v9, v8, Ladtd;->a:Ladsz;

    .line 149
    .line 150
    iget-object v9, v9, Ladsz;->a:Ladss;

    .line 151
    .line 152
    invoke-virtual {v10, v9, v13, v14}, Ladwf;->l(Ladss;J)Laeao;

    .line 153
    .line 154
    .line 155
    move-result-object v9

    .line 156
    sget-object v10, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 157
    .line 158
    const v11, 0x7fffffff

    .line 159
    .line 160
    .line 161
    invoke-static {v9, v11, v10}, Ladtq;->l(Laeao;ILjava/util/concurrent/TimeUnit;)Z

    .line 162
    .line 163
    .line 164
    invoke-interface {v9}, Laeao;->close()V

    .line 165
    .line 166
    .line 167
    :cond_4
    iget v9, v8, Ladtd;->d:I

    .line 168
    .line 169
    const/16 v10, 0xc8

    .line 170
    .line 171
    if-eq v9, v10, :cond_6

    .line 172
    .line 173
    const/16 v0, 0x197

    .line 174
    .line 175
    if-eq v9, v0, :cond_5

    .line 176
    .line 177
    new-instance v0, Ljava/io/IOException;

    .line 178
    .line 179
    iget v3, v8, Ladtd;->d:I

    .line 180
    .line 181
    new-instance v4, Ljava/lang/StringBuilder;

    .line 182
    .line 183
    invoke-direct {v4, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 187
    .line 188
    .line 189
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object v2

    .line 193
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    throw v0

    .line 197
    :cond_5
    new-instance v0, Ljava/io/IOException;

    .line 198
    .line 199
    const-string v2, "Failed to authenticate with proxy"

    .line 200
    .line 201
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    throw v0

    .line 205
    :cond_6
    new-instance v2, Ladvb;

    .line 206
    .line 207
    const/4 v8, 0x0

    .line 208
    invoke-direct {v2, v1, v8, v8}, Ladvb;-><init>(Ladvc;Ladvc;Ljava/lang/Throwable;)V

    .line 209
    .line 210
    .line 211
    iget-object v8, v2, Ladvb;->b:Ladvc;

    .line 212
    .line 213
    if-nez v8, :cond_7

    .line 214
    .line 215
    iget-object v8, v2, Ladvb;->c:Ljava/lang/Throwable;
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_7
    .catchall {:try_start_5 .. :try_end_5} :catchall_9

    .line 216
    .line 217
    if-eqz v8, :cond_8

    .line 218
    .line 219
    :cond_7
    iget-object v0, v1, Laduj;->k:Laduv;

    .line 220
    .line 221
    iget-object v0, v0, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 222
    .line 223
    invoke-interface {v0, v1}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 224
    .line 225
    .line 226
    iget-object v0, v1, Laduj;->c:Ljava/net/Socket;

    .line 227
    .line 228
    if-eqz v0, :cond_4b

    .line 229
    .line 230
    goto/16 :goto_13

    .line 231
    .line 232
    :cond_8
    :try_start_6
    iget-object v2, v4, Ladrp;->c:Ljavax/net/ssl/SSLSocketFactory;
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_7
    .catchall {:try_start_6 .. :try_end_6} :catchall_9

    .line 233
    .line 234
    if-eqz v2, :cond_38

    .line 235
    .line 236
    :try_start_7
    iget-object v8, v1, Laduj;->v:Ladug;
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_6
    .catchall {:try_start_7 .. :try_end_7} :catchall_8

    .line 237
    .line 238
    if-nez v8, :cond_9

    .line 239
    .line 240
    :try_start_8
    const-string v8, "socket"

    .line 241
    .line 242
    invoke-static {v8}, Lacyo;->j(Ljava/lang/String;)V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_7
    .catchall {:try_start_8 .. :try_end_8} :catchall_9

    .line 243
    .line 244
    .line 245
    const/4 v8, 0x0

    .line 246
    :cond_9
    :try_start_9
    iget-object v8, v8, Ladug;->b:Ladzi;

    .line 247
    .line 248
    check-cast v8, Laeai;

    .line 249
    .line 250
    iget-object v8, v8, Laeai;->b:Ladzg;

    .line 251
    .line 252
    invoke-virtual {v8}, Ladzg;->C()Z

    .line 253
    .line 254
    .line 255
    move-result v8

    .line 256
    if-eqz v8, :cond_37

    .line 257
    .line 258
    iget-object v8, v1, Laduj;->v:Ladug;
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_6
    .catchall {:try_start_9 .. :try_end_9} :catchall_8

    .line 259
    .line 260
    if-nez v8, :cond_a

    .line 261
    .line 262
    :try_start_a
    const-string v8, "socket"

    .line 263
    .line 264
    invoke-static {v8}, Lacyo;->j(Ljava/lang/String;)V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_7
    .catchall {:try_start_a .. :try_end_a} :catchall_9

    .line 265
    .line 266
    .line 267
    const/4 v8, 0x0

    .line 268
    :cond_a
    :try_start_b
    iget-object v8, v8, Ladug;->c:Ladzh;

    .line 269
    .line 270
    check-cast v8, Laeag;

    .line 271
    .line 272
    iget-object v8, v8, Laeag;->b:Ladzg;

    .line 273
    .line 274
    invoke-virtual {v8}, Ladzg;->C()Z

    .line 275
    .line 276
    .line 277
    move-result v8

    .line 278
    if-eqz v8, :cond_37

    .line 279
    .line 280
    iget-object v8, v7, Laduv;->c:Ladso;

    .line 281
    .line 282
    iget-object v8, v4, Ladrp;->i:Ladss;

    .line 283
    .line 284
    iget-object v9, v8, Ladss;->b:Ljava/lang/String;

    .line 285
    .line 286
    iget v8, v8, Ladss;->c:I

    .line 287
    .line 288
    const/4 v10, 0x1

    .line 289
    invoke-virtual {v2, v6, v9, v8, v10}, Ljavax/net/ssl/SSLSocketFactory;->createSocket(Ljava/net/Socket;Ljava/lang/String;IZ)Ljava/net/Socket;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    const-string v8, "null cannot be cast to non-null type javax.net.ssl.SSLSocket"
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_6
    .catchall {:try_start_b .. :try_end_b} :catchall_8

    .line 294
    .line 295
    if-nez v2, :cond_b

    .line 296
    .line 297
    :try_start_c
    invoke-static {v8}, Lacyo;->h(Ljava/lang/String;)V
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_7
    .catchall {:try_start_c .. :try_end_c} :catchall_9

    .line 298
    .line 299
    .line 300
    :cond_b
    :try_start_d
    check-cast v2, Ljavax/net/ssl/SSLSocket;

    .line 301
    .line 302
    const-string v8, "connectionSpecs"
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_6
    .catchall {:try_start_d .. :try_end_d} :catchall_8

    .line 303
    .line 304
    if-nez v5, :cond_c

    .line 305
    .line 306
    :try_start_e
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V
    :try_end_e
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_7
    .catchall {:try_start_e .. :try_end_e} :catchall_9

    .line 307
    .line 308
    .line 309
    :cond_c
    :try_start_f
    const-string v8, "sslSocket"
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_6
    .catchall {:try_start_f .. :try_end_f} :catchall_8

    .line 310
    .line 311
    if-nez v2, :cond_d

    .line 312
    .line 313
    :try_start_10
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_7
    .catchall {:try_start_10 .. :try_end_10} :catchall_9

    .line 314
    .line 315
    .line 316
    :cond_d
    :try_start_11
    iget v8, v1, Laduj;->n:I

    .line 317
    .line 318
    const/4 v10, -0x1

    .line 319
    if-eq v8, v10, :cond_e

    .line 320
    .line 321
    move-object v8, v1

    .line 322
    goto :goto_0

    .line 323
    :cond_e
    invoke-direct {v1, v5, v2}, Laduj;->k(Ljava/util/List;Ljavax/net/ssl/SSLSocket;)Laduj;

    .line 324
    .line 325
    .line 326
    move-result-object v8
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_6
    .catchall {:try_start_11 .. :try_end_11} :catchall_8

    .line 327
    if-nez v8, :cond_10

    .line 328
    .line 329
    :try_start_12
    new-instance v3, Ljava/net/UnknownServiceException;

    .line 330
    .line 331
    iget-boolean v4, v1, Laduj;->o:Z

    .line 332
    .line 333
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getEnabledProtocols()[Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v2

    .line 337
    if-nez v2, :cond_f

    .line 338
    .line 339
    invoke-static {}, Lacyo;->g()V

    .line 340
    .line 341
    .line 342
    :cond_f
    invoke-static {v2}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v2

    .line 346
    const-string v7, "toString(...)"

    .line 347
    .line 348
    invoke-static {v2, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 349
    .line 350
    .line 351
    new-instance v7, Ljava/lang/StringBuilder;

    .line 352
    .line 353
    invoke-direct {v7, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 354
    .line 355
    .line 356
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 357
    .line 358
    .line 359
    const-string v0, ", modes="

    .line 360
    .line 361
    invoke-virtual {v7, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 362
    .line 363
    .line 364
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 365
    .line 366
    .line 367
    const-string v0, ", supported protocols="

    .line 368
    .line 369
    invoke-virtual {v7, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 370
    .line 371
    .line 372
    invoke-virtual {v7, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 373
    .line 374
    .line 375
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 376
    .line 377
    .line 378
    move-result-object v0

    .line 379
    invoke-direct {v3, v0}, Ljava/net/UnknownServiceException;-><init>(Ljava/lang/String;)V

    .line 380
    .line 381
    .line 382
    throw v3
    :try_end_12
    .catch Ljava/io/IOException; {:try_start_12 .. :try_end_12} :catch_7
    .catchall {:try_start_12 .. :try_end_12} :catchall_9

    .line 383
    :cond_10
    :goto_0
    :try_start_13
    iget v0, v8, Laduj;->n:I

    .line 384
    .line 385
    invoke-interface {v5, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    check-cast v0, Ladsg;

    .line 390
    .line 391
    iget-boolean v11, v8, Laduj;->o:Z

    .line 392
    .line 393
    const-string v13, "sslSocket"
    :try_end_13
    .catch Ljava/io/IOException; {:try_start_13 .. :try_end_13} :catch_6
    .catchall {:try_start_13 .. :try_end_13} :catchall_8

    .line 394
    .line 395
    if-nez v2, :cond_11

    .line 396
    .line 397
    :try_start_14
    invoke-static {v13}, Lacyo;->i(Ljava/lang/String;)V
    :try_end_14
    .catch Ljava/io/IOException; {:try_start_14 .. :try_end_14} :catch_7
    .catchall {:try_start_14 .. :try_end_14} :catchall_9

    .line 398
    .line 399
    .line 400
    :cond_11
    :try_start_15
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getEnabledCipherSuites()[Ljava/lang/String;

    .line 401
    .line 402
    .line 403
    move-result-object v13
    :try_end_15
    .catch Ljava/io/IOException; {:try_start_15 .. :try_end_15} :catch_6
    .catchall {:try_start_15 .. :try_end_15} :catchall_8

    .line 404
    if-nez v13, :cond_12

    .line 405
    .line 406
    :try_start_16
    invoke-static {}, Lacyo;->g()V
    :try_end_16
    .catch Ljava/io/IOException; {:try_start_16 .. :try_end_16} :catch_7
    .catchall {:try_start_16 .. :try_end_16} :catchall_9

    .line 407
    .line 408
    .line 409
    :cond_12
    :try_start_17
    const-string v14, "<this>"
    :try_end_17
    .catch Ljava/io/IOException; {:try_start_17 .. :try_end_17} :catch_6
    .catchall {:try_start_17 .. :try_end_17} :catchall_8

    .line 410
    .line 411
    if-nez v0, :cond_13

    .line 412
    .line 413
    :try_start_18
    invoke-static {v14}, Lacyo;->i(Ljava/lang/String;)V
    :try_end_18
    .catch Ljava/io/IOException; {:try_start_18 .. :try_end_18} :catch_7
    .catchall {:try_start_18 .. :try_end_18} :catchall_9

    .line 414
    .line 415
    .line 416
    :cond_13
    :try_start_19
    const-string v14, "socketEnabledCipherSuites"
    :try_end_19
    .catch Ljava/io/IOException; {:try_start_19 .. :try_end_19} :catch_6
    .catchall {:try_start_19 .. :try_end_19} :catchall_8

    .line 417
    .line 418
    if-nez v13, :cond_14

    .line 419
    .line 420
    :try_start_1a
    invoke-static {v14}, Lacyo;->i(Ljava/lang/String;)V
    :try_end_1a
    .catch Ljava/io/IOException; {:try_start_1a .. :try_end_1a} :catch_7
    .catchall {:try_start_1a .. :try_end_1a} :catchall_9

    .line 421
    .line 422
    .line 423
    :cond_14
    :try_start_1b
    iget-object v14, v0, Ladsg;->e:[Ljava/lang/String;
    :try_end_1b
    .catch Ljava/io/IOException; {:try_start_1b .. :try_end_1b} :catch_6
    .catchall {:try_start_1b .. :try_end_1b} :catchall_8

    .line 424
    .line 425
    if-eqz v14, :cond_15

    .line 426
    .line 427
    :try_start_1c
    sget-object v15, Ladse;->a:Ljava/util/Comparator;

    .line 428
    .line 429
    invoke-static {v14, v13, v15}, Ladto;->o([Ljava/lang/String;[Ljava/lang/String;Ljava/util/Comparator;)[Ljava/lang/String;

    .line 430
    .line 431
    .line 432
    move-result-object v13
    :try_end_1c
    .catch Ljava/io/IOException; {:try_start_1c .. :try_end_1c} :catch_7
    .catchall {:try_start_1c .. :try_end_1c} :catchall_9

    .line 433
    :cond_15
    :try_start_1d
    iget-object v14, v0, Ladsg;->f:[Ljava/lang/String;

    .line 434
    .line 435
    if-eqz v14, :cond_16

    .line 436
    .line 437
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getEnabledProtocols()[Ljava/lang/String;

    .line 438
    .line 439
    .line 440
    move-result-object v15

    .line 441
    const-string v12, "getEnabledProtocols(...)"

    .line 442
    .line 443
    invoke-static {v15, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 444
    .line 445
    .line 446
    sget-object v12, Lacvp;->a:Lacvp;

    .line 447
    .line 448
    invoke-static {v15, v14, v12}, Ladto;->o([Ljava/lang/String;[Ljava/lang/String;Ljava/util/Comparator;)[Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object v12

    .line 452
    goto :goto_1

    .line 453
    :cond_16
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getEnabledProtocols()[Ljava/lang/String;

    .line 454
    .line 455
    .line 456
    move-result-object v12

    .line 457
    :goto_1
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getSupportedCipherSuites()[Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object v14

    .line 461
    if-nez v14, :cond_17

    .line 462
    .line 463
    invoke-static {}, Lacyo;->g()V

    .line 464
    .line 465
    .line 466
    :cond_17
    sget-object v15, Ladse;->a:Ljava/util/Comparator;

    .line 467
    .line 468
    sget v17, Ladto;->a:I

    .line 469
    .line 470
    const-string v17, "<this>"

    .line 471
    .line 472
    const-string v10, "TLS_FALLBACK_SCSV"

    .line 473
    .line 474
    if-nez v14, :cond_18

    .line 475
    .line 476
    invoke-static/range {v17 .. v17}, Lacyo;->i(Ljava/lang/String;)V

    .line 477
    .line 478
    .line 479
    :cond_18
    move/from16 v17, v11

    .line 480
    .line 481
    array-length v11, v14

    .line 482
    move-object/from16 v19, v14

    .line 483
    .line 484
    const/4 v14, 0x0

    .line 485
    :goto_2
    if-ge v14, v11, :cond_19

    .line 486
    .line 487
    move/from16 v20, v11

    .line 488
    .line 489
    aget-object v11, v19, v14

    .line 490
    .line 491
    invoke-interface {v15, v11, v10}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 492
    .line 493
    .line 494
    move-result v11

    .line 495
    if-eqz v11, :cond_1a

    .line 496
    .line 497
    add-int/lit8 v14, v14, 0x1

    .line 498
    .line 499
    move/from16 v11, v20

    .line 500
    .line 501
    goto :goto_2

    .line 502
    :cond_19
    const/4 v14, -0x1

    .line 503
    :cond_1a
    if-eqz v17, :cond_1d

    .line 504
    .line 505
    const/4 v10, -0x1

    .line 506
    if-eq v14, v10, :cond_1d

    .line 507
    .line 508
    aget-object v10, v19, v14

    .line 509
    .line 510
    const-string v11, "get(...)"

    .line 511
    .line 512
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 513
    .line 514
    .line 515
    const-string v11, "<this>"

    .line 516
    .line 517
    if-nez v13, :cond_1b

    .line 518
    .line 519
    invoke-static {v11}, Lacyo;->i(Ljava/lang/String;)V

    .line 520
    .line 521
    .line 522
    :cond_1b
    const-string v11, "value"

    .line 523
    .line 524
    if-nez v10, :cond_1c

    .line 525
    .line 526
    invoke-static {v11}, Lacyo;->i(Ljava/lang/String;)V

    .line 527
    .line 528
    .line 529
    :cond_1c
    array-length v11, v13

    .line 530
    const/16 v16, 0x1

    .line 531
    .line 532
    add-int/lit8 v11, v11, 0x1

    .line 533
    .line 534
    invoke-static {v13, v11}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    move-result-object v11

    .line 538
    const-string v13, "copyOf(...)"

    .line 539
    .line 540
    invoke-static {v11, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 541
    .line 542
    .line 543
    move-object v13, v11

    .line 544
    check-cast v13, [Ljava/lang/String;

    .line 545
    .line 546
    invoke-static {v13}, Lacsp;->l([Ljava/lang/Object;)I

    .line 547
    .line 548
    .line 549
    move-result v11

    .line 550
    aput-object v10, v13, v11

    .line 551
    .line 552
    goto :goto_3

    .line 553
    :cond_1d
    const/16 v16, 0x1

    .line 554
    .line 555
    :goto_3
    new-instance v10, Ladsf;

    .line 556
    .line 557
    invoke-direct {v10, v0}, Ladsf;-><init>(Ladsg;)V

    .line 558
    .line 559
    .line 560
    array-length v11, v13

    .line 561
    invoke-static {v13, v11}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 562
    .line 563
    .line 564
    move-result-object v11

    .line 565
    check-cast v11, [Ljava/lang/String;

    .line 566
    .line 567
    invoke-virtual {v10, v11}, Ladsf;->b([Ljava/lang/String;)V

    .line 568
    .line 569
    .line 570
    array-length v11, v12

    .line 571
    invoke-static {v12, v11}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 572
    .line 573
    .line 574
    move-result-object v11

    .line 575
    check-cast v11, [Ljava/lang/String;

    .line 576
    .line 577
    invoke-virtual {v10, v11}, Ladsf;->d([Ljava/lang/String;)V

    .line 578
    .line 579
    .line 580
    invoke-virtual {v10}, Ladsf;->a()Ladsg;

    .line 581
    .line 582
    .line 583
    move-result-object v10

    .line 584
    invoke-virtual {v10}, Ladsg;->b()Ljava/util/List;

    .line 585
    .line 586
    .line 587
    move-result-object v11

    .line 588
    if-eqz v11, :cond_1e

    .line 589
    .line 590
    iget-object v11, v10, Ladsg;->f:[Ljava/lang/String;

    .line 591
    .line 592
    invoke-virtual {v2, v11}, Ljavax/net/ssl/SSLSocket;->setEnabledProtocols([Ljava/lang/String;)V

    .line 593
    .line 594
    .line 595
    :cond_1e
    invoke-virtual {v10}, Ladsg;->a()Ljava/util/List;

    .line 596
    .line 597
    .line 598
    move-result-object v11

    .line 599
    if-eqz v11, :cond_1f

    .line 600
    .line 601
    iget-object v10, v10, Ladsg;->e:[Ljava/lang/String;

    .line 602
    .line 603
    invoke-virtual {v2, v10}, Ljavax/net/ssl/SSLSocket;->setEnabledCipherSuites([Ljava/lang/String;)V
    :try_end_1d
    .catch Ljava/io/IOException; {:try_start_1d .. :try_end_1d} :catch_6
    .catchall {:try_start_1d .. :try_end_1d} :catchall_8

    .line 604
    .line 605
    .line 606
    :cond_1f
    :try_start_1e
    iget-boolean v0, v0, Ladsg;->d:Z

    .line 607
    .line 608
    if-eqz v0, :cond_20

    .line 609
    .line 610
    sget-object v10, Ladxs;->c:Ladxs;

    .line 611
    .line 612
    iget-object v11, v4, Ladrp;->j:Ljava/util/List;

    .line 613
    .line 614
    iget-object v3, v3, Ladtg;->d:Ladzj;

    .line 615
    .line 616
    invoke-virtual {v10, v2, v9, v11, v3}, Ladxs;->g(Ljavax/net/ssl/SSLSocket;Ljava/lang/String;Ljava/util/List;Ladzj;)V

    .line 617
    .line 618
    .line 619
    :cond_20
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->startHandshake()V

    .line 620
    .line 621
    .line 622
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getSession()Ljavax/net/ssl/SSLSession;

    .line 623
    .line 624
    .line 625
    move-result-object v3

    .line 626
    if-nez v3, :cond_21

    .line 627
    .line 628
    invoke-static {}, Lacyo;->g()V

    .line 629
    .line 630
    .line 631
    :cond_21
    invoke-static {v3}, Laegz;->p(Ljavax/net/ssl/SSLSession;)Ladsp;

    .line 632
    .line 633
    .line 634
    move-result-object v10

    .line 635
    iget-object v11, v4, Ladrp;->d:Ljavax/net/ssl/HostnameVerifier;

    .line 636
    .line 637
    if-nez v11, :cond_22

    .line 638
    .line 639
    invoke-static {}, Lacyo;->g()V

    .line 640
    .line 641
    .line 642
    :cond_22
    invoke-interface {v11, v9, v3}, Ljavax/net/ssl/HostnameVerifier;->verify(Ljava/lang/String;Ljavax/net/ssl/SSLSession;)Z

    .line 643
    .line 644
    .line 645
    move-result v3

    .line 646
    const/4 v11, 0x2

    .line 647
    if-nez v3, :cond_27

    .line 648
    .line 649
    invoke-virtual {v10}, Ladsp;->a()Ljava/util/List;

    .line 650
    .line 651
    .line 652
    move-result-object v0

    .line 653
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 654
    .line 655
    .line 656
    move-result v3

    .line 657
    if-nez v3, :cond_26

    .line 658
    .line 659
    const/4 v3, 0x0

    .line 660
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 661
    .line 662
    .line 663
    move-result-object v0

    .line 664
    const-string v3, "null cannot be cast to non-null type java.security.cert.X509Certificate"

    .line 665
    .line 666
    if-nez v0, :cond_23

    .line 667
    .line 668
    invoke-static {v3}, Lacyo;->h(Ljava/lang/String;)V

    .line 669
    .line 670
    .line 671
    :cond_23
    check-cast v0, Ljava/security/cert/X509Certificate;

    .line 672
    .line 673
    new-instance v3, Ljavax/net/ssl/SSLPeerUnverifiedException;

    .line 674
    .line 675
    sget-object v4, Ladsc;->a:Ladsc;

    .line 676
    .line 677
    const-string v4, "certificate"

    .line 678
    .line 679
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 680
    .line 681
    .line 682
    instance-of v4, v0, Ljava/security/cert/X509Certificate;

    .line 683
    .line 684
    if-eqz v4, :cond_25

    .line 685
    .line 686
    const-string v4, "<this>"

    .line 687
    .line 688
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 689
    .line 690
    .line 691
    sget-object v4, Ladzj;->a:Ladzj;

    .line 692
    .line 693
    invoke-virtual {v0}, Ljava/security/cert/X509Certificate;->getPublicKey()Ljava/security/PublicKey;

    .line 694
    .line 695
    .line 696
    move-result-object v4

    .line 697
    invoke-interface {v4}, Ljava/security/PublicKey;->getEncoded()[B

    .line 698
    .line 699
    .line 700
    move-result-object v4

    .line 701
    const-string v7, "getEncoded(...)"

    .line 702
    .line 703
    invoke-static {v4, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 704
    .line 705
    .line 706
    invoke-static {v4}, Ladzx;->h([B)Ladzj;

    .line 707
    .line 708
    .line 709
    move-result-object v4

    .line 710
    const-string v7, "SHA-256"

    .line 711
    .line 712
    invoke-virtual {v4, v7}, Ladzj;->j(Ljava/lang/String;)Ladzj;

    .line 713
    .line 714
    .line 715
    move-result-object v4

    .line 716
    invoke-virtual {v4}, Ladzj;->q()Ljava/lang/String;

    .line 717
    .line 718
    .line 719
    move-result-object v4

    .line 720
    const-string v7, "sha256/"

    .line 721
    .line 722
    invoke-virtual {v7, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 723
    .line 724
    .line 725
    move-result-object v4

    .line 726
    invoke-virtual {v0}, Ljava/security/cert/X509Certificate;->getSubjectDN()Ljava/security/Principal;

    .line 727
    .line 728
    .line 729
    move-result-object v7

    .line 730
    invoke-interface {v7}, Ljava/security/Principal;->getName()Ljava/lang/String;

    .line 731
    .line 732
    .line 733
    move-result-object v7

    .line 734
    const-string v10, "certificate"

    .line 735
    .line 736
    if-nez v0, :cond_24

    .line 737
    .line 738
    invoke-static {v10}, Lacyo;->i(Ljava/lang/String;)V

    .line 739
    .line 740
    .line 741
    :cond_24
    const/4 v10, 0x7

    .line 742
    invoke-static {v0, v10}, Ladyk;->a(Ljava/security/cert/X509Certificate;I)Ljava/util/List;

    .line 743
    .line 744
    .line 745
    move-result-object v10

    .line 746
    invoke-static {v0, v11}, Ladyk;->a(Ljava/security/cert/X509Certificate;I)Ljava/util/List;

    .line 747
    .line 748
    .line 749
    move-result-object v0

    .line 750
    invoke-static {v10, v0}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 751
    .line 752
    .line 753
    move-result-object v0

    .line 754
    new-instance v10, Ljava/lang/StringBuilder;

    .line 755
    .line 756
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    .line 757
    .line 758
    .line 759
    const-string v11, "\n            |Hostname "

    .line 760
    .line 761
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 762
    .line 763
    .line 764
    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 765
    .line 766
    .line 767
    const-string v9, " not verified:\n            |    certificate: "

    .line 768
    .line 769
    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 770
    .line 771
    .line 772
    invoke-virtual {v10, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 773
    .line 774
    .line 775
    const-string v4, "\n            |    DN: "

    .line 776
    .line 777
    invoke-virtual {v10, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 778
    .line 779
    .line 780
    invoke-virtual {v10, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 781
    .line 782
    .line 783
    const-string v4, "\n            |    subjectAltNames: "

    .line 784
    .line 785
    invoke-virtual {v10, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 786
    .line 787
    .line 788
    invoke-virtual {v10, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 789
    .line 790
    .line 791
    const-string v0, "\n            "

    .line 792
    .line 793
    invoke-virtual {v10, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 794
    .line 795
    .line 796
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 797
    .line 798
    .line 799
    move-result-object v0

    .line 800
    invoke-static {v0}, Lacyo;->R(Ljava/lang/String;)Ljava/lang/String;

    .line 801
    .line 802
    .line 803
    move-result-object v0

    .line 804
    invoke-direct {v3, v0}, Ljavax/net/ssl/SSLPeerUnverifiedException;-><init>(Ljava/lang/String;)V

    .line 805
    .line 806
    .line 807
    throw v3

    .line 808
    :cond_25
    const-string v0, "Certificate pinning requires X509 certificates"

    .line 809
    .line 810
    new-instance v3, Ljava/lang/IllegalArgumentException;

    .line 811
    .line 812
    invoke-direct {v3, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 813
    .line 814
    .line 815
    throw v3

    .line 816
    :cond_26
    new-instance v0, Ljavax/net/ssl/SSLPeerUnverifiedException;

    .line 817
    .line 818
    const-string v3, "Hostname "

    .line 819
    .line 820
    const-string v4, " not verified (no certificates)"

    .line 821
    .line 822
    invoke-static {v9, v3, v4}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 823
    .line 824
    .line 825
    move-result-object v3

    .line 826
    invoke-direct {v0, v3}, Ljavax/net/ssl/SSLPeerUnverifiedException;-><init>(Ljava/lang/String;)V

    .line 827
    .line 828
    .line 829
    throw v0

    .line 830
    :cond_27
    iget-object v3, v4, Ladrp;->e:Ladsc;

    .line 831
    .line 832
    if-nez v3, :cond_28

    .line 833
    .line 834
    invoke-static {}, Lacyo;->g()V

    .line 835
    .line 836
    .line 837
    :cond_28
    new-instance v9, Ladsp;

    .line 838
    .line 839
    iget-object v12, v10, Ladsp;->a:Ladth;

    .line 840
    .line 841
    iget-object v13, v10, Ladsp;->b:Ladse;

    .line 842
    .line 843
    iget-object v14, v10, Ladsp;->c:Ljava/util/List;

    .line 844
    .line 845
    new-instance v15, Lcyh;

    .line 846
    .line 847
    invoke-direct {v15, v3, v10, v4, v11}, Lcyh;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 848
    .line 849
    .line 850
    invoke-direct {v9, v12, v13, v14, v15}, Ladsp;-><init>(Ladth;Ladse;Ljava/util/List;Lacxh;)V

    .line 851
    .line 852
    .line 853
    iput-object v9, v1, Laduj;->s:Ladsp;

    .line 854
    .line 855
    invoke-virtual {v3}, Ladsc;->b()V

    .line 856
    .line 857
    .line 858
    if-eqz v0, :cond_29

    .line 859
    .line 860
    sget-object v0, Ladxs;->c:Ladxs;

    .line 861
    .line 862
    invoke-virtual {v0, v2}, Ladxs;->a(Ljavax/net/ssl/SSLSocket;)Ljava/lang/String;

    .line 863
    .line 864
    .line 865
    move-result-object v0

    .line 866
    goto :goto_4

    .line 867
    :cond_29
    const/4 v0, 0x0

    .line 868
    :goto_4
    iput-object v2, v1, Laduj;->c:Ljava/net/Socket;

    .line 869
    .line 870
    const-string v3, "<this>"

    .line 871
    .line 872
    if-nez v2, :cond_2a

    .line 873
    .line 874
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 875
    .line 876
    .line 877
    :cond_2a
    const-string v3, "<this>"

    .line 878
    .line 879
    if-nez v2, :cond_2b

    .line 880
    .line 881
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 882
    .line 883
    .line 884
    :cond_2b
    new-instance v3, Laeax;

    .line 885
    .line 886
    invoke-direct {v3, v2}, Laeax;-><init>(Ljava/net/Socket;)V

    .line 887
    .line 888
    .line 889
    new-instance v4, Ladug;

    .line 890
    .line 891
    invoke-direct {v4, v3}, Ladug;-><init>(Laean;)V

    .line 892
    .line 893
    .line 894
    iput-object v4, v1, Laduj;->v:Ladug;

    .line 895
    .line 896
    if-eqz v0, :cond_2c

    .line 897
    .line 898
    sget-object v3, Ladsx;->a:Ladsx;

    .line 899
    .line 900
    iget-object v4, v3, Ladsx;->h:Ljava/lang/String;

    .line 901
    .line 902
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 903
    .line 904
    .line 905
    move-result v4

    .line 906
    if-nez v4, :cond_2d

    .line 907
    .line 908
    sget-object v3, Ladsx;->b:Ladsx;

    .line 909
    .line 910
    iget-object v4, v3, Ladsx;->h:Ljava/lang/String;

    .line 911
    .line 912
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 913
    .line 914
    .line 915
    move-result v4

    .line 916
    if-nez v4, :cond_2d

    .line 917
    .line 918
    sget-object v3, Ladsx;->e:Ladsx;

    .line 919
    .line 920
    iget-object v4, v3, Ladsx;->h:Ljava/lang/String;

    .line 921
    .line 922
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 923
    .line 924
    .line 925
    move-result v4

    .line 926
    if-nez v4, :cond_2d

    .line 927
    .line 928
    sget-object v3, Ladsx;->d:Ladsx;

    .line 929
    .line 930
    iget-object v4, v3, Ladsx;->h:Ljava/lang/String;

    .line 931
    .line 932
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 933
    .line 934
    .line 935
    move-result v4

    .line 936
    if-nez v4, :cond_2d

    .line 937
    .line 938
    sget-object v3, Ladsx;->c:Ladsx;

    .line 939
    .line 940
    iget-object v4, v3, Ladsx;->h:Ljava/lang/String;

    .line 941
    .line 942
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 943
    .line 944
    .line 945
    move-result v4

    .line 946
    if-nez v4, :cond_2d

    .line 947
    .line 948
    sget-object v3, Ladsx;->f:Ladsx;

    .line 949
    .line 950
    iget-object v4, v3, Ladsx;->h:Ljava/lang/String;

    .line 951
    .line 952
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 953
    .line 954
    .line 955
    move-result v4

    .line 956
    if-nez v4, :cond_2d

    .line 957
    .line 958
    sget-object v3, Ladsx;->g:Ladsx;

    .line 959
    .line 960
    iget-object v4, v3, Ladsx;->h:Ljava/lang/String;

    .line 961
    .line 962
    const/4 v9, 0x0

    .line 963
    invoke-static {v0, v4, v9}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 964
    .line 965
    .line 966
    move-result v4

    .line 967
    if-nez v4, :cond_2d

    .line 968
    .line 969
    new-instance v3, Ljava/io/IOException;

    .line 970
    .line 971
    const-string v4, "Unexpected protocol: "

    .line 972
    .line 973
    invoke-virtual {v4, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 974
    .line 975
    .line 976
    move-result-object v0

    .line 977
    invoke-direct {v3, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 978
    .line 979
    .line 980
    throw v3

    .line 981
    :cond_2c
    sget-object v3, Ladsx;->b:Ladsx;

    .line 982
    .line 983
    :cond_2d
    iput-object v3, v1, Laduj;->t:Ladsx;
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_0

    .line 984
    .line 985
    :try_start_1f
    sget-object v0, Ladxs;->c:Ladxs;

    .line 986
    .line 987
    const-string v0, "sslSocket"

    .line 988
    .line 989
    if-nez v2, :cond_2e

    .line 990
    .line 991
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V
    :try_end_1f
    .catch Ljavax/net/ssl/SSLException; {:try_start_1f .. :try_end_1f} :catch_0
    .catch Ljava/io/IOException; {:try_start_1f .. :try_end_1f} :catch_6
    .catchall {:try_start_1f .. :try_end_1f} :catchall_8

    .line 992
    .line 993
    .line 994
    :cond_2e
    :try_start_20
    iget-object v0, v7, Laduv;->c:Ladso;
    :try_end_20
    .catch Ljava/io/IOException; {:try_start_20 .. :try_end_20} :catch_6
    .catchall {:try_start_20 .. :try_end_20} :catchall_8

    .line 995
    .line 996
    goto/16 :goto_7

    .line 997
    .line 998
    :catchall_0
    move-exception v0

    .line 999
    :try_start_21
    sget-object v3, Ladxs;->c:Ladxs;

    .line 1000
    .line 1001
    const-string v3, "sslSocket"

    .line 1002
    .line 1003
    if-nez v2, :cond_2f

    .line 1004
    .line 1005
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 1006
    .line 1007
    .line 1008
    :cond_2f
    invoke-static {v2}, Ladtq;->i(Ljava/net/Socket;)V

    .line 1009
    .line 1010
    .line 1011
    throw v0
    :try_end_21
    .catch Ljavax/net/ssl/SSLException; {:try_start_21 .. :try_end_21} :catch_0
    .catch Ljava/io/IOException; {:try_start_21 .. :try_end_21} :catch_6
    .catchall {:try_start_21 .. :try_end_21} :catchall_8

    .line 1012
    :catch_0
    move-exception v0

    .line 1013
    :try_start_22
    const-string v3, "connectionSpecs"

    .line 1014
    .line 1015
    if-nez v5, :cond_30

    .line 1016
    .line 1017
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 1018
    .line 1019
    .line 1020
    :cond_30
    const-string v3, "sslSocket"

    .line 1021
    .line 1022
    if-nez v2, :cond_31

    .line 1023
    .line 1024
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 1025
    .line 1026
    .line 1027
    :cond_31
    iget-object v3, v8, Laduj;->p:Ladvk;

    .line 1028
    .line 1029
    if-nez v3, :cond_36

    .line 1030
    .line 1031
    sget-object v3, Ladxs;->c:Ladxs;

    .line 1032
    .line 1033
    invoke-virtual {v3, v0}, Ladxs;->d(Ljavax/net/ssl/SSLException;)Ladvk;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v3

    .line 1037
    if-eqz v3, :cond_34

    .line 1038
    .line 1039
    iget-object v4, v8, Laduj;->a:Ladtg;

    .line 1040
    .line 1041
    iget-object v5, v4, Ladtg;->a:Ladrp;

    .line 1042
    .line 1043
    iget-object v7, v5, Ladrp;->d:Ljavax/net/ssl/HostnameVerifier;

    .line 1044
    .line 1045
    if-nez v7, :cond_32

    .line 1046
    .line 1047
    invoke-static {}, Lacyo;->g()V

    .line 1048
    .line 1049
    .line 1050
    :cond_32
    iget-object v9, v3, Ladvk;->b:Ljava/lang/String;

    .line 1051
    .line 1052
    invoke-virtual {v2}, Ljavax/net/ssl/SSLSocket;->getSession()Ljavax/net/ssl/SSLSession;

    .line 1053
    .line 1054
    .line 1055
    move-result-object v2

    .line 1056
    invoke-interface {v7, v9, v2}, Ljavax/net/ssl/HostnameVerifier;->verify(Ljava/lang/String;Ljavax/net/ssl/SSLSession;)Z

    .line 1057
    .line 1058
    .line 1059
    move-result v2

    .line 1060
    if-nez v2, :cond_33

    .line 1061
    .line 1062
    new-instance v2, Ladvl;

    .line 1063
    .line 1064
    const-string v3, "public_name \'"

    .line 1065
    .line 1066
    const-string v4, "\' not verified"

    .line 1067
    .line 1068
    invoke-static {v9, v3, v4}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1069
    .line 1070
    .line 1071
    move-result-object v3

    .line 1072
    invoke-direct {v2, v3, v0}, Ladvl;-><init>(Ljava/lang/String;Ljavax/net/ssl/SSLException;)V

    .line 1073
    .line 1074
    .line 1075
    throw v2

    .line 1076
    :cond_33
    new-instance v2, Ladtg;

    .line 1077
    .line 1078
    iget-object v7, v4, Ladtg;->b:Ljava/net/Proxy;

    .line 1079
    .line 1080
    iget-object v4, v4, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 1081
    .line 1082
    iget-object v9, v3, Ladvk;->c:Ladzj;

    .line 1083
    .line 1084
    invoke-direct {v2, v5, v7, v4, v9}, Ladtg;-><init>(Ladrp;Ljava/net/Proxy;Ljava/net/InetSocketAddress;Ladzj;)V

    .line 1085
    .line 1086
    .line 1087
    const/16 v20, 0x0

    .line 1088
    .line 1089
    const/16 v22, 0x1e

    .line 1090
    .line 1091
    const/16 v19, 0x0

    .line 1092
    .line 1093
    move-object/from16 v18, v2

    .line 1094
    .line 1095
    move-object/from16 v21, v3

    .line 1096
    .line 1097
    move-object/from16 v17, v8

    .line 1098
    .line 1099
    invoke-static/range {v17 .. v22}, Laduj;->j(Laduj;Ladtg;IZLadvk;I)Laduj;

    .line 1100
    .line 1101
    .line 1102
    move-result-object v2

    .line 1103
    goto :goto_5

    .line 1104
    :cond_34
    iget-boolean v3, v8, Laduj;->j:Z

    .line 1105
    .line 1106
    if-eqz v3, :cond_36

    .line 1107
    .line 1108
    instance-of v3, v0, Ljavax/net/ssl/SSLHandshakeException;

    .line 1109
    .line 1110
    if-eqz v3, :cond_35

    .line 1111
    .line 1112
    invoke-virtual {v0}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 1113
    .line 1114
    .line 1115
    move-result-object v3

    .line 1116
    instance-of v3, v3, Ljava/security/cert/CertificateException;

    .line 1117
    .line 1118
    if-nez v3, :cond_36

    .line 1119
    .line 1120
    :cond_35
    instance-of v3, v0, Ljavax/net/ssl/SSLPeerUnverifiedException;

    .line 1121
    .line 1122
    if-nez v3, :cond_36

    .line 1123
    .line 1124
    invoke-direct {v8, v5, v2}, Laduj;->k(Ljava/util/List;Ljavax/net/ssl/SSLSocket;)Laduj;

    .line 1125
    .line 1126
    .line 1127
    move-result-object v2
    :try_end_22
    .catch Ljava/io/IOException; {:try_start_22 .. :try_end_22} :catch_6
    .catchall {:try_start_22 .. :try_end_22} :catchall_8

    .line 1128
    :goto_5
    move-object v13, v2

    .line 1129
    goto :goto_6

    .line 1130
    :cond_36
    const/4 v13, 0x0

    .line 1131
    :goto_6
    :try_start_23
    throw v0
    :try_end_23
    .catch Ljava/io/IOException; {:try_start_23 .. :try_end_23} :catch_1
    .catchall {:try_start_23 .. :try_end_23} :catchall_8

    .line 1132
    :catch_1
    move-exception v0

    .line 1133
    const/4 v12, 0x0

    .line 1134
    goto/16 :goto_12

    .line 1135
    .line 1136
    :cond_37
    :try_start_24
    new-instance v0, Ljava/io/IOException;

    .line 1137
    .line 1138
    const-string v2, "TLS tunnel buffered too many bytes!"

    .line 1139
    .line 1140
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1141
    .line 1142
    .line 1143
    throw v0

    .line 1144
    :cond_38
    const/16 v16, 0x1

    .line 1145
    .line 1146
    iput-object v6, v1, Laduj;->c:Ljava/net/Socket;

    .line 1147
    .line 1148
    iget-object v0, v1, Laduj;->a:Ladtg;

    .line 1149
    .line 1150
    iget-object v0, v0, Ladtg;->a:Ladrp;

    .line 1151
    .line 1152
    iget-object v0, v0, Ladrp;->j:Ljava/util/List;

    .line 1153
    .line 1154
    sget-object v2, Ladsx;->e:Ladsx;

    .line 1155
    .line 1156
    invoke-interface {v0, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1157
    .line 1158
    .line 1159
    move-result v0

    .line 1160
    if-nez v0, :cond_39

    .line 1161
    .line 1162
    sget-object v2, Ladsx;->b:Ladsx;

    .line 1163
    .line 1164
    :cond_39
    iput-object v2, v1, Laduj;->t:Ladsx;

    .line 1165
    .line 1166
    :goto_7
    new-instance v3, Laduw;

    .line 1167
    .line 1168
    iget-object v4, v1, Laduj;->d:Laduf;

    .line 1169
    .line 1170
    iget-object v0, v1, Laduj;->e:Laduy;

    .line 1171
    .line 1172
    iget-object v5, v1, Laduj;->a:Ladtg;

    .line 1173
    .line 1174
    iget-object v7, v1, Laduj;->c:Ljava/net/Socket;

    .line 1175
    .line 1176
    if-nez v7, :cond_3a

    .line 1177
    .line 1178
    invoke-static {}, Lacyo;->g()V

    .line 1179
    .line 1180
    .line 1181
    :cond_3a
    iget-object v8, v1, Laduj;->s:Ladsp;

    .line 1182
    .line 1183
    iget-object v9, v1, Laduj;->t:Ladsx;

    .line 1184
    .line 1185
    if-nez v9, :cond_3b

    .line 1186
    .line 1187
    invoke-static {}, Lacyo;->g()V

    .line 1188
    .line 1189
    .line 1190
    :cond_3b
    iget-object v2, v1, Laduj;->v:Ladug;

    .line 1191
    .line 1192
    if-nez v2, :cond_3c

    .line 1193
    .line 1194
    const-string v2, "socket"

    .line 1195
    .line 1196
    invoke-static {v2}, Lacyo;->j(Ljava/lang/String;)V

    .line 1197
    .line 1198
    .line 1199
    const/4 v10, 0x0

    .line 1200
    goto :goto_8

    .line 1201
    :cond_3c
    move-object v10, v2

    .line 1202
    :goto_8
    iget-object v0, v0, Laduy;->b:Ljava/lang/Object;

    .line 1203
    .line 1204
    move-object v11, v0

    .line 1205
    check-cast v11, Laduk;

    .line 1206
    .line 1207
    invoke-direct/range {v3 .. v11}, Laduw;-><init>(Laduf;Ladtg;Ljava/net/Socket;Ljava/net/Socket;Ladsp;Ladsx;Ladug;Laduk;)V

    .line 1208
    .line 1209
    .line 1210
    iput-object v3, v1, Laduj;->u:Laduw;

    .line 1211
    .line 1212
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 1213
    .line 1214
    .line 1215
    move-result-wide v7

    .line 1216
    iput-wide v7, v3, Laduw;->n:J

    .line 1217
    .line 1218
    iget-object v0, v3, Laduw;->e:Ladsx;

    .line 1219
    .line 1220
    sget-object v2, Ladsx;->d:Ladsx;

    .line 1221
    .line 1222
    if-eq v0, v2, :cond_3d

    .line 1223
    .line 1224
    sget-object v2, Ladsx;->e:Ladsx;

    .line 1225
    .line 1226
    if-eq v0, v2, :cond_3d

    .line 1227
    .line 1228
    const/4 v9, 0x0

    .line 1229
    goto/16 :goto_b

    .line 1230
    .line 1231
    :cond_3d
    iget-object v0, v3, Laduw;->c:Ljava/net/Socket;
    :try_end_24
    .catch Ljava/io/IOException; {:try_start_24 .. :try_end_24} :catch_6
    .catchall {:try_start_24 .. :try_end_24} :catchall_8

    .line 1232
    .line 1233
    const/4 v9, 0x0

    .line 1234
    :try_start_25
    invoke-virtual {v0, v9}, Ljava/net/Socket;->setSoTimeout(I)V
    :try_end_25
    .catch Ljava/io/IOException; {:try_start_25 .. :try_end_25} :catch_5
    .catchall {:try_start_25 .. :try_end_25} :catchall_7

    .line 1235
    .line 1236
    .line 1237
    :try_start_26
    sget-object v0, Ladwi;->a:Ladwi;

    .line 1238
    .line 1239
    new-instance v2, Ladwr;

    .line 1240
    .line 1241
    iget-object v4, v3, Laduw;->a:Laduf;

    .line 1242
    .line 1243
    invoke-direct {v2, v4}, Ladwr;-><init>(Laduf;)V

    .line 1244
    .line 1245
    .line 1246
    iget-object v4, v3, Laduw;->o:Ladug;

    .line 1247
    .line 1248
    iget-object v7, v3, Laduw;->b:Ladtg;

    .line 1249
    .line 1250
    iget-object v7, v7, Ladtg;->a:Ladrp;

    .line 1251
    .line 1252
    iget-object v7, v7, Ladrp;->i:Ladss;

    .line 1253
    .line 1254
    iget-object v7, v7, Ladss;->b:Ljava/lang/String;

    .line 1255
    .line 1256
    const-string v8, "socket"

    .line 1257
    .line 1258
    if-nez v4, :cond_3e

    .line 1259
    .line 1260
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V

    .line 1261
    .line 1262
    .line 1263
    :cond_3e
    const-string v8, "<set-?>"

    .line 1264
    .line 1265
    if-nez v4, :cond_3f

    .line 1266
    .line 1267
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V

    .line 1268
    .line 1269
    .line 1270
    :cond_3f
    iput-object v4, v2, Ladwr;->e:Ladug;

    .line 1271
    .line 1272
    sget-object v4, Ladtq;->b:Ljava/lang/String;

    .line 1273
    .line 1274
    const/16 v8, 0x20

    .line 1275
    .line 1276
    invoke-static {v7, v8, v4}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 1277
    .line 1278
    .line 1279
    move-result-object v4

    .line 1280
    iput-object v4, v2, Ladwr;->b:Ljava/lang/String;

    .line 1281
    .line 1282
    iput-object v3, v2, Ladwr;->c:Ladwt;

    .line 1283
    .line 1284
    iput-object v0, v2, Ladwr;->f:Ladwi;

    .line 1285
    .line 1286
    new-instance v0, Ladwx;

    .line 1287
    .line 1288
    invoke-direct {v0, v2}, Ladwx;-><init>(Ladwr;)V

    .line 1289
    .line 1290
    .line 1291
    iput-object v0, v3, Laduw;->g:Ladwx;

    .line 1292
    .line 1293
    sget-object v2, Ladwx;->a:Ladxk;

    .line 1294
    .line 1295
    invoke-virtual {v2}, Ladxk;->d()I

    .line 1296
    .line 1297
    .line 1298
    move-result v2

    .line 1299
    iput v2, v3, Laduw;->l:I

    .line 1300
    .line 1301
    iget-object v2, v0, Ladwx;->u:Ladxf;

    .line 1302
    .line 1303
    monitor-enter v2
    :try_end_26
    .catch Ljava/io/IOException; {:try_start_26 .. :try_end_26} :catch_6
    .catchall {:try_start_26 .. :try_end_26} :catchall_8

    .line 1304
    :try_start_27
    iget-boolean v3, v2, Ladxf;->e:Z

    .line 1305
    .line 1306
    if-nez v3, :cond_49

    .line 1307
    .line 1308
    sget-object v3, Ladxf;->a:Ljava/util/logging/Logger;

    .line 1309
    .line 1310
    sget-object v4, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 1311
    .line 1312
    invoke-virtual {v3, v4}, Ljava/util/logging/Logger;->isLoggable(Ljava/util/logging/Level;)Z

    .line 1313
    .line 1314
    .line 1315
    move-result v4

    .line 1316
    if-eqz v4, :cond_40

    .line 1317
    .line 1318
    sget-object v4, Ladwn;->a:Ladzj;

    .line 1319
    .line 1320
    invoke-virtual {v4}, Ladzj;->g()Ljava/lang/String;

    .line 1321
    .line 1322
    .line 1323
    move-result-object v4

    .line 1324
    new-instance v7, Ljava/lang/StringBuilder;

    .line 1325
    .line 1326
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 1327
    .line 1328
    .line 1329
    const-string v8, ">> CONNECTION "

    .line 1330
    .line 1331
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1332
    .line 1333
    .line 1334
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1335
    .line 1336
    .line 1337
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1338
    .line 1339
    .line 1340
    move-result-object v4

    .line 1341
    const/4 v9, 0x0

    .line 1342
    new-array v7, v9, [Ljava/lang/Object;

    .line 1343
    .line 1344
    invoke-static {v4, v7}, Ladtq;->d(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1345
    .line 1346
    .line 1347
    move-result-object v4

    .line 1348
    invoke-virtual {v3, v4}, Ljava/util/logging/Logger;->fine(Ljava/lang/String;)V

    .line 1349
    .line 1350
    .line 1351
    :cond_40
    iget-object v3, v2, Ladxf;->b:Ladzh;

    .line 1352
    .line 1353
    sget-object v4, Ladwn;->a:Ladzj;

    .line 1354
    .line 1355
    if-nez v4, :cond_41

    .line 1356
    .line 1357
    const-string v7, "byteString"

    .line 1358
    .line 1359
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 1360
    .line 1361
    .line 1362
    :cond_41
    move-object v7, v3

    .line 1363
    check-cast v7, Laeag;

    .line 1364
    .line 1365
    iget-boolean v7, v7, Laeag;->c:Z

    .line 1366
    .line 1367
    if-nez v7, :cond_48

    .line 1368
    .line 1369
    move-object v7, v3

    .line 1370
    check-cast v7, Laeag;

    .line 1371
    .line 1372
    iget-object v7, v7, Laeag;->b:Ladzg;

    .line 1373
    .line 1374
    invoke-virtual {v7, v4}, Ladzg;->J(Ladzj;)V

    .line 1375
    .line 1376
    .line 1377
    move-object v4, v3

    .line 1378
    check-cast v4, Laeag;

    .line 1379
    .line 1380
    invoke-virtual {v4}, Laeag;->U()V

    .line 1381
    .line 1382
    .line 1383
    invoke-interface {v3}, Ladzh;->flush()V
    :try_end_27
    .catchall {:try_start_27 .. :try_end_27} :catchall_6

    .line 1384
    .line 1385
    .line 1386
    :try_start_28
    monitor-exit v2

    .line 1387
    iget-object v4, v0, Ladwx;->q:Ladxk;

    .line 1388
    .line 1389
    monitor-enter v2
    :try_end_28
    .catch Ljava/io/IOException; {:try_start_28 .. :try_end_28} :catch_6
    .catchall {:try_start_28 .. :try_end_28} :catchall_8

    .line 1390
    :try_start_29
    iget-boolean v7, v2, Ladxf;->e:Z

    .line 1391
    .line 1392
    if-nez v7, :cond_47

    .line 1393
    .line 1394
    iget v7, v4, Ladxk;->a:I

    .line 1395
    .line 1396
    invoke-static {v7}, Ljava/lang/Integer;->bitCount(I)I

    .line 1397
    .line 1398
    .line 1399
    move-result v7
    :try_end_29
    .catchall {:try_start_29 .. :try_end_29} :catchall_4

    .line 1400
    mul-int/lit8 v7, v7, 0x6

    .line 1401
    .line 1402
    const/4 v8, 0x4

    .line 1403
    const/4 v9, 0x0

    .line 1404
    :try_start_2a
    invoke-virtual {v2, v9, v7, v8, v9}, Ladxf;->c(IIII)V
    :try_end_2a
    .catchall {:try_start_2a .. :try_end_2a} :catchall_2

    .line 1405
    .line 1406
    .line 1407
    const/4 v7, 0x0

    .line 1408
    :goto_9
    const/16 v8, 0xa

    .line 1409
    .line 1410
    if-ge v7, v8, :cond_43

    .line 1411
    .line 1412
    :try_start_2b
    invoke-virtual {v4, v7}, Ladxk;->f(I)Z

    .line 1413
    .line 1414
    .line 1415
    move-result v8

    .line 1416
    if-eqz v8, :cond_42

    .line 1417
    .line 1418
    invoke-interface {v3, v7}, Ladzh;->Q(I)V

    .line 1419
    .line 1420
    .line 1421
    invoke-virtual {v4, v7}, Ladxk;->a(I)I

    .line 1422
    .line 1423
    .line 1424
    move-result v8

    .line 1425
    invoke-interface {v3, v8}, Ladzh;->P(I)V

    .line 1426
    .line 1427
    .line 1428
    :cond_42
    add-int/lit8 v7, v7, 0x1

    .line 1429
    .line 1430
    goto :goto_9

    .line 1431
    :cond_43
    invoke-interface {v3}, Ladzh;->flush()V
    :try_end_2b
    .catchall {:try_start_2b .. :try_end_2b} :catchall_4

    .line 1432
    .line 1433
    .line 1434
    :try_start_2c
    monitor-exit v2

    .line 1435
    invoke-virtual {v4}, Ladxk;->c()I

    .line 1436
    .line 1437
    .line 1438
    move-result v3
    :try_end_2c
    .catch Ljava/io/IOException; {:try_start_2c .. :try_end_2c} :catch_6
    .catchall {:try_start_2c .. :try_end_2c} :catchall_8

    .line 1439
    const v4, 0xffff

    .line 1440
    .line 1441
    .line 1442
    if-eq v3, v4, :cond_44

    .line 1443
    .line 1444
    const v4, -0xffff

    .line 1445
    .line 1446
    .line 1447
    add-int/2addr v3, v4

    .line 1448
    int-to-long v3, v3

    .line 1449
    const/4 v9, 0x0

    .line 1450
    :try_start_2d
    invoke-virtual {v2, v9, v3, v4}, Ladxf;->e(IJ)V

    .line 1451
    .line 1452
    .line 1453
    goto :goto_a

    .line 1454
    :cond_44
    const/4 v9, 0x0

    .line 1455
    :goto_a
    iget-object v2, v0, Ladwx;->h:Laduf;

    .line 1456
    .line 1457
    invoke-virtual {v2}, Laduf;->b()Ladue;

    .line 1458
    .line 1459
    .line 1460
    move-result-object v2

    .line 1461
    iget-object v3, v0, Ladwx;->d:Ljava/lang/String;

    .line 1462
    .line 1463
    iget-object v0, v0, Ladwx;->v:Ladww;

    .line 1464
    .line 1465
    invoke-virtual {v2, v3, v0}, Ladue;->e(Ljava/lang/String;Lacxh;)V

    .line 1466
    .line 1467
    .line 1468
    :goto_b
    iget-object v0, v1, Laduj;->k:Laduv;

    .line 1469
    .line 1470
    iget-object v2, v0, Laduv;->c:Ladso;

    .line 1471
    .line 1472
    iget-object v2, v5, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 1473
    .line 1474
    iget-object v3, v5, Ladtg;->b:Ljava/net/Proxy;

    .line 1475
    .line 1476
    if-nez v2, :cond_45

    .line 1477
    .line 1478
    const-string v2, "inetSocketAddress"

    .line 1479
    .line 1480
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 1481
    .line 1482
    .line 1483
    :cond_45
    if-nez v3, :cond_46

    .line 1484
    .line 1485
    const-string v2, "proxy"

    .line 1486
    .line 1487
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V
    :try_end_2d
    .catch Ljava/io/IOException; {:try_start_2d .. :try_end_2d} :catch_5
    .catchall {:try_start_2d .. :try_end_2d} :catchall_7

    .line 1488
    .line 1489
    .line 1490
    :cond_46
    :try_start_2e
    new-instance v2, Ladvb;
    :try_end_2e
    .catch Ljava/io/IOException; {:try_start_2e .. :try_end_2e} :catch_3
    .catchall {:try_start_2e .. :try_end_2e} :catchall_1

    .line 1491
    .line 1492
    const/4 v8, 0x0

    .line 1493
    :try_start_2f
    invoke-direct {v2, v1, v8, v8}, Ladvb;-><init>(Ladvc;Ladvc;Ljava/lang/Throwable;)V
    :try_end_2f
    .catch Ljava/io/IOException; {:try_start_2f .. :try_end_2f} :catch_2
    .catchall {:try_start_2f .. :try_end_2f} :catchall_1

    .line 1494
    .line 1495
    .line 1496
    iget-object v0, v0, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 1497
    .line 1498
    invoke-interface {v0, v1}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 1499
    .line 1500
    .line 1501
    return-object v2

    .line 1502
    :catch_2
    move-exception v0

    .line 1503
    goto :goto_c

    .line 1504
    :catchall_1
    move-exception v0

    .line 1505
    move/from16 v12, v16

    .line 1506
    .line 1507
    goto/16 :goto_14

    .line 1508
    .line 1509
    :catch_3
    move-exception v0

    .line 1510
    const/4 v8, 0x0

    .line 1511
    :goto_c
    move-object v13, v8

    .line 1512
    move/from16 v12, v16

    .line 1513
    .line 1514
    goto :goto_12

    .line 1515
    :catchall_2
    move-exception v0

    .line 1516
    const/4 v8, 0x0

    .line 1517
    goto :goto_d

    .line 1518
    :cond_47
    const/4 v8, 0x0

    .line 1519
    const/4 v9, 0x0

    .line 1520
    :try_start_30
    new-instance v0, Ljava/io/IOException;

    .line 1521
    .line 1522
    const-string v3, "closed"

    .line 1523
    .line 1524
    invoke-direct {v0, v3}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1525
    .line 1526
    .line 1527
    throw v0
    :try_end_30
    .catchall {:try_start_30 .. :try_end_30} :catchall_3

    .line 1528
    :catchall_3
    move-exception v0

    .line 1529
    goto :goto_d

    .line 1530
    :catchall_4
    move-exception v0

    .line 1531
    const/4 v8, 0x0

    .line 1532
    const/4 v9, 0x0

    .line 1533
    :goto_d
    :try_start_31
    monitor-exit v2

    .line 1534
    throw v0
    :try_end_31
    .catch Ljava/io/IOException; {:try_start_31 .. :try_end_31} :catch_4
    .catchall {:try_start_31 .. :try_end_31} :catchall_7

    .line 1535
    :cond_48
    const/4 v8, 0x0

    .line 1536
    const/4 v9, 0x0

    .line 1537
    :try_start_32
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1538
    .line 1539
    const-string v3, "closed"

    .line 1540
    .line 1541
    invoke-direct {v0, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1542
    .line 1543
    .line 1544
    throw v0

    .line 1545
    :cond_49
    const/4 v8, 0x0

    .line 1546
    const/4 v9, 0x0

    .line 1547
    new-instance v0, Ljava/io/IOException;

    .line 1548
    .line 1549
    const-string v3, "closed"

    .line 1550
    .line 1551
    invoke-direct {v0, v3}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1552
    .line 1553
    .line 1554
    throw v0
    :try_end_32
    .catchall {:try_start_32 .. :try_end_32} :catchall_5

    .line 1555
    :catchall_5
    move-exception v0

    .line 1556
    goto :goto_e

    .line 1557
    :catchall_6
    move-exception v0

    .line 1558
    const/4 v8, 0x0

    .line 1559
    const/4 v9, 0x0

    .line 1560
    :goto_e
    :try_start_33
    monitor-exit v2

    .line 1561
    throw v0
    :try_end_33
    .catch Ljava/io/IOException; {:try_start_33 .. :try_end_33} :catch_4
    .catchall {:try_start_33 .. :try_end_33} :catchall_7

    .line 1562
    :catch_4
    move-exception v0

    .line 1563
    goto :goto_11

    .line 1564
    :catchall_7
    move-exception v0

    .line 1565
    goto :goto_10

    .line 1566
    :catch_5
    move-exception v0

    .line 1567
    goto :goto_f

    .line 1568
    :catchall_8
    move-exception v0

    .line 1569
    const/4 v9, 0x0

    .line 1570
    goto :goto_10

    .line 1571
    :catch_6
    move-exception v0

    .line 1572
    const/4 v8, 0x0

    .line 1573
    const/4 v9, 0x0

    .line 1574
    goto :goto_11

    .line 1575
    :catch_7
    move-exception v0

    .line 1576
    move v9, v12

    .line 1577
    :goto_f
    const/4 v8, 0x0

    .line 1578
    goto :goto_11

    .line 1579
    :catchall_9
    move-exception v0

    .line 1580
    move v9, v12

    .line 1581
    :goto_10
    move v12, v9

    .line 1582
    goto :goto_14

    .line 1583
    :catch_8
    move-exception v0

    .line 1584
    move v9, v12

    .line 1585
    move-object v8, v13

    .line 1586
    :goto_11
    move-object v13, v8

    .line 1587
    move v12, v9

    .line 1588
    :goto_12
    :try_start_34
    iget-object v2, v1, Laduj;->k:Laduv;

    .line 1589
    .line 1590
    iget-object v2, v2, Laduv;->c:Ladso;

    .line 1591
    .line 1592
    iget-object v3, v1, Laduj;->a:Ladtg;

    .line 1593
    .line 1594
    iget-object v4, v3, Ladtg;->c:Ljava/net/InetSocketAddress;

    .line 1595
    .line 1596
    iget-object v5, v3, Ladtg;->b:Ljava/net/Proxy;

    .line 1597
    .line 1598
    invoke-virtual {v2, v4, v5}, Ladso;->c(Ljava/net/InetSocketAddress;Ljava/net/Proxy;)V

    .line 1599
    .line 1600
    .line 1601
    const-string v2, "route"

    .line 1602
    .line 1603
    if-nez v3, :cond_4a

    .line 1604
    .line 1605
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 1606
    .line 1607
    .line 1608
    :cond_4a
    new-instance v2, Ladvb;

    .line 1609
    .line 1610
    invoke-direct {v2, v1, v13, v0}, Ladvb;-><init>(Ladvc;Ladvc;Ljava/lang/Throwable;)V
    :try_end_34
    .catchall {:try_start_34 .. :try_end_34} :catchall_a

    .line 1611
    .line 1612
    .line 1613
    iget-object v0, v1, Laduj;->k:Laduv;

    .line 1614
    .line 1615
    iget-object v0, v0, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 1616
    .line 1617
    invoke-interface {v0, v1}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 1618
    .line 1619
    .line 1620
    if-nez v12, :cond_4c

    .line 1621
    .line 1622
    iget-object v0, v1, Laduj;->c:Ljava/net/Socket;

    .line 1623
    .line 1624
    if-eqz v0, :cond_4b

    .line 1625
    .line 1626
    :goto_13
    invoke-static {v0}, Ladtq;->i(Ljava/net/Socket;)V

    .line 1627
    .line 1628
    .line 1629
    :cond_4b
    invoke-static {v6}, Ladtq;->i(Ljava/net/Socket;)V

    .line 1630
    .line 1631
    .line 1632
    :cond_4c
    return-object v2

    .line 1633
    :catchall_a
    move-exception v0

    .line 1634
    :goto_14
    iget-object v2, v1, Laduj;->k:Laduv;

    .line 1635
    .line 1636
    iget-object v2, v2, Laduv;->p:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 1637
    .line 1638
    invoke-interface {v2, v1}, Ljava/util/Collection;->remove(Ljava/lang/Object;)Z

    .line 1639
    .line 1640
    .line 1641
    if-nez v12, :cond_4e

    .line 1642
    .line 1643
    iget-object v1, v1, Laduj;->c:Ljava/net/Socket;

    .line 1644
    .line 1645
    if-eqz v1, :cond_4d

    .line 1646
    .line 1647
    invoke-static {v1}, Ladtq;->i(Ljava/net/Socket;)V

    .line 1648
    .line 1649
    .line 1650
    :cond_4d
    invoke-static {v6}, Ladtq;->i(Ljava/net/Socket;)V

    .line 1651
    .line 1652
    .line 1653
    :cond_4e
    throw v0

    .line 1654
    :cond_4f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1655
    .line 1656
    const-string v1, "already connected"

    .line 1657
    .line 1658
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1659
    .line 1660
    .line 1661
    throw v0

    .line 1662
    :cond_50
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1663
    .line 1664
    const-string v1, "TCP not connected"

    .line 1665
    .line 1666
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1667
    .line 1668
    .line 1669
    throw v0
.end method

.method public final e()Ladvc;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v1, Laduj;

    .line 4
    .line 5
    move-object v2, v1

    .line 6
    iget-object v1, v0, Laduj;->d:Laduf;

    .line 7
    .line 8
    move-object v3, v2

    .line 9
    iget-object v2, v0, Laduj;->e:Laduy;

    .line 10
    .line 11
    move-object v4, v3

    .line 12
    iget v3, v0, Laduj;->f:I

    .line 13
    .line 14
    move-object v5, v4

    .line 15
    iget v4, v0, Laduj;->g:I

    .line 16
    .line 17
    move-object v6, v5

    .line 18
    iget v5, v0, Laduj;->h:I

    .line 19
    .line 20
    move-object v7, v6

    .line 21
    iget v6, v0, Laduj;->i:I

    .line 22
    .line 23
    move-object v8, v7

    .line 24
    iget-boolean v7, v0, Laduj;->j:Z

    .line 25
    .line 26
    move-object v9, v8

    .line 27
    iget-object v8, v0, Laduj;->k:Laduv;

    .line 28
    .line 29
    move-object v10, v9

    .line 30
    iget-object v9, v0, Laduj;->l:Laduz;

    .line 31
    .line 32
    move-object v11, v10

    .line 33
    iget-object v10, v0, Laduj;->a:Ladtg;

    .line 34
    .line 35
    move-object v12, v11

    .line 36
    iget-object v11, v0, Laduj;->b:Ljava/util/List;

    .line 37
    .line 38
    move-object v13, v12

    .line 39
    iget-object v12, v0, Laduj;->m:Ladsz;

    .line 40
    .line 41
    move-object v14, v13

    .line 42
    iget v13, v0, Laduj;->n:I

    .line 43
    .line 44
    move-object v15, v14

    .line 45
    iget-boolean v14, v0, Laduj;->o:Z

    .line 46
    .line 47
    iget-object v0, v0, Laduj;->p:Ladvk;

    .line 48
    .line 49
    move-object/from16 v16, v15

    .line 50
    .line 51
    move-object v15, v0

    .line 52
    move-object/from16 v0, v16

    .line 53
    .line 54
    invoke-direct/range {v0 .. v15}, Laduj;-><init>(Laduf;Laduy;IIIIZLaduv;Laduz;Ladtg;Ljava/util/List;Ladsz;IZLadvk;)V

    .line 55
    .line 56
    .line 57
    return-object v0
.end method

.method public final f()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Laduj;->q:Z

    .line 3
    .line 4
    iget-object p0, p0, Laduj;->r:Ljava/net/Socket;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-static {p0}, Ladtq;->i(Ljava/net/Socket;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final g()V
    .locals 0

    .line 1
    return-void
.end method

.method public final h(Laduv;Ljava/io/IOException;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Laduj;->t:Ladsx;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method
