.class public final Lsxt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lszd;

.field private final c:Labso;

.field private final d:Labso;

.field private final e:Labso;

.field private final f:Lycf;

.field private final g:Z

.field private final h:Luci;

.field private final i:Llhc;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardEligibilityNotifier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsxt;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Llhc;Luci;Lszd;Labso;Labso;Labso;Lycf;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lsnk;->Q:Lomh;

    .line 5
    .line 6
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Ljava/lang/Boolean;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    iput-boolean v0, p0, Lsxt;->g:Z

    .line 17
    .line 18
    iput-object p2, p0, Lsxt;->h:Luci;

    .line 19
    .line 20
    iput-object p3, p0, Lsxt;->b:Lszd;

    .line 21
    .line 22
    iput-object p1, p0, Lsxt;->i:Llhc;

    .line 23
    .line 24
    iput-object p4, p0, Lsxt;->c:Labso;

    .line 25
    .line 26
    iput-object p5, p0, Lsxt;->d:Labso;

    .line 27
    .line 28
    iput-object p6, p0, Lsxt;->e:Labso;

    .line 29
    .line 30
    iput-object p7, p0, Lsxt;->f:Lycf;

    .line 31
    .line 32
    return-void
.end method


# virtual methods
.method final a(Lesx;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lsxt;->c:Labso;

    .line 2
    .line 3
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lsyv;

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Lsyv;->a(Lesx;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-boolean v1, p0, Lsxt;->g:Z

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Lsxt;->d:Labso;

    .line 18
    .line 19
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lszi;

    .line 24
    .line 25
    invoke-virtual {v1, p1}, Lszi;->a(Lesx;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    sget-object p1, Lkyv;->a:Lkyv;

    .line 31
    .line 32
    if-nez p1, :cond_1

    .line 33
    .line 34
    sget-object p1, Lybx;->a:Lycb;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    new-instance v1, Lybx;

    .line 38
    .line 39
    invoke-direct {v1, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    move-object p1, v1

    .line 43
    :goto_0
    const/4 v1, 0x2

    .line 44
    new-array v1, v1, [Lycb;

    .line 45
    .line 46
    const/4 v2, 0x0

    .line 47
    aput-object v0, v1, v2

    .line 48
    .line 49
    const/4 v2, 0x1

    .line 50
    aput-object p1, v1, v2

    .line 51
    .line 52
    new-instance v3, Laccp;

    .line 53
    .line 54
    invoke-static {v1}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    invoke-direct {v3, v2, v1}, Laccp;-><init>(ZLwyx;)V

    .line 59
    .line 60
    .line 61
    new-instance v1, Lgbc;

    .line 62
    .line 63
    const/16 v2, 0x8

    .line 64
    .line 65
    invoke-direct {v1, v0, p1, v2}, Lgbc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    iget-object p0, p0, Lsxt;->f:Lycf;

    .line 69
    .line 70
    invoke-virtual {v3, v1, p0}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    return-object p0
.end method

.method public final b()Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lsxt;->h:Luci;

    .line 2
    .line 3
    invoke-virtual {v0}, Luci;->n()Lszc;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v0, v0, Lszc;->c:Lesx;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lsxt;->a(Lesx;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Lsrt;

    .line 14
    .line 15
    const/4 v2, 0x3

    .line 16
    invoke-direct {v1, p0, v2}, Lsrt;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    sget v2, Lyab;->c:I

    .line 20
    .line 21
    iget-object p0, p0, Lsxt;->f:Lycf;

    .line 22
    .line 23
    new-instance v2, Lxzz;

    .line 24
    .line 25
    invoke-direct {v2, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 26
    .line 27
    .line 28
    invoke-static {p0, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-interface {v0, v2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 33
    .line 34
    .line 35
    return-object v2
.end method

.method public final c(Lkxj;)Lycb;
    .locals 6

    .line 1
    iget v0, p1, Lkxj;->c:I

    .line 2
    .line 3
    invoke-static {v0}, Lkxh;->b(I)Lkxh;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lkxh;->T:Lkxh;

    .line 10
    .line 11
    :cond_0
    sget-object v1, Lkxh;->b:Lkxh;

    .line 12
    .line 13
    if-ne v0, v1, :cond_1

    .line 14
    .line 15
    iget-object v0, p0, Lsxt;->e:Labso;

    .line 16
    .line 17
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lsoj;

    .line 22
    .line 23
    iget-object v1, v0, Lsoj;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 24
    .line 25
    const/4 v2, 0x0

    .line 26
    const/4 v3, 0x1

    .line 27
    invoke-virtual {v1, v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_1

    .line 32
    .line 33
    sget-object v1, Lsoj;->a:Lxhg;

    .line 34
    .line 35
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Lxhd;

    .line 40
    .line 41
    const/16 v2, 0x2d

    .line 42
    .line 43
    const-string v3, "ContactsAccessorImpl.java"

    .line 44
    .line 45
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/contactsaccessor/impl/ContactsAccessorImpl"

    .line 46
    .line 47
    const-string v5, "registerObservers"

    .line 48
    .line 49
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    check-cast v1, Lxhd;

    .line 54
    .line 55
    const-string v2, "Registering contacts and device user name observers [SD]"

    .line 56
    .line 57
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    iget-object v1, v0, Lsoj;->b:Lnqu;

    .line 61
    .line 62
    iget-object v2, v0, Lsoj;->c:Lsok;

    .line 63
    .line 64
    invoke-virtual {v1, v2}, Lnqt;->p(Lnqq;)V

    .line 65
    .line 66
    .line 67
    iget-object v1, v0, Lsoj;->d:Lnqx;

    .line 68
    .line 69
    iget-object v0, v0, Lsoj;->e:Lsom;

    .line 70
    .line 71
    invoke-virtual {v1, v0}, Lnqt;->p(Lnqq;)V

    .line 72
    .line 73
    .line 74
    :cond_1
    iget-object v0, p0, Lsxt;->i:Llhc;

    .line 75
    .line 76
    if-nez p1, :cond_2

    .line 77
    .line 78
    const-string v1, "eligibility"

    .line 79
    .line 80
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    :cond_2
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 84
    .line 85
    sget-object v1, Lkxk;->a:Lkxk;

    .line 86
    .line 87
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    invoke-static {v1}, Lktq;->h(Laawz;)Llhc;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    if-nez p1, :cond_3

    .line 96
    .line 97
    const-string v2, "value"

    .line 98
    .line 99
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    :cond_3
    iget-object v2, v1, Llhc;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast v2, Laawz;

    .line 105
    .line 106
    invoke-virtual {v2}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object v2, v2, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast v2, Lkxk;

    .line 112
    .line 113
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    iput-object p1, v2, Lkxk;->c:Ljava/lang/Object;

    .line 117
    .line 118
    const/4 v3, 0x6

    .line 119
    iput v3, v2, Lkxk;->b:I

    .line 120
    .line 121
    invoke-virtual {v1}, Llhc;->d()Lkxk;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    check-cast v0, Ltkh;

    .line 126
    .line 127
    invoke-virtual {v0, v1}, Ltkh;->b(Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    sget-object v0, Lsxt;->a:Lxhg;

    .line 131
    .line 132
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    check-cast v0, Lxhd;

    .line 137
    .line 138
    const/16 v1, 0x6b

    .line 139
    .line 140
    const-string v2, "KeyboardEligibilityNotifier.java"

    .line 141
    .line 142
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardEligibilityNotifier"

    .line 143
    .line 144
    const-string v4, "notifyEligibility"

    .line 145
    .line 146
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    check-cast v0, Lxhd;

    .line 151
    .line 152
    iget p1, p1, Lkxj;->c:I

    .line 153
    .line 154
    invoke-static {p1}, Lkxh;->b(I)Lkxh;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    if-nez p1, :cond_4

    .line 159
    .line 160
    sget-object p1, Lkxh;->T:Lkxh;

    .line 161
    .line 162
    :cond_4
    new-instance v1, Luuk;

    .line 163
    .line 164
    invoke-direct {v1, p1}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 165
    .line 166
    .line 167
    const-string p1, "Keyboard notified that eligibility=%s [SD]"

    .line 168
    .line 169
    invoke-interface {v0, p1, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 170
    .line 171
    .line 172
    iget-object p0, p0, Lsxt;->b:Lszd;

    .line 173
    .line 174
    invoke-virtual {p0}, Lszd;->a()Lycb;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    return-object p0
.end method
