.class public final Lrnp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrmf;


# instance fields
.field final synthetic a:Lacxs;

.field final synthetic b:Lrnr;

.field final synthetic c:Lacxs;

.field final synthetic d:Lqhw;

.field final synthetic e:Lacxh;

.field final synthetic f:Lacxs;

.field final synthetic g:Lacxs;

.field final synthetic h:Lacxx;

.field final synthetic i:Landroid/view/View;

.field final synthetic j:Lacxw;


# direct methods
.method public constructor <init>(Lacxs;Lrnr;Lacxs;Lqhw;Lacxh;Lacxs;Lacxs;Lacxx;Landroid/view/View;Lacxw;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrnp;->a:Lacxs;

    .line 2
    .line 3
    iput-object p2, p0, Lrnp;->b:Lrnr;

    .line 4
    .line 5
    iput-object p3, p0, Lrnp;->c:Lacxs;

    .line 6
    .line 7
    iput-object p4, p0, Lrnp;->d:Lqhw;

    .line 8
    .line 9
    iput-object p5, p0, Lrnp;->e:Lacxh;

    .line 10
    .line 11
    iput-object p6, p0, Lrnp;->f:Lacxs;

    .line 12
    .line 13
    iput-object p7, p0, Lrnp;->g:Lacxs;

    .line 14
    .line 15
    iput-object p8, p0, Lrnp;->h:Lacxx;

    .line 16
    .line 17
    iput-object p9, p0, Lrnp;->i:Landroid/view/View;

    .line 18
    .line 19
    iput-object p10, p0, Lrnp;->j:Lacxw;

    .line 20
    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a(Lrmc;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lrnp;->a:Lacxs;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    iget-object v0, p0, Lrnp;->b:Lrnr;

    .line 2
    .line 3
    iget-object v1, v0, Lrnr;->c:Lacxs;

    .line 4
    .line 5
    const-string v2, "Denied (Form)"

    .line 6
    .line 7
    invoke-interface {v1, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Lrnr;->e:Ltqv;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget-object v0, v0, Lrnr;->b:Lqxf;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    const/4 v3, 0x0

    .line 18
    invoke-interface {v0, v1, v2, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object p0, p0, Lrnp;->a:Lacxs;

    .line 22
    .line 23
    new-instance v0, Lrmc;

    .line 24
    .line 25
    sget-object v1, Lacuo;->a:Lacuo;

    .line 26
    .line 27
    const-string v2, ""

    .line 28
    .line 29
    invoke-direct {v0, v1, v2}, Lrmc;-><init>(Ljava/util/List;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final c(Lrmc;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lrnp;->b:Lrnr;

    .line 2
    .line 3
    iget-object v1, v0, Lrnr;->c:Lacxs;

    .line 4
    .line 5
    const-string v2, "Granted (Form)"

    .line 6
    .line 7
    invoke-interface {v1, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Lrnr;->e:Ltqv;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget-object v0, v0, Lrnr;->b:Lqxf;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    const/4 v3, 0x0

    .line 18
    invoke-interface {v0, v1, v2, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object p0, p0, Lrnp;->a:Lacxs;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final d(II)V
    .locals 2

    .line 1
    iget-object v0, p0, Lrnp;->c:Lacxs;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-interface {v0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Lactk;

    .line 12
    .line 13
    iget-object v0, p1, Lactk;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v0, Ljava/lang/String;

    .line 16
    .line 17
    iget-object p1, p1, Lactk;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p1, Lqic;

    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    iget-object p0, p0, Lrnp;->d:Lqhw;

    .line 24
    .line 25
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    const/4 v0, 0x1

    .line 30
    new-array v0, v0, [Ljava/lang/Object;

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    aput-object p2, v0, v1

    .line 34
    .line 35
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method public final e(ILjava/lang/String;)V
    .locals 5

    .line 1
    const-string v0, "errorMessage"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lrnr;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const/16 v1, 0xcd

    .line 13
    .line 14
    const-string v2, "SuperIconRendererManager.kt"

    .line 15
    .line 16
    const-string v3, "com/google/android/libraries/inputmethod/supericon/impl/SuperIconRendererManager$requestRemoteView$<anonymous>"

    .line 17
    .line 18
    const-string v4, "onError"

    .line 19
    .line 20
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxhd;

    .line 25
    .line 26
    const-string v1, "onError, errorCode: %d, %s"

    .line 27
    .line 28
    invoke-interface {v0, v1, p1, p2}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    sget-object p1, Lnqi;->a:Lnqi;

    .line 32
    .line 33
    new-instance p2, Lqsb;

    .line 34
    .line 35
    iget-object p0, p0, Lrnp;->e:Lacxh;

    .line 36
    .line 37
    const/16 v0, 0x11

    .line 38
    .line 39
    invoke-direct {p2, p0, v0}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-interface {p1, p2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final f(Ljava/lang/String;)V
    .locals 2

    .line 1
    const-string v0, "url"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lrnp;->b:Lrnr;

    .line 7
    .line 8
    iget-object p1, p0, Lrnr;->e:Ltqv;

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lrnr;->b:Lqxf;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-interface {p0, p1, v0, v1}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final g(Landroid/graphics/Bitmap;)V
    .locals 1

    .line 1
    const-string v0, "screenshot"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lrnp;->f:Lacxs;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final h(Lrmp;Landroid/view/SurfaceControlViewHost$SurfacePackage;III)V
    .locals 11

    .line 1
    const-string v0, "surfacePackage"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p2}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 7
    .line 8
    .line 9
    iget-object v7, p0, Lrnp;->b:Lrnr;

    .line 10
    .line 11
    iget-object v8, p0, Lrnp;->i:Landroid/view/View;

    .line 12
    .line 13
    iget-object v9, p0, Lrnp;->e:Lacxh;

    .line 14
    .line 15
    sget-object p2, Lnqi;->a:Lnqi;

    .line 16
    .line 17
    new-instance v0, Lrno;

    .line 18
    .line 19
    iget-object v1, p0, Lrnp;->g:Lacxs;

    .line 20
    .line 21
    iget-object v4, p0, Lrnp;->h:Lacxx;

    .line 22
    .line 23
    iget-object v10, p0, Lrnp;->j:Lacxw;

    .line 24
    .line 25
    move-object v3, p1

    .line 26
    move v5, p3

    .line 27
    move v6, p4

    .line 28
    move/from16 v2, p5

    .line 29
    .line 30
    invoke-direct/range {v0 .. v10}, Lrno;-><init>(Lacxs;ILrmp;Lacxx;IILrnr;Landroid/view/View;Lacxh;Lacxw;)V

    .line 31
    .line 32
    .line 33
    invoke-interface {p2, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method
