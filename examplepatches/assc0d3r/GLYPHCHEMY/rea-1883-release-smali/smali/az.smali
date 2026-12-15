.class public final Laz;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final A:Ljcv;

.field private B:Z

.field private C:Ljava/util/ArrayList;

.field private final D:Ljava/util/Map;

.field private final E:Lbmr;

.field private final F:Lbmr;

.field private final G:Lbmr;

.field private final H:Lbmr;

.field private final I:Laj;

.field private J:Lnn;

.field private K:Z

.field private L:Ljava/util/ArrayList;

.field private M:Ljava/util/ArrayList;

.field private N:Ljava/util/ArrayList;

.field private final O:Ljava/lang/Runnable;

.field private final P:Lbou;

.field private final Q:Ladxy;

.field public final a:Ljava/util/ArrayList;

.field public final b:Lbh;

.field c:Ljava/util/ArrayList;

.field public final d:Lal;

.field e:Lc;

.field f:Z

.field public final g:Lnd;

.field public final h:Ljava/util/concurrent/atomic/AtomicInteger;

.field public final i:Ljava/util/Map;

.field public final j:Ljava/util/Map;

.field public final k:Ljava/util/ArrayList;

.field public final l:Ljava/util/concurrent/CopyOnWriteArrayList;

.field m:I

.field public n:Lak;

.field public o:Lah;

.field public p:Lac;

.field q:Lac;

.field public r:Lnn;

.field public s:Lnn;

.field t:Ljava/util/ArrayDeque;

.field public u:Z

.field public v:Z

.field public w:Z

.field public x:Z

.field public y:Lbb;

