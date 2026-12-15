.class public final Lacjt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacaj;


# instance fields
.field private final A:Lachh;

.field private final B:Lacgr;

.field private final C:Laccg;

.field public final a:Lacjp;

.field public final b:Ljava/util/concurrent/ScheduledExecutorService;

.field public final c:Lacag;

.field public final d:Labzb;

.field public final e:Z

.field public final f:Ljava/util/List;

.field public final g:Lacdm;

.field public final h:Lacjq;

.field public volatile i:Ljava/util/List;

.field public final j:Lwsi;

.field public k:Laclg;

.field public final l:Ljava/util/Collection;

.field public final m:Lacji;

.field public n:Lacho;

.field public volatile o:Laclg;

.field public volatile p:Labzm;

.field public q:Lacdg;

.field public volatile r:Labyv;

.field public final s:Lacog;

.field public final t:Ljava/lang/String;

.field public u:Lacik;

.field public v:Lzwy;

.field public w:Lzwy;

.field private final x:Lacak;

.field private final y:Ljava/lang/String;

.field private final z:Ljava/lang/String;


# direct methods
.method public constructor <init>(Lacas;Ljava/lang/String;Ljava/lang/String;Lachh;Ljava/util/concurrent/ScheduledExecutorService;Lacdm;Lacjp;Lacag;Lacgr;Lacak;Labzb;Ljava/util/List;Ljava/lang/String;Laccg;)V
    .locals 3

    .line 1
    move-object/from16 v0, p14

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lacjt;->l:Ljava/util/Collection;

    .line 12
    .line 13
    new-instance v1, Lacjl;

    .line 14
    .line 15
    invoke-direct {v1, p0}, Lacjl;-><init>(Lacjt;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lacjt;->m:Lacji;

    .line 19
    .line 20
    sget-object v1, Labzl;->d:Labzl;

    .line 21
    .line 22
    invoke-static {v1}, Labzm;->a(Labzl;)Labzm;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    iput-object v1, p0, Lacjt;->p:Labzm;

    .line 27
    .line 28
    iget-object v1, p1, Lacas;->a:Ljava/util/List;

    .line 29
    .line 30
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-nez v2, :cond_2

    .line 35
    .line 36
    const-string v2, "addressGroups contains null entry"

    .line 37
    .line 38
    invoke-static {v1, v2}, Lacjt;->b(Ljava/util/List;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    new-instance v2, Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-direct {v2, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 44
    .line 45
    .line 46
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    iput-object v1, p0, Lacjt;->i:Ljava/util/List;

    .line 51
    .line 52
    new-instance v2, Lacjq;

    .line 53
    .line 54
    invoke-direct {v2, v1}, Lacjq;-><init>(Ljava/util/List;)V

    .line 55
    .line 56
    .line 57
    iput-object v2, p0, Lacjt;->h:Lacjq;

    .line 58
    .line 59
    iput-object p2, p0, Lacjt;->y:Ljava/lang/String;

    .line 60
    .line 61
    iput-object p3, p0, Lacjt;->z:Ljava/lang/String;

    .line 62
    .line 63
    iput-object p4, p0, Lacjt;->A:Lachh;

    .line 64
    .line 65
    iput-object p5, p0, Lacjt;->b:Ljava/util/concurrent/ScheduledExecutorService;

    .line 66
    .line 67
    new-instance p2, Lwsi;

    .line 68
    .line 69
    invoke-direct {p2}, Lwsi;-><init>()V

    .line 70
    .line 71
    .line 72
    iput-object p2, p0, Lacjt;->j:Lwsi;

    .line 73
    .line 74
    iput-object p6, p0, Lacjt;->g:Lacdm;

    .line 75
    .line 76
    iput-object v0, p0, Lacjt;->C:Laccg;

    .line 77
    .line 78
    iput-object p7, p0, Lacjt;->a:Lacjp;

    .line 79
    .line 80
    iput-object p8, p0, Lacjt;->c:Lacag;

    .line 81
    .line 82
    iput-object p9, p0, Lacjt;->B:Lacgr;

    .line 83
    .line 84
    iput-object p10, p0, Lacjt;->x:Lacak;

    .line 85
    .line 86
    iput-object p11, p0, Lacjt;->d:Labzb;

    .line 87
    .line 88
    iput-object p12, p0, Lacjt;->f:Ljava/util/List;

    .line 89
    .line 90
    sget-object p2, Lacbd;->c:Lacar;

    .line 91
    .line 92
    const/4 p3, 0x0

    .line 93
    move p4, p3

    .line 94
    :goto_0
    iget-object p5, p1, Lacas;->c:[[Ljava/lang/Object;

    .line 95
    .line 96
    array-length p6, p5

    .line 97
    if-ge p4, p6, :cond_1

    .line 98
    .line 99
    aget-object p5, p5, p4

    .line 100
    .line 101
    aget-object p5, p5, p3

    .line 102
    .line 103
    invoke-virtual {p2, p5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result p5

    .line 107
    if-eqz p5, :cond_0

    .line 108
    .line 109
    iget-object p1, p1, Lacas;->c:[[Ljava/lang/Object;

    .line 110
    .line 111
    aget-object p1, p1, p4

    .line 112
    .line 113
    const/4 p2, 0x1

    .line 114
    aget-object p1, p1, p2

    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_0
    add-int/lit8 p4, p4, 0x1

    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_1
    iget-object p1, p2, Lacar;->a:Ljava/lang/Object;

    .line 121
    .line 122
    :goto_1
    check-cast p1, Ljava/lang/Boolean;

    .line 123
    .line 124
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    iput-boolean p1, p0, Lacjt;->e:Z

    .line 129
    .line 130
    move-object/from16 p1, p13

    .line 131
    .line 132
    iput-object p1, p0, Lacjt;->t:Ljava/lang/String;

    .line 133
    .line 134
    new-instance p1, Lacog;

    .line 135
    .line 136
    invoke-direct {p1, v0}, Lacog;-><init>(Laccg;)V

    .line 137
    .line 138
    .line 139
    iput-object p1, p0, Lacjt;->s:Lacog;

    .line 140
    .line 141
    return-void

    .line 142
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 143
    .line 144
    const-string p1, "addressGroups is empty"

    .line 145
    .line 146
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    throw p0
.end method

.method public static b(Ljava/util/List;Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 19
    .line 20
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p0

    .line 24
    :cond_1
    return-void
.end method

.method public static bridge synthetic j(Lacjt;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lacjt;->n:Lacho;

    .line 3
    .line 4
    return-void
.end method

.method public static final k(Lacdg;)Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lacdg;->o:Lacdd;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Lacdg;->p:Ljava/lang/String;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    const/16 v2, 0x28

    .line 16
    .line 17
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const/16 v1, 0x29

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    :cond_0
    iget-object p0, p0, Lacdg;->q:Ljava/lang/Throwable;

    .line 29
    .line 30
    if-eqz p0, :cond_1

    .line 31
    .line 32
    const/16 v1, 0x5b

    .line 33
    .line 34
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const/16 p0, 0x5d

    .line 41
    .line 42
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    :cond_1
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    return-object p0
.end method


# virtual methods
.method public final a()Lache;
    .locals 4

    .line 1
    iget-object v0, p0, Lacjt;->o:Laclg;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lacjt;->g:Lacdm;

    .line 6
    .line 7
    new-instance v1, Lybo;

    .line 8
    .line 9
    const/16 v2, 0xc

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-direct {v1, p0, v2, v3}, Lybo;-><init>(Lacjt;I[B)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 16
    .line 17
    .line 18
    move-object v0, v3

    .line 19
    :cond_0
    return-object v0
.end method

.method public final c()Lacak;
    .locals 0

    .line 1
    iget-object p0, p0, Lacjt;->x:Lacak;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d(Labzl;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lacjt;->g:Lacdm;

    .line 2
    .line 3
    invoke-virtual {v0}, Lacdm;->c()V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Labzm;->a(Labzl;)Labzm;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-virtual {p0, p1}, Lacjt;->e(Labzm;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final e(Labzm;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lacjt;->g:Lacdm;

    .line 2
    .line 3
    invoke-virtual {v0}, Lacdm;->c()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lacjt;->p:Labzm;

    .line 7
    .line 8
    iget-object v0, v0, Labzm;->a:Labzl;

    .line 9
    .line 10
    iget-object v1, p1, Labzm;->a:Labzl;

    .line 11
    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    iget-object v0, p0, Lacjt;->p:Labzm;

    .line 15
    .line 16
    iget-object v0, v0, Labzm;->a:Labzl;

    .line 17
    .line 18
    sget-object v2, Labzl;->e:Labzl;

    .line 19
    .line 20
    if-eq v0, v2, :cond_0

    .line 21
    .line 22
    const/4 v0, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v0, 0x0

    .line 25
    :goto_0
    const-string v2, "Cannot transition out of SHUTDOWN to %s"

    .line 26
    .line 27
    invoke-static {v0, v2, v1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-boolean v0, p0, Lacjt;->e:Z

    .line 31
    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    sget-object v0, Labzl;->c:Labzl;

    .line 35
    .line 36
    if-ne v1, v0, :cond_1

    .line 37
    .line 38
    sget-object v0, Labzl;->d:Labzl;

    .line 39
    .line 40
    invoke-static {v0}, Labzm;->a(Labzl;)Labzm;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    iput-object v0, p0, Lacjt;->p:Labzm;

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_1
    iput-object p1, p0, Lacjt;->p:Labzm;

    .line 48
    .line 49
    :goto_1
    iget-object p0, p0, Lacjt;->a:Lacjp;

    .line 50
    .line 51
    iget-object p0, p0, Lacjp;->a:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-interface {p0, p1}, Lacbc;->a(Labzm;)V

    .line 54
    .line 55
    .line 56
    :cond_2
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    new-instance v0, Lzxh;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lzxh;-><init>(Lacjt;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lacjt;->g:Lacdm;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final g(Lacho;Z)V
    .locals 2

    .line 1
    new-instance v0, Lpto;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, p0, p1, p2, v1}, Lpto;-><init>(Lacjt;Lacho;ZI)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lacjt;->g:Lacdm;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final h(Lacdg;)V
    .locals 2

    .line 1
    new-instance v0, Lachu;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lachu;-><init>(Lacjt;Lacdg;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lacjt;->g:Lacdm;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final i()V
    .locals 7

    .line 1
    iget-object v0, p0, Lacjt;->g:Lacdm;

    .line 2
    .line 3
    invoke-virtual {v0}, Lacdm;->c()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lacjt;->v:Lzwy;

    .line 7
    .line 8
    if-nez v1, :cond_6

    .line 9
    .line 10
    iget-object v1, p0, Lacjt;->h:Lacjq;

    .line 11
    .line 12
    iget v2, v1, Lacjq;->a:I

    .line 13
    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    iget v2, v1, Lacjq;->b:I

    .line 17
    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    iget-object v2, p0, Lacjt;->j:Lwsi;

    .line 21
    .line 22
    invoke-virtual {v2}, Lwsi;->d()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v2}, Lwsi;->e()V

    .line 26
    .line 27
    .line 28
    :cond_0
    invoke-virtual {v1}, Lacjq;->b()Ljava/net/SocketAddress;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    instance-of v3, v2, Lacac;

    .line 33
    .line 34
    if-eqz v3, :cond_1

    .line 35
    .line 36
    check-cast v2, Lacac;

    .line 37
    .line 38
    iget-object v3, v2, Lacac;->b:Ljava/net/InetSocketAddress;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    const/4 v3, 0x0

    .line 42
    move-object v6, v3

    .line 43
    move-object v3, v2

    .line 44
    move-object v2, v6

    .line 45
    :goto_0
    invoke-virtual {v1}, Lacjq;->a()Labyv;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    sget-object v4, Labzv;->a:Labyu;

    .line 50
    .line 51
    invoke-virtual {v1, v4}, Labyv;->a(Labyu;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    check-cast v4, Ljava/lang/String;

    .line 56
    .line 57
    new-instance v5, Lachg;

    .line 58
    .line 59
    invoke-direct {v5}, Lachg;-><init>()V

    .line 60
    .line 61
    .line 62
    if-nez v4, :cond_2

    .line 63
    .line 64
    iget-object v4, p0, Lacjt;->y:Ljava/lang/String;

    .line 65
    .line 66
    :cond_2
    if-eqz v4, :cond_5

    .line 67
    .line 68
    iput-object v4, v5, Lachg;->a:Ljava/lang/String;

    .line 69
    .line 70
    iput-object v1, v5, Lachg;->b:Labyv;

    .line 71
    .line 72
    iget-object v1, p0, Lacjt;->z:Ljava/lang/String;

    .line 73
    .line 74
    iput-object v1, v5, Lachg;->c:Ljava/lang/String;

    .line 75
    .line 76
    iget-object v1, p0, Lacjt;->C:Laccg;

    .line 77
    .line 78
    if-eqz v1, :cond_4

    .line 79
    .line 80
    iput-object v2, v5, Lachg;->d:Lacac;

    .line 81
    .line 82
    new-instance v1, Lacjs;

    .line 83
    .line 84
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 85
    .line 86
    .line 87
    iget-object v2, p0, Lacjt;->x:Lacak;

    .line 88
    .line 89
    iput-object v2, v1, Lacjs;->a:Lacak;

    .line 90
    .line 91
    iget-object v2, p0, Lacjt;->A:Lachh;

    .line 92
    .line 93
    new-instance v4, Lacjo;

    .line 94
    .line 95
    invoke-interface {v2, v3, v5, v1}, Lachh;->a(Ljava/net/SocketAddress;Lachg;Labzb;)Lacho;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    iget-object v3, p0, Lacjt;->B:Lacgr;

    .line 100
    .line 101
    invoke-direct {v4, v2, v3}, Lacjo;-><init>(Lacho;Lacgr;)V

    .line 102
    .line 103
    .line 104
    invoke-interface {v4}, Lacho;->c()Lacak;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    iput-object v2, v1, Lacjs;->a:Lacak;

    .line 109
    .line 110
    iget-object v2, p0, Lacjt;->c:Lacag;

    .line 111
    .line 112
    iget-object v2, v2, Lacag;->e:Ljava/util/concurrent/ConcurrentMap;

    .line 113
    .line 114
    invoke-static {v2, v4}, Lacag;->a(Ljava/util/Map;Lacaj;)V

    .line 115
    .line 116
    .line 117
    iput-object v4, p0, Lacjt;->n:Lacho;

    .line 118
    .line 119
    iget-object v2, p0, Lacjt;->l:Ljava/util/Collection;

    .line 120
    .line 121
    invoke-interface {v2, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    new-instance v2, Lacjr;

    .line 125
    .line 126
    invoke-direct {v2, p0, v4}, Lacjr;-><init>(Lacjt;Lacho;)V

    .line 127
    .line 128
    .line 129
    invoke-interface {v4, v2}, Lacho;->d(Laclf;)Ljava/lang/Runnable;

    .line 130
    .line 131
    .line 132
    move-result-object v2

    .line 133
    if-eqz v2, :cond_3

    .line 134
    .line 135
    invoke-virtual {v0, v2}, Lacdm;->b(Ljava/lang/Runnable;)V

    .line 136
    .line 137
    .line 138
    :cond_3
    iget-object p0, p0, Lacjt;->d:Labzb;

    .line 139
    .line 140
    iget-object v0, v1, Lacjs;->a:Lacak;

    .line 141
    .line 142
    const/4 v1, 0x1

    .line 143
    new-array v1, v1, [Ljava/lang/Object;

    .line 144
    .line 145
    const/4 v2, 0x0

    .line 146
    aput-object v0, v1, v2

    .line 147
    .line 148
    const/4 v0, 0x2

    .line 149
    const-string v2, "Started transport {0}"

    .line 150
    .line 151
    invoke-virtual {p0, v0, v2, v1}, Labzb;->b(ILjava/lang/String;[Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :cond_4
    new-instance p0, Ljava/lang/NullPointerException;

    .line 156
    .line 157
    const-string v0, "metricRecorder"

    .line 158
    .line 159
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    throw p0

    .line 163
    :cond_5
    new-instance p0, Ljava/lang/NullPointerException;

    .line 164
    .line 165
    const-string v0, "authority"

    .line 166
    .line 167
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    throw p0

    .line 171
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 172
    .line 173
    const-string v0, "Should have no reconnectTask scheduled"

    .line 174
    .line 175
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lacjt;->x:Lacak;

    .line 6
    .line 7
    const-string v2, "logId"

    .line 8
    .line 9
    iget-wide v3, v1, Lacak;->b:J

    .line 10
    .line 11
    invoke-virtual {v0, v2, v3, v4}, Lwrj;->g(Ljava/lang/String;J)V

    .line 12
    .line 13
    .line 14
    const-string v1, "addressGroups"

    .line 15
    .line 16
    iget-object p0, p0, Lacjt;->i:Ljava/util/List;

    .line 17
    .line 18
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method
