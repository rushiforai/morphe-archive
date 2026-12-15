.class final synthetic Lcie;
.super Lacyn;
.source "PG"

# interfaces
.implements Lacxh;


# direct methods
.method public constructor <init>(Ljava/lang/Object;)V
    .locals 7

    .line 1
    const-class v3, Lcig;

    .line 2
    .line 3
    const-string v5, "onClosed()V"

    .line 4
    .line 5
    const/4 v6, 0x0

    .line 6
    const/4 v1, 0x0

    .line 7
    const-string v4, "onClosed"

    .line 8
    .line 9
    move-object v0, p0

    .line 10
    move-object v2, p1

    .line 11
    invoke-direct/range {v0 .. v6}, Lacyn;-><init>(ILjava/lang/Object;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final bridge synthetic a()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object p0, p0, Lcie;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lcig;

    .line 4
    .line 5
    iget-object v0, p0, Lcig;->a:Ladci;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    const-string v0, "coroutineScope"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->j(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    move-object v0, v1

    .line 16
    :cond_0
    invoke-static {v0, v1}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Lcig;->b()Lchs;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iget-object v0, v0, Lchs;->i:Lbov;

    .line 24
    .line 25
    iget-object p0, p0, Lcig;->j:Lchg;

    .line 26
    .line 27
    if-nez p0, :cond_1

    .line 28
    .line 29
    const-string p0, "connectionManager"

    .line 30
    .line 31
    invoke-static {p0}, Lacyo;->j(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    move-object v1, p0

    .line 36
    :goto_0
    iget-object p0, v1, Lchg;->f:Lcjp;

    .line 37
    .line 38
    invoke-virtual {p0}, Lcjp;->close()V

    .line 39
    .line 40
    .line 41
    iget-object p0, v1, Lchg;->d:Lcld;

    .line 42
    .line 43
    if-eqz p0, :cond_2

    .line 44
    .line 45
    invoke-interface {p0}, Lcld;->close()V

    .line 46
    .line 47
    .line 48
    :cond_2
    sget-object p0, Lactx;->a:Lactx;

    .line 49
    .line 50
    return-object p0
.end method
