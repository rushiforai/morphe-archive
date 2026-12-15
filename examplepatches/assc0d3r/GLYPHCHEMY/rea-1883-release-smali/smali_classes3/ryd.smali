.class final Lryd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# instance fields
.field private final a:Lryg;


# direct methods
.method public constructor <init>(Lryg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lryd;->a:Lryg;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 14

    .line 1
    iget-object v0, p0, Lryd;->a:Lryg;

    .line 2
    .line 3
    invoke-interface {v0}, Lryg;->a()Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_6

    .line 8
    .line 9
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_6

    .line 14
    .line 15
    invoke-virtual {v0}, Lwyx;->size()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-static {v1}, Lwyx;->f(I)Lwys;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    const/4 v3, 0x0

    .line 28
    move v4, v3

    .line 29
    :goto_0
    if-ge v4, v2, :cond_5

    .line 30
    .line 31
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    check-cast v5, Lryf;

    .line 36
    .line 37
    iget-boolean v6, v5, Lryf;->a:Z

    .line 38
    .line 39
    iget-object v6, v5, Lryf;->c:Ljava/lang/Object;

    .line 40
    .line 41
    new-instance v7, Lnsf;

    .line 42
    .line 43
    const/4 v8, 0x7

    .line 44
    invoke-direct {v7, p0, v8}, Lnsf;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-static {}, Lsdb;->e()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v8

    .line 51
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 52
    .line 53
    .line 54
    move-result v9

    .line 55
    if-nez v9, :cond_4

    .line 56
    .line 57
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 58
    .line 59
    .line 60
    move-result-object v9

    .line 61
    sget-object v10, Laeip;->a:Laeip;

    .line 62
    .line 63
    move-object v11, v6

    .line 64
    check-cast v11, [B

    .line 65
    .line 66
    invoke-static {v10, v11, v9}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 67
    .line 68
    .line 69
    move-result-object v9

    .line 70
    check-cast v9, Laeip;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 71
    .line 72
    invoke-static {}, Lsdb;->e()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v10

    .line 76
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 77
    .line 78
    .line 79
    move-result v11

    .line 80
    if-nez v11, :cond_3

    .line 81
    .line 82
    iget-object v11, v9, Laeip;->c:Laeiu;

    .line 83
    .line 84
    if-nez v11, :cond_0

    .line 85
    .line 86
    sget-object v11, Laeiu;->a:Laeiu;

    .line 87
    .line 88
    :cond_0
    iget-object v11, v11, Laeiu;->b:Laayf;

    .line 89
    .line 90
    invoke-static {v11}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 91
    .line 92
    .line 93
    move-result-object v11

    .line 94
    invoke-interface {v11, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    check-cast v10, Laeir;

    .line 99
    .line 100
    if-eqz v10, :cond_3

    .line 101
    .line 102
    iget v11, v10, Laeir;->b:I

    .line 103
    .line 104
    invoke-static {v11}, Laeiq;->a(I)Laeiq;

    .line 105
    .line 106
    .line 107
    move-result-object v12

    .line 108
    sget-object v13, Laeiq;->a:Laeiq;

    .line 109
    .line 110
    if-ne v12, v13, :cond_3

    .line 111
    .line 112
    const/4 v12, 0x1

    .line 113
    if-ne v11, v12, :cond_1

    .line 114
    .line 115
    iget-object v11, v10, Laeir;->c:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast v11, Laeio;

    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_1
    sget-object v11, Laeio;->a:Laeio;

    .line 121
    .line 122
    :goto_1
    iget-object v11, v11, Laeio;->b:Laaxu;

    .line 123
    .line 124
    invoke-interface {v11}, Laaxu;->size()I

    .line 125
    .line 126
    .line 127
    move-result v11

    .line 128
    if-ne v11, v12, :cond_3

    .line 129
    .line 130
    iget v11, v10, Laeir;->b:I

    .line 131
    .line 132
    if-ne v11, v12, :cond_2

    .line 133
    .line 134
    iget-object v10, v10, Laeir;->c:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast v10, Laeio;

    .line 137
    .line 138
    goto :goto_2

    .line 139
    :cond_2
    sget-object v10, Laeio;->a:Laeio;

    .line 140
    .line 141
    :goto_2
    iget-object v10, v10, Laeio;->b:Laaxu;

    .line 142
    .line 143
    invoke-interface {v10, v3}, Laaxu;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v10

    .line 147
    check-cast v10, Laawg;

    .line 148
    .line 149
    invoke-virtual {v10}, Laawg;->y()Z

    .line 150
    .line 151
    .line 152
    move-result v10

    .line 153
    if-eqz v10, :cond_4

    .line 154
    .line 155
    :cond_3
    invoke-static {v7}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v6

    .line 159
    check-cast v6, Ljava/lang/String;

    .line 160
    .line 161
    invoke-static {v9, v8, v6}, Lsdb;->f(Laeip;Ljava/lang/String;Ljava/lang/String;)Laeip;

    .line 162
    .line 163
    .line 164
    move-result-object v6

    .line 165
    invoke-virtual {v6}, Laavp;->j()[B

    .line 166
    .line 167
    .line 168
    move-result-object v6

    .line 169
    :catch_0
    :cond_4
    new-instance v7, Lryf;

    .line 170
    .line 171
    iget-object v5, v5, Lryf;->b:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast v5, [B

    .line 174
    .line 175
    check-cast v6, [B

    .line 176
    .line 177
    invoke-direct {v7, v5, v6}, Lryf;-><init>([B[B)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v1, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    add-int/lit8 v4, v4, 0x1

    .line 184
    .line 185
    goto/16 :goto_0

    .line 186
    .line 187
    :cond_5
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    goto :goto_3

    .line 192
    :cond_6
    sget-object p0, Lxed;->a:Lwyx;

    .line 193
    .line 194
    :goto_3
    return-object p0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lryd;->a:Lryg;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lryg;->b(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 0

    .line 1
    iget-object p0, p0, Lryd;->a:Lryg;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object p0, p0, Lryd;->a:Lryg;

    .line 2
    .line 3
    instance-of v0, p0, Ljava/lang/AutoCloseable;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0}, Ljava/lang/AutoCloseable;->close()V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    instance-of v0, p0, Ljava/util/concurrent/ExecutorService;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    check-cast p0, Ljava/util/concurrent/ExecutorService;

    .line 16
    .line 17
    invoke-static {p0}, La;->r(Ljava/util/concurrent/ExecutorService;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    instance-of v0, p0, Landroid/content/res/TypedArray;

    .line 22
    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    check-cast p0, Landroid/content/res/TypedArray;

    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->recycle()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    instance-of v0, p0, Landroid/media/MediaMetadataRetriever;

    .line 32
    .line 33
    if-eqz v0, :cond_3

    .line 34
    .line 35
    check-cast p0, Landroid/media/MediaMetadataRetriever;

    .line 36
    .line 37
    invoke-virtual {p0}, Landroid/media/MediaMetadataRetriever;->release()V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_3
    instance-of v0, p0, Landroid/drm/DrmManagerClient;

    .line 42
    .line 43
    if-eqz v0, :cond_4

    .line 44
    .line 45
    check-cast p0, Landroid/drm/DrmManagerClient;

    .line 46
    .line 47
    invoke-virtual {p0}, Landroid/drm/DrmManagerClient;->release()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_4
    instance-of v0, p0, Landroid/content/ContentProviderClient;

    .line 52
    .line 53
    if-eqz v0, :cond_5

    .line 54
    .line 55
    check-cast p0, Landroid/content/ContentProviderClient;

    .line 56
    .line 57
    invoke-virtual {p0}, Landroid/content/ContentProviderClient;->release()Z

    .line 58
    .line 59
    .line 60
    :goto_0
    return-void

    .line 61
    :cond_5
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 62
    .line 63
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 64
    .line 65
    .line 66
    throw p0
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lryd;->a:Lryg;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3, p4}, Lryg;->e(Ljava/lang/String;[B[BLsbo;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
