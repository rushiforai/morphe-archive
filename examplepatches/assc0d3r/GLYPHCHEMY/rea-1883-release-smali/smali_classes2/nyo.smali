.class final Lnyo;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lacwc;

.field final synthetic c:Lacxs;

.field private synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacwc;Lacxs;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnyo;->b:Lacwc;

    .line 2
    .line 3
    iput-object p2, p0, Lnyo;->c:Lacxs;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lnyo;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lnyo;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lnyo;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lnyo;->d:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p1, Ladci;

    .line 13
    .line 14
    invoke-interface {p1}, Ladci;->jF()Lacwc;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    sget-object v1, Ladds;->d:Lcin;

    .line 19
    .line 20
    invoke-interface {p1, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Ladds;

    .line 25
    .line 26
    new-instance v4, Laddu;

    .line 27
    .line 28
    invoke-direct {v4, p1}, Laddu;-><init>(Ladds;)V

    .line 29
    .line 30
    .line 31
    new-instance v3, Landroid/os/CancellationSignal;

    .line 32
    .line 33
    invoke-direct {v3}, Landroid/os/CancellationSignal;-><init>()V

    .line 34
    .line 35
    .line 36
    new-instance p1, Lhqt;

    .line 37
    .line 38
    const/16 v1, 0x11

    .line 39
    .line 40
    invoke-direct {p1, v3, v1}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v4, p1}, Ladef;->z(Lacxs;)V

    .line 44
    .line 45
    .line 46
    iget-object p1, p0, Lnyo;->b:Lacwc;

    .line 47
    .line 48
    iget-object v2, p0, Lnyo;->c:Lacxs;

    .line 49
    .line 50
    new-instance v1, Lagu;

    .line 51
    .line 52
    const/4 v5, 0x0

    .line 53
    const/4 v6, 0x4

    .line 54
    invoke-direct/range {v1 .. v6}, Lagu;-><init>(Lacxs;Landroid/os/CancellationSignal;Laddu;Lacvx;I)V

    .line 55
    .line 56
    .line 57
    const/4 v2, 0x1

    .line 58
    iput v2, p0, Lnyo;->a:I

    .line 59
    .line 60
    invoke-static {p1, v1, p0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    if-ne p1, v0, :cond_0

    .line 65
    .line 66
    move-object p1, v0

    .line 67
    :cond_0
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance v0, Lnyo;

    .line 2
    .line 3
    iget-object v1, p0, Lnyo;->b:Lacwc;

    .line 4
    .line 5
    iget-object p0, p0, Lnyo;->c:Lacxs;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0, p2}, Lnyo;-><init>(Lacwc;Lacxs;Lacvx;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, v0, Lnyo;->d:Ljava/lang/Object;

    .line 11
    .line 12
    return-object v0
.end method
