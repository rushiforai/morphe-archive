.class public final Lqgw;
.super Lqdy;
.source "PG"

# interfaces
.implements Lqgt;
.implements Lqem;
.implements Ltuw;


# instance fields
.field public final c:Ljava/util/ArrayList;

.field public d:Lwsg;

.field public e:I

.field public f:I

.field private final g:Lqgs;

.field private final h:Lqdx;

.field private final i:Lqdx;

.field private final j:Ljava/util/ArrayList;

.field private final k:Ljava/util/ArrayList;

.field private final l:Ljava/util/ArrayList;

.field private final m:Ljava/util/ArrayList;

.field private final n:Lqdv;

.field private final o:Lqdo;

.field private final p:Lqdq;

.field private final q:Lqdq;

.field private final r:Lqds;

.field private final s:Lqds;

.field private final t:Lqds;

.field private final v:Lqdr;

.field private final w:Lqds;

.field private final x:Lqdo;

.field private final y:Lqdo;

.field private z:Ljava/util/List;


# direct methods
.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-direct {p0}, Lqdy;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lqgs;

    .line 5
    .line 6
    invoke-direct {v0}, Lqgs;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqgw;->g:Lqgs;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lqgw;->c:Ljava/util/ArrayList;

    .line 17
    .line 18
    new-instance v0, Lqdx;

    .line 19
    .line 20
    invoke-direct {v0}, Lqdx;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lqgw;->h:Lqdx;

    .line 24
    .line 25
    new-instance v0, Lqdx;

    .line 26
    .line 27
    invoke-direct {v0}, Lqdx;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lqgw;->i:Lqdx;

    .line 31
    .line 32
    new-instance v0, Ljava/util/ArrayList;

    .line 33
    .line 34
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object v0, p0, Lqgw;->j:Ljava/util/ArrayList;

    .line 38
    .line 39
    new-instance v0, Ljava/util/ArrayList;

    .line 40
    .line 41
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 42
    .line 43
    .line 44
    iput-object v0, p0, Lqgw;->k:Ljava/util/ArrayList;

    .line 45
    .line 46
    new-instance v0, Ljava/util/ArrayList;

    .line 47
    .line 48
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 49
    .line 50
    .line 51
    iput-object v0, p0, Lqgw;->l:Ljava/util/ArrayList;

    .line 52
    .line 53
    new-instance v0, Ljava/util/ArrayList;

    .line 54
    .line 55
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 56
    .line 57
    .line 58
    iput-object v0, p0, Lqgw;->m:Ljava/util/ArrayList;

    .line 59
    .line 60
    new-instance v0, Lqdv;

    .line 61
    .line 62
    invoke-direct {v0}, Lqdv;-><init>()V

    .line 63
    .line 64
    .line 65
    iput-object v0, p0, Lqgw;->n:Lqdv;

    .line 66
    .line 67
    new-instance v0, Lqdo;

    .line 68
    .line 69
    const/4 v1, 0x0

    .line 70
    invoke-direct {v0, v1}, Lqdo;-><init>(Z)V

    .line 71
    .line 72
    .line 73
    iput-object v0, p0, Lqgw;->o:Lqdo;

    .line 74
    .line 75
    new-instance v0, Lqdq;

    .line 76
    .line 77
    sget-object v2, Lqgu;->c:Lqgu;

    .line 78
    .line 79
    invoke-direct {v0, v2}, Lqdq;-><init>(Ljava/lang/Enum;)V

    .line 80
    .line 81
    .line 82
    iput-object v0, p0, Lqgw;->p:Lqdq;

    .line 83
    .line 84
    new-instance v0, Lqdq;

    .line 85
    .line 86
    sget-object v2, Lqgv;->c:Lqgv;

    .line 87
    .line 88
    invoke-direct {v0, v2}, Lqdq;-><init>(Ljava/lang/Enum;)V

    .line 89
    .line 90
    .line 91
    iput-object v0, p0, Lqgw;->q:Lqdq;

    .line 92
    .line 93
    new-instance v0, Lqds;

    .line 94
    .line 95
    sget-object v2, Lski;->a:Lj$/time/Duration;

    .line 96
    .line 97
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 98
    .line 99
    .line 100
    move-result-wide v2

    .line 101
    long-to-int v2, v2

    .line 102
    invoke-direct {v0, v2}, Lqds;-><init>(I)V

    .line 103
    .line 104
    .line 105
    iput-object v0, p0, Lqgw;->r:Lqds;

    .line 106
    .line 107
    new-instance v0, Lqds;

    .line 108
    .line 109
    sget-object v2, Lski;->b:Lj$/time/Duration;

    .line 110
    .line 111
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 112
    .line 113
    .line 114
    move-result-wide v2

    .line 115
    long-to-int v2, v2

    .line 116
    invoke-direct {v0, v2}, Lqds;-><init>(I)V

    .line 117
    .line 118
    .line 119
    iput-object v0, p0, Lqgw;->s:Lqds;

    .line 120
    .line 121
    new-instance v0, Lqds;

    .line 122
    .line 123
    const/4 v2, -0x1

    .line 124
    invoke-direct {v0, v2}, Lqds;-><init>(I)V

    .line 125
    .line 126
    .line 127
    iput-object v0, p0, Lqgw;->t:Lqds;

    .line 128
    .line 129
    new-instance v0, Lqdr;

    .line 130
    .line 131
    invoke-direct {v0}, Lqdr;-><init>()V

    .line 132
    .line 133
    .line 134
    iput-object v0, p0, Lqgw;->v:Lqdr;

    .line 135
    .line 136
    new-instance v0, Lqds;

    .line 137
    .line 138
    const/16 v2, 0xff

    .line 139
    .line 140
    invoke-direct {v0, v2}, Lqds;-><init>(I)V

    .line 141
    .line 142
    .line 143
    iput-object v0, p0, Lqgw;->w:Lqds;

    .line 144
    .line 145
    new-instance v0, Lqdo;

    .line 146
    .line 147
    invoke-direct {v0, v1}, Lqdo;-><init>(Z)V

    .line 148
    .line 149
    .line 150
    iput-object v0, p0, Lqgw;->x:Lqdo;

    .line 151
    .line 152
    new-instance v0, Lqdo;

    .line 153
    .line 154
    invoke-direct {v0, v1}, Lqdo;-><init>(Z)V

    .line 155
    .line 156
    .line 157
    iput-object v0, p0, Lqgw;->y:Lqdo;

    .line 158
    .line 159
    return-void
