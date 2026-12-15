.class final Lgnt;
.super Lgjx;
.source "PG"


# instance fields
.field final synthetic a:Lgnv;


# direct methods
.method public constructor <init>(Lgnv;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgnt;->a:Lgnv;

    .line 5
    .line 6
    invoke-direct {p0}, Lgjx;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Z)V
    .locals 6

    .line 1
    iget-object p0, p0, Lgnt;->a:Lgnv;

    .line 2
    .line 3
    iget-boolean v0, p0, Lgnv;->c:Z

    .line 4
    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    sget-object p1, Lxqi;->y:Lxqi;

    .line 10
    .line 11
    iget-object v0, p0, Lgnv;->n:Lgoa;

    .line 12
    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    new-instance v1, Lfmk;

    .line 16
    .line 17
    const/16 v2, 0x14

    .line 18
    .line 19
    invoke-direct {v1, p0, p1, v2}, Lfmk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    iget-object p0, v0, Lgoa;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-nez p1, :cond_2

    .line 29
    .line 30
    const/4 p1, 0x0

    .line 31
    iput-boolean p1, v0, Lgoa;->d:Z

    .line 32
    .line 33
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    const-string v3, "emojify_icon"

    .line 38
    .line 39
    invoke-virtual {v2, v3}, Lmuy;->l(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    const v3, 0x7f0805ea

    .line 43
    .line 44
    .line 45
    invoke-virtual {v2, v3}, Lmuy;->i(I)V

    .line 46
    .line 47
    .line 48
    sget-boolean v3, Lmqs;->a:Z

    .line 49
    .line 50
    const/4 v4, 0x1

    .line 51
    if-eq v4, v3, :cond_0

    .line 52
    .line 53
    const v3, 0x7f140327

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    const v3, 0x7f140812

    .line 58
    .line 59
    .line 60
    :goto_0
    invoke-virtual {v2, v3}, Lmuy;->h(I)V

    .line 61
    .line 62
    .line 63
    iget-object v3, v0, Lgoa;->a:Ljava/lang/Runnable;

    .line 64
    .line 65
    invoke-virtual {v2, v3}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 66
    .line 67
    .line 68
    iget-object v3, v0, Lgoa;->b:Lgoc;

    .line 69
    .line 70
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    new-instance v5, Lgnx;

    .line 74
    .line 75
    invoke-direct {v5, v3, p1}, Lgnx;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    iput-object v5, v2, Lmuy;->g:Lmvb;

    .line 79
    .line 80
    new-instance v3, Lgny;

    .line 81
    .line 82
    invoke-direct {v3, v0, p1}, Lgny;-><init>(Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    iput-object v3, v2, Lmuy;->h:Lmva;

    .line 86
    .line 87
    new-instance v3, Lknr;

    .line 88
    .line 89
    invoke-direct {v3, v0, v1, v4}, Lknr;-><init>(Lgoa;Ljava/lang/Runnable;I)V

    .line 90
    .line 91
    .line 92
    iput-object v3, v2, Lmuy;->i:Lmvc;

    .line 93
    .line 94
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    new-instance v1, Lgnz;

    .line 98
    .line 99
    invoke-direct {v1, p0, p1}, Lgnz;-><init>(Ljava/lang/Object;I)V

    .line 100
    .line 101
    .line 102
    iput-object v1, v2, Lmuy;->k:Lmux;

    .line 103
    .line 104
    const p0, 0x7f0e00eb

    .line 105
    .line 106
    .line 107
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    const-string p1, "layout"

    .line 112
    .line 113
    invoke-virtual {v2, p1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v2}, Lmuy;->a()Lmvd;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    iput-object p0, v0, Lgoa;->e:Lmvd;

    .line 121
    .line 122
    const p0, 0x7f0b04ff

    .line 123
    .line 124
    .line 125
    iget-object p1, v0, Lgoa;->e:Lmvd;

    .line 126
    .line 127
    invoke-static {p0, p1}, Lmvp;->d(ILmvd;)V

    .line 128
    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_1
    iget p1, p0, Lgnv;->m:I

    .line 132
    .line 133
    const/4 v0, 0x2

    .line 134
    if-eq p1, v0, :cond_2

    .line 135
    .line 136
    sget-object p1, Lxqi;->z:Lxqi;

    .line 137
    .line 138
    invoke-virtual {p0, p1}, Lgnv;->e(Lxqi;)V

    .line 139
    .line 140
    .line 141
    :cond_2
    :goto_1
    return-void
.end method
