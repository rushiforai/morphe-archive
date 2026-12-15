.class public final Lmac;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;
.implements Llug;


# static fields
.field public static final synthetic c:I

.field private static final d:Lxyb;


# instance fields
.field final a:Llgb;

.field public final b:Luev;

.field private final e:Llty;

.field private final f:Llgt;

.field private final g:Ljava/lang/String;

.field private final h:Lxxl;

.field private final i:Llgm;

.field private final j:Ljava/util/Set;

.field private final k:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lxyb;->a:Lxyb;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxyb;

    .line 13
    .line 14
    iget v2, v1, Lxyb;->b:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x1

    .line 17
    .line 18
    iput v2, v1, Lxyb;->b:I

    .line 19
    .line 20
    const v2, 0x40b28

    .line 21
    .line 22
    .line 23
    iput v2, v1, Lxyb;->c:I

    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxyb;

    .line 30
    .line 31
    sput-object v0, Lmac;->d:Lxyb;

    .line 32
    .line 33
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Llty;Luev;Lacjv;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lmac;->e:Llty;

    .line 5
    .line 6
    iput-object p3, p0, Lmac;->b:Luev;

    .line 7
    .line 8
    iput-object p4, p0, Lmac;->k:Lacjv;

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p3

    .line 14
    iput-object p3, p0, Lmac;->g:Ljava/lang/String;

    .line 15
    .line 16
    invoke-interface {p2}, Llty;->aZ()Z

    .line 17
    .line 18
    .line 19
    move-result p4

    .line 20
    const-string v0, "BRELLA"

    .line 21
    .line 22
    if-eqz p4, :cond_0

    .line 23
    .line 24
    invoke-static {p1, v0}, Llgb;->g(Landroid/content/Context;Ljava/lang/String;)Llgb;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    iput-object p1, p0, Lmac;->a:Llgb;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    sget-object p4, Llgb;->m:Ljava/util/List;

    .line 32
    .line 33
    new-instance p4, Llfv;

    .line 34
    .line 35
    invoke-direct {p4, p1, v0}, Llfv;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    sget-object p1, Llha;->c:Llha;

    .line 39
    .line 40
    invoke-virtual {p4, p1}, Llfv;->b(Llha;)V

    .line 41
    .line 42
    .line 43
    new-instance p1, Llhc;

    .line 44
    .line 45
    invoke-direct {p1, p0}, Llhc;-><init>(Lmac;)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p4, Llfv;->d:Llhc;

    .line 49
    .line 50
    invoke-virtual {p4}, Llfv;->a()Llgb;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    iput-object p1, p0, Lmac;->a:Llgb;

    .line 55
    .line 56
    :goto_0
    invoke-interface {p2}, Llty;->ac()Z

    .line 57
    .line 58
    .line 59
    move-result p4

    .line 60
    if-eqz p4, :cond_2

    .line 61
    .line 62
    new-instance p4, Llgt;

    .line 63
    .line 64
    invoke-interface {p2}, Llty;->h()I

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    const-string v1, "BRELLA_COUNTERS"

    .line 69
    .line 70
    invoke-direct {p4, p1, v1, v0}, Llgt;-><init>(Llgb;Ljava/lang/String;I)V

    .line 71
    .line 72
    .line 73
    iput-object p4, p0, Lmac;->f:Llgt;

    .line 74
    .line 75
    invoke-virtual {p4}, Llgt;->c()V

    .line 76
    .line 77
    .line 78
    sget-object p1, Lxxm;->a:Lxxm;

    .line 79
    .line 80
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-virtual {p1}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object p4, p1, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast p4, Lxxm;

    .line 90
    .line 91
    iget v0, p4, Lxxm;->b:I

    .line 92
    .line 93
    or-int/lit8 v0, v0, 0x2

    .line 94
    .line 95
    iput v0, p4, Lxxm;->b:I

    .line 96
    .line 97
    const/4 v0, 0x1

    .line 98
    iput-boolean v0, p4, Lxxm;->d:Z

    .line 99
    .line 100
    if-eqz p3, :cond_1

    .line 101
    .line 102
    invoke-virtual {p1}, Laawz;->O()V

    .line 103
    .line 104
    .line 105
    iget-object p4, p1, Laawz;->b:Laaxe;

    .line 106
    .line 107
    check-cast p4, Lxxm;

    .line 108
    .line 109
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    iget v1, p4, Lxxm;->b:I

    .line 113
    .line 114
    or-int/2addr v1, v0

    .line 115
    iput v1, p4, Lxxm;->b:I

    .line 116
    .line 117
    iput-object p3, p4, Lxxm;->c:Ljava/lang/String;

    .line 118
    .line 119
    :cond_1
    sget-object p3, Lxxl;->a:Lxxl;

    .line 120
    .line 121
    invoke-virtual {p3}, Laaxe;->n()Laawz;

    .line 122
    .line 123
    .line 124
    move-result-object p3

    .line 125
    sget-object p4, Lmac;->d:Lxyb;

    .line 126
    .line 127
    invoke-virtual {p3}, Laawz;->O()V

    .line 128
    .line 129
    .line 130
    iget-object v1, p3, Laawz;->b:Laaxe;

    .line 131
    .line 132
    check-cast v1, Lxxl;

    .line 133
    .line 134
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    iput-object p4, v1, Lxxl;->f:Lxyb;

    .line 138
    .line 139
    iget p4, v1, Lxxl;->b:I

    .line 140
    .line 141
    or-int/lit16 p4, p4, 0x400

    .line 142
    .line 143
    iput p4, v1, Lxxl;->b:I

    .line 144
    .line 145
    invoke-virtual {p3}, Laawz;->O()V

    .line 146
    .line 147
    .line 148
    iget-object p4, p3, Laawz;->b:Laaxe;

    .line 149
    .line 150
    check-cast p4, Lxxl;

    .line 151
    .line 152
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 153
    .line 154
    .line 155
    move-result-object p1

    .line 156
    check-cast p1, Lxxm;

    .line 157
    .line 158
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    iput-object p1, p4, Lxxl;->c:Lxxm;

    .line 162
    .line 163
    iget p1, p4, Lxxl;->b:I

    .line 164
    .line 165
    or-int/2addr p1, v0

    .line 166
    iput p1, p4, Lxxl;->b:I

    .line 167
    .line 168
    invoke-virtual {p3}, Laawz;->J()Laaxe;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    check-cast p1, Lxxl;

    .line 173
    .line 174
    iput-object p1, p0, Lmac;->h:Lxxl;

    .line 175
    .line 176
    new-instance p1, Llgm;

    .line 177
    .line 178
    invoke-interface {p2}, Llty;->g()I

    .line 179
    .line 180
    .line 181
    move-result p3

    .line 182
    invoke-direct {p1, p3}, Llgm;-><init>(I)V

    .line 183
    .line 184
    .line 185
    iput-object p1, p0, Lmac;->i:Llgm;

    .line 186
    .line 187
    new-instance p1, Ljava/util/HashSet;

    .line 188
    .line 189
    invoke-interface {p2}, Llty;->aa()Ljava/util/List;

    .line 190
    .line 191
    .line 192
    move-result-object p2

    .line 193
    invoke-direct {p1, p2}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 194
    .line 195
    .line 196
    goto :goto_1

    .line 197
    :cond_2
    const/4 p1, 0x0

    .line 198
    iput-object p1, p0, Lmac;->f:Llgt;

    .line 199
    .line 200
    iput-object p1, p0, Lmac;->h:Lxxl;

    .line 201
    .line 202
    iput-object p1, p0, Lmac;->i:Llgm;

    .line 203
    .line 204
    :goto_1
    iput-object p1, p0, Lmac;->j:Ljava/util/Set;

    .line 205
    .line 206
    return-void
