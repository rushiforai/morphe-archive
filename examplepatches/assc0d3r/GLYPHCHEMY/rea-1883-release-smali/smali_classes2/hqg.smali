.class public final Lhqg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhwd;


# static fields
.field public static final a:Lxhg;


# instance fields
.field b:Lrco;

.field c:Ljava/lang/String;

.field public final d:Lhwf;

.field e:Lhqq;

.field public final f:Landroid/content/Context;

.field public final g:Lhqh;

.field h:Z

.field i:Z

.field j:Z

.field final k:Lrfe;

.field public l:Lmsa;

.field public m:Z

.field public final n:Lhpg;

.field private o:Lycb;

.field private p:Lycb;

.field private q:Z

.field private final r:Lqzm;

.field private s:Lycb;

.field private final t:Lycf;

.field private final u:Lycf;

.field private final v:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final w:Lmtp;

.field private final x:Lojx;

.field private final y:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/JarvisTriggersManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhqg;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Loki;Lhwf;Lqhw;)V
    .locals 6

    .line 1
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lhqi;

    .line 6
    .line 7
    invoke-direct {v1, p4}, Lhqh;-><init>(Lqhw;)V

    .line 8
    .line 9
    .line 10
    new-instance p4, Lhpg;

    .line 11
    .line 12
    invoke-direct {p4, p3, v1}, Lhpg;-><init>(Lhwf;Lhqh;)V

    .line 13
    .line 14
    .line 15
    sget-object v2, Lnqi;->b:Lnqi;

    .line 16
    .line 17
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    sget-object v3, Lybx;->a:Lycb;

    .line 21
    .line 22
    iput-object v3, p0, Lhqg;->o:Lycb;

    .line 23
    .line 24
    iput-object v3, p0, Lhqg;->p:Lycb;

    .line 25
    .line 26
    const/4 v4, 0x0

    .line 27
    iput-boolean v4, p0, Lhqg;->q:Z

    .line 28
    .line 29
    iput-object v3, p0, Lhqg;->s:Lycb;

    .line 30
    .line 31
    sget-object v3, Lhwk;->d:Lomh;

    .line 32
    .line 33
    const/4 v5, 0x2

    .line 34
    invoke-static {v3, v5}, Lrfe;->e(Lomh;I)Lrfe;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    iput-object v3, p0, Lhqg;->k:Lrfe;

    .line 39
    .line 40
    new-instance v3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 41
    .line 42
    invoke-direct {v3, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 43
    .line 44
    .line 45
    iput-object v3, p0, Lhqg;->v:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 46
    .line 47
    new-instance v3, Lhqe;

    .line 48
    .line 49
    invoke-direct {v3, p0}, Lhqe;-><init>(Lhqg;)V

    .line 50
    .line 51
    .line 52
    iput-object v3, p0, Lhqg;->w:Lmtp;

    .line 53
    .line 54
    new-instance v3, Lhqf;

    .line 55
    .line 56
    invoke-direct {v3, p0}, Lhqf;-><init>(Lhqg;)V

    .line 57
    .line 58
    .line 59
    iput-object v3, p0, Lhqg;->x:Lojx;

    .line 60
    .line 61
    iput-boolean v4, p0, Lhqg;->m:Z

    .line 62
    .line 63
    iput-object p1, p0, Lhqg;->f:Landroid/content/Context;

    .line 64
    .line 65
    iput-object p2, p0, Lhqg;->y:Loki;

    .line 66
    .line 67
    iput-object p3, p0, Lhqg;->d:Lhwf;

    .line 68
    .line 69
    iput-object v1, p0, Lhqg;->g:Lhqh;

    .line 70
    .line 71
    iput-object p4, p0, Lhqg;->n:Lhpg;

    .line 72
    .line 73
    iput-object v0, p0, Lhqg;->r:Lqzm;

    .line 74
    .line 75
    iput-object v2, p0, Lhqg;->t:Lycf;

    .line 76
    .line 77
    const/4 p1, 0x0

    .line 78
    iput-object p1, p0, Lhqg;->e:Lhqq;

    .line 79
    .line 80
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 85
    .line 86
    iput-object p1, p0, Lhqg;->u:Lycf;

    .line 87
    .line 88
    return-void
.end method

.method public static a(Lrco;)Lwyx;
    .locals 1

    .line 1
    iget-object p0, p0, Lrco;->a:Lxtw;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxtw;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/4 v0, 0x1

    .line 8
    if-eq p0, v0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x2

    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x3

    .line 14
    if-eq p0, v0, :cond_0

    .line 15
    .line 16
    const/4 v0, 0x5

    .line 17
    if-eq p0, v0, :cond_0

    .line 18
    .line 19
    const/4 v0, 0x6

    .line 20
    if-eq p0, v0, :cond_0

    .line 21
    .line 22
    sget-object p0, Lhpf;->a:Lhpf;

    .line 23
    .line 24
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    sget-object p0, Lhpf;->b:Lhpf;

    .line 30
    .line 31
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final b()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lhqg;->b:Lrco;

    .line 3
    .line 4
    iget-object v1, p0, Lhqg;->n:Lhpg;

    .line 5
    .line 6
    invoke-virtual {v1}, Lhpg;->a()V

    .line 7
    .line 8
    .line 9
    iget-boolean v1, p0, Lhqg;->j:Z

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Lhqg;->o:Lycb;

    .line 15
    .line 16
    invoke-interface {v1, v2}, Lycb;->cancel(Z)Z

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x2

    .line 20
    invoke-static {v1, v0}, Lhud;->a(ILrco;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    iget-object v0, p0, Lhqg;->e:Lhqq;

    .line 24
    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {v0}, Lhqq;->a()V

    .line 28
    .line 29
    .line 30
    :cond_1
    iget-object v0, p0, Lhqg;->p:Lycb;

    .line 31
    .line 32
    invoke-interface {v0, v2}, Lycb;->cancel(Z)Z

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Lhqg;->s:Lycb;

    .line 36
    .line 37
    invoke-interface {p0, v2}, Lycb;->cancel(Z)Z

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final c(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhqg;->y:Loki;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Lovw;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lhqg;->b:Lrco;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {p1, v1}, Lhqd;->a(Lovw;Z)I

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    iget-object v1, p0, Lhqg;->g:Lhqh;

    .line 9
    .line 10
    invoke-virtual {v1}, Lhqh;->k()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lhqg;->b()V

    .line 14
    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-static {p1}, Lhqd;->c(I)Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    iget-object v2, p0, Lhqg;->f:Landroid/content/Context;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    const-string v4, "jarvis_error_toast"

    .line 28
    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    new-instance v1, Lfbp;

    .line 32
    .line 33
    const/16 v5, 0x14

    .line 34
    .line 35
    invoke-direct {v1, p0, v0, v5, v3}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 36
    .line 37
    .line 38
    const p0, 0x7f140509

    .line 39
    .line 40
    .line 41
    invoke-static {v2, v4, p1, p0, v1}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    const/4 p0, -0x1

    .line 46
    invoke-static {v2, v4, p1, p0, v3}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 47
    .line 48
    .line 49
    :cond_1
    :goto_0
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 72
    return-void
.end method

.method public final dump(Loby;Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhqg;->i()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    new-instance p3, Ljava/lang/StringBuilder;

    .line 6
    .line 7
    const-string v0, "isActivated="

    .line 8
    .line 9
    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iget-boolean p1, p0, Lhqg;->h:Z

    .line 23
    .line 24
    new-instance p3, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    const-string v0, "activateAutoFixItChip="

    .line 27
    .line 28
    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-object p1, p0, Lhqg;->b:Lrco;

    .line 42
    .line 43
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    const-string p3, "currentTriggerInfo="

    .line 52
    .line 53
    invoke-virtual {p3, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    const-string p1, "JarvisChipsController"

    .line 61
    .line 62
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    iget-object p0, p0, Lhqg;->n:Lhpg;

    .line 66
    .line 67
    const/4 p1, 0x0

    .line 68
    invoke-virtual {p0, p2, p1}, Lhpg;->dump(Landroid/util/Printer;Z)V

    .line 69
    .line 70
    .line 71
    return-void
.end method

.method public final e(Lrbo;)V
    .locals 9

    .line 1
    invoke-virtual {p0}, Lhqg;->i()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_9

    .line 6
    .line 7
    iget-boolean v0, p0, Lhqg;->m:Z

    .line 8
    .line 9
    if-nez v0, :cond_9

    .line 10
    .line 11
    iget-object v0, p0, Lhqg;->b:Lrco;

    .line 12
    .line 13
    if-nez v0, :cond_9

    .line 14
    .line 15
    iget-boolean v0, p1, Lrbo;->e:Z

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    sget-object v2, Lxtw;->h:Lxtw;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object v2, p1, Lrbo;->a:Lrbq;

    .line 24
    .line 25
    invoke-virtual {v2}, Lrbq;->ordinal()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    packed-switch v2, :pswitch_data_0

    .line 30
    .line 31
    .line 32
    new-instance p0, Ljava/lang/RuntimeException;

    .line 33
    .line 34
    invoke-direct {p0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 35
    .line 36
    .line 37
    throw p0

    .line 38
    :pswitch_0
    sget-object v2, Lxtw;->j:Lxtw;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :pswitch_1
    sget-object v2, Lxtw;->f:Lxtw;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :pswitch_2
    sget-object v2, Lxtw;->i:Lxtw;

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :pswitch_3
    sget-object v2, Lxtw;->b:Lxtw;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :pswitch_4
    sget-object v2, Lxtw;->c:Lxtw;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :pswitch_5
    sget-object v2, Lxtw;->e:Lxtw;

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :pswitch_6
    sget-object v2, Lxtw;->d:Lxtw;

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :pswitch_7
    sget-object v2, Lxtw;->h:Lxtw;

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :pswitch_8
    sget-object v2, Lxtw;->a:Lxtw;

    .line 63
    .line 64
    :goto_0
    iget-object v3, p0, Lhqg;->g:Lhqh;

    .line 65
    .line 66
    sget-object v4, Lhxj;->a:Lhxj;

    .line 67
    .line 68
    const/4 v5, 0x2

    .line 69
    new-array v5, v5, [Ljava/lang/Object;

    .line 70
    .line 71
    const/4 v6, 0x0

    .line 72
    aput-object v2, v5, v6

    .line 73
    .line 74
    sget-object v7, Lxty;->b:Lxty;

    .line 75
    .line 76
    const/4 v8, 0x1

    .line 77
    aput-object v7, v5, v8

    .line 78
    .line 79
    invoke-virtual {v3, v4, v5}, Lhqh;->n(Lqic;[Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    sget-object v3, Lxtw;->a:Lxtw;

    .line 83
    .line 84
    if-eq v2, v3, :cond_9

    .line 85
    .line 86
    iget-object v3, p0, Lhqg;->d:Lhwf;

    .line 87
    .line 88
    move-object v4, v3

    .line 89
    check-cast v4, Lhpn;

    .line 90
    .line 91
    iget-object v4, v4, Lhpn;->r:Lrbr;

    .line 92
    .line 93
    if-eqz v4, :cond_9

    .line 94
    .line 95
    if-nez v0, :cond_4

    .line 96
    .line 97
    iget-object v0, p1, Lrbo;->a:Lrbq;

    .line 98
    .line 99
    sget-object v5, Lrbq;->g:Lrbq;

    .line 100
    .line 101
    if-ne v0, v5, :cond_1

    .line 102
    .line 103
    iget-boolean v0, p0, Lhqg;->i:Z

    .line 104
    .line 105
    if-nez v0, :cond_4

    .line 106
    .line 107
    return-void

    .line 108
    :cond_1
    iget v5, p1, Lrbo;->b:F

    .line 109
    .line 110
    iget v7, p1, Lrbo;->c:F

    .line 111
    .line 112
    cmpg-float v7, v5, v7

    .line 113
    .line 114
    if-ltz v7, :cond_9

    .line 115
    .line 116
    iget v7, p1, Lrbo;->d:F

    .line 117
    .line 118
    cmpg-float v7, v5, v7

    .line 119
    .line 120
    if-ltz v7, :cond_9

    .line 121
    .line 122
    iget-object v4, v4, Lrbr;->c:Lrbs;

    .line 123
    .line 124
    if-nez v4, :cond_2

    .line 125
    .line 126
    sget-object v4, Lrbs;->a:Lrbs;

    .line 127
    .line 128
    :cond_2
    iget v0, v0, Lrbq;->j:I

    .line 129
    .line 130
    iget v7, v4, Lrbs;->d:F

    .line 131
    .line 132
    iget-object v4, v4, Lrbs;->c:Laayf;

    .line 133
    .line 134
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    invoke-interface {v4, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    check-cast v0, Ljava/lang/Float;

    .line 143
    .line 144
    if-eqz v0, :cond_3

    .line 145
    .line 146
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 147
    .line 148
    .line 149
    move-result v7

    .line 150
    :cond_3
    cmpl-float v0, v5, v7

    .line 151
    .line 152
    if-ltz v0, :cond_9

    .line 153
    .line 154
    :cond_4
    invoke-interface {v3, v6}, Lhwf;->x(Z)Lpgo;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    invoke-virtual {v0}, Lpgo;->q()Z

    .line 159
    .line 160
    .line 161
    move-result v3

    .line 162
    if-nez v3, :cond_8

    .line 163
    .line 164
    invoke-virtual {v0}, Lpgo;->toString()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v3

    .line 172
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 173
    .line 174
    .line 175
    move-result v3

    .line 176
    if-nez v3, :cond_8

    .line 177
    .line 178
    sget-object v3, Lxtw;->f:Lxtw;

    .line 179
    .line 180
    if-ne v2, v3, :cond_5

    .line 181
    .line 182
    invoke-virtual {v0}, Lpgo;->toString()Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    sget-object v4, Lrqg;->a:Lxaf;

    .line 187
    .line 188
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v3

    .line 192
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 193
    .line 194
    .line 195
    move-result v4

    .line 196
    if-nez v4, :cond_5

    .line 197
    .line 198
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 199
    .line 200
    .line 201
    move-result v4

    .line 202
    add-int/lit8 v4, v4, -0x1

    .line 203
    .line 204
    invoke-virtual {v3, v4}, Ljava/lang/String;->charAt(I)C

    .line 205
    .line 206
    .line 207
    move-result v3

    .line 208
    sget-object v4, Lrqg;->a:Lxaf;

    .line 209
    .line 210
    invoke-static {v3}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 211
    .line 212
    .line 213
    move-result-object v3

    .line 214
    invoke-virtual {v4, v3}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result v3

    .line 218
    if-eqz v3, :cond_5

    .line 219
    .line 220
    sget-object v2, Lxtw;->h:Lxtw;

    .line 221
    .line 222
    :cond_5
    invoke-static {v2, v0}, Lrco;->s(Lxtw;Lpgo;)Lrcm;

    .line 223
    .line 224
    .line 225
    move-result-object v2

    .line 226
    invoke-virtual {v2}, Lrcm;->a()Lrco;

    .line 227
    .line 228
    .line 229
    move-result-object v2

    .line 230
    iget-object v3, v2, Lrco;->d:Lrqj;

    .line 231
    .line 232
    invoke-virtual {v3}, Lrqj;->b()Z

    .line 233
    .line 234
    .line 235
    move-result v3

    .line 236
    if-nez v3, :cond_7

    .line 237
    .line 238
    iget-object p1, p1, Lrbo;->f:Lwyx;

    .line 239
    .line 240
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 241
    .line 242
    .line 243
    move-result v3

    .line 244
    move v4, v6

    .line 245
    :goto_1
    if-ge v4, v3, :cond_6

    .line 246
    .line 247
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object v5

    .line 251
    check-cast v5, Lrcl;

    .line 252
    .line 253
    iget-boolean v5, v5, Lrcl;->a:Z

    .line 254
    .line 255
    add-int/lit8 v4, v4, 0x1

    .line 256
    .line 257
    if-nez v5, :cond_7

    .line 258
    .line 259
    goto :goto_1

    .line 260
    :cond_6
    iget-object p1, p0, Lhqg;->s:Lycb;

    .line 261
    .line 262
    invoke-interface {p1, v6}, Lycb;->cancel(Z)Z

    .line 263
    .line 264
    .line 265
    iget-object p1, p0, Lhqg;->u:Lycf;

    .line 266
    .line 267
    new-instance v3, Lftq;

    .line 268
    .line 269
    const/4 v4, 0x4

    .line 270
    invoke-direct {v3, p0, v0, v2, v4}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 271
    .line 272
    .line 273
    invoke-interface {p1, v3}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 274
    .line 275
    .line 276
    move-result-object p1

    .line 277
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 278
    .line 279
    .line 280
    move-result-object p1

    .line 281
    new-instance v0, Lfnv;

    .line 282
    .line 283
    const/16 v3, 0x9

    .line 284
    .line 285
    invoke-direct {v0, p0, v2, v3, v1}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 286
    .line 287
    .line 288
    iget-object v1, p0, Lhqg;->t:Lycf;

    .line 289
    .line 290
    invoke-virtual {p1, v0, v1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 291
    .line 292
    .line 293
    move-result-object p1

    .line 294
    iput-object p1, p0, Lhqg;->s:Lycb;

    .line 295
    .line 296
    goto :goto_2

    .line 297
    :cond_7
    invoke-virtual {p0, v2}, Lhqg;->f(Lrco;)V

    .line 298
    .line 299
    .line 300
    goto :goto_2

    .line 301
    :cond_8
    invoke-virtual {p0}, Lhqg;->b()V

    .line 302
    .line 303
    .line 304
    :cond_9
    :goto_2
    return-void

    .line 305
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final f(Lrco;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lhqg;->i()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-object p1, p0, Lhqg;->b:Lrco;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object v0, Lhwk;->s:Lomh;

    .line 12
    .line 13
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_1

    .line 24
    .line 25
    iget-object v0, p0, Lhqg;->b:Lrco;

    .line 26
    .line 27
    if-nez v0, :cond_2

    .line 28
    .line 29
    :cond_1
    iget-object v0, p1, Lrco;->c:Lpgo;

    .line 30
    .line 31
    invoke-virtual {v0}, Lpgo;->toString()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    iget-object v2, p0, Lhqg;->c:Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-nez v1, :cond_2

    .line 46
    .line 47
    invoke-static {p1}, Lhqg;->a(Lrco;)Lwyx;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    invoke-virtual {p0, v1, p1}, Lhqg;->r(Lwyx;Lrco;)Z

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-eqz v1, :cond_2

    .line 56
    .line 57
    iput-object p1, p0, Lhqg;->b:Lrco;

    .line 58
    .line 59
    invoke-virtual {v0}, Lpgo;->toString()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    iput-object p1, p0, Lhqg;->c:Ljava/lang/String;

    .line 68
    .line 69
    :cond_2
    :goto_0
    return-void
.end method

.method public final g(ILrco;)V
    .locals 6

    .line 1
    iget-object v0, p2, Lrco;->a:Lxtw;

    .line 2
    .line 3
    sget-object v1, Lxtw;->m:Lxtw;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    sget-object v1, Lxtw;->x:Lxtw;

    .line 10
    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    sget-object v1, Lxtw;->u:Lxtw;

    .line 14
    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    sget-object v1, Lxtw;->y:Lxtw;

    .line 18
    .line 19
    if-eq v0, v1, :cond_0

    .line 20
    .line 21
    sget-object v1, Lxtw;->o:Lxtw;

    .line 22
    .line 23
    if-eq v0, v1, :cond_0

    .line 24
    .line 25
    sget-object v1, Lxtw;->n:Lxtw;

    .line 26
    .line 27
    if-eq v0, v1, :cond_0

    .line 28
    .line 29
    sget-object v1, Lxtw;->r:Lxtw;

    .line 30
    .line 31
    if-eq v0, v1, :cond_0

    .line 32
    .line 33
    move v1, v2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    move v1, v3

    .line 36
    :goto_0
    if-le p1, v2, :cond_1

    .line 37
    .line 38
    if-eqz v1, :cond_1

    .line 39
    .line 40
    invoke-virtual {p0}, Lhqg;->j()Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_2

    .line 45
    .line 46
    sget-object p1, Lhwk;->t:Lomh;

    .line 47
    .line 48
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    check-cast p1, Ljava/lang/Boolean;

    .line 53
    .line 54
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-nez p1, :cond_2

    .line 59
    .line 60
    :cond_1
    move v2, v3

    .line 61
    :cond_2
    sget-object p1, Lhqg;->a:Lxhg;

    .line 62
    .line 63
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    check-cast p1, Lxhd;

    .line 68
    .line 69
    const/16 v1, 0x2df

    .line 70
    .line 71
    const-string v3, "JarvisTriggersManager.java"

    .line 72
    .line 73
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/JarvisTriggersManager"

    .line 74
    .line 75
    const-string v5, "showUndoAndMoreChips"

    .line 76
    .line 77
    invoke-interface {p1, v4, v5, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    check-cast p1, Lxhd;

    .line 82
    .line 83
    const-string v1, "More fixes available %s, triggerSource: %s [SDG]"

    .line 84
    .line 85
    invoke-interface {p1, v1, v2, v0}, Lxhd;->M(Ljava/lang/String;ZLjava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    if-eqz v2, :cond_3

    .line 89
    .line 90
    sget-object p1, Lhpf;->d:Lhpf;

    .line 91
    .line 92
    sget-object v0, Lhpf;->c:Lhpf;

    .line 93
    .line 94
    invoke-static {p1, v0}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    goto :goto_1

    .line 99
    :cond_3
    sget-object p1, Lhpf;->d:Lhpf;

    .line 100
    .line 101
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    :goto_1
    invoke-virtual {p0, p1, p2}, Lhqg;->r(Lwyx;Lrco;)Z

    .line 106
    .line 107
    .line 108
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "JarvisTriggersManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h(Lrco;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lhqg;->d:Lhwf;

    .line 2
    .line 3
    invoke-static {p1}, Lrco;->w(Lrco;)Lxtw;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-interface {v0, p1, v1}, Lhwf;->ab(Lxtw;Lovu;)Z

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lhqg;->b:Lrco;

    .line 12
    .line 13
    invoke-virtual {p0}, Lhqg;->j()Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    sget-object p1, Lnqi;->b:Lnqi;

    .line 20
    .line 21
    new-instance v0, Lhnr;

    .line 22
    .line 23
    const/16 v1, 0xf

    .line 24
    .line 25
    invoke-direct {v0, p0, v1}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    const-wide/16 v1, 0x32

    .line 29
    .line 30
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 31
    .line 32
    invoke-interface {p1, v0, v1, v2, p0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    invoke-virtual {p0}, Lhqg;->b()V

    .line 37
    .line 38
    .line 39
    :goto_0
    return-void
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhqg;->v:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lrcj;->i:Lqpc;

    .line 10
    .line 11
    invoke-static {p0}, Lqpg;->f(Lqpc;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public final j()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhqg;->l:Lmsa;

    .line 2
    .line 3
    invoke-static {p0}, Lmtq;->z(Lmsa;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final k(Lhwf;Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 5

    .line 1
    sget-object v0, Lhqg;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xf5

    .line 10
    .line 11
    const-string v2, "JarvisTriggersManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/JarvisTriggersManager"

    .line 14
    .line 15
    const-string v4, "onActivate"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, p2, p3}, Lhqg;->l(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 27
    .line 28
    .line 29
    iget-object p2, p0, Lhqg;->g:Lhqh;

    .line 30
    .line 31
    invoke-virtual {p2}, Lhqh;->q()V

    .line 32
    .line 33
    .line 34
    sget-object p3, Lhwk;->k:Lomh;

    .line 35
    .line 36
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p3

    .line 40
    check-cast p3, Ljava/lang/Boolean;

    .line 41
    .line 42
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 43
    .line 44
    .line 45
    move-result p3

    .line 46
    iput-boolean p3, p0, Lhqg;->i:Z

    .line 47
    .line 48
    sget-object p3, Lhwk;->h:Lomh;

    .line 49
    .line 50
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p3

    .line 54
    check-cast p3, Ljava/lang/Boolean;

    .line 55
    .line 56
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 57
    .line 58
    .line 59
    move-result p3

    .line 60
    iput-boolean p3, p0, Lhqg;->j:Z

    .line 61
    .line 62
    iget-object p3, p0, Lhqg;->n:Lhpg;

    .line 63
    .line 64
    iput-object p0, p3, Lhpg;->g:Lhqg;

    .line 65
    .line 66
    invoke-interface {p1}, Lhwf;->y()Lqxf;

    .line 67
    .line 68
    .line 69
    move-result-object p3

    .line 70
    iget-object v0, p0, Lhqg;->e:Lhqq;

    .line 71
    .line 72
    if-nez v0, :cond_0

    .line 73
    .line 74
    new-instance v0, Lhqq;

    .line 75
    .line 76
    invoke-direct {v0, p1, p3, p2}, Lhqq;-><init>(Lhwf;Lqxf;Lhqh;)V

    .line 77
    .line 78
    .line 79
    iput-object v0, p0, Lhqg;->e:Lhqq;

    .line 80
    .line 81
    :cond_0
    if-eqz v0, :cond_1

    .line 82
    .line 83
    iput-object p0, v0, Lhqq;->g:Lhqg;

    .line 84
    .line 85
    check-cast p1, Lojv;

    .line 86
    .line 87
    invoke-virtual {p1}, Lojv;->aj()Loki;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    invoke-virtual {p1, v0}, Loki;->b(Lnzf;)V

    .line 92
    .line 93
    .line 94
    :cond_1
    iget-object p1, p0, Lhqg;->w:Lmtp;

    .line 95
    .line 96
    sget-object p2, Lnqi;->a:Lnqi;

    .line 97
    .line 98
    invoke-virtual {p1, p2}, Lmtp;->f(Ljava/util/concurrent/Executor;)V

    .line 99
    .line 100
    .line 101
    iget-object p1, p0, Lhqg;->x:Lojx;

    .line 102
    .line 103
    const/4 p3, 0x0

    .line 104
    iput-object p3, p1, Lojx;->b:Ljava/lang/Class;

    .line 105
    .line 106
    iput-object p3, p1, Lojx;->c:Lojw;

    .line 107
    .line 108
    const-class p3, Lojy;

    .line 109
    .line 110
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    invoke-virtual {v0, p1, p3, p2}, Lqpm;->f(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 115
    .line 116
    .line 117
    iget-object p1, p0, Lhqg;->v:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 118
    .line 119
    const/4 p2, 0x1

    .line 120
    invoke-virtual {p1, p2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 121
    .line 122
    .line 123
    iget-boolean p1, p0, Lhqg;->h:Z

    .line 124
    .line 125
    if-eqz p1, :cond_2

    .line 126
    .line 127
    sget-object p1, Lnqi;->b:Lnqi;

    .line 128
    .line 129
    new-instance p2, Lhnr;

    .line 130
    .line 131
    const/16 p3, 0x10

    .line 132
    .line 133
    invoke-direct {p2, p0, p3}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 134
    .line 135
    .line 136
    const-wide/16 v0, 0xc8

    .line 137
    .line 138
    sget-object p3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 139
    .line 140
    invoke-interface {p1, p2, v0, v1, p3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    iput-object p1, p0, Lhqg;->p:Lycb;

    .line 145
    .line 146
    :cond_2
    return-void
.end method

.method public final l(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 2

    .line 1
    invoke-static {p1}, Lfhf;->bJ(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    iget-object p2, p0, Lhqg;->k:Lrfe;

    .line 11
    .line 12
    invoke-static {p1, p2}, Lhpo;->g(Landroid/view/inputmethod/EditorInfo;Lrfe;)Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    iget-object p1, p0, Lhqg;->r:Lqzm;

    .line 19
    .line 20
    const p2, 0x7f1409b2

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1, p2, v1}, Lcgm;->x(IZ)Z

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-eqz p1, :cond_0

    .line 28
    .line 29
    sget-object p1, Livs;->a:Lomh;

    .line 30
    .line 31
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    check-cast p1, Ljava/lang/Boolean;

    .line 36
    .line 37
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    if-nez p1, :cond_0

    .line 42
    .line 43
    sget-object p1, Lhwk;->t:Lomh;

    .line 44
    .line 45
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Ljava/lang/Boolean;

    .line 50
    .line 51
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    if-nez p1, :cond_0

    .line 56
    .line 57
    const/4 v1, 0x1

    .line 58
    :cond_0
    iput-boolean v1, p0, Lhqg;->h:Z

    .line 59
    .line 60
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Lhqg;->i()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_7

    .line 7
    .line 8
    iget-object v0, p1, Lojj;->b:[Lqey;

    .line 9
    .line 10
    if-eqz v0, :cond_7

    .line 11
    .line 12
    array-length v2, v0

    .line 13
    if-lez v2, :cond_7

    .line 14
    .line 15
    invoke-virtual {p1}, Lojj;->a()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    const/16 v3, -0x27c6

    .line 20
    .line 21
    if-eq v2, v3, :cond_6

    .line 22
    .line 23
    const/16 v3, -0x27e4

    .line 24
    .line 25
    if-eq v2, v3, :cond_6

    .line 26
    .line 27
    const/16 v3, -0x27d6

    .line 28
    .line 29
    if-ne v2, v3, :cond_1

    .line 30
    .line 31
    aget-object v2, v0, v1

    .line 32
    .line 33
    iget-object v2, v2, Lqey;->e:Ljava/lang/Object;

    .line 34
    .line 35
    instance-of v4, v2, Lqgf;

    .line 36
    .line 37
    if-eqz v4, :cond_0

    .line 38
    .line 39
    check-cast v2, Lqgf;

    .line 40
    .line 41
    iget-object v2, v2, Lqgf;->a:Lqge;

    .line 42
    .line 43
    sget-object v4, Lhwl;->a:Lqge;

    .line 44
    .line 45
    invoke-virtual {v2, v4}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    if-eqz v2, :cond_0

    .line 50
    .line 51
    iget-object p0, p0, Lhqg;->e:Lhqq;

    .line 52
    .line 53
    if-eqz p0, :cond_7

    .line 54
    .line 55
    invoke-virtual {p0}, Lhqq;->a()V

    .line 56
    .line 57
    .line 58
    goto :goto_2

    .line 59
    :cond_0
    move v2, v3

    .line 60
    :cond_1
    const/16 v3, -0x27c7

    .line 61
    .line 62
    const/4 v4, 0x1

    .line 63
    if-ne v2, v3, :cond_2

    .line 64
    .line 65
    aget-object p1, v0, v1

    .line 66
    .line 67
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 68
    .line 69
    instance-of v0, p1, Landroid/util/Pair;

    .line 70
    .line 71
    if-eqz v0, :cond_4

    .line 72
    .line 73
    check-cast p1, Landroid/util/Pair;

    .line 74
    .line 75
    iget-object v0, p1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 76
    .line 77
    instance-of v1, v0, Ljava/lang/Integer;

    .line 78
    .line 79
    if-eqz v1, :cond_4

    .line 80
    .line 81
    check-cast v0, Ljava/lang/Integer;

    .line 82
    .line 83
    iget-object p1, p1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 84
    .line 85
    instance-of v1, p1, Lrco;

    .line 86
    .line 87
    if-eqz v1, :cond_4

    .line 88
    .line 89
    check-cast p1, Lrco;

    .line 90
    .line 91
    iput-object p1, p0, Lhqg;->b:Lrco;

    .line 92
    .line 93
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 94
    .line 95
    .line 96
    move-result v0

    .line 97
    invoke-virtual {p0, v0, p1}, Lhqg;->g(ILrco;)V

    .line 98
    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_2
    sget-object v3, Liyp;->a:Lqpc;

    .line 102
    .line 103
    invoke-static {v3}, Lqpg;->f(Lqpc;)Z

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    if-eq v4, v3, :cond_3

    .line 108
    .line 109
    const v3, -0xaae64

    .line 110
    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_3
    const v3, -0xaae66

    .line 114
    .line 115
    .line 116
    :goto_0
    if-ne v2, v3, :cond_5

    .line 117
    .line 118
    aget-object p1, v0, v1

    .line 119
    .line 120
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 121
    .line 122
    instance-of v0, p1, Lrbo;

    .line 123
    .line 124
    if-eqz v0, :cond_4

    .line 125
    .line 126
    check-cast p1, Lrbo;

    .line 127
    .line 128
    invoke-virtual {p0, p1}, Lhqg;->e(Lrbo;)V

    .line 129
    .line 130
    .line 131
    :cond_4
    :goto_1
    move v1, v4

    .line 132
    goto :goto_2

    .line 133
    :cond_5
    const v3, -0x9c42

    .line 134
    .line 135
    .line 136
    if-eq v2, v3, :cond_7

    .line 137
    .line 138
    aget-object v0, v0, v1

    .line 139
    .line 140
    invoke-static {p1, v0}, Lrfl;->c(Lojj;Lqey;)Z

    .line 141
    .line 142
    .line 143
    move-result p1

    .line 144
    if-eqz p1, :cond_7

    .line 145
    .line 146
    iget-object p1, p0, Lhqg;->d:Lhwf;

    .line 147
    .line 148
    invoke-interface {p1, v1}, Lhwf;->aa(Z)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {p0}, Lhqg;->b()V

    .line 152
    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_6
    iget-object p0, p0, Lhqg;->e:Lhqq;

    .line 156
    .line 157
    if-eqz p0, :cond_7

    .line 158
    .line 159
    invoke-virtual {p0}, Lhqq;->a()V

    .line 160
    .line 161
    .line 162
    :cond_7
    :goto_2
    return v1
.end method

.method public final n()V
    .locals 5

    .line 1
    sget-object v0, Lhqg;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x31e

    .line 10
    .line 11
    const-string v2, "JarvisTriggersManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/JarvisTriggersManager"

    .line 14
    .line 15
    const-string v4, "onDeactivate"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lhqg;->v:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Lhqg;->b()V

    .line 33
    .line 34
    .line 35
    const/4 v0, 0x0

    .line 36
    iput-object v0, p0, Lhqg;->c:Ljava/lang/String;

    .line 37
    .line 38
    iput-boolean v1, p0, Lhqg;->i:Z

    .line 39
    .line 40
    iget-object v2, p0, Lhqg;->w:Lmtp;

    .line 41
    .line 42
    invoke-virtual {v2}, Lmtp;->g()V

    .line 43
    .line 44
    .line 45
    iget-object v2, p0, Lhqg;->x:Lojx;

    .line 46
    .line 47
    invoke-virtual {v2}, Lojx;->e()V

    .line 48
    .line 49
    .line 50
    iput-boolean v1, p0, Lhqg;->m:Z

    .line 51
    .line 52
    iput-object v0, p0, Lhqg;->l:Lmsa;

    .line 53
    .line 54
    iget-object v1, p0, Lhqg;->e:Lhqq;

    .line 55
    .line 56
    if-eqz v1, :cond_0

    .line 57
    .line 58
    invoke-virtual {v1}, Lhqq;->a()V

    .line 59
    .line 60
    .line 61
    iput-object v0, v1, Lhqq;->g:Lhqg;

    .line 62
    .line 63
    iput-object v0, v1, Lhqq;->e:Landroid/widget/LinearLayout;

    .line 64
    .line 65
    iget-object v0, p0, Lhqg;->d:Lhwf;

    .line 66
    .line 67
    iget-object p0, p0, Lhqg;->e:Lhqq;

    .line 68
    .line 69
    check-cast v0, Lojv;

    .line 70
    .line 71
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-virtual {v0, p0}, Loki;->d(Lnzf;)V

    .line 76
    .line 77
    .line 78
    :cond_0
    return-void
.end method

.method public final o(Lpfx;Z)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lhqg;->i()Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-eqz p2, :cond_1

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p2, p1, Lpfx;->b:Lpgc;

    .line 10
    .line 11
    invoke-static {p2}, Lpgc;->d(Lpgc;)Z

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    if-nez p2, :cond_0

    .line 16
    .line 17
    invoke-virtual {p1}, Lpfx;->n()Z

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    if-nez p2, :cond_0

    .line 22
    .line 23
    iget-object p2, p0, Lhqg;->g:Lhqh;

    .line 24
    .line 25
    sget-object v0, Lhxj;->g:Lhxj;

    .line 26
    .line 27
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    const/4 v2, 0x1

    .line 32
    new-array v2, v2, [Ljava/lang/Object;

    .line 33
    .line 34
    const/4 v3, 0x0

    .line 35
    aput-object v1, v2, v3

    .line 36
    .line 37
    invoke-virtual {p2, v0, v2}, Lhqh;->n(Lqic;[Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    iget-object p2, p0, Lhqg;->b:Lrco;

    .line 41
    .line 42
    if-eqz p2, :cond_1

    .line 43
    .line 44
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-virtual {p2, p1}, Lrco;->z(Ljava/lang/CharSequence;)Z

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    if-nez p1, :cond_1

    .line 53
    .line 54
    invoke-virtual {p0}, Lhqg;->b()V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    invoke-virtual {p0}, Lhqg;->b()V

    .line 59
    .line 60
    .line 61
    :cond_1
    :goto_0
    return-void
.end method

.method public final p(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lhqg;->q:Z

    .line 2
    .line 3
    return-void
.end method

.method public final synthetic q()V
    .locals 0

    .line 1
    return-void
.end method

.method public final r(Lwyx;Lrco;)Z
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v3, p2

    .line 6
    .line 7
    invoke-virtual {v1}, Lhqg;->j()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v6, 0x1

    .line 12
    const/4 v7, 0x0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v0, v1, Lhqg;->l:Lmsa;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-object v4, v1, Lhqg;->f:Landroid/content/Context;

    .line 20
    .line 21
    iget-object v5, v1, Lhqg;->r:Lqzm;

    .line 22
    .line 23
    invoke-static {v4, v5, v0}, Lpjh;->as(Landroid/content/Context;Lqzm;Lmsa;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    move v0, v6

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move v0, v7

    .line 32
    :goto_0
    invoke-virtual {v1}, Lhqg;->i()Z

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    if-eqz v4, :cond_11

    .line 37
    .line 38
    iget-boolean v4, v1, Lhqg;->q:Z

    .line 39
    .line 40
    if-eqz v4, :cond_1

    .line 41
    .line 42
    if-eqz v0, :cond_11

    .line 43
    .line 44
    :cond_1
    iget-boolean v0, v1, Lhqg;->j:Z

    .line 45
    .line 46
    if-eqz v0, :cond_3

    .line 47
    .line 48
    invoke-virtual {v1}, Lhqg;->j()Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-nez v0, :cond_3

    .line 53
    .line 54
    sget-object v0, Lhpf;->a:Lhpf;

    .line 55
    .line 56
    invoke-virtual {v2, v0}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_3

    .line 61
    .line 62
    iget-object v0, v3, Lrco;->a:Lxtw;

    .line 63
    .line 64
    sget-object v4, Lxtw;->h:Lxtw;

    .line 65
    .line 66
    if-eq v0, v4, :cond_2

    .line 67
    .line 68
    sget-object v4, Lxtw;->i:Lxtw;

    .line 69
    .line 70
    if-ne v0, v4, :cond_3

    .line 71
    .line 72
    :cond_2
    iget-object v0, v1, Lhqg;->o:Lycb;

    .line 73
    .line 74
    invoke-interface {v0, v7}, Lycb;->cancel(Z)Z

    .line 75
    .line 76
    .line 77
    sget-object v0, Lnqi;->b:Lnqi;

    .line 78
    .line 79
    new-instance v2, Lhmm;

    .line 80
    .line 81
    const/16 v4, 0x9

    .line 82
    .line 83
    invoke-direct {v2, v1, v3, v4}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    const-wide/16 v3, 0x2bc

    .line 87
    .line 88
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 89
    .line 90
    invoke-interface {v0, v2, v3, v4, v5}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    iput-object v0, v1, Lhqg;->o:Lycb;

    .line 95
    .line 96
    return v6

    .line 97
    :cond_3
    iget-boolean v0, v1, Lhqg;->h:Z

    .line 98
    .line 99
    if-nez v0, :cond_4

    .line 100
    .line 101
    sget-object v0, Lhpf;->d:Lhpf;

    .line 102
    .line 103
    invoke-virtual {v2, v0}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-eqz v0, :cond_11

    .line 108
    .line 109
    :cond_4
    iget-object v0, v1, Lhqg;->d:Lhwf;

    .line 110
    .line 111
    invoke-interface {v0}, Lhwf;->t()Landroid/content/Context;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    invoke-virtual {v1}, Lhqg;->j()Z

    .line 116
    .line 117
    .line 118
    move-result v4

    .line 119
    if-eqz v4, :cond_5

    .line 120
    .line 121
    iget-object v4, v1, Lhqg;->e:Lhqq;

    .line 122
    .line 123
    if-eqz v4, :cond_5

    .line 124
    .line 125
    sget-object v7, Lnqi;->b:Lnqi;

    .line 126
    .line 127
    move-object v2, v0

    .line 128
    new-instance v0, Lhpa;

    .line 129
    .line 130
    const/4 v5, 0x6

    .line 131
    move-object v4, v3

    .line 132
    move-object/from16 v3, p1

    .line 133
    .line 134
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Lhqg;Landroid/content/Context;Lwyx;Lrco;I)V

    .line 135
    .line 136
    .line 137
    const-wide/16 v1, 0x96

    .line 138
    .line 139
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 140
    .line 141
    invoke-interface {v7, v0, v1, v2, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 142
    .line 143
    .line 144
    return v6

    .line 145
    :cond_5
    move-object v8, v1

    .line 146
    move-object v9, v2

    .line 147
    move-object v2, v0

    .line 148
    iget-object v1, v8, Lhqg;->n:Lhpg;

    .line 149
    .line 150
    new-instance v10, Lacjv;

    .line 151
    .line 152
    invoke-direct {v10, v8}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    move-object v0, v9

    .line 156
    check-cast v0, Lxed;

    .line 157
    .line 158
    iget v0, v0, Lxed;->d:I

    .line 159
    .line 160
    move v3, v7

    .line 161
    :goto_1
    if-ge v3, v0, :cond_10

    .line 162
    .line 163
    invoke-interface {v9, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v4

    .line 167
    check-cast v4, Lhpf;

    .line 168
    .line 169
    iget-object v5, v1, Lhpg;->f:Ljava/util/Map;

    .line 170
    .line 171
    invoke-interface {v5, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v4

    .line 175
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 176
    .line 177
    invoke-static {v4, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 178
    .line 179
    .line 180
    move-result v4

    .line 181
    add-int/lit8 v3, v3, 0x1

    .line 182
    .line 183
    if-nez v4, :cond_f

    .line 184
    .line 185
    iput-object v9, v1, Lhpg;->e:Lwyx;

    .line 186
    .line 187
    new-instance v11, Lwys;

    .line 188
    .line 189
    const/4 v0, 0x4

    .line 190
    invoke-direct {v11, v0}, Lwym;-><init>(I)V

    .line 191
    .line 192
    .line 193
    invoke-virtual {v9, v7}, Lwyx;->E(I)Lxfp;

    .line 194
    .line 195
    .line 196
    move-result-object v12

    .line 197
    :goto_2
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 198
    .line 199
    .line 200
    move-result v0

    .line 201
    const v3, 0x7f0b038e

    .line 202
    .line 203
    .line 204
    if-eqz v0, :cond_7

    .line 205
    .line 206
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    check-cast v0, Lhpf;

    .line 211
    .line 212
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 213
    .line 214
    .line 215
    move-result-object v4

    .line 216
    iget v5, v0, Lhpf;->g:I

    .line 217
    .line 218
    new-instance v13, Landroid/widget/FrameLayout;

    .line 219
    .line 220
    invoke-direct {v13, v2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v4, v5, v13, v7}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 224
    .line 225
    .line 226
    move-result-object v13

    .line 227
    invoke-virtual {v13, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 228
    .line 229
    .line 230
    move-result-object v3

    .line 231
    check-cast v3, Landroid/widget/TextView;

    .line 232
    .line 233
    invoke-virtual {v0, v2}, Lhpf;->b(Landroid/content/Context;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v4

    .line 237
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 238
    .line 239
    .line 240
    invoke-virtual {v0, v2}, Lhpf;->b(Landroid/content/Context;)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v3

    .line 244
    invoke-virtual {v13, v3}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 245
    .line 246
    .line 247
    const v3, 0x7f0b038c

    .line 248
    .line 249
    .line 250
    invoke-virtual {v13, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 251
    .line 252
    .line 253
    move-result-object v3

    .line 254
    check-cast v3, Landroid/widget/ImageView;

    .line 255
    .line 256
    if-eqz v3, :cond_6

    .line 257
    .line 258
    invoke-virtual {v0, v2}, Lhpf;->b(Landroid/content/Context;)Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v4

    .line 262
    invoke-virtual {v3, v4}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {v0, v2}, Lhpf;->a(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    .line 266
    .line 267
    .line 268
    move-result-object v4

    .line 269
    invoke-virtual {v3, v4}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 270
    .line 271
    .line 272
    :cond_6
    move-object v3, v2

    .line 273
    move-object v2, v0

    .line 274
    new-instance v0, Lfdn;

    .line 275
    .line 276
    const/16 v5, 0x9

    .line 277
    .line 278
    move-object/from16 v4, p2

    .line 279
    .line 280
    invoke-direct/range {v0 .. v5}, Lfdn;-><init>(Ljava/lang/Object;Lhpf;Landroid/content/Context;Lrco;I)V

    .line 281
    .line 282
    .line 283
    move-object v2, v3

    .line 284
    invoke-virtual {v13, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 285
    .line 286
    .line 287
    invoke-virtual {v11, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 288
    .line 289
    .line 290
    goto :goto_2

    .line 291
    :cond_7
    move-object/from16 v4, p2

    .line 292
    .line 293
    invoke-virtual {v11}, Lwys;->g()Lwyx;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    sget-object v5, Lhpf;->b:Lhpf;

    .line 298
    .line 299
    invoke-virtual {v9, v5}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 300
    .line 301
    .line 302
    move-result v5

    .line 303
    if-eqz v5, :cond_e

    .line 304
    .line 305
    invoke-virtual {v1}, Lhpg;->a()V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v0, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object v5

    .line 312
    check-cast v5, Landroid/view/View;

    .line 313
    .line 314
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 315
    .line 316
    .line 317
    move-result-object v11

    .line 318
    check-cast v11, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 319
    .line 320
    if-eqz v11, :cond_8

    .line 321
    .line 322
    invoke-virtual {v11, v7}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginStart(I)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v11, v7}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginEnd(I)V

    .line 326
    .line 327
    .line 328
    invoke-virtual {v5, v11}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 329
    .line 330
    .line 331
    :cond_8
    new-instance v5, Landroid/widget/FrameLayout;

    .line 332
    .line 333
    invoke-direct {v5, v2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 334
    .line 335
    .line 336
    new-instance v2, Landroid/widget/FrameLayout$LayoutParams;

    .line 337
    .line 338
    const/4 v11, -0x1

    .line 339
    invoke-direct {v2, v11, v11}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 340
    .line 341
    .line 342
    invoke-virtual {v5, v2}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 343
    .line 344
    .line 345
    invoke-virtual {v0, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object v0

    .line 349
    check-cast v0, Landroid/view/View;

    .line 350
    .line 351
    invoke-virtual {v5, v0}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 352
    .line 353
    .line 354
    invoke-virtual {v9, v7, v6}, Lwyx;->c(II)Lwyx;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    new-instance v9, Lhvp;

    .line 359
    .line 360
    invoke-direct {v9}, Ljava/lang/Object;-><init>()V

    .line 361
    .line 362
    .line 363
    invoke-virtual {v9, v7}, Lhvp;->a(I)V

    .line 364
    .line 365
    .line 366
    iput-object v5, v9, Lhvp;->a:Landroid/view/View;

    .line 367
    .line 368
    iget-object v0, v1, Lhpg;->b:Lhwf;

    .line 369
    .line 370
    check-cast v0, Lhpn;

    .line 371
    .line 372
    iget-object v0, v0, Lhpn;->r:Lrbr;

    .line 373
    .line 374
    if-eqz v0, :cond_9

    .line 375
    .line 376
    iget-boolean v0, v0, Lrbr;->d:Z

    .line 377
    .line 378
    if-eqz v0, :cond_9

    .line 379
    .line 380
    iget-object v0, v4, Lrco;->d:Lrqj;

    .line 381
    .line 382
    invoke-virtual {v0}, Lrqj;->a()I

    .line 383
    .line 384
    .line 385
    move-result v0

    .line 386
    if-le v0, v6, :cond_9

    .line 387
    .line 388
    move v7, v6

    .line 389
    :cond_9
    iput-boolean v7, v9, Lhvp;->c:Z

    .line 390
    .line 391
    iget-byte v0, v9, Lhvp;->g:B

    .line 392
    .line 393
    or-int/lit8 v0, v0, 0x2

    .line 394
    .line 395
    int-to-byte v0, v0

    .line 396
    iput-byte v0, v9, Lhvp;->g:B

    .line 397
    .line 398
    invoke-virtual {v9, v3}, Lhvp;->a(I)V

    .line 399
    .line 400
    .line 401
    new-instance v0, Lhpa;

    .line 402
    .line 403
    const/4 v5, 0x4

    .line 404
    move-object v3, v4

    .line 405
    move-object v4, v10

    .line 406
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Lhpg;Lwyx;Lrco;Lacjv;I)V

    .line 407
    .line 408
    .line 409
    iput-object v0, v9, Lhvp;->d:Ljava/lang/Runnable;

    .line 410
    .line 411
    new-instance v0, Lhpa;

    .line 412
    .line 413
    const/4 v5, 0x5

    .line 414
    move-object/from16 v3, p2

    .line 415
    .line 416
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Lhpg;Lwyx;Lrco;Lacjv;I)V

    .line 417
    .line 418
    .line 419
    iput-object v0, v9, Lhvp;->e:Ljava/lang/Runnable;

    .line 420
    .line 421
    new-instance v0, Lght;

    .line 422
    .line 423
    const/16 v2, 0xa

    .line 424
    .line 425
    const/4 v4, 0x0

    .line 426
    invoke-direct {v0, v1, v3, v2, v4}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 427
    .line 428
    .line 429
    iput-object v0, v9, Lhvp;->f:Ljava/util/function/Consumer;

    .line 430
    .line 431
    iget-byte v0, v9, Lhvp;->g:B

    .line 432
    .line 433
    const/4 v1, 0x3

    .line 434
    if-ne v0, v1, :cond_a

    .line 435
    .line 436
    iget-object v11, v9, Lhvp;->a:Landroid/view/View;

    .line 437
    .line 438
    if-eqz v11, :cond_a

    .line 439
    .line 440
    new-instance v10, Lhvr;

    .line 441
    .line 442
    iget v12, v9, Lhvp;->b:I

    .line 443
    .line 444
    iget-boolean v13, v9, Lhvp;->c:Z

    .line 445
    .line 446
    iget-object v14, v9, Lhvp;->d:Ljava/lang/Runnable;

    .line 447
    .line 448
    iget-object v15, v9, Lhvp;->e:Ljava/lang/Runnable;

    .line 449
    .line 450
    iget-object v0, v9, Lhvp;->f:Ljava/util/function/Consumer;

    .line 451
    .line 452
    move-object/from16 v16, v0

    .line 453
    .line 454
    invoke-direct/range {v10 .. v16}, Lhvr;-><init>(Landroid/view/View;IZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V

    .line 455
    .line 456
    .line 457
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 458
    .line 459
    .line 460
    move-result-object v0

    .line 461
    new-instance v1, Lhvs;

    .line 462
    .line 463
    invoke-direct {v1, v10}, Lhvs;-><init>(Lhvr;)V

    .line 464
    .line 465
    .line 466
    const-string v2, "PreemptiveFixedCandidateNotification.notify->NotificationCenter.notify"

    .line 467
    .line 468
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 469
    .line 470
    .line 471
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 472
    .line 473
    .line 474
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 475
    .line 476
    .line 477
    move-object v4, v3

    .line 478
    goto/16 :goto_3

    .line 479
    .line 480
    :catchall_0
    move-exception v0

    .line 481
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 482
    .line 483
    .line 484
    throw v0

    .line 485
    :cond_a
    new-instance v0, Ljava/lang/StringBuilder;

    .line 486
    .line 487
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 488
    .line 489
    .line 490
    iget-object v1, v9, Lhvp;->a:Landroid/view/View;

    .line 491
    .line 492
    if-nez v1, :cond_b

    .line 493
    .line 494
    const-string v1, " candidateView"

    .line 495
    .line 496
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 497
    .line 498
    .line 499
    :cond_b
    iget-byte v1, v9, Lhvp;->g:B

    .line 500
    .line 501
    and-int/2addr v1, v6

    .line 502
    if-nez v1, :cond_c

    .line 503
    .line 504
    const-string v1, " shrinkableViewId"

    .line 505
    .line 506
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 507
    .line 508
    .line 509
    :cond_c
    iget-byte v1, v9, Lhvp;->g:B

    .line 510
    .line 511
    and-int/lit8 v1, v1, 0x2

    .line 512
    .line 513
    if-nez v1, :cond_d

    .line 514
    .line 515
    const-string v1, " replaceEmojiGroup"

    .line 516
    .line 517
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 518
    .line 519
    .line 520
    :cond_d
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 521
    .line 522
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 523
    .line 524
    .line 525
    move-result-object v0

    .line 526
    const-string v2, "Missing required properties:"

    .line 527
    .line 528
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 529
    .line 530
    .line 531
    move-result-object v0

    .line 532
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    throw v1

    .line 536
    :cond_e
    move-object v3, v4

    .line 537
    move-object v4, v10

    .line 538
    invoke-virtual {v1}, Lhpg;->a()V

    .line 539
    .line 540
    .line 541
    sget-object v2, Lrbk;->a:Ljava/util/Set;

    .line 542
    .line 543
    new-instance v10, Lrbj;

    .line 544
    .line 545
    invoke-direct {v10}, Lrbj;-><init>()V

    .line 546
    .line 547
    .line 548
    sget-object v2, Lrbl;->o:Lrbl;

    .line 549
    .line 550
    invoke-virtual {v10, v2}, Lrbj;->b(Lrbl;)V

    .line 551
    .line 552
    .line 553
    invoke-virtual {v9, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 554
    .line 555
    .line 556
    move-result-object v2

    .line 557
    check-cast v2, Lhpf;

    .line 558
    .line 559
    iget-object v2, v2, Lhpf;->e:Ljava/lang/String;

    .line 560
    .line 561
    invoke-virtual {v10, v2}, Lrbj;->d(Ljava/lang/String;)V

    .line 562
    .line 563
    .line 564
    invoke-virtual {v10}, Lrbj;->c()V

    .line 565
    .line 566
    .line 567
    invoke-virtual {v10, v0}, Lrbj;->e(Ljava/util/List;)V

    .line 568
    .line 569
    .line 570
    new-instance v0, Lss;

    .line 571
    .line 572
    const/4 v5, 0x4

    .line 573
    move-object v2, v9

    .line 574
    invoke-direct/range {v0 .. v5}, Lss;-><init>(Lhpg;Lwyx;Lrco;Lacjv;I)V

    .line 575
    .line 576
    .line 577
    iput-object v0, v10, Lrbj;->b:Lacxh;

    .line 578
    .line 579
    new-instance v0, Lss;

    .line 580
    .line 581
    const/4 v5, 0x5

    .line 582
    move-object/from16 v2, p1

    .line 583
    .line 584
    move-object/from16 v3, p2

    .line 585
    .line 586
    invoke-direct/range {v0 .. v5}, Lss;-><init>(Lhpg;Lwyx;Lrco;Lacjv;I)V

    .line 587
    .line 588
    .line 589
    move-object v9, v2

    .line 590
    move-object v4, v3

    .line 591
    iput-object v0, v10, Lrbj;->d:Lacxh;

    .line 592
    .line 593
    new-instance v0, Lqm;

    .line 594
    .line 595
    const/16 v2, 0xb

    .line 596
    .line 597
    invoke-direct {v0, v1, v4, v2}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 598
    .line 599
    .line 600
    iput-object v0, v10, Lrbj;->c:Lacxh;

    .line 601
    .line 602
    new-instance v0, Lqm;

    .line 603
    .line 604
    const/16 v2, 0xc

    .line 605
    .line 606
    invoke-direct {v0, v1, v9, v2}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 607
    .line 608
    .line 609
    iput-object v0, v10, Lrbj;->e:Lacxh;

    .line 610
    .line 611
    new-instance v0, Lqm;

    .line 612
    .line 613
    const/16 v2, 0xd

    .line 614
    .line 615
    invoke-direct {v0, v1, v9, v2}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 616
    .line 617
    .line 618
    iput-object v0, v10, Lrbj;->f:Lacxh;

    .line 619
    .line 620
    invoke-virtual {v10}, Lrbj;->a()Lrbk;

    .line 621
    .line 622
    .line 623
    move-result-object v0

    .line 624
    iput-object v0, v1, Lhpg;->d:Lrbk;

    .line 625
    .line 626
    iget-object v0, v1, Lhpg;->d:Lrbk;

    .line 627
    .line 628
    sget-object v1, Lpvy;->c:Lpvy;

    .line 629
    .line 630
    invoke-static {v0, v1}, Lrbg;->a(Lrbk;Lpvy;)V

    .line 631
    .line 632
    .line 633
    goto :goto_3

    .line 634
    :cond_f
    goto/16 :goto_1

    .line 635
    .line 636
    :cond_10
    move-object/from16 v4, p2

    .line 637
    .line 638
    sget-object v0, Lhpg;->a:Lxhg;

    .line 639
    .line 640
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 641
    .line 642
    .line 643
    move-result-object v0

    .line 644
    check-cast v0, Lxhd;

    .line 645
    .line 646
    const/16 v1, 0x6a

    .line 647
    .line 648
    const-string v2, "JarvisChipsController.java"

    .line 649
    .line 650
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/JarvisChipsController"

    .line 651
    .line 652
    const-string v5, "showChips"

    .line 653
    .line 654
    invoke-interface {v0, v3, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 655
    .line 656
    .line 657
    move-result-object v0

    .line 658
    check-cast v0, Lxhd;

    .line 659
    .line 660
    const-string v1, "Chips %s are already shown"

    .line 661
    .line 662
    invoke-interface {v0, v1, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 663
    .line 664
    .line 665
    :goto_3
    iput-object v4, v8, Lhqg;->b:Lrco;

    .line 666
    .line 667
    goto :goto_4

    .line 668
    :cond_11
    move v6, v7

    .line 669
    :goto_4
    return v6
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final w()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhqg;->b()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic x(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
