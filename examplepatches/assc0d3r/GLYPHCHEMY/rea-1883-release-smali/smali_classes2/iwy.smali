.class final Liwy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldmv;


# instance fields
.field final synthetic a:Ldmy;

.field final synthetic b:Liwz;


# direct methods
.method public constructor <init>(Liwz;Ldmy;)V
    .locals 0

    .line 1
    iput-object p2, p0, Liwy;->a:Ldmy;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liwy;->b:Liwz;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Landroid/service/personalcontext/insight/ContextInsight;)V
    .locals 4

    .line 1
    new-instance v0, Lrxm;

    .line 2
    .line 3
    const-string v1, "BrowsingHistorySuperInsertItemProvider.onAceEmbeddedInsight"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :try_start_0
    invoke-static {p1}, Lfhf;->ac(Landroid/service/personalcontext/insight/ContextInsight;)Ldos;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    move-object p1, v1

    .line 15
    :cond_0
    nop

    .line 16
    instance-of v1, p1, Landroid/service/personalcontext/insight/DisplayInsight;

    .line 17
    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    check-cast p1, Landroid/service/personalcontext/insight/DisplayInsight;

    .line 21
    .line 22
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/DisplayInsight;->getDetails()Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    if-eqz p1, :cond_1

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/InsightDisplayDetails;->getTitle()Ljava/lang/CharSequence;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    if-eqz p1, :cond_1

    .line 33
    .line 34
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-lez v1, :cond_1

    .line 39
    .line 40
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    sget-object v1, Lnqi;->a:Lnqi;

    .line 45
    .line 46
    new-instance v2, Liwx;

    .line 47
    .line 48
    const/4 v3, 0x0

    .line 49
    invoke-direct {v2, p0, p1, v3}, Liwx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 53
    .line 54
    .line 55
    :cond_1
    invoke-virtual {v0}, Lrxm;->close()V

    .line 56
    .line 57
    .line 58
    return-void

    .line 59
    :catchall_0
    move-exception p0

    .line 60
    :try_start_1
    invoke-virtual {v0}, Lrxm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :catchall_1
    move-exception p1

    .line 65
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 66
    .line 67
    .line 68
    :goto_0
    throw p0
.end method

.method public final b(Ldnl;)V
    .locals 2

    .line 1
    iget-object p0, p0, Liwy;->a:Ldmy;

    .line 2
    .line 3
    const/high16 v0, 0x42400000    # 48.0f

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {p0, p1, v0, v1}, Lixh;->a(Landroid/view/View;Ldnl;FI)V

    .line 7
    .line 8
    .line 9
    return-void
.end method
