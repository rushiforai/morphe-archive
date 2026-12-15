.class public final Legd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lefx;


# instance fields
.field private volatile A:Luww;

.field private final a:Lehs;

.field private final b:Ljava/lang/Object;

.field private final c:Legb;

.field private final d:Lefz;

.field private final e:Landroid/content/Context;

.field private final f:Lduh;

.field private final g:Ljava/lang/Object;

.field private final h:Ljava/lang/Class;

.field private final i:Lefu;

.field private final j:I

.field private final k:I

.field private final l:Lduk;

.field private final m:Legn;

.field private final n:Ljava/util/List;

.field private final o:Ljava/util/concurrent/Executor;

.field private p:Ldyk;

.field private q:J

.field private r:Landroid/graphics/drawable/Drawable;

.field private s:Landroid/graphics/drawable/Drawable;

.field private t:Landroid/graphics/drawable/Drawable;

.field private u:I

.field private v:I

.field private w:Z

.field private x:Ljava/lang/RuntimeException;

.field private y:I

.field private z:Lvgb;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lduh;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Class;Lefu;IILduk;Legn;Legb;Ljava/util/List;Lefz;Luww;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lehs;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput-object v0, p0, Legd;->a:Lehs;

    iput-object p3, p0, Legd;->b:Ljava/lang/Object;

    iput-object p1, p0, Legd;->e:Landroid/content/Context;

    iput-object p2, p0, Legd;->f:Lduh;

    iput-object p4, p0, Legd;->g:Ljava/lang/Object;

    iput-object p5, p0, Legd;->h:Ljava/lang/Class;

    iput-object p6, p0, Legd;->i:Lefu;

    iput p7, p0, Legd;->j:I

    iput p8, p0, Legd;->k:I

    iput-object p9, p0, Legd;->l:Lduk;

    iput-object p10, p0, Legd;->m:Legn;

    iput-object p11, p0, Legd;->c:Legb;

    iput-object p12, p0, Legd;->n:Ljava/util/List;

    iput-object p13, p0, Legd;->d:Lefz;

    iput-object p14, p0, Legd;->A:Luww;

    move-object/from16 p1, p15

    iput-object p1, p0, Legd;->o:Ljava/util/concurrent/Executor;

    const/4 p1, 0x1

    iput p1, p0, Legd;->y:I

    iget-object p1, p0, Legd;->x:Ljava/lang/RuntimeException;

    if-nez p1, :cond_0

    iget-object p1, p2, Lduh;->h:Llhc;

    const-class p2, Ldtv;

    invoke-virtual {p1, p2}, Llhc;->s(Ljava/lang/Class;)Z

    move-result p1

    if-eqz p1, :cond_0

    new-instance p1, Ljava/lang/RuntimeException;

    const-string p2, "Glide request origin trace"

    .line 2
    invoke-direct {p1, p2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    iput-object p1, p0, Legd;->x:Ljava/lang/RuntimeException;

    :cond_0
    return-void
.end method

.method private static h(IF)I
    .locals 1

    .line 1
    const/high16 v0, -0x80000000

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    int-to-float p0, p0

    .line 6
    mul-float/2addr p1, p0

    .line 7
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    :cond_0
    return v0
.end method

.method private final i()Landroid/graphics/drawable/Drawable;
    .locals 1

    .line 1
    iget-object v0, p0, Legd;->t:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Legd;->i:Lefu;

    .line 6
    .line 7
    iget-object v0, v0, Lefu;->n:Landroid/graphics/drawable/Drawable;

    .line 8
    .line 9
    iput-object v0, p0, Legd;->t:Landroid/graphics/drawable/Drawable;

    .line 10
    .line 11
    :cond_0
    return-object v0
.end method

.method private final o()Landroid/graphics/drawable/Drawable;
    .locals 1

    .line 1
    iget-object v0, p0, Legd;->s:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Legd;->i:Lefu;

    .line 6
    .line 7
    iget-object v0, v0, Lefu;->g:Landroid/graphics/drawable/Drawable;

    .line 8
    .line 9
    iput-object v0, p0, Legd;->s:Landroid/graphics/drawable/Drawable;

    .line 10
    .line 11
    :cond_0
    return-object v0
.end method

.method private final p()V
    .locals 1

    .line 1
    iget-boolean p0, p0, Legd;->w:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "You can\'t start or clear loads in RequestListener or Target callbacks. If you\'re trying to start a fallback request when a load fails, use RequestBuilder#error(RequestBuilder). Otherwise consider posting your into() or clear() calls to the main thread using a Handler instead."

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method private final q()Z
    .locals 1

    .line 1
    iget-object v0, p0, Legd;->d:Lefz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p0}, Lefz;->h(Lefx;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    :goto_0
    return p0
.end method

.method private final r()Z
    .locals 0

    .line 1
    iget-object p0, p0, Legd;->d:Lefz;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lefz;->a()Lefz;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0}, Lefz;->j()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Legd;->a:Lehs;

    .line 2
    .line 3
    invoke-virtual {v0}, Lehs;->a()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Legd;->b:Ljava/lang/Object;

    .line 7
    .line 8
    return-object p0
.end method

