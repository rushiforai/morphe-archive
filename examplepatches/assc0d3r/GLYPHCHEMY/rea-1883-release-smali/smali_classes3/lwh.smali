.class public final synthetic Llwh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luge;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/util/concurrent/ExecutorService;

.field public final synthetic b:Lugg;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Lyum;


# direct methods
.method public synthetic constructor <init>(Lyum;Ljava/util/Map$Entry;Ljava/util/concurrent/ExecutorService;Lugg;I)V
    .locals 0

    .line 1
    iput p5, p0, Llwh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llwh;->d:Lyum;

    .line 7
    .line 8
    iput-object p2, p0, Llwh;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Llwh;->a:Ljava/util/concurrent/ExecutorService;

    .line 11
    .line 12
    iput-object p4, p0, Llwh;->b:Lugg;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lyum;Ljava/util/concurrent/ExecutorService;Lyqq;Lugg;I)V
    .locals 0

    .line 15
    iput p5, p0, Llwh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llwh;->d:Lyum;

    iput-object p2, p0, Llwh;->a:Ljava/util/concurrent/ExecutorService;

    iput-object p3, p0, Llwh;->c:Ljava/lang/Object;

    iput-object p4, p0, Llwh;->b:Lugg;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Llwh;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Llwh;->b:Lugg;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Llwh;->c:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object v2, p0, Llwh;->a:Ljava/util/concurrent/ExecutorService;

    .line 10
    .line 11
    new-instance v3, Lyqn;

    .line 12
    .line 13
    new-instance v4, Llwj;

    .line 14
    .line 15
    iget-object p0, p0, Llwh;->d:Lyum;

    .line 16
    .line 17
    invoke-direct {v4, p0, v2, v0, v1}, Llwj;-><init>(Lyum;Ljava/util/concurrent/ExecutorService;Lyqq;Lugg;)V

    .line 18
    .line 19
    .line 20
    invoke-direct {v3, p0, v4}, Lyqn;-><init>(Lyum;Llwj;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object v0, p0, Llwh;->a:Ljava/util/concurrent/ExecutorService;

    .line 25
    .line 26
    new-instance v3, Llve;

    .line 27
    .line 28
    new-instance v2, Lvqp;

    .line 29
    .line 30
    iget-object v4, p0, Llwh;->c:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-direct {v2, v4, v0, v1}, Lvqp;-><init>(Ljava/util/Map$Entry;Ljava/util/concurrent/ExecutorService;Lugg;)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Llwh;->d:Lyum;

    .line 36
    .line 37
    invoke-direct {v3, p0, v2}, Llve;-><init>(Lyum;Lvqp;)V

    .line 38
    .line 39
    .line 40
    :goto_0
    return-object v3
.end method
