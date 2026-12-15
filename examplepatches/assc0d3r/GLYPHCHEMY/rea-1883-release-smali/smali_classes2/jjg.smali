.class public final Ljjg;
.super Lrek;
.source "PG"


# instance fields
.field private final s:Landroid/widget/TextView;


# direct methods
.method public constructor <init>(Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    check-cast p1, Landroid/widget/TextView;

    .line 5
    .line 6
    iput-object p1, p0, Ljjg;->s:Landroid/widget/TextView;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 2

    .line 1
    check-cast p1, Ljiz;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_2

    .line 7
    .line 8
    instance-of p2, p1, Ljiv;

    .line 9
    .line 10
    if-eqz p2, :cond_0

    .line 11
    .line 12
    check-cast p1, Ljiv;

    .line 13
    .line 14
    iget-object p0, p0, Ljjg;->s:Landroid/widget/TextView;

    .line 15
    .line 16
    iget-object p1, p1, Ljiv;->a:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    instance-of p2, p1, Ljix;

    .line 23
    .line 24
    if-eqz p2, :cond_1

    .line 25
    .line 26
    check-cast p1, Ljix;

    .line 27
    .line 28
    iget-object p0, p0, Ljjg;->s:Landroid/widget/TextView;

    .line 29
    .line 30
    iget-object p1, p1, Ljix;->a:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    instance-of p0, p1, Ljiw;

    .line 37
    .line 38
    if-eqz p0, :cond_2

    .line 39
    .line 40
    check-cast p1, Ljiw;

    .line 41
    .line 42
    sget-object p0, Ljji;->a:Lxhg;

    .line 43
    .line 44
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lxhd;

    .line 49
    .line 50
    const/16 p1, 0xa6

    .line 51
    .line 52
    const-string p2, "EmoticonViewBinderFactory.java"

    .line 53
    .line 54
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonViewBinderFactory$CategoryTextItemViewHolder"

    .line 55
    .line 56
    const-string v1, "bind"

    .line 57
    .line 58
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Lxhd;

    .line 63
    .line 64
    const-string p1, "EmoticonItem should not be handled by CategoryTextItemViewHolder"

    .line 65
    .line 66
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    :goto_0
    return-void

    .line 70
    :cond_2
    new-instance p0, Ljava/lang/RuntimeException;

    .line 71
    .line 72
    const/4 p1, 0x0

    .line 73
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 74
    .line 75
    .line 76
    throw p0
.end method

.method public final I()V
    .locals 1

    .line 1
    iget-object p0, p0, Ljjg;->s:Landroid/widget/TextView;

    .line 2
    .line 3
    const-string v0, ""

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
