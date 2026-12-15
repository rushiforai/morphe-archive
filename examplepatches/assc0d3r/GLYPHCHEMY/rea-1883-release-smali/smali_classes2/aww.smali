.class public final synthetic Laww;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Laww;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget p0, p0, Laww;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0x89

    .line 4
    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    :pswitch_0
    return-void

    .line 9
    :pswitch_1
    sget-object p0, Ljba;->a:Lomh;

    .line 10
    .line 11
    return-void

    .line 12
    :pswitch_2
    sget-object p0, Lipk;->a:Lipk;

    .line 13
    .line 14
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    iget-wide v2, p0, Lipk;->c:J

    .line 19
    .line 20
    const-wide/16 v4, 0x0

    .line 21
    .line 22
    cmp-long v2, v2, v4

    .line 23
    .line 24
    if-lez v2, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0}, Lipk;->b()V

    .line 27
    .line 28
    .line 29
    :cond_0
    iput-wide v0, p0, Lipk;->c:J

    .line 30
    .line 31
    iget-wide v2, p0, Lipk;->b:J

    .line 32
    .line 33
    cmp-long v2, v2, v4

    .line 34
    .line 35
    if-lez v2, :cond_4

    .line 36
    .line 37
    iget-wide v2, p0, Lipk;->b:J

    .line 38
    .line 39
    sub-long/2addr v0, v2

    .line 40
    iget-object v2, p0, Lipk;->g:Lxwq;

    .line 41
    .line 42
    invoke-virtual {v2}, Lxwq;->ordinal()I

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    const/4 v3, 0x6

    .line 47
    if-eq v2, v3, :cond_2

    .line 48
    .line 49
    const/16 v3, 0x9

    .line 50
    .line 51
    if-eq v2, v3, :cond_1

    .line 52
    .line 53
    const/4 v2, 0x0

    .line 54
    goto :goto_0

    .line 55
    :cond_1
    sget-object v2, Lipp;->b:Lipp;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_2
    sget-object v2, Lipp;->a:Lipp;

    .line 59
    .line 60
    :goto_0
    if-eqz v2, :cond_4

    .line 61
    .line 62
    iget-object p0, p0, Lipk;->f:Lqhw;

    .line 63
    .line 64
    invoke-interface {p0, v2, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_3
    const/4 p0, 0x0

    .line 69
    sput-boolean p0, Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;->e:Z

    .line 70
    .line 71
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;->d:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lxhd;

    .line 78
    .line 79
    const-string v1, "maybeSchedulePeriodicWork"

    .line 80
    .line 81
    const-string v2, "PeriodicTaskWorker.java"

    .line 82
    .line 83
    const-string v3, "com/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker"

    .line 84
    .line 85
    invoke-interface {p0, v3, v1, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    check-cast p0, Lxhd;

    .line 90
    .line 91
    const-string v0, "Failed to schedule work %s"

    .line 92
    .line 93
    const-string v1, "periodic_task_work"

    .line 94
    .line 95
    invoke-interface {p0, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :pswitch_4
    const/4 p0, 0x1

    .line 100
    sput-boolean p0, Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;->e:Z

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :pswitch_5
    sget-object p0, Lhwk;->u:Lomh;

    .line 104
    .line 105
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Ljava/lang/Boolean;

    .line 110
    .line 111
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 112
    .line 113
    .line 114
    move-result p0

    .line 115
    if-nez p0, :cond_4

    .line 116
    .line 117
    sget-object p0, Lrcj;->h:Lqpc;

    .line 118
    .line 119
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 120
    .line 121
    .line 122
    goto :goto_1

    .line 123
    :pswitch_6
    sget-object p0, Lrcj;->h:Lqpc;

    .line 124
    .line 125
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 126
    .line 127
    .line 128
    goto :goto_1

    .line 129
    :pswitch_7
    invoke-static {}, Lhql;->a()V

    .line 130
    .line 131
    .line 132
    goto :goto_1

    .line 133
    :pswitch_8
    sget-object p0, Lhfb;->b:Lxhg;

    .line 134
    .line 135
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    check-cast p0, Lxhd;

    .line 140
    .line 141
    const/16 v0, 0x3a

    .line 142
    .line 143
    const-string v1, "RewriteErrorHelper.java"

    .line 144
    .line 145
    const-string v2, "com/google/android/apps/inputmethod/libs/genaivoice/rewrite/RewriteErrorHelper"

    .line 146
    .line 147
    const-string v3, "createUnsupportedRewriteStyleTooltip"

    .line 148
    .line 149
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast p0, Lxhd;

    .line 154
    .line 155
    const-string v0, "Writing Tools unsupported rewrite type tooltip displayed [SDG]"

    .line 156
    .line 157
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    goto :goto_1

    .line 161
    :pswitch_9
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/expression/history/ExpressionDataPrunePeriodicWorker;->d:Lxhg;

    .line 162
    .line 163
    goto :goto_1

    .line 164
    :pswitch_a
    sget-object p0, Lgba;->a:Lxin;

    .line 165
    .line 166
    goto :goto_1

    .line 167
    :pswitch_b
    invoke-static {}, Lmtq;->m()V

    .line 168
    .line 169
    .line 170
    goto :goto_1

    .line 171
    :pswitch_c
    invoke-static {}, Lmtq;->g()V

    .line 172
    .line 173
    .line 174
    goto :goto_1

    .line 175
    :pswitch_d
    invoke-static {}, Lphf;->a()Landroid/content/Context;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    if-nez p0, :cond_3

    .line 180
    .line 181
    sget-object p0, Lfih;->a:Lxhg;

    .line 182
    .line 183
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    check-cast p0, Lxhd;

    .line 188
    .line 189
    const-string v1, "sendFeedbackReport"

    .line 190
    .line 191
    const-string v2, "AgenticDictationFeedbackAccessPointProvider.java"

    .line 192
    .line 193
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/compliance/AgenticDictationFeedbackAccessPointProvider$AgenticDictationFeedbackAccessPointProviderModule"

    .line 194
    .line 195
    invoke-interface {p0, v3, v1, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    check-cast p0, Lxhd;

    .line 200
    .line 201
    const-string v0, "Keyboard context is unavailable; skipping Rambler feedback."

    .line 202
    .line 203
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    goto :goto_1

    .line 207
    :cond_3
    invoke-static {p0}, Lfid;->a(Landroid/content/Context;)V

    .line 208
    .line 209
    .line 210
    goto :goto_1

    .line 211
    :pswitch_e
    sget-object p0, Lfgp;->a:Lxhg;

    .line 212
    .line 213
    goto :goto_1

    .line 214
    :pswitch_f
    sget-object p0, Lawg;->a:Ljava/lang/ThreadLocal;

    .line 215
    .line 216
    goto :goto_1

    .line 217
    :pswitch_10
    sget-object p0, Lawz;->a:Ljava/lang/ThreadLocal;

    .line 218
    .line 219
    :cond_4
    :goto_1
    :pswitch_11
    return-void

    .line 220
    nop

    .line 221
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_10
        :pswitch_f
        :pswitch_11
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_0
        :pswitch_0
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_0
        :pswitch_1
    .end packed-switch
.end method
