.class final Laqm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lanb;


# virtual methods
.method public final a(Laql;)Lana;
    .locals 0

    .line 1
    iget p0, p1, Laql;->a:I

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    if-ne p0, p1, :cond_0

    .line 5
    .line 6
    sget-object p0, Lana;->a:Lana;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    sget-object p0, Lana;->b:Lana;

    .line 10
    .line 11
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 0

    .line 1
    return-void
.end method
