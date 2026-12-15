.class public final Laakd;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static a(Lmr;Lcej;)Lcej;
    .locals 2

    .line 1
    const-class v0, Labss;

    .line 2
    .line 3
    invoke-static {p0, v0}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Labss;

    .line 8
    .line 9
    invoke-interface {p0}, Labss;->b()Laaqj;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    iget-object v0, p0, Laaqj;->a:Ljava/lang/Object;

    .line 14
    .line 15
    new-instance v1, Labsv;

    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Laaqj;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Leuh;

    .line 23
    .line 24
    invoke-direct {v1, v0, p1, p0}, Labsv;-><init>(Ljava/util/Map;Lcej;Leuh;)V

    .line 25
    .line 26
    .line 27
    return-object v1
.end method
