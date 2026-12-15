.class public final Lhjb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field protected static volatile a:Lhjb;


# instance fields
.field protected final b:Lhit;

.field protected final c:Lhip;

.field public final d:Ljava/lang/Object;

.field public e:Lfyv;

.field public final f:Lhjf;

.field public final g:Lhin;

.field private final h:Ljava/util/concurrent/ExecutorService;

.field private final i:Lphl;

.field private final j:Lhiw;


# direct methods
.method private constructor <init>(Landroid/content/Context;Lhin;)V
    .locals 7

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v2, v0, Lnqa;->c:Lycf;

    .line 6
    .line 7
    invoke-static {p1}, Lfyz;->a(Landroid/content/Context;)Lfza;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    new-instance v6, Lfgf;

    .line 12
    .line 13
    const/16 v0, 0x14

    .line 14
    .line 15
    invoke-direct {v6, p1, v0}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    new-instance v0, Lhit;

    .line 19
    .line 20
    sget-object v4, Lhiy;->a:Lomh;

    .line 21
    .line 22
    sget-object v5, Lhiy;->b:Lomh;

    .line 23
    .line 24
    move-object v3, p2

    .line 25
    invoke-direct/range {v0 .. v6}, Lhit;-><init>(Lfza;Ljava/util/concurrent/ExecutorService;Lhin;Lomh;Lomh;Ljava/util/function/Supplier;)V

    .line 26
    .line 27
    .line 28
    const/4 p2, 0x2

    .line 29
    new-array p2, p2, [Lomh;

    .line 30
    .line 31
    iget-object v4, v0, Lhit;->b:Lomh;

    .line 32
    .line 33
    const/4 v5, 0x0

    .line 34
    aput-object v4, p2, v5

    .line 35
    .line 36
    const/4 v4, 0x1

    .line 37
    iget-object v6, v0, Lhit;->c:Lomh;

    .line 38
    .line 39
    aput-object v6, p2, v4

    .line 40
    .line 41
    invoke-static {v0, p2}, Lomk;->k(Lomj;[Lomh;)V

    .line 42
    .line 43
    .line 44
    iget-object p2, v0, Lhit;->e:Lrjg;

    .line 45
    .line 46
    sget-object v4, Lnqi;->b:Lnqi;

    .line 47
    .line 48
    invoke-virtual {p2, v4}, Lrjg;->e(Ljava/util/concurrent/Executor;)V

    .line 49
    .line 50
    .line 51
    new-instance p2, Lhip;

    .line 52
    .line 53
    invoke-direct {p2, v1, v2, v3}, Lhip;-><init>(Lfza;Ljava/util/concurrent/ExecutorService;Lhin;)V

    .line 54
    .line 55
    .line 56
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    new-instance v1, Ljava/lang/Object;

    .line 60
    .line 61
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 62
    .line 63
    .line 64
    iput-object v1, p0, Lhjb;->d:Ljava/lang/Object;

    .line 65
    .line 66
    new-instance v1, Lhja;

    .line 67
    .line 68
    invoke-direct {v1, p0, v5}, Lhja;-><init>(Lhjb;I)V

    .line 69
    .line 70
    .line 71
    iput-object v1, p0, Lhjb;->j:Lhiw;

    .line 72
    .line 73
    iput-object v3, p0, Lhjb;->g:Lhin;

    .line 74
    .line 75
    iput-object v0, p0, Lhjb;->b:Lhit;

    .line 76
    .line 77
    iput-object p2, p0, Lhjb;->c:Lhip;

    .line 78
    .line 79
    sget-object v3, Lfza;->a:Lfyv;

    .line 80
    .line 81
    iput-object v3, p0, Lhjb;->e:Lfyv;

    .line 82
    .line 83
    iput-object v2, p0, Lhjb;->h:Ljava/util/concurrent/ExecutorService;

    .line 84
    .line 85
    new-instance v3, Lhjf;

    .line 86
    .line 87
    invoke-direct {v3, p0, p1}, Lhjf;-><init>(Lhjb;Landroid/content/Context;)V

    .line 88
    .line 89
    .line 90
    iput-object v3, p0, Lhjb;->f:Lhjf;

    .line 91
    .line 92
    new-instance p1, Lphl;

    .line 93
    .line 94
    new-instance v4, Lhfo;

    .line 95
    .line 96
    const/4 v6, 0x3

    .line 97
    invoke-direct {v4, v6}, Lhfo;-><init>(I)V

    .line 98
    .line 99
    .line 100
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    new-instance v6, Lhiz;

    .line 104
    .line 105
    invoke-direct {v6, v3, v5}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    invoke-direct {p1, v4, v6}, Lphl;-><init>(Ljava/util/function/Function;Ljava/util/function/Consumer;)V

    .line 109
    .line 110
    .line 111
    iput-object p1, p0, Lhjb;->i:Lphl;

    .line 112
    .line 113
    invoke-virtual {p1, v2}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v0, v1}, Lhix;->n(Lhiw;)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {p2, v1}, Lhix;->n(Lhiw;)V

    .line 120
    .line 121
    .line 122
    sget-object p1, Lobw;->b:Lobw;

    .line 123
    .line 124
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {p0}, Lhjb;->d()V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p0}, Lhjb;->e()V

    .line 131
    .line 132
    .line 133
    return-void
.end method

.method public static a(Landroid/content/Context;)Lhjb;
    .locals 3

    .line 1
    sget-object v0, Lhjb;->a:Lhjb;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lhjb;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lhjb;->a:Lhjb;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lhjb;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    new-instance v2, Lhin;

    .line 19
    .line 20
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 21
    .line 22
    .line 23
    invoke-direct {v0, p0, v2}, Lhjb;-><init>(Landroid/content/Context;Lhin;)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lhjb;->a:Lhjb;

    .line 27
    .line 28
    :cond_0
    monitor-exit v1

    .line 29
    goto :goto_1

    .line 30
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    throw p0

    .line 32
    :catchall_0
    move-exception p0

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    :goto_1
    return-object v0
