.class public final enum Lduj;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lduj;

.field public static final enum b:Lduj;

.field public static final enum c:Lduj;

.field public static final enum d:Lduj;

.field private static final synthetic f:[Lduj;


# instance fields
.field public final e:F


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lduj;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "ZERO"

    .line 5
    .line 6
    const/4 v3, 0x0

    .line 7
    invoke-direct {v0, v2, v3, v1}, Lduj;-><init>(Ljava/lang/String;IF)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lduj;->a:Lduj;

    .line 11
    .line 12
    const/4 v1, 0x4

    .line 13
    new-array v1, v1, [Lduj;

    .line 14
    .line 15
    aput-object v0, v1, v3

    .line 16
    .line 17
    new-instance v0, Lduj;

    .line 18
    .line 19
    const/high16 v2, 0x3f000000    # 0.5f

    .line 20
    .line 21
    const-string v3, "LOW"

    .line 22
    .line 23
    const/4 v4, 0x1

    .line 24
    invoke-direct {v0, v3, v4, v2}, Lduj;-><init>(Ljava/lang/String;IF)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lduj;->b:Lduj;

    .line 28
    .line 29
    aput-object v0, v1, v4

    .line 30
    .line 31
    new-instance v0, Lduj;

    .line 32
    .line 33
    const/high16 v2, 0x3f800000    # 1.0f

    .line 34
    .line 35
    const-string v3, "NORMAL"

    .line 36
    .line 37
    const/4 v4, 0x2

    .line 38
    invoke-direct {v0, v3, v4, v2}, Lduj;-><init>(Ljava/lang/String;IF)V

    .line 39
    .line 40
    .line 41
    sput-object v0, Lduj;->c:Lduj;

    .line 42
    .line 43
    aput-object v0, v1, v4

    .line 44
    .line 45
    new-instance v0, Lduj;

    .line 46
    .line 47
    const/high16 v2, 0x3fc00000    # 1.5f

    .line 48
    .line 49
    const-string v3, "HIGH"

    .line 50
    .line 51
    const/4 v4, 0x3

    .line 52
    invoke-direct {v0, v3, v4, v2}, Lduj;-><init>(Ljava/lang/String;IF)V

    .line 53
    .line 54
    .line 55
    sput-object v0, Lduj;->d:Lduj;

    .line 56
    .line 57
    aput-object v0, v1, v4

    .line 58
    .line 59
    sput-object v1, Lduj;->f:[Lduj;

    .line 60
    .line 61
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IF)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lduj;->e:F

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lduj;
    .locals 1

    .line 1
    sget-object v0, Lduj;->f:[Lduj;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lduj;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lduj;

    .line 8
    .line 9
    return-object v0
.end method
