.class public final Lj$/util/stream/x4;
.super Lj$/util/stream/l4;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic h:Ljava/util/function/BinaryOperator;

.field public final synthetic i:Ljava/util/function/BiConsumer;

.field public final synthetic j:Ljava/util/function/Supplier;

.field public final synthetic k:Lj$/util/stream/Collector;


# direct methods
.method public constructor <init>(Ljava/util/function/BinaryOperator;Ljava/util/function/BiConsumer;Ljava/util/function/Supplier;Lj$/util/stream/Collector;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/util/stream/x4;->h:Ljava/util/function/BinaryOperator;

    .line 5
    .line 6
    iput-object p2, p0, Lj$/util/stream/x4;->i:Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    iput-object p3, p0, Lj$/util/stream/x4;->j:Ljava/util/function/Supplier;

    .line 9
    .line 10
    iput-object p4, p0, Lj$/util/stream/x4;->k:Lj$/util/stream/Collector;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final Q()Lj$/util/stream/e5;
    .locals 4

    .line 1
    new-instance v0, Lj$/util/stream/v4;

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/x4;->h:Ljava/util/function/BinaryOperator;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    iget-object v3, p0, Lj$/util/stream/x4;->i:Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    iget-object p0, p0, Lj$/util/stream/x4;->j:Ljava/util/function/Supplier;

    .line 9
    .line 10
    invoke-direct {v0, v1, v3, p0, v2}, Lj$/util/stream/v4;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;B)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public final e()I
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/util/stream/x4;->k:Lj$/util/stream/Collector;

    .line 2
    .line 3
    invoke-interface {p0}, Lj$/util/stream/Collector;->characteristics()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Lj$/util/stream/Collector$Characteristics;->UNORDERED:Lj$/util/stream/Collector$Characteristics;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    sget p0, Lj$/util/stream/t7;->r:I

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method
