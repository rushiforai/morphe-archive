.class public final Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;
.implements Lobz;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:J

.field public c:Z

.field public d:Lqhy;

.field public volatile e:J

.field public final f:Laawz;

.field public final g:Laawz;

.field public final h:Lnrp;

.field private final i:Lqia;

.field private final j:Lshi;

.field private final k:Z

.field private final l:Landroid/content/Context;

.field private final m:Ljava/util/List;

.field private n:[B

.field private final o:Lshn;

.field private final p:Lsjq;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0x2c

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/List;[B)V
    .locals 4

    .line 73
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lzkd;->a:Lzkd;

    .line 74
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->f:Laawz;

    .line 75
    sget-object v0, Lzcn;->a:Lzcn;

    .line 76
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    const-wide/16 v0, 0x0

    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    const/4 v2, 0x0

    iput-boolean v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    new-instance v3, Lnrp;

    .line 77
    invoke-direct {v3, p0}, Lnrp;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;)V

    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e:J

    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l:Landroid/content/Context;

    const/4 p1, 0x0

    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->j:Lshi;

    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m:Ljava/util/List;

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->n:[B

    .line 78
    new-instance p2, Lskb;

    invoke-direct {p2, p0}, Lskb;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;)V

    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->i:Lqia;

    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->o:Lshn;

    iput-boolean v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->k:Z

    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->p:Lsjq;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lshn;Ljava/util/List;Lshi;)V
    .locals 3

    .line 66
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lzkd;->a:Lzkd;

    .line 67
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->f:Laawz;

    .line 68
    sget-object v0, Lzcn;->a:Lzcn;

    .line 69
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    const-wide/16 v0, 0x0

    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    const/4 v2, 0x0

    iput-boolean v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    new-instance v2, Lnrp;

    .line 70
    invoke-direct {v2, p0}, Lnrp;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;)V

    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e:J

    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l:Landroid/content/Context;

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m:Ljava/util/List;

    iput-object p4, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->j:Lshi;

    .line 71
    new-instance p1, Lskb;

    invoke-direct {p1, p0}, Lskb;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;)V

    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->i:Lqia;

    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->o:Lshn;

    const/4 p1, 0x1

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->k:Z

    const/4 p1, 0x0

    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->p:Lsjq;

    .line 72
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m()V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsjq;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lzkd;->a:Lzkd;

    .line 5
    .line 6
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->f:Laawz;

    .line 11
    .line 12
    sget-object v0, Lzcn;->a:Lzcn;

    .line 13
    .line 14
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    .line 19
    .line 20
    const-wide/16 v0, 0x0

    .line 21
    .line 22
    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    iput-boolean v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 26
    .line 27
    new-instance v3, Lnrp;

    .line 28
    .line 29
    invoke-direct {v3, p0}, Lnrp;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;)V

    .line 30
    .line 31
    .line 32
    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    .line 33
    .line 34
    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e:J

    .line 35
    .line 36
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l:Landroid/content/Context;

    .line 37
    .line 38
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->p:Lsjq;

    .line 39
    .line 40
    sget-object p1, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 41
    .line 42
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m:Ljava/util/List;

    .line 43
    .line 44
    const/4 p1, 0x0

    .line 45
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->j:Lshi;

    .line 46
    .line 47
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->o:Lshn;

    .line 48
    .line 49
    iput-boolean v2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->k:Z

    .line 50
    .line 51
    new-array p1, v2, [B

    .line 52
    .line 53
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->n:[B

    .line 54
    .line 55
    new-instance p1, Lskb;

    .line 56
    .line 57
    invoke-direct {p1, p0}, Lskb;-><init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;)V

    .line 58
    .line 59
    .line 60
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->i:Lqia;

    .line 61
    .line 62
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m()V

    .line 63
    .line 64
    .line 65
    return-void
.end method

.method public static c(Landroid/content/Context;Lshm;Ljava/util/List;)Lshn;
    .locals 8

    .line 1
    sget-object v0, Lshn;->a:Lshn;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lshl;->a:Lshl;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_9

    .line 22
    .line 23
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Ljava/lang/String;

    .line 28
    .line 29
    invoke-virtual {v1}, Laawz;->R()V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1}, Laawz;->aL()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    const/16 v4, 0x8

    .line 40
    .line 41
    sparse-switch v3, :sswitch_data_0

    .line 42
    .line 43
    .line 44
    goto/16 :goto_1

    .line 45
    .line 46
    :sswitch_0
    const-string v3, "TopicsProcessor"

    .line 47
    .line 48
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    if-eqz v4, :cond_8

    .line 53
    .line 54
    invoke-virtual {v1}, Laawz;->O()V

    .line 55
    .line 56
    .line 57
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 58
    .line 59
    check-cast v2, Lshl;

    .line 60
    .line 61
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    iget v4, v2, Lshl;->b:I

    .line 65
    .line 66
    or-int/lit8 v4, v4, 0x1

    .line 67
    .line 68
    iput v4, v2, Lshl;->b:I

    .line 69
    .line 70
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 71
    .line 72
    sget-object v2, Lsji;->j:Lsji;

    .line 73
    .line 74
    iget v2, v2, Lsji;->y:I

    .line 75
    .line 76
    add-int/lit8 v2, v2, -0x1

    .line 77
    .line 78
    invoke-virtual {v1}, Laawz;->O()V

    .line 79
    .line 80
    .line 81
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 82
    .line 83
    check-cast v3, Lshl;

    .line 84
    .line 85
    iget v4, v3, Lshl;->b:I

    .line 86
    .line 87
    or-int/lit8 v4, v4, 0x2

    .line 88
    .line 89
    iput v4, v3, Lshl;->b:I

    .line 90
    .line 91
    iput v2, v3, Lshl;->f:I

    .line 92
    .line 93
    iget-object v2, p1, Lshm;->f:Lshu;

    .line 94
    .line 95
    if-nez v2, :cond_0

    .line 96
    .line 97
    sget-object v2, Lshu;->a:Lshu;

    .line 98
    .line 99
    :cond_0
    invoke-virtual {v1}, Laawz;->O()V

    .line 100
    .line 101
    .line 102
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 103
    .line 104
    check-cast v3, Lshl;

    .line 105
    .line 106
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    iput-object v2, v3, Lshl;->d:Ljava/lang/Object;

    .line 110
    .line 111
    const/16 v2, 0x9

    .line 112
    .line 113
    iput v2, v3, Lshl;->c:I

    .line 114
    .line 115
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    check-cast v2, Lshl;

    .line 120
    .line 121
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 122
    .line 123
    .line 124
    goto/16 :goto_2

    .line 125
    .line 126
    :sswitch_1
    const-string v3, "MuseStatsProcessor"

    .line 127
    .line 128
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result v5

    .line 132
    if-eqz v5, :cond_8

    .line 133
    .line 134
    iget-object v2, p1, Lshm;->i:Lshr;

    .line 135
    .line 136
    if-nez v2, :cond_1

    .line 137
    .line 138
    sget-object v2, Lshr;->a:Lshr;

    .line 139
    .line 140
    :cond_1
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->p(Landroid/content/Context;)Laawg;

    .line 145
    .line 146
    .line 147
    move-result-object v5

    .line 148
    if-eqz v5, :cond_2

    .line 149
    .line 150
    invoke-virtual {v2}, Laawz;->O()V

    .line 151
    .line 152
    .line 153
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast v6, Lshr;

    .line 156
    .line 157
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    iget v7, v6, Lshr;->b:I

    .line 161
    .line 162
    or-int/2addr v7, v4

    .line 163
    iput v7, v6, Lshr;->b:I

    .line 164
    .line 165
    iput-object v5, v6, Lshr;->c:Laawg;

    .line 166
    .line 167
    :cond_2
    invoke-virtual {v1}, Laawz;->O()V

    .line 168
    .line 169
    .line 170
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 171
    .line 172
    check-cast v4, Lshl;

    .line 173
    .line 174
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    iget v5, v4, Lshl;->b:I

    .line 178
    .line 179
    or-int/lit8 v5, v5, 0x1

    .line 180
    .line 181
    iput v5, v4, Lshl;->b:I

    .line 182
    .line 183
    iput-object v3, v4, Lshl;->e:Ljava/lang/String;

    .line 184
    .line 185
    sget-object v3, Lsji;->u:Lsji;

    .line 186
    .line 187
    iget v3, v3, Lsji;->y:I

    .line 188
    .line 189
    add-int/lit8 v3, v3, -0x1

    .line 190
    .line 191
    invoke-virtual {v1}, Laawz;->O()V

    .line 192
    .line 193
    .line 194
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 195
    .line 196
    check-cast v4, Lshl;

    .line 197
    .line 198
    iget v5, v4, Lshl;->b:I

    .line 199
    .line 200
    or-int/lit8 v5, v5, 0x2

    .line 201
    .line 202
    iput v5, v4, Lshl;->b:I

    .line 203
    .line 204
    iput v3, v4, Lshl;->f:I

    .line 205
    .line 206
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 207
    .line 208
    .line 209
    move-result-object v2

    .line 210
    check-cast v2, Lshr;

    .line 211
    .line 212
    invoke-virtual {v1}, Laawz;->O()V

    .line 213
    .line 214
    .line 215
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 216
    .line 217
    check-cast v3, Lshl;

    .line 218
    .line 219
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    iput-object v2, v3, Lshl;->d:Ljava/lang/Object;

    .line 223
    .line 224
    const/16 v2, 0xd

    .line 225
    .line 226
    iput v2, v3, Lshl;->c:I

    .line 227
    .line 228
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 229
    .line 230
    .line 231
    move-result-object v2

    .line 232
    check-cast v2, Lshl;

    .line 233
    .line 234
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 235
    .line 236
    .line 237
    goto/16 :goto_2

    .line 238
    .line 239
    :sswitch_2
    const-string v3, "GestureRevertProcessor"

    .line 240
    .line 241
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 242
    .line 243
    .line 244
    move-result v4

    .line 245
    if-eqz v4, :cond_8

    .line 246
    .line 247
    invoke-virtual {v1}, Laawz;->O()V

    .line 248
    .line 249
    .line 250
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 251
    .line 252
    check-cast v2, Lshl;

    .line 253
    .line 254
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    iget v4, v2, Lshl;->b:I

    .line 258
    .line 259
    or-int/lit8 v4, v4, 0x1

    .line 260
    .line 261
    iput v4, v2, Lshl;->b:I

    .line 262
    .line 263
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 264
    .line 265
    sget-object v2, Lsji;->e:Lsji;

    .line 266
    .line 267
    iget v2, v2, Lsji;->y:I

    .line 268
    .line 269
    add-int/lit8 v2, v2, -0x1

    .line 270
    .line 271
    invoke-virtual {v1}, Laawz;->O()V

    .line 272
    .line 273
    .line 274
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 275
    .line 276
    check-cast v3, Lshl;

    .line 277
    .line 278
    iget v4, v3, Lshl;->b:I

    .line 279
    .line 280
    or-int/lit8 v4, v4, 0x2

    .line 281
    .line 282
    iput v4, v3, Lshl;->b:I

    .line 283
    .line 284
    iput v2, v3, Lshl;->f:I

    .line 285
    .line 286
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 287
    .line 288
    .line 289
    move-result-object v2

    .line 290
    check-cast v2, Lshl;

    .line 291
    .line 292
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 293
    .line 294
    .line 295
    goto/16 :goto_2

    .line 296
    .line 297
    :sswitch_3
    const-string v3, "AutoCorrectionStatsProcessor"

    .line 298
    .line 299
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 300
    .line 301
    .line 302
    move-result v4

    .line 303
    if-eqz v4, :cond_8

    .line 304
    .line 305
    invoke-virtual {v1}, Laawz;->O()V

    .line 306
    .line 307
    .line 308
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 309
    .line 310
    check-cast v2, Lshl;

    .line 311
    .line 312
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    iget v4, v2, Lshl;->b:I

    .line 316
    .line 317
    or-int/lit8 v4, v4, 0x1

    .line 318
    .line 319
    iput v4, v2, Lshl;->b:I

    .line 320
    .line 321
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 322
    .line 323
    sget-object v2, Lsji;->f:Lsji;

    .line 324
    .line 325
    iget v2, v2, Lsji;->y:I

    .line 326
    .line 327
    add-int/lit8 v2, v2, -0x1

    .line 328
    .line 329
    invoke-virtual {v1}, Laawz;->O()V

    .line 330
    .line 331
    .line 332
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 333
    .line 334
    check-cast v3, Lshl;

    .line 335
    .line 336
    iget v4, v3, Lshl;->b:I

    .line 337
    .line 338
    or-int/lit8 v4, v4, 0x2

    .line 339
    .line 340
    iput v4, v3, Lshl;->b:I

    .line 341
    .line 342
    iput v2, v3, Lshl;->f:I

    .line 343
    .line 344
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 345
    .line 346
    .line 347
    move-result-object v2

    .line 348
    check-cast v2, Lshl;

    .line 349
    .line 350
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 351
    .line 352
    .line 353
    goto/16 :goto_2

    .line 354
    .line 355
    :sswitch_4
    const-string v3, "PatternsProcessor"

    .line 356
    .line 357
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 358
    .line 359
    .line 360
    move-result v4

    .line 361
    if-eqz v4, :cond_8

    .line 362
    .line 363
    invoke-virtual {v1}, Laawz;->O()V

    .line 364
    .line 365
    .line 366
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 367
    .line 368
    check-cast v2, Lshl;

    .line 369
    .line 370
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    iget v4, v2, Lshl;->b:I

    .line 374
    .line 375
    or-int/lit8 v4, v4, 0x1

    .line 376
    .line 377
    iput v4, v2, Lshl;->b:I

    .line 378
    .line 379
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 380
    .line 381
    sget-object v2, Lsji;->k:Lsji;

    .line 382
    .line 383
    iget v2, v2, Lsji;->y:I

    .line 384
    .line 385
    add-int/lit8 v2, v2, -0x1

    .line 386
    .line 387
    invoke-virtual {v1}, Laawz;->O()V

    .line 388
    .line 389
    .line 390
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 391
    .line 392
    check-cast v3, Lshl;

    .line 393
    .line 394
    iget v4, v3, Lshl;->b:I

    .line 395
    .line 396
    or-int/lit8 v4, v4, 0x2

    .line 397
    .line 398
    iput v4, v3, Lshl;->b:I

    .line 399
    .line 400
    iput v2, v3, Lshl;->f:I

    .line 401
    .line 402
    iget-object v2, p1, Lshm;->g:Lshs;

    .line 403
    .line 404
    if-nez v2, :cond_3

    .line 405
    .line 406
    sget-object v2, Lshs;->a:Lshs;

    .line 407
    .line 408
    :cond_3
    invoke-virtual {v1}, Laawz;->O()V

    .line 409
    .line 410
    .line 411
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 412
    .line 413
    check-cast v3, Lshl;

    .line 414
    .line 415
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 416
    .line 417
    .line 418
    iput-object v2, v3, Lshl;->d:Ljava/lang/Object;

    .line 419
    .line 420
    const/16 v2, 0xa

    .line 421
    .line 422
    iput v2, v3, Lshl;->c:I

    .line 423
    .line 424
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 425
    .line 426
    .line 427
    move-result-object v2

    .line 428
    check-cast v2, Lshl;

    .line 429
    .line 430
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 431
    .line 432
    .line 433
    goto/16 :goto_2

    .line 434
    .line 435
    :sswitch_5
    const-string v3, "TestProcessor"

    .line 436
    .line 437
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 438
    .line 439
    .line 440
    move-result v4

    .line 441
    if-eqz v4, :cond_8

    .line 442
    .line 443
    invoke-virtual {v1}, Laawz;->O()V

    .line 444
    .line 445
    .line 446
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 447
    .line 448
    check-cast v2, Lshl;

    .line 449
    .line 450
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    iget v4, v2, Lshl;->b:I

    .line 454
    .line 455
    or-int/lit8 v4, v4, 0x1

    .line 456
    .line 457
    iput v4, v2, Lshl;->b:I

    .line 458
    .line 459
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 460
    .line 461
    sget-object v2, Lsji;->a:Lsji;

    .line 462
    .line 463
    iget v2, v2, Lsji;->y:I

    .line 464
    .line 465
    add-int/lit8 v2, v2, -0x1

    .line 466
    .line 467
    invoke-virtual {v1}, Laawz;->O()V

    .line 468
    .line 469
    .line 470
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 471
    .line 472
    check-cast v3, Lshl;

    .line 473
    .line 474
    iget v4, v3, Lshl;->b:I

    .line 475
    .line 476
    or-int/lit8 v4, v4, 0x2

    .line 477
    .line 478
    iput v4, v3, Lshl;->b:I

    .line 479
    .line 480
    iput v2, v3, Lshl;->f:I

    .line 481
    .line 482
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 483
    .line 484
    .line 485
    move-result-object v2

    .line 486
    check-cast v2, Lshl;

    .line 487
    .line 488
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 489
    .line 490
    .line 491
    goto/16 :goto_2

    .line 492
    .line 493
    :sswitch_6
    const-string v3, "TypoStatsProcessor"

    .line 494
    .line 495
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 496
    .line 497
    .line 498
    move-result v4

    .line 499
    if-eqz v4, :cond_8

    .line 500
    .line 501
    invoke-virtual {v1}, Laawz;->O()V

    .line 502
    .line 503
    .line 504
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 505
    .line 506
    check-cast v2, Lshl;

    .line 507
    .line 508
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 509
    .line 510
    .line 511
    iget v4, v2, Lshl;->b:I

    .line 512
    .line 513
    or-int/lit8 v4, v4, 0x1

    .line 514
    .line 515
    iput v4, v2, Lshl;->b:I

    .line 516
    .line 517
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 518
    .line 519
    sget-object v2, Lsji;->c:Lsji;

    .line 520
    .line 521
    iget v2, v2, Lsji;->y:I

    .line 522
    .line 523
    add-int/lit8 v2, v2, -0x1

    .line 524
    .line 525
    invoke-virtual {v1}, Laawz;->O()V

    .line 526
    .line 527
    .line 528
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 529
    .line 530
    check-cast v3, Lshl;

    .line 531
    .line 532
    iget v4, v3, Lshl;->b:I

    .line 533
    .line 534
    or-int/lit8 v4, v4, 0x2

    .line 535
    .line 536
    iput v4, v3, Lshl;->b:I

    .line 537
    .line 538
    iput v2, v3, Lshl;->f:I

    .line 539
    .line 540
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 541
    .line 542
    .line 543
    move-result-object v2

    .line 544
    check-cast v2, Lshl;

    .line 545
    .line 546
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 547
    .line 548
    .line 549
    goto/16 :goto_2

    .line 550
    .line 551
    :sswitch_7
    const-string v3, "KcThresholdProcessor"

    .line 552
    .line 553
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 554
    .line 555
    .line 556
    move-result v4

    .line 557
    if-eqz v4, :cond_8

    .line 558
    .line 559
    invoke-virtual {v1}, Laawz;->O()V

    .line 560
    .line 561
    .line 562
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 563
    .line 564
    check-cast v2, Lshl;

    .line 565
    .line 566
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 567
    .line 568
    .line 569
    iget v4, v2, Lshl;->b:I

    .line 570
    .line 571
    or-int/lit8 v4, v4, 0x1

    .line 572
    .line 573
    iput v4, v2, Lshl;->b:I

    .line 574
    .line 575
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 576
    .line 577
    sget-object v2, Lsji;->d:Lsji;

    .line 578
    .line 579
    iget v2, v2, Lsji;->y:I

    .line 580
    .line 581
    add-int/lit8 v2, v2, -0x1

    .line 582
    .line 583
    invoke-virtual {v1}, Laawz;->O()V

    .line 584
    .line 585
    .line 586
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 587
    .line 588
    check-cast v3, Lshl;

    .line 589
    .line 590
    iget v4, v3, Lshl;->b:I

    .line 591
    .line 592
    or-int/lit8 v4, v4, 0x2

    .line 593
    .line 594
    iput v4, v3, Lshl;->b:I

    .line 595
    .line 596
    iput v2, v3, Lshl;->f:I

    .line 597
    .line 598
    iget-object v2, p1, Lshm;->c:Lsho;

    .line 599
    .line 600
    if-nez v2, :cond_4

    .line 601
    .line 602
    sget-object v2, Lsho;->a:Lsho;

    .line 603
    .line 604
    :cond_4
    invoke-virtual {v1}, Laawz;->O()V

    .line 605
    .line 606
    .line 607
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 608
    .line 609
    check-cast v3, Lshl;

    .line 610
    .line 611
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 612
    .line 613
    .line 614
    iput-object v2, v3, Lshl;->d:Ljava/lang/Object;

    .line 615
    .line 616
    const/4 v2, 0x5

    .line 617
    iput v2, v3, Lshl;->c:I

    .line 618
    .line 619
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 620
    .line 621
    .line 622
    move-result-object v2

    .line 623
    check-cast v2, Lshl;

    .line 624
    .line 625
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 626
    .line 627
    .line 628
    goto/16 :goto_2

    .line 629
    .line 630
    :sswitch_8
    const-string v3, "LocalExpProcessor"

    .line 631
    .line 632
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 633
    .line 634
    .line 635
    move-result v4

    .line 636
    if-eqz v4, :cond_8

    .line 637
    .line 638
    invoke-virtual {v1}, Laawz;->O()V

    .line 639
    .line 640
    .line 641
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 642
    .line 643
    check-cast v2, Lshl;

    .line 644
    .line 645
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 646
    .line 647
    .line 648
    iget v4, v2, Lshl;->b:I

    .line 649
    .line 650
    or-int/lit8 v4, v4, 0x1

    .line 651
    .line 652
    iput v4, v2, Lshl;->b:I

    .line 653
    .line 654
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 655
    .line 656
    sget-object v2, Lsji;->r:Lsji;

    .line 657
    .line 658
    iget v2, v2, Lsji;->y:I

    .line 659
    .line 660
    add-int/lit8 v2, v2, -0x1

    .line 661
    .line 662
    invoke-virtual {v1}, Laawz;->O()V

    .line 663
    .line 664
    .line 665
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 666
    .line 667
    check-cast v3, Lshl;

    .line 668
    .line 669
    iget v4, v3, Lshl;->b:I

    .line 670
    .line 671
    or-int/lit8 v4, v4, 0x2

    .line 672
    .line 673
    iput v4, v3, Lshl;->b:I

    .line 674
    .line 675
    iput v2, v3, Lshl;->f:I

    .line 676
    .line 677
    iget-object v2, p1, Lshm;->h:Lshq;

    .line 678
    .line 679
    if-nez v2, :cond_5

    .line 680
    .line 681
    sget-object v2, Lshq;->a:Lshq;

    .line 682
    .line 683
    :cond_5
    invoke-virtual {v1}, Laawz;->O()V

    .line 684
    .line 685
    .line 686
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 687
    .line 688
    check-cast v3, Lshl;

    .line 689
    .line 690
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 691
    .line 692
    .line 693
    iput-object v2, v3, Lshl;->d:Ljava/lang/Object;

    .line 694
    .line 695
    const/16 v2, 0xc

    .line 696
    .line 697
    iput v2, v3, Lshl;->c:I

    .line 698
    .line 699
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 700
    .line 701
    .line 702
    move-result-object v2

    .line 703
    check-cast v2, Lshl;

    .line 704
    .line 705
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 706
    .line 707
    .line 708
    goto/16 :goto_2

    .line 709
    .line 710
    :sswitch_9
    const-string v3, "ACTThresholdProcessor"

    .line 711
    .line 712
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 713
    .line 714
    .line 715
    move-result v5

    .line 716
    if-eqz v5, :cond_8

    .line 717
    .line 718
    invoke-virtual {v1}, Laawz;->O()V

    .line 719
    .line 720
    .line 721
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 722
    .line 723
    check-cast v2, Lshl;

    .line 724
    .line 725
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 726
    .line 727
    .line 728
    iget v5, v2, Lshl;->b:I

    .line 729
    .line 730
    or-int/lit8 v5, v5, 0x1

    .line 731
    .line 732
    iput v5, v2, Lshl;->b:I

    .line 733
    .line 734
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 735
    .line 736
    sget-object v2, Lsji;->g:Lsji;

    .line 737
    .line 738
    iget v2, v2, Lsji;->y:I

    .line 739
    .line 740
    add-int/lit8 v2, v2, -0x1

    .line 741
    .line 742
    invoke-virtual {v1}, Laawz;->O()V

    .line 743
    .line 744
    .line 745
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 746
    .line 747
    check-cast v3, Lshl;

    .line 748
    .line 749
    iget v5, v3, Lshl;->b:I

    .line 750
    .line 751
    or-int/lit8 v5, v5, 0x2

    .line 752
    .line 753
    iput v5, v3, Lshl;->b:I

    .line 754
    .line 755
    iput v2, v3, Lshl;->f:I

    .line 756
    .line 757
    iget-object v2, p1, Lshm;->e:Lqsn;

    .line 758
    .line 759
    if-nez v2, :cond_6

    .line 760
    .line 761
    sget-object v2, Lqsn;->a:Lqsn;

    .line 762
    .line 763
    :cond_6
    invoke-virtual {v1}, Laawz;->O()V

    .line 764
    .line 765
    .line 766
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 767
    .line 768
    check-cast v3, Lshl;

    .line 769
    .line 770
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 771
    .line 772
    .line 773
    iput-object v2, v3, Lshl;->d:Ljava/lang/Object;

    .line 774
    .line 775
    iput v4, v3, Lshl;->c:I

    .line 776
    .line 777
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 778
    .line 779
    .line 780
    move-result-object v2

    .line 781
    check-cast v2, Lshl;

    .line 782
    .line 783
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 784
    .line 785
    .line 786
    goto :goto_2

    .line 787
    :sswitch_a
    const-string v3, "SpatialStatsProcessor"

    .line 788
    .line 789
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 790
    .line 791
    .line 792
    move-result v4

    .line 793
    if-eqz v4, :cond_8

    .line 794
    .line 795
    invoke-virtual {v1}, Laawz;->O()V

    .line 796
    .line 797
    .line 798
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 799
    .line 800
    check-cast v2, Lshl;

    .line 801
    .line 802
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 803
    .line 804
    .line 805
    iget v4, v2, Lshl;->b:I

    .line 806
    .line 807
    or-int/lit8 v4, v4, 0x1

    .line 808
    .line 809
    iput v4, v2, Lshl;->b:I

    .line 810
    .line 811
    iput-object v3, v2, Lshl;->e:Ljava/lang/String;

    .line 812
    .line 813
    sget-object v2, Lsji;->b:Lsji;

    .line 814
    .line 815
    iget v2, v2, Lsji;->y:I

    .line 816
    .line 817
    add-int/lit8 v2, v2, -0x1

    .line 818
    .line 819
    invoke-virtual {v1}, Laawz;->O()V

    .line 820
    .line 821
    .line 822
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 823
    .line 824
    check-cast v3, Lshl;

    .line 825
    .line 826
    iget v4, v3, Lshl;->b:I

    .line 827
    .line 828
    or-int/lit8 v4, v4, 0x2

    .line 829
    .line 830
    iput v4, v3, Lshl;->b:I

    .line 831
    .line 832
    iput v2, v3, Lshl;->f:I

    .line 833
    .line 834
    iget-object v2, p1, Lshm;->d:Lsht;

    .line 835
    .line 836
    if-nez v2, :cond_7

    .line 837
    .line 838
    sget-object v2, Lsht;->a:Lsht;

    .line 839
    .line 840
    :cond_7
    invoke-virtual {v1}, Laawz;->O()V

    .line 841
    .line 842
    .line 843
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 844
    .line 845
    check-cast v3, Lshl;

    .line 846
    .line 847
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 848
    .line 849
    .line 850
    iput-object v2, v3, Lshl;->d:Ljava/lang/Object;

    .line 851
    .line 852
    const/4 v2, 0x6

    .line 853
    iput v2, v3, Lshl;->c:I

    .line 854
    .line 855
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 856
    .line 857
    .line 858
    move-result-object v2

    .line 859
    check-cast v2, Lshl;

    .line 860
    .line 861
    invoke-virtual {v0, v2}, Laawz;->aM(Lshl;)V

    .line 862
    .line 863
    .line 864
    goto :goto_2

    .line 865
    :cond_8
    :goto_1
    sget-object v3, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 866
    .line 867
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 868
    .line 869
    .line 870
    move-result-object v3

    .line 871
    check-cast v3, Lxhd;

    .line 872
    .line 873
    const/16 v4, 0x30d

    .line 874
    .line 875
    const-string v5, "InputActionsUserFeatureProcessor.java"

    .line 876
    .line 877
    const-string v6, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 878
    .line 879
    const-string v7, "convertV1ToV2"

    .line 880
    .line 881
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 882
    .line 883
    .line 884
    move-result-object v3

    .line 885
    check-cast v3, Lxhd;

    .line 886
    .line 887
    const-string v4, "Unsupported processor: %s"

    .line 888
    .line 889
    invoke-interface {v3, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 890
    .line 891
    .line 892
    :goto_2
    goto/16 :goto_0

    .line 893
    .line 894
    :cond_9
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 895
    .line 896
    .line 897
    move-result-object p0

    .line 898
    check-cast p0, Lshn;

    .line 899
    .line 900
    return-object p0

    .line 901
    :sswitch_data_0
    .sparse-switch
        -0x7a07f349 -> :sswitch_a
        -0x61406f87 -> :sswitch_9
        -0x56c06220 -> :sswitch_8
        -0x4a0c5801 -> :sswitch_7
        -0x167c84c9 -> :sswitch_6
        0x16495c00 -> :sswitch_5
        0x318734cf -> :sswitch_4
        0x4390d2a0 -> :sswitch_3
        0x5ac90ea5 -> :sswitch_2
        0x6902476d -> :sswitch_1
        0x73f953ae -> :sswitch_0
    .end sparse-switch
.end method

.method public static d(Landroid/content/Context;Lsjq;)Lsjq;
    .locals 9

    .line 1
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e(Lsjq;)Lsjq;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p0, :cond_6

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    const/4 v1, 0x0

    .line 9
    move v2, v1

    .line 10
    move v3, v2

    .line 11
    move-object v1, v0

    .line 12
    :goto_0
    iget-object v4, p1, Lsjq;->b:Laaxu;

    .line 13
    .line 14
    invoke-interface {v4}, Laaxu;->size()I

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    if-ge v2, v4, :cond_5

    .line 19
    .line 20
    iget-object v4, p1, Lsjq;->b:Laaxu;

    .line 21
    .line 22
    invoke-interface {v4, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    check-cast v4, Lsjp;

    .line 27
    .line 28
    iget v5, v4, Lsjp;->d:I

    .line 29
    .line 30
    invoke-static {v5}, Lnrp;->N(I)I

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    if-eqz v5, :cond_4

    .line 35
    .line 36
    const/16 v6, 0xc

    .line 37
    .line 38
    if-ne v5, v6, :cond_4

    .line 39
    .line 40
    iget-boolean v5, v4, Lsjp;->f:Z

    .line 41
    .line 42
    if-nez v5, :cond_4

    .line 43
    .line 44
    iget v5, v4, Lsjp;->b:I

    .line 45
    .line 46
    const/16 v6, 0x11

    .line 47
    .line 48
    if-ne v5, v6, :cond_0

    .line 49
    .line 50
    iget-object v5, v4, Lsjp;->c:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v5, Lshr;

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_0
    sget-object v5, Lshr;->a:Lshr;

    .line 56
    .line 57
    :goto_1
    iget-object v5, v5, Lshr;->c:Laawg;

    .line 58
    .line 59
    invoke-virtual {v5}, Laawg;->y()Z

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    if-eqz v5, :cond_4

    .line 64
    .line 65
    if-nez v3, :cond_1

    .line 66
    .line 67
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->p(Landroid/content/Context;)Laawg;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    :cond_1
    const/4 v3, 0x1

    .line 72
    if-eqz v1, :cond_4

    .line 73
    .line 74
    if-nez v0, :cond_2

    .line 75
    .line 76
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    :cond_2
    iget v5, v4, Lsjp;->b:I

    .line 81
    .line 82
    if-ne v5, v6, :cond_3

    .line 83
    .line 84
    iget-object v5, v4, Lsjp;->c:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast v5, Lshr;

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_3
    sget-object v5, Lshr;->a:Lshr;

    .line 90
    .line 91
    :goto_2
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 92
    .line 93
    .line 94
    move-result-object v5

    .line 95
    invoke-virtual {v5}, Laawz;->O()V

    .line 96
    .line 97
    .line 98
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 99
    .line 100
    check-cast v7, Lshr;

    .line 101
    .line 102
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    iget v8, v7, Lshr;->b:I

    .line 106
    .line 107
    or-int/lit8 v8, v8, 0x8

    .line 108
    .line 109
    iput v8, v7, Lshr;->b:I

    .line 110
    .line 111
    iput-object v1, v7, Lshr;->c:Laawg;

    .line 112
    .line 113
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 114
    .line 115
    .line 116
    move-result-object v5

    .line 117
    check-cast v5, Lshr;

    .line 118
    .line 119
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 120
    .line 121
    .line 122
    move-result-object v4

    .line 123
    invoke-virtual {v4}, Laawz;->O()V

    .line 124
    .line 125
    .line 126
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 127
    .line 128
    check-cast v7, Lsjp;

    .line 129
    .line 130
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    iput-object v5, v7, Lsjp;->c:Ljava/lang/Object;

    .line 134
    .line 135
    iput v6, v7, Lsjp;->b:I

    .line 136
    .line 137
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 138
    .line 139
    .line 140
    move-result-object v4

    .line 141
    check-cast v4, Lsjp;

    .line 142
    .line 143
    invoke-virtual {v0, v2, v4}, Laawz;->aS(ILsjp;)V

    .line 144
    .line 145
    .line 146
    :cond_4
    add-int/lit8 v2, v2, 0x1

    .line 147
    .line 148
    goto/16 :goto_0

    .line 149
    .line 150
    :cond_5
    if-eqz v0, :cond_6

    .line 151
    .line 152
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    move-object p1, p0

    .line 157
    check-cast p1, Lsjq;

    .line 158
    .line 159
    :cond_6
    return-object p1
.end method

.method public static e(Lsjq;)Lsjq;
    .locals 9

    .line 1
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lsjq;->b:Laaxu;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_5

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lsjp;

    .line 23
    .line 24
    iget v2, v1, Lsjp;->d:I

    .line 25
    .line 26
    invoke-static {v2}, Lnrp;->N(I)I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const/4 v3, 0x1

    .line 31
    if-nez v2, :cond_0

    .line 32
    .line 33
    move v2, v3

    .line 34
    :cond_0
    const/4 v4, 0x2

    .line 35
    if-eq v2, v4, :cond_4

    .line 36
    .line 37
    iget-object v2, v1, Lsjp;->g:Laaxu;

    .line 38
    .line 39
    invoke-interface {v2}, Laaxu;->size()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-nez v2, :cond_1

    .line 44
    .line 45
    const-string v2, ""

    .line 46
    .line 47
    invoke-static {v2}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    iget-object v2, v1, Lsjp;->g:Laaxu;

    .line 53
    .line 54
    :goto_1
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    if-eqz v4, :cond_4

    .line 63
    .line 64
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    check-cast v4, Ljava/lang/String;

    .line 69
    .line 70
    iget v5, v1, Lsjp;->d:I

    .line 71
    .line 72
    invoke-static {v5}, Lnrp;->N(I)I

    .line 73
    .line 74
    .line 75
    move-result v5

    .line 76
    if-nez v5, :cond_2

    .line 77
    .line 78
    move v5, v3

    .line 79
    :cond_2
    new-instance v6, Ljava/lang/StringBuilder;

    .line 80
    .line 81
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 82
    .line 83
    .line 84
    invoke-static {v5}, Lnrp;->M(I)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    const/16 v5, 0x3a

    .line 92
    .line 93
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v5

    .line 103
    invoke-interface {v0, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    check-cast v6, Lsjp;

    .line 108
    .line 109
    if-nez v6, :cond_3

    .line 110
    .line 111
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 112
    .line 113
    .line 114
    move-result-object v6

    .line 115
    invoke-virtual {v6}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v7, Lsjp;

    .line 121
    .line 122
    sget-object v8, Laayr;->a:Laayr;

    .line 123
    .line 124
    iput-object v8, v7, Lsjp;->g:Laaxu;

    .line 125
    .line 126
    invoke-virtual {v6, v4}, Laawz;->aR(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 130
    .line 131
    .line 132
    move-result-object v4

    .line 133
    check-cast v4, Lsjp;

    .line 134
    .line 135
    invoke-interface {v0, v5, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    goto :goto_3

    .line 139
    :cond_3
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 140
    .line 141
    .line 142
    move-result-object v6

    .line 143
    invoke-virtual {v6, v1}, Laawz;->T(Laaxe;)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v6}, Laawz;->O()V

    .line 147
    .line 148
    .line 149
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 150
    .line 151
    check-cast v7, Lsjp;

    .line 152
    .line 153
    sget-object v8, Laayr;->a:Laayr;

    .line 154
    .line 155
    iput-object v8, v7, Lsjp;->g:Laaxu;

    .line 156
    .line 157
    invoke-virtual {v6, v4}, Laawz;->aR(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 161
    .line 162
    .line 163
    move-result-object v4

    .line 164
    check-cast v4, Lsjp;

    .line 165
    .line 166
    invoke-interface {v0, v5, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    :goto_3
    goto :goto_2

    .line 170
    :cond_4
    goto/16 :goto_0

    .line 171
    .line 172
    :cond_5
    sget-object p0, Lsjq;->a:Lsjq;

    .line 173
    .line 174
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 187
    .line 188
    .line 189
    move-result v1

    .line 190
    if-eqz v1, :cond_7

    .line 191
    .line 192
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    check-cast v1, Lsjp;

    .line 197
    .line 198
    iget-boolean v2, v1, Lsjp;->f:Z

    .line 199
    .line 200
    if-nez v2, :cond_6

    .line 201
    .line 202
    invoke-virtual {p0}, Laawz;->O()V

    .line 203
    .line 204
    .line 205
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 206
    .line 207
    check-cast v2, Lsjq;

    .line 208
    .line 209
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    invoke-virtual {v2}, Lsjq;->b()V

    .line 213
    .line 214
    .line 215
    iget-object v2, v2, Lsjq;->b:Laaxu;

    .line 216
    .line 217
    invoke-interface {v2, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 218
    .line 219
    .line 220
    :cond_6
    goto :goto_4

    .line 221
    :cond_7
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    check-cast p0, Lsjq;

    .line 226
    .line 227
    return-object p0
.end method

.method public static j(Lqhw;Landroid/content/Context;Ljava/util/List;[B)V
    .locals 11

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xcc

    .line 10
    .line 11
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 12
    .line 13
    const-string v3, "addToMetricsManager"

    .line 14
    .line 15
    const-string v9, "InputActionsUserFeatureProcessor.java"

    .line 16
    .line 17
    invoke-interface {v0, v2, v3, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "addToMetricsManager: %s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    :try_start_0
    new-instance v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 29
    .line 30
    invoke-direct {v0, p1, p2, p3}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;-><init>(Landroid/content/Context;Ljava/util/List;[B)V

    .line 31
    .line 32
    .line 33
    invoke-interface {p0, v0}, Lqhw;->a(Lqhv;)Lqhw;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :catch_0
    move-exception v0

    .line 38
    move-object p0, v0

    .line 39
    move-object v10, p0

    .line 40
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    const-string v7, "addToMetricsManager"

    .line 47
    .line 48
    const/16 v8, 0xd1

    .line 49
    .line 50
    const-string v5, "Failed to create InputActionsUserFeatureProcessor"

    .line 51
    .line 52
    const-string v6, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 53
    .line 54
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    :goto_0
    return-void
.end method

.method public static k(Lqhw;Landroid/content/Context;Lshn;Ljava/util/List;Lshi;)V
    .locals 7

    .line 1
    const-string v5, "InputActionsUserFeatureProcessor.java"

    .line 2
    .line 3
    if-nez p4, :cond_0

    .line 4
    .line 5
    :try_start_0
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const-string p1, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 14
    .line 15
    const-string p2, "addToMetricsManager"

    .line 16
    .line 17
    const/16 p3, 0xf9

    .line 18
    .line 19
    invoke-interface {p0, p1, p2, p3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const-string p1, "Can\'t find feature id helper."

    .line 26
    .line 27
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    new-instance v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 32
    .line 33
    invoke-direct {v0, p1, p2, p3, p4}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;-><init>(Landroid/content/Context;Lshn;Ljava/util/List;Lshi;)V

    .line 34
    .line 35
    .line 36
    invoke-interface {p0, v0}, Lqhw;->a(Lqhv;)Lqhw;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :catch_0
    move-exception v0

    .line 41
    move-object p0, v0

    .line 42
    move-object v6, p0

    .line 43
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 44
    .line 45
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    const-string v3, "addToMetricsManager"

    .line 50
    .line 51
    const/16 v4, 0x100

    .line 52
    .line 53
    const-string v1, "Failed to create InputActionsUserFeatureProcessor"

    .line 54
    .line 55
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 56
    .line 57
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 58
    .line 59
    .line 60
    :goto_0
    return-void
.end method

.method public static l(Lqhw;)V
    .locals 5

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x10a

    .line 10
    .line 11
    const-string v2, "InputActionsUserFeatureProcessor.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 14
    .line 15
    const-string v4, "removeFromMetricsManager"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-class v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 27
    .line 28
    invoke-interface {p0, v0}, Lqhw;->c(Ljava/lang/Class;)Lqhw;

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public static n(Ljava/lang/String;Ljava/lang/String;)V
    .locals 7

    .line 1
    :try_start_0
    invoke-virtual {p0}, Ljava/lang/String;->getBytes()[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p1}, Ljava/lang/String;->getBytes()[B

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-static {p0, p1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeUpdateModel([B[B)V
    :try_end_0
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :catch_0
    move-exception v0

    .line 14
    move-object p0, v0

    .line 15
    move-object v6, p0

    .line 16
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    const/16 v4, 0x129

    .line 23
    .line 24
    const-string v5, "InputActionsUserFeatureProcessor.java"

    .line 25
    .line 26
    const-string v1, "Failed to update native model: native library not loaded."

    .line 27
    .line 28
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 29
    .line 30
    const-string v3, "updateModel"

    .line 31
    .line 32
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 33
    .line 34
    .line 35
    :goto_0
    return-void
.end method

.method private static native nativeInitializeFromProcessorsConfig([B)V
.end method

.method public static native nativeProcessRequest([B)V
.end method

.method private static native nativeRegisterProcessor(J[B)Z
.end method

.method private static native nativeUnregisterProcessors()V
.end method

.method public static native nativeUpdateKeyboardLayout([B)V
.end method

.method private static native nativeUpdateModel([B[B)V
.end method

.method public static native nativeUpdateSession([B)V
.end method

.method public static native nativeUpdateUnifiedParams([B)V
.end method

.method private final o(Lshl;I)Lshl;
    .locals 7

    .line 1
    sget-object v0, Lsji;->u:Lsji;

    .line 2
    .line 3
    iget v0, v0, Lsji;->y:I

    .line 4
    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    if-ne p2, v0, :cond_3

    .line 8
    .line 9
    sget-object p2, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lxhd;

    .line 16
    .line 17
    const/16 v1, 0x292

    .line 18
    .line 19
    const-string v2, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 20
    .line 21
    const-string v3, "maybeLoadMuseStatsModelData"

    .line 22
    .line 23
    const-string v4, "InputActionsUserFeatureProcessor.java"

    .line 24
    .line 25
    invoke-interface {v0, v2, v3, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v1, "MuseStatsProcessor found"

    .line 32
    .line 33
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget v0, p1, Lshl;->c:I

    .line 37
    .line 38
    const/16 v1, 0xd

    .line 39
    .line 40
    if-ne v0, v1, :cond_0

    .line 41
    .line 42
    iget-object v0, p1, Lshl;->d:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast v0, Lshr;

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    sget-object v0, Lshr;->a:Lshr;

    .line 48
    .line 49
    :goto_0
    iget-object v0, v0, Lshr;->c:Laawg;

    .line 50
    .line 51
    invoke-virtual {v0}, Laawg;->y()Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-eqz v0, :cond_3

    .line 56
    .line 57
    iget v0, p1, Lshl;->c:I

    .line 58
    .line 59
    if-ne v0, v1, :cond_1

    .line 60
    .line 61
    iget-object v0, p1, Lshl;->d:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast v0, Lshr;

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_1
    sget-object v0, Lshr;->a:Lshr;

    .line 67
    .line 68
    :goto_1
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    check-cast v5, Lxhd;

    .line 77
    .line 78
    const/16 v6, 0x298

    .line 79
    .line 80
    invoke-interface {v5, v2, v3, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    check-cast v5, Lxhd;

    .line 85
    .line 86
    const-string v6, "Loading model data for MuseStatsProcessor"

    .line 87
    .line 88
    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l:Landroid/content/Context;

    .line 92
    .line 93
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->p(Landroid/content/Context;)Laawg;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    if-eqz p0, :cond_2

    .line 98
    .line 99
    invoke-virtual {v0}, Laawz;->O()V

    .line 100
    .line 101
    .line 102
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 103
    .line 104
    check-cast v5, Lshr;

    .line 105
    .line 106
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    iget v6, v5, Lshr;->b:I

    .line 110
    .line 111
    or-int/lit8 v6, v6, 0x8

    .line 112
    .line 113
    iput v6, v5, Lshr;->b:I

    .line 114
    .line 115
    iput-object p0, v5, Lshr;->c:Laawg;

    .line 116
    .line 117
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    check-cast p0, Lxhd;

    .line 122
    .line 123
    const/16 p2, 0x29c

    .line 124
    .line 125
    invoke-interface {p0, v2, v3, p2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    check-cast p0, Lxhd;

    .line 130
    .line 131
    const-string p2, "model data is not null"

    .line 132
    .line 133
    invoke-interface {p0, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    :cond_2
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    check-cast p1, Lshr;

    .line 145
    .line 146
    invoke-virtual {p0}, Laawz;->O()V

    .line 147
    .line 148
    .line 149
    iget-object p2, p0, Laawz;->b:Laaxe;

    .line 150
    .line 151
    check-cast p2, Lshl;

    .line 152
    .line 153
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    iput-object p1, p2, Lshl;->d:Ljava/lang/Object;

    .line 157
    .line 158
    iput v1, p2, Lshl;->c:I

    .line 159
    .line 160
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    move-object p1, p0

    .line 165
    check-cast p1, Lshl;

    .line 166
    .line 167
    :cond_3
    return-object p1
.end method

.method private static p(Landroid/content/Context;)Laawg;
    .locals 9

    .line 1
    const-string v2, "postags-en.smfb"

    .line 2
    .line 3
    const/4 v8, 0x0

    .line 4
    if-eqz p0, :cond_2

    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0, v2}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    .line 11
    .line 12
    .line 13
    move-result-object p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    :try_start_1
    invoke-static {p0}, Laawg;->C(Ljava/io/InputStream;)Laawg;

    .line 15
    .line 16
    .line 17
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    :try_start_2
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 21
    .line 22
    .line 23
    :cond_0
    move-object v8, v0

    .line 24
    goto :goto_1

    .line 25
    :catchall_0
    move-exception v0

    .line 26
    move-object v1, v0

    .line 27
    if-eqz p0, :cond_1

    .line 28
    .line 29
    :try_start_3
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :catchall_1
    move-exception v0

    .line 34
    move-object p0, v0

    .line 35
    :try_start_4
    invoke-virtual {v1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    :goto_0
    throw v1
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 39
    :catch_0
    move-exception v0

    .line 40
    move-object p0, v0

    .line 41
    move-object v7, p0

    .line 42
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 43
    .line 44
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    const/16 v5, 0x415

    .line 49
    .line 50
    const-string v6, "InputActionsUserFeatureProcessor.java"

    .line 51
    .line 52
    const-string v1, "Failed to load asset %s"

    .line 53
    .line 54
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 55
    .line 56
    const-string v4, "loadAsset"

    .line 57
    .line 58
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    :cond_2
    :goto_1
    return-object v8
.end method


# virtual methods
.method public final a()V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lobw;->b:Lobw;

    .line 4
    .line 5
    invoke-virtual {v1, v0}, Lobw;->a(Lobz;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->p:Lsjq;

    .line 9
    .line 10
    const-string v2, "Can\'t find native delegate."

    .line 11
    .line 12
    const-string v3, "onAttached"

    .line 13
    .line 14
    const-string v4, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 15
    .line 16
    const-string v5, "InputActionsUserFeatureProcessor.java"

    .line 17
    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    iget-object v6, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    .line 21
    .line 22
    if-eqz v6, :cond_0

    .line 23
    .line 24
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l:Landroid/content/Context;

    .line 25
    .line 26
    invoke-static {v2, v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->d(Landroid/content/Context;Lsjq;)Lsjq;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-virtual {v1}, Laavp;->j()[B

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeInitializeFromProcessorsConfig([B)V

    .line 35
    .line 36
    .line 37
    goto/16 :goto_c

    .line 38
    .line 39
    :cond_0
    sget-object v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    check-cast v1, Lxhd;

    .line 46
    .line 47
    const/16 v6, 0x227

    .line 48
    .line 49
    invoke-interface {v1, v4, v3, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    check-cast v1, Lxhd;

    .line 54
    .line 55
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    goto/16 :goto_c

    .line 59
    .line 60
    :cond_1
    iget-boolean v1, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->k:Z

    .line 61
    .line 62
    const-string v6, "Failed to register processor: %s"

    .line 63
    .line 64
    if-eqz v1, :cond_13

    .line 65
    .line 66
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->o:Lshn;

    .line 67
    .line 68
    if-nez v1, :cond_2

    .line 69
    .line 70
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lxhd;

    .line 77
    .line 78
    const/16 v1, 0x22b

    .line 79
    .line 80
    invoke-interface {v0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    check-cast v0, Lxhd;

    .line 85
    .line 86
    const-string v1, "Can\'t find inputActionsProcessorParamsV2"

    .line 87
    .line 88
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    return-void

    .line 92
    :cond_2
    iget-object v7, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->j:Lshi;

    .line 93
    .line 94
    if-nez v7, :cond_3

    .line 95
    .line 96
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Lxhd;

    .line 103
    .line 104
    const/16 v1, 0x22f

    .line 105
    .line 106
    invoke-interface {v0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lxhd;

    .line 111
    .line 112
    const-string v1, "Can\'t find featureIdHelper."

    .line 113
    .line 114
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    return-void

    .line 118
    :cond_3
    new-instance v8, Ljava/util/HashMap;

    .line 119
    .line 120
    invoke-direct {v8}, Ljava/util/HashMap;-><init>()V

    .line 121
    .line 122
    .line 123
    iget-object v9, v1, Lshn;->b:Laaxu;

    .line 124
    .line 125
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    :goto_0
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 130
    .line 131
    .line 132
    move-result v10

    .line 133
    if-eqz v10, :cond_6

    .line 134
    .line 135
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v10

    .line 139
    check-cast v10, Lshl;

    .line 140
    .line 141
    iget-object v11, v10, Lshl;->e:Ljava/lang/String;

    .line 142
    .line 143
    iget v10, v10, Lshl;->h:I

    .line 144
    .line 145
    invoke-interface {v8, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v12

    .line 149
    check-cast v12, Ljava/lang/Integer;

    .line 150
    .line 151
    if-eqz v12, :cond_4

    .line 152
    .line 153
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 154
    .line 155
    .line 156
    move-result v12

    .line 157
    if-le v10, v12, :cond_5

    .line 158
    .line 159
    :cond_4
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 160
    .line 161
    .line 162
    move-result-object v10

    .line 163
    invoke-interface {v8, v11, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    :cond_5
    goto :goto_0

    .line 167
    :cond_6
    iget-object v9, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m:Ljava/util/List;

    .line 168
    .line 169
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 170
    .line 171
    .line 172
    move-result-object v9

    .line 173
    :goto_1
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 174
    .line 175
    .line 176
    move-result v10

    .line 177
    if-eqz v10, :cond_16

    .line 178
    .line 179
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object v10

    .line 183
    check-cast v10, Ljava/lang/String;

    .line 184
    .line 185
    invoke-virtual {v10}, Ljava/lang/String;->hashCode()I

    .line 186
    .line 187
    .line 188
    move-result v11

    .line 189
    const/4 v12, -0x1

    .line 190
    sparse-switch v11, :sswitch_data_0

    .line 191
    .line 192
    .line 193
    goto/16 :goto_3

    .line 194
    .line 195
    :sswitch_0
    const-string v11, "TopicsProcessor"

    .line 196
    .line 197
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    move-result v11

    .line 201
    if-eqz v11, :cond_7

    .line 202
    .line 203
    sget-object v11, Lsji;->j:Lsji;

    .line 204
    .line 205
    goto/16 :goto_2

    .line 206
    .line 207
    :sswitch_1
    const-string v11, "MuseStatsProcessor"

    .line 208
    .line 209
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 210
    .line 211
    .line 212
    move-result v11

    .line 213
    if-eqz v11, :cond_7

    .line 214
    .line 215
    sget-object v11, Lsji;->u:Lsji;

    .line 216
    .line 217
    goto :goto_2

    .line 218
    :sswitch_2
    const-string v11, "GestureRevertProcessor"

    .line 219
    .line 220
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 221
    .line 222
    .line 223
    move-result v11

    .line 224
    if-eqz v11, :cond_7

    .line 225
    .line 226
    sget-object v11, Lsji;->e:Lsji;

    .line 227
    .line 228
    goto :goto_2

    .line 229
    :sswitch_3
    const-string v11, "AutoCorrectionStatsProcessor"

    .line 230
    .line 231
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 232
    .line 233
    .line 234
    move-result v11

    .line 235
    if-eqz v11, :cond_7

    .line 236
    .line 237
    sget-object v11, Lsji;->f:Lsji;

    .line 238
    .line 239
    goto :goto_2

    .line 240
    :sswitch_4
    const-string v11, "PatternsProcessor"

    .line 241
    .line 242
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 243
    .line 244
    .line 245
    move-result v11

    .line 246
    if-eqz v11, :cond_7

    .line 247
    .line 248
    sget-object v11, Lsji;->k:Lsji;

    .line 249
    .line 250
    goto :goto_2

    .line 251
    :sswitch_5
    const-string v11, "TestProcessor"

    .line 252
    .line 253
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 254
    .line 255
    .line 256
    move-result v11

    .line 257
    if-eqz v11, :cond_7

    .line 258
    .line 259
    sget-object v11, Lsji;->a:Lsji;

    .line 260
    .line 261
    goto :goto_2

    .line 262
    :sswitch_6
    const-string v11, "TypoStatsProcessor"

    .line 263
    .line 264
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 265
    .line 266
    .line 267
    move-result v11

    .line 268
    if-eqz v11, :cond_7

    .line 269
    .line 270
    sget-object v11, Lsji;->c:Lsji;

    .line 271
    .line 272
    goto :goto_2

    .line 273
    :sswitch_7
    const-string v11, "KcThresholdProcessor"

    .line 274
    .line 275
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 276
    .line 277
    .line 278
    move-result v11

    .line 279
    if-eqz v11, :cond_7

    .line 280
    .line 281
    sget-object v11, Lsji;->d:Lsji;

    .line 282
    .line 283
    goto :goto_2

    .line 284
    :sswitch_8
    const-string v11, "LocalExpProcessor"

    .line 285
    .line 286
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 287
    .line 288
    .line 289
    move-result v11

    .line 290
    if-eqz v11, :cond_7

    .line 291
    .line 292
    sget-object v11, Lsji;->r:Lsji;

    .line 293
    .line 294
    goto :goto_2

    .line 295
    :sswitch_9
    const-string v11, "ACTThresholdProcessor"

    .line 296
    .line 297
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    move-result v11

    .line 301
    if-eqz v11, :cond_7

    .line 302
    .line 303
    sget-object v11, Lsji;->g:Lsji;

    .line 304
    .line 305
    goto :goto_2

    .line 306
    :sswitch_a
    const-string v11, "SpatialStatsProcessor"

    .line 307
    .line 308
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 309
    .line 310
    .line 311
    move-result v11

    .line 312
    if-eqz v11, :cond_7

    .line 313
    .line 314
    sget-object v11, Lsji;->b:Lsji;

    .line 315
    .line 316
    :goto_2
    iget v11, v11, Lsji;->y:I

    .line 317
    .line 318
    add-int/2addr v12, v11

    .line 319
    goto :goto_4

    .line 320
    :cond_7
    :goto_3
    sget-object v11, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 321
    .line 322
    invoke-virtual {v11}, Lxgw;->d()Lxhu;

    .line 323
    .line 324
    .line 325
    move-result-object v11

    .line 326
    check-cast v11, Lxhd;

    .line 327
    .line 328
    const-string v13, "getProtoIdByProcessorName"

    .line 329
    .line 330
    const/16 v14, 0x218

    .line 331
    .line 332
    invoke-interface {v11, v4, v13, v14, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object v11

    .line 336
    check-cast v11, Lxhd;

    .line 337
    .line 338
    const-string v13, "Unsupported processor: %s"

    .line 339
    .line 340
    invoke-interface {v11, v13, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 341
    .line 342
    .line 343
    :goto_4
    iget-object v11, v1, Lshn;->b:Laaxu;

    .line 344
    .line 345
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 346
    .line 347
    .line 348
    move-result-object v11

    .line 349
    const/4 v13, 0x0

    .line 350
    :goto_5
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 351
    .line 352
    .line 353
    move-result v14

    .line 354
    if-eqz v14, :cond_11

    .line 355
    .line 356
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v14

    .line 360
    check-cast v14, Lshl;

    .line 361
    .line 362
    const/16 v16, 0x1

    .line 363
    .line 364
    iget v15, v14, Lshl;->h:I

    .line 365
    .line 366
    invoke-interface {v8, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 367
    .line 368
    .line 369
    move-result-object v17

    .line 370
    check-cast v17, Ljava/lang/Integer;

    .line 371
    .line 372
    move-object/from16 v18, v1

    .line 373
    .line 374
    if-eqz v17, :cond_10

    .line 375
    .line 376
    invoke-virtual/range {v17 .. v17}, Ljava/lang/Integer;->intValue()I

    .line 377
    .line 378
    .line 379
    move-result v1

    .line 380
    if-lt v15, v1, :cond_10

    .line 381
    .line 382
    iget v1, v14, Lshl;->f:I

    .line 383
    .line 384
    if-ne v1, v12, :cond_10

    .line 385
    .line 386
    invoke-direct {v0, v14, v12}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->o(Lshl;I)Lshl;

    .line 387
    .line 388
    .line 389
    move-result-object v1

    .line 390
    invoke-virtual {v1}, Laavp;->j()[B

    .line 391
    .line 392
    .line 393
    move-result-object v1

    .line 394
    iget-object v13, v14, Lshl;->g:Laaxu;

    .line 395
    .line 396
    invoke-interface {v13}, Laaxu;->size()I

    .line 397
    .line 398
    .line 399
    move-result v13

    .line 400
    const-wide/16 v19, -0x1

    .line 401
    .line 402
    if-nez v13, :cond_a

    .line 403
    .line 404
    const-string v13, ""

    .line 405
    .line 406
    move-object v15, v8

    .line 407
    move-object/from16 v17, v9

    .line 408
    .line 409
    invoke-virtual {v7, v12, v13}, Lshi;->a(ILjava/lang/String;)J

    .line 410
    .line 411
    .line 412
    move-result-wide v8

    .line 413
    cmp-long v13, v8, v19

    .line 414
    .line 415
    if-nez v13, :cond_8

    .line 416
    .line 417
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 418
    .line 419
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    check-cast v0, Lxhd;

    .line 424
    .line 425
    const/16 v1, 0x24e

    .line 426
    .line 427
    invoke-interface {v0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 428
    .line 429
    .line 430
    move-result-object v0

    .line 431
    check-cast v0, Lxhd;

    .line 432
    .line 433
    const-string v1, "Can\'t find proto_id %d in global namespace"

    .line 434
    .line 435
    invoke-interface {v0, v1, v12}, Lxhd;->u(Ljava/lang/String;I)V

    .line 436
    .line 437
    .line 438
    return-void

    .line 439
    :cond_8
    iget-object v13, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    .line 440
    .line 441
    if-eqz v13, :cond_9

    .line 442
    .line 443
    invoke-static {v8, v9, v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeRegisterProcessor(J[B)Z

    .line 444
    .line 445
    .line 446
    move-result v8

    .line 447
    if-nez v8, :cond_b

    .line 448
    .line 449
    sget-object v8, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 450
    .line 451
    invoke-virtual {v8}, Lxgw;->c()Lxhu;

    .line 452
    .line 453
    .line 454
    move-result-object v8

    .line 455
    check-cast v8, Lxhd;

    .line 456
    .line 457
    const/16 v9, 0x253

    .line 458
    .line 459
    invoke-interface {v8, v4, v3, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 460
    .line 461
    .line 462
    move-result-object v8

    .line 463
    check-cast v8, Lxhd;

    .line 464
    .line 465
    invoke-interface {v8, v6, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 466
    .line 467
    .line 468
    goto :goto_6

    .line 469
    :cond_9
    sget-object v8, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 470
    .line 471
    invoke-virtual {v8}, Lxgw;->c()Lxhu;

    .line 472
    .line 473
    .line 474
    move-result-object v8

    .line 475
    check-cast v8, Lxhd;

    .line 476
    .line 477
    const/16 v9, 0x256

    .line 478
    .line 479
    invoke-interface {v8, v4, v3, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 480
    .line 481
    .line 482
    move-result-object v8

    .line 483
    check-cast v8, Lxhd;

    .line 484
    .line 485
    invoke-interface {v8, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 486
    .line 487
    .line 488
    goto :goto_6

    .line 489
    :cond_a
    move-object v15, v8

    .line 490
    move-object/from16 v17, v9

    .line 491
    .line 492
    :cond_b
    :goto_6
    iget-object v8, v14, Lshl;->g:Laaxu;

    .line 493
    .line 494
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 495
    .line 496
    .line 497
    move-result-object v8

    .line 498
    :goto_7
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 499
    .line 500
    .line 501
    move-result v9

    .line 502
    if-eqz v9, :cond_f

    .line 503
    .line 504
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v9

    .line 508
    check-cast v9, Ljava/lang/String;

    .line 509
    .line 510
    invoke-virtual {v7, v12, v9}, Lshi;->a(ILjava/lang/String;)J

    .line 511
    .line 512
    .line 513
    move-result-wide v13

    .line 514
    cmp-long v21, v13, v19

    .line 515
    .line 516
    if-nez v21, :cond_c

    .line 517
    .line 518
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 519
    .line 520
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 521
    .line 522
    .line 523
    move-result-object v0

    .line 524
    check-cast v0, Lxhd;

    .line 525
    .line 526
    const/16 v1, 0x25c

    .line 527
    .line 528
    invoke-interface {v0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 529
    .line 530
    .line 531
    move-result-object v0

    .line 532
    check-cast v0, Lxhd;

    .line 533
    .line 534
    const-string v1, "Can\'t find proto_id %d and namespace %s"

    .line 535
    .line 536
    invoke-interface {v0, v1, v12, v9}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 537
    .line 538
    .line 539
    return-void

    .line 540
    :cond_c
    iget-object v9, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    .line 541
    .line 542
    if-eqz v9, :cond_d

    .line 543
    .line 544
    invoke-static {v13, v14, v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeRegisterProcessor(J[B)Z

    .line 545
    .line 546
    .line 547
    move-result v9

    .line 548
    if-nez v9, :cond_e

    .line 549
    .line 550
    sget-object v9, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 551
    .line 552
    invoke-virtual {v9}, Lxgw;->c()Lxhu;

    .line 553
    .line 554
    .line 555
    move-result-object v9

    .line 556
    check-cast v9, Lxhd;

    .line 557
    .line 558
    const/16 v13, 0x261

    .line 559
    .line 560
    invoke-interface {v9, v4, v3, v13, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 561
    .line 562
    .line 563
    move-result-object v9

    .line 564
    check-cast v9, Lxhd;

    .line 565
    .line 566
    invoke-interface {v9, v6, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 567
    .line 568
    .line 569
    goto :goto_8

    .line 570
    :cond_d
    sget-object v9, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 571
    .line 572
    invoke-virtual {v9}, Lxgw;->c()Lxhu;

    .line 573
    .line 574
    .line 575
    move-result-object v9

    .line 576
    check-cast v9, Lxhd;

    .line 577
    .line 578
    const/16 v13, 0x264

    .line 579
    .line 580
    invoke-interface {v9, v4, v3, v13, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 581
    .line 582
    .line 583
    move-result-object v9

    .line 584
    check-cast v9, Lxhd;

    .line 585
    .line 586
    invoke-interface {v9, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 587
    .line 588
    .line 589
    :cond_e
    :goto_8
    goto :goto_7

    .line 590
    :cond_f
    move/from16 v13, v16

    .line 591
    .line 592
    goto :goto_9

    .line 593
    :cond_10
    move-object v15, v8

    .line 594
    move-object/from16 v17, v9

    .line 595
    .line 596
    :goto_9
    move-object v8, v15

    .line 597
    move-object/from16 v9, v17

    .line 598
    .line 599
    move-object/from16 v1, v18

    .line 600
    .line 601
    goto/16 :goto_5

    .line 602
    .line 603
    :cond_11
    move-object/from16 v18, v1

    .line 604
    .line 605
    move-object v15, v8

    .line 606
    move-object/from16 v17, v9

    .line 607
    .line 608
    const/16 v16, 0x1

    .line 609
    .line 610
    if-nez v13, :cond_12

    .line 611
    .line 612
    if-ltz v12, :cond_12

    .line 613
    .line 614
    sget-object v1, Lshl;->a:Lshl;

    .line 615
    .line 616
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 617
    .line 618
    .line 619
    move-result-object v1

    .line 620
    invoke-virtual {v1}, Laawz;->aL()V

    .line 621
    .line 622
    .line 623
    invoke-virtual {v1}, Laawz;->O()V

    .line 624
    .line 625
    .line 626
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 627
    .line 628
    check-cast v8, Lshl;

    .line 629
    .line 630
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 631
    .line 632
    .line 633
    iget v9, v8, Lshl;->b:I

    .line 634
    .line 635
    or-int/lit8 v9, v9, 0x1

    .line 636
    .line 637
    iput v9, v8, Lshl;->b:I

    .line 638
    .line 639
    iput-object v10, v8, Lshl;->e:Ljava/lang/String;

    .line 640
    .line 641
    invoke-virtual {v1}, Laawz;->O()V

    .line 642
    .line 643
    .line 644
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 645
    .line 646
    check-cast v8, Lshl;

    .line 647
    .line 648
    iget v9, v8, Lshl;->b:I

    .line 649
    .line 650
    or-int/lit8 v9, v9, 0x2

    .line 651
    .line 652
    iput v9, v8, Lshl;->b:I

    .line 653
    .line 654
    iput v12, v8, Lshl;->f:I

    .line 655
    .line 656
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 657
    .line 658
    .line 659
    move-result-object v1

    .line 660
    check-cast v1, Lshl;

    .line 661
    .line 662
    invoke-direct {v0, v1, v12}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->o(Lshl;I)Lshl;

    .line 663
    .line 664
    .line 665
    move-result-object v1

    .line 666
    invoke-virtual {v1}, Laavp;->j()[B

    .line 667
    .line 668
    .line 669
    move-result-object v1

    .line 670
    int-to-long v8, v12

    .line 671
    invoke-static {v8, v9, v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeRegisterProcessor(J[B)Z

    .line 672
    .line 673
    .line 674
    move-result v1

    .line 675
    if-nez v1, :cond_12

    .line 676
    .line 677
    sget-object v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 678
    .line 679
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 680
    .line 681
    .line 682
    move-result-object v1

    .line 683
    check-cast v1, Lxhd;

    .line 684
    .line 685
    const/16 v8, 0x272

    .line 686
    .line 687
    invoke-interface {v1, v4, v3, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 688
    .line 689
    .line 690
    move-result-object v1

    .line 691
    check-cast v1, Lxhd;

    .line 692
    .line 693
    invoke-interface {v1, v6, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 694
    .line 695
    .line 696
    :cond_12
    move-object v8, v15

    .line 697
    move-object/from16 v9, v17

    .line 698
    .line 699
    move-object/from16 v1, v18

    .line 700
    .line 701
    goto/16 :goto_1

    .line 702
    .line 703
    :cond_13
    :try_start_0
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->n:[B

    .line 704
    .line 705
    invoke-static {}, Laawt;->a()Laawt;

    .line 706
    .line 707
    .line 708
    move-result-object v7

    .line 709
    sget-object v8, Lshm;->a:Lshm;

    .line 710
    .line 711
    invoke-static {v8, v1, v7}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 712
    .line 713
    .line 714
    move-result-object v1

    .line 715
    check-cast v1, Lshm;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 716
    .line 717
    iget-object v7, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l:Landroid/content/Context;

    .line 718
    .line 719
    iget-object v8, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m:Ljava/util/List;

    .line 720
    .line 721
    invoke-static {v7, v1, v8}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c(Landroid/content/Context;Lshm;Ljava/util/List;)Lshn;

    .line 722
    .line 723
    .line 724
    move-result-object v1

    .line 725
    iget-object v1, v1, Lshn;->b:Laaxu;

    .line 726
    .line 727
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 728
    .line 729
    .line 730
    move-result-object v1

    .line 731
    :goto_a
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 732
    .line 733
    .line 734
    move-result v7

    .line 735
    if-eqz v7, :cond_16

    .line 736
    .line 737
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 738
    .line 739
    .line 740
    move-result-object v7

    .line 741
    check-cast v7, Lshl;

    .line 742
    .line 743
    iget-object v8, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    .line 744
    .line 745
    if-eqz v8, :cond_14

    .line 746
    .line 747
    iget v8, v7, Lshl;->f:I

    .line 748
    .line 749
    int-to-long v8, v8

    .line 750
    invoke-virtual {v7}, Laavp;->j()[B

    .line 751
    .line 752
    .line 753
    move-result-object v10

    .line 754
    invoke-static {v8, v9, v10}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeRegisterProcessor(J[B)Z

    .line 755
    .line 756
    .line 757
    move-result v8

    .line 758
    if-nez v8, :cond_15

    .line 759
    .line 760
    sget-object v8, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 761
    .line 762
    invoke-virtual {v8}, Lxgw;->c()Lxhu;

    .line 763
    .line 764
    .line 765
    move-result-object v8

    .line 766
    check-cast v8, Lxhd;

    .line 767
    .line 768
    const/16 v9, 0x283

    .line 769
    .line 770
    invoke-interface {v8, v4, v3, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 771
    .line 772
    .line 773
    move-result-object v8

    .line 774
    check-cast v8, Lxhd;

    .line 775
    .line 776
    iget-object v7, v7, Lshl;->e:Ljava/lang/String;

    .line 777
    .line 778
    invoke-interface {v8, v6, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 779
    .line 780
    .line 781
    goto :goto_b

    .line 782
    :cond_14
    sget-object v7, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 783
    .line 784
    invoke-virtual {v7}, Lxgw;->c()Lxhu;

    .line 785
    .line 786
    .line 787
    move-result-object v7

    .line 788
    check-cast v7, Lxhd;

    .line 789
    .line 790
    const/16 v8, 0x286

    .line 791
    .line 792
    invoke-interface {v7, v4, v3, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 793
    .line 794
    .line 795
    move-result-object v7

    .line 796
    check-cast v7, Lxhd;

    .line 797
    .line 798
    invoke-interface {v7, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 799
    .line 800
    .line 801
    :cond_15
    :goto_b
    goto :goto_a

    .line 802
    :cond_16
    :goto_c
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m()V

    .line 803
    .line 804
    .line 805
    :catch_0
    return-void

    .line 806
    nop

    .line 807
    :sswitch_data_0
    .sparse-switch
        -0x7a07f349 -> :sswitch_a
        -0x61406f87 -> :sswitch_9
        -0x56c06220 -> :sswitch_8
        -0x4a0c5801 -> :sswitch_7
        -0x167c84c9 -> :sswitch_6
        0x16495c00 -> :sswitch_5
        0x318734cf -> :sswitch_4
        0x4390d2a0 -> :sswitch_3
        0x5ac90ea5 -> :sswitch_2
        0x6902476d -> :sswitch_1
        0x73f953ae -> :sswitch_0
    .end sparse-switch
.end method

.method public final b()V
    .locals 5

    .line 1
    sget-object v0, Lobw;->b:Lobw;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Lobw;->c(Lobz;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-static {}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeUnregisterProcessors()V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lxhd;

    .line 21
    .line 22
    const/16 v1, 0x3d0

    .line 23
    .line 24
    const-string v2, "InputActionsUserFeatureProcessor.java"

    .line 25
    .line 26
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 27
    .line 28
    const-string v4, "onDetached"

    .line 29
    .line 30
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lxhd;

    .line 35
    .line 36
    const-string v1, "Can\'t find nativeDelegate."

    .line 37
    .line 38
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m()V

    .line 42
    .line 43
    .line 44
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 8

    .line 1
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->p:Lsjq;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    if-eqz p2, :cond_3

    .line 6
    .line 7
    const-string v2, "configMode: UserFeatureCacheProcessors"

    .line 8
    .line 9
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p2}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e(Lsjq;)Lsjq;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    iget-object v2, p2, Lsjq;->b:Laaxu;

    .line 17
    .line 18
    invoke-interface {v2}, Laaxu;->size()I

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    new-instance v3, Ljava/lang/StringBuilder;

    .line 23
    .line 24
    const-string v4, "activeProcessors size: "

    .line 25
    .line 26
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    iget-object p2, p2, Lsjq;->b:Laaxu;

    .line 40
    .line 41
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    if-eqz v2, :cond_7

    .line 50
    .line 51
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    check-cast v2, Lsjp;

    .line 56
    .line 57
    new-instance v3, Ljava/util/ArrayList;

    .line 58
    .line 59
    iget-object v4, v2, Lsjp;->e:Laaxu;

    .line 60
    .line 61
    invoke-interface {v4}, Laaxu;->size()I

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 66
    .line 67
    .line 68
    iget-object v4, v2, Lsjp;->e:Laaxu;

    .line 69
    .line 70
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 75
    .line 76
    .line 77
    move-result v5

    .line 78
    if-eqz v5, :cond_0

    .line 79
    .line 80
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    check-cast v5, Lsjj;

    .line 85
    .line 86
    iget v5, v5, Lsjj;->b:I

    .line 87
    .line 88
    invoke-static {v5}, Lsji;->a(I)Lsji;

    .line 89
    .line 90
    .line 91
    move-result-object v5

    .line 92
    invoke-virtual {v5}, Lsji;->name()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_0
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 101
    .line 102
    iget v5, v2, Lsjp;->d:I

    .line 103
    .line 104
    invoke-static {v5}, Lnrp;->N(I)I

    .line 105
    .line 106
    .line 107
    move-result v5

    .line 108
    if-nez v5, :cond_1

    .line 109
    .line 110
    move v5, v1

    .line 111
    :cond_1
    invoke-static {v5}, Lnrp;->M(I)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v5

    .line 115
    iget-object v6, v2, Lsjp;->g:Laaxu;

    .line 116
    .line 117
    iget v2, v2, Lsjp;->b:I

    .line 118
    .line 119
    invoke-static {v2}, Lnrp;->L(I)I

    .line 120
    .line 121
    .line 122
    move-result v2

    .line 123
    packed-switch v2, :pswitch_data_0

    .line 124
    .line 125
    .line 126
    const-string v7, "null"

    .line 127
    .line 128
    goto :goto_2

    .line 129
    :pswitch_0
    const-string v7, "PARAMS_NOT_SET"

    .line 130
    .line 131
    goto :goto_2

    .line 132
    :pswitch_1
    const-string v7, "MUSE_STATS_PROCESSOR_PARAMS"

    .line 133
    .line 134
    goto :goto_2

    .line 135
    :pswitch_2
    const-string v7, "LOCAL_EXP_PROCESSOR_PARAMS"

    .line 136
    .line 137
    goto :goto_2

    .line 138
    :pswitch_3
    const-string v7, "PATTERNS_PROCESSOR_PARAMS"

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :pswitch_4
    const-string v7, "TOPICS_PROCESSOR_PARAMS"

    .line 142
    .line 143
    goto :goto_2

    .line 144
    :pswitch_5
    const-string v7, "ACT_THRESHOLD_PROCESSOR_PARAMS"

    .line 145
    .line 146
    goto :goto_2

    .line 147
    :pswitch_6
    const-string v7, "LITERAL_START_PENALTY_PROCESSOR_PARAMS"

    .line 148
    .line 149
    goto :goto_2

    .line 150
    :pswitch_7
    const-string v7, "SPATIAL_STATS_PROCESSOR_PARAMS"

    .line 151
    .line 152
    goto :goto_2

    .line 153
    :pswitch_8
    const-string v7, "KC_THRESHOLD_PROCESSOR_PARAMS"

    .line 154
    .line 155
    :goto_2
    if-eqz v2, :cond_2

    .line 156
    .line 157
    const/4 v2, 0x4

    .line 158
    new-array v2, v2, [Ljava/lang/Object;

    .line 159
    .line 160
    aput-object v5, v2, v0

    .line 161
    .line 162
    aput-object v6, v2, v1

    .line 163
    .line 164
    const/4 v5, 0x2

    .line 165
    aput-object v3, v2, v5

    .line 166
    .line 167
    const/4 v3, 0x3

    .line 168
    aput-object v7, v2, v3

    .line 169
    .line 170
    const-string v3, "  processor=%s, namespaces=%s, producedFeatures=%s, paramsCase=%s"

    .line 171
    .line 172
    invoke-static {v4, v3, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    goto/16 :goto_0

    .line 180
    .line 181
    :cond_2
    const/4 p0, 0x0

    .line 182
    throw p0

    .line 183
    :cond_3
    iget-boolean p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->k:Z

    .line 184
    .line 185
    const-string v2, "processorNames: "

    .line 186
    .line 187
    if-eqz p2, :cond_5

    .line 188
    .line 189
    const-string p2, "configMode: InputActionsProcessorParamsV2"

    .line 190
    .line 191
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m:Ljava/util/List;

    .line 195
    .line 196
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object p2

    .line 200
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 201
    .line 202
    .line 203
    move-result-object p2

    .line 204
    invoke-virtual {v2, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object p2

    .line 208
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->o:Lshn;

    .line 212
    .line 213
    if-eqz p2, :cond_4

    .line 214
    .line 215
    iget-object p2, p2, Lshn;->b:Laaxu;

    .line 216
    .line 217
    invoke-interface {p2}, Laaxu;->size()I

    .line 218
    .line 219
    .line 220
    move-result p2

    .line 221
    goto :goto_3

    .line 222
    :cond_4
    move p2, v0

    .line 223
    :goto_3
    const-string v2, "paramsV2 count: "

    .line 224
    .line 225
    invoke-static {p2, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object p2

    .line 229
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    goto :goto_5

    .line 233
    :cond_5
    const-string p2, "configMode: InputActionsProcessorParamsV1"

    .line 234
    .line 235
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m:Ljava/util/List;

    .line 239
    .line 240
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object p2

    .line 244
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object p2

    .line 248
    invoke-virtual {v2, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object p2

    .line 252
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->n:[B

    .line 256
    .line 257
    if-eqz p2, :cond_6

    .line 258
    .line 259
    array-length p2, p2

    .line 260
    goto :goto_4

    .line 261
    :cond_6
    move p2, v0

    .line 262
    :goto_4
    const-string v2, "serializedProcessorParamsBytes: "

    .line 263
    .line 264
    invoke-static {p2, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object p2

    .line 268
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    :cond_7
    :goto_5
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    .line 272
    .line 273
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 274
    .line 275
    check-cast v2, Lzcn;

    .line 276
    .line 277
    iget v2, v2, Lzcn;->b:I

    .line 278
    .line 279
    and-int/2addr v2, v1

    .line 280
    if-ne v1, v2, :cond_8

    .line 281
    .line 282
    move v0, v1

    .line 283
    :cond_8
    new-instance v1, Ljava/lang/StringBuilder;

    .line 284
    .line 285
    const-string v2, "hasActiveSession: "

    .line 286
    .line 287
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 291
    .line 292
    .line 293
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    iget-object p2, p2, Laawz;->b:Laaxe;

    .line 301
    .line 302
    check-cast p2, Lzcn;

    .line 303
    .line 304
    iget-object p2, p2, Lzcn;->d:Laaxu;

    .line 305
    .line 306
    invoke-interface {p2}, Laaxu;->size()I

    .line 307
    .line 308
    .line 309
    move-result p2

    .line 310
    new-instance v0, Ljava/lang/StringBuilder;

    .line 311
    .line 312
    const-string v1, "queuedInputActionsCount: "

    .line 313
    .line 314
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 318
    .line 319
    .line 320
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    move-result-object p2

    .line 324
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 325
    .line 326
    .line 327
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    .line 328
    .line 329
    new-instance p2, Ljava/lang/StringBuilder;

    .line 330
    .line 331
    const-string v2, "currentBatchSizeBytes: "

    .line 332
    .line 333
    invoke-direct {p2, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    invoke-virtual {p2, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 337
    .line 338
    .line 339
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 340
    .line 341
    .line 342
    move-result-object p2

    .line 343
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e:J

    .line 347
    .line 348
    new-instance p2, Ljava/lang/StringBuilder;

    .line 349
    .line 350
    const-string v2, "inputActionSizeLimit: "

    .line 351
    .line 352
    invoke-direct {p2, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {p2, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 356
    .line 357
    .line 358
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object p2

    .line 362
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 366
    .line 367
    new-instance p2, Ljava/lang/StringBuilder;

    .line 368
    .line 369
    const-string v0, "skipCurrentSession: "

    .line 370
    .line 371
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 375
    .line 376
    .line 377
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 378
    .line 379
    .line 380
    move-result-object p0

    .line 381
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    return-void

    .line 385
    :pswitch_data_0
    .packed-switch 0x1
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

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 385
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->i:Lqia;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g(Lqhy;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->d:Lqhy;

    .line 2
    .line 3
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "InputActionsUserFeatureProcessor"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lskb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method public final m()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    .line 2
    .line 3
    invoke-virtual {v0}, Laawz;->R()V

    .line 4
    .line 5
    .line 6
    const-wide/16 v0, 0x0

    .line 7
    .line 8
    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 12
    .line 13
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
