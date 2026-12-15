.class public final Lniv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lniv;->b:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lniv;->e:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance v0, Lbmw;

    .line 19
    .line 20
    const/16 v1, 0xc8

    .line 21
    .line 22
    invoke-direct {v0, v1}, Lbmw;-><init>(I)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lniv;->d:Ljava/lang/Object;

    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    iput-boolean v0, p0, Lniv;->a:Z

    .line 29
    .line 30
    new-instance v0, Landroid/util/SparseIntArray;

    .line 31
    .line 32
    invoke-direct {v0}, Landroid/util/SparseIntArray;-><init>()V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Lniv;->c:Ljava/lang/Object;

    .line 36
    .line 37
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;Lniw;)V
    .locals 2

    .line 41
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/EnumMap;

    const-class v1, Lnix;

    invoke-direct {v0, v1}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    iput-object v0, p0, Lniv;->e:Ljava/lang/Object;

    .line 42
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    .line 43
    iput-object p1, p0, Lniv;->c:Ljava/lang/Object;

    iput-object p2, p0, Lniv;->b:Ljava/lang/Object;

    iput-object p3, p0, Lniv;->d:Ljava/lang/Object;

    return-void

    .line 44
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 45
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    throw p0
.end method

.method public constructor <init>(Lckr;Lacxh;)V
    .locals 1

    .line 38
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lniv;->c:Ljava/lang/Object;

    iput-object p2, p0, Lniv;->e:Ljava/lang/Object;

    new-instance p1, Lckw;

    new-instance p2, Lckv;

    const/4 v0, 0x0

    invoke-direct {p2, p0, v0}, Lckv;-><init>(Ljava/lang/Object;I)V

    new-instance v0, Lluk;

    .line 39
    invoke-direct {v0}, Lluk;-><init>()V

    invoke-direct {p1, v0, p2}, Lckw;-><init>(Lluk;Lacxs;)V

    iput-object p1, p0, Lniv;->d:Ljava/lang/Object;

    new-instance p2, Lckq;

    move-object v0, p1

    check-cast v0, Lckw;

    .line 40
    invoke-direct {p2, p1}, Lckq;-><init>(Lckw;)V

    iput-object p2, p0, Lniv;->b:Ljava/lang/Object;

    return-void
.end method

