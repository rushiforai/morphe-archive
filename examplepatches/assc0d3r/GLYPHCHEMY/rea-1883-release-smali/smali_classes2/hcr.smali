.class public final Lhcr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field private static final a:Lxhg;

.field private static final b:Lzks;


# instance fields
.field private final c:Ljava/util/List;

.field private d:I

.field private e:Z

.field private f:I

.field private g:I

.field private h:I

.field private final i:Lscn;

.field private final j:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/EmojiProfileMaterializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhcr;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lzks;->a:Lzks;

    .line 10
    .line 11
    sput-object v0, Lhcr;->b:Lzks;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lscn;)V
    .locals 3

    .line 1
    new-instance v0, Lacjv;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lhcr;->c:Ljava/util/List;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    iput v1, p0, Lhcr;->d:I

    .line 18
    .line 19
    iput-boolean v1, p0, Lhcr;->e:Z

    .line 20
    .line 21
    sget-object v1, Lhcr;->b:Lzks;

    .line 22
    .line 23
    iget v2, v1, Lzks;->c:I

    .line 24
    .line 25
    iput v2, p0, Lhcr;->f:I

    .line 26
    .line 27
    iget v2, v1, Lzks;->d:I

    .line 28
    .line 29
    iput v2, p0, Lhcr;->g:I

    .line 30
    .line 31
    iget v1, v1, Lzks;->e:I

    .line 32
    .line 33
    iput v1, p0, Lhcr;->h:I

    .line 34
    .line 35
    iput-object p1, p0, Lhcr;->i:Lscn;

    .line 36
    .line 37
    iput-object v0, p0, Lhcr;->j:Lacjv;

    .line 38
    .line 39
    return-void
.end method

.method private static f(II)I
    .locals 0

    .line 1
    if-gtz p0, :cond_0

    .line 2
    .line 3
    move p0, p1

    .line 4
    :cond_0
    return p0
.end method

