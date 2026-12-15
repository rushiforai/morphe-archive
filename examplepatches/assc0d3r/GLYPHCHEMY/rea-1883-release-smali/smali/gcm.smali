.class public final Lgcm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public A:I

.field public B:Z

.field public C:Landroid/view/inputmethod/EditorInfo;

.field public D:I

.field public E:I

.field public F:I

.field public final G:Lyay;

.field private H:Lycb;

.field private I:Lycb;

.field private J:Z

.field private K:Z

.field private final L:Lgci;

.field private final M:Lwsj;

.field private N:Lzdz;

.field private O:Z

.field private final P:Ladxy;

.field public final b:Lpac;

.field public final c:Lgcj;

.field public final d:Lycf;

.field public e:Z

.field public f:Z

.field public g:I

.field public h:I

.field public final i:Lgcz;

.field public j:Ljava/util/List;

.field public k:I

.field public l:J

.field public volatile m:J

.field public volatile n:J

.field public o:Z

.field public final p:Lgck;

.field public final q:Lgdh;

.field public r:Z

.field public s:Lxaf;

.field t:Lgcl;

.field u:Lgcl;

.field public v:Z

.field public w:Z

.field public volatile x:J

.field public final y:Landroid/content/Context;

.field public final z:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgcm;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpac;Lgcj;Lycf;Lgci;Lgdh;Lwsj;Ladxy;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lgcz;

    .line 5
    .line 6
    invoke-direct {v0}, Lgcz;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lgcm;->i:Lgcz;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lgcm;->t:Lgcl;

    .line 13
    .line 14
    iput-object v0, p0, Lgcm;->u:Lgcl;

    .line 15
    .line 16
    sget-object v1, Lybx;->a:Lycb;

    .line 17
    .line 18
    iput-object v1, p0, Lgcm;->H:Lycb;

    .line 19
    .line 20
    iput-object v1, p0, Lgcm;->I:Lycb;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    iput-boolean v1, p0, Lgcm;->J:Z

    .line 24
    .line 25
    iput-boolean v1, p0, Lgcm;->K:Z

    .line 26
    .line 27
    iput-boolean v1, p0, Lgcm;->v:Z

    .line 28
    .line 29
    const/4 v2, 0x1

    .line 30
    iput v2, p0, Lgcm;->D:I

    .line 31
    .line 32
    iput-object v0, p0, Lgcm;->N:Lzdz;

    .line 33
    .line 34
    iput v2, p0, Lgcm;->E:I

    .line 35
    .line 36
    iput v2, p0, Lgcm;->F:I

    .line 37
    .line 38
    iput-object p2, p0, Lgcm;->b:Lpac;

    .line 39
    .line 40
    iput-object p3, p0, Lgcm;->c:Lgcj;

    .line 41
    .line 42
    iput-object p6, p0, Lgcm;->q:Lgdh;

    .line 43
    .line 44
    iput-object p1, p0, Lgcm;->y:Landroid/content/Context;

    .line 45
    .line 46
    new-instance p3, Lmi;

    .line 47
    .line 48
    const/16 p6, 0x14

    .line 49
    .line 50
    invoke-direct {p3, p1, p6}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    iput-object p3, p0, Lgcm;->z:Ljava/lang/Runnable;

    .line 54
    .line 55
    new-instance p1, Lyay;

    .line 56
    .line 57
    invoke-direct {p1, p2}, Lyay;-><init>(Lpac;)V

    .line 58
    .line 59
    .line 60
    iput-object p1, p0, Lgcm;->G:Lyay;

    .line 61
    .line 62
    iput-boolean v2, p0, Lgcm;->r:Z

    .line 63
    .line 64
    sget-object p1, Lxej;->a:Lxej;

    .line 65
    .line 66
    iput-object p1, p0, Lgcm;->s:Lxaf;

    .line 67
    .line 68
    iput-boolean v1, p0, Lgcm;->e:Z

    .line 69
    .line 70
    iput v1, p0, Lgcm;->g:I

    .line 71
    .line 72
    iput v1, p0, Lgcm;->h:I

    .line 73
    .line 74
    iput-boolean v1, p0, Lgcm;->f:Z

    .line 75
    .line 76
    iput-boolean v1, p0, Lgcm;->o:Z

    .line 77
    .line 78
    const/4 p1, -0x1

    .line 79
    iput p1, p0, Lgcm;->k:I

    .line 80
    .line 81
    const-wide/16 v0, -0x1

    .line 82
    .line 83
    iput-wide v0, p0, Lgcm;->l:J

    .line 84
    .line 85
    new-instance p1, Lgck;

    .line 86
    .line 87
    invoke-direct {p1, p2}, Lgck;-><init>(Lpac;)V

    .line 88
    .line 89
    .line 90
    iput-object p1, p0, Lgcm;->p:Lgck;

    .line 91
    .line 92
    iput-object p4, p0, Lgcm;->d:Lycf;

    .line 93
    .line 94
    iput-object p5, p0, Lgcm;->L:Lgci;

    .line 95
    .line 96
    iput-object p7, p0, Lgcm;->M:Lwsj;

    .line 97
    .line 98
    sget-object p1, Lgbn;->i:Lomh;

    .line 99
    .line 100
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    check-cast p1, Ljava/lang/Long;

    .line 105
    .line 106
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 107
    .line 108
    .line 109
    move-result-wide p1

    .line 110
    iput-wide p1, p0, Lgcm;->x:J

    .line 111
    .line 112
    iput-object p8, p0, Lgcm;->P:Ladxy;

    .line 113
    .line 114
    return-void
.end method

