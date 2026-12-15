.class public final enum Lxsj;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lxsj;

.field public static final enum b:Lxsj;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum c:Lxsj;

.field public static final enum d:Lxsj;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum e:Lxsj;

.field public static final enum f:Lxsj;

.field public static final enum g:Lxsj;

.field public static final enum h:Lxsj;

.field public static final enum i:Lxsj;

.field public static final enum j:Lxsj;

.field public static final enum k:Lxsj;

.field public static final enum l:Lxsj;

.field public static final enum m:Lxsj;

.field public static final enum n:Lxsj;

.field public static final enum o:Lxsj;

.field private static final synthetic q:[Lxsj;


# instance fields
.field public final p:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lxsj;

    .line 2
    .line 3
    const-string v1, "KEYBOARD_IMAGE_INSERT_RESULT_UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lxsj;->a:Lxsj;

    .line 10
    .line 11
    const/16 v1, 0xf

    .line 12
    .line 13
    new-array v1, v1, [Lxsj;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lxsj;

    .line 18
    .line 19
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_FAILURE"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lxsj;->b:Lxsj;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lxsj;

    .line 30
    .line 31
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_SUCCESS_ORIGINAL"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lxsj;->c:Lxsj;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lxsj;

    .line 42
    .line 43
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_SUCCESS_FALLBACK"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lxsj;->d:Lxsj;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lxsj;

    .line 54
    .line 55
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_SUCCESS_INTENT"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lxsj;->e:Lxsj;

    .line 62
    .line 63
    aput-object v0, v1, v3

    .line 64
    .line 65
    new-instance v0, Lxsj;

    .line 66
    .line 67
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_DISABLED"

    .line 68
    .line 69
    const/4 v3, 0x5

    .line 70
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lxsj;->f:Lxsj;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    new-instance v0, Lxsj;

    .line 78
    .line 79
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_FAILURE_UNSHAREABLE"

    .line 80
    .line 81
    const/4 v3, 0x6

    .line 82
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lxsj;->g:Lxsj;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lxsj;

    .line 90
    .line 91
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_INVALID_STATE"

    .line 92
    .line 93
    const/4 v3, 0x7

    .line 94
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lxsj;->h:Lxsj;

    .line 98
    .line 99
    aput-object v0, v1, v3

    .line 100
    .line 101
    new-instance v0, Lxsj;

    .line 102
    .line 103
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_EXCEPTION"

    .line 104
    .line 105
    const/16 v3, 0x8

    .line 106
    .line 107
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Lxsj;->i:Lxsj;

    .line 111
    .line 112
    aput-object v0, v1, v3

    .line 113
    .line 114
    new-instance v0, Lxsj;

    .line 115
    .line 116
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_NO_BEST_MIMETYPE_AND_URI"

    .line 117
    .line 118
    const/16 v3, 0x9

    .line 119
    .line 120
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 121
    .line 122
    .line 123
    sput-object v0, Lxsj;->j:Lxsj;

    .line 124
    .line 125
    aput-object v0, v1, v3

    .line 126
    .line 127
    new-instance v0, Lxsj;

    .line 128
    .line 129
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_COMMIT_CONTENT_TO_APP_FAILED"

    .line 130
    .line 131
    const/16 v3, 0xa

    .line 132
    .line 133
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 134
    .line 135
    .line 136
    sput-object v0, Lxsj;->k:Lxsj;

    .line 137
    .line 138
    aput-object v0, v1, v3

    .line 139
    .line 140
    new-instance v0, Lxsj;

    .line 141
    .line 142
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_SHARE_INTENT_FAILED"

    .line 143
    .line 144
    const/16 v3, 0xb

    .line 145
    .line 146
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 147
    .line 148
    .line 149
    sput-object v0, Lxsj;->l:Lxsj;

    .line 150
    .line 151
    aput-object v0, v1, v3

    .line 152
    .line 153
    new-instance v0, Lxsj;

    .line 154
    .line 155
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_INPUT_SERVICE_IS_NULL"

    .line 156
    .line 157
    const/16 v3, 0xc

    .line 158
    .line 159
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 160
    .line 161
    .line 162
    sput-object v0, Lxsj;->m:Lxsj;

    .line 163
    .line 164
    aput-object v0, v1, v3

    .line 165
    .line 166
    new-instance v0, Lxsj;

    .line 167
    .line 168
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_EDITOR_INFO_CHANGED"

    .line 169
    .line 170
    const/16 v3, 0xd

    .line 171
    .line 172
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 173
    .line 174
    .line 175
    sput-object v0, Lxsj;->n:Lxsj;

    .line 176
    .line 177
    aput-object v0, v1, v3

    .line 178
    .line 179
    new-instance v0, Lxsj;

    .line 180
    .line 181
    const-string v2, "KEYBOARD_IMAGE_INSERT_RESULT_UNABLE_SHARE"

    .line 182
    .line 183
    const/16 v3, 0xe

    .line 184
    .line 185
    invoke-direct {v0, v2, v3, v3}, Lxsj;-><init>(Ljava/lang/String;II)V

    .line 186
    .line 187
    .line 188
    sput-object v0, Lxsj;->o:Lxsj;

    .line 189
    .line 190
    aput-object v0, v1, v3

    .line 191
    .line 192
    sput-object v1, Lxsj;->q:[Lxsj;

    .line 193
    .line 194
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lxsj;->p:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lxsj;
    .locals 1

    .line 1
    sget-object v0, Lxsj;->q:[Lxsj;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lxsj;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lxsj;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lxsj;->p:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lxsj;->p:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
