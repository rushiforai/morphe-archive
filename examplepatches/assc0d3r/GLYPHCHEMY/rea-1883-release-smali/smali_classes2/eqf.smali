.class public final synthetic Leqf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;JI)V
    .locals 0

    .line 1
    iput p4, p0, Leqf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Leqf;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-wide p2, p0, Leqf;->a:J

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Leqf;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eq v0, v1, :cond_1

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    iget-wide v0, p0, Leqf;->a:J

    .line 16
    .line 17
    iget-object p0, p0, Leqf;->b:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast p0, Lkrx;

    .line 24
    .line 25
    iget-object p0, p0, Lkrx;->l:Lsmh;

    .line 26
    .line 27
    invoke-interface {p0, v0}, Lsmh;->fZ(Lj$/time/Duration;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object v0, p0, Leqf;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v0, Liqm;

    .line 34
    .line 35
    iget-wide v3, v0, Liqm;->b:J

    .line 36
    .line 37
    iget-wide v5, p0, Leqf;->a:J

    .line 38
    .line 39
    cmp-long p0, v3, v5

    .line 40
    .line 41
    if-nez p0, :cond_5

    .line 42
    .line 43
    iput-boolean v2, v0, Liqm;->c:Z

    .line 44
    .line 45
    iget-object p0, v0, Liqm;->a:Ljava/lang/Runnable;

    .line 46
    .line 47
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    iget-object v0, p0, Leqf;->b:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v0, Lvqp;

    .line 54
    .line 55
    iget-object v0, v0, Lvqp;->b:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast v0, Lfgp;

    .line 58
    .line 59
    iget-object v1, v0, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 60
    .line 61
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 62
    .line 63
    .line 64
    move-result-wide v3

    .line 65
    iget-wide v5, p0, Leqf;->a:J

    .line 66
    .line 67
    cmp-long p0, v3, v5

    .line 68
    .line 69
    const-string v1, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup$3"

    .line 70
    .line 71
    const-string v3, "finishTranscription"

    .line 72
    .line 73
    const-string v4, "SignboardPopup.java"

    .line 74
    .line 75
    if-eqz p0, :cond_2

    .line 76
    .line 77
    sget-object p0, Lfgp;->a:Lxhg;

    .line 78
    .line 79
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    check-cast p0, Lxhd;

    .line 84
    .line 85
    const/16 v0, 0x245

    .line 86
    .line 87
    invoke-interface {p0, v1, v3, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lxhd;

    .line 92
    .line 93
    const-string v0, "ignoring out of date results"

    .line 94
    .line 95
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_2
    invoke-virtual {v0}, Lfgp;->h()V

    .line 100
    .line 101
    .line 102
    sget-object p0, Lfgp;->a:Lxhg;

    .line 103
    .line 104
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    check-cast p0, Lxhd;

    .line 109
    .line 110
    const/16 v5, 0x249

    .line 111
    .line 112
    invoke-interface {p0, v1, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    check-cast p0, Lxhd;

    .line 117
    .line 118
    invoke-interface {p0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    iget-object p0, v0, Lfgp;->K:Lfhg;

    .line 122
    .line 123
    invoke-virtual {p0}, Lfhg;->c()V

    .line 124
    .line 125
    .line 126
    iget-object p0, v0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 127
    .line 128
    if-eqz p0, :cond_5

    .line 129
    .line 130
    invoke-virtual {p0, v2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d(I)V

    .line 131
    .line 132
    .line 133
    goto :goto_0

    .line 134
    :cond_3
    iget-wide v0, p0, Leqf;->a:J

    .line 135
    .line 136
    iget-object p0, p0, Leqf;->b:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast p0, Leqg;

    .line 139
    .line 140
    iget-object p0, p0, Leqg;->b:Lepj;

    .line 141
    .line 142
    invoke-interface {p0, v0, v1}, Lepj;->e(J)V

    .line 143
    .line 144
    .line 145
    goto :goto_0

    .line 146
    :cond_4
    iget-wide v0, p0, Leqf;->a:J

    .line 147
    .line 148
    iget-object p0, p0, Leqf;->b:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast p0, Leqg;

    .line 151
    .line 152
    iget-object p0, p0, Leqg;->b:Lepj;

    .line 153
    .line 154
    invoke-interface {p0, v0, v1}, Lepj;->d(J)V

    .line 155
    .line 156
    .line 157
    :cond_5
    :goto_0
    return-void
.end method
