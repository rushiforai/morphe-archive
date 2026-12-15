.class public final Ljzq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/util/regex/Pattern;

.field private static g:Ljzq;


# instance fields
.field public final c:Ljava/lang/String;

.field public final d:Lfza;

.field public final e:Ljava/util/concurrent/ExecutorService;

.field public volatile f:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/spellchecker/superpacks/SpellCheckerSuperpacksManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljzq;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "_([0-9]+).json"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Ljzq;->b:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/ExecutorService;Lfza;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Ljzq;->f:Z

    .line 6
    .line 7
    const-string v0, "spell_checker"

    .line 8
    .line 9
    iput-object v0, p0, Ljzq;->c:Ljava/lang/String;

    .line 10
    .line 11
    iput-object p1, p0, Ljzq;->e:Ljava/util/concurrent/ExecutorService;

    .line 12
    .line 13
    iput-object p2, p0, Ljzq;->d:Lfza;

    .line 14
    .line 15
    return-void
.end method

.method public static declared-synchronized a(Landroid/content/Context;)Ljzq;
    .locals 3

    .line 1
    const-class v0, Ljzq;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Ljzq;->g:Ljzq;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    new-instance v1, Ljzq;

    .line 9
    .line 10
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 15
    .line 16
    invoke-static {p0}, Lfyz;->a(Landroid/content/Context;)Lfza;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-direct {v1, v2, p0}, Ljzq;-><init>(Ljava/util/concurrent/ExecutorService;Lfza;)V

    .line 21
    .line 22
    .line 23
    sput-object v1, Ljzq;->g:Ljzq;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    :cond_0
    monitor-exit v0

    .line 26
    return-object v1

    .line 27
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    throw p0

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    goto :goto_0
.end method


# virtual methods
.method public final b()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Ljzq;->f:Z

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Ljzq;->d:Lfza;

    .line 7
    .line 8
    iget-object v1, p0, Ljzq;->c:Ljava/lang/String;

    .line 9
    .line 10
    new-instance v2, Lfzs;

    .line 11
    .line 12
    invoke-direct {v2, v1}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    const/16 v1, 0x12c

    .line 16
    .line 17
    iput v1, v2, Lfzs;->e:I

    .line 18
    .line 19
    iput v1, v2, Lfzs;->f:I

    .line 20
    .line 21
    new-instance v1, Lfzt;

    .line 22
    .line 23
    invoke-direct {v1, v2}, Lfzt;-><init>(Lfzs;)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v0, v1}, Lfza;->n(Lfzt;)V

    .line 27
    .line 28
    .line 29
    const/4 v0, 0x1

    .line 30
    iput-boolean v0, p0, Ljzq;->f:Z

    .line 31
    .line 32
    :cond_0
    monitor-exit p0

    .line 33
    return-void

    .line 34
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    throw v0

    .line 36
    :catchall_0
    move-exception v0

    .line 37
    goto :goto_0
.end method
