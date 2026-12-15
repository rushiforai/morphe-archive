.class public final Lhio;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lfzq;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhio;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhio;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lhip;I)V
    .locals 0

    .line 12
    iput p2, p0, Lhio;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lhio;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lhip;I[B)V
    .locals 0

    .line 13
    iput p2, p0, Lhio;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lhio;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Lycb;
    .locals 2

    .line 1
    iget v0, p0, Lhio;->$cid:I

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
    check-cast p1, Luhz;

    .line 9
    .line 10
    iget-object p0, p0, Lhio;->a:Ljava/lang/Object;

    .line 11
    .line 12
    move-object p1, p0

    .line 13
    check-cast p1, Lhip;

    .line 14
    .line 15
    iget-object p1, p1, Lhip;->i:Lfza;

    .line 16
    .line 17
    check-cast p0, Lhix;

    .line 18
    .line 19
    iget-object p0, p0, Lhix;->j:Ljava/lang/String;

    .line 20
    .line 21
    sget-object v0, Luhx;->e:Luhx;

    .line 22
    .line 23
    sget-object v1, Lukc;->a:Lukc;

    .line 24
    .line 25
    invoke-interface {p1, p0, v0, v1}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    check-cast p1, Ljava/lang/Void;

    .line 31
    .line 32
    sget-object p1, Lfzq;->d:Lxhg;

    .line 33
    .line 34
    iget-object p0, p0, Lhio;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Lfzq;

    .line 37
    .line 38
    iget-object p0, p0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 39
    .line 40
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Luin;

    .line 45
    .line 46
    iget-object p1, p0, Luin;->g:Lyce;

    .line 47
    .line 48
    new-instance v0, Lryv;

    .line 49
    .line 50
    const/16 v1, 0x8

    .line 51
    .line 52
    invoke-direct {v0, p0, v1}, Lryv;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-interface {p1, v0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    goto :goto_0

    .line 60
    :cond_1
    check-cast p1, Luiu;

    .line 61
    .line 62
    iget-object p0, p0, Lhio;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lhix;

    .line 65
    .line 66
    invoke-virtual {p0}, Lhix;->i()Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    :goto_0
    return-object p0
.end method
