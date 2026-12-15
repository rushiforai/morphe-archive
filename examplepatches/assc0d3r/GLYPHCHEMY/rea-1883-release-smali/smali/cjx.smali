.class public final Lcjx;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field private synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacvx;Lacxs;I)V
    .locals 0

    .line 1
    iput p3, p0, Lcjx;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lcjx;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p2, 0x2

    .line 6
    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lacxw;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Lcjx;->$cid:I

    iput-object p1, p0, Lcjx;->a:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lcjx;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladci;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lcjx;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lcjx;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Lcji;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lcjx;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lcjx;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lcjx;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    iget-object p1, p0, Lcjx;->b:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p1, Ladci;

    .line 11
    .line 12
    invoke-interface {p1}, Ladci;->jF()Lacwc;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    sget-object v0, Lacvy;->b:Lcin;

    .line 17
    .line 18
    invoke-interface {p1, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    invoke-static {}, Lacyo;->g()V

    .line 25
    .line 26
    .line 27
    :cond_0
    check-cast p1, Lacvy;

    .line 28
    .line 29
    new-instance v0, Ladby;

    .line 30
    .line 31
    invoke-direct {v0}, Ladby;-><init>()V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lcjx;->a:Ljava/lang/Object;

    .line 35
    .line 36
    sget-object v1, Laddm;->a:Laddm;

    .line 37
    .line 38
    new-instance v2, Ladjm;

    .line 39
    .line 40
    const/4 v3, 0x1

    .line 41
    const/4 v4, 0x0

    .line 42
    invoke-direct {v2, v0, p0, v4, v3}, Ladjm;-><init>(Ladby;Lacxw;Lacvx;I)V

    .line 43
    .line 44
    .line 45
    const/4 p0, 0x4

    .line 46
    invoke-static {v1, p1, p0, v2}, Lacyz;->l(Ladci;Lacwc;ILacxw;)Ladds;

    .line 47
    .line 48
    .line 49
    :goto_0
    invoke-virtual {v0}, Ladef;->w()Z

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    if-nez p0, :cond_1

    .line 54
    .line 55
    :try_start_0
    new-instance p0, Lbtr;

    .line 56
    .line 57
    const/4 v1, 0x5

    .line 58
    invoke-direct {p0, v0, v4, v1}, Lbtr;-><init>(Ladby;Lacvx;I)V

    .line 59
    .line 60
    .line 61
    invoke-static {p1, p0}, Lacyz;->h(Lacwc;Lacxw;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0

    .line 65
    goto :goto_1

    .line 66
    :catch_0
    goto :goto_0

    .line 67
    :cond_1
    invoke-virtual {v0}, Ladef;->E()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    goto :goto_1

    .line 72
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    iget-object p1, p0, Lcjx;->b:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p1, Lcji;

    .line 78
    .line 79
    if-nez p1, :cond_3

    .line 80
    .line 81
    const-string v0, "null cannot be cast to non-null type androidx.room.coroutines.RawConnectionAccessor"

    .line 82
    .line 83
    invoke-static {v0}, Lacyo;->h(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    :cond_3
    iget-object p0, p0, Lcjx;->a:Ljava/lang/Object;

    .line 87
    .line 88
    invoke-interface {p1}, Lcjq;->b()Lclq;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    :goto_1
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget v0, p0, Lcjx;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lcjx;

    .line 6
    .line 7
    iget-object p0, p0, Lcjx;->a:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-direct {v0, p0, p2, v1}, Lcjx;-><init>(Lacxw;Lacvx;I)V

    .line 11
    .line 12
    .line 13
    iput-object p1, v0, Lcjx;->b:Ljava/lang/Object;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object p0, p0, Lcjx;->a:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance v0, Lcjx;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    invoke-direct {v0, p2, p0, v1}, Lcjx;-><init>(Lacvx;Lacxs;I)V

    .line 22
    .line 23
    .line 24
    iput-object p1, v0, Lcjx;->b:Ljava/lang/Object;

    .line 25
    .line 26
    :goto_0
    return-object v0
.end method
