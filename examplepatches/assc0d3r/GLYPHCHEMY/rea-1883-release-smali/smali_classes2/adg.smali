.class public final Ladg;
.super Landroid/hardware/camera2/CameraManager$AvailabilityCallback;
.source "PG"


# instance fields
.field final synthetic a:Ladl;

.field final synthetic b:Ladgp;


# direct methods
.method public constructor <init>(Ladl;Ladgp;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladg;->a:Ladl;

    .line 2
    .line 3
    iput-object p2, p0, Ladg;->b:Ladgp;

    .line 4
    .line 5
    invoke-direct {p0}, Landroid/hardware/camera2/CameraManager$AvailabilityCallback;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onCameraAvailable(Ljava/lang/String;)V
    .locals 2

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ladg;->a:Ladl;

    .line 7
    .line 8
    iget-object p0, p0, Ladg;->b:Ladgp;

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-virtual {v0, p0, p1, v1}, Ladl;->g(Ladgp;Ljava/lang/String;Z)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final onCameraUnavailable(Ljava/lang/String;)V
    .locals 2

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ladg;->a:Ladl;

    .line 7
    .line 8
    iget-object p0, p0, Ladg;->b:Ladgp;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, p0, p1, v1}, Ladl;->g(Ladgp;Ljava/lang/String;Z)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
