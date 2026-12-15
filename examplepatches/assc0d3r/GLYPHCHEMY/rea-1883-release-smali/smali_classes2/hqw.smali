.class public final synthetic Lhqw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field public final synthetic a:Lhqx;

.field public final synthetic b:Z

.field public final synthetic c:Landroid/content/res/ColorStateList;

.field public final synthetic d:Lowa;


# direct methods
.method public synthetic constructor <init>(Lhqx;ZLandroid/content/res/ColorStateList;Lowa;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhqw;->a:Lhqx;

    .line 5
    .line 6
    iput-boolean p2, p0, Lhqw;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lhqw;->c:Landroid/content/res/ColorStateList;

    .line 9
    .line 10
    iput-object p4, p0, Lhqw;->d:Lowa;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 5

    .line 1
    iget-object v0, p0, Lhqw;->a:Lhqx;

    .line 2
    .line 3
    iget-boolean v1, p0, Lhqw;->b:Z

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Lhqw;->c:Landroid/content/res/ColorStateList;

    .line 9
    .line 10
    iget-object v3, v0, Lhqx;->c:Landroid/view/View;

    .line 11
    .line 12
    invoke-virtual {v3, v1}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v3, v2}, Landroid/view/View;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v3}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Landroid/view/View;

    .line 23
    .line 24
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object v1, v0, Lhqx;->c:Landroid/view/View;

    .line 29
    .line 30
    const v3, 0x7f0b2a21

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, v3}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    instance-of v4, v3, Landroid/graphics/drawable/Drawable;

    .line 38
    .line 39
    if-eqz v4, :cond_1

    .line 40
    .line 41
    check-cast v3, Landroid/graphics/drawable/Drawable;

    .line 42
    .line 43
    invoke-virtual {v1, v3}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 44
    .line 45
    .line 46
    :cond_1
    :goto_0
    iget-object p0, p0, Lhqw;->d:Lowa;

    .line 47
    .line 48
    invoke-virtual {p0}, Lowa;->b()V

    .line 49
    .line 50
    .line 51
    iget-object p0, v0, Lhqx;->f:Landroid/view/View$OnAttachStateChangeListener;

    .line 52
    .line 53
    if-eqz p0, :cond_2

    .line 54
    .line 55
    iget-object v1, v0, Lhqx;->c:Landroid/view/View;

    .line 56
    .line 57
    invoke-virtual {v1, p0}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 58
    .line 59
    .line 60
    iput-object v2, v0, Lhqx;->f:Landroid/view/View$OnAttachStateChangeListener;

    .line 61
    .line 62
    :cond_2
    const/4 p0, 0x0

    .line 63
    iput-boolean p0, v0, Lhqx;->d:Z

    .line 64
    .line 65
    sget-object p0, Lactx;->a:Lactx;

    .line 66
    .line 67
    return-object p0
.end method
