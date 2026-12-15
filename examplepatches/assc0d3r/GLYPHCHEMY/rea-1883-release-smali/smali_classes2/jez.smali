.class public final enum Ljez;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ljez;

.field public static final enum b:Ljez;

.field public static final enum c:Ljez;

.field public static final enum d:Ljez;

.field public static final enum e:Ljez;

.field public static final enum f:Ljez;

.field public static final enum g:Ljez;

.field public static final enum h:Ljez;

.field public static final enum i:Ljez;

.field public static final enum j:Ljez;

.field public static final enum k:Ljez;

.field public static final enum l:Ljez;

.field public static final enum m:Ljez;

.field private static final synthetic o:[Ljez;


# instance fields
.field public final n:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Ljez;

    .line 2
    .line 3
    const-string v1, "BLOCKED_QUERY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "blocked query"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Ljez;->a:Ljez;

    .line 12
    .line 13
    const/16 v1, 0xd

    .line 14
    .line 15
    new-array v1, v1, [Ljez;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Ljez;

    .line 20
    .line 21
    const-string v2, "REQUEST_CANCELLED"

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    const-string v4, "request cancelled"

    .line 25
    .line 26
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Ljez;->b:Ljez;

    .line 30
    .line 31
    aput-object v0, v1, v3

    .line 32
    .line 33
    new-instance v0, Ljez;

    .line 34
    .line 35
    const-string v2, "SEARCH_TIMEOUT_ERROR"

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    const-string v4, "search timeout error"

    .line 39
    .line 40
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Ljez;->c:Ljez;

    .line 44
    .line 45
    aput-object v0, v1, v3

    .line 46
    .line 47
    new-instance v0, Ljez;

    .line 48
    .line 49
    const-string v2, "SERVER_ERROR"

    .line 50
    .line 51
    const/4 v3, 0x3

    .line 52
    const-string v4, "server error"

    .line 53
    .line 54
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Ljez;->d:Ljez;

    .line 58
    .line 59
    aput-object v0, v1, v3

    .line 60
    .line 61
    new-instance v0, Ljez;

    .line 62
    .line 63
    const-string v2, "CLIENT_REQUEST_ERROR"

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    const-string v4, "client request error"

    .line 67
    .line 68
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Ljez;->e:Ljez;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Ljez;

    .line 76
    .line 77
    const-string v2, "NO_NETWORK_ERROR"

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    const-string v4, "no network error"

    .line 81
    .line 82
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Ljez;->f:Ljez;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Ljez;

    .line 90
    .line 91
    const-string v2, "EMBEDDING_INDEX_NOT_READY"

    .line 92
    .line 93
    const/4 v3, 0x6

    .line 94
    const-string v4, "embedding index not ready"

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Ljez;->g:Ljez;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Ljez;

    .line 104
    .line 105
    const-string v2, "AI_CORE_UNAVAILABLE_ERROR"

    .line 106
    .line 107
    const/4 v3, 0x7

    .line 108
    const-string v4, "ai core unavailable error"

    .line 109
    .line 110
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Ljez;->h:Ljez;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    new-instance v0, Ljez;

    .line 118
    .line 119
    const-string v2, "AI_CORE_RESPONSE_ERROR"

    .line 120
    .line 121
    const/16 v3, 0x8

    .line 122
    .line 123
    const-string v4, "ai core response error"

    .line 124
    .line 125
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 126
    .line 127
    .line 128
    sput-object v0, Ljez;->i:Ljez;

    .line 129
    .line 130
    aput-object v0, v1, v3

    .line 131
    .line 132
    new-instance v0, Ljez;

    .line 133
    .line 134
    const-string v2, "AI_CORE_CONNECTION_ERROR"

    .line 135
    .line 136
    const/16 v3, 0x9

    .line 137
    .line 138
    const-string v4, "ai core connection error"

    .line 139
    .line 140
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 141
    .line 142
    .line 143
    sput-object v0, Ljez;->j:Ljez;

    .line 144
    .line 145
    aput-object v0, v1, v3

    .line 146
    .line 147
    new-instance v0, Ljez;

    .line 148
    .line 149
    const-string v2, "SIMILARITY_COMPUTATION_ERROR"

    .line 150
    .line 151
    const/16 v3, 0xa

    .line 152
    .line 153
    const-string v4, "similarity computation error"

    .line 154
    .line 155
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 156
    .line 157
    .line 158
    sput-object v0, Ljez;->k:Ljez;

    .line 159
    .line 160
    aput-object v0, v1, v3

    .line 161
    .line 162
    new-instance v0, Ljez;

    .line 163
    .line 164
    const-string v2, "GET_TEXT_EMBEDDING_TIMEOUT_ERROR"

    .line 165
    .line 166
    const/16 v3, 0xb

    .line 167
    .line 168
    const-string v4, "get text embedding timeout error"

    .line 169
    .line 170
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 171
    .line 172
    .line 173
    sput-object v0, Ljez;->l:Ljez;

    .line 174
    .line 175
    aput-object v0, v1, v3

    .line 176
    .line 177
    new-instance v0, Ljez;

    .line 178
    .line 179
    const-string v2, "GEMMA_ENGINE_UNKNOWN_ERROR"

    .line 180
    .line 181
    const/16 v3, 0xc

    .line 182
    .line 183
    const-string v4, "gemma engine unknown error"

    .line 184
    .line 185
    invoke-direct {v0, v2, v3, v4}, Ljez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 186
    .line 187
    .line 188
    sput-object v0, Ljez;->m:Ljez;

    .line 189
    .line 190
    aput-object v0, v1, v3

    .line 191
    .line 192
    sput-object v1, Ljez;->o:[Ljez;

    .line 193
    .line 194
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Ljez;->n:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ljez;
    .locals 1

    .line 1
    sget-object v0, Ljez;->o:[Ljez;

    .line 2
    .line 3
    invoke-virtual {v0}, [Ljez;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ljez;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ljez;->n:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
