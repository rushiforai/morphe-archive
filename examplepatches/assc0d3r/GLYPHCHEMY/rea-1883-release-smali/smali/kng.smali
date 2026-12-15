.class public final Lkng;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field public static final c:Lj$/time/Duration;

.field public static final d:Lj$/time/Duration;

.field public static final e:Lj$/time/Duration;

.field public static final f:Lacth;

.field public static final u:Lktq;


# instance fields
.field private A:Lowj;

.field private B:Ljava/lang/Boolean;

.field private C:Ljava/lang/Boolean;

.field private D:Ljava/lang/Boolean;

.field private final E:Lojl;

.field private final F:Lsej;

.field private final G:Lknc;

.field private final H:Lknb;

.field private final I:Lpvw;

.field private final J:Lsev;

.field private final K:Liyy;

.field public final g:Landroid/content/Context;

.field public final h:Lqhw;

.field public final i:Ladci;

.field public j:Lrbk;

.field public k:Landroid/view/View;

.field public l:Landroid/view/View;

.field public m:Landroid/view/View;

.field public n:Lsei;

.field public final o:Lkmh;

.field public p:Ladds;

.field public q:Ladds;

.field public r:Z

.field public final s:Lsgf;

.field public t:Lktq;

.field private final v:Ljava/util/concurrent/Executor;

.field private final w:Lycf;

.field private final x:Lycf;

.field private y:Landroid/content/Context;

