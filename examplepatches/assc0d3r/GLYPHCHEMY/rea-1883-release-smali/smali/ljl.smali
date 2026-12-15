.class public Lljl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lljq;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Ljava/lang/String;

.field public final d:Llqg;

.field public final e:Lljd;

.field public final f:Llkh;

.field public final g:Landroid/os/Looper;

.field public final h:I

.field public final i:Lljp;

.field protected final j:Llld;

.field public final k:Lrig;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/app/Activity;Lrig;Lljd;Lljk;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_7

    .line 5
    .line 6
    if-eqz p3, :cond_6

    .line 7
    .line 8
    if-eqz p5, :cond_5

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    if-eqz v0, :cond_4

    .line 15
    .line 16
    iput-object v0, p0, Lljl;->b:Landroid/content/Context;

    .line 17
    .line 18
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 19
    .line 20
    const/16 v2, 0x1e

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    if-lt v1, v2, :cond_0

    .line 24
    .line 25
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 26
    .line 27
    if-lt v1, v2, :cond_0

    .line 28
    .line 29
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    move-object v1, v3

    .line 35
    :goto_0
    iput-object v1, p0, Lljl;->c:Ljava/lang/String;

    .line 36
    .line 37
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 38
    .line 39
    const/16 v4, 0x1f

    .line 40
    .line 41
    if-lt v2, v4, :cond_1

    .line 42
    .line 43
    new-instance v3, Llqg;

    .line 44
    .line 45
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Landroid/content/AttributionSource;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-direct {v3, p1}, Llqg;-><init>(Landroid/content/AttributionSource;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    iput-object v3, p0, Lljl;->d:Llqg;

    .line 53
    .line 54
    iput-object p3, p0, Lljl;->k:Lrig;

    .line 55
    .line 56
    iput-object p4, p0, Lljl;->e:Lljd;

    .line 57
    .line 58
    iget-object p1, p5, Lljk;->b:Landroid/os/Looper;

    .line 59
    .line 60
    iput-object p1, p0, Lljl;->g:Landroid/os/Looper;

    .line 61
    .line 62
    new-instance p1, Llkh;

    .line 63
    .line 64
    invoke-direct {p1, p3, p4, v1}, Llkh;-><init>(Lrig;Lljd;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iput-object p1, p0, Lljl;->f:Llkh;

    .line 68
    .line 69
    new-instance p3, Llle;

    .line 70
    .line 71
    invoke-direct {p3, p0}, Llle;-><init>(Lljl;)V

    .line 72
    .line 73
    .line 74
    iput-object p3, p0, Lljl;->i:Lljp;

    .line 75
    .line 76
    invoke-static {v0}, Llld;->c(Landroid/content/Context;)Llld;

    .line 77
    .line 78
    .line 79
    move-result-object p3

    .line 80
    iput-object p3, p0, Lljl;->j:Llld;

    .line 81
    .line 82
    iget-object p4, p3, Llld;->i:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 83
    .line 84
    invoke-virtual {p4}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 85
    .line 86
    .line 87
    move-result p4

    .line 88
    iput p4, p0, Lljl;->h:I

    .line 89
    .line 90
    if-eqz p2, :cond_3

    .line 91
    .line 92
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 93
    .line 94
    .line 95
    move-result-object p4

    .line 96
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 97
    .line 98
    .line 99
    move-result-object p5

    .line 100
    if-ne p4, p5, :cond_3

    .line 101
    .line 102
    invoke-static {p2}, Llkt;->l(Landroid/app/Activity;)Lllk;

    .line 103
    .line 104
    .line 105
    move-result-object p2

    .line 106
    const-string p4, "ConnectionlessLifecycleHelper"

    .line 107
    .line 108
    const-class p5, Llkt;

    .line 109
    .line 110
    invoke-interface {p2, p4, p5}, Lllk;->b(Ljava/lang/String;Ljava/lang/Class;)Lllj;

    .line 111
    .line 112
    .line 113
    move-result-object p4

    .line 114
    check-cast p4, Llkt;

    .line 115
    .line 116
    if-nez p4, :cond_2

    .line 117
    .line 118
    new-instance p4, Llkt;

    .line 119
    .line 120
    invoke-direct {p4, p2, p3}, Llkt;-><init>(Lllk;Llld;)V

    .line 121
    .line 122
    .line 123
    :cond_2
    iget-object p2, p4, Llkt;->e:Lazq;

    .line 124
    .line 125
    invoke-virtual {p2, p1}, Lazq;->add(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    invoke-virtual {p3, p4}, Llld;->f(Llkt;)V

    .line 129
    .line 130
    .line 131
    :cond_3
    iget-object p1, p3, Llld;->q:Landroid/os/Handler;

    .line 132
    .line 133
    const/4 p2, 0x7

    .line 134
    invoke-virtual {p1, p2, p0}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    invoke-virtual {p1, p0}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 139
    .line 140
    .line 141
    return-void

    .line 142
    :cond_4
    new-instance p0, Ljava/lang/NullPointerException;

    .line 143
    .line 144
    const-string p1, "The provided context did not have an application context."

    .line 145
    .line 146
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    throw p0

    .line 150
    :cond_5
    new-instance p0, Ljava/lang/NullPointerException;

    .line 151
    .line 152
    const-string p1, "Settings must not be null; use Settings.DEFAULT_SETTINGS instead."

    .line 153
    .line 154
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    throw p0

    .line 158
    :cond_6
    new-instance p0, Ljava/lang/NullPointerException;

    .line 159
    .line 160
    const-string p1, "Api must not be null."

    .line 161
    .line 162
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    throw p0

    .line 166
    :cond_7
    new-instance p0, Ljava/lang/NullPointerException;

    .line 167
    .line 168
    const-string p1, "Null context is not permitted."

    .line 169
    .line 170
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    throw p0
.end method


# virtual methods
.method public final f()Llkh;
    .locals 0

    .line 1
    iget-object p0, p0, Lljl;->f:Llkh;

    .line 2
    .line 3
    return-object p0
.end method

.method public final g(Ljava/lang/Object;Ljava/lang/String;)Lllp;
    .locals 0

    .line 1
    iget-object p0, p0, Lljl;->g:Landroid/os/Looper;

    .line 2
    .line 3
    invoke-static {p1, p0, p2}, Llqe;->aA(Ljava/lang/Object;Landroid/os/Looper;Ljava/lang/String;)Lllp;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final h()Llmm;
    .locals 6

    .line 1
    new-instance v0, Llmm;

    .line 2
    .line 3
    invoke-direct {v0}, Llmm;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lljl;->e:Lljd;

    .line 7
    .line 8
    instance-of v2, v1, Llja;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    move-object v4, v1

    .line 14
    check-cast v4, Llja;

    .line 15
    .line 16
    invoke-interface {v4}, Llja;->a()Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    if-eqz v4, :cond_0

    .line 21
    .line 22
    iget-object v4, v4, Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;->c:Ljava/lang/String;

    .line 23
    .line 24
    if-eqz v4, :cond_1

    .line 25
    .line 26
    new-instance v3, Landroid/accounts/Account;

    .line 27
    .line 28
    const-string v5, "com.google"

    .line 29
    .line 30
    invoke-direct {v3, v4, v5}, Landroid/accounts/Account;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    instance-of v4, v1, Lliz;

    .line 35
    .line 36
    if-eqz v4, :cond_1

    .line 37
    .line 38
    move-object v3, v1

    .line 39
    check-cast v3, Lliz;

    .line 40
    .line 41
    invoke-interface {v3}, Lliz;->a()Landroid/accounts/Account;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    :cond_1
    :goto_0
    iput-object v3, v0, Llmm;->a:Landroid/accounts/Account;

    .line 46
    .line 47
    if-eqz v2, :cond_3

    .line 48
    .line 49
    check-cast v1, Llja;

    .line 50
    .line 51
    invoke-interface {v1}, Llja;->a()Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    if-nez v1, :cond_2

    .line 56
    .line 57
    sget-object v1, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_2
    invoke-virtual {v1}, Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;->a()Ljava/util/Set;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    goto :goto_1

    .line 65
    :cond_3
    sget-object v1, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 66
    .line 67
    :goto_1
    iget-object v2, v0, Llmm;->b:Lazq;

    .line 68
    .line 69
    if-nez v2, :cond_4

    .line 70
    .line 71
    new-instance v2, Lazq;

    .line 72
    .line 73
    const/4 v3, 0x0

    .line 74
    invoke-direct {v2, v3}, Lazq;-><init>(I)V

    .line 75
    .line 76
    .line 77
    iput-object v2, v0, Llmm;->b:Lazq;

    .line 78
    .line 79
    :cond_4
    iget-object v2, v0, Llmm;->b:Lazq;

    .line 80
    .line 81
    invoke-virtual {v2, v1}, Lazq;->addAll(Ljava/util/Collection;)Z

    .line 82
    .line 83
    .line 84
    iget-object p0, p0, Lljl;->b:Landroid/content/Context;

    .line 85
    .line 86
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    iput-object v1, v0, Llmm;->d:Ljava/lang/String;

    .line 95
    .line 96
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    iput-object p0, v0, Llmm;->c:Ljava/lang/String;

    .line 101
    .line 102
    return-object v0
.end method

.method public final i(ILlma;)Lmgt;
    .locals 3

    .line 1
    new-instance v0, Llhc;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1, v1}, Llhc;-><init>([B[B)V

    .line 5
    .line 6
    .line 7
    iget v1, p2, Llma;->d:I

    .line 8
    .line 9
    iget-object v2, p0, Lljl;->j:Llld;

    .line 10
    .line 11
    invoke-virtual {v2, v0, v1, p0}, Llld;->j(Llhc;ILljl;)V

    .line 12
    .line 13
    .line 14
    new-instance v1, Llke;

    .line 15
    .line 16
    invoke-direct {v1, p1, p2, v0}, Llke;-><init>(ILlma;Llhc;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, v2, Llld;->q:Landroid/os/Handler;

    .line 20
    .line 21
    new-instance p2, Lvfk;

    .line 22
    .line 23
    iget-object v2, v2, Llld;->j:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 24
    .line 25
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    invoke-direct {p2, v1, v2, p0}, Lvfk;-><init>(Llkg;ILljl;)V

    .line 30
    .line 31
    .line 32
    const/4 p0, 0x4

    .line 33
    invoke-virtual {p1, p0, p2}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-virtual {p1, p0}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 38
    .line 39
    .line 40
    iget-object p0, v0, Llhc;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lmgt;

    .line 43
    .line 44
    return-object p0
.end method

.method public final j(ILlkl;)V
    .locals 2

    .line 1
    iget-boolean v0, p2, Lcom/google/android/gms/common/api/internal/BasePendingResult;->d:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-object v0, Lcom/google/android/gms/common/api/internal/BasePendingResult;->b:Ljava/lang/ThreadLocal;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    :cond_0
    iput-boolean v1, p2, Lcom/google/android/gms/common/api/internal/BasePendingResult;->d:Z

    .line 22
    .line 23
    iget-object v0, p0, Lljl;->j:Llld;

    .line 24
    .line 25
    new-instance v1, Llkb;

    .line 26
    .line 27
    invoke-direct {v1, p1, p2}, Llkb;-><init>(ILlkl;)V

    .line 28
    .line 29
    .line 30
    iget-object p1, v0, Llld;->j:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 31
    .line 32
    new-instance p2, Lvfk;

    .line 33
    .line 34
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    invoke-direct {p2, v1, p1, p0}, Lvfk;-><init>(Llkg;ILljl;)V

    .line 39
    .line 40
    .line 41
    iget-object p0, v0, Llld;->q:Landroid/os/Handler;

    .line 42
    .line 43
    const/4 p1, 0x4

    .line 44
    invoke-virtual {p0, p1, p2}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-virtual {p0, p1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 49
    .line 50
    .line 51
    return-void
.end method

.method public final k(Llln;I)V
    .locals 2

    .line 1
    new-instance v0, Llhc;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1, v1}, Llhc;-><init>([B[B)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lljl;->j:Llld;

    .line 8
    .line 9
    invoke-virtual {v1, v0, p2, p0}, Llld;->j(Llhc;ILljl;)V

    .line 10
    .line 11
    .line 12
    new-instance p2, Llkf;

    .line 13
    .line 14
    invoke-direct {p2, p1, v0}, Llkf;-><init>(Llln;Llhc;)V

    .line 15
    .line 16
    .line 17
    iget-object p1, v1, Llld;->q:Landroid/os/Handler;

    .line 18
    .line 19
    new-instance v0, Lvfk;

    .line 20
    .line 21
    iget-object v1, v1, Llld;->j:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 22
    .line 23
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    invoke-direct {v0, p2, v1, p0}, Lvfk;-><init>(Llkg;ILljl;)V

    .line 28
    .line 29
    .line 30
    const/16 p0, 0xd

    .line 31
    .line 32
    invoke-virtual {p1, p0, v0}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-virtual {p1, p0}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final l(Lluk;)Lmgt;
    .locals 7

    .line 1
    iget-object v0, p1, Lluk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lllt;

    .line 4
    .line 5
    invoke-virtual {v0}, Lllt;->a()Llln;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p1, Lluk;->c:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v2, p0, Lljl;->j:Llld;

    .line 14
    .line 15
    iget-object p1, p1, Lluk;->b:Ljava/lang/Object;

    .line 16
    .line 17
    new-instance v3, Llhc;

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    invoke-direct {v3, v4, v4}, Llhc;-><init>([B[B)V

    .line 21
    .line 22
    .line 23
    iget v5, v0, Lllt;->d:I

    .line 24
    .line 25
    invoke-virtual {v2, v3, v5, p0}, Llld;->j(Llhc;ILljl;)V

    .line 26
    .line 27
    .line 28
    new-instance v5, Llkc;

    .line 29
    .line 30
    new-instance v6, Lluk;

    .line 31
    .line 32
    check-cast v1, Ladxy;

    .line 33
    .line 34
    invoke-direct {v6, v0, v1, p1, v4}, Lluk;-><init>(Lllt;Ladxy;Ljava/lang/Runnable;[B)V

    .line 35
    .line 36
    .line 37
    invoke-direct {v5, v6, v3}, Llkc;-><init>(Lluk;Llhc;)V

    .line 38
    .line 39
    .line 40
    iget-object p1, v2, Llld;->q:Landroid/os/Handler;

    .line 41
    .line 42
    new-instance v0, Lvfk;

    .line 43
    .line 44
    iget-object v1, v2, Llld;->j:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 45
    .line 46
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    invoke-direct {v0, v5, v1, p0}, Lvfk;-><init>(Llkg;ILljl;)V

    .line 51
    .line 52
    .line 53
    const/16 p0, 0x8

    .line 54
    .line 55
    invoke-virtual {p1, p0, v0}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-virtual {p1, p0}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 60
    .line 61
    .line 62
    iget-object p0, v3, Llhc;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lmgt;

    .line 65
    .line 66
    return-object p0

    .line 67
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 68
    .line 69
    const-string p1, "Listener has already been released."

    .line 70
    .line 71
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw p0
.end method
