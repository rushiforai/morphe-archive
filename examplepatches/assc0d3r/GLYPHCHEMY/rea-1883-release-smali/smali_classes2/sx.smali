.class public final Lsx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lalg;


# instance fields
.field public final a:Larz;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Larz;->a()Larz;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lsx;->a:Larz;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lsy;
    .locals 2

    .line 1
    iget-object p0, p0, Lsx;->a:Larz;

    .line 2
    .line 3
    new-instance v0, Lsy;

    .line 4
    .line 5
    invoke-static {p0}, Lasc;->f(Laqz;)Lasc;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v1, "from(...)"

    .line 10
    .line 11
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-direct {v0, p0}, Lsy;-><init>(Laqz;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method

.method public final b(Laqz;)V
    .locals 5

    .line 1
    const-string v0, "config"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Laqz;->t()Ljava/util/Set;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Laqw;

    .line 25
    .line 26
    const-string v2, "null cannot be cast to non-null type androidx.camera.core.impl.Config.Option<kotlin.Any>"

    .line 27
    .line 28
    invoke-static {v1, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object v2, p0, Lsx;->a:Larz;

    .line 32
    .line 33
    invoke-interface {p1, v1}, Laqz;->V(Laqw;)Laqy;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-interface {p1, v1}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-virtual {v2, v1, v3, v4}, Larz;->d(Laqw;Laqy;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    return-void
.end method

.method public final c(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "key"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lsx;->a:Larz;

    .line 7
    .line 8
    invoke-static {p1}, La;->bN(Landroid/hardware/camera2/CaptureRequest$Key;)Laqw;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-virtual {p0, p1, p2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final d()Larz;
    .locals 0

    .line 1
    iget-object p0, p0, Lsx;->a:Larz;

    .line 2
    .line 3
    return-object p0
.end method
