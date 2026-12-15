.class final Lacmc;
.super Lacbd;
.source "PG"


# static fields
.field public static final f:Ljava/util/logging/Logger;

.field static final g:Z


# instance fields
.field public final h:Z

.field public final i:Lacav;

.field public final j:Ljava/util/Map;

.field public final k:Laclx;

.field public l:I

.field public m:Z

.field public n:Labzl;

.field public o:Labzl;

.field public p:Z

.field public q:Lacik;

.field public r:Lzwy;

.field public s:Lzwy;

.field private final t:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-class v0, Lacmc;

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
    sput-object v0, Lacmc;->f:Ljava/util/logging/Logger;

    .line 12
    .line 13
    sget-object v0, Lacjc;->a:Lacbv;

    .line 14
    .line 15
    const-string v0, "GRPC_EXPERIMENTAL_PF_WEIGHTED_SHUFFLING"

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    invoke-static {v0, v1}, Labzw;->a(Ljava/lang/String;Z)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    sput-boolean v0, Lacmc;->g:Z

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Lacav;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Lacbd;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lacjc;->a:Lacbv;

    .line 5
    .line 6
    const-string v0, "GRPC_SERIALIZE_RETRIES"

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-static {v0, v1}, Labzw;->a(Ljava/lang/String;Z)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, 0x1

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    sget v2, Lacmh;->b:I

    .line 17
    .line 18
    const-string v2, "GRPC_PF_USE_HAPPY_EYEBALLS"

    .line 19
    .line 20
    invoke-static {v2, v1}, Labzw;->a(Ljava/lang/String;Z)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    move v2, v3

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move v2, v1

    .line 29
    :goto_0
    iput-boolean v2, p0, Lacmc;->h:Z

    .line 30
    .line 31
    new-instance v4, Ljava/util/HashMap;

    .line 32
    .line 33
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v4, p0, Lacmc;->j:Ljava/util/Map;

    .line 37
    .line 38
    new-instance v4, Laclx;

    .line 39
    .line 40
    sget-object v5, Lxed;->a:Lwyx;

    .line 41
    .line 42
    invoke-direct {v4, v5, v2}, Laclx;-><init>(Ljava/util/List;Z)V

    .line 43
    .line 44
    .line 45
    iput-object v4, p0, Lacmc;->k:Laclx;

    .line 46
    .line 47
    iput v1, p0, Lacmc;->l:I

    .line 48
    .line 49
    iput-boolean v3, p0, Lacmc;->m:Z

    .line 50
    .line 51
    const/4 v2, 0x0

    .line 52
    iput-object v2, p0, Lacmc;->r:Lzwy;

    .line 53
    .line 54
    sget-object v4, Labzl;->d:Labzl;

    .line 55
    .line 56
    iput-object v4, p0, Lacmc;->n:Labzl;

    .line 57
    .line 58
    iput-object v4, p0, Lacmc;->o:Labzl;

    .line 59
    .line 60
    iput-boolean v3, p0, Lacmc;->p:Z

    .line 61
    .line 62
    iput-object v2, p0, Lacmc;->s:Lzwy;

    .line 63
    .line 64
    invoke-static {v0, v1}, Labzw;->a(Ljava/lang/String;Z)Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    iput-boolean v0, p0, Lacmc;->t:Z

    .line 69
    .line 70
    iput-object p1, p0, Lacmc;->i:Lacav;

    .line 71
    .line 72
    return-void
.end method

