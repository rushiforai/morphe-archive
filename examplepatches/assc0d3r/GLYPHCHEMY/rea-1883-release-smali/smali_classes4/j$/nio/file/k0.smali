.class public final synthetic Lj$/nio/file/k0;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/nio/file/m0;


# instance fields
.field public final synthetic a:Ljava/nio/file/WatchKey;


# direct methods
.method public synthetic constructor <init>(Ljava/nio/file/WatchKey;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 5
    .line 6
    return-void
.end method

.method public static synthetic b(Ljava/nio/file/WatchKey;)Lj$/nio/file/m0;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p0, Lj$/nio/file/l0;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p0, Lj$/nio/file/l0;

    .line 10
    .line 11
    iget-object p0, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_1
    new-instance v0, Lj$/nio/file/k0;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lj$/nio/file/k0;-><init>(Ljava/nio/file/WatchKey;)V

    .line 17
    .line 18
    .line 19
    move-object p0, v0

    .line 20
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/nio/file/WatchKey;->cancel()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/nio/file/WatchKey;->isValid()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final synthetic d()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/nio/file/WatchKey;->pollEvents()Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lj$/nio/file/a;->n(Ljava/util/List;)Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final synthetic e()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/nio/file/WatchKey;->reset()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final synthetic equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 2
    .line 3
    instance-of v0, p1, Lj$/nio/file/k0;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Lj$/nio/file/k0;

    .line 8
    .line 9
    iget-object p1, p1, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 10
    .line 11
    :cond_0
    invoke-virtual {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final synthetic f()Lj$/nio/file/s0;
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/nio/file/WatchKey;->watchable()Ljava/nio/file/Watchable;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    instance-of v0, p0, Lj$/nio/file/r0;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    check-cast p0, Lj$/nio/file/r0;

    .line 16
    .line 17
    iget-object p0, p0, Lj$/nio/file/r0;->a:Lj$/nio/file/s0;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    instance-of v0, p0, Ljava/nio/file/Path;

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    check-cast p0, Ljava/nio/file/Path;

    .line 25
    .line 26
    invoke-static {p0}, Lj$/nio/file/o;->h(Ljava/nio/file/Path;)Lj$/nio/file/Path;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_2
    new-instance v0, Lj$/nio/file/q0;

    .line 32
    .line 33
    invoke-direct {v0, p0}, Lj$/nio/file/q0;-><init>(Ljava/nio/file/Watchable;)V

    .line 34
    .line 35
    .line 36
    move-object p0, v0

    .line 37
    :goto_0
    return-object p0
.end method

.method public final synthetic hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
