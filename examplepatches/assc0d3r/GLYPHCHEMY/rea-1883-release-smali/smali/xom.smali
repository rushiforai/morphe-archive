.class public final synthetic Lxom;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lxoq;

.field public final synthetic b:Lycb;


# direct methods
.method public synthetic constructor <init>(Lxoq;Lycb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxom;->a:Lxoq;

    .line 5
    .line 6
    iput-object p2, p0, Lxom;->b:Lycb;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 4

    .line 1
    check-cast p1, Ljava/lang/Exception;

    .line 2
    .line 3
    iget-object v0, p0, Lxom;->b:Lycb;

    .line 4
    .line 5
    invoke-interface {v0}, Lycb;->isCancelled()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_2

    .line 10
    .line 11
    iget-object p0, p0, Lxom;->a:Lxoq;

    .line 12
    .line 13
    iget-object v0, p0, Lxoq;->e:Lwsi;

    .line 14
    .line 15
    iget v1, p0, Lxoq;->h:I

    .line 16
    .line 17
    invoke-virtual {v0}, Lwsi;->c()Lj$/time/Duration;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget-object v0, p0, Lxoq;->c:Lxoj;

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lxoj;->a(I)Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-nez v2, :cond_0

    .line 31
    .line 32
    sget-object v0, Lxoj;->b:Lj$/time/Duration;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {v0, v1}, Lxoj;->a(I)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_1

    .line 40
    .line 41
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    sget-object v0, Lxoj;->b:Lj$/time/Duration;

    .line 45
    .line 46
    :goto_0
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 47
    .line 48
    .line 49
    move-result-wide v0

    .line 50
    const-wide/16 v2, 0x0

    .line 51
    .line 52
    cmp-long v2, v0, v2

    .line 53
    .line 54
    if-ltz v2, :cond_3

    .line 55
    .line 56
    iget-object v2, p0, Lxoq;->d:Lwrm;

    .line 57
    .line 58
    invoke-interface {v2, p1}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_3

    .line 63
    .line 64
    sget-object p1, Lujt;->a:Lxin;

    .line 65
    .line 66
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 67
    .line 68
    invoke-virtual {p0, v0, v1, p1}, Lxoq;->d(JLjava/util/concurrent/TimeUnit;)V

    .line 69
    .line 70
    .line 71
    sget-object p0, Lxoq;->a:Ljava/lang/Object;

    .line 72
    .line 73
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    :cond_2
    return-object v0

    .line 78
    :cond_3
    sget-object v0, Lujt;->a:Lxin;

    .line 79
    .line 80
    new-instance v0, Lxog;

    .line 81
    .line 82
    iget p0, p0, Lxoq;->h:I

    .line 83
    .line 84
    invoke-direct {v0, p1}, Lxog;-><init>(Ljava/lang/Exception;)V

    .line 85
    .line 86
    .line 87
    throw v0
.end method
