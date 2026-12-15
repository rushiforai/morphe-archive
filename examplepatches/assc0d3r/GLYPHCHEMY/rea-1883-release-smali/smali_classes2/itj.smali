.class public final Litj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lisn;


# static fields
.field public static final a:Lxhg;

.field private static final n:Lj$/util/concurrent/ConcurrentHashMap;


# instance fields
.field public final b:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final c:Ljava/util/concurrent/atomic/AtomicReference;

.field public final d:Ljava/util/concurrent/atomic/AtomicReference;

.field public final e:Ljava/util/concurrent/atomic/AtomicReference;

.field public final f:Ljava/util/concurrent/atomic/AtomicReference;

.field public final g:Ljava/util/concurrent/atomic/AtomicReference;

.field public final h:Landroid/content/Context;

.field public final i:Ljava/util/concurrent/Executor;

.field public final j:Labso;

.field public final k:Labso;

.field final l:Lpgl;

.field final m:Lpmi;

.field private final o:Labso;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Litj;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 10
    .line 11
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Litj;->n:Lj$/util/concurrent/ConcurrentHashMap;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Labso;Labso;Ljava/util/concurrent/Executor;Labso;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Litj;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 13
    .line 14
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Litj;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 18
    .line 19
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Litj;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 25
    .line 26
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 27
    .line 28
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Litj;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 32
    .line 33
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 34
    .line 35
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 36
    .line 37
    .line 38
    iput-object v0, p0, Litj;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 39
    .line 40
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 41
    .line 42
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Litj;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 50
    .line 51
    new-instance v0, Litg;

    .line 52
    .line 53
    invoke-direct {v0, p0}, Litg;-><init>(Litj;)V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Litj;->l:Lpgl;

    .line 57
    .line 58
    new-instance v0, Lith;

    .line 59
    .line 60
    invoke-direct {v0, p0}, Lith;-><init>(Litj;)V

    .line 61
    .line 62
    .line 63
    iput-object v0, p0, Litj;->m:Lpmi;

    .line 64
    .line 65
    iput-object p1, p0, Litj;->h:Landroid/content/Context;

    .line 66
    .line 67
    iput-object p2, p0, Litj;->j:Labso;

    .line 68
    .line 69
    iput-object p3, p0, Litj;->o:Labso;

    .line 70
    .line 71
    iput-object p4, p0, Litj;->i:Ljava/util/concurrent/Executor;

    .line 72
    .line 73
    iput-object p5, p0, Litj;->k:Labso;

    .line 74
    .line 75
    return-void
.end method

