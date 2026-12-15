.class public final enum Lmtl;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lmtl;

.field public static final enum b:Lmtl;

.field public static final enum c:Lmtl;

.field public static final enum d:Lmtl;

.field public static final enum e:Lmtl;

.field private static final synthetic g:[Lmtl;


# instance fields
.field public final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lmtl;

    .line 2
    .line 3
    const-string v1, "ACTION_TAB"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lmtl;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lmtl;->a:Lmtl;

    .line 11
    .line 12
    const/4 v1, 0x5

    .line 13
    new-array v4, v1, [Lmtl;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Lmtl;

    .line 18
    .line 19
    const-string v2, "ACTION_SHIFT_TAB"

    .line 20
    .line 21
    const/4 v5, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v5}, Lmtl;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lmtl;->b:Lmtl;

    .line 26
    .line 27
    aput-object v0, v4, v3

    .line 28
    .line 29
    new-instance v0, Lmtl;

    .line 30
    .line 31
    const-string v2, "ACTION_DIRECTION"

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    invoke-direct {v0, v2, v5, v3}, Lmtl;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lmtl;->c:Lmtl;

    .line 38
    .line 39
    aput-object v0, v4, v5

    .line 40
    .line 41
    new-instance v0, Lmtl;

    .line 42
    .line 43
    const-string v2, "ACTION_ENTER"

    .line 44
    .line 45
    const/4 v5, 0x4

    .line 46
    invoke-direct {v0, v2, v3, v5}, Lmtl;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lmtl;->d:Lmtl;

    .line 50
    .line 51
    aput-object v0, v4, v3

    .line 52
    .line 53
    new-instance v0, Lmtl;

    .line 54
    .line 55
    const-string v2, "ACTION_UNKNOWN"

    .line 56
    .line 57
    invoke-direct {v0, v2, v5, v1}, Lmtl;-><init>(Ljava/lang/String;II)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lmtl;->e:Lmtl;

    .line 61
    .line 62
    aput-object v0, v4, v5

    .line 63
    .line 64
    sput-object v4, Lmtl;->g:[Lmtl;

    .line 65
    .line 66
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lmtl;->f:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lmtl;
    .locals 1

    .line 1
    sget-object v0, Lmtl;->g:[Lmtl;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lmtl;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lmtl;

    .line 8
    .line 9
    return-object v0
.end method
