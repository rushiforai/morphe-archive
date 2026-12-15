.class public final Lchs;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lcig;

.field public final b:Lcjd;

.field public final c:Ljava/util/Map;

.field public final d:Ljava/util/concurrent/locks/ReentrantLock;

.field public final e:Ljava/util/concurrent/atomic/AtomicInteger;

.field public final f:Lacxh;

.field public final g:Lacxh;

.field public final h:Ljava/lang/Object;

.field public i:Lbov;

.field private final j:Ljava/util/Map;

.field private final k:Ljava/util/Map;

.field private final l:[Ljava/lang/String;


# direct methods
.method public varargs constructor <init>(Lcig;Ljava/util/Map;Ljava/util/Map;[Ljava/lang/String;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lchs;->a:Lcig;

    .line 5
    .line 6
    iput-object p2, p0, Lchs;->j:Ljava/util/Map;

    .line 7
    .line 8
    iput-object p3, p0, Lchs;->k:Ljava/util/Map;

    .line 9
    .line 10
    iput-object p4, p0, Lchs;->l:[Ljava/lang/String;

    .line 11
    .line 12
    new-instance v0, Lcjd;

    .line 13
    .line 14
    iget-boolean v5, p1, Lcig;->i:Z

    .line 15
    .line 16
    new-instance v6, Lchr;

    .line 17
    .line 18
    const/4 v7, 0x0

    .line 19
    invoke-direct {v6, p0, v7}, Lchr;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    move-object v1, p1

    .line 23
    move-object v2, p2

    .line 24
    move-object v3, p3

    .line 25
    move-object v4, p4

    .line 26
    invoke-direct/range {v0 .. v6}, Lcjd;-><init>(Lcig;Ljava/util/Map;Ljava/util/Map;[Ljava/lang/String;ZLacxs;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lchs;->b:Lcjd;

    .line 30
    .line 31
    new-instance p1, Ljava/util/LinkedHashMap;

    .line 32
    .line 33
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object p1, p0, Lchs;->c:Ljava/util/Map;

    .line 37
    .line 38
    new-instance p1, Ljava/util/concurrent/locks/ReentrantLock;

    .line 39
    .line 40
    invoke-direct {p1}, Ljava/util/concurrent/locks/ReentrantLock;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object p1, p0, Lchs;->d:Ljava/util/concurrent/locks/ReentrantLock;

    .line 44
    .line 45
    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 46
    .line 47
    invoke-direct {p1, v7}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 48
    .line 49
    .line 50
    iput-object p1, p0, Lchs;->e:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 51
    .line 52
    new-instance p1, Lchp;

    .line 53
    .line 54
    const/4 p2, 0x1

    .line 55
    invoke-direct {p1, p2}, Lchp;-><init>(I)V

    .line 56
    .line 57
    .line 58
    iput-object p1, p0, Lchs;->f:Lacxh;

    .line 59
    .line 60
    new-instance p1, Lchp;

    .line 61
    .line 62
    invoke-direct {p1, v7}, Lchp;-><init>(I)V

    .line 63
    .line 64
    .line 65
    iput-object p1, p0, Lchs;->g:Lacxh;

    .line 66
    .line 67
    new-instance p1, Ljava/util/IdentityHashMap;

    .line 68
    .line 69
    invoke-direct {p1}, Ljava/util/IdentityHashMap;-><init>()V

    .line 70
    .line 71
    .line 72
    invoke-static {p1}, Ljava/util/Collections;->newSetFromMap(Ljava/util/Map;)Ljava/util/Set;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    const-string p2, "newSetFromMap(...)"

    .line 77
    .line 78
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    new-instance p1, Ljava/lang/Object;

    .line 82
    .line 83
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 84
    .line 85
    .line 86
    iput-object p1, p0, Lchs;->h:Ljava/lang/Object;

    .line 87
    .line 88
    new-instance p1, Lmm;

    .line 89
    .line 90
    const/4 p2, 0x6

    .line 91
    invoke-direct {p1, p0, p2}, Lmm;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    iput-object p1, v0, Lcjd;->d:Lacxh;

    .line 95
    .line 96
    return-void
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lchs;->b:Lcjd;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lcjd;->e(Lacvx;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lacwf;->a:Lacwf;

    .line 8
    .line 9
    if-eq p0, p1, :cond_0

    .line 10
    .line 11
    sget-object p0, Lactx;->a:Lactx;

    .line 12
    .line 13
    :cond_0
    return-object p0
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lchs;->b:Lcjd;

    .line 2
    .line 3
    iget-object v1, p0, Lchs;->f:Lacxh;

    .line 4
    .line 5
    iget-object p0, p0, Lchs;->g:Lacxh;

    .line 6
    .line 7
    invoke-virtual {v0, v1, p0}, Lcjd;->g(Lacxh;Lacxh;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method
