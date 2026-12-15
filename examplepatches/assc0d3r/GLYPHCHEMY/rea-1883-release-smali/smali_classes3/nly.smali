.class final Lnly;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Lnlz;


# direct methods
.method public constructor <init>(Lnlz;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnly;->a:Lnlz;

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
    iget-object p0, p0, Lnly;->a:Lnlz;

    .line 2
    .line 3
    iget-object v0, p0, Lnlz;->j:Landroid/animation/Animator;

    .line 4
    .line 5
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    iput-object p1, p0, Lnlz;->j:Landroid/animation/Animator;

    .line 13
    .line 14
    :cond_0
    iget-boolean p1, p0, Lnlz;->k:Z

    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    iput-boolean p1, p0, Lnlz;->k:Z

    .line 20
    .line 21
    invoke-virtual {p0}, Lnlz;->c()V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method
