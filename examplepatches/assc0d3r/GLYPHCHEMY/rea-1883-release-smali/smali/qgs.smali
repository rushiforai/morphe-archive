.class public final Lqgs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqgt;
.implements Ltuw;
.implements Lqem;


# instance fields
.field public a:I

.field public b:Ljava/lang/String;

.field public c:Ljava/lang/String;

.field public d:I

.field public final e:Ljava/util/ArrayList;

.field public final f:Lnij;

.field public final g:Lnij;

.field public h:I

.field public i:I

.field public j:Z

.field public k:Lqgu;

.field public l:Lqgv;

.field public m:F

.field public n:I

.field public o:I

.field public p:I

.field public q:Lqej;

.field public r:Z

.field public s:Z

.field public t:Ljava/lang/String;

.field private final v:Ljava/util/EnumMap;

.field private final w:Ljava/util/ArrayList;

.field private x:Lwsg;

.field private final y:Lqea;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/EnumMap;

    .line 5
    .line 6
    const-class v1, Lqdz;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lqgs;->v:Ljava/util/EnumMap;

    .line 12
    .line 13
    new-instance v0, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lqgs;->e:Ljava/util/ArrayList;

    .line 19
    .line 20
    new-instance v0, Lnij;

    .line 21
    .line 22
    const/4 v1, 0x2

    .line 23
    invoke-direct {v0, v1}, Lnij;-><init>(I)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lqgs;->f:Lnij;

    .line 27
    .line 28
    new-instance v0, Ljava/util/ArrayList;

    .line 29
    .line 30
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Lqgs;->w:Ljava/util/ArrayList;

    .line 34
    .line 35
    new-instance v0, Lnij;

    .line 36
    .line 37
    invoke-direct {v0, v1}, Lnij;-><init>(I)V

    .line 38
    .line 39
    .line 40
    iput-object v0, p0, Lqgs;->g:Lnij;

    .line 41
    .line 42
    const/4 v0, -0x1

    .line 43
    iput v0, p0, Lqgs;->i:I

    .line 44
    .line 45
    sget-object v0, Lqgu;->c:Lqgu;

    .line 46
    .line 47
    iput-object v0, p0, Lqgs;->k:Lqgu;

    .line 48
    .line 49
    sget-object v0, Lqgv;->e:Lqgv;

    .line 50
    .line 51
    iput-object v0, p0, Lqgs;->l:Lqgv;

    .line 52
    .line 53
    const/high16 v0, 0x3f800000    # 1.0f

    .line 54
    .line 55
    iput v0, p0, Lqgs;->m:F

    .line 56
    .line 57
    sget-object v0, Lski;->a:Lj$/time/Duration;

    .line 58
    .line 59
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 60
    .line 61
    .line 62
    move-result-wide v0

    .line 63
    long-to-int v0, v0

    .line 64
    iput v0, p0, Lqgs;->n:I

    .line 65
    .line 66
    sget-object v0, Lski;->b:Lj$/time/Duration;

    .line 67
    .line 68
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 69
    .line 70
    .line 71
    move-result-wide v0

    .line 72
    long-to-int v0, v0

    .line 73
    iput v0, p0, Lqgs;->o:I

    .line 74
    .line 75
    const/16 v0, 0xff

    .line 76
    .line 77
    iput v0, p0, Lqgs;->p:I

    .line 78
    .line 79
    new-instance v0, Lqea;

    .line 80
    .line 81
    invoke-direct {v0}, Lqea;-><init>()V

    .line 82
    .line 83
    .line 84
    iput-object v0, p0, Lqgs;->y:Lqea;

    .line 85
    .line 86
    return-void
.end method


# virtual methods
.method public final synthetic A(F)V
    .locals 0

    .line 1
    iput p1, p0, Lqgs;->m:F

    .line 2
    .line 3
    return-void
.end method

