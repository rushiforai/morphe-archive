.class public final Lmaw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Luey;

.field private static final g:Ljava/util/concurrent/Executor;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Llty;

.field public final d:Llug;

.field public final e:Luev;

.field public final f:Lmax;

.field private final h:Ljava/util/Random;

.field private final i:Lvow;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "brella"

    .line 2
    .line 3
    const-string v1, "InAppTrngSchdlr"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lues;->b(Ljava/lang/String;Ljava/lang/String;)Luey;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lmaw;->a:Luey;

    .line 10
    .line 11
    sget-object v0, Lyav;->a:Lyav;

    .line 12
    .line 13
    sput-object v0, Lmaw;->g:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Llty;Llug;Lvow;Luev;Lmax;)V
    .locals 1

    .line 1
    new-instance v0, Ljava/util/Random;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/Random;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lmaw;->b:Landroid/content/Context;

    .line 10
    .line 11
    iput-object p2, p0, Lmaw;->c:Llty;

    .line 12
    .line 13
    iput-object p3, p0, Lmaw;->d:Llug;

    .line 14
    .line 15
    iput-object p4, p0, Lmaw;->i:Lvow;

    .line 16
    .line 17
    iput-object p5, p0, Lmaw;->e:Luev;

    .line 18
    .line 19
    iput-object p6, p0, Lmaw;->f:Lmax;

    .line 20
    .line 21
    iput-object v0, p0, Lmaw;->h:Ljava/util/Random;

    .line 22
    .line 23
    return-void
.end method

