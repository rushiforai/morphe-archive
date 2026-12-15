.class public final Lhpc;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/support/v7/widget/RecyclerView;

.field public b:Z

.field public c:Z

.field public final d:Landroid/view/View;

.field public final e:Lhqs;

.field public f:Z

.field public g:Ljava/lang/Runnable;

.field public h:Z

.field public final i:Lhrk;

.field private final j:Ljava/util/List;


# direct methods
.method public constructor <init>(Landroid/support/v7/widget/RecyclerView;Lhrk;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhpc;->a:Landroid/support/v7/widget/RecyclerView;

    .line 5
    .line 6
    iput-object p2, p0, Lhpc;->i:Lhrk;

    .line 7
    .line 8
    const/4 p2, 0x1

    .line 9
    iput-boolean p2, p0, Lhpc;->b:Z

    .line 10
    .line 11
    iput-object p3, p0, Lhpc;->j:Ljava/util/List;

    .line 12
    .line 13
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getParent()Landroid/view/ViewParent;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    instance-of p2, p1, Landroid/view/View;

    .line 18
    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    check-cast p1, Landroid/view/View;

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    instance-of p2, p1, Landroid/view/View;

    .line 28
    .line 29
    if-eqz p2, :cond_0

    .line 30
    .line 31
    check-cast p1, Landroid/view/View;

    .line 32
    .line 33
    sget-object p2, Lhwk;->an:Lomh;

    .line 34
    .line 35
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    check-cast p2, Ljava/lang/Boolean;

    .line 40
    .line 41
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 42
    .line 43
    .line 44
    move-result p2

    .line 45
    if-eqz p2, :cond_0

    .line 46
    .line 47
    iput-object p1, p0, Lhpc;->d:Landroid/view/View;

    .line 48
    .line 49
    new-instance p2, Lhqs;

    .line 50
    .line 51
    invoke-direct {p2, p1}, Lhqs;-><init>(Landroid/view/View;)V

    .line 52
    .line 53
    .line 54
    iput-object p2, p0, Lhpc;->e:Lhqs;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    const/4 p1, 0x0

    .line 58
    iput-object p1, p0, Lhpc;->d:Landroid/view/View;

    .line 59
    .line 60
    iput-object p1, p0, Lhpc;->e:Lhqs;

    .line 61
    .line 62
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lhpc;->f:Z

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lhpc;->g:Ljava/lang/Runnable;

    .line 6
    .line 7
    iget-object p0, p0, Lhpc;->e:Lhqs;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lhqs;->b()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    iget-object v0, p0, Lhpc;->e:Lhqs;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 6
    .line 7
    const/16 v2, 0x21

    .line 8
    .line 9
    if-lt v1, v2, :cond_3

    .line 10
    .line 11
    iget-object v1, v0, Lhqs;->c:Lwmh;

    .line 12
    .line 13
    if-eqz v1, :cond_3

    .line 14
    .line 15
    iget v2, v0, Lhqs;->j:I

    .line 16
    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    iget v2, v0, Lhqs;->k:I

    .line 20
    .line 21
    if-nez v2, :cond_1

    .line 22
    .line 23
    :cond_0
    iget-object v2, v0, Lhqs;->h:Landroid/view/View;

    .line 24
    .line 25
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    iput v3, v0, Lhqs;->j:I

    .line 30
    .line 31
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    iput v2, v0, Lhqs;->k:I

    .line 36
    .line 37
    :cond_1
    invoke-virtual {v1}, Lwmh;->i()Z

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    if-eqz v2, :cond_2

    .line 42
    .line 43
    iget-object v0, v1, Lwmh;->k:Ljava/util/concurrent/atomic/AtomicReference;

    .line 44
    .line 45
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lwjm;

    .line 50
    .line 51
    sget-object v2, Lwjm;->d:Lwjm;

    .line 52
    .line 53
    if-eq v0, v2, :cond_4

    .line 54
    .line 55
    const/4 v0, 0x0

    .line 56
    invoke-virtual {v1, v2, v0}, Lwmh;->h(Lwjm;Z)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_2
    iget-object v1, v0, Lhqs;->d:Ljava/lang/Runnable;

    .line 61
    .line 62
    const/4 v2, 0x0

    .line 63
    iput-object v2, v0, Lhqs;->d:Ljava/lang/Runnable;

    .line 64
    .line 65
    iput-object v2, v0, Lhqs;->e:Ljava/lang/Runnable;

    .line 66
    .line 67
    iget-object v2, v0, Lhqs;->h:Landroid/view/View;

    .line 68
    .line 69
    iget-object v3, v0, Lhqs;->f:Ljava/lang/Runnable;

    .line 70
    .line 71
    invoke-virtual {v2, v3}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0}, Lhqs;->b()V

    .line 75
    .line 76
    .line 77
    if-eqz v1, :cond_4

    .line 78
    .line 79
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_3
    invoke-virtual {v0}, Lhqs;->c()V

    .line 84
    .line 85
    .line 86
    :cond_4
    :goto_0
    iget-object p0, p0, Lhpc;->d:Landroid/view/View;

    .line 87
    .line 88
    if-eqz p0, :cond_5

    .line 89
    .line 90
    const v0, 0x7f0b2a21

    .line 91
    .line 92
    .line 93
    invoke-virtual {p0, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    instance-of v0, v0, Landroid/graphics/drawable/Drawable;

    .line 98
    .line 99
    if-eqz v0, :cond_5

    .line 100
    .line 101
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    instance-of v1, v0, Landroid/graphics/drawable/LayerDrawable;

    .line 106
    .line 107
    if-eqz v1, :cond_5

    .line 108
    .line 109
    check-cast v0, Landroid/graphics/drawable/LayerDrawable;

    .line 110
    .line 111
    invoke-virtual {v0}, Landroid/graphics/drawable/LayerDrawable;->getNumberOfLayers()I

    .line 112
    .line 113
    .line 114
    move-result v1

    .line 115
    const/4 v2, 0x2

    .line 116
    if-ne v1, v2, :cond_5

    .line 117
    .line 118
    const/4 v1, 0x1

    .line 119
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    instance-of v1, v0, Lhpb;

    .line 124
    .line 125
    if-eqz v1, :cond_5

    .line 126
    .line 127
    check-cast v0, Lhpb;

    .line 128
    .line 129
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 130
    .line 131
    .line 132
    move-result-wide v1

    .line 133
    iput-wide v1, v0, Lhpb;->e:J

    .line 134
    .line 135
    invoke-virtual {v0}, Lhpb;->b()V

    .line 136
    .line 137
    .line 138
    new-instance v1, Lhnr;

    .line 139
    .line 140
    const/4 v2, 0x7

    .line 141
    invoke-direct {v1, p0, v2}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 142
    .line 143
    .line 144
    iput-object v1, v0, Lhpb;->f:Ljava/lang/Runnable;

    .line 145
    .line 146
    :cond_5
    return-void
.end method

.method public final c(Lhrj;Landroid/view/View;Ljava/lang/Runnable;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lhpc;->j:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_8

    .line 8
    .line 9
    iget-boolean v1, p0, Lhpc;->f:Z

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    new-instance v0, Lhpa;

    .line 14
    .line 15
    const/4 v5, 0x0

    .line 16
    move-object v1, p0

    .line 17
    move-object v2, p1

    .line 18
    move-object v3, p2

    .line 19
    move-object v4, p3

    .line 20
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iput-object v0, v1, Lhpc;->g:Ljava/lang/Runnable;

    .line 24
    .line 25
    goto :goto_4

    .line 26
    :cond_0
    move-object v1, p0

    .line 27
    move-object v2, p1

    .line 28
    move-object v3, p2

    .line 29
    move-object v4, p3

    .line 30
    const/4 p0, 0x1

    .line 31
    iput-boolean p0, v1, Lhpc;->h:Z

    .line 32
    .line 33
    const/4 p1, 0x0

    .line 34
    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    iget-object p3, v1, Lhpc;->a:Landroid/support/v7/widget/RecyclerView;

    .line 39
    .line 40
    invoke-static {p3, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 41
    .line 42
    .line 43
    instance-of p3, p2, Lhpq;

    .line 44
    .line 45
    const/16 v0, 0x8

    .line 46
    .line 47
    if-eqz p3, :cond_2

    .line 48
    .line 49
    invoke-virtual {v1}, Lhpc;->d()V

    .line 50
    .line 51
    .line 52
    invoke-static {v3, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 53
    .line 54
    .line 55
    iget-object p0, v1, Lhpc;->i:Lhrk;

    .line 56
    .line 57
    invoke-virtual {p0, v0}, Lhrk;->F(I)V

    .line 58
    .line 59
    .line 60
    iget-object p0, v2, Lhrj;->u:Lhxx;

    .line 61
    .line 62
    new-instance p1, Lhmm;

    .line 63
    .line 64
    const/4 p2, 0x5

    .line 65
    invoke-direct {p1, v1, v2, p2}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    invoke-interface {p0, p1}, Lhxx;->r(Ljava/lang/Runnable;)V

    .line 69
    .line 70
    .line 71
    iget-boolean p1, v2, Lhrj;->y:Z

    .line 72
    .line 73
    if-eqz p1, :cond_1

    .line 74
    .line 75
    invoke-interface {p0}, Lhxx;->m()V

    .line 76
    .line 77
    .line 78
    :cond_1
    invoke-interface {p0}, Lhxx;->w()V

    .line 79
    .line 80
    .line 81
    goto :goto_4

    .line 82
    :cond_2
    instance-of p3, p2, Lhqz;

    .line 83
    .line 84
    if-eqz p3, :cond_8

    .line 85
    .line 86
    check-cast p2, Lhqz;

    .line 87
    .line 88
    iget-object p2, p2, Lhqz;->a:Lhsm;

    .line 89
    .line 90
    sget-object p3, Lhsm;->b:Lhsm;

    .line 91
    .line 92
    sget-object v5, Lhsm;->a:Lhsm;

    .line 93
    .line 94
    if-eq p2, p3, :cond_3

    .line 95
    .line 96
    if-eq p2, v5, :cond_4

    .line 97
    .line 98
    invoke-virtual {v1}, Lhpc;->a()V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v1}, Lhpc;->d()V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_3
    iget-boolean p2, v2, Lhrj;->y:Z

    .line 106
    .line 107
    if-eqz p2, :cond_4

    .line 108
    .line 109
    move p2, p0

    .line 110
    goto :goto_1

    .line 111
    :cond_4
    :goto_0
    move p2, p1

    .line 112
    :goto_1
    if-eq p0, p2, :cond_5

    .line 113
    .line 114
    move p3, v0

    .line 115
    goto :goto_2

    .line 116
    :cond_5
    move p3, p1

    .line 117
    :goto_2
    invoke-static {v3, p3}, Lhpo;->d(Landroid/view/View;I)V

    .line 118
    .line 119
    .line 120
    iget-object p3, v1, Lhpc;->i:Lhrk;

    .line 121
    .line 122
    if-ne p0, p2, :cond_6

    .line 123
    .line 124
    move p1, v0

    .line 125
    :cond_6
    invoke-virtual {p3, p1}, Lhrk;->F(I)V

    .line 126
    .line 127
    .line 128
    if-eqz p2, :cond_7

    .line 129
    .line 130
    iget-object p0, v2, Lhrj;->u:Lhxx;

    .line 131
    .line 132
    invoke-interface {p0}, Lhxx;->t()V

    .line 133
    .line 134
    .line 135
    const/4 p0, 0x4

    .line 136
    invoke-virtual {v2, p0}, Lhrj;->I(I)V

    .line 137
    .line 138
    .line 139
    goto :goto_3

    .line 140
    :cond_7
    invoke-virtual {v1}, Lhpc;->b()V

    .line 141
    .line 142
    .line 143
    invoke-interface {v4}, Ljava/lang/Runnable;->run()V

    .line 144
    .line 145
    .line 146
    :goto_3
    iget-object p0, v2, Lhrj;->u:Lhxx;

    .line 147
    .line 148
    invoke-interface {p0}, Lhxx;->w()V

    .line 149
    .line 150
    .line 151
    :cond_8
    :goto_4
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lhpc;->b:Z

    .line 3
    .line 4
    return-void
.end method
