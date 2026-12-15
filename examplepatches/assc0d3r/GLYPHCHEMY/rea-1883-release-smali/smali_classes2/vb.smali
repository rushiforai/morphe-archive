.class public final Lvb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field private a:Lqa;

.field private b:Lwu;

.field private final c:Lrg;


# direct methods
.method public constructor <init>(Lrg;)V
    .locals 3

    .line 1
    const-string v0, "compat"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lvb;->c:Lrg;

    .line 10
    .line 11
    new-instance v0, Lqa;

    .line 12
    .line 13
    iget-boolean v1, p1, Lrg;->c:Z

    .line 14
    .line 15
    iget-object v2, p1, Lrg;->b:Landroid/util/Range;

    .line 16
    .line 17
    iget-object p1, p1, Lrg;->d:Landroid/util/Rational;

    .line 18
    .line 19
    invoke-direct {v0, v1, v2, p1}, Lqa;-><init>(ZLandroid/util/Range;Landroid/util/Rational;)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lvb;->a:Lqa;

    .line 23
    .line 24
    return-void
.end method

.method private final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Lvb;->a:Lqa;

    .line 2
    .line 3
    iget-boolean v1, v0, Lqa;->a:Z

    .line 4
    .line 5
    iget-object v2, v0, Lqa;->b:Landroid/util/Range;

    .line 6
    .line 7
    iget-object v0, v0, Lqa;->c:Landroid/util/Rational;

    .line 8
    .line 9
    const-string v3, "range"

    .line 10
    .line 11
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const-string v3, "step"

    .line 15
    .line 16
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    new-instance v3, Lqa;

    .line 20
    .line 21
    invoke-direct {v3, v1, v2, v0}, Lqa;-><init>(ZLandroid/util/Range;Landroid/util/Rational;)V

    .line 22
    .line 23
    .line 24
    iput-object v3, p0, Lvb;->a:Lqa;

    .line 25
    .line 26
    return-void
.end method

