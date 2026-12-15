.class public final Lixt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lixo;


# instance fields
.field private a:Z

.field private volatile b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

.field private c:Lppr;

.field private d:Lixs;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lixt;->a:Z

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a()Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;
    .locals 0

    .line 1
    iget-object p0, p0, Lixt;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Landroid/content/Context;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lixt;->a:Z

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object v0, Lqge;->f:Lqge;

    .line 9
    .line 10
    invoke-static {p1, v0}, Lppr;->a(Landroid/content/Context;Lqge;)Lppr;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, p0, Lixt;->c:Lppr;

    .line 15
    .line 16
    new-instance v0, Lixs;

    .line 17
    .line 18
    invoke-direct {v0, p0, p1}, Lixs;-><init>(Lixt;Lppr;)V

    .line 19
    .line 20
    .line 21
    iput-object v0, p0, Lixt;->d:Lixs;

    .line 22
    .line 23
    iget-object p1, p0, Lixt;->c:Lppr;

    .line 24
    .line 25
    iget-object p1, p1, Lppr;->b:Ljava/util/Set;

    .line 26
    .line 27
    monitor-enter p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 28
    :try_start_1
    invoke-interface {p1, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    const/4 p1, 0x1

    .line 33
    :try_start_2
    iput-boolean p1, p0, Lixt;->a:Z

    .line 34
    .line 35
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 36
    :goto_0
    return-void

    .line 37
    :goto_1
    :try_start_3
    monitor-exit p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 38
    :try_start_4
    throw v0

    .line 39
    :catchall_0
    move-exception v0

    .line 40
    goto :goto_1

    .line 41
    :goto_2
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 42
    throw p1

    .line 43
    :catchall_1
    move-exception p1

    .line 44
    goto :goto_2
.end method

.method public final c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lixt;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 2
    .line 3
    iput-object p1, p0, Lixt;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 4
    .line 5
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final close()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lixt;->a:Z

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lixt;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 8
    .line 9
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lixt;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 13
    .line 14
    monitor-exit p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object v0, p0, Lixt;->c:Lppr;

    .line 17
    .line 18
    iget-object v2, p0, Lixt;->d:Lixs;

    .line 19
    .line 20
    iget-object v0, v0, Lppr;->b:Ljava/util/Set;

    .line 21
    .line 22
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 23
    :try_start_1
    invoke-interface {v0, v2}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 27
    :try_start_2
    iput-object v1, p0, Lixt;->d:Lixs;

    .line 28
    .line 29
    iput-object v1, p0, Lixt;->c:Lppr;

    .line 30
    .line 31
    iget-object v0, p0, Lixt;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 32
    .line 33
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 34
    .line 35
    .line 36
    iput-object v1, p0, Lixt;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    iput-boolean v0, p0, Lixt;->a:Z

    .line 40
    .line 41
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 42
    :goto_0
    return-void

    .line 43
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 44
    :try_start_4
    throw v1

    .line 45
    :catchall_0
    move-exception v1

    .line 46
    goto :goto_1

    .line 47
    :goto_2
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 48
    throw v0

    .line 49
    :catchall_1
    move-exception v0

    .line 50
    goto :goto_2
.end method
