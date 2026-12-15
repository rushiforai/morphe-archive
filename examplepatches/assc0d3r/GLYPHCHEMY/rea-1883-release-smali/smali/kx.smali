.class public final Lkx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Landroid/graphics/PorterDuff$Mode;

.field private static b:Lkx;

.field private static final g:Lbaj;


# instance fields
.field private c:Ljava/util/WeakHashMap;

.field private final d:Ljava/util/WeakHashMap;

.field private e:Landroid/util/TypedValue;

.field private f:Z

.field private h:Ldxy;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 2
    .line 3
    sput-object v0, Lkx;->a:Landroid/graphics/PorterDuff$Mode;

    .line 4
    .line 5
    new-instance v0, Lbaj;

    .line 6
    .line 7
    const/4 v1, 0x6

    .line 8
    invoke-direct {v0, v1}, Lbaj;-><init>(I)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lkx;->g:Lbaj;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/WeakHashMap;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/WeakHashMap;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lkx;->d:Ljava/util/WeakHashMap;

    .line 11
    .line 12
    return-void
.end method

.method public static declared-synchronized b(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;
    .locals 4

    .line 1
    const-class v0, Lkx;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lkx;->g:Lbaj;

    .line 5
    .line 6
    add-int/lit8 v2, p0, 0x1f

    .line 7
    .line 8
    mul-int/lit8 v2, v2, 0x1f

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/graphics/PorterDuff$Mode;->hashCode()I

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    add-int/2addr v3, v2

    .line 15
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-virtual {v1, v3}, Lbaj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    check-cast v3, Landroid/graphics/PorterDuffColorFilter;

    .line 24
    .line 25
    if-nez v3, :cond_0

    .line 26
    .line 27
    new-instance v3, Landroid/graphics/PorterDuffColorFilter;

    .line 28
    .line 29
    invoke-direct {v3, p0, p1}, Landroid/graphics/PorterDuffColorFilter;-><init>(ILandroid/graphics/PorterDuff$Mode;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p1}, Landroid/graphics/PorterDuff$Mode;->hashCode()I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    add-int/2addr v2, p0

    .line 37
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-virtual {v1, p0, v3}, Lbaj;->c(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Landroid/graphics/PorterDuffColorFilter;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    .line 47
    :cond_0
    monitor-exit v0

    .line 48
    return-object v3

    .line 49
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 50
    throw p0

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    goto :goto_0
.end method

.method public static declared-synchronized e()Lkx;
    .locals 2

    .line 1
    const-class v0, Lkx;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lkx;->b:Lkx;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    new-instance v1, Lkx;

    .line 9
    .line 10
    invoke-direct {v1}, Lkx;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Lkx;->b:Lkx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    :cond_0
    monitor-exit v0

    .line 16
    return-object v1

    .line 17
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw v1

    .line 19
    :catchall_0
    move-exception v1

    .line 20
    goto :goto_0
.end method

.method static g(Landroid/graphics/drawable/Drawable;Lll;[I)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->getState()[I

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-ne v1, p0, :cond_5

    .line 10
    .line 11
    instance-of v1, p0, Landroid/graphics/drawable/LayerDrawable;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->isStateful()Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    new-array v1, v2, [I

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Landroid/graphics/drawable/Drawable;->setState([I)Z

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0, v0}, Landroid/graphics/drawable/Drawable;->setState([I)Z

    .line 28
    .line 29
    .line 30
    :cond_0
    iget-boolean v0, p1, Lll;->d:Z

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    if-nez v0, :cond_2

    .line 34
    .line 35
    iget-boolean v0, p1, Lll;->c:Z

    .line 36
    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    move-object v0, v1

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->clearColorFilter()V

    .line 42
    .line 43
    .line 44
    goto :goto_2

    .line 45
    :cond_2
    iget-object v0, p1, Lll;->a:Landroid/content/res/ColorStateList;

    .line 46
    .line 47
    :goto_0
    iget-boolean v3, p1, Lll;->c:Z

    .line 48
    .line 49
    if-eqz v3, :cond_3

    .line 50
    .line 51
    iget-object p1, p1, Lll;->b:Landroid/graphics/PorterDuff$Mode;

    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_3
    sget-object p1, Lkx;->a:Landroid/graphics/PorterDuff$Mode;

    .line 55
    .line 56
    :goto_1
    if-eqz v0, :cond_4

    .line 57
    .line 58
    if-eqz p1, :cond_4

    .line 59
    .line 60
    invoke-virtual {v0, p2, v2}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 61
    .line 62
    .line 63
    move-result p2

    .line 64
    invoke-static {p2, p1}, Lkx;->b(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    :cond_4
    invoke-virtual {p0, v1}, Landroid/graphics/drawable/Drawable;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 69
    .line 70
    .line 71
    :cond_5
    :goto_2
    return-void
.end method

.method private final declared-synchronized i(Landroid/content/Context;J)Landroid/graphics/drawable/Drawable;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lkx;->d:Ljava/util/WeakHashMap;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lbah;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-virtual {v0, p2, p3}, Lbah;->d(J)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Ljava/lang/ref/WeakReference;

    .line 17
    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    invoke-virtual {v1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Landroid/graphics/drawable/Drawable$ConstantState;

    .line 25
    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    iget-object p1, v0, Lbah;->b:[J

    .line 29
    .line 30
    iget v1, v0, Lbah;->d:I

    .line 31
    .line 32
    invoke-static {p1, v1, p2, p3}, Lbav;->b([JIJ)I

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-ltz p1, :cond_1

    .line 37
    .line 38
    iget-object p2, v0, Lbah;->c:[Ljava/lang/Object;

    .line 39
    .line 40
    aget-object p3, p2, p1

    .line 41
    .line 42
    sget-object v1, Lbai;->a:Ljava/lang/Object;

    .line 43
    .line 44
    if-eq p3, v1, :cond_1

    .line 45
    .line 46
    aput-object v1, p2, p1

    .line 47
    .line 48
    const/4 p1, 0x1

    .line 49
    iput-boolean p1, v0, Lbah;->a:Z

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-virtual {v1, p1}, Landroid/graphics/drawable/Drawable$ConstantState;->newDrawable(Landroid/content/res/Resources;)Landroid/graphics/drawable/Drawable;

    .line 57
    .line 58
    .line 59
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 60
    monitor-exit p0

    .line 61
    goto :goto_1

    .line 62
    :cond_1
    :goto_0
    monitor-exit p0

    .line 63
    const/4 p1, 0x0

    .line 64
    :goto_1
    return-object p1

    .line 65
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 66
    throw p1

    .line 67
    :catchall_0
    move-exception p1

    .line 68
    goto :goto_2
.end method

.method private final declared-synchronized j(Landroid/content/Context;JLandroid/graphics/drawable/Drawable;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p4}, Landroid/graphics/drawable/Drawable;->getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;

    .line 3
    .line 4
    .line 5
    move-result-object p4

    .line 6
    if-eqz p4, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Lkx;->d:Ljava/util/WeakHashMap;

    .line 9
    .line 10
    invoke-virtual {v0, p1}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lbah;

    .line 15
    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    new-instance v1, Lbah;

    .line 19
    .line 20
    const/16 v2, 0xa

    .line 21
    .line 22
    invoke-direct {v1, v2}, Lbah;-><init>(I)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0, p1, v1}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    :cond_0
    new-instance p1, Ljava/lang/ref/WeakReference;

    .line 29
    .line 30
    invoke-direct {p1, p4}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, p2, p3, p1}, Lbah;->g(JLjava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    :cond_1
    monitor-exit p0

    .line 37
    return-void

    .line 38
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 39
    throw p1

    .line 40
    :catchall_0
    move-exception p1

    .line 41
    goto :goto_0
.end method


# virtual methods
.method final declared-synchronized a(Landroid/content/Context;I)Landroid/content/res/ColorStateList;
    .locals 11

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lkx;->c:Ljava/util/WeakHashMap;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0, p1}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lbas;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {v0, p2}, Lbat;->a(Lbas;I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Landroid/content/res/ColorStateList;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move-object v0, v1

    .line 23
    :goto_0
    if-nez v0, :cond_12

    .line 24
    .line 25
    iget-object v0, p0, Lkx;->h:Ldxy;

    .line 26
    .line 27
    const/4 v2, 0x2

    .line 28
    const/4 v3, 0x1

    .line 29
    if-eqz v0, :cond_b

    .line 30
    .line 31
    const v4, 0x7f0801f8

    .line 32
    .line 33
    .line 34
    if-ne p2, v4, :cond_1

    .line 35
    .line 36
    const v0, 0x7f06001a

    .line 37
    .line 38
    .line 39
    invoke-static {p1, v0}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    goto/16 :goto_2

    .line 44
    .line 45
    :cond_1
    const v4, 0x7f080226

    .line 46
    .line 47
    .line 48
    if-ne p2, v4, :cond_2

    .line 49
    .line 50
    const v0, 0x7f06001d

    .line 51
    .line 52
    .line 53
    invoke-static {p1, v0}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    goto/16 :goto_2

    .line 58
    .line 59
    :cond_2
    const v4, 0x7f080225

    .line 60
    .line 61
    .line 62
    const/4 v5, 0x0

    .line 63
    if-ne p2, v4, :cond_4

    .line 64
    .line 65
    const/4 v0, 0x3

    .line 66
    new-array v4, v0, [[I

    .line 67
    .line 68
    new-array v0, v0, [I

    .line 69
    .line 70
    const v6, 0x7f0404ee

    .line 71
    .line 72
    .line 73
    invoke-static {p1, v6}, Llj;->c(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 74
    .line 75
    .line 76
    move-result-object v7

    .line 77
    const v8, 0x7f040496

    .line 78
    .line 79
    .line 80
    if-eqz v7, :cond_3

    .line 81
    .line 82
    invoke-virtual {v7}, Landroid/content/res/ColorStateList;->isStateful()Z

    .line 83
    .line 84
    .line 85
    move-result v9

    .line 86
    if-eqz v9, :cond_3

    .line 87
    .line 88
    sget-object v6, Llj;->a:[I

    .line 89
    .line 90
    aput-object v6, v4, v5

    .line 91
    .line 92
    invoke-virtual {v7, v6, v5}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    aput v6, v0, v5

    .line 97
    .line 98
    sget-object v5, Llj;->d:[I

    .line 99
    .line 100
    aput-object v5, v4, v3

    .line 101
    .line 102
    invoke-static {p1, v8}, Llj;->b(Landroid/content/Context;I)I

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    aput v5, v0, v3

    .line 107
    .line 108
    sget-object v5, Llj;->e:[I

    .line 109
    .line 110
    aput-object v5, v4, v2

    .line 111
    .line 112
    invoke-virtual {v7}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    aput v5, v0, v2

    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_3
    sget-object v7, Llj;->a:[I

    .line 120
    .line 121
    aput-object v7, v4, v5

    .line 122
    .line 123
    invoke-static {p1, v6}, Llj;->a(Landroid/content/Context;I)I

    .line 124
    .line 125
    .line 126
    move-result v7

    .line 127
    aput v7, v0, v5

    .line 128
    .line 129
    sget-object v5, Llj;->d:[I

    .line 130
    .line 131
    aput-object v5, v4, v3

    .line 132
    .line 133
    invoke-static {p1, v8}, Llj;->b(Landroid/content/Context;I)I

    .line 134
    .line 135
    .line 136
    move-result v5

    .line 137
    aput v5, v0, v3

    .line 138
    .line 139
    sget-object v5, Llj;->e:[I

    .line 140
    .line 141
    aput-object v5, v4, v2

    .line 142
    .line 143
    invoke-static {p1, v6}, Llj;->b(Landroid/content/Context;I)I

    .line 144
    .line 145
    .line 146
    move-result v5

    .line 147
    aput v5, v0, v2

    .line 148
    .line 149
    :goto_1
    new-instance v5, Landroid/content/res/ColorStateList;

    .line 150
    .line 151
    invoke-direct {v5, v4, v0}, Landroid/content/res/ColorStateList;-><init>([[I[I)V

    .line 152
    .line 153
    .line 154
    move-object v0, v5

    .line 155
    goto/16 :goto_2

    .line 156
    .line 157
    :cond_4
    const v4, 0x7f0801ec

    .line 158
    .line 159
    .line 160
    if-ne p2, v4, :cond_5

    .line 161
    .line 162
    const v0, 0x7f040492

    .line 163
    .line 164
    .line 165
    invoke-static {p1, v0}, Llj;->b(Landroid/content/Context;I)I

    .line 166
    .line 167
    .line 168
    move-result v0

    .line 169
    invoke-static {p1, v0}, Ldxy;->b(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    goto/16 :goto_2

    .line 174
    .line 175
    :cond_5
    const v4, 0x7f0801e6

    .line 176
    .line 177
    .line 178
    if-ne p2, v4, :cond_6

    .line 179
    .line 180
    invoke-static {p1, v5}, Ldxy;->b(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    goto/16 :goto_2

    .line 185
    .line 186
    :cond_6
    const v4, 0x7f0801eb

    .line 187
    .line 188
    .line 189
    if-ne p2, v4, :cond_7

    .line 190
    .line 191
    const v0, 0x7f04048e

    .line 192
    .line 193
    .line 194
    invoke-static {p1, v0}, Llj;->b(Landroid/content/Context;I)I

    .line 195
    .line 196
    .line 197
    move-result v0

    .line 198
    invoke-static {p1, v0}, Ldxy;->b(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    goto :goto_2

    .line 203
    :cond_7
    const v4, 0x7f080221

    .line 204
    .line 205
    .line 206
    if-eq p2, v4, :cond_c

    .line 207
    .line 208
    const v4, 0x7f080222

    .line 209
    .line 210
    .line 211
    if-eq p2, v4, :cond_c

    .line 212
    .line 213
    iget-object v4, v0, Ldxy;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast v4, [I

    .line 216
    .line 217
    invoke-static {v4, p2}, Ldxy;->a([II)Z

    .line 218
    .line 219
    .line 220
    move-result v4

    .line 221
    if-eqz v4, :cond_8

    .line 222
    .line 223
    const v0, 0x7f040498

    .line 224
    .line 225
    .line 226
    invoke-static {p1, v0}, Llj;->c(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    goto :goto_2

    .line 231
    :cond_8
    iget-object v4, v0, Ldxy;->b:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast v4, [I

    .line 234
    .line 235
    invoke-static {v4, p2}, Ldxy;->a([II)Z

    .line 236
    .line 237
    .line 238
    move-result v4

    .line 239
    if-eqz v4, :cond_9

    .line 240
    .line 241
    const v0, 0x7f060019

    .line 242
    .line 243
    .line 244
    invoke-static {p1, v0}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    goto :goto_2

    .line 249
    :cond_9
    iget-object v0, v0, Ldxy;->c:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast v0, [I

    .line 252
    .line 253
    invoke-static {v0, p2}, Ldxy;->a([II)Z

    .line 254
    .line 255
    .line 256
    move-result v0

    .line 257
    if-eqz v0, :cond_a

    .line 258
    .line 259
    const v0, 0x7f060018

    .line 260
    .line 261
    .line 262
    invoke-static {p1, v0}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 263
    .line 264
    .line 265
    move-result-object v0

    .line 266
    goto :goto_2

    .line 267
    :cond_a
    const v0, 0x7f08021e

    .line 268
    .line 269
    .line 270
    if-ne p2, v0, :cond_b

    .line 271
    .line 272
    const p2, 0x7f06001b

    .line 273
    .line 274
    .line 275
    invoke-static {p1, p2}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 276
    .line 277
    .line 278
    move-result-object p2

    .line 279
    move v10, v0

    .line 280
    move-object v0, p2

    .line 281
    move p2, v10

    .line 282
    goto :goto_2

    .line 283
    :cond_b
    move-object v0, v1

    .line 284
    goto :goto_2

    .line 285
    :cond_c
    const v0, 0x7f06001c

    .line 286
    .line 287
    .line 288
    invoke-static {p1, v0}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    :goto_2
    if-eqz v0, :cond_12

    .line 293
    .line 294
    iget-object v4, p0, Lkx;->c:Ljava/util/WeakHashMap;

    .line 295
    .line 296
    if-nez v4, :cond_d

    .line 297
    .line 298
    new-instance v4, Ljava/util/WeakHashMap;

    .line 299
    .line 300
    invoke-direct {v4}, Ljava/util/WeakHashMap;-><init>()V

    .line 301
    .line 302
    .line 303
    iput-object v4, p0, Lkx;->c:Ljava/util/WeakHashMap;

    .line 304
    .line 305
    :cond_d
    invoke-virtual {v4, p1}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object v4

    .line 309
    check-cast v4, Lbas;

    .line 310
    .line 311
    if-nez v4, :cond_e

    .line 312
    .line 313
    new-instance v4, Lbas;

    .line 314
    .line 315
    invoke-direct {v4, v1}, Lbas;-><init>([B)V

    .line 316
    .line 317
    .line 318
    iget-object v1, p0, Lkx;->c:Ljava/util/WeakHashMap;

    .line 319
    .line 320
    invoke-virtual {v1, p1, v4}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    :cond_e
    iget p1, v4, Lbas;->d:I

    .line 324
    .line 325
    if-eqz p1, :cond_f

    .line 326
    .line 327
    iget-object v1, v4, Lbas;->b:[I

    .line 328
    .line 329
    add-int/lit8 v5, p1, -0x1

    .line 330
    .line 331
    aget v1, v1, v5

    .line 332
    .line 333
    if-gt p2, v1, :cond_f

    .line 334
    .line 335
    invoke-virtual {v4, p2, v0}, Lbas;->d(ILjava/lang/Object;)V

    .line 336
    .line 337
    .line 338
    goto :goto_3

    .line 339
    :cond_f
    iget-boolean v1, v4, Lbas;->a:Z

    .line 340
    .line 341
    if-eqz v1, :cond_10

    .line 342
    .line 343
    iget-object v1, v4, Lbas;->b:[I

    .line 344
    .line 345
    array-length v1, v1

    .line 346
    if-lt p1, v1, :cond_10

    .line 347
    .line 348
    invoke-static {v4}, Lbat;->b(Lbas;)V

    .line 349
    .line 350
    .line 351
    :cond_10
    iget p1, v4, Lbas;->d:I

    .line 352
    .line 353
    iget-object v1, v4, Lbas;->b:[I

    .line 354
    .line 355
    array-length v5, v1

    .line 356
    if-lt p1, v5, :cond_11

    .line 357
    .line 358
    add-int/lit8 v5, p1, 0x1

    .line 359
    .line 360
    shl-int/2addr v5, v2

    .line 361
    invoke-static {v5}, Lbav;->c(I)I

    .line 362
    .line 363
    .line 364
    move-result v2

    .line 365
    div-int/lit8 v2, v2, 0x4

    .line 366
    .line 367
    invoke-static {v1, v2}, Ljava/util/Arrays;->copyOf([II)[I

    .line 368
    .line 369
    .line 370
    move-result-object v1

    .line 371
    const-string v5, "copyOf(...)"

    .line 372
    .line 373
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    iput-object v1, v4, Lbas;->b:[I

    .line 377
    .line 378
    iget-object v1, v4, Lbas;->c:[Ljava/lang/Object;

    .line 379
    .line 380
    invoke-static {v1, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v1

    .line 384
    const-string v2, "copyOf(...)"

    .line 385
    .line 386
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    iput-object v1, v4, Lbas;->c:[Ljava/lang/Object;

    .line 390
    .line 391
    :cond_11
    iget-object v1, v4, Lbas;->b:[I

    .line 392
    .line 393
    aput p2, v1, p1

    .line 394
    .line 395
    iget-object p2, v4, Lbas;->c:[Ljava/lang/Object;

    .line 396
    .line 397
    aput-object v0, p2, p1

    .line 398
    .line 399
    add-int/2addr p1, v3

    .line 400
    iput p1, v4, Lbas;->d:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 401
    .line 402
    :goto_3
    monitor-exit p0

    .line 403
    goto :goto_4

    .line 404
    :cond_12
    monitor-exit p0

    .line 405
    :goto_4
    return-object v0

    .line 406
    :goto_5
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 407
    throw p1

    .line 408
    :catchall_0
    move-exception p1

    .line 409
    goto :goto_5
.end method

.method public final declared-synchronized c(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    invoke-virtual {p0, p1, p2, v0}, Lkx;->d(Landroid/content/Context;IZ)Landroid/graphics/drawable/Drawable;

    .line 4
    .line 5
    .line 6
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    monitor-exit p0

    .line 8
    return-object p1

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method

.method final declared-synchronized d(Landroid/content/Context;IZ)Landroid/graphics/drawable/Drawable;
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    monitor-enter p0

    .line 8
    :try_start_0
    iget-boolean v3, v1, Lkx;->f:Z

    .line 9
    .line 10
    const/4 v4, 0x0

    .line 11
    const/4 v5, 0x1

    .line 12
    if-nez v3, :cond_0

    .line 13
    .line 14
    iput-boolean v5, v1, Lkx;->f:Z

    .line 15
    .line 16
    const v3, 0x7f080232

    .line 17
    .line 18
    .line 19
    invoke-virtual {v1, v0, v3}, Lkx;->c(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    if-eqz v3, :cond_16

    .line 24
    .line 25
    instance-of v6, v3, Lcpr;

    .line 26
    .line 27
    if-nez v6, :cond_0

    .line 28
    .line 29
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    const-string v6, "android.graphics.drawable.VectorDrawable"

    .line 34
    .line 35
    invoke-virtual {v3}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-virtual {v6, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_16

    .line 44
    .line 45
    :cond_0
    iget-object v3, v1, Lkx;->e:Landroid/util/TypedValue;

    .line 46
    .line 47
    if-nez v3, :cond_1

    .line 48
    .line 49
    new-instance v3, Landroid/util/TypedValue;

    .line 50
    .line 51
    invoke-direct {v3}, Landroid/util/TypedValue;-><init>()V

    .line 52
    .line 53
    .line 54
    iput-object v3, v1, Lkx;->e:Landroid/util/TypedValue;

    .line 55
    .line 56
    :cond_1
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 57
    .line 58
    .line 59
    move-result-object v6

    .line 60
    invoke-virtual {v6, v2, v3, v5}, Landroid/content/res/Resources;->getValue(ILandroid/util/TypedValue;Z)V

    .line 61
    .line 62
    .line 63
    iget v6, v3, Landroid/util/TypedValue;->assetCookie:I

    .line 64
    .line 65
    int-to-long v6, v6

    .line 66
    iget v8, v3, Landroid/util/TypedValue;->data:I

    .line 67
    .line 68
    int-to-long v8, v8

    .line 69
    const/16 v10, 0x20

    .line 70
    .line 71
    shl-long/2addr v6, v10

    .line 72
    or-long/2addr v6, v8

    .line 73
    invoke-direct {v1, v0, v6, v7}, Lkx;->i(Landroid/content/Context;J)Landroid/graphics/drawable/Drawable;

    .line 74
    .line 75
    .line 76
    move-result-object v8

    .line 77
    const v9, 0x7f080216

    .line 78
    .line 79
    .line 80
    const v10, 0x7f080217

    .line 81
    .line 82
    .line 83
    const v11, 0x7f080218

    .line 84
    .line 85
    .line 86
    const/4 v12, 0x0

    .line 87
    if-nez v8, :cond_6

    .line 88
    .line 89
    iget-object v8, v1, Lkx;->h:Ldxy;

    .line 90
    .line 91
    if-eqz v8, :cond_5

    .line 92
    .line 93
    const v8, 0x7f0801f4

    .line 94
    .line 95
    .line 96
    if-ne v2, v8, :cond_2

    .line 97
    .line 98
    new-instance v8, Landroid/graphics/drawable/LayerDrawable;

    .line 99
    .line 100
    const v13, 0x7f0801f3

    .line 101
    .line 102
    .line 103
    invoke-virtual {v1, v0, v13}, Lkx;->c(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 104
    .line 105
    .line 106
    move-result-object v13

    .line 107
    const v14, 0x7f0801f5

    .line 108
    .line 109
    .line 110
    invoke-virtual {v1, v0, v14}, Lkx;->c(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 111
    .line 112
    .line 113
    move-result-object v14

    .line 114
    const/4 v15, 0x2

    .line 115
    new-array v15, v15, [Landroid/graphics/drawable/Drawable;

    .line 116
    .line 117
    aput-object v13, v15, v4

    .line 118
    .line 119
    aput-object v14, v15, v5

    .line 120
    .line 121
    invoke-direct {v8, v15}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V

    .line 122
    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_2
    if-ne v2, v10, :cond_3

    .line 126
    .line 127
    const v8, 0x7f07003b

    .line 128
    .line 129
    .line 130
    invoke-static {v1, v0, v8}, Ldxy;->c(Lkx;Landroid/content/Context;I)Landroid/graphics/drawable/LayerDrawable;

    .line 131
    .line 132
    .line 133
    move-result-object v8

    .line 134
    goto :goto_0

    .line 135
    :cond_3
    if-ne v2, v9, :cond_4

    .line 136
    .line 137
    const v8, 0x7f07003c

    .line 138
    .line 139
    .line 140
    invoke-static {v1, v0, v8}, Ldxy;->c(Lkx;Landroid/content/Context;I)Landroid/graphics/drawable/LayerDrawable;

    .line 141
    .line 142
    .line 143
    move-result-object v8

    .line 144
    goto :goto_0

    .line 145
    :cond_4
    if-ne v2, v11, :cond_5

    .line 146
    .line 147
    const v2, 0x7f07003d

    .line 148
    .line 149
    .line 150
    invoke-static {v1, v0, v2}, Ldxy;->c(Lkx;Landroid/content/Context;I)Landroid/graphics/drawable/LayerDrawable;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    move-object v8, v2

    .line 155
    move v2, v11

    .line 156
    goto :goto_0

    .line 157
    :cond_5
    move-object v8, v12

    .line 158
    :goto_0
    if-eqz v8, :cond_6

    .line 159
    .line 160
    iget v3, v3, Landroid/util/TypedValue;->changingConfigurations:I

    .line 161
    .line 162
    invoke-virtual {v8, v3}, Landroid/graphics/drawable/Drawable;->setChangingConfigurations(I)V

    .line 163
    .line 164
    .line 165
    invoke-direct {v1, v0, v6, v7, v8}, Lkx;->j(Landroid/content/Context;JLandroid/graphics/drawable/Drawable;)V

    .line 166
    .line 167
    .line 168
    :cond_6
    if-nez v8, :cond_7

    .line 169
    .line 170
    invoke-virtual {v0, v2}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 171
    .line 172
    .line 173
    move-result-object v8

    .line 174
    :cond_7
    if-eqz v8, :cond_13

    .line 175
    .line 176
    invoke-virtual {v1, v0, v2}, Lkx;->a(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 177
    .line 178
    .line 179
    move-result-object v3

    .line 180
    if-eqz v3, :cond_a

    .line 181
    .line 182
    invoke-virtual {v8}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    invoke-virtual {v0, v3}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 187
    .line 188
    .line 189
    iget-object v3, v1, Lkx;->h:Ldxy;

    .line 190
    .line 191
    if-eqz v3, :cond_8

    .line 192
    .line 193
    const v3, 0x7f080225

    .line 194
    .line 195
    .line 196
    if-ne v2, v3, :cond_8

    .line 197
    .line 198
    sget-object v12, Landroid/graphics/PorterDuff$Mode;->MULTIPLY:Landroid/graphics/PorterDuff$Mode;

    .line 199
    .line 200
    :cond_8
    if-eqz v12, :cond_9

    .line 201
    .line 202
    invoke-virtual {v0, v12}, Landroid/graphics/drawable/Drawable;->setTintMode(Landroid/graphics/PorterDuff$Mode;)V

    .line 203
    .line 204
    .line 205
    :cond_9
    move-object v12, v0

    .line 206
    goto/16 :goto_5

    .line 207
    .line 208
    :cond_a
    iget-object v3, v1, Lkx;->h:Ldxy;

    .line 209
    .line 210
    if-eqz v3, :cond_12

    .line 211
    .line 212
    const v6, 0x7f080220

    .line 213
    .line 214
    .line 215
    const v7, 0x102000d

    .line 216
    .line 217
    .line 218
    const v13, 0x102000f

    .line 219
    .line 220
    .line 221
    const/high16 v14, 0x1020000

    .line 222
    .line 223
    const v15, 0x7f040496

    .line 224
    .line 225
    .line 226
    const v5, 0x7f040498

    .line 227
    .line 228
    .line 229
    if-ne v2, v6, :cond_b

    .line 230
    .line 231
    move-object v2, v8

    .line 232
    check-cast v2, Landroid/graphics/drawable/LayerDrawable;

    .line 233
    .line 234
    invoke-virtual {v2, v14}, Landroid/graphics/drawable/LayerDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 235
    .line 236
    .line 237
    move-result-object v3

    .line 238
    invoke-static {v0, v5}, Llj;->b(Landroid/content/Context;I)I

    .line 239
    .line 240
    .line 241
    move-result v4

    .line 242
    sget-object v6, Lgv;->a:Landroid/graphics/PorterDuff$Mode;

    .line 243
    .line 244
    invoke-static {v3, v4, v6}, Ldxy;->d(Landroid/graphics/drawable/Drawable;ILandroid/graphics/PorterDuff$Mode;)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {v2, v13}, Landroid/graphics/drawable/LayerDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 248
    .line 249
    .line 250
    move-result-object v3

    .line 251
    invoke-static {v0, v5}, Llj;->b(Landroid/content/Context;I)I

    .line 252
    .line 253
    .line 254
    move-result v4

    .line 255
    invoke-static {v3, v4, v6}, Ldxy;->d(Landroid/graphics/drawable/Drawable;ILandroid/graphics/PorterDuff$Mode;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v2, v7}, Landroid/graphics/drawable/LayerDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 259
    .line 260
    .line 261
    move-result-object v2

    .line 262
    invoke-static {v0, v15}, Llj;->b(Landroid/content/Context;I)I

    .line 263
    .line 264
    .line 265
    move-result v0

    .line 266
    invoke-static {v2, v0, v6}, Ldxy;->d(Landroid/graphics/drawable/Drawable;ILandroid/graphics/PorterDuff$Mode;)V

    .line 267
    .line 268
    .line 269
    goto/16 :goto_4

    .line 270
    .line 271
    :cond_b
    if-eq v2, v10, :cond_11

    .line 272
    .line 273
    if-eq v2, v9, :cond_11

    .line 274
    .line 275
    if-eq v2, v11, :cond_11

    .line 276
    .line 277
    iget-object v6, v3, Ldxy;->f:Ljava/lang/Object;

    .line 278
    .line 279
    sget-object v7, Lgv;->a:Landroid/graphics/PorterDuff$Mode;

    .line 280
    .line 281
    check-cast v6, [I

    .line 282
    .line 283
    invoke-static {v6, v2}, Ldxy;->a([II)Z

    .line 284
    .line 285
    .line 286
    move-result v6

    .line 287
    const/4 v9, -0x1

    .line 288
    if-nez v6, :cond_f

    .line 289
    .line 290
    iget-object v5, v3, Ldxy;->e:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast v5, [I

    .line 293
    .line 294
    invoke-static {v5, v2}, Ldxy;->a([II)Z

    .line 295
    .line 296
    .line 297
    move-result v5

    .line 298
    if-eqz v5, :cond_c

    .line 299
    .line 300
    move v2, v9

    .line 301
    move v5, v15

    .line 302
    goto :goto_2

    .line 303
    :cond_c
    iget-object v3, v3, Ldxy;->d:Ljava/lang/Object;

    .line 304
    .line 305
    check-cast v3, [I

    .line 306
    .line 307
    invoke-static {v3, v2}, Ldxy;->a([II)Z

    .line 308
    .line 309
    .line 310
    move-result v3

    .line 311
    const v5, 0x1010031

    .line 312
    .line 313
    .line 314
    if-eqz v3, :cond_d

    .line 315
    .line 316
    sget-object v7, Landroid/graphics/PorterDuff$Mode;->MULTIPLY:Landroid/graphics/PorterDuff$Mode;

    .line 317
    .line 318
    goto :goto_1

    .line 319
    :cond_d
    const v3, 0x7f080209

    .line 320
    .line 321
    .line 322
    if-ne v2, v3, :cond_e

    .line 323
    .line 324
    const/16 v2, 0x29

    .line 325
    .line 326
    const v4, 0x1010030

    .line 327
    .line 328
    .line 329
    move v5, v4

    .line 330
    goto :goto_2

    .line 331
    :cond_e
    const v3, 0x7f0801f7

    .line 332
    .line 333
    .line 334
    if-ne v2, v3, :cond_10

    .line 335
    .line 336
    :cond_f
    :goto_1
    move v2, v9

    .line 337
    :goto_2
    const/4 v4, 0x1

    .line 338
    goto :goto_3

    .line 339
    :cond_10
    move v5, v4

    .line 340
    move v2, v9

    .line 341
    :goto_3
    if-eqz v4, :cond_12

    .line 342
    .line 343
    invoke-virtual {v8}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 344
    .line 345
    .line 346
    move-result-object v3

    .line 347
    invoke-static {v0, v5}, Llj;->b(Landroid/content/Context;I)I

    .line 348
    .line 349
    .line 350
    move-result v0

    .line 351
    invoke-static {v0, v7}, Lgv;->b(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    invoke-virtual {v3, v0}, Landroid/graphics/drawable/Drawable;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 356
    .line 357
    .line 358
    if-eq v2, v9, :cond_13

    .line 359
    .line 360
    invoke-virtual {v3, v2}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    .line 361
    .line 362
    .line 363
    goto :goto_4

    .line 364
    :cond_11
    move-object v2, v8

    .line 365
    check-cast v2, Landroid/graphics/drawable/LayerDrawable;

    .line 366
    .line 367
    invoke-virtual {v2, v14}, Landroid/graphics/drawable/LayerDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 368
    .line 369
    .line 370
    move-result-object v3

    .line 371
    invoke-static {v0, v5}, Llj;->a(Landroid/content/Context;I)I

    .line 372
    .line 373
    .line 374
    move-result v4

    .line 375
    sget-object v5, Lgv;->a:Landroid/graphics/PorterDuff$Mode;

    .line 376
    .line 377
    invoke-static {v3, v4, v5}, Ldxy;->d(Landroid/graphics/drawable/Drawable;ILandroid/graphics/PorterDuff$Mode;)V

    .line 378
    .line 379
    .line 380
    invoke-virtual {v2, v13}, Landroid/graphics/drawable/LayerDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 381
    .line 382
    .line 383
    move-result-object v3

    .line 384
    invoke-static {v0, v15}, Llj;->b(Landroid/content/Context;I)I

    .line 385
    .line 386
    .line 387
    move-result v4

    .line 388
    invoke-static {v3, v4, v5}, Ldxy;->d(Landroid/graphics/drawable/Drawable;ILandroid/graphics/PorterDuff$Mode;)V

    .line 389
    .line 390
    .line 391
    invoke-virtual {v2, v7}, Landroid/graphics/drawable/LayerDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 392
    .line 393
    .line 394
    move-result-object v2

    .line 395
    invoke-static {v0, v15}, Llj;->b(Landroid/content/Context;I)I

    .line 396
    .line 397
    .line 398
    move-result v0

    .line 399
    invoke-static {v2, v0, v5}, Ldxy;->d(Landroid/graphics/drawable/Drawable;ILandroid/graphics/PorterDuff$Mode;)V

    .line 400
    .line 401
    .line 402
    goto :goto_4

    .line 403
    :cond_12
    if-nez p3, :cond_14

    .line 404
    .line 405
    :cond_13
    :goto_4
    move-object v12, v8

    .line 406
    :cond_14
    :goto_5
    if-eqz v12, :cond_15

    .line 407
    .line 408
    invoke-static {v12}, Lio;->b(Landroid/graphics/drawable/Drawable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 409
    .line 410
    .line 411
    :cond_15
    monitor-exit p0

    .line 412
    return-object v12

    .line 413
    :cond_16
    :try_start_1
    iput-boolean v4, v1, Lkx;->f:Z

    .line 414
    .line 415
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 416
    .line 417
    const-string v2, "This app has been built with an incorrect configuration. Please configure your build for VectorDrawableCompat."

    .line 418
    .line 419
    invoke-direct {v0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 420
    .line 421
    .line 422
    throw v0

    .line 423
    :goto_6
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 424
    throw v0

    .line 425
    :catchall_0
    move-exception v0

    .line 426
    goto :goto_6
.end method

.method public final declared-synchronized f(Landroid/content/Context;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lkx;->d:Ljava/util/WeakHashMap;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    check-cast p1, Lbah;

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p1}, Lbah;->f()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    :cond_0
    monitor-exit p0

    .line 16
    return-void

    .line 17
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw p1

    .line 19
    :catchall_0
    move-exception p1

    .line 20
    goto :goto_0
.end method

.method public final declared-synchronized h(Ldxy;)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-object p1, p0, Lkx;->h:Ldxy;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-void

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw p1

    .line 8
    :catchall_0
    move-exception p1

    .line 9
    goto :goto_0
.end method
