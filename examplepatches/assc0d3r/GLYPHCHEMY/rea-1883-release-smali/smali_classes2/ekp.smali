.class public final Lekp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static j:Ljava/util/HashSet;


# instance fields
.field public final a:Landroid/graphics/Canvas;

.field public final b:Leid;

.field public c:Leig;

.field public d:Leig;

.field public e:Leke;

.field public f:Lekl;

.field public g:Ljava/util/Stack;

.field public h:Ljava/util/Stack;

.field public i:Ljava/util/Stack;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method protected constructor <init>(Landroid/graphics/Canvas;Leid;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 5
    .line 6
    iput-object p2, p0, Lekp;->b:Leid;

    .line 7
    .line 8
    return-void
.end method

.method private final A(Leik;Ljava/lang/String;)V
    .locals 4

    .line 1
    iget-object v0, p1, Leik;->t:Leke;

    .line 2
    .line 3
    invoke-virtual {v0, p2}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-array p0, v1, [Ljava/lang/Object;

    .line 12
    .line 13
    aput-object p2, p0, v2

    .line 14
    .line 15
    const-string p1, "Gradient reference \'%s\' not found"

    .line 16
    .line 17
    invoke-static {p1, p0}, Lekp;->h(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :cond_0
    instance-of v3, v0, Leik;

    .line 22
    .line 23
    if-nez v3, :cond_1

    .line 24
    .line 25
    new-array p0, v2, [Ljava/lang/Object;

    .line 26
    .line 27
    const-string p1, "Gradient href attributes must point to other gradient elements"

    .line 28
    .line 29
    invoke-static {p1, p0}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :cond_1
    if-ne v0, p1, :cond_2

    .line 34
    .line 35
    new-array p0, v1, [Ljava/lang/Object;

    .line 36
    .line 37
    aput-object p2, p0, v2

    .line 38
    .line 39
    const-string p1, "Circular reference in gradient href attribute \'%s\'"

    .line 40
    .line 41
    invoke-static {p1, p0}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :cond_2
    move-object p2, v0

    .line 46
    check-cast p2, Leik;

    .line 47
    .line 48
    iget-object v1, p1, Leik;->b:Ljava/lang/Boolean;

    .line 49
    .line 50
    if-nez v1, :cond_3

    .line 51
    .line 52
    iget-object v1, p2, Leik;->b:Ljava/lang/Boolean;

    .line 53
    .line 54
    iput-object v1, p1, Leik;->b:Ljava/lang/Boolean;

    .line 55
    .line 56
    :cond_3
    iget-object v1, p1, Leik;->c:Landroid/graphics/Matrix;

    .line 57
    .line 58
    if-nez v1, :cond_4

    .line 59
    .line 60
    iget-object v1, p2, Leik;->c:Landroid/graphics/Matrix;

    .line 61
    .line 62
    iput-object v1, p1, Leik;->c:Landroid/graphics/Matrix;

    .line 63
    .line 64
    :cond_4
    iget v1, p1, Leik;->e:I

    .line 65
    .line 66
    if-nez v1, :cond_5

    .line 67
    .line 68
    iget v1, p2, Leik;->e:I

    .line 69
    .line 70
    iput v1, p1, Leik;->e:I

    .line 71
    .line 72
    :cond_5
    iget-object v1, p1, Leik;->a:Ljava/util/List;

    .line 73
    .line 74
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    if-eqz v1, :cond_6

    .line 79
    .line 80
    iget-object v1, p2, Leik;->a:Ljava/util/List;

    .line 81
    .line 82
    iput-object v1, p1, Leik;->a:Ljava/util/List;

    .line 83
    .line 84
    :cond_6
    :try_start_0
    instance-of v1, p1, Lejm;

    .line 85
    .line 86
    if-eqz v1, :cond_a

    .line 87
    .line 88
    move-object v1, p1

    .line 89
    check-cast v1, Lejm;

    .line 90
    .line 91
    check-cast v0, Lejm;

    .line 92
    .line 93
    iget-object v2, v1, Lejm;->f:Leip;

    .line 94
    .line 95
    if-nez v2, :cond_7

    .line 96
    .line 97
    iget-object v2, v0, Lejm;->f:Leip;

    .line 98
    .line 99
    iput-object v2, v1, Lejm;->f:Leip;

    .line 100
    .line 101
    :cond_7
    iget-object v2, v1, Lejm;->g:Leip;

    .line 102
    .line 103
    if-nez v2, :cond_8

    .line 104
    .line 105
    iget-object v2, v0, Lejm;->g:Leip;

    .line 106
    .line 107
    iput-object v2, v1, Lejm;->g:Leip;

    .line 108
    .line 109
    :cond_8
    iget-object v2, v1, Lejm;->h:Leip;

    .line 110
    .line 111
    if-nez v2, :cond_9

    .line 112
    .line 113
    iget-object v2, v0, Lejm;->h:Leip;

    .line 114
    .line 115
    iput-object v2, v1, Lejm;->h:Leip;

    .line 116
    .line 117
    :cond_9
    iget-object v2, v1, Lejm;->i:Leip;

    .line 118
    .line 119
    if-nez v2, :cond_f

    .line 120
    .line 121
    iget-object v0, v0, Lejm;->i:Leip;

    .line 122
    .line 123
    iput-object v0, v1, Lejm;->i:Leip;

    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_a
    move-object v1, p1

    .line 127
    check-cast v1, Lejq;

    .line 128
    .line 129
    check-cast v0, Lejq;

    .line 130
    .line 131
    iget-object v2, v1, Lejq;->f:Leip;

    .line 132
    .line 133
    if-nez v2, :cond_b

    .line 134
    .line 135
    iget-object v2, v0, Lejq;->f:Leip;

    .line 136
    .line 137
    iput-object v2, v1, Lejq;->f:Leip;

    .line 138
    .line 139
    :cond_b
    iget-object v2, v1, Lejq;->g:Leip;

    .line 140
    .line 141
    if-nez v2, :cond_c

    .line 142
    .line 143
    iget-object v2, v0, Lejq;->g:Leip;

    .line 144
    .line 145
    iput-object v2, v1, Lejq;->g:Leip;

    .line 146
    .line 147
    :cond_c
    iget-object v2, v1, Lejq;->h:Leip;

    .line 148
    .line 149
    if-nez v2, :cond_d

    .line 150
    .line 151
    iget-object v2, v0, Lejq;->h:Leip;

    .line 152
    .line 153
    iput-object v2, v1, Lejq;->h:Leip;

    .line 154
    .line 155
    :cond_d
    iget-object v2, v1, Lejq;->i:Leip;

    .line 156
    .line 157
    if-nez v2, :cond_e

    .line 158
    .line 159
    iget-object v2, v0, Lejq;->i:Leip;

    .line 160
    .line 161
    iput-object v2, v1, Lejq;->i:Leip;

    .line 162
    .line 163
    :cond_e
    iget-object v2, v1, Lejq;->j:Leip;

    .line 164
    .line 165
    if-nez v2, :cond_f

    .line 166
    .line 167
    iget-object v0, v0, Lejq;->j:Leip;

    .line 168
    .line 169
    iput-object v0, v1, Lejq;->j:Leip;
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 170
    .line 171
    :catch_0
    :cond_f
    :goto_0
    iget-object p2, p2, Leik;->d:Ljava/lang/String;

    .line 172
    .line 173
    if-eqz p2, :cond_10

    .line 174
    .line 175
    invoke-direct {p0, p1, p2}, Lekp;->A(Leik;Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    :cond_10
    return-void
.end method

.method private final B(Leiy;Ljava/lang/String;)V
    .locals 4

    .line 1
    iget-object v0, p1, Leiy;->t:Leke;

    .line 2
    .line 3
    invoke-virtual {v0, p2}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-array p0, v1, [Ljava/lang/Object;

    .line 12
    .line 13
    aput-object p2, p0, v2

    .line 14
    .line 15
    const-string p1, "Pattern reference \'%s\' not found"

    .line 16
    .line 17
    invoke-static {p1, p0}, Lekp;->h(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    instance-of v3, v0, Leiy;

    .line 22
    .line 23
    if-nez v3, :cond_1

    .line 24
    .line 25
    new-array p0, v2, [Ljava/lang/Object;

    .line 26
    .line 27
    const-string p1, "Pattern href attributes must point to other pattern elements"

    .line 28
    .line 29
    invoke-static {p1, p0}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    if-ne v0, p1, :cond_2

    .line 34
    .line 35
    new-array p0, v1, [Ljava/lang/Object;

    .line 36
    .line 37
    aput-object p2, p0, v2

    .line 38
    .line 39
    const-string p1, "Circular reference in pattern href attribute \'%s\'"

    .line 40
    .line 41
    invoke-static {p1, p0}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_2
    check-cast v0, Leiy;

    .line 46
    .line 47
    iget-object p2, p1, Leiy;->a:Ljava/lang/Boolean;

    .line 48
    .line 49
    if-nez p2, :cond_3

    .line 50
    .line 51
    iget-object p2, v0, Leiy;->a:Ljava/lang/Boolean;

    .line 52
    .line 53
    iput-object p2, p1, Leiy;->a:Ljava/lang/Boolean;

    .line 54
    .line 55
    :cond_3
    iget-object p2, p1, Leiy;->b:Ljava/lang/Boolean;

    .line 56
    .line 57
    if-nez p2, :cond_4

    .line 58
    .line 59
    iget-object p2, v0, Leiy;->b:Ljava/lang/Boolean;

    .line 60
    .line 61
    iput-object p2, p1, Leiy;->b:Ljava/lang/Boolean;

    .line 62
    .line 63
    :cond_4
    iget-object p2, p1, Leiy;->c:Landroid/graphics/Matrix;

    .line 64
    .line 65
    if-nez p2, :cond_5

    .line 66
    .line 67
    iget-object p2, v0, Leiy;->c:Landroid/graphics/Matrix;

    .line 68
    .line 69
    iput-object p2, p1, Leiy;->c:Landroid/graphics/Matrix;

    .line 70
    .line 71
    :cond_5
    iget-object p2, p1, Leiy;->d:Leip;

    .line 72
    .line 73
    if-nez p2, :cond_6

    .line 74
    .line 75
    iget-object p2, v0, Leiy;->d:Leip;

    .line 76
    .line 77
    iput-object p2, p1, Leiy;->d:Leip;

    .line 78
    .line 79
    :cond_6
    iget-object p2, p1, Leiy;->e:Leip;

    .line 80
    .line 81
    if-nez p2, :cond_7

    .line 82
    .line 83
    iget-object p2, v0, Leiy;->e:Leip;

    .line 84
    .line 85
    iput-object p2, p1, Leiy;->e:Leip;

    .line 86
    .line 87
    :cond_7
    iget-object p2, p1, Leiy;->f:Leip;

    .line 88
    .line 89
    if-nez p2, :cond_8

    .line 90
    .line 91
    iget-object p2, v0, Leiy;->f:Leip;

    .line 92
    .line 93
    iput-object p2, p1, Leiy;->f:Leip;

    .line 94
    .line 95
    :cond_8
    iget-object p2, p1, Leiy;->g:Leip;

    .line 96
    .line 97
    if-nez p2, :cond_9

    .line 98
    .line 99
    iget-object p2, v0, Leiy;->g:Leip;

    .line 100
    .line 101
    iput-object p2, p1, Leiy;->g:Leip;

    .line 102
    .line 103
    :cond_9
    iget-object p2, p1, Leiy;->i:Ljava/util/List;

    .line 104
    .line 105
    invoke-interface {p2}, Ljava/util/List;->isEmpty()Z

    .line 106
    .line 107
    .line 108
    move-result p2

    .line 109
    if-eqz p2, :cond_a

    .line 110
    .line 111
    iget-object p2, v0, Leiy;->i:Ljava/util/List;

    .line 112
    .line 113
    iput-object p2, p1, Leiy;->i:Ljava/util/List;

    .line 114
    .line 115
    :cond_a
    iget-object p2, p1, Leiy;->w:Leid;

    .line 116
    .line 117
    if-nez p2, :cond_b

    .line 118
    .line 119
    iget-object p2, v0, Leiy;->w:Leid;

    .line 120
    .line 121
    iput-object p2, p1, Leiy;->w:Leid;

    .line 122
    .line 123
    :cond_b
    iget-object p2, p1, Leiy;->v:Leib;

    .line 124
    .line 125
    if-nez p2, :cond_c

    .line 126
    .line 127
    iget-object p2, v0, Leiy;->v:Leib;

    .line 128
    .line 129
    iput-object p2, p1, Leiy;->v:Leib;

    .line 130
    .line 131
    :cond_c
    iget-object p2, v0, Leiy;->h:Ljava/lang/String;

    .line 132
    .line 133
    if-eqz p2, :cond_d

    .line 134
    .line 135
    invoke-direct {p0, p1, p2}, Lekp;->B(Leiy;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    :cond_d
    :goto_0
    return-void
.end method

.method private static declared-synchronized C()V
    .locals 3

    .line 1
    const-class v0, Lekp;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    new-instance v1, Ljava/util/HashSet;

    .line 5
    .line 6
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    sput-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 10
    .line 11
    const-string v2, "Structure"

    .line 12
    .line 13
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 17
    .line 18
    const-string v2, "BasicStructure"

    .line 19
    .line 20
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 24
    .line 25
    const-string v2, "ConditionalProcessing"

    .line 26
    .line 27
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 31
    .line 32
    const-string v2, "Image"

    .line 33
    .line 34
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 38
    .line 39
    const-string v2, "Style"

    .line 40
    .line 41
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 45
    .line 46
    const-string v2, "ViewportAttribute"

    .line 47
    .line 48
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 52
    .line 53
    const-string v2, "Shape"

    .line 54
    .line 55
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 59
    .line 60
    const-string v2, "BasicText"

    .line 61
    .line 62
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 66
    .line 67
    const-string v2, "PaintAttribute"

    .line 68
    .line 69
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 73
    .line 74
    const-string v2, "BasicPaintAttribute"

    .line 75
    .line 76
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 80
    .line 81
    const-string v2, "OpacityAttribute"

    .line 82
    .line 83
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 87
    .line 88
    const-string v2, "BasicGraphicsAttribute"

    .line 89
    .line 90
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 94
    .line 95
    const-string v2, "Marker"

    .line 96
    .line 97
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 101
    .line 102
    const-string v2, "Gradient"

    .line 103
    .line 104
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 108
    .line 109
    const-string v2, "Pattern"

    .line 110
    .line 111
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 115
    .line 116
    const-string v2, "Clip"

    .line 117
    .line 118
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 122
    .line 123
    const-string v2, "BasicClip"

    .line 124
    .line 125
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 129
    .line 130
    const-string v2, "Mask"

    .line 131
    .line 132
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    sget-object v1, Lekp;->j:Ljava/util/HashSet;

    .line 136
    .line 137
    const-string v2, "View"

    .line 138
    .line 139
    invoke-virtual {v1, v2}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 140
    .line 141
    .line 142
    monitor-exit v0

    .line 143
    return-void

    .line 144
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 145
    throw v1

    .line 146
    :catchall_0
    move-exception v1

    .line 147
    goto :goto_0
.end method

.method private final D()V
    .locals 1

    .line 1
    iget-object v0, p0, Lekp;->h:Ljava/util/Stack;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/Stack;->pop()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lekp;->i:Ljava/util/Stack;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljava/util/Stack;->pop()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method private final E(Lejj;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lekp;->h:Ljava/util/Stack;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/util/Stack;->push(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Lekp;->i:Ljava/util/Stack;

    .line 7
    .line 8
    iget-object p0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 9
    .line 10
    invoke-virtual {p0}, Landroid/graphics/Canvas;->getMatrix()Landroid/graphics/Matrix;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {p1, p0}, Ljava/util/Stack;->push(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method private final F(Lejn;)V
    .locals 10

    .line 1
    instance-of v0, p1, Leit;

    .line 2
    .line 3
    if-nez v0, :cond_56

    .line 4
    .line 5
    invoke-direct {p0}, Lekp;->M()V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lekp;->d(Lejn;)V

    .line 9
    .line 10
    .line 11
    instance-of v0, p1, Lejf;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    check-cast p1, Lejf;

    .line 16
    .line 17
    iget-object v0, p1, Lejf;->c:Leip;

    .line 18
    .line 19
    iget-object v1, p1, Lejf;->d:Leip;

    .line 20
    .line 21
    invoke-direct {p0, p1, v0, v1}, Lekp;->G(Lejf;Leip;Leip;)V

    .line 22
    .line 23
    .line 24
    goto/16 :goto_f

    .line 25
    .line 26
    :cond_0
    instance-of v0, p1, Lekc;

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    const/4 v2, 0x0

    .line 30
    const/4 v3, 0x0

    .line 31
    if-eqz v0, :cond_13

    .line 32
    .line 33
    check-cast p1, Lekc;

    .line 34
    .line 35
    iget-object v0, p1, Lekc;->e:Leip;

    .line 36
    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    invoke-virtual {v0}, Leip;->f()Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-nez v0, :cond_55

    .line 44
    .line 45
    :cond_1
    iget-object v0, p1, Lekc;->f:Leip;

    .line 46
    .line 47
    if-eqz v0, :cond_2

    .line 48
    .line 49
    invoke-virtual {v0}, Leip;->f()Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-nez v0, :cond_55

    .line 54
    .line 55
    :cond_2
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 56
    .line 57
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 58
    .line 59
    .line 60
    invoke-direct {p0}, Lekp;->Q()Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_55

    .line 65
    .line 66
    iget-object v0, p1, Lekc;->t:Leke;

    .line 67
    .line 68
    iget-object v4, p1, Lekc;->a:Ljava/lang/String;

    .line 69
    .line 70
    invoke-virtual {v0, v4}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    if-nez v0, :cond_3

    .line 75
    .line 76
    iget-object p1, p1, Lekc;->a:Ljava/lang/String;

    .line 77
    .line 78
    new-array v0, v1, [Ljava/lang/Object;

    .line 79
    .line 80
    aput-object p1, v0, v2

    .line 81
    .line 82
    const-string p1, "Use reference \'%s\' not found"

    .line 83
    .line 84
    invoke-static {p1, v0}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    goto/16 :goto_f

    .line 88
    .line 89
    :cond_3
    iget-object v2, p1, Lekc;->b:Landroid/graphics/Matrix;

    .line 90
    .line 91
    if-eqz v2, :cond_4

    .line 92
    .line 93
    iget-object v4, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 94
    .line 95
    invoke-virtual {v4, v2}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 96
    .line 97
    .line 98
    :cond_4
    new-instance v2, Landroid/graphics/Matrix;

    .line 99
    .line 100
    invoke-direct {v2}, Landroid/graphics/Matrix;-><init>()V

    .line 101
    .line 102
    .line 103
    iget-object v4, p1, Lekc;->c:Leip;

    .line 104
    .line 105
    if-eqz v4, :cond_5

    .line 106
    .line 107
    invoke-virtual {v4, p0}, Leip;->c(Lekp;)F

    .line 108
    .line 109
    .line 110
    move-result v4

    .line 111
    goto :goto_0

    .line 112
    :cond_5
    move v4, v3

    .line 113
    :goto_0
    iget-object v5, p1, Lekc;->d:Leip;

    .line 114
    .line 115
    if-eqz v5, :cond_6

    .line 116
    .line 117
    invoke-virtual {v5, p0}, Leip;->d(Lekp;)F

    .line 118
    .line 119
    .line 120
    move-result v5

    .line 121
    goto :goto_1

    .line 122
    :cond_6
    move v5, v3

    .line 123
    :goto_1
    invoke-virtual {v2, v4, v5}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 124
    .line 125
    .line 126
    iget-object v4, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 127
    .line 128
    invoke-virtual {v4, v2}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 129
    .line 130
    .line 131
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 132
    .line 133
    .line 134
    invoke-direct {p0}, Lekp;->R()Z

    .line 135
    .line 136
    .line 137
    move-result v2

    .line 138
    invoke-direct {p0, p1}, Lekp;->E(Lejj;)V

    .line 139
    .line 140
    .line 141
    instance-of v5, v0, Lejf;

    .line 142
    .line 143
    if-eqz v5, :cond_9

    .line 144
    .line 145
    invoke-direct {p0}, Lekp;->M()V

    .line 146
    .line 147
    .line 148
    check-cast v0, Lejf;

    .line 149
    .line 150
    iget-object v1, p1, Lekc;->e:Leip;

    .line 151
    .line 152
    if-nez v1, :cond_7

    .line 153
    .line 154
    iget-object v1, v0, Lejf;->c:Leip;

    .line 155
    .line 156
    :cond_7
    iget-object v3, p1, Lekc;->f:Leip;

    .line 157
    .line 158
    if-nez v3, :cond_8

    .line 159
    .line 160
    iget-object v3, v0, Lejf;->d:Leip;

    .line 161
    .line 162
    :cond_8
    invoke-direct {p0, v0, v1, v3}, Lekp;->G(Lejf;Leip;Leip;)V

    .line 163
    .line 164
    .line 165
    invoke-direct {p0}, Lekp;->L()V

    .line 166
    .line 167
    .line 168
    goto/16 :goto_2

    .line 169
    .line 170
    :cond_9
    instance-of v5, v0, Lejt;

    .line 171
    .line 172
    if-eqz v5, :cond_11

    .line 173
    .line 174
    iget-object v5, p1, Lekc;->e:Leip;

    .line 175
    .line 176
    const/16 v6, 0x9

    .line 177
    .line 178
    const/high16 v7, 0x42c80000    # 100.0f

    .line 179
    .line 180
    if-nez v5, :cond_a

    .line 181
    .line 182
    new-instance v5, Leip;

    .line 183
    .line 184
    invoke-direct {v5, v7, v6}, Leip;-><init>(FI)V

    .line 185
    .line 186
    .line 187
    :cond_a
    iget-object v8, p1, Lekc;->f:Leip;

    .line 188
    .line 189
    if-nez v8, :cond_b

    .line 190
    .line 191
    new-instance v8, Leip;

    .line 192
    .line 193
    invoke-direct {v8, v7, v6}, Leip;-><init>(FI)V

    .line 194
    .line 195
    .line 196
    :cond_b
    invoke-direct {p0}, Lekp;->M()V

    .line 197
    .line 198
    .line 199
    check-cast v0, Lejt;

    .line 200
    .line 201
    invoke-virtual {v5}, Leip;->f()Z

    .line 202
    .line 203
    .line 204
    move-result v6

    .line 205
    if-nez v6, :cond_10

    .line 206
    .line 207
    invoke-virtual {v8}, Leip;->f()Z

    .line 208
    .line 209
    .line 210
    move-result v6

    .line 211
    if-nez v6, :cond_10

    .line 212
    .line 213
    iget-object v6, v0, Lejt;->v:Leib;

    .line 214
    .line 215
    if-nez v6, :cond_c

    .line 216
    .line 217
    sget-object v6, Leib;->b:Leib;

    .line 218
    .line 219
    :cond_c
    iget-object v7, p0, Lekp;->f:Lekl;

    .line 220
    .line 221
    invoke-direct {p0, v7, v0}, Lekp;->O(Lekl;Lejl;)V

    .line 222
    .line 223
    .line 224
    invoke-virtual {v5, p0}, Leip;->c(Lekp;)F

    .line 225
    .line 226
    .line 227
    move-result v5

    .line 228
    invoke-virtual {v8, p0}, Leip;->c(Lekp;)F

    .line 229
    .line 230
    .line 231
    move-result v7

    .line 232
    iget-object v8, p0, Lekp;->f:Lekl;

    .line 233
    .line 234
    new-instance v9, Leid;

    .line 235
    .line 236
    invoke-direct {v9, v3, v3, v5, v7}, Leid;-><init>(FFFF)V

    .line 237
    .line 238
    .line 239
    iput-object v9, v8, Lekl;->f:Leid;

    .line 240
    .line 241
    iget-object v3, v8, Lekl;->a:Leje;

    .line 242
    .line 243
    iget-object v3, v3, Leje;->o:Ljava/lang/Boolean;

    .line 244
    .line 245
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 246
    .line 247
    .line 248
    move-result v3

    .line 249
    if-nez v3, :cond_d

    .line 250
    .line 251
    iget-object v3, p0, Lekp;->f:Lekl;

    .line 252
    .line 253
    iget-object v3, v3, Lekl;->f:Leid;

    .line 254
    .line 255
    iget v5, v3, Leid;->a:F

    .line 256
    .line 257
    iget v7, v3, Leid;->b:F

    .line 258
    .line 259
    iget v8, v3, Leid;->c:F

    .line 260
    .line 261
    iget v3, v3, Leid;->d:F

    .line 262
    .line 263
    invoke-direct {p0, v5, v7, v8, v3}, Lekp;->K(FFFF)V

    .line 264
    .line 265
    .line 266
    :cond_d
    iget-object v3, v0, Lejt;->w:Leid;

    .line 267
    .line 268
    if-eqz v3, :cond_e

    .line 269
    .line 270
    iget-object v5, p0, Lekp;->f:Lekl;

    .line 271
    .line 272
    iget-object v5, v5, Lekl;->f:Leid;

    .line 273
    .line 274
    invoke-static {v5, v3, v6}, Lekp;->U(Leid;Leid;Leib;)Landroid/graphics/Matrix;

    .line 275
    .line 276
    .line 277
    move-result-object v3

    .line 278
    invoke-virtual {v4, v3}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 279
    .line 280
    .line 281
    iget-object v3, p0, Lekp;->f:Lekl;

    .line 282
    .line 283
    iget-object v4, v0, Lejt;->w:Leid;

    .line 284
    .line 285
    iput-object v4, v3, Lekl;->g:Leid;

    .line 286
    .line 287
    :cond_e
    invoke-direct {p0}, Lekp;->R()Z

    .line 288
    .line 289
    .line 290
    move-result v3

    .line 291
    invoke-direct {p0, v0, v1}, Lekp;->H(Lejj;Z)V

    .line 292
    .line 293
    .line 294
    if-eqz v3, :cond_f

    .line 295
    .line 296
    invoke-direct {p0}, Lekp;->Z()V

    .line 297
    .line 298
    .line 299
    :cond_f
    invoke-direct {p0, v0}, Lekp;->N(Lejk;)V

    .line 300
    .line 301
    .line 302
    :cond_10
    invoke-direct {p0}, Lekp;->L()V

    .line 303
    .line 304
    .line 305
    goto :goto_2

    .line 306
    :cond_11
    invoke-direct {p0, v0}, Lekp;->F(Lejn;)V

    .line 307
    .line 308
    .line 309
    :goto_2
    invoke-direct {p0}, Lekp;->D()V

    .line 310
    .line 311
    .line 312
    if-eqz v2, :cond_12

    .line 313
    .line 314
    invoke-direct {p0}, Lekp;->Z()V

    .line 315
    .line 316
    .line 317
    :cond_12
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 318
    .line 319
    .line 320
    goto/16 :goto_f

    .line 321
    .line 322
    :cond_13
    instance-of v0, p1, Lejs;

    .line 323
    .line 324
    if-eqz v0, :cond_1d

    .line 325
    .line 326
    check-cast p1, Lejs;

    .line 327
    .line 328
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 329
    .line 330
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 331
    .line 332
    .line 333
    invoke-direct {p0}, Lekp;->Q()Z

    .line 334
    .line 335
    .line 336
    move-result v0

    .line 337
    if-eqz v0, :cond_55

    .line 338
    .line 339
    iget-object v0, p1, Lejs;->b:Landroid/graphics/Matrix;

    .line 340
    .line 341
    if-eqz v0, :cond_14

    .line 342
    .line 343
    iget-object v1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 344
    .line 345
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 346
    .line 347
    .line 348
    :cond_14
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 349
    .line 350
    .line 351
    invoke-direct {p0}, Lekp;->R()Z

    .line 352
    .line 353
    .line 354
    move-result v0

    .line 355
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 356
    .line 357
    .line 358
    move-result-object v1

    .line 359
    invoke-virtual {v1}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 360
    .line 361
    .line 362
    move-result-object v1

    .line 363
    iget-object v2, p1, Lejh;->i:Ljava/util/List;

    .line 364
    .line 365
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 366
    .line 367
    .line 368
    move-result-object v2

    .line 369
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 370
    .line 371
    .line 372
    move-result v3

    .line 373
    if-eqz v3, :cond_1b

    .line 374
    .line 375
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v3

    .line 379
    check-cast v3, Lejn;

    .line 380
    .line 381
    instance-of v4, v3, Lejg;

    .line 382
    .line 383
    if-eqz v4, :cond_1a

    .line 384
    .line 385
    move-object v4, v3

    .line 386
    check-cast v4, Lejg;

    .line 387
    .line 388
    invoke-interface {v4}, Lejg;->c()Ljava/lang/String;

    .line 389
    .line 390
    .line 391
    move-result-object v5

    .line 392
    if-nez v5, :cond_1a

    .line 393
    .line 394
    invoke-interface {v4}, Lejg;->g()Ljava/util/Set;

    .line 395
    .line 396
    .line 397
    move-result-object v5

    .line 398
    if-eqz v5, :cond_15

    .line 399
    .line 400
    invoke-interface {v5}, Ljava/util/Set;->isEmpty()Z

    .line 401
    .line 402
    .line 403
    move-result v6

    .line 404
    if-nez v6, :cond_1a

    .line 405
    .line 406
    invoke-interface {v5, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 407
    .line 408
    .line 409
    move-result v5

    .line 410
    if-eqz v5, :cond_1a

    .line 411
    .line 412
    :cond_15
    invoke-interface {v4}, Lejg;->d()Ljava/util/Set;

    .line 413
    .line 414
    .line 415
    move-result-object v5

    .line 416
    if-eqz v5, :cond_17

    .line 417
    .line 418
    sget-object v6, Lekp;->j:Ljava/util/HashSet;

    .line 419
    .line 420
    if-nez v6, :cond_16

    .line 421
    .line 422
    invoke-static {}, Lekp;->C()V

    .line 423
    .line 424
    .line 425
    :cond_16
    invoke-interface {v5}, Ljava/util/Set;->isEmpty()Z

    .line 426
    .line 427
    .line 428
    move-result v6

    .line 429
    if-nez v6, :cond_1a

    .line 430
    .line 431
    sget-object v6, Lekp;->j:Ljava/util/HashSet;

    .line 432
    .line 433
    invoke-virtual {v6, v5}, Ljava/util/HashSet;->containsAll(Ljava/util/Collection;)Z

    .line 434
    .line 435
    .line 436
    move-result v5

    .line 437
    if-eqz v5, :cond_1a

    .line 438
    .line 439
    :cond_17
    invoke-interface {v4}, Lejg;->f()Ljava/util/Set;

    .line 440
    .line 441
    .line 442
    move-result-object v5

    .line 443
    if-eqz v5, :cond_18

    .line 444
    .line 445
    invoke-interface {v5}, Ljava/util/Set;->isEmpty()Z

    .line 446
    .line 447
    .line 448
    goto :goto_4

    .line 449
    :cond_18
    invoke-interface {v4}, Lejg;->e()Ljava/util/Set;

    .line 450
    .line 451
    .line 452
    move-result-object v4

    .line 453
    if-eqz v4, :cond_19

    .line 454
    .line 455
    invoke-interface {v4}, Ljava/util/Set;->isEmpty()Z

    .line 456
    .line 457
    .line 458
    goto :goto_4

    .line 459
    :cond_19
    invoke-direct {p0, v3}, Lekp;->F(Lejn;)V

    .line 460
    .line 461
    .line 462
    goto :goto_5

    .line 463
    :cond_1a
    :goto_4
    goto :goto_3

    .line 464
    :cond_1b
    :goto_5
    if-eqz v0, :cond_1c

    .line 465
    .line 466
    invoke-direct {p0}, Lekp;->Z()V

    .line 467
    .line 468
    .line 469
    :cond_1c
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 470
    .line 471
    .line 472
    goto/16 :goto_f

    .line 473
    .line 474
    :cond_1d
    instance-of v0, p1, Leim;

    .line 475
    .line 476
    if-eqz v0, :cond_20

    .line 477
    .line 478
    check-cast p1, Leim;

    .line 479
    .line 480
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 481
    .line 482
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 483
    .line 484
    .line 485
    invoke-direct {p0}, Lekp;->Q()Z

    .line 486
    .line 487
    .line 488
    move-result v0

    .line 489
    if-eqz v0, :cond_55

    .line 490
    .line 491
    iget-object v0, p1, Leim;->b:Landroid/graphics/Matrix;

    .line 492
    .line 493
    if-eqz v0, :cond_1e

    .line 494
    .line 495
    iget-object v2, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 496
    .line 497
    invoke-virtual {v2, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 498
    .line 499
    .line 500
    :cond_1e
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 501
    .line 502
    .line 503
    invoke-direct {p0}, Lekp;->R()Z

    .line 504
    .line 505
    .line 506
    move-result v0

    .line 507
    invoke-direct {p0, p1, v1}, Lekp;->H(Lejj;Z)V

    .line 508
    .line 509
    .line 510
    if-eqz v0, :cond_1f

    .line 511
    .line 512
    invoke-direct {p0}, Lekp;->Z()V

    .line 513
    .line 514
    .line 515
    :cond_1f
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 516
    .line 517
    .line 518
    goto/16 :goto_f

    .line 519
    .line 520
    :cond_20
    instance-of v0, p1, Leio;

    .line 521
    .line 522
    const/4 v4, -0x1

    .line 523
    if-eqz v0, :cond_27

    .line 524
    .line 525
    check-cast p1, Leio;

    .line 526
    .line 527
    iget-object v0, p1, Leio;->d:Leip;

    .line 528
    .line 529
    if-eqz v0, :cond_55

    .line 530
    .line 531
    invoke-virtual {v0}, Leip;->f()Z

    .line 532
    .line 533
    .line 534
    move-result v0

    .line 535
    if-nez v0, :cond_55

    .line 536
    .line 537
    iget-object v0, p1, Leio;->e:Leip;

    .line 538
    .line 539
    if-eqz v0, :cond_55

    .line 540
    .line 541
    invoke-virtual {v0}, Leip;->f()Z

    .line 542
    .line 543
    .line 544
    move-result v0

    .line 545
    if-nez v0, :cond_55

    .line 546
    .line 547
    iget-object v0, p1, Leio;->a:Ljava/lang/String;

    .line 548
    .line 549
    if-eqz v0, :cond_55

    .line 550
    .line 551
    iget-object v5, p1, Leio;->v:Leib;

    .line 552
    .line 553
    if-nez v5, :cond_21

    .line 554
    .line 555
    sget-object v5, Leib;->b:Leib;

    .line 556
    .line 557
    :cond_21
    const-string v6, "data:"

    .line 558
    .line 559
    invoke-virtual {v0, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 560
    .line 561
    .line 562
    move-result v6

    .line 563
    const/4 v7, 0x0

    .line 564
    if-eqz v6, :cond_22

    .line 565
    .line 566
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 567
    .line 568
    .line 569
    move-result v6

    .line 570
    const/16 v8, 0xe

    .line 571
    .line 572
    if-lt v6, v8, :cond_22

    .line 573
    .line 574
    const/16 v6, 0x2c

    .line 575
    .line 576
    invoke-virtual {v0, v6}, Ljava/lang/String;->indexOf(I)I

    .line 577
    .line 578
    .line 579
    move-result v6

    .line 580
    if-eq v6, v4, :cond_22

    .line 581
    .line 582
    const/16 v4, 0xc

    .line 583
    .line 584
    if-lt v6, v4, :cond_22

    .line 585
    .line 586
    add-int/lit8 v4, v6, -0x7

    .line 587
    .line 588
    invoke-virtual {v0, v4, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 589
    .line 590
    .line 591
    move-result-object v4

    .line 592
    const-string v8, ";base64"

    .line 593
    .line 594
    invoke-virtual {v8, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 595
    .line 596
    .line 597
    move-result v4

    .line 598
    if-eqz v4, :cond_22

    .line 599
    .line 600
    add-int/2addr v6, v1

    .line 601
    invoke-virtual {v0, v6}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    invoke-static {v0, v2}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 606
    .line 607
    .line 608
    move-result-object v0

    .line 609
    array-length v1, v0

    .line 610
    invoke-static {v0, v2, v1}, Landroid/graphics/BitmapFactory;->decodeByteArray([BII)Landroid/graphics/Bitmap;

    .line 611
    .line 612
    .line 613
    move-result-object v7

    .line 614
    :cond_22
    if-eqz v7, :cond_55

    .line 615
    .line 616
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 617
    .line 618
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 619
    .line 620
    .line 621
    invoke-direct {p0}, Lekp;->Q()Z

    .line 622
    .line 623
    .line 624
    move-result v0

    .line 625
    if-eqz v0, :cond_55

    .line 626
    .line 627
    invoke-virtual {p0}, Lekp;->i()Z

    .line 628
    .line 629
    .line 630
    move-result v0

    .line 631
    if-eqz v0, :cond_55

    .line 632
    .line 633
    iget-object v0, p1, Leio;->f:Landroid/graphics/Matrix;

    .line 634
    .line 635
    if-eqz v0, :cond_23

    .line 636
    .line 637
    iget-object v1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 638
    .line 639
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 640
    .line 641
    .line 642
    :cond_23
    iget-object v0, p1, Leio;->b:Leip;

    .line 643
    .line 644
    if-eqz v0, :cond_24

    .line 645
    .line 646
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 647
    .line 648
    .line 649
    move-result v0

    .line 650
    goto :goto_6

    .line 651
    :cond_24
    move v0, v3

    .line 652
    :goto_6
    iget-object v1, p1, Leio;->c:Leip;

    .line 653
    .line 654
    if-eqz v1, :cond_25

    .line 655
    .line 656
    invoke-virtual {v1, p0}, Leip;->d(Lekp;)F

    .line 657
    .line 658
    .line 659
    move-result v1

    .line 660
    goto :goto_7

    .line 661
    :cond_25
    move v1, v3

    .line 662
    :goto_7
    iget-object v2, p1, Leio;->d:Leip;

    .line 663
    .line 664
    invoke-virtual {v2, p0}, Leip;->c(Lekp;)F

    .line 665
    .line 666
    .line 667
    move-result v2

    .line 668
    iget-object v4, p1, Leio;->e:Leip;

    .line 669
    .line 670
    invoke-virtual {v4, p0}, Leip;->c(Lekp;)F

    .line 671
    .line 672
    .line 673
    move-result v4

    .line 674
    iget-object v6, p0, Lekp;->f:Lekl;

    .line 675
    .line 676
    new-instance v8, Leid;

    .line 677
    .line 678
    invoke-direct {v8, v0, v1, v2, v4}, Leid;-><init>(FFFF)V

    .line 679
    .line 680
    .line 681
    iput-object v8, v6, Lekl;->f:Leid;

    .line 682
    .line 683
    iget-object v0, v6, Lekl;->a:Leje;

    .line 684
    .line 685
    iget-object v0, v0, Leje;->o:Ljava/lang/Boolean;

    .line 686
    .line 687
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 688
    .line 689
    .line 690
    move-result v0

    .line 691
    if-nez v0, :cond_26

    .line 692
    .line 693
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 694
    .line 695
    iget-object v0, v0, Lekl;->f:Leid;

    .line 696
    .line 697
    iget v1, v0, Leid;->a:F

    .line 698
    .line 699
    iget v2, v0, Leid;->b:F

    .line 700
    .line 701
    iget v4, v0, Leid;->c:F

    .line 702
    .line 703
    iget v0, v0, Leid;->d:F

    .line 704
    .line 705
    invoke-direct {p0, v1, v2, v4, v0}, Lekp;->K(FFFF)V

    .line 706
    .line 707
    .line 708
    :cond_26
    new-instance v0, Leid;

    .line 709
    .line 710
    invoke-virtual {v7}, Landroid/graphics/Bitmap;->getWidth()I

    .line 711
    .line 712
    .line 713
    move-result v1

    .line 714
    int-to-float v1, v1

    .line 715
    invoke-virtual {v7}, Landroid/graphics/Bitmap;->getHeight()I

    .line 716
    .line 717
    .line 718
    move-result v2

    .line 719
    int-to-float v2, v2

    .line 720
    invoke-direct {v0, v3, v3, v1, v2}, Leid;-><init>(FFFF)V

    .line 721
    .line 722
    .line 723
    iput-object v0, p1, Leio;->n:Leid;

    .line 724
    .line 725
    iget-object v0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 726
    .line 727
    iget-object v1, p0, Lekp;->f:Lekl;

    .line 728
    .line 729
    iget-object v1, v1, Lekl;->f:Leid;

    .line 730
    .line 731
    iget-object v2, p1, Leio;->n:Leid;

    .line 732
    .line 733
    invoke-static {v1, v2, v5}, Lekp;->U(Leid;Leid;Leib;)Landroid/graphics/Matrix;

    .line 734
    .line 735
    .line 736
    move-result-object v1

    .line 737
    invoke-virtual {v0, v1}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 738
    .line 739
    .line 740
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 741
    .line 742
    .line 743
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 744
    .line 745
    .line 746
    invoke-direct {p0}, Lekp;->R()Z

    .line 747
    .line 748
    .line 749
    move-result p1

    .line 750
    invoke-direct {p0}, Lekp;->P()V

    .line 751
    .line 752
    .line 753
    new-instance v1, Landroid/graphics/Paint;

    .line 754
    .line 755
    invoke-direct {v1}, Landroid/graphics/Paint;-><init>()V

    .line 756
    .line 757
    .line 758
    invoke-virtual {v0, v7, v3, v3, v1}, Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V

    .line 759
    .line 760
    .line 761
    if-eqz p1, :cond_55

    .line 762
    .line 763
    invoke-direct {p0}, Lekp;->Z()V

    .line 764
    .line 765
    .line 766
    goto/16 :goto_f

    .line 767
    .line 768
    :cond_27
    instance-of v0, p1, Leiv;

    .line 769
    .line 770
    if-eqz v0, :cond_2f

    .line 771
    .line 772
    check-cast p1, Leiv;

    .line 773
    .line 774
    iget-object v0, p1, Leiv;->a:Leiw;

    .line 775
    .line 776
    if-eqz v0, :cond_55

    .line 777
    .line 778
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 779
    .line 780
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 781
    .line 782
    .line 783
    invoke-direct {p0}, Lekp;->Q()Z

    .line 784
    .line 785
    .line 786
    move-result v0

    .line 787
    if-eqz v0, :cond_55

    .line 788
    .line 789
    invoke-virtual {p0}, Lekp;->i()Z

    .line 790
    .line 791
    .line 792
    move-result v0

    .line 793
    if-eqz v0, :cond_55

    .line 794
    .line 795
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 796
    .line 797
    iget-boolean v2, v0, Lekl;->c:Z

    .line 798
    .line 799
    if-nez v2, :cond_28

    .line 800
    .line 801
    iget-boolean v0, v0, Lekl;->b:Z

    .line 802
    .line 803
    if-eqz v0, :cond_55

    .line 804
    .line 805
    :cond_28
    iget-object v0, p1, Leiv;->e:Landroid/graphics/Matrix;

    .line 806
    .line 807
    if-eqz v0, :cond_29

    .line 808
    .line 809
    iget-object v2, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 810
    .line 811
    invoke-virtual {v2, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 812
    .line 813
    .line 814
    :cond_29
    new-instance v0, Lekh;

    .line 815
    .line 816
    iget-object v2, p1, Leiv;->a:Leiw;

    .line 817
    .line 818
    invoke-direct {v0, p0, v2}, Lekh;-><init>(Lekp;Leiw;)V

    .line 819
    .line 820
    .line 821
    iget-object v0, v0, Lekh;->a:Landroid/graphics/Path;

    .line 822
    .line 823
    iget-object v2, p1, Leiv;->n:Leid;

    .line 824
    .line 825
    if-nez v2, :cond_2a

    .line 826
    .line 827
    invoke-static {v0}, Lekp;->T(Landroid/graphics/Path;)Leid;

    .line 828
    .line 829
    .line 830
    move-result-object v2

    .line 831
    iput-object v2, p1, Leiv;->n:Leid;

    .line 832
    .line 833
    :cond_2a
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 834
    .line 835
    .line 836
    invoke-direct {p0, p1}, Lekp;->u(Lejk;)V

    .line 837
    .line 838
    .line 839
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 840
    .line 841
    .line 842
    invoke-direct {p0}, Lekp;->R()Z

    .line 843
    .line 844
    .line 845
    move-result v2

    .line 846
    iget-object v3, p0, Lekp;->f:Lekl;

    .line 847
    .line 848
    iget-boolean v5, v3, Lekl;->b:Z

    .line 849
    .line 850
    if-eqz v5, :cond_2d

    .line 851
    .line 852
    iget-object v3, v3, Lekl;->a:Leje;

    .line 853
    .line 854
    iget v3, v3, Leje;->C:I

    .line 855
    .line 856
    if-nez v3, :cond_2b

    .line 857
    .line 858
    sget-object v1, Landroid/graphics/Path$FillType;->WINDING:Landroid/graphics/Path$FillType;

    .line 859
    .line 860
    goto :goto_8

    .line 861
    :cond_2b
    add-int/2addr v3, v4

    .line 862
    if-eq v3, v1, :cond_2c

    .line 863
    .line 864
    sget-object v1, Landroid/graphics/Path$FillType;->WINDING:Landroid/graphics/Path$FillType;

    .line 865
    .line 866
    goto :goto_8

    .line 867
    :cond_2c
    sget-object v1, Landroid/graphics/Path$FillType;->EVEN_ODD:Landroid/graphics/Path$FillType;

    .line 868
    .line 869
    :goto_8
    invoke-virtual {v0, v1}, Landroid/graphics/Path;->setFillType(Landroid/graphics/Path$FillType;)V

    .line 870
    .line 871
    .line 872
    invoke-direct {p0, p1, v0}, Lekp;->w(Lejk;Landroid/graphics/Path;)V

    .line 873
    .line 874
    .line 875
    :cond_2d
    iget-object v1, p0, Lekp;->f:Lekl;

    .line 876
    .line 877
    iget-boolean v1, v1, Lekl;->c:Z

    .line 878
    .line 879
    if-eqz v1, :cond_2e

    .line 880
    .line 881
    invoke-direct {p0, v0}, Lekp;->x(Landroid/graphics/Path;)V

    .line 882
    .line 883
    .line 884
    :cond_2e
    invoke-direct {p0, p1}, Lekp;->J(Leil;)V

    .line 885
    .line 886
    .line 887
    if-eqz v2, :cond_55

    .line 888
    .line 889
    invoke-direct {p0}, Lekp;->Z()V

    .line 890
    .line 891
    .line 892
    goto/16 :goto_f

    .line 893
    .line 894
    :cond_2f
    instance-of v0, p1, Lejb;

    .line 895
    .line 896
    if-eqz v0, :cond_33

    .line 897
    .line 898
    check-cast p1, Lejb;

    .line 899
    .line 900
    iget-object v0, p1, Lejb;->c:Leip;

    .line 901
    .line 902
    if-eqz v0, :cond_55

    .line 903
    .line 904
    iget-object v1, p1, Lejb;->d:Leip;

    .line 905
    .line 906
    if-eqz v1, :cond_55

    .line 907
    .line 908
    invoke-virtual {v0}, Leip;->f()Z

    .line 909
    .line 910
    .line 911
    move-result v0

    .line 912
    if-nez v0, :cond_55

    .line 913
    .line 914
    invoke-virtual {v1}, Leip;->f()Z

    .line 915
    .line 916
    .line 917
    move-result v0

    .line 918
    if-nez v0, :cond_55

    .line 919
    .line 920
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 921
    .line 922
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 923
    .line 924
    .line 925
    invoke-direct {p0}, Lekp;->Q()Z

    .line 926
    .line 927
    .line 928
    move-result v0

    .line 929
    if-eqz v0, :cond_55

    .line 930
    .line 931
    invoke-virtual {p0}, Lekp;->i()Z

    .line 932
    .line 933
    .line 934
    move-result v0

    .line 935
    if-eqz v0, :cond_55

    .line 936
    .line 937
    iget-object v0, p1, Lejb;->e:Landroid/graphics/Matrix;

    .line 938
    .line 939
    if-eqz v0, :cond_30

    .line 940
    .line 941
    iget-object v1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 942
    .line 943
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 944
    .line 945
    .line 946
    :cond_30
    invoke-direct {p0, p1}, Lekp;->o(Lejb;)Landroid/graphics/Path;

    .line 947
    .line 948
    .line 949
    move-result-object v0

    .line 950
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 951
    .line 952
    .line 953
    invoke-direct {p0, p1}, Lekp;->u(Lejk;)V

    .line 954
    .line 955
    .line 956
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 957
    .line 958
    .line 959
    invoke-direct {p0}, Lekp;->R()Z

    .line 960
    .line 961
    .line 962
    move-result v1

    .line 963
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 964
    .line 965
    iget-boolean v2, v2, Lekl;->b:Z

    .line 966
    .line 967
    if-eqz v2, :cond_31

    .line 968
    .line 969
    invoke-direct {p0, p1, v0}, Lekp;->w(Lejk;Landroid/graphics/Path;)V

    .line 970
    .line 971
    .line 972
    :cond_31
    iget-object p1, p0, Lekp;->f:Lekl;

    .line 973
    .line 974
    iget-boolean p1, p1, Lekl;->c:Z

    .line 975
    .line 976
    if-eqz p1, :cond_32

    .line 977
    .line 978
    invoke-direct {p0, v0}, Lekp;->x(Landroid/graphics/Path;)V

    .line 979
    .line 980
    .line 981
    :cond_32
    if-eqz v1, :cond_55

    .line 982
    .line 983
    invoke-direct {p0}, Lekp;->Z()V

    .line 984
    .line 985
    .line 986
    goto/16 :goto_f

    .line 987
    .line 988
    :cond_33
    instance-of v0, p1, Leie;

    .line 989
    .line 990
    if-eqz v0, :cond_37

    .line 991
    .line 992
    check-cast p1, Leie;

    .line 993
    .line 994
    iget-object v0, p1, Leie;->c:Leip;

    .line 995
    .line 996
    if-eqz v0, :cond_55

    .line 997
    .line 998
    invoke-virtual {v0}, Leip;->f()Z

    .line 999
    .line 1000
    .line 1001
    move-result v0

    .line 1002
    if-nez v0, :cond_55

    .line 1003
    .line 1004
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1005
    .line 1006
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 1007
    .line 1008
    .line 1009
    invoke-direct {p0}, Lekp;->Q()Z

    .line 1010
    .line 1011
    .line 1012
    move-result v0

    .line 1013
    if-eqz v0, :cond_55

    .line 1014
    .line 1015
    invoke-virtual {p0}, Lekp;->i()Z

    .line 1016
    .line 1017
    .line 1018
    move-result v0

    .line 1019
    if-eqz v0, :cond_55

    .line 1020
    .line 1021
    iget-object v0, p1, Leie;->e:Landroid/graphics/Matrix;

    .line 1022
    .line 1023
    if-eqz v0, :cond_34

    .line 1024
    .line 1025
    iget-object v1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 1026
    .line 1027
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 1028
    .line 1029
    .line 1030
    :cond_34
    invoke-direct {p0, p1}, Lekp;->l(Leie;)Landroid/graphics/Path;

    .line 1031
    .line 1032
    .line 1033
    move-result-object v0

    .line 1034
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 1035
    .line 1036
    .line 1037
    invoke-direct {p0, p1}, Lekp;->u(Lejk;)V

    .line 1038
    .line 1039
    .line 1040
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 1041
    .line 1042
    .line 1043
    invoke-direct {p0}, Lekp;->R()Z

    .line 1044
    .line 1045
    .line 1046
    move-result v1

    .line 1047
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 1048
    .line 1049
    iget-boolean v2, v2, Lekl;->b:Z

    .line 1050
    .line 1051
    if-eqz v2, :cond_35

    .line 1052
    .line 1053
    invoke-direct {p0, p1, v0}, Lekp;->w(Lejk;Landroid/graphics/Path;)V

    .line 1054
    .line 1055
    .line 1056
    :cond_35
    iget-object p1, p0, Lekp;->f:Lekl;

    .line 1057
    .line 1058
    iget-boolean p1, p1, Lekl;->c:Z

    .line 1059
    .line 1060
    if-eqz p1, :cond_36

    .line 1061
    .line 1062
    invoke-direct {p0, v0}, Lekp;->x(Landroid/graphics/Path;)V

    .line 1063
    .line 1064
    .line 1065
    :cond_36
    if-eqz v1, :cond_55

    .line 1066
    .line 1067
    invoke-direct {p0}, Lekp;->Z()V

    .line 1068
    .line 1069
    .line 1070
    goto/16 :goto_f

    .line 1071
    .line 1072
    :cond_37
    instance-of v0, p1, Leij;

    .line 1073
    .line 1074
    if-eqz v0, :cond_3b

    .line 1075
    .line 1076
    check-cast p1, Leij;

    .line 1077
    .line 1078
    iget-object v0, p1, Leij;->c:Leip;

    .line 1079
    .line 1080
    if-eqz v0, :cond_55

    .line 1081
    .line 1082
    iget-object v1, p1, Leij;->d:Leip;

    .line 1083
    .line 1084
    if-eqz v1, :cond_55

    .line 1085
    .line 1086
    invoke-virtual {v0}, Leip;->f()Z

    .line 1087
    .line 1088
    .line 1089
    move-result v0

    .line 1090
    if-nez v0, :cond_55

    .line 1091
    .line 1092
    invoke-virtual {v1}, Leip;->f()Z

    .line 1093
    .line 1094
    .line 1095
    move-result v0

    .line 1096
    if-nez v0, :cond_55

    .line 1097
    .line 1098
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1099
    .line 1100
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 1101
    .line 1102
    .line 1103
    invoke-direct {p0}, Lekp;->Q()Z

    .line 1104
    .line 1105
    .line 1106
    move-result v0

    .line 1107
    if-eqz v0, :cond_55

    .line 1108
    .line 1109
    invoke-virtual {p0}, Lekp;->i()Z

    .line 1110
    .line 1111
    .line 1112
    move-result v0

    .line 1113
    if-eqz v0, :cond_55

    .line 1114
    .line 1115
    iget-object v0, p1, Leij;->e:Landroid/graphics/Matrix;

    .line 1116
    .line 1117
    if-eqz v0, :cond_38

    .line 1118
    .line 1119
    iget-object v1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 1120
    .line 1121
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 1122
    .line 1123
    .line 1124
    :cond_38
    invoke-direct {p0, p1}, Lekp;->m(Leij;)Landroid/graphics/Path;

    .line 1125
    .line 1126
    .line 1127
    move-result-object v0

    .line 1128
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 1129
    .line 1130
    .line 1131
    invoke-direct {p0, p1}, Lekp;->u(Lejk;)V

    .line 1132
    .line 1133
    .line 1134
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 1135
    .line 1136
    .line 1137
    invoke-direct {p0}, Lekp;->R()Z

    .line 1138
    .line 1139
    .line 1140
    move-result v1

    .line 1141
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 1142
    .line 1143
    iget-boolean v2, v2, Lekl;->b:Z

    .line 1144
    .line 1145
    if-eqz v2, :cond_39

    .line 1146
    .line 1147
    invoke-direct {p0, p1, v0}, Lekp;->w(Lejk;Landroid/graphics/Path;)V

    .line 1148
    .line 1149
    .line 1150
    :cond_39
    iget-object p1, p0, Lekp;->f:Lekl;

    .line 1151
    .line 1152
    iget-boolean p1, p1, Lekl;->c:Z

    .line 1153
    .line 1154
    if-eqz p1, :cond_3a

    .line 1155
    .line 1156
    invoke-direct {p0, v0}, Lekp;->x(Landroid/graphics/Path;)V

    .line 1157
    .line 1158
    .line 1159
    :cond_3a
    if-eqz v1, :cond_55

    .line 1160
    .line 1161
    invoke-direct {p0}, Lekp;->Z()V

    .line 1162
    .line 1163
    .line 1164
    goto/16 :goto_f

    .line 1165
    .line 1166
    :cond_3b
    instance-of v0, p1, Leiq;

    .line 1167
    .line 1168
    if-eqz v0, :cond_42

    .line 1169
    .line 1170
    check-cast p1, Leiq;

    .line 1171
    .line 1172
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1173
    .line 1174
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 1175
    .line 1176
    .line 1177
    invoke-direct {p0}, Lekp;->Q()Z

    .line 1178
    .line 1179
    .line 1180
    move-result v0

    .line 1181
    if-eqz v0, :cond_55

    .line 1182
    .line 1183
    invoke-virtual {p0}, Lekp;->i()Z

    .line 1184
    .line 1185
    .line 1186
    move-result v0

    .line 1187
    if-eqz v0, :cond_55

    .line 1188
    .line 1189
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1190
    .line 1191
    iget-boolean v0, v0, Lekl;->c:Z

    .line 1192
    .line 1193
    if-eqz v0, :cond_55

    .line 1194
    .line 1195
    iget-object v0, p1, Leiq;->e:Landroid/graphics/Matrix;

    .line 1196
    .line 1197
    if-eqz v0, :cond_3c

    .line 1198
    .line 1199
    iget-object v1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 1200
    .line 1201
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 1202
    .line 1203
    .line 1204
    :cond_3c
    iget-object v0, p1, Leiq;->a:Leip;

    .line 1205
    .line 1206
    if-nez v0, :cond_3d

    .line 1207
    .line 1208
    move v0, v3

    .line 1209
    goto :goto_9

    .line 1210
    :cond_3d
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 1211
    .line 1212
    .line 1213
    move-result v0

    .line 1214
    :goto_9
    iget-object v1, p1, Leiq;->b:Leip;

    .line 1215
    .line 1216
    if-nez v1, :cond_3e

    .line 1217
    .line 1218
    move v1, v3

    .line 1219
    goto :goto_a

    .line 1220
    :cond_3e
    invoke-virtual {v1, p0}, Leip;->d(Lekp;)F

    .line 1221
    .line 1222
    .line 1223
    move-result v1

    .line 1224
    :goto_a
    iget-object v2, p1, Leiq;->c:Leip;

    .line 1225
    .line 1226
    if-nez v2, :cond_3f

    .line 1227
    .line 1228
    move v2, v3

    .line 1229
    goto :goto_b

    .line 1230
    :cond_3f
    invoke-virtual {v2, p0}, Leip;->c(Lekp;)F

    .line 1231
    .line 1232
    .line 1233
    move-result v2

    .line 1234
    :goto_b
    iget-object v4, p1, Leiq;->d:Leip;

    .line 1235
    .line 1236
    if-eqz v4, :cond_40

    .line 1237
    .line 1238
    invoke-virtual {v4, p0}, Leip;->d(Lekp;)F

    .line 1239
    .line 1240
    .line 1241
    move-result v3

    .line 1242
    :cond_40
    iget-object v4, p1, Leiq;->n:Leid;

    .line 1243
    .line 1244
    if-nez v4, :cond_41

    .line 1245
    .line 1246
    new-instance v4, Leid;

    .line 1247
    .line 1248
    invoke-static {v0, v1}, Ljava/lang/Math;->min(FF)F

    .line 1249
    .line 1250
    .line 1251
    move-result v5

    .line 1252
    invoke-static {v1, v3}, Ljava/lang/Math;->min(FF)F

    .line 1253
    .line 1254
    .line 1255
    move-result v6

    .line 1256
    sub-float v7, v2, v0

    .line 1257
    .line 1258
    sub-float v8, v3, v1

    .line 1259
    .line 1260
    invoke-static {v7}, Ljava/lang/Math;->abs(F)F

    .line 1261
    .line 1262
    .line 1263
    move-result v7

    .line 1264
    invoke-static {v8}, Ljava/lang/Math;->abs(F)F

    .line 1265
    .line 1266
    .line 1267
    move-result v8

    .line 1268
    invoke-direct {v4, v5, v6, v7, v8}, Leid;-><init>(FFFF)V

    .line 1269
    .line 1270
    .line 1271
    iput-object v4, p1, Leiq;->n:Leid;

    .line 1272
    .line 1273
    :cond_41
    new-instance v4, Landroid/graphics/Path;

    .line 1274
    .line 1275
    invoke-direct {v4}, Landroid/graphics/Path;-><init>()V

    .line 1276
    .line 1277
    .line 1278
    invoke-virtual {v4, v0, v1}, Landroid/graphics/Path;->moveTo(FF)V

    .line 1279
    .line 1280
    .line 1281
    invoke-virtual {v4, v2, v3}, Landroid/graphics/Path;->lineTo(FF)V

    .line 1282
    .line 1283
    .line 1284
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 1285
    .line 1286
    .line 1287
    invoke-direct {p0, p1}, Lekp;->u(Lejk;)V

    .line 1288
    .line 1289
    .line 1290
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 1291
    .line 1292
    .line 1293
    invoke-direct {p0}, Lekp;->R()Z

    .line 1294
    .line 1295
    .line 1296
    move-result v0

    .line 1297
    invoke-direct {p0, v4}, Lekp;->x(Landroid/graphics/Path;)V

    .line 1298
    .line 1299
    .line 1300
    invoke-direct {p0, p1}, Lekp;->J(Leil;)V

    .line 1301
    .line 1302
    .line 1303
    if-eqz v0, :cond_55

    .line 1304
    .line 1305
    invoke-direct {p0}, Lekp;->Z()V

    .line 1306
    .line 1307
    .line 1308
    goto/16 :goto_f

    .line 1309
    .line 1310
    :cond_42
    instance-of v0, p1, Leja;

    .line 1311
    .line 1312
    const/4 v4, 0x2

    .line 1313
    if-eqz v0, :cond_47

    .line 1314
    .line 1315
    check-cast p1, Leja;

    .line 1316
    .line 1317
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1318
    .line 1319
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 1320
    .line 1321
    .line 1322
    invoke-direct {p0}, Lekp;->Q()Z

    .line 1323
    .line 1324
    .line 1325
    move-result v0

    .line 1326
    if-eqz v0, :cond_55

    .line 1327
    .line 1328
    invoke-virtual {p0}, Lekp;->i()Z

    .line 1329
    .line 1330
    .line 1331
    move-result v0

    .line 1332
    if-eqz v0, :cond_55

    .line 1333
    .line 1334
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1335
    .line 1336
    iget-boolean v1, v0, Lekl;->c:Z

    .line 1337
    .line 1338
    if-nez v1, :cond_43

    .line 1339
    .line 1340
    iget-boolean v0, v0, Lekl;->b:Z

    .line 1341
    .line 1342
    if-eqz v0, :cond_55

    .line 1343
    .line 1344
    :cond_43
    iget-object v0, p1, Leja;->e:Landroid/graphics/Matrix;

    .line 1345
    .line 1346
    if-eqz v0, :cond_44

    .line 1347
    .line 1348
    iget-object v1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 1349
    .line 1350
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 1351
    .line 1352
    .line 1353
    :cond_44
    iget-object v0, p1, Leja;->a:[F

    .line 1354
    .line 1355
    array-length v0, v0

    .line 1356
    if-lt v0, v4, :cond_55

    .line 1357
    .line 1358
    invoke-direct {p0, p1}, Lekp;->n(Leiz;)Landroid/graphics/Path;

    .line 1359
    .line 1360
    .line 1361
    move-result-object v0

    .line 1362
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 1363
    .line 1364
    .line 1365
    invoke-direct {p0, p1}, Lekp;->u(Lejk;)V

    .line 1366
    .line 1367
    .line 1368
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 1369
    .line 1370
    .line 1371
    invoke-direct {p0}, Lekp;->R()Z

    .line 1372
    .line 1373
    .line 1374
    move-result v1

    .line 1375
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 1376
    .line 1377
    iget-boolean v2, v2, Lekl;->b:Z

    .line 1378
    .line 1379
    if-eqz v2, :cond_45

    .line 1380
    .line 1381
    invoke-direct {p0, p1, v0}, Lekp;->w(Lejk;Landroid/graphics/Path;)V

    .line 1382
    .line 1383
    .line 1384
    :cond_45
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 1385
    .line 1386
    iget-boolean v2, v2, Lekl;->c:Z

    .line 1387
    .line 1388
    if-eqz v2, :cond_46

    .line 1389
    .line 1390
    invoke-direct {p0, v0}, Lekp;->x(Landroid/graphics/Path;)V

    .line 1391
    .line 1392
    .line 1393
    :cond_46
    invoke-direct {p0, p1}, Lekp;->J(Leil;)V

    .line 1394
    .line 1395
    .line 1396
    if-eqz v1, :cond_55

    .line 1397
    .line 1398
    invoke-direct {p0}, Lekp;->Z()V

    .line 1399
    .line 1400
    .line 1401
    goto/16 :goto_f

    .line 1402
    .line 1403
    :cond_47
    instance-of v0, p1, Leiz;

    .line 1404
    .line 1405
    if-eqz v0, :cond_4c

    .line 1406
    .line 1407
    check-cast p1, Leiz;

    .line 1408
    .line 1409
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1410
    .line 1411
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 1412
    .line 1413
    .line 1414
    invoke-direct {p0}, Lekp;->Q()Z

    .line 1415
    .line 1416
    .line 1417
    move-result v0

    .line 1418
    if-eqz v0, :cond_55

    .line 1419
    .line 1420
    invoke-virtual {p0}, Lekp;->i()Z

    .line 1421
    .line 1422
    .line 1423
    move-result v0

    .line 1424
    if-eqz v0, :cond_55

    .line 1425
    .line 1426
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1427
    .line 1428
    iget-boolean v1, v0, Lekl;->c:Z

    .line 1429
    .line 1430
    if-nez v1, :cond_48

    .line 1431
    .line 1432
    iget-boolean v0, v0, Lekl;->b:Z

    .line 1433
    .line 1434
    if-eqz v0, :cond_55

    .line 1435
    .line 1436
    :cond_48
    iget-object v0, p1, Leiz;->e:Landroid/graphics/Matrix;

    .line 1437
    .line 1438
    if-eqz v0, :cond_49

    .line 1439
    .line 1440
    iget-object v1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 1441
    .line 1442
    invoke-virtual {v1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 1443
    .line 1444
    .line 1445
    :cond_49
    iget-object v0, p1, Leiz;->a:[F

    .line 1446
    .line 1447
    array-length v0, v0

    .line 1448
    if-lt v0, v4, :cond_55

    .line 1449
    .line 1450
    invoke-direct {p0, p1}, Lekp;->n(Leiz;)Landroid/graphics/Path;

    .line 1451
    .line 1452
    .line 1453
    move-result-object v0

    .line 1454
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 1455
    .line 1456
    .line 1457
    invoke-direct {p0, p1}, Lekp;->u(Lejk;)V

    .line 1458
    .line 1459
    .line 1460
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 1461
    .line 1462
    .line 1463
    invoke-direct {p0}, Lekp;->R()Z

    .line 1464
    .line 1465
    .line 1466
    move-result v1

    .line 1467
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 1468
    .line 1469
    iget-boolean v2, v2, Lekl;->b:Z

    .line 1470
    .line 1471
    if-eqz v2, :cond_4a

    .line 1472
    .line 1473
    invoke-direct {p0, p1, v0}, Lekp;->w(Lejk;Landroid/graphics/Path;)V

    .line 1474
    .line 1475
    .line 1476
    :cond_4a
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 1477
    .line 1478
    iget-boolean v2, v2, Lekl;->c:Z

    .line 1479
    .line 1480
    if-eqz v2, :cond_4b

    .line 1481
    .line 1482
    invoke-direct {p0, v0}, Lekp;->x(Landroid/graphics/Path;)V

    .line 1483
    .line 1484
    .line 1485
    :cond_4b
    invoke-direct {p0, p1}, Lekp;->J(Leil;)V

    .line 1486
    .line 1487
    .line 1488
    if-eqz v1, :cond_55

    .line 1489
    .line 1490
    invoke-direct {p0}, Lekp;->Z()V

    .line 1491
    .line 1492
    .line 1493
    goto/16 :goto_f

    .line 1494
    .line 1495
    :cond_4c
    instance-of v0, p1, Lejw;

    .line 1496
    .line 1497
    if-eqz v0, :cond_55

    .line 1498
    .line 1499
    check-cast p1, Lejw;

    .line 1500
    .line 1501
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 1502
    .line 1503
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 1504
    .line 1505
    .line 1506
    invoke-direct {p0}, Lekp;->Q()Z

    .line 1507
    .line 1508
    .line 1509
    move-result v0

    .line 1510
    if-eqz v0, :cond_55

    .line 1511
    .line 1512
    iget-object v0, p1, Lejw;->a:Landroid/graphics/Matrix;

    .line 1513
    .line 1514
    if-eqz v0, :cond_4d

    .line 1515
    .line 1516
    iget-object v5, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 1517
    .line 1518
    invoke-virtual {v5, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 1519
    .line 1520
    .line 1521
    :cond_4d
    iget-object v0, p1, Lejw;->b:Ljava/util/List;

    .line 1522
    .line 1523
    if-eqz v0, :cond_4e

    .line 1524
    .line 1525
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1526
    .line 1527
    .line 1528
    move-result v0

    .line 1529
    if-eqz v0, :cond_4e

    .line 1530
    .line 1531
    iget-object v0, p1, Lejw;->b:Ljava/util/List;

    .line 1532
    .line 1533
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1534
    .line 1535
    .line 1536
    move-result-object v0

    .line 1537
    check-cast v0, Leip;

    .line 1538
    .line 1539
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 1540
    .line 1541
    .line 1542
    move-result v0

    .line 1543
    goto :goto_c

    .line 1544
    :cond_4e
    move v0, v3

    .line 1545
    :goto_c
    iget-object v5, p1, Lejw;->c:Ljava/util/List;

    .line 1546
    .line 1547
    if-eqz v5, :cond_4f

    .line 1548
    .line 1549
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1550
    .line 1551
    .line 1552
    move-result v5

    .line 1553
    if-eqz v5, :cond_4f

    .line 1554
    .line 1555
    iget-object v5, p1, Lejw;->c:Ljava/util/List;

    .line 1556
    .line 1557
    invoke-interface {v5, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1558
    .line 1559
    .line 1560
    move-result-object v5

    .line 1561
    check-cast v5, Leip;

    .line 1562
    .line 1563
    invoke-virtual {v5, p0}, Leip;->d(Lekp;)F

    .line 1564
    .line 1565
    .line 1566
    move-result v5

    .line 1567
    goto :goto_d

    .line 1568
    :cond_4f
    move v5, v3

    .line 1569
    :goto_d
    iget-object v6, p1, Lejw;->d:Ljava/util/List;

    .line 1570
    .line 1571
    if-eqz v6, :cond_50

    .line 1572
    .line 1573
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 1574
    .line 1575
    .line 1576
    move-result v6

    .line 1577
    if-eqz v6, :cond_50

    .line 1578
    .line 1579
    iget-object v6, p1, Lejw;->d:Ljava/util/List;

    .line 1580
    .line 1581
    invoke-interface {v6, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1582
    .line 1583
    .line 1584
    move-result-object v6

    .line 1585
    check-cast v6, Leip;

    .line 1586
    .line 1587
    invoke-virtual {v6, p0}, Leip;->c(Lekp;)F

    .line 1588
    .line 1589
    .line 1590
    move-result v6

    .line 1591
    goto :goto_e

    .line 1592
    :cond_50
    move v6, v3

    .line 1593
    :goto_e
    iget-object v7, p1, Lejw;->e:Ljava/util/List;

    .line 1594
    .line 1595
    if-eqz v7, :cond_51

    .line 1596
    .line 1597
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 1598
    .line 1599
    .line 1600
    move-result v7

    .line 1601
    if-eqz v7, :cond_51

    .line 1602
    .line 1603
    iget-object v3, p1, Lejw;->e:Ljava/util/List;

    .line 1604
    .line 1605
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1606
    .line 1607
    .line 1608
    move-result-object v2

    .line 1609
    check-cast v2, Leip;

    .line 1610
    .line 1611
    invoke-virtual {v2, p0}, Leip;->d(Lekp;)F

    .line 1612
    .line 1613
    .line 1614
    move-result v3

    .line 1615
    :cond_51
    invoke-direct {p0}, Lekp;->S()I

    .line 1616
    .line 1617
    .line 1618
    move-result v2

    .line 1619
    if-eq v2, v1, :cond_53

    .line 1620
    .line 1621
    invoke-direct {p0, p1}, Lekp;->j(Lejy;)F

    .line 1622
    .line 1623
    .line 1624
    move-result v1

    .line 1625
    if-ne v2, v4, :cond_52

    .line 1626
    .line 1627
    const/high16 v2, 0x40000000    # 2.0f

    .line 1628
    .line 1629
    div-float/2addr v1, v2

    .line 1630
    :cond_52
    sub-float/2addr v0, v1

    .line 1631
    :cond_53
    iget-object v1, p1, Lejw;->n:Leid;

    .line 1632
    .line 1633
    if-nez v1, :cond_54

    .line 1634
    .line 1635
    new-instance v1, Lekm;

    .line 1636
    .line 1637
    invoke-direct {v1, p0, v0, v5}, Lekm;-><init>(Lekp;FF)V

    .line 1638
    .line 1639
    .line 1640
    invoke-direct {p0, p1, v1}, Lekp;->y(Lejy;Lekn;)V

    .line 1641
    .line 1642
    .line 1643
    iget-object v1, v1, Lekm;->c:Landroid/graphics/RectF;

    .line 1644
    .line 1645
    new-instance v2, Leid;

    .line 1646
    .line 1647
    iget v4, v1, Landroid/graphics/RectF;->left:F

    .line 1648
    .line 1649
    iget v7, v1, Landroid/graphics/RectF;->top:F

    .line 1650
    .line 1651
    invoke-virtual {v1}, Landroid/graphics/RectF;->width()F

    .line 1652
    .line 1653
    .line 1654
    move-result v8

    .line 1655
    invoke-virtual {v1}, Landroid/graphics/RectF;->height()F

    .line 1656
    .line 1657
    .line 1658
    move-result v1

    .line 1659
    invoke-direct {v2, v4, v7, v8, v1}, Leid;-><init>(FFFF)V

    .line 1660
    .line 1661
    .line 1662
    iput-object v2, p1, Lejw;->n:Leid;

    .line 1663
    .line 1664
    :cond_54
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 1665
    .line 1666
    .line 1667
    invoke-direct {p0, p1}, Lekp;->u(Lejk;)V

    .line 1668
    .line 1669
    .line 1670
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 1671
    .line 1672
    .line 1673
    invoke-direct {p0}, Lekp;->R()Z

    .line 1674
    .line 1675
    .line 1676
    move-result v1

    .line 1677
    add-float/2addr v0, v6

    .line 1678
    add-float/2addr v5, v3

    .line 1679
    new-instance v2, Lekj;

    .line 1680
    .line 1681
    invoke-direct {v2, p0, v0, v5}, Lekj;-><init>(Lekp;FF)V

    .line 1682
    .line 1683
    .line 1684
    invoke-direct {p0, p1, v2}, Lekp;->y(Lejy;Lekn;)V

    .line 1685
    .line 1686
    .line 1687
    if-eqz v1, :cond_55

    .line 1688
    .line 1689
    invoke-direct {p0}, Lekp;->Z()V

    .line 1690
    .line 1691
    .line 1692
    :cond_55
    :goto_f
    invoke-direct {p0}, Lekp;->L()V

    .line 1693
    .line 1694
    .line 1695
    :cond_56
    return-void
.end method

.method private final G(Lejf;Leip;Leip;)V
    .locals 6

    .line 1
    iget-object v4, p1, Lejf;->w:Leid;

    .line 2
    .line 3
    iget-object v5, p1, Lejf;->v:Leib;

    .line 4
    .line 5
    move-object v0, p0

    .line 6
    move-object v1, p1

    .line 7
    move-object v2, p2

    .line 8
    move-object v3, p3

    .line 9
    invoke-virtual/range {v0 .. v5}, Lekp;->f(Lejf;Leip;Leip;Leid;Leib;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method private final H(Lejj;Z)V
    .locals 1

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lekp;->E(Lejj;)V

    .line 4
    .line 5
    .line 6
    :cond_0
    invoke-interface {p1}, Lejj;->n()Ljava/util/List;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lejn;

    .line 25
    .line 26
    invoke-direct {p0, v0}, Lekp;->F(Lejn;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    if-eqz p2, :cond_2

    .line 31
    .line 32
    invoke-direct {p0}, Lekp;->D()V

    .line 33
    .line 34
    .line 35
    :cond_2
    return-void
.end method

.method private final I(Leir;Lekg;)V
    .locals 12

    .line 1
    invoke-direct {p0}, Lekp;->M()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Leir;->f:Ljava/lang/Float;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-static {v0}, Ljava/lang/Float;->isNaN(F)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget v0, p2, Lekg;->c:F

    .line 20
    .line 21
    cmpl-float v2, v0, v1

    .line 22
    .line 23
    if-nez v2, :cond_0

    .line 24
    .line 25
    iget v2, p2, Lekg;->d:F

    .line 26
    .line 27
    cmpl-float v2, v2, v1

    .line 28
    .line 29
    if-eqz v2, :cond_2

    .line 30
    .line 31
    :cond_0
    iget v2, p2, Lekg;->d:F

    .line 32
    .line 33
    float-to-double v2, v2

    .line 34
    float-to-double v4, v0

    .line 35
    invoke-static {v2, v3, v4, v5}, Ljava/lang/Math;->atan2(DD)D

    .line 36
    .line 37
    .line 38
    move-result-wide v2

    .line 39
    invoke-static {v2, v3}, Ljava/lang/Math;->toDegrees(D)D

    .line 40
    .line 41
    .line 42
    move-result-wide v2

    .line 43
    double-to-float v0, v2

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    iget-object v0, p1, Leir;->f:Ljava/lang/Float;

    .line 46
    .line 47
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    goto :goto_0

    .line 52
    :cond_2
    move v0, v1

    .line 53
    :goto_0
    iget-boolean v2, p1, Leir;->a:Z

    .line 54
    .line 55
    if-eqz v2, :cond_3

    .line 56
    .line 57
    const/high16 v2, 0x3f800000    # 1.0f

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_3
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 61
    .line 62
    iget-object v2, v2, Lekl;->a:Leje;

    .line 63
    .line 64
    iget-object v2, v2, Leje;->f:Leip;

    .line 65
    .line 66
    invoke-virtual {v2}, Leip;->g()F

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    :goto_1
    invoke-direct {p0, p1}, Lekp;->p(Lejn;)Lekl;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    iput-object v3, p0, Lekp;->f:Lekl;

    .line 75
    .line 76
    new-instance v3, Landroid/graphics/Matrix;

    .line 77
    .line 78
    invoke-direct {v3}, Landroid/graphics/Matrix;-><init>()V

    .line 79
    .line 80
    .line 81
    iget v4, p2, Lekg;->a:F

    .line 82
    .line 83
    iget p2, p2, Lekg;->b:F

    .line 84
    .line 85
    invoke-virtual {v3, v4, p2}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 86
    .line 87
    .line 88
    invoke-virtual {v3, v0}, Landroid/graphics/Matrix;->preRotate(F)Z

    .line 89
    .line 90
    .line 91
    invoke-virtual {v3, v2, v2}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 92
    .line 93
    .line 94
    iget-object p2, p1, Leir;->b:Leip;

    .line 95
    .line 96
    if-eqz p2, :cond_4

    .line 97
    .line 98
    invoke-virtual {p2, p0}, Leip;->c(Lekp;)F

    .line 99
    .line 100
    .line 101
    move-result p2

    .line 102
    goto :goto_2

    .line 103
    :cond_4
    move p2, v1

    .line 104
    :goto_2
    iget-object v0, p1, Leir;->c:Leip;

    .line 105
    .line 106
    if-eqz v0, :cond_5

    .line 107
    .line 108
    invoke-virtual {v0, p0}, Leip;->d(Lekp;)F

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    goto :goto_3

    .line 113
    :cond_5
    move v0, v1

    .line 114
    :goto_3
    iget-object v2, p1, Leir;->d:Leip;

    .line 115
    .line 116
    const/high16 v4, 0x40400000    # 3.0f

    .line 117
    .line 118
    if-eqz v2, :cond_6

    .line 119
    .line 120
    invoke-virtual {v2, p0}, Leip;->c(Lekp;)F

    .line 121
    .line 122
    .line 123
    move-result v2

    .line 124
    goto :goto_4

    .line 125
    :cond_6
    move v2, v4

    .line 126
    :goto_4
    iget-object v5, p1, Leir;->e:Leip;

    .line 127
    .line 128
    if-eqz v5, :cond_7

    .line 129
    .line 130
    invoke-virtual {v5, p0}, Leip;->d(Lekp;)F

    .line 131
    .line 132
    .line 133
    move-result v4

    .line 134
    :cond_7
    neg-float v0, v0

    .line 135
    neg-float p2, p2

    .line 136
    iget-object v5, p1, Leir;->w:Leid;

    .line 137
    .line 138
    if-eqz v5, :cond_e

    .line 139
    .line 140
    iget v6, v5, Leid;->c:F

    .line 141
    .line 142
    div-float v6, v2, v6

    .line 143
    .line 144
    iget v5, v5, Leid;->d:F

    .line 145
    .line 146
    div-float v5, v4, v5

    .line 147
    .line 148
    iget-object v7, p1, Leir;->v:Leib;

    .line 149
    .line 150
    if-nez v7, :cond_8

    .line 151
    .line 152
    sget-object v7, Leib;->b:Leib;

    .line 153
    .line 154
    :cond_8
    sget-object v8, Leib;->a:Leib;

    .line 155
    .line 156
    invoke-virtual {v7, v8}, Leib;->equals(Ljava/lang/Object;)Z

    .line 157
    .line 158
    .line 159
    move-result v8

    .line 160
    const/4 v9, 0x2

    .line 161
    if-nez v8, :cond_a

    .line 162
    .line 163
    iget v8, v7, Leib;->d:I

    .line 164
    .line 165
    if-ne v8, v9, :cond_9

    .line 166
    .line 167
    invoke-static {v6, v5}, Ljava/lang/Math;->max(FF)F

    .line 168
    .line 169
    .line 170
    move-result v5

    .line 171
    goto :goto_5

    .line 172
    :cond_9
    invoke-static {v6, v5}, Ljava/lang/Math;->min(FF)F

    .line 173
    .line 174
    .line 175
    move-result v5

    .line 176
    :goto_5
    move v6, v5

    .line 177
    move v5, v6

    .line 178
    :cond_a
    mul-float/2addr v0, v5

    .line 179
    mul-float/2addr p2, v6

    .line 180
    invoke-virtual {v3, p2, v0}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 181
    .line 182
    .line 183
    iget-object p2, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 184
    .line 185
    invoke-virtual {p2, v3}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 186
    .line 187
    .line 188
    iget-object v0, p1, Leir;->w:Leid;

    .line 189
    .line 190
    iget v8, v0, Leid;->c:F

    .line 191
    .line 192
    mul-float/2addr v8, v6

    .line 193
    iget v0, v0, Leid;->d:F

    .line 194
    .line 195
    mul-float/2addr v0, v5

    .line 196
    iget-object v7, v7, Leib;->c:Leia;

    .line 197
    .line 198
    invoke-virtual {v7}, Leia;->ordinal()I

    .line 199
    .line 200
    .line 201
    move-result v10

    .line 202
    const/high16 v11, 0x40000000    # 2.0f

    .line 203
    .line 204
    if-eq v10, v9, :cond_c

    .line 205
    .line 206
    const/4 v9, 0x3

    .line 207
    if-eq v10, v9, :cond_b

    .line 208
    .line 209
    const/4 v9, 0x5

    .line 210
    if-eq v10, v9, :cond_c

    .line 211
    .line 212
    const/4 v9, 0x6

    .line 213
    if-eq v10, v9, :cond_b

    .line 214
    .line 215
    const/16 v9, 0x8

    .line 216
    .line 217
    if-eq v10, v9, :cond_c

    .line 218
    .line 219
    const/16 v9, 0x9

    .line 220
    .line 221
    if-eq v10, v9, :cond_b

    .line 222
    .line 223
    move v8, v1

    .line 224
    goto :goto_7

    .line 225
    :cond_b
    sub-float v8, v2, v8

    .line 226
    .line 227
    goto :goto_6

    .line 228
    :cond_c
    sub-float v8, v2, v8

    .line 229
    .line 230
    div-float/2addr v8, v11

    .line 231
    :goto_6
    neg-float v8, v8

    .line 232
    :goto_7
    invoke-virtual {v7}, Leia;->ordinal()I

    .line 233
    .line 234
    .line 235
    move-result v7

    .line 236
    sub-float v0, v4, v0

    .line 237
    .line 238
    packed-switch v7, :pswitch_data_0

    .line 239
    .line 240
    .line 241
    goto :goto_8

    .line 242
    :pswitch_0
    div-float/2addr v0, v11

    .line 243
    :pswitch_1
    neg-float v1, v0

    .line 244
    :goto_8
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 245
    .line 246
    iget-object v0, v0, Lekl;->a:Leje;

    .line 247
    .line 248
    iget-object v0, v0, Leje;->o:Ljava/lang/Boolean;

    .line 249
    .line 250
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 251
    .line 252
    .line 253
    move-result v0

    .line 254
    if-nez v0, :cond_d

    .line 255
    .line 256
    invoke-direct {p0, v8, v1, v2, v4}, Lekp;->K(FFFF)V

    .line 257
    .line 258
    .line 259
    :cond_d
    invoke-virtual {v3}, Landroid/graphics/Matrix;->reset()V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v3, v6, v5}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 263
    .line 264
    .line 265
    invoke-virtual {p2, v3}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 266
    .line 267
    .line 268
    goto :goto_9

    .line 269
    :cond_e
    invoke-virtual {v3, p2, v0}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 270
    .line 271
    .line 272
    iget-object p2, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 273
    .line 274
    invoke-virtual {p2, v3}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 275
    .line 276
    .line 277
    iget-object p2, p0, Lekp;->f:Lekl;

    .line 278
    .line 279
    iget-object p2, p2, Lekl;->a:Leje;

    .line 280
    .line 281
    iget-object p2, p2, Leje;->o:Ljava/lang/Boolean;

    .line 282
    .line 283
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 284
    .line 285
    .line 286
    move-result p2

    .line 287
    if-nez p2, :cond_f

    .line 288
    .line 289
    invoke-direct {p0, v1, v1, v2, v4}, Lekp;->K(FFFF)V

    .line 290
    .line 291
    .line 292
    :cond_f
    :goto_9
    invoke-direct {p0}, Lekp;->R()Z

    .line 293
    .line 294
    .line 295
    move-result p2

    .line 296
    const/4 v0, 0x0

    .line 297
    invoke-direct {p0, p1, v0}, Lekp;->H(Lejj;Z)V

    .line 298
    .line 299
    .line 300
    if-eqz p2, :cond_10

    .line 301
    .line 302
    invoke-direct {p0}, Lekp;->Z()V

    .line 303
    .line 304
    .line 305
    :cond_10
    invoke-direct {p0}, Lekp;->L()V

    .line 306
    .line 307
    .line 308
    return-void

    .line 309
    :pswitch_data_0
    .packed-switch 0x4
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_1
        :pswitch_1
        :pswitch_1
    .end packed-switch
.end method

.method private final J(Leil;)V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    iget-object v2, v1, Lekp;->f:Lekl;

    .line 6
    .line 7
    iget-object v2, v2, Lekl;->a:Leje;

    .line 8
    .line 9
    iget-object v3, v2, Leje;->p:Ljava/lang/String;

    .line 10
    .line 11
    if-nez v3, :cond_0

    .line 12
    .line 13
    iget-object v4, v2, Leje;->q:Ljava/lang/String;

    .line 14
    .line 15
    if-nez v4, :cond_0

    .line 16
    .line 17
    iget-object v2, v2, Leje;->r:Ljava/lang/String;

    .line 18
    .line 19
    if-eqz v2, :cond_13

    .line 20
    .line 21
    :cond_0
    const-string v2, "Marker reference \'%s\' not found"

    .line 22
    .line 23
    const/4 v6, 0x0

    .line 24
    const/4 v7, 0x1

    .line 25
    const/4 v8, 0x0

    .line 26
    if-eqz v3, :cond_2

    .line 27
    .line 28
    iget-object v4, v0, Leil;->t:Leke;

    .line 29
    .line 30
    invoke-virtual {v4, v3}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    if-eqz v3, :cond_1

    .line 35
    .line 36
    check-cast v3, Leir;

    .line 37
    .line 38
    move-object v9, v3

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iget-object v3, v1, Lekp;->f:Lekl;

    .line 41
    .line 42
    iget-object v3, v3, Lekl;->a:Leje;

    .line 43
    .line 44
    iget-object v3, v3, Leje;->p:Ljava/lang/String;

    .line 45
    .line 46
    new-array v4, v7, [Ljava/lang/Object;

    .line 47
    .line 48
    aput-object v3, v4, v6

    .line 49
    .line 50
    invoke-static {v2, v4}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :cond_2
    move-object v9, v8

    .line 54
    :goto_0
    iget-object v3, v1, Lekp;->f:Lekl;

    .line 55
    .line 56
    iget-object v3, v3, Lekl;->a:Leje;

    .line 57
    .line 58
    iget-object v3, v3, Leje;->q:Ljava/lang/String;

    .line 59
    .line 60
    if-eqz v3, :cond_4

    .line 61
    .line 62
    iget-object v4, v0, Leil;->t:Leke;

    .line 63
    .line 64
    invoke-virtual {v4, v3}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    if-eqz v3, :cond_3

    .line 69
    .line 70
    check-cast v3, Leir;

    .line 71
    .line 72
    move-object v10, v3

    .line 73
    goto :goto_1

    .line 74
    :cond_3
    iget-object v3, v1, Lekp;->f:Lekl;

    .line 75
    .line 76
    iget-object v3, v3, Lekl;->a:Leje;

    .line 77
    .line 78
    iget-object v3, v3, Leje;->q:Ljava/lang/String;

    .line 79
    .line 80
    new-array v4, v7, [Ljava/lang/Object;

    .line 81
    .line 82
    aput-object v3, v4, v6

    .line 83
    .line 84
    invoke-static {v2, v4}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    :cond_4
    move-object v10, v8

    .line 88
    :goto_1
    iget-object v3, v1, Lekp;->f:Lekl;

    .line 89
    .line 90
    iget-object v3, v3, Lekl;->a:Leje;

    .line 91
    .line 92
    iget-object v3, v3, Leje;->r:Ljava/lang/String;

    .line 93
    .line 94
    if-eqz v3, :cond_6

    .line 95
    .line 96
    iget-object v4, v0, Leil;->t:Leke;

    .line 97
    .line 98
    invoke-virtual {v4, v3}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    if-eqz v3, :cond_5

    .line 103
    .line 104
    check-cast v3, Leir;

    .line 105
    .line 106
    move-object v11, v3

    .line 107
    goto :goto_2

    .line 108
    :cond_5
    iget-object v3, v1, Lekp;->f:Lekl;

    .line 109
    .line 110
    iget-object v3, v3, Lekl;->a:Leje;

    .line 111
    .line 112
    iget-object v3, v3, Leje;->r:Ljava/lang/String;

    .line 113
    .line 114
    new-array v4, v7, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object v3, v4, v6

    .line 117
    .line 118
    invoke-static {v2, v4}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    :cond_6
    move-object v11, v8

    .line 122
    :goto_2
    instance-of v2, v0, Leiv;

    .line 123
    .line 124
    if-eqz v2, :cond_7

    .line 125
    .line 126
    new-instance v2, Lekf;

    .line 127
    .line 128
    check-cast v0, Leiv;

    .line 129
    .line 130
    iget-object v0, v0, Leiv;->a:Leiw;

    .line 131
    .line 132
    invoke-direct {v2, v1, v0}, Lekf;-><init>(Lekp;Leiw;)V

    .line 133
    .line 134
    .line 135
    iget-object v0, v2, Lekf;->a:Ljava/util/List;

    .line 136
    .line 137
    move/from16 v16, v7

    .line 138
    .line 139
    goto/16 :goto_8

    .line 140
    .line 141
    :cond_7
    instance-of v2, v0, Leiq;

    .line 142
    .line 143
    const/4 v12, 0x2

    .line 144
    const/4 v13, 0x0

    .line 145
    if-eqz v2, :cond_c

    .line 146
    .line 147
    check-cast v0, Leiq;

    .line 148
    .line 149
    iget-object v2, v0, Leiq;->a:Leip;

    .line 150
    .line 151
    if-eqz v2, :cond_8

    .line 152
    .line 153
    invoke-virtual {v2, v1}, Leip;->c(Lekp;)F

    .line 154
    .line 155
    .line 156
    move-result v2

    .line 157
    goto :goto_3

    .line 158
    :cond_8
    move v2, v13

    .line 159
    :goto_3
    iget-object v3, v0, Leiq;->b:Leip;

    .line 160
    .line 161
    if-eqz v3, :cond_9

    .line 162
    .line 163
    invoke-virtual {v3, v1}, Leip;->d(Lekp;)F

    .line 164
    .line 165
    .line 166
    move-result v3

    .line 167
    goto :goto_4

    .line 168
    :cond_9
    move v3, v13

    .line 169
    :goto_4
    iget-object v4, v0, Leiq;->c:Leip;

    .line 170
    .line 171
    if-eqz v4, :cond_a

    .line 172
    .line 173
    invoke-virtual {v4, v1}, Leip;->c(Lekp;)F

    .line 174
    .line 175
    .line 176
    move-result v4

    .line 177
    move v14, v4

    .line 178
    goto :goto_5

    .line 179
    :cond_a
    move v14, v13

    .line 180
    :goto_5
    iget-object v0, v0, Leiq;->d:Leip;

    .line 181
    .line 182
    if-eqz v0, :cond_b

    .line 183
    .line 184
    invoke-virtual {v0, v1}, Leip;->d(Lekp;)F

    .line 185
    .line 186
    .line 187
    move-result v13

    .line 188
    :cond_b
    new-instance v15, Ljava/util/ArrayList;

    .line 189
    .line 190
    invoke-direct {v15, v12}, Ljava/util/ArrayList;-><init>(I)V

    .line 191
    .line 192
    .line 193
    sub-float v4, v14, v2

    .line 194
    .line 195
    sub-float v5, v13, v3

    .line 196
    .line 197
    new-instance v0, Lekg;

    .line 198
    .line 199
    invoke-direct/range {v0 .. v5}, Lekg;-><init>(Lekp;FFFF)V

    .line 200
    .line 201
    .line 202
    invoke-interface {v15, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    new-instance v0, Lekg;

    .line 206
    .line 207
    move-object/from16 v1, p0

    .line 208
    .line 209
    move v3, v13

    .line 210
    move v2, v14

    .line 211
    invoke-direct/range {v0 .. v5}, Lekg;-><init>(Lekp;FFFF)V

    .line 212
    .line 213
    .line 214
    invoke-interface {v15, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move/from16 v16, v7

    .line 218
    .line 219
    move-object v0, v15

    .line 220
    goto/16 :goto_8

    .line 221
    .line 222
    :cond_c
    move-object v14, v0

    .line 223
    check-cast v14, Leiz;

    .line 224
    .line 225
    iget-object v0, v14, Leiz;->a:[F

    .line 226
    .line 227
    array-length v15, v0

    .line 228
    if-ge v15, v12, :cond_d

    .line 229
    .line 230
    move-object/from16 v1, p0

    .line 231
    .line 232
    move/from16 v16, v7

    .line 233
    .line 234
    move-object v0, v8

    .line 235
    goto/16 :goto_8

    .line 236
    .line 237
    :cond_d
    new-instance v0, Ljava/util/ArrayList;

    .line 238
    .line 239
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 240
    .line 241
    .line 242
    move-object v1, v0

    .line 243
    new-instance v0, Lekg;

    .line 244
    .line 245
    iget-object v2, v14, Leiz;->a:[F

    .line 246
    .line 247
    move-object v3, v2

    .line 248
    aget v2, v3, v6

    .line 249
    .line 250
    aget v3, v3, v7

    .line 251
    .line 252
    const/4 v4, 0x0

    .line 253
    const/4 v5, 0x0

    .line 254
    move/from16 v16, v7

    .line 255
    .line 256
    move-object v7, v1

    .line 257
    move-object/from16 v1, p0

    .line 258
    .line 259
    invoke-direct/range {v0 .. v5}, Lekg;-><init>(Lekp;FFFF)V

    .line 260
    .line 261
    .line 262
    move v1, v13

    .line 263
    :goto_6
    if-ge v12, v15, :cond_e

    .line 264
    .line 265
    iget-object v1, v14, Leiz;->a:[F

    .line 266
    .line 267
    aget v2, v1, v12

    .line 268
    .line 269
    add-int/lit8 v3, v12, 0x1

    .line 270
    .line 271
    aget v3, v1, v3

    .line 272
    .line 273
    invoke-virtual {v0, v2, v3}, Lekg;->b(FF)V

    .line 274
    .line 275
    .line 276
    invoke-interface {v7, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 277
    .line 278
    .line 279
    iget v1, v0, Lekg;->a:F

    .line 280
    .line 281
    sub-float v4, v2, v1

    .line 282
    .line 283
    iget v0, v0, Lekg;->b:F

    .line 284
    .line 285
    sub-float v5, v3, v0

    .line 286
    .line 287
    new-instance v0, Lekg;

    .line 288
    .line 289
    move-object/from16 v1, p0

    .line 290
    .line 291
    invoke-direct/range {v0 .. v5}, Lekg;-><init>(Lekp;FFFF)V

    .line 292
    .line 293
    .line 294
    add-int/lit8 v12, v12, 0x2

    .line 295
    .line 296
    move v13, v2

    .line 297
    move v1, v3

    .line 298
    goto :goto_6

    .line 299
    :cond_e
    instance-of v2, v14, Leja;

    .line 300
    .line 301
    if-eqz v2, :cond_10

    .line 302
    .line 303
    iget-object v2, v14, Leiz;->a:[F

    .line 304
    .line 305
    move-object v3, v2

    .line 306
    aget v2, v3, v6

    .line 307
    .line 308
    cmpl-float v4, v13, v2

    .line 309
    .line 310
    if-eqz v4, :cond_f

    .line 311
    .line 312
    aget v3, v3, v16

    .line 313
    .line 314
    cmpl-float v1, v1, v3

    .line 315
    .line 316
    if-eqz v1, :cond_f

    .line 317
    .line 318
    invoke-virtual {v0, v2, v3}, Lekg;->b(FF)V

    .line 319
    .line 320
    .line 321
    invoke-interface {v7, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 322
    .line 323
    .line 324
    iget v1, v0, Lekg;->a:F

    .line 325
    .line 326
    sub-float v4, v2, v1

    .line 327
    .line 328
    iget v0, v0, Lekg;->b:F

    .line 329
    .line 330
    sub-float v5, v3, v0

    .line 331
    .line 332
    new-instance v0, Lekg;

    .line 333
    .line 334
    move-object/from16 v1, p0

    .line 335
    .line 336
    invoke-direct/range {v0 .. v5}, Lekg;-><init>(Lekp;FFFF)V

    .line 337
    .line 338
    .line 339
    invoke-interface {v7, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v2

    .line 343
    check-cast v2, Lekg;

    .line 344
    .line 345
    invoke-virtual {v0, v2}, Lekg;->a(Lekg;)V

    .line 346
    .line 347
    .line 348
    invoke-interface {v7, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 349
    .line 350
    .line 351
    invoke-interface {v7, v6, v0}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    goto :goto_7

    .line 355
    :cond_f
    move-object/from16 v1, p0

    .line 356
    .line 357
    goto :goto_7

    .line 358
    :cond_10
    move-object/from16 v1, p0

    .line 359
    .line 360
    invoke-interface {v7, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 361
    .line 362
    .line 363
    :goto_7
    move-object v0, v7

    .line 364
    :goto_8
    if-eqz v0, :cond_13

    .line 365
    .line 366
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 367
    .line 368
    .line 369
    move-result v2

    .line 370
    if-eqz v2, :cond_13

    .line 371
    .line 372
    iget-object v3, v1, Lekp;->f:Lekl;

    .line 373
    .line 374
    iget-object v3, v3, Lekl;->a:Leje;

    .line 375
    .line 376
    iput-object v8, v3, Leje;->r:Ljava/lang/String;

    .line 377
    .line 378
    iput-object v8, v3, Leje;->q:Ljava/lang/String;

    .line 379
    .line 380
    iput-object v8, v3, Leje;->p:Ljava/lang/String;

    .line 381
    .line 382
    if-eqz v9, :cond_11

    .line 383
    .line 384
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    move-result-object v3

    .line 388
    check-cast v3, Lekg;

    .line 389
    .line 390
    invoke-direct {v1, v9, v3}, Lekp;->I(Leir;Lekg;)V

    .line 391
    .line 392
    .line 393
    :cond_11
    if-eqz v10, :cond_12

    .line 394
    .line 395
    add-int/lit8 v3, v2, -0x1

    .line 396
    .line 397
    move/from16 v7, v16

    .line 398
    .line 399
    :goto_9
    if-ge v7, v3, :cond_12

    .line 400
    .line 401
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    move-result-object v4

    .line 405
    check-cast v4, Lekg;

    .line 406
    .line 407
    invoke-direct {v1, v10, v4}, Lekp;->I(Leir;Lekg;)V

    .line 408
    .line 409
    .line 410
    add-int/lit8 v7, v7, 0x1

    .line 411
    .line 412
    goto :goto_9

    .line 413
    :cond_12
    if-eqz v11, :cond_13

    .line 414
    .line 415
    add-int/lit8 v2, v2, -0x1

    .line 416
    .line 417
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    check-cast v0, Lekg;

    .line 422
    .line 423
    invoke-direct {v1, v11, v0}, Lekp;->I(Leir;Lekg;)V

    .line 424
    .line 425
    .line 426
    :cond_13
    return-void
.end method

.method private final K(FFFF)V
    .locals 1

    .line 1
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object v0, v0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget-object v0, v0, Leje;->L:Lcsv;

    .line 6
    .line 7
    add-float/2addr p4, p2

    .line 8
    add-float/2addr p3, p1

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, v0, Lcsv;->d:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Leip;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    add-float/2addr p1, v0

    .line 20
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 21
    .line 22
    iget-object v0, v0, Lekl;->a:Leje;

    .line 23
    .line 24
    iget-object v0, v0, Leje;->L:Lcsv;

    .line 25
    .line 26
    iget-object v0, v0, Lcsv;->c:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v0, Leip;

    .line 29
    .line 30
    invoke-virtual {v0, p0}, Leip;->d(Lekp;)F

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    add-float/2addr p2, v0

    .line 35
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 36
    .line 37
    iget-object v0, v0, Lekl;->a:Leje;

    .line 38
    .line 39
    iget-object v0, v0, Leje;->L:Lcsv;

    .line 40
    .line 41
    iget-object v0, v0, Lcsv;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v0, Leip;

    .line 44
    .line 45
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    sub-float/2addr p3, v0

    .line 50
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 51
    .line 52
    iget-object v0, v0, Lekl;->a:Leje;

    .line 53
    .line 54
    iget-object v0, v0, Leje;->L:Lcsv;

    .line 55
    .line 56
    iget-object v0, v0, Lcsv;->b:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v0, Leip;

    .line 59
    .line 60
    invoke-virtual {v0, p0}, Leip;->d(Lekp;)F

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    sub-float/2addr p4, v0

    .line 65
    :cond_0
    iget-object p0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 66
    .line 67
    invoke-virtual {p0, p1, p2, p3, p4}, Landroid/graphics/Canvas;->clipRect(FFFF)Z

    .line 68
    .line 69
    .line 70
    return-void
.end method

.method private final L()V
    .locals 1

    .line 1
    iget-object v0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/graphics/Canvas;->restore()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lekp;->g:Ljava/util/Stack;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/util/Stack;->pop()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lekl;

    .line 13
    .line 14
    iput-object v0, p0, Lekp;->f:Lekl;

    .line 15
    .line 16
    return-void
.end method

.method private final M()V
    .locals 2

    .line 1
    iget-object v0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/graphics/Canvas;->save()I

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lekp;->g:Ljava/util/Stack;

    .line 7
    .line 8
    iget-object v1, p0, Lekp;->f:Lekl;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/util/Stack;->push(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 14
    .line 15
    invoke-virtual {v0}, Lekl;->clone()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lekl;

    .line 20
    .line 21
    iput-object v0, p0, Lekp;->f:Lekl;

    .line 22
    .line 23
    return-void
.end method

.method private final N(Lejk;)V
    .locals 8

    .line 1
    iget-object v0, p1, Lejk;->u:Lejj;

    .line 2
    .line 3
    if-eqz v0, :cond_9

    .line 4
    .line 5
    iget-object v0, p1, Lejk;->n:Leid;

    .line 6
    .line 7
    if-eqz v0, :cond_9

    .line 8
    .line 9
    new-instance v0, Landroid/graphics/Matrix;

    .line 10
    .line 11
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 12
    .line 13
    .line 14
    iget-object v1, p0, Lekp;->i:Ljava/util/Stack;

    .line 15
    .line 16
    invoke-virtual {v1}, Ljava/util/Stack;->peek()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Landroid/graphics/Matrix;

    .line 21
    .line 22
    invoke-virtual {v1, v0}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_9

    .line 27
    .line 28
    iget-object v1, p1, Lejk;->n:Leid;

    .line 29
    .line 30
    iget v2, v1, Leid;->a:F

    .line 31
    .line 32
    iget v3, v1, Leid;->b:F

    .line 33
    .line 34
    invoke-virtual {v1}, Leid;->a()F

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    const/16 v4, 0x8

    .line 39
    .line 40
    new-array v4, v4, [F

    .line 41
    .line 42
    const/4 v5, 0x2

    .line 43
    aput v1, v4, v5

    .line 44
    .line 45
    iget-object v1, p1, Lejk;->n:Leid;

    .line 46
    .line 47
    iget v6, v1, Leid;->b:F

    .line 48
    .line 49
    invoke-virtual {v1}, Leid;->a()F

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    const/4 v7, 0x4

    .line 54
    aput v1, v4, v7

    .line 55
    .line 56
    iget-object v1, p1, Lejk;->n:Leid;

    .line 57
    .line 58
    invoke-virtual {v1}, Leid;->b()F

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    const/4 v7, 0x5

    .line 63
    aput v1, v4, v7

    .line 64
    .line 65
    iget-object p1, p1, Lejk;->n:Leid;

    .line 66
    .line 67
    iget v1, p1, Leid;->a:F

    .line 68
    .line 69
    invoke-virtual {p1}, Leid;->b()F

    .line 70
    .line 71
    .line 72
    move-result p1

    .line 73
    const/4 v7, 0x0

    .line 74
    aput v2, v4, v7

    .line 75
    .line 76
    const/4 v2, 0x1

    .line 77
    aput v3, v4, v2

    .line 78
    .line 79
    const/4 v3, 0x3

    .line 80
    aput v6, v4, v3

    .line 81
    .line 82
    const/4 v3, 0x6

    .line 83
    aput v1, v4, v3

    .line 84
    .line 85
    const/4 v1, 0x7

    .line 86
    aput p1, v4, v1

    .line 87
    .line 88
    iget-object p1, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 89
    .line 90
    invoke-virtual {p1}, Landroid/graphics/Canvas;->getMatrix()Landroid/graphics/Matrix;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-virtual {v0, p1}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 95
    .line 96
    .line 97
    invoke-virtual {v0, v4}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 98
    .line 99
    .line 100
    new-instance p1, Landroid/graphics/RectF;

    .line 101
    .line 102
    aget v0, v4, v7

    .line 103
    .line 104
    aget v1, v4, v2

    .line 105
    .line 106
    invoke-direct {p1, v0, v1, v0, v1}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 107
    .line 108
    .line 109
    :goto_0
    if-gt v5, v3, :cond_4

    .line 110
    .line 111
    aget v0, v4, v5

    .line 112
    .line 113
    iget v1, p1, Landroid/graphics/RectF;->left:F

    .line 114
    .line 115
    cmpg-float v0, v0, v1

    .line 116
    .line 117
    if-gez v0, :cond_0

    .line 118
    .line 119
    aget v0, v4, v5

    .line 120
    .line 121
    iput v0, p1, Landroid/graphics/RectF;->left:F

    .line 122
    .line 123
    :cond_0
    aget v0, v4, v5

    .line 124
    .line 125
    iget v1, p1, Landroid/graphics/RectF;->right:F

    .line 126
    .line 127
    cmpl-float v0, v0, v1

    .line 128
    .line 129
    if-lez v0, :cond_1

    .line 130
    .line 131
    aget v0, v4, v5

    .line 132
    .line 133
    iput v0, p1, Landroid/graphics/RectF;->right:F

    .line 134
    .line 135
    :cond_1
    add-int/lit8 v0, v5, 0x1

    .line 136
    .line 137
    aget v1, v4, v0

    .line 138
    .line 139
    iget v2, p1, Landroid/graphics/RectF;->top:F

    .line 140
    .line 141
    cmpg-float v1, v1, v2

    .line 142
    .line 143
    if-gez v1, :cond_2

    .line 144
    .line 145
    aget v1, v4, v0

    .line 146
    .line 147
    iput v1, p1, Landroid/graphics/RectF;->top:F

    .line 148
    .line 149
    :cond_2
    aget v1, v4, v0

    .line 150
    .line 151
    iget v2, p1, Landroid/graphics/RectF;->bottom:F

    .line 152
    .line 153
    cmpl-float v1, v1, v2

    .line 154
    .line 155
    if-lez v1, :cond_3

    .line 156
    .line 157
    aget v0, v4, v0

    .line 158
    .line 159
    iput v0, p1, Landroid/graphics/RectF;->bottom:F

    .line 160
    .line 161
    :cond_3
    add-int/lit8 v5, v5, 0x2

    .line 162
    .line 163
    goto :goto_0

    .line 164
    :cond_4
    iget-object p0, p0, Lekp;->h:Ljava/util/Stack;

    .line 165
    .line 166
    invoke-virtual {p0}, Ljava/util/Stack;->peek()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    check-cast p0, Lejk;

    .line 171
    .line 172
    iget-object v0, p0, Lejk;->n:Leid;

    .line 173
    .line 174
    iget v1, p1, Landroid/graphics/RectF;->left:F

    .line 175
    .line 176
    if-nez v0, :cond_5

    .line 177
    .line 178
    iget v0, p1, Landroid/graphics/RectF;->top:F

    .line 179
    .line 180
    iget v2, p1, Landroid/graphics/RectF;->right:F

    .line 181
    .line 182
    iget p1, p1, Landroid/graphics/RectF;->bottom:F

    .line 183
    .line 184
    invoke-static {v1, v0, v2, p1}, Leid;->c(FFFF)Leid;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    iput-object p1, p0, Lejk;->n:Leid;

    .line 189
    .line 190
    goto :goto_3

    .line 191
    :cond_5
    iget p0, p1, Landroid/graphics/RectF;->top:F

    .line 192
    .line 193
    iget v2, p1, Landroid/graphics/RectF;->right:F

    .line 194
    .line 195
    iget p1, p1, Landroid/graphics/RectF;->bottom:F

    .line 196
    .line 197
    invoke-static {v1, p0, v2, p1}, Leid;->c(FFFF)Leid;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    iget p1, p0, Leid;->a:F

    .line 202
    .line 203
    iget v1, v0, Leid;->a:F

    .line 204
    .line 205
    cmpg-float v2, p1, v1

    .line 206
    .line 207
    if-gez v2, :cond_6

    .line 208
    .line 209
    iput p1, v0, Leid;->a:F

    .line 210
    .line 211
    goto :goto_1

    .line 212
    :cond_6
    move p1, v1

    .line 213
    :goto_1
    iget v1, p0, Leid;->b:F

    .line 214
    .line 215
    iget v2, v0, Leid;->b:F

    .line 216
    .line 217
    cmpg-float v3, v1, v2

    .line 218
    .line 219
    if-gez v3, :cond_7

    .line 220
    .line 221
    iput v1, v0, Leid;->b:F

    .line 222
    .line 223
    goto :goto_2

    .line 224
    :cond_7
    move v1, v2

    .line 225
    :goto_2
    invoke-virtual {p0}, Leid;->a()F

    .line 226
    .line 227
    .line 228
    move-result v2

    .line 229
    invoke-virtual {v0}, Leid;->a()F

    .line 230
    .line 231
    .line 232
    move-result v3

    .line 233
    cmpl-float v2, v2, v3

    .line 234
    .line 235
    if-lez v2, :cond_8

    .line 236
    .line 237
    invoke-virtual {p0}, Leid;->a()F

    .line 238
    .line 239
    .line 240
    move-result v2

    .line 241
    sub-float/2addr v2, p1

    .line 242
    iput v2, v0, Leid;->c:F

    .line 243
    .line 244
    :cond_8
    invoke-virtual {p0}, Leid;->b()F

    .line 245
    .line 246
    .line 247
    move-result p1

    .line 248
    invoke-virtual {v0}, Leid;->b()F

    .line 249
    .line 250
    .line 251
    move-result v2

    .line 252
    cmpl-float p1, p1, v2

    .line 253
    .line 254
    if-lez p1, :cond_9

    .line 255
    .line 256
    invoke-virtual {p0}, Leid;->b()F

    .line 257
    .line 258
    .line 259
    move-result p0

    .line 260
    sub-float/2addr p0, v1

    .line 261
    iput p0, v0, Leid;->d:F

    .line 262
    .line 263
    :cond_9
    :goto_3
    return-void
.end method

.method private final O(Lekl;Lejl;)V
    .locals 8

    .line 1
    iget-object v0, p2, Lejl;->u:Lejj;

    .line 2
    .line 3
    iget-object v1, p1, Lekl;->a:Leje;

    .line 4
    .line 5
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 6
    .line 7
    iput-object v2, v1, Leje;->s:Ljava/lang/Boolean;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 15
    .line 16
    :goto_0
    iput-object v0, v1, Leje;->o:Ljava/lang/Boolean;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-object v0, v1, Leje;->L:Lcsv;

    .line 20
    .line 21
    iput-object v0, v1, Leje;->w:Ljava/lang/String;

    .line 22
    .line 23
    const/high16 v2, 0x3f800000    # 1.0f

    .line 24
    .line 25
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    iput-object v2, v1, Leje;->j:Ljava/lang/Float;

    .line 30
    .line 31
    sget-object v3, Leig;->a:Leig;

    .line 32
    .line 33
    iput-object v3, v1, Leje;->u:Lejo;

    .line 34
    .line 35
    iput-object v2, v1, Leje;->v:Ljava/lang/Float;

    .line 36
    .line 37
    iput-object v0, v1, Leje;->x:Ljava/lang/String;

    .line 38
    .line 39
    iput-object v0, v1, Leje;->y:Lejo;

    .line 40
    .line 41
    iput-object v2, v1, Leje;->z:Ljava/lang/Float;

    .line 42
    .line 43
    iput-object v0, v1, Leje;->A:Lejo;

    .line 44
    .line 45
    iput-object v2, v1, Leje;->B:Ljava/lang/Float;

    .line 46
    .line 47
    const/4 v0, 0x1

    .line 48
    iput v0, v1, Leje;->K:I

    .line 49
    .line 50
    iget-object v1, p2, Lejl;->q:Leje;

    .line 51
    .line 52
    if-eqz v1, :cond_1

    .line 53
    .line 54
    invoke-virtual {p0, p1, v1}, Lekp;->g(Lekl;Leje;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    iget-object v1, p0, Lekp;->e:Leke;

    .line 58
    .line 59
    iget-object v1, v1, Leke;->c:Lehv;

    .line 60
    .line 61
    iget-object v1, v1, Lehv;->a:Ljava/util/List;

    .line 62
    .line 63
    if-eqz v1, :cond_5

    .line 64
    .line 65
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-nez v1, :cond_5

    .line 70
    .line 71
    iget-object v1, p0, Lekp;->e:Leke;

    .line 72
    .line 73
    iget-object v1, v1, Leke;->c:Lehv;

    .line 74
    .line 75
    iget-object v1, v1, Lehv;->a:Ljava/util/List;

    .line 76
    .line 77
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v2

    .line 85
    if-eqz v2, :cond_5

    .line 86
    .line 87
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    check-cast v2, Lehu;

    .line 92
    .line 93
    iget-object v3, v2, Lehu;->a:Lehw;

    .line 94
    .line 95
    new-instance v4, Ljava/util/ArrayList;

    .line 96
    .line 97
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 98
    .line 99
    .line 100
    iget-object v5, p2, Lejl;->u:Lejj;

    .line 101
    .line 102
    :goto_2
    const/4 v6, 0x0

    .line 103
    if-eqz v5, :cond_2

    .line 104
    .line 105
    invoke-interface {v4, v6, v5}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    check-cast v5, Lejn;

    .line 109
    .line 110
    iget-object v5, v5, Lejn;->u:Lejj;

    .line 111
    .line 112
    goto :goto_2

    .line 113
    :cond_2
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 114
    .line 115
    .line 116
    move-result v5

    .line 117
    add-int/lit8 v5, v5, -0x1

    .line 118
    .line 119
    invoke-virtual {v3}, Lehw;->a()I

    .line 120
    .line 121
    .line 122
    move-result v7

    .line 123
    if-ne v7, v0, :cond_3

    .line 124
    .line 125
    invoke-virtual {v3, v6}, Lehw;->b(I)Lehx;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    invoke-static {v3, v4, v5, p2}, Lkur;->c(Lehx;Ljava/util/List;ILejl;)Z

    .line 130
    .line 131
    .line 132
    move-result v3

    .line 133
    goto :goto_3

    .line 134
    :cond_3
    invoke-virtual {v3}, Lehw;->a()I

    .line 135
    .line 136
    .line 137
    move-result v6

    .line 138
    add-int/lit8 v6, v6, -0x1

    .line 139
    .line 140
    invoke-static {v3, v6, v4, v5, p2}, Lkur;->b(Lehw;ILjava/util/List;ILejl;)Z

    .line 141
    .line 142
    .line 143
    move-result v3

    .line 144
    :goto_3
    if-eqz v3, :cond_4

    .line 145
    .line 146
    iget-object v2, v2, Lehu;->b:Leje;

    .line 147
    .line 148
    invoke-virtual {p0, p1, v2}, Lekp;->g(Lekl;Leje;)V

    .line 149
    .line 150
    .line 151
    :cond_4
    goto :goto_1

    .line 152
    :cond_5
    iget-object p2, p2, Lejl;->r:Leje;

    .line 153
    .line 154
    if-eqz p2, :cond_6

    .line 155
    .line 156
    invoke-virtual {p0, p1, p2}, Lekp;->g(Lekl;Leje;)V

    .line 157
    .line 158
    .line 159
    :cond_6
    return-void
.end method

.method private final P()V
    .locals 3

    .line 1
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object v0, v0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget-object v1, v0, Leje;->A:Lejo;

    .line 6
    .line 7
    instance-of v2, v1, Leig;

    .line 8
    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    check-cast v1, Leig;

    .line 12
    .line 13
    iget v1, v1, Leig;->b:I

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    instance-of v1, v1, Leih;

    .line 17
    .line 18
    if-eqz v1, :cond_2

    .line 19
    .line 20
    iget-object v1, v0, Leje;->k:Leig;

    .line 21
    .line 22
    iget v1, v1, Leig;->b:I

    .line 23
    .line 24
    :goto_0
    iget-object v0, v0, Leje;->B:Ljava/lang/Float;

    .line 25
    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    invoke-static {v0}, Lekp;->W(F)I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    shl-int/lit8 v0, v0, 0x18

    .line 37
    .line 38
    or-int/2addr v1, v0

    .line 39
    :cond_1
    iget-object p0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 40
    .line 41
    invoke-virtual {p0, v1}, Landroid/graphics/Canvas;->drawColor(I)V

    .line 42
    .line 43
    .line 44
    :cond_2
    return-void
.end method

.method private final Q()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object p0, p0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget-object p0, p0, Leje;->s:Ljava/lang/Boolean;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x1

    .line 15
    :goto_0
    return p0
.end method

.method private final R()Z
    .locals 4

    .line 1
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object v1, v0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget-object v1, v1, Leje;->x:Ljava/lang/String;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    iget-boolean v0, v0, Lekl;->i:Z

    .line 11
    .line 12
    new-array v0, v2, [Ljava/lang/Object;

    .line 13
    .line 14
    const-string v1, "Masks are not supported when using getPicture()"

    .line 15
    .line 16
    invoke-static {v1, v0}, Lekp;->h(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 20
    .line 21
    iget-object v0, v0, Lekl;->a:Leje;

    .line 22
    .line 23
    iget-object v0, v0, Leje;->j:Ljava/lang/Float;

    .line 24
    .line 25
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    const/high16 v1, 0x3f800000    # 1.0f

    .line 30
    .line 31
    cmpg-float v0, v0, v1

    .line 32
    .line 33
    if-ltz v0, :cond_1

    .line 34
    .line 35
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 36
    .line 37
    iget-object v0, p0, Lekl;->a:Leje;

    .line 38
    .line 39
    iget-object v0, v0, Leje;->x:Ljava/lang/String;

    .line 40
    .line 41
    if-eqz v0, :cond_3

    .line 42
    .line 43
    iget-boolean p0, p0, Lekl;->i:Z

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    iget-object v0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 47
    .line 48
    iget-object v1, p0, Lekp;->f:Lekl;

    .line 49
    .line 50
    iget-object v1, v1, Lekl;->a:Leje;

    .line 51
    .line 52
    iget-object v1, v1, Leje;->j:Ljava/lang/Float;

    .line 53
    .line 54
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    invoke-static {v1}, Lekp;->W(F)I

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    const/16 v2, 0x1f

    .line 63
    .line 64
    const/4 v3, 0x0

    .line 65
    invoke-virtual {v0, v3, v1, v2}, Landroid/graphics/Canvas;->saveLayerAlpha(Landroid/graphics/RectF;II)I

    .line 66
    .line 67
    .line 68
    iget-object v0, p0, Lekp;->g:Ljava/util/Stack;

    .line 69
    .line 70
    iget-object v1, p0, Lekp;->f:Lekl;

    .line 71
    .line 72
    invoke-virtual {v0, v1}, Ljava/util/Stack;->push(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 76
    .line 77
    invoke-virtual {v0}, Lekl;->clone()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Lekl;

    .line 82
    .line 83
    iput-object v0, p0, Lekp;->f:Lekl;

    .line 84
    .line 85
    iget-object p0, v0, Lekl;->a:Leje;

    .line 86
    .line 87
    iget-object p0, p0, Leje;->x:Ljava/lang/String;

    .line 88
    .line 89
    if-eqz p0, :cond_2

    .line 90
    .line 91
    iget-boolean p0, v0, Lekl;->i:Z

    .line 92
    .line 93
    :cond_2
    const/4 v2, 0x1

    .line 94
    :cond_3
    :goto_0
    return v2
.end method

.method private final S()I
    .locals 3

    .line 1
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object p0, p0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget v0, p0, Leje;->H:I

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    iget v0, p0, Leje;->I:I

    .line 11
    .line 12
    const/4 v2, 0x2

    .line 13
    if-eq v0, v2, :cond_0

    .line 14
    .line 15
    if-ne v0, v1, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x3

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget v1, p0, Leje;->I:I

    .line 20
    .line 21
    :cond_1
    :goto_0
    return v1
.end method

.method private static final T(Landroid/graphics/Path;)Leid;
    .locals 4

    .line 1
    new-instance v0, Landroid/graphics/RectF;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    invoke-virtual {p0, v0, v1}, Landroid/graphics/Path;->computeBounds(Landroid/graphics/RectF;Z)V

    .line 8
    .line 9
    .line 10
    new-instance p0, Leid;

    .line 11
    .line 12
    iget v1, v0, Landroid/graphics/RectF;->left:F

    .line 13
    .line 14
    iget v2, v0, Landroid/graphics/RectF;->top:F

    .line 15
    .line 16
    invoke-virtual {v0}, Landroid/graphics/RectF;->width()F

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    invoke-virtual {v0}, Landroid/graphics/RectF;->height()F

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-direct {p0, v1, v2, v3, v0}, Leid;-><init>(FFFF)V

    .line 25
    .line 26
    .line 27
    return-object p0
.end method

.method private static final U(Leid;Leid;Leib;)Landroid/graphics/Matrix;
    .locals 9

    .line 1
    new-instance v0, Landroid/graphics/Matrix;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p2, Leib;->c:Leia;

    .line 7
    .line 8
    if-eqz v1, :cond_5

    .line 9
    .line 10
    iget v2, p0, Leid;->c:F

    .line 11
    .line 12
    iget v3, p1, Leid;->c:F

    .line 13
    .line 14
    div-float/2addr v2, v3

    .line 15
    iget v3, p0, Leid;->d:F

    .line 16
    .line 17
    iget v4, p1, Leid;->d:F

    .line 18
    .line 19
    div-float/2addr v3, v4

    .line 20
    iget v4, p1, Leid;->a:F

    .line 21
    .line 22
    neg-float v4, v4

    .line 23
    iget v5, p1, Leid;->b:F

    .line 24
    .line 25
    neg-float v5, v5

    .line 26
    sget-object v6, Leib;->a:Leib;

    .line 27
    .line 28
    invoke-virtual {p2, v6}, Leib;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    if-nez v6, :cond_4

    .line 33
    .line 34
    iget p2, p2, Leib;->d:I

    .line 35
    .line 36
    const/4 v6, 0x2

    .line 37
    if-ne p2, v6, :cond_0

    .line 38
    .line 39
    invoke-static {v2, v3}, Ljava/lang/Math;->max(FF)F

    .line 40
    .line 41
    .line 42
    move-result p2

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    invoke-static {v2, v3}, Ljava/lang/Math;->min(FF)F

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    :goto_0
    iget v2, p0, Leid;->c:F

    .line 49
    .line 50
    div-float/2addr v2, p2

    .line 51
    iget v3, p0, Leid;->d:F

    .line 52
    .line 53
    div-float/2addr v3, p2

    .line 54
    invoke-virtual {v1}, Leia;->ordinal()I

    .line 55
    .line 56
    .line 57
    move-result v7

    .line 58
    const/high16 v8, 0x40000000    # 2.0f

    .line 59
    .line 60
    if-eq v7, v6, :cond_2

    .line 61
    .line 62
    const/4 v6, 0x3

    .line 63
    if-eq v7, v6, :cond_1

    .line 64
    .line 65
    const/4 v6, 0x5

    .line 66
    if-eq v7, v6, :cond_2

    .line 67
    .line 68
    const/4 v6, 0x6

    .line 69
    if-eq v7, v6, :cond_1

    .line 70
    .line 71
    const/16 v6, 0x8

    .line 72
    .line 73
    if-eq v7, v6, :cond_2

    .line 74
    .line 75
    const/16 v6, 0x9

    .line 76
    .line 77
    if-ne v7, v6, :cond_3

    .line 78
    .line 79
    :cond_1
    iget v6, p1, Leid;->c:F

    .line 80
    .line 81
    sub-float/2addr v6, v2

    .line 82
    goto :goto_1

    .line 83
    :cond_2
    iget v6, p1, Leid;->c:F

    .line 84
    .line 85
    sub-float/2addr v6, v2

    .line 86
    div-float/2addr v6, v8

    .line 87
    :goto_1
    sub-float/2addr v4, v6

    .line 88
    :cond_3
    invoke-virtual {v1}, Leia;->ordinal()I

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    packed-switch v1, :pswitch_data_0

    .line 93
    .line 94
    .line 95
    goto :goto_3

    .line 96
    :pswitch_0
    iget p1, p1, Leid;->d:F

    .line 97
    .line 98
    sub-float/2addr p1, v3

    .line 99
    goto :goto_2

    .line 100
    :pswitch_1
    iget p1, p1, Leid;->d:F

    .line 101
    .line 102
    sub-float/2addr p1, v3

    .line 103
    div-float/2addr p1, v8

    .line 104
    :goto_2
    sub-float/2addr v5, p1

    .line 105
    :goto_3
    iget p1, p0, Leid;->a:F

    .line 106
    .line 107
    iget p0, p0, Leid;->b:F

    .line 108
    .line 109
    invoke-virtual {v0, p1, p0}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 110
    .line 111
    .line 112
    invoke-virtual {v0, p2, p2}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 113
    .line 114
    .line 115
    invoke-virtual {v0, v4, v5}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 116
    .line 117
    .line 118
    goto :goto_4

    .line 119
    :cond_4
    iget p1, p0, Leid;->a:F

    .line 120
    .line 121
    iget p0, p0, Leid;->b:F

    .line 122
    .line 123
    invoke-virtual {v0, p1, p0}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 124
    .line 125
    .line 126
    invoke-virtual {v0, v2, v3}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0, v4, v5}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 130
    .line 131
    .line 132
    :cond_5
    :goto_4
    return-object v0

    .line 133
    :pswitch_data_0
    .packed-switch 0x4
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method private static final V(Ljava/lang/String;Ljava/lang/Integer;I)Landroid/graphics/Typeface;
    .locals 2

    .line 1
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/16 v0, 0x1f4

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    if-le p1, v0, :cond_1

    .line 9
    .line 10
    if-ne p2, v1, :cond_0

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v1, 0x1

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    if-eq p2, v1, :cond_2

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    :cond_2
    :goto_0
    const-string p1, "serif"

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eqz p1, :cond_3

    .line 26
    .line 27
    sget-object p0, Landroid/graphics/Typeface;->SERIF:Landroid/graphics/Typeface;

    .line 28
    .line 29
    invoke-static {p0, v1}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_1

    .line 34
    :cond_3
    const-string p1, "sans-serif"

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    if-eqz p1, :cond_4

    .line 41
    .line 42
    sget-object p0, Landroid/graphics/Typeface;->SANS_SERIF:Landroid/graphics/Typeface;

    .line 43
    .line 44
    invoke-static {p0, v1}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    goto :goto_1

    .line 49
    :cond_4
    const-string p1, "monospace"

    .line 50
    .line 51
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    if-eqz p1, :cond_5

    .line 56
    .line 57
    sget-object p0, Landroid/graphics/Typeface;->MONOSPACE:Landroid/graphics/Typeface;

    .line 58
    .line 59
    invoke-static {p0, v1}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    goto :goto_1

    .line 64
    :cond_5
    const-string p1, "cursive"

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    if-eqz p1, :cond_6

    .line 71
    .line 72
    sget-object p0, Landroid/graphics/Typeface;->SANS_SERIF:Landroid/graphics/Typeface;

    .line 73
    .line 74
    invoke-static {p0, v1}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    goto :goto_1

    .line 79
    :cond_6
    const-string p1, "fantasy"

    .line 80
    .line 81
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result p0

    .line 85
    if-nez p0, :cond_7

    .line 86
    .line 87
    const/4 p0, 0x0

    .line 88
    goto :goto_1

    .line 89
    :cond_7
    sget-object p0, Landroid/graphics/Typeface;->SANS_SERIF:Landroid/graphics/Typeface;

    .line 90
    .line 91
    invoke-static {p0, v1}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    :goto_1
    return-object p0
.end method

.method private static final W(F)I
    .locals 1

    .line 1
    const/high16 v0, 0x43800000    # 256.0f

    .line 2
    .line 3
    mul-float/2addr p0, v0

    .line 4
    float-to-int p0, p0

    .line 5
    if-gez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/16 v0, 0xff

    .line 10
    .line 11
    if-le p0, v0, :cond_1

    .line 12
    .line 13
    move p0, v0

    .line 14
    :cond_1
    :goto_0
    return p0
.end method

.method private final X(Lejn;Lekl;)V
    .locals 4

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    :goto_0
    instance-of v1, p1, Lejl;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    move-object v1, p1

    .line 12
    check-cast v1, Lejl;

    .line 13
    .line 14
    invoke-interface {v0, v2, v1}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object p1, p1, Lejn;->u:Lejj;

    .line 18
    .line 19
    if-nez p1, :cond_3

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    move v1, v2

    .line 26
    :goto_1
    if-ge v1, p1, :cond_1

    .line 27
    .line 28
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    check-cast v3, Lejl;

    .line 33
    .line 34
    invoke-direct {p0, p2, v3}, Lekp;->O(Lekl;Lejl;)V

    .line 35
    .line 36
    .line 37
    add-int/lit8 v1, v1, 0x1

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    iget-object p1, p0, Lekp;->e:Leke;

    .line 41
    .line 42
    iget-object p1, p1, Leke;->a:Lejf;

    .line 43
    .line 44
    iget-object p1, p1, Lejf;->w:Leid;

    .line 45
    .line 46
    iput-object p1, p2, Lekl;->g:Leid;

    .line 47
    .line 48
    iget-object p1, p2, Lekl;->g:Leid;

    .line 49
    .line 50
    if-nez p1, :cond_2

    .line 51
    .line 52
    iget-object p1, p0, Lekp;->b:Leid;

    .line 53
    .line 54
    iput-object p1, p2, Lekl;->g:Leid;

    .line 55
    .line 56
    :cond_2
    iget-object p1, p0, Lekp;->b:Leid;

    .line 57
    .line 58
    iput-object p1, p2, Lekl;->f:Leid;

    .line 59
    .line 60
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 61
    .line 62
    iget-boolean p0, p0, Lekl;->i:Z

    .line 63
    .line 64
    iput-boolean v2, p2, Lekl;->i:Z

    .line 65
    .line 66
    return-void

    .line 67
    :cond_3
    check-cast p1, Lejn;

    .line 68
    .line 69
    goto :goto_0
.end method

.method private static final Y(Leje;J)Z
    .locals 2

    .line 1
    iget-wide v0, p0, Leje;->a:J

    .line 2
    .line 3
    and-long/2addr v0, p1

    .line 4
    const-wide/16 p0, 0x0

    .line 5
    .line 6
    cmp-long p0, v0, p0

    .line 7
    .line 8
    if-eqz p0, :cond_0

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

.method private final Z()V
    .locals 2

    .line 1
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object v1, v0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget-object v1, v1, Leje;->x:Ljava/lang/String;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-boolean v0, v0, Lekl;->i:Z

    .line 10
    .line 11
    :cond_0
    invoke-direct {p0}, Lekp;->L()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method private static final aa(Lekl;ZLejo;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lekl;->a:Leje;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Leje;->c:Ljava/lang/Float;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object v0, v0, Leje;->e:Ljava/lang/Float;

    .line 9
    .line 10
    :goto_0
    instance-of v1, p2, Leig;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    check-cast p2, Leig;

    .line 19
    .line 20
    iget p2, p2, Leig;->b:I

    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_1
    instance-of p2, p2, Leih;

    .line 24
    .line 25
    if-eqz p2, :cond_3

    .line 26
    .line 27
    iget-object p2, p0, Lekl;->a:Leje;

    .line 28
    .line 29
    iget-object p2, p2, Leje;->k:Leig;

    .line 30
    .line 31
    iget p2, p2, Leig;->b:I

    .line 32
    .line 33
    :goto_1
    invoke-static {v0}, Lekp;->W(F)I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    shl-int/lit8 v0, v0, 0x18

    .line 38
    .line 39
    or-int/2addr v0, p2

    .line 40
    if-eqz p1, :cond_2

    .line 41
    .line 42
    iget-object p0, p0, Lekl;->d:Landroid/graphics/Paint;

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 45
    .line 46
    .line 47
    goto :goto_2

    .line 48
    :cond_2
    iget-object p0, p0, Lekl;->e:Landroid/graphics/Paint;

    .line 49
    .line 50
    invoke-virtual {p0, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 51
    .line 52
    .line 53
    :cond_3
    :goto_2
    return-void
.end method

.method public static c(FFFFFZZFFLeix;)V
    .locals 33

    move/from16 v0, p4

    move/from16 v1, p6

    move/from16 v2, p7

    move/from16 v3, p8

    cmpl-float v4, p0, v2

    if-nez v4, :cond_0

    cmpl-float v4, p1, v3

    if-eqz v4, :cond_b

    :cond_0
    const/4 v4, 0x0

    cmpl-float v5, p2, v4

    if-eqz v5, :cond_a

    cmpl-float v5, p3, v4

    if-eqz v5, :cond_a

    .line 1
    invoke-static/range {p2 .. p2}, Ljava/lang/Math;->abs(F)F

    move-result v5

    .line 2
    invoke-static/range {p3 .. p3}, Ljava/lang/Math;->abs(F)F

    move-result v6

    float-to-double v7, v0

    const-wide v9, 0x4076800000000000L    # 360.0

    rem-double/2addr v7, v9

    .line 3
    invoke-static {v7, v8}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide v7

    double-to-float v7, v7

    float-to-double v7, v7

    .line 4
    invoke-static {v7, v8}, Ljava/lang/Math;->cos(D)D

    move-result-wide v9

    double-to-float v9, v9

    .line 5
    invoke-static {v7, v8}, Ljava/lang/Math;->sin(D)D

    move-result-wide v7

    double-to-float v7, v7

    sub-float v8, p0, v2

    sub-float v10, p1, v3

    mul-float v11, v5, v5

    mul-float v12, v6, v6

    neg-float v13, v7

    const/high16 v14, 0x40000000    # 2.0f

    div-float/2addr v8, v14

    mul-float/2addr v13, v8

    div-float/2addr v10, v14

    mul-float v15, v9, v10

    add-float/2addr v13, v15

    mul-float v15, v13, v13

    mul-float/2addr v8, v9

    mul-float/2addr v10, v7

    add-float/2addr v8, v10

    mul-float v10, v8, v8

    div-float v16, v10, v11

    div-float v17, v15, v12

    move/from16 v18, v4

    add-float v4, v16, v17

    const/high16 v16, 0x3f800000    # 1.0f

    cmpl-float v17, v4, v16

    if-lez v17, :cond_1

    float-to-double v11, v4

    move/from16 p2, v14

    move/from16 p3, v15

    .line 6
    invoke-static {v11, v12}, Ljava/lang/Math;->sqrt(D)D

    move-result-wide v14

    double-to-float v4, v14

    mul-float/2addr v5, v4

    .line 7
    invoke-static {v11, v12}, Ljava/lang/Math;->sqrt(D)D

    move-result-wide v11

    double-to-float v4, v11

    mul-float/2addr v6, v4

    mul-float v12, v6, v6

    mul-float v11, v5, v5

    goto :goto_0

    :cond_1
    move/from16 p2, v14

    move/from16 p3, v15

    :goto_0
    move/from16 v14, p5

    if-ne v14, v1, :cond_2

    const/high16 v14, -0x40800000    # -1.0f

    goto :goto_1

    :cond_2
    move/from16 v14, v16

    :goto_1
    mul-float v15, v11, p3

    mul-float/2addr v10, v12

    mul-float/2addr v11, v12

    sub-float/2addr v11, v15

    sub-float/2addr v11, v10

    add-float/2addr v15, v10

    div-float/2addr v11, v15

    cmpg-float v10, v11, v18

    if-gez v10, :cond_3

    move/from16 v11, v18

    :cond_3
    float-to-double v14, v14

    float-to-double v10, v11

    .line 8
    invoke-static {v10, v11}, Ljava/lang/Math;->sqrt(D)D

    move-result-wide v10

    mul-double/2addr v14, v10

    mul-float v10, v5, v13

    mul-float v11, v6, v8

    div-float/2addr v11, v5

    add-float v12, p0, v2

    div-float v12, v12, p2

    add-float v17, p1, v3

    div-float v17, v17, p2

    double-to-float v14, v14

    div-float/2addr v10, v6

    mul-float/2addr v10, v14

    mul-float v15, v9, v10

    neg-float v11, v11

    mul-float/2addr v14, v11

    mul-float v11, v7, v14

    mul-float/2addr v7, v10

    mul-float/2addr v9, v14

    sub-float v19, v8, v10

    sub-float v20, v13, v14

    neg-float v8, v8

    neg-float v13, v13

    div-float v19, v19, v5

    div-float v20, v20, v6

    mul-float v21, v19, v19

    mul-float v22, v20, v20

    add-float v4, v21, v22

    move/from16 p0, v7

    move/from16 v21, v8

    float-to-double v7, v4

    .line 9
    invoke-static {v7, v8}, Ljava/lang/Math;->sqrt(D)D

    move-result-wide v7

    double-to-float v7, v7

    cmpg-float v8, v20, v18

    if-gez v8, :cond_4

    const/high16 v8, -0x40800000    # -1.0f

    goto :goto_2

    :cond_4
    move/from16 v8, v16

    :goto_2
    div-float v7, v19, v7

    move/from16 p3, v9

    move/from16 p1, v10

    float-to-double v9, v7

    float-to-double v7, v8

    .line 10
    invoke-static {v9, v10}, Ljava/lang/Math;->acos(D)D

    move-result-wide v9

    mul-double/2addr v7, v9

    invoke-static {v7, v8}, Ljava/lang/Math;->toDegrees(D)D

    move-result-wide v7

    double-to-float v7, v7

    sub-float v8, v21, p1

    div-float/2addr v8, v5

    sub-float/2addr v13, v14

    div-float/2addr v13, v6

    mul-float v9, v8, v8

    mul-float v10, v13, v13

    add-float/2addr v9, v10

    mul-float/2addr v4, v9

    float-to-double v9, v4

    .line 11
    invoke-static {v9, v10}, Ljava/lang/Math;->sqrt(D)D

    move-result-wide v9

    double-to-float v4, v9

    mul-float v9, v19, v13

    mul-float v10, v20, v8

    sub-float/2addr v9, v10

    cmpg-float v9, v9, v18

    if-gez v9, :cond_5

    const/high16 v9, -0x40800000    # -1.0f

    goto :goto_3

    :cond_5
    move/from16 v9, v16

    :goto_3
    mul-float v19, v19, v8

    mul-float v20, v20, v13

    add-float v19, v19, v20

    div-float v4, v19, v4

    float-to-double v13, v4

    float-to-double v8, v9

    .line 12
    invoke-static {v13, v14}, Ljava/lang/Math;->acos(D)D

    move-result-wide v13

    mul-double/2addr v8, v13

    invoke-static {v8, v9}, Ljava/lang/Math;->toDegrees(D)D

    move-result-wide v8

    double-to-float v4, v8

    const/high16 v8, 0x43b40000    # 360.0f

    if-nez v1, :cond_6

    cmpl-float v1, v4, v18

    if-lez v1, :cond_7

    const/high16 v1, -0x3c4c0000    # -360.0f

    add-float/2addr v4, v1

    goto :goto_4

    :cond_6
    cmpg-float v1, v4, v18

    if-gez v1, :cond_7

    add-float/2addr v4, v8

    :cond_7
    :goto_4
    rem-float/2addr v4, v8

    rem-float/2addr v7, v8

    float-to-double v8, v4

    .line 13
    invoke-static {v8, v9}, Ljava/lang/Math;->abs(D)D

    move-result-wide v13

    const-wide v18, 0x4056800000000000L    # 90.0

    div-double v13, v13, v18

    invoke-static {v13, v14}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v13

    double-to-int v1, v13

    float-to-double v13, v7

    .line 14
    invoke-static {v13, v14}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide v13

    .line 15
    invoke-static {v8, v9}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide v7

    int-to-double v9, v1

    div-double/2addr v7, v9

    double-to-float v4, v7

    float-to-double v7, v4

    const-wide/high16 v9, 0x4000000000000000L    # 2.0

    div-double v9, v7, v9

    .line 16
    invoke-static {v9, v10}, Ljava/lang/Math;->sin(D)D

    move-result-wide v18

    const-wide v20, 0x3ff5555555555555L    # 1.3333333333333333

    mul-double v18, v18, v20

    invoke-static {v9, v10}, Ljava/lang/Math;->cos(D)D

    move-result-wide v9

    const-wide/high16 v20, 0x3ff0000000000000L    # 1.0

    add-double v9, v9, v20

    move/from16 v16, v4

    mul-int/lit8 v4, v1, 0x6

    move-wide/from16 v20, v7

    .line 17
    new-array v7, v4, [F

    const/4 v8, 0x0

    const/16 v22, 0x0

    :goto_5
    if-ge v8, v1, :cond_8

    div-double v23, v18, v9

    move/from16 p2, v1

    int-to-float v1, v8

    mul-float v1, v1, v16

    move-wide/from16 p5, v9

    move v10, v8

    float-to-double v8, v1

    add-double/2addr v8, v13

    add-int/lit8 v1, v22, 0x1

    .line 18
    invoke-static {v8, v9}, Ljava/lang/Math;->cos(D)D

    move-result-wide v25

    .line 19
    invoke-static {v8, v9}, Ljava/lang/Math;->sin(D)D

    move-result-wide v27

    mul-double v29, v23, v27

    move-wide/from16 v31, v8

    sub-double v8, v25, v29

    double-to-float v8, v8

    .line 20
    aput v8, v7, v22

    add-int/lit8 v8, v22, 0x2

    mul-double v25, v25, v23

    move/from16 v29, v8

    add-double v8, v27, v25

    double-to-float v8, v8

    .line 21
    aput v8, v7, v1

    add-int/lit8 v1, v22, 0x3

    add-double v8, v31, v20

    move-wide/from16 v25, v8

    .line 22
    invoke-static/range {v25 .. v26}, Ljava/lang/Math;->cos(D)D

    move-result-wide v8

    move/from16 v28, v10

    move/from16 v27, v11

    .line 23
    invoke-static/range {v25 .. v26}, Ljava/lang/Math;->sin(D)D

    move-result-wide v10

    mul-double v25, v23, v10

    move/from16 v30, v12

    move-wide/from16 v31, v13

    add-double v12, v8, v25

    double-to-float v12, v12

    .line 24
    aput v12, v7, v29

    add-int/lit8 v12, v22, 0x4

    mul-double v23, v23, v8

    sub-double v13, v10, v23

    double-to-float v13, v13

    .line 25
    aput v13, v7, v1

    add-int/lit8 v1, v22, 0x5

    double-to-float v8, v8

    .line 26
    aput v8, v7, v12

    add-int/lit8 v22, v22, 0x6

    double-to-float v8, v10

    .line 27
    aput v8, v7, v1

    add-int/lit8 v8, v28, 0x1

    move/from16 v1, p2

    move-wide/from16 v9, p5

    move/from16 v11, v27

    move/from16 v12, v30

    move-wide/from16 v13, v31

    goto :goto_5

    :cond_8
    move/from16 v27, v11

    move/from16 v30, v12

    add-float v1, p0, p3

    sub-float v15, v15, v27

    add-float v1, v17, v1

    add-float v12, v30, v15

    new-instance v8, Landroid/graphics/Matrix;

    .line 28
    invoke-direct {v8}, Landroid/graphics/Matrix;-><init>()V

    .line 29
    invoke-virtual {v8, v5, v6}, Landroid/graphics/Matrix;->postScale(FF)Z

    .line 30
    invoke-virtual {v8, v0}, Landroid/graphics/Matrix;->postRotate(F)Z

    .line 31
    invoke-virtual {v8, v12, v1}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 32
    invoke-virtual {v8, v7}, Landroid/graphics/Matrix;->mapPoints([F)V

    const/4 v0, 0x2

    if-lt v4, v0, :cond_9

    add-int/lit8 v0, v4, -0x2

    .line 33
    aput v2, v7, v0

    add-int/lit8 v0, v4, -0x1

    .line 34
    aput v3, v7, v0

    :cond_9
    const/4 v8, 0x0

    :goto_6
    if-ge v8, v4, :cond_b

    .line 35
    aget v0, v7, v8

    add-int/lit8 v1, v8, 0x1

    aget v1, v7, v1

    add-int/lit8 v2, v8, 0x2

    aget v2, v7, v2

    add-int/lit8 v3, v8, 0x3

    aget v3, v7, v3

    add-int/lit8 v5, v8, 0x4

    aget v5, v7, v5

    add-int/lit8 v6, v8, 0x5

    aget v6, v7, v6

    move-object/from16 p0, p9

    move/from16 p1, v0

    move/from16 p2, v1

    move/from16 p3, v2

    move/from16 p4, v3

    move/from16 p5, v5

    move/from16 p6, v6

    invoke-interface/range {p0 .. p6}, Leix;->d(FFFFFF)V

    add-int/lit8 v8, v8, 0x6

    goto :goto_6

    :cond_a
    move-object/from16 v0, p9

    .line 36
    invoke-interface {v0, v2, v3}, Leix;->f(FF)V

    :cond_b
    return-void
.end method

.method public static varargs e(Ljava/lang/String;[Ljava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "SVGAndroidRenderer"

    .line 2
    .line 3
    invoke-static {p0, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public static varargs h(Ljava/lang/String;[Ljava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "SVGAndroidRenderer"

    .line 2
    .line 3
    invoke-static {p0, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method private final j(Lejy;)F
    .locals 1

    .line 1
    new-instance v0, Leko;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Leko;-><init>(Lekp;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p1, v0}, Lekp;->y(Lejy;Lekn;)V

    .line 7
    .line 8
    .line 9
    iget p0, v0, Leko;->a:F

    .line 10
    .line 11
    return p0
.end method

.method private final k()Landroid/graphics/Path$FillType;
    .locals 1

    .line 1
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object p0, p0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget p0, p0, Leje;->J:I

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    add-int/lit8 p0, p0, -0x1

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    if-eq p0, v0, :cond_1

    .line 13
    .line 14
    :cond_0
    sget-object p0, Landroid/graphics/Path$FillType;->WINDING:Landroid/graphics/Path$FillType;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Landroid/graphics/Path$FillType;->EVEN_ODD:Landroid/graphics/Path$FillType;

    .line 18
    .line 19
    :goto_0
    return-object p0
.end method

.method private final l(Leie;)Landroid/graphics/Path;
    .locals 11

    .line 1
    iget-object v0, p1, Leie;->a:Leip;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    move v7, v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    move v7, v1

    .line 13
    :goto_0
    iget-object v0, p1, Leie;->b:Leip;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {v0, p0}, Leip;->d(Lekp;)F

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    :cond_1
    move v6, v1

    .line 22
    iget-object v0, p1, Leie;->c:Leip;

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Leip;->a(Lekp;)F

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    sub-float v9, v7, p0

    .line 29
    .line 30
    sub-float v2, v6, p0

    .line 31
    .line 32
    add-float v3, v7, p0

    .line 33
    .line 34
    add-float v8, v6, p0

    .line 35
    .line 36
    iget-object v0, p1, Leie;->n:Leid;

    .line 37
    .line 38
    if-nez v0, :cond_2

    .line 39
    .line 40
    add-float v0, p0, p0

    .line 41
    .line 42
    new-instance v1, Leid;

    .line 43
    .line 44
    invoke-direct {v1, v9, v2, v0, v0}, Leid;-><init>(FFFF)V

    .line 45
    .line 46
    .line 47
    iput-object v1, p1, Leie;->n:Leid;

    .line 48
    .line 49
    :cond_2
    const p1, 0x3f0d6289

    .line 50
    .line 51
    .line 52
    mul-float/2addr p0, p1

    .line 53
    new-instance v0, Landroid/graphics/Path;

    .line 54
    .line 55
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0, v7, v2}, Landroid/graphics/Path;->moveTo(FF)V

    .line 59
    .line 60
    .line 61
    add-float v1, v7, p0

    .line 62
    .line 63
    sub-float v4, v6, p0

    .line 64
    .line 65
    move v5, v3

    .line 66
    invoke-virtual/range {v0 .. v6}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 67
    .line 68
    .line 69
    move v5, v1

    .line 70
    move p1, v2

    .line 71
    move v10, v4

    .line 72
    move v1, v6

    .line 73
    add-float v4, v1, p0

    .line 74
    .line 75
    move v2, v8

    .line 76
    move v6, v2

    .line 77
    move-object v2, v0

    .line 78
    invoke-virtual/range {v2 .. v8}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 79
    .line 80
    .line 81
    move v2, v6

    .line 82
    sub-float v5, v7, p0

    .line 83
    .line 84
    move v6, v1

    .line 85
    move v1, v5

    .line 86
    move v5, v9

    .line 87
    move v3, v9

    .line 88
    invoke-virtual/range {v0 .. v6}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 89
    .line 90
    .line 91
    move v8, p1

    .line 92
    move v6, p1

    .line 93
    move-object v2, v0

    .line 94
    move v5, v1

    .line 95
    move v4, v10

    .line 96
    invoke-virtual/range {v2 .. v8}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0}, Landroid/graphics/Path;->close()V

    .line 100
    .line 101
    .line 102
    return-object v0
.end method

.method private final m(Leij;)Landroid/graphics/Path;
    .locals 12

    .line 1
    iget-object v0, p1, Leij;->a:Leip;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    move v7, v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    move v7, v1

    .line 13
    :goto_0
    iget-object v0, p1, Leij;->b:Leip;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {v0, p0}, Leip;->d(Lekp;)F

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    :cond_1
    move v6, v1

    .line 22
    iget-object v0, p1, Leij;->c:Leip;

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    iget-object v1, p1, Leij;->d:Leip;

    .line 29
    .line 30
    invoke-virtual {v1, p0}, Leip;->d(Lekp;)F

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    sub-float v9, v7, v0

    .line 35
    .line 36
    sub-float v2, v6, p0

    .line 37
    .line 38
    add-float v3, v7, v0

    .line 39
    .line 40
    add-float v8, v6, p0

    .line 41
    .line 42
    iget-object v1, p1, Leij;->n:Leid;

    .line 43
    .line 44
    if-nez v1, :cond_2

    .line 45
    .line 46
    add-float v1, v0, v0

    .line 47
    .line 48
    add-float v4, p0, p0

    .line 49
    .line 50
    new-instance v5, Leid;

    .line 51
    .line 52
    invoke-direct {v5, v9, v2, v1, v4}, Leid;-><init>(FFFF)V

    .line 53
    .line 54
    .line 55
    iput-object v5, p1, Leij;->n:Leid;

    .line 56
    .line 57
    :cond_2
    const p1, 0x3f0d6289

    .line 58
    .line 59
    .line 60
    mul-float v10, v0, p1

    .line 61
    .line 62
    mul-float/2addr p0, p1

    .line 63
    new-instance v0, Landroid/graphics/Path;

    .line 64
    .line 65
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0, v7, v2}, Landroid/graphics/Path;->moveTo(FF)V

    .line 69
    .line 70
    .line 71
    add-float v1, v7, v10

    .line 72
    .line 73
    sub-float v4, v6, p0

    .line 74
    .line 75
    move v5, v3

    .line 76
    invoke-virtual/range {v0 .. v6}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 77
    .line 78
    .line 79
    move v5, v1

    .line 80
    move p1, v2

    .line 81
    move v11, v4

    .line 82
    move v1, v6

    .line 83
    add-float v4, v1, p0

    .line 84
    .line 85
    move v2, v8

    .line 86
    move v6, v2

    .line 87
    move-object v2, v0

    .line 88
    invoke-virtual/range {v2 .. v8}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 89
    .line 90
    .line 91
    move v2, v6

    .line 92
    sub-float v5, v7, v10

    .line 93
    .line 94
    move v6, v1

    .line 95
    move v1, v5

    .line 96
    move v5, v9

    .line 97
    move v3, v9

    .line 98
    invoke-virtual/range {v0 .. v6}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 99
    .line 100
    .line 101
    move v8, p1

    .line 102
    move v6, p1

    .line 103
    move-object v2, v0

    .line 104
    move v5, v1

    .line 105
    move v4, v11

    .line 106
    invoke-virtual/range {v2 .. v8}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v0}, Landroid/graphics/Path;->close()V

    .line 110
    .line 111
    .line 112
    return-object v0
.end method

.method private final n(Leiz;)Landroid/graphics/Path;
    .locals 5

    .line 1
    new-instance v0, Landroid/graphics/Path;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p1, Leiz;->a:[F

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    aget v2, v1, v2

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    aget v1, v1, v3

    .line 13
    .line 14
    invoke-virtual {v0, v2, v1}, Landroid/graphics/Path;->moveTo(FF)V

    .line 15
    .line 16
    .line 17
    const/4 v1, 0x2

    .line 18
    :goto_0
    iget-object v2, p1, Leiz;->a:[F

    .line 19
    .line 20
    array-length v3, v2

    .line 21
    if-ge v1, v3, :cond_0

    .line 22
    .line 23
    aget v3, v2, v1

    .line 24
    .line 25
    add-int/lit8 v4, v1, 0x1

    .line 26
    .line 27
    aget v2, v2, v4

    .line 28
    .line 29
    invoke-virtual {v0, v3, v2}, Landroid/graphics/Path;->lineTo(FF)V

    .line 30
    .line 31
    .line 32
    add-int/lit8 v1, v1, 0x2

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    instance-of v1, p1, Leja;

    .line 36
    .line 37
    if-eqz v1, :cond_1

    .line 38
    .line 39
    invoke-virtual {v0}, Landroid/graphics/Path;->close()V

    .line 40
    .line 41
    .line 42
    :cond_1
    iget-object v1, p1, Leiz;->n:Leid;

    .line 43
    .line 44
    if-nez v1, :cond_2

    .line 45
    .line 46
    invoke-static {v0}, Lekp;->T(Landroid/graphics/Path;)Leid;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    iput-object v1, p1, Leiz;->n:Leid;

    .line 51
    .line 52
    :cond_2
    invoke-direct {p0}, Lekp;->k()Landroid/graphics/Path$FillType;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-virtual {v0, p0}, Landroid/graphics/Path;->setFillType(Landroid/graphics/Path$FillType;)V

    .line 57
    .line 58
    .line 59
    return-object v0
.end method

.method private final o(Lejb;)Landroid/graphics/Path;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v1, Lejb;->f:Leip;

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    if-nez v2, :cond_1

    .line 9
    .line 10
    iget-object v2, v1, Lejb;->g:Leip;

    .line 11
    .line 12
    if-nez v2, :cond_0

    .line 13
    .line 14
    move v2, v3

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object v2, v1, Lejb;->g:Leip;

    .line 17
    .line 18
    invoke-virtual {v2, v0}, Leip;->d(Lekp;)F

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    iget-object v4, v1, Lejb;->g:Leip;

    .line 24
    .line 25
    if-nez v4, :cond_2

    .line 26
    .line 27
    invoke-virtual {v2, v0}, Leip;->c(Lekp;)F

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    :goto_0
    move v4, v2

    .line 32
    goto :goto_1

    .line 33
    :cond_2
    invoke-virtual {v2, v0}, Leip;->c(Lekp;)F

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    iget-object v4, v1, Lejb;->g:Leip;

    .line 38
    .line 39
    invoke-virtual {v4, v0}, Leip;->d(Lekp;)F

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    :goto_1
    iget-object v5, v1, Lejb;->c:Leip;

    .line 44
    .line 45
    invoke-virtual {v5, v0}, Leip;->c(Lekp;)F

    .line 46
    .line 47
    .line 48
    move-result v5

    .line 49
    const/high16 v6, 0x40000000    # 2.0f

    .line 50
    .line 51
    div-float/2addr v5, v6

    .line 52
    invoke-static {v2, v5}, Ljava/lang/Math;->min(FF)F

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    iget-object v5, v1, Lejb;->d:Leip;

    .line 57
    .line 58
    invoke-virtual {v5, v0}, Leip;->d(Lekp;)F

    .line 59
    .line 60
    .line 61
    move-result v5

    .line 62
    div-float/2addr v5, v6

    .line 63
    invoke-static {v4, v5}, Ljava/lang/Math;->min(FF)F

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    iget-object v5, v1, Lejb;->a:Leip;

    .line 68
    .line 69
    if-eqz v5, :cond_3

    .line 70
    .line 71
    invoke-virtual {v5, v0}, Leip;->c(Lekp;)F

    .line 72
    .line 73
    .line 74
    move-result v5

    .line 75
    move v6, v5

    .line 76
    goto :goto_2

    .line 77
    :cond_3
    move v6, v3

    .line 78
    :goto_2
    iget-object v5, v1, Lejb;->b:Leip;

    .line 79
    .line 80
    if-eqz v5, :cond_4

    .line 81
    .line 82
    invoke-virtual {v5, v0}, Leip;->d(Lekp;)F

    .line 83
    .line 84
    .line 85
    move-result v5

    .line 86
    move v9, v5

    .line 87
    goto :goto_3

    .line 88
    :cond_4
    move v9, v3

    .line 89
    :goto_3
    iget-object v5, v1, Lejb;->c:Leip;

    .line 90
    .line 91
    invoke-virtual {v5, v0}, Leip;->c(Lekp;)F

    .line 92
    .line 93
    .line 94
    move-result v5

    .line 95
    iget-object v7, v1, Lejb;->d:Leip;

    .line 96
    .line 97
    invoke-virtual {v7, v0}, Leip;->d(Lekp;)F

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    iget-object v7, v1, Lejb;->n:Leid;

    .line 102
    .line 103
    if-nez v7, :cond_5

    .line 104
    .line 105
    new-instance v7, Leid;

    .line 106
    .line 107
    invoke-direct {v7, v6, v9, v5, v0}, Leid;-><init>(FFFF)V

    .line 108
    .line 109
    .line 110
    iput-object v7, v1, Lejb;->n:Leid;

    .line 111
    .line 112
    :cond_5
    add-float v1, v6, v5

    .line 113
    .line 114
    add-float v14, v9, v0

    .line 115
    .line 116
    new-instance v5, Landroid/graphics/Path;

    .line 117
    .line 118
    invoke-direct {v5}, Landroid/graphics/Path;-><init>()V

    .line 119
    .line 120
    .line 121
    cmpl-float v0, v2, v3

    .line 122
    .line 123
    if-eqz v0, :cond_6

    .line 124
    .line 125
    cmpl-float v0, v4, v3

    .line 126
    .line 127
    if-eqz v0, :cond_6

    .line 128
    .line 129
    const v0, 0x3f0d6289

    .line 130
    .line 131
    .line 132
    mul-float v3, v2, v0

    .line 133
    .line 134
    mul-float/2addr v0, v4

    .line 135
    add-float v13, v9, v4

    .line 136
    .line 137
    invoke-virtual {v5, v6, v13}, Landroid/graphics/Path;->moveTo(FF)V

    .line 138
    .line 139
    .line 140
    add-float v10, v6, v2

    .line 141
    .line 142
    sub-float v7, v13, v0

    .line 143
    .line 144
    sub-float v8, v10, v3

    .line 145
    .line 146
    move v11, v9

    .line 147
    invoke-virtual/range {v5 .. v11}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 148
    .line 149
    .line 150
    move/from16 v17, v8

    .line 151
    .line 152
    move v15, v10

    .line 153
    sub-float v2, v1, v2

    .line 154
    .line 155
    invoke-virtual {v5, v2, v9}, Landroid/graphics/Path;->lineTo(FF)V

    .line 156
    .line 157
    .line 158
    add-float v8, v2, v3

    .line 159
    .line 160
    move v12, v1

    .line 161
    move v10, v1

    .line 162
    move v11, v7

    .line 163
    move-object v7, v5

    .line 164
    invoke-virtual/range {v7 .. v13}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 165
    .line 166
    .line 167
    move v1, v13

    .line 168
    sub-float v3, v14, v4

    .line 169
    .line 170
    invoke-virtual {v5, v10, v3}, Landroid/graphics/Path;->lineTo(FF)V

    .line 171
    .line 172
    .line 173
    add-float v9, v3, v0

    .line 174
    .line 175
    move/from16 v16, v14

    .line 176
    .line 177
    move v13, v8

    .line 178
    move v12, v9

    .line 179
    move v11, v10

    .line 180
    move v0, v15

    .line 181
    move v15, v2

    .line 182
    move-object v10, v5

    .line 183
    invoke-virtual/range {v10 .. v16}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {v5, v0, v14}, Landroid/graphics/Path;->lineTo(FF)V

    .line 187
    .line 188
    .line 189
    move v10, v6

    .line 190
    move v11, v3

    .line 191
    move v8, v6

    .line 192
    move v7, v14

    .line 193
    move/from16 v6, v17

    .line 194
    .line 195
    invoke-virtual/range {v5 .. v11}, Landroid/graphics/Path;->cubicTo(FFFFFF)V

    .line 196
    .line 197
    .line 198
    move v6, v8

    .line 199
    invoke-virtual {v5, v6, v1}, Landroid/graphics/Path;->lineTo(FF)V

    .line 200
    .line 201
    .line 202
    goto :goto_4

    .line 203
    :cond_6
    move v10, v1

    .line 204
    invoke-virtual {v5, v6, v9}, Landroid/graphics/Path;->moveTo(FF)V

    .line 205
    .line 206
    .line 207
    invoke-virtual {v5, v10, v9}, Landroid/graphics/Path;->lineTo(FF)V

    .line 208
    .line 209
    .line 210
    invoke-virtual {v5, v10, v14}, Landroid/graphics/Path;->lineTo(FF)V

    .line 211
    .line 212
    .line 213
    invoke-virtual {v5, v6, v14}, Landroid/graphics/Path;->lineTo(FF)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v5, v6, v9}, Landroid/graphics/Path;->lineTo(FF)V

    .line 217
    .line 218
    .line 219
    :goto_4
    invoke-virtual {v5}, Landroid/graphics/Path;->close()V

    .line 220
    .line 221
    .line 222
    return-object v5
.end method

.method private final p(Lejn;)Lekl;
    .locals 2

    .line 1
    new-instance v0, Lekl;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lekl;-><init>(Lekp;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Leje;->a()Leje;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {p0, v0, v1}, Lekp;->g(Lekl;Leje;)V

    .line 11
    .line 12
    .line 13
    invoke-direct {p0, p1, v0}, Lekp;->X(Lejn;Lekl;)V

    .line 14
    .line 15
    .line 16
    return-object v0
.end method

.method private final q(Ljava/lang/String;ZZ)Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-boolean p0, p0, Lekl;->h:Z

    .line 4
    .line 5
    const-string v0, " "

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const-string p0, "[\\n\\t]"

    .line 10
    .line 11
    invoke-virtual {p1, p0, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const-string p0, "\\n"

    .line 17
    .line 18
    const-string v1, ""

    .line 19
    .line 20
    invoke-virtual {p1, p0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const-string p1, "\\t"

    .line 25
    .line 26
    invoke-virtual {p0, p1, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    if-eqz p2, :cond_1

    .line 31
    .line 32
    const-string p1, "^\\s+"

    .line 33
    .line 34
    invoke-virtual {p0, p1, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :cond_1
    if-eqz p3, :cond_2

    .line 39
    .line 40
    const-string p1, "\\s+$"

    .line 41
    .line 42
    invoke-virtual {p0, p1, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    :cond_2
    const-string p1, "\\s{2,}"

    .line 47
    .line 48
    invoke-virtual {p0, p1, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    :goto_0
    return-object p0
.end method

.method private final r(Lejn;ZLandroid/graphics/Path;Landroid/graphics/Matrix;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Lekp;->Q()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_16

    .line 6
    .line 7
    iget-object v0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 8
    .line 9
    invoke-virtual {v0}, Landroid/graphics/Canvas;->save()I

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lekp;->g:Ljava/util/Stack;

    .line 13
    .line 14
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 15
    .line 16
    invoke-virtual {v1, v2}, Ljava/util/Stack;->push(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    iget-object v1, p0, Lekp;->f:Lekl;

    .line 20
    .line 21
    invoke-virtual {v1}, Lekl;->clone()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lekl;

    .line 26
    .line 27
    iput-object v1, p0, Lekp;->f:Lekl;

    .line 28
    .line 29
    instance-of v2, p1, Lekc;

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    const/4 v4, 0x0

    .line 33
    if-eqz v2, :cond_3

    .line 34
    .line 35
    if-eqz p2, :cond_2

    .line 36
    .line 37
    check-cast p1, Lekc;

    .line 38
    .line 39
    invoke-direct {p0, v1, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 40
    .line 41
    .line 42
    invoke-direct {p0}, Lekp;->Q()Z

    .line 43
    .line 44
    .line 45
    move-result p2

    .line 46
    if-eqz p2, :cond_15

    .line 47
    .line 48
    invoke-virtual {p0}, Lekp;->i()Z

    .line 49
    .line 50
    .line 51
    move-result p2

    .line 52
    if-eqz p2, :cond_15

    .line 53
    .line 54
    iget-object p2, p1, Lekc;->b:Landroid/graphics/Matrix;

    .line 55
    .line 56
    if-eqz p2, :cond_0

    .line 57
    .line 58
    invoke-virtual {p4, p2}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 59
    .line 60
    .line 61
    :cond_0
    iget-object p2, p1, Lekc;->t:Leke;

    .line 62
    .line 63
    iget-object v1, p1, Lekc;->a:Ljava/lang/String;

    .line 64
    .line 65
    invoke-virtual {p2, v1}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    if-nez p2, :cond_1

    .line 70
    .line 71
    iget-object p1, p1, Lekc;->a:Ljava/lang/String;

    .line 72
    .line 73
    new-array p2, v3, [Ljava/lang/Object;

    .line 74
    .line 75
    aput-object p1, p2, v4

    .line 76
    .line 77
    const-string p1, "Use reference \'%s\' not found"

    .line 78
    .line 79
    invoke-static {p1, p2}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    goto/16 :goto_4

    .line 83
    .line 84
    :cond_1
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 85
    .line 86
    .line 87
    invoke-direct {p0, p2, v4, p3, p4}, Lekp;->r(Lejn;ZLandroid/graphics/Path;Landroid/graphics/Matrix;)V

    .line 88
    .line 89
    .line 90
    goto/16 :goto_4

    .line 91
    .line 92
    :cond_2
    new-array p1, v4, [Ljava/lang/Object;

    .line 93
    .line 94
    const-string p2, "<use> elements inside a <clipPath> cannot reference another <use>"

    .line 95
    .line 96
    invoke-static {p2, p1}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    goto/16 :goto_4

    .line 100
    .line 101
    :cond_3
    instance-of p2, p1, Leiv;

    .line 102
    .line 103
    if-eqz p2, :cond_6

    .line 104
    .line 105
    check-cast p1, Leiv;

    .line 106
    .line 107
    invoke-direct {p0, v1, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 108
    .line 109
    .line 110
    invoke-direct {p0}, Lekp;->Q()Z

    .line 111
    .line 112
    .line 113
    move-result p2

    .line 114
    if-eqz p2, :cond_15

    .line 115
    .line 116
    invoke-virtual {p0}, Lekp;->i()Z

    .line 117
    .line 118
    .line 119
    move-result p2

    .line 120
    if-eqz p2, :cond_15

    .line 121
    .line 122
    iget-object p2, p1, Leiv;->e:Landroid/graphics/Matrix;

    .line 123
    .line 124
    if-eqz p2, :cond_4

    .line 125
    .line 126
    invoke-virtual {p4, p2}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 127
    .line 128
    .line 129
    :cond_4
    new-instance p2, Lekh;

    .line 130
    .line 131
    iget-object v1, p1, Leiv;->a:Leiw;

    .line 132
    .line 133
    invoke-direct {p2, p0, v1}, Lekh;-><init>(Lekp;Leiw;)V

    .line 134
    .line 135
    .line 136
    iget-object p2, p2, Lekh;->a:Landroid/graphics/Path;

    .line 137
    .line 138
    iget-object v1, p1, Leiv;->n:Leid;

    .line 139
    .line 140
    if-nez v1, :cond_5

    .line 141
    .line 142
    invoke-static {p2}, Lekp;->T(Landroid/graphics/Path;)Leid;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    iput-object v1, p1, Leiv;->n:Leid;

    .line 147
    .line 148
    :cond_5
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 149
    .line 150
    .line 151
    invoke-direct {p0}, Lekp;->k()Landroid/graphics/Path$FillType;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    invoke-virtual {p3, p1}, Landroid/graphics/Path;->setFillType(Landroid/graphics/Path$FillType;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {p3, p2, p4}, Landroid/graphics/Path;->addPath(Landroid/graphics/Path;Landroid/graphics/Matrix;)V

    .line 159
    .line 160
    .line 161
    goto/16 :goto_4

    .line 162
    .line 163
    :cond_6
    instance-of p2, p1, Lejw;

    .line 164
    .line 165
    if-eqz p2, :cond_f

    .line 166
    .line 167
    check-cast p1, Lejw;

    .line 168
    .line 169
    invoke-direct {p0, v1, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 170
    .line 171
    .line 172
    invoke-direct {p0}, Lekp;->Q()Z

    .line 173
    .line 174
    .line 175
    move-result p2

    .line 176
    if-eqz p2, :cond_15

    .line 177
    .line 178
    iget-object p2, p1, Lejw;->a:Landroid/graphics/Matrix;

    .line 179
    .line 180
    if-eqz p2, :cond_7

    .line 181
    .line 182
    invoke-virtual {p4, p2}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 183
    .line 184
    .line 185
    :cond_7
    iget-object p2, p1, Lejw;->b:Ljava/util/List;

    .line 186
    .line 187
    const/4 v1, 0x0

    .line 188
    if-eqz p2, :cond_8

    .line 189
    .line 190
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 191
    .line 192
    .line 193
    move-result p2

    .line 194
    if-eqz p2, :cond_8

    .line 195
    .line 196
    iget-object p2, p1, Lejw;->b:Ljava/util/List;

    .line 197
    .line 198
    invoke-interface {p2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object p2

    .line 202
    check-cast p2, Leip;

    .line 203
    .line 204
    invoke-virtual {p2, p0}, Leip;->c(Lekp;)F

    .line 205
    .line 206
    .line 207
    move-result p2

    .line 208
    goto :goto_0

    .line 209
    :cond_8
    move p2, v1

    .line 210
    :goto_0
    iget-object v2, p1, Lejw;->c:Ljava/util/List;

    .line 211
    .line 212
    if-eqz v2, :cond_9

    .line 213
    .line 214
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 215
    .line 216
    .line 217
    move-result v2

    .line 218
    if-eqz v2, :cond_9

    .line 219
    .line 220
    iget-object v2, p1, Lejw;->c:Ljava/util/List;

    .line 221
    .line 222
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v2

    .line 226
    check-cast v2, Leip;

    .line 227
    .line 228
    invoke-virtual {v2, p0}, Leip;->d(Lekp;)F

    .line 229
    .line 230
    .line 231
    move-result v2

    .line 232
    goto :goto_1

    .line 233
    :cond_9
    move v2, v1

    .line 234
    :goto_1
    iget-object v5, p1, Lejw;->d:Ljava/util/List;

    .line 235
    .line 236
    if-eqz v5, :cond_a

    .line 237
    .line 238
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 239
    .line 240
    .line 241
    move-result v5

    .line 242
    if-eqz v5, :cond_a

    .line 243
    .line 244
    iget-object v5, p1, Lejw;->d:Ljava/util/List;

    .line 245
    .line 246
    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v5

    .line 250
    check-cast v5, Leip;

    .line 251
    .line 252
    invoke-virtual {v5, p0}, Leip;->c(Lekp;)F

    .line 253
    .line 254
    .line 255
    move-result v5

    .line 256
    goto :goto_2

    .line 257
    :cond_a
    move v5, v1

    .line 258
    :goto_2
    iget-object v6, p1, Lejw;->e:Ljava/util/List;

    .line 259
    .line 260
    if-eqz v6, :cond_b

    .line 261
    .line 262
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 263
    .line 264
    .line 265
    move-result v6

    .line 266
    if-eqz v6, :cond_b

    .line 267
    .line 268
    iget-object v1, p1, Lejw;->e:Ljava/util/List;

    .line 269
    .line 270
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object v1

    .line 274
    check-cast v1, Leip;

    .line 275
    .line 276
    invoke-virtual {v1, p0}, Leip;->d(Lekp;)F

    .line 277
    .line 278
    .line 279
    move-result v1

    .line 280
    :cond_b
    iget-object v4, p0, Lekp;->f:Lekl;

    .line 281
    .line 282
    iget-object v4, v4, Lekl;->a:Leje;

    .line 283
    .line 284
    iget v4, v4, Leje;->I:I

    .line 285
    .line 286
    if-eq v4, v3, :cond_d

    .line 287
    .line 288
    invoke-direct {p0, p1}, Lekp;->j(Lejy;)F

    .line 289
    .line 290
    .line 291
    move-result v3

    .line 292
    iget-object v4, p0, Lekp;->f:Lekl;

    .line 293
    .line 294
    iget-object v4, v4, Lekl;->a:Leje;

    .line 295
    .line 296
    iget v4, v4, Leje;->I:I

    .line 297
    .line 298
    const/4 v6, 0x2

    .line 299
    if-ne v4, v6, :cond_c

    .line 300
    .line 301
    const/high16 v4, 0x40000000    # 2.0f

    .line 302
    .line 303
    div-float/2addr v3, v4

    .line 304
    :cond_c
    sub-float/2addr p2, v3

    .line 305
    :cond_d
    iget-object v3, p1, Lejw;->n:Leid;

    .line 306
    .line 307
    if-nez v3, :cond_e

    .line 308
    .line 309
    new-instance v3, Lekm;

    .line 310
    .line 311
    invoke-direct {v3, p0, p2, v2}, Lekm;-><init>(Lekp;FF)V

    .line 312
    .line 313
    .line 314
    invoke-direct {p0, p1, v3}, Lekp;->y(Lejy;Lekn;)V

    .line 315
    .line 316
    .line 317
    iget-object v3, v3, Lekm;->c:Landroid/graphics/RectF;

    .line 318
    .line 319
    new-instance v4, Leid;

    .line 320
    .line 321
    iget v6, v3, Landroid/graphics/RectF;->left:F

    .line 322
    .line 323
    iget v7, v3, Landroid/graphics/RectF;->top:F

    .line 324
    .line 325
    invoke-virtual {v3}, Landroid/graphics/RectF;->width()F

    .line 326
    .line 327
    .line 328
    move-result v8

    .line 329
    invoke-virtual {v3}, Landroid/graphics/RectF;->height()F

    .line 330
    .line 331
    .line 332
    move-result v3

    .line 333
    invoke-direct {v4, v6, v7, v8, v3}, Leid;-><init>(FFFF)V

    .line 334
    .line 335
    .line 336
    iput-object v4, p1, Lejw;->n:Leid;

    .line 337
    .line 338
    :cond_e
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 339
    .line 340
    .line 341
    new-instance v3, Landroid/graphics/Path;

    .line 342
    .line 343
    invoke-direct {v3}, Landroid/graphics/Path;-><init>()V

    .line 344
    .line 345
    .line 346
    add-float/2addr p2, v5

    .line 347
    add-float/2addr v2, v1

    .line 348
    new-instance v1, Lekk;

    .line 349
    .line 350
    invoke-direct {v1, p0, p2, v2, v3}, Lekk;-><init>(Lekp;FFLandroid/graphics/Path;)V

    .line 351
    .line 352
    .line 353
    invoke-direct {p0, p1, v1}, Lekp;->y(Lejy;Lekn;)V

    .line 354
    .line 355
    .line 356
    invoke-direct {p0}, Lekp;->k()Landroid/graphics/Path$FillType;

    .line 357
    .line 358
    .line 359
    move-result-object p1

    .line 360
    invoke-virtual {p3, p1}, Landroid/graphics/Path;->setFillType(Landroid/graphics/Path$FillType;)V

    .line 361
    .line 362
    .line 363
    invoke-virtual {p3, v3, p4}, Landroid/graphics/Path;->addPath(Landroid/graphics/Path;Landroid/graphics/Matrix;)V

    .line 364
    .line 365
    .line 366
    goto :goto_4

    .line 367
    :cond_f
    instance-of p2, p1, Leil;

    .line 368
    .line 369
    if-eqz p2, :cond_14

    .line 370
    .line 371
    check-cast p1, Leil;

    .line 372
    .line 373
    invoke-direct {p0, v1, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 374
    .line 375
    .line 376
    invoke-direct {p0}, Lekp;->Q()Z

    .line 377
    .line 378
    .line 379
    move-result p2

    .line 380
    if-eqz p2, :cond_15

    .line 381
    .line 382
    invoke-virtual {p0}, Lekp;->i()Z

    .line 383
    .line 384
    .line 385
    move-result p2

    .line 386
    if-eqz p2, :cond_15

    .line 387
    .line 388
    iget-object p2, p1, Leil;->e:Landroid/graphics/Matrix;

    .line 389
    .line 390
    if-eqz p2, :cond_10

    .line 391
    .line 392
    invoke-virtual {p4, p2}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 393
    .line 394
    .line 395
    :cond_10
    instance-of p2, p1, Lejb;

    .line 396
    .line 397
    if-eqz p2, :cond_11

    .line 398
    .line 399
    move-object p2, p1

    .line 400
    check-cast p2, Lejb;

    .line 401
    .line 402
    invoke-direct {p0, p2}, Lekp;->o(Lejb;)Landroid/graphics/Path;

    .line 403
    .line 404
    .line 405
    move-result-object p2

    .line 406
    goto :goto_3

    .line 407
    :cond_11
    instance-of p2, p1, Leie;

    .line 408
    .line 409
    if-eqz p2, :cond_12

    .line 410
    .line 411
    move-object p2, p1

    .line 412
    check-cast p2, Leie;

    .line 413
    .line 414
    invoke-direct {p0, p2}, Lekp;->l(Leie;)Landroid/graphics/Path;

    .line 415
    .line 416
    .line 417
    move-result-object p2

    .line 418
    goto :goto_3

    .line 419
    :cond_12
    instance-of p2, p1, Leij;

    .line 420
    .line 421
    if-eqz p2, :cond_13

    .line 422
    .line 423
    move-object p2, p1

    .line 424
    check-cast p2, Leij;

    .line 425
    .line 426
    invoke-direct {p0, p2}, Lekp;->m(Leij;)Landroid/graphics/Path;

    .line 427
    .line 428
    .line 429
    move-result-object p2

    .line 430
    goto :goto_3

    .line 431
    :cond_13
    instance-of p2, p1, Leiz;

    .line 432
    .line 433
    if-eqz p2, :cond_15

    .line 434
    .line 435
    move-object p2, p1

    .line 436
    check-cast p2, Leiz;

    .line 437
    .line 438
    invoke-direct {p0, p2}, Lekp;->n(Leiz;)Landroid/graphics/Path;

    .line 439
    .line 440
    .line 441
    move-result-object p2

    .line 442
    :goto_3
    invoke-direct {p0, p1}, Lekp;->s(Lejk;)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {p2}, Landroid/graphics/Path;->getFillType()Landroid/graphics/Path$FillType;

    .line 446
    .line 447
    .line 448
    move-result-object p1

    .line 449
    invoke-virtual {p3, p1}, Landroid/graphics/Path;->setFillType(Landroid/graphics/Path$FillType;)V

    .line 450
    .line 451
    .line 452
    invoke-virtual {p3, p2, p4}, Landroid/graphics/Path;->addPath(Landroid/graphics/Path;Landroid/graphics/Matrix;)V

    .line 453
    .line 454
    .line 455
    goto :goto_4

    .line 456
    :cond_14
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 457
    .line 458
    .line 459
    move-result-object p1

    .line 460
    invoke-virtual {p1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 461
    .line 462
    .line 463
    move-result-object p1

    .line 464
    new-array p2, v3, [Ljava/lang/Object;

    .line 465
    .line 466
    aput-object p1, p2, v4

    .line 467
    .line 468
    const-string p1, "Invalid %s element found in clipPath definition"

    .line 469
    .line 470
    invoke-static {p1, p2}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 471
    .line 472
    .line 473
    :cond_15
    :goto_4
    invoke-virtual {v0}, Landroid/graphics/Canvas;->restore()V

    .line 474
    .line 475
    .line 476
    iget-object p1, p0, Lekp;->g:Ljava/util/Stack;

    .line 477
    .line 478
    invoke-virtual {p1}, Ljava/util/Stack;->pop()Ljava/lang/Object;

    .line 479
    .line 480
    .line 481
    move-result-object p1

    .line 482
    check-cast p1, Lekl;

    .line 483
    .line 484
    iput-object p1, p0, Lekp;->f:Lekl;

    .line 485
    .line 486
    :cond_16
    return-void
.end method

.method private final s(Lejk;)V
    .locals 1

    .line 1
    iget-object v0, p1, Lejk;->n:Leid;

    .line 2
    .line 3
    invoke-direct {p0, p1, v0}, Lekp;->t(Lejk;Leid;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private final t(Lejk;Leid;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object v0, v0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget-object v0, v0, Leje;->w:Ljava/lang/String;

    .line 6
    .line 7
    if-eqz v0, :cond_7

    .line 8
    .line 9
    iget-object v1, p1, Lejk;->t:Leke;

    .line 10
    .line 11
    invoke-virtual {v1, v0}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/4 v1, 0x1

    .line 16
    const/4 v2, 0x0

    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 20
    .line 21
    iget-object p0, p0, Lekl;->a:Leje;

    .line 22
    .line 23
    iget-object p0, p0, Leje;->w:Ljava/lang/String;

    .line 24
    .line 25
    new-array p1, v1, [Ljava/lang/Object;

    .line 26
    .line 27
    aput-object p0, p1, v2

    .line 28
    .line 29
    const-string p0, "ClipPath reference \'%s\' not found"

    .line 30
    .line 31
    invoke-static {p0, p1}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :cond_0
    check-cast v0, Leif;

    .line 36
    .line 37
    iget-object v3, v0, Leif;->i:Ljava/util/List;

    .line 38
    .line 39
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_1

    .line 44
    .line 45
    iget-object p0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 46
    .line 47
    invoke-virtual {p0, v2, v2, v2, v2}, Landroid/graphics/Canvas;->clipRect(IIII)Z

    .line 48
    .line 49
    .line 50
    return-void

    .line 51
    :cond_1
    iget-object v3, v0, Leif;->a:Ljava/lang/Boolean;

    .line 52
    .line 53
    if-eqz v3, :cond_2

    .line 54
    .line 55
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    if-nez v3, :cond_2

    .line 60
    .line 61
    move v3, v2

    .line 62
    goto :goto_0

    .line 63
    :cond_2
    move v3, v1

    .line 64
    :goto_0
    instance-of v4, p1, Leim;

    .line 65
    .line 66
    if-eqz v4, :cond_3

    .line 67
    .line 68
    if-nez v3, :cond_3

    .line 69
    .line 70
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    new-array p1, v1, [Ljava/lang/Object;

    .line 79
    .line 80
    aput-object p0, p1, v2

    .line 81
    .line 82
    const-string p0, "<clipPath clipPathUnits=\"objectBoundingBox\"> is not supported when referenced from container elements (like %s)"

    .line 83
    .line 84
    invoke-static {p0, p1}, Lekp;->h(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :cond_3
    iget-object p1, p0, Lekp;->g:Ljava/util/Stack;

    .line 89
    .line 90
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 91
    .line 92
    invoke-virtual {p1, v2}, Ljava/util/Stack;->push(Ljava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    iget-object p1, p0, Lekp;->f:Lekl;

    .line 96
    .line 97
    invoke-virtual {p1}, Lekl;->clone()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    check-cast p1, Lekl;

    .line 102
    .line 103
    iput-object p1, p0, Lekp;->f:Lekl;

    .line 104
    .line 105
    new-instance p1, Landroid/graphics/Matrix;

    .line 106
    .line 107
    invoke-direct {p1}, Landroid/graphics/Matrix;-><init>()V

    .line 108
    .line 109
    .line 110
    if-nez v3, :cond_4

    .line 111
    .line 112
    new-instance v2, Landroid/graphics/Matrix;

    .line 113
    .line 114
    invoke-direct {v2}, Landroid/graphics/Matrix;-><init>()V

    .line 115
    .line 116
    .line 117
    iget v3, p2, Leid;->a:F

    .line 118
    .line 119
    iget v4, p2, Leid;->b:F

    .line 120
    .line 121
    invoke-virtual {v2, v3, v4}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 122
    .line 123
    .line 124
    iget v3, p2, Leid;->c:F

    .line 125
    .line 126
    iget p2, p2, Leid;->d:F

    .line 127
    .line 128
    invoke-virtual {v2, v3, p2}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 129
    .line 130
    .line 131
    iget-object p2, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 132
    .line 133
    invoke-virtual {p2, v2}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 134
    .line 135
    .line 136
    new-instance p2, Landroid/graphics/Matrix;

    .line 137
    .line 138
    invoke-direct {p2}, Landroid/graphics/Matrix;-><init>()V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v2, p2}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 142
    .line 143
    .line 144
    move-result v2

    .line 145
    if-eqz v2, :cond_4

    .line 146
    .line 147
    invoke-virtual {p1, p2}, Landroid/graphics/Matrix;->postConcat(Landroid/graphics/Matrix;)Z

    .line 148
    .line 149
    .line 150
    :cond_4
    iget-object p2, v0, Leif;->b:Landroid/graphics/Matrix;

    .line 151
    .line 152
    if-eqz p2, :cond_5

    .line 153
    .line 154
    iget-object v2, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 155
    .line 156
    invoke-virtual {v2, p2}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 157
    .line 158
    .line 159
    new-instance v2, Landroid/graphics/Matrix;

    .line 160
    .line 161
    invoke-direct {v2}, Landroid/graphics/Matrix;-><init>()V

    .line 162
    .line 163
    .line 164
    invoke-virtual {p2, v2}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 165
    .line 166
    .line 167
    move-result p2

    .line 168
    if-eqz p2, :cond_5

    .line 169
    .line 170
    invoke-virtual {p1, v2}, Landroid/graphics/Matrix;->postConcat(Landroid/graphics/Matrix;)Z

    .line 171
    .line 172
    .line 173
    :cond_5
    invoke-direct {p0, v0}, Lekp;->p(Lejn;)Lekl;

    .line 174
    .line 175
    .line 176
    move-result-object p2

    .line 177
    iput-object p2, p0, Lekp;->f:Lekl;

    .line 178
    .line 179
    invoke-direct {p0, v0}, Lekp;->s(Lejk;)V

    .line 180
    .line 181
    .line 182
    new-instance p2, Landroid/graphics/Path;

    .line 183
    .line 184
    invoke-direct {p2}, Landroid/graphics/Path;-><init>()V

    .line 185
    .line 186
    .line 187
    iget-object v0, v0, Leif;->i:Ljava/util/List;

    .line 188
    .line 189
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    if-eqz v2, :cond_6

    .line 198
    .line 199
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    check-cast v2, Lejn;

    .line 204
    .line 205
    new-instance v3, Landroid/graphics/Matrix;

    .line 206
    .line 207
    invoke-direct {v3}, Landroid/graphics/Matrix;-><init>()V

    .line 208
    .line 209
    .line 210
    invoke-direct {p0, v2, v1, p2, v3}, Lekp;->r(Lejn;ZLandroid/graphics/Path;Landroid/graphics/Matrix;)V

    .line 211
    .line 212
    .line 213
    goto :goto_1

    .line 214
    :cond_6
    iget-object v0, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 215
    .line 216
    invoke-virtual {v0, p2}, Landroid/graphics/Canvas;->clipPath(Landroid/graphics/Path;)Z

    .line 217
    .line 218
    .line 219
    iget-object p2, p0, Lekp;->g:Ljava/util/Stack;

    .line 220
    .line 221
    invoke-virtual {p2}, Ljava/util/Stack;->pop()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object p2

    .line 225
    check-cast p2, Lekl;

    .line 226
    .line 227
    iput-object p2, p0, Lekp;->f:Lekl;

    .line 228
    .line 229
    invoke-virtual {v0, p1}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 230
    .line 231
    .line 232
    :cond_7
    return-void
.end method

.method private final u(Lejk;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object v0, v0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget-object v0, v0, Leje;->b:Lejo;

    .line 6
    .line 7
    instance-of v1, v0, Leiu;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p1, Lejk;->n:Leid;

    .line 12
    .line 13
    check-cast v0, Leiu;

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    invoke-direct {p0, v2, v1, v0}, Lekp;->v(ZLeid;Leiu;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 20
    .line 21
    iget-object v0, v0, Lekl;->a:Leje;

    .line 22
    .line 23
    iget-object v0, v0, Leje;->d:Lejo;

    .line 24
    .line 25
    instance-of v1, v0, Leiu;

    .line 26
    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    iget-object p1, p1, Lejk;->n:Leid;

    .line 30
    .line 31
    check-cast v0, Leiu;

    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    invoke-direct {p0, v1, p1, v0}, Lekp;->v(ZLeid;Leiu;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method

.method private final v(ZLeid;Leiu;)V
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    iget-object v4, v0, Lekp;->e:Leke;

    .line 10
    .line 11
    iget-object v5, v3, Leiu;->a:Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {v4, v5}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    const/4 v6, 0x2

    .line 18
    const/4 v7, 0x1

    .line 19
    const/4 v8, 0x0

    .line 20
    if-nez v4, :cond_3

    .line 21
    .line 22
    if-eq v7, v1, :cond_0

    .line 23
    .line 24
    const-string v2, "Stroke"

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const-string v2, "Fill"

    .line 28
    .line 29
    :goto_0
    new-array v4, v6, [Ljava/lang/Object;

    .line 30
    .line 31
    aput-object v2, v4, v8

    .line 32
    .line 33
    aput-object v5, v4, v7

    .line 34
    .line 35
    const-string v2, "%s reference \'%s\' not found"

    .line 36
    .line 37
    invoke-static {v2, v4}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    iget-object v2, v3, Leiu;->b:Lejo;

    .line 41
    .line 42
    if-eqz v2, :cond_1

    .line 43
    .line 44
    iget-object v0, v0, Lekp;->f:Lekl;

    .line 45
    .line 46
    invoke-static {v0, v1, v2}, Lekp;->aa(Lekl;ZLejo;)V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :cond_1
    iget-object v0, v0, Lekp;->f:Lekl;

    .line 51
    .line 52
    if-eqz v1, :cond_2

    .line 53
    .line 54
    iput-boolean v8, v0, Lekl;->b:Z

    .line 55
    .line 56
    return-void

    .line 57
    :cond_2
    iput-boolean v8, v0, Lekl;->c:Z

    .line 58
    .line 59
    return-void

    .line 60
    :cond_3
    instance-of v3, v4, Lejm;

    .line 61
    .line 62
    const/high16 v10, 0x3f800000    # 1.0f

    .line 63
    .line 64
    if-eqz v3, :cond_1c

    .line 65
    .line 66
    move-object v3, v4

    .line 67
    check-cast v3, Lejm;

    .line 68
    .line 69
    iget-object v12, v3, Lejm;->d:Ljava/lang/String;

    .line 70
    .line 71
    if-eqz v12, :cond_4

    .line 72
    .line 73
    invoke-direct {v0, v3, v12}, Lekp;->A(Leik;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :cond_4
    iget-object v12, v3, Lejm;->b:Ljava/lang/Boolean;

    .line 77
    .line 78
    if-eqz v12, :cond_5

    .line 79
    .line 80
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 81
    .line 82
    .line 83
    move-result v12

    .line 84
    if-eqz v12, :cond_5

    .line 85
    .line 86
    move v12, v7

    .line 87
    goto :goto_1

    .line 88
    :cond_5
    move v12, v8

    .line 89
    :goto_1
    iget-object v13, v0, Lekp;->f:Lekl;

    .line 90
    .line 91
    if-eqz v1, :cond_6

    .line 92
    .line 93
    iget-object v1, v13, Lekl;->d:Landroid/graphics/Paint;

    .line 94
    .line 95
    move-object v13, v1

    .line 96
    move v1, v7

    .line 97
    goto :goto_2

    .line 98
    :cond_6
    iget-object v1, v13, Lekl;->e:Landroid/graphics/Paint;

    .line 99
    .line 100
    move-object v13, v1

    .line 101
    move v1, v8

    .line 102
    :goto_2
    move v14, v1

    .line 103
    if-eqz v12, :cond_a

    .line 104
    .line 105
    invoke-virtual {v0}, Lekp;->b()Leid;

    .line 106
    .line 107
    .line 108
    move-result-object v15

    .line 109
    iget-object v9, v3, Lejm;->f:Leip;

    .line 110
    .line 111
    if-eqz v9, :cond_7

    .line 112
    .line 113
    invoke-virtual {v9, v0}, Leip;->c(Lekp;)F

    .line 114
    .line 115
    .line 116
    move-result v9

    .line 117
    goto :goto_3

    .line 118
    :cond_7
    const/4 v9, 0x0

    .line 119
    :goto_3
    const/16 v16, 0x0

    .line 120
    .line 121
    iget-object v11, v3, Lejm;->g:Leip;

    .line 122
    .line 123
    if-eqz v11, :cond_8

    .line 124
    .line 125
    invoke-virtual {v11, v0}, Leip;->d(Lekp;)F

    .line 126
    .line 127
    .line 128
    move-result v11

    .line 129
    goto :goto_4

    .line 130
    :cond_8
    move/from16 v11, v16

    .line 131
    .line 132
    :goto_4
    iget-object v5, v3, Lejm;->h:Leip;

    .line 133
    .line 134
    if-eqz v5, :cond_9

    .line 135
    .line 136
    invoke-virtual {v5, v0}, Leip;->c(Lekp;)F

    .line 137
    .line 138
    .line 139
    move-result v5

    .line 140
    goto :goto_5

    .line 141
    :cond_9
    iget v5, v15, Leid;->c:F

    .line 142
    .line 143
    :goto_5
    iget-object v15, v3, Lejm;->i:Leip;

    .line 144
    .line 145
    if-eqz v15, :cond_e

    .line 146
    .line 147
    invoke-virtual {v15, v0}, Leip;->d(Lekp;)F

    .line 148
    .line 149
    .line 150
    move-result v15

    .line 151
    goto :goto_9

    .line 152
    :cond_a
    const/16 v16, 0x0

    .line 153
    .line 154
    iget-object v5, v3, Lejm;->f:Leip;

    .line 155
    .line 156
    if-eqz v5, :cond_b

    .line 157
    .line 158
    invoke-virtual {v5, v0, v10}, Leip;->b(Lekp;F)F

    .line 159
    .line 160
    .line 161
    move-result v5

    .line 162
    move v9, v5

    .line 163
    goto :goto_6

    .line 164
    :cond_b
    move/from16 v9, v16

    .line 165
    .line 166
    :goto_6
    iget-object v5, v3, Lejm;->g:Leip;

    .line 167
    .line 168
    if-eqz v5, :cond_c

    .line 169
    .line 170
    invoke-virtual {v5, v0, v10}, Leip;->b(Lekp;F)F

    .line 171
    .line 172
    .line 173
    move-result v5

    .line 174
    move v11, v5

    .line 175
    goto :goto_7

    .line 176
    :cond_c
    move/from16 v11, v16

    .line 177
    .line 178
    :goto_7
    iget-object v5, v3, Lejm;->h:Leip;

    .line 179
    .line 180
    if-eqz v5, :cond_d

    .line 181
    .line 182
    invoke-virtual {v5, v0, v10}, Leip;->b(Lekp;F)F

    .line 183
    .line 184
    .line 185
    move-result v5

    .line 186
    goto :goto_8

    .line 187
    :cond_d
    move v5, v10

    .line 188
    :goto_8
    iget-object v15, v3, Lejm;->i:Leip;

    .line 189
    .line 190
    if-eqz v15, :cond_e

    .line 191
    .line 192
    invoke-virtual {v15, v0, v10}, Leip;->b(Lekp;F)F

    .line 193
    .line 194
    .line 195
    move-result v15

    .line 196
    :goto_9
    move/from16 v20, v5

    .line 197
    .line 198
    move/from16 v18, v9

    .line 199
    .line 200
    move/from16 v19, v11

    .line 201
    .line 202
    move/from16 v21, v15

    .line 203
    .line 204
    goto :goto_a

    .line 205
    :cond_e
    move/from16 v20, v5

    .line 206
    .line 207
    move/from16 v18, v9

    .line 208
    .line 209
    move/from16 v19, v11

    .line 210
    .line 211
    move/from16 v21, v16

    .line 212
    .line 213
    :goto_a
    invoke-direct {v0}, Lekp;->M()V

    .line 214
    .line 215
    .line 216
    invoke-direct {v0, v3}, Lekp;->p(Lejn;)Lekl;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    iput-object v5, v0, Lekp;->f:Lekl;

    .line 221
    .line 222
    new-instance v5, Landroid/graphics/Matrix;

    .line 223
    .line 224
    invoke-direct {v5}, Landroid/graphics/Matrix;-><init>()V

    .line 225
    .line 226
    .line 227
    if-nez v12, :cond_f

    .line 228
    .line 229
    iget v9, v2, Leid;->a:F

    .line 230
    .line 231
    iget v11, v2, Leid;->b:F

    .line 232
    .line 233
    invoke-virtual {v5, v9, v11}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 234
    .line 235
    .line 236
    iget v9, v2, Leid;->c:F

    .line 237
    .line 238
    iget v11, v2, Leid;->d:F

    .line 239
    .line 240
    invoke-virtual {v5, v9, v11}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 241
    .line 242
    .line 243
    :cond_f
    iget-object v9, v3, Lejm;->c:Landroid/graphics/Matrix;

    .line 244
    .line 245
    if-eqz v9, :cond_10

    .line 246
    .line 247
    invoke-virtual {v5, v9}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 248
    .line 249
    .line 250
    :cond_10
    iget-object v9, v3, Lejm;->a:Ljava/util/List;

    .line 251
    .line 252
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 253
    .line 254
    .line 255
    move-result v9

    .line 256
    if-nez v9, :cond_12

    .line 257
    .line 258
    invoke-direct {v0}, Lekp;->L()V

    .line 259
    .line 260
    .line 261
    iget-object v3, v0, Lekp;->f:Lekl;

    .line 262
    .line 263
    if-eqz v14, :cond_11

    .line 264
    .line 265
    iput-boolean v8, v3, Lekl;->b:Z

    .line 266
    .line 267
    goto/16 :goto_f

    .line 268
    .line 269
    :cond_11
    iput-boolean v8, v3, Lekl;->c:Z

    .line 270
    .line 271
    goto/16 :goto_f

    .line 272
    .line 273
    :cond_12
    new-array v11, v9, [I

    .line 274
    .line 275
    new-array v12, v9, [F

    .line 276
    .line 277
    iget-object v14, v3, Lejm;->a:Ljava/util/List;

    .line 278
    .line 279
    invoke-interface {v14}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 280
    .line 281
    .line 282
    move-result-object v14

    .line 283
    move v15, v8

    .line 284
    const/high16 v17, -0x40800000    # -1.0f

    .line 285
    .line 286
    :goto_b
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 287
    .line 288
    .line 289
    move-result v22

    .line 290
    if-eqz v22, :cond_16

    .line 291
    .line 292
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v22

    .line 296
    check-cast v22, Lejn;

    .line 297
    .line 298
    move-object/from16 v8, v22

    .line 299
    .line 300
    check-cast v8, Lejd;

    .line 301
    .line 302
    iget-object v10, v8, Lejd;->a:Ljava/lang/Float;

    .line 303
    .line 304
    if-eqz v10, :cond_13

    .line 305
    .line 306
    invoke-virtual {v10}, Ljava/lang/Float;->floatValue()F

    .line 307
    .line 308
    .line 309
    move-result v10

    .line 310
    goto :goto_c

    .line 311
    :cond_13
    move/from16 v10, v16

    .line 312
    .line 313
    :goto_c
    if-eqz v15, :cond_14

    .line 314
    .line 315
    cmpl-float v22, v10, v17

    .line 316
    .line 317
    if-gez v22, :cond_14

    .line 318
    .line 319
    aput v17, v12, v15

    .line 320
    .line 321
    goto :goto_d

    .line 322
    :cond_14
    aput v10, v12, v15

    .line 323
    .line 324
    move/from16 v17, v10

    .line 325
    .line 326
    :goto_d
    invoke-direct {v0}, Lekp;->M()V

    .line 327
    .line 328
    .line 329
    iget-object v10, v0, Lekp;->f:Lekl;

    .line 330
    .line 331
    invoke-direct {v0, v10, v8}, Lekp;->O(Lekl;Lejl;)V

    .line 332
    .line 333
    .line 334
    iget-object v8, v0, Lekp;->f:Lekl;

    .line 335
    .line 336
    iget-object v8, v8, Lekl;->a:Leje;

    .line 337
    .line 338
    iget-object v10, v8, Leje;->u:Lejo;

    .line 339
    .line 340
    check-cast v10, Leig;

    .line 341
    .line 342
    if-nez v10, :cond_15

    .line 343
    .line 344
    sget-object v10, Leig;->a:Leig;

    .line 345
    .line 346
    :cond_15
    iget-object v8, v8, Leje;->v:Ljava/lang/Float;

    .line 347
    .line 348
    invoke-virtual {v8}, Ljava/lang/Float;->floatValue()F

    .line 349
    .line 350
    .line 351
    move-result v8

    .line 352
    invoke-static {v8}, Lekp;->W(F)I

    .line 353
    .line 354
    .line 355
    move-result v8

    .line 356
    shl-int/lit8 v8, v8, 0x18

    .line 357
    .line 358
    iget v10, v10, Leig;->b:I

    .line 359
    .line 360
    or-int/2addr v8, v10

    .line 361
    aput v8, v11, v15

    .line 362
    .line 363
    invoke-direct {v0}, Lekp;->L()V

    .line 364
    .line 365
    .line 366
    add-int/lit8 v15, v15, 0x1

    .line 367
    .line 368
    goto :goto_b

    .line 369
    :cond_16
    cmpl-float v8, v18, v20

    .line 370
    .line 371
    if-nez v8, :cond_17

    .line 372
    .line 373
    cmpl-float v8, v19, v21

    .line 374
    .line 375
    if-eqz v8, :cond_18

    .line 376
    .line 377
    :cond_17
    if-ne v9, v7, :cond_19

    .line 378
    .line 379
    :cond_18
    invoke-direct {v0}, Lekp;->L()V

    .line 380
    .line 381
    .line 382
    add-int/lit8 v9, v9, -0x1

    .line 383
    .line 384
    aget v3, v11, v9

    .line 385
    .line 386
    invoke-virtual {v13, v3}, Landroid/graphics/Paint;->setColor(I)V

    .line 387
    .line 388
    .line 389
    goto :goto_f

    .line 390
    :cond_19
    sget-object v8, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 391
    .line 392
    iget v3, v3, Lejm;->e:I

    .line 393
    .line 394
    if-eqz v3, :cond_1b

    .line 395
    .line 396
    if-ne v3, v6, :cond_1a

    .line 397
    .line 398
    sget-object v8, Landroid/graphics/Shader$TileMode;->MIRROR:Landroid/graphics/Shader$TileMode;

    .line 399
    .line 400
    goto :goto_e

    .line 401
    :cond_1a
    const/4 v9, 0x3

    .line 402
    if-ne v3, v9, :cond_1b

    .line 403
    .line 404
    sget-object v8, Landroid/graphics/Shader$TileMode;->REPEAT:Landroid/graphics/Shader$TileMode;

    .line 405
    .line 406
    :cond_1b
    :goto_e
    move-object/from16 v24, v8

    .line 407
    .line 408
    invoke-direct {v0}, Lekp;->L()V

    .line 409
    .line 410
    .line 411
    new-instance v17, Landroid/graphics/LinearGradient;

    .line 412
    .line 413
    move-object/from16 v22, v11

    .line 414
    .line 415
    move-object/from16 v23, v12

    .line 416
    .line 417
    invoke-direct/range {v17 .. v24}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 418
    .line 419
    .line 420
    move-object/from16 v3, v17

    .line 421
    .line 422
    invoke-virtual {v3, v5}, Landroid/graphics/LinearGradient;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 423
    .line 424
    .line 425
    invoke-virtual {v13, v3}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 426
    .line 427
    .line 428
    goto :goto_f

    .line 429
    :cond_1c
    const/16 v16, 0x0

    .line 430
    .line 431
    :goto_f
    instance-of v3, v4, Lejq;

    .line 432
    .line 433
    if-eqz v3, :cond_32

    .line 434
    .line 435
    move-object v3, v4

    .line 436
    check-cast v3, Lejq;

    .line 437
    .line 438
    iget-object v5, v3, Lejq;->d:Ljava/lang/String;

    .line 439
    .line 440
    if-eqz v5, :cond_1d

    .line 441
    .line 442
    invoke-direct {v0, v3, v5}, Lekp;->A(Leik;Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    :cond_1d
    iget-object v5, v3, Lejq;->b:Ljava/lang/Boolean;

    .line 446
    .line 447
    if-eqz v5, :cond_1e

    .line 448
    .line 449
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 450
    .line 451
    .line 452
    move-result v5

    .line 453
    if-eqz v5, :cond_1e

    .line 454
    .line 455
    move v5, v7

    .line 456
    goto :goto_10

    .line 457
    :cond_1e
    const/4 v5, 0x0

    .line 458
    :goto_10
    iget-object v8, v0, Lekp;->f:Lekl;

    .line 459
    .line 460
    if-eqz v1, :cond_1f

    .line 461
    .line 462
    iget-object v8, v8, Lekl;->d:Landroid/graphics/Paint;

    .line 463
    .line 464
    move v9, v7

    .line 465
    goto :goto_11

    .line 466
    :cond_1f
    iget-object v8, v8, Lekl;->e:Landroid/graphics/Paint;

    .line 467
    .line 468
    const/4 v9, 0x0

    .line 469
    :goto_11
    if-eqz v5, :cond_23

    .line 470
    .line 471
    new-instance v10, Leip;

    .line 472
    .line 473
    const/high16 v11, 0x42480000    # 50.0f

    .line 474
    .line 475
    const/16 v12, 0x9

    .line 476
    .line 477
    invoke-direct {v10, v11, v12}, Leip;-><init>(FI)V

    .line 478
    .line 479
    .line 480
    iget-object v11, v3, Lejq;->f:Leip;

    .line 481
    .line 482
    if-eqz v11, :cond_20

    .line 483
    .line 484
    invoke-virtual {v11, v0}, Leip;->c(Lekp;)F

    .line 485
    .line 486
    .line 487
    move-result v11

    .line 488
    goto :goto_12

    .line 489
    :cond_20
    invoke-virtual {v10, v0}, Leip;->c(Lekp;)F

    .line 490
    .line 491
    .line 492
    move-result v11

    .line 493
    :goto_12
    iget-object v12, v3, Lejq;->g:Leip;

    .line 494
    .line 495
    if-eqz v12, :cond_21

    .line 496
    .line 497
    invoke-virtual {v12, v0}, Leip;->d(Lekp;)F

    .line 498
    .line 499
    .line 500
    move-result v12

    .line 501
    goto :goto_13

    .line 502
    :cond_21
    invoke-virtual {v10, v0}, Leip;->d(Lekp;)F

    .line 503
    .line 504
    .line 505
    move-result v12

    .line 506
    :goto_13
    iget-object v13, v3, Lejq;->h:Leip;

    .line 507
    .line 508
    if-eqz v13, :cond_22

    .line 509
    .line 510
    invoke-virtual {v13, v0}, Leip;->a(Lekp;)F

    .line 511
    .line 512
    .line 513
    move-result v10

    .line 514
    goto :goto_14

    .line 515
    :cond_22
    invoke-virtual {v10, v0}, Leip;->a(Lekp;)F

    .line 516
    .line 517
    .line 518
    move-result v10

    .line 519
    :goto_14
    move/from16 v20, v10

    .line 520
    .line 521
    move/from16 v18, v11

    .line 522
    .line 523
    move/from16 v19, v12

    .line 524
    .line 525
    goto :goto_17

    .line 526
    :cond_23
    iget-object v10, v3, Lejq;->f:Leip;

    .line 527
    .line 528
    const/high16 v11, 0x3f000000    # 0.5f

    .line 529
    .line 530
    const/high16 v12, 0x3f800000    # 1.0f

    .line 531
    .line 532
    if-eqz v10, :cond_24

    .line 533
    .line 534
    invoke-virtual {v10, v0, v12}, Leip;->b(Lekp;F)F

    .line 535
    .line 536
    .line 537
    move-result v10

    .line 538
    goto :goto_15

    .line 539
    :cond_24
    move v10, v11

    .line 540
    :goto_15
    iget-object v13, v3, Lejq;->g:Leip;

    .line 541
    .line 542
    if-eqz v13, :cond_25

    .line 543
    .line 544
    invoke-virtual {v13, v0, v12}, Leip;->b(Lekp;F)F

    .line 545
    .line 546
    .line 547
    move-result v13

    .line 548
    goto :goto_16

    .line 549
    :cond_25
    move v13, v11

    .line 550
    :goto_16
    iget-object v14, v3, Lejq;->h:Leip;

    .line 551
    .line 552
    if-eqz v14, :cond_26

    .line 553
    .line 554
    invoke-virtual {v14, v0, v12}, Leip;->b(Lekp;F)F

    .line 555
    .line 556
    .line 557
    move-result v11

    .line 558
    :cond_26
    move/from16 v18, v10

    .line 559
    .line 560
    move/from16 v20, v11

    .line 561
    .line 562
    move/from16 v19, v13

    .line 563
    .line 564
    :goto_17
    invoke-direct {v0}, Lekp;->M()V

    .line 565
    .line 566
    .line 567
    invoke-direct {v0, v3}, Lekp;->p(Lejn;)Lekl;

    .line 568
    .line 569
    .line 570
    move-result-object v10

    .line 571
    iput-object v10, v0, Lekp;->f:Lekl;

    .line 572
    .line 573
    new-instance v10, Landroid/graphics/Matrix;

    .line 574
    .line 575
    invoke-direct {v10}, Landroid/graphics/Matrix;-><init>()V

    .line 576
    .line 577
    .line 578
    if-nez v5, :cond_27

    .line 579
    .line 580
    iget v5, v2, Leid;->a:F

    .line 581
    .line 582
    iget v11, v2, Leid;->b:F

    .line 583
    .line 584
    invoke-virtual {v10, v5, v11}, Landroid/graphics/Matrix;->preTranslate(FF)Z

    .line 585
    .line 586
    .line 587
    iget v5, v2, Leid;->c:F

    .line 588
    .line 589
    iget v2, v2, Leid;->d:F

    .line 590
    .line 591
    invoke-virtual {v10, v5, v2}, Landroid/graphics/Matrix;->preScale(FF)Z

    .line 592
    .line 593
    .line 594
    :cond_27
    iget-object v2, v3, Lejq;->c:Landroid/graphics/Matrix;

    .line 595
    .line 596
    if-eqz v2, :cond_28

    .line 597
    .line 598
    invoke-virtual {v10, v2}, Landroid/graphics/Matrix;->preConcat(Landroid/graphics/Matrix;)Z

    .line 599
    .line 600
    .line 601
    :cond_28
    iget-object v2, v3, Lejq;->a:Ljava/util/List;

    .line 602
    .line 603
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 604
    .line 605
    .line 606
    move-result v2

    .line 607
    if-nez v2, :cond_2a

    .line 608
    .line 609
    invoke-direct {v0}, Lekp;->L()V

    .line 610
    .line 611
    .line 612
    iget-object v2, v0, Lekp;->f:Lekl;

    .line 613
    .line 614
    const/4 v3, 0x0

    .line 615
    if-eqz v9, :cond_29

    .line 616
    .line 617
    iput-boolean v3, v2, Lekl;->b:Z

    .line 618
    .line 619
    goto/16 :goto_1c

    .line 620
    .line 621
    :cond_29
    iput-boolean v3, v2, Lekl;->c:Z

    .line 622
    .line 623
    goto/16 :goto_1c

    .line 624
    .line 625
    :cond_2a
    new-array v5, v2, [I

    .line 626
    .line 627
    new-array v9, v2, [F

    .line 628
    .line 629
    iget-object v11, v3, Lejq;->a:Ljava/util/List;

    .line 630
    .line 631
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 632
    .line 633
    .line 634
    move-result-object v11

    .line 635
    const/4 v12, 0x0

    .line 636
    const/high16 v13, -0x40800000    # -1.0f

    .line 637
    .line 638
    :goto_18
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 639
    .line 640
    .line 641
    move-result v14

    .line 642
    if-eqz v14, :cond_2e

    .line 643
    .line 644
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 645
    .line 646
    .line 647
    move-result-object v14

    .line 648
    check-cast v14, Lejn;

    .line 649
    .line 650
    check-cast v14, Lejd;

    .line 651
    .line 652
    iget-object v15, v14, Lejd;->a:Ljava/lang/Float;

    .line 653
    .line 654
    if-eqz v15, :cond_2b

    .line 655
    .line 656
    invoke-virtual {v15}, Ljava/lang/Float;->floatValue()F

    .line 657
    .line 658
    .line 659
    move-result v15

    .line 660
    goto :goto_19

    .line 661
    :cond_2b
    move/from16 v15, v16

    .line 662
    .line 663
    :goto_19
    if-eqz v12, :cond_2c

    .line 664
    .line 665
    cmpl-float v17, v15, v13

    .line 666
    .line 667
    if-gez v17, :cond_2c

    .line 668
    .line 669
    aput v13, v9, v12

    .line 670
    .line 671
    goto :goto_1a

    .line 672
    :cond_2c
    aput v15, v9, v12

    .line 673
    .line 674
    move v13, v15

    .line 675
    :goto_1a
    invoke-direct {v0}, Lekp;->M()V

    .line 676
    .line 677
    .line 678
    iget-object v15, v0, Lekp;->f:Lekl;

    .line 679
    .line 680
    invoke-direct {v0, v15, v14}, Lekp;->O(Lekl;Lejl;)V

    .line 681
    .line 682
    .line 683
    iget-object v14, v0, Lekp;->f:Lekl;

    .line 684
    .line 685
    iget-object v14, v14, Lekl;->a:Leje;

    .line 686
    .line 687
    iget-object v15, v14, Leje;->u:Lejo;

    .line 688
    .line 689
    check-cast v15, Leig;

    .line 690
    .line 691
    if-nez v15, :cond_2d

    .line 692
    .line 693
    sget-object v15, Leig;->a:Leig;

    .line 694
    .line 695
    :cond_2d
    iget-object v14, v14, Leje;->v:Ljava/lang/Float;

    .line 696
    .line 697
    invoke-virtual {v14}, Ljava/lang/Float;->floatValue()F

    .line 698
    .line 699
    .line 700
    move-result v14

    .line 701
    invoke-static {v14}, Lekp;->W(F)I

    .line 702
    .line 703
    .line 704
    move-result v14

    .line 705
    shl-int/lit8 v14, v14, 0x18

    .line 706
    .line 707
    iget v15, v15, Leig;->b:I

    .line 708
    .line 709
    or-int/2addr v14, v15

    .line 710
    aput v14, v5, v12

    .line 711
    .line 712
    invoke-direct {v0}, Lekp;->L()V

    .line 713
    .line 714
    .line 715
    add-int/lit8 v12, v12, 0x1

    .line 716
    .line 717
    goto :goto_18

    .line 718
    :cond_2e
    cmpl-float v11, v20, v16

    .line 719
    .line 720
    if-eqz v11, :cond_31

    .line 721
    .line 722
    if-eq v2, v7, :cond_31

    .line 723
    .line 724
    sget-object v2, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 725
    .line 726
    iget v3, v3, Lejq;->e:I

    .line 727
    .line 728
    if-eqz v3, :cond_30

    .line 729
    .line 730
    if-ne v3, v6, :cond_2f

    .line 731
    .line 732
    sget-object v2, Landroid/graphics/Shader$TileMode;->MIRROR:Landroid/graphics/Shader$TileMode;

    .line 733
    .line 734
    goto :goto_1b

    .line 735
    :cond_2f
    const/4 v6, 0x3

    .line 736
    if-ne v3, v6, :cond_30

    .line 737
    .line 738
    sget-object v2, Landroid/graphics/Shader$TileMode;->REPEAT:Landroid/graphics/Shader$TileMode;

    .line 739
    .line 740
    :cond_30
    :goto_1b
    move-object/from16 v23, v2

    .line 741
    .line 742
    invoke-direct {v0}, Lekp;->L()V

    .line 743
    .line 744
    .line 745
    new-instance v17, Landroid/graphics/RadialGradient;

    .line 746
    .line 747
    move-object/from16 v21, v5

    .line 748
    .line 749
    move-object/from16 v22, v9

    .line 750
    .line 751
    invoke-direct/range {v17 .. v23}, Landroid/graphics/RadialGradient;-><init>(FFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 752
    .line 753
    .line 754
    move-object/from16 v2, v17

    .line 755
    .line 756
    invoke-virtual {v2, v10}, Landroid/graphics/RadialGradient;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 757
    .line 758
    .line 759
    invoke-virtual {v8, v2}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 760
    .line 761
    .line 762
    goto :goto_1c

    .line 763
    :cond_31
    move-object/from16 v21, v5

    .line 764
    .line 765
    invoke-direct {v0}, Lekp;->L()V

    .line 766
    .line 767
    .line 768
    add-int/lit8 v2, v2, -0x1

    .line 769
    .line 770
    aget v2, v21, v2

    .line 771
    .line 772
    invoke-virtual {v8, v2}, Landroid/graphics/Paint;->setColor(I)V

    .line 773
    .line 774
    .line 775
    :cond_32
    :goto_1c
    instance-of v2, v4, Lejc;

    .line 776
    .line 777
    if-eqz v2, :cond_3a

    .line 778
    .line 779
    check-cast v4, Lejc;

    .line 780
    .line 781
    const-wide v2, 0x180000000L

    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    const-wide v5, 0x100000000L

    .line 787
    .line 788
    .line 789
    .line 790
    .line 791
    const-wide v8, 0x80000000L

    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    if-eqz v1, :cond_36

    .line 797
    .line 798
    iget-object v1, v4, Lejc;->q:Leje;

    .line 799
    .line 800
    invoke-static {v1, v8, v9}, Lekp;->Y(Leje;J)Z

    .line 801
    .line 802
    .line 803
    move-result v1

    .line 804
    if-eqz v1, :cond_34

    .line 805
    .line 806
    iget-object v1, v0, Lekp;->f:Lekl;

    .line 807
    .line 808
    iget-object v8, v1, Lekl;->a:Leje;

    .line 809
    .line 810
    iget-object v9, v4, Lejc;->q:Leje;

    .line 811
    .line 812
    iget-object v9, v9, Leje;->y:Lejo;

    .line 813
    .line 814
    iput-object v9, v8, Leje;->b:Lejo;

    .line 815
    .line 816
    if-eqz v9, :cond_33

    .line 817
    .line 818
    move v8, v7

    .line 819
    goto :goto_1d

    .line 820
    :cond_33
    const/4 v8, 0x0

    .line 821
    :goto_1d
    iput-boolean v8, v1, Lekl;->b:Z

    .line 822
    .line 823
    :cond_34
    iget-object v1, v4, Lejc;->q:Leje;

    .line 824
    .line 825
    invoke-static {v1, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 826
    .line 827
    .line 828
    move-result v1

    .line 829
    if-eqz v1, :cond_35

    .line 830
    .line 831
    iget-object v1, v0, Lekp;->f:Lekl;

    .line 832
    .line 833
    iget-object v1, v1, Lekl;->a:Leje;

    .line 834
    .line 835
    iget-object v5, v4, Lejc;->q:Leje;

    .line 836
    .line 837
    iget-object v5, v5, Leje;->z:Ljava/lang/Float;

    .line 838
    .line 839
    iput-object v5, v1, Leje;->c:Ljava/lang/Float;

    .line 840
    .line 841
    :cond_35
    iget-object v1, v4, Lejc;->q:Leje;

    .line 842
    .line 843
    invoke-static {v1, v2, v3}, Lekp;->Y(Leje;J)Z

    .line 844
    .line 845
    .line 846
    move-result v1

    .line 847
    if-eqz v1, :cond_3a

    .line 848
    .line 849
    iget-object v0, v0, Lekp;->f:Lekl;

    .line 850
    .line 851
    iget-object v1, v0, Lekl;->a:Leje;

    .line 852
    .line 853
    iget-object v1, v1, Leje;->b:Lejo;

    .line 854
    .line 855
    invoke-static {v0, v7, v1}, Lekp;->aa(Lekl;ZLejo;)V

    .line 856
    .line 857
    .line 858
    goto :goto_1e

    .line 859
    :cond_36
    iget-object v1, v4, Lejc;->q:Leje;

    .line 860
    .line 861
    invoke-static {v1, v8, v9}, Lekp;->Y(Leje;J)Z

    .line 862
    .line 863
    .line 864
    move-result v1

    .line 865
    if-eqz v1, :cond_38

    .line 866
    .line 867
    iget-object v1, v0, Lekp;->f:Lekl;

    .line 868
    .line 869
    iget-object v8, v1, Lekl;->a:Leje;

    .line 870
    .line 871
    iget-object v9, v4, Lejc;->q:Leje;

    .line 872
    .line 873
    iget-object v9, v9, Leje;->y:Lejo;

    .line 874
    .line 875
    iput-object v9, v8, Leje;->d:Lejo;

    .line 876
    .line 877
    if-nez v9, :cond_37

    .line 878
    .line 879
    const/4 v7, 0x0

    .line 880
    :cond_37
    iput-boolean v7, v1, Lekl;->c:Z

    .line 881
    .line 882
    :cond_38
    iget-object v1, v4, Lejc;->q:Leje;

    .line 883
    .line 884
    invoke-static {v1, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 885
    .line 886
    .line 887
    move-result v1

    .line 888
    if-eqz v1, :cond_39

    .line 889
    .line 890
    iget-object v1, v0, Lekp;->f:Lekl;

    .line 891
    .line 892
    iget-object v1, v1, Lekl;->a:Leje;

    .line 893
    .line 894
    iget-object v5, v4, Lejc;->q:Leje;

    .line 895
    .line 896
    iget-object v5, v5, Leje;->z:Ljava/lang/Float;

    .line 897
    .line 898
    iput-object v5, v1, Leje;->e:Ljava/lang/Float;

    .line 899
    .line 900
    :cond_39
    iget-object v1, v4, Lejc;->q:Leje;

    .line 901
    .line 902
    invoke-static {v1, v2, v3}, Lekp;->Y(Leje;J)Z

    .line 903
    .line 904
    .line 905
    move-result v1

    .line 906
    if-eqz v1, :cond_3a

    .line 907
    .line 908
    iget-object v0, v0, Lekp;->f:Lekl;

    .line 909
    .line 910
    iget-object v1, v0, Lekl;->a:Leje;

    .line 911
    .line 912
    iget-object v1, v1, Leje;->d:Lejo;

    .line 913
    .line 914
    const/4 v3, 0x0

    .line 915
    invoke-static {v0, v3, v1}, Lekp;->aa(Lekl;ZLejo;)V

    .line 916
    .line 917
    .line 918
    :cond_3a
    :goto_1e
    return-void
.end method

.method private final w(Lejk;Landroid/graphics/Path;)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Lekp;->f:Lekl;

    .line 8
    .line 9
    iget-object v3, v3, Lekl;->a:Leje;

    .line 10
    .line 11
    iget-object v3, v3, Leje;->b:Lejo;

    .line 12
    .line 13
    instance-of v4, v3, Leiu;

    .line 14
    .line 15
    if-eqz v4, :cond_1a

    .line 16
    .line 17
    iget-object v4, v0, Lekp;->e:Leke;

    .line 18
    .line 19
    check-cast v3, Leiu;

    .line 20
    .line 21
    iget-object v3, v3, Leiu;->a:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {v4, v3}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    instance-of v4, v3, Leiy;

    .line 28
    .line 29
    if-eqz v4, :cond_1a

    .line 30
    .line 31
    check-cast v3, Leiy;

    .line 32
    .line 33
    iget-object v4, v3, Leiy;->a:Ljava/lang/Boolean;

    .line 34
    .line 35
    if-eqz v4, :cond_0

    .line 36
    .line 37
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    const/4 v4, 0x1

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    const/4 v4, 0x0

    .line 46
    :goto_0
    iget-object v7, v3, Leiy;->h:Ljava/lang/String;

    .line 47
    .line 48
    if-eqz v7, :cond_1

    .line 49
    .line 50
    invoke-direct {v0, v3, v7}, Lekp;->B(Leiy;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    :cond_1
    const/4 v7, 0x0

    .line 54
    if-eqz v4, :cond_6

    .line 55
    .line 56
    iget-object v4, v3, Leiy;->d:Leip;

    .line 57
    .line 58
    if-eqz v4, :cond_2

    .line 59
    .line 60
    invoke-virtual {v4, v0}, Leip;->c(Lekp;)F

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    goto :goto_1

    .line 65
    :cond_2
    move v4, v7

    .line 66
    :goto_1
    iget-object v8, v3, Leiy;->e:Leip;

    .line 67
    .line 68
    if-eqz v8, :cond_3

    .line 69
    .line 70
    invoke-virtual {v8, v0}, Leip;->d(Lekp;)F

    .line 71
    .line 72
    .line 73
    move-result v8

    .line 74
    goto :goto_2

    .line 75
    :cond_3
    move v8, v7

    .line 76
    :goto_2
    iget-object v9, v3, Leiy;->f:Leip;

    .line 77
    .line 78
    if-eqz v9, :cond_4

    .line 79
    .line 80
    invoke-virtual {v9, v0}, Leip;->c(Lekp;)F

    .line 81
    .line 82
    .line 83
    move-result v9

    .line 84
    goto :goto_3

    .line 85
    :cond_4
    move v9, v7

    .line 86
    :goto_3
    iget-object v10, v3, Leiy;->g:Leip;

    .line 87
    .line 88
    if-eqz v10, :cond_5

    .line 89
    .line 90
    invoke-virtual {v10, v0}, Leip;->d(Lekp;)F

    .line 91
    .line 92
    .line 93
    move-result v10

    .line 94
    goto :goto_8

    .line 95
    :cond_5
    move v10, v7

    .line 96
    goto :goto_8

    .line 97
    :cond_6
    iget-object v4, v3, Leiy;->d:Leip;

    .line 98
    .line 99
    const/high16 v8, 0x3f800000    # 1.0f

    .line 100
    .line 101
    if-eqz v4, :cond_7

    .line 102
    .line 103
    invoke-virtual {v4, v0, v8}, Leip;->b(Lekp;F)F

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    goto :goto_4

    .line 108
    :cond_7
    move v4, v7

    .line 109
    :goto_4
    iget-object v9, v3, Leiy;->e:Leip;

    .line 110
    .line 111
    if-eqz v9, :cond_8

    .line 112
    .line 113
    invoke-virtual {v9, v0, v8}, Leip;->b(Lekp;F)F

    .line 114
    .line 115
    .line 116
    move-result v9

    .line 117
    goto :goto_5

    .line 118
    :cond_8
    move v9, v7

    .line 119
    :goto_5
    iget-object v10, v3, Leiy;->f:Leip;

    .line 120
    .line 121
    if-eqz v10, :cond_9

    .line 122
    .line 123
    invoke-virtual {v10, v0, v8}, Leip;->b(Lekp;F)F

    .line 124
    .line 125
    .line 126
    move-result v10

    .line 127
    goto :goto_6

    .line 128
    :cond_9
    move v10, v7

    .line 129
    :goto_6
    iget-object v11, v3, Leiy;->g:Leip;

    .line 130
    .line 131
    if-eqz v11, :cond_a

    .line 132
    .line 133
    invoke-virtual {v11, v0, v8}, Leip;->b(Lekp;F)F

    .line 134
    .line 135
    .line 136
    move-result v8

    .line 137
    goto :goto_7

    .line 138
    :cond_a
    move v8, v7

    .line 139
    :goto_7
    iget-object v11, v1, Lejk;->n:Leid;

    .line 140
    .line 141
    iget v12, v11, Leid;->a:F

    .line 142
    .line 143
    iget v13, v11, Leid;->c:F

    .line 144
    .line 145
    mul-float/2addr v4, v13

    .line 146
    add-float/2addr v4, v12

    .line 147
    iget v12, v11, Leid;->b:F

    .line 148
    .line 149
    iget v11, v11, Leid;->d:F

    .line 150
    .line 151
    mul-float/2addr v9, v11

    .line 152
    add-float/2addr v9, v12

    .line 153
    mul-float/2addr v10, v13

    .line 154
    mul-float/2addr v8, v11

    .line 155
    move/from16 v20, v10

    .line 156
    .line 157
    move v10, v8

    .line 158
    move v8, v9

    .line 159
    move/from16 v9, v20

    .line 160
    .line 161
    :goto_8
    cmpl-float v11, v9, v7

    .line 162
    .line 163
    if-eqz v11, :cond_1b

    .line 164
    .line 165
    cmpl-float v11, v10, v7

    .line 166
    .line 167
    if-eqz v11, :cond_1b

    .line 168
    .line 169
    iget-object v11, v3, Leiy;->v:Leib;

    .line 170
    .line 171
    if-nez v11, :cond_b

    .line 172
    .line 173
    sget-object v11, Leib;->b:Leib;

    .line 174
    .line 175
    :cond_b
    invoke-direct {v0}, Lekp;->M()V

    .line 176
    .line 177
    .line 178
    iget-object v12, v0, Lekp;->a:Landroid/graphics/Canvas;

    .line 179
    .line 180
    invoke-virtual {v12, v2}, Landroid/graphics/Canvas;->clipPath(Landroid/graphics/Path;)Z

    .line 181
    .line 182
    .line 183
    new-instance v2, Lekl;

    .line 184
    .line 185
    invoke-direct {v2, v0}, Lekl;-><init>(Lekp;)V

    .line 186
    .line 187
    .line 188
    invoke-static {}, Leje;->a()Leje;

    .line 189
    .line 190
    .line 191
    move-result-object v13

    .line 192
    invoke-virtual {v0, v2, v13}, Lekp;->g(Lekl;Leje;)V

    .line 193
    .line 194
    .line 195
    iget-object v13, v2, Lekl;->a:Leje;

    .line 196
    .line 197
    sget-object v14, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 198
    .line 199
    iput-object v14, v13, Leje;->o:Ljava/lang/Boolean;

    .line 200
    .line 201
    invoke-direct {v0, v3, v2}, Lekp;->X(Lejn;Lekl;)V

    .line 202
    .line 203
    .line 204
    iput-object v2, v0, Lekp;->f:Lekl;

    .line 205
    .line 206
    iget-object v2, v1, Lejk;->n:Leid;

    .line 207
    .line 208
    iget-object v13, v3, Leiy;->c:Landroid/graphics/Matrix;

    .line 209
    .line 210
    if-eqz v13, :cond_11

    .line 211
    .line 212
    invoke-virtual {v12, v13}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 213
    .line 214
    .line 215
    new-instance v13, Landroid/graphics/Matrix;

    .line 216
    .line 217
    invoke-direct {v13}, Landroid/graphics/Matrix;-><init>()V

    .line 218
    .line 219
    .line 220
    iget-object v14, v3, Leiy;->c:Landroid/graphics/Matrix;

    .line 221
    .line 222
    invoke-virtual {v14, v13}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 223
    .line 224
    .line 225
    move-result v14

    .line 226
    if-eqz v14, :cond_11

    .line 227
    .line 228
    iget-object v2, v1, Lejk;->n:Leid;

    .line 229
    .line 230
    iget v14, v2, Leid;->a:F

    .line 231
    .line 232
    iget v15, v2, Leid;->b:F

    .line 233
    .line 234
    invoke-virtual {v2}, Leid;->a()F

    .line 235
    .line 236
    .line 237
    move-result v2

    .line 238
    const/16 v16, 0x0

    .line 239
    .line 240
    const/16 v5, 0x8

    .line 241
    .line 242
    new-array v5, v5, [F

    .line 243
    .line 244
    const/16 v17, 0x2

    .line 245
    .line 246
    aput v2, v5, v17

    .line 247
    .line 248
    iget-object v2, v1, Lejk;->n:Leid;

    .line 249
    .line 250
    const/16 v18, 0x1

    .line 251
    .line 252
    iget v6, v2, Leid;->b:F

    .line 253
    .line 254
    invoke-virtual {v2}, Leid;->a()F

    .line 255
    .line 256
    .line 257
    move-result v2

    .line 258
    const/16 v19, 0x4

    .line 259
    .line 260
    aput v2, v5, v19

    .line 261
    .line 262
    iget-object v2, v1, Lejk;->n:Leid;

    .line 263
    .line 264
    invoke-virtual {v2}, Leid;->b()F

    .line 265
    .line 266
    .line 267
    move-result v2

    .line 268
    const/16 v19, 0x5

    .line 269
    .line 270
    aput v2, v5, v19

    .line 271
    .line 272
    iget-object v2, v1, Lejk;->n:Leid;

    .line 273
    .line 274
    iget v7, v2, Leid;->a:F

    .line 275
    .line 276
    invoke-virtual {v2}, Leid;->b()F

    .line 277
    .line 278
    .line 279
    move-result v2

    .line 280
    aput v14, v5, v16

    .line 281
    .line 282
    aput v15, v5, v18

    .line 283
    .line 284
    const/4 v14, 0x3

    .line 285
    aput v6, v5, v14

    .line 286
    .line 287
    const/4 v6, 0x6

    .line 288
    aput v7, v5, v6

    .line 289
    .line 290
    const/4 v7, 0x7

    .line 291
    aput v2, v5, v7

    .line 292
    .line 293
    invoke-virtual {v13, v5}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 294
    .line 295
    .line 296
    new-instance v2, Landroid/graphics/RectF;

    .line 297
    .line 298
    aget v7, v5, v16

    .line 299
    .line 300
    aget v13, v5, v18

    .line 301
    .line 302
    invoke-direct {v2, v7, v13, v7, v13}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 303
    .line 304
    .line 305
    move/from16 v7, v17

    .line 306
    .line 307
    :goto_9
    if-gt v7, v6, :cond_10

    .line 308
    .line 309
    aget v13, v5, v7

    .line 310
    .line 311
    iget v14, v2, Landroid/graphics/RectF;->left:F

    .line 312
    .line 313
    cmpg-float v13, v13, v14

    .line 314
    .line 315
    if-gez v13, :cond_c

    .line 316
    .line 317
    aget v13, v5, v7

    .line 318
    .line 319
    iput v13, v2, Landroid/graphics/RectF;->left:F

    .line 320
    .line 321
    :cond_c
    aget v13, v5, v7

    .line 322
    .line 323
    iget v14, v2, Landroid/graphics/RectF;->right:F

    .line 324
    .line 325
    cmpl-float v13, v13, v14

    .line 326
    .line 327
    if-lez v13, :cond_d

    .line 328
    .line 329
    aget v13, v5, v7

    .line 330
    .line 331
    iput v13, v2, Landroid/graphics/RectF;->right:F

    .line 332
    .line 333
    :cond_d
    add-int/lit8 v13, v7, 0x1

    .line 334
    .line 335
    aget v14, v5, v13

    .line 336
    .line 337
    iget v15, v2, Landroid/graphics/RectF;->top:F

    .line 338
    .line 339
    cmpg-float v14, v14, v15

    .line 340
    .line 341
    if-gez v14, :cond_e

    .line 342
    .line 343
    aget v14, v5, v13

    .line 344
    .line 345
    iput v14, v2, Landroid/graphics/RectF;->top:F

    .line 346
    .line 347
    :cond_e
    aget v14, v5, v13

    .line 348
    .line 349
    iget v15, v2, Landroid/graphics/RectF;->bottom:F

    .line 350
    .line 351
    cmpl-float v14, v14, v15

    .line 352
    .line 353
    if-lez v14, :cond_f

    .line 354
    .line 355
    aget v13, v5, v13

    .line 356
    .line 357
    iput v13, v2, Landroid/graphics/RectF;->bottom:F

    .line 358
    .line 359
    :cond_f
    add-int/lit8 v7, v7, 0x2

    .line 360
    .line 361
    goto :goto_9

    .line 362
    :cond_10
    new-instance v5, Leid;

    .line 363
    .line 364
    iget v6, v2, Landroid/graphics/RectF;->left:F

    .line 365
    .line 366
    iget v7, v2, Landroid/graphics/RectF;->top:F

    .line 367
    .line 368
    iget v13, v2, Landroid/graphics/RectF;->right:F

    .line 369
    .line 370
    iget v14, v2, Landroid/graphics/RectF;->left:F

    .line 371
    .line 372
    sub-float/2addr v13, v14

    .line 373
    iget v14, v2, Landroid/graphics/RectF;->bottom:F

    .line 374
    .line 375
    iget v2, v2, Landroid/graphics/RectF;->top:F

    .line 376
    .line 377
    sub-float/2addr v14, v2

    .line 378
    invoke-direct {v5, v6, v7, v13, v14}, Leid;-><init>(FFFF)V

    .line 379
    .line 380
    .line 381
    move-object v2, v5

    .line 382
    goto :goto_a

    .line 383
    :cond_11
    const/16 v16, 0x0

    .line 384
    .line 385
    const/16 v18, 0x1

    .line 386
    .line 387
    :goto_a
    iget v5, v2, Leid;->a:F

    .line 388
    .line 389
    sub-float/2addr v5, v4

    .line 390
    div-float/2addr v5, v9

    .line 391
    float-to-double v5, v5

    .line 392
    invoke-static {v5, v6}, Ljava/lang/Math;->floor(D)D

    .line 393
    .line 394
    .line 395
    move-result-wide v5

    .line 396
    double-to-float v5, v5

    .line 397
    mul-float/2addr v5, v9

    .line 398
    add-float/2addr v4, v5

    .line 399
    iget v5, v2, Leid;->b:F

    .line 400
    .line 401
    sub-float/2addr v5, v8

    .line 402
    div-float/2addr v5, v10

    .line 403
    float-to-double v5, v5

    .line 404
    invoke-static {v5, v6}, Ljava/lang/Math;->floor(D)D

    .line 405
    .line 406
    .line 407
    move-result-wide v5

    .line 408
    double-to-float v5, v5

    .line 409
    mul-float/2addr v5, v10

    .line 410
    add-float/2addr v8, v5

    .line 411
    invoke-virtual {v2}, Leid;->a()F

    .line 412
    .line 413
    .line 414
    move-result v5

    .line 415
    invoke-virtual {v2}, Leid;->b()F

    .line 416
    .line 417
    .line 418
    move-result v2

    .line 419
    new-instance v6, Leid;

    .line 420
    .line 421
    const/4 v7, 0x0

    .line 422
    invoke-direct {v6, v7, v7, v9, v10}, Leid;-><init>(FFFF)V

    .line 423
    .line 424
    .line 425
    :goto_b
    cmpg-float v7, v8, v2

    .line 426
    .line 427
    if-gez v7, :cond_19

    .line 428
    .line 429
    move v7, v4

    .line 430
    :goto_c
    cmpg-float v13, v7, v5

    .line 431
    .line 432
    if-gez v13, :cond_18

    .line 433
    .line 434
    iput v7, v6, Leid;->a:F

    .line 435
    .line 436
    iput v8, v6, Leid;->b:F

    .line 437
    .line 438
    invoke-direct {v0}, Lekp;->M()V

    .line 439
    .line 440
    .line 441
    iget-object v13, v0, Lekp;->f:Lekl;

    .line 442
    .line 443
    iget-object v13, v13, Lekl;->a:Leje;

    .line 444
    .line 445
    iget-object v13, v13, Leje;->o:Ljava/lang/Boolean;

    .line 446
    .line 447
    invoke-virtual {v13}, Ljava/lang/Boolean;->booleanValue()Z

    .line 448
    .line 449
    .line 450
    move-result v13

    .line 451
    if-nez v13, :cond_12

    .line 452
    .line 453
    iget v13, v6, Leid;->a:F

    .line 454
    .line 455
    iget v14, v6, Leid;->b:F

    .line 456
    .line 457
    iget v15, v6, Leid;->c:F

    .line 458
    .line 459
    move/from16 p2, v2

    .line 460
    .line 461
    iget v2, v6, Leid;->d:F

    .line 462
    .line 463
    invoke-direct {v0, v13, v14, v15, v2}, Lekp;->K(FFFF)V

    .line 464
    .line 465
    .line 466
    goto :goto_d

    .line 467
    :cond_12
    move/from16 p2, v2

    .line 468
    .line 469
    :goto_d
    iget-object v2, v3, Leiy;->w:Leid;

    .line 470
    .line 471
    if-eqz v2, :cond_13

    .line 472
    .line 473
    invoke-static {v6, v2, v11}, Lekp;->U(Leid;Leid;Leib;)Landroid/graphics/Matrix;

    .line 474
    .line 475
    .line 476
    move-result-object v2

    .line 477
    invoke-virtual {v12, v2}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 478
    .line 479
    .line 480
    goto :goto_f

    .line 481
    :cond_13
    iget-object v2, v3, Leiy;->b:Ljava/lang/Boolean;

    .line 482
    .line 483
    if-eqz v2, :cond_14

    .line 484
    .line 485
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 486
    .line 487
    .line 488
    move-result v2

    .line 489
    if-nez v2, :cond_14

    .line 490
    .line 491
    move/from16 v2, v16

    .line 492
    .line 493
    goto :goto_e

    .line 494
    :cond_14
    move/from16 v2, v18

    .line 495
    .line 496
    :goto_e
    invoke-virtual {v12, v7, v8}, Landroid/graphics/Canvas;->translate(FF)V

    .line 497
    .line 498
    .line 499
    if-nez v2, :cond_15

    .line 500
    .line 501
    iget-object v2, v1, Lejk;->n:Leid;

    .line 502
    .line 503
    iget v13, v2, Leid;->c:F

    .line 504
    .line 505
    iget v2, v2, Leid;->d:F

    .line 506
    .line 507
    invoke-virtual {v12, v13, v2}, Landroid/graphics/Canvas;->scale(FF)V

    .line 508
    .line 509
    .line 510
    :cond_15
    :goto_f
    invoke-direct {v0}, Lekp;->R()Z

    .line 511
    .line 512
    .line 513
    move-result v2

    .line 514
    iget-object v13, v3, Leiy;->i:Ljava/util/List;

    .line 515
    .line 516
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 517
    .line 518
    .line 519
    move-result-object v13

    .line 520
    :goto_10
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 521
    .line 522
    .line 523
    move-result v14

    .line 524
    if-eqz v14, :cond_16

    .line 525
    .line 526
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 527
    .line 528
    .line 529
    move-result-object v14

    .line 530
    check-cast v14, Lejn;

    .line 531
    .line 532
    invoke-direct {v0, v14}, Lekp;->F(Lejn;)V

    .line 533
    .line 534
    .line 535
    goto :goto_10

    .line 536
    :cond_16
    if-eqz v2, :cond_17

    .line 537
    .line 538
    invoke-direct {v0}, Lekp;->Z()V

    .line 539
    .line 540
    .line 541
    :cond_17
    invoke-direct {v0}, Lekp;->L()V

    .line 542
    .line 543
    .line 544
    add-float/2addr v7, v9

    .line 545
    move/from16 v2, p2

    .line 546
    .line 547
    goto :goto_c

    .line 548
    :cond_18
    add-float/2addr v8, v10

    .line 549
    goto :goto_b

    .line 550
    :cond_19
    invoke-direct {v0}, Lekp;->L()V

    .line 551
    .line 552
    .line 553
    goto :goto_11

    .line 554
    :cond_1a
    iget-object v1, v0, Lekp;->a:Landroid/graphics/Canvas;

    .line 555
    .line 556
    iget-object v0, v0, Lekp;->f:Lekl;

    .line 557
    .line 558
    iget-object v0, v0, Lekl;->d:Landroid/graphics/Paint;

    .line 559
    .line 560
    invoke-virtual {v1, v2, v0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 561
    .line 562
    .line 563
    :cond_1b
    :goto_11
    return-void
.end method

.method private final x(Landroid/graphics/Path;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object v1, v0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget v1, v1, Leje;->K:I

    .line 6
    .line 7
    iget-object v2, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-ne v1, v3, :cond_1

    .line 11
    .line 12
    invoke-virtual {v2}, Landroid/graphics/Canvas;->getMatrix()Landroid/graphics/Matrix;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    new-instance v1, Landroid/graphics/Path;

    .line 17
    .line 18
    invoke-direct {v1}, Landroid/graphics/Path;-><init>()V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1, v0, v1}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;Landroid/graphics/Path;)V

    .line 22
    .line 23
    .line 24
    new-instance p1, Landroid/graphics/Matrix;

    .line 25
    .line 26
    invoke-direct {p1}, Landroid/graphics/Matrix;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v2, p1}, Landroid/graphics/Canvas;->setMatrix(Landroid/graphics/Matrix;)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Lekp;->f:Lekl;

    .line 33
    .line 34
    iget-object p1, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 35
    .line 36
    invoke-virtual {p1}, Landroid/graphics/Paint;->getShader()Landroid/graphics/Shader;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    new-instance v3, Landroid/graphics/Matrix;

    .line 41
    .line 42
    invoke-direct {v3}, Landroid/graphics/Matrix;-><init>()V

    .line 43
    .line 44
    .line 45
    if-eqz p1, :cond_0

    .line 46
    .line 47
    invoke-virtual {p1, v3}, Landroid/graphics/Shader;->getLocalMatrix(Landroid/graphics/Matrix;)Z

    .line 48
    .line 49
    .line 50
    new-instance v4, Landroid/graphics/Matrix;

    .line 51
    .line 52
    invoke-direct {v4, v3}, Landroid/graphics/Matrix;-><init>(Landroid/graphics/Matrix;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v4, v0}, Landroid/graphics/Matrix;->postConcat(Landroid/graphics/Matrix;)Z

    .line 56
    .line 57
    .line 58
    invoke-virtual {p1, v4}, Landroid/graphics/Shader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 59
    .line 60
    .line 61
    :cond_0
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 62
    .line 63
    iget-object p0, p0, Lekl;->e:Landroid/graphics/Paint;

    .line 64
    .line 65
    invoke-virtual {v2, v1, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v2, v0}, Landroid/graphics/Canvas;->setMatrix(Landroid/graphics/Matrix;)V

    .line 69
    .line 70
    .line 71
    if-eqz p1, :cond_2

    .line 72
    .line 73
    invoke-virtual {p1, v3}, Landroid/graphics/Shader;->setLocalMatrix(Landroid/graphics/Matrix;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    iget-object p0, v0, Lekl;->e:Landroid/graphics/Paint;

    .line 78
    .line 79
    invoke-virtual {v2, p1, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 80
    .line 81
    .line 82
    :cond_2
    :goto_0
    return-void
.end method

.method private final y(Lejy;Lekn;)V
    .locals 10

    .line 1
    invoke-direct {p0}, Lekp;->Q()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_13

    .line 6
    .line 7
    iget-object p1, p1, Lejy;->i:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    const/4 v0, 0x1

    .line 14
    move v1, v0

    .line 15
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_13

    .line 20
    .line 21
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Lejn;

    .line 26
    .line 27
    instance-of v3, v2, Lekb;

    .line 28
    .line 29
    const/4 v4, 0x0

    .line 30
    if-eqz v3, :cond_0

    .line 31
    .line 32
    check-cast v2, Lekb;

    .line 33
    .line 34
    iget-object v2, v2, Lekb;->a:Ljava/lang/String;

    .line 35
    .line 36
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    xor-int/2addr v3, v0

    .line 41
    invoke-direct {p0, v2, v1, v3}, Lekp;->q(Ljava/lang/String;ZZ)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-virtual {p2, v1}, Lekn;->a(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    goto/16 :goto_7

    .line 49
    .line 50
    :cond_0
    move-object v1, v2

    .line 51
    check-cast v1, Lejy;

    .line 52
    .line 53
    invoke-virtual {p2, v1}, Lekn;->b(Lejy;)Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-eqz v1, :cond_12

    .line 58
    .line 59
    instance-of v1, v2, Lejz;

    .line 60
    .line 61
    const/4 v3, 0x0

    .line 62
    if-eqz v1, :cond_7

    .line 63
    .line 64
    invoke-direct {p0}, Lekp;->M()V

    .line 65
    .line 66
    .line 67
    check-cast v2, Lejz;

    .line 68
    .line 69
    iget-object v1, p0, Lekp;->f:Lekl;

    .line 70
    .line 71
    invoke-direct {p0, v1, v2}, Lekp;->O(Lekl;Lejl;)V

    .line 72
    .line 73
    .line 74
    invoke-direct {p0}, Lekp;->Q()Z

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    if-eqz v1, :cond_6

    .line 79
    .line 80
    invoke-virtual {p0}, Lekp;->i()Z

    .line 81
    .line 82
    .line 83
    move-result v1

    .line 84
    if-eqz v1, :cond_6

    .line 85
    .line 86
    iget-object v1, v2, Lejz;->t:Leke;

    .line 87
    .line 88
    iget-object v5, v2, Lejz;->a:Ljava/lang/String;

    .line 89
    .line 90
    invoke-virtual {v1, v5}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    if-nez v1, :cond_1

    .line 95
    .line 96
    iget-object v1, v2, Lejz;->a:Ljava/lang/String;

    .line 97
    .line 98
    new-array v2, v0, [Ljava/lang/Object;

    .line 99
    .line 100
    aput-object v1, v2, v4

    .line 101
    .line 102
    const-string v1, "TextPath reference \'%s\' not found"

    .line 103
    .line 104
    invoke-static {v1, v2}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_1
    check-cast v1, Leiv;

    .line 109
    .line 110
    new-instance v5, Lekh;

    .line 111
    .line 112
    iget-object v6, v1, Leiv;->a:Leiw;

    .line 113
    .line 114
    invoke-direct {v5, p0, v6}, Lekh;-><init>(Lekp;Leiw;)V

    .line 115
    .line 116
    .line 117
    iget-object v5, v5, Lekh;->a:Landroid/graphics/Path;

    .line 118
    .line 119
    iget-object v1, v1, Leiv;->e:Landroid/graphics/Matrix;

    .line 120
    .line 121
    if-eqz v1, :cond_2

    .line 122
    .line 123
    invoke-virtual {v5, v1}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 124
    .line 125
    .line 126
    :cond_2
    new-instance v1, Landroid/graphics/PathMeasure;

    .line 127
    .line 128
    invoke-direct {v1, v5, v4}, Landroid/graphics/PathMeasure;-><init>(Landroid/graphics/Path;Z)V

    .line 129
    .line 130
    .line 131
    iget-object v6, v2, Lejz;->b:Leip;

    .line 132
    .line 133
    if-eqz v6, :cond_3

    .line 134
    .line 135
    invoke-virtual {v1}, Landroid/graphics/PathMeasure;->getLength()F

    .line 136
    .line 137
    .line 138
    move-result v1

    .line 139
    invoke-virtual {v6, p0, v1}, Leip;->b(Lekp;F)F

    .line 140
    .line 141
    .line 142
    move-result v3

    .line 143
    :cond_3
    invoke-direct {p0}, Lekp;->S()I

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    if-eq v1, v0, :cond_5

    .line 148
    .line 149
    invoke-direct {p0, v2}, Lekp;->j(Lejy;)F

    .line 150
    .line 151
    .line 152
    move-result v6

    .line 153
    const/4 v7, 0x2

    .line 154
    if-ne v1, v7, :cond_4

    .line 155
    .line 156
    const/high16 v1, 0x40000000    # 2.0f

    .line 157
    .line 158
    div-float/2addr v6, v1

    .line 159
    :cond_4
    sub-float/2addr v3, v6

    .line 160
    :cond_5
    iget-object v1, v2, Lejz;->c:Lejw;

    .line 161
    .line 162
    invoke-direct {p0, v1}, Lekp;->u(Lejk;)V

    .line 163
    .line 164
    .line 165
    invoke-direct {p0}, Lekp;->R()Z

    .line 166
    .line 167
    .line 168
    move-result v1

    .line 169
    new-instance v6, Leki;

    .line 170
    .line 171
    invoke-direct {v6, p0, v5, v3}, Leki;-><init>(Lekp;Landroid/graphics/Path;F)V

    .line 172
    .line 173
    .line 174
    invoke-direct {p0, v2, v6}, Lekp;->y(Lejy;Lekn;)V

    .line 175
    .line 176
    .line 177
    if-eqz v1, :cond_6

    .line 178
    .line 179
    invoke-direct {p0}, Lekp;->Z()V

    .line 180
    .line 181
    .line 182
    :cond_6
    :goto_1
    invoke-direct {p0}, Lekp;->L()V

    .line 183
    .line 184
    .line 185
    goto/16 :goto_7

    .line 186
    .line 187
    :cond_7
    instance-of v1, v2, Lejv;

    .line 188
    .line 189
    if-eqz v1, :cond_f

    .line 190
    .line 191
    invoke-direct {p0}, Lekp;->M()V

    .line 192
    .line 193
    .line 194
    check-cast v2, Lejv;

    .line 195
    .line 196
    iget-object v1, p0, Lekp;->f:Lekl;

    .line 197
    .line 198
    invoke-direct {p0, v1, v2}, Lekp;->O(Lekl;Lejl;)V

    .line 199
    .line 200
    .line 201
    invoke-direct {p0}, Lekp;->Q()Z

    .line 202
    .line 203
    .line 204
    move-result v1

    .line 205
    if-eqz v1, :cond_e

    .line 206
    .line 207
    instance-of v1, p2, Lekj;

    .line 208
    .line 209
    if-eqz v1, :cond_c

    .line 210
    .line 211
    iget-object v5, v2, Lejv;->b:Ljava/util/List;

    .line 212
    .line 213
    if-eqz v5, :cond_8

    .line 214
    .line 215
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 216
    .line 217
    .line 218
    move-result v5

    .line 219
    if-eqz v5, :cond_8

    .line 220
    .line 221
    iget-object v5, v2, Lejv;->b:Ljava/util/List;

    .line 222
    .line 223
    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v5

    .line 227
    check-cast v5, Leip;

    .line 228
    .line 229
    invoke-virtual {v5, p0}, Leip;->c(Lekp;)F

    .line 230
    .line 231
    .line 232
    move-result v5

    .line 233
    goto :goto_2

    .line 234
    :cond_8
    move-object v5, p2

    .line 235
    check-cast v5, Lekj;

    .line 236
    .line 237
    iget v5, v5, Lekj;->b:F

    .line 238
    .line 239
    :goto_2
    iget-object v6, v2, Lejv;->c:Ljava/util/List;

    .line 240
    .line 241
    if-eqz v6, :cond_9

    .line 242
    .line 243
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 244
    .line 245
    .line 246
    move-result v6

    .line 247
    if-eqz v6, :cond_9

    .line 248
    .line 249
    iget-object v6, v2, Lejv;->c:Ljava/util/List;

    .line 250
    .line 251
    invoke-interface {v6, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object v6

    .line 255
    check-cast v6, Leip;

    .line 256
    .line 257
    invoke-virtual {v6, p0}, Leip;->d(Lekp;)F

    .line 258
    .line 259
    .line 260
    move-result v6

    .line 261
    goto :goto_3

    .line 262
    :cond_9
    move-object v6, p2

    .line 263
    check-cast v6, Lekj;

    .line 264
    .line 265
    iget v6, v6, Lekj;->c:F

    .line 266
    .line 267
    :goto_3
    iget-object v7, v2, Lejv;->d:Ljava/util/List;

    .line 268
    .line 269
    if-eqz v7, :cond_a

    .line 270
    .line 271
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 272
    .line 273
    .line 274
    move-result v7

    .line 275
    if-eqz v7, :cond_a

    .line 276
    .line 277
    iget-object v7, v2, Lejv;->d:Ljava/util/List;

    .line 278
    .line 279
    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v7

    .line 283
    check-cast v7, Leip;

    .line 284
    .line 285
    invoke-virtual {v7, p0}, Leip;->c(Lekp;)F

    .line 286
    .line 287
    .line 288
    move-result v7

    .line 289
    goto :goto_4

    .line 290
    :cond_a
    move v7, v3

    .line 291
    :goto_4
    iget-object v8, v2, Lejv;->e:Ljava/util/List;

    .line 292
    .line 293
    if-eqz v8, :cond_b

    .line 294
    .line 295
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 296
    .line 297
    .line 298
    move-result v8

    .line 299
    if-eqz v8, :cond_b

    .line 300
    .line 301
    iget-object v3, v2, Lejv;->e:Ljava/util/List;

    .line 302
    .line 303
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object v3

    .line 307
    check-cast v3, Leip;

    .line 308
    .line 309
    invoke-virtual {v3, p0}, Leip;->d(Lekp;)F

    .line 310
    .line 311
    .line 312
    move-result v3

    .line 313
    :cond_b
    move v9, v5

    .line 314
    move v5, v3

    .line 315
    move v3, v9

    .line 316
    goto :goto_5

    .line 317
    :cond_c
    move v5, v3

    .line 318
    move v6, v5

    .line 319
    move v7, v6

    .line 320
    :goto_5
    iget-object v8, v2, Lejv;->a:Lejw;

    .line 321
    .line 322
    invoke-direct {p0, v8}, Lekp;->u(Lejk;)V

    .line 323
    .line 324
    .line 325
    if-eqz v1, :cond_d

    .line 326
    .line 327
    move-object v1, p2

    .line 328
    check-cast v1, Lekj;

    .line 329
    .line 330
    add-float/2addr v3, v7

    .line 331
    iput v3, v1, Lekj;->b:F

    .line 332
    .line 333
    add-float/2addr v6, v5

    .line 334
    iput v6, v1, Lekj;->c:F

    .line 335
    .line 336
    :cond_d
    invoke-direct {p0}, Lekp;->R()Z

    .line 337
    .line 338
    .line 339
    move-result v1

    .line 340
    invoke-direct {p0, v2, p2}, Lekp;->y(Lejy;Lekn;)V

    .line 341
    .line 342
    .line 343
    if-eqz v1, :cond_e

    .line 344
    .line 345
    invoke-direct {p0}, Lekp;->Z()V

    .line 346
    .line 347
    .line 348
    :cond_e
    invoke-direct {p0}, Lekp;->L()V

    .line 349
    .line 350
    .line 351
    goto :goto_7

    .line 352
    :cond_f
    instance-of v1, v2, Leju;

    .line 353
    .line 354
    if-eqz v1, :cond_12

    .line 355
    .line 356
    invoke-direct {p0}, Lekp;->M()V

    .line 357
    .line 358
    .line 359
    move-object v1, v2

    .line 360
    check-cast v1, Leju;

    .line 361
    .line 362
    iget-object v3, p0, Lekp;->f:Lekl;

    .line 363
    .line 364
    invoke-direct {p0, v3, v1}, Lekp;->O(Lekl;Lejl;)V

    .line 365
    .line 366
    .line 367
    invoke-direct {p0}, Lekp;->Q()Z

    .line 368
    .line 369
    .line 370
    move-result v3

    .line 371
    if-eqz v3, :cond_11

    .line 372
    .line 373
    iget-object v3, v1, Leju;->b:Lejw;

    .line 374
    .line 375
    invoke-direct {p0, v3}, Lekp;->u(Lejk;)V

    .line 376
    .line 377
    .line 378
    iget-object v2, v2, Lejn;->t:Leke;

    .line 379
    .line 380
    iget-object v3, v1, Leju;->a:Ljava/lang/String;

    .line 381
    .line 382
    invoke-virtual {v2, v3}, Leke;->d(Ljava/lang/String;)Lejn;

    .line 383
    .line 384
    .line 385
    move-result-object v2

    .line 386
    if-eqz v2, :cond_10

    .line 387
    .line 388
    instance-of v3, v2, Lejy;

    .line 389
    .line 390
    if-eqz v3, :cond_10

    .line 391
    .line 392
    new-instance v1, Ljava/lang/StringBuilder;

    .line 393
    .line 394
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 395
    .line 396
    .line 397
    check-cast v2, Lejy;

    .line 398
    .line 399
    invoke-direct {p0, v2, v1}, Lekp;->z(Lejy;Ljava/lang/StringBuilder;)V

    .line 400
    .line 401
    .line 402
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->length()I

    .line 403
    .line 404
    .line 405
    move-result v2

    .line 406
    if-lez v2, :cond_11

    .line 407
    .line 408
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 409
    .line 410
    .line 411
    move-result-object v1

    .line 412
    invoke-virtual {p2, v1}, Lekn;->a(Ljava/lang/String;)V

    .line 413
    .line 414
    .line 415
    goto :goto_6

    .line 416
    :cond_10
    iget-object v1, v1, Leju;->a:Ljava/lang/String;

    .line 417
    .line 418
    new-array v2, v0, [Ljava/lang/Object;

    .line 419
    .line 420
    aput-object v1, v2, v4

    .line 421
    .line 422
    const-string v1, "Tref reference \'%s\' not found"

    .line 423
    .line 424
    invoke-static {v1, v2}, Lekp;->e(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 425
    .line 426
    .line 427
    :cond_11
    :goto_6
    invoke-direct {p0}, Lekp;->L()V

    .line 428
    .line 429
    .line 430
    :cond_12
    :goto_7
    move v1, v4

    .line 431
    goto/16 :goto_0

    .line 432
    .line 433
    :cond_13
    return-void
.end method

.method private final z(Lejy;Ljava/lang/StringBuilder;)V
    .locals 5

    .line 1
    iget-object p1, p1, Lejy;->i:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v0, 0x1

    .line 8
    move v1, v0

    .line 9
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-eqz v2, :cond_2

    .line 14
    .line 15
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    check-cast v2, Lejn;

    .line 20
    .line 21
    instance-of v3, v2, Lejy;

    .line 22
    .line 23
    const/4 v4, 0x0

    .line 24
    if-eqz v3, :cond_0

    .line 25
    .line 26
    check-cast v2, Lejy;

    .line 27
    .line 28
    invoke-direct {p0, v2, p2}, Lekp;->z(Lejy;Ljava/lang/StringBuilder;)V

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    instance-of v3, v2, Lekb;

    .line 33
    .line 34
    if-eqz v3, :cond_1

    .line 35
    .line 36
    check-cast v2, Lekb;

    .line 37
    .line 38
    iget-object v2, v2, Lekb;->a:Ljava/lang/String;

    .line 39
    .line 40
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    xor-int/2addr v3, v0

    .line 45
    invoke-direct {p0, v2, v1, v3}, Lekp;->q(Ljava/lang/String;ZZ)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-virtual {p2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    :cond_1
    :goto_1
    move v1, v4

    .line 53
    goto :goto_0

    .line 54
    :cond_2
    return-void
.end method


# virtual methods
.method protected final a()F
    .locals 0

    .line 1
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object p0, p0, Lekl;->d:Landroid/graphics/Paint;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/graphics/Paint;->getTextSize()F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method protected final b()Leid;
    .locals 1

    .line 1
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object v0, p0, Lekl;->g:Leid;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lekl;->f:Leid;

    .line 8
    .line 9
    :cond_0
    return-object v0
.end method

.method public final d(Lejn;)V
    .locals 1

    .line 1
    instance-of v0, p1, Lejl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lejl;

    .line 6
    .line 7
    iget-object p1, p1, Lejl;->p:Ljava/lang/Boolean;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    iput-boolean p1, p0, Lekl;->h:Z

    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final f(Lejf;Leip;Leip;Leid;Leib;)V
    .locals 5

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p2}, Leip;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_b

    .line 8
    .line 9
    :cond_0
    if-eqz p3, :cond_1

    .line 10
    .line 11
    invoke-virtual {p3}, Leip;->f()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_b

    .line 16
    .line 17
    :cond_1
    if-nez p5, :cond_2

    .line 18
    .line 19
    iget-object p5, p1, Lejf;->v:Leib;

    .line 20
    .line 21
    if-nez p5, :cond_2

    .line 22
    .line 23
    sget-object p5, Leib;->b:Leib;

    .line 24
    .line 25
    :cond_2
    iget-object v0, p0, Lekp;->f:Lekl;

    .line 26
    .line 27
    invoke-direct {p0, v0, p1}, Lekp;->O(Lekl;Lejl;)V

    .line 28
    .line 29
    .line 30
    invoke-direct {p0}, Lekp;->Q()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_b

    .line 35
    .line 36
    iget-object v0, p1, Lejf;->u:Lejj;

    .line 37
    .line 38
    const/4 v1, 0x0

    .line 39
    if-eqz v0, :cond_5

    .line 40
    .line 41
    iget-object v0, p1, Lejf;->a:Leip;

    .line 42
    .line 43
    if-eqz v0, :cond_3

    .line 44
    .line 45
    invoke-virtual {v0, p0}, Leip;->c(Lekp;)F

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    goto :goto_0

    .line 50
    :cond_3
    move v0, v1

    .line 51
    :goto_0
    iget-object v2, p1, Lejf;->b:Leip;

    .line 52
    .line 53
    if-eqz v2, :cond_4

    .line 54
    .line 55
    invoke-virtual {v2, p0}, Leip;->d(Lekp;)F

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    :cond_4
    move v4, v1

    .line 60
    move v1, v0

    .line 61
    move v0, v4

    .line 62
    goto :goto_1

    .line 63
    :cond_5
    move v0, v1

    .line 64
    :goto_1
    invoke-virtual {p0}, Lekp;->b()Leid;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    if-eqz p2, :cond_6

    .line 69
    .line 70
    invoke-virtual {p2, p0}, Leip;->c(Lekp;)F

    .line 71
    .line 72
    .line 73
    move-result p2

    .line 74
    goto :goto_2

    .line 75
    :cond_6
    iget p2, v2, Leid;->c:F

    .line 76
    .line 77
    :goto_2
    if-eqz p3, :cond_7

    .line 78
    .line 79
    invoke-virtual {p3, p0}, Leip;->d(Lekp;)F

    .line 80
    .line 81
    .line 82
    move-result p3

    .line 83
    goto :goto_3

    .line 84
    :cond_7
    iget p3, v2, Leid;->d:F

    .line 85
    .line 86
    :goto_3
    iget-object v2, p0, Lekp;->f:Lekl;

    .line 87
    .line 88
    new-instance v3, Leid;

    .line 89
    .line 90
    invoke-direct {v3, v1, v0, p2, p3}, Leid;-><init>(FFFF)V

    .line 91
    .line 92
    .line 93
    iput-object v3, v2, Lekl;->f:Leid;

    .line 94
    .line 95
    iget-object p2, v2, Lekl;->a:Leje;

    .line 96
    .line 97
    iget-object p2, p2, Leje;->o:Ljava/lang/Boolean;

    .line 98
    .line 99
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 100
    .line 101
    .line 102
    move-result p2

    .line 103
    if-nez p2, :cond_8

    .line 104
    .line 105
    iget-object p2, p0, Lekp;->f:Lekl;

    .line 106
    .line 107
    iget-object p2, p2, Lekl;->f:Leid;

    .line 108
    .line 109
    iget p3, p2, Leid;->a:F

    .line 110
    .line 111
    iget v2, p2, Leid;->b:F

    .line 112
    .line 113
    iget v3, p2, Leid;->c:F

    .line 114
    .line 115
    iget p2, p2, Leid;->d:F

    .line 116
    .line 117
    invoke-direct {p0, p3, v2, v3, p2}, Lekp;->K(FFFF)V

    .line 118
    .line 119
    .line 120
    :cond_8
    iget-object p2, p0, Lekp;->f:Lekl;

    .line 121
    .line 122
    iget-object p2, p2, Lekl;->f:Leid;

    .line 123
    .line 124
    invoke-direct {p0, p1, p2}, Lekp;->t(Lejk;Leid;)V

    .line 125
    .line 126
    .line 127
    iget-object p2, p0, Lekp;->a:Landroid/graphics/Canvas;

    .line 128
    .line 129
    if-eqz p4, :cond_9

    .line 130
    .line 131
    iget-object p3, p0, Lekp;->f:Lekl;

    .line 132
    .line 133
    iget-object p3, p3, Lekl;->f:Leid;

    .line 134
    .line 135
    invoke-static {p3, p4, p5}, Lekp;->U(Leid;Leid;Leib;)Landroid/graphics/Matrix;

    .line 136
    .line 137
    .line 138
    move-result-object p3

    .line 139
    invoke-virtual {p2, p3}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 140
    .line 141
    .line 142
    iget-object p2, p0, Lekp;->f:Lekl;

    .line 143
    .line 144
    iget-object p3, p1, Lejf;->w:Leid;

    .line 145
    .line 146
    iput-object p3, p2, Lekl;->g:Leid;

    .line 147
    .line 148
    goto :goto_4

    .line 149
    :cond_9
    invoke-virtual {p2, v1, v0}, Landroid/graphics/Canvas;->translate(FF)V

    .line 150
    .line 151
    .line 152
    :goto_4
    invoke-direct {p0}, Lekp;->R()Z

    .line 153
    .line 154
    .line 155
    move-result p2

    .line 156
    invoke-direct {p0}, Lekp;->P()V

    .line 157
    .line 158
    .line 159
    const/4 p3, 0x1

    .line 160
    invoke-direct {p0, p1, p3}, Lekp;->H(Lejj;Z)V

    .line 161
    .line 162
    .line 163
    if-eqz p2, :cond_a

    .line 164
    .line 165
    invoke-direct {p0}, Lekp;->Z()V

    .line 166
    .line 167
    .line 168
    :cond_a
    invoke-direct {p0, p1}, Lekp;->N(Lejk;)V

    .line 169
    .line 170
    .line 171
    :cond_b
    return-void
.end method

.method public final g(Lekl;Leje;)V
    .locals 12

    .line 1
    const-wide/16 v0, 0x1000

    .line 2
    .line 3
    invoke-static {p2, v0, v1}, Lekp;->Y(Leje;J)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p1, Lekl;->a:Leje;

    .line 10
    .line 11
    iget-object v1, p2, Leje;->k:Leig;

    .line 12
    .line 13
    iput-object v1, v0, Leje;->k:Leig;

    .line 14
    .line 15
    :cond_0
    const-wide/16 v0, 0x800

    .line 16
    .line 17
    invoke-static {p2, v0, v1}, Lekp;->Y(Leje;J)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    iget-object v0, p1, Lekl;->a:Leje;

    .line 24
    .line 25
    iget-object v1, p2, Leje;->j:Ljava/lang/Float;

    .line 26
    .line 27
    iput-object v1, v0, Leje;->j:Ljava/lang/Float;

    .line 28
    .line 29
    :cond_1
    const-wide/16 v0, 0x1

    .line 30
    .line 31
    invoke-static {p2, v0, v1}, Lekp;->Y(Leje;J)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    const/4 v1, 0x0

    .line 36
    const/4 v2, 0x1

    .line 37
    if-eqz v0, :cond_3

    .line 38
    .line 39
    iget-object v0, p1, Lekl;->a:Leje;

    .line 40
    .line 41
    iget-object v3, p2, Leje;->b:Lejo;

    .line 42
    .line 43
    iput-object v3, v0, Leje;->b:Lejo;

    .line 44
    .line 45
    iget-object v0, p2, Leje;->b:Lejo;

    .line 46
    .line 47
    if-eqz v0, :cond_2

    .line 48
    .line 49
    move v0, v2

    .line 50
    goto :goto_0

    .line 51
    :cond_2
    move v0, v1

    .line 52
    :goto_0
    iput-boolean v0, p1, Lekl;->b:Z

    .line 53
    .line 54
    :cond_3
    const-wide/16 v3, 0x4

    .line 55
    .line 56
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_4

    .line 61
    .line 62
    iget-object v0, p1, Lekl;->a:Leje;

    .line 63
    .line 64
    iget-object v3, p2, Leje;->c:Ljava/lang/Float;

    .line 65
    .line 66
    iput-object v3, v0, Leje;->c:Ljava/lang/Float;

    .line 67
    .line 68
    :cond_4
    const-wide/16 v3, 0x1805

    .line 69
    .line 70
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-eqz v0, :cond_5

    .line 75
    .line 76
    iget-object v0, p1, Lekl;->a:Leje;

    .line 77
    .line 78
    iget-object v0, v0, Leje;->b:Lejo;

    .line 79
    .line 80
    invoke-static {p1, v2, v0}, Lekp;->aa(Lekl;ZLejo;)V

    .line 81
    .line 82
    .line 83
    :cond_5
    const-wide/16 v3, 0x2

    .line 84
    .line 85
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-eqz v0, :cond_6

    .line 90
    .line 91
    iget-object v0, p1, Lekl;->a:Leje;

    .line 92
    .line 93
    iget v3, p2, Leje;->C:I

    .line 94
    .line 95
    iput v3, v0, Leje;->C:I

    .line 96
    .line 97
    :cond_6
    const-wide/16 v3, 0x8

    .line 98
    .line 99
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-eqz v0, :cond_8

    .line 104
    .line 105
    iget-object v0, p1, Lekl;->a:Leje;

    .line 106
    .line 107
    iget-object v3, p2, Leje;->d:Lejo;

    .line 108
    .line 109
    iput-object v3, v0, Leje;->d:Lejo;

    .line 110
    .line 111
    iget-object v0, p2, Leje;->d:Lejo;

    .line 112
    .line 113
    if-eqz v0, :cond_7

    .line 114
    .line 115
    move v0, v2

    .line 116
    goto :goto_1

    .line 117
    :cond_7
    move v0, v1

    .line 118
    :goto_1
    iput-boolean v0, p1, Lekl;->c:Z

    .line 119
    .line 120
    :cond_8
    const-wide/16 v3, 0x10

    .line 121
    .line 122
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 123
    .line 124
    .line 125
    move-result v0

    .line 126
    if-eqz v0, :cond_9

    .line 127
    .line 128
    iget-object v0, p1, Lekl;->a:Leje;

    .line 129
    .line 130
    iget-object v3, p2, Leje;->e:Ljava/lang/Float;

    .line 131
    .line 132
    iput-object v3, v0, Leje;->e:Ljava/lang/Float;

    .line 133
    .line 134
    :cond_9
    const-wide/16 v3, 0x1818

    .line 135
    .line 136
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    if-eqz v0, :cond_a

    .line 141
    .line 142
    iget-object v0, p1, Lekl;->a:Leje;

    .line 143
    .line 144
    iget-object v0, v0, Leje;->d:Lejo;

    .line 145
    .line 146
    invoke-static {p1, v1, v0}, Lekp;->aa(Lekl;ZLejo;)V

    .line 147
    .line 148
    .line 149
    :cond_a
    const-wide v3, 0x800000000L

    .line 150
    .line 151
    .line 152
    .line 153
    .line 154
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 155
    .line 156
    .line 157
    move-result v0

    .line 158
    if-eqz v0, :cond_b

    .line 159
    .line 160
    iget-object v0, p1, Lekl;->a:Leje;

    .line 161
    .line 162
    iget v3, p2, Leje;->K:I

    .line 163
    .line 164
    iput v3, v0, Leje;->K:I

    .line 165
    .line 166
    :cond_b
    const-wide/16 v3, 0x20

    .line 167
    .line 168
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-eqz v0, :cond_c

    .line 173
    .line 174
    iget-object v0, p1, Lekl;->a:Leje;

    .line 175
    .line 176
    iget-object v3, p2, Leje;->f:Leip;

    .line 177
    .line 178
    iput-object v3, v0, Leje;->f:Leip;

    .line 179
    .line 180
    iget-object v3, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 181
    .line 182
    iget-object v0, v0, Leje;->f:Leip;

    .line 183
    .line 184
    invoke-virtual {v0, p0}, Leip;->a(Lekp;)F

    .line 185
    .line 186
    .line 187
    move-result v0

    .line 188
    invoke-virtual {v3, v0}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 189
    .line 190
    .line 191
    :cond_c
    const-wide/16 v3, 0x40

    .line 192
    .line 193
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 194
    .line 195
    .line 196
    move-result v0

    .line 197
    const/4 v3, 0x2

    .line 198
    const/4 v4, 0x0

    .line 199
    if-eqz v0, :cond_10

    .line 200
    .line 201
    iget-object v0, p1, Lekl;->a:Leje;

    .line 202
    .line 203
    iget v5, p2, Leje;->D:I

    .line 204
    .line 205
    iput v5, v0, Leje;->D:I

    .line 206
    .line 207
    iget v0, p2, Leje;->D:I

    .line 208
    .line 209
    add-int/lit8 v5, v0, -0x1

    .line 210
    .line 211
    if-eqz v0, :cond_f

    .line 212
    .line 213
    if-eqz v5, :cond_e

    .line 214
    .line 215
    if-eq v5, v2, :cond_d

    .line 216
    .line 217
    if-ne v5, v3, :cond_10

    .line 218
    .line 219
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 220
    .line 221
    sget-object v5, Landroid/graphics/Paint$Cap;->SQUARE:Landroid/graphics/Paint$Cap;

    .line 222
    .line 223
    invoke-virtual {v0, v5}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 224
    .line 225
    .line 226
    goto :goto_2

    .line 227
    :cond_d
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 228
    .line 229
    sget-object v5, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    .line 230
    .line 231
    invoke-virtual {v0, v5}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 232
    .line 233
    .line 234
    goto :goto_2

    .line 235
    :cond_e
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 236
    .line 237
    sget-object v5, Landroid/graphics/Paint$Cap;->BUTT:Landroid/graphics/Paint$Cap;

    .line 238
    .line 239
    invoke-virtual {v0, v5}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 240
    .line 241
    .line 242
    goto :goto_2

    .line 243
    :cond_f
    throw v4

    .line 244
    :cond_10
    :goto_2
    const-wide/16 v5, 0x80

    .line 245
    .line 246
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 247
    .line 248
    .line 249
    move-result v0

    .line 250
    if-eqz v0, :cond_14

    .line 251
    .line 252
    iget-object v0, p1, Lekl;->a:Leje;

    .line 253
    .line 254
    iget v5, p2, Leje;->E:I

    .line 255
    .line 256
    iput v5, v0, Leje;->E:I

    .line 257
    .line 258
    iget v0, p2, Leje;->E:I

    .line 259
    .line 260
    add-int/lit8 v5, v0, -0x1

    .line 261
    .line 262
    if-eqz v0, :cond_13

    .line 263
    .line 264
    if-eqz v5, :cond_12

    .line 265
    .line 266
    if-eq v5, v2, :cond_11

    .line 267
    .line 268
    if-ne v5, v3, :cond_14

    .line 269
    .line 270
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 271
    .line 272
    sget-object v5, Landroid/graphics/Paint$Join;->BEVEL:Landroid/graphics/Paint$Join;

    .line 273
    .line 274
    invoke-virtual {v0, v5}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint$Join;)V

    .line 275
    .line 276
    .line 277
    goto :goto_3

    .line 278
    :cond_11
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 279
    .line 280
    sget-object v5, Landroid/graphics/Paint$Join;->ROUND:Landroid/graphics/Paint$Join;

    .line 281
    .line 282
    invoke-virtual {v0, v5}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint$Join;)V

    .line 283
    .line 284
    .line 285
    goto :goto_3

    .line 286
    :cond_12
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 287
    .line 288
    sget-object v5, Landroid/graphics/Paint$Join;->MITER:Landroid/graphics/Paint$Join;

    .line 289
    .line 290
    invoke-virtual {v0, v5}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint$Join;)V

    .line 291
    .line 292
    .line 293
    goto :goto_3

    .line 294
    :cond_13
    throw v4

    .line 295
    :cond_14
    :goto_3
    const-wide/16 v5, 0x100

    .line 296
    .line 297
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 298
    .line 299
    .line 300
    move-result v0

    .line 301
    if-eqz v0, :cond_15

    .line 302
    .line 303
    iget-object v0, p1, Lekl;->a:Leje;

    .line 304
    .line 305
    iget-object v5, p2, Leje;->g:Ljava/lang/Float;

    .line 306
    .line 307
    iput-object v5, v0, Leje;->g:Ljava/lang/Float;

    .line 308
    .line 309
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 310
    .line 311
    iget-object v5, p2, Leje;->g:Ljava/lang/Float;

    .line 312
    .line 313
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 314
    .line 315
    .line 316
    move-result v5

    .line 317
    invoke-virtual {v0, v5}, Landroid/graphics/Paint;->setStrokeMiter(F)V

    .line 318
    .line 319
    .line 320
    :cond_15
    const-wide/16 v5, 0x200

    .line 321
    .line 322
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 323
    .line 324
    .line 325
    move-result v0

    .line 326
    if-eqz v0, :cond_16

    .line 327
    .line 328
    iget-object v0, p1, Lekl;->a:Leje;

    .line 329
    .line 330
    iget-object v5, p2, Leje;->h:[Leip;

    .line 331
    .line 332
    iput-object v5, v0, Leje;->h:[Leip;

    .line 333
    .line 334
    :cond_16
    const-wide/16 v5, 0x400

    .line 335
    .line 336
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 337
    .line 338
    .line 339
    move-result v0

    .line 340
    if-eqz v0, :cond_17

    .line 341
    .line 342
    iget-object v0, p1, Lekl;->a:Leje;

    .line 343
    .line 344
    iget-object v5, p2, Leje;->i:Leip;

    .line 345
    .line 346
    iput-object v5, v0, Leje;->i:Leip;

    .line 347
    .line 348
    :cond_17
    const-wide/16 v5, 0x600

    .line 349
    .line 350
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 351
    .line 352
    .line 353
    move-result v0

    .line 354
    if-eqz v0, :cond_1d

    .line 355
    .line 356
    iget-object v0, p1, Lekl;->a:Leje;

    .line 357
    .line 358
    iget-object v0, v0, Leje;->h:[Leip;

    .line 359
    .line 360
    if-nez v0, :cond_18

    .line 361
    .line 362
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 363
    .line 364
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setPathEffect(Landroid/graphics/PathEffect;)Landroid/graphics/PathEffect;

    .line 365
    .line 366
    .line 367
    goto :goto_6

    .line 368
    :cond_18
    array-length v0, v0

    .line 369
    and-int/lit8 v5, v0, 0x1

    .line 370
    .line 371
    if-nez v5, :cond_19

    .line 372
    .line 373
    move v5, v0

    .line 374
    goto :goto_4

    .line 375
    :cond_19
    shl-int/lit8 v5, v0, 0x1

    .line 376
    .line 377
    :goto_4
    new-array v6, v5, [F

    .line 378
    .line 379
    const/4 v7, 0x0

    .line 380
    move v8, v1

    .line 381
    move v9, v7

    .line 382
    :goto_5
    if-ge v8, v5, :cond_1a

    .line 383
    .line 384
    iget-object v10, p1, Lekl;->a:Leje;

    .line 385
    .line 386
    iget-object v10, v10, Leje;->h:[Leip;

    .line 387
    .line 388
    rem-int v11, v8, v0

    .line 389
    .line 390
    aget-object v10, v10, v11

    .line 391
    .line 392
    invoke-virtual {v10, p0}, Leip;->a(Lekp;)F

    .line 393
    .line 394
    .line 395
    move-result v10

    .line 396
    aput v10, v6, v8

    .line 397
    .line 398
    add-float/2addr v9, v10

    .line 399
    add-int/lit8 v8, v8, 0x1

    .line 400
    .line 401
    goto :goto_5

    .line 402
    :cond_1a
    cmpl-float v0, v9, v7

    .line 403
    .line 404
    if-nez v0, :cond_1b

    .line 405
    .line 406
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 407
    .line 408
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setPathEffect(Landroid/graphics/PathEffect;)Landroid/graphics/PathEffect;

    .line 409
    .line 410
    .line 411
    goto :goto_6

    .line 412
    :cond_1b
    iget-object v0, p1, Lekl;->a:Leje;

    .line 413
    .line 414
    iget-object v0, v0, Leje;->i:Leip;

    .line 415
    .line 416
    invoke-virtual {v0, p0}, Leip;->a(Lekp;)F

    .line 417
    .line 418
    .line 419
    move-result v0

    .line 420
    cmpg-float v5, v0, v7

    .line 421
    .line 422
    if-gez v5, :cond_1c

    .line 423
    .line 424
    rem-float/2addr v0, v9

    .line 425
    add-float/2addr v0, v9

    .line 426
    :cond_1c
    iget-object v5, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 427
    .line 428
    new-instance v7, Landroid/graphics/DashPathEffect;

    .line 429
    .line 430
    invoke-direct {v7, v6, v0}, Landroid/graphics/DashPathEffect;-><init>([FF)V

    .line 431
    .line 432
    .line 433
    invoke-virtual {v5, v7}, Landroid/graphics/Paint;->setPathEffect(Landroid/graphics/PathEffect;)Landroid/graphics/PathEffect;

    .line 434
    .line 435
    .line 436
    :cond_1d
    :goto_6
    const-wide/16 v5, 0x4000

    .line 437
    .line 438
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 439
    .line 440
    .line 441
    move-result v0

    .line 442
    if-eqz v0, :cond_1e

    .line 443
    .line 444
    invoke-virtual {p0}, Lekp;->a()F

    .line 445
    .line 446
    .line 447
    move-result v0

    .line 448
    iget-object v5, p1, Lekl;->a:Leje;

    .line 449
    .line 450
    iget-object v6, p2, Leje;->m:Leip;

    .line 451
    .line 452
    iput-object v6, v5, Leje;->m:Leip;

    .line 453
    .line 454
    iget-object v5, p1, Lekl;->d:Landroid/graphics/Paint;

    .line 455
    .line 456
    iget-object v6, p2, Leje;->m:Leip;

    .line 457
    .line 458
    invoke-virtual {v6, p0, v0}, Leip;->b(Lekp;F)F

    .line 459
    .line 460
    .line 461
    move-result v6

    .line 462
    invoke-virtual {v5, v6}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 463
    .line 464
    .line 465
    iget-object v5, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 466
    .line 467
    iget-object v6, p2, Leje;->m:Leip;

    .line 468
    .line 469
    invoke-virtual {v6, p0, v0}, Leip;->b(Lekp;F)F

    .line 470
    .line 471
    .line 472
    move-result v0

    .line 473
    invoke-virtual {v5, v0}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 474
    .line 475
    .line 476
    :cond_1e
    const-wide/16 v5, 0x2000

    .line 477
    .line 478
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 479
    .line 480
    .line 481
    move-result v0

    .line 482
    if-eqz v0, :cond_1f

    .line 483
    .line 484
    iget-object v0, p1, Lekl;->a:Leje;

    .line 485
    .line 486
    iget-object v5, p2, Leje;->l:Ljava/util/List;

    .line 487
    .line 488
    iput-object v5, v0, Leje;->l:Ljava/util/List;

    .line 489
    .line 490
    :cond_1f
    const-wide/32 v5, 0x8000

    .line 491
    .line 492
    .line 493
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 494
    .line 495
    .line 496
    move-result v0

    .line 497
    if-eqz v0, :cond_22

    .line 498
    .line 499
    iget-object v0, p2, Leje;->n:Ljava/lang/Integer;

    .line 500
    .line 501
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 502
    .line 503
    .line 504
    move-result v0

    .line 505
    const/16 v5, 0x64

    .line 506
    .line 507
    const/4 v6, -0x1

    .line 508
    if-ne v0, v6, :cond_20

    .line 509
    .line 510
    iget-object v0, p1, Lekl;->a:Leje;

    .line 511
    .line 512
    iget-object v0, v0, Leje;->n:Ljava/lang/Integer;

    .line 513
    .line 514
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 515
    .line 516
    .line 517
    move-result v0

    .line 518
    if-le v0, v5, :cond_20

    .line 519
    .line 520
    iget-object v0, p1, Lekl;->a:Leje;

    .line 521
    .line 522
    iget-object v5, v0, Leje;->n:Ljava/lang/Integer;

    .line 523
    .line 524
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 525
    .line 526
    .line 527
    move-result v5

    .line 528
    add-int/lit8 v5, v5, -0x64

    .line 529
    .line 530
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 531
    .line 532
    .line 533
    move-result-object v5

    .line 534
    iput-object v5, v0, Leje;->n:Ljava/lang/Integer;

    .line 535
    .line 536
    goto :goto_7

    .line 537
    :cond_20
    iget-object v0, p2, Leje;->n:Ljava/lang/Integer;

    .line 538
    .line 539
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 540
    .line 541
    .line 542
    move-result v0

    .line 543
    if-ne v0, v2, :cond_21

    .line 544
    .line 545
    iget-object v0, p1, Lekl;->a:Leje;

    .line 546
    .line 547
    iget-object v0, v0, Leje;->n:Ljava/lang/Integer;

    .line 548
    .line 549
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 550
    .line 551
    .line 552
    move-result v0

    .line 553
    const/16 v6, 0x384

    .line 554
    .line 555
    if-ge v0, v6, :cond_21

    .line 556
    .line 557
    iget-object v0, p1, Lekl;->a:Leje;

    .line 558
    .line 559
    iget-object v6, v0, Leje;->n:Ljava/lang/Integer;

    .line 560
    .line 561
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 562
    .line 563
    .line 564
    move-result v6

    .line 565
    add-int/2addr v6, v5

    .line 566
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 567
    .line 568
    .line 569
    move-result-object v5

    .line 570
    iput-object v5, v0, Leje;->n:Ljava/lang/Integer;

    .line 571
    .line 572
    goto :goto_7

    .line 573
    :cond_21
    iget-object v0, p1, Lekl;->a:Leje;

    .line 574
    .line 575
    iget-object v5, p2, Leje;->n:Ljava/lang/Integer;

    .line 576
    .line 577
    iput-object v5, v0, Leje;->n:Ljava/lang/Integer;

    .line 578
    .line 579
    :cond_22
    :goto_7
    const-wide/32 v5, 0x10000

    .line 580
    .line 581
    .line 582
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 583
    .line 584
    .line 585
    move-result v0

    .line 586
    if-eqz v0, :cond_23

    .line 587
    .line 588
    iget-object v0, p1, Lekl;->a:Leje;

    .line 589
    .line 590
    iget v5, p2, Leje;->F:I

    .line 591
    .line 592
    iput v5, v0, Leje;->F:I

    .line 593
    .line 594
    :cond_23
    const-wide/32 v5, 0x1a000

    .line 595
    .line 596
    .line 597
    invoke-static {p2, v5, v6}, Lekp;->Y(Leje;J)Z

    .line 598
    .line 599
    .line 600
    move-result v0

    .line 601
    if-eqz v0, :cond_26

    .line 602
    .line 603
    iget-object v0, p1, Lekl;->a:Leje;

    .line 604
    .line 605
    iget-object v0, v0, Leje;->l:Ljava/util/List;

    .line 606
    .line 607
    if-eqz v0, :cond_24

    .line 608
    .line 609
    iget-object v5, p0, Lekp;->e:Leke;

    .line 610
    .line 611
    if-eqz v5, :cond_24

    .line 612
    .line 613
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 614
    .line 615
    .line 616
    move-result-object v0

    .line 617
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 618
    .line 619
    .line 620
    move-result v5

    .line 621
    if-eqz v5, :cond_24

    .line 622
    .line 623
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 624
    .line 625
    .line 626
    move-result-object v4

    .line 627
    check-cast v4, Ljava/lang/String;

    .line 628
    .line 629
    iget-object v5, p1, Lekl;->a:Leje;

    .line 630
    .line 631
    iget-object v6, v5, Leje;->n:Ljava/lang/Integer;

    .line 632
    .line 633
    iget v5, v5, Leje;->F:I

    .line 634
    .line 635
    invoke-static {v4, v6, v5}, Lekp;->V(Ljava/lang/String;Ljava/lang/Integer;I)Landroid/graphics/Typeface;

    .line 636
    .line 637
    .line 638
    move-result-object v4

    .line 639
    if-nez v4, :cond_24

    .line 640
    .line 641
    goto :goto_8

    .line 642
    :cond_24
    if-nez v4, :cond_25

    .line 643
    .line 644
    iget-object v0, p1, Lekl;->a:Leje;

    .line 645
    .line 646
    iget-object v4, v0, Leje;->n:Ljava/lang/Integer;

    .line 647
    .line 648
    iget v0, v0, Leje;->F:I

    .line 649
    .line 650
    const-string v5, "sans-serif"

    .line 651
    .line 652
    invoke-static {v5, v4, v0}, Lekp;->V(Ljava/lang/String;Ljava/lang/Integer;I)Landroid/graphics/Typeface;

    .line 653
    .line 654
    .line 655
    move-result-object v4

    .line 656
    :cond_25
    iget-object v0, p1, Lekl;->d:Landroid/graphics/Paint;

    .line 657
    .line 658
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 659
    .line 660
    .line 661
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 662
    .line 663
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 664
    .line 665
    .line 666
    :cond_26
    const-wide/32 v4, 0x20000

    .line 667
    .line 668
    .line 669
    invoke-static {p2, v4, v5}, Lekp;->Y(Leje;J)Z

    .line 670
    .line 671
    .line 672
    move-result v0

    .line 673
    if-eqz v0, :cond_2b

    .line 674
    .line 675
    iget-object v0, p1, Lekl;->a:Leje;

    .line 676
    .line 677
    iget v4, p2, Leje;->G:I

    .line 678
    .line 679
    iput v4, v0, Leje;->G:I

    .line 680
    .line 681
    iget-object v0, p1, Lekl;->d:Landroid/graphics/Paint;

    .line 682
    .line 683
    iget v4, p2, Leje;->G:I

    .line 684
    .line 685
    const/4 v5, 0x4

    .line 686
    if-ne v4, v5, :cond_27

    .line 687
    .line 688
    move v4, v2

    .line 689
    goto :goto_9

    .line 690
    :cond_27
    move v4, v1

    .line 691
    :goto_9
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setStrikeThruText(Z)V

    .line 692
    .line 693
    .line 694
    iget-object v0, p1, Lekl;->d:Landroid/graphics/Paint;

    .line 695
    .line 696
    iget v4, p2, Leje;->G:I

    .line 697
    .line 698
    if-ne v4, v3, :cond_28

    .line 699
    .line 700
    move v4, v2

    .line 701
    goto :goto_a

    .line 702
    :cond_28
    move v4, v1

    .line 703
    :goto_a
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setUnderlineText(Z)V

    .line 704
    .line 705
    .line 706
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 707
    .line 708
    iget v4, p2, Leje;->G:I

    .line 709
    .line 710
    if-ne v4, v5, :cond_29

    .line 711
    .line 712
    move v4, v2

    .line 713
    goto :goto_b

    .line 714
    :cond_29
    move v4, v1

    .line 715
    :goto_b
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setStrikeThruText(Z)V

    .line 716
    .line 717
    .line 718
    iget-object v0, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 719
    .line 720
    iget v4, p2, Leje;->G:I

    .line 721
    .line 722
    if-ne v4, v3, :cond_2a

    .line 723
    .line 724
    move v3, v2

    .line 725
    goto :goto_c

    .line 726
    :cond_2a
    move v3, v1

    .line 727
    :goto_c
    invoke-virtual {v0, v3}, Landroid/graphics/Paint;->setUnderlineText(Z)V

    .line 728
    .line 729
    .line 730
    :cond_2b
    const-wide v3, 0x1000000000L

    .line 731
    .line 732
    .line 733
    .line 734
    .line 735
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 736
    .line 737
    .line 738
    move-result v0

    .line 739
    if-eqz v0, :cond_2c

    .line 740
    .line 741
    iget-object v0, p1, Lekl;->a:Leje;

    .line 742
    .line 743
    iget v3, p2, Leje;->H:I

    .line 744
    .line 745
    iput v3, v0, Leje;->H:I

    .line 746
    .line 747
    :cond_2c
    const-wide/32 v3, 0x40000

    .line 748
    .line 749
    .line 750
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 751
    .line 752
    .line 753
    move-result v0

    .line 754
    if-eqz v0, :cond_2d

    .line 755
    .line 756
    iget-object v0, p1, Lekl;->a:Leje;

    .line 757
    .line 758
    iget v3, p2, Leje;->I:I

    .line 759
    .line 760
    iput v3, v0, Leje;->I:I

    .line 761
    .line 762
    :cond_2d
    const-wide/32 v3, 0x80000

    .line 763
    .line 764
    .line 765
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 766
    .line 767
    .line 768
    move-result v0

    .line 769
    if-eqz v0, :cond_2e

    .line 770
    .line 771
    iget-object v0, p1, Lekl;->a:Leje;

    .line 772
    .line 773
    iget-object v3, p2, Leje;->o:Ljava/lang/Boolean;

    .line 774
    .line 775
    iput-object v3, v0, Leje;->o:Ljava/lang/Boolean;

    .line 776
    .line 777
    :cond_2e
    const-wide/32 v3, 0x200000

    .line 778
    .line 779
    .line 780
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 781
    .line 782
    .line 783
    move-result v0

    .line 784
    if-eqz v0, :cond_2f

    .line 785
    .line 786
    iget-object v0, p1, Lekl;->a:Leje;

    .line 787
    .line 788
    iget-object v3, p2, Leje;->p:Ljava/lang/String;

    .line 789
    .line 790
    iput-object v3, v0, Leje;->p:Ljava/lang/String;

    .line 791
    .line 792
    :cond_2f
    const-wide/32 v3, 0x400000

    .line 793
    .line 794
    .line 795
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 796
    .line 797
    .line 798
    move-result v0

    .line 799
    if-eqz v0, :cond_30

    .line 800
    .line 801
    iget-object v0, p1, Lekl;->a:Leje;

    .line 802
    .line 803
    iget-object v3, p2, Leje;->q:Ljava/lang/String;

    .line 804
    .line 805
    iput-object v3, v0, Leje;->q:Ljava/lang/String;

    .line 806
    .line 807
    :cond_30
    const-wide/32 v3, 0x800000

    .line 808
    .line 809
    .line 810
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 811
    .line 812
    .line 813
    move-result v0

    .line 814
    if-eqz v0, :cond_31

    .line 815
    .line 816
    iget-object v0, p1, Lekl;->a:Leje;

    .line 817
    .line 818
    iget-object v3, p2, Leje;->r:Ljava/lang/String;

    .line 819
    .line 820
    iput-object v3, v0, Leje;->r:Ljava/lang/String;

    .line 821
    .line 822
    :cond_31
    const-wide/32 v3, 0x1000000

    .line 823
    .line 824
    .line 825
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 826
    .line 827
    .line 828
    move-result v0

    .line 829
    if-eqz v0, :cond_32

    .line 830
    .line 831
    iget-object v0, p1, Lekl;->a:Leje;

    .line 832
    .line 833
    iget-object v3, p2, Leje;->s:Ljava/lang/Boolean;

    .line 834
    .line 835
    iput-object v3, v0, Leje;->s:Ljava/lang/Boolean;

    .line 836
    .line 837
    :cond_32
    const-wide/32 v3, 0x2000000

    .line 838
    .line 839
    .line 840
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 841
    .line 842
    .line 843
    move-result v0

    .line 844
    if-eqz v0, :cond_33

    .line 845
    .line 846
    iget-object v0, p1, Lekl;->a:Leje;

    .line 847
    .line 848
    iget-object v3, p2, Leje;->t:Ljava/lang/Boolean;

    .line 849
    .line 850
    iput-object v3, v0, Leje;->t:Ljava/lang/Boolean;

    .line 851
    .line 852
    :cond_33
    const-wide/32 v3, 0x100000

    .line 853
    .line 854
    .line 855
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 856
    .line 857
    .line 858
    move-result v0

    .line 859
    if-eqz v0, :cond_34

    .line 860
    .line 861
    iget-object v0, p1, Lekl;->a:Leje;

    .line 862
    .line 863
    iget-object v3, p2, Leje;->L:Lcsv;

    .line 864
    .line 865
    iput-object v3, v0, Leje;->L:Lcsv;

    .line 866
    .line 867
    :cond_34
    const-wide/32 v3, 0x10000000

    .line 868
    .line 869
    .line 870
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 871
    .line 872
    .line 873
    move-result v0

    .line 874
    if-eqz v0, :cond_35

    .line 875
    .line 876
    iget-object v0, p1, Lekl;->a:Leje;

    .line 877
    .line 878
    iget-object v3, p2, Leje;->w:Ljava/lang/String;

    .line 879
    .line 880
    iput-object v3, v0, Leje;->w:Ljava/lang/String;

    .line 881
    .line 882
    :cond_35
    const-wide/32 v3, 0x20000000

    .line 883
    .line 884
    .line 885
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 886
    .line 887
    .line 888
    move-result v0

    .line 889
    if-eqz v0, :cond_36

    .line 890
    .line 891
    iget-object v0, p1, Lekl;->a:Leje;

    .line 892
    .line 893
    iget v3, p2, Leje;->J:I

    .line 894
    .line 895
    iput v3, v0, Leje;->J:I

    .line 896
    .line 897
    :cond_36
    const-wide/32 v3, 0x40000000

    .line 898
    .line 899
    .line 900
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 901
    .line 902
    .line 903
    move-result v0

    .line 904
    if-eqz v0, :cond_37

    .line 905
    .line 906
    iget-object v0, p1, Lekl;->a:Leje;

    .line 907
    .line 908
    iget-object v3, p2, Leje;->x:Ljava/lang/String;

    .line 909
    .line 910
    iput-object v3, v0, Leje;->x:Ljava/lang/String;

    .line 911
    .line 912
    :cond_37
    const-wide/32 v3, 0x4000000

    .line 913
    .line 914
    .line 915
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 916
    .line 917
    .line 918
    move-result v0

    .line 919
    if-eqz v0, :cond_38

    .line 920
    .line 921
    iget-object v0, p1, Lekl;->a:Leje;

    .line 922
    .line 923
    iget-object v3, p2, Leje;->u:Lejo;

    .line 924
    .line 925
    iput-object v3, v0, Leje;->u:Lejo;

    .line 926
    .line 927
    :cond_38
    const-wide/32 v3, 0x8000000

    .line 928
    .line 929
    .line 930
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 931
    .line 932
    .line 933
    move-result v0

    .line 934
    if-eqz v0, :cond_39

    .line 935
    .line 936
    iget-object v0, p1, Lekl;->a:Leje;

    .line 937
    .line 938
    iget-object v3, p2, Leje;->v:Ljava/lang/Float;

    .line 939
    .line 940
    iput-object v3, v0, Leje;->v:Ljava/lang/Float;

    .line 941
    .line 942
    :cond_39
    const-wide v3, 0x200000000L

    .line 943
    .line 944
    .line 945
    .line 946
    .line 947
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 948
    .line 949
    .line 950
    move-result v0

    .line 951
    if-eqz v0, :cond_3a

    .line 952
    .line 953
    iget-object v0, p1, Lekl;->a:Leje;

    .line 954
    .line 955
    iget-object v3, p2, Leje;->A:Lejo;

    .line 956
    .line 957
    iput-object v3, v0, Leje;->A:Lejo;

    .line 958
    .line 959
    :cond_3a
    const-wide v3, 0x400000000L

    .line 960
    .line 961
    .line 962
    .line 963
    .line 964
    invoke-static {p2, v3, v4}, Lekp;->Y(Leje;J)Z

    .line 965
    .line 966
    .line 967
    move-result v0

    .line 968
    if-eqz v0, :cond_3b

    .line 969
    .line 970
    iget-object v0, p1, Lekl;->a:Leje;

    .line 971
    .line 972
    iget-object p2, p2, Leje;->B:Ljava/lang/Float;

    .line 973
    .line 974
    iput-object p2, v0, Leje;->B:Ljava/lang/Float;

    .line 975
    .line 976
    :cond_3b
    iget-object p2, p0, Lekp;->c:Leig;

    .line 977
    .line 978
    const/high16 v0, 0x437f0000    # 255.0f

    .line 979
    .line 980
    if-eqz p2, :cond_3c

    .line 981
    .line 982
    iget-object v3, p1, Lekl;->a:Leje;

    .line 983
    .line 984
    iget p2, p2, Leig;->b:I

    .line 985
    .line 986
    invoke-static {p2}, Landroid/graphics/Color;->alpha(I)I

    .line 987
    .line 988
    .line 989
    move-result p2

    .line 990
    int-to-float p2, p2

    .line 991
    div-float/2addr p2, v0

    .line 992
    invoke-static {p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 993
    .line 994
    .line 995
    move-result-object p2

    .line 996
    iput-object p2, v3, Leje;->c:Ljava/lang/Float;

    .line 997
    .line 998
    iget-object p2, p0, Lekp;->c:Leig;

    .line 999
    .line 1000
    invoke-static {p1, v2, p2}, Lekp;->aa(Lekl;ZLejo;)V

    .line 1001
    .line 1002
    .line 1003
    :cond_3c
    iget-object p2, p0, Lekp;->d:Leig;

    .line 1004
    .line 1005
    if-eqz p2, :cond_3d

    .line 1006
    .line 1007
    iget-object v2, p1, Lekl;->a:Leje;

    .line 1008
    .line 1009
    iget p2, p2, Leig;->b:I

    .line 1010
    .line 1011
    invoke-static {p2}, Landroid/graphics/Color;->alpha(I)I

    .line 1012
    .line 1013
    .line 1014
    move-result p2

    .line 1015
    int-to-float p2, p2

    .line 1016
    div-float/2addr p2, v0

    .line 1017
    invoke-static {p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1018
    .line 1019
    .line 1020
    move-result-object p2

    .line 1021
    iput-object p2, v2, Leje;->e:Ljava/lang/Float;

    .line 1022
    .line 1023
    iget-object p0, p0, Lekp;->d:Leig;

    .line 1024
    .line 1025
    invoke-static {p1, v1, p0}, Lekp;->aa(Lekl;ZLejo;)V

    .line 1026
    .line 1027
    .line 1028
    :cond_3d
    return-void
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lekp;->f:Lekl;

    .line 2
    .line 3
    iget-object p0, p0, Lekl;->a:Leje;

    .line 4
    .line 5
    iget-object p0, p0, Leje;->t:Ljava/lang/Boolean;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x1

    .line 15
    :goto_0
    return p0
.end method
