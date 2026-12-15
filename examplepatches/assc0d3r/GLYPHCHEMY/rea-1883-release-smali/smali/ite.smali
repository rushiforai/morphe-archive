.class public final Lite;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Ljava/util/concurrent/Executor;

.field public final d:Landroid/util/LruCache;

.field public final e:Landroid/util/LruCache;

.field public final f:Ljava/util/concurrent/atomic/AtomicReference;

.field private final g:Lqzm;

.field private final h:Llut;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaContextHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lite;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    new-instance v0, Llut;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p1, v1}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 5
    .line 6
    .line 7
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 16
    .line 17
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    new-instance v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 21
    .line 22
    invoke-direct {v3}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v3, p0, Lite;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 26
    .line 27
    iput-object p1, p0, Lite;->b:Landroid/content/Context;

    .line 28
    .line 29
    iput-object v0, p0, Lite;->h:Llut;

    .line 30
    .line 31
    iput-object v1, p0, Lite;->g:Lqzm;

    .line 32
    .line 33
    iput-object v2, p0, Lite;->c:Ljava/util/concurrent/Executor;

    .line 34
    .line 35
    new-instance p1, Landroid/util/LruCache;

    .line 36
    .line 37
    const/4 v0, 0x5

    .line 38
    invoke-direct {p1, v0}, Landroid/util/LruCache;-><init>(I)V

    .line 39
    .line 40
    .line 41
    iput-object p1, p0, Lite;->d:Landroid/util/LruCache;

    .line 42
    .line 43
    new-instance p1, Landroid/util/LruCache;

    .line 44
    .line 45
    invoke-direct {p1, v0}, Landroid/util/LruCache;-><init>(I)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p0, Lite;->e:Landroid/util/LruCache;

    .line 49
    .line 50
    return-void
.end method

