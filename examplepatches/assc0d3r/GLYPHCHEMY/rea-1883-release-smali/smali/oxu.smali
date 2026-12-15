.class public final Loxu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final e:Lxhg;


# instance fields
.field public final a:Lmph;

.field public final b:Ljava/util/Map;

.field public final c:Ljava/util/Map;

.field public final d:Lhka;

.field private f:Ljava/lang/Runnable;

.field private final g:Lpmi;

.field private final h:Lphe;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/hint/TooltipLifecycleManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loxu;->e:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lmph;Lhka;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Loxu;->b:Ljava/util/Map;

    .line 10
    .line 11
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Loxu;->c:Ljava/util/Map;

    .line 17
    .line 18
    new-instance v0, Loxq;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Loxq;-><init>(Loxu;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Loxu;->g:Lpmi;

    .line 24
    .line 25
    new-instance v1, Loxr;

    .line 26
    .line 27
    invoke-direct {v1, p0}, Loxr;-><init>(Loxu;)V

    .line 28
    .line 29
    .line 30
    iput-object v1, p0, Loxu;->h:Lphe;

    .line 31
    .line 32
    iput-object p1, p0, Loxu;->a:Lmph;

    .line 33
    .line 34
    iput-object p2, p0, Loxu;->d:Lhka;

    .line 35
    .line 36
    sget-object p0, Lyav;->a:Lyav;

    .line 37
    .line 38
    invoke-virtual {v0, p0}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    sget-object p0, Lnqi;->b:Lnqi;

    .line 42
    .line 43
    invoke-virtual {v1, p0}, Lphe;->f(Ljava/util/concurrent/Executor;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method private final f(Ljava/lang/String;ZZLoyr;Z)V
    .locals 6

    .line 1
    iget-object v0, p0, Loxu;->c:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Loxt;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-boolean v2, v1, Loxt;->d:Z

    .line 12
    .line 13
    if-nez v2, :cond_1

    .line 14
    .line 15
    new-instance v2, Loxs;

    .line 16
    .line 17
    invoke-direct {v2, v1}, Loxs;-><init>(Loxt;)V

    .line 18
    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-virtual {v2, v1}, Loxs;->d(Z)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v2}, Loxs;->a()Loxt;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-interface {v0, p1, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    :cond_0
    move-object v1, p0

    .line 32
    iget-object p0, v1, Loxu;->d:Lhka;

    .line 33
    .line 34
    new-instance v0, Lfjf;

    .line 35
    .line 36
    const/16 v4, 0xa

    .line 37
    .line 38
    const/4 v5, 0x0

    .line 39
    move-object v2, p1

    .line 40
    move v3, p5

    .line 41
    invoke-direct/range {v0 .. v5}, Lfjf;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI[B)V

    .line 42
    .line 43
    .line 44
    move-object p5, v0

    .line 45
    invoke-virtual/range {p0 .. p5}, Lhka;->d(Ljava/lang/String;ZZLoyr;Ljava/lang/Runnable;)V

    .line 46
    .line 47
    .line 48
    :cond_1
    return-void
.end method

.method private final g(Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object v0, p0, Loxu;->d:Lhka;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-virtual {v0, p1, v1}, Lhka;->f(Ljava/lang/String;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Loxu;->b:Ljava/util/Map;

    .line 8
    .line 9
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lhka;->k(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(J)V
    .locals 2

    .line 1
    iget-object v0, p0, Loxu;->f:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lpai;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, p0, v1}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Loxu;->f:Ljava/lang/Runnable;

    .line 12
    .line 13
    :cond_0
    iget-object p0, p0, Loxu;->f:Ljava/lang/Runnable;

    .line 14
    .line 15
    invoke-static {p0, p1, p2}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final b(Lwqz;Loyr;Z)V
    .locals 6

    .line 1
    new-instance v1, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Loxu;->b:Ljava/util/Map;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Ljava/lang/String;

    .line 27
    .line 28
    iget-object v3, p0, Loxu;->d:Lhka;

    .line 29
    .line 30
    invoke-virtual {v3, v2}, Lhka;->b(Ljava/lang/String;)Loyz;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    if-eqz v3, :cond_0

    .line 35
    .line 36
    invoke-interface {p1, v3}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Ljava/lang/Boolean;

    .line 41
    .line 42
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    if-eqz v3, :cond_0

    .line 47
    .line 48
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    :cond_0
    goto :goto_0

    .line 52
    :cond_1
    iget-object v0, p0, Loxu;->c:Ljava/util/Map;

    .line 53
    .line 54
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-eqz v2, :cond_3

    .line 67
    .line 68
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Ljava/lang/String;

    .line 73
    .line 74
    iget-object v3, p0, Loxu;->d:Lhka;

    .line 75
    .line 76
    invoke-virtual {v3, v2}, Lhka;->b(Ljava/lang/String;)Loyz;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    if-eqz v3, :cond_2

    .line 81
    .line 82
    invoke-interface {p1, v3}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    check-cast v3, Ljava/lang/Boolean;

    .line 87
    .line 88
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    if-eqz v3, :cond_2

    .line 93
    .line 94
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    :cond_2
    goto :goto_1

    .line 98
    :cond_3
    const/4 v2, 0x1

    .line 99
    const/4 v3, 0x0

    .line 100
    move-object v0, p0

    .line 101
    move-object v4, p2

    .line 102
    move v5, p3

    .line 103
    invoke-virtual/range {v0 .. v5}, Loxu;->c(Ljava/util/List;ZZLoyr;Z)V

    .line 104
    .line 105
    .line 106
    return-void
.end method

.method public final c(Ljava/util/List;ZZLoyr;Z)V
    .locals 6

    .line 1
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_4

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    move-object v1, v0

    .line 16
    check-cast v1, Ljava/lang/String;

    .line 17
    .line 18
    iget-object v0, p0, Loxu;->d:Lhka;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lhka;->b(Ljava/lang/String;)Loyz;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const-string v2, "dismissTooltips"

    .line 25
    .line 26
    const-string v3, "com/google/android/libraries/inputmethod/hint/TooltipLifecycleManager"

    .line 27
    .line 28
    const-string v4, "TooltipLifecycleManager.java"

    .line 29
    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    sget-object v0, Loxu;->e:Lxhg;

    .line 33
    .line 34
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lxhd;

    .line 39
    .line 40
    const/16 v5, 0x98

    .line 41
    .line 42
    invoke-interface {v0, v3, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    const-string v2, "Tooltip with id %s not found in tooltipManager."

    .line 49
    .line 50
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_0
    iget-object v5, p0, Loxu;->b:Ljava/util/Map;

    .line 55
    .line 56
    invoke-interface {v5, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v5

    .line 60
    if-eqz v5, :cond_1

    .line 61
    .line 62
    invoke-direct {p0, v1}, Loxu;->g(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_1
    iget-object v5, p0, Loxu;->c:Ljava/util/Map;

    .line 67
    .line 68
    invoke-interface {v5, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    check-cast v5, Loxt;

    .line 73
    .line 74
    if-eqz v5, :cond_3

    .line 75
    .line 76
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 81
    .line 82
    .line 83
    move-result-wide v2

    .line 84
    iget-wide v4, v5, Loxt;->b:J

    .line 85
    .line 86
    sub-long/2addr v2, v4

    .line 87
    iget-object v0, v0, Loyz;->r:Lj$/time/Duration;

    .line 88
    .line 89
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 90
    .line 91
    .line 92
    move-result-wide v4

    .line 93
    cmp-long v0, v2, v4

    .line 94
    .line 95
    if-ltz v0, :cond_2

    .line 96
    .line 97
    move-object v0, p0

    .line 98
    move v2, p2

    .line 99
    move v3, p3

    .line 100
    move-object v4, p4

    .line 101
    move v5, p5

    .line 102
    invoke-direct/range {v0 .. v5}, Loxu;->f(Ljava/lang/String;ZZLoyr;Z)V

    .line 103
    .line 104
    .line 105
    move p0, v2

    .line 106
    move p2, v3

    .line 107
    move-object p3, v4

    .line 108
    goto :goto_2

    .line 109
    :cond_2
    :goto_1
    move-object v0, p0

    .line 110
    move p0, p2

    .line 111
    move p2, p3

    .line 112
    move-object p3, p4

    .line 113
    move v5, p5

    .line 114
    goto :goto_2

    .line 115
    :cond_3
    move-object v0, p0

    .line 116
    move p0, p2

    .line 117
    move p2, p3

    .line 118
    move-object p3, p4

    .line 119
    move v5, p5

    .line 120
    sget-object p4, Loxu;->e:Lxhg;

    .line 121
    .line 122
    invoke-virtual {p4}, Lxgw;->d()Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p4

    .line 126
    check-cast p4, Lxhd;

    .line 127
    .line 128
    const/16 p5, 0xa9

    .line 129
    .line 130
    invoke-interface {p4, v3, v2, p5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object p4

    .line 134
    check-cast p4, Lxhd;

    .line 135
    .line 136
    const-string p5, "Tooltip with id %s is not pending or displaying."

    .line 137
    .line 138
    invoke-interface {p4, p5, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    :goto_2
    move-object p4, p3

    .line 142
    move p5, v5

    .line 143
    move p3, p2

    .line 144
    move p2, p0

    .line 145
    move-object p0, v0

    .line 146
    goto/16 :goto_0

    .line 147
    .line 148
    :cond_4
    return-void
.end method

.method public final close()V
    .locals 9

    .line 1
    iget-object v0, p0, Loxu;->g:Lpmi;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpmi;->g()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Loxu;->h:Lphe;

    .line 7
    .line 8
    invoke-virtual {v0}, Lphe;->h()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Loxu;->f:Ljava/lang/Runnable;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object v0, p0, Loxu;->b:Ljava/util/Map;

    .line 19
    .line 20
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-eqz v2, :cond_1

    .line 33
    .line 34
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    check-cast v2, Ljava/lang/String;

    .line 39
    .line 40
    iget-object v3, p0, Loxu;->d:Lhka;

    .line 41
    .line 42
    const/4 v4, 0x4

    .line 43
    invoke-virtual {v3, v2, v4}, Lhka;->f(Ljava/lang/String;I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v3, v2}, Lhka;->k(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    iget-object v1, p0, Loxu;->c:Ljava/util/Map;

    .line 51
    .line 52
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    if-eqz v3, :cond_2

    .line 65
    .line 66
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    move-object v4, v3

    .line 71
    check-cast v4, Ljava/lang/String;

    .line 72
    .line 73
    iget-object v3, p0, Loxu;->d:Lhka;

    .line 74
    .line 75
    sget-object v7, Loyr;->c:Loyr;

    .line 76
    .line 77
    const/4 v8, 0x0

    .line 78
    const/4 v5, 0x1

    .line 79
    const/4 v6, 0x0

    .line 80
    invoke-virtual/range {v3 .. v8}, Lhka;->d(Ljava/lang/String;ZZLoyr;Ljava/lang/Runnable;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v3, v4}, Lhka;->k(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_2
    invoke-interface {v1}, Ljava/util/Map;->clear()V

    .line 88
    .line 89
    .line 90
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 91
    .line 92
    .line 93
    return-void
.end method

.method public final d(Ljava/lang/String;)V
    .locals 6

    .line 1
    iget-object v0, p0, Loxu;->b:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0, p1}, Loxu;->g(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object v0, p0, Loxu;->c:Ljava/util/Map;

    .line 14
    .line 15
    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    if-eqz v0, :cond_3

    .line 20
    .line 21
    iget-object v0, p0, Loxu;->d:Lhka;

    .line 22
    .line 23
    iget-object v1, v0, Lhka;->e:Ljava/util/Map;

    .line 24
    .line 25
    invoke-interface {v1, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Lhjz;

    .line 30
    .line 31
    if-eqz v1, :cond_2

    .line 32
    .line 33
    iget-object v1, v1, Lhjz;->a:Loyz;

    .line 34
    .line 35
    iget-object v2, v1, Loyz;->b:Loyw;

    .line 36
    .line 37
    sget-object v3, Loyw;->b:Loyw;

    .line 38
    .line 39
    if-ne v2, v3, :cond_1

    .line 40
    .line 41
    iget-object v2, v0, Lhka;->c:Loya;

    .line 42
    .line 43
    iget-object v3, v1, Loyz;->a:Ljava/lang/String;

    .line 44
    .line 45
    const/4 v4, 0x1

    .line 46
    const/4 v5, 0x0

    .line 47
    invoke-virtual {v2, v3, v5, v4, v5}, Loya;->b(Ljava/lang/String;Landroid/animation/Animator;ZLjava/lang/Runnable;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    sget-object v2, Loyr;->c:Loyr;

    .line 51
    .line 52
    invoke-static {v1, v2}, Lhka;->i(Loyz;Loyr;)V

    .line 53
    .line 54
    .line 55
    :cond_2
    invoke-virtual {v0, p1}, Lhka;->k(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0}, Loxu;->e()V

    .line 59
    .line 60
    .line 61
    :cond_3
    :goto_0
    return-void
.end method

.method public final e()V
    .locals 37

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v6, Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v7, Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 11
    .line 12
    .line 13
    iget-object v8, v0, Loxu;->c:Ljava/util/Map;

    .line 14
    .line 15
    invoke-interface {v8}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    const-wide/16 v9, 0x0

    .line 28
    .line 29
    const-string v11, "TooltipLifecycleManager.java"

    .line 30
    .line 31
    const-string v12, "com/google/android/libraries/inputmethod/hint/TooltipLifecycleManager"

    .line 32
    .line 33
    if-eqz v2, :cond_6

    .line 34
    .line 35
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, Ljava/util/Map$Entry;

    .line 40
    .line 41
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    check-cast v3, Ljava/lang/String;

    .line 46
    .line 47
    iget-object v4, v0, Loxu;->d:Lhka;

    .line 48
    .line 49
    invoke-virtual {v4, v3}, Lhka;->b(Ljava/lang/String;)Loyz;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    if-nez v5, :cond_0

    .line 54
    .line 55
    sget-object v2, Loxu;->e:Lxhg;

    .line 56
    .line 57
    sget-object v4, Lood;->a:Lood;

    .line 58
    .line 59
    invoke-virtual {v2, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    const-string v4, "pruneDisplayingTooltips"

    .line 64
    .line 65
    const/16 v5, 0x1b3

    .line 66
    .line 67
    invoke-interface {v2, v12, v4, v5, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    check-cast v2, Lxhd;

    .line 72
    .line 73
    const-string v4, "pruneDisplayingTooltips(): tooltipManager should have %s as displayingTooltips has it."

    .line 74
    .line 75
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    invoke-interface {v6, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    goto :goto_3

    .line 82
    :cond_0
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    check-cast v2, Loxt;

    .line 87
    .line 88
    iget-boolean v11, v2, Loxt;->d:Z

    .line 89
    .line 90
    if-nez v11, :cond_5

    .line 91
    .line 92
    iget-wide v11, v2, Loxt;->c:J

    .line 93
    .line 94
    cmp-long v2, v11, v9

    .line 95
    .line 96
    if-eqz v2, :cond_5

    .line 97
    .line 98
    iget-object v2, v0, Loxu;->a:Lmph;

    .line 99
    .line 100
    invoke-interface {v2}, Lmph;->d()Lj$/time/Duration;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 105
    .line 106
    .line 107
    move-result-wide v9

    .line 108
    cmp-long v2, v11, v9

    .line 109
    .line 110
    if-gtz v2, :cond_5

    .line 111
    .line 112
    iget-boolean v2, v5, Loyz;->G:Z

    .line 113
    .line 114
    if-eqz v2, :cond_4

    .line 115
    .line 116
    iget-object v2, v4, Lhka;->g:Ljava/util/Set;

    .line 117
    .line 118
    invoke-interface {v2, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    move-result v2

    .line 122
    if-nez v2, :cond_2

    .line 123
    .line 124
    iget-object v2, v4, Lhka;->e:Ljava/util/Map;

    .line 125
    .line 126
    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v2

    .line 130
    check-cast v2, Lhjz;

    .line 131
    .line 132
    if-nez v2, :cond_1

    .line 133
    .line 134
    const/4 v13, 0x0

    .line 135
    goto :goto_1

    .line 136
    :cond_1
    iget-object v13, v2, Lhjz;->b:Landroid/view/View;

    .line 137
    .line 138
    :goto_1
    if-eqz v13, :cond_4

    .line 139
    .line 140
    iget-object v2, v4, Lhka;->i:Loki;

    .line 141
    .line 142
    invoke-virtual {v2}, Loki;->E()Lqxf;

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    check-cast v2, Lqyc;

    .line 147
    .line 148
    iget-object v2, v2, Lqyc;->j:Lazq;

    .line 149
    .line 150
    new-instance v4, Lazp;

    .line 151
    .line 152
    invoke-direct {v4, v2}, Lazp;-><init>(Lazq;)V

    .line 153
    .line 154
    .line 155
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 156
    .line 157
    .line 158
    move-result v2

    .line 159
    if-eqz v2, :cond_4

    .line 160
    .line 161
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v2

    .line 165
    check-cast v2, Lqyi;

    .line 166
    .line 167
    iget-object v2, v2, Lqyi;->b:Landroid/view/View;

    .line 168
    .line 169
    invoke-static {v2, v13}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    move-result v2

    .line 173
    if-eqz v2, :cond_3

    .line 174
    .line 175
    :cond_2
    iget-object v2, v5, Loyz;->o:Lj$/time/Duration;

    .line 176
    .line 177
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 178
    .line 179
    .line 180
    move-result-wide v2

    .line 181
    invoke-virtual {v0, v2, v3}, Loxu;->a(J)V

    .line 182
    .line 183
    .line 184
    goto :goto_3

    .line 185
    :cond_3
    goto :goto_2

    .line 186
    :cond_4
    invoke-interface {v7, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    :cond_5
    :goto_3
    goto/16 :goto_0

    .line 190
    .line 191
    :cond_6
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 192
    .line 193
    .line 194
    move-result v14

    .line 195
    const/4 v1, 0x0

    .line 196
    :goto_4
    if-ge v1, v14, :cond_7

    .line 197
    .line 198
    invoke-interface {v7, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    check-cast v2, Ljava/lang/String;

    .line 203
    .line 204
    sget-object v4, Loyr;->b:Loyr;

    .line 205
    .line 206
    const/4 v5, 0x1

    .line 207
    move v3, v1

    .line 208
    move-object v1, v2

    .line 209
    const/4 v2, 0x0

    .line 210
    move/from16 v16, v3

    .line 211
    .line 212
    const/4 v3, 0x1

    .line 213
    invoke-direct/range {v0 .. v5}, Loxu;->f(Ljava/lang/String;ZZLoyr;Z)V

    .line 214
    .line 215
    .line 216
    add-int/lit8 v1, v16, 0x1

    .line 217
    .line 218
    goto :goto_4

    .line 219
    :cond_7
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 220
    .line 221
    .line 222
    move-result v1

    .line 223
    const/4 v2, 0x0

    .line 224
    :goto_5
    if-ge v2, v1, :cond_8

    .line 225
    .line 226
    invoke-interface {v6, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    check-cast v3, Ljava/lang/String;

    .line 231
    .line 232
    invoke-interface {v8, v3}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    iget-object v4, v0, Loxu;->d:Lhka;

    .line 236
    .line 237
    invoke-virtual {v4, v3}, Lhka;->k(Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    add-int/lit8 v2, v2, 0x1

    .line 241
    .line 242
    goto :goto_5

    .line 243
    :cond_8
    new-instance v1, Ljava/util/ArrayList;

    .line 244
    .line 245
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 246
    .line 247
    .line 248
    new-instance v2, Ljava/util/ArrayList;

    .line 249
    .line 250
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 251
    .line 252
    .line 253
    iget-object v3, v0, Loxu;->b:Ljava/util/Map;

    .line 254
    .line 255
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 256
    .line 257
    .line 258
    move-result-object v4

    .line 259
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 260
    .line 261
    .line 262
    move-result-object v4

    .line 263
    :goto_6
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 264
    .line 265
    .line 266
    move-result v5

    .line 267
    if-eqz v5, :cond_3c

    .line 268
    .line 269
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v5

    .line 273
    check-cast v5, Ljava/util/Map$Entry;

    .line 274
    .line 275
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v6

    .line 279
    check-cast v6, Ljava/lang/String;

    .line 280
    .line 281
    iget-object v7, v0, Loxu;->d:Lhka;

    .line 282
    .line 283
    invoke-virtual {v7, v6}, Lhka;->b(Ljava/lang/String;)Loyz;

    .line 284
    .line 285
    .line 286
    move-result-object v14

    .line 287
    if-nez v14, :cond_9

    .line 288
    .line 289
    sget-object v5, Loxu;->e:Lxhg;

    .line 290
    .line 291
    sget-object v7, Lood;->a:Lood;

    .line 292
    .line 293
    invoke-virtual {v5, v7}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 294
    .line 295
    .line 296
    move-result-object v5

    .line 297
    const-string v7, "prunePendingTooltips"

    .line 298
    .line 299
    const/16 v14, 0x1e5

    .line 300
    .line 301
    invoke-interface {v5, v12, v7, v14, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 302
    .line 303
    .line 304
    move-result-object v5

    .line 305
    check-cast v5, Lxhd;

    .line 306
    .line 307
    const-string v7, "prunePendingTooltips(): tooltipManager should have %s as pendingTooltips has it."

    .line 308
    .line 309
    invoke-interface {v5, v7, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 310
    .line 311
    .line 312
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    goto/16 :goto_1f

    .line 316
    .line 317
    :cond_9
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v5

    .line 321
    check-cast v5, Loxt;

    .line 322
    .line 323
    iget-object v9, v0, Loxu;->a:Lmph;

    .line 324
    .line 325
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 326
    .line 327
    .line 328
    move-result-object v10

    .line 329
    move-object/from16 v16, v14

    .line 330
    .line 331
    invoke-virtual {v10}, Lj$/time/Instant;->toEpochMilli()J

    .line 332
    .line 333
    .line 334
    move-result-wide v13

    .line 335
    move-object/from16 v17, v9

    .line 336
    .line 337
    iget-wide v9, v5, Loxt;->a:J

    .line 338
    .line 339
    cmp-long v18, v9, v13

    .line 340
    .line 341
    if-gtz v18, :cond_3b

    .line 342
    .line 343
    move-object/from16 v24, v4

    .line 344
    .line 345
    move-object/from16 v15, v16

    .line 346
    .line 347
    iget-object v4, v15, Loyz;->w:Lj$/time/Duration;

    .line 348
    .line 349
    invoke-virtual {v4}, Lj$/time/Duration;->isZero()Z

    .line 350
    .line 351
    .line 352
    move-result v16

    .line 353
    move-object/from16 v18, v4

    .line 354
    .line 355
    const/4 v4, 0x2

    .line 356
    if-nez v16, :cond_a

    .line 357
    .line 358
    sub-long v9, v13, v9

    .line 359
    .line 360
    invoke-virtual/range {v18 .. v18}, Lj$/time/Duration;->toMillis()J

    .line 361
    .line 362
    .line 363
    move-result-wide v18

    .line 364
    cmp-long v9, v9, v18

    .line 365
    .line 366
    if-lez v9, :cond_a

    .line 367
    .line 368
    invoke-virtual {v7, v6, v4}, Lhka;->f(Ljava/lang/String;I)V

    .line 369
    .line 370
    .line 371
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 372
    .line 373
    .line 374
    goto :goto_9

    .line 375
    :cond_a
    iget-boolean v9, v15, Loyz;->u:Z

    .line 376
    .line 377
    if-eqz v9, :cond_c

    .line 378
    .line 379
    invoke-interface {v8}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 380
    .line 381
    .line 382
    move-result-object v9

    .line 383
    invoke-interface {v9}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 384
    .line 385
    .line 386
    move-result-object v9

    .line 387
    :goto_7
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 388
    .line 389
    .line 390
    move-result v10

    .line 391
    if-eqz v10, :cond_c

    .line 392
    .line 393
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    move-result-object v10

    .line 397
    check-cast v10, Ljava/lang/String;

    .line 398
    .line 399
    invoke-virtual {v7, v10}, Lhka;->b(Ljava/lang/String;)Loyz;

    .line 400
    .line 401
    .line 402
    move-result-object v10

    .line 403
    if-eqz v10, :cond_b

    .line 404
    .line 405
    iget-object v10, v10, Loyz;->b:Loyw;

    .line 406
    .line 407
    sget-object v4, Loyw;->d:Loyw;

    .line 408
    .line 409
    if-eq v10, v4, :cond_b

    .line 410
    .line 411
    sget-object v4, Loyw;->e:Loyw;

    .line 412
    .line 413
    if-ne v10, v4, :cond_d

    .line 414
    .line 415
    :cond_b
    goto :goto_7

    .line 416
    :cond_c
    iget-object v4, v15, Loyz;->b:Loyw;

    .line 417
    .line 418
    sget-object v9, Loyw;->d:Loyw;

    .line 419
    .line 420
    if-eq v4, v9, :cond_10

    .line 421
    .line 422
    sget-object v9, Loyw;->e:Loyw;

    .line 423
    .line 424
    if-eq v4, v9, :cond_10

    .line 425
    .line 426
    invoke-interface {v8}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 427
    .line 428
    .line 429
    move-result-object v4

    .line 430
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 431
    .line 432
    .line 433
    move-result-object v4

    .line 434
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 435
    .line 436
    .line 437
    move-result v9

    .line 438
    if-eqz v9, :cond_10

    .line 439
    .line 440
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v9

    .line 444
    check-cast v9, Ljava/lang/String;

    .line 445
    .line 446
    invoke-virtual {v7, v9}, Lhka;->b(Ljava/lang/String;)Loyz;

    .line 447
    .line 448
    .line 449
    move-result-object v9

    .line 450
    if-eqz v9, :cond_f

    .line 451
    .line 452
    iget-boolean v9, v9, Loyz;->u:Z

    .line 453
    .line 454
    if-eqz v9, :cond_f

    .line 455
    .line 456
    :cond_d
    iget-boolean v4, v15, Loyz;->v:Z

    .line 457
    .line 458
    if-eqz v4, :cond_e

    .line 459
    .line 460
    new-instance v4, Locl;

    .line 461
    .line 462
    const/16 v9, 0xe

    .line 463
    .line 464
    invoke-direct {v4, v0, v9}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 465
    .line 466
    .line 467
    sget-object v9, Loyr;->c:Loyr;

    .line 468
    .line 469
    const/4 v10, 0x0

    .line 470
    invoke-virtual {v0, v4, v9, v10}, Loxu;->b(Lwqz;Loyr;Z)V

    .line 471
    .line 472
    .line 473
    goto :goto_a

    .line 474
    :cond_e
    :goto_9
    move-object v5, v0

    .line 475
    move-object v0, v2

    .line 476
    move-object/from16 v28, v3

    .line 477
    .line 478
    goto/16 :goto_20

    .line 479
    .line 480
    :cond_f
    goto :goto_8

    .line 481
    :cond_10
    :goto_a
    iget-object v4, v15, Loyz;->o:Lj$/time/Duration;

    .line 482
    .line 483
    invoke-virtual {v4}, Lj$/time/Duration;->isZero()Z

    .line 484
    .line 485
    .line 486
    move-result v9

    .line 487
    if-eqz v9, :cond_11

    .line 488
    .line 489
    const-wide/16 v9, 0x0

    .line 490
    .line 491
    goto :goto_b

    .line 492
    :cond_11
    invoke-interface/range {v17 .. v17}, Lmph;->d()Lj$/time/Duration;

    .line 493
    .line 494
    .line 495
    move-result-object v9

    .line 496
    invoke-virtual {v9}, Lj$/time/Duration;->toMillis()J

    .line 497
    .line 498
    .line 499
    move-result-wide v9

    .line 500
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 501
    .line 502
    .line 503
    move-result-wide v15

    .line 504
    add-long/2addr v9, v15

    .line 505
    :goto_b
    iget-object v15, v7, Lhka;->e:Ljava/util/Map;

    .line 506
    .line 507
    invoke-interface {v15, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    move-result-object v16

    .line 511
    move-object/from16 v25, v4

    .line 512
    .line 513
    move-object/from16 v4, v16

    .line 514
    .line 515
    check-cast v4, Lhjz;

    .line 516
    .line 517
    move-object/from16 v26, v11

    .line 518
    .line 519
    if-nez v4, :cond_12

    .line 520
    .line 521
    move-object/from16 v29, v2

    .line 522
    .line 523
    move-object/from16 v28, v3

    .line 524
    .line 525
    move-object v0, v7

    .line 526
    move-object/from16 v30, v8

    .line 527
    .line 528
    move-wide/from16 v31, v9

    .line 529
    .line 530
    move-object/from16 v27, v12

    .line 531
    .line 532
    goto/16 :goto_14

    .line 533
    .line 534
    :cond_12
    iget-object v11, v7, Lhka;->i:Loki;

    .line 535
    .line 536
    move-object/from16 v16, v11

    .line 537
    .line 538
    invoke-virtual/range {v16 .. v16}, Loki;->j()Landroid/content/Context;

    .line 539
    .line 540
    .line 541
    move-result-object v11

    .line 542
    move-object/from16 v27, v12

    .line 543
    .line 544
    iget-object v12, v4, Lhjz;->a:Loyz;

    .line 545
    .line 546
    move-object/from16 v28, v3

    .line 547
    .line 548
    iget-boolean v3, v12, Loyz;->d:Z

    .line 549
    .line 550
    if-eqz v3, :cond_13

    .line 551
    .line 552
    sget-object v3, Lnxq;->a:Lnxr;

    .line 553
    .line 554
    invoke-interface {v3, v11}, Lnxr;->a(Landroid/content/Context;)Landroid/content/Context;

    .line 555
    .line 556
    .line 557
    move-result-object v3

    .line 558
    goto :goto_c

    .line 559
    :cond_13
    move-object v3, v11

    .line 560
    :goto_c
    new-instance v0, Landroid/widget/FrameLayout;

    .line 561
    .line 562
    invoke-direct {v0, v3}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 563
    .line 564
    .line 565
    move-object/from16 v17, v3

    .line 566
    .line 567
    iget v3, v12, Loyz;->c:I

    .line 568
    .line 569
    move-object/from16 v29, v2

    .line 570
    .line 571
    invoke-static/range {v17 .. v17}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 572
    .line 573
    .line 574
    move-result-object v2

    .line 575
    move-object/from16 v30, v8

    .line 576
    .line 577
    const/4 v8, 0x0

    .line 578
    invoke-virtual {v2, v3, v0, v8}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 579
    .line 580
    .line 581
    move-result-object v0

    .line 582
    iget-object v2, v12, Loyz;->e:Loyy;

    .line 583
    .line 584
    if-eqz v2, :cond_14

    .line 585
    .line 586
    invoke-interface {v2, v0}, Loyy;->a(Landroid/view/View;)V

    .line 587
    .line 588
    .line 589
    :cond_14
    iget-object v2, v4, Lhjz;->c:Landroid/view/View;

    .line 590
    .line 591
    iget-object v3, v12, Loyz;->q:Loyx;

    .line 592
    .line 593
    sget-object v4, Loyx;->a:Loyx;

    .line 594
    .line 595
    if-eq v3, v4, :cond_18

    .line 596
    .line 597
    if-nez v2, :cond_18

    .line 598
    .line 599
    iget-object v2, v12, Loyz;->t:Ljava/lang/CharSequence;

    .line 600
    .line 601
    new-instance v4, Landroid/widget/FrameLayout;

    .line 602
    .line 603
    invoke-direct {v4, v11}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 604
    .line 605
    .line 606
    invoke-static {v11}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 607
    .line 608
    .line 609
    move-result-object v8

    .line 610
    const v11, 0x7f0e0603

    .line 611
    .line 612
    .line 613
    move-wide/from16 v31, v9

    .line 614
    .line 615
    const/4 v9, 0x0

    .line 616
    invoke-virtual {v8, v11, v4, v9}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 617
    .line 618
    .line 619
    move-result-object v4

    .line 620
    if-eqz v2, :cond_15

    .line 621
    .line 622
    invoke-virtual {v4, v2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 623
    .line 624
    .line 625
    goto :goto_d

    .line 626
    :cond_15
    const/4 v2, 0x2

    .line 627
    invoke-virtual {v4, v2}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 628
    .line 629
    .line 630
    :goto_d
    sget-object v2, Loyx;->b:Loyx;

    .line 631
    .line 632
    if-ne v3, v2, :cond_16

    .line 633
    .line 634
    new-instance v2, Lgzg;

    .line 635
    .line 636
    const/4 v3, 0x4

    .line 637
    invoke-direct {v2, v6, v3}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 638
    .line 639
    .line 640
    invoke-virtual {v4, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 641
    .line 642
    .line 643
    goto :goto_e

    .line 644
    :cond_16
    sget-object v2, Loyx;->d:Loyx;

    .line 645
    .line 646
    if-ne v3, v2, :cond_17

    .line 647
    .line 648
    new-instance v2, Lfep;

    .line 649
    .line 650
    const/16 v3, 0xc

    .line 651
    .line 652
    invoke-direct {v2, v3}, Lfep;-><init>(I)V

    .line 653
    .line 654
    .line 655
    invoke-virtual {v4, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 656
    .line 657
    .line 658
    goto :goto_e

    .line 659
    :cond_17
    new-instance v2, Leyp;

    .line 660
    .line 661
    const/4 v3, 0x6

    .line 662
    invoke-direct {v2, v6, v3}, Leyp;-><init>(Ljava/lang/Object;I)V

    .line 663
    .line 664
    .line 665
    invoke-virtual {v4, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 666
    .line 667
    .line 668
    :goto_e
    move-object v2, v4

    .line 669
    goto :goto_f

    .line 670
    :cond_18
    move-wide/from16 v31, v9

    .line 671
    .line 672
    :goto_f
    new-instance v3, Lhjz;

    .line 673
    .line 674
    invoke-direct {v3, v12, v0, v2}, Lhjz;-><init>(Loyz;Landroid/view/View;Landroid/view/View;)V

    .line 675
    .line 676
    .line 677
    invoke-interface {v15, v6, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 678
    .line 679
    .line 680
    sget-boolean v3, Lmqs;->a:Z

    .line 681
    .line 682
    const/4 v10, 0x1

    .line 683
    if-eqz v3, :cond_19

    .line 684
    .line 685
    invoke-virtual {v0, v10}, Landroid/view/View;->setAccessibilityLiveRegion(I)V

    .line 686
    .line 687
    .line 688
    :cond_19
    iget-object v4, v12, Loyz;->b:Loyw;

    .line 689
    .line 690
    invoke-virtual {v4}, Loyw;->ordinal()I

    .line 691
    .line 692
    .line 693
    move-result v8

    .line 694
    const-string v9, "TooltipManager.java"

    .line 695
    .line 696
    const-string v11, "com/google/android/apps/inputmethod/libs/hint/TooltipManager"

    .line 697
    .line 698
    if-eqz v8, :cond_2b

    .line 699
    .line 700
    if-eq v8, v10, :cond_20

    .line 701
    .line 702
    const/4 v15, 0x2

    .line 703
    if-eq v8, v15, :cond_1a

    .line 704
    .line 705
    const/4 v15, 0x3

    .line 706
    if-eq v8, v15, :cond_2b

    .line 707
    .line 708
    const/4 v15, 0x4

    .line 709
    if-eq v8, v15, :cond_2b

    .line 710
    .line 711
    new-instance v0, Ljava/lang/RuntimeException;

    .line 712
    .line 713
    const/4 v1, 0x0

    .line 714
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 715
    .line 716
    .line 717
    throw v0

    .line 718
    :cond_1a
    iget v2, v12, Loyz;->k:I

    .line 719
    .line 720
    if-eqz v2, :cond_1b

    .line 721
    .line 722
    iget-object v4, v12, Loyz;->l:Loys;

    .line 723
    .line 724
    invoke-static {v2, v4, v0}, Lhka;->a(ILoys;Landroid/view/View;)Landroid/animation/Animator;

    .line 725
    .line 726
    .line 727
    move-result-object v2

    .line 728
    goto :goto_10

    .line 729
    :cond_1b
    const/4 v2, 0x0

    .line 730
    :goto_10
    invoke-static {v12, v0}, Lhka;->h(Loyz;Landroid/view/View;)V

    .line 731
    .line 732
    .line 733
    iget-object v4, v7, Lhka;->d:Lhkc;

    .line 734
    .line 735
    iget-object v8, v12, Loyz;->a:Ljava/lang/String;

    .line 736
    .line 737
    invoke-virtual {v4}, Lhkc;->a()Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 738
    .line 739
    .line 740
    move-result-object v9

    .line 741
    if-nez v9, :cond_1c

    .line 742
    .line 743
    sget-object v0, Lhkc;->a:Lxhg;

    .line 744
    .line 745
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 746
    .line 747
    .line 748
    move-result-object v0

    .line 749
    check-cast v0, Lxhd;

    .line 750
    .line 751
    const/16 v2, 0x37

    .line 752
    .line 753
    const-string v3, "NoticeController.java"

    .line 754
    .line 755
    const-string v4, "com/google/android/apps/inputmethod/libs/hint/notice/NoticeController"

    .line 756
    .line 757
    const-string v8, "displayNotice"

    .line 758
    .line 759
    invoke-interface {v0, v4, v8, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 760
    .line 761
    .line 762
    move-result-object v0

    .line 763
    check-cast v0, Lxhd;

    .line 764
    .line 765
    const-string v2, "Failed to get noticeHolderView"

    .line 766
    .line 767
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 768
    .line 769
    .line 770
    goto/16 :goto_13

    .line 771
    .line 772
    :cond_1c
    invoke-virtual {v9}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->removeAllViews()V

    .line 773
    .line 774
    .line 775
    iget-object v11, v4, Lhkc;->e:Loki;

    .line 776
    .line 777
    invoke-virtual {v11}, Loki;->A()Lpvz;

    .line 778
    .line 779
    .line 780
    move-result-object v17

    .line 781
    sget-object v18, Lqgi;->a:Lqgi;

    .line 782
    .line 783
    sget-object v21, Lpvy;->a:Lpvy;

    .line 784
    .line 785
    const/16 v22, 0x1

    .line 786
    .line 787
    const/16 v23, 0x0

    .line 788
    .line 789
    const v19, 0x7f0b04fe

    .line 790
    .line 791
    .line 792
    const/16 v20, 0x0

    .line 793
    .line 794
    invoke-interface/range {v17 .. v23}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 795
    .line 796
    .line 797
    move-result v11

    .line 798
    if-eqz v11, :cond_1f

    .line 799
    .line 800
    iput-object v0, v4, Lhkc;->b:Landroid/view/View;

    .line 801
    .line 802
    invoke-virtual {v9, v0}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->addView(Landroid/view/View;)V

    .line 803
    .line 804
    .line 805
    iput-object v2, v4, Lhkc;->c:Landroid/animation/Animator;

    .line 806
    .line 807
    if-eqz v2, :cond_1d

    .line 808
    .line 809
    invoke-virtual {v2}, Landroid/animation/Animator;->start()V

    .line 810
    .line 811
    .line 812
    :cond_1d
    iput-object v8, v4, Lhkc;->d:Ljava/lang/String;

    .line 813
    .line 814
    if-eqz v3, :cond_1e

    .line 815
    .line 816
    invoke-virtual/range {v16 .. v16}, Loki;->dB()Lmrd;

    .line 817
    .line 818
    .line 819
    move-result-object v2

    .line 820
    invoke-virtual/range {v16 .. v16}, Loki;->j()Landroid/content/Context;

    .line 821
    .line 822
    .line 823
    move-result-object v3

    .line 824
    invoke-virtual {v12, v3}, Loyz;->r(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 825
    .line 826
    .line 827
    move-result-object v3

    .line 828
    invoke-interface {v2, v3}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 829
    .line 830
    .line 831
    move-result-object v2

    .line 832
    invoke-virtual {v0, v2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 833
    .line 834
    .line 835
    goto :goto_11

    .line 836
    :cond_1e
    invoke-virtual/range {v16 .. v16}, Loki;->dB()Lmrd;

    .line 837
    .line 838
    .line 839
    move-result-object v0

    .line 840
    invoke-virtual/range {v16 .. v16}, Loki;->j()Landroid/content/Context;

    .line 841
    .line 842
    .line 843
    move-result-object v2

    .line 844
    invoke-virtual {v12, v2}, Loyz;->r(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 845
    .line 846
    .line 847
    move-result-object v2

    .line 848
    invoke-interface {v0, v2}, Lmrd;->i(Ljava/lang/CharSequence;)V

    .line 849
    .line 850
    .line 851
    :goto_11
    invoke-static {v12}, Lhka;->j(Loyz;)V

    .line 852
    .line 853
    .line 854
    move-object v0, v7

    .line 855
    move v2, v10

    .line 856
    move-wide/from16 v35, v13

    .line 857
    .line 858
    goto/16 :goto_1d

    .line 859
    .line 860
    :cond_1f
    const/4 v0, 0x0

    .line 861
    iput-object v0, v4, Lhkc;->b:Landroid/view/View;

    .line 862
    .line 863
    iput-object v0, v4, Lhkc;->c:Landroid/animation/Animator;

    .line 864
    .line 865
    iput-object v0, v4, Lhkc;->d:Ljava/lang/String;

    .line 866
    .line 867
    goto/16 :goto_13

    .line 868
    .line 869
    :cond_20
    invoke-static {}, Lriw;->f()Z

    .line 870
    .line 871
    .line 872
    move-result v2

    .line 873
    const-string v4, "displayBanner"

    .line 874
    .line 875
    if-eqz v2, :cond_21

    .line 876
    .line 877
    iget-boolean v2, v12, Loyz;->z:Z

    .line 878
    .line 879
    if-nez v2, :cond_21

    .line 880
    .line 881
    sget-object v0, Lhka;->a:Lxhg;

    .line 882
    .line 883
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 884
    .line 885
    .line 886
    move-result-object v0

    .line 887
    check-cast v0, Lxhd;

    .line 888
    .line 889
    const/16 v2, 0x2c1

    .line 890
    .line 891
    invoke-interface {v0, v11, v4, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 892
    .line 893
    .line 894
    move-result-object v0

    .line 895
    check-cast v0, Lxhd;

    .line 896
    .line 897
    iget-object v2, v12, Loyz;->a:Ljava/lang/String;

    .line 898
    .line 899
    const-string v3, "Banners will not display on landscape mode: %s"

    .line 900
    .line 901
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 902
    .line 903
    .line 904
    move-object v0, v7

    .line 905
    move-wide/from16 v35, v13

    .line 906
    .line 907
    const/4 v2, 0x3

    .line 908
    goto/16 :goto_1d

    .line 909
    .line 910
    :cond_21
    invoke-static {}, Lmtq;->y()Z

    .line 911
    .line 912
    .line 913
    move-result v2

    .line 914
    if-nez v2, :cond_22

    .line 915
    .line 916
    sget-object v0, Lhka;->a:Lxhg;

    .line 917
    .line 918
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 919
    .line 920
    .line 921
    move-result-object v0

    .line 922
    check-cast v0, Lxhd;

    .line 923
    .line 924
    const/16 v2, 0x2c6

    .line 925
    .line 926
    invoke-interface {v0, v11, v4, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 927
    .line 928
    .line 929
    move-result-object v0

    .line 930
    check-cast v0, Lxhd;

    .line 931
    .line 932
    iget-object v2, v12, Loyz;->a:Ljava/lang/String;

    .line 933
    .line 934
    const-string v3, "Banners will not display in accessory keyboard or toolbar: %s"

    .line 935
    .line 936
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 937
    .line 938
    .line 939
    move-object v0, v7

    .line 940
    move-wide/from16 v35, v13

    .line 941
    .line 942
    const/4 v2, 0x4

    .line 943
    goto/16 :goto_1d

    .line 944
    .line 945
    :cond_22
    invoke-virtual/range {v16 .. v16}, Loki;->j()Landroid/content/Context;

    .line 946
    .line 947
    .line 948
    move-result-object v2

    .line 949
    invoke-virtual/range {v16 .. v16}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 950
    .line 951
    .line 952
    move-result-object v8

    .line 953
    invoke-static {v2, v8}, Lodi;->aa(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 954
    .line 955
    .line 956
    move-result v2

    .line 957
    if-eqz v2, :cond_23

    .line 958
    .line 959
    sget-object v0, Lhka;->a:Lxhg;

    .line 960
    .line 961
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 962
    .line 963
    .line 964
    move-result-object v0

    .line 965
    check-cast v0, Lxhd;

    .line 966
    .line 967
    const/16 v2, 0x2cd

    .line 968
    .line 969
    invoke-interface {v0, v11, v4, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 970
    .line 971
    .line 972
    move-result-object v0

    .line 973
    check-cast v0, Lxhd;

    .line 974
    .line 975
    iget-object v2, v12, Loyz;->a:Ljava/lang/String;

    .line 976
    .line 977
    const-string v3, "Banners will not display in quick settings: %s"

    .line 978
    .line 979
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 980
    .line 981
    .line 982
    move-object v0, v7

    .line 983
    move-wide/from16 v35, v13

    .line 984
    .line 985
    const/4 v2, 0x5

    .line 986
    goto/16 :goto_1d

    .line 987
    .line 988
    :cond_23
    iget-object v2, v7, Lhka;->b:Lpho;

    .line 989
    .line 990
    if-eqz v2, :cond_24

    .line 991
    .line 992
    invoke-interface {v2}, Lpho;->v()Z

    .line 993
    .line 994
    .line 995
    move-result v2

    .line 996
    invoke-virtual {v0, v2}, Landroid/view/View;->setLayoutDirection(I)V

    .line 997
    .line 998
    .line 999
    :cond_24
    iget v2, v12, Loyz;->k:I

    .line 1000
    .line 1001
    if-eqz v2, :cond_25

    .line 1002
    .line 1003
    iget-object v8, v12, Loyz;->l:Loys;

    .line 1004
    .line 1005
    invoke-static {v2, v8, v0}, Lhka;->a(ILoys;Landroid/view/View;)Landroid/animation/Animator;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v2

    .line 1009
    goto :goto_12

    .line 1010
    :cond_25
    const/4 v2, 0x0

    .line 1011
    :goto_12
    invoke-static {v12, v0}, Lhka;->h(Loyz;Landroid/view/View;)V

    .line 1012
    .line 1013
    .line 1014
    iget-object v8, v7, Lhka;->c:Loya;

    .line 1015
    .line 1016
    iget-object v9, v12, Loyz;->a:Ljava/lang/String;

    .line 1017
    .line 1018
    iget-boolean v11, v12, Loyz;->p:Z

    .line 1019
    .line 1020
    invoke-virtual/range {v16 .. v16}, Loki;->l()Landroid/view/View;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v15

    .line 1024
    invoke-virtual/range {v16 .. v16}, Loki;->as()Z

    .line 1025
    .line 1026
    .line 1027
    move/from16 v33, v10

    .line 1028
    .line 1029
    iget-object v10, v8, Loya;->b:Ljava/lang/String;

    .line 1030
    .line 1031
    move/from16 v34, v3

    .line 1032
    .line 1033
    const-string v3, "com/google/android/libraries/inputmethod/hint/banner/BannerController"

    .line 1034
    .line 1035
    move-object/from16 v17, v10

    .line 1036
    .line 1037
    const-string v10, "BannerController.java"

    .line 1038
    .line 1039
    if-eqz v17, :cond_26

    .line 1040
    .line 1041
    sget-object v0, Loya;->a:Lxhg;

    .line 1042
    .line 1043
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1044
    .line 1045
    .line 1046
    move-result-object v0

    .line 1047
    check-cast v0, Lxhd;

    .line 1048
    .line 1049
    const/16 v2, 0x82

    .line 1050
    .line 1051
    invoke-interface {v0, v3, v4, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v0

    .line 1055
    check-cast v0, Lxhd;

    .line 1056
    .line 1057
    const-string v2, "Ignored because an existing banner is showing."

    .line 1058
    .line 1059
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1060
    .line 1061
    .line 1062
    :goto_13
    move-object v0, v7

    .line 1063
    :goto_14
    move-wide/from16 v35, v13

    .line 1064
    .line 1065
    goto/16 :goto_19

    .line 1066
    .line 1067
    :cond_26
    move/from16 v17, v11

    .line 1068
    .line 1069
    iget-object v11, v8, Loya;->h:Lwze;

    .line 1070
    .line 1071
    move-wide/from16 v35, v13

    .line 1072
    .line 1073
    new-instance v13, Ljava/util/HashMap;

    .line 1074
    .line 1075
    invoke-direct {v13, v11}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 1076
    .line 1077
    .line 1078
    const-string v11, "banner_id"

    .line 1079
    .line 1080
    invoke-interface {v13, v11, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1081
    .line 1082
    .line 1083
    const-string v9, "banner_view"

    .line 1084
    .line 1085
    invoke-interface {v13, v9, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1086
    .line 1087
    .line 1088
    invoke-static/range {v17 .. v17}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1089
    .line 1090
    .line 1091
    move-result-object v9

    .line 1092
    const-string v11, "hide_header_view"

    .line 1093
    .line 1094
    invoke-interface {v13, v11, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1095
    .line 1096
    .line 1097
    iput-object v0, v8, Loya;->e:Landroid/view/View;

    .line 1098
    .line 1099
    iput-object v2, v8, Loya;->f:Landroid/animation/Animator;

    .line 1100
    .line 1101
    iget-object v2, v8, Loya;->i:Ladxy;

    .line 1102
    .line 1103
    iget-object v9, v2, Ladxy;->a:Ljava/lang/Object;

    .line 1104
    .line 1105
    check-cast v9, Lojv;

    .line 1106
    .line 1107
    invoke-virtual {v9}, Lojv;->aj()Loki;

    .line 1108
    .line 1109
    .line 1110
    move-result-object v11

    .line 1111
    iget-object v11, v11, Loki;->e:Lokd;

    .line 1112
    .line 1113
    invoke-interface {v11}, Lokd;->K()Z

    .line 1114
    .line 1115
    .line 1116
    move-result v11

    .line 1117
    if-eqz v11, :cond_27

    .line 1118
    .line 1119
    invoke-virtual {v9}, Lojv;->aj()Loki;

    .line 1120
    .line 1121
    .line 1122
    move-result-object v9

    .line 1123
    invoke-virtual {v9}, Loki;->f()I

    .line 1124
    .line 1125
    .line 1126
    move-result v9

    .line 1127
    const/4 v11, 0x3

    .line 1128
    if-ne v9, v11, :cond_27

    .line 1129
    .line 1130
    sget-object v0, Loya;->a:Lxhg;

    .line 1131
    .line 1132
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1133
    .line 1134
    .line 1135
    move-result-object v0

    .line 1136
    check-cast v0, Lxhd;

    .line 1137
    .line 1138
    const/16 v2, 0x8e

    .line 1139
    .line 1140
    invoke-interface {v0, v3, v4, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1141
    .line 1142
    .line 1143
    move-result-object v0

    .line 1144
    check-cast v0, Lxhd;

    .line 1145
    .line 1146
    const-string v2, "Not showing banner because is currently in floating mode editing view."

    .line 1147
    .line 1148
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1149
    .line 1150
    .line 1151
    goto/16 :goto_18

    .line 1152
    .line 1153
    :cond_27
    if-eqz v15, :cond_2a

    .line 1154
    .line 1155
    const/4 v9, 0x2

    .line 1156
    new-array v11, v9, [I

    .line 1157
    .line 1158
    invoke-virtual {v15, v11}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 1159
    .line 1160
    .line 1161
    aget v9, v11, v33

    .line 1162
    .line 1163
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 1164
    .line 1165
    .line 1166
    move-result-object v11

    .line 1167
    invoke-static {v11}, Lslw;->f(Landroid/content/Context;)I

    .line 1168
    .line 1169
    .line 1170
    move-result v11

    .line 1171
    if-eqz v17, :cond_28

    .line 1172
    .line 1173
    const/4 v14, 0x0

    .line 1174
    goto :goto_15

    .line 1175
    :cond_28
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v14

    .line 1179
    invoke-static {v14}, Lpod;->c(Landroid/content/Context;)I

    .line 1180
    .line 1181
    .line 1182
    move-result v14

    .line 1183
    :goto_15
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredHeight()I

    .line 1184
    .line 1185
    .line 1186
    move-result v15

    .line 1187
    add-int/2addr v11, v15

    .line 1188
    add-int/2addr v11, v14

    .line 1189
    if-gt v11, v9, :cond_2a

    .line 1190
    .line 1191
    const/4 v14, 0x0

    .line 1192
    iput-boolean v14, v8, Loya;->c:Z

    .line 1193
    .line 1194
    new-instance v3, Lqey;

    .line 1195
    .line 1196
    const/16 v4, -0x274b

    .line 1197
    .line 1198
    const v9, 0x7fffffff

    .line 1199
    .line 1200
    .line 1201
    const/4 v15, 0x0

    .line 1202
    invoke-direct {v3, v4, v15, v13, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1203
    .line 1204
    .line 1205
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 1206
    .line 1207
    .line 1208
    move-result-object v3

    .line 1209
    invoke-virtual {v2, v3}, Ladxy;->k(Lojj;)V

    .line 1210
    .line 1211
    .line 1212
    iget-boolean v2, v8, Loya;->c:Z

    .line 1213
    .line 1214
    if-eqz v2, :cond_30

    .line 1215
    .line 1216
    if-eqz v34, :cond_29

    .line 1217
    .line 1218
    invoke-virtual/range {v16 .. v16}, Loki;->dB()Lmrd;

    .line 1219
    .line 1220
    .line 1221
    move-result-object v2

    .line 1222
    invoke-virtual/range {v16 .. v16}, Loki;->j()Landroid/content/Context;

    .line 1223
    .line 1224
    .line 1225
    move-result-object v3

    .line 1226
    invoke-virtual {v12, v3}, Loyz;->r(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 1227
    .line 1228
    .line 1229
    move-result-object v3

    .line 1230
    invoke-interface {v2, v3}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 1231
    .line 1232
    .line 1233
    move-result-object v2

    .line 1234
    invoke-virtual {v0, v2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 1235
    .line 1236
    .line 1237
    goto :goto_16

    .line 1238
    :cond_29
    invoke-virtual/range {v16 .. v16}, Loki;->dB()Lmrd;

    .line 1239
    .line 1240
    .line 1241
    move-result-object v0

    .line 1242
    invoke-virtual/range {v16 .. v16}, Loki;->j()Landroid/content/Context;

    .line 1243
    .line 1244
    .line 1245
    move-result-object v2

    .line 1246
    invoke-virtual {v12, v2}, Loyz;->r(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 1247
    .line 1248
    .line 1249
    move-result-object v2

    .line 1250
    invoke-interface {v0, v2}, Lmrd;->x(Ljava/lang/CharSequence;)V

    .line 1251
    .line 1252
    .line 1253
    :goto_16
    invoke-static {v12}, Lhka;->j(Loyz;)V

    .line 1254
    .line 1255
    .line 1256
    move-object v0, v7

    .line 1257
    goto/16 :goto_1c

    .line 1258
    .line 1259
    :cond_2a
    sget-object v0, Loya;->a:Lxhg;

    .line 1260
    .line 1261
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1262
    .line 1263
    .line 1264
    move-result-object v0

    .line 1265
    check-cast v0, Lxhd;

    .line 1266
    .line 1267
    const/16 v2, 0x93

    .line 1268
    .line 1269
    invoke-interface {v0, v3, v4, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1270
    .line 1271
    .line 1272
    move-result-object v0

    .line 1273
    check-cast v0, Lxhd;

    .line 1274
    .line 1275
    const-string v2, "Not showing banner because the vertical space is not enough."

    .line 1276
    .line 1277
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1278
    .line 1279
    .line 1280
    goto/16 :goto_18

    .line 1281
    .line 1282
    :cond_2b
    move/from16 v34, v3

    .line 1283
    .line 1284
    move/from16 v33, v10

    .line 1285
    .line 1286
    move-wide/from16 v35, v13

    .line 1287
    .line 1288
    const/4 v14, 0x0

    .line 1289
    const/4 v15, 0x0

    .line 1290
    iget-boolean v3, v12, Loyz;->A:Z

    .line 1291
    .line 1292
    const-string v8, "displayPopupTooltipAndMaybeFocus"

    .line 1293
    .line 1294
    if-nez v3, :cond_2c

    .line 1295
    .line 1296
    invoke-static {}, Lriw;->f()Z

    .line 1297
    .line 1298
    .line 1299
    move-result v3

    .line 1300
    if-eqz v3, :cond_2c

    .line 1301
    .line 1302
    invoke-static {}, Loaq;->f()Z

    .line 1303
    .line 1304
    .line 1305
    move-result v3

    .line 1306
    if-eqz v3, :cond_2c

    .line 1307
    .line 1308
    sget-object v0, Lhka;->a:Lxhg;

    .line 1309
    .line 1310
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1311
    .line 1312
    .line 1313
    move-result-object v0

    .line 1314
    check-cast v0, Lxhd;

    .line 1315
    .line 1316
    const/16 v2, 0x19a

    .line 1317
    .line 1318
    invoke-interface {v0, v11, v8, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1319
    .line 1320
    .line 1321
    move-result-object v0

    .line 1322
    check-cast v0, Lxhd;

    .line 1323
    .line 1324
    iget-object v2, v12, Loyz;->a:Ljava/lang/String;

    .line 1325
    .line 1326
    const-string v3, "Tooltip will not display on phone landscape mode: %s"

    .line 1327
    .line 1328
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1329
    .line 1330
    .line 1331
    move-object v0, v7

    .line 1332
    const/4 v2, 0x6

    .line 1333
    goto/16 :goto_1d

    .line 1334
    .line 1335
    :cond_2c
    invoke-virtual/range {v16 .. v16}, Loki;->E()Lqxf;

    .line 1336
    .line 1337
    .line 1338
    move-result-object v17

    .line 1339
    iget-object v3, v12, Loyz;->i:Loyv;

    .line 1340
    .line 1341
    if-nez v3, :cond_2d

    .line 1342
    .line 1343
    sget-object v0, Lhka;->a:Lxhg;

    .line 1344
    .line 1345
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1346
    .line 1347
    .line 1348
    move-result-object v0

    .line 1349
    check-cast v0, Lxhd;

    .line 1350
    .line 1351
    const/16 v2, 0x1a0

    .line 1352
    .line 1353
    invoke-interface {v0, v11, v8, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v0

    .line 1357
    check-cast v0, Lxhd;

    .line 1358
    .line 1359
    const-string v2, "displayPopupTooltip(): positionProvider is null."

    .line 1360
    .line 1361
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1362
    .line 1363
    .line 1364
    goto :goto_18

    .line 1365
    :cond_2d
    invoke-interface {v3, v0}, Loyv;->a(Landroid/view/View;)Loyu;

    .line 1366
    .line 1367
    .line 1368
    move-result-object v3

    .line 1369
    iget-object v10, v12, Loyz;->g:Landroid/view/View;

    .line 1370
    .line 1371
    if-nez v10, :cond_2f

    .line 1372
    .line 1373
    iget v10, v12, Loyz;->h:I

    .line 1374
    .line 1375
    if-eqz v10, :cond_2e

    .line 1376
    .line 1377
    iget-object v13, v7, Lhka;->h:Lpjq;

    .line 1378
    .line 1379
    invoke-virtual {v13, v10}, Lpjq;->c(I)Landroid/view/View;

    .line 1380
    .line 1381
    .line 1382
    move-result-object v10

    .line 1383
    goto :goto_17

    .line 1384
    :cond_2e
    invoke-virtual/range {v16 .. v16}, Loki;->E()Lqxf;

    .line 1385
    .line 1386
    .line 1387
    move-result-object v10

    .line 1388
    check-cast v10, Lqyc;

    .line 1389
    .line 1390
    iget-object v10, v10, Lqyc;->g:Landroid/view/View;

    .line 1391
    .line 1392
    :cond_2f
    :goto_17
    move-object/from16 v19, v10

    .line 1393
    .line 1394
    if-nez v19, :cond_31

    .line 1395
    .line 1396
    sget-object v0, Lhka;->a:Lxhg;

    .line 1397
    .line 1398
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1399
    .line 1400
    .line 1401
    move-result-object v0

    .line 1402
    check-cast v0, Lxhd;

    .line 1403
    .line 1404
    const/16 v2, 0x1a7

    .line 1405
    .line 1406
    invoke-interface {v0, v11, v8, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1407
    .line 1408
    .line 1409
    move-result-object v0

    .line 1410
    check-cast v0, Lxhd;

    .line 1411
    .line 1412
    const-string v2, "displayPopupTooltip(): anchorView is null."

    .line 1413
    .line 1414
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1415
    .line 1416
    .line 1417
    :cond_30
    :goto_18
    move-object v0, v7

    .line 1418
    :goto_19
    const/4 v2, 0x2

    .line 1419
    goto/16 :goto_1d

    .line 1420
    .line 1421
    :cond_31
    iget v8, v12, Loyz;->k:I

    .line 1422
    .line 1423
    if-eqz v8, :cond_32

    .line 1424
    .line 1425
    iget-object v9, v12, Loyz;->l:Loys;

    .line 1426
    .line 1427
    invoke-static {v8, v9, v0}, Lhka;->a(ILoys;Landroid/view/View;)Landroid/animation/Animator;

    .line 1428
    .line 1429
    .line 1430
    move-result-object v8

    .line 1431
    goto :goto_1a

    .line 1432
    :cond_32
    move-object v8, v15

    .line 1433
    :goto_1a
    if-eqz v2, :cond_33

    .line 1434
    .line 1435
    const/16 v22, 0x0

    .line 1436
    .line 1437
    const/16 v23, 0x0

    .line 1438
    .line 1439
    const/16 v20, 0x2000

    .line 1440
    .line 1441
    const/16 v21, 0x0

    .line 1442
    .line 1443
    move-object/from16 v18, v2

    .line 1444
    .line 1445
    invoke-static/range {v17 .. v23}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 1446
    .line 1447
    .line 1448
    :cond_33
    move-object/from16 v10, v19

    .line 1449
    .line 1450
    invoke-static {v12, v0}, Lhka;->h(Loyz;Landroid/view/View;)V

    .line 1451
    .line 1452
    .line 1453
    invoke-virtual/range {v16 .. v16}, Loki;->j()Landroid/content/Context;

    .line 1454
    .line 1455
    .line 1456
    move-result-object v2

    .line 1457
    invoke-virtual {v12, v2}, Loyz;->r(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 1458
    .line 1459
    .line 1460
    move-result-object v2

    .line 1461
    if-eqz v34, :cond_34

    .line 1462
    .line 1463
    sget-object v9, Loyw;->d:Loyw;

    .line 1464
    .line 1465
    if-ne v4, v9, :cond_34

    .line 1466
    .line 1467
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1468
    .line 1469
    .line 1470
    move-result v4

    .line 1471
    if-nez v4, :cond_34

    .line 1472
    .line 1473
    move/from16 v23, v33

    .line 1474
    .line 1475
    goto :goto_1b

    .line 1476
    :cond_34
    move/from16 v23, v14

    .line 1477
    .line 1478
    :goto_1b
    if-eqz v23, :cond_35

    .line 1479
    .line 1480
    invoke-virtual/range {v16 .. v16}, Loki;->dB()Lmrd;

    .line 1481
    .line 1482
    .line 1483
    move-result-object v4

    .line 1484
    invoke-interface {v4, v2}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 1485
    .line 1486
    .line 1487
    move-result-object v4

    .line 1488
    invoke-static {v0, v4}, Lboz;->s(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 1489
    .line 1490
    .line 1491
    :cond_35
    invoke-static {}, Lqyi;->v()Lqye;

    .line 1492
    .line 1493
    .line 1494
    move-result-object v4

    .line 1495
    invoke-virtual {v4, v0}, Lqye;->F(Landroid/view/View;)V

    .line 1496
    .line 1497
    .line 1498
    invoke-virtual {v4, v10}, Lqye;->e(Landroid/view/View;)V

    .line 1499
    .line 1500
    .line 1501
    iget v9, v3, Loyu;->a:I

    .line 1502
    .line 1503
    invoke-virtual {v4, v9}, Lqye;->w(I)V

    .line 1504
    .line 1505
    .line 1506
    iget v9, v3, Loyu;->b:I

    .line 1507
    .line 1508
    invoke-virtual {v4, v9}, Lqye;->K(I)V

    .line 1509
    .line 1510
    .line 1511
    iget v9, v3, Loyu;->c:I

    .line 1512
    .line 1513
    invoke-virtual {v4, v9}, Lqye;->L(I)V

    .line 1514
    .line 1515
    .line 1516
    iget-object v9, v3, Loyu;->d:Lqxe;

    .line 1517
    .line 1518
    iput-object v9, v4, Lqye;->f:Lqxe;

    .line 1519
    .line 1520
    iput-object v8, v4, Lqye;->c:Landroid/animation/Animator;

    .line 1521
    .line 1522
    iget-boolean v8, v12, Loyz;->F:Z

    .line 1523
    .line 1524
    invoke-virtual {v4, v8}, Lqye;->g(Z)V

    .line 1525
    .line 1526
    .line 1527
    iget-boolean v8, v12, Loyz;->G:Z

    .line 1528
    .line 1529
    invoke-virtual {v4, v8}, Lqye;->t(Z)V

    .line 1530
    .line 1531
    .line 1532
    new-instance v16, Lhjy;

    .line 1533
    .line 1534
    move-object/from16 v21, v0

    .line 1535
    .line 1536
    move-object/from16 v22, v2

    .line 1537
    .line 1538
    move-object/from16 v20, v3

    .line 1539
    .line 1540
    move-object/from16 v18, v12

    .line 1541
    .line 1542
    move-object/from16 v19, v17

    .line 1543
    .line 1544
    move-object/from16 v17, v7

    .line 1545
    .line 1546
    invoke-direct/range {v16 .. v23}, Lhjy;-><init>(Lhka;Loyz;Lqxf;Loyu;Landroid/view/View;Ljava/lang/CharSequence;Z)V

    .line 1547
    .line 1548
    .line 1549
    move-object/from16 v3, v16

    .line 1550
    .line 1551
    move-object/from16 v0, v17

    .line 1552
    .line 1553
    move-object/from16 v2, v19

    .line 1554
    .line 1555
    iput-object v3, v4, Lqye;->d:Lqxc;

    .line 1556
    .line 1557
    invoke-virtual {v4}, Lqye;->c()Lqyi;

    .line 1558
    .line 1559
    .line 1560
    move-result-object v3

    .line 1561
    invoke-interface {v2, v3}, Lqxf;->v(Lqyi;)V

    .line 1562
    .line 1563
    .line 1564
    :goto_1c
    move/from16 v2, v33

    .line 1565
    .line 1566
    :goto_1d
    add-int/lit8 v2, v2, -0x1

    .line 1567
    .line 1568
    if-eqz v2, :cond_39

    .line 1569
    .line 1570
    const/4 v9, 0x2

    .line 1571
    if-eq v2, v9, :cond_38

    .line 1572
    .line 1573
    const/4 v11, 0x3

    .line 1574
    if-eq v2, v11, :cond_37

    .line 1575
    .line 1576
    const/4 v3, 0x4

    .line 1577
    if-eq v2, v3, :cond_36

    .line 1578
    .line 1579
    invoke-virtual {v0, v6, v11}, Lhka;->f(Ljava/lang/String;I)V

    .line 1580
    .line 1581
    .line 1582
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1583
    .line 1584
    .line 1585
    goto :goto_1e

    .line 1586
    :cond_36
    const/4 v2, 0x7

    .line 1587
    invoke-virtual {v0, v6, v2}, Lhka;->f(Ljava/lang/String;I)V

    .line 1588
    .line 1589
    .line 1590
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1591
    .line 1592
    .line 1593
    goto :goto_1e

    .line 1594
    :cond_37
    const/4 v3, 0x6

    .line 1595
    invoke-virtual {v0, v6, v3}, Lhka;->f(Ljava/lang/String;I)V

    .line 1596
    .line 1597
    .line 1598
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1599
    .line 1600
    .line 1601
    goto :goto_1e

    .line 1602
    :cond_38
    const/4 v2, 0x5

    .line 1603
    invoke-virtual {v0, v6, v2}, Lhka;->f(Ljava/lang/String;I)V

    .line 1604
    .line 1605
    .line 1606
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1607
    .line 1608
    .line 1609
    :goto_1e
    move-object/from16 v5, p0

    .line 1610
    .line 1611
    move-object/from16 v0, v29

    .line 1612
    .line 1613
    move-object/from16 v2, v30

    .line 1614
    .line 1615
    goto :goto_21

    .line 1616
    :cond_39
    new-instance v0, Loxs;

    .line 1617
    .line 1618
    invoke-direct {v0, v5}, Loxs;-><init>(Loxt;)V

    .line 1619
    .line 1620
    .line 1621
    move-wide/from16 v2, v35

    .line 1622
    .line 1623
    invoke-virtual {v0, v2, v3}, Loxs;->g(J)V

    .line 1624
    .line 1625
    .line 1626
    move-wide/from16 v9, v31

    .line 1627
    .line 1628
    invoke-virtual {v0, v9, v10}, Loxs;->b(J)V

    .line 1629
    .line 1630
    .line 1631
    invoke-virtual {v0}, Loxs;->a()Loxt;

    .line 1632
    .line 1633
    .line 1634
    move-result-object v0

    .line 1635
    move-object/from16 v2, v30

    .line 1636
    .line 1637
    invoke-interface {v2, v6, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1638
    .line 1639
    .line 1640
    move-object/from16 v0, v29

    .line 1641
    .line 1642
    invoke-interface {v0, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1643
    .line 1644
    .line 1645
    invoke-virtual/range {v25 .. v25}, Lj$/time/Duration;->isZero()Z

    .line 1646
    .line 1647
    .line 1648
    move-result v3

    .line 1649
    if-nez v3, :cond_3a

    .line 1650
    .line 1651
    invoke-virtual/range {v25 .. v25}, Lj$/time/Duration;->toMillis()J

    .line 1652
    .line 1653
    .line 1654
    move-result-wide v3

    .line 1655
    move-object/from16 v5, p0

    .line 1656
    .line 1657
    invoke-virtual {v5, v3, v4}, Loxu;->a(J)V

    .line 1658
    .line 1659
    .line 1660
    goto :goto_21

    .line 1661
    :cond_3a
    move-object/from16 v5, p0

    .line 1662
    .line 1663
    goto :goto_21

    .line 1664
    :cond_3b
    :goto_1f
    move-object v5, v0

    .line 1665
    move-object v0, v2

    .line 1666
    move-object/from16 v28, v3

    .line 1667
    .line 1668
    move-object/from16 v24, v4

    .line 1669
    .line 1670
    :goto_20
    move-object v2, v8

    .line 1671
    move-object/from16 v26, v11

    .line 1672
    .line 1673
    move-object/from16 v27, v12

    .line 1674
    .line 1675
    :goto_21
    move-object v8, v2

    .line 1676
    move-object/from16 v4, v24

    .line 1677
    .line 1678
    move-object/from16 v11, v26

    .line 1679
    .line 1680
    move-object/from16 v12, v27

    .line 1681
    .line 1682
    move-object/from16 v3, v28

    .line 1683
    .line 1684
    move-object v2, v0

    .line 1685
    move-object v0, v5

    .line 1686
    goto/16 :goto_6

    .line 1687
    .line 1688
    :cond_3c
    move-object v5, v0

    .line 1689
    move-object v0, v2

    .line 1690
    move-object/from16 v28, v3

    .line 1691
    .line 1692
    const/4 v14, 0x0

    .line 1693
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 1694
    .line 1695
    .line 1696
    move-result v2

    .line 1697
    move v15, v14

    .line 1698
    :goto_22
    if-ge v15, v2, :cond_3d

    .line 1699
    .line 1700
    invoke-interface {v1, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1701
    .line 1702
    .line 1703
    move-result-object v3

    .line 1704
    check-cast v3, Ljava/lang/String;

    .line 1705
    .line 1706
    move-object/from16 v4, v28

    .line 1707
    .line 1708
    invoke-interface {v4, v3}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1709
    .line 1710
    .line 1711
    iget-object v6, v5, Loxu;->d:Lhka;

    .line 1712
    .line 1713
    invoke-virtual {v6, v3}, Lhka;->k(Ljava/lang/String;)V

    .line 1714
    .line 1715
    .line 1716
    add-int/lit8 v15, v15, 0x1

    .line 1717
    .line 1718
    goto :goto_22

    .line 1719
    :cond_3d
    move-object/from16 v4, v28

    .line 1720
    .line 1721
    invoke-interface {v4}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 1722
    .line 1723
    .line 1724
    move-result-object v1

    .line 1725
    invoke-interface {v1, v0}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 1726
    .line 1727
    .line 1728
    return-void
.end method
