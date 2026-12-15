.class public final Looj;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Look;


# direct methods
.method public constructor <init>(Look;)V
    .locals 0

    .line 1
    iput-object p1, p0, Looj;->a:Look;

    .line 2
    .line 3
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 1

    .line 1
    const-string v0, "animation"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Looj;->a:Look;

    .line 7
    .line 8
    iget-object v0, p0, Look;->l:Landroid/animation/ValueAnimator;

    .line 9
    .line 10
    if-ne v0, p1, :cond_0

    .line 11
    .line 12
    invoke-static {p0}, Look;->g(Look;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method
