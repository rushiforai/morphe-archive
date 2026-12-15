.class public final Lico;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field public static final a:Ljava/lang/String;

.field public static final b:Ljava/lang/String;

.field public static final c:Ljava/lang/String;

.field public static final d:Ljava/lang/String;

.field public static final e:Ljava/lang/String;

.field public static final f:Ljava/lang/String;

.field public static final g:Ljava/lang/String;

.field public static final h:Ljava/lang/String;

.field public static final i:Ljava/lang/String;

.field public static final j:Ljava/lang/String;

.field public static final k:Ljava/lang/String;

.field private static final l:Lxhg;

.field private static final m:Lzof;


# instance fields
.field private final n:Lscd;

.field private final o:Ljava/util/Set;

.field private p:Lzoh;

.field private q:Lscx;

.field private r:Lscx;

.field private s:J

.field private t:Ljava/lang/String;

.field private u:Lics;

.field private v:I

.field private final w:Lscn;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/trainingcache/materializer/WritingToolsCandidatesMaterializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lico;->l:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lzof;->a:Lzof;

    .line 10
    .line 11
    sput-object v0, Lico;->m:Lzof;

    .line 12
    .line 13
    iget-object v1, v0, Lzof;->b:Ljava/lang/String;

    .line 14
    .line 15
    sput-object v1, Lico;->a:Ljava/lang/String;

    .line 16
    .line 17
    iget-object v1, v0, Lzof;->c:Ljava/lang/String;

    .line 18
    .line 19
    sput-object v1, Lico;->b:Ljava/lang/String;

    .line 20
    .line 21
    iget-object v1, v0, Lzof;->d:Ljava/lang/String;

    .line 22
    .line 23
    sput-object v1, Lico;->c:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v1, v0, Lzof;->e:Ljava/lang/String;

    .line 26
    .line 27
    sput-object v1, Lico;->d:Ljava/lang/String;

    .line 28
    .line 29
    iget-object v1, v0, Lzof;->f:Ljava/lang/String;

    .line 30
    .line 31
    sput-object v1, Lico;->e:Ljava/lang/String;

    .line 32
    .line 33
    iget-object v1, v0, Lzof;->g:Ljava/lang/String;

    .line 34
    .line 35
    sput-object v1, Lico;->f:Ljava/lang/String;

    .line 36
    .line 37
    iget-object v1, v0, Lzof;->h:Ljava/lang/String;

    .line 38
    .line 39
    sput-object v1, Lico;->g:Ljava/lang/String;

    .line 40
    .line 41
    iget-object v1, v0, Lzof;->i:Ljava/lang/String;

    .line 42
    .line 43
    sput-object v1, Lico;->h:Ljava/lang/String;

    .line 44
    .line 45
    iget-object v1, v0, Lzof;->j:Ljava/lang/String;

    .line 46
    .line 47
    sput-object v1, Lico;->i:Ljava/lang/String;

    .line 48
    .line 49
    iget-object v1, v0, Lzof;->k:Ljava/lang/String;

    .line 50
    .line 51
    sput-object v1, Lico;->j:Ljava/lang/String;

    .line 52
    .line 53
    iget-object v0, v0, Lzof;->l:Ljava/lang/String;

    .line 54
    .line 55
    sput-object v0, Lico;->k:Ljava/lang/String;

    .line 56
    .line 57
    return-void
.end method

.method public constructor <init>(Lscn;)V
    .locals 2

    .line 1
    new-instance v0, Lscd;

    .line 2
    .line 3
    sget-object v1, Lnhz;->a:Lmph;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lscd;-><init>(Lmph;)V

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    new-instance v1, Ljava/util/HashSet;

    .line 12
    .line 13
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lico;->o:Ljava/util/Set;

    .line 17
    .line 18
    const-string v1, ""

    .line 19
    .line 20
    iput-object v1, p0, Lico;->t:Ljava/lang/String;

    .line 21
    .line 22
    iput-object p1, p0, Lico;->w:Lscn;

    .line 23
    .line 24
    iput-object v0, p0, Lico;->n:Lscd;

    .line 25
    .line 26
    return-void
