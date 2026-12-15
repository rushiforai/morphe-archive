.class public final Lj$/util/stream/q4;
.super Lj$/util/stream/l4;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic h:B

.field public final synthetic i:Ljava/lang/Object;

.field public final synthetic j:Ljava/lang/Object;

.field public final synthetic k:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;B)V
    .locals 0

    .line 1
    iput-byte p4, p0, Lj$/util/stream/q4;->h:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/util/stream/q4;->j:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lj$/util/stream/q4;->i:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p3, p0, Lj$/util/stream/q4;->k:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final Q()Lj$/util/stream/e5;
    .locals 5

    .line 1
    iget-object v0, p0, Lj$/util/stream/q4;->k:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/q4;->i:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v2, p0, Lj$/util/stream/q4;->j:Ljava/lang/Object;

    .line 6
    .line 7
    iget-byte p0, p0, Lj$/util/stream/q4;->h:B

    .line 8
    .line 9
    if-eqz p0, :cond_3

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    if-eq p0, v3, :cond_2

    .line 13
    .line 14
    const/4 v3, 0x2

    .line 15
    if-eq p0, v3, :cond_1

    .line 16
    .line 17
    const/4 v4, 0x3

    .line 18
    if-eq p0, v4, :cond_0

    .line 19
    .line 20
    new-instance p0, Lj$/util/stream/b5;

    .line 21
    .line 22
    check-cast v0, Ljava/util/function/Supplier;

    .line 23
    .line 24
    check-cast v2, Ljava/util/function/ObjIntConsumer;

    .line 25
    .line 26
    check-cast v1, Lj$/util/stream/q;

    .line 27
    .line 28
    invoke-direct {p0, v0, v2, v1}, Lj$/util/stream/b5;-><init>(Ljava/util/function/Supplier;Ljava/util/function/ObjIntConsumer;Lj$/util/stream/q;)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    new-instance p0, Lj$/util/stream/v4;

    .line 33
    .line 34
    check-cast v0, Ljava/util/function/Supplier;

    .line 35
    .line 36
    check-cast v2, Ljava/util/function/BiConsumer;

    .line 37
    .line 38
    check-cast v1, Ljava/util/function/BiConsumer;

    .line 39
    .line 40
    invoke-direct {p0, v1, v2, v0, v3}, Lj$/util/stream/v4;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;B)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    new-instance p0, Lj$/util/stream/v4;

    .line 45
    .line 46
    check-cast v2, Ljava/util/function/BiFunction;

    .line 47
    .line 48
    check-cast v1, Ljava/util/function/BinaryOperator;

    .line 49
    .line 50
    const/4 v3, 0x0

    .line 51
    invoke-direct {p0, v1, v2, v0, v3}, Lj$/util/stream/v4;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;B)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    new-instance p0, Lj$/util/stream/t4;

    .line 56
    .line 57
    check-cast v0, Ljava/util/function/Supplier;

    .line 58
    .line 59
    check-cast v2, Ljava/util/function/ObjDoubleConsumer;

    .line 60
    .line 61
    check-cast v1, Lj$/util/stream/q;

    .line 62
    .line 63
    invoke-direct {p0, v0, v2, v1}, Lj$/util/stream/t4;-><init>(Ljava/util/function/Supplier;Ljava/util/function/ObjDoubleConsumer;Lj$/util/stream/q;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_3
    new-instance p0, Lj$/util/stream/n4;

    .line 68
    .line 69
    check-cast v0, Ljava/util/function/Supplier;

    .line 70
    .line 71
    check-cast v2, Ljava/util/function/ObjLongConsumer;

    .line 72
    .line 73
    check-cast v1, Lj$/util/stream/q;

    .line 74
    .line 75
    invoke-direct {p0, v0, v2, v1}, Lj$/util/stream/n4;-><init>(Ljava/util/function/Supplier;Ljava/util/function/ObjLongConsumer;Lj$/util/stream/q;)V

    .line 76
    .line 77
    .line 78
    :goto_0
    return-object p0
.end method
