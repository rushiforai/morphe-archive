.class public final synthetic Ljkq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/widget/PopupWindow$OnDismissListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lfn;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljkq;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ljkq;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 9
    iput p2, p0, Ljkq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljkq;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onDismiss()V
    .locals 2

    .line 1
    iget v0, p0, Ljkq;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    iget-object p0, p0, Ljkq;->a:Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    if-eq v0, v1, :cond_0

    .line 18
    .line 19
    check-cast p0, Loiv;

    .line 20
    .line 21
    invoke-virtual {p0}, Loiv;->a()V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    check-cast p0, Lofz;

    .line 26
    .line 27
    iget-object p0, p0, Lofz;->a:Loge;

    .line 28
    .line 29
    invoke-virtual {p0}, Loge;->j()V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    iget-object p0, p0, Ljkq;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Lofs;

    .line 36
    .line 37
    invoke-virtual {p0}, Lofs;->a()V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_2
    iget-object p0, p0, Ljkq;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Ljvv;

    .line 44
    .line 45
    iget-object v0, p0, Ljvv;->e:Lngt;

    .line 46
    .line 47
    iget-object p0, p0, Ljvv;->b:Lkbf;

    .line 48
    .line 49
    invoke-interface {p0}, Lkbf;->E()Lpnq;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    invoke-interface {v1, v0}, Lpnq;->ea(Lngt;)V

    .line 54
    .line 55
    .line 56
    invoke-interface {p0}, Lkbf;->E()Lpnq;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-interface {p0}, Lpnq;->dB()Lmrd;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    const v0, 0x7f1401ae

    .line 65
    .line 66
    .line 67
    invoke-interface {p0, v0}, Lmrd;->f(I)V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_3
    iget-object p0, p0, Ljkq;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Lfn;

    .line 74
    .line 75
    invoke-virtual {p0}, Lfn;->c()V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_4
    iget-object p0, p0, Ljkq;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Ljkt;

    .line 82
    .line 83
    invoke-virtual {p0}, Ljkt;->H()V

    .line 84
    .line 85
    .line 86
    :goto_0
    return-void
.end method
