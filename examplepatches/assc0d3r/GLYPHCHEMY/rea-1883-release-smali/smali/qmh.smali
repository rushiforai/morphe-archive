.class public final Lqmh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/CopyOnWriteArrayList;

.field public final b:Ljava/util/concurrent/CopyOnWriteArrayList;

.field public c:Z

.field private final d:Lbmv;

.field private final e:Landroid/content/Context;

.field private final f:Lqmg;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqmg;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbmw;

    .line 5
    .line 6
    const/4 v1, 0x5

    .line 7
    invoke-direct {v0, v1}, Lbmw;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lqmh;->d:Lbmv;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 13
    .line 14
    invoke-direct {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 18
    .line 19
    new-instance v0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lqmh;->b:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 25
    .line 26
    iput-object p1, p0, Lqmh;->e:Landroid/content/Context;

    .line 27
    .line 28
    iput-object p2, p0, Lqmh;->f:Lqmg;

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final a(I)Lqmf;
    .locals 2

    .line 1
    iget-object p0, p0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lqmf;

    .line 18
    .line 19
    iget v1, v0, Lqmf;->b:I

    .line 20
    .line 21
    if-eq v1, p1, :cond_1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v0, 0x0

    .line 25
    :cond_1
    return-object v0
.end method

.method public final b(Landroid/view/MotionEvent;I)Lqmf;
    .locals 4

    .line 1
    iget-object v0, p0, Lqmh;->d:Lbmv;

    .line 2
    .line 3
    invoke-interface {v0}, Lbmv;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lqmf;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lqmh;->e:Landroid/content/Context;

    .line 12
    .line 13
    iget-object v1, p0, Lqmh;->f:Lqmg;

    .line 14
    .line 15
    new-instance v2, Lqmf;

    .line 16
    .line 17
    invoke-direct {v2, v0, v1}, Lqmf;-><init>(Landroid/content/Context;Lqmg;)V

    .line 18
    .line 19
    .line 20
    move-object v0, v2

    .line 21
    :cond_0
    iget-boolean v1, p0, Lqmh;->c:Z

    .line 22
    .line 23
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    iput v2, v0, Lqmf;->b:I

    .line 28
    .line 29
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getX(I)F

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    iput v2, v0, Lqmf;->c:F

    .line 34
    .line 35
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getY(I)F

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    iput v2, v0, Lqmf;->d:F

    .line 40
    .line 41
    iget v3, v0, Lqmf;->c:F

    .line 42
    .line 43
    iput v3, v0, Lqmf;->e:F

    .line 44
    .line 45
    iput v2, v0, Lqmf;->f:F

    .line 46
    .line 47
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getPressure(I)F

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    iput v2, v0, Lqmf;->g:F

    .line 52
    .line 53
    invoke-static {p1}, Lqmf;->R(Landroid/view/MotionEvent;)F

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    iput v2, v0, Lqmf;->h:F

    .line 58
    .line 59
    invoke-static {p1}, Lqmf;->S(Landroid/view/MotionEvent;)F

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    iput v2, v0, Lqmf;->i:F

    .line 64
    .line 65
    invoke-virtual {v0}, Lqmf;->h()Lmrd;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    invoke-interface {v2}, Lmrd;->v()Z

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    iput-boolean v2, v0, Lqmf;->u:Z

    .line 74
    .line 75
    iget-object v2, v0, Lqmf;->F:Lqlp;

    .line 76
    .line 77
    invoke-virtual {v2}, Lqlp;->b()V

    .line 78
    .line 79
    .line 80
    const-wide/16 v2, 0x3c

    .line 81
    .line 82
    iput-wide v2, v0, Lqmf;->v:J

    .line 83
    .line 84
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 85
    .line 86
    .line 87
    move-result-wide v2

    .line 88
    iput-wide v2, v0, Lqmf;->y:J

    .line 89
    .line 90
    if-eqz v1, :cond_1

    .line 91
    .line 92
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 93
    .line 94
    .line 95
    move-result-wide v1

    .line 96
    iput-wide v1, v0, Lqmf;->x:J

    .line 97
    .line 98
    new-instance v1, Ljava/util/ArrayList;

    .line 99
    .line 100
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 101
    .line 102
    .line 103
    iput-object v1, v0, Lqmf;->w:Ljava/util/ArrayList;

    .line 104
    .line 105
    iget-object v1, v0, Lqmf;->w:Ljava/util/ArrayList;

    .line 106
    .line 107
    iget-wide v2, v0, Lqmf;->x:J

    .line 108
    .line 109
    invoke-static {p1, p2, v2, v3}, Lqgm;->a(Landroid/view/MotionEvent;IJ)Lqgm;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-virtual {v1, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_1
    const/4 p1, 0x0

    .line 118
    iput-object p1, v0, Lqmf;->w:Ljava/util/ArrayList;

    .line 119
    .line 120
    :goto_0
    iget-object p0, p0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 121
    .line 122
    invoke-virtual {p0, v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    return-object v0
.end method

.method public final c(Lqmf;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqmh;->b:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Lqmf;->close()V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lqmh;->d:Lbmv;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Lbmv;->b(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 4

    .line 1
    iget-object p0, p0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lqmf;

    .line 18
    .line 19
    const-wide/16 v1, 0x0

    .line 20
    .line 21
    const/high16 v3, -0x80000000

    .line 22
    .line 23
    invoke-virtual {v0, v1, v2, v3}, Lqmf;->C(JI)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-void
.end method
