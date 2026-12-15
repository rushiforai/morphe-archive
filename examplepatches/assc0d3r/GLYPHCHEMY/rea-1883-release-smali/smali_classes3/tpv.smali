.class final Ltpv;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Landroid/view/View;

.field final synthetic b:Ltpw;


# direct methods
.method public constructor <init>(Ltpw;Landroid/view/View;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ltpv;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltpv;->b:Ltpw;

    .line 7
    .line 8
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 1

    .line 1
    iget-object p1, p0, Ltpv;->b:Ltpw;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    iput-object v0, p1, Ltpw;->d:Landroid/animation/Animator;

    .line 5
    .line 6
    iget-object p0, p0, Ltpv;->a:Landroid/view/View;

    .line 7
    .line 8
    invoke-virtual {p1, p0}, Ltpw;->e(Landroid/view/View;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
