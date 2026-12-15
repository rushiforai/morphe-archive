.class public final enum Ldsa;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ldsa;

.field public static final enum b:Ldsa;

.field public static final enum c:Ldsa;

.field public static final enum d:Ldsa;

.field public static final synthetic e:Lacwt;

.field private static final synthetic g:[Ldsa;


# instance fields
.field public final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    new-instance v0, Ldsa;

    .line 2
    .line 3
    const-string v1, "SMALL"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    invoke-direct {v0, v1, v2, v3}, Ldsa;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Ldsa;->a:Ldsa;

    .line 11
    .line 12
    const/4 v1, 0x4

    .line 13
    new-array v4, v1, [Ldsa;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Ldsa;

    .line 18
    .line 19
    const-string v2, "HALF"

    .line 20
    .line 21
    const/4 v5, 0x1

    .line 22
    const/4 v6, 0x3

    .line 23
    invoke-direct {v0, v2, v5, v6}, Ldsa;-><init>(Ljava/lang/String;II)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Ldsa;->b:Ldsa;

    .line 27
    .line 28
    aput-object v0, v4, v5

    .line 29
    .line 30
    new-instance v0, Ldsa;

    .line 31
    .line 32
    const-string v2, "MEDIUM"

    .line 33
    .line 34
    invoke-direct {v0, v2, v3, v1}, Ldsa;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Ldsa;->c:Ldsa;

    .line 38
    .line 39
    aput-object v0, v4, v3

    .line 40
    .line 41
    new-instance v0, Ldsa;

    .line 42
    .line 43
    const-string v1, "LARGE"

    .line 44
    .line 45
    const/4 v2, 0x6

    .line 46
    invoke-direct {v0, v1, v6, v2}, Ldsa;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Ldsa;->d:Ldsa;

    .line 50
    .line 51
    aput-object v0, v4, v6

    .line 52
    .line 53
    sput-object v4, Ldsa;->g:[Ldsa;

    .line 54
    .line 55
    invoke-static {v4}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Ldsa;->e:Lacwt;

    .line 60
    .line 61
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Ldsa;->f:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ldsa;
    .locals 1

    .line 1
    sget-object v0, Ldsa;->g:[Ldsa;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ldsa;

    .line 8
    .line 9
    return-object v0
.end method
