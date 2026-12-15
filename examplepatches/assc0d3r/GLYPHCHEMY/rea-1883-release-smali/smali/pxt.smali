.class public Lpxt;
.super Lojv;
.source "PG"

# interfaces
.implements Lpxr;


# static fields
.field static final a:Lomh;

.field static final b:Lomh;

.field private static final c:Lxhg;


# instance fields
.field private final d:Lqhw;

.field private final e:Landroid/util/SparseArray;

.field private f:J

.field private g:J

.field private h:J

.field private i:I

.field private j:Lqic;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keythrottler/KeyThrottlerModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpxt;->c:Lxhg;

    .line 8
    .line 9
    const-string v0, "globe_key_ignore_time_interval_for_cjk"

    .line 10
    .line 11
    const-wide/16 v1, 0x0

    .line 12
    .line 13
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lpxt;->a:Lomh;

    .line 18
    .line 19
    const-string v0, "emoji_key_ignore_time_interval_for_cjk"

    .line 20
    .line 21
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lpxt;->b:Lomh;

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lpxt;->e:Landroid/util/SparseArray;

    .line 10
    .line 11
    iput-object p1, p0, Lpxt;->d:Lqhw;

    .line 12
    .line 13
    return-void
.end method

.method private final e(I)J
    .locals 0

    .line 1
    iget-object p0, p0, Lpxt;->e:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lomh;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Ljava/lang/Long;

    .line 16
    .line 17
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 18
    .line 19
    .line 20
    move-result-wide p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const-wide/16 p0, 0x0

    .line 23
    .line 24
    :goto_0
    return-wide p0
.end method

