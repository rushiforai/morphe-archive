.class public final enum Lgyj;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lgym;


# static fields
.field public static final enum a:Lgyj;

.field public static final enum b:Lgyj;

.field public static final enum c:Lgyj;

.field public static final enum d:Lgyj;

.field public static final enum e:Lgyj;

.field public static final enum f:Lgyj;

.field public static final enum g:Lgyj;

.field public static final enum h:Lgyj;

.field private static final synthetic i:[Lgyj;


# instance fields
.field private final j:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lgyj;

    .line 2
    .line 3
    const-string v1, "QUERY_IS_BLOCKED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lgyj;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lgyj;->a:Lgyj;

    .line 11
    .line 12
    const/16 v1, 0x8

    .line 13
    .line 14
    new-array v4, v1, [Lgyj;

    .line 15
    .line 16
    aput-object v0, v4, v2

    .line 17
    .line 18
    new-instance v0, Lgyj;

    .line 19
    .line 20
    const-string v2, "FAILED_FROM_SERVER"

    .line 21
    .line 22
    const/4 v5, 0x2

    .line 23
    invoke-direct {v0, v2, v3, v5}, Lgyj;-><init>(Ljava/lang/String;II)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lgyj;->b:Lgyj;

    .line 27
    .line 28
    aput-object v0, v4, v3

    .line 29
    .line 30
    new-instance v0, Lgyj;

    .line 31
    .line 32
    const-string v2, "FAILED_TO_PARSE_RESPONSE_FROM_SERVER"

    .line 33
    .line 34
    const/4 v3, 0x3

    .line 35
    invoke-direct {v0, v2, v5, v3}, Lgyj;-><init>(Ljava/lang/String;II)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lgyj;->c:Lgyj;

    .line 39
    .line 40
    aput-object v0, v4, v5

    .line 41
    .line 42
    new-instance v0, Lgyj;

    .line 43
    .line 44
    const-string v2, "SUCCESS_WITH_EMPTY_RESULT_FROM_SERVER"

    .line 45
    .line 46
    const/4 v5, 0x4

    .line 47
    invoke-direct {v0, v2, v3, v5}, Lgyj;-><init>(Ljava/lang/String;II)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Lgyj;->d:Lgyj;

    .line 51
    .line 52
    aput-object v0, v4, v3

    .line 53
    .line 54
    new-instance v0, Lgyj;

    .line 55
    .line 56
    const-string v2, "SUCCESS_FROM_SERVER"

    .line 57
    .line 58
    const/4 v3, 0x5

    .line 59
    invoke-direct {v0, v2, v5, v3}, Lgyj;-><init>(Ljava/lang/String;II)V

    .line 60
    .line 61
    .line 62
    sput-object v0, Lgyj;->e:Lgyj;

    .line 63
    .line 64
    aput-object v0, v4, v5

    .line 65
    .line 66
    new-instance v0, Lgyj;

    .line 67
    .line 68
    const-string v2, "NO_NETWORK"

    .line 69
    .line 70
    const/4 v5, 0x6

    .line 71
    invoke-direct {v0, v2, v3, v5}, Lgyj;-><init>(Ljava/lang/String;II)V

    .line 72
    .line 73
    .line 74
    sput-object v0, Lgyj;->f:Lgyj;

    .line 75
    .line 76
    aput-object v0, v4, v3

    .line 77
    .line 78
    new-instance v0, Lgyj;

    .line 79
    .line 80
    const-string v2, "CLIENT_REQUEST_ERROR"

    .line 81
    .line 82
    const/4 v3, 0x7

    .line 83
    invoke-direct {v0, v2, v5, v3}, Lgyj;-><init>(Ljava/lang/String;II)V

    .line 84
    .line 85
    .line 86
    sput-object v0, Lgyj;->g:Lgyj;

    .line 87
    .line 88
    aput-object v0, v4, v5

    .line 89
    .line 90
    new-instance v0, Lgyj;

    .line 91
    .line 92
    const-string v2, "TIMEOUT"

    .line 93
    .line 94
    invoke-direct {v0, v2, v3, v1}, Lgyj;-><init>(Ljava/lang/String;II)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lgyj;->h:Lgyj;

    .line 98
    .line 99
    aput-object v0, v4, v3

    .line 100
    .line 101
    sput-object v4, Lgyj;->i:[Lgyj;

    .line 102
    .line 103
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lgyj;->j:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lgyj;
    .locals 1

    .line 1
    sget-object v0, Lgyj;->i:[Lgyj;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lgyj;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lgyj;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lgyj;->j:I

    .line 2
    .line 3
    return p0
.end method
