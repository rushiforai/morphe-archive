.class public final Lcln;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lclc;


# virtual methods
.method public final a(Lqkp;)Lcld;
    .locals 6

    .line 1
    new-instance v0, Lclm;

    .line 2
    .line 3
    iget-object p0, p1, Lqkp;->d:Ljava/lang/Object;

    .line 4
    .line 5
    move-object v1, p0

    .line 6
    check-cast v1, Landroid/content/Context;

    .line 7
    .line 8
    iget-object v2, p1, Lqkp;->a:Ljava/lang/String;

    .line 9
    .line 10
    iget-object p0, p1, Lqkp;->e:Ljava/lang/Object;

    .line 11
    .line 12
    move-object v3, p0

    .line 13
    check-cast v3, Lcla;

    .line 14
    .line 15
    iget-boolean v4, p1, Lqkp;->c:Z

    .line 16
    .line 17
    iget-boolean v5, p1, Lqkp;->b:Z

    .line 18
    .line 19
    invoke-direct/range {v0 .. v5}, Lclm;-><init>(Landroid/content/Context;Ljava/lang/String;Lcla;ZZ)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method
