.class final Lhtr;
.super Lkv;
.source "PG"


# instance fields
.field final synthetic d:Lhtt;

.field private final e:Z

.field private final f:Z


# direct methods
.method public constructor <init>(Lhtt;Lkw;ZZ)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhtr;->d:Lhtt;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lkv;-><init>(Lkw;)V

    .line 7
    .line 8
    .line 9
    iput-boolean p3, p0, Lhtr;->e:Z

    .line 10
    .line 11
    iput-boolean p4, p0, Lhtr;->f:Z

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final c(Landroid/view/View;Lbqr;)V
    .locals 6

    .line 1
    invoke-super {p0, p1, p2}, Lkv;->c(Landroid/view/View;Lbqr;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const v1, 0x7f140033

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {p2, v1}, Lbqr;->z(Ljava/lang/CharSequence;)V

    .line 16
    .line 17
    .line 18
    iget-boolean v1, p0, Lhtr;->e:Z

    .line 19
    .line 20
    invoke-virtual {p2, v1}, Lbqr;->B(Z)V

    .line 21
    .line 22
    .line 23
    iget-boolean v2, p0, Lhtr;->f:Z

    .line 24
    .line 25
    const/4 v3, 0x0

    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    iget-object v2, p0, Lhtr;->d:Lhtt;

    .line 29
    .line 30
    iget-object v4, v2, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    .line 31
    .line 32
    invoke-virtual {v4, p1}, Landroid/support/v7/widget/RecyclerView;->ih(Landroid/view/View;)I

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    invoke-virtual {v2, p1}, Lhtt;->V(I)Z

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    if-nez p1, :cond_0

    .line 41
    .line 42
    const/4 v3, 0x1

    .line 43
    :cond_0
    invoke-virtual {p2, v3}, Lbqr;->w(Z)V

    .line 44
    .line 45
    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    iget-object p0, p0, Lhtr;->d:Lhtt;

    .line 49
    .line 50
    iget-object p0, p0, Lhtt;->a:Lhtq;

    .line 51
    .line 52
    invoke-interface {p0}, Lhtq;->t()Z

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    if-eqz p0, :cond_1

    .line 57
    .line 58
    const p0, 0x7f141704

    .line 59
    .line 60
    .line 61
    invoke-virtual {v0, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    new-instance v0, Lbqq;

    .line 66
    .line 67
    const/4 v4, 0x0

    .line 68
    const/4 v5, 0x0

    .line 69
    const/4 v1, 0x0

    .line 70
    const v2, 0x7f0b00dd

    .line 71
    .line 72
    .line 73
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p2, v0}, Lbqr;->h(Lbqq;)V

    .line 77
    .line 78
    .line 79
    :cond_1
    return-void
.end method

.method public final i(Landroid/view/View;ILandroid/os/Bundle;)Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lhtr;->e:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const v0, 0x7f0b00dd

    .line 6
    .line 7
    .line 8
    if-ne p2, v0, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lhtr;->d:Lhtt;

    .line 11
    .line 12
    iget-object p0, p0, Lhtt;->a:Lhtq;

    .line 13
    .line 14
    invoke-interface {p0}, Lhtq;->c()V

    .line 15
    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-super {p0, p1, p2, p3}, Lkv;->i(Landroid/view/View;ILandroid/os/Bundle;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    :goto_0
    return p0
.end method
