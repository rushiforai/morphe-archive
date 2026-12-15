.class final Lqwq;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Lqwr;


# direct methods
.method public constructor <init>(Lqwr;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqwq;->a:Lqwr;

    .line 5
    .line 6
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Landroid/animation/AnimatorListenerAdapter;->onAnimationEnd(Landroid/animation/Animator;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lqwq;->a:Lqwr;

    .line 5
    .line 6
    iget-object p1, p0, Lqwr;->g:Lqws;

    .line 7
    .line 8
    iget-object v0, p0, Lqwr;->a:Lqwa;

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Lqws;->m(Lqwa;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lqwr;->b:Lqwa;

    .line 14
    .line 15
    invoke-virtual {p1, v0}, Lqws;->m(Lqwa;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1}, Lqws;->n()V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0}, Lqwr;->a()V

    .line 22
    .line 23
    .line 24
    return-void
.end method
