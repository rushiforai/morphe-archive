.class public final Lowy;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Landroid/graphics/drawable/AnimationDrawable;

.field final synthetic b:Lj$/time/Duration;

.field public final synthetic c:Loxa;


# direct methods
.method public constructor <init>(Loxa;Landroid/graphics/drawable/AnimationDrawable;Lj$/time/Duration;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lowy;->a:Landroid/graphics/drawable/AnimationDrawable;

    .line 2
    .line 3
    iput-object p3, p0, Lowy;->b:Lj$/time/Duration;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lowy;->c:Loxa;

    .line 9
    .line 10
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final onAnimationStart(Landroid/animation/Animator;)V
    .locals 4

    .line 1
    iget-object p1, p0, Lowy;->a:Landroid/graphics/drawable/AnimationDrawable;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/graphics/drawable/AnimationDrawable;->start()V

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Lowy;->b:Lj$/time/Duration;

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lowy;->c:Loxa;

    .line 11
    .line 12
    sget-object v1, Lnqi;->b:Lnqi;

    .line 13
    .line 14
    new-instance v2, Lnme;

    .line 15
    .line 16
    const/16 v3, 0x14

    .line 17
    .line 18
    invoke-direct {v2, p0, v3}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1}, Lj$/time/Duration;->toSeconds()J

    .line 22
    .line 23
    .line 24
    move-result-wide p0

    .line 25
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 26
    .line 27
    invoke-interface {v1, v2, p0, p1, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    iput-object p0, v0, Loxa;->d:Lycb;

    .line 32
    .line 33
    :cond_0
    return-void
.end method
