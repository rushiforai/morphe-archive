.class public final enum Lldk;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lldk;

.field public static final enum b:Lldk;

.field public static final enum c:Lldk;

.field public static final enum d:Lldk;

.field public static final enum e:Lldk;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum f:Lldk;

.field public static final enum g:Lldk;

.field public static final enum h:Lldk;

.field public static final enum i:Lldk;

.field public static final enum j:Lldk;

.field public static final enum k:Lldk;

.field public static final enum l:Lldk;

.field public static final enum m:Lldk;

.field public static final enum n:Lldk;

.field public static final enum o:Lldk;

.field public static final enum p:Lldk;

.field public static final enum q:Lldk;

.field private static final synthetic r:[Lldk;


# instance fields
.field private final s:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lldk;

    .line 2
    .line 3
    const-string v1, "UNSPECIFIED_FIX"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lldk;->a:Lldk;

    .line 10
    .line 11
    const/16 v1, 0x11

    .line 12
    .line 13
    new-array v1, v1, [Lldk;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lldk;

    .line 18
    .line 19
    const-string v2, "DO_NOTHING"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lldk;->b:Lldk;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lldk;

    .line 30
    .line 31
    const-string v2, "TEST_ONLY_FIX"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lldk;->c:Lldk;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lldk;

    .line 42
    .line 43
    const-string v2, "FILE_DELETION"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lldk;->d:Lldk;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lldk;

    .line 54
    .line 55
    const-string v2, "EXEC_SQL_FIX"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lldk;->e:Lldk;

    .line 62
    .line 63
    aput-object v0, v1, v3

    .line 64
    .line 65
    new-instance v0, Lldk;

    .line 66
    .line 67
    const-string v2, "SEND_BROADCAST"

    .line 68
    .line 69
    const/4 v3, 0x5

    .line 70
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lldk;->f:Lldk;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    new-instance v0, Lldk;

    .line 78
    .line 79
    const-string v2, "WEBVIEW_SAFEMODE_FIX"

    .line 80
    .line 81
    const/4 v3, 0x6

    .line 82
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lldk;->g:Lldk;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lldk;

    .line 90
    .line 91
    const-string v2, "LOCAL_APP_ERROR"

    .line 92
    .line 93
    const/4 v3, 0x7

    .line 94
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lldk;->h:Lldk;

    .line 98
    .line 99
    aput-object v0, v1, v3

    .line 100
    .line 101
    new-instance v0, Lldk;

    .line 102
    .line 103
    const-string v2, "PROCESS_RESTART"

    .line 104
    .line 105
    const/16 v3, 0x8

    .line 106
    .line 107
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Lldk;->i:Lldk;

    .line 111
    .line 112
    aput-object v0, v1, v3

    .line 113
    .line 114
    new-instance v0, Lldk;

    .line 115
    .line 116
    const-string v2, "SHARED_PREFERENCES_DELETION"

    .line 117
    .line 118
    const/16 v3, 0x9

    .line 119
    .line 120
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 121
    .line 122
    .line 123
    sput-object v0, Lldk;->j:Lldk;

    .line 124
    .line 125
    aput-object v0, v1, v3

    .line 126
    .line 127
    new-instance v0, Lldk;

    .line 128
    .line 129
    const-string v2, "PHONESKY_FIX"

    .line 130
    .line 131
    const/16 v3, 0xa

    .line 132
    .line 133
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 134
    .line 135
    .line 136
    sput-object v0, Lldk;->k:Lldk;

    .line 137
    .line 138
    aput-object v0, v1, v3

    .line 139
    .line 140
    new-instance v0, Lldk;

    .line 141
    .line 142
    const-string v2, "COMPONENT_ENABLED_SETTING_FIX"

    .line 143
    .line 144
    const/16 v3, 0xb

    .line 145
    .line 146
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 147
    .line 148
    .line 149
    sput-object v0, Lldk;->l:Lldk;

    .line 150
    .line 151
    aput-object v0, v1, v3

    .line 152
    .line 153
    new-instance v0, Lldk;

    .line 154
    .line 155
    const-string v2, "EMERGENCY_PLAY_STORE_INSTALL"

    .line 156
    .line 157
    const/16 v3, 0xc

    .line 158
    .line 159
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 160
    .line 161
    .line 162
    sput-object v0, Lldk;->m:Lldk;

    .line 163
    .line 164
    aput-object v0, v1, v3

    .line 165
    .line 166
    new-instance v0, Lldk;

    .line 167
    .line 168
    const-string v2, "START_SERVICE"

    .line 169
    .line 170
    const/16 v3, 0xd

    .line 171
    .line 172
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 173
    .line 174
    .line 175
    sput-object v0, Lldk;->n:Lldk;

    .line 176
    .line 177
    aput-object v0, v1, v3

    .line 178
    .line 179
    new-instance v0, Lldk;

    .line 180
    .line 181
    const-string v2, "PHENOTYPE_SYNC"

    .line 182
    .line 183
    const/16 v3, 0xe

    .line 184
    .line 185
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 186
    .line 187
    .line 188
    sput-object v0, Lldk;->o:Lldk;

    .line 189
    .line 190
    aput-object v0, v1, v3

    .line 191
    .line 192
    new-instance v0, Lldk;

    .line 193
    .line 194
    const-string v2, "DELETE_SQL_FIX"

    .line 195
    .line 196
    const/16 v3, 0xf

    .line 197
    .line 198
    invoke-direct {v0, v2, v3, v3}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 199
    .line 200
    .line 201
    sput-object v0, Lldk;->p:Lldk;

    .line 202
    .line 203
    aput-object v0, v1, v3

    .line 204
    .line 205
    new-instance v0, Lldk;

    .line 206
    .line 207
    const/4 v2, -0x1

    .line 208
    const-string v3, "UNRECOGNIZED"

    .line 209
    .line 210
    const/16 v4, 0x10

    .line 211
    .line 212
    invoke-direct {v0, v3, v4, v2}, Lldk;-><init>(Ljava/lang/String;II)V

    .line 213
    .line 214
    .line 215
    sput-object v0, Lldk;->q:Lldk;

    .line 216
    .line 217
    aput-object v0, v1, v4

    .line 218
    .line 219
    sput-object v1, Lldk;->r:[Lldk;

    .line 220
    .line 221
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lldk;->s:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Lldk;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x0

    .line 5
    goto :goto_0

    .line 6
    :pswitch_0
    sget-object p0, Lldk;->p:Lldk;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :pswitch_1
    sget-object p0, Lldk;->o:Lldk;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :pswitch_2
    sget-object p0, Lldk;->n:Lldk;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :pswitch_3
    sget-object p0, Lldk;->m:Lldk;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_4
    sget-object p0, Lldk;->l:Lldk;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_5
    sget-object p0, Lldk;->k:Lldk;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_6
    sget-object p0, Lldk;->j:Lldk;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_7
    sget-object p0, Lldk;->i:Lldk;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_8
    sget-object p0, Lldk;->h:Lldk;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_9
    sget-object p0, Lldk;->g:Lldk;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_a
    sget-object p0, Lldk;->f:Lldk;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :pswitch_b
    sget-object p0, Lldk;->e:Lldk;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_c
    sget-object p0, Lldk;->d:Lldk;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :pswitch_d
    sget-object p0, Lldk;->c:Lldk;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_e
    sget-object p0, Lldk;->b:Lldk;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :pswitch_f
    sget-object p0, Lldk;->a:Lldk;

    .line 52
    .line 53
    :goto_0
    return-object p0

    .line 54
    nop

    .line 55
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static values()[Lldk;
    .locals 1

    .line 1
    sget-object v0, Lldk;->r:[Lldk;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lldk;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lldk;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Lldk;->q:Lldk;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Laaxv;->b()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget p0, p0, Lldk;->s:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lldk;->s:I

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