.method public static b(Lufi;)J
    .locals 2

    .line 1
    invoke-static {p0}, Lmaw;->i(Lufi;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    iget-object p0, p0, Lufi;->f:Lufl;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lufl;->a:Lufl;

    .line 12
    .line 13
    :cond_0
    iget-object p0, p0, Lufl;->d:Laawq;

    .line 14
    .line 15
    if-nez p0, :cond_1

    .line 16
    .line 17
    sget-object p0, Laawq;->a:Laawq;

    .line 18
    .line 19
    :cond_1
    invoke-static {p0}, Labai;->a(Laawq;)J

    .line 20
    .line 21
    .line 22
    move-result-wide v0

    .line 23
    goto :goto_0

    .line 24
    :cond_2
    const-wide/16 v0, 0x0

    .line 25
    .line 26
    :goto_0
    return-wide v0
.end method

.method public static i(Lufi;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lufi;->f:Lufl;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lufl;->a:Lufl;

    .line 6
    .line 7
    :cond_0
    iget p0, p0, Lufl;->c:I

    .line 8
    .line 9
    invoke-static {p0}, La;->au(I)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x4

    .line 16
    if-ne p0, v0, :cond_1

    .line 17
    .line 18
    const/4 p0, 0x1

    .line 19
    goto :goto_0

    .line 20
    :cond_1
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public static l(Landroid/net/Uri;Ljava/lang/String;)Z
    .locals 0

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {p0}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    :goto_0
    return p0
.end method

.method public static p(Laawz;Lwrm;)Lufm;
    .locals 4

    .line 1
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 2
    .line 3
    check-cast v0, Lufn;

    .line 4
    .line 5
    iget-object v0, v0, Lufn;->b:Laaxu;

    .line 6
    .line 7
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/4 v1, 0x0

    .line 16
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Lufm;

    .line 27
    .line 28
    invoke-interface {p1, v2}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-eqz v3, :cond_0

    .line 33
    .line 34
    invoke-virtual {p0}, Laawz;->O()V

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 38
    .line 39
    check-cast p0, Lufn;

    .line 40
    .line 41
    invoke-virtual {p0}, Lufn;->b()V

    .line 42
    .line 43
    .line 44
    iget-object p0, p0, Lufn;->b:Laaxu;

    .line 45
    .line 46
    invoke-interface {p0, v1}, Laaxu;->remove(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    const/4 v2, 0x0

    .line 54
    :goto_1
    return-object v2
.end method

.method public static q(Laawz;Ljava/lang/String;Llxp;I)Lufm;
    .locals 2

    .line 1
    invoke-virtual {p2}, Llxp;->b()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Lmao;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-direct {v0, p1, p2, p3, v1}, Lmao;-><init>(Ljava/lang/String;Llxp;II)V

    .line 13
    .line 14
    .line 15
    invoke-static {p0, v0}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lmao;

    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    invoke-direct {v0, p1, p2, p3, v1}, Lmao;-><init>(Ljava/lang/String;Llxp;II)V

    .line 24
    .line 25
    .line 26
    invoke-static {p0, v0}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method

.method static r(Laawz;Lwrm;)Ljava/util/List;
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 12
    .line 13
    check-cast v2, Lufn;

    .line 14
    .line 15
    iget-object v2, v2, Lufn;->b:Laaxu;

    .line 16
    .line 17
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-eqz v3, :cond_1

    .line 30
    .line 31
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Lufm;

    .line 36
    .line 37
    invoke-interface {p1, v3}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_0
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    :goto_1
    goto :goto_0

    .line 51
    :cond_1
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    if-nez p1, :cond_2

    .line 56
    .line 57
    invoke-virtual {p0}, Laawz;->O()V

    .line 58
    .line 59
    .line 60
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 61
    .line 62
    check-cast p1, Lufn;

    .line 63
    .line 64
    sget-object v2, Laayr;->a:Laayr;

    .line 65
    .line 66
    iput-object v2, p1, Lufn;->b:Laaxu;

    .line 67
    .line 68
    invoke-virtual {p0, v0}, Laawz;->be(Ljava/lang/Iterable;)V

    .line 69
    .line 70
    .line 71
    :cond_2
    return-object v1
.end method

.method private final declared-synchronized t(ILjava/lang/String;Llxp;Lzrn;I)Lybv;
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Lmar;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    move-object v1, p0

    .line 5
    move v4, p1

    .line 6
    move-object v2, p2

    .line 7
    move-object v3, p3

    .line 8
    move-object v6, p4

    .line 9
    move v5, p5

    .line 10
    :try_start_1
    invoke-direct/range {v0 .. v6}, Lmar;-><init>(Lmaw;Ljava/lang/String;Llxp;IILzrn;)V

    .line 11
    .line 12
    .line 13
    invoke-direct {v1, v0}, Lmaw;->v(Lmav;)Lybv;

    .line 14
    .line 15
    .line 16
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 17
    monitor-exit v1

    .line 18
    return-object p0

    .line 19
    :catchall_0
    move-exception v0

    .line 20
    move-object v1, p0

    .line 21
    move-object p0, v0

    .line 22
    :goto_0
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 23
    throw p0

    .line 24
    :catchall_1
    move-exception v0

    .line 25
    move-object p0, v0

    .line 26
    goto :goto_0
.end method

.method private final declared-synchronized u(ILjava/lang/String;Llxp;I)Lybv;
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Lman;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    move-object v1, p0

    .line 5
    move v4, p1

    .line 6
    move-object v2, p2

    .line 7
    move-object v3, p3

    .line 8
    move v5, p4

    .line 9
    :try_start_1
    invoke-direct/range {v0 .. v5}, Lman;-><init>(Lmaw;Ljava/lang/String;Llxp;II)V

    .line 10
    .line 11
    .line 12
    invoke-direct {v1, v0}, Lmaw;->v(Lmav;)Lybv;

    .line 13
    .line 14
    .line 15
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 16
    monitor-exit v1

    .line 17
    return-object p0

    .line 18
    :catchall_0
    move-exception v0

    .line 19
    move-object v1, p0

    .line 20
    move-object p0, v0

    .line 21
    :goto_0
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 22
    throw p0

    .line 23
    :catchall_1
    move-exception v0

    .line 24
    move-object p0, v0

    .line 25
    goto :goto_0
.end method

.method private final v(Lmav;)Lybv;
    .locals 5

    .line 1
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    invoke-direct {v2, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    new-instance v1, Lmas;

    .line 13
    .line 14
    invoke-direct {v1, p1, v0, v2}, Lmas;-><init>(Lmav;Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/concurrent/atomic/AtomicReference;)V

    .line 15
    .line 16
    .line 17
    sget-object p1, Lmaw;->g:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    iget-object v3, p0, Lmaw;->i:Lvow;

    .line 20
    .line 21
    invoke-virtual {v3, v1, p1}, Lvow;->b(Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    new-instance v3, Lizo;

    .line 30
    .line 31
    const/16 v4, 0x13

    .line 32
    .line 33
    invoke-direct {v3, v2, v0, v4}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1, v3, p1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    new-instance v1, Lfxv;

    .line 41
    .line 42
    const/16 v2, 0x11

    .line 43
    .line 44
    invoke-direct {v1, p0, v2}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    const-class p0, Ljava/io/IOException;

    .line 48
    .line 49
    invoke-virtual {v0, p0, v1, p1}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    return-object p0
.end method


# virtual methods
.method public final a(JJ)J
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    invoke-static {v0, v1, p1, p2}, Ljava/lang/Math;->max(JJ)J

    .line 4
    .line 5
    .line 6
    move-result-wide p1

    .line 7
    invoke-static {p1, p2, p3, p4}, Ljava/lang/Math;->max(JJ)J

    .line 8
    .line 9
    .line 10
    move-result-wide p3

    .line 11
    sub-long/2addr p3, p1

    .line 12
    iget-object p0, p0, Lmaw;->h:Ljava/util/Random;

    .line 13
    .line 14
    long-to-double p3, p3

    .line 15
    invoke-virtual {p0}, Ljava/util/Random;->nextDouble()D

    .line 16
    .line 17
    .line 18
    move-result-wide v0

    .line 19
    mul-double/2addr p3, v0

    .line 20
    double-to-long p3, p3

    .line 21
    add-long/2addr p1, p3

    .line 22
    return-wide p1
.end method

.method public final declared-synchronized c(I)Lycb;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Lmak;

    .line 3
    .line 4
    invoke-direct {v0, p0, p1}, Lmak;-><init>(Lmaw;I)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0, v0}, Lmaw;->v(Lmav;)Lybv;

    .line 8
    .line 9
    .line 10
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    monitor-exit p0

    .line 12
    return-object p1

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw p1

    .line 15
    :catchall_0
    move-exception p1

    .line 16
    goto :goto_0
.end method

.method public final declared-synchronized d(Llue;)Lycb;
    .locals 15

    .line 1
    move-object/from16 v10, p1

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    iget-object v0, p0, Lmaw;->b:Landroid/content/Context;

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    new-instance v1, Ljava/lang/StringBuilder;

    .line 11
    .line 12
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    const/16 v0, 0x2f

    .line 19
    .line 20
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    iget-object v2, v10, Llue;->b:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    iget-object v5, v10, Llue;->e:Ljava/lang/String;

    .line 33
    .line 34
    if-nez v5, :cond_0

    .line 35
    .line 36
    const-string v1, ""

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move-object v1, v5

    .line 40
    :goto_0
    invoke-static {v0, v1}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v11

    .line 44
    iget v0, v10, Llue;->f:I

    .line 45
    .line 46
    invoke-static {v0}, Llqe;->c(I)Luff;

    .line 47
    .line 48
    .line 49
    move-result-object v12

    .line 50
    iget-object v6, v10, Llue;->g:Landroid/net/Uri;

    .line 51
    .line 52
    iget-object v7, v10, Llue;->j:Landroid/net/Uri;

    .line 53
    .line 54
    iget-object v8, v10, Llue;->l:Landroid/net/Uri;

    .line 55
    .line 56
    iget-object v0, v10, Llue;->m:Landroid/os/Bundle;

    .line 57
    .line 58
    invoke-static {v0}, Llqe;->g(Landroid/os/Bundle;)Ljava/util/List;

    .line 59
    .line 60
    .line 61
    move-result-object v9

    .line 62
    iget-wide v13, v10, Llue;->i:J

    .line 63
    .line 64
    const-wide/16 v0, 0x0

    .line 65
    .line 66
    cmp-long v0, v13, v0

    .line 67
    .line 68
    if-lez v0, :cond_1

    .line 69
    .line 70
    iget-object v0, p0, Lmaw;->d:Llug;

    .line 71
    .line 72
    sget-object v1, Lufj;->dk:Lufj;

    .line 73
    .line 74
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 75
    .line 76
    .line 77
    :cond_1
    if-eqz v5, :cond_2

    .line 78
    .line 79
    const/4 v0, 0x1

    .line 80
    goto :goto_1

    .line 81
    :cond_2
    const/4 v0, 0x0

    .line 82
    :goto_1
    move v3, v0

    .line 83
    if-nez v3, :cond_4

    .line 84
    .line 85
    if-eqz v7, :cond_3

    .line 86
    .line 87
    if-nez v8, :cond_4

    .line 88
    .line 89
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    if-eqz v0, :cond_4

    .line 94
    .line 95
    :cond_3
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 96
    .line 97
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 98
    .line 99
    .line 100
    throw v0

    .line 101
    :cond_4
    iget v4, v10, Llue;->c:I

    .line 102
    .line 103
    new-instance v0, Lmal;

    .line 104
    .line 105
    move-object v1, p0

    .line 106
    invoke-direct/range {v0 .. v14}, Lmal;-><init>(Lmaw;Ljava/lang/String;ZILjava/lang/String;Landroid/net/Uri;Landroid/net/Uri;Landroid/net/Uri;Ljava/util/List;Llue;Ljava/lang/String;Luff;J)V

    .line 107
    .line 108
    .line 109
    invoke-direct {p0, v0}, Lmaw;->v(Lmav;)Lybv;

    .line 110
    .line 111
    .line 112
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 113
    monitor-exit p0

    .line 114
    return-object v0

    .line 115
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 116
    throw v0

    .line 117
    :catchall_0
    move-exception v0

    .line 118
    goto :goto_2
.end method

.method public final declared-synchronized e(Ljava/lang/String;)Lycb;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Lmaj;

    .line 3
    .line 4
    invoke-direct {v0, p0, p1}, Lmaj;-><init>(Lmaw;Ljava/lang/String;)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0, v0}, Lmaw;->v(Lmav;)Lybv;

    .line 8
    .line 9
    .line 10
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    monitor-exit p0

    .line 12
    return-object p1

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw p1

    .line 15
    :catchall_0
    move-exception p1

    .line 16
    goto :goto_0
.end method

.method public final declared-synchronized f(ILjava/lang/String;Llxp;Lzrn;I)Lycb;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p3}, Llxp;->b()I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    const/4 v1, 0x1

    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    invoke-direct/range {p0 .. p5}, Lmaw;->t(ILjava/lang/String;Llxp;Lzrn;I)Lybv;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-direct {p0, p1, p2, p3, p5}, Lmaw;->u(ILjava/lang/String;Llxp;I)Lybv;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    :goto_0
    new-instance p2, Ljzj;

    .line 19
    .line 20
    const/16 p3, 0xa

    .line 21
    .line 22
    invoke-direct {p2, p0, p3}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    sget-object p3, Lmaw;->g:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    invoke-virtual {p1, p2, p3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    new-instance p2, Lluw;

    .line 32
    .line 33
    const/16 p4, 0x8

    .line 34
    .line 35
    invoke-direct {p2, p4}, Lluw;-><init>(I)V

    .line 36
    .line 37
    .line 38
    const-class p4, Ljava/io/IOException;

    .line 39
    .line 40
    invoke-virtual {p1, p4, p2, p3}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 41
    .line 42
    .line 43
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    monitor-exit p0

    .line 45
    return-object p1

    .line 46
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 47
    throw p1

    .line 48
    :catchall_0
    move-exception v0

    .line 49
    move-object p1, v0

    .line 50
    goto :goto_1
.end method

.method public final declared-synchronized g(I)Lycb;
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Lmam;

    .line 3
    .line 4
    invoke-direct {v0, p0, p1}, Lmam;-><init>(Lmaw;I)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0, v0}, Lmaw;->v(Lmav;)Lybv;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    new-instance v0, Lluw;

    .line 12
    .line 13
    const/4 v1, 0x7

    .line 14
    invoke-direct {v0, v1}, Lluw;-><init>(I)V

    .line 15
    .line 16
    .line 17
    sget-object v1, Lmaw;->g:Ljava/util/concurrent/Executor;

    .line 18
    .line 19
    const-class v2, Ljava/io/IOException;

    .line 20
    .line 21
    invoke-virtual {p1, v2, v0, v1}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 22
    .line 23
    .line 24
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    monitor-exit p0

    .line 26
    return-object p1

    .line 27
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    throw p1

    .line 29
    :catchall_0
    move-exception p1

    .line 30
    goto :goto_0
.end method

.method public final h(JJLlue;Z)Laazg;
    .locals 11

    .line 1
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 2
    .line 3
    iget-object v1, p0, Lmaw;->c:Llty;

    .line 4
    .line 5
    invoke-interface {v1}, Llty;->C()J

    .line 6
    .line 7
    .line 8
    move-result-wide v1

    .line 9
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    add-long/2addr v0, p1

    .line 14
    move-object/from16 v2, p5

    .line 15
    .line 16
    iget-object v2, v2, Llue;->k:Llui;

    .line 17
    .line 18
    const-wide/32 v3, 0xf4240

    .line 19
    .line 20
    .line 21
    const-wide/16 v5, 0x3e8

    .line 22
    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    iget v7, v2, Llui;->a:I

    .line 26
    .line 27
    invoke-static {v7}, Llqe;->h(I)I

    .line 28
    .line 29
    .line 30
    move-result v7

    .line 31
    const/4 v8, 0x3

    .line 32
    if-ne v7, v8, :cond_1

    .line 33
    .line 34
    iget-wide v9, v2, Llui;->b:J

    .line 35
    .line 36
    move/from16 v2, p6

    .line 37
    .line 38
    invoke-virtual {p0, v9, v10, v8, v2}, Lmaw;->m(JIZ)J

    .line 39
    .line 40
    .line 41
    move-result-wide v7

    .line 42
    add-long/2addr p1, v7

    .line 43
    invoke-static {p1, p2, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 44
    .line 45
    .line 46
    move-result-wide p0

    .line 47
    const-wide/16 v0, 0x0

    .line 48
    .line 49
    cmp-long p2, p3, v0

    .line 50
    .line 51
    if-nez p2, :cond_0

    .line 52
    .line 53
    div-long v0, p0, v5

    .line 54
    .line 55
    rem-long/2addr p0, v5

    .line 56
    mul-long/2addr p0, v3

    .line 57
    long-to-int p0, p0

    .line 58
    invoke-static {v0, v1, p0}, Labak;->c(JI)Laazg;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    goto :goto_0

    .line 63
    :cond_0
    add-long v0, p3, v7

    .line 64
    .line 65
    invoke-static {v0, v1, p0, p1}, Ljava/lang/Math;->max(JJ)J

    .line 66
    .line 67
    .line 68
    move-result-wide p0

    .line 69
    div-long v0, p0, v5

    .line 70
    .line 71
    rem-long/2addr p0, v5

    .line 72
    mul-long/2addr p0, v3

    .line 73
    long-to-int p0, p0

    .line 74
    invoke-static {v0, v1, p0}, Labak;->c(JI)Laazg;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    goto :goto_0

    .line 79
    :cond_1
    div-long p0, v0, v5

    .line 80
    .line 81
    rem-long/2addr v0, v5

    .line 82
    mul-long/2addr v0, v3

    .line 83
    long-to-int p2, v0

    .line 84
    invoke-static {p0, p1, p2}, Labak;->c(JI)Laazg;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    :goto_0
    return-object p0
.end method

.method public final j(Lufi;)Z
    .locals 1

    .line 1
    iget-object v0, p1, Lufi;->e:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object p1, p1, Lufi;->e:Ljava/lang/String;

    .line 10
    .line 11
    :try_start_0
    new-instance v0, Ljava/io/File;

    .line 12
    .line 13
    iget-object p0, p0, Lmaw;->b:Landroid/content/Context;

    .line 14
    .line 15
    invoke-static {p0, p1}, Lmbg;->c(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-direct {v0, p0}, Ljava/io/File;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    .line 21
    .line 22
    invoke-static {v0}, Llut;->a(Ljava/io/File;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    goto :goto_0

    .line 27
    :catch_0
    move-exception p0

    .line 28
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 29
    .line 30
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 31
    .line 32
    .line 33
    throw p1

    .line 34
    :cond_0
    const/4 p0, 0x1

    .line 35
    :goto_0
    return p0
.end method

.method public final k(Lufi;)Z
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lmaw;->j(Lufi;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lmaw;->d:Llug;

    .line 8
    .line 9
    sget-object v0, Lufj;->dt:Lufj;

    .line 10
    .line 11
    invoke-interface {p0, v0}, Llug;->e(Lufj;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return p1
.end method

.method public final m(JIZ)J
    .locals 3

    .line 1
    if-eqz p4, :cond_1

    .line 2
    .line 3
    iget-object p0, p0, Lmaw;->c:Llty;

    .line 4
    .line 5
    const/4 p4, 0x3

    .line 6
    if-ne p3, p4, :cond_0

    .line 7
    .line 8
    sget-object p3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 9
    .line 10
    invoke-interface {p0}, Llty;->N()J

    .line 11
    .line 12
    .line 13
    move-result-wide v0

    .line 14
    invoke-virtual {p3, v0, v1}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 15
    .line 16
    .line 17
    move-result-wide p3

    .line 18
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 19
    .line 20
    invoke-interface {p0}, Llty;->K()J

    .line 21
    .line 22
    .line 23
    move-result-wide v1

    .line 24
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 25
    .line 26
    .line 27
    move-result-wide v0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    sget-object p3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 30
    .line 31
    invoke-interface {p0}, Llty;->E()J

    .line 32
    .line 33
    .line 34
    move-result-wide v0

    .line 35
    invoke-virtual {p3, v0, v1}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 36
    .line 37
    .line 38
    move-result-wide v0

    .line 39
    const-wide/16 p3, 0x0

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    iget-object p0, p0, Lmaw;->c:Llty;

    .line 43
    .line 44
    sget-object p3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 45
    .line 46
    invoke-interface {p0}, Llty;->O()J

    .line 47
    .line 48
    .line 49
    move-result-wide v0

    .line 50
    invoke-virtual {p3, v0, v1}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 51
    .line 52
    .line 53
    move-result-wide p3

    .line 54
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 55
    .line 56
    invoke-interface {p0}, Llty;->J()J

    .line 57
    .line 58
    .line 59
    move-result-wide v1

    .line 60
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 61
    .line 62
    .line 63
    move-result-wide v0

    .line 64
    :goto_0
    invoke-static {v0, v1, p1, p2}, Ljava/lang/Math;->min(JJ)J

    .line 65
    .line 66
    .line 67
    move-result-wide p0

    .line 68
    invoke-static {p3, p4, p0, p1}, Ljava/lang/Math;->max(JJ)J

    .line 69
    .line 70
    .line 71
    move-result-wide p0

    .line 72
    return-wide p0
.end method

.method public final n(ILwrk;Lwrk;)V
    .locals 4

    .line 1
    sget-object v0, Lxxq;->a:Lxxq;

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
    check-cast v1, Lxxq;

    .line 13
    .line 14
    add-int/lit8 p1, p1, -0x1

    .line 15
    .line 16
    iput p1, v1, Lxxq;->c:I

    .line 17
    .line 18
    iget p1, v1, Lxxq;->b:I

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    or-int/2addr p1, v2

    .line 22
    iput p1, v1, Lxxq;->b:I

    .line 23
    .line 24
    invoke-virtual {p2}, Lwrk;->f()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    const/4 v1, 0x2

    .line 29
    if-eqz p1, :cond_0

    .line 30
    .line 31
    invoke-virtual {p2}, Lwrk;->b()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-virtual {v0}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object p2, v0, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast p2, Lxxq;

    .line 41
    .line 42
    check-cast p1, Lxxt;

    .line 43
    .line 44
    iget p1, p1, Lxxt;->f:I

    .line 45
    .line 46
    iput p1, p2, Lxxq;->d:I

    .line 47
    .line 48
    iget p1, p2, Lxxq;->b:I

    .line 49
    .line 50
    or-int/2addr p1, v1

    .line 51
    iput p1, p2, Lxxq;->b:I

    .line 52
    .line 53
    :cond_0
    sget-object p1, Lxxx;->a:Lxxx;

    .line 54
    .line 55
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-virtual {p1}, Laawz;->O()V

    .line 60
    .line 61
    .line 62
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 63
    .line 64
    check-cast p2, Lxxx;

    .line 65
    .line 66
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Lxxq;

    .line 71
    .line 72
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iput-object v0, p2, Lxxx;->f:Ljava/lang/Object;

    .line 76
    .line 77
    const/4 v0, 0x4

    .line 78
    iput v0, p2, Lxxx;->e:I

    .line 79
    .line 80
    invoke-virtual {p3}, Lwrk;->f()Z

    .line 81
    .line 82
    .line 83
    move-result p2

    .line 84
    if-eqz p2, :cond_2

    .line 85
    .line 86
    invoke-virtual {p3}, Lwrk;->b()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    check-cast p2, Llue;

    .line 91
    .line 92
    iget-object p2, p2, Llue;->b:Ljava/lang/String;

    .line 93
    .line 94
    invoke-virtual {p1}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast v0, Lxxx;

    .line 100
    .line 101
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    iget v3, v0, Lxxx;->b:I

    .line 105
    .line 106
    or-int/2addr v3, v2

    .line 107
    iput v3, v0, Lxxx;->b:I

    .line 108
    .line 109
    iput-object p2, v0, Lxxx;->g:Ljava/lang/String;

    .line 110
    .line 111
    invoke-virtual {p3}, Lwrk;->b()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object p2

    .line 115
    check-cast p2, Llue;

    .line 116
    .line 117
    iget-object p2, p2, Llue;->e:Ljava/lang/String;

    .line 118
    .line 119
    if-eqz p2, :cond_1

    .line 120
    .line 121
    sget-object p2, Lxxu;->a:Lxxu;

    .line 122
    .line 123
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 124
    .line 125
    .line 126
    move-result-object p2

    .line 127
    invoke-virtual {p3}, Lwrk;->b()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object p3

    .line 131
    check-cast p3, Llue;

    .line 132
    .line 133
    iget-object p3, p3, Llue;->e:Ljava/lang/String;

    .line 134
    .line 135
    invoke-virtual {p2}, Laawz;->O()V

    .line 136
    .line 137
    .line 138
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 139
    .line 140
    check-cast v0, Lxxu;

    .line 141
    .line 142
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    iget v1, v0, Lxxu;->b:I

    .line 146
    .line 147
    or-int/2addr v1, v2

    .line 148
    iput v1, v0, Lxxu;->b:I

    .line 149
    .line 150
    iput-object p3, v0, Lxxu;->c:Ljava/lang/String;

    .line 151
    .line 152
    invoke-virtual {p1}, Laawz;->O()V

    .line 153
    .line 154
    .line 155
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 156
    .line 157
    check-cast p3, Lxxx;

    .line 158
    .line 159
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 160
    .line 161
    .line 162
    move-result-object p2

    .line 163
    check-cast p2, Lxxu;

    .line 164
    .line 165
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    iput-object p2, p3, Lxxx;->d:Ljava/lang/Object;

    .line 169
    .line 170
    iput v2, p3, Lxxx;->c:I

    .line 171
    .line 172
    goto :goto_0

    .line 173
    :cond_1
    sget-object p2, Lxxw;->a:Lxxw;

    .line 174
    .line 175
    invoke-virtual {p1}, Laawz;->O()V

    .line 176
    .line 177
    .line 178
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 179
    .line 180
    check-cast p3, Lxxx;

    .line 181
    .line 182
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    iput-object p2, p3, Lxxx;->d:Ljava/lang/Object;

    .line 186
    .line 187
    iput v1, p3, Lxxx;->c:I

    .line 188
    .line 189
    :cond_2
    :goto_0
    iget-object p0, p0, Lmaw;->d:Llug;

    .line 190
    .line 191
    sget-object p2, Lxxl;->a:Lxxl;

    .line 192
    .line 193
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 194
    .line 195
    .line 196
    move-result-object p2

    .line 197
    invoke-virtual {p2}, Laawz;->O()V

    .line 198
    .line 199
    .line 200
    iget-object p3, p2, Laawz;->b:Laaxe;

    .line 201
    .line 202
    check-cast p3, Lxxl;

    .line 203
    .line 204
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    check-cast p1, Lxxx;

    .line 209
    .line 210
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    iput-object p1, p3, Lxxl;->h:Lxxx;

    .line 214
    .line 215
    iget p1, p3, Lxxl;->b:I

    .line 216
    .line 217
    or-int/lit16 p1, p1, 0x2000

    .line 218
    .line 219
    iput p1, p3, Lxxl;->b:I

    .line 220
    .line 221
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    check-cast p1, Lxxl;

    .line 226
    .line 227
    invoke-interface {p0, p1}, Llug;->h(Lxxl;)V

    .line 228
    .line 229
    .line 230
    return-void
.end method

.method public final o(Llue;Ljava/lang/String;)Laawz;
    .locals 7

    .line 1
    iget-object p1, p1, Llue;->h:Lluf;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    if-eqz p1, :cond_4

    .line 6
    .line 7
    iget-boolean v2, p1, Lluf;->a:Z

    .line 8
    .line 9
    if-nez v2, :cond_0

    .line 10
    .line 11
    iget-object v3, p0, Lmaw;->d:Llug;

    .line 12
    .line 13
    sget-object v4, Lufj;->dn:Lufj;

    .line 14
    .line 15
    invoke-interface {v3, v4}, Llug;->e(Lufj;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-boolean v3, p1, Lluf;->b:Z

    .line 19
    .line 20
    if-nez v3, :cond_1

    .line 21
    .line 22
    iget-object v4, p0, Lmaw;->d:Llug;

    .line 23
    .line 24
    sget-object v5, Lufj;->do:Lufj;

    .line 25
    .line 26
    invoke-interface {v4, v5}, Llug;->e(Lufj;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    iget-boolean p1, p1, Lluf;->c:Z

    .line 30
    .line 31
    if-nez p1, :cond_2

    .line 32
    .line 33
    iget-object v4, p0, Lmaw;->d:Llug;

    .line 34
    .line 35
    sget-object v5, Lufj;->dp:Lufj;

    .line 36
    .line 37
    invoke-interface {v4, v5}, Llug;->e(Lufj;)V

    .line 38
    .line 39
    .line 40
    :cond_2
    sget-object v4, Lufk;->a:Lufk;

    .line 41
    .line 42
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    iget-object v5, p0, Lmaw;->c:Llty;

    .line 47
    .line 48
    invoke-interface {v5}, Llty;->aS()Z

    .line 49
    .line 50
    .line 51
    move-result v6

    .line 52
    if-nez v6, :cond_3

    .line 53
    .line 54
    invoke-interface {v5, p2}, Llty;->an(Ljava/lang/String;)Z

    .line 55
    .line 56
    .line 57
    move-result p2

    .line 58
    if-nez p2, :cond_3

    .line 59
    .line 60
    move v0, v1

    .line 61
    :cond_3
    invoke-virtual {v4}, Laawz;->O()V

    .line 62
    .line 63
    .line 64
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 65
    .line 66
    check-cast p2, Lufk;

    .line 67
    .line 68
    iput-boolean v0, p2, Lufk;->d:Z

    .line 69
    .line 70
    invoke-virtual {v4}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast p2, Lufk;

    .line 76
    .line 77
    iput-boolean v3, p2, Lufk;->e:Z

    .line 78
    .line 79
    invoke-virtual {v4}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast p2, Lufk;

    .line 85
    .line 86
    iput-boolean p1, p2, Lufk;->f:Z

    .line 87
    .line 88
    sget-object p1, Laavw;->a:Laavw;

    .line 89
    .line 90
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-virtual {p1}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast p2, Laavw;

    .line 100
    .line 101
    iput-boolean v2, p2, Laavw;->b:Z

    .line 102
    .line 103
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    check-cast p1, Laavw;

    .line 108
    .line 109
    invoke-virtual {v4}, Laawz;->O()V

    .line 110
    .line 111
    .line 112
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 113
    .line 114
    check-cast p2, Lufk;

    .line 115
    .line 116
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    iput-object p1, p2, Lufk;->g:Laavw;

    .line 120
    .line 121
    iget p1, p2, Lufk;->b:I

    .line 122
    .line 123
    or-int/lit8 p1, p1, 0x2

    .line 124
    .line 125
    iput p1, p2, Lufk;->b:I

    .line 126
    .line 127
    goto :goto_0

    .line 128
    :cond_4
    sget-object p1, Lufk;->a:Lufk;

    .line 129
    .line 130
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 131
    .line 132
    .line 133
    move-result-object v4

    .line 134
    iget-object p1, p0, Lmaw;->c:Llty;

    .line 135
    .line 136
    invoke-interface {p1}, Llty;->aS()Z

    .line 137
    .line 138
    .line 139
    move-result v2

    .line 140
    if-nez v2, :cond_5

    .line 141
    .line 142
    invoke-interface {p1, p2}, Llty;->an(Ljava/lang/String;)Z

    .line 143
    .line 144
    .line 145
    move-result p2

    .line 146
    if-nez p2, :cond_5

    .line 147
    .line 148
    move v0, v1

    .line 149
    :cond_5
    invoke-virtual {v4}, Laawz;->O()V

    .line 150
    .line 151
    .line 152
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 153
    .line 154
    check-cast p2, Lufk;

    .line 155
    .line 156
    iput-boolean v0, p2, Lufk;->d:Z

    .line 157
    .line 158
    invoke-interface {p1}, Llty;->az()Z

    .line 159
    .line 160
    .line 161
    move-result p1

    .line 162
    xor-int/2addr p1, v1

    .line 163
    invoke-virtual {v4}, Laawz;->O()V

    .line 164
    .line 165
    .line 166
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 167
    .line 168
    check-cast p2, Lufk;

    .line 169
    .line 170
    iput-boolean p1, p2, Lufk;->e:Z

    .line 171
    .line 172
    invoke-virtual {v4}, Laawz;->O()V

    .line 173
    .line 174
    .line 175
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 176
    .line 177
    check-cast p1, Lufk;

    .line 178
    .line 179
    iput-boolean v1, p1, Lufk;->f:Z

    .line 180
    .line 181
    sget-object p1, Laavw;->a:Laavw;

    .line 182
    .line 183
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    invoke-virtual {p1}, Laawz;->O()V

    .line 188
    .line 189
    .line 190
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 191
    .line 192
    check-cast p2, Laavw;

    .line 193
    .line 194
    iput-boolean v1, p2, Laavw;->b:Z

    .line 195
    .line 196
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 197
    .line 198
    .line 199
    move-result-object p1

    .line 200
    check-cast p1, Laavw;

    .line 201
    .line 202
    invoke-virtual {v4}, Laawz;->O()V

    .line 203
    .line 204
    .line 205
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 206
    .line 207
    check-cast p2, Lufk;

    .line 208
    .line 209
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    iput-object p1, p2, Lufk;->g:Laavw;

    .line 213
    .line 214
    iget p1, p2, Lufk;->b:I

    .line 215
    .line 216
    or-int/lit8 p1, p1, 0x2

    .line 217
    .line 218
    iput p1, p2, Lufk;->b:I

    .line 219
    .line 220
    :goto_0
    iget-object p0, p0, Lmaw;->c:Llty;

    .line 221
    .line 222
    invoke-interface {p0}, Llty;->y()J

    .line 223
    .line 224
    .line 225
    move-result-wide p0

    .line 226
    const-wide/16 v2, 0x0

    .line 227
    .line 228
    cmp-long p2, p0, v2

    .line 229
    .line 230
    if-lez p2, :cond_6

    .line 231
    .line 232
    invoke-static {p0, p1}, Labai;->b(J)Laawq;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    invoke-virtual {v4}, Laawz;->O()V

    .line 237
    .line 238
    .line 239
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 240
    .line 241
    check-cast p1, Lufk;

    .line 242
    .line 243
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    iput-object p0, p1, Lufk;->c:Laawq;

    .line 247
    .line 248
    iget p0, p1, Lufk;->b:I

    .line 249
    .line 250
    or-int/2addr p0, v1

    .line 251
    iput p0, p1, Lufk;->b:I

    .line 252
    .line 253
    :cond_6
    return-object v4
.end method

.method public final s(ILaawz;)V
    .locals 1

    .line 1
    new-instance v0, Lmat;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lmat;-><init>(I)V

    .line 4
    .line 5
    .line 6
    invoke-static {p2, v0}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lmaw;->d:Llug;

    .line 13
    .line 14
    sget-object p1, Lufj;->cQ:Lufj;

    .line 15
    .line 16
    invoke-interface {p0, p1}, Llug;->e(Lufj;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method