.method private static final e(Ljava/lang/Exception;)V
    .locals 1

    .line 1
    new-instance v0, Ladby;

    .line 2
    .line 3
    invoke-direct {v0}, Ladby;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Z)V
    .locals 7

    .line 1
    iget-object v0, p0, Lvb;->c:Lrg;

    .line 2
    .line 3
    iget-boolean v1, v0, Lrg;->c:Z

    .line 4
    .line 5
    if-eqz v1, :cond_7

    .line 6
    .line 7
    iget-object v1, v0, Lrg;->b:Landroid/util/Range;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {v1, v2}, Landroid/util/Range;->contains(Ljava/lang/Comparable;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_6

    .line 19
    .line 20
    iget-object v1, p0, Lvb;->b:Lwu;

    .line 21
    .line 22
    if-eqz v1, :cond_3

    .line 23
    .line 24
    invoke-direct {p0}, Lvb;->d()V

    .line 25
    .line 26
    .line 27
    new-instance p0, Ladby;

    .line 28
    .line 29
    invoke-direct {p0}, Ladby;-><init>()V

    .line 30
    .line 31
    .line 32
    new-instance v3, Lrf;

    .line 33
    .line 34
    invoke-direct {v3, p0}, Lrf;-><init>(Ladby;)V

    .line 35
    .line 36
    .line 37
    iget-object v4, v0, Lrg;->e:Ljava/lang/Object;

    .line 38
    .line 39
    monitor-enter v4

    .line 40
    :try_start_0
    iget-object v5, v0, Lrg;->g:Ladby;

    .line 41
    .line 42
    iput-object p0, v0, Lrg;->g:Ladby;

    .line 43
    .line 44
    iget-object v6, v0, Lrg;->f:Labc;

    .line 45
    .line 46
    iput-object v3, v0, Lrg;->f:Labc;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    .line 48
    monitor-exit v4

    .line 49
    if-eqz v6, :cond_0

    .line 50
    .line 51
    iget-object v4, v0, Lrg;->a:Lup;

    .line 52
    .line 53
    invoke-virtual {v4, v6}, Lup;->p(Labc;)V

    .line 54
    .line 55
    .line 56
    :cond_0
    if-eqz v5, :cond_2

    .line 57
    .line 58
    if-eqz p1, :cond_1

    .line 59
    .line 60
    new-instance p1, Lakk;

    .line 61
    .line 62
    const-string v4, "Cancelled by another setExposureCompensationIndex()"

    .line 63
    .line 64
    invoke-direct {p1, v4}, Lakk;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v5, p1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    invoke-static {p0, v5}, Ljz;->G(Ladco;Ladby;)V

    .line 72
    .line 73
    .line 74
    :cond_2
    :goto_0
    sget-object p1, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_EXPOSURE_COMPENSATION:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 75
    .line 76
    new-instance v4, Lactk;

    .line 77
    .line 78
    invoke-direct {v4, p1, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    invoke-static {v4}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    invoke-static {v1, p1}, La;->bE(Lwu;Ljava/util/Map;)Ladco;

    .line 86
    .line 87
    .line 88
    iget-object p1, v0, Lrg;->a:Lup;

    .line 89
    .line 90
    iget-object v1, v0, Lrg;->h:Laalt;

    .line 91
    .line 92
    iget-object v1, v1, Laalt;->e:Ljava/lang/Object;

    .line 93
    .line 94
    invoke-virtual {p1, v3, v1}, Lup;->o(Labc;Ljava/util/concurrent/Executor;)V

    .line 95
    .line 96
    .line 97
    new-instance p1, Lwv;

    .line 98
    .line 99
    const/4 v1, 0x1

    .line 100
    invoke-direct {p1, v0, v3, p0, v1}, Lwv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ladco;I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p0, p1}, Ladef;->z(Lacxs;)V

    .line 104
    .line 105
    .line 106
    goto :goto_1

    .line 107
    :catchall_0
    move-exception p0

    .line 108
    monitor-exit v4

    .line 109
    throw p0

    .line 110
    :cond_3
    new-instance p0, Lakk;

    .line 111
    .line 112
    const-string p1, "Camera is not active."

    .line 113
    .line 114
    invoke-direct {p0, p1}, Lakk;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    iget-object p1, v0, Lrg;->e:Ljava/lang/Object;

    .line 118
    .line 119
    monitor-enter p1

    .line 120
    :try_start_1
    iget-object v1, v0, Lrg;->f:Labc;

    .line 121
    .line 122
    const/4 v2, 0x0

    .line 123
    iput-object v2, v0, Lrg;->f:Labc;

    .line 124
    .line 125
    iget-object v3, v0, Lrg;->g:Ladby;

    .line 126
    .line 127
    iput-object v2, v0, Lrg;->g:Ladby;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 128
    .line 129
    monitor-exit p1

    .line 130
    if-eqz v1, :cond_4

    .line 131
    .line 132
    iget-object p1, v0, Lrg;->a:Lup;

    .line 133
    .line 134
    invoke-virtual {p1, v1}, Lup;->p(Labc;)V

    .line 135
    .line 136
    .line 137
    :cond_4
    if-eqz v3, :cond_5

    .line 138
    .line 139
    invoke-virtual {v3, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 140
    .line 141
    .line 142
    :cond_5
    invoke-static {p0}, Lvb;->e(Ljava/lang/Exception;)V

    .line 143
    .line 144
    .line 145
    goto :goto_1

    .line 146
    :catchall_1
    move-exception p0

    .line 147
    monitor-exit p1

    .line 148
    throw p0

    .line 149
    :cond_6
    iget-object p0, v0, Lrg;->b:Landroid/util/Range;

    .line 150
    .line 151
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 152
    .line 153
    invoke-virtual {p0}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    invoke-virtual {p0}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    new-instance v1, Ljava/lang/StringBuilder;

    .line 162
    .line 163
    const-string v2, "Requested ExposureCompensation 0 is not within valid range ["

    .line 164
    .line 165
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 169
    .line 170
    .line 171
    const-string v0, " .. "

    .line 172
    .line 173
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 174
    .line 175
    .line 176
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 177
    .line 178
    .line 179
    const/16 p0, 0x5d

    .line 180
    .line 181
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    invoke-static {p1}, Lvb;->e(Ljava/lang/Exception;)V

    .line 192
    .line 193
    .line 194
    goto :goto_1

    .line 195
    :cond_7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 196
    .line 197
    const-string p1, "ExposureCompensation is not supported"

    .line 198
    .line 199
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    invoke-static {p0}, Lvb;->e(Ljava/lang/Exception;)V

    .line 203
    .line 204
    .line 205
    :goto_1
    return-void
.end method

.method public final dq()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lvb;->d()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    invoke-virtual {p0, v0}, Lvb;->c(Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final dr(Lwu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lvb;->b:Lwu;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-virtual {p0, p1}, Lvb;->c(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
