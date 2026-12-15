.class final Lxcd;
.super Ljava/util/AbstractSet;
.source "PG"


# instance fields
.field final synthetic a:Lxda;


# direct methods
.method public constructor <init>(Lxda;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxcd;->a:Lxda;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/util/AbstractSet;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final clear()V
    .locals 0

    .line 1
    iget-object p0, p0, Lxcd;->a:Lxda;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxda;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final contains(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lxcd;->a:Lxda;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lxda;->containsKey(Ljava/lang/Object;)Z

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
    iget-object p0, p0, Lxcd;->a:Lxda;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxda;->isEmpty()Z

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
    new-instance v0, Lxcc;

    .line 2
    .line 3
    iget-object p0, p0, Lxcd;->a:Lxda;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lxcc;-><init>(Lxda;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final remove(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lxcd;->a:Lxda;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lxda;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final size()I
    .locals 0

    .line 1
    iget-object p0, p0, Lxcd;->a:Lxda;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxda;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
