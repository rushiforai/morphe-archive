.class public final Lmxz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lmxz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmxz;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lmyf;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmxz;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmxz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onLayoutChange(Landroid/view/View;IIIIIIII)V
    .locals 3

    .line 1
    iget v0, p0, Lmxz;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_6

    .line 6
    .line 7
    if-eq v0, v1, :cond_1

    .line 8
    .line 9
    if-eqz p1, :cond_b

    .line 10
    .line 11
    iget-object p0, p0, Lmxz;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lqxa;

    .line 14
    .line 15
    iget-object p6, p0, Lqxa;->c:Lbar;

    .line 16
    .line 17
    invoke-virtual {p6, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p6

    .line 21
    check-cast p6, Lqwy;

    .line 22
    .line 23
    if-eqz p6, :cond_b

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lqxa;->A(Landroid/view/View;)Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_b

    .line 30
    .line 31
    sub-int/2addr p4, p2

    .line 32
    if-nez p4, :cond_0

    .line 33
    .line 34
    sub-int/2addr p5, p3

    .line 35
    if-eqz p5, :cond_b

    .line 36
    .line 37
    :cond_0
    invoke-virtual {p0, p6, v1, v2}, Lqxa;->J(Lqwy;ZZ)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    sub-int/2addr p8, p6

    .line 42
    if-eqz p8, :cond_2

    .line 43
    .line 44
    sub-int/2addr p4, p2

    .line 45
    if-ne p8, p4, :cond_3

    .line 46
    .line 47
    :cond_2
    move v1, v2

    .line 48
    :cond_3
    sub-int/2addr p9, p7

    .line 49
    if-eqz p9, :cond_4

    .line 50
    .line 51
    sub-int/2addr p5, p3

    .line 52
    if-ne p9, p5, :cond_5

    .line 53
    .line 54
    :cond_4
    if-eqz v1, :cond_b

    .line 55
    .line 56
    :cond_5
    iget-object p0, p0, Lmxz;->a:Ljava/lang/Object;

    .line 57
    .line 58
    new-instance p2, Lkfa;

    .line 59
    .line 60
    const/16 p3, 0x14

    .line 61
    .line 62
    invoke-direct {p2, p0, p3}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1, p2}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_6
    iget-object p0, p0, Lmxz;->a:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Lmyf;

    .line 72
    .line 73
    iget-boolean v0, p0, Lmyf;->o:Z

    .line 74
    .line 75
    if-eqz v0, :cond_b

    .line 76
    .line 77
    sub-int/2addr p8, p6

    .line 78
    if-eqz p8, :cond_7

    .line 79
    .line 80
    sub-int/2addr p4, p2

    .line 81
    if-ne p8, p4, :cond_8

    .line 82
    .line 83
    :cond_7
    move v1, v2

    .line 84
    :cond_8
    sub-int/2addr p9, p7

    .line 85
    if-eqz p9, :cond_9

    .line 86
    .line 87
    sub-int/2addr p5, p3

    .line 88
    if-ne p9, p5, :cond_a

    .line 89
    .line 90
    :cond_9
    if-eqz v1, :cond_b

    .line 91
    .line 92
    :cond_a
    iget-object p0, p0, Lmyf;->t:Ljava/lang/Runnable;

    .line 93
    .line 94
    invoke-virtual {p1, p0}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 95
    .line 96
    .line 97
    :cond_b
    :goto_0
    return-void
.end method
