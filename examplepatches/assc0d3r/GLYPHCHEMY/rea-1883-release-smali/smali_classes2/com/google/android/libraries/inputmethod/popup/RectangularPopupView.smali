.class public Lcom/google/android/libraries/inputmethod/popup/RectangularPopupView;
.super Lqvz;
.source "PG"


# instance fields
.field private final c:Lqwj;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    .line 18
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/libraries/inputmethod/popup/RectangularPopupView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2, p3}, Lqvz;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 2
    .line 3
    .line 4
    new-instance p3, Lqwj;

    .line 5
    .line 6
    new-instance v0, Lqwn;

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    invoke-direct {v0, v1}, Lqwn;-><init>(I)V

    .line 10
    .line 11
    .line 12
    invoke-direct {p3, p1, p2, v0}, Lqwj;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;Lqwi;)V

    .line 13
    .line 14
    .line 15
    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/popup/RectangularPopupView;->c:Lqwj;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(FFZ)Lqey;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/popup/RectangularPopupView;->c:Lqwj;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lqwj;->k(FF)Lqey;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[IZ)Lqey;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqvz;->e()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p5}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d()Z

    .line 5
    .line 6
    .line 7
    move-result p7

    .line 8
    if-nez p7, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    move-object p7, p6

    .line 13
    move-object p6, p5

    .line 14
    move p5, p4

    .line 15
    move p4, p3

    .line 16
    move-object p3, p2

    .line 17
    move-object p2, p1

    .line 18
    move-object p1, p0

    .line 19
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/popup/RectangularPopupView;->c:Lqwj;

    .line 20
    .line 21
    invoke-virtual/range {p0 .. p7}, Lqwj;->c(Landroid/widget/LinearLayout;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[I)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Lqwj;->a()Lqey;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    return-object p0
.end method

.method public final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/popup/RectangularPopupView;->c:Lqwj;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqwj;->d()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Landroid/view/View$OnClickListener;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/popup/RectangularPopupView;->c:Lqwj;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lqwj;->g(Landroid/view/View$OnClickListener;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/popup/RectangularPopupView;->c:Lqwj;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqwj;->j()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
