.class public Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;
.super Llzm;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Luey;

.field private static final c:Lwyx;

.field private static final d:Lwyx;


# instance fields
.field private e:Landroid/content/Context;

.field private f:Ljava/util/concurrent/Executor;

.field private g:Ljava/lang/String;

.field private h:Llue;


# direct methods
.method public static synthetic $r8$lambda$97OQ_75UeTG3jVunfznmec81ylw(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Ljava/lang/Boolean;)Lcom/google/android/gms/common/api/Status;
    .locals 1

    .line 1
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    const/4 v0, 0x3

    .line 6
    if-eqz p2, :cond_0

    .line 7
    .line 8
    sget-object p2, Lwpr;->a:Lwpr;

    .line 9
    .line 10
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 11
    .line 12
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {p1, v0, p2, p0}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 17
    .line 18
    .line 19
    sget-object p0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    sget-object p2, Lxxt;->c:Lxxt;

    .line 23
    .line 24
    invoke-static {p2}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 29
    .line 30
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {p1, v0, p2, p0}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 35
    .line 36
    .line 37
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 38
    .line 39
    const/16 p1, 0x61a9

    .line 40
    .line 41
    const-string p2, "Error occurs when deleting output directory!"

    .line 42
    .line 43
    const/4 v0, 0x0

    .line 44
    invoke-direct {p0, p1, p2, v0, v0}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-object p0
.end method

