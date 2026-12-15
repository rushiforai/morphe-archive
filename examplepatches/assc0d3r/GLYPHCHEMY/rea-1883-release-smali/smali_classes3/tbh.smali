.class public final synthetic Ltbh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Ltbk;

.field public final synthetic b:J

.field public final synthetic c:Z

.field public final synthetic d:Lj$/util/Optional;


# direct methods
.method public synthetic constructor <init>(Ltbk;JZLj$/util/Optional;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltbh;->a:Ltbk;

    .line 5
    .line 6
    iput-wide p2, p0, Ltbh;->b:J

    .line 7
    .line 8
    iput-boolean p4, p0, Ltbh;->c:Z

    .line 9
    .line 10
    iput-object p5, p0, Ltbh;->d:Lj$/util/Optional;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget-wide v0, p0, Ltbh;->b:J

    .line 2
    .line 3
    iget-object v2, p0, Ltbh;->a:Ltbk;

    .line 4
    .line 5
    iget-object v3, v2, Ltbk;->d:Ljava/util/concurrent/atomic/AtomicLong;

    .line 6
    .line 7
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 8
    .line 9
    .line 10
    move-result-wide v3

    .line 11
    cmp-long v0, v0, v3

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Ltbh;->d:Lj$/util/Optional;

    .line 16
    .line 17
    iget-boolean p0, p0, Ltbh;->c:Z

    .line 18
    .line 19
    iget-object v1, v2, Ltbk;->a:Ltas;

    .line 20
    .line 21
    new-instance v3, Ltaj;

    .line 22
    .line 23
    const/4 v4, 0x0

    .line 24
    invoke-direct {v3, p0, v4}, Ltaj;-><init>(ZI)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1, v3}, Ltas;->j(Lacxs;)V

    .line 28
    .line 29
    .line 30
    const-string p0, "indicatorOverrideMessage"

    .line 31
    .line 32
    invoke-static {v0, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    new-instance p0, Ltak;

    .line 36
    .line 37
    const/16 v3, 0x8

    .line 38
    .line 39
    invoke-direct {p0, v0, v3}, Ltak;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1, p0}, Ltas;->j(Lacxs;)V

    .line 43
    .line 44
    .line 45
    sget-object p0, Letb;->a:Letb;

    .line 46
    .line 47
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    iget-object v0, v2, Ltbk;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 52
    .line 53
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lesv;

    .line 58
    .line 59
    invoke-virtual {p0}, Laawz;->O()V

    .line 60
    .line 61
    .line 62
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 63
    .line 64
    check-cast v1, Letb;

    .line 65
    .line 66
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    iput-object v0, v1, Letb;->c:Lesv;

    .line 70
    .line 71
    iget v0, v1, Letb;->b:I

    .line 72
    .line 73
    or-int/lit8 v0, v0, 0x2

    .line 74
    .line 75
    iput v0, v1, Letb;->b:I

    .line 76
    .line 77
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Letb;

    .line 82
    .line 83
    new-instance v0, Ltbq;

    .line 84
    .line 85
    sget-object v1, Lxed;->a:Lwyx;

    .line 86
    .line 87
    invoke-direct {v0, p0, v1}, Ltbq;-><init>(Letb;Ljava/util/List;)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v2, v0}, Ltbk;->k(Ltbq;)V

    .line 91
    .line 92
    .line 93
    :cond_0
    return-void
.end method
