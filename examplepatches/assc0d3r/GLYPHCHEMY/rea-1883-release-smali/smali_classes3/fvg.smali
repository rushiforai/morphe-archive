.class public final synthetic Lfvg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lfuw;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Lzzx;


# direct methods
.method public synthetic constructor <init>(Lzzx;Lfuw;Lkbf;Lfvx;I)V
    .locals 0

    .line 1
    iput p5, p0, Lfvg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfvg;->d:Lzzx;

    .line 7
    .line 8
    iput-object p2, p0, Lfvg;->a:Lfuw;

    .line 9
    .line 10
    iput-object p3, p0, Lfvg;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lfvg;->c:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lzzx;Lfuw;Lkbf;Ljava/lang/String;I)V
    .locals 0

    .line 15
    iput p5, p0, Lfvg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfvg;->d:Lzzx;

    iput-object p2, p0, Lfvg;->a:Lfuw;

    iput-object p3, p0, Lfvg;->c:Ljava/lang/Object;

    iput-object p4, p0, Lfvg;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Lfvg;->$cid:I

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
    .locals 13

    .line 1
    iget v0, p0, Lfvg;->$cid:I

    .line 2
    .line 3
    const-string v1, "getContext(...)"

    .line 4
    .line 5
    const-string v2, "parent"

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    move-object v9, p1

    .line 10
    check-cast v9, Landroid/view/ViewGroup;

    .line 11
    .line 12
    invoke-static {v9, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v9}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    invoke-static {v4, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iget-object v7, p0, Lfvg;->a:Lfuw;

    .line 23
    .line 24
    iget-object p1, p0, Lfvg;->b:Ljava/lang/Object;

    .line 25
    .line 26
    iget-object v8, p0, Lfvg;->c:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object v3, p0, Lfvg;->d:Lzzx;

    .line 29
    .line 30
    move-object v11, p1

    .line 31
    check-cast v11, Ljava/lang/String;

    .line 32
    .line 33
    iget-wide v5, v7, Lfuw;->a:J

    .line 34
    .line 35
    const/4 v10, 0x0

    .line 36
    const/16 v12, 0x20

    .line 37
    .line 38
    invoke-static/range {v3 .. v12}, Lzzx;->v(Lzzx;Landroid/content/Context;JLfuw;Lkbf;Landroid/view/ViewGroup;Lfvx;Ljava/lang/String;I)Landroid/view/View;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    move-object v9, p1

    .line 44
    check-cast v9, Landroid/view/ViewGroup;

    .line 45
    .line 46
    invoke-static {v9, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v9}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    invoke-static {v4, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    iget-object v7, p0, Lfvg;->a:Lfuw;

    .line 57
    .line 58
    iget-object p1, p0, Lfvg;->c:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v8, p0, Lfvg;->b:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object v3, p0, Lfvg;->d:Lzzx;

    .line 63
    .line 64
    move-object v10, p1

    .line 65
    check-cast v10, Lfvx;

    .line 66
    .line 67
    iget-wide v5, v7, Lfuw;->a:J

    .line 68
    .line 69
    const/4 v11, 0x0

    .line 70
    const/16 v12, 0x40

    .line 71
    .line 72
    invoke-static/range {v3 .. v12}, Lzzx;->v(Lzzx;Landroid/content/Context;JLfuw;Lkbf;Landroid/view/ViewGroup;Lfvx;Ljava/lang/String;I)Landroid/view/View;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    :goto_0
    return-object p0
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Lfvg;->$cid:I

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
