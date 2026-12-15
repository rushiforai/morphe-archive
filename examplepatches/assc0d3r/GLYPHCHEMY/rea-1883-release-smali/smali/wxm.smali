.class public final Lwxm;
.super Lwxw;
.source "PG"

# interfaces
.implements Ljava/io/Serializable;


# static fields
.field private static final serialVersionUID:J


# instance fields
.field public final a:I

.field private final b:Ljava/util/Queue;


# direct methods
.method public constructor <init>(I)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lwxw;-><init>()V

    .line 2
    .line 3
    .line 4
    not-int v0, p1

    .line 5
    ushr-int/lit8 v0, v0, 0x1f

    .line 6
    .line 7
    const-string v1, "maxSize (%s) must >= 0"

    .line 8
    .line 9
    invoke-static {v0, v1, p1}, Lwcs;->bk(ZLjava/lang/String;I)V

    .line 10
    .line 11
    .line 12
    new-instance v0, Ljava/util/ArrayDeque;

    .line 13
    .line 14
    invoke-direct {v0, p1}, Ljava/util/ArrayDeque;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lwxm;->b:Ljava/util/Queue;

    .line 18
    .line 19
    iput p1, p0, Lwxm;->a:I

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final add(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lwxm;->a:I

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0}, Lwxr;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-ne v2, v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lwxm;->b:Ljava/util/Queue;

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Queue;->remove()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Lwxm;->b:Ljava/util/Queue;

    .line 21
    .line 22
    invoke-interface {p0, p1}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    :cond_1
    return v1
.end method

.method public final addAll(Ljava/util/Collection;)Z
    .locals 2

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget v1, p0, Lwxm;->a:I

    .line 6
    .line 7
    if-lt v0, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lwxr;->clear()V

    .line 10
    .line 11
    .line 12
    sub-int/2addr v0, v1

    .line 13
    invoke-static {p1, v0}, Lwcs;->av(Ljava/lang/Iterable;I)Ljava/lang/Iterable;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-static {p0, p1}, Lwcs;->aD(Ljava/util/Collection;Ljava/lang/Iterable;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-static {p0, p1}, Lwcs;->ao(Ljava/util/Collection;Ljava/util/Iterator;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    :goto_0
    return p0
.end method

.method protected final b()Ljava/util/Queue;
    .locals 0

    .line 1
    iget-object p0, p0, Lwxm;->b:Ljava/util/Queue;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final synthetic jq()Ljava/util/Collection;
    .locals 0

    .line 1
    iget-object p0, p0, Lwxm;->b:Ljava/util/Queue;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final synthetic jr()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lwxm;->b:Ljava/util/Queue;

    .line 2
    .line 3
    return-object p0
.end method

.method public final offer(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lwxr;->add(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    return p0
.end method
