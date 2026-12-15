.class public final Lkgo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkgi;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field private static volatile k:Lkgo;


# instance fields
.field public final d:Lfza;

.field public final e:Ljava/util/concurrent/Executor;

.field public final f:Lkgp;

.field public final g:Ljava/util/concurrent/atomic/AtomicReference;

.field public final h:Ljava/util/concurrent/atomic/AtomicInteger;

.field public final i:Ljava/util/concurrent/atomic/AtomicReference;

.field public final j:Ljava/util/Set;

.field private final l:Landroid/content/res/Resources;

.field private m:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/downloader/ThemeIndicesSuperpacksManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkgo;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "theme_indices_superpacks_manifest_url"

    .line 10
    .line 11
    const-string v1, "https://www.gstatic.com/android/keyboard/modelpack/theme_indices/201903111437/superpacks_manifest.json"

    .line 12
    .line 13
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lkgo;->b:Lomh;

    .line 18
    .line 19
    const-string v0, "theme_indices_superpacks_manifest_version"

    .line 20
    .line 21
    const-wide/16 v1, 0x1

    .line 22
    .line 23
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lkgo;->c:Lomh;

    .line 28
    .line 29
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 6

    .line 1
    sget v0, Lfyz;->a:I

    .line 2
    .line 3
    sget-object v0, Lfza;->b:Lnik;

    .line 4
    .line 5
    new-instance v1, Lfdr;

    .line 6
    .line 7
    const/16 v2, 0x9

    .line 8
    .line 9
    invoke-direct {v1, p1, v2}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lfza;

    .line 17
    .line 18
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    iget-object v1, v1, Lnqa;->d:Lycf;

    .line 23
    .line 24
    new-instance v2, Lkgp;

    .line 25
    .line 26
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 30
    .line 31
    .line 32
    new-instance v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 33
    .line 34
    const/4 v4, 0x0

    .line 35
    invoke-direct {v3, v4}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    iput-object v3, p0, Lkgo;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 39
    .line 40
    new-instance v3, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 41
    .line 42
    const/4 v5, -0x1

    .line 43
    invoke-direct {v3, v5}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 44
    .line 45
    .line 46
    iput-object v3, p0, Lkgo;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 47
    .line 48
    new-instance v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 49
    .line 50
    invoke-direct {v3, v4}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iput-object v3, p0, Lkgo;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 54
    .line 55
    new-instance v3, Ljava/util/IdentityHashMap;

    .line 56
    .line 57
    invoke-direct {v3}, Ljava/util/IdentityHashMap;-><init>()V

    .line 58
    .line 59
    .line 60
    invoke-static {v3}, Ljava/util/Collections;->newSetFromMap(Ljava/util/Map;)Ljava/util/Set;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    iput-object v3, p0, Lkgo;->j:Ljava/util/Set;

    .line 65
    .line 66
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    iput-object p1, p0, Lkgo;->l:Landroid/content/res/Resources;

    .line 71
    .line 72
    iput-object v0, p0, Lkgo;->d:Lfza;

    .line 73
    .line 74
    iput-object v1, p0, Lkgo;->e:Ljava/util/concurrent/Executor;

    .line 75
    .line 76
    iput-object v2, p0, Lkgo;->f:Lkgp;

    .line 77
    .line 78
    return-void
.end method

