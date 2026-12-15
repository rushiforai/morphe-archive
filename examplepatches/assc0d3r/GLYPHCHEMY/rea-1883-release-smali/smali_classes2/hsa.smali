.class public final Lhsa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhtq;
.implements Lojl;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public A:Landroid/view/View;

.field public B:Landroid/view/View;

.field public final C:Landroid/view/ViewOutlineProvider;

.field public D:Z

.field public E:Z

.field public final F:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public G:I

.field public H:Ljz;

.field public final I:Ljz;

.field public final J:Lpqu;

.field private final K:Lmrd;

.field private final L:Lhrx;

.field private final M:Lj$/util/Optional;

.field private final N:Ljava/util/function/Supplier;

.field public b:Lhwf;

.field public c:Landroid/support/v7/widget/RecyclerView;

.field public d:Lhrf;

.field public e:Landroid/support/v7/widget/RecyclerView;

.field public f:Lhtt;

.field public final g:Lhry;

.field public h:Landroid/view/View;

.field public i:Landroid/view/View;

.field public j:Landroid/view/View;

.field public k:Landroid/view/View;

.field public l:Lhrw;

.field public m:Lovu;

.field public n:Lhrz;

.field public o:Lovw;

.field public final p:Lqhw;

.field public final q:Landroid/content/Context;

.field public final r:Ljava/lang/Runnable;

.field public s:Lj$/util/Optional;

.field public t:Lrco;

.field public u:Lxty;

.field final v:Ljava/util/concurrent/atomic/AtomicInteger;

.field public w:Lycb;

.field public final x:Landroid/view/View$OnLayoutChangeListener;

.field public y:Lycb;

.field public z:Lhxt;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsPanelInnerController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhsa;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Ljava/lang/Runnable;Lj$/util/Optional;Ljava/util/function/Supplier;Lmrd;Lhrx;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lhrz;->a:Lhrz;

    .line 5
    .line 6
    iput-object v0, p0, Lhsa;->n:Lhrz;

    .line 7
    .line 8
    sget-object v0, Lovw;->a:Lovw;

    .line 9
    .line 10
    iput-object v0, p0, Lhsa;->o:Lovw;

    .line 11
    .line 12
    sget-object v0, Lxtw;->n:Lxtw;

    .line 13
    .line 14
    invoke-static {v0}, Lrco;->t(Lxtw;)Lrco;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Lhsa;->t:Lrco;

    .line 19
    .line 20
    sget-object v0, Lxty;->h:Lxty;

    .line 21
    .line 22
    iput-object v0, p0, Lhsa;->u:Lxty;

    .line 23
    .line 24
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lhsa;->v:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 31
    .line 32
    new-instance v0, Lhrq;

    .line 33
    .line 34
    invoke-direct {v0, p0}, Lhrq;-><init>(Lhsa;)V

    .line 35
    .line 36
    .line 37
    iput-object v0, p0, Lhsa;->I:Ljz;

    .line 38
    .line 39
    new-instance v0, Lfbq;

    .line 40
    .line 41
    const/4 v2, 0x7

    .line 42
    invoke-direct {v0, p0, v2}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lhsa;->x:Landroid/view/View$OnLayoutChangeListener;

    .line 46
    .line 47
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 48
    .line 49
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lhsa;->F:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 53
    .line 54
    iput-object p1, p0, Lhsa;->q:Landroid/content/Context;

    .line 55
    .line 56
    iput-object p2, p0, Lhsa;->p:Lqhw;

    .line 57
    .line 58
    iput-object p7, p0, Lhsa;->L:Lhrx;

    .line 59
    .line 60
    new-instance p7, Lpqu;

    .line 61
    .line 62
    invoke-direct {p7, p2}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    iput-object p7, p0, Lhsa;->J:Lpqu;

    .line 66
    .line 67
    new-instance p2, Lhry;

    .line 68
    .line 69
    invoke-direct {p2, p0}, Lhry;-><init>(Lhsa;)V

    .line 70
    .line 71
    .line 72
    iput-object p2, p0, Lhsa;->g:Lhry;

    .line 73
    .line 74
    iput-object p3, p0, Lhsa;->r:Ljava/lang/Runnable;

    .line 75
    .line 76
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 77
    .line 78
    .line 79
    move-result-object p2

    .line 80
    iput-object p2, p0, Lhsa;->s:Lj$/util/Optional;

    .line 81
    .line 82
    iput-object p4, p0, Lhsa;->M:Lj$/util/Optional;

    .line 83
    .line 84
    iput-object p5, p0, Lhsa;->N:Ljava/util/function/Supplier;

    .line 85
    .line 86
    iput-object p6, p0, Lhsa;->K:Lmrd;

    .line 87
    .line 88
    new-instance p2, Lhrr;

    .line 89
    .line 90
    invoke-direct {p2, p0, p1}, Lhrr;-><init>(Lhsa;Landroid/content/Context;)V

    .line 91
    .line 92
    .line 93
    iput-object p2, p0, Lhsa;->C:Landroid/view/ViewOutlineProvider;

    .line 94
    .line 95
    return-void
.end method

