.class public final synthetic Lnla;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lfqx;Lfqz;Lqgi;ZI)V
    .locals 0

    .line 1
    iput p5, p0, Lnla;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnla;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnla;->d:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lnla;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-boolean p4, p0, Lnla;->a:Z

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lnlb;ZLphq;Lpho;I)V
    .locals 0

    .line 15
    iput p5, p0, Lnla;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnla;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Lnla;->a:Z

    iput-object p3, p0, Lnla;->c:Ljava/lang/Object;

    iput-object p4, p0, Lnla;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lrhx;Ljava/lang/String;ZLqgi;I)V
    .locals 0

    .line 16
    iput p5, p0, Lnla;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnla;->d:Ljava/lang/Object;

    iput-object p2, p0, Lnla;->c:Ljava/lang/Object;

    iput-boolean p3, p0, Lnla;->a:Z

    iput-object p4, p0, Lnla;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 4

    .line 1
    iget v0, p0, Lnla;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_0

    .line 8
    .line 9
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-interface {v0, p1, v1}, Lpxm;->d(Landroid/view/View;I)V

    .line 14
    .line 15
    .line 16
    iget-object p1, p0, Lnla;->b:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p1, Lqgi;

    .line 19
    .line 20
    invoke-static {p1}, Lrhx;->e(Lqgi;)Lrbh;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iget-boolean v0, p0, Lnla;->a:Z

    .line 25
    .line 26
    iget-object v1, p0, Lnla;->c:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object p0, p0, Lnla;->d:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Lrhx;

    .line 31
    .line 32
    check-cast v1, Ljava/lang/String;

    .line 33
    .line 34
    invoke-virtual {p0, v0, v1, p1}, Lrhx;->x(ZLjava/lang/String;Lrbh;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-object v0, p0, Lnla;->c:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v0, Lqgi;

    .line 41
    .line 42
    invoke-static {v0}, Lfqx;->a(Lqgi;)Lrbh;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget-boolean v1, p0, Lnla;->a:Z

    .line 47
    .line 48
    iget-object v2, p0, Lnla;->d:Ljava/lang/Object;

    .line 49
    .line 50
    iget-object p0, p0, Lnla;->b:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lfqx;

    .line 53
    .line 54
    check-cast v2, Lfqz;

    .line 55
    .line 56
    invoke-virtual {p0, p1, v2, v0, v1}, Lfqx;->g(Landroid/view/View;Lfqz;Lrbh;Z)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_1
    iget-boolean p1, p0, Lnla;->a:Z

    .line 61
    .line 62
    iget-object v0, p0, Lnla;->b:Ljava/lang/Object;

    .line 63
    .line 64
    if-nez p1, :cond_2

    .line 65
    .line 66
    iget-object p1, p0, Lnla;->d:Ljava/lang/Object;

    .line 67
    .line 68
    iget-object p0, p0, Lnla;->c:Ljava/lang/Object;

    .line 69
    .line 70
    move-object v2, v0

    .line 71
    check-cast v2, Lnlb;

    .line 72
    .line 73
    iget-object v2, v2, Lnlb;->v:Lqhw;

    .line 74
    .line 75
    sget-object v3, Lnns;->h:Lnns;

    .line 76
    .line 77
    new-array v1, v1, [Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {v2, v3, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    sget-object v1, Lpib;->f:Lpib;

    .line 83
    .line 84
    invoke-interface {p0, p1, v1}, Lphq;->l(Lpho;Lpib;)V

    .line 85
    .line 86
    .line 87
    :cond_2
    check-cast v0, Lnlb;

    .line 88
    .line 89
    iget-object p0, v0, Lnlb;->s:Ljava/lang/Runnable;

    .line 90
    .line 91
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 92
    .line 93
    .line 94
    :goto_0
    return-void
.end method
