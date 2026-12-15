.class public final Lj$/util/stream/o4;
.super Lj$/util/stream/l4;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic h:B

.field public final synthetic i:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(BLjava/lang/Object;)V
    .locals 0

    .line 1
    iput-byte p1, p0, Lj$/util/stream/o4;->h:B

    .line 2
    .line 3
    iput-object p2, p0, Lj$/util/stream/o4;->i:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final Q()Lj$/util/stream/e5;
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/o4;->h:B

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    iget-object p0, p0, Lj$/util/stream/o4;->i:Ljava/lang/Object;

    .line 10
    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    new-instance v0, Lj$/util/stream/a5;

    .line 14
    .line 15
    check-cast p0, Ljava/util/function/IntBinaryOperator;

    .line 16
    .line 17
    invoke-direct {v0, p0}, Lj$/util/stream/a5;-><init>(Ljava/util/function/IntBinaryOperator;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    new-instance v0, Lj$/util/stream/w4;

    .line 22
    .line 23
    check-cast p0, Ljava/util/function/BinaryOperator;

    .line 24
    .line 25
    invoke-direct {v0, p0}, Lj$/util/stream/w4;-><init>(Ljava/util/function/BinaryOperator;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    new-instance v0, Lj$/util/stream/r4;

    .line 30
    .line 31
    iget-object p0, p0, Lj$/util/stream/o4;->i:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Ljava/util/function/DoubleBinaryOperator;

    .line 34
    .line 35
    invoke-direct {v0, p0}, Lj$/util/stream/r4;-><init>(Ljava/util/function/DoubleBinaryOperator;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_2
    new-instance v0, Lj$/util/stream/d5;

    .line 40
    .line 41
    iget-object p0, p0, Lj$/util/stream/o4;->i:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Ljava/util/function/LongBinaryOperator;

    .line 44
    .line 45
    invoke-direct {v0, p0}, Lj$/util/stream/d5;-><init>(Ljava/util/function/LongBinaryOperator;)V

    .line 46
    .line 47
    .line 48
    :goto_0
    return-object v0
.end method
