.class public final Lj$/util/concurrent/h;
.super Lj$/util/concurrent/a;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/util/Iterator;
.implements Ljava/util/Enumeration;


# instance fields
.field public final synthetic k:B


# direct methods
.method public synthetic constructor <init>([Lj$/util/concurrent/k;IILj$/util/concurrent/ConcurrentHashMap;B)V
    .locals 0

    .line 1
    iput-byte p5, p0, Lj$/util/concurrent/h;->k:B

    .line 2
    .line 3
    invoke-direct {p0, p1, p2, p3, p4}, Lj$/util/concurrent/a;-><init>([Lj$/util/concurrent/k;IILj$/util/concurrent/ConcurrentHashMap;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final next()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/concurrent/h;->k:B

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/concurrent/o;->b:Lj$/util/concurrent/k;

    .line 4
    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v0, v1, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object v1, p0, Lj$/util/concurrent/a;->j:Lj$/util/concurrent/k;

    .line 12
    .line 13
    invoke-virtual {p0}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 18
    .line 19
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 20
    .line 21
    .line 22
    throw p0

    .line 23
    :cond_1
    if-eqz v1, :cond_2

    .line 24
    .line 25
    iget-object v0, v1, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 26
    .line 27
    iput-object v1, p0, Lj$/util/concurrent/a;->j:Lj$/util/concurrent/k;

    .line 28
    .line 29
    invoke-virtual {p0}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 30
    .line 31
    .line 32
    :goto_0
    return-object v0

    .line 33
    :cond_2
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 34
    .line 35
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 36
    .line 37
    .line 38
    throw p0
.end method

.method public final nextElement()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/util/concurrent/h;->k:B

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lj$/util/concurrent/h;->next()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Lj$/util/concurrent/h;->next()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method
