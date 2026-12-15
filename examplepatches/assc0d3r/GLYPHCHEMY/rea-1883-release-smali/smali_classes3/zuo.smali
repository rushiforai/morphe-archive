.class public final enum Lzuo;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lztp;


# static fields
.field public static final enum a:Lzuo;

.field public static final enum b:Lzuo;

.field public static final enum c:Lzuo;

.field public static final enum d:Lzuo;

.field public static final enum e:Lzuo;

.field private static final synthetic f:[Lzuo;


# instance fields
.field private final g:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lzuo;

    .line 2
    .line 3
    const-string v1, "MINUS"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "-"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lzuo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lzuo;->a:Lzuo;

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    new-array v1, v1, [Lzuo;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lzuo;

    .line 19
    .line 20
    const-string v2, "PLUS"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "+"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lzuo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lzuo;->b:Lzuo;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lzuo;

    .line 33
    .line 34
    const-string v2, "BITWISE_NEGATE"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "~"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lzuo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lzuo;->c:Lzuo;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lzuo;

    .line 47
    .line 48
    const-string v2, "NOT"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    invoke-direct {v0, v2, v3, v2}, Lzuo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 52
    .line 53
    .line 54
    sput-object v0, Lzuo;->d:Lzuo;

    .line 55
    .line 56
    aput-object v0, v1, v3

    .line 57
    .line 58
    new-instance v0, Lzuo;

    .line 59
    .line 60
    const-string v2, "EXISTS"

    .line 61
    .line 62
    const/4 v3, 0x4

    .line 63
    invoke-direct {v0, v2, v3, v2}, Lzuo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 64
    .line 65
    .line 66
    sput-object v0, Lzuo;->e:Lzuo;

    .line 67
    .line 68
    aput-object v0, v1, v3

    .line 69
    .line 70
    sput-object v1, Lzuo;->f:[Lzuo;

    .line 71
    .line 72
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 73
    .line 74
    .line 75
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lzuo;->g:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lzuo;
    .locals 1

    .line 1
    sget-object v0, Lzuo;->f:[Lzuo;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lzuo;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lzuo;->g:Ljava/lang/String;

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
