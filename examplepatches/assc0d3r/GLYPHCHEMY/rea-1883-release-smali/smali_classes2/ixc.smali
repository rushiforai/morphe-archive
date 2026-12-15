.class final Lixc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldmv;


# instance fields
.field final synthetic a:Ldmy;

.field final synthetic b:F

.field final synthetic c:I

.field final synthetic d:Ljava/lang/Runnable;

.field final synthetic e:Lixd;


# direct methods
.method public constructor <init>(Lixd;Ldmy;FILjava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lixc;->a:Ldmy;

    .line 2
    .line 3
    iput p3, p0, Lixc;->b:F

    .line 4
    .line 5
    iput p4, p0, Lixc;->c:I

    .line 6
    .line 7
    iput-object p5, p0, Lixc;->d:Ljava/lang/Runnable;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lixc;->e:Lixd;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(Landroid/service/personalcontext/insight/ContextInsight;)V
    .locals 4

    .line 1
    new-instance v0, Lrxm;

    .line 2
    .line 3
    const-string v1, "NestaSuperInsertItemProvider.onAceEmbeddedInsight"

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
    if-eqz v1, :cond_2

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
    if-eqz p1, :cond_2

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/InsightDisplayDetails;->getContentDescription()Ljava/lang/CharSequence;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    if-eqz v1, :cond_1

    .line 33
    .line 34
    const-string v2, "gboard_chevron"

    .line 35
    .line 36
    invoke-virtual {v2, v1}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    iget-object p0, p0, Lixc;->a:Ldmy;

    .line 43
    .line 44
    sget-object p1, Lnqi;->a:Lnqi;

    .line 45
    .line 46
    new-instance v1, Liup;

    .line 47
    .line 48
    const/4 v2, 0x3

    .line 49
    invoke-direct {v1, p0, v2}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    invoke-interface {p1, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/InsightDisplayDetails;->getTitle()Ljava/lang/CharSequence;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    if-eqz p1, :cond_2

    .line 61
    .line 62
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-lez v1, :cond_2

    .line 67
    .line 68
    iget-object p0, p0, Lixc;->e:Lixd;

    .line 69
    .line 70
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    sget-object v1, Lnqi;->a:Lnqi;

    .line 75
    .line 76
    new-instance v2, Liwx;

    .line 77
    .line 78
    const/4 v3, 0x2

    .line 79
    invoke-direct {v2, p0, p1, v3}, Liwx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 83
    .line 84
    .line 85
    :cond_2
    :goto_0
    invoke-virtual {v0}, Lrxm;->close()V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :catchall_0
    move-exception p0

    .line 90
    :try_start_1
    invoke-virtual {v0}, Lrxm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 91
    .line 92
    .line 93
    goto :goto_1

    .line 94
    :catchall_1
    move-exception p1

    .line 95
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 96
    .line 97
    .line 98
    :goto_1
    throw p0
.end method

.method public final b(Ldnl;)V
    .locals 3

    .line 1
    iget v0, p0, Lixc;->b:F

    .line 2
    .line 3
    iget v1, p0, Lixc;->c:I

    .line 4
    .line 5
    iget-object v2, p0, Lixc;->a:Ldmy;

    .line 6
    .line 7
    invoke-static {v2, p1, v0, v1}, Lixh;->a(Landroid/view/View;Ldnl;FI)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lixc;->d:Ljava/lang/Runnable;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method
