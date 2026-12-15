.class final Lfzo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field final synthetic a:Ljava/lang/String;

.field final synthetic b:Luhx;

.field final synthetic c:I

.field final synthetic d:Ljava/util/List;

.field final synthetic e:Lfzp;


# direct methods
.method public constructor <init>(Lfzp;Ljava/lang/String;Luhx;ILjava/util/List;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfzo;->a:Ljava/lang/String;

    .line 2
    .line 3
    iput-object p3, p0, Lfzo;->b:Luhx;

    .line 4
    .line 5
    iput p4, p0, Lfzo;->c:I

    .line 6
    .line 7
    iput-object p5, p0, Lfzo;->d:Ljava/util/List;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lfzo;->e:Lfzp;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Lycb;
    .locals 8

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Lfzo;->e:Lfzp;

    .line 4
    .line 5
    iget-object p1, p1, Lfzp;->f:Lfzq;

    .line 6
    .line 7
    iget-object v0, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Luin;

    .line 14
    .line 15
    iget-object v2, p0, Lfzo;->a:Ljava/lang/String;

    .line 16
    .line 17
    iget-object v3, p0, Lfzo;->b:Luhx;

    .line 18
    .line 19
    invoke-virtual {v1, v2, v3}, Luin;->j(Ljava/lang/String;Luhx;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Luin;

    .line 27
    .line 28
    iget v1, p0, Lfzo;->c:I

    .line 29
    .line 30
    invoke-static {v2, v1}, Luld;->c(Ljava/lang/String;I)Luld;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    sget-object v4, Lukc;->a:Lukc;

    .line 35
    .line 36
    invoke-static {}, Lukh;->j()Lukg;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    const/4 v6, 0x2

    .line 41
    invoke-virtual {v5, v6}, Lukg;->d(I)V

    .line 42
    .line 43
    .line 44
    new-instance v6, Labyt;

    .line 45
    .line 46
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 47
    .line 48
    .line 49
    invoke-static {}, Luhz;->f()Luhy;

    .line 50
    .line 51
    .line 52
    move-result-object v7

    .line 53
    invoke-virtual {v7, v2}, Luhy;->e(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v7, v1}, Luhy;->f(I)V

    .line 57
    .line 58
    .line 59
    iget-object p0, p0, Lfzo;->d:Ljava/util/List;

    .line 60
    .line 61
    invoke-virtual {v7, p0}, Luhy;->c(Ljava/util/List;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v7}, Luhy;->a()Luhz;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    const-string v1, "manifest_instance"

    .line 69
    .line 70
    invoke-virtual {v6, v1, p0}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v6}, Labyt;->e()Lukc;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-virtual {v5, p0}, Lukg;->e(Lukc;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v5}, Lukg;->a()Lukh;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-virtual {v0, v3, p0}, Luin;->e(Luld;Lukh;)Lycb;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    new-instance v1, Luaw;

    .line 89
    .line 90
    const/16 v5, 0xb

    .line 91
    .line 92
    invoke-direct {v1, v0, v3, v4, v5}, Luaw;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    iget-object v0, v0, Luin;->g:Lyce;

    .line 96
    .line 97
    invoke-static {p0, v1, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    invoke-virtual {p1, p0, v2}, Lfzq;->x(Lycb;Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    return-object p0
.end method