.method public static d(Landroid/content/Context;Ljava/lang/String;)Labmu;
    .locals 7

    .line 1
    invoke-static {p0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lqjq;->a:Lxtr;

    .line 6
    .line 7
    sget-object v1, Labmu;->a:Labmu;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget-object v2, v0, Lxtr;->h:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v1}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v3, Labmu;

    .line 21
    .line 22
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    iget v4, v3, Labmu;->b:I

    .line 26
    .line 27
    const/4 v5, 0x2

    .line 28
    or-int/2addr v4, v5

    .line 29
    iput v4, v3, Labmu;->b:I

    .line 30
    .line 31
    iput-object v2, v3, Labmu;->d:Ljava/lang/String;

    .line 32
    .line 33
    iget v0, v0, Lxtr;->d:I

    .line 34
    .line 35
    invoke-static {v0}, Laakf;->e(I)I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    const/4 v2, 0x1

    .line 40
    if-nez v0, :cond_0

    .line 41
    .line 42
    move v0, v2

    .line 43
    :cond_0
    add-int/lit8 v0, v0, -0x1

    .line 44
    .line 45
    const/16 v3, 0x8

    .line 46
    .line 47
    const/4 v4, 0x4

    .line 48
    if-eq v0, v2, :cond_4

    .line 49
    .line 50
    const/4 v6, 0x3

    .line 51
    if-eq v0, v5, :cond_3

    .line 52
    .line 53
    if-eq v0, v6, :cond_2

    .line 54
    .line 55
    if-eq v0, v4, :cond_1

    .line 56
    .line 57
    const/4 v6, 0x7

    .line 58
    if-eq v0, v6, :cond_3

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    move v5, v4

    .line 62
    goto :goto_0

    .line 63
    :cond_2
    const/4 v5, 0x5

    .line 64
    goto :goto_0

    .line 65
    :cond_3
    move v5, v6

    .line 66
    goto :goto_0

    .line 67
    :cond_4
    move v5, v3

    .line 68
    :goto_0
    invoke-virtual {v1}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object v0, v1, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast v0, Labmu;

    .line 74
    .line 75
    invoke-static {v5}, La;->ao(I)I

    .line 76
    .line 77
    .line 78
    move-result v5

    .line 79
    iput v5, v0, Labmu;->e:I

    .line 80
    .line 81
    iget v5, v0, Labmu;->b:I

    .line 82
    .line 83
    or-int/2addr v5, v4

    .line 84
    iput v5, v0, Labmu;->b:I

    .line 85
    .line 86
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-virtual {v1}, Laawz;->O()V

    .line 91
    .line 92
    .line 93
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 94
    .line 95
    check-cast v4, Labmu;

    .line 96
    .line 97
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    iget v5, v4, Labmu;->b:I

    .line 101
    .line 102
    or-int/2addr v5, v2

    .line 103
    iput v5, v4, Labmu;->b:I

    .line 104
    .line 105
    iput-object v0, v4, Labmu;->c:Ljava/lang/String;

    .line 106
    .line 107
    if-eqz p1, :cond_5

    .line 108
    .line 109
    invoke-static {p0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-virtual {p0, p1}, Lqjq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    invoke-virtual {v1}, Laawz;->O()V

    .line 118
    .line 119
    .line 120
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 121
    .line 122
    check-cast p1, Labmu;

    .line 123
    .line 124
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    iget v0, p1, Labmu;->b:I

    .line 128
    .line 129
    or-int/2addr v0, v3

    .line 130
    iput v0, p1, Labmu;->b:I

    .line 131
    .line 132
    iput-object p0, p1, Labmu;->f:Ljava/lang/String;

    .line 133
    .line 134
    goto :goto_1

    .line 135
    :cond_5
    sget-object p0, Litj;->a:Lxhg;

    .line 136
    .line 137
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    check-cast p0, Lxhd;

    .line 142
    .line 143
    const/16 p1, 0x206

    .line 144
    .line 145
    const-string v0, "NgaDataShareClient.java"

    .line 146
    .line 147
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 148
    .line 149
    const-string v3, "getClientInfo"

    .line 150
    .line 151
    invoke-interface {p0, v2, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    check-cast p0, Lxhd;

    .line 156
    .line 157
    const-string p1, "null TriggerApplicationId provided. [SDG]"

    .line 158
    .line 159
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    :goto_1
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    check-cast p0, Labmu;

    .line 167
    .line 168
    return-object p0
.end method

.method public static final h(Lpfx;Labna;Ljava/lang/String;)Labnb;
    .locals 5

    .line 1
    sget-object v0, Labnb;->a:Labnb;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    invoke-virtual {v0}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v3, Labnb;

    .line 21
    .line 22
    iget v4, v3, Labnb;->b:I

    .line 23
    .line 24
    or-int/lit8 v4, v4, 0x1

    .line 25
    .line 26
    iput v4, v3, Labnb;->b:I

    .line 27
    .line 28
    iput-wide v1, v3, Labnb;->c:J

    .line 29
    .line 30
    invoke-virtual {v0}, Laawz;->O()V

    .line 31
    .line 32
    .line 33
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 34
    .line 35
    check-cast v1, Labnb;

    .line 36
    .line 37
    const-string v2, ""

    .line 38
    .line 39
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    iget v3, v1, Labnb;->b:I

    .line 43
    .line 44
    or-int/lit8 v3, v3, 0x2

    .line 45
    .line 46
    iput v3, v1, Labnb;->b:I

    .line 47
    .line 48
    iput-object v2, v1, Labnb;->d:Ljava/lang/String;

    .line 49
    .line 50
    invoke-virtual {v0}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast v1, Labnb;

    .line 56
    .line 57
    iget p1, p1, Labna;->l:I

    .line 58
    .line 59
    iput p1, v1, Labnb;->f:I

    .line 60
    .line 61
    iget p1, v1, Labnb;->b:I

    .line 62
    .line 63
    or-int/lit16 p1, p1, 0x2000

    .line 64
    .line 65
    iput p1, v1, Labnb;->b:I

    .line 66
    .line 67
    invoke-virtual {v0}, Laawz;->O()V

    .line 68
    .line 69
    .line 70
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 71
    .line 72
    check-cast p1, Labnb;

    .line 73
    .line 74
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    iget v1, p1, Labnb;->b:I

    .line 78
    .line 79
    const/high16 v2, 0x10000

    .line 80
    .line 81
    or-int/2addr v1, v2

    .line 82
    iput v1, p1, Labnb;->b:I

    .line 83
    .line 84
    iput-object p2, p1, Labnb;->g:Ljava/lang/String;

    .line 85
    .line 86
    if-eqz p0, :cond_0

    .line 87
    .line 88
    invoke-virtual {p0}, Lpfx;->c()I

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    invoke-virtual {v0}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object p2, v0, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast p2, Labnb;

    .line 98
    .line 99
    iget v1, p2, Labnb;->b:I

    .line 100
    .line 101
    or-int/lit8 v1, v1, 0x40

    .line 102
    .line 103
    iput v1, p2, Labnb;->b:I

    .line 104
    .line 105
    iput p1, p2, Labnb;->e:I

    .line 106
    .line 107
    invoke-virtual {p0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-virtual {v0}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast p1, Labnb;

    .line 121
    .line 122
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    iget p2, p1, Labnb;->b:I

    .line 126
    .line 127
    or-int/lit8 p2, p2, 0x2

    .line 128
    .line 129
    iput p2, p1, Labnb;->b:I

    .line 130
    .line 131
    iput-object p0, p1, Labnb;->d:Ljava/lang/String;

    .line 132
    .line 133
    goto :goto_0

    .line 134
    :cond_0
    sget-object p0, Litj;->a:Lxhg;

    .line 135
    .line 136
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    check-cast p0, Lxhd;

    .line 141
    .line 142
    const/16 p1, 0x1d3

    .line 143
    .line 144
    const-string p2, "NgaDataShareClient.java"

    .line 145
    .line 146
    const-string v1, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 147
    .line 148
    const-string v2, "getInputContextSnapshot"

    .line 149
    .line 150
    invoke-interface {p0, v1, v2, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    check-cast p0, Lxhd;

    .line 155
    .line 156
    const-string p1, "InputContext is null! [SDG]"

    .line 157
    .line 158
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    :goto_0
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    check-cast p0, Labnb;

    .line 166
    .line 167
    return-object p0
.end method


# virtual methods
.method public final declared-synchronized a(Ljava/lang/String;Ljava/lang/String;Lkyd;)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lipj;->i:Lomh;

    .line 3
    .line 4
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Ljava/lang/Boolean;

    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    const-string v1, "NgaDataShareClient.java"

    .line 15
    .line 16
    if-eqz v0, :cond_3

    .line 17
    .line 18
    invoke-static {p3}, Lvki;->bf(Lkyd;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    sget-object v2, Litj;->a:Lxhg;

    .line 23
    .line 24
    if-nez v0, :cond_0

    .line 25
    .line 26
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Lxhd;

    .line 31
    .line 32
    const-string p2, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 33
    .line 34
    const-string v0, "maybeInit"

    .line 35
    .line 36
    const/16 v2, 0xa8

    .line 37
    .line 38
    invoke-interface {p1, p2, v0, v2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Lxhd;

    .line 43
    .line 44
    const-string p2, "DataShare disabled for client type %s. [SDG]"

    .line 45
    .line 46
    invoke-interface {p1, p2, p3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    .line 48
    .line 49
    monitor-exit p0

    .line 50
    return-void

    .line 51
    :cond_0
    :try_start_1
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object p3

    .line 55
    check-cast p3, Lxhd;

    .line 56
    .line 57
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 58
    .line 59
    const-string v2, "maybeInit"

    .line 60
    .line 61
    const/16 v3, 0xac

    .line 62
    .line 63
    invoke-interface {p3, v0, v2, v3, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p3

    .line 67
    check-cast p3, Lxhd;

    .line 68
    .line 69
    const-string v0, "maybeInit(): %s [SDG]"

    .line 70
    .line 71
    invoke-interface {p3, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    iget-object p3, p0, Litj;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 75
    .line 76
    invoke-virtual {p3, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    iget-object p1, p0, Litj;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 80
    .line 81
    const/4 p3, 0x0

    .line 82
    const/4 v0, 0x1

    .line 83
    invoke-virtual {p1, p3, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 84
    .line 85
    .line 86
    move-result p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 87
    if-nez p1, :cond_1

    .line 88
    .line 89
    monitor-exit p0

    .line 90
    return-void

    .line 91
    :cond_1
    :try_start_2
    iget-object p1, p0, Litj;->j:Labso;

    .line 92
    .line 93
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;

    .line 98
    .line 99
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->b:Lwsj;

    .line 100
    .line 101
    invoke-interface {p1}, Lwsj;->get()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    check-cast p1, Ljava/lang/Boolean;

    .line 106
    .line 107
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 108
    .line 109
    .line 110
    move-result p1

    .line 111
    if-eqz p1, :cond_2

    .line 112
    .line 113
    sget-object p1, Labni;->a:Labni;

    .line 114
    .line 115
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    sget-object p3, Lipj;->j:Lomh;

    .line 120
    .line 121
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object p3

    .line 125
    check-cast p3, Ljava/lang/Boolean;

    .line 126
    .line 127
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 128
    .line 129
    .line 130
    move-result p3

    .line 131
    xor-int/2addr p3, v0

    .line 132
    invoke-virtual {p1}, Laawz;->O()V

    .line 133
    .line 134
    .line 135
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 136
    .line 137
    check-cast v1, Labni;

    .line 138
    .line 139
    iget v2, v1, Labni;->b:I

    .line 140
    .line 141
    or-int/2addr v2, v0

    .line 142
    iput v2, v1, Labni;->b:I

    .line 143
    .line 144
    iput-boolean p3, v1, Labni;->c:Z

    .line 145
    .line 146
    sget-object p3, Lipj;->k:Lomh;

    .line 147
    .line 148
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object p3

    .line 152
    check-cast p3, Ljava/lang/Boolean;

    .line 153
    .line 154
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 155
    .line 156
    .line 157
    move-result p3

    .line 158
    xor-int/2addr p3, v0

    .line 159
    invoke-virtual {p1}, Laawz;->O()V

    .line 160
    .line 161
    .line 162
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 163
    .line 164
    check-cast v1, Labni;

    .line 165
    .line 166
    iget v2, v1, Labni;->b:I

    .line 167
    .line 168
    or-int/lit8 v2, v2, 0x2

    .line 169
    .line 170
    iput v2, v1, Labni;->b:I

    .line 171
    .line 172
    iput-boolean p3, v1, Labni;->d:Z

    .line 173
    .line 174
    sget-object p3, Lipj;->l:Lomh;

    .line 175
    .line 176
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object p3

    .line 180
    check-cast p3, Ljava/lang/Boolean;

    .line 181
    .line 182
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 183
    .line 184
    .line 185
    move-result p3

    .line 186
    xor-int/2addr p3, v0

    .line 187
    invoke-virtual {p1}, Laawz;->O()V

    .line 188
    .line 189
    .line 190
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 191
    .line 192
    check-cast v1, Labni;

    .line 193
    .line 194
    iget v2, v1, Labni;->b:I

    .line 195
    .line 196
    or-int/lit8 v2, v2, 0x4

    .line 197
    .line 198
    iput v2, v1, Labni;->b:I

    .line 199
    .line 200
    iput-boolean p3, v1, Labni;->e:Z

    .line 201
    .line 202
    sget-object p3, Labnh;->a:Labnh;

    .line 203
    .line 204
    invoke-virtual {p3}, Laaxe;->n()Laawz;

    .line 205
    .line 206
    .line 207
    move-result-object p3

    .line 208
    sget-object v1, Lipj;->m:Lomh;

    .line 209
    .line 210
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v1

    .line 214
    check-cast v1, Ljava/lang/Double;

    .line 215
    .line 216
    invoke-virtual {v1}, Ljava/lang/Double;->floatValue()F

    .line 217
    .line 218
    .line 219
    move-result v1

    .line 220
    invoke-virtual {p3}, Laawz;->O()V

    .line 221
    .line 222
    .line 223
    iget-object v2, p3, Laawz;->b:Laaxe;

    .line 224
    .line 225
    check-cast v2, Labnh;

    .line 226
    .line 227
    iget v3, v2, Labnh;->b:I

    .line 228
    .line 229
    or-int/2addr v3, v0

    .line 230
    iput v3, v2, Labnh;->b:I

    .line 231
    .line 232
    iput v1, v2, Labnh;->c:F

    .line 233
    .line 234
    sget-object v0, Lipj;->n:Lomh;

    .line 235
    .line 236
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    check-cast v0, Ljava/lang/Double;

    .line 241
    .line 242
    invoke-virtual {v0}, Ljava/lang/Double;->floatValue()F

    .line 243
    .line 244
    .line 245
    move-result v0

    .line 246
    invoke-virtual {p3}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v1, p3, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v1, Labnh;

    .line 252
    .line 253
    iget v2, v1, Labnh;->b:I

    .line 254
    .line 255
    or-int/lit8 v2, v2, 0x2

    .line 256
    .line 257
    iput v2, v1, Labnh;->b:I

    .line 258
    .line 259
    iput v0, v1, Labnh;->d:F

    .line 260
    .line 261
    sget-object v0, Lipj;->o:Lomh;

    .line 262
    .line 263
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    check-cast v0, Ljava/lang/Double;

    .line 268
    .line 269
    invoke-virtual {v0}, Ljava/lang/Double;->floatValue()F

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    invoke-virtual {p3}, Laawz;->O()V

    .line 274
    .line 275
    .line 276
    iget-object v1, p3, Laawz;->b:Laaxe;

    .line 277
    .line 278
    check-cast v1, Labnh;

    .line 279
    .line 280
    iget v2, v1, Labnh;->b:I

    .line 281
    .line 282
    or-int/lit8 v2, v2, 0x4

    .line 283
    .line 284
    iput v2, v1, Labnh;->b:I

    .line 285
    .line 286
    iput v0, v1, Labnh;->e:F

    .line 287
    .line 288
    sget-object v0, Lipj;->p:Lomh;

    .line 289
    .line 290
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    check-cast v0, Ljava/lang/Double;

    .line 295
    .line 296
    invoke-virtual {v0}, Ljava/lang/Double;->floatValue()F

    .line 297
    .line 298
    .line 299
    move-result v0

    .line 300
    invoke-virtual {p3}, Laawz;->O()V

    .line 301
    .line 302
    .line 303
    iget-object v1, p3, Laawz;->b:Laaxe;

    .line 304
    .line 305
    check-cast v1, Labnh;

    .line 306
    .line 307
    iget v2, v1, Labnh;->b:I

    .line 308
    .line 309
    or-int/lit8 v2, v2, 0x8

    .line 310
    .line 311
    iput v2, v1, Labnh;->b:I

    .line 312
    .line 313
    iput v0, v1, Labnh;->f:F

    .line 314
    .line 315
    invoke-virtual {p3}, Laawz;->J()Laaxe;

    .line 316
    .line 317
    .line 318
    move-result-object p3

    .line 319
    check-cast p3, Labnh;

    .line 320
    .line 321
    invoke-virtual {p1}, Laawz;->O()V

    .line 322
    .line 323
    .line 324
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 325
    .line 326
    check-cast v0, Labni;

    .line 327
    .line 328
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    iput-object p3, v0, Labni;->f:Labnh;

    .line 332
    .line 333
    iget p3, v0, Labni;->b:I

    .line 334
    .line 335
    or-int/lit8 p3, p3, 0x8

    .line 336
    .line 337
    iput p3, v0, Labni;->b:I

    .line 338
    .line 339
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 340
    .line 341
    .line 342
    move-result-object p1

    .line 343
    check-cast p1, Labni;

    .line 344
    .line 345
    invoke-virtual {p1}, Laavp;->j()[B

    .line 346
    .line 347
    .line 348
    move-result-object p1

    .line 349
    invoke-static {p1}, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->nativeSetConfig([B)V

    .line 350
    .line 351
    .line 352
    :cond_2
    iget-object p1, p0, Litj;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 353
    .line 354
    invoke-virtual {p1, p2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 355
    .line 356
    .line 357
    iget-object p1, p0, Litj;->m:Lpmi;

    .line 358
    .line 359
    iget-object p3, p0, Litj;->i:Ljava/util/concurrent/Executor;

    .line 360
    .line 361
    invoke-virtual {p1, p3}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 362
    .line 363
    .line 364
    iget-object p1, p0, Litj;->l:Lpgl;

    .line 365
    .line 366
    invoke-virtual {p1, p3}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 367
    .line 368
    .line 369
    sget-object p1, Labna;->b:Labna;

    .line 370
    .line 371
    invoke-virtual {p0, p1, p2}, Litj;->c(Labna;Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 372
    .line 373
    .line 374
    monitor-exit p0

    .line 375
    goto :goto_0

    .line 376
    :cond_3
    :try_start_3
    sget-object p1, Litj;->a:Lxhg;

    .line 377
    .line 378
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 379
    .line 380
    .line 381
    move-result-object p1

    .line 382
    check-cast p1, Lxhd;

    .line 383
    .line 384
    const-string p2, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 385
    .line 386
    const-string p3, "maybeInit"

    .line 387
    .line 388
    const/16 v0, 0xa3

    .line 389
    .line 390
    invoke-interface {p1, p2, p3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 391
    .line 392
    .line 393
    move-result-object p1

    .line 394
    check-cast p1, Lxhd;

    .line 395
    .line 396
    const-string p2, "DataShare disabled by flag. [SDG]"

    .line 397
    .line 398
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 399
    .line 400
    .line 401
    monitor-exit p0

    .line 402
    :goto_0
    return-void

    .line 403
    :goto_1
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 404
    throw p1

    .line 405
    :catchall_0
    move-exception p1

    .line 406
    goto :goto_1
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Litj;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    sget-object v1, Labna;->c:Labna;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/String;

    .line 10
    .line 11
    invoke-virtual {p0, v1, v0}, Litj;->c(Labna;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final c(Labna;Ljava/lang/String;)V
    .locals 2

    .line 1
    new-instance v0, Lftq;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, p1, p2, v1}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p2, p0, Litj;->i:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-static {v0, p2}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Liti;

    .line 14
    .line 15
    invoke-direct {v1, p0, p1}, Liti;-><init>(Litj;Labna;)V

    .line 16
    .line 17
    .line 18
    invoke-static {v0, v1, p2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final e(Ljava/lang/String;)Ljava/lang/String;
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    iget-object p0, p0, Litj;->o:Labso;

    .line 6
    .line 7
    invoke-static {p1}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lksp;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lksp;->g(Lskw;)V

    .line 18
    .line 19
    .line 20
    sget-object v1, Litj;->n:Lj$/util/concurrent/ConcurrentHashMap;

    .line 21
    .line 22
    invoke-virtual {v1, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    if-nez v2, :cond_1

    .line 27
    .line 28
    invoke-virtual {p0, v0}, Lksp;->i(Lskw;)Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-eqz v2, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0, v0}, Lksp;->c(Lskw;)Ljava/io/File;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    if-eqz p0, :cond_1

    .line 39
    .line 40
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    if-eqz p0, :cond_1

    .line 45
    .line 46
    invoke-virtual {v1, p1, p0}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    :cond_1
    invoke-virtual {v1, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Ljava/lang/String;

    .line 54
    .line 55
    :goto_0
    return-object p0
.end method

.method public final f(Ljava/lang/String;Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    new-instance v0, Ldef;

    .line 2
    .line 3
    const/16 v1, 0x14

    .line 4
    .line 5
    invoke-direct {v0, p2, v1}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Litj;->i:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-static {v0, p0}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    new-instance p2, Lisx;

    .line 19
    .line 20
    const/4 v0, 0x4

    .line 21
    invoke-direct {p2, p1, v0}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    sget-object v0, Lyav;->a:Lyav;

    .line 25
    .line 26
    const-class v1, Lacdj;

    .line 27
    .line 28
    invoke-virtual {p0, v1, p2, v0}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    new-instance p2, Lsox;

    .line 33
    .line 34
    const/4 v0, 0x1

    .line 35
    invoke-direct {p2, p1, v0}, Lsox;-><init>(Ljava/lang/String;I)V

    .line 36
    .line 37
    .line 38
    sget-object p1, Lnqi;->b:Lnqi;

    .line 39
    .line 40
    invoke-static {p0, p2, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public final g(Labna;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Litj;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_3

    .line 9
    .line 10
    sget-object v0, Labna;->j:Labna;

    .line 11
    .line 12
    if-eq p1, v0, :cond_2

    .line 13
    .line 14
    iget-object p0, p0, Litj;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    if-ne p1, v0, :cond_0

    .line 21
    .line 22
    invoke-virtual {p1}, Labna;->name()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    sget-object v0, Labna;->h:Labna;

    .line 27
    .line 28
    const-string v2, "shouldProcessEventType"

    .line 29
    .line 30
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 31
    .line 32
    const-string v4, "NgaDataShareClient.java"

    .line 33
    .line 34
    if-ne p1, v0, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    sget-object p1, Labna;->g:Labna;

    .line 41
    .line 42
    if-eq p0, p1, :cond_2

    .line 43
    .line 44
    sget-object p0, Litj;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lxhd;

    .line 51
    .line 52
    const/16 p1, 0x164

    .line 53
    .line 54
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lxhd;

    .line 59
    .line 60
    const-string p1, "Share request for eventType VOICE_COMMAND_TRIGGERED before VOICE_COMMAND_BEFORE, ignoring request! [SDG]"

    .line 61
    .line 62
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    sget-object v0, Labna;->f:Labna;

    .line 67
    .line 68
    if-ne p1, v0, :cond_2

    .line 69
    .line 70
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    sget-object v0, Labna;->e:Labna;

    .line 75
    .line 76
    if-eq p0, v0, :cond_2

    .line 77
    .line 78
    sget-object p0, Litj;->a:Lxhg;

    .line 79
    .line 80
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    check-cast p0, Lxhd;

    .line 85
    .line 86
    const/16 v0, 0x16d

    .line 87
    .line 88
    invoke-interface {p0, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    check-cast p0, Lxhd;

    .line 93
    .line 94
    invoke-virtual {p1}, Labna;->name()Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    const-string v0, "Share request for eventType %s before VOICE_START, ignoring request! [SDG]"

    .line 99
    .line 100
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_2
    const/4 v1, 0x1

    .line 105
    :cond_3
    :goto_0
    return v1
.end method
