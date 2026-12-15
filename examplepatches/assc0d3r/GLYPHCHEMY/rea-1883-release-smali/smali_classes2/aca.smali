.class public final Laca;
.super Landroid/hardware/camera2/CameraCaptureSession$StateCallback;
.source "PG"


# instance fields
.field private final a:Laek;

.field private final b:Laei;

.field private final c:Landroid/os/Handler;

.field private final d:Ladbg;

.field private final e:Ladbg;

.field private final f:Lte;

.field private final g:Laxn;


# direct methods
.method public constructor <init>(Laek;Laei;Lafx;Laxn;Lte;Landroid/os/Handler;)V
    .locals 1

    .line 1
    const-string v0, "cameraErrorListener"

    .line 2
    .line 3
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "callbackHandler"

    .line 7
    .line 8
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Laca;->a:Laek;

    .line 15
    .line 16
    iput-object p2, p0, Laca;->b:Laei;

    .line 17
    .line 18
    iput-object p4, p0, Laca;->g:Laxn;

    .line 19
    .line 20
    iput-object p5, p0, Laca;->f:Lte;

    .line 21
    .line 22
    iput-object p6, p0, Laca;->c:Landroid/os/Handler;

    .line 23
    .line 24
    sget-object p1, Ladbh;->a:Ladbh;

    .line 25
    .line 26
    new-instance p2, Ladbg;

    .line 27
    .line 28
    invoke-direct {p2, p3, p1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 29
    .line 30
    .line 31
    iput-object p2, p0, Laca;->d:Ladbg;

    .line 32
    .line 33
    new-instance p2, Ladbg;

    .line 34
    .line 35
    const/4 p3, 0x0

    .line 36
    invoke-direct {p2, p3, p1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 37
    .line 38
    .line 39
    iput-object p2, p0, Laca;->e:Ladbg;

    .line 40
    .line 41
    return-void
.end method

.method private final a()V
    .locals 1

    .line 1
    iget-object p0, p0, Laca;->d:Ladbg;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Ladbg;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lafx;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-interface {p0}, Lafx;->h()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final b()V
    .locals 0

    .line 1
    invoke-direct {p0}, Laca;->a()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laca;->b:Laei;

    .line 5
    .line 6
    invoke-interface {p0}, Laei;->h()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method private final c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;
    .locals 3

    .line 1
    iget-object v0, p0, Laca;->e:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Laej;

    .line 6
    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    instance-of v1, p1, Landroid/hardware/camera2/CameraConstrainedHighSpeedCaptureSession;

    .line 10
    .line 11
    iget-object v2, p0, Laca;->a:Laek;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    new-instance v1, Labp;

    .line 16
    .line 17
    check-cast p1, Landroid/hardware/camera2/CameraConstrainedHighSpeedCaptureSession;

    .line 18
    .line 19
    iget-object p0, p0, Laca;->c:Landroid/os/Handler;

    .line 20
    .line 21
    invoke-direct {v1, v2, p1, p2, p0}, Labp;-><init>(Laek;Landroid/hardware/camera2/CameraConstrainedHighSpeedCaptureSession;Laxn;Landroid/os/Handler;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Laca;->c:Landroid/os/Handler;

    .line 26
    .line 27
    new-instance v1, Labo;

    .line 28
    .line 29
    invoke-direct {v1, v2, p1, p2, p0}, Labo;-><init>(Laek;Landroid/hardware/camera2/CameraCaptureSession;Laxn;Landroid/os/Handler;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    const/4 p0, 0x0

    .line 33
    invoke-virtual {v0, p0, v1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-nez p0, :cond_1

    .line 38
    .line 39
    iget-object p0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 40
    .line 41
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    move-object v1, p0

    .line 45
    check-cast v1, Laej;

    .line 46
    .line 47
    :cond_1
    return-object v1
.end method


# virtual methods
.method public final onActive(Landroid/hardware/camera2/CameraCaptureSession;)V
    .locals 3

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laca;->b:Laei;

    .line 7
    .line 8
    iget-object v1, p0, Laca;->g:Laxn;

    .line 9
    .line 10
    invoke-direct {p0, p1, v1}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-direct {p0, p1, v1}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-interface {v0, p1}, Laei;->a(Laej;)V

    .line 19
    .line 20
    .line 21
    iget-object p1, p0, Laca;->f:Lte;

    .line 22
    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    iget-object p0, p0, Laca;->a:Laek;

    .line 26
    .line 27
    invoke-interface {v2}, Laej;->a()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    check-cast p0, Labq;

    .line 32
    .line 33
    iget-object p0, p0, Labq;->a:Ljava/lang/String;

    .line 34
    .line 35
    const-string v1, "cameraId"

    .line 36
    .line 37
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    invoke-virtual {p1, p0, v0, v1}, Lte;->a(Ljava/lang/String;IZ)Ljava/util/List;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eqz v0, :cond_0

    .line 54
    .line 55
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;

    .line 60
    .line 61
    iget-object v1, p1, Lte;->a:Lvy;

    .line 62
    .line 63
    invoke-virtual {v0, v1}, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;->onActive(Landroid/hardware/camera2/CameraCaptureSession;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    return-void
.end method

.method public final onCaptureQueueEmpty(Landroid/hardware/camera2/CameraCaptureSession;)V
    .locals 3

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laca;->b:Laei;

    .line 7
    .line 8
    iget-object v1, p0, Laca;->g:Laxn;

    .line 9
    .line 10
    invoke-direct {p0, p1, v1}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-direct {p0, p1, v1}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-interface {v0, p1}, Laei;->b(Laej;)V

    .line 19
    .line 20
    .line 21
    iget-object p1, p0, Laca;->f:Lte;

    .line 22
    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    iget-object p0, p0, Laca;->a:Laek;

    .line 26
    .line 27
    invoke-interface {v2}, Laej;->a()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    check-cast p0, Labq;

    .line 32
    .line 33
    iget-object p0, p0, Labq;->a:Ljava/lang/String;

    .line 34
    .line 35
    const-string v1, "cameraId"

    .line 36
    .line 37
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    invoke-virtual {p1, p0, v0, v1}, Lte;->a(Ljava/lang/String;IZ)Ljava/util/List;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    const-string v0, "callbacks"

    .line 46
    .line 47
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-eqz v0, :cond_0

    .line 59
    .line 60
    iget-object v0, p1, Lte;->a:Lvy;

    .line 61
    .line 62
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    check-cast v1, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;

    .line 67
    .line 68
    invoke-static {v1, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/camera2/CameraCaptureSession$StateCallback;Landroid/hardware/camera2/CameraCaptureSession;)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_0
    return-void
.end method

.method public final onClosed(Landroid/hardware/camera2/CameraCaptureSession;)V
    .locals 3

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laca;->b:Laei;

    .line 7
    .line 8
    iget-object v1, p0, Laca;->g:Laxn;

    .line 9
    .line 10
    invoke-direct {p0, p1, v1}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-direct {p0, p1, v1}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-interface {v0, p1}, Laei;->c(Laej;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Laca;->b()V

    .line 22
    .line 23
    .line 24
    iget-object p1, p0, Laca;->f:Lte;

    .line 25
    .line 26
    if-eqz p1, :cond_0

    .line 27
    .line 28
    iget-object p0, p0, Laca;->a:Laek;

    .line 29
    .line 30
    invoke-interface {v2}, Laej;->a()I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    check-cast p0, Labq;

    .line 35
    .line 36
    iget-object p0, p0, Labq;->a:Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {p1, p0, v0}, Lte;->b(Ljava/lang/String;I)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method

.method public final onConfigureFailed(Landroid/hardware/camera2/CameraCaptureSession;)V
    .locals 2

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laca;->g:Laxn;

    .line 7
    .line 8
    iget-object v1, p0, Laca;->b:Laei;

    .line 9
    .line 10
    invoke-direct {p0, p1, v0}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-interface {v1, p1}, Laei;->d(Laej;)V

    .line 15
    .line 16
    .line 17
    invoke-direct {p0}, Laca;->b()V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Laca;->f:Lte;

    .line 21
    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Laca;->a:Laek;

    .line 25
    .line 26
    invoke-interface {p1}, Laej;->a()I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    check-cast p0, Labq;

    .line 31
    .line 32
    iget-object p0, p0, Labq;->a:Ljava/lang/String;

    .line 33
    .line 34
    invoke-virtual {v0, p0, p1}, Lte;->c(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    :cond_0
    return-void
.end method

.method public final onConfigured(Landroid/hardware/camera2/CameraCaptureSession;)V
    .locals 2

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laca;->g:Laxn;

    .line 7
    .line 8
    iget-object v1, p0, Laca;->b:Laei;

    .line 9
    .line 10
    invoke-direct {p0, p1, v0}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-interface {v1, p1}, Laei;->e(Laej;)V

    .line 15
    .line 16
    .line 17
    invoke-direct {p0}, Laca;->a()V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Laca;->f:Lte;

    .line 21
    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Laca;->a:Laek;

    .line 25
    .line 26
    invoke-interface {p1}, Laej;->a()I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    check-cast p0, Labq;

    .line 31
    .line 32
    iget-object p0, p0, Labq;->a:Ljava/lang/String;

    .line 33
    .line 34
    invoke-virtual {v0, p0, p1}, Lte;->d(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    :cond_0
    return-void
.end method

.method public final onReady(Landroid/hardware/camera2/CameraCaptureSession;)V
    .locals 3

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laca;->b:Laei;

    .line 7
    .line 8
    iget-object v1, p0, Laca;->g:Laxn;

    .line 9
    .line 10
    invoke-direct {p0, p1, v1}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-direct {p0, p1, v1}, Laca;->c(Landroid/hardware/camera2/CameraCaptureSession;Laxn;)Laej;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-interface {v0, p1}, Laei;->f(Laej;)V

    .line 19
    .line 20
    .line 21
    iget-object p1, p0, Laca;->f:Lte;

    .line 22
    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    iget-object p0, p0, Laca;->a:Laek;

    .line 26
    .line 27
    invoke-interface {v2}, Laej;->a()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    check-cast p0, Labq;

    .line 32
    .line 33
    iget-object p0, p0, Labq;->a:Ljava/lang/String;

    .line 34
    .line 35
    const-string v1, "cameraId"

    .line 36
    .line 37
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    invoke-virtual {p1, p0, v0, v1}, Lte;->a(Ljava/lang/String;IZ)Ljava/util/List;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eqz v0, :cond_0

    .line 54
    .line 55
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;

    .line 60
    .line 61
    iget-object v1, p1, Lte;->a:Lvy;

    .line 62
    .line 63
    invoke-virtual {v0, v1}, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;->onReady(Landroid/hardware/camera2/CameraCaptureSession;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    return-void
.end method
