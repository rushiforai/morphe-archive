.class final Lngm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lngn;


# direct methods
.method public constructor <init>(Lngn;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lngm;->a:Lngn;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Lngn;->b:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x1e7

    .line 8
    .line 9
    const-string v5, "AutofillAccessPointProviderModule.java"

    .line 10
    .line 11
    const-string v1, "Failed to fetch Autofill IME registered status."

    .line 12
    .line 13
    const-string v2, "com/google/android/libraries/inputmethod/autofill/AutofillAccessPointProviderModule$5"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 7

    .line 1
    check-cast p1, Ljava/lang/Boolean;

    .line 2
    .line 3
    iget-object p0, p0, Lngm;->a:Lngn;

    .line 4
    .line 5
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_3

    .line 10
    .line 11
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iput-boolean v0, p0, Lngn;->j:Z

    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    const/4 v0, 0x0

    .line 22
    const/4 v1, 0x1

    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    iget-object p1, p0, Lngn;->g:Lmvx;

    .line 26
    .line 27
    if-nez p1, :cond_0

    .line 28
    .line 29
    iget-object p1, p0, Lngn;->d:Landroid/content/Context;

    .line 30
    .line 31
    new-instance v2, Lmvx;

    .line 32
    .line 33
    const v3, 0x7f140499

    .line 34
    .line 35
    .line 36
    invoke-virtual {p1, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-virtual {v4, v3}, Lmuy;->l(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    const v5, 0x7f080235

    .line 48
    .line 49
    .line 50
    invoke-virtual {v4, v5}, Lmuy;->i(I)V

    .line 51
    .line 52
    .line 53
    const v5, 0x7f1405f2

    .line 54
    .line 55
    .line 56
    invoke-virtual {v4, v5}, Lmuy;->j(I)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v4, v5}, Lmuy;->h(I)V

    .line 60
    .line 61
    .line 62
    new-instance v5, Lngc;

    .line 63
    .line 64
    invoke-direct {v5, p0}, Lngc;-><init>(Lngn;)V

    .line 65
    .line 66
    .line 67
    iput-object v5, v4, Lmuy;->i:Lmvc;

    .line 68
    .line 69
    new-instance v5, Lngd;

    .line 70
    .line 71
    invoke-direct {v5, p0}, Lngd;-><init>(Lngn;)V

    .line 72
    .line 73
    .line 74
    iput-object v5, v4, Lmuy;->j:Lmuz;

    .line 75
    .line 76
    new-instance v5, Lnfy;

    .line 77
    .line 78
    invoke-direct {v5, p0, p1}, Lnfy;-><init>(Lngn;Landroid/content/Context;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v4, v5}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v4}, Lmuy;->a()Lmvd;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    new-instance v4, Lmvh;

    .line 89
    .line 90
    const/4 v5, 0x0

    .line 91
    filled-new-array {v5}, [I

    .line 92
    .line 93
    .line 94
    move-result-object v5

    .line 95
    new-instance v6, Llhc;

    .line 96
    .line 97
    invoke-direct {v6, v0}, Llhc;-><init>([B)V

    .line 98
    .line 99
    .line 100
    const/4 v0, 0x2

    .line 101
    invoke-virtual {v6, v0, p1}, Llhc;->i(ILmvd;)V

    .line 102
    .line 103
    .line 104
    invoke-direct {v4, v5, v3, v6}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 105
    .line 106
    .line 107
    invoke-direct {v2, v4, p0, v1}, Lmvx;-><init>(Lmvh;Lmvw;Z)V

    .line 108
    .line 109
    .line 110
    iput-object v2, p0, Lngn;->g:Lmvx;

    .line 111
    .line 112
    :cond_0
    iget-object p0, p0, Lngn;->g:Lmvx;

    .line 113
    .line 114
    invoke-virtual {p0}, Lmvx;->d()V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_1
    iget-object p1, p0, Lngn;->g:Lmvx;

    .line 119
    .line 120
    if-eqz p1, :cond_2

    .line 121
    .line 122
    invoke-virtual {p1}, Lmvx;->a()V

    .line 123
    .line 124
    .line 125
    iput-object v0, p0, Lngn;->g:Lmvx;

    .line 126
    .line 127
    :cond_2
    invoke-virtual {p0}, Lngn;->e()V

    .line 128
    .line 129
    .line 130
    const-string p1, "AUTOFILL_ACCESS_POINT_TOOLTIP"

    .line 131
    .line 132
    invoke-static {p1, v1, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 133
    .line 134
    .line 135
    sget-object p1, Lngr;->a:Lngr;

    .line 136
    .line 137
    invoke-virtual {p0, p1}, Lngn;->t(Lngr;)V

    .line 138
    .line 139
    .line 140
    const-string p1, "autofill_banner_fallback_toast"

    .line 141
    .line 142
    invoke-static {p1, v1, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 143
    .line 144
    .line 145
    iget-object p0, p0, Lngn;->d:Landroid/content/Context;

    .line 146
    .line 147
    invoke-static {p0}, Lngp;->a(Landroid/content/Context;)V

    .line 148
    .line 149
    .line 150
    :cond_3
    :goto_0
    return-void
.end method
