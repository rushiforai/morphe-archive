.class public final Lhts;
.super Lku;
.source "PG"


# instance fields
.field public final s:Lcom/google/android/material/button/MaterialButton;

.field public final t:Lhqx;


# direct methods
.method public constructor <init>(Landroid/view/View;)V
    .locals 3

    .line 1
    invoke-direct {p0, p1}, Lku;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    move-object v0, p1

    .line 5
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 6
    .line 7
    iput-object v0, p0, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 8
    .line 9
    invoke-virtual {v0}, Lcom/google/android/material/button/MaterialButton;->getEllipsize()Landroid/text/TextUtils$TruncateAt;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    sget-object v2, Landroid/text/TextUtils$TruncateAt;->MARQUEE:Landroid/text/TextUtils$TruncateAt;

    .line 14
    .line 15
    if-ne v1, v2, :cond_0

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    invoke-virtual {v0, v1}, Lcom/google/android/material/button/MaterialButton;->setHorizontallyScrolling(Z)V

    .line 19
    .line 20
    .line 21
    :cond_0
    new-instance v0, Lhqx;

    .line 22
    .line 23
    invoke-direct {v0, p1}, Lhqx;-><init>(Landroid/view/View;)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lhts;->t:Lhqx;

    .line 27
    .line 28
    return-void
.end method
