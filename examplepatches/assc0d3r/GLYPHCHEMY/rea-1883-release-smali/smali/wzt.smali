.class public final Lwzt;
.super Lwyn;
.source "PG"


# static fields
.field private static final serialVersionUID:J


# instance fields
.field private final transient a:Lwzu;


# direct methods
.method public constructor <init>(Lwzu;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lwyn;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwzt;->a:Lwzu;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final b([Ljava/lang/Object;I)I
    .locals 1

    .line 1
    iget-object p0, p0, Lwzt;->a:Lwzu;

    .line 2
    .line 3
    iget-object p0, p0, Lwzu;->map:Lwze;

    .line 4
    .line 5
    invoke-virtual {p0}, Lwze;->d()Lwyn;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Lwyn;->k()Lxfo;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lwyn;

    .line 24
    .line 25
    invoke-virtual {v0, p1, p2}, Lwyn;->b([Ljava/lang/Object;I)I

    .line 26
    .line 27
    .line 28
    move-result p2

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    return p2
.end method

.method public final contains(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lwzt;->a:Lwzu;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwvs;->n(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final bridge synthetic iterator()Ljava/util/Iterator;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwzt;->k()Lxfo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final k()Lxfo;
    .locals 1

    .line 1
    new-instance v0, Lwzo;

    .line 2
    .line 3
    iget-object p0, p0, Lwzt;->a:Lwzu;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lwzo;-><init>(Lwzu;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final l()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final size()I
    .locals 0

    .line 1
    iget-object p0, p0, Lwzt;->a:Lwzu;

    .line 2
    .line 3
    iget p0, p0, Lwzu;->size:I

    .line 4
    .line 5
    return p0
.end method

.method public writeReplace()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-super {p0}, Lwyn;->writeReplace()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
