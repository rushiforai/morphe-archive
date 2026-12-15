.class final Lmro;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:Lmrr;


# direct methods
.method public constructor <init>(Lmrr;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmro;->a:Lmrr;

    .line 5
    .line 6
    invoke-direct {p0}, Lmtp;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lmsa;Lmsa;)V
    .locals 3

    .line 1
    if-eq p1, p2, :cond_0

    .line 2
    .line 3
    iget-object p1, p0, Lmro;->a:Lmrr;

    .line 4
    .line 5
    sget-object v0, Lmsp;->a:Lmsp;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p2, v1, v2

    .line 12
    .line 13
    iget-object p1, p1, Lmrr;->n:Lqhw;

    .line 14
    .line 15
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object p0, p0, Lmro;->a:Lmrr;

    .line 19
    .line 20
    sget-object p1, Lmsb;->e:Lomh;

    .line 21
    .line 22
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_2

    .line 33
    .line 34
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-nez p1, :cond_2

    .line 39
    .line 40
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-static {p2}, Lmtq;->z(Lmsa;)Z

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    if-eqz p1, :cond_1

    .line 49
    .line 50
    sget-object p1, Lqge;->b:Lqge;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    sget-object p1, Lqge;->j:Lqge;

    .line 54
    .line 55
    :goto_0
    invoke-virtual {p0, p1}, Loki;->av(Lqge;)Z

    .line 56
    .line 57
    .line 58
    :cond_2
    return-void
.end method
