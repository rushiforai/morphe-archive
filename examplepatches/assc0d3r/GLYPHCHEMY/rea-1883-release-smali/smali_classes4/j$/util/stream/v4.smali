.class public final Lj$/util/stream/v4;
.super Lj$/util/stream/f5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/util/stream/e5;


# instance fields
.field public final synthetic b:B

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;B)V
    .locals 0

    .line 1
    iput-byte p4, p0, Lj$/util/stream/v4;->b:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/util/stream/v4;->e:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lj$/util/stream/v4;->d:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p3, p0, Lj$/util/stream/v4;->c:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method private final a()V
    .locals 0

    .line 1
    return-void
.end method

.method private final b()V
    .locals 0

    .line 1
    return-void
.end method

.method private final e()V
    .locals 0

    .line 1
    return-void
.end method


# virtual methods
.method public final synthetic accept(D)V
    .locals 0

    iget-byte p0, p0, Lj$/util/stream/v4;->b:B

    if-eqz p0, :cond_1

    const/4 p1, 0x1

    if-eq p0, p1, :cond_0

    .line 45
    invoke-static {}, Lj$/util/stream/l4;->c()V

    const/4 p0, 0x0

    throw p0

    .line 46
    :cond_0
    invoke-static {}, Lj$/util/stream/l4;->c()V

    const/4 p0, 0x0

    throw p0

    .line 47
    :cond_1
    invoke-static {}, Lj$/util/stream/l4;->c()V

    const/4 p0, 0x0

    throw p0
.end method

.method public final synthetic accept(I)V
    .locals 0

    iget-byte p0, p0, Lj$/util/stream/v4;->b:B

    if-eqz p0, :cond_1

    const/4 p1, 0x1

    if-eq p0, p1, :cond_0

    .line 39
    invoke-static {}, Lj$/util/stream/l4;->k()V

    const/4 p0, 0x0

    throw p0

    .line 40
    :cond_0
    invoke-static {}, Lj$/util/stream/l4;->k()V

    const/4 p0, 0x0

    throw p0

    .line 41
    :cond_1
    invoke-static {}, Lj$/util/stream/l4;->k()V

    const/4 p0, 0x0

    throw p0
.end method

.method public final synthetic accept(J)V
    .locals 0

    iget-byte p0, p0, Lj$/util/stream/v4;->b:B

    if-eqz p0, :cond_1

    const/4 p1, 0x1

    if-eq p0, p1, :cond_0

    .line 42
    invoke-static {}, Lj$/util/stream/l4;->l()V

    const/4 p0, 0x0

    throw p0

    .line 43
    :cond_0
    invoke-static {}, Lj$/util/stream/l4;->l()V

    const/4 p0, 0x0

    throw p0

    .line 44
    :cond_1
    invoke-static {}, Lj$/util/stream/l4;->l()V

    const/4 p0, 0x0

    throw p0
.end method

.method public final accept(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget-byte v0, p0, Lj$/util/stream/v4;->b:B

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    iget-object v2, p0, Lj$/util/stream/v4;->d:Ljava/lang/Object;

    .line 7
    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    check-cast v2, Ljava/util/function/BiConsumer;

    .line 11
    .line 12
    iget-object p0, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-interface {v2, p0, p1}, Ljava/util/function/BiConsumer;->accept(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    check-cast v2, Ljava/util/function/BiConsumer;

    .line 19
    .line 20
    iget-object p0, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-interface {v2, p0, p1}, Ljava/util/function/BiConsumer;->accept(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    iget-object v0, p0, Lj$/util/stream/v4;->d:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v0, Ljava/util/function/BiFunction;

    .line 29
    .line 30
    iget-object v1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-interface {v0, v1, p1}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    iput-object p1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 37
    .line 38
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/v4;->b:B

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

.method public final c(J)V
    .locals 1

    .line 1
    iget-byte p1, p0, Lj$/util/stream/v4;->b:B

    .line 2
    .line 3
    if-eqz p1, :cond_1

    .line 4
    .line 5
    const/4 p2, 0x1

    .line 6
    iget-object v0, p0, Lj$/util/stream/v4;->c:Ljava/lang/Object;

    .line 7
    .line 8
    if-eq p1, p2, :cond_0

    .line 9
    .line 10
    check-cast v0, Ljava/util/function/Supplier;

    .line 11
    .line 12
    invoke-interface {v0}, Ljava/util/function/Supplier;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    check-cast v0, Ljava/util/function/Supplier;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/function/Supplier;->get()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iput-object p1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    iget-object p1, p0, Lj$/util/stream/v4;->c:Ljava/lang/Object;

    .line 29
    .line 30
    iput-object p1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 31
    .line 32
    :goto_0
    return-void
.end method

.method public final end()V
    .locals 0

    .line 1
    return-void
.end method

.method public final f()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t(Lj$/util/stream/e5;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lj$/util/stream/v4;->e:Ljava/lang/Object;

    .line 2
    .line 3
    iget-byte v1, p0, Lj$/util/stream/v4;->b:B

    .line 4
    .line 5
    if-eqz v1, :cond_3

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v1, v2, :cond_1

    .line 9
    .line 10
    check-cast p1, Lj$/util/stream/v4;

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    iget-byte v1, p1, Lj$/util/stream/v4;->b:B

    .line 15
    .line 16
    const/4 v2, 0x2

    .line 17
    invoke-static {v1, v2}, Lj$/com/android/tools/r8/b;->a(II)V

    .line 18
    .line 19
    .line 20
    :cond_0
    check-cast v0, Ljava/util/function/BiConsumer;

    .line 21
    .line 22
    iget-object p0, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object p1, p1, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-interface {v0, p0, p1}, Ljava/util/function/BiConsumer;->accept(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    check-cast p1, Lj$/util/stream/v4;

    .line 31
    .line 32
    if-eqz p1, :cond_2

    .line 33
    .line 34
    iget-byte v1, p1, Lj$/util/stream/v4;->b:B

    .line 35
    .line 36
    invoke-static {v1, v2}, Lj$/com/android/tools/r8/b;->a(II)V

    .line 37
    .line 38
    .line 39
    :cond_2
    check-cast v0, Ljava/util/function/BinaryOperator;

    .line 40
    .line 41
    iget-object v1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object p1, p1, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 44
    .line 45
    invoke-interface {v0, v1, p1}, Ljava/util/function/BinaryOperator;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    iput-object p1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_3
    check-cast p1, Lj$/util/stream/v4;

    .line 53
    .line 54
    if-eqz p1, :cond_4

    .line 55
    .line 56
    iget-byte v1, p1, Lj$/util/stream/v4;->b:B

    .line 57
    .line 58
    const/4 v2, 0x0

    .line 59
    invoke-static {v1, v2}, Lj$/com/android/tools/r8/b;->a(II)V

    .line 60
    .line 61
    .line 62
    :cond_4
    check-cast v0, Ljava/util/function/BinaryOperator;

    .line 63
    .line 64
    iget-object v1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 65
    .line 66
    iget-object p1, p1, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-interface {v0, v1, p1}, Ljava/util/function/BinaryOperator;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    iput-object p1, p0, Lj$/util/stream/f5;->a:Ljava/lang/Object;

    .line 73
    .line 74
    :goto_0
    return-void
.end method
