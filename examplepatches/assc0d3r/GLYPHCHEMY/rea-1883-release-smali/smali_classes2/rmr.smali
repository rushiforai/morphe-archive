.class public final synthetic Lrmr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field public final synthetic a:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final synthetic b:Lrmv;

.field public final synthetic c:I

.field public final synthetic d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

.field public final synthetic e:Lkvz;


# direct methods
.method public synthetic constructor <init>(Ljava/util/concurrent/atomic/AtomicBoolean;Lrmv;Lkvz;ILandroid/view/SurfaceControlViewHost$SurfacePackage;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrmr;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    iput-object p2, p0, Lrmr;->b:Lrmv;

    .line 7
    .line 8
    iput-object p3, p0, Lrmr;->e:Lkvz;

    .line 9
    .line 10
    iput p4, p0, Lrmr;->c:I

    .line 11
    .line 12
    iput-object p5, p0, Lrmr;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    check-cast p1, Ljava/lang/Throwable;

    .line 2
    .line 3
    iget-object p1, p0, Lrmr;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    const/4 v1, 0x1

    .line 7
    invoke-virtual {p1, v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    iget-object p1, p0, Lrmr;->d:Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 14
    .line 15
    iget v0, p0, Lrmr;->c:I

    .line 16
    .line 17
    iget-object v1, p0, Lrmr;->e:Lkvz;

    .line 18
    .line 19
    iget-object p0, p0, Lrmr;->b:Lrmv;

    .line 20
    .line 21
    invoke-virtual {p0, v1, v0, p1}, Lrmv;->k(Lkvz;ILandroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    sget-object p0, Lactx;->a:Lactx;

    .line 25
    .line 26
    return-object p0
.end method