.method public final b()V
    .locals 6

    .line 1
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-direct {p0}, Legd;->p()V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Legd;->a:Lehs;

    .line 8
    .line 9
    invoke-virtual {v1}, Lehs;->a()V

    .line 10
    .line 11
    .line 12
    sget-wide v1, Lehf;->a:D

    .line 13
    .line 14
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 15
    .line 16
    .line 17
    move-result-wide v1

    .line 18
    iput-wide v1, p0, Legd;->q:J

    .line 19
    .line 20
    iget-object v1, p0, Legd;->g:Ljava/lang/Object;

    .line 21
    .line 22
    const/4 v2, 0x5

    .line 23
    const/4 v3, 0x3

    .line 24
    if-nez v1, :cond_2

    .line 25
    .line 26
    iget v1, p0, Legd;->j:I

    .line 27
    .line 28
    iget v4, p0, Legd;->k:I

    .line 29
    .line 30
    invoke-static {v1, v4}, Lehk;->k(II)Z

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    if-eqz v5, :cond_0

    .line 35
    .line 36
    iput v1, p0, Legd;->u:I

    .line 37
    .line 38
    iput v4, p0, Legd;->v:I

    .line 39
    .line 40
    :cond_0
    invoke-direct {p0}, Legd;->i()Landroid/graphics/drawable/Drawable;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    if-eqz v1, :cond_1

    .line 45
    .line 46
    move v2, v3

    .line 47
    :cond_1
    new-instance v1, Ldyg;

    .line 48
    .line 49
    const-string v3, "Received null model"

    .line 50
    .line 51
    invoke-direct {v1, v3}, Ldyg;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0, v1, v2}, Legd;->d(Ldyg;I)V

    .line 55
    .line 56
    .line 57
    monitor-exit v0

    .line 58
    goto :goto_2

    .line 59
    :cond_2
    iget v1, p0, Legd;->y:I

    .line 60
    .line 61
    const/4 v4, 0x2

    .line 62
    if-eq v1, v4, :cond_9

    .line 63
    .line 64
    const/4 v5, 0x4

    .line 65
    if-ne v1, v5, :cond_3

    .line 66
    .line 67
    iget-object v1, p0, Legd;->p:Ldyk;

    .line 68
    .line 69
    invoke-virtual {p0, v1, v2}, Legd;->g(Ldyk;I)V

    .line 70
    .line 71
    .line 72
    monitor-exit v0

    .line 73
    goto :goto_2

    .line 74
    :cond_3
    iget-object v1, p0, Legd;->n:Ljava/util/List;

    .line 75
    .line 76
    if-eqz v1, :cond_5

    .line 77
    .line 78
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    if-eqz v2, :cond_5

    .line 87
    .line 88
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    check-cast v2, Legb;

    .line 93
    .line 94
    instance-of v5, v2, Lefw;

    .line 95
    .line 96
    if-nez v5, :cond_4

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_4
    check-cast v2, Lefw;

    .line 100
    .line 101
    const/4 p0, 0x0

    .line 102
    throw p0

    .line 103
    :cond_5
    iput v3, p0, Legd;->y:I

    .line 104
    .line 105
    iget v1, p0, Legd;->j:I

    .line 106
    .line 107
    iget v2, p0, Legd;->k:I

    .line 108
    .line 109
    invoke-static {v1, v2}, Lehk;->k(II)Z

    .line 110
    .line 111
    .line 112
    move-result v5

    .line 113
    if-eqz v5, :cond_6

    .line 114
    .line 115
    invoke-virtual {p0, v1, v2}, Legd;->e(II)V

    .line 116
    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_6
    iget-object v1, p0, Legd;->m:Legn;

    .line 120
    .line 121
    invoke-interface {v1, p0}, Legn;->h(Legd;)V

    .line 122
    .line 123
    .line 124
    :goto_1
    iget v1, p0, Legd;->y:I

    .line 125
    .line 126
    if-eq v1, v4, :cond_7

    .line 127
    .line 128
    if-ne v1, v3, :cond_8

    .line 129
    .line 130
    :cond_7
    invoke-direct {p0}, Legd;->q()Z

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    if-eqz v1, :cond_8

    .line 135
    .line 136
    iget-object v1, p0, Legd;->m:Legn;

    .line 137
    .line 138
    invoke-direct {p0}, Legd;->o()Landroid/graphics/drawable/Drawable;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    invoke-interface {v1, p0}, Legn;->f(Landroid/graphics/drawable/Drawable;)V

    .line 143
    .line 144
    .line 145
    :cond_8
    monitor-exit v0

    .line 146
    :goto_2
    return-void

    .line 147
    :cond_9
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 148
    .line 149
    const-string v1, "Cannot restart a running request"

    .line 150
    .line 151
    invoke-direct {p0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    throw p0

    .line 155
    :goto_3
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 156
    throw p0

    .line 157
    :catchall_0
    move-exception p0

    .line 158
    goto :goto_3
.end method

.method public final c()V
    .locals 6

    .line 1
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-direct {p0}, Legd;->p()V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Legd;->a:Lehs;

    .line 8
    .line 9
    invoke-virtual {v1}, Lehs;->a()V

    .line 10
    .line 11
    .line 12
    iget v2, p0, Legd;->y:I

    .line 13
    .line 14
    const/4 v3, 0x6

    .line 15
    if-ne v2, v3, :cond_0

    .line 16
    .line 17
    monitor-exit v0

    .line 18
    goto :goto_2

    .line 19
    :cond_0
    invoke-direct {p0}, Legd;->p()V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1}, Lehs;->a()V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Legd;->m:Legn;

    .line 26
    .line 27
    invoke-interface {v1, p0}, Legn;->i(Legd;)V

    .line 28
    .line 29
    .line 30
    iget-object v1, p0, Legd;->z:Lvgb;

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    if-eqz v1, :cond_1

    .line 34
    .line 35
    iget-object v4, v1, Lvgb;->c:Ljava/lang/Object;

    .line 36
    .line 37
    monitor-enter v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 38
    :try_start_1
    iget-object v5, v1, Lvgb;->b:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v1, v1, Lvgb;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v1, Legd;

    .line 43
    .line 44
    check-cast v5, Ldyc;

    .line 45
    .line 46
    invoke-virtual {v5, v1}, Ldyc;->h(Legd;)V

    .line 47
    .line 48
    .line 49
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 50
    :try_start_2
    iput-object v2, p0, Legd;->z:Lvgb;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :goto_0
    :try_start_3
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 54
    :try_start_4
    throw p0

    .line 55
    :catchall_0
    move-exception p0

    .line 56
    goto :goto_0

    .line 57
    :cond_1
    :goto_1
    iget-object v1, p0, Legd;->p:Ldyk;

    .line 58
    .line 59
    if-eqz v1, :cond_2

    .line 60
    .line 61
    iput-object v2, p0, Legd;->p:Ldyk;

    .line 62
    .line 63
    move-object v2, v1

    .line 64
    :cond_2
    iget-object v1, p0, Legd;->d:Lefz;

    .line 65
    .line 66
    if-eqz v1, :cond_3

    .line 67
    .line 68
    invoke-interface {v1, p0}, Lefz;->g(Lefx;)Z

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    if-eqz v1, :cond_4

    .line 73
    .line 74
    :cond_3
    iget-object v1, p0, Legd;->m:Legn;

    .line 75
    .line 76
    invoke-direct {p0}, Legd;->o()Landroid/graphics/drawable/Drawable;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    invoke-interface {v1, v4}, Legn;->em(Landroid/graphics/drawable/Drawable;)V

    .line 81
    .line 82
    .line 83
    :cond_4
    iput v3, p0, Legd;->y:I

    .line 84
    .line 85
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 86
    if-eqz v2, :cond_5

    .line 87
    .line 88
    check-cast v2, Ldye;

    .line 89
    .line 90
    invoke-virtual {v2}, Ldye;->f()V

    .line 91
    .line 92
    .line 93
    :cond_5
    :goto_2
    return-void

    .line 94
    :goto_3
    :try_start_5
    monitor-exit v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 95
    throw p0

    .line 96
    :catchall_1
    move-exception p0

    .line 97
    goto :goto_3
