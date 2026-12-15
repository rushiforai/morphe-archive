.class public final Lucg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 62
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lzww;

    invoke-direct {v0}, Lzww;-><init>()V

    iput-object v0, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(JLuen;)V
    .locals 2

    .line 63
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lwta;

    invoke-direct {v0}, Lwta;-><init>()V

    const/4 v1, 0x1

    .line 64
    invoke-virtual {v0, v1}, Lwta;->d(I)V

    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 65
    invoke-virtual {v0, p1, p2, v1}, Lwta;->e(JLjava/util/concurrent/TimeUnit;)V

    const-wide/16 p1, 0x4

    .line 66
    invoke-virtual {v0, p1, p2}, Lwta;->f(J)V

    new-instance p1, Lujg;

    invoke-direct {p1, p3}, Lujg;-><init>(Luen;)V

    .line 67
    invoke-virtual {v0, p1}, Lwta;->g(Lwut;)V

    .line 68
    invoke-virtual {v0}, Lwta;->a()Lwsv;

    move-result-object p1

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lactd;)V
    .locals 0

    .line 74
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 61
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object p1

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Luva;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lucg;->a:Ljava/lang/Object;

    iget-object p0, p2, Luva;->a:Luuz;

    check-cast p1, Landroid/app/Application;

    .line 70
    invoke-virtual {p1, p0}, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V

    iget-object p0, p2, Luva;->a:Luuz;

    .line 71
    invoke-virtual {p1, p0}, Landroid/app/Application;->registerComponentCallbacks(Landroid/content/ComponentCallbacks;)V

    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 p1, 0x25

    if-lt p0, p1, :cond_0

    iget-object p0, p2, Luva;->b:Landroid/view/View$CalledFromWrongThreadListener;

    if-nez p0, :cond_0

    .line 72
    new-instance p0, Luuy;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p0, p2, Luva;->b:Landroid/view/View$CalledFromWrongThreadListener;

    iget-object p0, p2, Luva;->b:Landroid/view/View$CalledFromWrongThreadListener;

    .line 73
    invoke-static {p0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View$CalledFromWrongThreadListener;)V

    :cond_0
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;)V
    .locals 0

    .line 60
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;[B)V
    .locals 0

    .line 56
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/Map;)V
    .locals 0

    .line 58
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Lwze;->i(Ljava/util/Map;)Lwze;

    move-result-object p1

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ltxg;)V
    .locals 2

    .line 59
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lrsd;

    const/16 v1, 0xf

    invoke-direct {v0, p1, v1}, Lrsd;-><init>(Ljava/lang/Object;I)V

    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    move-result-object p1

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B)V
    .locals 1

    .line 57
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Lbmw;

    const/16 v0, 0xa

    invoke-direct {p1, v0}, Lbmw;-><init>(I)V

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([C)V
    .locals 0

    .line 69
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ljava/util/concurrent/CopyOnWriteArrayList;

    invoke-direct {p1}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([I)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    const/4 v1, -0x1

    .line 6
    if-eqz p1, :cond_1

    .line 7
    .line 8
    move v2, v0

    .line 9
    move v3, v1

    .line 10
    :goto_0
    array-length v4, p1

    .line 11
    if-ge v2, v4, :cond_2

    .line 12
    .line 13
    aget v4, p1, v2

    .line 14
    .line 15
    if-le v4, v3, :cond_0

    .line 16
    .line 17
    move v3, v4

    .line 18
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    move v3, v1

    .line 22
    :cond_2
    if-ltz v3, :cond_4

    .line 23
    .line 24
    add-int/lit8 v3, v3, 0x1

    .line 25
    .line 26
    new-array v2, v3, [I

    .line 27
    .line 28
    iput-object v2, p0, Lucg;->a:Ljava/lang/Object;

    .line 29
    .line 30
    move-object v3, v2

    .line 31
    check-cast v3, [I

    .line 32
    .line 33
    invoke-static {v2, v1}, Ljava/util/Arrays;->fill([II)V

    .line 34
    .line 35
    .line 36
    :goto_1
    array-length v1, p1

    .line 37
    if-ge v0, v1, :cond_5

    .line 38
    .line 39
    aget v1, p1, v0

    .line 40
    .line 41
    if-ltz v1, :cond_3

    .line 42
    .line 43
    iget-object v2, p0, Lucg;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v2, [I

    .line 46
    .line 47
    aput v0, v2, v1

    .line 48
    .line 49
    :cond_3
    add-int/lit8 v0, v0, 0x1

    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_4
    const/4 p1, 0x0

    .line 53
    iput-object p1, p0, Lucg;->a:Ljava/lang/Object;

    .line 54
    .line 55
    :cond_5
    return-void
.end method

.method private static D(Landroid/view/View;Landroid/content/Context;I)Landroid/animation/Animator;
    .locals 0

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-static {p1, p2}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    if-eqz p1, :cond_1

    .line 10
    .line 11
    invoke-virtual {p1, p0}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    :cond_1
    move-object p0, p1

    .line 15
    :goto_0
    return-object p0
.end method

.method public static g(Landroid/view/View;Landroid/content/Context;Landroid/util/AttributeSet;)[Landroid/animation/Animator;
    .locals 4

    .line 1
    invoke-static {p1}, Lmrb;->s(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    const-string v0, "show_animation"

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-static {p1, p2, v1, v0, v2}, Lslx;->f(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;Ljava/lang/String;I)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const-string v3, "hide_animation"

    .line 16
    .line 17
    invoke-static {p1, p2, v1, v3, v2}, Lslx;->f(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;Ljava/lang/String;I)I

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    if-eqz p2, :cond_0

    .line 24
    .line 25
    move v0, v2

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-object v1

    .line 28
    :cond_1
    :goto_0
    invoke-static {p0, p1, v0}, Lucg;->D(Landroid/view/View;Landroid/content/Context;I)Landroid/animation/Animator;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const/4 v1, 0x2

    .line 33
    new-array v1, v1, [Landroid/animation/Animator;

    .line 34
    .line 35
    aput-object v0, v1, v2

    .line 36
    .line 37
    invoke-static {p0, p1, p2}, Lucg;->D(Landroid/view/View;Landroid/content/Context;I)Landroid/animation/Animator;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const/4 p1, 0x1

    .line 42
    aput-object p0, v1, p1

    .line 43
    .line 44
    return-object v1
.end method

.method public static l(Lmgt;)Lycb;
    .locals 4

    .line 1
    invoke-static {p0}, Lpjh;->bo(Lmgt;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lsdc;

    .line 6
    .line 7
    const/16 v1, 0xc

    .line 8
    .line 9
    invoke-direct {v0, v1}, Lsdc;-><init>(I)V

    .line 10
    .line 11
    .line 12
    sget-object v1, Lyav;->a:Lyav;

    .line 13
    .line 14
    sget v2, Lxzi;->d:I

    .line 15
    .line 16
    new-instance v2, Lxzg;

    .line 17
    .line 18
    const-class v3, Lljf;

    .line 19
    .line 20
    invoke-direct {v2, p0, v3, v0}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 21
    .line 22
    .line 23
    invoke-static {v1, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-interface {p0, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 28
    .line 29
    .line 30
    return-object v2
.end method


# virtual methods
.method public final A(Lesx;Ljava/util/Locale;)Ltic;
    .locals 1

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Luci;

    .line 4
    .line 5
    iget-object v0, p0, Luci;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ltfc;

    .line 12
    .line 13
    iget-object p0, p0, Luci;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Ltjx;

    .line 16
    .line 17
    invoke-virtual {p0}, Ltjx;->a()Lucg;

    .line 18
    .line 19
    .line 20
    new-instance p0, Ltic;

    .line 21
    .line 22
    invoke-direct {p0, p1, p2, v0}, Ltic;-><init>(Lesx;Ljava/util/Locale;Ltfc;)V

    .line 23
    .line 24
    .line 25
    return-object p0
.end method

.method public final B(Z)I
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x3

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    sget-object p1, Lsnp;->b:Lsnp;

    .line 8
    .line 9
    check-cast p0, Lwze;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_1

    .line 16
    .line 17
    const/4 p0, 0x4

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    const/4 p0, 0x0

    .line 20
    invoke-static {p0}, Ltma;->d(Z)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-nez p0, :cond_2

    .line 25
    .line 26
    const/4 p0, 0x2

    .line 27
    goto :goto_0

    .line 28
    :cond_2
    const/4 p0, 0x1

    .line 29
    :goto_0
    return p0
.end method

.method public final C()Lya;
    .locals 1

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    new-instance v0, Lya;

    .line 4
    .line 5
    check-cast p0, Llbv;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lya;-><init>(Llbv;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method public final a(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;
    .locals 3

    .line 1
    sget v0, Lwnx;->a:I

    .line 2
    .line 3
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lyai;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-direct {v1, v0, p1, v2}, Lyai;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lzww;

    .line 16
    .line 17
    iget-object p0, p0, Lzww;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lybg;

    .line 20
    .line 21
    invoke-virtual {p0, v1, p2}, Lybg;->a(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public final b(Lyag;Ljava/util/concurrent/Executor;)Lycb;
    .locals 3

    .line 1
    sget v0, Lwnx;->a:I

    .line 2
    .line 3
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lybc;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-direct {v1, v0, p1, v2}, Lybc;-><init>(Lwnp;Lyag;I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lzww;

    .line 16
    .line 17
    iget-object p0, p0, Lzww;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lybg;

    .line 20
    .line 21
    invoke-virtual {p0, v1, p2}, Lybg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public final c()Ltxl;
    .locals 0

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ltxl;

    .line 8
    .line 9
    return-object p0
.end method

.method public final d()J
    .locals 2

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Lmph;->e()Lj$/time/Instant;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Lj$/time/Instant;->toEpochMilli()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    return-wide v0
.end method

.method public final e()J
    .locals 2

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Lmph;->b()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    return-wide v0
.end method

.method public final f(Landroid/animation/Animator;Ltpo;I)V
    .locals 1

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    iget-object v0, p0, Lucg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lbmw;

    .line 6
    .line 7
    invoke-virtual {v0}, Lbmw;->a()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ltpm;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iput-object p2, v0, Ltpm;->a:Ltpo;

    .line 16
    .line 17
    iput p3, v0, Ltpm;->b:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltpm;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2, p3}, Ltpm;-><init>(Lucg;Ltpo;I)V

    .line 23
    .line 24
    .line 25
    :goto_0
    invoke-virtual {p1, v0}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 26
    .line 27
    .line 28
    :cond_1
    return-void
.end method

.method public final h(Lqey;)I
    .locals 1

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget p1, p1, Lqey;->c:I

    .line 6
    .line 7
    check-cast p0, [I

    .line 8
    .line 9
    array-length v0, p0

    .line 10
    if-ge p1, v0, :cond_0

    .line 11
    .line 12
    if-ltz p1, :cond_0

    .line 13
    .line 14
    aget p0, p0, p1

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, -0x1

    .line 18
    :goto_0
    return p0
.end method

.method public final i(Lesx;)Ljava/util/Locale;
    .locals 11

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "configuration"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p1, Lesx;->e:Ljava/lang/String;

    .line 9
    .line 10
    const-string v1, "getPrimaryLocaleLanguageTag(...)"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_1

    .line 20
    .line 21
    sget-object v0, Ltjw;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 31
    .line 32
    invoke-interface {v0, v1, v2}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    const/16 v1, 0x1f

    .line 37
    .line 38
    const-string v2, "LocaleUtils.kt"

    .line 39
    .line 40
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/shared/LocaleUtils"

    .line 41
    .line 42
    const-string v4, "getDictationLocale"

    .line 43
    .line 44
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Lxhd;

    .line 49
    .line 50
    iget-object v1, p1, Lesx;->c:Laaxu;

    .line 51
    .line 52
    const-string v2, "getMultilingualLocalesList(...)"

    .line 53
    .line 54
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    const/4 v5, 0x0

    .line 58
    const/16 v6, 0x3e

    .line 59
    .line 60
    const-string v2, ","

    .line 61
    .line 62
    const/4 v3, 0x0

    .line 63
    const/4 v4, 0x0

    .line 64
    invoke-static/range {v1 .. v6}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    iget-object v2, p1, Lesx;->d:Laaxu;

    .line 69
    .line 70
    const-string v3, "getAllLocalesList(...)"

    .line 71
    .line 72
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    const/4 v6, 0x0

    .line 76
    const/16 v7, 0x3e

    .line 77
    .line 78
    const-string v3, ","

    .line 79
    .line 80
    invoke-static/range {v2 .. v7}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    iget-object v3, p1, Lesx;->e:Ljava/lang/String;

    .line 85
    .line 86
    iget v4, p1, Lesx;->g:I

    .line 87
    .line 88
    iget-object v5, p1, Lesx;->h:Ljava/lang/String;

    .line 89
    .line 90
    iget-boolean v6, p1, Lesx;->j:Z

    .line 91
    .line 92
    iget v7, p1, Lesx;->k:I

    .line 93
    .line 94
    iget-wide v8, p1, Lesx;->o:J

    .line 95
    .line 96
    new-instance p1, Ljava/lang/StringBuilder;

    .line 97
    .line 98
    const-string v10, "multilingual_locales="

    .line 99
    .line 100
    invoke-direct {p1, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    const-string v1, "; all_locales="

    .line 107
    .line 108
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    const-string v1, "; primary_locale_language_tag="

    .line 115
    .line 116
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    const-string v1, "; field_type="

    .line 123
    .line 124
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 125
    .line 126
    .line 127
    invoke-virtual {p1, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 128
    .line 129
    .line 130
    const-string v1, "; foreground_package="

    .line 131
    .line 132
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 133
    .line 134
    .line 135
    invoke-virtual {p1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    const-string v1, "; field_requests_no_mic="

    .line 139
    .line 140
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 141
    .line 142
    .line 143
    invoke-virtual {p1, v6}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    const-string v1, "; editor_ime_action="

    .line 147
    .line 148
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    invoke-virtual {p1, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    const-string v1, "; keyboard_version_code="

    .line 155
    .line 156
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    invoke-virtual {p1, v8, v9}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 160
    .line 161
    .line 162
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    const-string v1, "Got an empty primary language tag from keyboard, falling back to system locale. Keyboard config: %s [SD]"

    .line 167
    .line 168
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {p0}, Lucg;->j()Ljava/util/Locale;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    goto :goto_0

    .line 176
    :cond_1
    invoke-static {v0}, Lvki;->aR(Ljava/lang/String;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    invoke-static {p0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    const-string p1, "forLanguageTag(...)"

    .line 185
    .line 186
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    :goto_0
    return-object p0
.end method

.method public final j()Ljava/util/Locale;
    .locals 2

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Landroid/content/Context;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const/4 v0, 0x0

    .line 18
    invoke-static {p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string v0, "get(...)"

    .line 23
    .line 24
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    if-nez p0, :cond_0

    .line 28
    .line 29
    const-string v0, "locale"

    .line 30
    .line 31
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    invoke-virtual {p0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    const-string v0, "toLanguageTag(...)"

    .line 39
    .line 40
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-static {p0}, Lvki;->aR(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-static {p0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    const-string v0, "forLanguageTag(...)"

    .line 52
    .line 53
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    new-instance v0, Ljava/util/Locale;

    .line 57
    .line 58
    invoke-virtual {p0}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-virtual {p0}, Ljava/util/Locale;->getCountry()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-direct {v0, v1, p0}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    return-object v0
.end method

.method public final k(Ljava/lang/String;)Lycb;
    .locals 0

    .line 1
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast p0, Lmfb;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lmfb;->a(Ljava/lang/String;)Lmgt;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-static {p0}, Lucg;->l(Lmgt;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final m(Lvfi;)Lycb;
    .locals 4

    .line 1
    const-class v0, Lmff;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 8
    .line 9
    move-object v2, p0

    .line 10
    check-cast v2, Lljl;

    .line 11
    .line 12
    invoke-virtual {v2, p1, v1}, Lljl;->g(Ljava/lang/Object;Ljava/lang/String;)Lllp;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-static {}, Llqd;->a()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    if-nez v1, :cond_0

    .line 21
    .line 22
    const-string v0, "__PH_INTERNAL__NO_PROCESS__"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-static {v0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    new-instance v3, Ljava/lang/StringBuilder;

    .line 30
    .line 31
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    const/16 v1, 0x7c

    .line 38
    .line 39
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    :goto_0
    new-instance v1, Lmew;

    .line 50
    .line 51
    check-cast p0, Lmfb;

    .line 52
    .line 53
    const/4 v3, 0x0

    .line 54
    invoke-direct {v1, p0, v0, p1, v3}, Lmew;-><init>(Lmfb;Ljava/lang/String;Lllp;I)V

    .line 55
    .line 56
    .line 57
    new-instance p0, Lmex;

    .line 58
    .line 59
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 60
    .line 61
    .line 62
    new-instance v0, Lllu;

    .line 63
    .line 64
    invoke-direct {v0}, Lllu;-><init>()V

    .line 65
    .line 66
    .line 67
    iput-object p1, v0, Lllu;->c:Lllp;

    .line 68
    .line 69
    iput-object v1, v0, Lllu;->a:Lllv;

    .line 70
    .line 71
    iput-object p0, v0, Lllu;->b:Lllv;

    .line 72
    .line 73
    const/4 p0, 0x1

    .line 74
    new-array p0, p0, [Llhz;

    .line 75
    .line 76
    sget-object p1, Lmen;->d:Llhz;

    .line 77
    .line 78
    aput-object p1, p0, v3

    .line 79
    .line 80
    iput-object p0, v0, Lllu;->d:[Llhz;

    .line 81
    .line 82
    iput-boolean v3, v0, Lllu;->e:Z

    .line 83
    .line 84
    invoke-virtual {v0}, Lllu;->a()Lluk;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-virtual {v2, p0}, Lljl;->l(Lluk;)Lmgt;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-static {p0}, Lucg;->l(Lmgt;)Lycb;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    return-object p0
.end method

.method public final n(Ljava/lang/String;)Lycb;
    .locals 1

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lmfb;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lmfb;->p(Ljava/lang/String;)Lmgt;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    new-instance v0, Lvdm;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, p1, v0}, Lmgt;->a(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-static {p0}, Lucg;->l(Lmgt;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final o(F)Lvbh;
    .locals 1

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    new-instance v0, Lvbh;

    .line 4
    .line 5
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljava/util/Random;

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    invoke-direct {v0, p0, p1}, Lvbh;-><init>(Ljava/util/Random;F)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method

.method public final p(Luux;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast p0, Luva;

    .line 7
    .line 8
    iget-object p0, p0, Luva;->a:Luuz;

    .line 9
    .line 10
    sget v0, Luuz;->c:I

    .line 11
    .line 12
    iget-object p0, p0, Luuz;->a:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final q(Luux;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Luva;

    .line 4
    .line 5
    iget-object p0, p0, Luva;->a:Luuz;

    .line 6
    .line 7
    sget v0, Luuz;->c:I

    .line 8
    .line 9
    iget-object p0, p0, Luuz;->a:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final r(Luen;)V
    .locals 4

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    move-object v0, p0

    .line 5
    check-cast v0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    new-instance v2, Lqiz;

    .line 22
    .line 23
    const/16 v3, 0xb

    .line 24
    .line 25
    invoke-direct {v2, p1, v1, v3}, Lqiz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    invoke-interface {v2}, Ljava/lang/Runnable;->run()V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    monitor-exit p0

    .line 33
    return-void

    .line 34
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    throw p1

    .line 36
    :catchall_0
    move-exception p1

    .line 37
    goto :goto_1
.end method

.method public final s()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final t(Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final declared-synchronized u(Ljava/lang/Object;)I
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lucg;->a:Ljava/lang/Object;

    .line 3
    .line 4
    check-cast v0, Lwtu;

    .line 5
    .line 6
    iget-object v0, v0, Lwtu;->a:Lwur;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lwur;->a(Ljava/lang/Object;)I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-virtual {v0, v1}, Lwur;->b(I)Lwtx;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-virtual {v0, p1, v1}, Lwtx;->c(Ljava/lang/Object;I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Ljava/lang/Integer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    monitor-exit p0

    .line 25
    const/4 p0, -0x1

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    :try_start_1
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 28
    .line 29
    .line 30
    move-result p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 31
    monitor-exit p0

    .line 32
    move p0, p1

    .line 33
    :goto_0
    return p0

    .line 34
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 35
    throw p1

    .line 36
    :catchall_0
    move-exception p1

    .line 37
    goto :goto_1
.end method

.method public final declared-synchronized v(Ljava/lang/Object;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lucg;->a:Ljava/lang/Object;

    .line 3
    .line 4
    check-cast v0, Lwtu;

    .line 5
    .line 6
    iget-object v0, v0, Lwtu;->a:Lwur;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lwur;->remove(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    monitor-exit p0

    .line 12
    return-void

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

.method public final declared-synchronized w()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lucg;->a:Ljava/lang/Object;

    .line 3
    .line 4
    check-cast v0, Lwtu;

    .line 5
    .line 6
    iget-object v0, v0, Lwtu;->a:Lwur;

    .line 7
    .line 8
    invoke-virtual {v0}, Lwur;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    monitor-exit p0

    .line 12
    return-void

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw v0

    .line 15
    :catchall_0
    move-exception v0

    .line 16
    goto :goto_0
.end method

.method public final x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;
    .locals 3

    .line 1
    sget v0, Lwnx;->a:I

    .line 2
    .line 3
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lyai;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-direct {v1, v0, p1, v2}, Lyai;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Laccp;

    .line 16
    .line 17
    invoke-virtual {p0, v1, p2}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final y(Lyag;Ljava/util/concurrent/Executor;)Lycb;
    .locals 3

    .line 1
    sget v0, Lwnx;->a:I

    .line 2
    .line 3
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lybc;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-direct {v1, v0, p1, v2}, Lybc;-><init>(Lwnp;Lyag;I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lucg;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Laccp;

    .line 16
    .line 17
    invoke-virtual {p0, v1, p2}, Laccp;->c(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final declared-synchronized z(Ljava/lang/Object;Lacjp;)Z
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0, p1}, Lucg;->u(Ljava/lang/Object;)I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    const/4 v1, -0x1

    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    if-ne v0, v1, :cond_0

    .line 10
    .line 11
    move v1, v2

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move v1, v3

    .line 14
    :goto_0
    if-eqz v1, :cond_1

    .line 15
    .line 16
    invoke-virtual {p2}, Lacjp;->a()V

    .line 17
    .line 18
    .line 19
    :cond_1
    iget-object p2, p0, Lucg;->a:Ljava/lang/Object;

    .line 20
    .line 21
    if-nez v1, :cond_2

    .line 22
    .line 23
    add-int/lit8 v3, v0, 0x1

    .line 24
    .line 25
    :cond_2
    check-cast p2, Lwtu;

    .line 26
    .line 27
    iget-object p2, p2, Lwtu;->a:Lwur;

    .line 28
    .line 29
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {p2, p1, v0}, Lwur;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    monitor-exit p0

    .line 37
    return v1

    .line 38
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 39
    throw p1

    .line 40
    :catchall_0
    move-exception p1

    .line 41
    goto :goto_1
.end method
