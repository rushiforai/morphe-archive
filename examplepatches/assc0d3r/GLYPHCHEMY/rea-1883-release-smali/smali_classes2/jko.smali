.class public final Ljko;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Loht;
.implements Lomf;


# static fields
.field static final a:Lwyx;

.field public static final b:Lomh;

.field static final c:Lomh;

.field private static final i:Lxhg;


# instance fields
.field public final d:Lqhw;

.field public final e:Lhac;

.field public final f:Lgsq;

.field public g:Lohs;

.field public final h:Loia;

.field private j:Lwze;

.field private k:Lwyx;

.field private l:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 10

    .line 1
    const-string v8, "\ud83d\ude4f"

    .line 2
    .line 3
    const-string v9, "\ud83d\udc4d"

    .line 4
    .line 5
    const-string v0, "\ud83d\ude02"

    .line 6
    .line 7
    const-string v1, "\ud83d\ude18"

    .line 8
    .line 9
    const-string v2, "\ud83d\ude00"

    .line 10
    .line 11
    const-string v3, "\u2764\ufe0f"

    .line 12
    .line 13
    const-string v4, "\ud83d\ude2d"

    .line 14
    .line 15
    const-string v5, "\ud83d\ude0e"

    .line 16
    .line 17
    const-string v6, "\ud83d\udd25"

    .line 18
    .line 19
    const-string v7, "\ud83c\udf89"

    .line 20
    .line 21
    invoke-static/range {v0 .. v9}, Lwyx;->z(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Ljko;->a:Lwyx;

    .line 26
    .line 27
    const-string v1, "fast_access_bar_default_emojis"

    .line 28
    .line 29
    const-string v2, ","

    .line 30
    .line 31
    invoke-static {v2, v0}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-static {v1, v0}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Ljko;->b:Lomh;

    .line 40
    .line 41
    const-string v0, "fast_access_bar_package_name_emojis_map"

    .line 42
    .line 43
    const-string v1, "{}"

    .line 44
    .line 45
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sput-object v0, Ljko;->c:Lomh;

    .line 50
    .line 51
    const-string v0, "com/google/android/apps/inputmethod/libs/search/fastaccessbar/EmojiContentHelper"

    .line 52
    .line 53
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    sput-object v0, Ljko;->i:Lxhg;

    .line 58
    .line 59
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 2

    .line 1
    invoke-static {}, Loia;->a()Loia;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lohu;->instance:Lohu;

    .line 9
    .line 10
    iget-object v1, v1, Lohu;->i:Lohs;

    .line 11
    .line 12
    iput-object v1, p0, Ljko;->g:Lohs;

    .line 13
    .line 14
    iput-object v0, p0, Ljko;->h:Loia;

    .line 15
    .line 16
    invoke-static {p1}, Lhac;->c(Landroid/content/Context;)Lhac;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Ljko;->e:Lhac;

    .line 21
    .line 22
    invoke-static {p1}, Lgta;->a(Landroid/content/Context;)Lgta;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iget-object p1, p1, Lgta;->e:Lgsq;

    .line 27
    .line 28
    iput-object p1, p0, Ljko;->f:Lgsq;

    .line 29
    .line 30
    sget-object p1, Ljko;->b:Lomh;

    .line 31
    .line 32
    invoke-interface {p1, p0}, Lomh;->i(Lomf;)V

    .line 33
    .line 34
    .line 35
    sget-object p1, Ljko;->c:Lomh;

    .line 36
    .line 37
    invoke-interface {p1, p0}, Lomh;->i(Lomf;)V

    .line 38
    .line 39
    .line 40
    sget-object p1, Lohu;->instance:Lohu;

    .line 41
    .line 42
    invoke-virtual {p1, p0}, Lohu;->d(Loht;)V

    .line 43
    .line 44
    .line 45
    iput-object p2, p0, Ljko;->d:Lqhw;

    .line 46
    .line 47
    return-void
.end method

.method private final declared-synchronized h()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput-object v0, p0, Ljko;->k:Lwyx;

    .line 4
    .line 5
    iput-object v0, p0, Ljko;->l:Lwze;

    .line 6
    .line 7
    iput-object v0, p0, Ljko;->j:Lwze;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    monitor-exit p0

    .line 10
    return-void

    .line 11
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    throw v0

    .line 13
    :catchall_0
    move-exception v0

    .line 14
    goto :goto_0
.end method


# virtual methods
.method final declared-synchronized a()Lwyx;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ljko;->k:Lwyx;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    const/16 v0, 0x2c

    .line 7
    .line 8
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    sget-object v1, Ljko;->b:Lomh;

    .line 13
    .line 14
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    check-cast v1, Ljava/lang/CharSequence;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-virtual {p0, v0}, Ljko;->c(Ljava/lang/Iterable;)Lwyx;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iput-object v0, p0, Ljko;->k:Lwyx;

    .line 29
    .line 30
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    sget-object v0, Ljko;->a:Lwyx;

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Ljko;->c(Ljava/lang/Iterable;)Lwyx;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    iput-object v0, p0, Ljko;->k:Lwyx;

    .line 43
    .line 44
    :cond_0
    iget-object v0, p0, Ljko;->k:Lwyx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    monitor-exit p0

    .line 47
    return-object v0

    .line 48
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 49
    throw v0

    .line 50
    :catchall_0
    move-exception v0

    .line 51
    goto :goto_0
.end method

.method final declared-synchronized b(Ljava/lang/String;)Lwyx;
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ljko;->l:Lwze;

    .line 3
    .line 4
    if-nez v0, :cond_1

    .line 5
    .line 6
    sget-object v0, Ljko;->c:Lomh;

    .line 7
    .line 8
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    move-object v2, v0

    .line 13
    check-cast v2, Ljava/lang/String;

    .line 14
    .line 15
    new-instance v8, Ljava/util/HashMap;

    .line 16
    .line 17
    invoke-direct {v8}, Ljava/util/HashMap;-><init>()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    :try_start_1
    new-instance v0, Landroid/util/JsonReader;

    .line 21
    .line 22
    new-instance v1, Ljava/io/StringReader;

    .line 23
    .line 24
    invoke-direct {v1, v2}, Ljava/io/StringReader;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-direct {v0, v1}, Landroid/util/JsonReader;-><init>(Ljava/io/Reader;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Landroid/util/JsonReader;->beginObject()V

    .line 31
    .line 32
    .line 33
    :goto_0
    invoke-virtual {v0}, Landroid/util/JsonReader;->hasNext()Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v1, :cond_0

    .line 38
    .line 39
    invoke-virtual {v0}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    const/16 v3, 0x2c

    .line 44
    .line 45
    invoke-static {v3}, Lwsg;->b(C)Lwsg;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    invoke-virtual {v0}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    invoke-virtual {v3, v4}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-virtual {p0, v3}, Ljko;->c(Ljava/lang/Iterable;)Lwyx;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-interface {v8, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_0
    invoke-virtual {v0}, Landroid/util/JsonReader;->endObject()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :catch_0
    move-exception v0

    .line 70
    move-object v7, v0

    .line 71
    :try_start_2
    sget-object v0, Ljko;->i:Lxhg;

    .line 72
    .line 73
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    const-string v3, "com/google/android/apps/inputmethod/libs/search/fastaccessbar/EmojiContentHelper"

    .line 78
    .line 79
    const-string v4, "initPackageNameEmojisMap"

    .line 80
    .line 81
    const-string v1, "Error parsing package name emojis map:\n%s"

    .line 82
    .line 83
    const-string v6, "EmojiContentHelper.java"

    .line 84
    .line 85
    const/16 v5, 0xa3

    .line 86
    .line 87
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 88
    .line 89
    .line 90
    :goto_1
    invoke-static {v8}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    iput-object v0, p0, Ljko;->l:Lwze;

    .line 95
    .line 96
    :cond_1
    if-eqz v0, :cond_4

    .line 97
    .line 98
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    check-cast p1, Lwyx;

    .line 103
    .line 104
    if-eqz p1, :cond_2

    .line 105
    .line 106
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    if-eqz v0, :cond_3

    .line 111
    .line 112
    :cond_2
    invoke-virtual {p0}, Ljko;->a()Lwyx;

    .line 113
    .line 114
    .line 115
    move-result-object p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 116
    :cond_3
    monitor-exit p0

    .line 117
    goto :goto_2

    .line 118
    :cond_4
    :try_start_3
    invoke-virtual {p0}, Ljko;->a()Lwyx;

    .line 119
    .line 120
    .line 121
    move-result-object p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 122
    monitor-exit p0

    .line 123
    :goto_2
    return-object p1

    .line 124
    :goto_3
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 125
    throw p1

    .line 126
    :catchall_0
    move-exception v0

    .line 127
    move-object p1, v0

    .line 128
    goto :goto_3
.end method

.method public final declared-synchronized c(Ljava/lang/Iterable;)Lwyx;
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Ljava/util/ArrayList;

    .line 3
    .line 4
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 5
    .line 6
    .line 7
    new-instance v1, Ljava/util/HashMap;

    .line 8
    .line 9
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_5

    .line 21
    .line 22
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-nez v3, :cond_4

    .line 33
    .line 34
    iget-object v3, p0, Ljko;->e:Lhac;

    .line 35
    .line 36
    invoke-virtual {v3}, Lhac;->d()Loee;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-virtual {v4, v2}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-interface {v0, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    if-nez v5, :cond_4

    .line 49
    .line 50
    invoke-interface {v1, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result v5

    .line 54
    if-eqz v5, :cond_0

    .line 55
    .line 56
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    goto :goto_3

    .line 60
    :cond_0
    iget-object v5, p0, Ljko;->g:Lohs;

    .line 61
    .line 62
    invoke-static {v2, v5}, Loia;->d(Ljava/lang/String;Lohs;)Z

    .line 63
    .line 64
    .line 65
    move-result v5

    .line 66
    if-nez v5, :cond_3

    .line 67
    .line 68
    invoke-virtual {v3}, Lhac;->d()Loee;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    invoke-virtual {v3, v2}, Loee;->h(Ljava/lang/String;)Lwyx;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 77
    .line 78
    .line 79
    move-result v3

    .line 80
    const/4 v5, 0x0

    .line 81
    :goto_1
    if-ge v5, v3, :cond_2

    .line 82
    .line 83
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v6

    .line 87
    check-cast v6, Ljava/lang/String;

    .line 88
    .line 89
    iget-object v7, p0, Ljko;->g:Lohs;

    .line 90
    .line 91
    invoke-static {v6, v7}, Loia;->d(Ljava/lang/String;Lohs;)Z

    .line 92
    .line 93
    .line 94
    move-result v7

    .line 95
    add-int/lit8 v5, v5, 0x1

    .line 96
    .line 97
    if-eqz v7, :cond_1

    .line 98
    .line 99
    move-object v2, v6

    .line 100
    goto :goto_2

    .line 101
    :cond_1
    goto :goto_1

    .line 102
    :cond_2
    const/4 v2, 0x0

    .line 103
    :cond_3
    :goto_2
    if-eqz v2, :cond_4

    .line 104
    .line 105
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    invoke-interface {v1, v4, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    :cond_4
    :goto_3
    goto :goto_0

    .line 112
    :cond_5
    invoke-static {v1}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    iput-object p1, p0, Ljko;->j:Lwze;

    .line 117
    .line 118
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 119
    .line 120
    .line 121
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 122
    monitor-exit p0

    .line 123
    return-object p1

    .line 124
    :goto_4
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 125
    throw p1

    .line 126
    :catchall_0
    move-exception p1

    .line 127
    goto :goto_4
.end method

.method public final close()V
    .locals 1

    .line 1
    sget-object v0, Ljko;->b:Lomh;

    .line 2
    .line 3
    invoke-interface {v0, p0}, Lomh;->k(Lomf;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Ljko;->c:Lomh;

    .line 7
    .line 8
    invoke-interface {v0, p0}, Lomh;->k(Lomf;)V

    .line 9
    .line 10
    .line 11
    sget-object v0, Lohu;->instance:Lohu;

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Lohu;->e(Loht;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final declared-synchronized d(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ljko;->e:Lhac;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Lhac;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    :try_start_1
    iget-object v0, p0, Ljko;->j:Lwze;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Ljava/lang/String;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    monitor-exit p0

    .line 25
    :goto_0
    move-object p1, v0

    .line 26
    goto :goto_1

    .line 27
    :cond_1
    monitor-exit p0

    .line 28
    :goto_1
    return-object p1

    .line 29
    :goto_2
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 30
    throw p1

    .line 31
    :catchall_0
    move-exception p1

    .line 32
    goto :goto_2
.end method

.method public final e(Ljava/lang/Throwable;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    return-void
.end method

.method public final flagUpdated(Lomh;)V
    .locals 0

    .line 1
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Ljko;->h()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final hm(Lohs;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ljko;->g:Lohs;

    .line 2
    .line 3
    invoke-direct {p0}, Ljko;->h()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
