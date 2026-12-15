.class final Lsyb;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field final synthetic a:Lsyc;


# direct methods
.method public constructor <init>(Lsyc;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lsyb;->a:Lsyc;

    .line 2
    .line 3
    const/4 p1, 0x2

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lsyb;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lsyb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lsyb;->a:Lsyc;

    .line 5
    .line 6
    iget-object p1, p0, Lsyc;->d:Landroid/content/Context;

    .line 7
    .line 8
    invoke-static {p1}, Lpjw;->d(Landroid/content/Context;)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    sget-object p0, Lsyc;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    const/16 p1, 0x5c

    .line 21
    .line 22
    const-string v0, "KeyboardStartDictationHandler.kt"

    .line 23
    .line 24
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardStartDictationHandler"

    .line 25
    .line 26
    const-string v2, "startDictationImpl$<anonymous>"

    .line 27
    .line 28
    invoke-interface {p0, v1, v2, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string p1, "Failed to launch Voice IME. [SD]"

    .line 35
    .line 36
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_0
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-static {}, Laakf;->l()Lpho;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-static {v1}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    const-string v2, "fromLocale(...)"

    .line 57
    .line 58
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    if-eqz v0, :cond_1

    .line 62
    .line 63
    invoke-interface {v0}, Lpho;->j()Lxaf;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    if-nez v0, :cond_2

    .line 68
    .line 69
    :cond_1
    sget-object v0, Lacuq;->a:Lacuq;

    .line 70
    .line 71
    :cond_2
    iget-object p0, p0, Lsyc;->c:Lqhw;

    .line 72
    .line 73
    sget-object v2, Lsmt;->b:Lsmt;

    .line 74
    .line 75
    const/4 v3, 0x0

    .line 76
    const/4 v4, 0x1

    .line 77
    if-eqz p1, :cond_3

    .line 78
    .line 79
    invoke-virtual {p1}, Lpfx;->n()Z

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    if-nez p1, :cond_3

    .line 84
    .line 85
    move p1, v3

    .line 86
    goto :goto_0

    .line 87
    :cond_3
    move p1, v4

    .line 88
    :goto_0
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    const/4 v5, 0x6

    .line 93
    new-array v5, v5, [Ljava/lang/Object;

    .line 94
    .line 95
    const/4 v6, 0x4

    .line 96
    aput-object p1, v5, v6

    .line 97
    .line 98
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    aput-object v1, v5, v3

    .line 103
    .line 104
    aput-object v0, v5, v4

    .line 105
    .line 106
    sget-object v0, Lxwq;->m:Lxwq;

    .line 107
    .line 108
    const/4 v1, 0x2

    .line 109
    aput-object v0, v5, v1

    .line 110
    .line 111
    sget-object v0, Lxwr;->a:Lxwr;

    .line 112
    .line 113
    const/4 v1, 0x3

    .line 114
    aput-object v0, v5, v1

    .line 115
    .line 116
    const/4 v0, 0x5

    .line 117
    aput-object p1, v5, v0

    .line 118
    .line 119
    invoke-interface {p0, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    :goto_1
    sget-object p0, Lactx;->a:Lactx;

    .line 123
    .line 124
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 0

    .line 1
    new-instance p1, Lsyb;

    .line 2
    .line 3
    iget-object p0, p0, Lsyb;->a:Lsyc;

    .line 4
    .line 5
    invoke-direct {p1, p0, p2}, Lsyb;-><init>(Lsyc;Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-object p1
.end method
