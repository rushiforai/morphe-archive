.class public final synthetic Lpwd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lqge;

.field public final synthetic b:Lqgi;

.field public final synthetic c:Landroid/view/View;


# direct methods
.method public synthetic constructor <init>(Lqge;Lqgi;Landroid/view/View;I)V
    .locals 0

    .line 1
    iput p4, p0, Lpwd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpwd;->a:Lqge;

    .line 7
    .line 8
    iput-object p2, p0, Lpwd;->b:Lqgi;

    .line 9
    .line 10
    iput-object p3, p0, Lpwd;->c:Landroid/view/View;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 2

    .line 1
    iget v0, p0, Lpwd;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Lpvx;

    .line 15
    .line 16
    iget-object v0, p0, Lpwd;->c:Landroid/view/View;

    .line 17
    .line 18
    iget-object v1, p0, Lpwd;->b:Lqgi;

    .line 19
    .line 20
    iget-object p0, p0, Lpwd;->a:Lqge;

    .line 21
    .line 22
    invoke-interface {p1, p0, v1, v0}, Lpvx;->a(Lqge;Lqgi;Landroid/view/View;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    check-cast p1, Lpvx;

    .line 27
    .line 28
    iget-object v0, p0, Lpwd;->c:Landroid/view/View;

    .line 29
    .line 30
    iget-object p0, p0, Lpwd;->b:Lqgi;

    .line 31
    .line 32
    invoke-interface {p1, p0, v0}, Lpvx;->e(Lqgi;Landroid/view/View;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    check-cast p1, Lpvx;

    .line 37
    .line 38
    iget-object v0, p0, Lpwd;->c:Landroid/view/View;

    .line 39
    .line 40
    iget-object p0, p0, Lpwd;->b:Lqgi;

    .line 41
    .line 42
    invoke-interface {p1, p0, v0}, Lpvx;->g(Lqgi;Landroid/view/View;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_2
    check-cast p1, Lpvx;

    .line 47
    .line 48
    iget-object v0, p0, Lpwd;->c:Landroid/view/View;

    .line 49
    .line 50
    iget-object v1, p0, Lpwd;->b:Lqgi;

    .line 51
    .line 52
    iget-object p0, p0, Lpwd;->a:Lqge;

    .line 53
    .line 54
    invoke-interface {p1, p0, v1, v0}, Lpvx;->gx(Lqge;Lqgi;Landroid/view/View;)V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_3
    check-cast p1, Lpvx;

    .line 59
    .line 60
    iget-object v0, p0, Lpwd;->c:Landroid/view/View;

    .line 61
    .line 62
    iget-object v1, p0, Lpwd;->b:Lqgi;

    .line 63
    .line 64
    iget-object p0, p0, Lpwd;->a:Lqge;

    .line 65
    .line 66
    invoke-interface {p1, p0, v1, v0}, Lpvx;->gw(Lqge;Lqgi;Landroid/view/View;)V

    .line 67
    .line 68
    .line 69
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget v0, p0, Lpwd;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :cond_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method
