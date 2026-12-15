.class public final Ltyt;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lwrk;

.field public final c:Lubk;

.field public final d:Ltxg;

.field public final e:Ljava/util/concurrent/Executor;

.field public final f:Lwrk;

.field public final g:Lyah;

.field public final h:Lucg;

.field public final i:Lucg;

.field public final j:Lysr;

.field public final k:Lysr;

.field public final l:Lysr;

.field private final m:Ljava/util/List;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lubk;Ljava/util/concurrent/Executor;Ljava/util/List;Lwrk;Lysr;Lwrk;Lwrk;Ltxg;Lucg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance p8, Lucg;

    .line 5
    .line 6
    invoke-direct {p8}, Lucg;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p8, p0, Ltyt;->h:Lucg;

    .line 10
    .line 11
    iput-object p1, p0, Ltyt;->a:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p4, p0, Ltyt;->m:Ljava/util/List;

    .line 14
    .line 15
    iput-object p5, p0, Ltyt;->b:Lwrk;

    .line 16
    .line 17
    iput-object p3, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    iput-object p2, p0, Ltyt;->c:Lubk;

    .line 20
    .line 21
    iput-object p6, p0, Ltyt;->j:Lysr;

    .line 22
    .line 23
    iput-object p7, p0, Ltyt;->f:Lwrk;

    .line 24
    .line 25
    iput-object p9, p0, Ltyt;->d:Ltxg;

    .line 26
    .line 27
    new-instance p1, Lsdc;

    .line 28
    .line 29
    const/4 p2, 0x4

    .line 30
    invoke-direct {p1, p2}, Lsdc;-><init>(I)V

    .line 31
    .line 32
    .line 33
    iput-object p1, p0, Ltyt;->g:Lyah;

    .line 34
    .line 35
    new-instance p1, Lysr;

    .line 36
    .line 37
    invoke-direct {p1, p3}, Lysr;-><init>(Ljava/util/concurrent/Executor;)V

    .line 38
    .line 39
    .line 40
    iput-object p1, p0, Ltyt;->l:Lysr;

    .line 41
    .line 42
    new-instance p1, Lysr;

    .line 43
    .line 44
    invoke-direct {p1, p3}, Lysr;-><init>(Ljava/util/concurrent/Executor;)V

    .line 45
    .line 46
    .line 47
    iput-object p1, p0, Ltyt;->k:Lysr;

    .line 48
    .line 49
    iput-object p10, p0, Ltyt;->i:Lucg;

    .line 50
    .line 51
    return-void
.end method