.end method


# virtual methods
.method public final bridge synthetic A(F)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqgw;->k(F)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final a(Ltux;)V
    .locals 14

    .line 1
    invoke-static {p1, p0}, Lqen;->a(Ltux;Lqem;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_8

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
    if-eqz v0, :cond_9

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
    if-eq v2, v3, :cond_7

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
    const/4 v6, 0x0

    .line 31
    const-string v7, "getAttributeSet(...)"

    .line 32
    .line 33
    if-eq v2, v3, :cond_3

    .line 34
    .line 35
    const v3, 0x61f7ef4    # 2.9997847E-35f

    .line 36
    .line 37
    .line 38
    if-ne v2, v3, :cond_9

    .line 39
    .line 40
    const-string v2, "label"

    .line 41
    .line 42
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    if-eqz v2, :cond_9

    .line 47
    .line 48
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 49
    .line 50
    .line 51
    move-result-object v10

    .line 52
    invoke-static {v10, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    iget-object v9, p1, Ltux;->b:Landroid/content/Context;

    .line 56
    .line 57
    invoke-interface {v10}, Landroid/util/AttributeSet;->getAttributeCount()I

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    move v0, v1

    .line 62
    move v11, v0

    .line 63
    :goto_0
    if-ge v11, p1, :cond_2

    .line 64
    .line 65
    invoke-interface {v10, v11}, Landroid/util/AttributeSet;->getAttributeName(I)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    invoke-static {v5, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    if-eqz v3, :cond_0

    .line 74
    .line 75
    invoke-interface {v10, v11, v1}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    goto :goto_1

    .line 80
    :cond_0
    invoke-static {v4, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    if-eqz v2, :cond_1

    .line 85
    .line 86
    new-instance v12, Lqdx;

    .line 87
    .line 88
    invoke-direct {v12}, Lqdx;-><init>()V

    .line 89
    .line 90
    .line 91
    const/4 v13, 0x0

    .line 92
    move-object v8, p0

    .line 93
    invoke-virtual/range {v8 .. v13}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 94
    .line 95
    .line 96
    move-object v6, v12

    .line 97
    goto :goto_2

    .line 98
    :cond_1
    :goto_1
    move-object v8, p0

    .line 99
    :goto_2
    add-int/lit8 v11, v11, 0x1

    .line 100
    .line 101
    move-object p0, v8

    .line 102
    goto :goto_0

    .line 103
    :cond_2
    move-object v8, p0

    .line 104
    if-eqz v0, :cond_8

    .line 105
    .line 106
    if-eqz v6, :cond_8

    .line 107
    .line 108
    iget-object p0, v8, Lqgw;->m:Ljava/util/ArrayList;

    .line 109
    .line 110
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    iget-object p0, v8, Lqgw;->l:Ljava/util/ArrayList;

    .line 118
    .line 119
    invoke-virtual {p0, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 120
    .line 121
    .line 122
    goto :goto_5

    .line 123
    :cond_3
    move-object v8, p0

    .line 124
    const-string p0, "icon"

    .line 125
    .line 126
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    move-result p0

    .line 130
    if-eqz p0, :cond_9

    .line 131
    .line 132
    move-object p0, v6

    .line 133
    move-object v6, v8

    .line 134
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 135
    .line 136
    .line 137
    move-result-object v8

    .line 138
    invoke-static {v8, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    iget-object v7, p1, Ltux;->b:Landroid/content/Context;

    .line 142
    .line 143
    invoke-interface {v8}, Landroid/util/AttributeSet;->getAttributeCount()I

    .line 144
    .line 145
    .line 146
    move-result p1

    .line 147
    move v0, v1

    .line 148
    move v9, v0

    .line 149
    :goto_3
    if-ge v9, p1, :cond_6

    .line 150
    .line 151
    invoke-interface {v8, v9}, Landroid/util/AttributeSet;->getAttributeName(I)Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    invoke-static {v5, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result v3

    .line 159
    if-eqz v3, :cond_4

    .line 160
    .line 161
    invoke-interface {v8, v9, v1}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 162
    .line 163
    .line 164
    move-result v0

    .line 165
    goto :goto_4

    .line 166
    :cond_4
    invoke-static {v4, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    move-result v2

    .line 170
    if-eqz v2, :cond_5

    .line 171
    .line 172
    new-instance v10, Lqdv;

    .line 173
    .line 174
    invoke-direct {v10}, Lqdv;-><init>()V

    .line 175
    .line 176
    .line 177
    const/4 v11, 0x0

    .line 178
    invoke-virtual/range {v6 .. v11}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 179
    .line 180
    .line 181
    move-object p0, v10

    .line 182
    :cond_5
    :goto_4
    add-int/lit8 v9, v9, 0x1

    .line 183
    .line 184
    goto :goto_3

    .line 185
    :cond_6
    if-eqz v0, :cond_8

    .line 186
    .line 187
    if-eqz p0, :cond_8

    .line 188
    .line 189
    iget-object p1, v6, Lqgw;->k:Ljava/util/ArrayList;

    .line 190
    .line 191
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    invoke-virtual {p1, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    iget-object p1, v6, Lqgw;->j:Ljava/util/ArrayList;

    .line 199
    .line 200
    invoke-virtual {p1, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 201
    .line 202
    .line 203
    goto :goto_5

    .line 204
    :cond_7
    move-object v6, p0

    .line 205
    const-string p0, "action"

    .line 206
    .line 207
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 208
    .line 209
    .line 210
    move-result p0

    .line 211
    if-eqz p0, :cond_9

    .line 212
    .line 213
    new-instance p0, Lqeb;

    .line 214
    .line 215
    invoke-direct {p0}, Lqeb;-><init>()V

    .line 216
    .line 217
    .line 218
    iget-object v0, v6, Lqgw;->g:Lqgs;

    .line 219
    .line 220
    iget-object v0, v0, Lqgs;->q:Lqej;

    .line 221
    .line 222
    invoke-virtual {p0, v0}, Lqeb;->g(Lqej;)V

    .line 223
    .line 224
    .line 225
    iget-object v0, v6, Lqgw;->d:Lwsg;

    .line 226
    .line 227
    iput-object v0, p0, Lqeb;->t:Lwsg;

    .line 228
    .line 229
    invoke-virtual {p0, p1}, Lqeb;->f(Ltux;)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 233
    .line 234
    .line 235
    iget-object p1, v6, Lqgw;->c:Ljava/util/ArrayList;

    .line 236
    .line 237
    invoke-virtual {p1, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 238
    .line 239
    .line 240
    :cond_8
    :goto_5
    return-void

    .line 241
    :cond_9
    new-array p0, v1, [Ljava/lang/Object;

    .line 242
    .line 243
    const-string v1, "Unexpected xml node:"

    .line 244
    .line 245
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    throw p0
.end method

.method public final bridge synthetic d()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqgw;->f()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final f()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    .locals 7

    .line 1
    iget-object v0, p0, Lqgw;->w:Lqds;

    .line 2
    .line 3
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Ljava/lang/Number;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    iget-object v1, p0, Lqgw;->g:Lqgs;

    .line 12
    .line 13
    iput v0, v1, Lqgs;->p:I

    .line 14
    .line 15
    iget-object v0, p0, Lqgw;->h:Lqdx;

    .line 16
    .line 17
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v0, Ljava/lang/String;

    .line 20
    .line 21
    iput-object v0, v1, Lqgs;->b:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v0, p0, Lqgw;->i:Lqdx;

    .line 24
    .line 25
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v0, Ljava/lang/String;

    .line 28
    .line 29
    iput-object v0, v1, Lqgs;->c:Ljava/lang/String;

    .line 30
    .line 31
    iget-object v0, p0, Lqgw;->n:Lqdv;

    .line 32
    .line 33
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v0, Ljava/lang/Number;

    .line 36
    .line 37
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    iput v0, v1, Lqgs;->h:I

    .line 42
    .line 43
    iget-object v0, p0, Lqgw;->t:Lqds;

    .line 44
    .line 45
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast v0, Ljava/lang/Number;

    .line 48
    .line 49
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    iput v0, v1, Lqgs;->i:I

    .line 54
    .line 55
    iget-object v0, p0, Lqgw;->o:Lqdo;

    .line 56
    .line 57
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v0, Ljava/lang/Boolean;

    .line 60
    .line 61
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    iput-boolean v0, v1, Lqgs;->j:Z

    .line 66
    .line 67
    iget-object v0, p0, Lqgw;->p:Lqdq;

    .line 68
    .line 69
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast v0, Lqgu;

    .line 72
    .line 73
    iput-object v0, v1, Lqgs;->k:Lqgu;

    .line 74
    .line 75
    iget-object v0, p0, Lqgw;->q:Lqdq;

    .line 76
    .line 77
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v0, Lqgv;

    .line 80
    .line 81
    iput-object v0, v1, Lqgs;->l:Lqgv;

    .line 82
    .line 83
    iget-object v0, p0, Lqgw;->v:Lqdr;

    .line 84
    .line 85
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast v0, Ljava/lang/Number;

    .line 88
    .line 89
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    iput v0, v1, Lqgs;->m:F

    .line 94
    .line 95
    iget-object v0, p0, Lqgw;->r:Lqds;

    .line 96
    .line 97
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast v0, Ljava/lang/Number;

    .line 100
    .line 101
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    iput v0, v1, Lqgs;->n:I

    .line 106
    .line 107
    iget-object v0, p0, Lqgw;->s:Lqds;

    .line 108
    .line 109
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v0, Ljava/lang/Number;

    .line 112
    .line 113
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 114
    .line 115
    .line 116
    move-result v0

    .line 117
    iput v0, v1, Lqgs;->o:I

    .line 118
    .line 119
    iget-object v0, p0, Lqgw;->x:Lqdo;

    .line 120
    .line 121
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast v0, Ljava/lang/Boolean;

    .line 124
    .line 125
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    iput-boolean v0, v1, Lqgs;->r:Z

    .line 130
    .line 131
    iget-object v0, p0, Lqgw;->y:Lqdo;

    .line 132
    .line 133
    iget-object v0, v0, Lqdm;->a:Ljava/lang/Object;

    .line 134
    .line 135
    check-cast v0, Ljava/lang/Boolean;

    .line 136
    .line 137
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    iput-boolean v0, v1, Lqgs;->s:Z

    .line 142
    .line 143
    invoke-virtual {v1}, Lqgs;->k()V

    .line 144
    .line 145
    .line 146
    iget-object v0, p0, Lqgw;->c:Ljava/util/ArrayList;

    .line 147
    .line 148
    invoke-virtual {v0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    const-string v2, "iterator(...)"

    .line 153
    .line 154
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 158
    .line 159
    .line 160
    move-result v2

    .line 161
    if-eqz v2, :cond_3

    .line 162
    .line 163
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v2

    .line 167
    const-string v3, "next(...)"

    .line 168
    .line 169
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    check-cast v2, Lqeb;

    .line 173
    .line 174
    iget-object v3, v2, Lqeb;->c:Lqea;

    .line 175
    .line 176
    invoke-virtual {v3}, Lqea;->m()V

    .line 177
    .line 178
    .line 179
    iget-object v4, v2, Lqeb;->d:Lqdq;

    .line 180
    .line 181
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 182
    .line 183
    check-cast v4, Lqdz;

    .line 184
    .line 185
    iput-object v4, v3, Lqea;->a:Lqdz;

    .line 186
    .line 187
    iget-object v4, v2, Lqeb;->e:Lqdt;

    .line 188
    .line 189
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast v4, [I

    .line 192
    .line 193
    iget-object v5, v2, Lqeb;->f:Lqdp;

    .line 194
    .line 195
    iget-object v5, v5, Lqdm;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast v5, [Lqex;

    .line 198
    .line 199
    iget-object v6, v2, Lqeb;->g:Lqdw;

    .line 200
    .line 201
    iget-object v6, v6, Lqdm;->a:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast v6, [Ljava/lang/Object;

    .line 204
    .line 205
    invoke-virtual {v3, v4, v5, v6}, Lqea;->p([I[Lqex;[Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    iget-object v4, v2, Lqeb;->h:Lqdw;

    .line 209
    .line 210
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 211
    .line 212
    check-cast v4, [Ljava/lang/Object;

    .line 213
    .line 214
    if-nez v4, :cond_0

    .line 215
    .line 216
    const-string v5, "<this>"

    .line 217
    .line 218
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    :cond_0
    invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 222
    .line 223
    .line 224
    move-result-object v4

    .line 225
    const-string v5, "asList(...)"

    .line 226
    .line 227
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v3, v4}, Lqea;->s(Ljava/util/List;)V

    .line 231
    .line 232
    .line 233
    iget-object v4, v2, Lqeb;->i:Lqdu;

    .line 234
    .line 235
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 236
    .line 237
    check-cast v4, [I

    .line 238
    .line 239
    if-nez v4, :cond_1

    .line 240
    .line 241
    const-string v5, "<set-?>"

    .line 242
    .line 243
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    :cond_1
    iput-object v4, v3, Lqea;->c:[I

    .line 247
    .line 248
    iget-object v4, v2, Lqeb;->j:Lqdo;

    .line 249
    .line 250
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 251
    .line 252
    check-cast v4, Ljava/lang/Boolean;

    .line 253
    .line 254
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 255
    .line 256
    .line 257
    move-result v4

    .line 258
    iput-boolean v4, v3, Lqea;->d:Z

    .line 259
    .line 260
    iget-object v4, v2, Lqeb;->k:Lqdo;

    .line 261
    .line 262
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast v4, Ljava/lang/Boolean;

    .line 265
    .line 266
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 267
    .line 268
    .line 269
    move-result v4

    .line 270
    iput-boolean v4, v3, Lqea;->e:Z

    .line 271
    .line 272
    iget-object v4, v2, Lqeb;->l:Lqdv;

    .line 273
    .line 274
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 275
    .line 276
    check-cast v4, Ljava/lang/Number;

    .line 277
    .line 278
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 279
    .line 280
    .line 281
    move-result v4

    .line 282
    iput v4, v3, Lqea;->f:I

    .line 283
    .line 284
    iget-object v4, v2, Lqeb;->m:Lqdo;

    .line 285
    .line 286
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast v4, Ljava/lang/Boolean;

    .line 289
    .line 290
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 291
    .line 292
    .line 293
    move-result v4

    .line 294
    iput-boolean v4, v3, Lqea;->g:Z

    .line 295
    .line 296
    iget-object v4, v2, Lqeb;->n:Lqdo;

    .line 297
    .line 298
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 299
    .line 300
    check-cast v4, Ljava/lang/Boolean;

    .line 301
    .line 302
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 303
    .line 304
    .line 305
    move-result v4

    .line 306
    iput-boolean v4, v3, Lqea;->h:Z

    .line 307
    .line 308
    iget-object v4, v2, Lqeb;->o:Lqdo;

    .line 309
    .line 310
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 311
    .line 312
    check-cast v4, Ljava/lang/Boolean;

    .line 313
    .line 314
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 315
    .line 316
    .line 317
    move-result v4

    .line 318
    iput-boolean v4, v3, Lqea;->i:Z

    .line 319
    .line 320
    iget-object v4, v2, Lqeb;->p:Lqds;

    .line 321
    .line 322
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 323
    .line 324
    check-cast v4, Ljava/lang/Number;

    .line 325
    .line 326
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 327
    .line 328
    .line 329
    move-result v4

    .line 330
    iput v4, v3, Lqea;->j:I

    .line 331
    .line 332
    iget-object v4, v2, Lqeb;->q:Lqds;

    .line 333
    .line 334
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 335
    .line 336
    check-cast v4, Ljava/lang/Number;

    .line 337
    .line 338
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 339
    .line 340
    .line 341
    move-result v4

    .line 342
    iput v4, v3, Lqea;->k:I

    .line 343
    .line 344
    iget-object v4, v2, Lqeb;->r:Lqdx;

    .line 345
    .line 346
    iget-object v4, v4, Lqdm;->a:Ljava/lang/Object;

    .line 347
    .line 348
    check-cast v4, Ljava/lang/String;

    .line 349
    .line 350
    iput-object v4, v3, Lqea;->l:Ljava/lang/String;

    .line 351
    .line 352
    iget-object v2, v2, Lqeb;->s:Lqdo;

    .line 353
    .line 354
    iget-object v2, v2, Lqdm;->a:Ljava/lang/Object;

    .line 355
    .line 356
    check-cast v2, Ljava/lang/Boolean;

    .line 357
    .line 358
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 359
    .line 360
    .line 361
    move-result v2

    .line 362
    iput-boolean v2, v3, Lqea;->n:Z

    .line 363
    .line 364
    invoke-virtual {v3}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 365
    .line 366
    .line 367
    move-result-object v2

    .line 368
    if-eqz v2, :cond_2

    .line 369
    .line 370
    invoke-virtual {v1, v2}, Lqgs;->q(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 371
    .line 372
    .line 373
    :cond_2
    goto/16 :goto_0

    .line 374
    .line 375
    :cond_3
    invoke-virtual {v1}, Lqgs;->l()V

    .line 376
    .line 377
    .line 378
    iget-object v0, p0, Lqgw;->l:Ljava/util/ArrayList;

    .line 379
    .line 380
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 381
    .line 382
    .line 383
    move-result v2

    .line 384
    const/4 v3, 0x0

    .line 385
    move v4, v3

    .line 386
    :goto_1
    const-string v5, "get(...)"

    .line 387
    .line 388
    if-ge v4, v2, :cond_4

    .line 389
    .line 390
    iget-object v6, p0, Lqgw;->m:Ljava/util/ArrayList;

    .line 391
    .line 392
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v6

    .line 396
    invoke-static {v6, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 397
    .line 398
    .line 399
    check-cast v6, Ljava/lang/Number;

    .line 400
    .line 401
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 402
    .line 403
    .line 404
    move-result v5

    .line 405
    invoke-virtual {v0, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object v6

    .line 409
    check-cast v6, Lqdx;

    .line 410
    .line 411
    iget-object v6, v6, Lqdm;->a:Ljava/lang/Object;

    .line 412
    .line 413
    check-cast v6, Ljava/lang/CharSequence;

    .line 414
    .line 415
    invoke-virtual {v1, v5, v6}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 416
    .line 417
    .line 418
    add-int/lit8 v4, v4, 0x1

    .line 419
    .line 420
    goto :goto_1

    .line 421
    :cond_4
    iget-object v0, v1, Lqgs;->e:Ljava/util/ArrayList;

    .line 422
    .line 423
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 424
    .line 425
    .line 426
    iget-object v0, v1, Lqgs;->f:Lnij;

    .line 427
    .line 428
    invoke-virtual {v0}, Lnij;->d()V

    .line 429
    .line 430
    .line 431
    iget-object v0, p0, Lqgw;->j:Ljava/util/ArrayList;

    .line 432
    .line 433
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 434
    .line 435
    .line 436
    move-result v2

    .line 437
    :goto_2
    if-ge v3, v2, :cond_5

    .line 438
    .line 439
    iget-object v4, p0, Lqgw;->k:Ljava/util/ArrayList;

    .line 440
    .line 441
    invoke-virtual {v4, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    move-result-object v4

    .line 445
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 446
    .line 447
    .line 448
    check-cast v4, Ljava/lang/Number;

    .line 449
    .line 450
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 451
    .line 452
    .line 453
    move-result v4

    .line 454
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 455
    .line 456
    .line 457
    move-result-object v6

    .line 458
    check-cast v6, Lqdv;

    .line 459
    .line 460
    iget-object v6, v6, Lqdm;->a:Ljava/lang/Object;

    .line 461
    .line 462
    check-cast v6, Ljava/lang/Number;

    .line 463
    .line 464
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 465
    .line 466
    .line 467
    move-result v6

    .line 468
    invoke-virtual {v1, v4, v6}, Lqgs;->z(II)V

    .line 469
    .line 470
    .line 471
    add-int/lit8 v3, v3, 0x1

    .line 472
    .line 473
    goto :goto_2

    .line 474
    :cond_5
    iget-object p0, p0, Lqgw;->z:Ljava/util/List;

    .line 475
    .line 476
    if-eqz p0, :cond_8

    .line 477
    .line 478
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 479
    .line 480
    .line 481
    move-result-object p0

    .line 482
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 483
    .line 484
    .line 485
    move-result v0

    .line 486
    if-eqz v0, :cond_8

    .line 487
    .line 488
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    if-nez v0, :cond_6

    .line 493
    .line 494
    const-string v2, "null cannot be cast to non-null type android.util.AttributeSet"

    .line 495
    .line 496
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 497
    .line 498
    .line 499
    :cond_6
    check-cast v0, Landroid/util/AttributeSet;

    .line 500
    .line 501
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 502
    .line 503
    .line 504
    move-result-object v2

    .line 505
    if-nez v2, :cond_7

    .line 506
    .line 507
    const-string v3, "null cannot be cast to non-null type kotlin.Int"

    .line 508
    .line 509
    invoke-static {v3}, Lacyo;->h(Ljava/lang/String;)V

    .line 510
    .line 511
    .line 512
    :cond_7
    check-cast v2, Ljava/lang/Integer;

    .line 513
    .line 514
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 515
    .line 516
    .line 517
    move-result v2

    .line 518
    invoke-virtual {v1, v0, v2}, Lqgs;->e(Landroid/util/AttributeSet;I)V

    .line 519
    .line 520
    .line 521
    goto :goto_3

    .line 522
    :cond_8
    invoke-virtual {v1}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 523
    .line 524
    .line 525
    move-result-object p0

    .line 526
    return-object p0
.end method

.method public final g(Lqej;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lqgw;->g:Lqgs;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lqgs;->f(Lqej;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lqgw;->c:Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    const-string v0, "iterator(...)"

    .line 13
    .line 14
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const-string v1, "next(...)"

    .line 28
    .line 29
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    check-cast v0, Lqeb;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lqeb;->g(Lqej;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    return-void
.end method

.method public final h(Ltux;)V
    .locals 8

    .line 1
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 2
    .line 3
    .line 4
    move-result-object v2

    .line 5
    const-string v0, "getAttributeSet(...)"

    .line 6
    .line 7
    invoke-static {v2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v2}, Landroid/util/AttributeSet;->getAttributeCount()I

    .line 11
    .line 12
    .line 13
    move-result v6

    .line 14
    const/4 v7, 0x0

    .line 15
    move v3, v7

    .line 16
    :goto_0
    if-ge v3, v6, :cond_2

    .line 17
    .line 18
    invoke-interface {v2, v3}, Landroid/util/AttributeSet;->getAttributeName(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    iget-object v1, p1, Ltux;->b:Landroid/content/Context;

    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    sparse-switch v4, :sswitch_data_0

    .line 31
    .line 32
    .line 33
    goto/16 :goto_2

    .line 34
    .line 35
    :sswitch_0
    const-string v4, "long_press_delay"

    .line 36
    .line 37
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_1

    .line 42
    .line 43
    iget-object v4, p0, Lqgw;->t:Lqds;

    .line 44
    .line 45
    const/4 v5, 0x0

    .line 46
    move-object v0, p0

    .line 47
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 48
    .line 49
    .line 50
    goto/16 :goto_1

    .line 51
    .line 52
    :sswitch_1
    const-string v4, "popup_timing"

    .line 53
    .line 54
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    if-eqz v4, :cond_1

    .line 59
    .line 60
    iget-object v4, p0, Lqgw;->p:Lqdq;

    .line 61
    .line 62
    const/4 v5, 0x0

    .line 63
    move-object v0, p0

    .line 64
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 65
    .line 66
    .line 67
    goto/16 :goto_1

    .line 68
    .line 69
    :sswitch_2
    const-string v4, "enable_slide_actions_in_a11y_mode"

    .line 70
    .line 71
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    if-eqz v4, :cond_1

    .line 76
    .line 77
    iget-object v4, p0, Lqgw;->y:Lqdo;

    .line 78
    .line 79
    const/4 v5, 0x0

    .line 80
    move-object v0, p0

    .line 81
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 82
    .line 83
    .line 84
    goto/16 :goto_1

    .line 85
    .line 86
    :sswitch_3
    const-string v4, "touch_action_repeat_interval"

    .line 87
    .line 88
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    if-eqz v4, :cond_1

    .line 93
    .line 94
    iget-object v4, p0, Lqgw;->r:Lqds;

    .line 95
    .line 96
    const/4 v5, 0x0

    .line 97
    move-object v0, p0

    .line 98
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 99
    .line 100
    .line 101
    goto/16 :goto_1

    .line 102
    .line 103
    :sswitch_4
    const-string v4, "additional_content_description"

    .line 104
    .line 105
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    move-result v4

    .line 109
    if-eqz v4, :cond_1

    .line 110
    .line 111
    iget-object v4, p0, Lqgw;->i:Lqdx;

    .line 112
    .line 113
    const/4 v5, 0x0

    .line 114
    move-object v0, p0

    .line 115
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 116
    .line 117
    .line 118
    goto/16 :goto_1

    .line 119
    .line 120
    :sswitch_5
    const-string v4, "touch_action_repeat_start_delay"

    .line 121
    .line 122
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result v4

    .line 126
    if-eqz v4, :cond_1

    .line 127
    .line 128
    iget-object v4, p0, Lqgw;->s:Lqds;

    .line 129
    .line 130
    const/4 v5, 0x0

    .line 131
    move-object v0, p0

    .line 132
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 133
    .line 134
    .line 135
    goto/16 :goto_1

    .line 136
    .line 137
    :sswitch_6
    const-string v4, "alpha"

    .line 138
    .line 139
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    move-result v4

    .line 143
    if-eqz v4, :cond_1

    .line 144
    .line 145
    iget-object v4, p0, Lqgw;->w:Lqds;

    .line 146
    .line 147
    const/4 v5, 0x0

    .line 148
    move-object v0, p0

    .line 149
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 150
    .line 151
    .line 152
    goto/16 :goto_1

    .line 153
    .line 154
    :sswitch_7
    const-string v4, "multi_touch"

    .line 155
    .line 156
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    if-eqz v4, :cond_1

    .line 161
    .line 162
    iget-object v4, p0, Lqgw;->o:Lqdo;

    .line 163
    .line 164
    const/4 v5, 0x0

    .line 165
    move-object v0, p0

    .line 166
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 167
    .line 168
    .line 169
    goto/16 :goto_1

    .line 170
    .line 171
    :sswitch_8
    const-string v4, "span"

    .line 172
    .line 173
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 174
    .line 175
    .line 176
    move-result v4

    .line 177
    if-eqz v4, :cond_1

    .line 178
    .line 179
    iget-object v4, p0, Lqgw;->v:Lqdr;

    .line 180
    .line 181
    const/4 v5, 0x0

    .line 182
    move-object v0, p0

    .line 183
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 184
    .line 185
    .line 186
    goto :goto_1

    .line 187
    :sswitch_9
    const-string v1, "id"

    .line 188
    .line 189
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 190
    .line 191
    .line 192
    move-result v1

    .line 193
    if-eqz v1, :cond_1

    .line 194
    .line 195
    goto :goto_1

    .line 196
    :sswitch_a
    const-string v4, "disable_lift_to_tap"

    .line 197
    .line 198
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    move-result v4

    .line 202
    if-eqz v4, :cond_1

    .line 203
    .line 204
    iget-object v4, p0, Lqgw;->x:Lqdo;

    .line 205
    .line 206
    const/4 v5, 0x0

    .line 207
    move-object v0, p0

    .line 208
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 209
    .line 210
    .line 211
    goto :goto_1

    .line 212
    :sswitch_b
    const-string v4, "layout"

    .line 213
    .line 214
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result v4

    .line 218
    if-eqz v4, :cond_1

    .line 219
    .line 220
    invoke-interface {v2, v3, v7}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 221
    .line 222
    .line 223
    move-result v0

    .line 224
    iget-object v4, p0, Lqgw;->n:Lqdv;

    .line 225
    .line 226
    if-eqz v0, :cond_0

    .line 227
    .line 228
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 229
    .line 230
    .line 231
    move-result-object v0

    .line 232
    iput-object v0, v4, Lqdm;->a:Ljava/lang/Object;

    .line 233
    .line 234
    goto :goto_1

    .line 235
    :cond_0
    const/4 v5, 0x0

    .line 236
    move-object v0, p0

    .line 237
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 238
    .line 239
    .line 240
    goto :goto_1

    .line 241
    :sswitch_c
    const-string v4, "content_description"

    .line 242
    .line 243
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 244
    .line 245
    .line 246
    move-result v4

    .line 247
    if-eqz v4, :cond_1

    .line 248
    .line 249
    iget-object v4, p0, Lqgw;->h:Lqdx;

    .line 250
    .line 251
    const/4 v5, 0x0

    .line 252
    move-object v0, p0

    .line 253
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 254
    .line 255
    .line 256
    goto :goto_1

    .line 257
    :sswitch_d
    const-string v4, "slide_sensitivity"

    .line 258
    .line 259
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 260
    .line 261
    .line 262
    move-result v4

    .line 263
    if-eqz v4, :cond_1

    .line 264
    .line 265
    iget-object v4, p0, Lqgw;->q:Lqdq;

    .line 266
    .line 267
    const/4 v5, 0x0

    .line 268
    move-object v0, p0

    .line 269
    invoke-virtual/range {v0 .. v5}, Lqdy;->b(Landroid/content/Context;Landroid/util/AttributeSet;ILqdn;Lwsg;)V

    .line 270
    .line 271
    .line 272
    :goto_1
    add-int/lit8 v3, v3, 0x1

    .line 273
    .line 274
    goto/16 :goto_0

    .line 275
    .line 276
    :cond_1
    :goto_2
    new-array p0, v7, [Ljava/lang/Object;

    .line 277
    .line 278
    const-string v1, "Unexpected attribute: "

    .line 279
    .line 280
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    throw p0

    .line 293
    :cond_2
    return-void

    .line 294
    nop

    .line 295
    :sswitch_data_0
    .sparse-switch
        -0x6e4446ef -> :sswitch_d
        -0x5466d6ca -> :sswitch_c
        -0x422504d6 -> :sswitch_b
        -0x1b47f744 -> :sswitch_a
        0xd1b -> :sswitch_9
        0x35f74a -> :sswitch_8
        0x4f988b9 -> :sswitch_7
        0x589b15e -> :sswitch_6
        0xca1e26b -> :sswitch_5
        0x16aa151e -> :sswitch_4
        0x6044f7e0 -> :sswitch_3
        0x651a129c -> :sswitch_2
        0x702aa33d -> :sswitch_1
        0x7fc08d44 -> :sswitch_0
    .end sparse-switch
.end method

.method public final i(Ltux;)V
    .locals 9

    .line 1
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 2
    .line 3
    .line 4
    move-result-object v2

    .line 5
    const-string v0, "getAttributeSet(...)"

    .line 6
    .line 7
    invoke-static {v2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-interface {v2, v0}, Landroid/util/AttributeSet;->getIdAttributeResourceValue(I)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    iget-object v3, p0, Lqgw;->g:Lqgs;

    .line 16
    .line 17
    iput v1, v3, Lqgs;->a:I

    .line 18
    .line 19
    invoke-interface {v2}, Landroid/util/AttributeSet;->getAttributeCount()I

    .line 20
    .line 21
    .line 22
    move-result v6

    .line 23
    iget-object v1, p1, Ltux;->b:Landroid/content/Context;

    .line 24
    .line 25
    move v4, v0

    .line 26
    :goto_0
    if-ge v4, v6, :cond_4

    .line 27
    .line 28
    invoke-interface {v2, v4}, Landroid/util/AttributeSet;->getAttributeName(I)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    const-string v0, "id"

    .line 33
    .line 34
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-nez v0, :cond_2

    .line 39
    .line 40
    const-string v0, "template_id"

    .line 41
    .line 42
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-nez v0, :cond_2

    .line 47
    .line 48
    :try_start_0
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object v5, p0, Lqgw;->d:Lwsg;

    .line 52
    .line 53
    move-object v0, p0

    .line 54
    invoke-virtual/range {v0 .. v5}, Lqdy;->B(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;ILwsg;)Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    move-object v7, v0

    .line 59
    iget-object v0, v7, Lqgw;->c:Ljava/util/ArrayList;

    .line 60
    .line 61
    invoke-virtual {v0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 62
    .line 63
    .line 64
    move-result-object v8

    .line 65
    const-string v0, "iterator(...)"

    .line 66
    .line 67
    invoke-static {v8, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    :goto_1
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-eqz v0, :cond_0

    .line 75
    .line 76
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    const-string v5, "next(...)"

    .line 81
    .line 82
    invoke-static {v0, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    check-cast v0, Lqeb;

    .line 86
    .line 87
    iget-object v5, v7, Lqgw;->d:Lwsg;

    .line 88
    .line 89
    invoke-virtual/range {v0 .. v5}, Lqdy;->B(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;ILwsg;)Z

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    or-int/2addr p0, v0

    .line 94
    goto :goto_1

    .line 95
    :cond_0
    if-nez p0, :cond_3

    .line 96
    .line 97
    iget-object p0, v7, Lqgw;->z:Ljava/util/List;

    .line 98
    .line 99
    if-nez p0, :cond_1

    .line 100
    .line 101
    new-instance p0, Ljava/util/ArrayList;

    .line 102
    .line 103
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 104
    .line 105
    .line 106
    iput-object p0, v7, Lqgw;->z:Ljava/util/List;

    .line 107
    .line 108
    :cond_1
    iget-object p0, v7, Lqgw;->z:Ljava/util/List;

    .line 109
    .line 110
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    invoke-interface {p0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    iget-object p0, v7, Lqgw;->z:Ljava/util/List;

    .line 117
    .line 118
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_0

    .line 126
    .line 127
    .line 128
    goto :goto_2

    .line 129
    :catch_0
    move-exception v0

    .line 130
    move-object p0, v0

    .line 131
    invoke-virtual {p0}, Lorg/xmlpull/v1/XmlPullParserException;->getMessage()Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    invoke-virtual {p1, p0}, Ltux;->e(Ljava/lang/String;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    throw p0

    .line 140
    :cond_2
    move-object v7, p0

    .line 141
    :cond_3
    :goto_2
    add-int/lit8 v4, v4, 0x1

    .line 142
    .line 143
    move-object p0, v7

    .line 144
    goto :goto_0

    .line 145
    :cond_4
    return-void
.end method

.method public final j()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqgw;->g:Lqgs;

    .line 2
    .line 3
    invoke-virtual {v0}, Lqgs;->s()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lqdy;->c()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lqgw;->c:Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lqeb;

    .line 26
    .line 27
    invoke-virtual {v1}, Lqdy;->c()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 v0, 0x0

    .line 32
    iput-object v0, p0, Lqgw;->d:Lwsg;

    .line 33
    .line 34
    iput-object v0, p0, Lqgw;->z:Ljava/util/List;

    .line 35
    .line 36
    return-void
.end method

.method public final k(F)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqgw;->v:Lqdr;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iput-object p1, p0, Lqdm;->b:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-virtual {p0}, Lqdm;->d()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final bridge synthetic t(Ltux;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqgw;->i(Ltux;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final bridge synthetic u()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqgw;->j()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic w(Lwsg;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lqgw;->d:Lwsg;

    .line 2
    .line 3
    return-void
.end method