.method public static b(Ljava/lang/String;)Letj;
    .locals 7

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x3

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    sget-object p0, Letj;->a:Letj;

    .line 9
    .line 10
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {p0}, Laawz;->O()V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 18
    .line 19
    check-cast v0, Letj;

    .line 20
    .line 21
    invoke-static {v1}, La;->an(I)I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    iput v1, v0, Letj;->b:I

    .line 26
    .line 27
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Letj;

    .line 32
    .line 33
    return-object p0

    .line 34
    :cond_0
    sget-object v0, Letj;->a:Letj;

    .line 35
    .line 36
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    const-string v2, "\\A\\h+"

    .line 41
    .line 42
    const-string v3, ""

    .line 43
    .line 44
    invoke-virtual {p0, v2, v3}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    sub-int/2addr p0, v3

    .line 57
    const/4 v3, 0x1

    .line 58
    const/4 v4, 0x0

    .line 59
    if-lez p0, :cond_1

    .line 60
    .line 61
    move v5, v3

    .line 62
    goto :goto_0

    .line 63
    :cond_1
    move v5, v4

    .line 64
    :goto_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v6, Letj;

    .line 70
    .line 71
    iput-boolean v5, v6, Letj;->d:Z

    .line 72
    .line 73
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v5

    .line 77
    const/4 v6, 0x5

    .line 78
    if-nez v5, :cond_5

    .line 79
    .line 80
    const/16 v5, 0xa

    .line 81
    .line 82
    if-ge p0, v5, :cond_5

    .line 83
    .line 84
    invoke-virtual {v2, v4}, Ljava/lang/String;->charAt(I)C

    .line 85
    .line 86
    .line 87
    move-result p0

    .line 88
    const/4 v1, 0x4

    .line 89
    if-eq p0, v5, :cond_5

    .line 90
    .line 91
    const/16 v5, 0xd

    .line 92
    .line 93
    if-eq p0, v5, :cond_5

    .line 94
    .line 95
    const/16 v5, 0x85

    .line 96
    .line 97
    if-eq p0, v5, :cond_5

    .line 98
    .line 99
    const/16 v5, 0x2028

    .line 100
    .line 101
    if-eq p0, v5, :cond_5

    .line 102
    .line 103
    const/16 v5, 0x2029

    .line 104
    .line 105
    if-eq p0, v5, :cond_5

    .line 106
    .line 107
    invoke-static {p0}, Ljava/lang/Character;->isLetterOrDigit(C)Z

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    if-eqz v1, :cond_3

    .line 112
    .line 113
    invoke-static {p0}, Ljava/lang/Character;->isUpperCase(C)Z

    .line 114
    .line 115
    .line 116
    move-result p0

    .line 117
    if-eqz p0, :cond_2

    .line 118
    .line 119
    const/4 v1, 0x7

    .line 120
    goto :goto_1

    .line 121
    :cond_2
    const/4 v1, 0x6

    .line 122
    goto :goto_1

    .line 123
    :cond_3
    invoke-static {p0}, Ljava/lang/Character;->isSpaceChar(C)Z

    .line 124
    .line 125
    .line 126
    move-result p0

    .line 127
    if-eqz p0, :cond_4

    .line 128
    .line 129
    const/4 v1, 0x2

    .line 130
    goto :goto_1

    .line 131
    :cond_4
    move v1, v6

    .line 132
    :cond_5
    :goto_1
    invoke-virtual {v0}, Laawz;->O()V

    .line 133
    .line 134
    .line 135
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 136
    .line 137
    check-cast p0, Letj;

    .line 138
    .line 139
    invoke-static {v1}, La;->an(I)I

    .line 140
    .line 141
    .line 142
    move-result v5

    .line 143
    iput v5, p0, Letj;->b:I

    .line 144
    .line 145
    if-ne v1, v6, :cond_6

    .line 146
    .line 147
    invoke-virtual {v2, v4, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    invoke-virtual {v0}, Laawz;->O()V

    .line 152
    .line 153
    .line 154
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 155
    .line 156
    check-cast v1, Letj;

    .line 157
    .line 158
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    iput-object p0, v1, Letj;->c:Ljava/lang/String;

    .line 162
    .line 163
    :cond_6
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    check-cast p0, Letj;

    .line 168
    .line 169
    return-object p0
.end method

.method public static c(Ljava/lang/CharSequence;)Ljava/lang/String;
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->reverse()Ljava/lang/StringBuilder;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method


# virtual methods
.method public final a()Lesx;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lite;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 6
    .line 7
    .line 8
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    const-class v3, Lphf;

    .line 13
    .line 14
    invoke-virtual {v2, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lphf;

    .line 19
    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    iget-object v2, v2, Lphf;->a:Lpho;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 v2, 0x0

    .line 26
    :goto_0
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    invoke-static {}, Lpmj;->d()Landroid/view/inputmethod/EditorInfo;

    .line 31
    .line 32
    .line 33
    move-result-object v6

    .line 34
    if-eqz v6, :cond_1

    .line 35
    .line 36
    move-object v7, v6

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    move-object v7, v5

    .line 39
    :goto_1
    sget-object v8, Lesx;->a:Lesx;

    .line 40
    .line 41
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 42
    .line 43
    .line 44
    move-result-object v8

    .line 45
    invoke-virtual {v8}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v9, Lesx;

    .line 51
    .line 52
    const/4 v10, 0x0

    .line 53
    const/4 v11, 0x1

    .line 54
    if-eqz v6, :cond_2

    .line 55
    .line 56
    move v6, v11

    .line 57
    goto :goto_2

    .line 58
    :cond_2
    move v6, v10

    .line 59
    :goto_2
    iput-boolean v6, v9, Lesx;->i:Z

    .line 60
    .line 61
    invoke-static {v1}, Lskm;->f(Landroid/content/Context;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v6

    .line 65
    invoke-virtual {v8}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v9, Lesx;

    .line 71
    .line 72
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iput-object v6, v9, Lesx;->p:Ljava/lang/String;

    .line 76
    .line 77
    invoke-static {v1}, Lskm;->c(Landroid/content/Context;)J

    .line 78
    .line 79
    .line 80
    move-result-wide v12

    .line 81
    invoke-virtual {v8}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object v6, v8, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast v6, Lesx;

    .line 87
    .line 88
    iput-wide v12, v6, Lesx;->o:J

    .line 89
    .line 90
    iget-object v6, v0, Lite;->g:Lqzm;

    .line 91
    .line 92
    const v9, 0x7f1408fc

    .line 93
    .line 94
    .line 95
    invoke-virtual {v6, v9, v10}, Lcgm;->x(IZ)Z

    .line 96
    .line 97
    .line 98
    move-result v9

    .line 99
    invoke-virtual {v8}, Laawz;->O()V

    .line 100
    .line 101
    .line 102
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 103
    .line 104
    check-cast v12, Lesx;

    .line 105
    .line 106
    iput-boolean v9, v12, Lesx;->l:Z

    .line 107
    .line 108
    const v9, 0x7f140a41

    .line 109
    .line 110
    .line 111
    invoke-virtual {v6, v9, v10}, Lcgm;->x(IZ)Z

    .line 112
    .line 113
    .line 114
    move-result v9

    .line 115
    invoke-virtual {v8}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v12, Lesx;

    .line 121
    .line 122
    iput-boolean v9, v12, Lesx;->w:Z

    .line 123
    .line 124
    const v9, 0x7f1408f7

    .line 125
    .line 126
    .line 127
    invoke-virtual {v6, v9, v10}, Lcgm;->x(IZ)Z

    .line 128
    .line 129
    .line 130
    move-result v9

    .line 131
    invoke-virtual {v8}, Laawz;->O()V

    .line 132
    .line 133
    .line 134
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 135
    .line 136
    check-cast v12, Lesx;

    .line 137
    .line 138
    iput-boolean v9, v12, Lesx;->m:Z

    .line 139
    .line 140
    sget-object v9, Lgbn;->u:Lomh;

    .line 141
    .line 142
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v9

    .line 146
    check-cast v9, Ljava/lang/Boolean;

    .line 147
    .line 148
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 149
    .line 150
    .line 151
    move-result v9

    .line 152
    invoke-virtual {v8}, Laawz;->O()V

    .line 153
    .line 154
    .line 155
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 156
    .line 157
    check-cast v12, Lesx;

    .line 158
    .line 159
    iput-boolean v9, v12, Lesx;->u:Z

    .line 160
    .line 161
    invoke-virtual {v8}, Laawz;->O()V

    .line 162
    .line 163
    .line 164
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 165
    .line 166
    check-cast v9, Lesx;

    .line 167
    .line 168
    iput-boolean v11, v9, Lesx;->q:Z

    .line 169
    .line 170
    sget-object v9, Lsnk;->Y:Lomh;

    .line 171
    .line 172
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v9

    .line 176
    check-cast v9, Ljava/lang/Boolean;

    .line 177
    .line 178
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 179
    .line 180
    .line 181
    move-result v9

    .line 182
    if-nez v9, :cond_8

    .line 183
    .line 184
    if-eqz v2, :cond_9

    .line 185
    .line 186
    invoke-interface {v2}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 187
    .line 188
    .line 189
    move-result-object v9

    .line 190
    if-eqz v9, :cond_9

    .line 191
    .line 192
    iget-object v12, v9, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->d:Ljava/lang/String;

    .line 193
    .line 194
    const-class v13, Lcom/google/android/libraries/inputmethod/ime/experiment/ExperimentImeWrapper;

    .line 195
    .line 196
    invoke-virtual {v13}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object v13

    .line 200
    invoke-virtual {v12, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 201
    .line 202
    .line 203
    move-result v13

    .line 204
    if-eqz v13, :cond_6

    .line 205
    .line 206
    invoke-static {v9}, Lcom/google/android/libraries/inputmethod/ime/experiment/ExperimentImeWrapper;->f(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Lomh;

    .line 207
    .line 208
    .line 209
    move-result-object v12

    .line 210
    if-eqz v12, :cond_3

    .line 211
    .line 212
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v12

    .line 216
    check-cast v12, Ljava/lang/Boolean;

    .line 217
    .line 218
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 219
    .line 220
    .line 221
    move-result v12

    .line 222
    if-eqz v12, :cond_3

    .line 223
    .line 224
    move v12, v11

    .line 225
    goto :goto_3

    .line 226
    :cond_3
    move v12, v10

    .line 227
    :goto_3
    iget-object v13, v9, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 228
    .line 229
    const v14, 0x7f0b02f0

    .line 230
    .line 231
    .line 232
    const-string v15, ""

    .line 233
    .line 234
    invoke-virtual {v13, v14, v15}, Lqel;->c(ILjava/lang/String;)Ljava/lang/CharSequence;

    .line 235
    .line 236
    .line 237
    move-result-object v14

    .line 238
    const v4, 0x7f0b02ef

    .line 239
    .line 240
    .line 241
    invoke-virtual {v13, v4, v15}, Lqel;->c(ILjava/lang/String;)Ljava/lang/CharSequence;

    .line 242
    .line 243
    .line 244
    move-result-object v4

    .line 245
    if-eqz v12, :cond_4

    .line 246
    .line 247
    if-eqz v14, :cond_5

    .line 248
    .line 249
    invoke-interface {v14}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 250
    .line 251
    .line 252
    move-result-object v12

    .line 253
    goto :goto_4

    .line 254
    :cond_4
    if-eqz v4, :cond_5

    .line 255
    .line 256
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v12

    .line 260
    goto :goto_4

    .line 261
    :cond_5
    move-object v12, v15

    .line 262
    :cond_6
    :goto_4
    const-class v4, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;

    .line 263
    .line 264
    invoke-virtual {v4}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object v4

    .line 268
    invoke-virtual {v12, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 269
    .line 270
    .line 271
    move-result v4

    .line 272
    if-eqz v4, :cond_7

    .line 273
    .line 274
    invoke-static {v9}, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->f(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v12

    .line 278
    :cond_7
    const-string v4, "LatinIme"

    .line 279
    .line 280
    invoke-virtual {v12, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 281
    .line 282
    .line 283
    move-result v4

    .line 284
    if-nez v4, :cond_8

    .line 285
    .line 286
    const-class v4, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 287
    .line 288
    invoke-virtual {v4}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 289
    .line 290
    .line 291
    move-result-object v4

    .line 292
    invoke-static {v12, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 293
    .line 294
    .line 295
    move-result v4

    .line 296
    if-nez v4, :cond_8

    .line 297
    .line 298
    const-class v4, Lcom/google/android/apps/inputmethod/libs/chinese/ime/AsyncChineseProcessorBasedIme;

    .line 299
    .line 300
    invoke-virtual {v4}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 301
    .line 302
    .line 303
    move-result-object v4

    .line 304
    invoke-static {v12, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 305
    .line 306
    .line 307
    move-result v4

    .line 308
    if-eqz v4, :cond_9

    .line 309
    .line 310
    :cond_8
    move v4, v11

    .line 311
    goto :goto_5

    .line 312
    :cond_9
    move v4, v10

    .line 313
    :goto_5
    xor-int/2addr v4, v11

    .line 314
    invoke-virtual {v8}, Laawz;->O()V

    .line 315
    .line 316
    .line 317
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 318
    .line 319
    check-cast v9, Lesx;

    .line 320
    .line 321
    iput-boolean v4, v9, Lesx;->x:Z

    .line 322
    .line 323
    if-eqz v2, :cond_a

    .line 324
    .line 325
    invoke-interface {v2}, Lpho;->q()Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object v4

    .line 329
    const-string v9, "morse"

    .line 330
    .line 331
    invoke-virtual {v4, v9}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 332
    .line 333
    .line 334
    move-result v4

    .line 335
    if-eqz v4, :cond_a

    .line 336
    .line 337
    move v4, v11

    .line 338
    goto :goto_6

    .line 339
    :cond_a
    move v4, v10

    .line 340
    :goto_6
    invoke-virtual {v8}, Laawz;->O()V

    .line 341
    .line 342
    .line 343
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 344
    .line 345
    check-cast v9, Lesx;

    .line 346
    .line 347
    iput-boolean v4, v9, Lesx;->G:Z

    .line 348
    .line 349
    iget-object v0, v0, Lite;->h:Llut;

    .line 350
    .line 351
    invoke-virtual {v0}, Llut;->I()Z

    .line 352
    .line 353
    .line 354
    move-result v4

    .line 355
    invoke-virtual {v8}, Laawz;->O()V

    .line 356
    .line 357
    .line 358
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 359
    .line 360
    check-cast v9, Lesx;

    .line 361
    .line 362
    iput-boolean v4, v9, Lesx;->r:Z

    .line 363
    .line 364
    invoke-virtual {v0}, Llut;->K()Z

    .line 365
    .line 366
    .line 367
    move-result v4

    .line 368
    xor-int/2addr v4, v11

    .line 369
    invoke-virtual {v8}, Laawz;->O()V

    .line 370
    .line 371
    .line 372
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 373
    .line 374
    check-cast v9, Lesx;

    .line 375
    .line 376
    iput-boolean v4, v9, Lesx;->s:Z

    .line 377
    .line 378
    iget-object v4, v0, Llut;->a:Ljava/lang/Object;

    .line 379
    .line 380
    check-cast v4, Landroid/content/Context;

    .line 381
    .line 382
    invoke-static {v4}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 383
    .line 384
    .line 385
    move-result-object v9

    .line 386
    const v12, 0x7f140976

    .line 387
    .line 388
    .line 389
    invoke-virtual {v9, v12, v11}, Lcgm;->x(IZ)Z

    .line 390
    .line 391
    .line 392
    move-result v9

    .line 393
    xor-int/2addr v9, v11

    .line 394
    invoke-virtual {v8}, Laawz;->O()V

    .line 395
    .line 396
    .line 397
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 398
    .line 399
    check-cast v12, Lesx;

    .line 400
    .line 401
    iput-boolean v9, v12, Lesx;->n:Z

    .line 402
    .line 403
    invoke-virtual {v0}, Llut;->F()Z

    .line 404
    .line 405
    .line 406
    move-result v9

    .line 407
    invoke-virtual {v8}, Laawz;->O()V

    .line 408
    .line 409
    .line 410
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 411
    .line 412
    check-cast v12, Lesx;

    .line 413
    .line 414
    iput-boolean v9, v12, Lesx;->t:Z

    .line 415
    .line 416
    invoke-virtual {v0}, Llut;->G()Z

    .line 417
    .line 418
    .line 419
    move-result v0

    .line 420
    xor-int/2addr v0, v11

    .line 421
    invoke-virtual {v8}, Laawz;->O()V

    .line 422
    .line 423
    .line 424
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 425
    .line 426
    check-cast v9, Lesx;

    .line 427
    .line 428
    iput-boolean v0, v9, Lesx;->z:Z

    .line 429
    .line 430
    invoke-static {v4}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    const v4, 0x7f14097d

    .line 435
    .line 436
    .line 437
    invoke-virtual {v0, v4, v10}, Lcgm;->x(IZ)Z

    .line 438
    .line 439
    .line 440
    move-result v0

    .line 441
    invoke-virtual {v8}, Laawz;->O()V

    .line 442
    .line 443
    .line 444
    iget-object v4, v8, Laawz;->b:Laaxe;

    .line 445
    .line 446
    check-cast v4, Lesx;

    .line 447
    .line 448
    iput-boolean v0, v4, Lesx;->f:Z

    .line 449
    .line 450
    invoke-static {}, Lpmj;->f()Z

    .line 451
    .line 452
    .line 453
    move-result v0

    .line 454
    invoke-virtual {v8}, Laawz;->O()V

    .line 455
    .line 456
    .line 457
    iget-object v4, v8, Laawz;->b:Laaxe;

    .line 458
    .line 459
    check-cast v4, Lesx;

    .line 460
    .line 461
    iput-boolean v0, v4, Lesx;->v:Z

    .line 462
    .line 463
    invoke-virtual {v8}, Laawz;->O()V

    .line 464
    .line 465
    .line 466
    iget-object v0, v8, Laawz;->b:Laaxe;

    .line 467
    .line 468
    check-cast v0, Lesx;

    .line 469
    .line 470
    iput-boolean v11, v0, Lesx;->y:Z

    .line 471
    .line 472
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 477
    .line 478
    .line 479
    move-result-object v0

    .line 480
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 481
    .line 482
    .line 483
    move-result-object v0

    .line 484
    invoke-static {v0, v10}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    invoke-virtual {v0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    invoke-virtual {v8}, Laawz;->O()V

    .line 493
    .line 494
    .line 495
    iget-object v4, v8, Laawz;->b:Laaxe;

    .line 496
    .line 497
    check-cast v4, Lesx;

    .line 498
    .line 499
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    iput-object v0, v4, Lesx;->A:Ljava/lang/String;

    .line 503
    .line 504
    invoke-virtual {v8}, Laawz;->O()V

    .line 505
    .line 506
    .line 507
    iget-object v0, v8, Laawz;->b:Laaxe;

    .line 508
    .line 509
    check-cast v0, Lesx;

    .line 510
    .line 511
    iput-boolean v10, v0, Lesx;->B:Z

    .line 512
    .line 513
    sget-object v0, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 514
    .line 515
    if-nez v7, :cond_b

    .line 516
    .line 517
    move v0, v10

    .line 518
    goto :goto_7

    .line 519
    :cond_b
    iget v0, v7, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 520
    .line 521
    and-int/lit16 v0, v0, 0xff

    .line 522
    .line 523
    const/4 v4, 0x4

    .line 524
    if-ne v0, v4, :cond_c

    .line 525
    .line 526
    move v0, v11

    .line 527
    :goto_7
    const/4 v4, 0x0

    .line 528
    goto :goto_8

    .line 529
    :cond_c
    const-string v0, "handlesSendAction"

    .line 530
    .line 531
    const/4 v4, 0x0

    .line 532
    invoke-static {v4, v0, v7}, Lodi;->x(Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 533
    .line 534
    .line 535
    move-result v0

    .line 536
    :goto_8
    invoke-virtual {v8}, Laawz;->O()V

    .line 537
    .line 538
    .line 539
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 540
    .line 541
    check-cast v9, Lesx;

    .line 542
    .line 543
    iput-boolean v0, v9, Lesx;->C:Z

    .line 544
    .line 545
    invoke-virtual {v8}, Laawz;->O()V

    .line 546
    .line 547
    .line 548
    iget-object v0, v8, Laawz;->b:Laaxe;

    .line 549
    .line 550
    check-cast v0, Lesx;

    .line 551
    .line 552
    iput-boolean v10, v0, Lesx;->D:Z

    .line 553
    .line 554
    sget-object v0, Lsnk;->P:Lomh;

    .line 555
    .line 556
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object v9

    .line 560
    check-cast v9, Ljava/lang/Boolean;

    .line 561
    .line 562
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 563
    .line 564
    .line 565
    move-result v9

    .line 566
    if-nez v9, :cond_d

    .line 567
    .line 568
    sget-object v9, Lhwk;->a:Lomh;

    .line 569
    .line 570
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 571
    .line 572
    .line 573
    move-result-object v9

    .line 574
    check-cast v9, Ljava/lang/Boolean;

    .line 575
    .line 576
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 577
    .line 578
    .line 579
    move-result v9

    .line 580
    if-eqz v9, :cond_d

    .line 581
    .line 582
    sget-object v9, Lhwk;->c:Lomh;

    .line 583
    .line 584
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    move-result-object v9

    .line 588
    check-cast v9, Ljava/lang/Boolean;

    .line 589
    .line 590
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 591
    .line 592
    .line 593
    move-result v9

    .line 594
    if-eqz v9, :cond_d

    .line 595
    .line 596
    sget-object v9, Lnbr;->b:Lqpc;

    .line 597
    .line 598
    invoke-static {v9}, Lqpg;->f(Lqpc;)Z

    .line 599
    .line 600
    .line 601
    move-result v9

    .line 602
    if-eqz v9, :cond_d

    .line 603
    .line 604
    move v9, v10

    .line 605
    goto :goto_9

    .line 606
    :cond_d
    move v9, v11

    .line 607
    :goto_9
    invoke-virtual {v8}, Laawz;->O()V

    .line 608
    .line 609
    .line 610
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 611
    .line 612
    check-cast v12, Lesx;

    .line 613
    .line 614
    iput-boolean v9, v12, Lesx;->E:Z

    .line 615
    .line 616
    if-eqz v2, :cond_e

    .line 617
    .line 618
    invoke-interface {v2}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 619
    .line 620
    .line 621
    move-result-object v9

    .line 622
    iget-boolean v9, v9, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 623
    .line 624
    if-nez v9, :cond_e

    .line 625
    .line 626
    move v9, v10

    .line 627
    goto :goto_a

    .line 628
    :cond_e
    move v9, v11

    .line 629
    :goto_a
    invoke-virtual {v8}, Laawz;->O()V

    .line 630
    .line 631
    .line 632
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 633
    .line 634
    check-cast v12, Lesx;

    .line 635
    .line 636
    iget v13, v12, Lesx;->b:I

    .line 637
    .line 638
    or-int/lit8 v13, v13, 0x2

    .line 639
    .line 640
    iput v13, v12, Lesx;->b:I

    .line 641
    .line 642
    iput-boolean v9, v12, Lesx;->F:Z

    .line 643
    .line 644
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 645
    .line 646
    .line 647
    move-result-object v9

    .line 648
    check-cast v9, Ljava/lang/Boolean;

    .line 649
    .line 650
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 651
    .line 652
    .line 653
    move-result v9

    .line 654
    invoke-virtual {v8}, Laawz;->O()V

    .line 655
    .line 656
    .line 657
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 658
    .line 659
    check-cast v12, Lesx;

    .line 660
    .line 661
    iput-boolean v9, v12, Lesx;->H:Z

    .line 662
    .line 663
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 664
    .line 665
    .line 666
    move-result-object v9

    .line 667
    check-cast v9, Ljava/lang/Boolean;

    .line 668
    .line 669
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 670
    .line 671
    .line 672
    move-result v9

    .line 673
    invoke-virtual {v8}, Laawz;->O()V

    .line 674
    .line 675
    .line 676
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 677
    .line 678
    check-cast v12, Lesx;

    .line 679
    .line 680
    iput-boolean v9, v12, Lesx;->I:Z

    .line 681
    .line 682
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    check-cast v0, Ljava/lang/Boolean;

    .line 687
    .line 688
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 689
    .line 690
    .line 691
    move-result v0

    .line 692
    invoke-virtual {v8}, Laawz;->O()V

    .line 693
    .line 694
    .line 695
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 696
    .line 697
    check-cast v9, Lesx;

    .line 698
    .line 699
    iput-boolean v0, v9, Lesx;->J:Z

    .line 700
    .line 701
    if-eqz v7, :cond_13

    .line 702
    .line 703
    invoke-static {v1, v7}, Lodi;->am(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 704
    .line 705
    .line 706
    move-result v0

    .line 707
    if-eqz v2, :cond_12

    .line 708
    .line 709
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 710
    .line 711
    .line 712
    move-result-object v9

    .line 713
    const-class v12, Lmtq;

    .line 714
    .line 715
    invoke-virtual {v9, v12}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 716
    .line 717
    .line 718
    move-result-object v9

    .line 719
    check-cast v9, Lmtq;

    .line 720
    .line 721
    if-nez v9, :cond_f

    .line 722
    .line 723
    move-object v9, v4

    .line 724
    goto :goto_b

    .line 725
    :cond_f
    invoke-virtual {v9}, Lmtq;->c()Lmsa;

    .line 726
    .line 727
    .line 728
    move-result-object v9

    .line 729
    :goto_b
    invoke-static {v9}, Lmtq;->z(Lmsa;)Z

    .line 730
    .line 731
    .line 732
    move-result v9

    .line 733
    if-nez v9, :cond_11

    .line 734
    .line 735
    const v9, 0x7f140a87

    .line 736
    .line 737
    .line 738
    invoke-virtual {v6, v9, v10}, Lcgm;->x(IZ)Z

    .line 739
    .line 740
    .line 741
    move-result v6

    .line 742
    if-nez v6, :cond_11

    .line 743
    .line 744
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 745
    .line 746
    .line 747
    move-result-object v6

    .line 748
    invoke-virtual {v6, v12}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 749
    .line 750
    .line 751
    move-result-object v6

    .line 752
    check-cast v6, Lmtq;

    .line 753
    .line 754
    if-nez v6, :cond_10

    .line 755
    .line 756
    move-object v6, v4

    .line 757
    goto :goto_c

    .line 758
    :cond_10
    invoke-virtual {v6}, Lmtq;->c()Lmsa;

    .line 759
    .line 760
    .line 761
    move-result-object v6

    .line 762
    :goto_c
    if-nez v6, :cond_11

    .line 763
    .line 764
    move v6, v11

    .line 765
    goto :goto_d

    .line 766
    :cond_11
    move v6, v10

    .line 767
    :goto_d
    or-int/2addr v0, v6

    .line 768
    goto :goto_e

    .line 769
    :cond_12
    move-object v2, v4

    .line 770
    :goto_e
    iget v6, v7, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 771
    .line 772
    invoke-virtual {v8}, Laawz;->O()V

    .line 773
    .line 774
    .line 775
    iget-object v7, v8, Laawz;->b:Laaxe;

    .line 776
    .line 777
    check-cast v7, Lesx;

    .line 778
    .line 779
    iput v6, v7, Lesx;->g:I

    .line 780
    .line 781
    invoke-virtual {v8}, Laawz;->O()V

    .line 782
    .line 783
    .line 784
    iget-object v6, v8, Laawz;->b:Laaxe;

    .line 785
    .line 786
    check-cast v6, Lesx;

    .line 787
    .line 788
    iput-boolean v0, v6, Lesx;->j:Z

    .line 789
    .line 790
    goto :goto_f

    .line 791
    :cond_13
    invoke-virtual {v8}, Laawz;->O()V

    .line 792
    .line 793
    .line 794
    iget-object v0, v8, Laawz;->b:Laaxe;

    .line 795
    .line 796
    check-cast v0, Lesx;

    .line 797
    .line 798
    iput v11, v0, Lesx;->g:I

    .line 799
    .line 800
    :goto_f
    if-eqz v5, :cond_14

    .line 801
    .line 802
    iget v0, v5, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 803
    .line 804
    and-int/lit16 v0, v0, 0xff

    .line 805
    .line 806
    invoke-virtual {v8}, Laawz;->O()V

    .line 807
    .line 808
    .line 809
    iget-object v6, v8, Laawz;->b:Laaxe;

    .line 810
    .line 811
    check-cast v6, Lesx;

    .line 812
    .line 813
    iput v0, v6, Lesx;->k:I

    .line 814
    .line 815
    iget-object v0, v5, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 816
    .line 817
    if-eqz v0, :cond_14

    .line 818
    .line 819
    iget-object v0, v5, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 820
    .line 821
    invoke-virtual {v8}, Laawz;->O()V

    .line 822
    .line 823
    .line 824
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 825
    .line 826
    check-cast v5, Lesx;

    .line 827
    .line 828
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 829
    .line 830
    .line 831
    iput-object v0, v5, Lesx;->h:Ljava/lang/String;

    .line 832
    .line 833
    :cond_14
    if-nez v2, :cond_15

    .line 834
    .line 835
    move-object v0, v4

    .line 836
    goto :goto_10

    .line 837
    :cond_15
    invoke-interface {v2}, Lpho;->i()Lskw;

    .line 838
    .line 839
    .line 840
    move-result-object v0

    .line 841
    :goto_10
    if-eqz v0, :cond_16

    .line 842
    .line 843
    invoke-virtual {v8}, Laawz;->O()V

    .line 844
    .line 845
    .line 846
    iget-object v2, v8, Laawz;->b:Laaxe;

    .line 847
    .line 848
    check-cast v2, Lesx;

    .line 849
    .line 850
    iget-object v0, v0, Lskw;->n:Ljava/lang/String;

    .line 851
    .line 852
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 853
    .line 854
    .line 855
    iput-object v0, v2, Lesx;->e:Ljava/lang/String;

    .line 856
    .line 857
    :cond_16
    invoke-static {v1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 858
    .line 859
    .line 860
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 861
    .line 862
    .line 863
    move-result-object v0

    .line 864
    invoke-virtual {v0, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 865
    .line 866
    .line 867
    move-result-object v0

    .line 868
    check-cast v0, Lphf;

    .line 869
    .line 870
    if-eqz v0, :cond_17

    .line 871
    .line 872
    iget-object v0, v0, Lphf;->a:Lpho;

    .line 873
    .line 874
    goto :goto_11

    .line 875
    :cond_17
    move-object v0, v4

    .line 876
    :goto_11
    if-nez v0, :cond_18

    .line 877
    .line 878
    move-object v1, v4

    .line 879
    goto :goto_12

    .line 880
    :cond_18
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 881
    .line 882
    .line 883
    move-result-object v1

    .line 884
    :goto_12
    if-eqz v0, :cond_1b

    .line 885
    .line 886
    if-eqz v1, :cond_1b

    .line 887
    .line 888
    iget-object v1, v1, Lskw;->g:Ljava/lang/String;

    .line 889
    .line 890
    if-eqz v1, :cond_1b

    .line 891
    .line 892
    new-instance v2, Lxad;

    .line 893
    .line 894
    invoke-direct {v2}, Lxad;-><init>()V

    .line 895
    .line 896
    .line 897
    invoke-virtual {v2, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 898
    .line 899
    .line 900
    invoke-interface {v0}, Lpho;->j()Lxaf;

    .line 901
    .line 902
    .line 903
    move-result-object v0

    .line 904
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 905
    .line 906
    .line 907
    move-result-object v0

    .line 908
    :goto_13
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 909
    .line 910
    .line 911
    move-result v1

    .line 912
    if-eqz v1, :cond_1a

    .line 913
    .line 914
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 915
    .line 916
    .line 917
    move-result-object v1

    .line 918
    check-cast v1, Lskw;

    .line 919
    .line 920
    if-eqz v1, :cond_19

    .line 921
    .line 922
    iget-object v1, v1, Lskw;->g:Ljava/lang/String;

    .line 923
    .line 924
    if-eqz v1, :cond_19

    .line 925
    .line 926
    invoke-virtual {v2, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 927
    .line 928
    .line 929
    :cond_19
    goto :goto_13

    .line 930
    :cond_1a
    invoke-virtual {v2}, Lxad;->g()Lxaf;

    .line 931
    .line 932
    .line 933
    move-result-object v4

    .line 934
    :cond_1b
    new-instance v0, Lxad;

    .line 935
    .line 936
    invoke-direct {v0}, Lxad;-><init>()V

    .line 937
    .line 938
    .line 939
    invoke-static {}, Lphn;->a()Lwyx;

    .line 940
    .line 941
    .line 942
    move-result-object v1

    .line 943
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 944
    .line 945
    .line 946
    move-result v2

    .line 947
    :goto_14
    if-ge v10, v2, :cond_1e

    .line 948
    .line 949
    invoke-interface {v1, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 950
    .line 951
    .line 952
    move-result-object v3

    .line 953
    check-cast v3, Lpho;

    .line 954
    .line 955
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 956
    .line 957
    .line 958
    move-result-object v3

    .line 959
    if-eqz v4, :cond_1c

    .line 960
    .line 961
    iget-object v5, v3, Lskw;->g:Ljava/lang/String;

    .line 962
    .line 963
    invoke-virtual {v4, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 964
    .line 965
    .line 966
    move-result v5

    .line 967
    if-eqz v5, :cond_1d

    .line 968
    .line 969
    :cond_1c
    invoke-virtual {v0, v3}, Lxad;->h(Ljava/lang/Object;)V

    .line 970
    .line 971
    .line 972
    :cond_1d
    add-int/lit8 v10, v10, 0x1

    .line 973
    .line 974
    goto :goto_14

    .line 975
    :cond_1e
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 976
    .line 977
    .line 978
    move-result-object v0

    .line 979
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 980
    .line 981
    .line 982
    move-result-object v0

    .line 983
    :goto_15
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 984
    .line 985
    .line 986
    move-result v1

    .line 987
    if-eqz v1, :cond_20

    .line 988
    .line 989
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 990
    .line 991
    .line 992
    move-result-object v1

    .line 993
    check-cast v1, Lskw;

    .line 994
    .line 995
    iget-object v1, v1, Lskw;->n:Ljava/lang/String;

    .line 996
    .line 997
    invoke-virtual {v8}, Laawz;->O()V

    .line 998
    .line 999
    .line 1000
    iget-object v2, v8, Laawz;->b:Laaxe;

    .line 1001
    .line 1002
    check-cast v2, Lesx;

    .line 1003
    .line 1004
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1005
    .line 1006
    .line 1007
    iget-object v3, v2, Lesx;->c:Laaxu;

    .line 1008
    .line 1009
    invoke-interface {v3}, Laaxu;->c()Z

    .line 1010
    .line 1011
    .line 1012
    move-result v4

    .line 1013
    if-nez v4, :cond_1f

    .line 1014
    .line 1015
    invoke-interface {v3}, Laaxu;->size()I

    .line 1016
    .line 1017
    .line 1018
    move-result v4

    .line 1019
    shl-int/2addr v4, v11

    .line 1020
    invoke-interface {v3, v4}, Laaxu;->e(I)Laaxu;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v3

    .line 1024
    iput-object v3, v2, Lesx;->c:Laaxu;

    .line 1025
    .line 1026
    :cond_1f
    iget-object v2, v2, Lesx;->c:Laaxu;

    .line 1027
    .line 1028
    invoke-interface {v2, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 1029
    .line 1030
    .line 1031
    goto :goto_15

    .line 1032
    :cond_20
    invoke-static {}, Lvki;->aQ()Lxaf;

    .line 1033
    .line 1034
    .line 1035
    move-result-object v0

    .line 1036
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 1037
    .line 1038
    .line 1039
    move-result-object v0

    .line 1040
    :goto_16
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1041
    .line 1042
    .line 1043
    move-result v1

    .line 1044
    if-eqz v1, :cond_22

    .line 1045
    .line 1046
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1047
    .line 1048
    .line 1049
    move-result-object v1

    .line 1050
    check-cast v1, Lskw;

    .line 1051
    .line 1052
    iget-object v1, v1, Lskw;->n:Ljava/lang/String;

    .line 1053
    .line 1054
    invoke-virtual {v8}, Laawz;->O()V

    .line 1055
    .line 1056
    .line 1057
    iget-object v2, v8, Laawz;->b:Laaxe;

    .line 1058
    .line 1059
    check-cast v2, Lesx;

    .line 1060
    .line 1061
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1062
    .line 1063
    .line 1064
    iget-object v3, v2, Lesx;->d:Laaxu;

    .line 1065
    .line 1066
    invoke-interface {v3}, Laaxu;->c()Z

    .line 1067
    .line 1068
    .line 1069
    move-result v4

    .line 1070
    if-nez v4, :cond_21

    .line 1071
    .line 1072
    invoke-interface {v3}, Laaxu;->size()I

    .line 1073
    .line 1074
    .line 1075
    move-result v4

    .line 1076
    shl-int/2addr v4, v11

    .line 1077
    invoke-interface {v3, v4}, Laaxu;->e(I)Laaxu;

    .line 1078
    .line 1079
    .line 1080
    move-result-object v3

    .line 1081
    iput-object v3, v2, Lesx;->d:Laaxu;

    .line 1082
    .line 1083
    :cond_21
    iget-object v2, v2, Lesx;->d:Laaxu;

    .line 1084
    .line 1085
    invoke-interface {v2, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 1086
    .line 1087
    .line 1088
    goto :goto_16

    .line 1089
    :cond_22
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 1090
    .line 1091
    .line 1092
    move-result-object v0

    .line 1093
    check-cast v0, Lesx;

    .line 1094
    .line 1095
    return-object v0
.end method
