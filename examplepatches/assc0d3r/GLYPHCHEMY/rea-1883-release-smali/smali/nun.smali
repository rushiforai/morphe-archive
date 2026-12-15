.class public final Lnun;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lobz;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public volatile a:Lnue;

.field private final c:Lyce;

.field private final d:Landroid/content/Context;

.field private final e:Lqzm;

.field private final f:Lqhw;

.field private volatile g:Lnul;

.field private h:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabaseManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnun;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 2

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lnqa;->c()Lycf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lnuo;->a:Lxhg;

    .line 10
    .line 11
    const-string v1, "emoji_kitchen_data"

    .line 12
    .line 13
    invoke-static {p1, v1}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lnun;->d:Landroid/content/Context;

    .line 21
    .line 22
    iput-object v0, p0, Lnun;->c:Lyce;

    .line 23
    .line 24
    iput-object v1, p0, Lnun;->e:Lqzm;

    .line 25
    .line 26
    iput-object p2, p0, Lnun;->f:Lqhw;

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final a()Lorm;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lnun;->b()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lgeg;

    .line 6
    .line 7
    const/16 v2, 0xd

    .line 8
    .line 9
    invoke-direct {v1, p0, v2}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lnun;->c:Lyce;

    .line 13
    .line 14
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final b()Lorm;
    .locals 4

    .line 1
    iget-object p0, p0, Lnun;->g:Lnul;

    .line 2
    .line 3
    const-string v0, "getInitDataFuture"

    .line 4
    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lnun;->b:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x50

    .line 16
    .line 17
    const-string v2, "EmojiKitchenDatabaseManager.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabaseManager"

    .line 20
    .line 21
    invoke-interface {p0, v3, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string v0, "Found null emojiKitchenDataMddDownloader, should call EmojiKitchenDatabaseManager.init() method before use."

    .line 28
    .line 29
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 33
    .line 34
    sget-object v0, Lorm;->a:Lxhg;

    .line 35
    .line 36
    new-instance v0, Lybx;

    .line 37
    .line 38
    invoke-direct {v0, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    iget-object p0, p0, Lnul;->l:Lorm;

    .line 47
    .line 48
    if-nez p0, :cond_1

    .line 49
    .line 50
    sget-object p0, Lnul;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    check-cast p0, Lxhd;

    .line 57
    .line 58
    const/16 v1, 0x144

    .line 59
    .line 60
    const-string v2, "EmojiKitchenDataMddDownloader.java"

    .line 61
    .line 62
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 63
    .line 64
    invoke-interface {p0, v3, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lxhd;

    .line 69
    .line 70
    const-string v0, "Found null initDataFuture, should call EmojiKitchenDataMddDownloader.init() method before use."

    .line 71
    .line 72
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 76
    .line 77
    sget-object v0, Lorm;->a:Lxhg;

    .line 78
    .line 79
    new-instance v0, Lybx;

    .line 80
    .line 81
    invoke-direct {v0, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    :cond_1
    :goto_0
    return-object p0
.end method

.method public final declared-synchronized c()V
    .locals 11

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lnun;->h:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    return-void

    .line 8
    :cond_0
    :try_start_1
    iget-object v1, p0, Lnun;->d:Landroid/content/Context;

    .line 9
    .line 10
    iget-object v3, p0, Lnun;->c:Lyce;

    .line 11
    .line 12
    iget-object v4, p0, Lnun;->e:Lqzm;

    .line 13
    .line 14
    iget-object v5, p0, Lnun;->f:Lqhw;

    .line 15
    .line 16
    new-instance v0, Lnul;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 17
    .line 18
    move-object v2, p0

    .line 19
    :try_start_2
    invoke-direct/range {v0 .. v5}, Lnul;-><init>(Landroid/content/Context;Lnun;Lyce;Lqzm;Lqhw;)V

    .line 20
    .line 21
    .line 22
    iget-object p0, v0, Lnul;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 26
    .line 27
    .line 28
    iget-object p0, v0, Lnul;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 29
    .line 30
    const/4 v1, 0x0

    .line 31
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 32
    .line 33
    .line 34
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 35
    .line 36
    sget-object v3, Lorm;->a:Lxhg;

    .line 37
    .line 38
    new-instance v3, Lybx;

    .line 39
    .line 40
    invoke-direct {v3, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    invoke-static {v3}, Lorm;->i(Lycb;)Lorm;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    iput-object p0, v0, Lnul;->l:Lorm;

    .line 48
    .line 49
    invoke-static {}, Lqbp;->r()Lqbd;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-virtual {p0, v1}, Lqbd;->b(Z)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0, v1}, Lqbd;->f(Z)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0, v1}, Lqbd;->c(Z)V

    .line 60
    .line 61
    .line 62
    const/16 v1, 0x12c

    .line 63
    .line 64
    invoke-virtual {p0, v1}, Lqbd;->e(I)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0}, Lqbd;->a()Lqbp;

    .line 68
    .line 69
    .line 70
    move-result-object v7

    .line 71
    sget-object p0, Lnul;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lxhd;

    .line 78
    .line 79
    const-string v1, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 80
    .line 81
    const-string v3, "init"

    .line 82
    .line 83
    const-string v4, "EmojiKitchenDataMddDownloader.java"

    .line 84
    .line 85
    const/16 v5, 0x9f

    .line 86
    .line 87
    invoke-interface {p0, v1, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lxhd;

    .line 92
    .line 93
    sget-object v4, Lnul;->b:Lona;

    .line 94
    .line 95
    invoke-virtual {v4}, Lona;->h()Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    iget-object v3, v0, Lnul;->i:Lqbu;

    .line 100
    .line 101
    const-string v5, "Adding data by flag: %s to download manager: %s"

    .line 102
    .line 103
    invoke-interface {p0, v5, v1, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    sget-object p0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 107
    .line 108
    invoke-virtual {v4}, Lona;->h()Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    const-string v5, "Init downloader (flag=%s)."

    .line 113
    .line 114
    invoke-virtual {p0, v5, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    new-instance v9, Lnui;

    .line 118
    .line 119
    invoke-direct {v9, v0}, Lnui;-><init>(Lnul;)V

    .line 120
    .line 121
    .line 122
    new-instance v10, Lgbb;

    .line 123
    .line 124
    const/16 p0, 0x12

    .line 125
    .line 126
    invoke-direct {v10, v0, p0}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 127
    .line 128
    .line 129
    const-string v6, "emoji_kitchen_data"

    .line 130
    .line 131
    const/4 v5, 0x0

    .line 132
    move-object v8, v7

    .line 133
    invoke-virtual/range {v3 .. v10}, Lqbu;->d(Lona;Lwqz;Ljava/lang/String;Lqbp;Lqbp;Lqbt;Ljava/util/function/Consumer;)V

    .line 134
    .line 135
    .line 136
    iput-object v0, v2, Lnun;->g:Lnul;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 137
    .line 138
    monitor-exit v2

    .line 139
    return-void

    .line 140
    :catchall_0
    move-exception v0

    .line 141
    move-object v2, p0

    .line 142
    move-object p0, v0

    .line 143
    :goto_0
    :try_start_3
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 144
    throw p0

    .line 145
    :catchall_1
    move-exception v0

    .line 146
    move-object p0, v0

    .line 147
    goto :goto_0
.end method

.method public final declared-synchronized close()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    :try_start_0
    iput-boolean v0, p0, Lnun;->h:Z

    .line 4
    .line 5
    sget-object v0, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 6
    .line 7
    iget-object v1, p0, Lnun;->a:Lnue;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lnun;->a:Lnue;

    .line 12
    .line 13
    iget v1, v1, Lnue;->a:I

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 v1, -0x1

    .line 17
    :goto_0
    const-string v2, "Closing database manager (activeDataVersion=%d)."

    .line 18
    .line 19
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v0, v2, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lnun;->g:Lnul;

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    iget-object v0, p0, Lnun;->g:Lnul;

    .line 32
    .line 33
    invoke-virtual {v0}, Lnul;->close()V

    .line 34
    .line 35
    .line 36
    iput-object v1, p0, Lnun;->g:Lnul;

    .line 37
    .line 38
    :cond_1
    iget-object v0, p0, Lnun;->a:Lnue;

    .line 39
    .line 40
    if-eqz v0, :cond_2

    .line 41
    .line 42
    iget-object v0, p0, Lnun;->a:Lnue;

    .line 43
    .line 44
    iget-object v0, v0, Lnue;->b:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 45
    .line 46
    invoke-virtual {v0}, Lcig;->p()V

    .line 47
    .line 48
    .line 49
    iput-object v1, p0, Lnun;->a:Lnue;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    .line 51
    :cond_2
    monitor-exit p0

    .line 52
    return-void

    .line 53
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    throw v0

    .line 55
    :catchall_0
    move-exception v0

    .line 56
    goto :goto_1
.end method

.method public final declared-synchronized d(Lnue;)V
    .locals 13

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lnun;->h:Z

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object p1, p1, Lnue;->b:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 7
    .line 8
    invoke-virtual {p1}, Lcig;->p()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    monitor-exit p0

    .line 12
    return-void

    .line 13
    :cond_0
    :try_start_1
    iget-object v0, p0, Lnun;->a:Lnue;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    iget-object v0, p0, Lnun;->a:Lnue;

    .line 18
    .line 19
    iget-object v0, v0, Lnue;->b:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const/4 v0, 0x0

    .line 23
    :goto_0
    iput-object p1, p0, Lnun;->a:Lnue;

    .line 24
    .line 25
    iget-object v1, p0, Lnun;->e:Lqzm;

    .line 26
    .line 27
    sget-object v2, Lnuo;->a:Lxhg;

    .line 28
    .line 29
    iget v2, p1, Lnue;->a:I

    .line 30
    .line 31
    const-string v3, "pref_emoji_kitchen_data_version"

    .line 32
    .line 33
    const/4 v4, -0x1

    .line 34
    invoke-virtual {v1, v3, v4}, Lcgm;->b(Ljava/lang/String;I)I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    const-string v4, "pref_emoji_kitchen_data_version"

    .line 39
    .line 40
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    invoke-virtual {v1, v4, v5}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    if-eqz v0, :cond_2

    .line 48
    .line 49
    invoke-virtual {v0}, Lcig;->p()V

    .line 50
    .line 51
    .line 52
    :cond_2
    const/4 v4, 0x1

    .line 53
    const/4 v6, 0x0

    .line 54
    if-eq v2, v3, :cond_3

    .line 55
    .line 56
    iget-object v2, p0, Lnun;->d:Landroid/content/Context;

    .line 57
    .line 58
    invoke-static {v2, v3}, Lnuo;->b(Landroid/content/Context;I)Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_3

    .line 63
    .line 64
    move v2, v4

    .line 65
    goto :goto_1

    .line 66
    :cond_3
    move v2, v6

    .line 67
    :goto_1
    const/4 v7, 0x2

    .line 68
    const/4 v8, 0x5

    .line 69
    if-eqz v2, :cond_5

    .line 70
    .line 71
    const-string v9, "pref_emoji_kitchen_data_versions_to_delete"

    .line 72
    .line 73
    const-string v10, ""

    .line 74
    .line 75
    invoke-virtual {v1, v9, v10}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v9

    .line 79
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 80
    .line 81
    .line 82
    move-result v10

    .line 83
    if-eqz v10, :cond_4

    .line 84
    .line 85
    invoke-static {v3}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v9

    .line 89
    goto :goto_2

    .line 90
    :cond_4
    new-instance v10, Ljava/lang/StringBuilder;

    .line 91
    .line 92
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    const/16 v9, 0x2c

    .line 99
    .line 100
    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    invoke-virtual {v10, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v9

    .line 110
    :goto_2
    const-string v10, "pref_emoji_kitchen_data_versions_to_delete"

    .line 111
    .line 112
    invoke-virtual {v1, v10, v9}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    iget-object v1, p0, Lnun;->f:Lqhw;

    .line 116
    .line 117
    sget-object v9, Lntv;->a:Lntv;

    .line 118
    .line 119
    sget-object v10, Lxqg;->a:Lxqg;

    .line 120
    .line 121
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 122
    .line 123
    .line 124
    move-result-object v10

    .line 125
    invoke-virtual {v10}, Laawz;->O()V

    .line 126
    .line 127
    .line 128
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 129
    .line 130
    check-cast v11, Lxqg;

    .line 131
    .line 132
    iget v12, v11, Lxqg;->b:I

    .line 133
    .line 134
    or-int/2addr v12, v4

    .line 135
    iput v12, v11, Lxqg;->b:I

    .line 136
    .line 137
    iput v3, v11, Lxqg;->c:I

    .line 138
    .line 139
    invoke-virtual {v10}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast v11, Lxqg;

    .line 145
    .line 146
    iput v8, v11, Lxqg;->d:I

    .line 147
    .line 148
    iget v12, v11, Lxqg;->b:I

    .line 149
    .line 150
    or-int/2addr v12, v7

    .line 151
    iput v12, v11, Lxqg;->b:I

    .line 152
    .line 153
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 154
    .line 155
    .line 156
    move-result-object v10

    .line 157
    new-array v11, v4, [Ljava/lang/Object;

    .line 158
    .line 159
    aput-object v10, v11, v6

    .line 160
    .line 161
    invoke-interface {v1, v9, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    :cond_5
    sget-object v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 165
    .line 166
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 167
    .line 168
    .line 169
    move-result-object v3

    .line 170
    if-eqz v0, :cond_6

    .line 171
    .line 172
    move v0, v4

    .line 173
    goto :goto_3

    .line 174
    :cond_6
    move v0, v6

    .line 175
    :goto_3
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 180
    .line 181
    .line 182
    move-result-object v2

    .line 183
    iget-object v9, p1, Lnue;->c:Lwze;

    .line 184
    .line 185
    invoke-virtual {v9}, Lwze;->size()I

    .line 186
    .line 187
    .line 188
    move-result v9

    .line 189
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 190
    .line 191
    .line 192
    move-result-object v9

    .line 193
    iget-object v10, p1, Lnue;->d:Lxaf;

    .line 194
    .line 195
    invoke-virtual {v10}, Lxaf;->size()I

    .line 196
    .line 197
    .line 198
    move-result v10

    .line 199
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 200
    .line 201
    .line 202
    move-result-object v10

    .line 203
    iget-object v11, p1, Lnue;->e:Lxaf;

    .line 204
    .line 205
    invoke-virtual {v11}, Lxaf;->size()I

    .line 206
    .line 207
    .line 208
    move-result v11

    .line 209
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 210
    .line 211
    .line 212
    move-result-object v11

    .line 213
    iget-object p1, p1, Lnue;->f:Lxaf;

    .line 214
    .line 215
    invoke-virtual {p1}, Lxaf;->size()I

    .line 216
    .line 217
    .line 218
    move-result p1

    .line 219
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    const/4 v12, 0x6

    .line 224
    new-array v12, v12, [Ljava/lang/Object;

    .line 225
    .line 226
    aput-object v0, v12, v6

    .line 227
    .line 228
    aput-object v2, v12, v4

    .line 229
    .line 230
    aput-object v9, v12, v7

    .line 231
    .line 232
    const/4 v0, 0x3

    .line 233
    aput-object v10, v12, v0

    .line 234
    .line 235
    const/4 v0, 0x4

    .line 236
    aput-object v11, v12, v0

    .line 237
    .line 238
    aput-object p1, v12, v8

    .line 239
    .line 240
    const-string p1, "Activated database (dataVersion=%d, prevDataVersion=%d, closedPrevDb=%s, scheduledCleanup=%s, mappingSize=%d, ekAllowlist=%d, aeAllowlist=%d, contextualEkAllowlist=%d)."

    .line 241
    .line 242
    invoke-virtual {v1, p1, v5, v3, v12}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 243
    .line 244
    .line 245
    iget-object p1, p0, Lnun;->d:Landroid/content/Context;

    .line 246
    .line 247
    iget-object v0, p0, Lnun;->f:Lqhw;

    .line 248
    .line 249
    sget-object v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 250
    .line 251
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    check-cast v1, Lxhd;

    .line 256
    .line 257
    const-string v2, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker"

    .line 258
    .line 259
    const-string v3, "enqueueWork"

    .line 260
    .line 261
    const-string v5, "EmojiKitchenDataCleanupWorker.java"

    .line 262
    .line 263
    const/16 v7, 0xb2

    .line 264
    .line 265
    invoke-interface {v1, v2, v3, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 266
    .line 267
    .line 268
    move-result-object v1

    .line 269
    check-cast v1, Lxhd;

    .line 270
    .line 271
    const-string v2, "Scheduling emoji kitchen data cleanup work."

    .line 272
    .line 273
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    invoke-static {p1}, Ltsp;->g(Landroid/content/Context;)Ltsi;

    .line 277
    .line 278
    .line 279
    move-result-object v7

    .line 280
    sget-object v10, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->f:Lluk;

    .line 281
    .line 282
    new-instance v11, Lnuc;

    .line 283
    .line 284
    invoke-direct {v11, v0, v4}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 285
    .line 286
    .line 287
    new-instance v12, Lnuc;

    .line 288
    .line 289
    invoke-direct {v12, v0, v6}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 290
    .line 291
    .line 292
    const-string v8, "emoji_kitchen_data_cleanup_work"

    .line 293
    .line 294
    const/4 v9, 0x1

    .line 295
    invoke-interface/range {v7 .. v12}, Ltsi;->d(Ljava/lang/String;ILluk;Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 296
    .line 297
    .line 298
    monitor-exit p0

    .line 299
    return-void

    .line 300
    :goto_4
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 301
    throw p1

    .line 302
    :catchall_0
    move-exception v0

    .line 303
    move-object p1, v0

    .line 304
    goto :goto_4
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnun;->g:Lnul;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1, p2}, Lnul;->dump(Landroid/util/Printer;Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lnun;->a:Lnue;

    .line 9
    .line 10
    const-string p2, "--- begin EmojiKitchenDatabaseManager ---"

    .line 11
    .line 12
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    if-nez p0, :cond_1

    .line 16
    .line 17
    const-string p0, "emojiKitchenDataHolder is null."

    .line 18
    .line 19
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    goto/16 :goto_0

    .line 23
    .line 24
    :cond_1
    new-instance p2, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    const-string v0, "current version of emoji kitchen data = "

    .line 27
    .line 28
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget v0, p0, Lnue;->a:I

    .line 32
    .line 33
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget-object p2, p0, Lnue;->b:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 44
    .line 45
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p2

    .line 49
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    const-string v0, "emoji kitchen database is: "

    .line 54
    .line 55
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    const-string p2, "EmojiKitchenSchemas.SCHEMA_VERSION = 3"

    .line 63
    .line 64
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iget-object p2, p0, Lnue;->c:Lwze;

    .line 68
    .line 69
    invoke-virtual {p2}, Lwze;->size()I

    .line 70
    .line 71
    .line 72
    move-result p2

    .line 73
    new-instance v0, Ljava/lang/StringBuilder;

    .line 74
    .line 75
    const-string v1, "Size of emoji kitchen mapping = "

    .line 76
    .line 77
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    iget-object p2, p0, Lnue;->d:Lxaf;

    .line 91
    .line 92
    invoke-virtual {p2}, Lxaf;->size()I

    .line 93
    .line 94
    .line 95
    move-result p2

    .line 96
    new-instance v0, Ljava/lang/StringBuilder;

    .line 97
    .line 98
    const-string v1, "Size of emoji kitchen keyword allowlist = "

    .line 99
    .line 100
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p2

    .line 110
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    iget-object p2, p0, Lnue;->e:Lxaf;

    .line 114
    .line 115
    invoke-virtual {p2}, Lxaf;->size()I

    .line 116
    .line 117
    .line 118
    move-result p2

    .line 119
    new-instance v0, Ljava/lang/StringBuilder;

    .line 120
    .line 121
    const-string v1, "Size of animated emoji keyword allowlist = "

    .line 122
    .line 123
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p2

    .line 133
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    iget-object p0, p0, Lnue;->f:Lxaf;

    .line 137
    .line 138
    invoke-virtual {p0}, Lxaf;->size()I

    .line 139
    .line 140
    .line 141
    move-result p0

    .line 142
    new-instance p2, Ljava/lang/StringBuilder;

    .line 143
    .line 144
    const-string v0, "Size of contextual emoji kitchen keyword allowlist = "

    .line 145
    .line 146
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 150
    .line 151
    .line 152
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    :goto_0
    const-string p0, "--- end EmojiKitchenDatabaseManager ---"

    .line 160
    .line 161
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 165
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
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
