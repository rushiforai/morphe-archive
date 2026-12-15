.class public final Lkoc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpvv;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Leya;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkoc;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkoc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lkoe;I)V
    .locals 0

    .line 12
    iput p2, p0, Lkoc;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lkoc;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final i(I)V
    .locals 0

    .line 1
    iget p1, p0, Lkoc;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lkoc;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    check-cast p0, Leya;

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput-boolean p1, p0, Leya;->h:Z

    .line 11
    .line 12
    invoke-virtual {p0}, Leya;->c()V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Leya;->g:Lfas;

    .line 16
    .line 17
    instance-of p1, p0, Landroid/view/View;

    .line 18
    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    check-cast p0, Landroid/view/View;

    .line 22
    .line 23
    const/16 p1, 0x8

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    sget-object p1, Lpvy;->a:Lpvy;

    .line 30
    .line 31
    check-cast p0, Lkoe;

    .line 32
    .line 33
    iput-object p1, p0, Lkoe;->f:Lpvy;

    .line 34
    .line 35
    :cond_1
    :goto_0
    return-void
.end method

.method public final synthetic o()Landroid/animation/Animator;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic p()Landroid/animation/Animator;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final s()V
    .locals 2

    .line 1
    iget v0, p0, Lkoc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkoc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Leya;

    .line 8
    .line 9
    iget-boolean v0, p0, Leya;->h:Z

    .line 10
    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    iget-object p0, p0, Leya;->f:Lpop;

    .line 14
    .line 15
    invoke-virtual {p0}, Lpop;->c()V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    sget-object v0, Lkoe;->a:[I

    .line 20
    .line 21
    iget-object p0, p0, Lkoc;->a:Ljava/lang/Object;

    .line 22
    .line 23
    sget-object v0, Lpvy;->b:Lpvy;

    .line 24
    .line 25
    check-cast p0, Lkoe;

    .line 26
    .line 27
    iget-object v1, p0, Lkoe;->d:Lknt;

    .line 28
    .line 29
    invoke-virtual {v1, v0}, Lknt;->e(Lpvy;)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Lkoe;->f:Lpvy;

    .line 33
    .line 34
    :cond_1
    :goto_0
    return-void
.end method
