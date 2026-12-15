.class public final Lpgv;
.super Lpju;
.source "PG"


# instance fields
.field public final synthetic a:Lpgw;


# direct methods
.method public constructor <init>(Lpgw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpgv;->a:Lpgw;

    .line 5
    .line 6
    invoke-direct {p0}, Lpju;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Lpjg;)V
    .locals 2

    .line 1
    invoke-interface {p1}, Lpjg;->ad()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p1}, Lnig;->e(Landroid/content/Context;)Landroid/view/Display;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p1}, Landroid/view/Display;->getDisplayId()I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    new-instance v0, Lmqy;

    .line 14
    .line 15
    const/4 v1, 0x4

    .line 16
    invoke-direct {v0, p0, p1, v1}, Lmqy;-><init>(Ljava/lang/Object;II)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lpgv;->a:Lpgw;

    .line 20
    .line 21
    iget-object p0, p0, Lpgw;->c:Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    new-instance v0, Lpai;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lpgv;->a:Lpgw;

    .line 9
    .line 10
    iget-object p0, p0, Lpgw;->c:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method
