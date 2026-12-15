.class public abstract Lj$/util/stream/v1;
.super Lj$/util/stream/w1;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic l:B


# direct methods
.method public synthetic constructor <init>(Lj$/util/stream/a;IB)V
    .locals 0

    .line 1
    iput-byte p3, p0, Lj$/util/stream/v1;->l:B

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Lj$/util/stream/a;-><init>(Lj$/util/stream/a;I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final H()Z
    .locals 0

    .line 1
    iget-byte p0, p0, Lj$/util/stream/v1;->l:B

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x1

    .line 8
    :goto_0
    return p0
.end method

.method public final parallel()Lj$/util/stream/LongStream;
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/v1;->l:B

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/a;->a:Lj$/util/stream/a;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    iput-boolean v0, v1, Lj$/util/stream/a;->k:Z

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v0, 0x1

    .line 12
    iput-boolean v0, v1, Lj$/util/stream/a;->k:Z

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method public final sequential()Lj$/util/stream/LongStream;
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/v1;->l:B

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/a;->a:Lj$/util/stream/a;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-boolean v0, v1, Lj$/util/stream/a;->k:Z

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, v1, Lj$/util/stream/a;->k:Z

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method
