.class public final enum Lttt;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum a:Lttt;

.field public static final enum b:Lttt;

.field public static final enum c:Lttt;

.field public static final enum d:Lttt;

.field public static final enum e:Lttt;

.field public static final enum f:Lttt;

.field public static final enum g:Lttt;

.field public static final enum h:Lttt;

.field public static final enum i:Lttt;

.field public static final enum j:Lttt;

.field public static final enum k:Lttt;

.field public static final enum l:Lttt;

.field public static final enum m:Lttt;

.field public static final enum n:Lttt;

.field private static final synthetic o:[Lttt;


# instance fields
.field private final p:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lttt;

    .line 2
    .line 3
    const-string v1, "CLEAR_USER_DICTIONARY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "WPP.clearDict-time"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lttt;->a:Lttt;

    .line 12
    .line 13
    const/16 v1, 0xe

    .line 14
    .line 15
    new-array v1, v1, [Lttt;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Lttt;

    .line 20
    .line 21
    const-string v2, "DELETE_FILE"

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    const-string v4, "WPP.deleteFile-time"

    .line 25
    .line 26
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lttt;->b:Lttt;

    .line 30
    .line 31
    aput-object v0, v1, v3

    .line 32
    .line 33
    new-instance v0, Lttt;

    .line 34
    .line 35
    const-string v2, "FETCH_FILE"

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    const-string v4, "WPP.fetchFile-time"

    .line 39
    .line 40
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lttt;->c:Lttt;

    .line 44
    .line 45
    aput-object v0, v1, v3

    .line 46
    .line 47
    new-instance v0, Lttt;

    .line 48
    .line 49
    const-string v2, "GET_PREFERENCES"

    .line 50
    .line 51
    const/4 v3, 0x3

    .line 52
    const-string v4, "WPP.get-time"

    .line 53
    .line 54
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Lttt;->d:Lttt;

    .line 58
    .line 59
    aput-object v0, v1, v3

    .line 60
    .line 61
    new-instance v0, Lttt;

    .line 62
    .line 63
    const-string v2, "RESET_PHENOTYPE_FLAG"

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    const-string v4, "WPP.resetFlag-time"

    .line 67
    .line 68
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lttt;->e:Lttt;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Lttt;

    .line 76
    .line 77
    const-string v2, "SYNC_PREFERENCE_PUT_STRING"

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    const-string v4, "WPP.putString-time"

    .line 81
    .line 82
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lttt;->f:Lttt;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lttt;

    .line 90
    .line 91
    const-string v2, "SYNC_PREFERENCE_PUT_STRING_SET"

    .line 92
    .line 93
    const/4 v3, 0x6

    .line 94
    const-string v4, "WPP.putStringSet-time"

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lttt;->g:Lttt;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Lttt;

    .line 104
    .line 105
    const-string v2, "SYNC_PREFERENCE_PUT_INT"

    .line 106
    .line 107
    const/4 v3, 0x7

    .line 108
    const-string v4, "WPP.putInt-time"

    .line 109
    .line 110
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Lttt;->h:Lttt;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    new-instance v0, Lttt;

    .line 118
    .line 119
    const-string v2, "SYNC_PREFERENCE_PUT_LONG"

    .line 120
    .line 121
    const/16 v3, 0x8

    .line 122
    .line 123
    const-string v4, "WPP.putLong-time"

    .line 124
    .line 125
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 126
    .line 127
    .line 128
    sput-object v0, Lttt;->i:Lttt;

    .line 129
    .line 130
    aput-object v0, v1, v3

    .line 131
    .line 132
    new-instance v0, Lttt;

    .line 133
    .line 134
    const-string v2, "SYNC_PREFERENCE_PUT_FLOAT"

    .line 135
    .line 136
    const/16 v3, 0x9

    .line 137
    .line 138
    const-string v4, "WPP.putFloat-time"

    .line 139
    .line 140
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 141
    .line 142
    .line 143
    sput-object v0, Lttt;->j:Lttt;

    .line 144
    .line 145
    aput-object v0, v1, v3

    .line 146
    .line 147
    new-instance v0, Lttt;

    .line 148
    .line 149
    const-string v2, "SYNC_PREFERENCE_PUT_BOOLEAN"

    .line 150
    .line 151
    const/16 v3, 0xa

    .line 152
    .line 153
    const-string v4, "WPP.putBoolean-time"

    .line 154
    .line 155
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 156
    .line 157
    .line 158
    sput-object v0, Lttt;->k:Lttt;

    .line 159
    .line 160
    aput-object v0, v1, v3

    .line 161
    .line 162
    new-instance v0, Lttt;

    .line 163
    .line 164
    const-string v2, "SYNC_PREFERENCE_REMOVE"

    .line 165
    .line 166
    const/16 v3, 0xb

    .line 167
    .line 168
    const-string v4, "WPP.remove-time"

    .line 169
    .line 170
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 171
    .line 172
    .line 173
    sput-object v0, Lttt;->l:Lttt;

    .line 174
    .line 175
    aput-object v0, v1, v3

    .line 176
    .line 177
    new-instance v0, Lttt;

    .line 178
    .line 179
    const-string v2, "SYNC_PREFERENCE_ALL"

    .line 180
    .line 181
    const/16 v3, 0xc

    .line 182
    .line 183
    const-string v4, "WPP.syncAll-time"

    .line 184
    .line 185
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 186
    .line 187
    .line 188
    sput-object v0, Lttt;->m:Lttt;

    .line 189
    .line 190
    aput-object v0, v1, v3

    .line 191
    .line 192
    new-instance v0, Lttt;

    .line 193
    .line 194
    const-string v2, "SYNC_PREFERENCE_FAILURE"

    .line 195
    .line 196
    const/16 v3, 0xd

    .line 197
    .line 198
    const-string v4, "WPP.failure-time"

    .line 199
    .line 200
    invoke-direct {v0, v2, v3, v4}, Lttt;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 201
    .line 202
    .line 203
    sput-object v0, Lttt;->n:Lttt;

    .line 204
    .line 205
    aput-object v0, v1, v3

    .line 206
    .line 207
    sput-object v1, Lttt;->o:[Lttt;

    .line 208
    .line 209
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lttt;->p:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lttt;
    .locals 1

    .line 1
    sget-object v0, Lttt;->o:[Lttt;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lttt;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lttt;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/4 p0, -0x1

    .line 2
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lttt;->p:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
