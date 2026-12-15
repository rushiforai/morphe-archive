.class public final Lcte;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;

.field public final f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lgta;Lyce;)V
    .locals 0

    .line 87
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-virtual {p1}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object p1

    iput-object p1, p0, Lcte;->d:Ljava/lang/Object;

    iput-object p3, p0, Lcte;->e:Ljava/lang/Object;

    iput-object p2, p0, Lcte;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lgta;Lyce;)V
    .locals 1

    .line 88
    invoke-direct {p0, p1, p3, p4}, Lcte;-><init>(Landroid/content/Context;Lgta;Lyce;)V

    .line 89
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object p3

    check-cast p3, Leuw;

    .line 90
    invoke-virtual {p3}, Leuw;->g()Lvlt;

    move-result-object p3

    iget-object p3, p3, Lvlt;->h:Limy;

    new-instance p4, Ldis;

    const/4 v0, 0x0

    invoke-direct {p4, p3, v0}, Ldis;-><init>(Ljava/lang/Object;[B)V

    iput-object p4, p0, Lcte;->f:Ljava/lang/Object;

    .line 91
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object p3

    invoke-static {p3, p2}, Lhax;->a(Landroid/content/Context;Lqhw;)Lhax;

    move-result-object p2

    iput-object p2, p0, Lcte;->c:Ljava/lang/Object;

    iput-object p1, p0, Lcte;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/view/View;Ljava/lang/String;Lcoe;Landroid/view/WindowId;Lcon;Landroid/animation/Animator;)V
    .locals 0

    .line 86
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcte;->e:Ljava/lang/Object;

    iput-object p2, p0, Lcte;->c:Ljava/lang/Object;

    iput-object p5, p0, Lcte;->d:Ljava/lang/Object;

    iput-object p4, p0, Lcte;->b:Ljava/lang/Object;

    iput-object p3, p0, Lcte;->a:Ljava/lang/Object;

    iput-object p6, p0, Lcte;->f:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroidx/window/extensions/embedding/ActivityEmbeddingComponent;Lcse;)V
    .locals 2

    .line 1
    const-string v0, "embeddingExtension"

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
    iput-object p1, p0, Lcte;->a:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p2, p0, Lcte;->b:Ljava/lang/Object;

    .line 12
    .line 13
    new-instance p2, Ljava/util/concurrent/locks/ReentrantLock;

    .line 14
    .line 15
    invoke-direct {p2}, Ljava/util/concurrent/locks/ReentrantLock;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p2, p0, Lcte;->c:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance p2, Landroid/util/ArrayMap;

    .line 21
    .line 22
    invoke-direct {p2}, Landroid/util/ArrayMap;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p2, p0, Lcte;->d:Ljava/lang/Object;

    .line 26
    .line 27
    new-instance p2, Landroid/util/ArrayMap;

    .line 28
    .line 29
    invoke-direct {p2}, Landroid/util/ArrayMap;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object p2, p0, Lcte;->e:Ljava/lang/Object;

    .line 33
    .line 34
    new-instance p2, Landroid/util/ArrayMap;

    .line 35
    .line 36
    invoke-direct {p2}, Landroid/util/ArrayMap;-><init>()V

    .line 37
    .line 38
    .line 39
    iput-object p2, p0, Lcte;->f:Ljava/lang/Object;

    .line 40
    .line 41
    new-instance p2, Landroid/util/ArrayMap;

    .line 42
    .line 43
    invoke-direct {p2}, Landroid/util/ArrayMap;-><init>()V

    .line 44
    .line 45
    .line 46
    new-instance p2, Lhej;

    .line 47
    .line 48
    invoke-direct {p2}, Lhej;-><init>()V

    .line 49
    .line 50
    .line 51
    const/16 v0, 0x8

    .line 52
    .line 53
    invoke-virtual {p2, v0}, Lhej;->a(I)V

    .line 54
    .line 55
    .line 56
    new-instance p2, Lctd;

    .line 57
    .line 58
    invoke-direct {p2, p0}, Lctd;-><init>(Lcte;)V

    .line 59
    .line 60
    .line 61
    invoke-static {p1, p2}, Lbv$$ExternalSyntheticApiModelOutline0;->m(Landroidx/window/extensions/embedding/ActivityEmbeddingComponent;Landroidx/window/extensions/core/util/function/Function;)V

    .line 62
    .line 63
    .line 64
    new-instance p2, Lctc;

    .line 65
    .line 66
    new-instance v0, Ladp;

    .line 67
    .line 68
    const/16 v1, 0xf

    .line 69
    .line 70
    invoke-direct {v0, p0, v1}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    invoke-direct {p2, v0}, Lctc;-><init>(Lacxs;)V

    .line 74
    .line 75
    .line 76
    new-instance p0, Lcss;

    .line 77
    .line 78
    const/4 v0, 0x2

    .line 79
    invoke-direct {p0, v0}, Lcss;-><init>(I)V

    .line 80
    .line 81
    .line 82
    invoke-static {p1, p0, p2}, Lbv$$ExternalSyntheticApiModelOutline0;->m(Landroidx/window/extensions/embedding/ActivityEmbeddingComponent;Ljava/util/concurrent/Executor;Landroidx/window/extensions/core/util/function/Consumer;)V

    .line 83
    .line 84
    .line 85
    return-void
