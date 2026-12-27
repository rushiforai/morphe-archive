.class final Le/e/a/DialogEntrance264;
.super Ljava/lang/Object;

# interfaces
.implements Landroid/view/ViewTreeObserver$OnPreDrawListener;
.implements Landroid/view/View$OnAttachStateChangeListener;


# static fields
.field static final PENDING:I = 0x7e026404


# instance fields
.field private final content:Landroid/view/View;

.field private final d:Landroid/app/Dialog;

.field private ended:Z

.field private final glass:Z

.field private observer:Landroid/view/ViewTreeObserver;


# direct methods
.method private constructor <init>(Landroid/app/Dialog;Landroid/view/View;Z)V
    .registers 4

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Le/e/a/DialogEntrance264;->d:Landroid/app/Dialog;

    iput-object p2, p0, Le/e/a/DialogEntrance264;->content:Landroid/view/View;

    iput-boolean p3, p0, Le/e/a/DialogEntrance264;->glass:Z

    return-void
.end method

.method private clear()Z
    .registers 6

    iget-boolean v0, p0, Le/e/a/DialogEntrance264;->ended:Z

    const/4 v1, 0x0

    if-eqz v0, :cond_6

    return v1

    :cond_6
    const/4 v0, 0x1

    iput-boolean v0, p0, Le/e/a/DialogEntrance264;->ended:Z

    iget-object v2, p0, Le/e/a/DialogEntrance264;->content:Landroid/view/View;

    invoke-virtual {v2}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    move-result-object v2

    iget-object v3, p0, Le/e/a/DialogEntrance264;->observer:Landroid/view/ViewTreeObserver;

    if-eqz v3, :cond_1e

    invoke-virtual {v3}, Landroid/view/ViewTreeObserver;->isAlive()Z

    move-result v3

    if-eqz v3, :cond_1e

    iget-object v3, p0, Le/e/a/DialogEntrance264;->observer:Landroid/view/ViewTreeObserver;

    invoke-virtual {v3, p0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    :cond_1e
    iget-object v3, p0, Le/e/a/DialogEntrance264;->observer:Landroid/view/ViewTreeObserver;

    if-eq v3, v2, :cond_2b

    invoke-virtual {v2}, Landroid/view/ViewTreeObserver;->isAlive()Z

    move-result v3

    if-eqz v3, :cond_2b

    invoke-virtual {v2, p0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    :cond_2b
    const/4 v2, 0x0

    iput-object v2, p0, Le/e/a/DialogEntrance264;->observer:Landroid/view/ViewTreeObserver;

    iget-object v3, p0, Le/e/a/DialogEntrance264;->content:Landroid/view/View;

    invoke-virtual {v3, p0}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    iget-object v3, p0, Le/e/a/DialogEntrance264;->content:Landroid/view/View;

    const v4, 0x7e026404

    invoke-virtual {v3, v4}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v3

    if-eq v3, p0, :cond_3f

    return v1

    :cond_3f
    iget-object v1, p0, Le/e/a/DialogEntrance264;->content:Landroid/view/View;

    invoke-virtual {v1, v4, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    return v0
.end method

.method private static show(Landroid/app/Dialog;Landroid/view/View;Z)V
    .registers 6

    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {p0}, Landroid/app/Dialog;->isShowing()Z

    move-result v1

    if-eqz v1, :cond_37

    if-eqz v0, :cond_37

    invoke-virtual {v0}, Landroid/view/Window;->peekDecorView()Landroid/view/View;

    move-result-object v1

    invoke-virtual {p1}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object v2

    if-ne v1, v2, :cond_37

    const v1, 0x1020002

    invoke-virtual {v0, v1}, Landroid/view/Window;->findViewById(I)Landroid/view/View;

    move-result-object v1

    if-ne v1, p1, :cond_37

    invoke-static {p1}, Le/e/a/ExpressiveMotion264;->enabled(Landroid/view/View;)Z

    move-result p1

    if-eqz p1, :cond_37

    if-eqz p2, :cond_2f

    invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object p1

    iget p1, p1, Landroid/view/WindowManager$LayoutParams;->windowAnimations:I

    if-nez p1, :cond_37

    :cond_2f
    invoke-static {p0}, Le/e/a/FlatUi191;->dialog233(Landroid/app/Dialog;)V

    if-nez p2, :cond_37

    invoke-static {p0}, Le/e/a/FlatUi191;->dialogExit240(Landroid/app/Dialog;)V

    :cond_37
    return-void
.end method

.method static start(Landroid/app/Dialog;Z)V
    .registers 5

    instance-of v0, p0, Landroid/app/AlertDialog;

    if-eqz v0, :cond_67

    invoke-virtual {p0}, Landroid/app/Dialog;->isShowing()Z

    move-result v0

    if-eqz v0, :cond_67

    invoke-static {}, Le/e/a/ExpressiveMotion264;->systemEnabled()Z

    move-result v0

    if-eqz v0, :cond_67

    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    move-result-object v0

    if-eqz v0, :cond_67

    invoke-virtual {v0}, Landroid/view/Window;->peekDecorView()Landroid/view/View;

    move-result-object v1

    if-eqz v1, :cond_67

    if-eqz p1, :cond_26

    invoke-virtual {v0}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    move-result-object v1

    iget v1, v1, Landroid/view/WindowManager$LayoutParams;->windowAnimations:I

    if-nez v1, :cond_67

    :cond_26
    const v1, 0x1020002

    invoke-virtual {v0, v1}, Landroid/view/Window;->findViewById(I)Landroid/view/View;

    move-result-object v0

    if-eqz v0, :cond_67

    const v1, 0x7e023332

    invoke-virtual {v0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v1

    if-nez v1, :cond_67

    const v1, 0x7e026404

    invoke-virtual {v0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    move-result-object v2

    if-nez v2, :cond_67

    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v2

    if-eqz v2, :cond_4b

    invoke-static {p0, v0, p1}, Le/e/a/DialogEntrance264;->show(Landroid/app/Dialog;Landroid/view/View;Z)V

    return-void

    :cond_4b
    new-instance v2, Le/e/a/DialogEntrance264;

    invoke-direct {v2, p0, v0, p1}, Le/e/a/DialogEntrance264;-><init>(Landroid/app/Dialog;Landroid/view/View;Z)V

    invoke-virtual {v0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    move-result-object p0

    iput-object p0, v2, Le/e/a/DialogEntrance264;->observer:Landroid/view/ViewTreeObserver;

    invoke-virtual {p0}, Landroid/view/ViewTreeObserver;->isAlive()Z

    move-result p0

    if-eqz p0, :cond_67

    invoke-virtual {v0, v1, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    invoke-virtual {v0, v2}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    iget-object p0, v2, Le/e/a/DialogEntrance264;->observer:Landroid/view/ViewTreeObserver;

    invoke-virtual {p0, v2}, Landroid/view/ViewTreeObserver;->addOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    :cond_67
    return-void
.end method


# virtual methods
.method public onPreDraw()Z
    .registers 4

    invoke-direct {p0}, Le/e/a/DialogEntrance264;->clear()Z

    move-result v0

    if-eqz v0, :cond_f

    iget-object v0, p0, Le/e/a/DialogEntrance264;->d:Landroid/app/Dialog;

    iget-object v1, p0, Le/e/a/DialogEntrance264;->content:Landroid/view/View;

    iget-boolean v2, p0, Le/e/a/DialogEntrance264;->glass:Z

    invoke-static {v0, v1, v2}, Le/e/a/DialogEntrance264;->show(Landroid/app/Dialog;Landroid/view/View;Z)V

    :cond_f
    const/4 v0, 0x1

    return v0
.end method

.method public onViewAttachedToWindow(Landroid/view/View;)V
    .registers 2

    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .registers 2

    invoke-direct {p0}, Le/e/a/DialogEntrance264;->clear()Z

    return-void
.end method
