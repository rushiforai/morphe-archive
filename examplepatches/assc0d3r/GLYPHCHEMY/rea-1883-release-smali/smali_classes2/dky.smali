.class public final Ldky;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public b:Z

.field public c:Z

.field public d:Z

.field public e:Ljava/lang/String;

.field public final f:Lqhw;

.field public final g:Lgna;

.field private h:Ljava/lang/String;

.field private i:Ljava/lang/String;

.field private j:I

.field private k:I

.field private l:Z

.field private final m:Lpgl;

.field private final n:Lpmi;

.field private final o:Lric;


# direct methods
.method public constructor <init>(Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Ldky;->a:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Ldky;->b:Z

    .line 8
    .line 9
    iput-boolean v0, p0, Ldky;->c:Z

    .line 10
    .line 11
    const-string v1, ""

    .line 12
    .line 13
    iput-object v1, p0, Ldky;->h:Ljava/lang/String;

    .line 14
    .line 15
    iput-object v1, p0, Ldky;->i:Ljava/lang/String;

    .line 16
    .line 17
    iput v0, p0, Ldky;->j:I

    .line 18
    .line 19
    iput v0, p0, Ldky;->k:I

    .line 20
    .line 21
    iput-boolean v0, p0, Ldky;->d:Z

    .line 22
    .line 23
    iput-boolean v0, p0, Ldky;->l:Z

    .line 24
    .line 25
    const-string v0, "zz"

    .line 26
    .line 27
    iput-object v0, p0, Ldky;->e:Ljava/lang/String;

    .line 28
    .line 29
    new-instance v0, Lgna;

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    invoke-direct {v0, v1, v1}, Lgna;-><init>([C[B)V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Ldky;->g:Lgna;

    .line 36
    .line 37
    new-instance v0, Ldkv;

    .line 38
    .line 39
    invoke-direct {v0, p0}, Ldkv;-><init>(Ldky;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Ldky;->m:Lpgl;

    .line 43
    .line 44
    new-instance v0, Ldkw;

    .line 45
    .line 46
    invoke-direct {v0, p0}, Ldkw;-><init>(Ldky;)V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Ldky;->n:Lpmi;

    .line 50
    .line 51
    new-instance v0, Ldkx;

    .line 52
    .line 53
    invoke-direct {v0, p0}, Ldkx;-><init>(Ldky;)V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Ldky;->o:Lric;

    .line 57
    .line 58
    iput-object p1, p0, Ldky;->f:Lqhw;

    .line 59
    .line 60
    invoke-virtual {p0}, Ldky;->d()V

    .line 61
    .line 62
    .line 63
    return-void
.end method

.method public static e(Lxvn;ILjava/lang/String;)Lxvo;
    .locals 2

    .line 1
    sget-object v0, Lxvo;->a:Lxvo;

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
    check-cast v1, Lxvo;

    .line 13
    .line 14
    add-int/lit8 p1, p1, -0x1

    .line 15
    .line 16
    iput p1, v1, Lxvo;->d:I

    .line 17
    .line 18
    iget p1, v1, Lxvo;->b:I

    .line 19
    .line 20
    or-int/lit8 p1, p1, 0x2

    .line 21
    .line 22
    iput p1, v1, Lxvo;->b:I

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast p1, Lxvo;

    .line 30
    .line 31
    iget p0, p0, Lxvn;->d:I

    .line 32
    .line 33
    iput p0, p1, Lxvo;->e:I

    .line 34
    .line 35
    iget p0, p1, Lxvo;->b:I

    .line 36
    .line 37
    or-int/lit8 p0, p0, 0x4

    .line 38
    .line 39
    iput p0, p1, Lxvo;->b:I

    .line 40
    .line 41
    invoke-virtual {v0}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast p0, Lxvo;

    .line 47
    .line 48
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    iget p1, p0, Lxvo;->b:I

    .line 52
    .line 53
    or-int/lit8 p1, p1, 0x20

    .line 54
    .line 55
    iput p1, p0, Lxvo;->b:I

    .line 56
    .line 57
    iput-object p2, p0, Lxvo;->h:Ljava/lang/String;

    .line 58
    .line 59
    invoke-virtual {v0}, Laawz;->O()V

    .line 60
    .line 61
    .line 62
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 63
    .line 64
    check-cast p0, Lxvo;

    .line 65
    .line 66
    iget p1, p0, Lxvo;->b:I

    .line 67
    .line 68
    or-int/lit8 p1, p1, 0x8

    .line 69
    .line 70
    iput p1, p0, Lxvo;->b:I

    .line 71
    .line 72
    const/4 p1, 0x1

    .line 73
    iput p1, p0, Lxvo;->f:I

    .line 74
    .line 75
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lxvo;

    .line 80
    .line 81
    return-object p0
.end method

.method private static final f(Lpfx;Ljava/lang/String;I)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpfx;->c()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lpfx;->f()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-int/2addr v0, v1

    .line 10
    if-ge p2, v0, :cond_2

    .line 11
    .line 12
    invoke-virtual {p0}, Lpfx;->c()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    add-int/2addr v1, p2

    .line 21
    if-ge v0, v1, :cond_2

    .line 22
    .line 23
    invoke-virtual {p0}, Lpfx;->c()I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-le p2, v0, :cond_0

    .line 28
    .line 29
    invoke-virtual {p0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {p0}, Lpfx;->c()I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    sub-int/2addr p2, v1

    .line 38
    invoke-virtual {p0}, Lpfx;->f()I

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    invoke-interface {v0, p2, p0}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-static {p0, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    goto :goto_0

    .line 51
    :cond_0
    invoke-virtual {p0}, Lpfx;->c()I

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-ge p2, v0, :cond_1

    .line 56
    .line 57
    invoke-virtual {p0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    invoke-virtual {p0}, Lpfx;->c()I

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    sub-int/2addr p0, p2

    .line 70
    invoke-virtual {p1, p0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-static {v0, p0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 75
    .line 76
    .line 77
    move-result p0

    .line 78
    goto :goto_0

    .line 79
    :cond_1
    invoke-virtual {p0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-static {p0, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    goto :goto_0

    .line 92
    :cond_2
    const/4 p0, 0x1

    .line 93
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(Lpfx;)V
    .locals 9

    .line 1
    iget-object v0, p1, Lpfx;->b:Lpgc;

    .line 2
    .line 3
    invoke-static {v0}, Lpgc;->c(Lpgc;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x2

    .line 8
    const/4 v3, 0x1

    .line 9
    const/4 v4, 0x0

    .line 10
    if-nez v1, :cond_5

    .line 11
    .line 12
    iget-object v1, v0, Lpgc;->i:Lpgb;

    .line 13
    .line 14
    sget-object v5, Lpgb;->c:Lpgb;

    .line 15
    .line 16
    if-eq v1, v5, :cond_5

    .line 17
    .line 18
    invoke-static {v0}, Lpgc;->d(Lpgc;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    sget-object v0, Lpgb;->f:Lpgb;

    .line 25
    .line 26
    if-ne v1, v0, :cond_a

    .line 27
    .line 28
    :cond_0
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    const/4 v1, 0x0

    .line 37
    if-nez v0, :cond_2

    .line 38
    .line 39
    invoke-virtual {p1}, Lpfx;->m()Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-nez v0, :cond_2

    .line 44
    .line 45
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    instance-of v0, v0, Landroid/text/Spanned;

    .line 50
    .line 51
    if-eqz v0, :cond_2

    .line 52
    .line 53
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Landroid/text/Spanned;

    .line 58
    .line 59
    invoke-virtual {p1}, Lpfx;->e()I

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    invoke-virtual {p1}, Lpfx;->d()I

    .line 64
    .line 65
    .line 66
    move-result v6

    .line 67
    const-class v7, Landroid/text/style/SuggestionSpan;

    .line 68
    .line 69
    invoke-interface {v0, v5, v6, v7}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, [Landroid/text/style/SuggestionSpan;

    .line 74
    .line 75
    array-length v5, v0

    .line 76
    move v6, v4

    .line 77
    :goto_0
    if-ge v6, v5, :cond_2

    .line 78
    .line 79
    aget-object v7, v0, v6

    .line 80
    .line 81
    invoke-virtual {v7}, Landroid/text/style/SuggestionSpan;->getFlags()I

    .line 82
    .line 83
    .line 84
    move-result v8

    .line 85
    and-int/lit8 v8, v8, 0xa

    .line 86
    .line 87
    if-lez v8, :cond_1

    .line 88
    .line 89
    move-object v1, v7

    .line 90
    goto :goto_1

    .line 91
    :cond_1
    add-int/lit8 v6, v6, 0x1

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_2
    :goto_1
    if-eqz v1, :cond_4

    .line 95
    .line 96
    iput-boolean v3, p0, Ldky;->c:Z

    .line 97
    .line 98
    invoke-virtual {v1}, Landroid/text/style/SuggestionSpan;->getFlags()I

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    and-int/2addr v0, v2

    .line 103
    if-nez v0, :cond_3

    .line 104
    .line 105
    move v3, v4

    .line 106
    :cond_3
    iput-boolean v3, p0, Ldky;->d:Z

    .line 107
    .line 108
    goto :goto_5

    .line 109
    :cond_4
    iput-boolean v4, p0, Ldky;->c:Z

    .line 110
    .line 111
    iput-boolean v4, p0, Ldky;->a:Z

    .line 112
    .line 113
    goto :goto_5

    .line 114
    :cond_5
    iget-boolean v0, p0, Ldky;->c:Z

    .line 115
    .line 116
    if-eqz v0, :cond_a

    .line 117
    .line 118
    iget-boolean v0, p0, Ldky;->b:Z

    .line 119
    .line 120
    if-eqz v0, :cond_6

    .line 121
    .line 122
    iget-object v0, p0, Ldky;->i:Ljava/lang/String;

    .line 123
    .line 124
    if-eqz v0, :cond_a

    .line 125
    .line 126
    iget v1, p0, Ldky;->k:I

    .line 127
    .line 128
    invoke-static {p1, v0, v1}, Ldky;->f(Lpfx;Ljava/lang/String;I)Z

    .line 129
    .line 130
    .line 131
    move-result v0

    .line 132
    if-nez v0, :cond_a

    .line 133
    .line 134
    goto :goto_2

    .line 135
    :cond_6
    iget-object v0, p0, Ldky;->h:Ljava/lang/String;

    .line 136
    .line 137
    if-eqz v0, :cond_a

    .line 138
    .line 139
    iget v1, p0, Ldky;->j:I

    .line 140
    .line 141
    invoke-static {p1, v0, v1}, Ldky;->f(Lpfx;Ljava/lang/String;I)Z

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    if-nez v0, :cond_a

    .line 146
    .line 147
    :goto_2
    iget-object v0, p0, Ldky;->f:Lqhw;

    .line 148
    .line 149
    if-eqz v0, :cond_9

    .line 150
    .line 151
    iget-boolean v1, p0, Ldky;->a:Z

    .line 152
    .line 153
    if-eqz v1, :cond_7

    .line 154
    .line 155
    sget-object v1, Lrhz;->h:Lrhz;

    .line 156
    .line 157
    goto :goto_3

    .line 158
    :cond_7
    sget-object v1, Lrhz;->i:Lrhz;

    .line 159
    .line 160
    :goto_3
    iget-boolean v5, p0, Ldky;->d:Z

    .line 161
    .line 162
    if-eqz v5, :cond_8

    .line 163
    .line 164
    sget-object v5, Lxvn;->b:Lxvn;

    .line 165
    .line 166
    goto :goto_4

    .line 167
    :cond_8
    sget-object v5, Lxvn;->c:Lxvn;

    .line 168
    .line 169
    :goto_4
    iget-object v6, p0, Ldky;->e:Ljava/lang/String;

    .line 170
    .line 171
    new-array v2, v2, [Ljava/lang/Object;

    .line 172
    .line 173
    aput-object v5, v2, v4

    .line 174
    .line 175
    aput-object v6, v2, v3

    .line 176
    .line 177
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    :cond_9
    iput-boolean v4, p0, Ldky;->c:Z

    .line 181
    .line 182
    iput-boolean v4, p0, Ldky;->a:Z

    .line 183
    .line 184
    :cond_a
    :goto_5
    iget-boolean v0, p0, Ldky;->b:Z

    .line 185
    .line 186
    if-eqz v0, :cond_b

    .line 187
    .line 188
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    iput-object v0, p0, Ldky;->i:Ljava/lang/String;

    .line 197
    .line 198
    invoke-virtual {p1}, Lpfx;->c()I

    .line 199
    .line 200
    .line 201
    move-result p1

    .line 202
    iput p1, p0, Ldky;->k:I

    .line 203
    .line 204
    goto :goto_6

    .line 205
    :cond_b
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    iput-object v0, p0, Ldky;->h:Ljava/lang/String;

    .line 214
    .line 215
    invoke-virtual {p1}, Lpfx;->c()I

    .line 216
    .line 217
    .line 218
    move-result p1

    .line 219
    iput p1, p0, Ldky;->j:I

    .line 220
    .line 221
    :goto_6
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Ldky;->l:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ldky;->d()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Ldky;->n:Lpmi;

    .line 9
    .line 10
    sget-object v1, Lnqi;->b:Lnqi;

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Ldky;->o:Lric;

    .line 16
    .line 17
    const-class v2, Lrie;

    .line 18
    .line 19
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-virtual {v3, v0, v2, v1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Ldky;->m:Lpgl;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 29
    .line 30
    .line 31
    const/4 v0, 0x1

    .line 32
    iput-boolean v0, p0, Ldky;->l:Z

    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Ldky;->l:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Ldky;->l:Z

    .line 7
    .line 8
    iget-object v0, p0, Ldky;->n:Lpmi;

    .line 9
    .line 10
    invoke-virtual {v0}, Lpmi;->g()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Ldky;->o:Lric;

    .line 14
    .line 15
    const-class v1, Lrie;

    .line 16
    .line 17
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-virtual {v2, v0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Ldky;->m:Lpgl;

    .line 25
    .line 26
    invoke-virtual {p0}, Lpgl;->j()V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Ldky;->b:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Ldky;->a:Z

    .line 5
    .line 6
    iput-boolean v0, p0, Ldky;->c:Z

    .line 7
    .line 8
    iput-boolean v0, p0, Ldky;->d:Z

    .line 9
    .line 10
    const-string v1, ""

    .line 11
    .line 12
    iput-object v1, p0, Ldky;->h:Ljava/lang/String;

    .line 13
    .line 14
    iput-object v1, p0, Ldky;->i:Ljava/lang/String;

    .line 15
    .line 16
    iput v0, p0, Ldky;->j:I

    .line 17
    .line 18
    iput v0, p0, Ldky;->k:I

    .line 19
    .line 20
    const-string v0, "zz"

    .line 21
    .line 22
    iput-object v0, p0, Ldky;->e:Ljava/lang/String;

    .line 23
    .line 24
    iget-object p0, p0, Ldky;->g:Lgna;

    .line 25
    .line 26
    iget-object v0, p0, Lgna;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v0, Landroid/util/LruCache;

    .line 29
    .line 30
    invoke-virtual {v0}, Landroid/util/LruCache;->evictAll()V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lgna;->b:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Landroid/util/LruCache;

    .line 36
    .line 37
    invoke-virtual {p0}, Landroid/util/LruCache;->evictAll()V

    .line 38
    .line 39
    .line 40
    return-void
.end method
