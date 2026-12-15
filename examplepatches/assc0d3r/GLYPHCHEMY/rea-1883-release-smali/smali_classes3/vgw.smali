.class public final Lvgw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:[Laczx;


# instance fields
.field public final b:Lj$/time/Duration;

.field public final c:Lj$/time/Duration;

.field public final d:Lj$/time/Duration;

.field public final e:Lacze;

.field public f:Lvgu;

.field public final g:Lvhk;

.field public h:Z

.field public i:Lmnh;

.field private final j:Lvgt;

.field private final k:Lacze;

.field private final l:Lvhf;

.field private final m:Lvhh;

.field private final n:Z

.field private final o:Lvhm;

.field private final p:Lvhl;

.field private final q:Lacze;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const/4 v0, 0x3

    .line 2
    new-array v0, v0, [Laczx;

    .line 3
    .line 4
    new-instance v1, Lacyp;

    .line 5
    .line 6
    const-string v2, "audioLevel"

    .line 7
    .line 8
    const-string v3, "getAudioLevel()I"

    .line 9
    .line 10
    const-class v4, Lvgw;

    .line 11
    .line 12
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    aput-object v1, v0, v2

    .line 17
    .line 18
    new-instance v1, Lacyp;

    .line 19
    .line 20
    const-string v2, "state"

    .line 21
    .line 22
    const-string v3, "getState()Lcom/google/android/libraries/search/p6glow/AssistantP6GlowAnimator$State;"

    .line 23
    .line 24
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const/4 v2, 0x1

    .line 28
    aput-object v1, v0, v2

    .line 29
    .line 30
    new-instance v1, Lacyp;

    .line 31
    .line 32
    const-string v2, "thinkingAnimationRunning"

    .line 33
    .line 34
    const-string v3, "getThinkingAnimationRunning()Z"

    .line 35
    .line 36
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    const/4 v2, 0x2

    .line 40
    aput-object v1, v0, v2

    .line 41
    .line 42
    sput-object v0, Lvgw;->a:[Laczx;

    .line 43
    .line 44
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;Lkwf;Lvgt;)V
    .locals 6

    .line 1
    const-string v0, "view"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-wide/16 v1, 0xe

    .line 7
    .line 8
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const-string v2, "ofMillis(...)"

    .line 13
    .line 14
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const-wide/16 v3, 0xc

    .line 18
    .line 19
    invoke-static {v3, v4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-wide/16 v4, 0x8

    .line 27
    .line 28
    invoke-static {v4, v5}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    invoke-static {v4, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    const-string v0, "listeningStateFrameDelay"

    .line 39
    .line 40
    invoke-static {v1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    const-string v0, "userInputStateFrameDelay"

    .line 44
    .line 45
    invoke-static {v3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    const-string v0, "thinkingStateFrameDelay"

    .line 49
    .line 50
    invoke-static {v4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 54
    .line 55
    .line 56
    iput-object p3, p0, Lvgw;->j:Lvgt;

    .line 57
    .line 58
    iput-object v1, p0, Lvgw;->b:Lj$/time/Duration;

    .line 59
    .line 60
    iput-object v3, p0, Lvgw;->c:Lj$/time/Duration;

    .line 61
    .line 62
    iput-object v4, p0, Lvgw;->d:Lj$/time/Duration;

    .line 63
    .line 64
    new-instance p3, Ltak;

    .line 65
    .line 66
    const/16 v0, 0x9

    .line 67
    .line 68
    invoke-direct {p3, p0, v0}, Ltak;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    new-instance v0, Lvhd;

    .line 72
    .line 73
    invoke-direct {v0, p3}, Lvhd;-><init>(Lacxs;)V

    .line 74
    .line 75
    .line 76
    iput-object v0, p0, Lvgw;->e:Lacze;

    .line 77
    .line 78
    new-instance p3, Lrml;

    .line 79
    .line 80
    const/4 v0, 0x5

    .line 81
    invoke-direct {p3, p1, p0, v0}, Lrml;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    new-instance v0, Lvhd;

    .line 85
    .line 86
    invoke-direct {v0, p3}, Lvhd;-><init>(Lacxs;)V

    .line 87
    .line 88
    .line 89
    iput-object v0, p0, Lvgw;->k:Lacze;

    .line 90
    .line 91
    sget-object p3, Lvgu;->a:Lvgu;

    .line 92
    .line 93
    iput-object p3, p0, Lvgw;->f:Lvgu;

    .line 94
    .line 95
    new-instance p3, Lvhf;

    .line 96
    .line 97
    invoke-direct {p3, p1, p2}, Lvhf;-><init>(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;Lkwf;)V

    .line 98
    .line 99
    .line 100
    iput-object p3, p0, Lvgw;->l:Lvhf;

    .line 101
    .line 102
    new-instance p3, Lvhh;

    .line 103
    .line 104
    invoke-direct {p3, p1, p2}, Lvhh;-><init>(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;Lkwf;)V

    .line 105
    .line 106
    .line 107
    iput-object p3, p0, Lvgw;->m:Lvhh;

    .line 108
    .line 109
    iget-object p3, p1, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->d:Lacze;

    .line 110
    .line 111
    sget-object v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->a:[Laczx;

    .line 112
    .line 113
    const/16 v1, 0xc

    .line 114
    .line 115
    aget-object v0, v0, v1

    .line 116
    .line 117
    invoke-interface {p3, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object p3

    .line 121
    check-cast p3, Ljava/lang/Boolean;

    .line 122
    .line 123
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 124
    .line 125
    .line 126
    move-result p3

    .line 127
    iput-boolean p3, p0, Lvgw;->n:Z

    .line 128
    .line 129
    new-instance p3, Lvhm;

    .line 130
    .line 131
    invoke-direct {p3, p1, p2}, Lvhm;-><init>(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;Lkwf;)V

    .line 132
    .line 133
    .line 134
    iput-object p3, p0, Lvgw;->o:Lvhm;

    .line 135
    .line 136
    new-instance p3, Lvhk;

    .line 137
    .line 138
    invoke-direct {p3, p1, p2}, Lvhk;-><init>(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;Lkwf;)V

    .line 139
    .line 140
    .line 141
    iput-object p3, p0, Lvgw;->g:Lvhk;

    .line 142
    .line 143
    new-instance p3, Lvhl;

    .line 144
    .line 145
    invoke-direct {p3, p1, p2}, Lvhl;-><init>(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;Lkwf;)V

    .line 146
    .line 147
    .line 148
    iput-object p3, p0, Lvgw;->p:Lvhl;

    .line 149
    .line 150
    sget-object p2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 151
    .line 152
    new-instance p3, Lvgv;

    .line 153
    .line 154
    invoke-direct {p3, p2, p0}, Lvgv;-><init>(Ljava/lang/Object;Lvgw;)V

    .line 155
    .line 156
    .line 157
    iput-object p3, p0, Lvgw;->q:Lacze;

    .line 158
    .line 159
    sget-object p0, Lvha;->a:Landroid/view/animation/PathInterpolator;

    .line 160
    .line 161
    sget-object p0, Lvha;->f:[F

    .line 162
    .line 163
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->r([F)V

    .line 164
    .line 165
    .line 166
    return-void
.end method

.method private final f(Lvgu;Lacxh;)Lmnh;
    .locals 4

    .line 1
    new-instance v0, Ltfl;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, p0, v1}, Ltfl;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    new-instance v1, Ltfl;

    .line 8
    .line 9
    const/4 v2, 0x5

    .line 10
    invoke-direct {v1, p0, v2}, Ltfl;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    const-string v2, "previousState"

    .line 14
    .line 15
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lvgw;->p:Lvhl;

    .line 19
    .line 20
    iget-object v2, p0, Lvhl;->b:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 21
    .line 22
    const/high16 v3, 0x3f800000    # 1.0f

    .line 23
    .line 24
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->setAlpha(F)V

    .line 25
    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->q(Z)V

    .line 29
    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    iput-boolean v3, v2, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->e:Z

    .line 33
    .line 34
    invoke-virtual {p1}, Lvgu;->ordinal()I

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-eqz p1, :cond_3

    .line 39
    .line 40
    if-eq p1, v3, :cond_2

    .line 41
    .line 42
    const/4 v2, 0x2

    .line 43
    if-eq p1, v2, :cond_1

    .line 44
    .line 45
    const/4 v2, 0x3

    .line 46
    if-ne p1, v2, :cond_0

    .line 47
    .line 48
    invoke-virtual {p0, p2, v0, v1}, Lvhl;->b(Lacxh;Lacxh;Lacxh;)Lmnh;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    goto :goto_0

    .line 53
    :cond_0
    new-instance p0, Lacti;

    .line 54
    .line 55
    invoke-direct {p0}, Lacti;-><init>()V

    .line 56
    .line 57
    .line 58
    throw p0

    .line 59
    :cond_1
    invoke-virtual {p0, p2}, Lvhl;->a(Lacxh;)Lmnh;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    goto :goto_0

    .line 64
    :cond_2
    invoke-virtual {p0, p2}, Lvhl;->a(Lacxh;)Lmnh;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    goto :goto_0

    .line 69
    :cond_3
    invoke-virtual {p0, p2, v0, v1}, Lvhl;->b(Lacxh;Lacxh;Lacxh;)Lmnh;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    :goto_0
    return-object p0
.end method

.method private final g()Z
    .locals 2

    .line 1
    sget-object v0, Lvgw;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Lvgw;->q:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method


# virtual methods
.method public final a()Lvgu;
    .locals 2

    .line 1
    sget-object v0, Lvgw;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Lvgw;->k:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lvgu;

    .line 13
    .line 14
    return-object p0
.end method

.method public final b(Lvgu;)V
    .locals 2

    .line 1
    sget-object v0, Lvgw;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    const-string v1, "property"

    .line 7
    .line 8
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance v0, Lvhb;

    .line 12
    .line 13
    invoke-direct {v0, p1}, Lvhb;-><init>(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lvgw;->k:Lacze;

    .line 17
    .line 18
    check-cast p0, Lvhd;

    .line 19
    .line 20
    iget-object v1, p0, Lvhd;->b:Lvge;

    .line 21
    .line 22
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    iput-object v0, p0, Lvhd;->b:Lvge;

    .line 29
    .line 30
    iget-object p0, p0, Lvhd;->a:Lacxs;

    .line 31
    .line 32
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final c(Z)V
    .locals 2

    .line 1
    sget-object v0, Lvgw;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iget-object p0, p0, Lvgw;->q:Lacze;

    .line 11
    .line 12
    invoke-interface {p0, v0, p1}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final d(Lvgu;Lvgu;)V
    .locals 22

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    .line 1
    invoke-static {}, Lvmf;->c()V

    new-instance v2, Lqm;

    const/16 v3, 0x14

    const/4 v4, 0x0

    move-object/from16 v5, p2

    invoke-direct {v2, v0, v5, v3, v4}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    sget-object v6, Lvgu;->d:Lvgu;

    const/4 v7, 0x3

    const/4 v8, 0x2

    const/4 v9, 0x1

    if-ne v1, v6, :cond_4

    .line 2
    invoke-virtual {v5}, Lvgu;->ordinal()I

    move-result v1

    if-eqz v1, :cond_3

    if-eq v1, v9, :cond_2

    if-eq v1, v8, :cond_1

    if-ne v1, v7, :cond_0

    .line 3
    invoke-direct {v0, v6, v2}, Lvgw;->f(Lvgu;Lacxh;)Lmnh;

    move-result-object v1

    goto/16 :goto_f

    .line 4
    :cond_0
    new-instance v0, Lacti;

    .line 5
    invoke-direct {v0}, Lacti;-><init>()V

    throw v0

    .line 6
    :cond_1
    iget-object v1, v0, Lvgw;->l:Lvhf;

    new-instance v2, Ltfl;

    invoke-direct {v2, v0, v7}, Ltfl;-><init>(Ljava/lang/Object;I)V

    .line 7
    invoke-virtual {v1, v6, v2}, Lvhf;->a(Lvgu;Lacxh;)Lmnh;

    move-result-object v1

    goto/16 :goto_f

    :cond_2
    iget-object v1, v0, Lvgw;->l:Lvhf;

    new-instance v2, Ltfl;

    invoke-direct {v2, v0, v8}, Ltfl;-><init>(Ljava/lang/Object;I)V

    .line 8
    invoke-virtual {v1, v6, v2}, Lvhf;->a(Lvgu;Lacxh;)Lmnh;

    move-result-object v1

    goto/16 :goto_f

    :cond_3
    iget-object v1, v0, Lvgw;->l:Lvhf;

    iget-object v2, v0, Lvgw;->j:Lvgt;

    new-instance v3, Lrkh;

    invoke-direct {v3, v2, v7, v4}, Lrkh;-><init>(Ljava/lang/Object;I[C)V

    .line 9
    invoke-virtual {v1, v6, v3}, Lvhf;->a(Lvgu;Lacxh;)Lmnh;

    move-result-object v1

    goto/16 :goto_f

    .line 10
    :cond_4
    invoke-direct {v0}, Lvgw;->g()Z

    move-result v6

    if-eqz v6, :cond_5

    iput-boolean v9, v0, Lvgw;->h:Z

    return-void

    :cond_5
    iget-object v6, v0, Lvgw;->i:Lmnh;

    if-eqz v6, :cond_6

    .line 11
    invoke-virtual {v6}, Lmnh;->d()V

    .line 12
    :cond_6
    invoke-virtual {v5}, Lvgu;->ordinal()I

    move-result v5

    if-eqz v5, :cond_1d

    const-string v13, "getContext(...)"

    const/4 v14, 0x4

    const/high16 p2, 0x3f000000    # 0.5f

    const/high16 v6, 0x3f800000    # 1.0f

    const/high16 v16, 0x40000000    # 2.0f

    const/4 v10, 0x0

    if-eq v5, v9, :cond_16

    if-eq v5, v8, :cond_8

    if-ne v5, v7, :cond_7

    .line 13
    invoke-direct {v0, v1, v2}, Lvgw;->f(Lvgu;Lacxh;)Lmnh;

    move-result-object v1

    goto/16 :goto_f

    .line 14
    :cond_7
    new-instance v0, Lacti;

    .line 15
    invoke-direct {v0}, Lacti;-><init>()V

    throw v0

    .line 16
    :cond_8
    iget-boolean v1, v0, Lvgw;->n:Z

    if-eqz v1, :cond_12

    iget-object v1, v0, Lvgw;->g:Lvhk;

    sget-object v3, Lvhk;->c:Lxhg;

    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    move-result-object v3

    const p1, 0x415e38e4

    const/16 v5, 0x43

    const/16 v17, 0x0

    const-string v15, "ResponsiveUserInputAnimator.kt"

    .line 17
    const-string v11, "com/google/android/libraries/search/p6glow/ResponsiveUserInputAnimator"

    const-string v12, "start"

    invoke-interface {v3, v11, v12, v5, v15}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v3

    check-cast v3, Lxhd;

    const-string v5, "latestAudioLevel=%d"

    invoke-virtual {v1}, Lvhk;->b()I

    move-result v11

    invoke-interface {v3, v5, v11}, Lxhd;->u(Ljava/lang/String;I)V

    iget-object v5, v1, Lvhk;->d:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 18
    invoke-virtual {v5, v6}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->setAlpha(F)V

    .line 19
    invoke-virtual {v5, v9}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->q(Z)V

    iput-boolean v10, v5, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->e:Z

    .line 20
    invoke-static {v5}, Lvhp;->c(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;)Lmnd;

    move-result-object v3

    new-instance v11, Lsl;

    invoke-direct {v11, v3, v4}, Lsl;-><init>(Ljava/lang/Object;[B)V

    invoke-virtual {v11}, Lsl;->o()Lnyp;

    move-result-object v11

    .line 21
    invoke-virtual {v5}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v3

    .line 22
    new-array v12, v8, [[F

    .line 23
    aput-object v3, v12, v10

    aput-object v3, v12, v9

    .line 24
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v3

    invoke-static {v3, v3}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v3

    new-instance v9, Lpqu;

    invoke-direct {v9, v3}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 25
    invoke-static {v12}, Lvhp;->d([[F)Lmnj;

    move-result-object v3

    iput-object v3, v9, Lpqu;->b:Ljava/lang/Object;

    sget-object v3, Lvhk;->b:Landroid/view/animation/DecelerateInterpolator;

    .line 26
    invoke-virtual {v9, v3}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 27
    invoke-virtual {v11, v9}, Lnyp;->v(Lpqu;)V

    .line 28
    invoke-virtual {v1}, Lvhk;->a()F

    move-result v3

    const/high16 v9, 0x428c0000    # 70.0f

    cmpl-float v3, v3, v9

    if-lez v3, :cond_9

    move v3, v9

    goto :goto_0

    .line 29
    :cond_9
    invoke-virtual {v1}, Lvhk;->a()F

    move-result v3

    .line 30
    :goto_0
    iget v12, v1, Lvhk;->f:F

    iget v12, v1, Lvhk;->e:F

    .line 31
    sget-object v12, Lvha;->a:Landroid/view/animation/PathInterpolator;

    div-float v12, v3, v9

    sget-object v15, Lvha;->e:Landroid/view/animation/PathInterpolator;

    invoke-virtual {v15, v12}, Landroid/view/animation/PathInterpolator;->getInterpolation(F)F

    move-result v15

    const v18, 0x4131c71c

    mul-float v15, v15, v18

    add-float v15, v15, p1

    cmpg-float v3, v3, v9

    if-nez v3, :cond_b

    .line 32
    invoke-virtual {v5, v10}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->q(Z)V

    :goto_1
    if-ge v10, v14, :cond_a

    iget-object v3, v1, Lvhk;->h:[F

    aput v6, v3, v10

    add-int/lit8 v10, v10, 0x1

    goto :goto_1

    :cond_a
    new-instance v3, Lvhg;

    invoke-direct {v3, v8}, Lvhg;-><init>(I)V

    goto/16 :goto_6

    .line 33
    :cond_b
    iget v3, v1, Lvhk;->j:I

    iget-object v8, v1, Lvhk;->g:Ljava/util/Random;

    .line 34
    invoke-virtual {v8}, Ljava/util/Random;->nextInt()I

    move-result v9

    rem-int/2addr v9, v14

    xor-int/lit8 v18, v9, 0x4

    move/from16 v19, v10

    neg-int v10, v9

    or-int/2addr v10, v9

    and-int v18, v18, v10

    shr-int/lit8 v18, v18, 0x1f

    and-int/lit8 v18, v18, 0x4

    add-int v9, v9, v18

    :goto_2
    iget v10, v1, Lvhk;->j:I

    if-eq v9, v10, :cond_11

    sub-int v10, v9, v10

    .line 35
    invoke-static {v10}, Ljava/lang/Math;->abs(I)I

    move-result v10

    if-eq v10, v7, :cond_11

    .line 36
    iput v9, v1, Lvhk;->j:I

    move/from16 v10, v19

    :goto_3
    if-ge v10, v14, :cond_d

    iget-object v7, v1, Lvhk;->h:[F

    if-ne v10, v9, :cond_c

    .line 37
    invoke-virtual {v1}, Lvhk;->b()I

    move-result v8

    int-to-float v8, v8

    const/high16 v18, 0x42c80000    # 100.0f

    div-float v8, v8, v18

    const/high16 v18, 0x40e00000    # 7.0f

    mul-float v8, v8, v18

    add-float v8, v8, v16

    goto :goto_4

    :cond_c
    move v8, v6

    .line 38
    :goto_4
    aput v8, v7, v10

    add-int/lit8 v10, v10, 0x1

    goto :goto_3

    .line 39
    :cond_d
    invoke-virtual {v5}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->l()F

    move-result v7

    cmpl-float v7, v7, v17

    if-lez v7, :cond_e

    .line 40
    invoke-virtual {v5}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->l()F

    move-result v3

    goto :goto_5

    .line 41
    :cond_e
    invoke-virtual {v5, v3}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->b(I)F

    move-result v3

    .line 42
    :goto_5
    invoke-virtual {v5, v9}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->b(I)F

    move-result v7

    new-instance v8, Lvhe;

    const/4 v9, 0x6

    invoke-direct {v8, v1, v9}, Lvhe;-><init>(Ljava/lang/Object;I)V

    new-instance v9, Lsl;

    invoke-direct {v9, v8, v4}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 43
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v8

    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v10

    invoke-static {v8, v10}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v14

    new-instance v6, Lpqu;

    invoke-direct {v6, v14}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 44
    invoke-virtual {v5}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v14

    invoke-static {v14, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v14}, Lvha;->b(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v14

    invoke-virtual {v6, v14}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    new-instance v14, Lmnl;

    invoke-direct {v14, v3, v7}, Lmnl;-><init>(FF)V

    iput-object v14, v6, Lpqu;->b:Ljava/lang/Object;

    .line 45
    invoke-virtual {v9, v6}, Lsl;->n(Lpqu;)Lmnd;

    move-result-object v3

    new-instance v6, Lvhe;

    const/16 v7, 0x8

    invoke-direct {v6, v1, v7}, Lvhe;-><init>(Ljava/lang/Object;I)V

    new-instance v7, Lsl;

    invoke-direct {v7, v6, v4}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 46
    invoke-virtual {v7}, Lsl;->o()Lnyp;

    move-result-object v6

    .line 47
    invoke-static/range {p2 .. p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v7

    invoke-static {v8, v7}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v8

    new-instance v9, Lpqu;

    invoke-direct {v9, v8}, Lpqu;-><init>(Ljava/lang/Object;)V

    sget-object v8, Lvha;->h:Landroid/view/animation/PathInterpolator;

    .line 48
    invoke-virtual {v9, v8}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    new-instance v8, Lmnl;

    const/high16 v4, -0x3ee00000    # -10.0f

    const/high16 v14, 0x41200000    # 10.0f

    invoke-direct {v8, v14, v4}, Lmnl;-><init>(FF)V

    iput-object v8, v9, Lpqu;->b:Ljava/lang/Object;

    .line 49
    invoke-virtual {v6, v9}, Lnyp;->v(Lpqu;)V

    .line 50
    invoke-static {v7, v10}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v7

    new-instance v8, Lpqu;

    invoke-direct {v8, v7}, Lpqu;-><init>(Ljava/lang/Object;)V

    sget-object v7, Lvha;->g:Landroid/view/animation/PathInterpolator;

    .line 51
    invoke-virtual {v8, v7}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    new-instance v7, Lmnl;

    invoke-direct {v7, v4, v14}, Lmnl;-><init>(FF)V

    iput-object v7, v8, Lpqu;->b:Ljava/lang/Object;

    .line 52
    invoke-virtual {v6, v8}, Lnyp;->v(Lpqu;)V

    .line 53
    invoke-virtual {v6}, Lnyp;->i()Lmnd;

    move-result-object v4

    .line 54
    invoke-static {v3, v4}, Lkwf;->i(Lmnd;Lmnd;)Lmnd;

    move-result-object v3

    .line 55
    :goto_6
    iget-object v4, v1, Lvhk;->h:[F

    .line 56
    invoke-static {v15, v15, v4}, Lvhp;->e(FF[F)[F

    move-result-object v4

    iget v6, v1, Lvhk;->l:F

    cmpg-float v6, v15, v6

    const-string v7, "context"

    const-string v8, "<this>"

    if-gez v6, :cond_f

    iget-object v6, v1, Lvhk;->m:[F

    .line 57
    invoke-virtual {v5}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v5

    invoke-static {v5, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 58
    invoke-static {v5, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 59
    :try_start_0
    invoke-static {v5}, Lrfl;->J(Landroid/content/Context;)V

    .line 60
    invoke-static {v5, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const v7, 0x7f040845

    .line 61
    invoke-static {v5, v7}, Lmpe;->a(Landroid/content/Context;I)Landroid/view/animation/Interpolator;

    move-result-object v5
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_7

    .line 62
    :catch_0
    new-instance v5, Landroid/view/animation/PathInterpolator;

    move/from16 v7, v17

    const/high16 v8, 0x3f800000    # 1.0f

    .line 63
    invoke-direct {v5, v7, v7, v7, v8}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 64
    :goto_7
    invoke-virtual {v1, v6, v4, v5}, Lvhk;->d([F[FLandroid/view/animation/Interpolator;)Lpqu;

    move-result-object v5

    .line 65
    invoke-virtual {v11, v5}, Lnyp;->v(Lpqu;)V

    goto :goto_9

    .line 66
    :cond_f
    iget-object v5, v1, Lvhk;->m:[F

    iget-object v6, v1, Lvhk;->d:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 67
    invoke-virtual {v6}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v6

    invoke-static {v6, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    invoke-static {v6, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 69
    :try_start_1
    invoke-static {v6}, Lrfl;->J(Landroid/content/Context;)V

    .line 70
    invoke-static {v6, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const v7, 0x7f040844

    .line 71
    invoke-static {v6, v7}, Lmpe;->a(Landroid/content/Context;I)Landroid/view/animation/Interpolator;

    move-result-object v6
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_8

    .line 72
    :catch_1
    new-instance v6, Landroid/view/animation/PathInterpolator;

    const v7, 0x3e99999a    # 0.3f

    const/4 v8, 0x0

    const/high16 v9, 0x3f800000    # 1.0f

    .line 73
    invoke-direct {v6, v7, v8, v9, v9}, Landroid/view/animation/PathInterpolator;-><init>(FFFF)V

    .line 74
    :goto_8
    invoke-virtual {v1, v5, v4, v6}, Lvhk;->d([F[FLandroid/view/animation/Interpolator;)Lpqu;

    move-result-object v5

    .line 75
    invoke-virtual {v11, v5}, Lnyp;->v(Lpqu;)V

    .line 76
    :goto_9
    iput v15, v1, Lvhk;->l:F

    iput-object v4, v1, Lvhk;->m:[F

    iget-object v4, v1, Lvhk;->d:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 77
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->m()F

    move-result v5

    iget v6, v4, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->b:F

    cmpg-float v5, v5, v6

    if-gez v5, :cond_10

    .line 78
    invoke-virtual {v11}, Lnyp;->i()Lmnd;

    move-result-object v5

    new-instance v6, Lvhe;

    const/4 v7, 0x7

    invoke-direct {v6, v1, v7}, Lvhe;-><init>(Ljava/lang/Object;I)V

    new-instance v7, Lsl;

    const/4 v8, 0x0

    invoke-direct {v7, v6, v8}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 79
    invoke-virtual {v7}, Lsl;->o()Lnyp;

    move-result-object v6

    const/16 v17, 0x0

    .line 80
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v7

    const/high16 v18, 0x3f800000    # 1.0f

    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v8

    invoke-static {v7, v8}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v7

    new-instance v8, Lpqu;

    invoke-direct {v8, v7}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 81
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v7

    invoke-static {v7, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v7}, Lvha;->a(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v7

    invoke-virtual {v8, v7}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 82
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->m()F

    move-result v7

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->k()F

    move-result v4

    new-instance v9, Lmnl;

    invoke-direct {v9, v7, v4}, Lmnl;-><init>(FF)V

    iput-object v9, v8, Lpqu;->b:Ljava/lang/Object;

    .line 83
    invoke-virtual {v6, v8}, Lnyp;->v(Lpqu;)V

    .line 84
    invoke-virtual {v6}, Lnyp;->i()Lmnd;

    move-result-object v4

    .line 85
    invoke-static {v5, v4, v3}, Lkwf;->j(Lmnd;Lmnd;Lmnd;)Lmnd;

    move-result-object v3

    goto :goto_a

    .line 86
    :cond_10
    invoke-virtual {v11}, Lnyp;->i()Lmnd;

    move-result-object v4

    invoke-static {v4, v3}, Lkwf;->i(Lmnd;Lmnd;)Lmnd;

    move-result-object v3

    .line 87
    :goto_a
    iget-object v1, v1, Lvhk;->n:Lkwf;

    new-instance v4, Lpqu;

    .line 88
    invoke-direct {v4, v1, v3}, Lpqu;-><init>(Lkwf;Lmnd;)V

    new-instance v1, Lutr;

    const/16 v3, 0x10

    invoke-direct {v1, v2, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    iput-object v1, v4, Lpqu;->b:Ljava/lang/Object;

    .line 89
    invoke-virtual {v4}, Lpqu;->u()Lmnh;

    move-result-object v1

    const/high16 v2, 0x42480000    # 50.0f

    mul-float/2addr v12, v2

    const/high16 v2, 0x43480000    # 200.0f

    add-float/2addr v12, v2

    float-to-long v2, v12

    .line 90
    invoke-static {v2, v3}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    move-result-object v2

    const/high16 v8, 0x3f800000    # 1.0f

    .line 91
    invoke-virtual {v1, v8, v2}, Lmnh;->b(FLj$/time/Duration;)V

    goto/16 :goto_f

    .line 92
    :cond_11
    invoke-virtual {v8}, Ljava/util/Random;->nextInt()I

    move-result v4

    rem-int/2addr v4, v14

    xor-int/lit8 v6, v4, 0x4

    neg-int v9, v4

    or-int/2addr v9, v4

    and-int/2addr v6, v9

    shr-int/lit8 v6, v6, 0x1f

    and-int/2addr v6, v14

    add-int v9, v4, v6

    const/4 v4, 0x0

    const/high16 v6, 0x3f800000    # 1.0f

    const/16 v17, 0x0

    goto/16 :goto_2

    :cond_12
    move/from16 v19, v10

    const p1, 0x415e38e4

    .line 93
    iget-object v1, v0, Lvgw;->o:Lvhm;

    iget-object v4, v1, Lvhm;->d:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    const/high16 v5, 0x3f800000    # 1.0f

    .line 94
    invoke-virtual {v4, v5}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->setAlpha(F)V

    .line 95
    invoke-virtual {v4, v9}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->q(Z)V

    iput-boolean v9, v4, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->e:Z

    iget-object v5, v1, Lvhm;->f:Ljava/util/Random;

    .line 96
    invoke-virtual {v5}, Ljava/util/Random;->nextInt()I

    move-result v6

    invoke-static {v6}, Ljava/lang/Math;->abs(I)I

    move-result v6

    rem-int/2addr v6, v7

    .line 97
    invoke-static {v4}, Lvhp;->c(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;)Lmnd;

    move-result-object v10

    new-instance v11, Lsl;

    const/4 v12, 0x0

    invoke-direct {v11, v10, v12}, Lsl;-><init>(Ljava/lang/Object;[B)V

    invoke-virtual {v11}, Lsl;->o()Lnyp;

    move-result-object v10

    .line 98
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v4

    const/16 v17, 0x0

    .line 99
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v11

    invoke-static {v11, v11}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v11

    new-instance v12, Lpqu;

    invoke-direct {v12, v11}, Lpqu;-><init>(Ljava/lang/Object;)V

    new-array v11, v8, [[F

    aput-object v4, v11, v19

    aput-object v4, v11, v9

    .line 100
    invoke-static {v11}, Lvhp;->d([[F)Lmnj;

    move-result-object v11

    iput-object v11, v12, Lpqu;->b:Ljava/lang/Object;

    sget-object v11, Lvhm;->a:Landroid/view/animation/DecelerateInterpolator;

    .line 101
    invoke-virtual {v12, v11}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 102
    invoke-virtual {v10, v12}, Lnyp;->v(Lpqu;)V

    move/from16 v12, v19

    :goto_b
    add-int/lit8 v13, v6, 0x1

    if-ge v12, v13, :cond_15

    .line 103
    invoke-virtual {v5}, Ljava/util/Random;->nextInt()I

    move-result v13

    rem-int/2addr v13, v14

    xor-int/lit8 v15, v13, 0x4

    move/from16 v20, v8

    neg-int v8, v13

    or-int/2addr v8, v13

    and-int/2addr v15, v8

    shr-int/lit8 v15, v15, 0x1f

    and-int/2addr v15, v14

    move/from16 v8, v19

    :goto_c
    if-ge v8, v14, :cond_14

    add-int v14, v13, v15

    move/from16 v21, v9

    iget-object v9, v1, Lvhm;->g:[F

    if-ne v8, v14, :cond_13

    const/high16 v14, 0x40400000    # 3.0f

    goto :goto_d

    :cond_13
    const/high16 v14, 0x3f800000    # 1.0f

    :goto_d
    aput v14, v9, v8

    add-int/lit8 v8, v8, 0x1

    move/from16 v9, v21

    const/4 v14, 0x4

    goto :goto_c

    :cond_14
    move/from16 v21, v9

    iget v8, v1, Lvhm;->e:F

    iget-object v8, v1, Lvhm;->g:[F

    move/from16 v9, p1

    .line 104
    invoke-static {v9, v9, v8}, Lvhp;->e(FF[F)[F

    move-result-object v8

    .line 105
    new-array v13, v7, [[F

    .line 106
    aput-object v8, v13, v21

    int-to-float v8, v12

    const/high16 v18, 0x3f800000    # 1.0f

    add-float v14, v8, v18

    .line 107
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v8

    invoke-static {v14}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v14

    invoke-static {v8, v14}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v8

    new-instance v14, Lpqu;

    invoke-direct {v14, v8}, Lpqu;-><init>(Ljava/lang/Object;)V

    iget-object v8, v1, Lvhm;->h:[F

    aput-object v4, v13, v19

    aput-object v8, v13, v20

    .line 108
    invoke-static {v13}, Lvhp;->d([[F)Lmnj;

    move-result-object v4

    iput-object v4, v14, Lpqu;->b:Ljava/lang/Object;

    .line 109
    invoke-virtual {v14, v11}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 110
    invoke-virtual {v10, v14}, Lnyp;->v(Lpqu;)V

    add-int/lit8 v12, v12, 0x1

    move-object v4, v8

    move/from16 v8, v20

    move/from16 v9, v21

    const/4 v14, 0x4

    goto :goto_b

    :cond_15
    iget-object v1, v1, Lvhm;->i:Lkwf;

    .line 111
    invoke-virtual {v10}, Lnyp;->i()Lmnd;

    move-result-object v4

    new-instance v5, Lpqu;

    .line 112
    invoke-direct {v5, v1, v4}, Lpqu;-><init>(Lkwf;Lmnd;)V

    new-instance v1, Lutr;

    invoke-direct {v1, v2, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    iput-object v1, v5, Lpqu;->b:Ljava/lang/Object;

    .line 113
    invoke-virtual {v5}, Lpqu;->u()Lmnh;

    move-result-object v1

    sget-object v2, Lvhm;->b:Lj$/time/Duration;

    int-to-long v3, v13

    .line 114
    invoke-virtual {v2, v3, v4}, Lj$/time/Duration;->multipliedBy(J)Lj$/time/Duration;

    move-result-object v2

    sget-object v3, Lvhm;->c:Lj$/time/Duration;

    invoke-virtual {v2, v3}, Lj$/time/Duration;->plus(Lj$/time/Duration;)Lj$/time/Duration;

    move-result-object v2

    int-to-float v3, v13

    .line 115
    invoke-virtual {v1, v3, v2}, Lmnh;->b(FLj$/time/Duration;)V

    goto/16 :goto_f

    :cond_16
    move/from16 v20, v8

    move/from16 v21, v9

    move/from16 v19, v10

    .line 116
    iget-object v3, v0, Lvgw;->m:Lvhh;

    const-string v4, "previousState"

    .line 117
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    iget-object v4, v3, Lvhh;->e:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    const/high16 v8, 0x3f800000    # 1.0f

    .line 118
    invoke-virtual {v4, v8}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->setAlpha(F)V

    move/from16 v5, v19

    .line 119
    invoke-virtual {v4, v5}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->q(Z)V

    .line 120
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->x()Z

    move-result v6

    if-eqz v6, :cond_17

    const/4 v8, 0x0

    .line 121
    invoke-virtual {v4, v8}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->u(F)V

    iput-boolean v5, v4, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->e:Z

    move/from16 v5, v21

    goto :goto_e

    :cond_17
    move/from16 v5, v21

    .line 122
    iput-boolean v5, v4, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->e:Z

    .line 123
    :goto_e
    invoke-virtual {v1}, Lvgu;->ordinal()I

    move-result v1

    const v6, 0x41f00001    # 30.000002f

    if-eqz v1, :cond_1c

    if-eq v1, v5, :cond_1a

    move/from16 v5, v20

    if-eq v1, v5, :cond_19

    if-ne v1, v7, :cond_18

    .line 124
    iget-object v1, v3, Lvhh;->g:Lkwf;

    new-instance v2, Lvhg;

    const/4 v7, 0x0

    invoke-direct {v2, v7}, Lvhg;-><init>(I)V

    .line 125
    invoke-virtual {v1, v2}, Lkwf;->g(Lmnd;)Lmnh;

    move-result-object v1

    goto/16 :goto_f

    .line 126
    :cond_18
    new-instance v0, Lacti;

    .line 127
    invoke-direct {v0}, Lacti;-><init>()V

    throw v0

    :cond_19
    const/4 v7, 0x0

    .line 128
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v1

    .line 129
    new-array v5, v5, [[F

    .line 130
    aput-object v1, v5, v7

    iget v1, v3, Lvhh;->f:F

    .line 131
    invoke-static {v6}, Lvhp;->f(F)[F

    move-result-object v1

    const/16 v21, 0x1

    aput-object v1, v5, v21

    .line 132
    invoke-static {v4}, Lvhp;->c(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;)Lmnd;

    move-result-object v1

    new-instance v6, Lsl;

    const/4 v8, 0x0

    invoke-direct {v6, v1, v8}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 133
    invoke-virtual {v6}, Lsl;->o()Lnyp;

    move-result-object v1

    const/16 v17, 0x0

    .line 134
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v6

    const/high16 v18, 0x3f800000    # 1.0f

    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v7

    invoke-static {v6, v7}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v6

    new-instance v7, Lpqu;

    invoke-direct {v7, v6}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 135
    invoke-static {v5}, Lvhp;->d([[F)Lmnj;

    move-result-object v5

    iput-object v5, v7, Lpqu;->b:Ljava/lang/Object;

    .line 136
    sget-object v5, Lvha;->a:Landroid/view/animation/PathInterpolator;

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v4

    invoke-static {v4, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v4}, Lvha;->c(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v4

    invoke-virtual {v7, v4}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 137
    invoke-virtual {v1, v7}, Lnyp;->v(Lpqu;)V

    iget-object v3, v3, Lvhh;->g:Lkwf;

    .line 138
    invoke-virtual {v1}, Lnyp;->i()Lmnd;

    move-result-object v1

    new-instance v4, Lpqu;

    .line 139
    invoke-direct {v4, v3, v1}, Lpqu;-><init>(Lkwf;Lmnd;)V

    new-instance v1, Lutr;

    const/16 v3, 0xc

    invoke-direct {v1, v2, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    iput-object v1, v4, Lpqu;->b:Ljava/lang/Object;

    .line 140
    invoke-virtual {v4}, Lpqu;->u()Lmnh;

    move-result-object v1

    sget-object v2, Lvhh;->a:Lj$/time/Duration;

    const/high16 v8, 0x3f800000    # 1.0f

    .line 141
    invoke-virtual {v1, v8, v2}, Lmnh;->b(FLj$/time/Duration;)V

    goto/16 :goto_f

    .line 142
    :cond_1a
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->x()Z

    move-result v1

    if-eqz v1, :cond_1b

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->n()Lvgx;

    move-result-object v1

    sget-object v5, Lvgx;->a:Lvgx;

    if-ne v1, v5, :cond_1b

    new-instance v1, Lvhe;

    invoke-direct {v1, v3, v7}, Lvhe;-><init>(Ljava/lang/Object;I)V

    new-instance v5, Lsl;

    const/4 v8, 0x0

    invoke-direct {v5, v1, v8}, Lsl;-><init>(Ljava/lang/Object;[B)V

    const/16 v17, 0x0

    .line 143
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v1

    const/high16 v18, 0x3f800000    # 1.0f

    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v6

    invoke-static {v1, v6}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v8

    new-instance v9, Lpqu;

    invoke-direct {v9, v8}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 144
    sget-object v8, Lvha;->a:Landroid/view/animation/PathInterpolator;

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v8

    invoke-static {v8, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v8}, Lvha;->b(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v8

    invoke-virtual {v9, v8}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 145
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v8

    const/16 v19, 0x0

    aget v8, v8, v19

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v10

    const/16 v21, 0x1

    aget v10, v10, v21

    add-float/2addr v8, v10

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->j()F

    move-result v10

    mul-float/2addr v8, v10

    .line 146
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v10

    aget v10, v10, v19

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v11

    aget v11, v11, v21

    add-float/2addr v10, v11

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v11

    const/16 v20, 0x2

    aget v11, v11, v20

    add-float/2addr v10, v11

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v11

    aget v7, v11, v7

    add-float/2addr v10, v7

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->j()F

    move-result v7

    mul-float/2addr v10, v7

    new-instance v7, Lmnl;

    invoke-direct {v7, v8, v10}, Lmnl;-><init>(FF)V

    iput-object v7, v9, Lpqu;->b:Ljava/lang/Object;

    .line 147
    invoke-virtual {v5, v9}, Lsl;->n(Lpqu;)Lmnd;

    move-result-object v5

    new-instance v7, Lvhe;

    const/4 v8, 0x4

    invoke-direct {v7, v3, v8}, Lvhe;-><init>(Ljava/lang/Object;I)V

    new-instance v8, Lsl;

    const/4 v12, 0x0

    invoke-direct {v8, v7, v12}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 148
    invoke-virtual {v8}, Lsl;->o()Lnyp;

    move-result-object v7

    const v8, 0x3ecccccd    # 0.4f

    .line 149
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v8

    invoke-static {v1, v8}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v9

    new-instance v10, Lpqu;

    invoke-direct {v10, v9}, Lpqu;-><init>(Ljava/lang/Object;)V

    sget-object v9, Lvha;->h:Landroid/view/animation/PathInterpolator;

    .line 150
    invoke-virtual {v10, v9}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    new-instance v11, Lmnl;

    const/high16 v12, -0x3ee00000    # -10.0f

    const/high16 v14, 0x41200000    # 10.0f

    invoke-direct {v11, v12, v14}, Lmnl;-><init>(FF)V

    iput-object v11, v10, Lpqu;->b:Ljava/lang/Object;

    .line 151
    invoke-virtual {v7, v10}, Lnyp;->v(Lpqu;)V

    const v10, 0x3f19999a    # 0.6f

    .line 152
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v10

    invoke-static {v8, v10}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v8

    new-instance v11, Lpqu;

    invoke-direct {v11, v8}, Lpqu;-><init>(Ljava/lang/Object;)V

    sget-object v8, Lvha;->g:Landroid/view/animation/PathInterpolator;

    .line 153
    invoke-virtual {v11, v8}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    new-instance v15, Lmnl;

    invoke-direct {v15, v14, v12}, Lmnl;-><init>(FF)V

    iput-object v15, v11, Lpqu;->b:Ljava/lang/Object;

    .line 154
    invoke-virtual {v7, v11}, Lnyp;->v(Lpqu;)V

    const v11, 0x3f4ccccd    # 0.8f

    .line 155
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v11

    invoke-static {v10, v11}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v10

    new-instance v15, Lpqu;

    invoke-direct {v15, v10}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 156
    invoke-virtual {v15, v9}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    new-instance v9, Lmnl;

    invoke-direct {v9, v12, v14}, Lmnl;-><init>(FF)V

    iput-object v9, v15, Lpqu;->b:Ljava/lang/Object;

    .line 157
    invoke-virtual {v7, v15}, Lnyp;->v(Lpqu;)V

    .line 158
    invoke-static {v11, v6}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v9

    new-instance v10, Lpqu;

    invoke-direct {v10, v9}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 159
    invoke-virtual {v10, v8}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    new-instance v8, Lmnl;

    invoke-direct {v8, v14, v12}, Lmnl;-><init>(FF)V

    iput-object v8, v10, Lpqu;->b:Ljava/lang/Object;

    .line 160
    invoke-virtual {v7, v10}, Lnyp;->v(Lpqu;)V

    .line 161
    invoke-virtual {v7}, Lnyp;->i()Lmnd;

    move-result-object v7

    new-instance v8, Lvhe;

    const/4 v9, 0x5

    invoke-direct {v8, v3, v9}, Lvhe;-><init>(Ljava/lang/Object;I)V

    new-instance v9, Lsl;

    const/4 v12, 0x0

    invoke-direct {v9, v8, v12}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 162
    invoke-virtual {v9}, Lsl;->o()Lnyp;

    move-result-object v8

    .line 163
    invoke-static/range {p2 .. p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v9

    invoke-static {v1, v9}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v1

    new-instance v10, Lpqu;

    invoke-direct {v10, v1}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 164
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v1}, Lvha;->a(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v1

    invoke-virtual {v10, v1}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 165
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->k()F

    move-result v1

    new-instance v11, Lmnl;

    const/4 v12, 0x0

    invoke-direct {v11, v12, v1}, Lmnl;-><init>(FF)V

    iput-object v11, v10, Lpqu;->b:Ljava/lang/Object;

    .line 166
    invoke-virtual {v8, v10}, Lnyp;->v(Lpqu;)V

    .line 167
    invoke-static {v9, v6}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v1

    new-instance v6, Lpqu;

    invoke-direct {v6, v1}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 168
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v1}, Lvha;->a(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v1

    invoke-virtual {v6, v1}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 169
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->k()F

    move-result v1

    new-instance v4, Lmnl;

    const/4 v12, 0x0

    invoke-direct {v4, v1, v12}, Lmnl;-><init>(FF)V

    iput-object v4, v6, Lpqu;->b:Ljava/lang/Object;

    .line 170
    invoke-virtual {v8, v6}, Lnyp;->v(Lpqu;)V

    .line 171
    invoke-virtual {v8}, Lnyp;->i()Lmnd;

    move-result-object v1

    iget-object v3, v3, Lvhh;->g:Lkwf;

    .line 172
    invoke-static {v5, v7, v1}, Lkwf;->j(Lmnd;Lmnd;Lmnd;)Lmnd;

    move-result-object v1

    new-instance v4, Lpqu;

    .line 173
    invoke-direct {v4, v3, v1}, Lpqu;-><init>(Lkwf;Lmnd;)V

    new-instance v1, Lutr;

    const/16 v3, 0xd

    invoke-direct {v1, v2, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    iput-object v1, v4, Lpqu;->b:Ljava/lang/Object;

    .line 174
    invoke-virtual {v4}, Lpqu;->u()Lmnh;

    move-result-object v1

    const v2, 0x403147ae    # 2.77f

    sget-object v3, Lvhh;->d:Lj$/time/Duration;

    const/4 v8, 0x0

    .line 175
    invoke-virtual {v1, v8, v2, v3}, Lmnh;->a(FFLj$/time/Duration;)V

    goto/16 :goto_f

    .line 176
    :cond_1b
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v1

    const/4 v5, 0x2

    .line 177
    new-array v7, v5, [[F

    const/16 v19, 0x0

    .line 178
    aput-object v1, v7, v19

    iget v1, v3, Lvhh;->f:F

    const v1, 0x41c00001    # 24.000002f

    .line 179
    invoke-static {v1}, Lvhp;->f(F)[F

    move-result-object v1

    .line 180
    invoke-static {v6}, Lvhp;->f(F)[F

    move-result-object v6

    .line 181
    new-array v5, v5, [[F

    const/16 v21, 0x1

    .line 182
    aput-object v6, v5, v21

    .line 183
    invoke-static {v4}, Lvhp;->c(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;)Lmnd;

    move-result-object v6

    new-instance v8, Lsl;

    const/4 v12, 0x0

    invoke-direct {v8, v6, v12}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 184
    invoke-virtual {v8}, Lsl;->o()Lnyp;

    move-result-object v6

    const/16 v17, 0x0

    .line 185
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v8

    const/high16 v18, 0x3f800000    # 1.0f

    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v9

    invoke-static {v8, v9}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v8

    new-instance v10, Lpqu;

    invoke-direct {v10, v8}, Lpqu;-><init>(Ljava/lang/Object;)V

    aput-object v1, v7, v21

    const/16 v19, 0x0

    .line 186
    aput-object v1, v5, v19

    .line 187
    invoke-static {v7}, Lvhp;->d([[F)Lmnj;

    move-result-object v1

    iput-object v1, v10, Lpqu;->b:Ljava/lang/Object;

    .line 188
    sget-object v1, Lvha;->a:Landroid/view/animation/PathInterpolator;

    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v1}, Lvha;->c(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v1

    invoke-virtual {v10, v1}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 189
    invoke-virtual {v6, v10}, Lnyp;->v(Lpqu;)V

    .line 190
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v1

    invoke-static {v9, v1}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v1

    new-instance v7, Lpqu;

    invoke-direct {v7, v1}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 191
    invoke-static {v5}, Lvhp;->d([[F)Lmnj;

    move-result-object v1

    iput-object v1, v7, Lpqu;->b:Ljava/lang/Object;

    .line 192
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v1}, Lvha;->c(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v1

    invoke-virtual {v7, v1}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 193
    invoke-virtual {v6, v7}, Lnyp;->v(Lpqu;)V

    iget-object v1, v3, Lvhh;->g:Lkwf;

    .line 194
    invoke-virtual {v6}, Lnyp;->i()Lmnd;

    move-result-object v3

    new-instance v4, Lpqu;

    .line 195
    invoke-direct {v4, v1, v3}, Lpqu;-><init>(Lkwf;Lmnd;)V

    new-instance v1, Lutr;

    const/16 v3, 0xf

    invoke-direct {v1, v2, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    iput-object v1, v4, Lpqu;->b:Ljava/lang/Object;

    .line 196
    invoke-virtual {v4}, Lpqu;->u()Lmnh;

    move-result-object v1

    sget-object v2, Lvhh;->c:Lj$/time/Duration;

    move/from16 v3, v16

    .line 197
    invoke-virtual {v1, v3, v2}, Lmnh;->b(FLj$/time/Duration;)V

    goto/16 :goto_f

    .line 198
    :cond_1c
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    move-result-object v1

    const/4 v5, 0x2

    .line 199
    new-array v7, v5, [[F

    const/16 v19, 0x0

    .line 200
    aput-object v1, v7, v19

    iget v1, v3, Lvhh;->f:F

    const v1, 0x41d33334    # 26.400002f

    .line 201
    invoke-static {v1}, Lvhp;->f(F)[F

    move-result-object v1

    .line 202
    invoke-static {v6}, Lvhp;->f(F)[F

    move-result-object v6

    .line 203
    new-array v8, v5, [[F

    const/16 v21, 0x1

    .line 204
    aput-object v6, v8, v21

    .line 205
    invoke-static {v4}, Lvhp;->c(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;)Lmnd;

    move-result-object v5

    new-instance v6, Lsl;

    const/4 v12, 0x0

    invoke-direct {v6, v5, v12}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 206
    invoke-virtual {v6}, Lsl;->o()Lnyp;

    move-result-object v5

    const/16 v17, 0x0

    .line 207
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v6

    const v9, 0x3e6b851f    # 0.23f

    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v9

    invoke-static {v6, v9}, Lxdz;->b(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v6

    new-instance v10, Lpqu;

    invoke-direct {v10, v6}, Lpqu;-><init>(Ljava/lang/Object;)V

    aput-object v1, v7, v21

    .line 208
    invoke-static {v7}, Lvhp;->d([[F)Lmnj;

    move-result-object v6

    iput-object v6, v10, Lpqu;->b:Ljava/lang/Object;

    .line 209
    sget-object v6, Lvha;->a:Landroid/view/animation/PathInterpolator;

    sget-object v6, Lvha;->a:Landroid/view/animation/PathInterpolator;

    invoke-virtual {v10, v6}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 210
    invoke-virtual {v5, v10}, Lnyp;->v(Lpqu;)V

    const v6, 0x3ee147ae    # 0.44f

    .line 211
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v6

    invoke-static {v9, v6}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v7

    new-instance v9, Lpqu;

    invoke-direct {v9, v7}, Lpqu;-><init>(Ljava/lang/Object;)V

    const/4 v7, 0x2

    new-array v7, v7, [[F

    const/16 v19, 0x0

    aput-object v1, v7, v19

    const/16 v21, 0x1

    aput-object v1, v7, v21

    .line 212
    aput-object v1, v8, v19

    .line 213
    invoke-static {v7}, Lvhp;->d([[F)Lmnj;

    move-result-object v1

    iput-object v1, v9, Lpqu;->b:Ljava/lang/Object;

    .line 214
    invoke-virtual {v4}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-static {v1, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v1}, Lvha;->c(Landroid/content/Context;)Landroid/view/animation/Interpolator;

    move-result-object v1

    invoke-virtual {v9, v1}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 215
    invoke-virtual {v5, v9}, Lnyp;->v(Lpqu;)V

    const/high16 v18, 0x3f800000    # 1.0f

    .line 216
    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v1

    invoke-static {v6, v1}, Lxdz;->e(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    move-result-object v1

    new-instance v4, Lpqu;

    invoke-direct {v4, v1}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 217
    invoke-static {v8}, Lvhp;->d([[F)Lmnj;

    move-result-object v1

    iput-object v1, v4, Lpqu;->b:Ljava/lang/Object;

    sget-object v1, Lvha;->b:Landroid/view/animation/PathInterpolator;

    .line 218
    invoke-virtual {v4, v1}, Lpqu;->o(Landroid/view/animation/Interpolator;)V

    .line 219
    invoke-virtual {v5, v4}, Lnyp;->v(Lpqu;)V

    iget-object v1, v3, Lvhh;->g:Lkwf;

    .line 220
    invoke-virtual {v5}, Lnyp;->i()Lmnd;

    move-result-object v3

    new-instance v4, Lpqu;

    .line 221
    invoke-direct {v4, v1, v3}, Lpqu;-><init>(Lkwf;Lmnd;)V

    new-instance v1, Lutr;

    const/16 v3, 0xe

    invoke-direct {v1, v2, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    iput-object v1, v4, Lpqu;->b:Ljava/lang/Object;

    .line 222
    invoke-virtual {v4}, Lpqu;->u()Lmnh;

    move-result-object v1

    sget-object v2, Lvhh;->b:Lj$/time/Duration;

    const/high16 v8, 0x3f800000    # 1.0f

    .line 223
    invoke-virtual {v1, v8, v2}, Lmnh;->b(FLj$/time/Duration;)V

    goto :goto_f

    .line 224
    :cond_1d
    iget-object v2, v0, Lvgw;->l:Lvhf;

    iget-object v3, v0, Lvgw;->j:Lvgt;

    new-instance v4, Lrkh;

    const/4 v5, 0x2

    const/4 v12, 0x0

    invoke-direct {v4, v3, v5, v12}, Lrkh;-><init>(Ljava/lang/Object;I[C)V

    .line 225
    invoke-virtual {v2, v1, v4}, Lvhf;->a(Lvgu;Lacxh;)Lmnh;

    move-result-object v1

    .line 226
    :goto_f
    iput-object v1, v0, Lvgw;->i:Lmnh;

    return-void
.end method

.method public final e(Lvgu;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lvgw;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    iput-boolean p1, p0, Lvgw;->h:Z

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object v0, Lvgu;->a:Lvgu;

    .line 12
    .line 13
    invoke-virtual {p0, v0, p1}, Lvgw;->d(Lvgu;Lvgu;)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method