.method public static c(Landroid/content/Context;)Lkgo;
    .locals 5

    .line 1
    sget-object v0, Lkgo;->k:Lkgo;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lkgo;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lkgo;->k:Lkgo;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lkgo;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Lkgo;-><init>(Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, v0, Lkgo;->d:Lfza;

    .line 22
    .line 23
    const-string v2, "theme_indices"

    .line 24
    .line 25
    new-instance v3, Lfzs;

    .line 26
    .line 27
    invoke-direct {v3, v2}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    const/16 v2, 0x12c

    .line 31
    .line 32
    iput v2, v3, Lfzs;->e:I

    .line 33
    .line 34
    iput v2, v3, Lfzs;->f:I

    .line 35
    .line 36
    new-instance v2, Lfzt;

    .line 37
    .line 38
    invoke-direct {v2, v3}, Lfzt;-><init>(Lfzs;)V

    .line 39
    .line 40
    .line 41
    invoke-interface {p0, v2}, Lfza;->n(Lfzt;)V

    .line 42
    .line 43
    .line 44
    const-string v2, "theme_indices"

    .line 45
    .line 46
    invoke-interface {p0, v2}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    new-instance v2, Ljap;

    .line 51
    .line 52
    const/4 v3, 0x7

    .line 53
    invoke-direct {v2, v0, v3}, Ljap;-><init>(Lkgo;I)V

    .line 54
    .line 55
    .line 56
    iget-object v3, v0, Lkgo;->e:Ljava/util/concurrent/Executor;

    .line 57
    .line 58
    new-instance v4, Lybp;

    .line 59
    .line 60
    invoke-direct {v4, p0, v2}, Lybp;-><init>(Lycb;Lybn;)V

    .line 61
    .line 62
    .line 63
    invoke-interface {p0, v4, v3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 64
    .line 65
    .line 66
    sput-object v0, Lkgo;->k:Lkgo;

    .line 67
    .line 68
    :cond_0
    monitor-exit v1

    .line 69
    goto :goto_1

    .line 70
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 71
    throw p0

    .line 72
    :catchall_0
    move-exception p0

    .line 73
    goto :goto_0

    .line 74
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final a(Lkgh;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lkgo;->j:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    sget-object p1, Lkgo;->c:Lomh;

    .line 7
    .line 8
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Ljava/lang/Long;

    .line 13
    .line 14
    invoke-virtual {p1}, Ljava/lang/Long;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    iget-object v0, p0, Lkgo;->m:Lycb;

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object v0, p0, Lkgo;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-ne p1, v0, :cond_0

    .line 29
    .line 30
    new-instance p1, Lgqq;

    .line 31
    .line 32
    const/4 v0, 0x2

    .line 33
    invoke-direct {p1, p0, v0}, Lgqq;-><init>(Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Lkgo;->e:Ljava/util/concurrent/Executor;

    .line 37
    .line 38
    invoke-static {p1, v0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    new-instance v1, Lied;

    .line 43
    .line 44
    const/16 v2, 0x14

    .line 45
    .line 46
    invoke-direct {v1, p0, v2}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    invoke-static {p1, v1, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    goto :goto_0

    .line 54
    :cond_0
    new-instance v0, Lkgn;

    .line 55
    .line 56
    invoke-direct {v0, p0, p1}, Lkgn;-><init>(Lkgo;I)V

    .line 57
    .line 58
    .line 59
    iget-object v1, p0, Lkgo;->e:Ljava/util/concurrent/Executor;

    .line 60
    .line 61
    invoke-static {v0, v1}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    iput-object v0, p0, Lkgo;->m:Lycb;

    .line 66
    .line 67
    new-instance v2, Ljsf;

    .line 68
    .line 69
    const/4 v3, 0x3

    .line 70
    invoke-direct {v2, p0, p1, v3}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 71
    .line 72
    .line 73
    invoke-static {v0, v2, v1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    new-instance v0, Lied;

    .line 78
    .line 79
    const/16 v2, 0x12

    .line 80
    .line 81
    invoke-direct {v0, p0, v2}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    invoke-static {p1, v0, v1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    new-instance v0, Lied;

    .line 89
    .line 90
    const/16 v2, 0x13

    .line 91
    .line 92
    invoke-direct {v0, p0, v2}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    invoke-static {p1, v0, v1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    :goto_0
    new-instance v0, Ljap;

    .line 100
    .line 101
    const/16 v1, 0x8

    .line 102
    .line 103
    const/4 v2, 0x0

    .line 104
    invoke-direct {v0, p0, v1, v2}, Ljap;-><init>(Lkgo;I[B)V

    .line 105
    .line 106
    .line 107
    iget-object p0, p0, Lkgo;->e:Ljava/util/concurrent/Executor;

    .line 108
    .line 109
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 110
    .line 111
    .line 112
    return-void
.end method

.method public final b(Lkgh;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkgo;->j:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d()Lycb;
    .locals 1

    .line 1
    iget-object p0, p0, Lkgo;->d:Lfza;

    .line 2
    .line 3
    const-string v0, "theme_indices"

    .line 4
    .line 5
    invoke-interface {p0, v0}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final e()Lycb;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lkgo;->f()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lukc;->a:Lukc;

    .line 6
    .line 7
    new-instance v1, Labyt;

    .line 8
    .line 9
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    const-string v2, "device_locale"

    .line 13
    .line 14
    invoke-virtual {v1, v2, v0}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1}, Labyt;->e()Lukc;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    new-instance v1, Lkgm;

    .line 22
    .line 23
    iget-object v2, p0, Lkgo;->d:Lfza;

    .line 24
    .line 25
    invoke-interface {v2}, Lfza;->a()Lfyq;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    iget-object p0, p0, Lkgo;->f:Lkgp;

    .line 30
    .line 31
    invoke-direct {v1, v3, p0}, Lkgm;-><init>(Lfyq;Lkgp;)V

    .line 32
    .line 33
    .line 34
    const-string p0, "theme_indices"

    .line 35
    .line 36
    invoke-interface {v2, p0, v1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0
.end method

.method public final f()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lkgo;->l:Landroid/content/res/Resources;

    .line 2
    .line 3
    const v0, 0x7f1402be

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    const-string v0, "-"

    .line 11
    .line 12
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    const/4 v0, 0x1

    .line 19
    invoke-virtual {p0, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    :cond_0
    return-object p0
.end method
