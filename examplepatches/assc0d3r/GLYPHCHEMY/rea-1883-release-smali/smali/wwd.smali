.class public final Lwwd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/util/stream/Collector;

.field public static final b:Lj$/util/stream/Collector;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lohy;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Lohy;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Lwwb;

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    invoke-direct {v2, v3}, Lwwb;-><init>(I)V

    .line 11
    .line 12
    .line 13
    new-instance v4, Lstx;

    .line 14
    .line 15
    invoke-direct {v4, v1}, Lstx;-><init>(I)V

    .line 16
    .line 17
    .line 18
    new-instance v1, Lutv;

    .line 19
    .line 20
    const/4 v5, 0x6

    .line 21
    invoke-direct {v1, v5}, Lutv;-><init>(I)V

    .line 22
    .line 23
    .line 24
    new-array v5, v3, [Lj$/util/stream/Collector$Characteristics;

    .line 25
    .line 26
    invoke-static {v0, v2, v4, v1, v5}, Lj$/util/stream/Collector$-CC;->of(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;Ljava/util/function/BinaryOperator;Ljava/util/function/Function;[Lj$/util/stream/Collector$Characteristics;)Lj$/util/stream/Collector;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sput-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 31
    .line 32
    new-instance v0, Lonv;

    .line 33
    .line 34
    const/16 v1, 0xd

    .line 35
    .line 36
    invoke-direct {v0, v1}, Lonv;-><init>(I)V

    .line 37
    .line 38
    .line 39
    new-instance v1, Ljst;

    .line 40
    .line 41
    const/16 v2, 0x9

    .line 42
    .line 43
    invoke-direct {v1, v2}, Ljst;-><init>(I)V

    .line 44
    .line 45
    .line 46
    new-instance v2, Lstx;

    .line 47
    .line 48
    const/4 v4, 0x4

    .line 49
    invoke-direct {v2, v4}, Lstx;-><init>(I)V

    .line 50
    .line 51
    .line 52
    new-instance v4, Lutv;

    .line 53
    .line 54
    const/4 v5, 0x7

    .line 55
    invoke-direct {v4, v5}, Lutv;-><init>(I)V

    .line 56
    .line 57
    .line 58
    new-array v5, v3, [Lj$/util/stream/Collector$Characteristics;

    .line 59
    .line 60
    invoke-static {v0, v1, v2, v4, v5}, Lj$/util/stream/Collector$-CC;->of(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;Ljava/util/function/BinaryOperator;Ljava/util/function/Function;[Lj$/util/stream/Collector$Characteristics;)Lj$/util/stream/Collector;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    sput-object v0, Lwwd;->b:Lj$/util/stream/Collector;

    .line 65
    .line 66
    new-instance v0, Lonv;

    .line 67
    .line 68
    const/16 v1, 0xe

    .line 69
    .line 70
    invoke-direct {v0, v1}, Lonv;-><init>(I)V

    .line 71
    .line 72
    .line 73
    new-instance v2, Ljst;

    .line 74
    .line 75
    const/16 v4, 0xa

    .line 76
    .line 77
    invoke-direct {v2, v4}, Ljst;-><init>(I)V

    .line 78
    .line 79
    .line 80
    new-instance v4, Lwwa;

    .line 81
    .line 82
    invoke-direct {v4, v3}, Lwwa;-><init>(I)V

    .line 83
    .line 84
    .line 85
    new-instance v5, Lrrf;

    .line 86
    .line 87
    invoke-direct {v5, v1}, Lrrf;-><init>(I)V

    .line 88
    .line 89
    .line 90
    new-array v1, v3, [Lj$/util/stream/Collector$Characteristics;

    .line 91
    .line 92
    invoke-static {v0, v2, v4, v5, v1}, Lj$/util/stream/Collector$-CC;->of(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;Ljava/util/function/BinaryOperator;Ljava/util/function/Function;[Lj$/util/stream/Collector$Characteristics;)Lj$/util/stream/Collector;

    .line 93
    .line 94
    .line 95
    return-void
.end method

.method public static a(Ljava/util/function/Function;Ljava/util/function/Function;)Lj$/util/stream/Collector;
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 5
    .line 6
    .line 7
    new-instance v0, Lonv;

    .line 8
    .line 9
    const/16 v1, 0xf

    .line 10
    .line 11
    invoke-direct {v0, v1}, Lonv;-><init>(I)V

    .line 12
    .line 13
    .line 14
    new-instance v1, Lwwc;

    .line 15
    .line 16
    invoke-direct {v1, p0, p1}, Lwwc;-><init>(Ljava/util/function/Function;Ljava/util/function/Function;)V

    .line 17
    .line 18
    .line 19
    new-instance p0, Lstx;

    .line 20
    .line 21
    const/4 p1, 0x5

    .line 22
    invoke-direct {p0, p1}, Lstx;-><init>(I)V

    .line 23
    .line 24
    .line 25
    new-instance p1, Lutv;

    .line 26
    .line 27
    const/16 v2, 0x8

    .line 28
    .line 29
    invoke-direct {p1, v2}, Lutv;-><init>(I)V

    .line 30
    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    new-array v2, v2, [Lj$/util/stream/Collector$Characteristics;

    .line 34
    .line 35
    invoke-static {v0, v1, p0, p1, v2}, Lj$/util/stream/Collector$-CC;->of(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;Ljava/util/function/BinaryOperator;Ljava/util/function/Function;[Lj$/util/stream/Collector$Characteristics;)Lj$/util/stream/Collector;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0
.end method

.method public static b(Ljava/util/function/Function;Ljava/util/function/Function;Ljava/util/function/BinaryOperator;)Lj$/util/stream/Collector;
    .locals 2

    .line 1
    new-instance v0, Lonv;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lonv;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0, p1, p2, v0}, Lj$/util/stream/Collectors;->toMap(Ljava/util/function/Function;Ljava/util/function/Function;Ljava/util/function/BinaryOperator;Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    new-instance p1, Lutv;

    .line 13
    .line 14
    const/16 p2, 0x9

    .line 15
    .line 16
    invoke-direct {p1, p2}, Lutv;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-static {p0, p1}, Lj$/util/stream/Collectors;->collectingAndThen(Lj$/util/stream/Collector;Ljava/util/function/Function;)Lj$/util/stream/Collector;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method
