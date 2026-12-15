.class public final synthetic Lbvg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/Choreographer$FrameCallback;


# instance fields
.field public final synthetic a:Lbvh;

.field public final synthetic b:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>(Lbvh;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbvg;->a:Lbvh;

    .line 5
    .line 6
    iput-object p2, p0, Lbvg;->b:Ljava/lang/Runnable;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final doFrame(J)V
    .locals 6

    .line 1
    iget-object v0, p0, Lbvg;->a:Lbvh;

    .line 2
    .line 3
    iget-boolean v1, v0, Lbvh;->a:Z

    .line 4
    .line 5
    iget-wide v2, v0, Lbvh;->b:J

    .line 6
    .line 7
    const/4 v4, 0x1

    .line 8
    iput-boolean v4, v0, Lbvh;->a:Z

    .line 9
    .line 10
    const-wide/32 v4, 0xf4240

    .line 11
    .line 12
    .line 13
    div-long/2addr p1, v4

    .line 14
    iput-wide p1, v0, Lbvh;->b:J

    .line 15
    .line 16
    iget-object p0, p0, Lbvg;->b:Ljava/lang/Runnable;

    .line 17
    .line 18
    :try_start_0
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    iput-boolean v1, v0, Lbvh;->a:Z

    .line 22
    .line 23
    iput-wide v2, v0, Lbvh;->b:J

    .line 24
    .line 25
    return-void

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    iput-boolean v1, v0, Lbvh;->a:Z

    .line 28
    .line 29
    iput-wide v2, v0, Lbvh;->b:J

    .line 30
    .line 31
    throw p0
.end method
