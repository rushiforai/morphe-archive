.class public final synthetic Lpyf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnKeyListener;


# virtual methods
.method public final onKey(Landroid/view/View;ILandroid/view/KeyEvent;)Z
    .locals 0

    .line 1
    sget p0, Lpyi;->a:I

    .line 2
    .line 3
    invoke-virtual {p3}, Landroid/view/KeyEvent;->getAction()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/4 p1, 0x0

    .line 8
    if-nez p0, :cond_1

    .line 9
    .line 10
    invoke-virtual {p3}, Landroid/view/KeyEvent;->getRepeatCount()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-lez p0, :cond_1

    .line 15
    .line 16
    const/16 p0, 0x3d

    .line 17
    .line 18
    const/4 p3, 0x1

    .line 19
    if-eq p2, p0, :cond_0

    .line 20
    .line 21
    const/16 p0, 0x14

    .line 22
    .line 23
    if-eq p2, p0, :cond_0

    .line 24
    .line 25
    const/16 p0, 0x13

    .line 26
    .line 27
    if-ne p2, p0, :cond_1

    .line 28
    .line 29
    :cond_0
    move p1, p3

    .line 30
    :cond_1
    return p1
.end method
