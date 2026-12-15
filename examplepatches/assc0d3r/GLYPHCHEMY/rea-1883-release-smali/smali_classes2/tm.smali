.class final Ltm;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:I

.field final synthetic d:Z

.field final synthetic e:Luj;


# direct methods
.method public constructor <init>(IZLuj;Lacvx;)V
    .locals 0

    .line 1
    iput p1, p0, Ltm;->c:I

    .line 2
    .line 3
    iput-boolean p2, p0, Ltm;->d:Z

    .line 4
    .line 5
    iput-object p3, p0, Ltm;->e:Luj;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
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
    check-cast p0, Ltm;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ltm;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget-object v0, p0, Ltm;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lahe;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Ltm;->a:I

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
    if-eqz v0, :cond_2

    .line 18
    .line 19
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 20
    .line 21
    .line 22
    iget p1, p0, Ltm;->c:I

    .line 23
    .line 24
    const/4 v2, 0x1

    .line 25
    if-nez p1, :cond_0

    .line 26
    .line 27
    move p1, v2

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 p1, 0x0

    .line 30
    :goto_0
    iput-object v0, p0, Ltm;->b:Ljava/lang/Object;

    .line 31
    .line 32
    iput v2, p0, Ltm;->a:I

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lahe;->f(Z)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    if-eq p1, v1, :cond_5

    .line 39
    .line 40
    :cond_1
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 41
    .line 42
    .line 43
    :cond_2
    iget-boolean p1, p0, Ltm;->d:Z

    .line 44
    .line 45
    if-eqz p1, :cond_4

    .line 46
    .line 47
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 48
    .line 49
    .line 50
    iget-object p0, p0, Ltm;->e:Luj;

    .line 51
    .line 52
    iget-object p0, p0, Luj;->e:Lvp;

    .line 53
    .line 54
    if-eqz p0, :cond_3

    .line 55
    .line 56
    invoke-virtual {p0, v0}, Lvp;->i(Lahe;)V

    .line 57
    .line 58
    .line 59
    :cond_3
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 60
    .line 61
    .line 62
    :cond_4
    sget-object v1, Lactx;->a:Lactx;

    .line 63
    .line 64
    :cond_5
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Ltm;

    .line 2
    .line 3
    iget v1, p0, Ltm;->c:I

    .line 4
    .line 5
    iget-boolean v2, p0, Ltm;->d:Z

    .line 6
    .line 7
    iget-object p0, p0, Ltm;->e:Luj;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Ltm;-><init>(IZLuj;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Ltm;->b:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
