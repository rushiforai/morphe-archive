.class public final Lacvl;
.super Lacui;
.source "PG"

# interfaces
.implements Ljava/util/Set;
.implements Laczb;


# instance fields
.field private final a:Lacvj;


# direct methods
.method public constructor <init>(Lacvj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lacui;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacvl;->a:Lacvj;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lacvl;->a:Lacvj;

    .line 2
    .line 3
    iget p0, p0, Lacvj;->g:I

    .line 4
    .line 5
    return p0
.end method

.method public final add(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/UnsupportedOperationException;-><init>()V

    .line 4
    .line 5
    .line 6
    throw p0
.end method

.method public final addAll(Ljava/util/Collection;)Z
    .locals 0

    .line 1
    const-string p0, "elements"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/UnsupportedOperationException;-><init>()V

    .line 9
    .line 10
    .line 11
    throw p0
.end method

.method public final clear()V
    .locals 0

    .line 1
    iget-object p0, p0, Lacvl;->a:Lacvj;

    .line 2
    .line 3
    invoke-virtual {p0}, Lacvj;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final contains(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lacvl;->a:Lacvj;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacvj;->containsKey(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final isEmpty()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lacvl;->a:Lacvj;

    .line 2
    .line 3
    invoke-virtual {p0}, Lacvj;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final iterator()Ljava/util/Iterator;
    .locals 1

    .line 1
    new-instance v0, Lacvh;

    .line 2
    .line 3
    iget-object p0, p0, Lacvl;->a:Lacvj;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lacvg;-><init>(Lacvj;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final remove(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lacvl;->a:Lacvj;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacvj;->j(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final removeAll(Ljava/util/Collection;)Z
    .locals 1

    .line 1
    const-string v0, "elements"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lacvl;->a:Lacvj;

    .line 7
    .line 8
    invoke-virtual {v0}, Lacvj;->f()V

    .line 9
    .line 10
    .line 11
    invoke-super {p0, p1}, Lacui;->removeAll(Ljava/util/Collection;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final retainAll(Ljava/util/Collection;)Z
    .locals 1

    .line 1
    const-string v0, "elements"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lacvl;->a:Lacvj;

    .line 7
    .line 8
    invoke-virtual {v0}, Lacvj;->f()V

    .line 9
    .line 10
    .line 11
    invoke-super {p0, p1}, Lacui;->retainAll(Ljava/util/Collection;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method