.end method

.method public static a(Ljava/io/File;)Lgip;
    .locals 12

    .line 1
    sget-object v0, Lskp;->b:Lskp;

    .line 2
    .line 3
    sget-object v1, Lgil;->a:Lgil;

    .line 4
    .line 5
    const-class v1, Lgil;

    .line 6
    .line 7
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v0, p0, v1}, Lskp;->a(Ljava/io/File;Laayo;)Laayi;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lgil;

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    if-eqz v0, :cond_b

    .line 19
    .line 20
    iget v2, v0, Lgil;->b:I

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    and-int/2addr v2, v3

    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    iget-object v2, v0, Lgil;->c:Lgim;

    .line 27
    .line 28
    if-nez v2, :cond_0

    .line 29
    .line 30
    sget-object v2, Lgim;->a:Lgim;

    .line 31
    .line 32
    :cond_0
    iget-object v2, v2, Lgim;->b:Laaxu;

    .line 33
    .line 34
    invoke-interface {v2}, Laaxu;->size()I

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    move v2, v1

    .line 40
    :goto_0
    iget v4, v0, Lgil;->b:I

    .line 41
    .line 42
    const/4 v5, 0x2

    .line 43
    and-int/2addr v4, v5

    .line 44
    if-eqz v4, :cond_3

    .line 45
    .line 46
    iget-object v4, v0, Lgil;->d:Lgii;

    .line 47
    .line 48
    if-nez v4, :cond_2

    .line 49
    .line 50
    sget-object v4, Lgii;->a:Lgii;

    .line 51
    .line 52
    :cond_2
    iget-object v4, v4, Lgii;->b:Laaxu;

    .line 53
    .line 54
    invoke-interface {v4}, Laaxu;->size()I

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    goto :goto_1

    .line 59
    :cond_3
    move v4, v1

    .line 60
    :goto_1
    iget v6, v0, Lgil;->b:I

    .line 61
    .line 62
    const/4 v7, 0x4

    .line 63
    and-int/2addr v6, v7

    .line 64
    if-eqz v6, :cond_5

    .line 65
    .line 66
    iget-object v6, v0, Lgil;->e:Lgik;

    .line 67
    .line 68
    if-nez v6, :cond_4

    .line 69
    .line 70
    sget-object v6, Lgik;->a:Lgik;

    .line 71
    .line 72
    :cond_4
    iget-object v6, v6, Lgik;->b:Laaxu;

    .line 73
    .line 74
    invoke-interface {v6}, Laaxu;->size()I

    .line 75
    .line 76
    .line 77
    move-result v6

    .line 78
    goto :goto_2

    .line 79
    :cond_5
    move v6, v1

    .line 80
    :goto_2
    iget-object v0, v0, Lgil;->f:Laaxu;

    .line 81
    .line 82
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    move v8, v1

    .line 87
    move v9, v8

    .line 88
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 89
    .line 90
    .line 91
    move-result v10

    .line 92
    if-eqz v10, :cond_a

    .line 93
    .line 94
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    check-cast v10, Lgio;

    .line 99
    .line 100
    iget v11, v10, Lgio;->b:I

    .line 101
    .line 102
    and-int/2addr v11, v3

    .line 103
    if-eqz v11, :cond_9

    .line 104
    .line 105
    iget v11, v10, Lgio;->c:I

    .line 106
    .line 107
    invoke-static {v11}, La;->aC(I)I

    .line 108
    .line 109
    .line 110
    move-result v11

    .line 111
    if-nez v11, :cond_6

    .line 112
    .line 113
    move v11, v3

    .line 114
    :cond_6
    add-int/lit8 v11, v11, -0x1

    .line 115
    .line 116
    if-eq v11, v3, :cond_8

    .line 117
    .line 118
    if-eq v11, v5, :cond_7

    .line 119
    .line 120
    if-ne v11, v7, :cond_9

    .line 121
    .line 122
    iget-object v9, v10, Lgio;->d:Laaxu;

    .line 123
    .line 124
    invoke-interface {v9}, Laaxu;->size()I

    .line 125
    .line 126
    .line 127
    move-result v9

    .line 128
    goto :goto_4

    .line 129
    :cond_7
    iget-object v8, v10, Lgio;->d:Laaxu;

    .line 130
    .line 131
    invoke-interface {v8}, Laaxu;->size()I

    .line 132
    .line 133
    .line 134
    move-result v8

    .line 135
    goto :goto_4

    .line 136
    :cond_8
    iget-object v1, v10, Lgio;->d:Laaxu;

    .line 137
    .line 138
    invoke-interface {v1}, Laaxu;->size()I

    .line 139
    .line 140
    .line 141
    move-result v1

    .line 142
    :cond_9
    :goto_4
    goto :goto_3

    .line 143
    :cond_a
    move v3, v2

    .line 144
    move v5, v6

    .line 145
    move v7, v8

    .line 146
    move v8, v9

    .line 147
    move v6, v1

    .line 148
    goto :goto_5

    .line 149
    :cond_b
    move v3, v1

    .line 150
    move v4, v3

    .line 151
    move v5, v4

    .line 152
    move v6, v5

    .line 153
    move v7, v6

    .line 154
    move v8, v7

    .line 155
    :goto_5
    invoke-virtual {p0}, Ljava/io/File;->length()J

    .line 156
    .line 157
    .line 158
    move-result-wide v1

    .line 159
    new-instance v0, Lgip;

    .line 160
    .line 161
    invoke-direct/range {v0 .. v8}, Lgip;-><init>(JIIIIII)V

    .line 162
    .line 163
    .line 164
    return-object v0