.end method

.method public static c(Ljava/util/List;)Ljava/util/Set;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lpho;

    .line 21
    .line 22
    invoke-static {v1}, Lhjc;->c(Lpho;)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    invoke-static {v1}, Lhjc;->a(Lpho;)Lskw;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    invoke-static {}, Lrjw;->a()Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-eqz v2, :cond_0

    .line 40
    .line 41
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    const-string v2, "-x-gesture"

    .line 50
    .line 51
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    invoke-static {v1}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    :cond_0
    goto :goto_0

    .line 63
    :cond_1
    return-object v0
.end method


# virtual methods
.method public final b()Lycb;
    .locals 3

    .line 1
    const/4 v0, 0x2

    .line 2
    new-array v0, v0, [Lycb;

    .line 3
    .line 4
    iget-object v1, p0, Lhjb;->b:Lhit;

    .line 5
    .line 6
    invoke-virtual {v1}, Lhix;->i()Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object v1, v0, v2

    .line 12
    .line 13
    iget-object p0, p0, Lhjb;->c:Lhip;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Lhix;->i()Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    const/4 v1, 0x1

    .line 29
    aput-object p0, v0, v1

    .line 30
    .line 31
    invoke-static {v0}, Lxku;->af([Lycb;)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public final d()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lhjb;->b()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lhaq;

    .line 6
    .line 7
    const/4 v2, 0x3

    .line 8
    invoke-direct {v1, p0, v2}, Lhaq;-><init>(Lhjb;I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lhjb;->h:Ljava/util/concurrent/ExecutorService;

    .line 12
    .line 13
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    const-string p2, "lastOpenedPacks:"

    .line 2
    .line 3
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p2, p0, Lhjb;->d:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter p2

    .line 9
    :try_start_0
    iget-object v0, p0, Lhjb;->e:Lfyv;

    .line 10
    .line 11
    invoke-virtual {v0}, Lfyv;->h()Ljava/util/Set;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    monitor-exit p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Ljava/lang/String;

    .line 31
    .line 32
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    const-string v1, "  "

    .line 37
    .line 38
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    iget-object p2, p0, Lhjb;->b:Lhit;

    .line 47
    .line 48
    invoke-virtual {p2}, Lhix;->o()Z

    .line 49
    .line 50
    .line 51
    move-result p2

    .line 52
    new-instance v0, Ljava/lang/StringBuilder;

    .line 53
    .line 54
    const-string v1, "isCacheLoaded: online("

    .line 55
    .line 56
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    const/16 p2, 0x29

    .line 63
    .line 64
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    iget-object p0, p0, Lhjb;->c:Lhip;

    .line 75
    .line 76
    if-eqz p0, :cond_1

    .line 77
    .line 78
    invoke-virtual {p0}, Lhix;->o()Z

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    new-instance v0, Ljava/lang/StringBuilder;

    .line 83
    .line 84
    const-string v1, "isCacheLoaded: offline("

    .line 85
    .line 86
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    :cond_1
    return-void

    .line 103
    :goto_1
    :try_start_1
    monitor-exit p2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 104
    throw p0

    .line 105
    :catchall_0
    move-exception p0

    .line 106
    goto :goto_1
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 107
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhjb;->b:Lhit;

    .line 2
    .line 3
    invoke-virtual {v0}, Lhit;->d()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lhjb;->c:Lhip;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lhip;->d()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final f(Lwrm;Lskw;ZLhiw;)Limy;
    .locals 3

    .line 1
    iget-object v0, p0, Lhjb;->c:Lhip;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    move-object v0, v1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {v0, p2}, Lhix;->q(Lskw;)Limy;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    :goto_0
    iget-object p0, p0, Lhjb;->b:Lhit;

    .line 13
    .line 14
    invoke-virtual {p0, p2}, Lhix;->q(Lskw;)Limy;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-interface {p1, v0}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_1

    .line 25
    .line 26
    move-object v0, v1

    .line 27
    :cond_1
    if-eqz p2, :cond_2

    .line 28
    .line 29
    invoke-interface {p1, p2}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    if-nez p1, :cond_2

    .line 34
    .line 35
    move-object p2, v1

    .line 36
    :cond_2
    if-eqz p2, :cond_3

    .line 37
    .line 38
    move-object v1, p2

    .line 39
    goto :goto_3

    .line 40
    :cond_3
    if-eqz v0, :cond_5

    .line 41
    .line 42
    if-eqz p3, :cond_4

    .line 43
    .line 44
    invoke-virtual {p0}, Lhit;->f()V

    .line 45
    .line 46
    .line 47
    :cond_4
    move-object v1, v0

    .line 48
    goto :goto_3

    .line 49
    :cond_5
    if-eqz p3, :cond_7

    .line 50
    .line 51
    if-eqz p4, :cond_6

    .line 52
    .line 53
    iget-object p1, p0, Lhix;->l:Ljava/lang/Object;

    .line 54
    .line 55
    monitor-enter p1

    .line 56
    :try_start_0
    iget-object p2, p0, Lhix;->k:Ljava/util/Set;

    .line 57
    .line 58
    invoke-interface {p2, p4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    monitor-exit p1

    .line 62
    goto :goto_2

    .line 63
    :goto_1
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    throw p0

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    goto :goto_1

    .line 67
    :cond_6
    :goto_2
    invoke-virtual {p0}, Lhit;->f()V

    .line 68
    .line 69
    .line 70
    :cond_7
    :goto_3
    return-object v1
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "HandwritingSuperpacksManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
