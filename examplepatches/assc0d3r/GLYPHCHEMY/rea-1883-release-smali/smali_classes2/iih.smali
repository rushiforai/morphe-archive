.class public final Liih;
.super Lgbw;
.source "PG"


# instance fields
.field final synthetic b:Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liih;->b:Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;

    .line 5
    .line 6
    invoke-direct {p0}, Lgbw;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final a(Lzin;Lcom/google/android/keyboard/client/delight5/DynamicLm;)V
    .locals 5

    .line 1
    invoke-super {p0, p1, p2}, Lgbw;->a(Lzin;Lcom/google/android/keyboard/client/delight5/DynamicLm;)V

    .line 2
    .line 3
    .line 4
    iget-object p2, p0, Lgbw;->a:Lzho;

    .line 5
    .line 6
    if-nez p2, :cond_0

    .line 7
    .line 8
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;->d:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lxhd;

    .line 15
    .line 16
    const/16 p1, 0x124

    .line 17
    .line 18
    const-string p2, "PeriodicTaskWorker.java"

    .line 19
    .line 20
    const-string v0, "com/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker$TrackOperation"

    .line 21
    .line 22
    const-string v1, "performInternal"

    .line 23
    .line 24
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string p1, "Failed to get DynamicLmStats"

    .line 31
    .line 32
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-object p0, p0, Liih;->b:Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;

    .line 37
    .line 38
    sget-object v0, Lpyu;->b:Lpyu;

    .line 39
    .line 40
    iget v1, p1, Lzin;->e:I

    .line 41
    .line 42
    invoke-static {v1}, Lzim;->b(I)Lzim;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    if-nez v1, :cond_1

    .line 47
    .line 48
    sget-object v1, Lzim;->a:Lzim;

    .line 49
    .line 50
    :cond_1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/latin5/PeriodicTaskWorker;->u:Lqhw;

    .line 51
    .line 52
    invoke-virtual {v1}, Lzim;->name()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    const/4 v2, 0x6

    .line 57
    new-array v2, v2, [Ljava/lang/Object;

    .line 58
    .line 59
    const/4 v3, 0x0

    .line 60
    aput-object v1, v2, v3

    .line 61
    .line 62
    invoke-static {p1}, Lgcq;->a(Lzin;)J

    .line 63
    .line 64
    .line 65
    move-result-wide v3

    .line 66
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    const/4 v1, 0x1

    .line 71
    aput-object p1, v2, v1

    .line 72
    .line 73
    iget p1, p2, Lzho;->b:I

    .line 74
    .line 75
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    const/4 v1, 0x2

    .line 80
    aput-object p1, v2, v1

    .line 81
    .line 82
    iget p1, p2, Lzho;->c:I

    .line 83
    .line 84
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    const/4 v1, 0x3

    .line 89
    aput-object p1, v2, v1

    .line 90
    .line 91
    iget p1, p2, Lzho;->d:I

    .line 92
    .line 93
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    const/4 v1, 0x4

    .line 98
    aput-object p1, v2, v1

    .line 99
    .line 100
    iget-wide p1, p2, Lzho;->e:J

    .line 101
    .line 102
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    const/4 p2, 0x5

    .line 107
    aput-object p1, v2, p2

    .line 108
    .line 109
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    :goto_0
    return-void
.end method
