.class final Lcjm;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:I

.field final synthetic b:Lcjn;

.field final synthetic c:Lciq;

.field final synthetic d:Lacxw;


# direct methods
.method public constructor <init>(Lcjn;Lciq;Lacxw;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcjm;->b:Lcjn;

    .line 2
    .line 3
    iput-object p2, p0, Lcjm;->c:Lciq;

    .line 4
    .line 5
    iput-object p3, p0, Lcjm;->d:Lacxw;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lcjm;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lcjm;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lcjm;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lcjm;->b:Lcjn;

    .line 11
    .line 12
    iget-object v1, p0, Lcjm;->c:Lciq;

    .line 13
    .line 14
    iget-object v2, p0, Lcjm;->d:Lacxw;

    .line 15
    .line 16
    const/4 v3, 0x1

    .line 17
    iput v3, p0, Lcjm;->a:I

    .line 18
    .line 19
    invoke-virtual {p1, v1, v2, p0}, Lcjn;->c(Lciq;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    if-ne p1, v0, :cond_0

    .line 24
    .line 25
    move-object p1, v0

    .line 26
    :cond_0
    return-object p1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lcjm;

    .line 2
    .line 3
    iget-object v1, p0, Lcjm;->b:Lcjn;

    .line 4
    .line 5
    iget-object v2, p0, Lcjm;->c:Lciq;

    .line 6
    .line 7
    iget-object p0, p0, Lcjm;->d:Lacxw;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p1}, Lcjm;-><init>(Lcjn;Lciq;Lacxw;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
