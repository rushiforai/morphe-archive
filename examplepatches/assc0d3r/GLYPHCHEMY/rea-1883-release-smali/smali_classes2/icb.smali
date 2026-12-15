.class public final Licb;
.super Lqhk;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static final a:Lfhf;


# instance fields
.field private final b:Landroid/content/Context;

.field private c:Lqhy;

.field private final d:Lacth;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lfhf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Licb;->a:Lfhf;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhs;)V
    .locals 1

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "clearcutAdapter"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p2}, Lqhk;-><init>(Lqhs;)V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Licb;->b:Landroid/content/Context;

    .line 15
    .line 16
    new-instance p1, Ldlu;

    .line 17
    .line 18
    const/16 p2, 0xf

    .line 19
    .line 20
    invoke-direct {p1, p0, p2}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    new-instance p2, Lacto;

    .line 24
    .line 25
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 26
    .line 27
    .line 28
    iput-object p2, p0, Licb;->d:Lacth;

    .line 29
    .line 30
    return-void
.end method

.method public static final m(Ljava/lang/String;)I
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->codePointCount(II)I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method private final n()Lqia;
    .locals 0

    .line 1
    iget-object p0, p0, Licb;->d:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lqia;

    .line 8
    .line 9
    return-object p0
.end method


# virtual methods
.method public final c()Lxaf;
    .locals 1

    .line 1
    sget-object p0, Lxej;->a:Lxej;

    .line 2
    .line 3
    const-string v0, "of(...)"

    .line 4
    .line 5
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    return-object p0
.end method

