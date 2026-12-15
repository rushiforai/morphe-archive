.class public final Licc;
.super Lqhj;
.source "PG"


# static fields
.field private static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Licb;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Louz;->m:Louz;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Louz;->l:Louz;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Louz;->o:Louz;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Louz;->e:Louz;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Louz;->b:Louz;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Louz;->g:Louz;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Louz;->h:Louz;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Louz;->p:Louz;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Louz;->q:Louz;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    const/16 v1, 0x9

    .line 52
    .line 53
    sget-object v2, Louz;->c:Louz;

    .line 54
    .line 55
    aput-object v2, v0, v1

    .line 56
    .line 57
    const/16 v1, 0xa

    .line 58
    .line 59
    sget-object v2, Louz;->a:Louz;

    .line 60
    .line 61
    aput-object v2, v0, v1

    .line 62
    .line 63
    const/16 v1, 0xb

    .line 64
    .line 65
    sget-object v2, Louz;->i:Louz;

    .line 66
    .line 67
    aput-object v2, v0, v1

    .line 68
    .line 69
    const/16 v1, 0xc

    .line 70
    .line 71
    sget-object v2, Louz;->f:Louz;

    .line 72
    .line 73
    aput-object v2, v0, v1

    .line 74
    .line 75
    const/16 v1, 0xd

    .line 76
    .line 77
    sget-object v2, Louz;->d:Louz;

    .line 78
    .line 79
    aput-object v2, v0, v1

    .line 80
    .line 81
    const/16 v1, 0xe

    .line 82
    .line 83
    sget-object v2, Louz;->k:Louz;

    .line 84
    .line 85
    aput-object v2, v0, v1

    .line 86
    .line 87
    const/16 v1, 0xf

    .line 88
    .line 89
    sget-object v2, Louz;->j:Louz;

    .line 90
    .line 91
    aput-object v2, v0, v1

    .line 92
    .line 93
    sput-object v0, Licc;->a:[Lqic;

    .line 94
    .line 95
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/metricsprocessor/JarvisPromptClearcutMetricsProcessorHelper"

    .line 96
    .line 97
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    sput-object v0, Licc;->f:Lxhg;

    .line 102
    .line 103
    return-void
.end method

.method public constructor <init>(Licb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Licc;->g:Licb;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Licc;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 47

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    .line 1
    sget-object v2, Louz;->m:Louz;

    const-string v3, "doProcessMetrics"

    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/metricsprocessor/JarvisPromptClearcutMetricsProcessorHelper"

    const/4 v5, 0x1

    const/4 v6, 0x0

    const-string v7, "JarvisPromptClearcutMetricsProcessorHelper.java"

    if-ne v2, v1, :cond_1

    aget-object v1, p2, v6

    if-nez v1, :cond_0

    sget-object v0, Licc;->f:Lxhg;

    .line 2
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x26

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 0th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_1

    :cond_0
    iget-object v0, v0, Licc;->g:Licb;

    .line 3
    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    move-result v1

    iget-object v0, v0, Licb;->h:Lqhs;

    const-string v2, "WritingToolsV2.SmartReply.Result"

    .line 4
    invoke-interface {v0, v2, v1}, Lqhs;->d(Ljava/lang/String;I)V

    move/from16 v25, v5

    goto/16 :goto_5

    :cond_1
    sget-object v2, Louz;->l:Louz;

    const-string v9, "modelId"

    const/16 v10, 0xb

    const-string v11, "the 3th argument is null!"

    const/high16 v16, 0x10000000

    const-string v8, "conversationHistory"

    const/16 v17, 0x7

    const-string v12, "conversationData"

    const/high16 v18, 0x400000

    const/high16 v19, 0x10000

    const/high16 v20, 0x200000

    const/4 v15, 0x5

    const/16 v21, 0x6

    const/16 v22, 0x4

    const/16 v23, 0x3

    const/4 v13, 0x2

    if-ne v2, v1, :cond_8

    .line 5
    aget-object v1, p2, v23

    if-nez v1, :cond_2

    sget-object v0, Licc;->f:Lxhg;

    .line 6
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x2d

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_1

    .line 7
    :cond_2
    aget-object v2, p2, v22

    if-nez v2, :cond_3

    sget-object v0, Licc;->f:Lxhg;

    .line 8
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x31

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 4th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_1

    .line 9
    :cond_3
    aget-object v2, p2, v21

    if-nez v2, :cond_4

    sget-object v0, Licc;->f:Lxhg;

    .line 10
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x35

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 6th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_1

    .line 11
    :cond_4
    aget-object v2, p2, v17

    if-nez v2, :cond_5

    sget-object v0, Licc;->f:Lxhg;

    .line 12
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x39

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 7th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_1

    :cond_5
    iget-object v0, v0, Licc;->g:Licb;

    .line 13
    aget-object v2, p2, v6

    check-cast v2, Lovd;

    aget-object v3, p2, v5

    check-cast v3, Ljava/lang/String;

    aget-object v4, p2, v13

    check-cast v4, Lrmc;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    aget-object v7, p2, v22

    check-cast v7, Ljava/lang/Boolean;

    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v7

    aget-object v11, p2, v15

    check-cast v11, Ljava/lang/String;

    aget-object v15, p2, v21

    check-cast v15, Ljava/lang/Number;

    invoke-virtual {v15}, Ljava/lang/Number;->intValue()I

    move-result v15

    aget-object v17, p2, v17

    check-cast v17, Ljava/lang/Number;

    const/16 v24, 0x8

    invoke-virtual/range {v17 .. v17}, Ljava/lang/Number;->intValue()I

    move-result v14

    move/from16 v25, v5

    const-string v5, "suggestedInstruction"

    .line 14
    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v3, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v4, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v11, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    sget-object v5, Lxry;->a:Lxry;

    .line 16
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 17
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    iput v10, v8, Lxry;->c:I

    iget v9, v8, Lxry;->b:I

    or-int/lit8 v9, v9, 0x1

    iput v9, v8, Lxry;->b:I

    .line 18
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    .line 19
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v9, v8, Lxry;->b:I

    or-int v9, v9, v16

    iput v9, v8, Lxry;->b:I

    iput-object v3, v8, Lxry;->F:Ljava/lang/String;

    .line 20
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v8, v3, Lxry;->b:I

    or-int v8, v8, v20

    iput v8, v3, Lxry;->b:I

    iput-boolean v1, v3, Lxry;->y:Z

    add-int/lit8 v15, v15, 0x1

    .line 21
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v1, v5, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v3, v1, Lxry;->b:I

    const/high16 v8, 0x80000

    or-int/2addr v3, v8

    iput v3, v1, Lxry;->b:I

    iput v15, v1, Lxry;->x:I

    .line 22
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v1, v5, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v3, v1, Lxry;->b:I

    const/high16 v8, 0x40000

    or-int/2addr v3, v8

    iput v3, v1, Lxry;->b:I

    iput v14, v1, Lxry;->w:I

    iget-object v1, v2, Lovd;->b:Lj$/util/Optional;

    .line 23
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    move-result v3

    if-eqz v3, :cond_6

    .line 24
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    invoke-static {v1}, Licb;->m(Ljava/lang/String;)I

    move-result v1

    .line 25
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v8, v3, Lxry;->b:I

    or-int/lit8 v8, v8, 0x8

    iput v8, v3, Lxry;->b:I

    iput v1, v3, Lxry;->f:I

    goto :goto_0

    .line 26
    :cond_6
    iget-object v1, v2, Lovd;->a:Ljava/lang/String;

    const-string v3, "displayedInstruction(...)"

    .line 27
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v1}, Licb;->m(Ljava/lang/String;)I

    move-result v1

    .line 28
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v8, v3, Lxry;->b:I

    or-int/lit8 v8, v8, 0x8

    iput v8, v3, Lxry;->b:I

    iput v1, v3, Lxry;->f:I

    .line 29
    :goto_0
    invoke-static {v4, v7}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v1

    .line 30
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    .line 31
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v3, Lxry;->u:Lxuo;

    iget v1, v3, Lxry;->b:I

    or-int v1, v1, v19

    iput v1, v3, Lxry;->b:I

    iget-object v1, v2, Lovd;->c:Lj$/util/Optional;

    .line 32
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    move-result v2

    if-eqz v2, :cond_7

    .line 33
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    invoke-static {v1}, Licb;->m(Ljava/lang/String;)I

    move-result v1

    .line 34
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v3, v2, Lxry;->b:I

    or-int/2addr v3, v13

    iput v3, v2, Lxry;->b:I

    iput v1, v2, Lxry;->d:I

    .line 35
    :cond_7
    invoke-static {v11}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v1

    .line 36
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 37
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->z:Lxpt;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v18

    iput v1, v2, Lxry;->b:I

    .line 38
    invoke-virtual {v0, v5, v6}, Licb;->l(Laawz;Z)V

    goto/16 :goto_5

    :cond_8
    move/from16 v25, v5

    const/16 v24, 0x8

    .line 39
    sget-object v2, Louz;->o:Louz;

    if-ne v2, v1, :cond_9

    iget-object v0, v0, Licc;->g:Licb;

    .line 40
    aget-object v1, p2, v6

    check-cast v1, Lxrw;

    aget-object v2, p2, v25

    check-cast v2, Ljava/lang/String;

    aget-object v3, p2, v13

    check-cast v3, Ljava/lang/String;

    invoke-virtual {v0, v1, v2, v3}, Licb;->e(Lxrw;Ljava/lang/String;Ljava/lang/String;)V

    goto/16 :goto_5

    :cond_9
    sget-object v2, Louz;->e:Louz;

    if-ne v2, v1, :cond_c

    const/16 v1, 0xa

    .line 41
    aget-object v1, p2, v1

    if-nez v1, :cond_a

    sget-object v0, Licc;->f:Lxhg;

    .line 42
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x43

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 10th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto :goto_1

    .line 43
    :cond_a
    aget-object v2, p2, v10

    if-nez v2, :cond_b

    sget-object v0, Licc;->f:Lxhg;

    .line 44
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x47

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 11th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    :goto_1
    move v5, v6

    return v5

    :cond_b
    iget-object v0, v0, Licc;->g:Licb;

    .line 45
    aget-object v2, p2, v6

    check-cast v2, Ljava/lang/String;

    aget-object v3, p2, v25

    check-cast v3, Lj$/time/Duration;

    aget-object v4, p2, v13

    check-cast v4, Lxtv;

    aget-object v7, p2, v23

    check-cast v7, Ljava/lang/String;

    aget-object v11, p2, v22

    check-cast v11, Louk;

    aget-object v14, p2, v15

    check-cast v14, Louu;

    aget-object v21, p2, v21

    move/from16 v26, v10

    move-object/from16 v10, v21

    check-cast v10, Louy;

    aget-object v17, p2, v17

    const/16 v27, 0x9

    move-object/from16 v5, v17

    check-cast v5, Ljava/lang/String;

    aget-object v17, p2, v24

    move/from16 v28, v13

    move-object/from16 v13, v17

    check-cast v13, Lrmc;

    aget-object v17, p2, v27

    move-object/from16 v6, v17

    check-cast v6, Lxup;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    aget-object v17, p2, v26

    check-cast v17, Ljava/lang/Boolean;

    invoke-virtual/range {v17 .. v17}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v15

    const/16 v17, 0xc

    aget-object v17, p2, v17

    move-object/from16 p0, v0

    move-object/from16 v0, v17

    check-cast v0, Ljava/lang/String;

    move/from16 p1, v15

    const-string v15, "aiDraft"

    .line 46
    invoke-static {v2, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v15, "latency"

    invoke-static {v3, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v15, "respondType"

    invoke-static {v4, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v15, "promptTemplateVersion"

    invoke-static {v7, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v15, "instructionClass"

    invoke-static {v11, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v15, "stateSummary"

    invoke-static {v14, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v15, "backendType"

    invoke-static {v10, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v5, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v13, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v9, "screenshotContextSummary"

    invoke-static {v6, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v0, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    sget-object v8, Lxry;->a:Lxry;

    .line 48
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    move-result-object v8

    .line 49
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v9, v8, Laawz;->b:Laaxe;

    check-cast v9, Lxry;

    const/4 v12, 0x5

    iput v12, v9, Lxry;->c:I

    iget v12, v9, Lxry;->b:I

    or-int/lit8 v12, v12, 0x1

    iput v12, v9, Lxry;->b:I

    move-object v15, v2

    .line 50
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    move-result-wide v2

    long-to-int v2, v2

    .line 51
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v9, v3, Lxry;->b:I

    or-int/lit16 v9, v9, 0x80

    iput v9, v3, Lxry;->b:I

    iput v2, v3, Lxry;->l:I

    .line 52
    invoke-static {v15}, Licb;->m(Ljava/lang/String;)I

    move-result v2

    .line 53
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v9, v3, Lxry;->b:I

    or-int/lit8 v9, v9, 0x2

    iput v9, v3, Lxry;->b:I

    iput v2, v3, Lxry;->d:I

    .line 54
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v3, v4, Lxtv;->Q:I

    iput v3, v2, Lxry;->m:I

    iget v3, v2, Lxry;->b:I

    or-int/lit16 v3, v3, 0x100

    iput v3, v2, Lxry;->b:I

    .line 55
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 56
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v3, v2, Lxry;->b:I

    or-int/lit16 v3, v3, 0x200

    iput v3, v2, Lxry;->b:I

    iput-object v7, v2, Lxry;->n:Ljava/lang/String;

    iget-object v2, v14, Louu;->a:Lwyx;

    .line 57
    invoke-virtual {v2}, Lwyx;->size()I

    move-result v2

    .line 58
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v4, v3, Lxry;->b:I

    or-int/lit16 v4, v4, 0x400

    iput v4, v3, Lxry;->b:I

    iput v2, v3, Lxry;->o:I

    iget-object v2, v14, Louu;->b:Lwyx;

    .line 59
    invoke-virtual {v2}, Lwyx;->size()I

    move-result v2

    .line 60
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v4, v3, Lxry;->b:I

    or-int/lit16 v4, v4, 0x800

    iput v4, v3, Lxry;->b:I

    iput v2, v3, Lxry;->p:I

    .line 61
    invoke-virtual {v10}, Louy;->a()I

    move-result v2

    .line 62
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v4, v3, Lxry;->b:I

    or-int/lit16 v4, v4, 0x2000

    iput v4, v3, Lxry;->b:I

    iput v2, v3, Lxry;->r:I

    .line 63
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 64
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v3, v2, Lxry;->b:I

    or-int v3, v3, v16

    iput v3, v2, Lxry;->b:I

    iput-object v5, v2, Lxry;->F:Ljava/lang/String;

    .line 65
    invoke-virtual {v11}, Louk;->a()I

    move-result v2

    .line 66
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v4, v3, Lxry;->b:I

    or-int/lit16 v4, v4, 0x4000

    iput v4, v3, Lxry;->b:I

    iput v2, v3, Lxry;->s:I

    .line 67
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v3, v2, Lxry;->b:I

    or-int v3, v3, v20

    iput v3, v2, Lxry;->b:I

    iput-boolean v1, v2, Lxry;->y:Z

    move/from16 v1, p1

    .line 68
    invoke-static {v13, v1}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v1

    .line 69
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 70
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->u:Lxuo;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v19

    iput v1, v2, Lxry;->b:I

    .line 71
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v1, v8, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 72
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v6, v1, Lxry;->v:Lxup;

    iget v2, v1, Lxry;->b:I

    const/high16 v3, 0x20000

    or-int/2addr v2, v3

    iput v2, v1, Lxry;->b:I

    .line 73
    invoke-static {v0}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v0

    .line 74
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v1, v8, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 75
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v1, Lxry;->z:Lxpt;

    iget v0, v1, Lxry;->b:I

    or-int v0, v0, v18

    iput v0, v1, Lxry;->b:I

    move-object/from16 v0, p0

    const/4 v2, 0x0

    .line 76
    invoke-virtual {v0, v8, v2}, Licb;->l(Laawz;Z)V

    goto/16 :goto_5

    :cond_c
    move v2, v6

    move/from16 v26, v10

    move/from16 v28, v13

    const/16 v27, 0x9

    sget-object v5, Louz;->b:Louz;

    if-ne v5, v1, :cond_d

    iget-object v0, v0, Licc;->g:Licb;

    .line 77
    aget-object v1, p2, v2

    check-cast v1, Lj$/time/Duration;

    aget-object v2, p2, v25

    check-cast v2, Louu;

    const-string v3, "elapsedTimeSinceSessionStart"

    .line 78
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "stateSummary"

    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    sget-object v3, Lxry;->a:Lxry;

    .line 80
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 81
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    check-cast v4, Lxry;

    move/from16 v5, v28

    iput v5, v4, Lxry;->c:I

    iget v5, v4, Lxry;->b:I

    or-int/lit8 v5, v5, 0x1

    iput v5, v4, Lxry;->b:I

    .line 82
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    move-result-wide v4

    .line 83
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v1, v3, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v6, v1, Lxry;->b:I

    const/high16 v7, -0x80000000

    or-int/2addr v6, v7

    iput v6, v1, Lxry;->b:I

    iput-wide v4, v1, Lxry;->I:J

    iget-object v1, v2, Louu;->a:Lwyx;

    .line 84
    invoke-virtual {v1}, Lwyx;->size()I

    move-result v1

    .line 85
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    check-cast v4, Lxry;

    iget v5, v4, Lxry;->b:I

    or-int/lit16 v5, v5, 0x400

    iput v5, v4, Lxry;->b:I

    iput v1, v4, Lxry;->o:I

    iget-object v1, v2, Louu;->b:Lwyx;

    .line 86
    invoke-virtual {v1}, Lwyx;->size()I

    move-result v1

    .line 87
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v2, v3, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v4, v2, Lxry;->b:I

    or-int/lit16 v4, v4, 0x800

    iput v4, v2, Lxry;->b:I

    iput v1, v2, Lxry;->p:I

    move/from16 v2, v25

    .line 88
    invoke-virtual {v0, v3, v2}, Licb;->l(Laawz;Z)V

    goto/16 :goto_5

    :cond_d
    move/from16 v2, v25

    sget-object v5, Louz;->g:Louz;

    if-ne v5, v1, :cond_11

    .line 89
    aget-object v1, p2, v2

    if-nez v1, :cond_e

    sget-object v0, Licc;->f:Lxhg;

    .line 90
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x51

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 1th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    .line 91
    :cond_e
    aget-object v2, p2, v24

    if-nez v2, :cond_f

    sget-object v0, Licc;->f:Lxhg;

    .line 92
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x55

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 8th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    .line 93
    :cond_f
    aget-object v2, p2, v27

    if-nez v2, :cond_10

    sget-object v0, Licc;->f:Lxhg;

    .line 94
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x59

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 9th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_10
    iget-object v0, v0, Licc;->g:Licb;

    const/16 v29, 0x0

    .line 95
    aget-object v2, p2, v29

    move-object/from16 v32, v2

    check-cast v32, Lj$/time/Duration;

    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    move-result v33

    const/16 v28, 0x2

    aget-object v1, p2, v28

    move-object/from16 v34, v1

    check-cast v34, Ljava/lang/String;

    aget-object v1, p2, v23

    move-object/from16 v35, v1

    check-cast v35, Louk;

    aget-object v1, p2, v22

    move-object/from16 v36, v1

    check-cast v36, Louk;

    const/16 v30, 0x5

    aget-object v1, p2, v30

    move-object/from16 v37, v1

    check-cast v37, Lyxd;

    aget-object v1, p2, v21

    move-object/from16 v38, v1

    check-cast v38, Louu;

    aget-object v1, p2, v17

    move-object/from16 v39, v1

    check-cast v39, Lrmc;

    aget-object v1, p2, v24

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v40

    aget-object v1, p2, v27

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v41

    const/16 v1, 0xa

    aget-object v1, p2, v1

    move-object/from16 v42, v1

    check-cast v42, Ljava/lang/String;

    aget-object v1, p2, v26

    move-object/from16 v43, v1

    check-cast v43, Lxru;

    const/16 v1, 0xc

    aget-object v1, p2, v1

    move-object/from16 v44, v1

    check-cast v44, Lxrt;

    const/16 v1, 0xd

    aget-object v1, p2, v1

    move-object/from16 v45, v1

    check-cast v45, Ljava/lang/String;

    const/16 v1, 0xe

    aget-object v1, p2, v1

    move-object/from16 v46, v1

    check-cast v46, Ljava/lang/Integer;

    move-object/from16 v31, v0

    invoke-virtual/range {v31 .. v46}, Licb;->k(Lj$/time/Duration;ILjava/lang/String;Louk;Louk;Lyxd;Louu;Lrmc;ZZLjava/lang/String;Lxru;Lxrt;Ljava/lang/String;Ljava/lang/Integer;)V

    goto/16 :goto_3

    :cond_11
    sget-object v2, Louz;->h:Louz;

    const-string v5, "userDraft"

    if-ne v2, v1, :cond_17

    const/16 v29, 0x0

    .line 96
    aget-object v1, p2, v29

    if-nez v1, :cond_12

    sget-object v0, Licc;->f:Lxhg;

    .line 97
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x60

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 0th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    .line 98
    :cond_12
    aget-object v2, p2, v23

    if-nez v2, :cond_13

    sget-object v0, Licc;->f:Lxhg;

    .line 99
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x64

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_13
    const/16 v30, 0x5

    .line 100
    aget-object v2, p2, v30

    if-nez v2, :cond_14

    sget-object v0, Licc;->f:Lxhg;

    .line 101
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x68

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 5th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    .line 102
    :cond_14
    aget-object v2, p2, v21

    if-nez v2, :cond_15

    sget-object v0, Licc;->f:Lxhg;

    .line 103
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x6c

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 6th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_15
    iget-object v0, v0, Licc;->g:Licb;

    .line 104
    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    const/16 v25, 0x1

    aget-object v2, p2, v25

    check-cast v2, Ljava/lang/String;

    const/16 v28, 0x2

    aget-object v3, p2, v28

    check-cast v3, Ljava/lang/String;

    aget-object v4, p2, v23

    check-cast v4, Ljava/lang/Number;

    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    move-result v4

    aget-object v6, p2, v22

    check-cast v6, Lrmc;

    const/16 v30, 0x5

    aget-object v7, p2, v30

    check-cast v7, Ljava/lang/Boolean;

    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v7

    aget-object v9, p2, v21

    check-cast v9, Ljava/lang/Boolean;

    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v9

    aget-object v10, p2, v17

    check-cast v10, Ljava/lang/String;

    const-string v11, "userCommand"

    .line 105
    invoke-static {v2, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v6, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v10, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    sget-object v5, Lxry;->a:Lxry;

    .line 107
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 108
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    move/from16 v11, v24

    iput v11, v8, Lxry;->c:I

    iget v12, v8, Lxry;->b:I

    const/16 v25, 0x1

    or-int/lit8 v12, v12, 0x1

    iput v12, v8, Lxry;->b:I

    .line 109
    invoke-static {v2}, Licb;->m(Ljava/lang/String;)I

    move-result v2

    .line 110
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    iget v12, v8, Lxry;->b:I

    or-int/2addr v12, v11

    iput v12, v8, Lxry;->b:I

    iput v2, v8, Lxry;->f:I

    .line 111
    invoke-static {v3}, Licb;->m(Ljava/lang/String;)I

    move-result v2

    .line 112
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v8, v3, Lxry;->b:I

    const/16 v28, 0x2

    or-int/lit8 v8, v8, 0x2

    iput v8, v3, Lxry;->b:I

    iput v2, v3, Lxry;->d:I

    const/4 v2, 0x1

    if-eq v2, v1, :cond_16

    const/4 v13, 0x2

    goto :goto_2

    :cond_16
    move/from16 v13, v23

    .line 113
    :goto_2
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v1, v5, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    add-int/lit8 v13, v13, -0x1

    iput v13, v1, Lxry;->i:I

    iget v2, v1, Lxry;->b:I

    or-int/lit8 v2, v2, 0x10

    iput v2, v1, Lxry;->b:I

    .line 114
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v1, v5, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v2, v1, Lxry;->b:I

    or-int/lit8 v2, v2, 0x20

    iput v2, v1, Lxry;->b:I

    iput v4, v1, Lxry;->j:I

    .line 115
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v1, v5, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    iget v2, v1, Lxry;->b:I

    or-int v2, v2, v20

    iput v2, v1, Lxry;->b:I

    iput-boolean v7, v1, Lxry;->y:Z

    .line 116
    invoke-static {v6, v9}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v1

    .line 117
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 118
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->u:Lxuo;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v19

    iput v1, v2, Lxry;->b:I

    .line 119
    invoke-static {v10}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v1

    .line 120
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 121
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->z:Lxpt;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v18

    iput v1, v2, Lxry;->b:I

    const/4 v2, 0x0

    .line 122
    invoke-virtual {v0, v5, v2}, Licb;->l(Laawz;Z)V

    goto/16 :goto_3

    :cond_17
    const/4 v2, 0x0

    sget-object v6, Louz;->p:Louz;

    if-ne v6, v1, :cond_18

    iget-object v0, v0, Licc;->g:Licb;

    .line 123
    aget-object v1, p2, v2

    check-cast v1, Ljava/lang/String;

    const/16 v25, 0x1

    aget-object v2, p2, v25

    check-cast v2, Ljava/lang/String;

    const/16 v28, 0x2

    aget-object v3, p2, v28

    check-cast v3, Lxrx;

    invoke-virtual {v0, v1, v2, v3}, Licb;->j(Ljava/lang/String;Ljava/lang/String;Lxrx;)V

    goto/16 :goto_5

    :cond_18
    const/16 v25, 0x1

    sget-object v6, Louz;->q:Louz;

    if-ne v6, v1, :cond_19

    iget-object v0, v0, Licc;->g:Licb;

    .line 124
    aget-object v1, p2, v2

    check-cast v1, Ljava/lang/String;

    aget-object v2, p2, v25

    check-cast v2, Ljava/lang/String;

    const-string v3, "groupName"

    .line 125
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "mobserveBuildId"

    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 126
    sget-object v3, Lxry;->a:Lxry;

    .line 127
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 128
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    check-cast v4, Lxry;

    const/16 v5, 0xf

    iput v5, v4, Lxry;->c:I

    iget v5, v4, Lxry;->b:I

    const/16 v25, 0x1

    or-int/lit8 v5, v5, 0x1

    iput v5, v4, Lxry;->b:I

    .line 129
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    check-cast v4, Lxry;

    .line 130
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v5, v4, Lxry;->b:I

    const/high16 v6, 0x1000000

    or-int/2addr v5, v6

    iput v5, v4, Lxry;->b:I

    iput-object v1, v4, Lxry;->B:Ljava/lang/String;

    .line 131
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v1, v3, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 132
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v4, v1, Lxry;->b:I

    const/high16 v5, 0x20000000

    or-int/2addr v4, v5

    iput v4, v1, Lxry;->b:I

    iput-object v2, v1, Lxry;->G:Ljava/lang/String;

    const-string v1, "apply(...)"

    .line 133
    invoke-static {v3, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const/4 v2, 0x1

    .line 134
    invoke-virtual {v0, v3, v2}, Licb;->l(Laawz;Z)V

    move/from16 v25, v2

    goto/16 :goto_5

    :cond_19
    sget-object v2, Louz;->c:Louz;

    if-ne v2, v1, :cond_1a

    iget-object v0, v0, Licc;->g:Licb;

    const/16 v29, 0x0

    .line 135
    aget-object v1, p2, v29

    check-cast v1, Ljava/lang/String;

    const-string v2, "initialDraft"

    .line 136
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 137
    sget-object v2, Lxry;->a:Lxry;

    .line 138
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 139
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v3, v2, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    move/from16 v4, v23

    iput v4, v3, Lxry;->c:I

    iget v4, v3, Lxry;->b:I

    const/16 v25, 0x1

    or-int/lit8 v4, v4, 0x1

    iput v4, v3, Lxry;->b:I

    .line 140
    invoke-static {v1}, Licb;->m(Ljava/lang/String;)I

    move-result v1

    .line 141
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v3, v2, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v4, v3, Lxry;->b:I

    const/16 v28, 0x2

    or-int/lit8 v4, v4, 0x2

    iput v4, v3, Lxry;->b:I

    iput v1, v3, Lxry;->d:I

    const/4 v6, 0x0

    .line 142
    invoke-virtual {v0, v2, v6}, Licb;->l(Laawz;Z)V

    goto/16 :goto_3

    :cond_1a
    const/4 v6, 0x0

    sget-object v2, Louz;->a:Louz;

    if-ne v2, v1, :cond_1b

    iget-object v0, v0, Licc;->g:Licb;

    .line 143
    aget-object v1, p2, v6

    check-cast v1, Lxtw;

    const-string v2, "triggerSource"

    .line 144
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 145
    sget-object v2, Lxry;->a:Lxry;

    .line 146
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 147
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v3, v2, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    const/4 v4, 0x1

    iput v4, v3, Lxry;->c:I

    iget v5, v3, Lxry;->b:I

    or-int/2addr v5, v4

    iput v5, v3, Lxry;->b:I

    .line 148
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v3, v2, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v1, v1, Lxtw;->A:I

    iput v1, v3, Lxry;->k:I

    iget v1, v3, Lxry;->b:I

    or-int/lit8 v1, v1, 0x40

    iput v1, v3, Lxry;->b:I

    const-string v1, "apply(...)"

    .line 149
    invoke-static {v2, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const/4 v4, 0x1

    .line 150
    invoke-virtual {v0, v2, v4}, Licb;->l(Laawz;Z)V

    move/from16 v25, v4

    goto/16 :goto_5

    :cond_1b
    sget-object v2, Louz;->i:Louz;

    if-ne v2, v1, :cond_1e

    const/16 v23, 0x3

    .line 151
    aget-object v1, p2, v23

    if-nez v1, :cond_1c

    sget-object v0, Licc;->f:Lxhg;

    .line 152
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x7f

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    .line 153
    :cond_1c
    aget-object v2, p2, v22

    if-nez v2, :cond_1d

    sget-object v0, Licc;->f:Lxhg;

    .line 154
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x83

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 4th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_1d
    iget-object v0, v0, Licc;->g:Licb;

    const/16 v29, 0x0

    .line 155
    aget-object v2, p2, v29

    check-cast v2, Ljava/lang/String;

    const/16 v25, 0x1

    aget-object v3, p2, v25

    check-cast v3, Ljava/lang/String;

    const/16 v28, 0x2

    aget-object v4, p2, v28

    check-cast v4, Lrmc;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    aget-object v6, p2, v22

    check-cast v6, Ljava/lang/Boolean;

    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v6

    const/16 v30, 0x5

    aget-object v7, p2, v30

    check-cast v7, Ljava/lang/String;

    const-string v9, "userCommand"

    .line 156
    invoke-static {v2, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v4, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v7, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 157
    sget-object v5, Lxry;->a:Lxry;

    .line 158
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 159
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    move/from16 v9, v27

    iput v9, v8, Lxry;->c:I

    iget v9, v8, Lxry;->b:I

    const/16 v25, 0x1

    or-int/lit8 v9, v9, 0x1

    iput v9, v8, Lxry;->b:I

    .line 160
    invoke-static {v2}, Licb;->m(Ljava/lang/String;)I

    move-result v2

    .line 161
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    iget v9, v8, Lxry;->b:I

    const/16 v24, 0x8

    or-int/lit8 v9, v9, 0x8

    iput v9, v8, Lxry;->b:I

    iput v2, v8, Lxry;->f:I

    .line 162
    invoke-static {v3}, Licb;->m(Ljava/lang/String;)I

    move-result v2

    .line 163
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v8, v3, Lxry;->b:I

    const/16 v28, 0x2

    or-int/lit8 v8, v8, 0x2

    iput v8, v3, Lxry;->b:I

    iput v2, v3, Lxry;->d:I

    .line 164
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v3, v2, Lxry;->b:I

    or-int v3, v3, v20

    iput v3, v2, Lxry;->b:I

    iput-boolean v1, v2, Lxry;->y:Z

    .line 165
    invoke-static {v4, v6}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v1

    .line 166
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 167
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->u:Lxuo;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v19

    iput v1, v2, Lxry;->b:I

    .line 168
    invoke-static {v7}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v1

    .line 169
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 170
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->z:Lxpt;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v18

    iput v1, v2, Lxry;->b:I

    const/4 v2, 0x0

    .line 171
    invoke-virtual {v0, v5, v2}, Licb;->l(Laawz;Z)V

    goto/16 :goto_3

    :cond_1e
    sget-object v2, Louz;->f:Louz;

    if-ne v2, v1, :cond_21

    .line 172
    aget-object v1, p2, v22

    if-nez v1, :cond_1f

    sget-object v0, Licc;->f:Lxhg;

    .line 173
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x8a

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 4th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_1f
    const/16 v30, 0x5

    .line 174
    aget-object v2, p2, v30

    if-nez v2, :cond_20

    sget-object v0, Licc;->f:Lxhg;

    .line 175
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x8e

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 5th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_20
    iget-object v0, v0, Licc;->g:Licb;

    const/16 v29, 0x0

    .line 176
    aget-object v2, p2, v29

    check-cast v2, Ljava/lang/String;

    const/16 v25, 0x1

    aget-object v3, p2, v25

    check-cast v3, Ljava/lang/String;

    const/16 v28, 0x2

    aget-object v4, p2, v28

    check-cast v4, Lyxd;

    const/16 v23, 0x3

    aget-object v6, p2, v23

    check-cast v6, Lrmc;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    const/16 v30, 0x5

    aget-object v7, p2, v30

    check-cast v7, Ljava/lang/Boolean;

    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v7

    aget-object v9, p2, v21

    check-cast v9, Ljava/lang/String;

    .line 177
    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v5, "originalDraft"

    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "inputModalityAnnotations"

    invoke-static {v4, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v6, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v9, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 178
    sget-object v3, Lxry;->a:Lxry;

    .line 179
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 180
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    check-cast v5, Lxry;

    move/from16 v8, v21

    iput v8, v5, Lxry;->c:I

    iget v8, v5, Lxry;->b:I

    const/16 v25, 0x1

    or-int/lit8 v8, v8, 0x1

    iput v8, v5, Lxry;->b:I

    .line 181
    invoke-static {v2}, Licb;->m(Ljava/lang/String;)I

    move-result v2

    .line 182
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    check-cast v5, Lxry;

    iget v8, v5, Lxry;->b:I

    const/16 v28, 0x2

    or-int/lit8 v8, v8, 0x2

    iput v8, v5, Lxry;->b:I

    iput v2, v5, Lxry;->d:I

    .line 183
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v2, v3, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v5, v2, Lxry;->b:I

    or-int v5, v5, v20

    iput v5, v2, Lxry;->b:I

    iput-boolean v1, v2, Lxry;->y:Z

    .line 184
    invoke-static {v4}, Lfhf;->bs(Lyxd;)Ljava/util/List;

    move-result-object v1

    invoke-virtual {v3, v1}, Laawz;->bo(Ljava/lang/Iterable;)V

    .line 185
    invoke-static {v6, v7}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v1

    .line 186
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v2, v3, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 187
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->u:Lxuo;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v19

    iput v1, v2, Lxry;->b:I

    .line 188
    invoke-static {v9}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v1

    .line 189
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v2, v3, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 190
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->z:Lxpt;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v18

    iput v1, v2, Lxry;->b:I

    const/4 v2, 0x0

    .line 191
    invoke-virtual {v0, v3, v2}, Licb;->l(Laawz;Z)V

    goto/16 :goto_3

    :cond_21
    sget-object v2, Louz;->d:Louz;

    if-ne v2, v1, :cond_25

    .line 192
    aget-object v1, p2, v17

    if-nez v1, :cond_22

    sget-object v0, Licc;->f:Lxhg;

    .line 193
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x95

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 7th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_22
    const/16 v24, 0x8

    .line 194
    aget-object v2, p2, v24

    if-nez v2, :cond_23

    sget-object v0, Licc;->f:Lxhg;

    .line 195
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0x99

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 8th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_23
    iget-object v0, v0, Licc;->g:Licb;

    const/16 v29, 0x0

    .line 196
    aget-object v2, p2, v29

    check-cast v2, Lj$/time/Duration;

    const/16 v25, 0x1

    aget-object v3, p2, v25

    check-cast v3, Ljava/lang/String;

    const/16 v28, 0x2

    aget-object v4, p2, v28

    check-cast v4, Ljava/lang/String;

    const/16 v23, 0x3

    aget-object v6, p2, v23

    check-cast v6, Lyxd;

    aget-object v7, p2, v22

    check-cast v7, Ljava/lang/String;

    const/16 v30, 0x5

    aget-object v9, p2, v30

    check-cast v9, Louu;

    const/16 v21, 0x6

    aget-object v10, p2, v21

    check-cast v10, Lrmc;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    const/16 v24, 0x8

    aget-object v11, p2, v24

    check-cast v11, Ljava/lang/Boolean;

    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v11

    const/16 v27, 0x9

    aget-object v13, p2, v27

    check-cast v13, Ljava/lang/String;

    const-string v14, "elapsedTimeSinceSessionStart"

    .line 197
    invoke-static {v2, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v14, "userCommand"

    invoke-static {v3, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v5, "userCommandInputModalityAnnotations"

    invoke-static {v6, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v5, "promptTemplateVersion"

    invoke-static {v7, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v5, "stateSummary"

    invoke-static {v9, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v10, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v13, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 198
    sget-object v5, Lxry;->a:Lxry;

    .line 199
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 200
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    move/from16 v12, v22

    iput v12, v8, Lxry;->c:I

    iget v12, v8, Lxry;->b:I

    const/16 v25, 0x1

    or-int/lit8 v12, v12, 0x1

    iput v12, v8, Lxry;->b:I

    .line 201
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    move-result-wide v14

    .line 202
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v8, v2, Lxry;->b:I

    const/high16 v12, -0x80000000

    or-int/2addr v8, v12

    iput v8, v2, Lxry;->b:I

    iput-wide v14, v2, Lxry;->I:J

    .line 203
    invoke-static {v3}, Licb;->m(Ljava/lang/String;)I

    move-result v2

    .line 204
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v8, v3, Lxry;->b:I

    const/16 v24, 0x8

    or-int/lit8 v8, v8, 0x8

    iput v8, v3, Lxry;->b:I

    iput v2, v3, Lxry;->f:I

    .line 205
    invoke-static {v4}, Licb;->m(Ljava/lang/String;)I

    move-result v2

    .line 206
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v4, v3, Lxry;->b:I

    const/16 v28, 0x2

    or-int/lit8 v4, v4, 0x2

    iput v4, v3, Lxry;->b:I

    iput v2, v3, Lxry;->d:I

    .line 207
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 208
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v3, v2, Lxry;->b:I

    or-int/lit16 v3, v3, 0x200

    iput v3, v2, Lxry;->b:I

    iput-object v7, v2, Lxry;->n:Ljava/lang/String;

    iget-object v2, v9, Louu;->a:Lwyx;

    .line 209
    invoke-virtual {v2}, Lwyx;->size()I

    move-result v2

    .line 210
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v4, v3, Lxry;->b:I

    or-int/lit16 v4, v4, 0x400

    iput v4, v3, Lxry;->b:I

    iput v2, v3, Lxry;->o:I

    iget-object v2, v9, Louu;->b:Lwyx;

    .line 211
    invoke-virtual {v2}, Lwyx;->size()I

    move-result v2

    .line 212
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v3, v5, Laawz;->b:Laaxe;

    check-cast v3, Lxry;

    iget v4, v3, Lxry;->b:I

    or-int/lit16 v4, v4, 0x800

    iput v4, v3, Lxry;->b:I

    iput v2, v3, Lxry;->p:I

    .line 213
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v3, v2, Lxry;->b:I

    or-int v3, v3, v20

    iput v3, v2, Lxry;->b:I

    iput-boolean v1, v2, Lxry;->y:Z

    .line 214
    invoke-static {v6}, Lfhf;->bs(Lyxd;)Ljava/util/List;

    move-result-object v1

    .line 215
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget-object v3, v2, Lxry;->h:Laaxu;

    .line 216
    invoke-interface {v3}, Laaxu;->c()Z

    move-result v4

    if-nez v4, :cond_24

    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v3

    iput-object v3, v2, Lxry;->h:Laaxu;

    :cond_24
    iget-object v2, v2, Lxry;->h:Laaxu;

    .line 217
    invoke-static {v1, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 218
    invoke-static {v10, v11}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v1

    .line 219
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 220
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->u:Lxuo;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v19

    iput v1, v2, Lxry;->b:I

    .line 221
    invoke-static {v13}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v1

    .line 222
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v2, v5, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 223
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->z:Lxpt;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v18

    iput v1, v2, Lxry;->b:I

    const/4 v2, 0x0

    .line 224
    invoke-virtual {v0, v5, v2}, Licb;->l(Laawz;Z)V

    goto/16 :goto_3

    :cond_25
    sget-object v2, Louz;->k:Louz;

    if-ne v2, v1, :cond_28

    const/16 v28, 0x2

    .line 225
    aget-object v1, p2, v28

    if-nez v1, :cond_26

    sget-object v0, Licc;->f:Lxhg;

    .line 226
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0xa0

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 2th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_26
    const/16 v23, 0x3

    .line 227
    aget-object v2, p2, v23

    if-nez v2, :cond_27

    sget-object v0, Licc;->f:Lxhg;

    .line 228
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0xa4

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_4

    :cond_27
    iget-object v0, v0, Licc;->g:Licb;

    const/16 v29, 0x0

    .line 229
    aget-object v2, p2, v29

    check-cast v2, Ljava/util/List;

    const/16 v25, 0x1

    aget-object v3, p2, v25

    check-cast v3, Lrmc;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    const/16 v23, 0x3

    aget-object v4, p2, v23

    check-cast v4, Ljava/lang/Boolean;

    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v4

    const/16 v22, 0x4

    aget-object v5, p2, v22

    check-cast v5, Ljava/lang/String;

    const/16 v30, 0x5

    aget-object v6, p2, v30

    check-cast v6, Ljava/lang/String;

    const-string v7, "suggestedInstructions"

    .line 230
    invoke-static {v2, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v3, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v5, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v6, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 231
    sget-object v7, Lxry;->a:Lxry;

    .line 232
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    move-result-object v7

    .line 233
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v8, v7, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    const/16 v9, 0x10

    iput v9, v8, Lxry;->c:I

    iget v9, v8, Lxry;->b:I

    const/16 v25, 0x1

    or-int/lit8 v9, v9, 0x1

    iput v9, v8, Lxry;->b:I

    .line 234
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v2

    .line 235
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v8, v7, Laawz;->b:Laaxe;

    check-cast v8, Lxry;

    iget v9, v8, Lxry;->b:I

    const/high16 v10, 0x40000

    or-int/2addr v9, v10

    iput v9, v8, Lxry;->b:I

    iput v2, v8, Lxry;->w:I

    .line 236
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v2, v7, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v8, v2, Lxry;->b:I

    or-int v8, v8, v20

    iput v8, v2, Lxry;->b:I

    iput-boolean v1, v2, Lxry;->y:Z

    .line 237
    invoke-static {v3, v4}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v1

    .line 238
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v2, v7, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 239
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->u:Lxuo;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v19

    iput v1, v2, Lxry;->b:I

    .line 240
    invoke-static {v5}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v1

    .line 241
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v2, v7, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 242
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->z:Lxpt;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v18

    iput v1, v2, Lxry;->b:I

    .line 243
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v1, v7, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 244
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v2, v1, Lxry;->b:I

    or-int v2, v2, v16

    iput v2, v1, Lxry;->b:I

    iput-object v6, v1, Lxry;->F:Ljava/lang/String;

    const/4 v2, 0x0

    .line 245
    invoke-virtual {v0, v7, v2}, Licb;->l(Laawz;Z)V

    :goto_3
    const/16 v25, 0x1

    goto/16 :goto_5

    :cond_28
    sget-object v2, Louz;->j:Louz;

    if-ne v2, v1, :cond_2b

    const/16 v28, 0x2

    .line 246
    aget-object v1, p2, v28

    if-nez v1, :cond_29

    sget-object v0, Licc;->f:Lxhg;

    .line 247
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0xab

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "the 2th argument is null!"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto :goto_4

    :cond_29
    const/16 v23, 0x3

    .line 248
    aget-object v2, p2, v23

    if-nez v2, :cond_2a

    sget-object v0, Licc;->f:Lxhg;

    .line 249
    sget-object v1, Lood;->a:Lood;

    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v1, 0xaf

    invoke-interface {v0, v4, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    :goto_4
    const/4 v5, 0x0

    return v5

    :cond_2a
    iget-object v0, v0, Licc;->g:Licb;

    const/16 v29, 0x0

    .line 250
    aget-object v2, p2, v29

    check-cast v2, Ljava/util/List;

    const/16 v25, 0x1

    aget-object v3, p2, v25

    check-cast v3, Lrmc;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    const/16 v23, 0x3

    aget-object v4, p2, v23

    check-cast v4, Ljava/lang/Boolean;

    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v4

    const/16 v22, 0x4

    aget-object v5, p2, v22

    check-cast v5, Ljava/lang/String;

    const/16 v30, 0x5

    aget-object v6, p2, v30

    check-cast v6, Ljava/lang/String;

    const/16 v21, 0x6

    aget-object v7, p2, v21

    check-cast v7, Lxup;

    const-string v10, "suggestedInstructions"

    .line 251
    invoke-static {v2, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v3, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v5, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v6, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v8, "screenshotContextSummary"

    invoke-static {v7, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 252
    sget-object v8, Lxry;->a:Lxry;

    .line 253
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    move-result-object v8

    .line 254
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v9, v8, Laawz;->b:Laaxe;

    check-cast v9, Lxry;

    const/16 v10, 0xa

    iput v10, v9, Lxry;->c:I

    iget v10, v9, Lxry;->b:I

    const/16 v25, 0x1

    or-int/lit8 v10, v10, 0x1

    iput v10, v9, Lxry;->b:I

    .line 255
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v2

    .line 256
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v9, v8, Laawz;->b:Laaxe;

    check-cast v9, Lxry;

    iget v10, v9, Lxry;->b:I

    const/high16 v11, 0x40000

    or-int/2addr v10, v11

    iput v10, v9, Lxry;->b:I

    iput v2, v9, Lxry;->w:I

    .line 257
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    iget v9, v2, Lxry;->b:I

    or-int v9, v9, v20

    iput v9, v2, Lxry;->b:I

    iput-boolean v1, v2, Lxry;->y:Z

    .line 258
    invoke-static {v3, v4}, Lfhf;->bx(Lrmc;Z)Lxuo;

    move-result-object v1

    .line 259
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 260
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->u:Lxuo;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v19

    iput v1, v2, Lxry;->b:I

    .line 261
    invoke-static {v5}, Lfhf;->bw(Ljava/lang/String;)Lxpt;

    move-result-object v1

    .line 262
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxry;

    .line 263
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v2, Lxry;->z:Lxpt;

    iget v1, v2, Lxry;->b:I

    or-int v1, v1, v18

    iput v1, v2, Lxry;->b:I

    .line 264
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v1, v8, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 265
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v2, v1, Lxry;->b:I

    or-int v2, v2, v16

    iput v2, v1, Lxry;->b:I

    iput-object v6, v1, Lxry;->F:Ljava/lang/String;

    .line 266
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v1, v8, Laawz;->b:Laaxe;

    check-cast v1, Lxry;

    .line 267
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v7, v1, Lxry;->v:Lxup;

    iget v2, v1, Lxry;->b:I

    const/high16 v3, 0x20000

    or-int/2addr v2, v3

    iput v2, v1, Lxry;->b:I

    const/4 v2, 0x0

    .line 268
    invoke-virtual {v0, v8, v2}, Licb;->l(Laawz;Z)V

    :goto_5
    move/from16 v5, v25

    goto :goto_6

    :cond_2b
    const/4 v2, 0x0

    sget-object v0, Licc;->f:Lxhg;

    .line 269
    sget-object v5, Lood;->a:Lood;

    invoke-virtual {v0, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object v0

    const/16 v5, 0xb5

    invoke-interface {v0, v4, v3, v5, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v3, "unhandled metricsType: %s"

    invoke-interface {v0, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    move v5, v2

    :goto_6
    return v5
.end method
