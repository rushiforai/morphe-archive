.class public final Loex;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Loey;


# direct methods
.method public constructor <init>(Loey;)V
    .locals 0

    .line 1
    iput-object p1, p0, Loex;->a:Loey;

    .line 2
    .line 3
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final d(Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    sget-object p0, Lohu;->instance:Lohu;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lohu;->g(Landroid/view/inputmethod/EditorInfo;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 6

    .line 1
    sget-object p1, Loid;->b:Lomh;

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
    if-eqz p1, :cond_0

    .line 14
    .line 15
    sget-object p1, Lohp;->a:Lohp;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object p1, Lohm;->a:Lohm;

    .line 19
    .line 20
    :goto_0
    move-object v0, p1

    .line 21
    iget-object p0, p0, Loex;->a:Loey;

    .line 22
    .line 23
    sget-object p1, Lohu;->instance:Lohu;

    .line 24
    .line 25
    iget-boolean p2, p1, Lohu;->m:Z

    .line 26
    .line 27
    iget-object v1, p0, Loey;->a:Landroid/content/Context;

    .line 28
    .line 29
    if-nez p2, :cond_2

    .line 30
    .line 31
    iget-object p0, p0, Loey;->b:Lqhw;

    .line 32
    .line 33
    const-string p2, "EmojiCompatManager.initForIme"

    .line 34
    .line 35
    invoke-static {p2}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    iput-object p0, p1, Lohu;->f:Lqhw;

    .line 43
    .line 44
    iput-object v0, p1, Lohu;->j:Lohr;

    .line 45
    .line 46
    :try_start_0
    invoke-static {}, Lohu;->k()Z

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    iget-boolean p0, p1, Lohu;->m:Z

    .line 51
    .line 52
    if-nez p0, :cond_1

    .line 53
    .line 54
    const-string p0, "EmojiCompatManager.init"

    .line 55
    .line 56
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 61
    .line 62
    .line 63
    const/4 p0, 0x2

    .line 64
    :try_start_1
    new-array p0, p0, [Lomh;

    .line 65
    .line 66
    sget-object p2, Lohu;->d:Lomh;

    .line 67
    .line 68
    const/4 p3, 0x0

    .line 69
    aput-object p2, p0, p3

    .line 70
    .line 71
    sget-object p2, Lohu;->c:Lomh;

    .line 72
    .line 73
    const/4 p3, 0x1

    .line 74
    aput-object p2, p0, p3

    .line 75
    .line 76
    sget-object p2, Lomk;->a:Lomh;

    .line 77
    .line 78
    sget-object p2, Lomq;->a:Lomq;

    .line 79
    .line 80
    invoke-virtual {p2, p1, p0}, Lomq;->o(Lomj;[Lomh;)V

    .line 81
    .line 82
    .line 83
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 84
    .line 85
    .line 86
    move-result-wide v4

    .line 87
    iput-wide v4, p1, Lohu;->h:J

    .line 88
    .line 89
    sget-object v2, Lohu;->e:Lbma;

    .line 90
    .line 91
    sget-object v4, Lohu;->b:Lj$/time/Duration;

    .line 92
    .line 93
    iget-object v5, p1, Lohu;->n:Lsqe;

    .line 94
    .line 95
    invoke-interface/range {v0 .. v5}, Lohr;->f(Landroid/content/Context;Lbma;ZLj$/time/Duration;Lsqe;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {p1}, Lohu;->f()V

    .line 99
    .line 100
    .line 101
    invoke-virtual {p1}, Lohu;->h()V

    .line 102
    .line 103
    .line 104
    iput-boolean p3, p1, Lohu;->m:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 105
    .line 106
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :catchall_0
    move-exception v0

    .line 111
    move-object p0, v0

    .line 112
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 113
    .line 114
    .line 115
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 116
    :cond_1
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 117
    .line 118
    .line 119
    :cond_2
    return-void

    .line 120
    :catchall_1
    move-exception v0

    .line 121
    move-object p0, v0

    .line 122
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 123
    .line 124
    .line 125
    throw p0
.end method
