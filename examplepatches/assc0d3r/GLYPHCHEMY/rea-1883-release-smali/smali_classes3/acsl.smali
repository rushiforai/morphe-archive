.class final Lacsl;
.super Lacsh;
.source "PG"


# static fields
.field private static final l:Lacax;


# instance fields
.field private final m:Ljava/util/concurrent/atomic/AtomicInteger;

.field private n:Lacbb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "round_robin connecting: TCP/TLS handshake in progress to child balancers"

    .line 2
    .line 3
    invoke-static {v0}, Lacax;->d(Ljava/lang/String;)Lacax;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lacsl;->l:Lacax;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lacav;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Lacsh;-><init>(Lacav;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 5
    .line 6
    new-instance v0, Ljava/util/Random;

    .line 7
    .line 8
    invoke-direct {v0}, Ljava/util/Random;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/util/Random;->nextInt()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lacsl;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 19
    .line 20
    new-instance p1, Lacau;

    .line 21
    .line 22
    sget-object v0, Lacsl;->l:Lacax;

    .line 23
    .line 24
    invoke-direct {p1, v0}, Lacau;-><init>(Lacax;)V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Lacsl;->n:Lacbb;

    .line 28
    .line 29
    return-void
.end method

.method private final g(Ljava/util/Collection;)Lacbb;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lacsf;

    .line 21
    .line 22
    iget-object v1, v1, Lacsf;->d:Lacbb;

    .line 23
    .line 24
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object p0, p0, Lacsl;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 29
    .line 30
    new-instance p1, Lacsk;

    .line 31
    .line 32
    invoke-direct {p1, v0, p0}, Lacsk;-><init>(Ljava/util/List;Ljava/util/concurrent/atomic/AtomicInteger;)V

    .line 33
    .line 34
    .line 35
    return-object p1
.end method

.method private final h(Labzl;Lacbb;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lacsl;->k:Labzl;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lacsl;->n:Lacbb;

    .line 6
    .line 7
    invoke-virtual {p2, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lacsh;->h:Lacav;

    .line 14
    .line 15
    invoke-virtual {v0, p1, p2}, Lacav;->f(Labzl;Lacbb;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lacsl;->k:Labzl;

    .line 19
    .line 20
    iput-object p2, p0, Lacsl;->n:Lacbb;

    .line 21
    .line 22
    :cond_1
    return-void
.end method


# virtual methods
.method protected final e(Ljava/lang/Object;)Lacsf;
    .locals 2

    .line 1
    iget-object v0, p0, Lacsl;->j:Lacbf;

    .line 2
    .line 3
    new-instance v1, Lacsj;

    .line 4
    .line 5
    invoke-direct {v1, p0, p1, v0}, Lacsj;-><init>(Lacsl;Ljava/lang/Object;Lacat;)V

    .line 6
    .line 7
    .line 8
    return-object v1
.end method

.method protected final f()V
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lacsh;->g:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lacsf;

    .line 23
    .line 24
    iget-object v3, v2, Lacsf;->c:Labzl;

    .line 25
    .line 26
    sget-object v4, Labzl;->b:Labzl;

    .line 27
    .line 28
    if-ne v3, v4, :cond_0

    .line 29
    .line 30
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    :cond_0
    goto :goto_0

    .line 34
    :cond_1
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-eqz v1, :cond_4

    .line 39
    .line 40
    iget-object v0, p0, Lacsh;->g:Ljava/util/List;

    .line 41
    .line 42
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-eqz v1, :cond_3

    .line 51
    .line 52
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    check-cast v1, Lacsf;

    .line 57
    .line 58
    iget-object v1, v1, Lacsf;->c:Labzl;

    .line 59
    .line 60
    sget-object v2, Labzl;->a:Labzl;

    .line 61
    .line 62
    if-eq v1, v2, :cond_2

    .line 63
    .line 64
    sget-object v3, Labzl;->d:Labzl;

    .line 65
    .line 66
    if-eq v1, v3, :cond_2

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_2
    new-instance v0, Lacau;

    .line 70
    .line 71
    sget-object v1, Lacsl;->l:Lacax;

    .line 72
    .line 73
    invoke-direct {v0, v1}, Lacau;-><init>(Lacax;)V

    .line 74
    .line 75
    .line 76
    invoke-direct {p0, v2, v0}, Lacsl;->h(Labzl;Lacbb;)V

    .line 77
    .line 78
    .line 79
    goto :goto_2

    .line 80
    :cond_3
    sget-object v0, Labzl;->c:Labzl;

    .line 81
    .line 82
    iget-object v1, p0, Lacsh;->g:Ljava/util/List;

    .line 83
    .line 84
    invoke-direct {p0, v1}, Lacsl;->g(Ljava/util/Collection;)Lacbb;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    invoke-direct {p0, v0, v1}, Lacsl;->h(Labzl;Lacbb;)V

    .line 89
    .line 90
    .line 91
    goto :goto_2

    .line 92
    :cond_4
    sget-object v1, Labzl;->b:Labzl;

    .line 93
    .line 94
    invoke-direct {p0, v0}, Lacsl;->g(Ljava/util/Collection;)Lacbb;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-direct {p0, v1, v0}, Lacsl;->h(Labzl;Lacbb;)V

    .line 99
    .line 100
    .line 101
    :goto_2
    return-void
.end method
