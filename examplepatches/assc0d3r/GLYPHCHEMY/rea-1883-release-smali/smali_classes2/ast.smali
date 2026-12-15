.class public final Last;
.super Lasn;
.source "PG"


# instance fields
.field public final j:Ljava/lang/StringBuilder;

.field public k:Z

.field public final l:Ljava/util/List;

.field private m:Z

.field private final n:Lmqe;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lasn;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmqe;

    .line 5
    .line 6
    invoke-direct {v0}, Lmqe;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Last;->n:Lmqe;

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    iput-boolean v0, p0, Last;->m:Z

    .line 13
    .line 14
    new-instance v0, Ljava/lang/StringBuilder;

    .line 15
    .line 16
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Last;->j:Ljava/lang/StringBuilder;

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    iput-boolean v0, p0, Last;->k:Z

    .line 23
    .line 24
    new-instance v0, Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Last;->l:Ljava/util/List;

    .line 30
    .line 31
    return-void
.end method


# virtual methods
.method public final a()Lasu;
    .locals 11

    .line 1
    iget-boolean v0, p0, Last;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    iget-object v0, p0, Last;->a:Ljava/util/Set;

    .line 6
    .line 7
    new-instance v2, Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Last;->n:Lmqe;

    .line 13
    .line 14
    iget-boolean v0, v0, Lmqe;->a:Z

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    new-instance v0, Lagm;

    .line 19
    .line 20
    const/4 v1, 0x5

    .line 21
    invoke-direct {v0, v1}, Lagm;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-static {v2, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    iget v0, p0, Last;->g:I

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    const/4 v3, 0x2

    .line 31
    const/4 v4, 0x0

    .line 32
    if-ne v0, v1, :cond_5

    .line 33
    .line 34
    iget-object v0, p0, Last;->i:Lrdr;

    .line 35
    .line 36
    invoke-interface {v2}, Ljava/util/Collection;->size()I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-ne v1, v3, :cond_5

    .line 41
    .line 42
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-nez v1, :cond_5

    .line 47
    .line 48
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v5

    .line 56
    if-eqz v5, :cond_5

    .line 57
    .line 58
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v5

    .line 62
    check-cast v5, Lass;

    .line 63
    .line 64
    iget-object v5, v5, Lass;->a:Lard;

    .line 65
    .line 66
    const-string v6, "getSurface(...)"

    .line 67
    .line 68
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-static {v5}, Laus;->n(Lard;)Z

    .line 72
    .line 73
    .line 74
    move-result v5

    .line 75
    if-eqz v5, :cond_4

    .line 76
    .line 77
    iget-object v1, v0, Lrdr;->e:Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 80
    .line 81
    .line 82
    move-result v5

    .line 83
    if-nez v5, :cond_1

    .line 84
    .line 85
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 90
    .line 91
    .line 92
    move-result v5

    .line 93
    if-eqz v5, :cond_1

    .line 94
    .line 95
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    check-cast v5, Lard;

    .line 100
    .line 101
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    invoke-static {v5}, Laus;->n(Lard;)Z

    .line 105
    .line 106
    .line 107
    move-result v5

    .line 108
    if-nez v5, :cond_5

    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_1
    invoke-virtual {v0}, Lrdr;->f()Landroid/util/Range;

    .line 112
    .line 113
    .line 114
    move-result-object v1

    .line 115
    if-eqz v1, :cond_5

    .line 116
    .line 117
    invoke-virtual {v1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 118
    .line 119
    .line 120
    move-result-object v5

    .line 121
    check-cast v5, Ljava/lang/Number;

    .line 122
    .line 123
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 124
    .line 125
    .line 126
    move-result v5

    .line 127
    const/16 v6, 0x78

    .line 128
    .line 129
    if-lt v5, v6, :cond_2

    .line 130
    .line 131
    invoke-virtual {v1}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 132
    .line 133
    .line 134
    move-result-object v5

    .line 135
    invoke-virtual {v1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    invoke-static {v5, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    move-result v5

    .line 143
    if-nez v5, :cond_3

    .line 144
    .line 145
    :cond_2
    move-object v1, v4

    .line 146
    :cond_3
    if-eqz v1, :cond_5

    .line 147
    .line 148
    new-instance v5, Landroid/util/Range;

    .line 149
    .line 150
    const/16 v6, 0x1e

    .line 151
    .line 152
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 153
    .line 154
    .line 155
    move-result-object v6

    .line 156
    invoke-virtual {v1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 157
    .line 158
    .line 159
    move-result-object v7

    .line 160
    invoke-direct {v5, v6, v7}, Landroid/util/Range;-><init>(Ljava/lang/Comparable;Ljava/lang/Comparable;)V

    .line 161
    .line 162
    .line 163
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    invoke-virtual {v5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    const-string v1, "HighSpeedFpsModifier"

    .line 170
    .line 171
    const/4 v6, 0x3

    .line 172
    invoke-static {v1, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 173
    .line 174
    .line 175
    invoke-virtual {v0, v5}, Lrdr;->m(Landroid/util/Range;)V

    .line 176
    .line 177
    .line 178
    goto :goto_2

    .line 179
    :cond_4
    goto :goto_0

    .line 180
    :cond_5
    :goto_2
    iget-object v0, p0, Last;->l:Ljava/util/List;

    .line 181
    .line 182
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    if-nez v0, :cond_6

    .line 187
    .line 188
    new-instance v4, Lamt;

    .line 189
    .line 190
    invoke-direct {v4, p0, v3}, Lamt;-><init>(Ljava/lang/Object;I)V

    .line 191
    .line 192
    .line 193
    :cond_6
    move-object v7, v4

    .line 194
    iget-object v0, p0, Last;->b:Ljava/util/List;

    .line 195
    .line 196
    new-instance v1, Lasu;

    .line 197
    .line 198
    new-instance v3, Ljava/util/ArrayList;

    .line 199
    .line 200
    invoke-direct {v3, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 201
    .line 202
    .line 203
    iget-object v0, p0, Last;->c:Ljava/util/List;

    .line 204
    .line 205
    new-instance v4, Ljava/util/ArrayList;

    .line 206
    .line 207
    invoke-direct {v4, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 208
    .line 209
    .line 210
    iget-object v0, p0, Last;->d:Ljava/util/List;

    .line 211
    .line 212
    new-instance v5, Ljava/util/ArrayList;

    .line 213
    .line 214
    invoke-direct {v5, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 215
    .line 216
    .line 217
    iget-object v0, p0, Last;->i:Lrdr;

    .line 218
    .line 219
    invoke-virtual {v0}, Lrdr;->g()Laqv;

    .line 220
    .line 221
    .line 222
    move-result-object v6

    .line 223
    iget-object v8, p0, Last;->f:Landroid/hardware/camera2/params/InputConfiguration;

    .line 224
    .line 225
    iget v9, p0, Last;->g:I

    .line 226
    .line 227
    iget-object v10, p0, Last;->h:Lass;

    .line 228
    .line 229
    invoke-direct/range {v1 .. v10}, Lasu;-><init>(Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Laqv;Lasp;Landroid/hardware/camera2/params/InputConfiguration;ILass;)V

    .line 230
    .line 231
    .line 232
    return-object v1

    .line 233
    :cond_7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 234
    .line 235
    const-string v0, "Unsupported session configuration combination"

    .line 236
    .line 237
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    throw p0
.end method

.method public final q(Lasu;)V
    .locals 9

    .line 1
    iget-object v0, p1, Lasu;->g:Laqv;

    .line 2
    .line 3
    iget v1, v0, Laqv;->f:I

    .line 4
    .line 5
    const/4 v2, -0x1

    .line 6
    if-eq v1, v2, :cond_0

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    iput-boolean v2, p0, Last;->k:Z

    .line 10
    .line 11
    iget-object v2, p0, Last;->i:Lrdr;

    .line 12
    .line 13
    iget v3, v2, Lrdr;->b:I

    .line 14
    .line 15
    invoke-static {v1, v3}, Lasu;->a(II)I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    iput v1, v2, Lrdr;->b:I

    .line 20
    .line 21
    :cond_0
    invoke-virtual {v0}, Laqv;->c()Landroid/util/Range;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    sget-object v2, Lasz;->a:Landroid/util/Range;

    .line 26
    .line 27
    invoke-virtual {v1, v2}, Landroid/util/Range;->equals(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    const-string v4, "ValidatingBuilder"

    .line 32
    .line 33
    const/4 v5, 0x0

    .line 34
    if-nez v3, :cond_2

    .line 35
    .line 36
    iget-object v3, p0, Last;->i:Lrdr;

    .line 37
    .line 38
    invoke-virtual {v3}, Lrdr;->f()Landroid/util/Range;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    invoke-virtual {v6, v2}, Landroid/util/Range;->equals(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    if-eqz v2, :cond_1

    .line 47
    .line 48
    invoke-virtual {v3, v1}, Lrdr;->m(Landroid/util/Range;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    invoke-virtual {v3}, Lrdr;->f()Landroid/util/Range;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    invoke-virtual {v2, v1}, Landroid/util/Range;->equals(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-nez v2, :cond_2

    .line 61
    .line 62
    iput-boolean v5, p0, Last;->m:Z

    .line 63
    .line 64
    new-instance v2, Ljava/lang/StringBuilder;

    .line 65
    .line 66
    const-string v6, "Different ExpectedFrameRateRange values; current = "

    .line 67
    .line 68
    invoke-direct {v2, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v3}, Lrdr;->f()Landroid/util/Range;

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    const-string v3, ", new = "

    .line 79
    .line 80
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-static {v4, v1}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    iget-object v2, p0, Last;->j:Ljava/lang/StringBuilder;

    .line 94
    .line 95
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    :cond_2
    :goto_0
    invoke-virtual {v0}, Laqv;->a()I

    .line 99
    .line 100
    .line 101
    move-result v1

    .line 102
    if-eqz v1, :cond_3

    .line 103
    .line 104
    iget-object v2, p0, Last;->i:Lrdr;

    .line 105
    .line 106
    invoke-virtual {v2, v1}, Lrdr;->o(I)V

    .line 107
    .line 108
    .line 109
    :cond_3
    invoke-virtual {v0}, Laqv;->b()I

    .line 110
    .line 111
    .line 112
    move-result v1

    .line 113
    if-eqz v1, :cond_4

    .line 114
    .line 115
    iget-object v2, p0, Last;->i:Lrdr;

    .line 116
    .line 117
    invoke-virtual {v2, v1}, Lrdr;->p(I)V

    .line 118
    .line 119
    .line 120
    :cond_4
    iget-object v1, v0, Laqv;->h:Latg;

    .line 121
    .line 122
    iget-object v2, p0, Last;->i:Lrdr;

    .line 123
    .line 124
    invoke-virtual {v2, v1}, Lrdr;->i(Latg;)V

    .line 125
    .line 126
    .line 127
    iget-object v1, p0, Last;->b:Ljava/util/List;

    .line 128
    .line 129
    iget-object v3, p1, Lasu;->c:Ljava/util/List;

    .line 130
    .line 131
    invoke-interface {v1, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 132
    .line 133
    .line 134
    iget-object v1, p0, Last;->c:Ljava/util/List;

    .line 135
    .line 136
    iget-object v3, p1, Lasu;->d:Ljava/util/List;

    .line 137
    .line 138
    invoke-interface {v1, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 139
    .line 140
    .line 141
    invoke-virtual {p1}, Lasu;->f()Ljava/util/List;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    invoke-virtual {v2, v1}, Lrdr;->h(Ljava/util/Collection;)V

    .line 146
    .line 147
    .line 148
    iget-object v1, p0, Last;->d:Ljava/util/List;

    .line 149
    .line 150
    iget-object v3, p1, Lasu;->e:Ljava/util/List;

    .line 151
    .line 152
    invoke-interface {v1, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 153
    .line 154
    .line 155
    iget-object v1, p1, Lasu;->f:Lasp;

    .line 156
    .line 157
    if-eqz v1, :cond_5

    .line 158
    .line 159
    iget-object v3, p0, Last;->l:Ljava/util/List;

    .line 160
    .line 161
    invoke-interface {v3, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 162
    .line 163
    .line 164
    :cond_5
    iget-object v1, p1, Lasu;->i:Landroid/hardware/camera2/params/InputConfiguration;

    .line 165
    .line 166
    if-eqz v1, :cond_6

    .line 167
    .line 168
    iput-object v1, p0, Last;->f:Landroid/hardware/camera2/params/InputConfiguration;

    .line 169
    .line 170
    :cond_6
    iget-object v1, p0, Last;->a:Ljava/util/Set;

    .line 171
    .line 172
    iget-object v3, p1, Lasu;->a:Ljava/util/List;

    .line 173
    .line 174
    invoke-interface {v1, v3}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 175
    .line 176
    .line 177
    iget-object v3, v2, Lrdr;->e:Ljava/lang/Object;

    .line 178
    .line 179
    invoke-virtual {v0}, Laqv;->d()Ljava/util/List;

    .line 180
    .line 181
    .line 182
    move-result-object v6

    .line 183
    invoke-interface {v3, v6}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 184
    .line 185
    .line 186
    new-instance v6, Ljava/util/ArrayList;

    .line 187
    .line 188
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 189
    .line 190
    .line 191
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 192
    .line 193
    .line 194
    move-result-object v1

    .line 195
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 196
    .line 197
    .line 198
    move-result v7

    .line 199
    if-eqz v7, :cond_8

    .line 200
    .line 201
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v7

    .line 205
    check-cast v7, Lass;

    .line 206
    .line 207
    iget-object v8, v7, Lass;->a:Lard;

    .line 208
    .line 209
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 210
    .line 211
    .line 212
    iget-object v7, v7, Lass;->b:Ljava/util/List;

    .line 213
    .line 214
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 215
    .line 216
    .line 217
    move-result-object v7

    .line 218
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 219
    .line 220
    .line 221
    move-result v8

    .line 222
    if-eqz v8, :cond_7

    .line 223
    .line 224
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v8

    .line 228
    check-cast v8, Lard;

    .line 229
    .line 230
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    goto :goto_2

    .line 234
    :cond_7
    goto :goto_1

    .line 235
    :cond_8
    invoke-interface {v6, v3}, Ljava/util/List;->containsAll(Ljava/util/Collection;)Z

    .line 236
    .line 237
    .line 238
    move-result v1

    .line 239
    const/4 v3, 0x3

    .line 240
    if-nez v1, :cond_9

    .line 241
    .line 242
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 243
    .line 244
    .line 245
    iput-boolean v5, p0, Last;->m:Z

    .line 246
    .line 247
    iget-object v1, p0, Last;->j:Ljava/lang/StringBuilder;

    .line 248
    .line 249
    const-string v6, "Invalid configuration due to capture request surfaces are not a subset of surfaces"

    .line 250
    .line 251
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 252
    .line 253
    .line 254
    :cond_9
    iget v1, p1, Lasu;->h:I

    .line 255
    .line 256
    iget v6, p0, Last;->g:I

    .line 257
    .line 258
    if-eq v1, v6, :cond_a

    .line 259
    .line 260
    if-eqz v1, :cond_a

    .line 261
    .line 262
    if-eqz v6, :cond_a

    .line 263
    .line 264
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 265
    .line 266
    .line 267
    iput-boolean v5, p0, Last;->m:Z

    .line 268
    .line 269
    iget-object v1, p0, Last;->j:Ljava/lang/StringBuilder;

    .line 270
    .line 271
    const-string v6, "Invalid configuration due to that two non-default session types are set"

    .line 272
    .line 273
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 274
    .line 275
    .line 276
    goto :goto_3

    .line 277
    :cond_a
    if-eqz v1, :cond_b

    .line 278
    .line 279
    iput v1, p0, Last;->g:I

    .line 280
    .line 281
    :cond_b
    :goto_3
    iget-object p1, p1, Lasu;->b:Lass;

    .line 282
    .line 283
    if-eqz p1, :cond_d

    .line 284
    .line 285
    iget-object v1, p0, Last;->h:Lass;

    .line 286
    .line 287
    if-eq v1, p1, :cond_c

    .line 288
    .line 289
    if-eqz v1, :cond_c

    .line 290
    .line 291
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 292
    .line 293
    .line 294
    iput-boolean v5, p0, Last;->m:Z

    .line 295
    .line 296
    iget-object p0, p0, Last;->j:Ljava/lang/StringBuilder;

    .line 297
    .line 298
    const-string p1, "Invalid configuration due to that two different postview output configs are set"

    .line 299
    .line 300
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 301
    .line 302
    .line 303
    goto :goto_4

    .line 304
    :cond_c
    iput-object p1, p0, Last;->h:Lass;

    .line 305
    .line 306
    :cond_d
    :goto_4
    iget-object p0, v0, Laqv;->e:Laqz;

    .line 307
    .line 308
    invoke-virtual {v2, p0}, Lrdr;->k(Laqz;)V

    .line 309
    .line 310
    .line 311
    return-void
.end method

.method public final r()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Last;->k:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Last;->m:Z

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method
