.class final Lprw;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Lprx;


# direct methods
.method public constructor <init>(Lprx;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lprw;->a:Lprx;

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
    .locals 4

    .line 1
    iget-object p0, p0, Lprw;->a:Lprx;

    .line 2
    .line 3
    iget p1, p0, Lprx;->c:I

    .line 4
    .line 5
    iget-object v0, p0, Lprx;->e:Lpry;

    .line 6
    .line 7
    iget v1, v0, Lpry;->r:I

    .line 8
    .line 9
    iget v2, v0, Lpry;->q:I

    .line 10
    .line 11
    invoke-static {p1, v1, v2}, Lslw;->e(III)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    int-to-float p1, p1

    .line 16
    iget v1, p0, Lprx;->d:I

    .line 17
    .line 18
    iget v2, v0, Lpry;->t:I

    .line 19
    .line 20
    iget v3, v0, Lpry;->s:I

    .line 21
    .line 22
    invoke-static {v1, v2, v3}, Lslw;->e(III)I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    int-to-float v1, v1

    .line 27
    const/4 v2, 0x1

    .line 28
    invoke-virtual {p0, p1, v1, v2}, Lprx;->a(FFZ)V

    .line 29
    .line 30
    .line 31
    iget-object p0, v0, Lpry;->H:Landroid/view/View;

    .line 32
    .line 33
    if-eqz p0, :cond_0

    .line 34
    .line 35
    iget-object p1, v0, Lpry;->d:Ljava/lang/Runnable;

    .line 36
    .line 37
    if-eqz p1, :cond_0

    .line 38
    .line 39
    invoke-virtual {v0}, Lpry;->a()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    int-to-long v1, v1

    .line 44
    invoke-virtual {p0, p1, v1, v2}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 45
    .line 46
    .line 47
    :cond_0
    invoke-virtual {v0}, Lpta;->l()V

    .line 48
    .line 49
    .line 50
    return-void
.end method
