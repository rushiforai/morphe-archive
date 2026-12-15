.class public Lasn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field final a:Ljava/util/Set;

.field final b:Ljava/util/List;

.field final c:Ljava/util/List;

.field public final d:Ljava/util/List;

.field public e:Lasp;

.field public f:Landroid/hardware/camera2/params/InputConfiguration;

.field public g:I

.field public h:Lass;

.field public final i:Lrdr;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lasn;->a:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v0, Lrdr;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, v1}, Lrdr;-><init>([B)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lasn;->i:Lrdr;

    .line 18
    .line 19
    new-instance v0, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lasn;->b:Ljava/util/List;

    .line 25
    .line 26
    new-instance v0, Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lasn;->c:Ljava/util/List;

    .line 32
    .line 33
    new-instance v0, Ljava/util/ArrayList;

    .line 34
    .line 35
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 36
    .line 37
    .line 38
    iput-object v0, p0, Lasn;->d:Ljava/util/List;

    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    iput v0, p0, Lasn;->g:I

    .line 42
    .line 43
    return-void
.end method

.method public static b(Latk;Landroid/util/Size;)Lasn;
    .locals 2

    .line 1
    invoke-interface {p0}, Latk;->A()Lasq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v1, Lasn;

    .line 8
    .line 9
    invoke-direct {v1}, Lasn;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-interface {v0, p1, p0, v1}, Lasq;->a(Landroid/util/Size;Latk;Lasn;)V

    .line 13
    .line 14
    .line 15
    return-object v1

    .line 16
    :cond_0
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 17
    .line 18
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-interface {p0, v0}, Latk;->q(Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    const-string v0, "Implementation is missing option unpacker for "

    .line 31
    .line 32
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw p1
.end method


# virtual methods
.method public a()Lasu;
    .locals 10

    .line 1
    new-instance v0, Lasu;

    .line 2
    .line 3
    new-instance v1, Ljava/util/ArrayList;

    .line 4
    .line 5
    iget-object v2, p0, Lasn;->a:Ljava/util/Set;

    .line 6
    .line 7
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 8
    .line 9
    .line 10
    new-instance v2, Ljava/util/ArrayList;

    .line 11
    .line 12
    iget-object v3, p0, Lasn;->b:Ljava/util/List;

    .line 13
    .line 14
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 15
    .line 16
    .line 17
    new-instance v3, Ljava/util/ArrayList;

    .line 18
    .line 19
    iget-object v4, p0, Lasn;->c:Ljava/util/List;

    .line 20
    .line 21
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 22
    .line 23
    .line 24
    new-instance v4, Ljava/util/ArrayList;

    .line 25
    .line 26
    iget-object v5, p0, Lasn;->d:Ljava/util/List;

    .line 27
    .line 28
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 29
    .line 30
    .line 31
    iget-object v5, p0, Lasn;->i:Lrdr;

    .line 32
    .line 33
    invoke-virtual {v5}, Lrdr;->g()Laqv;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    iget-object v6, p0, Lasn;->e:Lasp;

    .line 38
    .line 39
    iget-object v7, p0, Lasn;->f:Landroid/hardware/camera2/params/InputConfiguration;

    .line 40
    .line 41
    iget v8, p0, Lasn;->g:I

    .line 42
    .line 43
    iget-object v9, p0, Lasn;->h:Lass;

    .line 44
    .line 45
    invoke-direct/range {v0 .. v9}, Lasu;-><init>(Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Laqv;Lasp;Landroid/hardware/camera2/params/InputConfiguration;ILass;)V

    .line 46
    .line 47
    .line 48
    return-object v0
.end method

.method public final c(Ljava/util/Collection;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Landroid/hardware/camera2/CameraDevice$StateCallback;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lasn;->f(Landroid/hardware/camera2/CameraDevice$StateCallback;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    return-void
.end method

.method public final d(Ljava/util/Collection;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lasn;->i:Lrdr;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lrdr;->h(Ljava/util/Collection;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e(Ljava/util/List;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lasn;->i(Landroid/hardware/camera2/CameraCaptureSession$StateCallback;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    return-void
.end method

.method public final f(Landroid/hardware/camera2/CameraDevice$StateCallback;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lasn;->b:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final g(Laqz;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lasn;->i:Lrdr;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lrdr;->k(Laqz;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final h(Lard;Ljava/lang/String;)V
    .locals 1

    .line 1
    sget-object v0, Lalf;->b:Lalf;

    .line 2
    .line 3
    invoke-static {p1}, Lass;->a(Lard;)Lasr;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p1, v0}, Lasr;->b(Lalf;)V

    .line 8
    .line 9
    .line 10
    iput-object p2, p1, Lasr;->c:Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {p1}, Lasr;->a()Lass;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iget-object p0, p0, Lasn;->a:Ljava/util/Set;

    .line 17
    .line 18
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final i(Landroid/hardware/camera2/CameraCaptureSession$StateCallback;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lasn;->c:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final j(Lard;Lalf;Ljava/lang/String;I)V
    .locals 1

    .line 1
    invoke-static {p1}, Lass;->a(Lard;)Lasr;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object p3, v0, Lasr;->c:Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {v0, p2}, Lasr;->b(Lalf;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, p4}, Lasr;->c(I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Lasr;->a()Lass;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    iget-object p3, p0, Lasn;->a:Ljava/util/Set;

    .line 18
    .line 19
    invoke-interface {p3, p2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lasn;->i:Lrdr;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Lrdr;->l(Lard;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final k(Landroid/util/Range;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lasn;->i:Lrdr;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lrdr;->m(Landroid/util/Range;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final l(I)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lasn;->i:Lrdr;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lrdr;->o(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final m(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lasn;->i:Lrdr;

    .line 2
    .line 3
    iput p1, p0, Lrdr;->b:I

    .line 4
    .line 5
    return-void
.end method

.method public final n(I)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lasn;->i:Lrdr;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lrdr;->p(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final o(Laki;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lasn;->i:Lrdr;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lrdr;->q(Laki;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lasn;->d:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final p(Laki;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lasn;->i:Lrdr;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lrdr;->q(Laki;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
