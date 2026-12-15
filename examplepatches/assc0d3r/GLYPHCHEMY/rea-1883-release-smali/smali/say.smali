.class public final Lsay;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsba;
.implements Lomf;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lona;

.field public static final c:Lona;

.field public static final d:Lomh;

.field private static final k:Ljava/util/regex/Pattern;


# instance fields
.field public final e:Landroid/content/Context;

.field public final f:Lqbo;

.field public final g:Lqbu;

.field public final h:Ljava/util/concurrent/Executor;

.field public final i:Lqhw;

.field public final j:Lluk;

.field private final l:Lsau;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/localcomputation/LocalComputationTaskManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsay;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "^[a-zA-Z0-9-_.]{1,100}$"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lsay;->k:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    const-string v0, "lc_task_config_list"

    .line 18
    .line 19
    sget-object v1, Lzma;->a:Lzma;

    .line 20
    .line 21
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lsay;->b:Lona;

    .line 26
    .line 27
    const-string v0, "lc_sideloaded_task_config_list"

    .line 28
    .line 29
    sget-object v1, Lzma;->a:Lzma;

    .line 30
    .line 31
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lsay;->c:Lona;

    .line 36
    .line 37
    const-string v0, "lc_testing_mode"

    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    sput-object v0, Lsay;->d:Lomh;

    .line 45
    .line 46
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqbo;Lqbu;Lsau;Ljava/util/concurrent/Executor;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsay;->e:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lsay;->f:Lqbo;

    .line 7
    .line 8
    iput-object p3, p0, Lsay;->g:Lqbu;

    .line 9
    .line 10
    iput-object p5, p0, Lsay;->h:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    iput-object p4, p0, Lsay;->l:Lsau;

    .line 13
    .line 14
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    sget-object p2, Lzma;->a:Lzma;

    .line 19
    .line 20
    sget-object p3, Lnzx;->a:Lxhg;

    .line 21
    .line 22
    new-instance p3, Lnzv;

    .line 23
    .line 24
    const-string p4, "lc_task_manager"

    .line 25
    .line 26
    const-string v0, "shared/lc_config_list.pb"

    .line 27
    .line 28
    invoke-direct {p3, p1, p4, v0, p2}, Lnzv;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Laayi;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p3, p5}, Lnzv;->b(Ljava/util/concurrent/Executor;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p3}, Lnzv;->c()Lluk;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iput-object p1, p0, Lsay;->j:Lluk;

    .line 39
    .line 40
    iput-object p6, p0, Lsay;->i:Lqhw;

    .line 41
    .line 42
    return-void
.end method

