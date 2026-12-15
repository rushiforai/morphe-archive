.class public final synthetic Lqxu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lqxu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqxu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lqxu;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget v0, p0, Lqxu;->$cid:I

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
    check-cast p1, Ljava/lang/String;

    .line 9
    .line 10
    iget-object v0, p0, Lqxu;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object p0, p0, Lqxu;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-static {p1, p0, v0}, Lrvl;->d(Ljava/lang/String;Ljava/util/Map;Ljava/util/Map;)Lrwr;

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    check-cast p1, Luci;

    .line 19
    .line 20
    sget-object v0, Leuw;->a:Lxhg;

    .line 21
    .line 22
    iget-object v0, p0, Lqxu;->b:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object p0, p0, Lqxu;->a:Ljava/lang/Object;

    .line 25
    .line 26
    new-instance v2, Levd;

    .line 27
    .line 28
    check-cast p0, Landroid/content/Context;

    .line 29
    .line 30
    check-cast v0, Llhc;

    .line 31
    .line 32
    invoke-direct {v2, p0, v0}, Levd;-><init>(Landroid/content/Context;Llhc;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p1, v2}, Luci;->b(Ltuj;)V

    .line 36
    .line 37
    .line 38
    new-instance v0, Levb;

    .line 39
    .line 40
    invoke-direct {v0, p0}, Levb;-><init>(Landroid/content/Context;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, v0}, Luci;->b(Ltuj;)V

    .line 44
    .line 45
    .line 46
    new-instance v0, Lttx;

    .line 47
    .line 48
    sget-object v2, Lojp;->c:Lomh;

    .line 49
    .line 50
    invoke-direct {v0, p0, v2, v1}, Lttx;-><init>(Landroid/content/Context;Lomh;I)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p1, v0}, Luci;->b(Ltuj;)V

    .line 54
    .line 55
    .line 56
    new-instance v0, Lttw;

    .line 57
    .line 58
    invoke-direct {v0, p0}, Lttw;-><init>(Landroid/content/Context;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1, v0}, Luci;->b(Ltuj;)V

    .line 62
    .line 63
    .line 64
    new-instance v0, Lqvv;

    .line 65
    .line 66
    invoke-direct {v0, p0}, Lqvv;-><init>(Landroid/content/Context;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p1, v0}, Luci;->b(Ltuj;)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_1
    check-cast p1, Lqxf;

    .line 74
    .line 75
    iget-object v0, p0, Lqxu;->b:Ljava/lang/Object;

    .line 76
    .line 77
    iget-object p0, p0, Lqxu;->a:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast p0, Landroid/view/View;

    .line 80
    .line 81
    check-cast v0, Landroid/view/View;

    .line 82
    .line 83
    invoke-interface {p1, p0, v0}, Lqxf;->o(Landroid/view/View;Landroid/view/View;)V

    .line 84
    .line 85
    .line 86
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget v0, p0, Lqxu;->$cid:I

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