.method private final x(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhsa;->f:Lhtt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0, p0, p1}, Lhtt;->Q(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private static y(Landroid/view/View;Z)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/view/View;->setActivated(Z)V

    .line 2
    .line 3
    .line 4
    invoke-static {p0, p1}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lhsa;->N:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/view/View;

    .line 8
    .line 9
    return-object p0
.end method

.method public final b()Lovu;
    .locals 0

    .line 1
    iget-object p0, p0, Lhsa;->f:Lhtt;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lhtt;->l:Lovu;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    if-nez p0, :cond_1

    .line 10
    .line 11
    sget-object p0, Lovu;->e:Lovu;

    .line 12
    .line 13
    :cond_1
    return-object p0
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhsa;->d:Lhrf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lhsa;->v:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 6
    .line 7
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-virtual {v0, v1}, Lhrf;->y(I)Lhpq;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lhsa;->g(Lhpq;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhsa;->r:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lhsa;->g:Lhry;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p0, v0}, Lhry;->e(Z)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final synthetic e(ILovd;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lovw;)V
    .locals 2

    .line 1
    iget v0, p0, Lhsa;->G:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    iput-object p1, p0, Lhsa;->o:Lovw;

    .line 7
    .line 8
    sget-object p1, Lhrz;->d:Lhrz;

    .line 9
    .line 10
    invoke-virtual {p0, v0, p1}, Lhsa;->w(ILhrz;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final g(Lhpq;)V
    .locals 12

    .line 1
    iget-object v0, p0, Lhsa;->b:Lhwf;

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    invoke-interface {v0}, Lhwf;->F()Ljava/lang/CharSequence;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    move v1, v3

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move v1, v2

    .line 16
    :goto_0
    iget-object v4, p1, Lhpq;->e:Ljava/lang/CharSequence;

    .line 17
    .line 18
    if-nez v4, :cond_1

    .line 19
    .line 20
    iget-object v4, p1, Lhpq;->c:Ljava/lang/String;

    .line 21
    .line 22
    :cond_1
    iget-object v5, p1, Lhpq;->g:Lovu;

    .line 23
    .line 24
    sget-object v6, Lovu;->l:Lovu;

    .line 25
    .line 26
    const/4 v7, 0x2

    .line 27
    if-ne v5, v6, :cond_2

    .line 28
    .line 29
    iget-object v4, p1, Lhpq;->d:Lj$/util/Optional;

    .line 30
    .line 31
    new-instance v5, Lhnv;

    .line 32
    .line 33
    invoke-direct {v5, v0, p1, v7}, Lhnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    if-ne v3, v6, :cond_3

    .line 41
    .line 42
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    iget-object v4, v5, Lhnv;->a:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v5, v5, Lhnv;->b:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v5, Lhpq;

    .line 50
    .line 51
    iget-object v6, v5, Lhpq;->a:Ljava/lang/String;

    .line 52
    .line 53
    iget v5, v5, Lhpq;->f:I

    .line 54
    .line 55
    invoke-interface {v4}, Lhwf;->ac()V

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_2
    iget-object v6, p1, Lhpq;->a:Ljava/lang/String;

    .line 60
    .line 61
    iget v8, p1, Lhpq;->f:I

    .line 62
    .line 63
    invoke-interface {v0, v4, v6, v8, v5}, Lhwf;->U(Ljava/lang/CharSequence;Ljava/lang/String;ILovu;)V

    .line 64
    .line 65
    .line 66
    :cond_3
    :goto_1
    iget-object v4, p0, Lhsa;->s:Lj$/util/Optional;

    .line 67
    .line 68
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 69
    .line 70
    .line 71
    move-result v4

    .line 72
    if-eqz v4, :cond_4

    .line 73
    .line 74
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 75
    .line 76
    .line 77
    move-result-wide v4

    .line 78
    iget-object v6, p0, Lhsa;->s:Lj$/util/Optional;

    .line 79
    .line 80
    invoke-virtual {v6}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    check-cast v6, Ljava/lang/Long;

    .line 85
    .line 86
    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    .line 87
    .line 88
    .line 89
    move-result-wide v8

    .line 90
    sub-long/2addr v4, v8

    .line 91
    invoke-static {v4, v5}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    goto :goto_2

    .line 96
    :cond_4
    sget-object v4, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 97
    .line 98
    :goto_2
    iget-object v5, p0, Lhsa;->p:Lqhw;

    .line 99
    .line 100
    sget-object v6, Lhxj;->l:Lhxj;

    .line 101
    .line 102
    iget-object v8, p0, Lhsa;->t:Lrco;

    .line 103
    .line 104
    invoke-static {v8}, Lrco;->w(Lrco;)Lxtw;

    .line 105
    .line 106
    .line 107
    move-result-object v8

    .line 108
    const/16 v9, 0x8

    .line 109
    .line 110
    new-array v9, v9, [Ljava/lang/Object;

    .line 111
    .line 112
    aput-object v8, v9, v2

    .line 113
    .line 114
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 115
    .line 116
    .line 117
    move-result-object v2

    .line 118
    aput-object v2, v9, v7

    .line 119
    .line 120
    iget-object v2, p1, Lhpq;->c:Ljava/lang/String;

    .line 121
    .line 122
    iget-object v8, p1, Lhpq;->a:Ljava/lang/String;

    .line 123
    .line 124
    iget v10, p1, Lhpq;->f:I

    .line 125
    .line 126
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 127
    .line 128
    .line 129
    move-result-object v10

    .line 130
    const/4 v11, 0x5

    .line 131
    aput-object v10, v9, v11

    .line 132
    .line 133
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    sget-object v10, Lxty;->h:Lxty;

    .line 138
    .line 139
    aput-object v10, v9, v3

    .line 140
    .line 141
    const/4 v10, 0x3

    .line 142
    aput-object v2, v9, v10

    .line 143
    .line 144
    const/4 v2, 0x4

    .line 145
    aput-object v8, v9, v2

    .line 146
    .line 147
    const/4 v2, 0x6

    .line 148
    aput-object v1, v9, v2

    .line 149
    .line 150
    const/4 v1, 0x7

    .line 151
    aput-object v4, v9, v1

    .line 152
    .line 153
    invoke-interface {v5, v6, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    iget v1, p0, Lhsa;->G:I

    .line 157
    .line 158
    if-ne v1, v7, :cond_5

    .line 159
    .line 160
    sget-object v1, Lipt;->f:Lipt;

    .line 161
    .line 162
    goto :goto_3

    .line 163
    :cond_5
    sget-object v1, Lipt;->e:Lipt;

    .line 164
    .line 165
    :goto_3
    new-instance v2, Lfqu;

    .line 166
    .line 167
    const/16 v4, 0x10

    .line 168
    .line 169
    const/4 v5, 0x0

    .line 170
    invoke-direct {v2, p1, v1, v4, v5}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 171
    .line 172
    .line 173
    invoke-static {v2}, Lipw;->c(Ljava/util/function/Function;)V

    .line 174
    .line 175
    .line 176
    iget-object p1, p0, Lhsa;->d:Lhrf;

    .line 177
    .line 178
    if-eqz p1, :cond_6

    .line 179
    .line 180
    invoke-virtual {p1}, Lhrf;->gJ()I

    .line 181
    .line 182
    .line 183
    move-result v3

    .line 184
    :cond_6
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    iget-object v1, p0, Lhsa;->t:Lrco;

    .line 189
    .line 190
    invoke-static {p1, v1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 191
    .line 192
    .line 193
    move-result-object p1

    .line 194
    iget-object v1, p0, Lhsa;->M:Lj$/util/Optional;

    .line 195
    .line 196
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 197
    .line 198
    .line 199
    const/16 v1, -0x27c7

    .line 200
    .line 201
    invoke-static {v1, p1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    invoke-interface {v0, p1}, Lhwf;->P(Lojj;)V

    .line 206
    .line 207
    .line 208
    iget-object p0, p0, Lhsa;->r:Ljava/lang/Runnable;

    .line 209
    .line 210
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 211
    .line 212
    .line 213
    :cond_7
    return-void
.end method

.method final h(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lhsa;->v:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 4
    .line 5
    .line 6
    new-instance p0, Lgcd;

    .line 7
    .line 8
    const/4 v0, 0x3

    .line 9
    invoke-direct {p0, p1, v0}, Lgcd;-><init>(II)V

    .line 10
    .line 11
    .line 12
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final i(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lhsa;->g:Lhry;

    .line 2
    .line 3
    iget-object p0, p0, Lhry;->e:Landroid/view/View;

    .line 4
    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    const v0, 0x7f140535

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    const v0, 0x7f140545

    .line 26
    .line 27
    .line 28
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    :goto_0
    invoke-static {p0, p1}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method public final j(I)V
    .locals 3

    .line 1
    iget-object v0, p0, Lhsa;->i:Landroid/view/View;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const v1, 0x7f0b0767

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    :goto_0
    if-eqz v0, :cond_2

    .line 15
    .line 16
    invoke-static {v0, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 17
    .line 18
    .line 19
    const v1, 0x7f0b0768

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    if-nez p1, :cond_2

    .line 27
    .line 28
    if-eqz v1, :cond_2

    .line 29
    .line 30
    invoke-virtual {v1}, Landroid/view/View;->hasOnClickListeners()Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-nez p1, :cond_1

    .line 35
    .line 36
    const/4 p1, 0x1

    .line 37
    invoke-virtual {v1, p1}, Landroid/view/View;->setActivated(Z)V

    .line 38
    .line 39
    .line 40
    new-instance p1, Lhrb;

    .line 41
    .line 42
    const/4 v2, 0x4

    .line 43
    invoke-direct {p1, p0, v0, v2}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v1, p1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 47
    .line 48
    .line 49
    :cond_1
    iget-object p0, p0, Lhsa;->K:Lmrd;

    .line 50
    .line 51
    invoke-interface {p0, v1}, Lmrd;->l(Landroid/view/View;)V

    .line 52
    .line 53
    .line 54
    :cond_2
    return-void
.end method

.method public final k()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhsa;->i:Landroid/view/View;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const v1, 0x7f0b0767

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    :goto_0
    if-eqz v0, :cond_2

    .line 15
    .line 16
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    const/4 v1, 0x0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    const/4 v0, 0x1

    .line 24
    goto :goto_1

    .line 25
    :cond_1
    const/16 v0, 0x8

    .line 26
    .line 27
    move v2, v1

    .line 28
    move v1, v0

    .line 29
    move v0, v2

    .line 30
    :goto_1
    invoke-virtual {p0, v1}, Lhsa;->j(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, v0}, Lhsa;->i(Z)V

    .line 34
    .line 35
    .line 36
    :cond_2
    return-void
.end method

.method public final l()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lhsa;->A:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lhsa;->p(Landroid/support/v7/widget/RecyclerView;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-static {v1, v2}, Lhsa;->y(Landroid/view/View;Z)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object v1, p0, Lhsa;->B:Landroid/view/View;

    .line 17
    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lhsa;->s(Landroid/support/v7/widget/RecyclerView;)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    invoke-static {v1, p0}, Lhsa;->y(Landroid/view/View;Z)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 7

    .line 1
    invoke-virtual {p0}, Lhsa;->o()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_a

    .line 7
    .line 8
    iget-object p1, p1, Lojj;->b:[Lqey;

    .line 9
    .line 10
    if-eqz p1, :cond_a

    .line 11
    .line 12
    array-length v0, p1

    .line 13
    if-lez v0, :cond_a

    .line 14
    .line 15
    aget-object p1, p1, v1

    .line 16
    .line 17
    iget v0, p1, Lqey;->c:I

    .line 18
    .line 19
    const/16 v2, -0x27e0

    .line 20
    .line 21
    const/4 v3, 0x2

    .line 22
    const/4 v4, 0x1

    .line 23
    if-eq v0, v2, :cond_8

    .line 24
    .line 25
    const/16 v2, -0x27ba

    .line 26
    .line 27
    if-eq v0, v2, :cond_4

    .line 28
    .line 29
    const/16 p1, -0x27b8

    .line 30
    .line 31
    if-eq v0, p1, :cond_2

    .line 32
    .line 33
    const/16 p1, -0x27da

    .line 34
    .line 35
    if-eq v0, p1, :cond_1

    .line 36
    .line 37
    const/16 p1, -0x27d9

    .line 38
    .line 39
    if-ne v0, p1, :cond_a

    .line 40
    .line 41
    iget-object p1, p0, Lhsa;->v:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 42
    .line 43
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    iget-object v0, p0, Lhsa;->d:Lhrf;

    .line 48
    .line 49
    if-eqz v0, :cond_0

    .line 50
    .line 51
    invoke-virtual {v0}, Lhrf;->gJ()I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    :cond_0
    if-le v1, v4, :cond_9

    .line 56
    .line 57
    add-int/lit8 v1, v1, -0x1

    .line 58
    .line 59
    add-int/lit8 v0, p1, 0x1

    .line 60
    .line 61
    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-eq p1, v0, :cond_9

    .line 66
    .line 67
    invoke-virtual {p0, v0}, Lhsa;->h(I)V

    .line 68
    .line 69
    .line 70
    iget-object p0, p0, Lhsa;->c:Landroid/support/v7/widget/RecyclerView;

    .line 71
    .line 72
    if-eqz p0, :cond_9

    .line 73
    .line 74
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_0

    .line 78
    .line 79
    :cond_1
    iget-object p1, p0, Lhsa;->v:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 80
    .line 81
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    add-int/lit8 v0, p1, -0x1

    .line 86
    .line 87
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-eq p1, v0, :cond_9

    .line 92
    .line 93
    invoke-virtual {p0, v0}, Lhsa;->h(I)V

    .line 94
    .line 95
    .line 96
    iget-object p0, p0, Lhsa;->c:Landroid/support/v7/widget/RecyclerView;

    .line 97
    .line 98
    if-eqz p0, :cond_9

    .line 99
    .line 100
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 101
    .line 102
    .line 103
    goto/16 :goto_0

    .line 104
    .line 105
    :cond_2
    iget-object p1, p0, Lhsa;->b:Lhwf;

    .line 106
    .line 107
    if-eqz p1, :cond_3

    .line 108
    .line 109
    iget-object v0, p0, Lhsa;->t:Lrco;

    .line 110
    .line 111
    invoke-static {v0}, Lrco;->w(Lrco;)Lxtw;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    const/4 v2, 0x0

    .line 116
    invoke-interface {p1, v0, v2}, Lhwf;->ab(Lxtw;Lovu;)Z

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    if-eqz p1, :cond_3

    .line 121
    .line 122
    new-instance p1, Lhro;

    .line 123
    .line 124
    const/4 v0, 0x3

    .line 125
    invoke-direct {p1, v0}, Lhro;-><init>(I)V

    .line 126
    .line 127
    .line 128
    invoke-static {p1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 129
    .line 130
    .line 131
    iget-object p1, p0, Lhsa;->p:Lqhw;

    .line 132
    .line 133
    sget-object v2, Lhxj;->c:Lhxj;

    .line 134
    .line 135
    iget-object v5, p0, Lhsa;->t:Lrco;

    .line 136
    .line 137
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    new-array v0, v0, [Ljava/lang/Object;

    .line 142
    .line 143
    aput-object v5, v0, v1

    .line 144
    .line 145
    sget-object v1, Lxty;->i:Lxty;

    .line 146
    .line 147
    aput-object v1, v0, v4

    .line 148
    .line 149
    aput-object v6, v0, v3

    .line 150
    .line 151
    invoke-interface {p1, v2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    :cond_3
    iget-object p0, p0, Lhsa;->d:Lhrf;

    .line 155
    .line 156
    if-eqz p0, :cond_9

    .line 157
    .line 158
    invoke-virtual {p0}, Lhrf;->C()V

    .line 159
    .line 160
    .line 161
    goto :goto_0

    .line 162
    :cond_4
    if-eqz p1, :cond_5

    .line 163
    .line 164
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 165
    .line 166
    if-eqz p1, :cond_5

    .line 167
    .line 168
    check-cast p1, Ljava/lang/Integer;

    .line 169
    .line 170
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 171
    .line 172
    .line 173
    move-result v1

    .line 174
    :cond_5
    if-gez v1, :cond_6

    .line 175
    .line 176
    iget-object p1, p0, Lhsa;->v:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 177
    .line 178
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 179
    .line 180
    .line 181
    move-result v1

    .line 182
    :cond_6
    iget-object p1, p0, Lhsa;->d:Lhrf;

    .line 183
    .line 184
    if-eqz p1, :cond_9

    .line 185
    .line 186
    iget-object p0, p0, Lhsa;->c:Landroid/support/v7/widget/RecyclerView;

    .line 187
    .line 188
    if-eqz p0, :cond_9

    .line 189
    .line 190
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    iget-object v0, p1, Lhrf;->f:Ljava/util/List;

    .line 195
    .line 196
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 197
    .line 198
    .line 199
    move-result v2

    .line 200
    if-lt v1, v2, :cond_7

    .line 201
    .line 202
    sget-object p0, Lhrf;->a:Lxhg;

    .line 203
    .line 204
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    check-cast p0, Lxhd;

    .line 209
    .line 210
    const/16 p1, 0x1ea

    .line 211
    .line 212
    const-string v2, "WritingToolsItemAdapter.java"

    .line 213
    .line 214
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsItemAdapter"

    .line 215
    .line 216
    const-string v5, "selectItem"

    .line 217
    .line 218
    invoke-interface {p0, v3, v5, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 219
    .line 220
    .line 221
    move-result-object p0

    .line 222
    check-cast p0, Lxhd;

    .line 223
    .line 224
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 225
    .line 226
    .line 227
    move-result p1

    .line 228
    const-string v0, "Invalid index: %s (size: %s)"

    .line 229
    .line 230
    invoke-interface {p0, v0, v1, p1}, Lxhd;->z(Ljava/lang/String;II)V

    .line 231
    .line 232
    .line 233
    goto :goto_0

    .line 234
    :cond_7
    instance-of v2, p0, Lhre;

    .line 235
    .line 236
    if-eqz v2, :cond_9

    .line 237
    .line 238
    check-cast p0, Lhre;

    .line 239
    .line 240
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    instance-of v1, v0, Lhpq;

    .line 245
    .line 246
    if-eqz v1, :cond_9

    .line 247
    .line 248
    check-cast v0, Lhpq;

    .line 249
    .line 250
    invoke-virtual {p1, p0, v0}, Lhrf;->D(Lhre;Lhpq;)V

    .line 251
    .line 252
    .line 253
    goto :goto_0

    .line 254
    :cond_8
    iget p1, p0, Lhsa;->G:I

    .line 255
    .line 256
    if-ne p1, v3, :cond_a

    .line 257
    .line 258
    invoke-virtual {p0}, Lhsa;->k()V

    .line 259
    .line 260
    .line 261
    :cond_9
    :goto_0
    move v1, v4

    .line 262
    :cond_a
    return v1
.end method

.method public final n()V
    .locals 12

    .line 1
    iget v0, p0, Lhsa;->G:I

    .line 2
    .line 3
    iget-object v1, p0, Lhsa;->n:Lhrz;

    .line 4
    .line 5
    if-eqz v0, :cond_11

    .line 6
    .line 7
    invoke-virtual {v1}, Lhrz;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x4

    .line 12
    const/4 v4, 0x3

    .line 13
    const/4 v5, 0x2

    .line 14
    const/4 v6, 0x1

    .line 15
    if-eq v2, v6, :cond_1

    .line 16
    .line 17
    if-eq v2, v5, :cond_0

    .line 18
    .line 19
    if-ne v2, v4, :cond_2

    .line 20
    .line 21
    new-instance v2, Lhro;

    .line 22
    .line 23
    const/4 v7, 0x6

    .line 24
    invoke-direct {v2, v7}, Lhro;-><init>(I)V

    .line 25
    .line 26
    .line 27
    invoke-static {v2}, Lipw;->c(Ljava/util/function/Function;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    new-instance v2, Lhro;

    .line 32
    .line 33
    const/4 v7, 0x5

    .line 34
    invoke-direct {v2, v7}, Lhro;-><init>(I)V

    .line 35
    .line 36
    .line 37
    invoke-static {v2}, Lipw;->c(Ljava/util/function/Function;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    new-instance v2, Lhro;

    .line 42
    .line 43
    invoke-direct {v2, v3}, Lhro;-><init>(I)V

    .line 44
    .line 45
    .line 46
    invoke-static {v2}, Lipw;->c(Ljava/util/function/Function;)V

    .line 47
    .line 48
    .line 49
    :cond_2
    :goto_0
    iget v2, p0, Lhsa;->G:I

    .line 50
    .line 51
    const/4 v7, 0x0

    .line 52
    if-ne v2, v4, :cond_3

    .line 53
    .line 54
    move v2, v6

    .line 55
    goto :goto_1

    .line 56
    :cond_3
    move v2, v7

    .line 57
    :goto_1
    if-eqz v2, :cond_4

    .line 58
    .line 59
    iget-object v8, p0, Lhsa;->k:Landroid/view/View;

    .line 60
    .line 61
    if-eqz v8, :cond_4

    .line 62
    .line 63
    iget-boolean v9, p0, Lhsa;->D:Z

    .line 64
    .line 65
    if-nez v9, :cond_4

    .line 66
    .line 67
    iget-boolean v9, p0, Lhsa;->E:Z

    .line 68
    .line 69
    invoke-static {v8, v9}, Lfhf;->bL(Landroid/view/View;Z)V

    .line 70
    .line 71
    .line 72
    :cond_4
    iget-object v8, p0, Lhsa;->k:Landroid/view/View;

    .line 73
    .line 74
    const/16 v9, 0x8

    .line 75
    .line 76
    if-eq v6, v2, :cond_5

    .line 77
    .line 78
    move v10, v9

    .line 79
    goto :goto_2

    .line 80
    :cond_5
    move v10, v7

    .line 81
    :goto_2
    invoke-static {v8, v10}, Lhpo;->d(Landroid/view/View;I)V

    .line 82
    .line 83
    .line 84
    iget-object v8, p0, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 85
    .line 86
    if-eq v6, v2, :cond_6

    .line 87
    .line 88
    move v2, v7

    .line 89
    goto :goto_3

    .line 90
    :cond_6
    move v2, v9

    .line 91
    :goto_3
    invoke-static {v8, v2}, Lhpo;->d(Landroid/view/View;I)V

    .line 92
    .line 93
    .line 94
    iget-object v8, p0, Lhsa;->c:Landroid/support/v7/widget/RecyclerView;

    .line 95
    .line 96
    invoke-static {v8, v2}, Lhpo;->d(Landroid/view/View;I)V

    .line 97
    .line 98
    .line 99
    iget-object v8, p0, Lhsa;->A:Landroid/view/View;

    .line 100
    .line 101
    invoke-static {v8, v2}, Lhpo;->d(Landroid/view/View;I)V

    .line 102
    .line 103
    .line 104
    iget-object v8, p0, Lhsa;->B:Landroid/view/View;

    .line 105
    .line 106
    invoke-static {v8, v2}, Lhpo;->d(Landroid/view/View;I)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0, v9}, Lhsa;->j(I)V

    .line 110
    .line 111
    .line 112
    iget-object v2, p0, Lhsa;->d:Lhrf;

    .line 113
    .line 114
    if-eqz v2, :cond_e

    .line 115
    .line 116
    invoke-virtual {v1}, Lhrz;->ordinal()I

    .line 117
    .line 118
    .line 119
    move-result v8

    .line 120
    const v10, 0x7f140542

    .line 121
    .line 122
    .line 123
    const/4 v11, 0x0

    .line 124
    if-eqz v8, :cond_d

    .line 125
    .line 126
    if-eq v8, v6, :cond_d

    .line 127
    .line 128
    if-eq v8, v5, :cond_a

    .line 129
    .line 130
    if-eq v8, v4, :cond_8

    .line 131
    .line 132
    if-ne v8, v3, :cond_e

    .line 133
    .line 134
    iget-boolean v0, p0, Lhsa;->D:Z

    .line 135
    .line 136
    if-eqz v0, :cond_7

    .line 137
    .line 138
    iget-object v0, p0, Lhsa;->L:Lhrx;

    .line 139
    .line 140
    iget-object v3, p0, Lhsa;->q:Landroid/content/Context;

    .line 141
    .line 142
    const v4, 0x7f140541

    .line 143
    .line 144
    .line 145
    invoke-virtual {v3, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v4

    .line 149
    invoke-static {v3}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 150
    .line 151
    .line 152
    move-result-object v3

    .line 153
    const v5, 0x7f0e013b

    .line 154
    .line 155
    .line 156
    invoke-virtual {v3, v5, v11, v7}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 157
    .line 158
    .line 159
    move-result-object v3

    .line 160
    invoke-interface {v0, v4, v11, v3}, Lhrx;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 161
    .line 162
    .line 163
    :cond_7
    sget-object v0, Lhpp;->b:Lhpp;

    .line 164
    .line 165
    invoke-virtual {v2, v0}, Lhrf;->E(Lhpp;)V

    .line 166
    .line 167
    .line 168
    invoke-direct {p0, v7}, Lhsa;->x(Z)V

    .line 169
    .line 170
    .line 171
    goto/16 :goto_5

    .line 172
    .line 173
    :cond_8
    invoke-direct {p0, v6}, Lhsa;->x(Z)V

    .line 174
    .line 175
    .line 176
    iget-object v0, p0, Lhsa;->o:Lovw;

    .line 177
    .line 178
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 179
    .line 180
    .line 181
    move-result-object v3

    .line 182
    invoke-virtual {v2, v1, v0, v3}, Lhrf;->F(Lhrz;Lovw;Lovu;)V

    .line 183
    .line 184
    .line 185
    iget-object v0, p0, Lhsa;->f:Lhtt;

    .line 186
    .line 187
    if-eqz v0, :cond_9

    .line 188
    .line 189
    iget-object v2, p0, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 190
    .line 191
    if-eqz v2, :cond_9

    .line 192
    .line 193
    invoke-virtual {v0, v2, v7}, Lhtt;->P(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 194
    .line 195
    .line 196
    :cond_9
    iget-boolean v0, p0, Lhsa;->D:Z

    .line 197
    .line 198
    if-eqz v0, :cond_e

    .line 199
    .line 200
    iget-object v0, p0, Lhsa;->L:Lhrx;

    .line 201
    .line 202
    iget-object v2, p0, Lhsa;->q:Landroid/content/Context;

    .line 203
    .line 204
    invoke-virtual {v2, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object v2

    .line 208
    invoke-interface {v0, v2, v11, v11}, Lhrx;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 209
    .line 210
    .line 211
    goto :goto_5

    .line 212
    :cond_a
    if-ne v0, v5, :cond_b

    .line 213
    .line 214
    sget-object v0, Lhpp;->c:Lhpp;

    .line 215
    .line 216
    goto :goto_4

    .line 217
    :cond_b
    sget-object v0, Lhpp;->a:Lhpp;

    .line 218
    .line 219
    :goto_4
    invoke-virtual {v2, v0}, Lhrf;->E(Lhpp;)V

    .line 220
    .line 221
    .line 222
    iget-object v0, p0, Lhsa;->f:Lhtt;

    .line 223
    .line 224
    if-eqz v0, :cond_c

    .line 225
    .line 226
    iget-object v2, p0, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 227
    .line 228
    if-eqz v2, :cond_c

    .line 229
    .line 230
    invoke-virtual {v0, v2, v7}, Lhtt;->P(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 231
    .line 232
    .line 233
    :cond_c
    invoke-direct {p0, v6}, Lhsa;->x(Z)V

    .line 234
    .line 235
    .line 236
    iget-boolean v0, p0, Lhsa;->D:Z

    .line 237
    .line 238
    if-eqz v0, :cond_e

    .line 239
    .line 240
    iget-object v0, p0, Lhsa;->L:Lhrx;

    .line 241
    .line 242
    iget-object v2, p0, Lhsa;->q:Landroid/content/Context;

    .line 243
    .line 244
    invoke-virtual {v2, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object v3

    .line 248
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 249
    .line 250
    .line 251
    move-result-object v2

    .line 252
    const v4, 0x7f0e0684

    .line 253
    .line 254
    .line 255
    invoke-virtual {v2, v4, v11, v7}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 256
    .line 257
    .line 258
    move-result-object v2

    .line 259
    invoke-interface {v0, v3, v2, v11}, Lhrx;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 260
    .line 261
    .line 262
    goto :goto_5

    .line 263
    :cond_d
    invoke-direct {p0, v6}, Lhsa;->x(Z)V

    .line 264
    .line 265
    .line 266
    iget-object v0, p0, Lhsa;->o:Lovw;

    .line 267
    .line 268
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 269
    .line 270
    .line 271
    move-result-object v3

    .line 272
    invoke-virtual {v2, v1, v0, v3}, Lhrf;->F(Lhrz;Lovw;Lovu;)V

    .line 273
    .line 274
    .line 275
    iget-boolean v0, p0, Lhsa;->D:Z

    .line 276
    .line 277
    if-eqz v0, :cond_e

    .line 278
    .line 279
    iget-object v0, p0, Lhsa;->L:Lhrx;

    .line 280
    .line 281
    iget-object v2, p0, Lhsa;->q:Landroid/content/Context;

    .line 282
    .line 283
    invoke-virtual {v2, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 284
    .line 285
    .line 286
    move-result-object v2

    .line 287
    invoke-interface {v0, v2, v11, v11}, Lhrx;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 288
    .line 289
    .line 290
    :cond_e
    :goto_5
    invoke-virtual {p0}, Lhsa;->l()V

    .line 291
    .line 292
    .line 293
    iget-object v0, p0, Lhsa;->g:Lhry;

    .line 294
    .line 295
    sget-object v2, Lhrz;->c:Lhrz;

    .line 296
    .line 297
    if-eq v1, v2, :cond_f

    .line 298
    .line 299
    move v7, v9

    .line 300
    :cond_f
    invoke-virtual {v0, v7}, Lhry;->f(I)V

    .line 301
    .line 302
    .line 303
    iget-object v0, p0, Lhsa;->h:Landroid/view/View;

    .line 304
    .line 305
    if-eqz v0, :cond_10

    .line 306
    .line 307
    invoke-virtual {v0}, Landroid/view/View;->requestLayout()V

    .line 308
    .line 309
    .line 310
    :cond_10
    iget-object p0, p0, Lhsa;->i:Landroid/view/View;

    .line 311
    .line 312
    if-eqz p0, :cond_11

    .line 313
    .line 314
    invoke-virtual {p0}, Landroid/view/View;->requestLayout()V

    .line 315
    .line 316
    .line 317
    :cond_11
    return-void
.end method

.method final o()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhsa;->b:Lhwf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final p(Landroid/support/v7/widget/RecyclerView;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lhsa;->n:Lhrz;

    .line 2
    .line 3
    sget-object v0, Lhrz;->e:Lhrz;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->computeHorizontalScrollOffset()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-lez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final q()Z
    .locals 13

    .line 1
    iget-object v0, p0, Lhsa;->b:Lhwf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    iget-object v2, p0, Lhsa;->f:Lhtt;

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    iget-object v2, v2, Lhtt;->m:Lovu;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    move-object v2, v3

    .line 15
    :goto_0
    if-nez v2, :cond_1

    .line 16
    .line 17
    sget-object v2, Lovu;->e:Lovu;

    .line 18
    .line 19
    :cond_1
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 20
    .line 21
    .line 22
    move-result-object v9

    .line 23
    iget-object v4, p0, Lhsa;->p:Lqhw;

    .line 24
    .line 25
    sget-object v5, Lhxj;->c:Lhxj;

    .line 26
    .line 27
    iget-object v6, p0, Lhsa;->t:Lrco;

    .line 28
    .line 29
    iget-object v7, p0, Lhsa;->u:Lxty;

    .line 30
    .line 31
    const/4 v8, 0x3

    .line 32
    new-array v8, v8, [Ljava/lang/Object;

    .line 33
    .line 34
    aput-object v6, v8, v1

    .line 35
    .line 36
    const/4 v12, 0x1

    .line 37
    aput-object v7, v8, v12

    .line 38
    .line 39
    const/4 v6, 0x2

    .line 40
    aput-object v9, v8, v6

    .line 41
    .line 42
    invoke-interface {v4, v5, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    iget-object v5, p0, Lhsa;->w:Lycb;

    .line 46
    .line 47
    if-eqz v5, :cond_2

    .line 48
    .line 49
    if-eq v9, v2, :cond_2

    .line 50
    .line 51
    invoke-interface {v5, v1}, Lycb;->cancel(Z)Z

    .line 52
    .line 53
    .line 54
    :cond_2
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    sget-object v5, Lhwk;->B:Lomh;

    .line 59
    .line 60
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v5

    .line 64
    check-cast v5, Ljava/lang/Boolean;

    .line 65
    .line 66
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 67
    .line 68
    .line 69
    move-result v5

    .line 70
    if-eqz v5, :cond_3

    .line 71
    .line 72
    new-instance v3, Lhru;

    .line 73
    .line 74
    invoke-direct {v3, p0, v2}, Lhru;-><init>(Lhsa;Lovu;)V

    .line 75
    .line 76
    .line 77
    :cond_3
    sget-object v2, Lhxk;->a:Lhxk;

    .line 78
    .line 79
    invoke-interface {v4, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 80
    .line 81
    .line 82
    move-result-object v10

    .line 83
    iget-object v2, p0, Lhsa;->F:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 84
    .line 85
    invoke-virtual {v2, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 86
    .line 87
    .line 88
    iget-object v2, p0, Lhsa;->t:Lrco;

    .line 89
    .line 90
    invoke-interface {v0, v9, v2, v3}, Lhwf;->D(Lovu;Lrco;Lote;)Lycb;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    iput-object v2, p0, Lhsa;->w:Lycb;

    .line 95
    .line 96
    invoke-interface {v0}, Lhwf;->F()Ljava/lang/CharSequence;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    iget-object v3, p0, Lhsa;->z:Lhxt;

    .line 101
    .line 102
    if-eqz v3, :cond_4

    .line 103
    .line 104
    const/4 v4, 0x0

    .line 105
    invoke-virtual {v3, v4}, Lhxt;->ae(F)V

    .line 106
    .line 107
    .line 108
    iget-object v3, p0, Lhsa;->z:Lhxt;

    .line 109
    .line 110
    iput v1, v3, Lhxt;->s:I

    .line 111
    .line 112
    :cond_4
    invoke-interface {v0}, Lhwf;->E()Ljava/lang/CharSequence;

    .line 113
    .line 114
    .line 115
    move-result-object v7

    .line 116
    sget-object v0, Lnqi;->b:Lnqi;

    .line 117
    .line 118
    new-instance v1, Lhmm;

    .line 119
    .line 120
    const/16 v3, 0xc

    .line 121
    .line 122
    invoke-direct {v1, p0, v2, v3}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 123
    .line 124
    .line 125
    const-wide/16 v3, 0x32

    .line 126
    .line 127
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 128
    .line 129
    invoke-interface {v0, v1, v3, v4, v5}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 130
    .line 131
    .line 132
    move-result-object v6

    .line 133
    new-instance v4, Lhrv;

    .line 134
    .line 135
    const/4 v11, 0x0

    .line 136
    move-object v5, p0

    .line 137
    invoke-direct/range {v4 .. v11}, Lhrv;-><init>(Lhsa;Lycb;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lovu;Lqib;I)V

    .line 138
    .line 139
    .line 140
    sget-object p0, Lnqi;->a:Lnqi;

    .line 141
    .line 142
    invoke-static {v2, v4, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 143
    .line 144
    .line 145
    const/16 p0, 0x8

    .line 146
    .line 147
    invoke-virtual {v5, p0}, Lhsa;->j(I)V

    .line 148
    .line 149
    .line 150
    move v1, v12

    .line 151
    :cond_5
    return v1
.end method

.method public final r(Lovu;)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhsa;->q()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final s(Landroid/support/v7/widget/RecyclerView;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lhsa;->n:Lhrz;

    .line 2
    .line 3
    sget-object v0, Lhrz;->e:Lhrz;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->computeHorizontalScrollOffset()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->computeHorizontalScrollRange()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->computeHorizontalScrollExtent()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    sub-int/2addr v0, p1

    .line 22
    if-ge p0, v0, :cond_0

    .line 23
    .line 24
    const/4 p0, 0x1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 p0, 0x0

    .line 27
    :goto_0
    return p0
.end method

.method public final t()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lhsa;->d:Lhrf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    sget-object v0, Lhwk;->w:Lomh;

    .line 7
    .line 8
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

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
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Lhsa;->d:Lhrf;

    .line 21
    .line 22
    iget-object p0, p0, Lhsa;->v:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    invoke-virtual {v0, p0}, Lhrf;->y(I)Lhpq;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    if-eqz p0, :cond_1

    .line 33
    .line 34
    iget-object p0, p0, Lhpq;->i:Lhpp;

    .line 35
    .line 36
    sget-object v0, Lhpp;->a:Lhpp;

    .line 37
    .line 38
    if-eq p0, v0, :cond_0

    .line 39
    .line 40
    sget-object v0, Lhpp;->c:Lhpp;

    .line 41
    .line 42
    if-ne p0, v0, :cond_1

    .line 43
    .line 44
    :cond_0
    const/4 v1, 0x1

    .line 45
    :cond_1
    return v1
.end method

.method public final u(I)V
    .locals 3

    .line 1
    sget-object v0, Lhxj;->p:Lhxj;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v1, 0x1

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p1, v1, v2

    .line 12
    .line 13
    iget-object p0, p0, Lhsa;->p:Lqhw;

    .line 14
    .line 15
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final v(I)V
    .locals 3

    .line 1
    sget-object v0, Lhxj;->o:Lhxj;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v1, 0x1

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p1, v1, v2

    .line 12
    .line 13
    iget-object p0, p0, Lhsa;->p:Lqhw;

    .line 14
    .line 15
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final w(ILhrz;)V
    .locals 2

    .line 1
    iget v0, p0, Lhsa;->G:I

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lhsa;->n:Lhrz;

    .line 6
    .line 7
    if-ne p2, v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v1, p0, Lhsa;->m:Lovu;

    .line 14
    .line 15
    if-eq v0, v1, :cond_2

    .line 16
    .line 17
    :cond_0
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iget-object v1, p0, Lhsa;->m:Lovu;

    .line 22
    .line 23
    if-eq v0, v1, :cond_1

    .line 24
    .line 25
    new-instance v0, Lhro;

    .line 26
    .line 27
    const/4 v1, 0x2

    .line 28
    invoke-direct {v0, v1}, Lhro;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 32
    .line 33
    .line 34
    :cond_1
    iput p1, p0, Lhsa;->G:I

    .line 35
    .line 36
    iput-object p2, p0, Lhsa;->n:Lhrz;

    .line 37
    .line 38
    invoke-virtual {p0}, Lhsa;->b()Lovu;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    iput-object p1, p0, Lhsa;->m:Lovu;

    .line 43
    .line 44
    invoke-virtual {p0}, Lhsa;->n()V

    .line 45
    .line 46
    .line 47
    :cond_2
    return-void
.end method
