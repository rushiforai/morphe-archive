.class final Liaj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lj$/time/Instant;

.field final synthetic b:Lycb;

.field final synthetic c:Ljava/lang/String;

.field final synthetic d:Z

.field final synthetic e:Z

.field final synthetic f:Liaq;


# direct methods
.method public constructor <init>(Liaq;Lj$/time/Instant;Lycb;Ljava/lang/String;ZZ)V
    .locals 0

    .line 1
    iput-object p2, p0, Liaj;->a:Lj$/time/Instant;

    .line 2
    .line 3
    iput-object p3, p0, Liaj;->b:Lycb;

    .line 4
    .line 5
    iput-object p4, p0, Liaj;->c:Ljava/lang/String;

    .line 6
    .line 7
    iput-boolean p5, p0, Liaj;->d:Z

    .line 8
    .line 9
    iput-boolean p6, p0, Liaj;->e:Z

    .line 10
    .line 11
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Liaj;->f:Liaq;

    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method private final c(Ljava/lang/String;ZLxtv;Louk;Lwyx;)V
    .locals 13

    .line 1
    move-object/from16 v0, p5

    .line 2
    .line 3
    sget-object v1, Louz;->e:Louz;

    .line 4
    .line 5
    iget-object v2, p0, Liaj;->a:Lj$/time/Instant;

    .line 6
    .line 7
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    invoke-static {v2, v3}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    sget-object v3, Liaq;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    check-cast v3, Lxhd;

    .line 22
    .line 23
    const/16 v4, 0x8db

    .line 24
    .line 25
    const-string v5, "JarvisPromptPanelController.java"

    .line 26
    .line 27
    const-string v6, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController$7"

    .line 28
    .line 29
    const-string v7, "getLatency"

    .line 30
    .line 31
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Lxhd;

    .line 36
    .line 37
    const-string v4, "Latency (success=%b): %s"

    .line 38
    .line 39
    invoke-interface {v3, v4, p2, v2}, Lxhd;->M(Ljava/lang/String;ZLjava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-boolean v3, p0, Liaj;->e:Z

    .line 43
    .line 44
    invoke-static {v3}, Liaq;->i(Z)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    iget-object p0, p0, Liaj;->f:Liaq;

    .line 49
    .line 50
    iget-object v5, p0, Liaq;->ac:Lhzh;

    .line 51
    .line 52
    invoke-virtual {v5}, Lhzh;->a()Louu;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    const/4 v6, 0x4

    .line 57
    const/4 v7, 0x3

    .line 58
    const/4 v8, 0x1

    .line 59
    const/4 v9, 0x0

    .line 60
    if-eqz v0, :cond_2

    .line 61
    .line 62
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 63
    .line 64
    .line 65
    move-result v10

    .line 66
    if-nez v10, :cond_2

    .line 67
    .line 68
    invoke-virtual {v0, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    check-cast v0, Lhzc;

    .line 73
    .line 74
    iget-object v0, v0, Lhzc;->a:Lovv;

    .line 75
    .line 76
    iget-object v0, v0, Lovv;->k:Lovr;

    .line 77
    .line 78
    if-eqz v0, :cond_2

    .line 79
    .line 80
    invoke-virtual {v0}, Lovr;->ordinal()I

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    if-eq v0, v8, :cond_1

    .line 85
    .line 86
    if-eq v0, v7, :cond_0

    .line 87
    .line 88
    if-eq v0, v6, :cond_3

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_0
    sget-object v0, Louy;->d:Louy;

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_1
    sget-object v0, Louy;->b:Louy;

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_2
    :goto_0
    iget-object v0, p0, Liaq;->j:Louy;

    .line 98
    .line 99
    sget-object v10, Louy;->e:Louy;

    .line 100
    .line 101
    if-ne v0, v10, :cond_4

    .line 102
    .line 103
    invoke-static {}, Lotv;->c()Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-eqz v0, :cond_3

    .line 108
    .line 109
    sget-object v0, Louy;->d:Louy;

    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_3
    sget-object v0, Louy;->c:Louy;

    .line 113
    .line 114
    :cond_4
    :goto_1
    iget-object v10, p0, Liaq;->f:Lqhw;

    .line 115
    .line 116
    invoke-virtual {p0, v3, v9}, Liaq;->h(ZZ)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v3

    .line 120
    const/16 v11, 0xd

    .line 121
    .line 122
    new-array v11, v11, [Ljava/lang/Object;

    .line 123
    .line 124
    const/4 v12, 0x7

    .line 125
    aput-object v3, v11, v12

    .line 126
    .line 127
    invoke-virtual {p0}, Liaq;->b()Lrmc;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    const/16 v12, 0x8

    .line 132
    .line 133
    aput-object v3, v11, v12

    .line 134
    .line 135
    invoke-virtual {p0}, Liaq;->L()Z

    .line 136
    .line 137
    .line 138
    move-result v3

    .line 139
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    const/16 v12, 0xa

    .line 144
    .line 145
    aput-object v3, v11, v12

    .line 146
    .line 147
    invoke-virtual {p0}, Liaq;->K()Z

    .line 148
    .line 149
    .line 150
    move-result v3

    .line 151
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    const/16 v12, 0xb

    .line 156
    .line 157
    aput-object v3, v11, v12

    .line 158
    .line 159
    invoke-virtual {p0}, Liaq;->e()Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    aput-object p1, v11, v9

    .line 164
    .line 165
    aput-object v2, v11, v8

    .line 166
    .line 167
    const/4 p1, 0x2

    .line 168
    aput-object p3, v11, p1

    .line 169
    .line 170
    aput-object v4, v11, v7

    .line 171
    .line 172
    aput-object p4, v11, v6

    .line 173
    .line 174
    const/4 p1, 0x5

    .line 175
    aput-object v5, v11, p1

    .line 176
    .line 177
    const/4 p1, 0x6

    .line 178
    aput-object v0, v11, p1

    .line 179
    .line 180
    sget-object p1, Lxup;->a:Lxup;

    .line 181
    .line 182
    const/16 v0, 0x9

    .line 183
    .line 184
    aput-object p1, v11, v0

    .line 185
    .line 186
    const/16 p1, 0xc

    .line 187
    .line 188
    aput-object p0, v11, p1

    .line 189
    .line 190
    invoke-interface {v10, v1, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 191
    .line 192
    .line 193
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 10

    .line 1
    iget-object v0, p0, Liaj;->a:Lj$/time/Instant;

    .line 2
    .line 3
    const-string v1, "GetGenAiResponseForPrompt"

    .line 4
    .line 5
    invoke-virtual {v0}, Lj$/time/Instant;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v1, v0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Liaj;->f:Liaq;

    .line 13
    .line 14
    iget-object v1, p0, Liaj;->b:Lycb;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Liaq;->M(Lycb;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_9

    .line 21
    .line 22
    instance-of v1, p1, Ljava/util/concurrent/CancellationException;

    .line 23
    .line 24
    if-nez v1, :cond_9

    .line 25
    .line 26
    iget-object v1, v0, Liaq;->j:Louy;

    .line 27
    .line 28
    instance-of v2, p1, Lcom/google/android/libraries/inputmethod/genai/conversational/InvalidPromptTemplateVersion;

    .line 29
    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    sget-object v1, Lxtv;->E:Lxtv;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    sget-object v2, Louy;->c:Louy;

    .line 36
    .line 37
    if-eq v1, v2, :cond_1

    .line 38
    .line 39
    sget-object v2, Louy;->e:Louy;

    .line 40
    .line 41
    if-ne v1, v2, :cond_6

    .line 42
    .line 43
    :cond_1
    instance-of v1, p1, Lepg;

    .line 44
    .line 45
    if-eqz v1, :cond_6

    .line 46
    .line 47
    move-object v1, p1

    .line 48
    check-cast v1, Lepg;

    .line 49
    .line 50
    iget v1, v1, Lepg;->b:I

    .line 51
    .line 52
    const/4 v2, 0x2

    .line 53
    if-eq v1, v2, :cond_5

    .line 54
    .line 55
    const/16 v2, 0xe

    .line 56
    .line 57
    if-eq v1, v2, :cond_4

    .line 58
    .line 59
    const/4 v2, 0x7

    .line 60
    if-eq v1, v2, :cond_3

    .line 61
    .line 62
    const/16 v2, 0x8

    .line 63
    .line 64
    if-eq v1, v2, :cond_2

    .line 65
    .line 66
    packed-switch v1, :pswitch_data_0

    .line 67
    .line 68
    .line 69
    sget-object v1, Lxtv;->v:Lxtv;

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_0
    sget-object v1, Lxtv;->A:Lxtv;

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :pswitch_1
    sget-object v1, Lxtv;->y:Lxtv;

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :pswitch_2
    sget-object v1, Lxtv;->D:Lxtv;

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :pswitch_3
    sget-object v1, Lxtv;->z:Lxtv;

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_2
    sget-object v1, Lxtv;->C:Lxtv;

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_3
    sget-object v1, Lxtv;->w:Lxtv;

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_4
    sget-object v1, Lxtv;->B:Lxtv;

    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_5
    sget-object v1, Lxtv;->x:Lxtv;

    .line 94
    .line 95
    goto :goto_0

    .line 96
    :cond_6
    instance-of v1, p1, Ljava/util/concurrent/TimeoutException;

    .line 97
    .line 98
    if-eqz v1, :cond_7

    .line 99
    .line 100
    sget-object v1, Lxtv;->h:Lxtv;

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_7
    sget-object v1, Lxtv;->c:Lxtv;

    .line 104
    .line 105
    :goto_0
    iget-boolean v2, v0, Liaq;->Y:Z

    .line 106
    .line 107
    if-nez v2, :cond_8

    .line 108
    .line 109
    sget-object v1, Lxtv;->F:Lxtv;

    .line 110
    .line 111
    :cond_8
    move-object v4, v1

    .line 112
    invoke-static {v4}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    invoke-virtual {v0, v1}, Liaq;->g(Lj$/util/Optional;)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    move-object v7, v4

    .line 121
    iget-object v4, p0, Liaj;->c:Ljava/lang/String;

    .line 122
    .line 123
    iget-boolean v6, p0, Liaj;->d:Z

    .line 124
    .line 125
    iget-boolean v8, p0, Liaj;->e:Z

    .line 126
    .line 127
    sget-object v3, Lian;->f:Lian;

    .line 128
    .line 129
    const/4 v5, 0x0

    .line 130
    sget-object v9, Lxru;->a:Lxru;

    .line 131
    .line 132
    const/4 v1, 0x0

    .line 133
    invoke-virtual/range {v0 .. v9}, Liaq;->H(Ljava/lang/String;Ljava/lang/CharSequence;Lian;Ljava/lang/String;ZZLxtv;ZLxru;)V

    .line 134
    .line 135
    .line 136
    sget-object v0, Liaq;->a:Lxhg;

    .line 137
    .line 138
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    check-cast v0, Lxhd;

    .line 143
    .line 144
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    check-cast v0, Lxhd;

    .line 149
    .line 150
    const/16 v1, 0x8b7

    .line 151
    .line 152
    const-string v3, "JarvisPromptPanelController.java"

    .line 153
    .line 154
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController$7"

    .line 155
    .line 156
    const-string v5, "onFailure"

    .line 157
    .line 158
    invoke-interface {v0, v4, v5, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    check-cast v0, Lxhd;

    .line 163
    .line 164
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object p1

    .line 168
    const-string v1, "Failed to get GenAI response: Error type: %s (error message: \'%s\')"

    .line 169
    .line 170
    iget v3, v7, Lxtv;->Q:I

    .line 171
    .line 172
    invoke-interface {v0, v1, v3, p1}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    sget-object v5, Louk;->a:Louk;

    .line 176
    .line 177
    sget-object v6, Lxed;->a:Lwyx;

    .line 178
    .line 179
    const/4 v3, 0x0

    .line 180
    move-object v1, p0

    .line 181
    move-object v4, v7

    .line 182
    invoke-direct/range {v1 .. v6}, Liaj;->c(Ljava/lang/String;ZLxtv;Louk;Lwyx;)V

    .line 183
    .line 184
    .line 185
    :cond_9
    return-void

    .line 186
    nop

    :pswitch_data_0
    .packed-switch 0x16
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v5, p1

    .line 4
    .line 5
    check-cast v5, Lwyx;

    .line 6
    .line 7
    iget-object v1, v0, Liaj;->a:Lj$/time/Instant;

    .line 8
    .line 9
    const-string v2, "GetGenAiResponseForPrompt"

    .line 10
    .line 11
    invoke-virtual {v1}, Lj$/time/Instant;->hashCode()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    invoke-static {v2, v3}, Lrxk;->c(Ljava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    iget-object v6, v0, Liaj;->f:Liaq;

    .line 19
    .line 20
    iget-object v2, v0, Liaj;->b:Lycb;

    .line 21
    .line 22
    invoke-virtual {v6, v2}, Liaq;->M(Lycb;)Z

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    if-eqz v3, :cond_c

    .line 27
    .line 28
    const-string v3, "onSuccess"

    .line 29
    .line 30
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController$7"

    .line 31
    .line 32
    const/4 v7, 0x0

    .line 33
    const-string v8, "JarvisPromptPanelController.java"

    .line 34
    .line 35
    if-eqz v5, :cond_4

    .line 36
    .line 37
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 38
    .line 39
    .line 40
    move-result v9

    .line 41
    if-nez v9, :cond_4

    .line 42
    .line 43
    invoke-virtual {v5, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v9

    .line 47
    check-cast v9, Lhzc;

    .line 48
    .line 49
    iget-object v10, v9, Lhzc;->a:Lovv;

    .line 50
    .line 51
    iget-object v11, v10, Lovv;->h:Lovw;

    .line 52
    .line 53
    sget-object v12, Lovw;->a:Lovw;

    .line 54
    .line 55
    if-ne v11, v12, :cond_4

    .line 56
    .line 57
    move-object v11, v8

    .line 58
    iget-object v8, v10, Lovv;->b:Ljava/lang/String;

    .line 59
    .line 60
    if-eqz v8, :cond_3

    .line 61
    .line 62
    iget-object v1, v9, Lhzc;->b:Louk;

    .line 63
    .line 64
    iget-object v2, v10, Lovv;->g:Ljava/lang/String;

    .line 65
    .line 66
    iget-object v10, v0, Liaj;->c:Ljava/lang/String;

    .line 67
    .line 68
    move-object v13, v12

    .line 69
    iget-boolean v12, v0, Liaj;->d:Z

    .line 70
    .line 71
    iget-boolean v14, v0, Liaj;->e:Z

    .line 72
    .line 73
    move-object v15, v9

    .line 74
    sget-object v9, Lian;->e:Lian;

    .line 75
    .line 76
    move-object/from16 v16, v13

    .line 77
    .line 78
    sget-object v13, Lxtv;->b:Lxtv;

    .line 79
    .line 80
    move-object/from16 v17, v11

    .line 81
    .line 82
    const/4 v11, 0x0

    .line 83
    move-object/from16 v18, v15

    .line 84
    .line 85
    sget-object v15, Lxru;->a:Lxru;

    .line 86
    .line 87
    move-object/from16 v19, v16

    .line 88
    .line 89
    move-object/from16 v16, v1

    .line 90
    .line 91
    move-object/from16 v1, v19

    .line 92
    .line 93
    move/from16 v19, v7

    .line 94
    .line 95
    move-object v7, v2

    .line 96
    move/from16 v2, v19

    .line 97
    .line 98
    move-object/from16 v19, v17

    .line 99
    .line 100
    invoke-virtual/range {v6 .. v16}, Liaq;->I(Ljava/lang/String;Ljava/lang/CharSequence;Lian;Ljava/lang/String;ZZLxtv;ZLxru;Louk;)V

    .line 101
    .line 102
    .line 103
    move v7, v2

    .line 104
    const/4 v2, 0x1

    .line 105
    move v9, v7

    .line 106
    move-object/from16 v15, v18

    .line 107
    .line 108
    move-object v7, v3

    .line 109
    move-object v3, v13

    .line 110
    move-object v13, v1

    .line 111
    move-object v1, v8

    .line 112
    move-object v8, v4

    .line 113
    move-object/from16 v4, v16

    .line 114
    .line 115
    invoke-direct/range {v0 .. v5}, Liaj;->c(Ljava/lang/String;ZLxtv;Louk;Lwyx;)V

    .line 116
    .line 117
    .line 118
    iget-object v0, v6, Liaq;->F:Louk;

    .line 119
    .line 120
    if-nez v0, :cond_0

    .line 121
    .line 122
    sget-object v0, Liaq;->a:Lxhg;

    .line 123
    .line 124
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    check-cast v0, Lxhd;

    .line 129
    .line 130
    const/16 v1, 0x861

    .line 131
    .line 132
    move-object/from16 v11, v19

    .line 133
    .line 134
    invoke-interface {v0, v8, v7, v1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    check-cast v0, Lxhd;

    .line 139
    .line 140
    const-string v1, "Setting original instruction class to %s"

    .line 141
    .line 142
    invoke-interface {v0, v1, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    iput-object v4, v6, Liaq;->F:Louk;

    .line 146
    .line 147
    :cond_0
    sget-object v0, Loux;->a:Loux;

    .line 148
    .line 149
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    invoke-virtual {v0}, Laawz;->O()V

    .line 154
    .line 155
    .line 156
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 157
    .line 158
    check-cast v1, Loux;

    .line 159
    .line 160
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    iget v2, v1, Loux;->b:I

    .line 164
    .line 165
    or-int/lit8 v2, v2, 0x8

    .line 166
    .line 167
    iput v2, v1, Loux;->b:I

    .line 168
    .line 169
    iput-object v10, v1, Loux;->g:Ljava/lang/String;

    .line 170
    .line 171
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    check-cast v0, Loux;

    .line 176
    .line 177
    iget-object v0, v6, Liaq;->ac:Lhzh;

    .line 178
    .line 179
    iget-object v1, v15, Lhzc;->c:Lwyx;

    .line 180
    .line 181
    sget-object v2, Lhzh;->a:Lxhg;

    .line 182
    .line 183
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object v2

    .line 187
    check-cast v2, Lxhd;

    .line 188
    .line 189
    const/16 v3, 0x345

    .line 190
    .line 191
    const-string v4, "JarvisPromptHandlerImpl.java"

    .line 192
    .line 193
    const-string v5, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptHandlerImpl"

    .line 194
    .line 195
    const-string v7, "getInternalDraftSuggestion"

    .line 196
    .line 197
    invoke-interface {v2, v5, v7, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object v2

    .line 201
    check-cast v2, Lxhd;

    .line 202
    .line 203
    const-string v3, "Get internal draft suggested instructions"

    .line 204
    .line 205
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {v0}, Lhzh;->b()Lovb;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    if-nez v0, :cond_1

    .line 213
    .line 214
    sget-object v0, Lxed;->a:Lwyx;

    .line 215
    .line 216
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    goto :goto_0

    .line 221
    :cond_1
    sget-object v0, Loum;->P:Lomh;

    .line 222
    .line 223
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    check-cast v0, Ljava/lang/Boolean;

    .line 228
    .line 229
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 230
    .line 231
    .line 232
    move-result v0

    .line 233
    if-eqz v0, :cond_2

    .line 234
    .line 235
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 236
    .line 237
    .line 238
    move-result v0

    .line 239
    if-nez v0, :cond_2

    .line 240
    .line 241
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    new-instance v1, Liab;

    .line 246
    .line 247
    const/16 v2, 0x9

    .line 248
    .line 249
    invoke-direct {v1, v2}, Liab;-><init>(I)V

    .line 250
    .line 251
    .line 252
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 257
    .line 258
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    check-cast v0, Lwyx;

    .line 263
    .line 264
    new-instance v1, Lovc;

    .line 265
    .line 266
    invoke-direct {v1, v0, v13, v9}, Lovc;-><init>(Lwyx;Lovw;Z)V

    .line 267
    .line 268
    .line 269
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    goto :goto_0

    .line 278
    :cond_2
    sget-object v0, Lxed;->a:Lwyx;

    .line 279
    .line 280
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    :goto_0
    new-instance v1, Liab;

    .line 285
    .line 286
    const/4 v2, 0x1

    .line 287
    invoke-direct {v1, v2}, Liab;-><init>(I)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v6, v0, v1}, Liaq;->q(Lycb;Ljava/util/function/Function;)V

    .line 291
    .line 292
    .line 293
    return-void

    .line 294
    :cond_3
    move-object v8, v4

    .line 295
    move-object v10, v5

    .line 296
    move v9, v7

    .line 297
    move-object v7, v3

    .line 298
    goto :goto_1

    .line 299
    :cond_4
    move-object v10, v5

    .line 300
    move v9, v7

    .line 301
    move-object v11, v8

    .line 302
    move-object v7, v3

    .line 303
    move-object v8, v4

    .line 304
    :goto_1
    if-eqz v10, :cond_9

    .line 305
    .line 306
    invoke-virtual {v10}, Lwyx;->isEmpty()Z

    .line 307
    .line 308
    .line 309
    move-result v3

    .line 310
    if-nez v3, :cond_9

    .line 311
    .line 312
    invoke-virtual {v10, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v3

    .line 316
    check-cast v3, Lhzc;

    .line 317
    .line 318
    iget-object v3, v3, Lhzc;->a:Lovv;

    .line 319
    .line 320
    iget-object v3, v3, Lovv;->h:Lovw;

    .line 321
    .line 322
    invoke-virtual {v3}, Lovw;->ordinal()I

    .line 323
    .line 324
    .line 325
    move-result v3

    .line 326
    if-eqz v3, :cond_8

    .line 327
    .line 328
    const/16 v4, 0x12

    .line 329
    .line 330
    if-eq v3, v4, :cond_7

    .line 331
    .line 332
    const/4 v4, 0x3

    .line 333
    if-eq v3, v4, :cond_6

    .line 334
    .line 335
    const/4 v4, 0x4

    .line 336
    if-eq v3, v4, :cond_5

    .line 337
    .line 338
    const/16 v4, 0x14

    .line 339
    .line 340
    if-eq v3, v4, :cond_6

    .line 341
    .line 342
    const/16 v4, 0x15

    .line 343
    .line 344
    if-eq v3, v4, :cond_7

    .line 345
    .line 346
    packed-switch v3, :pswitch_data_0

    .line 347
    .line 348
    .line 349
    packed-switch v3, :pswitch_data_1

    .line 350
    .line 351
    .line 352
    sget-object v3, Lxtv;->c:Lxtv;

    .line 353
    .line 354
    goto :goto_2

    .line 355
    :pswitch_0
    sget-object v3, Lxtv;->B:Lxtv;

    .line 356
    .line 357
    goto :goto_2

    .line 358
    :pswitch_1
    sget-object v3, Lxtv;->F:Lxtv;

    .line 359
    .line 360
    goto :goto_2

    .line 361
    :pswitch_2
    sget-object v3, Lxtv;->i:Lxtv;

    .line 362
    .line 363
    goto :goto_2

    .line 364
    :pswitch_3
    sget-object v3, Lxtv;->G:Lxtv;

    .line 365
    .line 366
    goto :goto_2

    .line 367
    :pswitch_4
    sget-object v3, Lxtv;->I:Lxtv;

    .line 368
    .line 369
    goto :goto_2

    .line 370
    :cond_5
    sget-object v3, Lxtv;->h:Lxtv;

    .line 371
    .line 372
    goto :goto_2

    .line 373
    :cond_6
    sget-object v3, Lxtv;->w:Lxtv;

    .line 374
    .line 375
    goto :goto_2

    .line 376
    :cond_7
    :pswitch_5
    sget-object v3, Lxtv;->r:Lxtv;

    .line 377
    .line 378
    goto :goto_2

    .line 379
    :cond_8
    sget-object v3, Lxtv;->b:Lxtv;

    .line 380
    .line 381
    goto :goto_2

    .line 382
    :cond_9
    sget-object v3, Lxtv;->e:Lxtv;

    .line 383
    .line 384
    :goto_2
    iget-boolean v4, v6, Liaq;->Y:Z

    .line 385
    .line 386
    if-nez v4, :cond_a

    .line 387
    .line 388
    sget-object v3, Lxtv;->F:Lxtv;

    .line 389
    .line 390
    :cond_a
    sget-object v4, Liaq;->a:Lxhg;

    .line 391
    .line 392
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 393
    .line 394
    .line 395
    move-result-object v4

    .line 396
    check-cast v4, Lxhd;

    .line 397
    .line 398
    const/16 v5, 0x875

    .line 399
    .line 400
    invoke-interface {v4, v8, v7, v5, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 401
    .line 402
    .line 403
    move-result-object v4

    .line 404
    check-cast v4, Lxhd;

    .line 405
    .line 406
    if-nez v10, :cond_b

    .line 407
    .line 408
    const-string v5, "null"

    .line 409
    .line 410
    goto :goto_3

    .line 411
    :cond_b
    new-instance v5, Lwrg;

    .line 412
    .line 413
    const-string v7, ","

    .line 414
    .line 415
    invoke-direct {v5, v7}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 416
    .line 417
    .line 418
    invoke-static {v10}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 419
    .line 420
    .line 421
    move-result-object v7

    .line 422
    new-instance v8, Liab;

    .line 423
    .line 424
    const/4 v9, 0x6

    .line 425
    invoke-direct {v8, v9}, Liab;-><init>(I)V

    .line 426
    .line 427
    .line 428
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 429
    .line 430
    .line 431
    move-result-object v7

    .line 432
    sget-object v8, Lwwd;->a:Lj$/util/stream/Collector;

    .line 433
    .line 434
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 435
    .line 436
    .line 437
    move-result-object v7

    .line 438
    check-cast v7, Ljava/lang/Iterable;

    .line 439
    .line 440
    invoke-virtual {v5, v7}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v5

    .line 444
    :goto_3
    const-string v7, "Failed to get GenAI response: Error codes: [%s]"

    .line 445
    .line 446
    invoke-interface {v4, v7, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 447
    .line 448
    .line 449
    invoke-static {v3}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 450
    .line 451
    .line 452
    move-result-object v4

    .line 453
    invoke-virtual {v6, v4}, Liaq;->g(Lj$/util/Optional;)Ljava/lang/String;

    .line 454
    .line 455
    .line 456
    move-result-object v4

    .line 457
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 458
    .line 459
    .line 460
    move-result-object v5

    .line 461
    invoke-static {v1, v5}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 462
    .line 463
    .line 464
    move-result-object v1

    .line 465
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    .line 466
    .line 467
    .line 468
    move-result-wide v5

    .line 469
    const-wide/16 v7, 0x1f4

    .line 470
    .line 471
    sub-long/2addr v7, v5

    .line 472
    move-object v1, v4

    .line 473
    iget-object v4, v0, Liaj;->c:Ljava/lang/String;

    .line 474
    .line 475
    iget-boolean v5, v0, Liaj;->d:Z

    .line 476
    .line 477
    iget-boolean v6, v0, Liaj;->e:Z

    .line 478
    .line 479
    const-wide/16 v11, 0x0

    .line 480
    .line 481
    invoke-static {v11, v12, v7, v8}, Ljava/lang/Math;->max(JJ)J

    .line 482
    .line 483
    .line 484
    move-result-wide v8

    .line 485
    sget-object v11, Lnqi;->a:Lnqi;

    .line 486
    .line 487
    new-instance v0, Liai;

    .line 488
    .line 489
    move v7, v6

    .line 490
    move-object v6, v3

    .line 491
    move-object v3, v1

    .line 492
    move-object/from16 v1, p0

    .line 493
    .line 494
    invoke-direct/range {v0 .. v7}, Liai;-><init>(Liaj;Lycb;Ljava/lang/String;Ljava/lang/String;ZLxtv;Z)V

    .line 495
    .line 496
    .line 497
    move-object v1, v3

    .line 498
    move-object v3, v6

    .line 499
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 500
    .line 501
    invoke-interface {v11, v0, v8, v9, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 502
    .line 503
    .line 504
    const/4 v2, 0x0

    .line 505
    sget-object v4, Louk;->a:Louk;

    .line 506
    .line 507
    move-object/from16 v0, p0

    .line 508
    .line 509
    move-object v5, v10

    .line 510
    invoke-direct/range {v0 .. v5}, Liaj;->c(Ljava/lang/String;ZLxtv;Louk;Lwyx;)V

    .line 511
    .line 512
    .line 513
    :cond_c
    return-void

    .line 514
    nop

    .line 515
    :pswitch_data_0
    .packed-switch 0x7
        :pswitch_5
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
    .end packed-switch

    .line 516
    .line 517
    .line 518
    .line 519
    .line 520
    .line 521
    .line 522
    .line 523
    .line 524
    .line 525
    .line 526
    .line 527
    .line 528
    .line 529
    :pswitch_data_1
    .packed-switch 0x18
        :pswitch_1
        :pswitch_3
        :pswitch_0
    .end packed-switch
.end method
