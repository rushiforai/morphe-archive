.class public final Ljza;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# instance fields
.field public a:Lqia;

.field public b:J

.field public c:J

.field public final d:Ljzf;

.field public final e:Laawz;

.field public final f:Laawz;

.field private final g:Lqhs;

.field private final h:Landroid/content/Context;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhs;Ljzf;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxqz;->a:Lxqz;

    .line 5
    .line 6
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Ljza;->e:Laawz;

    .line 11
    .line 12
    sget-object v0, Lxvp;->a:Lxvp;

    .line 13
    .line 14
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {v0}, Laawz;->O()V

    .line 19
    .line 20
    .line 21
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 22
    .line 23
    check-cast v1, Lxvp;

    .line 24
    .line 25
    iget v2, v1, Lxvp;->b:I

    .line 26
    .line 27
    const/4 v3, 0x1

    .line 28
    or-int/2addr v2, v3

    .line 29
    iput v2, v1, Lxvp;->b:I

    .line 30
    .line 31
    iput-boolean v3, v1, Lxvp;->c:Z

    .line 32
    .line 33
    iput-object v0, p0, Ljza;->f:Laawz;

    .line 34
    .line 35
    const-wide/16 v0, 0x0

    .line 36
    .line 37
    iput-wide v0, p0, Ljza;->b:J

    .line 38
    .line 39
    iput-wide v0, p0, Ljza;->c:J

    .line 40
    .line 41
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    iput-object p1, p0, Ljza;->h:Landroid/content/Context;

    .line 46
    .line 47
    iput-object p2, p0, Ljza;->g:Lqhs;

    .line 48
    .line 49
    iput-object p3, p0, Ljza;->d:Ljzf;

    .line 50
    .line 51
    return-void
.end method

