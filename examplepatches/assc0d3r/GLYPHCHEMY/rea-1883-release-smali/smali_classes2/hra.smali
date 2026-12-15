.class public final synthetic Lhra;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnGenericMotionListener;


# instance fields
.field public final synthetic a:Lhrf;


# direct methods
.method public synthetic constructor <init>(Lhrf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhra;->a:Lhrf;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onGenericMotion(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 3

    .line 1
    sget p1, Lhre;->G:I

    .line 2
    .line 3
    iget-object p0, p0, Lhra;->a:Lhrf;

    .line 4
    .line 5
    invoke-virtual {p0}, Lhrf;->gJ()I

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    const/4 v0, 0x1

    .line 10
    if-le p1, v0, :cond_1

    .line 11
    .line 12
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    const/16 v1, 0x8

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    if-ne p1, v1, :cond_0

    .line 20
    .line 21
    const/16 p1, 0x9

    .line 22
    .line 23
    invoke-virtual {p2, p1}, Landroid/view/MotionEvent;->getAxisValue(I)F

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    const/4 p2, 0x0

    .line 28
    cmpl-float p2, p1, p2

    .line 29
    .line 30
    if-eqz p2, :cond_1

    .line 31
    .line 32
    iget-object p2, p0, Lhrf;->d:Landroid/content/Context;

    .line 33
    .line 34
    invoke-static {p2}, Landroid/view/ViewConfiguration;->get(Landroid/content/Context;)Landroid/view/ViewConfiguration;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    invoke-static {p2}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/ViewConfiguration;)F

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    iget-object p0, p0, Lhrf;->o:Landroid/support/v7/widget/RecyclerView;

    .line 43
    .line 44
    neg-float p1, p1

    .line 45
    mul-float/2addr p1, p2

    .line 46
    float-to-int p1, p1

    .line 47
    invoke-virtual {p0, v2, p1}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object p0, p0, Lhrf;->o:Landroid/support/v7/widget/RecyclerView;

    .line 52
    .line 53
    invoke-virtual {p0, p2}, Landroid/support/v7/widget/RecyclerView;->onGenericMotionEvent(Landroid/view/MotionEvent;)Z

    .line 54
    .line 55
    .line 56
    move v0, v2

    .line 57
    :cond_1
    :goto_0
    return v0
.end method
