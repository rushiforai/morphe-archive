.class public final Lkpt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# instance fields
.field private final synthetic $cid:I

.field private final a:Lfyq;


# direct methods
.method public constructor <init>(Lfyq;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkpt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkpt;->a:Lfyq;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Luhz;Lukc;Lucn;)Luhw;
    .locals 2

    .line 1
    iget p2, p0, Lkpt;->$cid:I

    .line 2
    .line 3
    const/4 p3, 0x2

    .line 4
    const/4 v0, 0x0

    .line 5
    if-eqz p2, :cond_1

    .line 6
    .line 7
    invoke-static {}, Luhw;->e()Luhv;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lwyx;

    .line 16
    .line 17
    invoke-virtual {p1, v0}, Lwyx;->E(I)Lxfp;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lulo;

    .line 32
    .line 33
    invoke-static {}, Luls;->g()Lulr;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {v1, v0}, Lulr;->f(Lulo;)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Lkpt;->a:Lfyq;

    .line 41
    .line 42
    invoke-interface {v0}, Lfyq;->a()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    invoke-virtual {v1, v0}, Lulr;->g(I)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v1, p3}, Lulr;->d(I)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v1}, Lulr;->a()Luls;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-virtual {p2, v0}, Luhv;->c(Luls;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    invoke-virtual {p2}, Luhv;->a()Luhw;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    goto :goto_2

    .line 65
    :cond_1
    invoke-static {}, Luhw;->e()Luhv;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    check-cast p1, Lwyx;

    .line 74
    .line 75
    invoke-virtual {p1, v0}, Lwyx;->E(I)Lxfp;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    if-eqz v0, :cond_2

    .line 84
    .line 85
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    check-cast v0, Lulo;

    .line 90
    .line 91
    invoke-static {}, Luls;->g()Lulr;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    invoke-virtual {v1, v0}, Lulr;->f(Lulo;)V

    .line 96
    .line 97
    .line 98
    iget-object v0, p0, Lkpt;->a:Lfyq;

    .line 99
    .line 100
    invoke-interface {v0}, Lfyq;->a()Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    invoke-virtual {v1, v0}, Lulr;->g(I)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v1, p3}, Lulr;->d(I)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v1}, Lulr;->a()Luls;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    invoke-virtual {p2, v0}, Luhv;->c(Luls;)V

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_2
    invoke-virtual {p2}, Luhv;->a()Luhw;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    :goto_2
    return-object p0
.end method
