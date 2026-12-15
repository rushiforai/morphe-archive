.class final Ltvu;
.super Ltvg;
.source "PG"


# instance fields
.field final synthetic a:Ltvv;


# direct methods
.method public constructor <init>(Ltvv;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltvu;->a:Ltvv;

    .line 5
    .line 6
    invoke-direct {p0}, Ltvg;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ltvg;->a(Landroid/animation/Animator;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ltvu;->a:Ltvv;

    .line 8
    .line 9
    iget-boolean p1, p0, Ltvv;->a:Z

    .line 10
    .line 11
    invoke-static {p0, p1}, Ltvv;->d(Ltvv;Z)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Ltvv;->c()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method
