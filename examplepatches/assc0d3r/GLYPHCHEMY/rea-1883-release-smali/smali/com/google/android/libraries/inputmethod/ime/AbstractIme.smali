.class public abstract Lcom/google/android/libraries/inputmethod/ime/AbstractIme;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lozy;


# static fields
.field private static final a:Lxhg;


# instance fields
.field protected final D:Lqjx;

.field public final E:Landroid/content/Context;

.field protected final F:Lpac;

.field public final G:Lpac;

.field public final H:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

.field protected final I:Lqzm;

.field public J:Landroid/view/inputmethod/EditorInfo;

.field public K:Z

.field public L:Z

.field public M:Z

.field public N:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/ime/AbstractIme"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpac;)V
    .locals 1

    const/4 v0, 0x0

    .line 148
    invoke-direct {p0, p1, p2, p3, v0}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpac;[B)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpac;[B)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->E:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->H:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 7
    .line 8
    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->F:Lpac;

    .line 9
    .line 10
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->fV()Z

    .line 11
    .line 12
    .line 13
    move-result p4

    .line 14
    if-eqz p4, :cond_0

    .line 15
    .line 16
    new-instance p4, Lozn;

    .line 17
    .line 18
    invoke-direct {p4, p3}, Lpaf;-><init>(Lpac;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move-object p4, p3

    .line 23
    :goto_0
    iput-object p4, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->G:Lpac;

    .line 24
    .line 25
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 26
    .line 27
    .line 28
    move-result-object p4

    .line 29
    iput-object p4, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->I:Lqzm;

    .line 30
    .line 31
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 32
    .line 33
    const p4, 0x7f0b02e9

    .line 34
    .line 35
    .line 36
    const/4 v0, 0x0

    .line 37
    invoke-virtual {p2, p4, v0}, Lqel;->d(IZ)Z

    .line 38
    .line 39
    .line 40
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    if-eqz p1, :cond_1

    .line 45
    .line 46
    new-instance p2, Lqjx;

    .line 47
    .line 48
    const p4, 0x7f0c00f4

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1, p4}, Landroid/content/res/Resources;->getInteger(I)I

    .line 52
    .line 53
    .line 54
    move-result p4

    .line 55
    const v0, 0x7f0c00f5

    .line 56
    .line 57
    .line 58
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getInteger(I)I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    const v1, 0x7f0c00f6

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getInteger(I)I

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    invoke-interface {p3}, Lpac;->dB()Lmrd;

    .line 70
    .line 71
    .line 72
    invoke-direct {p2, p4, v0, p1}, Lqjx;-><init>(III)V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_1
    new-instance p2, Lqjx;

    .line 77
    .line 78
    invoke-interface {p3}, Lpac;->dB()Lmrd;

    .line 79
    .line 80
    .line 81
    invoke-direct {p2, v0, v0, v0}, Lqjx;-><init>(III)V

    .line 82
    .line 83
    .line 84
    :goto_1
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->D:Lqjx;

    .line 85
    .line 86
    iget p0, p2, Lqjx;->j:I

    .line 87
    .line 88
    if-lez p0, :cond_2

    .line 89
    .line 90
    iget p1, p2, Lqjx;->k:I

    .line 91
    .line 92
    if-lez p1, :cond_2

    .line 93
    .line 94
    iget p3, p2, Lqjx;->l:I

    .line 95
    .line 96
    if-lez p3, :cond_2

    .line 97
    .line 98
    if-ge p0, p1, :cond_2

    .line 99
    .line 100
    if-lt p1, p3, :cond_3

    .line 101
    .line 102
    :cond_2
    sget-object p0, Lqjx;->a:Lxhg;

    .line 103
    .line 104
    sget-object p1, Lood;->a:Lood;

    .line 105
    .line 106
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    const/16 p1, 0x50

    .line 111
    .line 112
    const-string p3, "TypingMetricsTracker.java"

    .line 113
    .line 114
    const-string p4, "com/google/android/libraries/inputmethod/metricstracker/TypingMetricsTracker"

    .line 115
    .line 116
    const-string v0, "initialize"

    .line 117
    .line 118
    invoke-interface {p0, p4, v0, p1, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    check-cast p0, Lxhd;

    .line 123
    .line 124
    iget p1, p2, Lqjx;->j:I

    .line 125
    .line 126
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    iget p3, p2, Lqjx;->k:I

    .line 131
    .line 132
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 133
    .line 134
    .line 135
    move-result-object p3

    .line 136
    iget p2, p2, Lqjx;->l:I

    .line 137
    .line 138
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 139
    .line 140
    .line 141
    move-result-object p2

    .line 142
    const-string p4, "Invalid threshold: %s, %s, %s"

    .line 143
    .line 144
    invoke-interface {p0, p4, p1, p3, p2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    :cond_3
    return-void
.end method


# virtual methods
.method public final Z()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->G:Lpac;

    .line 2
    .line 3
    invoke-interface {p0}, Lpac;->R()Lqhw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public a()V
    .locals 3

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->G:Lpac;

    .line 2
    .line 3
    const-wide/16 v0, 0x100

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-interface {p0, v0, v1, v2}, Lpac;->gr(JZ)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method protected final aa()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->H:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->v:Z

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->I:Lqzm;

    .line 8
    .line 9
    const v0, 0x7f140a87

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_1

    .line 18
    .line 19
    :cond_0
    const/4 v1, 0x1

    .line 20
    :cond_1
    return v1
.end method

.method protected final ab(Lqey;)V
    .locals 2

    .line 1
    new-instance v0, Lojj;

    .line 2
    .line 3
    invoke-direct {v0}, Lojj;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lqdz;->a:Lqdz;

    .line 7
    .line 8
    iput-object v1, v0, Lojj;->a:Lqdz;

    .line 9
    .line 10
    invoke-virtual {v0}, Lojj;->r()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, p1}, Lojj;->o(Lqey;)V

    .line 14
    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput p1, v0, Lojj;->h:I

    .line 18
    .line 19
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->G:Lpac;

    .line 20
    .line 21
    invoke-interface {p0, v0}, Lpac;->h(Lojj;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public synthetic b(Lojj;)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->cn(Lqlj;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public fI(Lpgc;)Lpfg;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->G:Lpac;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lpac;->P(Lpgc;)Lpfg;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public synthetic fJ(Lozm;)V
    .locals 0

    .line 1
    return-void
.end method

.method public fK(Landroid/view/inputmethod/EditorInfo;ZLqge;)V
    .locals 6

    .line 1
    sget-object p3, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p3

    .line 7
    check-cast p3, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0x6f

    .line 10
    .line 11
    const-string v1, "AbstractIme.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/libraries/inputmethod/ime/AbstractIme"

    .line 14
    .line 15
    const-string v3, "onActivate"

    .line 16
    .line 17
    invoke-interface {p3, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p3

    .line 21
    move-object v0, p3

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 25
    .line 26
    .line 27
    move-result-object p3

    .line 28
    invoke-virtual {p3}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-static {p1}, Lodi;->m(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    sget-object p3, Lrjb;->b:Lqpc;

    .line 41
    .line 42
    invoke-static {p3}, Lqpg;->f(Lqpc;)Z

    .line 43
    .line 44
    .line 45
    move-result p3

    .line 46
    invoke-static {p3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    const-string v1, "%s.onActivate() : EditorInfo = %s, IncognitoMode = %b, DeviceLocked = %s"

    .line 51
    .line 52
    invoke-interface/range {v0 .. v5}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->J:Landroid/view/inputmethod/EditorInfo;

    .line 56
    .line 57
    iput-boolean p2, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->K:Z

    .line 58
    .line 59
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->o(Landroid/view/inputmethod/EditorInfo;)Z

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    iput-boolean p2, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->L:Z

    .line 64
    .line 65
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->q(Landroid/view/inputmethod/EditorInfo;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->n(Landroid/view/inputmethod/EditorInfo;)Z

    .line 69
    .line 70
    .line 71
    move-result p2

    .line 72
    iput-boolean p2, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->M:Z

    .line 73
    .line 74
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->m(Landroid/view/inputmethod/EditorInfo;)Z

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->N:Z

    .line 79
    .line 80
    return-void
.end method

.method public synthetic fL(Lqec;)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic fM(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public fN()V
    .locals 5

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->a:Lxhg;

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
    const/16 v1, 0xe5

    .line 10
    .line 11
    const-string v2, "AbstractIme.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/ime/AbstractIme"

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
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    const-string v2, "%s.onDeactivate()"

    .line 28
    .line 29
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->D:Lqjx;

    .line 37
    .line 38
    iget-object v0, p0, Lqjx;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 42
    .line 43
    .line 44
    iget-object v0, p0, Lqjx;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 45
    .line 46
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Lqjx;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 50
    .line 51
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 52
    .line 53
    .line 54
    iget-object v0, p0, Lqjx;->e:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 55
    .line 56
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 57
    .line 58
    .line 59
    iget-object v0, p0, Lqjx;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 60
    .line 61
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 62
    .line 63
    .line 64
    iget-object v0, p0, Lqjx;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 65
    .line 66
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 67
    .line 68
    .line 69
    iget-object v0, p0, Lqjx;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 70
    .line 71
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 72
    .line 73
    .line 74
    iget-object v0, p0, Lqjx;->i:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 75
    .line 76
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 77
    .line 78
    .line 79
    const-wide/16 v2, 0x0

    .line 80
    .line 81
    iput-wide v2, p0, Lqjx;->m:J

    .line 82
    .line 83
    iput-boolean v1, p0, Lqjx;->n:Z

    .line 84
    .line 85
    return-void
.end method

.method public synthetic fO([Landroid/view/inputmethod/CompletionInfo;)V
    .locals 0

    .line 1
    return-void
.end method

.method public fP(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public fQ(Lqge;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->J:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->o(Landroid/view/inputmethod/EditorInfo;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->L:Z

    .line 10
    .line 11
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->J:Landroid/view/inputmethod/EditorInfo;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->m(Landroid/view/inputmethod/EditorInfo;)Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->N:Z

    .line 18
    .line 19
    :cond_0
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->G:Lpac;

    .line 20
    .line 21
    instance-of v0, p1, Lozn;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    check-cast p1, Lozn;

    .line 26
    .line 27
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->F:Lpac;

    .line 28
    .line 29
    const-wide/16 v0, 0x100

    .line 30
    .line 31
    iget-boolean p1, p1, Lozn;->a:Z

    .line 32
    .line 33
    invoke-interface {p0, v0, v1, p1}, Lpac;->gr(JZ)V

    .line 34
    .line 35
    .line 36
    :cond_1
    return-void
.end method

.method public synthetic fR(JJ)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic fS(Lpgc;IIII)V
    .locals 0

    .line 1
    return-void
.end method

.method public fT(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public synthetic fU(Lozm;I)V
    .locals 0

    .line 1
    return-void
.end method

.method protected fV()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public synthetic l(IZ)V
    .locals 0

    .line 1
    return-void
.end method

.method protected m(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Lodi;->aj(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method protected n(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->K:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lrjb;->a:Lqpc;

    .line 6
    .line 7
    invoke-static {p0}, Lqpg;->f(Lqpc;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-static {p1}, Lodi;->ak(Landroid/view/inputmethod/EditorInfo;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method protected o(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    invoke-static {p1, p0}, Lodi;->an(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 3
    .line 4
    .line 5
    move-result p0

    .line 6
    return p0
.end method

.method public onClosing()V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic p(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected q(Landroid/view/inputmethod/EditorInfo;)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic s(Lozm;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic t(Lozm;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic u(Lozm;ZZ)V
    .locals 0

    .line 1
    const/4 p2, 0x0

    .line 2
    invoke-interface {p0, p1, p2}, Lozy;->t(Lozm;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public synthetic v()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public w()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->H:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->k:Z

    .line 4
    .line 5
    return p0
.end method