.field private z:Lowj;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lktq;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lkng;->u:Lktq;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/undo/ui/UndoUiExtension"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lkng;->a:Lxhg;

    .line 15
    .line 16
    const/16 v0, 0x43

    .line 17
    .line 18
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    const/16 v1, 0xb

    .line 23
    .line 24
    new-array v1, v1, [Ljava/lang/Integer;

    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    aput-object v0, v1, v2

    .line 28
    .line 29
    const/16 v0, 0x3b

    .line 30
    .line 31
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const/4 v2, 0x1

    .line 36
    aput-object v0, v1, v2

    .line 37
    .line 38
    const/16 v0, 0x37

    .line 39
    .line 40
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const/4 v2, 0x2

    .line 45
    aput-object v0, v1, v2

    .line 46
    .line 47
    const/16 v0, 0x38

    .line 48
    .line 49
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    const/4 v2, 0x3

    .line 54
    aput-object v0, v1, v2

    .line 55
    .line 56
    const/16 v0, 0x3e

    .line 57
    .line 58
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    const/4 v2, 0x4

    .line 63
    aput-object v0, v1, v2

    .line 64
    .line 65
    const/16 v0, 0x42

    .line 66
    .line 67
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    const/4 v2, 0x5

    .line 72
    aput-object v0, v1, v2

    .line 73
    .line 74
    const/16 v0, -0x2719

    .line 75
    .line 76
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    const/4 v2, 0x6

    .line 81
    aput-object v0, v1, v2

    .line 82
    .line 83
    const/16 v0, -0x279d

    .line 84
    .line 85
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    const/4 v3, 0x7

    .line 90
    aput-object v0, v1, v3

    .line 91
    .line 92
    const/16 v0, -0x272b

    .line 93
    .line 94
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    const/16 v3, 0x8

    .line 99
    .line 100
    aput-object v0, v1, v3

    .line 101
    .line 102
    const/16 v0, -0x273b

    .line 103
    .line 104
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    const/16 v3, 0x9

    .line 109
    .line 110
    aput-object v0, v1, v3

    .line 111
    .line 112
    const/16 v0, -0x2712

    .line 113
    .line 114
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    const/16 v3, 0xa

    .line 119
    .line 120
    aput-object v0, v1, v3

    .line 121
    .line 122
    invoke-static {v1}, Lzws;->T([Ljava/lang/Object;)Ljava/util/Set;

    .line 123
    .line 124
    .line 125
    const-wide/16 v0, 0x3e8

    .line 126
    .line 127
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    const-string v1, "ofMillis(...)"

    .line 132
    .line 133
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    sput-object v0, Lkng;->b:Lj$/time/Duration;

    .line 137
    .line 138
    const-wide/16 v3, 0x1f40

    .line 139
    .line 140
    invoke-static {v3, v4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    sput-object v0, Lkng;->c:Lj$/time/Duration;

    .line 148
    .line 149
    const-wide/16 v3, 0x12c

    .line 150
    .line 151
    invoke-static {v3, v4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    sput-object v0, Lkng;->d:Lj$/time/Duration;

    .line 159
    .line 160
    const-wide/16 v3, 0xc8

    .line 161
    .line 162
    invoke-static {v3, v4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    sput-object v0, Lkng;->e:Lj$/time/Duration;

    .line 170
    .line 171
    new-instance v0, Lchp;

    .line 172
    .line 173
    invoke-direct {v0, v2}, Lchp;-><init>(I)V

    .line 174
    .line 175
    .line 176
    new-instance v1, Lacto;

    .line 177
    .line 178
    invoke-direct {v1, v0}, Lacto;-><init>(Lacxh;)V

    .line 179
    .line 180
    .line 181
    sput-object v1, Lkng;->f:Lacth;

    .line 182
    .line 183
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lacwc;Ljava/util/concurrent/Executor;Lycf;Lycf;Lsgf;)V
    .locals 1

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    const-string v0, "mainContext"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Lojv;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lkng;->g:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lkng;->h:Lqhw;

    .line 14
    .line 15
    iput-object p4, p0, Lkng;->v:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    iput-object p5, p0, Lkng;->w:Lycf;

    .line 18
    .line 19
    iput-object p6, p0, Lkng;->x:Lycf;

    .line 20
    .line 21
    iput-object p7, p0, Lkng;->s:Lsgf;

    .line 22
    .line 23
    new-instance p2, Ladfb;

    .line 24
    .line 25
    const/4 p4, 0x0

    .line 26
    invoke-direct {p2, p4}, Laddu;-><init>(Ladds;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {p3, p2}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    invoke-static {p2}, Ladcl;->g(Lacwc;)Ladci;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    iput-object p2, p0, Lkng;->i:Ladci;

    .line 38
    .line 39
    sget-object p2, Lkna;->a:Lkna;

    .line 40
    .line 41
    iput-object p2, p0, Lkng;->t:Lktq;

    .line 42
    .line 43
    sget-object p2, Lsei;->a:Lsei;

    .line 44
    .line 45
    iput-object p2, p0, Lkng;->n:Lsei;

    .line 46
    .line 47
    new-instance p2, Lkmh;

    .line 48
    .line 49
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object p3

    .line 53
    invoke-static {p3}, La;->A(Landroid/content/Context;)Landroid/app/Application;

    .line 54
    .line 55
    .line 56
    move-result-object p3

    .line 57
    const-class p4, Lsgi;

    .line 58
    .line 59
    invoke-static {p3, p4}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p3

    .line 63
    check-cast p3, Lsgi;

    .line 64
    .line 65
    invoke-interface {p3}, Lsgi;->bh()Lsgf;

    .line 66
    .line 67
    .line 68
    move-result-object p3

    .line 69
    invoke-direct {p2, p1, p5, p3}, Lkmh;-><init>(Landroid/content/Context;Ljava/util/concurrent/ExecutorService;Lsgf;)V

    .line 70
    .line 71
    .line 72
    iput-object p2, p0, Lkng;->o:Lkmh;

    .line 73
    .line 74
    new-instance p1, Lhhm;

    .line 75
    .line 76
    const/4 p2, 0x4

    .line 77
    invoke-direct {p1, p0, p2}, Lhhm;-><init>(Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    iput-object p1, p0, Lkng;->E:Lojl;

    .line 81
    .line 82
    new-instance p1, Lknf;

    .line 83
    .line 84
    invoke-direct {p1, p0}, Lknf;-><init>(Lkng;)V

    .line 85
    .line 86
    .line 87
    iput-object p1, p0, Lkng;->F:Lsej;

    .line 88
    .line 89
    new-instance p1, Lknc;

    .line 90
    .line 91
    invoke-direct {p1, p0}, Lknc;-><init>(Lkng;)V

    .line 92
    .line 93
    .line 94
    iput-object p1, p0, Lkng;->G:Lknc;

    .line 95
    .line 96
    new-instance p1, Lknb;

    .line 97
    .line 98
    invoke-direct {p1, p0}, Lknb;-><init>(Lkng;)V

    .line 99
    .line 100
    .line 101
    iput-object p1, p0, Lkng;->H:Lknb;

    .line 102
    .line 103
    new-instance p1, Lhuh;

    .line 104
    .line 105
    const/4 p2, 0x2

    .line 106
    invoke-direct {p1, p0, p2}, Lhuh;-><init>(Ljava/lang/Object;I)V

    .line 107
    .line 108
    .line 109
    iput-object p1, p0, Lkng;->I:Lpvw;

    .line 110
    .line 111
    new-instance p1, Lsev;

    .line 112
    .line 113
    new-instance p3, Lkmx;

    .line 114
    .line 115
    const/4 p4, 0x0

    .line 116
    invoke-direct {p3, p0, p4}, Lkmx;-><init>(Ljava/lang/Object;I)V

    .line 117
    .line 118
    .line 119
    invoke-direct {p1, p3}, Lsev;-><init>(Lacxw;)V

    .line 120
    .line 121
    .line 122
    iput-object p1, p0, Lkng;->J:Lsev;

    .line 123
    .line 124
    new-instance p1, Liyy;

    .line 125
    .line 126
    invoke-direct {p1, p0, p2}, Liyy;-><init>(Ljava/lang/Object;I)V

    .line 127
    .line 128
    .line 129
    iput-object p1, p0, Lkng;->K:Liyy;

    .line 130
    .line 131
    return-void
.end method

.method private final x()V
    .locals 7

    .line 1
    invoke-static {}, Lmtq;->y()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lqgi;->a:Lqgi;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object v0, Lqgi;->d:Lqgi;

    .line 11
    .line 12
    :goto_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {v1}, Loki;->A()Lpvz;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-interface {v1, v0}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/4 v1, 0x0

    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    if-nez v0, :cond_3

    .line 32
    .line 33
    :cond_1
    iget-object v0, p0, Lojv;->O:Lpho;

    .line 34
    .line 35
    if-eqz v0, :cond_2

    .line 36
    .line 37
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    goto :goto_1

    .line 42
    :cond_2
    move-object v0, v1

    .line 43
    :cond_3
    :goto_1
    if-eqz v0, :cond_7

    .line 44
    .line 45
    iget-object v2, p0, Lkng;->y:Landroid/content/Context;

    .line 46
    .line 47
    invoke-static {v2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-nez v2, :cond_4

    .line 52
    .line 53
    iput-object v0, p0, Lkng;->y:Landroid/content/Context;

    .line 54
    .line 55
    iput-object v1, p0, Lkng;->k:Landroid/view/View;

    .line 56
    .line 57
    iput-object v1, p0, Lkng;->l:Landroid/view/View;

    .line 58
    .line 59
    iput-object v1, p0, Lkng;->m:Landroid/view/View;

    .line 60
    .line 61
    :cond_4
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    new-instance v2, Landroid/widget/FrameLayout;

    .line 66
    .line 67
    invoke-direct {v2, v0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 68
    .line 69
    .line 70
    iget-object v0, p0, Lkng;->k:Landroid/view/View;

    .line 71
    .line 72
    const v3, 0x7f0b0184

    .line 73
    .line 74
    .line 75
    const/4 v4, 0x1

    .line 76
    const/4 v5, 0x0

    .line 77
    if-nez v0, :cond_5

    .line 78
    .line 79
    const v0, 0x7f0e0806

    .line 80
    .line 81
    .line 82
    invoke-virtual {v1, v0, v2, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    new-instance v6, Lkmu;

    .line 87
    .line 88
    invoke-direct {v6, p0, v4}, Lkmu;-><init>(Lkng;I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v0, v6}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 92
    .line 93
    .line 94
    iput-object v0, p0, Lkng;->k:Landroid/view/View;

    .line 95
    .line 96
    new-instance v0, Lowj;

    .line 97
    .line 98
    iget-object v6, p0, Lkng;->k:Landroid/view/View;

    .line 99
    .line 100
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v6, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    check-cast v6, Landroid/widget/ImageView;

    .line 108
    .line 109
    invoke-direct {v0, v6, v4}, Lowj;-><init>(Landroid/widget/ImageView;Z)V

    .line 110
    .line 111
    .line 112
    iput-object v0, p0, Lkng;->z:Lowj;

    .line 113
    .line 114
    :cond_5
    iget-object v0, p0, Lkng;->l:Landroid/view/View;

    .line 115
    .line 116
    if-nez v0, :cond_6

    .line 117
    .line 118
    const v0, 0x7f0e0681

    .line 119
    .line 120
    .line 121
    invoke-virtual {v1, v0, v2, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    new-instance v6, Lkmu;

    .line 126
    .line 127
    invoke-direct {v6, p0, v5}, Lkmu;-><init>(Lkng;I)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {v0, v6}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 131
    .line 132
    .line 133
    iput-object v0, p0, Lkng;->l:Landroid/view/View;

    .line 134
    .line 135
    :cond_6
    iget-object v0, p0, Lkng;->m:Landroid/view/View;

    .line 136
    .line 137
    if-nez v0, :cond_7

    .line 138
    .line 139
    iget-object v0, p0, Lkng;->t:Lktq;

    .line 140
    .line 141
    instance-of v6, v0, Lkmy;

    .line 142
    .line 143
    if-eqz v6, :cond_7

    .line 144
    .line 145
    check-cast v0, Lkmy;

    .line 146
    .line 147
    iget-object v0, v0, Lkmy;->f:Lojj;

    .line 148
    .line 149
    if-eqz v0, :cond_7

    .line 150
    .line 151
    const v0, 0x7f0e0805

    .line 152
    .line 153
    .line 154
    invoke-virtual {v1, v0, v2, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    new-instance v1, Lkmu;

    .line 159
    .line 160
    const/4 v2, 0x2

    .line 161
    invoke-direct {v1, p0, v2}, Lkmu;-><init>(Lkng;I)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 165
    .line 166
    .line 167
    iput-object v0, p0, Lkng;->m:Landroid/view/View;

    .line 168
    .line 169
    new-instance v0, Lowj;

    .line 170
    .line 171
    iget-object v1, p0, Lkng;->m:Landroid/view/View;

    .line 172
    .line 173
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {v1, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 177
    .line 178
    .line 179
    move-result-object v1

    .line 180
    check-cast v1, Landroid/widget/ImageView;

    .line 181
    .line 182
    invoke-direct {v0, v1, v4}, Lowj;-><init>(Landroid/widget/ImageView;Z)V

    .line 183
    .line 184
    .line 185
    iput-object v0, p0, Lkng;->A:Lowj;

    .line 186
    .line 187
    :cond_7
    return-void
.end method

.method private final y()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lkng;->t:Lktq;

    .line 2
    .line 3
    sget-object v0, Lmsb;->n:Lomh;

    .line 4
    .line 5
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    instance-of v0, p0, Lkmy;

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    check-cast p0, Lkmy;

    .line 22
    .line 23
    iget-object p0, p0, Lkmy;->c:Lxwj;

    .line 24
    .line 25
    sget-object v0, Lxwj;->j:Lxwj;

    .line 26
    .line 27
    if-ne p0, v0, :cond_0

    .line 28
    .line 29
    const/4 p0, 0x1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 p0, 0x0

    .line 32
    :goto_0
    return p0
.end method

.method private final z(Ljava/lang/String;)Z
    .locals 1

    .line 1
    invoke-direct {p0}, Lkng;->y()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lkng;->s:Lsgf;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lsgf;->a(Ljava/lang/String;)Lsft;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lsft;->b()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-lez p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method


# virtual methods
.method protected final c()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lqgi;->a:Lqgi;

    .line 10
    .line 11
    check-cast v0, Lpwo;

    .line 12
    .line 13
    const v2, 0x7f0b057c

    .line 14
    .line 15
    .line 16
    iget-object v3, p0, Lkng;->I:Lpvw;

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    invoke-virtual {v0, v4, v1, v2, v3}, Lpwo;->D(Lqge;Lqgi;ILpvw;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sget-object v1, Lqgi;->b:Lqgi;

    .line 31
    .line 32
    check-cast v0, Lpwo;

    .line 33
    .line 34
    iget-object v2, p0, Lkng;->H:Lknb;

    .line 35
    .line 36
    invoke-virtual {v0, v4, v1, v2}, Lpwo;->C(Lqge;Lqgi;Lpvx;)V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lkng;->i:Ladci;

    .line 40
    .line 41
    invoke-static {v0, v4}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_0

    .line 49
    .line 50
    invoke-virtual {p0}, Lojv;->hp()V

    .line 51
    .line 52
    .line 53
    :cond_0
    return-void
.end method

.method public final e()V
    .locals 8

    .line 1
    iget-object v0, p0, Lkng;->t:Lktq;

    .line 2
    .line 3
    iget-object v1, p0, Lkng;->j:Lrbk;

    .line 4
    .line 5
    sget-object v2, Lkna;->a:Lkna;

    .line 6
    .line 7
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    if-eqz v1, :cond_3

    .line 14
    .line 15
    :cond_0
    iget-object v2, p0, Lkng;->g:Landroid/content/Context;

    .line 16
    .line 17
    const v3, 0x7f1404c1

    .line 18
    .line 19
    .line 20
    invoke-virtual {v2, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    const v3, 0x7f0b04fd

    .line 25
    .line 26
    .line 27
    invoke-static {v3, v2}, Lmvr;->a(ILjava/lang/String;)V

    .line 28
    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    if-eqz v1, :cond_1

    .line 32
    .line 33
    const/4 v3, 0x0

    .line 34
    iput-object v3, p0, Lkng;->j:Lrbk;

    .line 35
    .line 36
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    sget-object v5, Lrbl;->q:Lrbl;

    .line 41
    .line 42
    new-instance v6, Lrbf;

    .line 43
    .line 44
    const/4 v7, 0x1

    .line 45
    invoke-direct {v6, v5, v7, v3}, Lrbf;-><init>(Lrbl;ZLqgi;)V

    .line 46
    .line 47
    .line 48
    const-string v3, "ClearProactiveSuggestionsNotificationKt.clearProactiveSuggestions->NotificationCenter.notify"

    .line 49
    .line 50
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    :try_start_0
    invoke-virtual {v4, v6}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 54
    .line 55
    .line 56
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 57
    .line 58
    .line 59
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    new-instance v4, Lkmt;

    .line 64
    .line 65
    invoke-direct {v4, v2}, Lkmt;-><init>(Z)V

    .line 66
    .line 67
    .line 68
    const-string v5, "UndoStripNotification$Companion.notifyDismissed->NotificationCenter.notify"

    .line 69
    .line 70
    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    :try_start_1
    invoke-virtual {v3, v4}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 74
    .line 75
    .line 76
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :catchall_0
    move-exception p0

    .line 81
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 82
    .line 83
    .line 84
    throw p0

    .line 85
    :catchall_1
    move-exception p0

    .line 86
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 87
    .line 88
    .line 89
    throw p0

    .line 90
    :cond_1
    :goto_0
    sget-object v3, Lkna;->a:Lkna;

    .line 91
    .line 92
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    if-eqz v0, :cond_2

    .line 97
    .line 98
    if-eqz v1, :cond_3

    .line 99
    .line 100
    :cond_2
    iget-object p0, p0, Lkng;->h:Lqhw;

    .line 101
    .line 102
    sget-object v0, Lsez;->b:Lsez;

    .line 103
    .line 104
    new-array v1, v2, [Ljava/lang/Object;

    .line 105
    .line 106
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    :cond_3
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "editorInfo"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 9
    .line 10
    .line 11
    invoke-static {p2, p3}, Lsff;->a(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-nez p1, :cond_1

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_1

    .line 19
    :cond_1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iget-object p2, p0, Lkng;->E:Lojl;

    .line 24
    .line 25
    const/16 p3, 0x64

    .line 26
    .line 27
    invoke-virtual {p1, p2, p3}, Loki;->Y(Lojl;I)V

    .line 28
    .line 29
    .line 30
    iget-object p1, p0, Lkng;->F:Lsej;

    .line 31
    .line 32
    sget-object p2, Lseh;->g:Lomh;

    .line 33
    .line 34
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    check-cast p2, Ljava/lang/Boolean;

    .line 39
    .line 40
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 41
    .line 42
    .line 43
    move-result p2

    .line 44
    if-eqz p2, :cond_2

    .line 45
    .line 46
    iget-object p2, p0, Lkng;->v:Ljava/util/concurrent/Executor;

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    iget-object p2, p0, Lkng;->x:Lycf;

    .line 50
    .line 51
    :goto_0
    invoke-virtual {p1, p2}, Lsej;->c(Ljava/util/concurrent/Executor;)V

    .line 52
    .line 53
    .line 54
    iget-object p1, p0, Lkng;->G:Lknc;

    .line 55
    .line 56
    iget-object p2, p0, Lkng;->v:Ljava/util/concurrent/Executor;

    .line 57
    .line 58
    invoke-virtual {p1, p2}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 59
    .line 60
    .line 61
    iget-object p1, p0, Lkng;->J:Lsev;

    .line 62
    .line 63
    iget-object p3, p0, Lkng;->w:Lycf;

    .line 64
    .line 65
    invoke-virtual {p1, p3}, Lsev;->c(Ljava/util/concurrent/Executor;)V

    .line 66
    .line 67
    .line 68
    iget-object p0, p0, Lkng;->K:Liyy;

    .line 69
    .line 70
    const-class p1, Lrbf;

    .line 71
    .line 72
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 73
    .line 74
    .line 75
    move-result-object p3

    .line 76
    invoke-virtual {p3, p0, p1, p2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 77
    .line 78
    .line 79
    const/4 p0, 0x1

    .line 80
    :goto_1
    return p0
.end method

.method public final hp()V
    .locals 3

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lkng;->K:Liyy;

    .line 6
    .line 7
    const-class v2, Lrbf;

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lkng;->y:Landroid/content/Context;

    .line 14
    .line 15
    iget-object v1, p0, Lkng;->k:Landroid/view/View;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iput-object v0, p0, Lkng;->k:Landroid/view/View;

    .line 23
    .line 24
    iget-object v1, p0, Lkng;->l:Landroid/view/View;

    .line 25
    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    invoke-virtual {v1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 29
    .line 30
    .line 31
    :cond_1
    iput-object v0, p0, Lkng;->l:Landroid/view/View;

    .line 32
    .line 33
    iget-object v1, p0, Lkng;->m:Landroid/view/View;

    .line 34
    .line 35
    if-eqz v1, :cond_2

    .line 36
    .line 37
    invoke-virtual {v1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 38
    .line 39
    .line 40
    :cond_2
    iput-object v0, p0, Lkng;->m:Landroid/view/View;

    .line 41
    .line 42
    iput-object v0, p0, Lkng;->z:Lowj;

    .line 43
    .line 44
    iput-object v0, p0, Lkng;->A:Lowj;

    .line 45
    .line 46
    iput-object v0, p0, Lkng;->B:Ljava/lang/Boolean;

    .line 47
    .line 48
    iput-object v0, p0, Lkng;->C:Ljava/lang/Boolean;

    .line 49
    .line 50
    iput-object v0, p0, Lkng;->D:Ljava/lang/Boolean;

    .line 51
    .line 52
    iget-object v1, p0, Lkng;->q:Ladds;

    .line 53
    .line 54
    if-eqz v1, :cond_3

    .line 55
    .line 56
    invoke-interface {v1, v0}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 57
    .line 58
    .line 59
    :cond_3
    iput-object v0, p0, Lkng;->q:Ladds;

    .line 60
    .line 61
    iget-object v1, p0, Lkng;->p:Ladds;

    .line 62
    .line 63
    if-eqz v1, :cond_4

    .line 64
    .line 65
    invoke-interface {v1, v0}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 66
    .line 67
    .line 68
    :cond_4
    iput-object v0, p0, Lkng;->p:Ladds;

    .line 69
    .line 70
    iget-object v0, p0, Lkng;->J:Lsev;

    .line 71
    .line 72
    invoke-virtual {v0}, Lsev;->d()V

    .line 73
    .line 74
    .line 75
    iget-object v0, p0, Lkng;->G:Lknc;

    .line 76
    .line 77
    invoke-virtual {v0}, Lpgl;->j()V

    .line 78
    .line 79
    .line 80
    iget-object v0, p0, Lkng;->F:Lsej;

    .line 81
    .line 82
    invoke-virtual {v0}, Lsej;->d()V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    iget-object v1, p0, Lkng;->E:Lojl;

    .line 90
    .line 91
    invoke-virtual {v0, v1}, Loki;->ak(Lojl;)V

    .line 92
    .line 93
    .line 94
    sget-object v0, Lsei;->a:Lsei;

    .line 95
    .line 96
    iput-object v0, p0, Lkng;->n:Lsei;

    .line 97
    .line 98
    invoke-virtual {p0}, Lkng;->e()V

    .line 99
    .line 100
    .line 101
    sget-object v0, Lkna;->a:Lkna;

    .line 102
    .line 103
    iput-object v0, p0, Lkng;->t:Lktq;

    .line 104
    .line 105
    invoke-super {p0}, Lojv;->hp()V

    .line 106
    .line 107
    .line 108
    return-void
.end method

.method protected final if()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lqgi;->b:Lqgi;

    .line 10
    .line 11
    iget-object v2, p0, Lkng;->H:Lknb;

    .line 12
    .line 13
    invoke-interface {v0, v1, v2}, Lpvz;->h(Lqgi;Lpvx;)Z

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sget-object v1, Lqgi;->a:Lqgi;

    .line 25
    .line 26
    check-cast v0, Lpwo;

    .line 27
    .line 28
    const v2, 0x7f0b057c

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lkng;->I:Lpvw;

    .line 32
    .line 33
    const/4 v3, 0x0

    .line 34
    invoke-virtual {v0, v3, v1, v2, p0}, Lpwo;->B(Lqge;Lqgi;ILpvw;)V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    const-string v0, "editorInfo"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    const-string v0, "getDelegate(...)"

    .line 13
    .line 14
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p1, p2}, Lsff;->a(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    invoke-static {p0, p1}, Lsff;->b(Loki;Z)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lkng;->t:Lktq;

    .line 4
    .line 5
    sget-object v2, Lkna;->a:Lkna;

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_24

    .line 12
    .line 13
    iget-object v1, v0, Lkng;->t:Lktq;

    .line 14
    .line 15
    instance-of v2, v1, Lkmy;

    .line 16
    .line 17
    const v3, 0x7f14050a

    .line 18
    .line 19
    .line 20
    const v4, 0x7f140500

    .line 21
    .line 22
    .line 23
    const/4 v5, 0x1

    .line 24
    const/4 v6, 0x0

    .line 25
    const/4 v7, 0x0

    .line 26
    if-eqz v2, :cond_4

    .line 27
    .line 28
    move-object v8, v1

    .line 29
    check-cast v8, Lkmy;

    .line 30
    .line 31
    iget-boolean v9, v8, Lkmy;->d:Z

    .line 32
    .line 33
    if-eqz v9, :cond_4

    .line 34
    .line 35
    iget-object v2, v0, Lkng;->g:Landroid/content/Context;

    .line 36
    .line 37
    const v9, 0x7f1404c1

    .line 38
    .line 39
    .line 40
    invoke-virtual {v2, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    const-string v9, "getString(...)"

    .line 45
    .line 46
    invoke-static {v2, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v0}, Lkng;->v()Z

    .line 50
    .line 51
    .line 52
    move-result v9

    .line 53
    const-string v10, "layout"

    .line 54
    .line 55
    const v11, 0x7f0b04fd

    .line 56
    .line 57
    .line 58
    if-eqz v9, :cond_2

    .line 59
    .line 60
    iget-object v4, v0, Lkng;->s:Lsgf;

    .line 61
    .line 62
    const-string v8, "undo_auto_correction_show"

    .line 63
    .line 64
    invoke-virtual {v4, v8}, Lsgf;->a(Ljava/lang/String;)Lsft;

    .line 65
    .line 66
    .line 67
    move-result-object v8

    .line 68
    const-string v9, "undo_auto_correction_click"

    .line 69
    .line 70
    invoke-virtual {v4, v9}, Lsgf;->a(Ljava/lang/String;)Lsft;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    if-eqz v8, :cond_0

    .line 75
    .line 76
    invoke-virtual {v8}, Lsft;->b()I

    .line 77
    .line 78
    .line 79
    move-result v8

    .line 80
    const/4 v9, 0x3

    .line 81
    if-ge v8, v9, :cond_1

    .line 82
    .line 83
    :cond_0
    if-nez v4, :cond_1

    .line 84
    .line 85
    move v5, v7

    .line 86
    :cond_1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    const v8, 0x7f0e0807

    .line 91
    .line 92
    .line 93
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 94
    .line 95
    .line 96
    move-result-object v8

    .line 97
    invoke-virtual {v4, v10, v8}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v4, v3}, Lmuy;->h(I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v4, v2}, Lmuy;->l(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    new-instance v2, Lbwq;

    .line 107
    .line 108
    const/16 v3, 0xe

    .line 109
    .line 110
    invoke-direct {v2, v0, v1, v3, v6}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v4, v2}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 114
    .line 115
    .line 116
    new-instance v1, Lkmw;

    .line 117
    .line 118
    invoke-direct {v1, v0, v5}, Lkmw;-><init>(Lkng;Z)V

    .line 119
    .line 120
    .line 121
    iput-object v1, v4, Lmuy;->i:Lmvc;

    .line 122
    .line 123
    invoke-virtual {v4}, Lmuy;->a()Lmvd;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    filled-new-array {v11}, [I

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    invoke-static {v1, v7, v2}, Lmvp;->c(Lmvd;Z[I)V

    .line 132
    .line 133
    .line 134
    goto/16 :goto_12

    .line 135
    .line 136
    :cond_2
    invoke-virtual {v0}, Lkng;->u()Z

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    if-eqz v1, :cond_3

    .line 141
    .line 142
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    const v3, 0x7f0e0682

    .line 147
    .line 148
    .line 149
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 150
    .line 151
    .line 152
    move-result-object v3

    .line 153
    invoke-virtual {v1, v10, v3}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v1, v4}, Lmuy;->h(I)V

    .line 157
    .line 158
    .line 159
    invoke-virtual {v1, v2}, Lmuy;->l(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    iget v2, v8, Lkmy;->b:I

    .line 163
    .line 164
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 165
    .line 166
    .line 167
    move-result-object v2

    .line 168
    const/16 v3, -0x273d

    .line 169
    .line 170
    invoke-virtual {v1, v3, v2}, Lmuy;->p(ILjava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    invoke-virtual {v1}, Lmuy;->a()Lmvd;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    filled-new-array {v11}, [I

    .line 178
    .line 179
    .line 180
    move-result-object v2

    .line 181
    invoke-static {v1, v7, v2}, Lmvp;->c(Lmvd;Z[I)V

    .line 182
    .line 183
    .line 184
    goto/16 :goto_12

    .line 185
    .line 186
    :cond_3
    invoke-static {v11, v2}, Lmvr;->a(ILjava/lang/String;)V

    .line 187
    .line 188
    .line 189
    goto/16 :goto_12

    .line 190
    .line 191
    :cond_4
    iget-object v8, v0, Lkng;->j:Lrbk;

    .line 192
    .line 193
    if-eqz v8, :cond_24

    .line 194
    .line 195
    invoke-direct {v0}, Lkng;->x()V

    .line 196
    .line 197
    .line 198
    iget-object v8, v0, Lkng;->k:Landroid/view/View;

    .line 199
    .line 200
    if-eqz v8, :cond_24

    .line 201
    .line 202
    iget-object v9, v0, Lkng;->l:Landroid/view/View;

    .line 203
    .line 204
    if-eqz v9, :cond_24

    .line 205
    .line 206
    invoke-virtual {v0}, Lkng;->v()Z

    .line 207
    .line 208
    .line 209
    move-result v10

    .line 210
    invoke-virtual {v0}, Lkng;->u()Z

    .line 211
    .line 212
    .line 213
    move-result v11

    .line 214
    instance-of v12, v1, Lkmz;

    .line 215
    .line 216
    if-nez v12, :cond_5

    .line 217
    .line 218
    if-eqz v2, :cond_6

    .line 219
    .line 220
    move v2, v5

    .line 221
    if-eqz v10, :cond_7

    .line 222
    .line 223
    :cond_5
    move v14, v7

    .line 224
    goto :goto_0

    .line 225
    :cond_6
    move v2, v7

    .line 226
    :cond_7
    const/16 v14, 0x8

    .line 227
    .line 228
    :goto_0
    invoke-virtual {v8, v14}, Landroid/view/View;->setVisibility(I)V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v8, v10}, Landroid/view/View;->setEnabled(Z)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v8}, Landroid/view/View;->isEnabled()Z

    .line 235
    .line 236
    .line 237
    move-result v10

    .line 238
    if-eq v5, v10, :cond_8

    .line 239
    .line 240
    const v10, 0x3ec28f5c    # 0.38f

    .line 241
    .line 242
    .line 243
    goto :goto_1

    .line 244
    :cond_8
    const/high16 v10, 0x3f800000    # 1.0f

    .line 245
    .line 246
    :goto_1
    invoke-virtual {v8, v10}, Landroid/view/View;->setAlpha(F)V

    .line 247
    .line 248
    .line 249
    const v10, 0x7f0b0185

    .line 250
    .line 251
    .line 252
    invoke-virtual {v8, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 253
    .line 254
    .line 255
    move-result-object v16

    .line 256
    move-object/from16 v13, v16

    .line 257
    .line 258
    check-cast v13, Landroid/widget/TextView;

    .line 259
    .line 260
    iget-object v14, v0, Lkng;->B:Ljava/lang/Boolean;

    .line 261
    .line 262
    if-eqz v14, :cond_9

    .line 263
    .line 264
    invoke-virtual {v14}, Ljava/lang/Boolean;->booleanValue()Z

    .line 265
    .line 266
    .line 267
    move-result v14

    .line 268
    if-nez v14, :cond_9

    .line 269
    .line 270
    const/16 v14, 0x8

    .line 271
    .line 272
    goto :goto_2

    .line 273
    :cond_9
    move v14, v7

    .line 274
    :goto_2
    invoke-virtual {v13, v14}, Landroid/widget/TextView;->setVisibility(I)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v8}, Landroid/view/View;->isEnabled()Z

    .line 278
    .line 279
    .line 280
    move-result v14

    .line 281
    const v15, 0x7f0804fe

    .line 282
    .line 283
    .line 284
    if-eqz v14, :cond_c

    .line 285
    .line 286
    if-eqz v2, :cond_c

    .line 287
    .line 288
    move-object v14, v1

    .line 289
    check-cast v14, Lkmy;

    .line 290
    .line 291
    iget-object v6, v14, Lkmy;->g:Ljava/lang/Integer;

    .line 292
    .line 293
    if-eqz v6, :cond_c

    .line 294
    .line 295
    invoke-virtual {v8}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 296
    .line 297
    .line 298
    move-result-object v3

    .line 299
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 300
    .line 301
    .line 302
    const v6, 0x7f140036

    .line 303
    .line 304
    .line 305
    invoke-virtual {v3, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    move-result-object v3

    .line 309
    invoke-virtual {v13, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 310
    .line 311
    .line 312
    iget-object v3, v14, Lkmy;->h:Lsed;

    .line 313
    .line 314
    invoke-virtual {v3}, Lsed;->ordinal()I

    .line 315
    .line 316
    .line 317
    move-result v3

    .line 318
    if-eqz v3, :cond_b

    .line 319
    .line 320
    if-ne v3, v5, :cond_a

    .line 321
    .line 322
    const v15, 0x7f0804ef

    .line 323
    .line 324
    .line 325
    goto :goto_3

    .line 326
    :cond_a
    new-instance v0, Lacti;

    .line 327
    .line 328
    invoke-direct {v0}, Lacti;-><init>()V

    .line 329
    .line 330
    .line 331
    throw v0

    .line 332
    :cond_b
    :goto_3
    iget-object v3, v0, Lkng;->z:Lowj;

    .line 333
    .line 334
    if-eqz v3, :cond_d

    .line 335
    .line 336
    invoke-virtual {v3, v15, v5}, Lowj;->s(IZ)V

    .line 337
    .line 338
    .line 339
    goto :goto_4

    .line 340
    :cond_c
    invoke-virtual {v8}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 341
    .line 342
    .line 343
    move-result-object v6

    .line 344
    invoke-virtual {v6, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    move-result-object v3

    .line 348
    invoke-virtual {v13, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 349
    .line 350
    .line 351
    iget-object v3, v0, Lkng;->z:Lowj;

    .line 352
    .line 353
    if-eqz v3, :cond_d

    .line 354
    .line 355
    invoke-virtual {v3, v15, v5}, Lowj;->s(IZ)V

    .line 356
    .line 357
    .line 358
    :cond_d
    :goto_4
    invoke-virtual {v8}, Landroid/view/View;->isEnabled()Z

    .line 359
    .line 360
    .line 361
    move-result v3

    .line 362
    if-eqz v3, :cond_e

    .line 363
    .line 364
    invoke-virtual {v13}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 365
    .line 366
    .line 367
    move-result-object v3

    .line 368
    goto :goto_5

    .line 369
    :cond_e
    invoke-virtual {v8}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 370
    .line 371
    .line 372
    move-result-object v3

    .line 373
    const v6, 0x7f141218

    .line 374
    .line 375
    .line 376
    invoke-virtual {v3, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 377
    .line 378
    .line 379
    move-result-object v3

    .line 380
    :goto_5
    invoke-virtual {v8, v3}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 381
    .line 382
    .line 383
    invoke-direct {v0}, Lkng;->y()Z

    .line 384
    .line 385
    .line 386
    move-result v3

    .line 387
    if-eqz v3, :cond_10

    .line 388
    .line 389
    if-nez v13, :cond_f

    .line 390
    .line 391
    invoke-static {}, Lacyo;->g()V

    .line 392
    .line 393
    .line 394
    :cond_f
    invoke-virtual {v13}, Landroid/view/View;->getVisibility()I

    .line 395
    .line 396
    .line 397
    move-result v3

    .line 398
    if-eqz v3, :cond_10

    .line 399
    .line 400
    invoke-virtual {v8}, Landroid/view/View;->isEnabled()Z

    .line 401
    .line 402
    .line 403
    move-result v3

    .line 404
    if-eqz v3, :cond_10

    .line 405
    .line 406
    invoke-virtual {v13}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 407
    .line 408
    .line 409
    move-result-object v3

    .line 410
    goto :goto_6

    .line 411
    :cond_10
    const/4 v3, 0x0

    .line 412
    :goto_6
    invoke-static {v8, v3}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 413
    .line 414
    .line 415
    if-nez v12, :cond_11

    .line 416
    .line 417
    if-eqz v2, :cond_12

    .line 418
    .line 419
    if-eqz v11, :cond_12

    .line 420
    .line 421
    invoke-virtual {v8}, Landroid/view/View;->getVisibility()I

    .line 422
    .line 423
    .line 424
    move-result v3

    .line 425
    if-eqz v3, :cond_12

    .line 426
    .line 427
    :cond_11
    move v3, v7

    .line 428
    goto :goto_7

    .line 429
    :cond_12
    const/16 v3, 0x8

    .line 430
    .line 431
    :goto_7
    invoke-virtual {v9, v3}, Landroid/view/View;->setVisibility(I)V

    .line 432
    .line 433
    .line 434
    invoke-virtual {v9, v11}, Landroid/view/View;->setEnabled(Z)V

    .line 435
    .line 436
    .line 437
    invoke-virtual {v9}, Landroid/view/View;->isEnabled()Z

    .line 438
    .line 439
    .line 440
    move-result v3

    .line 441
    if-eq v5, v3, :cond_13

    .line 442
    .line 443
    const v14, 0x3ec28f5c    # 0.38f

    .line 444
    .line 445
    .line 446
    goto :goto_8

    .line 447
    :cond_13
    const/high16 v14, 0x3f800000    # 1.0f

    .line 448
    .line 449
    :goto_8
    invoke-virtual {v9, v14}, Landroid/view/View;->setAlpha(F)V

    .line 450
    .line 451
    .line 452
    invoke-virtual {v9, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 453
    .line 454
    .line 455
    move-result-object v3

    .line 456
    check-cast v3, Landroid/widget/TextView;

    .line 457
    .line 458
    iget-object v6, v0, Lkng;->C:Ljava/lang/Boolean;

    .line 459
    .line 460
    if-eqz v6, :cond_14

    .line 461
    .line 462
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 463
    .line 464
    .line 465
    move-result v6

    .line 466
    if-nez v6, :cond_14

    .line 467
    .line 468
    const/16 v6, 0x8

    .line 469
    .line 470
    goto :goto_9

    .line 471
    :cond_14
    move v6, v7

    .line 472
    :goto_9
    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setVisibility(I)V

    .line 473
    .line 474
    .line 475
    invoke-virtual {v9}, Landroid/view/View;->isEnabled()Z

    .line 476
    .line 477
    .line 478
    move-result v6

    .line 479
    if-eqz v6, :cond_15

    .line 480
    .line 481
    invoke-virtual {v9}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 482
    .line 483
    .line 484
    move-result-object v6

    .line 485
    invoke-virtual {v6, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 486
    .line 487
    .line 488
    move-result-object v6

    .line 489
    goto :goto_a

    .line 490
    :cond_15
    invoke-virtual {v9}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 491
    .line 492
    .line 493
    move-result-object v6

    .line 494
    const v8, 0x7f140ae8

    .line 495
    .line 496
    .line 497
    invoke-virtual {v6, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 498
    .line 499
    .line 500
    move-result-object v6

    .line 501
    :goto_a
    invoke-virtual {v9, v6}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 502
    .line 503
    .line 504
    invoke-direct {v0}, Lkng;->y()Z

    .line 505
    .line 506
    .line 507
    move-result v6

    .line 508
    if-eqz v6, :cond_17

    .line 509
    .line 510
    if-nez v3, :cond_16

    .line 511
    .line 512
    invoke-static {}, Lacyo;->g()V

    .line 513
    .line 514
    .line 515
    :cond_16
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 516
    .line 517
    .line 518
    move-result v3

    .line 519
    if-eqz v3, :cond_17

    .line 520
    .line 521
    invoke-virtual {v9}, Landroid/view/View;->isEnabled()Z

    .line 522
    .line 523
    .line 524
    move-result v3

    .line 525
    if-eqz v3, :cond_17

    .line 526
    .line 527
    invoke-virtual {v9}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 528
    .line 529
    .line 530
    move-result-object v3

    .line 531
    invoke-virtual {v3, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 532
    .line 533
    .line 534
    move-result-object v3

    .line 535
    goto :goto_b

    .line 536
    :cond_17
    const/4 v3, 0x0

    .line 537
    :goto_b
    invoke-static {v9, v3}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 538
    .line 539
    .line 540
    iget-object v3, v0, Lkng;->m:Landroid/view/View;

    .line 541
    .line 542
    if-eqz v3, :cond_21

    .line 543
    .line 544
    invoke-virtual {v3, v5}, Landroid/view/View;->setEnabled(Z)V

    .line 545
    .line 546
    .line 547
    if-eqz v2, :cond_18

    .line 548
    .line 549
    move-object v4, v1

    .line 550
    check-cast v4, Lkmy;

    .line 551
    .line 552
    iget-object v4, v4, Lkmy;->f:Lojj;

    .line 553
    .line 554
    if-eqz v4, :cond_18

    .line 555
    .line 556
    move v4, v7

    .line 557
    goto :goto_c

    .line 558
    :cond_18
    const/16 v4, 0x8

    .line 559
    .line 560
    :goto_c
    invoke-virtual {v3, v4}, Landroid/view/View;->setVisibility(I)V

    .line 561
    .line 562
    .line 563
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 564
    .line 565
    .line 566
    move-result v4

    .line 567
    if-nez v4, :cond_20

    .line 568
    .line 569
    if-eqz v2, :cond_20

    .line 570
    .line 571
    invoke-virtual {v3, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 572
    .line 573
    .line 574
    move-result-object v2

    .line 575
    check-cast v2, Landroid/widget/TextView;

    .line 576
    .line 577
    check-cast v1, Lkmy;

    .line 578
    .line 579
    iget-object v4, v1, Lkmy;->e:Ljava/lang/Integer;

    .line 580
    .line 581
    if-eqz v4, :cond_19

    .line 582
    .line 583
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 584
    .line 585
    .line 586
    move-result v6

    .line 587
    invoke-virtual {v3}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 588
    .line 589
    .line 590
    move-result-object v8

    .line 591
    invoke-virtual {v8, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 592
    .line 593
    .line 594
    move-result-object v6

    .line 595
    goto :goto_d

    .line 596
    :cond_19
    const/4 v6, 0x0

    .line 597
    :goto_d
    invoke-virtual {v2, v6}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 598
    .line 599
    .line 600
    iget-object v6, v0, Lkng;->D:Ljava/lang/Boolean;

    .line 601
    .line 602
    if-eqz v6, :cond_1a

    .line 603
    .line 604
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 605
    .line 606
    .line 607
    move-result v6

    .line 608
    if-nez v6, :cond_1a

    .line 609
    .line 610
    const/16 v13, 0x8

    .line 611
    .line 612
    goto :goto_e

    .line 613
    :cond_1a
    move v13, v7

    .line 614
    :goto_e
    invoke-virtual {v2, v13}, Landroid/widget/TextView;->setVisibility(I)V

    .line 615
    .line 616
    .line 617
    iget v1, v1, Lkmy;->j:I

    .line 618
    .line 619
    if-eqz v1, :cond_1b

    .line 620
    .line 621
    add-int/lit8 v1, v1, -0x1

    .line 622
    .line 623
    if-ne v1, v5, :cond_1b

    .line 624
    .line 625
    iget-object v1, v0, Lkng;->A:Lowj;

    .line 626
    .line 627
    if-eqz v1, :cond_1c

    .line 628
    .line 629
    const v6, 0x7f0804ea

    .line 630
    .line 631
    .line 632
    invoke-virtual {v1, v6, v5}, Lowj;->s(IZ)V

    .line 633
    .line 634
    .line 635
    goto :goto_f

    .line 636
    :cond_1b
    iget-object v1, v0, Lkng;->A:Lowj;

    .line 637
    .line 638
    if-eqz v1, :cond_1c

    .line 639
    .line 640
    invoke-virtual {v1, v7, v7}, Lowj;->s(IZ)V

    .line 641
    .line 642
    .line 643
    :cond_1c
    :goto_f
    if-eqz v4, :cond_1d

    .line 644
    .line 645
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 646
    .line 647
    .line 648
    move-result v1

    .line 649
    invoke-virtual {v3}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 650
    .line 651
    .line 652
    move-result-object v5

    .line 653
    invoke-virtual {v5, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 654
    .line 655
    .line 656
    move-result-object v1

    .line 657
    goto :goto_10

    .line 658
    :cond_1d
    const/4 v1, 0x0

    .line 659
    :goto_10
    invoke-virtual {v3, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 660
    .line 661
    .line 662
    invoke-direct {v0}, Lkng;->y()Z

    .line 663
    .line 664
    .line 665
    move-result v1

    .line 666
    if-eqz v1, :cond_1f

    .line 667
    .line 668
    if-nez v2, :cond_1e

    .line 669
    .line 670
    invoke-static {}, Lacyo;->g()V

    .line 671
    .line 672
    .line 673
    :cond_1e
    invoke-virtual {v2}, Landroid/view/View;->getVisibility()I

    .line 674
    .line 675
    .line 676
    move-result v1

    .line 677
    if-eqz v1, :cond_1f

    .line 678
    .line 679
    invoke-virtual {v3}, Landroid/view/View;->isEnabled()Z

    .line 680
    .line 681
    .line 682
    move-result v1

    .line 683
    if-eqz v1, :cond_1f

    .line 684
    .line 685
    if-eqz v4, :cond_1f

    .line 686
    .line 687
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 688
    .line 689
    .line 690
    move-result v1

    .line 691
    invoke-virtual {v3}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 692
    .line 693
    .line 694
    move-result-object v2

    .line 695
    invoke-virtual {v2, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 696
    .line 697
    .line 698
    move-result-object v6

    .line 699
    goto :goto_11

    .line 700
    :cond_1f
    const/4 v6, 0x0

    .line 701
    :goto_11
    invoke-static {v3, v6}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 702
    .line 703
    .line 704
    goto :goto_12

    .line 705
    :cond_20
    const/4 v1, 0x0

    .line 706
    invoke-static {v3, v1}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 707
    .line 708
    .line 709
    :cond_21
    :goto_12
    invoke-direct {v0}, Lkng;->y()Z

    .line 710
    .line 711
    .line 712
    move-result v1

    .line 713
    if-eqz v1, :cond_24

    .line 714
    .line 715
    iget-object v1, v0, Lkng;->k:Landroid/view/View;

    .line 716
    .line 717
    if-eqz v1, :cond_22

    .line 718
    .line 719
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 720
    .line 721
    .line 722
    move-result v1

    .line 723
    if-nez v1, :cond_22

    .line 724
    .line 725
    iget-object v1, v0, Lkng;->s:Lsgf;

    .line 726
    .line 727
    const-string v2, "undo_chip_shown"

    .line 728
    .line 729
    invoke-virtual {v1, v2}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 730
    .line 731
    .line 732
    :cond_22
    iget-object v1, v0, Lkng;->l:Landroid/view/View;

    .line 733
    .line 734
    if-eqz v1, :cond_23

    .line 735
    .line 736
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 737
    .line 738
    .line 739
    move-result v1

    .line 740
    if-nez v1, :cond_23

    .line 741
    .line 742
    iget-object v1, v0, Lkng;->s:Lsgf;

    .line 743
    .line 744
    const-string v2, "redo_chip_shown"

    .line 745
    .line 746
    invoke-virtual {v1, v2}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 747
    .line 748
    .line 749
    :cond_23
    iget-object v1, v0, Lkng;->m:Landroid/view/View;

    .line 750
    .line 751
    if-eqz v1, :cond_24

    .line 752
    .line 753
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 754
    .line 755
    .line 756
    move-result v1

    .line 757
    if-nez v1, :cond_24

    .line 758
    .line 759
    iget-object v0, v0, Lkng;->s:Lsgf;

    .line 760
    .line 761
    const-string v1, "action_chip_shown"

    .line 762
    .line 763
    invoke-virtual {v0, v1}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 764
    .line 765
    .line 766
    :cond_24
    return-void
.end method

.method public final u()Z
    .locals 5

    .line 1
    iget-object v0, p0, Lkng;->t:Lktq;

    .line 2
    .line 3
    sget-object v1, Lkna;->a:Lkna;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_1

    .line 10
    .line 11
    sget-object v1, Lkmz;->a:Lkmz;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    iget-object p0, p0, Lkng;->n:Lsei;

    .line 21
    .line 22
    iget p0, p0, Lsei;->c:I

    .line 23
    .line 24
    if-lez p0, :cond_1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    instance-of v1, v0, Lkmy;

    .line 28
    .line 29
    if-eqz v1, :cond_3

    .line 30
    .line 31
    check-cast v0, Lkmy;

    .line 32
    .line 33
    iget v1, v0, Lkmy;->b:I

    .line 34
    .line 35
    iget-object v3, p0, Lkng;->n:Lsei;

    .line 36
    .line 37
    iget v4, v3, Lsei;->d:I

    .line 38
    .line 39
    if-eq v1, v4, :cond_1

    .line 40
    .line 41
    iget-object v3, v3, Lsei;->e:Ljava/util/Set;

    .line 42
    .line 43
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-interface {v3, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz v1, :cond_1

    .line 52
    .line 53
    iget v0, v0, Lkmy;->a:I

    .line 54
    .line 55
    iget-object p0, p0, Lkng;->n:Lsei;

    .line 56
    .line 57
    iget p0, p0, Lsei;->d:I

    .line 58
    .line 59
    if-eq v0, p0, :cond_2

    .line 60
    .line 61
    :cond_1
    const/4 v2, 0x0

    .line 62
    :cond_2
    :goto_0
    return v2

    .line 63
    :cond_3
    new-instance p0, Lacti;

    .line 64
    .line 65
    invoke-direct {p0}, Lacti;-><init>()V

    .line 66
    .line 67
    .line 68
    throw p0
.end method

.method public final v()Z
    .locals 5

    .line 1
    iget-object v0, p0, Lkng;->t:Lktq;

    .line 2
    .line 3
    sget-object v1, Lkna;->a:Lkna;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_1

    .line 10
    .line 11
    sget-object v1, Lkmz;->a:Lkmz;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    iget-object p0, p0, Lkng;->n:Lsei;

    .line 21
    .line 22
    iget p0, p0, Lsei;->b:I

    .line 23
    .line 24
    if-lez p0, :cond_1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    instance-of v1, v0, Lkmy;

    .line 28
    .line 29
    if-eqz v1, :cond_3

    .line 30
    .line 31
    check-cast v0, Lkmy;

    .line 32
    .line 33
    iget v1, v0, Lkmy;->a:I

    .line 34
    .line 35
    iget-object v3, p0, Lkng;->n:Lsei;

    .line 36
    .line 37
    iget v4, v3, Lsei;->d:I

    .line 38
    .line 39
    if-eq v1, v4, :cond_1

    .line 40
    .line 41
    iget-object v3, v3, Lsei;->e:Ljava/util/Set;

    .line 42
    .line 43
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-interface {v3, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz v1, :cond_1

    .line 52
    .line 53
    iget v0, v0, Lkmy;->b:I

    .line 54
    .line 55
    iget-object p0, p0, Lkng;->n:Lsei;

    .line 56
    .line 57
    iget p0, p0, Lsei;->d:I

    .line 58
    .line 59
    if-eq v0, p0, :cond_2

    .line 60
    .line 61
    :cond_1
    const/4 v2, 0x0

    .line 62
    :cond_2
    :goto_0
    return v2

    .line 63
    :cond_3
    new-instance p0, Lacti;

    .line 64
    .line 65
    invoke-direct {p0}, Lacti;-><init>()V

    .line 66
    .line 67
    .line 68
    throw p0
.end method

.method public final w()Z
    .locals 14

    .line 1
    invoke-virtual {p0}, Lkng;->e()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lkng;->t:Lktq;

    .line 5
    .line 6
    instance-of v1, v0, Lkmy;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    move-object v3, v0

    .line 12
    check-cast v3, Lkmy;

    .line 13
    .line 14
    iget-boolean v3, v3, Lkmy;->d:Z

    .line 15
    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lkng;->t()V

    .line 19
    .line 20
    .line 21
    goto/16 :goto_4

    .line 22
    .line 23
    :cond_0
    invoke-direct {p0}, Lkng;->x()V

    .line 24
    .line 25
    .line 26
    iget-object v3, p0, Lkng;->k:Landroid/view/View;

    .line 27
    .line 28
    const/4 v4, 0x0

    .line 29
    if-eqz v3, :cond_1

    .line 30
    .line 31
    iget-object v5, p0, Lkng;->l:Landroid/view/View;

    .line 32
    .line 33
    if-nez v5, :cond_2

    .line 34
    .line 35
    :cond_1
    move v2, v4

    .line 36
    return v2

    .line 37
    :cond_2
    const-string v6, "undo_chip_shown"

    .line 38
    .line 39
    invoke-direct {p0, v6}, Lkng;->z(Ljava/lang/String;)Z

    .line 40
    .line 41
    .line 42
    move-result v6

    .line 43
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 44
    .line 45
    .line 46
    move-result-object v6

    .line 47
    iput-object v6, p0, Lkng;->B:Ljava/lang/Boolean;

    .line 48
    .line 49
    const-string v6, "redo_chip_shown"

    .line 50
    .line 51
    invoke-direct {p0, v6}, Lkng;->z(Ljava/lang/String;)Z

    .line 52
    .line 53
    .line 54
    move-result v6

    .line 55
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 56
    .line 57
    .line 58
    move-result-object v6

    .line 59
    iput-object v6, p0, Lkng;->C:Ljava/lang/Boolean;

    .line 60
    .line 61
    const-string v6, "action_chip_shown"

    .line 62
    .line 63
    invoke-direct {p0, v6}, Lkng;->z(Ljava/lang/String;)Z

    .line 64
    .line 65
    .line 66
    move-result v6

    .line 67
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    iput-object v6, p0, Lkng;->D:Ljava/lang/Boolean;

    .line 72
    .line 73
    invoke-virtual {v3, v4}, Landroid/view/View;->setVisibility(I)V

    .line 74
    .line 75
    .line 76
    instance-of v6, v0, Lkmz;

    .line 77
    .line 78
    const/16 v7, 0x8

    .line 79
    .line 80
    if-eq v2, v6, :cond_3

    .line 81
    .line 82
    move v6, v7

    .line 83
    goto :goto_0

    .line 84
    :cond_3
    move v6, v4

    .line 85
    :goto_0
    invoke-virtual {v5, v6}, Landroid/view/View;->setVisibility(I)V

    .line 86
    .line 87
    .line 88
    iget-object v6, p0, Lkng;->m:Landroid/view/View;

    .line 89
    .line 90
    if-eqz v6, :cond_6

    .line 91
    .line 92
    invoke-virtual {v6, v2}, Landroid/view/View;->setEnabled(Z)V

    .line 93
    .line 94
    .line 95
    if-eqz v1, :cond_5

    .line 96
    .line 97
    move-object v1, v0

    .line 98
    check-cast v1, Lkmy;

    .line 99
    .line 100
    iget-object v1, v1, Lkmy;->f:Lojj;

    .line 101
    .line 102
    if-eqz v1, :cond_4

    .line 103
    .line 104
    move v1, v2

    .line 105
    move v7, v4

    .line 106
    goto :goto_1

    .line 107
    :cond_4
    move v1, v2

    .line 108
    goto :goto_1

    .line 109
    :cond_5
    move v1, v4

    .line 110
    :goto_1
    invoke-virtual {v6, v7}, Landroid/view/View;->setVisibility(I)V

    .line 111
    .line 112
    .line 113
    :cond_6
    sget-object v8, Lrbl;->q:Lrbl;

    .line 114
    .line 115
    if-eqz v1, :cond_7

    .line 116
    .line 117
    move-object v1, v0

    .line 118
    check-cast v1, Lkmy;

    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_7
    const/4 v1, 0x0

    .line 122
    :goto_2
    if-eqz v1, :cond_8

    .line 123
    .line 124
    iget-boolean v1, v1, Lkmy;->i:Z

    .line 125
    .line 126
    move v12, v1

    .line 127
    goto :goto_3

    .line 128
    :cond_8
    move v12, v2

    .line 129
    :goto_3
    iget-object v1, p0, Lkng;->m:Landroid/view/View;

    .line 130
    .line 131
    const/4 v6, 0x3

    .line 132
    new-array v6, v6, [Landroid/view/View;

    .line 133
    .line 134
    aput-object v3, v6, v4

    .line 135
    .line 136
    aput-object v5, v6, v2

    .line 137
    .line 138
    const/4 v3, 0x2

    .line 139
    aput-object v1, v6, v3

    .line 140
    .line 141
    invoke-static {v6}, Lzws;->an([Ljava/lang/Object;)Ljava/util/List;

    .line 142
    .line 143
    .line 144
    move-result-object v9

    .line 145
    new-instance v6, Lrbk;

    .line 146
    .line 147
    new-instance v10, Lkmv;

    .line 148
    .line 149
    invoke-direct {v10, p0, v4}, Lkmv;-><init>(Ljava/lang/Object;I)V

    .line 150
    .line 151
    .line 152
    new-instance v11, Liza;

    .line 153
    .line 154
    const/4 v1, 0x4

    .line 155
    invoke-direct {v11, v0, v1}, Liza;-><init>(Ljava/lang/Object;I)V

    .line 156
    .line 157
    .line 158
    const-string v7, "undo"

    .line 159
    .line 160
    const/16 v13, 0x1e0

    .line 161
    .line 162
    invoke-direct/range {v6 .. v13}, Lrbk;-><init>(Ljava/lang/String;Lrbl;Ljava/util/List;Lacxh;Lacxh;ZI)V

    .line 163
    .line 164
    .line 165
    iput-object v6, p0, Lkng;->j:Lrbk;

    .line 166
    .line 167
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 168
    .line 169
    .line 170
    move-result-object v1

    .line 171
    iget-object v3, p0, Lkng;->j:Lrbk;

    .line 172
    .line 173
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    sget-object v4, Lpvy;->c:Lpvy;

    .line 177
    .line 178
    invoke-static {v1, v3, v4}, Lrfl;->f(Lqpm;Lrbk;Lpvy;)V

    .line 179
    .line 180
    .line 181
    :goto_4
    instance-of v0, v0, Lkmz;

    .line 182
    .line 183
    if-eqz v0, :cond_9

    .line 184
    .line 185
    iget-object p0, p0, Lkng;->o:Lkmh;

    .line 186
    .line 187
    iget-object p0, p0, Lkmh;->c:Lsgf;

    .line 188
    .line 189
    const-string v0, "undo_access_point_already_used"

    .line 190
    .line 191
    invoke-virtual {p0, v0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 192
    .line 193
    .line 194
    :cond_9
    return v2
.end method
