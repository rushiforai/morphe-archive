.class public final Lfeg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/Runnable;

.field public final b:Lbwc;

.field public final c:Lbwc;

.field public d:Landroid/view/VelocityTracker;

.field public final e:[Lbvz;

.field public f:Z

.field private final g:Lbwd;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lfef;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lfef;-><init>(Lfeg;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfeg;->g:Lbwd;

    .line 10
    .line 11
    new-instance v0, Lbwc;

    .line 12
    .line 13
    invoke-direct {v0}, Lbwc;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lfeg;->b:Lbwc;

    .line 17
    .line 18
    new-instance v0, Lbwc;

    .line 19
    .line 20
    invoke-direct {v0}, Lbwc;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lfeg;->c:Lbwc;

    .line 24
    .line 25
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    iput-object v0, p0, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 30
    .line 31
    const/4 v0, 0x2

    .line 32
    new-array v0, v0, [Lbvz;

    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    const/4 v2, 0x0

    .line 36
    aput-object v2, v0, v1

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    aput-object v2, v0, v1

    .line 40
    .line 41
    iput-object v0, p0, Lfeg;->e:[Lbvz;

    .line 42
    .line 43
    return-void
.end method

.method private final d(Lbwc;IFIII)V
    .locals 9

    .line 1
    int-to-float v0, p2

    .line 2
    iput v0, p1, Lbwc;->a:F

    .line 3
    .line 4
    iget-object v1, p0, Lfeg;->e:[Lbvz;

    .line 5
    .line 6
    aget-object v2, v1, p6

    .line 7
    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    invoke-virtual {v2}, Lbvz;->d()V

    .line 11
    .line 12
    .line 13
    :cond_0
    if-lt p2, p4, :cond_1

    .line 14
    .line 15
    if-ge p2, p5, :cond_1

    .line 16
    .line 17
    new-instance p2, Lbwa;

    .line 18
    .line 19
    invoke-direct {p2, p1}, Lbwa;-><init>(Lbwc;)V

    .line 20
    .line 21
    .line 22
    iget-object v2, p0, Lfeg;->g:Lbwd;

    .line 23
    .line 24
    invoke-virtual {p2, v2}, Lbvz;->h(Lbwd;)V

    .line 25
    .line 26
    .line 27
    const v2, 0x3ff33333    # 1.9f

    .line 28
    .line 29
    .line 30
    invoke-virtual {p2, v2}, Lbwa;->p(F)V

    .line 31
    .line 32
    .line 33
    iput p3, p2, Lbvz;->l:F

    .line 34
    .line 35
    invoke-virtual {p2, v0}, Lbvz;->o(F)V

    .line 36
    .line 37
    .line 38
    int-to-float p3, p4

    .line 39
    iput p3, p2, Lbvz;->s:F

    .line 40
    .line 41
    int-to-float p3, p5

    .line 42
    iput p3, p2, Lbvz;->r:F

    .line 43
    .line 44
    new-instance v2, Lfee;

    .line 45
    .line 46
    move-object v3, p0

    .line 47
    move-object v5, p1

    .line 48
    move v6, p4

    .line 49
    move v7, p5

    .line 50
    move v4, p6

    .line 51
    invoke-direct/range {v2 .. v7}, Lfee;-><init>(Lfeg;ILbwc;II)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p2, v2}, Lbvz;->l(Lbvw;)V

    .line 55
    .line 56
    .line 57
    aput-object p2, v1, v4

    .line 58
    .line 59
    invoke-virtual {p2}, Lbvz;->j()V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    move-object v2, p0

    .line 64
    move-object v3, p1

    .line 65
    move v4, p2

    .line 66
    move v5, p3

    .line 67
    move v6, p4

    .line 68
    move v7, p5

    .line 69
    move v8, p6

    .line 70
    invoke-virtual/range {v2 .. v8}, Lfeg;->c(Lbwc;IFIII)V

    .line 71
    .line 72
    .line 73
    :goto_0
    return-void
.end method


# virtual methods
.method final a()V
    .locals 2

    .line 1
    iget-object p0, p0, Lfeg;->e:[Lbvz;

    .line 2
    .line 3
    array-length v0, p0

    .line 4
    const/4 v0, 0x0

    .line 5
    :goto_0
    const/4 v1, 0x2

    .line 6
    if-ge v0, v1, :cond_1

    .line 7
    .line 8
    aget-object v1, p0, v0

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {v1}, Lbvz;->d()V

    .line 13
    .line 14
    .line 15
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    return-void
.end method

.method public final b(IIFFIIII)V
    .locals 7

    .line 1
    iget-object v1, p0, Lfeg;->b:Lbwc;

    .line 2
    .line 3
    const/4 v6, 0x0

    .line 4
    move-object v0, p0

    .line 5
    move v2, p1

    .line 6
    move v3, p3

    .line 7
    move v4, p5

    .line 8
    move v5, p6

    .line 9
    invoke-direct/range {v0 .. v6}, Lfeg;->d(Lbwc;IFIII)V

    .line 10
    .line 11
    .line 12
    iget-object p1, p0, Lfeg;->c:Lbwc;

    .line 13
    .line 14
    const/4 p6, 0x1

    .line 15
    move p3, p4

    .line 16
    move p4, p7

    .line 17
    move p5, p8

    .line 18
    invoke-direct/range {p0 .. p6}, Lfeg;->d(Lbwc;IFIII)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final c(Lbwc;IFIII)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpl-float v1, p3, v0

    .line 3
    .line 4
    if-nez v1, :cond_0

    .line 5
    .line 6
    if-lt p2, p4, :cond_0

    .line 7
    .line 8
    if-gt p2, p5, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lfeg;->e:[Lbvz;

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    aput-object p1, p0, p6

    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_0
    if-lt p2, p4, :cond_1

    .line 17
    .line 18
    if-gt p2, p5, :cond_2

    .line 19
    .line 20
    cmpg-float v0, p3, v0

    .line 21
    .line 22
    if-gez v0, :cond_2

    .line 23
    .line 24
    :cond_1
    int-to-float p4, p4

    .line 25
    goto :goto_0

    .line 26
    :cond_2
    int-to-float p4, p5

    .line 27
    :goto_0
    new-instance p5, Lbwe;

    .line 28
    .line 29
    invoke-direct {p5, p1}, Lbwe;-><init>(Lbwc;)V

    .line 30
    .line 31
    .line 32
    new-instance p1, Lbwf;

    .line 33
    .line 34
    invoke-direct {p1, p4}, Lbwf;-><init>(F)V

    .line 35
    .line 36
    .line 37
    const/high16 p4, 0x3f800000    # 1.0f

    .line 38
    .line 39
    invoke-virtual {p1, p4}, Lbwf;->c(F)V

    .line 40
    .line 41
    .line 42
    const/high16 p4, 0x442f0000    # 700.0f

    .line 43
    .line 44
    invoke-virtual {p1, p4}, Lbwf;->e(F)V

    .line 45
    .line 46
    .line 47
    iput-object p1, p5, Lbwe;->t:Lbwf;

    .line 48
    .line 49
    iget-object p1, p0, Lfeg;->g:Lbwd;

    .line 50
    .line 51
    invoke-virtual {p5, p1}, Lbvz;->h(Lbwd;)V

    .line 52
    .line 53
    .line 54
    int-to-float p1, p2

    .line 55
    invoke-virtual {p5, p1}, Lbvz;->o(F)V

    .line 56
    .line 57
    .line 58
    iput p3, p5, Lbvz;->l:F

    .line 59
    .line 60
    const/high16 p1, -0x31000000

    .line 61
    .line 62
    iput p1, p5, Lbvz;->s:F

    .line 63
    .line 64
    const/high16 p1, 0x4f000000

    .line 65
    .line 66
    iput p1, p5, Lbvz;->r:F

    .line 67
    .line 68
    iget-object p0, p0, Lfeg;->e:[Lbvz;

    .line 69
    .line 70
    aput-object p5, p0, p6

    .line 71
    .line 72
    invoke-virtual {p5}, Lbvz;->j()V

    .line 73
    .line 74
    .line 75
    :goto_1
    return-void
.end method