.end method


# virtual methods
.method public final b(I)Lgio;
    .locals 10

    .line 1
    sget-object v0, Lgio;->a:Lgio;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    add-int/lit8 p1, p1, -0x1

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    const/4 v2, 0x4

    .line 11
    const/4 v3, 0x2

    .line 12
    const/4 v4, 0x1

    .line 13
    if-eq p1, v4, :cond_2

    .line 14
    .line 15
    if-eq p1, v3, :cond_1

    .line 16
    .line 17
    if-eq p1, v2, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast p0, Lgio;

    .line 25
    .line 26
    iput v1, p0, Lgio;->c:I

    .line 27
    .line 28
    iget p1, p0, Lgio;->b:I

    .line 29
    .line 30
    or-int/2addr p1, v4

    .line 31
    iput p1, p0, Lgio;->b:I

    .line 32
    .line 33
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lgio;

    .line 38
    .line 39
    return-object p0

    .line 40
    :cond_0
    iget-object p0, p0, Lcte;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Landroid/content/Context;

    .line 43
    .line 44
    const-string v5, "recent_content_suggestion_shared"

    .line 45
    .line 46
    invoke-static {p0, v5}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :cond_1
    iget-object p0, p0, Lcte;->b:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast p0, Landroid/content/Context;

    .line 54
    .line 55
    const-string v5, "recent_sticker_shared"

    .line 56
    .line 57
    invoke-static {p0, v5}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    goto :goto_0

    .line 62
    :cond_2
    iget-object p0, p0, Lcte;->b:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Landroid/content/Context;

    .line 65
    .line 66
    const-string v5, "recent_gifs_shared"

    .line 67
    .line 68
    invoke-static {p0, v5}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    :goto_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast v5, Lgio;

    .line 78
    .line 79
    iput p1, v5, Lgio;->c:I

    .line 80
    .line 81
    iget p1, v5, Lgio;->b:I

    .line 82
    .line 83
    or-int/2addr p1, v4

    .line 84
    iput p1, v5, Lgio;->b:I

    .line 85
    .line 86
    invoke-virtual {p0, v1}, Lgtt;->e(Z)Ljava/util/List;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    new-instance p1, Lgts;

    .line 95
    .line 96
    invoke-direct {p1, v4}, Lgts;-><init>(I)V

    .line 97
    .line 98
    .line 99
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    new-instance p1, Lfcm;

    .line 104
    .line 105
    const/16 v1, 0x8

    .line 106
    .line 107
    invoke-direct {p1, v1}, Lfcm;-><init>(I)V

    .line 108
    .line 109
    .line 110
    invoke-static {p1}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    check-cast p0, Ljava/util/List;

    .line 119
    .line 120
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    if-eqz p1, :cond_7

    .line 129
    .line 130
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    check-cast p1, Lozf;

    .line 135
    .line 136
    sget-object v5, Lgin;->a:Lgin;

    .line 137
    .line 138
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 139
    .line 140
    .line 141
    move-result-object v5

    .line 142
    iget v6, p1, Lozf;->g:I

    .line 143
    .line 144
    invoke-virtual {v5}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 148
    .line 149
    check-cast v7, Lgin;

    .line 150
    .line 151
    iget v8, v7, Lgin;->b:I

    .line 152
    .line 153
    or-int/2addr v8, v3

    .line 154
    iput v8, v7, Lgin;->b:I

    .line 155
    .line 156
    iput v6, v7, Lgin;->d:I

    .line 157
    .line 158
    iget v6, p1, Lozf;->f:I

    .line 159
    .line 160
    invoke-virtual {v5}, Laawz;->O()V

    .line 161
    .line 162
    .line 163
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 164
    .line 165
    check-cast v7, Lgin;

    .line 166
    .line 167
    iget v8, v7, Lgin;->b:I

    .line 168
    .line 169
    or-int/2addr v8, v4

    .line 170
    iput v8, v7, Lgin;->b:I

    .line 171
    .line 172
    iput v6, v7, Lgin;->c:I

    .line 173
    .line 174
    iget-object v6, p1, Lozf;->j:Landroid/net/Uri;

    .line 175
    .line 176
    invoke-virtual {v6}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v6

    .line 180
    invoke-virtual {v5}, Laawz;->O()V

    .line 181
    .line 182
    .line 183
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 184
    .line 185
    check-cast v7, Lgin;

    .line 186
    .line 187
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    iget v8, v7, Lgin;->b:I

    .line 191
    .line 192
    or-int/2addr v8, v2

    .line 193
    iput v8, v7, Lgin;->b:I

    .line 194
    .line 195
    iput-object v6, v7, Lgin;->e:Ljava/lang/String;

    .line 196
    .line 197
    iget-object v6, p1, Lozf;->m:Ljava/lang/String;

    .line 198
    .line 199
    const-string v7, ""

    .line 200
    .line 201
    if-nez v6, :cond_3

    .line 202
    .line 203
    move-object v6, v7

    .line 204
    :cond_3
    invoke-virtual {v5}, Laawz;->O()V

    .line 205
    .line 206
    .line 207
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 208
    .line 209
    check-cast v8, Lgin;

    .line 210
    .line 211
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    iget v9, v8, Lgin;->b:I

    .line 215
    .line 216
    or-int/2addr v9, v1

    .line 217
    iput v9, v8, Lgin;->b:I

    .line 218
    .line 219
    iput-object v6, v8, Lgin;->f:Ljava/lang/String;

    .line 220
    .line 221
    iget-object v6, p1, Lozf;->n:Ljava/lang/String;

    .line 222
    .line 223
    if-nez v6, :cond_4

    .line 224
    .line 225
    move-object v6, v7

    .line 226
    :cond_4
    invoke-virtual {v5}, Laawz;->O()V

    .line 227
    .line 228
    .line 229
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 230
    .line 231
    check-cast v8, Lgin;

    .line 232
    .line 233
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    iget v9, v8, Lgin;->b:I

    .line 237
    .line 238
    or-int/lit8 v9, v9, 0x10

    .line 239
    .line 240
    iput v9, v8, Lgin;->b:I

    .line 241
    .line 242
    iput-object v6, v8, Lgin;->g:Ljava/lang/String;

    .line 243
    .line 244
    iget-object v6, p1, Lozf;->o:Ljava/lang/String;

    .line 245
    .line 246
    if-eqz v6, :cond_5

    .line 247
    .line 248
    move-object v7, v6

    .line 249
    :cond_5
    invoke-virtual {v5}, Laawz;->O()V

    .line 250
    .line 251
    .line 252
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 253
    .line 254
    check-cast v6, Lgin;

    .line 255
    .line 256
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    iget v8, v6, Lgin;->b:I

    .line 260
    .line 261
    or-int/lit8 v8, v8, 0x20

    .line 262
    .line 263
    iput v8, v6, Lgin;->b:I

    .line 264
    .line 265
    iput-object v7, v6, Lgin;->h:Ljava/lang/String;

    .line 266
    .line 267
    iget-object v6, p1, Lozf;->p:Ljava/lang/String;

    .line 268
    .line 269
    invoke-virtual {v5}, Laawz;->O()V

    .line 270
    .line 271
    .line 272
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 273
    .line 274
    check-cast v7, Lgin;

    .line 275
    .line 276
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    iget v8, v7, Lgin;->b:I

    .line 280
    .line 281
    or-int/lit8 v8, v8, 0x40

    .line 282
    .line 283
    iput v8, v7, Lgin;->b:I

    .line 284
    .line 285
    iput-object v6, v7, Lgin;->i:Ljava/lang/String;

    .line 286
    .line 287
    iget-object v6, p1, Lozf;->h:Ljava/lang/String;

    .line 288
    .line 289
    invoke-virtual {v5}, Laawz;->O()V

    .line 290
    .line 291
    .line 292
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 293
    .line 294
    check-cast v7, Lgin;

    .line 295
    .line 296
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    iget v8, v7, Lgin;->b:I

    .line 300
    .line 301
    or-int/lit16 v8, v8, 0x80

    .line 302
    .line 303
    iput v8, v7, Lgin;->b:I

    .line 304
    .line 305
    iput-object v6, v7, Lgin;->j:Ljava/lang/String;

    .line 306
    .line 307
    iget-object p1, p1, Lozf;->q:Lxri;

    .line 308
    .line 309
    invoke-virtual {v5}, Laawz;->O()V

    .line 310
    .line 311
    .line 312
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 313
    .line 314
    check-cast v6, Lgin;

    .line 315
    .line 316
    iget p1, p1, Lxri;->s:I

    .line 317
    .line 318
    iput p1, v6, Lgin;->k:I

    .line 319
    .line 320
    iget p1, v6, Lgin;->b:I

    .line 321
    .line 322
    or-int/lit16 p1, p1, 0x100

    .line 323
    .line 324
    iput p1, v6, Lgin;->b:I

    .line 325
    .line 326
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 327
    .line 328
    .line 329
    move-result-object p1

    .line 330
    check-cast p1, Lgin;

    .line 331
    .line 332
    invoke-virtual {v0}, Laawz;->O()V

    .line 333
    .line 334
    .line 335
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 336
    .line 337
    check-cast v5, Lgio;

    .line 338
    .line 339
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    iget-object v6, v5, Lgio;->d:Laaxu;

    .line 343
    .line 344
    invoke-interface {v6}, Laaxu;->c()Z

    .line 345
    .line 346
    .line 347
    move-result v7

    .line 348
    if-nez v7, :cond_6

    .line 349
    .line 350
    invoke-static {v6}, Laaxe;->E(Laaxu;)Laaxu;

    .line 351
    .line 352
    .line 353
    move-result-object v6

    .line 354
    iput-object v6, v5, Lgio;->d:Laaxu;

    .line 355
    .line 356
    :cond_6
    iget-object v5, v5, Lgio;->d:Laaxu;

    .line 357
    .line 358
    invoke-interface {v5, p1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 359
    .line 360
    .line 361
    goto/16 :goto_1

    .line 362
    .line 363
    :cond_7
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    check-cast p0, Lgio;

    .line 368
    .line 369
    return-object p0
.end method
