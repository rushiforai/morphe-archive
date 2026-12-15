.class public final enum Ljah;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ljah;

.field public static final enum b:Ljah;

.field public static final enum c:Ljah;

.field public static final enum d:Ljah;

.field public static final enum e:Ljah;

.field public static final enum f:Ljah;

.field private static final synthetic g:[Ljah;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Ljah;

    .line 2
    .line 3
    const-string v1, "LOCAL_ENGINE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Ljah;->a:Ljah;

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    new-array v1, v1, [Ljah;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Ljah;

    .line 17
    .line 18
    const-string v2, "SERVER_ENGINE"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Ljah;->b:Ljah;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Ljah;

    .line 29
    .line 30
    const-string v2, "SERVER_ENGINE_WITH_FALLBACK"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Ljah;->c:Ljah;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Ljah;

    .line 41
    .line 42
    const-string v2, "GEMMA_ENGINE_WITH_SERVER_AND_LOCAL_FALLBACK"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Ljah;->d:Ljah;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    new-instance v0, Ljah;

    .line 53
    .line 54
    const-string v2, "GEMMA_ENGINE_WITH_LOCAL_FALLBACK"

    .line 55
    .line 56
    const/4 v3, 0x4

    .line 57
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Ljah;->e:Ljah;

    .line 61
    .line 62
    aput-object v0, v1, v3

    .line 63
    .line 64
    new-instance v0, Ljah;

    .line 65
    .line 66
    const-string v2, "GEMMA_ENGINE"

    .line 67
    .line 68
    const/4 v3, 0x5

    .line 69
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 70
    .line 71
    .line 72
    sput-object v0, Ljah;->f:Ljah;

    .line 73
    .line 74
    aput-object v0, v1, v3

    .line 75
    .line 76
    sput-object v1, Ljah;->g:[Ljah;

    .line 77
    .line 78
    return-void
.end method

.method public static values()[Ljah;
    .locals 1

    .line 1
    sget-object v0, Ljah;->g:[Ljah;

    .line 2
    .line 3
    invoke-virtual {v0}, [Ljah;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ljah;

    .line 8
    .line 9
    return-object v0
.end method
