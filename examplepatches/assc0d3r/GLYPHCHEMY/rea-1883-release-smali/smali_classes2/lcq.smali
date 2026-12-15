.class public final Llcq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;Lkkp;I)V
    .locals 0

    .line 1
    iput p3, p0, Llcq;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Llcq;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Llxg;I)V
    .locals 0

    .line 12
    iput p2, p0, Llcq;->$cid:I

    iput-object p1, p0, Llcq;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lpfp;I)V
    .locals 0

    .line 13
    iput p2, p0, Llcq;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Llcq;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget v0, p0, Llcq;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    sget-object p0, Lpfp;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/16 v4, 0x33e

    .line 15
    .line 16
    const-string v5, "InputConnectionAction.java"

    .line 17
    .line 18
    const-string v1, "Failed to perform commitText"

    .line 19
    .line 20
    const-string v2, "com/google/android/libraries/inputmethod/inputconnection/InputConnectionAction$1"

    .line 21
    .line 22
    const-string v3, "onFailure"

    .line 23
    .line 24
    move-object v6, p1

    .line 25
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move-object v5, p1

    .line 30
    iget-object p0, p0, Llcq;->a:Ljava/lang/Object;

    .line 31
    .line 32
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->g:Lacnx;

    .line 33
    .line 34
    invoke-static {p0, p1}, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->e(Lkkp;Lacnx;)V

    .line 35
    .line 36
    .line 37
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const/16 v3, 0x98

    .line 44
    .line 45
    const-string v4, "SystemTranslateProvider.java"

    .line 46
    .line 47
    const-string v1, "com/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider$1"

    .line 48
    .line 49
    const-string v2, "onFailure"

    .line 50
    .line 51
    invoke-static/range {v0 .. v5}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    move-object v5, p1

    .line 56
    iget-object p0, p0, Llcq;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Llxg;

    .line 59
    .line 60
    invoke-virtual {p0, v5}, Llxg;->b(Ljava/lang/Throwable;)V

    .line 61
    .line 62
    .line 63
    :goto_0
    return-void
.end method

.method public final b(Ljava/lang/Object;)V
    .locals 5

    .line 1
    iget v0, p0, Llcq;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    if-eq v0, p1, :cond_3

    .line 7
    .line 8
    iget-object p0, p0, Llcq;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lpfp;

    .line 11
    .line 12
    iget-object p0, p0, Lpfp;->r:Lsqe;

    .line 13
    .line 14
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Lpki;

    .line 17
    .line 18
    iget-object p0, p0, Lpki;->m:Lpiq;

    .line 19
    .line 20
    iget-object v0, p0, Lpiq;->aa:Lrig;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    sget-object p0, Lpiq;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const/16 p1, 0xae4

    .line 34
    .line 35
    const-string v0, "InputMethodEntryManager.java"

    .line 36
    .line 37
    const-string v2, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 38
    .line 39
    const-string v3, "notifyUserAction"

    .line 40
    .line 41
    invoke-interface {p0, v2, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lxhd;

    .line 46
    .line 47
    const-string p1, "The dynamic rotation list shouldn\'t be null."

    .line 48
    .line 49
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    invoke-static {}, Laakf;->l()Lpho;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    if-eqz v0, :cond_1

    .line 58
    .line 59
    iget-object p0, p0, Lpiq;->aa:Lrig;

    .line 60
    .line 61
    invoke-virtual {p0, v0}, Lrig;->d(Lpho;)I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-lez v0, :cond_1

    .line 66
    .line 67
    iget-object p0, p0, Lrig;->b:Ljava/lang/Object;

    .line 68
    .line 69
    move-object v2, p0

    .line 70
    check-cast v2, [I

    .line 71
    .line 72
    aget v3, v2, v0

    .line 73
    .line 74
    invoke-static {p0, v1, p0, p1, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 75
    .line 76
    .line 77
    aput v3, v2, v1

    .line 78
    .line 79
    :cond_1
    :goto_0
    invoke-static {}, Lqht;->b()Lqhw;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    sget-object p1, Lpfq;->d:Lpfq;

    .line 84
    .line 85
    new-array v0, v1, [Ljava/lang/Object;

    .line 86
    .line 87
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_2
    const-class v0, Llcs;

    .line 92
    .line 93
    new-instance v1, Landroid/os/Bundle;

    .line 94
    .line 95
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    invoke-direct {v1, v0}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 100
    .line 101
    .line 102
    iget-object p0, p0, Llcq;->a:Ljava/lang/Object;

    .line 103
    .line 104
    move-object v0, p0

    .line 105
    check-cast v0, Llxg;

    .line 106
    .line 107
    iget-object v2, v0, Llxg;->b:Ljava/lang/Object;

    .line 108
    .line 109
    iget-object v3, v0, Llxg;->a:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v3, Llct;

    .line 112
    .line 113
    const-string v4, "result"

    .line 114
    .line 115
    invoke-interface {v2, v1, v4, p1, v3}, Llcs;->c(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V

    .line 116
    .line 117
    .line 118
    :try_start_0
    new-instance p1, Llcu;

    .line 119
    .line 120
    check-cast p0, Llxg;

    .line 121
    .line 122
    iget-object p0, p0, Llxg;->c:Ljava/lang/Object;

    .line 123
    .line 124
    invoke-direct {p1, p0}, Llcu;-><init>(Llch;)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {p1, v1}, Llcu;->makeBundleCall(Landroid/os/Bundle;)Landroid/os/Bundle;
    :try_end_0
    .catch Llcp; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 128
    .line 129
    .line 130
    goto :goto_1

    .line 131
    :catch_0
    move-exception p0

    .line 132
    new-instance p1, Llcp;

    .line 133
    .line 134
    const-string v1, "Error when writing result of future"

    .line 135
    .line 136
    invoke-direct {p1, v1, p0}, Llcp;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v0, p1}, Llxg;->b(Ljava/lang/Throwable;)V

    .line 140
    .line 141
    .line 142
    goto :goto_1

    .line 143
    :catch_1
    const-string p0, "FutureResult"

    .line 144
    .line 145
    const-string p1, "Connection was dropped before response"

    .line 146
    .line 147
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 148
    .line 149
    .line 150
    :cond_3
    :goto_1
    return-void
.end method
