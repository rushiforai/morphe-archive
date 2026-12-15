.class public final Lcjy;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lacwc;

.field final synthetic c:Lcig;

.field final synthetic d:Z

.field final synthetic e:Z

.field final synthetic f:Lacxs;


# direct methods
.method public constructor <init>(Lacwc;Lcig;ZZLacxs;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcjy;->b:Lacwc;

    .line 2
    .line 3
    iput-object p2, p0, Lcjy;->c:Lcig;

    .line 4
    .line 5
    iput-boolean p3, p0, Lcjy;->d:Z

    .line 6
    .line 7
    iput-boolean p4, p0, Lcjy;->e:Z

    .line 8
    .line 9
    iput-object p5, p0, Lcjy;->f:Lacxs;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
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
    check-cast p0, Lcjy;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lcjy;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lcjy;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lcjy;->b:Lacwc;

    .line 11
    .line 12
    iget-object v2, p0, Lcjy;->c:Lcig;

    .line 13
    .line 14
    iget-boolean v3, p0, Lcjy;->d:Z

    .line 15
    .line 16
    iget-boolean v4, p0, Lcjy;->e:Z

    .line 17
    .line 18
    iget-object v5, p0, Lcjy;->f:Lacxs;

    .line 19
    .line 20
    new-instance v1, Lckc;

    .line 21
    .line 22
    const/4 v6, 0x0

    .line 23
    const/4 v7, 0x1

    .line 24
    invoke-direct/range {v1 .. v7}, Lckc;-><init>(Lcig;ZZLacxs;Lacvx;I)V

    .line 25
    .line 26
    .line 27
    const/4 v2, 0x1

    .line 28
    iput v2, p0, Lcjy;->a:I

    .line 29
    .line 30
    invoke-static {p1, v1, p0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    if-ne p1, v0, :cond_0

    .line 35
    .line 36
    move-object p1, v0

    .line 37
    :cond_0
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Lcjy;

    .line 2
    .line 3
    iget-object v1, p0, Lcjy;->b:Lacwc;

    .line 4
    .line 5
    iget-object v2, p0, Lcjy;->c:Lcig;

    .line 6
    .line 7
    iget-boolean v3, p0, Lcjy;->d:Z

    .line 8
    .line 9
    iget-boolean v4, p0, Lcjy;->e:Z

    .line 10
    .line 11
    iget-object v5, p0, Lcjy;->f:Lacxs;

    .line 12
    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v6}, Lcjy;-><init>(Lacwc;Lcig;ZZLacxs;Lacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
