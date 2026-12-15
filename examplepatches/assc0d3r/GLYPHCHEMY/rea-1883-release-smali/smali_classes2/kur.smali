.class public final Lkur;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lkur;->a:Z

    .line 6
    .line 7
    iput-object p1, p0, Lkur;->b:Ljava/lang/Object;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/widget/CheckedTextView;)V
    .locals 0

    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkur;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Leht;)V
    .locals 1

    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput-boolean v0, p0, Lkur;->a:Z

    iput-object p1, p0, Lkur;->b:Ljava/lang/Object;

    return-void
.end method

.method public static a(Ljava/util/List;Leht;)Z
    .locals 2

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Leht;

    .line 16
    .line 17
    sget-object v1, Leht;->a:Leht;

    .line 18
    .line 19
    if-eq v0, v1, :cond_0

    .line 20
    .line 21
    if-eq v0, p1, :cond_0

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x1

    .line 25
    goto :goto_1

    .line 26
    :cond_1
    const/4 p0, 0x0

    .line 27
    :goto_1
    return p0
.end method

.method public static b(Lehw;ILjava/util/List;ILejl;)Z
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lehw;->b(I)Lehx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0, p2, p3, p4}, Lkur;->c(Lehx;Ljava/util/List;ILejl;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v1, :cond_3

    .line 11
    .line 12
    iget v0, v0, Lehx;->d:I

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    if-ne v0, v1, :cond_1

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    :goto_0
    if-ltz p3, :cond_3

    .line 20
    .line 21
    add-int/lit8 p4, p1, -0x1

    .line 22
    .line 23
    invoke-static {p0, p4, p2, p3}, Lkur;->i(Lehw;ILjava/util/List;I)Z

    .line 24
    .line 25
    .line 26
    move-result p4

    .line 27
    if-nez p4, :cond_0

    .line 28
    .line 29
    add-int/lit8 p3, p3, -0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move v2, v1

    .line 33
    goto :goto_1

    .line 34
    :cond_1
    const/4 v1, 0x2

    .line 35
    if-ne v0, v1, :cond_2

    .line 36
    .line 37
    add-int/lit8 p1, p1, -0x1

    .line 38
    .line 39
    invoke-static {p0, p1, p2, p3}, Lkur;->i(Lehw;ILjava/util/List;I)Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    goto :goto_1

    .line 44
    :cond_2
    invoke-static {p2, p3, p4}, Lkur;->h(Ljava/util/List;ILejl;)I

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-lez v0, :cond_3

    .line 49
    .line 50
    add-int/lit8 p1, p1, -0x1

    .line 51
    .line 52
    iget-object p4, p4, Lejl;->u:Lejj;

    .line 53
    .line 54
    invoke-interface {p4}, Lejj;->n()Ljava/util/List;

    .line 55
    .line 56
    .line 57
    move-result-object p4

    .line 58
    add-int/lit8 v0, v0, -0x1

    .line 59
    .line 60
    invoke-interface {p4, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p4

    .line 64
    check-cast p4, Lejl;

    .line 65
    .line 66
    invoke-static {p0, p1, p2, p3, p4}, Lkur;->b(Lehw;ILjava/util/List;ILejl;)Z

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    :cond_3
    :goto_1
    return v2
.end method

.method public static c(Lehx;Ljava/util/List;ILejl;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lehx;->a:Ljava/lang/String;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    const-string v2, "G"

    .line 7
    .line 8
    invoke-virtual {v0, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    instance-of v0, p3, Leim;

    .line 15
    .line 16
    if-nez v0, :cond_1

    .line 17
    .line 18
    goto :goto_2

    .line 19
    :cond_0
    invoke-virtual {p3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-virtual {v2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 28
    .line 29
    invoke-virtual {v2, v3}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_6

    .line 38
    .line 39
    :cond_1
    iget-object v0, p0, Lehx;->b:Ljava/util/List;

    .line 40
    .line 41
    if-eqz v0, :cond_4

    .line 42
    .line 43
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-eqz v2, :cond_4

    .line 52
    .line 53
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    check-cast v2, Lueq;

    .line 58
    .line 59
    iget-object v3, v2, Lueq;->b:Ljava/lang/Object;

    .line 60
    .line 61
    const-string v4, "id"

    .line 62
    .line 63
    if-ne v3, v4, :cond_2

    .line 64
    .line 65
    iget-object v2, v2, Lueq;->c:Ljava/lang/Object;

    .line 66
    .line 67
    iget-object v3, p3, Lejl;->o:Ljava/lang/String;

    .line 68
    .line 69
    check-cast v2, Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    if-nez v2, :cond_3

    .line 76
    .line 77
    goto :goto_2

    .line 78
    :cond_2
    const-string v4, "class"

    .line 79
    .line 80
    if-ne v3, v4, :cond_6

    .line 81
    .line 82
    iget-object v3, p3, Lejl;->s:Ljava/util/List;

    .line 83
    .line 84
    if-eqz v3, :cond_6

    .line 85
    .line 86
    iget-object v2, v2, Lueq;->c:Ljava/lang/Object;

    .line 87
    .line 88
    invoke-interface {v3, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v2

    .line 92
    if-eqz v2, :cond_6

    .line 93
    .line 94
    :cond_3
    goto :goto_0

    .line 95
    :cond_4
    iget-object p0, p0, Lehx;->c:Ljava/util/List;

    .line 96
    .line 97
    if-eqz p0, :cond_5

    .line 98
    .line 99
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-eqz v0, :cond_5

    .line 108
    .line 109
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    check-cast v0, Ljava/lang/String;

    .line 114
    .line 115
    const-string v2, "first-child"

    .line 116
    .line 117
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    if-eqz v0, :cond_6

    .line 122
    .line 123
    invoke-static {p1, p2, p3}, Lkur;->h(Ljava/util/List;ILejl;)I

    .line 124
    .line 125
    .line 126
    move-result v0

    .line 127
    if-nez v0, :cond_6

    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_5
    const/4 v1, 0x1

    .line 131
    :cond_6
    :goto_2
    return v1
.end method

.method public static e(Leld;)Ljava/util/List;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    :goto_0
    invoke-virtual {p0}, Leld;->m()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    const/16 v1, 0x2c

    .line 13
    .line 14
    invoke-virtual {p0, v1}, Leld;->i(C)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    :try_start_0
    const-class v2, Leht;

    .line 19
    .line 20
    invoke-static {v2, v1}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Leht;

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Leld;->o()Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-eqz v1, :cond_0

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :catch_0
    new-instance p0, Lorg/xml/sax/SAXException;

    .line 37
    .line 38
    const-string v0, "Invalid @media type list"

    .line 39
    .line 40
    invoke-direct {p0, v0}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw p0

    .line 44
    :cond_0
    return-object v0
.end method

.method private static h(Ljava/util/List;ILejl;)I
    .locals 2

    .line 1
    const/4 v0, -0x1

    .line 2
    if-ltz p1, :cond_1

    .line 3
    .line 4
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    iget-object p1, p2, Lejl;->u:Lejj;

    .line 9
    .line 10
    if-ne p0, p1, :cond_1

    .line 11
    .line 12
    invoke-interface {p1}, Lejj;->n()Ljava/util/List;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    const/4 p1, 0x0

    .line 21
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lejn;

    .line 32
    .line 33
    if-ne v1, p2, :cond_0

    .line 34
    .line 35
    move v0, p1

    .line 36
    goto :goto_1

    .line 37
    :cond_0
    add-int/lit8 p1, p1, 0x1

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    :goto_1
    return v0
.end method

.method private static i(Lehw;ILjava/util/List;I)Z
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lehw;->b(I)Lehx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {p2, p3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lejl;

    .line 10
    .line 11
    invoke-static {v0, p2, p3, v1}, Lkur;->c(Lehx;Ljava/util/List;ILejl;)Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    const/4 v3, 0x0

    .line 16
    if-eqz v2, :cond_3

    .line 17
    .line 18
    iget v0, v0, Lehx;->d:I

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    if-ne v0, v2, :cond_1

    .line 22
    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    :goto_0
    if-lez p3, :cond_3

    .line 26
    .line 27
    add-int/lit8 v0, p1, -0x1

    .line 28
    .line 29
    add-int/lit8 p3, p3, -0x1

    .line 30
    .line 31
    invoke-static {p0, v0, p2, p3}, Lkur;->i(Lehw;ILjava/util/List;I)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-nez v0, :cond_0

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    move v3, v2

    .line 39
    goto :goto_1

    .line 40
    :cond_1
    const/4 v2, 0x2

    .line 41
    if-ne v0, v2, :cond_2

    .line 42
    .line 43
    add-int/lit8 p1, p1, -0x1

    .line 44
    .line 45
    add-int/lit8 p3, p3, -0x1

    .line 46
    .line 47
    invoke-static {p0, p1, p2, p3}, Lkur;->i(Lehw;ILjava/util/List;I)Z

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    goto :goto_1

    .line 52
    :cond_2
    invoke-static {p2, p3, v1}, Lkur;->h(Ljava/util/List;ILejl;)I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-lez v0, :cond_3

    .line 57
    .line 58
    add-int/lit8 p1, p1, -0x1

    .line 59
    .line 60
    iget-object v1, v1, Lejl;->u:Lejj;

    .line 61
    .line 62
    invoke-interface {v1}, Lejj;->n()Ljava/util/List;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    add-int/lit8 v0, v0, -0x1

    .line 67
    .line 68
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    check-cast v0, Lejl;

    .line 73
    .line 74
    invoke-static {p0, p1, p2, p3, v0}, Lkur;->b(Lehw;ILjava/util/List;ILejl;)Z

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    :cond_3
    :goto_1
    return v3
.end method


# virtual methods
.method public final d(Leld;)Lehv;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    new-instance v2, Lehv;

    .line 6
    .line 7
    invoke-direct {v2}, Lehv;-><init>()V

    .line 8
    .line 9
    .line 10
    :goto_0
    invoke-virtual {v1}, Leld;->m()Z

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    if-nez v3, :cond_34

    .line 15
    .line 16
    const-string v3, "<!--"

    .line 17
    .line 18
    invoke-virtual {v1, v3}, Leld;->l(Ljava/lang/String;)Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-nez v3, :cond_33

    .line 23
    .line 24
    const-string v3, "-->"

    .line 25
    .line 26
    invoke-virtual {v1, v3}, Leld;->l(Ljava/lang/String;)Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-nez v3, :cond_33

    .line 31
    .line 32
    const/16 v3, 0x40

    .line 33
    .line 34
    invoke-virtual {v1, v3}, Leld;->k(C)Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    const/16 v4, 0x7b

    .line 39
    .line 40
    const/16 v5, 0x7d

    .line 41
    .line 42
    const/16 v6, 0x3b

    .line 43
    .line 44
    const/4 v7, 0x1

    .line 45
    const/4 v8, 0x0

    .line 46
    if-eqz v3, :cond_8

    .line 47
    .line 48
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    invoke-virtual {v1}, Leld;->j()V

    .line 53
    .line 54
    .line 55
    if-eqz v3, :cond_7

    .line 56
    .line 57
    iget-boolean v9, v0, Lkur;->a:Z

    .line 58
    .line 59
    if-nez v9, :cond_2

    .line 60
    .line 61
    const-string v9, "media"

    .line 62
    .line 63
    invoke-virtual {v3, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v9

    .line 67
    if-eqz v9, :cond_2

    .line 68
    .line 69
    invoke-static {v1}, Lkur;->e(Leld;)Ljava/util/List;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    invoke-virtual {v1, v4}, Leld;->k(C)Z

    .line 74
    .line 75
    .line 76
    move-result v4

    .line 77
    if-eqz v4, :cond_1

    .line 78
    .line 79
    invoke-virtual {v1}, Leld;->j()V

    .line 80
    .line 81
    .line 82
    iget-object v4, v0, Lkur;->b:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast v4, Leht;

    .line 85
    .line 86
    invoke-static {v3, v4}, Lkur;->a(Ljava/util/List;Leht;)Z

    .line 87
    .line 88
    .line 89
    move-result v3

    .line 90
    if-eqz v3, :cond_0

    .line 91
    .line 92
    iput-boolean v7, v0, Lkur;->a:Z

    .line 93
    .line 94
    invoke-virtual/range {p0 .. p1}, Lkur;->d(Leld;)Lehv;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    invoke-virtual {v2, v3}, Lehv;->a(Lehv;)V

    .line 99
    .line 100
    .line 101
    iput-boolean v8, v0, Lkur;->a:Z

    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_0
    invoke-virtual/range {p0 .. p1}, Lkur;->d(Leld;)Lehv;

    .line 105
    .line 106
    .line 107
    :goto_1
    invoke-virtual {v1, v5}, Leld;->k(C)Z

    .line 108
    .line 109
    .line 110
    move-result v3

    .line 111
    if-nez v3, :cond_6

    .line 112
    .line 113
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 114
    .line 115
    const-string v1, "Invalid @media rule: expected \'}\' at end of rule set"

    .line 116
    .line 117
    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    throw v0

    .line 121
    :cond_1
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 122
    .line 123
    const-string v1, "Invalid @media rule: missing rule set"

    .line 124
    .line 125
    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw v0

    .line 129
    :cond_2
    new-array v7, v7, [Ljava/lang/Object;

    .line 130
    .line 131
    aput-object v3, v7, v8

    .line 132
    .line 133
    const-string v3, "Ignoring @%s rule"

    .line 134
    .line 135
    invoke-static {v3, v7}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    const-string v7, "AndroidSVG CSSParser"

    .line 140
    .line 141
    invoke-static {v7, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 142
    .line 143
    .line 144
    :goto_2
    invoke-virtual {v1}, Leld;->m()Z

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    if-nez v3, :cond_6

    .line 149
    .line 150
    invoke-virtual {v1}, Leld;->g()Ljava/lang/Integer;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 155
    .line 156
    .line 157
    move-result v3

    .line 158
    if-ne v3, v6, :cond_3

    .line 159
    .line 160
    if-eqz v8, :cond_6

    .line 161
    .line 162
    move v3, v6

    .line 163
    :cond_3
    if-ne v3, v4, :cond_4

    .line 164
    .line 165
    add-int/lit8 v8, v8, 0x1

    .line 166
    .line 167
    goto :goto_3

    .line 168
    :cond_4
    if-ne v3, v5, :cond_5

    .line 169
    .line 170
    if-lez v8, :cond_5

    .line 171
    .line 172
    add-int/lit8 v8, v8, -0x1

    .line 173
    .line 174
    if-eqz v8, :cond_6

    .line 175
    .line 176
    :cond_5
    :goto_3
    goto :goto_2

    .line 177
    :cond_6
    invoke-virtual {v1}, Leld;->j()V

    .line 178
    .line 179
    .line 180
    goto/16 :goto_16

    .line 181
    .line 182
    :cond_7
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 183
    .line 184
    const-string v1, "Invalid \'@\' rule in <style> element"

    .line 185
    .line 186
    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    throw v0

    .line 190
    :cond_8
    invoke-virtual {v1}, Leld;->m()Z

    .line 191
    .line 192
    .line 193
    move-result v3

    .line 194
    const/16 v9, 0x3a

    .line 195
    .line 196
    const/4 v10, 0x0

    .line 197
    if-eqz v3, :cond_9

    .line 198
    .line 199
    move/from16 v16, v7

    .line 200
    .line 201
    move-object v3, v10

    .line 202
    goto/16 :goto_e

    .line 203
    .line 204
    :cond_9
    new-instance v3, Ljava/util/ArrayList;

    .line 205
    .line 206
    invoke-direct {v3, v7}, Ljava/util/ArrayList;-><init>(I)V

    .line 207
    .line 208
    .line 209
    new-instance v11, Lehw;

    .line 210
    .line 211
    invoke-direct {v11}, Lehw;-><init>()V

    .line 212
    .line 213
    .line 214
    :goto_4
    invoke-virtual {v1}, Leld;->m()Z

    .line 215
    .line 216
    .line 217
    move-result v12

    .line 218
    if-nez v12, :cond_25

    .line 219
    .line 220
    invoke-virtual {v1}, Leld;->m()Z

    .line 221
    .line 222
    .line 223
    move-result v12

    .line 224
    if-nez v12, :cond_25

    .line 225
    .line 226
    iget v12, v1, Leld;->b:I

    .line 227
    .line 228
    invoke-virtual {v11}, Lehw;->d()Z

    .line 229
    .line 230
    .line 231
    move-result v13

    .line 232
    const/4 v15, 0x2

    .line 233
    if-nez v13, :cond_b

    .line 234
    .line 235
    const/16 v13, 0x3e

    .line 236
    .line 237
    invoke-virtual {v1, v13}, Leld;->k(C)Z

    .line 238
    .line 239
    .line 240
    move-result v13

    .line 241
    if-eqz v13, :cond_a

    .line 242
    .line 243
    invoke-virtual {v1}, Leld;->j()V

    .line 244
    .line 245
    .line 246
    move/from16 v16, v7

    .line 247
    .line 248
    move v13, v15

    .line 249
    goto :goto_5

    .line 250
    :cond_a
    const/16 v13, 0x2b

    .line 251
    .line 252
    invoke-virtual {v1, v13}, Leld;->k(C)Z

    .line 253
    .line 254
    .line 255
    move-result v13

    .line 256
    if-eqz v13, :cond_b

    .line 257
    .line 258
    invoke-virtual {v1}, Leld;->j()V

    .line 259
    .line 260
    .line 261
    move/from16 v16, v7

    .line 262
    .line 263
    const/4 v13, 0x3

    .line 264
    goto :goto_5

    .line 265
    :cond_b
    move/from16 v16, v7

    .line 266
    .line 267
    move v13, v8

    .line 268
    :goto_5
    const/16 v7, 0x2a

    .line 269
    .line 270
    invoke-virtual {v1, v7}, Leld;->k(C)Z

    .line 271
    .line 272
    .line 273
    move-result v7

    .line 274
    if-eqz v7, :cond_c

    .line 275
    .line 276
    new-instance v7, Lehx;

    .line 277
    .line 278
    invoke-direct {v7, v13, v10}, Lehx;-><init>(ILjava/lang/String;)V

    .line 279
    .line 280
    .line 281
    goto :goto_6

    .line 282
    :cond_c
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object v7

    .line 286
    if-eqz v7, :cond_d

    .line 287
    .line 288
    new-instance v8, Lehx;

    .line 289
    .line 290
    invoke-direct {v8, v13, v7}, Lehx;-><init>(ILjava/lang/String;)V

    .line 291
    .line 292
    .line 293
    iget v7, v11, Lehw;->b:I

    .line 294
    .line 295
    add-int/lit8 v7, v7, 0x1

    .line 296
    .line 297
    iput v7, v11, Lehw;->b:I

    .line 298
    .line 299
    move-object v7, v8

    .line 300
    goto :goto_6

    .line 301
    :cond_d
    move-object v7, v10

    .line 302
    :goto_6
    invoke-virtual {v1}, Leld;->m()Z

    .line 303
    .line 304
    .line 305
    move-result v8

    .line 306
    if-nez v8, :cond_21

    .line 307
    .line 308
    const/16 v8, 0x2e

    .line 309
    .line 310
    invoke-virtual {v1, v8}, Leld;->k(C)Z

    .line 311
    .line 312
    .line 313
    move-result v8

    .line 314
    if-eqz v8, :cond_10

    .line 315
    .line 316
    if-nez v7, :cond_e

    .line 317
    .line 318
    new-instance v7, Lehx;

    .line 319
    .line 320
    invoke-direct {v7, v13, v10}, Lehx;-><init>(ILjava/lang/String;)V

    .line 321
    .line 322
    .line 323
    :cond_e
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 324
    .line 325
    .line 326
    move-result-object v8

    .line 327
    if-eqz v8, :cond_f

    .line 328
    .line 329
    const-string v14, "class"

    .line 330
    .line 331
    invoke-virtual {v7, v14, v15, v8}, Lehx;->a(Ljava/lang/String;ILjava/lang/String;)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {v11}, Lehw;->c()V

    .line 335
    .line 336
    .line 337
    goto/16 :goto_b

    .line 338
    .line 339
    :cond_f
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 340
    .line 341
    const-string v1, "Invalid \".class\" selector in <style> element"

    .line 342
    .line 343
    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    throw v0

    .line 347
    :cond_10
    const/16 v8, 0x23

    .line 348
    .line 349
    invoke-virtual {v1, v8}, Leld;->k(C)Z

    .line 350
    .line 351
    .line 352
    move-result v8

    .line 353
    if-eqz v8, :cond_13

    .line 354
    .line 355
    if-nez v7, :cond_11

    .line 356
    .line 357
    new-instance v7, Lehx;

    .line 358
    .line 359
    invoke-direct {v7, v13, v10}, Lehx;-><init>(ILjava/lang/String;)V

    .line 360
    .line 361
    .line 362
    :cond_11
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 363
    .line 364
    .line 365
    move-result-object v8

    .line 366
    if-eqz v8, :cond_12

    .line 367
    .line 368
    const-string v14, "id"

    .line 369
    .line 370
    invoke-virtual {v7, v14, v15, v8}, Lehx;->a(Ljava/lang/String;ILjava/lang/String;)V

    .line 371
    .line 372
    .line 373
    iget v8, v11, Lehw;->b:I

    .line 374
    .line 375
    add-int/lit16 v8, v8, 0x2710

    .line 376
    .line 377
    iput v8, v11, Lehw;->b:I

    .line 378
    .line 379
    goto :goto_7

    .line 380
    :cond_12
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 381
    .line 382
    const-string v1, "Invalid \"#id\" selector in <style> element"

    .line 383
    .line 384
    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    throw v0

    .line 388
    :cond_13
    :goto_7
    if-eqz v7, :cond_21

    .line 389
    .line 390
    const/16 v8, 0x5b

    .line 391
    .line 392
    invoke-virtual {v1, v8}, Leld;->k(C)Z

    .line 393
    .line 394
    .line 395
    move-result v8

    .line 396
    if-eqz v8, :cond_1e

    .line 397
    .line 398
    invoke-virtual {v1}, Leld;->j()V

    .line 399
    .line 400
    .line 401
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object v8

    .line 405
    const-string v14, "Invalid attribute selector in <style> element"

    .line 406
    .line 407
    if-eqz v8, :cond_1d

    .line 408
    .line 409
    invoke-virtual {v1}, Leld;->j()V

    .line 410
    .line 411
    .line 412
    const/16 v10, 0x3d

    .line 413
    .line 414
    invoke-virtual {v1, v10}, Leld;->k(C)Z

    .line 415
    .line 416
    .line 417
    move-result v10

    .line 418
    if-eqz v10, :cond_14

    .line 419
    .line 420
    move v10, v15

    .line 421
    goto :goto_8

    .line 422
    :cond_14
    const-string v10, "~="

    .line 423
    .line 424
    invoke-virtual {v1, v10}, Leld;->l(Ljava/lang/String;)Z

    .line 425
    .line 426
    .line 427
    move-result v10

    .line 428
    if-eqz v10, :cond_15

    .line 429
    .line 430
    const/4 v10, 0x3

    .line 431
    goto :goto_8

    .line 432
    :cond_15
    const-string v10, "|="

    .line 433
    .line 434
    invoke-virtual {v1, v10}, Leld;->l(Ljava/lang/String;)Z

    .line 435
    .line 436
    .line 437
    move-result v10

    .line 438
    if-eqz v10, :cond_16

    .line 439
    .line 440
    const/4 v10, 0x4

    .line 441
    goto :goto_8

    .line 442
    :cond_16
    const/4 v10, 0x0

    .line 443
    :goto_8
    if-eqz v10, :cond_1a

    .line 444
    .line 445
    invoke-virtual {v1}, Leld;->j()V

    .line 446
    .line 447
    .line 448
    invoke-virtual {v1}, Leld;->m()Z

    .line 449
    .line 450
    .line 451
    move-result v17

    .line 452
    if-eqz v17, :cond_17

    .line 453
    .line 454
    const/16 v17, 0x0

    .line 455
    .line 456
    goto :goto_9

    .line 457
    :cond_17
    invoke-virtual {v1}, Leld;->h()Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object v17

    .line 461
    if-nez v17, :cond_18

    .line 462
    .line 463
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 464
    .line 465
    .line 466
    move-result-object v17

    .line 467
    :cond_18
    :goto_9
    if-eqz v17, :cond_19

    .line 468
    .line 469
    invoke-virtual {v1}, Leld;->j()V

    .line 470
    .line 471
    .line 472
    move-object/from16 v15, v17

    .line 473
    .line 474
    goto :goto_a

    .line 475
    :cond_19
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 476
    .line 477
    invoke-direct {v0, v14}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 478
    .line 479
    .line 480
    throw v0

    .line 481
    :cond_1a
    const/4 v10, 0x0

    .line 482
    const/4 v15, 0x0

    .line 483
    :goto_a
    const/16 v5, 0x5d

    .line 484
    .line 485
    invoke-virtual {v1, v5}, Leld;->k(C)Z

    .line 486
    .line 487
    .line 488
    move-result v5

    .line 489
    if-eqz v5, :cond_1c

    .line 490
    .line 491
    if-nez v10, :cond_1b

    .line 492
    .line 493
    move/from16 v10, v16

    .line 494
    .line 495
    :cond_1b
    invoke-virtual {v7, v8, v10, v15}, Lehx;->a(Ljava/lang/String;ILjava/lang/String;)V

    .line 496
    .line 497
    .line 498
    invoke-virtual {v11}, Lehw;->c()V

    .line 499
    .line 500
    .line 501
    :goto_b
    const/4 v10, 0x0

    .line 502
    const/4 v15, 0x2

    .line 503
    goto/16 :goto_6

    .line 504
    .line 505
    :cond_1c
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 506
    .line 507
    invoke-direct {v0, v14}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 508
    .line 509
    .line 510
    throw v0

    .line 511
    :cond_1d
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 512
    .line 513
    invoke-direct {v0, v14}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 514
    .line 515
    .line 516
    throw v0

    .line 517
    :cond_1e
    invoke-virtual {v1, v9}, Leld;->k(C)Z

    .line 518
    .line 519
    .line 520
    move-result v5

    .line 521
    if-eqz v5, :cond_21

    .line 522
    .line 523
    iget v5, v1, Leld;->b:I

    .line 524
    .line 525
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 526
    .line 527
    .line 528
    move-result-object v8

    .line 529
    if-eqz v8, :cond_21

    .line 530
    .line 531
    const/16 v8, 0x28

    .line 532
    .line 533
    invoke-virtual {v1, v8}, Leld;->k(C)Z

    .line 534
    .line 535
    .line 536
    move-result v8

    .line 537
    if-eqz v8, :cond_1f

    .line 538
    .line 539
    invoke-virtual {v1}, Leld;->j()V

    .line 540
    .line 541
    .line 542
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 543
    .line 544
    .line 545
    move-result-object v8

    .line 546
    if-eqz v8, :cond_1f

    .line 547
    .line 548
    invoke-virtual {v1}, Leld;->j()V

    .line 549
    .line 550
    .line 551
    const/16 v8, 0x29

    .line 552
    .line 553
    invoke-virtual {v1, v8}, Leld;->k(C)Z

    .line 554
    .line 555
    .line 556
    move-result v8

    .line 557
    if-nez v8, :cond_1f

    .line 558
    .line 559
    add-int/lit8 v5, v5, -0x1

    .line 560
    .line 561
    iput v5, v1, Leld;->b:I

    .line 562
    .line 563
    goto :goto_c

    .line 564
    :cond_1f
    iget-object v8, v1, Leld;->a:Ljava/lang/String;

    .line 565
    .line 566
    iget v10, v1, Leld;->b:I

    .line 567
    .line 568
    invoke-virtual {v8, v5, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 569
    .line 570
    .line 571
    move-result-object v5

    .line 572
    iget-object v8, v7, Lehx;->c:Ljava/util/List;

    .line 573
    .line 574
    if-nez v8, :cond_20

    .line 575
    .line 576
    new-instance v8, Ljava/util/ArrayList;

    .line 577
    .line 578
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 579
    .line 580
    .line 581
    iput-object v8, v7, Lehx;->c:Ljava/util/List;

    .line 582
    .line 583
    :cond_20
    iget-object v8, v7, Lehx;->c:Ljava/util/List;

    .line 584
    .line 585
    invoke-interface {v8, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 586
    .line 587
    .line 588
    invoke-virtual {v11}, Lehw;->c()V

    .line 589
    .line 590
    .line 591
    :cond_21
    :goto_c
    if-eqz v7, :cond_24

    .line 592
    .line 593
    iget-object v5, v11, Lehw;->a:Ljava/util/List;

    .line 594
    .line 595
    if-nez v5, :cond_22

    .line 596
    .line 597
    new-instance v5, Ljava/util/ArrayList;

    .line 598
    .line 599
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 600
    .line 601
    .line 602
    iput-object v5, v11, Lehw;->a:Ljava/util/List;

    .line 603
    .line 604
    :cond_22
    iget-object v5, v11, Lehw;->a:Ljava/util/List;

    .line 605
    .line 606
    invoke-interface {v5, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 607
    .line 608
    .line 609
    invoke-virtual {v1}, Leld;->o()Z

    .line 610
    .line 611
    .line 612
    move-result v5

    .line 613
    if-eqz v5, :cond_23

    .line 614
    .line 615
    invoke-virtual {v3, v11}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 616
    .line 617
    .line 618
    new-instance v5, Lehw;

    .line 619
    .line 620
    invoke-direct {v5}, Lehw;-><init>()V

    .line 621
    .line 622
    .line 623
    move-object v11, v5

    .line 624
    :cond_23
    move/from16 v7, v16

    .line 625
    .line 626
    const/4 v8, 0x0

    .line 627
    const/4 v10, 0x0

    .line 628
    goto/16 :goto_4

    .line 629
    .line 630
    :cond_24
    iput v12, v1, Leld;->b:I

    .line 631
    .line 632
    goto :goto_d

    .line 633
    :cond_25
    move/from16 v16, v7

    .line 634
    .line 635
    :goto_d
    invoke-virtual {v11}, Lehw;->d()Z

    .line 636
    .line 637
    .line 638
    move-result v5

    .line 639
    if-nez v5, :cond_26

    .line 640
    .line 641
    invoke-virtual {v3, v11}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 642
    .line 643
    .line 644
    :cond_26
    :goto_e
    if-eqz v3, :cond_34

    .line 645
    .line 646
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 647
    .line 648
    .line 649
    move-result v5

    .line 650
    if-nez v5, :cond_34

    .line 651
    .line 652
    invoke-virtual {v1, v4}, Leld;->k(C)Z

    .line 653
    .line 654
    .line 655
    move-result v4

    .line 656
    if-eqz v4, :cond_32

    .line 657
    .line 658
    invoke-virtual {v1}, Leld;->j()V

    .line 659
    .line 660
    .line 661
    new-instance v4, Leje;

    .line 662
    .line 663
    invoke-direct {v4}, Leje;-><init>()V

    .line 664
    .line 665
    .line 666
    :goto_f
    invoke-virtual {v1}, Leld;->q()Ljava/lang/String;

    .line 667
    .line 668
    .line 669
    move-result-object v5

    .line 670
    invoke-virtual {v1}, Leld;->j()V

    .line 671
    .line 672
    .line 673
    invoke-virtual {v1, v9}, Leld;->k(C)Z

    .line 674
    .line 675
    .line 676
    move-result v7

    .line 677
    if-eqz v7, :cond_31

    .line 678
    .line 679
    invoke-virtual {v1}, Leld;->j()V

    .line 680
    .line 681
    .line 682
    invoke-virtual {v1}, Leld;->m()Z

    .line 683
    .line 684
    .line 685
    move-result v7

    .line 686
    const/16 v8, 0x21

    .line 687
    .line 688
    if-nez v7, :cond_2a

    .line 689
    .line 690
    iget v7, v1, Leld;->b:I

    .line 691
    .line 692
    iget-object v10, v1, Leld;->a:Ljava/lang/String;

    .line 693
    .line 694
    invoke-virtual {v10, v7}, Ljava/lang/String;->charAt(I)C

    .line 695
    .line 696
    .line 697
    move-result v10

    .line 698
    move v11, v7

    .line 699
    :goto_10
    const/4 v12, -0x1

    .line 700
    if-eq v10, v12, :cond_28

    .line 701
    .line 702
    if-eq v10, v6, :cond_28

    .line 703
    .line 704
    const/16 v12, 0x7d

    .line 705
    .line 706
    if-eq v10, v12, :cond_28

    .line 707
    .line 708
    if-eq v10, v8, :cond_28

    .line 709
    .line 710
    const/16 v12, 0xa

    .line 711
    .line 712
    if-eq v10, v12, :cond_28

    .line 713
    .line 714
    const/16 v12, 0xd

    .line 715
    .line 716
    if-eq v10, v12, :cond_28

    .line 717
    .line 718
    invoke-static {v10}, Leld;->r(I)Z

    .line 719
    .line 720
    .line 721
    move-result v10

    .line 722
    if-nez v10, :cond_27

    .line 723
    .line 724
    iget v10, v1, Leld;->b:I

    .line 725
    .line 726
    add-int/lit8 v11, v10, 0x1

    .line 727
    .line 728
    :cond_27
    invoke-virtual {v1}, Leld;->d()I

    .line 729
    .line 730
    .line 731
    move-result v10

    .line 732
    goto :goto_10

    .line 733
    :cond_28
    iget v10, v1, Leld;->b:I

    .line 734
    .line 735
    if-le v10, v7, :cond_29

    .line 736
    .line 737
    iget-object v10, v1, Leld;->a:Ljava/lang/String;

    .line 738
    .line 739
    invoke-virtual {v10, v7, v11}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 740
    .line 741
    .line 742
    move-result-object v7

    .line 743
    goto :goto_11

    .line 744
    :cond_29
    iput v7, v1, Leld;->b:I

    .line 745
    .line 746
    :cond_2a
    const/4 v7, 0x0

    .line 747
    :goto_11
    if-eqz v7, :cond_31

    .line 748
    .line 749
    invoke-virtual {v1}, Leld;->j()V

    .line 750
    .line 751
    .line 752
    invoke-virtual {v1, v8}, Leld;->k(C)Z

    .line 753
    .line 754
    .line 755
    move-result v8

    .line 756
    if-eqz v8, :cond_2c

    .line 757
    .line 758
    invoke-virtual {v1}, Leld;->j()V

    .line 759
    .line 760
    .line 761
    const-string v8, "important"

    .line 762
    .line 763
    invoke-virtual {v1, v8}, Leld;->l(Ljava/lang/String;)Z

    .line 764
    .line 765
    .line 766
    move-result v8

    .line 767
    if-eqz v8, :cond_2b

    .line 768
    .line 769
    invoke-virtual {v1}, Leld;->j()V

    .line 770
    .line 771
    .line 772
    goto :goto_12

    .line 773
    :cond_2b
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 774
    .line 775
    const-string v1, "Malformed rule set in <style> element: found unexpected \'!\'"

    .line 776
    .line 777
    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 778
    .line 779
    .line 780
    throw v0

    .line 781
    :cond_2c
    :goto_12
    invoke-virtual {v1, v6}, Leld;->k(C)Z

    .line 782
    .line 783
    .line 784
    invoke-static {v4, v5, v7}, Lele;->c(Leje;Ljava/lang/String;Ljava/lang/String;)V

    .line 785
    .line 786
    .line 787
    invoke-virtual {v1}, Leld;->j()V

    .line 788
    .line 789
    .line 790
    const/16 v12, 0x7d

    .line 791
    .line 792
    invoke-virtual {v1, v12}, Leld;->k(C)Z

    .line 793
    .line 794
    .line 795
    move-result v5

    .line 796
    if-eqz v5, :cond_30

    .line 797
    .line 798
    invoke-virtual {v1}, Leld;->j()V

    .line 799
    .line 800
    .line 801
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 802
    .line 803
    .line 804
    move-result-object v3

    .line 805
    :goto_13
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 806
    .line 807
    .line 808
    move-result v5

    .line 809
    if-eqz v5, :cond_33

    .line 810
    .line 811
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 812
    .line 813
    .line 814
    move-result-object v5

    .line 815
    check-cast v5, Lehw;

    .line 816
    .line 817
    new-instance v6, Lehu;

    .line 818
    .line 819
    invoke-direct {v6, v5, v4}, Lehu;-><init>(Lehw;Leje;)V

    .line 820
    .line 821
    .line 822
    iget-object v5, v2, Lehv;->a:Ljava/util/List;

    .line 823
    .line 824
    if-nez v5, :cond_2d

    .line 825
    .line 826
    new-instance v5, Ljava/util/ArrayList;

    .line 827
    .line 828
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 829
    .line 830
    .line 831
    iput-object v5, v2, Lehv;->a:Ljava/util/List;

    .line 832
    .line 833
    :cond_2d
    const/4 v5, 0x0

    .line 834
    :goto_14
    iget-object v7, v2, Lehv;->a:Ljava/util/List;

    .line 835
    .line 836
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 837
    .line 838
    .line 839
    move-result v7

    .line 840
    iget-object v8, v2, Lehv;->a:Ljava/util/List;

    .line 841
    .line 842
    if-ge v5, v7, :cond_2f

    .line 843
    .line 844
    invoke-interface {v8, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 845
    .line 846
    .line 847
    move-result-object v7

    .line 848
    check-cast v7, Lehu;

    .line 849
    .line 850
    iget-object v7, v7, Lehu;->a:Lehw;

    .line 851
    .line 852
    iget v7, v7, Lehw;->b:I

    .line 853
    .line 854
    iget-object v8, v6, Lehu;->a:Lehw;

    .line 855
    .line 856
    iget v8, v8, Lehw;->b:I

    .line 857
    .line 858
    if-le v7, v8, :cond_2e

    .line 859
    .line 860
    iget-object v7, v2, Lehv;->a:Ljava/util/List;

    .line 861
    .line 862
    invoke-interface {v7, v5, v6}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 863
    .line 864
    .line 865
    goto :goto_15

    .line 866
    :cond_2e
    add-int/lit8 v5, v5, 0x1

    .line 867
    .line 868
    goto :goto_14

    .line 869
    :cond_2f
    invoke-interface {v8, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 870
    .line 871
    .line 872
    :goto_15
    goto :goto_13

    .line 873
    :cond_30
    invoke-virtual {v1}, Leld;->m()Z

    .line 874
    .line 875
    .line 876
    move-result v5

    .line 877
    if-nez v5, :cond_31

    .line 878
    .line 879
    goto/16 :goto_f

    .line 880
    .line 881
    :cond_31
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 882
    .line 883
    const-string v1, "Malformed rule set in <style> element"

    .line 884
    .line 885
    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 886
    .line 887
    .line 888
    throw v0

    .line 889
    :cond_32
    new-instance v0, Lorg/xml/sax/SAXException;

    .line 890
    .line 891
    const-string v1, "Malformed rule block in <style> element: missing \'{\'"

    .line 892
    .line 893
    invoke-direct {v0, v1}, Lorg/xml/sax/SAXException;-><init>(Ljava/lang/String;)V

    .line 894
    .line 895
    .line 896
    throw v0

    .line 897
    :cond_33
    :goto_16
    goto/16 :goto_0

    .line 898
    .line 899
    :cond_34
    return-object v2
.end method

.method public final f()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkur;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Landroid/widget/CheckedTextView;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/widget/CheckedTextView;->getCheckMarkDrawable()Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final g(Landroid/util/AttributeSet;)V
    .locals 11

    .line 1
    iget-object v0, p0, Lkur;->b:Ljava/lang/Object;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Landroid/widget/CheckedTextView;

    .line 5
    .line 6
    invoke-virtual {v1}, Landroid/widget/CheckedTextView;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    sget-object v5, Ldo;->l:[I

    .line 11
    .line 12
    const v3, 0x7f04044e

    .line 13
    .line 14
    .line 15
    const/4 v10, 0x0

    .line 16
    invoke-static {v2, p1, v5, v3, v10}, Lyay;->B(Landroid/content/Context;Landroid/util/AttributeSet;[III)Lyay;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    iget-object v3, v2, Lyay;->a:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-virtual {v1}, Landroid/widget/CheckedTextView;->getContext()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    move-object v7, v3

    .line 27
    check-cast v7, Landroid/content/res/TypedArray;

    .line 28
    .line 29
    move-object v3, v0

    .line 30
    check-cast v3, Landroid/view/View;

    .line 31
    .line 32
    const v8, 0x7f04044e

    .line 33
    .line 34
    .line 35
    const/4 v9, 0x0

    .line 36
    move-object v6, p1

    .line 37
    invoke-static/range {v3 .. v9}, Lboz;->p(Landroid/view/View;Landroid/content/Context;[ILandroid/util/AttributeSet;Landroid/content/res/TypedArray;II)V

    .line 38
    .line 39
    .line 40
    const/4 p1, 0x1

    .line 41
    :try_start_0
    invoke-virtual {v2, p1}, Lyay;->o(I)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-eqz v1, :cond_0

    .line 46
    .line 47
    invoke-virtual {v2, p1, v10}, Lyay;->g(II)I

    .line 48
    .line 49
    .line 50
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    if-eqz p1, :cond_0

    .line 52
    .line 53
    :try_start_1
    move-object v1, v0

    .line 54
    check-cast v1, Landroid/widget/CheckedTextView;

    .line 55
    .line 56
    invoke-virtual {v1}, Landroid/widget/CheckedTextView;->getContext()Landroid/content/Context;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    invoke-static {v1, p1}, La;->bv(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast v0, Landroid/widget/CheckedTextView;

    .line 65
    .line 66
    invoke-virtual {v0, p1}, Landroid/widget/CheckedTextView;->setCheckMarkDrawable(Landroid/graphics/drawable/Drawable;)V
    :try_end_1
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :catch_0
    :cond_0
    :try_start_2
    invoke-virtual {v2, v10}, Lyay;->o(I)Z

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    if-eqz p1, :cond_1

    .line 75
    .line 76
    invoke-virtual {v2, v10, v10}, Lyay;->g(II)I

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    if-eqz p1, :cond_1

    .line 81
    .line 82
    iget-object v0, p0, Lkur;->b:Ljava/lang/Object;

    .line 83
    .line 84
    move-object v1, v0

    .line 85
    check-cast v1, Landroid/widget/CheckedTextView;

    .line 86
    .line 87
    invoke-virtual {v1}, Landroid/widget/CheckedTextView;->getContext()Landroid/content/Context;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    invoke-static {v1, p1}, La;->bv(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    check-cast v0, Landroid/widget/CheckedTextView;

    .line 96
    .line 97
    invoke-virtual {v0, p1}, Landroid/widget/CheckedTextView;->setCheckMarkDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 98
    .line 99
    .line 100
    :cond_1
    :goto_0
    const/4 p1, 0x2

    .line 101
    invoke-virtual {v2, p1}, Lyay;->o(I)Z

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    if-eqz v0, :cond_2

    .line 106
    .line 107
    iget-object v0, p0, Lkur;->b:Ljava/lang/Object;

    .line 108
    .line 109
    invoke-virtual {v2, p1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    check-cast v0, Landroid/widget/CheckedTextView;

    .line 114
    .line 115
    invoke-virtual {v0, p1}, Landroid/widget/CheckedTextView;->setCheckMarkTintList(Landroid/content/res/ColorStateList;)V

    .line 116
    .line 117
    .line 118
    :cond_2
    const/4 p1, 0x3

    .line 119
    invoke-virtual {v2, p1}, Lyay;->o(I)Z

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    if-eqz v0, :cond_3

    .line 124
    .line 125
    iget-object p0, p0, Lkur;->b:Ljava/lang/Object;

    .line 126
    .line 127
    const/4 v0, -0x1

    .line 128
    invoke-virtual {v2, p1, v0}, Lyay;->d(II)I

    .line 129
    .line 130
    .line 131
    move-result p1

    .line 132
    sget-object v0, Lio;->a:Landroid/graphics/Rect;

    .line 133
    .line 134
    const/4 v0, 0x0

    .line 135
    invoke-static {p1, v0}, La;->H(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuff$Mode;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    check-cast p0, Landroid/widget/CheckedTextView;

    .line 140
    .line 141
    invoke-virtual {p0, p1}, Landroid/widget/CheckedTextView;->setCheckMarkTintMode(Landroid/graphics/PorterDuff$Mode;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 142
    .line 143
    .line 144
    :cond_3
    invoke-virtual {v2}, Lyay;->m()V

    .line 145
    .line 146
    .line 147
    return-void

    .line 148
    :catchall_0
    move-exception v0

    .line 149
    move-object p0, v0

    .line 150
    invoke-virtual {v2}, Lyay;->m()V

    .line 151
    .line 152
    .line 153
    throw p0
.end method
