.class public final Ltik;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacsc;


# instance fields
.field final synthetic a:Ltil;

.field private final b:Ltii;

.field private c:Lj$/time/Instant;

.field private d:Ljava/lang/String;


# direct methods
.method public constructor <init>(Ltil;Ltii;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltik;->a:Ltil;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    sget-object p1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 10
    .line 11
    iput-object p1, p0, Ltik;->c:Lj$/time/Instant;

    .line 12
    .line 13
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-virtual {p1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iput-object p1, p0, Ltik;->d:Ljava/lang/String;

    .line 22
    .line 23
    iput-object p2, p0, Ltik;->b:Ltii;

    .line 24
    .line 25
    return-void
.end method

.method private final d(Ljava/lang/String;)V
    .locals 6

    .line 1
    iget-object v0, p0, Ltik;->c:Lj$/time/Instant;

    .line 2
    .line 3
    sget-object v1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const-string v1, "checkAndReportDecoderSilence"

    .line 10
    .line 11
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner$SbgResponseStreamObserver"

    .line 12
    .line 13
    const-string v3, "SbgAsrRunner.java"

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    sget-object p0, Ltil;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const/16 p1, 0x3e4

    .line 26
    .line 27
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string p1, "Skip checking decoder silence since speech didn\'t start. [SD]"

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object v0, p0, Ltik;->c:Lj$/time/Instant;

    .line 40
    .line 41
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 42
    .line 43
    .line 44
    move-result-object v4

    .line 45
    invoke-static {v0, v4}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sget-object v4, Ltil;->c:Lj$/time/Duration;

    .line 50
    .line 51
    invoke-virtual {v0, v4}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    if-lez v4, :cond_1

    .line 56
    .line 57
    iget-object v4, p0, Ltik;->a:Ltil;

    .line 58
    .line 59
    invoke-static {v0}, Laatr;->f(Lj$/time/Duration;)Laawq;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    iget-object v4, v4, Ltil;->o:Ltey;

    .line 64
    .line 65
    invoke-interface {v4, v5, p1}, Ltey;->k(Laawq;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    sget-object v4, Ltil;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    check-cast v4, Lxhd;

    .line 75
    .line 76
    const/16 v5, 0x3ec

    .line 77
    .line 78
    invoke-interface {v4, v2, v1, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    check-cast v1, Lxhd;

    .line 83
    .line 84
    invoke-virtual {v0}, Lj$/time/Duration;->toSeconds()J

    .line 85
    .line 86
    .line 87
    move-result-wide v2

    .line 88
    const-string v0, "%d seconds decoder silence reported for locale %s. [SD]"

    .line 89
    .line 90
    invoke-interface {v1, v0, v2, v3, p1}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    :cond_1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    iput-object p1, p0, Ltik;->c:Lj$/time/Instant;

    .line 98
    .line 99
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    sget-object v0, Ltil;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x3a6

    .line 10
    .line 11
    const-string v2, "SbgAsrRunner.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner$SbgResponseStreamObserver"

    .line 14
    .line 15
    const-string v4, "onCompleted"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "#onCompleted: Client side [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lmta;

    .line 29
    .line 30
    const/16 v1, 0x10

    .line 31
    .line 32
    invoke-direct {v0, v1}, Lmta;-><init>(I)V

    .line 33
    .line 34
    .line 35
    iget-object v1, p0, Ltik;->a:Ltil;

    .line 36
    .line 37
    iget-object p0, p0, Ltik;->b:Ltii;

    .line 38
    .line 39
    invoke-virtual {v1, p0, v0}, Ltil;->b(Ltii;Ljava/util/function/Consumer;)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object v0, Ltil;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x398

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner$SbgResponseStreamObserver"

    .line 12
    .line 13
    const-string v4, "onError"

    .line 14
    .line 15
    const-string v5, "SbgAsrRunner.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "#onError: Client side: %s [SD]"

    .line 24
    .line 25
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v6

    .line 29
    invoke-interface {v1, v2, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Ltik;->b:Ltii;

    .line 33
    .line 34
    iget-boolean v2, v1, Ltii;->d:Z

    .line 35
    .line 36
    if-nez v2, :cond_4

    .line 37
    .line 38
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    if-eqz p1, :cond_0

    .line 42
    .line 43
    instance-of v0, p1, Lvjr;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    const/4 v3, 0x1

    .line 47
    if-nez v0, :cond_3

    .line 48
    .line 49
    instance-of v0, p1, Lvjq;

    .line 50
    .line 51
    if-nez v0, :cond_2

    .line 52
    .line 53
    instance-of v0, p1, Lvjp;

    .line 54
    .line 55
    if-nez v0, :cond_1

    .line 56
    .line 57
    :cond_0
    iget-object p0, p0, Ltik;->a:Ltil;

    .line 58
    .line 59
    new-instance v0, Lrvg;

    .line 60
    .line 61
    const/16 v2, 0xf

    .line 62
    .line 63
    invoke-direct {v0, p1, v2}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0, v1, v0}, Ltil;->b(Ltii;Ljava/util/function/Consumer;)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    check-cast p1, Lvjp;

    .line 71
    .line 72
    sget-object p0, Labkm;->a:Labkm;

    .line 73
    .line 74
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    invoke-virtual {p0}, Laawz;->O()V

    .line 79
    .line 80
    .line 81
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 82
    .line 83
    check-cast p0, Labkm;

    .line 84
    .line 85
    const/4 p1, 0x3

    .line 86
    iput p1, p0, Labkm;->c:I

    .line 87
    .line 88
    iget p1, p0, Labkm;->b:I

    .line 89
    .line 90
    or-int/2addr p1, v3

    .line 91
    iput p1, p0, Labkm;->b:I

    .line 92
    .line 93
    throw v2

    .line 94
    :cond_2
    check-cast p1, Lvjq;

    .line 95
    .line 96
    sget-object p0, Labkm;->a:Labkm;

    .line 97
    .line 98
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-virtual {p0}, Laawz;->O()V

    .line 103
    .line 104
    .line 105
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 106
    .line 107
    check-cast p0, Labkm;

    .line 108
    .line 109
    const/4 p1, 0x2

    .line 110
    iput p1, p0, Labkm;->c:I

    .line 111
    .line 112
    iget p1, p0, Labkm;->b:I

    .line 113
    .line 114
    or-int/2addr p1, v3

    .line 115
    iput p1, p0, Labkm;->b:I

    .line 116
    .line 117
    throw v2

    .line 118
    :cond_3
    check-cast p1, Lvjr;

    .line 119
    .line 120
    sget-object p0, Labkm;->a:Labkm;

    .line 121
    .line 122
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    invoke-virtual {p0}, Laawz;->O()V

    .line 127
    .line 128
    .line 129
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 130
    .line 131
    check-cast p0, Labkm;

    .line 132
    .line 133
    iput v3, p0, Labkm;->c:I

    .line 134
    .line 135
    iget p1, p0, Labkm;->b:I

    .line 136
    .line 137
    or-int/2addr p1, v3

    .line 138
    iput p1, p0, Labkm;->b:I

    .line 139
    .line 140
    throw v2

    .line 141
    :cond_4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    check-cast p0, Lxhd;

    .line 146
    .line 147
    const/16 p1, 0x39d

    .line 148
    .line 149
    invoke-interface {p0, v3, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast p0, Lxhd;

    .line 154
    .line 155
    const-string p1, "Ignoring a late error of a finished session [SD]"

    .line 156
    .line 157
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    :goto_0
    return-void
.end method

.method public final synthetic c(Ljava/lang/Object;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Lvlk;

    .line 6
    .line 7
    iget-object v4, v0, Ltik;->b:Ltii;

    .line 8
    .line 9
    iget-boolean v2, v4, Ltii;->d:Z

    .line 10
    .line 11
    const-string v8, "SbgAsrRunner.java"

    .line 12
    .line 13
    if-nez v2, :cond_23

    .line 14
    .line 15
    iget-boolean v2, v4, Ltii;->e:Z

    .line 16
    .line 17
    if-nez v2, :cond_23

    .line 18
    .line 19
    iget v2, v1, Lvlk;->b:I

    .line 20
    .line 21
    const/4 v9, 0x2

    .line 22
    const/4 v10, 0x3

    .line 23
    const/4 v11, 0x1

    .line 24
    if-eq v2, v9, :cond_0

    .line 25
    .line 26
    if-eq v2, v10, :cond_0

    .line 27
    .line 28
    if-ne v2, v11, :cond_1

    .line 29
    .line 30
    iget-object v2, v1, Lvlk;->c:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v2, Lvlj;

    .line 33
    .line 34
    iget v2, v2, Lvlj;->b:I

    .line 35
    .line 36
    invoke-static {v2}, La;->ay(I)I

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-eqz v2, :cond_1

    .line 41
    .line 42
    if-ne v2, v10, :cond_1

    .line 43
    .line 44
    :cond_0
    iget-object v2, v0, Ltik;->a:Ltil;

    .line 45
    .line 46
    iget-boolean v3, v4, Ltii;->b:Z

    .line 47
    .line 48
    if-eqz v3, :cond_1

    .line 49
    .line 50
    iget-object v3, v4, Ltii;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 51
    .line 52
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    if-nez v3, :cond_1

    .line 57
    .line 58
    iget-object v2, v2, Ltil;->q:Ljava/util/concurrent/Executor;

    .line 59
    .line 60
    new-instance v3, Ltfh;

    .line 61
    .line 62
    const/16 v5, 0x8

    .line 63
    .line 64
    invoke-direct {v3, v4, v5}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    invoke-interface {v2, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 68
    .line 69
    .line 70
    :cond_1
    iget v2, v1, Lvlk;->b:I

    .line 71
    .line 72
    const/4 v12, 0x0

    .line 73
    const/4 v13, 0x4

    .line 74
    const-string v14, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 75
    .line 76
    if-ne v2, v9, :cond_2

    .line 77
    .line 78
    iget-object v3, v0, Ltik;->a:Ltil;

    .line 79
    .line 80
    iget-object v2, v1, Lvlk;->c:Ljava/lang/Object;

    .line 81
    .line 82
    move-object v5, v2

    .line 83
    check-cast v5, Lvlh;

    .line 84
    .line 85
    new-instance v2, Lnwf;

    .line 86
    .line 87
    const/16 v6, 0x10

    .line 88
    .line 89
    const/4 v7, 0x0

    .line 90
    invoke-direct/range {v2 .. v7}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 91
    .line 92
    .line 93
    iget-object v3, v3, Ltil;->q:Ljava/util/concurrent/Executor;

    .line 94
    .line 95
    invoke-interface {v3, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 96
    .line 97
    .line 98
    goto/16 :goto_4

    .line 99
    .line 100
    :cond_2
    if-ne v2, v10, :cond_3

    .line 101
    .line 102
    iget-object v2, v0, Ltik;->a:Ltil;

    .line 103
    .line 104
    iget-object v3, v1, Lvlk;->c:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v3, Lvld;

    .line 107
    .line 108
    new-instance v5, Ltig;

    .line 109
    .line 110
    invoke-direct {v5, v2, v4, v3}, Ltig;-><init>(Ltil;Ltii;Lvld;)V

    .line 111
    .line 112
    .line 113
    iget-object v2, v2, Ltil;->q:Ljava/util/concurrent/Executor;

    .line 114
    .line 115
    invoke-interface {v2, v5}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 116
    .line 117
    .line 118
    goto/16 :goto_4

    .line 119
    .line 120
    :cond_3
    const/4 v3, 0x6

    .line 121
    if-ne v2, v3, :cond_14

    .line 122
    .line 123
    iget-object v2, v0, Ltik;->a:Ltil;

    .line 124
    .line 125
    iget-object v3, v1, Lvlk;->c:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast v3, Lablc;

    .line 128
    .line 129
    sget-object v5, Ltil;->a:Lxhg;

    .line 130
    .line 131
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 132
    .line 133
    .line 134
    move-result-object v6

    .line 135
    check-cast v6, Lxhd;

    .line 136
    .line 137
    const/16 v7, 0x575

    .line 138
    .line 139
    const-string v15, "handleSodaEvent"

    .line 140
    .line 141
    invoke-interface {v6, v14, v15, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object v6

    .line 145
    check-cast v6, Lxhd;

    .line 146
    .line 147
    const-string v7, "#handleSodaEvent [SD]"

    .line 148
    .line 149
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    iget-object v6, v2, Ltil;->N:Lvon;

    .line 153
    .line 154
    invoke-virtual {v6}, Lvon;->g()Z

    .line 155
    .line 156
    .line 157
    move-result v6

    .line 158
    iget-object v7, v3, Lablc;->h:Labkq;

    .line 159
    .line 160
    if-nez v7, :cond_4

    .line 161
    .line 162
    sget-object v7, Labkq;->a:Labkq;

    .line 163
    .line 164
    :cond_4
    iget v7, v7, Labkq;->b:I

    .line 165
    .line 166
    if-ne v7, v11, :cond_9

    .line 167
    .line 168
    iget-object v3, v3, Lablc;->h:Labkq;

    .line 169
    .line 170
    if-nez v3, :cond_5

    .line 171
    .line 172
    sget-object v3, Labkq;->a:Labkq;

    .line 173
    .line 174
    :cond_5
    iget v7, v3, Labkq;->b:I

    .line 175
    .line 176
    if-ne v7, v11, :cond_6

    .line 177
    .line 178
    iget-object v3, v3, Labkq;->c:Ljava/lang/Object;

    .line 179
    .line 180
    check-cast v3, Labko;

    .line 181
    .line 182
    goto :goto_0

    .line 183
    :cond_6
    sget-object v3, Labko;->a:Labko;

    .line 184
    .line 185
    :goto_0
    iget v3, v3, Labko;->b:I

    .line 186
    .line 187
    invoke-static {v3}, Labkn;->b(I)Labkn;

    .line 188
    .line 189
    .line 190
    move-result-object v3

    .line 191
    if-nez v3, :cond_7

    .line 192
    .line 193
    sget-object v3, Labkn;->a:Labkn;

    .line 194
    .line 195
    :cond_7
    iput-object v3, v2, Ltil;->L:Labkn;

    .line 196
    .line 197
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object v3

    .line 201
    check-cast v3, Lxhd;

    .line 202
    .line 203
    const/16 v5, 0x57b

    .line 204
    .line 205
    invoke-interface {v3, v14, v15, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object v3

    .line 209
    check-cast v3, Lxhd;

    .line 210
    .line 211
    iget-object v5, v2, Ltil;->L:Labkn;

    .line 212
    .line 213
    invoke-virtual {v5}, Labkn;->name()Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object v5

    .line 217
    const-string v7, "#handleSodaEvent: asr state start with type %s [SD]"

    .line 218
    .line 219
    invoke-interface {v3, v7, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 220
    .line 221
    .line 222
    iget-object v3, v2, Ltil;->L:Labkn;

    .line 223
    .line 224
    sget-object v5, Labkn;->e:Labkn;

    .line 225
    .line 226
    if-ne v3, v5, :cond_8

    .line 227
    .line 228
    iget-object v3, v4, Ltii;->m:Lacjv;

    .line 229
    .line 230
    invoke-virtual {v2, v3}, Ltil;->j(Lacjv;)V

    .line 231
    .line 232
    .line 233
    :cond_8
    iget-object v3, v2, Ltil;->m:Lj$/util/Optional;

    .line 234
    .line 235
    new-instance v5, Ltif;

    .line 236
    .line 237
    invoke-direct {v5, v2, v6, v12}, Ltif;-><init>(Ljava/lang/Object;ZI)V

    .line 238
    .line 239
    .line 240
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 241
    .line 242
    .line 243
    iget-object v7, v5, Ltif;->b:Ljava/lang/Object;

    .line 244
    .line 245
    iget-boolean v5, v5, Ltif;->a:Z

    .line 246
    .line 247
    invoke-virtual {v3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object v3

    .line 251
    check-cast v3, Lsl;

    .line 252
    .line 253
    check-cast v7, Ltil;

    .line 254
    .line 255
    iget-object v7, v7, Ltil;->L:Labkn;

    .line 256
    .line 257
    invoke-virtual {v7}, Labkn;->name()Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object v7

    .line 261
    invoke-virtual {v3, v5, v7}, Lsl;->h(ZLjava/lang/String;)V

    .line 262
    .line 263
    .line 264
    if-eqz v6, :cond_15

    .line 265
    .line 266
    iget-object v3, v2, Ltil;->l:Ltea;

    .line 267
    .line 268
    iget-object v2, v2, Ltil;->L:Labkn;

    .line 269
    .line 270
    invoke-interface {v3, v2}, Ltea;->d(Labkn;)V

    .line 271
    .line 272
    .line 273
    goto/16 :goto_4

    .line 274
    .line 275
    :cond_9
    iget-object v7, v3, Lablc;->d:Lablb;

    .line 276
    .line 277
    if-nez v7, :cond_a

    .line 278
    .line 279
    sget-object v7, Lablb;->a:Lablb;

    .line 280
    .line 281
    :cond_a
    iget v7, v7, Lablb;->b:I

    .line 282
    .line 283
    if-ne v7, v11, :cond_b

    .line 284
    .line 285
    iget-object v7, v2, Ltil;->m:Lj$/util/Optional;

    .line 286
    .line 287
    new-instance v10, Ltif;

    .line 288
    .line 289
    invoke-direct {v10, v2, v6, v9}, Ltif;-><init>(Ljava/lang/Object;ZI)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v7}, Lj$/util/Optional;->isPresent()Z

    .line 293
    .line 294
    .line 295
    iget-object v9, v10, Ltif;->b:Ljava/lang/Object;

    .line 296
    .line 297
    iget-boolean v10, v10, Ltif;->a:Z

    .line 298
    .line 299
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    move-result-object v7

    .line 303
    check-cast v7, Lsl;

    .line 304
    .line 305
    check-cast v9, Ltil;

    .line 306
    .line 307
    iget-object v9, v9, Ltil;->L:Labkn;

    .line 308
    .line 309
    invoke-virtual {v9}, Labkn;->name()Ljava/lang/String;

    .line 310
    .line 311
    .line 312
    move-result-object v9

    .line 313
    invoke-virtual {v7, v10, v9}, Lsl;->e(ZLjava/lang/String;)V

    .line 314
    .line 315
    .line 316
    if-eqz v6, :cond_b

    .line 317
    .line 318
    iget-boolean v6, v2, Ltil;->K:Z

    .line 319
    .line 320
    if-nez v6, :cond_b

    .line 321
    .line 322
    iget-object v6, v2, Ltil;->l:Ltea;

    .line 323
    .line 324
    iget-object v7, v2, Ltil;->L:Labkn;

    .line 325
    .line 326
    invoke-interface {v6, v7}, Ltea;->c(Labkn;)V

    .line 327
    .line 328
    .line 329
    iput-boolean v11, v2, Ltil;->K:Z

    .line 330
    .line 331
    :cond_b
    iget-object v6, v3, Lablc;->d:Lablb;

    .line 332
    .line 333
    if-nez v6, :cond_c

    .line 334
    .line 335
    sget-object v6, Lablb;->a:Lablb;

    .line 336
    .line 337
    :cond_c
    iget v7, v6, Lablb;->b:I

    .line 338
    .line 339
    if-ne v7, v11, :cond_d

    .line 340
    .line 341
    iget-object v6, v6, Lablb;->c:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast v6, Labkt;

    .line 344
    .line 345
    goto :goto_1

    .line 346
    :cond_d
    sget-object v6, Labkt;->a:Labkt;

    .line 347
    .line 348
    :goto_1
    iget v6, v6, Labkt;->b:I

    .line 349
    .line 350
    const v7, 0x8000

    .line 351
    .line 352
    .line 353
    and-int/2addr v6, v7

    .line 354
    if-eqz v6, :cond_15

    .line 355
    .line 356
    iget-object v3, v3, Lablc;->d:Lablb;

    .line 357
    .line 358
    if-nez v3, :cond_e

    .line 359
    .line 360
    sget-object v3, Lablb;->a:Lablb;

    .line 361
    .line 362
    :cond_e
    iget v6, v3, Lablb;->b:I

    .line 363
    .line 364
    if-ne v6, v11, :cond_f

    .line 365
    .line 366
    iget-object v3, v3, Lablb;->c:Ljava/lang/Object;

    .line 367
    .line 368
    check-cast v3, Labkt;

    .line 369
    .line 370
    goto :goto_2

    .line 371
    :cond_f
    sget-object v3, Labkt;->a:Labkt;

    .line 372
    .line 373
    :goto_2
    iget-object v3, v3, Labkt;->f:Labkl;

    .line 374
    .line 375
    if-nez v3, :cond_10

    .line 376
    .line 377
    sget-object v3, Labkl;->a:Labkl;

    .line 378
    .line 379
    :cond_10
    iget-boolean v6, v3, Labkl;->c:Z

    .line 380
    .line 381
    if-eqz v6, :cond_15

    .line 382
    .line 383
    iget-boolean v6, v3, Labkl;->d:Z

    .line 384
    .line 385
    if-eqz v6, :cond_11

    .line 386
    .line 387
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object v3

    .line 391
    check-cast v3, Lxhd;

    .line 392
    .line 393
    const/16 v5, 0x597

    .line 394
    .line 395
    invoke-interface {v3, v14, v15, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 396
    .line 397
    .line 398
    move-result-object v3

    .line 399
    check-cast v3, Lxhd;

    .line 400
    .line 401
    const-string v5, "Speech Enhancement hypothesis applied for final recognition [SD]"

    .line 402
    .line 403
    invoke-interface {v3, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    iget-object v3, v4, Ltii;->m:Lacjv;

    .line 407
    .line 408
    invoke-virtual {v2, v3}, Ltil;->j(Lacjv;)V

    .line 409
    .line 410
    .line 411
    goto/16 :goto_4

    .line 412
    .line 413
    :cond_11
    iget v2, v3, Labkl;->b:I

    .line 414
    .line 415
    and-int/lit16 v2, v2, 0x400

    .line 416
    .line 417
    if-eqz v2, :cond_15

    .line 418
    .line 419
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 420
    .line 421
    .line 422
    move-result-object v2

    .line 423
    check-cast v2, Lxhd;

    .line 424
    .line 425
    const/16 v5, 0x59a

    .line 426
    .line 427
    invoke-interface {v2, v14, v15, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 428
    .line 429
    .line 430
    move-result-object v2

    .line 431
    check-cast v2, Lxhd;

    .line 432
    .line 433
    iget-object v3, v3, Labkl;->e:Labkk;

    .line 434
    .line 435
    if-nez v3, :cond_12

    .line 436
    .line 437
    sget-object v3, Labkk;->a:Labkk;

    .line 438
    .line 439
    :cond_12
    iget v3, v3, Labkk;->b:I

    .line 440
    .line 441
    invoke-static {v3}, Laakf;->d(I)I

    .line 442
    .line 443
    .line 444
    move-result v3

    .line 445
    if-eqz v3, :cond_13

    .line 446
    .line 447
    packed-switch v3, :pswitch_data_0

    .line 448
    .line 449
    .line 450
    :pswitch_0
    const-string v3, "AICORE_WER_EXCEEDED"

    .line 451
    .line 452
    goto :goto_3

    .line 453
    :pswitch_1
    const-string v3, "AICORE_TRANSCRIPT_EMPTY_AFTER_FILTERING"

    .line 454
    .line 455
    goto :goto_3

    .line 456
    :pswitch_2
    const-string v3, "AICORE_TRANSCRIPT_EMPTY"

    .line 457
    .line 458
    goto :goto_3

    .line 459
    :pswitch_3
    const-string v3, "AICORE_EXCEPTION"

    .line 460
    .line 461
    goto :goto_3

    .line 462
    :pswitch_4
    const-string v3, "AICORE_INTERNAL_ERROR"

    .line 463
    .line 464
    goto :goto_3

    .line 465
    :pswitch_5
    const-string v3, "AICORE_REQUEST_FAILED"

    .line 466
    .line 467
    goto :goto_3

    .line 468
    :pswitch_6
    const-string v3, "AICORE_TIMEOUT"

    .line 469
    .line 470
    goto :goto_3

    .line 471
    :pswitch_7
    const-string v3, "AICORE_ENCODING_MISSING"

    .line 472
    .line 473
    goto :goto_3

    .line 474
    :pswitch_8
    const-string v3, "AICORE_ENCODING_EMPTY"

    .line 475
    .line 476
    goto :goto_3

    .line 477
    :pswitch_9
    const-string v3, "AICORE_ENCODER_INTERNAL_ERROR"

    .line 478
    .line 479
    goto :goto_3

    .line 480
    :pswitch_a
    const-string v3, "AICORE_ENCODER_REQUEST_FAILED"

    .line 481
    .line 482
    goto :goto_3

    .line 483
    :pswitch_b
    const-string v3, "AICORE_ENCODER_TIMEOUT"

    .line 484
    .line 485
    goto :goto_3

    .line 486
    :pswitch_c
    const-string v3, "AICORE_AUDIO_LENGTH_INVALID"

    .line 487
    .line 488
    goto :goto_3

    .line 489
    :pswitch_d
    const-string v3, "AICORE_FAILED_TO_RETRIEVE_AUDIO"

    .line 490
    .line 491
    goto :goto_3

    .line 492
    :cond_13
    :pswitch_e
    const-string v3, "AICORE_ERROR_UNSPECIFIED"

    .line 493
    .line 494
    :goto_3
    const-string v5, "Speech Enhancement not used for final recognition due to AiCore error: %s [SD]"

    .line 495
    .line 496
    invoke-interface {v2, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 497
    .line 498
    .line 499
    goto :goto_4

    .line 500
    :cond_14
    if-ne v2, v13, :cond_15

    .line 501
    .line 502
    iget-object v3, v0, Ltik;->a:Ltil;

    .line 503
    .line 504
    iget-object v2, v1, Lvlk;->c:Ljava/lang/Object;

    .line 505
    .line 506
    move-object v5, v2

    .line 507
    check-cast v5, Lvlg;

    .line 508
    .line 509
    iget-object v2, v5, Lvlg;->b:Ljava/lang/String;

    .line 510
    .line 511
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 512
    .line 513
    .line 514
    move-result v2

    .line 515
    if-nez v2, :cond_15

    .line 516
    .line 517
    iget-object v9, v3, Ltil;->q:Ljava/util/concurrent/Executor;

    .line 518
    .line 519
    new-instance v2, Lnwf;

    .line 520
    .line 521
    const/16 v6, 0xf

    .line 522
    .line 523
    const/4 v7, 0x0

    .line 524
    invoke-direct/range {v2 .. v7}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 525
    .line 526
    .line 527
    invoke-interface {v9, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 528
    .line 529
    .line 530
    :cond_15
    :goto_4
    iget v2, v1, Lvlk;->b:I

    .line 531
    .line 532
    if-ne v2, v11, :cond_1b

    .line 533
    .line 534
    iget-object v3, v0, Ltik;->a:Ltil;

    .line 535
    .line 536
    if-ne v2, v11, :cond_16

    .line 537
    .line 538
    iget-object v2, v1, Lvlk;->c:Ljava/lang/Object;

    .line 539
    .line 540
    check-cast v2, Lvlj;

    .line 541
    .line 542
    goto :goto_5

    .line 543
    :cond_16
    sget-object v2, Lvlj;->a:Lvlj;

    .line 544
    .line 545
    :goto_5
    iget v5, v2, Lvlj;->b:I

    .line 546
    .line 547
    invoke-static {v5}, La;->ay(I)I

    .line 548
    .line 549
    .line 550
    move-result v6

    .line 551
    if-nez v6, :cond_17

    .line 552
    .line 553
    move v6, v11

    .line 554
    :cond_17
    add-int/lit8 v6, v6, -0x1

    .line 555
    .line 556
    const/16 v7, 0xa

    .line 557
    .line 558
    const-string v9, "handleStatusUpdate"

    .line 559
    .line 560
    packed-switch v6, :pswitch_data_1

    .line 561
    .line 562
    .line 563
    goto/16 :goto_7

    .line 564
    .line 565
    :pswitch_f
    sget-object v2, Ltil;->a:Lxhg;

    .line 566
    .line 567
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 568
    .line 569
    .line 570
    move-result-object v2

    .line 571
    check-cast v2, Lxhd;

    .line 572
    .line 573
    const/16 v5, 0x44c

    .line 574
    .line 575
    invoke-interface {v2, v14, v9, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 576
    .line 577
    .line 578
    move-result-object v2

    .line 579
    check-cast v2, Lxhd;

    .line 580
    .line 581
    const-string v5, "#handleStatusUpdate RecognizerReady [SD]"

    .line 582
    .line 583
    invoke-interface {v2, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 584
    .line 585
    .line 586
    iget-object v2, v3, Ltil;->q:Ljava/util/concurrent/Executor;

    .line 587
    .line 588
    new-instance v3, Ltfh;

    .line 589
    .line 590
    invoke-direct {v3, v4, v7}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 591
    .line 592
    .line 593
    invoke-interface {v2, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 594
    .line 595
    .line 596
    goto/16 :goto_7

    .line 597
    .line 598
    :pswitch_10
    sget-object v5, Ltil;->a:Lxhg;

    .line 599
    .line 600
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 601
    .line 602
    .line 603
    move-result-object v5

    .line 604
    check-cast v5, Lxhd;

    .line 605
    .line 606
    const/16 v6, 0x442

    .line 607
    .line 608
    invoke-interface {v5, v14, v9, v6, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 609
    .line 610
    .line 611
    move-result-object v5

    .line 612
    check-cast v5, Lxhd;

    .line 613
    .line 614
    iget v6, v2, Lvlj;->c:I

    .line 615
    .line 616
    invoke-static {v6}, Lvli;->b(I)Lvli;

    .line 617
    .line 618
    .line 619
    move-result-object v6

    .line 620
    if-nez v6, :cond_18

    .line 621
    .line 622
    sget-object v6, Lvli;->a:Lvli;

    .line 623
    .line 624
    :cond_18
    const-string v7, "#statusUpdateEvent Error: %s [SD]"

    .line 625
    .line 626
    invoke-interface {v5, v7, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 627
    .line 628
    .line 629
    iget v2, v2, Lvlj;->c:I

    .line 630
    .line 631
    invoke-static {v2}, Lvli;->b(I)Lvli;

    .line 632
    .line 633
    .line 634
    move-result-object v2

    .line 635
    if-nez v2, :cond_19

    .line 636
    .line 637
    sget-object v2, Lvli;->a:Lvli;

    .line 638
    .line 639
    :cond_19
    new-instance v5, Ljgb;

    .line 640
    .line 641
    iget v2, v2, Lvli;->o:I

    .line 642
    .line 643
    const/4 v6, 0x5

    .line 644
    invoke-direct {v5, v2, v6}, Ljgb;-><init>(II)V

    .line 645
    .line 646
    .line 647
    invoke-virtual {v3, v4, v5}, Ltil;->b(Ltii;Ljava/util/function/Consumer;)V

    .line 648
    .line 649
    .line 650
    goto :goto_7

    .line 651
    :pswitch_11
    sget-object v2, Ltil;->a:Lxhg;

    .line 652
    .line 653
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 654
    .line 655
    .line 656
    move-result-object v2

    .line 657
    check-cast v2, Lxhd;

    .line 658
    .line 659
    const/16 v5, 0x43c

    .line 660
    .line 661
    invoke-interface {v2, v14, v9, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 662
    .line 663
    .line 664
    move-result-object v2

    .line 665
    check-cast v2, Lxhd;

    .line 666
    .line 667
    const-string v5, "#handleStatusUpdate Stoppped [SD]"

    .line 668
    .line 669
    invoke-interface {v2, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 670
    .line 671
    .line 672
    new-instance v2, Lmta;

    .line 673
    .line 674
    const/16 v5, 0xf

    .line 675
    .line 676
    invoke-direct {v2, v5}, Lmta;-><init>(I)V

    .line 677
    .line 678
    .line 679
    invoke-virtual {v3, v4, v2}, Ltil;->b(Ltii;Ljava/util/function/Consumer;)V

    .line 680
    .line 681
    .line 682
    goto :goto_7

    .line 683
    :pswitch_12
    invoke-static {v5}, La;->ay(I)I

    .line 684
    .line 685
    .line 686
    move-result v2

    .line 687
    if-nez v2, :cond_1a

    .line 688
    .line 689
    move v5, v11

    .line 690
    goto :goto_6

    .line 691
    :cond_1a
    move v5, v2

    .line 692
    :goto_6
    iget-object v8, v3, Ltil;->q:Ljava/util/concurrent/Executor;

    .line 693
    .line 694
    new-instance v2, Lpfn;

    .line 695
    .line 696
    const/4 v6, 0x7

    .line 697
    const/4 v7, 0x0

    .line 698
    invoke-direct/range {v2 .. v7}, Lpfn;-><init>(Ljava/lang/Object;Ljava/lang/Object;II[B)V

    .line 699
    .line 700
    .line 701
    invoke-interface {v8, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 702
    .line 703
    .line 704
    goto :goto_7

    .line 705
    :pswitch_13
    sget-object v2, Ltil;->a:Lxhg;

    .line 706
    .line 707
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 708
    .line 709
    .line 710
    move-result-object v2

    .line 711
    check-cast v2, Lxhd;

    .line 712
    .line 713
    const/16 v5, 0x40a

    .line 714
    .line 715
    invoke-interface {v2, v14, v9, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 716
    .line 717
    .line 718
    move-result-object v2

    .line 719
    check-cast v2, Lxhd;

    .line 720
    .line 721
    const-string v5, "#handleStatusUpdate Ready [SD]"

    .line 722
    .line 723
    invoke-interface {v2, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 724
    .line 725
    .line 726
    iget-object v2, v3, Ltil;->l:Ltea;

    .line 727
    .line 728
    invoke-interface {v2}, Ltea;->v()V

    .line 729
    .line 730
    .line 731
    iget-object v2, v3, Ltil;->e:Lybg;

    .line 732
    .line 733
    new-instance v5, Lnsz;

    .line 734
    .line 735
    const/4 v6, 0x0

    .line 736
    invoke-direct {v5, v3, v4, v7, v6}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 737
    .line 738
    .line 739
    iget-object v6, v3, Ltil;->r:Lyce;

    .line 740
    .line 741
    invoke-virtual {v2, v5, v6}, Lybg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 742
    .line 743
    .line 744
    move-result-object v2

    .line 745
    new-array v5, v12, [Ljava/lang/Object;

    .line 746
    .line 747
    const-string v6, "ASR Ready transition task failed [SD]"

    .line 748
    .line 749
    invoke-static {v2, v6, v5}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 750
    .line 751
    .line 752
    iget-object v2, v3, Ltil;->q:Ljava/util/concurrent/Executor;

    .line 753
    .line 754
    new-instance v3, Ltfh;

    .line 755
    .line 756
    const/16 v5, 0x9

    .line 757
    .line 758
    invoke-direct {v3, v4, v5}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 759
    .line 760
    .line 761
    invoke-interface {v2, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 762
    .line 763
    .line 764
    :cond_1b
    :goto_7
    iget v2, v1, Lvlk;->b:I

    .line 765
    .line 766
    if-ne v2, v11, :cond_1d

    .line 767
    .line 768
    if-ne v2, v11, :cond_1c

    .line 769
    .line 770
    iget-object v2, v1, Lvlk;->c:Ljava/lang/Object;

    .line 771
    .line 772
    check-cast v2, Lvlj;

    .line 773
    .line 774
    goto :goto_8

    .line 775
    :cond_1c
    sget-object v2, Lvlj;->a:Lvlj;

    .line 776
    .line 777
    :goto_8
    iget v2, v2, Lvlj;->b:I

    .line 778
    .line 779
    invoke-static {v2}, La;->ay(I)I

    .line 780
    .line 781
    .line 782
    move-result v2

    .line 783
    if-eqz v2, :cond_1d

    .line 784
    .line 785
    const/4 v3, 0x3

    .line 786
    if-ne v2, v3, :cond_1d

    .line 787
    .line 788
    sget-object v1, Ltil;->a:Lxhg;

    .line 789
    .line 790
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 791
    .line 792
    .line 793
    move-result-object v1

    .line 794
    iput-object v1, v0, Ltik;->c:Lj$/time/Instant;

    .line 795
    .line 796
    goto :goto_c

    .line 797
    :cond_1d
    iget v2, v1, Lvlk;->b:I

    .line 798
    .line 799
    if-ne v2, v11, :cond_1f

    .line 800
    .line 801
    if-ne v2, v11, :cond_1e

    .line 802
    .line 803
    iget-object v2, v1, Lvlk;->c:Ljava/lang/Object;

    .line 804
    .line 805
    check-cast v2, Lvlj;

    .line 806
    .line 807
    goto :goto_9

    .line 808
    :cond_1e
    sget-object v2, Lvlj;->a:Lvlj;

    .line 809
    .line 810
    :goto_9
    iget v2, v2, Lvlj;->b:I

    .line 811
    .line 812
    invoke-static {v2}, La;->ay(I)I

    .line 813
    .line 814
    .line 815
    move-result v2

    .line 816
    if-eqz v2, :cond_1f

    .line 817
    .line 818
    if-ne v2, v13, :cond_1f

    .line 819
    .line 820
    iget-object v1, v0, Ltik;->d:Ljava/lang/String;

    .line 821
    .line 822
    invoke-direct {v0, v1}, Ltik;->d(Ljava/lang/String;)V

    .line 823
    .line 824
    .line 825
    goto :goto_c

    .line 826
    :cond_1f
    iget v2, v1, Lvlk;->b:I

    .line 827
    .line 828
    const/4 v3, 0x2

    .line 829
    if-ne v2, v3, :cond_21

    .line 830
    .line 831
    iget-object v2, v1, Lvlk;->c:Ljava/lang/Object;

    .line 832
    .line 833
    check-cast v2, Lvlh;

    .line 834
    .line 835
    iget-object v2, v2, Lvlh;->b:Ljava/lang/String;

    .line 836
    .line 837
    invoke-direct {v0, v2}, Ltik;->d(Ljava/lang/String;)V

    .line 838
    .line 839
    .line 840
    iget v2, v1, Lvlk;->b:I

    .line 841
    .line 842
    if-ne v2, v3, :cond_20

    .line 843
    .line 844
    iget-object v1, v1, Lvlk;->c:Ljava/lang/Object;

    .line 845
    .line 846
    check-cast v1, Lvlh;

    .line 847
    .line 848
    goto :goto_a

    .line 849
    :cond_20
    sget-object v1, Lvlh;->a:Lvlh;

    .line 850
    .line 851
    :goto_a
    iget-object v1, v1, Lvlh;->b:Ljava/lang/String;

    .line 852
    .line 853
    iput-object v1, v0, Ltik;->d:Ljava/lang/String;

    .line 854
    .line 855
    goto :goto_c

    .line 856
    :cond_21
    const/4 v3, 0x3

    .line 857
    if-ne v2, v3, :cond_24

    .line 858
    .line 859
    iget-object v2, v1, Lvlk;->c:Ljava/lang/Object;

    .line 860
    .line 861
    check-cast v2, Lvld;

    .line 862
    .line 863
    iget-object v2, v2, Lvld;->b:Ljava/lang/String;

    .line 864
    .line 865
    invoke-direct {v0, v2}, Ltik;->d(Ljava/lang/String;)V

    .line 866
    .line 867
    .line 868
    iget v2, v1, Lvlk;->b:I

    .line 869
    .line 870
    if-ne v2, v3, :cond_22

    .line 871
    .line 872
    iget-object v1, v1, Lvlk;->c:Ljava/lang/Object;

    .line 873
    .line 874
    check-cast v1, Lvld;

    .line 875
    .line 876
    goto :goto_b

    .line 877
    :cond_22
    sget-object v1, Lvld;->a:Lvld;

    .line 878
    .line 879
    :goto_b
    iget-object v1, v1, Lvld;->b:Ljava/lang/String;

    .line 880
    .line 881
    iput-object v1, v0, Ltik;->d:Ljava/lang/String;

    .line 882
    .line 883
    goto :goto_c

    .line 884
    :cond_23
    sget-object v0, Ltil;->a:Lxhg;

    .line 885
    .line 886
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 887
    .line 888
    .line 889
    move-result-object v0

    .line 890
    check-cast v0, Lxhd;

    .line 891
    .line 892
    const-string v1, "onNext"

    .line 893
    .line 894
    const/16 v2, 0x37e

    .line 895
    .line 896
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner$SbgResponseStreamObserver"

    .line 897
    .line 898
    invoke-interface {v0, v3, v1, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 899
    .line 900
    .line 901
    move-result-object v0

    .line 902
    check-cast v0, Lxhd;

    .line 903
    .line 904
    const-string v1, "Ignoring a late event of a finished session [SD]"

    .line 905
    .line 906
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 907
    .line 908
    .line 909
    :cond_24
    :goto_c
    return-void

    .line 910
    nop

    .line 911
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_0
        :pswitch_1
    .end packed-switch

    .line 912
    .line 913
    .line 914
    .line 915
    .line 916
    .line 917
    .line 918
    .line 919
    .line 920
    .line 921
    .line 922
    .line 923
    .line 924
    .line 925
    .line 926
    .line 927
    .line 928
    .line 929
    .line 930
    .line 931
    .line 932
    .line 933
    .line 934
    .line 935
    .line 936
    .line 937
    .line 938
    .line 939
    .line 940
    .line 941
    .line 942
    .line 943
    .line 944
    .line 945
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_13
        :pswitch_12
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
    .end packed-switch
.end method