.method public static a(Ljava/lang/String;JJLjava/lang/String;Laavs;ZLjava/lang/String;)Ltwh;
    .locals 3

    .line 1
    sget-object v0, Ltwh;->a:Ltwh;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Laaxb;

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 13
    .line 14
    check-cast v1, Ltwh;

    .line 15
    .line 16
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    iget v2, v1, Ltwh;->b:I

    .line 20
    .line 21
    or-int/lit8 v2, v2, 0x1

    .line 22
    .line 23
    iput v2, v1, Ltwh;->b:I

    .line 24
    .line 25
    iput-object p0, v1, Ltwh;->c:Ljava/lang/String;

    .line 26
    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object p0, v0, Laaxb;->b:Laaxe;

    .line 31
    .line 32
    check-cast p0, Ltwh;

    .line 33
    .line 34
    iget v1, p0, Ltwh;->b:I

    .line 35
    .line 36
    or-int/lit8 v1, v1, 0x4

    .line 37
    .line 38
    iput v1, p0, Ltwh;->b:I

    .line 39
    .line 40
    long-to-int v1, p1

    .line 41
    int-to-long v1, v1

    .line 42
    iput-wide v1, p0, Ltwh;->e:J

    .line 43
    .line 44
    invoke-virtual {v0}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object p0, v0, Laaxb;->b:Laaxe;

    .line 48
    .line 49
    check-cast p0, Ltwh;

    .line 50
    .line 51
    iget v1, p0, Ltwh;->b:I

    .line 52
    .line 53
    or-int/lit8 v1, v1, 0x20

    .line 54
    .line 55
    iput v1, p0, Ltwh;->b:I

    .line 56
    .line 57
    iput-boolean p7, p0, Ltwh;->h:Z

    .line 58
    .line 59
    invoke-virtual {v0}, Laawz;->O()V

    .line 60
    .line 61
    .line 62
    iget-object p0, v0, Laaxb;->b:Laaxe;

    .line 63
    .line 64
    check-cast p0, Ltwh;

    .line 65
    .line 66
    invoke-static {p8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    iget p7, p0, Ltwh;->b:I

    .line 70
    .line 71
    or-int/lit8 p7, p7, 0x40

    .line 72
    .line 73
    iput p7, p0, Ltwh;->b:I

    .line 74
    .line 75
    iput-object p8, p0, Ltwh;->i:Ljava/lang/String;

    .line 76
    .line 77
    const-wide/16 p7, 0x0

    .line 78
    .line 79
    cmp-long p0, p3, p7

    .line 80
    .line 81
    if-lez p0, :cond_0

    .line 82
    .line 83
    invoke-virtual {v0}, Laawz;->O()V

    .line 84
    .line 85
    .line 86
    iget-object p0, v0, Laaxb;->b:Laaxe;

    .line 87
    .line 88
    check-cast p0, Ltwh;

    .line 89
    .line 90
    iget p7, p0, Ltwh;->b:I

    .line 91
    .line 92
    or-int/lit8 p7, p7, 0x8

    .line 93
    .line 94
    iput p7, p0, Ltwh;->b:I

    .line 95
    .line 96
    long-to-int p7, p3

    .line 97
    int-to-long p7, p7

    .line 98
    iput-wide p7, p0, Ltwh;->f:J

    .line 99
    .line 100
    :cond_0
    const-wide/32 p7, 0x7fffffff

    .line 101
    .line 102
    .line 103
    cmp-long p0, p1, p7

    .line 104
    .line 105
    if-gtz p0, :cond_1

    .line 106
    .line 107
    cmp-long p0, p3, p7

    .line 108
    .line 109
    if-lez p0, :cond_2

    .line 110
    .line 111
    :cond_1
    sget-object p0, Ltwj;->e:Laegx;

    .line 112
    .line 113
    sget-object p7, Ltwj;->a:Ltwj;

    .line 114
    .line 115
    invoke-virtual {p7}, Laaxe;->n()Laawz;

    .line 116
    .line 117
    .line 118
    move-result-object p7

    .line 119
    invoke-virtual {p7}, Laawz;->O()V

    .line 120
    .line 121
    .line 122
    iget-object p8, p7, Laawz;->b:Laaxe;

    .line 123
    .line 124
    check-cast p8, Ltwj;

    .line 125
    .line 126
    iget v1, p8, Ltwj;->b:I

    .line 127
    .line 128
    or-int/lit8 v1, v1, 0x1

    .line 129
    .line 130
    iput v1, p8, Ltwj;->b:I

    .line 131
    .line 132
    iput-wide p1, p8, Ltwj;->c:J

    .line 133
    .line 134
    invoke-virtual {p7}, Laawz;->O()V

    .line 135
    .line 136
    .line 137
    iget-object p1, p7, Laawz;->b:Laaxe;

    .line 138
    .line 139
    check-cast p1, Ltwj;

    .line 140
    .line 141
    iget p2, p1, Ltwj;->b:I

    .line 142
    .line 143
    or-int/lit8 p2, p2, 0x2

    .line 144
    .line 145
    iput p2, p1, Ltwj;->b:I

    .line 146
    .line 147
    iput-wide p3, p1, Ltwj;->d:J

    .line 148
    .line 149
    invoke-virtual {p7}, Laawz;->J()Laaxe;

    .line 150
    .line 151
    .line 152
    move-result-object p1

    .line 153
    check-cast p1, Ltwj;

    .line 154
    .line 155
    invoke-virtual {v0, p0, p1}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 156
    .line 157
    .line 158
    :cond_2
    if-eqz p5, :cond_3

    .line 159
    .line 160
    invoke-virtual {v0}, Laawz;->O()V

    .line 161
    .line 162
    .line 163
    iget-object p0, v0, Laaxb;->b:Laaxe;

    .line 164
    .line 165
    check-cast p0, Ltwh;

    .line 166
    .line 167
    invoke-static {p5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    iget p1, p0, Ltwh;->b:I

    .line 171
    .line 172
    or-int/lit8 p1, p1, 0x2

    .line 173
    .line 174
    iput p1, p0, Ltwh;->b:I

    .line 175
    .line 176
    iput-object p5, p0, Ltwh;->d:Ljava/lang/String;

    .line 177
    .line 178
    :cond_3
    if-eqz p6, :cond_4

    .line 179
    .line 180
    invoke-virtual {v0}, Laawz;->O()V

    .line 181
    .line 182
    .line 183
    iget-object p0, v0, Laaxb;->b:Laaxe;

    .line 184
    .line 185
    check-cast p0, Ltwh;

    .line 186
    .line 187
    invoke-static {p6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    iput-object p6, p0, Ltwh;->g:Laavs;

    .line 191
    .line 192
    iget p1, p0, Ltwh;->b:I

    .line 193
    .line 194
    or-int/lit8 p1, p1, 0x10

    .line 195
    .line 196
    iput p1, p0, Ltwh;->b:I

    .line 197
    .line 198
    :cond_4
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    check-cast p0, Ltwh;

    .line 203
    .line 204
    return-object p0
.end method

.method public static b(Ltwi;)Lxyj;
    .locals 4

    .line 1
    sget-object v0, Lxyj;->a:Lxyj;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Ltwi;->c:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v2, Lxyj;

    .line 15
    .line 16
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    iget v3, v2, Lxyj;->b:I

    .line 20
    .line 21
    or-int/lit8 v3, v3, 0x1

    .line 22
    .line 23
    iput v3, v2, Lxyj;->b:I

    .line 24
    .line 25
    iput-object v1, v2, Lxyj;->c:Ljava/lang/String;

    .line 26
    .line 27
    iget-object v1, p0, Ltwi;->d:Ljava/lang/String;

    .line 28
    .line 29
    invoke-virtual {v0}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v2, Lxyj;

    .line 35
    .line 36
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    iget v3, v2, Lxyj;->b:I

    .line 40
    .line 41
    or-int/lit8 v3, v3, 0x4

    .line 42
    .line 43
    iput v3, v2, Lxyj;->b:I

    .line 44
    .line 45
    iput-object v1, v2, Lxyj;->e:Ljava/lang/String;

    .line 46
    .line 47
    iget v1, p0, Ltwi;->f:I

    .line 48
    .line 49
    invoke-virtual {v0}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast v2, Lxyj;

    .line 55
    .line 56
    iget v3, v2, Lxyj;->b:I

    .line 57
    .line 58
    or-int/lit8 v3, v3, 0x2

    .line 59
    .line 60
    iput v3, v2, Lxyj;->b:I

    .line 61
    .line 62
    iput v1, v2, Lxyj;->d:I

    .line 63
    .line 64
    iget-object v1, p0, Ltwi;->h:Laaxu;

    .line 65
    .line 66
    invoke-interface {v1}, Laaxu;->size()I

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    invoke-virtual {v0}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast v2, Lxyj;

    .line 76
    .line 77
    iget v3, v2, Lxyj;->b:I

    .line 78
    .line 79
    or-int/lit8 v3, v3, 0x8

    .line 80
    .line 81
    iput v3, v2, Lxyj;->b:I

    .line 82
    .line 83
    iput v1, v2, Lxyj;->f:I

    .line 84
    .line 85
    iget-object v1, p0, Ltwi;->j:Ljava/lang/String;

    .line 86
    .line 87
    invoke-virtual {v0}, Laawz;->O()V

    .line 88
    .line 89
    .line 90
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 91
    .line 92
    check-cast v2, Lxyj;

    .line 93
    .line 94
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    iget v3, v2, Lxyj;->b:I

    .line 98
    .line 99
    or-int/lit16 v3, v3, 0x80

    .line 100
    .line 101
    iput v3, v2, Lxyj;->b:I

    .line 102
    .line 103
    iput-object v1, v2, Lxyj;->i:Ljava/lang/String;

    .line 104
    .line 105
    iget-wide v1, p0, Ltwi;->i:J

    .line 106
    .line 107
    invoke-virtual {v0}, Laawz;->O()V

    .line 108
    .line 109
    .line 110
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 111
    .line 112
    check-cast p0, Lxyj;

    .line 113
    .line 114
    iget v3, p0, Lxyj;->b:I

    .line 115
    .line 116
    or-int/lit8 v3, v3, 0x40

    .line 117
    .line 118
    iput v3, p0, Lxyj;->b:I

    .line 119
    .line 120
    iput-wide v1, p0, Lxyj;->h:J

    .line 121
    .line 122
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    check-cast p0, Lxyj;

    .line 127
    .line 128
    return-object p0
.end method

.method public static final k(Ljava/util/Map;Ljava/lang/String;)Lwrk;
    .locals 0

    .line 1
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ltyy;

    .line 6
    .line 7
    invoke-static {p0}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static l(Ltxq;)Lwrk;
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Ltxq;->t:Ljava/lang/String;

    .line 4
    .line 5
    new-instance v0, Lwrt;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    invoke-direct {v0, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object v0, Lwpr;->a:Lwpr;

    .line 15
    .line 16
    :goto_0
    return-object v0
.end method

.method public static m(Lysr;Landroid/net/Uri;Ljava/lang/String;)Ljava/util/List;
    .locals 9

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lysr;->h(Landroid/net/Uri;)Ljava/lang/Iterable;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_3

    .line 19
    .line 20
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Landroid/net/Uri;

    .line 25
    .line 26
    invoke-virtual {p0, v1}, Lysr;->o(Landroid/net/Uri;)Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    invoke-static {p0, v1, p2}, Ltyt;->m(Lysr;Landroid/net/Uri;Ljava/lang/String;)Ljava/util/List;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 37
    .line 38
    .line 39
    goto/16 :goto_1

    .line 40
    .line 41
    :cond_0
    invoke-virtual {v1}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    if-eqz v2, :cond_2

    .line 46
    .line 47
    invoke-virtual {p0, v1}, Lysr;->g(Landroid/net/Uri;)J

    .line 48
    .line 49
    .line 50
    move-result-wide v3

    .line 51
    sget-object v5, Ltwh;->a:Ltwh;

    .line 52
    .line 53
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    check-cast v5, Laaxb;

    .line 58
    .line 59
    const-string v6, ""

    .line 60
    .line 61
    invoke-virtual {v2, p2, v6}, Ljava/lang/String;->replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    invoke-virtual {v5}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v6, v5, Laaxb;->b:Laaxe;

    .line 69
    .line 70
    check-cast v6, Ltwh;

    .line 71
    .line 72
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iget v7, v6, Ltwh;->b:I

    .line 76
    .line 77
    or-int/lit8 v7, v7, 0x1

    .line 78
    .line 79
    iput v7, v6, Ltwh;->b:I

    .line 80
    .line 81
    iput-object v2, v6, Ltwh;->c:Ljava/lang/String;

    .line 82
    .line 83
    long-to-int v2, v3

    .line 84
    invoke-virtual {v5}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v6, v5, Laaxb;->b:Laaxe;

    .line 88
    .line 89
    check-cast v6, Ltwh;

    .line 90
    .line 91
    iget v7, v6, Ltwh;->b:I

    .line 92
    .line 93
    or-int/lit8 v7, v7, 0x4

    .line 94
    .line 95
    iput v7, v6, Ltwh;->b:I

    .line 96
    .line 97
    int-to-long v7, v2

    .line 98
    iput-wide v7, v6, Ltwh;->e:J

    .line 99
    .line 100
    invoke-virtual {v1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    invoke-virtual {v5}, Laawz;->O()V

    .line 105
    .line 106
    .line 107
    iget-object v2, v5, Laaxb;->b:Laaxe;

    .line 108
    .line 109
    check-cast v2, Ltwh;

    .line 110
    .line 111
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    iget v6, v2, Ltwh;->b:I

    .line 115
    .line 116
    or-int/lit8 v6, v6, 0x2

    .line 117
    .line 118
    iput v6, v2, Ltwh;->b:I

    .line 119
    .line 120
    iput-object v1, v2, Ltwh;->d:Ljava/lang/String;

    .line 121
    .line 122
    const-wide/32 v1, 0x7fffffff

    .line 123
    .line 124
    .line 125
    cmp-long v1, v3, v1

    .line 126
    .line 127
    if-lez v1, :cond_1

    .line 128
    .line 129
    sget-object v1, Ltwj;->e:Laegx;

    .line 130
    .line 131
    sget-object v2, Ltwj;->a:Ltwj;

    .line 132
    .line 133
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    invoke-virtual {v2}, Laawz;->O()V

    .line 138
    .line 139
    .line 140
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 141
    .line 142
    check-cast v6, Ltwj;

    .line 143
    .line 144
    iget v7, v6, Ltwj;->b:I

    .line 145
    .line 146
    or-int/lit8 v7, v7, 0x1

    .line 147
    .line 148
    iput v7, v6, Ltwj;->b:I

    .line 149
    .line 150
    iput-wide v3, v6, Ltwj;->c:J

    .line 151
    .line 152
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 153
    .line 154
    .line 155
    move-result-object v2

    .line 156
    check-cast v2, Ltwj;

    .line 157
    .line 158
    invoke-virtual {v5, v1, v2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    :cond_1
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    check-cast v1, Ltwh;

    .line 166
    .line 167
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 168
    .line 169
    .line 170
    :cond_2
    :goto_1
    goto/16 :goto_0

    .line 171
    .line 172
    :cond_3
    return-object v0
.end method

.method public static n(Ltxq;Lwrk;Ljava/lang/String;IZZLubk;Ljava/util/concurrent/Executor;Lysr;)Lycb;
    .locals 7

    if-nez p0, :cond_0

    .line 1
    sget-object p0, Lybx;->a:Lycb;

    return-object p0

    .line 2
    :cond_0
    sget-object v0, Ltwi;->a:Ltwi;

    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    iget-object v1, p0, Ltxq;->d:Ljava/lang/String;

    .line 4
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 5
    check-cast v2, Ltwi;

    .line 6
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v3, v2, Ltwi;->b:I

    const/4 v4, 0x1

    or-int/2addr v3, v4

    iput v3, v2, Ltwi;->b:I

    iput-object v1, v2, Ltwi;->c:Ljava/lang/String;

    iget-object v1, p0, Ltxq;->e:Ljava/lang/String;

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 8
    check-cast v2, Ltwi;

    .line 9
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v3, v2, Ltwi;->b:I

    const/4 v5, 0x2

    or-int/2addr v3, v5

    iput v3, v2, Ltwi;->b:I

    iput-object v1, v2, Ltwi;->d:Ljava/lang/String;

    iget v1, p0, Ltxq;->f:I

    .line 10
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 11
    check-cast v2, Ltwi;

    iget v3, v2, Ltwi;->b:I

    or-int/lit8 v3, v3, 0x8

    iput v3, v2, Ltwi;->b:I

    iput v1, v2, Ltwi;->f:I

    iget-object v1, p0, Ltxq;->g:Laavs;

    if-nez v1, :cond_1

    .line 12
    sget-object v1, Laavs;->a:Laavs;

    .line 13
    :cond_1
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 14
    check-cast v2, Ltwi;

    .line 15
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Ltwi;->l:Laavs;

    iget v1, v2, Ltwi;->b:I

    or-int/lit16 v1, v1, 0x80

    iput v1, v2, Ltwi;->b:I

    iget-wide v1, p0, Ltxq;->s:J

    .line 16
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 17
    check-cast v3, Ltwi;

    iget v6, v3, Ltwi;->b:I

    or-int/lit8 v6, v6, 0x20

    iput v6, v3, Ltwi;->b:I

    iput-wide v1, v3, Ltwi;->i:J

    .line 18
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 19
    check-cast v1, Ltwi;

    add-int/lit8 v2, p3, -0x1

    iput v2, v1, Ltwi;->g:I

    iget v2, v1, Ltwi;->b:I

    or-int/lit8 v2, v2, 0x10

    iput v2, v1, Ltwi;->b:I

    iget-object v1, p0, Ltxq;->u:Laaxu;

    .line 20
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 21
    check-cast v2, Ltwi;

    iget-object v3, v2, Ltwi;->k:Laaxu;

    .line 22
    invoke-interface {v3}, Laaxu;->c()Z

    move-result v6

    if-nez v6, :cond_2

    .line 23
    invoke-interface {v3}, Laaxu;->size()I

    move-result v6

    shl-int/2addr v6, v4

    .line 24
    invoke-interface {v3, v6}, Laaxu;->e(I)Laaxu;

    move-result-object v3

    iput-object v3, v2, Ltwi;->k:Laaxu;

    :cond_2
    iget-object v2, v2, Ltwi;->k:Laaxu;

    .line 25
    invoke-static {v1, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    invoke-virtual {p1}, Lwrk;->f()Z

    move-result v1

    if-eqz v1, :cond_3

    .line 26
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    move-result-object p1

    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 28
    check-cast v1, Ltwi;

    .line 29
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v2, v1, Ltwi;->b:I

    or-int/lit8 v2, v2, 0x40

    iput v2, v1, Ltwi;->b:I

    .line 30
    check-cast p1, Ljava/lang/String;

    iput-object p1, v1, Ltwi;->j:Ljava/lang/String;

    :cond_3
    const/4 p1, 0x4

    if-eqz p2, :cond_4

    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 32
    check-cast v1, Ltwi;

    .line 33
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v2, v1, Ltwi;->b:I

    or-int/2addr v2, p1

    iput v2, v1, Ltwi;->b:I

    iput-object p2, v1, Ltwi;->e:Ljava/lang/String;

    :cond_4
    iget p2, p0, Ltxq;->b:I

    and-int/lit8 p2, p2, 0x20

    if-eqz p2, :cond_6

    iget-object p2, p0, Ltxq;->h:Laavs;

    if-nez p2, :cond_5

    sget-object p2, Laavs;->a:Laavs;

    .line 34
    :cond_5
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 35
    check-cast v1, Ltwi;

    .line 36
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p2, v1, Ltwi;->m:Laavs;

    iget p2, v1, Ltwi;->b:I

    or-int/lit16 p2, p2, 0x100

    iput p2, v1, Ltwi;->b:I

    :cond_6
    move p2, p1

    iget-object p1, p0, Ltxq;->o:Laaxu;

    .line 37
    sget-object v1, Lybx;->a:Lycb;

    const/16 v1, 0x9

    if-eq p3, v5, :cond_8

    iget-object p2, p6, Lubk;->m:Lubv;

    iget-object p3, p0, Ltxq;->o:Laaxu;

    if-nez p3, :cond_7

    sget-object p3, Lybx;->a:Lycb;

    goto :goto_0

    .line 38
    :cond_7
    new-instance p4, Lybx;

    invoke-direct {p4, p3}, Lybx;-><init>(Ljava/lang/Object;)V

    move-object p3, p4

    .line 39
    :goto_0
    invoke-static {p3}, Luds;->d(Lycb;)Luds;

    move-result-object p3

    new-instance p4, Luam;

    const/4 p5, 0x3

    invoke-direct {p4, p0, p5}, Luam;-><init>(Ljava/lang/Object;I)V

    iget-object p0, p2, Lubv;->e:Ljava/lang/Object;

    .line 40
    invoke-virtual {p3, p4, p0}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p3

    new-instance p4, Luaq;

    invoke-direct {p4, p2, v4}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 41
    invoke-virtual {p3, p4, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p2

    new-instance p4, Lsnv;

    const/16 p5, 0xa

    invoke-direct {p4, p3, p5}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 42
    invoke-virtual {p2, p4, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p0

    .line 43
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    move-result-object p0

    new-instance p2, Ltcc;

    const/4 p3, 0x0

    invoke-direct {p2, p1, v0, v1, p3}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 44
    invoke-virtual {p0, p2, p7}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p0

    move-object p4, v0

    goto/16 :goto_3

    .line 45
    :cond_8
    iget-boolean p3, p0, Ltxq;->n:Z

    if-eqz p3, :cond_a

    :try_start_0
    iget-object p3, p6, Lubk;->b:Landroid/content/Context;

    iget-object v2, p6, Lubk;->f:Lwrk;

    iget-object v3, p6, Lubk;->i:Ltxg;

    .line 46
    invoke-interface {v3}, Ltxg;->x()V

    .line 47
    invoke-static {p3, v2, p0}, Lvki;->ad(Landroid/content/Context;Lwrk;Ltxq;)Landroid/net/Uri;

    move-result-object p3
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    if-nez p3, :cond_9

    sget-object p0, Lybx;->a:Lycb;

    return-object p0

    .line 48
    :cond_9
    invoke-virtual {p3}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object p3

    .line 49
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 50
    check-cast v2, Ltwi;

    .line 51
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v3, v2, Ltwi;->b:I

    or-int/lit16 v3, v3, 0x400

    iput v3, v2, Ltwi;->b:I

    iput-object p3, v2, Ltwi;->n:Ljava/lang/String;

    goto :goto_1

    :catch_0
    move-exception v0

    move-object p0, v0

    .line 52
    iget-object p1, p6, Lubk;->i:Ltxg;

    .line 53
    invoke-interface {p1}, Ltxg;->x()V

    .line 54
    throw p0

    .line 55
    :cond_a
    :goto_1
    sget p3, Lucy;->a:I

    .line 56
    invoke-static {p0}, Lvki;->ab(Ltxq;)Z

    move-result p3

    new-instance v2, Lwza;

    .line 57
    invoke-direct {v2, p2}, Lwza;-><init>(I)V

    if-eqz p3, :cond_b

    :try_start_1
    iget-object p2, p6, Lubk;->m:Lubv;

    .line 58
    invoke-virtual {p2, p0}, Lubv;->l(Ltxq;)Lwze;

    move-result-object p2

    invoke-virtual {v2, p2}, Lwza;->j(Ljava/util/Map;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_2

    :catch_1
    move-exception v0

    move-object p0, v0

    .line 59
    iget-object p1, p6, Lubk;->i:Ltxg;

    .line 60
    invoke-interface {p1}, Ltxg;->x()V

    .line 61
    throw p0

    :cond_b
    :goto_2
    const/4 p2, 0x0

    .line 62
    invoke-virtual {v2, p2}, Lwza;->f(Z)Lwze;

    move-result-object p2

    .line 63
    invoke-virtual {p6}, Lubk;->e()Lycb;

    move-result-object v2

    invoke-static {v2}, Luds;->d(Lycb;)Luds;

    move-result-object v2

    new-instance v3, Lubj;

    invoke-direct {v3, p6, p3, p5, p0}, Lubj;-><init>(Lubk;ZZLtxq;)V

    iget-object p0, p6, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 64
    invoke-virtual {v2, v3, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v2

    new-instance v3, Lube;

    invoke-direct {v3, p6, p3, p5, p2}, Lube;-><init>(Lubk;ZZLwze;)V

    .line 65
    invoke-virtual {v2, v3, p0}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p2

    new-instance p3, Luam;

    const/4 p5, 0x7

    invoke-direct {p3, p6, p5}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 66
    invoke-virtual {p2, p3, p0}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p0

    .line 67
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    move-result-object p6

    new-instance p0, Luae;

    const/4 p5, 0x1

    move p2, p4

    move-object p3, p8

    move-object p4, v0

    invoke-direct/range {p0 .. p5}, Luae;-><init>(Ljava/util/List;ZLysr;Laawz;I)V

    .line 68
    invoke-virtual {p6, p0, p7}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p0

    .line 69
    :goto_3
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    move-result-object p0

    new-instance p1, Lqfv;

    invoke-direct {p1, p4, v1}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 70
    invoke-virtual {p0, p1, p7}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p0

    new-instance p1, Ltyp;

    invoke-direct {p1, v4}, Ltyp;-><init>(I)V

    const-class p2, Ltxe;

    .line 71
    invoke-virtual {p0, p2, p1, p7}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    move-result-object p0

    return-object p0
.end method

.method private final o(Z)Lycb;
    .locals 4

    .line 1
    invoke-virtual {p0}, Ltyt;->h()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Ltyh;

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    invoke-direct {v1, p0, p1, v2}, Ltyh;-><init>(Ltyt;ZI)V

    .line 13
    .line 14
    .line 15
    iget-object v2, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    new-instance v1, Lsnv;

    .line 22
    .line 23
    const/4 v3, 0x4

    .line 24
    invoke-direct {v1, p0, v3}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    new-instance v1, Ltyh;

    .line 32
    .line 33
    const/4 v3, 0x0

    .line 34
    invoke-direct {v1, p0, p1, v3}, Ltyh;-><init>(Ltyt;ZI)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    return-object p0
.end method

.method private final p(ILycb;JLxyj;Ltys;Ltyr;)V
    .locals 9

    .line 1
    new-instance v0, Ltyg;

    .line 2
    .line 3
    move-object v1, p0

    .line 4
    move v8, p1

    .line 5
    move-object v5, p2

    .line 6
    move-wide v2, p3

    .line 7
    move-object v4, p5

    .line 8
    move-object v7, p6

    .line 9
    move-object/from16 v6, p7

    .line 10
    .line 11
    invoke-direct/range {v0 .. v8}, Ltyg;-><init>(Ltyt;JLxyj;Lycb;Ltyr;Ltys;I)V

    .line 12
    .line 13
    .line 14
    sget p0, Lwnx;->a:I

    .line 15
    .line 16
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance p1, Lacyx;

    .line 21
    .line 22
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    new-instance p3, Lacdk;

    .line 26
    .line 27
    const/4 p4, 0x1

    .line 28
    invoke-direct {p3, p1, p0, v0, p4}, Lacdk;-><init>(Lacyx;Lwnp;Ljava/lang/Runnable;I)V

    .line 29
    .line 30
    .line 31
    sget-object p0, Lyav;->a:Lyav;

    .line 32
    .line 33
    invoke-interface {p2, p3, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method


# virtual methods
.method public final c(Ltwn;)Lycb;
    .locals 10

    .line 1
    iget-object v0, p0, Ltyt;->i:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->e()J

    .line 4
    .line 5
    .line 6
    move-result-wide v3

    .line 7
    new-instance v0, Ltim;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    const/4 v2, 0x4

    .line 11
    invoke-direct {v0, p0, p1, v2, v1}, Ltim;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 12
    .line 13
    .line 14
    iget-object v1, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    iget-object v5, p0, Ltyt;->h:Lucg;

    .line 17
    .line 18
    invoke-virtual {v5, v0, v1}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    sget-object v1, Lxyj;->a:Lxyj;

    .line 23
    .line 24
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    iget-object v5, p1, Ltwn;->a:Ltwu;

    .line 29
    .line 30
    iget-object v6, v5, Ltwu;->c:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {v1}, Laawz;->O()V

    .line 33
    .line 34
    .line 35
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 36
    .line 37
    check-cast v7, Lxyj;

    .line 38
    .line 39
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    iget v8, v7, Lxyj;->b:I

    .line 43
    .line 44
    or-int/lit8 v8, v8, 0x1

    .line 45
    .line 46
    iput v8, v7, Lxyj;->b:I

    .line 47
    .line 48
    iput-object v6, v7, Lxyj;->c:Ljava/lang/String;

    .line 49
    .line 50
    iget-wide v6, v5, Ltwu;->k:J

    .line 51
    .line 52
    invoke-virtual {v1}, Laawz;->O()V

    .line 53
    .line 54
    .line 55
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 56
    .line 57
    check-cast v8, Lxyj;

    .line 58
    .line 59
    iget v9, v8, Lxyj;->b:I

    .line 60
    .line 61
    or-int/lit8 v9, v9, 0x40

    .line 62
    .line 63
    iput v9, v8, Lxyj;->b:I

    .line 64
    .line 65
    iput-wide v6, v8, Lxyj;->h:J

    .line 66
    .line 67
    iget-object v6, v5, Ltwu;->l:Ljava/lang/String;

    .line 68
    .line 69
    invoke-virtual {v1}, Laawz;->O()V

    .line 70
    .line 71
    .line 72
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v7, Lxyj;

    .line 75
    .line 76
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    iget v8, v7, Lxyj;->b:I

    .line 80
    .line 81
    or-int/lit16 v8, v8, 0x80

    .line 82
    .line 83
    iput v8, v7, Lxyj;->b:I

    .line 84
    .line 85
    iput-object v6, v7, Lxyj;->i:Ljava/lang/String;

    .line 86
    .line 87
    iget-object v6, p1, Ltwn;->b:Lwrk;

    .line 88
    .line 89
    invoke-virtual {v6}, Lwrk;->f()Z

    .line 90
    .line 91
    .line 92
    invoke-virtual {v1}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast v6, Lxyj;

    .line 98
    .line 99
    iget v7, v6, Lxyj;->b:I

    .line 100
    .line 101
    or-int/lit8 v7, v7, 0x20

    .line 102
    .line 103
    iput v7, v6, Lxyj;->b:I

    .line 104
    .line 105
    const/4 v7, 0x0

    .line 106
    iput-boolean v7, v6, Lxyj;->g:Z

    .line 107
    .line 108
    iget-object p1, p1, Ltwn;->c:Lwrk;

    .line 109
    .line 110
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    invoke-virtual {v1}, Laawz;->O()V

    .line 115
    .line 116
    .line 117
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 118
    .line 119
    check-cast v6, Lxyj;

    .line 120
    .line 121
    iget v8, v6, Lxyj;->b:I

    .line 122
    .line 123
    or-int/lit16 v8, v8, 0x100

    .line 124
    .line 125
    iput v8, v6, Lxyj;->b:I

    .line 126
    .line 127
    iput-boolean p1, v6, Lxyj;->j:Z

    .line 128
    .line 129
    iget p1, v5, Ltwu;->e:I

    .line 130
    .line 131
    invoke-virtual {v1}, Laawz;->O()V

    .line 132
    .line 133
    .line 134
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 135
    .line 136
    check-cast v6, Lxyj;

    .line 137
    .line 138
    iget v8, v6, Lxyj;->b:I

    .line 139
    .line 140
    or-int/lit8 v8, v8, 0x2

    .line 141
    .line 142
    iput v8, v6, Lxyj;->b:I

    .line 143
    .line 144
    iput p1, v6, Lxyj;->d:I

    .line 145
    .line 146
    iget-object p1, v5, Ltwu;->d:Ljava/lang/String;

    .line 147
    .line 148
    invoke-virtual {v1}, Laawz;->O()V

    .line 149
    .line 150
    .line 151
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 152
    .line 153
    check-cast v6, Lxyj;

    .line 154
    .line 155
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    iget v8, v6, Lxyj;->b:I

    .line 159
    .line 160
    or-int/2addr v8, v2

    .line 161
    iput v8, v6, Lxyj;->b:I

    .line 162
    .line 163
    iput-object p1, v6, Lxyj;->e:Ljava/lang/String;

    .line 164
    .line 165
    iget-object p1, v5, Ltwu;->j:Laaxu;

    .line 166
    .line 167
    invoke-interface {p1}, Laaxu;->size()I

    .line 168
    .line 169
    .line 170
    move-result p1

    .line 171
    invoke-virtual {v1}, Laawz;->O()V

    .line 172
    .line 173
    .line 174
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 175
    .line 176
    check-cast v2, Lxyj;

    .line 177
    .line 178
    iget v5, v2, Lxyj;->b:I

    .line 179
    .line 180
    or-int/lit8 v5, v5, 0x8

    .line 181
    .line 182
    iput v5, v2, Lxyj;->b:I

    .line 183
    .line 184
    iput p1, v2, Lxyj;->f:I

    .line 185
    .line 186
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    move-object v5, p1

    .line 191
    check-cast v5, Lxyj;

    .line 192
    .line 193
    new-instance v6, Ltyn;

    .line 194
    .line 195
    invoke-direct {v6, v5}, Ltyn;-><init>(Lxyj;)V

    .line 196
    .line 197
    .line 198
    move p1, v7

    .line 199
    new-instance v7, Ltyo;

    .line 200
    .line 201
    invoke-direct {v7, p1}, Ltyo;-><init>(I)V

    .line 202
    .line 203
    .line 204
    const/4 v1, 0x3

    .line 205
    move-object v2, v0

    .line 206
    move-object v0, p0

    .line 207
    invoke-direct/range {v0 .. v7}, Ltyt;->p(ILycb;JLxyj;Ltys;Ltyr;)V

    .line 208
    .line 209
    .line 210
    return-object v2
.end method

.method public final d(Ltxx;Ltxq;ZZZ)Lycb;
    .locals 9

    .line 1
    invoke-static {p2}, Ltyt;->l(Ltxq;)Lwrk;

    .line 2
    .line 3
    .line 4
    move-result-object v1

    .line 5
    iget v0, p1, Ltxx;->b:I

    .line 6
    .line 7
    and-int/lit8 v0, v0, 0x4

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p1, p1, Ltxx;->e:Ljava/lang/String;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p1, 0x0

    .line 15
    :goto_0
    move-object v2, p1

    .line 16
    const/4 p1, 0x1

    .line 17
    if-eq p1, p3, :cond_1

    .line 18
    .line 19
    const/4 p1, 0x3

    .line 20
    goto :goto_1

    .line 21
    :cond_1
    const/4 p1, 0x2

    .line 22
    :goto_1
    move v3, p1

    .line 23
    iget-object v6, p0, Ltyt;->c:Lubk;

    .line 24
    .line 25
    iget-object v7, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    iget-object v8, p0, Ltyt;->j:Lysr;

    .line 28
    .line 29
    move-object v0, p2

    .line 30
    move v4, p4

    .line 31
    move v5, p5

    .line 32
    invoke-static/range {v0 .. v8}, Ltyt;->n(Ltxq;Lwrk;Ljava/lang/String;IZZLubk;Ljava/util/concurrent/Executor;Lysr;)Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    new-instance p1, Lspc;

    .line 37
    .line 38
    const/16 p2, 0x13

    .line 39
    .line 40
    invoke-direct {p1, p2}, Lspc;-><init>(I)V

    .line 41
    .line 42
    .line 43
    sget p2, Lwnx;->a:I

    .line 44
    .line 45
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 46
    .line 47
    .line 48
    move-result-object p2

    .line 49
    new-instance p3, Lwnv;

    .line 50
    .line 51
    invoke-direct {p3, p2, p1}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 52
    .line 53
    .line 54
    sget p1, Lyab;->c:I

    .line 55
    .line 56
    new-instance p1, Lyaa;

    .line 57
    .line 58
    invoke-direct {p1, p0, p3}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 59
    .line 60
    .line 61
    invoke-static {v7, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 62
    .line 63
    .line 64
    move-result-object p2

    .line 65
    invoke-interface {p0, p1, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 66
    .line 67
    .line 68
    return-object p1
.end method

.method public final e(Ltxi;)Lycb;
    .locals 9

    .line 1
    iget-object v0, p0, Ltyt;->i:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->e()J

    .line 4
    .line 5
    .line 6
    move-result-wide v3

    .line 7
    new-instance v0, Lnsz;

    .line 8
    .line 9
    const/16 v1, 0x10

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-direct {v0, p0, p1, v1, v2}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    iget-object v2, p0, Ltyt;->h:Lucg;

    .line 18
    .line 19
    invoke-virtual {v2, v0, v1}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    sget-object v0, Lxyj;->a:Lxyj;

    .line 24
    .line 25
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {v0}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v1, Lxyj;

    .line 35
    .line 36
    iget-object p1, p1, Ltxi;->a:Ljava/lang/String;

    .line 37
    .line 38
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    iget v5, v1, Lxyj;->b:I

    .line 42
    .line 43
    const/4 v6, 0x1

    .line 44
    or-int/2addr v5, v6

    .line 45
    iput v5, v1, Lxyj;->b:I

    .line 46
    .line 47
    iput-object p1, v1, Lxyj;->c:Ljava/lang/String;

    .line 48
    .line 49
    invoke-virtual {v0}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast p1, Lxyj;

    .line 55
    .line 56
    iget v1, p1, Lxyj;->b:I

    .line 57
    .line 58
    or-int/lit8 v1, v1, 0x20

    .line 59
    .line 60
    iput v1, p1, Lxyj;->b:I

    .line 61
    .line 62
    const/4 v1, 0x0

    .line 63
    iput-boolean v1, p1, Lxyj;->g:Z

    .line 64
    .line 65
    invoke-virtual {v0}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast p1, Lxyj;

    .line 71
    .line 72
    iget v1, p1, Lxyj;->b:I

    .line 73
    .line 74
    or-int/lit8 v1, v1, 0x2

    .line 75
    .line 76
    iput v1, p1, Lxyj;->b:I

    .line 77
    .line 78
    const/4 v1, -0x1

    .line 79
    iput v1, p1, Lxyj;->d:I

    .line 80
    .line 81
    invoke-virtual {v0}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast p1, Lxyj;

    .line 87
    .line 88
    iget v1, p1, Lxyj;->b:I

    .line 89
    .line 90
    or-int/lit8 v1, v1, 0x40

    .line 91
    .line 92
    iput v1, p1, Lxyj;->b:I

    .line 93
    .line 94
    const-wide/16 v7, -0x1

    .line 95
    .line 96
    iput-wide v7, p1, Lxyj;->h:J

    .line 97
    .line 98
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    move-object v5, p1

    .line 103
    check-cast v5, Lxyj;

    .line 104
    .line 105
    move p1, v6

    .line 106
    new-instance v6, Ltyi;

    .line 107
    .line 108
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 109
    .line 110
    .line 111
    new-instance v7, Ltyo;

    .line 112
    .line 113
    invoke-direct {v7, p1}, Ltyo;-><init>(I)V

    .line 114
    .line 115
    .line 116
    const/4 v1, 0x4

    .line 117
    move-object v0, p0

    .line 118
    invoke-direct/range {v0 .. v7}, Ltyt;->p(ILycb;JLxyj;Ltys;Ltyr;)V

    .line 119
    .line 120
    .line 121
    return-object v2
.end method

.method public final f(Ltxk;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lnsz;

    .line 2
    .line 3
    const/16 v1, 0xf

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 10
    .line 11
    iget-object p0, p0, Ltyt;->h:Lucg;

    .line 12
    .line 13
    invoke-virtual {p0, v0, p1}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final g(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sparse-switch v0, :sswitch_data_0

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :sswitch_0
    const-string v0, "MDD.WIFI.CHARGING.PERIODIC.TASK"

    .line 10
    .line 11
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    const/4 p1, 0x1

    .line 18
    invoke-direct {p0, p1}, Ltyt;->o(Z)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    goto :goto_1

    .line 23
    :sswitch_1
    const-string v0, "MDD.CHARGING.PERIODIC.TASK"

    .line 24
    .line 25
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0}, Ltyt;->h()Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    new-instance v0, Lsnv;

    .line 36
    .line 37
    const/4 v1, 0x5

    .line 38
    invoke-direct {v0, p0, v1}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    invoke-static {v0}, Lwnx;->b(Lyah;)Lyah;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    iget-object p0, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 46
    .line 47
    invoke-static {p1, v0, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    goto :goto_1

    .line 52
    :sswitch_2
    const-string v0, "MDD.CELLULAR.CHARGING.PERIODIC.TASK"

    .line 53
    .line 54
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-eqz v0, :cond_0

    .line 59
    .line 60
    const/4 p1, 0x0

    .line 61
    invoke-direct {p0, p1}, Ltyt;->o(Z)Lycb;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_1

    .line 66
    :sswitch_3
    const-string v0, "MDD.MAINTENANCE.PERIODIC.GCM.TASK"

    .line 67
    .line 68
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_0

    .line 73
    .line 74
    iget-object p1, p0, Ltyt;->h:Lucg;

    .line 75
    .line 76
    iget-object v0, p0, Ltyt;->c:Lubk;

    .line 77
    .line 78
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    new-instance v1, Llxi;

    .line 82
    .line 83
    const/4 v2, 0x3

    .line 84
    invoke-direct {v1, v0, v2}, Llxi;-><init>(Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    iget-object p0, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 88
    .line 89
    invoke-virtual {p1, v1, p0}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    goto :goto_1

    .line 94
    :cond_0
    :goto_0
    sget p0, Lucy;->a:I

    .line 95
    .line 96
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 101
    .line 102
    const-string v0, "Unknown task tag sent to MDD.handleTask() "

    .line 103
    .line 104
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    :goto_1
    return-object p0

    .line 116
    nop

    .line 117
    :sswitch_data_0
    .sparse-switch
        -0x7d805687 -> :sswitch_3
        -0x47b0cb22 -> :sswitch_2
        -0x41ed244 -> :sswitch_1
        0x1a1ace53 -> :sswitch_0
    .end sparse-switch
.end method

.method public final h()Lycb;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Ltyt;->m:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lmmo;

    .line 23
    .line 24
    invoke-virtual {v2, p0}, Lmmo;->a(Ltyt;)Lycb;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-static {v0}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    new-instance v1, Lrhf;

    .line 37
    .line 38
    const/4 v2, 0x2

    .line 39
    invoke-direct {v1, v2}, Lrhf;-><init>(I)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 43
    .line 44
    invoke-virtual {v0, v1, p0}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    return-object p0
.end method

.method public final i(Ltyv;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Ltim;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, p0, p1, v1}, Ltim;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    iget-object p0, p0, Ltyt;->h:Lucg;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final j()Ljava/lang/String;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "%s: Couldn\'t get debug info: %s"

    .line 4
    .line 5
    const-string v2, "MobileDataDownload"

    .line 6
    .line 7
    const-string v3, ",\n"

    .line 8
    .line 9
    new-instance v4, Ljava/io/ByteArrayOutputStream;

    .line 10
    .line 11
    invoke-direct {v4}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 12
    .line 13
    .line 14
    new-instance v5, Ljava/io/PrintWriter;

    .line 15
    .line 16
    invoke-direct {v5, v4}, Ljava/io/PrintWriter;-><init>(Ljava/io/OutputStream;)V

    .line 17
    .line 18
    .line 19
    const/4 v6, 0x2

    .line 20
    const/4 v8, 0x1

    .line 21
    :try_start_0
    iget-object v9, v0, Ltyt;->c:Lubk;

    .line 22
    .line 23
    invoke-virtual {v9}, Lubk;->e()Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object v10

    .line 27
    new-instance v11, Luba;

    .line 28
    .line 29
    const/16 v12, 0x9

    .line 30
    .line 31
    invoke-direct {v11, v9, v5, v12}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iget-object v9, v9, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    invoke-static {v10, v11, v9}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object v9

    .line 40
    sget-object v10, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 41
    .line 42
    check-cast v9, Lxzq;

    .line 43
    .line 44
    const-wide/16 v11, 0x3

    .line 45
    .line 46
    invoke-virtual {v9, v11, v12, v10}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    const-string v9, "==== MOBSTORE_DEBUG_INFO ===="

    .line 50
    .line 51
    invoke-virtual {v5, v9}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    iget-object v9, v0, Ltyt;->j:Lysr;

    .line 55
    .line 56
    iget-object v10, v9, Lysr;->b:Ljava/lang/Object;

    .line 57
    .line 58
    invoke-interface {v10}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 59
    .line 60
    .line 61
    move-result-object v10

    .line 62
    new-instance v13, Lubq;

    .line 63
    .line 64
    const/16 v14, 0x11

    .line 65
    .line 66
    invoke-direct {v13, v9, v14}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 67
    .line 68
    .line 69
    invoke-static {v10, v13}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 70
    .line 71
    .line 72
    move-result-object v10

    .line 73
    invoke-static {v10}, Lxku;->r(Ljava/lang/Iterable;)Ljava/util/TreeSet;

    .line 74
    .line 75
    .line 76
    move-result-object v10

    .line 77
    invoke-static {v3, v10}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v10

    .line 81
    iget-object v13, v9, Lysr;->a:Ljava/lang/Object;

    .line 82
    .line 83
    invoke-interface {v13}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 84
    .line 85
    .line 86
    move-result-object v13

    .line 87
    new-instance v15, Lunm;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_3

    .line 88
    .line 89
    const/16 v16, 0x0

    .line 90
    .line 91
    const/16 v7, 0x14

    .line 92
    .line 93
    :try_start_1
    invoke-direct {v15, v7}, Lunm;-><init>(I)V

    .line 94
    .line 95
    .line 96
    invoke-static {v13, v15}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 97
    .line 98
    .line 99
    move-result-object v7

    .line 100
    invoke-static {v7}, Lxku;->r(Ljava/lang/Iterable;)Ljava/util/TreeSet;

    .line 101
    .line 102
    .line 103
    move-result-object v7

    .line 104
    invoke-static {v3, v7}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v7

    .line 108
    iget-object v9, v9, Lysr;->c:Ljava/lang/Object;

    .line 109
    .line 110
    new-instance v13, Lvnj;

    .line 111
    .line 112
    invoke-direct {v13, v8}, Lvnj;-><init>(I)V

    .line 113
    .line 114
    .line 115
    invoke-static {v9, v13}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 116
    .line 117
    .line 118
    move-result-object v9

    .line 119
    invoke-static {v9}, Lxku;->r(Ljava/lang/Iterable;)Ljava/util/TreeSet;

    .line 120
    .line 121
    .line 122
    move-result-object v9

    .line 123
    invoke-static {v3, v9}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    const-string v9, "Registered Mobstore Plugins:\n\nBackends:\n%1$s\n\nTransforms:\n%2$s\n\nMonitors:\n%3$s"

    .line 128
    .line 129
    const/4 v13, 0x3

    .line 130
    new-array v13, v13, [Ljava/lang/Object;

    .line 131
    .line 132
    aput-object v10, v13, v16

    .line 133
    .line 134
    aput-object v7, v13, v8

    .line 135
    .line 136
    aput-object v3, v13, v6

    .line 137
    .line 138
    invoke-static {v9, v13}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    invoke-virtual {v5, v3}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    const-string v3, "==== END MOBSTORE_DEBUG_INFO ===="

    .line 146
    .line 147
    invoke-virtual {v5, v3}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    const-string v3, "==== MDD Backgground Task Info ==="

    .line 151
    .line 152
    invoke-virtual {v5, v3}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    iget-object v3, v0, Ltyt;->h:Lucg;

    .line 156
    .line 157
    new-instance v7, Lgqq;

    .line 158
    .line 159
    invoke-direct {v7, v0, v14}, Lgqq;-><init>(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    iget-object v9, v0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 163
    .line 164
    invoke-virtual {v3, v7, v9}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    sget-object v7, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 169
    .line 170
    invoke-interface {v3, v11, v12, v7}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v3

    .line 174
    check-cast v3, Ltxb;

    .line 175
    .line 176
    iget-object v3, v3, Ltxb;->a:Lwze;

    .line 177
    .line 178
    invoke-virtual {v3}, Lwze;->js()Lxaf;

    .line 179
    .line 180
    .line 181
    move-result-object v3

    .line 182
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 187
    .line 188
    .line 189
    move-result v7

    .line 190
    if-eqz v7, :cond_0

    .line 191
    .line 192
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v7

    .line 196
    check-cast v7, Ljava/util/Map$Entry;

    .line 197
    .line 198
    const-string v9, "Background task %s last run at %s UTC \n"

    .line 199
    .line 200
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v10

    .line 204
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v7

    .line 208
    new-array v11, v6, [Ljava/lang/Object;

    .line 209
    .line 210
    aput-object v10, v11, v16

    .line 211
    .line 212
    aput-object v7, v11, v8

    .line 213
    .line 214
    invoke-virtual {v5, v9, v11}, Ljava/io/PrintWriter;->printf(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 215
    .line 216
    .line 217
    const-string v7, "Time now is %s UTC \n"

    .line 218
    .line 219
    iget-object v9, v0, Ltyt;->i:Lucg;

    .line 220
    .line 221
    invoke-virtual {v9}, Lucg;->d()J

    .line 222
    .line 223
    .line 224
    move-result-wide v9

    .line 225
    invoke-static {v9, v10}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 226
    .line 227
    .line 228
    move-result-object v9

    .line 229
    new-array v10, v8, [Ljava/lang/Object;

    .line 230
    .line 231
    aput-object v9, v10, v16

    .line 232
    .line 233
    invoke-virtual {v5, v7, v10}, Ljava/io/PrintWriter;->printf(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 234
    .line 235
    .line 236
    goto :goto_0

    .line 237
    :cond_0
    const-string v0, "==== END MDD Background Task Info ===="

    .line 238
    .line 239
    invoke-virtual {v5, v0}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_0

    .line 240
    .line 241
    .line 242
    invoke-virtual {v5}, Ljava/io/PrintWriter;->flush()V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v4}, Ljava/io/ByteArrayOutputStream;->toString()Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    goto :goto_4

    .line 250
    :catch_0
    move-exception v0

    .line 251
    goto :goto_1

    .line 252
    :catch_1
    move-exception v0

    .line 253
    goto :goto_3

    .line 254
    :catch_2
    move-exception v0

    .line 255
    goto :goto_3

    .line 256
    :catch_3
    move-exception v0

    .line 257
    const/16 v16, 0x0

    .line 258
    .line 259
    :goto_1
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 260
    .line 261
    .line 262
    move-result-object v3

    .line 263
    invoke-virtual {v3}, Ljava/lang/Thread;->interrupt()V

    .line 264
    .line 265
    .line 266
    new-array v3, v6, [Ljava/lang/Object;

    .line 267
    .line 268
    aput-object v2, v3, v16

    .line 269
    .line 270
    aput-object v0, v3, v8

    .line 271
    .line 272
    invoke-static {v1, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    invoke-static {v0}, Lucy;->a(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    goto :goto_4

    .line 280
    :catch_4
    move-exception v0

    .line 281
    goto :goto_2

    .line 282
    :catch_5
    move-exception v0

    .line 283
    :goto_2
    const/16 v16, 0x0

    .line 284
    .line 285
    :goto_3
    new-array v3, v6, [Ljava/lang/Object;

    .line 286
    .line 287
    aput-object v2, v3, v16

    .line 288
    .line 289
    aput-object v0, v3, v8

    .line 290
    .line 291
    invoke-static {v1, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    invoke-static {v0}, Lucy;->a(Ljava/lang/String;)V

    .line 296
    .line 297
    .line 298
    :goto_4
    return-object v0
.end method
