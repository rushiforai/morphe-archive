.class public final Lmps;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lefl;Lbdi;Ljava/lang/Runnable;I)V
    .locals 0

    .line 1
    iput p4, p0, Lmps;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lmps;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lmps;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lmps;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Llhc;Lycb;Lsl;I)V
    .locals 0

    .line 17
    iput p4, p0, Lmps;->$cid:I

    iput-object p1, p0, Lmps;->a:Ljava/lang/Object;

    iput-object p2, p0, Lmps;->b:Ljava/lang/Object;

    iput-object p3, p0, Lmps;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lorm;Ljava/util/logging/Level;Ljava/lang/String;[Ljava/lang/Object;I)V
    .locals 0

    .line 18
    iput p5, p0, Lmps;->$cid:I

    iput-object p2, p0, Lmps;->a:Ljava/lang/Object;

    iput-object p3, p0, Lmps;->c:Ljava/lang/Object;

    iput-object p4, p0, Lmps;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lqib;Lttt;Ljava/lang/String;I)V
    .locals 0

    .line 16
    iput p4, p0, Lmps;->$cid:I

    iput-object p1, p0, Lmps;->c:Ljava/lang/Object;

    iput-object p2, p0, Lmps;->a:Ljava/lang/Object;

    iput-object p3, p0, Lmps;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 8

    .line 1
    iget v0, p0, Lmps;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_7

    .line 10
    .line 11
    instance-of v0, p1, Llcp;

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lmps;->c:Ljava/lang/Object;

    .line 16
    .line 17
    sget-object v1, Lttt;->n:Lttt;

    .line 18
    .line 19
    invoke-interface {v0, v1}, Lqib;->c(Lqif;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    sget-object v0, Ltts;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Lxhd;

    .line 29
    .line 30
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Lxhd;

    .line 35
    .line 36
    const/16 v0, 0x2f

    .line 37
    .line 38
    const-string v1, "WorkProfileTimerProcessor.java"

    .line 39
    .line 40
    const-string v2, "com/google/android/libraries/inputmethod/workprofile/WorkProfileTimerProcessor$1"

    .line 41
    .line 42
    const-string v3, "onFailure"

    .line 43
    .line 44
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Lxhd;

    .line 49
    .line 50
    iget-object v0, p0, Lmps;->a:Ljava/lang/Object;

    .line 51
    .line 52
    iget-object p0, p0, Lmps;->b:Ljava/lang/Object;

    .line 53
    .line 54
    const-string v1, "%s failed: %s"

    .line 55
    .line 56
    invoke-interface {p1, v1, v0, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_1
    instance-of v0, p1, Lepg;

    .line 61
    .line 62
    if-eqz v0, :cond_2

    .line 63
    .line 64
    iget-object v0, p0, Lmps;->c:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v0, Lbdi;

    .line 67
    .line 68
    invoke-virtual {v0, p1}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_2
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 73
    .line 74
    iget-object v1, p0, Lmps;->c:Ljava/lang/Object;

    .line 75
    .line 76
    if-eqz v0, :cond_3

    .line 77
    .line 78
    new-instance v2, Lepg;

    .line 79
    .line 80
    const-string v5, "Operation was cancelled."

    .line 81
    .line 82
    const/4 v7, 0x0

    .line 83
    const/4 v3, 0x4

    .line 84
    const/4 v4, 0x7

    .line 85
    move-object v6, p1

    .line 86
    invoke-direct/range {v2 .. v7}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 87
    .line 88
    .line 89
    check-cast v1, Lbdi;

    .line 90
    .line 91
    invoke-virtual {v1, v2}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_3
    move-object v6, p1

    .line 96
    new-instance v2, Lepg;

    .line 97
    .line 98
    const-string v5, "AiCore request could not be completed."

    .line 99
    .line 100
    const/4 v7, 0x0

    .line 101
    const/4 v3, 0x4

    .line 102
    const/4 v4, 0x0

    .line 103
    invoke-direct/range {v2 .. v7}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 104
    .line 105
    .line 106
    check-cast v1, Lbdi;

    .line 107
    .line 108
    invoke-virtual {v1, v2}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 109
    .line 110
    .line 111
    :goto_0
    iget-object p1, p0, Lmps;->a:Ljava/lang/Object;

    .line 112
    .line 113
    iget-object p0, p0, Lmps;->b:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast p1, Lefl;

    .line 116
    .line 117
    invoke-virtual {p1, p0}, Lefl;->e(Ljava/lang/Runnable;)V

    .line 118
    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_4
    move-object v6, p1

    .line 122
    iget-object p1, p0, Lmps;->b:Ljava/lang/Object;

    .line 123
    .line 124
    invoke-interface {p1}, Lycb;->isCancelled()Z

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    if-eqz p1, :cond_5

    .line 129
    .line 130
    iget-object p0, p0, Lmps;->c:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast p0, Lsl;

    .line 133
    .line 134
    invoke-virtual {p0}, Lsl;->m()V

    .line 135
    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_5
    instance-of p1, v6, Ljava/lang/Exception;

    .line 139
    .line 140
    iget-object p0, p0, Lmps;->a:Ljava/lang/Object;

    .line 141
    .line 142
    if-eqz p1, :cond_6

    .line 143
    .line 144
    move-object p1, v6

    .line 145
    check-cast p1, Ljava/lang/Exception;

    .line 146
    .line 147
    check-cast p0, Llhc;

    .line 148
    .line 149
    invoke-virtual {p0, p1}, Llhc;->j(Ljava/lang/Exception;)V

    .line 150
    .line 151
    .line 152
    goto :goto_1

    .line 153
    :cond_6
    new-instance p1, Ljava/util/concurrent/ExecutionException;

    .line 154
    .line 155
    invoke-direct {p1, v6}, Ljava/util/concurrent/ExecutionException;-><init>(Ljava/lang/Throwable;)V

    .line 156
    .line 157
    .line 158
    check-cast p0, Llhc;

    .line 159
    .line 160
    invoke-virtual {p0, p1}, Llhc;->j(Ljava/lang/Exception;)V

    .line 161
    .line 162
    .line 163
    :cond_7
    :goto_1
    return-void
.end method

.method public final b(Ljava/lang/Object;)V
    .locals 4

    .line 1
    iget v0, p0, Lmps;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 p1, 0x2

    .line 9
    if-eq v0, p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lmps;->c:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-interface {p0}, Lqib;->b()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object p1, p0, Lmps;->a:Ljava/lang/Object;

    .line 18
    .line 19
    sget-object v0, Lorm;->a:Lxhg;

    .line 20
    .line 21
    check-cast p1, Ljava/util/logging/Level;

    .line 22
    .line 23
    invoke-virtual {v0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    const/16 v0, 0x217

    .line 28
    .line 29
    const-string v1, "FluentFuture.java"

    .line 30
    .line 31
    const-string v2, "com/google/android/libraries/inputmethod/future/FluentFuture$3"

    .line 32
    .line 33
    const-string v3, "onSuccess"

    .line 34
    .line 35
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Lxhd;

    .line 40
    .line 41
    iget-object v0, p0, Lmps;->b:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object p0, p0, Lmps;->c:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Ljava/lang/String;

    .line 46
    .line 47
    check-cast v0, [Ljava/lang/Object;

    .line 48
    .line 49
    invoke-interface {p1, p0, v0}, Lxhd;->W(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    iget-object v0, p0, Lmps;->c:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast v0, Lbdi;

    .line 56
    .line 57
    invoke-virtual {v0, p1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    iget-object p1, p0, Lmps;->b:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object p0, p0, Lmps;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lefl;

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Lefl;->e(Ljava/lang/Runnable;)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_2
    iget-object p0, p0, Lmps;->a:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast p0, Llhc;

    .line 73
    .line 74
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast p0, Lmgy;

    .line 77
    .line 78
    invoke-virtual {p0, p1}, Lmgy;->q(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    :goto_0
    return-void
.end method
