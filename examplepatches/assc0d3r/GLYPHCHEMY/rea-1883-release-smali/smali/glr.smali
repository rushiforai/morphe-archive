.class public final Lglr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomj;
.implements Lqzl;
.implements Lqpl;


# static fields
.field public static final a:Lxhg;

.field static final b:Lxaf;

.field private static final h:Lomh;

.field private static final i:Lomh;

.field private static volatile j:Lglr;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lfza;

.field public final e:Ljava/lang/Object;

.field public f:Lfyv;

.field public final g:Ljava/util/Set;

.field private final k:Lyce;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheSuperpacksManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lglr;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "contextual_ek"

    .line 10
    .line 11
    const-string v1, "animated_emoji"

    .line 12
    .line 13
    const-string v2, "emoji2expr"

    .line 14
    .line 15
    invoke-static {v2, v0, v1}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lglr;->b:Lxaf;

    .line 20
    .line 21
    const-string v0, "content_cache_superpacks_manifest_url"

    .line 22
    .line 23
    const-string v1, "https://www.gstatic.com/android/keyboard/modelpack/contentcache/202301301334/superpacks_manifest.json"

    .line 24
    .line 25
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lglr;->h:Lomh;

    .line 30
    .line 31
    const-string v0, "content_cache_superpacks_manifest_version"

    .line 32
    .line 33
    const-wide/32 v1, 0x7894ba95

    .line 34
    .line 35
    .line 36
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    sput-object v0, Lglr;->i:Lomh;

    .line 41
    .line 42
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lfza;Lyce;)V
    .locals 1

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
    iput-object v0, p0, Lglr;->e:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ljava/util/IdentityHashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/IdentityHashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-static {v0}, Ljava/util/Collections;->newSetFromMap(Ljava/util/Map;)Ljava/util/Set;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Lglr;->g:Ljava/util/Set;

    .line 21
    .line 22
    iput-object p1, p0, Lglr;->c:Landroid/content/Context;

    .line 23
    .line 24
    iput-object p2, p0, Lglr;->d:Lfza;

    .line 25
    .line 26
    iput-object p3, p0, Lglr;->k:Lyce;

    .line 27
    .line 28
    new-instance p0, Lfzs;

    .line 29
    .line 30
    const-string p1, "content_cache"

    .line 31
    .line 32
    invoke-direct {p0, p1}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    const/16 p1, 0x12c

    .line 36
    .line 37
    iput p1, p0, Lfzs;->e:I

    .line 38
    .line 39
    iput p1, p0, Lfzs;->f:I

    .line 40
    .line 41
    new-instance p1, Lfzt;

    .line 42
    .line 43
    invoke-direct {p1, p0}, Lfzt;-><init>(Lfzs;)V

    .line 44
    .line 45
    .line 46
    invoke-interface {p2, p1}, Lfza;->n(Lfzt;)V

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method public static c(Landroid/content/Context;)Lglr;
    .locals 6

    .line 1
    sget-object v0, Lglr;->j:Lglr;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lglr;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lglr;->j:Lglr;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lglr;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    sget v3, Lfyz;->a:I

    .line 19
    .line 20
    sget-object v3, Lfza;->b:Lnik;

    .line 21
    .line 22
    new-instance v4, Lfdr;

    .line 23
    .line 24
    const/16 v5, 0x9

    .line 25
    .line 26
    invoke-direct {v4, p0, v5}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v3, v4}, Lnik;->a(Lwsj;)Ljava/lang/Object;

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
    move-result-object v3

    .line 39
    iget-object v3, v3, Lnqa;->b:Lycf;

    .line 40
    .line 41
    invoke-direct {v0, v2, p0, v3}, Lglr;-><init>(Landroid/content/Context;Lfza;Lyce;)V

    .line 42
    .line 43
    .line 44
    const/4 p0, 0x5

    .line 45
    new-array p0, p0, [Lomh;

    .line 46
    .line 47
    sget-object v2, Lglr;->h:Lomh;

    .line 48
    .line 49
    const/4 v3, 0x0

    .line 50
    aput-object v2, p0, v3

    .line 51
    .line 52
    sget-object v2, Lglr;->i:Lomh;

    .line 53
    .line 54
    const/4 v3, 0x1

    .line 55
    aput-object v2, p0, v3

    .line 56
    .line 57
    sget-object v2, Lgkt;->a:Lomh;

    .line 58
    .line 59
    const/4 v3, 0x2

    .line 60
    aput-object v2, p0, v3

    .line 61
    .line 62
    sget-object v2, Lgjf;->r:Lomh;

    .line 63
    .line 64
    const/4 v3, 0x3

    .line 65
    aput-object v2, p0, v3

    .line 66
    .line 67
    sget-object v2, Lgjf;->i:Lomh;

    .line 68
    .line 69
    const/4 v3, 0x4

    .line 70
    aput-object v2, p0, v3

    .line 71
    .line 72
    sget-object v2, Lomk;->a:Lomh;

    .line 73
    .line 74
    sget-object v2, Lomq;->a:Lomq;

    .line 75
    .line 76
    invoke-virtual {v2, v0, p0}, Lomq;->o(Lomj;[Lomh;)V

    .line 77
    .line 78
    .line 79
    iget-object p0, v0, Lglr;->c:Landroid/content/Context;

    .line 80
    .line 81
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    const v2, 0x7f14093a

    .line 86
    .line 87
    .line 88
    const v3, 0x7f140975

    .line 89
    .line 90
    .line 91
    filled-new-array {v2, v3}, [I

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    invoke-virtual {p0, v0, v2}, Lqzm;->ab(Lqzl;[I)V

    .line 96
    .line 97
    .line 98
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    const-class v2, Lphn;

    .line 103
    .line 104
    sget-object v3, Lnqi;->b:Lnqi;

    .line 105
    .line 106
    invoke-virtual {p0, v0, v2, v3}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 107
    .line 108
    .line 109
    sput-object v0, Lglr;->j:Lglr;

    .line 110
    .line 111
    :cond_0
    monitor-exit v1

    .line 112
    goto :goto_1

    .line 113
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 114
    throw p0

    .line 115
    :catchall_0
    move-exception p0

    .line 116
    goto :goto_0

    .line 117
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final d()Lwrk;
    .locals 8

    .line 1
    iget-object v0, p0, Lglr;->e:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lglr;->f:Lfyv;

    .line 5
    .line 6
    if-eqz v1, :cond_3

    .line 7
    .line 8
    new-instance p0, Lwza;

    .line 9
    .line 10
    const/4 v2, 0x4

    .line 11
    invoke-direct {p0, v2}, Lwza;-><init>(I)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1}, Lfyv;->h()Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    if-eqz v3, :cond_1

    .line 27
    .line 28
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    check-cast v3, Ljava/lang/String;

    .line 33
    .line 34
    invoke-virtual {v1, v3}, Lfyv;->e(Ljava/lang/String;)Lulo;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    invoke-virtual {v4}, Lulo;->n()Lukc;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    const-string v5, "label"

    .line 43
    .line 44
    const/4 v6, 0x0

    .line 45
    invoke-virtual {v4, v5, v6}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 50
    .line 51
    .line 52
    move-result v5

    .line 53
    if-nez v5, :cond_0

    .line 54
    .line 55
    invoke-virtual {v1, v3}, Lfyv;->f(Ljava/lang/String;)Ljava/io/File;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    invoke-virtual {p0, v4, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 64
    .line 65
    const-string v1, "Required label not found."

    .line 66
    .line 67
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    throw p0

    .line 71
    :cond_1
    new-instance v2, Lglq;

    .line 72
    .line 73
    const/4 v3, 0x1

    .line 74
    invoke-virtual {p0, v3}, Lwza;->f(Z)Lwze;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    const-string v3, "ContentCacheSuperpacksManager.java"

    .line 79
    .line 80
    invoke-virtual {v1}, Lfyv;->d()Luld;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    if-nez v4, :cond_2

    .line 85
    .line 86
    sget-object v4, Lglr;->a:Lxhg;

    .line 87
    .line 88
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    check-cast v4, Lxhd;

    .line 93
    .line 94
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheSuperpacksManager"

    .line 95
    .line 96
    const-string v6, "getManifestVersion"

    .line 97
    .line 98
    const/16 v7, 0x10a

    .line 99
    .line 100
    invoke-interface {v4, v5, v6, v7, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, Lxhd;

    .line 105
    .line 106
    const-string v4, "PackSet %s is not associated to any superpack"

    .line 107
    .line 108
    invoke-interface {v3, v4, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    const/4 v1, -0x1

    .line 112
    goto :goto_1

    .line 113
    :cond_2
    invoke-virtual {v4}, Luld;->a()I

    .line 114
    .line 115
    .line 116
    move-result v1

    .line 117
    :goto_1
    invoke-direct {v2, p0, v1}, Lglq;-><init>(Lwze;I)V

    .line 118
    .line 119
    .line 120
    new-instance p0, Lwrt;

    .line 121
    .line 122
    invoke-direct {p0, v2}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    monitor-exit v0

    .line 126
    goto :goto_2

    .line 127
    :cond_3
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 128
    invoke-virtual {p0}, Lglr;->e()V

    .line 129
    .line 130
    .line 131
    sget-object p0, Lwpr;->a:Lwpr;

    .line 132
    .line 133
    :goto_2
    return-object p0

    .line 134
    :goto_3
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 135
    throw p0

    .line 136
    :catchall_0
    move-exception p0

    .line 137
    goto :goto_3
.end method

.method final e()V
    .locals 5

    .line 1
    invoke-static {}, Lukh;->j()Lukg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lglr;->h:Lomh;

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
    const/4 v1, 0x2

    .line 20
    invoke-virtual {v0, v1}, Lukg;->g(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Lukg;->a()Lukh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget-object v1, Lglr;->i:Lomh;

    .line 28
    .line 29
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Ljava/lang/Long;

    .line 34
    .line 35
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    iget-object v2, p0, Lglr;->d:Lfza;

    .line 40
    .line 41
    const-string v3, "content_cache"

    .line 42
    .line 43
    invoke-interface {v2, v3, v1, v0}, Lfza;->i(Ljava/lang/String;ILukh;)Lycb;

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
    sget-object v1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 52
    .line 53
    const-string v2, "Registered manifest: %s"

    .line 54
    .line 55
    invoke-virtual {v0, v1, v2}, Lorm;->I(Ljava/util/logging/Level;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    new-instance v1, Lfxv;

    .line 59
    .line 60
    const/16 v2, 0xa

    .line 61
    .line 62
    invoke-direct {v1, p0, v2}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    iget-object v2, p0, Lglr;->k:Lyce;

    .line 66
    .line 67
    invoke-virtual {v0, v1, v2}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    new-instance v1, Lfxv;

    .line 72
    .line 73
    const/16 v3, 0xb

    .line 74
    .line 75
    invoke-direct {v1, p0, v3}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v0, v1, v2}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    new-instance v1, Lorv;

    .line 83
    .line 84
    invoke-direct {v1}, Lorv;-><init>()V

    .line 85
    .line 86
    .line 87
    new-instance v3, Lgbb;

    .line 88
    .line 89
    const/4 v4, 0x5

    .line 90
    invoke-direct {v3, p0, v4}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v1, v3}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 94
    .line 95
    .line 96
    new-instance p0, Lglp;

    .line 97
    .line 98
    const/4 v3, 0x0

    .line 99
    invoke-direct {p0, v3}, Lglp;-><init>(I)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v1, p0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 103
    .line 104
    .line 105
    iput-object v2, v1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 106
    .line 107
    invoke-virtual {v1}, Lorv;->a()Lorh;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    invoke-virtual {v0, p0}, Lorm;->E(Lorh;)V

    .line 112
    .line 113
    .line 114
    return-void
.end method

.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    const-string p0, "ContentCacheSuperpacksManager.onClear"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic ej(Lqph;)V
    .locals 1

    .line 1
    const-string v0, "ContentCacheSuperpacksManager.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lphn;

    .line 7
    .line 8
    invoke-virtual {p0}, Lglr;->e()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lglr;->e()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final gp(Lqzm;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lglr;->e()V

    .line 2
    .line 3
    .line 4
    return-void
.end method
