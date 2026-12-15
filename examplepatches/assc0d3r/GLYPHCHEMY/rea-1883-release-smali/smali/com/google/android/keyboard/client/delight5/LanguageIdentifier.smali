.class public Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgdx;


# static fields
.field public static final HINGLISH_MODEL_TYPE:I = 0x2

.field public static final POD_MODEL_TYPE:I = 0x1

.field public static final TAG:Ljava/lang/String; = "LanguageIdentifier"

.field private static final logger:Lxhg;


# instance fields
.field private volatile closed:Z

.field private final loadLock:Ljava/lang/Object;

.field private volatile modelLoaded:Z

.field private modelType:I

.field private modelVersion:I

.field private final nativePointer:Lnjw;

.field private final protoUtils:Lrcp;

.field private final superpacksManager:Lgdz;

.field private unloadCount:I


# direct methods
.method public static synthetic $r8$lambda$u0DjfhzKtpPTMG0TAGruEi7WDRE(J)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->releaseLanguageIdentifierNative(J)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/keyboard/client/delight5/LanguageIdentifier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->logger:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x1

    .line 59
    invoke-direct {p0, p1, v0}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;-><init>(Landroid/content/Context;Z)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;I)V
    .locals 6

    .line 57
    new-instance v3, Lrcp;

    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Lgdz;->d(Landroid/content/Context;)Lgdz;

    move-result-object v4

    const/4 v5, 0x1

    move-object v0, p0

    move-object v1, p1

    move v2, p2

    .line 58
    invoke-direct/range {v0 .. v5}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;-><init>(Landroid/content/Context;ILrcp;Lgdz;Z)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;ILrcp;Lgdz;Z)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->loadLock:Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelType:I

    .line 13
    .line 14
    const/4 v1, -0x1

    .line 15
    iput v1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelVersion:I

    .line 16
    .line 17
    iput-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelLoaded:Z

    .line 18
    .line 19
    iput v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->unloadCount:I

    .line 20
    .line 21
    iput-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->closed:Z

    .line 22
    .line 23
    iput-object p3, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->protoUtils:Lrcp;

    .line 24
    .line 25
    iput-object p4, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->superpacksManager:Lgdz;

    .line 26
    .line 27
    sget-object p3, Lgcg;->b:Lgcg;

    .line 28
    .line 29
    invoke-virtual {p3, p1}, Lgcg;->b(Landroid/content/Context;)Ljava/io/File;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/JniUtil;->loadLibrary(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    iput p2, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelType:I

    .line 41
    .line 42
    new-instance p1, Lnjw;

    .line 43
    .line 44
    new-instance p2, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier$$ExternalSyntheticLambda0;

    .line 45
    .line 46
    invoke-direct {p2}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier$$ExternalSyntheticLambda0;-><init>()V

    .line 47
    .line 48
    .line 49
    const-wide/16 p3, 0x0

    .line 50
    .line 51
    invoke-direct {p1, p2, p3, p4, p5}, Lnjw;-><init>(Lnjx;JZ)V

    .line 52
    .line 53
    .line 54
    iput-object p1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 55
    .line 56
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Z)V
    .locals 6

    .line 60
    new-instance v3, Lrcp;

    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Lgdz;->d(Landroid/content/Context;)Lgdz;

    move-result-object v4

    const/4 v2, 0x1

    move-object v0, p0

    move-object v1, p1

    move v5, p2

    .line 61
    invoke-direct/range {v0 .. v5}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;-><init>(Landroid/content/Context;ILrcp;Lgdz;Z)V

    return-void
.end method

