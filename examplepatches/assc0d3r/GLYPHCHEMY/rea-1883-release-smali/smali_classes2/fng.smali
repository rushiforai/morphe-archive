.class public final synthetic Lfng;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyv;


# instance fields
.field public final synthetic a:Landroid/view/View;

.field public final synthetic b:I


# direct methods
.method public synthetic constructor <init>(Landroid/view/View;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfng;->a:Landroid/view/View;

    .line 5
    .line 6
    iput p2, p0, Lfng;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)Loyu;
    .locals 5

    .line 1
    sget-object v0, Lfni;->j:Lxhg;

    .line 2
    .line 3
    new-instance v0, Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 9
    .line 10
    .line 11
    sget-object v1, Lboz;->a:[I

    .line 12
    .line 13
    iget-object v1, p0, Lfng;->a:Landroid/view/View;

    .line 14
    .line 15
    invoke-static {v1}, Lboq;->a(Landroid/view/View;)Lbqj;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    iget v3, v0, Landroid/graphics/Rect;->bottom:I

    .line 22
    .line 23
    const/16 v4, 0x207

    .line 24
    .line 25
    invoke-virtual {v2, v4}, Lbqj;->f(I)Lbkz;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    iget v2, v2, Lbkz;->e:I

    .line 30
    .line 31
    sub-int/2addr v3, v2

    .line 32
    iput v3, v0, Landroid/graphics/Rect;->bottom:I

    .line 33
    .line 34
    :cond_0
    iget p0, p0, Lfng;->b:I

    .line 35
    .line 36
    instance-of v2, p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 37
    .line 38
    const/4 v3, 0x1

    .line 39
    if-eqz v2, :cond_1

    .line 40
    .line 41
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 42
    .line 43
    invoke-virtual {p1, v1, v0, v3, p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->e(Landroid/view/View;Landroid/graphics/Rect;ZI)V

    .line 44
    .line 45
    .line 46
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a:Z

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    move p1, v3

    .line 50
    :goto_0
    if-eq v3, p1, :cond_2

    .line 51
    .line 52
    const/16 v0, 0x10

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_2
    const/16 v0, 0x50

    .line 56
    .line 57
    :goto_1
    if-nez p1, :cond_3

    .line 58
    .line 59
    neg-int p0, p0

    .line 60
    :cond_3
    const p1, 0x8a03

    .line 61
    .line 62
    .line 63
    or-int/2addr v0, p1

    .line 64
    new-instance p1, Loyu;

    .line 65
    .line 66
    const/4 v1, 0x0

    .line 67
    const/4 v2, 0x0

    .line 68
    invoke-direct {p1, v0, v1, p0, v2}, Loyu;-><init>(IIILqxe;)V

    .line 69
    .line 70
    .line 71
    return-object p1
.end method
