.class public final Lj$/util/stream/c0;
.super Lj$/util/stream/g0;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/util/stream/a6;


# static fields
.field public static final c:Lj$/util/stream/b0;

.field public static final d:Lj$/util/stream/b0;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    new-instance v0, Lj$/util/stream/b0;

    .line 2
    .line 3
    new-instance v1, Lj$/util/stream/k;

    .line 4
    .line 5
    const/16 v2, 0x13

    .line 6
    .line 7
    invoke-direct {v1, v2}, Lj$/util/stream/k;-><init>(B)V

    .line 8
    .line 9
    .line 10
    new-instance v3, Lj$/util/stream/k;

    .line 11
    .line 12
    const/16 v4, 0x14

    .line 13
    .line 14
    invoke-direct {v3, v4}, Lj$/util/stream/k;-><init>(B)V

    .line 15
    .line 16
    .line 17
    const/4 v5, 0x1

    .line 18
    sget-object v6, Lj$/util/b0;->c:Lj$/util/b0;

    .line 19
    .line 20
    invoke-direct {v0, v5, v6, v1, v3}, Lj$/util/stream/b0;-><init>(ZLjava/lang/Object;Ljava/util/function/Predicate;Ljava/util/function/Supplier;)V

    .line 21
    .line 22
    .line 23
    sput-object v0, Lj$/util/stream/c0;->c:Lj$/util/stream/b0;

    .line 24
    .line 25
    new-instance v0, Lj$/util/stream/b0;

    .line 26
    .line 27
    new-instance v1, Lj$/util/stream/k;

    .line 28
    .line 29
    invoke-direct {v1, v2}, Lj$/util/stream/k;-><init>(B)V

    .line 30
    .line 31
    .line 32
    new-instance v2, Lj$/util/stream/k;

    .line 33
    .line 34
    invoke-direct {v2, v4}, Lj$/util/stream/k;-><init>(B)V

    .line 35
    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    invoke-direct {v0, v3, v6, v1, v2}, Lj$/util/stream/b0;-><init>(ZLjava/lang/Object;Ljava/util/function/Predicate;Ljava/util/function/Supplier;)V

    .line 39
    .line 40
    .line 41
    sput-object v0, Lj$/util/stream/c0;->d:Lj$/util/stream/b0;

    .line 42
    .line 43
    return-void
.end method


# virtual methods
.method public final accept(D)V
    .locals 0

    .line 1
    invoke-static {p1, p2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p0, p1}, Lj$/util/stream/g0;->accept(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/DoubleConsumer;)Ljava/util/function/DoubleConsumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/c;->a(Ljava/util/function/DoubleConsumer;Ljava/util/function/DoubleConsumer;)Lj$/util/function/d;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final get()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lj$/util/stream/g0;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lj$/util/stream/g0;->b:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Ljava/lang/Double;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Double;->doubleValue()D

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    new-instance p0, Lj$/util/b0;

    .line 14
    .line 15
    invoke-direct {p0, v0, v1}, Lj$/util/b0;-><init>(D)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return-object p0
.end method
