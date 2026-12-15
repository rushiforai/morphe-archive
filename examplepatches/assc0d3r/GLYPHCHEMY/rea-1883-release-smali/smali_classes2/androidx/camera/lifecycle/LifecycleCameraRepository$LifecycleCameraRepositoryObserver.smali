.class public Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcdg;


# instance fields
.field public final a:Lcdh;

.field private final b:Layj;


# direct methods
.method public constructor <init>(Lcdh;Layj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;->a:Lcdh;

    .line 5
    .line 6
    iput-object p2, p0, Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;->b:Layj;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public onDestroy(Lcdh;)V
    .locals 0
    .annotation runtime Landroidx/lifecycle/OnLifecycleEvent;
        a = .enum Lcda;->ON_DESTROY:Lcda;
    .end annotation

    .line 1
    iget-object p0, p0, Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;->b:Layj;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Layj;->e(Lcdh;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public onStart(Lcdh;)V
    .locals 0
    .annotation runtime Landroidx/lifecycle/OnLifecycleEvent;
        a = .enum Lcda;->ON_START:Lcda;
    .end annotation

    .line 1
    iget-object p0, p0, Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;->b:Layj;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Layj;->b(Lcdh;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public onStop(Lcdh;)V
    .locals 0
    .annotation runtime Landroidx/lifecycle/OnLifecycleEvent;
        a = .enum Lcda;->ON_STOP:Lcda;
    .end annotation

    .line 1
    iget-object p0, p0, Landroidx/camera/lifecycle/LifecycleCameraRepository$LifecycleCameraRepositoryObserver;->b:Layj;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Layj;->c(Lcdh;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