.method public final e(Lxrw;Ljava/lang/String;Ljava/lang/String;)V
    .locals 5

    .line 1
    const-string v0, "failureReason"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "groupName"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "fileId"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sget-object v0, Lxry;->a:Lxry;

    .line 17
    .line 18
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    const-string v1, "builder"

    .line 23
    .line 24
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v1, Lxry;

    .line 33
    .line 34
    const/16 v2, 0xd

    .line 35
    .line 36
    iput v2, v1, Lxry;->c:I

    .line 37
    .line 38
    iget v2, v1, Lxry;->b:I

    .line 39
    .line 40
    const/4 v3, 0x1

    .line 41
    or-int/2addr v2, v3

    .line 42
    iput v2, v1, Lxry;->b:I

    .line 43
    .line 44
    const-string v1, "value"

    .line 45
    .line 46
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v0}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast v2, Lxry;

    .line 55
    .line 56
    iget p1, p1, Lxrw;->f:I

    .line 57
    .line 58
    iput p1, v2, Lxry;->A:I

    .line 59
    .line 60
    iget p1, v2, Lxry;->b:I

    .line 61
    .line 62
    const/high16 v4, 0x800000

    .line 63
    .line 64
    or-int/2addr p1, v4

    .line 65
    iput p1, v2, Lxry;->b:I

    .line 66
    .line 67
    invoke-static {p2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast p1, Lxry;

    .line 76
    .line 77
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    iget v2, p1, Lxry;->b:I

    .line 81
    .line 82
    const/high16 v4, 0x1000000

    .line 83
    .line 84
    or-int/2addr v2, v4

    .line 85
    iput v2, p1, Lxry;->b:I

    .line 86
    .line 87
    iput-object p2, p1, Lxry;->B:Ljava/lang/String;

    .line 88
    .line 89
    invoke-static {p3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v0}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast p1, Lxry;

    .line 98
    .line 99
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    iget p2, p1, Lxry;->b:I

    .line 103
    .line 104
    const/high16 v1, 0x2000000

    .line 105
    .line 106
    or-int/2addr p2, v1

    .line 107
    iput p2, p1, Lxry;->b:I

    .line 108
    .line 109
    iput-object p3, p1, Lxry;->C:Ljava/lang/String;

    .line 110
    .line 111
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    const-string p2, "build(...)"

    .line 116
    .line 117
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    check-cast p1, Lxry;

    .line 121
    .line 122
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    const-string p2, "toBuilder(...)"

    .line 127
    .line 128
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {p0, p1, v3}, Licb;->l(Laawz;Z)V

    .line 132
    .line 133
    .line 134
    return-void
.end method

.method public final f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "sessionInfo"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Licb;->n()Lqia;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final g(Lqhy;)V
    .locals 0

    .line 1
    iput-object p1, p0, Licb;->c:Lqhy;

    .line 2
    .line 3
    return-void
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    invoke-direct {p0}, Licb;->n()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lqia;->a()[Lqic;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final j(Ljava/lang/String;Ljava/lang/String;Lxrx;)V
    .locals 5

    .line 1
    const-string v0, "groupName"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "mobserveBuildId"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "promptGroupDownloadFailureReason"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sget-object v0, Lxry;->a:Lxry;

    .line 17
    .line 18
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v1, Lxry;

    .line 28
    .line 29
    const/16 v2, 0xe

    .line 30
    .line 31
    iput v2, v1, Lxry;->c:I

    .line 32
    .line 33
    iget v2, v1, Lxry;->b:I

    .line 34
    .line 35
    const/4 v3, 0x1

    .line 36
    or-int/2addr v2, v3

    .line 37
    iput v2, v1, Lxry;->b:I

    .line 38
    .line 39
    invoke-virtual {v0}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 43
    .line 44
    check-cast v1, Lxry;

    .line 45
    .line 46
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    iget v2, v1, Lxry;->b:I

    .line 50
    .line 51
    const/high16 v4, 0x1000000

    .line 52
    .line 53
    or-int/2addr v2, v4

    .line 54
    iput v2, v1, Lxry;->b:I

    .line 55
    .line 56
    iput-object p1, v1, Lxry;->B:Ljava/lang/String;

    .line 57
    .line 58
    invoke-virtual {v0}, Laawz;->O()V

    .line 59
    .line 60
    .line 61
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 62
    .line 63
    check-cast p1, Lxry;

    .line 64
    .line 65
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    iget v1, p1, Lxry;->b:I

    .line 69
    .line 70
    const/high16 v2, 0x20000000

    .line 71
    .line 72
    or-int/2addr v1, v2

    .line 73
    iput v1, p1, Lxry;->b:I

    .line 74
    .line 75
    iput-object p2, p1, Lxry;->G:Ljava/lang/String;

    .line 76
    .line 77
    invoke-virtual {v0}, Laawz;->O()V

    .line 78
    .line 79
    .line 80
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast p1, Lxry;

    .line 83
    .line 84
    iget p2, p3, Lxrx;->m:I

    .line 85
    .line 86
    iput p2, p1, Lxry;->H:I

    .line 87
    .line 88
    iget p2, p1, Lxry;->b:I

    .line 89
    .line 90
    const/high16 p3, 0x40000000    # 2.0f

    .line 91
    .line 92
    or-int/2addr p2, p3

    .line 93
    iput p2, p1, Lxry;->b:I

    .line 94
    .line 95
    const-string p1, "apply(...)"

    .line 96
    .line 97
    invoke-static {v0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p0, v0, v3}, Licb;->l(Laawz;Z)V

    .line 101
    .line 102
    .line 103
    return-void
.end method

.method public final k(Lj$/time/Duration;ILjava/lang/String;Louk;Louk;Lyxd;Louu;Lrmc;ZZLjava/lang/String;Lxru;Lxrt;Ljava/lang/String;Ljava/lang/Integer;)V
    .locals 19

    move/from16 v0, p2

    move-object/from16 v1, p7

    move-object/from16 v2, p8

    move-object/from16 v3, p12

    move-object/from16 v4, p13

    move-object/from16 v5, p14

    const-string v6, "elapsedTimeSinceSessionStart"

    move-object/from16 v7, p1

    invoke-static {v7, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "committedDraft"

    move-object/from16 v8, p3

    invoke-static {v8, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "instructionClass"

    move-object/from16 v9, p4

    invoke-static {v9, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "originalInstructionClass"

    move-object/from16 v10, p5

    invoke-static {v10, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "inputModalityAnnotations"

    move-object/from16 v11, p6

    invoke-static {v11, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "stateSummary"

    invoke-static {v1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "conversationData"

    invoke-static {v2, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "conversationHistory"

    move-object/from16 v12, p11

    invoke-static {v12, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "cujType"

    invoke-static {v3, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "cujTransition"

    invoke-static {v4, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "modelId"

    invoke-static {v5, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    invoke-virtual {v10}, Louk;->a()I

    .line 2
    invoke-virtual {v9}, Louk;->a()I

    iget-object v6, v1, Louu;->a:Lwyx;

    const/4 v13, 0x0

    .line 3
    invoke-virtual {v6, v13}, Lwyx;->E(I)Lxfp;

    move-result-object v14

    const-string v15, "iterator(...)"

    .line 4
    invoke-static {v14, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    move v15, v13

    :goto_0
    invoke-virtual {v14}, Lxfo;->hasNext()Z

    move-result v16

    if-eqz v16, :cond_1

    invoke-virtual {v14}, Lxfo;->next()Ljava/lang/Object;

    move-result-object v13

    move-object/from16 v17, v6

    const-string v6, "next(...)"

    invoke-static {v13, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v13, Louw;

    iget-boolean v6, v13, Louw;->e:Z

    if-nez v6, :cond_0

    iget-object v6, v13, Louw;->b:Ljava/lang/String;

    const-string v13, "userInstruction(...)"

    .line 5
    invoke-static {v6, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v6}, Licb;->m(Ljava/lang/String;)I

    move-result v6

    add-int/2addr v15, v6

    :cond_0
    move-object/from16 v6, v17

    goto :goto_0

    :cond_1
    move-object/from16 v17, v6

    .line 6
    sget-object v6, Lxry;->a:Lxry;

    .line 7
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    move-result-object v6

    .line 8
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v13, v6, Laawz;->b:Laaxe;

    check-cast v13, Lxry;

    const/4 v14, 0x7

    iput v14, v13, Lxry;->c:I

    iget v14, v13, Lxry;->b:I

    or-int/lit8 v14, v14, 0x1

    iput v14, v13, Lxry;->b:I

    .line 9
    invoke-virtual {v7}, Lj$/time/Duration;->toMillis()J

    move-result-wide v13

    .line 10
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v7, v6, Laawz;->b:Laaxe;

    check-cast v7, Lxry;

    iget v8, v7, Lxry;->b:I

    const/high16 v18, -0x80000000

    or-int v8, v8, v18

    iput v8, v7, Lxry;->b:I

    iput-wide v13, v7, Lxry;->I:J

    .line 11
    invoke-static/range {p3 .. p3}, Licb;->m(Ljava/lang/String;)I

    move-result v7

    .line 12
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v8, v6, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    iget v13, v8, Lxry;->b:I

    or-int/lit8 v13, v13, 0x2

    iput v13, v8, Lxry;->b:I

    iput v7, v8, Lxry;->d:I

    .line 13
    invoke-virtual {v9}, Louk;->a()I

    move-result v7

    .line 14
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v8, v6, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    iget v9, v8, Lxry;->b:I

    or-int/lit16 v9, v9, 0x4000

    iput v9, v8, Lxry;->b:I

    iput v7, v8, Lxry;->s:I

    .line 15
    invoke-virtual {v10}, Louk;->a()I

    move-result v7

    .line 16
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v8, v6, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    iget v9, v8, Lxry;->b:I

    const v10, 0x8000

    or-int/2addr v9, v10

    iput v9, v8, Lxry;->b:I

    iput v7, v8, Lxry;->t:I

    .line 17
    invoke-virtual/range {v17 .. v17}, Lwyx;->size()I

    move-result v7

    .line 18
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v8, v6, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    iget v9, v8, Lxry;->b:I

    or-int/lit16 v9, v9, 0x400

    iput v9, v8, Lxry;->b:I

    iput v7, v8, Lxry;->o:I

    iget-object v1, v1, Louu;->b:Lwyx;

    .line 19
    invoke-virtual {v1}, Lwyx;->size()I

    move-result v1

    .line 20
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v7, v6, Laawz;->b:Laaxe;

    check-cast v7, Lxry;

    iget v8, v7, Lxry;->b:I

    or-int/lit16 v8, v8, 0x800

    iput v8, v7, Lxry;->b:I

    iput v1, v7, Lxry;->p:I

    .line 21
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v7, v1, Lxry;->b:I

    or-int/lit16 v7, v7, 0x1000

    iput v7, v1, Lxry;->b:I

    iput v15, v1, Lxry;->q:I

    .line 22
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v7, v1, Lxry;->b:I

    const/high16 v8, 0x200000

    or-int/2addr v7, v8

    iput v7, v1, Lxry;->b:I

    move/from16 v7, p9

    iput-boolean v7, v1, Lxry;->y:Z

    .line 23
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v3, v3, Lxru;->c:I

    iput v3, v1, Lxry;->D:I

    iget v3, v1, Lxry;->b:I

    const/high16 v7, 0x4000000

    or-int/2addr v3, v7

    iput v3, v1, Lxry;->b:I

    .line 24
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v3, v4, Lxrt;->e:I

    iput v3, v1, Lxry;->E:I

    iget v3, v1, Lxry;->b:I

    const/high16 v4, 0x8000000

    or-int/2addr v3, v4

    iput v3, v1, Lxry;->b:I

    .line 25
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 26
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v3, v1, Lxry;->b:I

    const/high16 v4, 0x10000000

    or-int/2addr v3, v4

    iput v3, v1, Lxry;->b:I

    iput-object v5, v1, Lxry;->F:Ljava/lang/String;

    if-ltz v0, :cond_2

    .line 27
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v3, v1, Lxry;->b:I

    or-int/lit8 v3, v3, 0x4

    iput v3, v1, Lxry;->b:I

    iput v0, v1, Lxry;->e:I

    .line 28
    :cond_2
    invoke-static {v11}, Lfhf;->bs(Lyxd;)Ljava/util/List;

    move-result-object v0

    invoke-virtual {v6, v0}, Laawz;->bo(Ljava/lang/Iterable;)V

    move/from16 v0, p10

    .line 29
    invoke-static {v2, v0}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v0

    .line 30
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 31
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v1, Lxry;->u:Lxuo;

    iget v0, v1, Lxry;->b:I

    const/high16 v2, 0x10000

    or-int/2addr v0, v2

    iput v0, v1, Lxry;->b:I

    .line 32
    invoke-static {v12}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v0

    .line 33
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 34
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v1, Lxry;->z:Lxpt;

    iget v0, v1, Lxry;->b:I

    const/high16 v2, 0x400000

    or-int/2addr v0, v2

    iput v0, v1, Lxry;->b:I

    if-eqz p15, :cond_3

    .line 35
    invoke-virtual/range {p15 .. p15}, Ljava/lang/Integer;->intValue()I

    move-result v0

    add-int/lit8 v0, v0, 0x1

    .line 36
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v1, v6, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v2, v1, Lxry;->b:I

    const/high16 v3, 0x80000

    or-int/2addr v2, v3

    iput v2, v1, Lxry;->b:I

    iput v0, v1, Lxry;->x:I

    :cond_3
    const/4 v1, 0x0

    move-object/from16 v0, p0

    .line 37
    invoke-virtual {v0, v6, v1}, Licb;->l(Laawz;Z)V

    return-void
.end method

.method public final l(Laawz;Z)V
    .locals 7

    .line 1
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 2
    .line 3
    check-cast v0, Lxry;

    .line 4
    .line 5
    iget v0, v0, Lxry;->c:I

    .line 6
    .line 7
    iget-object v0, p0, Licb;->b:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {v0, p2}, Lfhf;->by(Landroid/content/Context;Z)Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Lxry;

    .line 18
    .line 19
    invoke-virtual {p2}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast v0, Lxqz;

    .line 25
    .line 26
    sget-object v1, Lxqz;->a:Lxqz;

    .line 27
    .line 28
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    iput-object p1, v0, Lxqz;->bk:Lxry;

    .line 32
    .line 33
    iget p1, v0, Lxqz;->f:I

    .line 34
    .line 35
    const/high16 v1, 0x10000000

    .line 36
    .line 37
    or-int/2addr p1, v1

    .line 38
    iput p1, v0, Lxqz;->f:I

    .line 39
    .line 40
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    move-object v1, p1

    .line 45
    check-cast v1, Lxqz;

    .line 46
    .line 47
    invoke-direct {p0}, Licb;->n()Lqia;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    invoke-interface {p1}, Lqia;->c()J

    .line 52
    .line 53
    .line 54
    move-result-wide v3

    .line 55
    invoke-direct {p0}, Licb;->n()Lqia;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-interface {p1}, Lqia;->d()J

    .line 60
    .line 61
    .line 62
    move-result-wide v5

    .line 63
    iget-object v0, p0, Licb;->h:Lqhs;

    .line 64
    .line 65
    const/16 v2, 0x1da

    .line 66
    .line 67
    invoke-interface/range {v0 .. v6}, Lqhs;->f(Lxqz;IJJ)V

    .line 68
    .line 69
    .line 70
    return-void
.end method
