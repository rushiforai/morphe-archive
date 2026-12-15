.class public final enum Lffx;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lffx;

.field public static final enum b:Lffx;

.field public static final enum c:Lffx;

.field public static final enum d:Lffx;

.field private static final synthetic f:[Lffx;


# instance fields
.field public final e:F


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lffx;

    .line 2
    .line 3
    const/high16 v1, 0x3ff00000    # 1.875f

    .line 4
    .line 5
    const-string v2, "LARGE"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v0, v2, v3, v1}, Lffx;-><init>(Ljava/lang/String;IF)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lffx;->a:Lffx;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    new-array v1, v1, [Lffx;

    .line 15
    .line 16
    aput-object v0, v1, v3

    .line 17
    .line 18
    new-instance v0, Lffx;

    .line 19
    .line 20
    const/high16 v2, 0x3fc00000    # 1.5f

    .line 21
    .line 22
    const-string v3, "MEDIUM"

    .line 23
    .line 24
    const/4 v4, 0x1

    .line 25
    invoke-direct {v0, v3, v4, v2}, Lffx;-><init>(Ljava/lang/String;IF)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lffx;->b:Lffx;

    .line 29
    .line 30
    aput-object v0, v1, v4

    .line 31
    .line 32
    new-instance v0, Lffx;

    .line 33
    .line 34
    const/high16 v2, 0x3f900000    # 1.125f

    .line 35
    .line 36
    const-string v3, "SMALL"

    .line 37
    .line 38
    const/4 v4, 0x2

    .line 39
    invoke-direct {v0, v3, v4, v2}, Lffx;-><init>(Ljava/lang/String;IF)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lffx;->c:Lffx;

    .line 43
    .line 44
    aput-object v0, v1, v4

    .line 45
    .line 46
    new-instance v0, Lffx;

    .line 47
    .line 48
    const/high16 v2, 0x3f800000    # 1.0f

    .line 49
    .line 50
    const-string v3, "X_SMALL"

    .line 51
    .line 52
    const/4 v4, 0x3

    .line 53
    invoke-direct {v0, v3, v4, v2}, Lffx;-><init>(Ljava/lang/String;IF)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lffx;->d:Lffx;

    .line 57
    .line 58
    aput-object v0, v1, v4

    .line 59
    .line 60
    sput-object v1, Lffx;->f:[Lffx;

    .line 61
    .line 62
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IF)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lffx;->e:F

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lffx;
    .locals 1

    .line 1
    sget-object v0, Lffx;->f:[Lffx;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lffx;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lffx;

    .line 8
    .line 9
    return-object v0
.end method
