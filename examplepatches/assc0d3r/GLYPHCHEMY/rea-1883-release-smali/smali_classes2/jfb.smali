.class public final synthetic Ljfb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljfb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljfb;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Ljfb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    if-eq v0, v2, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Ljfb;->a:Ljava/lang/Object;

    .line 10
    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    check-cast p0, Lkze;

    .line 14
    .line 15
    iget-object p0, p0, Lkze;->b:Laaxu;

    .line 16
    .line 17
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_1

    .line 22
    :cond_0
    check-cast p0, Ljff;

    .line 23
    .line 24
    invoke-virtual {p0}, Ljff;->h()Ljfa;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_1

    .line 29
    :cond_1
    iget-object p0, p0, Ljfb;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Licl;

    .line 32
    .line 33
    iget-object p0, p0, Licl;->f:Ljava/lang/String;

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_2
    iget-object p0, p0, Ljfb;->a:Ljava/lang/Object;

    .line 37
    .line 38
    move-object v0, p0

    .line 39
    check-cast v0, Ljff;

    .line 40
    .line 41
    invoke-virtual {v0}, Ljff;->i()Lj$/util/Optional;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    new-instance v3, Lici;

    .line 46
    .line 47
    const/4 v4, 0x3

    .line 48
    invoke-direct {v3, p0, v4}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    if-ne v2, v4, :cond_4

    .line 56
    .line 57
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    iget-object v3, v3, Lici;->a:Ljava/lang/Object;

    .line 62
    .line 63
    sget-object v4, Lgoj;->p:Lomh;

    .line 64
    .line 65
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    check-cast v4, Ljava/lang/Boolean;

    .line 70
    .line 71
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    if-eqz v4, :cond_3

    .line 76
    .line 77
    new-instance v4, Ljft;

    .line 78
    .line 79
    check-cast v3, Ljff;

    .line 80
    .line 81
    invoke-virtual {v3}, Ljff;->h()Ljfa;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    iget-object v3, v3, Ljff;->d:Ljava/util/concurrent/Executor;

    .line 86
    .line 87
    invoke-direct {v4, v0, v5, v3}, Ljft;-><init>(Ljfa;Ljfa;Ljava/util/concurrent/Executor;)V

    .line 88
    .line 89
    .line 90
    move-object v0, v4

    .line 91
    :cond_3
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    :cond_4
    new-instance v3, Ljfb;

    .line 96
    .line 97
    invoke-direct {v3, p0, v1}, Ljfb;-><init>(Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 101
    .line 102
    .line 103
    move-result p0

    .line 104
    if-eq v2, p0, :cond_5

    .line 105
    .line 106
    iget-object p0, v3, Ljfb;->a:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast p0, Ljff;

    .line 109
    .line 110
    invoke-virtual {p0}, Ljff;->h()Ljfa;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    goto :goto_0

    .line 115
    :cond_5
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    :goto_0
    check-cast p0, Ljfa;

    .line 120
    .line 121
    :goto_1
    return-object p0
.end method
