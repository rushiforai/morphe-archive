.class public final enum Lrjh;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lrjh;

.field public static final enum b:Lrjh;

.field public static final enum c:Lrjh;

.field public static final enum d:Lrjh;

.field public static final enum e:Lrjh;

.field public static final enum f:Lrjh;

.field private static final synthetic h:[Lrjh;


# instance fields
.field final g:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lrjh;

    .line 2
    .line 3
    const-string v1, "UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lrjh;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lrjh;->a:Lrjh;

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    new-array v1, v1, [Lrjh;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lrjh;

    .line 17
    .line 18
    const-string v2, "NO_CONNECTION"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Lrjh;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lrjh;->b:Lrjh;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lrjh;

    .line 29
    .line 30
    const-string v2, "METERED"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    const/4 v4, 0x3

    .line 34
    invoke-direct {v0, v2, v3, v4}, Lrjh;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lrjh;->c:Lrjh;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lrjh;

    .line 42
    .line 43
    const-string v2, "NON_METERED"

    .line 44
    .line 45
    const/4 v5, 0x4

    .line 46
    invoke-direct {v0, v2, v4, v5}, Lrjh;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lrjh;->d:Lrjh;

    .line 50
    .line 51
    aput-object v0, v1, v4

    .line 52
    .line 53
    new-instance v0, Lrjh;

    .line 54
    .line 55
    const-string v2, "CONNECTION_UNKNOWN"

    .line 56
    .line 57
    invoke-direct {v0, v2, v5, v3}, Lrjh;-><init>(Ljava/lang/String;II)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lrjh;->e:Lrjh;

    .line 61
    .line 62
    aput-object v0, v1, v5

    .line 63
    .line 64
    new-instance v0, Lrjh;

    .line 65
    .line 66
    const-string v2, "PROXIED"

    .line 67
    .line 68
    const/4 v3, 0x5

    .line 69
    invoke-direct {v0, v2, v3, v3}, Lrjh;-><init>(Ljava/lang/String;II)V

    .line 70
    .line 71
    .line 72
    sput-object v0, Lrjh;->f:Lrjh;

    .line 73
    .line 74
    aput-object v0, v1, v3

    .line 75
    .line 76
    sput-object v1, Lrjh;->h:[Lrjh;

    .line 77
    .line 78
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lrjh;->g:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lrjh;
    .locals 1

    .line 1
    sget-object v0, Lrjh;->h:[Lrjh;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lrjh;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lrjh;

    .line 8
    .line 9
    return-object v0
.end method