.method public final a(Ltux;)V
    .locals 8

    .line 1
    invoke-static {p1, p0}, Lqen;->a(Ltux;Lqem;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    invoke-virtual {p1}, Ltux;->c()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_3

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    const v3, -0x54d081ca

    .line 19
    .line 20
    .line 21
    if-eq v2, v3, :cond_1

    .line 22
    .line 23
    const v3, 0x313c79

    .line 24
    .line 25
    .line 26
    const-string v4, "value"

    .line 27
    .line 28
    const-string v5, "location"

    .line 29
    .line 30
    const-string v6, "getAttributeSet(...)"

    .line 31
    .line 32
    const/4 v7, 0x0

    .line 33
    if-eq v2, v3, :cond_0

    .line 34
    .line 35
    const v3, 0x61f7ef4    # 2.9997847E-35f

    .line 36
    .line 37
    .line 38
    if-ne v2, v3, :cond_3

    .line 39
    .line 40
    const-string v2, "label"

    .line 41
    .line 42
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_3

    .line 47
    .line 48
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-static {p1, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    invoke-interface {p1, v7, v5, v1}, Landroid/util/AttributeSet;->getAttributeResourceValue(Ljava/lang/String;Ljava/lang/String;I)I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    invoke-interface {p1, v7, v4}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-static {p1}, Lslx;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    const-string v1, "convertCodePointString(...)"

    .line 68
    .line 69
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {p0, v0, p1}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_0
    const-string v2, "icon"

    .line 77
    .line 78
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-eqz v0, :cond_3

    .line 83
    .line 84
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    invoke-static {v0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    invoke-interface {v0, v7, v5, v1}, Landroid/util/AttributeSet;->getAttributeResourceValue(Ljava/lang/String;Ljava/lang/String;I)I

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    iget-object p1, p1, Ltux;->b:Landroid/content/Context;

    .line 96
    .line 97
    invoke-static {p1, v0, v7, v4, v1}, Lslx;->f(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;Ljava/lang/String;I)I

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    invoke-virtual {p0, v2, p1}, Lqgs;->z(II)V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_1
    const-string v2, "action"

    .line 106
    .line 107
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    if-eqz v0, :cond_3

    .line 112
    .line 113
    iget-object v0, p0, Lqgs;->y:Lqea;

    .line 114
    .line 115
    invoke-virtual {v0}, Lqea;->m()V

    .line 116
    .line 117
    .line 118
    iget-object v1, p0, Lqgs;->x:Lwsg;

    .line 119
    .line 120
    iput-object v1, v0, Lqea;->m:Lwsg;

    .line 121
    .line 122
    invoke-virtual {v0, p1}, Lqea;->e(Ltux;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {p1, v0}, Ltux;->h(Ltuw;)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v0}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    if-eqz p1, :cond_2

    .line 133
    .line 134
    invoke-virtual {p0, p1}, Lqgs;->q(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 135
    .line 136
    .line 137
    :cond_2
    :goto_0
    return-void

    .line 138
    :cond_3
    new-array p0, v1, [Ljava/lang/Object;

    .line 139
    .line 140
    const-string v0, "Unexpected xml node"

    .line 141
    .line 142
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    throw p0
.end method

.method public final b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    .locals 45

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 4
    .line 5
    iget v2, v0, Lqgs;->a:I

    .line 6
    .line 7
    iget v3, v0, Lqgs;->h:I

    .line 8
    .line 9
    iget-object v4, v0, Lqgs;->v:Ljava/util/EnumMap;

    .line 10
    .line 11
    invoke-virtual {v4}, Ljava/util/EnumMap;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v5

    .line 15
    const-string v6, "copyOf(...)"

    .line 16
    .line 17
    const-string v7, "of(...)"

    .line 18
    .line 19
    const/4 v8, 0x0

    .line 20
    const/4 v9, 0x1

    .line 21
    if-eqz v5, :cond_0

    .line 22
    .line 23
    sget-object v4, Lxed;->a:Lwyx;

    .line 24
    .line 25
    invoke-static {v4, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-virtual {v4}, Ljava/util/EnumMap;->size()I

    .line 30
    .line 31
    .line 32
    move-result v5

    .line 33
    const-string v10, "<get-values>(...)"

    .line 34
    .line 35
    if-ne v5, v9, :cond_1

    .line 36
    .line 37
    invoke-virtual {v4}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    invoke-static {v4}, Lzws;->aL(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    new-array v5, v9, [Ljava/lang/Object;

    .line 49
    .line 50
    aput-object v4, v5, v8

    .line 51
    .line 52
    invoke-static {v5, v9}, Lxku;->y([Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    new-instance v4, Lxed;

    .line 56
    .line 57
    invoke-direct {v4, v5, v9}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    invoke-virtual {v4}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 62
    .line 63
    .line 64
    move-result-object v4

    .line 65
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    if-nez v4, :cond_2

    .line 69
    .line 70
    const-string v5, "<this>"

    .line 71
    .line 72
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    :cond_2
    invoke-static {v4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    :goto_0
    iget-object v5, v0, Lqgs;->w:Ljava/util/ArrayList;

    .line 83
    .line 84
    invoke-virtual {v5}, Ljava/util/ArrayList;->isEmpty()Z

    .line 85
    .line 86
    .line 87
    move-result v10

    .line 88
    if-eqz v10, :cond_3

    .line 89
    .line 90
    sget-object v5, Lxed;->a:Lwyx;

    .line 91
    .line 92
    invoke-static {v5, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_3
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 97
    .line 98
    .line 99
    move-result v10

    .line 100
    if-ne v10, v9, :cond_4

    .line 101
    .line 102
    invoke-virtual {v5, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v5

    .line 106
    new-array v10, v9, [Ljava/lang/Object;

    .line 107
    .line 108
    aput-object v5, v10, v8

    .line 109
    .line 110
    invoke-static {v10, v9}, Lxku;->y([Ljava/lang/Object;I)V

    .line 111
    .line 112
    .line 113
    new-instance v5, Lxed;

    .line 114
    .line 115
    invoke-direct {v5, v10, v9}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_4
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 120
    .line 121
    .line 122
    move-result-object v5

    .line 123
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    :goto_1
    iget-object v10, v0, Lqgs;->g:Lnij;

    .line 127
    .line 128
    invoke-virtual {v10}, Lnij;->f()Z

    .line 129
    .line 130
    .line 131
    move-result v11

    .line 132
    if-eqz v11, :cond_5

    .line 133
    .line 134
    sget-object v10, Lnih;->b:[I

    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_5
    invoke-virtual {v10}, Lnij;->g()[I

    .line 138
    .line 139
    .line 140
    move-result-object v10

    .line 141
    :goto_2
    if-nez v10, :cond_6

    .line 142
    .line 143
    invoke-static {}, Lacyo;->g()V

    .line 144
    .line 145
    .line 146
    :cond_6
    iget-object v11, v0, Lqgs;->e:Ljava/util/ArrayList;

    .line 147
    .line 148
    invoke-virtual {v11}, Ljava/util/ArrayList;->isEmpty()Z

    .line 149
    .line 150
    .line 151
    move-result v12

    .line 152
    if-eqz v12, :cond_7

    .line 153
    .line 154
    sget-object v6, Lxed;->a:Lwyx;

    .line 155
    .line 156
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    goto :goto_3

    .line 160
    :cond_7
    invoke-virtual {v11}, Ljava/util/ArrayList;->size()I

    .line 161
    .line 162
    .line 163
    move-result v12

    .line 164
    if-ne v12, v9, :cond_8

    .line 165
    .line 166
    invoke-virtual {v11, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v6

    .line 170
    new-array v11, v9, [Ljava/lang/Object;

    .line 171
    .line 172
    aput-object v6, v11, v8

    .line 173
    .line 174
    invoke-static {v11, v9}, Lxku;->y([Ljava/lang/Object;I)V

    .line 175
    .line 176
    .line 177
    new-instance v6, Lxed;

    .line 178
    .line 179
    invoke-direct {v6, v11, v9}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 180
    .line 181
    .line 182
    goto :goto_3

    .line 183
    :cond_8
    invoke-static {v11}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 184
    .line 185
    .line 186
    move-result-object v9

    .line 187
    invoke-static {v9, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    move-object v6, v9

    .line 191
    :goto_3
    iget-object v9, v0, Lqgs;->f:Lnij;

    .line 192
    .line 193
    invoke-virtual {v9}, Lnij;->f()Z

    .line 194
    .line 195
    .line 196
    move-result v11

    .line 197
    if-eqz v11, :cond_9

    .line 198
    .line 199
    sget-object v9, Lnih;->b:[I

    .line 200
    .line 201
    goto :goto_4

    .line 202
    :cond_9
    invoke-virtual {v9}, Lnij;->g()[I

    .line 203
    .line 204
    .line 205
    move-result-object v9

    .line 206
    :goto_4
    if-nez v9, :cond_a

    .line 207
    .line 208
    invoke-static {}, Lacyo;->g()V

    .line 209
    .line 210
    .line 211
    :cond_a
    iget-object v11, v0, Lqgs;->b:Ljava/lang/String;

    .line 212
    .line 213
    const/16 v22, 0x0

    .line 214
    .line 215
    if-eqz v11, :cond_b

    .line 216
    .line 217
    iget-object v12, v0, Lqgs;->c:Ljava/lang/String;

    .line 218
    .line 219
    filled-new-array {v12}, [Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v12

    .line 223
    invoke-static {v11, v12}, Lnid;->a(Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v11

    .line 227
    goto :goto_5

    .line 228
    :cond_b
    move-object/from16 v11, v22

    .line 229
    .line 230
    :goto_5
    move-object v12, v7

    .line 231
    move-object v7, v6

    .line 232
    move-object v6, v10

    .line 233
    iget-object v10, v0, Lqgs;->t:Ljava/lang/String;

    .line 234
    .line 235
    move v13, v8

    .line 236
    move-object v8, v9

    .line 237
    move-object v9, v11

    .line 238
    iget-object v11, v0, Lqgs;->l:Lqgv;

    .line 239
    .line 240
    move-object v14, v12

    .line 241
    iget-object v12, v0, Lqgs;->k:Lqgu;

    .line 242
    .line 243
    move v15, v13

    .line 244
    iget v13, v0, Lqgs;->o:I

    .line 245
    .line 246
    move-object/from16 v16, v14

    .line 247
    .line 248
    iget v14, v0, Lqgs;->n:I

    .line 249
    .line 250
    move/from16 v17, v15

    .line 251
    .line 252
    iget v15, v0, Lqgs;->i:I

    .line 253
    .line 254
    move-object/from16 v18, v1

    .line 255
    .line 256
    iget-boolean v1, v0, Lqgs;->r:Z

    .line 257
    .line 258
    move/from16 v19, v1

    .line 259
    .line 260
    iget-boolean v1, v0, Lqgs;->s:Z

    .line 261
    .line 262
    move/from16 v20, v1

    .line 263
    .line 264
    iget-boolean v1, v0, Lqgs;->j:Z

    .line 265
    .line 266
    move/from16 v21, v1

    .line 267
    .line 268
    iget v1, v0, Lqgs;->m:F

    .line 269
    .line 270
    move/from16 v23, v1

    .line 271
    .line 272
    iget v1, v0, Lqgs;->d:I

    .line 273
    .line 274
    move/from16 v24, v1

    .line 275
    .line 276
    iget v1, v0, Lqgs;->p:I

    .line 277
    .line 278
    move/from16 v25, v21

    .line 279
    .line 280
    move/from16 v21, v1

    .line 281
    .line 282
    move-object/from16 v1, v18

    .line 283
    .line 284
    move/from16 v18, v25

    .line 285
    .line 286
    move-object/from16 v25, v16

    .line 287
    .line 288
    move/from16 v16, v19

    .line 289
    .line 290
    move/from16 v19, v23

    .line 291
    .line 292
    move/from16 v23, v17

    .line 293
    .line 294
    move/from16 v17, v20

    .line 295
    .line 296
    move/from16 v20, v24

    .line 297
    .line 298
    invoke-direct/range {v1 .. v21}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;-><init>(IILwyx;Lwyx;[ILwyx;[ILjava/lang/String;Ljava/lang/String;Lqgv;Lqgu;IIIZZZFII)V

    .line 299
    .line 300
    .line 301
    iget-object v0, v0, Lqgs;->q:Lqej;

    .line 302
    .line 303
    if-eqz v0, :cond_1f

    .line 304
    .line 305
    iget-object v2, v0, Lqej;->d:Ljava/lang/Object;

    .line 306
    .line 307
    move-object v3, v2

    .line 308
    check-cast v3, Ljava/util/HashMap;

    .line 309
    .line 310
    invoke-virtual {v3, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v4

    .line 314
    instance-of v5, v4, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 315
    .line 316
    if-eqz v5, :cond_c

    .line 317
    .line 318
    check-cast v4, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 319
    .line 320
    goto :goto_6

    .line 321
    :cond_c
    move-object/from16 v4, v22

    .line 322
    .line 323
    :goto_6
    if-nez v4, :cond_1e

    .line 324
    .line 325
    iget-object v4, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 326
    .line 327
    const-string v5, "list"

    .line 328
    .line 329
    if-nez v4, :cond_d

    .line 330
    .line 331
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 332
    .line 333
    .line 334
    :cond_d
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 335
    .line 336
    .line 337
    move-result v6

    .line 338
    if-eqz v6, :cond_e

    .line 339
    .line 340
    sget-object v6, Lxed;->a:Lwyx;

    .line 341
    .line 342
    move-object/from16 v12, v25

    .line 343
    .line 344
    invoke-static {v6, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 345
    .line 346
    .line 347
    goto :goto_7

    .line 348
    :cond_e
    move-object/from16 v12, v25

    .line 349
    .line 350
    invoke-virtual {v0, v4}, Lqej;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    move-result-object v6

    .line 354
    check-cast v6, Lwyx;

    .line 355
    .line 356
    :goto_7
    iget-object v7, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->i:Lwyx;

    .line 357
    .line 358
    if-nez v7, :cond_f

    .line 359
    .line 360
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    :cond_f
    invoke-virtual {v7}, Lwyx;->isEmpty()Z

    .line 364
    .line 365
    .line 366
    move-result v8

    .line 367
    if-eqz v8, :cond_10

    .line 368
    .line 369
    sget-object v8, Lxed;->a:Lwyx;

    .line 370
    .line 371
    invoke-static {v8, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    goto :goto_8

    .line 375
    :cond_10
    invoke-virtual {v0, v7}, Lqej;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v8

    .line 379
    check-cast v8, Lwyx;

    .line 380
    .line 381
    :goto_8
    iget-object v9, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->j:[I

    .line 382
    .line 383
    invoke-virtual {v0, v9}, Lqej;->c([I)[I

    .line 384
    .line 385
    .line 386
    move-result-object v10

    .line 387
    iget-object v11, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 388
    .line 389
    if-nez v11, :cond_11

    .line 390
    .line 391
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 392
    .line 393
    .line 394
    :cond_11
    invoke-virtual {v11}, Lwyx;->isEmpty()Z

    .line 395
    .line 396
    .line 397
    move-result v5

    .line 398
    const-string v13, "intern(...)"

    .line 399
    .line 400
    if-eqz v5, :cond_12

    .line 401
    .line 402
    sget-object v3, Lxed;->a:Lwyx;

    .line 403
    .line 404
    invoke-static {v3, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 405
    .line 406
    .line 407
    goto/16 :goto_d

    .line 408
    .line 409
    :cond_12
    invoke-virtual {v3, v11}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v3

    .line 413
    instance-of v5, v3, Lwyx;

    .line 414
    .line 415
    if-eqz v5, :cond_13

    .line 416
    .line 417
    check-cast v3, Lwyx;

    .line 418
    .line 419
    goto :goto_9

    .line 420
    :cond_13
    move-object/from16 v3, v22

    .line 421
    .line 422
    :goto_9
    if-nez v3, :cond_19

    .line 423
    .line 424
    invoke-virtual {v11}, Lwyx;->size()I

    .line 425
    .line 426
    .line 427
    move-result v3

    .line 428
    move/from16 v5, v23

    .line 429
    .line 430
    :goto_a
    if-ge v5, v3, :cond_17

    .line 431
    .line 432
    invoke-virtual {v11, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object v12

    .line 436
    const-string v14, "get(...)"

    .line 437
    .line 438
    invoke-static {v12, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 439
    .line 440
    .line 441
    check-cast v12, Ljava/lang/CharSequence;

    .line 442
    .line 443
    instance-of v15, v12, Ljava/lang/String;

    .line 444
    .line 445
    if-eqz v15, :cond_16

    .line 446
    .line 447
    move-object v15, v12

    .line 448
    check-cast v15, Ljava/lang/String;

    .line 449
    .line 450
    invoke-virtual {v15}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 451
    .line 452
    .line 453
    move-result-object v15

    .line 454
    invoke-static {v15, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 455
    .line 456
    .line 457
    if-eq v15, v12, :cond_16

    .line 458
    .line 459
    invoke-virtual {v11}, Lwyx;->size()I

    .line 460
    .line 461
    .line 462
    move-result v3

    .line 463
    const-string v5, "expectedSize"

    .line 464
    .line 465
    invoke-static {v3, v5}, Lwcs;->aY(ILjava/lang/String;)V

    .line 466
    .line 467
    .line 468
    new-instance v5, Lwys;

    .line 469
    .line 470
    invoke-direct {v5, v3}, Lwym;-><init>(I)V

    .line 471
    .line 472
    .line 473
    invoke-virtual {v11}, Lwyx;->size()I

    .line 474
    .line 475
    .line 476
    move-result v3

    .line 477
    move/from16 v12, v23

    .line 478
    .line 479
    :goto_b
    if-ge v12, v3, :cond_15

    .line 480
    .line 481
    invoke-virtual {v11, v12}, Lwyx;->get(I)Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    move-result-object v15

    .line 485
    invoke-static {v15, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 486
    .line 487
    .line 488
    check-cast v15, Ljava/lang/CharSequence;

    .line 489
    .line 490
    move/from16 p0, v3

    .line 491
    .line 492
    instance-of v3, v15, Ljava/lang/String;

    .line 493
    .line 494
    if-eqz v3, :cond_14

    .line 495
    .line 496
    check-cast v15, Ljava/lang/String;

    .line 497
    .line 498
    invoke-virtual {v15}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 499
    .line 500
    .line 501
    move-result-object v15

    .line 502
    invoke-static {v15, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 503
    .line 504
    .line 505
    :cond_14
    invoke-virtual {v5, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 506
    .line 507
    .line 508
    add-int/lit8 v12, v12, 0x1

    .line 509
    .line 510
    move/from16 v3, p0

    .line 511
    .line 512
    goto :goto_b

    .line 513
    :cond_15
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 514
    .line 515
    .line 516
    move-result-object v3

    .line 517
    goto :goto_c

    .line 518
    :cond_16
    add-int/lit8 v5, v5, 0x1

    .line 519
    .line 520
    goto :goto_a

    .line 521
    :cond_17
    move-object v3, v11

    .line 522
    :goto_c
    if-nez v3, :cond_18

    .line 523
    .line 524
    invoke-static {}, Lacyo;->g()V

    .line 525
    .line 526
    .line 527
    :cond_18
    invoke-interface {v2, v3, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 528
    .line 529
    .line 530
    :cond_19
    :goto_d
    iget-object v5, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 531
    .line 532
    invoke-virtual {v0, v5}, Lqej;->c([I)[I

    .line 533
    .line 534
    .line 535
    move-result-object v0

    .line 536
    iget-object v12, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->k:Ljava/lang/String;

    .line 537
    .line 538
    if-eqz v12, :cond_1a

    .line 539
    .line 540
    invoke-virtual {v12}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 541
    .line 542
    .line 543
    move-result-object v14

    .line 544
    invoke-static {v14, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 545
    .line 546
    .line 547
    goto :goto_e

    .line 548
    :cond_1a
    move-object/from16 v14, v22

    .line 549
    .line 550
    :goto_e
    iget-object v15, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->l:Ljava/lang/String;

    .line 551
    .line 552
    move-object/from16 v16, v2

    .line 553
    .line 554
    if-eqz v15, :cond_1b

    .line 555
    .line 556
    invoke-virtual {v15}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 557
    .line 558
    .line 559
    move-result-object v2

    .line 560
    invoke-static {v2, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 561
    .line 562
    .line 563
    goto :goto_f

    .line 564
    :cond_1b
    move-object/from16 v2, v22

    .line 565
    .line 566
    :goto_f
    if-ne v6, v4, :cond_1c

    .line 567
    .line 568
    if-ne v8, v7, :cond_1c

    .line 569
    .line 570
    if-ne v10, v9, :cond_1c

    .line 571
    .line 572
    if-ne v3, v11, :cond_1c

    .line 573
    .line 574
    if-ne v0, v5, :cond_1c

    .line 575
    .line 576
    if-ne v14, v12, :cond_1c

    .line 577
    .line 578
    if-eq v2, v15, :cond_1d

    .line 579
    .line 580
    :cond_1c
    iget v4, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 581
    .line 582
    iget v5, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e:I

    .line 583
    .line 584
    iget-object v7, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    .line 585
    .line 586
    iget-object v9, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    .line 587
    .line 588
    iget v11, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    .line 589
    .line 590
    iget v12, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    .line 591
    .line 592
    iget v13, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    .line 593
    .line 594
    iget-boolean v15, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->r:Z

    .line 595
    .line 596
    move-object/from16 v29, v0

    .line 597
    .line 598
    iget-boolean v0, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 599
    .line 600
    move/from16 v40, v0

    .line 601
    .line 602
    iget-boolean v0, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    .line 603
    .line 604
    move/from16 v41, v0

    .line 605
    .line 606
    iget v0, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->u:F

    .line 607
    .line 608
    move/from16 v42, v0

    .line 609
    .line 610
    iget v0, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->v:I

    .line 611
    .line 612
    move/from16 v43, v0

    .line 613
    .line 614
    iget v0, v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->w:I

    .line 615
    .line 616
    new-instance v24, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 617
    .line 618
    move/from16 v44, v0

    .line 619
    .line 620
    move-object/from16 v33, v2

    .line 621
    .line 622
    move-object/from16 v28, v3

    .line 623
    .line 624
    move/from16 v25, v4

    .line 625
    .line 626
    move/from16 v26, v5

    .line 627
    .line 628
    move-object/from16 v27, v6

    .line 629
    .line 630
    move-object/from16 v34, v7

    .line 631
    .line 632
    move-object/from16 v30, v8

    .line 633
    .line 634
    move-object/from16 v35, v9

    .line 635
    .line 636
    move-object/from16 v31, v10

    .line 637
    .line 638
    move/from16 v36, v11

    .line 639
    .line 640
    move/from16 v37, v12

    .line 641
    .line 642
    move/from16 v38, v13

    .line 643
    .line 644
    move-object/from16 v32, v14

    .line 645
    .line 646
    move/from16 v39, v15

    .line 647
    .line 648
    invoke-direct/range {v24 .. v44}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;-><init>(IILwyx;Lwyx;[ILwyx;[ILjava/lang/String;Ljava/lang/String;Lqgv;Lqgu;IIIZZZFII)V

    .line 649
    .line 650
    .line 651
    move-object/from16 v0, v24

    .line 652
    .line 653
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->hashCode()I

    .line 654
    .line 655
    .line 656
    move-result v1

    .line 657
    iput v1, v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->x:I

    .line 658
    .line 659
    move-object v1, v0

    .line 660
    :cond_1d
    move-object/from16 v0, v16

    .line 661
    .line 662
    invoke-interface {v0, v1, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 663
    .line 664
    .line 665
    goto :goto_10

    .line 666
    :cond_1e
    move-object v1, v4

    .line 667
    :cond_1f
    :goto_10
    return-object v1
.end method

.method public final c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lqgs;->e:Ljava/util/ArrayList;

    .line 2
    .line 3
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->i:Lwyx;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lqgs;->f:Lnij;

    .line 9
    .line 10
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->j:[I

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lnij;->c([I)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lqgs;->w:Ljava/util/ArrayList;

    .line 16
    .line 17
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Lqgs;->g:Lnij;

    .line 23
    .line 24
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lnij;->c([I)V

    .line 27
    .line 28
    .line 29
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e:I

    .line 30
    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    iput v0, p0, Lqgs;->h:I

    .line 34
    .line 35
    :cond_0
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    .line 36
    .line 37
    const/4 v1, -0x1

    .line 38
    if-eq v0, v1, :cond_1

    .line 39
    .line 40
    iput v0, p0, Lqgs;->i:I

    .line 41
    .line 42
    :cond_1
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    .line 43
    .line 44
    const/4 v1, 0x1

    .line 45
    if-eqz v0, :cond_2

    .line 46
    .line 47
    iput-boolean v1, p0, Lqgs;->j:Z

    .line 48
    .line 49
    :cond_2
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    .line 50
    .line 51
    sget-object v2, Lqgu;->c:Lqgu;

    .line 52
    .line 53
    if-eq v0, v2, :cond_3

    .line 54
    .line 55
    iput-object v0, p0, Lqgs;->k:Lqgu;

    .line 56
    .line 57
    :cond_3
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    .line 58
    .line 59
    sget-object v2, Lqgv;->e:Lqgv;

    .line 60
    .line 61
    if-eq v0, v2, :cond_4

    .line 62
    .line 63
    iput-object v0, p0, Lqgs;->l:Lqgv;

    .line 64
    .line 65
    :cond_4
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->u:F

    .line 66
    .line 67
    const/high16 v2, 0x3f800000    # 1.0f

    .line 68
    .line 69
    cmpg-float v2, v0, v2

    .line 70
    .line 71
    if-eqz v2, :cond_5

    .line 72
    .line 73
    iput v0, p0, Lqgs;->m:F

    .line 74
    .line 75
    :cond_5
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    .line 76
    .line 77
    sget-object v2, Lski;->a:Lj$/time/Duration;

    .line 78
    .line 79
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 80
    .line 81
    .line 82
    move-result-wide v2

    .line 83
    long-to-int v2, v2

    .line 84
    if-eq v0, v2, :cond_6

    .line 85
    .line 86
    iput v0, p0, Lqgs;->n:I

    .line 87
    .line 88
    :cond_6
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    .line 89
    .line 90
    sget-object v2, Lski;->b:Lj$/time/Duration;

    .line 91
    .line 92
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 93
    .line 94
    .line 95
    move-result-wide v2

    .line 96
    long-to-int v2, v2

    .line 97
    if-eq v0, v2, :cond_7

    .line 98
    .line 99
    iput v0, p0, Lqgs;->o:I

    .line 100
    .line 101
    :cond_7
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->w:I

    .line 102
    .line 103
    const/16 v2, 0xff

    .line 104
    .line 105
    if-eq v0, v2, :cond_8

    .line 106
    .line 107
    iput v0, p0, Lqgs;->p:I

    .line 108
    .line 109
    :cond_8
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->r:Z

    .line 110
    .line 111
    if-eqz v0, :cond_9

    .line 112
    .line 113
    iput-boolean v1, p0, Lqgs;->r:Z

    .line 114
    .line 115
    :cond_9
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 116
    .line 117
    if-eqz v0, :cond_a

    .line 118
    .line 119
    iput-boolean v1, p0, Lqgs;->s:Z

    .line 120
    .line 121
    :cond_a
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->l:Ljava/lang/String;

    .line 122
    .line 123
    if-eqz p1, :cond_b

    .line 124
    .line 125
    iput-object p1, p0, Lqgs;->t:Ljava/lang/String;

    .line 126
    .line 127
    :cond_b
    return-void
.end method

.method public final bridge synthetic d()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final e(Landroid/util/AttributeSet;I)V
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "attrs"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-interface {p1, p2}, Landroid/util/AttributeSet;->getAttributeName(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    const/4 v2, 0x0

    .line 19
    sparse-switch v1, :sswitch_data_0

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :sswitch_0
    const-string v1, "long_press_delay"

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    const/4 v0, -0x1

    .line 32
    invoke-interface {p1, p2, v0}, Landroid/util/AttributeSet;->getAttributeIntValue(II)I

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    iput p1, p0, Lqgs;->i:I

    .line 37
    .line 38
    return-void

    .line 39
    :sswitch_1
    const-string v1, "popup_timing"

    .line 40
    .line 41
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_1

    .line 46
    .line 47
    invoke-interface {p1, p2}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    sget-object p2, Lqgu;->c:Lqgu;

    .line 52
    .line 53
    invoke-static {p1, p2}, Lskk;->b(Ljava/lang/String;Ljava/lang/Enum;)Ljava/lang/Enum;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lqgu;

    .line 58
    .line 59
    iput-object p1, p0, Lqgs;->k:Lqgu;

    .line 60
    .line 61
    return-void

    .line 62
    :sswitch_2
    const-string v1, "enable_slide_actions_in_a11y_mode"

    .line 63
    .line 64
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_1

    .line 69
    .line 70
    invoke-interface {p1, p2, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    iput-boolean p1, p0, Lqgs;->s:Z

    .line 75
    .line 76
    return-void

    .line 77
    :sswitch_3
    const-string v1, "touch_action_repeat_interval"

    .line 78
    .line 79
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    if-eqz v0, :cond_1

    .line 84
    .line 85
    sget-object v0, Lski;->a:Lj$/time/Duration;

    .line 86
    .line 87
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 88
    .line 89
    .line 90
    move-result-wide v0

    .line 91
    long-to-int v0, v0

    .line 92
    invoke-interface {p1, p2, v0}, Landroid/util/AttributeSet;->getAttributeIntValue(II)I

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    iput p1, p0, Lqgs;->n:I

    .line 97
    .line 98
    return-void

    .line 99
    :sswitch_4
    const-string v1, "additional_content_description"

    .line 100
    .line 101
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    if-eqz v0, :cond_1

    .line 106
    .line 107
    invoke-interface {p1, p2}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    iput-object p1, p0, Lqgs;->c:Ljava/lang/String;

    .line 112
    .line 113
    return-void

    .line 114
    :sswitch_5
    const-string v1, "tooltip_text"

    .line 115
    .line 116
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    if-eqz v0, :cond_1

    .line 121
    .line 122
    invoke-interface {p1, p2}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    iput-object p1, p0, Lqgs;->t:Ljava/lang/String;

    .line 127
    .line 128
    return-void

    .line 129
    :sswitch_6
    const-string v1, "touch_action_repeat_start_delay"

    .line 130
    .line 131
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    if-eqz v0, :cond_1

    .line 136
    .line 137
    sget-object v0, Lski;->b:Lj$/time/Duration;

    .line 138
    .line 139
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 140
    .line 141
    .line 142
    move-result-wide v0

    .line 143
    long-to-int v0, v0

    .line 144
    invoke-interface {p1, p2, v0}, Landroid/util/AttributeSet;->getAttributeIntValue(II)I

    .line 145
    .line 146
    .line 147
    move-result p1

    .line 148
    iput p1, p0, Lqgs;->o:I

    .line 149
    .line 150
    return-void

    .line 151
    :sswitch_7
    const-string v1, "alpha"

    .line 152
    .line 153
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 154
    .line 155
    .line 156
    move-result v0

    .line 157
    if-eqz v0, :cond_1

    .line 158
    .line 159
    const/16 v0, 0xff

    .line 160
    .line 161
    invoke-interface {p1, p2, v0}, Landroid/util/AttributeSet;->getAttributeIntValue(II)I

    .line 162
    .line 163
    .line 164
    move-result p1

    .line 165
    iput p1, p0, Lqgs;->p:I

    .line 166
    .line 167
    goto :goto_0

    .line 168
    :sswitch_8
    const-string v1, "multi_touch"

    .line 169
    .line 170
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 171
    .line 172
    .line 173
    move-result v0

    .line 174
    if-eqz v0, :cond_1

    .line 175
    .line 176
    invoke-interface {p1, p2, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 177
    .line 178
    .line 179
    move-result p1

    .line 180
    iput-boolean p1, p0, Lqgs;->j:Z

    .line 181
    .line 182
    goto :goto_0

    .line 183
    :sswitch_9
    const-string v1, "span"

    .line 184
    .line 185
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    move-result v0

    .line 189
    if-eqz v0, :cond_1

    .line 190
    .line 191
    const/high16 v0, 0x3f800000    # 1.0f

    .line 192
    .line 193
    invoke-interface {p1, p2, v0}, Landroid/util/AttributeSet;->getAttributeFloatValue(IF)F

    .line 194
    .line 195
    .line 196
    move-result p1

    .line 197
    iput p1, p0, Lqgs;->m:F

    .line 198
    .line 199
    goto :goto_0

    .line 200
    :sswitch_a
    const-string v1, "disable_lift_to_tap"

    .line 201
    .line 202
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    move-result v0

    .line 206
    if-eqz v0, :cond_1

    .line 207
    .line 208
    invoke-interface {p1, p2, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 209
    .line 210
    .line 211
    move-result p1

    .line 212
    iput-boolean p1, p0, Lqgs;->r:Z

    .line 213
    .line 214
    goto :goto_0

    .line 215
    :sswitch_b
    const-string v1, "layout"

    .line 216
    .line 217
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 218
    .line 219
    .line 220
    move-result v0

    .line 221
    if-eqz v0, :cond_1

    .line 222
    .line 223
    invoke-interface {p1, p2, v2}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 224
    .line 225
    .line 226
    move-result p1

    .line 227
    iput p1, p0, Lqgs;->h:I

    .line 228
    .line 229
    goto :goto_0

    .line 230
    :sswitch_c
    const-string v1, "a11y_click_action_label"

    .line 231
    .line 232
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    move-result v0

    .line 236
    if-eqz v0, :cond_1

    .line 237
    .line 238
    invoke-interface {p1, p2, v2}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 239
    .line 240
    .line 241
    move-result p1

    .line 242
    iput p1, p0, Lqgs;->d:I

    .line 243
    .line 244
    goto :goto_0

    .line 245
    :sswitch_d
    const-string v1, "content_description"

    .line 246
    .line 247
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 248
    .line 249
    .line 250
    move-result v0

    .line 251
    if-eqz v0, :cond_1

    .line 252
    .line 253
    invoke-interface {p1, p2}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object p1

    .line 257
    iput-object p1, p0, Lqgs;->b:Ljava/lang/String;

    .line 258
    .line 259
    goto :goto_0

    .line 260
    :sswitch_e
    const-string v1, "slide_sensitivity"

    .line 261
    .line 262
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    move-result v0

    .line 266
    if-eqz v0, :cond_1

    .line 267
    .line 268
    invoke-interface {p1, p2}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object p1

    .line 272
    sget-object p2, Lqgv;->c:Lqgv;

    .line 273
    .line 274
    invoke-static {p1, p2}, Lskk;->b(Ljava/lang/String;Ljava/lang/Enum;)Ljava/lang/Enum;

    .line 275
    .line 276
    .line 277
    move-result-object p1

    .line 278
    check-cast p1, Lqgv;

    .line 279
    .line 280
    iput-object p1, p0, Lqgs;->l:Lqgv;

    .line 281
    .line 282
    :cond_1
    :goto_0
    return-void

    .line 283
    :sswitch_data_0
    .sparse-switch
        -0x6e4446ef -> :sswitch_e
        -0x5466d6ca -> :sswitch_d
        -0x43a25db7 -> :sswitch_c
        -0x422504d6 -> :sswitch_b
        -0x1b47f744 -> :sswitch_a
        0x35f74a -> :sswitch_9
        0x4f988b9 -> :sswitch_8
        0x589b15e -> :sswitch_7
        0xca1e26b -> :sswitch_6
        0xd65b7e9 -> :sswitch_5
        0x16aa151e -> :sswitch_4
        0x6044f7e0 -> :sswitch_3
        0x651a129c -> :sswitch_2
        0x702aa33d -> :sswitch_1
        0x7fc08d44 -> :sswitch_0
    .end sparse-switch
.end method

.method public final f(Lqej;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lqgs;->q:Lqej;

    .line 2
    .line 3
    iget-object p0, p0, Lqgs;->y:Lqea;

    .line 4
    .line 5
    iput-object p1, p0, Lqea;->o:Lqej;

    .line 6
    .line 7
    return-void
.end method

.method public final g(Landroid/graphics/drawable/Drawable;)V
    .locals 1

    .line 1
    const-string v0, "drawable"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const v0, 0x7f0b03c6

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0, v0, p1}, Lqgs;->i(ILjava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final h(Ltux;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const-string v0, "getAttributeSet(...)"

    .line 6
    .line 7
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget v0, p0, Lqgs;->a:I

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-interface {p1, v1}, Landroid/util/AttributeSet;->getIdAttributeResourceValue(I)I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iput v0, p0, Lqgs;->a:I

    .line 20
    .line 21
    :cond_0
    invoke-interface {p1}, Landroid/util/AttributeSet;->getAttributeCount()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    :goto_0
    if-ge v1, v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0, p1, v1}, Lqgs;->e(Landroid/util/AttributeSet;I)V

    .line 28
    .line 29
    .line 30
    add-int/lit8 v1, v1, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    return-void
.end method

.method public final i(ILjava/lang/Object;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqgs;->e:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lqgs;->f:Lnij;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lnij;->b(I)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final j(ILjava/lang/CharSequence;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string p2, ""

    .line 4
    .line 5
    :cond_0
    iget-object v0, p0, Lqgs;->w:Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-virtual {v0, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lqgs;->g:Lnij;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lnij;->b(I)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final k()V
    .locals 0

    .line 1
    iget-object p0, p0, Lqgs;->v:Ljava/util/EnumMap;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/EnumMap;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final l()V
    .locals 1

    .line 1
    iget-object v0, p0, Lqgs;->w:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lqgs;->g:Lnij;

    .line 7
    .line 8
    invoke-virtual {p0}, Lnij;->d()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final m(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "softKey"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0, p1}, Lqgs;->n(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lqgs;->v:Ljava/util/EnumMap;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/util/EnumMap;->clear()V

    .line 14
    .line 15
    .line 16
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lqgs;->r(Ljava/util/List;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final n(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "softKey"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 9
    .line 10
    iput v0, p0, Lqgs;->a:I

    .line 11
    .line 12
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->k:Ljava/lang/String;

    .line 13
    .line 14
    iput-object v0, p0, Lqgs;->b:Ljava/lang/String;

    .line 15
    .line 16
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->v:I

    .line 17
    .line 18
    iput v0, p0, Lqgs;->d:I

    .line 19
    .line 20
    iget-object v0, p0, Lqgs;->e:Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 23
    .line 24
    .line 25
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->i:Lwyx;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lqgs;->f:Lnij;

    .line 31
    .line 32
    invoke-virtual {v0}, Lnij;->d()V

    .line 33
    .line 34
    .line 35
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->j:[I

    .line 36
    .line 37
    invoke-virtual {v0, v1}, Lnij;->c([I)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Lqgs;->w:Ljava/util/ArrayList;

    .line 41
    .line 42
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 43
    .line 44
    .line 45
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lqgs;->g:Lnij;

    .line 51
    .line 52
    invoke-virtual {v0}, Lnij;->d()V

    .line 53
    .line 54
    .line 55
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 56
    .line 57
    invoke-virtual {v0, v1}, Lnij;->c([I)V

    .line 58
    .line 59
    .line 60
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e:I

    .line 61
    .line 62
    iput v0, p0, Lqgs;->h:I

    .line 63
    .line 64
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    .line 65
    .line 66
    iput v0, p0, Lqgs;->i:I

    .line 67
    .line 68
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    .line 69
    .line 70
    iput-boolean v0, p0, Lqgs;->j:Z

    .line 71
    .line 72
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    .line 73
    .line 74
    iput-object v0, p0, Lqgs;->k:Lqgu;

    .line 75
    .line 76
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    .line 77
    .line 78
    iput-object v0, p0, Lqgs;->l:Lqgv;

    .line 79
    .line 80
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->u:F

    .line 81
    .line 82
    iput v0, p0, Lqgs;->m:F

    .line 83
    .line 84
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    .line 85
    .line 86
    iput v0, p0, Lqgs;->n:I

    .line 87
    .line 88
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    .line 89
    .line 90
    iput v0, p0, Lqgs;->o:I

    .line 91
    .line 92
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->w:I

    .line 93
    .line 94
    iput v0, p0, Lqgs;->p:I

    .line 95
    .line 96
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->r:Z

    .line 97
    .line 98
    iput-boolean v0, p0, Lqgs;->r:Z

    .line 99
    .line 100
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 101
    .line 102
    iput-boolean v0, p0, Lqgs;->s:Z

    .line 103
    .line 104
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->l:Ljava/lang/String;

    .line 105
    .line 106
    iput-object p1, p0, Lqgs;->t:Ljava/lang/String;

    .line 107
    .line 108
    return-void
.end method

.method public final o(Ljava/util/List;)V
    .locals 7

    .line 1
    if-eqz p1, :cond_4

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_4

    .line 12
    .line 13
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 18
    .line 19
    if-eqz v0, :cond_3

    .line 20
    .line 21
    iget-object v1, p0, Lqgs;->v:Ljava/util/EnumMap;

    .line 22
    .line 23
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 24
    .line 25
    invoke-virtual {v1, v2}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 30
    .line 31
    if-nez v3, :cond_0

    .line 32
    .line 33
    invoke-interface {v1, v2, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_0
    invoke-static {v3, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-nez v4, :cond_3

    .line 42
    .line 43
    iget-object v4, p0, Lqgs;->y:Lqea;

    .line 44
    .line 45
    invoke-virtual {v4}, Lqea;->m()V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v4, v3}, Lqea;->k(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v4, v0}, Lqea;->i(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    if-eqz v5, :cond_1

    .line 56
    .line 57
    invoke-virtual {v4, v0}, Lqea;->g(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 58
    .line 59
    .line 60
    iget-object v5, v4, Lqea;->b:Lwyx;

    .line 61
    .line 62
    invoke-virtual {v5}, Lwyx;->size()I

    .line 63
    .line 64
    .line 65
    move-result v5

    .line 66
    const/4 v6, 0x1

    .line 67
    invoke-virtual {v4, v0, v5, v6}, Lqea;->f(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;IZ)V

    .line 68
    .line 69
    .line 70
    :cond_1
    invoke-virtual {v4}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    if-eqz v4, :cond_2

    .line 75
    .line 76
    invoke-interface {v1, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_2
    sget-object v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a:Lxhg;

    .line 81
    .line 82
    sget-object v2, Lood;->a:Lood;

    .line 83
    .line 84
    invoke-virtual {v1, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    const/16 v2, 0x361

    .line 89
    .line 90
    const-string v4, "SoftKeyDef.kt"

    .line 91
    .line 92
    const-string v5, "com/google/android/libraries/inputmethod/metadata/SoftKeyDef$Builder"

    .line 93
    .line 94
    const-string v6, "mergeDynamicActionDef"

    .line 95
    .line 96
    invoke-interface {v1, v5, v6, v2, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    check-cast v1, Lxhd;

    .line 101
    .line 102
    const-string v2, "Failed to dynamically merge action def: %s into existing action def: %s"

    .line 103
    .line 104
    invoke-interface {v1, v2, v0, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    :cond_3
    :goto_1
    goto :goto_0

    .line 108
    :cond_4
    return-void
.end method

.method public final p(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "softKey"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lqgs;->r(Ljava/util/List;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lqgs;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final q(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V
    .locals 6

    .line 1
    if-eqz p1, :cond_5

    .line 2
    .line 3
    iget-object v0, p0, Lqgs;->v:Ljava/util/EnumMap;

    .line 4
    .line 5
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 12
    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    invoke-interface {v0, v1, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object p0, p0, Lqgs;->y:Lqea;

    .line 20
    .line 21
    invoke-virtual {p0}, Lqea;->m()V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, v2}, Lqea;->k(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lqea;->i(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-eqz v3, :cond_3

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Lqea;->g(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 34
    .line 35
    .line 36
    iget-object v3, p0, Lqea;->b:Lwyx;

    .line 37
    .line 38
    invoke-virtual {v3}, Lwyx;->size()I

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    iget v4, p0, Lqea;->k:I

    .line 43
    .line 44
    if-ltz v4, :cond_1

    .line 45
    .line 46
    if-ge v4, v3, :cond_1

    .line 47
    .line 48
    move v3, v4

    .line 49
    :cond_1
    if-ltz v4, :cond_2

    .line 50
    .line 51
    iget-object v5, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 52
    .line 53
    invoke-virtual {v5}, Lwyx;->size()I

    .line 54
    .line 55
    .line 56
    move-result v5

    .line 57
    add-int/2addr v4, v5

    .line 58
    iput v4, p0, Lqea;->k:I

    .line 59
    .line 60
    :cond_2
    const/4 v4, 0x0

    .line 61
    invoke-virtual {p0, p1, v3, v4}, Lqea;->f(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;IZ)V

    .line 62
    .line 63
    .line 64
    :cond_3
    invoke-virtual {p0}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    if-eqz p0, :cond_4

    .line 69
    .line 70
    invoke-interface {v0, v1, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_4
    sget-object p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a:Lxhg;

    .line 75
    .line 76
    sget-object v0, Lood;->a:Lood;

    .line 77
    .line 78
    invoke-virtual {p0, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    const/16 v0, 0x32e

    .line 83
    .line 84
    const-string v1, "SoftKeyDef.kt"

    .line 85
    .line 86
    const-string v3, "com/google/android/libraries/inputmethod/metadata/SoftKeyDef$Builder"

    .line 87
    .line 88
    const-string v4, "mergeStaticActionDef"

    .line 89
    .line 90
    invoke-interface {p0, v3, v4, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    check-cast p0, Lxhd;

    .line 95
    .line 96
    const-string v0, "Failed to statically merge action def: %s into existing action def: %s"

    .line 97
    .line 98
    invoke-interface {p0, v0, p1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    :cond_5
    :goto_0
    return-void
.end method

.method public final r(Ljava/util/List;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lqgs;->q(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    return-void
.end method

.method public final s()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lqgs;->a:I

    .line 3
    .line 4
    iget-object v1, p0, Lqgs;->v:Ljava/util/EnumMap;

    .line 5
    .line 6
    invoke-virtual {v1}, Ljava/util/EnumMap;->clear()V

    .line 7
    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    iput-object v1, p0, Lqgs;->b:Ljava/lang/String;

    .line 11
    .line 12
    iput-object v1, p0, Lqgs;->c:Ljava/lang/String;

    .line 13
    .line 14
    iput v0, p0, Lqgs;->d:I

    .line 15
    .line 16
    iget-object v2, p0, Lqgs;->e:Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 19
    .line 20
    .line 21
    iget-object v2, p0, Lqgs;->f:Lnij;

    .line 22
    .line 23
    invoke-virtual {v2}, Lnij;->d()V

    .line 24
    .line 25
    .line 26
    iget-object v2, p0, Lqgs;->w:Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 29
    .line 30
    .line 31
    iget-object v2, p0, Lqgs;->g:Lnij;

    .line 32
    .line 33
    invoke-virtual {v2}, Lnij;->d()V

    .line 34
    .line 35
    .line 36
    iput v0, p0, Lqgs;->h:I

    .line 37
    .line 38
    const/4 v2, -0x1

    .line 39
    iput v2, p0, Lqgs;->i:I

    .line 40
    .line 41
    iput-boolean v0, p0, Lqgs;->j:Z

    .line 42
    .line 43
    sget-object v2, Lqgu;->c:Lqgu;

    .line 44
    .line 45
    iput-object v2, p0, Lqgs;->k:Lqgu;

    .line 46
    .line 47
    sget-object v2, Lqgv;->e:Lqgv;

    .line 48
    .line 49
    iput-object v2, p0, Lqgs;->l:Lqgv;

    .line 50
    .line 51
    const/high16 v2, 0x3f800000    # 1.0f

    .line 52
    .line 53
    iput v2, p0, Lqgs;->m:F

    .line 54
    .line 55
    iput-object v1, p0, Lqgs;->x:Lwsg;

    .line 56
    .line 57
    sget-object v2, Lski;->a:Lj$/time/Duration;

    .line 58
    .line 59
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 60
    .line 61
    .line 62
    move-result-wide v2

    .line 63
    long-to-int v2, v2

    .line 64
    iput v2, p0, Lqgs;->n:I

    .line 65
    .line 66
    sget-object v2, Lski;->b:Lj$/time/Duration;

    .line 67
    .line 68
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 69
    .line 70
    .line 71
    move-result-wide v2

    .line 72
    long-to-int v2, v2

    .line 73
    iput v2, p0, Lqgs;->o:I

    .line 74
    .line 75
    const/16 v2, 0xff

    .line 76
    .line 77
    iput v2, p0, Lqgs;->p:I

    .line 78
    .line 79
    iput-boolean v0, p0, Lqgs;->r:Z

    .line 80
    .line 81
    iput-boolean v0, p0, Lqgs;->s:Z

    .line 82
    .line 83
    iput-object v1, p0, Lqgs;->t:Ljava/lang/String;

    .line 84
    .line 85
    return-void
.end method

.method public final bridge synthetic t(Ltux;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqgs;->h(Ltux;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final bridge synthetic u()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqgs;->s()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final v(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lqgs;->v:Ljava/util/EnumMap;

    .line 4
    .line 5
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 6
    .line 7
    invoke-interface {p0, v0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final synthetic w(Lwsg;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lqgs;->x:Lwsg;

    .line 2
    .line 3
    return-void
.end method

.method public final x([I[Ljava/lang/Object;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqgs;->e:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-static {v0, p2}, Lzws;->aD(Ljava/util/Collection;[Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lqgs;->f:Lnij;

    .line 10
    .line 11
    invoke-virtual {p0}, Lnij;->d()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, p1}, Lnij;->c([I)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final y([ILjava/util/List;)V
    .locals 2

    .line 1
    const-string v0, "viewIds"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "labels"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lqgs;->w:Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 14
    .line 15
    .line 16
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_1

    .line 25
    .line 26
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Ljava/lang/CharSequence;

    .line 31
    .line 32
    if-nez v1, :cond_0

    .line 33
    .line 34
    const-string v1, ""

    .line 35
    .line 36
    :cond_0
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iget-object p0, p0, Lqgs;->g:Lnij;

    .line 41
    .line 42
    invoke-virtual {p0}, Lnij;->d()V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, p1}, Lnij;->c([I)V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final z(II)V
    .locals 0

    .line 1
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-virtual {p0, p1, p2}, Lqgs;->i(ILjava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