.method private static i(Ljava/lang/String;C)Ljava/lang/String;
    .locals 8

    .line 1
    invoke-static {p1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lwcs;->A(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Lwqb;

    .line 14
    .line 15
    invoke-direct {v1, p1}, Lwqb;-><init>(C)V

    .line 16
    .line 17
    .line 18
    const-string p1, "%"

    .line 19
    .line 20
    invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-nez v0, :cond_0

    .line 29
    .line 30
    invoke-virtual {v1, p0}, Lwqk;->m(Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_1

    .line 35
    :cond_0
    const/4 v2, 0x1

    .line 36
    const/4 v3, 0x0

    .line 37
    if-ne v0, v2, :cond_1

    .line 38
    .line 39
    invoke-interface {p1, v3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    invoke-virtual {v1, p0, p1}, Lwqk;->f(Ljava/lang/CharSequence;C)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_1

    .line 48
    :cond_1
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-virtual {v1, p0, v3}, Lwqk;->e(Ljava/lang/CharSequence;I)I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    const/4 v4, -0x1

    .line 57
    if-eq v0, v4, :cond_2

    .line 58
    .line 59
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    mul-int/lit8 v6, v5, 0x3

    .line 64
    .line 65
    div-int/lit8 v6, v6, 0x2

    .line 66
    .line 67
    new-instance v7, Ljava/lang/StringBuilder;

    .line 68
    .line 69
    add-int/lit8 v6, v6, 0x10

    .line 70
    .line 71
    invoke-direct {v7, v6}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 72
    .line 73
    .line 74
    :goto_0
    invoke-virtual {v7, p0, v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    invoke-virtual {v7, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    add-int/lit8 v3, v0, 0x1

    .line 81
    .line 82
    invoke-virtual {v1, p0, v3}, Lwqk;->e(Ljava/lang/CharSequence;I)I

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    if-ne v0, v4, :cond_3

    .line 87
    .line 88
    invoke-virtual {v7, p0, v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    :cond_2
    :goto_1
    return-object p0

    .line 96
    :cond_3
    goto :goto_0
.end method

.method private static j(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    const/16 v0, 0x25

    .line 2
    .line 3
    invoke-static {p0, v0}, Lniv;->i(Ljava/lang/String;C)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/16 v0, 0x7c

    .line 8
    .line 9
    invoke-static {p0, v0}, Lniv;->i(Ljava/lang/String;C)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/16 v0, 0x3e

    .line 14
    .line 15
    invoke-static {p0, v0}, Lniv;->i(Ljava/lang/String;C)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method


# virtual methods
.method public final a()Lniy;
    .locals 7

    .line 1
    iget-boolean v0, p0, Lniv;->a:Z

    .line 2
    .line 3
    iget-object v1, p0, Lniv;->c:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast v1, Landroid/content/Context;

    .line 8
    .line 9
    invoke-virtual {v1}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    check-cast v1, Landroid/content/Context;

    .line 15
    .line 16
    invoke-virtual {v1}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    :goto_0
    iget-object v1, p0, Lniv;->e:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object p0, p0, Lniv;->b:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-static {v1}, Lwcs;->T(Ljava/util/Map;)Lwze;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    new-instance v2, Ljava/lang/StringBuilder;

    .line 29
    .line 30
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 31
    .line 32
    .line 33
    check-cast p0, Ljava/lang/String;

    .line 34
    .line 35
    invoke-static {p0}, Lniv;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1}, Lwze;->js()Lxaf;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 51
    .line 52
    .line 53
    move-result v4

    .line 54
    if-eqz v4, :cond_1

    .line 55
    .line 56
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    check-cast v4, Ljava/util/Map$Entry;

    .line 61
    .line 62
    const/16 v5, 0x7c

    .line 63
    .line 64
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    check-cast v5, Lnix;

    .line 72
    .line 73
    invoke-virtual {v5}, Lnix;->toString()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v5

    .line 77
    invoke-static {v5}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v5

    .line 81
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    const/16 v5, 0x3e

    .line 85
    .line 86
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    check-cast v4, Ljava/lang/String;

    .line 94
    .line 95
    invoke-static {v4}, Lniv;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_1
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    const/16 v3, 0x25

    .line 108
    .line 109
    invoke-static {v2, v3}, Lniv;->i(Ljava/lang/String;C)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    const/16 v3, 0x2f

    .line 114
    .line 115
    invoke-static {v2, v3}, Lniv;->i(Ljava/lang/String;C)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    new-instance v3, Lniy;

    .line 120
    .line 121
    const-string v4, "auto_clean"

    .line 122
    .line 123
    filled-new-array {v4, v2}, [Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v2

    .line 127
    const/4 v4, 0x0

    .line 128
    :goto_2
    const/4 v5, 0x2

    .line 129
    if-ge v4, v5, :cond_2

    .line 130
    .line 131
    aget-object v5, v2, v4

    .line 132
    .line 133
    new-instance v6, Ljava/io/File;

    .line 134
    .line 135
    invoke-direct {v6, v0, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    add-int/lit8 v4, v4, 0x1

    .line 139
    .line 140
    move-object v0, v6

    .line 141
    goto :goto_2

    .line 142
    :cond_2
    invoke-direct {v3, v0, p0, v1}, Lniy;-><init>(Ljava/io/File;Ljava/lang/String;Ljava/util/Map;)V

    .line 143
    .line 144
    .line 145
    return-object v3
.end method

.method public final b()V
    .locals 3

    .line 1
    iget-object v0, p0, Lniv;->d:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lniw;

    .line 4
    .line 5
    iget-wide v0, v0, Lniw;->b:J

    .line 6
    .line 7
    sget-object v2, Lnix;->a:Lnix;

    .line 8
    .line 9
    invoke-static {v0, v1}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object p0, p0, Lniv;->e:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Ljava/util/EnumMap;

    .line 16
    .line 17
    invoke-virtual {p0, v2, v0}, Ljava/util/EnumMap;->put(Ljava/lang/Enum;Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lniv;->d:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lniw;

    .line 4
    .line 5
    iget-object v0, v0, Lniw;->a:Ljava/lang/String;

    .line 6
    .line 7
    iget-object p0, p0, Lniv;->e:Ljava/lang/Object;

    .line 8
    .line 9
    sget-object v1, Lnix;->b:Lnix;

    .line 10
    .line 11
    check-cast p0, Ljava/util/EnumMap;

    .line 12
    .line 13
    invoke-virtual {p0, v1, v0}, Ljava/util/EnumMap;->put(Ljava/lang/Enum;Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lniv;->a:Z

    .line 3
    .line 4
    return-void
.end method

.method public final e(Ljava/util/List;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Lniv;->d:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lhgt;

    .line 15
    .line 16
    invoke-interface {v1, v2}, Lbmv;->b(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    add-int/lit8 v0, v0, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    return-void
.end method

.method public final f(IFFJ)V
    .locals 3

    .line 1
    iget-object v0, p0, Lniv;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Landroid/util/SparseArray;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Ljava/util/List;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    new-instance v1, Ljava/util/ArrayList;

    .line 14
    .line 15
    const/4 v2, 0x2

    .line 16
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, p1, v1}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Lniv;->d:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-interface {p0}, Lbmv;->a()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lhgt;

    .line 29
    .line 30
    if-nez p0, :cond_1

    .line 31
    .line 32
    new-instance p0, Lhgt;

    .line 33
    .line 34
    invoke-direct {p0, p2, p3, p4, p5}, Lhgt;-><init>(FFJ)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    invoke-virtual {p0, p2, p3, p4, p5}, Lhgt;->a(FFJ)V

    .line 39
    .line 40
    .line 41
    :goto_0
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    return-void
.end method

.method public final g(Ljava/util/List;Lhex;J)Z
    .locals 17

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    iget-object v1, v1, Lhex;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;

    .line 8
    .line 9
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->i:Landroid/graphics/Canvas;

    .line 10
    .line 11
    const/4 v3, -0x1

    .line 12
    const/4 v8, 0x0

    .line 13
    if-eqz v2, :cond_3

    .line 14
    .line 15
    invoke-interface {v0, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    check-cast v4, Lhgt;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 22
    .line 23
    .line 24
    move-result v9

    .line 25
    move-object v10, v4

    .line 26
    move v11, v8

    .line 27
    :goto_0
    if-ge v11, v9, :cond_3

    .line 28
    .line 29
    invoke-interface {v0, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    move-object v12, v4

    .line 34
    check-cast v12, Lhgt;

    .line 35
    .line 36
    iget v4, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->c:I

    .line 37
    .line 38
    iget v5, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->b:I

    .line 39
    .line 40
    iget v6, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->d:I

    .line 41
    .line 42
    sub-int v6, v9, v6

    .line 43
    .line 44
    if-ge v11, v6, :cond_0

    .line 45
    .line 46
    int-to-float v4, v4

    .line 47
    iget v5, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->e:F

    .line 48
    .line 49
    sub-int/2addr v6, v11

    .line 50
    int-to-float v6, v6

    .line 51
    mul-float/2addr v5, v6

    .line 52
    sub-float/2addr v4, v5

    .line 53
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    iget v5, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->b:I

    .line 58
    .line 59
    int-to-float v5, v5

    .line 60
    iget v6, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->f:F

    .line 61
    .line 62
    iget v7, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->d:I

    .line 63
    .line 64
    sub-int v7, v9, v7

    .line 65
    .line 66
    sub-int/2addr v7, v11

    .line 67
    int-to-float v7, v7

    .line 68
    mul-float/2addr v6, v7

    .line 69
    sub-float/2addr v5, v6

    .line 70
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    :cond_0
    if-lez v4, :cond_2

    .line 75
    .line 76
    if-lez v5, :cond_2

    .line 77
    .line 78
    iget-wide v6, v12, Lhgt;->c:J

    .line 79
    .line 80
    sub-long v6, p3, v6

    .line 81
    .line 82
    const-wide/16 v13, 0x3e8

    .line 83
    .line 84
    cmp-long v15, v6, v13

    .line 85
    .line 86
    if-gtz v15, :cond_2

    .line 87
    .line 88
    sub-long v6, v13, v6

    .line 89
    .line 90
    move-wide v15, v13

    .line 91
    int-to-long v13, v4

    .line 92
    mul-long/2addr v13, v6

    .line 93
    div-long/2addr v13, v15

    .line 94
    int-to-long v4, v5

    .line 95
    mul-long/2addr v4, v6

    .line 96
    div-long/2addr v4, v15

    .line 97
    if-gez v3, :cond_1

    .line 98
    .line 99
    move v15, v11

    .line 100
    goto :goto_1

    .line 101
    :cond_1
    move v15, v3

    .line 102
    :goto_1
    iget-object v7, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->g:Landroid/graphics/Paint;

    .line 103
    .line 104
    long-to-int v3, v13

    .line 105
    invoke-virtual {v7, v3}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 106
    .line 107
    .line 108
    long-to-int v3, v4

    .line 109
    int-to-float v3, v3

    .line 110
    invoke-virtual {v7, v3}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 111
    .line 112
    .line 113
    iget v3, v10, Lhgt;->a:F

    .line 114
    .line 115
    iget v4, v10, Lhgt;->b:F

    .line 116
    .line 117
    iget v5, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->k:I

    .line 118
    .line 119
    int-to-float v5, v5

    .line 120
    add-float/2addr v4, v5

    .line 121
    move v6, v5

    .line 122
    iget v5, v12, Lhgt;->a:F

    .line 123
    .line 124
    iget v13, v12, Lhgt;->b:F

    .line 125
    .line 126
    add-float/2addr v6, v13

    .line 127
    invoke-virtual/range {v2 .. v7}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 128
    .line 129
    .line 130
    iget v3, v10, Lhgt;->a:F

    .line 131
    .line 132
    iget v4, v12, Lhgt;->a:F

    .line 133
    .line 134
    invoke-static {v3, v4}, Ljava/lang/Math;->min(FF)F

    .line 135
    .line 136
    .line 137
    move-result v3

    .line 138
    float-to-int v3, v3

    .line 139
    iget v4, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->b:I

    .line 140
    .line 141
    sub-int/2addr v3, v4

    .line 142
    iget v4, v10, Lhgt;->a:F

    .line 143
    .line 144
    iget v5, v12, Lhgt;->a:F

    .line 145
    .line 146
    invoke-static {v4, v5}, Ljava/lang/Math;->max(FF)F

    .line 147
    .line 148
    .line 149
    move-result v4

    .line 150
    float-to-int v4, v4

    .line 151
    iget v5, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->b:I

    .line 152
    .line 153
    add-int/2addr v4, v5

    .line 154
    iget v5, v10, Lhgt;->b:F

    .line 155
    .line 156
    iget v6, v12, Lhgt;->b:F

    .line 157
    .line 158
    invoke-static {v5, v6}, Ljava/lang/Math;->min(FF)F

    .line 159
    .line 160
    .line 161
    move-result v5

    .line 162
    float-to-int v5, v5

    .line 163
    iget v6, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->b:I

    .line 164
    .line 165
    sub-int/2addr v5, v6

    .line 166
    iget v6, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->k:I

    .line 167
    .line 168
    add-int/2addr v5, v6

    .line 169
    iget v6, v10, Lhgt;->b:F

    .line 170
    .line 171
    iget v7, v12, Lhgt;->b:F

    .line 172
    .line 173
    invoke-static {v6, v7}, Ljava/lang/Math;->max(FF)F

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    float-to-int v6, v6

    .line 178
    iget v7, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->b:I

    .line 179
    .line 180
    add-int/2addr v6, v7

    .line 181
    iget v7, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->k:I

    .line 182
    .line 183
    add-int/2addr v6, v7

    .line 184
    iget-object v7, v1, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->h:Landroid/graphics/Rect;

    .line 185
    .line 186
    invoke-virtual {v7, v3, v5, v4, v6}, Landroid/graphics/Rect;->union(IIII)V

    .line 187
    .line 188
    .line 189
    move v3, v15

    .line 190
    :cond_2
    add-int/lit8 v11, v11, 0x1

    .line 191
    .line 192
    move-object v10, v12

    .line 193
    goto/16 :goto_0

    .line 194
    .line 195
    :cond_3
    if-lez v3, :cond_4

    .line 196
    .line 197
    invoke-interface {v0, v8, v3}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    move-object/from16 v1, p0

    .line 202
    .line 203
    invoke-virtual {v1, v0}, Lniv;->e(Ljava/util/List;)V

    .line 204
    .line 205
    .line 206
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 207
    .line 208
    .line 209
    goto :goto_2

    .line 210
    :cond_4
    move-object/from16 v1, p0

    .line 211
    .line 212
    if-gez v3, :cond_5

    .line 213
    .line 214
    invoke-virtual/range {p0 .. p1}, Lniv;->e(Ljava/util/List;)V

    .line 215
    .line 216
    .line 217
    const/4 v8, 0x1

    .line 218
    :cond_5
    :goto_2
    return v8
.end method

.method public final h()V
    .locals 4

    .line 1
    iget-object v0, p0, Lniv;->c:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0}, Lckr;->M()Lcdc;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object v1, v1, Lcdc;->c:Lcdb;

    .line 8
    .line 9
    sget-object v2, Lcdb;->b:Lcdb;

    .line 10
    .line 11
    if-ne v1, v2, :cond_1

    .line 12
    .line 13
    iget-boolean v1, p0, Lniv;->a:Z

    .line 14
    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Lniv;->e:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-interface {v1}, Lacxh;->a()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    invoke-interface {v0}, Lckr;->M()Lcdc;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    new-instance v1, Lmn;

    .line 27
    .line 28
    const/4 v2, 0x3

    .line 29
    const/4 v3, 0x0

    .line 30
    invoke-direct {v1, p0, v2, v3}, Lmn;-><init>(Ljava/lang/Object;I[B)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0, v1}, Lcdc;->a(Lcdg;)V

    .line 34
    .line 35
    .line 36
    const/4 v0, 0x1

    .line 37
    iput-boolean v0, p0, Lniv;->a:Z

    .line 38
    .line 39
    return-void

    .line 40
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string v0, "SavedStateRegistry was already attached."

    .line 43
    .line 44
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 49
    .line 50
    const-string v0, "Restarter must be created only during owner\'s initialization stage"

    .line 51
    .line 52
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    throw p0
.end method
