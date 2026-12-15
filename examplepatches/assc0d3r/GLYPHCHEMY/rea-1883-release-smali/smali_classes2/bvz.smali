.class public abstract Lbvz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvd;


# static fields
.field public static final a:Lbvy;

.field public static final b:Lbvy;

.field public static final c:Lbvy;

.field public static final d:Lbvy;

.field public static final e:Lbvy;

.field public static final f:Lbvy;

.field public static final g:Lbvy;

.field public static final h:Lbvy;

.field public static final i:Lbvy;

.field public static final j:Lbvy;

.field public static final k:Lbvy;


# instance fields
.field public l:F

.field m:F

.field n:Z

.field final o:Ljava/lang/Object;

.field final p:Lbwb;

.field public q:Z

.field public r:F

.field public s:F

.field private t:J

.field private u:F

.field private final v:Ljava/util/ArrayList;

.field private final w:Ljava/util/ArrayList;

.field private x:Lbvi;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lbvn;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lbvz;->a:Lbvy;

    .line 7
    .line 8
    new-instance v0, Lbvo;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lbvz;->b:Lbvy;

    .line 14
    .line 15
    new-instance v0, Lbvp;

    .line 16
    .line 17
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    sput-object v0, Lbvz;->c:Lbvy;

    .line 21
    .line 22
    new-instance v0, Lbvq;

    .line 23
    .line 24
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lbvz;->d:Lbvy;

    .line 28
    .line 29
    new-instance v0, Lbvr;

    .line 30
    .line 31
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    sput-object v0, Lbvz;->e:Lbvy;

    .line 35
    .line 36
    new-instance v0, Lbvs;

    .line 37
    .line 38
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    sput-object v0, Lbvz;->f:Lbvy;

    .line 42
    .line 43
    new-instance v0, Lbvt;

    .line 44
    .line 45
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lbvz;->g:Lbvy;

    .line 49
    .line 50
    new-instance v0, Lbvu;

    .line 51
    .line 52
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 53
    .line 54
    .line 55
    sput-object v0, Lbvz;->h:Lbvy;

    .line 56
    .line 57
    new-instance v0, Lbvj;

    .line 58
    .line 59
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 60
    .line 61
    .line 62
    sput-object v0, Lbvz;->i:Lbvy;

    .line 63
    .line 64
    new-instance v0, Lbvk;

    .line 65
    .line 66
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 67
    .line 68
    .line 69
    sput-object v0, Lbvz;->j:Lbvy;

    .line 70
    .line 71
    new-instance v0, Lbvl;

    .line 72
    .line 73
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 74
    .line 75
    .line 76
    sput-object v0, Lbvz;->k:Lbvy;

    .line 77
    .line 78
    return-void
.end method

