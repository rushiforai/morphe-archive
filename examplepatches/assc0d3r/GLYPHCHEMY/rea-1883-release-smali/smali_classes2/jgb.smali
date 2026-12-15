.class public final synthetic Ljgb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I


# direct methods
.method public synthetic constructor <init>(II)V
    .locals 0

    .line 1
    iput p2, p0, Ljgb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Ljgb;->a:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 9

    .line 1
    iget v0, p0, Ljgb;->$cid:I

    .line 2
    .line 3
    const-string v1, "EmojiEmbeddingIndex.FindNearestNeighbors"

    .line 4
    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_4

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-eq v0, v1, :cond_3

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    if-eq v0, v1, :cond_2

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    if-eq v0, v1, :cond_1

    .line 18
    .line 19
    const/4 v1, 0x5

    .line 20
    if-eq v0, v1, :cond_0

    .line 21
    .line 22
    check-cast p1, Landroid/view/View;

    .line 23
    .line 24
    iget p0, p0, Ljgb;->a:I

    .line 25
    .line 26
    invoke-virtual {p1, p0}, Landroid/view/View;->setLayoutDirection(I)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    check-cast p1, Lacjv;

    .line 31
    .line 32
    sget-object v0, Ltil;->a:Lxhg;

    .line 33
    .line 34
    iget-object v0, p1, Lacjv;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v0, Ltfk;

    .line 37
    .line 38
    iget-object v1, v0, Ltfk;->e:Ltea;

    .line 39
    .line 40
    iget-object v0, v0, Ltfk;->i:Lkyd;

    .line 41
    .line 42
    iget p0, p0, Ljgb;->a:I

    .line 43
    .line 44
    invoke-interface {v1, p0, v0}, Ltea;->y(ILkyd;)V

    .line 45
    .line 46
    .line 47
    sget-object p0, Lspt;->d:Lspt;

    .line 48
    .line 49
    const/4 v0, 0x0

    .line 50
    invoke-virtual {p1, p0, v0}, Lacjv;->q(Lspt;Ljava/lang/Throwable;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    check-cast p1, Lqxf;

    .line 55
    .line 56
    iget p0, p0, Ljgb;->a:I

    .line 57
    .line 58
    invoke-interface {p1, p0}, Lqxf;->s(I)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_2
    check-cast p1, Lpsv;

    .line 63
    .line 64
    iget p0, p0, Ljgb;->a:I

    .line 65
    .line 66
    invoke-interface {p1, p0}, Lpsv;->u(I)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_3
    check-cast p1, Landroid/view/View;

    .line 71
    .line 72
    iget p0, p0, Ljgb;->a:I

    .line 73
    .line 74
    invoke-virtual {p1, p0}, Landroid/view/View;->setLayoutDirection(I)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_4
    check-cast p1, Lwyx;

    .line 79
    .line 80
    iget p0, p0, Ljgb;->a:I

    .line 81
    .line 82
    invoke-static {v1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_5
    sget-object v0, Ljgd;->a:Lxhg;

    .line 87
    .line 88
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    const/16 v7, 0xa3

    .line 93
    .line 94
    const-string v8, "EmojiEmbeddingIndexModuleImpl.java"

    .line 95
    .line 96
    const-string v4, "EmojiEmbeddingIndexModuleImpl findNearestNeighbors failed."

    .line 97
    .line 98
    const-string v5, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexModuleImpl"

    .line 99
    .line 100
    const-string v6, "findNearestNeighbors"

    .line 101
    .line 102
    move-object v3, p1

    .line 103
    invoke-static/range {v2 .. v8}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 104
    .line 105
    .line 106
    iget p0, p0, Ljgb;->a:I

    .line 107
    .line 108
    invoke-static {v1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 109
    .line 110
    .line 111
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget v0, p0, Ljgb;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_4

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_3

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_0

    .line 35
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    goto :goto_0

    .line 40
    :cond_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    goto :goto_0

    .line 45
    :cond_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    goto :goto_0

    .line 50
    :cond_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    :goto_0
    return-object p0
.end method
