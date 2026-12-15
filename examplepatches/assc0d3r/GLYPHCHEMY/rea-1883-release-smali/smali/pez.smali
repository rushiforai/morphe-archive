.class public final Lpez;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpfg;


# instance fields
.field protected final a:Lpgc;

.field public final b:Lpfw;


# direct methods
.method public constructor <init>(Lpgc;Lpfw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpez;->a:Lpgc;

    .line 5
    .line 6
    iput-object p2, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final A(Ljava/lang/String;Landroid/os/Bundle;)V
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.performPrivateCommand"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    check-cast v0, Lpfp;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    new-instance v1, Lnwf;

    .line 20
    .line 21
    const/4 v2, 0x5

    .line 22
    invoke-direct {v1, v0, p1, p2, v2}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    check-cast p0, Lpfp;

    .line 26
    .line 27
    invoke-virtual {p0, v1}, Lpfp;->p(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    .line 30
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :catchall_0
    move-exception p0

    .line 35
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 36
    .line 37
    .line 38
    throw p0
.end method

.method public final B()V
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.performSpellCheck"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    check-cast v0, Lpfp;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 20
    .line 21
    const/16 v2, 0x1f

    .line 22
    .line 23
    if-lt v1, v2, :cond_0

    .line 24
    .line 25
    move-object v1, p0

    .line 26
    check-cast v1, Lpfp;

    .line 27
    .line 28
    iget-object v1, v1, Lpfp;->h:Lpgj;

    .line 29
    .line 30
    const-string v2, "InputContextChangeTracker.onPerformSpellCheck"

    .line 31
    .line 32
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 33
    .line 34
    .line 35
    :try_start_1
    iget-object v1, v1, Lpgj;->f:Lpge;

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    iput-boolean v2, v1, Lpge;->e:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 39
    .line 40
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 41
    .line 42
    .line 43
    new-instance v1, Lpai;

    .line 44
    .line 45
    const/16 v2, 0xe

    .line 46
    .line 47
    invoke-direct {v1, v0, v2}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    check-cast p0, Lpfp;

    .line 51
    .line 52
    invoke-virtual {p0, v1}, Lpfp;->p(Ljava/lang/Runnable;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :catchall_0
    move-exception p0

    .line 57
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 58
    .line 59
    .line 60
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 61
    :cond_0
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :catchall_1
    move-exception p0

    .line 66
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public final C(Lojj;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 2
    .line 3
    iget-object v1, p1, Lojj;->u:Landroid/view/KeyEvent;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object p0, v0, Lpfw;->j:Lpfe;

    .line 8
    .line 9
    invoke-interface {p0, v1}, Lpfe;->g(Landroid/view/KeyEvent;)V

    .line 10
    .line 11
    .line 12
    goto :goto_1

    .line 13
    :cond_0
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    if-eqz v1, :cond_7

    .line 18
    .line 19
    sget-object v2, Lpfw;->a:Lomh;

    .line 20
    .line 21
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-eqz v2, :cond_6

    .line 32
    .line 33
    iget v2, v1, Lqey;->c:I

    .line 34
    .line 35
    sget-object v3, Lqfa;->a:Lqez;

    .line 36
    .line 37
    invoke-static {v2}, Lqez;->d(I)Z

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    const/16 v4, -0x2730

    .line 42
    .line 43
    const/16 v5, -0x2731

    .line 44
    .line 45
    if-nez v3, :cond_1

    .line 46
    .line 47
    if-eq v2, v4, :cond_1

    .line 48
    .line 49
    if-ne v2, v5, :cond_6

    .line 50
    .line 51
    move v2, v5

    .line 52
    :cond_1
    iget-object p0, p1, Lojj;->a:Lqdz;

    .line 53
    .line 54
    sget-object v1, Lqdz;->h:Lqdz;

    .line 55
    .line 56
    if-eq p0, v1, :cond_2

    .line 57
    .line 58
    sget-object v3, Lqdz;->i:Lqdz;

    .line 59
    .line 60
    if-ne p0, v3, :cond_7

    .line 61
    .line 62
    :cond_2
    iget-object v0, v0, Lpfw;->j:Lpfe;

    .line 63
    .line 64
    const/16 v3, 0x3b

    .line 65
    .line 66
    if-eq v2, v4, :cond_3

    .line 67
    .line 68
    if-ne v2, v5, :cond_4

    .line 69
    .line 70
    :cond_3
    move v2, v3

    .line 71
    :cond_4
    iget-wide v3, p1, Lojj;->i:J

    .line 72
    .line 73
    if-ne p0, v1, :cond_5

    .line 74
    .line 75
    const/4 p0, 0x0

    .line 76
    goto :goto_0

    .line 77
    :cond_5
    const/4 p0, 0x1

    .line 78
    :goto_0
    iget p1, p1, Lojj;->h:I

    .line 79
    .line 80
    invoke-static {v3, v4, p0, v2, p1}, Lqfa;->a(JIII)Landroid/view/KeyEvent;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-interface {v0, p0}, Lpfe;->g(Landroid/view/KeyEvent;)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_6
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 89
    .line 90
    iget p1, p1, Lojj;->h:I

    .line 91
    .line 92
    invoke-virtual {v0, p0, v1, p1}, Lpfw;->b(Lpgc;Lqey;I)I

    .line 93
    .line 94
    .line 95
    :cond_7
    :goto_1
    return-void
.end method

.method public final D(Landroid/view/KeyEvent;)V
    .locals 1

    .line 1
    const-string v0, "InputConnectionWrapper.sendKeyEvent"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 11
    .line 12
    invoke-interface {p0, p1}, Lpfe;->g(Landroid/view/KeyEvent;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :cond_0
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final E(Ljava/lang/CharSequence;ILjava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "InputConnectionWrapper.setComposingText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v0, p0, p1, p2, p3}, Lpfw;->l(Lpgc;Ljava/lang/CharSequence;ILjava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    throw p0
.end method

.method public final F(II)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 2
    .line 3
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 4
    .line 5
    invoke-virtual {v0, p0, p1, p2}, Lpfw;->o(Lpgc;II)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final G(II)Z
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.setComposingRegion"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object v1, v0, Lpfw;->j:Lpfe;

    .line 9
    .line 10
    iget-object v0, v0, Lpfw;->h:Lpgj;

    .line 11
    .line 12
    invoke-virtual {v0}, Lpgj;->h()Lpgi;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iget v2, v0, Lpgi;->a:I

    .line 17
    .line 18
    sub-int/2addr v2, p1

    .line 19
    iget p1, v0, Lpgi;->b:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    add-int/2addr p1, p2

    .line 22
    const/4 p2, 0x0

    .line 23
    if-ltz v2, :cond_1

    .line 24
    .line 25
    if-gt v2, p1, :cond_1

    .line 26
    .line 27
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 28
    .line 29
    if-ne v2, p1, :cond_0

    .line 30
    .line 31
    :try_start_1
    invoke-interface {v1, p0}, Lpfe;->e(Lpgc;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-interface {v1, p0, v2, p1}, Lpfe;->h(Lpgc;II)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 36
    .line 37
    .line 38
    const/4 p2, 0x1

    .line 39
    :cond_1
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 40
    .line 41
    .line 42
    return p2

    .line 43
    :catchall_0
    move-exception p0

    .line 44
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 45
    .line 46
    .line 47
    throw p0
.end method

.method public final H(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    move-object/from16 v5, p6

    .line 12
    .line 13
    move-object/from16 v6, p7

    .line 14
    .line 15
    const-string v7, "ICW.updateText"

    .line 16
    .line 17
    const-string v8, "InputConnectionWrapper.updateText"

    .line 18
    .line 19
    invoke-static {v8}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iget-object v8, v0, Lpez;->a:Lpgc;

    .line 23
    .line 24
    iget-object v0, v0, Lpez;->b:Lpfw;

    .line 25
    .line 26
    :try_start_0
    iget-object v9, v0, Lpfw;->j:Lpfe;

    .line 27
    .line 28
    const/4 v10, 0x0

    .line 29
    if-ltz v1, :cond_10

    .line 30
    .line 31
    iget-object v11, v0, Lpfw;->h:Lpgj;

    .line 32
    .line 33
    invoke-virtual {v11}, Lpgj;->h()Lpgi;

    .line 34
    .line 35
    .line 36
    move-result-object v12

    .line 37
    invoke-virtual {v11}, Lpgj;->g()Lpgi;

    .line 38
    .line 39
    .line 40
    move-result-object v11

    .line 41
    invoke-virtual {v12}, Lpgi;->b()Z

    .line 42
    .line 43
    .line 44
    move-result v13

    .line 45
    if-eqz v13, :cond_0

    .line 46
    .line 47
    invoke-virtual {v11}, Lpgi;->b()Z

    .line 48
    .line 49
    .line 50
    move-result v14

    .line 51
    if-nez v14, :cond_0

    .line 52
    .line 53
    iget v14, v12, Lpgi;->a:I

    .line 54
    .line 55
    iget v15, v11, Lpgi;->a:I

    .line 56
    .line 57
    sub-int/2addr v14, v15

    .line 58
    invoke-static {v10, v14}, Ljava/lang/Math;->max(II)I

    .line 59
    .line 60
    .line 61
    move-result v14

    .line 62
    goto :goto_0

    .line 63
    :cond_0
    move v14, v10

    .line 64
    :goto_0
    if-eqz v13, :cond_1

    .line 65
    .line 66
    invoke-virtual {v11}, Lpgi;->b()Z

    .line 67
    .line 68
    .line 69
    move-result v15

    .line 70
    if-nez v15, :cond_2

    .line 71
    .line 72
    iget v15, v11, Lpgi;->b:I

    .line 73
    .line 74
    iget v10, v12, Lpgi;->b:I

    .line 75
    .line 76
    sub-int/2addr v15, v10

    .line 77
    const/4 v10, 0x0

    .line 78
    invoke-static {v10, v15}, Ljava/lang/Math;->max(II)I

    .line 79
    .line 80
    .line 81
    move-result v15

    .line 82
    move v10, v15

    .line 83
    goto :goto_1

    .line 84
    :cond_1
    const/4 v10, 0x0

    .line 85
    :cond_2
    :goto_1
    iget-object v0, v0, Lpfw;->k:Lqhw;

    .line 86
    .line 87
    sget-object v15, Lpft;->n:Lpft;

    .line 88
    .line 89
    invoke-interface {v0, v15}, Lqhw;->e(Lqif;)Lqib;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-interface {v9, v8, v7}, Lpfe;->a(Lpgc;Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    const/4 v15, 0x1

    .line 97
    if-nez v13, :cond_5

    .line 98
    .line 99
    if-nez v1, :cond_5

    .line 100
    .line 101
    if-nez v2, :cond_5

    .line 102
    .line 103
    invoke-interface/range {p5 .. p5}, Ljava/lang/CharSequence;->length()I

    .line 104
    .line 105
    .line 106
    move-result v16

    .line 107
    if-nez v16, :cond_5

    .line 108
    .line 109
    const/4 v1, 0x2

    .line 110
    new-array v1, v1, [Ljava/lang/CharSequence;

    .line 111
    .line 112
    const/16 v16, 0x0

    .line 113
    .line 114
    aput-object v3, v1, v16

    .line 115
    .line 116
    aput-object v5, v1, v15

    .line 117
    .line 118
    invoke-static {v1}, Landroid/text/TextUtils;->concat([Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    if-nez v2, :cond_3

    .line 127
    .line 128
    invoke-interface {v9, v8, v1, v15}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V

    .line 129
    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_3
    iget v2, v12, Lpgi;->a:I

    .line 133
    .line 134
    iget v3, v12, Lpgi;->b:I

    .line 135
    .line 136
    invoke-interface {v9, v8, v2, v3}, Lpfe;->c(Lpgc;II)V

    .line 137
    .line 138
    .line 139
    :goto_2
    iget v2, v12, Lpgi;->a:I

    .line 140
    .line 141
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 142
    .line 143
    .line 144
    move-result v1

    .line 145
    add-int/2addr v2, v1

    .line 146
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    sub-int v1, v2, v1

    .line 151
    .line 152
    if-eq v1, v2, :cond_4

    .line 153
    .line 154
    invoke-interface {v9, v8, v1, v2}, Lpfe;->h(Lpgc;II)V

    .line 155
    .line 156
    .line 157
    goto :goto_3

    .line 158
    :cond_4
    invoke-interface {v9, v8}, Lpfe;->e(Lpgc;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 159
    .line 160
    .line 161
    :goto_3
    move v2, v15

    .line 162
    goto/16 :goto_6

    .line 163
    .line 164
    :cond_5
    const/16 v16, 0x0

    .line 165
    .line 166
    const-string v15, ""

    .line 167
    .line 168
    if-eqz v13, :cond_7

    .line 169
    .line 170
    if-nez v1, :cond_7

    .line 171
    .line 172
    if-nez v2, :cond_7

    .line 173
    .line 174
    if-nez v10, :cond_7

    .line 175
    .line 176
    :try_start_1
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 177
    .line 178
    .line 179
    move-result v10

    .line 180
    if-lez v10, :cond_6

    .line 181
    .line 182
    invoke-interface/range {p5 .. p5}, Ljava/lang/CharSequence;->length()I

    .line 183
    .line 184
    .line 185
    move-result v10

    .line 186
    if-nez v10, :cond_6

    .line 187
    .line 188
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 189
    .line 190
    .line 191
    move-result v10

    .line 192
    if-nez v10, :cond_6

    .line 193
    .line 194
    new-instance v1, Landroid/view/inputmethod/CorrectionInfo;

    .line 195
    .line 196
    iget v2, v11, Lpgi;->a:I

    .line 197
    .line 198
    invoke-direct {v1, v2, v15, v4}, Landroid/view/inputmethod/CorrectionInfo;-><init>(ILjava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 199
    .line 200
    .line 201
    invoke-interface {v9, v1}, Lpfe;->l(Landroid/view/inputmethod/CorrectionInfo;)V

    .line 202
    .line 203
    .line 204
    const/4 v1, 0x1

    .line 205
    invoke-interface {v9, v8, v3, v1}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V

    .line 206
    .line 207
    .line 208
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 209
    .line 210
    .line 211
    move-result v1

    .line 212
    add-int/2addr v2, v1

    .line 213
    invoke-interface {v9, v8, v5, v6, v2}, Lpfe;->j(Lpgc;Ljava/lang/CharSequence;Ljava/lang/CharSequence;I)V

    .line 214
    .line 215
    .line 216
    const/4 v2, 0x1

    .line 217
    goto :goto_6

    .line 218
    :cond_6
    move/from16 v10, v16

    .line 219
    .line 220
    :cond_7
    if-nez v13, :cond_8

    .line 221
    .line 222
    iget v10, v12, Lpgi;->a:I

    .line 223
    .line 224
    iget v13, v12, Lpgi;->b:I

    .line 225
    .line 226
    invoke-interface {v9, v8, v10, v13}, Lpfe;->c(Lpgc;II)V

    .line 227
    .line 228
    .line 229
    goto :goto_4

    .line 230
    :cond_8
    invoke-interface {v9, v8}, Lpfe;->e(Lpgc;)V

    .line 231
    .line 232
    .line 233
    if-gtz v14, :cond_9

    .line 234
    .line 235
    if-lez v10, :cond_a

    .line 236
    .line 237
    :cond_9
    invoke-interface {v9, v8, v14, v10}, Lpfe;->d(Lpgc;II)V

    .line 238
    .line 239
    .line 240
    :cond_a
    :goto_4
    iget v10, v12, Lpgi;->a:I

    .line 241
    .line 242
    sub-int/2addr v10, v14

    .line 243
    if-gtz v1, :cond_b

    .line 244
    .line 245
    if-lez v2, :cond_c

    .line 246
    .line 247
    :cond_b
    invoke-interface {v9, v8, v1, v2}, Lpfe;->d(Lpgc;II)V

    .line 248
    .line 249
    .line 250
    sub-int/2addr v10, v1

    .line 251
    :cond_c
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 252
    .line 253
    .line 254
    move-result v1

    .line 255
    if-lez v1, :cond_e

    .line 256
    .line 257
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 258
    .line 259
    .line 260
    move-result v1

    .line 261
    if-nez v1, :cond_d

    .line 262
    .line 263
    new-instance v1, Landroid/view/inputmethod/CorrectionInfo;

    .line 264
    .line 265
    iget v2, v11, Lpgi;->a:I

    .line 266
    .line 267
    invoke-direct {v1, v2, v15, v4}, Landroid/view/inputmethod/CorrectionInfo;-><init>(ILjava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 268
    .line 269
    .line 270
    invoke-interface {v9, v1}, Lpfe;->l(Landroid/view/inputmethod/CorrectionInfo;)V

    .line 271
    .line 272
    .line 273
    :cond_d
    const/4 v1, 0x1

    .line 274
    invoke-interface {v9, v8, v3, v1}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V

    .line 275
    .line 276
    .line 277
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 278
    .line 279
    .line 280
    move-result v1

    .line 281
    add-int/2addr v10, v1

    .line 282
    :cond_e
    invoke-interface/range {p5 .. p5}, Ljava/lang/CharSequence;->length()I

    .line 283
    .line 284
    .line 285
    move-result v1

    .line 286
    if-lez v1, :cond_f

    .line 287
    .line 288
    move-object/from16 v1, p5

    .line 289
    .line 290
    const/4 v2, 0x1

    .line 291
    invoke-interface {v9, v8, v1, v2}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V

    .line 292
    .line 293
    .line 294
    invoke-interface {v9, v8, v10, v10}, Lpfe;->k(Lpgc;II)V

    .line 295
    .line 296
    .line 297
    goto :goto_5

    .line 298
    :cond_f
    const/4 v2, 0x1

    .line 299
    :goto_5
    invoke-interface {v9, v8, v5, v6, v10}, Lpfe;->j(Lpgc;Ljava/lang/CharSequence;Ljava/lang/CharSequence;I)V

    .line 300
    .line 301
    .line 302
    :goto_6
    sget-object v1, Lpft;->o:Lpft;

    .line 303
    .line 304
    invoke-interface {v9, v8, v0, v1, v7}, Lpfe;->m(Lpgc;Lqib;Lqif;Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 305
    .line 306
    .line 307
    move v10, v2

    .line 308
    :cond_10
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 309
    .line 310
    .line 311
    return v10

    .line 312
    :catchall_0
    move-exception v0

    .line 313
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 314
    .line 315
    .line 316
    throw v0
.end method

.method public final I()Landroid/view/inputmethod/ExtractedText;
    .locals 6

    .line 1
    const-string v0, "InputConnectionWrapper.getExtractedText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 9
    .line 10
    new-instance v1, Landroid/view/inputmethod/ExtractedTextRequest;

    .line 11
    .line 12
    invoke-direct {v1}, Landroid/view/inputmethod/ExtractedTextRequest;-><init>()V

    .line 13
    .line 14
    .line 15
    move-object v2, v0

    .line 16
    check-cast v2, Lpfp;

    .line 17
    .line 18
    invoke-virtual {v2}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    const/4 v3, 0x0

    .line 23
    if-nez v2, :cond_0

    .line 24
    .line 25
    invoke-static {v3}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    new-instance v4, Lkfv;

    .line 31
    .line 32
    const/16 v5, 0xd

    .line 33
    .line 34
    invoke-direct {v4, v2, v1, v5}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    check-cast v0, Lpfp;

    .line 38
    .line 39
    invoke-virtual {v0, v4}, Lpfp;->o(Ljava/util/concurrent/Callable;)Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    :goto_0
    iget-object p0, p0, Lpfw;->k:Lqhw;

    .line 44
    .line 45
    const/4 v1, 0x7

    .line 46
    const/4 v2, 0x1

    .line 47
    invoke-static {v0, v3, v2, p0, v1}, Lpfw;->e(Lycb;Ljava/lang/Object;ZLqhw;I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Landroid/view/inputmethod/ExtractedText;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    .line 53
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 54
    .line 55
    .line 56
    return-object p0

    .line 57
    :catchall_0
    move-exception p0

    .line 58
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 59
    .line 60
    .line 61
    throw p0
.end method

.method public final J()Ljava/lang/CharSequence;
    .locals 9

    .line 1
    const-string v0, "InputConnectionWrapper.getSelectedText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->h:Lpgj;

    .line 9
    .line 10
    const-string v0, "InputContextChangeTracker.getSelectedText"

    .line 11
    .line 12
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 13
    .line 14
    .line 15
    :try_start_1
    iget-boolean v0, p0, Lpgj;->s:Z

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    iget-object p0, p0, Lpgj;->e:Lpgg;

    .line 21
    .line 22
    invoke-virtual {p0, v1}, Lpgg;->c(I)Ljava/lang/CharSequence;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {p0}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto/16 :goto_3

    .line 31
    .line 32
    :cond_0
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-virtual {v0}, Lpgi;->b()Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-eqz v2, :cond_1

    .line 41
    .line 42
    const-string p0, ""

    .line 43
    .line 44
    goto/16 :goto_3

    .line 45
    .line 46
    :cond_1
    iget v2, v0, Lpgi;->a:I

    .line 47
    .line 48
    iget v3, p0, Lpgj;->i:I

    .line 49
    .line 50
    sub-int v4, v2, v3

    .line 51
    .line 52
    iget v0, v0, Lpgi;->b:I

    .line 53
    .line 54
    sub-int v3, v0, v3

    .line 55
    .line 56
    const/4 v5, 0x1

    .line 57
    if-ltz v4, :cond_2

    .line 58
    .line 59
    iget-object v6, p0, Lpgj;->f:Lpge;

    .line 60
    .line 61
    invoke-virtual {v6}, Lpge;->a()I

    .line 62
    .line 63
    .line 64
    move-result v6

    .line 65
    if-gt v3, v6, :cond_2

    .line 66
    .line 67
    move v6, v1

    .line 68
    goto :goto_0

    .line 69
    :cond_2
    move v6, v5

    .line 70
    :goto_0
    invoke-virtual {p0, v1, v6}, Lpgj;->u(IZ)Z

    .line 71
    .line 72
    .line 73
    move-result v7

    .line 74
    if-eqz v7, :cond_3

    .line 75
    .line 76
    invoke-virtual {p0}, Lpgj;->x()V

    .line 77
    .line 78
    .line 79
    sget-object v3, Lpgb;->f:Lpgb;

    .line 80
    .line 81
    invoke-static {v3}, Lpgc;->a(Lpgb;)Lpgc;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    invoke-virtual {p0, v3}, Lpgj;->k(Lpgc;)V

    .line 86
    .line 87
    .line 88
    iget v3, p0, Lpgj;->i:I

    .line 89
    .line 90
    sub-int v4, v2, v3

    .line 91
    .line 92
    sub-int v3, v0, v3

    .line 93
    .line 94
    goto :goto_2

    .line 95
    :cond_3
    if-eqz v6, :cond_9

    .line 96
    .line 97
    iget-object v0, p0, Lpgj;->e:Lpgg;

    .line 98
    .line 99
    invoke-virtual {v0, v5}, Lpgg;->c(I)Ljava/lang/CharSequence;

    .line 100
    .line 101
    .line 102
    move-result-object v6

    .line 103
    invoke-static {v6}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    iget-object v7, p0, Lpgj;->f:Lpge;

    .line 108
    .line 109
    invoke-virtual {v7}, Lpge;->a()I

    .line 110
    .line 111
    .line 112
    move-result v8

    .line 113
    if-gez v3, :cond_6

    .line 114
    .line 115
    neg-int v3, v3

    .line 116
    invoke-virtual {v0, v3, v5}, Lpgg;->b(II)Ljava/lang/CharSequence;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    invoke-virtual {p0, v1, v1, v0}, Lpgj;->r(IILjava/lang/CharSequence;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p0, v1, v1, v6}, Lpgj;->r(IILjava/lang/CharSequence;)V

    .line 124
    .line 125
    .line 126
    if-eqz v0, :cond_4

    .line 127
    .line 128
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 129
    .line 130
    .line 131
    move-result v0

    .line 132
    if-lt v0, v3, :cond_5

    .line 133
    .line 134
    :cond_4
    move v5, v1

    .line 135
    :cond_5
    iput-boolean v5, v7, Lpge;->f:Z

    .line 136
    .line 137
    iput v2, p0, Lpgj;->i:I

    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_6
    if-le v4, v8, :cond_7

    .line 141
    .line 142
    sub-int v3, v4, v8

    .line 143
    .line 144
    invoke-virtual {v0, v3, v5}, Lpgg;->d(II)Ljava/lang/CharSequence;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    invoke-virtual {v7, v0}, Lpge;->g(Ljava/lang/CharSequence;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v7, v6}, Lpge;->g(Ljava/lang/CharSequence;)V

    .line 152
    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_7
    invoke-static {v4, v1}, Ljava/lang/Math;->max(II)I

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    invoke-static {v3, v8}, Ljava/lang/Math;->min(II)I

    .line 160
    .line 161
    .line 162
    move-result v3

    .line 163
    invoke-virtual {v7, v0, v3, v6}, Lpge;->e(IILjava/lang/CharSequence;)V

    .line 164
    .line 165
    .line 166
    :goto_1
    if-gez v4, :cond_8

    .line 167
    .line 168
    iput v2, p0, Lpgj;->i:I

    .line 169
    .line 170
    move v4, v1

    .line 171
    :cond_8
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    add-int v3, v4, v0

    .line 176
    .line 177
    sget-object v0, Lpgb;->f:Lpgb;

    .line 178
    .line 179
    invoke-static {v0}, Lpgc;->a(Lpgb;)Lpgc;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    invoke-virtual {p0, v0}, Lpgj;->k(Lpgc;)V

    .line 184
    .line 185
    .line 186
    :cond_9
    :goto_2
    iget-object p0, p0, Lpgj;->f:Lpge;

    .line 187
    .line 188
    invoke-virtual {p0, v4, v3, v1}, Lpge;->c(III)Ljava/lang/CharSequence;

    .line 189
    .line 190
    .line 191
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 192
    :goto_3
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 193
    .line 194
    .line 195
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 196
    .line 197
    .line 198
    return-object p0

    .line 199
    :catchall_0
    move-exception p0

    .line 200
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 201
    .line 202
    .line 203
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 204
    :catchall_1
    move-exception p0

    .line 205
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 206
    .line 207
    .line 208
    throw p0
.end method

.method public final K(I)Ljava/lang/CharSequence;
    .locals 9

    .line 1
    const-string v0, "InputConnectionWrapper.getTextAfterCursor"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->h:Lpgj;

    .line 9
    .line 10
    const-string v0, "InputContextChangeTracker.getTextAfterCursor"

    .line 11
    .line 12
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 13
    .line 14
    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    :try_start_1
    const-string p0, ""

    .line 18
    .line 19
    goto/16 :goto_3

    .line 20
    .line 21
    :cond_0
    iget-boolean v0, p0, Lpgj;->s:Z

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    if-nez v0, :cond_1

    .line 25
    .line 26
    iget-object p0, p0, Lpgj;->e:Lpgg;

    .line 27
    .line 28
    invoke-virtual {p0, p1, v1}, Lpgg;->b(II)Ljava/lang/CharSequence;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-static {p0}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto/16 :goto_3

    .line 37
    .line 38
    :cond_1
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    iget v2, v0, Lpgi;->b:I

    .line 43
    .line 44
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    iget v3, p0, Lpgj;->i:I

    .line 49
    .line 50
    sub-int v3, v2, v3

    .line 51
    .line 52
    add-int v4, v3, p1

    .line 53
    .line 54
    iget-object v5, p0, Lpgj;->f:Lpge;

    .line 55
    .line 56
    invoke-virtual {v5}, Lpge;->a()I

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    const/4 v7, 0x1

    .line 61
    if-le v4, v6, :cond_2

    .line 62
    .line 63
    iget-boolean v6, v5, Lpge;->f:Z

    .line 64
    .line 65
    if-eqz v6, :cond_3

    .line 66
    .line 67
    :cond_2
    if-gez v3, :cond_4

    .line 68
    .line 69
    :cond_3
    move v6, v7

    .line 70
    goto :goto_0

    .line 71
    :cond_4
    move v6, v1

    .line 72
    :goto_0
    invoke-virtual {p0, v1, v6}, Lpgj;->u(IZ)Z

    .line 73
    .line 74
    .line 75
    move-result v8

    .line 76
    if-eqz v8, :cond_5

    .line 77
    .line 78
    iget v0, p0, Lpgj;->d:I

    .line 79
    .line 80
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    iget v3, p0, Lpgj;->d:I

    .line 85
    .line 86
    invoke-static {p1, v3}, Ljava/lang/Math;->max(II)I

    .line 87
    .line 88
    .line 89
    move-result v3

    .line 90
    const/4 v4, -0x1

    .line 91
    invoke-virtual {p0, v0, v3, v4, v4}, Lpgj;->j(IIII)Lpgo;

    .line 92
    .line 93
    .line 94
    sget-object v0, Lpgb;->f:Lpgb;

    .line 95
    .line 96
    invoke-static {v0}, Lpgc;->a(Lpgb;)Lpgc;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-virtual {p0, v0}, Lpgj;->k(Lpgc;)V

    .line 101
    .line 102
    .line 103
    iget p0, p0, Lpgj;->i:I

    .line 104
    .line 105
    sub-int v3, v2, p0

    .line 106
    .line 107
    add-int v4, v3, p1

    .line 108
    .line 109
    goto/16 :goto_2

    .line 110
    .line 111
    :cond_5
    if-eqz v6, :cond_c

    .line 112
    .line 113
    iget v0, v0, Lpgi;->a:I

    .line 114
    .line 115
    iget v6, p0, Lpgj;->i:I

    .line 116
    .line 117
    sub-int/2addr v0, v6

    .line 118
    invoke-virtual {v5}, Lpge;->a()I

    .line 119
    .line 120
    .line 121
    move-result v6

    .line 122
    if-le v0, v6, :cond_6

    .line 123
    .line 124
    iget-object v8, p0, Lpgj;->e:Lpgg;

    .line 125
    .line 126
    sub-int/2addr v0, v6

    .line 127
    invoke-virtual {v8, v0, v7}, Lpgg;->d(II)Ljava/lang/CharSequence;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    invoke-virtual {v5, v0}, Lpge;->g(Ljava/lang/CharSequence;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v5}, Lpge;->a()I

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    move v6, v0

    .line 139
    :cond_6
    if-le v3, v6, :cond_7

    .line 140
    .line 141
    if-ltz v0, :cond_7

    .line 142
    .line 143
    iget-object v8, p0, Lpgj;->e:Lpgg;

    .line 144
    .line 145
    invoke-virtual {v8, v7}, Lpgg;->c(I)Ljava/lang/CharSequence;

    .line 146
    .line 147
    .line 148
    move-result-object v8

    .line 149
    invoke-virtual {v5, v0, v6, v8}, Lpge;->e(IILjava/lang/CharSequence;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v5}, Lpge;->a()I

    .line 153
    .line 154
    .line 155
    move-result v6

    .line 156
    :cond_7
    if-le v4, v6, :cond_9

    .line 157
    .line 158
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    iget v2, p0, Lpgj;->d:I

    .line 163
    .line 164
    invoke-static {p1, v2}, Ljava/lang/Math;->max(II)I

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    iget-object v3, p0, Lpgj;->e:Lpgg;

    .line 169
    .line 170
    invoke-virtual {v3, v2, v7}, Lpgg;->b(II)Ljava/lang/CharSequence;

    .line 171
    .line 172
    .line 173
    move-result-object v3

    .line 174
    invoke-virtual {v5, v0, v6, v3}, Lpge;->e(IILjava/lang/CharSequence;)V

    .line 175
    .line 176
    .line 177
    if-eqz v3, :cond_8

    .line 178
    .line 179
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 180
    .line 181
    .line 182
    move-result v3

    .line 183
    if-ge v3, v2, :cond_8

    .line 184
    .line 185
    iput-boolean v7, v5, Lpge;->f:Z

    .line 186
    .line 187
    :cond_8
    move v3, v0

    .line 188
    goto :goto_1

    .line 189
    :cond_9
    if-gez v3, :cond_b

    .line 190
    .line 191
    neg-int v0, v3

    .line 192
    iget-object v3, p0, Lpgj;->e:Lpgg;

    .line 193
    .line 194
    invoke-virtual {v3, v0, v7}, Lpgg;->b(II)Ljava/lang/CharSequence;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    invoke-virtual {v5, v1, v1, v3}, Lpge;->e(IILjava/lang/CharSequence;)V

    .line 199
    .line 200
    .line 201
    if-eqz v3, :cond_a

    .line 202
    .line 203
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 204
    .line 205
    .line 206
    move-result v3

    .line 207
    if-ge v3, v0, :cond_a

    .line 208
    .line 209
    iput-boolean v7, v5, Lpge;->f:Z

    .line 210
    .line 211
    :cond_a
    iput v2, p0, Lpgj;->i:I

    .line 212
    .line 213
    move v3, v1

    .line 214
    :cond_b
    :goto_1
    add-int v4, v3, p1

    .line 215
    .line 216
    sget-object p1, Lpgb;->f:Lpgb;

    .line 217
    .line 218
    invoke-static {p1}, Lpgc;->a(Lpgb;)Lpgc;

    .line 219
    .line 220
    .line 221
    move-result-object p1

    .line 222
    invoke-virtual {p0, p1}, Lpgj;->k(Lpgc;)V

    .line 223
    .line 224
    .line 225
    :cond_c
    :goto_2
    invoke-virtual {v5, v3, v4, v1}, Lpge;->c(III)Ljava/lang/CharSequence;

    .line 226
    .line 227
    .line 228
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 229
    :goto_3
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 230
    .line 231
    .line 232
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 233
    .line 234
    .line 235
    return-object p0

    .line 236
    :catchall_0
    move-exception p0

    .line 237
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 238
    .line 239
    .line 240
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 241
    :catchall_1
    move-exception p0

    .line 242
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 243
    .line 244
    .line 245
    throw p0
.end method

.method public final L(I)Ljava/lang/CharSequence;
    .locals 8

    .line 1
    const-string v0, "InputConnectionWrapper.getTextBeforeCursor"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->h:Lpgj;

    .line 9
    .line 10
    const-string v0, "InputContextChangeTracker.getTextBeforeCursor"

    .line 11
    .line 12
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 13
    .line 14
    .line 15
    const-string v0, ""

    .line 16
    .line 17
    if-eqz p1, :cond_b

    .line 18
    .line 19
    :try_start_1
    iget-boolean v1, p0, Lpgj;->s:Z

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    if-nez v1, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Lpgj;->e:Lpgg;

    .line 25
    .line 26
    invoke-virtual {p0, p1, v2}, Lpgg;->d(II)Ljava/lang/CharSequence;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-static {p0}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    goto/16 :goto_6

    .line 35
    .line 36
    :cond_0
    invoke-virtual {p0}, Lpgj;->h()Lpgi;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    iget v3, v1, Lpgi;->a:I

    .line 41
    .line 42
    if-lez v3, :cond_b

    .line 43
    .line 44
    iget v0, p0, Lpgj;->i:I

    .line 45
    .line 46
    sub-int v0, v3, v0

    .line 47
    .line 48
    invoke-static {v3, p1}, Ljava/lang/Math;->min(II)I

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    sub-int v4, v0, v4

    .line 53
    .line 54
    const/4 v5, 0x1

    .line 55
    if-ltz v4, :cond_1

    .line 56
    .line 57
    iget-object v6, p0, Lpgj;->f:Lpge;

    .line 58
    .line 59
    invoke-virtual {v6}, Lpge;->a()I

    .line 60
    .line 61
    .line 62
    move-result v6

    .line 63
    if-gt v0, v6, :cond_1

    .line 64
    .line 65
    move v6, v2

    .line 66
    goto :goto_0

    .line 67
    :cond_1
    move v6, v5

    .line 68
    :goto_0
    invoke-virtual {p0, v2, v6}, Lpgj;->u(IZ)Z

    .line 69
    .line 70
    .line 71
    move-result v7

    .line 72
    if-eqz v7, :cond_2

    .line 73
    .line 74
    iget v0, p0, Lpgj;->d:I

    .line 75
    .line 76
    invoke-static {p1, v0}, Ljava/lang/Math;->max(II)I

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    iget v1, p0, Lpgj;->d:I

    .line 81
    .line 82
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    const/4 v4, -0x1

    .line 87
    invoke-virtual {p0, v0, v1, v4, v4}, Lpgj;->j(IIII)Lpgo;

    .line 88
    .line 89
    .line 90
    sget-object v0, Lpgb;->f:Lpgb;

    .line 91
    .line 92
    invoke-static {v0}, Lpgc;->a(Lpgb;)Lpgc;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    invoke-virtual {p0, v0}, Lpgj;->k(Lpgc;)V

    .line 97
    .line 98
    .line 99
    iget v0, p0, Lpgj;->i:I

    .line 100
    .line 101
    sub-int v0, v3, v0

    .line 102
    .line 103
    invoke-static {v3, p1}, Ljava/lang/Math;->min(II)I

    .line 104
    .line 105
    .line 106
    move-result p1

    .line 107
    sub-int v4, v0, p1

    .line 108
    .line 109
    goto/16 :goto_5

    .line 110
    .line 111
    :cond_2
    if-eqz v6, :cond_a

    .line 112
    .line 113
    iget v1, v1, Lpgi;->b:I

    .line 114
    .line 115
    iget v4, p0, Lpgj;->i:I

    .line 116
    .line 117
    sub-int v4, v1, v4

    .line 118
    .line 119
    if-gez v4, :cond_4

    .line 120
    .line 121
    iget-object v0, p0, Lpgj;->e:Lpgg;

    .line 122
    .line 123
    neg-int v4, v4

    .line 124
    invoke-virtual {v0, v4, v5}, Lpgg;->b(II)Ljava/lang/CharSequence;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    iget-object v6, p0, Lpgj;->f:Lpge;

    .line 129
    .line 130
    invoke-virtual {v6, v2, v2, v0}, Lpge;->e(IILjava/lang/CharSequence;)V

    .line 131
    .line 132
    .line 133
    if-eqz v0, :cond_3

    .line 134
    .line 135
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 136
    .line 137
    .line 138
    move-result v0

    .line 139
    if-ge v0, v4, :cond_3

    .line 140
    .line 141
    move v0, v5

    .line 142
    goto :goto_1

    .line 143
    :cond_3
    move v0, v2

    .line 144
    :goto_1
    iput-boolean v0, v6, Lpge;->f:Z

    .line 145
    .line 146
    iput v1, p0, Lpgj;->i:I

    .line 147
    .line 148
    sub-int v0, v3, v1

    .line 149
    .line 150
    move v4, v2

    .line 151
    :cond_4
    if-gez v0, :cond_5

    .line 152
    .line 153
    iget-object v0, p0, Lpgj;->e:Lpgg;

    .line 154
    .line 155
    invoke-virtual {v0, v5}, Lpgg;->c(I)Ljava/lang/CharSequence;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    iget-object v1, p0, Lpgj;->f:Lpge;

    .line 160
    .line 161
    invoke-virtual {v1, v2, v4, v0}, Lpge;->e(IILjava/lang/CharSequence;)V

    .line 162
    .line 163
    .line 164
    move v0, v2

    .line 165
    :cond_5
    iget-object v1, p0, Lpgj;->f:Lpge;

    .line 166
    .line 167
    invoke-virtual {v1}, Lpge;->a()I

    .line 168
    .line 169
    .line 170
    move-result v4

    .line 171
    if-le v3, p1, :cond_6

    .line 172
    .line 173
    move v6, p1

    .line 174
    goto :goto_2

    .line 175
    :cond_6
    move v6, v3

    .line 176
    :goto_2
    sub-int v6, v0, v6

    .line 177
    .line 178
    if-gez v6, :cond_8

    .line 179
    .line 180
    iget-object v4, p0, Lpgj;->e:Lpgg;

    .line 181
    .line 182
    iget v6, p0, Lpgj;->d:I

    .line 183
    .line 184
    invoke-static {p1, v6}, Ljava/lang/Math;->max(II)I

    .line 185
    .line 186
    .line 187
    move-result v6

    .line 188
    invoke-virtual {v4, v6, v5}, Lpgg;->d(II)Ljava/lang/CharSequence;

    .line 189
    .line 190
    .line 191
    move-result-object v4

    .line 192
    invoke-virtual {v1, v2, v0, v4}, Lpge;->e(IILjava/lang/CharSequence;)V

    .line 193
    .line 194
    .line 195
    if-eqz v4, :cond_7

    .line 196
    .line 197
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 198
    .line 199
    .line 200
    move-result v0

    .line 201
    goto :goto_3

    .line 202
    :cond_7
    move v0, v2

    .line 203
    :goto_3
    sub-int v0, v3, v0

    .line 204
    .line 205
    invoke-static {v0, v2}, Ljava/lang/Math;->max(II)I

    .line 206
    .line 207
    .line 208
    move-result v0

    .line 209
    iput v0, p0, Lpgj;->i:I

    .line 210
    .line 211
    goto :goto_4

    .line 212
    :cond_8
    if-ge v4, v0, :cond_9

    .line 213
    .line 214
    iget-object v6, p0, Lpgj;->e:Lpgg;

    .line 215
    .line 216
    sub-int/2addr v0, v4

    .line 217
    invoke-virtual {v6, v0, v5}, Lpgg;->d(II)Ljava/lang/CharSequence;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-virtual {v1, v0}, Lpge;->g(Ljava/lang/CharSequence;)V

    .line 222
    .line 223
    .line 224
    :cond_9
    :goto_4
    iget v0, p0, Lpgj;->i:I

    .line 225
    .line 226
    sub-int v0, v3, v0

    .line 227
    .line 228
    sub-int p1, v0, p1

    .line 229
    .line 230
    invoke-static {p1, v2}, Ljava/lang/Math;->max(II)I

    .line 231
    .line 232
    .line 233
    move-result v4

    .line 234
    sget-object p1, Lpgb;->f:Lpgb;

    .line 235
    .line 236
    invoke-static {p1}, Lpgc;->a(Lpgb;)Lpgc;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    invoke-virtual {p0, p1}, Lpgj;->k(Lpgc;)V

    .line 241
    .line 242
    .line 243
    :cond_a
    :goto_5
    iget-object p0, p0, Lpgj;->f:Lpge;

    .line 244
    .line 245
    invoke-virtual {p0, v4, v0, v2}, Lpge;->c(III)Ljava/lang/CharSequence;

    .line 246
    .line 247
    .line 248
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 249
    :cond_b
    :goto_6
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 250
    .line 251
    .line 252
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 253
    .line 254
    .line 255
    return-object v0

    .line 256
    :catchall_0
    move-exception p0

    .line 257
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 258
    .line 259
    .line 260
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 261
    :catchall_1
    move-exception p0

    .line 262
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 263
    .line 264
    .line 265
    throw p0
.end method

.method public final M(Lqey;)I
    .locals 2

    .line 1
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 2
    .line 3
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, p0, p1, v1}, Lpfw;->b(Lpgc;Lqey;I)I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final synthetic a(Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-interface {p0, p1, v0}, Lpfg;->r(Ljava/lang/CharSequence;I)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    const-string v0, "InputConnectionWrapper.finishComposingText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v0, p0}, Lpfw;->r(Lpgc;)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    iget-object v0, v0, Lpfw;->j:Lpfe;

    .line 17
    .line 18
    invoke-interface {v0, p0}, Lpfe;->e(Lpgc;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :catchall_0
    move-exception p0

    .line 26
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 27
    .line 28
    .line 29
    throw p0
.end method

.method public final c(Landroid/graphics/RectF;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpfw;->d()Landroid/view/inputmethod/InputConnection;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-static {p0, p1, p2, p3}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;Landroid/graphics/RectF;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final synthetic d(Ljava/lang/CharSequence;)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    invoke-interface {p0, p1, v0, v1}, Lpfg;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic e(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-interface {p0, p1, p2, v0}, Lpfg;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final f()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 2
    .line 3
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lpfw;->r(Lpgc;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final g(IILjava/lang/CharSequence;ZZ)Z
    .locals 7

    .line 1
    const-string v0, "InputConnectionWrapper.replaceText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    iget-object v1, p0, Lpez;->a:Lpgc;

    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v0, v1}, Lpfw;->r(Lpgc;)Z

    .line 11
    .line 12
    .line 13
    move v2, p1

    .line 14
    move v3, p2

    .line 15
    move-object v4, p3

    .line 16
    move v5, p4

    .line 17
    move v6, p5

    .line 18
    invoke-virtual/range {v0 .. v6}, Lpfw;->s(Lpgc;IILjava/lang/CharSequence;ZZ)Z

    .line 19
    .line 20
    .line 21
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 23
    .line 24
    .line 25
    return p0

    .line 26
    :catchall_0
    move-exception v0

    .line 27
    move-object p0, v0

    .line 28
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 29
    .line 30
    .line 31
    throw p0
.end method

.method public final h(IILjava/lang/CharSequence;)Z
    .locals 7

    .line 1
    const-string v0, "InputConnectionWrapper.replaceTextWithStyle"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    iget-object v1, p0, Lpez;->a:Lpgc;

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    :try_start_0
    iput-boolean p0, v0, Lpfw;->g:Z

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lpfw;->g(Lpgc;)V

    .line 14
    .line 15
    .line 16
    const-string v4, ""

    .line 17
    .line 18
    const/4 v5, 0x0

    .line 19
    const/4 v6, 0x0

    .line 20
    move v2, p1

    .line 21
    move v3, p2

    .line 22
    invoke-virtual/range {v0 .. v6}, Lpfw;->s(Lpgc;IILjava/lang/CharSequence;ZZ)Z

    .line 23
    .line 24
    .line 25
    const/4 p1, 0x0

    .line 26
    invoke-virtual {v0, v1, p3, p0, p1}, Lpfw;->l(Lpgc;Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v1}, Lpfw;->h(Lpgc;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    .line 31
    .line 32
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 33
    .line 34
    .line 35
    return p0

    .line 36
    :catchall_0
    move-exception v0

    .line 37
    move-object p0, v0

    .line 38
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 39
    .line 40
    .line 41
    throw p0
.end method

.method public final synthetic i(IILjava/lang/CharSequence;)Z
    .locals 6

    .line 1
    const/4 v4, 0x0

    .line 2
    const/4 v5, 0x0

    .line 3
    move-object v0, p0

    .line 4
    move v1, p1

    .line 5
    move v2, p2

    .line 6
    move-object v3, p3

    .line 7
    invoke-interface/range {v0 .. v5}, Lpfg;->g(IILjava/lang/CharSequence;ZZ)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final j(Landroid/content/Context;Lcdy;)Z
    .locals 20

    .line 1
    const-string v0, "InputConnectionWrapper.commitContent"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    move-object/from16 v0, p0

    .line 7
    .line 8
    iget-object v0, v0, Lpez;->b:Lpfw;

    .line 9
    .line 10
    :try_start_0
    iget-object v1, v0, Lpfw;->j:Lpfe;

    .line 11
    .line 12
    invoke-virtual {v0}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 13
    .line 14
    .line 15
    move-result-object v4

    .line 16
    const/4 v8, 0x0

    .line 17
    if-eqz v4, :cond_1

    .line 18
    .line 19
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 20
    .line 21
    .line 22
    move-result-wide v9

    .line 23
    move-object v2, v1

    .line 24
    check-cast v2, Lpfp;

    .line 25
    .line 26
    invoke-virtual {v2}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    if-nez v3, :cond_0

    .line 31
    .line 32
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 33
    .line 34
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    new-instance v2, Lftq;

    .line 40
    .line 41
    const/16 v6, 0xe

    .line 42
    .line 43
    const/4 v7, 0x0

    .line 44
    move-object/from16 v5, p2

    .line 45
    .line 46
    invoke-direct/range {v2 .. v7}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 47
    .line 48
    .line 49
    check-cast v1, Lpfp;

    .line 50
    .line 51
    invoke-virtual {v1, v2}, Lpfp;->o(Ljava/util/concurrent/Callable;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    :goto_0
    move-object v11, v1

    .line 56
    sget-object v12, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 57
    .line 58
    iget-object v14, v0, Lpfw;->k:Lqhw;

    .line 59
    .line 60
    sget-object v0, Lpfw;->d:Lomh;

    .line 61
    .line 62
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Ljava/lang/Long;

    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 69
    .line 70
    .line 71
    move-result-wide v16

    .line 72
    const/16 v18, 0x0

    .line 73
    .line 74
    const/16 v19, 0x0

    .line 75
    .line 76
    const/4 v13, 0x0

    .line 77
    const/16 v15, 0x9

    .line 78
    .line 79
    invoke-static/range {v11 .. v19}, Lpfw;->f(Lycb;Ljava/lang/Object;ZLqhw;IJLjava/lang/Runnable;Ljava/lang/Runnable;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Ljava/lang/Boolean;

    .line 84
    .line 85
    sget-object v1, Lpft;->c:Lpft;

    .line 86
    .line 87
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 88
    .line 89
    .line 90
    move-result-wide v2

    .line 91
    sub-long/2addr v2, v9

    .line 92
    invoke-static {v14, v1, v2, v3}, Lpfw;->k(Lqhw;Lqif;J)V

    .line 93
    .line 94
    .line 95
    if-eqz v0, :cond_1

    .line 96
    .line 97
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 98
    .line 99
    .line 100
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 101
    if-eqz v0, :cond_1

    .line 102
    .line 103
    const/4 v8, 0x1

    .line 104
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 105
    .line 106
    .line 107
    return v8

    .line 108
    :catchall_0
    move-exception v0

    .line 109
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 110
    .line 111
    .line 112
    throw v0
.end method

.method public final k()I
    .locals 7

    .line 1
    const-string v0, "InputConnectionWrapper.getCursorCapsMode"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    invoke-virtual {p0}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const/4 v1, 0x0

    .line 13
    if-eqz v0, :cond_3

    .line 14
    .line 15
    iget v2, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 16
    .line 17
    iget v2, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 18
    .line 19
    iget v2, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 20
    .line 21
    iget v2, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 22
    .line 23
    iget-object p0, p0, Lpfw;->h:Lpgj;

    .line 24
    .line 25
    iget v0, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 26
    .line 27
    const-string v2, "InputContextChangeTracker.getCursorCapsMode"

    .line 28
    .line 29
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 30
    .line 31
    .line 32
    :try_start_1
    iget-boolean v2, p0, Lpgj;->v:Z

    .line 33
    .line 34
    if-eqz v2, :cond_0

    .line 35
    .line 36
    invoke-virtual {p0, v0}, Lpgj;->a(I)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    invoke-virtual {p0}, Lpgj;->f()I

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-gez v2, :cond_1

    .line 46
    .line 47
    invoke-virtual {p0, v0}, Lpgj;->a(I)I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    goto :goto_0

    .line 52
    :cond_1
    iget v3, p0, Lpgj;->i:I

    .line 53
    .line 54
    sub-int/2addr v2, v3

    .line 55
    if-ltz v2, :cond_2

    .line 56
    .line 57
    iget-object v3, p0, Lpgj;->f:Lpge;

    .line 58
    .line 59
    invoke-virtual {v3}, Lpge;->b()Ljava/lang/CharSequence;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    if-gt v2, v4, :cond_2

    .line 68
    .line 69
    iget-object p0, p0, Lpgj;->g:Lqhw;

    .line 70
    .line 71
    sget-object v4, Lpgk;->c:Lpgk;

    .line 72
    .line 73
    const/4 v5, 0x1

    .line 74
    new-array v5, v5, [Ljava/lang/Object;

    .line 75
    .line 76
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 77
    .line 78
    aput-object v6, v5, v1

    .line 79
    .line 80
    invoke-interface {p0, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v3}, Lpge;->b()Ljava/lang/CharSequence;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-static {p0, v2, v0}, Landroid/text/TextUtils;->getCapsMode(Ljava/lang/CharSequence;II)I

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    goto :goto_0

    .line 92
    :cond_2
    iget-object v1, p0, Lpgj;->f:Lpge;

    .line 93
    .line 94
    invoke-virtual {v1}, Lpge;->b()Ljava/lang/CharSequence;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 99
    .line 100
    .line 101
    invoke-virtual {p0, v0}, Lpgj;->a(I)I

    .line 102
    .line 103
    .line 104
    move-result v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 105
    :goto_0
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 106
    .line 107
    .line 108
    :cond_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 109
    .line 110
    .line 111
    return v1

    .line 112
    :catchall_0
    move-exception p0

    .line 113
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 114
    .line 115
    .line 116
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 117
    :catchall_1
    move-exception p0

    .line 118
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 119
    .line 120
    .line 121
    throw p0
.end method

.method public final l()Landroid/view/inputmethod/EditorInfo;
    .locals 0

    .line 1
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final m(III)Lpgo;
    .locals 1

    .line 1
    const-string v0, "InputConnectionWrapper.getSurroundingText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->h:Lpgj;

    .line 9
    .line 10
    invoke-virtual {p0, p1, p2, p3}, Lpgj;->i(III)Lpgo;

    .line 11
    .line 12
    .line 13
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 15
    .line 16
    .line 17
    return-object p0

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    throw p0
.end method

.method public final n()V
    .locals 1

    .line 1
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 2
    .line 3
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lpfw;->g(Lpgc;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final o()V
    .locals 7

    .line 1
    const-string v0, "ICA.clearTextBox"

    .line 2
    .line 3
    const-string v1, "InputConnectionWrapper.clearTextBox"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lpez;->b:Lpfw;

    .line 9
    .line 10
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 11
    .line 12
    :try_start_0
    invoke-virtual {v1, p0}, Lpfw;->r(Lpgc;)Z

    .line 13
    .line 14
    .line 15
    iget-object v1, v1, Lpfw;->j:Lpfe;

    .line 16
    .line 17
    move-object v2, v1

    .line 18
    check-cast v2, Lpfp;

    .line 19
    .line 20
    invoke-virtual {v2}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    move-object v3, v1

    .line 27
    check-cast v3, Lpfp;

    .line 28
    .line 29
    iget-object v3, v3, Lpfp;->i:Lqhw;

    .line 30
    .line 31
    sget-object v4, Lpft;->a:Lpft;

    .line 32
    .line 33
    invoke-interface {v3, v4}, Lqhw;->e(Lqif;)Lqib;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    move-object v4, v1

    .line 38
    check-cast v4, Lpfp;

    .line 39
    .line 40
    invoke-virtual {v4, p0, v0}, Lpfp;->a(Lpgc;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    move-object v4, v1

    .line 44
    check-cast v4, Lpfp;

    .line 45
    .line 46
    iget-object v4, v4, Lpfp;->h:Lpgj;

    .line 47
    .line 48
    const-string v5, ""

    .line 49
    .line 50
    const/4 v6, 0x1

    .line 51
    invoke-virtual {v4, p0, v5, v6}, Lpgj;->p(Lpgc;Ljava/lang/CharSequence;I)V

    .line 52
    .line 53
    .line 54
    const/4 v5, 0x0

    .line 55
    invoke-virtual {v4, p0, v5, v5}, Lpgj;->q(Lpgc;II)V

    .line 56
    .line 57
    .line 58
    const v5, 0x7fffffff

    .line 59
    .line 60
    .line 61
    invoke-virtual {v4, p0, v5, v5}, Lpgj;->o(Lpgc;II)V

    .line 62
    .line 63
    .line 64
    new-instance v4, Lpai;

    .line 65
    .line 66
    const/16 v5, 0xc

    .line 67
    .line 68
    invoke-direct {v4, v2, v5}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    move-object v2, v1

    .line 72
    check-cast v2, Lpfp;

    .line 73
    .line 74
    invoke-virtual {v2, v4}, Lpfp;->p(Ljava/lang/Runnable;)V

    .line 75
    .line 76
    .line 77
    sget-object v2, Lpft;->l:Lpft;

    .line 78
    .line 79
    check-cast v1, Lpfp;

    .line 80
    .line 81
    invoke-virtual {v1, p0, v3, v2, v0}, Lpfp;->m(Lpgc;Lqib;Lqif;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 82
    .line 83
    .line 84
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :catchall_0
    move-exception p0

    .line 89
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 90
    .line 91
    .line 92
    throw p0
.end method

.method public final p(Ljava/lang/CharSequence;I)V
    .locals 9

    .line 1
    const-string v0, "IC.commitAutoCorrection"

    .line 2
    .line 3
    const-string v1, "InputConnectionWrapper.commitAutoCorrection"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lpez;->b:Lpfw;

    .line 9
    .line 10
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 11
    .line 12
    :try_start_0
    invoke-virtual {v1, p0}, Lpfw;->r(Lpgc;)Z

    .line 13
    .line 14
    .line 15
    iget-object v1, v1, Lpfw;->j:Lpfe;

    .line 16
    .line 17
    move-object v2, v1

    .line 18
    check-cast v2, Lpfp;

    .line 19
    .line 20
    invoke-virtual {v2}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    if-eqz v3, :cond_0

    .line 25
    .line 26
    move-object v2, v1

    .line 27
    check-cast v2, Lpfp;

    .line 28
    .line 29
    iget-object v2, v2, Lpfp;->i:Lqhw;

    .line 30
    .line 31
    sget-object v4, Lpft;->p:Lpft;

    .line 32
    .line 33
    invoke-interface {v2, v4}, Lqhw;->e(Lqif;)Lqib;

    .line 34
    .line 35
    .line 36
    move-result-object v8

    .line 37
    move-object v2, v1

    .line 38
    check-cast v2, Lpfp;

    .line 39
    .line 40
    invoke-virtual {v2, p0, v0}, Lpfp;->a(Lpgc;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    move-object v2, v1

    .line 44
    check-cast v2, Lpfp;

    .line 45
    .line 46
    iget-object v2, v2, Lpfp;->h:Lpgj;

    .line 47
    .line 48
    const-string v4, "InputContextChangeTracker.getComposingStart"

    .line 49
    .line 50
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 51
    .line 52
    .line 53
    :try_start_1
    invoke-virtual {v2}, Lpgj;->f()I

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    invoke-virtual {v2}, Lpgj;->c()I

    .line 58
    .line 59
    .line 60
    move-result v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 61
    sub-int/2addr v4, v2

    .line 62
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 63
    .line 64
    .line 65
    move-object v2, v1

    .line 66
    check-cast v2, Lpfp;

    .line 67
    .line 68
    iget-object v2, v2, Lpfp;->h:Lpgj;

    .line 69
    .line 70
    invoke-virtual {v2, p0, p1, p2}, Lpgj;->m(Lpgc;Ljava/lang/CharSequence;I)V

    .line 71
    .line 72
    .line 73
    new-instance v2, Lpao;

    .line 74
    .line 75
    const/4 v7, 0x2

    .line 76
    move-object v5, p1

    .line 77
    move v6, p2

    .line 78
    invoke-direct/range {v2 .. v7}, Lpao;-><init>(Landroid/view/inputmethod/InputConnection;ILjava/lang/CharSequence;II)V

    .line 79
    .line 80
    .line 81
    move-object p1, v1

    .line 82
    check-cast p1, Lpfp;

    .line 83
    .line 84
    invoke-virtual {p1, v2}, Lpfp;->p(Ljava/lang/Runnable;)V

    .line 85
    .line 86
    .line 87
    sget-object p1, Lpft;->q:Lpft;

    .line 88
    .line 89
    check-cast v1, Lpfp;

    .line 90
    .line 91
    invoke-virtual {v1, p0, v8, p1, v0}, Lpfp;->m(Lpgc;Lqib;Lqif;Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :catchall_0
    move-exception v0

    .line 96
    move-object p0, v0

    .line 97
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 98
    .line 99
    .line 100
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 101
    :cond_0
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 102
    .line 103
    .line 104
    return-void

    .line 105
    :catchall_1
    move-exception v0

    .line 106
    move-object p0, v0

    .line 107
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 108
    .line 109
    .line 110
    throw p0
.end method

.method public final q(Landroid/view/inputmethod/CompletionInfo;)V
    .locals 5

    .line 1
    const-string v0, "InputConnectionWrapper.commitCompletion"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v0, p0}, Lpfw;->r(Lpgc;)Z

    .line 11
    .line 12
    .line 13
    iget-object v0, v0, Lpfw;->j:Lpfe;

    .line 14
    .line 15
    move-object v1, v0

    .line 16
    check-cast v1, Lpfp;

    .line 17
    .line 18
    invoke-virtual {v1}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    move-object v2, v0

    .line 25
    check-cast v2, Lpfp;

    .line 26
    .line 27
    iget-object v2, v2, Lpfp;->h:Lpgj;

    .line 28
    .line 29
    const-string v3, "InputContextChangeTracker.onCommitCompletion"

    .line 30
    .line 31
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 32
    .line 33
    .line 34
    :try_start_1
    invoke-virtual {p1}, Landroid/view/inputmethod/CompletionInfo;->getText()Ljava/lang/CharSequence;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    if-nez v4, :cond_0

    .line 43
    .line 44
    const/4 v4, 0x1

    .line 45
    invoke-virtual {v2, p0, v3, v4}, Lpgj;->m(Lpgc;Ljava/lang/CharSequence;I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 46
    .line 47
    .line 48
    :cond_0
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 49
    .line 50
    .line 51
    new-instance p0, Logt;

    .line 52
    .line 53
    const/16 v2, 0xc

    .line 54
    .line 55
    invoke-direct {p0, v1, p1, v2}, Logt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    check-cast v0, Lpfp;

    .line 59
    .line 60
    invoke-virtual {v0, p0}, Lpfp;->p(Ljava/lang/Runnable;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 61
    .line 62
    .line 63
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :catchall_0
    move-exception p0

    .line 68
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 69
    .line 70
    .line 71
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 72
    :catchall_1
    move-exception p0

    .line 73
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 74
    .line 75
    .line 76
    throw p0
.end method

.method public final r(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    const-string v0, "InputConnectionWrapper.commitText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v0, p0}, Lpfw;->r(Lpgc;)Z

    .line 11
    .line 12
    .line 13
    iget-object v0, v0, Lpfw;->j:Lpfe;

    .line 14
    .line 15
    invoke-interface {v0, p0, p1, p2}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    throw p0
.end method

.method public final s()V
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.deleteSelection"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->a:Lpgc;

    .line 7
    .line 8
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 9
    .line 10
    :try_start_0
    iget-object v1, p0, Lpfw;->h:Lpgj;

    .line 11
    .line 12
    invoke-virtual {v1}, Lpgj;->h()Lpgi;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {v1}, Lpgi;->b()Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-nez v2, :cond_0

    .line 21
    .line 22
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 23
    .line 24
    iget v2, v1, Lpgi;->a:I

    .line 25
    .line 26
    iget v1, v1, Lpgi;->b:I

    .line 27
    .line 28
    invoke-interface {p0, v0, v2, v1}, Lpfe;->c(Lpgc;II)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    .line 30
    .line 31
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :catchall_0
    move-exception p0

    .line 36
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 37
    .line 38
    .line 39
    throw p0
.end method

.method public final t(II)V
    .locals 1

    .line 1
    const-string v0, "InputConnectionWrapper.deleteSurroundingText"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v0, p0}, Lpfw;->r(Lpgc;)Z

    .line 11
    .line 12
    .line 13
    iget-object v0, v0, Lpfw;->j:Lpfe;

    .line 14
    .line 15
    invoke-interface {v0, p0, p1, p2}, Lpfe;->d(Lpgc;II)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    throw p0
.end method

.method public final u()V
    .locals 1

    .line 1
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 2
    .line 3
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lpfw;->h(Lpgc;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final v()V
    .locals 6

    .line 1
    const-string v0, "ICA.hideTextViewHandles"

    .line 2
    .line 3
    const-string v1, "InputConnectionWrapper.hideTextViewHandles"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lpez;->b:Lpfw;

    .line 9
    .line 10
    :try_start_0
    iget-object v2, v1, Lpfw;->h:Lpgj;

    .line 11
    .line 12
    invoke-virtual {v2}, Lpgj;->h()Lpgi;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    iget v3, v2, Lpgi;->a:I

    .line 17
    .line 18
    iget v2, v2, Lpgi;->b:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 21
    .line 22
    if-eq v3, v2, :cond_0

    .line 23
    .line 24
    :try_start_1
    sget-object v0, Lpfw;->f:Lomh;

    .line 25
    .line 26
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    invoke-virtual {v1, p0}, Lpfw;->g(Lpgc;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1, p0, v2, v2}, Lpfw;->o(Lpgc;II)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v1, p0, v3, v2}, Lpfw;->o(Lpgc;II)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v1, p0}, Lpfw;->h(Lpgc;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object v1, v1, Lpfw;->j:Lpfe;

    .line 52
    .line 53
    move-object v2, v1

    .line 54
    check-cast v2, Lpfp;

    .line 55
    .line 56
    invoke-virtual {v2}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    if-eqz v2, :cond_1

    .line 61
    .line 62
    move-object v3, v1

    .line 63
    check-cast v3, Lpfp;

    .line 64
    .line 65
    iget-object v3, v3, Lpfp;->i:Lqhw;

    .line 66
    .line 67
    sget-object v4, Lpft;->i:Lpft;

    .line 68
    .line 69
    invoke-interface {v3, v4}, Lqhw;->e(Lqif;)Lqib;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    move-object v4, v1

    .line 74
    check-cast v4, Lpfp;

    .line 75
    .line 76
    invoke-virtual {v4, p0, v0}, Lpfp;->a(Lpgc;Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    new-instance v4, Lpai;

    .line 80
    .line 81
    const/16 v5, 0xb

    .line 82
    .line 83
    invoke-direct {v4, v2, v5}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    move-object v2, v1

    .line 87
    check-cast v2, Lpfp;

    .line 88
    .line 89
    invoke-virtual {v2, v4}, Lpfp;->p(Ljava/lang/Runnable;)V

    .line 90
    .line 91
    .line 92
    sget-object v2, Lpft;->j:Lpft;

    .line 93
    .line 94
    check-cast v1, Lpfp;

    .line 95
    .line 96
    invoke-virtual {v1, p0, v3, v2, v0}, Lpfp;->m(Lpgc;Lqib;Lqif;Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 97
    .line 98
    .line 99
    :cond_1
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :catchall_0
    move-exception p0

    .line 104
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 105
    .line 106
    .line 107
    throw p0
.end method

.method public final w(II)V
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.offsetSelection"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    iget-object p0, p0, Lpez;->a:Lpgc;

    .line 9
    .line 10
    :try_start_0
    iget-object v1, v0, Lpfw;->h:Lpgj;

    .line 11
    .line 12
    invoke-virtual {v1}, Lpgj;->h()Lpgi;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    iget v2, v1, Lpgi;->a:I

    .line 17
    .line 18
    add-int/2addr v2, p1

    .line 19
    iget p1, v1, Lpgi;->b:I

    .line 20
    .line 21
    add-int/2addr p1, p2

    .line 22
    invoke-virtual {v0, p0, v2, p1}, Lpfw;->o(Lpgc;II)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    throw p0
.end method

.method public final x(I)V
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.performContextMenuAction"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    check-cast v0, Lpfp;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    new-instance v1, Lncs;

    .line 20
    .line 21
    const/4 v2, 0x5

    .line 22
    invoke-direct {v1, v0, p1, v2}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 23
    .line 24
    .line 25
    check-cast p0, Lpfp;

    .line 26
    .line 27
    invoke-virtual {p0, v1}, Lpfp;->p(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    .line 30
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :catchall_0
    move-exception p0

    .line 35
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 36
    .line 37
    .line 38
    throw p0
.end method

.method public final y(I)V
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.performEditorAction"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    check-cast v0, Lpfp;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    new-instance v1, Lmqy;

    .line 20
    .line 21
    const/4 v2, 0x3

    .line 22
    invoke-direct {v1, v0, p1, v2}, Lmqy;-><init>(Ljava/lang/Object;II)V

    .line 23
    .line 24
    .line 25
    check-cast p0, Lpfp;

    .line 26
    .line 27
    invoke-virtual {p0, v1}, Lpfp;->p(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    .line 30
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :catchall_0
    move-exception p0

    .line 35
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 36
    .line 37
    .line 38
    throw p0
.end method

.method public final z(Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.performHandwritingGesture"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpez;->b:Lpfw;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    check-cast v0, Lpfp;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 20
    .line 21
    const/16 v2, 0x22

    .line 22
    .line 23
    if-lt v1, v2, :cond_0

    .line 24
    .line 25
    new-instance v1, Lpfh;

    .line 26
    .line 27
    invoke-direct {v1, v0, p1, p2, p3}, Lpfh;-><init>(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V

    .line 28
    .line 29
    .line 30
    check-cast p0, Lpfp;

    .line 31
    .line 32
    invoke-virtual {p0, v1}, Lpfp;->p(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    .line 34
    .line 35
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :catchall_0
    move-exception p0

    .line 40
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 41
    .line 42
    .line 43
    throw p0
.end method
