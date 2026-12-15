.class public final enum Lztl;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lztp;


# static fields
.field public static final enum a:Lztl;

.field public static final enum b:Lztl;

.field public static final enum c:Lztl;

.field public static final enum d:Lztl;

.field public static final enum e:Lztl;

.field public static final enum f:Lztl;

.field private static final synthetic g:[Lztl;


# instance fields
.field private final h:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lztl;

    .line 2
    .line 3
    const-string v1, "COMMA"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, ","

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lztl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lztl;->a:Lztl;

    .line 12
    .line 13
    const/4 v1, 0x6

    .line 14
    new-array v1, v1, [Lztl;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lztl;

    .line 19
    .line 20
    const-string v2, "JOIN"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    invoke-direct {v0, v2, v3, v2}, Lztl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lztl;->b:Lztl;

    .line 27
    .line 28
    aput-object v0, v1, v3

    .line 29
    .line 30
    new-instance v0, Lztl;

    .line 31
    .line 32
    const-string v2, "INNER_JOIN"

    .line 33
    .line 34
    const/4 v3, 0x2

    .line 35
    const-string v4, "INNER JOIN"

    .line 36
    .line 37
    invoke-direct {v0, v2, v3, v4}, Lztl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 38
    .line 39
    .line 40
    sput-object v0, Lztl;->c:Lztl;

    .line 41
    .line 42
    aput-object v0, v1, v3

    .line 43
    .line 44
    new-instance v0, Lztl;

    .line 45
    .line 46
    const-string v2, "CROSS_JOIN"

    .line 47
    .line 48
    const/4 v3, 0x3

    .line 49
    const-string v4, "CROSS JOIN"

    .line 50
    .line 51
    invoke-direct {v0, v2, v3, v4}, Lztl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 52
    .line 53
    .line 54
    sput-object v0, Lztl;->d:Lztl;

    .line 55
    .line 56
    aput-object v0, v1, v3

    .line 57
    .line 58
    new-instance v0, Lztl;

    .line 59
    .line 60
    const-string v2, "LEFT_JOIN"

    .line 61
    .line 62
    const/4 v3, 0x4

    .line 63
    const-string v4, "LEFT JOIN"

    .line 64
    .line 65
    invoke-direct {v0, v2, v3, v4}, Lztl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 66
    .line 67
    .line 68
    sput-object v0, Lztl;->e:Lztl;

    .line 69
    .line 70
    aput-object v0, v1, v3

    .line 71
    .line 72
    new-instance v0, Lztl;

    .line 73
    .line 74
    const-string v2, "LEFT_OUTER_JOIN"

    .line 75
    .line 76
    const/4 v3, 0x5

    .line 77
    const-string v4, "LEFT OUTER JOIN"

    .line 78
    .line 79
    invoke-direct {v0, v2, v3, v4}, Lztl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 80
    .line 81
    .line 82
    sput-object v0, Lztl;->f:Lztl;

    .line 83
    .line 84
    aput-object v0, v1, v3

    .line 85
    .line 86
    sput-object v1, Lztl;->g:[Lztl;

    .line 87
    .line 88
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 89
    .line 90
    .line 91
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lztl;->h:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lztl;
    .locals 1

    .line 1
    sget-object v0, Lztl;->g:[Lztl;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lztl;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lztl;->h:Ljava/lang/String;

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
