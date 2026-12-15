.class public final Llwy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llxh;


# instance fields
.field final synthetic a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;

.field private final b:I


# direct methods
.method public constructor <init>(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;I)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llwy;->a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput p2, p0, Llwy;->b:I

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 13

    .line 1
    :try_start_0
    iget v0, p0, Llwy;->b:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    if-eq v0, v2, :cond_0

    .line 9
    .line 10
    const/4 v4, 0x2

    .line 11
    if-eq v0, v4, :cond_0

    .line 12
    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    new-instance v0, Lcom/google/android/gms/common/api/Status;

    .line 16
    .line 17
    const-string v1, "Unknown InAppTrainerType!"

    .line 18
    .line 19
    const/16 v2, 0xa

    .line 20
    .line 21
    invoke-direct {v0, v2, v1, v3, v3}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0

    .line 29
    :cond_0
    iget-object v4, p0, Llwy;->a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;

    .line 30
    .line 31
    iget-object v5, v4, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;->a:Landroid/content/Context;

    .line 32
    .line 33
    invoke-virtual {v5}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 34
    .line 35
    .line 36
    move-result-object v9

    .line 37
    invoke-static {v9}, Luer;->b(Landroid/content/Context;)Luer;

    .line 38
    .line 39
    .line 40
    move-result-object v11
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 41
    :try_start_1
    const-class v5, Llug;

    .line 42
    .line 43
    invoke-virtual {v11, v5}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    check-cast v5, Llug;

    .line 48
    .line 49
    const-class v6, Llty;

    .line 50
    .line 51
    invoke-virtual {v11, v6}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    move-object v8, v6

    .line 56
    check-cast v8, Llty;

    .line 57
    .line 58
    invoke-virtual {v4, v5, v8}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;->b(Llug;Llty;)Z

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    if-eqz v6, :cond_1

    .line 63
    .line 64
    new-instance v0, Lcom/google/android/gms/common/api/Status;

    .line 65
    .line 66
    const-string v1, "InAppTraining API not enabled!"

    .line 67
    .line 68
    const/16 v2, 0x11

    .line 69
    .line 70
    invoke-direct {v0, v2, v1, v3, v3}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 71
    .line 72
    .line 73
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    if-eqz v11, :cond_5

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_1
    sget-object v3, Lufj;->dj:Lufj;

    .line 81
    .line 82
    invoke-interface {v5, v3}, Llug;->e(Lufj;)V

    .line 83
    .line 84
    .line 85
    invoke-static {v9}, Luer;->b(Landroid/content/Context;)Luer;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    const-class v5, Lmaw;

    .line 90
    .line 91
    invoke-virtual {v11, v5}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v5

    .line 95
    move-object v6, v5

    .line 96
    check-cast v6, Lmaw;

    .line 97
    .line 98
    const/4 v5, 0x5

    .line 99
    const/4 v7, 0x4

    .line 100
    if-eqz v0, :cond_3

    .line 101
    .line 102
    if-eq v0, v2, :cond_2

    .line 103
    .line 104
    if-ne v0, v1, :cond_4

    .line 105
    .line 106
    const/4 v2, 0x6

    .line 107
    goto :goto_0

    .line 108
    :cond_2
    move v2, v5

    .line 109
    goto :goto_0

    .line 110
    :cond_3
    move v2, v7

    .line 111
    :cond_4
    :goto_0
    invoke-virtual {v6, v0}, Lmaw;->c(I)Lycb;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    new-instance v1, Ljsf;

    .line 120
    .line 121
    invoke-direct {v1, v6, v2, v7}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 122
    .line 123
    .line 124
    sget-object v12, Lyav;->a:Lyav;

    .line 125
    .line 126
    invoke-virtual {v0, v1, v12}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    const-class v1, Ljava/io/IOException;

    .line 131
    .line 132
    new-instance v7, Ljsf;

    .line 133
    .line 134
    invoke-direct {v7, v6, v2, v5}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v0, v1, v7, v12}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    const-class v1, Ljava/lang/RuntimeException;

    .line 142
    .line 143
    new-instance v5, Lixb;

    .line 144
    .line 145
    const/4 v10, 0x2

    .line 146
    move v7, v2

    .line 147
    invoke-direct/range {v5 .. v10}, Lixb;-><init>(Lmaw;ILlty;Landroid/content/Context;I)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v0, v1, v5, v12}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    new-instance v1, Llkx;

    .line 155
    .line 156
    const/4 v2, 0x7

    .line 157
    invoke-direct {v1, v3, v2}, Llkx;-><init>(Ljava/lang/Object;I)V

    .line 158
    .line 159
    .line 160
    iget-object v2, v4, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;->b:Ljava/util/concurrent/Executor;

    .line 161
    .line 162
    invoke-interface {v0, v1, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 163
    .line 164
    .line 165
    if-eqz v11, :cond_5

    .line 166
    .line 167
    :goto_1
    :try_start_2
    invoke-virtual {v11}, Luer;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 168
    .line 169
    .line 170
    :cond_5
    move-object p0, v0

    .line 171
    return-object p0

    .line 172
    :catchall_0
    move-exception v0

    .line 173
    move-object v1, v0

    .line 174
    if-eqz v11, :cond_6

    .line 175
    .line 176
    :try_start_3
    invoke-virtual {v11}, Luer;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 177
    .line 178
    .line 179
    goto :goto_2

    .line 180
    :catchall_1
    move-exception v0

    .line 181
    :try_start_4
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 182
    .line 183
    .line 184
    :cond_6
    :goto_2
    throw v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 185
    :catchall_2
    move-exception v0

    .line 186
    iget-object p0, p0, Llwy;->a:Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;

    .line 187
    .line 188
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerCancellerImpl;->a:Landroid/content/Context;

    .line 189
    .line 190
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    invoke-static {p0, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 195
    .line 196
    .line 197
    throw v0
.end method