.method private final A(Lzgu;)Lzfz;
    .locals 7

    .line 1
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lgcm;->b()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    sget-object v2, Lzfy;->a:Lzfy;

    .line 8
    .line 9
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    sget-object v3, Lzej;->a:Lzej;

    .line 14
    .line 15
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-virtual {v3}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast v4, Lzej;

    .line 25
    .line 26
    iget v5, v4, Lzej;->b:I

    .line 27
    .line 28
    or-int/lit8 v5, v5, 0x4

    .line 29
    .line 30
    iput v5, v4, Lzej;->b:I

    .line 31
    .line 32
    iput-wide v0, v4, Lzej;->e:J

    .line 33
    .line 34
    invoke-virtual {p0, v0, v1}, Lgcm;->a(J)I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    invoke-virtual {v3}, Laawz;->O()V

    .line 39
    .line 40
    .line 41
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 42
    .line 43
    check-cast v1, Lzej;

    .line 44
    .line 45
    iget v4, v1, Lzej;->b:I

    .line 46
    .line 47
    or-int/lit8 v4, v4, 0x2

    .line 48
    .line 49
    iput v4, v1, Lzej;->b:I

    .line 50
    .line 51
    iput v0, v1, Lzej;->d:I

    .line 52
    .line 53
    invoke-virtual {p0}, Lgcm;->x()I

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    invoke-virtual {v3}, Laawz;->O()V

    .line 58
    .line 59
    .line 60
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 61
    .line 62
    check-cast v1, Lzej;

    .line 63
    .line 64
    add-int/lit8 v4, v0, -0x1

    .line 65
    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    iput v4, v1, Lzej;->c:I

    .line 69
    .line 70
    iget v0, v1, Lzej;->b:I

    .line 71
    .line 72
    const/4 v4, 0x1

    .line 73
    or-int/2addr v0, v4

    .line 74
    iput v0, v1, Lzej;->b:I

    .line 75
    .line 76
    iget-object v0, p0, Lgcm;->b:Lpac;

    .line 77
    .line 78
    invoke-interface {v0}, Lpac;->R()Lqhw;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-interface {v0}, Lqhw;->g()Lqii;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    sget-object v1, Lsbp;->a:Lsbp;

    .line 87
    .line 88
    invoke-virtual {v0, v1}, Lqii;->a(Lqid;)Lqih;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    invoke-virtual {v0}, Lqih;->a()J

    .line 93
    .line 94
    .line 95
    move-result-wide v0

    .line 96
    invoke-virtual {v3}, Laawz;->O()V

    .line 97
    .line 98
    .line 99
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 100
    .line 101
    check-cast v5, Lzej;

    .line 102
    .line 103
    iget v6, v5, Lzej;->b:I

    .line 104
    .line 105
    or-int/lit16 v6, v6, 0x200

    .line 106
    .line 107
    iput v6, v5, Lzej;->b:I

    .line 108
    .line 109
    iput-wide v0, v5, Lzej;->l:J

    .line 110
    .line 111
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    check-cast v0, Lzej;

    .line 116
    .line 117
    invoke-virtual {v2}, Laawz;->O()V

    .line 118
    .line 119
    .line 120
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 121
    .line 122
    check-cast v1, Lzfy;

    .line 123
    .line 124
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    iput-object v0, v1, Lzfy;->c:Lzej;

    .line 128
    .line 129
    iget v0, v1, Lzfy;->b:I

    .line 130
    .line 131
    or-int/2addr v0, v4

    .line 132
    iput v0, v1, Lzfy;->b:I

    .line 133
    .line 134
    iget-object v0, p1, Lzgu;->d:Laaxu;

    .line 135
    .line 136
    invoke-virtual {v2}, Laawz;->O()V

    .line 137
    .line 138
    .line 139
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 140
    .line 141
    check-cast v1, Lzfy;

    .line 142
    .line 143
    iget-object v3, v1, Lzfy;->d:Laaxu;

    .line 144
    .line 145
    invoke-interface {v3}, Laaxu;->c()Z

    .line 146
    .line 147
    .line 148
    move-result v5

    .line 149
    if-nez v5, :cond_0

    .line 150
    .line 151
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    iput-object v3, v1, Lzfy;->d:Laaxu;

    .line 156
    .line 157
    :cond_0
    iget-object v1, v1, Lzfy;->d:Laaxu;

    .line 158
    .line 159
    invoke-static {v0, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 160
    .line 161
    .line 162
    iget v0, p1, Lzgu;->b:I

    .line 163
    .line 164
    and-int/lit8 v0, v0, 0x4

    .line 165
    .line 166
    if-eqz v0, :cond_2

    .line 167
    .line 168
    iget-object p1, p1, Lzgu;->e:Lzeg;

    .line 169
    .line 170
    if-nez p1, :cond_1

    .line 171
    .line 172
    sget-object p1, Lzeg;->a:Lzeg;

    .line 173
    .line 174
    :cond_1
    invoke-virtual {v2}, Laawz;->O()V

    .line 175
    .line 176
    .line 177
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 178
    .line 179
    check-cast v0, Lzfy;

    .line 180
    .line 181
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    iput-object p1, v0, Lzfy;->e:Lzeg;

    .line 185
    .line 186
    iget p1, v0, Lzfy;->b:I

    .line 187
    .line 188
    or-int/lit8 p1, p1, 0x2

    .line 189
    .line 190
    iput p1, v0, Lzfy;->b:I

    .line 191
    .line 192
    :cond_2
    iget-object p0, p0, Lgcm;->M:Lwsj;

    .line 193
    .line 194
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 195
    .line 196
    check-cast p1, Lzfy;

    .line 197
    .line 198
    iget-object p1, p1, Lzfy;->d:Laaxu;

    .line 199
    .line 200
    invoke-interface {p1}, Laaxu;->size()I

    .line 201
    .line 202
    .line 203
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 204
    .line 205
    check-cast p1, Lzfy;

    .line 206
    .line 207
    iget p1, p1, Lzfy;->b:I

    .line 208
    .line 209
    check-cast p0, Lfue;

    .line 210
    .line 211
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 214
    .line 215
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 216
    .line 217
    iget-object p0, p0, Lgba;->g:Lgct;

    .line 218
    .line 219
    iget-object p1, p0, Lgct;->d:Llhc;

    .line 220
    .line 221
    invoke-virtual {p1}, Llhc;->m()J

    .line 222
    .line 223
    .line 224
    move-result-wide v0

    .line 225
    invoke-virtual {v2}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast p1, Lzfy;

    .line 231
    .line 232
    iget v3, p1, Lzfy;->b:I

    .line 233
    .line 234
    or-int/lit8 v3, v3, 0x4

    .line 235
    .line 236
    iput v3, p1, Lzfy;->b:I

    .line 237
    .line 238
    iput-wide v0, p1, Lzfy;->f:J

    .line 239
    .line 240
    iget-object p1, p0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 241
    .line 242
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    check-cast v0, Lzfy;

    .line 247
    .line 248
    invoke-virtual {p1, v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->overrideDecodedCandidates(Lzfy;)Lzfz;

    .line 249
    .line 250
    .line 251
    move-result-object p1

    .line 252
    iget-object p0, p0, Lgct;->b:Lqhw;

    .line 253
    .line 254
    sget-object v0, Lgbi;->I:Lgbi;

    .line 255
    .line 256
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 257
    .line 258
    check-cast v1, Lzfy;

    .line 259
    .line 260
    iget-wide v1, v1, Lzfy;->f:J

    .line 261
    .line 262
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    new-array v2, v4, [Ljava/lang/Object;

    .line 267
    .line 268
    const/4 v3, 0x0

    .line 269
    aput-object v1, v2, v3

    .line 270
    .line 271
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 272
    .line 273
    .line 274
    return-object p1

    .line 275
    :cond_3
    const/4 p0, 0x0

    .line 276
    throw p0
.end method

.method private final B(Lzdz;JLqjx;)V
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    sget-object v0, Lgcm;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x533

    .line 16
    .line 17
    const-string v2, "InputContextProxy.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    .line 20
    .line 21
    const-string v4, "applyTextFieldDiffInternal"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "clientDiff should not be null. It is @Nullable only because mergedClientDiff is @Nullable, but it has been checked before"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :cond_0
    iget-object v3, v0, Lgcm;->p:Lgck;

    .line 36
    .line 37
    iget-boolean v4, v0, Lgcm;->o:Z

    .line 38
    .line 39
    iget-object v5, v1, Lzdz;->d:Lzgx;

    .line 40
    .line 41
    if-nez v5, :cond_1

    .line 42
    .line 43
    sget-object v5, Lzgx;->a:Lzgx;

    .line 44
    .line 45
    :cond_1
    iget-object v7, v1, Lzdz;->g:Ljava/lang/String;

    .line 46
    .line 47
    iget-object v6, v1, Lzdz;->h:Ljava/lang/String;

    .line 48
    .line 49
    iget-object v8, v0, Lgcm;->q:Lgdh;

    .line 50
    .line 51
    iget-object v8, v8, Lgdh;->e:Lozm;

    .line 52
    .line 53
    const-string v9, "InputContextApplicator.applyInputConnectionDiff"

    .line 54
    .line 55
    invoke-static {v9}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    :try_start_0
    iget-object v9, v5, Lzgx;->c:Ljava/lang/String;

    .line 59
    .line 60
    iget-object v13, v5, Lzgx;->e:Ljava/lang/String;

    .line 61
    .line 62
    iget-object v14, v5, Lzgx;->f:Ljava/lang/String;

    .line 63
    .line 64
    iget-object v10, v5, Lzgx;->d:Ljava/lang/String;

    .line 65
    .line 66
    iget-object v15, v5, Lzgx;->g:Ljava/lang/String;

    .line 67
    .line 68
    iget-object v11, v5, Lzgx;->h:Ljava/lang/String;

    .line 69
    .line 70
    iget-object v12, v5, Lzgx;->i:Ljava/lang/String;

    .line 71
    .line 72
    iget-object v5, v5, Lzgx;->j:Ljava/lang/String;

    .line 73
    .line 74
    move/from16 v16, v4

    .line 75
    .line 76
    const-string v4, "InputContextApplicator.java"

    .line 77
    .line 78
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 79
    .line 80
    .line 81
    move-result v17

    .line 82
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 83
    .line 84
    .line 85
    move-result v18

    .line 86
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 87
    .line 88
    .line 89
    move-result v19

    .line 90
    const/16 v20, 0x1

    .line 91
    .line 92
    const/4 v2, 0x0

    .line 93
    if-nez v19, :cond_3

    .line 94
    .line 95
    if-nez v16, :cond_2

    .line 96
    .line 97
    if-nez v17, :cond_2

    .line 98
    .line 99
    if-nez v18, :cond_2

    .line 100
    .line 101
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 102
    .line 103
    .line 104
    move-result v8

    .line 105
    if-eqz v8, :cond_2

    .line 106
    .line 107
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 108
    .line 109
    .line 110
    move-result v8

    .line 111
    if-eqz v8, :cond_2

    .line 112
    .line 113
    const/4 v8, 0x2

    .line 114
    new-array v8, v8, [Ljava/lang/CharSequence;

    .line 115
    .line 116
    aput-object v7, v8, v2

    .line 117
    .line 118
    aput-object v6, v8, v20

    .line 119
    .line 120
    invoke-static {v8}, Landroid/text/TextUtils;->concat([Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    invoke-static {v5, v8}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 125
    .line 126
    .line 127
    move-result v5

    .line 128
    if-eqz v5, :cond_2

    .line 129
    .line 130
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 131
    .line 132
    .line 133
    move-result v4

    .line 134
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    iget-object v3, v3, Lgck;->d:Lpac;

    .line 139
    .line 140
    invoke-interface {v3}, Lpac;->b()V

    .line 141
    .line 142
    .line 143
    invoke-interface {v3}, Lpac;->j()V

    .line 144
    .line 145
    .line 146
    neg-int v4, v4

    .line 147
    invoke-interface {v3, v4, v5}, Lpac;->n(II)V

    .line 148
    .line 149
    .line 150
    invoke-interface {v3}, Lpac;->i()V

    .line 151
    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_2
    sget-object v3, Lgck;->a:Lxhg;

    .line 155
    .line 156
    sget-object v5, Lood;->a:Lood;

    .line 157
    .line 158
    invoke-virtual {v3, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    const-string v5, "com/google/android/apps/inputmethod/libs/delight5/InputContextApplicator"

    .line 163
    .line 164
    const-string v6, "applyInputConnectionDiffInternal"

    .line 165
    .line 166
    const/16 v7, 0x8d

    .line 167
    .line 168
    invoke-interface {v3, v5, v6, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object v3

    .line 172
    check-cast v3, Lxhd;

    .line 173
    .line 174
    const-string v4, "Text selection is not supported by Applicator except for word selection."

    .line 175
    .line 176
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    goto :goto_0

    .line 180
    :cond_3
    if-nez v16, :cond_7

    .line 181
    .line 182
    if-nez v17, :cond_6

    .line 183
    .line 184
    if-nez v18, :cond_5

    .line 185
    .line 186
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 187
    .line 188
    .line 189
    move-result v4

    .line 190
    if-eqz v4, :cond_4

    .line 191
    .line 192
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 193
    .line 194
    .line 195
    move-result v4

    .line 196
    if-eqz v4, :cond_4

    .line 197
    .line 198
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 199
    .line 200
    .line 201
    move-result v4

    .line 202
    if-eqz v4, :cond_4

    .line 203
    .line 204
    iget-object v4, v3, Lgck;->d:Lpac;

    .line 205
    .line 206
    move/from16 v5, v20

    .line 207
    .line 208
    invoke-interface {v4, v11, v5}, Lozz;->u(Ljava/lang/CharSequence;I)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v3, v8, v11}, Lgck;->e(Lozm;Ljava/lang/CharSequence;)V

    .line 212
    .line 213
    .line 214
    :goto_0
    move v8, v2

    .line 215
    goto/16 :goto_c

    .line 216
    .line 217
    :cond_4
    move v4, v2

    .line 218
    move/from16 v16, v4

    .line 219
    .line 220
    move/from16 v23, v16

    .line 221
    .line 222
    goto :goto_2

    .line 223
    :cond_5
    move v4, v2

    .line 224
    move/from16 v16, v4

    .line 225
    .line 226
    goto :goto_1

    .line 227
    :cond_6
    move/from16 v16, v2

    .line 228
    .line 229
    move/from16 v4, v17

    .line 230
    .line 231
    :goto_1
    move/from16 v23, v18

    .line 232
    .line 233
    goto :goto_2

    .line 234
    :cond_7
    move/from16 v4, v17

    .line 235
    .line 236
    move/from16 v23, v18

    .line 237
    .line 238
    const/16 v16, 0x1

    .line 239
    .line 240
    :goto_2
    if-nez v16, :cond_a

    .line 241
    .line 242
    if-nez v4, :cond_a

    .line 243
    .line 244
    if-nez v23, :cond_a

    .line 245
    .line 246
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 247
    .line 248
    .line 249
    move-result v17

    .line 250
    if-eqz v17, :cond_a

    .line 251
    .line 252
    invoke-interface {v13}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-virtual {v2, v7}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 257
    .line 258
    .line 259
    move-result v2

    .line 260
    if-eqz v2, :cond_a

    .line 261
    .line 262
    invoke-static {v15, v6}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 263
    .line 264
    .line 265
    move-result v2

    .line 266
    if-eqz v2, :cond_a

    .line 267
    .line 268
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 269
    .line 270
    .line 271
    move-result v2

    .line 272
    if-eqz v2, :cond_a

    .line 273
    .line 274
    iget-object v2, v3, Lgck;->d:Lpac;

    .line 275
    .line 276
    invoke-interface {v2}, Lpac;->dB()Lmrd;

    .line 277
    .line 278
    .line 279
    move-result-object v2

    .line 280
    invoke-interface {v2}, Lmrd;->v()Z

    .line 281
    .line 282
    .line 283
    move-result v2

    .line 284
    move-object v6, v11

    .line 285
    if-eqz v2, :cond_8

    .line 286
    .line 287
    move-object v4, v13

    .line 288
    move-object v5, v15

    .line 289
    invoke-virtual/range {v3 .. v8}, Lgck;->a(Ljava/lang/CharSequence;Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/String;Lozm;)V

    .line 290
    .line 291
    .line 292
    goto/16 :goto_7

    .line 293
    .line 294
    :cond_8
    move-object v5, v15

    .line 295
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 296
    .line 297
    .line 298
    move-result v2

    .line 299
    if-eqz v2, :cond_9

    .line 300
    .line 301
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 302
    .line 303
    .line 304
    move-result v2

    .line 305
    if-eqz v2, :cond_9

    .line 306
    .line 307
    const/4 v2, 0x1

    .line 308
    const/4 v4, 0x0

    .line 309
    invoke-virtual {v3, v13, v4, v2}, Lgck;->c(Ljava/lang/CharSequence;ZZ)V

    .line 310
    .line 311
    .line 312
    invoke-virtual {v3, v8, v13}, Lgck;->e(Lozm;Ljava/lang/CharSequence;)V

    .line 313
    .line 314
    .line 315
    goto/16 :goto_7

    .line 316
    .line 317
    :cond_9
    move-object v4, v13

    .line 318
    invoke-virtual/range {v3 .. v8}, Lgck;->a(Ljava/lang/CharSequence;Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/String;Lozm;)V

    .line 319
    .line 320
    .line 321
    goto/16 :goto_7

    .line 322
    .line 323
    :cond_a
    move-object v2, v11

    .line 324
    if-nez v16, :cond_b

    .line 325
    .line 326
    if-nez v4, :cond_b

    .line 327
    .line 328
    if-nez v23, :cond_b

    .line 329
    .line 330
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 331
    .line 332
    .line 333
    move-result v11

    .line 334
    if-eqz v11, :cond_b

    .line 335
    .line 336
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 337
    .line 338
    .line 339
    move-result v11

    .line 340
    if-eqz v11, :cond_b

    .line 341
    .line 342
    invoke-interface {v13}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v11

    .line 346
    invoke-virtual {v11, v7}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 347
    .line 348
    .line 349
    move-result v11

    .line 350
    if-eqz v11, :cond_b

    .line 351
    .line 352
    invoke-static {v13, v7}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 353
    .line 354
    .line 355
    move-result v11

    .line 356
    if-nez v11, :cond_b

    .line 357
    .line 358
    invoke-static {v12, v6}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 359
    .line 360
    .line 361
    move-result v11

    .line 362
    if-eqz v11, :cond_b

    .line 363
    .line 364
    iget-object v2, v3, Lgck;->d:Lpac;

    .line 365
    .line 366
    invoke-interface {v2}, Lpac;->b()V

    .line 367
    .line 368
    .line 369
    invoke-interface {v2}, Lpac;->j()V

    .line 370
    .line 371
    .line 372
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 373
    .line 374
    .line 375
    move-result v4

    .line 376
    invoke-interface {v13}, Ljava/lang/CharSequence;->length()I

    .line 377
    .line 378
    .line 379
    move-result v5

    .line 380
    invoke-interface {v13, v4, v5}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 381
    .line 382
    .line 383
    move-result-object v4

    .line 384
    const/4 v5, 0x1

    .line 385
    invoke-interface {v2, v4, v5}, Lozz;->e(Ljava/lang/CharSequence;I)V

    .line 386
    .line 387
    .line 388
    invoke-virtual {v3, v12}, Lgck;->d(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    invoke-interface {v2}, Lpac;->i()V

    .line 392
    .line 393
    .line 394
    goto/16 :goto_7

    .line 395
    .line 396
    :cond_b
    if-nez v16, :cond_d

    .line 397
    .line 398
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 399
    .line 400
    .line 401
    move-result v11

    .line 402
    if-eqz v11, :cond_d

    .line 403
    .line 404
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 405
    .line 406
    .line 407
    move-result v11

    .line 408
    if-eqz v11, :cond_d

    .line 409
    .line 410
    if-lez v4, :cond_d

    .line 411
    .line 412
    if-nez v23, :cond_d

    .line 413
    .line 414
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 415
    .line 416
    .line 417
    move-result v11

    .line 418
    if-nez v11, :cond_d

    .line 419
    .line 420
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 421
    .line 422
    .line 423
    move-result v11

    .line 424
    if-eqz v11, :cond_d

    .line 425
    .line 426
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 427
    .line 428
    .line 429
    move-result v11

    .line 430
    if-eqz v11, :cond_d

    .line 431
    .line 432
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 433
    .line 434
    .line 435
    move-result-object v11

    .line 436
    invoke-virtual {v9, v11}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 437
    .line 438
    .line 439
    move-result v11

    .line 440
    if-eqz v11, :cond_d

    .line 441
    .line 442
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 443
    .line 444
    .line 445
    move-result v11

    .line 446
    if-eqz v11, :cond_d

    .line 447
    .line 448
    iget-object v3, v3, Lgck;->d:Lpac;

    .line 449
    .line 450
    invoke-interface {v3}, Lpac;->b()V

    .line 451
    .line 452
    .line 453
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 454
    .line 455
    .line 456
    move-result v5

    .line 457
    sub-int/2addr v4, v5

    .line 458
    const/4 v5, 0x0

    .line 459
    invoke-interface {v3, v4, v5}, Lpac;->g(II)V

    .line 460
    .line 461
    .line 462
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 463
    .line 464
    .line 465
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 466
    .line 467
    .line 468
    move-result v4

    .line 469
    invoke-interface {v3, v4, v5, v2}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 470
    .line 471
    .line 472
    if-eqz v8, :cond_c

    .line 473
    .line 474
    new-instance v4, Lozj;

    .line 475
    .line 476
    invoke-direct {v4}, Lozj;-><init>()V

    .line 477
    .line 478
    .line 479
    invoke-virtual {v4, v8}, Lozj;->b(Lozm;)V

    .line 480
    .line 481
    .line 482
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 483
    .line 484
    .line 485
    move-result v2

    .line 486
    invoke-virtual {v9, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 487
    .line 488
    .line 489
    move-result-object v2

    .line 490
    iget-object v5, v8, Lozm;->a:Ljava/lang/CharSequence;

    .line 491
    .line 492
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v5

    .line 496
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    move-result-object v2

    .line 500
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 501
    .line 502
    .line 503
    move-result-object v5

    .line 504
    invoke-virtual {v2, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 505
    .line 506
    .line 507
    move-result-object v2

    .line 508
    iput-object v2, v4, Lozj;->a:Ljava/lang/CharSequence;

    .line 509
    .line 510
    invoke-virtual {v4}, Lozj;->a()Lozm;

    .line 511
    .line 512
    .line 513
    move-result-object v2

    .line 514
    goto :goto_3

    .line 515
    :cond_c
    const/4 v2, 0x0

    .line 516
    :goto_3
    const/4 v5, 0x1

    .line 517
    invoke-interface {v3, v2, v5}, Lpac;->gt(Lozm;Z)Z

    .line 518
    .line 519
    .line 520
    invoke-interface {v3}, Lpac;->i()V

    .line 521
    .line 522
    .line 523
    goto/16 :goto_7

    .line 524
    .line 525
    :cond_d
    if-nez v16, :cond_10

    .line 526
    .line 527
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 528
    .line 529
    .line 530
    move-result v11

    .line 531
    if-eqz v11, :cond_10

    .line 532
    .line 533
    if-eqz v4, :cond_e

    .line 534
    .line 535
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 536
    .line 537
    .line 538
    move-result v11

    .line 539
    if-eqz v11, :cond_10

    .line 540
    .line 541
    :cond_e
    if-nez v23, :cond_10

    .line 542
    .line 543
    invoke-interface {v13}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 544
    .line 545
    .line 546
    move-result-object v11

    .line 547
    invoke-virtual {v7, v11}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 548
    .line 549
    .line 550
    move-result v11

    .line 551
    if-eqz v11, :cond_10

    .line 552
    .line 553
    invoke-static {v6, v15}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 554
    .line 555
    .line 556
    move-result v11

    .line 557
    if-eqz v11, :cond_10

    .line 558
    .line 559
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 560
    .line 561
    .line 562
    move-result v11

    .line 563
    if-eqz v11, :cond_10

    .line 564
    .line 565
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    .line 566
    .line 567
    .line 568
    move-result v2

    .line 569
    if-eqz v2, :cond_f

    .line 570
    .line 571
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 572
    .line 573
    .line 574
    move-result v2

    .line 575
    if-eqz v2, :cond_f

    .line 576
    .line 577
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 578
    .line 579
    .line 580
    move-result v2

    .line 581
    if-eqz v2, :cond_f

    .line 582
    .line 583
    const/4 v5, 0x1

    .line 584
    if-ne v4, v5, :cond_f

    .line 585
    .line 586
    iget-object v2, v3, Lgck;->d:Lpac;

    .line 587
    .line 588
    const/4 v4, 0x0

    .line 589
    invoke-interface {v2, v5, v4}, Lpac;->g(II)V

    .line 590
    .line 591
    .line 592
    goto/16 :goto_7

    .line 593
    .line 594
    :cond_f
    iget-object v2, v3, Lgck;->d:Lpac;

    .line 595
    .line 596
    invoke-interface {v2}, Lpac;->b()V

    .line 597
    .line 598
    .line 599
    invoke-interface {v2}, Lpac;->j()V

    .line 600
    .line 601
    .line 602
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 603
    .line 604
    .line 605
    move-result v3

    .line 606
    invoke-interface {v13}, Ljava/lang/CharSequence;->length()I

    .line 607
    .line 608
    .line 609
    move-result v5

    .line 610
    sub-int/2addr v3, v5

    .line 611
    add-int/2addr v3, v4

    .line 612
    const/4 v4, 0x0

    .line 613
    invoke-interface {v2, v3, v4}, Lpac;->g(II)V

    .line 614
    .line 615
    .line 616
    invoke-interface {v2}, Lpac;->i()V

    .line 617
    .line 618
    .line 619
    goto/16 :goto_7

    .line 620
    .line 621
    :cond_10
    if-nez v16, :cond_13

    .line 622
    .line 623
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 624
    .line 625
    .line 626
    move-result v11

    .line 627
    if-nez v11, :cond_13

    .line 628
    .line 629
    if-nez v4, :cond_13

    .line 630
    .line 631
    if-nez v23, :cond_13

    .line 632
    .line 633
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 634
    .line 635
    .line 636
    move-result v11

    .line 637
    if-eqz v11, :cond_13

    .line 638
    .line 639
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 640
    .line 641
    .line 642
    move-result v11

    .line 643
    if-eqz v11, :cond_13

    .line 644
    .line 645
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 646
    .line 647
    .line 648
    move-result v11

    .line 649
    if-eqz v11, :cond_13

    .line 650
    .line 651
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 652
    .line 653
    .line 654
    move-result v11

    .line 655
    if-eqz v11, :cond_11

    .line 656
    .line 657
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 658
    .line 659
    .line 660
    move-result v11

    .line 661
    if-nez v11, :cond_13

    .line 662
    .line 663
    :cond_11
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 664
    .line 665
    .line 666
    move-result v2

    .line 667
    sget-object v4, Lgbn;->x:Lomh;

    .line 668
    .line 669
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 670
    .line 671
    .line 672
    move-result-object v4

    .line 673
    check-cast v4, Ljava/lang/Boolean;

    .line 674
    .line 675
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 676
    .line 677
    .line 678
    move-result v4

    .line 679
    if-eqz v4, :cond_12

    .line 680
    .line 681
    if-nez v2, :cond_12

    .line 682
    .line 683
    const/4 v2, 0x1

    .line 684
    goto :goto_4

    .line 685
    :cond_12
    const/4 v2, 0x0

    .line 686
    :goto_4
    const/4 v5, 0x1

    .line 687
    invoke-virtual {v3, v13, v2, v5}, Lgck;->c(Ljava/lang/CharSequence;ZZ)V

    .line 688
    .line 689
    .line 690
    iget-object v2, v3, Lgck;->d:Lpac;

    .line 691
    .line 692
    const/4 v3, 0x0

    .line 693
    invoke-interface {v2, v3, v5}, Lpac;->gt(Lozm;Z)Z

    .line 694
    .line 695
    .line 696
    goto/16 :goto_7

    .line 697
    .line 698
    :cond_13
    if-nez v16, :cond_14

    .line 699
    .line 700
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 701
    .line 702
    .line 703
    move-result v11

    .line 704
    if-eqz v11, :cond_14

    .line 705
    .line 706
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 707
    .line 708
    .line 709
    move-result v11

    .line 710
    if-eqz v11, :cond_14

    .line 711
    .line 712
    if-lez v4, :cond_14

    .line 713
    .line 714
    if-nez v23, :cond_14

    .line 715
    .line 716
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 717
    .line 718
    .line 719
    move-result v11

    .line 720
    if-nez v11, :cond_14

    .line 721
    .line 722
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 723
    .line 724
    .line 725
    move-result v11

    .line 726
    if-eqz v11, :cond_14

    .line 727
    .line 728
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 729
    .line 730
    .line 731
    move-result v11

    .line 732
    if-eqz v11, :cond_14

    .line 733
    .line 734
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 735
    .line 736
    .line 737
    move-result-object v11

    .line 738
    invoke-virtual {v11, v9}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 739
    .line 740
    .line 741
    move-result v11

    .line 742
    if-eqz v11, :cond_14

    .line 743
    .line 744
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 745
    .line 746
    .line 747
    move-result v11

    .line 748
    if-eqz v11, :cond_14

    .line 749
    .line 750
    iget-object v4, v3, Lgck;->d:Lpac;

    .line 751
    .line 752
    invoke-interface {v4}, Lpac;->b()V

    .line 753
    .line 754
    .line 755
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 756
    .line 757
    .line 758
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 759
    .line 760
    .line 761
    move-result v5

    .line 762
    const/4 v6, 0x0

    .line 763
    invoke-interface {v4, v5, v6, v9}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 764
    .line 765
    .line 766
    const/4 v5, 0x1

    .line 767
    invoke-interface {v4, v2, v5}, Lozz;->u(Ljava/lang/CharSequence;I)V

    .line 768
    .line 769
    .line 770
    invoke-virtual {v3, v8, v2}, Lgck;->e(Lozm;Ljava/lang/CharSequence;)V

    .line 771
    .line 772
    .line 773
    invoke-interface {v4}, Lpac;->i()V

    .line 774
    .line 775
    .line 776
    goto/16 :goto_7

    .line 777
    .line 778
    :cond_14
    if-nez v16, :cond_16

    .line 779
    .line 780
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 781
    .line 782
    .line 783
    move-result v8

    .line 784
    if-nez v8, :cond_16

    .line 785
    .line 786
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 787
    .line 788
    .line 789
    move-result v8

    .line 790
    if-eqz v8, :cond_16

    .line 791
    .line 792
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 793
    .line 794
    .line 795
    move-result v8

    .line 796
    if-eqz v8, :cond_16

    .line 797
    .line 798
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 799
    .line 800
    .line 801
    move-result v8

    .line 802
    if-nez v8, :cond_16

    .line 803
    .line 804
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 805
    .line 806
    .line 807
    move-result v8

    .line 808
    if-eqz v8, :cond_16

    .line 809
    .line 810
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 811
    .line 812
    .line 813
    move-result v8

    .line 814
    if-nez v8, :cond_16

    .line 815
    .line 816
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 817
    .line 818
    .line 819
    move-result v8

    .line 820
    if-eqz v8, :cond_16

    .line 821
    .line 822
    invoke-static {v12, v10}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 823
    .line 824
    .line 825
    move-result v8

    .line 826
    if-eqz v8, :cond_16

    .line 827
    .line 828
    iget-object v2, v3, Lgck;->d:Lpac;

    .line 829
    .line 830
    invoke-interface {v2}, Lpac;->b()V

    .line 831
    .line 832
    .line 833
    sget-object v4, Lgbn;->x:Lomh;

    .line 834
    .line 835
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 836
    .line 837
    .line 838
    move-result-object v4

    .line 839
    check-cast v4, Ljava/lang/Boolean;

    .line 840
    .line 841
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 842
    .line 843
    .line 844
    move-result v4

    .line 845
    if-eqz v4, :cond_15

    .line 846
    .line 847
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 848
    .line 849
    .line 850
    move-result v4

    .line 851
    if-nez v4, :cond_15

    .line 852
    .line 853
    const/4 v4, 0x1

    .line 854
    goto :goto_5

    .line 855
    :cond_15
    const/4 v4, 0x0

    .line 856
    :goto_5
    invoke-virtual {v3, v13, v4}, Lgck;->g(Ljava/lang/CharSequence;Z)V

    .line 857
    .line 858
    .line 859
    invoke-virtual {v3, v12}, Lgck;->d(Ljava/lang/String;)V

    .line 860
    .line 861
    .line 862
    invoke-interface {v2}, Lpac;->i()V

    .line 863
    .line 864
    .line 865
    goto/16 :goto_7

    .line 866
    .line 867
    :cond_16
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    .line 868
    .line 869
    .line 870
    move-result v8

    .line 871
    if-eqz v8, :cond_18

    .line 872
    .line 873
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 874
    .line 875
    .line 876
    move-result v8

    .line 877
    if-eqz v8, :cond_18

    .line 878
    .line 879
    if-nez v4, :cond_18

    .line 880
    .line 881
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 882
    .line 883
    .line 884
    move-result v8

    .line 885
    if-nez v8, :cond_18

    .line 886
    .line 887
    invoke-static {v10, v12}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 888
    .line 889
    .line 890
    move-result v8

    .line 891
    if-eqz v8, :cond_18

    .line 892
    .line 893
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 894
    .line 895
    .line 896
    move-result v8

    .line 897
    if-nez v8, :cond_18

    .line 898
    .line 899
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 900
    .line 901
    .line 902
    move-result v8

    .line 903
    if-eqz v8, :cond_18

    .line 904
    .line 905
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 906
    .line 907
    .line 908
    move-result v8

    .line 909
    if-eqz v8, :cond_18

    .line 910
    .line 911
    iget-object v2, v3, Lgck;->d:Lpac;

    .line 912
    .line 913
    invoke-interface {v2}, Lpac;->b()V

    .line 914
    .line 915
    .line 916
    sget-object v4, Lgbn;->x:Lomh;

    .line 917
    .line 918
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 919
    .line 920
    .line 921
    move-result-object v4

    .line 922
    check-cast v4, Ljava/lang/Boolean;

    .line 923
    .line 924
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 925
    .line 926
    .line 927
    move-result v4

    .line 928
    if-eqz v4, :cond_17

    .line 929
    .line 930
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 931
    .line 932
    .line 933
    move-result v4

    .line 934
    if-nez v4, :cond_17

    .line 935
    .line 936
    const/4 v4, 0x1

    .line 937
    goto :goto_6

    .line 938
    :cond_17
    const/4 v4, 0x0

    .line 939
    :goto_6
    invoke-virtual {v3, v13, v4}, Lgck;->g(Ljava/lang/CharSequence;Z)V

    .line 940
    .line 941
    .line 942
    invoke-interface {v12}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 943
    .line 944
    .line 945
    move-result-object v4

    .line 946
    invoke-virtual {v3, v4}, Lgck;->d(Ljava/lang/String;)V

    .line 947
    .line 948
    .line 949
    invoke-interface {v2}, Lpac;->i()V

    .line 950
    .line 951
    .line 952
    goto :goto_7

    .line 953
    :cond_18
    sget-object v8, Lgbn;->r:Lomh;

    .line 954
    .line 955
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 956
    .line 957
    .line 958
    move-result-object v8

    .line 959
    check-cast v8, Ljava/lang/Boolean;

    .line 960
    .line 961
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 962
    .line 963
    .line 964
    move-result v8

    .line 965
    if-eqz v8, :cond_19

    .line 966
    .line 967
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 968
    .line 969
    .line 970
    move-result v8

    .line 971
    if-nez v8, :cond_19

    .line 972
    .line 973
    if-nez v16, :cond_19

    .line 974
    .line 975
    if-nez v4, :cond_19

    .line 976
    .line 977
    if-nez v23, :cond_19

    .line 978
    .line 979
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 980
    .line 981
    .line 982
    move-result v8

    .line 983
    if-eqz v8, :cond_19

    .line 984
    .line 985
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 986
    .line 987
    .line 988
    move-result v8

    .line 989
    if-eqz v8, :cond_19

    .line 990
    .line 991
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 992
    .line 993
    .line 994
    move-result v8

    .line 995
    if-eqz v8, :cond_19

    .line 996
    .line 997
    iget-object v3, v3, Lgck;->d:Lpac;

    .line 998
    .line 999
    invoke-interface {v3}, Lpac;->b()V

    .line 1000
    .line 1001
    .line 1002
    const/4 v5, 0x1

    .line 1003
    invoke-interface {v3, v13, v5}, Lozz;->e(Ljava/lang/CharSequence;I)V

    .line 1004
    .line 1005
    .line 1006
    invoke-interface {v3, v2, v5}, Lozz;->u(Ljava/lang/CharSequence;I)V

    .line 1007
    .line 1008
    .line 1009
    invoke-interface {v3}, Lpac;->i()V

    .line 1010
    .line 1011
    .line 1012
    goto :goto_7

    .line 1013
    :cond_19
    if-eqz v16, :cond_1a

    .line 1014
    .line 1015
    if-nez v4, :cond_1a

    .line 1016
    .line 1017
    if-nez v23, :cond_1a

    .line 1018
    .line 1019
    invoke-static {v7, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 1020
    .line 1021
    .line 1022
    move-result v8

    .line 1023
    if-eqz v8, :cond_1a

    .line 1024
    .line 1025
    invoke-static {v6, v12}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 1026
    .line 1027
    .line 1028
    move-result v8

    .line 1029
    if-eqz v8, :cond_1a

    .line 1030
    .line 1031
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1032
    .line 1033
    .line 1034
    move-result v8

    .line 1035
    if-eqz v8, :cond_1a

    .line 1036
    .line 1037
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1038
    .line 1039
    .line 1040
    move-result v8

    .line 1041
    if-eqz v8, :cond_1a

    .line 1042
    .line 1043
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1044
    .line 1045
    .line 1046
    move-result v8

    .line 1047
    if-eqz v8, :cond_1a

    .line 1048
    .line 1049
    iget-object v2, v3, Lgck;->d:Lpac;

    .line 1050
    .line 1051
    invoke-interface {v2}, Lpac;->f()V

    .line 1052
    .line 1053
    .line 1054
    :goto_7
    const/4 v8, 0x0

    .line 1055
    goto/16 :goto_c

    .line 1056
    .line 1057
    :cond_1a
    if-nez v16, :cond_1f

    .line 1058
    .line 1059
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1060
    .line 1061
    .line 1062
    move-result v8

    .line 1063
    if-nez v8, :cond_1f

    .line 1064
    .line 1065
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1066
    .line 1067
    .line 1068
    move-result v8

    .line 1069
    if-eqz v8, :cond_1f

    .line 1070
    .line 1071
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1072
    .line 1073
    .line 1074
    move-result v8

    .line 1075
    if-eqz v8, :cond_1f

    .line 1076
    .line 1077
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1078
    .line 1079
    .line 1080
    move-result v8

    .line 1081
    if-eqz v8, :cond_1f

    .line 1082
    .line 1083
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1084
    .line 1085
    .line 1086
    move-result v8

    .line 1087
    if-eqz v8, :cond_1f

    .line 1088
    .line 1089
    invoke-interface {v13}, Ljava/lang/CharSequence;->length()I

    .line 1090
    .line 1091
    .line 1092
    move-result v2

    .line 1093
    :goto_8
    if-lez v2, :cond_1b

    .line 1094
    .line 1095
    const/4 v5, 0x0

    .line 1096
    invoke-interface {v13, v5, v2}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 1097
    .line 1098
    .line 1099
    move-result-object v6

    .line 1100
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 1101
    .line 1102
    .line 1103
    move-result-object v5

    .line 1104
    invoke-virtual {v14, v5}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 1105
    .line 1106
    .line 1107
    move-result v5

    .line 1108
    if-nez v5, :cond_1b

    .line 1109
    .line 1110
    add-int/lit8 v2, v2, -0x1

    .line 1111
    .line 1112
    goto :goto_8

    .line 1113
    :cond_1b
    invoke-virtual {v14}, Ljava/lang/String;->length()I

    .line 1114
    .line 1115
    .line 1116
    move-result v5

    .line 1117
    sub-int/2addr v5, v2

    .line 1118
    const/4 v6, 0x0

    .line 1119
    invoke-virtual {v14, v6, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1120
    .line 1121
    .line 1122
    move-result-object v2

    .line 1123
    invoke-static {v13}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1124
    .line 1125
    .line 1126
    move-result-object v6

    .line 1127
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1128
    .line 1129
    .line 1130
    move-result-object v2

    .line 1131
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1132
    .line 1133
    .line 1134
    move-result-object v6

    .line 1135
    invoke-virtual {v2, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1136
    .line 1137
    .line 1138
    move-result-object v2

    .line 1139
    iget-object v6, v3, Lgck;->d:Lpac;

    .line 1140
    .line 1141
    invoke-interface {v6}, Lpac;->b()V

    .line 1142
    .line 1143
    .line 1144
    sget-object v7, Lgck;->c:Lomh;

    .line 1145
    .line 1146
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v7

    .line 1150
    check-cast v7, Ljava/lang/Boolean;

    .line 1151
    .line 1152
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1153
    .line 1154
    .line 1155
    move-result v7

    .line 1156
    const/4 v8, -0x1

    .line 1157
    if-eqz v7, :cond_1d

    .line 1158
    .line 1159
    invoke-virtual {v3}, Lgck;->f()V

    .line 1160
    .line 1161
    .line 1162
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 1163
    .line 1164
    .line 1165
    move-result v3

    .line 1166
    const/4 v7, 0x1

    .line 1167
    if-le v3, v7, :cond_1c

    .line 1168
    .line 1169
    add-int/2addr v3, v8

    .line 1170
    invoke-virtual {v2, v3}, Ljava/lang/String;->charAt(I)C

    .line 1171
    .line 1172
    .line 1173
    move-result v7

    .line 1174
    add-int v22, v4, v5

    .line 1175
    .line 1176
    const/16 v8, 0xa

    .line 1177
    .line 1178
    if-ne v7, v8, :cond_1c

    .line 1179
    .line 1180
    const/4 v7, 0x0

    .line 1181
    invoke-virtual {v2, v7, v3}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 1182
    .line 1183
    .line 1184
    invoke-virtual {v2, v7, v3}, Ljava/lang/String;->subSequence(II)Ljava/lang/CharSequence;

    .line 1185
    .line 1186
    .line 1187
    move-result-object v24

    .line 1188
    const/16 v25, 0x0

    .line 1189
    .line 1190
    const/16 v26, 0x1

    .line 1191
    .line 1192
    move-object/from16 v21, v6

    .line 1193
    .line 1194
    invoke-interface/range {v21 .. v26}, Lpac;->r(IILjava/lang/CharSequence;ZZ)V

    .line 1195
    .line 1196
    .line 1197
    move-object/from16 v3, v21

    .line 1198
    .line 1199
    const-string v2, "\n"

    .line 1200
    .line 1201
    const/4 v5, 0x1

    .line 1202
    invoke-interface {v3, v2, v5}, Lpac;->e(Ljava/lang/CharSequence;I)V

    .line 1203
    .line 1204
    .line 1205
    move-object v2, v3

    .line 1206
    goto :goto_9

    .line 1207
    :cond_1c
    move-object v3, v6

    .line 1208
    add-int v22, v4, v5

    .line 1209
    .line 1210
    const/16 v25, 0x0

    .line 1211
    .line 1212
    const/16 v26, 0x1

    .line 1213
    .line 1214
    move-object/from16 v24, v2

    .line 1215
    .line 1216
    move-object/from16 v21, v3

    .line 1217
    .line 1218
    invoke-interface/range {v21 .. v26}, Lpac;->r(IILjava/lang/CharSequence;ZZ)V

    .line 1219
    .line 1220
    .line 1221
    move-object/from16 v2, v21

    .line 1222
    .line 1223
    :goto_9
    const/4 v8, 0x0

    .line 1224
    goto :goto_b

    .line 1225
    :cond_1d
    move-object v11, v6

    .line 1226
    move-object v6, v2

    .line 1227
    move-object v2, v11

    .line 1228
    move/from16 v11, v23

    .line 1229
    .line 1230
    sget-object v7, Lgck;->b:Lomh;

    .line 1231
    .line 1232
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 1233
    .line 1234
    .line 1235
    move-result-object v7

    .line 1236
    check-cast v7, Ljava/lang/Boolean;

    .line 1237
    .line 1238
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1239
    .line 1240
    .line 1241
    move-result v7

    .line 1242
    if-eqz v7, :cond_1e

    .line 1243
    .line 1244
    const/4 v7, 0x0

    .line 1245
    invoke-interface {v2, v8, v8, v7}, Lpac;->gq(III)Lpgo;

    .line 1246
    .line 1247
    .line 1248
    move-result-object v8

    .line 1249
    invoke-virtual {v8}, Lpgo;->c()I

    .line 1250
    .line 1251
    .line 1252
    move-result v7

    .line 1253
    add-int v8, v4, v5

    .line 1254
    .line 1255
    if-ne v7, v8, :cond_1e

    .line 1256
    .line 1257
    const/4 v7, 0x0

    .line 1258
    invoke-interface {v2, v8, v11, v7}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 1259
    .line 1260
    .line 1261
    goto :goto_a

    .line 1262
    :cond_1e
    add-int/2addr v4, v5

    .line 1263
    invoke-interface {v2, v4, v11}, Lpac;->g(II)V

    .line 1264
    .line 1265
    .line 1266
    :goto_a
    const/4 v5, 0x1

    .line 1267
    const/4 v8, 0x0

    .line 1268
    invoke-virtual {v3, v6, v5, v8}, Lgck;->c(Ljava/lang/CharSequence;ZZ)V

    .line 1269
    .line 1270
    .line 1271
    :goto_b
    invoke-interface {v2}, Lpac;->i()V

    .line 1272
    .line 1273
    .line 1274
    goto :goto_c

    .line 1275
    :cond_1f
    move/from16 v11, v23

    .line 1276
    .line 1277
    const/4 v8, 0x0

    .line 1278
    if-nez v16, :cond_20

    .line 1279
    .line 1280
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1281
    .line 1282
    .line 1283
    move-result v7

    .line 1284
    if-eqz v7, :cond_20

    .line 1285
    .line 1286
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1287
    .line 1288
    .line 1289
    move-result v6

    .line 1290
    if-eqz v6, :cond_20

    .line 1291
    .line 1292
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1293
    .line 1294
    .line 1295
    move-result v6

    .line 1296
    if-eqz v6, :cond_20

    .line 1297
    .line 1298
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1299
    .line 1300
    .line 1301
    move-result v5

    .line 1302
    if-eqz v5, :cond_20

    .line 1303
    .line 1304
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1305
    .line 1306
    .line 1307
    move-result v5

    .line 1308
    if-eqz v5, :cond_20

    .line 1309
    .line 1310
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1311
    .line 1312
    .line 1313
    move-result v5

    .line 1314
    if-eqz v5, :cond_20

    .line 1315
    .line 1316
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1317
    .line 1318
    .line 1319
    move-result v5

    .line 1320
    if-eqz v5, :cond_20

    .line 1321
    .line 1322
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 1323
    .line 1324
    .line 1325
    move-result v11

    .line 1326
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 1327
    .line 1328
    .line 1329
    move-result v12

    .line 1330
    iget-object v10, v3, Lgck;->d:Lpac;

    .line 1331
    .line 1332
    const/4 v14, 0x1

    .line 1333
    const/4 v15, 0x0

    .line 1334
    invoke-interface/range {v10 .. v15}, Lozz;->r(IILjava/lang/CharSequence;ZZ)V

    .line 1335
    .line 1336
    .line 1337
    goto :goto_c

    .line 1338
    :cond_20
    iget-object v10, v3, Lgck;->d:Lpac;

    .line 1339
    .line 1340
    move-object/from16 v16, v2

    .line 1341
    .line 1342
    move-object/from16 v17, v12

    .line 1343
    .line 1344
    move v12, v11

    .line 1345
    move v11, v4

    .line 1346
    invoke-interface/range {v10 .. v17}, Lpac;->z(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 1347
    .line 1348
    .line 1349
    :goto_c
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1350
    .line 1351
    .line 1352
    iget-object v2, v0, Lgcm;->G:Lyay;

    .line 1353
    .line 1354
    invoke-static {}, Lshf;->d()Z

    .line 1355
    .line 1356
    .line 1357
    move-result v3

    .line 1358
    if-eqz v3, :cond_21

    .line 1359
    .line 1360
    invoke-virtual {v2, v1}, Lyay;->t(Lzdz;)V

    .line 1361
    .line 1362
    .line 1363
    :cond_21
    invoke-virtual {v0}, Lgcm;->t()Z

    .line 1364
    .line 1365
    .line 1366
    move-result v2

    .line 1367
    if-eqz v2, :cond_22

    .line 1368
    .line 1369
    sget-object v2, Lgbn;->v:Lomh;

    .line 1370
    .line 1371
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 1372
    .line 1373
    .line 1374
    move-result-object v2

    .line 1375
    check-cast v2, Ljava/lang/Boolean;

    .line 1376
    .line 1377
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1378
    .line 1379
    .line 1380
    move-result v2

    .line 1381
    if-eqz v2, :cond_22

    .line 1382
    .line 1383
    iget-object v2, v0, Lgcm;->b:Lpac;

    .line 1384
    .line 1385
    const/4 v5, 0x1

    .line 1386
    invoke-interface {v2, v5, v5, v5}, Lpac;->gq(III)Lpgo;

    .line 1387
    .line 1388
    .line 1389
    :cond_22
    const-wide/16 v2, 0x0

    .line 1390
    .line 1391
    cmp-long v4, p2, v2

    .line 1392
    .line 1393
    if-lez v4, :cond_26

    .line 1394
    .line 1395
    if-eqz p4, :cond_26

    .line 1396
    .line 1397
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 1398
    .line 1399
    .line 1400
    move-result-wide v4

    .line 1401
    sub-long v4, v4, p2

    .line 1402
    .line 1403
    cmp-long v6, v4, v2

    .line 1404
    .line 1405
    if-lez v6, :cond_26

    .line 1406
    .line 1407
    iget-object v6, v0, Lgcm;->b:Lpac;

    .line 1408
    .line 1409
    invoke-interface {v6}, Lpac;->R()Lqhw;

    .line 1410
    .line 1411
    .line 1412
    move-result-object v6

    .line 1413
    sget-object v7, Lqik;->d:Lqik;

    .line 1414
    .line 1415
    invoke-interface {v6, v7, v4, v5}, Lqhw;->p(Lqif;J)V

    .line 1416
    .line 1417
    .line 1418
    move-object/from16 v6, p4

    .line 1419
    .line 1420
    iget v7, v6, Lqjx;->j:I

    .line 1421
    .line 1422
    int-to-long v9, v7

    .line 1423
    cmp-long v7, v4, v9

    .line 1424
    .line 1425
    if-gez v7, :cond_23

    .line 1426
    .line 1427
    iget-object v4, v6, Lqjx;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 1428
    .line 1429
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 1430
    .line 1431
    .line 1432
    goto :goto_d

    .line 1433
    :cond_23
    iget v7, v6, Lqjx;->k:I

    .line 1434
    .line 1435
    int-to-long v9, v7

    .line 1436
    cmp-long v7, v4, v9

    .line 1437
    .line 1438
    if-gez v7, :cond_24

    .line 1439
    .line 1440
    iget-object v4, v6, Lqjx;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 1441
    .line 1442
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 1443
    .line 1444
    .line 1445
    goto :goto_d

    .line 1446
    :cond_24
    iget v7, v6, Lqjx;->l:I

    .line 1447
    .line 1448
    int-to-long v9, v7

    .line 1449
    cmp-long v4, v4, v9

    .line 1450
    .line 1451
    if-gez v4, :cond_25

    .line 1452
    .line 1453
    iget-object v4, v6, Lqjx;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 1454
    .line 1455
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 1456
    .line 1457
    .line 1458
    goto :goto_d

    .line 1459
    :cond_25
    iget-object v4, v6, Lqjx;->e:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 1460
    .line 1461
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 1462
    .line 1463
    .line 1464
    :cond_26
    :goto_d
    iget-wide v4, v0, Lgcm;->m:J

    .line 1465
    .line 1466
    cmp-long v4, v4, v2

    .line 1467
    .line 1468
    if-lez v4, :cond_27

    .line 1469
    .line 1470
    iget-object v4, v0, Lgcm;->b:Lpac;

    .line 1471
    .line 1472
    invoke-interface {v4}, Lpac;->R()Lqhw;

    .line 1473
    .line 1474
    .line 1475
    move-result-object v4

    .line 1476
    sget-object v5, Lqik;->e:Lqik;

    .line 1477
    .line 1478
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 1479
    .line 1480
    .line 1481
    move-result-wide v6

    .line 1482
    iget-wide v9, v0, Lgcm;->m:J

    .line 1483
    .line 1484
    sub-long/2addr v6, v9

    .line 1485
    invoke-interface {v4, v5, v6, v7}, Lqhw;->p(Lqif;J)V

    .line 1486
    .line 1487
    .line 1488
    iput-wide v2, v0, Lgcm;->m:J

    .line 1489
    .line 1490
    :cond_27
    iget-object v2, v1, Lzdz;->d:Lzgx;

    .line 1491
    .line 1492
    if-nez v2, :cond_28

    .line 1493
    .line 1494
    sget-object v2, Lzgx;->a:Lzgx;

    .line 1495
    .line 1496
    :cond_28
    iget-object v2, v2, Lzgx;->h:Ljava/lang/String;

    .line 1497
    .line 1498
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 1499
    .line 1500
    .line 1501
    move-result v2

    .line 1502
    if-eqz v2, :cond_29

    .line 1503
    .line 1504
    move v4, v8

    .line 1505
    goto :goto_e

    .line 1506
    :cond_29
    iget-object v2, v1, Lzdz;->d:Lzgx;

    .line 1507
    .line 1508
    if-nez v2, :cond_2a

    .line 1509
    .line 1510
    sget-object v2, Lzgx;->a:Lzgx;

    .line 1511
    .line 1512
    :cond_2a
    iget-object v2, v2, Lzgx;->h:Ljava/lang/String;

    .line 1513
    .line 1514
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 1515
    .line 1516
    .line 1517
    move-result v4

    .line 1518
    :goto_e
    iput v4, v0, Lgcm;->g:I

    .line 1519
    .line 1520
    iget-object v2, v1, Lzdz;->d:Lzgx;

    .line 1521
    .line 1522
    if-nez v2, :cond_2b

    .line 1523
    .line 1524
    sget-object v2, Lzgx;->a:Lzgx;

    .line 1525
    .line 1526
    :cond_2b
    iget-object v2, v2, Lzgx;->i:Ljava/lang/String;

    .line 1527
    .line 1528
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 1529
    .line 1530
    .line 1531
    move-result v2

    .line 1532
    if-eqz v2, :cond_2c

    .line 1533
    .line 1534
    move v2, v8

    .line 1535
    goto :goto_f

    .line 1536
    :cond_2c
    iget-object v2, v1, Lzdz;->d:Lzgx;

    .line 1537
    .line 1538
    if-nez v2, :cond_2d

    .line 1539
    .line 1540
    sget-object v2, Lzgx;->a:Lzgx;

    .line 1541
    .line 1542
    :cond_2d
    iget-object v2, v2, Lzgx;->i:Ljava/lang/String;

    .line 1543
    .line 1544
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 1545
    .line 1546
    .line 1547
    move-result v2

    .line 1548
    :goto_f
    iput v2, v0, Lgcm;->h:I

    .line 1549
    .line 1550
    iget-object v2, v1, Lzdz;->d:Lzgx;

    .line 1551
    .line 1552
    if-nez v2, :cond_2e

    .line 1553
    .line 1554
    sget-object v2, Lzgx;->a:Lzgx;

    .line 1555
    .line 1556
    :cond_2e
    iget-object v2, v2, Lzgx;->j:Ljava/lang/String;

    .line 1557
    .line 1558
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 1559
    .line 1560
    .line 1561
    move-result v2

    .line 1562
    const/16 v20, 0x1

    .line 1563
    .line 1564
    xor-int/lit8 v2, v2, 0x1

    .line 1565
    .line 1566
    iput-boolean v2, v0, Lgcm;->o:Z

    .line 1567
    .line 1568
    iget-object v1, v1, Lzdz;->d:Lzgx;

    .line 1569
    .line 1570
    if-nez v1, :cond_2f

    .line 1571
    .line 1572
    sget-object v1, Lzgx;->a:Lzgx;

    .line 1573
    .line 1574
    :cond_2f
    sget-object v2, Lrbw;->c:Lomh;

    .line 1575
    .line 1576
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 1577
    .line 1578
    .line 1579
    move-result-object v2

    .line 1580
    check-cast v2, Ljava/lang/Boolean;

    .line 1581
    .line 1582
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1583
    .line 1584
    .line 1585
    move-result v2

    .line 1586
    if-eqz v2, :cond_34

    .line 1587
    .line 1588
    sget-object v2, Lpfz;->e:Lpfz;

    .line 1589
    .line 1590
    iget-object v3, v1, Lzgx;->f:Ljava/lang/String;

    .line 1591
    .line 1592
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1593
    .line 1594
    .line 1595
    move-result v3

    .line 1596
    if-nez v3, :cond_30

    .line 1597
    .line 1598
    sget-object v2, Lpfz;->c:Lpfz;

    .line 1599
    .line 1600
    goto :goto_10

    .line 1601
    :cond_30
    iget-object v3, v1, Lzgx;->e:Ljava/lang/String;

    .line 1602
    .line 1603
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1604
    .line 1605
    .line 1606
    move-result v4

    .line 1607
    if-nez v4, :cond_32

    .line 1608
    .line 1609
    const-string v1, " "

    .line 1610
    .line 1611
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1612
    .line 1613
    .line 1614
    move-result v1

    .line 1615
    if-eqz v1, :cond_31

    .line 1616
    .line 1617
    sget-object v2, Lpfz;->b:Lpfz;

    .line 1618
    .line 1619
    goto :goto_10

    .line 1620
    :cond_31
    sget-object v2, Lpfz;->a:Lpfz;

    .line 1621
    .line 1622
    goto :goto_10

    .line 1623
    :cond_32
    iget-object v1, v1, Lzgx;->c:Ljava/lang/String;

    .line 1624
    .line 1625
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1626
    .line 1627
    .line 1628
    move-result v1

    .line 1629
    if-nez v1, :cond_33

    .line 1630
    .line 1631
    sget-object v2, Lpfz;->d:Lpfz;

    .line 1632
    .line 1633
    :cond_33
    :goto_10
    iget-object v0, v0, Lgcm;->b:Lpac;

    .line 1634
    .line 1635
    new-instance v1, Lqey;

    .line 1636
    .line 1637
    const/16 v3, -0x4e24

    .line 1638
    .line 1639
    const v4, 0x7fffffff

    .line 1640
    .line 1641
    .line 1642
    const/4 v7, 0x0

    .line 1643
    invoke-direct {v1, v3, v7, v2, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1644
    .line 1645
    .line 1646
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 1647
    .line 1648
    .line 1649
    move-result-object v1

    .line 1650
    invoke-interface {v0, v1}, Lpac;->h(Lojj;)V

    .line 1651
    .line 1652
    .line 1653
    :cond_34
    return-void

    .line 1654
    :catchall_0
    move-exception v0

    .line 1655
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1656
    .line 1657
    .line 1658
    throw v0
.end method

.method private final C(Lzdz;J)V
    .locals 4

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v2, p2, v0

    .line 4
    .line 5
    if-lez v2, :cond_1

    .line 6
    .line 7
    iget v2, p1, Lzdz;->b:I

    .line 8
    .line 9
    and-int/lit8 v2, v2, 0x2

    .line 10
    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    iget-wide v2, p0, Lgcm;->m:J

    .line 14
    .line 15
    cmp-long v2, v2, v0

    .line 16
    .line 17
    if-nez v2, :cond_0

    .line 18
    .line 19
    iput-wide p2, p0, Lgcm;->m:J

    .line 20
    .line 21
    :cond_0
    iget p1, p1, Lzdz;->b:I

    .line 22
    .line 23
    and-int/lit8 p1, p1, 0x4

    .line 24
    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    iget-wide v2, p0, Lgcm;->n:J

    .line 28
    .line 29
    cmp-long p1, v2, v0

    .line 30
    .line 31
    if-nez p1, :cond_1

    .line 32
    .line 33
    iput-wide p2, p0, Lgcm;->n:J

    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method private final D(Z)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0}, Lgcm;->w()Z

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    if-nez p0, :cond_1

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Lgcm;->v()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_2

    .line 16
    .line 17
    :cond_1
    const/4 v0, 0x1

    .line 18
    :cond_2
    :goto_0
    return v0
.end method

.method public static e(Lzei;)Ljava/lang/String;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lzei;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_2

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-eq v0, v1, :cond_1

    .line 12
    .line 13
    const/16 v1, 0x1e

    .line 14
    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    packed-switch v0, :pswitch_data_0

    .line 18
    .line 19
    .line 20
    packed-switch v0, :pswitch_data_1

    .line 21
    .line 22
    .line 23
    iget p0, p0, Lzei;->K:I

    .line 24
    .line 25
    new-instance v0, Ljava/lang/StringBuilder;

    .line 26
    .line 27
    const-string v1, "Unknown("

    .line 28
    .line 29
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    const/16 p0, 0x29

    .line 36
    .line 37
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    goto :goto_0

    .line 45
    :pswitch_0
    const-string p0, "OverrideDecodedCandidates"

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_1
    const-string p0, "AbortComposing"

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :pswitch_2
    const-string p0, "ProcessVoiceTranscription"

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :pswitch_3
    const-string p0, "RecapitalizeSelection"

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :pswitch_4
    const-string p0, "ScrubDeleteFinish"

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :pswitch_5
    const-string p0, "ScrubDeleteStart"

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :pswitch_6
    const-string p0, "ParseInputContext"

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :pswitch_7
    const-string p0, "ForgetTextCandidate"

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :pswitch_8
    const-string p0, "SelectTextCandidate"

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_9
    const-string p0, "SearchForTerm"

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :pswitch_a
    const-string p0, "FetchSuggestions"

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :pswitch_b
    const-string p0, "CheckSpelling"

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :pswitch_c
    const-string p0, "DecodeGestureEnd"

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :pswitch_d
    const-string p0, "DecodeGesture"

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :pswitch_e
    const-string p0, "DecodeTouch"

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :pswitch_f
    const-string p0, "FlushPersonalizedData"

    .line 91
    .line 92
    goto :goto_0

    .line 93
    :pswitch_10
    const-string p0, "UnloadLanguageModel"

    .line 94
    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    const-string p0, "LoadLanguageModel"

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :pswitch_12
    const-string p0, "LoadEmojiShortcutMap"

    .line 100
    .line 101
    goto :goto_0

    .line 102
    :pswitch_13
    const-string p0, "LoadShortcutMap"

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_0
    const-string p0, "DecodeForHandwriting"

    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_1
    const-string p0, "SetKeyboardLayout"

    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_2
    const-string p0, "SetRuntimeParams"

    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_3
    const-string p0, "CreateOrResetDecoder"

    .line 115
    .line 116
    :goto_0
    return-object p0

    .line 117
    :pswitch_data_0
    .packed-switch 0x4
        :pswitch_13
        :pswitch_12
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
    .end packed-switch

    .line 118
    .line 119
    .line 120
    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    :pswitch_data_1
    .packed-switch 0x11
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

.method private final declared-synchronized z(ZJ)Lgcl;
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :goto_0
    :try_start_0
    invoke-direct {p0, p1}, Lgcm;->D(Z)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_3

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lgcm;->t:Lgcl;

    .line 12
    .line 13
    goto :goto_1

    .line 14
    :cond_0
    iget-object v0, p0, Lgcm;->u:Lgcl;

    .line 15
    .line 16
    :goto_1
    if-eqz v0, :cond_2

    .line 17
    .line 18
    invoke-virtual {v0}, Lgcl;->b()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-eqz v2, :cond_2

    .line 23
    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    iget-object p1, p0, Lgcm;->H:Lycb;

    .line 27
    .line 28
    goto :goto_2

    .line 29
    :cond_1
    iget-object p1, p0, Lgcm;->I:Lycb;

    .line 30
    .line 31
    :goto_2
    const/4 p2, 0x0

    .line 32
    invoke-interface {p1, p2}, Lycb;->cancel(Z)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    .line 34
    .line 35
    monitor-exit p0

    .line 36
    move-object v1, v0

    .line 37
    goto :goto_3

    .line 38
    :cond_2
    :try_start_1
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 39
    .line 40
    .line 41
    move-result-wide v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 42
    sub-long v2, p2, v2

    .line 43
    .line 44
    const-wide/16 v4, 0x0

    .line 45
    .line 46
    cmp-long v0, v2, v4

    .line 47
    .line 48
    if-lez v0, :cond_3

    .line 49
    .line 50
    :try_start_2
    sget-object v0, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 51
    .line 52
    invoke-virtual {v0, p0, v2, v3}, Ljava/util/concurrent/TimeUnit;->timedWait(Ljava/lang/Object;J)V
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :catch_0
    :try_start_3
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 61
    .line 62
    .line 63
    monitor-exit p0

    .line 64
    goto :goto_3

    .line 65
    :cond_3
    monitor-exit p0

    .line 66
    :goto_3
    return-object v1

    .line 67
    :goto_4
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 68
    throw p1

    .line 69
    :catchall_0
    move-exception p1

    .line 70
    goto :goto_4
.end method


# virtual methods
.method public final declared-synchronized a(J)I
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-wide v0, p0, Lgcm;->l:J

    .line 3
    .line 4
    cmp-long v0, v0, p1

    .line 5
    .line 6
    if-gez v0, :cond_0

    .line 7
    .line 8
    iput-wide p1, p0, Lgcm;->l:J

    .line 9
    .line 10
    :cond_0
    iget p1, p0, Lgcm;->k:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    monitor-exit p0

    .line 13
    return p1

    .line 14
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    throw p1

    .line 16
    :catchall_0
    move-exception p1

    .line 17
    goto :goto_0
.end method

.method public final declared-synchronized b()J
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgcm;->L:Lgci;

    .line 3
    .line 4
    invoke-interface {v0}, Lgci;->a()J

    .line 5
    .line 6
    .line 7
    move-result-wide v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    monitor-exit p0

    .line 9
    return-wide v0

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw v0

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    goto :goto_0
.end method

.method public final declared-synchronized c()J
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-wide v0, p0, Lgcm;->l:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-wide v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final d()Lbmt;
    .locals 2

    .line 1
    iget v0, p0, Lgcm;->g:I

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget p0, p0, Lgcm;->h:I

    .line 8
    .line 9
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    new-instance v1, Lbmt;

    .line 14
    .line 15
    invoke-direct {v1, v0, p0}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-object v1
.end method

.method public final f(Lzdz;Lzei;Lzek;ZJJLqjx;)V
    .locals 11

    .line 1
    const-string v0, "InputContextProxy.applyClientDiff"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "InputContextProxy.java"

    .line 7
    .line 8
    if-nez p1, :cond_0

    .line 9
    .line 10
    :try_start_0
    sget-object p0, Lgcm;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lxhd;

    .line 17
    .line 18
    const-string p1, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    .line 19
    .line 20
    const-string p3, "applyClientDiff"

    .line 21
    .line 22
    const/16 p4, 0x2cd

    .line 23
    .line 24
    invoke-interface {p0, p1, p3, p4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string p1, "Ignore null [%s] diff"

    .line 31
    .line 32
    invoke-static {p2}, Lgcm;->e(Lzei;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p2

    .line 36
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_3

    .line 40
    :cond_0
    invoke-static {}, La;->ak()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_1

    .line 45
    .line 46
    invoke-virtual/range {p0 .. p9}, Lgcm;->q(Lzdz;Lzei;Lzek;ZJJLqjx;)Z

    .line 47
    .line 48
    .line 49
    goto :goto_3

    .line 50
    :cond_1
    new-instance v0, Lgcl;

    .line 51
    .line 52
    move-object v1, p0

    .line 53
    move-object v2, p1

    .line 54
    move-object v3, p2

    .line 55
    move-object v4, p3

    .line 56
    move v5, p4

    .line 57
    move-wide/from16 v6, p5

    .line 58
    .line 59
    move-wide/from16 v8, p7

    .line 60
    .line 61
    move-object/from16 v10, p9

    .line 62
    .line 63
    invoke-direct/range {v0 .. v10}, Lgcl;-><init>(Lgcm;Lzdz;Lzei;Lzek;ZJJLqjx;)V

    .line 64
    .line 65
    .line 66
    iget-object p1, p0, Lgcm;->d:Lycf;

    .line 67
    .line 68
    invoke-interface {p1, v0}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    sget-object p3, Lzei;->l:Lzei;

    .line 73
    .line 74
    if-ne p2, p3, :cond_3

    .line 75
    .line 76
    monitor-enter p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 77
    :try_start_1
    iput-object v0, p0, Lgcm;->u:Lgcl;

    .line 78
    .line 79
    sget-object p2, Lgbn;->j:Lomh;

    .line 80
    .line 81
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    check-cast p2, Ljava/lang/Boolean;

    .line 86
    .line 87
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 88
    .line 89
    .line 90
    move-result p2

    .line 91
    if-eqz p2, :cond_2

    .line 92
    .line 93
    iput-object p1, p0, Lgcm;->I:Lycb;

    .line 94
    .line 95
    goto :goto_0

    .line 96
    :cond_2
    iput-object p1, p0, Lgcm;->H:Lycb;

    .line 97
    .line 98
    :goto_0
    invoke-virtual {p0}, Ljava/lang/Object;->notifyAll()V

    .line 99
    .line 100
    .line 101
    monitor-exit p0

    .line 102
    goto :goto_3

    .line 103
    :goto_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 104
    :try_start_2
    throw p1

    .line 105
    :catchall_0
    move-exception v0

    .line 106
    move-object p1, v0

    .line 107
    goto :goto_1

    .line 108
    :cond_3
    sget-object p3, Lzei;->n:Lzei;

    .line 109
    .line 110
    if-ne p2, p3, :cond_4

    .line 111
    .line 112
    monitor-enter p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 113
    :try_start_3
    iput-object v0, p0, Lgcm;->t:Lgcl;

    .line 114
    .line 115
    iput-object p1, p0, Lgcm;->H:Lycb;

    .line 116
    .line 117
    invoke-virtual {p0}, Ljava/lang/Object;->notifyAll()V

    .line 118
    .line 119
    .line 120
    monitor-exit p0

    .line 121
    goto :goto_3

    .line 122
    :goto_2
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 123
    :try_start_4
    throw p1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 124
    :catchall_1
    move-exception v0

    .line 125
    move-object p1, v0

    .line 126
    goto :goto_2

    .line 127
    :cond_4
    :goto_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 128
    .line 129
    .line 130
    return-void

    .line 131
    :catchall_2
    move-exception v0

    .line 132
    move-object p0, v0

    .line 133
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 134
    .line 135
    .line 136
    throw p0
.end method

.method public final g()V
    .locals 0

    .line 1
    iget-object p0, p0, Lgcm;->q:Lgdh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lgdh;->d()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lgdh;->f()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lgcm;->x()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x3

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    const/16 v0, 0x1000

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v1, 0x2

    .line 12
    if-ne v0, v1, :cond_1

    .line 13
    .line 14
    const/16 v0, 0x2000

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    const/4 v0, 0x0

    .line 18
    :goto_0
    iget-object p0, p0, Lgcm;->b:Lpac;

    .line 19
    .line 20
    invoke-interface {p0, v0}, Lpac;->G(I)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final i()V
    .locals 0

    .line 1
    iget-object p0, p0, Lgcm;->q:Lgdh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lgdh;->e()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final j(Lzeu;Lrbq;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    invoke-static {}, Lrbo;->a()Lrbn;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    iget-boolean v4, v1, Lzeu;->b:Z

    .line 12
    .line 13
    invoke-virtual {v3, v4}, Lrbn;->d(Z)V

    .line 14
    .line 15
    .line 16
    iget-object v4, v1, Lzeu;->f:Lzen;

    .line 17
    .line 18
    if-nez v4, :cond_0

    .line 19
    .line 20
    sget-object v4, Lzen;->a:Lzen;

    .line 21
    .line 22
    :cond_0
    iget v4, v4, Lzen;->c:F

    .line 23
    .line 24
    float-to-double v4, v4

    .line 25
    invoke-static {v4, v5}, Ljava/lang/Math;->exp(D)D

    .line 26
    .line 27
    .line 28
    move-result-wide v4

    .line 29
    double-to-float v4, v4

    .line 30
    invoke-virtual {v3, v4}, Lrbn;->e(F)V

    .line 31
    .line 32
    .line 33
    iput-object v2, v3, Lrbn;->a:Lrbq;

    .line 34
    .line 35
    iget-object v4, v1, Lzeu;->f:Lzen;

    .line 36
    .line 37
    if-nez v4, :cond_1

    .line 38
    .line 39
    sget-object v5, Lzen;->a:Lzen;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    move-object v5, v4

    .line 43
    :goto_0
    iget v5, v5, Lzen;->b:I

    .line 44
    .line 45
    and-int/lit8 v5, v5, 0x2

    .line 46
    .line 47
    if-eqz v5, :cond_3

    .line 48
    .line 49
    if-nez v4, :cond_2

    .line 50
    .line 51
    sget-object v4, Lzen;->a:Lzen;

    .line 52
    .line 53
    :cond_2
    iget v4, v4, Lzen;->d:F

    .line 54
    .line 55
    float-to-double v4, v4

    .line 56
    invoke-static {v4, v5}, Ljava/lang/Math;->exp(D)D

    .line 57
    .line 58
    .line 59
    move-result-wide v4

    .line 60
    double-to-float v4, v4

    .line 61
    invoke-virtual {v3, v4}, Lrbn;->f(F)V

    .line 62
    .line 63
    .line 64
    :cond_3
    iget-object v4, v1, Lzeu;->f:Lzen;

    .line 65
    .line 66
    if-nez v4, :cond_4

    .line 67
    .line 68
    sget-object v5, Lzen;->a:Lzen;

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_4
    move-object v5, v4

    .line 72
    :goto_1
    iget v5, v5, Lzen;->b:I

    .line 73
    .line 74
    and-int/lit8 v5, v5, 0x4

    .line 75
    .line 76
    if-eqz v5, :cond_6

    .line 77
    .line 78
    if-nez v4, :cond_5

    .line 79
    .line 80
    sget-object v4, Lzen;->a:Lzen;

    .line 81
    .line 82
    :cond_5
    iget v4, v4, Lzen;->e:F

    .line 83
    .line 84
    float-to-double v4, v4

    .line 85
    invoke-static {v4, v5}, Ljava/lang/Math;->exp(D)D

    .line 86
    .line 87
    .line 88
    move-result-wide v4

    .line 89
    double-to-float v4, v4

    .line 90
    invoke-virtual {v3, v4}, Lrbn;->c(F)V

    .line 91
    .line 92
    .line 93
    :cond_6
    sget-object v4, Lrbq;->g:Lrbq;

    .line 94
    .line 95
    const v5, 0x7fffffff

    .line 96
    .line 97
    .line 98
    const v6, -0xaae64

    .line 99
    .line 100
    .line 101
    const/4 v7, 0x0

    .line 102
    const/4 v8, 0x0

    .line 103
    if-ne v2, v4, :cond_7

    .line 104
    .line 105
    invoke-virtual {v3}, Lrbn;->b()Lwys;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    invoke-static {}, Lrcl;->a()Lrck;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    iget-object v1, v1, Lzeu;->c:Laaxu;

    .line 114
    .line 115
    invoke-interface {v1, v8}, Laaxu;->get(I)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    check-cast v1, Lzev;

    .line 120
    .line 121
    iget-boolean v1, v1, Lzev;->d:Z

    .line 122
    .line 123
    invoke-virtual {v4, v1}, Lrck;->d(Z)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v4}, Lrck;->a()Lrcl;

    .line 127
    .line 128
    .line 129
    move-result-object v1

    .line 130
    invoke-virtual {v2, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    new-instance v1, Lqey;

    .line 134
    .line 135
    invoke-virtual {v3}, Lrbn;->a()Lrbo;

    .line 136
    .line 137
    .line 138
    move-result-object v2

    .line 139
    invoke-direct {v1, v6, v7, v2, v5}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 140
    .line 141
    .line 142
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 143
    .line 144
    .line 145
    move-result-object v7

    .line 146
    goto/16 :goto_7

    .line 147
    .line 148
    :cond_7
    iget-object v2, v1, Lzeu;->d:Ljava/lang/String;

    .line 149
    .line 150
    iget v4, v1, Lzeu;->e:I

    .line 151
    .line 152
    invoke-virtual {v2, v8, v4}, Ljava/lang/String;->offsetByCodePoints(II)I

    .line 153
    .line 154
    .line 155
    move-result v4

    .line 156
    new-instance v9, Ljava/util/ArrayList;

    .line 157
    .line 158
    iget-object v10, v1, Lzeu;->c:Laaxu;

    .line 159
    .line 160
    invoke-interface {v10}, Laaxu;->size()I

    .line 161
    .line 162
    .line 163
    move-result v10

    .line 164
    invoke-direct {v9, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 165
    .line 166
    .line 167
    const/4 v10, -0x1

    .line 168
    move v13, v8

    .line 169
    move v11, v10

    .line 170
    move v12, v11

    .line 171
    :goto_2
    iget-object v14, v1, Lzeu;->c:Laaxu;

    .line 172
    .line 173
    invoke-interface {v14}, Laaxu;->size()I

    .line 174
    .line 175
    .line 176
    move-result v14

    .line 177
    if-ge v13, v14, :cond_e

    .line 178
    .line 179
    iget-object v14, v1, Lzeu;->c:Laaxu;

    .line 180
    .line 181
    invoke-interface {v14, v13}, Laaxu;->get(I)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v14

    .line 185
    check-cast v14, Lzev;

    .line 186
    .line 187
    iget v15, v14, Lzev;->b:I

    .line 188
    .line 189
    invoke-virtual {v2, v8, v15}, Ljava/lang/String;->offsetByCodePoints(II)I

    .line 190
    .line 191
    .line 192
    move-result v15

    .line 193
    iget v5, v14, Lzev;->c:I

    .line 194
    .line 195
    invoke-virtual {v2, v8, v5}, Ljava/lang/String;->offsetByCodePoints(II)I

    .line 196
    .line 197
    .line 198
    move-result v5

    .line 199
    iget-object v6, v14, Lzev;->f:Laaxu;

    .line 200
    .line 201
    invoke-interface {v6}, Laaxu;->size()I

    .line 202
    .line 203
    .line 204
    move-result v6

    .line 205
    if-lez v6, :cond_8

    .line 206
    .line 207
    const/4 v6, 0x1

    .line 208
    goto :goto_3

    .line 209
    :cond_8
    move v6, v8

    .line 210
    :goto_3
    if-gt v15, v4, :cond_9

    .line 211
    .line 212
    if-gt v4, v5, :cond_9

    .line 213
    .line 214
    const/16 v16, 0x1

    .line 215
    .line 216
    goto :goto_4

    .line 217
    :cond_9
    move/from16 v16, v8

    .line 218
    .line 219
    :goto_4
    invoke-static {}, Lrcl;->a()Lrck;

    .line 220
    .line 221
    .line 222
    move-result-object v8

    .line 223
    iget-object v7, v14, Lzev;->f:Laaxu;

    .line 224
    .line 225
    invoke-static {v7}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 226
    .line 227
    .line 228
    move-result-object v7

    .line 229
    invoke-virtual {v8, v7}, Lrck;->f(Lwyx;)V

    .line 230
    .line 231
    .line 232
    sub-int/2addr v15, v4

    .line 233
    invoke-virtual {v8, v15}, Lrck;->e(I)V

    .line 234
    .line 235
    .line 236
    sub-int/2addr v5, v4

    .line 237
    invoke-virtual {v8, v5}, Lrck;->c(I)V

    .line 238
    .line 239
    .line 240
    iget-boolean v5, v14, Lzev;->d:Z

    .line 241
    .line 242
    invoke-virtual {v8, v5}, Lrck;->d(Z)V

    .line 243
    .line 244
    .line 245
    iget-object v5, v14, Lzev;->e:Laayf;

    .line 246
    .line 247
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 248
    .line 249
    .line 250
    move-result-object v5

    .line 251
    invoke-static {v5}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 252
    .line 253
    .line 254
    move-result-object v5

    .line 255
    invoke-virtual {v8, v5}, Lrck;->b(Lwze;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v9, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 259
    .line 260
    .line 261
    if-eqz v16, :cond_c

    .line 262
    .line 263
    if-gez v10, :cond_c

    .line 264
    .line 265
    if-gez v11, :cond_a

    .line 266
    .line 267
    move v11, v13

    .line 268
    :cond_a
    if-eqz v6, :cond_b

    .line 269
    .line 270
    move v10, v13

    .line 271
    goto :goto_5

    .line 272
    :cond_b
    if-ltz v12, :cond_c

    .line 273
    .line 274
    move v10, v12

    .line 275
    :cond_c
    :goto_5
    const/4 v5, 0x1

    .line 276
    if-ne v5, v6, :cond_d

    .line 277
    .line 278
    move v12, v13

    .line 279
    :cond_d
    add-int/lit8 v13, v13, 0x1

    .line 280
    .line 281
    const/4 v8, 0x0

    .line 282
    goto :goto_2

    .line 283
    :cond_e
    if-gez v10, :cond_f

    .line 284
    .line 285
    move v10, v11

    .line 286
    :cond_f
    if-gez v10, :cond_10

    .line 287
    .line 288
    const/4 v7, 0x0

    .line 289
    goto :goto_7

    .line 290
    :cond_10
    invoke-virtual {v9, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v2

    .line 294
    check-cast v2, Lrck;

    .line 295
    .line 296
    iget-object v4, v1, Lzeu;->c:Laaxu;

    .line 297
    .line 298
    invoke-interface {v4}, Laaxu;->size()I

    .line 299
    .line 300
    .line 301
    move-result v4

    .line 302
    if-lt v10, v4, :cond_11

    .line 303
    .line 304
    const-string v1, ""

    .line 305
    .line 306
    goto :goto_6

    .line 307
    :cond_11
    iget-object v4, v1, Lzeu;->c:Laaxu;

    .line 308
    .line 309
    invoke-interface {v4, v10}, Laaxu;->get(I)Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v4

    .line 313
    check-cast v4, Lzev;

    .line 314
    .line 315
    iget-object v1, v1, Lzeu;->d:Ljava/lang/String;

    .line 316
    .line 317
    iget v5, v4, Lzev;->b:I

    .line 318
    .line 319
    const/4 v6, 0x0

    .line 320
    invoke-virtual {v1, v6, v5}, Ljava/lang/String;->offsetByCodePoints(II)I

    .line 321
    .line 322
    .line 323
    move-result v5

    .line 324
    iget v4, v4, Lzev;->c:I

    .line 325
    .line 326
    invoke-virtual {v1, v6, v4}, Ljava/lang/String;->offsetByCodePoints(II)I

    .line 327
    .line 328
    .line 329
    move-result v4

    .line 330
    invoke-virtual {v1, v5, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object v1

    .line 334
    :goto_6
    iput-object v1, v2, Lrck;->a:Ljava/lang/String;

    .line 335
    .line 336
    invoke-virtual {v3}, Lrbn;->b()Lwys;

    .line 337
    .line 338
    .line 339
    move-result-object v1

    .line 340
    invoke-static {v9}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 341
    .line 342
    .line 343
    move-result-object v2

    .line 344
    new-instance v4, Lfoh;

    .line 345
    .line 346
    const/16 v5, 0x11

    .line 347
    .line 348
    invoke-direct {v4, v5}, Lfoh;-><init>(I)V

    .line 349
    .line 350
    .line 351
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    sget-object v4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 356
    .line 357
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object v2

    .line 361
    check-cast v2, Ljava/lang/Iterable;

    .line 362
    .line 363
    invoke-virtual {v1, v2}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 364
    .line 365
    .line 366
    new-instance v1, Lqey;

    .line 367
    .line 368
    invoke-virtual {v3}, Lrbn;->a()Lrbo;

    .line 369
    .line 370
    .line 371
    move-result-object v2

    .line 372
    const v3, 0x7fffffff

    .line 373
    .line 374
    .line 375
    const v4, -0xaae64

    .line 376
    .line 377
    .line 378
    const/4 v5, 0x0

    .line 379
    invoke-direct {v1, v4, v5, v2, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 380
    .line 381
    .line 382
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 383
    .line 384
    .line 385
    move-result-object v7

    .line 386
    :goto_7
    if-eqz v7, :cond_13

    .line 387
    .line 388
    invoke-static {}, La;->ak()Z

    .line 389
    .line 390
    .line 391
    move-result v1

    .line 392
    if-eqz v1, :cond_12

    .line 393
    .line 394
    iget-object v0, v0, Lgcm;->b:Lpac;

    .line 395
    .line 396
    invoke-interface {v0, v7}, Lpac;->h(Lojj;)V

    .line 397
    .line 398
    .line 399
    goto :goto_8

    .line 400
    :cond_12
    sget-object v1, Lnqi;->b:Lnqi;

    .line 401
    .line 402
    new-instance v2, Lfmk;

    .line 403
    .line 404
    const/16 v3, 0xf

    .line 405
    .line 406
    invoke-direct {v2, v0, v7, v3}, Lfmk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 407
    .line 408
    .line 409
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 410
    .line 411
    .line 412
    :cond_13
    :goto_8
    return-void
.end method

.method public final declared-synchronized k(I)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput p1, p0, Lgcm;->k:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-void

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw p1

    .line 8
    :catchall_0
    move-exception p1

    .line 9
    goto :goto_0
.end method

.method public final declared-synchronized l(Z)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-boolean p1, p0, Lgcm;->J:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Ljava/lang/Object;->notifyAll()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method

.method public final declared-synchronized m(Z)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-boolean p1, p0, Lgcm;->K:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Ljava/lang/Object;->notifyAll()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method

.method public final n()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lgcm;->f:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lgcm;->x()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v3, 0x3

    .line 12
    if-ne v0, v3, :cond_0

    .line 13
    .line 14
    move v0, v1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    move v0, v2

    .line 17
    :goto_0
    iget-object p0, p0, Lgcm;->P:Ladxy;

    .line 18
    .line 19
    iget-object p0, p0, Ladxy;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 22
    .line 23
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->D()Lsmk;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    iget-boolean p0, p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->e:Z

    .line 28
    .line 29
    if-nez p0, :cond_1

    .line 30
    .line 31
    if-nez v0, :cond_2

    .line 32
    .line 33
    :cond_1
    move v1, v2

    .line 34
    :cond_2
    invoke-interface {v3, v1}, Lsmk;->e(Z)V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final o(Lzgb;)V
    .locals 3

    .line 1
    iget v0, p1, Lzgb;->h:I

    .line 2
    .line 3
    invoke-static {v0}, La;->at(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    :cond_0
    iput v0, p0, Lgcm;->D:I

    .line 11
    .line 12
    iget-object v0, p1, Lzgb;->c:Ljava/lang/String;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    iput v0, p0, Lgcm;->g:I

    .line 19
    .line 20
    iget-object v0, p1, Lzgb;->d:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    iput v0, p0, Lgcm;->h:I

    .line 27
    .line 28
    iget-boolean v1, p0, Lgcm;->B:Z

    .line 29
    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    iget v1, p0, Lgcm;->D:I

    .line 33
    .line 34
    const/4 v2, 0x2

    .line 35
    if-eq v1, v2, :cond_3

    .line 36
    .line 37
    :cond_1
    iget v1, p0, Lgcm;->g:I

    .line 38
    .line 39
    if-nez v1, :cond_2

    .line 40
    .line 41
    if-nez v0, :cond_2

    .line 42
    .line 43
    iget-object p0, p0, Lgcm;->b:Lpac;

    .line 44
    .line 45
    invoke-interface {p0}, Lpac;->j()V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    iget-object p0, p0, Lgcm;->b:Lpac;

    .line 50
    .line 51
    iget-object v2, p1, Lzgb;->c:Ljava/lang/String;

    .line 52
    .line 53
    iget-object p1, p1, Lzgb;->d:Ljava/lang/String;

    .line 54
    .line 55
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-virtual {v2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    invoke-interface {p0, v1, v0, p1}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 68
    .line 69
    .line 70
    :cond_3
    :goto_0
    return-void
.end method

.method public final p(Z)V
    .locals 13

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 6
    .line 7
    .line 8
    move-result-wide v2

    .line 9
    monitor-enter p0

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    :try_start_0
    iget-object v4, p0, Lgcm;->t:Lgcl;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v4, p0, Lgcm;->u:Lgcl;

    .line 16
    .line 17
    :goto_0
    if-eqz p1, :cond_1

    .line 18
    .line 19
    iget-object v5, p0, Lgcm;->H:Lycb;

    .line 20
    .line 21
    goto :goto_1

    .line 22
    :cond_1
    iget-object v5, p0, Lgcm;->I:Lycb;

    .line 23
    .line 24
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 25
    const/4 v6, 0x2

    .line 26
    const/4 v7, 0x1

    .line 27
    const/4 v8, 0x0

    .line 28
    if-eqz v4, :cond_3

    .line 29
    .line 30
    invoke-virtual {v4}, Lgcl;->b()Z

    .line 31
    .line 32
    .line 33
    move-result v9

    .line 34
    if-eqz v9, :cond_3

    .line 35
    .line 36
    invoke-interface {v5, v8}, Lycb;->cancel(Z)Z

    .line 37
    .line 38
    .line 39
    invoke-virtual {v4}, Lgcl;->a()V

    .line 40
    .line 41
    .line 42
    iget-boolean v5, v4, Lgcl;->a:Z

    .line 43
    .line 44
    if-nez p1, :cond_2

    .line 45
    .line 46
    iget-object v9, p0, Lgcm;->b:Lpac;

    .line 47
    .line 48
    invoke-interface {v9}, Lpac;->R()Lqhw;

    .line 49
    .line 50
    .line 51
    move-result-object v9

    .line 52
    sget-object v10, Lgbi;->G:Lgbi;

    .line 53
    .line 54
    iget-boolean v4, v4, Lgcl;->a:Z

    .line 55
    .line 56
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    new-array v11, v6, [Ljava/lang/Object;

    .line 61
    .line 62
    sget-object v12, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 63
    .line 64
    aput-object v12, v11, v8

    .line 65
    .line 66
    aput-object v4, v11, v7

    .line 67
    .line 68
    invoke-interface {v9, v10, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    :cond_2
    move v4, v7

    .line 72
    goto :goto_2

    .line 73
    :cond_3
    move v4, v8

    .line 74
    move v5, v4

    .line 75
    :goto_2
    sget-object v9, Lgbn;->j:Lomh;

    .line 76
    .line 77
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v9

    .line 81
    check-cast v9, Ljava/lang/Boolean;

    .line 82
    .line 83
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 84
    .line 85
    .line 86
    move-result v9

    .line 87
    if-eqz v9, :cond_7

    .line 88
    .line 89
    if-nez p1, :cond_4

    .line 90
    .line 91
    if-eqz v4, :cond_4

    .line 92
    .line 93
    move v0, v7

    .line 94
    goto :goto_3

    .line 95
    :cond_4
    move v0, v8

    .line 96
    :goto_3
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 97
    .line 98
    iget-wide v9, p0, Lgcm;->x:J

    .line 99
    .line 100
    invoke-virtual {v1, v9, v10}, Ljava/util/concurrent/TimeUnit;->toNanos(J)J

    .line 101
    .line 102
    .line 103
    move-result-wide v9

    .line 104
    add-long/2addr v2, v9

    .line 105
    move v1, v8

    .line 106
    move v9, v1

    .line 107
    :goto_4
    if-nez v0, :cond_6

    .line 108
    .line 109
    invoke-direct {p0, p1, v2, v3}, Lgcm;->z(ZJ)Lgcl;

    .line 110
    .line 111
    .line 112
    move-result-object v10

    .line 113
    if-eqz v10, :cond_d

    .line 114
    .line 115
    invoke-virtual {v10}, Lgcl;->a()V

    .line 116
    .line 117
    .line 118
    iget-boolean v9, v10, Lgcl;->a:Z

    .line 119
    .line 120
    if-nez p1, :cond_5

    .line 121
    .line 122
    iget-object v0, p0, Lgcm;->b:Lpac;

    .line 123
    .line 124
    invoke-interface {v0}, Lpac;->R()Lqhw;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    sget-object v1, Lgbi;->G:Lgbi;

    .line 129
    .line 130
    iget-boolean v10, v10, Lgcl;->a:Z

    .line 131
    .line 132
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 133
    .line 134
    .line 135
    move-result-object v10

    .line 136
    new-array v11, v6, [Ljava/lang/Object;

    .line 137
    .line 138
    sget-object v12, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 139
    .line 140
    aput-object v12, v11, v8

    .line 141
    .line 142
    aput-object v10, v11, v7

    .line 143
    .line 144
    invoke-interface {v0, v1, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    move v0, v7

    .line 148
    :cond_5
    move v1, v7

    .line 149
    goto :goto_4

    .line 150
    :cond_6
    invoke-virtual {p0, v8}, Lgcm;->l(Z)V

    .line 151
    .line 152
    .line 153
    goto :goto_8

    .line 154
    :cond_7
    monitor-enter p0

    .line 155
    :goto_5
    :try_start_1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 156
    .line 157
    .line 158
    move-result-wide v2

    .line 159
    sub-long/2addr v2, v0

    .line 160
    iget-wide v9, p0, Lgcm;->x:J

    .line 161
    .line 162
    cmp-long v2, v2, v9

    .line 163
    .line 164
    if-gez v2, :cond_8

    .line 165
    .line 166
    invoke-direct {p0, p1}, Lgcm;->D(Z)Z

    .line 167
    .line 168
    .line 169
    move-result v2

    .line 170
    if-eqz v2, :cond_8

    .line 171
    .line 172
    goto :goto_5

    .line 173
    :cond_8
    if-eqz p1, :cond_9

    .line 174
    .line 175
    iget-object v0, p0, Lgcm;->t:Lgcl;

    .line 176
    .line 177
    goto :goto_6

    .line 178
    :cond_9
    iget-object v0, p0, Lgcm;->u:Lgcl;

    .line 179
    .line 180
    :goto_6
    if-eqz p1, :cond_a

    .line 181
    .line 182
    iget-object v1, p0, Lgcm;->H:Lycb;

    .line 183
    .line 184
    goto :goto_7

    .line 185
    :cond_a
    iget-object v1, p0, Lgcm;->I:Lycb;

    .line 186
    .line 187
    :goto_7
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 188
    if-eqz v0, :cond_c

    .line 189
    .line 190
    invoke-virtual {v0}, Lgcl;->b()Z

    .line 191
    .line 192
    .line 193
    move-result v2

    .line 194
    if-eqz v2, :cond_c

    .line 195
    .line 196
    invoke-interface {v1, v8}, Lycb;->cancel(Z)Z

    .line 197
    .line 198
    .line 199
    invoke-virtual {v0}, Lgcl;->a()V

    .line 200
    .line 201
    .line 202
    iget-boolean v9, v0, Lgcl;->a:Z

    .line 203
    .line 204
    if-nez p1, :cond_b

    .line 205
    .line 206
    iget-object v1, p0, Lgcm;->b:Lpac;

    .line 207
    .line 208
    invoke-interface {v1}, Lpac;->R()Lqhw;

    .line 209
    .line 210
    .line 211
    move-result-object v1

    .line 212
    sget-object v2, Lgbi;->G:Lgbi;

    .line 213
    .line 214
    iget-boolean v0, v0, Lgcl;->a:Z

    .line 215
    .line 216
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    new-array v3, v6, [Ljava/lang/Object;

    .line 221
    .line 222
    sget-object v10, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 223
    .line 224
    aput-object v10, v3, v8

    .line 225
    .line 226
    aput-object v0, v3, v7

    .line 227
    .line 228
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    :cond_b
    move v1, v7

    .line 232
    goto :goto_8

    .line 233
    :cond_c
    move v1, v8

    .line 234
    move v9, v1

    .line 235
    :cond_d
    :goto_8
    const-string v0, "InputContextProxy.java"

    .line 236
    .line 237
    monitor-enter p0

    .line 238
    if-eqz p1, :cond_e

    .line 239
    .line 240
    :try_start_2
    iget-boolean v2, p0, Lgcm;->K:Z

    .line 241
    .line 242
    if-eqz v2, :cond_f

    .line 243
    .line 244
    iput-boolean v8, p0, Lgcm;->K:Z

    .line 245
    .line 246
    sget-object v2, Lgcm;->a:Lxhg;

    .line 247
    .line 248
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object v2

    .line 252
    check-cast v2, Lxhd;

    .line 253
    .line 254
    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    .line 255
    .line 256
    const-string v10, "waitForDecoderResponse"

    .line 257
    .line 258
    const/16 v11, 0x6cc

    .line 259
    .line 260
    invoke-interface {v2, v3, v10, v11, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    check-cast v0, Lxhd;

    .line 265
    .line 266
    const-string v2, "Timed out while waiting for suggestion fetch request."

    .line 267
    .line 268
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    goto :goto_9

    .line 272
    :cond_e
    iget-boolean v2, p0, Lgcm;->J:Z

    .line 273
    .line 274
    if-eqz v2, :cond_f

    .line 275
    .line 276
    iput-boolean v8, p0, Lgcm;->J:Z

    .line 277
    .line 278
    iput-boolean v7, p0, Lgcm;->v:Z

    .line 279
    .line 280
    sget-object v2, Lgcm;->a:Lxhg;

    .line 281
    .line 282
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 283
    .line 284
    .line 285
    move-result-object v2

    .line 286
    check-cast v2, Lxhd;

    .line 287
    .line 288
    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    .line 289
    .line 290
    const-string v10, "waitForDecoderResponse"

    .line 291
    .line 292
    const/16 v11, 0x6d0

    .line 293
    .line 294
    invoke-interface {v2, v3, v10, v11, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    check-cast v0, Lxhd;

    .line 299
    .line 300
    const-string v2, "Timed out while waiting for gesture finish."

    .line 301
    .line 302
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    :cond_f
    :goto_9
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 306
    iget-object p0, p0, Lgcm;->b:Lpac;

    .line 307
    .line 308
    invoke-interface {p0}, Lpac;->R()Lqhw;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    if-eqz p1, :cond_10

    .line 313
    .line 314
    sget-object p1, Lgbi;->F:Lgbi;

    .line 315
    .line 316
    goto :goto_a

    .line 317
    :cond_10
    sget-object p1, Lgbi;->H:Lgbi;

    .line 318
    .line 319
    :goto_a
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    const/4 v2, 0x4

    .line 324
    new-array v2, v2, [Ljava/lang/Object;

    .line 325
    .line 326
    aput-object v0, v2, v8

    .line 327
    .line 328
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 329
    .line 330
    .line 331
    move-result-object v0

    .line 332
    aput-object v0, v2, v7

    .line 333
    .line 334
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    aput-object v0, v2, v6

    .line 339
    .line 340
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    const/4 v1, 0x3

    .line 345
    aput-object v0, v2, v1

    .line 346
    .line 347
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 348
    .line 349
    .line 350
    return-void

    .line 351
    :goto_b
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 352
    throw p1

    .line 353
    :catchall_0
    move-exception p1

    .line 354
    goto :goto_b

    .line 355
    :goto_c
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 356
    throw p1

    .line 357
    :catchall_1
    move-exception p1

    .line 358
    goto :goto_c

    .line 359
    :goto_d
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 360
    throw p1

    .line 361
    :catchall_2
    move-exception p1

    .line 362
    goto :goto_d
.end method

.method public final q(Lzdz;Lzei;Lzek;ZJJLqjx;)Z
    .locals 27

    move-object/from16 v1, p0

    move-object/from16 v0, p1

    move-object/from16 v2, p2

    move-wide/from16 v4, p7

    move-object/from16 v6, p9

    const-string v7, "InputContextProxy.applyClientDiffInternal"

    invoke-static {v7}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 1
    :try_start_0
    monitor-enter p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_a

    :try_start_1
    iget-wide v7, v1, Lgcm;->l:J

    iget v9, v1, Lgcm;->k:I

    int-to-long v9, v9

    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_9

    cmp-long v11, v7, p5

    const-string v12, "InputContextProxy.java"

    const/16 v16, 0x5

    const/16 v17, 0x4

    const/16 v18, 0x3

    const/16 v19, 0x2

    if-lez v11, :cond_2

    :try_start_2
    iget-object v3, v1, Lgcm;->b:Lpac;

    .line 2
    invoke-interface {v3}, Lpac;->R()Lqhw;

    move-result-object v3

    sget-object v6, Lgbi;->V:Lgbi;

    iget v11, v2, Lzei;->K:I

    .line 3
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    sub-long v20, v7, p5

    .line 4
    invoke-static/range {v20 .. v21}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v20

    const/16 v21, 0x1

    iget v14, v0, Lzdz;->c:I

    .line 5
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v14

    const/16 v22, 0x0

    iget v15, v0, Lzdz;->b:I

    and-int/lit8 v15, v15, 0x2

    if-eqz v15, :cond_0

    move/from16 v15, v21

    goto :goto_0

    :cond_0
    move/from16 v15, v22

    .line 6
    :goto_0
    invoke-static {v15}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v15

    iget v13, v0, Lzdz;->b:I

    and-int/lit8 v13, v13, 0x4

    if-eqz v13, :cond_1

    move/from16 v13, v21

    goto :goto_1

    :cond_1
    move/from16 v13, v22

    .line 7
    :goto_1
    invoke-static {v13}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v13

    .line 8
    invoke-static/range {p5 .. p6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v24

    move-wide/from16 v25, v7

    const/4 v7, 0x6

    new-array v7, v7, [Ljava/lang/Object;

    aput-object v11, v7, v22

    aput-object v20, v7, v21

    aput-object v14, v7, v19

    aput-object v15, v7, v18

    aput-object v13, v7, v17

    aput-object v24, v7, v16

    .line 9
    invoke-interface {v3, v6, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 10
    invoke-direct {v1, v0, v4, v5}, Lgcm;->C(Lzdz;J)V

    sget-object v1, Lgcm;->a:Lxhg;

    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    move-result-object v1

    .line 11
    check-cast v1, Lxhd;

    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    const-string v4, "applyClientDiffInternal"

    const/16 v5, 0x3b9

    invoke-interface {v1, v3, v4, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    const-string v3, "Ignore [%s] diff due to stale request: %d<%d, inputStateId=%s, lastInputStateId=%d"

    .line 12
    invoke-static {v2}, Lgcm;->e(Lzei;)Ljava/lang/String;

    move-result-object v2

    .line 13
    invoke-static/range {v25 .. v26}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    iget v0, v0, Lzdz;->c:I

    .line 14
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    .line 15
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v5

    move-object/from16 p5, v0

    move-object/from16 p0, v1

    move-object/from16 p2, v2

    move-object/from16 p1, v3

    move-object/from16 p4, v4

    move-object/from16 p6, v5

    move-object/from16 p3, v24

    .line 16
    invoke-interface/range {p0 .. p6}, Lxhd;->Q(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    goto/16 :goto_4

    :cond_2
    move-wide/from16 v25, v7

    const/16 v21, 0x1

    const/16 v22, 0x0

    iget v7, v0, Lzdz;->c:I

    int-to-long v13, v7

    cmp-long v8, v9, v13

    if-ltz v8, :cond_5

    .line 17
    invoke-direct {v1, v0, v4, v5}, Lgcm;->C(Lzdz;J)V

    iget-object v1, v1, Lgcm;->b:Lpac;

    .line 18
    invoke-interface {v1}, Lpac;->R()Lqhw;

    move-result-object v1

    sget-object v3, Lgbi;->W:Lgbi;

    iget v4, v2, Lzei;->K:I

    .line 19
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    iget v5, v0, Lzdz;->c:I

    int-to-long v5, v5

    sub-long v5, v9, v5

    .line 20
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v5

    iget v6, v0, Lzdz;->c:I

    .line 21
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    iget v7, v0, Lzdz;->b:I

    and-int/lit8 v7, v7, 0x2

    if-eqz v7, :cond_3

    move/from16 v7, v21

    goto :goto_2

    :cond_3
    move/from16 v7, v22

    .line 22
    :goto_2
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v7

    iget v8, v0, Lzdz;->b:I

    and-int/lit8 v8, v8, 0x4

    if-eqz v8, :cond_4

    move/from16 v8, v21

    goto :goto_3

    :cond_4
    move/from16 v8, v22

    .line 23
    :goto_3
    invoke-static {v8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v8

    .line 24
    invoke-static/range {p5 .. p6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v11

    const/4 v13, 0x6

    new-array v13, v13, [Ljava/lang/Object;

    aput-object v4, v13, v22

    aput-object v5, v13, v21

    aput-object v6, v13, v19

    aput-object v7, v13, v18

    aput-object v8, v13, v17

    aput-object v11, v13, v16

    .line 25
    invoke-interface {v1, v3, v13}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    sget-object v1, Lgcm;->a:Lxhg;

    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    move-result-object v1

    .line 26
    check-cast v1, Lxhd;

    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    const-string v4, "applyClientDiffInternal"

    const/16 v5, 0x3ce

    invoke-interface {v1, v3, v4, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    const-string v3, "Ignore [%s] diff due to stale input state: %d<%d, requestId=%s, lastServicedRequestId=%d"

    .line 27
    invoke-static {v2}, Lgcm;->e(Lzei;)Ljava/lang/String;

    move-result-object v2

    iget v0, v0, Lzdz;->c:I

    .line 28
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    .line 29
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    .line 30
    invoke-static/range {v25 .. v26}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v5

    move-object/from16 p3, v0

    move-object/from16 p0, v1

    move-object/from16 p2, v2

    move-object/from16 p1, v3

    move-object/from16 p4, v4

    move-object/from16 p6, v5

    move-object/from16 p5, v11

    .line 31
    invoke-interface/range {p0 .. p6}, Lxhd;->Q(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    :goto_4
    move/from16 v15, v22

    goto/16 :goto_34

    .line 32
    :cond_5
    invoke-virtual {v1, v7}, Lgcm;->k(I)V

    sget-object v7, Lzei;->l:Lzei;

    if-ne v2, v7, :cond_9

    sget-object v7, Lgcm;->a:Lxhg;

    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    move-result-object v7

    .line 33
    check-cast v7, Lxhd;

    const-string v8, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    const-string v9, "applyClientDiffInternal"

    const/16 v10, 0x3db

    invoke-interface {v7, v8, v9, v10, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v7

    check-cast v7, Lxhd;

    const-string v8, "applyClientDiffInternal(): hasTextFieldDiff=%s, hasKeyboardDiff=%s, hasSuggestionDiff=%s"

    iget v9, v0, Lzdz;->b:I

    and-int/lit8 v9, v9, 0x2

    if-eqz v9, :cond_6

    move/from16 v9, v21

    goto :goto_5

    :cond_6
    move/from16 v9, v22

    .line 34
    :goto_5
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v9

    iget v10, v0, Lzdz;->b:I

    and-int/lit8 v10, v10, 0x8

    if-eqz v10, :cond_7

    move/from16 v10, v21

    goto :goto_6

    :cond_7
    move/from16 v10, v22

    .line 35
    :goto_6
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v10

    iget v11, v0, Lzdz;->b:I

    and-int/lit8 v11, v11, 0x4

    if-eqz v11, :cond_8

    move/from16 v11, v21

    goto :goto_7

    :cond_8
    move/from16 v11, v22

    .line 36
    :goto_7
    invoke-static {v11}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v11

    .line 37
    invoke-interface {v7, v8, v9, v10, v11}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    :cond_9
    invoke-virtual {v1}, Lgcm;->u()Z

    move-result v7

    const/4 v8, 0x0

    if-eqz v7, :cond_b

    iget v7, v1, Lgcm;->D:I

    iget v9, v0, Lzdz;->i:I

    invoke-static {v9}, La;->at(I)I

    move-result v9

    if-nez v9, :cond_a

    move/from16 v9, v21

    :cond_a
    if-eq v7, v9, :cond_b

    iget-object v7, v1, Lgcm;->b:Lpac;

    iget v9, v1, Lgcm;->g:I

    iget v10, v1, Lgcm;->h:I

    .line 38
    invoke-interface {v7, v9, v10, v8}, Lpac;->t(IILjava/lang/CharSequence;)V

    :cond_b
    iget v7, v0, Lzdz;->i:I

    invoke-static {v7}, La;->at(I)I

    move-result v7

    if-nez v7, :cond_c

    move/from16 v7, v21

    :cond_c
    iput v7, v1, Lgcm;->D:I

    iget v7, v0, Lzdz;->b:I

    and-int/lit8 v7, v7, 0x2

    if-eqz v7, :cond_10

    sget-object v7, Lzei;->j:Lzei;

    if-eq v2, v7, :cond_d

    sget-object v7, Lzei;->n:Lzei;

    if-eq v2, v7, :cond_d

    move/from16 v2, v22

    iput-boolean v2, v1, Lgcm;->w:Z

    .line 39
    :cond_d
    iget-object v2, v1, Lgcm;->N:Lzdz;

    if-eqz p4, :cond_e

    .line 40
    invoke-static {v2, v0}, Lgcn;->a(Lzdz;Lzdz;)Lzdz;

    move-result-object v2

    iput-object v2, v1, Lgcm;->N:Lzdz;

    goto :goto_8

    :cond_e
    if-eqz v2, :cond_f

    .line 41
    invoke-static {v2, v0}, Lgcn;->a(Lzdz;Lzdz;)Lzdz;

    move-result-object v2

    iput-object v2, v1, Lgcm;->N:Lzdz;

    .line 42
    invoke-direct {v1, v2, v4, v5, v6}, Lgcm;->B(Lzdz;JLqjx;)V

    iput-object v8, v1, Lgcm;->N:Lzdz;

    goto :goto_8

    .line 43
    :cond_f
    invoke-direct {v1, v0, v4, v5, v6}, Lgcm;->B(Lzdz;JLqjx;)V

    .line 44
    :cond_10
    :goto_8
    iget v2, v0, Lzdz;->b:I

    and-int/lit8 v2, v2, 0x2

    if-nez v2, :cond_11

    iget-object v2, v1, Lgcm;->N:Lzdz;

    if-eqz v2, :cond_11

    .line 45
    invoke-direct {v1, v2, v4, v5, v6}, Lgcm;->B(Lzdz;JLqjx;)V

    iput-object v8, v1, Lgcm;->N:Lzdz;

    :cond_11
    iget v2, v0, Lzdz;->b:I

    and-int/lit8 v2, v2, 0x8

    if-eqz v2, :cond_16

    const-string v2, "InputContextProxy.applyClientDiff-KeyboardDiff"

    .line 46
    new-instance v7, Lrxm;

    .line 47
    invoke-direct {v7, v2}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_a

    :try_start_3
    iget-object v2, v0, Lzdz;->f:Lzfr;

    if-nez v2, :cond_12

    .line 48
    sget-object v2, Lzfr;->a:Lzfr;

    :cond_12
    iget v2, v2, Lzfr;->b:I

    invoke-static {v2}, La;->at(I)I

    move-result v2

    if-nez v2, :cond_13

    move/from16 v2, v21

    move v9, v2

    goto :goto_9

    :cond_13
    move/from16 v9, v21

    .line 49
    :goto_9
    invoke-virtual {v1, v2, v9}, Lgcm;->y(IZ)V

    iget-object v2, v0, Lzdz;->f:Lzfr;

    if-nez v2, :cond_14

    sget-object v9, Lzfr;->a:Lzfr;

    goto :goto_a

    :cond_14
    move-object v9, v2

    :goto_a
    iget-object v9, v9, Lzfr;->c:Laaxu;

    iput-object v9, v1, Lgcm;->j:Ljava/util/List;

    iget-object v9, v1, Lgcm;->p:Lgck;

    if-nez v2, :cond_15

    sget-object v2, Lzfr;->a:Lzfr;

    :cond_15
    iget-object v2, v2, Lzfr;->c:Laaxu;

    const-string v10, "InputContextApplicator.updateDynamicKeyMappings"

    .line 50
    invoke-static {v10}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 51
    :try_start_4
    new-instance v10, Lqey;

    const/16 v11, -0x2753

    const v12, 0x7fffffff

    .line 52
    invoke-direct {v10, v11, v8, v2, v12}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 53
    invoke-static {v10}, Lojj;->d(Lqey;)Lojj;

    move-result-object v2

    iget-object v9, v9, Lgck;->d:Lpac;

    .line 54
    invoke-interface {v9, v2}, Lpac;->h(Lojj;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 55
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 56
    :try_start_6
    invoke-virtual {v7}, Lrxm;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_a

    goto :goto_c

    :catchall_0
    move-exception v0

    .line 57
    :try_start_7
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    :catchall_1
    move-exception v0

    move-object v1, v0

    .line 58
    :try_start_8
    invoke-virtual {v7}, Lrxm;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    goto :goto_b

    :catchall_2
    move-exception v0

    :try_start_9
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_b
    throw v1

    .line 59
    :cond_16
    :goto_c
    invoke-virtual {v1}, Lgcm;->h()V

    iget v2, v0, Lzdz;->b:I

    and-int/lit8 v2, v2, 0x4

    if-eqz v2, :cond_64

    const-string v2, "InputContextProxy.applyClientDiff-SuggestionDiff"

    .line 60
    new-instance v7, Lrxm;

    .line 61
    invoke-direct {v7, v2}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_a

    :try_start_a
    const-string v2, "InputContextProxy.java"

    iget-object v9, v1, Lgcm;->q:Lgdh;

    iget-object v10, v0, Lzdz;->e:Lzgu;
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    if-nez v10, :cond_17

    .line 62
    :try_start_b
    sget-object v10, Lzgu;->a:Lzgu;
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    :cond_17
    :try_start_c
    iget-object v11, v1, Lgcm;->s:Lxaf;

    move-object v13, v8

    const/4 v12, 0x0

    :goto_d
    iget-object v14, v10, Lzgu;->d:Laaxu;

    .line 63
    invoke-interface {v14}, Laaxu;->size()I

    move-result v14

    if-ge v12, v14, :cond_38

    iget-object v14, v10, Lzgu;->d:Laaxu;

    .line 64
    invoke-interface {v14, v12}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Lzeg;

    iget v15, v14, Lzeg;->p:I

    invoke-static {v15}, Lzdp;->b(I)Lzdp;

    move-result-object v15
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    if-nez v15, :cond_18

    :try_start_d
    sget-object v15, Lzdp;->a:Lzdp;
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 65
    :cond_18
    :try_start_e
    invoke-interface {v11, v15}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v15
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    if-eqz v15, :cond_19

    :try_start_f
    iget v15, v14, Lzeg;->d:I
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_3

    move-object/from16 p2, v7

    move-object v3, v8

    move-object/from16 v20, v11

    goto/16 :goto_16

    .line 66
    :cond_19
    :try_start_10
    iget v15, v14, Lzeg;->d:I

    invoke-static {v15}, Lzdq;->b(I)Lzdq;

    move-result-object v15
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_5

    if-nez v15, :cond_1a

    :try_start_11
    sget-object v15, Lzdq;->a:Lzdq;
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_3

    :cond_1a
    :try_start_12
    sget-object v8, Lzdq;->d:Lzdq;

    if-ne v15, v8, :cond_32

    iget-object v8, v9, Lgdh;->f:Lwsj;

    .line 67
    invoke-interface {v8}, Lwsj;->get()Ljava/lang/Object;

    move-result-object v15

    .line 68
    invoke-interface {v8}, Lwsj;->get()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lhac;

    invoke-virtual {v8}, Lhac;->d()Loee;

    move-result-object v8

    .line 69
    sget-object v20, Lgjf;->b:Lomh;

    invoke-interface/range {v20 .. v20}, Lomh;->g()Ljava/lang/Object;

    move-result-object v20

    check-cast v20, Ljava/lang/Boolean;

    invoke-virtual/range {v20 .. v20}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v20

    if-eqz v20, :cond_2e

    .line 70
    move-object/from16 v20, v15

    check-cast v20, Lhac;

    .line 71
    invoke-virtual/range {v20 .. v20}, Lhac;->d()Loee;

    move-result-object v4

    iget-object v5, v14, Lzeg;->e:Ljava/lang/String;

    .line 72
    invoke-virtual {v4, v5}, Loee;->h(Ljava/lang/String;)Lwyx;

    move-result-object v4

    .line 73
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    move-result v4

    if-nez v4, :cond_2e

    .line 74
    iget-object v4, v14, Lzeg;->e:Ljava/lang/String;

    .line 75
    move-object v5, v15

    check-cast v5, Lhac;

    .line 76
    invoke-virtual {v5}, Lhac;->d()Loee;

    move-result-object v5

    invoke-virtual {v5, v4}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    .line 77
    check-cast v15, Lhac;

    .line 78
    invoke-virtual {v15, v4}, Lhac;->g(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_5

    if-nez v15, :cond_1b

    .line 79
    :try_start_13
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_2e

    sget-object v5, Lgjf;->d:Lrfi;

    .line 80
    invoke-virtual {v5, v4}, Lrfh;->k(Ljava/lang/Object;)Z

    move-result v4
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_3

    if-nez v4, :cond_2e

    move-object/from16 p2, v7

    move-object/from16 v20, v11

    const/4 v3, 0x0

    goto/16 :goto_15

    :catchall_3
    move-exception v0

    move-object v1, v0

    move-object/from16 p2, v7

    goto/16 :goto_2c

    .line 81
    :cond_1b
    :try_start_14
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v20

    if-nez v20, :cond_29

    if-nez v4, :cond_1c

    move-object/from16 p2, v7

    move-object/from16 v20, v11

    const/4 v5, 0x0

    goto/16 :goto_13

    :cond_1c
    if-eqz v5, :cond_1d

    .line 82
    invoke-virtual {v8, v15}, Loee;->d(Ljava/lang/String;)Loer;

    move-result-object v15

    if-nez v15, :cond_1e

    :cond_1d
    move-object/from16 p2, v7

    move-object/from16 v20, v11

    goto :goto_10

    :cond_1e
    iget-object v15, v15, Loer;->b:Laaxu;

    .line 83
    invoke-interface {v15}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v15

    :goto_e
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    move-result v20

    if-eqz v20, :cond_21

    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v20
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_5

    move-object/from16 p2, v7

    :try_start_15
    move-object/from16 v7, v20

    check-cast v7, Loeq;

    move-object/from16 v20, v11

    iget v11, v7, Loeq;->b:I

    move-object/from16 p4, v15

    invoke-static {v11}, La;->av(I)I

    move-result v15

    move/from16 v3, v19

    if-ne v15, v3, :cond_20

    const/4 v3, 0x1

    if-ne v11, v3, :cond_1f

    iget-object v3, v7, Loeq;->c:Ljava/lang/Object;

    .line 84
    check-cast v3, Ljava/lang/Integer;

    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    move-result v3

    invoke-static {v3}, La;->ay(I)I

    move-result v3

    if-nez v3, :cond_22

    :cond_1f
    const/4 v3, 0x1

    goto :goto_f

    :cond_20
    move-object/from16 v7, p2

    move-object/from16 v15, p4

    move/from16 v19, v3

    move-object/from16 v11, v20

    goto :goto_e

    :cond_21
    move-object/from16 p2, v7

    move-object/from16 v20, v11

    const/4 v3, 0x0

    :cond_22
    :goto_f
    if-nez v3, :cond_23

    :goto_10
    move-object v5, v4

    goto/16 :goto_13

    .line 85
    :cond_23
    invoke-virtual {v8, v4}, Loee;->d(Ljava/lang/String;)Loer;

    move-result-object v7

    if-eqz v7, :cond_26

    .line 86
    iget-object v7, v7, Loer;->b:Laaxu;

    .line 87
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :goto_11
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_26

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Loeq;

    iget v15, v11, Loeq;->b:I

    move/from16 p4, v3

    invoke-static {v15}, La;->av(I)I

    move-result v3

    move-object/from16 p6, v7

    move/from16 v7, v18

    if-ne v3, v7, :cond_25

    const/4 v3, 0x2

    if-ne v15, v3, :cond_24

    iget-object v3, v11, Loeq;->c:Ljava/lang/Object;

    .line 88
    check-cast v3, Ljava/lang/Integer;

    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    move-result v3

    invoke-static {v3}, La;->av(I)I

    move-result v3

    if-nez v3, :cond_27

    :cond_24
    const/4 v3, 0x1

    goto :goto_12

    :cond_25
    move/from16 v3, p4

    move/from16 v18, v7

    move-object/from16 v7, p6

    goto :goto_11

    :cond_26
    move/from16 p4, v3

    const/4 v3, 0x0

    .line 89
    :cond_27
    :goto_12
    sget-object v7, Loer;->a:Loer;

    .line 90
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    move-result-object v7

    .line 91
    sget-object v11, Loeq;->a:Loeq;

    .line 92
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    move-result-object v15

    .line 93
    invoke-virtual {v15}, Laawz;->O()V

    move/from16 p6, v3

    iget-object v3, v15, Laawz;->b:Laaxe;

    .line 94
    check-cast v3, Loeq;

    add-int/lit8 v23, p4, -0x1

    move-object/from16 p4, v11

    .line 95
    invoke-static/range {v23 .. v23}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    iput-object v11, v3, Loeq;->c:Ljava/lang/Object;

    const/4 v11, 0x1

    iput v11, v3, Loeq;->b:I

    .line 96
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    move-result-object v3

    check-cast v3, Loeq;

    invoke-virtual {v7, v3}, Laawz;->ax(Loeq;)V

    if-eqz p6, :cond_28

    .line 97
    invoke-virtual/range {p4 .. p4}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 98
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v11, v3, Laawz;->b:Laaxe;

    .line 99
    check-cast v11, Loeq;

    add-int/lit8 v15, p6, -0x1

    .line 100
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v15

    iput-object v15, v11, Loeq;->c:Ljava/lang/Object;

    const/4 v15, 0x2

    iput v15, v11, Loeq;->b:I

    .line 101
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v3

    check-cast v3, Loeq;

    .line 102
    invoke-virtual {v7, v3}, Laawz;->ax(Loeq;)V

    .line 103
    :cond_28
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    move-result-object v3

    check-cast v3, Loer;

    .line 104
    invoke-virtual {v8, v5}, Loee;->a(Ljava/lang/String;)Loeb;

    move-result-object v7

    if-eqz v7, :cond_2a

    iget-object v7, v7, Loeb;->a:Lwze;

    .line 105
    invoke-virtual {v7, v3, v5}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    move-object v5, v3

    check-cast v5, Ljava/lang/String;

    goto :goto_13

    :cond_29
    move-object/from16 p2, v7

    move-object/from16 v20, v11

    move-object v5, v15

    :cond_2a
    :goto_13
    if-eqz v5, :cond_2f

    .line 106
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_2f

    .line 107
    invoke-virtual {v14}, Laaxe;->q()Laawz;

    move-result-object v3

    .line 108
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 109
    check-cast v4, Lzeg;

    .line 110
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v7, v4, Lzeg;->b:I

    const/16 v19, 0x2

    or-int/lit8 v7, v7, 0x2

    iput v7, v4, Lzeg;->b:I

    iput-object v5, v4, Lzeg;->e:Ljava/lang/String;

    .line 111
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 112
    check-cast v4, Lzeg;

    iget v7, v4, Lzeg;->b:I

    const v8, -0x40000001    # -1.9999999f

    and-int/2addr v7, v8

    iput v7, v4, Lzeg;->b:I

    const/4 v7, 0x0

    iput v7, v4, Lzeg;->j:I

    const/4 v4, 0x0

    :goto_14
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 113
    check-cast v7, Lzeg;

    iget-object v7, v7, Lzeg;->l:Laaxu;

    .line 114
    invoke-interface {v7}, Laaxu;->size()I

    move-result v7

    if-ge v4, v7, :cond_2d

    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 115
    check-cast v7, Lzeg;

    iget-object v7, v7, Lzeg;->l:Laaxu;

    .line 116
    invoke-interface {v7, v4}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lzef;

    iget v8, v7, Lzef;->c:I

    invoke-static {v8}, La;->ay(I)I

    move-result v8

    if-eqz v8, :cond_2c

    const/4 v15, 0x2

    if-ne v8, v15, :cond_2c

    .line 117
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    move-result-object v7

    invoke-static {v5}, Lswq;->p(Ljava/lang/CharSequence;)I

    move-result v8

    .line 118
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v11, v7, Laawz;->b:Laaxe;

    .line 119
    check-cast v11, Lzef;

    iget v15, v11, Lzef;->b:I

    const/16 v19, 0x2

    or-int/lit8 v15, v15, 0x2

    iput v15, v11, Lzef;->b:I

    iput v8, v11, Lzef;->d:I

    .line 120
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    move-result-object v7

    check-cast v7, Lzef;

    .line 121
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 122
    check-cast v8, Lzeg;

    .line 123
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget-object v11, v8, Lzeg;->l:Laaxu;

    .line 124
    invoke-interface {v11}, Laaxu;->c()Z

    move-result v15

    if-nez v15, :cond_2b

    .line 125
    invoke-interface {v11}, Laaxu;->size()I

    move-result v15

    const/16 v21, 0x1

    shl-int/lit8 v15, v15, 0x1

    .line 126
    invoke-interface {v11, v15}, Laaxu;->e(I)Laaxu;

    move-result-object v11

    iput-object v11, v8, Lzeg;->l:Laaxu;

    :cond_2b
    iget-object v8, v8, Lzeg;->l:Laaxu;

    .line 127
    invoke-interface {v8, v4, v7}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    :cond_2c
    add-int/lit8 v4, v4, 0x1

    goto :goto_14

    .line 128
    :cond_2d
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v3

    check-cast v3, Lzeg;

    goto :goto_15

    :cond_2e
    move-object/from16 p2, v7

    move-object/from16 v20, v11

    :cond_2f
    move-object v3, v14

    :goto_15
    if-eqz v3, :cond_30

    .line 129
    iget-object v4, v9, Lgdh;->i:Lqhw;

    iget-object v5, v9, Lgdh;->g:Lwsj;

    .line 130
    invoke-static {}, Loia;->a()Loia;

    iget-object v5, v9, Lgdh;->h:Lwsj;

    .line 131
    sget-object v5, Lohu;->instance:Lohu;

    iget-object v7, v3, Lzeg;->e:Ljava/lang/String;

    iget-object v5, v5, Lohu;->i:Lohs;

    sget-object v8, Loia;->d:Ljava/lang/ThreadLocal;

    .line 132
    invoke-virtual {v8}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lohx;

    invoke-static {v8, v7, v5}, Loia;->b(Lohx;Ljava/lang/String;Lohs;)Z

    move-result v5

    if-nez v5, :cond_31

    sget-object v3, Lgjf;->a:Lomh;

    .line 133
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Boolean;

    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v3

    if-eqz v3, :cond_30

    sget-object v3, Lgjg;->b:Lgjg;

    const/16 v18, 0x3

    .line 134
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    const/4 v11, 0x1

    new-array v7, v11, [Ljava/lang/Object;

    const/16 v22, 0x0

    aput-object v5, v7, v22

    .line 135
    invoke-interface {v4, v3, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    :cond_30
    const/4 v3, 0x0

    :goto_16
    const/4 v4, 0x1

    goto :goto_18

    .line 136
    :cond_31
    invoke-virtual {v14, v3}, Laaxe;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-nez v4, :cond_33

    goto :goto_17

    :cond_32
    move-object/from16 p2, v7

    move-object/from16 v20, v11

    :cond_33
    const/4 v3, 0x0

    :goto_17
    const/4 v4, 0x0

    :goto_18
    if-nez v3, :cond_34

    if-eqz v4, :cond_35

    if-nez v13, :cond_35

    goto :goto_19

    :cond_34
    if-nez v13, :cond_35

    .line 137
    :goto_19
    new-instance v13, Ljava/util/ArrayList;

    iget-object v5, v10, Lzgu;->d:Laaxu;

    const/4 v7, 0x0

    .line 138
    invoke-interface {v5, v7, v12}, Ljava/util/List;->subList(II)Ljava/util/List;

    move-result-object v5

    invoke-direct {v13, v5}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    :cond_35
    if-eqz v13, :cond_37

    if-eqz v3, :cond_36

    .line 139
    invoke-interface {v13, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1a

    :cond_36
    if-nez v4, :cond_37

    .line 140
    invoke-interface {v13, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_37
    :goto_1a
    add-int/lit8 v12, v12, 0x1

    move-object/from16 v7, p2

    move-object/from16 v11, v20

    const/4 v8, 0x0

    const/16 v18, 0x3

    const/16 v19, 0x2

    goto/16 :goto_d

    :cond_38
    move-object/from16 p2, v7

    if-nez v13, :cond_39

    const/4 v3, 0x0

    goto :goto_1b

    .line 141
    :cond_39
    invoke-virtual {v10}, Laaxe;->q()Laawz;

    move-result-object v3

    .line 142
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 143
    check-cast v4, Lzgu;

    .line 144
    sget-object v5, Laayr;->a:Laayr;

    iput-object v5, v4, Lzgu;->d:Laaxu;

    .line 145
    invoke-virtual {v3, v13}, Laawz;->ch(Ljava/lang/Iterable;)V

    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v3

    check-cast v3, Lzgu;

    :goto_1b
    if-nez v3, :cond_3a

    .line 146
    iget-object v2, v0, Lzdz;->e:Lzgu;

    if-nez v2, :cond_3f

    sget-object v2, Lzgu;->a:Lzgu;

    goto :goto_1d

    .line 147
    :cond_3a
    invoke-direct {v1, v3}, Lgcm;->A(Lzgu;)Lzfz;

    move-result-object v3

    iget-object v4, v3, Lzfz;->b:Lzdz;

    if-nez v4, :cond_3b

    sget-object v5, Lzdz;->a:Lzdz;

    goto :goto_1c

    :cond_3b
    move-object v5, v4

    :goto_1c
    iget v5, v5, Lzdz;->b:I

    and-int/lit8 v5, v5, 0x4

    if-eqz v5, :cond_3e

    if-nez v4, :cond_3c

    sget-object v4, Lzdz;->a:Lzdz;

    :cond_3c
    iget v2, v4, Lzdz;->c:I

    .line 148
    invoke-virtual {v1, v2}, Lgcm;->k(I)V

    iget-object v2, v3, Lzfz;->b:Lzdz;

    if-nez v2, :cond_3d

    sget-object v2, Lzdz;->a:Lzdz;

    :cond_3d
    iget-object v2, v2, Lzdz;->e:Lzgu;

    if-nez v2, :cond_3f

    sget-object v2, Lzgu;->a:Lzgu;

    goto :goto_1d

    :cond_3e
    sget-object v3, Lgcm;->a:Lxhg;

    .line 149
    sget-object v4, Lood;->a:Lood;

    invoke-virtual {v3, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v3

    const-string v4, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    const-string v5, "getSuggestionDiffWithOptionalOverride"

    const/16 v7, 0x595

    invoke-interface {v3, v4, v5, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v3, "Failed to get override decoded candidates response"

    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    sget-object v2, Lzgu;->a:Lzgu;

    :cond_3f
    :goto_1d
    move-object v12, v2

    .line 150
    iget-object v2, v12, Lzgu;->d:Laaxu;

    .line 151
    invoke-interface {v2}, Laaxu;->size()I

    move-result v2

    if-lez v2, :cond_40

    iget v2, v12, Lzgu;->c:I

    invoke-static {v2}, La;->az(I)I

    move-result v2

    if-nez v2, :cond_41

    :cond_40
    const/4 v2, 0x1

    :cond_41
    iput v2, v1, Lgcm;->F:I

    .line 152
    invoke-virtual {v9, v12}, Lgdh;->i(Lzgu;)V

    iget-object v2, v0, Lzdz;->g:Ljava/lang/String;

    iget-object v3, v0, Lzdz;->d:Lzgx;

    if-nez v3, :cond_42

    .line 153
    sget-object v3, Lzgx;->a:Lzgx;

    :cond_42
    iget-object v3, v3, Lzgx;->e:Ljava/lang/String;

    .line 154
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v4

    const/4 v11, 0x1

    if-ne v11, v4, :cond_43

    move-object v2, v3

    :cond_43
    iget-object v3, v1, Lgcm;->b:Lpac;

    iget-object v4, v9, Lgdh;->e:Lozm;

    .line 155
    invoke-static {v4, v2}, Lgdh;->a(Lozm;Ljava/lang/CharSequence;)Lozm;

    move-result-object v2

    const/4 v7, 0x0

    .line 156
    invoke-interface {v3, v2, v7}, Lpac;->gt(Lozm;Z)Z

    move-result v13

    iget v2, v12, Lzgu;->b:I

    and-int/lit8 v2, v2, 0x4

    if-eqz v2, :cond_44

    .line 157
    invoke-interface {v3}, Lpac;->R()Lqhw;

    move-result-object v2

    sget-object v4, Lgbi;->d:Lgbi;

    .line 158
    invoke-static {v13}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v5

    const/4 v15, 0x2

    new-array v7, v15, [Ljava/lang/Object;

    const/16 v22, 0x0

    aput-object v12, v7, v22

    const/16 v21, 0x1

    aput-object v5, v7, v21

    .line 159
    invoke-interface {v2, v4, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    :cond_44
    iget-object v2, v1, Lgcm;->G:Lyay;

    .line 160
    invoke-static {}, Lshf;->d()Z

    move-result v4

    if-eqz v4, :cond_47

    iget-boolean v4, v1, Lgcm;->r:Z

    if-eqz v4, :cond_45

    iget-object v4, v1, Lgcm;->y:Landroid/content/Context;

    .line 161
    invoke-static {v4}, Lgdh;->m(Landroid/content/Context;)Z

    move-result v4

    if-eqz v4, :cond_45

    const/4 v4, 0x1

    goto :goto_1e

    :cond_45
    const/4 v4, 0x0

    .line 162
    :goto_1e
    invoke-virtual {v9, v4}, Lgdh;->g(Z)V

    if-eqz v4, :cond_46

    move-object v5, v2

    goto :goto_1f

    :cond_46
    const/4 v5, 0x0

    .line 163
    :goto_1f
    invoke-virtual {v9, v5}, Lgdh;->o(Lyay;)V

    iput-boolean v4, v1, Lgcm;->O:Z

    move v5, v4

    const/4 v4, 0x0

    goto :goto_21

    .line 164
    :cond_47
    iget-boolean v4, v1, Lgcm;->O:Z

    if-eqz v4, :cond_48

    const/4 v7, 0x0

    .line 165
    invoke-virtual {v9, v7}, Lgdh;->g(Z)V

    const/4 v4, 0x0

    .line 166
    invoke-virtual {v9, v4}, Lgdh;->o(Lyay;)V

    iput-boolean v7, v1, Lgcm;->O:Z

    goto :goto_20

    :cond_48
    const/4 v4, 0x0

    :goto_20
    const/4 v5, 0x0

    .line 167
    :goto_21
    iget-object v10, v1, Lgcm;->C:Landroid/view/inputmethod/EditorInfo;

    iget-object v7, v0, Lzdz;->e:Lzgu;

    if-nez v7, :cond_49

    sget-object v7, Lzgu;->a:Lzgu;

    :cond_49
    iget v7, v7, Lzgu;->c:I

    invoke-static {v7}, La;->az(I)I

    move-result v7

    if-nez v7, :cond_4a

    const/4 v7, 0x1

    :cond_4a
    add-int/lit8 v7, v7, -0x1

    const/4 v15, 0x2

    if-eq v7, v15, :cond_4c

    const/4 v8, 0x3

    if-eq v7, v8, :cond_4c

    move/from16 v8, v17

    if-eq v7, v8, :cond_4c

    move/from16 v8, v16

    if-eq v7, v8, :cond_4b

    sget-object v7, Lozl;->a:Lozl;

    goto :goto_22

    .line 168
    :cond_4b
    sget-object v7, Lozl;->l:Lozl;

    goto :goto_22

    :cond_4c
    sget-object v7, Lozl;->c:Lozl;

    :goto_22
    move-object v11, v7

    .line 169
    iget v7, v0, Lzdz;->i:I

    invoke-static {v7}, La;->at(I)I

    move-result v7

    if-eqz v7, :cond_4d

    const/4 v15, 0x2

    if-ne v7, v15, :cond_4d

    const/4 v14, 0x1

    goto :goto_23

    :cond_4d
    const/4 v14, 0x0

    :goto_23
    invoke-virtual {v1}, Lgcm;->t()Z

    move-result v15

    .line 170
    invoke-virtual/range {v9 .. v15}, Lgdh;->h(Landroid/view/inputmethod/EditorInfo;Lozl;Lzgu;ZZZ)V

    .line 171
    invoke-static {}, Lshf;->d()Z

    move-result v7

    if-eqz v7, :cond_59

    if-eqz v5, :cond_58

    .line 172
    invoke-virtual {v9}, Lgdh;->l()Z

    move-result v5

    if-eqz v5, :cond_58

    move-object v7, v4

    const/4 v5, 0x0

    :goto_24
    iget-object v8, v12, Lzgu;->d:Laaxu;

    .line 173
    invoke-interface {v8}, Laaxu;->size()I

    move-result v8

    if-ge v5, v8, :cond_51

    iget-object v8, v12, Lzgu;->d:Laaxu;

    .line 174
    invoke-interface {v8, v5}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lzeg;

    iget-boolean v10, v8, Lzeg;->h:Z

    if-eqz v10, :cond_4f

    if-nez v7, :cond_4e

    new-instance v7, Ljava/util/ArrayList;

    iget-object v10, v12, Lzgu;->d:Laaxu;

    .line 175
    invoke-interface {v10}, Laaxu;->size()I

    move-result v10

    .line 176
    invoke-direct {v7, v10}, Ljava/util/ArrayList;-><init>(I)V

    iget-object v10, v12, Lzgu;->d:Laaxu;

    const/4 v11, 0x0

    .line 177
    invoke-interface {v10, v11, v5}, Ljava/util/List;->subList(II)Ljava/util/List;

    move-result-object v10

    invoke-interface {v7, v10}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 178
    :cond_4e
    invoke-virtual {v8}, Laaxe;->q()Laawz;

    move-result-object v8

    .line 179
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 180
    check-cast v10, Lzeg;

    iget v11, v10, Lzeg;->b:I

    or-int/lit8 v11, v11, 0x10

    iput v11, v10, Lzeg;->b:I

    const/4 v11, 0x0

    iput-boolean v11, v10, Lzeg;->h:Z

    .line 181
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v8

    check-cast v8, Lzeg;

    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_25

    :cond_4f
    if-eqz v7, :cond_50

    .line 182
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_50
    :goto_25
    add-int/lit8 v5, v5, 0x1

    goto :goto_24

    :cond_51
    if-nez v7, :cond_52

    move-object v8, v4

    goto :goto_26

    .line 183
    :cond_52
    invoke-virtual {v12}, Laaxe;->q()Laawz;

    move-result-object v4

    .line 184
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 185
    check-cast v5, Lzgu;

    .line 186
    sget-object v8, Laayr;->a:Laayr;

    iput-object v8, v5, Lzgu;->d:Laaxu;

    .line 187
    invoke-virtual {v4, v7}, Laawz;->ch(Ljava/lang/Iterable;)V

    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    move-object v8, v4

    check-cast v8, Lzgu;

    :goto_26
    if-eqz v8, :cond_58

    .line 188
    invoke-direct {v1, v8}, Lgcm;->A(Lzgu;)Lzfz;

    move-result-object v4

    iget-object v5, v4, Lzfz;->b:Lzdz;

    if-nez v5, :cond_53

    sget-object v7, Lzdz;->a:Lzdz;

    goto :goto_27

    :cond_53
    move-object v7, v5

    :goto_27
    iget v7, v7, Lzdz;->b:I

    const/16 v17, 0x4

    and-int/lit8 v7, v7, 0x4

    if-eqz v7, :cond_57

    if-nez v5, :cond_54

    sget-object v5, Lzdz;->a:Lzdz;

    :cond_54
    iget v5, v5, Lzdz;->c:I

    .line 189
    invoke-virtual {v1, v5}, Lgcm;->k(I)V

    iget-object v4, v4, Lzfz;->b:Lzdz;

    if-nez v4, :cond_55

    sget-object v4, Lzdz;->a:Lzdz;

    :cond_55
    iget-object v4, v4, Lzdz;->e:Lzgu;

    if-nez v4, :cond_56

    sget-object v4, Lzgu;->a:Lzgu;

    :cond_56
    move-object v12, v4

    goto :goto_28

    :cond_57
    move-object v12, v8

    .line 190
    :cond_58
    :goto_28
    invoke-virtual {v2, v12}, Lyay;->s(Lzgu;)V

    :cond_59
    iget-boolean v2, v1, Lgcm;->r:Z

    if-eqz v2, :cond_63

    .line 191
    invoke-virtual {v9}, Lgdh;->c()Ljava/util/List;

    move-result-object v2

    invoke-interface {v3, v2}, Lpac;->N(Ljava/util/List;)V

    iget-object v2, v1, Lgcm;->p:Lgck;

    .line 192
    invoke-virtual {v1}, Lgcm;->r()Z

    move-result v4

    iget-object v2, v2, Lgck;->d:Lpac;

    .line 193
    invoke-interface {v2, v4}, Lpac;->x(Z)V

    const-wide/16 v4, 0x0

    cmp-long v2, p7, v4

    if-lez v2, :cond_5a

    if-eqz v6, :cond_5a

    sget-object v2, Lnhz;->a:Lmph;

    .line 194
    invoke-interface {v2}, Lmph;->d()Lj$/time/Duration;

    move-result-object v2

    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    move-result-wide v7

    sub-long v7, v7, p7

    .line 195
    invoke-interface {v3}, Lpac;->R()Lqhw;

    move-result-object v2

    sget-object v9, Lqik;->g:Lqik;

    .line 196
    invoke-interface {v2, v9, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 197
    invoke-virtual {v6, v7, v8}, Lqjx;->a(J)V

    :cond_5a
    iget-wide v6, v1, Lgcm;->n:J

    cmp-long v2, v6, v4

    if-lez v2, :cond_5b

    .line 198
    invoke-interface {v3}, Lpac;->R()Lqhw;

    move-result-object v2

    sget-object v6, Lqik;->h:Lqik;

    sget-object v7, Lnhz;->a:Lmph;

    .line 199
    invoke-interface {v7}, Lmph;->d()Lj$/time/Duration;

    move-result-object v7

    invoke-virtual {v7}, Lj$/time/Duration;->toMillis()J

    move-result-wide v7

    iget-wide v9, v1, Lgcm;->n:J

    sub-long/2addr v7, v9

    .line 200
    invoke-interface {v2, v6, v7, v8}, Lqhw;->p(Lqif;J)V

    iput-wide v4, v1, Lgcm;->n:J

    :cond_5b
    iget-boolean v2, v1, Lgcm;->B:Z

    if-eqz v2, :cond_5f

    iget v2, v1, Lgcm;->D:I

    const/4 v15, 0x2

    if-ne v2, v15, :cond_5f

    iget-boolean v2, v1, Lgcm;->o:Z

    if-nez v2, :cond_5f

    .line 201
    iget-object v2, v12, Lzgu;->f:Ljava/lang/String;

    iget-object v4, v12, Lzgu;->g:Ljava/lang/String;

    .line 202
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v5

    invoke-virtual {v4}, Ljava/lang/String;->length()I

    move-result v6

    const/4 v11, 0x1

    .line 203
    invoke-interface {v3, v5, v6, v11}, Lpac;->gq(III)Lpgo;

    move-result-object v5

    .line 204
    invoke-virtual {v5}, Lpgo;->o()Ljava/lang/CharSequence;

    move-result-object v6

    invoke-static {v6, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    move-result v6

    if-eqz v6, :cond_5f

    .line 205
    invoke-virtual {v5}, Lpgo;->n()Ljava/lang/CharSequence;

    move-result-object v6

    invoke-static {v6, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    move-result v6

    if-eqz v6, :cond_5f

    iget v6, v1, Lgcm;->A:I

    iget-object v7, v5, Lpgo;->b:Ljava/lang/CharSequence;

    .line 206
    instance-of v8, v7, Landroid/text/Spanned;

    if-eqz v8, :cond_5d

    .line 207
    move-object v8, v7

    check-cast v8, Landroid/text/Spanned;

    .line 208
    invoke-interface {v8}, Landroid/text/Spanned;->length()I

    move-result v9

    const-class v10, Landroid/text/style/BackgroundColorSpan;

    const/4 v11, 0x0

    invoke-interface {v8, v11, v9, v10}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    move-result-object v9

    check-cast v9, [Landroid/text/style/BackgroundColorSpan;

    if-eqz v9, :cond_5d

    array-length v10, v9

    const/4 v11, 0x0

    :goto_29
    if-ge v11, v10, :cond_5d

    .line 209
    aget-object v13, v9, v11

    .line 210
    invoke-virtual {v13}, Landroid/text/style/BackgroundColorSpan;->getBackgroundColor()I

    move-result v14

    if-ne v14, v6, :cond_5c

    .line 211
    invoke-interface {v8, v13}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    move-result v14

    if-nez v14, :cond_5c

    .line 212
    invoke-interface {v8, v13}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    move-result v13

    invoke-interface {v8}, Landroid/text/Spanned;->length()I

    move-result v14

    if-eq v13, v14, :cond_5f

    :cond_5c
    add-int/lit8 v11, v11, 0x1

    goto :goto_29

    :cond_5d
    new-instance v8, Landroid/text/SpannableString;

    .line 213
    invoke-direct {v8, v7}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 214
    new-instance v7, Landroid/text/style/BackgroundColorSpan;

    invoke-direct {v7, v6}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 215
    invoke-virtual {v5}, Lpgo;->e()I

    move-result v6

    const/16 v9, 0x111

    const/4 v11, 0x0

    .line 216
    invoke-virtual {v8, v7, v11, v6, v9}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    iget v6, v1, Lgcm;->g:I

    if-gtz v6, :cond_5e

    iget v6, v1, Lgcm;->h:I

    if-gtz v6, :cond_5e

    const/4 v7, 0x0

    goto :goto_2a

    .line 217
    :cond_5e
    new-instance v6, Landroid/text/style/UnderlineSpan;

    invoke-direct {v6}, Landroid/text/style/UnderlineSpan;-><init>()V

    .line 218
    invoke-virtual {v5}, Lpgo;->e()I

    move-result v5

    const/4 v7, 0x0

    .line 219
    invoke-virtual {v8, v6, v7, v5, v9}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    .line 220
    :goto_2a
    invoke-interface {v3}, Lpac;->b()V

    .line 221
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v5

    invoke-virtual {v4}, Ljava/lang/String;->length()I

    move-result v4

    .line 222
    invoke-interface {v3, v5, v4, v8}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 223
    invoke-interface {v3, v8, v7}, Lpac;->u(Ljava/lang/CharSequence;I)V

    .line 224
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v4

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v2

    invoke-interface {v3, v4, v2}, Lpac;->n(II)V

    .line 225
    invoke-interface {v3}, Lpac;->i()V

    .line 226
    :cond_5f
    iget-object v2, v12, Lzgu;->d:Laaxu;

    .line 227
    invoke-interface {v2}, Laaxu;->size()I

    move-result v2

    if-eqz v2, :cond_63

    .line 228
    iget v2, v12, Lzgu;->c:I

    invoke-static {v2}, La;->az(I)I

    move-result v4

    if-eqz v4, :cond_60

    const/4 v7, 0x3

    if-eq v4, v7, :cond_62

    :cond_60
    invoke-static {v2}, La;->az(I)I

    move-result v4

    if-eqz v4, :cond_61

    const/4 v8, 0x4

    if-eq v4, v8, :cond_62

    :cond_61
    invoke-static {v2}, La;->az(I)I

    move-result v2

    if-eqz v2, :cond_63

    const/4 v8, 0x5

    if-ne v2, v8, :cond_63

    .line 229
    :cond_62
    invoke-interface {v3}, Lpac;->R()Lqhw;

    move-result-object v2

    sget-object v3, Lgbi;->c:Lgbi;

    const/4 v11, 0x1

    new-array v4, v11, [Ljava/lang/Object;

    const/16 v22, 0x0

    aput-object v12, v4, v22

    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_4

    .line 230
    :cond_63
    :try_start_16
    invoke-virtual/range {p2 .. p2}, Lrxm;->close()V
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_a

    goto :goto_2e

    :catchall_4
    move-exception v0

    goto :goto_2b

    :catchall_5
    move-exception v0

    move-object/from16 p2, v7

    :goto_2b
    move-object v1, v0

    .line 231
    :goto_2c
    :try_start_17
    invoke-virtual/range {p2 .. p2}, Lrxm;->close()V
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_6

    goto :goto_2d

    :catchall_6
    move-exception v0

    :try_start_18
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_2d
    throw v1

    :cond_64
    :goto_2e
    if-eqz p3, :cond_6a

    move-object/from16 v3, p3

    .line 232
    iget-boolean v2, v3, Lzek;->b:Z

    if-eqz v2, :cond_6a

    .line 233
    invoke-virtual {v1}, Lgcm;->b()J

    move-result-wide v2

    const-string v4, "InputContextProxy.java"

    const-string v5, "InputContextProxy.extendBeforeCursor"

    .line 234
    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_a

    :try_start_19
    iget-object v5, v1, Lgcm;->c:Lgcj;

    iget-object v6, v1, Lgcm;->b:Lpac;

    .line 235
    sget-object v7, Lgbn;->m:Lomh;

    .line 236
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/lang/Long;

    invoke-virtual {v8}, Ljava/lang/Long;->intValue()I

    move-result v8

    const/4 v11, 0x0

    .line 237
    invoke-interface {v6, v8, v11, v11}, Lpac;->gq(III)Lpgo;

    move-result-object v6

    .line 238
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Long;

    .line 239
    invoke-virtual {v7}, Ljava/lang/Long;->intValue()I

    move-result v7

    sget-object v8, Lgcb;->a:Lgcb;

    const/4 v9, 0x1

    move-wide/from16 p3, v2

    move-object/from16 p2, v5

    move-object/from16 p5, v6

    move/from16 p7, v7

    move-object/from16 p8, v8

    move/from16 p6, v9

    .line 240
    invoke-virtual/range {p2 .. p8}, Lgcj;->b(JLpgo;ZILgcb;)Lzgb;

    move-result-object v2

    iget v3, v2, Lzgb;->f:I

    invoke-static {v3}, La;->av(I)I

    move-result v3

    if-eqz v3, :cond_66

    const/4 v9, 0x1

    if-eq v3, v9, :cond_66

    .line 241
    sget-object v3, Lgcm;->a:Lxhg;

    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    move-result-object v3

    .line 242
    check-cast v3, Lxhd;

    const-string v5, "com/google/android/apps/inputmethod/libs/delight5/InputContextProxy"

    const-string v6, "extendBeforeCursor"

    const/16 v7, 0x258

    invoke-interface {v3, v5, v6, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v3

    check-cast v3, Lxhd;

    const-string v4, "extendBeforeCursor(): un-successful, parse_code: %d, input_state_id: %d"

    iget v5, v2, Lzgb;->f:I

    invoke-static {v5}, La;->av(I)I

    move-result v5

    if-nez v5, :cond_65

    const/4 v5, 0x1

    :cond_65
    add-int/lit8 v5, v5, -0x1

    iget v6, v2, Lzgb;->g:I

    invoke-interface {v3, v4, v5, v6}, Lxhd;->z(Ljava/lang/String;II)V

    .line 243
    :cond_66
    iget v3, v2, Lzgb;->f:I

    invoke-static {v3}, La;->av(I)I

    move-result v4

    if-eqz v4, :cond_67

    const/4 v7, 0x3

    if-ne v4, v7, :cond_67

    const/4 v4, 0x1

    goto :goto_2f

    :cond_67
    move v4, v11

    :goto_2f
    iput-boolean v4, v1, Lgcm;->e:Z

    invoke-static {v3}, La;->av(I)I

    move-result v3

    if-eqz v3, :cond_68

    const/4 v9, 0x1

    if-eq v3, v9, :cond_68

    move v15, v11

    goto :goto_30

    :cond_68
    const/4 v15, 0x1

    :goto_30
    iput-boolean v15, v1, Lgcm;->f:Z

    iget v3, v2, Lzgb;->e:I

    invoke-static {v3}, La;->at(I)I

    move-result v9

    if-nez v9, :cond_69

    const/4 v9, 0x1

    :cond_69
    const/4 v11, 0x1

    .line 244
    invoke-virtual {v1, v9, v11}, Lgcm;->y(IZ)V

    monitor-enter p0
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_8

    :try_start_1a
    iget v3, v2, Lzgb;->g:I

    iput v3, v1, Lgcm;->k:I

    .line 245
    monitor-exit p0
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_7

    .line 246
    :try_start_1b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 247
    invoke-virtual {v1, v2}, Lgcm;->o(Lzgb;)V
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_a

    goto :goto_32

    .line 248
    :goto_31
    :try_start_1c
    monitor-exit p0
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_7

    :try_start_1d
    throw v0
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_8

    :catchall_7
    move-exception v0

    goto :goto_31

    :catchall_8
    move-exception v0

    .line 249
    :try_start_1e
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0

    :cond_6a
    const/4 v11, 0x1

    .line 250
    :goto_32
    iget v2, v0, Lzdz;->b:I

    and-int/lit16 v2, v2, 0x80

    if-eqz v2, :cond_6d

    iget-object v0, v0, Lzdz;->j:Lzeu;

    if-nez v0, :cond_6b

    .line 251
    sget-object v0, Lzeu;->a:Lzeu;

    :cond_6b
    iget-boolean v2, v0, Lzeu;->b:Z

    if-eqz v2, :cond_6c

    sget-object v2, Lrbq;->b:Lrbq;

    goto :goto_33

    .line 252
    :cond_6c
    sget-object v2, Lrbq;->c:Lrbq;

    :goto_33
    invoke-virtual {v1, v0, v2}, Lgcm;->j(Lzeu;Lrbq;)V
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_a

    :cond_6d
    move v15, v11

    .line 253
    :goto_34
    invoke-static {}, Landroid/os/Trace;->endSection()V

    return v15

    .line 254
    :goto_35
    :try_start_1f
    monitor-exit p0
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_9

    :try_start_20
    throw v0
    :try_end_20
    .catchall {:try_start_20 .. :try_end_20} :catchall_a

    :catchall_9
    move-exception v0

    goto :goto_35

    :catchall_a
    move-exception v0

    .line 255
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0
.end method

.method public final r()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lgcm;->q:Lgdh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lgdh;->j()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final s()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lgcm;->q:Lgdh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lgdh;->k()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final t()Z
    .locals 1

    .line 1
    iget p0, p0, Lgcm;->D:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    :cond_0
    return v0
.end method

.method public final u()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lgcm;->B:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lgcm;->D:I

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-ne p0, v0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public final declared-synchronized v()Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lgcm;->J:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final declared-synchronized w()Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lgcm;->K:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final x()I
    .locals 0

    .line 1
    iget-object p0, p0, Lgcm;->i:Lgcz;

    .line 2
    .line 3
    iget p0, p0, Lgcz;->d:I

    .line 4
    .line 5
    return p0
.end method

.method public final y(IZ)V
    .locals 2

    .line 1
    iget-object v0, p0, Lgcm;->i:Lgcz;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    iget-boolean p2, v0, Lgcz;->b:Z

    .line 6
    .line 7
    if-eqz p2, :cond_2

    .line 8
    .line 9
    iget p2, v0, Lgcz;->d:I

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq p2, v1, :cond_2

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object p2, v0, Lgcz;->a:Lzaz;

    .line 16
    .line 17
    sget-object v1, Lzaz;->c:Lzaz;

    .line 18
    .line 19
    if-ne p2, v1, :cond_1

    .line 20
    .line 21
    const/4 p2, 0x0

    .line 22
    iput-boolean p2, v0, Lgcz;->b:Z

    .line 23
    .line 24
    :cond_1
    :goto_0
    iput p1, v0, Lgcz;->d:I

    .line 25
    .line 26
    :cond_2
    invoke-virtual {p0}, Lgcm;->n()V

    .line 27
    .line 28
    .line 29
    return-void
.end method
