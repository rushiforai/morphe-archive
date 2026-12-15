.class public final enum Lnji;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lnji;

.field public static final enum b:Lnji;

.field public static final enum c:Lnji;

.field public static final enum d:Lnji;

.field public static final enum e:Lnji;

.field private static final synthetic g:[Lnji;


# instance fields
.field final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lnji;

    .line 2
    .line 3
    const-string v1, "MEMORY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lnji;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lnji;->a:Lnji;

    .line 11
    .line 12
    const/4 v1, 0x5

    .line 13
    new-array v4, v1, [Lnji;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Lnji;

    .line 18
    .line 19
    const-string v2, "MEMORY_SUPPLIER"

    .line 20
    .line 21
    const/4 v5, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v5}, Lnji;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lnji;->b:Lnji;

    .line 26
    .line 27
    aput-object v0, v4, v3

    .line 28
    .line 29
    new-instance v0, Lnji;

    .line 30
    .line 31
    const-string v2, "FILE"

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    invoke-direct {v0, v2, v5, v3}, Lnji;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lnji;->c:Lnji;

    .line 38
    .line 39
    aput-object v0, v4, v5

    .line 40
    .line 41
    new-instance v0, Lnji;

    .line 42
    .line 43
    const-string v2, "SUPPLIER"

    .line 44
    .line 45
    const/4 v5, 0x4

    .line 46
    invoke-direct {v0, v2, v3, v5}, Lnji;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lnji;->d:Lnji;

    .line 50
    .line 51
    aput-object v0, v4, v3

    .line 52
    .line 53
    new-instance v0, Lnji;

    .line 54
    .line 55
    const-string v2, "ANY"

    .line 56
    .line 57
    invoke-direct {v0, v2, v5, v1}, Lnji;-><init>(Ljava/lang/String;II)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lnji;->e:Lnji;

    .line 61
    .line 62
    aput-object v0, v4, v5

    .line 63
    .line 64
    sput-object v4, Lnji;->g:[Lnji;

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
    iput p3, p0, Lnji;->f:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lnji;
    .locals 1

    .line 1
    sget-object v0, Lnji;->g:[Lnji;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lnji;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lnji;

    .line 8
    .line 9
    return-object v0
.end method