.field public z:Lapc;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Laz;->a:Ljava/util/ArrayList;

    .line 10
    .line 11
    new-instance v0, Lbh;

    .line 12
    .line 13
    invoke-direct {v0}, Lbh;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Laz;->b:Lbh;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Laz;->c:Ljava/util/ArrayList;

    .line 24
    .line 25
    new-instance v0, Lal;

    .line 26
    .line 27
    invoke-direct {v0, p0}, Lal;-><init>(Laz;)V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Laz;->d:Lal;

    .line 31
    .line 32
    const/4 v0, 0x0

    .line 33
    iput-object v0, p0, Laz;->e:Lc;

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    iput-boolean v1, p0, Laz;->f:Z

    .line 37
    .line 38
    new-instance v1, Lao;

    .line 39
    .line 40
    invoke-direct {v1, p0}, Lao;-><init>(Laz;)V

    .line 41
    .line 42
    .line 43
    iput-object v1, p0, Laz;->g:Lnd;

    .line 44
    .line 45
    new-instance v1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 46
    .line 47
    invoke-direct {v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    .line 48
    .line 49
    .line 50
    iput-object v1, p0, Laz;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 51
    .line 52
    new-instance v1, Ljava/util/HashMap;

    .line 53
    .line 54
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 55
    .line 56
    .line 57
    invoke-static {v1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    iput-object v1, p0, Laz;->D:Ljava/util/Map;

    .line 62
    .line 63
    new-instance v1, Ljava/util/HashMap;

    .line 64
    .line 65
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 66
    .line 67
    .line 68
    invoke-static {v1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    iput-object v1, p0, Laz;->i:Ljava/util/Map;

    .line 73
    .line 74
    new-instance v1, Ljava/util/HashMap;

    .line 75
    .line 76
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 77
    .line 78
    .line 79
    invoke-static {v1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    iput-object v1, p0, Laz;->j:Ljava/util/Map;

    .line 84
    .line 85
    new-instance v1, Ljava/util/ArrayList;

    .line 86
    .line 87
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 88
    .line 89
    .line 90
    iput-object v1, p0, Laz;->k:Ljava/util/ArrayList;

    .line 91
    .line 92
    new-instance v1, Ljcv;

    .line 93
    .line 94
    invoke-direct {v1, p0}, Ljcv;-><init>(Laz;)V

    .line 95
    .line 96
    .line 97
    iput-object v1, p0, Laz;->A:Ljcv;

    .line 98
    .line 99
    new-instance v1, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 100
    .line 101
    invoke-direct {v1}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 102
    .line 103
    .line 104
    iput-object v1, p0, Laz;->l:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 105
    .line 106
    new-instance v1, Lad;

    .line 107
    .line 108
    const/4 v2, 0x2

    .line 109
    invoke-direct {v1, p0, v2}, Lad;-><init>(Ljava/lang/Object;I)V

    .line 110
    .line 111
    .line 112
    iput-object v1, p0, Laz;->E:Lbmr;

    .line 113
    .line 114
    new-instance v1, Lad;

    .line 115
    .line 116
    const/4 v2, 0x3

    .line 117
    invoke-direct {v1, p0, v2}, Lad;-><init>(Ljava/lang/Object;I)V

    .line 118
    .line 119
    .line 120
    iput-object v1, p0, Laz;->F:Lbmr;

    .line 121
    .line 122
    new-instance v1, Lad;

    .line 123
    .line 124
    const/4 v2, 0x4

    .line 125
    invoke-direct {v1, p0, v2}, Lad;-><init>(Ljava/lang/Object;I)V

    .line 126
    .line 127
    .line 128
    iput-object v1, p0, Laz;->G:Lbmr;

    .line 129
    .line 130
    new-instance v1, Lad;

    .line 131
    .line 132
    const/4 v2, 0x5

    .line 133
    invoke-direct {v1, p0, v2}, Lad;-><init>(Ljava/lang/Object;I)V

    .line 134
    .line 135
    .line 136
    iput-object v1, p0, Laz;->H:Lbmr;

    .line 137
    .line 138
    new-instance v1, Ladxy;

    .line 139
    .line 140
    invoke-direct {v1, p0, v0}, Ladxy;-><init>(Ljava/lang/Object;[B)V

    .line 141
    .line 142
    .line 143
    iput-object v1, p0, Laz;->Q:Ladxy;

    .line 144
    .line 145
    const/4 v1, -0x1

    .line 146
    iput v1, p0, Laz;->m:I

    .line 147
    .line 148
    new-instance v1, Lap;

    .line 149
    .line 150
    invoke-direct {v1, p0}, Lap;-><init>(Laz;)V

    .line 151
    .line 152
    .line 153
    iput-object v1, p0, Laz;->I:Laj;

    .line 154
    .line 155
    new-instance v1, Lbou;

    .line 156
    .line 157
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 158
    .line 159
    .line 160
    iput-object v1, p0, Laz;->P:Lbou;

    .line 161
    .line 162
    new-instance v1, Ljava/util/ArrayDeque;

    .line 163
    .line 164
    invoke-direct {v1}, Ljava/util/ArrayDeque;-><init>()V

    .line 165
    .line 166
    .line 167
    iput-object v1, p0, Laz;->t:Ljava/util/ArrayDeque;

    .line 168
    .line 169
    new-instance v1, Lmi;

    .line 170
    .line 171
    const/4 v2, 0x1

    .line 172
    invoke-direct {v1, p0, v2, v0}, Lmi;-><init>(Ljava/lang/Object;I[B)V

    .line 173
    .line 174
    .line 175
    iput-object v1, p0, Laz;->O:Ljava/lang/Runnable;

    .line 176
    .line 177
    return-void
.end method

.method public static Z(I)Z
    .locals 1

    .line 1
    const-string v0, "FragmentManager"

    .line 2
    .line 3
    invoke-static {v0, p0}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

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

.method static final ae(Lc;)Ljava/util/Set;
    .locals 4

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    :goto_0
    iget-object v2, p0, Lc;->d:Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    if-ge v1, v3, :cond_1

    .line 14
    .line 15
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    check-cast v2, Lbi;

    .line 20
    .line 21
    iget-object v2, v2, Lbi;->b:Lac;

    .line 22
    .line 23
    if-eqz v2, :cond_0

    .line 24
    .line 25
    iget-boolean v3, p0, Lc;->j:Z

    .line 26
    .line 27
    if-eqz v3, :cond_0

    .line 28
    .line 29
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    return-object v0
.end method

.method public static final af(Lac;)Z
    .locals 3

    .line 1
    iget-boolean v0, p0, Lac;->N:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lac;->O:Z

    .line 6
    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Lac;->E:Laz;

    .line 10
    .line 11
    iget-object p0, p0, Laz;->b:Lbh;

    .line 12
    .line 13
    invoke-virtual {p0}, Lbh;->f()Ljava/util/List;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const/4 v0, 0x0

    .line 22
    move v1, v0

    .line 23
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_4

    .line 28
    .line 29
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Lac;

    .line 34
    .line 35
    if-eqz v2, :cond_1

    .line 36
    .line 37
    invoke-static {v2}, Laz;->af(Lac;)Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    :cond_1
    if-eqz v1, :cond_3

    .line 42
    .line 43
    :cond_2
    const/4 v0, 0x1

    .line 44
    goto :goto_1

    .line 45
    :cond_3
    goto :goto_0

    .line 46
    :cond_4
    :goto_1
    return v0
.end method

.method static final ag(Lac;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    iget-boolean v1, p0, Lac;->O:Z

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lac;->C:Laz;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    iget-object p0, p0, Lac;->F:Lac;

    .line 14
    .line 15
    invoke-static {p0}, Laz;->ag(Lac;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_1

    .line 20
    .line 21
    :cond_0
    move v0, v2

    .line 22
    :cond_1
    return v0
.end method

.method static final ai(Lac;)V
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-static {v0}, Laz;->Z(I)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-boolean v0, p0, Lac;->J:Z

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    iput-boolean v0, p0, Lac;->J:Z

    .line 17
    .line 18
    iget-boolean v0, p0, Lac;->V:Z

    .line 19
    .line 20
    xor-int/lit8 v0, v0, 0x1

    .line 21
    .line 22
    iput-boolean v0, p0, Lac;->V:Z

    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method private final an(Lac;)Landroid/view/ViewGroup;
    .locals 1

    .line 1
    iget-object v0, p1, Lac;->Q:Landroid/view/ViewGroup;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget v0, p1, Lac;->H:I

    .line 6
    .line 7
    if-lez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Laz;->o:Lah;

    .line 10
    .line 11
    invoke-virtual {v0}, Lah;->b()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Laz;->o:Lah;

    .line 18
    .line 19
    iget p1, p1, Lac;->H:I

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Lah;->a(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    instance-of p1, p0, Landroid/view/ViewGroup;

    .line 26
    .line 27
    if-eqz p1, :cond_0

    .line 28
    .line 29
    move-object v0, p0

    .line 30
    check-cast v0, Landroid/view/ViewGroup;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/4 v0, 0x0

    .line 34
    :cond_1
    :goto_0
    return-object v0
.end method

.method private final ao()Ljava/util/Set;
    .locals 4

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Laz;->b:Lbh;

    .line 7
    .line 8
    invoke-virtual {v1}, Lbh;->e()Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Lbg;

    .line 27
    .line 28
    iget-object v2, v2, Lbg;->a:Lac;

    .line 29
    .line 30
    iget-object v2, v2, Lac;->Q:Landroid/view/ViewGroup;

    .line 31
    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    invoke-virtual {p0}, Laz;->am()Lbou;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-static {v2, v3}, La;->bB(Landroid/view/ViewGroup;Lbou;)Lbr;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    :cond_0
    goto :goto_0

    .line 46
    :cond_1
    return-object v0
.end method

.method private final ap()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Laz;->ac()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 9
    .line 10
    const-string v0, "Can not perform this action after onSaveInstanceState"

    .line 11
    .line 12
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    throw p0
.end method

.method private final aq()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Laz;->B:Z

    .line 3
    .line 4
    iget-object v0, p0, Laz;->M:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Laz;->L:Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method private final ar()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Laz;->K:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Laz;->K:Z

    .line 7
    .line 8
    invoke-direct {p0}, Laz;->ax()V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private final as(Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Laz;->B:Z

    .line 2
    .line 3
    if-nez v0, :cond_5

    .line 4
    .line 5
    iget-object v0, p0, Laz;->n:Lak;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-boolean p0, p0, Laz;->x:Z

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 14
    .line 15
    const-string p1, "FragmentManager has been destroyed"

    .line 16
    .line 17
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 22
    .line 23
    const-string p1, "FragmentManager has not been attached to a host."

    .line 24
    .line 25
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0

    .line 29
    :cond_1
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iget-object v1, p0, Laz;->n:Lak;

    .line 34
    .line 35
    iget-object v1, v1, Lak;->d:Landroid/os/Handler;

    .line 36
    .line 37
    invoke-virtual {v1}, Landroid/os/Handler;->getLooper()Landroid/os/Looper;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    if-ne v0, v1, :cond_4

    .line 42
    .line 43
    if-nez p1, :cond_2

    .line 44
    .line 45
    invoke-direct {p0}, Laz;->ap()V

    .line 46
    .line 47
    .line 48
    :cond_2
    iget-object p1, p0, Laz;->L:Ljava/util/ArrayList;

    .line 49
    .line 50
    if-nez p1, :cond_3

    .line 51
    .line 52
    new-instance p1, Ljava/util/ArrayList;

    .line 53
    .line 54
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 55
    .line 56
    .line 57
    iput-object p1, p0, Laz;->L:Ljava/util/ArrayList;

    .line 58
    .line 59
    new-instance p1, Ljava/util/ArrayList;

    .line 60
    .line 61
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 62
    .line 63
    .line 64
    iput-object p1, p0, Laz;->M:Ljava/util/ArrayList;

    .line 65
    .line 66
    :cond_3
    return-void

    .line 67
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 68
    .line 69
    const-string p1, "Must be called from main thread of fragment host"

    .line 70
    .line 71
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw p0

    .line 75
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 76
    .line 77
    const-string p1, "FragmentManager is already executing transactions"

    .line 78
    .line 79
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    throw p0
.end method

.method private final at(Ljava/util/ArrayList;Ljava/util/ArrayList;II)V
    .locals 26

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move/from16 v3, p3

    move/from16 v4, p4

    .line 1
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lc;

    iget-boolean v5, v5, Lc;->s:Z

    iget-object v6, v0, Laz;->N:Ljava/util/ArrayList;

    if-nez v6, :cond_0

    new-instance v6, Ljava/util/ArrayList;

    .line 2
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    iput-object v6, v0, Laz;->N:Ljava/util/ArrayList;

    goto :goto_0

    .line 3
    :cond_0
    invoke-virtual {v6}, Ljava/util/ArrayList;->clear()V

    .line 4
    :goto_0
    iget-object v6, v0, Laz;->N:Ljava/util/ArrayList;

    iget-object v7, v0, Laz;->b:Lbh;

    .line 5
    invoke-virtual {v7}, Lbh;->g()Ljava/util/List;

    move-result-object v8

    invoke-virtual {v6, v8}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    iget-object v6, v0, Laz;->q:Lac;

    move v9, v3

    const/4 v10, 0x0

    :goto_1
    const/4 v15, 0x1

    if-ge v9, v4, :cond_12

    .line 6
    invoke-virtual {v1, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v16

    move-object/from16 v8, v16

    check-cast v8, Lc;

    .line 7
    invoke-virtual {v2, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v16

    check-cast v16, Ljava/lang/Boolean;

    invoke-virtual/range {v16 .. v16}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v16

    const/16 v17, -0x1

    .line 8
    iget-object v13, v0, Laz;->N:Ljava/util/ArrayList;

    if-nez v16, :cond_d

    const/4 v12, 0x0

    .line 9
    :goto_2
    iget-object v11, v8, Lc;->d:Ljava/util/ArrayList;

    .line 10
    invoke-virtual {v11}, Ljava/util/ArrayList;->size()I

    move-result v14

    if-ge v12, v14, :cond_c

    .line 11
    invoke-virtual {v11, v12}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Lbi;

    move/from16 v19, v5

    .line 12
    iget v5, v14, Lbi;->a:I

    if-eq v5, v15, :cond_b

    const/4 v15, 0x2

    if-eq v5, v15, :cond_5

    const/4 v15, 0x3

    if-eq v5, v15, :cond_3

    const/4 v15, 0x6

    if-eq v5, v15, :cond_3

    const/4 v15, 0x7

    if-eq v5, v15, :cond_2

    const/16 v15, 0x8

    if-eq v5, v15, :cond_1

    move/from16 v22, v9

    goto :goto_3

    :cond_1
    add-int/lit8 v5, v12, 0x1

    new-instance v15, Lbi;

    move/from16 v21, v5

    move/from16 v22, v9

    const/16 v5, 0x9

    const/4 v9, 0x0

    invoke-direct {v15, v5, v6, v9}, Lbi;-><init>(ILac;[B)V

    .line 13
    invoke-virtual {v11, v12, v15}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    const/4 v5, 0x1

    .line 14
    iput-boolean v5, v14, Lbi;->c:Z

    .line 15
    iget-object v5, v14, Lbi;->b:Lac;

    move-object v6, v5

    move/from16 v24, v10

    move/from16 v12, v21

    goto :goto_4

    :cond_2
    move/from16 v22, v9

    const/4 v9, 0x1

    goto/16 :goto_8

    :cond_3
    move/from16 v22, v9

    .line 16
    iget-object v5, v14, Lbi;->b:Lac;

    invoke-virtual {v13, v5}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 17
    iget-object v5, v14, Lbi;->b:Lac;

    if-ne v5, v6, :cond_4

    add-int/lit8 v6, v12, 0x1

    new-instance v9, Lbi;

    const/16 v14, 0x9

    invoke-direct {v9, v14, v5}, Lbi;-><init>(ILac;)V

    .line 18
    invoke-virtual {v11, v12, v9}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    move v12, v6

    move/from16 v24, v10

    const/4 v6, 0x0

    goto :goto_4

    :cond_4
    :goto_3
    move/from16 v24, v10

    :goto_4
    const/4 v9, 0x1

    goto/16 :goto_9

    :cond_5
    move/from16 v22, v9

    .line 19
    iget-object v5, v14, Lbi;->b:Lac;

    .line 20
    iget v9, v5, Lac;->H:I

    .line 21
    invoke-virtual {v13}, Ljava/util/ArrayList;->size()I

    move-result v15

    add-int/lit8 v15, v15, -0x1

    const/16 v21, 0x0

    :goto_5
    if-ltz v15, :cond_9

    .line 22
    invoke-virtual {v13, v15}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v23

    move/from16 v24, v10

    move-object/from16 v10, v23

    check-cast v10, Lac;

    move/from16 v23, v15

    .line 23
    iget v15, v10, Lac;->H:I

    if-ne v15, v9, :cond_8

    if-ne v10, v5, :cond_6

    move/from16 v20, v9

    const/16 v21, 0x1

    goto :goto_7

    :cond_6
    if-ne v10, v6, :cond_7

    new-instance v6, Lbi;

    move/from16 v20, v9

    const/16 v9, 0x9

    const/4 v15, 0x0

    invoke-direct {v6, v9, v10, v15}, Lbi;-><init>(ILac;[B)V

    .line 24
    invoke-virtual {v11, v12, v6}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    add-int/lit8 v12, v12, 0x1

    move-object v6, v15

    goto :goto_6

    :cond_7
    move/from16 v20, v9

    const/4 v15, 0x0

    :goto_6
    new-instance v9, Lbi;

    move-object/from16 v25, v6

    const/4 v6, 0x3

    invoke-direct {v9, v6, v10, v15}, Lbi;-><init>(ILac;[B)V

    .line 25
    iget v6, v14, Lbi;->d:I

    iput v6, v9, Lbi;->d:I

    .line 26
    iget v6, v14, Lbi;->f:I

    iput v6, v9, Lbi;->f:I

    .line 27
    iget v6, v14, Lbi;->e:I

    iput v6, v9, Lbi;->e:I

    .line 28
    iget v6, v14, Lbi;->g:I

    iput v6, v9, Lbi;->g:I

    .line 29
    invoke-virtual {v11, v12, v9}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    .line 30
    invoke-virtual {v13, v10}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    const/4 v9, 0x1

    add-int/2addr v12, v9

    move-object/from16 v6, v25

    goto :goto_7

    :cond_8
    move/from16 v20, v9

    :goto_7
    add-int/lit8 v15, v23, -0x1

    move/from16 v9, v20

    move/from16 v10, v24

    goto :goto_5

    :cond_9
    move/from16 v24, v10

    const/4 v9, 0x1

    if-eqz v21, :cond_a

    .line 31
    invoke-virtual {v11, v12}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    add-int/lit8 v12, v12, -0x1

    goto :goto_9

    .line 32
    :cond_a
    iput v9, v14, Lbi;->a:I

    .line 33
    iput-boolean v9, v14, Lbi;->c:Z

    .line 34
    invoke-virtual {v13, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    goto :goto_9

    :cond_b
    move/from16 v22, v9

    move v9, v15

    :goto_8
    move/from16 v24, v10

    .line 35
    iget-object v5, v14, Lbi;->b:Lac;

    invoke-virtual {v13, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :goto_9
    add-int/2addr v12, v9

    move v15, v9

    move/from16 v5, v19

    move/from16 v9, v22

    move/from16 v10, v24

    goto/16 :goto_2

    :cond_c
    move/from16 v19, v5

    move/from16 v22, v9

    move/from16 v24, v10

    goto :goto_c

    :cond_d
    move/from16 v19, v5

    move/from16 v22, v9

    move/from16 v24, v10

    move v9, v15

    .line 36
    iget-object v5, v8, Lc;->d:Ljava/util/ArrayList;

    .line 37
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    move-result v10

    add-int/lit8 v10, v10, -0x1

    :goto_a
    if-ltz v10, :cond_10

    .line 38
    invoke-virtual {v5, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Lbi;

    .line 39
    iget v12, v11, Lbi;->a:I

    if-eq v12, v9, :cond_f

    const/4 v15, 0x3

    if-eq v12, v15, :cond_e

    packed-switch v12, :pswitch_data_0

    goto :goto_b

    .line 40
    :pswitch_0
    iget-object v9, v11, Lbi;->h:Lcdb;

    iput-object v9, v11, Lbi;->i:Lcdb;

    goto :goto_b

    .line 41
    :pswitch_1
    iget-object v6, v11, Lbi;->b:Lac;

    goto :goto_b

    :pswitch_2
    const/4 v6, 0x0

    goto :goto_b

    .line 42
    :cond_e
    :pswitch_3
    iget-object v9, v11, Lbi;->b:Lac;

    invoke-virtual {v13, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    goto :goto_b

    .line 43
    :cond_f
    :pswitch_4
    iget-object v9, v11, Lbi;->b:Lac;

    invoke-virtual {v13, v9}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    :goto_b
    add-int/lit8 v10, v10, -0x1

    const/4 v9, 0x1

    goto :goto_a

    :cond_10
    :goto_c
    if-nez v24, :cond_11

    .line 44
    iget-boolean v5, v8, Lc;->j:Z

    if-nez v5, :cond_11

    const/4 v10, 0x0

    goto :goto_d

    :cond_11
    const/4 v10, 0x1

    :goto_d
    add-int/lit8 v9, v22, 0x1

    move/from16 v5, v19

    goto/16 :goto_1

    :cond_12
    move/from16 v19, v5

    move/from16 v24, v10

    const/16 v17, -0x1

    .line 45
    iget-object v5, v0, Laz;->N:Ljava/util/ArrayList;

    .line 46
    invoke-virtual {v5}, Ljava/util/ArrayList;->clear()V

    if-nez v19, :cond_15

    iget v5, v0, Laz;->m:I

    if-lez v5, :cond_15

    move v5, v3

    :goto_e
    if-ge v5, v4, :cond_15

    .line 47
    invoke-virtual {v1, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lc;

    .line 48
    iget-object v6, v6, Lc;->d:Ljava/util/ArrayList;

    invoke-interface {v6}, Ljava/util/List;->size()I

    move-result v8

    const/4 v9, 0x0

    :goto_f
    if-ge v9, v8, :cond_14

    invoke-interface {v6, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lbi;

    .line 49
    iget-object v10, v10, Lbi;->b:Lac;

    if-eqz v10, :cond_13

    iget-object v11, v10, Lac;->C:Laz;

    if-eqz v11, :cond_13

    .line 50
    invoke-virtual {v0, v10}, Laz;->i(Lac;)Lbg;

    move-result-object v10

    .line 51
    invoke-virtual {v7, v10}, Lbh;->j(Lbg;)V

    :cond_13
    add-int/lit8 v9, v9, 0x1

    goto :goto_f

    :cond_14
    add-int/lit8 v5, v5, 0x1

    goto :goto_e

    :cond_15
    move v5, v3

    :goto_10
    if-ge v5, v4, :cond_1d

    .line 52
    invoke-virtual {v1, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lc;

    .line 53
    invoke-virtual {v2, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Boolean;

    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v7

    if-eqz v7, :cond_1a

    move/from16 v7, v17

    .line 54
    invoke-virtual {v6, v7}, Lc;->a(I)V

    iget-object v8, v6, Lc;->d:Ljava/util/ArrayList;

    .line 55
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    move-result v9

    add-int/2addr v9, v7

    :goto_11
    if-ltz v9, :cond_1c

    .line 56
    invoke-virtual {v8, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbi;

    .line 57
    iget-object v10, v7, Lbi;->b:Lac;

    if-eqz v10, :cond_19

    const/4 v11, 0x0

    iput-boolean v11, v10, Lac;->v:Z

    const/4 v11, 0x1

    .line 58
    invoke-virtual {v10, v11}, Lac;->ak(Z)V

    iget v11, v6, Lc;->i:I

    const/16 v12, 0x2002

    const/16 v13, 0x1001

    if-eq v11, v13, :cond_18

    if-eq v11, v12, :cond_17

    const/16 v12, 0x1004

    const/16 v13, 0x2005

    if-eq v11, v13, :cond_18

    const/16 v14, 0x1003

    if-eq v11, v14, :cond_16

    if-eq v11, v12, :cond_17

    const/4 v12, 0x0

    goto :goto_12

    :cond_16
    move v12, v14

    goto :goto_12

    :cond_17
    move v12, v13

    .line 59
    :cond_18
    :goto_12
    invoke-virtual {v10, v12}, Lac;->aj(I)V

    iget-object v11, v6, Lc;->r:Ljava/util/ArrayList;

    iget-object v12, v6, Lc;->q:Ljava/util/ArrayList;

    .line 60
    invoke-virtual {v10, v11, v12}, Lac;->al(Ljava/util/ArrayList;Ljava/util/ArrayList;)V

    .line 61
    :cond_19
    iget v11, v7, Lbi;->a:I

    packed-switch v11, :pswitch_data_1

    .line 62
    :pswitch_5
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Unknown cmd: "

    .line 63
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget v2, v7, Lbi;->a:I

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 64
    :pswitch_6
    iget-object v11, v10, Lac;->Z:Lcdb;

    iput-object v11, v7, Lbi;->i:Lcdb;

    iget-object v11, v6, Lc;->a:Laz;

    .line 65
    iget-object v7, v7, Lbi;->h:Lcdb;

    invoke-virtual {v11, v10, v7}, Laz;->S(Lac;Lcdb;)V

    goto/16 :goto_13

    :pswitch_7
    iget-object v7, v6, Lc;->a:Laz;

    .line 66
    invoke-virtual {v7, v10}, Laz;->T(Lac;)V

    goto/16 :goto_13

    :pswitch_8
    iget-object v7, v6, Lc;->a:Laz;

    const/4 v15, 0x0

    .line 67
    invoke-virtual {v7, v15}, Laz;->T(Lac;)V

    goto :goto_13

    .line 68
    :pswitch_9
    iget v11, v7, Lbi;->d:I

    iget v12, v7, Lbi;->e:I

    iget v13, v7, Lbi;->f:I

    iget v7, v7, Lbi;->g:I

    invoke-virtual {v10, v11, v12, v13, v7}, Lac;->af(IIII)V

    iget-object v7, v6, Lc;->a:Laz;

    const/4 v11, 0x1

    .line 69
    invoke-virtual {v7, v10, v11}, Laz;->P(Lac;Z)V

    .line 70
    invoke-virtual {v7, v10}, Laz;->q(Lac;)V

    goto :goto_13

    .line 71
    :pswitch_a
    iget v11, v7, Lbi;->d:I

    iget v12, v7, Lbi;->e:I

    iget v13, v7, Lbi;->f:I

    iget v7, v7, Lbi;->g:I

    invoke-virtual {v10, v11, v12, v13, v7}, Lac;->af(IIII)V

    iget-object v7, v6, Lc;->a:Laz;

    .line 72
    invoke-virtual {v7, v10}, Laz;->o(Lac;)V

    goto :goto_13

    .line 73
    :pswitch_b
    iget v11, v7, Lbi;->d:I

    iget v12, v7, Lbi;->e:I

    iget v13, v7, Lbi;->f:I

    iget v7, v7, Lbi;->g:I

    invoke-virtual {v10, v11, v12, v13, v7}, Lac;->af(IIII)V

    iget-object v7, v6, Lc;->a:Laz;

    const/4 v11, 0x1

    .line 74
    invoke-virtual {v7, v10, v11}, Laz;->P(Lac;Z)V

    .line 75
    invoke-virtual {v7, v10}, Laz;->K(Lac;)V

    goto :goto_13

    .line 76
    :pswitch_c
    iget v11, v7, Lbi;->d:I

    iget v12, v7, Lbi;->e:I

    iget v13, v7, Lbi;->f:I

    iget v7, v7, Lbi;->g:I

    invoke-virtual {v10, v11, v12, v13, v7}, Lac;->af(IIII)V

    iget-object v7, v6, Lc;->a:Laz;

    .line 77
    invoke-static {v10}, Laz;->ai(Lac;)V

    goto :goto_13

    .line 78
    :pswitch_d
    iget v11, v7, Lbi;->d:I

    iget v12, v7, Lbi;->e:I

    iget v13, v7, Lbi;->f:I

    iget v7, v7, Lbi;->g:I

    invoke-virtual {v10, v11, v12, v13, v7}, Lac;->af(IIII)V

    iget-object v7, v6, Lc;->a:Laz;

    .line 79
    invoke-virtual {v7, v10}, Laz;->h(Lac;)Lbg;

    goto :goto_13

    .line 80
    :pswitch_e
    iget v11, v7, Lbi;->d:I

    iget v12, v7, Lbi;->e:I

    iget v13, v7, Lbi;->f:I

    iget v7, v7, Lbi;->g:I

    invoke-virtual {v10, v11, v12, v13, v7}, Lac;->af(IIII)V

    iget-object v7, v6, Lc;->a:Laz;

    const/4 v11, 0x1

    .line 81
    invoke-virtual {v7, v10, v11}, Laz;->P(Lac;Z)V

    .line 82
    invoke-virtual {v7, v10}, Laz;->N(Lac;)V

    :goto_13
    add-int/lit8 v9, v9, -0x1

    goto/16 :goto_11

    :cond_1a
    const/4 v11, 0x1

    .line 83
    invoke-virtual {v6, v11}, Lc;->a(I)V

    iget-object v7, v6, Lc;->d:Ljava/util/ArrayList;

    .line 84
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    move-result v8

    const/4 v9, 0x0

    :goto_14
    if-ge v9, v8, :cond_1c

    .line 85
    invoke-virtual {v7, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lbi;

    .line 86
    iget-object v11, v10, Lbi;->b:Lac;

    if-eqz v11, :cond_1b

    const/4 v12, 0x0

    iput-boolean v12, v11, Lac;->v:Z

    .line 87
    invoke-virtual {v11, v12}, Lac;->ak(Z)V

    iget v12, v6, Lc;->i:I

    .line 88
    invoke-virtual {v11, v12}, Lac;->aj(I)V

    iget-object v12, v6, Lc;->q:Ljava/util/ArrayList;

    iget-object v13, v6, Lc;->r:Ljava/util/ArrayList;

    .line 89
    invoke-virtual {v11, v12, v13}, Lac;->al(Ljava/util/ArrayList;Ljava/util/ArrayList;)V

    .line 90
    :cond_1b
    iget v12, v10, Lbi;->a:I

    packed-switch v12, :pswitch_data_2

    .line 91
    :pswitch_f
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Unknown cmd: "

    .line 92
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget v2, v10, Lbi;->a:I

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 93
    :pswitch_10
    iget-object v12, v11, Lac;->Z:Lcdb;

    iput-object v12, v10, Lbi;->h:Lcdb;

    iget-object v12, v6, Lc;->a:Laz;

    .line 94
    iget-object v10, v10, Lbi;->i:Lcdb;

    invoke-virtual {v12, v11, v10}, Laz;->S(Lac;Lcdb;)V

    goto/16 :goto_15

    :pswitch_11
    iget-object v10, v6, Lc;->a:Laz;

    const/4 v15, 0x0

    .line 95
    invoke-virtual {v10, v15}, Laz;->T(Lac;)V

    goto/16 :goto_15

    :pswitch_12
    iget-object v10, v6, Lc;->a:Laz;

    .line 96
    invoke-virtual {v10, v11}, Laz;->T(Lac;)V

    goto :goto_15

    .line 97
    :pswitch_13
    iget v12, v10, Lbi;->d:I

    iget v13, v10, Lbi;->e:I

    iget v14, v10, Lbi;->f:I

    iget v10, v10, Lbi;->g:I

    invoke-virtual {v11, v12, v13, v14, v10}, Lac;->af(IIII)V

    iget-object v10, v6, Lc;->a:Laz;

    const/4 v12, 0x0

    .line 98
    invoke-virtual {v10, v11, v12}, Laz;->P(Lac;Z)V

    .line 99
    invoke-virtual {v10, v11}, Laz;->o(Lac;)V

    goto :goto_15

    .line 100
    :pswitch_14
    iget v12, v10, Lbi;->d:I

    iget v13, v10, Lbi;->e:I

    iget v14, v10, Lbi;->f:I

    iget v10, v10, Lbi;->g:I

    invoke-virtual {v11, v12, v13, v14, v10}, Lac;->af(IIII)V

    iget-object v10, v6, Lc;->a:Laz;

    .line 101
    invoke-virtual {v10, v11}, Laz;->q(Lac;)V

    goto :goto_15

    .line 102
    :pswitch_15
    iget v12, v10, Lbi;->d:I

    iget v13, v10, Lbi;->e:I

    iget v14, v10, Lbi;->f:I

    iget v10, v10, Lbi;->g:I

    invoke-virtual {v11, v12, v13, v14, v10}, Lac;->af(IIII)V

    iget-object v10, v6, Lc;->a:Laz;

    const/4 v12, 0x0

    .line 103
    invoke-virtual {v10, v11, v12}, Laz;->P(Lac;Z)V

    .line 104
    invoke-static {v11}, Laz;->ai(Lac;)V

    goto :goto_15

    .line 105
    :pswitch_16
    iget v12, v10, Lbi;->d:I

    iget v13, v10, Lbi;->e:I

    iget v14, v10, Lbi;->f:I

    iget v10, v10, Lbi;->g:I

    invoke-virtual {v11, v12, v13, v14, v10}, Lac;->af(IIII)V

    iget-object v10, v6, Lc;->a:Laz;

    .line 106
    invoke-virtual {v10, v11}, Laz;->K(Lac;)V

    goto :goto_15

    .line 107
    :pswitch_17
    iget v12, v10, Lbi;->d:I

    iget v13, v10, Lbi;->e:I

    iget v14, v10, Lbi;->f:I

    iget v10, v10, Lbi;->g:I

    invoke-virtual {v11, v12, v13, v14, v10}, Lac;->af(IIII)V

    iget-object v10, v6, Lc;->a:Laz;

    .line 108
    invoke-virtual {v10, v11}, Laz;->N(Lac;)V

    goto :goto_15

    .line 109
    :pswitch_18
    iget v12, v10, Lbi;->d:I

    iget v13, v10, Lbi;->e:I

    iget v14, v10, Lbi;->f:I

    iget v10, v10, Lbi;->g:I

    invoke-virtual {v11, v12, v13, v14, v10}, Lac;->af(IIII)V

    iget-object v10, v6, Lc;->a:Laz;

    const/4 v12, 0x0

    .line 110
    invoke-virtual {v10, v11, v12}, Laz;->P(Lac;Z)V

    .line 111
    invoke-virtual {v10, v11}, Laz;->h(Lac;)Lbg;

    :goto_15
    add-int/lit8 v9, v9, 0x1

    goto/16 :goto_14

    :cond_1c
    add-int/lit8 v5, v5, 0x1

    const/16 v17, -0x1

    goto/16 :goto_10

    :cond_1d
    add-int/lit8 v5, v4, -0x1

    .line 112
    invoke-virtual {v2, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Boolean;

    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v5

    if-eqz v24, :cond_22

    iget-object v6, v0, Laz;->k:Ljava/util/ArrayList;

    .line 113
    invoke-virtual {v6}, Ljava/util/ArrayList;->isEmpty()Z

    move-result v6

    if-nez v6, :cond_22

    new-instance v6, Ljava/util/LinkedHashSet;

    .line 114
    invoke-direct {v6}, Ljava/util/LinkedHashSet;-><init>()V

    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v7

    const/4 v8, 0x0

    :goto_16
    if-ge v8, v7, :cond_1e

    invoke-interface {v1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    .line 115
    check-cast v9, Lc;

    .line 116
    invoke-static {v9}, Laz;->ae(Lc;)Ljava/util/Set;

    move-result-object v9

    invoke-interface {v6, v9}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    add-int/lit8 v8, v8, 0x1

    goto :goto_16

    :cond_1e
    iget-object v7, v0, Laz;->e:Lc;

    if-nez v7, :cond_22

    iget-object v7, v0, Laz;->k:Ljava/util/ArrayList;

    invoke-interface {v7}, Ljava/util/List;->size()I

    move-result v8

    const/4 v9, 0x0

    :goto_17
    if-ge v9, v8, :cond_20

    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    .line 117
    check-cast v10, Lav;

    .line 118
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_18
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    add-int/lit8 v13, v9, 0x1

    if-eqz v12, :cond_1f

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lac;

    .line 119
    invoke-interface {v10}, Lav;->e()V

    goto :goto_18

    :cond_1f
    move v9, v13

    goto :goto_17

    :cond_20
    iget-object v7, v0, Laz;->k:Ljava/util/ArrayList;

    invoke-interface {v7}, Ljava/util/List;->size()I

    move-result v8

    const/4 v9, 0x0

    :goto_19
    if-ge v9, v8, :cond_22

    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    .line 120
    check-cast v10, Lav;

    .line 121
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_1a
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    add-int/lit8 v13, v9, 0x1

    if-eqz v12, :cond_21

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lac;

    .line 122
    invoke-interface {v10}, Lav;->c()V

    goto :goto_1a

    :cond_21
    move v9, v13

    goto :goto_19

    :cond_22
    move v6, v3

    :goto_1b
    if-ge v6, v4, :cond_27

    .line 123
    invoke-virtual {v1, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lc;

    if-eqz v5, :cond_24

    .line 124
    iget-object v7, v7, Lc;->d:Ljava/util/ArrayList;

    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    move-result v8

    const/16 v17, -0x1

    add-int/lit8 v8, v8, -0x1

    :goto_1c
    if-ltz v8, :cond_26

    .line 125
    invoke-virtual {v7, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lbi;

    .line 126
    iget-object v9, v9, Lbi;->b:Lac;

    if-eqz v9, :cond_23

    .line 127
    invoke-virtual {v0, v9}, Laz;->i(Lac;)Lbg;

    move-result-object v9

    .line 128
    invoke-virtual {v9}, Lbg;->d()V

    :cond_23
    add-int/lit8 v8, v8, -0x1

    goto :goto_1c

    .line 129
    :cond_24
    iget-object v7, v7, Lc;->d:Ljava/util/ArrayList;

    invoke-interface {v7}, Ljava/util/List;->size()I

    move-result v8

    const/4 v9, 0x0

    :goto_1d
    if-ge v9, v8, :cond_26

    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lbi;

    .line 130
    iget-object v10, v10, Lbi;->b:Lac;

    if-eqz v10, :cond_25

    .line 131
    invoke-virtual {v0, v10}, Laz;->i(Lac;)Lbg;

    move-result-object v10

    .line 132
    invoke-virtual {v10}, Lbg;->d()V

    :cond_25
    add-int/lit8 v9, v9, 0x1

    goto :goto_1d

    :cond_26
    add-int/lit8 v6, v6, 0x1

    goto :goto_1b

    :cond_27
    iget v6, v0, Laz;->m:I

    const/4 v11, 0x1

    .line 133
    invoke-virtual {v0, v6, v11}, Laz;->L(IZ)V

    .line 134
    invoke-virtual {v0, v1, v3, v4}, Laz;->k(Ljava/util/ArrayList;II)Ljava/util/Set;

    move-result-object v6

    .line 135
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v6

    :goto_1e
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_56

    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbr;

    iput-boolean v5, v7, Lbr;->e:Z

    iget-object v8, v7, Lbr;->b:Ljava/util/List;

    monitor-enter v8

    .line 136
    :try_start_0
    invoke-virtual {v7}, Lbr;->h()V

    .line 137
    invoke-interface {v8}, Ljava/util/List;->size()I

    move-result v9

    invoke-interface {v8, v9}, Ljava/util/List;->listIterator(I)Ljava/util/ListIterator;

    move-result-object v9

    .line 138
    :goto_1f
    invoke-interface {v9}, Ljava/util/ListIterator;->hasPrevious()Z

    move-result v10

    if-eqz v10, :cond_29

    .line 139
    invoke-interface {v9}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    move-result-object v10

    .line 140
    move-object v11, v10

    check-cast v11, Lbq;

    iget-object v12, v11, Lbq;->a:Lac;

    .line 141
    iget-object v12, v12, Lac;->R:Landroid/view/View;

    const-string v13, "mView"

    invoke-static {v12, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v12}, La;->bj(Landroid/view/View;)I

    move-result v12

    iget v11, v11, Lbq;->i:I

    const/4 v15, 0x2

    if-ne v11, v15, :cond_28

    if-eq v12, v15, :cond_28

    move-object v9, v10

    goto :goto_20

    :cond_28
    goto :goto_1f

    :cond_29
    const/4 v9, 0x0

    .line 142
    :goto_20
    check-cast v9, Lbq;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 143
    monitor-exit v8

    iget-object v9, v7, Lbr;->a:Landroid/view/ViewGroup;

    .line 144
    invoke-virtual {v9}, Landroid/view/ViewGroup;->isAttachedToWindow()Z

    move-result v10

    if-nez v10, :cond_2a

    .line 145
    invoke-virtual {v7}, Lbr;->f()V

    const/4 v12, 0x0

    iput-boolean v12, v7, Lbr;->e:Z

    goto/16 :goto_25

    :cond_2a
    monitor-enter v8

    :try_start_1
    iget-object v10, v7, Lbr;->c:Ljava/util/List;

    .line 146
    invoke-static {v10}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    move-result-object v11

    .line 147
    invoke-interface {v10}, Ljava/util/List;->clear()V

    .line 148
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v12

    :goto_21
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    move-result v13

    if-eqz v13, :cond_2c

    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Lbq;

    .line 149
    invoke-interface {v8}, Ljava/util/Collection;->isEmpty()Z

    move-result v14

    if-nez v14, :cond_2b

    iget-object v14, v13, Lbq;->a:Lac;

    iget-boolean v14, v14, Lac;->u:Z

    if-eqz v14, :cond_2b

    const/4 v14, 0x1

    goto :goto_22

    :cond_2b
    const/4 v14, 0x0

    :goto_22
    iput-boolean v14, v13, Lbq;->d:Z

    goto :goto_21

    .line 150
    :cond_2c
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_23
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_31

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lbq;

    iget-boolean v13, v7, Lbr;->d:Z

    const/16 v18, 0x2

    if-eqz v13, :cond_2e

    .line 151
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    move-result v13

    if-eqz v13, :cond_2d

    .line 152
    invoke-static {v12}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 153
    :cond_2d
    invoke-virtual {v12}, Lbq;->a()V

    goto :goto_24

    .line 154
    :cond_2e
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    move-result v13

    if-eqz v13, :cond_2f

    .line 155
    invoke-static {v12}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 156
    :cond_2f
    invoke-virtual {v12, v9}, Lbq;->e(Landroid/view/ViewGroup;)V

    :goto_24
    const/4 v13, 0x0

    .line 157
    iput-boolean v13, v7, Lbr;->d:Z

    iget-boolean v13, v12, Lbq;->c:Z

    if-nez v13, :cond_30

    .line 158
    invoke-interface {v10, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_30
    goto :goto_23

    .line 159
    :cond_31
    invoke-interface {v8}, Ljava/util/Collection;->isEmpty()Z

    move-result v11

    if-nez v11, :cond_55

    .line 160
    invoke-virtual {v7}, Lbr;->h()V

    .line 161
    invoke-static {v8}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    move-result-object v11

    .line 162
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    move-result v12
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    if-eqz v12, :cond_32

    .line 163
    monitor-exit v8

    :goto_25
    move/from16 v21, v5

    move-object/from16 v20, v6

    goto/16 :goto_3e

    .line 164
    :cond_32
    :try_start_2
    invoke-interface {v8}, Ljava/util/List;->clear()V

    .line 165
    invoke-interface {v10, v11}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    const/16 v18, 0x2

    .line 166
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    iget-boolean v10, v7, Lbr;->e:Z

    .line 167
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    .line 168
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v12

    :goto_26
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    move-result v13

    if-eqz v13, :cond_34

    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    move-object v14, v13

    check-cast v14, Lbq;

    iget-object v15, v14, Lbq;->a:Lac;

    .line 169
    iget-object v15, v15, Lac;->R:Landroid/view/View;

    const-string v3, "mView"

    invoke-static {v15, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v15}, La;->bj(Landroid/view/View;)I

    move-result v3

    const/4 v15, 0x2

    if-ne v3, v15, :cond_33

    iget v3, v14, Lbq;->i:I

    if-ne v3, v15, :cond_35

    :cond_33
    goto :goto_26

    :cond_34
    const/4 v13, 0x0

    .line 170
    :cond_35
    check-cast v13, Lbq;

    .line 171
    invoke-interface {v11}, Ljava/util/List;->size()I

    move-result v3

    invoke-interface {v11, v3}, Ljava/util/List;->listIterator(I)Ljava/util/ListIterator;

    move-result-object v3

    .line 172
    :goto_27
    invoke-interface {v3}, Ljava/util/ListIterator;->hasPrevious()Z

    move-result v12

    if-eqz v12, :cond_37

    .line 173
    invoke-interface {v3}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    move-result-object v12

    .line 174
    move-object v14, v12

    check-cast v14, Lbq;

    iget-object v15, v14, Lbq;->a:Lac;

    .line 175
    iget-object v15, v15, Lac;->R:Landroid/view/View;

    move-object/from16 v19, v3

    const-string v3, "mView"

    invoke-static {v15, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v15}, La;->bj(Landroid/view/View;)I

    move-result v3

    const/4 v15, 0x2

    if-eq v3, v15, :cond_36

    iget v3, v14, Lbq;->i:I

    if-eq v3, v15, :cond_38

    :cond_36
    move-object/from16 v3, v19

    goto :goto_27

    :cond_37
    const/4 v12, 0x0

    .line 176
    :cond_38
    check-cast v12, Lbq;

    const/16 v18, 0x2

    .line 177
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    move-result v3

    if-eqz v3, :cond_39

    .line 178
    invoke-static {v13}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    invoke-static {v12}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    :cond_39
    new-instance v3, Ljava/util/ArrayList;

    .line 179
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    new-instance v14, Ljava/util/ArrayList;

    .line 180
    invoke-direct {v14}, Ljava/util/ArrayList;-><init>()V

    .line 181
    invoke-static {v11}, Lzws;->aQ(Ljava/util/List;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Lbq;

    iget-object v15, v15, Lbq;->a:Lac;

    .line 182
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v19

    :goto_28
    invoke-interface/range {v19 .. v19}, Ljava/util/Iterator;->hasNext()Z

    move-result v20

    if-eqz v20, :cond_3a

    invoke-interface/range {v19 .. v19}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v20

    move/from16 v21, v5

    move-object/from16 v5, v20

    check-cast v5, Lbq;

    iget-object v5, v5, Lbq;->a:Lac;

    .line 183
    iget-object v5, v5, Lac;->U:Lz;

    move-object/from16 v20, v6

    iget-object v6, v15, Lac;->U:Lz;

    move-object/from16 v22, v9

    iget v9, v6, Lz;->b:I

    iput v9, v5, Lz;->b:I

    .line 184
    iget v9, v6, Lz;->c:I

    iput v9, v5, Lz;->c:I

    .line 185
    iget v9, v6, Lz;->d:I

    .line 186
    iput v9, v5, Lz;->d:I

    .line 187
    iget v6, v6, Lz;->e:I

    .line 188
    iput v6, v5, Lz;->e:I

    move-object/from16 v6, v20

    move/from16 v5, v21

    move-object/from16 v9, v22

    goto :goto_28

    :cond_3a
    move/from16 v21, v5

    move-object/from16 v20, v6

    move-object/from16 v22, v9

    .line 189
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_29
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_3d

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lbq;

    new-instance v9, Li;

    .line 190
    invoke-direct {v9, v6, v10}, Li;-><init>(Lbq;Z)V

    invoke-interface {v3, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v9, Lm;

    if-eqz v10, :cond_3b

    if-ne v6, v13, :cond_3c

    goto :goto_2a

    :cond_3b
    if-ne v6, v12, :cond_3c

    :goto_2a
    const/4 v15, 0x1

    goto :goto_2b

    :cond_3c
    const/4 v15, 0x0

    .line 191
    :goto_2b
    invoke-direct {v9, v6, v10, v15}, Lm;-><init>(Lbq;ZZ)V

    .line 192
    invoke-interface {v14, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v9, Ls;

    const/4 v15, 0x1

    invoke-direct {v9, v7, v6, v15}, Ls;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 193
    invoke-virtual {v6, v9}, Lbq;->c(Ljava/lang/Runnable;)V

    goto :goto_29

    :cond_3d
    const/4 v15, 0x1

    new-instance v5, Ljava/util/ArrayList;

    .line 194
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 195
    invoke-interface {v14}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v6

    :goto_2c
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_3f

    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    move-object v10, v9

    check-cast v10, Lm;

    .line 196
    invoke-virtual {v10}, Ll;->b()Z

    move-result v10

    if-nez v10, :cond_3e

    .line 197
    invoke-interface {v5, v9}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_3e
    goto :goto_2c

    :cond_3f
    new-instance v6, Ljava/util/ArrayList;

    .line 198
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 199
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_2d
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_40

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lm;

    .line 200
    invoke-virtual {v9}, Lm;->a()V

    goto :goto_2d

    .line 201
    :cond_40
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_2e
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_41

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lm;

    .line 202
    invoke-virtual {v6}, Lm;->a()V

    goto :goto_2e

    :cond_41
    new-instance v5, Ljava/util/ArrayList;

    .line 203
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    new-instance v6, Ljava/util/ArrayList;

    .line 204
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 205
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v9

    :goto_2f
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_42

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    .line 206
    check-cast v10, Li;

    iget-object v10, v10, Ll;->a:Lbq;

    iget-object v10, v10, Lbq;->g:Ljava/util/List;

    .line 207
    invoke-static {v6, v10}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    goto :goto_2f

    .line 208
    :cond_42
    invoke-interface {v6}, Ljava/util/Collection;->isEmpty()Z

    move-result v6

    .line 209
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v3

    const/4 v9, 0x0

    :goto_30
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_47

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Li;

    iget-object v12, v10, Ll;->a:Lbq;

    .line 210
    invoke-virtual/range {v22 .. v22}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    move-result-object v13

    .line 211
    invoke-static {v13}, Lacyo;->c(Ljava/lang/Object;)V

    invoke-virtual {v10, v13}, Li;->a(Landroid/content/Context;)Lapc;

    move-result-object v13

    if-eqz v13, :cond_46

    iget-object v13, v13, Lapc;->b:Ljava/lang/Object;

    if-nez v13, :cond_43

    .line 212
    invoke-interface {v5, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_31

    :cond_43
    iget-object v13, v12, Lbq;->a:Lac;

    iget-object v14, v12, Lbq;->g:Ljava/util/List;

    .line 213
    invoke-interface {v14}, Ljava/util/Collection;->isEmpty()Z

    move-result v14

    if-nez v14, :cond_44

    const/16 v18, 0x2

    .line 214
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    move-result v10

    if-eqz v10, :cond_46

    .line 215
    invoke-static {v13}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    goto :goto_31

    :cond_44
    iget v9, v12, Lbq;->i:I

    const/4 v13, 0x3

    if-ne v9, v13, :cond_45

    .line 216
    invoke-virtual {v12}, Lbq;->g()V

    :cond_45
    new-instance v9, Lk;

    .line 217
    invoke-direct {v9, v10}, Lk;-><init>(Li;)V

    invoke-virtual {v12, v9}, Lbq;->d(Lbo;)V

    move v9, v15

    :cond_46
    :goto_31
    goto :goto_30

    .line 218
    :cond_47
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_32
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_4b

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Li;

    iget-object v10, v5, Ll;->a:Lbq;

    iget-object v12, v10, Lbq;->a:Lac;

    if-nez v6, :cond_48

    const/16 v18, 0x2

    .line 219
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    move-result v5

    if-eqz v5, :cond_4a

    .line 220
    invoke-static {v12}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    goto :goto_33

    :cond_48
    if-eqz v9, :cond_49

    const/16 v18, 0x2

    .line 221
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    move-result v5

    if-eqz v5, :cond_4a

    .line 222
    invoke-static {v12}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    goto :goto_33

    :cond_49
    new-instance v12, Lh;

    .line 223
    invoke-direct {v12, v5}, Lh;-><init>(Li;)V

    invoke-virtual {v10, v12}, Lbq;->d(Lbo;)V

    :cond_4a
    :goto_33
    goto :goto_32

    .line 224
    :cond_4b
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v3

    move v5, v15

    :goto_34
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_4e

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lbq;

    iget-object v5, v5, Lbq;->g:Ljava/util/List;

    .line 225
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    move-result v6

    if-nez v6, :cond_4d

    .line 226
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    move-result v6

    if-nez v6, :cond_4c

    .line 227
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_35
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_4c

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lbo;

    .line 228
    invoke-virtual {v6}, Lbo;->e()Z

    move-result v6

    if-eqz v6, :cond_4d

    goto :goto_35

    :cond_4c
    move v5, v15

    goto :goto_36

    :cond_4d
    const/4 v5, 0x0

    :goto_36
    goto :goto_34

    :cond_4e
    if-eqz v5, :cond_50

    new-instance v3, Ljava/util/ArrayList;

    .line 229
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 230
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_37
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_4f

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    .line 231
    check-cast v6, Lbq;

    iget-object v6, v6, Lbq;->g:Ljava/util/List;

    .line 232
    invoke-static {v3, v6}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    goto :goto_37

    .line 233
    :cond_4f
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_50

    move v5, v15

    goto :goto_38

    :cond_50
    const/4 v5, 0x0

    .line 234
    :goto_38
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v3

    move v6, v15

    :goto_39
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_51

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lbq;

    iget-object v9, v9, Lbq;->a:Lac;

    .line 235
    iget-boolean v9, v9, Lac;->u:Z

    and-int/2addr v6, v9

    goto :goto_39

    :cond_51
    if-eqz v6, :cond_52

    if-nez v5, :cond_52

    move v3, v15

    goto :goto_3a

    :cond_52
    const/4 v3, 0x0

    :goto_3a
    iput-boolean v3, v7, Lbr;->d:Z

    const/16 v18, 0x2

    .line 236
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z

    if-nez v6, :cond_53

    .line 237
    invoke-virtual {v7, v11}, Lbr;->g(Ljava/util/List;)V

    .line 238
    invoke-virtual {v7, v11}, Lbr;->e(Ljava/util/List;)V

    goto :goto_3c

    :cond_53
    if-eqz v5, :cond_54

    .line 239
    invoke-virtual {v7, v11}, Lbr;->g(Ljava/util/List;)V

    .line 240
    invoke-interface {v11}, Ljava/util/Collection;->size()I

    move-result v3

    const/4 v5, 0x0

    :goto_3b
    if-ge v5, v3, :cond_54

    .line 241
    invoke-interface {v11, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lbq;

    .line 242
    invoke-virtual {v7, v6}, Lbr;->d(Lbq;)V

    add-int/lit8 v5, v5, 0x1

    goto :goto_3b

    :cond_54
    :goto_3c
    const/4 v12, 0x0

    .line 243
    iput-boolean v12, v7, Lbr;->e:Z

    const/16 v18, 0x2

    .line 244
    invoke-static/range {v18 .. v18}, Laz;->Z(I)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    goto :goto_3d

    :cond_55
    move/from16 v21, v5

    move-object/from16 v20, v6

    .line 245
    :goto_3d
    monitor-exit v8

    :goto_3e
    move-object/from16 v6, v20

    move/from16 v5, v21

    goto/16 :goto_1e

    :catchall_0
    move-exception v0

    monitor-exit v8

    throw v0

    :catchall_1
    move-exception v0

    .line 246
    monitor-exit v8

    throw v0

    :cond_56
    const/4 v12, 0x0

    move/from16 v3, p3

    :goto_3f
    if-ge v3, v4, :cond_5a

    .line 247
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lc;

    .line 248
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Boolean;

    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v6

    if-eqz v6, :cond_57

    .line 249
    iget v6, v5, Lc;->c:I

    if-ltz v6, :cond_57

    const/4 v7, -0x1

    .line 250
    iput v7, v5, Lc;->c:I

    :cond_57
    iget-object v6, v5, Lc;->t:Ljava/util/ArrayList;

    if-eqz v6, :cond_59

    move v11, v12

    :goto_40
    iget-object v6, v5, Lc;->t:Ljava/util/ArrayList;

    .line 251
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    move-result v6

    if-ge v11, v6, :cond_58

    iget-object v6, v5, Lc;->t:Ljava/util/ArrayList;

    .line 252
    invoke-virtual {v6, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Runnable;

    invoke-interface {v6}, Ljava/lang/Runnable;->run()V

    add-int/lit8 v11, v11, 0x1

    goto :goto_40

    :cond_58
    const/4 v15, 0x0

    iput-object v15, v5, Lc;->t:Ljava/util/ArrayList;

    :cond_59
    add-int/lit8 v3, v3, 0x1

    goto :goto_3f

    :cond_5a
    if-eqz v24, :cond_5b

    move v8, v12

    :goto_41
    iget-object v1, v0, Laz;->k:Ljava/util/ArrayList;

    .line 253
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    move-result v1

    if-ge v8, v1, :cond_5b

    iget-object v1, v0, Laz;->k:Ljava/util/ArrayList;

    .line 254
    invoke-virtual {v1, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lav;

    invoke-interface {v1}, Lav;->fs()V

    add-int/lit8 v8, v8, 0x1

    goto :goto_41

    :cond_5b
    return-void

    :pswitch_data_0
    .packed-switch 0x6
        :pswitch_3
        :pswitch_4
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_e
        :pswitch_5
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
    .end packed-switch

    :pswitch_data_2
    .packed-switch 0x1
        :pswitch_18
        :pswitch_f
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
    .end packed-switch
.end method

.method private final au()V
    .locals 1

    .line 1
    invoke-direct {p0}, Laz;->ao()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lbr;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    return-void
.end method

.method private final av(Ljava/util/ArrayList;Ljava/util/ArrayList;)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-ne v0, v1, :cond_5

    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/4 v1, 0x0

    .line 22
    move v2, v1

    .line 23
    :goto_0
    if-ge v1, v0, :cond_3

    .line 24
    .line 25
    invoke-virtual {p1, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lc;

    .line 30
    .line 31
    iget-boolean v3, v3, Lc;->s:Z

    .line 32
    .line 33
    if-nez v3, :cond_2

    .line 34
    .line 35
    if-eq v2, v1, :cond_0

    .line 36
    .line 37
    invoke-direct {p0, p1, p2, v2, v1}, Laz;->at(Ljava/util/ArrayList;Ljava/util/ArrayList;II)V

    .line 38
    .line 39
    .line 40
    :cond_0
    add-int/lit8 v2, v1, 0x1

    .line 41
    .line 42
    invoke-virtual {p2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    check-cast v3, Ljava/lang/Boolean;

    .line 47
    .line 48
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    if-eqz v3, :cond_1

    .line 53
    .line 54
    :goto_1
    if-ge v2, v0, :cond_1

    .line 55
    .line 56
    invoke-virtual {p2, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    check-cast v3, Ljava/lang/Boolean;

    .line 61
    .line 62
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    if-eqz v3, :cond_1

    .line 67
    .line 68
    invoke-virtual {p1, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    check-cast v3, Lc;

    .line 73
    .line 74
    iget-boolean v3, v3, Lc;->s:Z

    .line 75
    .line 76
    if-nez v3, :cond_1

    .line 77
    .line 78
    add-int/lit8 v2, v2, 0x1

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_1
    invoke-direct {p0, p1, p2, v1, v2}, Laz;->at(Ljava/util/ArrayList;Ljava/util/ArrayList;II)V

    .line 82
    .line 83
    .line 84
    add-int/lit8 v1, v2, -0x1

    .line 85
    .line 86
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_3
    if-eq v2, v0, :cond_4

    .line 90
    .line 91
    invoke-direct {p0, p1, p2, v2, v0}, Laz;->at(Ljava/util/ArrayList;Ljava/util/ArrayList;II)V

    .line 92
    .line 93
    .line 94
    :cond_4
    return-void

    .line 95
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 96
    .line 97
    const-string p1, "Internal error with the back stack records"

    .line 98
    .line 99
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    throw p0
.end method

.method private final aw(Lac;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Laz;->an(Lac;)Landroid/view/ViewGroup;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p1}, Lac;->r()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p1}, Lac;->s()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    invoke-virtual {p1}, Lac;->t()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    add-int/2addr v0, v1

    .line 21
    invoke-virtual {p1}, Lac;->u()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    add-int/2addr v0, v1

    .line 26
    if-lez v0, :cond_1

    .line 27
    .line 28
    const v0, 0x7f0b2a2b

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getTag(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    if-nez v1, :cond_0

    .line 36
    .line 37
    invoke-virtual {p0, v0, p1}, Landroid/view/ViewGroup;->setTag(ILjava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    :cond_0
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getTag(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lac;

    .line 45
    .line 46
    invoke-virtual {p1}, Lac;->ap()Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    invoke-virtual {p0, p1}, Lac;->ak(Z)V

    .line 51
    .line 52
    .line 53
    :cond_1
    return-void
.end method

.method private final ax()V
    .locals 2

    .line 1
    iget-object v0, p0, Laz;->b:Lbh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lbh;->e()Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lbg;

    .line 22
    .line 23
    invoke-virtual {p0, v1}, Laz;->M(Lbg;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-void
.end method

.method private final ay(Ljava/lang/RuntimeException;)V
    .locals 7

    .line 1
    invoke-virtual {p1}, Ljava/lang/RuntimeException;->getMessage()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "FragmentManager"

    .line 6
    .line 7
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 8
    .line 9
    .line 10
    const-string v0, "Activity state:"

    .line 11
    .line 12
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 13
    .line 14
    .line 15
    new-instance v0, Lbn;

    .line 16
    .line 17
    invoke-direct {v0}, Lbn;-><init>()V

    .line 18
    .line 19
    .line 20
    new-instance v2, Ljava/io/PrintWriter;

    .line 21
    .line 22
    invoke-direct {v2, v0}, Ljava/io/PrintWriter;-><init>(Ljava/io/Writer;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Laz;->n:Lak;

    .line 26
    .line 27
    const-string v3, "Failed dumping state"

    .line 28
    .line 29
    const/4 v4, 0x0

    .line 30
    const/4 v5, 0x0

    .line 31
    const-string v6, "  "

    .line 32
    .line 33
    if-eqz v0, :cond_0

    .line 34
    .line 35
    :try_start_0
    new-array p0, v5, [Ljava/lang/String;

    .line 36
    .line 37
    check-cast v0, Lae;

    .line 38
    .line 39
    iget-object v0, v0, Lae;->a:Laf;

    .line 40
    .line 41
    invoke-virtual {v0, v6, v4, v2, p0}, Laf;->dump(Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :catch_0
    move-exception p0

    .line 46
    invoke-static {v1, v3, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    :try_start_1
    new-array v0, v5, [Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {p0, v6, v4, v2, v0}, Laz;->G(Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :catch_1
    move-exception p0

    .line 57
    invoke-static {v1, v3, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 58
    .line 59
    .line 60
    :goto_0
    throw p1
.end method

.method static f(Landroid/view/View;)Lac;
    .locals 1

    .line 1
    const v0, 0x7f0b0360

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    instance-of v0, p0, Lac;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    check-cast p0, Lac;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return-object p0
.end method


# virtual methods
.method final A()V
    .locals 1

    .line 1
    iget-object v0, p0, Laz;->e:Lc;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Laz;->p()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x5

    .line 9
    invoke-virtual {p0, v0}, Laz;->E(I)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method final B(ZZ)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Laz;->n:Lak;

    .line 4
    .line 5
    instance-of v0, v0, Lbkg;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 10
    .line 11
    const-string v1, "Do not call dispatchPictureInPictureModeChanged() on host. Host implements OnPictureInPictureModeChangedProvider and automatically dispatches picture-in-picture mode changes to fragments."

    .line 12
    .line 13
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0, v0}, Laz;->ay(Ljava/lang/RuntimeException;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Laz;->b:Lbh;

    .line 20
    .line 21
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lac;

    .line 40
    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    if-eqz p2, :cond_1

    .line 44
    .line 45
    iget-object v0, v0, Lac;->E:Laz;

    .line 46
    .line 47
    const/4 v1, 0x1

    .line 48
    invoke-virtual {v0, p1, v1}, Laz;->B(ZZ)V

    .line 49
    .line 50
    .line 51
    :cond_1
    goto :goto_0

    .line 52
    :cond_2
    return-void
.end method

.method final C()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Laz;->v:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Laz;->w:Z

    .line 5
    .line 6
    iget-object v1, p0, Laz;->y:Lbb;

    .line 7
    .line 8
    iput-boolean v0, v1, Lbb;->g:Z

    .line 9
    .line 10
    const/4 v0, 0x7

    .line 11
    invoke-virtual {p0, v0}, Laz;->E(I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method final D()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Laz;->v:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Laz;->w:Z

    .line 5
    .line 6
    iget-object v1, p0, Laz;->y:Lbb;

    .line 7
    .line 8
    iput-boolean v0, v1, Lbb;->g:Z

    .line 9
    .line 10
    const/4 v0, 0x5

    .line 11
    invoke-virtual {p0, v0}, Laz;->E(I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final E(I)V
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    :try_start_0
    iput-boolean v0, p0, Laz;->B:Z

    .line 4
    .line 5
    iget-object v2, p0, Laz;->b:Lbh;

    .line 6
    .line 7
    iget-object v2, v2, Lbh;->b:Ljava/util/HashMap;

    .line 8
    .line 9
    invoke-virtual {v2}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-eqz v3, :cond_1

    .line 22
    .line 23
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Lbg;

    .line 28
    .line 29
    if-eqz v3, :cond_0

    .line 30
    .line 31
    iput p1, v3, Lbg;->b:I

    .line 32
    .line 33
    :cond_0
    goto :goto_0

    .line 34
    :cond_1
    invoke-virtual {p0, p1, v1}, Laz;->L(IZ)V

    .line 35
    .line 36
    .line 37
    invoke-direct {p0}, Laz;->ao()Ljava/util/Set;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    if-eqz v2, :cond_2

    .line 50
    .line 51
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    check-cast v2, Lbr;

    .line 56
    .line 57
    invoke-virtual {v2}, Lbr;->f()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 58
    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_2
    iput-boolean v1, p0, Laz;->B:Z

    .line 62
    .line 63
    invoke-virtual {p0, v0}, Laz;->aj(Z)V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :catchall_0
    move-exception p1

    .line 68
    iput-boolean v1, p0, Laz;->B:Z

    .line 69
    .line 70
    throw p1
.end method

.method final F()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Laz;->w:Z

    .line 3
    .line 4
    iget-object v1, p0, Laz;->y:Lbb;

    .line 5
    .line 6
    iput-boolean v0, v1, Lbb;->g:Z

    .line 7
    .line 8
    const/4 v0, 0x4

    .line 9
    invoke-virtual {p0, v0}, Laz;->E(I)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final G(Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V
    .locals 5

    .line 1
    iget-object v0, p0, Laz;->b:Lbh;

    .line 2
    .line 3
    iget-object v1, v0, Lbh;->b:Ljava/util/HashMap;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/HashMap;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-nez v2, :cond_1

    .line 10
    .line 11
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const-string v2, "Active Fragments:"

    .line 15
    .line 16
    invoke-virtual {p3, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v1}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Lbg;

    .line 38
    .line 39
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    if-eqz v2, :cond_0

    .line 43
    .line 44
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    iget-object v2, v2, Lbg;->a:Lac;

    .line 49
    .line 50
    invoke-virtual {p3, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    const-string v4, "    "

    .line 54
    .line 55
    invoke-virtual {v3, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    invoke-virtual {v2, v3, p2, p3, p4}, Lac;->U(Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_0
    const-string v2, "null"

    .line 64
    .line 65
    invoke-virtual {p3, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    :goto_1
    goto :goto_0

    .line 69
    :cond_1
    iget-object p2, v0, Lbh;->a:Ljava/util/ArrayList;

    .line 70
    .line 71
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    .line 72
    .line 73
    .line 74
    move-result p4

    .line 75
    const/4 v0, 0x0

    .line 76
    if-lez p4, :cond_2

    .line 77
    .line 78
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    const-string v1, "Added Fragments:"

    .line 82
    .line 83
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    move v1, v0

    .line 87
    :goto_2
    if-ge v1, p4, :cond_2

    .line 88
    .line 89
    invoke-virtual {p2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    check-cast v2, Lac;

    .line 94
    .line 95
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    const-string v3, "  #"

    .line 99
    .line 100
    invoke-virtual {p3, v3}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->print(I)V

    .line 104
    .line 105
    .line 106
    const-string v3, ": "

    .line 107
    .line 108
    invoke-virtual {p3, v3}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v2}, Lac;->toString()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    invoke-virtual {p3, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    add-int/lit8 v1, v1, 0x1

    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_2
    iget-object p2, p0, Laz;->C:Ljava/util/ArrayList;

    .line 122
    .line 123
    if-eqz p2, :cond_3

    .line 124
    .line 125
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    .line 126
    .line 127
    .line 128
    move-result p2

    .line 129
    if-lez p2, :cond_3

    .line 130
    .line 131
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    const-string p4, "Fragments Created Menus:"

    .line 135
    .line 136
    invoke-virtual {p3, p4}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    move p4, v0

    .line 140
    :goto_3
    if-ge p4, p2, :cond_3

    .line 141
    .line 142
    iget-object v1, p0, Laz;->C:Ljava/util/ArrayList;

    .line 143
    .line 144
    invoke-virtual {v1, p4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    check-cast v1, Lac;

    .line 149
    .line 150
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    const-string v2, "  #"

    .line 154
    .line 155
    invoke-virtual {p3, v2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {p3, p4}, Ljava/io/PrintWriter;->print(I)V

    .line 159
    .line 160
    .line 161
    const-string v2, ": "

    .line 162
    .line 163
    invoke-virtual {p3, v2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v1}, Lac;->toString()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    add-int/lit8 p4, p4, 0x1

    .line 174
    .line 175
    goto :goto_3

    .line 176
    :cond_3
    iget-object p2, p0, Laz;->c:Ljava/util/ArrayList;

    .line 177
    .line 178
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    .line 179
    .line 180
    .line 181
    move-result p2

    .line 182
    if-lez p2, :cond_4

    .line 183
    .line 184
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    const-string p4, "Back Stack:"

    .line 188
    .line 189
    invoke-virtual {p3, p4}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    move p4, v0

    .line 193
    :goto_4
    if-ge p4, p2, :cond_4

    .line 194
    .line 195
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object v1

    .line 199
    iget-object v2, p0, Laz;->c:Ljava/util/ArrayList;

    .line 200
    .line 201
    invoke-virtual {v2, p4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v2

    .line 205
    check-cast v2, Lc;

    .line 206
    .line 207
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    const-string v3, "  #"

    .line 211
    .line 212
    invoke-virtual {p3, v3}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {p3, p4}, Ljava/io/PrintWriter;->print(I)V

    .line 216
    .line 217
    .line 218
    const-string v3, ": "

    .line 219
    .line 220
    invoke-virtual {p3, v3}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v2}, Lc;->toString()Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v3

    .line 227
    invoke-virtual {p3, v3}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 228
    .line 229
    .line 230
    const-string v3, "    "

    .line 231
    .line 232
    invoke-virtual {v1, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v1

    .line 236
    const/4 v3, 0x1

    .line 237
    invoke-virtual {v2, v1, p3, v3}, Lc;->f(Ljava/lang/String;Ljava/io/PrintWriter;Z)V

    .line 238
    .line 239
    .line 240
    add-int/lit8 p4, p4, 0x1

    .line 241
    .line 242
    goto :goto_4

    .line 243
    :cond_4
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    new-instance p2, Ljava/lang/StringBuilder;

    .line 247
    .line 248
    const-string p4, "Back Stack Index: "

    .line 249
    .line 250
    invoke-direct {p2, p4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    iget-object p4, p0, Laz;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 254
    .line 255
    invoke-virtual {p4}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 256
    .line 257
    .line 258
    move-result p4

    .line 259
    invoke-virtual {p2, p4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 260
    .line 261
    .line 262
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object p2

    .line 266
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    iget-object p2, p0, Laz;->a:Ljava/util/ArrayList;

    .line 270
    .line 271
    monitor-enter p2

    .line 272
    :try_start_0
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    .line 273
    .line 274
    .line 275
    move-result p4

    .line 276
    if-lez p4, :cond_5

    .line 277
    .line 278
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 279
    .line 280
    .line 281
    const-string v1, "Pending Actions:"

    .line 282
    .line 283
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    :goto_5
    if-ge v0, p4, :cond_5

    .line 287
    .line 288
    invoke-virtual {p2, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v1

    .line 292
    check-cast v1, Law;

    .line 293
    .line 294
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    const-string v2, "  #"

    .line 298
    .line 299
    invoke-virtual {p3, v2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {p3, v0}, Ljava/io/PrintWriter;->print(I)V

    .line 303
    .line 304
    .line 305
    const-string v2, ": "

    .line 306
    .line 307
    invoke-virtual {p3, v2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    invoke-virtual {p3, v1}, Ljava/io/PrintWriter;->println(Ljava/lang/Object;)V

    .line 311
    .line 312
    .line 313
    add-int/lit8 v0, v0, 0x1

    .line 314
    .line 315
    goto :goto_5

    .line 316
    :cond_5
    monitor-exit p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 317
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    const-string p2, "FragmentManager misc state:"

    .line 321
    .line 322
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    const-string p2, "  mHost="

    .line 329
    .line 330
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 331
    .line 332
    .line 333
    iget-object p2, p0, Laz;->n:Lak;

    .line 334
    .line 335
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->println(Ljava/lang/Object;)V

    .line 336
    .line 337
    .line 338
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    const-string p2, "  mContainer="

    .line 342
    .line 343
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    iget-object p2, p0, Laz;->o:Lah;

    .line 347
    .line 348
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->println(Ljava/lang/Object;)V

    .line 349
    .line 350
    .line 351
    iget-object p2, p0, Laz;->p:Lac;

    .line 352
    .line 353
    if-eqz p2, :cond_6

    .line 354
    .line 355
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    const-string p2, "  mParent="

    .line 359
    .line 360
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    iget-object p2, p0, Laz;->p:Lac;

    .line 364
    .line 365
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->println(Ljava/lang/Object;)V

    .line 366
    .line 367
    .line 368
    :cond_6
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 369
    .line 370
    .line 371
    const-string p2, "  mCurState="

    .line 372
    .line 373
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    iget p2, p0, Laz;->m:I

    .line 377
    .line 378
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(I)V

    .line 379
    .line 380
    .line 381
    const-string p2, " mStateSaved="

    .line 382
    .line 383
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    iget-boolean p2, p0, Laz;->v:Z

    .line 387
    .line 388
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Z)V

    .line 389
    .line 390
    .line 391
    const-string p2, " mStopped="

    .line 392
    .line 393
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 394
    .line 395
    .line 396
    iget-boolean p2, p0, Laz;->w:Z

    .line 397
    .line 398
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Z)V

    .line 399
    .line 400
    .line 401
    const-string p2, " mDestroyed="

    .line 402
    .line 403
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    iget-boolean p2, p0, Laz;->x:Z

    .line 407
    .line 408
    invoke-virtual {p3, p2}, Ljava/io/PrintWriter;->println(Z)V

    .line 409
    .line 410
    .line 411
    iget-boolean p2, p0, Laz;->u:Z

    .line 412
    .line 413
    if-eqz p2, :cond_7

    .line 414
    .line 415
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 416
    .line 417
    .line 418
    const-string p1, "  mNeedMenuInvalidate="

    .line 419
    .line 420
    invoke-virtual {p3, p1}, Ljava/io/PrintWriter;->print(Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    iget-boolean p0, p0, Laz;->u:Z

    .line 424
    .line 425
    invoke-virtual {p3, p0}, Ljava/io/PrintWriter;->println(Z)V

    .line 426
    .line 427
    .line 428
    :cond_7
    return-void

    .line 429
    :goto_6
    :try_start_1
    monitor-exit p2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 430
    throw p0

    .line 431
    :catchall_0
    move-exception p0

    .line 432
    goto :goto_6
.end method

.method public final H()V
    .locals 1

    .line 1
    invoke-direct {p0}, Laz;->ao()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lbr;

    .line 20
    .line 21
    invoke-virtual {v0}, Lbr;->f()V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    return-void
.end method

.method final I(Law;Z)V
    .locals 2

    .line 1
    if-nez p2, :cond_2

    .line 2
    .line 3
    iget-object v0, p0, Laz;->n:Lak;

    .line 4
    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-boolean p0, p0, Laz;->x:Z

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 12
    .line 13
    const-string p1, "FragmentManager has been destroyed"

    .line 14
    .line 15
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw p0

    .line 19
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 20
    .line 21
    const-string p1, "FragmentManager has not been attached to a host."

    .line 22
    .line 23
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw p0

    .line 27
    :cond_1
    invoke-direct {p0}, Laz;->ap()V

    .line 28
    .line 29
    .line 30
    :cond_2
    iget-object v0, p0, Laz;->a:Ljava/util/ArrayList;

    .line 31
    .line 32
    monitor-enter v0

    .line 33
    :try_start_0
    iget-object v1, p0, Laz;->n:Lak;

    .line 34
    .line 35
    if-nez v1, :cond_4

    .line 36
    .line 37
    if-eqz p2, :cond_3

    .line 38
    .line 39
    monitor-exit v0

    .line 40
    goto :goto_0

    .line 41
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string p1, "Activity has been destroyed"

    .line 44
    .line 45
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :cond_4
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 53
    :try_start_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    const/4 p2, 0x1

    .line 58
    if-ne p1, p2, :cond_5

    .line 59
    .line 60
    iget-object p1, p0, Laz;->n:Lak;

    .line 61
    .line 62
    iget-object p1, p1, Lak;->d:Landroid/os/Handler;

    .line 63
    .line 64
    iget-object p2, p0, Laz;->O:Ljava/lang/Runnable;

    .line 65
    .line 66
    invoke-virtual {p1, p2}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 67
    .line 68
    .line 69
    iget-object p1, p0, Laz;->n:Lak;

    .line 70
    .line 71
    iget-object p1, p1, Lak;->d:Landroid/os/Handler;

    .line 72
    .line 73
    iget-object p2, p0, Laz;->O:Ljava/lang/Runnable;

    .line 74
    .line 75
    invoke-virtual {p1, p2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 76
    .line 77
    .line 78
    invoke-virtual {p0}, Laz;->U()V

    .line 79
    .line 80
    .line 81
    :cond_5
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 82
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 83
    :goto_0
    return-void

    .line 84
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 85
    :try_start_4
    throw p0

    .line 86
    :catchall_0
    move-exception p0

    .line 87
    goto :goto_1

    .line 88
    :goto_2
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 89
    throw p0

    .line 90
    :catchall_1
    move-exception p0

    .line 91
    goto :goto_2
.end method

.method final J(Law;Z)V
    .locals 4

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Laz;->n:Lak;

    .line 4
    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    iget-boolean v0, p0, Laz;->x:Z

    .line 8
    .line 9
    if-nez v0, :cond_5

    .line 10
    .line 11
    :cond_0
    invoke-direct {p0, p2}, Laz;->as(Z)V

    .line 12
    .line 13
    .line 14
    iget-object p2, p0, Laz;->e:Lc;

    .line 15
    .line 16
    if-eqz p2, :cond_4

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-boolean v0, p2, Lc;->b:Z

    .line 20
    .line 21
    invoke-virtual {p2}, Lc;->b()V

    .line 22
    .line 23
    .line 24
    const/4 p2, 0x3

    .line 25
    invoke-static {p2}, Laz;->Z(I)Z

    .line 26
    .line 27
    .line 28
    move-result p2

    .line 29
    if-eqz p2, :cond_1

    .line 30
    .line 31
    iget-object p2, p0, Laz;->e:Lc;

    .line 32
    .line 33
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    :cond_1
    iget-object p2, p0, Laz;->e:Lc;

    .line 40
    .line 41
    invoke-virtual {p2, v0, v0}, Lc;->h(ZZ)V

    .line 42
    .line 43
    .line 44
    iget-object p2, p0, Laz;->e:Lc;

    .line 45
    .line 46
    iget-object v1, p0, Laz;->L:Ljava/util/ArrayList;

    .line 47
    .line 48
    iget-object v2, p0, Laz;->M:Ljava/util/ArrayList;

    .line 49
    .line 50
    invoke-virtual {p2, v1, v2}, Lc;->g(Ljava/util/ArrayList;Ljava/util/ArrayList;)Z

    .line 51
    .line 52
    .line 53
    iget-object p2, p0, Laz;->e:Lc;

    .line 54
    .line 55
    iget-object p2, p2, Lc;->d:Ljava/util/ArrayList;

    .line 56
    .line 57
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    move v2, v0

    .line 62
    :goto_0
    if-ge v2, v1, :cond_3

    .line 63
    .line 64
    invoke-interface {p2, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    check-cast v3, Lbi;

    .line 69
    .line 70
    iget-object v3, v3, Lbi;->b:Lac;

    .line 71
    .line 72
    if-eqz v3, :cond_2

    .line 73
    .line 74
    iput-boolean v0, v3, Lac;->u:Z

    .line 75
    .line 76
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_3
    const/4 p2, 0x0

    .line 80
    iput-object p2, p0, Laz;->e:Lc;

    .line 81
    .line 82
    :cond_4
    iget-object p2, p0, Laz;->L:Ljava/util/ArrayList;

    .line 83
    .line 84
    iget-object v0, p0, Laz;->M:Ljava/util/ArrayList;

    .line 85
    .line 86
    invoke-interface {p1, p2, v0}, Law;->g(Ljava/util/ArrayList;Ljava/util/ArrayList;)Z

    .line 87
    .line 88
    .line 89
    const/4 p1, 0x1

    .line 90
    iput-boolean p1, p0, Laz;->B:Z

    .line 91
    .line 92
    :try_start_0
    iget-object p1, p0, Laz;->L:Ljava/util/ArrayList;

    .line 93
    .line 94
    iget-object p2, p0, Laz;->M:Ljava/util/ArrayList;

    .line 95
    .line 96
    invoke-direct {p0, p1, p2}, Laz;->av(Ljava/util/ArrayList;Ljava/util/ArrayList;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 97
    .line 98
    .line 99
    invoke-direct {p0}, Laz;->aq()V

    .line 100
    .line 101
    .line 102
    invoke-virtual {p0}, Laz;->U()V

    .line 103
    .line 104
    .line 105
    invoke-direct {p0}, Laz;->ar()V

    .line 106
    .line 107
    .line 108
    iget-object p0, p0, Laz;->b:Lbh;

    .line 109
    .line 110
    invoke-virtual {p0}, Lbh;->i()V

    .line 111
    .line 112
    .line 113
    :cond_5
    return-void

    .line 114
    :catchall_0
    move-exception p1

    .line 115
    invoke-direct {p0}, Laz;->aq()V

    .line 116
    .line 117
    .line 118
    throw p1
.end method

.method final K(Lac;)V
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-static {v0}, Laz;->Z(I)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-boolean v0, p1, Lac;->J:Z

    .line 12
    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    iput-boolean v0, p1, Lac;->J:Z

    .line 17
    .line 18
    iget-boolean v1, p1, Lac;->V:Z

    .line 19
    .line 20
    xor-int/2addr v1, v0

    .line 21
    iput-boolean v1, p1, Lac;->V:Z

    .line 22
    .line 23
    invoke-direct {p0, p1}, Laz;->aw(Lac;)V

    .line 24
    .line 25
    .line 26
    :cond_1
    return-void
.end method

.method final L(IZ)V
    .locals 5

    .line 1
    iget-object v0, p0, Laz;->n:Lak;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, -0x1

    .line 6
    if-eq p1, v0, :cond_0

    .line 7
    .line 8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 9
    .line 10
    const-string p1, "No activity"

    .line 11
    .line 12
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    throw p0

    .line 16
    :cond_0
    if-nez p2, :cond_1

    .line 17
    .line 18
    iget p2, p0, Laz;->m:I

    .line 19
    .line 20
    if-eq p1, p2, :cond_6

    .line 21
    .line 22
    :cond_1
    iput p1, p0, Laz;->m:I

    .line 23
    .line 24
    iget-object p1, p0, Laz;->b:Lbh;

    .line 25
    .line 26
    iget-object p2, p1, Lbh;->a:Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    const/4 v1, 0x0

    .line 33
    move v2, v1

    .line 34
    :goto_0
    if-ge v2, v0, :cond_3

    .line 35
    .line 36
    invoke-interface {p2, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Lac;

    .line 41
    .line 42
    iget-object v4, p1, Lbh;->b:Ljava/util/HashMap;

    .line 43
    .line 44
    iget-object v3, v3, Lac;->m:Ljava/lang/String;

    .line 45
    .line 46
    invoke-virtual {v4, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    check-cast v3, Lbg;

    .line 51
    .line 52
    if-eqz v3, :cond_2

    .line 53
    .line 54
    invoke-virtual {v3}, Lbg;->d()V

    .line 55
    .line 56
    .line 57
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_3
    iget-object p2, p1, Lbh;->b:Ljava/util/HashMap;

    .line 61
    .line 62
    invoke-virtual {p2}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 63
    .line 64
    .line 65
    move-result-object p2

    .line 66
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-eqz v0, :cond_5

    .line 75
    .line 76
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    check-cast v0, Lbg;

    .line 81
    .line 82
    if-eqz v0, :cond_4

    .line 83
    .line 84
    invoke-virtual {v0}, Lbg;->d()V

    .line 85
    .line 86
    .line 87
    iget-object v2, v0, Lbg;->a:Lac;

    .line 88
    .line 89
    iget-boolean v3, v2, Lac;->t:Z

    .line 90
    .line 91
    if-eqz v3, :cond_4

    .line 92
    .line 93
    invoke-virtual {v2}, Lac;->as()Z

    .line 94
    .line 95
    .line 96
    move-result v3

    .line 97
    if-nez v3, :cond_4

    .line 98
    .line 99
    iget-boolean v2, v2, Lac;->v:Z

    .line 100
    .line 101
    invoke-virtual {p1, v0}, Lbh;->k(Lbg;)V

    .line 102
    .line 103
    .line 104
    :cond_4
    goto :goto_1

    .line 105
    :cond_5
    invoke-direct {p0}, Laz;->ax()V

    .line 106
    .line 107
    .line 108
    iget-boolean p1, p0, Laz;->u:Z

    .line 109
    .line 110
    if-eqz p1, :cond_6

    .line 111
    .line 112
    iget-object p1, p0, Laz;->n:Lak;

    .line 113
    .line 114
    if-eqz p1, :cond_6

    .line 115
    .line 116
    iget p2, p0, Laz;->m:I

    .line 117
    .line 118
    const/4 v0, 0x7

    .line 119
    if-ne p2, v0, :cond_6

    .line 120
    .line 121
    invoke-virtual {p1}, Lak;->e()V

    .line 122
    .line 123
    .line 124
    iput-boolean v1, p0, Laz;->u:Z

    .line 125
    .line 126
    :cond_6
    return-void
.end method

.method final M(Lbg;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lbg;->a:Lac;

    .line 2
    .line 3
    iget-boolean v1, v0, Lac;->S:Z

    .line 4
    .line 5
    if-eqz v1, :cond_1

    .line 6
    .line 7
    iget-boolean v1, p0, Laz;->B:Z

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    const/4 p1, 0x1

    .line 12
    iput-boolean p1, p0, Laz;->K:Z

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    iput-boolean p0, v0, Lac;->S:Z

    .line 17
    .line 18
    invoke-virtual {p1}, Lbg;->d()V

    .line 19
    .line 20
    .line 21
    :cond_1
    :goto_0
    return-void
.end method

.method final N(Lac;)V
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-static {v0}, Laz;->Z(I)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    iget v0, p1, Lac;->B:I

    .line 12
    .line 13
    :cond_0
    invoke-virtual {p1}, Lac;->as()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iget-boolean v1, p1, Lac;->K:Z

    .line 18
    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    if-nez v0, :cond_3

    .line 22
    .line 23
    :cond_1
    iget-object v0, p0, Laz;->b:Lbh;

    .line 24
    .line 25
    invoke-virtual {v0, p1}, Lbh;->l(Lac;)V

    .line 26
    .line 27
    .line 28
    invoke-static {p1}, Laz;->af(Lac;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    const/4 v1, 0x1

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    iput-boolean v1, p0, Laz;->u:Z

    .line 36
    .line 37
    :cond_2
    iput-boolean v1, p1, Lac;->t:Z

    .line 38
    .line 39
    invoke-direct {p0, p1}, Laz;->aw(Lac;)V

    .line 40
    .line 41
    .line 42
    :cond_3
    return-void
.end method

.method final O(Landroid/os/Parcelable;)V
    .locals 14

    .line 1
    check-cast p1, Landroid/os/Bundle;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Ljava/lang/String;

    .line 22
    .line 23
    const-string v2, "result_"

    .line 24
    .line 25
    invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    if-eqz v2, :cond_0

    .line 36
    .line 37
    iget-object v3, p0, Laz;->n:Lak;

    .line 38
    .line 39
    iget-object v3, v3, Lak;->c:Landroid/content/Context;

    .line 40
    .line 41
    invoke-virtual {v3}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-virtual {v2, v3}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 46
    .line 47
    .line 48
    const/4 v3, 0x7

    .line 49
    invoke-virtual {v1, v3}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    iget-object v3, p0, Laz;->i:Ljava/util/Map;

    .line 54
    .line 55
    invoke-interface {v3, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    :cond_0
    goto :goto_0

    .line 59
    :cond_1
    new-instance v0, Ljava/util/HashMap;

    .line 60
    .line 61
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p1}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 73
    .line 74
    .line 75
    move-result v2

    .line 76
    if-eqz v2, :cond_3

    .line 77
    .line 78
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    check-cast v2, Ljava/lang/String;

    .line 83
    .line 84
    const-string v3, "fragment_"

    .line 85
    .line 86
    invoke-virtual {v2, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 87
    .line 88
    .line 89
    move-result v3

    .line 90
    if-eqz v3, :cond_2

    .line 91
    .line 92
    invoke-virtual {p1, v2}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 93
    .line 94
    .line 95
    move-result-object v3

    .line 96
    if-eqz v3, :cond_2

    .line 97
    .line 98
    iget-object v4, p0, Laz;->n:Lak;

    .line 99
    .line 100
    iget-object v4, v4, Lak;->c:Landroid/content/Context;

    .line 101
    .line 102
    invoke-virtual {v4}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    invoke-virtual {v3, v4}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 107
    .line 108
    .line 109
    const/16 v4, 0x9

    .line 110
    .line 111
    invoke-virtual {v2, v4}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    invoke-virtual {v0, v2, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    :cond_2
    goto :goto_1

    .line 119
    :cond_3
    iget-object v3, p0, Laz;->b:Lbh;

    .line 120
    .line 121
    iget-object v1, v3, Lbh;->c:Ljava/util/HashMap;

    .line 122
    .line 123
    invoke-virtual {v1}, Ljava/util/HashMap;->clear()V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v1, v0}, Ljava/util/HashMap;->putAll(Ljava/util/Map;)V

    .line 127
    .line 128
    .line 129
    const-string v0, "state"

    .line 130
    .line 131
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    check-cast p1, Lba;

    .line 136
    .line 137
    if-eqz p1, :cond_19

    .line 138
    .line 139
    iget-object v1, v3, Lbh;->b:Ljava/util/HashMap;

    .line 140
    .line 141
    invoke-virtual {v1}, Ljava/util/HashMap;->clear()V

    .line 142
    .line 143
    .line 144
    iget-object v7, p1, Lba;->a:Ljava/util/ArrayList;

    .line 145
    .line 146
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 147
    .line 148
    .line 149
    move-result v8

    .line 150
    const/4 v9, 0x0

    .line 151
    move v10, v9

    .line 152
    :goto_2
    const/4 v11, 0x2

    .line 153
    if-ge v10, v8, :cond_8

    .line 154
    .line 155
    invoke-interface {v7, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    check-cast v1, Ljava/lang/String;

    .line 160
    .line 161
    const/4 v2, 0x0

    .line 162
    invoke-virtual {v3, v1, v2}, Lbh;->a(Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 163
    .line 164
    .line 165
    move-result-object v6

    .line 166
    if-eqz v6, :cond_7

    .line 167
    .line 168
    invoke-virtual {v6, v0}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 169
    .line 170
    .line 171
    move-result-object v1

    .line 172
    check-cast v1, Lbf;

    .line 173
    .line 174
    iget-object v2, p0, Laz;->y:Lbb;

    .line 175
    .line 176
    iget-object v1, v1, Lbf;->b:Ljava/lang/String;

    .line 177
    .line 178
    iget-object v2, v2, Lbb;->b:Ljava/util/HashMap;

    .line 179
    .line 180
    invoke-virtual {v2, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    check-cast v1, Lac;

    .line 185
    .line 186
    if-eqz v1, :cond_5

    .line 187
    .line 188
    invoke-static {v11}, Laz;->Z(I)Z

    .line 189
    .line 190
    .line 191
    move-result v2

    .line 192
    if-eqz v2, :cond_4

    .line 193
    .line 194
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    :cond_4
    iget-object v2, p0, Laz;->A:Ljcv;

    .line 198
    .line 199
    new-instance v4, Lbg;

    .line 200
    .line 201
    invoke-direct {v4, v2, v3, v1, v6}, Lbg;-><init>(Ljcv;Lbh;Lac;Landroid/os/Bundle;)V

    .line 202
    .line 203
    .line 204
    goto :goto_3

    .line 205
    :cond_5
    iget-object v2, p0, Laz;->A:Ljcv;

    .line 206
    .line 207
    new-instance v1, Lbg;

    .line 208
    .line 209
    iget-object v4, p0, Laz;->n:Lak;

    .line 210
    .line 211
    iget-object v4, v4, Lak;->c:Landroid/content/Context;

    .line 212
    .line 213
    invoke-virtual {v4}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 214
    .line 215
    .line 216
    move-result-object v4

    .line 217
    invoke-virtual {p0}, Laz;->g()Laj;

    .line 218
    .line 219
    .line 220
    move-result-object v5

    .line 221
    invoke-direct/range {v1 .. v6}, Lbg;-><init>(Ljcv;Lbh;Ljava/lang/ClassLoader;Laj;Landroid/os/Bundle;)V

    .line 222
    .line 223
    .line 224
    move-object v4, v1

    .line 225
    :goto_3
    iget-object v1, v4, Lbg;->a:Lac;

    .line 226
    .line 227
    iput-object v6, v1, Lac;->i:Landroid/os/Bundle;

    .line 228
    .line 229
    iput-object p0, v1, Lac;->C:Laz;

    .line 230
    .line 231
    invoke-static {v11}, Laz;->Z(I)Z

    .line 232
    .line 233
    .line 234
    move-result v2

    .line 235
    if-eqz v2, :cond_6

    .line 236
    .line 237
    iget-object v2, v1, Lac;->m:Ljava/lang/String;

    .line 238
    .line 239
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    :cond_6
    iget-object v1, p0, Laz;->n:Lak;

    .line 243
    .line 244
    iget-object v1, v1, Lak;->c:Landroid/content/Context;

    .line 245
    .line 246
    invoke-virtual {v1}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    invoke-virtual {v4, v1}, Lbg;->e(Ljava/lang/ClassLoader;)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v3, v4}, Lbh;->j(Lbg;)V

    .line 254
    .line 255
    .line 256
    iget v1, p0, Laz;->m:I

    .line 257
    .line 258
    iput v1, v4, Lbg;->b:I

    .line 259
    .line 260
    :cond_7
    add-int/lit8 v10, v10, 0x1

    .line 261
    .line 262
    goto :goto_2

    .line 263
    :cond_8
    iget-object v0, p0, Laz;->y:Lbb;

    .line 264
    .line 265
    iget-object v0, v0, Lbb;->b:Ljava/util/HashMap;

    .line 266
    .line 267
    new-instance v1, Ljava/util/ArrayList;

    .line 268
    .line 269
    invoke-virtual {v0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 274
    .line 275
    .line 276
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 281
    .line 282
    .line 283
    move-result v1

    .line 284
    const/4 v2, 0x1

    .line 285
    if-eqz v1, :cond_b

    .line 286
    .line 287
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    move-result-object v1

    .line 291
    check-cast v1, Lac;

    .line 292
    .line 293
    iget-object v4, v1, Lac;->m:Ljava/lang/String;

    .line 294
    .line 295
    invoke-virtual {v3, v4}, Lbh;->m(Ljava/lang/String;)Z

    .line 296
    .line 297
    .line 298
    move-result v4

    .line 299
    if-nez v4, :cond_a

    .line 300
    .line 301
    invoke-static {v11}, Laz;->Z(I)Z

    .line 302
    .line 303
    .line 304
    move-result v4

    .line 305
    if-eqz v4, :cond_9

    .line 306
    .line 307
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    iget-object v4, p1, Lba;->a:Ljava/util/ArrayList;

    .line 311
    .line 312
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    :cond_9
    iget-object v4, p0, Laz;->y:Lbb;

    .line 316
    .line 317
    invoke-virtual {v4, v1}, Lbb;->d(Lac;)V

    .line 318
    .line 319
    .line 320
    iput-object p0, v1, Lac;->C:Laz;

    .line 321
    .line 322
    iget-object v4, p0, Laz;->A:Ljcv;

    .line 323
    .line 324
    new-instance v5, Lbg;

    .line 325
    .line 326
    invoke-direct {v5, v4, v3, v1}, Lbg;-><init>(Ljcv;Lbh;Lac;)V

    .line 327
    .line 328
    .line 329
    iput v2, v5, Lbg;->b:I

    .line 330
    .line 331
    invoke-virtual {v5}, Lbg;->d()V

    .line 332
    .line 333
    .line 334
    iput-boolean v2, v1, Lac;->t:Z

    .line 335
    .line 336
    invoke-virtual {v5}, Lbg;->d()V

    .line 337
    .line 338
    .line 339
    :cond_a
    goto :goto_4

    .line 340
    :cond_b
    iget-object v0, p1, Lba;->b:Ljava/util/ArrayList;

    .line 341
    .line 342
    iget-object v1, v3, Lbh;->a:Ljava/util/ArrayList;

    .line 343
    .line 344
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 345
    .line 346
    .line 347
    if-eqz v0, :cond_e

    .line 348
    .line 349
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 354
    .line 355
    .line 356
    move-result v1

    .line 357
    if-eqz v1, :cond_e

    .line 358
    .line 359
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v1

    .line 363
    check-cast v1, Ljava/lang/String;

    .line 364
    .line 365
    invoke-virtual {v3, v1}, Lbh;->b(Ljava/lang/String;)Lac;

    .line 366
    .line 367
    .line 368
    move-result-object v4

    .line 369
    if-eqz v4, :cond_d

    .line 370
    .line 371
    invoke-static {v11}, Laz;->Z(I)Z

    .line 372
    .line 373
    .line 374
    move-result v1

    .line 375
    if-eqz v1, :cond_c

    .line 376
    .line 377
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 378
    .line 379
    .line 380
    :cond_c
    invoke-virtual {v3, v4}, Lbh;->h(Lac;)V

    .line 381
    .line 382
    .line 383
    goto :goto_5

    .line 384
    :cond_d
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 385
    .line 386
    const/16 p1, 0x29

    .line 387
    .line 388
    const-string v0, "No instantiated fragment for ("

    .line 389
    .line 390
    invoke-static {p1, v1, v0}, La;->ci(BLjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 391
    .line 392
    .line 393
    move-result-object p1

    .line 394
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    throw p0

    .line 398
    :cond_e
    iget-object v0, p1, Lba;->c:[Ld;

    .line 399
    .line 400
    if-eqz v0, :cond_15

    .line 401
    .line 402
    array-length v0, v0

    .line 403
    new-instance v1, Ljava/util/ArrayList;

    .line 404
    .line 405
    invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 406
    .line 407
    .line 408
    iput-object v1, p0, Laz;->c:Ljava/util/ArrayList;

    .line 409
    .line 410
    move v0, v9

    .line 411
    :goto_6
    iget-object v1, p1, Lba;->c:[Ld;

    .line 412
    .line 413
    array-length v3, v1

    .line 414
    if-ge v0, v3, :cond_16

    .line 415
    .line 416
    aget-object v1, v1, v0

    .line 417
    .line 418
    new-instance v3, Lc;

    .line 419
    .line 420
    invoke-direct {v3, p0}, Lc;-><init>(Laz;)V

    .line 421
    .line 422
    .line 423
    move v4, v9

    .line 424
    move v5, v4

    .line 425
    :goto_7
    iget-object v6, v1, Ld;->a:[I

    .line 426
    .line 427
    array-length v7, v6

    .line 428
    if-ge v4, v7, :cond_11

    .line 429
    .line 430
    new-instance v7, Lbi;

    .line 431
    .line 432
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 433
    .line 434
    .line 435
    add-int/lit8 v8, v4, 0x1

    .line 436
    .line 437
    aget v10, v6, v4

    .line 438
    .line 439
    iput v10, v7, Lbi;->a:I

    .line 440
    .line 441
    invoke-static {v11}, Laz;->Z(I)Z

    .line 442
    .line 443
    .line 444
    move-result v10

    .line 445
    if-eqz v10, :cond_f

    .line 446
    .line 447
    invoke-virtual {v3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 448
    .line 449
    .line 450
    aget v10, v6, v8

    .line 451
    .line 452
    :cond_f
    iget-object v10, v1, Ld;->c:[I

    .line 453
    .line 454
    invoke-static {}, Lcdb;->values()[Lcdb;

    .line 455
    .line 456
    .line 457
    move-result-object v12

    .line 458
    aget v10, v10, v5

    .line 459
    .line 460
    aget-object v10, v12, v10

    .line 461
    .line 462
    iput-object v10, v7, Lbi;->h:Lcdb;

    .line 463
    .line 464
    iget-object v10, v1, Ld;->d:[I

    .line 465
    .line 466
    invoke-static {}, Lcdb;->values()[Lcdb;

    .line 467
    .line 468
    .line 469
    move-result-object v12

    .line 470
    aget v10, v10, v5

    .line 471
    .line 472
    aget-object v10, v12, v10

    .line 473
    .line 474
    iput-object v10, v7, Lbi;->i:Lcdb;

    .line 475
    .line 476
    add-int/lit8 v10, v4, 0x2

    .line 477
    .line 478
    aget v8, v6, v8

    .line 479
    .line 480
    if-eqz v8, :cond_10

    .line 481
    .line 482
    move v8, v2

    .line 483
    goto :goto_8

    .line 484
    :cond_10
    move v8, v9

    .line 485
    :goto_8
    iput-boolean v8, v7, Lbi;->c:Z

    .line 486
    .line 487
    add-int/lit8 v8, v4, 0x3

    .line 488
    .line 489
    aget v10, v6, v10

    .line 490
    .line 491
    iput v10, v7, Lbi;->d:I

    .line 492
    .line 493
    add-int/lit8 v12, v4, 0x4

    .line 494
    .line 495
    aget v8, v6, v8

    .line 496
    .line 497
    iput v8, v7, Lbi;->e:I

    .line 498
    .line 499
    add-int/lit8 v13, v4, 0x5

    .line 500
    .line 501
    aget v12, v6, v12

    .line 502
    .line 503
    iput v12, v7, Lbi;->f:I

    .line 504
    .line 505
    add-int/lit8 v4, v4, 0x6

    .line 506
    .line 507
    aget v6, v6, v13

    .line 508
    .line 509
    iput v6, v7, Lbi;->g:I

    .line 510
    .line 511
    iput v10, v3, Lc;->e:I

    .line 512
    .line 513
    iput v8, v3, Lc;->f:I

    .line 514
    .line 515
    iput v12, v3, Lc;->g:I

    .line 516
    .line 517
    iput v6, v3, Lc;->h:I

    .line 518
    .line 519
    invoke-virtual {v3, v7}, Lbj;->j(Lbi;)V

    .line 520
    .line 521
    .line 522
    add-int/lit8 v5, v5, 0x1

    .line 523
    .line 524
    goto :goto_7

    .line 525
    :cond_11
    iget v4, v1, Ld;->e:I

    .line 526
    .line 527
    iput v4, v3, Lc;->i:I

    .line 528
    .line 529
    iget-object v4, v1, Ld;->f:Ljava/lang/String;

    .line 530
    .line 531
    iput-object v4, v3, Lc;->l:Ljava/lang/String;

    .line 532
    .line 533
    iput-boolean v2, v3, Lc;->j:Z

    .line 534
    .line 535
    iget v4, v1, Ld;->h:I

    .line 536
    .line 537
    iput v4, v3, Lc;->m:I

    .line 538
    .line 539
    iget-object v4, v1, Ld;->i:Ljava/lang/CharSequence;

    .line 540
    .line 541
    iput-object v4, v3, Lc;->n:Ljava/lang/CharSequence;

    .line 542
    .line 543
    iget v4, v1, Ld;->j:I

    .line 544
    .line 545
    iput v4, v3, Lc;->o:I

    .line 546
    .line 547
    iget-object v4, v1, Ld;->k:Ljava/lang/CharSequence;

    .line 548
    .line 549
    iput-object v4, v3, Lc;->p:Ljava/lang/CharSequence;

    .line 550
    .line 551
    iget-object v4, v1, Ld;->l:Ljava/util/ArrayList;

    .line 552
    .line 553
    iput-object v4, v3, Lc;->q:Ljava/util/ArrayList;

    .line 554
    .line 555
    iget-object v4, v1, Ld;->m:Ljava/util/ArrayList;

    .line 556
    .line 557
    iput-object v4, v3, Lc;->r:Ljava/util/ArrayList;

    .line 558
    .line 559
    iget-boolean v4, v1, Ld;->n:Z

    .line 560
    .line 561
    iput-boolean v4, v3, Lc;->s:Z

    .line 562
    .line 563
    iget v4, v1, Ld;->g:I

    .line 564
    .line 565
    iput v4, v3, Lc;->c:I

    .line 566
    .line 567
    move v4, v9

    .line 568
    :goto_9
    iget-object v5, v1, Ld;->b:Ljava/util/ArrayList;

    .line 569
    .line 570
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 571
    .line 572
    .line 573
    move-result v6

    .line 574
    if-ge v4, v6, :cond_13

    .line 575
    .line 576
    invoke-virtual {v5, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 577
    .line 578
    .line 579
    move-result-object v5

    .line 580
    check-cast v5, Ljava/lang/String;

    .line 581
    .line 582
    if-eqz v5, :cond_12

    .line 583
    .line 584
    iget-object v6, v3, Lc;->d:Ljava/util/ArrayList;

    .line 585
    .line 586
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 587
    .line 588
    .line 589
    move-result-object v6

    .line 590
    check-cast v6, Lbi;

    .line 591
    .line 592
    invoke-virtual {p0, v5}, Laz;->c(Ljava/lang/String;)Lac;

    .line 593
    .line 594
    .line 595
    move-result-object v5

    .line 596
    iput-object v5, v6, Lbi;->b:Lac;

    .line 597
    .line 598
    :cond_12
    add-int/lit8 v4, v4, 0x1

    .line 599
    .line 600
    goto :goto_9

    .line 601
    :cond_13
    invoke-virtual {v3, v2}, Lc;->a(I)V

    .line 602
    .line 603
    .line 604
    invoke-static {v11}, Laz;->Z(I)Z

    .line 605
    .line 606
    .line 607
    move-result v1

    .line 608
    if-eqz v1, :cond_14

    .line 609
    .line 610
    iget v1, v3, Lc;->c:I

    .line 611
    .line 612
    invoke-virtual {v3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 613
    .line 614
    .line 615
    new-instance v1, Lbn;

    .line 616
    .line 617
    invoke-direct {v1}, Lbn;-><init>()V

    .line 618
    .line 619
    .line 620
    new-instance v4, Ljava/io/PrintWriter;

    .line 621
    .line 622
    invoke-direct {v4, v1}, Ljava/io/PrintWriter;-><init>(Ljava/io/Writer;)V

    .line 623
    .line 624
    .line 625
    const-string v1, "  "

    .line 626
    .line 627
    invoke-virtual {v3, v1, v4, v9}, Lc;->f(Ljava/lang/String;Ljava/io/PrintWriter;Z)V

    .line 628
    .line 629
    .line 630
    invoke-virtual {v4}, Ljava/io/PrintWriter;->close()V

    .line 631
    .line 632
    .line 633
    :cond_14
    iget-object v1, p0, Laz;->c:Ljava/util/ArrayList;

    .line 634
    .line 635
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 636
    .line 637
    .line 638
    add-int/lit8 v0, v0, 0x1

    .line 639
    .line 640
    goto/16 :goto_6

    .line 641
    .line 642
    :cond_15
    new-instance v0, Ljava/util/ArrayList;

    .line 643
    .line 644
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 645
    .line 646
    .line 647
    iput-object v0, p0, Laz;->c:Ljava/util/ArrayList;

    .line 648
    .line 649
    :cond_16
    iget-object v0, p0, Laz;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 650
    .line 651
    iget v1, p1, Lba;->d:I

    .line 652
    .line 653
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 654
    .line 655
    .line 656
    iget-object v0, p1, Lba;->e:Ljava/lang/String;

    .line 657
    .line 658
    if-eqz v0, :cond_17

    .line 659
    .line 660
    invoke-virtual {p0, v0}, Laz;->c(Ljava/lang/String;)Lac;

    .line 661
    .line 662
    .line 663
    move-result-object v0

    .line 664
    iput-object v0, p0, Laz;->q:Lac;

    .line 665
    .line 666
    invoke-virtual {p0, v0}, Laz;->z(Lac;)V

    .line 667
    .line 668
    .line 669
    :cond_17
    iget-object v0, p1, Lba;->f:Ljava/util/ArrayList;

    .line 670
    .line 671
    if-eqz v0, :cond_18

    .line 672
    .line 673
    :goto_a
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 674
    .line 675
    .line 676
    move-result v1

    .line 677
    if-ge v9, v1, :cond_18

    .line 678
    .line 679
    iget-object v1, p0, Laz;->D:Ljava/util/Map;

    .line 680
    .line 681
    invoke-virtual {v0, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 682
    .line 683
    .line 684
    move-result-object v2

    .line 685
    check-cast v2, Ljava/lang/String;

    .line 686
    .line 687
    iget-object v3, p1, Lba;->g:Ljava/util/ArrayList;

    .line 688
    .line 689
    invoke-virtual {v3, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 690
    .line 691
    .line 692
    move-result-object v3

    .line 693
    check-cast v3, Lf;

    .line 694
    .line 695
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 696
    .line 697
    .line 698
    add-int/lit8 v9, v9, 0x1

    .line 699
    .line 700
    goto :goto_a

    .line 701
    :cond_18
    new-instance v0, Ljava/util/ArrayDeque;

    .line 702
    .line 703
    iget-object p1, p1, Lba;->h:Ljava/util/ArrayList;

    .line 704
    .line 705
    invoke-direct {v0, p1}, Ljava/util/ArrayDeque;-><init>(Ljava/util/Collection;)V

    .line 706
    .line 707
    .line 708
    iput-object v0, p0, Laz;->t:Ljava/util/ArrayDeque;

    .line 709
    .line 710
    :cond_19
    return-void
.end method

.method final P(Lac;Z)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Laz;->an(Lac;)Landroid/view/ViewGroup;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    instance-of p1, p0, Lai;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    check-cast p0, Lai;

    .line 12
    .line 13
    xor-int/lit8 p2, p2, 0x1

    .line 14
    .line 15
    iput-boolean p2, p0, Lai;->a:Z

    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final Q(Ljava/lang/String;Landroid/os/Bundle;)V
    .locals 3

    .line 1
    iget-object v0, p0, Laz;->j:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lau;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v1, v0, Lau;->a:Lcdc;

    .line 12
    .line 13
    sget-object v2, Lcdb;->d:Lcdb;

    .line 14
    .line 15
    iget-object v1, v1, Lcdc;->c:Lcdb;

    .line 16
    .line 17
    invoke-virtual {v1, v2}, Lcdb;->a(Lcdb;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-virtual {v0, p1, p2}, Lau;->a(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object p0, p0, Laz;->i:Ljava/util/Map;

    .line 28
    .line 29
    invoke-interface {p0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    :goto_0
    const/4 p0, 0x2

    .line 33
    invoke-static {p0}, Laz;->Z(I)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-eqz p0, :cond_1

    .line 38
    .line 39
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    :cond_1
    return-void
.end method

.method public final R(Ljava/lang/String;Lcdh;Lbe;)V
    .locals 6

    .line 1
    invoke-interface {p2}, Lcdh;->M()Lcdc;

    .line 2
    .line 3
    .line 4
    move-result-object v4

    .line 5
    iget-object p2, v4, Lcdc;->c:Lcdb;

    .line 6
    .line 7
    sget-object v0, Lcdb;->a:Lcdb;

    .line 8
    .line 9
    if-eq p2, v0, :cond_2

    .line 10
    .line 11
    new-instance v0, Lno;

    .line 12
    .line 13
    const/4 v5, 0x1

    .line 14
    move-object v1, p0

    .line 15
    move-object v2, p1

    .line 16
    move-object v3, p3

    .line 17
    invoke-direct/range {v0 .. v5}, Lno;-><init>(Laz;Ljava/lang/String;Lbe;Lcdc;I)V

    .line 18
    .line 19
    .line 20
    iget-object p0, v1, Laz;->j:Ljava/util/Map;

    .line 21
    .line 22
    new-instance p1, Lau;

    .line 23
    .line 24
    invoke-direct {p1, v4, v3, v0}, Lau;-><init>(Lcdc;Lbe;Lcdf;)V

    .line 25
    .line 26
    .line 27
    invoke-interface {p0, v2, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lau;

    .line 32
    .line 33
    if-eqz p0, :cond_0

    .line 34
    .line 35
    iget-object p1, p0, Lau;->b:Lcdf;

    .line 36
    .line 37
    iget-object p0, p0, Lau;->a:Lcdc;

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lcdc;->c(Lcdg;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    const/4 p0, 0x2

    .line 43
    invoke-static {p0}, Laz;->Z(I)Z

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    if-eqz p0, :cond_1

    .line 48
    .line 49
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    :cond_1
    invoke-virtual {v4, v0}, Lcdc;->a(Lcdg;)V

    .line 56
    .line 57
    .line 58
    :cond_2
    return-void
.end method

.method final S(Lac;Lcdb;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lac;->m:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Laz;->c(Ljava/lang/String;)Lac;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p1, v0}, Lac;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    iget-object v0, p1, Lac;->D:Lak;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    iget-object v0, p1, Lac;->C:Laz;

    .line 18
    .line 19
    if-ne v0, p0, :cond_1

    .line 20
    .line 21
    :cond_0
    iput-object p2, p1, Lac;->Z:Lcdb;

    .line 22
    .line 23
    return-void

    .line 24
    :cond_1
    new-instance p2, Ljava/lang/IllegalArgumentException;

    .line 25
    .line 26
    const-string v0, "Fragment "

    .line 27
    .line 28
    const-string v1, " is not an active fragment of FragmentManager "

    .line 29
    .line 30
    invoke-static {p0, p1, v0, v1}, La;->cj(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-direct {p2, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    throw p2
.end method

.method final T(Lac;)V
    .locals 3

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    iget-object v0, p1, Lac;->m:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Laz;->c(Ljava/lang/String;)Lac;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p1, v0}, Lac;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p1, Lac;->D:Lak;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget-object v0, p1, Lac;->C:Laz;

    .line 20
    .line 21
    if-eq v0, p0, :cond_1

    .line 22
    .line 23
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 24
    .line 25
    const-string v1, "Fragment "

    .line 26
    .line 27
    const-string v2, " is not an active fragment of FragmentManager "

    .line 28
    .line 29
    invoke-static {p0, p1, v1, v2}, La;->cj(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw v0

    .line 37
    :cond_1
    iget-object v0, p0, Laz;->q:Lac;

    .line 38
    .line 39
    iput-object p1, p0, Laz;->q:Lac;

    .line 40
    .line 41
    invoke-virtual {p0, v0}, Laz;->z(Lac;)V

    .line 42
    .line 43
    .line 44
    iget-object p1, p0, Laz;->q:Lac;

    .line 45
    .line 46
    invoke-virtual {p0, p1}, Laz;->z(Lac;)V

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method public final U()V
    .locals 4

    .line 1
    iget-object v0, p0, Laz;->a:Ljava/util/ArrayList;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x3

    .line 9
    const/4 v3, 0x1

    .line 10
    if-nez v1, :cond_1

    .line 11
    .line 12
    iget-object v1, p0, Laz;->g:Lnd;

    .line 13
    .line 14
    invoke-virtual {v1, v3}, Lnd;->g(Z)V

    .line 15
    .line 16
    .line 17
    invoke-static {v2}, Laz;->Z(I)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    :cond_0
    monitor-exit v0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    invoke-virtual {p0}, Laz;->a()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    const/4 v1, 0x0

    .line 34
    if-lez v0, :cond_2

    .line 35
    .line 36
    iget-object v0, p0, Laz;->p:Lac;

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Laz;->ab(Lac;)Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-nez v0, :cond_3

    .line 43
    .line 44
    :cond_2
    move v3, v1

    .line 45
    :cond_3
    invoke-static {v2}, Laz;->Z(I)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-eqz v0, :cond_4

    .line 50
    .line 51
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    :cond_4
    iget-object p0, p0, Laz;->g:Lnd;

    .line 55
    .line 56
    invoke-virtual {p0, v3}, Lnd;->g(Z)V

    .line 57
    .line 58
    .line 59
    :goto_0
    return-void

    .line 60
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 61
    throw p0

    .line 62
    :catchall_0
    move-exception p0

    .line 63
    goto :goto_1
.end method

.method final V(Landroid/view/MenuItem;)Z
    .locals 3

    .line 1
    iget v0, p0, Laz;->m:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-lez v0, :cond_2

    .line 5
    .line 6
    iget-object p0, p0, Laz;->b:Lbh;

    .line 7
    .line 8
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lac;

    .line 27
    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    iget-boolean v2, v0, Lac;->J:Z

    .line 31
    .line 32
    if-nez v2, :cond_0

    .line 33
    .line 34
    iget-object v0, v0, Lac;->E:Laz;

    .line 35
    .line 36
    invoke-virtual {v0, p1}, Laz;->V(Landroid/view/MenuItem;)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    goto :goto_1

    .line 41
    :cond_0
    move v0, v1

    .line 42
    :goto_1
    if-eqz v0, :cond_1

    .line 43
    .line 44
    const/4 v1, 0x1

    .line 45
    goto :goto_2

    .line 46
    :cond_1
    goto :goto_0

    .line 47
    :cond_2
    :goto_2
    return v1
.end method

.method public final W(Landroid/view/Menu;Landroid/view/MenuInflater;)Z
    .locals 8

    .line 1
    iget v0, p0, Laz;->m:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-lez v0, :cond_6

    .line 5
    .line 6
    iget-object v0, p0, Laz;->b:Lbh;

    .line 7
    .line 8
    invoke-virtual {v0}, Lbh;->g()Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const/4 v2, 0x0

    .line 17
    move v3, v1

    .line 18
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    if-eqz v4, :cond_3

    .line 23
    .line 24
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    check-cast v4, Lac;

    .line 29
    .line 30
    if-eqz v4, :cond_2

    .line 31
    .line 32
    invoke-static {v4}, Laz;->ag(Lac;)Z

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    if-eqz v5, :cond_2

    .line 37
    .line 38
    iget-boolean v5, v4, Lac;->J:Z

    .line 39
    .line 40
    if-nez v5, :cond_2

    .line 41
    .line 42
    iget-boolean v5, v4, Lac;->N:Z

    .line 43
    .line 44
    const/4 v6, 0x1

    .line 45
    if-eqz v5, :cond_0

    .line 46
    .line 47
    iget-boolean v5, v4, Lac;->O:Z

    .line 48
    .line 49
    if-eqz v5, :cond_0

    .line 50
    .line 51
    invoke-virtual {v4, p1, p2}, Lac;->Y(Landroid/view/Menu;Landroid/view/MenuInflater;)V

    .line 52
    .line 53
    .line 54
    move v5, v6

    .line 55
    goto :goto_1

    .line 56
    :cond_0
    move v5, v1

    .line 57
    :goto_1
    iget-object v7, v4, Lac;->E:Laz;

    .line 58
    .line 59
    invoke-virtual {v7, p1, p2}, Laz;->W(Landroid/view/Menu;Landroid/view/MenuInflater;)Z

    .line 60
    .line 61
    .line 62
    move-result v7

    .line 63
    or-int/2addr v5, v7

    .line 64
    if-eqz v5, :cond_2

    .line 65
    .line 66
    if-nez v2, :cond_1

    .line 67
    .line 68
    new-instance v2, Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 71
    .line 72
    .line 73
    :cond_1
    invoke-virtual {v2, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move v3, v6

    .line 77
    :cond_2
    goto :goto_0

    .line 78
    :cond_3
    iget-object p1, p0, Laz;->C:Ljava/util/ArrayList;

    .line 79
    .line 80
    if-eqz p1, :cond_5

    .line 81
    .line 82
    :goto_2
    iget-object p1, p0, Laz;->C:Ljava/util/ArrayList;

    .line 83
    .line 84
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    if-ge v1, p1, :cond_5

    .line 89
    .line 90
    iget-object p1, p0, Laz;->C:Ljava/util/ArrayList;

    .line 91
    .line 92
    invoke-virtual {p1, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    check-cast p1, Lac;

    .line 97
    .line 98
    if-eqz v2, :cond_4

    .line 99
    .line 100
    invoke-virtual {v2, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    :cond_4
    add-int/lit8 v1, v1, 0x1

    .line 104
    .line 105
    goto :goto_2

    .line 106
    :cond_5
    iput-object v2, p0, Laz;->C:Ljava/util/ArrayList;

    .line 107
    .line 108
    move v1, v3

    .line 109
    :cond_6
    return v1
.end method

.method public final X(Landroid/view/MenuItem;)Z
    .locals 4

    .line 1
    iget v0, p0, Laz;->m:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-lez v0, :cond_3

    .line 5
    .line 6
    iget-object p0, p0, Laz;->b:Lbh;

    .line 7
    .line 8
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_3

    .line 21
    .line 22
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lac;

    .line 27
    .line 28
    if-eqz v0, :cond_2

    .line 29
    .line 30
    iget-boolean v2, v0, Lac;->J:Z

    .line 31
    .line 32
    const/4 v3, 0x1

    .line 33
    if-nez v2, :cond_1

    .line 34
    .line 35
    iget-boolean v2, v0, Lac;->N:Z

    .line 36
    .line 37
    if-eqz v2, :cond_0

    .line 38
    .line 39
    iget-boolean v2, v0, Lac;->O:Z

    .line 40
    .line 41
    if-eqz v2, :cond_0

    .line 42
    .line 43
    invoke-virtual {v0, p1}, Lac;->at(Landroid/view/MenuItem;)Z

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    if-eqz v2, :cond_0

    .line 48
    .line 49
    move v0, v3

    .line 50
    goto :goto_1

    .line 51
    :cond_0
    iget-object v0, v0, Lac;->E:Laz;

    .line 52
    .line 53
    invoke-virtual {v0, p1}, Laz;->X(Landroid/view/MenuItem;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    move v0, v1

    .line 59
    :goto_1
    if-eqz v0, :cond_2

    .line 60
    .line 61
    move v1, v3

    .line 62
    goto :goto_2

    .line 63
    :cond_2
    goto :goto_0

    .line 64
    :cond_3
    :goto_2
    return v1
.end method

.method public final Y(Landroid/view/Menu;)Z
    .locals 5

    .line 1
    iget v0, p0, Laz;->m:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-lez v0, :cond_3

    .line 5
    .line 6
    iget-object p0, p0, Laz;->b:Lbh;

    .line 7
    .line 8
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    move v0, v1

    .line 17
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_2

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Lac;

    .line 28
    .line 29
    if-eqz v2, :cond_1

    .line 30
    .line 31
    invoke-static {v2}, Laz;->ag(Lac;)Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    if-eqz v3, :cond_1

    .line 36
    .line 37
    iget-boolean v3, v2, Lac;->J:Z

    .line 38
    .line 39
    if-nez v3, :cond_1

    .line 40
    .line 41
    iget-boolean v3, v2, Lac;->N:Z

    .line 42
    .line 43
    const/4 v4, 0x1

    .line 44
    if-eqz v3, :cond_0

    .line 45
    .line 46
    iget-boolean v3, v2, Lac;->O:Z

    .line 47
    .line 48
    if-eqz v3, :cond_0

    .line 49
    .line 50
    move v3, v4

    .line 51
    goto :goto_1

    .line 52
    :cond_0
    move v3, v1

    .line 53
    :goto_1
    iget-object v2, v2, Lac;->E:Laz;

    .line 54
    .line 55
    invoke-virtual {v2, p1}, Laz;->Y(Landroid/view/Menu;)Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    or-int/2addr v3, v2

    .line 60
    if-eqz v3, :cond_1

    .line 61
    .line 62
    move v0, v4

    .line 63
    :cond_1
    goto :goto_0

    .line 64
    :cond_2
    move v1, v0

    .line 65
    :cond_3
    return v1
.end method

.method public final a()I
    .locals 1

    .line 1
    iget-object v0, p0, Laz;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object p0, p0, Laz;->e:Lc;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    add-int/2addr v0, p0

    .line 15
    return v0
.end method

.method public final aa()Z
    .locals 2

    .line 1
    iget-object p0, p0, Laz;->p:Lac;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    invoke-virtual {p0}, Lac;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Lac;->G()Laz;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {p0}, Laz;->aa()Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-nez p0, :cond_1

    .line 21
    .line 22
    :cond_0
    const/4 v0, 0x0

    .line 23
    :cond_1
    return v0
.end method

.method final ab(Lac;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    iget-object v1, p1, Lac;->C:Laz;

    .line 5
    .line 6
    iget-object v2, v1, Laz;->q:Lac;

    .line 7
    .line 8
    invoke-virtual {p1, v2}, Lac;->equals(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    iget-object p1, v1, Laz;->p:Lac;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Laz;->ab(Lac;)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-nez p0, :cond_1

    .line 21
    .line 22
    :cond_0
    const/4 v0, 0x0

    .line 23
    :cond_1
    return v0
.end method

.method public final ac()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Laz;->v:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Laz;->w:Z

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method public final ad()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0}, Laz;->aj(Z)V

    .line 3
    .line 4
    .line 5
    invoke-direct {p0}, Laz;->au()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method final ah(Ljava/util/ArrayList;Ljava/util/ArrayList;II)Z
    .locals 4

    .line 1
    iget-object v0, p0, Laz;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, -0x1

    .line 9
    if-nez v0, :cond_2

    .line 10
    .line 11
    if-gez p3, :cond_1

    .line 12
    .line 13
    if-eqz p4, :cond_0

    .line 14
    .line 15
    move p3, v1

    .line 16
    goto :goto_2

    .line 17
    :cond_0
    iget-object p3, p0, Laz;->c:Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-virtual {p3}, Ljava/util/ArrayList;->size()I

    .line 20
    .line 21
    .line 22
    move-result p3

    .line 23
    add-int/2addr p3, v2

    .line 24
    goto :goto_2

    .line 25
    :cond_1
    iget-object v0, p0, Laz;->c:Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    add-int/2addr v0, v2

    .line 32
    :goto_0
    if-ltz v0, :cond_6

    .line 33
    .line 34
    iget-object v3, p0, Laz;->c:Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-virtual {v3, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Lc;

    .line 41
    .line 42
    iget v3, v3, Lc;->c:I

    .line 43
    .line 44
    if-ne p3, v3, :cond_5

    .line 45
    .line 46
    if-nez p4, :cond_4

    .line 47
    .line 48
    iget-object p3, p0, Laz;->c:Ljava/util/ArrayList;

    .line 49
    .line 50
    invoke-virtual {p3}, Ljava/util/ArrayList;->size()I

    .line 51
    .line 52
    .line 53
    move-result p3

    .line 54
    add-int/2addr p3, v2

    .line 55
    if-ne v0, p3, :cond_3

    .line 56
    .line 57
    :cond_2
    move p3, v2

    .line 58
    goto :goto_2

    .line 59
    :cond_3
    add-int/lit8 p3, v0, 0x1

    .line 60
    .line 61
    goto :goto_2

    .line 62
    :cond_4
    :goto_1
    if-lez v0, :cond_6

    .line 63
    .line 64
    iget-object p4, p0, Laz;->c:Ljava/util/ArrayList;

    .line 65
    .line 66
    add-int/lit8 v3, v0, -0x1

    .line 67
    .line 68
    invoke-virtual {p4, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p4

    .line 72
    check-cast p4, Lc;

    .line 73
    .line 74
    iget p4, p4, Lc;->c:I

    .line 75
    .line 76
    if-ne p3, p4, :cond_6

    .line 77
    .line 78
    move v0, v3

    .line 79
    goto :goto_1

    .line 80
    :cond_5
    add-int/lit8 v0, v0, -0x1

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_6
    move p3, v0

    .line 84
    :goto_2
    if-ltz p3, :cond_8

    .line 85
    .line 86
    iget-object p4, p0, Laz;->c:Ljava/util/ArrayList;

    .line 87
    .line 88
    invoke-virtual {p4}, Ljava/util/ArrayList;->size()I

    .line 89
    .line 90
    .line 91
    move-result p4

    .line 92
    add-int/2addr p4, v2

    .line 93
    :goto_3
    if-lt p4, p3, :cond_7

    .line 94
    .line 95
    iget-object v0, p0, Laz;->c:Ljava/util/ArrayList;

    .line 96
    .line 97
    invoke-virtual {v0, p4}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Lc;

    .line 102
    .line 103
    invoke-virtual {p1, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 107
    .line 108
    invoke-virtual {p2, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    add-int/lit8 p4, p4, -0x1

    .line 112
    .line 113
    goto :goto_3

    .line 114
    :cond_7
    const/4 v1, 0x1

    .line 115
    :cond_8
    return v1
.end method

.method public final aj(Z)V
    .locals 7

    .line 1
    invoke-direct {p0, p1}, Laz;->as(Z)V

    .line 2
    .line 3
    .line 4
    iget-boolean p1, p0, Laz;->f:Z

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    if-nez p1, :cond_3

    .line 8
    .line 9
    iget-object p1, p0, Laz;->e:Lc;

    .line 10
    .line 11
    if-eqz p1, :cond_3

    .line 12
    .line 13
    iput-boolean v0, p1, Lc;->b:Z

    .line 14
    .line 15
    invoke-virtual {p1}, Lc;->b()V

    .line 16
    .line 17
    .line 18
    const/4 p1, 0x3

    .line 19
    invoke-static {p1}, Laz;->Z(I)Z

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    iget-object p1, p0, Laz;->e:Lc;

    .line 26
    .line 27
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    iget-object p1, p0, Laz;->a:Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    :cond_0
    iget-object p1, p0, Laz;->e:Lc;

    .line 36
    .line 37
    invoke-virtual {p1, v0, v0}, Lc;->h(ZZ)V

    .line 38
    .line 39
    .line 40
    iget-object p1, p0, Laz;->a:Ljava/util/ArrayList;

    .line 41
    .line 42
    iget-object v1, p0, Laz;->e:Lc;

    .line 43
    .line 44
    invoke-virtual {p1, v0, v1}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    iget-object p1, p0, Laz;->e:Lc;

    .line 48
    .line 49
    iget-object p1, p1, Lc;->d:Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    move v2, v0

    .line 56
    :goto_0
    if-ge v2, v1, :cond_2

    .line 57
    .line 58
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    check-cast v3, Lbi;

    .line 63
    .line 64
    iget-object v3, v3, Lbi;->b:Lac;

    .line 65
    .line 66
    if-eqz v3, :cond_1

    .line 67
    .line 68
    iput-boolean v0, v3, Lac;->u:Z

    .line 69
    .line 70
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_2
    const/4 p1, 0x0

    .line 74
    iput-object p1, p0, Laz;->e:Lc;

    .line 75
    .line 76
    :cond_3
    :goto_1
    iget-object p1, p0, Laz;->L:Ljava/util/ArrayList;

    .line 77
    .line 78
    iget-object v1, p0, Laz;->M:Ljava/util/ArrayList;

    .line 79
    .line 80
    iget-object v2, p0, Laz;->a:Ljava/util/ArrayList;

    .line 81
    .line 82
    monitor-enter v2

    .line 83
    :try_start_0
    invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eqz v3, :cond_4

    .line 88
    .line 89
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 90
    goto :goto_3

    .line 91
    :cond_4
    :try_start_1
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    move v4, v0

    .line 96
    move v5, v4

    .line 97
    :goto_2
    if-ge v4, v3, :cond_5

    .line 98
    .line 99
    invoke-virtual {v2, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v6

    .line 103
    check-cast v6, Law;

    .line 104
    .line 105
    invoke-interface {v6, p1, v1}, Law;->g(Ljava/util/ArrayList;Ljava/util/ArrayList;)Z

    .line 106
    .line 107
    .line 108
    move-result v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 109
    or-int/2addr v5, v6

    .line 110
    add-int/lit8 v4, v4, 0x1

    .line 111
    .line 112
    goto :goto_2

    .line 113
    :cond_5
    :try_start_2
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 114
    .line 115
    .line 116
    iget-object p1, p0, Laz;->n:Lak;

    .line 117
    .line 118
    iget-object p1, p1, Lak;->d:Landroid/os/Handler;

    .line 119
    .line 120
    iget-object v1, p0, Laz;->O:Ljava/lang/Runnable;

    .line 121
    .line 122
    invoke-virtual {p1, v1}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 123
    .line 124
    .line 125
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 126
    if-eqz v5, :cond_6

    .line 127
    .line 128
    const/4 p1, 0x1

    .line 129
    iput-boolean p1, p0, Laz;->B:Z

    .line 130
    .line 131
    :try_start_3
    iget-object p1, p0, Laz;->L:Ljava/util/ArrayList;

    .line 132
    .line 133
    iget-object v1, p0, Laz;->M:Ljava/util/ArrayList;

    .line 134
    .line 135
    invoke-direct {p0, p1, v1}, Laz;->av(Ljava/util/ArrayList;Ljava/util/ArrayList;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 136
    .line 137
    .line 138
    invoke-direct {p0}, Laz;->aq()V

    .line 139
    .line 140
    .line 141
    goto :goto_1

    .line 142
    :catchall_0
    move-exception p1

    .line 143
    invoke-direct {p0}, Laz;->aq()V

    .line 144
    .line 145
    .line 146
    throw p1

    .line 147
    :cond_6
    :goto_3
    invoke-virtual {p0}, Laz;->U()V

    .line 148
    .line 149
    .line 150
    invoke-direct {p0}, Laz;->ar()V

    .line 151
    .line 152
    .line 153
    iget-object p0, p0, Laz;->b:Lbh;

    .line 154
    .line 155
    invoke-virtual {p0}, Lbh;->i()V

    .line 156
    .line 157
    .line 158
    return-void

    .line 159
    :catchall_1
    move-exception p1

    .line 160
    :try_start_4
    iget-object v0, p0, Laz;->a:Ljava/util/ArrayList;

    .line 161
    .line 162
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 163
    .line 164
    .line 165
    iget-object v0, p0, Laz;->n:Lak;

    .line 166
    .line 167
    iget-object v0, v0, Lak;->d:Landroid/os/Handler;

    .line 168
    .line 169
    iget-object p0, p0, Laz;->O:Ljava/lang/Runnable;

    .line 170
    .line 171
    invoke-virtual {v0, p0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 172
    .line 173
    .line 174
    throw p1

    .line 175
    :goto_4
    monitor-exit v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 176
    throw p0

    .line 177
    :catchall_2
    move-exception p0

    .line 178
    goto :goto_4
.end method

.method public final ak(I)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Laz;->aj(Z)V

    .line 3
    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    invoke-direct {p0, v1}, Laz;->as(Z)V

    .line 7
    .line 8
    .line 9
    iget-object v2, p0, Laz;->q:Lac;

    .line 10
    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    invoke-virtual {v2}, Lac;->F()Laz;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v2, v0}, Laz;->ak(I)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-nez v0, :cond_2

    .line 22
    .line 23
    :cond_0
    iget-object v0, p0, Laz;->L:Ljava/util/ArrayList;

    .line 24
    .line 25
    iget-object v2, p0, Laz;->M:Ljava/util/ArrayList;

    .line 26
    .line 27
    const/4 v3, -0x1

    .line 28
    invoke-virtual {p0, v0, v2, v3, p1}, Laz;->ah(Ljava/util/ArrayList;Ljava/util/ArrayList;II)Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_1

    .line 33
    .line 34
    iput-boolean v1, p0, Laz;->B:Z

    .line 35
    .line 36
    :try_start_0
    iget-object v0, p0, Laz;->L:Ljava/util/ArrayList;

    .line 37
    .line 38
    iget-object v1, p0, Laz;->M:Ljava/util/ArrayList;

    .line 39
    .line 40
    invoke-direct {p0, v0, v1}, Laz;->av(Ljava/util/ArrayList;Ljava/util/ArrayList;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    .line 42
    .line 43
    invoke-direct {p0}, Laz;->aq()V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :catchall_0
    move-exception p1

    .line 48
    invoke-direct {p0}, Laz;->aq()V

    .line 49
    .line 50
    .line 51
    throw p1

    .line 52
    :cond_1
    :goto_0
    invoke-virtual {p0}, Laz;->U()V

    .line 53
    .line 54
    .line 55
    invoke-direct {p0}, Laz;->ar()V

    .line 56
    .line 57
    .line 58
    iget-object p0, p0, Laz;->b:Lbh;

    .line 59
    .line 60
    invoke-virtual {p0}, Lbh;->i()V

    .line 61
    .line 62
    .line 63
    move v1, p1

    .line 64
    :cond_2
    return v1
.end method

.method public final al(La;Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Laz;->A:Ljcv;

    .line 2
    .line 3
    iget-object p0, p0, Ljcv;->a:Ljava/lang/Object;

    .line 4
    .line 5
    new-instance v0, Lmoc;

    .line 6
    .line 7
    invoke-direct {v0, p1, p2}, Lmoc;-><init>(La;Z)V

    .line 8
    .line 9
    .line 10
    check-cast p0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 11
    .line 12
    invoke-virtual {p0, v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method final am()Lbou;
    .locals 1

    .line 1
    iget-object v0, p0, Laz;->p:Lac;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, v0, Lac;->C:Laz;

    .line 6
    .line 7
    invoke-virtual {p0}, Laz;->am()Lbou;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Laz;->P:Lbou;

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method final b()Landroid/os/Bundle;
    .locals 13

    .line 1
    new-instance v0, Landroid/os/Bundle;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Laz;->au()V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Laz;->H()V

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    invoke-virtual {p0, v1}, Laz;->aj(Z)V

    .line 14
    .line 15
    .line 16
    iput-boolean v1, p0, Laz;->v:Z

    .line 17
    .line 18
    iget-object v2, p0, Laz;->y:Lbb;

    .line 19
    .line 20
    iput-boolean v1, v2, Lbb;->g:Z

    .line 21
    .line 22
    new-instance v1, Ljava/util/ArrayList;

    .line 23
    .line 24
    iget-object v2, p0, Laz;->b:Lbh;

    .line 25
    .line 26
    iget-object v3, v2, Lbh;->b:Ljava/util/HashMap;

    .line 27
    .line 28
    invoke-virtual {v3}, Ljava/util/HashMap;->size()I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    invoke-direct {v1, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v3}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-interface {v3}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    const/4 v5, 0x0

    .line 48
    const/4 v6, 0x2

    .line 49
    if-eqz v4, :cond_9

    .line 50
    .line 51
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    check-cast v4, Lbg;

    .line 56
    .line 57
    if-eqz v4, :cond_8

    .line 58
    .line 59
    iget-object v7, v4, Lbg;->a:Lac;

    .line 60
    .line 61
    iget-object v8, v7, Lac;->m:Ljava/lang/String;

    .line 62
    .line 63
    new-instance v9, Landroid/os/Bundle;

    .line 64
    .line 65
    invoke-direct {v9}, Landroid/os/Bundle;-><init>()V

    .line 66
    .line 67
    .line 68
    iget v10, v7, Lac;->h:I

    .line 69
    .line 70
    const/4 v11, -0x1

    .line 71
    if-ne v10, v11, :cond_0

    .line 72
    .line 73
    iget-object v10, v7, Lac;->i:Landroid/os/Bundle;

    .line 74
    .line 75
    if-eqz v10, :cond_0

    .line 76
    .line 77
    invoke-virtual {v9, v10}, Landroid/os/Bundle;->putAll(Landroid/os/Bundle;)V

    .line 78
    .line 79
    .line 80
    :cond_0
    new-instance v10, Lbf;

    .line 81
    .line 82
    invoke-direct {v10, v7}, Lbf;-><init>(Lac;)V

    .line 83
    .line 84
    .line 85
    const-string v11, "state"

    .line 86
    .line 87
    invoke-virtual {v9, v11, v10}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 88
    .line 89
    .line 90
    iget v10, v7, Lac;->h:I

    .line 91
    .line 92
    if-lez v10, :cond_6

    .line 93
    .line 94
    new-instance v10, Landroid/os/Bundle;

    .line 95
    .line 96
    invoke-direct {v10}, Landroid/os/Bundle;-><init>()V

    .line 97
    .line 98
    .line 99
    new-instance v11, Ls;

    .line 100
    .line 101
    invoke-direct {v11, v7, v10, v5}, Ls;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 102
    .line 103
    .line 104
    iget-object v12, v7, Lac;->ag:La;

    .line 105
    .line 106
    invoke-static {v11}, La;->bl(Ljava/lang/Runnable;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v10}, Landroid/os/Bundle;->isEmpty()Z

    .line 110
    .line 111
    .line 112
    move-result v11

    .line 113
    if-nez v11, :cond_1

    .line 114
    .line 115
    const-string v11, "savedInstanceState"

    .line 116
    .line 117
    invoke-virtual {v9, v11, v10}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 118
    .line 119
    .line 120
    :cond_1
    iget-object v11, v4, Lbg;->c:Ljcv;

    .line 121
    .line 122
    invoke-virtual {v11, v7, v10, v5}, Ljcv;->y(Lac;Landroid/os/Bundle;Z)V

    .line 123
    .line 124
    .line 125
    new-instance v5, Landroid/os/Bundle;

    .line 126
    .line 127
    invoke-direct {v5}, Landroid/os/Bundle;-><init>()V

    .line 128
    .line 129
    .line 130
    iget-object v10, v7, Lac;->ah:Llut;

    .line 131
    .line 132
    invoke-virtual {v10, v5}, Llut;->Q(Landroid/os/Bundle;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v5}, Landroid/os/Bundle;->isEmpty()Z

    .line 136
    .line 137
    .line 138
    move-result v10

    .line 139
    if-nez v10, :cond_2

    .line 140
    .line 141
    const-string v10, "registryState"

    .line 142
    .line 143
    invoke-virtual {v9, v10, v5}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 144
    .line 145
    .line 146
    :cond_2
    iget-object v5, v7, Lac;->E:Laz;

    .line 147
    .line 148
    invoke-virtual {v5}, Laz;->b()Landroid/os/Bundle;

    .line 149
    .line 150
    .line 151
    move-result-object v5

    .line 152
    invoke-virtual {v5}, Landroid/os/Bundle;->isEmpty()Z

    .line 153
    .line 154
    .line 155
    move-result v10

    .line 156
    if-nez v10, :cond_3

    .line 157
    .line 158
    const-string v10, "childFragmentManager"

    .line 159
    .line 160
    invoke-virtual {v9, v10, v5}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 161
    .line 162
    .line 163
    :cond_3
    iget-object v5, v7, Lac;->R:Landroid/view/View;

    .line 164
    .line 165
    if-eqz v5, :cond_4

    .line 166
    .line 167
    invoke-virtual {v4}, Lbg;->f()V

    .line 168
    .line 169
    .line 170
    :cond_4
    iget-object v4, v7, Lac;->j:Landroid/util/SparseArray;

    .line 171
    .line 172
    if-eqz v4, :cond_5

    .line 173
    .line 174
    const-string v5, "viewState"

    .line 175
    .line 176
    invoke-virtual {v9, v5, v4}, Landroid/os/Bundle;->putSparseParcelableArray(Ljava/lang/String;Landroid/util/SparseArray;)V

    .line 177
    .line 178
    .line 179
    :cond_5
    iget-object v4, v7, Lac;->k:Landroid/os/Bundle;

    .line 180
    .line 181
    if-eqz v4, :cond_6

    .line 182
    .line 183
    const-string v5, "viewRegistryState"

    .line 184
    .line 185
    invoke-virtual {v9, v5, v4}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 186
    .line 187
    .line 188
    :cond_6
    iget-object v4, v7, Lac;->n:Landroid/os/Bundle;

    .line 189
    .line 190
    if-eqz v4, :cond_7

    .line 191
    .line 192
    const-string v5, "arguments"

    .line 193
    .line 194
    invoke-virtual {v9, v5, v4}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 195
    .line 196
    .line 197
    :cond_7
    invoke-virtual {v2, v8, v9}, Lbh;->a(Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 198
    .line 199
    .line 200
    iget-object v4, v7, Lac;->m:Ljava/lang/String;

    .line 201
    .line 202
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    invoke-static {v6}, Laz;->Z(I)Z

    .line 206
    .line 207
    .line 208
    move-result v4

    .line 209
    if-eqz v4, :cond_8

    .line 210
    .line 211
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    iget-object v4, v7, Lac;->i:Landroid/os/Bundle;

    .line 215
    .line 216
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    :cond_8
    goto/16 :goto_0

    .line 220
    .line 221
    :cond_9
    iget-object v3, v2, Lbh;->c:Ljava/util/HashMap;

    .line 222
    .line 223
    invoke-virtual {v3}, Ljava/util/HashMap;->isEmpty()Z

    .line 224
    .line 225
    .line 226
    move-result v4

    .line 227
    if-eqz v4, :cond_a

    .line 228
    .line 229
    invoke-static {v6}, Laz;->Z(I)Z

    .line 230
    .line 231
    .line 232
    return-object v0

    .line 233
    :cond_a
    iget-object v2, v2, Lbh;->a:Ljava/util/ArrayList;

    .line 234
    .line 235
    monitor-enter v2

    .line 236
    :try_start_0
    invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 237
    .line 238
    .line 239
    move-result v4

    .line 240
    const/4 v7, 0x0

    .line 241
    if-eqz v4, :cond_b

    .line 242
    .line 243
    monitor-exit v2

    .line 244
    move-object v4, v7

    .line 245
    goto :goto_2

    .line 246
    :cond_b
    new-instance v4, Ljava/util/ArrayList;

    .line 247
    .line 248
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 249
    .line 250
    .line 251
    move-result v8

    .line 252
    invoke-direct {v4, v8}, Ljava/util/ArrayList;-><init>(I)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v2}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 256
    .line 257
    .line 258
    move-result-object v8

    .line 259
    :goto_1
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 260
    .line 261
    .line 262
    move-result v9

    .line 263
    if-eqz v9, :cond_d

    .line 264
    .line 265
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v9

    .line 269
    check-cast v9, Lac;

    .line 270
    .line 271
    iget-object v10, v9, Lac;->m:Ljava/lang/String;

    .line 272
    .line 273
    invoke-virtual {v4, v10}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 274
    .line 275
    .line 276
    invoke-static {v6}, Laz;->Z(I)Z

    .line 277
    .line 278
    .line 279
    move-result v10

    .line 280
    if-eqz v10, :cond_c

    .line 281
    .line 282
    iget-object v10, v9, Lac;->m:Ljava/lang/String;

    .line 283
    .line 284
    invoke-static {v9}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 285
    .line 286
    .line 287
    :cond_c
    goto :goto_1

    .line 288
    :cond_d
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 289
    :goto_2
    iget-object v2, p0, Laz;->c:Ljava/util/ArrayList;

    .line 290
    .line 291
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 292
    .line 293
    .line 294
    move-result v2

    .line 295
    if-lez v2, :cond_f

    .line 296
    .line 297
    new-array v7, v2, [Ld;

    .line 298
    .line 299
    :goto_3
    if-ge v5, v2, :cond_f

    .line 300
    .line 301
    new-instance v8, Ld;

    .line 302
    .line 303
    iget-object v9, p0, Laz;->c:Ljava/util/ArrayList;

    .line 304
    .line 305
    invoke-virtual {v9, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object v9

    .line 309
    check-cast v9, Lc;

    .line 310
    .line 311
    invoke-direct {v8, v9}, Ld;-><init>(Lc;)V

    .line 312
    .line 313
    .line 314
    aput-object v8, v7, v5

    .line 315
    .line 316
    invoke-static {v6}, Laz;->Z(I)Z

    .line 317
    .line 318
    .line 319
    move-result v8

    .line 320
    if-eqz v8, :cond_e

    .line 321
    .line 322
    iget-object v8, p0, Laz;->c:Ljava/util/ArrayList;

    .line 323
    .line 324
    invoke-virtual {v8, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 325
    .line 326
    .line 327
    move-result-object v8

    .line 328
    invoke-static {v8}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 329
    .line 330
    .line 331
    :cond_e
    add-int/lit8 v5, v5, 0x1

    .line 332
    .line 333
    goto :goto_3

    .line 334
    :cond_f
    new-instance v2, Lba;

    .line 335
    .line 336
    invoke-direct {v2}, Lba;-><init>()V

    .line 337
    .line 338
    .line 339
    iput-object v1, v2, Lba;->a:Ljava/util/ArrayList;

    .line 340
    .line 341
    iput-object v4, v2, Lba;->b:Ljava/util/ArrayList;

    .line 342
    .line 343
    iput-object v7, v2, Lba;->c:[Ld;

    .line 344
    .line 345
    iget-object v1, p0, Laz;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 346
    .line 347
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 348
    .line 349
    .line 350
    move-result v1

    .line 351
    iput v1, v2, Lba;->d:I

    .line 352
    .line 353
    iget-object v1, p0, Laz;->q:Lac;

    .line 354
    .line 355
    if-eqz v1, :cond_10

    .line 356
    .line 357
    iget-object v1, v1, Lac;->m:Ljava/lang/String;

    .line 358
    .line 359
    iput-object v1, v2, Lba;->e:Ljava/lang/String;

    .line 360
    .line 361
    :cond_10
    iget-object v1, v2, Lba;->f:Ljava/util/ArrayList;

    .line 362
    .line 363
    iget-object v4, p0, Laz;->D:Ljava/util/Map;

    .line 364
    .line 365
    invoke-interface {v4}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 366
    .line 367
    .line 368
    move-result-object v5

    .line 369
    invoke-virtual {v1, v5}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 370
    .line 371
    .line 372
    iget-object v1, v2, Lba;->g:Ljava/util/ArrayList;

    .line 373
    .line 374
    invoke-interface {v4}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 375
    .line 376
    .line 377
    move-result-object v4

    .line 378
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 379
    .line 380
    .line 381
    new-instance v1, Ljava/util/ArrayList;

    .line 382
    .line 383
    iget-object v4, p0, Laz;->t:Ljava/util/ArrayDeque;

    .line 384
    .line 385
    invoke-direct {v1, v4}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 386
    .line 387
    .line 388
    iput-object v1, v2, Lba;->h:Ljava/util/ArrayList;

    .line 389
    .line 390
    const-string v1, "state"

    .line 391
    .line 392
    invoke-virtual {v0, v1, v2}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 393
    .line 394
    .line 395
    iget-object p0, p0, Laz;->i:Ljava/util/Map;

    .line 396
    .line 397
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 398
    .line 399
    .line 400
    move-result-object v1

    .line 401
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 402
    .line 403
    .line 404
    move-result-object v1

    .line 405
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 406
    .line 407
    .line 408
    move-result v2

    .line 409
    if-eqz v2, :cond_11

    .line 410
    .line 411
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object v2

    .line 415
    check-cast v2, Ljava/lang/String;

    .line 416
    .line 417
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 418
    .line 419
    .line 420
    move-result-object v4

    .line 421
    invoke-interface {p0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 422
    .line 423
    .line 424
    move-result-object v2

    .line 425
    check-cast v2, Landroid/os/Bundle;

    .line 426
    .line 427
    const-string v5, "result_"

    .line 428
    .line 429
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 430
    .line 431
    .line 432
    move-result-object v4

    .line 433
    invoke-virtual {v0, v4, v2}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 434
    .line 435
    .line 436
    goto :goto_4

    .line 437
    :cond_11
    invoke-virtual {v3}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 438
    .line 439
    .line 440
    move-result-object p0

    .line 441
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 442
    .line 443
    .line 444
    move-result-object p0

    .line 445
    :goto_5
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 446
    .line 447
    .line 448
    move-result v1

    .line 449
    if-eqz v1, :cond_12

    .line 450
    .line 451
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    move-result-object v1

    .line 455
    check-cast v1, Ljava/lang/String;

    .line 456
    .line 457
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object v2

    .line 461
    invoke-virtual {v3, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 462
    .line 463
    .line 464
    move-result-object v1

    .line 465
    check-cast v1, Landroid/os/Bundle;

    .line 466
    .line 467
    const-string v4, "fragment_"

    .line 468
    .line 469
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 470
    .line 471
    .line 472
    move-result-object v2

    .line 473
    invoke-virtual {v0, v2, v1}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 474
    .line 475
    .line 476
    goto :goto_5

    .line 477
    :cond_12
    return-object v0

    .line 478
    :goto_6
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 479
    throw p0

    .line 480
    :catchall_0
    move-exception p0

    .line 481
    goto :goto_6
.end method

.method final c(Ljava/lang/String;)Lac;
    .locals 0

    .line 1
    iget-object p0, p0, Laz;->b:Lbh;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbh;->b(Ljava/lang/String;)Lac;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final d(I)Lac;
    .locals 4

    .line 1
    iget-object p0, p0, Laz;->b:Lbh;

    .line 2
    .line 3
    iget-object v0, p0, Lbh;->a:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-int/lit8 v1, v1, -0x1

    .line 10
    .line 11
    :goto_0
    if-ltz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Lac;

    .line 18
    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    iget v3, v2, Lac;->G:I

    .line 22
    .line 23
    if-eq v3, p1, :cond_4

    .line 24
    .line 25
    :cond_0
    add-int/lit8 v1, v1, -0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    iget-object p0, p0, Lbh;->b:Ljava/util/HashMap;

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-eqz v0, :cond_3

    .line 43
    .line 44
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Lbg;

    .line 49
    .line 50
    if-eqz v0, :cond_2

    .line 51
    .line 52
    iget-object v2, v0, Lbg;->a:Lac;

    .line 53
    .line 54
    iget v0, v2, Lac;->G:I

    .line 55
    .line 56
    if-eq v0, p1, :cond_4

    .line 57
    .line 58
    :cond_2
    goto :goto_1

    .line 59
    :cond_3
    const/4 v2, 0x0

    .line 60
    :cond_4
    return-object v2
.end method

.method public final e(Ljava/lang/String;)Lac;
    .locals 4

    .line 1
    iget-object p0, p0, Laz;->b:Lbh;

    .line 2
    .line 3
    iget-object v0, p0, Lbh;->a:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-int/lit8 v1, v1, -0x1

    .line 10
    .line 11
    :goto_0
    if-ltz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Lac;

    .line 18
    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    iget-object v3, v2, Lac;->I:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {p1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-nez v3, :cond_4

    .line 28
    .line 29
    :cond_0
    add-int/lit8 v1, v1, -0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object p0, p0, Lbh;->b:Ljava/util/HashMap;

    .line 33
    .line 34
    invoke-virtual {p0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_3

    .line 47
    .line 48
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v0, Lbg;

    .line 53
    .line 54
    if-eqz v0, :cond_2

    .line 55
    .line 56
    iget-object v2, v0, Lbg;->a:Lac;

    .line 57
    .line 58
    iget-object v0, v2, Lac;->I:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-nez v0, :cond_4

    .line 65
    .line 66
    :cond_2
    goto :goto_1

    .line 67
    :cond_3
    const/4 v2, 0x0

    .line 68
    :cond_4
    return-object v2
.end method

.method public final g()Laj;
    .locals 1

    .line 1
    iget-object v0, p0, Laz;->p:Lac;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, v0, Lac;->C:Laz;

    .line 6
    .line 7
    invoke-virtual {p0}, Laz;->g()Laj;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Laz;->I:Laj;

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method final h(Lac;)Lbg;
    .locals 3

    .line 1
    iget-object v0, p1, Lac;->Y:Ljava/lang/String;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p1, v0}, Lbyt;->a(Lac;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x2

    .line 9
    invoke-static {v0}, Laz;->Z(I)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    :cond_1
    invoke-virtual {p0, p1}, Laz;->i(Lac;)Lbg;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object p0, p1, Lac;->C:Laz;

    .line 23
    .line 24
    iget-object v1, p0, Laz;->b:Lbh;

    .line 25
    .line 26
    invoke-virtual {v1, v0}, Lbh;->j(Lbg;)V

    .line 27
    .line 28
    .line 29
    iget-boolean v2, p1, Lac;->K:Z

    .line 30
    .line 31
    if-nez v2, :cond_3

    .line 32
    .line 33
    invoke-virtual {v1, p1}, Lbh;->h(Lac;)V

    .line 34
    .line 35
    .line 36
    const/4 v1, 0x0

    .line 37
    iput-boolean v1, p1, Lac;->t:Z

    .line 38
    .line 39
    iget-object v2, p1, Lac;->R:Landroid/view/View;

    .line 40
    .line 41
    if-nez v2, :cond_2

    .line 42
    .line 43
    iput-boolean v1, p1, Lac;->V:Z

    .line 44
    .line 45
    :cond_2
    invoke-static {p1}, Laz;->af(Lac;)Z

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    if-eqz p1, :cond_3

    .line 50
    .line 51
    const/4 p1, 0x1

    .line 52
    iput-boolean p1, p0, Laz;->u:Z

    .line 53
    .line 54
    :cond_3
    return-object v0
.end method

.method final i(Lac;)Lbg;
    .locals 3

    .line 1
    iget-object v0, p0, Laz;->b:Lbh;

    .line 2
    .line 3
    iget-object v1, p1, Lac;->m:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lbh;->d(Ljava/lang/String;)Lbg;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Laz;->A:Ljcv;

    .line 12
    .line 13
    new-instance v2, Lbg;

    .line 14
    .line 15
    invoke-direct {v2, v1, v0, p1}, Lbg;-><init>(Ljcv;Lbh;Lac;)V

    .line 16
    .line 17
    .line 18
    iget-object p1, p0, Laz;->n:Lak;

    .line 19
    .line 20
    iget-object p1, p1, Lak;->c:Landroid/content/Context;

    .line 21
    .line 22
    invoke-virtual {p1}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-virtual {v2, p1}, Lbg;->e(Ljava/lang/ClassLoader;)V

    .line 27
    .line 28
    .line 29
    iget p0, p0, Laz;->m:I

    .line 30
    .line 31
    iput p0, v2, Lbg;->b:I

    .line 32
    .line 33
    move-object v1, v2

    .line 34
    :cond_0
    return-object v1
.end method

.method public final j()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Laz;->b:Lbh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method final k(Ljava/util/ArrayList;II)Ljava/util/Set;
    .locals 5

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    :goto_0
    if-ge p2, p3, :cond_2

    .line 7
    .line 8
    invoke-virtual {p1, p2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, Lc;

    .line 13
    .line 14
    iget-object v1, v1, Lc;->d:Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    const/4 v3, 0x0

    .line 21
    :goto_1
    if-ge v3, v2, :cond_1

    .line 22
    .line 23
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    check-cast v4, Lbi;

    .line 28
    .line 29
    iget-object v4, v4, Lbi;->b:Lac;

    .line 30
    .line 31
    if-eqz v4, :cond_0

    .line 32
    .line 33
    iget-object v4, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 34
    .line 35
    if-eqz v4, :cond_0

    .line 36
    .line 37
    invoke-static {v4, p0}, Lbr;->c(Landroid/view/ViewGroup;Laz;)Lbr;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-interface {v0, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_1
    add-int/lit8 p2, p2, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_2
    return-object v0
.end method

.method public final l(Lbc;)V
    .locals 0

    .line 1
    iget-object p0, p0, Laz;->l:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final m(Lav;)V
    .locals 0

    .line 1
    iget-object p0, p0, Laz;->k:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final n(Lak;Lah;Lac;)V
    .locals 3

    .line 1
    iget-object v0, p0, Laz;->n:Lak;

    .line 2
    .line 3
    if-nez v0, :cond_10

    .line 4
    .line 5
    iput-object p1, p0, Laz;->n:Lak;

    .line 6
    .line 7
    iput-object p2, p0, Laz;->o:Lah;

    .line 8
    .line 9
    iput-object p3, p0, Laz;->p:Lac;

    .line 10
    .line 11
    if-eqz p3, :cond_0

    .line 12
    .line 13
    new-instance p2, Laq;

    .line 14
    .line 15
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, p2}, Laz;->l(Lbc;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    instance-of p2, p1, Lbc;

    .line 23
    .line 24
    if-eqz p2, :cond_1

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Laz;->l(Lbc;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    :goto_0
    iget-object p2, p0, Laz;->p:Lac;

    .line 30
    .line 31
    if-eqz p2, :cond_2

    .line 32
    .line 33
    invoke-virtual {p0}, Laz;->U()V

    .line 34
    .line 35
    .line 36
    :cond_2
    instance-of p2, p1, Lnh;

    .line 37
    .line 38
    if-eqz p2, :cond_4

    .line 39
    .line 40
    move-object p2, p1

    .line 41
    check-cast p2, Lae;

    .line 42
    .line 43
    iget-object p2, p2, Lae;->a:Laf;

    .line 44
    .line 45
    invoke-virtual {p2}, Lmr;->r()Lapc;

    .line 46
    .line 47
    .line 48
    move-result-object p2

    .line 49
    iput-object p2, p0, Laz;->z:Lapc;

    .line 50
    .line 51
    if-eqz p3, :cond_3

    .line 52
    .line 53
    move-object v0, p3

    .line 54
    goto :goto_1

    .line 55
    :cond_3
    move-object v0, p1

    .line 56
    :goto_1
    iget-object v1, p0, Laz;->g:Lnd;

    .line 57
    .line 58
    invoke-virtual {p2, v0, v1}, Lapc;->d(Lcdh;Lnd;)V

    .line 59
    .line 60
    .line 61
    :cond_4
    const/4 p2, 0x0

    .line 62
    if-eqz p3, :cond_6

    .line 63
    .line 64
    iget-object p1, p3, Lac;->C:Laz;

    .line 65
    .line 66
    iget-object p1, p1, Laz;->y:Lbb;

    .line 67
    .line 68
    iget-object v0, p1, Lbb;->c:Ljava/util/HashMap;

    .line 69
    .line 70
    iget-object v1, p3, Lac;->m:Ljava/lang/String;

    .line 71
    .line 72
    invoke-virtual {v0, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    check-cast v1, Lbb;

    .line 77
    .line 78
    if-nez v1, :cond_5

    .line 79
    .line 80
    iget-boolean p1, p1, Lbb;->e:Z

    .line 81
    .line 82
    new-instance v1, Lbb;

    .line 83
    .line 84
    invoke-direct {v1, p1}, Lbb;-><init>(Z)V

    .line 85
    .line 86
    .line 87
    iget-object p1, p3, Lac;->m:Ljava/lang/String;

    .line 88
    .line 89
    invoke-virtual {v0, p1, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    :cond_5
    iput-object v1, p0, Laz;->y:Lbb;

    .line 93
    .line 94
    goto :goto_3

    .line 95
    :cond_6
    instance-of p3, p1, Lceo;

    .line 96
    .line 97
    const/4 v0, 0x0

    .line 98
    if-eqz p3, :cond_7

    .line 99
    .line 100
    invoke-interface {p1}, Lceo;->P()Lcen;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    new-instance p3, Lcem;

    .line 105
    .line 106
    sget-object v1, Lbb;->a:Lcej;

    .line 107
    .line 108
    invoke-direct {p3, p1, v1}, Lcem;-><init>(Lcen;Lcej;)V

    .line 109
    .line 110
    .line 111
    const-class p1, Lbb;

    .line 112
    .line 113
    invoke-virtual {p3, p1}, Lcem;->a(Ljava/lang/Class;)Lceh;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    move-object v1, p1

    .line 118
    check-cast v1, Lbb;

    .line 119
    .line 120
    iput-object v1, p0, Laz;->y:Lbb;

    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_7
    new-instance v1, Lbb;

    .line 124
    .line 125
    invoke-direct {v1, p2}, Lbb;-><init>(Z)V

    .line 126
    .line 127
    .line 128
    iput-object v1, p0, Laz;->y:Lbb;

    .line 129
    .line 130
    :goto_2
    move-object p3, v0

    .line 131
    :goto_3
    invoke-virtual {p0}, Laz;->ac()Z

    .line 132
    .line 133
    .line 134
    move-result p1

    .line 135
    iput-boolean p1, v1, Lbb;->g:Z

    .line 136
    .line 137
    iget-object p1, p0, Laz;->b:Lbh;

    .line 138
    .line 139
    iput-object v1, p1, Lbh;->d:Lbb;

    .line 140
    .line 141
    iget-object p1, p0, Laz;->n:Lak;

    .line 142
    .line 143
    instance-of v0, p1, Lckr;

    .line 144
    .line 145
    if-eqz v0, :cond_8

    .line 146
    .line 147
    if-nez p3, :cond_8

    .line 148
    .line 149
    invoke-interface {p1}, Lckr;->R()Lckq;

    .line 150
    .line 151
    .line 152
    move-result-object p1

    .line 153
    new-instance v0, Lam;

    .line 154
    .line 155
    invoke-direct {v0, p0}, Lam;-><init>(Laz;)V

    .line 156
    .line 157
    .line 158
    const-string v1, "android:support:fragments"

    .line 159
    .line 160
    invoke-virtual {p1, v1, v0}, Lckq;->b(Ljava/lang/String;Lcko;)V

    .line 161
    .line 162
    .line 163
    invoke-virtual {p1, v1}, Lckq;->a(Ljava/lang/String;)Landroid/os/Bundle;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    if-eqz p1, :cond_8

    .line 168
    .line 169
    invoke-virtual {p0, p1}, Laz;->O(Landroid/os/Parcelable;)V

    .line 170
    .line 171
    .line 172
    :cond_8
    iget-object p1, p0, Laz;->n:Lak;

    .line 173
    .line 174
    instance-of v0, p1, Lns;

    .line 175
    .line 176
    if-eqz v0, :cond_a

    .line 177
    .line 178
    invoke-interface {p1}, Lns;->fz()Lnr;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    if-eqz p3, :cond_9

    .line 183
    .line 184
    iget-object v0, p3, Lac;->m:Ljava/lang/String;

    .line 185
    .line 186
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    const-string v1, ":"

    .line 191
    .line 192
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    goto :goto_4

    .line 197
    :cond_9
    const-string v0, ""

    .line 198
    .line 199
    :goto_4
    new-instance v1, Loe;

    .line 200
    .line 201
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 202
    .line 203
    .line 204
    new-instance v2, Lar;

    .line 205
    .line 206
    invoke-direct {v2, p0, p2}, Lar;-><init>(Laz;I)V

    .line 207
    .line 208
    .line 209
    const-string p2, "FragmentManager:"

    .line 210
    .line 211
    invoke-virtual {p2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object p2

    .line 215
    const-string v0, "StartActivityForResult"

    .line 216
    .line 217
    invoke-virtual {p2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-virtual {p1, v0, v1, v2}, Lnr;->b(Ljava/lang/String;Lnv;Lnl;)Lnn;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    iput-object v0, p0, Laz;->r:Lnn;

    .line 226
    .line 227
    new-instance v0, Las;

    .line 228
    .line 229
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 230
    .line 231
    .line 232
    new-instance v1, Lar;

    .line 233
    .line 234
    const/4 v2, 0x2

    .line 235
    invoke-direct {v1, p0, v2}, Lar;-><init>(Laz;I)V

    .line 236
    .line 237
    .line 238
    const-string v2, "StartIntentSenderForResult"

    .line 239
    .line 240
    invoke-virtual {p2, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v2

    .line 244
    invoke-virtual {p1, v2, v0, v1}, Lnr;->b(Ljava/lang/String;Lnv;Lnl;)Lnn;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    iput-object v0, p0, Laz;->s:Lnn;

    .line 249
    .line 250
    new-instance v0, Lod;

    .line 251
    .line 252
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 253
    .line 254
    .line 255
    new-instance v1, Lar;

    .line 256
    .line 257
    const/4 v2, 0x1

    .line 258
    invoke-direct {v1, p0, v2}, Lar;-><init>(Laz;I)V

    .line 259
    .line 260
    .line 261
    const-string v2, "RequestPermissions"

    .line 262
    .line 263
    invoke-virtual {p2, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    move-result-object p2

    .line 267
    invoke-virtual {p1, p2, v0, v1}, Lnr;->b(Ljava/lang/String;Lnv;Lnl;)Lnn;

    .line 268
    .line 269
    .line 270
    move-result-object p1

    .line 271
    iput-object p1, p0, Laz;->J:Lnn;

    .line 272
    .line 273
    :cond_a
    iget-object p1, p0, Laz;->n:Lak;

    .line 274
    .line 275
    instance-of p2, p1, Lbkl;

    .line 276
    .line 277
    if-eqz p2, :cond_b

    .line 278
    .line 279
    iget-object p2, p0, Laz;->E:Lbmr;

    .line 280
    .line 281
    invoke-interface {p1, p2}, Lbkl;->fA(Lbmr;)V

    .line 282
    .line 283
    .line 284
    :cond_b
    iget-object p1, p0, Laz;->n:Lak;

    .line 285
    .line 286
    instance-of p2, p1, Lbkm;

    .line 287
    .line 288
    const-string v0, "listener"

    .line 289
    .line 290
    if-eqz p2, :cond_c

    .line 291
    .line 292
    iget-object p2, p0, Laz;->F:Lbmr;

    .line 293
    .line 294
    check-cast p1, Lae;

    .line 295
    .line 296
    iget-object p1, p1, Lae;->a:Laf;

    .line 297
    .line 298
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    iget-object p1, p1, Lmr;->h:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 302
    .line 303
    invoke-virtual {p1, p2}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 304
    .line 305
    .line 306
    :cond_c
    iget-object p1, p0, Laz;->n:Lak;

    .line 307
    .line 308
    instance-of p2, p1, Lbkf;

    .line 309
    .line 310
    if-eqz p2, :cond_d

    .line 311
    .line 312
    iget-object p2, p0, Laz;->G:Lbmr;

    .line 313
    .line 314
    check-cast p1, Lae;

    .line 315
    .line 316
    iget-object p1, p1, Lae;->a:Laf;

    .line 317
    .line 318
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    iget-object p1, p1, Lmr;->j:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 322
    .line 323
    invoke-virtual {p1, p2}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 324
    .line 325
    .line 326
    :cond_d
    iget-object p1, p0, Laz;->n:Lak;

    .line 327
    .line 328
    instance-of p2, p1, Lbkg;

    .line 329
    .line 330
    if-eqz p2, :cond_e

    .line 331
    .line 332
    iget-object p2, p0, Laz;->H:Lbmr;

    .line 333
    .line 334
    check-cast p1, Lae;

    .line 335
    .line 336
    iget-object p1, p1, Lae;->a:Laf;

    .line 337
    .line 338
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    iget-object p1, p1, Lmr;->k:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 342
    .line 343
    invoke-virtual {p1, p2}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 344
    .line 345
    .line 346
    :cond_e
    iget-object p1, p0, Laz;->n:Lak;

    .line 347
    .line 348
    instance-of p2, p1, Lbnq;

    .line 349
    .line 350
    if-eqz p2, :cond_f

    .line 351
    .line 352
    if-nez p3, :cond_f

    .line 353
    .line 354
    iget-object p0, p0, Laz;->Q:Ladxy;

    .line 355
    .line 356
    check-cast p1, Lae;

    .line 357
    .line 358
    iget-object p1, p1, Lae;->a:Laf;

    .line 359
    .line 360
    const-string p2, "provider"

    .line 361
    .line 362
    invoke-static {p0, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    iget-object p1, p1, Lmr;->n:Lluk;

    .line 366
    .line 367
    iget-object p2, p1, Lluk;->a:Ljava/lang/Object;

    .line 368
    .line 369
    check-cast p2, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 370
    .line 371
    invoke-virtual {p2, p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 372
    .line 373
    .line 374
    iget-object p0, p1, Lluk;->c:Ljava/lang/Object;

    .line 375
    .line 376
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 377
    .line 378
    .line 379
    :cond_f
    return-void

    .line 380
    :cond_10
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 381
    .line 382
    const-string p1, "Already attached"

    .line 383
    .line 384
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    throw p0
.end method

.method public noteStateNotSaved()V
    .locals 2

    .line 1
    iget-object v0, p0, Laz;->n:Lak;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Laz;->v:Z

    .line 7
    .line 8
    iput-boolean v0, p0, Laz;->w:Z

    .line 9
    .line 10
    iget-object v1, p0, Laz;->y:Lbb;

    .line 11
    .line 12
    iput-boolean v0, v1, Lbb;->g:Z

    .line 13
    .line 14
    iget-object p0, p0, Laz;->b:Lbh;

    .line 15
    .line 16
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lac;

    .line 35
    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    iget-object v0, v0, Lac;->E:Laz;

    .line 39
    .line 40
    invoke-virtual {v0}, Laz;->noteStateNotSaved()V

    .line 41
    .line 42
    .line 43
    :cond_0
    goto :goto_0

    .line 44
    :cond_1
    return-void
.end method

.method final o(Lac;)V
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-static {v0}, Laz;->Z(I)Z

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-boolean v1, p1, Lac;->K:Z

    .line 12
    .line 13
    if-eqz v1, :cond_2

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    iput-boolean v1, p1, Lac;->K:Z

    .line 17
    .line 18
    iget-boolean v1, p1, Lac;->s:Z

    .line 19
    .line 20
    if-nez v1, :cond_2

    .line 21
    .line 22
    iget-object v1, p0, Laz;->b:Lbh;

    .line 23
    .line 24
    invoke-virtual {v1, p1}, Lbh;->h(Lac;)V

    .line 25
    .line 26
    .line 27
    invoke-static {v0}, Laz;->Z(I)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    :cond_1
    invoke-static {p1}, Laz;->af(Lac;)Z

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    if-eqz p1, :cond_2

    .line 41
    .line 42
    const/4 p1, 0x1

    .line 43
    iput-boolean p1, p0, Laz;->u:Z

    .line 44
    .line 45
    :cond_2
    return-void
.end method

.method final p()V
    .locals 4

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-static {v0}, Laz;->Z(I)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Laz;->e:Lc;

    .line 9
    .line 10
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Laz;->e:Lc;

    .line 14
    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    iput-boolean v1, v0, Lc;->b:Z

    .line 19
    .line 20
    invoke-virtual {v0}, Lc;->b()V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Laz;->e:Lc;

    .line 24
    .line 25
    new-instance v2, Lan;

    .line 26
    .line 27
    invoke-direct {v2, p0, v1}, Lan;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    iget-object v3, v0, Lbj;->t:Ljava/util/ArrayList;

    .line 31
    .line 32
    if-nez v3, :cond_1

    .line 33
    .line 34
    new-instance v3, Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 37
    .line 38
    .line 39
    iput-object v3, v0, Lbj;->t:Ljava/util/ArrayList;

    .line 40
    .line 41
    :cond_1
    iget-object v0, v0, Lbj;->t:Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    iget-object v0, p0, Laz;->e:Lc;

    .line 47
    .line 48
    const/4 v2, 0x1

    .line 49
    invoke-virtual {v0, v1, v2}, Lc;->h(ZZ)V

    .line 50
    .line 51
    .line 52
    iput-boolean v2, p0, Laz;->f:Z

    .line 53
    .line 54
    invoke-virtual {p0}, Laz;->ad()V

    .line 55
    .line 56
    .line 57
    iput-boolean v1, p0, Laz;->f:Z

    .line 58
    .line 59
    const/4 v0, 0x0

    .line 60
    iput-object v0, p0, Laz;->e:Lc;

    .line 61
    .line 62
    :cond_2
    return-void
.end method

.method final q(Lac;)V
    .locals 3

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-static {v0}, Laz;->Z(I)Z

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-boolean v1, p1, Lac;->K:Z

    .line 12
    .line 13
    if-nez v1, :cond_3

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    iput-boolean v1, p1, Lac;->K:Z

    .line 17
    .line 18
    iget-boolean v2, p1, Lac;->s:Z

    .line 19
    .line 20
    if-eqz v2, :cond_3

    .line 21
    .line 22
    invoke-static {v0}, Laz;->Z(I)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    :cond_1
    iget-object v0, p0, Laz;->b:Lbh;

    .line 32
    .line 33
    invoke-virtual {v0, p1}, Lbh;->l(Lac;)V

    .line 34
    .line 35
    .line 36
    invoke-static {p1}, Laz;->af(Lac;)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_2

    .line 41
    .line 42
    iput-boolean v1, p0, Laz;->u:Z

    .line 43
    .line 44
    :cond_2
    invoke-direct {p0, p1}, Laz;->aw(Lac;)V

    .line 45
    .line 46
    .line 47
    :cond_3
    return-void
.end method

.method final r()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Laz;->v:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Laz;->w:Z

    .line 5
    .line 6
    iget-object v1, p0, Laz;->y:Lbb;

    .line 7
    .line 8
    iput-boolean v0, v1, Lbb;->g:Z

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    invoke-virtual {p0, v0}, Laz;->E(I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method final s(Landroid/content/res/Configuration;Z)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Laz;->n:Lak;

    .line 4
    .line 5
    instance-of v0, v0, Lbkl;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 10
    .line 11
    const-string v1, "Do not call dispatchConfigurationChanged() on host. Host implements OnConfigurationChangedProvider and automatically dispatches configuration changes to fragments."

    .line 12
    .line 13
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0, v0}, Laz;->ay(Ljava/lang/RuntimeException;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Laz;->b:Lbh;

    .line 20
    .line 21
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lac;

    .line 40
    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    invoke-virtual {v0, p1}, Lac;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 44
    .line 45
    .line 46
    if-eqz p2, :cond_1

    .line 47
    .line 48
    iget-object v0, v0, Lac;->E:Laz;

    .line 49
    .line 50
    const/4 v1, 0x1

    .line 51
    invoke-virtual {v0, p1, v1}, Laz;->s(Landroid/content/res/Configuration;Z)V

    .line 52
    .line 53
    .line 54
    :cond_1
    goto :goto_0

    .line 55
    :cond_2
    return-void
.end method

.method final t()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Laz;->v:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Laz;->w:Z

    .line 5
    .line 6
    iget-object v1, p0, Laz;->y:Lbb;

    .line 7
    .line 8
    iput-boolean v0, v1, Lbb;->g:Z

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    invoke-virtual {p0, v0}, Laz;->E(I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const/16 v1, 0x80

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 6
    .line 7
    .line 8
    const-string v1, "FragmentManager{"

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    invoke-static {v1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    const-string v1, " in "

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Laz;->p:Lac;

    .line 30
    .line 31
    const/16 v2, 0x7d

    .line 32
    .line 33
    const/16 v3, 0x7b

    .line 34
    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Laz;->p:Lac;

    .line 52
    .line 53
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    invoke-static {p0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    iget-object v1, p0, Laz;->n:Lak;

    .line 69
    .line 70
    if-eqz v1, :cond_1

    .line 71
    .line 72
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    iget-object p0, p0, Laz;->n:Lak;

    .line 87
    .line 88
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 89
    .line 90
    .line 91
    move-result p0

    .line 92
    invoke-static {p0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_1
    const-string p0, "null"

    .line 104
    .line 105
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    :goto_0
    const-string p0, "}}"

    .line 109
    .line 110
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    return-object p0
.end method

.method final u()V
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Laz;->x:Z

    .line 3
    .line 4
    invoke-virtual {p0, v0}, Laz;->aj(Z)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Laz;->H()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Laz;->n:Lak;

    .line 11
    .line 12
    instance-of v2, v1, Lceo;

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Laz;->b:Lbh;

    .line 17
    .line 18
    iget-object v0, v0, Lbh;->d:Lbb;

    .line 19
    .line 20
    iget-boolean v0, v0, Lbb;->f:Z

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object v1, v1, Lak;->c:Landroid/content/Context;

    .line 24
    .line 25
    check-cast v1, Landroid/app/Activity;

    .line 26
    .line 27
    invoke-virtual {v1}, Landroid/app/Activity;->isChangingConfigurations()Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    xor-int/2addr v0, v1

    .line 32
    :goto_0
    if-eqz v0, :cond_2

    .line 33
    .line 34
    iget-object v0, p0, Laz;->D:Ljava/util/Map;

    .line 35
    .line 36
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-eqz v1, :cond_2

    .line 49
    .line 50
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    check-cast v1, Lf;

    .line 55
    .line 56
    iget-object v1, v1, Lf;->a:Ljava/util/List;

    .line 57
    .line 58
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-eqz v2, :cond_1

    .line 67
    .line 68
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Ljava/lang/String;

    .line 73
    .line 74
    iget-object v3, p0, Laz;->b:Lbh;

    .line 75
    .line 76
    iget-object v3, v3, Lbh;->d:Lbb;

    .line 77
    .line 78
    const/4 v4, 0x0

    .line 79
    invoke-virtual {v3, v2, v4}, Lbb;->b(Ljava/lang/String;Z)V

    .line 80
    .line 81
    .line 82
    goto :goto_2

    .line 83
    :cond_1
    goto :goto_1

    .line 84
    :cond_2
    const/4 v0, -0x1

    .line 85
    invoke-virtual {p0, v0}, Laz;->E(I)V

    .line 86
    .line 87
    .line 88
    iget-object v0, p0, Laz;->n:Lak;

    .line 89
    .line 90
    instance-of v1, v0, Lbkm;

    .line 91
    .line 92
    const-string v2, "listener"

    .line 93
    .line 94
    if-eqz v1, :cond_3

    .line 95
    .line 96
    iget-object v1, p0, Laz;->F:Lbmr;

    .line 97
    .line 98
    check-cast v0, Lae;

    .line 99
    .line 100
    iget-object v0, v0, Lae;->a:Laf;

    .line 101
    .line 102
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    iget-object v0, v0, Lmr;->h:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 106
    .line 107
    invoke-virtual {v0, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    :cond_3
    iget-object v0, p0, Laz;->n:Lak;

    .line 111
    .line 112
    instance-of v1, v0, Lbkl;

    .line 113
    .line 114
    if-eqz v1, :cond_4

    .line 115
    .line 116
    iget-object v1, p0, Laz;->E:Lbmr;

    .line 117
    .line 118
    invoke-interface {v0, v1}, Lbkl;->fB(Lbmr;)V

    .line 119
    .line 120
    .line 121
    :cond_4
    iget-object v0, p0, Laz;->n:Lak;

    .line 122
    .line 123
    instance-of v1, v0, Lbkf;

    .line 124
    .line 125
    if-eqz v1, :cond_5

    .line 126
    .line 127
    iget-object v1, p0, Laz;->G:Lbmr;

    .line 128
    .line 129
    check-cast v0, Lae;

    .line 130
    .line 131
    iget-object v0, v0, Lae;->a:Laf;

    .line 132
    .line 133
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    iget-object v0, v0, Lmr;->j:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 137
    .line 138
    invoke-virtual {v0, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    :cond_5
    iget-object v0, p0, Laz;->n:Lak;

    .line 142
    .line 143
    instance-of v1, v0, Lbkg;

    .line 144
    .line 145
    if-eqz v1, :cond_6

    .line 146
    .line 147
    iget-object v1, p0, Laz;->H:Lbmr;

    .line 148
    .line 149
    check-cast v0, Lae;

    .line 150
    .line 151
    iget-object v0, v0, Lae;->a:Laf;

    .line 152
    .line 153
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    iget-object v0, v0, Lmr;->k:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 157
    .line 158
    invoke-virtual {v0, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    :cond_6
    iget-object v0, p0, Laz;->n:Lak;

    .line 162
    .line 163
    instance-of v1, v0, Lbnq;

    .line 164
    .line 165
    const/4 v2, 0x0

    .line 166
    if-eqz v1, :cond_8

    .line 167
    .line 168
    iget-object v1, p0, Laz;->p:Lac;

    .line 169
    .line 170
    if-nez v1, :cond_8

    .line 171
    .line 172
    iget-object v1, p0, Laz;->Q:Ladxy;

    .line 173
    .line 174
    check-cast v0, Lae;

    .line 175
    .line 176
    iget-object v0, v0, Lae;->a:Laf;

    .line 177
    .line 178
    const-string v3, "provider"

    .line 179
    .line 180
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    iget-object v0, v0, Lmr;->n:Lluk;

    .line 184
    .line 185
    iget-object v3, v0, Lluk;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast v3, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 188
    .line 189
    invoke-virtual {v3, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 190
    .line 191
    .line 192
    iget-object v3, v0, Lluk;->b:Ljava/lang/Object;

    .line 193
    .line 194
    invoke-interface {v3, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    check-cast v1, Lbon;

    .line 199
    .line 200
    if-nez v1, :cond_7

    .line 201
    .line 202
    iget-object v0, v0, Lluk;->c:Ljava/lang/Object;

    .line 203
    .line 204
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 205
    .line 206
    .line 207
    goto :goto_3

    .line 208
    :cond_7
    throw v2

    .line 209
    :cond_8
    :goto_3
    iput-object v2, p0, Laz;->n:Lak;

    .line 210
    .line 211
    iput-object v2, p0, Laz;->o:Lah;

    .line 212
    .line 213
    iput-object v2, p0, Laz;->p:Lac;

    .line 214
    .line 215
    iget-object v0, p0, Laz;->z:Lapc;

    .line 216
    .line 217
    if-eqz v0, :cond_9

    .line 218
    .line 219
    iget-object v0, p0, Laz;->g:Lnd;

    .line 220
    .line 221
    invoke-virtual {v0}, Lnd;->f()V

    .line 222
    .line 223
    .line 224
    iput-object v2, p0, Laz;->z:Lapc;

    .line 225
    .line 226
    :cond_9
    iget-object v0, p0, Laz;->r:Lnn;

    .line 227
    .line 228
    if-eqz v0, :cond_a

    .line 229
    .line 230
    invoke-virtual {v0}, Lnn;->a()V

    .line 231
    .line 232
    .line 233
    iget-object v0, p0, Laz;->s:Lnn;

    .line 234
    .line 235
    invoke-virtual {v0}, Lnn;->a()V

    .line 236
    .line 237
    .line 238
    iget-object p0, p0, Laz;->J:Lnn;

    .line 239
    .line 240
    invoke-virtual {p0}, Lnn;->a()V

    .line 241
    .line 242
    .line 243
    :cond_a
    return-void
.end method

.method final v(Z)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Laz;->n:Lak;

    .line 4
    .line 5
    instance-of v0, v0, Lbkm;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 10
    .line 11
    const-string v1, "Do not call dispatchLowMemory() on host. Host implements OnTrimMemoryProvider and automatically dispatches low memory callbacks to fragments."

    .line 12
    .line 13
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0, v0}, Laz;->ay(Ljava/lang/RuntimeException;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Laz;->b:Lbh;

    .line 20
    .line 21
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lac;

    .line 40
    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    invoke-virtual {v0}, Lac;->onLowMemory()V

    .line 44
    .line 45
    .line 46
    if-eqz p1, :cond_1

    .line 47
    .line 48
    iget-object v0, v0, Lac;->E:Laz;

    .line 49
    .line 50
    const/4 v1, 0x1

    .line 51
    invoke-virtual {v0, v1}, Laz;->v(Z)V

    .line 52
    .line 53
    .line 54
    :cond_1
    goto :goto_0

    .line 55
    :cond_2
    return-void
.end method

.method final w(ZZ)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Laz;->n:Lak;

    .line 4
    .line 5
    instance-of v0, v0, Lbkf;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 10
    .line 11
    const-string v1, "Do not call dispatchMultiWindowModeChanged() on host. Host implements OnMultiWindowModeChangedProvider and automatically dispatches multi-window mode changes to fragments."

    .line 12
    .line 13
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0, v0}, Laz;->ay(Ljava/lang/RuntimeException;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Laz;->b:Lbh;

    .line 20
    .line 21
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lac;

    .line 40
    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    if-eqz p2, :cond_1

    .line 44
    .line 45
    iget-object v0, v0, Lac;->E:Laz;

    .line 46
    .line 47
    const/4 v1, 0x1

    .line 48
    invoke-virtual {v0, p1, v1}, Laz;->w(ZZ)V

    .line 49
    .line 50
    .line 51
    :cond_1
    goto :goto_0

    .line 52
    :cond_2
    return-void
.end method

.method final x()V
    .locals 1

    .line 1
    iget-object p0, p0, Laz;->b:Lbh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbh;->f()Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lac;

    .line 22
    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    iget-object v0, v0, Lac;->E:Laz;

    .line 26
    .line 27
    invoke-virtual {v0}, Laz;->x()V

    .line 28
    .line 29
    .line 30
    :cond_0
    goto :goto_0

    .line 31
    :cond_1
    return-void
.end method

.method public final y(Landroid/view/Menu;)V
    .locals 2

    .line 1
    iget v0, p0, Laz;->m:I

    .line 2
    .line 3
    if-lez v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Laz;->b:Lbh;

    .line 6
    .line 7
    invoke-virtual {p0}, Lbh;->g()Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lac;

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget-boolean v1, v0, Lac;->J:Z

    .line 30
    .line 31
    if-nez v1, :cond_0

    .line 32
    .line 33
    iget-object v0, v0, Lac;->E:Laz;

    .line 34
    .line 35
    invoke-virtual {v0, p1}, Laz;->y(Landroid/view/Menu;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    goto :goto_0

    .line 39
    :cond_1
    return-void
.end method

.method public final z(Lac;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    iget-object v0, p1, Lac;->m:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Laz;->c(Ljava/lang/String;)Lac;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p1, p0}, Lac;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    iget-object p0, p1, Lac;->C:Laz;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Laz;->ab(Lac;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    iget-object v0, p1, Lac;->r:Ljava/lang/Boolean;

    .line 22
    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eq v0, p0, :cond_1

    .line 30
    .line 31
    :cond_0
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    iput-object p0, p1, Lac;->r:Ljava/lang/Boolean;

    .line 36
    .line 37
    iget-object p0, p1, Lac;->E:Laz;

    .line 38
    .line 39
    invoke-virtual {p0}, Laz;->U()V

    .line 40
    .line 41
    .line 42
    iget-object p1, p0, Laz;->q:Lac;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Laz;->z(Lac;)V

    .line 45
    .line 46
    .line 47
    :cond_1
    return-void
.end method
