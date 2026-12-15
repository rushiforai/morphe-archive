.class public final synthetic Ljia;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqbt;


# virtual methods
.method public final a(Laayi;)Lycb;
    .locals 0

    .line 1
    check-cast p1, Ltwu;

    .line 2
    .line 3
    invoke-static {p1}, Ljib;->a(Ltwu;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 10
    .line 11
    new-instance p1, Lybx;

    .line 12
    .line 13
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 18
    .line 19
    new-instance p1, Lybx;

    .line 20
    .line 21
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-object p1
.end method
