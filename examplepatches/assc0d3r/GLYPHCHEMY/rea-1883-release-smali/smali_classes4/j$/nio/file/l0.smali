.class public final synthetic Lj$/nio/file/l0;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/nio/file/WatchKey;


# instance fields
.field public final synthetic a:Lj$/nio/file/m0;


# direct methods
.method public synthetic constructor <init>(Lj$/nio/file/m0;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

    .line 5
    .line 6
    return-void
.end method

.method public static synthetic a(Lj$/nio/file/m0;)Ljava/nio/file/WatchKey;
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
    instance-of v0, p0, Lj$/nio/file/k0;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p0, Lj$/nio/file/k0;

    .line 10
    .line 11
    iget-object p0, p0, Lj$/nio/file/k0;->a:Ljava/nio/file/WatchKey;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_1
    new-instance v0, Lj$/nio/file/l0;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lj$/nio/file/l0;-><init>(Lj$/nio/file/m0;)V

    .line 17
    .line 18
    .line 19
    move-object p0, v0

    .line 20
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final synthetic cancel()V
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

    .line 2
    .line 3
    check-cast p0, Lj$/nio/file/k0;

    .line 4
    .line 5
    invoke-virtual {p0}, Lj$/nio/file/k0;->a()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

    .line 2
    .line 3
    instance-of v0, p1, Lj$/nio/file/l0;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Lj$/nio/file/l0;

    .line 8
    .line 9
    iget-object p1, p1, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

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

.method public final synthetic hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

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

.method public final synthetic isValid()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

    .line 2
    .line 3
    check-cast p0, Lj$/nio/file/k0;

    .line 4
    .line 5
    invoke-virtual {p0}, Lj$/nio/file/k0;->c()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final synthetic pollEvents()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

    .line 2
    .line 3
    check-cast p0, Lj$/nio/file/k0;

    .line 4
    .line 5
    invoke-virtual {p0}, Lj$/nio/file/k0;->d()Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Lj$/nio/file/a;->n(Ljava/util/List;)Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final synthetic reset()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

    .line 2
    .line 3
    check-cast p0, Lj$/nio/file/k0;

    .line 4
    .line 5
    invoke-virtual {p0}, Lj$/nio/file/k0;->e()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final synthetic watchable()Ljava/nio/file/Watchable;
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/nio/file/l0;->a:Lj$/nio/file/m0;

    .line 2
    .line 3
    check-cast p0, Lj$/nio/file/k0;

    .line 4
    .line 5
    invoke-virtual {p0}, Lj$/nio/file/k0;->f()Lj$/nio/file/s0;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    instance-of v0, p0, Lj$/nio/file/q0;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    check-cast p0, Lj$/nio/file/q0;

    .line 18
    .line 19
    iget-object p0, p0, Lj$/nio/file/q0;->a:Ljava/nio/file/Watchable;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    instance-of v0, p0, Lj$/nio/file/Path;

    .line 23
    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    check-cast p0, Lj$/nio/file/Path;

    .line 27
    .line 28
    invoke-static {p0}, Lj$/nio/file/p;->h(Lj$/nio/file/Path;)Ljava/nio/file/Path;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    goto :goto_0

    .line 33
    :cond_2
    new-instance v0, Lj$/nio/file/r0;

    .line 34
    .line 35
    invoke-direct {v0, p0}, Lj$/nio/file/r0;-><init>(Lj$/nio/file/s0;)V

    .line 36
    .line 37
    .line 38
    move-object p0, v0

    .line 39
    :goto_0
    return-object p0
.end method
