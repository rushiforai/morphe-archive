.class public final Ljuy;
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
    iput-object p1, p0, Ljuy;->s:Landroid/widget/TextView;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    check-cast p1, Ljtv;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_4

    .line 7
    .line 8
    instance-of p2, p1, Ljtp;

    .line 9
    .line 10
    if-eqz p2, :cond_0

    .line 11
    .line 12
    check-cast p1, Ljtp;

    .line 13
    .line 14
    iget-object p0, p0, Ljuy;->s:Landroid/widget/TextView;

    .line 15
    .line 16
    iget-object p1, p1, Ljtp;->a:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    instance-of p2, p1, Ljtq;

    .line 23
    .line 24
    if-eqz p2, :cond_1

    .line 25
    .line 26
    check-cast p1, Ljtq;

    .line 27
    .line 28
    iget-object p0, p0, Ljuy;->s:Landroid/widget/TextView;

    .line 29
    .line 30
    iget-object p1, p1, Ljtq;->a:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 33
    .line 34
    .line 35
    :goto_0
    return-void

    .line 36
    :cond_1
    instance-of p0, p1, Ljts;

    .line 37
    .line 38
    if-nez p0, :cond_3

    .line 39
    .line 40
    instance-of p0, p1, Ljtr;

    .line 41
    .line 42
    if-nez p0, :cond_2

    .line 43
    .line 44
    instance-of p0, p1, Ljtt;

    .line 45
    .line 46
    if-eqz p0, :cond_4

    .line 47
    .line 48
    check-cast p1, Ljtt;

    .line 49
    .line 50
    new-instance p0, Ljava/lang/AssertionError;

    .line 51
    .line 52
    const-string p1, "StickerSimplifiedItem StickerPacksManagementEntryPointItem should not be handled by CategoryTextItemViewHolder"

    .line 53
    .line 54
    invoke-direct {p0, p1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    throw p0

    .line 58
    :cond_2
    check-cast p1, Ljtr;

    .line 59
    .line 60
    new-instance p0, Ljava/lang/AssertionError;

    .line 61
    .line 62
    const-string p1, "StickerSimplifiedItem image item should not be handled by CategoryTextItemViewHolder"

    .line 63
    .line 64
    invoke-direct {p0, p1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    throw p0

    .line 68
    :cond_3
    check-cast p1, Ljts;

    .line 69
    .line 70
    new-instance p0, Ljava/lang/AssertionError;

    .line 71
    .line 72
    const-string p1, "StickerSimplifiedItem sticker item should not be handled by CategoryTextItemViewHolder"

    .line 73
    .line 74
    invoke-direct {p0, p1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    throw p0

    .line 78
    :cond_4
    new-instance p0, Ljava/lang/RuntimeException;

    .line 79
    .line 80
    const/4 p1, 0x0

    .line 81
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 82
    .line 83
    .line 84
    throw p0
.end method

.method public final I()V
    .locals 1

    .line 1
    iget-object p0, p0, Ljuy;->s:Landroid/widget/TextView;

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
