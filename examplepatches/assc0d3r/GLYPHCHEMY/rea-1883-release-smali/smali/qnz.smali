.class public final Lqnz;
.super Ldtk;
.source "PG"


# static fields
.field public static final a:Lqnz;

.field public static final b:Lqnz;

.field public static final c:Lqnz;

.field public static final d:Lqnz;

.field public static final e:Lqnz;

.field public static final f:Lqnz;

.field public static final g:Lqnz;

.field public static final h:Lqnz;

.field public static final i:Lqnz;

.field public static final j:Lqnz;

.field public static final k:Lqnz;

.field public static final l:Lqnz;

.field public static final m:Lqnz;

.field public static final n:Lqnz;

.field public static final o:Lqnz;

.field public static final p:Lqnz;

.field public static final q:Lqnz;

.field public static final r:Lqnz;

.field public static final s:Lqnz;

.field public static final t:Lqnz;

.field public static final u:Lqnz;

.field public static final v:Lqnz;


# instance fields
.field public final w:Ljava/lang/String;

.field public final x:Lxre;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lxre;->a:Lxre;

    .line 2
    .line 3
    new-instance v1, Lqnz;

    .line 4
    .line 5
    const-string v2, "Uncategorized"

    .line 6
    .line 7
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 8
    .line 9
    .line 10
    sput-object v1, Lqnz;->a:Lqnz;

    .line 11
    .line 12
    sget-object v0, Lxre;->j:Lxre;

    .line 13
    .line 14
    new-instance v1, Lqnz;

    .line 15
    .line 16
    const-string v2, "Autocomplete"

    .line 17
    .line 18
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 19
    .line 20
    .line 21
    sput-object v1, Lqnz;->b:Lqnz;

    .line 22
    .line 23
    sget-object v0, Lxre;->w:Lxre;

    .line 24
    .line 25
    new-instance v1, Lqnz;

    .line 26
    .line 27
    const-string v2, "Local"

    .line 28
    .line 29
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 30
    .line 31
    .line 32
    sput-object v1, Lqnz;->c:Lqnz;

    .line 33
    .line 34
    sget-object v0, Lxre;->B:Lxre;

    .line 35
    .line 36
    new-instance v1, Lqnz;

    .line 37
    .line 38
    const-string v2, "TenorFeaturedMetadata"

    .line 39
    .line 40
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 41
    .line 42
    .line 43
    sput-object v1, Lqnz;->d:Lqnz;

    .line 44
    .line 45
    sget-object v0, Lxre;->i:Lxre;

    .line 46
    .line 47
    new-instance v1, Lqnz;

    .line 48
    .line 49
    const-string v2, "TenorAnimatedImage"

    .line 50
    .line 51
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 52
    .line 53
    .line 54
    sput-object v1, Lqnz;->e:Lqnz;

    .line 55
    .line 56
    sget-object v0, Lxre;->D:Lxre;

    .line 57
    .line 58
    new-instance v1, Lqnz;

    .line 59
    .line 60
    const-string v2, "TenorStaticImage"

    .line 61
    .line 62
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 63
    .line 64
    .line 65
    sput-object v1, Lqnz;->f:Lqnz;

    .line 66
    .line 67
    sget-object v0, Lxre;->h:Lxre;

    .line 68
    .line 69
    new-instance v1, Lqnz;

    .line 70
    .line 71
    const-string v2, "TenorImageThumbnail"

    .line 72
    .line 73
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 74
    .line 75
    .line 76
    sput-object v1, Lqnz;->g:Lqnz;

    .line 77
    .line 78
    sget-object v0, Lxre;->k:Lxre;

    .line 79
    .line 80
    new-instance v1, Lqnz;

    .line 81
    .line 82
    const-string v2, "TenorCategoryMetadata"

    .line 83
    .line 84
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 85
    .line 86
    .line 87
    sput-object v1, Lqnz;->h:Lqnz;

    .line 88
    .line 89
    sget-object v0, Lxre;->f:Lxre;

    .line 90
    .line 91
    new-instance v1, Lqnz;

    .line 92
    .line 93
    const-string v2, "TenorGifSearchMetadata"

    .line 94
    .line 95
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 96
    .line 97
    .line 98
    sput-object v1, Lqnz;->i:Lqnz;

    .line 99
    .line 100
    sget-object v0, Lxre;->C:Lxre;

    .line 101
    .line 102
    new-instance v1, Lqnz;

    .line 103
    .line 104
    const-string v2, "TenorStickerSearchMetadata"

    .line 105
    .line 106
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 107
    .line 108
    .line 109
    sput-object v1, Lqnz;->j:Lqnz;

    .line 110
    .line 111
    sget-object v0, Lxre;->e:Lxre;

    .line 112
    .line 113
    new-instance v1, Lqnz;

    .line 114
    .line 115
    const-string v2, "Gif"

    .line 116
    .line 117
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 118
    .line 119
    .line 120
    sput-object v1, Lqnz;->k:Lqnz;

    .line 121
    .line 122
    sget-object v0, Lxre;->d:Lxre;

    .line 123
    .line 124
    new-instance v1, Lqnz;

    .line 125
    .line 126
    const-string v2, "GifThumbnail"

    .line 127
    .line 128
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 129
    .line 130
    .line 131
    sput-object v1, Lqnz;->l:Lqnz;

    .line 132
    .line 133
    sget-object v0, Lxre;->c:Lxre;

    .line 134
    .line 135
    new-instance v1, Lqnz;

    .line 136
    .line 137
    const-string v2, "GifMetadata"

    .line 138
    .line 139
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 140
    .line 141
    .line 142
    sput-object v1, Lqnz;->m:Lqnz;

    .line 143
    .line 144
    sget-object v0, Lxre;->m:Lxre;

    .line 145
    .line 146
    new-instance v1, Lqnz;

    .line 147
    .line 148
    const-string v2, "StickerImage"

    .line 149
    .line 150
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 151
    .line 152
    .line 153
    sput-object v1, Lqnz;->n:Lqnz;

    .line 154
    .line 155
    sget-object v0, Lxre;->x:Lxre;

    .line 156
    .line 157
    new-instance v1, Lqnz;

    .line 158
    .line 159
    const-string v2, "PlaystoreStickerImage"

    .line 160
    .line 161
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 162
    .line 163
    .line 164
    sput-object v1, Lqnz;->o:Lqnz;

    .line 165
    .line 166
    sget-object v0, Lxre;->y:Lxre;

    .line 167
    .line 168
    new-instance v1, Lqnz;

    .line 169
    .line 170
    const-string v2, "TenorSearchSuggestionMetadata"

    .line 171
    .line 172
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 173
    .line 174
    .line 175
    sput-object v1, Lqnz;->p:Lqnz;

    .line 176
    .line 177
    sget-object v0, Lxre;->z:Lxre;

    .line 178
    .line 179
    new-instance v1, Lqnz;

    .line 180
    .line 181
    const-string v2, "TenorTrendingSearchTermMetadata"

    .line 182
    .line 183
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 184
    .line 185
    .line 186
    sput-object v1, Lqnz;->q:Lqnz;

    .line 187
    .line 188
    sget-object v0, Lxre;->A:Lxre;

    .line 189
    .line 190
    new-instance v1, Lqnz;

    .line 191
    .line 192
    const-string v2, "TenorAutocompleteMetadata"

    .line 193
    .line 194
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 195
    .line 196
    .line 197
    sput-object v1, Lqnz;->r:Lqnz;

    .line 198
    .line 199
    sget-object v0, Lxre;->l:Lxre;

    .line 200
    .line 201
    new-instance v1, Lqnz;

    .line 202
    .line 203
    const-string v2, "ExpressiveStickerMetadata"

    .line 204
    .line 205
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 206
    .line 207
    .line 208
    sput-object v1, Lqnz;->s:Lqnz;

    .line 209
    .line 210
    sget-object v0, Lxre;->F:Lxre;

    .line 211
    .line 212
    new-instance v1, Lqnz;

    .line 213
    .line 214
    const-string v2, "Emoji"

    .line 215
    .line 216
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 217
    .line 218
    .line 219
    sput-object v1, Lqnz;->t:Lqnz;

    .line 220
    .line 221
    sget-object v0, Lxre;->G:Lxre;

    .line 222
    .line 223
    new-instance v1, Lqnz;

    .line 224
    .line 225
    const-string v2, "EmojiKitchen"

    .line 226
    .line 227
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 228
    .line 229
    .line 230
    sput-object v1, Lqnz;->u:Lqnz;

    .line 231
    .line 232
    sget-object v0, Lxre;->E:Lxre;

    .line 233
    .line 234
    new-instance v1, Lqnz;

    .line 235
    .line 236
    const-string v2, "TenorRegisterShare"

    .line 237
    .line 238
    invoke-direct {v1, v2, v0}, Lqnz;-><init>(Ljava/lang/String;Lxre;)V

    .line 239
    .line 240
    .line 241
    sput-object v1, Lqnz;->v:Lqnz;

    .line 242
    .line 243
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lxre;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqnz;->w:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lqnz;->x:Lxre;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lqnz;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lqnz;

    .line 7
    .line 8
    iget-object v0, p0, Lqnz;->w:Ljava/lang/String;

    .line 9
    .line 10
    iget-object v2, p1, Lqnz;->w:Ljava/lang/String;

    .line 11
    .line 12
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget-object p0, p0, Lqnz;->x:Lxre;

    .line 19
    .line 20
    iget-object p1, p1, Lqnz;->x:Lxre;

    .line 21
    .line 22
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-eqz p0, :cond_0

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 1

    .line 1
    iget-object v0, p0, Lqnz;->w:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object p0, p0, Lqnz;->x:Lxre;

    .line 10
    .line 11
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    add-int/2addr v0, p0

    .line 16
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Lqnz;->w:Ljava/lang/String;

    .line 2
    .line 3
    iget-object p0, p0, Lqnz;->x:Lxre;

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    new-array v1, v1, [Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    aput-object v0, v1, v2

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    aput-object p0, v1, v0

    .line 13
    .line 14
    const-string p0, "featureName;searchFeature"

    .line 15
    .line 16
    const-string v0, ";"

    .line 17
    .line 18
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    new-instance v0, Ljava/lang/StringBuilder;

    .line 23
    .line 24
    const-string v3, "qnz["

    .line 25
    .line 26
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    array-length v3, p0

    .line 30
    if-ge v2, v3, :cond_1

    .line 31
    .line 32
    aget-object v4, p0, v2

    .line 33
    .line 34
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    const/16 v4, 0x3d

    .line 38
    .line 39
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    aget-object v4, v1, v2

    .line 43
    .line 44
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    add-int/lit8 v3, v3, -0x1

    .line 48
    .line 49
    if-eq v2, v3, :cond_0

    .line 50
    .line 51
    const-string v3, ", "

    .line 52
    .line 53
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    const/16 p0, 0x5d

    .line 60
    .line 61
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    return-object p0
.end method
