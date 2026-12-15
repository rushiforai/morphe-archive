.class public final enum Lgyi;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lgym;


# static fields
.field public static final enum a:Lgyi;

.field public static final enum b:Lgyi;

.field public static final enum c:Lgyi;

.field public static final enum d:Lgyi;

.field public static final enum e:Lgyi;

.field public static final enum f:Lgyi;

.field public static final enum g:Lgyi;

.field public static final enum h:Lgyi;

.field public static final enum i:Lgyi;

.field public static final enum j:Lgyi;

.field public static final enum k:Lgyi;

.field private static final synthetic l:[Lgyi;


# instance fields
.field private final m:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lgyi;

    .line 2
    .line 3
    const-string v1, "FINISHED_SUCCESSFULLY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lgyi;->a:Lgyi;

    .line 11
    .line 12
    const/16 v1, 0xb

    .line 13
    .line 14
    new-array v4, v1, [Lgyi;

    .line 15
    .line 16
    aput-object v0, v4, v2

    .line 17
    .line 18
    new-instance v0, Lgyi;

    .line 19
    .line 20
    const-string v2, "GET_TEXT_EMBEDDING_TIMEOUT"

    .line 21
    .line 22
    const/4 v5, 0x2

    .line 23
    invoke-direct {v0, v2, v3, v5}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lgyi;->b:Lgyi;

    .line 27
    .line 28
    aput-object v0, v4, v3

    .line 29
    .line 30
    new-instance v0, Lgyi;

    .line 31
    .line 32
    const-string v2, "AI_CORE_CONNECTION_ERROR"

    .line 33
    .line 34
    const/4 v3, 0x3

    .line 35
    invoke-direct {v0, v2, v5, v3}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lgyi;->c:Lgyi;

    .line 39
    .line 40
    aput-object v0, v4, v5

    .line 41
    .line 42
    new-instance v0, Lgyi;

    .line 43
    .line 44
    const-string v2, "AI_CORE_UNAVAILABLE"

    .line 45
    .line 46
    const/4 v5, 0x4

    .line 47
    invoke-direct {v0, v2, v3, v5}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Lgyi;->d:Lgyi;

    .line 51
    .line 52
    aput-object v0, v4, v3

    .line 53
    .line 54
    new-instance v0, Lgyi;

    .line 55
    .line 56
    const-string v2, "AI_CORE_RESPONSE_ERROR"

    .line 57
    .line 58
    const/4 v3, 0x5

    .line 59
    invoke-direct {v0, v2, v5, v3}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 60
    .line 61
    .line 62
    sput-object v0, Lgyi;->e:Lgyi;

    .line 63
    .line 64
    aput-object v0, v4, v5

    .line 65
    .line 66
    new-instance v0, Lgyi;

    .line 67
    .line 68
    const-string v2, "EMBEDDING_INDEX_NOT_READY"

    .line 69
    .line 70
    const/4 v5, 0x6

    .line 71
    invoke-direct {v0, v2, v3, v5}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 72
    .line 73
    .line 74
    sput-object v0, Lgyi;->f:Lgyi;

    .line 75
    .line 76
    aput-object v0, v4, v3

    .line 77
    .line 78
    new-instance v0, Lgyi;

    .line 79
    .line 80
    const-string v2, "QUERY_BLOCKED"

    .line 81
    .line 82
    const/4 v3, 0x7

    .line 83
    invoke-direct {v0, v2, v5, v3}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 84
    .line 85
    .line 86
    sput-object v0, Lgyi;->g:Lgyi;

    .line 87
    .line 88
    aput-object v0, v4, v5

    .line 89
    .line 90
    new-instance v0, Lgyi;

    .line 91
    .line 92
    const-string v2, "SIMILARITY_COMPUTATION_ERROR"

    .line 93
    .line 94
    const/16 v5, 0x8

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v5}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lgyi;->h:Lgyi;

    .line 100
    .line 101
    aput-object v0, v4, v3

    .line 102
    .line 103
    new-instance v0, Lgyi;

    .line 104
    .line 105
    const-string v2, "REQUEST_CANCELLED"

    .line 106
    .line 107
    const/16 v3, 0x9

    .line 108
    .line 109
    invoke-direct {v0, v2, v5, v3}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 110
    .line 111
    .line 112
    sput-object v0, Lgyi;->i:Lgyi;

    .line 113
    .line 114
    aput-object v0, v4, v5

    .line 115
    .line 116
    new-instance v0, Lgyi;

    .line 117
    .line 118
    const-string v2, "UNKNOWN_ERROR"

    .line 119
    .line 120
    const/16 v5, 0xa

    .line 121
    .line 122
    invoke-direct {v0, v2, v3, v5}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 123
    .line 124
    .line 125
    sput-object v0, Lgyi;->j:Lgyi;

    .line 126
    .line 127
    aput-object v0, v4, v3

    .line 128
    .line 129
    new-instance v0, Lgyi;

    .line 130
    .line 131
    const-string v2, "SEARCH_TIMEOUT"

    .line 132
    .line 133
    invoke-direct {v0, v2, v5, v1}, Lgyi;-><init>(Ljava/lang/String;II)V

    .line 134
    .line 135
    .line 136
    sput-object v0, Lgyi;->k:Lgyi;

    .line 137
    .line 138
    aput-object v0, v4, v5

    .line 139
    .line 140
    sput-object v4, Lgyi;->l:[Lgyi;

    .line 141
    .line 142
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lgyi;->m:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lgyi;
    .locals 1

    .line 1
    sget-object v0, Lgyi;->l:[Lgyi;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lgyi;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lgyi;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lgyi;->m:I

    .line 2
    .line 3
    return p0
.end method
