.class public final Lrbk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/Set;

.field public static final b:Ljava/util/Set;

.field public static final c:Ljava/util/Set;

.field public static final n:Lrfl;


# instance fields
.field public final d:Lrbl;

.field public final e:Ljava/util/List;

.field public final f:Lacxh;

.field public final g:Lacxh;

.field public final h:Lacxh;

.field public final i:Lacxh;

.field public final j:Lacxh;

.field public final k:Lacxh;

.field public final l:Z

.field public final m:Z

.field private final o:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    new-instance v0, Lrfl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrbk;->n:Lrfl;

    .line 7
    .line 8
    const/16 v0, 0x8

    .line 9
    .line 10
    new-array v0, v0, [Lrbl;

    .line 11
    .line 12
    sget-object v1, Lrbl;->f:Lrbl;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    aput-object v1, v0, v2

    .line 16
    .line 17
    sget-object v1, Lrbl;->g:Lrbl;

    .line 18
    .line 19
    const/4 v3, 0x1

    .line 20
    aput-object v1, v0, v3

    .line 21
    .line 22
    sget-object v1, Lrbl;->h:Lrbl;

    .line 23
    .line 24
    const/4 v4, 0x2

    .line 25
    aput-object v1, v0, v4

    .line 26
    .line 27
    sget-object v1, Lrbl;->i:Lrbl;

    .line 28
    .line 29
    const/4 v5, 0x3

    .line 30
    aput-object v1, v0, v5

    .line 31
    .line 32
    const/4 v1, 0x4

    .line 33
    sget-object v6, Lrbl;->j:Lrbl;

    .line 34
    .line 35
    aput-object v6, v0, v1

    .line 36
    .line 37
    const/4 v1, 0x5

    .line 38
    sget-object v6, Lrbl;->k:Lrbl;

    .line 39
    .line 40
    aput-object v6, v0, v1

    .line 41
    .line 42
    const/4 v1, 0x6

    .line 43
    sget-object v6, Lrbl;->l:Lrbl;

    .line 44
    .line 45
    aput-object v6, v0, v1

    .line 46
    .line 47
    const/4 v1, 0x7

    .line 48
    sget-object v6, Lrbl;->v:Lrbl;

    .line 49
    .line 50
    aput-object v6, v0, v1

    .line 51
    .line 52
    invoke-static {v0}, Lzws;->T([Ljava/lang/Object;)Ljava/util/Set;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sput-object v0, Lrbk;->a:Ljava/util/Set;

    .line 57
    .line 58
    new-array v0, v5, [Lrbl;

    .line 59
    .line 60
    sget-object v1, Lrbl;->j:Lrbl;

    .line 61
    .line 62
    aput-object v1, v0, v2

    .line 63
    .line 64
    sget-object v1, Lrbl;->k:Lrbl;

    .line 65
    .line 66
    aput-object v1, v0, v3

    .line 67
    .line 68
    sget-object v1, Lrbl;->l:Lrbl;

    .line 69
    .line 70
    aput-object v1, v0, v4

    .line 71
    .line 72
    invoke-static {v0}, Lzws;->T([Ljava/lang/Object;)Ljava/util/Set;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    sput-object v0, Lrbk;->b:Ljava/util/Set;

    .line 77
    .line 78
    new-array v0, v4, [Lrbl;

    .line 79
    .line 80
    sget-object v1, Lrbl;->g:Lrbl;

    .line 81
    .line 82
    aput-object v1, v0, v2

    .line 83
    .line 84
    sget-object v1, Lrbl;->h:Lrbl;

    .line 85
    .line 86
    aput-object v1, v0, v3

    .line 87
    .line 88
    invoke-static {v0}, Lzws;->T([Ljava/lang/Object;)Ljava/util/Set;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    sput-object v0, Lrbk;->c:Ljava/util/Set;

    .line 93
    .line 94
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lrbl;Ljava/util/List;Lacxh;Lacxh;Lacxh;Lacxh;Lacxh;Lacxh;ZZ)V
    .locals 1

    .line 118
    const-string v0, "source"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "category"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onSuggestionsShowing"

    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onSuggestionsShown"

    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onRequestToShowFailed"

    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onSuggestionsHidden"

    invoke-static {p7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onPendingSuggestionsShowing"

    invoke-static {p8, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onPassiveHiddenSuggestionsReshow"

    invoke-static {p9, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrbk;->o:Ljava/lang/String;

    iput-object p2, p0, Lrbk;->d:Lrbl;

    iput-object p3, p0, Lrbk;->e:Ljava/util/List;

    iput-object p4, p0, Lrbk;->f:Lacxh;

    iput-object p5, p0, Lrbk;->g:Lacxh;

    iput-object p6, p0, Lrbk;->h:Lacxh;

    iput-object p7, p0, Lrbk;->i:Lacxh;

    iput-object p8, p0, Lrbk;->j:Lacxh;

    iput-object p9, p0, Lrbk;->k:Lacxh;

    iput-boolean p10, p0, Lrbk;->l:Z

    iput-boolean p11, p0, Lrbk;->m:Z

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;Lrbl;Ljava/util/List;Lacxh;Lacxh;ZI)V
    .locals 12

    .line 1
    move/from16 v0, p7

    .line 2
    .line 3
    and-int/lit8 v1, v0, 0x8

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    new-instance v1, Lcti;

    .line 8
    .line 9
    const/16 v2, 0x10

    .line 10
    .line 11
    invoke-direct {v1, v2}, Lcti;-><init>(I)V

    .line 12
    .line 13
    .line 14
    move-object v4, v1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    move-object/from16 v4, p4

    .line 17
    .line 18
    :goto_0
    and-int/lit8 v1, v0, 0x10

    .line 19
    .line 20
    if-eqz v1, :cond_1

    .line 21
    .line 22
    new-instance v1, Lcti;

    .line 23
    .line 24
    const/16 v2, 0x11

    .line 25
    .line 26
    invoke-direct {v1, v2}, Lcti;-><init>(I)V

    .line 27
    .line 28
    .line 29
    move-object v5, v1

    .line 30
    goto :goto_1

    .line 31
    :cond_1
    move-object/from16 v5, p5

    .line 32
    .line 33
    :goto_1
    and-int/lit8 v1, v0, 0x20

    .line 34
    .line 35
    const/4 v2, 0x0

    .line 36
    if-eqz v1, :cond_2

    .line 37
    .line 38
    new-instance v1, Lcti;

    .line 39
    .line 40
    const/16 v3, 0x12

    .line 41
    .line 42
    invoke-direct {v1, v3}, Lcti;-><init>(I)V

    .line 43
    .line 44
    .line 45
    move-object v6, v1

    .line 46
    goto :goto_2

    .line 47
    :cond_2
    move-object v6, v2

    .line 48
    :goto_2
    and-int/lit8 v1, v0, 0x40

    .line 49
    .line 50
    if-eqz v1, :cond_3

    .line 51
    .line 52
    new-instance v1, Lcti;

    .line 53
    .line 54
    const/16 v3, 0x13

    .line 55
    .line 56
    invoke-direct {v1, v3}, Lcti;-><init>(I)V

    .line 57
    .line 58
    .line 59
    move-object v7, v1

    .line 60
    goto :goto_3

    .line 61
    :cond_3
    move-object v7, v2

    .line 62
    :goto_3
    and-int/lit16 v1, v0, 0x80

    .line 63
    .line 64
    if-eqz v1, :cond_4

    .line 65
    .line 66
    new-instance v1, Lcti;

    .line 67
    .line 68
    const/16 v3, 0x14

    .line 69
    .line 70
    invoke-direct {v1, v3}, Lcti;-><init>(I)V

    .line 71
    .line 72
    .line 73
    move-object v8, v1

    .line 74
    goto :goto_4

    .line 75
    :cond_4
    move-object v8, v2

    .line 76
    :goto_4
    and-int/lit16 v1, v0, 0x100

    .line 77
    .line 78
    const/4 v3, 0x1

    .line 79
    if-eqz v1, :cond_5

    .line 80
    .line 81
    new-instance v1, Lrbi;

    .line 82
    .line 83
    invoke-direct {v1, v3}, Lrbi;-><init>(I)V

    .line 84
    .line 85
    .line 86
    move-object v9, v1

    .line 87
    goto :goto_5

    .line 88
    :cond_5
    move-object v9, v2

    .line 89
    :goto_5
    and-int/lit8 v1, v0, 0x4

    .line 90
    .line 91
    if-eqz v1, :cond_6

    .line 92
    .line 93
    move-object p3, v2

    .line 94
    :cond_6
    and-int/lit16 v1, v0, 0x200

    .line 95
    .line 96
    const/4 v2, 0x0

    .line 97
    if-eqz v1, :cond_7

    .line 98
    .line 99
    move v10, v2

    .line 100
    goto :goto_6

    .line 101
    :cond_7
    move v10, v3

    .line 102
    :goto_6
    and-int/lit16 v0, v0, 0x400

    .line 103
    .line 104
    if-nez v0, :cond_8

    .line 105
    .line 106
    move v2, v3

    .line 107
    :cond_8
    xor-int/2addr v2, v3

    .line 108
    or-int v11, v2, p6

    .line 109
    .line 110
    move-object v0, p0

    .line 111
    move-object v1, p1

    .line 112
    move-object v2, p2

    .line 113
    move-object v3, p3

    .line 114
    invoke-direct/range {v0 .. v11}, Lrbk;-><init>(Ljava/lang/String;Lrbl;Ljava/util/List;Lacxh;Lacxh;Lacxh;Lacxh;Lacxh;Lacxh;ZZ)V

    .line 115
    .line 116
    .line 117
    return-void
.end method

.method public static final a(Lrbl;)Z
    .locals 1

    .line 1
    const-string v0, "category"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lrbk;->a:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v0, p0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public static final b(Lrbl;)Z
    .locals 1

    .line 1
    const-string v0, "category"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lrbl;->d:Lrbl;

    .line 7
    .line 8
    if-ne p0, v0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public static final c(Lrbl;)Z
    .locals 1

    .line 1
    const-string v0, "category"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lrbk;->b:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v0, p0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lrbk;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lrbk;

    .line 10
    .line 11
    iget-object v1, p0, Lrbk;->o:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v3, p1, Lrbk;->o:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lrbk;->d:Lrbl;

    .line 22
    .line 23
    iget-object v3, p1, Lrbk;->d:Lrbl;

    .line 24
    .line 25
    if-ne v1, v3, :cond_0

    .line 26
    .line 27
    iget-object v1, p0, Lrbk;->e:Ljava/util/List;

    .line 28
    .line 29
    iget-object v3, p1, Lrbk;->e:Ljava/util/List;

    .line 30
    .line 31
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    iget-object v1, p0, Lrbk;->f:Lacxh;

    .line 38
    .line 39
    iget-object v3, p1, Lrbk;->f:Lacxh;

    .line 40
    .line 41
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-eqz v1, :cond_0

    .line 46
    .line 47
    iget-object v1, p0, Lrbk;->g:Lacxh;

    .line 48
    .line 49
    iget-object v3, p1, Lrbk;->g:Lacxh;

    .line 50
    .line 51
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-eqz v1, :cond_0

    .line 56
    .line 57
    iget-object v1, p0, Lrbk;->h:Lacxh;

    .line 58
    .line 59
    iget-object v3, p1, Lrbk;->h:Lacxh;

    .line 60
    .line 61
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-eqz v1, :cond_0

    .line 66
    .line 67
    iget-object v1, p0, Lrbk;->i:Lacxh;

    .line 68
    .line 69
    iget-object v3, p1, Lrbk;->i:Lacxh;

    .line 70
    .line 71
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-eqz v1, :cond_0

    .line 76
    .line 77
    iget-object v1, p0, Lrbk;->j:Lacxh;

    .line 78
    .line 79
    iget-object v3, p1, Lrbk;->j:Lacxh;

    .line 80
    .line 81
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    if-eqz v1, :cond_0

    .line 86
    .line 87
    iget-object v1, p0, Lrbk;->k:Lacxh;

    .line 88
    .line 89
    iget-object v3, p1, Lrbk;->k:Lacxh;

    .line 90
    .line 91
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    if-eqz v1, :cond_0

    .line 96
    .line 97
    iget-boolean v1, p0, Lrbk;->l:Z

    .line 98
    .line 99
    iget-boolean v3, p1, Lrbk;->l:Z

    .line 100
    .line 101
    if-ne v1, v3, :cond_0

    .line 102
    .line 103
    iget-boolean p0, p0, Lrbk;->m:Z

    .line 104
    .line 105
    iget-boolean p1, p1, Lrbk;->m:Z

    .line 106
    .line 107
    if-eq p0, p1, :cond_1

    .line 108
    .line 109
    :cond_0
    move v0, v2

    .line 110
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Lrbk;->o:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Lrbk;->d:Lrbl;

    .line 10
    .line 11
    invoke-virtual {v1}, Lrbl;->hashCode()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-object v1, p0, Lrbk;->e:Ljava/util/List;

    .line 17
    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    :goto_0
    mul-int/lit8 v0, v0, 0x1f

    .line 27
    .line 28
    add-int/2addr v0, v1

    .line 29
    mul-int/lit8 v0, v0, 0x1f

    .line 30
    .line 31
    iget-object v1, p0, Lrbk;->f:Lacxh;

    .line 32
    .line 33
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    add-int/2addr v0, v1

    .line 38
    mul-int/lit8 v0, v0, 0x1f

    .line 39
    .line 40
    iget-object v1, p0, Lrbk;->g:Lacxh;

    .line 41
    .line 42
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    add-int/2addr v0, v1

    .line 47
    mul-int/lit8 v0, v0, 0x1f

    .line 48
    .line 49
    iget-object v1, p0, Lrbk;->h:Lacxh;

    .line 50
    .line 51
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    add-int/2addr v0, v1

    .line 56
    mul-int/lit8 v0, v0, 0x1f

    .line 57
    .line 58
    iget-object v1, p0, Lrbk;->i:Lacxh;

    .line 59
    .line 60
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    add-int/2addr v0, v1

    .line 65
    mul-int/lit8 v0, v0, 0x1f

    .line 66
    .line 67
    iget-object v1, p0, Lrbk;->j:Lacxh;

    .line 68
    .line 69
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    add-int/2addr v0, v1

    .line 74
    mul-int/lit8 v0, v0, 0x1f

    .line 75
    .line 76
    iget-object v1, p0, Lrbk;->k:Lacxh;

    .line 77
    .line 78
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    add-int/2addr v0, v1

    .line 83
    mul-int/lit8 v0, v0, 0x1f

    .line 84
    .line 85
    iget-boolean v1, p0, Lrbk;->l:Z

    .line 86
    .line 87
    invoke-static {v1}, La;->i(Z)I

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    add-int/2addr v0, v1

    .line 92
    mul-int/lit8 v0, v0, 0x1f

    .line 93
    .line 94
    iget-boolean p0, p0, Lrbk;->m:Z

    .line 95
    .line 96
    invoke-static {p0}, La;->i(Z)I

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    add-int/2addr v0, p0

    .line 101
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "ProactiveSuggestions(source="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lrbk;->o:Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", category="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Lrbk;->d:Lrbl;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", suggestionViews="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lrbk;->e:Ljava/util/List;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, ", onSuggestionsShowing="

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget-object v1, p0, Lrbk;->f:Lacxh;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v1, ", onSuggestionsShown="

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    iget-object v1, p0, Lrbk;->g:Lacxh;

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    const-string v1, ", onRequestToShowFailed="

    .line 54
    .line 55
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    iget-object v1, p0, Lrbk;->h:Lacxh;

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v1, ", onSuggestionsHidden="

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    iget-object v1, p0, Lrbk;->i:Lacxh;

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const-string v1, ", onPendingSuggestionsShowing="

    .line 74
    .line 75
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    iget-object v1, p0, Lrbk;->j:Lacxh;

    .line 79
    .line 80
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    const-string v1, ", onPassiveHiddenSuggestionsReshow="

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    iget-object v1, p0, Lrbk;->k:Lacxh;

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    const-string v1, ", persistWhileSwitchingKeyboard="

    .line 94
    .line 95
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    iget-boolean v1, p0, Lrbk;->l:Z

    .line 99
    .line 100
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    const-string v1, ", showCloseChip="

    .line 104
    .line 105
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    iget-boolean p0, p0, Lrbk;->m:Z

    .line 109
    .line 110
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    const/16 p0, 0x29

    .line 114
    .line 115
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    return-object p0
.end method
