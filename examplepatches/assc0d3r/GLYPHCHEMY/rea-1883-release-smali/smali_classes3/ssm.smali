.class public final Lssm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Letr;

.field private static final l:Lwqk;


# instance fields
.field public final c:Ljava/util/Locale;

.field public final d:Letd;

.field public final e:Ltev;

.field public final f:Ljava/util/concurrent/Executor;

.field public final g:Z

.field public final h:Z

.field public final i:Z

.field public final j:Z

.field public final k:I

.field private final m:Lssp;

.field private final n:Ltkn;

.field private final o:Z

.field private final p:Lvki;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/InteractiveFormatter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lssm;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Letr;->a:Letr;

    .line 10
    .line 11
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v1, Letr;

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    iput-boolean v2, v1, Letr;->f:Z

    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast v1, Letr;

    .line 31
    .line 32
    const/4 v2, 0x1

    .line 33
    iput-boolean v2, v1, Letr;->d:Z

    .line 34
    .line 35
    invoke-virtual {v0}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast v1, Letr;

    .line 41
    .line 42
    iput-boolean v2, v1, Letr;->b:Z

    .line 43
    .line 44
    invoke-virtual {v0}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v1, Letr;

    .line 50
    .line 51
    iput-boolean v2, v1, Letr;->c:Z

    .line 52
    .line 53
    invoke-virtual {v0}, Laawz;->O()V

    .line 54
    .line 55
    .line 56
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 57
    .line 58
    check-cast v1, Letr;

    .line 59
    .line 60
    iput-boolean v2, v1, Letr;->e:Z

    .line 61
    .line 62
    invoke-virtual {v0}, Laawz;->O()V

    .line 63
    .line 64
    .line 65
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 66
    .line 67
    check-cast v1, Letr;

    .line 68
    .line 69
    iput-boolean v2, v1, Letr;->h:Z

    .line 70
    .line 71
    invoke-virtual {v0}, Laawz;->O()V

    .line 72
    .line 73
    .line 74
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 75
    .line 76
    check-cast v1, Letr;

    .line 77
    .line 78
    iput-boolean v2, v1, Letr;->j:Z

    .line 79
    .line 80
    invoke-virtual {v0}, Laawz;->O()V

    .line 81
    .line 82
    .line 83
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 84
    .line 85
    check-cast v1, Letr;

    .line 86
    .line 87
    const/4 v2, 0x3

    .line 88
    iput v2, v1, Letr;->k:I

    .line 89
    .line 90
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    check-cast v0, Letr;

    .line 95
    .line 96
    sput-object v0, Lssm;->b:Letr;

    .line 97
    .line 98
    new-instance v0, Lwqb;

    .line 99
    .line 100
    const/16 v1, 0x20

    .line 101
    .line 102
    invoke-direct {v0, v1}, Lwqb;-><init>(C)V

    .line 103
    .line 104
    .line 105
    sput-object v0, Lssm;->l:Lwqk;

    .line 106
    .line 107
    return-void
.end method

