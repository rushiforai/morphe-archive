.class public final Lqsg;
.super Lndy;
.source "PG"


# instance fields
.field final synthetic a:Lojj;

.field final synthetic b:Landroid/content/Context;

.field public final synthetic c:Lqsh;


# direct methods
.method public constructor <init>(Lqsh;Lojj;Landroid/content/Context;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lqsg;->a:Lojj;

    .line 2
    .line 3
    iput-object p3, p0, Lqsg;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lqsg;->c:Lqsh;

    .line 9
    .line 10
    const-string p1, "one_handed_dialog"

    .line 11
    .line 12
    invoke-direct {p0, p1}, Lndy;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method protected final a(Lndr;)V
    .locals 3

    .line 1
    const v0, 0x7f0e0601

    .line 2
    .line 3
    .line 4
    invoke-interface {p1, v0}, Lndr;->D(I)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lqsg;->a:Lojj;

    .line 8
    .line 9
    new-instance v1, Lhwg;

    .line 10
    .line 11
    const/16 v2, 0xa

    .line 12
    .line 13
    invoke-direct {v1, p0, v0, v2}, Lhwg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    const v0, 0x7f14050b

    .line 17
    .line 18
    .line 19
    invoke-interface {p1, v0, v1}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 20
    .line 21
    .line 22
    new-instance v0, Lfci;

    .line 23
    .line 24
    const/16 v1, 0x14

    .line 25
    .line 26
    invoke-direct {v0, p0, v1}, Lfci;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    const p0, 0x7f1404f6

    .line 30
    .line 31
    .line 32
    invoke-interface {p1, p0, v0}, Lndr;->y(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method protected final b(Landroid/app/Dialog;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lqsg;->c:Lqsh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lojv;->ai()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/app/Dialog;->dismiss()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iput-object p1, v0, Lqsh;->b:Landroid/app/Dialog;

    .line 14
    .line 15
    iget-object p0, p0, Lqsg;->b:Landroid/content/Context;

    .line 16
    .line 17
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const-string p1, "one_handed_dialog_show_count"

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-virtual {p0, p1, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    add-int/lit8 v2, v2, 0x1

    .line 29
    .line 30
    invoke-virtual {p0, p1, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 31
    .line 32
    .line 33
    iget-object p0, v0, Lqsh;->c:Lqhw;

    .line 34
    .line 35
    sget-object p1, Lqsi;->a:Lqsi;

    .line 36
    .line 37
    new-array v0, v1, [Ljava/lang/Object;

    .line 38
    .line 39
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    :goto_0
    return-void
.end method

.method protected final c(Landroid/app/Dialog;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lqsg;->c:Lqsh;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    iput-object p1, p0, Lqsh;->b:Landroid/app/Dialog;

    .line 5
    .line 6
    iget-object p0, p0, Lqsh;->c:Lqhw;

    .line 7
    .line 8
    sget-object p1, Lqsi;->b:Lqsi;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    new-array v0, v0, [Ljava/lang/Object;

    .line 12
    .line 13
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
