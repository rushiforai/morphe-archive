.class public final Lj$/util/stream/v;
.super Lj$/util/stream/v1;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic m:B


# direct methods
.method public synthetic constructor <init>(Lj$/util/stream/a;IB)V
    .locals 0

    .line 1
    iput-byte p3, p0, Lj$/util/stream/v;->m:B

    .line 2
    .line 3
    const/4 p3, 0x1

    .line 4
    invoke-direct {p0, p1, p2, p3}, Lj$/util/stream/v1;-><init>(Lj$/util/stream/a;IB)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 0

    .line 1
    iget-byte p0, p0, Lj$/util/stream/v;->m:B

    .line 2
    .line 3
    if-eqz p0, :cond_3

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    if-eq p0, p1, :cond_2

    .line 7
    .line 8
    const/4 p1, 0x2

    .line 9
    if-eq p0, p1, :cond_1

    .line 10
    .line 11
    const/4 p1, 0x3

    .line 12
    if-eq p0, p1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x4

    .line 15
    if-eq p0, p1, :cond_4

    .line 16
    .line 17
    new-instance p0, Lj$/util/stream/r1;

    .line 18
    .line 19
    const/4 p1, 0x4

    .line 20
    invoke-direct {p0, p2, p1}, Lj$/util/stream/r1;-><init>(Lj$/util/stream/d6;B)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance p0, Lj$/util/stream/r1;

    .line 25
    .line 26
    const/4 p1, 0x1

    .line 27
    invoke-direct {p0, p2, p1}, Lj$/util/stream/r1;-><init>(Lj$/util/stream/d6;B)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    new-instance p0, Lj$/util/stream/k1;

    .line 32
    .line 33
    const/4 p1, 0x2

    .line 34
    invoke-direct {p0, p2, p1}, Lj$/util/stream/k1;-><init>(Lj$/util/stream/d6;B)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_2
    new-instance p0, Lj$/util/stream/k1;

    .line 39
    .line 40
    const/4 p1, 0x0

    .line 41
    invoke-direct {p0, p2, p1}, Lj$/util/stream/k1;-><init>(Lj$/util/stream/d6;B)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_3
    new-instance p0, Lj$/util/stream/s;

    .line 46
    .line 47
    const/4 p1, 0x2

    .line 48
    invoke-direct {p0, p2, p1}, Lj$/util/stream/s;-><init>(Lj$/util/stream/d6;B)V

    .line 49
    .line 50
    .line 51
    :goto_0
    move-object p2, p0

    .line 52
    :cond_4
    return-object p2
.end method