.method public constructor <init>(Ljava/util/Locale;Letd;Ltev;IZLssp;Ltkn;Lvki;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lssm;->c:Ljava/util/Locale;

    .line 5
    .line 6
    iput-object p2, p0, Lssm;->d:Letd;

    .line 7
    .line 8
    iput-object p3, p0, Lssm;->e:Ltev;

    .line 9
    .line 10
    iput p4, p0, Lssm;->k:I

    .line 11
    .line 12
    iput-boolean p5, p0, Lssm;->o:Z

    .line 13
    .line 14
    iput-object p6, p0, Lssm;->m:Lssp;

    .line 15
    .line 16
    iput-object p7, p0, Lssm;->n:Ltkn;

    .line 17
    .line 18
    iput-object p8, p0, Lssm;->p:Lvki;

    .line 19
    .line 20
    iput-object p9, p0, Lssm;->f:Ljava/util/concurrent/Executor;

    .line 21
    .line 22
    sget-object p1, Lsnk;->g:Lomh;

    .line 23
    .line 24
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Ljava/lang/Boolean;

    .line 29
    .line 30
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    iput-boolean p1, p0, Lssm;->g:Z

    .line 35
    .line 36
    sget-object p1, Lsnk;->h:Lomh;

    .line 37
    .line 38
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Ljava/lang/Boolean;

    .line 43
    .line 44
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    iput-boolean p1, p0, Lssm;->h:Z

    .line 49
    .line 50
    sget-object p1, Lsnk;->ag:Lomh;

    .line 51
    .line 52
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    check-cast p1, Ljava/lang/Boolean;

    .line 57
    .line 58
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 59
    .line 60
    .line 61
    move-result p1

    .line 62
    iput-boolean p1, p0, Lssm;->i:Z

    .line 63
    .line 64
    sget-object p1, Lsnk;->ak:Lomh;

    .line 65
    .line 66
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    check-cast p1, Ljava/lang/Boolean;

    .line 71
    .line 72
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    iput-boolean p1, p0, Lssm;->j:Z

    .line 77
    .line 78
    return-void
.end method

.method public static a(Lwyx;Ljava/lang/String;)Letv;
    .locals 2

    .line 1
    invoke-static {p0}, La;->c(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Letv;->a:Letv;

    .line 6
    .line 7
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast v1, Letv;

    .line 17
    .line 18
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    iput-object p0, v1, Letv;->c:Ljava/lang/String;

    .line 22
    .line 23
    invoke-static {p0}, Lssm;->g(Ljava/lang/String;)Labbn;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v1, Letv;

    .line 33
    .line 34
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    iput-object p0, v1, Letv;->d:Labbn;

    .line 38
    .line 39
    iget p0, v1, Letv;->b:I

    .line 40
    .line 41
    or-int/lit8 p0, p0, 0x1

    .line 42
    .line 43
    iput p0, v1, Letv;->b:I

    .line 44
    .line 45
    invoke-virtual {v0}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast p0, Letv;

    .line 51
    .line 52
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    iput-object p1, p0, Letv;->e:Ljava/lang/String;

    .line 56
    .line 57
    invoke-static {p1}, Lssm;->g(Ljava/lang/String;)Labbn;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-virtual {v0}, Laawz;->O()V

    .line 62
    .line 63
    .line 64
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 65
    .line 66
    check-cast p1, Letv;

    .line 67
    .line 68
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    iput-object p0, p1, Letv;->f:Labbn;

    .line 72
    .line 73
    iget p0, p1, Letv;->b:I

    .line 74
    .line 75
    or-int/lit8 p0, p0, 0x2

    .line 76
    .line 77
    iput p0, p1, Letv;->b:I

    .line 78
    .line 79
    sget-object p0, Lets;->e:Lets;

    .line 80
    .line 81
    invoke-virtual {v0}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast p1, Letv;

    .line 87
    .line 88
    invoke-virtual {p0}, Lets;->a()I

    .line 89
    .line 90
    .line 91
    move-result p0

    .line 92
    iput p0, p1, Letv;->i:I

    .line 93
    .line 94
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    check-cast p0, Letv;

    .line 99
    .line 100
    return-object p0
.end method

.method public static d(Lssn;Ljava/lang/String;)Lwyx;
    .locals 2

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lssn;->b:Lwyx;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public static e(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    sget-object v0, Lssm;->l:Lwqk;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Lwqk;->o(Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method private static g(Ljava/lang/String;)Labbn;
    .locals 5

    .line 1
    sget-object v0, Labbn;->a:Labbn;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Labbo;->a:Labbo;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    sget-object v2, Labbq;->a:Labbq;

    .line 14
    .line 15
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v2}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast v3, Labbq;

    .line 25
    .line 26
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    iget v4, v3, Labbq;->b:I

    .line 30
    .line 31
    or-int/lit8 v4, v4, 0x1

    .line 32
    .line 33
    iput v4, v3, Labbq;->b:I

    .line 34
    .line 35
    iput-object p0, v3, Labbq;->c:Ljava/lang/String;

    .line 36
    .line 37
    invoke-virtual {v1}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object p0, v1, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast p0, Labbo;

    .line 43
    .line 44
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    check-cast v2, Labbq;

    .line 49
    .line 50
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    iget-object v3, p0, Labbo;->b:Laaxu;

    .line 54
    .line 55
    invoke-interface {v3}, Laaxu;->c()Z

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    if-nez v4, :cond_0

    .line 60
    .line 61
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    iput-object v3, p0, Labbo;->b:Laaxu;

    .line 66
    .line 67
    :cond_0
    iget-object p0, p0, Labbo;->b:Laaxu;

    .line 68
    .line 69
    invoke-interface {p0, v2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    invoke-virtual {v0}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast p0, Labbn;

    .line 78
    .line 79
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    check-cast v1, Labbo;

    .line 84
    .line 85
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    invoke-virtual {p0}, Labbn;->b()V

    .line 89
    .line 90
    .line 91
    iget-object p0, p0, Labbn;->b:Laaxu;

    .line 92
    .line 93
    invoke-interface {p0, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Labbn;

    .line 101
    .line 102
    return-object p0
.end method


# virtual methods
.method public final b(Labbn;ZLssd;)Lkxw;
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move/from16 v2, p2

    .line 4
    .line 5
    move-object/from16 v3, p3

    .line 6
    .line 7
    iget-boolean v0, v1, Lssm;->o:Z

    .line 8
    .line 9
    new-instance v4, Lssu;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Ltkm;->a:Ltkm;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object v0, v1, Lssm;->n:Ltkn;

    .line 17
    .line 18
    iget-object v5, v1, Lssm;->c:Ljava/util/Locale;

    .line 19
    .line 20
    invoke-virtual {v0, v5}, Ltkn;->a(Ljava/util/Locale;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    :try_start_0
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    if-eqz v5, :cond_1

    .line 29
    .line 30
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Ltkm;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :catch_0
    move-exception v0

    .line 38
    move-object v11, v0

    .line 39
    sget-object v0, Ltkn;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    const/16 v9, 0x4e

    .line 46
    .line 47
    const-string v10, "SpeechAlternativesCache.java"

    .line 48
    .line 49
    const-string v6, "#getOrEmpty : loading failed. [SD]"

    .line 50
    .line 51
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesCache"

    .line 52
    .line 53
    const-string v8, "getOrEmpty"

    .line 54
    .line 55
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 56
    .line 57
    .line 58
    :cond_1
    sget-object v0, Ltkm;->a:Ltkm;

    .line 59
    .line 60
    :goto_0
    iget-object v5, v1, Lssm;->c:Ljava/util/Locale;

    .line 61
    .line 62
    invoke-direct {v4, v2, v0, v5}, Lssu;-><init>(ZLtkm;Ljava/util/Locale;)V

    .line 63
    .line 64
    .line 65
    iget-object v0, v4, Lssu;->d:Ljava/lang/StringBuilder;

    .line 66
    .line 67
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->length()I

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    move-object/from16 v6, p1

    .line 72
    .line 73
    iget-object v6, v6, Labbn;->b:Laaxu;

    .line 74
    .line 75
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 80
    .line 81
    .line 82
    move-result v7

    .line 83
    const/4 v8, 0x5

    .line 84
    const/4 v9, 0x4

    .line 85
    const/4 v10, 0x2

    .line 86
    const/4 v11, 0x0

    .line 87
    const/4 v12, 0x1

    .line 88
    if-eqz v7, :cond_10

    .line 89
    .line 90
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v7

    .line 94
    check-cast v7, Labbo;

    .line 95
    .line 96
    iget-object v7, v7, Labbo;->b:Laaxu;

    .line 97
    .line 98
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 103
    .line 104
    .line 105
    move-result v13

    .line 106
    if-eqz v13, :cond_f

    .line 107
    .line 108
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v13

    .line 112
    check-cast v13, Labbq;

    .line 113
    .line 114
    iget v14, v13, Labbq;->d:I

    .line 115
    .line 116
    invoke-static {v14}, La;->aC(I)I

    .line 117
    .line 118
    .line 119
    move-result v14

    .line 120
    if-nez v14, :cond_2

    .line 121
    .line 122
    move v14, v12

    .line 123
    :cond_2
    add-int/lit8 v14, v14, -0x1

    .line 124
    .line 125
    const/4 v15, 0x3

    .line 126
    if-eq v14, v12, :cond_5

    .line 127
    .line 128
    if-eq v14, v10, :cond_4

    .line 129
    .line 130
    if-eq v14, v15, :cond_3

    .line 131
    .line 132
    if-ne v14, v9, :cond_6

    .line 133
    .line 134
    iget-object v14, v13, Labbq;->e:Ljava/lang/String;

    .line 135
    .line 136
    invoke-virtual {v4, v14}, Lssu;->e(Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    goto :goto_3

    .line 140
    :cond_3
    const-string v14, "\n\n"

    .line 141
    .line 142
    invoke-virtual {v4, v14}, Lssu;->e(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    goto :goto_3

    .line 146
    :cond_4
    const-string v14, "\n"

    .line 147
    .line 148
    invoke-virtual {v4, v14}, Lssu;->e(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    goto :goto_3

    .line 152
    :cond_5
    const-string v14, " "

    .line 153
    .line 154
    invoke-virtual {v4, v14}, Lssu;->e(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    :cond_6
    :goto_3
    iget-object v14, v13, Labbq;->g:Ljava/lang/String;

    .line 158
    .line 159
    invoke-virtual {v14}, Ljava/lang/String;->isEmpty()Z

    .line 160
    .line 161
    .line 162
    move-result v14

    .line 163
    if-nez v14, :cond_7

    .line 164
    .line 165
    iget-object v14, v13, Labbq;->g:Ljava/lang/String;

    .line 166
    .line 167
    invoke-virtual {v4, v14}, Lssu;->e(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    :cond_7
    iget-object v14, v13, Labbq;->h:Labbp;

    .line 171
    .line 172
    if-nez v14, :cond_8

    .line 173
    .line 174
    sget-object v14, Labbp;->a:Labbp;

    .line 175
    .line 176
    :cond_8
    iget v14, v14, Labbp;->d:I

    .line 177
    .line 178
    invoke-static {v14}, La;->ay(I)I

    .line 179
    .line 180
    .line 181
    move-result v14

    .line 182
    if-nez v14, :cond_9

    .line 183
    .line 184
    move v14, v12

    .line 185
    :cond_9
    add-int/lit8 v14, v14, -0x1

    .line 186
    .line 187
    if-eqz v14, :cond_d

    .line 188
    .line 189
    if-eq v14, v12, :cond_c

    .line 190
    .line 191
    if-eq v14, v10, :cond_b

    .line 192
    .line 193
    if-eq v14, v15, :cond_c

    .line 194
    .line 195
    if-eq v14, v8, :cond_a

    .line 196
    .line 197
    const/4 v15, 0x6

    .line 198
    if-eq v14, v15, :cond_a

    .line 199
    .line 200
    move/from16 v17, v9

    .line 201
    .line 202
    move/from16 p1, v10

    .line 203
    .line 204
    goto/16 :goto_4

    .line 205
    .line 206
    :cond_a
    iget-object v14, v13, Labbq;->c:Ljava/lang/String;

    .line 207
    .line 208
    invoke-virtual {v4, v13}, Lssu;->a(Labbq;)Lwze;

    .line 209
    .line 210
    .line 211
    move-result-object v15

    .line 212
    move/from16 p1, v10

    .line 213
    .line 214
    invoke-virtual {v14}, Ljava/lang/String;->length()I

    .line 215
    .line 216
    .line 217
    move-result v10

    .line 218
    invoke-virtual {v14, v11, v10}, Ljava/lang/String;->codePointCount(II)I

    .line 219
    .line 220
    .line 221
    move-result v10

    .line 222
    iget-object v11, v4, Lssu;->c:Lwys;

    .line 223
    .line 224
    sget-object v16, Labhz;->a:Labhz;

    .line 225
    .line 226
    move/from16 v17, v9

    .line 227
    .line 228
    invoke-virtual/range {v16 .. v16}, Laaxe;->n()Laawz;

    .line 229
    .line 230
    .line 231
    move-result-object v9

    .line 232
    invoke-virtual {v9}, Laawz;->O()V

    .line 233
    .line 234
    .line 235
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 236
    .line 237
    check-cast v8, Labhz;

    .line 238
    .line 239
    iget v12, v8, Labhz;->b:I

    .line 240
    .line 241
    or-int/lit8 v12, v12, 0x8

    .line 242
    .line 243
    iput v12, v8, Labhz;->b:I

    .line 244
    .line 245
    const/4 v12, 0x1

    .line 246
    iput-boolean v12, v8, Labhz;->f:Z

    .line 247
    .line 248
    sget-object v8, Labhy;->a:Labhy;

    .line 249
    .line 250
    invoke-virtual {v9}, Laawz;->O()V

    .line 251
    .line 252
    .line 253
    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 254
    .line 255
    check-cast v12, Labhz;

    .line 256
    .line 257
    iget v8, v8, Labhy;->p:I

    .line 258
    .line 259
    iput v8, v12, Labhz;->e:I

    .line 260
    .line 261
    iget v8, v12, Labhz;->b:I

    .line 262
    .line 263
    or-int/lit8 v8, v8, 0x4

    .line 264
    .line 265
    iput v8, v12, Labhz;->b:I

    .line 266
    .line 267
    iget v8, v4, Lssu;->g:I

    .line 268
    .line 269
    invoke-virtual {v9}, Laawz;->O()V

    .line 270
    .line 271
    .line 272
    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 273
    .line 274
    check-cast v12, Labhz;

    .line 275
    .line 276
    iget v2, v12, Labhz;->b:I

    .line 277
    .line 278
    const/16 v18, 0x1

    .line 279
    .line 280
    or-int/lit8 v2, v2, 0x1

    .line 281
    .line 282
    iput v2, v12, Labhz;->b:I

    .line 283
    .line 284
    iput v8, v12, Labhz;->c:I

    .line 285
    .line 286
    iget v2, v4, Lssu;->g:I

    .line 287
    .line 288
    add-int/2addr v2, v10

    .line 289
    invoke-virtual {v9}, Laawz;->O()V

    .line 290
    .line 291
    .line 292
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 293
    .line 294
    check-cast v8, Labhz;

    .line 295
    .line 296
    iget v12, v8, Labhz;->b:I

    .line 297
    .line 298
    or-int/lit8 v12, v12, 0x2

    .line 299
    .line 300
    iput v12, v8, Labhz;->b:I

    .line 301
    .line 302
    iput v2, v8, Labhz;->d:I

    .line 303
    .line 304
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 305
    .line 306
    .line 307
    move-result-object v2

    .line 308
    check-cast v2, Labhz;

    .line 309
    .line 310
    invoke-virtual {v11, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 311
    .line 312
    .line 313
    invoke-virtual {v0, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 314
    .line 315
    .line 316
    iget v2, v4, Lssu;->g:I

    .line 317
    .line 318
    invoke-virtual {v4, v15, v2, v10}, Lssu;->d(Lwze;II)V

    .line 319
    .line 320
    .line 321
    iget v2, v4, Lssu;->g:I

    .line 322
    .line 323
    add-int/2addr v2, v10

    .line 324
    iput v2, v4, Lssu;->g:I

    .line 325
    .line 326
    goto :goto_4

    .line 327
    :cond_b
    move/from16 v17, v9

    .line 328
    .line 329
    move/from16 p1, v10

    .line 330
    .line 331
    sget-object v2, Labhy;->k:Labhy;

    .line 332
    .line 333
    iget-object v8, v13, Labbq;->c:Ljava/lang/String;

    .line 334
    .line 335
    invoke-virtual {v4, v2, v8}, Lssu;->b(Labhy;Ljava/lang/String;)V

    .line 336
    .line 337
    .line 338
    goto :goto_4

    .line 339
    :cond_c
    move/from16 v17, v9

    .line 340
    .line 341
    move/from16 p1, v10

    .line 342
    .line 343
    sget-object v2, Labhy;->d:Labhy;

    .line 344
    .line 345
    iget-object v8, v13, Labbq;->c:Ljava/lang/String;

    .line 346
    .line 347
    invoke-virtual {v4, v2, v8}, Lssu;->b(Labhy;Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    goto :goto_4

    .line 351
    :cond_d
    move/from16 v17, v9

    .line 352
    .line 353
    move/from16 p1, v10

    .line 354
    .line 355
    iget-object v2, v13, Labbq;->c:Ljava/lang/String;

    .line 356
    .line 357
    invoke-virtual {v4, v13}, Lssu;->a(Labbq;)Lwze;

    .line 358
    .line 359
    .line 360
    move-result-object v8

    .line 361
    sget-object v9, Labhy;->a:Labhy;

    .line 362
    .line 363
    invoke-virtual {v4, v9, v2, v8}, Lssu;->c(Labhy;Ljava/lang/String;Lwze;)V

    .line 364
    .line 365
    .line 366
    :goto_4
    iget-object v2, v13, Labbq;->f:Ljava/lang/String;

    .line 367
    .line 368
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 369
    .line 370
    .line 371
    move-result v2

    .line 372
    if-nez v2, :cond_e

    .line 373
    .line 374
    iget-object v2, v13, Labbq;->f:Ljava/lang/String;

    .line 375
    .line 376
    sget-object v8, Labhy;->b:Labhy;

    .line 377
    .line 378
    invoke-virtual {v4, v8, v2}, Lssu;->b(Labhy;Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    :cond_e
    move/from16 v10, p1

    .line 382
    .line 383
    move/from16 v9, v17

    .line 384
    .line 385
    const/4 v8, 0x5

    .line 386
    const/4 v11, 0x0

    .line 387
    const/4 v12, 0x1

    .line 388
    goto/16 :goto_2

    .line 389
    .line 390
    :cond_f
    goto/16 :goto_1

    .line 391
    .line 392
    :cond_10
    move/from16 v17, v9

    .line 393
    .line 394
    move/from16 p1, v10

    .line 395
    .line 396
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->substring(I)Ljava/lang/String;

    .line 397
    .line 398
    .line 399
    move-result-object v2

    .line 400
    iget-boolean v6, v3, Lssd;->e:Z

    .line 401
    .line 402
    if-eqz v6, :cond_11

    .line 403
    .line 404
    sget-object v6, Lssd;->a:Lxhg;

    .line 405
    .line 406
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 407
    .line 408
    .line 409
    move-result-object v6

    .line 410
    check-cast v6, Lxhd;

    .line 411
    .line 412
    const/16 v7, 0x53

    .line 413
    .line 414
    const-string v8, "AlternateSpansTracker.java"

    .line 415
    .line 416
    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/AlternateSpansTracker"

    .line 417
    .line 418
    const-string v10, "getAlignedAlternatives"

    .line 419
    .line 420
    invoke-interface {v6, v9, v10, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 421
    .line 422
    .line 423
    move-result-object v6

    .line 424
    check-cast v6, Lxhd;

    .line 425
    .line 426
    iget-object v7, v3, Lssd;->c:Ljava/lang/String;

    .line 427
    .line 428
    const-string v8, "#getAlignedAlternatives: aligning %s with %s [SD]"

    .line 429
    .line 430
    invoke-interface {v6, v8, v7, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 431
    .line 432
    .line 433
    :cond_11
    iget-object v6, v3, Lssd;->d:Lwyx;

    .line 434
    .line 435
    const/4 v7, 0x0

    .line 436
    const/4 v8, 0x0

    .line 437
    const/4 v9, 0x0

    .line 438
    :goto_5
    iget-object v10, v3, Lssd;->c:Ljava/lang/String;

    .line 439
    .line 440
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 441
    .line 442
    .line 443
    move-result v11

    .line 444
    if-ge v7, v11, :cond_14

    .line 445
    .line 446
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 447
    .line 448
    .line 449
    move-result v11

    .line 450
    if-ge v8, v11, :cond_14

    .line 451
    .line 452
    invoke-virtual {v10, v7}, Ljava/lang/String;->codePointAt(I)I

    .line 453
    .line 454
    .line 455
    move-result v10

    .line 456
    invoke-virtual {v2, v8}, Ljava/lang/String;->codePointAt(I)I

    .line 457
    .line 458
    .line 459
    move-result v11

    .line 460
    invoke-static {v11}, Lk$$ExternalSyntheticApiModelOutline0;->m(I)I

    .line 461
    .line 462
    .line 463
    move-result v12

    .line 464
    invoke-static {v10}, Lk$$ExternalSyntheticApiModelOutline0;->m(I)I

    .line 465
    .line 466
    .line 467
    move-result v13

    .line 468
    if-eq v12, v13, :cond_13

    .line 469
    .line 470
    invoke-static {v11}, Lk$$ExternalSyntheticApiModelOutline0;->m(I)Z

    .line 471
    .line 472
    .line 473
    move-result v12

    .line 474
    if-eqz v12, :cond_12

    .line 475
    .line 476
    invoke-static {v10}, Lk$$ExternalSyntheticApiModelOutline0;->m(I)Z

    .line 477
    .line 478
    .line 479
    move-result v12

    .line 480
    if-nez v12, :cond_13

    .line 481
    .line 482
    :cond_12
    const/4 v12, 0x1

    .line 483
    invoke-static {v6, v9, v12}, Lssd;->e(Lwyx;II)Lwyx;

    .line 484
    .line 485
    .line 486
    move-result-object v6

    .line 487
    invoke-static {v11}, Ljava/lang/Character;->charCount(I)I

    .line 488
    .line 489
    .line 490
    move-result v10

    .line 491
    goto :goto_6

    .line 492
    :cond_13
    invoke-static {v10}, Ljava/lang/Character;->charCount(I)I

    .line 493
    .line 494
    .line 495
    move-result v10

    .line 496
    add-int/2addr v7, v10

    .line 497
    invoke-static {v11}, Ljava/lang/Character;->charCount(I)I

    .line 498
    .line 499
    .line 500
    move-result v10

    .line 501
    :goto_6
    add-int/2addr v8, v10

    .line 502
    add-int/lit8 v9, v9, 0x1

    .line 503
    .line 504
    goto :goto_5

    .line 505
    :cond_14
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 506
    .line 507
    .line 508
    move-result v2

    .line 509
    const/4 v11, 0x0

    .line 510
    :goto_7
    if-ge v11, v2, :cond_17

    .line 511
    .line 512
    invoke-interface {v6, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 513
    .line 514
    .line 515
    move-result-object v3

    .line 516
    check-cast v3, Labhv;

    .line 517
    .line 518
    iget-object v7, v4, Lssu;->f:Lwvx;

    .line 519
    .line 520
    new-instance v8, Lsst;

    .line 521
    .line 522
    iget v9, v3, Labhv;->c:I

    .line 523
    .line 524
    add-int/2addr v9, v5

    .line 525
    iget v10, v3, Labhv;->d:I

    .line 526
    .line 527
    invoke-direct {v8, v9, v10}, Lsst;-><init>(II)V

    .line 528
    .line 529
    .line 530
    iget-object v3, v3, Labhv;->e:Laaxu;

    .line 531
    .line 532
    invoke-static {v3}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 533
    .line 534
    .line 535
    instance-of v9, v3, Ljava/util/Collection;

    .line 536
    .line 537
    if-eqz v9, :cond_15

    .line 538
    .line 539
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 540
    .line 541
    .line 542
    move-result v9

    .line 543
    if-nez v9, :cond_16

    .line 544
    .line 545
    invoke-virtual {v7, v8}, Lwuw;->d(Ljava/lang/Object;)Ljava/util/List;

    .line 546
    .line 547
    .line 548
    move-result-object v7

    .line 549
    invoke-interface {v7, v3}, Ljava/util/Collection;->addAll(Ljava/util/Collection;)Z

    .line 550
    .line 551
    .line 552
    goto :goto_8

    .line 553
    :cond_15
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 554
    .line 555
    .line 556
    move-result-object v3

    .line 557
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 558
    .line 559
    .line 560
    move-result v9

    .line 561
    if-eqz v9, :cond_16

    .line 562
    .line 563
    invoke-virtual {v7, v8}, Lwuw;->d(Ljava/lang/Object;)Ljava/util/List;

    .line 564
    .line 565
    .line 566
    move-result-object v7

    .line 567
    invoke-static {v7, v3}, Lwcs;->ao(Ljava/util/Collection;Ljava/util/Iterator;)Z

    .line 568
    .line 569
    .line 570
    :cond_16
    :goto_8
    add-int/lit8 v11, v11, 0x1

    .line 571
    .line 572
    goto :goto_7

    .line 573
    :cond_17
    if-eqz p2, :cond_18

    .line 574
    .line 575
    iget-object v1, v1, Lssm;->e:Ltev;

    .line 576
    .line 577
    iget-object v2, v4, Lssu;->f:Lwvx;

    .line 578
    .line 579
    iget-object v3, v4, Lssu;->e:Lwvx;

    .line 580
    .line 581
    iget v2, v2, Lwvl;->b:I

    .line 582
    .line 583
    iget v3, v3, Lwvl;->b:I

    .line 584
    .line 585
    invoke-interface {v1, v2, v3}, Ltev;->c(II)V

    .line 586
    .line 587
    .line 588
    :cond_18
    sget-object v1, Labib;->a:Labib;

    .line 589
    .line 590
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 591
    .line 592
    .line 593
    move-result-object v1

    .line 594
    iget-boolean v2, v4, Lssu;->b:Z

    .line 595
    .line 596
    invoke-virtual {v1}, Laawz;->O()V

    .line 597
    .line 598
    .line 599
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 600
    .line 601
    check-cast v3, Labib;

    .line 602
    .line 603
    iget v5, v3, Labib;->b:I

    .line 604
    .line 605
    or-int/lit8 v5, v5, 0x2

    .line 606
    .line 607
    iput v5, v3, Labib;->b:I

    .line 608
    .line 609
    iput-boolean v2, v3, Labib;->d:Z

    .line 610
    .line 611
    iget-object v2, v4, Lssu;->a:Ljava/lang/String;

    .line 612
    .line 613
    invoke-virtual {v1}, Laawz;->O()V

    .line 614
    .line 615
    .line 616
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 617
    .line 618
    check-cast v3, Labib;

    .line 619
    .line 620
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 621
    .line 622
    .line 623
    iget v5, v3, Labib;->b:I

    .line 624
    .line 625
    or-int/lit8 v5, v5, 0x8

    .line 626
    .line 627
    iput v5, v3, Labib;->b:I

    .line 628
    .line 629
    iput-object v2, v3, Labib;->f:Ljava/lang/String;

    .line 630
    .line 631
    iget-object v2, v4, Lssu;->c:Lwys;

    .line 632
    .line 633
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 634
    .line 635
    .line 636
    move-result-object v2

    .line 637
    invoke-virtual {v1, v2}, Laawz;->cM(Ljava/lang/Iterable;)V

    .line 638
    .line 639
    .line 640
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->length()I

    .line 641
    .line 642
    .line 643
    move-result v2

    .line 644
    if-lez v2, :cond_19

    .line 645
    .line 646
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 647
    .line 648
    .line 649
    move-result-object v0

    .line 650
    invoke-virtual {v1}, Laawz;->O()V

    .line 651
    .line 652
    .line 653
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 654
    .line 655
    check-cast v2, Labib;

    .line 656
    .line 657
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 658
    .line 659
    .line 660
    iget v3, v2, Labib;->b:I

    .line 661
    .line 662
    const/16 v18, 0x1

    .line 663
    .line 664
    or-int/lit8 v3, v3, 0x1

    .line 665
    .line 666
    iput v3, v2, Labib;->b:I

    .line 667
    .line 668
    iput-object v0, v2, Labib;->c:Ljava/lang/String;

    .line 669
    .line 670
    :cond_19
    new-instance v0, Lwvx;

    .line 671
    .line 672
    const/4 v2, 0x0

    .line 673
    invoke-direct {v0, v2}, Lwvx;-><init>([B)V

    .line 674
    .line 675
    .line 676
    iget-object v2, v4, Lssu;->f:Lwvx;

    .line 677
    .line 678
    invoke-virtual {v0, v2}, Lwvs;->q(Lxdk;)V

    .line 679
    .line 680
    .line 681
    iget-object v2, v4, Lssu;->e:Lwvx;

    .line 682
    .line 683
    invoke-virtual {v0, v2}, Lwvs;->q(Lxdk;)V

    .line 684
    .line 685
    .line 686
    invoke-virtual {v0}, Lwvl;->h()Ljava/util/Map;

    .line 687
    .line 688
    .line 689
    move-result-object v0

    .line 690
    new-instance v2, Lwuz;

    .line 691
    .line 692
    check-cast v0, Lwvb;

    .line 693
    .line 694
    invoke-direct {v2, v0}, Lwuz;-><init>(Lwvb;)V

    .line 695
    .line 696
    .line 697
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 698
    .line 699
    .line 700
    move-result-object v0

    .line 701
    new-instance v2, Lsqm;

    .line 702
    .line 703
    const/4 v3, 0x5

    .line 704
    invoke-direct {v2, v3}, Lsqm;-><init>(I)V

    .line 705
    .line 706
    .line 707
    sget-object v5, Lsst;->a:Ljava/util/Comparator;

    .line 708
    .line 709
    invoke-static {v2, v5}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 710
    .line 711
    .line 712
    move-result-object v2

    .line 713
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->sorted(Ljava/util/Comparator;)Lj$/util/stream/Stream;

    .line 714
    .line 715
    .line 716
    move-result-object v0

    .line 717
    new-instance v2, Lsog;

    .line 718
    .line 719
    invoke-direct {v2, v4, v3}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 720
    .line 721
    .line 722
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 723
    .line 724
    .line 725
    move-result-object v0

    .line 726
    new-instance v2, Lssl;

    .line 727
    .line 728
    move/from16 v3, v17

    .line 729
    .line 730
    invoke-direct {v2, v3}, Lssl;-><init>(I)V

    .line 731
    .line 732
    .line 733
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 734
    .line 735
    .line 736
    move-result-object v0

    .line 737
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 738
    .line 739
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 740
    .line 741
    .line 742
    move-result-object v0

    .line 743
    check-cast v0, Lwyx;

    .line 744
    .line 745
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 746
    .line 747
    .line 748
    move-result v2

    .line 749
    if-nez v2, :cond_1a

    .line 750
    .line 751
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 752
    .line 753
    .line 754
    move-result-object v2

    .line 755
    new-instance v3, Lgbz;

    .line 756
    .line 757
    const/16 v4, 0x12

    .line 758
    .line 759
    invoke-direct {v3, v4}, Lgbz;-><init>(I)V

    .line 760
    .line 761
    .line 762
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->mapToInt(Ljava/util/function/ToIntFunction;)Lj$/util/stream/IntStream;

    .line 763
    .line 764
    .line 765
    move-result-object v2

    .line 766
    invoke-interface {v2}, Lj$/util/stream/IntStream;->max()Lj$/util/OptionalInt;

    .line 767
    .line 768
    .line 769
    move-result-object v2

    .line 770
    invoke-virtual {v2}, Lj$/util/OptionalInt;->getAsInt()I

    .line 771
    .line 772
    .line 773
    move-result v2

    .line 774
    sget-object v3, Labhw;->a:Labhw;

    .line 775
    .line 776
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 777
    .line 778
    .line 779
    move-result-object v3

    .line 780
    invoke-virtual {v3}, Laawz;->O()V

    .line 781
    .line 782
    .line 783
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 784
    .line 785
    check-cast v4, Labhw;

    .line 786
    .line 787
    invoke-virtual {v4}, Labhw;->b()V

    .line 788
    .line 789
    .line 790
    iget-object v4, v4, Labhw;->c:Laaxu;

    .line 791
    .line 792
    invoke-static {v0, v4}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 793
    .line 794
    .line 795
    invoke-virtual {v3}, Laawz;->O()V

    .line 796
    .line 797
    .line 798
    iget-object v0, v3, Laawz;->b:Laaxe;

    .line 799
    .line 800
    check-cast v0, Labhw;

    .line 801
    .line 802
    iget v4, v0, Labhw;->b:I

    .line 803
    .line 804
    const/16 v18, 0x1

    .line 805
    .line 806
    or-int/lit8 v4, v4, 0x1

    .line 807
    .line 808
    iput v4, v0, Labhw;->b:I

    .line 809
    .line 810
    iput v2, v0, Labhw;->d:I

    .line 811
    .line 812
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 813
    .line 814
    .line 815
    move-result-object v0

    .line 816
    check-cast v0, Labhw;

    .line 817
    .line 818
    invoke-virtual {v1}, Laawz;->O()V

    .line 819
    .line 820
    .line 821
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 822
    .line 823
    check-cast v2, Labib;

    .line 824
    .line 825
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 826
    .line 827
    .line 828
    iput-object v0, v2, Labib;->i:Labhw;

    .line 829
    .line 830
    iget v0, v2, Labib;->b:I

    .line 831
    .line 832
    or-int/lit8 v0, v0, 0x20

    .line 833
    .line 834
    iput v0, v2, Labib;->b:I

    .line 835
    .line 836
    :cond_1a
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 837
    .line 838
    .line 839
    move-result-object v0

    .line 840
    check-cast v0, Labib;

    .line 841
    .line 842
    sget-object v1, Lkxw;->a:Lkxw;

    .line 843
    .line 844
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 845
    .line 846
    .line 847
    move-result-object v1

    .line 848
    invoke-virtual {v1, v0}, Laawz;->aj(Labib;)V

    .line 849
    .line 850
    .line 851
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 852
    .line 853
    .line 854
    move-result-object v0

    .line 855
    check-cast v0, Lkxw;

    .line 856
    .line 857
    return-object v0
.end method

.method public final c(Letv;Lssd;)Lkxw;
    .locals 1

    .line 1
    iget-object p1, p1, Letv;->f:Labbn;

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    sget-object p1, Labbn;->a:Labbn;

    .line 6
    .line 7
    :cond_0
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p2, p1}, Lssd;->c(Labbn;)Lssd;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    invoke-virtual {p0, p1, v0, p2}, Lssm;->b(Labbn;ZLssd;)Lkxw;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final f(ILwyx;Ljava/lang/String;Lssh;I)Lycb;
    .locals 12

    .line 1
    move-object/from16 v0, p4

    .line 2
    .line 3
    iget-boolean v2, p0, Lssm;->o:Z

    .line 4
    .line 5
    if-nez v2, :cond_e

    .line 6
    .line 7
    sget-object v2, Letu;->a:Letu;

    .line 8
    .line 9
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v2}, Laawz;->O()V

    .line 14
    .line 15
    .line 16
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 17
    .line 18
    check-cast v3, Letu;

    .line 19
    .line 20
    iget-object v4, v3, Letu;->c:Laaxu;

    .line 21
    .line 22
    invoke-interface {v4}, Laaxu;->c()Z

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    if-nez v5, :cond_0

    .line 27
    .line 28
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    iput-object v4, v3, Letu;->c:Laaxu;

    .line 33
    .line 34
    :cond_0
    iget-object v3, v3, Letu;->c:Laaxu;

    .line 35
    .line 36
    invoke-static {p2, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 37
    .line 38
    .line 39
    iget-object v3, p0, Lssm;->d:Letd;

    .line 40
    .line 41
    iget-object v4, v3, Letd;->c:Lesx;

    .line 42
    .line 43
    if-nez v4, :cond_1

    .line 44
    .line 45
    sget-object v4, Lesx;->a:Lesx;

    .line 46
    .line 47
    :cond_1
    iget-object v4, v4, Lesx;->e:Ljava/lang/String;

    .line 48
    .line 49
    invoke-static {v4}, La;->Y(Ljava/lang/String;)Z

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    const/4 v6, 0x0

    .line 54
    if-nez v4, :cond_3

    .line 55
    .line 56
    iget-object v4, v3, Letd;->c:Lesx;

    .line 57
    .line 58
    if-nez v4, :cond_2

    .line 59
    .line 60
    sget-object v4, Lesx;->a:Lesx;

    .line 61
    .line 62
    :cond_2
    iget-object v4, v4, Lesx;->e:Ljava/lang/String;

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_3
    iget-object v4, v3, Letd;->c:Lesx;

    .line 66
    .line 67
    if-nez v4, :cond_4

    .line 68
    .line 69
    sget-object v4, Lesx;->a:Lesx;

    .line 70
    .line 71
    :cond_4
    invoke-static {v4}, Lvki;->aT(Lesx;)Ljava/util/List;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 76
    .line 77
    .line 78
    move-result v7

    .line 79
    if-nez v7, :cond_5

    .line 80
    .line 81
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    check-cast v4, Ljava/lang/String;

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_5
    const-string v4, "en-US"

    .line 89
    .line 90
    :goto_0
    invoke-static {v4}, Lvki;->aR(Ljava/lang/String;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-virtual {v2}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast v7, Letu;

    .line 100
    .line 101
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    iput-object v4, v7, Letu;->h:Ljava/lang/String;

    .line 105
    .line 106
    invoke-virtual {v2}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast v4, Letu;

    .line 112
    .line 113
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    iput-object p3, v4, Letu;->d:Ljava/lang/String;

    .line 117
    .line 118
    iget-object v4, v0, Lssh;->b:Lwyx;

    .line 119
    .line 120
    invoke-virtual {v4}, Lwyx;->a()Lwyx;

    .line 121
    .line 122
    .line 123
    move-result-object v4

    .line 124
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    new-instance v8, Lssl;

    .line 129
    .line 130
    const/4 v9, 0x1

    .line 131
    invoke-direct {v8, v9}, Lssl;-><init>(I)V

    .line 132
    .line 133
    .line 134
    invoke-interface {v4, v8}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 135
    .line 136
    .line 137
    move-result-object v4

    .line 138
    invoke-interface {v4}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    const-string v8, ""

    .line 143
    .line 144
    invoke-virtual {v4, v8}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    check-cast v4, Ljava/lang/String;

    .line 149
    .line 150
    sget-object v8, Leti;->a:Leti;

    .line 151
    .line 152
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 153
    .line 154
    .line 155
    move-result-object v8

    .line 156
    iget-object v10, v3, Letd;->g:Letj;

    .line 157
    .line 158
    if-nez v10, :cond_6

    .line 159
    .line 160
    sget-object v10, Letj;->a:Letj;

    .line 161
    .line 162
    :cond_6
    invoke-virtual {v8}, Laawz;->O()V

    .line 163
    .line 164
    .line 165
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 166
    .line 167
    check-cast v11, Leti;

    .line 168
    .line 169
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    iput-object v10, v11, Leti;->e:Letj;

    .line 173
    .line 174
    iget v10, v11, Leti;->b:I

    .line 175
    .line 176
    or-int/2addr v10, v9

    .line 177
    iput v10, v11, Leti;->b:I

    .line 178
    .line 179
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 180
    .line 181
    .line 182
    move-result v10

    .line 183
    const/4 v11, 0x2

    .line 184
    if-eqz v10, :cond_a

    .line 185
    .line 186
    iget-object v4, v3, Letd;->f:Letj;

    .line 187
    .line 188
    if-nez v4, :cond_7

    .line 189
    .line 190
    sget-object v4, Letj;->a:Letj;

    .line 191
    .line 192
    :cond_7
    invoke-virtual {v8}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v10, Leti;

    .line 198
    .line 199
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    iput-object v4, v10, Leti;->d:Ljava/lang/Object;

    .line 203
    .line 204
    iput v11, v10, Leti;->c:I

    .line 205
    .line 206
    iget-object v4, v3, Letd;->h:Letj;

    .line 207
    .line 208
    if-nez v4, :cond_8

    .line 209
    .line 210
    sget-object v4, Letj;->a:Letj;

    .line 211
    .line 212
    :cond_8
    invoke-virtual {v8}, Laawz;->O()V

    .line 213
    .line 214
    .line 215
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 216
    .line 217
    check-cast v10, Leti;

    .line 218
    .line 219
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    iput-object v4, v10, Leti;->f:Letj;

    .line 223
    .line 224
    iget v4, v10, Leti;->b:I

    .line 225
    .line 226
    or-int/2addr v4, v11

    .line 227
    iput v4, v10, Leti;->b:I

    .line 228
    .line 229
    iget-object v4, v3, Letd;->i:Letj;

    .line 230
    .line 231
    if-nez v4, :cond_9

    .line 232
    .line 233
    sget-object v4, Letj;->a:Letj;

    .line 234
    .line 235
    :cond_9
    invoke-virtual {v8}, Laawz;->O()V

    .line 236
    .line 237
    .line 238
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 239
    .line 240
    check-cast v10, Leti;

    .line 241
    .line 242
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    iput-object v4, v10, Leti;->g:Letj;

    .line 246
    .line 247
    iget v4, v10, Leti;->b:I

    .line 248
    .line 249
    or-int/lit8 v4, v4, 0x4

    .line 250
    .line 251
    iput v4, v10, Leti;->b:I

    .line 252
    .line 253
    iget v3, v3, Letd;->e:I

    .line 254
    .line 255
    invoke-virtual {v8}, Laawz;->O()V

    .line 256
    .line 257
    .line 258
    iget-object v4, v8, Laawz;->b:Laaxe;

    .line 259
    .line 260
    check-cast v4, Leti;

    .line 261
    .line 262
    iput v3, v4, Leti;->h:I

    .line 263
    .line 264
    goto :goto_1

    .line 265
    :cond_a
    invoke-virtual {v8}, Laawz;->O()V

    .line 266
    .line 267
    .line 268
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 269
    .line 270
    check-cast v3, Leti;

    .line 271
    .line 272
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    iput v9, v3, Leti;->c:I

    .line 276
    .line 277
    iput-object v4, v3, Leti;->d:Ljava/lang/Object;

    .line 278
    .line 279
    :goto_1
    invoke-virtual {v2}, Laawz;->O()V

    .line 280
    .line 281
    .line 282
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 283
    .line 284
    check-cast v3, Letu;

    .line 285
    .line 286
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 287
    .line 288
    .line 289
    move-result-object v4

    .line 290
    check-cast v4, Leti;

    .line 291
    .line 292
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    iput-object v4, v3, Letu;->i:Leti;

    .line 296
    .line 297
    iget v4, v3, Letu;->b:I

    .line 298
    .line 299
    or-int/2addr v4, v9

    .line 300
    iput v4, v3, Letu;->b:I

    .line 301
    .line 302
    iget-object v0, v0, Lssh;->d:Lj$/util/Optional;

    .line 303
    .line 304
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 305
    .line 306
    .line 307
    move-result v3

    .line 308
    if-eqz v3, :cond_b

    .line 309
    .line 310
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v3

    .line 314
    check-cast v3, Lssg;

    .line 315
    .line 316
    iget-boolean v3, v3, Lssg;->a:Z

    .line 317
    .line 318
    if-eqz v3, :cond_b

    .line 319
    .line 320
    move v6, v9

    .line 321
    :cond_b
    invoke-virtual {v2}, Laawz;->O()V

    .line 322
    .line 323
    .line 324
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 325
    .line 326
    check-cast v3, Letu;

    .line 327
    .line 328
    iput-boolean v6, v3, Letu;->g:Z

    .line 329
    .line 330
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 331
    .line 332
    .line 333
    move-result v3

    .line 334
    if-eqz v3, :cond_c

    .line 335
    .line 336
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    check-cast v3, Lssg;

    .line 341
    .line 342
    iget-object v3, v3, Lssg;->b:Ljava/lang/String;

    .line 343
    .line 344
    invoke-virtual {v2}, Laawz;->O()V

    .line 345
    .line 346
    .line 347
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 348
    .line 349
    check-cast v4, Letu;

    .line 350
    .line 351
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    iput-object v3, v4, Letu;->e:Ljava/lang/String;

    .line 355
    .line 356
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v0

    .line 360
    check-cast v0, Lssg;

    .line 361
    .line 362
    iget-object v0, v0, Lssg;->c:Ljava/lang/String;

    .line 363
    .line 364
    invoke-virtual {v2}, Laawz;->O()V

    .line 365
    .line 366
    .line 367
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 368
    .line 369
    check-cast v3, Letu;

    .line 370
    .line 371
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    iput-object v0, v3, Letu;->f:Ljava/lang/String;

    .line 375
    .line 376
    :cond_c
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    move-object v2, v0

    .line 381
    check-cast v2, Letu;

    .line 382
    .line 383
    iget-object v0, p0, Lssm;->m:Lssp;

    .line 384
    .line 385
    iget-object v3, p0, Lssm;->c:Ljava/util/Locale;

    .line 386
    .line 387
    invoke-virtual {v0, v3}, Lssp;->a(Ljava/util/Locale;)Lycb;

    .line 388
    .line 389
    .line 390
    move-result-object v8

    .line 391
    if-ne p1, v11, :cond_d

    .line 392
    .line 393
    invoke-interface {v8}, Lycb;->isDone()Z

    .line 394
    .line 395
    .line 396
    move-result v0

    .line 397
    if-nez v0, :cond_d

    .line 398
    .line 399
    sget-object v0, Lssm;->a:Lxhg;

    .line 400
    .line 401
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 402
    .line 403
    .line 404
    move-result-object v0

    .line 405
    check-cast v0, Lxhd;

    .line 406
    .line 407
    sget-object v1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 408
    .line 409
    invoke-interface {v0, v9, v1}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 410
    .line 411
    .line 412
    move-result-object v0

    .line 413
    check-cast v0, Lxhd;

    .line 414
    .line 415
    const/16 v1, 0x189

    .line 416
    .line 417
    const-string v2, "InteractiveFormatter.java"

    .line 418
    .line 419
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/InteractiveFormatter"

    .line 420
    .line 421
    const-string v4, "format"

    .line 422
    .line 423
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 424
    .line 425
    .line 426
    move-result-object v0

    .line 427
    check-cast v0, Lxhd;

    .line 428
    .line 429
    const-string v1, "Returning unformatted text, formatted not loaded yet. [SD]"

    .line 430
    .line 431
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 432
    .line 433
    .line 434
    invoke-static/range {p2 .. p3}, Lssm;->a(Lwyx;Ljava/lang/String;)Letv;

    .line 435
    .line 436
    .line 437
    move-result-object v0

    .line 438
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 439
    .line 440
    .line 441
    move-result-object v0

    .line 442
    goto :goto_2

    .line 443
    :cond_d
    new-instance v0, Lssk;

    .line 444
    .line 445
    move-object v1, p0

    .line 446
    move v4, p1

    .line 447
    move-object v5, p2

    .line 448
    move-object v6, p3

    .line 449
    move/from16 v3, p5

    .line 450
    .line 451
    invoke-direct/range {v0 .. v6}, Lssk;-><init>(Lssm;Letu;IILwyx;Ljava/lang/String;)V

    .line 452
    .line 453
    .line 454
    iget-object v1, p0, Lssm;->f:Ljava/util/concurrent/Executor;

    .line 455
    .line 456
    invoke-static {v8, v0, v1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 457
    .line 458
    .line 459
    move-result-object v0

    .line 460
    goto :goto_2

    .line 461
    :cond_e
    invoke-static/range {p2 .. p3}, Lssm;->a(Lwyx;Ljava/lang/String;)Letv;

    .line 462
    .line 463
    .line 464
    move-result-object v0

    .line 465
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    :goto_2
    return-object v0
.end method
