.class final Lffd;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:[Ljava/lang/Runnable;

.field final synthetic b:Lqxf;

.field final synthetic c:Landroid/view/View;


# direct methods
.method public constructor <init>(Lffh;[Ljava/lang/Runnable;Lqxf;Landroid/view/View;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lffd;->a:[Ljava/lang/Runnable;

    .line 2
    .line 3
    iput-object p3, p0, Lffd;->b:Lqxf;

    .line 4
    .line 5
    iput-object p4, p0, Lffd;->c:Landroid/view/View;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Lmtp;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Lmsa;Lmsa;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lffd;->a:[Ljava/lang/Runnable;

    .line 2
    .line 3
    const/4 p2, 0x0

    .line 4
    aget-object p1, p1, p2

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object p1, p0, Lffd;->b:Lqxf;

    .line 12
    .line 13
    iget-object p0, p0, Lffd;->c:Landroid/view/View;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-interface {p1, p0, v0, p2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 17
    .line 18
    .line 19
    return-void
.end method