.method public static a(Lzma;Ljava/lang/String;)Ltwu;
    .locals 3

    .line 1
    sget-object v0, Ltwu;->a:Ltwu;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Ltwu;

    .line 13
    .line 14
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iget v2, v1, Ltwu;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Ltwu;->b:I

    .line 22
    .line 23
    iput-object p1, v1, Ltwu;->c:Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {p0}, Lsay;->b(Lzma;)Lwze;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {p0}, Lwze;->d()Lwyn;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    new-instance p1, Lrhm;

    .line 34
    .line 35
    const/4 v1, 0x2

    .line 36
    invoke-direct {p1, v1}, Lrhm;-><init>(I)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 40
    .line 41
    .line 42
    new-instance v1, Lxau;

    .line 43
    .line 44
    invoke-direct {v1, p0, p1}, Lxau;-><init>(Ljava/lang/Iterable;Lwqz;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast p0, Ltwu;

    .line 53
    .line 54
    invoke-virtual {p0}, Ltwu;->b()V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Ltwu;->j:Laaxu;

    .line 58
    .line 59
    invoke-static {v1, p0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    check-cast p0, Ltwu;

    .line 67
    .line 68
    return-object p0
.end method

.method public static b(Lzma;)Lwze;
    .locals 7

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lzma;->b:Laaxu;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_2

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lzlz;

    .line 23
    .line 24
    sget-object v2, Lsay;->k:Ljava/util/regex/Pattern;

    .line 25
    .line 26
    iget-object v3, v1, Lzlz;->c:Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v2, v3}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-virtual {v2}, Ljava/util/regex/Matcher;->find()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    const-string v3, "getIdConfigMap"

    .line 37
    .line 38
    const-string v4, "com/google/android/libraries/inputmethod/trainingcache/localcomputation/LocalComputationTaskManager"

    .line 39
    .line 40
    const-string v5, "LocalComputationTaskManager.java"

    .line 41
    .line 42
    if-nez v2, :cond_0

    .line 43
    .line 44
    sget-object v2, Lsay;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    check-cast v2, Lxhd;

    .line 51
    .line 52
    const/16 v6, 0x1df

    .line 53
    .line 54
    invoke-interface {v2, v4, v3, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    check-cast v2, Lxhd;

    .line 59
    .line 60
    iget-object v1, v1, Lzlz;->c:Ljava/lang/String;

    .line 61
    .line 62
    const-string v3, "Invalid task id: %s"

    .line 63
    .line 64
    invoke-interface {v2, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_0
    iget-object v2, v1, Lzlz;->c:Ljava/lang/String;

    .line 69
    .line 70
    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    if-eqz v2, :cond_1

    .line 75
    .line 76
    sget-object v2, Lsay;->a:Lxhg;

    .line 77
    .line 78
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    check-cast v2, Lxhd;

    .line 83
    .line 84
    const/16 v6, 0x1e3

    .line 85
    .line 86
    invoke-interface {v2, v4, v3, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    check-cast v2, Lxhd;

    .line 91
    .line 92
    iget-object v1, v1, Lzlz;->c:Ljava/lang/String;

    .line 93
    .line 94
    const-string v3, "Local computation task config %s already existed"

    .line 95
    .line 96
    invoke-interface {v2, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    :cond_1
    :goto_1
    goto :goto_0

    .line 100
    :cond_2
    invoke-static {v0}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    return-object p0
.end method

.method public static d()Lzma;
    .locals 3

    .line 1
    sget-object v0, Lzma;->a:Lzma;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lsay;->b:Lona;

    .line 8
    .line 9
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Lzma;

    .line 14
    .line 15
    iget-object v1, v1, Lzma;->b:Laaxu;

    .line 16
    .line 17
    sget-object v2, Lsay;->c:Lona;

    .line 18
    .line 19
    invoke-virtual {v2}, Lona;->l()Laayi;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Lzma;

    .line 24
    .line 25
    iget-object v2, v2, Lzma;->b:Laaxu;

    .line 26
    .line 27
    invoke-static {v1, v2}, Lwxp;->a(Ljava/lang/Iterable;Ljava/lang/Iterable;)Lwxp;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-virtual {v0, v1}, Laawz;->cp(Ljava/lang/Iterable;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lzma;

    .line 39
    .line 40
    return-object v0
.end method

.method static l(Lzlz;)Llue;
    .locals 8

    .line 1
    iget-object v0, p0, Lzlz;->c:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Lzlz;->f:Lzly;

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    sget-object v1, Lzly;->a:Lzly;

    .line 8
    .line 9
    :cond_0
    iget-object v1, v1, Lzly;->c:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v2, p0, Lzlz;->c:Ljava/lang/String;

    .line 12
    .line 13
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    new-instance v3, Llud;

    .line 18
    .line 19
    invoke-direct {v3}, Llud;-><init>()V

    .line 20
    .line 21
    .line 22
    const-string v4, "NEBULAE_LC-"

    .line 23
    .line 24
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-virtual {v3, v2}, Llud;->e(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-static {v2}, Lpjh;->aF(Ljava/lang/String;)I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    iput v2, v3, Llud;->a:I

    .line 36
    .line 37
    iget-object v2, p0, Lzlz;->d:Lzmc;

    .line 38
    .line 39
    if-nez v2, :cond_1

    .line 40
    .line 41
    sget-object v2, Lzmc;->a:Lzmc;

    .line 42
    .line 43
    :cond_1
    iget v4, v2, Lzmc;->b:I

    .line 44
    .line 45
    invoke-static {v4}, La;->aH(I)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    const/4 v5, 0x1

    .line 50
    if-nez v4, :cond_2

    .line 51
    .line 52
    move v4, v5

    .line 53
    :cond_2
    add-int/lit8 v4, v4, -0x1

    .line 54
    .line 55
    iget-wide v6, v2, Lzmc;->c:J

    .line 56
    .line 57
    new-instance v2, Llui;

    .line 58
    .line 59
    invoke-direct {v2, v4, v6, v7}, Llui;-><init>(IJ)V

    .line 60
    .line 61
    .line 62
    iput-object v2, v3, Llud;->f:Llui;

    .line 63
    .line 64
    invoke-static {v0, v1}, Lnrp;->ad(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    invoke-static {v0, v1}, Lnrp;->ac(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;

    .line 69
    .line 70
    .line 71
    move-result-object v4

    .line 72
    const-string v6, "appfiles:/nebulae/lc"

    .line 73
    .line 74
    const-string v7, "output"

    .line 75
    .line 76
    filled-new-array {v6, v0, v1, v7}, [Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    invoke-static {v0}, Lxzf;->a([Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    invoke-virtual {v3, v2, v4, v0}, Llud;->d(Landroid/net/Uri;Landroid/net/Uri;Landroid/net/Uri;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p0}, Laavp;->j()[B

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    invoke-virtual {v3, v0}, Llud;->b([B)V

    .line 96
    .line 97
    .line 98
    iget v0, p0, Lzlz;->b:I

    .line 99
    .line 100
    and-int/lit8 v0, v0, 0x8

    .line 101
    .line 102
    if-eqz v0, :cond_5

    .line 103
    .line 104
    iget-object v0, p0, Lzlz;->e:Lzmb;

    .line 105
    .line 106
    if-nez v0, :cond_3

    .line 107
    .line 108
    sget-object v0, Lzmb;->a:Lzmb;

    .line 109
    .line 110
    :cond_3
    iget-boolean v0, v0, Lzmb;->b:Z

    .line 111
    .line 112
    iget-object p0, p0, Lzlz;->e:Lzmb;

    .line 113
    .line 114
    if-nez p0, :cond_4

    .line 115
    .line 116
    sget-object p0, Lzmb;->a:Lzmb;

    .line 117
    .line 118
    :cond_4
    iget-boolean p0, p0, Lzmb;->c:Z

    .line 119
    .line 120
    new-instance v1, Lluf;

    .line 121
    .line 122
    invoke-direct {v1, v0, p0, v5}, Lluf;-><init>(ZZZ)V

    .line 123
    .line 124
    .line 125
    iput-object v1, v3, Llud;->e:Lluf;

    .line 126
    .line 127
    :cond_5
    invoke-virtual {v3}, Llud;->a()Llue;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    return-object p0
.end method


# virtual methods
.method final c()Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lsay;->j:Lluk;

    .line 2
    .line 3
    invoke-virtual {v0}, Lluk;->h()Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Lqfv;

    .line 12
    .line 13
    const/4 v2, 0x5

    .line 14
    invoke-direct {v1, p0, v2}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    iget-object v2, p0, Lsay;->h:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    invoke-virtual {v0, v1, v2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    new-instance v1, Lsnv;

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    invoke-direct {v1, p0, v2}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    sget-object p0, Lyav;->a:Lyav;

    .line 30
    .line 31
    invoke-virtual {v0, v1, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final e(Lzlz;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lsay;->l:Lsau;

    .line 2
    .line 3
    invoke-static {p1}, Lsay;->l(Lzlz;)Llue;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Lsau;->a(Llue;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-static {v2}, Lorm;->i(Lycb;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    new-instance v3, Llax;

    .line 16
    .line 17
    const/16 v4, 0xd

    .line 18
    .line 19
    invoke-direct {v3, v4}, Llax;-><init>(I)V

    .line 20
    .line 21
    .line 22
    iget-object v4, v0, Lsau;->b:Ljava/util/concurrent/Executor;

    .line 23
    .line 24
    invoke-virtual {v2, v3, v4}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    new-instance v3, Lrxx;

    .line 29
    .line 30
    const/4 v5, 0x4

    .line 31
    const/4 v6, 0x0

    .line 32
    invoke-direct {v3, v0, v1, v5, v6}, Lrxx;-><init>(Lsau;Llue;I[B)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v2, v3, v4}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 36
    .line 37
    .line 38
    sget-object v0, Lsbl;->C:Lsbl;

    .line 39
    .line 40
    iget-object p1, p1, Lzlz;->c:Ljava/lang/String;

    .line 41
    .line 42
    const/4 v1, 0x1

    .line 43
    new-array v1, v1, [Ljava/lang/Object;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    aput-object p1, v1, v2

    .line 47
    .line 48
    iget-object p0, p0, Lsay;->i:Lqhw;

    .line 49
    .line 50
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    return-void
.end method

.method public final flagUpdated(Lomh;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lsay;->c()Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lryy;

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    invoke-direct {v0, p0, v1}, Lryy;-><init>(Lsay;I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lsay;->h:Ljava/util/concurrent/Executor;

    .line 12
    .line 13
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final g(Lzlz;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lsay;->l:Lsau;

    .line 2
    .line 3
    invoke-static {p1}, Lsay;->l(Lzlz;)Llue;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Lsau;->a(Llue;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-static {v2}, Lorm;->i(Lycb;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    new-instance v3, Llax;

    .line 16
    .line 17
    const/16 v4, 0xe

    .line 18
    .line 19
    invoke-direct {v3, v4}, Llax;-><init>(I)V

    .line 20
    .line 21
    .line 22
    iget-object v4, v0, Lsau;->b:Ljava/util/concurrent/Executor;

    .line 23
    .line 24
    invoke-virtual {v2, v3, v4}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    new-instance v3, Lrxx;

    .line 29
    .line 30
    const/4 v5, 0x3

    .line 31
    invoke-direct {v3, v0, v1, v5}, Lrxx;-><init>(Lsau;Llue;I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v2, v3, v4}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 35
    .line 36
    .line 37
    sget-object v0, Lsbl;->B:Lsbl;

    .line 38
    .line 39
    iget-object p1, p1, Lzlz;->c:Ljava/lang/String;

    .line 40
    .line 41
    const/4 v1, 0x1

    .line 42
    new-array v1, v1, [Ljava/lang/Object;

    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    aput-object p1, v1, v2

    .line 46
    .line 47
    iget-object p0, p0, Lsay;->i:Lqhw;

    .line 48
    .line 49
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 2

    .line 1
    const-string p1, "LocalComputationTaskManager.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Lsay;->c()Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    new-instance p2, Lqfv;

    .line 15
    .line 16
    const/4 v0, 0x4

    .line 17
    invoke-direct {p2, p0, v0}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    sget-object v1, Lyav;->a:Lyav;

    .line 21
    .line 22
    invoke-virtual {p1, p2, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    new-instance p2, Lgcr;

    .line 27
    .line 28
    invoke-direct {p2, p0, v0}, Lgcr;-><init>(Lsay;I)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1, p2, v1}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 32
    .line 33
    .line 34
    sget-object p1, Lsay;->b:Lona;

    .line 35
    .line 36
    iget-object p2, p0, Lsay;->h:Ljava/util/concurrent/Executor;

    .line 37
    .line 38
    invoke-virtual {p1, p0, p2}, Lona;->j(Lomf;Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    sget-object p1, Lsay;->c:Lona;

    .line 42
    .line 43
    invoke-virtual {p1, p0, p2}, Lona;->j(Lomf;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    .line 46
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :catchall_0
    move-exception p0

    .line 51
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 52
    .line 53
    .line 54
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "LocalComputationTaskManager.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    sget-object v0, Lsay;->b:Lona;

    .line 7
    .line 8
    invoke-virtual {v0, p0}, Lona;->k(Lomf;)V

    .line 9
    .line 10
    .line 11
    sget-object v0, Lsay;->c:Lona;

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Lona;->k(Lomf;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lsay;->g:Lqbu;

    .line 17
    .line 18
    const-string v0, "nebulae-lc-artifacts"

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lqbu;->f(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    const-string v0, "nebulae-lc-sideloaded-artifacts"

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Lqbu;->f(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    .line 28
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 29
    .line 30
    .line 31
    return-void

    .line 32
    :catchall_0
    move-exception p0

    .line 33
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 34
    .line 35
    .line 36
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h(Lzlz;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lzlz;->c:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p1, Lzlz;->f:Lzly;

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    sget-object v1, Lzly;->a:Lzly;

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Lsay;->e:Landroid/content/Context;

    .line 10
    .line 11
    iget-object v1, v1, Lzly;->c:Ljava/lang/String;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lnrp;->ac(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {p0, v0}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    new-instance v0, Ljava/io/File;

    .line 22
    .line 23
    const-string v1, "custom_config.pb"

    .line 24
    .line 25
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget p0, p1, Lzlz;->b:I

    .line 29
    .line 30
    and-int/lit8 p0, p0, 0x40

    .line 31
    .line 32
    if-eqz p0, :cond_2

    .line 33
    .line 34
    sget-object p0, Lskp;->b:Lskp;

    .line 35
    .line 36
    iget-object p1, p1, Lzlz;->h:Laavs;

    .line 37
    .line 38
    if-nez p1, :cond_1

    .line 39
    .line 40
    sget-object p1, Laavs;->a:Laavs;

    .line 41
    .line 42
    :cond_1
    iget-object p1, p1, Laavs;->c:Laawg;

    .line 43
    .line 44
    invoke-virtual {p1}, Laawg;->A()[B

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-virtual {p0, p1, v0}, Lskp;->j([BLjava/io/File;)Z

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    sget-object p0, Lskp;->b:Lskp;

    .line 53
    .line 54
    const/4 p1, 0x0

    .line 55
    invoke-virtual {p0, v0, p1}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 56
    .line 57
    .line 58
    :goto_0
    return-void
.end method

.method public final j(Lzlz;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lzlz;->c:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p1, Lzlz;->f:Lzly;

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    sget-object v1, Lzly;->a:Lzly;

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Lsay;->e:Landroid/content/Context;

    .line 10
    .line 11
    iget-object v1, v1, Lzly;->c:Ljava/lang/String;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lnrp;->ac(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {p0, v0}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    new-instance v0, Ljava/io/File;

    .line 22
    .line 23
    const-string v1, "resumption_token.pb"

    .line 24
    .line 25
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget p0, p1, Lzlz;->b:I

    .line 29
    .line 30
    and-int/lit16 p0, p0, 0x80

    .line 31
    .line 32
    if-eqz p0, :cond_2

    .line 33
    .line 34
    sget-object p0, Lskp;->b:Lskp;

    .line 35
    .line 36
    iget-object p1, p1, Lzlz;->i:Laavs;

    .line 37
    .line 38
    if-nez p1, :cond_1

    .line 39
    .line 40
    sget-object p1, Laavs;->a:Laavs;

    .line 41
    .line 42
    :cond_1
    invoke-virtual {p0, v0, p1}, Lskp;->k(Ljava/io/File;Laayi;)Z

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_2
    sget-object p0, Lskp;->b:Lskp;

    .line 47
    .line 48
    const/4 p1, 0x0

    .line 49
    invoke-virtual {p0, v0, p1}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 50
    .line 51
    .line 52
    :goto_0
    return-void
.end method

.method public final k(Lzlz;)Z
    .locals 3

    .line 1
    iget-object v0, p1, Lzlz;->c:Ljava/lang/String;

    .line 2
    .line 3
    iget-object p1, p1, Lzlz;->f:Lzly;

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    sget-object p1, Lzly;->a:Lzly;

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Lsay;->e:Landroid/content/Context;

    .line 10
    .line 11
    iget-object p1, p1, Lzly;->c:Ljava/lang/String;

    .line 12
    .line 13
    sget-object v1, Lskp;->b:Lskp;

    .line 14
    .line 15
    invoke-static {v0, p1}, Lnrp;->ad(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-static {p0, v2}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-virtual {v1, v2}, Lskp;->f(Ljava/io/File;)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    invoke-static {v0, p1}, Lnrp;->ac(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-static {p0, p1}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-virtual {v1, p0}, Lskp;->f(Ljava/io/File;)Z

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    if-eqz v2, :cond_1

    .line 40
    .line 41
    if-eqz p0, :cond_1

    .line 42
    .line 43
    const/4 p0, 0x1

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    const/4 p0, 0x0

    .line 46
    :goto_0
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
