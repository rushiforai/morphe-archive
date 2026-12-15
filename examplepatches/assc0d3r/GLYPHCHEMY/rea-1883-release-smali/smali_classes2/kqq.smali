.class public final synthetic Lkqq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lkqt;

.field public final synthetic b:Z

.field public final synthetic c:Lkth;

.field public final synthetic d:Lktt;

.field public final synthetic e:Lktf;

.field public final synthetic f:Lksl;


# direct methods
.method public synthetic constructor <init>(Lkqt;ZLkth;Lktt;Lksl;Lktf;I)V
    .locals 0

    .line 1
    iput p7, p0, Lkqq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkqq;->a:Lkqt;

    .line 7
    .line 8
    iput-boolean p2, p0, Lkqq;->b:Z

    .line 9
    .line 10
    iput-object p3, p0, Lkqq;->c:Lkth;

    .line 11
    .line 12
    iput-object p4, p0, Lkqq;->d:Lktt;

    .line 13
    .line 14
    iput-object p5, p0, Lkqq;->f:Lksl;

    .line 15
    .line 16
    iput-object p6, p0, Lkqq;->e:Lktf;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 8

    .line 1
    iget v0, p0, Lkqq;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    sget-object v0, Lkrs;->a:Lkrs;

    .line 6
    .line 7
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 8
    .line 9
    .line 10
    move-result-wide v1

    .line 11
    iput-wide v1, v0, Lkrs;->i:J

    .line 12
    .line 13
    iget-wide v3, v0, Lkrs;->h:J

    .line 14
    .line 15
    const-wide/16 v5, 0x0

    .line 16
    .line 17
    cmp-long v3, v3, v5

    .line 18
    .line 19
    if-lez v3, :cond_0

    .line 20
    .line 21
    iget-boolean v3, v0, Lkrs;->g:Z

    .line 22
    .line 23
    if-nez v3, :cond_0

    .line 24
    .line 25
    iget-object v3, v0, Lkrs;->j:Lqhw;

    .line 26
    .line 27
    sget-object v4, Lkrh;->U:Lkrh;

    .line 28
    .line 29
    iget-wide v5, v0, Lkrs;->h:J

    .line 30
    .line 31
    sub-long/2addr v1, v5

    .line 32
    invoke-interface {v3, v4, v1, v2}, Lqhw;->p(Lqif;J)V

    .line 33
    .line 34
    .line 35
    :cond_0
    iget-object v6, p0, Lkqq;->e:Lktf;

    .line 36
    .line 37
    iget-object v5, p0, Lkqq;->f:Lksl;

    .line 38
    .line 39
    iget-object v4, p0, Lkqq;->d:Lktt;

    .line 40
    .line 41
    iget-object v3, p0, Lkqq;->c:Lkth;

    .line 42
    .line 43
    iget-boolean v2, p0, Lkqq;->b:Z

    .line 44
    .line 45
    iget-object v1, p0, Lkqq;->a:Lkqt;

    .line 46
    .line 47
    new-instance v0, Lkqq;

    .line 48
    .line 49
    const/4 v7, 0x0

    .line 50
    invoke-direct/range {v0 .. v7}, Lkqq;-><init>(Lkqt;ZLkth;Lktt;Lksl;Lktf;I)V

    .line 51
    .line 52
    .line 53
    iget-object p0, v1, Lkqt;->b:Ljava/util/concurrent/ExecutorService;

    .line 54
    .line 55
    invoke-interface {p0, v0}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    iget-boolean v0, p0, Lkqq;->b:Z

    .line 60
    .line 61
    iget-object v1, p0, Lkqq;->c:Lkth;

    .line 62
    .line 63
    iget-object v2, p0, Lkqq;->a:Lkqt;

    .line 64
    .line 65
    if-eqz v0, :cond_2

    .line 66
    .line 67
    invoke-interface {v1}, Lkth;->a()Lktg;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    sget-object v3, Lktg;->d:Lktg;

    .line 72
    .line 73
    if-ne v0, v3, :cond_2

    .line 74
    .line 75
    iget-object v0, v2, Lkqt;->g:Lkth;

    .line 76
    .line 77
    invoke-virtual {v1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-nez v0, :cond_2

    .line 82
    .line 83
    sget-object p0, Lkqt;->a:Lxhg;

    .line 84
    .line 85
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    check-cast p0, Lxhd;

    .line 90
    .line 91
    const/16 v0, 0x175

    .line 92
    .line 93
    const-string v1, "SpeechRecognitionFacilitator.java"

    .line 94
    .line 95
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/SpeechRecognitionFacilitator"

    .line 96
    .line 97
    const-string v3, "startRecognitionInternal"

    .line 98
    .line 99
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    check-cast p0, Lxhd;

    .line 104
    .line 105
    const-string v0, "Dropping start of a replaced NEW_S3 recognizer."

    .line 106
    .line 107
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_2
    iget-object v0, p0, Lkqq;->e:Lktf;

    .line 112
    .line 113
    iget-object v3, p0, Lkqq;->f:Lksl;

    .line 114
    .line 115
    iget-object p0, p0, Lkqq;->d:Lktt;

    .line 116
    .line 117
    invoke-interface {v1, p0, v3, v0}, Lkth;->o(Lktt;Lksl;Lktf;)V

    .line 118
    .line 119
    .line 120
    const/4 p0, 0x1

    .line 121
    iput-boolean p0, v2, Lkqt;->e:Z

    .line 122
    .line 123
    :goto_0
    return-void
.end method
