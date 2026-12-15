.class public final Lfuq;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field private static final g:Lj$/time/Duration;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lqhw;

.field public e:Lj$/util/Optional;

.field public final f:Lsgf;

.field private final h:Lqzm;

.field private final i:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/contactpromo/ContactPromoExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfuq;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x7

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfuq;->g:Lj$/time/Duration;

    .line 16
    .line 17
    const-wide/16 v0, 0x1e

    .line 18
    .line 19
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lfuq;->b:Lj$/time/Duration;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lfuq;->e:Lj$/util/Optional;

    .line 9
    .line 10
    iput-object p1, p0, Lfuq;->c:Landroid/content/Context;

    .line 11
    .line 12
    iput-object p2, p0, Lfuq;->d:Lqhw;

    .line 13
    .line 14
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    iput-object p2, p0, Lfuq;->h:Lqzm;

    .line 19
    .line 20
    const-class p2, Lsgi;

    .line 21
    .line 22
    invoke-static {p1, p2}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lsgi;

    .line 27
    .line 28
    invoke-interface {p1}, Lsgi;->bh()Lsgf;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    iput-object p1, p0, Lfuq;->f:Lsgf;

    .line 33
    .line 34
    iput-object p3, p0, Lfuq;->i:Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    return-void
.end method

.method private final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lfuq;->e:Lj$/util/Optional;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 5
    .line 6
    .line 7
    move-result v2

    .line 8
    if-ne v1, v2, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lfup;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-virtual {v0, v1}, Lfup;->a(Z)V

    .line 18
    .line 19
    .line 20
    :cond_0
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iput-object v0, p0, Lfuq;->e:Lj$/util/Optional;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 6

    .line 1
    invoke-static {p2}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lfuq;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 p1, 0x52

    .line 16
    .line 17
    const-string p2, "ContactPromoExtension.java"

    .line 18
    .line 19
    const-string p3, "com/google/android/apps/inputmethod/libs/contactpromo/ContactPromoExtension"

    .line 20
    .line 21
    const-string p4, "onActivate"

    .line 22
    .line 23
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string p1, "Not activated ContactPromoExtension: not a normal text input box."

    .line 30
    .line 31
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    const/4 p0, 0x0

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 37
    .line 38
    .line 39
    invoke-direct {p0}, Lfuq;->e()V

    .line 40
    .line 41
    .line 42
    iget-object p1, p0, Lfuq;->h:Lqzm;

    .line 43
    .line 44
    const-string p2, "last_nga_voice_dictate_time"

    .line 45
    .line 46
    const-wide/16 p3, -0x1

    .line 47
    .line 48
    invoke-virtual {p1, p2, p3, p4}, Lcgm;->c(Ljava/lang/String;J)J

    .line 49
    .line 50
    .line 51
    move-result-wide v0

    .line 52
    const-wide/16 v2, 0x0

    .line 53
    .line 54
    cmp-long p2, v0, v2

    .line 55
    .line 56
    if-ltz p2, :cond_2

    .line 57
    .line 58
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    invoke-virtual {p2}, Lj$/time/Instant;->toEpochMilli()J

    .line 63
    .line 64
    .line 65
    move-result-wide v4

    .line 66
    sub-long/2addr v4, v0

    .line 67
    sget-object p2, Lfuq;->g:Lj$/time/Duration;

    .line 68
    .line 69
    invoke-virtual {p2}, Lj$/time/Duration;->toMillis()J

    .line 70
    .line 71
    .line 72
    move-result-wide v0

    .line 73
    cmp-long p2, v4, v0

    .line 74
    .line 75
    if-gez p2, :cond_2

    .line 76
    .line 77
    const-string p2, "last_nga_contact_request_time"

    .line 78
    .line 79
    invoke-virtual {p1, p2, p3, p4}, Lcgm;->c(Ljava/lang/String;J)J

    .line 80
    .line 81
    .line 82
    move-result-wide p1

    .line 83
    cmp-long p3, p1, v2

    .line 84
    .line 85
    if-ltz p3, :cond_1

    .line 86
    .line 87
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 88
    .line 89
    .line 90
    move-result-object p3

    .line 91
    invoke-virtual {p3}, Lj$/time/Instant;->toEpochMilli()J

    .line 92
    .line 93
    .line 94
    move-result-wide p3

    .line 95
    sub-long/2addr p3, p1

    .line 96
    sget-object p1, Lfuq;->b:Lj$/time/Duration;

    .line 97
    .line 98
    invoke-virtual {p1}, Lj$/time/Duration;->toMillis()J

    .line 99
    .line 100
    .line 101
    move-result-wide p1

    .line 102
    cmp-long p1, p3, p1

    .line 103
    .line 104
    if-ltz p1, :cond_2

    .line 105
    .line 106
    :cond_1
    new-instance p1, Ldef;

    .line 107
    .line 108
    const/16 p2, 0x9

    .line 109
    .line 110
    invoke-direct {p1, p0, p2}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 111
    .line 112
    .line 113
    iget-object p2, p0, Lfuq;->i:Ljava/util/concurrent/Executor;

    .line 114
    .line 115
    new-instance p3, Lycw;

    .line 116
    .line 117
    invoke-direct {p3, p1}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 118
    .line 119
    .line 120
    invoke-interface {p2, p3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 121
    .line 122
    .line 123
    new-instance p1, Lepm;

    .line 124
    .line 125
    const/16 p4, 0x10

    .line 126
    .line 127
    invoke-direct {p1, p0, p4}, Lepm;-><init>(Ljava/lang/Object;I)V

    .line 128
    .line 129
    .line 130
    sget p4, Lyab;->c:I

    .line 131
    .line 132
    new-instance p4, Lxzz;

    .line 133
    .line 134
    invoke-direct {p4, p3, p1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 135
    .line 136
    .line 137
    invoke-static {p2, p4}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    invoke-interface {p3, p4, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 142
    .line 143
    .line 144
    new-instance p1, Lfdy;

    .line 145
    .line 146
    const/16 p2, 0xc

    .line 147
    .line 148
    invoke-direct {p1, p0, p2}, Lfdy;-><init>(Lfuq;I)V

    .line 149
    .line 150
    .line 151
    sget-object p0, Lnqi;->a:Lnqi;

    .line 152
    .line 153
    new-instance p2, Lybp;

    .line 154
    .line 155
    invoke-direct {p2, p4, p1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 156
    .line 157
    .line 158
    invoke-interface {p4, p2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 159
    .line 160
    .line 161
    :cond_2
    const/4 p0, 0x1

    .line 162
    :goto_0
    return p0
.end method

.method public final hp()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lfuq;->e()V

    .line 2
    .line 3
    .line 4
    invoke-super {p0}, Lojv;->hp()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
