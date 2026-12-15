.class public final synthetic Lqxr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/view/View;Landroid/animation/Animator;ZI)V
    .locals 0

    .line 1
    iput p4, p0, Lqxr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqxr;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lqxr;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-boolean p3, p0, Lqxr;->a:Z

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Liaq;Lovd;ZI)V
    .locals 0

    .line 13
    iput p4, p0, Lqxr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqxr;->c:Ljava/lang/Object;

    iput-object p2, p0, Lqxr;->b:Ljava/lang/Object;

    iput-boolean p3, p0, Lqxr;->a:Z

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 6

    .line 1
    iget v0, p0, Lqxr;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Lqxf;

    .line 9
    .line 10
    iget-boolean v0, p0, Lqxr;->a:Z

    .line 11
    .line 12
    iget-object v1, p0, Lqxr;->c:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object p0, p0, Lqxr;->b:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Landroid/view/View;

    .line 17
    .line 18
    check-cast v1, Landroid/animation/Animator;

    .line 19
    .line 20
    invoke-interface {p1, p0, v1, v0}, Lqxf;->l(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object v0, p0, Lqxr;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Liaq;

    .line 27
    .line 28
    iget-object v1, v0, Liaq;->ac:Lhzh;

    .line 29
    .line 30
    check-cast p1, Lrco;

    .line 31
    .line 32
    invoke-virtual {v1, p1}, Lhzh;->h(Lrco;)Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    iget-object p1, p0, Lqxr;->b:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast p1, Lovd;

    .line 43
    .line 44
    iget-object v3, p1, Lovd;->a:Ljava/lang/String;

    .line 45
    .line 46
    iget-boolean v5, p0, Lqxr;->a:Z

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    invoke-virtual/range {v0 .. v5}, Liaq;->p(Lycb;Lj$/time/Instant;Ljava/lang/String;ZZ)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    check-cast p1, Lqxf;

    .line 54
    .line 55
    iget-boolean v0, p0, Lqxr;->a:Z

    .line 56
    .line 57
    iget-object v1, p0, Lqxr;->c:Ljava/lang/Object;

    .line 58
    .line 59
    iget-object p0, p0, Lqxr;->b:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Landroid/view/View;

    .line 62
    .line 63
    check-cast v1, Landroid/animation/Animator;

    .line 64
    .line 65
    invoke-interface {p1, p0, v1, v0}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 66
    .line 67
    .line 68
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget v0, p0, Lqxr;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method
