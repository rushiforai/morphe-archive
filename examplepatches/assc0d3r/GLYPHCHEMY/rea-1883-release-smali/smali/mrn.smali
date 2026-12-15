.class final Lmrn;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:Lmrr;


# direct methods
.method public constructor <init>(Lmrr;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmrn;->a:Lmrr;

    .line 5
    .line 6
    invoke-direct {p0}, Lmtp;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lmsa;Lmsa;)V
    .locals 4

    .line 1
    iget-object p0, p0, Lmrn;->a:Lmrr;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmrr;->w()V

    .line 4
    .line 5
    .line 6
    iput-object p2, p0, Lmrr;->g:Lmsa;

    .line 7
    .line 8
    iget-object p1, p0, Lmrr;->g:Lmsa;

    .line 9
    .line 10
    sget-object p2, Lmrr;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    check-cast p2, Lxhd;

    .line 17
    .line 18
    const/16 v0, 0x18a

    .line 19
    .line 20
    const-string v1, "AccessoryInputModeManager.java"

    .line 21
    .line 22
    const-string v2, "com/google/android/libraries/inputmethod/accessory/AccessoryInputModeManager"

    .line 23
    .line 24
    const-string v3, "onModeStarted"

    .line 25
    .line 26
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    check-cast p2, Lxhd;

    .line 31
    .line 32
    const-string v0, "Accessory input mode started: %s"

    .line 33
    .line 34
    invoke-interface {p2, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    const/4 p2, 0x1

    .line 38
    if-nez p1, :cond_0

    .line 39
    .line 40
    iget-boolean v0, p0, Lmrr;->l:Z

    .line 41
    .line 42
    if-eqz v0, :cond_1

    .line 43
    .line 44
    invoke-virtual {p0}, Lmrr;->v()V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    iget-boolean v0, p0, Lmrr;->l:Z

    .line 49
    .line 50
    if-nez v0, :cond_1

    .line 51
    .line 52
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-virtual {v0, p0}, Loki;->hn(Lnzf;)V

    .line 57
    .line 58
    .line 59
    iput-boolean p2, p0, Lmrr;->l:Z

    .line 60
    .line 61
    :cond_1
    :goto_0
    const/4 v0, 0x0

    .line 62
    if-nez p1, :cond_2

    .line 63
    .line 64
    iput-boolean p2, p0, Lmrr;->f:Z

    .line 65
    .line 66
    sget-object p1, Lmto;->b:Lmto;

    .line 67
    .line 68
    invoke-static {p1}, Lmtu;->a(Lmto;)V

    .line 69
    .line 70
    .line 71
    iget-object p1, p0, Lmrr;->c:Lnls;

    .line 72
    .line 73
    new-instance p2, Lgjt;

    .line 74
    .line 75
    const/16 v1, 0x14

    .line 76
    .line 77
    invoke-direct {p2, p0, v1}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p1, v0, p2}, Lnls;->h(Lmsa;Ljava/lang/Runnable;)V

    .line 81
    .line 82
    .line 83
    goto :goto_1

    .line 84
    :cond_2
    const/4 p2, 0x0

    .line 85
    iput-boolean p2, p0, Lmrr;->f:Z

    .line 86
    .line 87
    sget-object v1, Lmsa;->f:Lmsa;

    .line 88
    .line 89
    if-ne p1, v1, :cond_3

    .line 90
    .line 91
    sget-object v1, Lmto;->b:Lmto;

    .line 92
    .line 93
    invoke-static {v1}, Lmtu;->a(Lmto;)V

    .line 94
    .line 95
    .line 96
    sget-object v1, Lpvf;->a:Lpvf;

    .line 97
    .line 98
    invoke-virtual {p0, p2, v1, p1}, Lmrr;->x(ZLpvf;Lmsa;)V

    .line 99
    .line 100
    .line 101
    :cond_3
    iget-object p2, p0, Lmrr;->c:Lnls;

    .line 102
    .line 103
    invoke-virtual {p2, p1, v0}, Lnls;->h(Lmsa;Ljava/lang/Runnable;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {p0}, Lmrr;->y()V

    .line 107
    .line 108
    .line 109
    :goto_1
    return-void
.end method
