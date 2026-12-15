.class public final Lvoa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvmj;


# instance fields
.field public a:[Labyt;


# virtual methods
.method public final bridge synthetic a(Lvon;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget-object v0, p1, Lvon;->f:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p1, Lvon;->c:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Landroid/net/Uri;

    .line 6
    .line 7
    invoke-interface {v1, v0}, Lvob;->r(Landroid/net/Uri;)Ljava/io/OutputStream;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p1, v0}, Lvon;->b(Ljava/io/OutputStream;)Ljava/util/List;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iget-object p0, p0, Lvoa;->a:[Labyt;

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    aget-object p0, p0, v0

    .line 21
    .line 22
    invoke-static {p1}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Ljava/io/OutputStream;

    .line 27
    .line 28
    instance-of v2, v1, Lvnc;

    .line 29
    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    check-cast v1, Lvnc;

    .line 33
    .line 34
    iput-object v1, p0, Labyt;->b:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Ljava/io/OutputStream;

    .line 41
    .line 42
    iput-object v1, p0, Labyt;->a:Ljava/lang/Object;

    .line 43
    .line 44
    :cond_0
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Ljava/io/OutputStream;

    .line 49
    .line 50
    return-object p0
.end method
