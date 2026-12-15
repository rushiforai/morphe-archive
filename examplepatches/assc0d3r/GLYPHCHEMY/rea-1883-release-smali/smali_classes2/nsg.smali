.class public final synthetic Lnsg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lnsh;

.field public final synthetic b:Lorm;

.field public final synthetic c:Lorm;

.field public final synthetic d:Lorm;

.field public final synthetic e:Ljava/lang/String;

.field public final synthetic f:I

.field public final synthetic g:Z

.field public final synthetic h:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lnsh;Lorm;Lorm;Lorm;Ljava/lang/String;IZLjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnsg;->a:Lnsh;

    .line 5
    .line 6
    iput-object p2, p0, Lnsg;->b:Lorm;

    .line 7
    .line 8
    iput-object p3, p0, Lnsg;->c:Lorm;

    .line 9
    .line 10
    iput-object p4, p0, Lnsg;->d:Lorm;

    .line 11
    .line 12
    iput-object p5, p0, Lnsg;->e:Ljava/lang/String;

    .line 13
    .line 14
    iput p6, p0, Lnsg;->f:I

    .line 15
    .line 16
    iput-boolean p7, p0, Lnsg;->g:Z

    .line 17
    .line 18
    iput-object p8, p0, Lnsg;->h:Ljava/lang/String;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 8

    .line 1
    iget-object v0, p0, Lnsg;->b:Lorm;

    .line 2
    .line 3
    sget-object v1, Lxed;->a:Lwyx;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lwyx;

    .line 10
    .line 11
    iget-object v2, p0, Lnsg;->c:Lorm;

    .line 12
    .line 13
    invoke-virtual {v2, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Lwyx;

    .line 18
    .line 19
    iget-object v3, p0, Lnsg;->d:Lorm;

    .line 20
    .line 21
    invoke-virtual {v3, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lwyx;

    .line 26
    .line 27
    new-instance v3, Lwys;

    .line 28
    .line 29
    const/4 v4, 0x4

    .line 30
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    .line 31
    .line 32
    .line 33
    new-instance v4, Ljam;

    .line 34
    .line 35
    iget-object v5, p0, Lnsg;->a:Lnsh;

    .line 36
    .line 37
    iget-object v6, p0, Lnsg;->e:Ljava/lang/String;

    .line 38
    .line 39
    const/4 v7, 0x3

    .line 40
    invoke-direct {v4, v5, v6, v7}, Ljam;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    const v5, 0x7fffffff

    .line 44
    .line 45
    .line 46
    invoke-static {v0, v4, v5}, Lnsh;->f(Lwyx;Ljava/util/function/Function;I)Lwyx;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    invoke-virtual {v3, v4}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 51
    .line 52
    .line 53
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    new-instance v6, Lndx;

    .line 58
    .line 59
    const/4 v7, 0x2

    .line 60
    invoke-direct {v6, v0, v7}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v2, v6}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 68
    .line 69
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Lwyx;

    .line 74
    .line 75
    new-instance v6, Lmrx;

    .line 76
    .line 77
    const/16 v7, 0xc

    .line 78
    .line 79
    invoke-direct {v6, v7}, Lmrx;-><init>(I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v4}, Lwyx;->size()I

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    iget v7, p0, Lnsg;->f:I

    .line 87
    .line 88
    sub-int/2addr v7, v4

    .line 89
    const/4 v4, 0x0

    .line 90
    invoke-static {v4, v7}, Ljava/lang/Math;->max(II)I

    .line 91
    .line 92
    .line 93
    move-result v4

    .line 94
    invoke-static {v0, v6, v4}, Lnsh;->f(Lwyx;Ljava/util/function/Function;I)Lwyx;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-virtual {v3, v0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    if-nez v0, :cond_0

    .line 106
    .line 107
    iget-boolean v0, p0, Lnsg;->g:Z

    .line 108
    .line 109
    if-eqz v0, :cond_0

    .line 110
    .line 111
    sget-object v0, Lnwx;->a:Lnwx;

    .line 112
    .line 113
    invoke-virtual {v3, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    :cond_0
    iget-object p0, p0, Lnsg;->h:Ljava/lang/String;

    .line 117
    .line 118
    new-instance v0, Lmon;

    .line 119
    .line 120
    const/4 v4, 0x5

    .line 121
    invoke-direct {v0, p0, v4}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 122
    .line 123
    .line 124
    invoke-static {v1, v0, v5}, Lnsh;->f(Lwyx;Ljava/util/function/Function;I)Lwyx;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    invoke-virtual {v3, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    new-instance v0, Lnuz;

    .line 140
    .line 141
    const/4 v1, 0x1

    .line 142
    invoke-direct {v0, v1}, Lnuz;-><init>(I)V

    .line 143
    .line 144
    .line 145
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    new-instance v0, Lmrx;

    .line 150
    .line 151
    const/16 v1, 0xd

    .line 152
    .line 153
    invoke-direct {v0, v1}, Lmrx;-><init>(I)V

    .line 154
    .line 155
    .line 156
    invoke-static {v0}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    check-cast p0, Lwyx;

    .line 169
    .line 170
    return-object p0
.end method
