.class final Ltx;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:I


# direct methods
.method public constructor <init>(ILacvx;)V
    .locals 0

    .line 1
    iput p1, p0, Ltx;->c:I

    .line 2
    .line 3
    const/4 p1, 0x2

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lahe;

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
    check-cast p0, Ltx;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ltx;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget-object v0, p0, Ltx;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lahe;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Ltx;->a:I

    .line 8
    .line 9
    const/4 v3, 0x3

    .line 10
    const-string v4, "CXCP"

    .line 11
    .line 12
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    if-nez v2, :cond_1

    .line 16
    .line 17
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 18
    .line 19
    .line 20
    iget p1, p0, Ltx;->c:I

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    if-nez p1, :cond_0

    .line 24
    .line 25
    move p1, v2

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 p1, 0x0

    .line 28
    :goto_0
    const/4 v5, 0x0

    .line 29
    iput-object v5, p0, Ltx;->b:Ljava/lang/Object;

    .line 30
    .line 31
    iput v2, p0, Ltx;->a:I

    .line 32
    .line 33
    invoke-virtual {v0, p1}, Lahe;->f(Z)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    if-eq p0, v1, :cond_2

    .line 38
    .line 39
    :cond_1
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 40
    .line 41
    .line 42
    sget-object v1, Lactx;->a:Lactx;

    .line 43
    .line 44
    :cond_2
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    new-instance v0, Ltx;

    .line 2
    .line 3
    iget p0, p0, Ltx;->c:I

    .line 4
    .line 5
    invoke-direct {v0, p0, p2}, Ltx;-><init>(ILacvx;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, v0, Ltx;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-object v0
.end method
