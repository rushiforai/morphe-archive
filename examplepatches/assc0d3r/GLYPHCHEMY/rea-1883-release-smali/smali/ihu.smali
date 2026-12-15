.class public final enum Lihu;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum a:Lihu;

.field public static final enum b:Lihu;

.field public static final enum c:Lihu;

.field public static final enum d:Lihu;

.field public static final enum e:Lihu;

.field public static final enum f:Lihu;

.field public static final enum g:Lihu;

.field public static final enum h:Lihu;

.field public static final enum i:Lihu;

.field public static final enum j:Lihu;

.field public static final enum k:Lihu;

.field public static final enum l:Lihu;

.field public static final enum m:Lihu;

.field public static final enum n:Lihu;

.field private static final synthetic o:[Lihu;


# instance fields
.field private final p:Ljava/lang/String;

.field private final q:I


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    new-instance v0, Lihu;

    .line 2
    .line 3
    const-string v1, "IME_INITIALIZE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "LatinIme.initialize"

    .line 7
    .line 8
    const/4 v4, -0x1

    .line 9
    invoke-direct {v0, v1, v2, v3, v4}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 10
    .line 11
    .line 12
    sput-object v0, Lihu;->a:Lihu;

    .line 13
    .line 14
    const/16 v1, 0xe

    .line 15
    .line 16
    new-array v1, v1, [Lihu;

    .line 17
    .line 18
    aput-object v0, v1, v2

    .line 19
    .line 20
    new-instance v0, Lihu;

    .line 21
    .line 22
    const-string v2, "IME_ON_ACTIVATE"

    .line 23
    .line 24
    const/4 v3, 0x1

    .line 25
    const-string v5, "LatinIme.onActivate"

    .line 26
    .line 27
    invoke-direct {v0, v2, v3, v5, v4}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 28
    .line 29
    .line 30
    sput-object v0, Lihu;->b:Lihu;

    .line 31
    .line 32
    aput-object v0, v1, v3

    .line 33
    .line 34
    new-instance v0, Lihu;

    .line 35
    .line 36
    const-string v2, "IME_HANDLE_UPDATE_KEYBOARD_LAYOUT"

    .line 37
    .line 38
    const/4 v3, 0x2

    .line 39
    const-string v5, "LatinIme.handleUpdateKeyboardLayout"

    .line 40
    .line 41
    invoke-direct {v0, v2, v3, v5, v4}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 42
    .line 43
    .line 44
    sput-object v0, Lihu;->c:Lihu;

    .line 45
    .line 46
    aput-object v0, v1, v3

    .line 47
    .line 48
    new-instance v0, Lihu;

    .line 49
    .line 50
    const-string v2, "IME_HANDLE_EMOJI_SEARCH"

    .line 51
    .line 52
    const/4 v3, 0x3

    .line 53
    const-string v5, "LatinIme.handleEmojiSearch"

    .line 54
    .line 55
    invoke-direct {v0, v2, v3, v5, v4}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 56
    .line 57
    .line 58
    sput-object v0, Lihu;->d:Lihu;

    .line 59
    .line 60
    aput-object v0, v1, v3

    .line 61
    .line 62
    new-instance v0, Lihu;

    .line 63
    .line 64
    const-string v2, "IME_HANDLE_VOICE_IME"

    .line 65
    .line 66
    const/4 v3, 0x4

    .line 67
    const-string v5, "LatinIme.handleVoiceIme"

    .line 68
    .line 69
    invoke-direct {v0, v2, v3, v5, v4}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 70
    .line 71
    .line 72
    sput-object v0, Lihu;->e:Lihu;

    .line 73
    .line 74
    aput-object v0, v1, v3

    .line 75
    .line 76
    new-instance v0, Lihu;

    .line 77
    .line 78
    const-string v2, "IME_HANDLE_GESTURE"

    .line 79
    .line 80
    const/4 v3, 0x5

    .line 81
    const-string v5, "LatinIme.handleGesture"

    .line 82
    .line 83
    const/16 v6, 0x32

    .line 84
    .line 85
    invoke-direct {v0, v2, v3, v5, v6}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 86
    .line 87
    .line 88
    sput-object v0, Lihu;->f:Lihu;

    .line 89
    .line 90
    aput-object v0, v1, v3

    .line 91
    .line 92
    new-instance v0, Lihu;

    .line 93
    .line 94
    const-string v2, "IME_HANDLE_TOUCH_TYPING"

    .line 95
    .line 96
    const/4 v3, 0x6

    .line 97
    const-string v5, "LatinIme.handleTouchTyping"

    .line 98
    .line 99
    invoke-direct {v0, v2, v3, v5, v6}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 100
    .line 101
    .line 102
    sput-object v0, Lihu;->g:Lihu;

    .line 103
    .line 104
    aput-object v0, v1, v3

    .line 105
    .line 106
    new-instance v0, Lihu;

    .line 107
    .line 108
    const-string v2, "IME_HANDLE_SCRUB"

    .line 109
    .line 110
    const/4 v3, 0x7

    .line 111
    const-string v5, "LatinIme.handleScrub"

    .line 112
    .line 113
    invoke-direct {v0, v2, v3, v5, v6}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 114
    .line 115
    .line 116
    sput-object v0, Lihu;->h:Lihu;

    .line 117
    .line 118
    aput-object v0, v1, v3

    .line 119
    .line 120
    new-instance v0, Lihu;

    .line 121
    .line 122
    const-string v2, "IME_HANDLE_RECAPITALIZATION"

    .line 123
    .line 124
    const/16 v3, 0x8

    .line 125
    .line 126
    const-string v5, "LatinIme.handleRecapitalization"

    .line 127
    .line 128
    invoke-direct {v0, v2, v3, v5, v4}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 129
    .line 130
    .line 131
    sput-object v0, Lihu;->i:Lihu;

    .line 132
    .line 133
    aput-object v0, v1, v3

    .line 134
    .line 135
    new-instance v0, Lihu;

    .line 136
    .line 137
    const-string v2, "IME_HANDLE_SPELL_CHECKER"

    .line 138
    .line 139
    const/16 v3, 0x9

    .line 140
    .line 141
    const-string v5, "LatinIme.handleSpellChecker"

    .line 142
    .line 143
    invoke-direct {v0, v2, v3, v5, v4}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 144
    .line 145
    .line 146
    sput-object v0, Lihu;->j:Lihu;

    .line 147
    .line 148
    aput-object v0, v1, v3

    .line 149
    .line 150
    new-instance v0, Lihu;

    .line 151
    .line 152
    const-string v2, "IME_WAIT_FOR_RESPONSE"

    .line 153
    .line 154
    const/16 v3, 0xa

    .line 155
    .line 156
    const-string v5, "LatinIme.waitForResponse"

    .line 157
    .line 158
    invoke-direct {v0, v2, v3, v5, v6}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 159
    .line 160
    .line 161
    sput-object v0, Lihu;->k:Lihu;

    .line 162
    .line 163
    aput-object v0, v1, v3

    .line 164
    .line 165
    new-instance v0, Lihu;

    .line 166
    .line 167
    const-string v2, "IME_WAIT_FOR_GESTURE_END_RESPONSE"

    .line 168
    .line 169
    const/16 v3, 0xb

    .line 170
    .line 171
    const-string v5, "LatinIme.waitForResponse.gestureEnd"

    .line 172
    .line 173
    invoke-direct {v0, v2, v3, v5, v6}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 174
    .line 175
    .line 176
    sput-object v0, Lihu;->l:Lihu;

    .line 177
    .line 178
    aput-object v0, v1, v3

    .line 179
    .line 180
    new-instance v0, Lihu;

    .line 181
    .line 182
    const-string v2, "IME_WAIT_FOR_FETCH_SUGGESTION_RESPONSE"

    .line 183
    .line 184
    const/16 v3, 0xc

    .line 185
    .line 186
    const-string v5, "LatinIme.waitForResponse.fetchSuggestion"

    .line 187
    .line 188
    invoke-direct {v0, v2, v3, v5, v6}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 189
    .line 190
    .line 191
    sput-object v0, Lihu;->m:Lihu;

    .line 192
    .line 193
    aput-object v0, v1, v3

    .line 194
    .line 195
    new-instance v0, Lihu;

    .line 196
    .line 197
    const-string v2, "IME_HANDLE_MULTI_DELETE"

    .line 198
    .line 199
    const/16 v3, 0xd

    .line 200
    .line 201
    const-string v5, "LatinIme.handleMultiDelete"

    .line 202
    .line 203
    invoke-direct {v0, v2, v3, v5, v4}, Lihu;-><init>(Ljava/lang/String;ILjava/lang/String;I)V

    .line 204
    .line 205
    .line 206
    sput-object v0, Lihu;->n:Lihu;

    .line 207
    .line 208
    aput-object v0, v1, v3

    .line 209
    .line 210
    sput-object v1, Lihu;->o:[Lihu;

    .line 211
    .line 212
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lihu;->p:Ljava/lang/String;

    .line 5
    .line 6
    iput p4, p0, Lihu;->q:I

    .line 7
    .line 8
    return-void
.end method

.method public static values()[Lihu;
    .locals 1

    .line 1
    sget-object v0, Lihu;->o:[Lihu;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lihu;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lihu;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lihu;->q:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lihu;->p:Ljava/lang/String;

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
