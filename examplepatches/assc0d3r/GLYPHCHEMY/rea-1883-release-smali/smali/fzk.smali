.class final Lfzk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/String;

.field final synthetic b:Lfzq;


# direct methods
.method public constructor <init>(Lfzq;Ljava/lang/String;I)V
    .locals 0

    .line 14
    iput p3, p0, Lfzk;->$cid:I

    iput-object p2, p0, Lfzk;->a:Ljava/lang/String;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfzk;->b:Lfzq;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lfzq;Ljava/lang/String;I[B)V
    .locals 0

    .line 1
    iput p3, p0, Lfzk;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lfzk;->a:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lfzk;->b:Lfzq;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Lycb;
    .locals 3

    .line 1
    iget v0, p0, Lfzk;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ljava/lang/Void;

    .line 6
    .line 7
    sget-object p1, Lfzq;->d:Lxhg;

    .line 8
    .line 9
    iget-object p1, p0, Lfzk;->b:Lfzq;

    .line 10
    .line 11
    iget-object p1, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Luin;

    .line 18
    .line 19
    iget-object v0, p1, Luin;->g:Lyce;

    .line 20
    .line 21
    iget-object p0, p0, Lfzk;->a:Ljava/lang/String;

    .line 22
    .line 23
    new-instance v1, Lgbc;

    .line 24
    .line 25
    const/16 v2, 0xa

    .line 26
    .line 27
    invoke-direct {v1, p1, p0, v2}, Lgbc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-interface {v0, v1}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    check-cast p1, Ljava/lang/Void;

    .line 36
    .line 37
    iget-object p1, p0, Lfzk;->b:Lfzq;

    .line 38
    .line 39
    iget-object p1, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 40
    .line 41
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Luin;

    .line 46
    .line 47
    invoke-virtual {p1}, Luin;->i()V

    .line 48
    .line 49
    .line 50
    iget-object v0, p1, Luin;->i:Lume;

    .line 51
    .line 52
    iget-object p0, p0, Lfzk;->a:Ljava/lang/String;

    .line 53
    .line 54
    invoke-interface {v0, p0}, Lume;->a(Ljava/lang/String;)I

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    const-string v1, "getSyncVersion"

    .line 59
    .line 60
    invoke-virtual {p1, p0, v0, v1}, Luin;->a(Ljava/lang/String;ILjava/lang/String;)Luhz;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    if-nez p0, :cond_1

    .line 65
    .line 66
    const/4 v0, -0x1

    .line 67
    :cond_1
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    new-instance p1, Lybx;

    .line 72
    .line 73
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    move-object p0, p1

    .line 77
    :goto_0
    return-object p0
.end method
