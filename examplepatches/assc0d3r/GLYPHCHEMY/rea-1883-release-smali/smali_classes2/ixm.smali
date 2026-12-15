.class public final Lixm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lixo;


# instance fields
.field public a:Ljava/io/File;

.field private b:Lnqu;

.field private c:Lixl;

.field private volatile d:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

.field private e:Z

.field private f:Z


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
    iput-boolean v0, p0, Lixm;->e:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lixm;->f:Z

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;
    .locals 0

    .line 1
    iget-object p0, p0, Lixm;->d:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Landroid/content/Context;)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lixm;->e:Z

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
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lixm;->f:Z

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Ljava/io/File;

    .line 16
    .line 17
    new-instance v2, Ljava/io/File;

    .line 18
    .line 19
    const-string v3, "personalization_filter"

    .line 20
    .line 21
    invoke-direct {v2, v0, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    const-string v0, "contacts.louds"

    .line 25
    .line 26
    invoke-direct {v1, v2, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Lixm;->a:Ljava/io/File;

    .line 30
    .line 31
    new-instance v0, Lixl;

    .line 32
    .line 33
    invoke-direct {v0, p0}, Lixl;-><init>(Lixm;)V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Lixm;->c:Lixl;

    .line 37
    .line 38
    invoke-static {p1}, Lnqu;->y(Landroid/content/Context;)Lnqu;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    iput-object p1, p0, Lixm;->b:Lnqu;

    .line 43
    .line 44
    iget-object v0, p0, Lixm;->c:Lixl;

    .line 45
    .line 46
    invoke-virtual {p1, v0}, Lnqt;->p(Lnqq;)V

    .line 47
    .line 48
    .line 49
    const/4 p1, 0x1

    .line 50
    iput-boolean p1, p0, Lixm;->e:Z

    .line 51
    .line 52
    monitor-exit p0

    .line 53
    :goto_0
    return-void

    .line 54
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 55
    throw p1

    .line 56
    :catchall_0
    move-exception p1

    .line 57
    goto :goto_1
.end method

.method public final declared-synchronized c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lixm;->f:Z

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    .line 9
    monitor-exit p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    :try_start_1
    iget-object v0, p0, Lixm;->d:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 12
    .line 13
    iput-object p1, p0, Lixm;->d:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 14
    .line 15
    if-eq v0, p1, :cond_1

    .line 16
    .line 17
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    .line 19
    .line 20
    :cond_1
    monitor-exit p0

    .line 21
    :goto_0
    return-void

    .line 22
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 23
    throw p1

    .line 24
    :catchall_0
    move-exception p1

    .line 25
    goto :goto_1
.end method

.method public final close()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    :try_start_0
    iput-boolean v0, p0, Lixm;->f:Z

    .line 4
    .line 5
    iget-boolean v0, p0, Lixm;->e:Z

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lixm;->d:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 11
    .line 12
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Lixm;->d:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 16
    .line 17
    monitor-exit p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object v0, p0, Lixm;->b:Lnqu;

    .line 20
    .line 21
    iget-object v2, p0, Lixm;->c:Lixl;

    .line 22
    .line 23
    invoke-virtual {v0, v2}, Lnqt;->r(Lnqq;)V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Lixm;->c:Lixl;

    .line 27
    .line 28
    iput-object v1, p0, Lixm;->b:Lnqu;

    .line 29
    .line 30
    iget-object v0, p0, Lixm;->d:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 31
    .line 32
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lixm;->d:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    iput-boolean v0, p0, Lixm;->e:Z

    .line 39
    .line 40
    monitor-exit p0

    .line 41
    :goto_0
    return-void

    .line 42
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    throw v0

    .line 44
    :catchall_0
    move-exception v0

    .line 45
    goto :goto_1
.end method