.end method

.method private final l(Laawz;Ljava/lang/String;)V
    .locals 4

    .line 1
    sget-object v0, Lmac;->d:Lxyb;

    .line 2
    .line 3
    invoke-virtual {p1}, Laawz;->O()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 7
    .line 8
    check-cast v1, Lxxl;

    .line 9
    .line 10
    sget-object v2, Lxxl;->a:Lxxl;

    .line 11
    .line 12
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    iput-object v0, v1, Lxxl;->f:Lxyb;

    .line 16
    .line 17
    iget v0, v1, Lxxl;->b:I

    .line 18
    .line 19
    or-int/lit16 v0, v0, 0x400

    .line 20
    .line 21
    iput v0, v1, Lxxl;->b:I

    .line 22
    .line 23
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 24
    .line 25
    check-cast v0, Lxxl;

    .line 26
    .line 27
    iget-object v0, v0, Lxxl;->c:Lxxm;

    .line 28
    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    sget-object v0, Lxxm;->a:Lxxm;

    .line 32
    .line 33
    :cond_0
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-virtual {v0}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast v1, Lxxm;

    .line 43
    .line 44
    iget v2, v1, Lxxm;->b:I

    .line 45
    .line 46
    or-int/lit8 v2, v2, 0x2

    .line 47
    .line 48
    iput v2, v1, Lxxm;->b:I

    .line 49
    .line 50
    const/4 v2, 0x1

    .line 51
    iput-boolean v2, v1, Lxxm;->d:Z

    .line 52
    .line 53
    if-eqz p2, :cond_2

    .line 54
    .line 55
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 56
    .line 57
    check-cast v1, Lxxl;

    .line 58
    .line 59
    iget-object v1, v1, Lxxl;->c:Lxxm;

    .line 60
    .line 61
    if-nez v1, :cond_1

    .line 62
    .line 63
    sget-object v1, Lxxm;->a:Lxxm;

    .line 64
    .line 65
    :cond_1
    iget-object v1, v1, Lxxm;->c:Ljava/lang/String;

    .line 66
    .line 67
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-eqz v1, :cond_2

    .line 72
    .line 73
    invoke-virtual {v0}, Laawz;->O()V

    .line 74
    .line 75
    .line 76
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 77
    .line 78
    check-cast v1, Lxxm;

    .line 79
    .line 80
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    iget v3, v1, Lxxm;->b:I

    .line 84
    .line 85
    or-int/2addr v3, v2

    .line 86
    iput v3, v1, Lxxm;->b:I

    .line 87
    .line 88
    iput-object p2, v1, Lxxm;->c:Ljava/lang/String;

    .line 89
    .line 90
    :cond_2
    invoke-virtual {p1}, Laawz;->O()V

    .line 91
    .line 92
    .line 93
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 94
    .line 95
    check-cast p2, Lxxl;

    .line 96
    .line 97
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Lxxm;

    .line 102
    .line 103
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    iput-object v0, p2, Lxxl;->c:Lxxm;

    .line 107
    .line 108
    iget v0, p2, Lxxl;->b:I

    .line 109
    .line 110
    or-int/2addr v0, v2

    .line 111
    iput v0, p2, Lxxl;->b:I

    .line 112
    .line 113
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    check-cast p1, Lxxl;

    .line 118
    .line 119
    iget-object p2, p0, Lmac;->a:Llgb;

    .line 120
    .line 121
    invoke-virtual {p2, p1}, Llgb;->f(Laayi;)Llga;

    .line 122
    .line 123
    .line 124
    move-result-object p2

    .line 125
    invoke-virtual {p2}, Llfx;->c()Lmgt;

    .line 126
    .line 127
    .line 128
    iget-object p0, p0, Lmac;->k:Lacjv;

    .line 129
    .line 130
    if-eqz p0, :cond_3

    .line 131
    .line 132
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, Landroid/content/Context;

    .line 135
    .line 136
    invoke-static {p0, p1}, Lmad;->a(Landroid/content/Context;Lxxl;)V

    .line 137
    .line 138
    .line 139
    :cond_3
    return-void