.end method

.method private final f(Lzoj;J)Lics;
    .locals 2

    .line 1
    invoke-static {p1}, Lics;->a(Lzoj;)Lics;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p1}, Lics;->r()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    const-wide/16 v0, 0x0

    .line 12
    .line 13
    cmp-long p1, p2, v0

    .line 14
    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    new-instance p1, Lics;

    .line 18
    .line 19
    const-string p0, ""

    .line 20
    .line 21
    invoke-direct {p1, p0, p0}, Lics;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p1, p0, Lico;->u:Lics;

    .line 26
    .line 27
    if-nez p1, :cond_1

    .line 28
    .line 29
    iget-object p1, p0, Lico;->w:Lscn;

    .line 30
    .line 31
    invoke-static {p1, p2, p3}, Lics;->s(Lscn;J)Lics;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    iput-object p1, p0, Lico;->u:Lics;

    .line 36
    .line 37
    :cond_1
    :goto_0
    return-object p1
.end method

.method private final g(Lzoj;Ljava/lang/String;Lics;Ljava/lang/String;)Lwyx;
    .locals 26

    move-object/from16 v0, p0

    move-object/from16 v1, p3

    .line 1
    new-instance v2, Ljava/util/ArrayList;

    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    move-object/from16 v3, p1

    iget-object v3, v3, Lzoj;->c:Laaxu;

    .line 2
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v3

    const/4 v4, 0x0

    move-object v5, v4

    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_9

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lznt;

    iget v7, v6, Lznt;->c:I

    invoke-static {v7}, Lzvx;->l(I)I

    move-result v8

    if-eqz v8, :cond_8

    add-int/lit8 v8, v8, -0x1

    const/16 v9, 0x11

    if-eq v8, v9, :cond_5

    packed-switch v8, :pswitch_data_0

    goto/16 :goto_5

    :pswitch_0
    if-eqz v5, :cond_6

    const/16 v8, 0xd

    if-ne v7, v8, :cond_0

    .line 3
    iget-object v6, v6, Lznt;->d:Ljava/lang/Object;

    .line 4
    check-cast v6, Lzns;

    goto :goto_1

    .line 5
    :cond_0
    sget-object v6, Lzns;->a:Lzns;

    .line 6
    :goto_1
    iget v7, v6, Lzns;->e:I

    iget v8, v5, Licn;->c:I

    if-ne v7, v8, :cond_7

    iget-object v7, v6, Lzns;->f:Ljava/lang/String;

    iput-object v7, v5, Licn;->f:Ljava/lang/String;

    iget v7, v6, Lzns;->b:I

    and-int/lit8 v7, v7, 0x20

    if-eqz v7, :cond_7

    iget v7, v6, Lzns;->h:I

    .line 7
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v7

    iput-object v7, v5, Licn;->g:Ljava/lang/Integer;

    iget-object v7, v5, Licn;->e:Ljava/util/Set;

    iget v6, v6, Lzns;->h:I

    .line 8
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    invoke-interface {v7, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    goto :goto_5

    :pswitch_1
    if-eqz v5, :cond_6

    const/16 v8, 0xc

    if-ne v7, v8, :cond_1

    .line 9
    iget-object v6, v6, Lznt;->d:Ljava/lang/Object;

    .line 10
    check-cast v6, Lzoa;

    goto :goto_2

    .line 11
    :cond_1
    sget-object v6, Lzoa;->a:Lzoa;

    .line 12
    :goto_2
    iget v6, v6, Lzoa;->d:I

    .line 13
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    iget-object v7, v5, Licn;->e:Ljava/util/Set;

    invoke-interface {v7, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    goto :goto_5

    :pswitch_2
    if-eqz v5, :cond_6

    const/16 v8, 0xb

    if-ne v7, v8, :cond_2

    .line 14
    iget-object v6, v6, Lznt;->d:Ljava/lang/Object;

    .line 15
    check-cast v6, Lznz;

    goto :goto_3

    .line 16
    :cond_2
    sget-object v6, Lznz;->a:Lznz;

    .line 17
    :goto_3
    iget-object v7, v5, Licn;->d:Ljava/util/List;

    iget-object v6, v6, Lznz;->h:Laaxu;

    .line 18
    invoke-interface {v7, v6}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    goto :goto_5

    :pswitch_3
    if-eqz v5, :cond_3

    .line 19
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_3
    iget v5, v6, Lznt;->c:I

    const/16 v7, 0xa

    if-ne v5, v7, :cond_4

    iget-object v5, v6, Lznt;->d:Ljava/lang/Object;

    .line 20
    check-cast v5, Lzny;

    goto :goto_4

    .line 21
    :cond_4
    sget-object v5, Lzny;->a:Lzny;

    .line 22
    :goto_4
    new-instance v6, Licn;

    iget v7, v0, Lico;->v:I

    add-int/lit8 v8, v7, 0x1

    iput v8, v0, Lico;->v:I

    iget-object v8, v5, Lzny;->h:Ljava/lang/String;

    iget v5, v5, Lzny;->d:I

    .line 23
    invoke-direct {v6, v7, v8, v5}, Licn;-><init>(ILjava/lang/String;I)V

    move-object v5, v6

    goto :goto_5

    :cond_5
    if-eqz v5, :cond_6

    .line 24
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_6
    move-object v5, v4

    :cond_7
    :goto_5
    goto/16 :goto_0

    .line 25
    :cond_8
    throw v4

    :cond_9
    if-eqz v5, :cond_a

    .line 26
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_a
    new-instance v3, Lwys;

    const/4 v4, 0x4

    .line 27
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v4

    const/4 v6, 0x0

    :goto_6
    if-ge v6, v4, :cond_11

    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    .line 28
    check-cast v7, Licn;

    .line 29
    iget-object v8, v7, Licn;->d:Ljava/util/List;

    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_10

    const/4 v9, 0x0

    .line 30
    :goto_7
    invoke-interface {v8}, Ljava/util/List;->size()I

    move-result v10

    if-ge v9, v10, :cond_10

    .line 31
    invoke-interface {v8, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/lang/String;

    .line 32
    iget-object v11, v7, Licn;->g:Ljava/lang/Integer;

    if-eqz v11, :cond_b

    .line 33
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    move-result v11

    if-ne v11, v9, :cond_c

    goto :goto_8

    .line 34
    :cond_b
    iget-object v11, v7, Licn;->f:Ljava/lang/String;

    if-eqz v11, :cond_c

    invoke-virtual {v11, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_c

    :goto_8
    const/4 v11, 0x1

    goto :goto_9

    :cond_c
    const/4 v11, 0x0

    :goto_9
    if-nez v11, :cond_d

    .line 35
    iget-object v13, v7, Licn;->e:Ljava/util/Set;

    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v14

    invoke-interface {v13, v14}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_d

    const/4 v13, 0x0

    goto :goto_a

    :cond_d
    const/4 v13, 0x1

    :goto_a
    iget-wide v14, v0, Lico;->s:J

    .line 36
    invoke-static {v14, v15}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    move-result-object v14

    iget v15, v7, Licn;->a:I

    iget-object v5, v7, Licn;->b:Ljava/lang/String;

    iget v12, v7, Licn;->c:I

    .line 37
    sget-object v17, Laeiu;->a:Laeiu;

    .line 38
    invoke-virtual/range {v17 .. v17}, Laaxe;->n()Laawz;

    move-result-object v0

    move-object/from16 v17, v2

    move-object/from16 v2, p4

    .line 39
    invoke-static {v0, v2}, Lsdb;->j(Laawz;Ljava/lang/String;)V

    sget-object v2, Lico;->a:Ljava/lang/String;

    .line 40
    sget-object v18, Laeir;->a:Laeir;

    move/from16 v19, v4

    .line 41
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 42
    sget-object v20, Laeio;->a:Laeio;

    move-object/from16 v21, v5

    .line 43
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 44
    invoke-static {v14}, Laawg;->u(Ljava/lang/String;)Laawg;

    move-result-object v14

    invoke-virtual {v5, v14}, Laawz;->dd(Laawg;)V

    .line 45
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v14, v4, Laawz;->b:Laaxe;

    .line 46
    check-cast v14, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeio;

    .line 47
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v14, Laeir;->c:Ljava/lang/Object;

    const/4 v5, 0x1

    iput v5, v14, Laeir;->b:I

    .line 48
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 49
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->b:Ljava/lang/String;

    .line 50
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 51
    sget-object v5, Laeiw;->a:Laeiw;

    .line 52
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v14

    move-object/from16 v23, v5

    move/from16 v22, v6

    int-to-long v5, v15

    .line 53
    invoke-virtual {v14, v5, v6}, Laawz;->dh(J)V

    .line 54
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 55
    check-cast v5, Laeir;

    invoke-virtual {v14}, Laawz;->J()Laaxe;

    move-result-object v6

    check-cast v6, Laeiw;

    .line 56
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v6, v5, Laeir;->c:Ljava/lang/Object;

    const/4 v6, 0x3

    iput v6, v5, Laeir;->b:I

    .line 57
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 58
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->c:Ljava/lang/String;

    .line 59
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 60
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 61
    invoke-static/range {v21 .. v21}, Laawg;->u(Ljava/lang/String;)Laawg;

    move-result-object v14

    invoke-virtual {v5, v14}, Laawz;->dd(Laawg;)V

    .line 62
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v14, v4, Laawz;->b:Laaxe;

    .line 63
    check-cast v14, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeio;

    .line 64
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v14, Laeir;->c:Ljava/lang/Object;

    const/4 v5, 0x1

    iput v5, v14, Laeir;->b:I

    .line 65
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 66
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->d:Ljava/lang/String;

    .line 67
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 68
    invoke-virtual/range {v23 .. v23}, Laaxe;->n()Laawz;

    move-result-object v5

    int-to-long v14, v12

    .line 69
    invoke-virtual {v5, v14, v15}, Laawz;->dh(J)V

    .line 70
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v12, v4, Laawz;->b:Laaxe;

    .line 71
    check-cast v12, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeiw;

    .line 72
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v12, Laeir;->c:Ljava/lang/Object;

    iput v6, v12, Laeir;->b:I

    .line 73
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 74
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->e:Ljava/lang/String;

    .line 75
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 76
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 77
    invoke-static {v10}, Laawg;->u(Ljava/lang/String;)Laawg;

    move-result-object v10

    invoke-virtual {v5, v10}, Laawz;->dd(Laawg;)V

    .line 78
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v10, v4, Laawz;->b:Laaxe;

    .line 79
    check-cast v10, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeio;

    .line 80
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v10, Laeir;->c:Ljava/lang/Object;

    const/4 v5, 0x1

    iput v5, v10, Laeir;->b:I

    .line 81
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 82
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->f:Ljava/lang/String;

    .line 83
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 84
    invoke-virtual/range {v23 .. v23}, Laaxe;->n()Laawz;

    move-result-object v5

    int-to-long v14, v9

    .line 85
    invoke-virtual {v5, v14, v15}, Laawz;->dh(J)V

    .line 86
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v10, v4, Laawz;->b:Laaxe;

    .line 87
    check-cast v10, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeiw;

    .line 88
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v10, Laeir;->c:Ljava/lang/Object;

    iput v6, v10, Laeir;->b:I

    .line 89
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 90
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->g:Ljava/lang/String;

    .line 91
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 92
    invoke-virtual/range {v23 .. v23}, Laaxe;->n()Laawz;

    move-result-object v5

    const-wide/16 v14, 0x0

    const-wide/16 v24, 0x1

    const/4 v10, 0x1

    if-eq v10, v13, :cond_e

    move-wide v12, v14

    goto :goto_b

    :cond_e
    move-wide/from16 v12, v24

    .line 93
    :goto_b
    invoke-virtual {v5, v12, v13}, Laawz;->dh(J)V

    .line 94
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v10, v4, Laawz;->b:Laaxe;

    .line 95
    check-cast v10, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeiw;

    .line 96
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v10, Laeir;->c:Ljava/lang/Object;

    iput v6, v10, Laeir;->b:I

    .line 97
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 98
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->h:Ljava/lang/String;

    .line 99
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 100
    invoke-virtual/range {v23 .. v23}, Laaxe;->n()Laawz;

    move-result-object v5

    const/4 v10, 0x1

    if-ne v10, v11, :cond_f

    move-wide/from16 v14, v24

    .line 101
    :cond_f
    invoke-virtual {v5, v14, v15}, Laawz;->dh(J)V

    .line 102
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v10, v4, Laawz;->b:Laaxe;

    .line 103
    check-cast v10, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeiw;

    .line 104
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v10, Laeir;->c:Ljava/lang/Object;

    iput v6, v10, Laeir;->b:I

    .line 105
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 106
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->i:Ljava/lang/String;

    .line 107
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 108
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 109
    invoke-static/range {p2 .. p2}, Laawg;->u(Ljava/lang/String;)Laawg;

    move-result-object v6

    invoke-virtual {v5, v6}, Laawz;->dd(Laawg;)V

    .line 110
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 111
    check-cast v6, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeio;

    .line 112
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v6, Laeir;->c:Ljava/lang/Object;

    const/4 v5, 0x1

    iput v5, v6, Laeir;->b:I

    .line 113
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 114
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->j:Ljava/lang/String;

    .line 115
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 116
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    move-result-object v5

    iget-object v6, v1, Lics;->a:Ljava/lang/String;

    .line 117
    invoke-static {v6}, Laawg;->u(Ljava/lang/String;)Laawg;

    move-result-object v6

    invoke-virtual {v5, v6}, Laawz;->dd(Laawg;)V

    .line 118
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 119
    check-cast v6, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeio;

    .line 120
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v6, Laeir;->c:Ljava/lang/Object;

    const/4 v5, 0x1

    iput v5, v6, Laeir;->b:I

    .line 121
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 122
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    sget-object v2, Lico;->k:Ljava/lang/String;

    .line 123
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 124
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    move-result-object v5

    iget-object v6, v1, Lics;->b:Ljava/lang/String;

    .line 125
    invoke-static {v6}, Laawg;->u(Ljava/lang/String;)Laawg;

    move-result-object v6

    invoke-virtual {v5, v6}, Laawz;->dd(Laawg;)V

    .line 126
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 127
    check-cast v6, Laeir;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Laeio;

    .line 128
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v6, Laeir;->c:Ljava/lang/Object;

    const/4 v5, 0x1

    iput v5, v6, Laeir;->b:I

    .line 129
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Laeir;

    .line 130
    invoke-virtual {v0, v2, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 131
    sget-object v2, Laeip;->a:Laeip;

    .line 132
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 133
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 134
    check-cast v4, Laeip;

    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Laeiu;

    .line 135
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v4, Laeip;->c:Laeiu;

    iget v0, v4, Laeip;->b:I

    const/16 v16, 0x1

    or-int/lit8 v0, v0, 0x1

    iput v0, v4, Laeip;->b:I

    .line 136
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Laeip;

    .line 137
    invoke-virtual {v3, v0}, Lwys;->h(Ljava/lang/Object;)V

    add-int/lit8 v9, v9, 0x1

    move-object/from16 v0, p0

    move-object/from16 v2, v17

    move/from16 v4, v19

    move/from16 v6, v22

    goto/16 :goto_7

    :cond_10
    move-object/from16 v17, v2

    move/from16 v19, v4

    move/from16 v22, v6

    add-int/lit8 v6, v22, 0x1

    move-object/from16 v0, p0

    move-object/from16 v2, v17

    move/from16 v4, v19

    goto/16 :goto_6

    .line 138
    :cond_11
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    move-result-object v0

    return-object v0

    :pswitch_data_0
    .packed-switch 0x8
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private final h()V
    .locals 3

    .line 1
    iget-object v0, p0, Lico;->r:Lscx;

    .line 2
    .line 3
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Lico;->r:Lscx;

    .line 8
    .line 9
    const-wide/16 v1, 0x0

    .line 10
    .line 11
    iput-wide v1, p0, Lico;->s:J

    .line 12
    .line 13
    const-string v1, ""

    .line 14
    .line 15
    iput-object v1, p0, Lico;->t:Ljava/lang/String;

    .line 16
    .line 17
    iput-object v0, p0, Lico;->u:Lics;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput v0, p0, Lico;->v:I

    .line 21
    .line 22
    return-void
.end method

.method private static i(JLscn;)Ljava/lang/String;
    .locals 4

    .line 1
    sget-object v0, Lsac;->e:Lsac;

    .line 2
    .line 3
    invoke-virtual {p2, v0, p0, p1}, Lscn;->j(Lrdg;J)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-interface {p2}, Ljava/util/List;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_2

    .line 12
    .line 13
    new-instance v0, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Lscw;

    .line 33
    .line 34
    invoke-virtual {v1}, Lscw;->b()Laayi;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Lzct;

    .line 39
    .line 40
    iget-object v1, v1, Lzct;->b:Laaxu;

    .line 41
    .line 42
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-eqz v2, :cond_0

    .line 51
    .line 52
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    check-cast v2, Lzcs;

    .line 57
    .line 58
    iget-object v2, v2, Lzcs;->c:Laawg;

    .line 59
    .line 60
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_0
    goto :goto_0

    .line 65
    :cond_1
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result p2

    .line 69
    if-nez p2, :cond_2

    .line 70
    .line 71
    sget-object p2, Lzcn;->a:Lzcn;

    .line 72
    .line 73
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 74
    .line 75
    .line 76
    move-result-object p2

    .line 77
    invoke-virtual {p2}, Laawz;->O()V

    .line 78
    .line 79
    .line 80
    iget-object v1, p2, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast v1, Lzcn;

    .line 83
    .line 84
    iget v2, v1, Lzcn;->b:I

    .line 85
    .line 86
    or-int/lit8 v2, v2, 0x1

    .line 87
    .line 88
    iput v2, v1, Lzcn;->b:I

    .line 89
    .line 90
    iput-wide p0, v1, Lzcn;->c:J

    .line 91
    .line 92
    invoke-virtual {p2, v0}, Laawz;->bO(Ljava/lang/Iterable;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    check-cast p2, Lzcn;

    .line 100
    .line 101
    :try_start_0
    invoke-virtual {p2}, Laavp;->j()[B

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    invoke-static {p2}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/InputProcessUtils;->applyInputActions([B)[B

    .line 106
    .line 107
    .line 108
    move-result-object p2

    .line 109
    if-eqz p2, :cond_2

    .line 110
    .line 111
    array-length v0, p2

    .line 112
    if-lez v0, :cond_2

    .line 113
    .line 114
    invoke-static {}, Laawt;->a()Laawt;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    sget-object v1, Lzcp;->a:Lzcp;

    .line 119
    .line 120
    invoke-static {v1, p2, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 121
    .line 122
    .line 123
    move-result-object p2

    .line 124
    check-cast p2, Lzcp;

    .line 125
    .line 126
    if-eqz p2, :cond_2

    .line 127
    .line 128
    iget-object v0, p2, Lzcp;->c:Ljava/lang/String;

    .line 129
    .line 130
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 131
    .line 132
    .line 133
    move-result v0

    .line 134
    if-nez v0, :cond_2

    .line 135
    .line 136
    iget-object p0, p2, Lzcp;->c:Ljava/lang/String;
    :try_end_0
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_1
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 137
    .line 138
    goto :goto_3

    .line 139
    :catch_0
    move-exception p2

    .line 140
    goto :goto_2

    .line 141
    :catch_1
    move-exception p2

    .line 142
    goto :goto_2

    .line 143
    :catch_2
    move-exception p2

    .line 144
    :goto_2
    sget-object v0, Lico;->l:Lxhg;

    .line 145
    .line 146
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    check-cast v0, Lxhd;

    .line 151
    .line 152
    invoke-interface {v0, p2}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 153
    .line 154
    .line 155
    move-result-object p2

    .line 156
    check-cast p2, Lxhd;

    .line 157
    .line 158
    const/16 v0, 0x166

    .line 159
    .line 160
    const-string v1, "WritingToolsCandidatesMaterializer.java"

    .line 161
    .line 162
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/trainingcache/materializer/WritingToolsCandidatesMaterializer"

    .line 163
    .line 164
    const-string v3, "extractGroundTruth"

    .line 165
    .line 166
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 167
    .line 168
    .line 169
    move-result-object p2

    .line 170
    check-cast p2, Lxhd;

    .line 171
    .line 172
    const-string v0, "Failed to apply input actions for session %d"

    .line 173
    .line 174
    invoke-interface {p2, v0, p0, p1}, Lxhd;->v(Ljava/lang/String;J)V

    .line 175
    .line 176
    .line 177
    :cond_2
    const-string p0, ""

    .line 178
    .line 179
    :goto_3
    return-object p0
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 8

    .line 1
    iget-object v0, p0, Lico;->q:Lscx;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    :goto_0
    iget-object v1, p0, Lico;->r:Lscx;

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    invoke-interface {v1}, Lscx;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Lico;->r:Lscx;

    .line 16
    .line 17
    invoke-interface {v1}, Lscx;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lscw;

    .line 22
    .line 23
    invoke-virtual {v1}, Lscw;->b()Laayi;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Lzoj;

    .line 28
    .line 29
    iget-object v3, p0, Lico;->t:Ljava/lang/String;

    .line 30
    .line 31
    iget-wide v4, p0, Lico;->s:J

    .line 32
    .line 33
    invoke-direct {p0, v2, v4, v5}, Lico;->f(Lzoj;J)Lics;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    iget-object v1, v1, Lscw;->a:Lj$/time/Instant;

    .line 38
    .line 39
    invoke-static {v1}, Lsdb;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-direct {p0, v2, v3, v4, v1}, Lico;->g(Lzoj;Ljava/lang/String;Lics;Ljava/lang/String;)Lwyx;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-nez v2, :cond_4

    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_0
    invoke-direct {p0}, Lico;->h()V

    .line 55
    .line 56
    .line 57
    :cond_1
    invoke-interface {v0}, Lscx;->hasNext()Z

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    if-nez v1, :cond_2

    .line 62
    .line 63
    sget-object p0, Lxed;->a:Lwyx;

    .line 64
    .line 65
    goto :goto_2

    .line 66
    :cond_2
    invoke-interface {v0}, Lscx;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    check-cast v1, Lscw;

    .line 71
    .line 72
    iget-wide v2, v1, Lscw;->b:J

    .line 73
    .line 74
    const-wide/16 v4, 0x0

    .line 75
    .line 76
    cmp-long v6, v2, v4

    .line 77
    .line 78
    const/4 v7, 0x0

    .line 79
    if-nez v6, :cond_3

    .line 80
    .line 81
    iput-wide v4, p0, Lico;->s:J

    .line 82
    .line 83
    iput v7, p0, Lico;->v:I

    .line 84
    .line 85
    iget-object v2, p0, Lico;->w:Lscn;

    .line 86
    .line 87
    invoke-static {v4, v5, v2}, Lico;->i(JLscn;)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    invoke-virtual {v1}, Lscw;->b()Laayi;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    check-cast v3, Lzoj;

    .line 96
    .line 97
    invoke-direct {p0, v3, v4, v5}, Lico;->f(Lzoj;J)Lics;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    iget-object v1, v1, Lscw;->a:Lj$/time/Instant;

    .line 102
    .line 103
    invoke-static {v1}, Lsdb;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    invoke-direct {p0, v3, v2, v4, v1}, Lico;->g(Lzoj;Ljava/lang/String;Lics;Ljava/lang/String;)Lwyx;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    if-nez v2, :cond_4

    .line 116
    .line 117
    :goto_1
    invoke-static {v1}, Lccz;->B(Lwyx;)Lwyx;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    goto :goto_2

    .line 122
    :cond_3
    iget-object v1, p0, Lico;->o:Ljava/util/Set;

    .line 123
    .line 124
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    invoke-interface {v1, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    if-eqz v1, :cond_4

    .line 133
    .line 134
    iput-wide v2, p0, Lico;->s:J

    .line 135
    .line 136
    iget-object v1, p0, Lico;->w:Lscn;

    .line 137
    .line 138
    invoke-static {v2, v3, v1}, Lico;->i(JLscn;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    iput-object v4, p0, Lico;->t:Ljava/lang/String;

    .line 143
    .line 144
    iput v7, p0, Lico;->v:I

    .line 145
    .line 146
    sget-object v4, Lrdz;->a:Lrdz;

    .line 147
    .line 148
    invoke-static {v2, v3}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    filled-new-array {v2}, [Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v2

    .line 156
    const-string v3, "_session_id"

    .line 157
    .line 158
    invoke-static {v3, v4, v2}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    invoke-virtual {v2, v7}, Laalq;->j(Z)V

    .line 163
    .line 164
    .line 165
    new-instance v3, Lrea;

    .line 166
    .line 167
    invoke-direct {v3, v2}, Lrea;-><init>(Laalq;)V

    .line 168
    .line 169
    .line 170
    sget-object v2, Lsac;->r:Lsac;

    .line 171
    .line 172
    invoke-virtual {v1, v2, v3}, Lscn;->f(Lrdg;Lrea;)Lscx;

    .line 173
    .line 174
    .line 175
    move-result-object v1

    .line 176
    iput-object v1, p0, Lico;->r:Lscx;

    .line 177
    .line 178
    :cond_4
    goto/16 :goto_0

    .line 179
    .line 180
    :cond_5
    sget-object p0, Lxed;->a:Lwyx;

    .line 181
    .line 182
    :goto_2
    return-object p0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 1

    .line 1
    iget-object p1, p0, Lico;->o:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/Set;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lico;->h()V

    .line 7
    .line 8
    .line 9
    if-eqz p2, :cond_0

    .line 10
    .line 11
    array-length p1, p2

    .line 12
    if-lez p1, :cond_0

    .line 13
    .line 14
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    sget-object p3, Lzoh;->a:Lzoh;

    .line 19
    .line 20
    invoke-static {p3, p2, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lzoh;

    .line 25
    .line 26
    iput-object p1, p0, Lico;->p:Lzoh;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 27
    .line 28
    :catch_0
    :cond_0
    iget-object p1, p0, Lico;->p:Lzoh;

    .line 29
    .line 30
    if-eqz p1, :cond_2

    .line 31
    .line 32
    iget p2, p1, Lzoh;->b:I

    .line 33
    .line 34
    and-int/lit8 p2, p2, 0x1

    .line 35
    .line 36
    if-eqz p2, :cond_2

    .line 37
    .line 38
    iget-object p2, p0, Lico;->w:Lscn;

    .line 39
    .line 40
    sget-object p3, Lsac;->r:Lsac;

    .line 41
    .line 42
    iget-object p1, p1, Lzoh;->c:Lznh;

    .line 43
    .line 44
    if-nez p1, :cond_1

    .line 45
    .line 46
    sget-object p1, Lznh;->a:Lznh;

    .line 47
    .line 48
    :cond_1
    iget-object v0, p0, Lico;->n:Lscd;

    .line 49
    .line 50
    invoke-virtual {p2, p3, p1, v0}, Lscn;->n(Lrdg;Laayi;Lscd;)Lscx;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    iput-object p1, p0, Lico;->q:Lscx;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_2
    iget-object p1, p0, Lico;->w:Lscn;

    .line 58
    .line 59
    sget-object p2, Lsac;->r:Lsac;

    .line 60
    .line 61
    invoke-virtual {p1, p2}, Lscn;->a(Lrdg;)Lscx;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    iput-object p1, p0, Lico;->q:Lscx;

    .line 66
    .line 67
    :goto_0
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lico;->o:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lico;->h()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lico;->q:Lscx;

    .line 10
    .line 11
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lico;->q:Lscx;

    .line 16
    .line 17
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2, p3}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
