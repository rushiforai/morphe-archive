.class final Lfzd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lfzq;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lfzq;Ljava/lang/String;I)V
    .locals 0

    .line 14
    iput p3, p0, Lfzd;->$cid:I

    iput-object p2, p0, Lfzd;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfzd;->a:Lfzq;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lfzq;Ljava/lang/String;I[B)V
    .locals 0

    .line 1
    iput p3, p0, Lfzd;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lfzd;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lfzd;->a:Lfzq;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lfzq;Ljava/util/Collection;I)V
    .locals 0

    .line 15
    iput p3, p0, Lfzd;->$cid:I

    iput-object p2, p0, Lfzd;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfzd;->a:Lfzq;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Lycb;
    .locals 4

    .line 1
    iget v0, p0, Lfzd;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    const/16 v2, 0x13

    .line 7
    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    check-cast p1, Ljava/lang/Void;

    .line 11
    .line 12
    sget-object p1, Lfzq;->d:Lxhg;

    .line 13
    .line 14
    iget-object p1, p0, Lfzd;->a:Lfzq;

    .line 15
    .line 16
    iget-object p1, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Luin;

    .line 23
    .line 24
    iget-object v0, p1, Luin;->g:Lyce;

    .line 25
    .line 26
    iget-object p0, p0, Lfzd;->b:Ljava/lang/Object;

    .line 27
    .line 28
    new-instance v1, Lkfv;

    .line 29
    .line 30
    const/4 v3, 0x0

    .line 31
    invoke-direct {v1, p1, p0, v2, v3}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 32
    .line 33
    .line 34
    invoke-interface {v0, v1}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    check-cast p1, Ljava/lang/Void;

    .line 40
    .line 41
    iget-object p1, p0, Lfzd;->a:Lfzq;

    .line 42
    .line 43
    iget-object p1, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 44
    .line 45
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Luin;

    .line 50
    .line 51
    iget-object p0, p0, Lfzd;->b:Ljava/lang/Object;

    .line 52
    .line 53
    new-instance v0, Lnsz;

    .line 54
    .line 55
    invoke-direct {v0, p1, p0, v2}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    iget-object p0, p1, Luin;->g:Lyce;

    .line 59
    .line 60
    invoke-static {v0, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    check-cast p1, Ljava/lang/Void;

    .line 66
    .line 67
    iget-object p1, p0, Lfzd;->a:Lfzq;

    .line 68
    .line 69
    iget-object p1, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 70
    .line 71
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    check-cast p1, Luin;

    .line 76
    .line 77
    sget-object v0, Lujt;->a:Lxin;

    .line 78
    .line 79
    iget-object p0, p0, Lfzd;->b:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Ljava/lang/String;

    .line 82
    .line 83
    invoke-virtual {p1, p0, v1}, Luin;->d(Ljava/lang/String;Z)Lycb;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    :goto_0
    return-object p0
.end method
