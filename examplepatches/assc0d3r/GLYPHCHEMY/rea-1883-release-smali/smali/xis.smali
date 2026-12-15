.class public final enum Lxis;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lxis;

.field public static final enum b:Lxis;

.field public static final enum c:Lxis;

.field public static final enum d:Lxis;

.field public static final enum e:Lxis;

.field private static final synthetic g:[Lxis;


# instance fields
.field public final f:Z


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lxis;

    .line 2
    .line 3
    const-string v1, "GENERAL"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lxis;-><init>(Ljava/lang/String;IZ)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lxis;->a:Lxis;

    .line 11
    .line 12
    const/4 v1, 0x5

    .line 13
    new-array v1, v1, [Lxis;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lxis;

    .line 18
    .line 19
    const-string v4, "BOOLEAN"

    .line 20
    .line 21
    invoke-direct {v0, v4, v3, v2}, Lxis;-><init>(Ljava/lang/String;IZ)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lxis;->b:Lxis;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lxis;

    .line 29
    .line 30
    const-string v4, "CHARACTER"

    .line 31
    .line 32
    const/4 v5, 0x2

    .line 33
    invoke-direct {v0, v4, v5, v2}, Lxis;-><init>(Ljava/lang/String;IZ)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lxis;->c:Lxis;

    .line 37
    .line 38
    aput-object v0, v1, v5

    .line 39
    .line 40
    new-instance v0, Lxis;

    .line 41
    .line 42
    const-string v4, "INTEGRAL"

    .line 43
    .line 44
    const/4 v5, 0x3

    .line 45
    invoke-direct {v0, v4, v5, v2}, Lxis;-><init>(Ljava/lang/String;IZ)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lxis;->d:Lxis;

    .line 49
    .line 50
    aput-object v0, v1, v5

    .line 51
    .line 52
    new-instance v0, Lxis;

    .line 53
    .line 54
    const-string v2, "FLOAT"

    .line 55
    .line 56
    const/4 v4, 0x4

    .line 57
    invoke-direct {v0, v2, v4, v3}, Lxis;-><init>(Ljava/lang/String;IZ)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lxis;->e:Lxis;

    .line 61
    .line 62
    aput-object v0, v1, v4

    .line 63
    .line 64
    sput-object v1, Lxis;->g:[Lxis;

    .line 65
    .line 66
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IZ)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-boolean p3, p0, Lxis;->f:Z

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lxis;
    .locals 1

    .line 1
    sget-object v0, Lxis;->g:[Lxis;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lxis;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lxis;

    .line 8
    .line 9
    return-object v0
.end method