.method private static native createLanguageIdentifierNative([B)J
.end method

.method private static native identifyLanguageNative([BJ)[B
.end method

.method private static native identifyLanguagesNative([BJ)[B
.end method

.method private static native releaseLanguageIdentifierNative(J)V
.end method

.method private static native setLanguageFilterNative([BJ)V
.end method


# virtual methods
.method public declared-synchronized close()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->unloadCount:I

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    add-int/2addr v0, v1

    .line 6
    iput v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->unloadCount:I

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelLoaded:Z

    .line 10
    .line 11
    const/4 v0, -0x1

    .line 12
    iput v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelVersion:I

    .line 13
    .line 14
    iget-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->closed:Z

    .line 15
    .line 16
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    invoke-virtual {v2}, Lnjw;->close()V

    .line 21
    .line 22
    .line 23
    iput-boolean v1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->closed:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    monitor-exit p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const-wide/16 v0, 0x0

    .line 28
    .line 29
    :try_start_1
    invoke-virtual {v2, v0, v1}, Lnjw;->b(J)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    .line 31
    .line 32
    monitor-exit p0

    .line 33
    :goto_0
    return-void

    .line 34
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 35
    throw v0

    .line 36
    :catchall_0
    move-exception v0

    .line 37
    goto :goto_1
.end method

.method public declared-synchronized getCurrentModelVersion()I
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelVersion:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public declared-synchronized identifyLanguage(Lzfh;)Lzfu;
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 3
    .line 4
    invoke-virtual {v0}, Lnjw;->a()J

    .line 5
    .line 6
    .line 7
    move-result-wide v0

    .line 8
    const-wide/16 v2, 0x0

    .line 9
    .line 10
    cmp-long v2, v0, v2

    .line 11
    .line 12
    if-nez v2, :cond_0

    .line 13
    .line 14
    sget-object p1, Lzfu;->a:Lzfu;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    monitor-exit p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    :try_start_1
    sget-object v2, Lzft;->a:Lzft;

    .line 19
    .line 20
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v3, Lzft;

    .line 30
    .line 31
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    iput-object p1, v3, Lzft;->c:Lzfh;

    .line 35
    .line 36
    iget p1, v3, Lzft;->b:I

    .line 37
    .line 38
    or-int/lit8 p1, p1, 0x1

    .line 39
    .line 40
    iput p1, v3, Lzft;->b:I

    .line 41
    .line 42
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Lzft;

    .line 47
    .line 48
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->protoUtils:Lrcp;

    .line 49
    .line 50
    invoke-virtual {v2, p1}, Lrcp;->b(Laayi;)[B

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    if-nez p1, :cond_1

    .line 55
    .line 56
    sget-object p1, Lzfu;->a:Lzfu;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 57
    .line 58
    monitor-exit p0

    .line 59
    goto :goto_0

    .line 60
    :cond_1
    :try_start_2
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->protoUtils:Lrcp;

    .line 61
    .line 62
    sget-object v3, Lzfu;->a:Lzfu;

    .line 63
    .line 64
    const-class v3, Lzfu;

    .line 65
    .line 66
    invoke-static {v3}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    invoke-static {p1, v0, v1}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->identifyLanguageNative([BJ)[B

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-virtual {v2, v3, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    check-cast p1, Lzfu;

    .line 79
    .line 80
    if-nez p1, :cond_2

    .line 81
    .line 82
    sget-object p1, Lzfu;->a:Lzfu;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 83
    .line 84
    :cond_2
    monitor-exit p0

    .line 85
    :goto_0
    return-object p1

    .line 86
    :goto_1
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 87
    throw p1

    .line 88
    :catchall_0
    move-exception p1

    .line 89
    goto :goto_1
.end method

.method public declared-synchronized identifyLanguages(Ljava/lang/String;)Lzfu;
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 3
    .line 4
    invoke-virtual {v0}, Lnjw;->a()J

    .line 5
    .line 6
    .line 7
    move-result-wide v0

    .line 8
    const-wide/16 v2, 0x0

    .line 9
    .line 10
    cmp-long v2, v0, v2

    .line 11
    .line 12
    if-nez v2, :cond_0

    .line 13
    .line 14
    sget-object p1, Lzfu;->a:Lzfu;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    monitor-exit p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    :try_start_1
    sget-object v2, Lzft;->a:Lzft;

    .line 19
    .line 20
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v3, Lzft;

    .line 30
    .line 31
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    iget v4, v3, Lzft;->b:I

    .line 35
    .line 36
    or-int/lit8 v4, v4, 0x2

    .line 37
    .line 38
    iput v4, v3, Lzft;->b:I

    .line 39
    .line 40
    iput-object p1, v3, Lzft;->d:Ljava/lang/String;

    .line 41
    .line 42
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Lzft;

    .line 47
    .line 48
    invoke-virtual {p1}, Laavp;->j()[B

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->protoUtils:Lrcp;

    .line 53
    .line 54
    sget-object v3, Lzfu;->a:Lzfu;

    .line 55
    .line 56
    const-class v3, Lzfu;

    .line 57
    .line 58
    invoke-static {v3}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    invoke-static {p1, v0, v1}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->identifyLanguagesNative([BJ)[B

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    invoke-virtual {v2, v3, p1}, Lrcp;->a(Laayo;[B)Laayi;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    check-cast p1, Lzfu;

    .line 71
    .line 72
    if-nez p1, :cond_1

    .line 73
    .line 74
    sget-object p1, Lzfu;->a:Lzfu;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 75
    .line 76
    :cond_1
    monitor-exit p0

    .line 77
    :goto_0
    return-object p1

    .line 78
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 79
    throw p1

    .line 80
    :catchall_0
    move-exception p1

    .line 81
    goto :goto_1
.end method

.method public declared-synchronized identifyLanguagesAndGetMap(Ljava/lang/String;)Ljava/util/Map;
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 3
    .line 4
    invoke-virtual {v0}, Lnjw;->d()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    new-instance p1, Lazo;

    .line 11
    .line 12
    invoke-direct {p1}, Lazo;-><init>()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    monitor-exit p0

    .line 16
    goto :goto_1

    .line 17
    :cond_0
    :try_start_1
    invoke-virtual {p0, p1}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->identifyLanguages(Ljava/lang/String;)Lzfu;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iget-object p1, p1, Lzfu;->b:Lzfv;

    .line 22
    .line 23
    if-nez p1, :cond_1

    .line 24
    .line 25
    sget-object p1, Lzfv;->a:Lzfv;

    .line 26
    .line 27
    :cond_1
    new-instance v0, Lazo;

    .line 28
    .line 29
    invoke-direct {v0}, Lazo;-><init>()V

    .line 30
    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    :goto_0
    iget-object v2, p1, Lzfv;->b:Laaxu;

    .line 34
    .line 35
    invoke-interface {v2}, Laaxu;->size()I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-ge v1, v2, :cond_2

    .line 40
    .line 41
    iget-object v2, p1, Lzfv;->b:Laaxu;

    .line 42
    .line 43
    invoke-interface {v2, v1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    check-cast v2, Ljava/lang/String;

    .line 48
    .line 49
    iget-object v3, p1, Lzfv;->c:Laaxk;

    .line 50
    .line 51
    invoke-interface {v3, v1}, Laaxk;->d(I)F

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    invoke-interface {v0, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 60
    .line 61
    .line 62
    add-int/lit8 v1, v1, 0x1

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    monitor-exit p0

    .line 66
    move-object p1, v0

    .line 67
    :goto_1
    return-object p1

    .line 68
    :goto_2
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 69
    throw p1

    .line 70
    :catchall_0
    move-exception p1

    .line 71
    goto :goto_2
.end method

.method public isLanguageIdentifierLoaded()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->closed:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelLoaded:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 10
    .line 11
    invoke-virtual {p0}, Lnjw;->c()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public loadLanguageIdentifier()Z
    .locals 1

    const/4 v0, 0x0

    .line 285
    invoke-virtual {p0, v0}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->loadLanguageIdentifier(Z)Z

    move-result p0

    return p0
.end method

.method public loadLanguageIdentifier(Z)Z
    .locals 11

    .line 1
    const-string v0, "LanguageIdentifier.loadLanguageIdentifier"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->closed:Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-nez v0, :cond_a

    .line 10
    .line 11
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->loadLock:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 14
    :try_start_1
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->superpacksManager:Lgdz;

    .line 15
    .line 16
    iget v3, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelType:I

    .line 17
    .line 18
    const-string v4, "pod_langid_model"

    .line 19
    .line 20
    const-string v5, "hinglish_langid_model"

    .line 21
    .line 22
    const/4 v6, 0x1

    .line 23
    if-eq v3, v6, :cond_0

    .line 24
    .line 25
    move-object v4, v5

    .line 26
    :cond_0
    invoke-virtual {v2, v4, p1}, Lgdz;->f(Ljava/lang/String;Z)Ljava/io/File;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    const/4 v3, 0x0

    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    invoke-virtual {v2}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    move-object v2, v3

    .line 39
    :goto_0
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 43
    const-string v5, "LanguageIdentifier.java"

    .line 44
    .line 45
    if-eqz v4, :cond_2

    .line 46
    .line 47
    :try_start_2
    sget-object p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->logger:Lxhg;

    .line 48
    .line 49
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const-string p1, "com/google/android/keyboard/client/delight5/LanguageIdentifier"

    .line 56
    .line 57
    const-string v2, "loadLanguageIdentifier"

    .line 58
    .line 59
    const/16 v3, 0x93

    .line 60
    .line 61
    invoke-interface {p0, p1, v2, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lxhd;

    .line 66
    .line 67
    const-string p1, "loadLanguageIdentifier() : Failed to get modelPath."

    .line 68
    .line 69
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    monitor-exit v0

    .line 73
    goto/16 :goto_2

    .line 74
    .line 75
    :cond_2
    iget-object v4, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->superpacksManager:Lgdz;

    .line 76
    .line 77
    invoke-virtual {v4}, Lgdz;->b()I

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    monitor-enter p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 82
    :try_start_3
    iget-boolean v7, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->closed:Z

    .line 83
    .line 84
    if-eqz v7, :cond_3

    .line 85
    .line 86
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 87
    :try_start_4
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 88
    goto/16 :goto_2

    .line 89
    .line 90
    :cond_3
    :try_start_5
    iget-boolean v7, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelLoaded:Z

    .line 91
    .line 92
    if-eqz v7, :cond_4

    .line 93
    .line 94
    iget-object v7, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 95
    .line 96
    invoke-virtual {v7}, Lnjw;->c()Z

    .line 97
    .line 98
    .line 99
    move-result v7

    .line 100
    if-eqz v7, :cond_4

    .line 101
    .line 102
    iget v7, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelVersion:I

    .line 103
    .line 104
    if-ltz v7, :cond_4

    .line 105
    .line 106
    if-ne v7, v4, :cond_4

    .line 107
    .line 108
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 109
    :try_start_6
    monitor-exit v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 110
    goto :goto_1

    .line 111
    :cond_4
    :try_start_7
    iget v7, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->unloadCount:I

    .line 112
    .line 113
    monitor-exit p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 114
    :try_start_8
    sget-object v8, Lzge;->a:Lzge;

    .line 115
    .line 116
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 117
    .line 118
    .line 119
    move-result-object v8

    .line 120
    invoke-virtual {v8}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v9, Lzge;

    .line 126
    .line 127
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    iget v10, v9, Lzge;->b:I

    .line 131
    .line 132
    or-int/2addr v10, v6

    .line 133
    iput v10, v9, Lzge;->b:I

    .line 134
    .line 135
    iput-object v2, v9, Lzge;->c:Ljava/lang/String;

    .line 136
    .line 137
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->superpacksManager:Lgdz;

    .line 138
    .line 139
    iget v9, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelType:I

    .line 140
    .line 141
    const/4 v10, 0x2

    .line 142
    if-ne v9, v10, :cond_5

    .line 143
    .line 144
    const-string v9, "hinglish_config"

    .line 145
    .line 146
    invoke-virtual {v2, v9, p1}, Lgdz;->f(Ljava/lang/String;Z)Ljava/io/File;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    if-eqz p1, :cond_5

    .line 151
    .line 152
    invoke-virtual {p1}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    :cond_5
    if-eqz v3, :cond_6

    .line 157
    .line 158
    invoke-virtual {v8}, Laawz;->O()V

    .line 159
    .line 160
    .line 161
    iget-object p1, v8, Laawz;->b:Laaxe;

    .line 162
    .line 163
    check-cast p1, Lzge;

    .line 164
    .line 165
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    iget v2, p1, Lzge;->b:I

    .line 169
    .line 170
    or-int/lit8 v2, v2, 0x4

    .line 171
    .line 172
    iput v2, p1, Lzge;->b:I

    .line 173
    .line 174
    iput-object v3, p1, Lzge;->d:Ljava/lang/String;

    .line 175
    .line 176
    :cond_6
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    check-cast p1, Lzge;

    .line 181
    .line 182
    invoke-virtual {p1}, Laavp;->j()[B

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    invoke-static {p1}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->createLanguageIdentifierNative([B)J

    .line 187
    .line 188
    .line 189
    move-result-wide v2

    .line 190
    monitor-enter p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 191
    :try_start_9
    iget-boolean p1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->closed:Z

    .line 192
    .line 193
    if-nez p1, :cond_8

    .line 194
    .line 195
    iget p1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->unloadCount:I

    .line 196
    .line 197
    if-ne p1, v7, :cond_8

    .line 198
    .line 199
    iget-object p1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 200
    .line 201
    invoke-virtual {p1, v2, v3}, Lnjw;->b(J)V

    .line 202
    .line 203
    .line 204
    iget-object p1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 205
    .line 206
    invoke-virtual {p1}, Lnjw;->c()Z

    .line 207
    .line 208
    .line 209
    move-result p1

    .line 210
    if-eqz p1, :cond_7

    .line 211
    .line 212
    iput-boolean v6, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelLoaded:Z

    .line 213
    .line 214
    iput v4, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelVersion:I

    .line 215
    .line 216
    monitor-exit p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 217
    :try_start_a
    monitor-exit v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 218
    :goto_1
    move v1, v6

    .line 219
    goto :goto_2

    .line 220
    :cond_7
    :try_start_b
    iput-boolean v1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelLoaded:Z

    .line 221
    .line 222
    const/4 p1, -0x1

    .line 223
    iput p1, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelVersion:I

    .line 224
    .line 225
    sget-object p1, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->logger:Lxhg;

    .line 226
    .line 227
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object p1

    .line 231
    check-cast p1, Lxhd;

    .line 232
    .line 233
    const-string v2, "com/google/android/keyboard/client/delight5/LanguageIdentifier"

    .line 234
    .line 235
    const-string v3, "loadLanguageIdentifier"

    .line 236
    .line 237
    const/16 v4, 0xc0

    .line 238
    .line 239
    invoke-interface {p1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 240
    .line 241
    .line 242
    move-result-object p1

    .line 243
    check-cast p1, Lxhd;

    .line 244
    .line 245
    const-string v2, "loadLanguageIdentifier() : Failed createLanguageIdentifierNative."

    .line 246
    .line 247
    invoke-interface {p1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    monitor-exit p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 251
    :try_start_c
    monitor-exit v0
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 252
    goto :goto_2

    .line 253
    :cond_8
    const-wide/16 v4, 0x0

    .line 254
    .line 255
    cmp-long p1, v2, v4

    .line 256
    .line 257
    if-eqz p1, :cond_9

    .line 258
    .line 259
    :try_start_d
    invoke-static {v2, v3}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->releaseLanguageIdentifierNative(J)V

    .line 260
    .line 261
    .line 262
    :cond_9
    monitor-exit p0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_0

    .line 263
    :try_start_e
    monitor-exit v0
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_2

    .line 264
    :cond_a
    :goto_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 265
    .line 266
    .line 267
    return v1

    .line 268
    :goto_3
    :try_start_f
    monitor-exit p0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_0

    .line 269
    :try_start_10
    throw p1
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_2

    .line 270
    :catchall_0
    move-exception p1

    .line 271
    goto :goto_3

    .line 272
    :goto_4
    :try_start_11
    monitor-exit p0
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_1

    .line 273
    :try_start_12
    throw p1

    .line 274
    :catchall_1
    move-exception p1

    .line 275
    goto :goto_4

    .line 276
    :goto_5
    monitor-exit v0
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_2

    .line 277
    :try_start_13
    throw p0
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_3

    .line 278
    :catchall_2
    move-exception p0

    .line 279
    goto :goto_5

    .line 280
    :catchall_3
    move-exception p0

    .line 281
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 282
    .line 283
    .line 284
    throw p0
.end method

.method public synthetic loadLanguageIdentifierAsync(Z)Lycb;
    .locals 1

    .line 1
    const-string v0, "ILanguageIdentifier$-CC.$default$loadLanguageIdentifierAsync"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-interface {p0, p1}, Lgdx;->loadLanguageIdentifier(Z)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    return-object p0

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    throw p0
.end method

.method public declared-synchronized maybeUnloadLangIdModel()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "LanguageIdentifier.maybeUnloadLangIdModel"

    .line 3
    .line 4
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    :try_start_1
    iget v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->unloadCount:I

    .line 8
    .line 9
    add-int/lit8 v0, v0, 0x1

    .line 10
    .line 11
    iput v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->unloadCount:I

    .line 12
    .line 13
    iget-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelLoaded:Z

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    iget v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelVersion:I

    .line 18
    .line 19
    if-ltz v0, :cond_1

    .line 20
    .line 21
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 22
    .line 23
    const-wide/16 v1, 0x0

    .line 24
    .line 25
    invoke-virtual {v0, v1, v2}, Lnjw;->b(J)V

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput-boolean v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelLoaded:Z

    .line 30
    .line 31
    const/4 v0, -0x1

    .line 32
    iput v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->modelVersion:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    .line 34
    :cond_1
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 35
    .line 36
    .line 37
    monitor-exit p0

    .line 38
    return-void

    .line 39
    :catchall_0
    move-exception v0

    .line 40
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 41
    .line 42
    .line 43
    throw v0

    .line 44
    :goto_0
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 45
    throw v0

    .line 46
    :catchall_1
    move-exception v0

    .line 47
    goto :goto_0
.end method

.method public declared-synchronized setLanguageFilter(Ljava/util/List;)Z
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->nativePointer:Lnjw;

    .line 3
    .line 4
    invoke-virtual {v0}, Lnjw;->a()J

    .line 5
    .line 6
    .line 7
    move-result-wide v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    const-wide/16 v2, 0x0

    .line 9
    .line 10
    cmp-long v2, v0, v2

    .line 11
    .line 12
    if-nez v2, :cond_0

    .line 13
    .line 14
    monitor-exit p0

    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    :try_start_1
    sget-object v2, Lzfs;->a:Lzfs;

    .line 18
    .line 19
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-virtual {v2}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v3, Lzfs;

    .line 29
    .line 30
    iget-object v4, v3, Lzfs;->b:Laaxu;

    .line 31
    .line 32
    invoke-interface {v4}, Laaxu;->c()Z

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    if-nez v5, :cond_1

    .line 37
    .line 38
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    iput-object v4, v3, Lzfs;->b:Laaxu;

    .line 43
    .line 44
    :cond_1
    iget-object v3, v3, Lzfs;->b:Laaxu;

    .line 45
    .line 46
    invoke-static {p1, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Lzfs;

    .line 54
    .line 55
    invoke-virtual {p1}, Laavp;->j()[B

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-static {p1, v0, v1}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;->setLanguageFilterNative([BJ)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 60
    .line 61
    .line 62
    monitor-exit p0

    .line 63
    const/4 p0, 0x1

    .line 64
    :goto_0
    return p0

    .line 65
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 66
    throw p1

    .line 67
    :catchall_0
    move-exception p1

    .line 68
    goto :goto_1
.end method
