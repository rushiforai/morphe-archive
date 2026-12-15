.class public final Lqfp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/List;

.field public final b:Ljava/lang/String;

.field public final c:I

.field public final d:J

.field public final e:F

.field public final f:J

.field public final g:Ljava/lang/String;

.field public final h:J

.field public final i:Lqfq;

.field public final j:Lqge;

.field public final k:I

.field public final l:I

.field public final m:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

.field public final n:[I

.field public final o:J

.field public final p:J

.field public final q:Lwze;

.field public final r:Lwze;


# direct methods
.method public constructor <init>(Landroid/os/Parcel;)V
    .locals 5

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "source"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    new-instance v1, Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 18
    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    :goto_0
    const/4 v3, 0x1

    .line 22
    if-ge v2, v0, :cond_4

    .line 23
    .line 24
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    if-eq v4, v3, :cond_2

    .line 29
    .line 30
    const/4 v3, 0x2

    .line 31
    if-ne v4, v3, :cond_3

    .line 32
    .line 33
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    if-nez v3, :cond_1

    .line 38
    .line 39
    invoke-static {}, Lacyo;->g()V

    .line 40
    .line 41
    .line 42
    :cond_1
    new-instance v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$UnparceledProvider;

    .line 43
    .line 44
    invoke-direct {v4, v3}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$UnparceledProvider;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_2
    new-instance v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;

    .line 52
    .line 53
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    invoke-direct {v3, v4}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;-><init>(I)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    :cond_3
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_4
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    const-string v1, "copyOf(...)"

    .line 71
    .line 72
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    iput-object v0, p0, Lqfp;->a:Ljava/util/List;

    .line 76
    .line 77
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    if-nez v0, :cond_5

    .line 82
    .line 83
    invoke-static {}, Lacyo;->g()V

    .line 84
    .line 85
    .line 86
    :cond_5
    iput-object v0, p0, Lqfp;->b:Ljava/lang/String;

    .line 87
    .line 88
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    iput v0, p0, Lqfp;->c:I

    .line 93
    .line 94
    invoke-virtual {p1}, Landroid/os/Parcel;->readLong()J

    .line 95
    .line 96
    .line 97
    move-result-wide v0

    .line 98
    iput-wide v0, p0, Lqfp;->d:J

    .line 99
    .line 100
    invoke-virtual {p1}, Landroid/os/Parcel;->readFloat()F

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    iput v0, p0, Lqfp;->e:F

    .line 105
    .line 106
    invoke-virtual {p1}, Landroid/os/Parcel;->readLong()J

    .line 107
    .line 108
    .line 109
    move-result-wide v0

    .line 110
    iput-wide v0, p0, Lqfp;->f:J

    .line 111
    .line 112
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    iput-object v0, p0, Lqfp;->g:Ljava/lang/String;

    .line 117
    .line 118
    invoke-virtual {p1}, Landroid/os/Parcel;->readLong()J

    .line 119
    .line 120
    .line 121
    move-result-wide v0

    .line 122
    iput-wide v0, p0, Lqfp;->h:J

    .line 123
    .line 124
    invoke-static {}, Lqfq;->values()[Lqfq;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    const/4 v2, -0x1

    .line 133
    const/4 v4, 0x0

    .line 134
    if-ne v1, v2, :cond_6

    .line 135
    .line 136
    move-object v0, v4

    .line 137
    goto :goto_2

    .line 138
    :cond_6
    aget-object v0, v0, v1

    .line 139
    .line 140
    :goto_2
    if-nez v0, :cond_7

    .line 141
    .line 142
    invoke-static {}, Lacyo;->g()V

    .line 143
    .line 144
    .line 145
    :cond_7
    iput-object v0, p0, Lqfp;->i:Lqfq;

    .line 146
    .line 147
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 152
    .line 153
    .line 154
    move-result v1

    .line 155
    if-nez v1, :cond_8

    .line 156
    .line 157
    sget-object v1, Lqge;->a:Lxhg;

    .line 158
    .line 159
    invoke-static {v0}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    :cond_8
    iput-object v4, p0, Lqfp;->j:Lqge;

    .line 164
    .line 165
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 166
    .line 167
    .line 168
    move-result v0

    .line 169
    iput v0, p0, Lqfp;->k:I

    .line 170
    .line 171
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    iput v0, p0, Lqfp;->l:I

    .line 176
    .line 177
    new-instance v0, Lslf;

    .line 178
    .line 179
    sget-object v1, Lqey;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 180
    .line 181
    invoke-direct {v0, v1}, Lslf;-><init>(Landroid/os/Parcelable$Creator;)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {v0, p1}, Lslf;->b(Landroid/os/Parcel;)V

    .line 185
    .line 186
    .line 187
    new-instance v1, Lslf;

    .line 188
    .line 189
    new-instance v2, Lqff;

    .line 190
    .line 191
    invoke-direct {v2, v0, v3}, Lqff;-><init>(Lslf;I)V

    .line 192
    .line 193
    .line 194
    invoke-direct {v1, v2}, Lslf;-><init>(Landroid/os/Parcelable$Creator;)V

    .line 195
    .line 196
    .line 197
    invoke-virtual {v1, p1}, Lslf;->b(Landroid/os/Parcel;)V

    .line 198
    .line 199
    .line 200
    new-instance v0, Lslf;

    .line 201
    .line 202
    new-instance v2, Lqff;

    .line 203
    .line 204
    const/4 v3, 0x4

    .line 205
    invoke-direct {v2, v1, v3}, Lqff;-><init>(Lslf;I)V

    .line 206
    .line 207
    .line 208
    invoke-direct {v0, v2}, Lslf;-><init>(Landroid/os/Parcelable$Creator;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v0, p1}, Lslf;->b(Landroid/os/Parcel;)V

    .line 212
    .line 213
    .line 214
    new-instance v1, Lqff;

    .line 215
    .line 216
    const/4 v2, 0x3

    .line 217
    invoke-direct {v1, v0, v2}, Lqff;-><init>(Lslf;I)V

    .line 218
    .line 219
    .line 220
    invoke-static {p1, v1}, Lvki;->bo(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    check-cast v0, [Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 225
    .line 226
    iput-object v0, p0, Lqfp;->m:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 227
    .line 228
    invoke-virtual {p1}, Landroid/os/Parcel;->createIntArray()[I

    .line 229
    .line 230
    .line 231
    move-result-object v0

    .line 232
    iput-object v0, p0, Lqfp;->n:[I

    .line 233
    .line 234
    invoke-virtual {p1}, Landroid/os/Parcel;->readLong()J

    .line 235
    .line 236
    .line 237
    move-result-wide v0

    .line 238
    iput-wide v0, p0, Lqfp;->o:J

    .line 239
    .line 240
    invoke-virtual {p1}, Landroid/os/Parcel;->readLong()J

    .line 241
    .line 242
    .line 243
    move-result-wide v0

    .line 244
    iput-wide v0, p0, Lqfp;->p:J

    .line 245
    .line 246
    invoke-static {p1}, Lvki;->bk(Landroid/os/Parcel;)Lwze;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    if-nez v0, :cond_9

    .line 251
    .line 252
    invoke-static {}, Lacyo;->g()V

    .line 253
    .line 254
    .line 255
    :cond_9
    iput-object v0, p0, Lqfp;->q:Lwze;

    .line 256
    .line 257
    invoke-static {p1}, Lvki;->bk(Landroid/os/Parcel;)Lwze;

    .line 258
    .line 259
    .line 260
    move-result-object p1

    .line 261
    if-nez p1, :cond_a

    .line 262
    .line 263
    invoke-static {}, Lacyo;->g()V

    .line 264
    .line 265
    .line 266
    :cond_a
    iput-object p1, p0, Lqfp;->r:Lwze;

    .line 267
    .line 268
    return-void
.end method