.end method

.method private final m(I)V
    .locals 4

    .line 1
    sget-object v0, Lxxo;->a:Lxxo;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxxo;

    .line 13
    .line 14
    iget v2, v1, Lxxo;->b:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x1

    .line 17
    .line 18
    iput v2, v1, Lxxo;->b:I

    .line 19
    .line 20
    int-to-long v2, p1

    .line 21
    iput-wide v2, v1, Lxxo;->c:J

    .line 22
    .line 23
    sget-object p1, Lxxl;->a:Lxxl;

    .line 24
    .line 25
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-virtual {p1}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v1, Lxxl;

    .line 35
    .line 36
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    check-cast v0, Lxxo;

    .line 41
    .line 42
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    iput-object v0, v1, Lxxl;->e:Lxxo;

    .line 46
    .line 47
    iget v0, v1, Lxxl;->b:I

    .line 48
    .line 49
    or-int/lit8 v0, v0, 0x40

    .line 50
    .line 51
    iput v0, v1, Lxxl;->b:I

    .line 52
    .line 53
    iget-object v0, p0, Lmac;->g:Ljava/lang/String;

    .line 54
    .line 55
    invoke-direct {p0, p1, v0}, Lmac;->l(Laawz;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    return-void
.end method


# virtual methods
.method public final a(Lxxl;)Lxxl;
    .locals 0

    .line 1
    iget-object p0, p0, Lmac;->h:Lxxl;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Laaxe;->q()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Laawz;->T(Laaxe;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    move-object p1, p0

    .line 17
    check-cast p1, Lxxl;

    .line 18
    .line 19
    :cond_0
    return-object p1
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lmac;->f:Llgt;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Llgt;->e()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final c(Lzrb;Lxxl;J)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Lzrb;->name()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p0, p1, p2, p3, p4}, Lmac;->k(Ljava/lang/String;Lxxl;J)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmac;->b()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d(Lufd;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmac;->e:Llty;

    .line 2
    .line 3
    invoke-interface {v0}, Llty;->aG()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v0}, Llty;->aE()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Lufd;->a()I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    invoke-direct {p0, p1}, Lmac;->m(I)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final e(Lufj;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmac;->e:Llty;

    .line 2
    .line 3
    invoke-interface {v0}, Llty;->aG()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Lufj;->a()I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    invoke-direct {p0, p1}, Lmac;->m(I)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final f(Lufd;Ljava/lang/String;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final g(Lufj;Ljava/lang/String;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h(Lxxl;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lmac;->g:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-direct {p0, p1, v0}, Lmac;->l(Laawz;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final i(ILxxl;J)V
    .locals 0

    .line 1
    packed-switch p1, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    const-string p1, "TRAINING_PROCESS_STOP_REASON"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :pswitch_0
    const-string p1, "TRAINING_PROCESS_MEM_USAGE_NATIVE_PSS"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_1
    const-string p1, "TRAINING_PROCESS_MEM_USAGE_JAVA_HEAP"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_2
    const-string p1, "TRAINING_PROCESS_MEM_LRU_STATE"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :pswitch_3
    const-string p1, "TRAINING_PROCESS_MEM_IMPORTANCE_STATE"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_4
    const-string p1, "TRAINING_SYSTEM_LOW_MEM_STATE"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_5
    const-string p1, "TRAINING_SYSTEM_AVAILABLE_MEM_BEFORE_THRESHOLD"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_6
    const-string p1, "TRAINING_SYSTEM_LOW_MEM_THRESHOLD"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :pswitch_7
    const-string p1, "TRAINING_SYSTEM_AVAILABLE_MEM"

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_8
    const-string p1, "TRAINING_SYSTEM_TOTAL_MEM"

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_9
    const-string p1, "EXAMPLE_STORE_ERROR_COUNT"

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :pswitch_a
    const-string p1, "EXAMPLE_STORE_ITERATOR_OVERALL_CLIENT_LATENCY"

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :pswitch_b
    const-string p1, "EXAMPLE_STORE_ITERATOR_OVERALL_PROXY_LATENCY"

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :pswitch_c
    const-string p1, "EXAMPLE_STORE_ITERATOR_OVERALL_IPC_LATENCY"

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :pswitch_d
    const-string p1, "EXAMPLE_STORE_ITERATOR_OVERALL_LATENCY"

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :pswitch_e
    const-string p1, "EXAMPLE_STORE_ITERATOR_OVERALL_EXAMPLE_SIZE"

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :pswitch_f
    const-string p1, "EXAMPLE_STORE_ITERATOR_OVERALL_EXAMPLE_COUNT"

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :pswitch_10
    const-string p1, "EXAMPLE_STORE_ITERATOR_NEXT_LATENCY"

    .line 56
    .line 57
    :goto_0
    invoke-virtual {p0, p1, p2, p3, p4}, Lmac;->k(Ljava/lang/String;Lxxl;J)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :pswitch_data_0
    .packed-switch 0x1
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
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final j(ILxxl;)Lmab;
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, v0, :cond_3

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p1, v0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-eq p1, v0, :cond_1

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    if-eq p1, v0, :cond_0

    .line 12
    .line 13
    const-string p1, "HTTP_CLIENT_INITIALIZATION_LATENCY"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const-string p1, "EXAMPLE_STORE_ITERATOR_CLOSE_LATENCY"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    const-string p1, "EXAMPLE_STORE_START_QUERY_LATENCY"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_2
    const-string p1, "TRAINING_SAVE_CHECKPOINT_LATENCY"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_3
    const-string p1, "TRAINING_OVERALL_LATENCY"

    .line 26
    .line 27
    :goto_0
    move-object v2, p1

    .line 28
    iget-object p1, p0, Lmac;->b:Luev;

    .line 29
    .line 30
    invoke-interface {p1}, Luev;->b()J

    .line 31
    .line 32
    .line 33
    move-result-wide v4

    .line 34
    new-instance v0, Lmab;

    .line 35
    .line 36
    move-object v1, p0

    .line 37
    move-object v3, p2

    .line 38
    invoke-direct/range {v0 .. v5}, Lmab;-><init>(Lmac;Ljava/lang/String;Lxxl;J)V

    .line 39
    .line 40
    .line 41
    return-object v0
.end method

.method public final k(Ljava/lang/String;Lxxl;J)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmac;->f:Llgt;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    iget-object p2, p0, Lmac;->h:Lxxl;

    .line 8
    .line 9
    :cond_0
    iget-object v1, p0, Lmac;->j:Ljava/util/Set;

    .line 10
    .line 11
    invoke-interface {v1, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    sget-object p0, Llgt;->l:Llgm;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    iget-object p0, p0, Lmac;->i:Llgm;

    .line 21
    .line 22
    :goto_0
    invoke-virtual {v0, p1, p0}, Llgt;->d(Ljava/lang/String;Llgm;)Llgr;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {p2}, Llgo;->a(Laayi;)Llgo;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    iget-object p2, p0, Llgk;->g:Llgm;

    .line 31
    .line 32
    invoke-virtual {p2, p3, p4}, Llgm;->a(J)J

    .line 33
    .line 34
    .line 35
    move-result-wide p2

    .line 36
    invoke-virtual {p0, p2, p3, p1}, Llgj;->a(JLlgo;)V

    .line 37
    .line 38
    .line 39
    :cond_2
    return-void
.end method
