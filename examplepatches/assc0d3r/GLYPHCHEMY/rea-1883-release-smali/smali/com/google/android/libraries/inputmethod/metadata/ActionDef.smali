.class public final Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
.super Ljava/lang/Object;
.source "PG"


# annotations
.annotation runtime Labra;
    a = true
.end annotation


# static fields
.field public static final a:Lxhg;

.field public static final b:[I

.field public static final r:Lpjh;


# instance fields
.field public final c:Lqdz;
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final d:Lwyx;

.field public final e:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final f:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final g:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
        resolveId = true
    .end annotation
.end field

.field public final h:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final i:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final j:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final k:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final l:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final m:Ljava/lang/String;
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final n:Lwyx;

.field public final o:[I

.field public final p:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public transient q:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lpjh;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->r:Lpjh;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/metadata/ActionDef"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->a:Lxhg;

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    new-array v0, v0, [I

    .line 18
    .line 19
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b:[I

    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Lqdz;Lwyx;ZZIZZZIILjava/lang/String;Lwyx;[IZ)V
    .locals 1
    .param p5    # I
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/ResourceName;
        .end annotation
    .end param

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "action"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "keyDatas"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p12, :cond_2

    .line 16
    .line 17
    const-string v0, "popupLabels"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    if-nez p13, :cond_3

    .line 23
    .line 24
    const-string v0, "popupIcons"

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :cond_3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 33
    .line 34
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 35
    .line 36
    iput-boolean p3, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 37
    .line 38
    iput-boolean p4, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 39
    .line 40
    iput p5, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 41
    .line 42
    iput-boolean p6, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 43
    .line 44
    iput-boolean p7, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 45
    .line 46
    iput-boolean p8, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 47
    .line 48
    iput p9, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 49
    .line 50
    iput p10, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 51
    .line 52
    iput-object p11, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 53
    .line 54
    iput-object p12, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 55
    .line 56
    iput-object p13, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 57
    .line 58
    iput-boolean p14, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 59
    .line 60
    const p1, 0x7fffffff

    .line 61
    .line 62
    .line 63
    iput p1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->q:I

    .line 64
    .line 65
    invoke-interface {p12}, Ljava/util/Collection;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    if-nez p0, :cond_4

    .line 70
    .line 71
    invoke-virtual {p2}, Lwyx;->size()I

    .line 72
    .line 73
    .line 74
    move-result p0

    .line 75
    invoke-virtual {p12}, Lwyx;->size()I

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    if-ne p0, p1, :cond_5

    .line 80
    .line 81
    :cond_4
    invoke-virtual {p2}, Lwyx;->size()I

    .line 82
    .line 83
    .line 84
    move-result p0

    .line 85
    array-length p1, p13

    .line 86
    if-eq p0, p1, :cond_6

    .line 87
    .line 88
    :cond_5
    sget-object p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->a:Lxhg;

    .line 89
    .line 90
    sget-object p1, Lood;->a:Lood;

    .line 91
    .line 92
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    const/16 p1, 0xba

    .line 97
    .line 98
    const-string p3, "ActionDef.kt"

    .line 99
    .line 100
    const-string p4, "com/google/android/libraries/inputmethod/metadata/ActionDef"

    .line 101
    .line 102
    const-string p5, "<init>"

    .line 103
    .line 104
    invoke-interface {p0, p4, p5, p1, p3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    check-cast p0, Lxhd;

    .line 109
    .line 110
    invoke-virtual {p2}, Lwyx;->size()I

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    invoke-virtual {p12}, Lwyx;->size()I

    .line 119
    .line 120
    .line 121
    move-result p2

    .line 122
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 123
    .line 124
    .line 125
    move-result-object p2

    .line 126
    array-length p3, p13

    .line 127
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 128
    .line 129
    .line 130
    move-result-object p3

    .line 131
    const-string p4, "Must have the same number of key datas %d as popup labels %d and icons %d"

    .line 132
    .line 133
    invoke-interface {p0, p4, p1, p2, p3}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    :cond_6
    return-void
.end method

.method public synthetic constructor <init>(Lqdz;Lwyx;ZZIZZZIILjava/lang/String;Lwyx;[IZILkotlin/jvm/internal/DefaultConstructorMarker;)V
    .locals 15

    move/from16 v0, p15

    and-int/lit16 v0, v0, 0x2000

    if-eqz v0, :cond_0

    const/4 v0, 0x0

    goto :goto_0

    :cond_0
    const/4 v0, 0x1

    :goto_0
    and-int v14, v0, p14

    move-object v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move/from16 v3, p3

    move/from16 v4, p4

    move/from16 v5, p5

    move/from16 v6, p6

    move/from16 v7, p7

    move/from16 v8, p8

    move/from16 v9, p9

    move/from16 v10, p10

    move-object/from16 v11, p11

    move-object/from16 v12, p12

    move-object/from16 v13, p13

    .line 137
    invoke-direct/range {v0 .. v14}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;-><init>(Lqdz;Lwyx;ZZIZZZIILjava/lang/String;Lwyx;[IZ)V

    return-void
.end method


# virtual methods
.method public final a(I)I
    .locals 1

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 4
    .line 5
    array-length v0, p0

    .line 6
    if-ge p1, v0, :cond_0

    .line 7
    .line 8
    aget p0, p0, p1

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final b()Lqey;
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const-string v0, "get(...)"

    .line 9
    .line 10
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    check-cast p0, Lqey;

    .line 14
    .line 15
    return-object p0
.end method

.method public final c(I)Ljava/lang/String;
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-ltz p1, :cond_0

    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 5
    .line 6
    invoke-virtual {p0}, Lwyx;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-ge p1, v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-string p1, "get(...)"

    .line 17
    .line 18
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    check-cast p0, Ljava/lang/String;

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-eqz p1, :cond_0

    .line 28
    .line 29
    move-object v0, p0

    .line 30
    :cond_0
    return-object v0
.end method

.method public final d()Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->a(I)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    if-eqz p0, :cond_1

    .line 13
    .line 14
    :cond_0
    const/4 v0, 0x1

    .line 15
    :cond_1
    return v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->hashCode()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 14
    .line 15
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->hashCode()I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-ne v1, v3, :cond_0

    .line 20
    .line 21
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 22
    .line 23
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 24
    .line 25
    if-ne v1, v3, :cond_0

    .line 26
    .line 27
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 28
    .line 29
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 30
    .line 31
    if-ne v1, v3, :cond_0

    .line 32
    .line 33
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 34
    .line 35
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 36
    .line 37
    if-ne v1, v3, :cond_0

    .line 38
    .line 39
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 40
    .line 41
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 42
    .line 43
    if-ne v1, v3, :cond_0

    .line 44
    .line 45
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 46
    .line 47
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 48
    .line 49
    if-ne v1, v3, :cond_0

    .line 50
    .line 51
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 52
    .line 53
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 54
    .line 55
    if-ne v1, v3, :cond_0

    .line 56
    .line 57
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 58
    .line 59
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 60
    .line 61
    if-ne v1, v3, :cond_0

    .line 62
    .line 63
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 64
    .line 65
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 66
    .line 67
    if-ne v1, v3, :cond_0

    .line 68
    .line 69
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 70
    .line 71
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 72
    .line 73
    if-ne v1, v3, :cond_0

    .line 74
    .line 75
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 76
    .line 77
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 78
    .line 79
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    if-eqz v1, :cond_0

    .line 84
    .line 85
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 86
    .line 87
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 88
    .line 89
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v1

    .line 93
    if-eqz v1, :cond_0

    .line 94
    .line 95
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 96
    .line 97
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 98
    .line 99
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([I[I)Z

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    if-eqz v1, :cond_0

    .line 104
    .line 105
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 106
    .line 107
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 108
    .line 109
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v1

    .line 113
    if-eqz v1, :cond_0

    .line 114
    .line 115
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 116
    .line 117
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 118
    .line 119
    if-eq p0, p1, :cond_1

    .line 120
    .line 121
    :cond_0
    move v0, v2

    .line 122
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 9

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->q:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    if-ne v0, v1, :cond_8

    .line 7
    .line 8
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 9
    .line 10
    invoke-virtual {v0}, Lqdz;->ordinal()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    mul-int/lit8 v0, v0, 0x1f

    .line 15
    .line 16
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 17
    .line 18
    iget-boolean v3, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 19
    .line 20
    iget v4, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 21
    .line 22
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 23
    .line 24
    const/16 v6, 0x4d5

    .line 25
    .line 26
    const/16 v7, 0x4cf

    .line 27
    .line 28
    const/4 v8, 0x1

    .line 29
    if-eq v8, v2, :cond_0

    .line 30
    .line 31
    move v2, v6

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    move v2, v7

    .line 34
    :goto_0
    add-int/2addr v0, v2

    .line 35
    mul-int/lit8 v0, v0, 0x1f

    .line 36
    .line 37
    if-eq v8, v3, :cond_1

    .line 38
    .line 39
    move v2, v6

    .line 40
    goto :goto_1

    .line 41
    :cond_1
    move v2, v7

    .line 42
    :goto_1
    add-int/2addr v0, v2

    .line 43
    mul-int/lit8 v0, v0, 0x1f

    .line 44
    .line 45
    add-int/2addr v0, v4

    .line 46
    mul-int/lit8 v0, v0, 0x1f

    .line 47
    .line 48
    invoke-virtual {v5}, Lwyx;->hashCode()I

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    add-int/2addr v0, v2

    .line 53
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 54
    .line 55
    iget-boolean v3, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 56
    .line 57
    iget-boolean v4, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 58
    .line 59
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 60
    .line 61
    mul-int/lit8 v0, v0, 0x1f

    .line 62
    .line 63
    add-int/2addr v0, v2

    .line 64
    mul-int/lit8 v0, v0, 0x1f

    .line 65
    .line 66
    if-eq v8, v3, :cond_2

    .line 67
    .line 68
    move v2, v6

    .line 69
    goto :goto_2

    .line 70
    :cond_2
    move v2, v7

    .line 71
    :goto_2
    add-int/2addr v0, v2

    .line 72
    mul-int/lit8 v0, v0, 0x1f

    .line 73
    .line 74
    if-eq v8, v4, :cond_3

    .line 75
    .line 76
    move v2, v6

    .line 77
    goto :goto_3

    .line 78
    :cond_3
    move v2, v7

    .line 79
    :goto_3
    add-int/2addr v0, v2

    .line 80
    mul-int/lit8 v0, v0, 0x1f

    .line 81
    .line 82
    invoke-static {v5}, Ljava/util/Arrays;->hashCode([I)I

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    add-int/2addr v0, v2

    .line 87
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 88
    .line 89
    mul-int/lit8 v0, v0, 0x1f

    .line 90
    .line 91
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    add-int/2addr v0, v2

    .line 96
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 97
    .line 98
    iget-boolean v3, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 99
    .line 100
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 101
    .line 102
    if-eqz v4, :cond_4

    .line 103
    .line 104
    invoke-virtual {v4}, Ljava/lang/String;->hashCode()I

    .line 105
    .line 106
    .line 107
    move-result v4

    .line 108
    goto :goto_4

    .line 109
    :cond_4
    const/4 v4, 0x0

    .line 110
    :goto_4
    mul-int/lit8 v0, v0, 0x1f

    .line 111
    .line 112
    add-int/2addr v0, v2

    .line 113
    if-eq v8, v3, :cond_5

    .line 114
    .line 115
    move v2, v6

    .line 116
    goto :goto_5

    .line 117
    :cond_5
    move v2, v7

    .line 118
    :goto_5
    mul-int/lit8 v0, v0, 0x1f

    .line 119
    .line 120
    add-int/2addr v0, v2

    .line 121
    mul-int/lit8 v0, v0, 0x1f

    .line 122
    .line 123
    add-int/2addr v0, v4

    .line 124
    mul-int/lit8 v0, v0, 0x1f

    .line 125
    .line 126
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 127
    .line 128
    if-ne v8, v2, :cond_6

    .line 129
    .line 130
    move v6, v7

    .line 131
    :cond_6
    add-int/2addr v0, v6

    .line 132
    if-ne v0, v1, :cond_7

    .line 133
    .line 134
    const v0, 0x7ffffffe

    .line 135
    .line 136
    .line 137
    :cond_7
    iput v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->q:I

    .line 138
    .line 139
    :cond_8
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 2
    .line 3
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const-string v2, "action"

    .line 8
    .line 9
    invoke-virtual {v1, v2, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    const-string v0, "keyDatas"

    .line 13
    .line 14
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 15
    .line 16
    invoke-virtual {v1, v0, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    const-string v0, "popupLabels"

    .line 20
    .line 21
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 22
    .line 23
    invoke-virtual {v1, v0, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    const-string v0, "actionOnDown"

    .line 27
    .line 28
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 29
    .line 30
    invoke-virtual {v1, v0, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 31
    .line 32
    .line 33
    const-string v0, "alwaysShowPopup"

    .line 34
    .line 35
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 36
    .line 37
    invoke-virtual {v1, v0, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 38
    .line 39
    .line 40
    const-string v0, "playMediaEffect"

    .line 41
    .line 42
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 43
    .line 44
    invoke-virtual {v1, v0, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 45
    .line 46
    .line 47
    const-string v0, "playMediaEffectOnRelease"

    .line 48
    .line 49
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 50
    .line 51
    invoke-virtual {v1, v0, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 52
    .line 53
    .line 54
    const-string v0, "iconBackgroundLevel"

    .line 55
    .line 56
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 57
    .line 58
    invoke-virtual {v1, v0, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 59
    .line 60
    .line 61
    const-string v0, "mergeInsertionIndex"

    .line 62
    .line 63
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 64
    .line 65
    invoke-virtual {v1, v0, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 66
    .line 67
    .line 68
    iget v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 69
    .line 70
    invoke-static {v0}, Lslj;->i(I)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    const-string v2, "popupLayoutId"

    .line 75
    .line 76
    invoke-virtual {v1, v2, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    const-string v0, "repeatable"

    .line 80
    .line 81
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 82
    .line 83
    invoke-virtual {v1, v0, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 84
    .line 85
    .line 86
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 87
    .line 88
    check-cast v0, Ljava/io/Serializable;

    .line 89
    .line 90
    const-string v2, "popupIcons"

    .line 91
    .line 92
    invoke-virtual {v1, v2, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    const-string v0, "contentDescription"

    .line 96
    .line 97
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 98
    .line 99
    invoke-virtual {v1, v0, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    const-string v0, "suppressLongClick"

    .line 103
    .line 104
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 105
    .line 106
    invoke-virtual {v1, v0, p0}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v1}, Lwrj;->toString()Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    return-object p0
.end method
