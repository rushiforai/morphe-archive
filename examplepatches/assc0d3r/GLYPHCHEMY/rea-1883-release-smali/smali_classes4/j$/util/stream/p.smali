.class public final Lj$/util/stream/p;
.super Lj$/util/stream/w5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic b:B

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V
    .locals 0

    .line 1
    iput-byte p3, p0, Lj$/util/stream/p;->b:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/util/stream/p;->c:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0, p2}, Lj$/util/stream/w5;-><init>(Lj$/util/stream/d6;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(D)V
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/util/stream/p;->b:B

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lj$/util/stream/p;->c:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Ljava/util/function/DoubleConsumer;

    .line 8
    .line 9
    invoke-interface {v0, p1, p2}, Ljava/util/function/DoubleConsumer;->accept(D)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lj$/util/stream/w5;->a:Lj$/util/stream/d6;

    .line 13
    .line 14
    invoke-interface {p0, p1, p2}, Lj$/util/stream/d6;->accept(D)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object v0, p0, Lj$/util/stream/p;->c:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v0, Ljava/util/function/DoubleFunction;

    .line 21
    .line 22
    invoke-interface {v0, p1, p2}, Ljava/util/function/DoubleFunction;->apply(D)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iget-object p0, p0, Lj$/util/stream/w5;->a:Lj$/util/stream/d6;

    .line 27
    .line 28
    invoke-interface {p0, p1}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-void
.end method
