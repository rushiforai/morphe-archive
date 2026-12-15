.class public final synthetic Ldmc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/service/personalcontext/embedded/InsightSurfaceClient$InsightReceiver;


# instance fields
.field public final synthetic a:Lacxs;


# direct methods
.method public synthetic constructor <init>(Lacxs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldmc;->a:Lacxs;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onReceive(Landroid/service/personalcontext/insight/ContextInsight;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldmc;->a:Lacxs;

    .line 2
    .line 3
    :try_start_0
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    return p0

    .line 11
    :catchall_0
    move-exception p0

    .line 12
    new-instance p1, Ldmh;

    .line 13
    .line 14
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 15
    .line 16
    .line 17
    throw p1
.end method
