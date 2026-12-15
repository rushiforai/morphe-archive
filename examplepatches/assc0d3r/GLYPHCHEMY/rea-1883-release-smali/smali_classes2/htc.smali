.class public final Lhtc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lhtf;

.field final synthetic b:Lycd;

.field final synthetic c:Lycb;

.field final synthetic d:Ljava/lang/CharSequence;

.field final synthetic e:Ljava/lang/CharSequence;

.field final synthetic f:Lrco;

.field final synthetic g:Lovu;

.field final synthetic h:Ljava/util/concurrent/atomic/AtomicBoolean;

.field final synthetic i:Lqib;


# direct methods
.method public constructor <init>(Lhtf;Lycd;Lycb;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lrco;Lovu;Ljava/util/concurrent/atomic/AtomicBoolean;Lqib;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhtc;->a:Lhtf;

    .line 2
    .line 3
    iput-object p2, p0, Lhtc;->b:Lycd;

    .line 4
    .line 5
    iput-object p3, p0, Lhtc;->c:Lycb;

    .line 6
    .line 7
    iput-object p4, p0, Lhtc;->d:Ljava/lang/CharSequence;

    .line 8
    .line 9
    iput-object p5, p0, Lhtc;->e:Ljava/lang/CharSequence;

    .line 10
    .line 11
    iput-object p6, p0, Lhtc;->f:Lrco;

    .line 12
    .line 13
    iput-object p7, p0, Lhtc;->g:Lovu;

    .line 14
    .line 15
    iput-object p8, p0, Lhtc;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 16
    .line 17
    iput-object p9, p0, Lhtc;->i:Lqib;

    .line 18
    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 20
    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 6

    .line 1
    const-string v0, "throwable"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lhtc;->a:Lhtf;

    .line 7
    .line 8
    iget-object v1, p0, Lhtc;->b:Lycd;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lhtf;->b(Lycb;)V

    .line 11
    .line 12
    .line 13
    iget-object v1, p0, Lhtc;->c:Lycb;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lhtf;->d(Lycb;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_5

    .line 20
    .line 21
    invoke-static {v0}, Lhtf;->e(Lhtf;)V

    .line 22
    .line 23
    .line 24
    new-instance v1, Lhro;

    .line 25
    .line 26
    const/16 v2, 0x10

    .line 27
    .line 28
    invoke-direct {v1, v2}, Lhro;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 32
    .line 33
    .line 34
    sget-object v1, Lhtf;->a:Lxhg;

    .line 35
    .line 36
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Lxhd;

    .line 41
    .line 42
    invoke-interface {v1, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    const/16 v2, 0x131

    .line 47
    .line 48
    const-string v3, "WritingToolsStyleRequestController.kt"

    .line 49
    .line 50
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsStyleRequestController$attachResponseCallbacks$<anonymous>"

    .line 51
    .line 52
    const-string v5, "onFailure"

    .line 53
    .line 54
    invoke-interface {v1, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Lxhd;

    .line 59
    .line 60
    const-string v2, "Failed to get result from llm."

    .line 61
    .line 62
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    if-eqz p1, :cond_4

    .line 66
    .line 67
    instance-of v1, p1, Ljava/util/concurrent/TimeoutException;

    .line 68
    .line 69
    if-eqz v1, :cond_0

    .line 70
    .line 71
    sget-object p1, Lovw;->e:Lovw;

    .line 72
    .line 73
    invoke-virtual {v0, p1}, Lhtf;->c(Lovw;)V

    .line 74
    .line 75
    .line 76
    iget-object v1, v0, Lhtf;->h:Lacjv;

    .line 77
    .line 78
    invoke-virtual {v1, p1}, Lacjv;->ae(Lovw;)V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_0
    instance-of p1, p1, Ljava/util/concurrent/CancellationException;

    .line 83
    .line 84
    if-eqz p1, :cond_4

    .line 85
    .line 86
    iget-object p1, v0, Lhtf;->h:Lacjv;

    .line 87
    .line 88
    invoke-virtual {p1}, Lacjv;->af()Z

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    if-nez v1, :cond_3

    .line 93
    .line 94
    iget-boolean v1, v0, Lhtf;->d:Z

    .line 95
    .line 96
    if-nez v1, :cond_3

    .line 97
    .line 98
    iget-object v1, p0, Lhtc;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 99
    .line 100
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    if-nez v1, :cond_1

    .line 105
    .line 106
    iget-object p1, p0, Lhtc;->i:Lqib;

    .line 107
    .line 108
    sget-object v1, Lhxk;->b:Lhxk;

    .line 109
    .line 110
    invoke-interface {p1, v1}, Lqib;->c(Lqif;)V

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_1
    iget-object p1, p1, Lacjv;->a:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast p1, Lhsn;

    .line 117
    .line 118
    iget-object p1, p1, Lhsn;->G:Lhrk;

    .line 119
    .line 120
    if-eqz p1, :cond_2

    .line 121
    .line 122
    iget-object p1, p1, Lhrk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 123
    .line 124
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    if-eqz p1, :cond_2

    .line 129
    .line 130
    iget-object p1, p0, Lhtc;->i:Lqib;

    .line 131
    .line 132
    invoke-interface {p1}, Lqib;->b()V

    .line 133
    .line 134
    .line 135
    goto :goto_0

    .line 136
    :cond_2
    iget-object p1, p0, Lhtc;->i:Lqib;

    .line 137
    .line 138
    sget-object v1, Lhxk;->c:Lhxk;

    .line 139
    .line 140
    invoke-interface {p1, v1}, Lqib;->c(Lqif;)V

    .line 141
    .line 142
    .line 143
    :goto_0
    sget-object p1, Lovw;->d:Lovw;

    .line 144
    .line 145
    invoke-virtual {v0, p1}, Lhtf;->c(Lovw;)V

    .line 146
    .line 147
    .line 148
    goto :goto_1

    .line 149
    :cond_3
    sget-object p1, Lovw;->u:Lovw;

    .line 150
    .line 151
    invoke-virtual {v0, p1}, Lhtf;->c(Lovw;)V

    .line 152
    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_4
    sget-object p1, Lovw;->f:Lovw;

    .line 156
    .line 157
    invoke-virtual {v0, p1}, Lhtf;->c(Lovw;)V

    .line 158
    .line 159
    .line 160
    iget-object v1, v0, Lhtf;->h:Lacjv;

    .line 161
    .line 162
    invoke-virtual {v1, p1}, Lacjv;->ae(Lovw;)V

    .line 163
    .line 164
    .line 165
    :goto_1
    iget-object p1, v0, Lhtf;->b:Lqhw;

    .line 166
    .line 167
    iget-object v1, p0, Lhtc;->f:Lrco;

    .line 168
    .line 169
    iget-object v0, v0, Lhtf;->c:Lovw;

    .line 170
    .line 171
    iget-object p0, p0, Lhtc;->g:Lovu;

    .line 172
    .line 173
    iget-object v1, v1, Lrco;->a:Lxtw;

    .line 174
    .line 175
    invoke-static {p1, v1, v0, p0}, Lhsu;->a(Lqhw;Lxtw;Lovw;Lovu;)V

    .line 176
    .line 177
    .line 178
    :cond_5
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 5

    .line 1
    check-cast p1, Lwyx;

    .line 2
    .line 3
    const-string v0, "results"

    .line 4
    .line 5
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lhtc;->a:Lhtf;

    .line 9
    .line 10
    iget-object v1, p0, Lhtc;->b:Lycd;

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lhtf;->b(Lycb;)V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Lhtc;->c:Lycb;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Lhtf;->d(Lycb;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_4

    .line 22
    .line 23
    invoke-static {v0}, Lhtf;->e(Lhtf;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1}, Lwyx;->size()I

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    const/4 v2, 0x1

    .line 31
    const/4 v3, 0x0

    .line 32
    if-ne v1, v2, :cond_0

    .line 33
    .line 34
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Lovv;

    .line 39
    .line 40
    iget-object v1, v1, Lovv;->h:Lovw;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    sget-object v1, Lovw;->a:Lovw;

    .line 44
    .line 45
    :goto_0
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    if-nez v2, :cond_1

    .line 50
    .line 51
    sget-object v2, Lovw;->a:Lovw;

    .line 52
    .line 53
    if-ne v1, v2, :cond_1

    .line 54
    .line 55
    invoke-virtual {p1}, Lwyx;->size()I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    :cond_1
    new-instance v2, Lgcd;

    .line 60
    .line 61
    const/4 v4, 0x6

    .line 62
    invoke-direct {v2, v3, v4}, Lgcd;-><init>(II)V

    .line 63
    .line 64
    .line 65
    invoke-static {v2}, Lipw;->c(Ljava/util/function/Function;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-eqz v2, :cond_2

    .line 73
    .line 74
    sget-object p0, Lovw;->b:Lovw;

    .line 75
    .line 76
    invoke-virtual {v0, p0}, Lhtf;->c(Lovw;)V

    .line 77
    .line 78
    .line 79
    iget-object p1, v0, Lhtf;->h:Lacjv;

    .line 80
    .line 81
    invoke-virtual {p1, p0}, Lacjv;->ad(Lovw;)V

    .line 82
    .line 83
    .line 84
    goto :goto_2

    .line 85
    :cond_2
    sget-object v2, Lovw;->a:Lovw;

    .line 86
    .line 87
    if-eq v1, v2, :cond_3

    .line 88
    .line 89
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v0, v1}, Lhtf;->c(Lovw;)V

    .line 93
    .line 94
    .line 95
    iget-object v2, v0, Lhtf;->h:Lacjv;

    .line 96
    .line 97
    invoke-virtual {v2, v1}, Lacjv;->ad(Lovw;)V

    .line 98
    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_3
    invoke-virtual {v0, v2}, Lhtf;->c(Lovw;)V

    .line 102
    .line 103
    .line 104
    iget-object v1, v0, Lhtf;->h:Lacjv;

    .line 105
    .line 106
    iget-object v2, p0, Lhtc;->d:Ljava/lang/CharSequence;

    .line 107
    .line 108
    iget-object v3, p0, Lhtc;->e:Ljava/lang/CharSequence;

    .line 109
    .line 110
    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast v1, Lhsn;

    .line 113
    .line 114
    invoke-virtual {v1, p1, v2, v3}, Lhsn;->s(Ljava/util/List;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v1}, Lhsn;->f()Lovu;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    iput-object v2, v1, Lhsn;->m:Lovu;

    .line 122
    .line 123
    :goto_1
    iget-object v1, v0, Lhtf;->b:Lqhw;

    .line 124
    .line 125
    iget-object v2, p0, Lhtc;->f:Lrco;

    .line 126
    .line 127
    iget-object v0, v0, Lhtf;->c:Lovw;

    .line 128
    .line 129
    iget-object p0, p0, Lhtc;->g:Lovu;

    .line 130
    .line 131
    iget-object v2, v2, Lrco;->a:Lxtw;

    .line 132
    .line 133
    invoke-static {v1, v2, v0, p0, p1}, Lhsu;->b(Lqhw;Lxtw;Lovw;Lovu;Ljava/util/List;)V

    .line 134
    .line 135
    .line 136
    :cond_4
    :goto_2
    return-void
.end method
