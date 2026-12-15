.class public final Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable;


# annotations
.annotation runtime Labra;
    a = true
.end annotation


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;

.field public static final a:Lxhg;

.field public static final b:[I

.field public static final c:[I

.field public static final v:Lqev;


# instance fields
.field public final d:Ljava/util/List;

.field public final e:Ljava/lang/String;

.field public final f:I

.field public final g:J

.field public final h:F

.field public final i:J

.field public final j:Ljava/lang/String;

.field public final k:J

.field public final l:Lqfq;

.field public final m:Lqge;

.field public final n:I

.field public final o:I

.field public final p:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

.field public final q:[I

.field public final r:J

.field public final s:J

.field public final t:Lwze;

.field public final u:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->v:Lqev;

    .line 8
    .line 9
    const-string v0, "com/google/android/libraries/inputmethod/metadata/KeyboardDef"

    .line 10
    .line 11
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->a:Lxhg;

    .line 16
    .line 17
    const/16 v0, 0xa

    .line 18
    .line 19
    new-array v0, v0, [I

    .line 20
    .line 21
    fill-array-data v0, :array_0

    .line 22
    .line 23
    .line 24
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->b:[I

    .line 25
    .line 26
    const/16 v0, 0x9

    .line 27
    .line 28
    new-array v0, v0, [I

    .line 29
    .line 30
    fill-array-data v0, :array_1

    .line 31
    .line 32
    .line 33
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->c:[I

    .line 34
    .line 35
    new-instance v0, Lmem;

    .line 36
    .line 37
    const/4 v1, 0x5

    .line 38
    invoke-direct {v0, v1}, Lmem;-><init>(I)V

    .line 39
    .line 40
    .line 41
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 42
    .line 43
    return-void

    .line 44
    nop

    .line 45
    :array_0
    .array-data 4
        0x8
        0x9
        0xa
        0xb
        0xc
        0xd
        0xe
        0xf
        0x10
        0x7
    .end array-data

    .line 46
    .line 47
    .line 48
    .line 49
    .line 50
    .line 51
    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    .line 60
    .line 61
    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    :array_1
    .array-data 4
        0x8
        0x9
        0xa
        0xb
        0xc
        0xd
        0xe
        0xf
        0x10
    .end array-data
.end method

.method public constructor <init>(Ljava/util/List;Ljava/lang/String;IJFJLjava/lang/String;JLqfq;Lqge;II[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;[IJJLwze;Lwze;)V
    .locals 4
    .param p3    # I
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/ResourceName;
        .end annotation
    .end param
    .param p4    # J
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/KeyboardStateName;
        .end annotation
    .end param
    .param p7    # J
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/KeyboardStateName;
        .end annotation
    .end param
    .param p10    # J
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/KeyboardStateName;
        .end annotation
    .end param
    .param p14    # I
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/ResourceName;
        .end annotation
    .end param
    .param p15    # I
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/ResourceName;
        .end annotation
    .end param
    .param p17    # [I
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/KeyNames;
        .end annotation
    .end param
    .param p18    # J
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/KeyboardStateName;
        .end annotation
    .end param
    .param p20    # J
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/KeyboardStateName;
        .end annotation
    .end param
    .param p22    # Lwze;
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/ProcessedConditions;
        .end annotation
    .end param
    .param p23    # Lwze;
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/ProcessedConditions;
        .end annotation
    .end param

    move-object/from16 v0, p12

    move-object/from16 v1, p22

    move-object/from16 v2, p23

    if-nez p1, :cond_0

    .line 1
    const-string v3, "sources"

    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    if-nez p2, :cond_1

    const-string v3, "className"

    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    :cond_1
    if-nez v0, :cond_2

    const-string v3, "rememberRecentKey"

    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    :cond_2
    if-nez v1, :cond_3

    const-string v3, "processedConditions"

    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    :cond_3
    if-nez v2, :cond_4

    const-string v3, "globalConditions"

    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    :cond_4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->d:Ljava/util/List;

    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->e:Ljava/lang/String;

    iput p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->f:I

    iput-wide p4, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->g:J

    iput p6, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->h:F

    iput-wide p7, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->i:J

    iput-object p9, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->j:Ljava/lang/String;

    move-wide p3, p10

    iput-wide p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->k:J

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->l:Lqfq;

    move-object/from16 p3, p13

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->m:Lqge;

    move/from16 p3, p14

    iput p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->n:I

    move/from16 p3, p15

    iput p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->o:I

    move-object/from16 p3, p16

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->p:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    move-object/from16 p3, p17

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->q:[I

    move-wide/from16 p3, p18

    iput-wide p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->r:J

    move-wide/from16 p3, p20

    iput-wide p3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->s:J

    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->t:Lwze;

    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->u:Lwze;

    const-wide/16 p3, 0x0

    cmp-long p0, p7, p3

    if-eqz p0, :cond_5

    .line 2
    invoke-static {p9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result p0

    if-eqz p0, :cond_5

    new-instance p0, Ljava/lang/IllegalStateException;

    new-instance p2, Ljava/lang/StringBuilder;

    const-string p3, "Invalid keyboard ("

    .line 3
    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string p1, "): persistentStatesPrefKey must be specified if persistentStates is not normal"

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    .line 4
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0

    :cond_5
    return-void
.end method

.method public synthetic constructor <init>(Ljava/util/List;Ljava/lang/String;IJFJLjava/lang/String;JLqfq;Lqge;II[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;[IJJLwze;Lwze;ILkotlin/jvm/internal/DefaultConstructorMarker;)V
    .locals 24

    and-int/lit8 v0, p24, 0x1

    if-eqz v0, :cond_0

    .line 5
    sget-object v0, Lacuo;->a:Lacuo;

    move-object v1, v0

    move-object/from16 v2, p2

    move/from16 v3, p3

    move-wide/from16 v4, p4

    move/from16 v6, p6

    move-wide/from16 v7, p7

    move-object/from16 v9, p9

    move-wide/from16 v10, p10

    move-object/from16 v12, p12

    move-object/from16 v13, p13

    move/from16 v14, p14

    move/from16 v15, p15

    move-object/from16 v16, p16

    move-object/from16 v17, p17

    move-wide/from16 v18, p18

    move-wide/from16 v20, p20

    move-object/from16 v22, p22

    move-object/from16 v23, p23

    move-object/from16 v0, p0

    goto :goto_0

    :cond_0
    move-object/from16 v1, p1

    move-object/from16 v0, p0

    move-object/from16 v2, p2

    move/from16 v3, p3

    move-wide/from16 v4, p4

    move/from16 v6, p6

    move-wide/from16 v7, p7

    move-object/from16 v9, p9

    move-wide/from16 v10, p10

    move-object/from16 v12, p12

    move-object/from16 v13, p13

    move/from16 v14, p14

    move/from16 v15, p15

    move-object/from16 v16, p16

    move-object/from16 v17, p17

    move-wide/from16 v18, p18

    move-wide/from16 v20, p20

    move-object/from16 v22, p22

    move-object/from16 v23, p23

    :goto_0
    invoke-direct/range {v0 .. v23}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;-><init>(Ljava/util/List;Ljava/lang/String;IJFJLjava/lang/String;JLqfq;Lqge;II[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;[IJJLwze;Lwze;)V

    return-void
.end method


# virtual methods
.method public final a(Lqgi;I)Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;
    .locals 6

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->p:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    :goto_0
    array-length v3, v0

    .line 8
    if-ge v2, v3, :cond_1

    .line 9
    .line 10
    aget-object v3, v0, v2

    .line 11
    .line 12
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 13
    .line 14
    if-ne v4, p1, :cond_0

    .line 15
    .line 16
    iget v4, v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->a:I

    .line 17
    .line 18
    if-ne v4, p2, :cond_0

    .line 19
    .line 20
    move-object v1, v3

    .line 21
    goto :goto_1

    .line 22
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const/16 v2, 0x181

    .line 32
    .line 33
    const-string v3, "KeyboardDef.kt"

    .line 34
    .line 35
    const-string v4, "com/google/android/libraries/inputmethod/metadata/KeyboardDef"

    .line 36
    .line 37
    const-string v5, "getKeyboardViewDef"

    .line 38
    .line 39
    invoke-interface {v0, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object p2

    .line 49
    const-string v2, "KeyboardViewDef is not found: keyboardDef=%s, type=%s, id=%s"

    .line 50
    .line 51
    invoke-interface {v0, v2, p0, p1, p2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    :cond_2
    :goto_1
    return-object v1
.end method

.method public final describeContents()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 8

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->d:Ljava/util/List;

    .line 10
    .line 11
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 12
    .line 13
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->d:Ljava/util/List;

    .line 14
    .line 15
    if-eq v1, v3, :cond_0

    .line 16
    .line 17
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    if-ne v4, v5, :cond_1

    .line 26
    .line 27
    invoke-interface {v1}, Ljava/util/Collection;->size()I

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    move v5, v2

    .line 32
    :goto_0
    if-ge v5, v4, :cond_0

    .line 33
    .line 34
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v6

    .line 38
    check-cast v6, Lqga;

    .line 39
    .line 40
    invoke-static {v6}, Lqev;->e(Lqga;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v7

    .line 48
    check-cast v7, Lqga;

    .line 49
    .line 50
    invoke-static {v7}, Lqev;->e(Lqga;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v7

    .line 54
    invoke-static {v6, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v6

    .line 58
    if-eqz v6, :cond_1

    .line 59
    .line 60
    add-int/lit8 v5, v5, 0x1

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_0
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->e:Ljava/lang/String;

    .line 64
    .line 65
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->e:Ljava/lang/String;

    .line 66
    .line 67
    invoke-static {v1, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-eqz v1, :cond_1

    .line 72
    .line 73
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->t:Lwze;

    .line 74
    .line 75
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->t:Lwze;

    .line 76
    .line 77
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    if-eqz v1, :cond_1

    .line 82
    .line 83
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->u:Lwze;

    .line 84
    .line 85
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->u:Lwze;

    .line 86
    .line 87
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    if-nez p0, :cond_2

    .line 92
    .line 93
    :cond_1
    move v0, v2

    .line 94
    :cond_2
    return v0
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->d:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x1

    .line 8
    move v2, v1

    .line 9
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    if-eqz v3, :cond_0

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    check-cast v3, Lqga;

    .line 20
    .line 21
    mul-int/lit8 v2, v2, 0x1f

    .line 22
    .line 23
    invoke-static {v3}, Lqev;->e(Lqga;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    add-int/2addr v2, v3

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    const/4 v2, 0x4

    .line 38
    new-array v2, v2, [Ljava/lang/Object;

    .line 39
    .line 40
    const/4 v3, 0x0

    .line 41
    aput-object v0, v2, v3

    .line 42
    .line 43
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->e:Ljava/lang/String;

    .line 44
    .line 45
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->t:Lwze;

    .line 46
    .line 47
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->u:Lwze;

    .line 48
    .line 49
    aput-object v0, v2, v1

    .line 50
    .line 51
    const/4 v0, 0x2

    .line 52
    aput-object v3, v2, v0

    .line 53
    .line 54
    const/4 v0, 0x3

    .line 55
    aput-object p0, v2, v0

    .line 56
    .line 57
    invoke-static {v2}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    new-instance v0, Lwrj;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {v0, v1}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const-string v1, "processedConditions"

    .line 15
    .line 16
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->t:Lwze;

    .line 17
    .line 18
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    const-string v1, "globalConditions"

    .line 22
    .line 23
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->u:Lwze;

    .line 24
    .line 25
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    const-string v1, "className"

    .line 29
    .line 30
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->e:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    const-string v1, "sources"

    .line 36
    .line 37
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->d:Ljava/util/List;

    .line 38
    .line 39
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    const-string v1, "initialStates"

    .line 43
    .line 44
    iget-wide v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->g:J

    .line 45
    .line 46
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 47
    .line 48
    .line 49
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->p:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 50
    .line 51
    invoke-static {v1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    const-string v2, "keyboardViewDefs"

    .line 56
    .line 57
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    const-string v1, "persistentStates"

    .line 61
    .line 62
    iget-wide v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->i:J

    .line 63
    .line 64
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 65
    .line 66
    .line 67
    const-string v1, "persistentStatesPrefKey"

    .line 68
    .line 69
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->j:Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    sget-object v1, Lslj;->a:Ljava/util/Map;

    .line 75
    .line 76
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->f:I

    .line 77
    .line 78
    invoke-static {v1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    const-string v2, "popupBubbleLayoutId"

    .line 87
    .line 88
    const-string v3, "#0x"

    .line 89
    .line 90
    invoke-virtual {v3, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->n:I

    .line 98
    .line 99
    invoke-static {v1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    const-string v2, "recentKeyLayoutId"

    .line 108
    .line 109
    invoke-virtual {v3, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->o:I

    .line 117
    .line 118
    invoke-static {v1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    const-string v2, "recentKeyPopupLayoutId"

    .line 127
    .line 128
    invoke-virtual {v3, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    const-string v1, "recentKeyType"

    .line 136
    .line 137
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->m:Lqge;

    .line 138
    .line 139
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    const-string v1, "rememberRecentKey"

    .line 143
    .line 144
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->l:Lqfq;

    .line 145
    .line 146
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    const-string v1, "sessionStates"

    .line 150
    .line 151
    iget-wide v2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->k:J

    .line 152
    .line 153
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    return-object p0
.end method

.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    const-string v3, "dest"

    .line 10
    .line 11
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->d:Ljava/util/List;

    .line 15
    .line 16
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    invoke-virtual {v1, v4}, Landroid/os/Parcel;->writeInt(I)V

    .line 21
    .line 22
    .line 23
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    const/4 v5, 0x1

    .line 32
    if-eqz v4, :cond_2

    .line 33
    .line 34
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    check-cast v4, Lqga;

    .line 39
    .line 40
    instance-of v6, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;

    .line 41
    .line 42
    if-eqz v6, :cond_1

    .line 43
    .line 44
    invoke-virtual {v1, v5}, Landroid/os/Parcel;->writeInt(I)V

    .line 45
    .line 46
    .line 47
    check-cast v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;

    .line 48
    .line 49
    iget v4, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;->a:I

    .line 50
    .line 51
    invoke-virtual {v1, v4}, Landroid/os/Parcel;->writeInt(I)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_1
    const/4 v5, 0x2

    .line 56
    invoke-virtual {v1, v5}, Landroid/os/Parcel;->writeInt(I)V

    .line 57
    .line 58
    .line 59
    invoke-interface {v4}, Lqga;->a()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    invoke-virtual {v1, v4}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    :goto_1
    goto :goto_0

    .line 67
    :cond_2
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->e:Ljava/lang/String;

    .line 68
    .line 69
    invoke-virtual {v1, v3}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->f:I

    .line 73
    .line 74
    invoke-virtual {v1, v3}, Landroid/os/Parcel;->writeInt(I)V

    .line 75
    .line 76
    .line 77
    iget-wide v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->g:J

    .line 78
    .line 79
    invoke-virtual {v1, v3, v4}, Landroid/os/Parcel;->writeLong(J)V

    .line 80
    .line 81
    .line 82
    iget v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->h:F

    .line 83
    .line 84
    invoke-virtual {v1, v3}, Landroid/os/Parcel;->writeFloat(F)V

    .line 85
    .line 86
    .line 87
    iget-wide v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->i:J

    .line 88
    .line 89
    invoke-virtual {v1, v3, v4}, Landroid/os/Parcel;->writeLong(J)V

    .line 90
    .line 91
    .line 92
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->j:Ljava/lang/String;

    .line 93
    .line 94
    invoke-virtual {v1, v3}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    iget-wide v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->k:J

    .line 98
    .line 99
    invoke-virtual {v1, v3, v4}, Landroid/os/Parcel;->writeLong(J)V

    .line 100
    .line 101
    .line 102
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->l:Lqfq;

    .line 103
    .line 104
    invoke-static {v1, v3}, Lvki;->bl(Landroid/os/Parcel;Ljava/lang/Enum;)V

    .line 105
    .line 106
    .line 107
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->m:Lqge;

    .line 108
    .line 109
    if-eqz v3, :cond_3

    .line 110
    .line 111
    iget-object v3, v3, Lqge;->m:Ljava/lang/String;

    .line 112
    .line 113
    goto :goto_2

    .line 114
    :cond_3
    const-string v3, ""

    .line 115
    .line 116
    :goto_2
    invoke-virtual {v1, v3}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    iget v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->n:I

    .line 120
    .line 121
    invoke-virtual {v1, v3}, Landroid/os/Parcel;->writeInt(I)V

    .line 122
    .line 123
    .line 124
    iget v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->o:I

    .line 125
    .line 126
    invoke-virtual {v1, v3}, Landroid/os/Parcel;->writeInt(I)V

    .line 127
    .line 128
    .line 129
    new-instance v3, Lslf;

    .line 130
    .line 131
    new-instance v4, Lqfn;

    .line 132
    .line 133
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 134
    .line 135
    .line 136
    invoke-direct {v3, v4}, Lslf;-><init>(Lslg;)V

    .line 137
    .line 138
    .line 139
    new-instance v4, Lslf;

    .line 140
    .line 141
    new-instance v6, Lqfg;

    .line 142
    .line 143
    invoke-direct {v6, v3, v5}, Lqfg;-><init>(Lslf;I)V

    .line 144
    .line 145
    .line 146
    invoke-direct {v4, v6}, Lslf;-><init>(Lslg;)V

    .line 147
    .line 148
    .line 149
    new-instance v5, Lslf;

    .line 150
    .line 151
    new-instance v6, Lqfg;

    .line 152
    .line 153
    const/4 v7, 0x4

    .line 154
    invoke-direct {v6, v4, v7}, Lqfg;-><init>(Lslf;I)V

    .line 155
    .line 156
    .line 157
    invoke-direct {v5, v6}, Lslf;-><init>(Lslg;)V

    .line 158
    .line 159
    .line 160
    iget-object v6, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->p:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 161
    .line 162
    if-eqz v6, :cond_d

    .line 163
    .line 164
    const/4 v8, 0x0

    .line 165
    :goto_3
    array-length v9, v6

    .line 166
    if-ge v8, v9, :cond_d

    .line 167
    .line 168
    aget-object v9, v6, v8

    .line 169
    .line 170
    iget-object v9, v9, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 171
    .line 172
    iget-object v10, v9, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 173
    .line 174
    invoke-virtual {v10}, Landroid/util/SparseArray;->size()I

    .line 175
    .line 176
    .line 177
    move-result v11

    .line 178
    const/4 v12, 0x0

    .line 179
    :goto_4
    if-ge v12, v11, :cond_7

    .line 180
    .line 181
    invoke-virtual {v10, v12}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v14

    .line 185
    check-cast v14, Lqhc;

    .line 186
    .line 187
    iget-object v14, v14, Lqhc;->b:[Lqfm;

    .line 188
    .line 189
    array-length v15, v14

    .line 190
    const/4 v7, 0x0

    .line 191
    :goto_5
    if-ge v7, v15, :cond_6

    .line 192
    .line 193
    aget-object v16, v14, v7

    .line 194
    .line 195
    if-eqz v16, :cond_4

    .line 196
    .line 197
    invoke-virtual/range {v16 .. v16}, Lqfm;->a()Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v16

    .line 201
    check-cast v16, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 202
    .line 203
    move-object/from16 v13, v16

    .line 204
    .line 205
    goto :goto_6

    .line 206
    :cond_4
    const/4 v13, 0x0

    .line 207
    :goto_6
    if-eqz v13, :cond_5

    .line 208
    .line 209
    invoke-virtual {v5, v13}, Lslf;->f(Ljava/lang/Object;)Z

    .line 210
    .line 211
    .line 212
    move-result v17

    .line 213
    if-eqz v17, :cond_5

    .line 214
    .line 215
    invoke-virtual {v13, v3, v4}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->c(Lslf;Lslf;)V

    .line 216
    .line 217
    .line 218
    :cond_5
    add-int/lit8 v7, v7, 0x1

    .line 219
    .line 220
    goto :goto_5

    .line 221
    :cond_6
    add-int/lit8 v12, v12, 0x1

    .line 222
    .line 223
    goto :goto_4

    .line 224
    :cond_7
    iget-object v7, v9, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->c:Landroid/util/SparseArray;

    .line 225
    .line 226
    invoke-virtual {v7}, Landroid/util/SparseArray;->size()I

    .line 227
    .line 228
    .line 229
    move-result v9

    .line 230
    const/4 v10, 0x0

    .line 231
    :goto_7
    if-ge v10, v9, :cond_c

    .line 232
    .line 233
    invoke-virtual {v7, v10}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object v11

    .line 237
    check-cast v11, Lqhc;

    .line 238
    .line 239
    iget-object v11, v11, Lqhc;->b:[Lqfm;

    .line 240
    .line 241
    array-length v12, v11

    .line 242
    const/4 v13, 0x0

    .line 243
    :goto_8
    if-ge v13, v12, :cond_b

    .line 244
    .line 245
    aget-object v14, v11, v13

    .line 246
    .line 247
    if-eqz v14, :cond_8

    .line 248
    .line 249
    invoke-virtual {v14}, Lqfm;->a()Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v14

    .line 253
    check-cast v14, [Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 254
    .line 255
    goto :goto_9

    .line 256
    :cond_8
    const/4 v14, 0x0

    .line 257
    :goto_9
    move-object/from16 v17, v7

    .line 258
    .line 259
    if-eqz v14, :cond_a

    .line 260
    .line 261
    const/4 v15, 0x0

    .line 262
    :goto_a
    array-length v7, v14

    .line 263
    if-ge v15, v7, :cond_a

    .line 264
    .line 265
    aget-object v7, v14, v15

    .line 266
    .line 267
    invoke-virtual {v5, v7}, Lslf;->f(Ljava/lang/Object;)Z

    .line 268
    .line 269
    .line 270
    move-result v18

    .line 271
    if-eqz v18, :cond_9

    .line 272
    .line 273
    invoke-virtual {v7, v3, v4}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->c(Lslf;Lslf;)V

    .line 274
    .line 275
    .line 276
    :cond_9
    add-int/lit8 v15, v15, 0x1

    .line 277
    .line 278
    goto :goto_a

    .line 279
    :cond_a
    add-int/lit8 v13, v13, 0x1

    .line 280
    .line 281
    move-object/from16 v7, v17

    .line 282
    .line 283
    goto :goto_8

    .line 284
    :cond_b
    add-int/lit8 v10, v10, 0x1

    .line 285
    .line 286
    goto :goto_7

    .line 287
    :cond_c
    add-int/lit8 v8, v8, 0x1

    .line 288
    .line 289
    goto :goto_3

    .line 290
    :cond_d
    invoke-virtual {v3, v1, v2}, Lslf;->e(Landroid/os/Parcel;I)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v4, v1, v2}, Lslf;->e(Landroid/os/Parcel;I)V

    .line 294
    .line 295
    .line 296
    invoke-virtual {v5, v1, v2}, Lslf;->e(Landroid/os/Parcel;I)V

    .line 297
    .line 298
    .line 299
    new-instance v3, Lqfg;

    .line 300
    .line 301
    const/4 v4, 0x3

    .line 302
    invoke-direct {v3, v5, v4}, Lqfg;-><init>(Lslf;I)V

    .line 303
    .line 304
    .line 305
    if-nez v6, :cond_e

    .line 306
    .line 307
    const/4 v2, -0x1

    .line 308
    invoke-virtual {v1, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 309
    .line 310
    .line 311
    goto :goto_c

    .line 312
    :cond_e
    array-length v4, v6

    .line 313
    invoke-virtual {v1, v4}, Landroid/os/Parcel;->writeInt(I)V

    .line 314
    .line 315
    .line 316
    const/4 v7, 0x0

    .line 317
    :goto_b
    if-ge v7, v4, :cond_f

    .line 318
    .line 319
    aget-object v5, v6, v7

    .line 320
    .line 321
    invoke-interface {v3, v1, v5, v2}, Lslg;->a(Landroid/os/Parcel;Ljava/lang/Object;I)V

    .line 322
    .line 323
    .line 324
    add-int/lit8 v7, v7, 0x1

    .line 325
    .line 326
    goto :goto_b

    .line 327
    :cond_f
    :goto_c
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->q:[I

    .line 328
    .line 329
    invoke-virtual {v1, v2}, Landroid/os/Parcel;->writeIntArray([I)V

    .line 330
    .line 331
    .line 332
    iget-wide v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->r:J

    .line 333
    .line 334
    invoke-virtual {v1, v2, v3}, Landroid/os/Parcel;->writeLong(J)V

    .line 335
    .line 336
    .line 337
    iget-wide v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->s:J

    .line 338
    .line 339
    invoke-virtual {v1, v2, v3}, Landroid/os/Parcel;->writeLong(J)V

    .line 340
    .line 341
    .line 342
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->t:Lwze;

    .line 343
    .line 344
    invoke-static {v1, v2}, Lvki;->bn(Landroid/os/Parcel;Ljava/util/Map;)V

    .line 345
    .line 346
    .line 347
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->u:Lwze;

    .line 348
    .line 349
    invoke-static {v1, v0}, Lvki;->bn(Landroid/os/Parcel;Ljava/util/Map;)V

    .line 350
    .line 351
    .line 352
    return-void
.end method
