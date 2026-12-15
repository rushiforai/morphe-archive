.class public final enum Lzsy;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lztp;


# static fields
.field public static final enum a:Lzsy;

.field public static final enum b:Lzsy;

.field public static final enum c:Lzsy;

.field public static final enum d:Lzsy;

.field private static final synthetic e:[Lzsy;


# instance fields
.field private final f:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lzsy;

    .line 2
    .line 3
    const-string v1, "UNION_ALL"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "UNION ALL"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lzsy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lzsy;->a:Lzsy;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    new-array v1, v1, [Lzsy;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lzsy;

    .line 19
    .line 20
    const-string v2, "UNION"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    invoke-direct {v0, v2, v3, v2}, Lzsy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lzsy;->b:Lzsy;

    .line 27
    .line 28
    aput-object v0, v1, v3

    .line 29
    .line 30
    new-instance v0, Lzsy;

    .line 31
    .line 32
    const-string v2, "INTERSECT"

    .line 33
    .line 34
    const/4 v3, 0x2

    .line 35
    invoke-direct {v0, v2, v3, v2}, Lzsy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lzsy;->c:Lzsy;

    .line 39
    .line 40
    aput-object v0, v1, v3

    .line 41
    .line 42
    new-instance v0, Lzsy;

    .line 43
    .line 44
    const-string v2, "EXCEPT"

    .line 45
    .line 46
    const/4 v3, 0x3

    .line 47
    invoke-direct {v0, v2, v3, v2}, Lzsy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Lzsy;->d:Lzsy;

    .line 51
    .line 52
    aput-object v0, v1, v3

    .line 53
    .line 54
    sput-object v1, Lzsy;->e:[Lzsy;

    .line 55
    .line 56
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 57
    .line 58
    .line 59
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lzsy;->f:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lzsy;
    .locals 1

    .line 1
    sget-object v0, Lzsy;->e:[Lzsy;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lzsy;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lzsy;->f:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
