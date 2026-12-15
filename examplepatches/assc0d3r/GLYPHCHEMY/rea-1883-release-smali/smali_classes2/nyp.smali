.class public final Lnyp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 142
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lazq;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Lazq;-><init>(I)V

    iput-object v0, p0, Lnyp;->a:Ljava/lang/Object;

    new-instance v0, Lazo;

    invoke-direct {v0}, Lazo;-><init>()V

    iput-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/app/Activity;)V
    .locals 2

    .line 137
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    new-instance v0, Ljsg;

    const/16 v1, 0xb

    invoke-direct {v0, p1, v1}, Ljsg;-><init>(Ljava/lang/Object;I)V

    iput-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 140
    invoke-static {p1}, Lrfl;->ad(Landroid/content/Context;)Lluk;

    move-result-object p1

    sget-object v0, Lyav;->a:Lyav;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    iput-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lacwc;)V
    .locals 1

    const-string v0, "queryContext"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lnyp;->a:Ljava/lang/Object;

    new-instance p2, Lylb;

    const/4 v0, 0x0

    invoke-direct {p2, p1, v0}, Lylb;-><init>(Landroid/content/Context;[B)V

    iput-object p2, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 0

    .line 128
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    new-instance p1, Lpqu;

    invoke-direct {p1, p2}, Lpqu;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;[B)V
    .locals 2

    .line 132
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p2, Ljava/util/concurrent/atomic/AtomicLong;

    const-wide/16 v0, -0x1

    invoke-direct {p2, v0, v1}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    iput-object p2, p0, Lnyp;->b:Ljava/lang/Object;

    new-instance p2, Llof;

    const-string v0, "trusted_time"

    invoke-direct {p2, v0}, Llof;-><init>(Ljava/lang/String;)V

    .line 133
    new-instance v0, Llov;

    invoke-direct {v0, p1, p2}, Llov;-><init>(Landroid/content/Context;Llof;)V

    iput-object v0, p0, Lnyp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;[B[B)V
    .locals 0

    .line 155
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p2, Ljava/util/ArrayList;

    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    iput-object p2, p0, Lnyp;->b:Ljava/lang/Object;

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;[B[C)V
    .locals 0

    .line 134
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const p2, 0x7f13006e

    invoke-static {p1, p2}, Lfpx;->a(Landroid/content/Context;I)[C

    move-result-object p2

    iput-object p2, p0, Lnyp;->a:Ljava/lang/Object;

    const p2, 0x7f130073

    .line 135
    invoke-static {p1, p2}, Lfpx;->b(Landroid/content/Context;I)[S

    move-result-object p1

    iput-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;[C)V
    .locals 1

    .line 145
    new-instance p2, Lycq;

    const/4 v0, 0x0

    invoke-direct {p2, v0}, Lycq;-><init>([B)V

    invoke-virtual {p2, p1}, Lycq;->e(Landroid/content/Context;)V

    .line 146
    invoke-static {}, Lnqa;->a()Lnqa;

    move-result-object p1

    iget-object p1, p1, Lnqa;->c:Lycf;

    iput-object p1, p2, Lycq;->a:Ljava/lang/Object;

    .line 147
    invoke-virtual {p2}, Lycq;->g()V

    .line 148
    invoke-virtual {p2}, Lycq;->d()Lrpv;

    move-result-object p1

    .line 149
    invoke-static {}, Lnqa;->a()Lnqa;

    move-result-object p2

    iget-object p2, p2, Lnqa;->b:Lycf;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    iput-object p2, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Ljava/util/Locale;)V
    .locals 0

    .line 129
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lnyp;->b:Ljava/lang/Object;

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Labql;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v1, Ljot;

    .line 12
    .line 13
    move-object v2, v0

    .line 14
    check-cast v2, Labql;

    .line 15
    .line 16
    invoke-direct {v1, v0}, Ljot;-><init>(Labql;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lnyp;->a:Ljava/lang/Object;

    .line 20
    .line 21
    new-instance p0, Lpzr;

    .line 22
    .line 23
    move-object v2, v1

    .line 24
    check-cast v2, Ljot;

    .line 25
    .line 26
    invoke-direct {p0, v1}, Lpzr;-><init>(Ljot;)V

    .line 27
    .line 28
    .line 29
    iput-object p0, p1, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->m:Lpzr;

    .line 30
    .line 31
    iget-object v2, p0, Lpzr;->f:Labql;

    .line 32
    .line 33
    const/4 v3, 0x0

    .line 34
    const/4 v4, 0x1

    .line 35
    if-nez v2, :cond_0

    .line 36
    .line 37
    move v2, v4

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move v2, v3

    .line 40
    :goto_0
    invoke-static {v2}, Lwcs;->bt(Z)V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lpzr;->f:Labql;

    .line 44
    .line 45
    iget-object v0, p0, Lpzr;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 46
    .line 47
    if-nez v0, :cond_1

    .line 48
    .line 49
    move v0, v4

    .line 50
    goto :goto_1

    .line 51
    :cond_1
    move v0, v3

    .line 52
    :goto_1
    invoke-static {v0}, Lwcs;->bt(Z)V

    .line 53
    .line 54
    .line 55
    iput-object p1, p0, Lpzr;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 56
    .line 57
    sget-object p1, Lpzj;->a:Lpzj;

    .line 58
    .line 59
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-virtual {p1}, Laawz;->O()V

    .line 64
    .line 65
    .line 66
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 67
    .line 68
    check-cast v0, Lpzj;

    .line 69
    .line 70
    iput-boolean v4, v0, Lpzj;->d:Z

    .line 71
    .line 72
    invoke-virtual {p1}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast v0, Lpzj;

    .line 78
    .line 79
    iput-boolean v4, v0, Lpzj;->c:Z

    .line 80
    .line 81
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    check-cast p1, Lpzj;

    .line 86
    .line 87
    iget-object v0, p0, Lpzr;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 88
    .line 89
    iget-boolean v2, p1, Lpzj;->c:Z

    .line 90
    .line 91
    iput-boolean v2, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->j:Z

    .line 92
    .line 93
    iget-boolean v2, p1, Lpzj;->d:Z

    .line 94
    .line 95
    iput-boolean v2, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->k:Z

    .line 96
    .line 97
    iget-boolean v2, p1, Lpzj;->e:Z

    .line 98
    .line 99
    iput-boolean v2, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->f:Z

    .line 100
    .line 101
    iget-boolean v2, p1, Lpzj;->b:Z

    .line 102
    .line 103
    if-eqz v2, :cond_2

    .line 104
    .line 105
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->d:Landroid/widget/FrameLayout;

    .line 106
    .line 107
    invoke-virtual {v0, v3}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 108
    .line 109
    .line 110
    goto :goto_2

    .line 111
    :cond_2
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->d:Landroid/widget/FrameLayout;

    .line 112
    .line 113
    const/16 v2, 0x8

    .line 114
    .line 115
    invoke-virtual {v0, v2}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 116
    .line 117
    .line 118
    :goto_2
    iget-boolean p1, p1, Lpzj;->c:Z

    .line 119
    .line 120
    iput-boolean p1, p0, Lpzr;->c:Z

    .line 121
    .line 122
    move-object p1, v1

    .line 123
    check-cast p1, Ljot;

    .line 124
    .line 125
    iput-object p0, v1, Ljot;->b:Lpzr;

    .line 126
    .line 127
    return-void
.end method

.method public constructor <init>(Ljava/lang/Class;Landroid/content/Context;Landroid/os/Parcelable;)V
    .locals 5

    .line 156
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Laeku;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    const/4 v0, 0x2

    :try_start_0
    new-array v1, v0, [Ljava/lang/Class;

    const-class v2, Landroid/content/Context;

    const/4 v3, 0x0

    aput-object v2, v1, v3

    const-class v2, Landroid/os/Parcelable;

    const/4 v4, 0x1

    aput-object v2, v1, v4

    .line 157
    invoke-virtual {p1, v1}, Ljava/lang/Class;->getDeclaredConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    move-result-object p1

    new-array v0, v0, [Ljava/lang/Object;

    aput-object p2, v0, v3

    aput-object p3, v0, v4

    .line 158
    invoke-virtual {p1, v0}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-void

    :catch_0
    move-exception p0

    .line 159
    new-instance p1, Llqr;

    invoke-direct {p1, p0}, Llqr;-><init>(Ljava/lang/Throwable;)V

    throw p1
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 130
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    iput-object p2, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;[B)V
    .locals 0

    .line 131
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnyp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Runnable;)V
    .locals 2

    .line 138
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    iput-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/List;Llox;)V
    .locals 1

    .line 151
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_0

    .line 152
    iput-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnyp;->a:Ljava/lang/Object;

    return-void

    .line 153
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    const-string p1, "APIs must not be empty."

    .line 154
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public constructor <init>(Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 136
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljav;

    invoke-direct {v0}, Ljav;-><init>()V

    iput-object v0, p0, Lnyp;->a:Ljava/lang/Object;

    iput-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lmnd;)V
    .locals 2

    .line 139
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lwys;

    const/4 v1, 0x4

    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    iput-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lnrp;)V
    .locals 1

    .line 143
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    iput-object v0, p0, Lnyp;->a:Ljava/lang/Object;

    iput-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lqxf;)V
    .locals 1

    .line 150
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lnyp;->a:Ljava/lang/Object;

    iput-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lvqp;)V
    .locals 1

    .line 141
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    iput-object p1, p0, Lnyp;->a:Ljava/lang/Object;

    return-void
.end method

.method private static C(Ljava/io/File;)Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/io/File;->exists()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_1

    .line 9
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    :goto_0
    array-length v2, v0

    .line 23
    if-ge v1, v2, :cond_1

    .line 24
    .line 25
    aget-object v2, v0, v1

    .line 26
    .line 27
    invoke-static {v2}, Lnyp;->C(Ljava/io/File;)Z

    .line 28
    .line 29
    .line 30
    add-int/lit8 v1, v1, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    invoke-virtual {p0}, Ljava/io/File;->delete()Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    :goto_1
    return p0
.end method

.method private final D(I)C
    .locals 0

    .line 1
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, [C

    .line 4
    .line 5
    shl-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    aget-char p0, p0, p1

    .line 8
    .line 9
    return p0
.end method

.method private final E(I)C
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x1

    .line 2
    .line 3
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, [C

    .line 6
    .line 7
    add-int/lit8 p1, p1, 0x1

    .line 8
    .line 9
    aget-char p0, p0, p1

    .line 10
    .line 11
    return p0
.end method

.method private final F()I
    .locals 0

    .line 1
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, [C

    .line 4
    .line 5
    array-length p0, p0

    .line 6
    shr-int/lit8 p0, p0, 0x1

    .line 7
    .line 8
    return p0
.end method

.method public static k(Landroid/content/Context;Ljava/lang/Throwable;)Ljava/lang/String;
    .locals 9

    .line 1
    instance-of v0, p1, Lljf;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/Throwable;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/4 v2, 0x3

    .line 8
    const/4 v3, 0x2

    .line 9
    const/4 v4, 0x0

    .line 10
    const/4 v5, 0x1

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    move-object v0, p1

    .line 14
    check-cast v0, Lljf;

    .line 15
    .line 16
    iget-object v0, v0, Lljf;->a:Lcom/google/android/gms/common/api/Status;

    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    iget v6, v0, Lcom/google/android/gms/common/api/Status;->f:I

    .line 27
    .line 28
    invoke-static {v6}, Llqe;->aB(I)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v6

    .line 32
    iget-object v7, v0, Lcom/google/android/gms/common/api/Status;->g:Ljava/lang/String;

    .line 33
    .line 34
    iget-object v0, v0, Lcom/google/android/gms/common/api/Status;->i:Llhx;

    .line 35
    .line 36
    if-nez v0, :cond_0

    .line 37
    .line 38
    const-string v0, ""

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const-string v8, ", "

    .line 42
    .line 43
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-virtual {v8, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    :goto_0
    const/4 v8, 0x4

    .line 52
    new-array v8, v8, [Ljava/lang/Object;

    .line 53
    .line 54
    aput-object v1, v8, v4

    .line 55
    .line 56
    aput-object v6, v8, v5

    .line 57
    .line 58
    aput-object v7, v8, v3

    .line 59
    .line 60
    aput-object v0, v8, v2

    .line 61
    .line 62
    const-string v0, "%s: %s: %s%s"

    .line 63
    .line 64
    invoke-static {v0, v8}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    :cond_1
    sget-object v0, Lwpl;->a:Lwpl;

    .line 69
    .line 70
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 71
    .line 72
    sget-object v7, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 73
    .line 74
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 75
    .line 76
    .line 77
    move-result-object v6

    .line 78
    new-array v2, v2, [Ljava/lang/Object;

    .line 79
    .line 80
    aput-object v6, v2, v5

    .line 81
    .line 82
    aput-object v1, v2, v4

    .line 83
    .line 84
    const-string v1, "26.46.80-000"

    .line 85
    .line 86
    aput-object v1, v2, v3

    .line 87
    .line 88
    const-string v1, "ERROR : %s\nAPI_LEVEL: %d\nGMSCORE_VERSION: %s"

    .line 89
    .line 90
    invoke-static {v7, v1, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    if-eqz p1, :cond_2

    .line 95
    .line 96
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 97
    .line 98
    invoke-static {p1}, Landroid/util/Log;->getStackTraceString(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v6

    .line 102
    new-array v3, v3, [Ljava/lang/Object;

    .line 103
    .line 104
    aput-object p1, v3, v4

    .line 105
    .line 106
    aput-object v6, v3, v5

    .line 107
    .line 108
    const-string p1, "\nEXCEPTION: %s\nSTACK_TRACE: %s"

    .line 109
    .line 110
    invoke-static {v2, p1, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    :cond_2
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 127
    .line 128
    new-array v2, v5, [Ljava/lang/Object;

    .line 129
    .line 130
    sget-object v3, Landroid/os/Build;->FINGERPRINT:Ljava/lang/String;

    .line 131
    .line 132
    aput-object v3, v2, v4

    .line 133
    .line 134
    const-string v3, "\nBuild.FINGERPRINT: %s"

    .line 135
    .line 136
    invoke-static {p1, v3, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 153
    .line 154
    invoke-virtual {p1, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    invoke-static {p0, p1, v0}, Lppj;->E(Landroid/content/Context;[BLwpl;)Lwpm;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    invoke-static {p0}, Lppj;->F(Lwpm;)[B

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    const/16 p1, 0xb

    .line 167
    .line 168
    invoke-static {p0, p1}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    return-object p0
.end method

.method public static l()Llqy;
    .locals 3

    .line 1
    new-instance v0, Llqx;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    invoke-virtual {v0, v1}, Llqx;->a(Z)V

    .line 8
    .line 9
    .line 10
    new-instance v2, Landroid/os/Bundle;

    .line 11
    .line 12
    invoke-direct {v2}, Landroid/os/Bundle;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v2, v0, Llqx;->b:Landroid/os/Bundle;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-virtual {v0, v2}, Llqx;->a(Z)V

    .line 19
    .line 20
    .line 21
    iget-byte v2, v0, Llqx;->c:B

    .line 22
    .line 23
    if-ne v2, v1, :cond_0

    .line 24
    .line 25
    iget-object v1, v0, Llqx;->b:Landroid/os/Bundle;

    .line 26
    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    new-instance v2, Llqy;

    .line 30
    .line 31
    iget-boolean v0, v0, Llqx;->a:Z

    .line 32
    .line 33
    invoke-direct {v2, v0, v1}, Llqy;-><init>(ZLandroid/os/Bundle;)V

    .line 34
    .line 35
    .line 36
    return-object v2

    .line 37
    :cond_0
    new-instance v1, Ljava/lang/StringBuilder;

    .line 38
    .line 39
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 40
    .line 41
    .line 42
    iget-byte v2, v0, Llqx;->c:B

    .line 43
    .line 44
    if-nez v2, :cond_1

    .line 45
    .line 46
    const-string v2, " reinitializeHandleOnGetSnapshot"

    .line 47
    .line 48
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    :cond_1
    iget-object v0, v0, Llqx;->b:Landroid/os/Bundle;

    .line 52
    .line 53
    if-nez v0, :cond_2

    .line 54
    .line 55
    const-string v0, " extras"

    .line 56
    .line 57
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    :cond_2
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 61
    .line 62
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    const-string v2, "Missing required properties:"

    .line 67
    .line 68
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    throw v0
.end method

.method public static s(Ljava/io/File;Ljava/io/File;)V
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance v0, Llqm;

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    new-instance v1, Ljava/lang/StringBuilder;

    .line 19
    .line 20
    const-string v2, "Failed to rename "

    .line 21
    .line 22
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    const-string p0, " -> "

    .line 29
    .line 30
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    const/16 p0, 0x2e

    .line 37
    .line 38
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-direct {v0, p0}, Llqm;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw v0
.end method

.method public static final t(Llqn;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Llqn;->a()Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lnyp;->C(Ljava/io/File;)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static final u(Llqn;)V
    .locals 6

    .line 1
    const-string v0, "Failed to touch last-used file for "

    .line 2
    .line 3
    iget-object v1, p0, Llqn;->c:Ljava/io/File;

    .line 4
    .line 5
    :try_start_0
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/16 v3, 0x2e

    .line 10
    .line 11
    if-nez v2, :cond_0

    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/io/File;->createNewFile()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-nez v2, :cond_0

    .line 18
    .line 19
    new-instance v1, Llqm;

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    new-instance v4, Ljava/lang/StringBuilder;

    .line 26
    .line 27
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    invoke-direct {v1, v2}, Llqm;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw v1
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 44
    :cond_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 45
    .line 46
    .line 47
    move-result-wide v4

    .line 48
    invoke-virtual {v1, v4, v5}, Ljava/io/File;->setLastModified(J)Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eqz v0, :cond_1

    .line 53
    .line 54
    return-void

    .line 55
    :cond_1
    new-instance v0, Llqm;

    .line 56
    .line 57
    const-string v1, "Failed to update last-used timestamp for "

    .line 58
    .line 59
    invoke-static {v3, p0, v1}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-direct {v0, p0}, Llqm;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw v0

    .line 67
    :catch_0
    move-exception v1

    .line 68
    new-instance v2, Llqm;

    .line 69
    .line 70
    const-string v3, ": "

    .line 71
    .line 72
    invoke-static {v1, p0, v0, v3}, Ldkc;->b(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-direct {v2, p0, v1}, Llqm;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 77
    .line 78
    .line 79
    throw v2
.end method


# virtual methods
.method public final A(C)C
    .locals 4

    .line 1
    invoke-direct {p0}, Lnyp;->F()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    :goto_0
    if-gt v1, v0, :cond_2

    .line 9
    .line 10
    add-int v2, v1, v0

    .line 11
    .line 12
    shr-int/lit8 v2, v2, 0x1

    .line 13
    .line 14
    invoke-direct {p0, v2}, Lnyp;->D(I)C

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-ge v3, p1, :cond_0

    .line 19
    .line 20
    add-int/lit8 v2, v2, 0x1

    .line 21
    .line 22
    move v1, v2

    .line 23
    goto :goto_1

    .line 24
    :cond_0
    if-le v3, p1, :cond_1

    .line 25
    .line 26
    add-int/lit8 v2, v2, -0x1

    .line 27
    .line 28
    move v0, v2

    .line 29
    :goto_1
    goto :goto_0

    .line 30
    :cond_1
    invoke-direct {p0, v2}, Lnyp;->E(I)C

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    :cond_2
    return p1
.end method

.method public final B(C)C
    .locals 5

    .line 1
    invoke-direct {p0}, Lnyp;->F()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    :goto_0
    if-gt v1, v0, :cond_2

    .line 9
    .line 10
    add-int v2, v1, v0

    .line 11
    .line 12
    iget-object v3, p0, Lnyp;->b:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v3, [S

    .line 15
    .line 16
    shr-int/lit8 v2, v2, 0x1

    .line 17
    .line 18
    aget-short v3, v3, v2

    .line 19
    .line 20
    invoke-direct {p0, v3}, Lnyp;->E(I)C

    .line 21
    .line 22
    .line 23
    move-result v4

    .line 24
    if-ge v4, p1, :cond_0

    .line 25
    .line 26
    add-int/lit8 v2, v2, 0x1

    .line 27
    .line 28
    move v1, v2

    .line 29
    goto :goto_1

    .line 30
    :cond_0
    if-le v4, p1, :cond_1

    .line 31
    .line 32
    add-int/lit8 v2, v2, -0x1

    .line 33
    .line 34
    move v0, v2

    .line 35
    :goto_1
    goto :goto_0

    .line 36
    :cond_1
    invoke-direct {p0, v3}, Lnyp;->D(I)C

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    :cond_2
    return p1
.end method

.method public final a(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    move-object/from16 v0, p6

    .line 2
    .line 3
    instance-of v2, v0, Lnyn;

    .line 4
    .line 5
    if-eqz v2, :cond_0

    .line 6
    .line 7
    move-object v2, v0

    .line 8
    check-cast v2, Lnyn;

    .line 9
    .line 10
    iget v3, v2, Lnyn;->c:I

    .line 11
    .line 12
    const/high16 v4, -0x80000000

    .line 13
    .line 14
    and-int v5, v3, v4

    .line 15
    .line 16
    if-eqz v5, :cond_0

    .line 17
    .line 18
    sub-int/2addr v3, v4

    .line 19
    iput v3, v2, Lnyn;->c:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v2, Lnyn;

    .line 23
    .line 24
    invoke-direct {v2, p0, v0}, Lnyn;-><init>(Lnyp;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    move-object v7, v2

    .line 28
    iget-object v0, v7, Lnyn;->a:Ljava/lang/Object;

    .line 29
    .line 30
    sget-object v8, Lacwf;->a:Lacwf;

    .line 31
    .line 32
    iget v2, v7, Lnyn;->c:I

    .line 33
    .line 34
    const/4 v9, 0x1

    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    if-ne v2, v9, :cond_1

    .line 38
    .line 39
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw v0

    .line 51
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    iget-object v10, p0, Lnyp;->a:Ljava/lang/Object;

    .line 55
    .line 56
    new-instance v0, Lnym;

    .line 57
    .line 58
    move-object v1, p0

    .line 59
    move-object v2, p1

    .line 60
    move-object v3, p2

    .line 61
    move-object v4, p3

    .line 62
    move-object v5, p4

    .line 63
    move-object/from16 v6, p5

    .line 64
    .line 65
    invoke-direct/range {v0 .. v6}, Lnym;-><init>(Lnyp;Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    iput v9, v7, Lnyn;->c:I

    .line 69
    .line 70
    new-instance v1, Lnyo;

    .line 71
    .line 72
    const/4 v2, 0x0

    .line 73
    invoke-direct {v1, v10, v0, v2}, Lnyo;-><init>(Lacwc;Lacxs;Lacvx;)V

    .line 74
    .line 75
    .line 76
    invoke-static {v1, v7}, Ladcl;->f(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    if-eq v0, v8, :cond_3

    .line 81
    .line 82
    :goto_1
    const-string v1, "withCancellation(...)"

    .line 83
    .line 84
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    move-object v8, v0

    .line 88
    :cond_3
    return-object v8
.end method

.method public final b(Lozf;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object p1, p1, Lozf;->j:Landroid/net/Uri;

    .line 4
    .line 5
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    new-instance v0, Lmap;

    .line 22
    .line 23
    const/4 v1, 0x4

    .line 24
    invoke-direct {v0, p1, v1}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final c(Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Lozf;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object p1, p1, Lozf;->j:Landroid/net/Uri;

    .line 4
    .line 5
    invoke-interface {v0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    new-instance v0, Lmap;

    .line 22
    .line 23
    const/4 v1, 0x6

    .line 24
    invoke-direct {v0, p1, v1}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final e(Ljava/lang/Object;Lnes;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    new-instance p1, Lmap;

    .line 13
    .line 14
    const/4 v0, 0x5

    .line 15
    invoke-direct {p1, p2, v0}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final f(Ljava/util/List;)Lmob;
    .locals 10

    .line 1
    new-instance v0, Lmob;

    .line 2
    .line 3
    invoke-direct {v0}, Lmob;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_8

    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lycb;

    .line 21
    .line 22
    :try_start_0
    invoke-interface {v1}, Lycb;->get()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lmnx;

    .line 27
    .line 28
    if-eqz v1, :cond_7

    .line 29
    .line 30
    iget-object v2, p0, Lnyp;->a:Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1

    .line 31
    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    :try_start_1
    iget-object v3, v1, Lmnx;->c:Lmoa;

    .line 35
    .line 36
    if-eqz v3, :cond_1

    .line 37
    .line 38
    iget-object v4, v1, Lmnx;->b:Lmny;

    .line 39
    .line 40
    if-eqz v4, :cond_1

    .line 41
    .line 42
    iget-object v5, v4, Lmny;->c:Lldk;

    .line 43
    .line 44
    invoke-virtual {v3, v5}, Lmoa;->a(Lldk;)Lmnw;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    iget v6, v6, Lmnw;->b:I
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1

    .line 49
    .line 50
    :try_start_2
    move-object v7, v2

    .line 51
    check-cast v7, Lvqp;

    .line 52
    .line 53
    iget-object v7, v7, Lvqp;->b:Ljava/lang/Object;
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_1

    .line 54
    .line 55
    const/4 v8, 0x5

    .line 56
    const/4 v9, 0x0

    .line 57
    if-ne v6, v8, :cond_0

    .line 58
    .line 59
    :try_start_3
    iget-object v3, v4, Lmny;->b:Ljava/lang/String;

    .line 60
    .line 61
    const-string v4, "com.google.android.gms.common.appdoctor.uuid"

    .line 62
    .line 63
    move-object v5, v7

    .line 64
    check-cast v5, Lmns;

    .line 65
    .line 66
    invoke-virtual {v5}, Lmns;->a()Landroid/os/Bundle;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    invoke-virtual {v5, v4, v3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    const-string v3, "mark_fix_completed"

    .line 74
    .line 75
    check-cast v7, Lmns;

    .line 76
    .line 77
    iget-object v4, v7, Lmns;->b:Landroid/content/ContentProviderClient;

    .line 78
    .line 79
    invoke-virtual {v4, v3, v9, v5}, Landroid/content/ContentProviderClient;->call(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_0
    invoke-virtual {v3, v5}, Lmoa;->a(Lldk;)Lmnw;

    .line 84
    .line 85
    .line 86
    iget-object v3, v4, Lmny;->b:Ljava/lang/String;

    .line 87
    .line 88
    const-string v4, "com.google.android.gms.common.appdoctor.uuid"

    .line 89
    .line 90
    move-object v5, v7

    .line 91
    check-cast v5, Lmns;

    .line 92
    .line 93
    invoke-virtual {v5}, Lmns;->a()Landroid/os/Bundle;

    .line 94
    .line 95
    .line 96
    move-result-object v5

    .line 97
    invoke-virtual {v5, v4, v3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    const-string v3, "mark_fix_attempted"

    .line 101
    .line 102
    check-cast v7, Lmns;

    .line 103
    .line 104
    iget-object v4, v7, Lmns;->b:Landroid/content/ContentProviderClient;

    .line 105
    .line 106
    invoke-virtual {v4, v3, v9, v5}, Landroid/content/ContentProviderClient;->call(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_1
    const-string v3, "AppDoctor"

    .line 111
    .line 112
    const-string v4, "Null CompletionResult from Fixer."

    .line 113
    .line 114
    invoke-static {v3, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_3
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_0
    .catch Ljava/lang/InterruptedException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_1

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :catch_0
    :try_start_4
    move-object v3, v2

    .line 119
    check-cast v3, Lvqp;

    .line 120
    .line 121
    iget-object v3, v3, Lvqp;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast v2, Lvqp;

    .line 124
    .line 125
    iget-object v2, v2, Lvqp;->c:Ljava/lang/Object;

    .line 126
    .line 127
    sget-object v4, Llec;->a:Llec;

    .line 128
    .line 129
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 130
    .line 131
    .line 132
    move-result-object v4

    .line 133
    iget-object v5, v1, Lmnx;->b:Lmny;

    .line 134
    .line 135
    invoke-virtual {v4}, Laawz;->O()V

    .line 136
    .line 137
    .line 138
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 139
    .line 140
    check-cast v6, Llec;

    .line 141
    .line 142
    iget-object v7, v5, Lmny;->c:Lldk;

    .line 143
    .line 144
    invoke-virtual {v7}, Lldk;->a()I

    .line 145
    .line 146
    .line 147
    move-result v7

    .line 148
    iput v7, v6, Llec;->b:I

    .line 149
    .line 150
    invoke-virtual {v4}, Laawz;->O()V

    .line 151
    .line 152
    .line 153
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast v6, Llec;

    .line 156
    .line 157
    iget-object v5, v5, Lmny;->b:Ljava/lang/String;

    .line 158
    .line 159
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    iput-object v5, v6, Llec;->d:Ljava/lang/String;

    .line 163
    .line 164
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 165
    .line 166
    .line 167
    move-result-object v4

    .line 168
    check-cast v4, Llec;

    .line 169
    .line 170
    move-object v5, v3

    .line 171
    check-cast v5, Lmoa;

    .line 172
    .line 173
    iget-object v5, v5, Lmoa;->a:Lldi;

    .line 174
    .line 175
    check-cast v3, Lmoa;

    .line 176
    .line 177
    iget-object v3, v3, Lmoa;->b:Landroid/content/Context;

    .line 178
    .line 179
    check-cast v2, Lrig;

    .line 180
    .line 181
    invoke-virtual {v2, v3, v4, v5}, Lrig;->i(Landroid/content/Context;Llec;Lldi;)V

    .line 182
    .line 183
    .line 184
    :cond_2
    :goto_1
    iget-boolean v2, v0, Lmob;->a:Z

    .line 185
    .line 186
    invoke-virtual {v1}, Lmnx;->b()Z

    .line 187
    .line 188
    .line 189
    move-result v3

    .line 190
    or-int/2addr v2, v3

    .line 191
    iput-boolean v2, v0, Lmob;->a:Z

    .line 192
    .line 193
    iget-boolean v2, v0, Lmob;->b:Z

    .line 194
    .line 195
    invoke-virtual {v1}, Lmnx;->a()Z

    .line 196
    .line 197
    .line 198
    move-result v3

    .line 199
    or-int/2addr v2, v3

    .line 200
    iput-boolean v2, v0, Lmob;->b:Z

    .line 201
    .line 202
    invoke-virtual {v1}, Lmnx;->a()Z

    .line 203
    .line 204
    .line 205
    move-result v2

    .line 206
    const/16 v3, 0xc

    .line 207
    .line 208
    if-eqz v2, :cond_5

    .line 209
    .line 210
    iget-object v2, v1, Lmnx;->c:Lmoa;

    .line 211
    .line 212
    if-eqz v2, :cond_5

    .line 213
    .line 214
    iget-object v1, v2, Lmoa;->b:Landroid/content/Context;

    .line 215
    .line 216
    const-class v2, Lmof;

    .line 217
    .line 218
    monitor-enter v2
    :try_end_4
    .catch Ljava/lang/InterruptedException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_1

    .line 219
    :try_start_5
    sget-object v4, Lmof;->b:Ljava/lang/Thread;

    .line 220
    .line 221
    if-eqz v4, :cond_3

    .line 222
    .line 223
    invoke-virtual {v4}, Ljava/lang/Thread;->isAlive()Z

    .line 224
    .line 225
    .line 226
    move-result v4

    .line 227
    if-eqz v4, :cond_3

    .line 228
    .line 229
    sget-object v1, Lmof;->b:Ljava/lang/Thread;

    .line 230
    .line 231
    invoke-static {v1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    monitor-exit v2

    .line 235
    goto/16 :goto_5

    .line 236
    .line 237
    :cond_3
    sget-object v4, Lmof;->a:Ljava/lang/Thread;

    .line 238
    .line 239
    if-eqz v4, :cond_4

    .line 240
    .line 241
    sget-object v5, Lmof;->b:Ljava/lang/Thread;

    .line 242
    .line 243
    if-eq v4, v5, :cond_4

    .line 244
    .line 245
    invoke-virtual {v4}, Ljava/lang/Thread;->interrupt()V

    .line 246
    .line 247
    .line 248
    :cond_4
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 249
    .line 250
    .line 251
    move-result-object v1

    .line 252
    new-instance v4, Ljava/lang/Thread;

    .line 253
    .line 254
    new-instance v5, Llkx;

    .line 255
    .line 256
    invoke-direct {v5, v1, v3}, Llkx;-><init>(Ljava/lang/Object;I)V

    .line 257
    .line 258
    .line 259
    invoke-direct {v4, v5}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v4}, Ljava/lang/Thread;->start()V

    .line 263
    .line 264
    .line 265
    sput-object v4, Lmof;->a:Ljava/lang/Thread;

    .line 266
    .line 267
    sput-object v4, Lmof;->b:Ljava/lang/Thread;

    .line 268
    .line 269
    monitor-exit v2

    .line 270
    goto :goto_5

    .line 271
    :goto_2
    monitor-exit v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 272
    :try_start_6
    throw v1

    .line 273
    :catchall_0
    move-exception v1

    .line 274
    goto :goto_2

    .line 275
    :cond_5
    invoke-virtual {v1}, Lmnx;->b()Z

    .line 276
    .line 277
    .line 278
    move-result v1

    .line 279
    if-eqz v1, :cond_7

    .line 280
    .line 281
    const-class v1, Lmof;

    .line 282
    .line 283
    monitor-enter v1
    :try_end_6
    .catch Ljava/lang/InterruptedException; {:try_start_6 .. :try_end_6} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_1

    .line 284
    :try_start_7
    sget-object v2, Lmof;->a:Ljava/lang/Thread;

    .line 285
    .line 286
    if-eqz v2, :cond_6

    .line 287
    .line 288
    invoke-virtual {v2}, Ljava/lang/Thread;->isAlive()Z

    .line 289
    .line 290
    .line 291
    move-result v2

    .line 292
    if-eqz v2, :cond_6

    .line 293
    .line 294
    sget-object v2, Lmof;->a:Ljava/lang/Thread;

    .line 295
    .line 296
    invoke-static {v2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 297
    .line 298
    .line 299
    monitor-exit v1

    .line 300
    goto :goto_5

    .line 301
    :cond_6
    new-instance v2, Ljava/lang/Thread;

    .line 302
    .line 303
    new-instance v4, Ljuo;

    .line 304
    .line 305
    invoke-direct {v4, v3}, Ljuo;-><init>(I)V

    .line 306
    .line 307
    .line 308
    invoke-direct {v2, v4}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v2}, Ljava/lang/Thread;->start()V

    .line 312
    .line 313
    .line 314
    sput-object v2, Lmof;->a:Ljava/lang/Thread;

    .line 315
    .line 316
    monitor-exit v1

    .line 317
    goto :goto_5

    .line 318
    :goto_3
    monitor-exit v1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 319
    :try_start_8
    throw v2
    :try_end_8
    .catch Ljava/lang/InterruptedException; {:try_start_8 .. :try_end_8} :catch_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_8 .. :try_end_8} :catch_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_8 .. :try_end_8} :catch_1

    .line 320
    :catchall_1
    move-exception v2

    .line 321
    goto :goto_3

    .line 322
    :catch_1
    move-exception v1

    .line 323
    goto :goto_4

    .line 324
    :catch_2
    move-exception v1

    .line 325
    :goto_4
    const-string v2, "AppDoctorFixerFramework"

    .line 326
    .line 327
    const-string v3, "applyFixes future failed"

    .line 328
    .line 329
    invoke-static {v2, v3, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 330
    .line 331
    .line 332
    goto :goto_5

    .line 333
    :catch_3
    move-exception v1

    .line 334
    const-string v2, "AppDoctorFixerFramework"

    .line 335
    .line 336
    const-string v3, "applyFixes future interrupted"

    .line 337
    .line 338
    invoke-static {v2, v3, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 339
    .line 340
    .line 341
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 342
    .line 343
    .line 344
    move-result-object v1

    .line 345
    invoke-virtual {v1}, Ljava/lang/Thread;->interrupt()V

    .line 346
    .line 347
    .line 348
    :cond_7
    :goto_5
    goto/16 :goto_0

    .line 349
    .line 350
    :cond_8
    return-object v0
.end method

.method public final g(Lmoa;)Lmoc;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v4, p1

    .line 4
    .line 5
    new-instance v2, Lmob;

    .line 6
    .line 7
    invoke-direct {v2}, Lmob;-><init>()V

    .line 8
    .line 9
    .line 10
    :try_start_0
    iget-object v0, v1, Lnyp;->b:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    new-instance v3, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result v5

    .line 22
    invoke-direct {v3, v5}, Ljava/util/ArrayList;-><init>(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 23
    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    :try_start_1
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 27
    .line 28
    .line 29
    move-result-object v6

    .line 30
    :goto_0
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v7

    .line 34
    if-eqz v7, :cond_5

    .line 35
    .line 36
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v7

    .line 40
    check-cast v7, Lmny;

    .line 41
    .line 42
    invoke-virtual {v7, v4}, Lmny;->a(Lmoa;)Z

    .line 43
    .line 44
    .line 45
    move-result v7

    .line 46
    if-eqz v7, :cond_4

    .line 47
    .line 48
    iget-object v6, v4, Lmoa;->b:Landroid/content/Context;

    .line 49
    .line 50
    new-instance v7, Lnyp;

    .line 51
    .line 52
    invoke-direct {v7, v6}, Lnyp;-><init>(Landroid/content/Context;)V

    .line 53
    .line 54
    .line 55
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    move v9, v5

    .line 60
    move v10, v9

    .line 61
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 62
    .line 63
    .line 64
    move-result v11

    .line 65
    if-eqz v11, :cond_2

    .line 66
    .line 67
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v11

    .line 71
    check-cast v11, Lmny;

    .line 72
    .line 73
    new-instance v12, Lmnz;

    .line 74
    .line 75
    invoke-direct {v12, v4}, Lmnz;-><init>(Lmoa;)V

    .line 76
    .line 77
    .line 78
    iput-object v11, v12, Lmnz;->g:Lmny;

    .line 79
    .line 80
    invoke-virtual {v12}, Lmnz;->a()Lmoa;

    .line 81
    .line 82
    .line 83
    move-result-object v12

    .line 84
    invoke-virtual {v11, v12}, Lmny;->a(Lmoa;)Z

    .line 85
    .line 86
    .line 87
    move-result v13

    .line 88
    if-nez v13, :cond_0

    .line 89
    .line 90
    sget-object v11, Lmnx;->a:Lmnx;

    .line 91
    .line 92
    invoke-static {v11}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 93
    .line 94
    .line 95
    move-result-object v11

    .line 96
    move v8, v5

    .line 97
    const/16 v17, 0x1

    .line 98
    .line 99
    goto :goto_3

    .line 100
    :cond_0
    new-instance v13, Lmnz;

    .line 101
    .line 102
    invoke-direct {v13, v12}, Lmnz;-><init>(Lmoa;)V

    .line 103
    .line 104
    .line 105
    new-instance v12, Lmnw;

    .line 106
    .line 107
    iget-object v15, v11, Lmny;->e:Lmnv;

    .line 108
    .line 109
    iget-object v8, v15, Lmnv;->a:Lldk;

    .line 110
    .line 111
    const/16 v17, 0x1

    .line 112
    .line 113
    const/4 v14, 0x3

    .line 114
    invoke-direct {v12, v8, v14}, Lmnw;-><init>(Lldk;I)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v13, v12}, Lmnz;->b(Lmnw;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v13}, Lmnz;->a()Lmoa;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    invoke-virtual {v11, v8, v15, v7}, Lmny;->c(Lmoa;Lmnv;Lnyp;)Lmoa;

    .line 125
    .line 126
    .line 127
    iget-boolean v12, v11, Lmny;->f:Z

    .line 128
    .line 129
    if-eqz v12, :cond_1

    .line 130
    .line 131
    new-instance v12, Lftq;

    .line 132
    .line 133
    const/16 v13, 0xb

    .line 134
    .line 135
    invoke-direct {v12, v11, v8, v7, v13}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 136
    .line 137
    .line 138
    invoke-static {v12}, Lrfl;->ac(Ljava/util/concurrent/Callable;)Lycb;

    .line 139
    .line 140
    .line 141
    move-result-object v8

    .line 142
    goto :goto_2

    .line 143
    :cond_1
    invoke-virtual {v11, v8, v7, v15}, Lmny;->b(Lmoa;Lnyp;Lmnv;)Lmnx;

    .line 144
    .line 145
    .line 146
    move-result-object v8

    .line 147
    invoke-static {v8}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 148
    .line 149
    .line 150
    move-result-object v8

    .line 151
    :goto_2
    move-object v11, v8

    .line 152
    move/from16 v8, v17

    .line 153
    .line 154
    :goto_3
    or-int/2addr v10, v8

    .line 155
    invoke-interface {v11}, Lycb;->isDone()Z

    .line 156
    .line 157
    .line 158
    move-result v8

    .line 159
    xor-int/lit8 v8, v8, 0x1

    .line 160
    .line 161
    or-int/2addr v9, v8

    .line 162
    invoke-interface {v3, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 163
    .line 164
    .line 165
    goto :goto_1

    .line 166
    :cond_2
    const/16 v16, 0x0

    .line 167
    .line 168
    if-nez v9, :cond_3

    .line 169
    .line 170
    :try_start_2
    invoke-static/range {v16 .. v16}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    invoke-virtual {v1, v3}, Lnyp;->f(Ljava/util/List;)Lmob;

    .line 175
    .line 176
    .line 177
    move-result-object v1

    .line 178
    move-object v2, v1

    .line 179
    goto :goto_4

    .line 180
    :cond_3
    new-instance v7, Lmob;

    .line 181
    .line 182
    invoke-direct {v7}, Lmob;-><init>()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 183
    .line 184
    .line 185
    :try_start_3
    new-instance v0, Lhpa;

    .line 186
    .line 187
    const/16 v5, 0xa

    .line 188
    .line 189
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Lnyp;Lmob;Ljava/util/List;Lmoa;I)V

    .line 190
    .line 191
    .line 192
    invoke-static {v0}, Ljava/util/concurrent/Executors;->callable(Ljava/lang/Runnable;)Ljava/util/concurrent/Callable;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    invoke-static {v0}, Lrfl;->ac(Ljava/util/concurrent/Callable;)Lycb;

    .line 197
    .line 198
    .line 199
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 200
    move-object v2, v7

    .line 201
    :goto_4
    :try_start_4
    new-instance v1, Lmoc;

    .line 202
    .line 203
    invoke-direct {v1, v10, v0}, Lmoc;-><init>(ZLycb;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 204
    .line 205
    .line 206
    invoke-virtual {v2}, Lmob;->b()Z

    .line 207
    .line 208
    .line 209
    move-result v0

    .line 210
    if-eqz v0, :cond_6

    .line 211
    .line 212
    invoke-virtual {v2, v6}, Lmob;->a(Landroid/content/Context;)V

    .line 213
    .line 214
    .line 215
    goto :goto_6

    .line 216
    :catchall_0
    move-exception v0

    .line 217
    move-object v2, v7

    .line 218
    goto :goto_7

    .line 219
    :cond_4
    move-object/from16 v1, p0

    .line 220
    .line 221
    goto/16 :goto_0

    .line 222
    .line 223
    :cond_5
    const/16 v16, 0x0

    .line 224
    .line 225
    :try_start_5
    new-instance v1, Lmoc;

    .line 226
    .line 227
    invoke-static/range {v16 .. v16}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    invoke-direct {v1, v5, v0}, Lmoc;-><init>(ZLycb;)V
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 232
    .line 233
    .line 234
    invoke-virtual {v2}, Lmob;->b()Z

    .line 235
    .line 236
    .line 237
    move-result v0

    .line 238
    if-eqz v0, :cond_6

    .line 239
    .line 240
    iget-object v0, v4, Lmoa;->b:Landroid/content/Context;

    .line 241
    .line 242
    goto :goto_5

    .line 243
    :catch_0
    move-exception v0

    .line 244
    :try_start_6
    const-string v1, "AppDoctorFixerFramework"

    .line 245
    .line 246
    invoke-static {v0, v4, v1}, Lrfl;->ab(Ljava/lang/RuntimeException;Lmoa;Ljava/lang/String;)V

    .line 247
    .line 248
    .line 249
    new-instance v1, Lmoc;

    .line 250
    .line 251
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    invoke-direct {v1, v5, v0}, Lmoc;-><init>(ZLycb;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 256
    .line 257
    .line 258
    invoke-virtual {v2}, Lmob;->b()Z

    .line 259
    .line 260
    .line 261
    move-result v0

    .line 262
    if-eqz v0, :cond_6

    .line 263
    .line 264
    iget-object v0, v4, Lmoa;->b:Landroid/content/Context;

    .line 265
    .line 266
    :goto_5
    invoke-virtual {v2, v0}, Lmob;->a(Landroid/content/Context;)V

    .line 267
    .line 268
    .line 269
    :cond_6
    :goto_6
    return-object v1

    .line 270
    :catchall_1
    move-exception v0

    .line 271
    :goto_7
    invoke-virtual {v2}, Lmob;->b()Z

    .line 272
    .line 273
    .line 274
    move-result v1

    .line 275
    if-eqz v1, :cond_7

    .line 276
    .line 277
    iget-object v1, v4, Lmoa;->b:Landroid/content/Context;

    .line 278
    .line 279
    invoke-virtual {v2, v1}, Lmob;->a(Landroid/content/Context;)V

    .line 280
    .line 281
    .line 282
    :cond_7
    throw v0
.end method

.method public final h(Lmny;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    xor-int/lit8 v0, v0, 0x1

    .line 8
    .line 9
    const-string v1, "The same fixer cannot be added twice"

    .line 10
    .line 11
    invoke-static {v0, v1}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final i()Lmnd;
    .locals 13

    .line 1
    iget-object v0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lwys;

    .line 4
    .line 5
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x1

    .line 14
    xor-int/2addr v1, v2

    .line 15
    const-string v3, "at least one range has to be specified"

    .line 16
    .line 17
    invoke-static {v1, v3}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    sget-object v1, Lxaa;->a:Lxaa;

    .line 21
    .line 22
    new-instance v1, Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 25
    .line 26
    .line 27
    move-object v3, v0

    .line 28
    check-cast v3, Lxed;

    .line 29
    .line 30
    iget v3, v3, Lxed;->d:I

    .line 31
    .line 32
    const/4 v4, 0x0

    .line 33
    move v5, v4

    .line 34
    :goto_0
    if-ge v5, v3, :cond_0

    .line 35
    .line 36
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v6

    .line 40
    check-cast v6, Lpqu;

    .line 41
    .line 42
    iget-object v7, v6, Lpqu;->a:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-virtual {v6}, Lpqu;->n()Lmnj;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    check-cast v7, Lxdz;

    .line 49
    .line 50
    invoke-static {v7, v6, v1}, Lswq;->n(Lxdz;Ljava/lang/Object;Ljava/util/List;)V

    .line 51
    .line 52
    .line 53
    add-int/lit8 v5, v5, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_0
    invoke-static {v1}, Lswq;->m(Ljava/util/List;)Lxaa;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    invoke-virtual {v0}, Lxaa;->a()Lwze;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    invoke-virtual {v1}, Lwze;->js()Lxaf;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    const/4 v5, 0x0

    .line 73
    move v8, v4

    .line 74
    move-object v6, v5

    .line 75
    move-object v7, v6

    .line 76
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 77
    .line 78
    .line 79
    move-result v9

    .line 80
    if-eqz v9, :cond_4

    .line 81
    .line 82
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v9

    .line 86
    check-cast v9, Ljava/util/Map$Entry;

    .line 87
    .line 88
    if-nez v8, :cond_1

    .line 89
    .line 90
    move-object v5, v9

    .line 91
    :cond_1
    invoke-virtual {v1}, Lwze;->size()I

    .line 92
    .line 93
    .line 94
    move-result v10

    .line 95
    add-int/lit8 v10, v10, -0x1

    .line 96
    .line 97
    if-ne v8, v10, :cond_2

    .line 98
    .line 99
    move-object v6, v9

    .line 100
    :cond_2
    if-eqz v7, :cond_3

    .line 101
    .line 102
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v10

    .line 106
    check-cast v10, Lxdz;

    .line 107
    .line 108
    invoke-virtual {v7, v10}, Lxdz;->l(Lxdz;)Z

    .line 109
    .line 110
    .line 111
    move-result v10

    .line 112
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v11

    .line 116
    const-string v12, "ranges have to be connected. Range %s and %s were not"

    .line 117
    .line 118
    invoke-static {v10, v12, v7, v11}, Lwcs;->bq(ZLjava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    :cond_3
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v7

    .line 125
    check-cast v7, Lxdz;

    .line 126
    .line 127
    add-int/lit8 v8, v8, 0x1

    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_4
    const-string v1, "first range can not be null"

    .line 131
    .line 132
    invoke-static {v5, v1}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    const-string v1, "last range can not be null"

    .line 136
    .line 137
    invoke-static {v6, v1}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    check-cast v1, Lxdz;

    .line 145
    .line 146
    invoke-virtual {v1}, Lxdz;->j()Z

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    if-nez v1, :cond_5

    .line 151
    .line 152
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    instance-of v1, v1, Lmnm;

    .line 157
    .line 158
    if-nez v1, :cond_5

    .line 159
    .line 160
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 161
    .line 162
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    new-array v1, v2, [Ljava/lang/Object;

    .line 167
    .line 168
    aput-object v0, v1, v4

    .line 169
    .line 170
    const-string v0, "Evaluator has to be constant for range without lower bound. Range: %s"

    .line 171
    .line 172
    invoke-static {v0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    throw p0

    .line 180
    :cond_5
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    check-cast v1, Lxdz;

    .line 185
    .line 186
    invoke-virtual {v1}, Lxdz;->k()Z

    .line 187
    .line 188
    .line 189
    move-result v1

    .line 190
    if-nez v1, :cond_6

    .line 191
    .line 192
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    instance-of v1, v1, Lmnm;

    .line 197
    .line 198
    if-nez v1, :cond_6

    .line 199
    .line 200
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 201
    .line 202
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    new-array v1, v2, [Ljava/lang/Object;

    .line 207
    .line 208
    aput-object v0, v1, v4

    .line 209
    .line 210
    const-string v0, "Evaluator has to be constant for range without upper bound. Range: %s"

    .line 211
    .line 212
    invoke-static {v0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    throw p0

    .line 220
    :cond_6
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 221
    .line 222
    new-instance v1, Lmnq;

    .line 223
    .line 224
    invoke-direct {v1, v0, v5, v6, p0}, Lmnq;-><init>(Lxaa;Ljava/util/Map$Entry;Ljava/util/Map$Entry;Lmnd;)V

    .line 225
    .line 226
    .line 227
    return-object v1
.end method

.method public final declared-synchronized j(IJJI)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    iget-object v0, v1, Lnyp;->b:Ljava/lang/Object;

    .line 5
    .line 6
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 7
    .line 8
    .line 9
    move-result-wide v2

    .line 10
    move-object v4, v0

    .line 11
    check-cast v4, Ljava/util/concurrent/atomic/AtomicLong;

    .line 12
    .line 13
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 14
    .line 15
    .line 16
    move-result-wide v4

    .line 17
    const-wide/16 v6, -0x1

    .line 18
    .line 19
    cmp-long v4, v4, v6

    .line 20
    .line 21
    if-eqz v4, :cond_0

    .line 22
    .line 23
    check-cast v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 24
    .line 25
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 26
    .line 27
    .line 28
    move-result-wide v4

    .line 29
    sub-long v4, v2, v4

    .line 30
    .line 31
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 32
    .line 33
    const-wide/32 v6, 0x1b7740

    .line 34
    .line 35
    .line 36
    cmp-long v0, v4, v6

    .line 37
    .line 38
    if-lez v0, :cond_1

    .line 39
    .line 40
    :cond_0
    iget-object v0, v1, Lnyp;->a:Ljava/lang/Object;

    .line 41
    .line 42
    if-eqz v0, :cond_1

    .line 43
    .line 44
    new-instance v4, Llod;

    .line 45
    .line 46
    const/4 v5, 0x1

    .line 47
    new-array v5, v5, [Llnu;

    .line 48
    .line 49
    new-instance v6, Llnu;

    .line 50
    .line 51
    const/4 v15, 0x0

    .line 52
    const/16 v16, 0x0

    .line 53
    .line 54
    const/16 v7, 0x7476

    .line 55
    .line 56
    const/4 v9, 0x0

    .line 57
    const/4 v14, 0x0

    .line 58
    move/from16 v8, p1

    .line 59
    .line 60
    move-wide/from16 v10, p2

    .line 61
    .line 62
    move-wide/from16 v12, p4

    .line 63
    .line 64
    move/from16 v17, p6

    .line 65
    .line 66
    invoke-direct/range {v6 .. v17}, Llnu;-><init>(IIIJJLjava/lang/String;Ljava/lang/String;II)V

    .line 67
    .line 68
    .line 69
    const/4 v7, 0x0

    .line 70
    aput-object v6, v5, v7

    .line 71
    .line 72
    invoke-static {v5}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    invoke-direct {v4, v7, v5}, Llod;-><init>(ILjava/util/List;)V

    .line 77
    .line 78
    .line 79
    invoke-interface {v0, v4}, Lloe;->a(Llod;)Lmgt;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    new-instance v4, Lmiq;

    .line 84
    .line 85
    invoke-direct {v4, v1, v2, v3, v7}, Lmiq;-><init>(Ljava/lang/Object;JI)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v0, v4}, Lmgt;->m(Lmgo;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 89
    .line 90
    .line 91
    monitor-exit p0

    .line 92
    goto :goto_0

    .line 93
    :cond_1
    monitor-exit p0

    .line 94
    :goto_0
    return-void

    .line 95
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 96
    throw v0

    .line 97
    :catchall_0
    move-exception v0

    .line 98
    goto :goto_1
.end method

.method public final m(Ljava/util/Map;)Ljava/lang/String;
    .locals 3

    .line 1
    invoke-static {}, Lnyp;->l()Llqy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "hades_persephone_risk"

    .line 6
    .line 7
    :try_start_0
    iget-object v2, p0, Lnyp;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast v2, Lmmr;

    .line 10
    .line 11
    invoke-virtual {v2, v1, p1, v0}, Lmmr;->a(Ljava/lang/String;Ljava/util/Map;Llqy;)Lmgt;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 16
    .line 17
    const-wide/32 v1, 0xea60

    .line 18
    .line 19
    .line 20
    invoke-static {p1, v1, v2, v0}, Lpjh;->bu(Lmgt;JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lkpp;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_0

    .line 25
    .line 26
    invoke-virtual {p1}, Lkpp;->l()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :catch_0
    move-exception p1

    .line 32
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Landroid/content/Context;

    .line 35
    .line 36
    invoke-static {p0, p1}, Lnyp;->k(Landroid/content/Context;Ljava/lang/Throwable;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :catch_1
    move-exception p1

    .line 42
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, Landroid/content/Context;

    .line 52
    .line 53
    invoke-static {p0, p1}, Lnyp;->k(Landroid/content/Context;Ljava/lang/Throwable;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    goto :goto_0

    .line 58
    :catch_2
    move-exception p1

    .line 59
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 60
    .line 61
    invoke-virtual {p1}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    if-eqz v0, :cond_0

    .line 66
    .line 67
    invoke-virtual {p1}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    :cond_0
    check-cast p0, Landroid/content/Context;

    .line 72
    .line 73
    invoke-static {p0, p1}, Lnyp;->k(Landroid/content/Context;Ljava/lang/Throwable;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    :goto_0
    return-object p0
.end method

.method public final n()Llqn;
    .locals 2

    .line 1
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const-string v1, "tmp_"

    .line 14
    .line 15
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {p0, v0}, Lnyp;->o(Ljava/lang/String;)Llqn;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public final o(Ljava/lang/String;)Llqn;
    .locals 4

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    sget-object v1, Lmbm;->a:Lkvl;

    .line 4
    .line 5
    invoke-virtual {p0}, Lnyp;->q()Ljava/io/File;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget v1, Lmbp;->a:I

    .line 10
    .line 11
    invoke-static {p0, p1}, Lkvl;->k(Ljava/io/File;Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-direct {v0, p0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    new-instance p0, Llqn;

    .line 19
    .line 20
    new-instance p1, Ljava/io/File;

    .line 21
    .line 22
    sget-object v1, Lmbm;->a:Lkvl;

    .line 23
    .line 24
    const-string v1, "the.apk"

    .line 25
    .line 26
    invoke-static {v0, v1}, Lkvl;->k(Ljava/io/File;Ljava/lang/String;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-direct {p1, v1}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    new-instance v1, Ljava/io/File;

    .line 34
    .line 35
    sget-object v2, Lmbm;->a:Lkvl;

    .line 36
    .line 37
    const-string v2, "opt"

    .line 38
    .line 39
    invoke-static {v0, v2}, Lkvl;->k(Ljava/io/File;Ljava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-direct {v1, v2}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    new-instance v2, Ljava/io/File;

    .line 47
    .line 48
    sget-object v3, Lmbm;->a:Lkvl;

    .line 49
    .line 50
    const-string v3, "t"

    .line 51
    .line 52
    invoke-static {v0, v3}, Lkvl;->k(Ljava/io/File;Ljava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-direct {v2, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-direct {p0, p1, v1, v2}, Llqn;-><init>(Ljava/io/File;Ljava/io/File;Ljava/io/File;)V

    .line 60
    .line 61
    .line 62
    return-object p0
.end method

.method public final p(Llqs;)Llqn;
    .locals 0

    .line 1
    iget-object p1, p1, Llqs;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lnyp;->o(Ljava/lang/String;)Llqn;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Llqn;->b()Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-static {p0}, Lnyp;->u(Llqn;)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final q()Ljava/io/File;
    .locals 2

    .line 1
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Landroid/content/Context;

    .line 4
    .line 5
    const-string v0, "dg_cache"

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getDir(Ljava/lang/String;I)Ljava/io/File;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final r()V
    .locals 4

    .line 1
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Ljava/io/File;

    .line 18
    .line 19
    invoke-static {v1}, Lnyp;->C(Ljava/io/File;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-nez v2, :cond_0

    .line 24
    .line 25
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    new-instance v2, Ljava/lang/StringBuilder;

    .line 30
    .line 31
    const-string v3, "Failed to clean up temporary file "

    .line 32
    .line 33
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    const/16 v1, 0x2e

    .line 40
    .line 41
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    const-string v2, "DG"

    .line 49
    .line 50
    invoke-static {v2, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 51
    .line 52
    .line 53
    :cond_0
    goto :goto_0

    .line 54
    :cond_1
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method public final v(Lpqu;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lwys;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final w()V
    .locals 1

    .line 1
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laf;

    .line 4
    .line 5
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "PreferencePageNavigator_Dialog"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Laz;->e(Ljava/lang/String;)Lac;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    instance-of v0, p0, Lq;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    check-cast p0, Lq;

    .line 20
    .line 21
    invoke-virtual {p0}, Lq;->dismiss()V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final x(Landroid/content/Intent;ILandroid/os/Bundle;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnyp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lac;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Lac;->ao(Landroid/content/Intent;ILandroid/os/Bundle;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final y([Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;
    .locals 4

    .line 1
    sget-object v0, Lzdu;->a:Lzdu;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lzdt;

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v1, v0, Lzdt;->b:Laaxe;

    .line 13
    .line 14
    check-cast v1, Lzdu;

    .line 15
    .line 16
    const/4 v2, 0x3

    .line 17
    iput v2, v1, Lzdu;->c:I

    .line 18
    .line 19
    iget v2, v1, Lzdu;->b:I

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    or-int/2addr v2, v3

    .line 23
    iput v2, v1, Lzdu;->b:I

    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v1, v0, Lzdt;->b:Laaxe;

    .line 29
    .line 30
    check-cast v1, Lzdu;

    .line 31
    .line 32
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    iget v2, v1, Lzdu;->b:I

    .line 36
    .line 37
    or-int/lit8 v2, v2, 0x20

    .line 38
    .line 39
    iput v2, v1, Lzdu;->b:I

    .line 40
    .line 41
    iput-object p2, v1, Lzdu;->h:Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {v0}, Laawz;->O()V

    .line 44
    .line 45
    .line 46
    iget-object p2, v0, Lzdt;->b:Laaxe;

    .line 47
    .line 48
    check-cast p2, Lzdu;

    .line 49
    .line 50
    const-string v1, ""

    .line 51
    .line 52
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    iget v2, p2, Lzdu;->b:I

    .line 56
    .line 57
    or-int/lit8 v2, v2, 0x40

    .line 58
    .line 59
    iput v2, p2, Lzdu;->b:I

    .line 60
    .line 61
    iput-object v1, p2, Lzdu;->i:Ljava/lang/String;

    .line 62
    .line 63
    const/4 p2, 0x0

    .line 64
    aget-object v1, p1, p2

    .line 65
    .line 66
    if-eqz v1, :cond_0

    .line 67
    .line 68
    invoke-virtual {v0, v1}, Lzdt;->a(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    :cond_0
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 74
    .line 75
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 76
    .line 77
    iget-object p0, p0, Lgba;->g:Lgct;

    .line 78
    .line 79
    invoke-virtual {p0, v0}, Lgct;->b(Lzdt;)Lzdv;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    iget-object v0, p0, Lzdv;->c:Laaxu;

    .line 84
    .line 85
    invoke-interface {v0}, Laaxu;->size()I

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-ne v0, v3, :cond_1

    .line 90
    .line 91
    return-object p1

    .line 92
    :cond_1
    if-nez v0, :cond_2

    .line 93
    .line 94
    const/4 p0, 0x0

    .line 95
    return-object p0

    .line 96
    :cond_2
    iget-object p0, p0, Lzdv;->c:Laaxu;

    .line 97
    .line 98
    new-array p1, p2, [Ljava/lang/String;

    .line 99
    .line 100
    invoke-interface {p0, p1}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    check-cast p0, [Ljava/lang/String;

    .line 105
    .line 106
    return-object p0
.end method

.method public final z()V
    .locals 2

    .line 1
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljot;

    .line 4
    .line 5
    iget-object p0, p0, Ljot;->b:Lpzr;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lpzr;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 10
    .line 11
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->e()V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lpzr;->b:Lpzh;

    .line 16
    .line 17
    iput-object v0, p0, Lpzr;->a:Lpzh;

    .line 18
    .line 19
    iget-object v1, p0, Lpzr;->e:Ljot;

    .line 20
    .line 21
    invoke-virtual {v1}, Ljot;->a()V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lpzr;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->e()V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method
