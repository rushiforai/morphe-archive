.class public final Lkud;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lktc;


# static fields
.field public static final a:Lxhg;

.field static final b:J

.field private static final f:J

.field private static final g:Lwsg;


# instance fields
.field public final c:Lksp;

.field public final d:Lomf;

.field e:Lxaf;

.field private final h:Ljava/util/concurrent/Executor;

.field private final i:Lqzm;

.field private final j:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/fallback/FallbackOnDeviceRecognitionProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkud;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lnie;->f:Lnie;

    .line 10
    .line 11
    const-wide/16 v1, 0x32

    .line 12
    .line 13
    invoke-virtual {v0, v1, v2}, Lnie;->a(J)J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    sput-wide v0, Lkud;->f:J

    .line 18
    .line 19
    const/16 v0, 0x2c

    .line 20
    .line 21
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Lkud;->g:Lwsg;

    .line 34
    .line 35
    sget-object v0, Ljava/util/concurrent/TimeUnit;->DAYS:Ljava/util/concurrent/TimeUnit;

    .line 36
    .line 37
    const-wide v0, 0x9a7ec800L

    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    sput-wide v0, Lkud;->b:J

    .line 43
    .line 44
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 4

    .line 1
    const-string v0, "gboard-small-speech-packs"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lksp;->b(Landroid/content/Context;Ljava/lang/String;)Lksp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-static {p1, v1}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    iget-object v1, v1, Lnqa;->d:Lycf;

    .line 17
    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    new-instance v2, Lfhl;

    .line 22
    .line 23
    const/16 v3, 0xa

    .line 24
    .line 25
    invoke-direct {v2, p0, v3}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    iput-object v2, p0, Lkud;->d:Lomf;

    .line 29
    .line 30
    iput-object p2, p0, Lkud;->j:Lqhw;

    .line 31
    .line 32
    iput-object v0, p0, Lkud;->c:Lksp;

    .line 33
    .line 34
    iput-object v1, p0, Lkud;->h:Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    iput-object p1, p0, Lkud;->i:Lqzm;

    .line 37
    .line 38
    sget-object p1, Lsms;->m:Lomh;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lkud;->f(Lomh;)V

    .line 41
    .line 42
    .line 43
    invoke-interface {p1, v2}, Lomh;->i(Lomf;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lktt;)Lkth;
    .locals 6

    .line 1
    invoke-virtual {p0, p1, p2}, Lkud;->c(Landroid/content/Context;Lktt;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-string v1, "getRecognizer"

    .line 6
    .line 7
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/fallback/FallbackOnDeviceRecognitionProvider"

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const-string v4, "FallbackOnDeviceRecognitionProvider.java"

    .line 11
    .line 12
    if-eqz v0, :cond_3

    .line 13
    .line 14
    iget-object v0, p2, Lktt;->b:Lskw;

    .line 15
    .line 16
    iget-object p2, p2, Lktt;->c:Ljava/util/Collection;

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    if-eqz p2, :cond_4

    .line 21
    .line 22
    invoke-interface {p2}, Ljava/util/Collection;->isEmpty()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_4

    .line 27
    .line 28
    move-object v0, v3

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object v5, p0, Lkud;->c:Lksp;

    .line 31
    .line 32
    invoke-virtual {v5, v0}, Lksp;->c(Lskw;)Ljava/io/File;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    :goto_0
    if-nez v0, :cond_1

    .line 37
    .line 38
    if-eqz p2, :cond_1

    .line 39
    .line 40
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    if-eqz v5, :cond_1

    .line 49
    .line 50
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Lskw;

    .line 55
    .line 56
    iget-object v5, p0, Lkud;->c:Lksp;

    .line 57
    .line 58
    invoke-virtual {v5, v0}, Lksp;->c(Lskw;)Ljava/io/File;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    if-nez v0, :cond_1

    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_1
    if-nez v0, :cond_2

    .line 66
    .line 67
    sget-object p0, Lkud;->a:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p0, Lxhd;

    .line 74
    .line 75
    const/16 p1, 0xb9

    .line 76
    .line 77
    invoke-interface {p0, v2, v1, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lxhd;

    .line 82
    .line 83
    const-string p1, "newRecognizer() : No speech pack."

    .line 84
    .line 85
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_2
    iget-object p0, p0, Lkud;->j:Lqhw;

    .line 90
    .line 91
    new-instance v3, Lktb;

    .line 92
    .line 93
    sget-object p2, Lktg;->b:Lktg;

    .line 94
    .line 95
    invoke-direct {v3, p1, p0, v0, p2}, Lktb;-><init>(Landroid/content/Context;Lqhw;Ljava/io/File;Lktg;)V

    .line 96
    .line 97
    .line 98
    goto :goto_2

    .line 99
    :cond_3
    sget-object p0, Lkud;->a:Lxhg;

    .line 100
    .line 101
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    check-cast p0, Lxhd;

    .line 106
    .line 107
    const/16 p1, 0xa2

    .line 108
    .line 109
    invoke-interface {p0, v2, v1, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    check-cast p0, Lxhd;

    .line 114
    .line 115
    const-string p1, "newRecognizer() : cannot handle."

    .line 116
    .line 117
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    :cond_4
    :goto_2
    return-object v3
.end method

.method public final synthetic b(Landroid/content/Context;Lktt;Lsmi;)Lkth;
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2}, Lktd;->a(Landroid/content/Context;Lktt;)Lkth;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final c(Landroid/content/Context;Lktt;)Z
    .locals 5

    .line 1
    sget-object p1, Lktp;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    const-string v0, "canHandle"

    .line 14
    .line 15
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/fallback/FallbackOnDeviceRecognitionProvider"

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    const-string v3, "FallbackOnDeviceRecognitionProvider.java"

    .line 19
    .line 20
    if-eqz p1, :cond_3

    .line 21
    .line 22
    iget-object p1, p2, Lktt;->b:Lskw;

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    sget-object v4, Lskw;->e:Lskw;

    .line 27
    .line 28
    invoke-virtual {p1, v4}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_0

    .line 33
    .line 34
    const/4 p1, 0x1

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    move p1, v2

    .line 37
    :goto_0
    iget-object p2, p2, Lktt;->c:Ljava/util/Collection;

    .line 38
    .line 39
    if-nez p1, :cond_2

    .line 40
    .line 41
    invoke-static {p2}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    if-nez p1, :cond_1

    .line 46
    .line 47
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    if-eqz p2, :cond_1

    .line 56
    .line 57
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    check-cast p2, Lskw;

    .line 62
    .line 63
    sget-object v4, Lskw;->e:Lskw;

    .line 64
    .line 65
    invoke-virtual {p2, v4}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result p2

    .line 69
    if-nez p2, :cond_2

    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_1
    sget-object p0, Lkud;->a:Lxhg;

    .line 73
    .line 74
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    check-cast p0, Lxhd;

    .line 79
    .line 80
    const/16 p1, 0x94

    .line 81
    .line 82
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lxhd;

    .line 87
    .line 88
    const-string p1, "canHandle() : Only en-us is supported for fallback on-device recognition."

    .line 89
    .line 90
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    goto :goto_2

    .line 94
    :cond_2
    iget-object p0, p0, Lkud;->c:Lksp;

    .line 95
    .line 96
    sget-object p1, Lskw;->e:Lskw;

    .line 97
    .line 98
    invoke-virtual {p0, p1}, Lksp;->i(Lskw;)Z

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    sget-object p0, Lkud;->a:Lxhg;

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
    const/16 p1, 0x9a

    .line 111
    .line 112
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    check-cast p0, Lxhd;

    .line 117
    .line 118
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    const-string p2, "canHandle(): en-us pack availability = %b"

    .line 123
    .line 124
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    goto :goto_2

    .line 128
    :cond_3
    sget-object p0, Lkud;->a:Lxhg;

    .line 129
    .line 130
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    check-cast p0, Lxhd;

    .line 135
    .line 136
    const/16 p1, 0x7e

    .line 137
    .line 138
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    check-cast p0, Lxhd;

    .line 143
    .line 144
    const-string p1, "canHandle() : Fallback on-device recognition not enabled."

    .line 145
    .line 146
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    :goto_2
    return v2
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lkud;->c:Lksp;

    .line 2
    .line 3
    invoke-virtual {p0}, Lksp;->d()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final e(Lskw;)V
    .locals 8

    .line 1
    sget-object v0, Lkud;->a:Lxhg;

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
    const/16 v2, 0xd0

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/fallback/FallbackOnDeviceRecognitionProvider"

    .line 12
    .line 13
    const-string v4, "maybeScheduleAutoPackDownload"

    .line 14
    .line 15
    const-string v5, "FallbackOnDeviceRecognitionProvider.java"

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
    const-string v2, "maybeScheduleAutoPackDownload() for language tag %s"

    .line 24
    .line 25
    invoke-interface {v1, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lkud;->c:Lksp;

    .line 29
    .line 30
    invoke-virtual {v1, p1}, Lksp;->i(Lskw;)Z

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-eqz v2, :cond_0

    .line 35
    .line 36
    invoke-virtual {v1}, Lksp;->j()Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-eqz v2, :cond_0

    .line 41
    .line 42
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lxhd;

    .line 47
    .line 48
    const/16 v0, 0xd2

    .line 49
    .line 50
    invoke-interface {p0, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lxhd;

    .line 55
    .line 56
    const-string v0, "maybeScheduleAutoPackDownload() : pack for %s is on disk and up to date"

    .line 57
    .line 58
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :cond_0
    invoke-virtual {p0, p1}, Lkud;->g(Lskw;)Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 73
    .line 74
    .line 75
    move-result-wide v2

    .line 76
    sget-wide v4, Lkud;->b:J

    .line 77
    .line 78
    sub-long/2addr v2, v4

    .line 79
    iget-object v0, p0, Lkud;->i:Lqzm;

    .line 80
    .line 81
    invoke-static {v0}, Lkrx;->d(Lqzm;)Ljava/util/List;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    const/4 v4, 0x0

    .line 90
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v5

    .line 94
    if-eqz v5, :cond_2

    .line 95
    .line 96
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    check-cast v5, Ljava/lang/Long;

    .line 101
    .line 102
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 103
    .line 104
    .line 105
    move-result-wide v5

    .line 106
    cmp-long v5, v5, v2

    .line 107
    .line 108
    if-ltz v5, :cond_1

    .line 109
    .line 110
    add-int/lit8 v4, v4, 0x1

    .line 111
    .line 112
    :cond_1
    goto :goto_0

    .line 113
    :cond_2
    int-to-long v2, v4

    .line 114
    const-wide/16 v4, 0x5

    .line 115
    .line 116
    cmp-long v0, v2, v4

    .line 117
    .line 118
    if-ltz v0, :cond_3

    .line 119
    .line 120
    new-instance v0, Landroid/os/StatFs;

    .line 121
    .line 122
    invoke-static {}, Landroid/os/Environment;->getDataDirectory()Ljava/io/File;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    invoke-virtual {v2}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 127
    .line 128
    .line 129
    move-result-object v2

    .line 130
    invoke-direct {v0, v2}, Landroid/os/StatFs;-><init>(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v0}, Landroid/os/StatFs;->getBlockSizeLong()J

    .line 134
    .line 135
    .line 136
    move-result-wide v2

    .line 137
    invoke-virtual {v0}, Landroid/os/StatFs;->getAvailableBlocksLong()J

    .line 138
    .line 139
    .line 140
    move-result-wide v4

    .line 141
    mul-long/2addr v2, v4

    .line 142
    sget-wide v4, Lkud;->f:J

    .line 143
    .line 144
    cmp-long v0, v2, v4

    .line 145
    .line 146
    if-lez v0, :cond_3

    .line 147
    .line 148
    sget-object v0, Lksp;->b:Lwze;

    .line 149
    .line 150
    iget-object v2, v1, Lksp;->e:Ljava/lang/String;

    .line 151
    .line 152
    invoke-virtual {v0, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    check-cast v0, Lomh;

    .line 157
    .line 158
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    check-cast v0, Ljava/lang/String;

    .line 163
    .line 164
    sget-object v3, Lksp;->a:Lxhg;

    .line 165
    .line 166
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 167
    .line 168
    .line 169
    move-result-object v3

    .line 170
    check-cast v3, Lxhd;

    .line 171
    .line 172
    const/16 v4, 0xd9

    .line 173
    .line 174
    const-string v5, "SpeechPackManager.java"

    .line 175
    .line 176
    const-string v6, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager"

    .line 177
    .line 178
    const-string v7, "isPackAvailableToDownload"

    .line 179
    .line 180
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v3

    .line 184
    check-cast v3, Lxhd;

    .line 185
    .line 186
    const-string v4, "isPackAvailableToDownload() : LanguageTag = %s : ManifestUrl = %s"

    .line 187
    .line 188
    invoke-interface {v3, v4, p1, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    iget-object v3, v1, Lksp;->c:Lfza;

    .line 192
    .line 193
    invoke-static {v0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 194
    .line 195
    .line 196
    move-result v4

    .line 197
    const v5, 0x7fffffff

    .line 198
    .line 199
    .line 200
    and-int/2addr v4, v5

    .line 201
    invoke-interface {v3, v2, v4}, Lfza;->h(Ljava/lang/String;I)Lycb;

    .line 202
    .line 203
    .line 204
    move-result-object v2

    .line 205
    new-instance v3, Livy;

    .line 206
    .line 207
    const/16 v4, 0x12

    .line 208
    .line 209
    const/4 v5, 0x0

    .line 210
    invoke-direct {v3, v0, p1, v4, v5}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 211
    .line 212
    .line 213
    iget-object v0, v1, Lksp;->d:Ljava/util/concurrent/Executor;

    .line 214
    .line 215
    sget v1, Lyab;->c:I

    .line 216
    .line 217
    new-instance v1, Lxzz;

    .line 218
    .line 219
    invoke-direct {v1, v2, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 220
    .line 221
    .line 222
    invoke-static {v0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    invoke-interface {v2, v1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 227
    .line 228
    .line 229
    new-instance v0, Liwe;

    .line 230
    .line 231
    const/16 v2, 0x8

    .line 232
    .line 233
    invoke-direct {v0, p0, p1, v2}, Liwe;-><init>(Lkud;Lskw;I)V

    .line 234
    .line 235
    .line 236
    iget-object p0, p0, Lkud;->h:Ljava/util/concurrent/Executor;

    .line 237
    .line 238
    new-instance p1, Lybp;

    .line 239
    .line 240
    invoke-direct {p1, v1, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 241
    .line 242
    .line 243
    invoke-interface {v1, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 244
    .line 245
    .line 246
    goto :goto_1

    .line 247
    :cond_3
    invoke-virtual {p0, p1}, Lkud;->g(Lskw;)Z

    .line 248
    .line 249
    .line 250
    :goto_1
    return-void
.end method

.method public final f(Lomh;)V
    .locals 7

    .line 1
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object p1, Lxej;->a:Lxej;

    .line 14
    .line 15
    iput-object p1, p0, Lkud;->e:Lxaf;

    .line 16
    .line 17
    goto :goto_2

    .line 18
    :cond_0
    new-instance v0, Ljava/util/HashSet;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 21
    .line 22
    .line 23
    sget-object v1, Lkud;->g:Lwsg;

    .line 24
    .line 25
    invoke-virtual {v1, p1}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v1, :cond_3

    .line 38
    .line 39
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Ljava/lang/String;

    .line 44
    .line 45
    invoke-static {v1}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    if-nez v2, :cond_1

    .line 50
    .line 51
    new-instance v2, Lsku;

    .line 52
    .line 53
    invoke-direct {v2}, Lsku;-><init>()V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v2, v1}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    :cond_1
    if-nez v2, :cond_2

    .line 61
    .line 62
    sget-object v2, Lkud;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    check-cast v2, Lxhd;

    .line 69
    .line 70
    const/16 v3, 0x70

    .line 71
    .line 72
    const-string v4, "FallbackOnDeviceRecognitionProvider.java"

    .line 73
    .line 74
    const-string v5, "com/google/android/apps/inputmethod/libs/voiceime/fallback/FallbackOnDeviceRecognitionProvider"

    .line 75
    .line 76
    const-string v6, "updateOnDeviceVoiceFlag"

    .line 77
    .line 78
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    check-cast v2, Lxhd;

    .line 83
    .line 84
    const-string v3, "updateOnDeviceVoiceFlag() : Invalid tag \'%s\' in list \'%s\'"

    .line 85
    .line 86
    invoke-interface {v2, v3, v1, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_2
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    :goto_1
    goto :goto_0

    .line 94
    :cond_3
    invoke-static {v0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    iput-object p1, p0, Lkud;->e:Lxaf;

    .line 99
    .line 100
    :goto_2
    return-void
.end method

.method final g(Lskw;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkud;->e:Lxaf;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
