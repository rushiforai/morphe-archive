.class public final synthetic Lprs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnHoverListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lprs;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lprs;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onHover(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 4

    .line 1
    iget v0, p0, Lprs;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lprs;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lhxp;

    .line 8
    .line 9
    iget-object p0, p0, Lhxp;->f:Lhxn;

    .line 10
    .line 11
    invoke-virtual {p0, p2}, Lbsa;->v(Landroid/view/MotionEvent;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_1

    .line 16
    :cond_0
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    const/16 v1, 0xa

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    const/4 v3, 0x0

    .line 24
    if-eq v0, v1, :cond_1

    .line 25
    .line 26
    invoke-static {p1, p2, v3}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Landroid/view/MotionEvent;I)Landroid/view/PointerIcon;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    if-eqz p1, :cond_1

    .line 31
    .line 32
    move v3, v2

    .line 33
    :cond_1
    iget-object p0, p0, Lprs;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Lpry;

    .line 36
    .line 37
    iget-boolean p1, p0, Lpry;->k:Z

    .line 38
    .line 39
    if-eq v3, p1, :cond_3

    .line 40
    .line 41
    iget-object p1, p0, Lpry;->H:Landroid/view/View;

    .line 42
    .line 43
    if-eqz p1, :cond_3

    .line 44
    .line 45
    iget-object p1, p0, Lpry;->d:Ljava/lang/Runnable;

    .line 46
    .line 47
    if-eqz p1, :cond_3

    .line 48
    .line 49
    invoke-virtual {p0}, Lpry;->p()V

    .line 50
    .line 51
    .line 52
    iget-object p2, p0, Lpry;->H:Landroid/view/View;

    .line 53
    .line 54
    if-eqz v3, :cond_2

    .line 55
    .line 56
    iget-object p1, p0, Lpry;->l:Ljava/lang/Runnable;

    .line 57
    .line 58
    const-wide/16 v0, 0x64

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    invoke-virtual {p0}, Lpry;->a()I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    int-to-long v0, v0

    .line 66
    :goto_0
    invoke-virtual {p2, p1, v0, v1}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 67
    .line 68
    .line 69
    :cond_3
    iput-boolean v3, p0, Lpry;->k:Z

    .line 70
    .line 71
    move p0, v2

    .line 72
    :goto_1
    return p0
.end method
