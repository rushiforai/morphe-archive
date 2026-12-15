.class final Lfmy;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:Ljava/lang/Runnable;

.field final synthetic b:Lfna;

.field final synthetic c:Loki;


# direct methods
.method public constructor <init>(Lfna;Loki;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfmy;->c:Loki;

    .line 2
    .line 3
    iput-object p3, p0, Lfmy;->a:Ljava/lang/Runnable;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lfmy;->b:Lfna;

    .line 9
    .line 10
    invoke-direct {p0}, Lmtp;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Lmsa;Lmsa;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lfmy;->c:Loki;

    .line 2
    .line 3
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lndi;->c()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_6

    .line 11
    .line 12
    sget-object v0, Lmsb;->n:Lomh;

    .line 13
    .line 14
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-nez v0, :cond_6

    .line 25
    .line 26
    invoke-static {p1}, Lmtq;->z(Lmsa;)Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    sget-object v0, Lmsa;->d:Lmsa;

    .line 33
    .line 34
    if-eq p2, v0, :cond_1

    .line 35
    .line 36
    :cond_0
    sget-object v0, Lmsa;->d:Lmsa;

    .line 37
    .line 38
    if-ne p1, v0, :cond_6

    .line 39
    .line 40
    invoke-static {p2}, Lmtq;->z(Lmsa;)Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_6

    .line 45
    .line 46
    :cond_1
    invoke-static {p1}, Lmtq;->z(Lmsa;)Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    iget-object v0, p0, Lfmy;->b:Lfna;

    .line 51
    .line 52
    if-eqz p1, :cond_2

    .line 53
    .line 54
    iget-object p1, v0, Lfna;->l:Lflz;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_2
    iget-object p1, v0, Lfna;->m:Lflz;

    .line 58
    .line 59
    :goto_0
    const/4 v0, 0x0

    .line 60
    if-eqz p1, :cond_3

    .line 61
    .line 62
    invoke-interface {p1, v0}, Lflz;->k(Z)V

    .line 63
    .line 64
    .line 65
    :cond_3
    iget-object p0, p0, Lfmy;->b:Lfna;

    .line 66
    .line 67
    sget-object p1, Lmsa;->d:Lmsa;

    .line 68
    .line 69
    if-ne p2, p1, :cond_4

    .line 70
    .line 71
    sget-object p1, Lqgi;->d:Lqgi;

    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_4
    sget-object p1, Lqgi;->a:Lqgi;

    .line 75
    .line 76
    :goto_1
    iput-object p1, p0, Lfna;->j:Lqgi;

    .line 77
    .line 78
    invoke-virtual {p0}, Lfna;->a()Lflz;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    iget-object p0, p0, Lfna;->e:Lfmg;

    .line 83
    .line 84
    sget-object p2, Lfmg;->a:Lfmg;

    .line 85
    .line 86
    if-eq p0, p2, :cond_5

    .line 87
    .line 88
    invoke-interface {p1, p0}, Lflz;->l(Lfmg;)V

    .line 89
    .line 90
    .line 91
    goto :goto_2

    .line 92
    :cond_5
    invoke-interface {p1}, Lflz;->d()V

    .line 93
    .line 94
    .line 95
    invoke-interface {p1, v0}, Lflz;->k(Z)V

    .line 96
    .line 97
    .line 98
    goto :goto_2

    .line 99
    :cond_6
    iget-object p2, p0, Lfmy;->b:Lfna;

    .line 100
    .line 101
    iget-object p2, p2, Lfna;->e:Lfmg;

    .line 102
    .line 103
    sget-object v0, Lfmg;->a:Lfmg;

    .line 104
    .line 105
    if-eq p2, v0, :cond_8

    .line 106
    .line 107
    if-eqz p1, :cond_7

    .line 108
    .line 109
    sget-object p2, Lmsa;->d:Lmsa;

    .line 110
    .line 111
    if-ne p1, p2, :cond_8

    .line 112
    .line 113
    :cond_7
    iget-object p0, p0, Lfmy;->a:Ljava/lang/Runnable;

    .line 114
    .line 115
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 116
    .line 117
    .line 118
    :cond_8
    :goto_2
    return-void
.end method
