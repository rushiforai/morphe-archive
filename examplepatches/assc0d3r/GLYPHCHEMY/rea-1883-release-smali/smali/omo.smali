.class public final synthetic Lomo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BiConsumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/util/Map;


# direct methods
.method public synthetic constructor <init>(Ljava/util/Map;Lazo;I)V
    .locals 0

    .line 1
    iput p3, p0, Lomo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lomo;->b:Ljava/util/Map;

    .line 7
    .line 8
    iput-object p2, p0, Lomo;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lxaf;Ljava/util/HashMap;I)V
    .locals 0

    .line 11
    iput p3, p0, Lomo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lomo;->a:Ljava/lang/Object;

    iput-object p2, p0, Lomo;->b:Ljava/util/Map;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget v0, p0, Lomo;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lomf;

    .line 6
    .line 7
    check-cast p2, Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    sget v0, Lomn;->b:I

    .line 10
    .line 11
    iget-object v0, p0, Lomo;->b:Ljava/util/Map;

    .line 12
    .line 13
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    iget-object p0, p0, Lomo;->a:Ljava/lang/Object;

    .line 22
    .line 23
    new-instance v1, Ljjr;

    .line 24
    .line 25
    const/4 v2, 0x5

    .line 26
    invoke-direct {v1, v2}, Ljjr;-><init>(I)V

    .line 27
    .line 28
    .line 29
    invoke-static {p0, p2, v1}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Ljava/util/ArrayList;

    .line 34
    .line 35
    new-instance p2, Lomm;

    .line 36
    .line 37
    invoke-direct {p2, p1, v0}, Lomm;-><init>(Lomf;Ljava/util/concurrent/atomic/AtomicBoolean;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    check-cast p1, Lomj;

    .line 45
    .line 46
    check-cast p2, Lomp;

    .line 47
    .line 48
    iget-object v0, p0, Lomo;->a:Ljava/lang/Object;

    .line 49
    .line 50
    sget-object v1, Lomq;->a:Lomq;

    .line 51
    .line 52
    iget-object v1, p2, Lomp;->a:Lxaf;

    .line 53
    .line 54
    invoke-static {v1, v0}, Lxku;->m(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-virtual {v0}, Lxeu;->f()Lxaf;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-nez v1, :cond_1

    .line 67
    .line 68
    iget-object p0, p0, Lomo;->b:Ljava/util/Map;

    .line 69
    .line 70
    new-instance v1, Lomp;

    .line 71
    .line 72
    iget-object p2, p2, Lomp;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 73
    .line 74
    invoke-direct {v1, v0, p2}, Lomp;-><init>(Lxaf;Ljava/util/concurrent/atomic/AtomicBoolean;)V

    .line 75
    .line 76
    .line 77
    check-cast p0, Ljava/util/HashMap;

    .line 78
    .line 79
    invoke-virtual {p0, p1, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    :cond_1
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;
    .locals 1

    .line 1
    iget v0, p0, Lomo;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method
