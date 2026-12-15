.class public final enum Lj$/util/stream/s7;
.super Ljava/lang/Enum;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# static fields
.field public static final enum OP:Lj$/util/stream/s7;

.field public static final enum SPLITERATOR:Lj$/util/stream/s7;

.field public static final enum STREAM:Lj$/util/stream/s7;

.field public static final enum TERMINAL_OP:Lj$/util/stream/s7;

.field public static final enum UPSTREAM_TERMINAL_OP:Lj$/util/stream/s7;

.field public static final synthetic a:[Lj$/util/stream/s7;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lj$/util/stream/s7;

    .line 2
    .line 3
    const-string v1, "SPLITERATOR"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lj$/util/stream/s7;->SPLITERATOR:Lj$/util/stream/s7;

    .line 10
    .line 11
    const/4 v1, 0x5

    .line 12
    new-array v1, v1, [Lj$/util/stream/s7;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lj$/util/stream/s7;

    .line 17
    .line 18
    const-string v2, "STREAM"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lj$/util/stream/s7;->STREAM:Lj$/util/stream/s7;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lj$/util/stream/s7;

    .line 29
    .line 30
    const-string v2, "OP"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lj$/util/stream/s7;->OP:Lj$/util/stream/s7;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Lj$/util/stream/s7;

    .line 41
    .line 42
    const-string v2, "TERMINAL_OP"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lj$/util/stream/s7;->TERMINAL_OP:Lj$/util/stream/s7;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    new-instance v0, Lj$/util/stream/s7;

    .line 53
    .line 54
    const-string v2, "UPSTREAM_TERMINAL_OP"

    .line 55
    .line 56
    const/4 v3, 0x4

    .line 57
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lj$/util/stream/s7;->UPSTREAM_TERMINAL_OP:Lj$/util/stream/s7;

    .line 61
    .line 62
    aput-object v0, v1, v3

    .line 63
    .line 64
    sput-object v1, Lj$/util/stream/s7;->a:[Lj$/util/stream/s7;

    .line 65
    .line 66
    return-void
.end method

.method public static valueOf(Ljava/lang/String;)Lj$/util/stream/s7;
    .locals 1

    .line 1
    const-class v0, Lj$/util/stream/s7;

    .line 2
    .line 3
    invoke-static {v0, p0}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lj$/util/stream/s7;

    .line 8
    .line 9
    return-object p0
.end method

.method public static values()[Lj$/util/stream/s7;
    .locals 1

    .line 1
    sget-object v0, Lj$/util/stream/s7;->a:[Lj$/util/stream/s7;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lj$/util/stream/s7;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lj$/util/stream/s7;

    .line 8
    .line 9
    return-object v0
.end method
