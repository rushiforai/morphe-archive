.class public final Liee;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomj;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static volatile d:Z

.field private static final g:[Lomh;

.field private static volatile h:Liee;


# instance fields
.field public final e:Lfza;

.field public final f:Ljava/util/concurrent/atomic/AtomicReference;

.field private final i:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/keycorrection/KeyCorrectionTfliteModelSuperpacksManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liee;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "key_correction_tflite_model_superpacks_manifest_url"

    .line 10
    .line 11
    const-string v1, ""

    .line 12
    .line 13
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Liee;->b:Lomh;

    .line 18
    .line 19
    const-string v1, "key_correction_tflite_model_superpacks_manifest_version"

    .line 20
    .line 21
    const-wide/32 v2, 0x7867b331

    .line 22
    .line 23
    .line 24
    invoke-static {v1, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    sput-object v1, Liee;->c:Lomh;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    sput-boolean v2, Liee;->d:Z

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    new-array v3, v3, [Lomh;

    .line 35
    .line 36
    aput-object v0, v3, v2

    .line 37
    .line 38
    const/4 v0, 0x1

    .line 39
    aput-object v1, v3, v0

    .line 40
    .line 41
    sput-object v3, Liee;->g:[Lomh;

    .line 42
    .line 43
    return-void
.end method

.method private constructor <init>(Lfza;Ljava/util/concurrent/Executor;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    sget-object v1, Lfza;->a:Lfyv;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    iput-object p1, p0, Liee;->e:Lfza;

    .line 14
    .line 15
    iput-object p2, p0, Liee;->i:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    new-instance p0, Lfzs;

    .line 18
    .line 19
    const-string p2, "kc_tflite_model"

    .line 20
    .line 21
    invoke-direct {p0, p2}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    const/16 p2, 0x12c

    .line 25
    .line 26
    iput p2, p0, Lfzs;->e:I

    .line 27
    .line 28
    iput p2, p0, Lfzs;->f:I

    .line 29
    .line 30
    new-instance p2, Lfzt;

    .line 31
    .line 32
    invoke-direct {p2, p0}, Lfzt;-><init>(Lfzs;)V

    .line 33
    .line 34
    .line 35
    invoke-interface {p1, p2}, Lfza;->n(Lfzt;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public static b(Landroid/content/Context;)Liee;
    .locals 5

    .line 1
    sget-object v0, Liee;->h:Liee;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Liee;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Liee;->h:Liee;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    new-instance v0, Liee;

    .line 17
    .line 18
    sget v2, Lfyz;->a:I

    .line 19
    .line 20
    sget-object v2, Lfza;->b:Lnik;

    .line 21
    .line 22
    new-instance v3, Lfdr;

    .line 23
    .line 24
    const/16 v4, 0x9

    .line 25
    .line 26
    invoke-direct {v3, p0, v4}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lfza;

    .line 34
    .line 35
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 40
    .line 41
    invoke-direct {v0, p0, v2}, Liee;-><init>(Lfza;Ljava/util/concurrent/Executor;)V

    .line 42
    .line 43
    .line 44
    sget-object p0, Liee;->g:[Lomh;

    .line 45
    .line 46
    sget-object v2, Lomk;->a:Lomh;

    .line 47
    .line 48
    sget-object v2, Lomq;->a:Lomq;

    .line 49
    .line 50
    invoke-virtual {v2, v0, p0}, Lomq;->o(Lomj;[Lomh;)V

    .line 51
    .line 52
    .line 53
    sput-object v0, Liee;->h:Liee;

    .line 54
    .line 55
    :cond_0
    monitor-exit v1

    .line 56
    goto :goto_1

    .line 57
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 58
    throw p0

    .line 59
    :catchall_0
    move-exception p0

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    :goto_1
    return-object v0
.end method

.method public static final k(Ljava/io/File;)Ljava/lang/String;
    .locals 4

    .line 1
    invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    :goto_0
    array-length v2, p0

    .line 10
    if-ge v1, v2, :cond_1

    .line 11
    .line 12
    aget-object v2, p0, v1

    .line 13
    .line 14
    invoke-virtual {v2}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const-string v3, ".tflite"

    .line 19
    .line 20
    invoke-virtual {v2, v3}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-eqz v3, :cond_0

    .line 25
    .line 26
    move-object v0, v2

    .line 27
    goto :goto_1

    .line 28
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    :goto_1
    return-object v0
.end method

.method private static l(Lfyv;Ljava/lang/String;)Ljava/io/File;
    .locals 9

    .line 1
    invoke-virtual {p0}, Lfyv;->h()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const/4 v1, 0x0

    .line 10
    move-object v2, v1

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-eqz v3, :cond_3

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    check-cast v3, Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {p0, v3}, Lfyv;->e(Ljava/lang/String;)Lulo;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-virtual {v4}, Lulo;->n()Lukc;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    const-string v5, "label"

    .line 32
    .line 33
    invoke-virtual {v4, v5, v1}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    if-nez v4, :cond_0

    .line 38
    .line 39
    invoke-virtual {p0}, Lfyv;->a()I

    .line 40
    .line 41
    .line 42
    move-result v5

    .line 43
    const/4 v6, 0x1

    .line 44
    if-ne v5, v6, :cond_0

    .line 45
    .line 46
    const-string v4, "tflite-kc"

    .line 47
    .line 48
    :cond_0
    invoke-virtual {p1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    if-eqz v4, :cond_2

    .line 53
    .line 54
    if-eqz v2, :cond_1

    .line 55
    .line 56
    sget-object v4, Liee;->a:Lxhg;

    .line 57
    .line 58
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    check-cast v4, Lxhd;

    .line 63
    .line 64
    const/16 v5, 0xc8

    .line 65
    .line 66
    const-string v6, "KeyCorrectionTfliteModelSuperpacksManager.java"

    .line 67
    .line 68
    const-string v7, "com/google/android/apps/inputmethod/libs/keycorrection/KeyCorrectionTfliteModelSuperpacksManager"

    .line 69
    .line 70
    const-string v8, "getFileByLabel"

    .line 71
    .line 72
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    check-cast v4, Lxhd;

    .line 77
    .line 78
    const-string v5, "Packs %s and %s both have label %s"

    .line 79
    .line 80
    invoke-interface {v4, v5, v2, v3, p1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v3, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    if-gez v4, :cond_2

    .line 88
    .line 89
    :cond_1
    move-object v2, v3

    .line 90
    :cond_2
    goto :goto_0

    .line 91
    :cond_3
    if-eqz v2, :cond_4

    .line 92
    .line 93
    invoke-virtual {p0, v2}, Lfyv;->f(Ljava/lang/String;)Ljava/io/File;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    :cond_4
    return-object v1
.end method


# virtual methods
.method public final c()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lfyv;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    const-string p0, "tflite-kc-backspace"

    .line 17
    .line 18
    invoke-static {v0, p0}, Liee;->l(Lfyv;Ljava/lang/String;)Ljava/io/File;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-eqz p0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-static {p0}, Liee;->k(Ljava/io/File;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    invoke-virtual {p0}, Liee;->j()V

    .line 41
    .line 42
    .line 43
    :cond_2
    :goto_0
    return-object v2
.end method

.method public final d()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lfyv;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    const-string p0, "tflite-kc-common-key"

    .line 17
    .line 18
    invoke-static {v0, p0}, Liee;->l(Lfyv;Ljava/lang/String;)Ljava/io/File;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-eqz p0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-static {p0}, Liee;->k(Ljava/io/File;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    invoke-virtual {p0}, Liee;->j()V

    .line 41
    .line 42
    .line 43
    :cond_2
    :goto_0
    return-object v2
.end method

.method public final e()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lfyv;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    const-string p0, "tflite-kc"

    .line 17
    .line 18
    invoke-static {v0, p0}, Liee;->l(Lfyv;Ljava/lang/String;)Ljava/io/File;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-eqz p0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-static {p0}, Liee;->k(Ljava/io/File;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    invoke-virtual {p0}, Liee;->j()V

    .line 41
    .line 42
    .line 43
    :cond_2
    :goto_0
    return-object v2
.end method

.method public final f()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lfyv;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    const-string p0, "tflite-kc-punctuation"

    .line 17
    .line 18
    invoke-static {v0, p0}, Liee;->l(Lfyv;Ljava/lang/String;)Ljava/io/File;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-eqz p0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-static {p0}, Liee;->k(Ljava/io/File;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    invoke-virtual {p0}, Liee;->j()V

    .line 41
    .line 42
    .line 43
    :cond_2
    :goto_0
    return-object v2
.end method

.method public final g()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lfyv;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    const-string p0, "tflite-kc-punctuation-spacebar"

    .line 17
    .line 18
    invoke-static {v0, p0}, Liee;->l(Lfyv;Ljava/lang/String;)Ljava/io/File;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-eqz p0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-static {p0}, Liee;->k(Ljava/io/File;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    invoke-virtual {p0}, Liee;->j()V

    .line 41
    .line 42
    .line 43
    :cond_2
    :goto_0
    return-object v2
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Liee;->j()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final h(Ljava/lang/String;)Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lfyv;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_5

    .line 15
    .line 16
    invoke-virtual {v0}, Lfyv;->h()Ljava/util/Set;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    move-object v1, v2

    .line 25
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-eqz v3, :cond_2

    .line 30
    .line 31
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Ljava/lang/String;

    .line 36
    .line 37
    invoke-virtual {v3, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_1

    .line 42
    .line 43
    if-eqz v1, :cond_0

    .line 44
    .line 45
    invoke-virtual {v3, v1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    if-gez v4, :cond_1

    .line 50
    .line 51
    :cond_0
    move-object v1, v3

    .line 52
    :cond_1
    goto :goto_0

    .line 53
    :cond_2
    if-nez v1, :cond_3

    .line 54
    .line 55
    move-object p0, v2

    .line 56
    goto :goto_1

    .line 57
    :cond_3
    invoke-virtual {v0, v1}, Lfyv;->f(Ljava/lang/String;)Ljava/io/File;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    :goto_1
    if-eqz p0, :cond_6

    .line 62
    .line 63
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 64
    .line 65
    .line 66
    move-result p1

    .line 67
    if-eqz p1, :cond_4

    .line 68
    .line 69
    invoke-static {p0}, Liee;->k(Ljava/io/File;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    goto :goto_2

    .line 74
    :cond_4
    invoke-virtual {p0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    goto :goto_2

    .line 79
    :cond_5
    invoke-virtual {p0}, Liee;->j()V

    .line 80
    .line 81
    .line 82
    :cond_6
    :goto_2
    return-object v2
.end method

.method public final i()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lfyv;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfyv;->i()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    const-string p0, "tflite-kc-space"

    .line 17
    .line 18
    invoke-static {v0, p0}, Liee;->l(Lfyv;Ljava/lang/String;)Ljava/io/File;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-eqz p0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-static {p0}, Liee;->k(Ljava/io/File;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    invoke-virtual {p0}, Liee;->j()V

    .line 41
    .line 42
    .line 43
    :cond_2
    :goto_0
    return-object v2
.end method

.method final j()V
    .locals 6

    .line 1
    invoke-static {}, Lukh;->j()Lukg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Liee;->b:Lomh;

    .line 6
    .line 7
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Ljava/lang/String;

    .line 12
    .line 13
    iput-object v1, v0, Lukg;->a:Ljava/lang/String;

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    invoke-virtual {v0, v1}, Lukg;->d(I)V

    .line 17
    .line 18
    .line 19
    const/4 v2, 0x2

    .line 20
    invoke-virtual {v0, v2}, Lukg;->g(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Lukg;->a()Lukh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget-object v2, Liee;->c:Lomh;

    .line 28
    .line 29
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Ljava/lang/Long;

    .line 34
    .line 35
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    iget-object v3, p0, Liee;->e:Lfza;

    .line 40
    .line 41
    const-string v4, "kc_tflite_model"

    .line 42
    .line 43
    invoke-interface {v3, v4, v2, v0}, Lfza;->i(Ljava/lang/String;ILukh;)Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    new-instance v2, Lied;

    .line 52
    .line 53
    invoke-direct {v2, p0, v1}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    iget-object v1, p0, Liee;->i:Ljava/util/concurrent/Executor;

    .line 57
    .line 58
    invoke-virtual {v0, v2, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    new-instance v2, Lied;

    .line 63
    .line 64
    const/4 v3, 0x0

    .line 65
    invoke-direct {v2, p0, v3}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0, v2, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    new-instance v2, Lorv;

    .line 73
    .line 74
    invoke-direct {v2}, Lorv;-><init>()V

    .line 75
    .line 76
    .line 77
    new-instance v4, Lhiz;

    .line 78
    .line 79
    const/16 v5, 0xf

    .line 80
    .line 81
    invoke-direct {v4, p0, v5}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v2, v4}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 85
    .line 86
    .line 87
    new-instance p0, Liec;

    .line 88
    .line 89
    invoke-direct {p0, v3}, Liec;-><init>(I)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v2, p0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 93
    .line 94
    .line 95
    iput-object v1, v2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 96
    .line 97
    invoke-virtual {v2}, Lorv;->a()Lorh;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    invoke-virtual {v0, p0}, Lorm;->E(Lorh;)V

    .line 102
    .line 103
    .line 104
    return-void
.end method