.method public constructor <init>(Lbwc;)V
    .locals 2

    .line 84
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput v0, p0, Lbvz;->l:F

    const v0, 0x7f7fffff    # Float.MAX_VALUE

    iput v0, p0, Lbvz;->m:F

    const/4 v1, 0x0

    iput-boolean v1, p0, Lbvz;->n:Z

    iput-boolean v1, p0, Lbvz;->q:Z

    iput v0, p0, Lbvz;->r:F

    const v0, -0x800001

    iput v0, p0, Lbvz;->s:F

    const-wide/16 v0, 0x0

    iput-wide v0, p0, Lbvz;->t:J

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbvz;->v:Ljava/util/ArrayList;

    new-instance v0, Ljava/util/ArrayList;

    .line 85
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbvz;->w:Ljava/util/ArrayList;

    const/4 v0, 0x0

    iput-object v0, p0, Lbvz;->o:Ljava/lang/Object;

    new-instance v0, Lbvm;

    invoke-direct {v0, p1}, Lbvm;-><init>(Lbwc;)V

    iput-object v0, p0, Lbvz;->p:Lbwb;

    const/high16 p1, 0x3f800000    # 1.0f

    iput p1, p0, Lbvz;->u:F

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Lbwb;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lbvz;->l:F

    .line 6
    .line 7
    const v0, 0x7f7fffff    # Float.MAX_VALUE

    .line 8
    .line 9
    .line 10
    iput v0, p0, Lbvz;->m:F

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    iput-boolean v1, p0, Lbvz;->n:Z

    .line 14
    .line 15
    iput-boolean v1, p0, Lbvz;->q:Z

    .line 16
    .line 17
    iput v0, p0, Lbvz;->r:F

    .line 18
    .line 19
    const v0, -0x800001

    .line 20
    .line 21
    .line 22
    iput v0, p0, Lbvz;->s:F

    .line 23
    .line 24
    const-wide/16 v0, 0x0

    .line 25
    .line 26
    iput-wide v0, p0, Lbvz;->t:J

    .line 27
    .line 28
    new-instance v0, Ljava/util/ArrayList;

    .line 29
    .line 30
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Lbvz;->v:Ljava/util/ArrayList;

    .line 34
    .line 35
    new-instance v0, Ljava/util/ArrayList;

    .line 36
    .line 37
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 38
    .line 39
    .line 40
    iput-object v0, p0, Lbvz;->w:Ljava/util/ArrayList;

    .line 41
    .line 42
    iput-object p1, p0, Lbvz;->o:Ljava/lang/Object;

    .line 43
    .line 44
    iput-object p2, p0, Lbvz;->p:Lbwb;

    .line 45
    .line 46
    sget-object p1, Lbvz;->f:Lbvy;

    .line 47
    .line 48
    const v0, 0x3dcccccd    # 0.1f

    .line 49
    .line 50
    .line 51
    if-eq p2, p1, :cond_1

    .line 52
    .line 53
    sget-object p1, Lbvz;->g:Lbvy;

    .line 54
    .line 55
    if-eq p2, p1, :cond_1

    .line 56
    .line 57
    sget-object p1, Lbvz;->h:Lbvy;

    .line 58
    .line 59
    if-eq p2, p1, :cond_1

    .line 60
    .line 61
    sget-object p1, Lbvz;->i:Lbvy;

    .line 62
    .line 63
    if-ne p2, p1, :cond_0

    .line 64
    .line 65
    const/high16 v0, 0x3b800000    # 0.00390625f

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    sget-object p1, Lbvz;->d:Lbvy;

    .line 69
    .line 70
    const v0, 0x3b03126f    # 0.002f

    .line 71
    .line 72
    .line 73
    if-eq p2, p1, :cond_1

    .line 74
    .line 75
    sget-object p1, Lbvz;->e:Lbvy;

    .line 76
    .line 77
    if-eq p2, p1, :cond_1

    .line 78
    .line 79
    const/high16 v0, 0x3f800000    # 1.0f

    .line 80
    .line 81
    :cond_1
    :goto_0
    iput v0, p0, Lbvz;->u:F

    .line 82
    .line 83
    return-void
.end method

.method private final p(Z)V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lbvz;->q:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lbvz;->c()Lbvi;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    iget-object v2, v1, Lbvi;->b:Lbar;

    .line 9
    .line 10
    invoke-virtual {v2, p0}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    iget-object v2, v1, Lbvi;->c:Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-virtual {v2, p0}, Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-ltz v3, :cond_0

    .line 20
    .line 21
    const/4 v4, 0x0

    .line 22
    invoke-virtual {v2, v3, v4}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    iput-boolean v2, v1, Lbvi;->f:Z

    .line 27
    .line 28
    :cond_0
    const-wide/16 v1, 0x0

    .line 29
    .line 30
    iput-wide v1, p0, Lbvz;->t:J

    .line 31
    .line 32
    iput-boolean v0, p0, Lbvz;->n:Z

    .line 33
    .line 34
    :goto_0
    iget-object v1, p0, Lbvz;->v:Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-ge v0, v2, :cond_2

    .line 41
    .line 42
    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    if-eqz v2, :cond_1

    .line 47
    .line 48
    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    check-cast v1, Lbvw;

    .line 53
    .line 54
    iget v2, p0, Lbvz;->m:F

    .line 55
    .line 56
    iget v3, p0, Lbvz;->l:F

    .line 57
    .line 58
    invoke-interface {v1, p0, p1, v2, v3}, Lbvw;->a(Lbvz;ZFF)V

    .line 59
    .line 60
    .line 61
    :cond_1
    add-int/lit8 v0, v0, 0x1

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    invoke-static {v1}, Lbvz;->r(Ljava/util/ArrayList;)V

    .line 65
    .line 66
    .line 67
    return-void
