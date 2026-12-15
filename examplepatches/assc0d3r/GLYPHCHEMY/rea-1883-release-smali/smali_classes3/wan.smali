.class final Lwan;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/window/OnBackAnimationCallback;


# instance fields
.field final synthetic a:Lwal;

.field final synthetic b:Lwao;


# direct methods
.method public constructor <init>(Lwao;Lwal;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lwan;->a:Lwal;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lwan;->b:Lwao;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onBackCancelled()V
    .locals 1

    .line 1
    iget-object v0, p0, Lwan;->b:Lwao;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwam;->d()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lwan;->a:Lwal;

    .line 10
    .line 11
    invoke-interface {p0}, Lwal;->O()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final onBackInvoked()V
    .locals 0

    .line 1
    iget-object p0, p0, Lwan;->a:Lwal;

    .line 2
    .line 3
    invoke-interface {p0}, Lwal;->Q()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final onBackProgressed(Landroid/window/BackEvent;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lwan;->b:Lwao;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwam;->d()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lwan;->a:Lwal;

    .line 10
    .line 11
    new-instance v0, Lmh;

    .line 12
    .line 13
    invoke-direct {v0, p1}, Lmh;-><init>(Landroid/window/BackEvent;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0, v0}, Lwal;->ab(Lmh;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final onBackStarted(Landroid/window/BackEvent;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lwan;->b:Lwao;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwam;->d()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lwan;->a:Lwal;

    .line 10
    .line 11
    new-instance v0, Lmh;

    .line 12
    .line 13
    invoke-direct {v0, p1}, Lmh;-><init>(Landroid/window/BackEvent;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0, v0}, Lwal;->Z(Lmh;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method
