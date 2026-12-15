.class public final synthetic Lprj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvx;


# instance fields
.field public final synthetic a:Lprn;

.field public final synthetic b:I

.field public final synthetic c:I

.field public final synthetic d:I

.field public final synthetic e:I


# direct methods
.method public synthetic constructor <init>(Lprn;IIII)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lprj;->a:Lprn;

    .line 5
    .line 6
    iput p2, p0, Lprj;->b:I

    .line 7
    .line 8
    iput p3, p0, Lprj;->c:I

    .line 9
    .line 10
    iput p4, p0, Lprj;->d:I

    .line 11
    .line 12
    iput p5, p0, Lprj;->e:I

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final b(Lbvz;F)V
    .locals 4

    .line 1
    iget-object p1, p0, Lprj;->a:Lprn;

    .line 2
    .line 3
    iget-object p1, p1, Lprn;->e:Landroid/view/View;

    .line 4
    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    iget v0, p0, Lprj;->c:I

    .line 8
    .line 9
    iget v1, p0, Lprj;->b:I

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    sget v3, Lbky;->a:I

    .line 16
    .line 17
    invoke-static {v1, v0, p2}, Lrfl;->R(IIF)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    iget v1, p0, Lprj;->e:I

    .line 24
    .line 25
    iget p0, p0, Lprj;->d:I

    .line 26
    .line 27
    const/high16 v3, 0x3f800000    # 1.0f

    .line 28
    .line 29
    sub-float/2addr v3, p2

    .line 30
    int-to-float v1, v1

    .line 31
    mul-float/2addr v1, p2

    .line 32
    int-to-float p0, p0

    .line 33
    mul-float/2addr p0, v3

    .line 34
    add-float/2addr p0, v1

    .line 35
    float-to-int p0, p0

    .line 36
    iput p0, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 37
    .line 38
    invoke-virtual {p1, v2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    invoke-static {v0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {p1, p0}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 46
    .line 47
    .line 48
    :cond_1
    return-void
.end method