.end method

.method private static q(Ljava/util/ArrayList;Ljava/lang/Object;)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-ltz p1, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, p1, v0}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private static r(Ljava/util/ArrayList;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    :goto_0
    if-ltz v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    :cond_0
    add-int/lit8 v0, v0, -0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(J)V
    .locals 5

    .line 1
    iget-wide v0, p0, Lbvz;->t:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v4, v0, v2

    .line 6
    .line 7
    if-nez v4, :cond_0

    .line 8
    .line 9
    iput-wide p1, p0, Lbvz;->t:J

    .line 10
    .line 11
    iget p1, p0, Lbvz;->m:F

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lbvz;->g(F)V

    .line 14
    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    sub-long v0, p1, v0

    .line 18
    .line 19
    iput-wide p1, p0, Lbvz;->t:J

    .line 20
    .line 21
    cmp-long p1, v0, v2

    .line 22
    .line 23
    if-ltz p1, :cond_1

    .line 24
    .line 25
    move-wide v2, v0

    .line 26
    :cond_1
    invoke-virtual {p0}, Lbvz;->c()Lbvi;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    iget p1, p1, Lbvi;->g:F

    .line 31
    .line 32
    const/4 p2, 0x0

    .line 33
    cmpl-float p2, p1, p2

    .line 34
    .line 35
    if-nez p2, :cond_2

    .line 36
    .line 37
    const-wide/32 p1, 0x7fffffff

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_2
    long-to-float p2, v2

    .line 42
    div-float/2addr p2, p1

    .line 43
    float-to-long p1, p2

    .line 44
    :goto_0
    invoke-virtual {p0, p1, p2}, Lbvz;->k(J)Z

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    iget p2, p0, Lbvz;->m:F

    .line 49
    .line 50
    iget v0, p0, Lbvz;->r:F

    .line 51
    .line 52
    invoke-static {p2, v0}, Ljava/lang/Math;->min(FF)F

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    iput p2, p0, Lbvz;->m:F

    .line 57
    .line 58
    iget v0, p0, Lbvz;->s:F

    .line 59
    .line 60
    invoke-static {p2, v0}, Ljava/lang/Math;->max(FF)F

    .line 61
    .line 62
    .line 63
    move-result p2

    .line 64
    iput p2, p0, Lbvz;->m:F

    .line 65
    .line 66
    invoke-virtual {p0, p2}, Lbvz;->g(F)V

    .line 67
    .line 68
    .line 69
    if-eqz p1, :cond_3

    .line 70
    .line 71
    const/4 p1, 0x0

    .line 72
    invoke-direct {p0, p1}, Lbvz;->p(Z)V

    .line 73
    .line 74
    .line 75
    :cond_3
    :goto_1
    return-void
.end method

.method final b()F
    .locals 1

    .line 1
    iget p0, p0, Lbvz;->u:F

    .line 2
    .line 3
    const/high16 v0, 0x3f400000    # 0.75f

    .line 4
    .line 5
    mul-float/2addr p0, v0

    .line 6
    return p0
.end method

.method public final c()Lbvi;
    .locals 2

    .line 1
    iget-object p0, p0, Lbvz;->x:Lbvi;

    .line 2
    .line 3
    if-nez p0, :cond_1

    .line 4
    .line 5
    sget-object p0, Lbvi;->a:Ljava/lang/ThreadLocal;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lbvi;

    .line 14
    .line 15
    new-instance v1, Lbvh;

    .line 16
    .line 17
    invoke-direct {v1}, Lbvh;-><init>()V

    .line 18
    .line 19
    .line 20
    invoke-direct {v0, v1}, Lbvi;-><init>(Lbwd;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, v0}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    invoke-virtual {p0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lbvi;

    .line 31
    .line 32
    :cond_1
    return-object p0
.end method

.method public d()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lbvz;->c()Lbvi;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lbvi;->a()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-boolean v0, p0, Lbvz;->q:Z

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    invoke-direct {p0, v0}, Lbvz;->p(Z)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void

    .line 20
    :cond_1
    new-instance p0, Landroid/util/AndroidRuntimeException;

    .line 21
    .line 22
    const-string v0, "Animations may only be canceled from the same thread as the animation handler"

    .line 23
    .line 24
    invoke-direct {p0, v0}, Landroid/util/AndroidRuntimeException;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw p0
.end method

.method public final e(Lbvw;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbvz;->v:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lbvz;->q(Ljava/util/ArrayList;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Lbvx;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbvz;->w:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lbvz;->q(Ljava/util/ArrayList;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final g(F)V
    .locals 2

    .line 1
    iget-object v0, p0, Lbvz;->p:Lbwb;

    .line 2
    .line 3
    iget-object v1, p0, Lbvz;->o:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-virtual {v0, v1, p1}, Lbwb;->b(Ljava/lang/Object;F)V

    .line 6
    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    :goto_0
    iget-object v0, p0, Lbvz;->w:Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-ge p1, v1, :cond_1

    .line 16
    .line 17
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lbvx;

    .line 28
    .line 29
    iget v1, p0, Lbvz;->m:F

    .line 30
    .line 31
    invoke-interface {v0, p0, v1}, Lbvx;->b(Lbvz;F)V

    .line 32
    .line 33
    .line 34
    :cond_0
    add-int/lit8 p1, p1, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    invoke-static {v0}, Lbvz;->r(Ljava/util/ArrayList;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final h(Lbwd;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lbvz;->x:Lbvi;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Lbvi;->e:Lbwd;

    .line 6
    .line 7
    if-eq v0, p1, :cond_1

    .line 8
    .line 9
    :cond_0
    iget-boolean v0, p0, Lbvz;->q:Z

    .line 10
    .line 11
    if-nez v0, :cond_2

    .line 12
    .line 13
    new-instance v0, Lbvi;

    .line 14
    .line 15
    invoke-direct {v0, p1}, Lbvi;-><init>(Lbwd;)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lbvz;->x:Lbvi;

    .line 19
    .line 20
    :cond_1
    return-void

    .line 21
    :cond_2
    new-instance p0, Landroid/util/AndroidRuntimeException;

    .line 22
    .line 23
    const-string p1, "Animations are still running and the animationhandler should not be set at this timming"

    .line 24
    .line 25
    invoke-direct {p0, p1}, Landroid/util/AndroidRuntimeException;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method public abstract i(F)V
.end method

.method public j()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lbvz;->c()Lbvi;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lbvi;->a()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_5

    .line 10
    .line 11
    iget-boolean v0, p0, Lbvz;->q:Z

    .line 12
    .line 13
    if-nez v0, :cond_4

    .line 14
    .line 15
    if-nez v0, :cond_4

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    iput-boolean v0, p0, Lbvz;->q:Z

    .line 19
    .line 20
    iget-boolean v0, p0, Lbvz;->n:Z

    .line 21
    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    iget-object v0, p0, Lbvz;->p:Lbwb;

    .line 25
    .line 26
    iget-object v1, p0, Lbvz;->o:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lbwb;->a(Ljava/lang/Object;)F

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    iput v0, p0, Lbvz;->m:F

    .line 33
    .line 34
    :cond_0
    iget v0, p0, Lbvz;->m:F

    .line 35
    .line 36
    iget v1, p0, Lbvz;->r:F

    .line 37
    .line 38
    cmpl-float v1, v0, v1

    .line 39
    .line 40
    if-gtz v1, :cond_3

    .line 41
    .line 42
    iget v1, p0, Lbvz;->s:F

    .line 43
    .line 44
    cmpg-float v0, v0, v1

    .line 45
    .line 46
    if-ltz v0, :cond_3

    .line 47
    .line 48
    invoke-virtual {p0}, Lbvz;->c()Lbvi;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    iget-object v1, v0, Lbvi;->c:Ljava/util/ArrayList;

    .line 53
    .line 54
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-nez v2, :cond_2

    .line 59
    .line 60
    iget-object v2, v0, Lbvi;->e:Lbwd;

    .line 61
    .line 62
    iget-object v3, v0, Lbvi;->d:Ljava/lang/Runnable;

    .line 63
    .line 64
    invoke-interface {v2, v3}, Lbwd;->a(Ljava/lang/Runnable;)V

    .line 65
    .line 66
    .line 67
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 68
    .line 69
    const/16 v3, 0x21

    .line 70
    .line 71
    if-lt v2, v3, :cond_2

    .line 72
    .line 73
    invoke-static {}, Lan$$ExternalSyntheticApiModelOutline0;->m()F

    .line 74
    .line 75
    .line 76
    move-result v2

    .line 77
    iput v2, v0, Lbvi;->g:F

    .line 78
    .line 79
    iget-object v2, v0, Lbvi;->h:Lbvf;

    .line 80
    .line 81
    if-nez v2, :cond_1

    .line 82
    .line 83
    new-instance v2, Lbvf;

    .line 84
    .line 85
    invoke-direct {v2, v0}, Lbvf;-><init>(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    iput-object v2, v0, Lbvi;->h:Lbvf;

    .line 89
    .line 90
    :cond_1
    iget-object v0, v0, Lbvi;->h:Lbvf;

    .line 91
    .line 92
    iget-object v2, v0, Lbvf;->a:Ljava/lang/Object;

    .line 93
    .line 94
    if-nez v2, :cond_2

    .line 95
    .line 96
    new-instance v2, Lbve;

    .line 97
    .line 98
    invoke-direct {v2, v0}, Lbve;-><init>(Lbvf;)V

    .line 99
    .line 100
    .line 101
    iput-object v2, v0, Lbvf;->a:Ljava/lang/Object;

    .line 102
    .line 103
    iget-object v0, v0, Lbvf;->a:Ljava/lang/Object;

    .line 104
    .line 105
    invoke-static {v0}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/animation/ValueAnimator$DurationScaleChangeListener;)Z

    .line 106
    .line 107
    .line 108
    :cond_2
    invoke-virtual {v1, p0}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    if-nez v0, :cond_4

    .line 113
    .line 114
    invoke-virtual {v1, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 119
    .line 120
    const-string v0, "Starting value need to be in between min value and max value"

    .line 121
    .line 122
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    throw p0

    .line 126
    :cond_4
    :goto_0
    return-void

    .line 127
    :cond_5
    new-instance p0, Landroid/util/AndroidRuntimeException;

    .line 128
    .line 129
    const-string v0, "Animations may only be started on the same thread as the animation handler"

    .line 130
    .line 131
    invoke-direct {p0, v0}, Landroid/util/AndroidRuntimeException;-><init>(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    throw p0
.end method

.method public abstract k(J)Z
.end method

.method public final l(Lbvw;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lbvz;->v:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final m(Lbvx;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lbvz;->q:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lbvz;->w:Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void

    .line 17
    :cond_1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 18
    .line 19
    const-string p1, "Error: Update listeners must be added beforethe animation."

    .line 20
    .line 21
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final n(F)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpg-float v0, p1, v0

    .line 3
    .line 4
    if-lez v0, :cond_0

    .line 5
    .line 6
    iput p1, p0, Lbvz;->u:F

    .line 7
    .line 8
    const/high16 v0, 0x3f400000    # 0.75f

    .line 9
    .line 10
    mul-float/2addr p1, v0

    .line 11
    invoke-virtual {p0, p1}, Lbvz;->i(F)V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 16
    .line 17
    const-string p1, "Minimum visible change must be positive."

    .line 18
    .line 19
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0
.end method

.method public final o(F)V
    .locals 0

    .line 1
    iput p1, p0, Lbvz;->m:F

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-boolean p1, p0, Lbvz;->n:Z

    .line 5
    .line 6
    return-void
.end method