.method static e(Ljava/util/List;Ljava/util/Random;)Ljava/util/List;
    .locals 10

    .line 1
    sget-boolean v0, Lacmc;->g:Z

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Labzv;

    .line 29
    .line 30
    iget-object v2, v1, Labzv;->f:Labyv;

    .line 31
    .line 32
    new-instance v3, Lacmb;

    .line 33
    .line 34
    sget-object v4, Lacai;->a:Labyu;

    .line 35
    .line 36
    invoke-virtual {v2, v4}, Labyv;->a(Labyu;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    check-cast v2, Ljava/lang/Long;

    .line 41
    .line 42
    if-nez v2, :cond_0

    .line 43
    .line 44
    const-wide/16 v4, 0x1

    .line 45
    .line 46
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    :cond_0
    invoke-virtual {p1}, Ljava/util/Random;->nextDouble()D

    .line 51
    .line 52
    .line 53
    move-result-wide v4

    .line 54
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 55
    .line 56
    .line 57
    move-result-wide v6

    .line 58
    long-to-double v6, v6

    .line 59
    const-wide/high16 v8, 0x3ff0000000000000L    # 1.0

    .line 60
    .line 61
    div-double/2addr v8, v6

    .line 62
    invoke-static {v4, v5, v8, v9}, Ljava/lang/Math;->pow(DD)D

    .line 63
    .line 64
    .line 65
    move-result-wide v4

    .line 66
    invoke-direct {v3, v1, v4, v5}, Lacmb;-><init>(Labzv;D)V

    .line 67
    .line 68
    .line 69
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_1
    invoke-static {}, Ljava/util/Collections;->reverseOrder()Ljava/util/Comparator;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-static {v0, p0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 78
    .line 79
    .line 80
    new-instance p0, Laclv;

    .line 81
    .line 82
    const/4 p1, 0x0

    .line 83
    invoke-direct {p0, p1}, Laclv;-><init>(I)V

    .line 84
    .line 85
    .line 86
    invoke-static {v0, p0}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_1

    .line 91
    :cond_2
    new-instance v0, Ljava/util/ArrayList;

    .line 92
    .line 93
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 94
    .line 95
    .line 96
    invoke-static {v0, p1}, Ljava/util/Collections;->shuffle(Ljava/util/List;Ljava/util/Random;)V

    .line 97
    .line 98
    .line 99
    move-object p0, v0

    .line 100
    :goto_1
    return-object p0
.end method

.method public static final j(Lacba;)Ljava/net/SocketAddress;
    .locals 3

    .line 1
    check-cast p0, Lacgh;

    .line 2
    .line 3
    iget-object v0, p0, Lacgh;->i:Lacks;

    .line 4
    .line 5
    iget-object v0, v0, Lacks;->n:Lacdm;

    .line 6
    .line 7
    invoke-virtual {v0}, Lacdm;->c()V

    .line 8
    .line 9
    .line 10
    iget-boolean v0, p0, Lacgh;->g:Z

    .line 11
    .line 12
    if-eqz v0, :cond_2

    .line 13
    .line 14
    iget-object p0, p0, Lacgh;->e:Ljava/util/List;

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/4 v2, 0x1

    .line 24
    if-eq v1, v2, :cond_1

    .line 25
    .line 26
    :cond_0
    move v2, v0

    .line 27
    :cond_1
    const-string v1, "%s does not have exactly one group"

    .line 28
    .line 29
    invoke-static {v2, v1, p0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Labzv;

    .line 37
    .line 38
    iget-object p0, p0, Labzv;->e:Ljava/util/List;

    .line 39
    .line 40
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Ljava/net/SocketAddress;

    .line 45
    .line 46
    return-object p0

    .line 47
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    const-string v0, "not started"

    .line 50
    .line 51
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0
.end method

.method private final k()V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lacmc;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lacmc;->r:Lzwy;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Lzwy;->b()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    :cond_0
    iget-object v0, p0, Lacmc;->i:Lacav;

    .line 16
    .line 17
    invoke-virtual {v0}, Lacav;->c()Lacdm;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    new-instance v2, Lackb;

    .line 22
    .line 23
    const/16 v3, 0x8

    .line 24
    .line 25
    const/4 v4, 0x0

    .line 26
    invoke-direct {v2, p0, v3, v4}, Lackb;-><init>(Lacmc;I[B)V

    .line 27
    .line 28
    .line 29
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 30
    .line 31
    invoke-virtual {v0}, Lacav;->d()Ljava/util/concurrent/ScheduledExecutorService;

    .line 32
    .line 33
    .line 34
    move-result-object v6

    .line 35
    const-wide/16 v3, 0xfa

    .line 36
    .line 37
    invoke-virtual/range {v1 .. v6}, Lacdm;->d(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lzwy;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    iput-object v0, p0, Lacmc;->r:Lzwy;

    .line 42
    .line 43
    :cond_1
    return-void
.end method

.method private final l(Lwyx;)Z
    .locals 5

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    iget-object p0, p0, Lacmc;->j:Ljava/util/Map;

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-direct {v0, v1}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 10
    .line 11
    .line 12
    new-instance v1, Ljava/util/HashSet;

    .line 13
    .line 14
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 15
    .line 16
    .line 17
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/4 v3, 0x0

    .line 22
    :goto_0
    if-ge v3, v2, :cond_0

    .line 23
    .line 24
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    check-cast v4, Labzv;

    .line 29
    .line 30
    iget-object v4, v4, Labzv;->e:Ljava/util/List;

    .line 31
    .line 32
    invoke-interface {v1, v4}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 33
    .line 34
    .line 35
    add-int/lit8 v3, v3, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    if-eqz v2, :cond_2

    .line 47
    .line 48
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    check-cast v2, Ljava/net/SocketAddress;

    .line 53
    .line 54
    invoke-interface {v1, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    if-nez v3, :cond_1

    .line 59
    .line 60
    invoke-interface {p0, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    check-cast v2, Lacma;

    .line 65
    .line 66
    iget-object v2, v2, Lacma;->a:Lacba;

    .line 67
    .line 68
    invoke-virtual {v2}, Lacba;->b()V

    .line 69
    .line 70
    .line 71
    :cond_1
    goto :goto_1

    .line 72
    :cond_2
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 73
    .line 74
    .line 75
    move-result p0

    .line 76
    return p0
.end method


# virtual methods
.method public final a(Lacaz;)Lacdg;
    .locals 8

    .line 1
    iget-object v0, p0, Lacmc;->n:Labzl;

    .line 2
    .line 3
    sget-object v1, Labzl;->e:Labzl;

    .line 4
    .line 5
    if-eq v0, v1, :cond_11

    .line 6
    .line 7
    iget-object v0, p1, Lacaz;->b:Labyv;

    .line 8
    .line 9
    sget-object v1, Lacmc;->e:Labyu;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Labyv;->a(Labyu;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Ljava/lang/Boolean;

    .line 16
    .line 17
    const/4 v2, 0x1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move v1, v2

    .line 29
    :goto_0
    iput-boolean v1, p0, Lacmc;->p:Z

    .line 30
    .line 31
    iget-object v1, p1, Lacaz;->a:Ljava/util/List;

    .line 32
    .line 33
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    const-string v4, ", attrs="

    .line 38
    .line 39
    if-eqz v3, :cond_1

    .line 40
    .line 41
    sget-object p1, Lacdg;->l:Lacdg;

    .line 42
    .line 43
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    new-instance v2, Ljava/lang/StringBuilder;

    .line 52
    .line 53
    const-string v3, "NameResolver returned no usable address. addrs="

    .line 54
    .line 55
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-virtual {p1, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    invoke-virtual {p0, p1}, Lacmc;->b(Lacdg;)V

    .line 76
    .line 77
    .line 78
    return-object p1

    .line 79
    :cond_1
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v5

    .line 87
    if-eqz v5, :cond_3

    .line 88
    .line 89
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v5

    .line 93
    check-cast v5, Labzv;

    .line 94
    .line 95
    if-nez v5, :cond_2

    .line 96
    .line 97
    sget-object p1, Lacdg;->l:Lacdg;

    .line 98
    .line 99
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    new-instance v2, Ljava/lang/StringBuilder;

    .line 108
    .line 109
    const-string v3, "NameResolver returned address list with null endpoint. addrs="

    .line 110
    .line 111
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 118
    .line 119
    .line 120
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    invoke-virtual {p1, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    invoke-virtual {p0, p1}, Lacmc;->b(Lacdg;)V

    .line 132
    .line 133
    .line 134
    return-object p1

    .line 135
    :cond_2
    goto :goto_1

    .line 136
    :cond_3
    iput-boolean v2, p0, Lacmc;->m:Z

    .line 137
    .line 138
    new-instance v0, Ljava/util/HashSet;

    .line 139
    .line 140
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 141
    .line 142
    .line 143
    new-instance v2, Ljava/util/ArrayList;

    .line 144
    .line 145
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 146
    .line 147
    .line 148
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 153
    .line 154
    .line 155
    move-result v3

    .line 156
    if-eqz v3, :cond_7

    .line 157
    .line 158
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    check-cast v3, Labzv;

    .line 163
    .line 164
    new-instance v4, Ljava/util/ArrayList;

    .line 165
    .line 166
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 167
    .line 168
    .line 169
    iget-object v5, v3, Labzv;->e:Ljava/util/List;

    .line 170
    .line 171
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 172
    .line 173
    .line 174
    move-result-object v5

    .line 175
    :goto_3
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 176
    .line 177
    .line 178
    move-result v6

    .line 179
    if-eqz v6, :cond_5

    .line 180
    .line 181
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v6

    .line 185
    check-cast v6, Ljava/net/SocketAddress;

    .line 186
    .line 187
    invoke-interface {v0, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 188
    .line 189
    .line 190
    move-result v7

    .line 191
    if-eqz v7, :cond_4

    .line 192
    .line 193
    invoke-interface {v4, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    :cond_4
    goto :goto_3

    .line 197
    :cond_5
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 198
    .line 199
    .line 200
    move-result v5

    .line 201
    if-nez v5, :cond_6

    .line 202
    .line 203
    iget-object v3, v3, Labzv;->f:Labyv;

    .line 204
    .line 205
    new-instance v5, Labzv;

    .line 206
    .line 207
    invoke-direct {v5, v4, v3}, Labzv;-><init>(Ljava/util/List;Labyv;)V

    .line 208
    .line 209
    .line 210
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 211
    .line 212
    .line 213
    :cond_6
    goto :goto_2

    .line 214
    :cond_7
    iget-object p1, p1, Lacaz;->c:Ljava/lang/Object;

    .line 215
    .line 216
    instance-of v0, p1, Lacly;

    .line 217
    .line 218
    if-eqz v0, :cond_8

    .line 219
    .line 220
    check-cast p1, Lacly;

    .line 221
    .line 222
    iget-object v0, p1, Lacly;->a:Ljava/lang/Boolean;

    .line 223
    .line 224
    if-eqz v0, :cond_8

    .line 225
    .line 226
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 227
    .line 228
    .line 229
    move-result v0

    .line 230
    if-eqz v0, :cond_8

    .line 231
    .line 232
    iget-object p1, p1, Lacly;->b:Ljava/lang/Long;

    .line 233
    .line 234
    new-instance p1, Ljava/util/Random;

    .line 235
    .line 236
    invoke-direct {p1}, Ljava/util/Random;-><init>()V

    .line 237
    .line 238
    .line 239
    invoke-static {v2, p1}, Lacmc;->e(Ljava/util/List;Ljava/util/Random;)Ljava/util/List;

    .line 240
    .line 241
    .line 242
    move-result-object v2

    .line 243
    :cond_8
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 244
    .line 245
    .line 246
    move-result-object p1

    .line 247
    iget-object v0, p0, Lacmc;->n:Labzl;

    .line 248
    .line 249
    sget-object v1, Labzl;->b:Labzl;

    .line 250
    .line 251
    if-eq v0, v1, :cond_a

    .line 252
    .line 253
    sget-object v2, Labzl;->a:Labzl;

    .line 254
    .line 255
    if-ne v0, v2, :cond_9

    .line 256
    .line 257
    iget-boolean v0, p0, Lacmc;->h:Z

    .line 258
    .line 259
    if-eqz v0, :cond_a

    .line 260
    .line 261
    iget-object v0, p0, Lacmc;->k:Laclx;

    .line 262
    .line 263
    invoke-virtual {v0}, Laclx;->f()Z

    .line 264
    .line 265
    .line 266
    move-result v0

    .line 267
    if-nez v0, :cond_a

    .line 268
    .line 269
    :cond_9
    iget-object v0, p0, Lacmc;->k:Laclx;

    .line 270
    .line 271
    invoke-virtual {v0, p1}, Laclx;->d(Ljava/util/List;)V

    .line 272
    .line 273
    .line 274
    goto :goto_4

    .line 275
    :cond_a
    iget-object v0, p0, Lacmc;->k:Laclx;

    .line 276
    .line 277
    invoke-virtual {v0}, Laclx;->b()Ljava/net/SocketAddress;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    invoke-virtual {v0, p1}, Laclx;->d(Ljava/util/List;)V

    .line 282
    .line 283
    .line 284
    invoke-virtual {v0, v2}, Laclx;->g(Ljava/net/SocketAddress;)Z

    .line 285
    .line 286
    .line 287
    move-result v3

    .line 288
    if-eqz v3, :cond_c

    .line 289
    .line 290
    iget-object v1, p0, Lacmc;->j:Ljava/util/Map;

    .line 291
    .line 292
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v1

    .line 296
    check-cast v1, Lacma;

    .line 297
    .line 298
    iget-object v1, v1, Lacma;->a:Lacba;

    .line 299
    .line 300
    invoke-virtual {v0}, Laclx;->f()Z

    .line 301
    .line 302
    .line 303
    move-result v2

    .line 304
    if-eqz v2, :cond_b

    .line 305
    .line 306
    iget-object v2, v0, Laclx;->a:Ljava/util/List;

    .line 307
    .line 308
    iget v0, v0, Laclx;->b:I

    .line 309
    .line 310
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    check-cast v0, Lzwv;

    .line 315
    .line 316
    iget-object v2, v0, Lzwv;->b:Ljava/lang/Object;

    .line 317
    .line 318
    iget-object v0, v0, Lzwv;->a:Ljava/lang/Object;

    .line 319
    .line 320
    new-instance v3, Labzv;

    .line 321
    .line 322
    check-cast v0, Labyv;

    .line 323
    .line 324
    check-cast v2, Ljava/net/SocketAddress;

    .line 325
    .line 326
    invoke-direct {v3, v2, v0}, Labzv;-><init>(Ljava/net/SocketAddress;Labyv;)V

    .line 327
    .line 328
    .line 329
    invoke-static {v3}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    invoke-virtual {v1, v0}, Lacba;->d(Ljava/util/List;)V

    .line 334
    .line 335
    .line 336
    invoke-direct {p0, p1}, Lacmc;->l(Lwyx;)Z

    .line 337
    .line 338
    .line 339
    sget-object p1, Lacdg;->b:Lacdg;

    .line 340
    .line 341
    goto :goto_6

    .line 342
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 343
    .line 344
    const-string p1, "Index is past the end of the address group list"

    .line 345
    .line 346
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    throw p0

    .line 350
    :cond_c
    :goto_4
    invoke-direct {p0, p1}, Lacmc;->l(Lwyx;)Z

    .line 351
    .line 352
    .line 353
    move-result p1

    .line 354
    if-eqz p1, :cond_d

    .line 355
    .line 356
    sget-object p1, Labzl;->a:Labzl;

    .line 357
    .line 358
    iput-object p1, p0, Lacmc;->n:Labzl;

    .line 359
    .line 360
    new-instance v0, Lacau;

    .line 361
    .line 362
    const-string v2, "pick_first: address list updated"

    .line 363
    .line 364
    invoke-static {v2}, Lacax;->d(Ljava/lang/String;)Lacax;

    .line 365
    .line 366
    .line 367
    move-result-object v2

    .line 368
    invoke-direct {v0, v2}, Lacau;-><init>(Lacax;)V

    .line 369
    .line 370
    .line 371
    invoke-virtual {p0, p1, v0}, Lacmc;->h(Labzl;Lacbb;)V

    .line 372
    .line 373
    .line 374
    :cond_d
    iget-object p1, p0, Lacmc;->n:Labzl;

    .line 375
    .line 376
    if-ne p1, v1, :cond_e

    .line 377
    .line 378
    sget-object p1, Labzl;->d:Labzl;

    .line 379
    .line 380
    iput-object p1, p0, Lacmc;->n:Labzl;

    .line 381
    .line 382
    new-instance v0, Laclz;

    .line 383
    .line 384
    invoke-direct {v0, p0, p0}, Laclz;-><init>(Lacmc;Lacmc;)V

    .line 385
    .line 386
    .line 387
    invoke-virtual {p0, p1, v0}, Lacmc;->h(Labzl;Lacbb;)V

    .line 388
    .line 389
    .line 390
    goto :goto_5

    .line 391
    :cond_e
    sget-object v0, Labzl;->a:Labzl;

    .line 392
    .line 393
    if-eq p1, v0, :cond_f

    .line 394
    .line 395
    sget-object v0, Labzl;->c:Labzl;

    .line 396
    .line 397
    if-ne p1, v0, :cond_10

    .line 398
    .line 399
    :cond_f
    invoke-virtual {p0}, Lacmc;->f()V

    .line 400
    .line 401
    .line 402
    invoke-virtual {p0}, Lacbd;->c()V

    .line 403
    .line 404
    .line 405
    :cond_10
    :goto_5
    sget-object p1, Lacdg;->b:Lacdg;

    .line 406
    .line 407
    goto :goto_6

    .line 408
    :cond_11
    sget-object p0, Lacdg;->i:Lacdg;

    .line 409
    .line 410
    const-string p1, "Already shut down"

    .line 411
    .line 412
    invoke-virtual {p0, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 413
    .line 414
    .line 415
    move-result-object p1

    .line 416
    :goto_6
    return-object p1
.end method

.method public final b(Lacdg;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lacmc;->n:Labzl;

    .line 2
    .line 3
    sget-object v1, Labzl;->e:Labzl;

    .line 4
    .line 5
    if-eq v0, v1, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lacmc;->j:Ljava/util/Map;

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Lacma;

    .line 28
    .line 29
    iget-object v2, v2, Lacma;->a:Lacba;

    .line 30
    .line 31
    invoke-virtual {v2}, Lacba;->b()V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lacmc;->k:Laclx;

    .line 39
    .line 40
    sget-object v1, Lxed;->a:Lwyx;

    .line 41
    .line 42
    invoke-virtual {v0, v1}, Laclx;->d(Ljava/util/List;)V

    .line 43
    .line 44
    .line 45
    sget-object v0, Labzl;->c:Labzl;

    .line 46
    .line 47
    iput-object v0, p0, Lacmc;->n:Labzl;

    .line 48
    .line 49
    new-instance v1, Lacau;

    .line 50
    .line 51
    invoke-static {p1}, Lacax;->b(Lacdg;)Lacax;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-direct {v1, p1}, Lacau;-><init>(Lacax;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0, v0, v1}, Lacmc;->h(Labzl;Lacbb;)V

    .line 59
    .line 60
    .line 61
    :cond_1
    return-void
.end method

.method public final c()V
    .locals 9

    .line 1
    iget-object v0, p0, Lacmc;->k:Laclx;

    .line 2
    .line 3
    invoke-virtual {v0}, Laclx;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_9

    .line 8
    .line 9
    iget-object v1, p0, Lacmc;->n:Labzl;

    .line 10
    .line 11
    sget-object v2, Labzl;->e:Labzl;

    .line 12
    .line 13
    if-eq v1, v2, :cond_9

    .line 14
    .line 15
    iget-object v1, p0, Lacmc;->s:Lzwy;

    .line 16
    .line 17
    if-nez v1, :cond_9

    .line 18
    .line 19
    invoke-virtual {v0}, Laclx;->b()Ljava/net/SocketAddress;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    iget-object v2, p0, Lacmc;->j:Ljava/util/Map;

    .line 24
    .line 25
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lacma;

    .line 30
    .line 31
    if-nez v3, :cond_3

    .line 32
    .line 33
    invoke-virtual {v0}, Laclx;->f()Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-eqz v3, :cond_2

    .line 38
    .line 39
    iget-object v3, v0, Laclx;->a:Ljava/util/List;

    .line 40
    .line 41
    iget v4, v0, Laclx;->b:I

    .line 42
    .line 43
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    check-cast v3, Lzwv;

    .line 48
    .line 49
    iget-object v3, v3, Lzwv;->a:Ljava/lang/Object;

    .line 50
    .line 51
    new-instance v4, Laclw;

    .line 52
    .line 53
    invoke-direct {v4, p0}, Laclw;-><init>(Lacmc;)V

    .line 54
    .line 55
    .line 56
    iget-object v5, p0, Lacmc;->i:Lacav;

    .line 57
    .line 58
    new-instance v6, Lacaq;

    .line 59
    .line 60
    invoke-direct {v6}, Lacaq;-><init>()V

    .line 61
    .line 62
    .line 63
    const/4 v7, 0x1

    .line 64
    new-array v7, v7, [Labzv;

    .line 65
    .line 66
    new-instance v8, Labzv;

    .line 67
    .line 68
    check-cast v3, Labyv;

    .line 69
    .line 70
    invoke-direct {v8, v1, v3}, Labzv;-><init>(Ljava/net/SocketAddress;Labyv;)V

    .line 71
    .line 72
    .line 73
    const/4 v3, 0x0

    .line 74
    aput-object v8, v7, v3

    .line 75
    .line 76
    invoke-static {v7}, Lwcs;->aa([Ljava/lang/Object;)Ljava/util/ArrayList;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    invoke-virtual {v6, v3}, Lacaq;->c(Ljava/util/List;)V

    .line 81
    .line 82
    .line 83
    sget-object v3, Lacmc;->b:Lacar;

    .line 84
    .line 85
    invoke-virtual {v6, v3, v4}, Lacaq;->b(Lacar;Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    iget-boolean v3, p0, Lacmc;->t:Z

    .line 89
    .line 90
    sget-object v7, Lacbd;->c:Lacar;

    .line 91
    .line 92
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 93
    .line 94
    .line 95
    move-result-object v3

    .line 96
    invoke-virtual {v6, v7, v3}, Lacaq;->b(Lacar;Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v6}, Lacaq;->a()Lacas;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    invoke-virtual {v5, v3}, Lacav;->b(Lacas;)Lacba;

    .line 104
    .line 105
    .line 106
    move-result-object v3

    .line 107
    new-instance v5, Lacma;

    .line 108
    .line 109
    sget-object v6, Labzl;->d:Labzl;

    .line 110
    .line 111
    invoke-direct {v5, v3, v6}, Lacma;-><init>(Lacba;Labzl;)V

    .line 112
    .line 113
    .line 114
    iput-object v5, v4, Laclw;->a:Lacma;

    .line 115
    .line 116
    invoke-interface {v2, v1, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-object v1, v3

    .line 120
    check-cast v1, Lacgh;

    .line 121
    .line 122
    iget-object v1, v1, Lacgh;->a:Lacas;

    .line 123
    .line 124
    iget-boolean v2, p0, Lacmc;->p:Z

    .line 125
    .line 126
    if-nez v2, :cond_0

    .line 127
    .line 128
    iget-object v1, v1, Lacas;->b:Labyv;

    .line 129
    .line 130
    sget-object v2, Lacbd;->d:Labyu;

    .line 131
    .line 132
    invoke-virtual {v1, v2}, Labyv;->a(Labyu;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    if-nez v1, :cond_1

    .line 137
    .line 138
    :cond_0
    sget-object v1, Labzl;->b:Labzl;

    .line 139
    .line 140
    invoke-static {v1}, Labzm;->a(Labzl;)Labzm;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    iput-object v1, v5, Lacma;->d:Labzm;

    .line 145
    .line 146
    :cond_1
    new-instance v1, Laclu;

    .line 147
    .line 148
    invoke-direct {v1, p0, v5}, Laclu;-><init>(Lacmc;Lacma;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v3, v1}, Lacba;->c(Lacbc;)V

    .line 152
    .line 153
    .line 154
    move-object v3, v5

    .line 155
    goto :goto_0

    .line 156
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 157
    .line 158
    const-string v0, "Index is off the end of the address group list"

    .line 159
    .line 160
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    throw p0

    .line 164
    :cond_3
    :goto_0
    iget-object v1, v3, Lacma;->b:Labzl;

    .line 165
    .line 166
    invoke-virtual {v1}, Labzl;->ordinal()I

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    if-eqz v1, :cond_8

    .line 171
    .line 172
    const/4 v2, 0x2

    .line 173
    if-eq v1, v2, :cond_5

    .line 174
    .line 175
    const/4 v0, 0x3

    .line 176
    if-ne v1, v0, :cond_9

    .line 177
    .line 178
    iget-object v0, v3, Lacma;->a:Lacba;

    .line 179
    .line 180
    invoke-virtual {v0}, Lacba;->a()V

    .line 181
    .line 182
    .line 183
    sget-object v0, Labzl;->a:Labzl;

    .line 184
    .line 185
    invoke-virtual {v3, v0}, Lacma;->b(Labzl;)V

    .line 186
    .line 187
    .line 188
    iget-object v1, p0, Lacmc;->n:Labzl;

    .line 189
    .line 190
    sget-object v2, Labzl;->d:Labzl;

    .line 191
    .line 192
    if-ne v1, v2, :cond_4

    .line 193
    .line 194
    iput-object v0, p0, Lacmc;->n:Labzl;

    .line 195
    .line 196
    :cond_4
    invoke-direct {p0}, Lacmc;->k()V

    .line 197
    .line 198
    .line 199
    goto :goto_1

    .line 200
    :cond_5
    iget-boolean v1, p0, Lacmc;->t:Z

    .line 201
    .line 202
    if-nez v1, :cond_6

    .line 203
    .line 204
    invoke-virtual {v0}, Laclx;->e()Z

    .line 205
    .line 206
    .line 207
    invoke-virtual {p0}, Lacbd;->c()V

    .line 208
    .line 209
    .line 210
    goto :goto_1

    .line 211
    :cond_6
    invoke-virtual {v0}, Laclx;->f()Z

    .line 212
    .line 213
    .line 214
    move-result v0

    .line 215
    if-eqz v0, :cond_7

    .line 216
    .line 217
    iget-object v0, v3, Lacma;->a:Lacba;

    .line 218
    .line 219
    invoke-virtual {v0}, Lacba;->a()V

    .line 220
    .line 221
    .line 222
    sget-object v0, Labzl;->a:Labzl;

    .line 223
    .line 224
    invoke-virtual {v3, v0}, Lacma;->b(Labzl;)V

    .line 225
    .line 226
    .line 227
    iget-object v1, p0, Lacmc;->n:Labzl;

    .line 228
    .line 229
    sget-object v2, Labzl;->d:Labzl;

    .line 230
    .line 231
    if-ne v1, v2, :cond_9

    .line 232
    .line 233
    iput-object v0, p0, Lacmc;->n:Labzl;

    .line 234
    .line 235
    goto :goto_1

    .line 236
    :cond_7
    invoke-virtual {p0}, Lacmc;->g()V

    .line 237
    .line 238
    .line 239
    goto :goto_1

    .line 240
    :cond_8
    invoke-direct {p0}, Lacmc;->k()V

    .line 241
    .line 242
    .line 243
    :cond_9
    :goto_1
    return-void
.end method

.method public final d()V
    .locals 7

    .line 1
    sget-object v0, Lacmc;->f:Ljava/util/logging/Logger;

    .line 2
    .line 3
    sget-object v1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 4
    .line 5
    iget-object v6, p0, Lacmc;->j:Ljava/util/Map;

    .line 6
    .line 7
    invoke-interface {v6}, Ljava/util/Map;->size()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object v5

    .line 15
    const-string v3, "shutdown"

    .line 16
    .line 17
    const-string v4, "Shutting down, currently have {} subchannels created"

    .line 18
    .line 19
    const-string v2, "io.grpc.internal.PickFirstLeafLoadBalancer"

    .line 20
    .line 21
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    sget-object v0, Labzl;->e:Labzl;

    .line 25
    .line 26
    iput-object v0, p0, Lacmc;->n:Labzl;

    .line 27
    .line 28
    iput-object v0, p0, Lacmc;->o:Labzl;

    .line 29
    .line 30
    invoke-virtual {p0}, Lacmc;->f()V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lacmc;->s:Lzwy;

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    invoke-virtual {v0}, Lzwy;->a()V

    .line 39
    .line 40
    .line 41
    iput-object v1, p0, Lacmc;->s:Lzwy;

    .line 42
    .line 43
    :cond_0
    iput-object v1, p0, Lacmc;->q:Lacik;

    .line 44
    .line 45
    invoke-interface {v6}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-eqz v0, :cond_1

    .line 58
    .line 59
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    check-cast v0, Lacma;

    .line 64
    .line 65
    iget-object v0, v0, Lacma;->a:Lacba;

    .line 66
    .line 67
    invoke-virtual {v0}, Lacba;->b()V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    invoke-interface {v6}, Ljava/util/Map;->clear()V

    .line 72
    .line 73
    .line 74
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object v0, p0, Lacmc;->r:Lzwy;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lzwy;->a()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lacmc;->r:Lzwy;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final g()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lacmc;->t:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lacmc;->s:Lzwy;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lacmc;->q:Lacik;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lacik;

    .line 14
    .line 15
    invoke-direct {v0}, Lacik;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lacmc;->q:Lacik;

    .line 19
    .line 20
    :cond_0
    invoke-virtual {v0}, Lacik;->a()J

    .line 21
    .line 22
    .line 23
    move-result-wide v2

    .line 24
    iget-object v0, p0, Lacmc;->i:Lacav;

    .line 25
    .line 26
    move-object v1, v0

    .line 27
    invoke-virtual {v1}, Lacav;->c()Lacdm;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    move-object v4, v1

    .line 32
    new-instance v1, Lackb;

    .line 33
    .line 34
    const/4 v5, 0x7

    .line 35
    invoke-direct {v1, p0, v5}, Lackb;-><init>(Lacmc;I)V

    .line 36
    .line 37
    .line 38
    move-object v5, v4

    .line 39
    sget-object v4, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 40
    .line 41
    invoke-virtual {v5}, Lacav;->d()Ljava/util/concurrent/ScheduledExecutorService;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    invoke-virtual/range {v0 .. v5}, Lacdm;->d(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lzwy;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    iput-object v0, p0, Lacmc;->s:Lzwy;

    .line 50
    .line 51
    :cond_1
    return-void
.end method

.method public final h(Labzl;Lacbb;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lacmc;->o:Labzl;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Labzl;->d:Labzl;

    .line 6
    .line 7
    if-eq p1, v0, :cond_1

    .line 8
    .line 9
    sget-object v0, Labzl;->a:Labzl;

    .line 10
    .line 11
    if-eq p1, v0, :cond_1

    .line 12
    .line 13
    :cond_0
    iput-object p1, p0, Lacmc;->o:Labzl;

    .line 14
    .line 15
    iget-object p0, p0, Lacmc;->i:Lacav;

    .line 16
    .line 17
    invoke-virtual {p0, p1, p2}, Lacav;->f(Labzl;Lacbb;)V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final i(Lacma;)V
    .locals 3

    .line 1
    iget-object v0, p1, Lacma;->b:Labzl;

    .line 2
    .line 3
    sget-object v1, Labzl;->b:Labzl;

    .line 4
    .line 5
    if-ne v0, v1, :cond_2

    .line 6
    .line 7
    iget-boolean v0, p0, Lacmc;->p:Z

    .line 8
    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p1}, Lacma;->a()Labzl;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    invoke-virtual {p1}, Lacma;->a()Labzl;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sget-object v1, Labzl;->c:Labzl;

    .line 22
    .line 23
    if-ne v0, v1, :cond_0

    .line 24
    .line 25
    new-instance v0, Lacau;

    .line 26
    .line 27
    iget-object p1, p1, Lacma;->d:Labzm;

    .line 28
    .line 29
    iget-object p1, p1, Labzm;->b:Lacdg;

    .line 30
    .line 31
    invoke-static {p1}, Lacax;->b(Lacdg;)Lacax;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-direct {v0, p1}, Lacau;-><init>(Lacax;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, v1, v0}, Lacmc;->h(Labzl;Lacbb;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    iget-object v0, p0, Lacmc;->o:Labzl;

    .line 43
    .line 44
    if-eq v0, v1, :cond_2

    .line 45
    .line 46
    invoke-virtual {p1}, Lacma;->a()Labzl;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    new-instance v1, Lacau;

    .line 51
    .line 52
    invoke-virtual {p1}, Lacma;->a()Labzl;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    const-string v2, "health check state: "

    .line 61
    .line 62
    invoke-virtual {v2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    invoke-static {p1}, Lacax;->d(Ljava/lang/String;)Lacax;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    invoke-direct {v1, p1}, Lacau;-><init>(Lacax;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {p0, v0, v1}, Lacmc;->h(Labzl;Lacbb;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    new-instance v0, Lacau;

    .line 78
    .line 79
    iget-object p1, p1, Lacma;->a:Lacba;

    .line 80
    .line 81
    invoke-static {p1}, Lacax;->e(Lacba;)Lacax;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    invoke-direct {v0, p1}, Lacau;-><init>(Lacax;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p0, v1, v0}, Lacmc;->h(Labzl;Lacbb;)V

    .line 89
    .line 90
    .line 91
    :cond_2
    :goto_0
    return-void
.end method
