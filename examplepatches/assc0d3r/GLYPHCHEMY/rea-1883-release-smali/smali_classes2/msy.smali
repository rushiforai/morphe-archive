.class public final synthetic Lmsy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V
    .locals 0

    .line 1
    iput p4, p0, Lmsy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmsy;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lmsy;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-boolean p3, p0, Lmsy;->a:Z

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Lmsy;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget v0, p0, Lmsy;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lgzn;

    .line 6
    .line 7
    iget-object p1, p1, Lgzn;->a:Loju;

    .line 8
    .line 9
    iget-object v0, p0, Lmsy;->b:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Lgzo;

    .line 12
    .line 13
    iget-object v1, v0, Lgzo;->e:Lqhw;

    .line 14
    .line 15
    iget-object v0, v0, Lgzo;->c:Landroid/content/Context;

    .line 16
    .line 17
    iget-boolean v2, p0, Lmsy;->a:Z

    .line 18
    .line 19
    iget-object p0, p0, Lmsy;->c:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 22
    .line 23
    invoke-interface {p1, v0, v1, p0, v2}, Loju;->a(Landroid/content/Context;Lqhw;Landroid/view/inputmethod/EditorInfo;Z)Lwrk;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    check-cast p1, Ljava/util/Set;

    .line 29
    .line 30
    iget-boolean v0, p0, Lmsy;->a:Z

    .line 31
    .line 32
    iget-object v1, p0, Lmsy;->c:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object p0, p0, Lmsy;->b:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Lmtg;

    .line 37
    .line 38
    check-cast v1, Landroid/view/View;

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    invoke-virtual {p0, v1, v0, v2, p1}, Lmtg;->a(Landroid/view/View;ZZLjava/util/Set;)Landroid/view/View;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    :goto_0
    return-object p0
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Lmsy;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method
