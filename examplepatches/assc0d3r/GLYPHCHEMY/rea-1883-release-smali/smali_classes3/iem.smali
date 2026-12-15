.class public Liem;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static a:Ljava/lang/Runnable;

.field public static final c:Laawz;


# instance fields
.field public final b:Landroid/content/Context;

.field public d:Laawz;

.field private final e:Lqia;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lzag;->a:Lzag;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liem;->c:Laawz;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    sput-object v0, Liem;->a:Ljava/lang/Runnable;

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lien;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lien;-><init>(Liem;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Liem;->e:Lqia;

    .line 10
    .line 11
    iput-object p1, p0, Liem;->b:Landroid/content/Context;

    .line 12
    .line 13
    return-void
.end method

.method public static c(Landroid/graphics/RectF;)Lzad;
    .locals 4

    .line 1
    sget-object v0, Lzad;->a:Lzad;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget v1, p0, Landroid/graphics/RectF;->left:F

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v2, Lzad;

    .line 15
    .line 16
    iget v3, v2, Lzad;->b:I

    .line 17
    .line 18
    or-int/lit8 v3, v3, 0x1

    .line 19
    .line 20
    iput v3, v2, Lzad;->b:I

    .line 21
    .line 22
    iput v1, v2, Lzad;->c:F

    .line 23
    .line 24
    iget v1, p0, Landroid/graphics/RectF;->top:F

    .line 25
    .line 26
    invoke-virtual {v0}, Laawz;->O()V

    .line 27
    .line 28
    .line 29
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 30
    .line 31
    check-cast v2, Lzad;

    .line 32
    .line 33
    iget v3, v2, Lzad;->b:I

    .line 34
    .line 35
    or-int/lit8 v3, v3, 0x2

    .line 36
    .line 37
    iput v3, v2, Lzad;->b:I

    .line 38
    .line 39
    iput v1, v2, Lzad;->d:F

    .line 40
    .line 41
    invoke-virtual {p0}, Landroid/graphics/RectF;->width()F

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    invoke-virtual {v0}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v2, Lzad;

    .line 51
    .line 52
    iget v3, v2, Lzad;->b:I

    .line 53
    .line 54
    or-int/lit8 v3, v3, 0x4

    .line 55
    .line 56
    iput v3, v2, Lzad;->b:I

    .line 57
    .line 58
    iput v1, v2, Lzad;->e:F

    .line 59
    .line 60
    invoke-virtual {p0}, Landroid/graphics/RectF;->height()F

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    invoke-virtual {v0}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v1, Lzad;

    .line 70
    .line 71
    iget v2, v1, Lzad;->b:I

    .line 72
    .line 73
    or-int/lit8 v2, v2, 0x8

    .line 74
    .line 75
    iput v2, v1, Lzad;->b:I

    .line 76
    .line 77
    iput p0, v1, Lzad;->f:F

    .line 78
    .line 79
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    check-cast p0, Lzad;

    .line 84
    .line 85
    return-object p0
.end method

.method public static d(Lmqn;)Lzaj;
    .locals 6

    .line 1
    sget-object v0, Lzaj;->a:Lzaj;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p0}, Lmqn;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lmqm;

    .line 22
    .line 23
    sget-object v2, Lzai;->a:Lzai;

    .line 24
    .line 25
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    iget v3, v1, Lmqm;->a:F

    .line 30
    .line 31
    float-to-int v3, v3

    .line 32
    invoke-virtual {v2}, Laawz;->O()V

    .line 33
    .line 34
    .line 35
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 36
    .line 37
    check-cast v4, Lzai;

    .line 38
    .line 39
    iget v5, v4, Lzai;->b:I

    .line 40
    .line 41
    or-int/lit8 v5, v5, 0x1

    .line 42
    .line 43
    iput v5, v4, Lzai;->b:I

    .line 44
    .line 45
    int-to-float v3, v3

    .line 46
    iput v3, v4, Lzai;->c:F

    .line 47
    .line 48
    iget v3, v1, Lmqm;->b:F

    .line 49
    .line 50
    float-to-int v3, v3

    .line 51
    invoke-virtual {v2}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v4, Lzai;

    .line 57
    .line 58
    iget v5, v4, Lzai;->b:I

    .line 59
    .line 60
    or-int/lit8 v5, v5, 0x2

    .line 61
    .line 62
    iput v5, v4, Lzai;->b:I

    .line 63
    .line 64
    int-to-float v3, v3

    .line 65
    iput v3, v4, Lzai;->d:F

    .line 66
    .line 67
    iget-wide v3, v1, Lmqm;->c:J

    .line 68
    .line 69
    invoke-virtual {v2}, Laawz;->O()V

    .line 70
    .line 71
    .line 72
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v1, Lzai;

    .line 75
    .line 76
    iget v5, v1, Lzai;->b:I

    .line 77
    .line 78
    or-int/lit8 v5, v5, 0x4

    .line 79
    .line 80
    iput v5, v1, Lzai;->b:I

    .line 81
    .line 82
    iput-wide v3, v1, Lzai;->e:J

    .line 83
    .line 84
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    check-cast v1, Lzai;

    .line 89
    .line 90
    invoke-virtual {v0}, Laawz;->O()V

    .line 91
    .line 92
    .line 93
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 94
    .line 95
    check-cast v2, Lzaj;

    .line 96
    .line 97
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    iget-object v3, v2, Lzaj;->b:Laaxu;

    .line 101
    .line 102
    invoke-interface {v3}, Laaxu;->c()Z

    .line 103
    .line 104
    .line 105
    move-result v4

    .line 106
    if-nez v4, :cond_0

    .line 107
    .line 108
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    iput-object v3, v2, Lzaj;->b:Laaxu;

    .line 113
    .line 114
    :cond_0
    iget-object v2, v2, Lzaj;->b:Laaxu;

    .line 115
    .line 116
    invoke-interface {v2, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_1
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    check-cast p0, Lzaj;

    .line 125
    .line 126
    return-object p0
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e()V
    .locals 5

    .line 1
    iget-object v0, p0, Liem;->d:Laawz;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    sget-object v2, Liem;->c:Laawz;

    .line 7
    .line 8
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lzah;

    .line 13
    .line 14
    invoke-virtual {v2}, Laawz;->O()V

    .line 15
    .line 16
    .line 17
    iget-object v2, v2, Laawz;->b:Laaxe;

    .line 18
    .line 19
    check-cast v2, Lzag;

    .line 20
    .line 21
    sget-object v3, Lzag;->a:Lzag;

    .line 22
    .line 23
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    iget-object v3, v2, Lzag;->b:Laaxu;

    .line 27
    .line 28
    invoke-interface {v3}, Laaxu;->c()Z

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    if-nez v4, :cond_0

    .line 33
    .line 34
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    iput-object v3, v2, Lzag;->b:Laaxu;

    .line 39
    .line 40
    :cond_0
    iget-object v2, v2, Lzag;->b:Laaxu;

    .line 41
    .line 42
    invoke-interface {v2, v0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    iput-object v1, p0, Liem;->d:Laawz;

    .line 46
    .line 47
    :cond_1
    sput-object v1, Liem;->a:Ljava/lang/Runnable;

    .line 48
    .line 49
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Liem;->e:Lqia;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lien;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method
