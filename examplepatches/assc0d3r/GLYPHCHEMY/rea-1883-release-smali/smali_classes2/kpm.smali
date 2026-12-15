.class public final Lkpm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkpl;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Lkpk;

.field public c:Ljava/lang/Runnable;

.field public d:Landroid/view/View;

.field private final e:Landroid/content/Context;

.field private final f:Lnoy;

.field private final g:Landroid/view/View;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ui/viewcontainer/WidgetPopupMenuViewContainer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkpm;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqxf;Landroid/view/View;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkpm;->e:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p3, p0, Lkpm;->g:Landroid/view/View;

    .line 7
    .line 8
    new-instance v0, Lnoy;

    .line 9
    .line 10
    new-instance v3, Lkpi;

    .line 11
    .line 12
    const/4 p1, 0x2

    .line 13
    invoke-direct {v3, p0, p1}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    const/4 v5, 0x0

    .line 18
    const/4 v2, 0x0

    .line 19
    move-object v1, p2

    .line 20
    invoke-direct/range {v0 .. v5}, Lnoy;-><init>(Lqxf;ZLjava/lang/Runnable;Landroid/animation/Animator;Landroid/animation/Animator;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lkpm;->f:Lnoy;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final h()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkpm;->f:Lnoy;

    .line 2
    .line 3
    invoke-virtual {p0}, Lnoy;->b()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkpm;->f:Lnoy;

    .line 2
    .line 3
    invoke-virtual {p0}, Lnoy;->e()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final j(Lkpk;Ljava/lang/Runnable;)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lkpm;->b:Lkpk;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, p1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lkpm;->i()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_3

    .line 11
    .line 12
    :cond_0
    invoke-virtual {p0}, Lkpm;->h()V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lkpm;->b:Lkpk;

    .line 16
    .line 17
    iput-object p2, p0, Lkpm;->c:Ljava/lang/Runnable;

    .line 18
    .line 19
    invoke-interface {p1}, Lkpk;->a()I

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    iget-object v0, p0, Lkpm;->e:Landroid/content/Context;

    .line 24
    .line 25
    iget-object v2, p0, Lkpm;->f:Lnoy;

    .line 26
    .line 27
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-virtual {v2}, Lnoy;->a()Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    const/4 v5, 0x0

    .line 36
    invoke-virtual {v3, p2, v4, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    iput-object p2, p0, Lkpm;->d:Landroid/view/View;

    .line 41
    .line 42
    invoke-interface {p1, p0, p2, v0}, Lkpk;->c(Lkpl;Landroid/view/View;Landroid/content/Context;)V

    .line 43
    .line 44
    .line 45
    iget-object v0, p0, Lkpm;->b:Lkpk;

    .line 46
    .line 47
    if-ne v0, p1, :cond_1

    .line 48
    .line 49
    iget-object v0, p0, Lkpm;->g:Landroid/view/View;

    .line 50
    .line 51
    invoke-virtual {v2, v0, p2, v5, v1}, Lnoy;->d(Landroid/view/View;Landroid/view/View;ZZ)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0}, Lkpm;->i()Z

    .line 55
    .line 56
    .line 57
    move-result p2

    .line 58
    if-nez p2, :cond_2

    .line 59
    .line 60
    const/4 p1, 0x0

    .line 61
    iput-object p1, p0, Lkpm;->b:Lkpk;

    .line 62
    .line 63
    iput-object p1, p0, Lkpm;->d:Landroid/view/View;

    .line 64
    .line 65
    :cond_1
    move v1, v5

    .line 66
    goto :goto_0

    .line 67
    :cond_2
    invoke-interface {p1}, Lkpk;->e()V

    .line 68
    .line 69
    .line 70
    :cond_3
    :goto_0
    return v1
.end method
