.class public final synthetic Laqc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lakp;


# instance fields
.field public final synthetic b:Laqd;


# direct methods
.method public synthetic constructor <init>(Laqd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laqc;->b:Laqd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a()Larl;
    .locals 0

    .line 1
    sget-object p0, Lakp;->a:Larl;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Ljava/util/List;)Ljava/util/List;
    .locals 2

    .line 1
    iget-object p0, p0, Laqc;->b:Laqd;

    .line 2
    .line 3
    invoke-interface {p0}, Laqd;->l()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Laks;

    .line 22
    .line 23
    instance-of v1, v0, Laqd;

    .line 24
    .line 25
    invoke-static {v1}, Lbou;->g(Z)V

    .line 26
    .line 27
    .line 28
    move-object v1, v0

    .line 29
    check-cast v1, Laqd;

    .line 30
    .line 31
    invoke-interface {v1}, Laqd;->l()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0

    .line 46
    :cond_0
    goto :goto_0

    .line 47
    :cond_1
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    const-string v0, "Unable to find camera with id "

    .line 50
    .line 51
    const-string v1, " from list of available cameras."

    .line 52
    .line 53
    invoke-static {p0, v0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw p1
.end method