.method private final g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lj$/util/Optional;
    .locals 41

    move-object/from16 v0, p0

    .line 1
    :try_start_0
    iget-object v1, v0, Lhcr;->j:Lacjv;

    iget v2, v0, Lhcr;->g:I

    int-to-long v5, v2

    iget v2, v0, Lhcr;->f:I

    int-to-long v7, v2

    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    sget-object v11, Lsac;->k:Lsac;

    new-instance v2, Lrym;

    sget-object v9, Lryt;->a:Lryt;

    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v10

    move-object/from16 v3, p2

    move-object/from16 v4, p3

    invoke-direct/range {v2 .. v10}, Lrym;-><init>(Ljava/lang/String;Ljava/lang/String;JJLryt;Lj$/util/Optional;)V

    new-instance v3, Lryn;

    check-cast v1, Lscn;

    .line 2
    invoke-direct {v3, v11, v1, v2}, Lryn;-><init>(Lrdg;Lscn;Lrym;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 3
    :try_start_1
    invoke-interface {v3}, Lryu;->hasNext()Z

    move-result v1

    if-nez v1, :cond_0

    .line 4
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 5
    :try_start_2
    invoke-interface {v3}, Lryu;->close()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    return-object v0

    .line 6
    :cond_0
    :try_start_3
    invoke-virtual {v3}, Lryn;->a()Lryq;

    move-result-object v1

    new-instance v2, Ljava/util/ArrayList;

    iget-object v1, v1, Lryq;->b:Lwyx;

    .line 7
    invoke-virtual {v1}, Lwyx;->size()I

    move-result v4

    invoke-direct {v2, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 8
    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v4

    const/4 v6, 0x0

    :goto_0
    if-ge v6, v4, :cond_2

    invoke-interface {v1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    .line 9
    check-cast v7, Lryr;

    iget-object v7, v7, Lryr;->a:Ljava/lang/String;

    if-eqz v7, :cond_1

    .line 10
    sget-object v8, Lwqj;->b:Lwqk;

    .line 11
    invoke-virtual {v8, v7}, Lwqk;->g(Ljava/lang/CharSequence;)Z

    move-result v8

    if-nez v8, :cond_1

    .line 12
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    :cond_1
    add-int/lit8 v6, v6, 0x1

    goto :goto_0

    .line 13
    :cond_2
    :try_start_4
    invoke-interface {v3}, Lryu;->close()V
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 14
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v1

    iget v0, v0, Lhcr;->f:I

    if-ge v1, v0, :cond_3

    .line 15
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v0

    return-object v0

    .line 16
    :cond_3
    sget-object v0, Lhcp;->a:Lzkt;

    new-instance v0, Ljava/util/LinkedHashMap;

    .line 17
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v1, Ljava/util/LinkedHashMap;

    .line 18
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v3, Ljava/util/LinkedHashMap;

    .line 19
    invoke-direct {v3}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v4, Ljava/util/LinkedHashMap;

    .line 20
    invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v6, Ljava/util/LinkedHashMap;

    .line 21
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v7, Ljava/util/LinkedHashMap;

    .line 22
    invoke-direct {v7}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v8, Ljava/util/LinkedHashMap;

    .line 23
    invoke-direct {v8}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v9, Ljava/util/ArrayList;

    .line 24
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    new-instance v10, Ljava/util/LinkedHashMap;

    .line 25
    invoke-direct {v10}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v11, Ljava/util/ArrayList;

    .line 26
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    new-instance v12, Ljava/util/ArrayList;

    .line 27
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 28
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    const/4 v13, 0x0

    const/4 v14, 0x0

    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_34

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/String;

    add-int/lit8 v13, v13, 0x1

    .line 29
    sget-object v18, Lhcu;->b:Lxaf;

    .line 30
    invoke-virtual {v15}, Ljava/lang/String;->isEmpty()Z

    move-result v18

    if-eqz v18, :cond_4

    .line 31
    sget-object v18, Lxed;->a:Lwyx;

    move-object/from16 v19, v2

    move-object/from16 v23, v9

    move-object/from16 v26, v10

    move/from16 v20, v13

    move/from16 v21, v14

    move-object/from16 v2, v18

    const/16 v18, 0x1

    goto/16 :goto_6

    :cond_4
    const/16 v18, 0x1

    .line 32
    new-instance v5, Lwys;

    move-object/from16 v19, v2

    const/4 v2, 0x4

    .line 33
    invoke-direct {v5, v2}, Lwym;-><init>(I)V

    .line 34
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/text/BreakIterator;

    move-result-object v2

    .line 35
    invoke-static {v2, v15}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 36
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    move-result v20

    .line 37
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    move-result v21

    move/from16 v22, v20

    move/from16 v20, v13

    move/from16 v13, v22

    move-object/from16 v22, v2

    move/from16 v2, v21

    move/from16 v21, v14

    const/4 v14, -0x1

    :goto_2
    if-eq v2, v14, :cond_c

    .line 38
    invoke-virtual {v15, v13, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v14

    .line 39
    invoke-virtual {v14}, Ljava/lang/String;->isEmpty()Z

    move-result v23

    if-eqz v23, :cond_5

    move-object/from16 v23, v9

    move-object/from16 v26, v10

    goto/16 :goto_5

    :cond_5
    move-object/from16 v23, v9

    const/16 v9, 0x20e3

    .line 40
    invoke-virtual {v14, v9}, Ljava/lang/String;->indexOf(I)I

    move-result v9

    move-object/from16 v26, v10

    if-gez v9, :cond_a

    const/4 v9, 0x0

    const/16 v24, 0x0

    const/16 v25, 0x0

    .line 41
    :goto_3
    invoke-virtual {v14}, Ljava/lang/String;->length()I

    move-result v10

    if-ge v9, v10, :cond_9

    .line 42
    invoke-virtual {v14, v9}, Ljava/lang/String;->codePointAt(I)I

    move-result v10

    move/from16 v27, v9

    const v9, 0xfe0f

    if-eq v10, v9, :cond_7

    const/16 v9, 0x200d

    if-eq v10, v9, :cond_7

    invoke-static {v10}, Lhcu;->c(I)Z

    move-result v9

    if-nez v9, :cond_7

    const/16 v9, 0x7f

    if-le v10, v9, :cond_8

    const/16 v9, 0x3a

    .line 43
    invoke-static {v10, v9}, La$$ExternalSyntheticApiModelOutline1;->m(II)Z

    move-result v9

    if-nez v9, :cond_a

    const/16 v9, 0x39

    .line 44
    invoke-static {v10, v9}, La$$ExternalSyntheticApiModelOutline1;->m(II)Z

    move-result v9

    if-nez v9, :cond_6

    const/16 v9, 0x40

    .line 45
    invoke-static {v10, v9}, La$$ExternalSyntheticApiModelOutline1;->m(II)Z

    move-result v9

    if-eqz v9, :cond_8

    :cond_6
    move/from16 v24, v18

    goto :goto_4

    :cond_7
    move/from16 v25, v18

    .line 46
    :cond_8
    :goto_4
    invoke-static {v10}, Ljava/lang/Character;->charCount(I)I

    move-result v9

    add-int v9, v27, v9

    goto :goto_3

    :cond_9
    if-eqz v24, :cond_b

    if-nez v25, :cond_a

    .line 47
    sget-object v9, Lhcu;->b:Lxaf;

    .line 48
    invoke-static {v14}, Lhcu;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v9, v10}, Lxaf;->contains(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_b

    .line 49
    :cond_a
    invoke-static {v14}, Lhcu;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_b

    new-instance v9, Lhcs;

    invoke-direct {v9, v13, v2, v14}, Lhcs;-><init>(IILjava/lang/String;)V

    .line 50
    invoke-virtual {v5, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 51
    :cond_b
    :goto_5
    invoke-static/range {v22 .. v22}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    move-result v9

    move v13, v2

    move v2, v9

    move-object/from16 v9, v23

    move-object/from16 v10, v26

    const/4 v14, -0x1

    goto/16 :goto_2

    :cond_c
    move-object/from16 v23, v9

    move-object/from16 v26, v10

    .line 52
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    move-result-object v2

    .line 53
    :goto_6
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    move-result v5

    if-eqz v5, :cond_d

    move-object/from16 v22, v4

    move-object/from16 v24, v11

    move-object/from16 v27, v12

    move-object/from16 v4, v23

    move-object/from16 v14, v26

    goto/16 :goto_1f

    :cond_d
    add-int/lit8 v14, v21, 0x1

    new-instance v5, Ljava/lang/StringBuilder;

    .line 54
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v14}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v9, ". "

    invoke-virtual {v5, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-interface {v11, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 55
    invoke-interface {v12, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v5, Ljava/util/LinkedHashSet;

    .line 56
    invoke-direct {v5}, Ljava/util/LinkedHashSet;-><init>()V

    move-object v9, v2

    check-cast v9, Lxed;

    iget v9, v9, Lxed;->d:I

    new-instance v10, Ljava/util/ArrayList;

    .line 57
    invoke-direct {v10, v9}, Ljava/util/ArrayList;-><init>(I)V

    const/4 v13, 0x0

    :goto_7
    if-ge v13, v9, :cond_13

    .line 58
    invoke-interface {v2, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v21

    move/from16 v22, v9

    .line 59
    move-object/from16 v9, v21

    check-cast v9, Lhcs;

    iget-object v9, v9, Lhcs;->c:Ljava/lang/String;

    move-object/from16 v24, v11

    .line 60
    invoke-static {v9}, Lhcu;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v11

    move/from16 v21, v13

    .line 61
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v13

    move/from16 v25, v14

    new-instance v14, Lhch;

    move-object/from16 v27, v12

    const/4 v12, 0x0

    invoke-direct {v14, v12}, Lhch;-><init>(I)V

    invoke-static {v0, v11, v13, v14}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 62
    invoke-static {v9}, Lhcu;->b(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v12

    invoke-static {v3, v11, v12}, Lj$/util/Map$-EL;->putIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/4 v12, 0x0

    .line 63
    :goto_8
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    move-result v13

    if-ge v12, v13, :cond_f

    .line 64
    invoke-virtual {v9, v12}, Ljava/lang/String;->codePointAt(I)I

    move-result v13

    invoke-static {v13}, Lhcu;->c(I)Z

    move-result v14

    if-eqz v14, :cond_e

    new-instance v9, Ljava/lang/String;

    .line 65
    invoke-static {v13}, Ljava/lang/Character;->toChars(I)[C

    move-result-object v12

    invoke-direct {v9, v12}, Ljava/lang/String;-><init>([C)V

    goto :goto_9

    .line 66
    :cond_e
    invoke-static {v13}, Ljava/lang/Character;->charCount(I)I

    move-result v13

    add-int/2addr v12, v13

    goto :goto_8

    :cond_f
    const/4 v9, 0x0

    :goto_9
    if-eqz v9, :cond_10

    .line 67
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v12

    new-instance v13, Lhch;

    const/4 v14, 0x0

    invoke-direct {v13, v14}, Lhch;-><init>(I)V

    invoke-static {v4, v9, v12, v13}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 68
    :cond_10
    invoke-interface {v5, v11}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 69
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_11

    .line 70
    invoke-interface {v10}, Ljava/util/List;->size()I

    move-result v9

    const/16 v16, -0x1

    add-int/lit8 v9, v9, -0x1

    invoke-interface {v10, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/String;

    invoke-virtual {v9, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v9

    if-nez v9, :cond_12

    .line 71
    :cond_11
    invoke-interface {v10, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_12
    add-int/lit8 v13, v21, 0x1

    move/from16 v9, v22

    move-object/from16 v11, v24

    move/from16 v14, v25

    move-object/from16 v12, v27

    goto/16 :goto_7

    :cond_13
    move-object/from16 v24, v11

    move-object/from16 v27, v12

    move/from16 v25, v14

    .line 72
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_a
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_14

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/String;

    .line 73
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    new-instance v12, Lhch;

    const/4 v14, 0x0

    invoke-direct {v12, v14}, Lhch;-><init>(I)V

    invoke-static {v1, v9, v11, v12}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    goto :goto_a

    :cond_14
    const/4 v5, 0x0

    :goto_b
    add-int/lit8 v9, v5, 0x1

    .line 74
    invoke-interface {v10}, Ljava/util/List;->size()I

    move-result v11

    if-ge v9, v11, :cond_15

    new-instance v11, Lhci;

    .line 75
    invoke-interface {v10, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/String;

    invoke-interface {v10, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Ljava/lang/String;

    invoke-direct {v11, v5, v12}, Lhci;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 76
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    new-instance v12, Lhch;

    const/4 v14, 0x0

    invoke-direct {v12, v14}, Lhch;-><init>(I)V

    invoke-static {v8, v11, v5, v12}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    move v5, v9

    goto :goto_b

    :cond_15
    const/4 v14, 0x0

    .line 77
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v5

    if-eqz v5, :cond_16

    sget-object v5, Lxed;->a:Lwyx;

    move-object/from16 v22, v4

    goto :goto_e

    .line 78
    :cond_16
    new-instance v5, Lwys;

    const/4 v9, 0x4

    .line 79
    invoke-direct {v5, v9}, Lwym;-><init>(I)V

    .line 80
    invoke-virtual {v2, v14}, Lwyx;->E(I)Lxfp;

    move-result-object v9

    const/4 v10, 0x0

    const/4 v11, -0x1

    const/4 v12, 0x0

    .line 81
    :goto_c
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v13

    if-eqz v13, :cond_19

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Lhcs;

    iget-object v14, v13, Lhcs;->c:Ljava/lang/String;

    .line 82
    invoke-static {v14}, Lhcu;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v14

    invoke-virtual {v14, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v21

    move-object/from16 v22, v4

    if-eqz v21, :cond_17

    iget v4, v13, Lhcs;->a:I

    .line 83
    invoke-static {v15, v11, v4}, Lhcu;->d(Ljava/lang/String;II)Z

    move-result v4

    if-eqz v4, :cond_17

    add-int/lit8 v10, v10, 0x1

    goto :goto_d

    :cond_17
    if-eqz v12, :cond_18

    new-instance v4, Lhct;

    invoke-direct {v4, v12, v10}, Lhct;-><init>(Ljava/lang/String;I)V

    .line 84
    invoke-virtual {v5, v4}, Lwys;->h(Ljava/lang/Object;)V

    :cond_18
    move-object v12, v14

    move/from16 v10, v18

    .line 85
    :goto_d
    iget v11, v13, Lhcs;->b:I

    move-object/from16 v4, v22

    goto :goto_c

    :cond_19
    move-object/from16 v22, v4

    if-eqz v12, :cond_1a

    .line 86
    new-instance v4, Lhct;

    invoke-direct {v4, v12, v10}, Lhct;-><init>(Ljava/lang/String;I)V

    .line 87
    invoke-virtual {v5, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 88
    :cond_1a
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    move-result-object v5

    :goto_e
    const/4 v4, 0x0

    .line 89
    :goto_f
    move-object v9, v5

    check-cast v9, Lxed;

    iget v9, v9, Lxed;->d:I

    if-ge v4, v9, :cond_1b

    .line 90
    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    .line 91
    check-cast v9, Lhct;

    iget-object v10, v9, Lhct;->a:Ljava/lang/String;

    new-instance v11, Lgja;

    const/16 v12, 0x11

    invoke-direct {v11, v12}, Lgja;-><init>(I)V

    .line 92
    invoke-static {v6, v10, v11}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/util/List;

    iget v9, v9, Lhct;->b:I

    .line 93
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    invoke-interface {v10, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    add-int/lit8 v4, v4, 0x1

    goto :goto_f

    .line 94
    :cond_1b
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_1c

    move/from16 v4, v18

    const/4 v5, 0x0

    goto/16 :goto_17

    .line 95
    :cond_1c
    new-instance v4, Ljava/lang/StringBuilder;

    .line 96
    invoke-direct {v4, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const/4 v14, 0x0

    .line 97
    invoke-virtual {v2, v14}, Lwyx;->E(I)Lxfp;

    move-result-object v5

    .line 98
    :goto_10
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_1e

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lhcs;

    iget v10, v9, Lhcs;->a:I

    :goto_11
    iget v11, v9, Lhcs;->b:I

    if-ge v10, v11, :cond_1d

    const/16 v11, 0x20

    .line 99
    invoke-virtual {v4, v10, v11}, Ljava/lang/StringBuilder;->setCharAt(IC)V

    add-int/lit8 v10, v10, 0x1

    goto :goto_11

    :cond_1d
    goto :goto_10

    :cond_1e
    sget-object v5, Lhcu;->c:Ljava/util/regex/Pattern;

    .line 100
    invoke-virtual {v5, v4}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v4

    const/4 v5, -0x1

    const/4 v14, -0x1

    .line 101
    :goto_12
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->find()Z

    move-result v9

    if-eqz v9, :cond_20

    const/4 v9, -0x1

    if-ne v14, v9, :cond_1f

    .line 102
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->start()I

    move-result v5

    move v14, v5

    .line 103
    :cond_1f
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->end()I

    move-result v5

    goto :goto_12

    :cond_20
    const/4 v9, -0x1

    if-ne v14, v9, :cond_21

    const-string v5, "alone"

    goto :goto_16

    :cond_21
    const/4 v12, 0x0

    .line 104
    invoke-virtual {v2, v12}, Lwyx;->E(I)Lxfp;

    move-result-object v4

    const/4 v9, 0x0

    const/4 v10, 0x0

    const/4 v11, 0x0

    .line 105
    :goto_13
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_25

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lhcs;

    iget v13, v12, Lhcs;->b:I

    if-gt v13, v14, :cond_22

    const/4 v13, 0x0

    goto :goto_14

    :cond_22
    move/from16 v13, v18

    :goto_14
    xor-int/lit8 v13, v13, 0x1

    or-int/2addr v10, v13

    iget v12, v12, Lhcs;->a:I

    if-lt v12, v5, :cond_23

    const/4 v13, 0x0

    goto :goto_15

    :cond_23
    move/from16 v13, v18

    :goto_15
    xor-int/lit8 v13, v13, 0x1

    or-int/2addr v11, v13

    if-ge v14, v12, :cond_24

    if-ge v12, v5, :cond_24

    move/from16 v9, v18

    :cond_24
    goto :goto_13

    :cond_25
    if-eqz v9, :cond_26

    const-string v5, "inline"

    goto :goto_16

    :cond_26
    if-eqz v10, :cond_27

    if-eqz v11, :cond_27

    const-string v5, "wrap"

    :goto_16
    move/from16 v4, v18

    goto :goto_17

    :cond_27
    move/from16 v4, v18

    if-eq v4, v10, :cond_28

    const-string v5, "end"

    goto :goto_17

    :cond_28
    const-string v5, "start"

    :goto_17
    if-eqz v5, :cond_29

    .line 106
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    new-instance v4, Lhch;

    const/4 v14, 0x0

    invoke-direct {v4, v14}, Lhch;-><init>(I)V

    invoke-static {v7, v5, v9, v4}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 107
    :cond_29
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_2a

    sget-object v2, Lxed;->a:Lwyx;

    goto :goto_1a

    .line 108
    :cond_2a
    new-instance v4, Lwys;

    const/4 v9, 0x4

    .line 109
    invoke-direct {v4, v9}, Lwym;-><init>(I)V

    new-instance v5, Ljava/util/ArrayList;

    .line 110
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    const/4 v14, 0x0

    .line 111
    invoke-virtual {v2, v14}, Lwyx;->E(I)Lxfp;

    move-result-object v2

    const/4 v9, -0x1

    .line 112
    :goto_18
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_2d

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lhcs;

    .line 113
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v11

    if-nez v11, :cond_2b

    iget v11, v10, Lhcs;->a:I

    .line 114
    invoke-static {v15, v9, v11}, Lhcu;->d(Ljava/lang/String;II)Z

    move-result v9

    if-eqz v9, :cond_2b

    iget-object v9, v10, Lhcs;->c:Ljava/lang/String;

    .line 115
    invoke-interface {v5, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_19

    .line 116
    :cond_2b
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_2c

    .line 117
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    move-result-object v9

    invoke-virtual {v4, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 118
    invoke-interface {v5}, Ljava/util/List;->clear()V

    :cond_2c
    iget-object v9, v10, Lhcs;->c:Ljava/lang/String;

    .line 119
    invoke-interface {v5, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 120
    :goto_19
    iget v9, v10, Lhcs;->b:I

    goto :goto_18

    .line 121
    :cond_2d
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_2e

    .line 122
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    move-result-object v2

    invoke-virtual {v4, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 123
    :cond_2e
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    move-result-object v2

    .line 124
    :goto_1a
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_2f

    move-object/from16 v4, v23

    move-object/from16 v14, v26

    goto :goto_1e

    :cond_2f
    move-object v4, v2

    check-cast v4, Lxed;

    iget v4, v4, Lxed;->d:I

    const/4 v5, 0x0

    const/4 v9, 0x0

    :goto_1b
    if-ge v5, v4, :cond_33

    .line 125
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    .line 126
    check-cast v10, Lwyx;

    .line 127
    invoke-virtual {v10}, Lwyx;->size()I

    move-result v11

    if-le v11, v9, :cond_30

    move v9, v11

    :cond_30
    const/4 v12, 0x2

    if-lt v11, v12, :cond_32

    new-instance v11, Ljava/lang/StringBuilder;

    .line 128
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 129
    invoke-interface {v10}, Ljava/util/List;->size()I

    move-result v12

    const/4 v13, 0x0

    :goto_1c
    if-ge v13, v12, :cond_31

    invoke-interface {v10, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v14

    .line 130
    check-cast v14, Ljava/lang/String;

    .line 131
    invoke-static {v14}, Lhcu;->b(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v14

    invoke-virtual {v11, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    add-int/lit8 v13, v13, 0x1

    goto :goto_1c

    :cond_31
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v10

    const/16 v18, 0x1

    .line 132
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    new-instance v12, Lhch;

    const/4 v14, 0x0

    invoke-direct {v12, v14}, Lhch;-><init>(I)V

    move-object/from16 v14, v26

    invoke-static {v14, v10, v11, v12}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    goto :goto_1d

    :cond_32
    move-object/from16 v14, v26

    :goto_1d
    add-int/lit8 v5, v5, 0x1

    move-object/from16 v26, v14

    goto :goto_1b

    :cond_33
    move-object/from16 v14, v26

    .line 133
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    move-object/from16 v4, v23

    invoke-interface {v4, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :goto_1e
    move/from16 v21, v25

    :goto_1f
    move-object v9, v4

    move-object v10, v14

    move-object/from16 v2, v19

    move/from16 v13, v20

    move/from16 v14, v21

    move-object/from16 v4, v22

    move-object/from16 v11, v24

    move-object/from16 v12, v27

    goto/16 :goto_1

    :cond_34
    move-object/from16 v22, v4

    move-object v4, v9

    move-object/from16 v24, v11

    move-object/from16 v27, v12

    move/from16 v21, v14

    move-object v14, v10

    .line 134
    invoke-static {v0}, Lhcp;->a(Ljava/util/Map;)Ljava/util/List;

    move-result-object v2

    .line 135
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v5

    invoke-static {v5}, Lwyx;->f(I)Lwys;

    move-result-object v5

    .line 136
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v9

    invoke-static {v9}, Lwyx;->f(I)Lwys;

    move-result-object v9

    .line 137
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v10

    invoke-static {v10}, Lwyx;->f(I)Lwys;

    move-result-object v10

    new-instance v11, Ljava/util/ArrayList;

    .line 138
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 139
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_20
    const/16 v12, 0x14

    if-lt v13, v12, :cond_35

    const/4 v15, 0x3

    goto :goto_21

    :cond_35
    const/4 v15, 0x2

    :goto_21
    const/16 v19, 0x3

    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v20

    if-eqz v20, :cond_37

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Ljava/util/Map$Entry;

    .line 140
    invoke-interface {v12}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v19

    move-object/from16 v20, v2

    move-object/from16 v2, v19

    check-cast v2, Ljava/lang/String;

    .line 141
    invoke-interface {v12}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Ljava/lang/Integer;

    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    move-result v12

    move-object/from16 v23, v4

    .line 142
    invoke-static {v2, v3}, Lhcp;->b(Ljava/lang/String;Ljava/util/Map;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v5, v4}, Lwys;->h(Ljava/lang/Object;)V

    move-object/from16 v25, v5

    int-to-long v4, v12

    .line 143
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    invoke-virtual {v9, v4}, Lwys;->h(Ljava/lang/Object;)V

    const/4 v4, 0x0

    .line 144
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    invoke-static {v1, v2, v5}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Integer;

    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    move-result v4

    int-to-long v4, v4

    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    invoke-virtual {v10, v4}, Lwys;->h(Ljava/lang/Object;)V

    if-lt v12, v15, :cond_36

    .line 145
    invoke-interface {v11}, Ljava/util/List;->size()I

    move-result v4

    const/16 v5, 0xc

    if-ge v4, v5, :cond_36

    .line 146
    invoke-interface {v11, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_36
    move-object/from16 v2, v20

    move-object/from16 v4, v23

    move-object/from16 v5, v25

    goto :goto_20

    :cond_37
    move-object/from16 v23, v4

    move-object/from16 v25, v5

    new-instance v1, Lhcl;

    .line 147
    invoke-virtual/range {v25 .. v25}, Lwys;->g()Lwyx;

    move-result-object v2

    invoke-virtual {v9}, Lwys;->g()Lwyx;

    move-result-object v4

    invoke-virtual {v10}, Lwys;->g()Lwyx;

    move-result-object v5

    invoke-static {v11}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    move-result-object v9

    invoke-direct {v1, v2, v4, v5, v9}, Lhcl;-><init>(Lwyx;Lwyx;Lwyx;Lwyx;)V

    if-ge v13, v12, :cond_38

    .line 148
    sget-object v2, Lxed;->a:Lwyx;

    move-object/from16 v16, v0

    goto/16 :goto_24

    .line 149
    :cond_38
    new-instance v2, Ljava/util/LinkedHashSet;

    .line 150
    invoke-direct {v2}, Ljava/util/LinkedHashSet;-><init>()V

    .line 151
    invoke-interface/range {v27 .. v27}, Ljava/util/List;->size()I

    move-result v4

    const/16 v16, -0x1

    add-int/lit8 v4, v4, -0x1

    :goto_22
    if-ltz v4, :cond_3c

    .line 152
    invoke-interface {v2}, Ljava/util/Set;->size()I

    move-result v5

    const/4 v9, 0x5

    if-ge v5, v9, :cond_3c

    move-object/from16 v5, v27

    .line 153
    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lwyx;

    invoke-virtual {v10}, Lwyx;->a()Lwyx;

    move-result-object v10

    .line 154
    invoke-interface {v10}, Ljava/util/List;->size()I

    move-result v11

    const/4 v12, 0x0

    :goto_23
    if-ge v12, v11, :cond_3a

    invoke-interface {v10, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v16

    .line 155
    move-object/from16 v9, v16

    check-cast v9, Lhcs;

    iget-object v9, v9, Lhcs;->c:Ljava/lang/String;

    .line 156
    invoke-static {v9}, Lhcu;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v9

    move/from16 v25, v4

    const/16 v16, 0x0

    .line 157
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    invoke-static {v0, v9, v4}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Integer;

    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    move-result v4

    move-object/from16 v16, v0

    const/4 v0, 0x1

    if-ne v4, v0, :cond_39

    .line 158
    invoke-static {v9, v3}, Lhcp;->b(Ljava/lang/String;Ljava/util/Map;)Ljava/lang/String;

    move-result-object v0

    invoke-interface {v2, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 159
    invoke-interface {v2}, Ljava/util/Set;->size()I

    move-result v0

    const/4 v4, 0x5

    if-ge v0, v4, :cond_3b

    :cond_39
    add-int/lit8 v12, v12, 0x1

    move-object/from16 v0, v16

    move/from16 v4, v25

    goto :goto_23

    :cond_3a
    move-object/from16 v16, v0

    move/from16 v25, v4

    :cond_3b
    add-int/lit8 v4, v25, -0x1

    move-object/from16 v27, v5

    move-object/from16 v0, v16

    goto :goto_22

    :cond_3c
    move-object/from16 v16, v0

    .line 160
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    move-result-object v2

    .line 161
    :goto_24
    new-instance v0, Ljava/util/ArrayList;

    .line 162
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 163
    invoke-interface/range {v23 .. v23}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_25
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_3e

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Integer;

    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    move-result v9

    const/4 v12, 0x2

    if-lt v9, v12, :cond_3d

    .line 164
    invoke-interface {v0, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_3d
    goto :goto_25

    .line 165
    :cond_3e
    invoke-static {v0}, Ljava/util/Collections;->sort(Ljava/util/List;)V

    .line 166
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v4

    int-to-long v4, v4

    .line 167
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-eqz v9, :cond_3f

    const/4 v12, 0x4

    const-wide/16 v28, 0x0

    goto :goto_26

    :cond_3f
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v9

    const/4 v12, 0x4

    div-int/2addr v9, v12

    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/Integer;

    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    move-result v9

    int-to-long v10, v9

    move-wide/from16 v28, v10

    .line 168
    :goto_26
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-eqz v9, :cond_40

    const-wide/16 v30, 0x0

    goto :goto_27

    :cond_40
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v9

    mul-int/lit8 v9, v9, 0x3

    div-int/2addr v9, v12

    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Integer;

    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    move-result v0

    int-to-long v9, v0

    move-wide/from16 v30, v9

    .line 169
    :goto_27
    invoke-static {v14}, Lhcp;->a(Ljava/util/Map;)Ljava/util/List;

    move-result-object v0

    new-instance v9, Lwys;

    .line 170
    invoke-direct {v9, v12}, Lwym;-><init>(I)V

    const/4 v10, 0x0

    .line 171
    :goto_28
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v11

    const/4 v12, 0x2

    invoke-static {v12, v11}, Ljava/lang/Math;->min(II)I

    move-result v11

    if-ge v10, v11, :cond_41

    .line 172
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/util/Map$Entry;

    invoke-interface {v11}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/lang/String;

    invoke-virtual {v9, v11}, Lwys;->h(Ljava/lang/Object;)V

    add-int/lit8 v10, v10, 0x1

    goto :goto_28

    :cond_41
    new-instance v25, Lhco;

    .line 173
    invoke-virtual {v9}, Lwys;->g()Lwyx;

    move-result-object v32

    move-wide/from16 v26, v4

    invoke-direct/range {v25 .. v32}, Lhco;-><init>(JJJLwyx;)V

    move-object/from16 v0, v25

    iget-object v4, v1, Lhcl;->d:Lwyx;

    new-instance v5, Ljava/util/ArrayList;

    .line 174
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    new-instance v9, Ljava/util/ArrayList;

    .line 175
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 176
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v10

    const/4 v11, 0x1

    const/4 v12, 0x0

    :goto_29
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v14

    if-eqz v14, :cond_48

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Ljava/lang/String;

    move-object/from16 v20, v2

    .line 177
    sget-object v2, Lxed;->a:Lwyx;

    .line 178
    invoke-static {v6, v14, v2}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/util/List;

    .line 179
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v23

    add-int v12, v12, v23

    move-object/from16 v23, v2

    new-instance v2, Ljava/util/ArrayList;

    .line 180
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 181
    invoke-interface/range {v23 .. v23}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v25

    :goto_2a
    invoke-interface/range {v25 .. v25}, Ljava/util/Iterator;->hasNext()Z

    move-result v26

    if-eqz v26, :cond_43

    invoke-interface/range {v25 .. v25}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v26

    move-object/from16 v27, v4

    move-object/from16 v4, v26

    check-cast v4, Ljava/lang/Integer;

    move-object/from16 v26, v6

    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    move-result v6

    move-object/from16 v28, v7

    const/4 v7, 0x1

    if-le v6, v7, :cond_42

    .line 182
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    const/4 v11, 0x0

    :cond_42
    move-object/from16 v6, v26

    move-object/from16 v4, v27

    move-object/from16 v7, v28

    goto :goto_2a

    :cond_43
    move-object/from16 v27, v4

    move-object/from16 v26, v6

    move-object/from16 v28, v7

    .line 183
    invoke-interface/range {v23 .. v23}, Ljava/util/List;->size()I

    move-result v4

    if-lt v4, v15, :cond_46

    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v4

    if-nez v4, :cond_46

    .line 184
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v4

    int-to-double v6, v4

    invoke-interface/range {v23 .. v23}, Ljava/util/List;->size()I

    move-result v4

    move-wide/from16 v29, v6

    int-to-double v6, v4

    new-instance v4, Ljava/util/LinkedHashMap;

    .line 185
    invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

    .line 186
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v23

    :goto_2b
    invoke-interface/range {v23 .. v23}, Ljava/util/Iterator;->hasNext()Z

    move-result v25

    if-eqz v25, :cond_44

    invoke-interface/range {v23 .. v23}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v25

    move-object/from16 v31, v2

    move-object/from16 v2, v25

    check-cast v2, Ljava/lang/Integer;

    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    move-wide/from16 v33, v6

    const/16 v18, 0x1

    .line 187
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    new-instance v7, Lhch;

    move-object/from16 v25, v8

    const/4 v8, 0x0

    invoke-direct {v7, v8}, Lhch;-><init>(I)V

    invoke-static {v4, v2, v6, v7}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    move-object/from16 v8, v25

    move-object/from16 v2, v31

    move-wide/from16 v6, v33

    goto :goto_2b

    :cond_44
    move-object/from16 v31, v2

    move-wide/from16 v33, v6

    move-object/from16 v25, v8

    div-double v6, v29, v33

    .line 188
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v2

    new-instance v4, Lgbz;

    const/4 v8, 0x2

    invoke-direct {v4, v8}, Lgbz;-><init>(I)V

    invoke-static {v4}, Lj$/util/Comparator$-CC;->comparingInt(Ljava/util/function/ToIntFunction;)Ljava/util/Comparator;

    move-result-object v4

    invoke-static {v2, v4}, Ljava/util/Collections;->max(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/util/Map$Entry;

    .line 189
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Integer;

    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    move-result v2

    .line 190
    invoke-static {v14, v3}, Lhcp;->b(Ljava/lang/String;Ljava/util/Map;)Ljava/lang/String;

    move-result-object v34

    const-wide v29, 0x3fe3333333333333L    # 0.6

    cmpl-double v4, v6, v29

    const-wide/16 v29, 0x5

    const-wide/high16 v35, 0x4034000000000000L    # 20.0

    move-wide/from16 v37, v6

    if-ltz v4, :cond_45

    int-to-long v6, v2

    mul-double v31, v37, v35

    new-instance v33, Lhcm;

    move-wide/from16 v39, v6

    sget-wide v6, Lhcp;->b:J

    .line 191
    invoke-static/range {v31 .. v32}, Ljava/lang/Math;->round(D)J

    move-result-wide v31

    move-object v4, v10

    move v8, v11

    mul-long v10, v31, v29

    .line 192
    invoke-static {v6, v7, v10, v11}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v37

    move-wide/from16 v35, v39

    invoke-direct/range {v33 .. v38}, Lhcm;-><init>(Ljava/lang/String;JJ)V

    move-object/from16 v2, v33

    .line 193
    invoke-interface {v5, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_2c

    :cond_45
    move-object v4, v10

    move v8, v11

    const-wide v6, 0x3fc3333333333333L    # 0.15

    cmpl-double v6, v37, v6

    if-ltz v6, :cond_47

    .line 194
    invoke-interface/range {v31 .. v31}, Ljava/util/List;->size()I

    move-result v6

    const/4 v7, 0x2

    if-lt v6, v7, :cond_47

    int-to-long v6, v2

    mul-double v10, v37, v35

    new-instance v33, Lhcm;

    move-wide/from16 v35, v6

    sget-wide v6, Lhcp;->c:J

    .line 195
    invoke-static {v10, v11}, Ljava/lang/Math;->round(D)J

    move-result-wide v10

    mul-long v10, v10, v29

    .line 196
    invoke-static {v6, v7, v10, v11}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v37

    invoke-direct/range {v33 .. v38}, Lhcm;-><init>(Ljava/lang/String;JJ)V

    move-object/from16 v2, v33

    .line 197
    invoke-interface {v9, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_2c

    :cond_46
    move-object/from16 v25, v8

    move-object v4, v10

    move v8, v11

    :cond_47
    :goto_2c
    move-object v10, v4

    move v11, v8

    move-object/from16 v2, v20

    move-object/from16 v8, v25

    move-object/from16 v6, v26

    move-object/from16 v4, v27

    move-object/from16 v7, v28

    goto/16 :goto_29

    :cond_48
    move-object/from16 v20, v2

    move-object/from16 v27, v4

    move-object/from16 v28, v7

    move-object/from16 v25, v8

    new-instance v2, Lwys;

    const/4 v4, 0x4

    .line 198
    invoke-direct {v2, v4}, Lwym;-><init>(I)V

    new-instance v6, Lwys;

    .line 199
    invoke-direct {v6, v4}, Lwym;-><init>(I)V

    new-instance v7, Lwys;

    .line 200
    invoke-direct {v7, v4}, Lwym;-><init>(I)V

    .line 201
    invoke-interface {v5}, Ljava/util/List;->size()I

    move-result v4

    const/4 v8, 0x0

    :goto_2d
    if-ge v8, v4, :cond_49

    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    .line 202
    check-cast v10, Lhcm;

    iget-object v14, v10, Lhcm;->a:Ljava/lang/String;

    .line 203
    invoke-virtual {v2, v14}, Lwys;->h(Ljava/lang/Object;)V

    move/from16 v23, v4

    move-object v14, v5

    iget-wide v4, v10, Lhcm;->b:J

    .line 204
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    invoke-virtual {v6, v4}, Lwys;->h(Ljava/lang/Object;)V

    iget-wide v4, v10, Lhcm;->c:J

    .line 205
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    invoke-virtual {v7, v4}, Lwys;->h(Ljava/lang/Object;)V

    add-int/lit8 v8, v8, 0x1

    move-object v5, v14

    move/from16 v4, v23

    goto :goto_2d

    .line 206
    :cond_49
    invoke-interface {v9}, Ljava/util/List;->size()I

    move-result v4

    const/4 v5, 0x0

    :goto_2e
    if-ge v5, v4, :cond_4a

    invoke-interface {v9, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    .line 207
    check-cast v8, Lhcm;

    iget-object v10, v8, Lhcm;->a:Ljava/lang/String;

    .line 208
    invoke-virtual {v2, v10}, Lwys;->h(Ljava/lang/Object;)V

    move v10, v4

    move v14, v5

    iget-wide v4, v8, Lhcm;->b:J

    .line 209
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    invoke-virtual {v6, v4}, Lwys;->h(Ljava/lang/Object;)V

    iget-wide v4, v8, Lhcm;->c:J

    .line 210
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    invoke-virtual {v7, v4}, Lwys;->h(Ljava/lang/Object;)V

    add-int/lit8 v5, v14, 0x1

    move v4, v10

    goto :goto_2e

    .line 211
    :cond_4a
    invoke-interface/range {v27 .. v27}, Ljava/util/List;->isEmpty()Z

    move-result v4

    if-nez v4, :cond_4b

    if-eqz v11, :cond_4b

    const/16 v18, 0x1

    shl-int/lit8 v15, v15, 0x1

    if-lt v12, v15, :cond_4b

    const/4 v4, 0x1

    goto :goto_2f

    :cond_4b
    const/4 v4, 0x0

    :goto_2f
    new-instance v5, Lhcn;

    .line 212
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    move-result-object v2

    invoke-virtual {v6}, Lwys;->g()Lwyx;

    move-result-object v6

    invoke-virtual {v7}, Lwys;->g()Lwyx;

    move-result-object v7

    invoke-direct {v5, v2, v6, v7, v4}, Lhcn;-><init>(Lwyx;Lwyx;Lwyx;Z)V

    .line 213
    invoke-static/range {v28 .. v28}, Lhcp;->a(Ljava/util/Map;)Ljava/util/List;

    move-result-object v2

    .line 214
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v4

    invoke-static {v4}, Lwyx;->f(I)Lwys;

    move-result-object v4

    .line 215
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v6

    invoke-static {v6}, Lwyx;->f(I)Lwys;

    move-result-object v6

    .line 216
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_30
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_4c

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/util/Map$Entry;

    .line 217
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/lang/String;

    invoke-virtual {v4, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 218
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Integer;

    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    move-result v7

    int-to-long v7, v7

    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v7

    invoke-virtual {v6, v7}, Lwys;->h(Ljava/lang/Object;)V

    goto :goto_30

    :cond_4c
    new-instance v2, Lhcj;

    .line 219
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    move-result-object v4

    invoke-virtual {v6}, Lwys;->g()Lwyx;

    move-result-object v6

    invoke-direct {v2, v4, v6}, Lhcj;-><init>(Lwyx;Lwyx;)V

    .line 220
    invoke-static/range {v25 .. v25}, Lhcp;->a(Ljava/util/Map;)Ljava/util/List;

    move-result-object v4

    new-instance v6, Lwys;

    const/4 v9, 0x4

    .line 221
    invoke-direct {v6, v9}, Lwym;-><init>(I)V

    new-instance v7, Lwys;

    .line 222
    invoke-direct {v7, v9}, Lwym;-><init>(I)V

    const/4 v12, 0x0

    .line 223
    :goto_31
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v8

    move/from16 v9, v19

    invoke-static {v9, v8}, Ljava/lang/Math;->min(II)I

    move-result v8

    if-ge v12, v8, :cond_4d

    .line 224
    invoke-interface {v4, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/util/Map$Entry;

    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lhci;

    iget-object v9, v8, Lhci;->a:Ljava/lang/String;

    .line 225
    invoke-static {v9, v3}, Lhcp;->b(Ljava/lang/String;Ljava/util/Map;)Ljava/lang/String;

    move-result-object v9

    iget-object v8, v8, Lhci;->b:Ljava/lang/String;

    invoke-static {v8, v3}, Lhcp;->b(Ljava/lang/String;Ljava/util/Map;)Ljava/lang/String;

    move-result-object v8

    invoke-static {v9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v9

    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v6, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 226
    invoke-interface {v4, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/util/Map$Entry;

    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/lang/Integer;

    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    move-result v8

    int-to-long v8, v8

    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v8

    invoke-virtual {v7, v8}, Lwys;->h(Ljava/lang/Object;)V

    add-int/lit8 v12, v12, 0x1

    const/16 v19, 0x3

    goto :goto_31

    :cond_4d
    new-instance v4, Lhcj;

    .line 227
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    move-result-object v6

    invoke-virtual {v7}, Lwys;->g()Lwyx;

    move-result-object v7

    invoke-direct {v4, v6, v7}, Lhcj;-><init>(Lwyx;Lwyx;)V

    .line 228
    invoke-interface/range {v22 .. v22}, Ljava/util/Map;->isEmpty()Z

    move-result v6

    const-string v7, ""

    if-eqz v6, :cond_4e

    const/4 v14, 0x0

    goto :goto_32

    .line 229
    :cond_4e
    invoke-static/range {v22 .. v22}, Lhcp;->a(Ljava/util/Map;)Ljava/util/List;

    move-result-object v6

    const/4 v14, 0x0

    .line 230
    invoke-interface {v6, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/util/Map$Entry;

    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/lang/Integer;

    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    move-result v8

    const/4 v12, 0x2

    if-lt v8, v12, :cond_4f

    .line 231
    invoke-interface {v6, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/util/Map$Entry;

    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v6

    move-object v7, v6

    check-cast v7, Ljava/lang/String;

    .line 232
    :cond_4f
    :goto_32
    new-instance v6, Lwys;

    const/4 v9, 0x4

    .line 233
    invoke-direct {v6, v9}, Lwym;-><init>(I)V

    new-instance v8, Lwys;

    .line 234
    invoke-direct {v8, v9}, Lwym;-><init>(I)V

    .line 235
    sget-object v9, Lhcu;->a:Lwze;

    invoke-virtual {v9}, Lwze;->js()Lxaf;

    move-result-object v9

    invoke-virtual {v9}, Lxaf;->k()Lxfo;

    move-result-object v9

    :goto_33
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_54

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/util/Map$Entry;

    .line 236
    invoke-interface/range {v16 .. v16}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v11

    invoke-interface {v11}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v11

    move v12, v14

    const/4 v15, 0x0

    :goto_34
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v17

    if-eqz v17, :cond_52

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v17

    check-cast v17, Ljava/util/Map$Entry;

    .line 237
    invoke-interface/range {v17 .. v17}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v22

    move-object/from16 v14, v22

    check-cast v14, Ljava/lang/String;

    .line 238
    invoke-interface/range {v17 .. v17}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v17

    check-cast v17, Ljava/lang/Integer;

    move-object/from16 p2, v7

    invoke-virtual/range {v17 .. v17}, Ljava/lang/Integer;->intValue()I

    move-result v7

    .line 239
    invoke-interface {v10}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v17

    move-object/from16 v22, v9

    move-object/from16 v9, v17

    check-cast v9, Lxaf;

    invoke-virtual {v9, v14}, Lxaf;->contains(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_51

    if-eqz v15, :cond_50

    if-gt v7, v12, :cond_50

    if-ne v7, v12, :cond_51

    .line 240
    invoke-virtual {v14, v15}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v9

    if-lez v9, :cond_51

    :cond_50
    move v12, v7

    move-object v15, v14

    :cond_51
    move-object/from16 v7, p2

    move-object/from16 v9, v22

    goto :goto_34

    :cond_52
    move-object/from16 p2, v7

    move-object/from16 v22, v9

    if-eqz v15, :cond_53

    .line 241
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/String;

    invoke-virtual {v6, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 242
    invoke-static {v15, v3}, Lhcp;->b(Ljava/lang/String;Ljava/util/Map;)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v8, v7}, Lwys;->h(Ljava/lang/Object;)V

    :cond_53
    move-object/from16 v7, p2

    move-object/from16 v9, v22

    const/4 v14, 0x0

    goto :goto_33

    :cond_54
    move-object/from16 p2, v7

    new-instance v3, Lhck;

    .line 243
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    move-result-object v6

    invoke-virtual {v8}, Lwys;->g()Lwyx;

    move-result-object v7

    invoke-direct {v3, v6, v7}, Lhck;-><init>(Lwyx;Lwyx;)V

    .line 244
    sget-object v6, Laeiu;->a:Laeiu;

    .line 245
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    move-result-object v6

    sget-object v7, Lhcp;->a:Lzkt;

    iget-object v8, v7, Lzkt;->b:Ljava/lang/String;

    .line 246
    invoke-static/range {p1 .. p1}, Lnrp;->X(Ljava/lang/String;)Laeir;

    move-result-object v9

    .line 247
    invoke-virtual {v6, v8, v9}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v8, v7, Lzkt;->c:Ljava/lang/String;

    .line 248
    invoke-static {v13}, Lnrp;->Z(I)Laeir;

    move-result-object v9

    .line 249
    invoke-virtual {v6, v8, v9}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v8, v7, Lzkt;->d:Ljava/lang/String;

    .line 250
    invoke-static/range {v21 .. v21}, Lnrp;->Z(I)Laeir;

    move-result-object v9

    .line 251
    invoke-virtual {v6, v8, v9}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v8, v7, Lzkt;->e:Ljava/lang/String;

    iget-object v9, v1, Lhcl;->a:Lwyx;

    .line 252
    invoke-static {v9}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v9

    .line 253
    invoke-virtual {v6, v8, v9}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v8, v7, Lzkt;->f:Ljava/lang/String;

    iget-object v9, v1, Lhcl;->b:Lwyx;

    .line 254
    invoke-static {v9}, Lnrp;->ab(Ljava/util/Collection;)Laeir;

    move-result-object v9

    .line 255
    invoke-virtual {v6, v8, v9}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v8, v7, Lzkt;->g:Ljava/lang/String;

    iget-object v1, v1, Lhcl;->c:Lwyx;

    .line 256
    invoke-static {v1}, Lnrp;->ab(Ljava/util/Collection;)Laeir;

    move-result-object v1

    .line 257
    invoke-virtual {v6, v8, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v1, v7, Lzkt;->h:Ljava/lang/String;

    .line 258
    invoke-static/range {v20 .. v20}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v8

    invoke-virtual {v6, v1, v8}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v1, v7, Lzkt;->i:Ljava/lang/String;

    iget-wide v8, v0, Lhco;->a:J

    .line 259
    invoke-static {v8, v9}, Lnrp;->aa(J)Laeir;

    move-result-object v8

    .line 260
    invoke-virtual {v6, v1, v8}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v1, v7, Lzkt;->j:Ljava/lang/String;

    iget-wide v8, v0, Lhco;->b:J

    .line 261
    invoke-static {v8, v9}, Lnrp;->aa(J)Laeir;

    move-result-object v8

    .line 262
    invoke-virtual {v6, v1, v8}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v1, v7, Lzkt;->k:Ljava/lang/String;

    iget-wide v8, v0, Lhco;->c:J

    .line 263
    invoke-static {v8, v9}, Lnrp;->aa(J)Laeir;

    move-result-object v8

    .line 264
    invoke-virtual {v6, v1, v8}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v1, v7, Lzkt;->l:Ljava/lang/String;

    iget-object v0, v0, Lhco;->d:Lwyx;

    .line 265
    invoke-static {v0}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v0

    .line 266
    invoke-virtual {v6, v1, v0}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->m:Ljava/lang/String;

    iget-object v1, v5, Lhcn;->a:Lwyx;

    .line 267
    invoke-static {v1}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v1

    .line 268
    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->n:Ljava/lang/String;

    iget-object v1, v5, Lhcn;->b:Lwyx;

    .line 269
    invoke-static {v1}, Lnrp;->ab(Ljava/util/Collection;)Laeir;

    move-result-object v1

    .line 270
    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->o:Ljava/lang/String;

    iget-object v1, v5, Lhcn;->c:Lwyx;

    .line 271
    invoke-static {v1}, Lnrp;->ab(Ljava/util/Collection;)Laeir;

    move-result-object v1

    .line 272
    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->p:Ljava/lang/String;

    iget-boolean v1, v5, Lhcn;->d:Z

    .line 273
    sget-object v5, Laeir;->a:Laeir;

    .line 274
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 275
    sget-object v8, Laeiw;->a:Laeiw;

    .line 276
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    move-result-object v8

    const/4 v9, 0x1

    if-eq v9, v1, :cond_55

    const-wide/16 v10, 0x0

    goto :goto_35

    :cond_55
    const-wide/16 v10, 0x1

    .line 277
    :goto_35
    invoke-virtual {v8, v10, v11}, Laawz;->dh(J)V

    invoke-virtual {v8}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Laeiw;

    .line 278
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 279
    check-cast v8, Laeir;

    .line 280
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v1, v8, Laeir;->c:Ljava/lang/Object;

    const/4 v9, 0x3

    iput v9, v8, Laeir;->b:I

    .line 281
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Laeir;

    .line 282
    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->q:Ljava/lang/String;

    iget-object v1, v2, Lhcj;->a:Lwyx;

    .line 283
    invoke-static {v1}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v1

    .line 284
    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->r:Ljava/lang/String;

    iget-object v1, v2, Lhcj;->b:Lwyx;

    .line 285
    invoke-static {v1}, Lnrp;->ab(Ljava/util/Collection;)Laeir;

    move-result-object v1

    .line 286
    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->s:Ljava/lang/String;

    iget-object v1, v4, Lhcj;->a:Lwyx;

    .line 287
    invoke-static {v1}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v1

    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->t:Ljava/lang/String;

    iget-object v1, v4, Lhcj;->b:Lwyx;

    .line 288
    invoke-static {v1}, Lnrp;->ab(Ljava/util/Collection;)Laeir;

    move-result-object v1

    .line 289
    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->u:Ljava/lang/String;

    .line 290
    invoke-static/range {p2 .. p2}, Lnrp;->X(Ljava/lang/String;)Laeir;

    move-result-object v1

    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->v:Ljava/lang/String;

    iget-object v1, v3, Lhck;->a:Lwyx;

    .line 291
    invoke-static {v1}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v1

    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->w:Ljava/lang/String;

    iget-object v1, v3, Lhck;->b:Lwyx;

    .line 292
    invoke-static {v1}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v1

    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    iget-object v0, v7, Lzkt;->x:Ljava/lang/String;

    .line 293
    invoke-static/range {v24 .. v24}, Lnrp;->Y(Ljava/util/List;)Laeir;

    move-result-object v1

    .line 294
    invoke-virtual {v6, v0, v1}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 295
    sget-object v0, Laeip;->a:Laeip;

    .line 296
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    .line 297
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 298
    check-cast v1, Laeip;

    invoke-virtual {v6}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Laeiu;

    .line 299
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v1, Laeip;->c:Laeiu;

    iget v2, v1, Laeip;->b:I

    const/16 v18, 0x1

    or-int/lit8 v2, v2, 0x1

    iput v2, v1, Laeip;->b:I

    .line 300
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Laeip;

    new-instance v1, Lryf;

    .line 301
    invoke-virtual {v0}, Laavp;->j()[B

    move-result-object v0

    const/4 v2, 0x0

    invoke-direct {v1, v2, v0}, Lryf;-><init>([B[B)V

    .line 302
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    move-result-object v0

    goto :goto_38

    :catchall_0
    move-exception v0

    move-object v1, v0

    .line 303
    :try_start_5
    invoke-interface {v3}, Lryu;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    goto :goto_36

    :catchall_1
    move-exception v0

    :try_start_6
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_36
    throw v1
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_0

    :catch_0
    move-exception v0

    .line 304
    sget-object v1, Lhcr;->a:Lxhg;

    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    move-result-object v1

    .line 305
    check-cast v1, Lxhd;

    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const/16 v1, 0x11c

    const-string v2, "EmojiProfileMaterializer.java"

    const-string v3, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/EmojiProfileMaterializer"

    const-string v4, "materializeConversation"

    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    if-nez p2, :cond_56

    const-string v1, "global"

    goto :goto_37

    .line 306
    :cond_56
    const-string v1, "a per-chat"

    .line 307
    :goto_37
    const-string v2, "[EmojiProfileLc] Failed to read %s conversation."

    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 308
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v0

    :goto_38
    return-object v0
.end method

.method private static h([BZ)Lj$/util/Optional;
    .locals 7

    .line 1
    const-string v5, "EmojiProfileMaterializer.java"

    .line 2
    .line 3
    array-length v0, p0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0

    .line 11
    :cond_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :try_start_0
    sget-object v1, Laavs;->a:Laavs;

    .line 16
    .line 17
    invoke-static {v1, p0, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Laavs;

    .line 22
    .line 23
    iget-object v2, v1, Laavs;->b:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-nez v2, :cond_2

    .line 30
    .line 31
    iget-object v2, v1, Laavs;->b:Ljava/lang/String;

    .line 32
    .line 33
    const-string v3, "type.googleapis.com/keyboard.expression.EmojiProfileCriteria"

    .line 34
    .line 35
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-eqz v2, :cond_1

    .line 40
    .line 41
    iget-object v1, v1, Laavs;->c:Laawg;

    .line 42
    .line 43
    invoke-static {v1, v0}, Lhcr;->i(Laawg;Laawt;)Lj$/util/Optional;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    sget-object v2, Lhcr;->a:Lxhg;

    .line 49
    .line 50
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    check-cast v2, Lxhd;

    .line 55
    .line 56
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/EmojiProfileMaterializer"

    .line 57
    .line 58
    const-string v4, "parseCriteriaPayload"

    .line 59
    .line 60
    const/16 v6, 0x165

    .line 61
    .line 62
    invoke-interface {v2, v3, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    check-cast v2, Lxhd;

    .line 67
    .line 68
    const-string v3, "[EmojiProfileLc] Unexpected criteria type URL %s; ignoring."

    .line 69
    .line 70
    iget-object v1, v1, Laavs;->b:Ljava/lang/String;

    .line 71
    .line 72
    invoke-interface {v2, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    goto :goto_0

    .line 80
    :cond_2
    iget-object v2, v1, Laavs;->c:Laawg;

    .line 81
    .line 82
    invoke-virtual {v2}, Laawg;->y()Z

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    if-nez v2, :cond_3

    .line 87
    .line 88
    iget-object v1, v1, Laavs;->c:Laawg;

    .line 89
    .line 90
    invoke-static {v1, v0}, Lhcr;->i(Laawg;Laawt;)Lj$/util/Optional;

    .line 91
    .line 92
    .line 93
    move-result-object p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 94
    goto :goto_0

    .line 95
    :catch_0
    :cond_3
    :try_start_1
    sget-object v1, Lzks;->a:Lzks;

    .line 96
    .line 97
    invoke-static {v1, p0, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    check-cast p0, Lzks;

    .line 102
    .line 103
    if-eqz p1, :cond_4

    .line 104
    .line 105
    iget p1, p0, Lzks;->b:I

    .line 106
    .line 107
    and-int/lit8 v0, p1, 0x1

    .line 108
    .line 109
    if-nez v0, :cond_4

    .line 110
    .line 111
    and-int/lit8 v0, p1, 0x2

    .line 112
    .line 113
    if-nez v0, :cond_4

    .line 114
    .line 115
    and-int/lit8 p1, p1, 0x4

    .line 116
    .line 117
    if-nez p1, :cond_4

    .line 118
    .line 119
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    goto :goto_0

    .line 124
    :cond_4
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 125
    .line 126
    .line 127
    move-result-object p0
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_1

    .line 128
    goto :goto_0

    .line 129
    :catch_1
    move-exception v0

    .line 130
    move-object p0, v0

    .line 131
    move-object v6, p0

    .line 132
    sget-object p0, Lhcr;->a:Lxhg;

    .line 133
    .line 134
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    const-string v3, "parseCriteriaPayload"

    .line 139
    .line 140
    const/16 v4, 0x176

    .line 141
    .line 142
    const-string v1, "[EmojiProfileLc] Failed to parse EmojiProfileCriteria; ignoring."

    .line 143
    .line 144
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/EmojiProfileMaterializer"

    .line 145
    .line 146
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 147
    .line 148
    .line 149
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    :goto_0
    return-object p0
.end method

.method private static i(Laawg;Laawt;)Lj$/util/Optional;
    .locals 7

    .line 1
    :try_start_0
    sget-object v0, Lzks;->a:Lzks;

    .line 2
    .line 3
    invoke-static {v0, p0, p1}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lzks;

    .line 8
    .line 9
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 10
    .line 11
    .line 12
    move-result-object p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception v0

    .line 15
    move-object p0, v0

    .line 16
    move-object v6, p0

    .line 17
    sget-object p0, Lhcr;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    const/16 v4, 0x182

    .line 24
    .line 25
    const-string v5, "EmojiProfileMaterializer.java"

    .line 26
    .line 27
    const-string v1, "[EmojiProfileLc] Failed to parse EmojiProfileCriteria from Any value; ignoring."

    .line 28
    .line 29
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/EmojiProfileMaterializer"

    .line 30
    .line 31
    const-string v3, "parseCriteriaValue"

    .line 32
    .line 33
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 34
    .line 35
    .line 36
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    return-object p0
.end method

.method private final j()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhcr;->c:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lhcr;->d:I

    .line 8
    .line 9
    iput-boolean v0, p0, Lhcr;->e:Z

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 7

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 6
    .line 7
    .line 8
    iget-boolean v2, p0, Lhcr;->e:Z

    .line 9
    .line 10
    const/4 v3, 0x7

    .line 11
    const/4 v4, 0x1

    .line 12
    if-nez v2, :cond_0

    .line 13
    .line 14
    iput-boolean v4, p0, Lhcr;->e:Z

    .line 15
    .line 16
    const-string v2, "global"

    .line 17
    .line 18
    const/4 v5, 0x0

    .line 19
    const-string v6, ""

    .line 20
    .line 21
    invoke-direct {p0, v2, v5, v6}, Lhcr;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lj$/util/Optional;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    new-instance v5, Lgpw;

    .line 29
    .line 30
    invoke-direct {v5, v0, v3}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    if-ne v4, v6, :cond_0

    .line 38
    .line 39
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    iget-object v5, v5, Lgpw;->a:Ljava/lang/Object;

    .line 44
    .line 45
    invoke-interface {v5, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    :cond_0
    :goto_0
    iget v2, p0, Lhcr;->d:I

    .line 49
    .line 50
    iget-object v5, p0, Lhcr;->c:Ljava/util/List;

    .line 51
    .line 52
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 53
    .line 54
    .line 55
    move-result v6

    .line 56
    if-ge v2, v6, :cond_2

    .line 57
    .line 58
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-ge v2, v1, :cond_2

    .line 63
    .line 64
    iget v2, p0, Lhcr;->d:I

    .line 65
    .line 66
    add-int/lit8 v6, v2, 0x1

    .line 67
    .line 68
    iput v6, p0, Lhcr;->d:I

    .line 69
    .line 70
    invoke-interface {v5, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    check-cast v2, Lhcq;

    .line 75
    .line 76
    iget-object v5, v2, Lhcq;->a:Ljava/lang/String;

    .line 77
    .line 78
    iget-object v6, v2, Lhcq;->b:Ljava/lang/String;

    .line 79
    .line 80
    iget-object v2, v2, Lhcq;->c:Ljava/lang/String;

    .line 81
    .line 82
    invoke-direct {p0, v5, v6, v2}, Lhcr;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lj$/util/Optional;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    new-instance v5, Lgpw;

    .line 90
    .line 91
    invoke-direct {v5, v0, v3}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 95
    .line 96
    .line 97
    move-result v6

    .line 98
    if-ne v4, v6, :cond_1

    .line 99
    .line 100
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    iget-object v5, v5, Lgpw;->a:Ljava/lang/Object;

    .line 105
    .line 106
    invoke-interface {v5, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    :cond_1
    goto :goto_0

    .line 110
    :cond_2
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    return-object p0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    invoke-direct {v1}, Lhcr;->j()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    move-object/from16 v2, p2

    .line 8
    .line 9
    invoke-static {v2, v0}, Lhcr;->h([BZ)Lj$/util/Optional;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    sget-object v3, Lhcr;->b:Lzks;

    .line 14
    .line 15
    invoke-virtual {v2, v3}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    check-cast v2, Lzks;

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    move-object/from16 v5, p3

    .line 23
    .line 24
    invoke-static {v5, v4}, Lhcr;->h([BZ)Lj$/util/Optional;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    const-string v7, "EmojiProfileMaterializer.java"

    .line 33
    .line 34
    const-string v8, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/EmojiProfileMaterializer"

    .line 35
    .line 36
    if-eqz v6, :cond_0

    .line 37
    .line 38
    sget-object v6, Lhcr;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    check-cast v6, Lxhd;

    .line 45
    .line 46
    const-string v9, "parseCriteria"

    .line 47
    .line 48
    const/16 v10, 0xaf

    .line 49
    .line 50
    invoke-interface {v6, v8, v9, v10, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v6

    .line 54
    check-cast v6, Lxhd;

    .line 55
    .line 56
    const-string v9, "[EmojiProfileLc] Applying EmojiProfileCriteria override from resumption token."

    .line 57
    .line 58
    invoke-interface {v6, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    invoke-virtual {v5}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v5

    .line 69
    check-cast v5, Laaxe;

    .line 70
    .line 71
    invoke-virtual {v2, v5}, Laawz;->T(Laaxe;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    check-cast v2, Lzks;

    .line 79
    .line 80
    :cond_0
    iget v5, v2, Lzks;->c:I

    .line 81
    .line 82
    iget v6, v3, Lzks;->c:I

    .line 83
    .line 84
    invoke-static {v5, v6}, Lhcr;->f(II)I

    .line 85
    .line 86
    .line 87
    move-result v5

    .line 88
    iput v5, v1, Lhcr;->f:I

    .line 89
    .line 90
    iget v5, v2, Lzks;->d:I

    .line 91
    .line 92
    iget v6, v3, Lzks;->d:I

    .line 93
    .line 94
    invoke-static {v5, v6}, Lhcr;->f(II)I

    .line 95
    .line 96
    .line 97
    move-result v5

    .line 98
    iput v5, v1, Lhcr;->g:I

    .line 99
    .line 100
    iget v2, v2, Lzks;->e:I

    .line 101
    .line 102
    iget v3, v3, Lzks;->e:I

    .line 103
    .line 104
    invoke-static {v2, v3}, Lhcr;->f(II)I

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    iput v2, v1, Lhcr;->h:I

    .line 109
    .line 110
    iget-object v3, v1, Lhcr;->c:Ljava/util/List;

    .line 111
    .line 112
    sget-object v5, Lsac;->k:Lsac;

    .line 113
    .line 114
    sget-object v6, Lsan;->a:Lsan;

    .line 115
    .line 116
    const-string v9, "conversation_id"

    .line 117
    .line 118
    invoke-interface {v6, v9}, Lrde;->c(Ljava/lang/String;)Laayc;

    .line 119
    .line 120
    .line 121
    move-result-object v10

    .line 122
    sget-object v11, Laayc;->g:Laayc;

    .line 123
    .line 124
    const-string v17, "EmojiProfileMaterializer.java"

    .line 125
    .line 126
    if-ne v10, v11, :cond_5

    .line 127
    .line 128
    const-string v10, "package_name"

    .line 129
    .line 130
    invoke-interface {v6, v10}, Lrde;->c(Ljava/lang/String;)Laayc;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    if-ne v6, v11, :cond_5

    .line 135
    .line 136
    sget-object v6, Lrdz;->b:Lrdz;

    .line 137
    .line 138
    const-string v11, ""

    .line 139
    .line 140
    filled-new-array {v11}, [Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v12

    .line 144
    invoke-static {v9, v6, v12}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 145
    .line 146
    .line 147
    move-result-object v12

    .line 148
    filled-new-array {v11}, [Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v11

    .line 152
    invoke-virtual {v12, v10, v6, v11}, Laalq;->n(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    const/4 v11, 0x3

    .line 156
    new-array v11, v11, [Laalq;

    .line 157
    .line 158
    sget-object v13, Lrdz;->m:Lrdz;

    .line 159
    .line 160
    new-array v14, v0, [Ljava/lang/String;

    .line 161
    .line 162
    invoke-static {v9, v13, v14}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 163
    .line 164
    .line 165
    move-result-object v14

    .line 166
    const-string v15, "global"

    .line 167
    .line 168
    move/from16 p1, v4

    .line 169
    .line 170
    filled-new-array {v15}, [Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v4

    .line 174
    invoke-virtual {v14, v9, v6, v4}, Laalq;->n(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    aput-object v14, v11, v0

    .line 178
    .line 179
    sget-object v4, Lrdz;->k:Lrdz;

    .line 180
    .line 181
    const-string v6, "com.google.android.inputmethod.latin%"

    .line 182
    .line 183
    filled-new-array {v6}, [Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    move-result-object v6

    .line 187
    invoke-static {v10, v4, v6}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 188
    .line 189
    .line 190
    move-result-object v4

    .line 191
    aput-object v4, v11, p1

    .line 192
    .line 193
    new-array v4, v0, [Ljava/lang/String;

    .line 194
    .line 195
    const-string v6, "__p13n_user_excluded"

    .line 196
    .line 197
    invoke-static {v6, v13, v4}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 198
    .line 199
    .line 200
    move-result-object v4

    .line 201
    sget-object v13, Lrdz;->a:Lrdz;

    .line 202
    .line 203
    const-string v14, "0"

    .line 204
    .line 205
    filled-new-array {v14}, [Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object v14

    .line 209
    invoke-virtual {v4, v6, v13, v14}, Laalq;->n(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    const/4 v6, 0x2

    .line 213
    aput-object v4, v11, v6

    .line 214
    .line 215
    invoke-virtual {v12, v11}, Laalq;->w([Laalq;)V

    .line 216
    .line 217
    .line 218
    new-instance v4, Lrea;

    .line 219
    .line 220
    invoke-direct {v4, v12}, Lrea;-><init>(Laalq;)V

    .line 221
    .line 222
    .line 223
    sget-object v6, Lrdu;->a:Ljava/util/regex/Pattern;

    .line 224
    .line 225
    new-instance v6, Lrdr;

    .line 226
    .line 227
    invoke-direct {v6}, Lrdr;-><init>()V

    .line 228
    .line 229
    .line 230
    filled-new-array {v10}, [Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v11

    .line 234
    invoke-virtual {v6, v11}, Lrdr;->b([Ljava/lang/String;)V

    .line 235
    .line 236
    .line 237
    invoke-static {}, Lrdq;->r()Lrdq;

    .line 238
    .line 239
    .line 240
    move-result-object v11

    .line 241
    invoke-virtual {v11}, Lrdq;->a()Lrdq;

    .line 242
    .line 243
    .line 244
    move-result-object v11

    .line 245
    new-array v12, v0, [Lrdq;

    .line 246
    .line 247
    invoke-virtual {v6, v11, v12}, Lrdr;->d(Lrdq;[Lrdq;)V

    .line 248
    .line 249
    .line 250
    invoke-virtual {v6, v4}, Lrdr;->e(Lrea;)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v6}, Lrdr;->c()V

    .line 254
    .line 255
    .line 256
    invoke-virtual {v6}, Lrdr;->a()Lrdu;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    new-instance v6, Ljava/util/LinkedHashMap;

    .line 261
    .line 262
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    .line 263
    .line 264
    .line 265
    :try_start_0
    iget-object v11, v1, Lhcr;->i:Lscn;

    .line 266
    .line 267
    invoke-virtual {v11, v5, v4}, Lscn;->h(Lrdg;Lrdu;)Lwyx;

    .line 268
    .line 269
    .line 270
    move-result-object v4

    .line 271
    invoke-virtual {v4, v0}, Lwyx;->E(I)Lxfp;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 276
    .line 277
    .line 278
    move-result v4

    .line 279
    if-eqz v4, :cond_4

    .line 280
    .line 281
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    move-result-object v4

    .line 285
    check-cast v4, Lrdv;

    .line 286
    .line 287
    invoke-interface {v6}, Ljava/util/Map;->size()I

    .line 288
    .line 289
    .line 290
    move-result v5

    .line 291
    if-ge v5, v2, :cond_4

    .line 292
    .line 293
    invoke-interface {v4, v9}, Lrdv;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object v5

    .line 297
    invoke-interface {v4, v10}, Lrdv;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object v4

    .line 301
    invoke-virtual {v5, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 302
    .line 303
    .line 304
    move-result v11

    .line 305
    if-nez v11, :cond_3

    .line 306
    .line 307
    const-string v11, "com.google.android.inputmethod.latin"

    .line 308
    .line 309
    invoke-virtual {v4, v11}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 310
    .line 311
    .line 312
    move-result v11

    .line 313
    if-nez v11, :cond_3

    .line 314
    .line 315
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 316
    .line 317
    .line 318
    move-result v11

    .line 319
    if-eqz v11, :cond_1

    .line 320
    .line 321
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 322
    .line 323
    .line 324
    move-result v11

    .line 325
    if-nez v11, :cond_3

    .line 326
    .line 327
    :cond_1
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 328
    .line 329
    .line 330
    move-result v11

    .line 331
    if-eqz v11, :cond_2

    .line 332
    .line 333
    const-string v11, "app:"

    .line 334
    .line 335
    invoke-static {v4, v11}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object v11

    .line 339
    goto :goto_1

    .line 340
    :cond_2
    move-object v11, v5

    .line 341
    :goto_1
    new-instance v12, Lhcq;

    .line 342
    .line 343
    invoke-direct {v12, v11, v5, v4}, Lhcq;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    invoke-static {v6, v11, v12}, Lj$/util/Map$-EL;->putIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 347
    .line 348
    .line 349
    :cond_3
    goto :goto_0

    .line 350
    :catch_0
    move-exception v0

    .line 351
    move-object/from16 v18, v0

    .line 352
    .line 353
    sget-object v0, Lhcr;->a:Lxhg;

    .line 354
    .line 355
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 356
    .line 357
    .line 358
    move-result-object v12

    .line 359
    const-string v15, "queryRecentConversationKeys"

    .line 360
    .line 361
    const/16 v16, 0x104

    .line 362
    .line 363
    const-string v13, "[EmojiProfileLc] Failed to query recent conversation keys."

    .line 364
    .line 365
    const-string v14, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/EmojiProfileMaterializer"

    .line 366
    .line 367
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 368
    .line 369
    .line 370
    :cond_4
    invoke-interface {v6}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    goto :goto_2

    .line 379
    :cond_5
    move-object/from16 v2, v17

    .line 380
    .line 381
    sget-object v0, Lhcr;->a:Lxhg;

    .line 382
    .line 383
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    check-cast v0, Lxhd;

    .line 388
    .line 389
    const-string v4, "queryRecentConversationKeys"

    .line 390
    .line 391
    const/16 v5, 0xcc

    .line 392
    .line 393
    invoke-interface {v0, v8, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    check-cast v0, Lxhd;

    .line 398
    .line 399
    const-string v2, "[EmojiProfileLc] Table %s does not support conversation_id or package_name columns."

    .line 400
    .line 401
    const-string v4, "session"

    .line 402
    .line 403
    invoke-interface {v0, v2, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 404
    .line 405
    .line 406
    sget-object v0, Lxed;->a:Lwyx;

    .line 407
    .line 408
    :goto_2
    invoke-interface {v3, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 409
    .line 410
    .line 411
    sget-object v0, Lhcr;->a:Lxhg;

    .line 412
    .line 413
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    check-cast v0, Lxhd;

    .line 418
    .line 419
    const-string v2, "start"

    .line 420
    .line 421
    const/16 v3, 0x7f

    .line 422
    .line 423
    invoke-interface {v0, v8, v2, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 424
    .line 425
    .line 426
    move-result-object v0

    .line 427
    check-cast v0, Lxhd;

    .line 428
    .line 429
    iget-object v2, v1, Lhcr;->c:Ljava/util/List;

    .line 430
    .line 431
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 432
    .line 433
    .line 434
    move-result v2

    .line 435
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 436
    .line 437
    .line 438
    move-result-object v2

    .line 439
    iget v3, v1, Lhcr;->f:I

    .line 440
    .line 441
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 442
    .line 443
    .line 444
    move-result-object v3

    .line 445
    iget v4, v1, Lhcr;->g:I

    .line 446
    .line 447
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 448
    .line 449
    .line 450
    move-result-object v4

    .line 451
    iget v1, v1, Lhcr;->h:I

    .line 452
    .line 453
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 454
    .line 455
    .line 456
    move-result-object v5

    .line 457
    const-string v1, "[EmojiProfileLc] Started EmojiProfileMaterializer with %d conversations, min=%d, max=%d, maxConversations=%d."

    .line 458
    .line 459
    invoke-interface/range {v0 .. v5}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 460
    .line 461
    .line 462
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lhcr;->j()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic d()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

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
