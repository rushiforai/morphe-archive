.class public Lhda;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/util/regex/Pattern;

.field private static final g:Ljava/util/regex/Pattern;


# instance fields
.field public final c:Lqia;

.field public d:Lqih;

.field public e:Lwyx;

.field public f:Lwyx;

.field private final h:Lscy;

.field private i:Lqhy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/trainingcache/processor/ExpressionTrainingDataMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhda;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "\\/stickers\\/(pack-[^\\/]+)\\/"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lhda;->g:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    const-string v0, "(emojikitchen/.*)\\.png$"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lhda;->b:Ljava/util/regex/Pattern;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Lscy;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lqii;->a:Lqih;

    .line 5
    .line 6
    iput-object v0, p0, Lhda;->d:Lqih;

    .line 7
    .line 8
    sget-object v0, Lxed;->a:Lwyx;

    .line 9
    .line 10
    iput-object v0, p0, Lhda;->e:Lwyx;

    .line 11
    .line 12
    iput-object v0, p0, Lhda;->f:Lwyx;

    .line 13
    .line 14
    new-instance v0, Lhdb;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lhdb;-><init>(Lhda;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lhda;->c:Lqia;

    .line 20
    .line 21
    iput-object p1, p0, Lhda;->h:Lscy;

    .line 22
    .line 23
    return-void
.end method

.method private static e(Ljava/util/List;Laawz;)V
    .locals 4

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/16 v1, 0x28

    .line 6
    .line 7
    if-le v0, v1, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-interface {p0, v0, v1}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move-object v0, p0

    .line 16
    :goto_0
    invoke-virtual {p1}, Laawz;->O()V

    .line 17
    .line 18
    .line 19
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 20
    .line 21
    check-cast v1, Lzkz;

    .line 22
    .line 23
    sget-object v2, Lzkz;->a:Lzkz;

    .line 24
    .line 25
    iget-object v2, v1, Lzkz;->A:Laaxu;

    .line 26
    .line 27
    invoke-interface {v2}, Laaxu;->c()Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-nez v3, :cond_1

    .line 32
    .line 33
    invoke-static {v2}, Laaxe;->E(Laaxu;)Laaxu;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    iput-object v2, v1, Lzkz;->A:Laaxu;

    .line 38
    .line 39
    :cond_1
    iget-object v1, v1, Lzkz;->A:Laaxu;

    .line 40
    .line 41
    invoke-static {v0, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 42
    .line 43
    .line 44
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v0, Lzkz;

    .line 47
    .line 48
    iget v1, v0, Lzkz;->b:I

    .line 49
    .line 50
    const/high16 v2, 0x200000

    .line 51
    .line 52
    and-int/2addr v1, v2

    .line 53
    if-eqz v1, :cond_3

    .line 54
    .line 55
    iget v0, v0, Lzkz;->z:I

    .line 56
    .line 57
    if-ltz v0, :cond_2

    .line 58
    .line 59
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    if-ge v0, v1, :cond_2

    .line 64
    .line 65
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Ljava/lang/String;

    .line 70
    .line 71
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_1

    .line 76
    :cond_2
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_1

    .line 81
    :cond_3
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    :goto_1
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-eqz v0, :cond_4

    .line 90
    .line 91
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 92
    .line 93
    check-cast v0, Lzkz;

    .line 94
    .line 95
    iget v1, v0, Lzkz;->z:I

    .line 96
    .line 97
    iget-object v0, v0, Lzkz;->A:Laaxu;

    .line 98
    .line 99
    invoke-interface {v0}, Laaxu;->size()I

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-lt v1, v0, :cond_4

    .line 104
    .line 105
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    invoke-virtual {p1}, Laawz;->O()V

    .line 110
    .line 111
    .line 112
    iget-object p1, p1, Laawz;->b:Laaxe;

    .line 113
    .line 114
    check-cast p1, Lzkz;

    .line 115
    .line 116
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    iget v0, p1, Lzkz;->b:I

    .line 120
    .line 121
    const/high16 v1, 0x400000

    .line 122
    .line 123
    or-int/2addr v0, v1

    .line 124
    iput v0, p1, Lzkz;->b:I

    .line 125
    .line 126
    check-cast p0, Ljava/lang/String;

    .line 127
    .line 128
    iput-object p0, p1, Lzkz;->B:Ljava/lang/String;

    .line 129
    .line 130
    :cond_4
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Lzkz;)V
    .locals 10

    .line 1
    iget-object v0, p0, Lhda;->i:Lqhy;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    sget-object v1, Lsbl;->P:Lsbl;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    new-array v2, v2, [Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {v0, v1, v2}, Lqhy;->k(Lqic;[Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lhda;->h:Lscy;

    .line 14
    .line 15
    iget-object v1, p0, Lhda;->c:Lqia;

    .line 16
    .line 17
    sget-object v3, Lsac;->d:Lsac;

    .line 18
    .line 19
    invoke-interface {v1}, Lqia;->f()Lj$/time/Instant;

    .line 20
    .line 21
    .line 22
    move-result-object v6

    .line 23
    iget v2, p1, Lzkz;->g:I

    .line 24
    .line 25
    invoke-static {v2}, Lxqo;->b(I)Lxqo;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    if-nez v2, :cond_0

    .line 30
    .line 31
    sget-object v2, Lxqo;->a:Lxqo;

    .line 32
    .line 33
    :cond_0
    sget-object v4, Lxqo;->d:Lxqo;

    .line 34
    .line 35
    if-ne v2, v4, :cond_1

    .line 36
    .line 37
    iget-object p0, p0, Lhda;->d:Lqih;

    .line 38
    .line 39
    invoke-virtual {p0}, Lqih;->a()J

    .line 40
    .line 41
    .line 42
    move-result-wide v1

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    check-cast v1, Lqhj;

    .line 45
    .line 46
    iget-object p0, v1, Lqhj;->e:Lqii;

    .line 47
    .line 48
    sget-object v1, Lsbp;->a:Lsbp;

    .line 49
    .line 50
    invoke-virtual {p0, v1}, Lqii;->a(Lqid;)Lqih;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-virtual {p0}, Lqih;->a()J

    .line 55
    .line 56
    .line 57
    move-result-wide v1

    .line 58
    :goto_0
    move-wide v7, v1

    .line 59
    move-object v2, v0

    .line 60
    check-cast v2, Lsbw;

    .line 61
    .line 62
    const/4 v5, 0x0

    .line 63
    const/4 v9, 0x0

    .line 64
    move-object v4, p1

    .line 65
    invoke-virtual/range {v2 .. v9}, Lsbw;->d(Lrdg;Laayi;Lrdp;Lj$/time/Instant;JLjava/io/File;)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_2
    sget-object p0, Lhda;->a:Lxhg;

    .line 70
    .line 71
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    check-cast p0, Lxhd;

    .line 76
    .line 77
    const/16 p1, 0x186

    .line 78
    .line 79
    const-string v0, "ExpressionTrainingDataMetricsProcessor.java"

    .line 80
    .line 81
    const-string v1, "com/google/android/apps/inputmethod/libs/expression/trainingcache/processor/ExpressionTrainingDataMetricsProcessor"

    .line 82
    .line 83
    const-string v2, "logToNebulaeTrainingCache"

    .line 84
    .line 85
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    check-cast p0, Lxhd;

    .line 90
    .line 91
    const-string p1, "metricsDelegate is not set."

    .line 92
    .line 93
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    :goto_1
    return-void
.end method

.method public final d(Lxqp;ILjava/lang/String;Ljava/lang/String;)Lzkz;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p4

    .line 8
    .line 9
    sget-object v4, Lzkz;->a:Lzkz;

    .line 10
    .line 11
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    iget-object v5, v0, Lhda;->c:Lqia;

    .line 16
    .line 17
    check-cast v5, Lqhj;

    .line 18
    .line 19
    iget-wide v5, v5, Lqhj;->c:J

    .line 20
    .line 21
    invoke-virtual {v4}, Laawz;->O()V

    .line 22
    .line 23
    .line 24
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 25
    .line 26
    check-cast v7, Lzkz;

    .line 27
    .line 28
    iget v8, v7, Lzkz;->b:I

    .line 29
    .line 30
    const/4 v9, 0x1

    .line 31
    or-int/2addr v8, v9

    .line 32
    iput v8, v7, Lzkz;->b:I

    .line 33
    .line 34
    iput-wide v5, v7, Lzkz;->c:J

    .line 35
    .line 36
    invoke-virtual {v4}, Laawz;->O()V

    .line 37
    .line 38
    .line 39
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 40
    .line 41
    check-cast v5, Lzkz;

    .line 42
    .line 43
    invoke-static/range {p3 .. p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    iget v6, v5, Lzkz;->b:I

    .line 47
    .line 48
    const/4 v7, 0x2

    .line 49
    or-int/2addr v6, v7

    .line 50
    iput v6, v5, Lzkz;->b:I

    .line 51
    .line 52
    move-object/from16 v6, p3

    .line 53
    .line 54
    iput-object v6, v5, Lzkz;->d:Ljava/lang/String;

    .line 55
    .line 56
    invoke-virtual {v4}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 60
    .line 61
    check-cast v5, Lzkz;

    .line 62
    .line 63
    add-int/lit8 v6, v2, -0x1

    .line 64
    .line 65
    iput v6, v5, Lzkz;->e:I

    .line 66
    .line 67
    iget v8, v5, Lzkz;->b:I

    .line 68
    .line 69
    const/4 v10, 0x4

    .line 70
    or-int/2addr v8, v10

    .line 71
    iput v8, v5, Lzkz;->b:I

    .line 72
    .line 73
    if-eqz v1, :cond_3

    .line 74
    .line 75
    iget v5, v1, Lxqp;->c:I

    .line 76
    .line 77
    invoke-static {v5}, Laakf;->c(I)I

    .line 78
    .line 79
    .line 80
    move-result v5

    .line 81
    if-nez v5, :cond_0

    .line 82
    .line 83
    move v5, v9

    .line 84
    :cond_0
    invoke-virtual {v4}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v8, v4, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast v8, Lzkz;

    .line 90
    .line 91
    add-int/lit8 v11, v5, -0x1

    .line 92
    .line 93
    iput v11, v8, Lzkz;->f:I

    .line 94
    .line 95
    iget v11, v8, Lzkz;->b:I

    .line 96
    .line 97
    or-int/lit8 v11, v11, 0x8

    .line 98
    .line 99
    iput v11, v8, Lzkz;->b:I

    .line 100
    .line 101
    iget v8, v1, Lxqp;->d:I

    .line 102
    .line 103
    invoke-static {v8}, Lxqo;->b(I)Lxqo;

    .line 104
    .line 105
    .line 106
    move-result-object v8

    .line 107
    if-nez v8, :cond_1

    .line 108
    .line 109
    sget-object v8, Lxqo;->a:Lxqo;

    .line 110
    .line 111
    :cond_1
    invoke-virtual {v4}, Laawz;->O()V

    .line 112
    .line 113
    .line 114
    iget-object v11, v4, Laawz;->b:Laaxe;

    .line 115
    .line 116
    check-cast v11, Lzkz;

    .line 117
    .line 118
    iget v8, v8, Lxqo;->w:I

    .line 119
    .line 120
    iput v8, v11, Lzkz;->g:I

    .line 121
    .line 122
    iget v8, v11, Lzkz;->b:I

    .line 123
    .line 124
    or-int/lit8 v8, v8, 0x10

    .line 125
    .line 126
    iput v8, v11, Lzkz;->b:I

    .line 127
    .line 128
    iget v8, v1, Lxqp;->n:I

    .line 129
    .line 130
    invoke-static {v8}, La;->aG(I)I

    .line 131
    .line 132
    .line 133
    move-result v8

    .line 134
    if-nez v8, :cond_2

    .line 135
    .line 136
    move v8, v9

    .line 137
    :cond_2
    invoke-virtual {v4}, Laawz;->O()V

    .line 138
    .line 139
    .line 140
    iget-object v11, v4, Laawz;->b:Laaxe;

    .line 141
    .line 142
    check-cast v11, Lzkz;

    .line 143
    .line 144
    add-int/lit8 v8, v8, -0x1

    .line 145
    .line 146
    iput v8, v11, Lzkz;->h:I

    .line 147
    .line 148
    iget v8, v11, Lzkz;->b:I

    .line 149
    .line 150
    or-int/lit8 v8, v8, 0x20

    .line 151
    .line 152
    iput v8, v11, Lzkz;->b:I

    .line 153
    .line 154
    goto :goto_0

    .line 155
    :cond_3
    move v5, v9

    .line 156
    :goto_0
    const/4 v12, 0x3

    .line 157
    if-eq v2, v7, :cond_4

    .line 158
    .line 159
    if-eq v2, v12, :cond_4

    .line 160
    .line 161
    move v0, v10

    .line 162
    const/high16 p3, 0x200000

    .line 163
    .line 164
    const/16 v17, 0x400

    .line 165
    .line 166
    goto/16 :goto_4

    .line 167
    .line 168
    :cond_4
    invoke-virtual {v4}, Laawz;->O()V

    .line 169
    .line 170
    .line 171
    iget-object v13, v4, Laawz;->b:Laaxe;

    .line 172
    .line 173
    check-cast v13, Lzkz;

    .line 174
    .line 175
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    iget v14, v13, Lzkz;->b:I

    .line 179
    .line 180
    or-int/lit8 v14, v14, 0x40

    .line 181
    .line 182
    iput v14, v13, Lzkz;->b:I

    .line 183
    .line 184
    iput-object v3, v13, Lzkz;->i:Ljava/lang/String;

    .line 185
    .line 186
    const/16 v13, 0xa

    .line 187
    .line 188
    if-eqz v1, :cond_e

    .line 189
    .line 190
    iget v14, v1, Lxqp;->b:I

    .line 191
    .line 192
    and-int/lit16 v14, v14, 0x80

    .line 193
    .line 194
    if-eqz v14, :cond_e

    .line 195
    .line 196
    iget-object v14, v1, Lxqp;->i:Lxrj;

    .line 197
    .line 198
    if-nez v14, :cond_5

    .line 199
    .line 200
    sget-object v14, Lxrj;->a:Lxrj;

    .line 201
    .line 202
    :cond_5
    iget v15, v14, Lxrj;->b:I

    .line 203
    .line 204
    and-int/lit8 v15, v15, 0x20

    .line 205
    .line 206
    if-eqz v15, :cond_7

    .line 207
    .line 208
    iget v15, v14, Lxrj;->h:I

    .line 209
    .line 210
    invoke-static {v15}, Lxri;->b(I)Lxri;

    .line 211
    .line 212
    .line 213
    move-result-object v15

    .line 214
    if-nez v15, :cond_6

    .line 215
    .line 216
    sget-object v15, Lxri;->a:Lxri;

    .line 217
    .line 218
    :cond_6
    invoke-virtual {v4}, Laawz;->O()V

    .line 219
    .line 220
    .line 221
    const/high16 p3, 0x200000

    .line 222
    .line 223
    iget-object v8, v4, Laawz;->b:Laaxe;

    .line 224
    .line 225
    check-cast v8, Lzkz;

    .line 226
    .line 227
    iget v15, v15, Lxri;->s:I

    .line 228
    .line 229
    iput v15, v8, Lzkz;->j:I

    .line 230
    .line 231
    iget v15, v8, Lzkz;->b:I

    .line 232
    .line 233
    or-int/lit16 v15, v15, 0x80

    .line 234
    .line 235
    iput v15, v8, Lzkz;->b:I

    .line 236
    .line 237
    goto :goto_1

    .line 238
    :cond_7
    const/high16 p3, 0x200000

    .line 239
    .line 240
    :goto_1
    iget v8, v14, Lxrj;->b:I

    .line 241
    .line 242
    and-int/lit16 v8, v8, 0x80

    .line 243
    .line 244
    if-eqz v8, :cond_9

    .line 245
    .line 246
    iget-object v8, v14, Lxrj;->j:Lxuu;

    .line 247
    .line 248
    if-nez v8, :cond_8

    .line 249
    .line 250
    sget-object v8, Lxuu;->a:Lxuu;

    .line 251
    .line 252
    :cond_8
    invoke-virtual {v4}, Laawz;->O()V

    .line 253
    .line 254
    .line 255
    iget-object v15, v4, Laawz;->b:Laaxe;

    .line 256
    .line 257
    check-cast v15, Lzkz;

    .line 258
    .line 259
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    iput-object v8, v15, Lzkz;->t:Lxuu;

    .line 263
    .line 264
    iget v8, v15, Lzkz;->b:I

    .line 265
    .line 266
    const v16, 0x8000

    .line 267
    .line 268
    .line 269
    or-int v8, v8, v16

    .line 270
    .line 271
    iput v8, v15, Lzkz;->b:I

    .line 272
    .line 273
    :cond_9
    iget v8, v14, Lxrj;->b:I

    .line 274
    .line 275
    and-int/lit16 v8, v8, 0x100

    .line 276
    .line 277
    if-eqz v8, :cond_c

    .line 278
    .line 279
    iget-object v8, v14, Lxrj;->k:Ljava/lang/String;

    .line 280
    .line 281
    sget-object v15, Lslv;->a:Lxaf;

    .line 282
    .line 283
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 284
    .line 285
    .line 286
    move-result v15

    .line 287
    const/16 v17, 0x400

    .line 288
    .line 289
    int-to-long v10, v15

    .line 290
    const-wide/16 v18, 0x3

    .line 291
    .line 292
    mul-long v10, v10, v18

    .line 293
    .line 294
    const-wide/16 v18, 0x400

    .line 295
    .line 296
    cmp-long v10, v10, v18

    .line 297
    .line 298
    const/4 v11, 0x0

    .line 299
    if-lez v10, :cond_a

    .line 300
    .line 301
    sget-object v10, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 302
    .line 303
    invoke-virtual {v10}, Ljava/nio/charset/Charset;->newEncoder()Ljava/nio/charset/CharsetEncoder;

    .line 304
    .line 305
    .line 306
    move-result-object v10

    .line 307
    sget-object v15, Ljava/nio/charset/CodingErrorAction;->REPLACE:Ljava/nio/charset/CodingErrorAction;

    .line 308
    .line 309
    invoke-virtual {v10, v15}, Ljava/nio/charset/CharsetEncoder;->onMalformedInput(Ljava/nio/charset/CodingErrorAction;)Ljava/nio/charset/CharsetEncoder;

    .line 310
    .line 311
    .line 312
    move-result-object v10

    .line 313
    sget-object v15, Ljava/nio/charset/CodingErrorAction;->REPLACE:Ljava/nio/charset/CodingErrorAction;

    .line 314
    .line 315
    invoke-virtual {v10, v15}, Ljava/nio/charset/CharsetEncoder;->onUnmappableCharacter(Ljava/nio/charset/CodingErrorAction;)Ljava/nio/charset/CharsetEncoder;

    .line 316
    .line 317
    .line 318
    move-result-object v10

    .line 319
    sget-object v15, Lslv;->c:[B

    .line 320
    .line 321
    invoke-virtual {v10, v15}, Ljava/nio/charset/CharsetEncoder;->replaceWith([B)Ljava/nio/charset/CharsetEncoder;

    .line 322
    .line 323
    .line 324
    move-result-object v10

    .line 325
    invoke-static/range {v17 .. v17}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 326
    .line 327
    .line 328
    move-result-object v15

    .line 329
    invoke-static {v8}, Ljava/nio/CharBuffer;->wrap(Ljava/lang/CharSequence;)Ljava/nio/CharBuffer;

    .line 330
    .line 331
    .line 332
    move-result-object v8

    .line 333
    invoke-virtual {v10, v8, v15, v9}, Ljava/nio/charset/CharsetEncoder;->encode(Ljava/nio/CharBuffer;Ljava/nio/ByteBuffer;Z)Ljava/nio/charset/CoderResult;

    .line 334
    .line 335
    .line 336
    new-instance v8, Ljava/lang/String;

    .line 337
    .line 338
    invoke-virtual {v15}, Ljava/nio/ByteBuffer;->array()[B

    .line 339
    .line 340
    .line 341
    move-result-object v10

    .line 342
    invoke-virtual {v15}, Ljava/nio/ByteBuffer;->position()I

    .line 343
    .line 344
    .line 345
    move-result v15

    .line 346
    sget-object v9, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 347
    .line 348
    invoke-direct {v8, v10, v11, v15, v9}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 349
    .line 350
    .line 351
    :cond_a
    invoke-virtual {v4}, Laawz;->O()V

    .line 352
    .line 353
    .line 354
    iget-object v9, v4, Laawz;->b:Laaxe;

    .line 355
    .line 356
    check-cast v9, Lzkz;

    .line 357
    .line 358
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    iget v10, v9, Lzkz;->b:I

    .line 362
    .line 363
    const/high16 v15, 0x80000

    .line 364
    .line 365
    or-int/2addr v10, v15

    .line 366
    iput v10, v9, Lzkz;->b:I

    .line 367
    .line 368
    iput-object v8, v9, Lzkz;->x:Ljava/lang/String;

    .line 369
    .line 370
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 371
    .line 372
    .line 373
    move-result v8

    .line 374
    iget-object v9, v14, Lxrj;->k:Ljava/lang/String;

    .line 375
    .line 376
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 377
    .line 378
    .line 379
    move-result v9

    .line 380
    if-eq v8, v9, :cond_b

    .line 381
    .line 382
    const/4 v11, 0x1

    .line 383
    :cond_b
    invoke-virtual {v4}, Laawz;->O()V

    .line 384
    .line 385
    .line 386
    iget-object v8, v4, Laawz;->b:Laaxe;

    .line 387
    .line 388
    check-cast v8, Lzkz;

    .line 389
    .line 390
    iget v9, v8, Lzkz;->b:I

    .line 391
    .line 392
    const/high16 v10, 0x100000

    .line 393
    .line 394
    or-int/2addr v9, v10

    .line 395
    iput v9, v8, Lzkz;->b:I

    .line 396
    .line 397
    iput-boolean v11, v8, Lzkz;->y:Z

    .line 398
    .line 399
    goto :goto_2

    .line 400
    :cond_c
    const/16 v17, 0x400

    .line 401
    .line 402
    :goto_2
    if-eq v5, v7, :cond_d

    .line 403
    .line 404
    if-eq v5, v13, :cond_d

    .line 405
    .line 406
    if-ne v5, v12, :cond_f

    .line 407
    .line 408
    move v5, v12

    .line 409
    :cond_d
    iget v8, v14, Lxrj;->c:I

    .line 410
    .line 411
    invoke-virtual {v4}, Laawz;->O()V

    .line 412
    .line 413
    .line 414
    iget-object v9, v4, Laawz;->b:Laaxe;

    .line 415
    .line 416
    check-cast v9, Lzkz;

    .line 417
    .line 418
    iget v10, v9, Lzkz;->b:I

    .line 419
    .line 420
    or-int v10, v10, p3

    .line 421
    .line 422
    iput v10, v9, Lzkz;->b:I

    .line 423
    .line 424
    iput v8, v9, Lzkz;->z:I

    .line 425
    .line 426
    goto :goto_3

    .line 427
    :cond_e
    const/high16 p3, 0x200000

    .line 428
    .line 429
    const/16 v17, 0x400

    .line 430
    .line 431
    :cond_f
    :goto_3
    sget-object v8, Lhce;->a:Lomh;

    .line 432
    .line 433
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 434
    .line 435
    .line 436
    move-result-object v8

    .line 437
    check-cast v8, Ljava/lang/Boolean;

    .line 438
    .line 439
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 440
    .line 441
    .line 442
    move-result v8

    .line 443
    if-eqz v8, :cond_14

    .line 444
    .line 445
    if-ne v2, v12, :cond_10

    .line 446
    .line 447
    iget-object v8, v0, Lhda;->e:Lwyx;

    .line 448
    .line 449
    invoke-static {v8, v4}, Lhda;->e(Ljava/util/List;Laawz;)V

    .line 450
    .line 451
    .line 452
    :cond_10
    if-ne v2, v7, :cond_14

    .line 453
    .line 454
    if-eq v5, v7, :cond_11

    .line 455
    .line 456
    if-ne v5, v13, :cond_14

    .line 457
    .line 458
    :cond_11
    if-eqz v1, :cond_14

    .line 459
    .line 460
    iget-object v5, v1, Lxqp;->i:Lxrj;

    .line 461
    .line 462
    if-nez v5, :cond_12

    .line 463
    .line 464
    sget-object v5, Lxrj;->a:Lxrj;

    .line 465
    .line 466
    :cond_12
    iget v5, v5, Lxrj;->h:I

    .line 467
    .line 468
    invoke-static {v5}, Lxri;->b(I)Lxri;

    .line 469
    .line 470
    .line 471
    move-result-object v5

    .line 472
    if-nez v5, :cond_13

    .line 473
    .line 474
    sget-object v5, Lxri;->a:Lxri;

    .line 475
    .line 476
    :cond_13
    sget-object v8, Lxri;->h:Lxri;

    .line 477
    .line 478
    if-ne v5, v8, :cond_14

    .line 479
    .line 480
    iget-object v0, v0, Lhda;->f:Lwyx;

    .line 481
    .line 482
    invoke-static {v0, v4}, Lhda;->e(Ljava/util/List;Laawz;)V

    .line 483
    .line 484
    .line 485
    :cond_14
    const/4 v0, 0x4

    .line 486
    :goto_4
    if-ne v2, v0, :cond_17

    .line 487
    .line 488
    iget-object v0, v1, Lxqp;->m:Lxui;

    .line 489
    .line 490
    if-nez v0, :cond_15

    .line 491
    .line 492
    sget-object v0, Lxui;->a:Lxui;

    .line 493
    .line 494
    :cond_15
    iget v0, v0, Lxui;->b:I

    .line 495
    .line 496
    and-int/2addr v0, v7

    .line 497
    if-eqz v0, :cond_17

    .line 498
    .line 499
    iget-object v0, v1, Lxqp;->m:Lxui;

    .line 500
    .line 501
    if-nez v0, :cond_16

    .line 502
    .line 503
    sget-object v0, Lxui;->a:Lxui;

    .line 504
    .line 505
    :cond_16
    iget v0, v0, Lxui;->d:I

    .line 506
    .line 507
    invoke-virtual {v4}, Laawz;->O()V

    .line 508
    .line 509
    .line 510
    iget-object v1, v4, Laawz;->b:Laaxe;

    .line 511
    .line 512
    check-cast v1, Lzkz;

    .line 513
    .line 514
    iget v2, v1, Lzkz;->b:I

    .line 515
    .line 516
    or-int v2, v2, p3

    .line 517
    .line 518
    iput v2, v1, Lzkz;->b:I

    .line 519
    .line 520
    iput v0, v1, Lzkz;->z:I

    .line 521
    .line 522
    :cond_17
    const/4 v0, 0x1

    .line 523
    if-eq v6, v0, :cond_19

    .line 524
    .line 525
    if-eq v6, v12, :cond_18

    .line 526
    .line 527
    const/4 v0, 0x4

    .line 528
    if-ne v6, v0, :cond_1b

    .line 529
    .line 530
    invoke-virtual {v4}, Laawz;->O()V

    .line 531
    .line 532
    .line 533
    iget-object v0, v4, Laawz;->b:Laaxe;

    .line 534
    .line 535
    check-cast v0, Lzkz;

    .line 536
    .line 537
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 538
    .line 539
    .line 540
    iget v1, v0, Lzkz;->b:I

    .line 541
    .line 542
    move/from16 v2, v17

    .line 543
    .line 544
    or-int/2addr v1, v2

    .line 545
    iput v1, v0, Lzkz;->b:I

    .line 546
    .line 547
    iput-object v3, v0, Lzkz;->m:Ljava/lang/String;

    .line 548
    .line 549
    goto :goto_6

    .line 550
    :cond_18
    invoke-virtual {v4}, Laawz;->O()V

    .line 551
    .line 552
    .line 553
    iget-object v0, v4, Laawz;->b:Laaxe;

    .line 554
    .line 555
    check-cast v0, Lzkz;

    .line 556
    .line 557
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 558
    .line 559
    .line 560
    iget v1, v0, Lzkz;->b:I

    .line 561
    .line 562
    or-int/lit16 v1, v1, 0x200

    .line 563
    .line 564
    iput v1, v0, Lzkz;->b:I

    .line 565
    .line 566
    iput-object v3, v0, Lzkz;->l:Ljava/lang/String;

    .line 567
    .line 568
    goto :goto_6

    .line 569
    :cond_19
    sget-object v0, Lhda;->g:Ljava/util/regex/Pattern;

    .line 570
    .line 571
    invoke-virtual {v0, v3}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 572
    .line 573
    .line 574
    move-result-object v0

    .line 575
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    .line 576
    .line 577
    .line 578
    move-result v1

    .line 579
    if-eqz v1, :cond_1a

    .line 580
    .line 581
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->groupCount()I

    .line 582
    .line 583
    .line 584
    move-result v1

    .line 585
    if-lez v1, :cond_1a

    .line 586
    .line 587
    const/4 v1, 0x1

    .line 588
    invoke-virtual {v0, v1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 589
    .line 590
    .line 591
    move-result-object v0

    .line 592
    goto :goto_5

    .line 593
    :cond_1a
    const-string v0, ""

    .line 594
    .line 595
    :goto_5
    invoke-virtual {v4}, Laawz;->O()V

    .line 596
    .line 597
    .line 598
    iget-object v1, v4, Laawz;->b:Laaxe;

    .line 599
    .line 600
    check-cast v1, Lzkz;

    .line 601
    .line 602
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 603
    .line 604
    .line 605
    iget v2, v1, Lzkz;->b:I

    .line 606
    .line 607
    or-int/lit16 v2, v2, 0x100

    .line 608
    .line 609
    iput v2, v1, Lzkz;->b:I

    .line 610
    .line 611
    iput-object v0, v1, Lzkz;->k:Ljava/lang/String;

    .line 612
    .line 613
    :cond_1b
    :goto_6
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 614
    .line 615
    .line 616
    move-result-object v0

    .line 617
    check-cast v0, Lzkz;

    .line 618
    .line 619
    return-object v0
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 1

    .line 1
    sget-object v0, Lrjb;->b:Lqpc;

    .line 2
    .line 3
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lhda;->c:Lqia;

    .line 10
    .line 11
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final g(Lqhy;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhda;->i:Lqhy;

    .line 2
    .line 3
    return-void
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
    sget-object p0, Lhdb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method
