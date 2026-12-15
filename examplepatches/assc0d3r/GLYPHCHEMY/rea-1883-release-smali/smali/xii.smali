.class public final enum Lxii;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lxii;

.field public static final enum b:Lxii;

.field public static final enum c:Lxii;

.field public static final enum d:Lxii;

.field public static final enum e:Lxii;

.field private static final synthetic g:[Lxii;


# instance fields
.field public final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lxii;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    const-string v2, "SMALL"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v0, v2, v3, v1}, Lxii;-><init>(Ljava/lang/String;II)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lxii;->a:Lxii;

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    new-array v1, v1, [Lxii;

    .line 15
    .line 16
    aput-object v0, v1, v3

    .line 17
    .line 18
    new-instance v0, Lxii;

    .line 19
    .line 20
    const/16 v2, 0x14

    .line 21
    .line 22
    const-string v4, "MEDIUM"

    .line 23
    .line 24
    const/4 v5, 0x1

    .line 25
    invoke-direct {v0, v4, v5, v2}, Lxii;-><init>(Ljava/lang/String;II)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lxii;->b:Lxii;

    .line 29
    .line 30
    aput-object v0, v1, v5

    .line 31
    .line 32
    new-instance v0, Lxii;

    .line 33
    .line 34
    const/16 v2, 0x32

    .line 35
    .line 36
    const-string v4, "LARGE"

    .line 37
    .line 38
    const/4 v5, 0x2

    .line 39
    invoke-direct {v0, v4, v5, v2}, Lxii;-><init>(Ljava/lang/String;II)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lxii;->c:Lxii;

    .line 43
    .line 44
    aput-object v0, v1, v5

    .line 45
    .line 46
    new-instance v0, Lxii;

    .line 47
    .line 48
    const/4 v2, -0x1

    .line 49
    const-string v4, "FULL"

    .line 50
    .line 51
    const/4 v5, 0x3

    .line 52
    invoke-direct {v0, v4, v5, v2}, Lxii;-><init>(Ljava/lang/String;II)V

    .line 53
    .line 54
    .line 55
    sput-object v0, Lxii;->d:Lxii;

    .line 56
    .line 57
    aput-object v0, v1, v5

    .line 58
    .line 59
    new-instance v0, Lxii;

    .line 60
    .line 61
    const-string v2, "NONE"

    .line 62
    .line 63
    const/4 v4, 0x4

    .line 64
    invoke-direct {v0, v2, v4, v3}, Lxii;-><init>(Ljava/lang/String;II)V

    .line 65
    .line 66
    .line 67
    sput-object v0, Lxii;->e:Lxii;

    .line 68
    .line 69
    aput-object v0, v1, v4

    .line 70
    .line 71
    sput-object v1, Lxii;->g:[Lxii;

    .line 72
    .line 73
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lxii;->f:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lxii;
    .locals 1

    .line 1
    sget-object v0, Lxii;->g:[Lxii;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lxii;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lxii;

    .line 8
    .line 9
    return-object v0
.end method
