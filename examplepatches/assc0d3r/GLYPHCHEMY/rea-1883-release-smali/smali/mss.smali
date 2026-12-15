.class final Lmss;
.super Lmtt;
.source "PG"


# instance fields
.field final synthetic a:Lmsv;


# direct methods
.method public constructor <init>(Lmsv;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmss;->a:Lmsv;

    .line 5
    .line 6
    invoke-direct {p0}, Lmtt;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(ZZLmtn;Lmto;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lmss;->a:Lmsv;

    .line 4
    .line 5
    invoke-virtual {v0}, Lmsv;->l()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Lmss;->a:Lmsv;

    .line 12
    .line 13
    invoke-virtual {p0, p1, p2}, Lmsv;->i(ZZ)Z

    .line 14
    .line 15
    .line 16
    move-result p2

    .line 17
    if-eqz p2, :cond_2

    .line 18
    .line 19
    const/4 p2, 0x0

    .line 20
    const/4 v0, 0x1

    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    if-eqz p3, :cond_2

    .line 24
    .line 25
    iget-object p0, p0, Lmsv;->p:Lqhw;

    .line 26
    .line 27
    sget-object p1, Lmtm;->a:Lmtm;

    .line 28
    .line 29
    new-array p4, v0, [Ljava/lang/Object;

    .line 30
    .line 31
    aput-object p3, p4, p2

    .line 32
    .line 33
    invoke-interface {p0, p1, p4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    if-eqz p4, :cond_2

    .line 38
    .line 39
    iget-object p0, p0, Lmsv;->p:Lqhw;

    .line 40
    .line 41
    sget-object p1, Lmtm;->b:Lmtm;

    .line 42
    .line 43
    new-array p3, v0, [Ljava/lang/Object;

    .line 44
    .line 45
    aput-object p4, p3, p2

    .line 46
    .line 47
    invoke-interface {p0, p1, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_2
    :goto_0
    return-void
.end method
