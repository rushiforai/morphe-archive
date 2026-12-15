.class public final Lj$/util/stream/p5;
.super Lj$/util/stream/u5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic m:B

.field public final synthetic n:Ljava/util/function/Function;


# direct methods
.method public synthetic constructor <init>(Ljava/util/function/Function;Lj$/util/stream/v5;IB)V
    .locals 0

    .line 1
    iput-byte p4, p0, Lj$/util/stream/p5;->m:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/util/stream/p5;->n:Ljava/util/function/Function;

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    invoke-direct {p0, p2, p3, p1}, Lj$/util/stream/u5;-><init>(Lj$/util/stream/a;IB)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 1

    .line 1
    iget-byte p1, p0, Lj$/util/stream/p5;->m:B

    .line 2
    .line 3
    iget-object p0, p0, Lj$/util/stream/p5;->n:Ljava/util/function/Function;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    new-instance p1, Lj$/util/stream/q5;

    .line 8
    .line 9
    invoke-direct {p1, p2, p0}, Lj$/util/stream/q5;-><init>(Lj$/util/stream/d6;Ljava/util/function/Function;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    new-instance p1, Lj$/util/stream/n5;

    .line 14
    .line 15
    const/4 v0, 0x2

    .line 16
    invoke-direct {p1, p0, p2, v0}, Lj$/util/stream/n5;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-object p1
.end method