.method private final j()Lqia;
    .locals 1

    .line 1
    iget-object v0, p0, Ljza;->a:Lqia;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ljzb;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Ljzb;-><init>(Ljza;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ljza;->a:Lqia;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Ljza;->a:Lqia;

    .line 13
    .line 14
    return-object p0
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljza;->d:Ljzf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljzf;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lxvn;Ljava/lang/String;)V
    .locals 6

    .line 1
    iget-object v0, p0, Ljza;->a:Lqia;

    .line 2
    .line 3
    check-cast v0, Lqhj;

    .line 4
    .line 5
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 6
    .line 7
    instance-of v1, v0, Lrhz;

    .line 8
    .line 9
    if-eqz v1, :cond_4

    .line 10
    .line 11
    check-cast v0, Lrhz;

    .line 12
    .line 13
    sget-object v1, Lrhz;->a:Lrhz;

    .line 14
    .line 15
    invoke-virtual {v0}, Lrhz;->ordinal()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x3

    .line 20
    const/4 v2, 0x2

    .line 21
    const/4 v3, 0x4

    .line 22
    if-eq v0, v1, :cond_0

    .line 23
    .line 24
    packed-switch v0, :pswitch_data_0

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_0
    const/4 v0, 0x7

    .line 29
    goto :goto_1

    .line 30
    :pswitch_1
    const/4 v0, 0x6

    .line 31
    goto :goto_1

    .line 32
    :pswitch_2
    const/16 v0, 0x9

    .line 33
    .line 34
    goto :goto_1

    .line 35
    :pswitch_3
    const/16 v0, 0x8

    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_0
    iget-object v0, p0, Ljza;->d:Ljzf;

    .line 39
    .line 40
    sget-object v1, Ljzf;->a:Lomh;

    .line 41
    .line 42
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    check-cast v1, Ljava/lang/Boolean;

    .line 47
    .line 48
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-eqz v1, :cond_3

    .line 53
    .line 54
    invoke-virtual {p1}, Lxvn;->ordinal()I

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    const/4 v4, 0x1

    .line 59
    if-eq v1, v4, :cond_2

    .line 60
    .line 61
    if-eq v1, v2, :cond_1

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    iget-object v0, v0, Ljzf;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 65
    .line 66
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_2
    iget-object v0, v0, Ljzf;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 71
    .line 72
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 73
    .line 74
    .line 75
    :cond_3
    :goto_0
    move v0, v3

    .line 76
    :goto_1
    iget-object v1, p0, Ljza;->e:Laawz;

    .line 77
    .line 78
    sget-object v4, Lxvo;->a:Lxvo;

    .line 79
    .line 80
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    invoke-virtual {v4}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast v5, Lxvo;

    .line 90
    .line 91
    add-int/lit8 v0, v0, -0x1

    .line 92
    .line 93
    iput v0, v5, Lxvo;->d:I

    .line 94
    .line 95
    iget v0, v5, Lxvo;->b:I

    .line 96
    .line 97
    or-int/2addr v0, v2

    .line 98
    iput v0, v5, Lxvo;->b:I

    .line 99
    .line 100
    invoke-virtual {v4}, Laawz;->O()V

    .line 101
    .line 102
    .line 103
    iget-object v0, v4, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast v0, Lxvo;

    .line 106
    .line 107
    iget p1, p1, Lxvn;->d:I

    .line 108
    .line 109
    iput p1, v0, Lxvo;->e:I

    .line 110
    .line 111
    iget p1, v0, Lxvo;->b:I

    .line 112
    .line 113
    or-int/2addr p1, v3

    .line 114
    iput p1, v0, Lxvo;->b:I

    .line 115
    .line 116
    invoke-virtual {v4}, Laawz;->O()V

    .line 117
    .line 118
    .line 119
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 120
    .line 121
    check-cast p1, Lxvo;

    .line 122
    .line 123
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    iget v0, p1, Lxvo;->b:I

    .line 127
    .line 128
    or-int/lit8 v0, v0, 0x20

    .line 129
    .line 130
    iput v0, p1, Lxvo;->b:I

    .line 131
    .line 132
    iput-object p2, p1, Lxvo;->h:Ljava/lang/String;

    .line 133
    .line 134
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    check-cast p1, Lxvo;

    .line 139
    .line 140
    invoke-virtual {v1}, Laawz;->O()V

    .line 141
    .line 142
    .line 143
    iget-object p2, v1, Laawz;->b:Laaxe;

    .line 144
    .line 145
    check-cast p2, Lxqz;

    .line 146
    .line 147
    sget-object v0, Lxqz;->a:Lxqz;

    .line 148
    .line 149
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    iput-object p1, p2, Lxqz;->n:Lxvo;

    .line 153
    .line 154
    iget p1, p2, Lxqz;->b:I

    .line 155
    .line 156
    or-int/lit16 p1, p1, 0x200

    .line 157
    .line 158
    iput p1, p2, Lxqz;->b:I

    .line 159
    .line 160
    const/16 p1, 0x11e

    .line 161
    .line 162
    invoke-virtual {p0, v1, p1}, Ljza;->d(Laawz;I)V

    .line 163
    .line 164
    .line 165
    :cond_4
    return-void

    .line 166
    nop

    .line 167
    :pswitch_data_0
    .packed-switch 0x7
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final d(Laawz;I)V
    .locals 8

    .line 1
    iget-object v0, p0, Ljza;->a:Lqia;

    .line 2
    .line 3
    check-cast v0, Lqhj;

    .line 4
    .line 5
    iget-wide v4, v0, Lqhj;->c:J

    .line 6
    .line 7
    iget-wide v6, v0, Lqhj;->d:J

    .line 8
    .line 9
    move-object v1, p0

    .line 10
    move-object v2, p1

    .line 11
    move v3, p2

    .line 12
    invoke-virtual/range {v1 .. v7}, Ljza;->e(Laawz;IJJ)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final e(Laawz;IJJ)V
    .locals 7

    .line 1
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 2
    .line 3
    check-cast v0, Lxqz;

    .line 4
    .line 5
    iget v0, v0, Lxqz;->b:I

    .line 6
    .line 7
    const/high16 v1, 0x40000000    # 2.0f

    .line 8
    .line 9
    and-int/2addr v0, v1

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Ljza;->h:Landroid/content/Context;

    .line 13
    .line 14
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iget-object v0, v0, Lqjq;->a:Lxtr;

    .line 19
    .line 20
    invoke-virtual {p1}, Laawz;->O()V

    .line 21
    .line 22
    .line 23
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 24
    .line 25
    check-cast v2, Lxqz;

    .line 26
    .line 27
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    iput-object v0, v2, Lxqz;->E:Lxtr;

    .line 31
    .line 32
    iget v0, v2, Lxqz;->b:I

    .line 33
    .line 34
    or-int/2addr v0, v1

    .line 35
    iput v0, v2, Lxqz;->b:I

    .line 36
    .line 37
    :cond_0
    iget-object v0, p0, Ljza;->g:Lqhs;

    .line 38
    .line 39
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    move-object v1, p0

    .line 44
    check-cast v1, Lxqz;

    .line 45
    .line 46
    move v2, p2

    .line 47
    move-wide v3, p3

    .line 48
    move-wide v5, p5

    .line 49
    invoke-interface/range {v0 .. v6}, Lqhs;->f(Lxqz;IJJ)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p1}, Laawz;->R()V

    .line 53
    .line 54
    .line 55
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljza;->j()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    invoke-direct {p0}, Ljza;->j()Lqia;

    .line 2
    .line 3
    .line 4
    sget-object p0, Ljzb;->a:[Lqic;

    .line 5
    .line 6
    return-object p0
.end method
