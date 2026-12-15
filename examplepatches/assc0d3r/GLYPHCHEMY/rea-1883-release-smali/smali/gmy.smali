.class public final Lgmy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgmx;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private b:Ljava/util/Locale;

.field private c:Lgna;

.field private final d:Lgmu;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/shortcut/EmojiShortcutModuleImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgmy;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lgmu;->b(Landroid/content/Context;)Lgmu;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lgmy;->d:Lgmu;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Locale;)Lgna;
    .locals 10

    .line 1
    iget-object v0, p0, Lgmy;->b:Ljava/util/Locale;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lgmy;->c:Lgna;

    .line 10
    .line 11
    if-nez v0, :cond_6

    .line 12
    .line 13
    :cond_0
    iget-object v1, p0, Lgmy;->d:Lgmu;

    .line 14
    .line 15
    sget-object v0, Lskp;->b:Lskp;

    .line 16
    .line 17
    const-wide/16 v3, -0x1

    .line 18
    .line 19
    sget-object v5, Lwpr;->a:Lwpr;

    .line 20
    .line 21
    move-object v2, p1

    .line 22
    invoke-static/range {v0 .. v5}, Lgby;->b(Lskp;Lgmu;Ljava/util/Locale;JLwrk;)Lwyz;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    if-nez p1, :cond_1

    .line 27
    .line 28
    sget-object p1, Lgmy;->a:Lxhg;

    .line 29
    .line 30
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Lxhd;

    .line 35
    .line 36
    const/16 v0, 0x48

    .line 37
    .line 38
    const-string v1, "EmojiShortcutModuleImpl.java"

    .line 39
    .line 40
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/shortcut/EmojiShortcutModuleImpl"

    .line 41
    .line 42
    const-string v4, "buildEmojiShortcutData"

    .line 43
    .line 44
    invoke-interface {p1, v3, v4, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Lxhd;

    .line 49
    .line 50
    const-string v0, "Emoji shortcut mapping is null"

    .line 51
    .line 52
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    const/4 p1, 0x0

    .line 56
    move-object v0, p1

    .line 57
    goto :goto_2

    .line 58
    :cond_1
    new-instance v0, Lgna;

    .line 59
    .line 60
    invoke-direct {v0}, Lgna;-><init>()V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p1}, Lwzu;->r()Lxaf;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    if-eqz v3, :cond_5

    .line 76
    .line 77
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    check-cast v3, Ljava/lang/String;

    .line 82
    .line 83
    invoke-static {v3, v2}, Lhdx;->b(Ljava/lang/String;Ljava/util/Locale;)Lwyx;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    const/4 v5, 0x0

    .line 88
    move-object v6, v0

    .line 89
    :goto_1
    move-object v7, v4

    .line 90
    check-cast v7, Lxed;

    .line 91
    .line 92
    iget v7, v7, Lxed;->d:I

    .line 93
    .line 94
    if-ge v5, v7, :cond_4

    .line 95
    .line 96
    invoke-virtual {v4, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    check-cast v8, Lfxc;

    .line 101
    .line 102
    iget-object v8, v8, Lfxc;->a:Ljava/lang/String;

    .line 103
    .line 104
    iget-object v6, v6, Lgna;->b:Ljava/lang/Object;

    .line 105
    .line 106
    invoke-interface {v6, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v9

    .line 110
    check-cast v9, Lgna;

    .line 111
    .line 112
    if-nez v9, :cond_2

    .line 113
    .line 114
    new-instance v9, Lgna;

    .line 115
    .line 116
    invoke-direct {v9}, Lgna;-><init>()V

    .line 117
    .line 118
    .line 119
    invoke-interface {v6, v8, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    :cond_2
    move-object v6, v9

    .line 123
    add-int/lit8 v7, v7, -0x1

    .line 124
    .line 125
    if-ne v5, v7, :cond_3

    .line 126
    .line 127
    iget-object v7, v6, Lgna;->a:Ljava/lang/Object;

    .line 128
    .line 129
    invoke-virtual {p1, v3}, Lwyz;->c(Ljava/lang/Object;)Lwyx;

    .line 130
    .line 131
    .line 132
    move-result-object v8

    .line 133
    invoke-interface {v7, v8}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 134
    .line 135
    .line 136
    :cond_3
    add-int/lit8 v5, v5, 0x1

    .line 137
    .line 138
    goto :goto_1

    .line 139
    :cond_4
    goto :goto_0

    .line 140
    :cond_5
    :goto_2
    iput-object v0, p0, Lgmy;->c:Lgna;

    .line 141
    .line 142
    iput-object v2, p0, Lgmy;->b:Ljava/util/Locale;

    .line 143
    .line 144
    :cond_6
    return-object v0
.end method

.method public final b(Ljava/lang/String;Ljava/util/Locale;)Lgnd;
    .locals 7

    .line 1
    sget-object v0, Lgnd;->a:Lgnd;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p0, p2}, Lgmy;->a(Ljava/util/Locale;)Lgna;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lgnd;

    .line 18
    .line 19
    return-object p0

    .line 20
    :cond_0
    invoke-static {p1}, Lhdx;->a(Ljava/lang/String;)Lwyx;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    new-instance v3, Labs;

    .line 29
    .line 30
    const/4 v4, 0x4

    .line 31
    invoke-direct {v3, p2, v4}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    new-instance v2, Lfcm;

    .line 39
    .line 40
    invoke-direct {v2, v4}, Lfcm;-><init>(I)V

    .line 41
    .line 42
    .line 43
    invoke-static {v2}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    invoke-interface {p2, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    check-cast p2, Ljava/util/List;

    .line 52
    .line 53
    const/4 v2, 0x0

    .line 54
    :goto_0
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    if-ge v2, v3, :cond_5

    .line 59
    .line 60
    const/4 v3, 0x0

    .line 61
    move-object v5, p0

    .line 62
    move v4, v2

    .line 63
    :goto_1
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 64
    .line 65
    .line 66
    move-result v6

    .line 67
    if-ge v4, v6, :cond_2

    .line 68
    .line 69
    iget-object v5, v5, Lgna;->b:Ljava/lang/Object;

    .line 70
    .line 71
    invoke-interface {p2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v6

    .line 75
    invoke-interface {v5, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v5

    .line 79
    check-cast v5, Lgna;

    .line 80
    .line 81
    if-nez v5, :cond_1

    .line 82
    .line 83
    add-int/lit8 v4, v4, -0x1

    .line 84
    .line 85
    goto :goto_2

    .line 86
    :cond_1
    iget-object v3, v5, Lgna;->a:Ljava/lang/Object;

    .line 87
    .line 88
    add-int/lit8 v4, v4, 0x1

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_2
    :goto_2
    if-nez v3, :cond_3

    .line 92
    .line 93
    add-int/lit8 v2, v2, 0x1

    .line 94
    .line 95
    goto :goto_3

    .line 96
    :cond_3
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    add-int/lit8 v5, v5, -0x1

    .line 101
    .line 102
    invoke-static {v5, v4}, Ljava/lang/Math;->min(II)I

    .line 103
    .line 104
    .line 105
    move-result v4

    .line 106
    invoke-static {v2, v4}, Ljava/lang/Math;->max(II)I

    .line 107
    .line 108
    .line 109
    move-result v4

    .line 110
    invoke-virtual {v1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v2

    .line 114
    check-cast v2, Lfxc;

    .line 115
    .line 116
    iget v2, v2, Lfxc;->b:I

    .line 117
    .line 118
    invoke-virtual {v1, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    check-cast v5, Lfxc;

    .line 123
    .line 124
    iget v5, v5, Lfxc;->c:I

    .line 125
    .line 126
    invoke-virtual {p1, v2, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 127
    .line 128
    .line 129
    sget-object v2, Lgnc;->a:Lgnc;

    .line 130
    .line 131
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 132
    .line 133
    .line 134
    move-result-object v2

    .line 135
    invoke-virtual {v2, v3}, Laawz;->W(Ljava/lang/Iterable;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v1, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    check-cast v3, Lfxc;

    .line 143
    .line 144
    iget v3, v3, Lfxc;->c:I

    .line 145
    .line 146
    invoke-virtual {v2}, Laawz;->O()V

    .line 147
    .line 148
    .line 149
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 150
    .line 151
    check-cast v5, Lgnc;

    .line 152
    .line 153
    iput v3, v5, Lgnc;->c:I

    .line 154
    .line 155
    invoke-virtual {v0}, Laawz;->O()V

    .line 156
    .line 157
    .line 158
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 159
    .line 160
    check-cast v3, Lgnd;

    .line 161
    .line 162
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    check-cast v2, Lgnc;

    .line 167
    .line 168
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    iget-object v5, v3, Lgnd;->b:Laaxu;

    .line 172
    .line 173
    invoke-interface {v5}, Laaxu;->c()Z

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    if-nez v6, :cond_4

    .line 178
    .line 179
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 180
    .line 181
    .line 182
    move-result-object v5

    .line 183
    iput-object v5, v3, Lgnd;->b:Laaxu;

    .line 184
    .line 185
    :cond_4
    iget-object v3, v3, Lgnd;->b:Laaxu;

    .line 186
    .line 187
    invoke-interface {v3, v2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 188
    .line 189
    .line 190
    add-int/lit8 v4, v4, 0x1

    .line 191
    .line 192
    move v2, v4

    .line 193
    :goto_3
    goto/16 :goto_0

    .line 194
    .line 195
    :cond_5
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    check-cast p0, Lgnd;

    .line 200
    .line 201
    return-object p0
.end method

.method public final bridge synthetic c(Ljava/lang/String;Ljava/util/Locale;)Ljava/util/Set;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Lgmy;->b(Ljava/lang/String;Ljava/util/Locale;)Lgnd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object p0, p0, Lgnd;->b:Laaxu;

    .line 6
    .line 7
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    new-instance p1, Lgja;

    .line 12
    .line 13
    const/4 p2, 0x5

    .line 14
    invoke-direct {p1, p2}, Lgja;-><init>(I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    sget-object p1, Lwwd;->b:Lj$/util/stream/Collector;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxaf;

    .line 28
    .line 29
    return-object p0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "EmojiShortcutModuleImpl.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "EmojiShortcutModuleImpl.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    :try_start_0
    iput-object v0, p0, Lgmy;->b:Ljava/util/Locale;

    .line 8
    .line 9
    iput-object v0, p0, Lgmy;->c:Lgna;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
