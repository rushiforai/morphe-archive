.class public final enum Lgyf;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lgym;


# static fields
.field public static final enum a:Lgyf;

.field public static final enum b:Lgyf;

.field public static final enum c:Lgyf;

.field public static final enum d:Lgyf;

.field public static final enum e:Lgyf;

.field public static final enum f:Lgyf;

.field public static final enum g:Lgyf;

.field public static final enum h:Lgyf;

.field public static final enum i:Lgyf;

.field public static final enum j:Lgyf;

.field private static final synthetic k:[Lgyf;


# instance fields
.field private final l:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lgyf;

    .line 2
    .line 3
    const-string v1, "FINISHED_SUCCESSFULLY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lgyf;->a:Lgyf;

    .line 11
    .line 12
    const/16 v1, 0xa

    .line 13
    .line 14
    new-array v4, v1, [Lgyf;

    .line 15
    .line 16
    aput-object v0, v4, v2

    .line 17
    .line 18
    new-instance v0, Lgyf;

    .line 19
    .line 20
    const-string v2, "GET_TEXT_EMBEDDING_TIMEOUT"

    .line 21
    .line 22
    const/4 v5, 0x2

    .line 23
    invoke-direct {v0, v2, v3, v5}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lgyf;->b:Lgyf;

    .line 27
    .line 28
    aput-object v0, v4, v3

    .line 29
    .line 30
    new-instance v0, Lgyf;

    .line 31
    .line 32
    const-string v2, "AI_CORE_CONNECTION_ERROR"

    .line 33
    .line 34
    const/4 v3, 0x3

    .line 35
    invoke-direct {v0, v2, v5, v3}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lgyf;->c:Lgyf;

    .line 39
    .line 40
    aput-object v0, v4, v5

    .line 41
    .line 42
    new-instance v0, Lgyf;

    .line 43
    .line 44
    const-string v2, "AI_CORE_UNAVAILABLE"

    .line 45
    .line 46
    const/4 v5, 0x4

    .line 47
    invoke-direct {v0, v2, v3, v5}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Lgyf;->d:Lgyf;

    .line 51
    .line 52
    aput-object v0, v4, v3

    .line 53
    .line 54
    new-instance v0, Lgyf;

    .line 55
    .line 56
    const-string v2, "AI_CORE_RESPONSE_ERROR"

    .line 57
    .line 58
    const/4 v3, 0x5

    .line 59
    invoke-direct {v0, v2, v5, v3}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 60
    .line 61
    .line 62
    sput-object v0, Lgyf;->e:Lgyf;

    .line 63
    .line 64
    aput-object v0, v4, v5

    .line 65
    .line 66
    new-instance v0, Lgyf;

    .line 67
    .line 68
    const-string v2, "EMBEDDING_INDEX_NOT_READY"

    .line 69
    .line 70
    const/4 v5, 0x6

    .line 71
    invoke-direct {v0, v2, v3, v5}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 72
    .line 73
    .line 74
    sput-object v0, Lgyf;->f:Lgyf;

    .line 75
    .line 76
    aput-object v0, v4, v3

    .line 77
    .line 78
    new-instance v0, Lgyf;

    .line 79
    .line 80
    const-string v2, "QUERY_BLOCKED"

    .line 81
    .line 82
    const/4 v3, 0x7

    .line 83
    invoke-direct {v0, v2, v5, v3}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 84
    .line 85
    .line 86
    sput-object v0, Lgyf;->g:Lgyf;

    .line 87
    .line 88
    aput-object v0, v4, v5

    .line 89
    .line 90
    new-instance v0, Lgyf;

    .line 91
    .line 92
    const-string v2, "SIMILARITY_COMPUTATION_ERROR"

    .line 93
    .line 94
    const/16 v5, 0x8

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v5}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lgyf;->h:Lgyf;

    .line 100
    .line 101
    aput-object v0, v4, v3

    .line 102
    .line 103
    new-instance v0, Lgyf;

    .line 104
    .line 105
    const-string v2, "REQUEST_CANCELLED"

    .line 106
    .line 107
    const/16 v3, 0x9

    .line 108
    .line 109
    invoke-direct {v0, v2, v5, v3}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 110
    .line 111
    .line 112
    sput-object v0, Lgyf;->i:Lgyf;

    .line 113
    .line 114
    aput-object v0, v4, v5

    .line 115
    .line 116
    new-instance v0, Lgyf;

    .line 117
    .line 118
    const-string v2, "UNKNOWN_ERROR"

    .line 119
    .line 120
    invoke-direct {v0, v2, v3, v1}, Lgyf;-><init>(Ljava/lang/String;II)V

    .line 121
    .line 122
    .line 123
    sput-object v0, Lgyf;->j:Lgyf;

    .line 124
    .line 125
    aput-object v0, v4, v3

    .line 126
    .line 127
    sput-object v4, Lgyf;->k:[Lgyf;

    .line 128
    .line 129
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lgyf;->l:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lgyf;
    .locals 1

    .line 1
    sget-object v0, Lgyf;->k:[Lgyf;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lgyf;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lgyf;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lgyf;->l:I

    .line 2
    .line 3
    return p0
.end method
