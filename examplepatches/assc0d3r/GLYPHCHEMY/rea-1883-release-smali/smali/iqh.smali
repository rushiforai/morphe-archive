.class public Liqh;
.super Lojv;
.source "PG"

# interfaces
.implements Liph;


# instance fields
.field public a:Liqf;

.field private final b:Lactd;

.field private final c:Lactd;

.field private final d:Lactd;

.field private final e:Lactd;

.field private f:Litc;

.field private g:Ltjc;

.field private final h:Lqhw;

.field private final i:Lmtp;

.field private j:Ljcv;

.field private k:Lljj;


# direct methods
.method public constructor <init>(Lqhw;Lactd;Lactd;Lactd;Lactd;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Liqg;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Liqg;-><init>(Liqh;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Liqh;->i:Lmtp;

    .line 10
    .line 11
    iput-object p1, p0, Liqh;->h:Lqhw;

    .line 12
    .line 13
    iput-object p2, p0, Liqh;->b:Lactd;

    .line 14
    .line 15
    iput-object p3, p0, Liqh;->c:Lactd;

    .line 16
    .line 17
    iput-object p4, p0, Liqh;->d:Lactd;

    .line 18
    .line 19
    iput-object p5, p0, Liqh;->e:Lactd;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 7

    .line 1
    sget-object v0, Litd;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Liqh;->f:Litc;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    move-object v2, v0

    .line 12
    check-cast v2, Lisv;

    .line 13
    .line 14
    iput-object v1, v2, Lisv;->h:Liqf;

    .line 15
    .line 16
    invoke-interface {v0}, Litc;->a()V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Liqh;->f:Litc;

    .line 20
    .line 21
    :cond_0
    iget-object v0, p0, Liqh;->a:Liqf;

    .line 22
    .line 23
    if-eqz v0, :cond_5

    .line 24
    .line 25
    sget-object v2, Liqf;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Lxhd;

    .line 32
    .line 33
    const/16 v3, 0x184

    .line 34
    .line 35
    const-string v4, "NgaExtension.java"

    .line 36
    .line 37
    const-string v5, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 38
    .line 39
    const-string v6, "onDestroy"

    .line 40
    .line 41
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Lxhd;

    .line 46
    .line 47
    const-string v3, "onDestroy [SDG]"

    .line 48
    .line 49
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    iget-object v2, v0, Liqf;->k:Liql;

    .line 53
    .line 54
    if-eqz v2, :cond_1

    .line 55
    .line 56
    const-string v3, "NGA"

    .line 57
    .line 58
    invoke-static {v3}, Lsmu;->c(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    iput-object v1, v2, Liql;->d:Lsml;

    .line 62
    .line 63
    :cond_1
    iget-object v2, v0, Liqf;->v:Lpmi;

    .line 64
    .line 65
    invoke-virtual {v2}, Lpmi;->g()V

    .line 66
    .line 67
    .line 68
    iget-object v2, v0, Liqf;->p:Lqpl;

    .line 69
    .line 70
    const-class v3, Lqor;

    .line 71
    .line 72
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    invoke-virtual {v4, v2, v3}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 77
    .line 78
    .line 79
    iget-object v2, v0, Liqf;->q:Lqpl;

    .line 80
    .line 81
    const-class v3, Lmvm;

    .line 82
    .line 83
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    invoke-virtual {v4, v2, v3}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 88
    .line 89
    .line 90
    iget-object v2, v0, Liqf;->r:Liqe;

    .line 91
    .line 92
    invoke-virtual {v2}, Lphe;->h()V

    .line 93
    .line 94
    .line 95
    iget-boolean v2, v0, Liqf;->x:Z

    .line 96
    .line 97
    if-eqz v2, :cond_2

    .line 98
    .line 99
    iget-object v2, v0, Liqf;->w:Liqj;

    .line 100
    .line 101
    invoke-virtual {v2}, Lipv;->e()V

    .line 102
    .line 103
    .line 104
    const/4 v2, 0x0

    .line 105
    iput-boolean v2, v0, Liqf;->x:Z

    .line 106
    .line 107
    :cond_2
    iget-object v2, v0, Liqf;->t:Lpgl;

    .line 108
    .line 109
    invoke-virtual {v2}, Lpgl;->j()V

    .line 110
    .line 111
    .line 112
    iget-object v2, v0, Liqf;->l:Lpho;

    .line 113
    .line 114
    if-eqz v2, :cond_3

    .line 115
    .line 116
    iget-object v2, v0, Liqf;->b:Lirw;

    .line 117
    .line 118
    invoke-virtual {v2}, Lirw;->b()V

    .line 119
    .line 120
    .line 121
    iget-object v2, v0, Liqf;->c:Lisk;

    .line 122
    .line 123
    invoke-virtual {v2}, Lisk;->d()V

    .line 124
    .line 125
    .line 126
    :cond_3
    iget-object v2, v0, Liqf;->u:Lsgq;

    .line 127
    .line 128
    invoke-virtual {v2}, Lsgq;->d()V

    .line 129
    .line 130
    .line 131
    sget-object v2, Lsnk;->W:Lomh;

    .line 132
    .line 133
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    check-cast v2, Ljava/lang/Boolean;

    .line 138
    .line 139
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    if-eqz v2, :cond_4

    .line 144
    .line 145
    iget-object v2, v0, Liqf;->s:Lrjg;

    .line 146
    .line 147
    invoke-virtual {v2}, Lrjg;->h()V

    .line 148
    .line 149
    .line 150
    :cond_4
    iget-object v0, v0, Liqf;->C:Lity;

    .line 151
    .line 152
    iget-object v0, v0, Lity;->a:Lkny;

    .line 153
    .line 154
    iput-object v1, v0, Lkny;->d:Ljava/lang/Runnable;

    .line 155
    .line 156
    invoke-virtual {v0}, Lkny;->j()V

    .line 157
    .line 158
    .line 159
    iput-object v1, p0, Liqh;->a:Liqf;

    .line 160
    .line 161
    :cond_5
    iget-object v0, p0, Liqh;->i:Lmtp;

    .line 162
    .line 163
    invoke-virtual {v0}, Lmtp;->g()V

    .line 164
    .line 165
    .line 166
    iget-object v0, p0, Liqh;->j:Ljcv;

    .line 167
    .line 168
    if-eqz v0, :cond_6

    .line 169
    .line 170
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    const-string v2, "NgaPreferenceManagerNotification.notifyPreferenceManagerUnloaded->NotificationCenter.clearNotification"

    .line 175
    .line 176
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    const-class v2, Lsmp;

    .line 180
    .line 181
    :try_start_0
    invoke-virtual {v0, v2}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 182
    .line 183
    .line 184
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 185
    .line 186
    .line 187
    iput-object v1, p0, Liqh;->j:Ljcv;

    .line 188
    .line 189
    goto :goto_0

    .line 190
    :catchall_0
    move-exception p0

    .line 191
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 192
    .line 193
    .line 194
    throw p0

    .line 195
    :cond_6
    :goto_0
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 16

    move-object/from16 v0, p1

    move-object/from16 v1, p2

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    move-object/from16 v2, p0

    iget-object v2, v2, Liqh;->a:Liqf;

    const/4 v3, 0x1

    if-eqz v2, :cond_e

    sget-object v4, Liqf;->a:Lxhg;

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v5

    .line 2
    check-cast v5, Lxhd;

    const/16 v6, 0x2a8

    const-string v7, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    const-string v8, "onActivate"

    const-string v9, "NgaExtension.java"

    invoke-interface {v5, v7, v8, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v5

    check-cast v5, Lxhd;

    const-string v6, "NgaExtension#onActivate [SDG]"

    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 3
    invoke-virtual {v2}, Liqf;->k()V

    .line 4
    sget-object v5, Lsnk;->Q:Lomh;

    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Boolean;

    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v5

    if-eqz v5, :cond_0

    iget-object v5, v2, Liqf;->E:Lljj;

    .line 5
    invoke-virtual {v5}, Lljj;->c()V

    .line 6
    :cond_0
    invoke-virtual {v2}, Liqf;->m()Z

    iput-object v0, v2, Liqf;->l:Lpho;

    iput-object v1, v2, Liqf;->m:Landroid/view/inputmethod/EditorInfo;

    iget-object v5, v2, Liqf;->C:Lity;

    .line 7
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    move-result-object v6

    iput-object v6, v5, Lity;->c:Landroid/content/Context;

    iget-object v5, v2, Liqf;->k:Liql;

    if-eqz v5, :cond_2

    iget-object v6, v5, Liql;->b:Liqp;

    if-eqz v6, :cond_1

    .line 8
    invoke-virtual {v6}, Liqp;->k()V

    :cond_1
    iget-object v5, v5, Liql;->c:Lirj;

    if-eqz v5, :cond_2

    .line 9
    invoke-virtual {v5, v1}, Lirj;->e(Landroid/view/inputmethod/EditorInfo;)V

    .line 10
    invoke-virtual {v5}, Lirj;->b()V

    :cond_2
    iget-object v5, v2, Liqf;->d:Liqo;

    iget-object v6, v2, Liqf;->D:Loki;

    .line 11
    invoke-virtual {v6}, Loki;->B()Lqge;

    move-result-object v6

    iget-object v10, v5, Liqo;->g:Lqge;

    iget-boolean v11, v5, Liqo;->f:Z

    .line 12
    invoke-static {v6, v10}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v10

    if-nez v10, :cond_3

    sget-object v10, Liqo;->a:Lxhg;

    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    move-result-object v10

    .line 13
    check-cast v10, Lxhd;

    const/16 v11, 0x77

    const-string v12, "NgaStateManager.java"

    const-string v13, "com/google/android/apps/inputmethod/libs/nga/impl/NgaStateManager"

    const-string v14, "setKeyboardTypeAndVisibility"

    invoke-interface {v10, v13, v14, v11, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v10

    check-cast v10, Lxhd;

    iget-object v11, v5, Liqo;->g:Lqge;

    const-string v12, "setKeyboardTypeChanged %s -> %s [SDG]"

    invoke-interface {v10, v12, v11, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    :cond_3
    iput-boolean v3, v5, Liqo;->f:Z

    const/4 v10, 0x0

    iput-boolean v10, v5, Liqo;->e:Z

    iput-object v6, v5, Liqo;->g:Lqge;

    .line 14
    invoke-virtual {v5}, Liqo;->d()Z

    move-result v6

    if-eqz v6, :cond_4

    .line 15
    invoke-virtual {v2}, Liqf;->e()V

    :cond_4
    iget-object v6, v2, Liqf;->h:Litc;

    .line 16
    invoke-interface {v6}, Litc;->f()V

    .line 17
    invoke-virtual {v2}, Liqf;->a()Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    move-result-object v11

    if-eqz v11, :cond_c

    iget-object v11, v2, Liqf;->g:Lipq;

    .line 18
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->r()Z

    move-result v12

    iget-object v13, v5, Liqo;->l:Lipm;

    iput-object v1, v11, Lipq;->b:Landroid/view/inputmethod/EditorInfo;

    iput-object v0, v11, Lipq;->e:Lpho;

    iput-boolean v12, v11, Lipq;->g:Z

    iput-object v13, v11, Lipq;->f:Lipm;

    iget-object v1, v11, Lipq;->b:Landroid/view/inputmethod/EditorInfo;

    iget-object v12, v11, Lipq;->c:Landroid/view/inputmethod/EditorInfo;

    iget-object v13, v11, Lipq;->e:Lpho;

    iget-object v14, v11, Lipq;->d:Lpho;

    if-eqz v12, :cond_b

    if-eqz v1, :cond_b

    if-eqz v14, :cond_b

    if-eqz v13, :cond_b

    .line 19
    invoke-interface {v14}, Lpho;->h()Lskw;

    move-result-object v15

    invoke-interface {v13}, Lpho;->h()Lskw;

    move-result-object v3

    .line 20
    invoke-static {v15, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_6

    sget-object v1, Litv;->a:Litv;

    iget-boolean v3, v1, Litv;->c:Z

    if-eqz v3, :cond_5

    iput-boolean v10, v1, Litv;->c:Z

    sget-object v1, Lkyp;->n:Lkyp;

    goto/16 :goto_0

    :cond_5
    sget-object v1, Lkyp;->h:Lkyp;

    goto/16 :goto_0

    .line 21
    :cond_6
    iget-object v3, v12, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    iget-object v10, v1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    invoke-virtual {v3, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_a

    iget v3, v12, Landroid/view/inputmethod/EditorInfo;->fieldId:I

    iget v10, v1, Landroid/view/inputmethod/EditorInfo;->fieldId:I

    if-ne v3, v10, :cond_a

    iget v3, v12, Landroid/view/inputmethod/EditorInfo;->actionId:I

    iget v10, v1, Landroid/view/inputmethod/EditorInfo;->actionId:I

    if-ne v3, v10, :cond_a

    iget v3, v12, Landroid/view/inputmethod/EditorInfo;->inputType:I

    iget v10, v1, Landroid/view/inputmethod/EditorInfo;->inputType:I

    if-ne v3, v10, :cond_a

    iget-object v3, v11, Lipq;->f:Lipm;

    if-eqz v3, :cond_8

    iget-boolean v10, v3, Lipm;->f:Z

    if-eqz v10, :cond_8

    iget-object v3, v3, Lipm;->j:Lkyd;

    if-nez v3, :cond_7

    const-string v10, "clientType"

    .line 22
    invoke-static {v10}, Lacyo;->i(Ljava/lang/String;)V

    .line 23
    :cond_7
    invoke-static {v3}, Lvki;->be(Lkyd;)Z

    move-result v3

    if-nez v3, :cond_8

    .line 24
    invoke-interface {v14}, Lpho;->q()Ljava/lang/String;

    move-result-object v3

    invoke-interface {v13}, Lpho;->q()Ljava/lang/String;

    move-result-object v10

    invoke-static {v3, v10}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_8

    sget-object v1, Lkyp;->s:Lkyp;

    goto :goto_0

    .line 25
    :cond_8
    iget v1, v1, Landroid/view/inputmethod/EditorInfo;->fieldId:I

    const/4 v3, -0x1

    if-eq v1, v3, :cond_9

    iget-object v1, v11, Lipq;->f:Lipm;

    if-eqz v1, :cond_9

    iget-object v1, v1, Lipm;->i:Lkxf;

    if-eqz v1, :cond_9

    iget-boolean v1, v1, Lkxf;->l:Z

    if-nez v1, :cond_9

    iget-boolean v1, v11, Lipq;->g:Z

    if-nez v1, :cond_9

    iget-boolean v1, v11, Lipq;->h:Z

    if-eqz v1, :cond_9

    sget-object v1, Lkyp;->d:Lkyp;

    goto :goto_0

    :cond_9
    sget-object v1, Lkyp;->e:Lkyp;

    goto :goto_0

    .line 26
    :cond_a
    sget-object v1, Lkyp;->e:Lkyp;

    goto :goto_0

    .line 27
    :cond_b
    sget-object v1, Lkyp;->a:Lkyp;

    :goto_0
    const/4 v3, 0x1

    iput-boolean v3, v11, Lipq;->i:Z

    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    move-result-object v3

    .line 28
    check-cast v3, Lxhd;

    const/16 v4, 0x2c1

    invoke-interface {v3, v7, v8, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v3

    check-cast v3, Lxhd;

    const-string v4, "NgaExtension: interaction type=%s [SDG]"

    invoke-virtual {v1}, Lkyp;->a()I

    move-result v7

    invoke-interface {v3, v4, v7}, Lxhd;->u(Ljava/lang/String;I)V

    iget-object v3, v5, Liqo;->l:Lipm;

    iget-boolean v3, v3, Lipm;->d:Z

    if-eqz v3, :cond_d

    .line 29
    invoke-interface {v6, v1}, Litc;->i(Lkyp;)V

    goto :goto_1

    .line 30
    :cond_c
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    move-result-object v1

    .line 31
    check-cast v1, Lxhd;

    const/16 v3, 0x2c6

    invoke-interface {v1, v7, v8, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    const-string v3, "onActivate: Missing inputManager, cannot send interaction [SDG]"

    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    :cond_d
    :goto_1
    iget-object v1, v2, Liqf;->b:Lirw;

    const/4 v3, 0x1

    iput-boolean v3, v1, Lirw;->g:Z

    .line 33
    invoke-virtual {v1}, Lirw;->c()V

    iget-object v1, v2, Liqf;->c:Lisk;

    iget-object v4, v1, Lisk;->c:Lpgl;

    iget-object v1, v1, Lisk;->d:Lycf;

    .line 34
    invoke-virtual {v4, v1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 35
    invoke-interface {v0}, Lpho;->i()Lskw;

    move-result-object v0

    iget-object v0, v0, Lskw;->n:Ljava/lang/String;

    iput-object v0, v2, Liqf;->o:Ljava/lang/String;

    :cond_e
    return v3
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "NgaExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final gy(Lqge;)V
    .locals 6

    .line 1
    iget-object p0, p0, Liqh;->a:Liqf;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Liqf;->d:Liqo;

    .line 6
    .line 7
    iget-object v1, v0, Liqo;->g:Lqge;

    .line 8
    .line 9
    invoke-static {p1, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    sget-object v1, Liqo;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const/16 v2, 0x65

    .line 24
    .line 25
    const-string v3, "NgaStateManager.java"

    .line 26
    .line 27
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/NgaStateManager"

    .line 28
    .line 29
    const-string v5, "setKeyboardType"

    .line 30
    .line 31
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    check-cast v1, Lxhd;

    .line 36
    .line 37
    iget-object v2, v0, Liqo;->g:Lqge;

    .line 38
    .line 39
    const-string v3, "setKeyboardTypeChanged %s -> %s [SDG]"

    .line 40
    .line 41
    invoke-interface {v1, v3, v2, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    :cond_0
    iput-object p1, v0, Liqo;->g:Lqge;

    .line 45
    .line 46
    invoke-virtual {v0}, Liqo;->d()Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-eqz v1, :cond_1

    .line 51
    .line 52
    invoke-virtual {p0}, Liqf;->e()V

    .line 53
    .line 54
    .line 55
    iget-object v0, v0, Liqo;->l:Lipm;

    .line 56
    .line 57
    iget-boolean v0, v0, Lipm;->h:Z

    .line 58
    .line 59
    if-nez v0, :cond_1

    .line 60
    .line 61
    sget-object v0, Liqf;->a:Lxhg;

    .line 62
    .line 63
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    check-cast v0, Lxhd;

    .line 68
    .line 69
    const/16 v1, 0x29e

    .line 70
    .line 71
    const-string v2, "NgaExtension.java"

    .line 72
    .line 73
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 74
    .line 75
    const-string v4, "onCurrentKeyboardTypeChanged"

    .line 76
    .line 77
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Lxhd;

    .line 82
    .line 83
    const-string v1, "unsupported keyboard type %s, dismissing dictation [SDG]"

    .line 84
    .line 85
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    iget-object p0, p0, Liqf;->h:Litc;

    .line 89
    .line 90
    invoke-interface {p0}, Litc;->g()V

    .line 91
    .line 92
    .line 93
    :cond_1
    return-void
.end method

.method public final hp()V
    .locals 6

    .line 1
    iget-object v0, p0, Liqh;->a:Liqf;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    sget-object v1, Liqf;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Lxhd;

    .line 12
    .line 13
    const/16 v2, 0x2d0

    .line 14
    .line 15
    const-string v3, "NgaExtension.java"

    .line 16
    .line 17
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 18
    .line 19
    const-string v5, "onDeactivate"

    .line 20
    .line 21
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lxhd;

    .line 26
    .line 27
    const-string v2, "NgaExtension#onDeactivate [SDG]"

    .line 28
    .line 29
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sget-object v1, Lsnk;->Q:Lomh;

    .line 33
    .line 34
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Ljava/lang/Boolean;

    .line 39
    .line 40
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-eqz v1, :cond_0

    .line 45
    .line 46
    iget-object v1, v0, Liqf;->E:Lljj;

    .line 47
    .line 48
    invoke-virtual {v1}, Lljj;->d()V

    .line 49
    .line 50
    .line 51
    :cond_0
    iget-object v1, v0, Liqf;->i:Lisn;

    .line 52
    .line 53
    if-eqz v1, :cond_1

    .line 54
    .line 55
    invoke-interface {v1}, Lisn;->b()V

    .line 56
    .line 57
    .line 58
    :cond_1
    iget-object v1, v0, Liqf;->g:Lipq;

    .line 59
    .line 60
    iget-object v2, v0, Liqf;->m:Landroid/view/inputmethod/EditorInfo;

    .line 61
    .line 62
    iget-object v3, v0, Liqf;->l:Lpho;

    .line 63
    .line 64
    iput-object v2, v1, Lipq;->c:Landroid/view/inputmethod/EditorInfo;

    .line 65
    .line 66
    iput-object v3, v1, Lipq;->d:Lpho;

    .line 67
    .line 68
    iget-boolean v2, v1, Lipq;->g:Z

    .line 69
    .line 70
    iput-boolean v2, v1, Lipq;->h:Z

    .line 71
    .line 72
    const/4 v2, 0x0

    .line 73
    iput-boolean v2, v1, Lipq;->i:Z

    .line 74
    .line 75
    iget-object v1, v0, Liqf;->C:Lity;

    .line 76
    .line 77
    const/4 v3, 0x0

    .line 78
    iput-object v3, v1, Lity;->c:Landroid/content/Context;

    .line 79
    .line 80
    iget-object v1, v0, Liqf;->d:Liqo;

    .line 81
    .line 82
    iget-boolean v4, v1, Liqo;->f:Z

    .line 83
    .line 84
    iput-boolean v2, v1, Liqo;->f:Z

    .line 85
    .line 86
    iput-boolean v2, v1, Liqo;->e:Z

    .line 87
    .line 88
    invoke-virtual {v1}, Liqo;->d()Z

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    if-eqz v1, :cond_2

    .line 93
    .line 94
    invoke-virtual {v0}, Liqf;->e()V

    .line 95
    .line 96
    .line 97
    :cond_2
    iget-object v1, v0, Liqf;->h:Litc;

    .line 98
    .line 99
    new-instance v4, Liss;

    .line 100
    .line 101
    invoke-direct {v4, v2}, Liss;-><init>(I)V

    .line 102
    .line 103
    .line 104
    check-cast v1, Lisv;

    .line 105
    .line 106
    const-string v5, "sending keyboard closed event"

    .line 107
    .line 108
    invoke-virtual {v1, v5, v4}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 109
    .line 110
    .line 111
    iget-object v1, v0, Liqf;->b:Lirw;

    .line 112
    .line 113
    invoke-virtual {v1}, Lirw;->b()V

    .line 114
    .line 115
    .line 116
    iget-object v1, v0, Liqf;->c:Lisk;

    .line 117
    .line 118
    invoke-virtual {v1}, Lisk;->d()V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0}, Liqf;->k()V

    .line 122
    .line 123
    .line 124
    iput-object v3, v0, Liqf;->m:Landroid/view/inputmethod/EditorInfo;

    .line 125
    .line 126
    iput-object v3, v0, Liqf;->l:Lpho;

    .line 127
    .line 128
    iput-object v3, v0, Liqf;->F:Lvon;

    .line 129
    .line 130
    iput-boolean v2, v0, Liqf;->n:Z

    .line 131
    .line 132
    :cond_3
    invoke-super {p0}, Lojv;->hp()V

    .line 133
    .line 134
    .line 135
    return-void
.end method

.method public final if()V
    .locals 15

    .line 1
    iget-object v0, p0, Liqh;->b:Lactd;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v2

    .line 7
    check-cast v0, Lisl;

    .line 8
    .line 9
    invoke-virtual {v0}, Lisl;->a()Ljcv;

    .line 10
    .line 11
    .line 12
    move-result-object v9

    .line 13
    iget-object v0, p0, Liqh;->c:Lactd;

    .line 14
    .line 15
    check-cast v0, Lisw;

    .line 16
    .line 17
    invoke-virtual {v0}, Lisw;->a()Lisv;

    .line 18
    .line 19
    .line 20
    move-result-object v8

    .line 21
    iget-object v0, p0, Liqh;->e:Lactd;

    .line 22
    .line 23
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Ltjc;

    .line 28
    .line 29
    iput-object v0, p0, Liqh;->g:Ltjc;

    .line 30
    .line 31
    new-instance v0, Lljj;

    .line 32
    .line 33
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Liqh;->k:Lljj;

    .line 37
    .line 38
    iput-object v9, p0, Liqh;->j:Ljcv;

    .line 39
    .line 40
    iput-object v8, p0, Liqh;->f:Litc;

    .line 41
    .line 42
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    new-instance v1, Lsmp;

    .line 47
    .line 48
    invoke-direct {v1, v9}, Lsmp;-><init>(Ljcv;)V

    .line 49
    .line 50
    .line 51
    const-string v3, "NgaPreferenceManagerNotification.notifyPreferenceManagerLoaded->NotificationCenter.notify"

    .line 52
    .line 53
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    .line 58
    .line 59
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 60
    .line 61
    .line 62
    iget-object v3, p0, Liqh;->h:Lqhw;

    .line 63
    .line 64
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    iget-object v10, p0, Liqh;->d:Lactd;

    .line 69
    .line 70
    iget-object v11, p0, Liqh;->g:Ltjc;

    .line 71
    .line 72
    iget-object v12, p0, Liqh;->k:Lljj;

    .line 73
    .line 74
    new-instance v5, Llut;

    .line 75
    .line 76
    const/4 v0, 0x0

    .line 77
    invoke-direct {v5, v2, v0}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 78
    .line 79
    .line 80
    new-instance v6, Liqo;

    .line 81
    .line 82
    invoke-direct {v6, v9}, Liqo;-><init>(Ljcv;)V

    .line 83
    .line 84
    .line 85
    new-instance v1, Liqf;

    .line 86
    .line 87
    new-instance v7, Lirw;

    .line 88
    .line 89
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    new-instance v13, Lkrq;

    .line 93
    .line 94
    const/4 v14, 0x1

    .line 95
    invoke-direct {v13, v6, v14}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 96
    .line 97
    .line 98
    invoke-direct {v7, v3, v13}, Lirw;-><init>(Lqhw;Lwsj;)V

    .line 99
    .line 100
    .line 101
    invoke-direct/range {v1 .. v12}, Liqf;-><init>(Landroid/content/Context;Lqhw;Loki;Llut;Liqo;Lirw;Litc;Ljcv;Lactd;Ltjc;Lljj;)V

    .line 102
    .line 103
    .line 104
    iput-object v1, v8, Lisv;->h:Liqf;

    .line 105
    .line 106
    sget-object v2, Litd;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 107
    .line 108
    invoke-virtual {v2, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    sget-object v2, Liqf;->a:Lxhg;

    .line 112
    .line 113
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    check-cast v2, Lxhd;

    .line 118
    .line 119
    const/16 v3, 0x163

    .line 120
    .line 121
    const-string v4, "NgaExtension.java"

    .line 122
    .line 123
    const-string v5, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 124
    .line 125
    const-string v6, "onCreate"

    .line 126
    .line 127
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    check-cast v2, Lxhd;

    .line 132
    .line 133
    const-string v3, "onCreate [SDG]"

    .line 134
    .line 135
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v1}, Liqf;->m()Z

    .line 139
    .line 140
    .line 141
    iget-object v2, v1, Liqf;->k:Liql;

    .line 142
    .line 143
    if-eqz v2, :cond_1

    .line 144
    .line 145
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    const-class v4, Lsmu;

    .line 150
    .line 151
    invoke-virtual {v3, v4}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    check-cast v3, Lsmu;

    .line 156
    .line 157
    if-eqz v3, :cond_0

    .line 158
    .line 159
    iget-object v3, v3, Lsmu;->a:Lwze;

    .line 160
    .line 161
    invoke-virtual {v3}, Lwze;->isEmpty()Z

    .line 162
    .line 163
    .line 164
    move-result v4

    .line 165
    if-nez v4, :cond_0

    .line 166
    .line 167
    invoke-virtual {v3}, Lwze;->d()Lwyn;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    invoke-virtual {v0}, Lwyn;->k()Lxfo;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    invoke-virtual {v0}, Lxfo;->next()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Lsml;

    .line 180
    .line 181
    :cond_0
    iput-object v0, v2, Liql;->d:Lsml;

    .line 182
    .line 183
    const-string v0, "NGA"

    .line 184
    .line 185
    invoke-static {v0, v2}, Lsmu;->a(Ljava/lang/String;Lsml;)V

    .line 186
    .line 187
    .line 188
    :cond_1
    iget-object v0, v1, Liqf;->v:Lpmi;

    .line 189
    .line 190
    sget-object v2, Lnqi;->b:Lnqi;

    .line 191
    .line 192
    invoke-virtual {v0, v2}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 193
    .line 194
    .line 195
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    iget-object v3, v1, Liqf;->p:Lqpl;

    .line 200
    .line 201
    const-class v4, Lqor;

    .line 202
    .line 203
    invoke-virtual {v0, v3, v4, v2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 204
    .line 205
    .line 206
    iget-object v0, v1, Liqf;->q:Lqpl;

    .line 207
    .line 208
    const-class v3, Lmvm;

    .line 209
    .line 210
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    invoke-virtual {v4, v0, v3, v2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 215
    .line 216
    .line 217
    iget-object v0, v1, Liqf;->r:Liqe;

    .line 218
    .line 219
    invoke-virtual {v0, v2}, Lphe;->f(Ljava/util/concurrent/Executor;)V

    .line 220
    .line 221
    .line 222
    invoke-static {}, Lsqy;->a()Z

    .line 223
    .line 224
    .line 225
    move-result v0

    .line 226
    if-eqz v0, :cond_2

    .line 227
    .line 228
    iget-object v0, v1, Liqf;->w:Liqj;

    .line 229
    .line 230
    invoke-virtual {v0, v2}, Lipv;->d(Ljava/util/concurrent/Executor;)V

    .line 231
    .line 232
    .line 233
    iput-boolean v14, v1, Liqf;->x:Z

    .line 234
    .line 235
    :cond_2
    iget-object v0, v1, Liqf;->t:Lpgl;

    .line 236
    .line 237
    invoke-virtual {v0, v2}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 238
    .line 239
    .line 240
    iget-object v0, v1, Liqf;->u:Lsgq;

    .line 241
    .line 242
    invoke-virtual {v0, v2}, Lsgq;->c(Ljava/util/concurrent/Executor;)V

    .line 243
    .line 244
    .line 245
    sget-object v0, Lsnk;->W:Lomh;

    .line 246
    .line 247
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    check-cast v0, Ljava/lang/Boolean;

    .line 252
    .line 253
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 254
    .line 255
    .line 256
    move-result v0

    .line 257
    if-eqz v0, :cond_3

    .line 258
    .line 259
    iget-object v0, v1, Liqf;->s:Lrjg;

    .line 260
    .line 261
    invoke-virtual {v0, v2}, Lrjg;->f(Ljava/util/concurrent/Executor;)V

    .line 262
    .line 263
    .line 264
    :cond_3
    iget-object v0, v1, Liqf;->C:Lity;

    .line 265
    .line 266
    iget-object v2, v0, Lity;->a:Lkny;

    .line 267
    .line 268
    new-instance v3, Lgjt;

    .line 269
    .line 270
    const/4 v4, 0x7

    .line 271
    invoke-direct {v3, v0, v4}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 272
    .line 273
    .line 274
    iput-object v3, v2, Lkny;->d:Ljava/lang/Runnable;

    .line 275
    .line 276
    invoke-virtual {v2}, Lkny;->f()V

    .line 277
    .line 278
    .line 279
    iput-object v1, p0, Liqh;->a:Liqf;

    .line 280
    .line 281
    iget-object p0, p0, Liqh;->i:Lmtp;

    .line 282
    .line 283
    sget-object v0, Lnqi;->a:Lnqi;

    .line 284
    .line 285
    invoke-virtual {p0, v0}, Lmtp;->f(Ljava/util/concurrent/Executor;)V

    .line 286
    .line 287
    .line 288
    return-void

    .line 289
    :catchall_0
    move-exception v0

    .line 290
    move-object p0, v0

    .line 291
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 292
    .line 293
    .line 294
    throw p0
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    iget-object p2, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    if-eq p1, p2, :cond_0

    .line 6
    .line 7
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 8
    .line 9
    iget-object p0, p0, Liqh;->a:Liqf;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    iput-object p1, p0, Liqf;->m:Landroid/view/inputmethod/EditorInfo;

    .line 14
    .line 15
    iget-object p0, p0, Liqf;->h:Litc;

    .line 16
    .line 17
    sget-object p1, Lkyp;->e:Lkyp;

    .line 18
    .line 19
    invoke-interface {p0, p1}, Litc;->i(Lkyp;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 9

    .line 1
    iget-object p0, p0, Liqh;->a:Liqf;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_15

    .line 5
    .line 6
    invoke-virtual {p1}, Lojj;->k()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    iget-object v1, p1, Lojj;->a:Lqdz;

    .line 13
    .line 14
    sget-object v2, Lqdz;->i:Lqdz;

    .line 15
    .line 16
    if-eq v1, v2, :cond_15

    .line 17
    .line 18
    :cond_0
    iget-object v1, p1, Lojj;->b:[Lqey;

    .line 19
    .line 20
    aget-object v1, v1, v0

    .line 21
    .line 22
    iget v2, v1, Lqey;->c:I

    .line 23
    .line 24
    const/16 v3, -0x2726

    .line 25
    .line 26
    if-eq v2, v3, :cond_15

    .line 27
    .line 28
    invoke-virtual {p0}, Liqf;->a()Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    if-eqz v4, :cond_15

    .line 33
    .line 34
    invoke-virtual {p0}, Liqf;->m()Z

    .line 35
    .line 36
    .line 37
    move-result v5

    .line 38
    if-eqz v5, :cond_15

    .line 39
    .line 40
    iget-object v5, p0, Liqf;->G:Llut;

    .line 41
    .line 42
    invoke-virtual {v5}, Llut;->H()Z

    .line 43
    .line 44
    .line 45
    move-result v5

    .line 46
    if-nez v5, :cond_1

    .line 47
    .line 48
    sget-object v5, Lsnk;->Q:Lomh;

    .line 49
    .line 50
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    check-cast v5, Ljava/lang/Boolean;

    .line 55
    .line 56
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 57
    .line 58
    .line 59
    move-result v5

    .line 60
    if-eqz v5, :cond_15

    .line 61
    .line 62
    :cond_1
    iget-object v5, p0, Liqf;->d:Liqo;

    .line 63
    .line 64
    iget-object v6, v5, Liqo;->l:Lipm;

    .line 65
    .line 66
    iget-boolean v6, v6, Lipm;->d:Z

    .line 67
    .line 68
    if-eqz v6, :cond_15

    .line 69
    .line 70
    const/4 v6, 0x4

    .line 71
    const/4 v7, 0x2

    .line 72
    const/4 v8, 0x1

    .line 73
    sparse-switch v2, :sswitch_data_0

    .line 74
    .line 75
    .line 76
    goto/16 :goto_4

    .line 77
    .line 78
    :sswitch_0
    sget-object v1, Labna;->f:Labna;

    .line 79
    .line 80
    iget-object v5, p0, Liqf;->o:Ljava/lang/String;

    .line 81
    .line 82
    invoke-virtual {p0, v1, v5}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    iget-object v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->j:Lj$/util/Optional;

    .line 86
    .line 87
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 88
    .line 89
    .line 90
    move-result v5

    .line 91
    if-ne v8, v5, :cond_3

    .line 92
    .line 93
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    check-cast v1, Lhez;

    .line 98
    .line 99
    iget-object v5, v1, Lhez;->q:Liqr;

    .line 100
    .line 101
    if-eqz v5, :cond_2

    .line 102
    .line 103
    invoke-interface {v5}, Liqr;->e()V

    .line 104
    .line 105
    .line 106
    :cond_2
    invoke-virtual {v1, v7}, Lhez;->h(I)V

    .line 107
    .line 108
    .line 109
    :cond_3
    sget-object v1, Lipj;->d:Lomh;

    .line 110
    .line 111
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v1

    .line 115
    check-cast v1, Ljava/lang/Long;

    .line 116
    .line 117
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 118
    .line 119
    .line 120
    move-result-wide v5

    .line 121
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->i()V

    .line 122
    .line 123
    .line 124
    iget-boolean v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->m:Z

    .line 125
    .line 126
    if-eqz v1, :cond_5

    .line 127
    .line 128
    invoke-static {}, Lirn;->a()Lpfx;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    invoke-virtual {v1}, Lpfx;->m()Z

    .line 133
    .line 134
    .line 135
    move-result v1

    .line 136
    if-nez v1, :cond_5

    .line 137
    .line 138
    invoke-static {}, Lirn;->a()Lpfx;

    .line 139
    .line 140
    .line 141
    move-result-object v1

    .line 142
    invoke-virtual {v1}, Lpfx;->d()I

    .line 143
    .line 144
    .line 145
    move-result v1

    .line 146
    if-lez v1, :cond_5

    .line 147
    .line 148
    long-to-int v1, v5

    .line 149
    const/16 v5, -0x2796

    .line 150
    .line 151
    if-eq v1, v8, :cond_4

    .line 152
    .line 153
    if-ne v1, v7, :cond_5

    .line 154
    .line 155
    iget-boolean v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->o:Z

    .line 156
    .line 157
    if-eqz v1, :cond_5

    .line 158
    .line 159
    iput-boolean v8, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->p:Z

    .line 160
    .line 161
    invoke-virtual {v4, v5}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->m(I)V

    .line 162
    .line 163
    .line 164
    goto :goto_0

    .line 165
    :cond_4
    invoke-virtual {v4, v5}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->m(I)V

    .line 166
    .line 167
    .line 168
    iput-boolean v8, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->p:Z

    .line 169
    .line 170
    :goto_0
    move v1, v8

    .line 171
    goto :goto_1

    .line 172
    :cond_5
    move v1, v0

    .line 173
    :goto_1
    iget-object v4, p0, Liqf;->h:Litc;

    .line 174
    .line 175
    sget-object v5, Lkyp;->m:Lkyp;

    .line 176
    .line 177
    invoke-interface {v4, v5}, Litc;->i(Lkyp;)V

    .line 178
    .line 179
    .line 180
    goto/16 :goto_6

    .line 181
    .line 182
    :sswitch_1
    iget-object v1, p0, Liqf;->h:Litc;

    .line 183
    .line 184
    sget-object v4, Lkyp;->o:Lkyp;

    .line 185
    .line 186
    invoke-interface {v1, v4}, Litc;->i(Lkyp;)V

    .line 187
    .line 188
    .line 189
    goto/16 :goto_5

    .line 190
    .line 191
    :sswitch_2
    iget-object v5, v5, Liqo;->l:Lipm;

    .line 192
    .line 193
    invoke-virtual {v5}, Lipm;->d()Z

    .line 194
    .line 195
    .line 196
    move-result v5

    .line 197
    if-eqz v5, :cond_6

    .line 198
    .line 199
    sget-object v5, Labna;->f:Labna;

    .line 200
    .line 201
    iget-object v6, p0, Liqf;->o:Ljava/lang/String;

    .line 202
    .line 203
    invoke-virtual {p0, v5, v6}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    sget-object v5, Lnqi;->b:Lnqi;

    .line 207
    .line 208
    new-instance v6, Liov;

    .line 209
    .line 210
    invoke-direct {v6, p0, v4, v7}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 211
    .line 212
    .line 213
    invoke-interface {v5, v6}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 214
    .line 215
    .line 216
    :cond_6
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 217
    .line 218
    instance-of v4, v1, Ltoi;

    .line 219
    .line 220
    if-eqz v4, :cond_e

    .line 221
    .line 222
    check-cast v1, Ltoi;

    .line 223
    .line 224
    iget-object v1, v1, Ltoi;->a:Lozm;

    .line 225
    .line 226
    iget-object v1, v1, Lozm;->m:Ljava/lang/Object;

    .line 227
    .line 228
    instance-of v4, v1, Lgdc;

    .line 229
    .line 230
    if-eqz v4, :cond_e

    .line 231
    .line 232
    check-cast v1, Lgdc;

    .line 233
    .line 234
    invoke-interface {v1}, Lgdc;->c()Lzeg;

    .line 235
    .line 236
    .line 237
    move-result-object v1

    .line 238
    iget v1, v1, Lzeg;->d:I

    .line 239
    .line 240
    invoke-static {v1}, Lzdq;->b(I)Lzdq;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    if-nez v1, :cond_7

    .line 245
    .line 246
    sget-object v1, Lzdq;->a:Lzdq;

    .line 247
    .line 248
    :cond_7
    sget-object v4, Lzdq;->E:Lzdq;

    .line 249
    .line 250
    if-ne v1, v4, :cond_e

    .line 251
    .line 252
    sget-object v1, Lkyl;->g:Lkyl;

    .line 253
    .line 254
    invoke-virtual {p0, v1}, Liqf;->l(Lkyl;)V

    .line 255
    .line 256
    .line 257
    goto/16 :goto_5

    .line 258
    .line 259
    :sswitch_3
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 260
    .line 261
    instance-of v4, v1, Ljava/lang/String;

    .line 262
    .line 263
    if-eqz v4, :cond_8

    .line 264
    .line 265
    check-cast v1, Ljava/lang/String;

    .line 266
    .line 267
    goto :goto_2

    .line 268
    :cond_8
    const/4 v1, 0x0

    .line 269
    :goto_2
    invoke-static {v1}, Lqua;->e(Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    goto/16 :goto_5

    .line 273
    .line 274
    :sswitch_4
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 275
    .line 276
    instance-of v4, v1, Ljava/lang/String;

    .line 277
    .line 278
    if-eqz v4, :cond_e

    .line 279
    .line 280
    check-cast v1, Ljava/lang/String;

    .line 281
    .line 282
    const-string v4, "SEND"

    .line 283
    .line 284
    invoke-static {v4, v1}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 285
    .line 286
    .line 287
    move-result v1

    .line 288
    if-eqz v1, :cond_e

    .line 289
    .line 290
    iget-object v1, p0, Liqf;->C:Lity;

    .line 291
    .line 292
    iget-object v1, v1, Lity;->b:Liuc;

    .line 293
    .line 294
    iput-boolean v0, v1, Liuc;->e:Z

    .line 295
    .line 296
    goto/16 :goto_5

    .line 297
    .line 298
    :sswitch_5
    sget-object v1, Labna;->f:Labna;

    .line 299
    .line 300
    iget-object v4, p0, Liqf;->o:Ljava/lang/String;

    .line 301
    .line 302
    invoke-virtual {p0, v1, v4}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    :sswitch_6
    iget-object v1, p0, Liqf;->h:Litc;

    .line 306
    .line 307
    sget-object v4, Lkyp;->b:Lkyp;

    .line 308
    .line 309
    invoke-interface {v1, v4}, Litc;->i(Lkyp;)V

    .line 310
    .line 311
    .line 312
    goto/16 :goto_5

    .line 313
    .line 314
    :sswitch_7
    iget-object v1, v5, Liqo;->l:Lipm;

    .line 315
    .line 316
    invoke-virtual {v1}, Lipm;->d()Z

    .line 317
    .line 318
    .line 319
    move-result v1

    .line 320
    if-eqz v1, :cond_e

    .line 321
    .line 322
    sget-object v1, Labna;->f:Labna;

    .line 323
    .line 324
    iget-object v4, p0, Liqf;->o:Ljava/lang/String;

    .line 325
    .line 326
    invoke-virtual {p0, v1, v4}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    iget-object v1, p0, Liqf;->h:Litc;

    .line 330
    .line 331
    sget-object v4, Lkyp;->b:Lkyp;

    .line 332
    .line 333
    invoke-interface {v1, v4}, Litc;->i(Lkyp;)V

    .line 334
    .line 335
    .line 336
    goto/16 :goto_5

    .line 337
    .line 338
    :sswitch_8
    iget-boolean v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->p:Z

    .line 339
    .line 340
    if-eqz v1, :cond_e

    .line 341
    .line 342
    iput-boolean v0, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->p:Z

    .line 343
    .line 344
    goto/16 :goto_3

    .line 345
    .line 346
    :sswitch_9
    sget-object v1, Labna;->f:Labna;

    .line 347
    .line 348
    iget-object v4, p0, Liqf;->o:Ljava/lang/String;

    .line 349
    .line 350
    invoke-virtual {p0, v1, v4}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    iget-object v1, p0, Liqf;->C:Lity;

    .line 354
    .line 355
    invoke-virtual {v1}, Lity;->a()V

    .line 356
    .line 357
    .line 358
    goto/16 :goto_5

    .line 359
    .line 360
    :sswitch_a
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 361
    .line 362
    instance-of v5, v1, Ljava/lang/Boolean;

    .line 363
    .line 364
    if-eqz v5, :cond_e

    .line 365
    .line 366
    check-cast v1, Ljava/lang/Boolean;

    .line 367
    .line 368
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 369
    .line 370
    .line 371
    move-result v1

    .line 372
    iput-boolean v1, p0, Liqf;->n:Z

    .line 373
    .line 374
    iget-object v5, p0, Liqf;->h:Litc;

    .line 375
    .line 376
    new-instance v6, Lkrj;

    .line 377
    .line 378
    invoke-direct {v6, v1, v8}, Lkrj;-><init>(ZI)V

    .line 379
    .line 380
    .line 381
    check-cast v5, Lisv;

    .line 382
    .line 383
    const-string v1, "sending undoability update"

    .line 384
    .line 385
    invoke-virtual {v5, v1, v6}, Lisv;->c(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 386
    .line 387
    .line 388
    iget-boolean v1, p0, Liqf;->n:Z

    .line 389
    .line 390
    iput-boolean v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->t:Z

    .line 391
    .line 392
    goto/16 :goto_5

    .line 393
    .line 394
    :sswitch_b
    iget-object v1, v5, Liqo;->l:Lipm;

    .line 395
    .line 396
    invoke-virtual {v1}, Lipm;->d()Z

    .line 397
    .line 398
    .line 399
    move-result v1

    .line 400
    if-eqz v1, :cond_e

    .line 401
    .line 402
    sget-object v1, Labna;->f:Labna;

    .line 403
    .line 404
    iget-object v5, p0, Liqf;->o:Ljava/lang/String;

    .line 405
    .line 406
    invoke-virtual {p0, v1, v5}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    iget-object v1, p0, Liqf;->h:Litc;

    .line 410
    .line 411
    sget-object v5, Lkyp;->b:Lkyp;

    .line 412
    .line 413
    invoke-interface {v1, v5}, Litc;->i(Lkyp;)V

    .line 414
    .line 415
    .line 416
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->e()V

    .line 417
    .line 418
    .line 419
    goto/16 :goto_5

    .line 420
    .line 421
    :sswitch_c
    iget-object v1, v5, Liqo;->l:Lipm;

    .line 422
    .line 423
    iget-boolean v1, v1, Lipm;->f:Z

    .line 424
    .line 425
    if-eqz v1, :cond_e

    .line 426
    .line 427
    sget-object v1, Labna;->f:Labna;

    .line 428
    .line 429
    iget-object v5, p0, Liqf;->o:Ljava/lang/String;

    .line 430
    .line 431
    invoke-virtual {p0, v1, v5}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 432
    .line 433
    .line 434
    iget-object v1, p0, Liqf;->h:Litc;

    .line 435
    .line 436
    sget-object v5, Lkyp;->b:Lkyp;

    .line 437
    .line 438
    invoke-interface {v1, v5}, Litc;->i(Lkyp;)V

    .line 439
    .line 440
    .line 441
    iget-boolean v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->n:Z

    .line 442
    .line 443
    if-eqz v1, :cond_e

    .line 444
    .line 445
    iget-object v1, v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->k:Lwsj;

    .line 446
    .line 447
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 448
    .line 449
    .line 450
    move-result-object v1

    .line 451
    check-cast v1, Lipm;

    .line 452
    .line 453
    iget-object v1, v1, Lipm;->j:Lkyd;

    .line 454
    .line 455
    invoke-static {v1}, Lvki;->bf(Lkyd;)Z

    .line 456
    .line 457
    .line 458
    move-result v1

    .line 459
    if-nez v1, :cond_9

    .line 460
    .line 461
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->k()V

    .line 462
    .line 463
    .line 464
    goto/16 :goto_5

    .line 465
    .line 466
    :cond_9
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->i()V

    .line 467
    .line 468
    .line 469
    goto/16 :goto_5

    .line 470
    .line 471
    :sswitch_d
    sget-object v5, Lsnk;->Q:Lomh;

    .line 472
    .line 473
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 474
    .line 475
    .line 476
    move-result-object v5

    .line 477
    check-cast v5, Ljava/lang/Boolean;

    .line 478
    .line 479
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 480
    .line 481
    .line 482
    move-result v5

    .line 483
    if-eqz v5, :cond_b

    .line 484
    .line 485
    iget-object v1, p0, Liqf;->E:Lljj;

    .line 486
    .line 487
    iget-object v4, p0, Liqf;->f:Landroid/content/Context;

    .line 488
    .line 489
    iget-object v5, p0, Liqf;->D:Loki;

    .line 490
    .line 491
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    new-instance v6, Lirf;

    .line 495
    .line 496
    invoke-direct {v6, v5, v8}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 497
    .line 498
    .line 499
    iget-object v5, p0, Liqf;->z:Lqhw;

    .line 500
    .line 501
    invoke-virtual {v1, v4, v6, v5}, Lljj;->b(Landroid/content/Context;Ljava/util/function/Consumer;Lqhw;)V

    .line 502
    .line 503
    .line 504
    goto :goto_3

    .line 505
    :sswitch_e
    iget-object v1, v5, Liqo;->l:Lipm;

    .line 506
    .line 507
    iget-boolean v1, v1, Lipm;->f:Z

    .line 508
    .line 509
    if-eqz v1, :cond_e

    .line 510
    .line 511
    iget-object v1, p0, Liqf;->h:Litc;

    .line 512
    .line 513
    invoke-interface {v1}, Litc;->g()V

    .line 514
    .line 515
    .line 516
    :goto_3
    move v1, v8

    .line 517
    goto/16 :goto_6

    .line 518
    .line 519
    :sswitch_f
    iget-object v1, p0, Liqf;->C:Lity;

    .line 520
    .line 521
    invoke-virtual {v1}, Lity;->a()V

    .line 522
    .line 523
    .line 524
    goto/16 :goto_5

    .line 525
    .line 526
    :sswitch_10
    sget-object v5, Lsnk;->Q:Lomh;

    .line 527
    .line 528
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 529
    .line 530
    .line 531
    move-result-object v5

    .line 532
    check-cast v5, Ljava/lang/Boolean;

    .line 533
    .line 534
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 535
    .line 536
    .line 537
    move-result v5

    .line 538
    if-eqz v5, :cond_a

    .line 539
    .line 540
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 541
    .line 542
    instance-of v5, v1, Lpgc;

    .line 543
    .line 544
    if-eqz v5, :cond_a

    .line 545
    .line 546
    check-cast v1, Lpgc;

    .line 547
    .line 548
    sget-object v5, Lpgb;->f:Lpgb;

    .line 549
    .line 550
    new-instance v7, Lwza;

    .line 551
    .line 552
    invoke-direct {v7, v6}, Lwza;-><init>(I)V

    .line 553
    .line 554
    .line 555
    invoke-static {v5, v7}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 556
    .line 557
    .line 558
    move-result-object v5

    .line 559
    invoke-virtual {v1, v5}, Lpgc;->equals(Ljava/lang/Object;)Z

    .line 560
    .line 561
    .line 562
    move-result v5

    .line 563
    if-nez v5, :cond_e

    .line 564
    .line 565
    invoke-static {v1}, Lozr;->k(Lpgc;)Z

    .line 566
    .line 567
    .line 568
    move-result v1

    .line 569
    if-nez v1, :cond_e

    .line 570
    .line 571
    :cond_a
    sget-object v1, Labna;->f:Labna;

    .line 572
    .line 573
    iget-object v5, p0, Liqf;->o:Ljava/lang/String;

    .line 574
    .line 575
    invoke-virtual {p0, v1, v5}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 576
    .line 577
    .line 578
    iget-object v1, p0, Liqf;->h:Litc;

    .line 579
    .line 580
    sget-object v5, Lkyp;->c:Lkyp;

    .line 581
    .line 582
    invoke-interface {v1, v5}, Litc;->i(Lkyp;)V

    .line 583
    .line 584
    .line 585
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->e()V

    .line 586
    .line 587
    .line 588
    goto :goto_5

    .line 589
    :sswitch_11
    sget-object v5, Labna;->f:Labna;

    .line 590
    .line 591
    iget-object v6, p0, Liqf;->o:Ljava/lang/String;

    .line 592
    .line 593
    invoke-virtual {p0, v5, v6}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 594
    .line 595
    .line 596
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 597
    .line 598
    instance-of v5, v1, Ljava/lang/String;

    .line 599
    .line 600
    if-eqz v5, :cond_e

    .line 601
    .line 602
    check-cast v1, Ljava/lang/String;

    .line 603
    .line 604
    iget-object v1, p0, Liqf;->h:Litc;

    .line 605
    .line 606
    invoke-virtual {p0, v1, v4}, Liqf;->n(Litc;Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;)V

    .line 607
    .line 608
    .line 609
    goto :goto_5

    .line 610
    :sswitch_12
    iget-object v1, p0, Liqf;->h:Litc;

    .line 611
    .line 612
    sget-object v4, Lkyp;->p:Lkyp;

    .line 613
    .line 614
    invoke-interface {v1, v4}, Litc;->i(Lkyp;)V

    .line 615
    .line 616
    .line 617
    goto :goto_5

    .line 618
    :cond_b
    :goto_4
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 619
    .line 620
    if-lez v2, :cond_e

    .line 621
    .line 622
    if-eq v2, v6, :cond_e

    .line 623
    .line 624
    sget-object v5, Lsnk;->Q:Lomh;

    .line 625
    .line 626
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 627
    .line 628
    .line 629
    move-result-object v5

    .line 630
    check-cast v5, Ljava/lang/Boolean;

    .line 631
    .line 632
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 633
    .line 634
    .line 635
    move-result v5

    .line 636
    if-eqz v5, :cond_c

    .line 637
    .line 638
    if-nez v1, :cond_c

    .line 639
    .line 640
    const/16 v5, 0x42

    .line 641
    .line 642
    if-ne v2, v5, :cond_e

    .line 643
    .line 644
    move v2, v5

    .line 645
    :cond_c
    instance-of v5, v1, Ljava/lang/String;

    .line 646
    .line 647
    if-eqz v5, :cond_d

    .line 648
    .line 649
    check-cast v1, Ljava/lang/String;

    .line 650
    .line 651
    :cond_d
    iget-object v1, p0, Liqf;->h:Litc;

    .line 652
    .line 653
    invoke-virtual {p0, v1, v4}, Liqf;->n(Litc;Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;)V

    .line 654
    .line 655
    .line 656
    :cond_e
    :goto_5
    :sswitch_13
    move v1, v0

    .line 657
    :goto_6
    iget-object v4, p0, Liqf;->C:Lity;

    .line 658
    .line 659
    iget-object v4, v4, Lity;->a:Lkny;

    .line 660
    .line 661
    iget-object v5, v4, Lkny;->b:Lkoa;

    .line 662
    .line 663
    if-eqz v5, :cond_12

    .line 664
    .line 665
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 666
    .line 667
    .line 668
    move-result-object v5

    .line 669
    if-eqz v5, :cond_f

    .line 670
    .line 671
    iget v0, v5, Lqey;->c:I

    .line 672
    .line 673
    :cond_f
    iget v5, p1, Lojj;->w:I

    .line 674
    .line 675
    if-eq v5, v8, :cond_12

    .line 676
    .line 677
    iget-object v5, p1, Lojj;->a:Lqdz;

    .line 678
    .line 679
    sget-object v6, Lqdz;->h:Lqdz;

    .line 680
    .line 681
    if-eq v5, v6, :cond_12

    .line 682
    .line 683
    sget-object v6, Lqdz;->i:Lqdz;

    .line 684
    .line 685
    if-eq v5, v6, :cond_12

    .line 686
    .line 687
    sget-object v6, Lqdz;->j:Lqdz;

    .line 688
    .line 689
    if-eq v5, v6, :cond_12

    .line 690
    .line 691
    invoke-static {v0}, Lkvl;->z(I)Z

    .line 692
    .line 693
    .line 694
    move-result v5

    .line 695
    if-nez v5, :cond_12

    .line 696
    .line 697
    sget-object v5, Lsnk;->af:Lomh;

    .line 698
    .line 699
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 700
    .line 701
    .line 702
    move-result-object v5

    .line 703
    check-cast v5, Ljava/lang/Boolean;

    .line 704
    .line 705
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 706
    .line 707
    .line 708
    move-result v5

    .line 709
    if-eqz v5, :cond_10

    .line 710
    .line 711
    const/16 v5, -0x27d5

    .line 712
    .line 713
    if-eq v0, v5, :cond_12

    .line 714
    .line 715
    const/16 v5, -0x27cc

    .line 716
    .line 717
    if-eq v0, v5, :cond_12

    .line 718
    .line 719
    if-eq v0, v3, :cond_12

    .line 720
    .line 721
    const/16 v3, -0x271b

    .line 722
    .line 723
    if-eq v0, v3, :cond_12

    .line 724
    .line 725
    const/16 v3, -0x2710

    .line 726
    .line 727
    if-eq v0, v3, :cond_12

    .line 728
    .line 729
    :cond_10
    iget p1, p1, Lojj;->h:I

    .line 730
    .line 731
    invoke-static {p1}, Landroid/view/KeyEvent;->normalizeMetaState(I)I

    .line 732
    .line 733
    .line 734
    move-result p1

    .line 735
    const v3, 0x770f3

    .line 736
    .line 737
    .line 738
    and-int/2addr p1, v3

    .line 739
    if-nez p1, :cond_12

    .line 740
    .line 741
    sget-object p1, Lsnk;->Q:Lomh;

    .line 742
    .line 743
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 744
    .line 745
    .line 746
    move-result-object p1

    .line 747
    check-cast p1, Ljava/lang/Boolean;

    .line 748
    .line 749
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 750
    .line 751
    .line 752
    move-result p1

    .line 753
    if-eqz p1, :cond_11

    .line 754
    .line 755
    const p1, -0x9c47

    .line 756
    .line 757
    .line 758
    if-eq v0, p1, :cond_12

    .line 759
    .line 760
    :cond_11
    invoke-static {}, Lkny;->b()Lqgi;

    .line 761
    .line 762
    .line 763
    move-result-object p1

    .line 764
    invoke-virtual {v4, p1}, Lkny;->a(Lqgi;)Lkno;

    .line 765
    .line 766
    .line 767
    move-result-object p1

    .line 768
    if-eqz p1, :cond_12

    .line 769
    .line 770
    invoke-interface {p1}, Lkno;->v()V

    .line 771
    .line 772
    .line 773
    invoke-interface {p1}, Lkno;->w()V

    .line 774
    .line 775
    .line 776
    :cond_12
    iget-object p0, p0, Liqf;->g:Lipq;

    .line 777
    .line 778
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->r()Z

    .line 779
    .line 780
    .line 781
    move-result p1

    .line 782
    iget-boolean v0, p0, Lipq;->i:Z

    .line 783
    .line 784
    if-eqz v0, :cond_14

    .line 785
    .line 786
    sget-object v0, Lipq;->a:Lxaf;

    .line 787
    .line 788
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 789
    .line 790
    .line 791
    move-result-object v2

    .line 792
    invoke-virtual {v0, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 793
    .line 794
    .line 795
    move-result v0

    .line 796
    if-nez v0, :cond_13

    .line 797
    .line 798
    goto :goto_7

    .line 799
    :cond_13
    iput-boolean p1, p0, Lipq;->g:Z

    .line 800
    .line 801
    :cond_14
    :goto_7
    move v0, v1

    .line 802
    :cond_15
    return v0

    .line 803
    :sswitch_data_0
    .sparse-switch
        -0x493e6 -> :sswitch_12
        -0xea61 -> :sswitch_11
        -0xc354 -> :sswitch_10
        -0xc353 -> :sswitch_10
        -0xc351 -> :sswitch_10
        -0x9c42 -> :sswitch_f
        -0x9c40 -> :sswitch_e
        -0x27ce -> :sswitch_d
        -0x279e -> :sswitch_c
        -0x279d -> :sswitch_b
        -0x279a -> :sswitch_a
        -0x2797 -> :sswitch_13
        -0x2796 -> :sswitch_13
        -0x2795 -> :sswitch_13
        -0x2791 -> :sswitch_e
        -0x278e -> :sswitch_10
        -0x276a -> :sswitch_13
        -0x2752 -> :sswitch_9
        -0x274d -> :sswitch_10
        -0x274c -> :sswitch_13
        -0x274b -> :sswitch_13
        -0x274a -> :sswitch_13
        -0x2747 -> :sswitch_8
        -0x2746 -> :sswitch_10
        -0x2745 -> :sswitch_10
        -0x2744 -> :sswitch_7
        -0x2743 -> :sswitch_10
        -0x2742 -> :sswitch_10
        -0x273b -> :sswitch_11
        -0x272d -> :sswitch_5
        -0x272c -> :sswitch_6
        -0x272b -> :sswitch_11
        -0x2722 -> :sswitch_4
        -0x271b -> :sswitch_3
        -0x2719 -> :sswitch_11
        -0x2712 -> :sswitch_2
        0x4 -> :sswitch_1
        0x43 -> :sswitch_0
    .end sparse-switch
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
