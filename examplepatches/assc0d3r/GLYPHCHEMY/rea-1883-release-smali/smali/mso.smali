.class public Lmso;
.super Lojv;
.source "PG"

# interfaces
.implements Lojl;
.implements Lnzf;


# static fields
.field public static final a:Lxhg;

.field private static final c:Lxaf;


# instance fields
.field public final b:Lmsk;

.field private final d:Lpmi;

.field private final e:Lplo;

.field private final f:Lphe;

.field private final g:Lpgl;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const/16 v0, 0x73

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0xd3

    .line 8
    .line 9
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    const/16 v2, 0xd4

    .line 14
    .line 15
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    const/16 v3, 0xda

    .line 20
    .line 21
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-static {v0, v1, v2, v3}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lmso;->c:Lxaf;

    .line 30
    .line 31
    const-string v0, "com/google/android/libraries/inputmethod/accessory/indicator/PkIndicatorController"

    .line 32
    .line 33
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Lmso;->a:Lxhg;

    .line 38
    .line 39
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmsl;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lmsl;-><init>(Lmso;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lmso;->d:Lpmi;

    .line 10
    .line 11
    new-instance v0, Lplo;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lplo;-><init>(Lmso;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lmso;->e:Lplo;

    .line 17
    .line 18
    new-instance v0, Lmsm;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Lmsm;-><init>(Lmso;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lmso;->f:Lphe;

    .line 24
    .line 25
    new-instance v0, Lmsn;

    .line 26
    .line 27
    invoke-direct {v0, p0}, Lmsn;-><init>(Lmso;)V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lmso;->g:Lpgl;

    .line 31
    .line 32
    new-instance v0, Lmsk;

    .line 33
    .line 34
    new-instance v1, Lpjr;

    .line 35
    .line 36
    invoke-direct {v1}, Lpjq;-><init>()V

    .line 37
    .line 38
    .line 39
    invoke-direct {v0, v1, p1}, Lmsk;-><init>(Lpjq;Lqhw;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lmso;->b:Lmsk;

    .line 43
    .line 44
    return-void
.end method

.method public static e(Z)Lmse;
    .locals 2

    .line 1
    invoke-static {}, Lmse;->a()Lmsc;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lmsd;->a:Lmsd;

    .line 6
    .line 7
    iput-object v1, v0, Lmsc;->a:Lmsd;

    .line 8
    .line 9
    const v1, 0x7f080480

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lmsc;->d(I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lmsc;->b(Z)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Lmsc;->a()Lmse;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method


# virtual methods
.method public final c()V
    .locals 3

    .line 1
    iget-object v0, p0, Lmso;->g:Lpgl;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpgl;->j()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lmso;->f:Lphe;

    .line 7
    .line 8
    invoke-virtual {v0}, Lphe;->h()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lmso;->d:Lpmi;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpmi;->g()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lmso;->e:Lplo;

    .line 17
    .line 18
    const-class v1, Lplp;

    .line 19
    .line 20
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2, v0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lmso;->b:Lmsk;

    .line 28
    .line 29
    iget-object v1, v0, Lmsk;->e:Landroid/view/View;

    .line 30
    .line 31
    invoke-virtual {v0, v1}, Lmsk;->e(Landroid/view/View;)V

    .line 32
    .line 33
    .line 34
    iget-object v1, v0, Lmsk;->j:Ljava/lang/Runnable;

    .line 35
    .line 36
    invoke-static {v1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 37
    .line 38
    .line 39
    iget-object v1, v0, Lmsk;->k:Ljava/lang/Runnable;

    .line 40
    .line 41
    invoke-static {v1}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 42
    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    iput-object v1, v0, Lmsk;->l:Loki;

    .line 46
    .line 47
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-virtual {v0, p0}, Loki;->d(Lnzf;)V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method public final if()V
    .locals 4

    .line 1
    iget-object v0, p0, Lmso;->d:Lpmi;

    .line 2
    .line 3
    sget-object v1, Lnqi;->a:Lnqi;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 6
    .line 7
    .line 8
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object v2, p0, Lmso;->e:Lplo;

    .line 13
    .line 14
    const-class v3, Lplp;

    .line 15
    .line 16
    invoke-virtual {v0, v2, v3, v1}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lmso;->f:Lphe;

    .line 20
    .line 21
    sget-object v2, Lnqi;->b:Lnqi;

    .line 22
    .line 23
    invoke-virtual {v0, v2}, Lphe;->g(Ljava/util/concurrent/Executor;)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lmso;->g:Lpgl;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Lmso;->b:Lmsk;

    .line 32
    .line 33
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    iput-object v1, v0, Lmsk;->l:Loki;

    .line 38
    .line 39
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-virtual {v0, p0}, Loki;->b(Lnzf;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 3

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1}, Lojj;->j()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p1, Lojj;->a:Lqdz;

    .line 12
    .line 13
    sget-object v2, Lqdz;->i:Lqdz;

    .line 14
    .line 15
    if-eq v1, v2, :cond_0

    .line 16
    .line 17
    sget-object v1, Lmso;->c:Lxaf;

    .line 18
    .line 19
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-virtual {v1, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-nez v1, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Lmso;->b:Lmsk;

    .line 30
    .line 31
    invoke-virtual {p0}, Lmsk;->d()V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const/16 v1, -0x27d7

    .line 36
    .line 37
    if-ne v0, v1, :cond_1

    .line 38
    .line 39
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    if-eqz p1, :cond_1

    .line 44
    .line 45
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 46
    .line 47
    instance-of v0, p1, Lmse;

    .line 48
    .line 49
    if-eqz v0, :cond_1

    .line 50
    .line 51
    check-cast p1, Lmse;

    .line 52
    .line 53
    iget-object p0, p0, Lmso;->b:Lmsk;

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Lmsk;->i(Lmse;)V

    .line 56
    .line 57
    .line 58
    const/4 p0, 0x1

    .line 59
    goto :goto_1

    .line 60
    :cond_1
    :goto_0
    const/4 p0, 0x0

    .line 61
    :goto_1
    return p0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()Z
    .locals 1

    .line 1
    invoke-static {}, Lplp;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lmso;->b:Lmsk;

    .line 8
    .line 9
    iget-object v0, v0, Lmsk;->f:Lmse;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-virtual {p0}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-static {p0}, Lodi;->X(Landroid/view/inputmethod/EditorInfo;)Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-eqz p0, :cond_0

    .line 32
    .line 33
    const/4 p0, 0x1

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const/4 p0, 0x0

    .line 36
    :goto_0
    return p0
.end method

.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmso;->b:Lmsk;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lmsk;->g(Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-static {v1, p1}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lmso;->t()Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    const/4 p0, 0x1

    .line 25
    invoke-static {p0}, Lmso;->e(Z)Lmse;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {v0, p0}, Lmsk;->i(Lmse;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method
