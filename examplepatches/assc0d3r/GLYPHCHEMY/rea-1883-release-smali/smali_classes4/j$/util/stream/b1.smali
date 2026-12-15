.class public final Lj$/util/stream/b1;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/util/function/Consumer;
.implements Lj$/util/stream/s0;


# instance fields
.field public a:Ljava/lang/Object;

.field public b:Ljava/lang/Object;

.field public c:Z

.field public final synthetic d:Ljava/util/function/Supplier;

.field public final synthetic e:Ljava/util/function/Supplier;

.field public final synthetic f:Ljava/util/function/BiConsumer;

.field public final synthetic g:Lj$/util/stream/v0;

.field public final synthetic h:Lj$/util/stream/w0;

.field public final synthetic i:Ljava/util/function/Function;


# direct methods
.method public constructor <init>(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;Lj$/util/stream/v0;Lj$/util/stream/w0;Ljava/util/function/Function;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lj$/util/stream/b1;->d:Ljava/util/function/Supplier;

    iput-object p2, p0, Lj$/util/stream/b1;->e:Ljava/util/function/Supplier;

    iput-object p3, p0, Lj$/util/stream/b1;->f:Ljava/util/function/BiConsumer;

    iput-object p4, p0, Lj$/util/stream/b1;->g:Lj$/util/stream/v0;

    iput-object p5, p0, Lj$/util/stream/b1;->h:Lj$/util/stream/w0;

    iput-object p6, p0, Lj$/util/stream/b1;->i:Ljava/util/function/Function;

    .line 2
    sget-object p3, Lj$/util/stream/h1;->DEFAULT:Lj$/util/stream/h1;

    invoke-virtual {p3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    if-eq p1, p3, :cond_0

    .line 3
    invoke-interface {p1}, Ljava/util/function/Supplier;->get()Ljava/lang/Object;

    move-result-object p1

    iput-object p1, p0, Lj$/util/stream/b1;->a:Ljava/lang/Object;

    .line 4
    :cond_0
    invoke-interface {p2}, Ljava/util/function/Supplier;->get()Ljava/lang/Object;

    move-result-object p1

    iput-object p1, p0, Lj$/util/stream/b1;->b:Ljava/lang/Object;

    const/4 p1, 0x1

    .line 5
    iput-boolean p1, p0, Lj$/util/stream/b1;->c:Z

    return-void
.end method


# virtual methods
.method public final a(Lj$/util/Spliterator;)V
    .locals 1

    .line 1
    :goto_0
    iget-boolean v0, p0, Lj$/util/stream/b1;->c:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {p1, p0}, Lj$/util/Spliterator;->tryAdvance(Ljava/util/function/Consumer;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    return-void
.end method

.method public final accept(Ljava/lang/Object;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lj$/util/stream/b1;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/b1;->g:Lj$/util/stream/v0;

    .line 4
    .line 5
    check-cast v1, Lj$/util/stream/t0;

    .line 6
    .line 7
    invoke-virtual {v1, v0, p1, p0}, Lj$/util/stream/t0;->a(Ljava/lang/Object;Ljava/lang/Object;Lj$/util/stream/s0;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    const/4 p1, 0x0

    .line 14
    iput-boolean p1, p0, Lj$/util/stream/b1;->c:Z

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final b()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Lj$/util/stream/b1;->h:Lj$/util/stream/w0;

    .line 2
    .line 3
    invoke-virtual {v0}, Lj$/util/stream/w0;->d()Ljava/util/function/BiConsumer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lj$/util/stream/h1;->DEFAULT:Lj$/util/stream/h1;

    .line 8
    .line 9
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 10
    .line 11
    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Lj$/util/stream/b1;->a:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-interface {v0, v1, p0}, Ljava/util/function/BiConsumer;->accept(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Lj$/util/stream/b1;->b:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object p0, p0, Lj$/util/stream/b1;->i:Ljava/util/function/Function;

    .line 22
    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    invoke-interface {p0, v0}, Ljava/util/function/Function;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    :cond_1
    return-object v0
.end method

.method public final isRejecting()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final push(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lj$/util/stream/b1;->f:Ljava/util/function/BiConsumer;

    .line 2
    .line 3
    iget-object p0, p0, Lj$/util/stream/b1;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-interface {v0, p0, p1}, Ljava/util/function/BiConsumer;->accept(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    return p0
.end method
