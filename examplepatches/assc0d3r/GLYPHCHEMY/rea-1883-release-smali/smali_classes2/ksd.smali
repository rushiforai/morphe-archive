.class public final synthetic Lksd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lksf;

.field public final synthetic b:Ljava/util/function/Supplier;


# direct methods
.method public synthetic constructor <init>(Lksf;Ljava/util/function/Supplier;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lksd;->a:Lksf;

    .line 5
    .line 6
    iput-object p2, p0, Lksd;->b:Ljava/util/function/Supplier;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    .line 1
    iget-object v0, p0, Lksd;->a:Lksf;

    .line 2
    .line 3
    iget-boolean v1, v0, Lksf;->j:Z

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lksd;->b:Ljava/util/function/Supplier;

    .line 8
    .line 9
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lpvz;

    .line 14
    .line 15
    iget-object v1, v0, Lksf;->k:Lpvx;

    .line 16
    .line 17
    sget-object v2, Lqgi;->d:Lqgi;

    .line 18
    .line 19
    invoke-interface {p0, v2, v1}, Lpvz;->r(Lqgi;Lpvx;)V

    .line 20
    .line 21
    .line 22
    iget-object v1, v0, Lksf;->l:Lpvx;

    .line 23
    .line 24
    sget-object v2, Lqgi;->a:Lqgi;

    .line 25
    .line 26
    invoke-interface {p0, v2, v1}, Lpvz;->r(Lqgi;Lpvx;)V

    .line 27
    .line 28
    .line 29
    const/4 p0, 0x0

    .line 30
    iput-boolean p0, v0, Lksf;->j:Z

    .line 31
    .line 32
    :cond_0
    return-void
.end method
