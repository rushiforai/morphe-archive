.class public final enum Lxri;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lxri;

.field public static final enum b:Lxri;

.field public static final enum c:Lxri;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum d:Lxri;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum e:Lxri;

.field public static final enum f:Lxri;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum g:Lxri;

.field public static final enum h:Lxri;

.field public static final enum i:Lxri;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum j:Lxri;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum k:Lxri;

.field public static final enum l:Lxri;

.field public static final enum m:Lxri;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum n:Lxri;

.field public static final enum o:Lxri;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum p:Lxri;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum q:Lxri;

.field public static final enum r:Lxri;

.field private static final synthetic t:[Lxri;


# instance fields
.field public final s:I


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    new-instance v0, Lxri;

    .line 2
    .line 3
    const-string v1, "UNKNOWN_CONTENT_TYPE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lxri;->a:Lxri;

    .line 10
    .line 11
    const/16 v1, 0x12

    .line 12
    .line 13
    new-array v3, v1, [Lxri;

    .line 14
    .line 15
    aput-object v0, v3, v2

    .line 16
    .line 17
    new-instance v0, Lxri;

    .line 18
    .line 19
    const-string v2, "EXPRESSION_STICKER"

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    invoke-direct {v0, v2, v4, v4}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lxri;->b:Lxri;

    .line 26
    .line 27
    aput-object v0, v3, v4

    .line 28
    .line 29
    new-instance v0, Lxri;

    .line 30
    .line 31
    const-string v2, "BITMOJI_STICKER"

    .line 32
    .line 33
    const/4 v4, 0x2

    .line 34
    invoke-direct {v0, v2, v4, v4}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lxri;->c:Lxri;

    .line 38
    .line 39
    aput-object v0, v3, v4

    .line 40
    .line 41
    new-instance v0, Lxri;

    .line 42
    .line 43
    const-string v2, "AVATAR_STICKER"

    .line 44
    .line 45
    const/4 v4, 0x3

    .line 46
    invoke-direct {v0, v2, v4, v4}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lxri;->d:Lxri;

    .line 50
    .line 51
    aput-object v0, v3, v4

    .line 52
    .line 53
    new-instance v0, Lxri;

    .line 54
    .line 55
    const-string v2, "DYNAMIC_ART_STICKER"

    .line 56
    .line 57
    const/4 v4, 0x4

    .line 58
    const/16 v5, 0xa

    .line 59
    .line 60
    invoke-direct {v0, v2, v4, v5}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 61
    .line 62
    .line 63
    sput-object v0, Lxri;->e:Lxri;

    .line 64
    .line 65
    aput-object v0, v3, v4

    .line 66
    .line 67
    new-instance v0, Lxri;

    .line 68
    .line 69
    const-string v2, "PLAY_STORE_STICKER"

    .line 70
    .line 71
    const/4 v6, 0x5

    .line 72
    invoke-direct {v0, v2, v6, v4}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 73
    .line 74
    .line 75
    sput-object v0, Lxri;->f:Lxri;

    .line 76
    .line 77
    aput-object v0, v3, v6

    .line 78
    .line 79
    new-instance v0, Lxri;

    .line 80
    .line 81
    const-string v2, "TENOR_STICKER"

    .line 82
    .line 83
    const/4 v4, 0x6

    .line 84
    invoke-direct {v0, v2, v4, v6}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 85
    .line 86
    .line 87
    sput-object v0, Lxri;->g:Lxri;

    .line 88
    .line 89
    aput-object v0, v3, v4

    .line 90
    .line 91
    new-instance v0, Lxri;

    .line 92
    .line 93
    const-string v2, "EMOJI_KITCHEN_STICKER"

    .line 94
    .line 95
    const/4 v6, 0x7

    .line 96
    invoke-direct {v0, v2, v6, v4}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lxri;->h:Lxri;

    .line 100
    .line 101
    aput-object v0, v3, v6

    .line 102
    .line 103
    new-instance v0, Lxri;

    .line 104
    .line 105
    const-string v2, "EMOJI_KITCHEN_MIX"

    .line 106
    .line 107
    const/16 v4, 0x8

    .line 108
    .line 109
    const/16 v7, 0x9

    .line 110
    .line 111
    invoke-direct {v0, v2, v4, v7}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 112
    .line 113
    .line 114
    sput-object v0, Lxri;->i:Lxri;

    .line 115
    .line 116
    aput-object v0, v3, v4

    .line 117
    .line 118
    new-instance v0, Lxri;

    .line 119
    .line 120
    const-string v2, "IMAGE_SEARCH_GIF"

    .line 121
    .line 122
    invoke-direct {v0, v2, v7, v6}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 123
    .line 124
    .line 125
    sput-object v0, Lxri;->j:Lxri;

    .line 126
    .line 127
    aput-object v0, v3, v7

    .line 128
    .line 129
    new-instance v0, Lxri;

    .line 130
    .line 131
    const-string v2, "TENOR_GIF"

    .line 132
    .line 133
    invoke-direct {v0, v2, v5, v4}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 134
    .line 135
    .line 136
    sput-object v0, Lxri;->k:Lxri;

    .line 137
    .line 138
    aput-object v0, v3, v5

    .line 139
    .line 140
    new-instance v0, Lxri;

    .line 141
    .line 142
    const-string v2, "ANIMATED_EMOJI"

    .line 143
    .line 144
    const/16 v4, 0xb

    .line 145
    .line 146
    invoke-direct {v0, v2, v4, v4}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 147
    .line 148
    .line 149
    sput-object v0, Lxri;->l:Lxri;

    .line 150
    .line 151
    aput-object v0, v3, v4

    .line 152
    .line 153
    new-instance v0, Lxri;

    .line 154
    .line 155
    const-string v2, "REMIX_STICKER"

    .line 156
    .line 157
    const/16 v4, 0xc

    .line 158
    .line 159
    invoke-direct {v0, v2, v4, v1}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 160
    .line 161
    .line 162
    sput-object v0, Lxri;->m:Lxri;

    .line 163
    .line 164
    aput-object v0, v3, v4

    .line 165
    .line 166
    new-instance v0, Lxri;

    .line 167
    .line 168
    const/16 v1, 0x13

    .line 169
    .line 170
    const-string v2, "MYTHWEAVER_STICKER"

    .line 171
    .line 172
    const/16 v4, 0xd

    .line 173
    .line 174
    invoke-direct {v0, v2, v4, v1}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 175
    .line 176
    .line 177
    sput-object v0, Lxri;->n:Lxri;

    .line 178
    .line 179
    aput-object v0, v3, v4

    .line 180
    .line 181
    new-instance v0, Lxri;

    .line 182
    .line 183
    const/16 v1, 0x14

    .line 184
    .line 185
    const-string v2, "MEME_STUDIO"

    .line 186
    .line 187
    const/16 v4, 0xe

    .line 188
    .line 189
    invoke-direct {v0, v2, v4, v1}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 190
    .line 191
    .line 192
    sput-object v0, Lxri;->o:Lxri;

    .line 193
    .line 194
    aput-object v0, v3, v4

    .line 195
    .line 196
    new-instance v0, Lxri;

    .line 197
    .line 198
    const/16 v1, 0x15

    .line 199
    .line 200
    const-string v2, "PHOTO_PICKER"

    .line 201
    .line 202
    const/16 v4, 0xf

    .line 203
    .line 204
    invoke-direct {v0, v2, v4, v1}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 205
    .line 206
    .line 207
    sput-object v0, Lxri;->p:Lxri;

    .line 208
    .line 209
    aput-object v0, v3, v4

    .line 210
    .line 211
    new-instance v0, Lxri;

    .line 212
    .line 213
    const/16 v1, 0x16

    .line 214
    .line 215
    const-string v2, "CUSTOM_GENERATED_STICKER"

    .line 216
    .line 217
    const/16 v4, 0x10

    .line 218
    .line 219
    invoke-direct {v0, v2, v4, v1}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 220
    .line 221
    .line 222
    sput-object v0, Lxri;->q:Lxri;

    .line 223
    .line 224
    aput-object v0, v3, v4

    .line 225
    .line 226
    new-instance v0, Lxri;

    .line 227
    .line 228
    const/16 v1, 0x17

    .line 229
    .line 230
    const-string v2, "CUSTOM_SEGMENTED_STICKER"

    .line 231
    .line 232
    const/16 v4, 0x11

    .line 233
    .line 234
    invoke-direct {v0, v2, v4, v1}, Lxri;-><init>(Ljava/lang/String;II)V

    .line 235
    .line 236
    .line 237
    sput-object v0, Lxri;->r:Lxri;

    .line 238
    .line 239
    aput-object v0, v3, v4

    .line 240
    .line 241
    sput-object v3, Lxri;->t:[Lxri;

    .line 242
    .line 243
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lxri;->s:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Lxri;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    packed-switch p0, :pswitch_data_1

    .line 5
    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :pswitch_0
    sget-object p0, Lxri;->r:Lxri;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :pswitch_1
    sget-object p0, Lxri;->q:Lxri;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :pswitch_2
    sget-object p0, Lxri;->p:Lxri;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_3
    sget-object p0, Lxri;->o:Lxri;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_4
    sget-object p0, Lxri;->n:Lxri;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_5
    sget-object p0, Lxri;->m:Lxri;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_6
    sget-object p0, Lxri;->l:Lxri;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_7
    sget-object p0, Lxri;->e:Lxri;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_8
    sget-object p0, Lxri;->i:Lxri;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_9
    sget-object p0, Lxri;->k:Lxri;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :pswitch_a
    sget-object p0, Lxri;->j:Lxri;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_b
    sget-object p0, Lxri;->h:Lxri;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :pswitch_c
    sget-object p0, Lxri;->g:Lxri;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_d
    sget-object p0, Lxri;->f:Lxri;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :pswitch_e
    sget-object p0, Lxri;->d:Lxri;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :pswitch_f
    sget-object p0, Lxri;->c:Lxri;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :pswitch_10
    sget-object p0, Lxri;->b:Lxri;

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :pswitch_11
    sget-object p0, Lxri;->a:Lxri;

    .line 61
    .line 62
    :goto_0
    return-object p0

    .line 63
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_11
        :pswitch_10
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
    .end packed-switch

    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    .line 77
    .line 78
    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    :pswitch_data_1
    .packed-switch 0x12
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static values()[Lxri;
    .locals 1

    .line 1
    sget-object v0, Lxri;->t:[Lxri;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lxri;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lxri;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lxri;->s:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lxri;->s:I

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