.method private final t(Lojj;)V
    .locals 4

    .line 1
    iget-wide v0, p1, Lojj;->i:J

    .line 2
    .line 3
    iget-wide v2, p0, Lpxt;->h:J

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-gez v0, :cond_0

    .line 9
    .line 10
    iget-boolean p1, p1, Lojj;->f:Z

    .line 11
    .line 12
    if-eqz p1, :cond_2

    .line 13
    .line 14
    iget p1, p0, Lpxt;->i:I

    .line 15
    .line 16
    add-int/2addr p1, v1

    .line 17
    iput p1, p0, Lpxt;->i:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object p1, p0, Lpxt;->j:Lqic;

    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    iget-object v2, p0, Lpxt;->d:Lqhw;

    .line 26
    .line 27
    iget v3, p0, Lpxt;->i:I

    .line 28
    .line 29
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    new-array v1, v1, [Ljava/lang/Object;

    .line 34
    .line 35
    aput-object v3, v1, v0

    .line 36
    .line 37
    invoke-interface {v2, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    const/4 p1, 0x0

    .line 41
    iput-object p1, p0, Lpxt;->j:Lqic;

    .line 42
    .line 43
    iput v0, p0, Lpxt;->i:I

    .line 44
    .line 45
    const-wide/16 v0, 0x0

    .line 46
    .line 47
    iput-wide v0, p0, Lpxt;->h:J

    .line 48
    .line 49
    :cond_2
    :goto_0
    return-void
.end method

.method private final u()V
    .locals 3

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    iput-wide v0, p0, Lpxt;->f:J

    .line 4
    .line 5
    iput-wide v0, p0, Lpxt;->g:J

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    iput v2, p0, Lpxt;->i:I

    .line 9
    .line 10
    iput-wide v0, p0, Lpxt;->h:J

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lpxt;->j:Lqic;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lpxt;->u()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "KeyThrottlerModule"

    .line 2
    .line 3
    return-object p0
.end method

.method public final if()V
    .locals 3

    .line 1
    sget-object v0, Lpxt;->a:Lomh;

    .line 2
    .line 3
    iget-object v1, p0, Lpxt;->e:Landroid/util/SparseArray;

    .line 4
    .line 5
    const/16 v2, -0x271b

    .line 6
    .line 7
    invoke-virtual {v1, v2, v0}, Landroid/util/SparseArray;->append(ILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    const/16 v0, -0x274a

    .line 11
    .line 12
    sget-object v2, Lpxt;->b:Lomh;

    .line 13
    .line 14
    invoke-virtual {v1, v0, v2}, Landroid/util/SparseArray;->append(ILjava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    invoke-direct {p0}, Lpxt;->u()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 11

    .line 1
    iget v0, p1, Lojj;->e:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_e

    .line 5
    .line 6
    iget v0, p1, Lojj;->w:I

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    if-ne v0, v2, :cond_e

    .line 13
    .line 14
    :cond_0
    iget-object v0, p1, Lojj;->b:[Lqey;

    .line 15
    .line 16
    if-eqz v0, :cond_e

    .line 17
    .line 18
    iget-wide v2, p1, Lojj;->i:J

    .line 19
    .line 20
    const-wide/16 v4, 0x0

    .line 21
    .line 22
    cmp-long v6, v2, v4

    .line 23
    .line 24
    if-lez v6, :cond_e

    .line 25
    .line 26
    iget-boolean v6, p1, Lojj;->f:Z

    .line 27
    .line 28
    if-eqz v6, :cond_c

    .line 29
    .line 30
    aget-object v0, v0, v1

    .line 31
    .line 32
    iget v0, v0, Lqey;->c:I

    .line 33
    .line 34
    iget-wide v6, p0, Lpxt;->f:J

    .line 35
    .line 36
    cmp-long v8, v6, v4

    .line 37
    .line 38
    const/16 v9, -0x271b

    .line 39
    .line 40
    const/16 v10, -0x274a

    .line 41
    .line 42
    if-gtz v8, :cond_2

    .line 43
    .line 44
    iget-wide v6, p0, Lpxt;->g:J

    .line 45
    .line 46
    cmp-long v8, v6, v4

    .line 47
    .line 48
    if-lez v8, :cond_c

    .line 49
    .line 50
    sub-long/2addr v2, v6

    .line 51
    if-eq v0, v10, :cond_1

    .line 52
    .line 53
    if-ne v0, v9, :cond_c

    .line 54
    .line 55
    iget-object v0, p0, Lpxt;->d:Lqhw;

    .line 56
    .line 57
    sget-object v6, Lpxv;->d:Lpxv;

    .line 58
    .line 59
    invoke-interface {v0, v6, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 60
    .line 61
    .line 62
    goto/16 :goto_3

    .line 63
    .line 64
    :cond_1
    iget-object v0, p0, Lpxt;->d:Lqhw;

    .line 65
    .line 66
    sget-object v6, Lpxv;->b:Lpxv;

    .line 67
    .line 68
    invoke-interface {v0, v6, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 69
    .line 70
    .line 71
    goto/16 :goto_3

    .line 72
    .line 73
    :cond_2
    sub-long/2addr v2, v6

    .line 74
    if-eq v0, v10, :cond_3

    .line 75
    .line 76
    if-ne v0, v9, :cond_4

    .line 77
    .line 78
    iget-object v0, p0, Lpxt;->d:Lqhw;

    .line 79
    .line 80
    sget-object v6, Lpxv;->c:Lpxv;

    .line 81
    .line 82
    invoke-interface {v0, v6, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_3
    iget-object v0, p0, Lpxt;->d:Lqhw;

    .line 87
    .line 88
    sget-object v6, Lpxv;->a:Lpxv;

    .line 89
    .line 90
    invoke-interface {v0, v6, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 91
    .line 92
    .line 93
    :cond_4
    :goto_0
    iget-object v0, p1, Lojj;->b:[Lqey;

    .line 94
    .line 95
    aget-object v0, v0, v1

    .line 96
    .line 97
    iget v0, v0, Lqey;->c:I

    .line 98
    .line 99
    invoke-direct {p0, v0}, Lpxt;->e(I)J

    .line 100
    .line 101
    .line 102
    move-result-wide v6

    .line 103
    cmp-long v0, v2, v6

    .line 104
    .line 105
    if-gez v0, :cond_c

    .line 106
    .line 107
    iput-wide v4, p0, Lpxt;->f:J

    .line 108
    .line 109
    iget-object v0, p1, Lojj;->b:[Lqey;

    .line 110
    .line 111
    aget-object v0, v0, v1

    .line 112
    .line 113
    iget v0, v0, Lqey;->c:I

    .line 114
    .line 115
    const/4 v2, 0x0

    .line 116
    if-eq v0, v10, :cond_6

    .line 117
    .line 118
    if-eq v0, v9, :cond_5

    .line 119
    .line 120
    move-object v3, v2

    .line 121
    goto :goto_1

    .line 122
    :cond_5
    sget-object v3, Lpxs;->a:Lpxs;

    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_6
    sget-object v3, Lpxs;->b:Lpxs;

    .line 126
    .line 127
    :goto_1
    if-eqz v3, :cond_7

    .line 128
    .line 129
    iget-object v6, p0, Lpxt;->d:Lqhw;

    .line 130
    .line 131
    new-array v1, v1, [Ljava/lang/Object;

    .line 132
    .line 133
    invoke-interface {v6, v3, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    :cond_7
    iget-wide v6, p0, Lpxt;->h:J

    .line 137
    .line 138
    cmp-long v1, v6, v4

    .line 139
    .line 140
    if-lez v1, :cond_8

    .line 141
    .line 142
    invoke-direct {p0, p1}, Lpxt;->t(Lojj;)V

    .line 143
    .line 144
    .line 145
    :cond_8
    iget-wide v6, p0, Lpxt;->h:J

    .line 146
    .line 147
    cmp-long v1, v6, v4

    .line 148
    .line 149
    if-gtz v1, :cond_b

    .line 150
    .line 151
    iget-wide v3, p1, Lojj;->i:J

    .line 152
    .line 153
    invoke-direct {p0, v0}, Lpxt;->e(I)J

    .line 154
    .line 155
    .line 156
    move-result-wide v5

    .line 157
    add-long/2addr v3, v5

    .line 158
    iput-wide v3, p0, Lpxt;->h:J

    .line 159
    .line 160
    if-eq v0, v10, :cond_9

    .line 161
    .line 162
    if-ne v0, v9, :cond_a

    .line 163
    .line 164
    sget-object v2, Lpxs;->d:Lpxs;

    .line 165
    .line 166
    goto :goto_2

    .line 167
    :cond_9
    sget-object v2, Lpxs;->c:Lpxs;

    .line 168
    .line 169
    :cond_a
    :goto_2
    iput-object v2, p0, Lpxt;->j:Lqic;

    .line 170
    .line 171
    :cond_b
    sget-object p0, Lpxt;->c:Lxhg;

    .line 172
    .line 173
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    check-cast p0, Lxhd;

    .line 178
    .line 179
    const/16 p1, 0x68

    .line 180
    .line 181
    const-string v1, "KeyThrottlerModule.java"

    .line 182
    .line 183
    const-string v2, "com/google/android/libraries/inputmethod/keythrottler/KeyThrottlerModule"

    .line 184
    .line 185
    const-string v3, "consumeEvent"

    .line 186
    .line 187
    invoke-interface {p0, v2, v3, p1, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    check-cast p0, Lxhd;

    .line 192
    .line 193
    const-string p1, "Ignore key: %s"

    .line 194
    .line 195
    invoke-interface {p0, p1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 196
    .line 197
    .line 198
    const/4 v1, 0x1

    .line 199
    goto :goto_4

    .line 200
    :cond_c
    :goto_3
    invoke-direct {p0, p1}, Lpxt;->t(Lojj;)V

    .line 201
    .line 202
    .line 203
    iget-boolean v0, p1, Lojj;->f:Z

    .line 204
    .line 205
    if-eqz v0, :cond_d

    .line 206
    .line 207
    iput-wide v4, p0, Lpxt;->f:J

    .line 208
    .line 209
    iget-wide v2, p1, Lojj;->i:J

    .line 210
    .line 211
    iput-wide v2, p0, Lpxt;->g:J

    .line 212
    .line 213
    goto :goto_4

    .line 214
    :cond_d
    iget-wide v2, p1, Lojj;->i:J

    .line 215
    .line 216
    iput-wide v2, p0, Lpxt;->f:J

    .line 217
    .line 218
    iput-wide v4, p0, Lpxt;->g:J

    .line 219
    .line 220
    :cond_e
    :goto_4
    return v1
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
