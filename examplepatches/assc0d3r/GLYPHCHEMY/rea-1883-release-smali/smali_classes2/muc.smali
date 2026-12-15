.class public final Lmuc;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/view/View;

.field public final b:Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;

.field public final c:Lmvd;

.field public final d:Z

.field public final e:I

.field public final f:I

.field public g:Lbwe;


# direct methods
.method public constructor <init>(Lmvd;Landroid/view/View;Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmuc;->c:Lmvd;

    .line 5
    .line 6
    iput-object p2, p0, Lmuc;->a:Landroid/view/View;

    .line 7
    .line 8
    iput-object p3, p0, Lmuc;->b:Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;

    .line 9
    .line 10
    iput-boolean p4, p0, Lmuc;->d:Z

    .line 11
    .line 12
    invoke-virtual {p3}, Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    instance-of p2, p1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 17
    .line 18
    if-eqz p2, :cond_0

    .line 19
    .line 20
    check-cast p1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 21
    .line 22
    invoke-virtual {p1}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginStart()I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    iput p2, p0, Lmuc;->e:I

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginEnd()I

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/4 p1, 0x0

    .line 34
    iput p1, p0, Lmuc;->e:I

    .line 35
    .line 36
    :goto_0
    iput p1, p0, Lmuc;->f:I

    .line 37
    .line 38
    return-void
.end method


# virtual methods
.method public final a(F)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmuc;->b:Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ltob;->r(F)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    instance-of v2, v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 11
    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 15
    .line 16
    iget v2, p0, Lmuc;->e:I

    .line 17
    .line 18
    int-to-float v2, v2

    .line 19
    mul-float/2addr v2, p1

    .line 20
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    invoke-virtual {v1, v2}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginStart(I)V

    .line 25
    .line 26
    .line 27
    iget p0, p0, Lmuc;->f:I

    .line 28
    .line 29
    int-to-float p0, p0

    .line 30
    mul-float/2addr p0, p1

    .line 31
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    invoke-virtual {v1, p0}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginEnd(I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;->requestLayout()V

    .line 43
    .line 44
    .line 45
    :goto_0
    return-void
.end method

.method final b(Lmvd;Landroid/view/View;)Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmuc;->d:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lmuc;->c:Lmvd;

    .line 6
    .line 7
    invoke-virtual {v0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lmuc;->a:Landroid/view/View;

    .line 14
    .line 15
    invoke-virtual {p0, p2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method