.method public static synthetic $r8$lambda$LOea8v46z5le_gs7E8JRTHW9KM4(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;)Lycb;
    .locals 8

    .line 1
    :try_start_0
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 2
    .line 3
    iget-object v0, v0, Llue;->e:Ljava/lang/String;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->c:Lwyx;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->d:Lwyx;

    .line 11
    .line 12
    :goto_0
    const/4 v1, 0x0

    .line 13
    invoke-virtual {v0, v1}, Lwyx;->E(I)Lxfp;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    const/16 v2, 0xa

    .line 22
    .line 23
    const/4 v3, 0x0

    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Ljava/lang/String;

    .line 31
    .line 32
    iget-object v4, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 33
    .line 34
    invoke-static {v4, v1}, Lbkj;->c(Landroid/content/Context;Ljava/lang/String;)I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-eqz v4, :cond_1

    .line 39
    .line 40
    new-instance v0, Lcom/google/android/gms/common/api/Status;

    .line 41
    .line 42
    const-string v4, "Must hold "

    .line 43
    .line 44
    const-string v5, " permission!"

    .line 45
    .line 46
    invoke-static {v1, v4, v5}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    invoke-direct {v0, v2, v1, v3, v3}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 51
    .line 52
    .line 53
    goto :goto_3

    .line 54
    :cond_1
    goto :goto_1

    .line 55
    :cond_2
    invoke-static {}, Lluz;->a()V

    .line 56
    .line 57
    .line 58
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 59
    .line 60
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-static {v0}, Luer;->b(Landroid/content/Context;)Luer;

    .line 65
    .line 66
    .line 67
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 68
    :try_start_1
    const-class v1, Llty;

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    check-cast v1, Llty;

    .line 75
    .line 76
    const-class v4, Llug;

    .line 77
    .line 78
    invoke-virtual {v0, v4}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    check-cast v4, Llug;

    .line 83
    .line 84
    invoke-direct {p0, v4, v1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b(Llug;Llty;)Z

    .line 85
    .line 86
    .line 87
    move-result v4

    .line 88
    if-eqz v4, :cond_3

    .line 89
    .line 90
    new-instance v1, Lcom/google/android/gms/common/api/Status;

    .line 91
    .line 92
    const-string v2, "InAppTraining API not enabled!"

    .line 93
    .line 94
    const/16 v4, 0x11

    .line 95
    .line 96
    invoke-direct {v1, v4, v2, v3, v3}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 97
    .line 98
    .line 99
    if-eqz v0, :cond_4

    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_3
    iget-object v4, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 103
    .line 104
    invoke-static {v1, v4}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->c(Llty;Llue;)V

    .line 105
    .line 106
    .line 107
    invoke-interface {v1}, Llty;->H()J

    .line 108
    .line 109
    .line 110
    move-result-wide v4

    .line 111
    const-wide/16 v6, 0x0

    .line 112
    .line 113
    cmp-long v1, v4, v6

    .line 114
    .line 115
    if-lez v1, :cond_5

    .line 116
    .line 117
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 118
    .line 119
    invoke-virtual {v1}, Llue;->c()[B

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    array-length v1, v1

    .line 124
    int-to-long v6, v1

    .line 125
    cmp-long v1, v6, v4

    .line 126
    .line 127
    if-lez v1, :cond_5

    .line 128
    .line 129
    new-instance v1, Lcom/google/android/gms/common/api/Status;

    .line 130
    .line 131
    const-string v4, "Context data size exceeds the limit"

    .line 132
    .line 133
    invoke-direct {v1, v2, v4, v3, v3}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 134
    .line 135
    .line 136
    if-eqz v0, :cond_4

    .line 137
    .line 138
    :goto_2
    :try_start_2
    invoke-virtual {v0}, Luer;->close()V

    .line 139
    .line 140
    .line 141
    :cond_4
    move-object v0, v1

    .line 142
    goto :goto_3

    .line 143
    :cond_5
    if-eqz v0, :cond_6

    .line 144
    .line 145
    invoke-virtual {v0}, Luer;->close()V

    .line 146
    .line 147
    .line 148
    :cond_6
    sget-object v0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 149
    .line 150
    :goto_3
    new-instance p0, Lybx;

    .line 151
    .line 152
    invoke-direct {p0, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    return-object p0

    .line 156
    :catchall_0
    move-exception v1

    .line 157
    if-eqz v0, :cond_7

    .line 158
    .line 159
    :try_start_3
    invoke-virtual {v0}, Luer;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 160
    .line 161
    .line 162
    goto :goto_4

    .line 163
    :catchall_1
    move-exception v0

    .line 164
    :try_start_4
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 165
    .line 166
    .line 167
    :cond_7
    :goto_4
    throw v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 168
    :catchall_2
    move-exception v0

    .line 169
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 170
    .line 171
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    invoke-static {p0, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 176
    .line 177
    .line 178
    throw v0
.end method

.method public static synthetic $r8$lambda$LuBzWy4wstyNXKJnW07wxeh91n8(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Ljava/io/IOException;)Lcom/google/android/gms/common/api/Status;
    .locals 1

    .line 1
    sget-object p2, Lxxt;->d:Lxxt;

    .line 2
    .line 3
    invoke-static {p2}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 8
    .line 9
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v0, 0x2

    .line 14
    invoke-virtual {p1, v0, p2, p0}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 15
    .line 16
    .line 17
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 18
    .line 19
    const/16 p1, 0x8

    .line 20
    .line 21
    const/4 p2, 0x0

    .line 22
    const-string v0, "IOException"

    .line 23
    .line 24
    invoke-direct {p0, p1, v0, p2, p2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 25
    .line 26
    .line 27
    return-object p0
.end method

.method public static synthetic $r8$lambda$PySnkXf-tCowkSDxm2KfNnLj1kk(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Llty;Landroid/content/Context;Ljava/lang/RuntimeException;)Lcom/google/android/gms/common/api/Status;
    .locals 2

    .line 1
    sget-object v0, Lxxt;->e:Lxxt;

    .line 2
    .line 3
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 8
    .line 9
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v1, 0x3

    .line 14
    invoke-virtual {p1, v1, v0, p0}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p2}, Llty;->bh()V

    .line 18
    .line 19
    .line 20
    invoke-static {p3, p4}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 21
    .line 22
    .line 23
    throw p4
.end method

.method public static synthetic $r8$lambda$R_YmcIhsVd8wIQoa0VUWJYUdglc(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Ljava/io/IOException;)Lcom/google/android/gms/common/api/Status;
    .locals 1

    .line 1
    sget-object p2, Lxxt;->d:Lxxt;

    .line 2
    .line 3
    invoke-static {p2}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 8
    .line 9
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v0, 0x3

    .line 14
    invoke-virtual {p1, v0, p2, p0}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 15
    .line 16
    .line 17
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 18
    .line 19
    const/16 p1, 0x8

    .line 20
    .line 21
    const/4 p2, 0x0

    .line 22
    const-string v0, "IOException"

    .line 23
    .line 24
    invoke-direct {p0, p1, v0, p2, p2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 25
    .line 26
    .line 27
    return-object p0
.end method

.method public static synthetic $r8$lambda$S7Oh0YAlT-hKLuXLgs2djCsEnlE(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;)Lycb;
    .locals 12

    .line 1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v4

    .line 7
    :try_start_0
    invoke-static {v4}, Luer;->b(Landroid/content/Context;)Luer;

    .line 8
    .line 9
    .line 10
    move-result-object v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 11
    :try_start_1
    const-class v0, Llug;

    .line 12
    .line 13
    invoke-virtual {v6, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Llug;

    .line 18
    .line 19
    const-class v1, Llty;

    .line 20
    .line 21
    invoke-virtual {v6, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    move-object v3, v1

    .line 26
    check-cast v3, Llty;

    .line 27
    .line 28
    invoke-direct {p0, v0, v3}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b(Llug;Llty;)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    const/16 v7, 0x11

    .line 33
    .line 34
    const/4 v2, 0x0

    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 38
    .line 39
    const-string v0, "InAppTraining API not enabled!"

    .line 40
    .line 41
    invoke-direct {p0, v7, v0, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 42
    .line 43
    .line 44
    new-instance v0, Lybx;

    .line 45
    .line 46
    invoke-direct {v0, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    if-eqz v6, :cond_2

    .line 50
    .line 51
    goto/16 :goto_0

    .line 52
    .line 53
    :cond_0
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 54
    .line 55
    invoke-static {v3, v1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->c(Llty;Llue;)V

    .line 56
    .line 57
    .line 58
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 59
    .line 60
    iget-object v1, v1, Llue;->m:Landroid/os/Bundle;

    .line 61
    .line 62
    if-eqz v1, :cond_1

    .line 63
    .line 64
    invoke-virtual {v1}, Landroid/os/Bundle;->size()I

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_1

    .line 69
    .line 70
    invoke-interface {v3}, Llty;->aT()Z

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    if-nez v1, :cond_1

    .line 75
    .line 76
    sget-object p0, Lufj;->dJ:Lufj;

    .line 77
    .line 78
    invoke-interface {v0, p0}, Llug;->e(Lufj;)V

    .line 79
    .line 80
    .line 81
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 82
    .line 83
    const-string v0, "Local computation with multiple input resources is not enabled."

    .line 84
    .line 85
    invoke-direct {p0, v7, v0, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 86
    .line 87
    .line 88
    new-instance v0, Lybx;

    .line 89
    .line 90
    invoke-direct {v0, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    if-eqz v6, :cond_2

    .line 94
    .line 95
    goto :goto_0

    .line 96
    :cond_1
    sget-object v1, Lufj;->aF:Lufj;

    .line 97
    .line 98
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 99
    .line 100
    .line 101
    invoke-static {v4}, Luer;->b(Landroid/content/Context;)Luer;

    .line 102
    .line 103
    .line 104
    move-result-object v8

    .line 105
    const-class v0, Lmaw;

    .line 106
    .line 107
    invoke-virtual {v6, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    move-object v2, v0

    .line 112
    check-cast v2, Lmaw;

    .line 113
    .line 114
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 115
    .line 116
    invoke-virtual {v2, v0}, Lmaw;->d(Llue;)Lycb;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    new-instance v1, Llwz;

    .line 125
    .line 126
    const/4 v5, 0x2

    .line 127
    invoke-direct {v1, p0, v2, v5}, Llwz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 128
    .line 129
    .line 130
    sget-object v9, Lyav;->a:Lyav;

    .line 131
    .line 132
    invoke-virtual {v0, v1, v9}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    const-class v1, Lmau;

    .line 137
    .line 138
    new-instance v5, Llwz;

    .line 139
    .line 140
    const/4 v10, 0x3

    .line 141
    invoke-direct {v5, p0, v2, v10}, Llwz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v0, v1, v5, v9}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    const-class v1, Ljava/io/IOException;

    .line 149
    .line 150
    new-instance v5, Llwz;

    .line 151
    .line 152
    const/4 v10, 0x4

    .line 153
    invoke-direct {v5, p0, v2, v10}, Llwz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v0, v1, v5, v9}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 157
    .line 158
    .line 159
    move-result-object v10

    .line 160
    const-class v11, Ljava/lang/RuntimeException;

    .line 161
    .line 162
    new-instance v0, Llxa;

    .line 163
    .line 164
    const/4 v5, 0x1

    .line 165
    move-object v1, p0

    .line 166
    invoke-direct/range {v0 .. v5}, Llxa;-><init>(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Llty;Landroid/content/Context;I)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v10, v11, v0, v9}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    new-instance p0, Lgjt;

    .line 174
    .line 175
    invoke-direct {p0, v8, v7}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 176
    .line 177
    .line 178
    iget-object v1, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->f:Ljava/util/concurrent/Executor;

    .line 179
    .line 180
    invoke-virtual {v0, p0, v1}, Lxzq;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 181
    .line 182
    .line 183
    if-eqz v6, :cond_2

    .line 184
    .line 185
    :goto_0
    :try_start_2
    invoke-virtual {v6}, Luer;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 186
    .line 187
    .line 188
    :cond_2
    return-object v0

    .line 189
    :catchall_0
    move-exception v0

    .line 190
    move-object p0, v0

    .line 191
    if-eqz v6, :cond_3

    .line 192
    .line 193
    :try_start_3
    invoke-virtual {v6}, Luer;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 194
    .line 195
    .line 196
    goto :goto_1

    .line 197
    :catchall_1
    move-exception v0

    .line 198
    :try_start_4
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 199
    .line 200
    .line 201
    :cond_3
    :goto_1
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 202
    :catchall_2
    move-exception v0

    .line 203
    move-object p0, v0

    .line 204
    invoke-static {v4, p0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 205
    .line 206
    .line 207
    throw p0
.end method

.method public static synthetic $r8$lambda$YlO8MyQP7SrPfvT1vOUSdP_YKBc(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Lmau;)Lcom/google/android/gms/common/api/Status;
    .locals 1

    .line 1
    sget-object p2, Lxxt;->b:Lxxt;

    .line 2
    .line 3
    invoke-static {p2}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 8
    .line 9
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v0, 0x2

    .line 14
    invoke-virtual {p1, v0, p2, p0}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 15
    .line 16
    .line 17
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 18
    .line 19
    const/16 p1, 0x8

    .line 20
    .line 21
    const/4 p2, 0x0

    .line 22
    const-string v0, "JobScheduler returned failure"

    .line 23
    .line 24
    invoke-direct {p0, p1, v0, p2, p2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 25
    .line 26
    .line 27
    return-object p0
.end method

.method public static synthetic $r8$lambda$la1LnQIx2Jdc3-Ai9gU7LAtJkuk(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Llty;Landroid/content/Context;Ljava/lang/RuntimeException;)Lcom/google/android/gms/common/api/Status;
    .locals 2

    .line 1
    sget-object v0, Lxxt;->e:Lxxt;

    .line 2
    .line 3
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 8
    .line 9
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v1, 0x2

    .line 14
    invoke-virtual {p1, v1, v0, p0}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p2}, Llty;->bh()V

    .line 18
    .line 19
    .line 20
    invoke-static {p3, p4}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 21
    .line 22
    .line 23
    throw p4
.end method

.method public static synthetic $r8$lambda$nXLQM9aoMYeviY1aLxC-hFHUC6E(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Ljava/lang/Void;)Lcom/google/android/gms/common/api/Status;
    .locals 1

    .line 1
    sget-object p2, Lwpr;->a:Lwpr;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 4
    .line 5
    new-instance v0, Lwrt;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    invoke-direct {v0, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x2

    .line 14
    invoke-virtual {p1, p0, p2, v0}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 15
    .line 16
    .line 17
    sget-object p0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 18
    .line 19
    return-object p0
.end method

.method public static synthetic $r8$lambda$poFBky4XYIfHtirXo9fhijCnZIs(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;)Lycb;
    .locals 11

    .line 1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v4

    .line 7
    :try_start_0
    invoke-static {v4}, Luer;->b(Landroid/content/Context;)Luer;

    .line 8
    .line 9
    .line 10
    move-result-object v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 11
    :try_start_1
    const-class v0, Llug;

    .line 12
    .line 13
    invoke-virtual {v6, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Llug;

    .line 18
    .line 19
    const-class v1, Llty;

    .line 20
    .line 21
    invoke-virtual {v6, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    move-object v3, v1

    .line 26
    check-cast v3, Llty;

    .line 27
    .line 28
    invoke-direct {p0, v0, v3}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b(Llug;Llty;)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_0

    .line 33
    .line 34
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 35
    .line 36
    const-string v0, "InAppTraining API not enabled!"

    .line 37
    .line 38
    const/16 v1, 0x11

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    invoke-direct {p0, v1, v0, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 42
    .line 43
    .line 44
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    if-eqz v6, :cond_1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    sget-object v1, Lufj;->aG:Lufj;

    .line 52
    .line 53
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 54
    .line 55
    .line 56
    invoke-static {v4}, Luer;->b(Landroid/content/Context;)Luer;

    .line 57
    .line 58
    .line 59
    move-result-object v7

    .line 60
    const-class v0, Lmaw;

    .line 61
    .line 62
    invoke-virtual {v6, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    move-object v2, v0

    .line 67
    check-cast v2, Lmaw;

    .line 68
    .line 69
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->g:Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {v2, v0}, Lmaw;->e(Ljava/lang/String;)Lycb;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    new-instance v1, Lizo;

    .line 80
    .line 81
    const/16 v5, 0x12

    .line 82
    .line 83
    invoke-direct {v1, p0, v2, v5}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    sget-object v8, Lyav;->a:Lyav;

    .line 87
    .line 88
    invoke-virtual {v0, v1, v8}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    const-class v1, Ljava/io/IOException;

    .line 93
    .line 94
    new-instance v5, Llwz;

    .line 95
    .line 96
    const/4 v9, 0x0

    .line 97
    invoke-direct {v5, p0, v2, v9}, Llwz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0, v1, v5, v8}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 101
    .line 102
    .line 103
    move-result-object v9

    .line 104
    const-class v10, Ljava/lang/RuntimeException;

    .line 105
    .line 106
    new-instance v0, Llxa;

    .line 107
    .line 108
    const/4 v5, 0x0

    .line 109
    move-object v1, p0

    .line 110
    invoke-direct/range {v0 .. v5}, Llxa;-><init>(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Llty;Landroid/content/Context;I)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v9, v10, v0, v8}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    new-instance v0, Llkx;

    .line 118
    .line 119
    const/16 v2, 0x8

    .line 120
    .line 121
    invoke-direct {v0, v7, v2}, Llkx;-><init>(Ljava/lang/Object;I)V

    .line 122
    .line 123
    .line 124
    iget-object v1, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->f:Ljava/util/concurrent/Executor;

    .line 125
    .line 126
    invoke-virtual {p0, v0, v1}, Lxzq;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 127
    .line 128
    .line 129
    if-eqz v6, :cond_1

    .line 130
    .line 131
    :goto_0
    :try_start_2
    invoke-virtual {v6}, Luer;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 132
    .line 133
    .line 134
    :cond_1
    return-object p0

    .line 135
    :catchall_0
    move-exception v0

    .line 136
    move-object p0, v0

    .line 137
    if-eqz v6, :cond_2

    .line 138
    .line 139
    :try_start_3
    invoke-virtual {v6}, Luer;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 140
    .line 141
    .line 142
    goto :goto_1

    .line 143
    :catchall_1
    move-exception v0

    .line 144
    :try_start_4
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 145
    .line 146
    .line 147
    :cond_2
    :goto_1
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 148
    :catchall_2
    move-exception v0

    .line 149
    move-object p0, v0

    .line 150
    invoke-static {v4, p0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 151
    .line 152
    .line 153
    throw p0
.end method

.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "brella"

    .line 2
    .line 3
    const-string v1, "InAppTrainerImpl"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lues;->b(Ljava/lang/String;Ljava/lang/String;)Luey;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 10
    .line 11
    const-string v0, "android.permission.INTERNET"

    .line 12
    .line 13
    const-string v1, "android.permission.ACCESS_NETWORK_STATE"

    .line 14
    .line 15
    const-string v2, "android.permission.RECEIVE_BOOT_COMPLETED"

    .line 16
    .line 17
    invoke-static {v2, v0, v1}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->c:Lwyx;

    .line 22
    .line 23
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->d:Lwyx;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Llzm;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private final b(Llug;Llty;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-interface {p2, p0}, Llty;->aA(Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    sget-object p0, Lufj;->cM:Lufj;

    .line 18
    .line 19
    invoke-interface {p1, p0}, Llug;->e(Lufj;)V

    .line 20
    .line 21
    .line 22
    const/4 p0, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x0

    .line 25
    :goto_0
    return p0
.end method

.method private static c(Llty;Llue;)V
    .locals 0

    .line 1
    iget-object p1, p1, Llue;->g:Landroid/net/Uri;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Llty;->be()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method


# virtual methods
.method public initV26(Llrp;Llrp;Llue;Llli;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->initW24(Llrp;Llrp;Llue;Llli;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public initW24(Llrp;Llrp;Llue;Llli;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->initY2020W18(Llrp;Llrp;Llue;Llli;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public initY2020W18(Llrp;Llrp;Llue;Llli;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->initY2020W30(Llrp;Llrp;Llue;Llli;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public initY2020W30(Llrp;Llrp;Llue;Llli;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->initY2020W36(Llrp;Llrp;Llue;Llli;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public initY2020W36(Llrp;Llrp;Llue;Llli;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->initY2021W30(Llrp;Llrp;Llue;Llli;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public initY2021W30(Llrp;Llrp;Llue;Llli;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->initY2022W24(Llrp;Llrp;Llue;Llli;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public initY2022W24(Llrp;Llrp;Llue;Llli;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->initY2023W12(Llrp;Llrp;Llue;Llli;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public initY2023W12(Llrp;Llrp;Llue;Llli;)Z
    .locals 3

    .line 1
    invoke-static {p1}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Landroid/content/Context;

    .line 6
    .line 7
    iput-object p1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 8
    .line 9
    :try_start_0
    iget-object p1, p3, Llue;->b:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {p1}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/16 v1, 0xa

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    new-instance p1, Lcom/google/android/gms/common/api/Status;

    .line 21
    .line 22
    const-string p2, "Invalid session name"

    .line 23
    .line 24
    invoke-direct {p1, v1, p2, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 25
    .line 26
    .line 27
    sget-object p2, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 28
    .line 29
    invoke-static {p4, p1, p2}, Lpjh;->bv(Llli;Lcom/google/android/gms/common/api/Status;Luey;)V

    .line 30
    .line 31
    .line 32
    goto/16 :goto_0

    .line 33
    .line 34
    :cond_0
    iget v0, p3, Llue;->c:I

    .line 35
    .line 36
    if-nez v0, :cond_1

    .line 37
    .line 38
    new-instance p1, Lcom/google/android/gms/common/api/Status;

    .line 39
    .line 40
    const-string p2, "Invalid job ID"

    .line 41
    .line 42
    invoke-direct {p1, v1, p2, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 43
    .line 44
    .line 45
    sget-object p2, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 46
    .line 47
    invoke-static {p4, p1, p2}, Lpjh;->bv(Llli;Lcom/google/android/gms/common/api/Status;Luey;)V

    .line 48
    .line 49
    .line 50
    goto/16 :goto_0

    .line 51
    .line 52
    :cond_1
    iget-object v0, p3, Llue;->g:Landroid/net/Uri;

    .line 53
    .line 54
    if-nez v0, :cond_2

    .line 55
    .line 56
    iget-object v0, p3, Llue;->e:Ljava/lang/String;

    .line 57
    .line 58
    invoke-static {v0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-eqz v0, :cond_6

    .line 63
    .line 64
    new-instance p1, Lcom/google/android/gms/common/api/Status;

    .line 65
    .line 66
    const-string p2, "Missing population name or plan URI"

    .line 67
    .line 68
    invoke-direct {p1, v1, p2, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 69
    .line 70
    .line 71
    sget-object p2, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 72
    .line 73
    invoke-static {p4, p1, p2}, Lpjh;->bv(Llli;Lcom/google/android/gms/common/api/Status;Luey;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_2
    iget-object v0, p3, Llue;->e:Ljava/lang/String;

    .line 78
    .line 79
    invoke-static {v0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    if-nez v0, :cond_3

    .line 84
    .line 85
    new-instance p1, Lcom/google/android/gms/common/api/Status;

    .line 86
    .line 87
    const-string p2, "Cannot set options for both federation and local computation"

    .line 88
    .line 89
    invoke-direct {p1, v1, p2, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 90
    .line 91
    .line 92
    sget-object p2, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 93
    .line 94
    invoke-static {p4, p1, p2}, Lpjh;->bv(Llli;Lcom/google/android/gms/common/api/Status;Luey;)V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_3
    iget-object v0, p3, Llue;->l:Landroid/net/Uri;

    .line 99
    .line 100
    if-nez v0, :cond_4

    .line 101
    .line 102
    iget-object v0, p3, Llue;->m:Landroid/os/Bundle;

    .line 103
    .line 104
    invoke-virtual {v0}, Landroid/os/Bundle;->isEmpty()Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-eqz v0, :cond_4

    .line 109
    .line 110
    new-instance p1, Lcom/google/android/gms/common/api/Status;

    .line 111
    .line 112
    const-string p2, "Missing input directory"

    .line 113
    .line 114
    invoke-direct {p1, v1, p2, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 115
    .line 116
    .line 117
    sget-object p2, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 118
    .line 119
    invoke-static {p4, p1, p2}, Lpjh;->bv(Llli;Lcom/google/android/gms/common/api/Status;Luey;)V

    .line 120
    .line 121
    .line 122
    goto :goto_0

    .line 123
    :cond_4
    iget-object v0, p3, Llue;->j:Landroid/net/Uri;

    .line 124
    .line 125
    if-nez v0, :cond_5

    .line 126
    .line 127
    new-instance p1, Lcom/google/android/gms/common/api/Status;

    .line 128
    .line 129
    const-string p2, "Missing output directory"

    .line 130
    .line 131
    invoke-direct {p1, v1, p2, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 132
    .line 133
    .line 134
    sget-object p2, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 135
    .line 136
    invoke-static {p4, p1, p2}, Lpjh;->bv(Llli;Lcom/google/android/gms/common/api/Status;Luey;)V

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_5
    iget-object v0, p3, Llue;->k:Llui;

    .line 141
    .line 142
    if-nez v0, :cond_6

    .line 143
    .line 144
    new-instance p1, Lcom/google/android/gms/common/api/Status;

    .line 145
    .line 146
    const-string p2, "Missing training interval"

    .line 147
    .line 148
    invoke-direct {p1, v1, p2, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 149
    .line 150
    .line 151
    sget-object p2, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 152
    .line 153
    invoke-static {p4, p1, p2}, Lpjh;->bv(Llli;Lcom/google/android/gms/common/api/Status;Luey;)V

    .line 154
    .line 155
    .line 156
    goto :goto_0

    .line 157
    :cond_6
    invoke-static {p2}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object p2

    .line 161
    check-cast p2, Ljava/util/concurrent/Executor;

    .line 162
    .line 163
    iput-object p2, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->f:Ljava/util/concurrent/Executor;

    .line 164
    .line 165
    iput-object p3, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->h:Llue;

    .line 166
    .line 167
    iput-object p1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->g:Ljava/lang/String;

    .line 168
    .line 169
    new-instance p1, Llxb;

    .line 170
    .line 171
    const/4 p2, 0x2

    .line 172
    invoke-direct {p1, p0, p2}, Llxb;-><init>(Leml;I)V

    .line 173
    .line 174
    .line 175
    iget-object p2, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->f:Ljava/util/concurrent/Executor;

    .line 176
    .line 177
    sget-object p3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 178
    .line 179
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 180
    .line 181
    invoke-static {p1, p4, p2, p3, v0}, Lpjh;->bw(Llxh;Llli;Ljava/util/concurrent/Executor;Luey;Landroid/content/Context;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Error; {:try_start_0 .. :try_end_0} :catch_0

    .line 182
    .line 183
    .line 184
    :goto_0
    const/4 p0, 0x1

    .line 185
    return p0

    .line 186
    :catch_0
    move-exception p1

    .line 187
    goto :goto_1

    .line 188
    :catch_1
    move-exception p1

    .line 189
    :goto_1
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 190
    .line 191
    invoke-static {p0, p1}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 192
    .line 193
    .line 194
    throw p1
.end method

.method public start(ILlli;)V
    .locals 2

    .line 1
    new-instance p1, Llxb;

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    invoke-direct {p1, p0, v0}, Llxb;-><init>(Leml;I)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->f:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    sget-object v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {p1, p2, v0, v1, p0}, Lpjh;->bw(Llxh;Llli;Ljava/util/concurrent/Executor;Luey;Landroid/content/Context;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public stop(Llli;)V
    .locals 3

    .line 1
    new-instance v0, Llxb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, v1}, Llxb;-><init>(Leml;I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->f:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    sget-object v2, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->b:Luey;

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->e:Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {v0, p1, v1, v2, p0}, Lpjh;->bw(Llxh;Llli;Ljava/util/concurrent/Executor;Luey;Landroid/content/Context;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
