.class public final Lxg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwu;


# static fields
.field public static final j:Ladby;

.field public static final k:Ladby;

.field public static final l:Ladby;


# instance fields
.field public final a:Lactd;

.field public final b:Lactd;

.field public final c:Lactd;

.field public final d:Lsw;

.field public final e:Lactd;

.field public final f:Lalb;

.field public final g:Lactd;

.field public volatile h:Z

.field public final i:Ljava/util/Map;

.field public final m:Laalt;

.field private final n:Lacth;

.field private final o:Lacth;

.field private final p:Lacth;

.field private final q:Lacth;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Labj;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x6

    .line 6
    invoke-direct {v0, v1, v2, v3}, Labj;-><init>(ILadco;I)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sput-object v0, Lxg;->j:Ladby;

    .line 14
    .line 15
    new-instance v0, Labj;

    .line 16
    .line 17
    const/4 v1, 0x2

    .line 18
    invoke-direct {v0, v1, v2, v3}, Labj;-><init>(ILadco;I)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lxg;->k:Ladby;

    .line 26
    .line 27
    new-instance v0, Ladby;

    .line 28
    .line 29
    invoke-direct {v0}, Ladby;-><init>()V

    .line 30
    .line 31
    .line 32
    invoke-interface {v0, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 33
    .line 34
    .line 35
    sput-object v0, Lxg;->l:Ladby;

    .line 36
    .line 37
    return-void
.end method

.method public constructor <init>(Lactd;Lactd;Lactd;Lsw;Lactd;Laalt;Lalb;Lactd;)V
    .locals 1

    .line 1
    const-string v0, "useCaseCameraContext"

    .line 2
    .line 3
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "threads"

    .line 7
    .line 8
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lxg;->a:Lactd;

    .line 15
    .line 16
    iput-object p2, p0, Lxg;->b:Lactd;

    .line 17
    .line 18
    iput-object p3, p0, Lxg;->c:Lactd;

    .line 19
    .line 20
    iput-object p4, p0, Lxg;->d:Lsw;

    .line 21
    .line 22
    iput-object p5, p0, Lxg;->e:Lactd;

    .line 23
    .line 24
    iput-object p6, p0, Lxg;->m:Laalt;

    .line 25
    .line 26
    iput-object p7, p0, Lxg;->f:Lalb;

    .line 27
    .line 28
    iput-object p8, p0, Lxg;->g:Lactd;

    .line 29
    .line 30
    const-string p1, "CXCP"

    .line 31
    .line 32
    const/4 p2, 0x3

    .line 33
    invoke-static {p1, p2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    if-eqz p1, :cond_0

    .line 38
    .line 39
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    :cond_0
    new-instance p1, Lsu;

    .line 43
    .line 44
    const/4 p2, 0x7

    .line 45
    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    new-instance p2, Lacto;

    .line 49
    .line 50
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 51
    .line 52
    .line 53
    iput-object p2, p0, Lxg;->n:Lacth;

    .line 54
    .line 55
    new-instance p1, Lsu;

    .line 56
    .line 57
    const/16 p2, 0x8

    .line 58
    .line 59
    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    new-instance p2, Lacto;

    .line 63
    .line 64
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 65
    .line 66
    .line 67
    iput-object p2, p0, Lxg;->o:Lacth;

    .line 68
    .line 69
    new-instance p1, Lsu;

    .line 70
    .line 71
    const/16 p2, 0x9

    .line 72
    .line 73
    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    new-instance p2, Lacto;

    .line 77
    .line 78
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 79
    .line 80
    .line 81
    iput-object p2, p0, Lxg;->p:Lacth;

    .line 82
    .line 83
    new-instance p1, Lsu;

    .line 84
    .line 85
    const/16 p2, 0xa

    .line 86
    .line 87
    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    .line 88
    .line 89
    .line 90
    new-instance p2, Lacto;

    .line 91
    .line 92
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 93
    .line 94
    .line 95
    iput-object p2, p0, Lxg;->q:Lacth;

    .line 96
    .line 97
    new-instance p1, Ljava/util/LinkedHashMap;

    .line 98
    .line 99
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 100
    .line 101
    .line 102
    iput-object p1, p0, Lxg;->i:Ljava/util/Map;

    .line 103
    .line 104
    return-void
.end method

.method public static final q(ILjava/lang/String;I)Ljava/util/List;
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(I)V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    :goto_0
    if-ge v1, p0, :cond_0

    .line 8
    .line 9
    new-instance v2, Ladby;

    .line 10
    .line 11
    invoke-direct {v2}, Ladby;-><init>()V

    .line 12
    .line 13
    .line 14
    new-instance v3, Lamf;

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    invoke-direct {v3, p2, p1, v4}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v2, v3}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    add-int/lit8 v1, v1, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    return-object v0
.end method

.method public static final r(Ljava/util/Map;)Lww;
    .locals 5

    .line 1
    new-instance v0, Lww;

    .line 2
    .line 3
    new-instance v1, Labh;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    invoke-direct {v1, v2}, Labh;-><init>(I)V

    .line 7
    .line 8
    .line 9
    const/4 v2, 0x7

    .line 10
    invoke-direct {v0, v1, v2}, Lww;-><init>(Labh;I)V

    .line 11
    .line 12
    .line 13
    sget-object v1, Lwt;->d:Lacwt;

    .line 14
    .line 15
    new-instance v2, Lacub;

    .line 16
    .line 17
    check-cast v1, Lacue;

    .line 18
    .line 19
    invoke-direct {v2, v1}, Lacub;-><init>(Lacue;)V

    .line 20
    .line 21
    .line 22
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Lwt;

    .line 33
    .line 34
    invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Lww;

    .line 39
    .line 40
    if-eqz v1, :cond_0

    .line 41
    .line 42
    iget-object v3, v0, Lww;->a:Lsx;

    .line 43
    .line 44
    iget-object v4, v1, Lww;->a:Lsx;

    .line 45
    .line 46
    iget-object v4, v4, Lsx;->a:Larz;

    .line 47
    .line 48
    invoke-virtual {v3, v4}, Lsx;->b(Laqz;)V

    .line 49
    .line 50
    .line 51
    iget-object v3, v0, Lww;->b:Ljava/util/Map;

    .line 52
    .line 53
    iget-object v4, v1, Lww;->b:Ljava/util/Map;

    .line 54
    .line 55
    invoke-interface {v3, v4}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 56
    .line 57
    .line 58
    iget-object v3, v0, Lww;->c:Ljava/util/Set;

    .line 59
    .line 60
    iget-object v4, v1, Lww;->c:Ljava/util/Set;

    .line 61
    .line 62
    invoke-interface {v3, v4}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 63
    .line 64
    .line 65
    iget-object v1, v1, Lww;->d:Labh;

    .line 66
    .line 67
    if-eqz v1, :cond_0

    .line 68
    .line 69
    new-instance v3, Labh;

    .line 70
    .line 71
    iget v1, v1, Labh;->a:I

    .line 72
    .line 73
    invoke-direct {v3, v1}, Labh;-><init>(I)V

    .line 74
    .line 75
    .line 76
    iput-object v3, v0, Lww;->d:Labh;

    .line 77
    .line 78
    :cond_0
    goto :goto_0

    .line 79
    :cond_1
    return-object v0
.end method

.method public static final s(Lww;)Latg;
    .locals 3

    .line 1
    iget-object p0, p0, Lww;->b:Ljava/util/Map;

    .line 2
    .line 3
    invoke-static {}, Latg;->d()Latg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Ljava/util/Map$Entry;

    .line 26
    .line 27
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Ljava/lang/String;

    .line 32
    .line 33
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {v0, v2, v1}, Latg;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    return-object v0
.end method

.method private final t(Lahe;Lacxs;)Ladco;
    .locals 5

    .line 1
    const/4 v0, 0x4

    .line 2
    const/4 v1, 0x1

    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Lxg;->m:Laalt;

    .line 6
    .line 7
    const-string v2, "<this>"

    .line 8
    .line 9
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1}, Laalt;->i()Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-eq v1, p1, :cond_0

    .line 17
    .line 18
    move v0, v1

    .line 19
    :cond_0
    iget-object p0, p0, Lxg;->m:Laalt;

    .line 20
    .line 21
    new-instance p1, Ladby;

    .line 22
    .line 23
    invoke-direct {p1}, Ladby;-><init>()V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Laalt;->b:Ljava/lang/Object;

    .line 27
    .line 28
    new-instance v2, Lwi;

    .line 29
    .line 30
    const/4 v3, 0x2

    .line 31
    const/4 v4, 0x0

    .line 32
    invoke-direct {v2, p2, p1, v4, v3}, Lwi;-><init>(Lacxs;Ladby;Lacvx;I)V

    .line 33
    .line 34
    .line 35
    invoke-static {p0, v4, v0, v2, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    new-instance p2, Lxr;

    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    invoke-direct {p2, p1, v0}, Lxr;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-interface {p0, p2}, Ladds;->z(Lacxs;)V

    .line 46
    .line 47
    .line 48
    return-object p1
.end method


# virtual methods
.method public final a()Lti;
    .locals 0

    .line 1
    iget-object p0, p0, Lxg;->n:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lti;

    .line 8
    .line 9
    return-object p0
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lxg;->p:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lxq;

    .line 8
    .line 9
    invoke-static {p0, p1}, Lxq;->a(Lxq;Lacvx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final c(Ljava/util/List;III)Ljava/util/List;
    .locals 11

    .line 1
    iget-boolean v0, p0, Lxg;->h:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Lxg;->m:Laalt;

    .line 7
    .line 8
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    new-instance v4, Ljava/util/ArrayList;

    .line 13
    .line 14
    invoke-direct {v4, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 15
    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    :goto_0
    if-ge v3, v2, :cond_0

    .line 19
    .line 20
    new-instance v5, Ladby;

    .line 21
    .line 22
    invoke-direct {v5}, Ladby;-><init>()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v4, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    add-int/lit8 v3, v3, 0x1

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 32
    .line 33
    new-instance v3, Lwy;

    .line 34
    .line 35
    const/4 v5, 0x0

    .line 36
    move-object v6, p0

    .line 37
    move-object v7, p1

    .line 38
    move v8, p2

    .line 39
    move v9, p3

    .line 40
    move v10, p4

    .line 41
    invoke-direct/range {v3 .. v10}, Lwy;-><init>(Ljava/util/List;Lacvx;Lxg;Ljava/util/List;III)V

    .line 42
    .line 43
    .line 44
    const/4 p0, 0x1

    .line 45
    invoke-static {v0, v1, p0, v3, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 46
    .line 47
    .line 48
    move-object v1, v4

    .line 49
    goto :goto_1

    .line 50
    :cond_1
    move-object v7, p1

    .line 51
    :goto_1
    if-nez v1, :cond_2

    .line 52
    .line 53
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    const-string p1, "Capture request is cancelled on closed CameraGraph"

    .line 58
    .line 59
    const/4 p2, 0x3

    .line 60
    invoke-static {p0, p1, p2}, Lxg;->q(ILjava/lang/String;I)Ljava/util/List;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    :cond_2
    return-object v1
.end method

.method public final d(Ljava/util/List;Ljava/util/List;Ljava/util/List;)Ladco;
    .locals 8

    .line 1
    iget-boolean v0, p0, Lxg;->h:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    new-instance v2, Lwx;

    .line 7
    .line 8
    const/4 v7, 0x0

    .line 9
    move-object v3, p0

    .line 10
    move-object v4, p1

    .line 11
    move-object v5, p2

    .line 12
    move-object v6, p3

    .line 13
    invoke-direct/range {v2 .. v7}, Lwx;-><init>(Lxg;Ljava/util/List;Ljava/util/List;Ljava/util/List;Lacvx;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {v3, v1, v2}, Lxg;->t(Lahe;Lacxs;)Ladco;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    :cond_0
    if-nez v1, :cond_1

    .line 21
    .line 22
    sget-object v1, Lxg;->j:Ladby;

    .line 23
    .line 24
    :cond_1
    return-object v1
.end method

.method public final e(Ljava/util/List;Lwt;)Ladco;
    .locals 2

    .line 1
    const-string v0, "keys"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lxg;->h:Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lwz;

    .line 12
    .line 13
    invoke-direct {v0, p0, p2, p1, v1}, Lwz;-><init>(Lxg;Lwt;Ljava/util/List;Lacvx;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0, v1, v0}, Lxg;->t(Lahe;Lacxs;)Ladco;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    :cond_0
    if-nez v1, :cond_1

    .line 21
    .line 22
    sget-object v1, Lxg;->l:Ladby;

    .line 23
    .line 24
    :cond_1
    return-object v1
.end method

.method public final f(Ljava/util/Map;Lwt;Laqy;)Ladco;
    .locals 1

    .line 1
    const-string v0, "values"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "optionPriority"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p0, p1, p2, p3, v0}, Lxg;->j(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final g(Laqz;Ljava/util/Map;Ljava/util/Set;)Ladco;
    .locals 8

    .line 1
    const-string v0, "tags"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "listeners"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-boolean v0, p0, Lxg;->h:Z

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    new-instance v2, Lxe;

    .line 17
    .line 18
    const/4 v7, 0x0

    .line 19
    move-object v5, p0

    .line 20
    move-object v3, p1

    .line 21
    move-object v6, p2

    .line 22
    move-object v4, p3

    .line 23
    invoke-direct/range {v2 .. v7}, Lxe;-><init>(Laqz;Ljava/util/Set;Lxg;Ljava/util/Map;Lacvx;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {v5, v1, v2}, Lxg;->t(Lahe;Lacxs;)Ladco;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    :cond_0
    if-nez v1, :cond_1

    .line 31
    .line 32
    sget-object v1, Lxg;->l:Ladby;

    .line 33
    .line 34
    :cond_1
    return-object v1
.end method

.method public final h(ZLjava/util/Collection;)Ladco;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lxg;->h:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    new-instance v0, Lxf;

    .line 7
    .line 8
    invoke-direct {v0, p0, p2, p1, v1}, Lxf;-><init>(Lxg;Ljava/util/Collection;ZLacvx;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, v1, v0}, Lxg;->t(Lahe;Lacxs;)Ladco;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    :cond_0
    if-nez v1, :cond_1

    .line 16
    .line 17
    sget-object v1, Lxg;->l:Ladby;

    .line 18
    .line 19
    :cond_1
    return-object v1
.end method

.method public final i()V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lxg;->h:Z

    .line 3
    .line 4
    const-string v1, "CXCP"

    .line 5
    .line 6
    const/4 v2, 0x3

    .line 7
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lxg;->o()Lxk;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    iget-object v1, p0, Lxk;->a:Ljava/lang/Object;

    .line 15
    .line 16
    monitor-enter v1

    .line 17
    :try_start_0
    iput-boolean v0, p0, Lxk;->d:Z

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-boolean v0, p0, Lxk;->c:Z

    .line 21
    .line 22
    iput-boolean v0, p0, Lxk;->e:Z

    .line 23
    .line 24
    invoke-virtual {p0}, Lxk;->a()Ljava/util/List;

    .line 25
    .line 26
    .line 27
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    monitor-exit v1

    .line 29
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Ladby;

    .line 44
    .line 45
    new-instance v1, Ljava/util/concurrent/CancellationException;

    .line 46
    .line 47
    const-string v2, "UseCaseCameraState closed"

    .line 48
    .line 49
    invoke-direct {v1, v2}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0, v1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_0
    return-void

    .line 57
    :catchall_0
    move-exception p0

    .line 58
    monitor-exit v1

    .line 59
    throw p0
.end method

.method public final j(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;
    .locals 7

    .line 1
    const-string v0, "values"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "optionPriority"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-boolean v0, p0, Lxg;->h:Z

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    new-instance v0, Lxa;

    .line 16
    .line 17
    const/4 v6, 0x0

    .line 18
    move-object v1, p0

    .line 19
    move-object v3, p1

    .line 20
    move-object v2, p2

    .line 21
    move-object v4, p3

    .line 22
    move-object v5, p4

    .line 23
    invoke-direct/range {v0 .. v6}, Lxa;-><init>(Lxg;Lwt;Ljava/util/Map;Laqy;Lahe;Lacvx;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {v1, v5, v0}, Lxg;->t(Lahe;Lacxs;)Ladco;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 p0, 0x0

    .line 32
    :goto_0
    if-nez p0, :cond_1

    .line 33
    .line 34
    sget-object p0, Lxg;->l:Ladby;

    .line 35
    .line 36
    :cond_1
    return-object p0
.end method

.method public final k(ILahe;)Ladco;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lxg;->h:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    new-instance v0, Lxc;

    .line 7
    .line 8
    invoke-direct {v0, p2, p1, p0, v1}, Lxc;-><init>(Lahe;ILxg;Lacvx;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p2, v0}, Lxg;->t(Lahe;Lacxs;)Ladco;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    :cond_0
    if-nez v1, :cond_1

    .line 16
    .line 17
    sget-object v1, Lxg;->j:Ladby;

    .line 18
    .line 19
    :cond_1
    return-object v1
.end method

.method public final l(Lahe;)Ladco;
    .locals 3

    .line 1
    iget-boolean v0, p0, Lxg;->h:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    new-instance v0, Lcih;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    invoke-direct {v0, p1, p0, v1, v2}, Lcih;-><init>(Lahe;Lxg;Lacvx;I)V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0, p1, v0}, Lxg;->t(Lahe;Lacxs;)Ladco;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    :cond_0
    if-nez v1, :cond_1

    .line 17
    .line 18
    sget-object v1, Lxg;->j:Ladby;

    .line 19
    .line 20
    :cond_1
    return-object v1
.end method

.method public final m(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;
    .locals 8

    .line 1
    const-string v0, "optionPriority"

    .line 2
    .line 3
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lxg;->h:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    sget-object p0, Lxg;->l:Ladby;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    if-nez p4, :cond_1

    .line 14
    .line 15
    iget-object v0, p0, Lxg;->m:Laalt;

    .line 16
    .line 17
    invoke-virtual {v0}, Laalt;->i()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {p0}, Ljava/lang/Thread;->getName()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 36
    .line 37
    const-string p2, "Thread check failed: This method must be called from the UseCaseThreads sequential scope. Current thread: "

    .line 38
    .line 39
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    throw p1

    .line 47
    :cond_1
    iget-object v0, p0, Lxg;->m:Laalt;

    .line 48
    .line 49
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 50
    .line 51
    new-instance v1, Lxd;

    .line 52
    .line 53
    const/4 v7, 0x0

    .line 54
    move-object v2, p0

    .line 55
    move-object v4, p1

    .line 56
    move-object v3, p2

    .line 57
    move-object v5, p3

    .line 58
    move-object v6, p4

    .line 59
    invoke-direct/range {v1 .. v7}, Lxd;-><init>(Lxg;Lwt;Ljava/util/Map;Laqy;Lahe;Lacvx;)V

    .line 60
    .line 61
    .line 62
    const/4 p0, 0x1

    .line 63
    const/4 p1, 0x0

    .line 64
    const/4 p2, 0x4

    .line 65
    invoke-static {v0, p1, p2, v1, p0}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    :goto_0
    return-object p0
.end method

.method public final n()Lwb;
    .locals 0

    .line 1
    iget-object p0, p0, Lxg;->o:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lwb;

    .line 8
    .line 9
    return-object p0
.end method

.method public final o()Lxk;
    .locals 0

    .line 1
    iget-object p0, p0, Lxg;->q:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lxk;

    .line 8
    .line 9
    return-object p0
.end method

.method public final p(Lwt;Ljava/util/Map;Laqy;Lahe;Lacvx;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    move-object/from16 v3, p5

    .line 8
    .line 9
    instance-of v4, v3, Lxb;

    .line 10
    .line 11
    if-eqz v4, :cond_0

    .line 12
    .line 13
    move-object v4, v3

    .line 14
    check-cast v4, Lxb;

    .line 15
    .line 16
    iget v5, v4, Lxb;->d:I

    .line 17
    .line 18
    const/high16 v6, -0x80000000

    .line 19
    .line 20
    and-int v7, v5, v6

    .line 21
    .line 22
    if-eqz v7, :cond_0

    .line 23
    .line 24
    sub-int/2addr v5, v6

    .line 25
    iput v5, v4, Lxb;->d:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    new-instance v4, Lxb;

    .line 29
    .line 30
    invoke-direct {v4, v0, v3}, Lxb;-><init>(Lxg;Lacvx;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    iget-object v3, v4, Lxb;->b:Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v5, Lacwf;->a:Lacwf;

    .line 36
    .line 37
    iget v6, v4, Lxb;->d:I

    .line 38
    .line 39
    const/4 v7, 0x1

    .line 40
    if-eqz v6, :cond_2

    .line 41
    .line 42
    if-ne v6, v7, :cond_1

    .line 43
    .line 44
    iget-object v0, v4, Lxb;->a:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    move-object v5, v0

    .line 50
    goto/16 :goto_3

    .line 51
    .line 52
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 53
    .line 54
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 55
    .line 56
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw v0

    .line 60
    :cond_2
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    const-string v3, "CXCP"

    .line 64
    .line 65
    const/4 v6, 0x3

    .line 66
    invoke-static {v3, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    if-eqz v3, :cond_3

    .line 71
    .line 72
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    invoke-static/range {p2 .. p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    :cond_3
    iget-boolean v3, v0, Lxg;->h:Z

    .line 82
    .line 83
    const/4 v6, 0x0

    .line 84
    if-nez v3, :cond_c

    .line 85
    .line 86
    new-instance v3, Lacyx;

    .line 87
    .line 88
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 89
    .line 90
    .line 91
    new-instance v8, Lacyx;

    .line 92
    .line 93
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 94
    .line 95
    .line 96
    new-instance v9, Lacyx;

    .line 97
    .line 98
    invoke-direct {v9}, Ljava/lang/Object;-><init>()V

    .line 99
    .line 100
    .line 101
    iget-object v10, v0, Lxg;->i:Ljava/util/Map;

    .line 102
    .line 103
    monitor-enter v10

    .line 104
    :try_start_0
    invoke-interface {v10, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v11

    .line 108
    if-nez v11, :cond_4

    .line 109
    .line 110
    new-instance v11, Lww;

    .line 111
    .line 112
    const/16 v12, 0xf

    .line 113
    .line 114
    invoke-direct {v11, v6, v12}, Lww;-><init>(Labh;I)V

    .line 115
    .line 116
    .line 117
    invoke-interface {v10, v1, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    :cond_4
    check-cast v11, Lww;

    .line 121
    .line 122
    new-instance v6, Lsx;

    .line 123
    .line 124
    invoke-direct {v6}, Lsx;-><init>()V

    .line 125
    .line 126
    .line 127
    iget-object v12, v11, Lww;->a:Lsx;

    .line 128
    .line 129
    iget-object v12, v12, Lsx;->a:Larz;

    .line 130
    .line 131
    invoke-virtual {v6, v12}, Lsx;->b(Laqz;)V

    .line 132
    .line 133
    .line 134
    const-string v12, "values"

    .line 135
    .line 136
    move-object/from16 v13, p2

    .line 137
    .line 138
    invoke-static {v13, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    const-string v12, "priority"

    .line 142
    .line 143
    invoke-static {v2, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    invoke-interface {v13}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 147
    .line 148
    .line 149
    move-result-object v12

    .line 150
    invoke-interface {v12}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 151
    .line 152
    .line 153
    move-result-object v12

    .line 154
    :goto_1
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 155
    .line 156
    .line 157
    move-result v13

    .line 158
    if-eqz v13, :cond_5

    .line 159
    .line 160
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v13

    .line 164
    check-cast v13, Ljava/util/Map$Entry;

    .line 165
    .line 166
    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v14

    .line 170
    check-cast v14, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 171
    .line 172
    invoke-interface {v13}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v13

    .line 176
    invoke-static {v14}, La;->bN(Landroid/hardware/camera2/CaptureRequest$Key;)Laqw;

    .line 177
    .line 178
    .line 179
    move-result-object v14

    .line 180
    iget-object v15, v6, Lsx;->a:Larz;

    .line 181
    .line 182
    invoke-virtual {v15, v14, v2, v13}, Larz;->d(Laqw;Laqy;Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    goto :goto_1

    .line 186
    :cond_5
    iget-object v2, v11, Lww;->b:Ljava/util/Map;

    .line 187
    .line 188
    invoke-static {v2}, Lzws;->ag(Ljava/util/Map;)Ljava/util/Map;

    .line 189
    .line 190
    .line 191
    move-result-object v2

    .line 192
    iget-object v12, v11, Lww;->c:Ljava/util/Set;

    .line 193
    .line 194
    invoke-static {v12}, Lzws;->bi(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 195
    .line 196
    .line 197
    move-result-object v12

    .line 198
    invoke-static {v11, v6, v2, v12}, Lww;->a(Lww;Lsx;Ljava/util/Map;Ljava/util/Set;)Lww;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    invoke-interface {v10, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    invoke-static {v10}, Lxg;->r(Ljava/util/Map;)Lww;

    .line 206
    .line 207
    .line 208
    move-result-object v1

    .line 209
    iget-object v2, v1, Lww;->a:Lsx;

    .line 210
    .line 211
    invoke-virtual {v2}, Lsx;->a()Lsy;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    invoke-static {v2}, La;->bO(Laqz;)Ljava/util/Map;

    .line 216
    .line 217
    .line 218
    move-result-object v2

    .line 219
    iput-object v2, v3, Lacyx;->a:Ljava/lang/Object;

    .line 220
    .line 221
    iget-object v2, v1, Lww;->d:Labh;

    .line 222
    .line 223
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    iget v2, v2, Labh;->a:I

    .line 227
    .line 228
    const/4 v6, -0x1

    .line 229
    if-eq v2, v6, :cond_6

    .line 230
    .line 231
    iget-object v2, v1, Lww;->d:Labh;

    .line 232
    .line 233
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    iget v2, v2, Labh;->a:I

    .line 237
    .line 238
    goto :goto_2

    .line 239
    :cond_6
    move v2, v7

    .line 240
    :goto_2
    invoke-virtual {v0}, Lxg;->a()Lti;

    .line 241
    .line 242
    .line 243
    move-result-object v6

    .line 244
    invoke-interface {v6, v2}, Lti;->b(I)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {v0}, Lxg;->n()Lwb;

    .line 248
    .line 249
    .line 250
    move-result-object v6

    .line 251
    if-eqz v6, :cond_7

    .line 252
    .line 253
    invoke-virtual {v6}, Lwb;->e()I

    .line 254
    .line 255
    .line 256
    move-result v6

    .line 257
    if-eq v6, v2, :cond_8

    .line 258
    .line 259
    :cond_7
    new-instance v6, Ljava/lang/Integer;

    .line 260
    .line 261
    invoke-direct {v6, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 262
    .line 263
    .line 264
    iput-object v6, v9, Lacyx;->a:Ljava/lang/Object;

    .line 265
    .line 266
    :cond_8
    invoke-virtual {v0}, Lxg;->o()Lxk;

    .line 267
    .line 268
    .line 269
    move-result-object v11

    .line 270
    iget-object v6, v3, Lacyx;->a:Ljava/lang/Object;

    .line 271
    .line 272
    move-object v12, v6

    .line 273
    check-cast v12, Ljava/util/Map;

    .line 274
    .line 275
    sget-object v6, Lwl;->a:Laka;

    .line 276
    .line 277
    invoke-static {v1}, Lxg;->s(Lww;)Latg;

    .line 278
    .line 279
    .line 280
    move-result-object v13

    .line 281
    new-instance v14, Lactk;

    .line 282
    .line 283
    invoke-direct {v14, v6, v13}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 284
    .line 285
    .line 286
    invoke-static {v14}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 287
    .line 288
    .line 289
    move-result-object v13

    .line 290
    new-instance v15, Labh;

    .line 291
    .line 292
    invoke-direct {v15, v2}, Labh;-><init>(I)V

    .line 293
    .line 294
    .line 295
    iget-object v1, v1, Lww;->c:Ljava/util/Set;

    .line 296
    .line 297
    const/4 v14, 0x0

    .line 298
    move-object/from16 v17, p4

    .line 299
    .line 300
    move-object/from16 v16, v1

    .line 301
    .line 302
    invoke-virtual/range {v11 .. v17}, Lxk;->c(Ljava/util/Map;Ljava/util/Map;Ljava/util/Set;Labh;Ljava/util/Set;Lahe;)Lactk;

    .line 303
    .line 304
    .line 305
    move-result-object v1

    .line 306
    iput-object v1, v8, Lacyx;->a:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 307
    .line 308
    monitor-exit v10

    .line 309
    iget-object v1, v9, Lacyx;->a:Ljava/lang/Object;

    .line 310
    .line 311
    if-eqz v1, :cond_9

    .line 312
    .line 313
    invoke-virtual {v0}, Lxg;->n()Lwb;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    if-eqz v1, :cond_9

    .line 318
    .line 319
    iget-object v2, v9, Lacyx;->a:Ljava/lang/Object;

    .line 320
    .line 321
    check-cast v2, Ljava/lang/Number;

    .line 322
    .line 323
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 324
    .line 325
    .line 326
    move-result v2

    .line 327
    invoke-virtual {v1, v2}, Lwb;->j(I)V

    .line 328
    .line 329
    .line 330
    :cond_9
    iget-object v1, v0, Lxg;->f:Lalb;

    .line 331
    .line 332
    invoke-static {v1}, Lyc;->a(Lalb;)Lyb;

    .line 333
    .line 334
    .line 335
    move-result-object v1

    .line 336
    if-eqz v1, :cond_a

    .line 337
    .line 338
    iget-object v2, v3, Lacyx;->a:Ljava/lang/Object;

    .line 339
    .line 340
    check-cast v2, Ljava/util/Map;

    .line 341
    .line 342
    invoke-static {v2}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    .line 343
    .line 344
    .line 345
    move-result-object v2

    .line 346
    invoke-static {v1, v2}, Lyc;->b(Lyb;Ljava/util/Map;)V

    .line 347
    .line 348
    .line 349
    :cond_a
    iget-object v1, v8, Lacyx;->a:Ljava/lang/Object;

    .line 350
    .line 351
    check-cast v1, Lactk;

    .line 352
    .line 353
    iget-object v2, v1, Lactk;->a:Ljava/lang/Object;

    .line 354
    .line 355
    check-cast v2, Ladco;

    .line 356
    .line 357
    iget-object v1, v1, Lactk;->b:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast v1, Ljava/lang/Boolean;

    .line 360
    .line 361
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 362
    .line 363
    .line 364
    move-result v1

    .line 365
    if-eqz v1, :cond_b

    .line 366
    .line 367
    invoke-virtual {v0}, Lxg;->o()Lxk;

    .line 368
    .line 369
    .line 370
    move-result-object v0

    .line 371
    iput-object v2, v4, Lxb;->a:Ljava/lang/Object;

    .line 372
    .line 373
    iput v7, v4, Lxb;->d:I

    .line 374
    .line 375
    move-object/from16 v1, p4

    .line 376
    .line 377
    invoke-virtual {v0, v1, v4}, Lxk;->b(Lahe;Lacvx;)Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    if-eq v0, v5, :cond_d

    .line 382
    .line 383
    :cond_b
    move-object v5, v2

    .line 384
    goto :goto_3

    .line 385
    :catchall_0
    move-exception v0

    .line 386
    monitor-exit v10

    .line 387
    throw v0

    .line 388
    :cond_c
    move-object v5, v6

    .line 389
    :goto_3
    if-nez v5, :cond_d

    .line 390
    .line 391
    sget-object v5, Lxg;->l:Ladby;

    .line 392
    .line 393
    :cond_d
    return-object v5
.end method
