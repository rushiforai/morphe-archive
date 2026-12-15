.class public final Lmwx;
.super Lmwr;
.source "PG"


# static fields
.field static final c:Lomh;


# instance fields
.field public final d:Lnki;

.field private final e:Lxaf;

.field private final f:Lomf;

.field private g:Lmyx;

.field private h:Loao;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    const-string v1, "ro.com.google.ime.icon_order"

    .line 4
    .line 5
    const-string v2, "config_access_points_order"

    .line 6
    .line 7
    invoke-static {v2, v0, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lmwx;->c:Lomh;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lnki;Lxaf;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Lmwr;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lfhl;

    .line 5
    .line 6
    const/16 v1, 0xc

    .line 7
    .line 8
    invoke-direct {v0, p0, v1}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lmwx;->f:Lomf;

    .line 12
    .line 13
    iput-object p3, p0, Lmwx;->e:Lxaf;

    .line 14
    .line 15
    iput-object p2, p0, Lmwx;->d:Lnki;

    .line 16
    .line 17
    invoke-virtual {p0}, Lmwr;->l()Z

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    if-nez p2, :cond_0

    .line 22
    .line 23
    new-instance p2, Lmyx;

    .line 24
    .line 25
    new-instance p3, Lacjv;

    .line 26
    .line 27
    invoke-direct {p3, p0}, Lacjv;-><init>(Lmwx;)V

    .line 28
    .line 29
    .line 30
    invoke-direct {p2, p1, p3}, Lmyx;-><init>(Landroid/content/Context;Lacjv;)V

    .line 31
    .line 32
    .line 33
    iput-object p2, p0, Lmwx;->g:Lmyx;

    .line 34
    .line 35
    :cond_0
    invoke-direct {p0}, Lmwx;->r()Lwyx;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    invoke-virtual {p0, p1}, Lmwr;->i(Ljava/util/List;)V

    .line 40
    .line 41
    .line 42
    sget-object p0, Lmwx;->c:Lomh;

    .line 43
    .line 44
    invoke-interface {p0, v0}, Lomh;->i(Lomf;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method public static synthetic n(Lmwx;)Lwyx;
    .locals 0

    .line 1
    invoke-super {p0}, Lmwr;->d()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method static o(Landroid/content/Context;Lxaf;)Lwyx;
    .locals 1

    .line 1
    invoke-static {}, Lmxn;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p1}, Lmwx;->t(Lxaf;)Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    :goto_0
    if-nez v0, :cond_1

    .line 14
    .line 15
    invoke-static {p1}, Lmwx;->s(Lxaf;)Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    invoke-static {p0}, Lmwx;->x(Landroid/content/Context;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    invoke-static {p1, p0}, Lmwx;->u(Lxaf;Z)Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    :cond_1
    return-object v0
.end method

.method public static p(Lxaf;)Lwyx;
    .locals 3

    .line 1
    sget-object v0, Lmwx;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    const-string v1, ";"

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-static {v0, v2, p0}, Lmwr;->c([Ljava/lang/String;Lwqz;Lxaf;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    move-object v2, p0

    .line 33
    :cond_0
    return-object v2
.end method

.method private final r()Lwyx;
    .locals 3

    .line 1
    invoke-direct {p0}, Lmwx;->v()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lmwx;->w()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lmwx;->e:Lxaf;

    .line 8
    .line 9
    invoke-static {v0}, Lmwx;->p(Lxaf;)Lwyx;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    if-nez v1, :cond_2

    .line 14
    .line 15
    invoke-virtual {p0}, Lmwr;->l()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-static {v0}, Lmwx;->t(Lxaf;)Lwyx;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object p0, p0, Lmwx;->f:Lomf;

    .line 28
    .line 29
    sget-object v0, Lmve;->l:Lomh;

    .line 30
    .line 31
    invoke-interface {v0, p0}, Lomh;->i(Lomf;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-static {v0}, Lmwx;->s(Lxaf;)Lwyx;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    if-nez v1, :cond_1

    .line 40
    .line 41
    iget-object v1, p0, Lmwx;->a:Landroid/content/Context;

    .line 42
    .line 43
    invoke-static {v1}, Lmwx;->x(Landroid/content/Context;)Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    invoke-static {v0, v1}, Lmwx;->u(Lxaf;Z)Lwyx;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-direct {p0}, Lmwx;->w()V

    .line 52
    .line 53
    .line 54
    new-instance v2, Lmww;

    .line 55
    .line 56
    invoke-direct {v2, p0, v1}, Lmww;-><init>(Lmwx;Z)V

    .line 57
    .line 58
    .line 59
    iput-object v2, p0, Lmwx;->h:Loao;

    .line 60
    .line 61
    sget-object v1, Lnqi;->a:Lnqi;

    .line 62
    .line 63
    invoke-virtual {v2, v1}, Loao;->d(Ljava/util/concurrent/Executor;)V

    .line 64
    .line 65
    .line 66
    move-object v1, v0

    .line 67
    :cond_1
    iget-object p0, p0, Lmwx;->f:Lomf;

    .line 68
    .line 69
    sget-object v0, Lmve;->a:Lomh;

    .line 70
    .line 71
    invoke-interface {v0, p0}, Lomh;->i(Lomf;)V

    .line 72
    .line 73
    .line 74
    :cond_2
    :goto_0
    return-object v1
.end method

.method private static s(Lxaf;)Lwyx;
    .locals 3

    .line 1
    sget-object v0, Lmve;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->a()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Ljava/lang/String;

    .line 15
    .line 16
    const-string v1, ";"

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-static {v0, v2, p0}, Lmwr;->c([Ljava/lang/String;Lwqz;Lxaf;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    move-object v2, p0

    .line 33
    :cond_0
    return-object v2
.end method

.method private static t(Lxaf;)Lwyx;
    .locals 2

    .line 1
    sget-object v0, Lmve;->l:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/String;

    .line 8
    .line 9
    const-string v1, ";"

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-static {v0, v1, p0}, Lmwr;->c([Ljava/lang/String;Lwqz;Lxaf;)Lwyx;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-nez v0, :cond_0

    .line 25
    .line 26
    move-object v1, p0

    .line 27
    :cond_0
    return-object v1
.end method

.method private static u(Lxaf;Z)Lwyx;
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    const-string p1, "sticker;gif_search;settings;split;floating_keyboard;keyboard_resizing;one_handed;translate;clipboard;theme_setting;textediting;share;"

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    sget-object p1, Lmve;->a:Lomh;

    .line 7
    .line 8
    invoke-interface {p1}, Lomh;->d()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Ljava/lang/String;

    .line 13
    .line 14
    :goto_0
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    sget-object p0, Lxed;->a:Lwyx;

    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_1
    const-string v0, ";"

    .line 24
    .line 25
    invoke-virtual {p1, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    const/4 v0, 0x0

    .line 30
    invoke-static {p1, v0, p0}, Lmwr;->c([Ljava/lang/String;Lwqz;Lxaf;)Lwyx;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :goto_1
    return-object p0
.end method

.method private final v()V
    .locals 1

    .line 1
    sget-object v0, Lmve;->a:Lomh;

    .line 2
    .line 3
    iget-object p0, p0, Lmwx;->f:Lomf;

    .line 4
    .line 5
    invoke-interface {v0, p0}, Lomh;->k(Lomf;)V

    .line 6
    .line 7
    .line 8
    sget-object v0, Lmve;->l:Lomh;

    .line 9
    .line 10
    invoke-interface {v0, p0}, Lomh;->k(Lomf;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private final w()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmwx;->h:Loao;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Loao;->f()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmwx;->h:Loao;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private static x(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-static {p0}, Loaq;->a(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Loap;->a()Loam;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    sget-object v0, Loam;->g:Loam;

    .line 12
    .line 13
    if-eq p0, v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method


# virtual methods
.method protected final b(I)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lmwr;->l()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lmwx;->g:Lmyx;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lmyx;->r(I)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-super {p0, p1}, Lmwr;->b(I)I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    :goto_0
    return p0
.end method

.method public final d()Lwyx;
    .locals 1

    .line 1
    iget-object v0, p0, Lmwx;->g:Lmyx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0}, Lmwr;->d()Lwyx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {v0, p0}, Lmyx;->s(Ljava/util/List;)Lwyx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-super {p0}, Lmwr;->d()Lwyx;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :goto_0
    return-object p0
.end method

.method public final f()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lmwr;->l()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Lmwx;->g:Lmyx;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    invoke-virtual {v1}, Lmwu;->i()V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lmwx;->g:Lmyx;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    if-nez v1, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Lmwx;->a:Landroid/content/Context;

    .line 21
    .line 22
    new-instance v1, Lmyx;

    .line 23
    .line 24
    new-instance v2, Lacjv;

    .line 25
    .line 26
    invoke-direct {v2, p0}, Lacjv;-><init>(Lmwx;)V

    .line 27
    .line 28
    .line 29
    invoke-direct {v1, v0, v2}, Lmyx;-><init>(Landroid/content/Context;Lacjv;)V

    .line 30
    .line 31
    .line 32
    iput-object v1, p0, Lmwx;->g:Lmyx;

    .line 33
    .line 34
    :cond_1
    :goto_0
    invoke-virtual {p0}, Lmwx;->q()V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final g(Z)V
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p1, Lrjb;->a:Lqpc;

    .line 4
    .line 5
    invoke-static {p1}, Lqpg;->f(Lqpc;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lmwx;->g:Lmyx;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lmwu;->c()V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    invoke-super {p0}, Lmwr;->h()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lmwx;->w()V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Lmwx;->v()V

    .line 8
    .line 9
    .line 10
    sget-object v0, Lmwx;->c:Lomh;

    .line 11
    .line 12
    iget-object v1, p0, Lmwx;->f:Lomf;

    .line 13
    .line 14
    invoke-interface {v0, v1}, Lomh;->k(Lomf;)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lmwx;->g:Lmyx;

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {v0}, Lmwu;->i()V

    .line 22
    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    iput-object v0, p0, Lmwx;->g:Lmyx;

    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public final j(Ljava/util/List;)V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/UnsupportedOperationException;-><init>()V

    .line 4
    .line 5
    .line 6
    throw p0
.end method

.method public final k()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final q()V
    .locals 3

    .line 1
    invoke-direct {p0}, Lmwx;->r()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_2

    .line 10
    .line 11
    invoke-virtual {p0}, Lmwr;->d()Lwyx;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Lmwr;->i(Ljava/util/List;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    new-instance v2, Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-direct {v2, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 28
    .line 29
    .line 30
    invoke-interface {v2, v0}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 31
    .line 32
    .line 33
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-nez v1, :cond_1

    .line 38
    .line 39
    invoke-static {v2}, Ljava/util/Collections;->sort(Ljava/util/List;)V

    .line 40
    .line 41
    .line 42
    new-instance v1, Ljava/util/ArrayList;

    .line 43
    .line 44
    invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 45
    .line 46
    .line 47
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 48
    .line 49
    .line 50
    move-object v0, v1

    .line 51
    :cond_1
    invoke-virtual {p0, v0}, Lmwr;->i(Ljava/util/List;)V

    .line 52
    .line 53
    .line 54
    :cond_2
    :goto_0
    return-void
.end method
