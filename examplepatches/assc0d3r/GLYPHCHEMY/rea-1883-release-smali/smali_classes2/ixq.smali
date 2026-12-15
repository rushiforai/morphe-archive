.class public final Lixq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lixo;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public volatile b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

.field public c:Ljava/io/File;

.field public d:Ljava/io/File;

.field public e:[B

.field private f:Lqtv;

.field private g:Lixp;

.field private h:Z

.field private i:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/personalizationfilter/dataretriever/PersonalWordTracker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lixq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lixq;->h:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lixq;->i:Z

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;
    .locals 0

    .line 1
    iget-object p0, p0, Lixq;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Landroid/content/Context;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lixq;->h:Z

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
    iput-boolean v0, p0, Lixq;->i:Z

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
    const-string v2, "personalization_filter"

    .line 18
    .line 19
    invoke-direct {v1, v0, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    new-instance v0, Ljava/io/File;

    .line 23
    .line 24
    const-string v2, "personal_words.louds"

    .line 25
    .line 26
    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lixq;->c:Ljava/io/File;

    .line 30
    .line 31
    new-instance v0, Ljava/io/File;

    .line 32
    .line 33
    const-string v2, "personal_words.louds.meta"

    .line 34
    .line 35
    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iput-object v0, p0, Lixq;->d:Ljava/io/File;

    .line 39
    .line 40
    new-instance v0, Lixp;

    .line 41
    .line 42
    invoke-direct {v0, p0}, Lixp;-><init>(Lixq;)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lixq;->g:Lixp;

    .line 46
    .line 47
    invoke-static {p1}, Lqtv;->D(Landroid/content/Context;)Lqtv;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    iput-object p1, p0, Lixq;->f:Lqtv;

    .line 52
    .line 53
    iget-object v0, p0, Lixq;->g:Lixp;

    .line 54
    .line 55
    invoke-virtual {p1, v0}, Lnqt;->p(Lnqq;)V

    .line 56
    .line 57
    .line 58
    const/4 p1, 0x1

    .line 59
    iput-boolean p1, p0, Lixq;->h:Z

    .line 60
    .line 61
    monitor-exit p0

    .line 62
    :goto_0
    return-void

    .line 63
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    throw p1

    .line 65
    :catchall_0
    move-exception p1

    .line 66
    goto :goto_1
.end method

.method public final declared-synchronized c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lixq;->i:Z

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
    iget-object v0, p0, Lixq;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 12
    .line 13
    iput-object p1, p0, Lixq;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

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
    iput-boolean v0, p0, Lixq;->i:Z

    .line 4
    .line 5
    iget-boolean v0, p0, Lixq;->h:Z

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lixq;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 11
    .line 12
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Lixq;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 16
    .line 17
    iput-object v1, p0, Lixq;->e:[B

    .line 18
    .line 19
    monitor-exit p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v0, p0, Lixq;->f:Lqtv;

    .line 22
    .line 23
    iget-object v2, p0, Lixq;->g:Lixp;

    .line 24
    .line 25
    invoke-virtual {v0, v2}, Lnqt;->r(Lnqq;)V

    .line 26
    .line 27
    .line 28
    iput-object v1, p0, Lixq;->g:Lixp;

    .line 29
    .line 30
    iput-object v1, p0, Lixq;->f:Lqtv;

    .line 31
    .line 32
    iget-object v0, p0, Lixq;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 33
    .line 34
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 35
    .line 36
    .line 37
    iput-object v1, p0, Lixq;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 38
    .line 39
    iput-object v1, p0, Lixq;->e:[B

    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    iput-boolean v0, p0, Lixq;->h:Z

    .line 43
    .line 44
    monitor-exit p0

    .line 45
    :goto_0
    return-void

    .line 46
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    throw v0

    .line 48
    :catchall_0
    move-exception v0

    .line 49
    goto :goto_1
.end method
