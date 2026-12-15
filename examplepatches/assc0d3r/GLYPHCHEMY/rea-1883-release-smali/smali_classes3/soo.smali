.class public final Lsoo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsnw;


# static fields
.field public static final a:Lwsg;

.field private static final b:Lxhg;


# instance fields
.field private final c:Lj$/util/Optional;

.field private final d:Ltdy;

.field private final e:Ljava/lang/String;

.field private final f:Lsoj;

.field private final g:Lwcx;

.field private final h:Lvon;

.field private final i:Lsl;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/genericphrases/GenericPhrasesSource"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsoo;->b:Lxhg;

    .line 8
    .line 9
    const-string v0, " "

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lsoo;->a:Lwsg;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Lj$/util/Optional;Lsoj;Lsl;Ltdy;Ljava/lang/String;Lvon;Lwcx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsoo;->c:Lj$/util/Optional;

    .line 5
    .line 6
    iput-object p2, p0, Lsoo;->f:Lsoj;

    .line 7
    .line 8
    iput-object p3, p0, Lsoo;->i:Lsl;

    .line 9
    .line 10
    iput-object p5, p0, Lsoo;->e:Ljava/lang/String;

    .line 11
    .line 12
    iput-object p4, p0, Lsoo;->d:Ltdy;

    .line 13
    .line 14
    iput-object p6, p0, Lsoo;->h:Lvon;

    .line 15
    .line 16
    iput-object p7, p0, Lsoo;->g:Lwcx;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final synthetic a(Lesx;)Lwze;
    .locals 0

    .line 1
    sget-object p0, Lxei;->b:Lwze;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lesx;ILjava/lang/String;Lwyx;)Lablw;
    .locals 17

    move-object/from16 v0, p0

    .line 1
    iget-object v1, v0, Lsoo;->e:Ljava/lang/String;

    const-string v2, "enhanced-voice-dictation-corrections"

    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    const-string v3, "getContextInput"

    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/genericphrases/GenericPhrasesSource"

    const-string v5, "GenericPhrasesSource.java"

    if-eqz v2, :cond_0

    sget-object v2, Lspg;->h:Lomh;

    .line 2
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Boolean;

    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v2

    if-nez v2, :cond_0

    sget-object v0, Lsoo;->b:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 3
    check-cast v0, Lxhd;

    const/16 v1, 0x61

    invoke-interface {v0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Stronger boost is disabled. [SD]"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 4
    sget-object v0, Lablw;->a:Lablw;

    return-object v0

    :cond_0
    iget-object v2, v0, Lsoo;->i:Lsl;

    .line 5
    invoke-virtual {v2}, Lsl;->i()Z

    move-result v2

    if-eqz v2, :cond_b

    move-object/from16 v2, p1

    iget-boolean v2, v2, Lesx;->w:Z

    if-eqz v2, :cond_a

    iget-object v2, v0, Lsoo;->c:Lj$/util/Optional;

    .line 6
    invoke-virtual {v2}, Lj$/util/Optional;->isEmpty()Z

    move-result v6

    if-eqz v6, :cond_1

    sget-object v2, Lsoo;->b:Lxhg;

    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    move-result-object v2

    .line 7
    check-cast v2, Lxhd;

    const-string v6, "getPastCorrectionsData"

    const/16 v7, 0xd2

    invoke-interface {v2, v4, v6, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v6, "Past corrections are not available. [SD]"

    invoke-interface {v2, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 8
    invoke-static {}, Lspe;->a()Lspe;

    move-result-object v2

    goto :goto_0

    .line 9
    :cond_1
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lspf;

    invoke-virtual {v2}, Lspf;->a()Lspe;

    move-result-object v2

    .line 10
    :goto_0
    iget-object v6, v0, Lsoo;->h:Lvon;

    .line 11
    invoke-virtual {v6}, Lvon;->g()Z

    move-result v6

    .line 12
    sget-object v7, Lspg;->b:Lomh;

    .line 13
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Boolean;

    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v7

    if-nez v7, :cond_2

    if-nez v6, :cond_2

    const/4 v7, 0x0

    goto :goto_1

    :cond_2
    const/4 v7, 0x1

    :goto_1
    iget-object v10, v2, Lspe;->a:Lwyx;

    .line 14
    invoke-static {v10}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v11

    new-instance v12, Lpwx;

    const/16 v13, 0x11

    invoke-direct {v12, v13}, Lpwx;-><init>(I)V

    .line 15
    invoke-interface {v11, v12}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    move-result-object v11

    new-instance v12, Lryb;

    const/16 v14, 0xf

    invoke-direct {v12, v14}, Lryb;-><init>(I)V

    .line 16
    invoke-interface {v11, v12}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v11

    .line 17
    sget-object v12, Lwwd;->a:Lj$/util/stream/Collector;

    .line 18
    invoke-interface {v11, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Lwyx;

    .line 19
    invoke-static {v10}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v15

    const/16 p1, 0x1

    new-instance v9, Liaa;

    const/4 v8, 0x2

    invoke-direct {v9, v7, v8}, Liaa;-><init>(ZI)V

    .line 20
    invoke-interface {v15, v9}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    move-result-object v9

    new-instance v15, Lryb;

    invoke-direct {v15, v14}, Lryb;-><init>(I)V

    .line 21
    invoke-interface {v9, v15}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v9

    .line 22
    invoke-interface {v9, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lwyx;

    if-eqz v7, :cond_3

    .line 23
    sget-object v7, Lxed;->a:Lwyx;

    goto :goto_2

    .line 24
    :cond_3
    iget-object v7, v0, Lsoo;->f:Lsoj;

    .line 25
    invoke-virtual {v7}, Lsoj;->a()Lwyx;

    move-result-object v7

    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v7

    sget-object v15, Lsnk;->D:Lomh;

    .line 26
    invoke-interface {v15}, Lomh;->g()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/Long;

    invoke-virtual {v15}, Ljava/lang/Long;->longValue()J

    move-result-wide v14

    invoke-interface {v7, v14, v15}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    move-result-object v7

    new-instance v14, Lryb;

    const/16 v15, 0xe

    invoke-direct {v14, v15}, Lryb;-><init>(I)V

    .line 27
    invoke-interface {v7, v14}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v7

    .line 28
    invoke-interface {v7, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lwyx;

    .line 29
    :goto_2
    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v14

    new-instance v15, Lref;

    const/4 v8, 0x6

    invoke-direct {v15, v2, v8}, Lref;-><init>(Ljava/lang/Object;I)V

    .line 30
    invoke-interface {v14, v15}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    move-result-object v8

    .line 31
    invoke-interface {v8, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lwyx;

    if-eqz v6, :cond_4

    .line 32
    sget-object v6, Lsnk;->F:Lomh;

    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Long;

    goto :goto_3

    .line 33
    :cond_4
    sget-object v6, Lsnk;->D:Lomh;

    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Long;

    .line 34
    :goto_3
    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    move-result-wide v14

    .line 35
    invoke-static {v11, v9, v8}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    move-result-object v6

    .line 36
    invoke-static {v6, v14, v15}, Lswa;->h(Lwyx;J)Lwyx;

    move-result-object v6

    .line 37
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v6

    new-instance v8, Lryb;

    const/16 v9, 0x10

    invoke-direct {v8, v9}, Lryb;-><init>(I)V

    .line 38
    invoke-interface {v6, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v6

    .line 39
    invoke-interface {v6, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lwyx;

    .line 40
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v8

    new-instance v9, Lryb;

    invoke-direct {v9, v13}, Lryb;-><init>(I)V

    invoke-interface {v8, v9}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v8

    invoke-interface {v8}, Lj$/util/stream/Stream;->sorted()Lj$/util/stream/Stream;

    move-result-object v8

    invoke-interface {v8, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lwyx;

    sget-object v9, Lsnk;->g:Lomh;

    .line 41
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/Boolean;

    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v9

    if-eqz v9, :cond_5

    sget-object v9, Lsoo;->b:Lxhg;

    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    move-result-object v9

    .line 42
    check-cast v9, Lxhd;

    const/16 v11, 0xa1

    invoke-interface {v9, v4, v3, v11, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v3

    check-cast v3, Lxhd;

    const-string v4, "GenericPhrasesSource phrases: %s [SD]"

    invoke-interface {v3, v4, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 43
    :cond_5
    invoke-static {v8}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v3

    new-instance v4, Lryb;

    const/16 v5, 0x12

    invoke-direct {v4, v5}, Lryb;-><init>(I)V

    .line 44
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v3

    .line 45
    invoke-interface {v3, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lwyx;

    .line 46
    invoke-static {v8}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    move-result-object v4

    new-instance v5, Lwys;

    const/4 v8, 0x4

    .line 47
    invoke-direct {v5, v8}, Lwym;-><init>(I)V

    new-instance v9, Ljava/util/HashSet;

    .line 48
    invoke-direct {v9}, Ljava/util/HashSet;-><init>()V

    .line 49
    invoke-static {v10}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v10

    new-instance v11, Lryb;

    const/16 v14, 0xf

    invoke-direct {v11, v14}, Lryb;-><init>(I)V

    .line 50
    invoke-interface {v10, v11}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v10

    .line 51
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v11, Lref;

    invoke-direct {v11, v9, v8}, Lref;-><init>(Ljava/lang/Object;I)V

    invoke-interface {v10, v11}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    move-result-object v10

    new-instance v11, Lrve;

    const/4 v14, 0x3

    invoke-direct {v11, v5, v4, v14}, Lrve;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 52
    invoke-interface {v10, v11}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 53
    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v7

    .line 54
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v10, Lref;

    invoke-direct {v10, v9, v8}, Lref;-><init>(Ljava/lang/Object;I)V

    invoke-interface {v7, v10}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    move-result-object v7

    new-instance v9, Lrve;

    invoke-direct {v9, v5, v4, v8}, Lrve;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 55
    invoke-interface {v7, v9}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 56
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    move-result-object v4

    .line 57
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    move-result v5

    const-string v7, "$OOV_CLASS_ENHANCED_VOICE_DICTATION_GENERIC_PHRASE"

    if-eqz v5, :cond_6

    .line 58
    sget-object v5, Lablw;->a:Lablw;

    goto :goto_4

    .line 59
    :cond_6
    sget-object v5, Lablw;->a:Lablw;

    .line 60
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 61
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 62
    check-cast v9, Lablw;

    .line 63
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v10, v9, Lablw;->b:I

    or-int/lit8 v10, v10, 0x1

    iput v10, v9, Lablw;->b:I

    iput-object v1, v9, Lablw;->e:Ljava/lang/String;

    .line 64
    sget-object v9, Lablt;->a:Lablt;

    .line 65
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    .line 66
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 67
    check-cast v10, Lablt;

    .line 68
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v11, v10, Lablt;->b:I

    or-int/lit8 v11, v11, 0x1

    iput v11, v10, Lablt;->b:I

    iput-object v7, v10, Lablt;->c:Ljava/lang/String;

    .line 69
    invoke-virtual {v9, v3}, Laawz;->cS(Ljava/lang/Iterable;)V

    .line 70
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v10, v5, Laawz;->b:Laaxe;

    .line 71
    check-cast v10, Lablw;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Lablt;

    .line 72
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v10, Lablw;->d:Ljava/lang/Object;

    iput v14, v10, Lablw;->c:I

    .line 73
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Lablw;

    .line 74
    :goto_4
    iget-object v2, v2, Lspe;->c:Lj$/util/Optional;

    const/4 v9, 0x0

    .line 75
    invoke-virtual {v6, v9}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lwyx;

    move/from16 v9, p1

    .line 76
    invoke-virtual {v6, v9}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lwyx;

    const/4 v11, 0x2

    .line 77
    invoke-virtual {v6, v11}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Lwyx;

    new-instance v11, Lwza;

    .line 78
    invoke-direct {v11, v8}, Lwza;-><init>(I)V

    .line 79
    invoke-virtual {v10}, Lwyx;->isEmpty()Z

    move-result v16

    if-nez v16, :cond_7

    sget-object v13, Ltdx;->b:Ltdx;

    sget-object v8, Ltdu;->l:Ltdu;

    new-instance v14, Ltdw;

    invoke-direct {v14, v13, v8}, Ltdw;-><init>(Ltdx;Ltdu;)V

    .line 80
    invoke-static {v10}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v8

    new-instance v10, Lsog;

    const/4 v13, 0x2

    invoke-direct {v10, v14, v13}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 81
    invoke-interface {v8, v10}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v8

    sget-object v10, Lwwd;->b:Lj$/util/stream/Collector;

    .line 82
    invoke-interface {v8, v10}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lxaf;

    .line 83
    invoke-virtual {v11, v14, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 84
    :cond_7
    invoke-virtual {v9}, Lwyx;->isEmpty()Z

    move-result v8

    if-nez v8, :cond_8

    sget-object v8, Ltdx;->b:Ltdx;

    sget-object v10, Ltdu;->g:Ltdu;

    new-instance v13, Ltdw;

    invoke-direct {v13, v8, v10}, Ltdw;-><init>(Ltdx;Ltdu;)V

    .line 85
    invoke-static {v9}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v8

    new-instance v9, Lsog;

    const/4 v10, 0x3

    invoke-direct {v9, v13, v10}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 86
    invoke-interface {v8, v9}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v8

    sget-object v9, Lwwd;->b:Lj$/util/stream/Collector;

    .line 87
    invoke-interface {v8, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lxaf;

    .line 88
    invoke-virtual {v11, v13, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 89
    :cond_8
    invoke-virtual {v15}, Lwyx;->isEmpty()Z

    move-result v8

    if-nez v8, :cond_9

    sget-object v8, Ltdx;->c:Ltdx;

    sget-object v9, Ltdu;->d:Ltdu;

    new-instance v10, Ltdw;

    invoke-direct {v10, v8, v9}, Ltdw;-><init>(Ltdx;Ltdu;)V

    .line 90
    invoke-static {v15}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v8

    new-instance v9, Lsog;

    const/4 v13, 0x4

    invoke-direct {v9, v10, v13}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 91
    invoke-interface {v8, v9}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v8

    sget-object v9, Lwwd;->b:Lj$/util/stream/Collector;

    .line 92
    invoke-interface {v8, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lxaf;

    .line 93
    invoke-virtual {v11, v10, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    :cond_9
    iget-object v8, v0, Lsoo;->d:Ltdy;

    const/4 v9, 0x0

    .line 94
    invoke-virtual {v11, v9}, Lwza;->f(Z)Lwze;

    move-result-object v9

    .line 95
    invoke-interface {v8, v9}, Ltdy;->f(Lwze;)V

    .line 96
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v9

    invoke-interface {v8, v2, v9}, Ltdy;->g(Lj$/util/Optional;Lj$/util/Optional;)V

    .line 97
    invoke-static {v5, v1}, Lspi;->a(Lablw;Ljava/lang/String;)V

    .line 98
    invoke-virtual {v3}, Lwyx;->size()I

    move-result v2

    const/4 v10, 0x3

    .line 99
    invoke-interface {v8, v10, v1, v7, v2}, Ltdy;->h(ILjava/lang/String;Ljava/lang/String;I)V

    .line 100
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v2

    new-instance v3, Lryb;

    const/16 v6, 0x11

    invoke-direct {v3, v6}, Lryb;-><init>(I)V

    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v2

    invoke-interface {v2, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lwyx;

    .line 101
    invoke-interface {v8, v2}, Ltdy;->e(Lwyx;)V

    iget-object v0, v0, Lsoo;->g:Lwcx;

    .line 102
    invoke-virtual {v0, v1, v4}, Lwcx;->e(Ljava/lang/String;Lwyx;)V

    move-object v0, v5

    goto :goto_5

    .line 103
    :cond_a
    sget-object v0, Lsoo;->b:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 104
    check-cast v0, Lxhd;

    const/16 v1, 0x6e

    invoke-interface {v0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Personalization is disabled because Gboard setting toggle is off. [SD]"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 105
    sget-object v0, Lablw;->a:Lablw;

    goto :goto_5

    :cond_b
    sget-object v0, Lsoo;->b:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 106
    check-cast v0, Lxhd;

    const/16 v1, 0x68

    invoke-interface {v0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Personalization is disabled because screen is locked. [SD]"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 107
    sget-object v0, Lablw;->a:Lablw;

    :goto_5
    return-object v0
.end method