.end method

.method public final d(Ldyg;I)V
    .locals 8

    .line 1
    const-string v0, "Load failed for ["

    .line 2
    .line 3
    iget-object v1, p0, Legd;->a:Lehs;

    .line 4
    .line 5
    invoke-virtual {v1}, Lehs;->a()V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Legd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v1

    .line 11
    :try_start_0
    iget-object v2, p0, Legd;->f:Lduh;

    .line 12
    .line 13
    iget v2, v2, Lduh;->d:I

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    if-gt v2, p2, :cond_0

    .line 17
    .line 18
    const-string p2, "Glide"

    .line 19
    .line 20
    iget-object v2, p0, Legd;->g:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    iget v4, p0, Legd;->u:I

    .line 27
    .line 28
    iget v5, p0, Legd;->v:I

    .line 29
    .line 30
    new-instance v6, Ljava/lang/StringBuilder;

    .line 31
    .line 32
    invoke-direct {v6, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    const-string v0, "] with dimensions ["

    .line 39
    .line 40
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    const/16 v0, 0x78

    .line 47
    .line 48
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    const/16 v0, 0x5d

    .line 55
    .line 56
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-static {p2, v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 64
    .line 65
    .line 66
    const-string p2, "Glide"

    .line 67
    .line 68
    invoke-virtual {p1}, Ldyg;->a()Ljava/util/List;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 73
    .line 74
    .line 75
    move-result v2

    .line 76
    move v4, v3

    .line 77
    :goto_0
    if-ge v4, v2, :cond_0

    .line 78
    .line 79
    add-int/lit8 v5, v4, 0x1

    .line 80
    .line 81
    new-instance v6, Ljava/lang/StringBuilder;

    .line 82
    .line 83
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 84
    .line 85
    .line 86
    const-string v7, "Root cause ("

    .line 87
    .line 88
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    const-string v7, " of "

    .line 95
    .line 96
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const/16 v7, 0x29

    .line 103
    .line 104
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v6

    .line 111
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v4

    .line 115
    check-cast v4, Ljava/lang/Throwable;

    .line 116
    .line 117
    invoke-static {p2, v6, v4}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 118
    .line 119
    .line 120
    move v4, v5

    .line 121
    goto :goto_0

    .line 122
    :cond_0
    const/4 p2, 0x0

    .line 123
    iput-object p2, p0, Legd;->z:Lvgb;

    .line 124
    .line 125
    const/4 v0, 0x5

    .line 126
    iput v0, p0, Legd;->y:I

    .line 127
    .line 128
    iget-object v0, p0, Legd;->d:Lefz;

    .line 129
    .line 130
    if-eqz v0, :cond_1

    .line 131
    .line 132
    invoke-interface {v0, p0}, Lefz;->d(Lefx;)V

    .line 133
    .line 134
    .line 135
    :cond_1
    const/4 v0, 0x1

    .line 136
    iput-boolean v0, p0, Legd;->w:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 137
    .line 138
    :try_start_1
    iget-object v0, p0, Legd;->n:Ljava/util/List;

    .line 139
    .line 140
    if-eqz v0, :cond_2

    .line 141
    .line 142
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    move v2, v3

    .line 147
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 148
    .line 149
    .line 150
    move-result v4

    .line 151
    if-eqz v4, :cond_3

    .line 152
    .line 153
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v4

    .line 157
    check-cast v4, Legb;

    .line 158
    .line 159
    iget-object v5, p0, Legd;->m:Legn;

    .line 160
    .line 161
    invoke-direct {p0}, Legd;->r()Z

    .line 162
    .line 163
    .line 164
    move-result v6

    .line 165
    invoke-interface {v4, p1, v5, v6}, Legb;->d(Ldyg;Legn;Z)Z

    .line 166
    .line 167
    .line 168
    move-result v4

    .line 169
    or-int/2addr v2, v4

    .line 170
    goto :goto_1

    .line 171
    :cond_2
    move v2, v3

    .line 172
    :cond_3
    iget-object v0, p0, Legd;->c:Legb;

    .line 173
    .line 174
    if-eqz v0, :cond_4

    .line 175
    .line 176
    iget-object v4, p0, Legd;->m:Legn;

    .line 177
    .line 178
    invoke-direct {p0}, Legd;->r()Z

    .line 179
    .line 180
    .line 181
    move-result v5

    .line 182
    invoke-interface {v0, p1, v4, v5}, Legb;->d(Ldyg;Legn;Z)Z

    .line 183
    .line 184
    .line 185
    :cond_4
    if-nez v2, :cond_a

    .line 186
    .line 187
    invoke-direct {p0}, Legd;->q()Z

    .line 188
    .line 189
    .line 190
    move-result p1

    .line 191
    if-eqz p1, :cond_a

    .line 192
    .line 193
    iget-object p1, p0, Legd;->g:Ljava/lang/Object;

    .line 194
    .line 195
    if-nez p1, :cond_5

    .line 196
    .line 197
    invoke-direct {p0}, Legd;->i()Landroid/graphics/drawable/Drawable;

    .line 198
    .line 199
    .line 200
    move-result-object p2

    .line 201
    :cond_5
    if-nez p2, :cond_8

    .line 202
    .line 203
    iget-object p1, p0, Legd;->r:Landroid/graphics/drawable/Drawable;

    .line 204
    .line 205
    if-nez p1, :cond_7

    .line 206
    .line 207
    iget-object p1, p0, Legd;->i:Lefu;

    .line 208
    .line 209
    iget-object p2, p1, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 210
    .line 211
    iput-object p2, p0, Legd;->r:Landroid/graphics/drawable/Drawable;

    .line 212
    .line 213
    if-nez p2, :cond_7

    .line 214
    .line 215
    iget p2, p1, Lefu;->f:I

    .line 216
    .line 217
    if-lez p2, :cond_7

    .line 218
    .line 219
    iget-object p1, p1, Lefu;->r:Landroid/content/res/Resources$Theme;

    .line 220
    .line 221
    if-nez p1, :cond_6

    .line 222
    .line 223
    iget-object p1, p0, Legd;->e:Landroid/content/Context;

    .line 224
    .line 225
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    :cond_6
    iget-object v0, p0, Legd;->e:Landroid/content/Context;

    .line 230
    .line 231
    invoke-static {v0, v0, p2, p1}, Ledw;->a(Landroid/content/Context;Landroid/content/Context;ILandroid/content/res/Resources$Theme;)Landroid/graphics/drawable/Drawable;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    iput-object p1, p0, Legd;->r:Landroid/graphics/drawable/Drawable;

    .line 236
    .line 237
    :cond_7
    iget-object p2, p0, Legd;->r:Landroid/graphics/drawable/Drawable;

    .line 238
    .line 239
    :cond_8
    if-nez p2, :cond_9

    .line 240
    .line 241
    invoke-direct {p0}, Legd;->o()Landroid/graphics/drawable/Drawable;

    .line 242
    .line 243
    .line 244
    move-result-object p2

    .line 245
    :cond_9
    iget-object p1, p0, Legd;->m:Legn;

    .line 246
    .line 247
    invoke-interface {p1, p2}, Legn;->a(Landroid/graphics/drawable/Drawable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 248
    .line 249
    .line 250
    :cond_a
    :try_start_2
    iput-boolean v3, p0, Legd;->w:Z

    .line 251
    .line 252
    monitor-exit v1

    .line 253
    return-void

    .line 254
    :catchall_0
    move-exception p1

    .line 255
    iput-boolean v3, p0, Legd;->w:Z

    .line 256
    .line 257
    throw p1

    .line 258
    :goto_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 259
    throw p0

    .line 260
    :catchall_1
    move-exception p0

    .line 261
    goto :goto_2
.end method

.method public final e(II)V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Legd;->a:Lehs;

    .line 4
    .line 5
    invoke-virtual {v1}, Lehs;->a()V

    .line 6
    .line 7
    .line 8
    iget-object v1, v0, Legd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v1

    .line 11
    :try_start_0
    iget v2, v0, Legd;->y:I

    .line 12
    .line 13
    const/4 v3, 0x3

    .line 14
    if-eq v2, v3, :cond_0

    .line 15
    .line 16
    monitor-exit v1

    .line 17
    return-void

    .line 18
    :cond_0
    const/4 v2, 0x2

    .line 19
    iput v2, v0, Legd;->y:I

    .line 20
    .line 21
    iget-object v3, v0, Legd;->i:Lefu;

    .line 22
    .line 23
    iget v4, v3, Lefu;->b:F

    .line 24
    .line 25
    move/from16 v5, p1

    .line 26
    .line 27
    invoke-static {v5, v4}, Legd;->h(IF)I

    .line 28
    .line 29
    .line 30
    move-result v5

    .line 31
    iput v5, v0, Legd;->u:I

    .line 32
    .line 33
    move/from16 v5, p2

    .line 34
    .line 35
    invoke-static {v5, v4}, Legd;->h(IF)I

    .line 36
    .line 37
    .line 38
    move-result v4

    .line 39
    iput v4, v0, Legd;->v:I

    .line 40
    .line 41
    iget-object v4, v0, Legd;->A:Luww;

    .line 42
    .line 43
    iget-object v5, v0, Legd;->f:Lduh;

    .line 44
    .line 45
    iget-object v7, v0, Legd;->g:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v8, v3, Lefu;->k:Ldvx;

    .line 48
    .line 49
    iget v9, v0, Legd;->u:I

    .line 50
    .line 51
    iget v10, v0, Legd;->v:I

    .line 52
    .line 53
    iget-object v11, v3, Lefu;->q:Ljava/lang/Class;

    .line 54
    .line 55
    iget-object v12, v0, Legd;->h:Ljava/lang/Class;

    .line 56
    .line 57
    iget-object v15, v0, Legd;->l:Lduk;

    .line 58
    .line 59
    iget-object v6, v3, Lefu;->c:Ldxv;

    .line 60
    .line 61
    iget-object v13, v3, Lefu;->p:Ljava/util/Map;

    .line 62
    .line 63
    iget-boolean v14, v3, Lefu;->l:Z

    .line 64
    .line 65
    iget-boolean v2, v3, Lefu;->u:Z

    .line 66
    .line 67
    move/from16 v16, v14

    .line 68
    .line 69
    iget-object v14, v3, Lefu;->o:Ldwb;

    .line 70
    .line 71
    move-object/from16 p1, v15

    .line 72
    .line 73
    iget-boolean v15, v3, Lefu;->h:Z

    .line 74
    .line 75
    move/from16 p2, v2

    .line 76
    .line 77
    iget-boolean v2, v3, Lefu;->v:Z

    .line 78
    .line 79
    iget-boolean v3, v3, Lefu;->t:Z

    .line 80
    .line 81
    move/from16 v17, v2

    .line 82
    .line 83
    iget-object v2, v0, Legd;->o:Ljava/util/concurrent/Executor;

    .line 84
    .line 85
    move-object/from16 v18, v6

    .line 86
    .line 87
    new-instance v6, Ldyd;

    .line 88
    .line 89
    move/from16 v20, v16

    .line 90
    .line 91
    move-object/from16 v19, v18

    .line 92
    .line 93
    invoke-direct/range {v6 .. v14}, Ldyd;-><init>(Ljava/lang/Object;Ldvx;IILjava/lang/Class;Ljava/lang/Class;Ljava/util/Map;Ldwb;)V

    .line 94
    .line 95
    .line 96
    move-object/from16 v16, v14

    .line 97
    .line 98
    const-class v14, Ldtp;

    .line 99
    .line 100
    move-object/from16 v18, v13

    .line 101
    .line 102
    iget-object v13, v5, Lduh;->h:Llhc;

    .line 103
    .line 104
    invoke-virtual {v13, v14}, Llhc;->s(Ljava/lang/Class;)Z

    .line 105
    .line 106
    .line 107
    move-result v14

    .line 108
    monitor-enter v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 109
    move/from16 v21, v14

    .line 110
    .line 111
    if-nez v15, :cond_1

    .line 112
    .line 113
    move-object/from16 v23, v12

    .line 114
    .line 115
    move-object/from16 v21, v13

    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_1
    :try_start_1
    iget-object v14, v4, Luww;->d:Ljava/lang/Object;

    .line 119
    .line 120
    move-object/from16 v22, v14

    .line 121
    .line 122
    move-object/from16 v14, v22

    .line 123
    .line 124
    check-cast v14, Ldxg;

    .line 125
    .line 126
    invoke-virtual {v14, v6}, Ldxg;->a(Ldyd;)Ldye;

    .line 127
    .line 128
    .line 129
    move-result-object v14

    .line 130
    if-eqz v14, :cond_3

    .line 131
    .line 132
    if-eqz v21, :cond_2

    .line 133
    .line 134
    invoke-virtual {v14}, Ldye;->g()Z

    .line 135
    .line 136
    .line 137
    move-result v21

    .line 138
    if-nez v21, :cond_3

    .line 139
    .line 140
    const/4 v14, 0x0

    .line 141
    goto :goto_0

    .line 142
    :cond_2
    invoke-virtual {v14}, Ldye;->d()V

    .line 143
    .line 144
    .line 145
    :cond_3
    :goto_0
    if-nez v14, :cond_7

    .line 146
    .line 147
    iget-object v14, v4, Luww;->a:Ljava/lang/Object;

    .line 148
    .line 149
    invoke-interface {v14, v6}, Ldzl;->b(Ldvx;)Ldyk;

    .line 150
    .line 151
    .line 152
    move-result-object v14

    .line 153
    if-nez v14, :cond_4

    .line 154
    .line 155
    move-object/from16 v23, v12

    .line 156
    .line 157
    move-object/from16 v21, v13

    .line 158
    .line 159
    const/4 v14, 0x0

    .line 160
    goto :goto_1

    .line 161
    :cond_4
    move-object/from16 v21, v13

    .line 162
    .line 163
    instance-of v13, v14, Ldye;

    .line 164
    .line 165
    if-eqz v13, :cond_5

    .line 166
    .line 167
    check-cast v14, Ldye;

    .line 168
    .line 169
    move-object/from16 v23, v12

    .line 170
    .line 171
    goto :goto_1

    .line 172
    :cond_5
    new-instance v13, Ldye;

    .line 173
    .line 174
    move-object/from16 v23, v12

    .line 175
    .line 176
    const/4 v12, 0x1

    .line 177
    invoke-direct {v13, v14, v12, v6, v4}, Ldye;-><init>(Ldyk;ZLdyd;Luww;)V

    .line 178
    .line 179
    .line 180
    move-object v14, v13

    .line 181
    :goto_1
    if-eqz v14, :cond_6

    .line 182
    .line 183
    invoke-virtual {v14}, Ldye;->d()V

    .line 184
    .line 185
    .line 186
    move-object/from16 v12, v22

    .line 187
    .line 188
    check-cast v12, Ldxg;

    .line 189
    .line 190
    invoke-virtual {v12, v6, v14}, Ldxg;->b(Ldyd;Ldye;)V

    .line 191
    .line 192
    .line 193
    goto :goto_3

    .line 194
    :cond_6
    :goto_2
    const/4 v14, 0x0

    .line 195
    goto :goto_3

    .line 196
    :cond_7
    move-object/from16 v23, v12

    .line 197
    .line 198
    move-object/from16 v21, v13

    .line 199
    .line 200
    :goto_3
    if-nez v14, :cond_9

    .line 201
    .line 202
    iget-object v12, v4, Luww;->b:Ljava/lang/Object;

    .line 203
    .line 204
    move-object v13, v12

    .line 205
    check-cast v13, Ljcv;

    .line 206
    .line 207
    invoke-virtual {v13, v3}, Ljcv;->f(Z)Ljava/util/Map;

    .line 208
    .line 209
    .line 210
    move-result-object v13

    .line 211
    invoke-interface {v13, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v13

    .line 215
    check-cast v13, Ldyc;

    .line 216
    .line 217
    if-eqz v13, :cond_8

    .line 218
    .line 219
    invoke-virtual {v13, v0, v2}, Ldyc;->g(Legd;Ljava/util/concurrent/Executor;)V

    .line 220
    .line 221
    .line 222
    new-instance v2, Lvgb;

    .line 223
    .line 224
    invoke-direct {v2, v4, v0, v13}, Lvgb;-><init>(Luww;Legd;Ldyc;)V

    .line 225
    .line 226
    .line 227
    goto/16 :goto_4

    .line 228
    .line 229
    :cond_8
    iget-object v13, v4, Luww;->c:Ljava/lang/Object;

    .line 230
    .line 231
    check-cast v13, Ldxy;

    .line 232
    .line 233
    iget-object v13, v13, Ldxy;->d:Ljava/lang/Object;

    .line 234
    .line 235
    invoke-interface {v13}, Lbmv;->a()Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v13

    .line 239
    check-cast v13, Ldyc;

    .line 240
    .line 241
    move/from16 v14, v17

    .line 242
    .line 243
    invoke-virtual {v13, v6, v15, v14, v3}, Ldyc;->i(Ldyd;ZZZ)V

    .line 244
    .line 245
    .line 246
    iget-object v14, v4, Luww;->f:Ljava/lang/Object;

    .line 247
    .line 248
    move-object v15, v14

    .line 249
    check-cast v15, Ldxw;

    .line 250
    .line 251
    iget-object v15, v15, Ldxw;->a:Lbmv;

    .line 252
    .line 253
    invoke-interface {v15}, Lbmv;->a()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v15

    .line 257
    check-cast v15, Ldxo;

    .line 258
    .line 259
    move-object/from16 v17, v12

    .line 260
    .line 261
    move-object v12, v14

    .line 262
    check-cast v12, Ldxw;

    .line 263
    .line 264
    iget v12, v12, Ldxw;->b:I

    .line 265
    .line 266
    move-object/from16 v22, v14

    .line 267
    .line 268
    add-int/lit8 v14, v12, 0x1

    .line 269
    .line 270
    move-object/from16 v0, v22

    .line 271
    .line 272
    check-cast v0, Ldxw;

    .line 273
    .line 274
    iput v14, v0, Ldxw;->b:I

    .line 275
    .line 276
    iget-object v0, v15, Ldxo;->b:Ldxm;

    .line 277
    .line 278
    iget-object v14, v15, Ldxo;->s:Lliv;

    .line 279
    .line 280
    iput-object v5, v0, Ldxm;->c:Lduh;

    .line 281
    .line 282
    iput-object v7, v0, Ldxm;->d:Ljava/lang/Object;

    .line 283
    .line 284
    iput-object v8, v0, Ldxm;->e:Ldvx;

    .line 285
    .line 286
    iput v9, v0, Ldxm;->f:I

    .line 287
    .line 288
    iput v10, v0, Ldxm;->g:I

    .line 289
    .line 290
    iput-object v11, v0, Ldxm;->h:Ljava/lang/Class;

    .line 291
    .line 292
    move-object/from16 v7, v23

    .line 293
    .line 294
    iput-object v7, v0, Ldxm;->i:Ljava/lang/Class;

    .line 295
    .line 296
    move-object/from16 v7, v18

    .line 297
    .line 298
    iput-object v7, v0, Ldxm;->j:Ljava/util/Map;

    .line 299
    .line 300
    move-object/from16 v7, v16

    .line 301
    .line 302
    iput-object v7, v0, Ldxm;->k:Ldwb;

    .line 303
    .line 304
    move-object/from16 v11, v19

    .line 305
    .line 306
    iput-object v11, v0, Ldxm;->l:Ldxv;

    .line 307
    .line 308
    iput-object v14, v0, Ldxm;->r:Lliv;

    .line 309
    .line 310
    move/from16 v14, v20

    .line 311
    .line 312
    iput-boolean v14, v0, Ldxm;->m:Z

    .line 313
    .line 314
    move/from16 v14, p2

    .line 315
    .line 316
    iput-boolean v14, v0, Ldxm;->n:Z

    .line 317
    .line 318
    move-object/from16 v14, p1

    .line 319
    .line 320
    iput-object v14, v0, Ldxm;->o:Lduk;

    .line 321
    .line 322
    iput-object v5, v15, Ldxo;->d:Lduh;

    .line 323
    .line 324
    iput-object v8, v15, Ldxo;->e:Ldvx;

    .line 325
    .line 326
    iput v9, v15, Ldxo;->f:I

    .line 327
    .line 328
    iput v10, v15, Ldxo;->g:I

    .line 329
    .line 330
    iput-object v7, v15, Ldxo;->h:Ldwb;

    .line 331
    .line 332
    iput-object v11, v15, Ldxo;->i:Ldxv;

    .line 333
    .line 334
    iput-boolean v3, v15, Ldxo;->j:Z

    .line 335
    .line 336
    iput-object v13, v15, Ldxo;->r:Ldyc;

    .line 337
    .line 338
    iput-object v14, v15, Ldxo;->k:Lduk;

    .line 339
    .line 340
    iput v12, v15, Ldxo;->l:I

    .line 341
    .line 342
    move-object/from16 v0, v21

    .line 343
    .line 344
    iput-object v0, v15, Ldxo;->t:Llhc;

    .line 345
    .line 346
    sget-object v0, Ldxo;->a:Ldwa;

    .line 347
    .line 348
    invoke-virtual {v7, v0}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Ljava/util/function/Supplier;

    .line 353
    .line 354
    .line 355
    move-result-object v0

    .line 356
    iput-object v0, v15, Ldxo;->m:Ljava/util/function/Supplier;

    .line 357
    .line 358
    const/4 v12, 0x1

    .line 359
    iput v12, v15, Ldxo;->q:I

    .line 360
    .line 361
    iget-boolean v0, v13, Ldyc;->e:Z

    .line 362
    .line 363
    move-object/from16 v12, v17

    .line 364
    .line 365
    check-cast v12, Ljcv;

    .line 366
    .line 367
    invoke-virtual {v12, v0}, Ljcv;->f(Z)Ljava/util/Map;

    .line 368
    .line 369
    .line 370
    move-result-object v0

    .line 371
    invoke-interface {v0, v6, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    move-object/from16 v0, p0

    .line 375
    .line 376
    invoke-virtual {v13, v0, v2}, Ldyc;->g(Legd;Ljava/util/concurrent/Executor;)V

    .line 377
    .line 378
    .line 379
    invoke-virtual {v13, v15}, Ldyc;->f(Ldxo;)V

    .line 380
    .line 381
    .line 382
    new-instance v2, Lvgb;

    .line 383
    .line 384
    invoke-direct {v2, v4, v0, v13}, Lvgb;-><init>(Luww;Legd;Ldyc;)V

    .line 385
    .line 386
    .line 387
    :goto_4
    monitor-exit v4

    .line 388
    goto :goto_5

    .line 389
    :cond_9
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 390
    const/4 v2, 0x5

    .line 391
    :try_start_2
    invoke-virtual {v0, v14, v2}, Legd;->g(Ldyk;I)V

    .line 392
    .line 393
    .line 394
    const/4 v2, 0x0

    .line 395
    :goto_5
    iput-object v2, v0, Legd;->z:Lvgb;

    .line 396
    .line 397
    iget v2, v0, Legd;->y:I

    .line 398
    .line 399
    const/4 v3, 0x2

    .line 400
    if-eq v2, v3, :cond_a

    .line 401
    .line 402
    const/4 v2, 0x0

    .line 403
    iput-object v2, v0, Legd;->z:Lvgb;

    .line 404
    .line 405
    :cond_a
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 406
    return-void

    .line 407
    :goto_6
    :try_start_3
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 408
    :try_start_4
    throw v0

    .line 409
    :catchall_0
    move-exception v0

    .line 410
    goto :goto_6

    .line 411
    :goto_7
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 412
    throw v0

    .line 413
    :catchall_1
    move-exception v0

    .line 414
    goto :goto_7
.end method

.method public final f()V
    .locals 2

    .line 1
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Legd;->n()Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Legd;->c()V

    .line 11
    .line 12
    .line 13
    :cond_0
    monitor-exit v0

    .line 14
    return-void

    .line 15
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    throw p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    goto :goto_0
.end method

.method public final g(Ldyk;I)V
    .locals 11

    .line 1
    const-string v0, "Expected to receive an object of "

    .line 2
    .line 3
    const-string v1, "Expected to receive a Resource<R> with an object of "

    .line 4
    .line 5
    iget-object v2, p0, Legd;->a:Lehs;

    .line 6
    .line 7
    invoke-virtual {v2}, Lehs;->a()V

    .line 8
    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    :try_start_0
    iget-object v3, p0, Legd;->b:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 14
    :try_start_1
    iput-object v2, p0, Legd;->z:Lvgb;

    .line 15
    .line 16
    const/4 v4, 0x5

    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    new-instance p1, Ldyg;

    .line 20
    .line 21
    iget-object p2, p0, Legd;->h:Ljava/lang/Class;

    .line 22
    .line 23
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    new-instance v0, Ljava/lang/StringBuilder;

    .line 28
    .line 29
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    const-string p2, " inside, but instead got null."

    .line 36
    .line 37
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    invoke-direct {p1, p2}, Ldyg;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0, p1, v4}, Legd;->d(Ldyg;I)V

    .line 48
    .line 49
    .line 50
    monitor-exit v3

    .line 51
    return-void

    .line 52
    :cond_0
    invoke-interface {p1}, Ldyk;->c()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v6

    .line 56
    if-eqz v6, :cond_9

    .line 57
    .line 58
    iget-object v1, p0, Legd;->h:Ljava/lang/Class;

    .line 59
    .line 60
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 61
    .line 62
    .line 63
    move-result-object v5

    .line 64
    invoke-virtual {v1, v5}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_9

    .line 69
    .line 70
    iget-object v0, p0, Legd;->d:Lefz;

    .line 71
    .line 72
    const/4 v1, 0x4

    .line 73
    if-eqz v0, :cond_1

    .line 74
    .line 75
    invoke-interface {v0, p0}, Lefz;->i(Lefx;)Z

    .line 76
    .line 77
    .line 78
    move-result v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 79
    if-nez v4, :cond_1

    .line 80
    .line 81
    :try_start_2
    iput-object v2, p0, Legd;->p:Ldyk;

    .line 82
    .line 83
    iput v1, p0, Legd;->y:I

    .line 84
    .line 85
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 86
    goto/16 :goto_3

    .line 87
    .line 88
    :cond_1
    :try_start_3
    invoke-direct {p0}, Legd;->r()Z

    .line 89
    .line 90
    .line 91
    move-result v10

    .line 92
    iput v1, p0, Legd;->y:I

    .line 93
    .line 94
    iput-object p1, p0, Legd;->p:Ldyk;

    .line 95
    .line 96
    iget-object p1, p0, Legd;->f:Lduh;

    .line 97
    .line 98
    iget p1, p1, Lduh;->d:I

    .line 99
    .line 100
    const/4 v1, 0x3

    .line 101
    if-gt p1, v1, :cond_2

    .line 102
    .line 103
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    invoke-virtual {p1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    invoke-static {p2}, Lfhf;->W(I)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    iget-object p1, p0, Legd;->g:Ljava/lang/Object;

    .line 114
    .line 115
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    sget-wide v4, Lehf;->a:D

    .line 119
    .line 120
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 121
    .line 122
    .line 123
    sget-wide v4, Lehf;->a:D

    .line 124
    .line 125
    :cond_2
    if-eqz v0, :cond_3

    .line 126
    .line 127
    invoke-interface {v0, p0}, Lefz;->e(Lefx;)V

    .line 128
    .line 129
    .line 130
    :cond_3
    const/4 p1, 0x1

    .line 131
    iput-boolean p1, p0, Legd;->w:Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 132
    .line 133
    const/4 p1, 0x0

    .line 134
    :try_start_4
    iget-object v0, p0, Legd;->n:Ljava/util/List;

    .line 135
    .line 136
    if-eqz v0, :cond_5

    .line 137
    .line 138
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    move v1, p1

    .line 143
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result v4

    .line 147
    if-eqz v4, :cond_6

    .line 148
    .line 149
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    move-object v5, v4

    .line 154
    check-cast v5, Legb;

    .line 155
    .line 156
    iget-object v7, p0, Legd;->g:Ljava/lang/Object;

    .line 157
    .line 158
    iget-object v8, p0, Legd;->m:Legn;

    .line 159
    .line 160
    move v9, p2

    .line 161
    invoke-interface/range {v5 .. v10}, Legb;->c(Ljava/lang/Object;Ljava/lang/Object;Legn;IZ)Z

    .line 162
    .line 163
    .line 164
    move-result p2

    .line 165
    or-int/2addr v1, p2

    .line 166
    instance-of p2, v5, Lefw;

    .line 167
    .line 168
    if-eqz p2, :cond_4

    .line 169
    .line 170
    check-cast v5, Lefw;

    .line 171
    .line 172
    invoke-virtual {v5}, Lefw;->a()Z

    .line 173
    .line 174
    .line 175
    move-result p2

    .line 176
    or-int/2addr v1, p2

    .line 177
    :cond_4
    move p2, v9

    .line 178
    goto :goto_0

    .line 179
    :cond_5
    move v1, p1

    .line 180
    :cond_6
    move v9, p2

    .line 181
    iget-object v5, p0, Legd;->c:Legb;

    .line 182
    .line 183
    if-eqz v5, :cond_7

    .line 184
    .line 185
    iget-object v7, p0, Legd;->g:Ljava/lang/Object;

    .line 186
    .line 187
    iget-object v8, p0, Legd;->m:Legn;

    .line 188
    .line 189
    invoke-interface/range {v5 .. v10}, Legb;->c(Ljava/lang/Object;Ljava/lang/Object;Legn;IZ)Z

    .line 190
    .line 191
    .line 192
    :cond_7
    if-nez v1, :cond_8

    .line 193
    .line 194
    sget-object p2, Legr;->a:Legr;

    .line 195
    .line 196
    iget-object v0, p0, Legd;->m:Legn;

    .line 197
    .line 198
    invoke-interface {v0, v6, p2}, Legn;->eq(Ljava/lang/Object;Legr;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 199
    .line 200
    .line 201
    :cond_8
    :try_start_5
    iput-boolean p1, p0, Legd;->w:Z

    .line 202
    .line 203
    monitor-exit v3

    .line 204
    goto :goto_4

    .line 205
    :catchall_0
    move-exception v0

    .line 206
    move-object p2, v0

    .line 207
    iput-boolean p1, p0, Legd;->w:Z

    .line 208
    .line 209
    throw p2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 210
    :cond_9
    :try_start_6
    iput-object v2, p0, Legd;->p:Ldyk;

    .line 211
    .line 212
    new-instance p2, Ldyg;

    .line 213
    .line 214
    iget-object v1, p0, Legd;->h:Ljava/lang/Class;

    .line 215
    .line 216
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object v1

    .line 220
    if-eqz v6, :cond_a

    .line 221
    .line 222
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 223
    .line 224
    .line 225
    move-result-object v2

    .line 226
    goto :goto_1

    .line 227
    :cond_a
    const-string v2, ""

    .line 228
    .line 229
    :goto_1
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v2

    .line 233
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v5

    .line 237
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object v7

    .line 241
    if-eqz v6, :cond_b

    .line 242
    .line 243
    const-string v6, ""

    .line 244
    .line 245
    goto :goto_2

    .line 246
    :cond_b
    const-string v6, " To indicate failure return a null Resource object, rather than a Resource object containing null data."

    .line 247
    .line 248
    :goto_2
    new-instance v8, Ljava/lang/StringBuilder;

    .line 249
    .line 250
    invoke-direct {v8, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v8, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 254
    .line 255
    .line 256
    const-string v0, " but instead got "

    .line 257
    .line 258
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 259
    .line 260
    .line 261
    invoke-virtual {v8, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 262
    .line 263
    .line 264
    const/16 v0, 0x7b

    .line 265
    .line 266
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 267
    .line 268
    .line 269
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 270
    .line 271
    .line 272
    const-string v0, "} inside Resource{"

    .line 273
    .line 274
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 275
    .line 276
    .line 277
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 278
    .line 279
    .line 280
    const-string v0, "}."

    .line 281
    .line 282
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 283
    .line 284
    .line 285
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 286
    .line 287
    .line 288
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    invoke-direct {p2, v0}, Ldyg;-><init>(Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {p0, p2, v4}, Legd;->d(Ldyg;I)V

    .line 296
    .line 297
    .line 298
    monitor-exit v3
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 299
    :goto_3
    check-cast p1, Ldye;

    .line 300
    .line 301
    invoke-virtual {p1}, Ldye;->f()V

    .line 302
    .line 303
    .line 304
    :goto_4
    return-void

    .line 305
    :catchall_1
    move-exception v0

    .line 306
    move-object p0, v0

    .line 307
    move-object p1, v2

    .line 308
    :goto_5
    :try_start_7
    monitor-exit v3
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 309
    :try_start_8
    throw p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 310
    :catchall_2
    move-exception v0

    .line 311
    move-object p0, v0

    .line 312
    move-object v2, p1

    .line 313
    goto :goto_6

    .line 314
    :catchall_3
    move-exception v0

    .line 315
    move-object p0, v0

    .line 316
    goto :goto_5

    .line 317
    :catchall_4
    move-exception v0

    .line 318
    move-object p0, v0

    .line 319
    :goto_6
    if-eqz v2, :cond_c

    .line 320
    .line 321
    check-cast v2, Ldye;

    .line 322
    .line 323
    invoke-virtual {v2}, Ldye;->f()V

    .line 324
    .line 325
    .line 326
    :cond_c
    throw p0
.end method

.method public final j()Z
    .locals 2

    .line 1
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget p0, p0, Legd;->y:I

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    if-ne p0, v1, :cond_0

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
    monitor-exit v0

    .line 13
    return p0

    .line 14
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    throw p0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    goto :goto_1
.end method

.method public final k()Z
    .locals 2

    .line 1
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget p0, p0, Legd;->y:I

    .line 5
    .line 6
    const/4 v1, 0x6

    .line 7
    if-ne p0, v1, :cond_0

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
    monitor-exit v0

    .line 13
    return p0

    .line 14
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    throw p0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    goto :goto_1
.end method

.method public final l()Z
    .locals 2

    .line 1
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget p0, p0, Legd;->y:I

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    if-ne p0, v1, :cond_0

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
    monitor-exit v0

    .line 13
    return p0

    .line 14
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    throw p0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    goto :goto_1
.end method

.method public final m(Lefx;)Z
    .locals 14

    .line 1
    instance-of v0, p1, Legd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v0

    .line 9
    :try_start_0
    iget v2, p0, Legd;->j:I

    .line 10
    .line 11
    iget v3, p0, Legd;->k:I

    .line 12
    .line 13
    iget-object v4, p0, Legd;->g:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v5, p0, Legd;->h:Ljava/lang/Class;

    .line 16
    .line 17
    iget-object v6, p0, Legd;->i:Lefu;

    .line 18
    .line 19
    iget-object v7, p0, Legd;->l:Lduk;

    .line 20
    .line 21
    iget-object p0, p0, Legd;->n:Ljava/util/List;

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move p0, v1

    .line 31
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 32
    check-cast p1, Legd;

    .line 33
    .line 34
    iget-object v8, p1, Legd;->b:Ljava/lang/Object;

    .line 35
    .line 36
    monitor-enter v8

    .line 37
    :try_start_1
    iget v0, p1, Legd;->j:I

    .line 38
    .line 39
    iget v9, p1, Legd;->k:I

    .line 40
    .line 41
    iget-object v10, p1, Legd;->g:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object v11, p1, Legd;->h:Ljava/lang/Class;

    .line 44
    .line 45
    iget-object v12, p1, Legd;->i:Lefu;

    .line 46
    .line 47
    iget-object v13, p1, Legd;->l:Lduk;

    .line 48
    .line 49
    iget-object p1, p1, Legd;->n:Ljava/util/List;

    .line 50
    .line 51
    if-eqz p1, :cond_1

    .line 52
    .line 53
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    move p1, v1

    .line 59
    :goto_1
    monitor-exit v8
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 60
    if-ne v2, v0, :cond_5

    .line 61
    .line 62
    if-ne v3, v9, :cond_5

    .line 63
    .line 64
    sget-object v0, Lehk;->a:[C

    .line 65
    .line 66
    if-nez v4, :cond_2

    .line 67
    .line 68
    if-nez v10, :cond_5

    .line 69
    .line 70
    goto :goto_3

    .line 71
    :cond_2
    instance-of v0, v4, Leat;

    .line 72
    .line 73
    if-eqz v0, :cond_3

    .line 74
    .line 75
    check-cast v4, Leat;

    .line 76
    .line 77
    invoke-interface {v4}, Leat;->a()Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    goto :goto_2

    .line 82
    :cond_3
    invoke-virtual {v4, v10}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    :goto_2
    if-eqz v0, :cond_5

    .line 87
    .line 88
    :goto_3
    invoke-virtual {v5, v11}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-eqz v0, :cond_5

    .line 93
    .line 94
    if-nez v6, :cond_4

    .line 95
    .line 96
    if-nez v12, :cond_5

    .line 97
    .line 98
    goto :goto_4

    .line 99
    :cond_4
    invoke-virtual {v6, v12}, Lefu;->V(Lefu;)Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-eqz v0, :cond_5

    .line 104
    .line 105
    :goto_4
    if-ne v7, v13, :cond_5

    .line 106
    .line 107
    if-ne p0, p1, :cond_5

    .line 108
    .line 109
    const/4 v1, 0x1

    .line 110
    :cond_5
    return v1

    .line 111
    :goto_5
    :try_start_2
    monitor-exit v8
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 112
    throw p0

    .line 113
    :catchall_0
    move-exception p0

    .line 114
    goto :goto_5

    .line 115
    :goto_6
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 116
    throw p0

    .line 117
    :catchall_1
    move-exception p0

    .line 118
    goto :goto_6
.end method

.method public final n()Z
    .locals 3

    .line 1
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget p0, p0, Legd;->y:I

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq p0, v1, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x3

    .line 11
    if-eq p0, v1, :cond_0

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    :cond_0
    monitor-exit v0

    .line 15
    return v2

    .line 16
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    throw p0

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    goto :goto_0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Legd;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Legd;->g:Ljava/lang/Object;

    .line 5
    .line 6
    iget-object v2, p0, Legd;->h:Ljava/lang/Class;

    .line 7
    .line 8
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    invoke-super {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    new-instance v2, Ljava/lang/StringBuilder;

    .line 22
    .line 23
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 27
    .line 28
    .line 29
    const-string p0, "[model="

    .line 30
    .line 31
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    const-string p0, ", transcodeClass="

    .line 38
    .line 39
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    const/16 p0, 0x5d

    .line 46
    .line 47
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    return-object p0

    .line 55
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 56
    throw p0

    .line 57
    :catchall_0
    move-exception p0

    .line 58
    goto :goto_0
.end method
