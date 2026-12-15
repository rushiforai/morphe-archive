.class public final Layb;
.super Larj;
.source "PG"


# instance fields
.field public final a:Lacjv;

.field private final c:Lapz;


# direct methods
.method public constructor <init>(Lapz;Lacjv;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Larj;-><init>(Lapz;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Layb;->c:Lapz;

    .line 5
    .line 6
    iput-object p2, p0, Layb;->a:Lacjv;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final c(Ljava/util/List;II)Lycb;
    .locals 3

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result p3

    .line 5
    const/4 v0, 0x0

    .line 6
    const/4 v1, 0x1

    .line 7
    if-ne p3, v1, :cond_0

    .line 8
    .line 9
    move p3, v1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move p3, v0

    .line 12
    :goto_0
    const-string v2, "Only support one capture config."

    .line 13
    .line 14
    invoke-static {p3, v2}, Lbou;->h(ZLjava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    iget-object p3, p0, Layb;->c:Lapz;

    .line 18
    .line 19
    check-cast p3, Lape;

    .line 20
    .line 21
    invoke-virtual {p3}, Lape;->k()V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, p2}, Larj;->j(I)Lycb;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-static {p2}, Laux;->a(Lycb;)Laux;

    .line 29
    .line 30
    .line 31
    move-result-object p3

    .line 32
    new-instance v2, Laxz;

    .line 33
    .line 34
    invoke-direct {v2, p2, v0}, Laxz;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {p3, v2, v0}, Laus;->r(Lycb;Lauu;Ljava/util/concurrent/Executor;)Lycb;

    .line 42
    .line 43
    .line 44
    move-result-object p3

    .line 45
    new-instance v0, Laya;

    .line 46
    .line 47
    invoke-direct {v0, p0, p1}, Laya;-><init>(Layb;Ljava/util/List;)V

    .line 48
    .line 49
    .line 50
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-static {p3, v0, p0}, Laus;->r(Lycb;Lauu;Ljava/util/concurrent/Executor;)Lycb;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    new-instance p1, Laxz;

    .line 59
    .line 60
    const/4 p3, 0x2

    .line 61
    invoke-direct {p1, p2, p3}, Laxz;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 65
    .line 66
    .line 67
    move-result-object p2

    .line 68
    invoke-static {p0, p1, p2}, Laus;->r(Lycb;Lauu;Ljava/util/concurrent/Executor;)Lycb;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-static {p0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    new-instance p1, Lave;

    .line 77
    .line 78
    new-instance p2, Ljava/util/ArrayList;

    .line 79
    .line 80
    invoke-direct {p2, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 81
    .line 82
    .line 83
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-direct {p1, p2, v1, p0}, Lave;-><init>(Ljava/util/List;ZLjava/util/concurrent/Executor;)V

    .line 88
    .line 89
    .line 90
    return-object p1
.end method
