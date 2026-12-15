.class public final Lbg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lac;

.field public b:I

.field public final c:Ljcv;

.field private final d:Lbh;

.field private e:Z


# direct methods
.method public constructor <init>(Ljcv;Lbh;Lac;)V
    .locals 1

    .line 131
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput-boolean v0, p0, Lbg;->e:Z

    const/4 v0, -0x1

    iput v0, p0, Lbg;->b:I

    iput-object p1, p0, Lbg;->c:Ljcv;

    iput-object p2, p0, Lbg;->d:Lbh;

    iput-object p3, p0, Lbg;->a:Lac;

    return-void
.end method

.method public constructor <init>(Ljcv;Lbh;Lac;Landroid/os/Bundle;)V
    .locals 2

    .line 122
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput-boolean v0, p0, Lbg;->e:Z

    const/4 v1, -0x1

    iput v1, p0, Lbg;->b:I

    iput-object p1, p0, Lbg;->c:Ljcv;

    iput-object p2, p0, Lbg;->d:Lbh;

    iput-object p3, p0, Lbg;->a:Lac;

    const/4 p0, 0x0

    iput-object p0, p3, Lac;->j:Landroid/util/SparseArray;

    .line 123
    iput-object p0, p3, Lac;->k:Landroid/os/Bundle;

    .line 124
    iput v0, p3, Lac;->B:I

    .line 125
    iput-boolean v0, p3, Lac;->x:Z

    .line 126
    iput-boolean v0, p3, Lac;->s:Z

    .line 127
    iget-object p1, p3, Lac;->o:Lac;

    if-eqz p1, :cond_0

    iget-object p1, p1, Lac;->m:Ljava/lang/String;

    goto :goto_0

    :cond_0
    move-object p1, p0

    :goto_0
    iput-object p1, p3, Lac;->p:Ljava/lang/String;

    .line 128
    iput-object p0, p3, Lac;->o:Lac;

    .line 129
    iput-object p4, p3, Lac;->i:Landroid/os/Bundle;

    const-string p0, "arguments"

    .line 130
    invoke-virtual {p4, p0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    move-result-object p0

    iput-object p0, p3, Lac;->n:Landroid/os/Bundle;

    return-void
.end method

.method public constructor <init>(Ljcv;Lbh;Ljava/lang/ClassLoader;Laj;Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lbg;->e:Z

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    iput v0, p0, Lbg;->b:I

    .line 9
    .line 10
    iput-object p1, p0, Lbg;->c:Ljcv;

    .line 11
    .line 12
    iput-object p2, p0, Lbg;->d:Lbh;

    .line 13
    .line 14
    const-string p1, "state"

    .line 15
    .line 16
    invoke-virtual {p5, p1}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Lbf;

    .line 21
    .line 22
    iget-object p2, p1, Lbf;->a:Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {p4, p2}, Laj;->b(Ljava/lang/String;)Lac;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    iget-object p4, p1, Lbf;->b:Ljava/lang/String;

    .line 29
    .line 30
    iput-object p4, p2, Lac;->m:Ljava/lang/String;

    .line 31
    .line 32
    iget-boolean p4, p1, Lbf;->c:Z

    .line 33
    .line 34
    iput-boolean p4, p2, Lac;->w:Z

    .line 35
    .line 36
    iget-boolean p4, p1, Lbf;->d:Z

    .line 37
    .line 38
    iput-boolean p4, p2, Lac;->y:Z

    .line 39
    .line 40
    const/4 p4, 0x1

    .line 41
    iput-boolean p4, p2, Lac;->z:Z

    .line 42
    .line 43
    iget p4, p1, Lbf;->e:I

    .line 44
    .line 45
    iput p4, p2, Lac;->G:I

    .line 46
    .line 47
    iget p4, p1, Lbf;->f:I

    .line 48
    .line 49
    iput p4, p2, Lac;->H:I

    .line 50
    .line 51
    iget-object p4, p1, Lbf;->g:Ljava/lang/String;

    .line 52
    .line 53
    iput-object p4, p2, Lac;->I:Ljava/lang/String;

    .line 54
    .line 55
    iget-boolean p4, p1, Lbf;->h:Z

    .line 56
    .line 57
    iput-boolean p4, p2, Lac;->L:Z

    .line 58
    .line 59
    iget-boolean p4, p1, Lbf;->i:Z

    .line 60
    .line 61
    iput-boolean p4, p2, Lac;->t:Z

    .line 62
    .line 63
    iget-boolean p4, p1, Lbf;->j:Z

    .line 64
    .line 65
    iput-boolean p4, p2, Lac;->K:Z

    .line 66
    .line 67
    iget-boolean p4, p1, Lbf;->k:Z

    .line 68
    .line 69
    iput-boolean p4, p2, Lac;->J:Z

    .line 70
    .line 71
    invoke-static {}, Lcdb;->values()[Lcdb;

    .line 72
    .line 73
    .line 74
    move-result-object p4

    .line 75
    iget v0, p1, Lbf;->l:I

    .line 76
    .line 77
    aget-object p4, p4, v0

    .line 78
    .line 79
    iput-object p4, p2, Lac;->Z:Lcdb;

    .line 80
    .line 81
    iget-object p4, p1, Lbf;->m:Ljava/lang/String;

    .line 82
    .line 83
    iput-object p4, p2, Lac;->p:Ljava/lang/String;

    .line 84
    .line 85
    iget p4, p1, Lbf;->n:I

    .line 86
    .line 87
    iput p4, p2, Lac;->q:I

    .line 88
    .line 89
    iget-boolean p1, p1, Lbf;->o:Z

    .line 90
    .line 91
    iput-boolean p1, p2, Lac;->T:Z

    .line 92
    .line 93
    iput-object p2, p0, Lbg;->a:Lac;

    .line 94
    .line 95
    iput-object p5, p2, Lac;->i:Landroid/os/Bundle;

    .line 96
    .line 97
    const-string p0, "arguments"

    .line 98
    .line 99
    invoke-virtual {p5, p0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    if-eqz p0, :cond_0

    .line 104
    .line 105
    invoke-virtual {p0, p3}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 106
    .line 107
    .line 108
    :cond_0
    invoke-virtual {p2, p0}, Lac;->ag(Landroid/os/Bundle;)V

    .line 109
    .line 110
    .line 111
    const/4 p0, 0x2

    .line 112
    invoke-static {p0}, Laz;->Z(I)Z

    .line 113
    .line 114
    .line 115
    move-result p0

    .line 116
    if-eqz p0, :cond_1

    .line 117
    .line 118
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    :cond_1
    return-void
.end method


# virtual methods
.method final a()V
    .locals 7

    .line 1
    iget-object v0, p0, Lbg;->a:Lac;

    .line 2
    .line 3
    iget-object v1, v0, Lac;->Q:Landroid/view/ViewGroup;

    .line 4
    .line 5
    :goto_0
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_2

    .line 7
    .line 8
    invoke-static {v1}, Laz;->f(Landroid/view/View;)Lac;

    .line 9
    .line 10
    .line 11
    move-result-object v3

    .line 12
    if-eqz v3, :cond_0

    .line 13
    .line 14
    move-object v2, v3

    .line 15
    goto :goto_2

    .line 16
    :cond_0
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    instance-of v3, v1, Landroid/view/View;

    .line 21
    .line 22
    if-eqz v3, :cond_1

    .line 23
    .line 24
    check-cast v1, Landroid/view/View;

    .line 25
    .line 26
    goto :goto_1

    .line 27
    :cond_1
    move-object v1, v2

    .line 28
    :goto_1
    goto :goto_0

    .line 29
    :cond_2
    :goto_2
    iget-object v1, v0, Lac;->F:Lac;

    .line 30
    .line 31
    if-eqz v2, :cond_3

    .line 32
    .line 33
    invoke-virtual {v2, v1}, Lac;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-nez v1, :cond_3

    .line 38
    .line 39
    iget v1, v0, Lac;->H:I

    .line 40
    .line 41
    sget v3, Lbyt;->a:I

    .line 42
    .line 43
    const-string v3, "fragment"

    .line 44
    .line 45
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    new-instance v3, Lbzc;

    .line 49
    .line 50
    invoke-direct {v3, v0, v2, v1}, Lbzc;-><init>(Lac;Lac;I)V

    .line 51
    .line 52
    .line 53
    invoke-static {v3}, Lbyt;->d(Lbza;)V

    .line 54
    .line 55
    .line 56
    invoke-static {v0}, Lbyt;->b(Lac;)Lbys;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    iget-object v2, v1, Lbys;->b:Ljava/util/Set;

    .line 61
    .line 62
    sget-object v4, Lbyr;->e:Lbyr;

    .line 63
    .line 64
    invoke-interface {v2, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    if-eqz v2, :cond_3

    .line 69
    .line 70
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    invoke-static {v1, v2, v4}, Lbyt;->e(Lbys;Ljava/lang/Class;Ljava/lang/Class;)Z

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    if-eqz v2, :cond_3

    .line 83
    .line 84
    invoke-static {v1, v3}, Lbyt;->c(Lbys;Lbza;)V

    .line 85
    .line 86
    .line 87
    :cond_3
    iget-object p0, p0, Lbg;->d:Lbh;

    .line 88
    .line 89
    iget-object v1, v0, Lac;->Q:Landroid/view/ViewGroup;

    .line 90
    .line 91
    const/4 v2, -0x1

    .line 92
    if-eqz v1, :cond_7

    .line 93
    .line 94
    iget-object p0, p0, Lbh;->a:Ljava/util/ArrayList;

    .line 95
    .line 96
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I

    .line 97
    .line 98
    .line 99
    move-result v3

    .line 100
    add-int/lit8 v4, v3, -0x1

    .line 101
    .line 102
    :goto_3
    if-ltz v4, :cond_5

    .line 103
    .line 104
    invoke-virtual {p0, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v5

    .line 108
    check-cast v5, Lac;

    .line 109
    .line 110
    iget-object v6, v5, Lac;->Q:Landroid/view/ViewGroup;

    .line 111
    .line 112
    if-ne v6, v1, :cond_4

    .line 113
    .line 114
    iget-object v5, v5, Lac;->R:Landroid/view/View;

    .line 115
    .line 116
    if-eqz v5, :cond_4

    .line 117
    .line 118
    invoke-virtual {v1, v5}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I

    .line 119
    .line 120
    .line 121
    move-result p0

    .line 122
    add-int/lit8 v2, p0, 0x1

    .line 123
    .line 124
    goto :goto_5

    .line 125
    :cond_4
    add-int/lit8 v4, v4, -0x1

    .line 126
    .line 127
    goto :goto_3

    .line 128
    :cond_5
    add-int/lit8 v3, v3, 0x1

    .line 129
    .line 130
    :goto_4
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 131
    .line 132
    .line 133
    move-result v4

    .line 134
    if-ge v3, v4, :cond_7

    .line 135
    .line 136
    invoke-virtual {p0, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v4

    .line 140
    check-cast v4, Lac;

    .line 141
    .line 142
    iget-object v5, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 143
    .line 144
    if-ne v5, v1, :cond_6

    .line 145
    .line 146
    iget-object v4, v4, Lac;->R:Landroid/view/View;

    .line 147
    .line 148
    if-eqz v4, :cond_6

    .line 149
    .line 150
    invoke-virtual {v1, v4}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I

    .line 151
    .line 152
    .line 153
    move-result v2

    .line 154
    goto :goto_5

    .line 155
    :cond_6
    add-int/lit8 v3, v3, 0x1

    .line 156
    .line 157
    goto :goto_4

    .line 158
    :cond_7
    :goto_5
    iget-object p0, v0, Lac;->Q:Landroid/view/ViewGroup;

    .line 159
    .line 160
    iget-object v0, v0, Lac;->R:Landroid/view/View;

    .line 161
    .line 162
    invoke-virtual {p0, v0, v2}, Landroid/view/ViewGroup;->addView(Landroid/view/View;I)V

    .line 163
    .line 164
    .line 165
    return-void
.end method

.method final b()V
    .locals 9

    .line 1
    iget-object v0, p0, Lbg;->a:Lac;

    .line 2
    .line 3
    iget-boolean v1, v0, Lac;->w:Z

    .line 4
    .line 5
    if-nez v1, :cond_c

    .line 6
    .line 7
    const/4 v1, 0x3

    .line 8
    invoke-static {v1}, Laz;->Z(I)Z

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object v2, v0, Lac;->i:Landroid/os/Bundle;

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    const-string v4, "savedInstanceState"

    .line 23
    .line 24
    invoke-virtual {v2, v4}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    move-object v2, v3

    .line 30
    :goto_0
    invoke-virtual {v0, v2}, Lac;->I(Landroid/os/Bundle;)Landroid/view/LayoutInflater;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    iget-object v5, v0, Lac;->Q:Landroid/view/ViewGroup;

    .line 35
    .line 36
    if-eqz v5, :cond_2

    .line 37
    .line 38
    move-object v3, v5

    .line 39
    goto/16 :goto_2

    .line 40
    .line 41
    :cond_2
    iget v5, v0, Lac;->H:I

    .line 42
    .line 43
    if-eqz v5, :cond_5

    .line 44
    .line 45
    const/4 v3, -0x1

    .line 46
    if-eq v5, v3, :cond_4

    .line 47
    .line 48
    iget-object v3, v0, Lac;->C:Laz;

    .line 49
    .line 50
    iget-object v3, v3, Laz;->o:Lah;

    .line 51
    .line 52
    invoke-virtual {v3, v5}, Lah;->a(I)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    check-cast v3, Landroid/view/ViewGroup;

    .line 57
    .line 58
    if-nez v3, :cond_3

    .line 59
    .line 60
    iget-boolean v5, v0, Lac;->z:Z

    .line 61
    .line 62
    if-nez v5, :cond_5

    .line 63
    .line 64
    iget-boolean v5, v0, Lac;->y:Z

    .line 65
    .line 66
    if-nez v5, :cond_5

    .line 67
    .line 68
    :try_start_0
    invoke-virtual {v0}, Lac;->y()Landroid/content/res/Resources;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    iget v0, v0, Lac;->H:I

    .line 73
    .line 74
    invoke-virtual {v1, v0}, Landroid/content/res/Resources;->getResourceName(I)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v0
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 78
    goto :goto_1

    .line 79
    :catch_0
    const-string v0, "unknown"

    .line 80
    .line 81
    :goto_1
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 82
    .line 83
    new-instance v2, Ljava/lang/StringBuilder;

    .line 84
    .line 85
    const-string v3, "No view found for id 0x"

    .line 86
    .line 87
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    iget-object p0, p0, Lbg;->a:Lac;

    .line 91
    .line 92
    iget v3, p0, Lac;->H:I

    .line 93
    .line 94
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    const-string v3, " ("

    .line 102
    .line 103
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    const-string v0, ") for fragment "

    .line 110
    .line 111
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    invoke-direct {v1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    throw v1

    .line 125
    :cond_3
    instance-of v0, v3, Lai;

    .line 126
    .line 127
    if-nez v0, :cond_5

    .line 128
    .line 129
    iget-object v0, p0, Lbg;->a:Lac;

    .line 130
    .line 131
    sget v5, Lbyt;->a:I

    .line 132
    .line 133
    const-string v5, "fragment"

    .line 134
    .line 135
    invoke-static {v0, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    new-instance v5, Lbzb;

    .line 139
    .line 140
    invoke-direct {v5, v0, v3}, Lbzb;-><init>(Lac;Landroid/view/ViewGroup;)V

    .line 141
    .line 142
    .line 143
    invoke-static {v5}, Lbyt;->d(Lbza;)V

    .line 144
    .line 145
    .line 146
    invoke-static {v0}, Lbyt;->b(Lac;)Lbys;

    .line 147
    .line 148
    .line 149
    move-result-object v6

    .line 150
    iget-object v7, v6, Lbys;->b:Ljava/util/Set;

    .line 151
    .line 152
    sget-object v8, Lbyr;->i:Lbyr;

    .line 153
    .line 154
    invoke-interface {v7, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 155
    .line 156
    .line 157
    move-result v7

    .line 158
    if-eqz v7, :cond_5

    .line 159
    .line 160
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 165
    .line 166
    .line 167
    move-result-object v7

    .line 168
    invoke-static {v6, v0, v7}, Lbyt;->e(Lbys;Ljava/lang/Class;Ljava/lang/Class;)Z

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-eqz v0, :cond_5

    .line 173
    .line 174
    invoke-static {v6, v5}, Lbyt;->c(Lbys;Lbza;)V

    .line 175
    .line 176
    .line 177
    goto :goto_2

    .line 178
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 179
    .line 180
    const-string v1, "Cannot create fragment "

    .line 181
    .line 182
    const-string v2, " for a container view with no id"

    .line 183
    .line 184
    invoke-static {v0, v1, v2}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    throw p0

    .line 192
    :cond_5
    :goto_2
    iget-object v0, p0, Lbg;->a:Lac;

    .line 193
    .line 194
    iput-object v3, v0, Lac;->Q:Landroid/view/ViewGroup;

    .line 195
    .line 196
    invoke-virtual {v0, v4, v3, v2}, Lac;->l(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)V

    .line 197
    .line 198
    .line 199
    iget-object v4, v0, Lac;->R:Landroid/view/View;

    .line 200
    .line 201
    const/4 v5, 0x2

    .line 202
    if-eqz v4, :cond_b

    .line 203
    .line 204
    invoke-static {v1}, Laz;->Z(I)Z

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    if-eqz v1, :cond_6

    .line 209
    .line 210
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    :cond_6
    iget-object v1, v0, Lac;->R:Landroid/view/View;

    .line 214
    .line 215
    const/4 v4, 0x0

    .line 216
    invoke-virtual {v1, v4}, Landroid/view/View;->setSaveFromParentEnabled(Z)V

    .line 217
    .line 218
    .line 219
    iget-object v1, v0, Lac;->R:Landroid/view/View;

    .line 220
    .line 221
    const v6, 0x7f0b0360

    .line 222
    .line 223
    .line 224
    invoke-virtual {v1, v6, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    if-eqz v3, :cond_7

    .line 228
    .line 229
    invoke-virtual {p0}, Lbg;->a()V

    .line 230
    .line 231
    .line 232
    :cond_7
    iget-boolean v1, v0, Lac;->J:Z

    .line 233
    .line 234
    if-eqz v1, :cond_8

    .line 235
    .line 236
    iget-object v1, v0, Lac;->R:Landroid/view/View;

    .line 237
    .line 238
    const/16 v3, 0x8

    .line 239
    .line 240
    invoke-virtual {v1, v3}, Landroid/view/View;->setVisibility(I)V

    .line 241
    .line 242
    .line 243
    :cond_8
    iget-object v1, v0, Lac;->R:Landroid/view/View;

    .line 244
    .line 245
    invoke-virtual {v1}, Landroid/view/View;->isAttachedToWindow()Z

    .line 246
    .line 247
    .line 248
    move-result v1

    .line 249
    if-eqz v1, :cond_9

    .line 250
    .line 251
    iget-object v1, v0, Lac;->R:Landroid/view/View;

    .line 252
    .line 253
    sget-object v3, Lboz;->a:[I

    .line 254
    .line 255
    invoke-virtual {v1}, Landroid/view/View;->requestApplyInsets()V

    .line 256
    .line 257
    .line 258
    goto :goto_3

    .line 259
    :cond_9
    iget-object v1, v0, Lac;->R:Landroid/view/View;

    .line 260
    .line 261
    new-instance v3, Lev;

    .line 262
    .line 263
    const/4 v6, 0x1

    .line 264
    invoke-direct {v3, v1, v6}, Lev;-><init>(Ljava/lang/Object;I)V

    .line 265
    .line 266
    .line 267
    invoke-virtual {v1, v3}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 268
    .line 269
    .line 270
    :goto_3
    invoke-virtual {v0}, Lac;->ad()V

    .line 271
    .line 272
    .line 273
    iget-object p0, p0, Lbg;->c:Ljcv;

    .line 274
    .line 275
    iget-object v1, v0, Lac;->R:Landroid/view/View;

    .line 276
    .line 277
    invoke-virtual {p0, v0, v1, v2, v4}, Ljcv;->B(Lac;Landroid/view/View;Landroid/os/Bundle;Z)V

    .line 278
    .line 279
    .line 280
    iget-object p0, v0, Lac;->R:Landroid/view/View;

    .line 281
    .line 282
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    .line 283
    .line 284
    .line 285
    move-result p0

    .line 286
    iget-object v1, v0, Lac;->R:Landroid/view/View;

    .line 287
    .line 288
    invoke-virtual {v1}, Landroid/view/View;->getAlpha()F

    .line 289
    .line 290
    .line 291
    move-result v1

    .line 292
    invoke-virtual {v0}, Lac;->A()Lz;

    .line 293
    .line 294
    .line 295
    move-result-object v2

    .line 296
    iput v1, v2, Lz;->l:F

    .line 297
    .line 298
    iget-object v1, v0, Lac;->Q:Landroid/view/ViewGroup;

    .line 299
    .line 300
    if-eqz v1, :cond_b

    .line 301
    .line 302
    if-nez p0, :cond_b

    .line 303
    .line 304
    iget-object p0, v0, Lac;->R:Landroid/view/View;

    .line 305
    .line 306
    invoke-virtual {p0}, Landroid/view/View;->findFocus()Landroid/view/View;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    if-eqz p0, :cond_a

    .line 311
    .line 312
    invoke-virtual {v0, p0}, Lac;->ah(Landroid/view/View;)V

    .line 313
    .line 314
    .line 315
    invoke-static {v5}, Laz;->Z(I)Z

    .line 316
    .line 317
    .line 318
    move-result v1

    .line 319
    if-eqz v1, :cond_a

    .line 320
    .line 321
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    :cond_a
    iget-object p0, v0, Lac;->R:Landroid/view/View;

    .line 328
    .line 329
    const/4 v1, 0x0

    .line 330
    invoke-virtual {p0, v1}, Landroid/view/View;->setAlpha(F)V

    .line 331
    .line 332
    .line 333
    :cond_b
    iput v5, v0, Lac;->h:I

    .line 334
    .line 335
    :cond_c
    return-void
.end method

.method final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Lbg;->a:Lac;

    .line 2
    .line 3
    iget-boolean v1, v0, Lac;->w:Z

    .line 4
    .line 5
    if-eqz v1, :cond_3

    .line 6
    .line 7
    iget-boolean v1, v0, Lac;->x:Z

    .line 8
    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    iget-boolean v1, v0, Lac;->A:Z

    .line 12
    .line 13
    if-nez v1, :cond_3

    .line 14
    .line 15
    const/4 v1, 0x3

    .line 16
    invoke-static {v1}, Laz;->Z(I)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    :cond_0
    iget-object v1, v0, Lac;->i:Landroid/os/Bundle;

    .line 26
    .line 27
    const/4 v2, 0x0

    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    const-string v3, "savedInstanceState"

    .line 31
    .line 32
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    goto :goto_0

    .line 37
    :cond_1
    move-object v1, v2

    .line 38
    :goto_0
    invoke-virtual {v0, v1}, Lac;->I(Landroid/os/Bundle;)Landroid/view/LayoutInflater;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    invoke-virtual {v0, v3, v2, v1}, Lac;->l(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)V

    .line 43
    .line 44
    .line 45
    iget-object v2, v0, Lac;->R:Landroid/view/View;

    .line 46
    .line 47
    if-eqz v2, :cond_3

    .line 48
    .line 49
    const/4 v3, 0x0

    .line 50
    invoke-virtual {v2, v3}, Landroid/view/View;->setSaveFromParentEnabled(Z)V

    .line 51
    .line 52
    .line 53
    iget-object v2, v0, Lac;->R:Landroid/view/View;

    .line 54
    .line 55
    const v4, 0x7f0b0360

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2, v4, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    iget-boolean v2, v0, Lac;->J:Z

    .line 62
    .line 63
    if-eqz v2, :cond_2

    .line 64
    .line 65
    iget-object v2, v0, Lac;->R:Landroid/view/View;

    .line 66
    .line 67
    const/16 v4, 0x8

    .line 68
    .line 69
    invoke-virtual {v2, v4}, Landroid/view/View;->setVisibility(I)V

    .line 70
    .line 71
    .line 72
    :cond_2
    invoke-virtual {v0}, Lac;->ad()V

    .line 73
    .line 74
    .line 75
    iget-object p0, p0, Lbg;->c:Ljcv;

    .line 76
    .line 77
    iget-object v2, v0, Lac;->R:Landroid/view/View;

    .line 78
    .line 79
    invoke-virtual {p0, v0, v2, v1, v3}, Ljcv;->B(Lac;Landroid/view/View;Landroid/os/Bundle;Z)V

    .line 80
    .line 81
    .line 82
    const/4 p0, 0x2

    .line 83
    iput p0, v0, Lac;->h:I

    .line 84
    .line 85
    :cond_3
    return-void
.end method

.method public final d()V
    .locals 14

    .line 1
    iget-boolean v0, p0, Lbg;->e:Z

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-static {v1}, Laz;->Z(I)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_63

    .line 11
    .line 12
    iget-object p0, p0, Lbg;->a:Lac;

    .line 13
    .line 14
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :cond_0
    const/4 v0, 0x1

    .line 19
    const/4 v2, 0x0

    .line 20
    :try_start_0
    iput-boolean v0, p0, Lbg;->e:Z

    .line 21
    .line 22
    move v3, v2

    .line 23
    :goto_0
    iget-object v4, p0, Lbg;->a:Lac;

    .line 24
    .line 25
    iget-object v5, v4, Lac;->C:Laz;

    .line 26
    .line 27
    const/4 v6, 0x6

    .line 28
    const/4 v7, 0x5

    .line 29
    const/4 v8, -0x1

    .line 30
    const/4 v9, 0x4

    .line 31
    const/4 v10, 0x3

    .line 32
    if-nez v5, :cond_1

    .line 33
    .line 34
    iget v5, v4, Lac;->h:I

    .line 35
    .line 36
    goto/16 :goto_7

    .line 37
    .line 38
    :cond_1
    iget v5, p0, Lbg;->b:I

    .line 39
    .line 40
    iget-object v11, v4, Lac;->Z:Lcdb;

    .line 41
    .line 42
    invoke-virtual {v11}, Lcdb;->ordinal()I

    .line 43
    .line 44
    .line 45
    move-result v11

    .line 46
    if-eq v11, v0, :cond_4

    .line 47
    .line 48
    if-eq v11, v1, :cond_3

    .line 49
    .line 50
    if-eq v11, v10, :cond_2

    .line 51
    .line 52
    if-eq v11, v9, :cond_5

    .line 53
    .line 54
    invoke-static {v5, v8}, Ljava/lang/Math;->min(II)I

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    goto :goto_1

    .line 59
    :cond_2
    invoke-static {v5, v7}, Ljava/lang/Math;->min(II)I

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    goto :goto_1

    .line 64
    :cond_3
    invoke-static {v5, v0}, Ljava/lang/Math;->min(II)I

    .line 65
    .line 66
    .line 67
    move-result v5

    .line 68
    goto :goto_1

    .line 69
    :cond_4
    invoke-static {v5, v2}, Ljava/lang/Math;->min(II)I

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    :cond_5
    :goto_1
    iget-boolean v11, v4, Lac;->w:Z

    .line 74
    .line 75
    if-eqz v11, :cond_8

    .line 76
    .line 77
    iget-boolean v11, v4, Lac;->x:Z

    .line 78
    .line 79
    iget v12, p0, Lbg;->b:I

    .line 80
    .line 81
    if-eqz v11, :cond_6

    .line 82
    .line 83
    invoke-static {v12, v1}, Ljava/lang/Math;->max(II)I

    .line 84
    .line 85
    .line 86
    move-result v5

    .line 87
    iget-object v11, v4, Lac;->R:Landroid/view/View;

    .line 88
    .line 89
    if-eqz v11, :cond_8

    .line 90
    .line 91
    invoke-virtual {v11}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 92
    .line 93
    .line 94
    move-result-object v11

    .line 95
    if-nez v11, :cond_8

    .line 96
    .line 97
    move v5, v1

    .line 98
    goto :goto_2

    .line 99
    :cond_6
    if-ge v12, v9, :cond_7

    .line 100
    .line 101
    iget v11, v4, Lac;->h:I

    .line 102
    .line 103
    invoke-static {v5, v11}, Ljava/lang/Math;->min(II)I

    .line 104
    .line 105
    .line 106
    move-result v5

    .line 107
    goto :goto_2

    .line 108
    :cond_7
    invoke-static {v5, v0}, Ljava/lang/Math;->min(II)I

    .line 109
    .line 110
    .line 111
    move-result v5

    .line 112
    :cond_8
    :goto_2
    iget-boolean v11, v4, Lac;->y:Z

    .line 113
    .line 114
    if-eqz v11, :cond_9

    .line 115
    .line 116
    iget-object v11, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 117
    .line 118
    if-nez v11, :cond_9

    .line 119
    .line 120
    invoke-static {v5, v9}, Ljava/lang/Math;->min(II)I

    .line 121
    .line 122
    .line 123
    move-result v5

    .line 124
    :cond_9
    iget-boolean v11, v4, Lac;->s:Z

    .line 125
    .line 126
    if-nez v11, :cond_a

    .line 127
    .line 128
    invoke-static {v5, v0}, Ljava/lang/Math;->min(II)I

    .line 129
    .line 130
    .line 131
    move-result v5

    .line 132
    :cond_a
    iget-object v11, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 133
    .line 134
    if-eqz v11, :cond_e

    .line 135
    .line 136
    invoke-virtual {v4}, Lac;->G()Laz;

    .line 137
    .line 138
    .line 139
    move-result-object v12

    .line 140
    invoke-static {v11, v12}, Lbr;->c(Landroid/view/ViewGroup;Laz;)Lbr;

    .line 141
    .line 142
    .line 143
    move-result-object v11

    .line 144
    const-string v12, "getFragment(...)"

    .line 145
    .line 146
    invoke-static {v4, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v11, v4}, Lbr;->a(Lac;)Lbq;

    .line 150
    .line 151
    .line 152
    move-result-object v12

    .line 153
    if-eqz v12, :cond_b

    .line 154
    .line 155
    iget v12, v12, Lbq;->h:I

    .line 156
    .line 157
    goto :goto_3

    .line 158
    :cond_b
    move v12, v2

    .line 159
    :goto_3
    invoke-virtual {v11, v4}, Lbr;->b(Lac;)Lbq;

    .line 160
    .line 161
    .line 162
    move-result-object v11

    .line 163
    if-eqz v11, :cond_c

    .line 164
    .line 165
    iget v11, v11, Lbq;->h:I

    .line 166
    .line 167
    goto :goto_4

    .line 168
    :cond_c
    move v11, v2

    .line 169
    :goto_4
    if-eqz v12, :cond_d

    .line 170
    .line 171
    add-int/lit8 v13, v12, -0x1

    .line 172
    .line 173
    if-nez v13, :cond_f

    .line 174
    .line 175
    :cond_d
    move v12, v11

    .line 176
    goto :goto_5

    .line 177
    :cond_e
    move v12, v2

    .line 178
    :cond_f
    :goto_5
    if-ne v12, v1, :cond_10

    .line 179
    .line 180
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    .line 181
    .line 182
    .line 183
    move-result v5

    .line 184
    goto :goto_6

    .line 185
    :cond_10
    if-ne v12, v10, :cond_11

    .line 186
    .line 187
    invoke-static {v5, v10}, Ljava/lang/Math;->max(II)I

    .line 188
    .line 189
    .line 190
    move-result v5

    .line 191
    goto :goto_6

    .line 192
    :cond_11
    iget-boolean v11, v4, Lac;->t:Z

    .line 193
    .line 194
    if-eqz v11, :cond_13

    .line 195
    .line 196
    invoke-virtual {v4}, Lac;->as()Z

    .line 197
    .line 198
    .line 199
    move-result v11

    .line 200
    if-eqz v11, :cond_12

    .line 201
    .line 202
    invoke-static {v5, v0}, Ljava/lang/Math;->min(II)I

    .line 203
    .line 204
    .line 205
    move-result v5

    .line 206
    goto :goto_6

    .line 207
    :cond_12
    invoke-static {v5, v8}, Ljava/lang/Math;->min(II)I

    .line 208
    .line 209
    .line 210
    move-result v5

    .line 211
    :cond_13
    :goto_6
    iget-boolean v11, v4, Lac;->S:Z

    .line 212
    .line 213
    if-eqz v11, :cond_14

    .line 214
    .line 215
    iget v11, v4, Lac;->h:I

    .line 216
    .line 217
    if-ge v11, v7, :cond_14

    .line 218
    .line 219
    invoke-static {v5, v9}, Ljava/lang/Math;->min(II)I

    .line 220
    .line 221
    .line 222
    move-result v5

    .line 223
    :cond_14
    iget-boolean v11, v4, Lac;->u:Z

    .line 224
    .line 225
    if-eqz v11, :cond_15

    .line 226
    .line 227
    invoke-static {v5, v10}, Ljava/lang/Math;->max(II)I

    .line 228
    .line 229
    .line 230
    move-result v5

    .line 231
    :cond_15
    invoke-static {v1}, Laz;->Z(I)Z

    .line 232
    .line 233
    .line 234
    move-result v11

    .line 235
    if-eqz v11, :cond_16

    .line 236
    .line 237
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    :cond_16
    :goto_7
    iget v11, v4, Lac;->h:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 241
    .line 242
    if-eq v5, v11, :cond_59

    .line 243
    .line 244
    const-string v3, "Fragment "

    .line 245
    .line 246
    const/4 v12, 0x0

    .line 247
    if-le v5, v11, :cond_36

    .line 248
    .line 249
    add-int/lit8 v11, v11, 0x1

    .line 250
    .line 251
    const-string v5, "savedInstanceState"

    .line 252
    .line 253
    packed-switch v11, :pswitch_data_0

    .line 254
    .line 255
    .line 256
    goto/16 :goto_16

    .line 257
    .line 258
    :pswitch_0
    :try_start_1
    invoke-static {v10}, Laz;->Z(I)Z

    .line 259
    .line 260
    .line 261
    move-result v5

    .line 262
    if-eqz v5, :cond_17

    .line 263
    .line 264
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    :cond_17
    iget-object v5, v4, Lac;->U:Lz;

    .line 268
    .line 269
    if-nez v5, :cond_18

    .line 270
    .line 271
    move-object v5, v12

    .line 272
    goto :goto_8

    .line 273
    :cond_18
    iget-object v5, v5, Lz;->m:Landroid/view/View;

    .line 274
    .line 275
    :goto_8
    if-eqz v5, :cond_1a

    .line 276
    .line 277
    iget-object v6, v4, Lac;->R:Landroid/view/View;

    .line 278
    .line 279
    if-eq v5, v6, :cond_19

    .line 280
    .line 281
    invoke-virtual {v5}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    :goto_9
    if-eqz v6, :cond_1a

    .line 286
    .line 287
    iget-object v7, v4, Lac;->R:Landroid/view/View;

    .line 288
    .line 289
    if-eq v6, v7, :cond_19

    .line 290
    .line 291
    invoke-interface {v6}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 292
    .line 293
    .line 294
    move-result-object v6

    .line 295
    goto :goto_9

    .line 296
    :cond_19
    invoke-virtual {v5}, Landroid/view/View;->requestFocus()Z

    .line 297
    .line 298
    .line 299
    invoke-static {v1}, Laz;->Z(I)Z

    .line 300
    .line 301
    .line 302
    move-result v6

    .line 303
    if-eqz v6, :cond_1a

    .line 304
    .line 305
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    iget-object v5, v4, Lac;->R:Landroid/view/View;

    .line 312
    .line 313
    invoke-virtual {v5}, Landroid/view/View;->findFocus()Landroid/view/View;

    .line 314
    .line 315
    .line 316
    move-result-object v5

    .line 317
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    :cond_1a
    invoke-virtual {v4, v12}, Lac;->ah(Landroid/view/View;)V

    .line 321
    .line 322
    .line 323
    iget-object v5, v4, Lac;->E:Laz;

    .line 324
    .line 325
    invoke-virtual {v5}, Laz;->noteStateNotSaved()V

    .line 326
    .line 327
    .line 328
    iget-object v5, v4, Lac;->E:Laz;

    .line 329
    .line 330
    invoke-virtual {v5, v0}, Laz;->aj(Z)V

    .line 331
    .line 332
    .line 333
    const/4 v5, 0x7

    .line 334
    iput v5, v4, Lac;->h:I

    .line 335
    .line 336
    iput-boolean v2, v4, Lac;->P:Z

    .line 337
    .line 338
    iget-object v5, v4, Lac;->ag:La;

    .line 339
    .line 340
    new-instance v5, Lr;

    .line 341
    .line 342
    const/16 v6, 0xc

    .line 343
    .line 344
    invoke-direct {v5, v4, v6}, Lr;-><init>(Lac;I)V

    .line 345
    .line 346
    .line 347
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 348
    .line 349
    .line 350
    iget-boolean v5, v4, Lac;->P:Z

    .line 351
    .line 352
    if-eqz v5, :cond_1c

    .line 353
    .line 354
    new-instance v3, Lr;

    .line 355
    .line 356
    const/16 v5, 0xd

    .line 357
    .line 358
    invoke-direct {v3, v4, v5}, Lr;-><init>(Lac;I)V

    .line 359
    .line 360
    .line 361
    invoke-static {v3}, La;->bl(Ljava/lang/Runnable;)V

    .line 362
    .line 363
    .line 364
    iget-object v3, v4, Lac;->R:Landroid/view/View;

    .line 365
    .line 366
    if-eqz v3, :cond_1b

    .line 367
    .line 368
    new-instance v3, Lr;

    .line 369
    .line 370
    const/16 v5, 0xe

    .line 371
    .line 372
    invoke-direct {v3, v4, v5}, Lr;-><init>(Lac;I)V

    .line 373
    .line 374
    .line 375
    invoke-static {v3}, La;->bl(Ljava/lang/Runnable;)V

    .line 376
    .line 377
    .line 378
    :cond_1b
    iget-object v3, v4, Lac;->E:Laz;

    .line 379
    .line 380
    invoke-virtual {v3}, Laz;->C()V

    .line 381
    .line 382
    .line 383
    iget-object v3, p0, Lbg;->c:Ljcv;

    .line 384
    .line 385
    invoke-virtual {v3, v4, v2}, Ljcv;->x(Lac;Z)V

    .line 386
    .line 387
    .line 388
    iget-object v3, p0, Lbg;->d:Lbh;

    .line 389
    .line 390
    iget-object v5, v4, Lac;->m:Ljava/lang/String;

    .line 391
    .line 392
    invoke-virtual {v3, v5, v12}, Lbh;->a(Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 393
    .line 394
    .line 395
    iput-object v12, v4, Lac;->i:Landroid/os/Bundle;

    .line 396
    .line 397
    iput-object v12, v4, Lac;->j:Landroid/util/SparseArray;

    .line 398
    .line 399
    iput-object v12, v4, Lac;->k:Landroid/os/Bundle;

    .line 400
    .line 401
    goto/16 :goto_16

    .line 402
    .line 403
    :cond_1c
    new-instance v0, Lbs;

    .line 404
    .line 405
    const-string v1, " did not call through to super.onResume()"

    .line 406
    .line 407
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 408
    .line 409
    .line 410
    move-result-object v1

    .line 411
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    throw v0

    .line 415
    :pswitch_1
    iput v6, v4, Lac;->h:I

    .line 416
    .line 417
    goto/16 :goto_16

    .line 418
    .line 419
    :pswitch_2
    invoke-static {v10}, Laz;->Z(I)Z

    .line 420
    .line 421
    .line 422
    move-result v5

    .line 423
    if-eqz v5, :cond_1d

    .line 424
    .line 425
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 426
    .line 427
    .line 428
    :cond_1d
    iget-object v5, v4, Lac;->E:Laz;

    .line 429
    .line 430
    invoke-virtual {v5}, Laz;->noteStateNotSaved()V

    .line 431
    .line 432
    .line 433
    iget-object v5, v4, Lac;->E:Laz;

    .line 434
    .line 435
    invoke-virtual {v5, v0}, Laz;->aj(Z)V

    .line 436
    .line 437
    .line 438
    iput v7, v4, Lac;->h:I

    .line 439
    .line 440
    iput-boolean v2, v4, Lac;->P:Z

    .line 441
    .line 442
    iget-object v5, v4, Lac;->ag:La;

    .line 443
    .line 444
    new-instance v5, Lr;

    .line 445
    .line 446
    invoke-direct {v5, v4, v9}, Lr;-><init>(Lac;I)V

    .line 447
    .line 448
    .line 449
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 450
    .line 451
    .line 452
    iget-boolean v5, v4, Lac;->P:Z

    .line 453
    .line 454
    if-eqz v5, :cond_1f

    .line 455
    .line 456
    new-instance v3, Lr;

    .line 457
    .line 458
    invoke-direct {v3, v4, v7}, Lr;-><init>(Lac;I)V

    .line 459
    .line 460
    .line 461
    invoke-static {v3}, La;->bl(Ljava/lang/Runnable;)V

    .line 462
    .line 463
    .line 464
    iget-object v3, v4, Lac;->R:Landroid/view/View;

    .line 465
    .line 466
    if-eqz v3, :cond_1e

    .line 467
    .line 468
    new-instance v3, Lr;

    .line 469
    .line 470
    invoke-direct {v3, v4, v6}, Lr;-><init>(Lac;I)V

    .line 471
    .line 472
    .line 473
    invoke-static {v3}, La;->bl(Ljava/lang/Runnable;)V

    .line 474
    .line 475
    .line 476
    :cond_1e
    iget-object v3, v4, Lac;->E:Laz;

    .line 477
    .line 478
    invoke-virtual {v3}, Laz;->D()V

    .line 479
    .line 480
    .line 481
    iget-object v3, p0, Lbg;->c:Ljcv;

    .line 482
    .line 483
    invoke-virtual {v3, v4, v2}, Ljcv;->z(Lac;Z)V

    .line 484
    .line 485
    .line 486
    goto/16 :goto_16

    .line 487
    .line 488
    :cond_1f
    new-instance v0, Lbs;

    .line 489
    .line 490
    const-string v1, " did not call through to super.onStart()"

    .line 491
    .line 492
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v1

    .line 496
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 497
    .line 498
    .line 499
    throw v0

    .line 500
    :pswitch_3
    iget-object v3, v4, Lac;->R:Landroid/view/View;

    .line 501
    .line 502
    if-eqz v3, :cond_21

    .line 503
    .line 504
    iget-object v3, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 505
    .line 506
    if-eqz v3, :cond_21

    .line 507
    .line 508
    invoke-virtual {v4}, Lac;->G()Laz;

    .line 509
    .line 510
    .line 511
    move-result-object v5

    .line 512
    invoke-static {v3, v5}, Lbr;->c(Landroid/view/ViewGroup;Laz;)Lbr;

    .line 513
    .line 514
    .line 515
    move-result-object v3

    .line 516
    iget-object v5, v4, Lac;->R:Landroid/view/View;

    .line 517
    .line 518
    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    .line 519
    .line 520
    .line 521
    move-result v5

    .line 522
    invoke-static {v5}, La;->bi(I)I

    .line 523
    .line 524
    .line 525
    move-result v5

    .line 526
    invoke-static {v1}, Laz;->Z(I)Z

    .line 527
    .line 528
    .line 529
    move-result v6

    .line 530
    if-eqz v6, :cond_20

    .line 531
    .line 532
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 533
    .line 534
    .line 535
    :cond_20
    invoke-virtual {v3, v5, v1, p0}, Lbr;->i(IILbg;)V

    .line 536
    .line 537
    .line 538
    :cond_21
    iput v9, v4, Lac;->h:I

    .line 539
    .line 540
    goto/16 :goto_16

    .line 541
    .line 542
    :pswitch_4
    invoke-static {v10}, Laz;->Z(I)Z

    .line 543
    .line 544
    .line 545
    move-result v6

    .line 546
    if-eqz v6, :cond_22

    .line 547
    .line 548
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 549
    .line 550
    .line 551
    :cond_22
    iget-object v6, v4, Lac;->i:Landroid/os/Bundle;

    .line 552
    .line 553
    if-eqz v6, :cond_23

    .line 554
    .line 555
    invoke-virtual {v6, v5}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 556
    .line 557
    .line 558
    move-result-object v6

    .line 559
    goto :goto_a

    .line 560
    :cond_23
    move-object v6, v12

    .line 561
    :goto_a
    iget-object v7, v4, Lac;->E:Laz;

    .line 562
    .line 563
    invoke-virtual {v7}, Laz;->noteStateNotSaved()V

    .line 564
    .line 565
    .line 566
    iput v10, v4, Lac;->h:I

    .line 567
    .line 568
    iput-boolean v2, v4, Lac;->P:Z

    .line 569
    .line 570
    iget-object v7, v4, Lac;->ag:La;

    .line 571
    .line 572
    new-instance v7, Ls;

    .line 573
    .line 574
    invoke-direct {v7, v4, v6, v1}, Ls;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 575
    .line 576
    .line 577
    invoke-static {v7}, La;->bl(Ljava/lang/Runnable;)V

    .line 578
    .line 579
    .line 580
    iget-boolean v7, v4, Lac;->P:Z

    .line 581
    .line 582
    if-eqz v7, :cond_29

    .line 583
    .line 584
    invoke-static {v10}, Laz;->Z(I)Z

    .line 585
    .line 586
    .line 587
    move-result v7

    .line 588
    if-eqz v7, :cond_24

    .line 589
    .line 590
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 591
    .line 592
    .line 593
    :cond_24
    iget-object v7, v4, Lac;->R:Landroid/view/View;

    .line 594
    .line 595
    if-eqz v7, :cond_28

    .line 596
    .line 597
    iget-object v7, v4, Lac;->i:Landroid/os/Bundle;

    .line 598
    .line 599
    if-eqz v7, :cond_25

    .line 600
    .line 601
    invoke-virtual {v7, v5}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 602
    .line 603
    .line 604
    move-result-object v5

    .line 605
    goto :goto_b

    .line 606
    :cond_25
    move-object v5, v12

    .line 607
    :goto_b
    iget-object v7, v4, Lac;->j:Landroid/util/SparseArray;

    .line 608
    .line 609
    if-eqz v7, :cond_26

    .line 610
    .line 611
    iget-object v8, v4, Lac;->R:Landroid/view/View;

    .line 612
    .line 613
    invoke-virtual {v8, v7}, Landroid/view/View;->restoreHierarchyState(Landroid/util/SparseArray;)V

    .line 614
    .line 615
    .line 616
    iput-object v12, v4, Lac;->j:Landroid/util/SparseArray;

    .line 617
    .line 618
    :cond_26
    iput-boolean v2, v4, Lac;->P:Z

    .line 619
    .line 620
    new-instance v7, Ls;

    .line 621
    .line 622
    invoke-direct {v7, v4, v5, v10}, Ls;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 623
    .line 624
    .line 625
    invoke-static {v7}, La;->bl(Ljava/lang/Runnable;)V

    .line 626
    .line 627
    .line 628
    iget-boolean v5, v4, Lac;->P:Z

    .line 629
    .line 630
    if-eqz v5, :cond_27

    .line 631
    .line 632
    iget-object v3, v4, Lac;->R:Landroid/view/View;

    .line 633
    .line 634
    if-eqz v3, :cond_28

    .line 635
    .line 636
    new-instance v3, Lr;

    .line 637
    .line 638
    const/16 v5, 0xf

    .line 639
    .line 640
    invoke-direct {v3, v4, v5}, Lr;-><init>(Lac;I)V

    .line 641
    .line 642
    .line 643
    invoke-static {v3}, La;->bl(Ljava/lang/Runnable;)V

    .line 644
    .line 645
    .line 646
    goto :goto_c

    .line 647
    :cond_27
    new-instance v0, Lbs;

    .line 648
    .line 649
    const-string v1, " did not call through to super.onViewStateRestored()"

    .line 650
    .line 651
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 652
    .line 653
    .line 654
    move-result-object v1

    .line 655
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 656
    .line 657
    .line 658
    throw v0

    .line 659
    :cond_28
    :goto_c
    iput-object v12, v4, Lac;->i:Landroid/os/Bundle;

    .line 660
    .line 661
    iget-object v3, v4, Lac;->E:Laz;

    .line 662
    .line 663
    invoke-virtual {v3}, Laz;->r()V

    .line 664
    .line 665
    .line 666
    iget-object v3, p0, Lbg;->c:Ljcv;

    .line 667
    .line 668
    invoke-virtual {v3, v4, v6, v2}, Ljcv;->p(Lac;Landroid/os/Bundle;Z)V

    .line 669
    .line 670
    .line 671
    goto/16 :goto_16

    .line 672
    .line 673
    :cond_29
    new-instance v0, Lbs;

    .line 674
    .line 675
    const-string v1, " did not call through to super.onActivityCreated()"

    .line 676
    .line 677
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 678
    .line 679
    .line 680
    move-result-object v1

    .line 681
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 682
    .line 683
    .line 684
    throw v0

    .line 685
    :pswitch_5
    invoke-virtual {p0}, Lbg;->c()V

    .line 686
    .line 687
    .line 688
    invoke-virtual {p0}, Lbg;->b()V

    .line 689
    .line 690
    .line 691
    goto/16 :goto_16

    .line 692
    .line 693
    :pswitch_6
    invoke-static {v10}, Laz;->Z(I)Z

    .line 694
    .line 695
    .line 696
    move-result v6

    .line 697
    if-eqz v6, :cond_2a

    .line 698
    .line 699
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 700
    .line 701
    .line 702
    :cond_2a
    iget-object v6, v4, Lac;->i:Landroid/os/Bundle;

    .line 703
    .line 704
    if-eqz v6, :cond_2b

    .line 705
    .line 706
    invoke-virtual {v6, v5}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 707
    .line 708
    .line 709
    move-result-object v12

    .line 710
    :cond_2b
    iget-boolean v5, v4, Lac;->X:Z

    .line 711
    .line 712
    if-nez v5, :cond_2d

    .line 713
    .line 714
    iget-object v5, p0, Lbg;->c:Ljcv;

    .line 715
    .line 716
    invoke-virtual {v5, v4, v12, v2}, Ljcv;->w(Lac;Landroid/os/Bundle;Z)V

    .line 717
    .line 718
    .line 719
    iget-object v6, v4, Lac;->E:Laz;

    .line 720
    .line 721
    invoke-virtual {v6}, Laz;->noteStateNotSaved()V

    .line 722
    .line 723
    .line 724
    iput v0, v4, Lac;->h:I

    .line 725
    .line 726
    iput-boolean v2, v4, Lac;->P:Z

    .line 727
    .line 728
    iget-object v6, v4, Lac;->ae:Lcdc;

    .line 729
    .line 730
    new-instance v8, Lml;

    .line 731
    .line 732
    invoke-direct {v8, v4, v0}, Lml;-><init>(Ljava/lang/Object;I)V

    .line 733
    .line 734
    .line 735
    invoke-virtual {v6, v8}, Lcdc;->a(Lcdg;)V

    .line 736
    .line 737
    .line 738
    iget-object v6, v4, Lac;->ag:La;

    .line 739
    .line 740
    new-instance v6, Ls;

    .line 741
    .line 742
    invoke-direct {v6, v4, v12, v7}, Ls;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 743
    .line 744
    .line 745
    invoke-static {v6}, La;->bl(Ljava/lang/Runnable;)V

    .line 746
    .line 747
    .line 748
    iput-boolean v0, v4, Lac;->X:Z

    .line 749
    .line 750
    iget-boolean v6, v4, Lac;->P:Z

    .line 751
    .line 752
    if-eqz v6, :cond_2c

    .line 753
    .line 754
    new-instance v3, Lan;

    .line 755
    .line 756
    invoke-direct {v3, v4, v0}, Lan;-><init>(Ljava/lang/Object;I)V

    .line 757
    .line 758
    .line 759
    invoke-static {v3}, La;->bl(Ljava/lang/Runnable;)V

    .line 760
    .line 761
    .line 762
    invoke-virtual {v5, v4, v12, v2}, Ljcv;->r(Lac;Landroid/os/Bundle;Z)V

    .line 763
    .line 764
    .line 765
    goto/16 :goto_16

    .line 766
    .line 767
    :cond_2c
    new-instance v0, Lbs;

    .line 768
    .line 769
    const-string v1, " did not call through to super.onCreate()"

    .line 770
    .line 771
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 772
    .line 773
    .line 774
    move-result-object v1

    .line 775
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 776
    .line 777
    .line 778
    throw v0

    .line 779
    :cond_2d
    iput v0, v4, Lac;->h:I

    .line 780
    .line 781
    invoke-virtual {v4}, Lac;->ae()V

    .line 782
    .line 783
    .line 784
    goto/16 :goto_16

    .line 785
    .line 786
    :pswitch_7
    invoke-static {v10}, Laz;->Z(I)Z

    .line 787
    .line 788
    .line 789
    move-result v5

    .line 790
    if-eqz v5, :cond_2e

    .line 791
    .line 792
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 793
    .line 794
    .line 795
    :cond_2e
    iget-object v5, v4, Lac;->o:Lac;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 796
    .line 797
    const-string v6, " that does not belong to this FragmentManager!"

    .line 798
    .line 799
    const-string v7, " declared target fragment "

    .line 800
    .line 801
    if-eqz v5, :cond_30

    .line 802
    .line 803
    :try_start_2
    iget-object v8, p0, Lbg;->d:Lbh;

    .line 804
    .line 805
    iget-object v5, v5, Lac;->m:Ljava/lang/String;

    .line 806
    .line 807
    invoke-virtual {v8, v5}, Lbh;->d(Ljava/lang/String;)Lbg;

    .line 808
    .line 809
    .line 810
    move-result-object v5

    .line 811
    if-eqz v5, :cond_2f

    .line 812
    .line 813
    iget-object v6, v4, Lac;->o:Lac;

    .line 814
    .line 815
    iget-object v6, v6, Lac;->m:Ljava/lang/String;

    .line 816
    .line 817
    iput-object v6, v4, Lac;->p:Ljava/lang/String;

    .line 818
    .line 819
    iput-object v12, v4, Lac;->o:Lac;

    .line 820
    .line 821
    move-object v12, v5

    .line 822
    goto :goto_d

    .line 823
    :cond_2f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 824
    .line 825
    new-instance v1, Ljava/lang/StringBuilder;

    .line 826
    .line 827
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 828
    .line 829
    .line 830
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 831
    .line 832
    .line 833
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 834
    .line 835
    .line 836
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 837
    .line 838
    .line 839
    iget-object v3, v4, Lac;->o:Lac;

    .line 840
    .line 841
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 842
    .line 843
    .line 844
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 845
    .line 846
    .line 847
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 848
    .line 849
    .line 850
    move-result-object v1

    .line 851
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 852
    .line 853
    .line 854
    throw v0

    .line 855
    :cond_30
    iget-object v5, v4, Lac;->p:Ljava/lang/String;

    .line 856
    .line 857
    if-eqz v5, :cond_31

    .line 858
    .line 859
    iget-object v8, p0, Lbg;->d:Lbh;

    .line 860
    .line 861
    invoke-virtual {v8, v5}, Lbh;->d(Ljava/lang/String;)Lbg;

    .line 862
    .line 863
    .line 864
    move-result-object v12

    .line 865
    if-nez v12, :cond_31

    .line 866
    .line 867
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 868
    .line 869
    new-instance v1, Ljava/lang/StringBuilder;

    .line 870
    .line 871
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 872
    .line 873
    .line 874
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 875
    .line 876
    .line 877
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 878
    .line 879
    .line 880
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 881
    .line 882
    .line 883
    iget-object v3, v4, Lac;->p:Ljava/lang/String;

    .line 884
    .line 885
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 886
    .line 887
    .line 888
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 889
    .line 890
    .line 891
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 892
    .line 893
    .line 894
    move-result-object v1

    .line 895
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 896
    .line 897
    .line 898
    throw v0

    .line 899
    :cond_31
    :goto_d
    if-eqz v12, :cond_32

    .line 900
    .line 901
    invoke-virtual {v12}, Lbg;->d()V

    .line 902
    .line 903
    .line 904
    :cond_32
    iget-object v5, v4, Lac;->C:Laz;

    .line 905
    .line 906
    iget-object v6, v5, Laz;->n:Lak;

    .line 907
    .line 908
    iput-object v6, v4, Lac;->D:Lak;

    .line 909
    .line 910
    iget-object v5, v5, Laz;->p:Lac;

    .line 911
    .line 912
    iput-object v5, v4, Lac;->F:Lac;

    .line 913
    .line 914
    iget-object v5, p0, Lbg;->c:Ljcv;

    .line 915
    .line 916
    invoke-virtual {v5, v4, v2}, Ljcv;->v(Lac;Z)V

    .line 917
    .line 918
    .line 919
    iget-object v6, v4, Lac;->ad:Ljava/util/ArrayList;

    .line 920
    .line 921
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 922
    .line 923
    .line 924
    move-result v7

    .line 925
    move v8, v2

    .line 926
    :goto_e
    if-ge v8, v7, :cond_33

    .line 927
    .line 928
    invoke-interface {v6, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 929
    .line 930
    .line 931
    move-result-object v9

    .line 932
    check-cast v9, Lab;

    .line 933
    .line 934
    invoke-virtual {v9}, Lab;->a()V

    .line 935
    .line 936
    .line 937
    add-int/lit8 v8, v8, 0x1

    .line 938
    .line 939
    goto :goto_e

    .line 940
    :cond_33
    invoke-virtual {v6}, Ljava/util/ArrayList;->clear()V

    .line 941
    .line 942
    .line 943
    iget-object v6, v4, Lac;->E:Laz;

    .line 944
    .line 945
    iget-object v7, v4, Lac;->D:Lak;

    .line 946
    .line 947
    invoke-virtual {v4}, Lac;->hx()Lah;

    .line 948
    .line 949
    .line 950
    move-result-object v8

    .line 951
    invoke-virtual {v6, v7, v8, v4}, Laz;->n(Lak;Lah;Lac;)V

    .line 952
    .line 953
    .line 954
    iput v2, v4, Lac;->h:I

    .line 955
    .line 956
    iput-boolean v2, v4, Lac;->P:Z

    .line 957
    .line 958
    iget-object v6, v4, Lac;->ag:La;

    .line 959
    .line 960
    new-instance v6, Lr;

    .line 961
    .line 962
    invoke-direct {v6, v4, v2}, Lr;-><init>(Lac;I)V

    .line 963
    .line 964
    .line 965
    invoke-static {v6}, La;->bl(Ljava/lang/Runnable;)V

    .line 966
    .line 967
    .line 968
    iget-boolean v6, v4, Lac;->P:Z

    .line 969
    .line 970
    if-eqz v6, :cond_35

    .line 971
    .line 972
    iget-object v3, v4, Lac;->C:Laz;

    .line 973
    .line 974
    iget-object v3, v3, Laz;->l:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 975
    .line 976
    invoke-virtual {v3}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 977
    .line 978
    .line 979
    move-result-object v3

    .line 980
    :goto_f
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 981
    .line 982
    .line 983
    move-result v6

    .line 984
    if-eqz v6, :cond_34

    .line 985
    .line 986
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 987
    .line 988
    .line 989
    move-result-object v6

    .line 990
    check-cast v6, Lbc;

    .line 991
    .line 992
    invoke-interface {v6}, Lbc;->g()V

    .line 993
    .line 994
    .line 995
    goto :goto_f

    .line 996
    :cond_34
    iget-object v3, v4, Lac;->E:Laz;

    .line 997
    .line 998
    iput-boolean v2, v3, Laz;->v:Z

    .line 999
    .line 1000
    iput-boolean v2, v3, Laz;->w:Z

    .line 1001
    .line 1002
    iget-object v6, v3, Laz;->y:Lbb;

    .line 1003
    .line 1004
    iput-boolean v2, v6, Lbb;->g:Z

    .line 1005
    .line 1006
    invoke-virtual {v3, v2}, Laz;->E(I)V

    .line 1007
    .line 1008
    .line 1009
    invoke-virtual {v5, v4, v2}, Ljcv;->q(Lac;Z)V

    .line 1010
    .line 1011
    .line 1012
    goto/16 :goto_16

    .line 1013
    .line 1014
    :cond_35
    new-instance v0, Lbs;

    .line 1015
    .line 1016
    const-string v1, " did not call through to super.onAttach()"

    .line 1017
    .line 1018
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1019
    .line 1020
    .line 1021
    move-result-object v1

    .line 1022
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 1023
    .line 1024
    .line 1025
    throw v0

    .line 1026
    :cond_36
    add-int/lit8 v11, v11, -0x1

    .line 1027
    .line 1028
    packed-switch v11, :pswitch_data_1

    .line 1029
    .line 1030
    .line 1031
    goto/16 :goto_16

    .line 1032
    .line 1033
    :pswitch_8
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1034
    .line 1035
    .line 1036
    move-result v5

    .line 1037
    if-eqz v5, :cond_37

    .line 1038
    .line 1039
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1040
    .line 1041
    .line 1042
    :cond_37
    iget-object v5, v4, Lac;->E:Laz;

    .line 1043
    .line 1044
    invoke-virtual {v5}, Laz;->A()V

    .line 1045
    .line 1046
    .line 1047
    iget-object v5, v4, Lac;->R:Landroid/view/View;

    .line 1048
    .line 1049
    if-eqz v5, :cond_38

    .line 1050
    .line 1051
    iget-object v5, v4, Lac;->ag:La;

    .line 1052
    .line 1053
    new-instance v5, Lr;

    .line 1054
    .line 1055
    const/16 v7, 0x10

    .line 1056
    .line 1057
    invoke-direct {v5, v4, v7}, Lr;-><init>(Lac;I)V

    .line 1058
    .line 1059
    .line 1060
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1061
    .line 1062
    .line 1063
    :cond_38
    iget-object v5, v4, Lac;->ag:La;

    .line 1064
    .line 1065
    new-instance v5, Lr;

    .line 1066
    .line 1067
    const/16 v7, 0x11

    .line 1068
    .line 1069
    invoke-direct {v5, v4, v7}, Lr;-><init>(Lac;I)V

    .line 1070
    .line 1071
    .line 1072
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1073
    .line 1074
    .line 1075
    iput v6, v4, Lac;->h:I

    .line 1076
    .line 1077
    iput-boolean v2, v4, Lac;->P:Z

    .line 1078
    .line 1079
    new-instance v5, Lr;

    .line 1080
    .line 1081
    const/16 v6, 0x12

    .line 1082
    .line 1083
    invoke-direct {v5, v4, v6}, Lr;-><init>(Lac;I)V

    .line 1084
    .line 1085
    .line 1086
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1087
    .line 1088
    .line 1089
    iget-boolean v5, v4, Lac;->P:Z

    .line 1090
    .line 1091
    if-eqz v5, :cond_39

    .line 1092
    .line 1093
    iget-object v3, p0, Lbg;->c:Ljcv;

    .line 1094
    .line 1095
    invoke-virtual {v3, v4, v2}, Ljcv;->u(Lac;Z)V

    .line 1096
    .line 1097
    .line 1098
    goto/16 :goto_16

    .line 1099
    .line 1100
    :cond_39
    new-instance v0, Lbs;

    .line 1101
    .line 1102
    const-string v1, " did not call through to super.onPause()"

    .line 1103
    .line 1104
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1105
    .line 1106
    .line 1107
    move-result-object v1

    .line 1108
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 1109
    .line 1110
    .line 1111
    throw v0

    .line 1112
    :pswitch_9
    iput v7, v4, Lac;->h:I

    .line 1113
    .line 1114
    goto/16 :goto_16

    .line 1115
    .line 1116
    :pswitch_a
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1117
    .line 1118
    .line 1119
    move-result v5

    .line 1120
    if-eqz v5, :cond_3a

    .line 1121
    .line 1122
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1123
    .line 1124
    .line 1125
    :cond_3a
    iget-object v5, v4, Lac;->E:Laz;

    .line 1126
    .line 1127
    invoke-virtual {v5}, Laz;->F()V

    .line 1128
    .line 1129
    .line 1130
    iget-object v5, v4, Lac;->R:Landroid/view/View;

    .line 1131
    .line 1132
    if-eqz v5, :cond_3b

    .line 1133
    .line 1134
    iget-object v5, v4, Lac;->ag:La;

    .line 1135
    .line 1136
    new-instance v5, Lr;

    .line 1137
    .line 1138
    const/16 v6, 0x8

    .line 1139
    .line 1140
    invoke-direct {v5, v4, v6}, Lr;-><init>(Lac;I)V

    .line 1141
    .line 1142
    .line 1143
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1144
    .line 1145
    .line 1146
    :cond_3b
    iget-object v5, v4, Lac;->ag:La;

    .line 1147
    .line 1148
    new-instance v5, Lr;

    .line 1149
    .line 1150
    const/16 v6, 0x9

    .line 1151
    .line 1152
    invoke-direct {v5, v4, v6}, Lr;-><init>(Lac;I)V

    .line 1153
    .line 1154
    .line 1155
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1156
    .line 1157
    .line 1158
    iput v9, v4, Lac;->h:I

    .line 1159
    .line 1160
    iput-boolean v2, v4, Lac;->P:Z

    .line 1161
    .line 1162
    new-instance v5, Lr;

    .line 1163
    .line 1164
    const/16 v6, 0xa

    .line 1165
    .line 1166
    invoke-direct {v5, v4, v6}, Lr;-><init>(Lac;I)V

    .line 1167
    .line 1168
    .line 1169
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1170
    .line 1171
    .line 1172
    iget-boolean v5, v4, Lac;->P:Z

    .line 1173
    .line 1174
    if-eqz v5, :cond_3c

    .line 1175
    .line 1176
    iget-object v3, p0, Lbg;->c:Ljcv;

    .line 1177
    .line 1178
    invoke-virtual {v3, v4, v2}, Ljcv;->A(Lac;Z)V

    .line 1179
    .line 1180
    .line 1181
    goto/16 :goto_16

    .line 1182
    .line 1183
    :cond_3c
    new-instance v0, Lbs;

    .line 1184
    .line 1185
    const-string v1, " did not call through to super.onStop()"

    .line 1186
    .line 1187
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1188
    .line 1189
    .line 1190
    move-result-object v1

    .line 1191
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 1192
    .line 1193
    .line 1194
    throw v0

    .line 1195
    :pswitch_b
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1196
    .line 1197
    .line 1198
    move-result v3

    .line 1199
    if-eqz v3, :cond_3d

    .line 1200
    .line 1201
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1202
    .line 1203
    .line 1204
    :cond_3d
    iget-boolean v3, v4, Lac;->v:Z

    .line 1205
    .line 1206
    iget-object v3, v4, Lac;->R:Landroid/view/View;

    .line 1207
    .line 1208
    if-eqz v3, :cond_3e

    .line 1209
    .line 1210
    iget-object v3, v4, Lac;->j:Landroid/util/SparseArray;

    .line 1211
    .line 1212
    if-nez v3, :cond_3e

    .line 1213
    .line 1214
    invoke-virtual {p0}, Lbg;->f()V

    .line 1215
    .line 1216
    .line 1217
    :cond_3e
    iget-object v3, v4, Lac;->R:Landroid/view/View;

    .line 1218
    .line 1219
    if-eqz v3, :cond_40

    .line 1220
    .line 1221
    iget-object v3, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 1222
    .line 1223
    if-eqz v3, :cond_40

    .line 1224
    .line 1225
    invoke-virtual {v4}, Lac;->G()Laz;

    .line 1226
    .line 1227
    .line 1228
    move-result-object v5

    .line 1229
    invoke-static {v3, v5}, Lbr;->c(Landroid/view/ViewGroup;Laz;)Lbr;

    .line 1230
    .line 1231
    .line 1232
    move-result-object v3

    .line 1233
    invoke-static {v1}, Laz;->Z(I)Z

    .line 1234
    .line 1235
    .line 1236
    move-result v5

    .line 1237
    if-eqz v5, :cond_3f

    .line 1238
    .line 1239
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1240
    .line 1241
    .line 1242
    :cond_3f
    invoke-virtual {v3, v0, v10, p0}, Lbr;->i(IILbg;)V

    .line 1243
    .line 1244
    .line 1245
    :cond_40
    iput v10, v4, Lac;->h:I

    .line 1246
    .line 1247
    goto/16 :goto_16

    .line 1248
    .line 1249
    :pswitch_c
    iput-boolean v2, v4, Lac;->x:Z

    .line 1250
    .line 1251
    iput v1, v4, Lac;->h:I

    .line 1252
    .line 1253
    goto/16 :goto_16

    .line 1254
    .line 1255
    :pswitch_d
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1256
    .line 1257
    .line 1258
    move-result v5

    .line 1259
    if-eqz v5, :cond_41

    .line 1260
    .line 1261
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1262
    .line 1263
    .line 1264
    :cond_41
    iget-object v5, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 1265
    .line 1266
    if-eqz v5, :cond_42

    .line 1267
    .line 1268
    iget-object v6, v4, Lac;->R:Landroid/view/View;

    .line 1269
    .line 1270
    if-eqz v6, :cond_42

    .line 1271
    .line 1272
    invoke-virtual {v5, v6}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 1273
    .line 1274
    .line 1275
    :cond_42
    iget-object v5, v4, Lac;->E:Laz;

    .line 1276
    .line 1277
    invoke-virtual {v5, v0}, Laz;->E(I)V

    .line 1278
    .line 1279
    .line 1280
    iget-object v5, v4, Lac;->R:Landroid/view/View;

    .line 1281
    .line 1282
    if-eqz v5, :cond_43

    .line 1283
    .line 1284
    iget-object v5, v4, Lac;->aa:Lbm;

    .line 1285
    .line 1286
    invoke-virtual {v5}, Lbm;->M()Lcdc;

    .line 1287
    .line 1288
    .line 1289
    move-result-object v5

    .line 1290
    iget-object v5, v5, Lcdc;->c:Lcdb;

    .line 1291
    .line 1292
    sget-object v6, Lcdb;->c:Lcdb;

    .line 1293
    .line 1294
    invoke-virtual {v5, v6}, Lcdb;->a(Lcdb;)Z

    .line 1295
    .line 1296
    .line 1297
    move-result v5

    .line 1298
    if-eqz v5, :cond_43

    .line 1299
    .line 1300
    iget-object v5, v4, Lac;->ag:La;

    .line 1301
    .line 1302
    new-instance v5, Lr;

    .line 1303
    .line 1304
    invoke-direct {v5, v4, v1}, Lr;-><init>(Lac;I)V

    .line 1305
    .line 1306
    .line 1307
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1308
    .line 1309
    .line 1310
    :cond_43
    iput v0, v4, Lac;->h:I

    .line 1311
    .line 1312
    iput-boolean v2, v4, Lac;->P:Z

    .line 1313
    .line 1314
    iget-object v5, v4, Lac;->ag:La;

    .line 1315
    .line 1316
    new-instance v5, Lr;

    .line 1317
    .line 1318
    invoke-direct {v5, v4, v10}, Lr;-><init>(Lac;I)V

    .line 1319
    .line 1320
    .line 1321
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1322
    .line 1323
    .line 1324
    iget-boolean v5, v4, Lac;->P:Z

    .line 1325
    .line 1326
    if-eqz v5, :cond_45

    .line 1327
    .line 1328
    invoke-static {v4}, Lcex;->a(Lcdh;)Lcex;

    .line 1329
    .line 1330
    .line 1331
    move-result-object v3

    .line 1332
    iget-object v3, v3, Lcex;->b:Lcfb;

    .line 1333
    .line 1334
    iget-object v3, v3, Lcfb;->b:Lbas;

    .line 1335
    .line 1336
    invoke-virtual {v3}, Lbas;->b()I

    .line 1337
    .line 1338
    .line 1339
    move-result v5

    .line 1340
    move v6, v2

    .line 1341
    :goto_10
    if-ge v6, v5, :cond_44

    .line 1342
    .line 1343
    invoke-virtual {v3, v6}, Lbas;->c(I)Ljava/lang/Object;

    .line 1344
    .line 1345
    .line 1346
    move-result-object v7

    .line 1347
    check-cast v7, Lcey;

    .line 1348
    .line 1349
    invoke-virtual {v7}, Lcey;->l()V

    .line 1350
    .line 1351
    .line 1352
    add-int/lit8 v6, v6, 0x1

    .line 1353
    .line 1354
    goto :goto_10

    .line 1355
    :cond_44
    iput-boolean v2, v4, Lac;->A:Z

    .line 1356
    .line 1357
    iget-object v3, p0, Lbg;->c:Ljcv;

    .line 1358
    .line 1359
    invoke-virtual {v3, v4, v2}, Ljcv;->C(Lac;Z)V

    .line 1360
    .line 1361
    .line 1362
    iput-object v12, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 1363
    .line 1364
    iput-object v12, v4, Lac;->R:Landroid/view/View;

    .line 1365
    .line 1366
    iput-object v12, v4, Lac;->aa:Lbm;

    .line 1367
    .line 1368
    iget-object v3, v4, Lac;->ab:Lcdr;

    .line 1369
    .line 1370
    invoke-virtual {v3, v12}, Lcdr;->i(Ljava/lang/Object;)V

    .line 1371
    .line 1372
    .line 1373
    iput-boolean v2, v4, Lac;->x:Z

    .line 1374
    .line 1375
    iput v0, v4, Lac;->h:I

    .line 1376
    .line 1377
    goto/16 :goto_16

    .line 1378
    .line 1379
    :cond_45
    new-instance v0, Lbs;

    .line 1380
    .line 1381
    const-string v1, " did not call through to super.onDestroyView()"

    .line 1382
    .line 1383
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v1

    .line 1387
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 1388
    .line 1389
    .line 1390
    throw v0

    .line 1391
    :pswitch_e
    iget-boolean v5, v4, Lac;->v:Z

    .line 1392
    .line 1393
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1394
    .line 1395
    .line 1396
    move-result v5

    .line 1397
    if-eqz v5, :cond_46

    .line 1398
    .line 1399
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1400
    .line 1401
    .line 1402
    :cond_46
    iget-boolean v5, v4, Lac;->t:Z

    .line 1403
    .line 1404
    if-eqz v5, :cond_47

    .line 1405
    .line 1406
    invoke-virtual {v4}, Lac;->as()Z

    .line 1407
    .line 1408
    .line 1409
    move-result v5

    .line 1410
    if-nez v5, :cond_47

    .line 1411
    .line 1412
    move v5, v0

    .line 1413
    goto :goto_11

    .line 1414
    :cond_47
    move v5, v2

    .line 1415
    :goto_11
    if-eqz v5, :cond_48

    .line 1416
    .line 1417
    iget-boolean v6, v4, Lac;->v:Z

    .line 1418
    .line 1419
    iget-object v6, p0, Lbg;->d:Lbh;

    .line 1420
    .line 1421
    iget-object v7, v4, Lac;->m:Ljava/lang/String;

    .line 1422
    .line 1423
    invoke-virtual {v6, v7, v12}, Lbh;->a(Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 1424
    .line 1425
    .line 1426
    goto :goto_12

    .line 1427
    :cond_48
    iget-object v6, p0, Lbg;->d:Lbh;

    .line 1428
    .line 1429
    iget-object v7, v6, Lbh;->d:Lbb;

    .line 1430
    .line 1431
    invoke-virtual {v7, v4}, Lbb;->e(Lac;)Z

    .line 1432
    .line 1433
    .line 1434
    move-result v7

    .line 1435
    if-eqz v7, :cond_50

    .line 1436
    .line 1437
    :goto_12
    iget-object v6, v4, Lac;->D:Lak;

    .line 1438
    .line 1439
    instance-of v7, v6, Lceo;

    .line 1440
    .line 1441
    if-eqz v7, :cond_49

    .line 1442
    .line 1443
    iget-object v6, p0, Lbg;->d:Lbh;

    .line 1444
    .line 1445
    iget-object v6, v6, Lbh;->d:Lbb;

    .line 1446
    .line 1447
    iget-boolean v6, v6, Lbb;->f:Z

    .line 1448
    .line 1449
    goto :goto_13

    .line 1450
    :cond_49
    iget-object v6, v6, Lak;->c:Landroid/content/Context;

    .line 1451
    .line 1452
    check-cast v6, Landroid/app/Activity;

    .line 1453
    .line 1454
    invoke-virtual {v6}, Landroid/app/Activity;->isChangingConfigurations()Z

    .line 1455
    .line 1456
    .line 1457
    move-result v6

    .line 1458
    xor-int/2addr v6, v0

    .line 1459
    :goto_13
    if-eqz v5, :cond_4a

    .line 1460
    .line 1461
    iget-boolean v5, v4, Lac;->v:Z

    .line 1462
    .line 1463
    goto :goto_14

    .line 1464
    :cond_4a
    if-eqz v6, :cond_4b

    .line 1465
    .line 1466
    :goto_14
    iget-object v5, p0, Lbg;->d:Lbh;

    .line 1467
    .line 1468
    iget-object v5, v5, Lbh;->d:Lbb;

    .line 1469
    .line 1470
    invoke-virtual {v5, v4, v2}, Lbb;->a(Lac;Z)V

    .line 1471
    .line 1472
    .line 1473
    :cond_4b
    iget-object v5, v4, Lac;->E:Laz;

    .line 1474
    .line 1475
    invoke-virtual {v5}, Laz;->u()V

    .line 1476
    .line 1477
    .line 1478
    iget-object v5, v4, Lac;->ag:La;

    .line 1479
    .line 1480
    new-instance v5, Lr;

    .line 1481
    .line 1482
    const/16 v6, 0x13

    .line 1483
    .line 1484
    invoke-direct {v5, v4, v6}, Lr;-><init>(Lac;I)V

    .line 1485
    .line 1486
    .line 1487
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1488
    .line 1489
    .line 1490
    iput v2, v4, Lac;->h:I

    .line 1491
    .line 1492
    iput-boolean v2, v4, Lac;->P:Z

    .line 1493
    .line 1494
    iput-boolean v2, v4, Lac;->X:Z

    .line 1495
    .line 1496
    new-instance v5, Lr;

    .line 1497
    .line 1498
    const/16 v6, 0x14

    .line 1499
    .line 1500
    invoke-direct {v5, v4, v6}, Lr;-><init>(Lac;I)V

    .line 1501
    .line 1502
    .line 1503
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1504
    .line 1505
    .line 1506
    iget-boolean v5, v4, Lac;->P:Z

    .line 1507
    .line 1508
    if-eqz v5, :cond_4f

    .line 1509
    .line 1510
    iget-object v3, p0, Lbg;->c:Ljcv;

    .line 1511
    .line 1512
    invoke-virtual {v3, v4, v2}, Ljcv;->s(Lac;Z)V

    .line 1513
    .line 1514
    .line 1515
    iget-object v3, p0, Lbg;->d:Lbh;

    .line 1516
    .line 1517
    invoke-virtual {v3}, Lbh;->e()Ljava/util/List;

    .line 1518
    .line 1519
    .line 1520
    move-result-object v5

    .line 1521
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1522
    .line 1523
    .line 1524
    move-result-object v5

    .line 1525
    :goto_15
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 1526
    .line 1527
    .line 1528
    move-result v6

    .line 1529
    if-eqz v6, :cond_4d

    .line 1530
    .line 1531
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1532
    .line 1533
    .line 1534
    move-result-object v6

    .line 1535
    check-cast v6, Lbg;

    .line 1536
    .line 1537
    if-eqz v6, :cond_4c

    .line 1538
    .line 1539
    iget-object v6, v6, Lbg;->a:Lac;

    .line 1540
    .line 1541
    iget-object v7, v4, Lac;->m:Ljava/lang/String;

    .line 1542
    .line 1543
    iget-object v8, v6, Lac;->p:Ljava/lang/String;

    .line 1544
    .line 1545
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1546
    .line 1547
    .line 1548
    move-result v7

    .line 1549
    if-eqz v7, :cond_4c

    .line 1550
    .line 1551
    iput-object v4, v6, Lac;->o:Lac;

    .line 1552
    .line 1553
    iput-object v12, v6, Lac;->p:Ljava/lang/String;

    .line 1554
    .line 1555
    :cond_4c
    goto :goto_15

    .line 1556
    :cond_4d
    iget-object v5, v4, Lac;->p:Ljava/lang/String;

    .line 1557
    .line 1558
    if-eqz v5, :cond_4e

    .line 1559
    .line 1560
    invoke-virtual {v3, v5}, Lbh;->b(Ljava/lang/String;)Lac;

    .line 1561
    .line 1562
    .line 1563
    move-result-object v5

    .line 1564
    iput-object v5, v4, Lac;->o:Lac;

    .line 1565
    .line 1566
    :cond_4e
    invoke-virtual {v3, p0}, Lbh;->k(Lbg;)V

    .line 1567
    .line 1568
    .line 1569
    goto/16 :goto_16

    .line 1570
    .line 1571
    :cond_4f
    new-instance v0, Lbs;

    .line 1572
    .line 1573
    const-string v1, " did not call through to super.onDestroy()"

    .line 1574
    .line 1575
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1576
    .line 1577
    .line 1578
    move-result-object v1

    .line 1579
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 1580
    .line 1581
    .line 1582
    throw v0

    .line 1583
    :cond_50
    iget-object v3, v4, Lac;->p:Ljava/lang/String;

    .line 1584
    .line 1585
    if-eqz v3, :cond_51

    .line 1586
    .line 1587
    invoke-virtual {v6, v3}, Lbh;->b(Ljava/lang/String;)Lac;

    .line 1588
    .line 1589
    .line 1590
    move-result-object v3

    .line 1591
    if-eqz v3, :cond_51

    .line 1592
    .line 1593
    iget-boolean v5, v3, Lac;->L:Z

    .line 1594
    .line 1595
    if-eqz v5, :cond_51

    .line 1596
    .line 1597
    iput-object v3, v4, Lac;->o:Lac;

    .line 1598
    .line 1599
    :cond_51
    iput v2, v4, Lac;->h:I

    .line 1600
    .line 1601
    goto :goto_16

    .line 1602
    :pswitch_f
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1603
    .line 1604
    .line 1605
    move-result v5

    .line 1606
    if-eqz v5, :cond_52

    .line 1607
    .line 1608
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1609
    .line 1610
    .line 1611
    :cond_52
    iput v8, v4, Lac;->h:I

    .line 1612
    .line 1613
    iput-boolean v2, v4, Lac;->P:Z

    .line 1614
    .line 1615
    iget-object v5, v4, Lac;->ag:La;

    .line 1616
    .line 1617
    new-instance v5, Lr;

    .line 1618
    .line 1619
    const/16 v6, 0xb

    .line 1620
    .line 1621
    invoke-direct {v5, v4, v6}, Lr;-><init>(Lac;I)V

    .line 1622
    .line 1623
    .line 1624
    invoke-static {v5}, La;->bl(Ljava/lang/Runnable;)V

    .line 1625
    .line 1626
    .line 1627
    iput-object v12, v4, Lac;->W:Landroid/view/LayoutInflater;

    .line 1628
    .line 1629
    iget-boolean v5, v4, Lac;->P:Z

    .line 1630
    .line 1631
    if-eqz v5, :cond_57

    .line 1632
    .line 1633
    iget-object v3, v4, Lac;->E:Laz;

    .line 1634
    .line 1635
    iget-boolean v5, v3, Laz;->x:Z

    .line 1636
    .line 1637
    if-nez v5, :cond_53

    .line 1638
    .line 1639
    invoke-virtual {v3}, Laz;->u()V

    .line 1640
    .line 1641
    .line 1642
    new-instance v3, Laz;

    .line 1643
    .line 1644
    invoke-direct {v3}, Laz;-><init>()V

    .line 1645
    .line 1646
    .line 1647
    iput-object v3, v4, Lac;->E:Laz;

    .line 1648
    .line 1649
    :cond_53
    iget-object v3, p0, Lbg;->c:Ljcv;

    .line 1650
    .line 1651
    invoke-virtual {v3, v4, v2}, Ljcv;->t(Lac;Z)V

    .line 1652
    .line 1653
    .line 1654
    iput v8, v4, Lac;->h:I

    .line 1655
    .line 1656
    iput-object v12, v4, Lac;->D:Lak;

    .line 1657
    .line 1658
    iget-object v3, v4, Lac;->af:Lliv;

    .line 1659
    .line 1660
    invoke-virtual {v3}, Lliv;->f()V

    .line 1661
    .line 1662
    .line 1663
    iput-object v12, v4, Lac;->F:Lac;

    .line 1664
    .line 1665
    iput-object v12, v4, Lac;->C:Laz;

    .line 1666
    .line 1667
    iget-boolean v3, v4, Lac;->t:Z

    .line 1668
    .line 1669
    if-eqz v3, :cond_54

    .line 1670
    .line 1671
    invoke-virtual {v4}, Lac;->as()Z

    .line 1672
    .line 1673
    .line 1674
    move-result v3

    .line 1675
    if-eqz v3, :cond_55

    .line 1676
    .line 1677
    :cond_54
    iget-object v3, p0, Lbg;->d:Lbh;

    .line 1678
    .line 1679
    iget-object v3, v3, Lbh;->d:Lbb;

    .line 1680
    .line 1681
    invoke-virtual {v3, v4}, Lbb;->e(Lac;)Z

    .line 1682
    .line 1683
    .line 1684
    move-result v3

    .line 1685
    if-eqz v3, :cond_58

    .line 1686
    .line 1687
    :cond_55
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1688
    .line 1689
    .line 1690
    move-result v3

    .line 1691
    if-eqz v3, :cond_56

    .line 1692
    .line 1693
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1694
    .line 1695
    .line 1696
    :cond_56
    invoke-virtual {v4}, Lac;->V()V

    .line 1697
    .line 1698
    .line 1699
    goto :goto_16

    .line 1700
    :cond_57
    new-instance v0, Lbs;

    .line 1701
    .line 1702
    const-string v1, " did not call through to super.onDetach()"

    .line 1703
    .line 1704
    invoke-static {v4, v3, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1705
    .line 1706
    .line 1707
    move-result-object v1

    .line 1708
    invoke-direct {v0, v1}, Lbs;-><init>(Ljava/lang/String;)V

    .line 1709
    .line 1710
    .line 1711
    throw v0

    .line 1712
    :cond_58
    :goto_16
    move v3, v0

    .line 1713
    goto/16 :goto_0

    .line 1714
    .line 1715
    :cond_59
    if-nez v3, :cond_5c

    .line 1716
    .line 1717
    if-ne v11, v8, :cond_5c

    .line 1718
    .line 1719
    iget-boolean v3, v4, Lac;->t:Z

    .line 1720
    .line 1721
    if-eqz v3, :cond_5c

    .line 1722
    .line 1723
    invoke-virtual {v4}, Lac;->as()Z

    .line 1724
    .line 1725
    .line 1726
    move-result v3

    .line 1727
    if-nez v3, :cond_5c

    .line 1728
    .line 1729
    iget-boolean v3, v4, Lac;->v:Z

    .line 1730
    .line 1731
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1732
    .line 1733
    .line 1734
    move-result v3

    .line 1735
    if-eqz v3, :cond_5a

    .line 1736
    .line 1737
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1738
    .line 1739
    .line 1740
    :cond_5a
    iget-object v3, p0, Lbg;->d:Lbh;

    .line 1741
    .line 1742
    iget-object v5, v3, Lbh;->d:Lbb;

    .line 1743
    .line 1744
    invoke-virtual {v5, v4, v0}, Lbb;->a(Lac;Z)V

    .line 1745
    .line 1746
    .line 1747
    invoke-virtual {v3, p0}, Lbh;->k(Lbg;)V

    .line 1748
    .line 1749
    .line 1750
    invoke-static {v10}, Laz;->Z(I)Z

    .line 1751
    .line 1752
    .line 1753
    move-result v3

    .line 1754
    if-eqz v3, :cond_5b

    .line 1755
    .line 1756
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1757
    .line 1758
    .line 1759
    :cond_5b
    invoke-virtual {v4}, Lac;->V()V

    .line 1760
    .line 1761
    .line 1762
    :cond_5c
    iget-boolean v3, v4, Lac;->V:Z

    .line 1763
    .line 1764
    if-eqz v3, :cond_62

    .line 1765
    .line 1766
    iget-object v3, v4, Lac;->R:Landroid/view/View;

    .line 1767
    .line 1768
    if-eqz v3, :cond_60

    .line 1769
    .line 1770
    iget-object v3, v4, Lac;->Q:Landroid/view/ViewGroup;

    .line 1771
    .line 1772
    if-eqz v3, :cond_60

    .line 1773
    .line 1774
    invoke-virtual {v4}, Lac;->G()Laz;

    .line 1775
    .line 1776
    .line 1777
    move-result-object v5

    .line 1778
    invoke-static {v3, v5}, Lbr;->c(Landroid/view/ViewGroup;Laz;)Lbr;

    .line 1779
    .line 1780
    .line 1781
    move-result-object v3

    .line 1782
    iget-boolean v5, v4, Lac;->J:Z

    .line 1783
    .line 1784
    if-eqz v5, :cond_5e

    .line 1785
    .line 1786
    invoke-static {v1}, Laz;->Z(I)Z

    .line 1787
    .line 1788
    .line 1789
    move-result v1

    .line 1790
    if-eqz v1, :cond_5d

    .line 1791
    .line 1792
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1793
    .line 1794
    .line 1795
    :cond_5d
    invoke-virtual {v3, v10, v0, p0}, Lbr;->i(IILbg;)V

    .line 1796
    .line 1797
    .line 1798
    goto :goto_17

    .line 1799
    :cond_5e
    invoke-static {v1}, Laz;->Z(I)Z

    .line 1800
    .line 1801
    .line 1802
    move-result v5

    .line 1803
    if-eqz v5, :cond_5f

    .line 1804
    .line 1805
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1806
    .line 1807
    .line 1808
    :cond_5f
    invoke-virtual {v3, v1, v0, p0}, Lbr;->i(IILbg;)V

    .line 1809
    .line 1810
    .line 1811
    :cond_60
    :goto_17
    iget-object v1, v4, Lac;->C:Laz;

    .line 1812
    .line 1813
    if-eqz v1, :cond_61

    .line 1814
    .line 1815
    iget-boolean v3, v4, Lac;->s:Z

    .line 1816
    .line 1817
    if-eqz v3, :cond_61

    .line 1818
    .line 1819
    invoke-static {v4}, Laz;->af(Lac;)Z

    .line 1820
    .line 1821
    .line 1822
    move-result v3

    .line 1823
    if-eqz v3, :cond_61

    .line 1824
    .line 1825
    iput-boolean v0, v1, Laz;->u:Z

    .line 1826
    .line 1827
    :cond_61
    iput-boolean v2, v4, Lac;->V:Z

    .line 1828
    .line 1829
    iget-boolean v0, v4, Lac;->J:Z

    .line 1830
    .line 1831
    iget-object v0, v4, Lac;->E:Laz;

    .line 1832
    .line 1833
    invoke-virtual {v0}, Laz;->x()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 1834
    .line 1835
    .line 1836
    :cond_62
    iput-boolean v2, p0, Lbg;->e:Z

    .line 1837
    .line 1838
    :cond_63
    return-void

    .line 1839
    :catchall_0
    move-exception v0

    .line 1840
    iput-boolean v2, p0, Lbg;->e:Z

    .line 1841
    .line 1842
    throw v0

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    :pswitch_data_1
    .packed-switch -0x1
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
    .end packed-switch
.end method

.method final e(Ljava/lang/ClassLoader;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lbg;->a:Lac;

    .line 2
    .line 3
    iget-object v1, v0, Lac;->i:Landroid/os/Bundle;

    .line 4
    .line 5
    if-eqz v1, :cond_3

    .line 6
    .line 7
    invoke-virtual {v1, p1}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 8
    .line 9
    .line 10
    iget-object p1, v0, Lac;->i:Landroid/os/Bundle;

    .line 11
    .line 12
    const-string v1, "savedInstanceState"

    .line 13
    .line 14
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    iget-object p1, v0, Lac;->i:Landroid/os/Bundle;

    .line 21
    .line 22
    new-instance v2, Landroid/os/Bundle;

    .line 23
    .line 24
    invoke-direct {v2}, Landroid/os/Bundle;-><init>()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1, v1, v2}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    :try_start_0
    iget-object p1, v0, Lac;->i:Landroid/os/Bundle;

    .line 31
    .line 32
    const-string v1, "viewState"

    .line 33
    .line 34
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getSparseParcelableArray(Ljava/lang/String;)Landroid/util/SparseArray;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iput-object p1, v0, Lac;->j:Landroid/util/SparseArray;
    :try_end_0
    .catch Landroid/os/BadParcelableException; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    .line 40
    iget-object p0, p0, Lbg;->a:Lac;

    .line 41
    .line 42
    iget-object p1, p0, Lac;->i:Landroid/os/Bundle;

    .line 43
    .line 44
    const-string v0, "viewRegistryState"

    .line 45
    .line 46
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    iput-object p1, p0, Lac;->k:Landroid/os/Bundle;

    .line 51
    .line 52
    iget-object p1, p0, Lac;->i:Landroid/os/Bundle;

    .line 53
    .line 54
    const-string v0, "state"

    .line 55
    .line 56
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Lbf;

    .line 61
    .line 62
    if-eqz p1, :cond_2

    .line 63
    .line 64
    iget-object v0, p1, Lbf;->m:Ljava/lang/String;

    .line 65
    .line 66
    iput-object v0, p0, Lac;->p:Ljava/lang/String;

    .line 67
    .line 68
    iget v0, p1, Lbf;->n:I

    .line 69
    .line 70
    iput v0, p0, Lac;->q:I

    .line 71
    .line 72
    iget-object v0, p0, Lac;->l:Ljava/lang/Boolean;

    .line 73
    .line 74
    if-eqz v0, :cond_1

    .line 75
    .line 76
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    iput-boolean p1, p0, Lac;->T:Z

    .line 81
    .line 82
    const/4 p1, 0x0

    .line 83
    iput-object p1, p0, Lac;->l:Ljava/lang/Boolean;

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_1
    iget-boolean p1, p1, Lbf;->o:Z

    .line 87
    .line 88
    iput-boolean p1, p0, Lac;->T:Z

    .line 89
    .line 90
    :cond_2
    :goto_0
    iget-boolean p1, p0, Lac;->T:Z

    .line 91
    .line 92
    if-nez p1, :cond_3

    .line 93
    .line 94
    const/4 p1, 0x1

    .line 95
    iput-boolean p1, p0, Lac;->S:Z

    .line 96
    .line 97
    :cond_3
    return-void

    .line 98
    :catch_0
    move-exception p1

    .line 99
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 100
    .line 101
    iget-object p0, p0, Lbg;->a:Lac;

    .line 102
    .line 103
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    const-string v1, "Failed to restore view hierarchy state for fragment "

    .line 111
    .line 112
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    invoke-direct {v0, p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 117
    .line 118
    .line 119
    throw v0
.end method

.method final f()V
    .locals 2

    .line 1
    iget-object p0, p0, Lbg;->a:Lac;

    .line 2
    .line 3
    iget-object v0, p0, Lac;->R:Landroid/view/View;

    .line 4
    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    invoke-static {v0}, Laz;->Z(I)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lac;->R:Landroid/view/View;

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    :cond_0
    new-instance v0, Landroid/util/SparseArray;

    .line 23
    .line 24
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 25
    .line 26
    .line 27
    iget-object v1, p0, Lac;->R:Landroid/view/View;

    .line 28
    .line 29
    invoke-virtual {v1, v0}, Landroid/view/View;->saveHierarchyState(Landroid/util/SparseArray;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-lez v1, :cond_1

    .line 37
    .line 38
    iput-object v0, p0, Lac;->j:Landroid/util/SparseArray;

    .line 39
    .line 40
    :cond_1
    new-instance v0, Landroid/os/Bundle;

    .line 41
    .line 42
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 43
    .line 44
    .line 45
    iget-object v1, p0, Lac;->aa:Lbm;

    .line 46
    .line 47
    iget-object v1, v1, Lbm;->b:Llut;

    .line 48
    .line 49
    invoke-virtual {v1, v0}, Llut;->Q(Landroid/os/Bundle;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0}, Landroid/os/Bundle;->isEmpty()Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-nez v1, :cond_2

    .line 57
    .line 58
    iput-object v0, p0, Lac;->k:Landroid/os/Bundle;

    .line 59
    .line 60
    :cond_2
    return-void
.end method
