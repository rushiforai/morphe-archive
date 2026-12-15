.class public Lefu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Cloneable;


# instance fields
.field private a:I

.field public b:F

.field public c:Ldxv;

.field public d:Lduk;

.field public e:Landroid/graphics/drawable/Drawable;

.field public f:I

.field public g:Landroid/graphics/drawable/Drawable;

.field public h:Z

.field public i:I

.field public j:I

.field public k:Ldvx;

.field public l:Z

.field public m:Z

.field public n:Landroid/graphics/drawable/Drawable;

.field public o:Ldwb;

.field public p:Ljava/util/Map;

.field public q:Ljava/lang/Class;

.field public r:Landroid/content/res/Resources$Theme;

.field public s:Z

.field public t:Z

.field public u:Z

.field public v:Z

.field private w:I

.field private x:I

.field private y:Z

.field private z:Z


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/high16 v0, 0x3f800000    # 1.0f

    .line 5
    .line 6
    iput v0, p0, Lefu;->b:F

    .line 7
    .line 8
    sget-object v0, Ldxv;->d:Ldxv;

    .line 9
    .line 10
    iput-object v0, p0, Lefu;->c:Ldxv;

    .line 11
    .line 12
    sget-object v0, Lduk;->c:Lduk;

    .line 13
    .line 14
    iput-object v0, p0, Lefu;->d:Lduk;

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    iput-boolean v0, p0, Lefu;->h:Z

    .line 18
    .line 19
    const/4 v1, -0x1

    .line 20
    iput v1, p0, Lefu;->i:I

    .line 21
    .line 22
    iput v1, p0, Lefu;->j:I

    .line 23
    .line 24
    sget-object v1, Legu;->b:Legu;

    .line 25
    .line 26
    iput-object v1, p0, Lefu;->k:Ldvx;

    .line 27
    .line 28
    iput-boolean v0, p0, Lefu;->m:Z

    .line 29
    .line 30
    new-instance v1, Ldwb;

    .line 31
    .line 32
    invoke-direct {v1}, Ldwb;-><init>()V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lefu;->o:Ldwb;

    .line 36
    .line 37
    new-instance v1, Legy;

    .line 38
    .line 39
    invoke-direct {v1}, Lazo;-><init>()V

    .line 40
    .line 41
    .line 42
    iput-object v1, p0, Lefu;->p:Ljava/util/Map;

    .line 43
    .line 44
    const-class v1, Ljava/lang/Object;

    .line 45
    .line 46
    iput-object v1, p0, Lefu;->q:Ljava/lang/Class;

    .line 47
    .line 48
    iput-boolean v0, p0, Lefu;->u:Z

    .line 49
    .line 50
    return-void
.end method

.method private final a(Lecl;Ldwf;Z)Lefu;
    .locals 0

    .line 1
    if-eqz p3, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lefu;->T(Lecl;Ldwf;)Lefu;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {p0, p1, p2}, Lefu;->I(Lecl;Ldwf;)Lefu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    const/4 p1, 0x1

    .line 13
    iput-boolean p1, p0, Lefu;->u:Z

    .line 14
    .line 15
    return-object p0
.end method

.method private static b(II)Z
    .locals 0

    .line 1
    and-int/2addr p0, p1

    .line 2
    if-eqz p0, :cond_0

    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    const/4 p0, 0x0

    .line 7
    :goto_0
    return p0
.end method


# virtual methods
.method public A(I)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->A(I)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput p1, p0, Lefu;->f:I

    .line 15
    .line 16
    iget p1, p0, Lefu;->a:I

    .line 17
    .line 18
    or-int/lit8 p1, p1, 0x20

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-object v0, p0, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 22
    .line 23
    and-int/lit8 p1, p1, -0x11

    .line 24
    .line 25
    iput p1, p0, Lefu;->a:I

    .line 26
    .line 27
    invoke-virtual {p0}, Lefu;->Z()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-object p0
.end method

.method public B(Landroid/graphics/drawable/Drawable;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->B(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 15
    .line 16
    iget p1, p0, Lefu;->a:I

    .line 17
    .line 18
    or-int/lit8 p1, p1, 0x10

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput v0, p0, Lefu;->f:I

    .line 22
    .line 23
    and-int/lit8 p1, p1, -0x21

    .line 24
    .line 25
    iput p1, p0, Lefu;->a:I

    .line 26
    .line 27
    invoke-virtual {p0}, Lefu;->Z()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-object p0
.end method

.method public C(Landroid/graphics/drawable/Drawable;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->C(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Lefu;->n:Landroid/graphics/drawable/Drawable;

    .line 15
    .line 16
    iget p1, p0, Lefu;->a:I

    .line 17
    .line 18
    or-int/lit16 p1, p1, 0x2000

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput v0, p0, Lefu;->x:I

    .line 22
    .line 23
    and-int/lit16 p1, p1, -0x4001

    .line 24
    .line 25
    iput p1, p0, Lefu;->a:I

    .line 26
    .line 27
    invoke-virtual {p0}, Lefu;->Z()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-object p0
.end method

.method public D()Lefu;
    .locals 3

    .line 1
    sget-object v0, Lecl;->b:Lecl;

    .line 2
    .line 3
    new-instance v1, Lect;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    invoke-direct {p0, v0, v1, v2}, Lefu;->a(Lecl;Ldwf;Z)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public E(Z)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->E(Z)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-boolean p1, p0, Lefu;->t:Z

    .line 15
    .line 16
    iget p1, p0, Lefu;->a:I

    .line 17
    .line 18
    const/high16 v0, 0x80000

    .line 19
    .line 20
    or-int/2addr p1, v0

    .line 21
    iput p1, p0, Lefu;->a:I

    .line 22
    .line 23
    invoke-virtual {p0}, Lefu;->Z()V

    .line 24
    .line 25
    .line 26
    :goto_0
    return-object p0
.end method

.method public F()Lefu;
    .locals 2

    .line 1
    sget-object v0, Lecl;->d:Lecl;

    .line 2
    .line 3
    new-instance v1, Lebx;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0, v1}, Lefu;->I(Lecl;Ldwf;)Lefu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public G()Lefu;
    .locals 3

    .line 1
    sget-object v0, Lecl;->c:Lecl;

    .line 2
    .line 3
    new-instance v1, Leby;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-direct {p0, v0, v1, v2}, Lefu;->a(Lecl;Ldwf;Z)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public H()Lefu;
    .locals 3

    .line 1
    sget-object v0, Lecl;->b:Lecl;

    .line 2
    .line 3
    new-instance v1, Lect;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-direct {p0, v0, v1, v2}, Lefu;->a(Lecl;Ldwf;Z)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method final I(Lecl;Ldwf;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1, p2}, Lefu;->I(Lecl;Ldwf;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0, p1}, Lefu;->z(Lecl;)Lefu;

    .line 15
    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    invoke-virtual {p0, p2, p1}, Lefu;->S(Ldwf;Z)Lefu;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public J(I)Lefu;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p1}, Lefu;->K(II)Lefu;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public K(II)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1, p2}, Lefu;->K(II)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput p1, p0, Lefu;->j:I

    .line 15
    .line 16
    iput p2, p0, Lefu;->i:I

    .line 17
    .line 18
    iget p1, p0, Lefu;->a:I

    .line 19
    .line 20
    or-int/lit16 p1, p1, 0x200

    .line 21
    .line 22
    iput p1, p0, Lefu;->a:I

    .line 23
    .line 24
    invoke-virtual {p0}, Lefu;->Z()V

    .line 25
    .line 26
    .line 27
    :goto_0
    return-object p0
.end method

.method public L(Landroid/graphics/drawable/Drawable;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->L(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Lefu;->g:Landroid/graphics/drawable/Drawable;

    .line 15
    .line 16
    iget p1, p0, Lefu;->a:I

    .line 17
    .line 18
    or-int/lit8 p1, p1, 0x40

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput v0, p0, Lefu;->w:I

    .line 22
    .line 23
    and-int/lit16 p1, p1, -0x81

    .line 24
    .line 25
    iput p1, p0, Lefu;->a:I

    .line 26
    .line 27
    invoke-virtual {p0}, Lefu;->Z()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-object p0
.end method

.method public M(Lduk;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->M(Lduk;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Lefu;->d:Lduk;

    .line 18
    .line 19
    iget p1, p0, Lefu;->a:I

    .line 20
    .line 21
    or-int/lit8 p1, p1, 0x8

    .line 22
    .line 23
    iput p1, p0, Lefu;->a:I

    .line 24
    .line 25
    invoke-virtual {p0}, Lefu;->Z()V

    .line 26
    .line 27
    .line 28
    :goto_0
    return-object p0
.end method

.method final N(Ldwa;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->N(Ldwa;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v0, p0, Lefu;->o:Ldwb;

    .line 15
    .line 16
    iget-object v0, v0, Ldwb;->b:Lazo;

    .line 17
    .line 18
    invoke-virtual {v0, p1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0}, Lefu;->Z()V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-object p0
.end method

.method public O(Ldwa;Ljava/lang/Object;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1, p2}, Lefu;->O(Ldwa;Ljava/lang/Object;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lefu;->o:Ldwb;

    .line 18
    .line 19
    invoke-virtual {v0, p1, p2}, Ldwb;->d(Ldwa;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0}, Lefu;->Z()V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public P(Ldvx;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->P(Ldvx;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Lefu;->k:Ldvx;

    .line 15
    .line 16
    iget p1, p0, Lefu;->a:I

    .line 17
    .line 18
    or-int/lit16 p1, p1, 0x400

    .line 19
    .line 20
    iput p1, p0, Lefu;->a:I

    .line 21
    .line 22
    invoke-virtual {p0}, Lefu;->Z()V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public Q(Landroid/content/res/Resources$Theme;)Lefu;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->Q(Landroid/content/res/Resources$Theme;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Lefu;->r:Landroid/content/res/Resources$Theme;

    .line 15
    .line 16
    iget v0, p0, Lefu;->a:I

    .line 17
    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    const v1, 0x8000

    .line 21
    .line 22
    .line 23
    or-int/2addr v0, v1

    .line 24
    iput v0, p0, Lefu;->a:I

    .line 25
    .line 26
    sget-object v0, Ledz;->a:Ldwa;

    .line 27
    .line 28
    invoke-virtual {p0, v0, p1}, Lefu;->O(Ldwa;Ljava/lang/Object;)Lefu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    const p1, -0x8001

    .line 34
    .line 35
    .line 36
    and-int/2addr v0, p1

    .line 37
    iput v0, p0, Lefu;->a:I

    .line 38
    .line 39
    sget-object p1, Ledz;->a:Ldwa;

    .line 40
    .line 41
    invoke-virtual {p0, p1}, Lefu;->N(Ldwa;)Lefu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    :goto_0
    return-object p0
.end method

.method public R(Ldwf;)Lefu;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, p1, v0}, Lefu;->S(Ldwf;Z)Lefu;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method public final S(Ldwf;Z)Lefu;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1, p2}, Lefu;->S(Ldwf;Z)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance v0, Lecr;

    .line 15
    .line 16
    invoke-direct {v0, p1, p2}, Lecr;-><init>(Ldwf;Z)V

    .line 17
    .line 18
    .line 19
    const-class v1, Landroid/graphics/Bitmap;

    .line 20
    .line 21
    invoke-virtual {p0, v1, p1, p2}, Lefu;->U(Ljava/lang/Class;Ldwf;Z)Lefu;

    .line 22
    .line 23
    .line 24
    const-class v1, Landroid/graphics/drawable/Drawable;

    .line 25
    .line 26
    invoke-virtual {p0, v1, v0, p2}, Lefu;->U(Ljava/lang/Class;Ldwf;Z)Lefu;

    .line 27
    .line 28
    .line 29
    const-class v1, Landroid/graphics/drawable/BitmapDrawable;

    .line 30
    .line 31
    invoke-virtual {p0, v1, v0, p2}, Lefu;->U(Ljava/lang/Class;Ldwf;Z)Lefu;

    .line 32
    .line 33
    .line 34
    new-instance v0, Leeg;

    .line 35
    .line 36
    invoke-direct {v0, p1}, Leeg;-><init>(Ldwf;)V

    .line 37
    .line 38
    .line 39
    const-class p1, Leed;

    .line 40
    .line 41
    invoke-virtual {p0, p1, v0, p2}, Lefu;->U(Ljava/lang/Class;Ldwf;Z)Lefu;

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lefu;->Z()V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-object p0
.end method

.method final T(Lecl;Ldwf;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1, p2}, Lefu;->T(Lecl;Ldwf;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0, p1}, Lefu;->z(Lecl;)Lefu;

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, p2}, Lefu;->R(Ldwf;)Lefu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    return-object p0
.end method

.method final U(Ljava/lang/Class;Ldwf;Z)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lefu;->p:Ljava/util/Map;

    .line 6
    .line 7
    invoke-interface {v0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iget p1, p0, Lefu;->a:I

    .line 11
    .line 12
    const/4 p2, 0x1

    .line 13
    iput-boolean p2, p0, Lefu;->m:Z

    .line 14
    .line 15
    const v0, 0x10800

    .line 16
    .line 17
    .line 18
    or-int/2addr v0, p1

    .line 19
    iput v0, p0, Lefu;->a:I

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    iput-boolean v0, p0, Lefu;->u:Z

    .line 23
    .line 24
    if-eqz p3, :cond_0

    .line 25
    .line 26
    const p3, 0x30800

    .line 27
    .line 28
    .line 29
    or-int/2addr p1, p3

    .line 30
    iput p1, p0, Lefu;->a:I

    .line 31
    .line 32
    iput-boolean p2, p0, Lefu;->l:Z

    .line 33
    .line 34
    :cond_0
    invoke-virtual {p0}, Lefu;->Z()V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    invoke-virtual {p0, p1, p2, p3}, Lefu;->U(Ljava/lang/Class;Ldwf;Z)Lefu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    :goto_0
    return-object p0
.end method

.method public final V(Lefu;)Z
    .locals 3

    .line 1
    iget v0, p1, Lefu;->b:F

    .line 2
    .line 3
    iget v1, p0, Lefu;->b:F

    .line 4
    .line 5
    invoke-static {v0, v1}, Ljava/lang/Float;->compare(FF)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget v0, p0, Lefu;->f:I

    .line 12
    .line 13
    iget v1, p1, Lefu;->f:I

    .line 14
    .line 15
    if-ne v0, v1, :cond_0

    .line 16
    .line 17
    iget-object v0, p0, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 18
    .line 19
    iget-object v1, p1, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 20
    .line 21
    sget-object v2, Lehk;->a:[C

    .line 22
    .line 23
    invoke-static {v0, v1}, La;->as(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget v0, p1, Lefu;->w:I

    .line 30
    .line 31
    iget-object v0, p0, Lefu;->g:Landroid/graphics/drawable/Drawable;

    .line 32
    .line 33
    iget-object v1, p1, Lefu;->g:Landroid/graphics/drawable/Drawable;

    .line 34
    .line 35
    invoke-static {v0, v1}, La;->as(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_0

    .line 40
    .line 41
    iget v0, p1, Lefu;->x:I

    .line 42
    .line 43
    iget-object v0, p0, Lefu;->n:Landroid/graphics/drawable/Drawable;

    .line 44
    .line 45
    iget-object v1, p1, Lefu;->n:Landroid/graphics/drawable/Drawable;

    .line 46
    .line 47
    invoke-static {v0, v1}, La;->as(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_0

    .line 52
    .line 53
    iget-boolean v0, p0, Lefu;->h:Z

    .line 54
    .line 55
    iget-boolean v1, p1, Lefu;->h:Z

    .line 56
    .line 57
    if-ne v0, v1, :cond_0

    .line 58
    .line 59
    iget v0, p0, Lefu;->i:I

    .line 60
    .line 61
    iget v1, p1, Lefu;->i:I

    .line 62
    .line 63
    if-ne v0, v1, :cond_0

    .line 64
    .line 65
    iget v0, p0, Lefu;->j:I

    .line 66
    .line 67
    iget v1, p1, Lefu;->j:I

    .line 68
    .line 69
    if-ne v0, v1, :cond_0

    .line 70
    .line 71
    iget-boolean v0, p0, Lefu;->l:Z

    .line 72
    .line 73
    iget-boolean v1, p1, Lefu;->l:Z

    .line 74
    .line 75
    if-ne v0, v1, :cond_0

    .line 76
    .line 77
    iget-boolean v0, p0, Lefu;->m:Z

    .line 78
    .line 79
    iget-boolean v1, p1, Lefu;->m:Z

    .line 80
    .line 81
    if-ne v0, v1, :cond_0

    .line 82
    .line 83
    iget-boolean v0, p1, Lefu;->z:Z

    .line 84
    .line 85
    iget-boolean v0, p0, Lefu;->t:Z

    .line 86
    .line 87
    iget-boolean v1, p1, Lefu;->t:Z

    .line 88
    .line 89
    if-ne v0, v1, :cond_0

    .line 90
    .line 91
    iget-object v0, p0, Lefu;->c:Ldxv;

    .line 92
    .line 93
    iget-object v1, p1, Lefu;->c:Ldxv;

    .line 94
    .line 95
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-eqz v0, :cond_0

    .line 100
    .line 101
    iget-object v0, p0, Lefu;->d:Lduk;

    .line 102
    .line 103
    iget-object v1, p1, Lefu;->d:Lduk;

    .line 104
    .line 105
    if-ne v0, v1, :cond_0

    .line 106
    .line 107
    iget-object v0, p0, Lefu;->o:Ldwb;

    .line 108
    .line 109
    iget-object v1, p1, Lefu;->o:Ldwb;

    .line 110
    .line 111
    invoke-virtual {v0, v1}, Ldwb;->equals(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    if-eqz v0, :cond_0

    .line 116
    .line 117
    iget-object v0, p0, Lefu;->p:Ljava/util/Map;

    .line 118
    .line 119
    iget-object v1, p1, Lefu;->p:Ljava/util/Map;

    .line 120
    .line 121
    invoke-interface {v0, v1}, Ljava/util/Map;->equals(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    move-result v0

    .line 125
    if-eqz v0, :cond_0

    .line 126
    .line 127
    iget-object v0, p0, Lefu;->q:Ljava/lang/Class;

    .line 128
    .line 129
    iget-object v1, p1, Lefu;->q:Ljava/lang/Class;

    .line 130
    .line 131
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    if-eqz v0, :cond_0

    .line 136
    .line 137
    iget-object v0, p0, Lefu;->k:Ldvx;

    .line 138
    .line 139
    iget-object v1, p1, Lefu;->k:Ldvx;

    .line 140
    .line 141
    invoke-static {v0, v1}, La;->as(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    if-eqz v0, :cond_0

    .line 146
    .line 147
    iget-object p0, p0, Lefu;->r:Landroid/content/res/Resources$Theme;

    .line 148
    .line 149
    iget-object p1, p1, Lefu;->r:Landroid/content/res/Resources$Theme;

    .line 150
    .line 151
    invoke-static {p0, p1}, La;->as(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    move-result p0

    .line 155
    if-eqz p0, :cond_0

    .line 156
    .line 157
    const/4 p0, 0x1

    .line 158
    goto :goto_0

    .line 159
    :cond_0
    const/4 p0, 0x0

    .line 160
    :goto_0
    return p0
.end method

.method public final W(I)Z
    .locals 0

    .line 1
    iget p0, p0, Lefu;->a:I

    .line 2
    .line 3
    invoke-static {p0, p1}, Lefu;->b(II)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final X()Z
    .locals 1

    .line 1
    iget v0, p0, Lefu;->j:I

    .line 2
    .line 3
    iget p0, p0, Lefu;->i:I

    .line 4
    .line 5
    invoke-static {v0, p0}, Lehk;->k(II)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public Y()Lefu;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Lefu;->Y()Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x1

    .line 15
    iput-boolean v0, p0, Lefu;->v:Z

    .line 16
    .line 17
    iget v0, p0, Lefu;->a:I

    .line 18
    .line 19
    const/high16 v1, 0x100000

    .line 20
    .line 21
    or-int/2addr v0, v1

    .line 22
    iput v0, p0, Lefu;->a:I

    .line 23
    .line 24
    invoke-virtual {p0}, Lefu;->Z()V

    .line 25
    .line 26
    .line 27
    :goto_0
    return-object p0
.end method

.method protected final Z()V
    .locals 1

    .line 1
    iget-boolean p0, p0, Lefu;->y:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "You cannot modify locked T, consider clone()"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public aa()Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Lefu;->aa()Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    iput-boolean v0, p0, Lefu;->h:Z

    .line 16
    .line 17
    iget v0, p0, Lefu;->a:I

    .line 18
    .line 19
    or-int/lit16 v0, v0, 0x100

    .line 20
    .line 21
    iput v0, p0, Lefu;->a:I

    .line 22
    .line 23
    invoke-virtual {p0}, Lefu;->Z()V

    .line 24
    .line 25
    .line 26
    :goto_0
    return-object p0
.end method

.method public ab()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lefu;->y:Z

    .line 3
    .line 4
    return-void
.end method

.method public bridge synthetic clone()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lefu;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lefu;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lefu;->V(Lefu;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public hashCode()I
    .locals 2

    .line 1
    iget v0, p0, Lefu;->b:F

    .line 2
    .line 3
    sget-object v1, Lehk;->a:[C

    .line 4
    .line 5
    invoke-static {v0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    add-int/lit16 v0, v0, 0x20f

    .line 10
    .line 11
    mul-int/lit8 v0, v0, 0x1f

    .line 12
    .line 13
    iget v1, p0, Lefu;->f:I

    .line 14
    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-object v1, p0, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 17
    .line 18
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    mul-int/lit8 v0, v0, 0x1f

    .line 23
    .line 24
    iget-object v1, p0, Lefu;->g:Landroid/graphics/drawable/Drawable;

    .line 25
    .line 26
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    mul-int/lit8 v0, v0, 0x1f

    .line 31
    .line 32
    iget-object v1, p0, Lefu;->n:Landroid/graphics/drawable/Drawable;

    .line 33
    .line 34
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    mul-int/lit8 v0, v0, 0x1f

    .line 39
    .line 40
    iget-boolean v1, p0, Lefu;->h:Z

    .line 41
    .line 42
    add-int/2addr v0, v1

    .line 43
    mul-int/lit8 v0, v0, 0x1f

    .line 44
    .line 45
    iget v1, p0, Lefu;->i:I

    .line 46
    .line 47
    add-int/2addr v0, v1

    .line 48
    mul-int/lit8 v0, v0, 0x1f

    .line 49
    .line 50
    iget v1, p0, Lefu;->j:I

    .line 51
    .line 52
    add-int/2addr v0, v1

    .line 53
    mul-int/lit8 v0, v0, 0x1f

    .line 54
    .line 55
    iget-boolean v1, p0, Lefu;->l:Z

    .line 56
    .line 57
    add-int/2addr v0, v1

    .line 58
    mul-int/lit8 v0, v0, 0x1f

    .line 59
    .line 60
    iget-boolean v1, p0, Lefu;->m:Z

    .line 61
    .line 62
    add-int/2addr v0, v1

    .line 63
    mul-int/lit16 v0, v0, 0x3c1

    .line 64
    .line 65
    iget-boolean v1, p0, Lefu;->t:Z

    .line 66
    .line 67
    add-int/2addr v0, v1

    .line 68
    iget-object v1, p0, Lefu;->c:Ldxv;

    .line 69
    .line 70
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    iget-object v1, p0, Lefu;->d:Lduk;

    .line 75
    .line 76
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    iget-object v1, p0, Lefu;->o:Ldwb;

    .line 81
    .line 82
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    iget-object v1, p0, Lefu;->p:Ljava/util/Map;

    .line 87
    .line 88
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    iget-object v1, p0, Lefu;->q:Ljava/lang/Class;

    .line 93
    .line 94
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    iget-object v1, p0, Lefu;->k:Ldvx;

    .line 99
    .line 100
    invoke-static {v1, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    iget-object p0, p0, Lefu;->r:Landroid/content/res/Resources$Theme;

    .line 105
    .line 106
    invoke-static {p0, v0}, Lehk;->c(Ljava/lang/Object;I)I

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    return p0
.end method

.method public p(Lefu;)Lefu;
    .locals 4

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->p(Lefu;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0

    .line 14
    :cond_0
    iget v0, p1, Lefu;->a:I

    .line 15
    .line 16
    const/4 v1, 0x2

    .line 17
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    iget v1, p1, Lefu;->b:F

    .line 24
    .line 25
    iput v1, p0, Lefu;->b:F

    .line 26
    .line 27
    :cond_1
    const/high16 v1, 0x40000

    .line 28
    .line 29
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    const/4 v2, 0x0

    .line 34
    if-eqz v1, :cond_2

    .line 35
    .line 36
    iget-boolean v1, p1, Lefu;->z:Z

    .line 37
    .line 38
    iput-boolean v2, p0, Lefu;->z:Z

    .line 39
    .line 40
    :cond_2
    const/high16 v1, 0x100000

    .line 41
    .line 42
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_3

    .line 47
    .line 48
    iget-boolean v1, p1, Lefu;->v:Z

    .line 49
    .line 50
    iput-boolean v1, p0, Lefu;->v:Z

    .line 51
    .line 52
    :cond_3
    const/4 v1, 0x4

    .line 53
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-eqz v1, :cond_4

    .line 58
    .line 59
    iget-object v1, p1, Lefu;->c:Ldxv;

    .line 60
    .line 61
    iput-object v1, p0, Lefu;->c:Ldxv;

    .line 62
    .line 63
    :cond_4
    const/16 v1, 0x8

    .line 64
    .line 65
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-eqz v1, :cond_5

    .line 70
    .line 71
    iget-object v1, p1, Lefu;->d:Lduk;

    .line 72
    .line 73
    iput-object v1, p0, Lefu;->d:Lduk;

    .line 74
    .line 75
    :cond_5
    const/16 v1, 0x10

    .line 76
    .line 77
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_6

    .line 82
    .line 83
    iget-object v0, p1, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 84
    .line 85
    iput-object v0, p0, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 86
    .line 87
    iput v2, p0, Lefu;->f:I

    .line 88
    .line 89
    iget v0, p0, Lefu;->a:I

    .line 90
    .line 91
    and-int/lit8 v0, v0, -0x21

    .line 92
    .line 93
    iput v0, p0, Lefu;->a:I

    .line 94
    .line 95
    :cond_6
    iget v0, p1, Lefu;->a:I

    .line 96
    .line 97
    const/16 v1, 0x20

    .line 98
    .line 99
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    const/4 v1, 0x0

    .line 104
    if-eqz v0, :cond_7

    .line 105
    .line 106
    iget v0, p1, Lefu;->f:I

    .line 107
    .line 108
    iput v0, p0, Lefu;->f:I

    .line 109
    .line 110
    iput-object v1, p0, Lefu;->e:Landroid/graphics/drawable/Drawable;

    .line 111
    .line 112
    iget v0, p0, Lefu;->a:I

    .line 113
    .line 114
    and-int/lit8 v0, v0, -0x11

    .line 115
    .line 116
    iput v0, p0, Lefu;->a:I

    .line 117
    .line 118
    :cond_7
    iget v0, p1, Lefu;->a:I

    .line 119
    .line 120
    const/16 v3, 0x40

    .line 121
    .line 122
    invoke-static {v0, v3}, Lefu;->b(II)Z

    .line 123
    .line 124
    .line 125
    move-result v0

    .line 126
    if-eqz v0, :cond_8

    .line 127
    .line 128
    iget-object v0, p1, Lefu;->g:Landroid/graphics/drawable/Drawable;

    .line 129
    .line 130
    iput-object v0, p0, Lefu;->g:Landroid/graphics/drawable/Drawable;

    .line 131
    .line 132
    iput v2, p0, Lefu;->w:I

    .line 133
    .line 134
    iget v0, p0, Lefu;->a:I

    .line 135
    .line 136
    and-int/lit16 v0, v0, -0x81

    .line 137
    .line 138
    iput v0, p0, Lefu;->a:I

    .line 139
    .line 140
    :cond_8
    iget v0, p1, Lefu;->a:I

    .line 141
    .line 142
    const/16 v3, 0x80

    .line 143
    .line 144
    invoke-static {v0, v3}, Lefu;->b(II)Z

    .line 145
    .line 146
    .line 147
    move-result v0

    .line 148
    if-eqz v0, :cond_9

    .line 149
    .line 150
    iget v0, p1, Lefu;->w:I

    .line 151
    .line 152
    iput v2, p0, Lefu;->w:I

    .line 153
    .line 154
    iput-object v1, p0, Lefu;->g:Landroid/graphics/drawable/Drawable;

    .line 155
    .line 156
    iget v0, p0, Lefu;->a:I

    .line 157
    .line 158
    and-int/lit8 v0, v0, -0x41

    .line 159
    .line 160
    iput v0, p0, Lefu;->a:I

    .line 161
    .line 162
    :cond_9
    iget v0, p1, Lefu;->a:I

    .line 163
    .line 164
    const/16 v3, 0x100

    .line 165
    .line 166
    invoke-static {v0, v3}, Lefu;->b(II)Z

    .line 167
    .line 168
    .line 169
    move-result v3

    .line 170
    if-eqz v3, :cond_a

    .line 171
    .line 172
    iget-boolean v3, p1, Lefu;->h:Z

    .line 173
    .line 174
    iput-boolean v3, p0, Lefu;->h:Z

    .line 175
    .line 176
    :cond_a
    const/16 v3, 0x200

    .line 177
    .line 178
    invoke-static {v0, v3}, Lefu;->b(II)Z

    .line 179
    .line 180
    .line 181
    move-result v3

    .line 182
    if-eqz v3, :cond_b

    .line 183
    .line 184
    iget v3, p1, Lefu;->j:I

    .line 185
    .line 186
    iput v3, p0, Lefu;->j:I

    .line 187
    .line 188
    iget v3, p1, Lefu;->i:I

    .line 189
    .line 190
    iput v3, p0, Lefu;->i:I

    .line 191
    .line 192
    :cond_b
    const/16 v3, 0x400

    .line 193
    .line 194
    invoke-static {v0, v3}, Lefu;->b(II)Z

    .line 195
    .line 196
    .line 197
    move-result v3

    .line 198
    if-eqz v3, :cond_c

    .line 199
    .line 200
    iget-object v3, p1, Lefu;->k:Ldvx;

    .line 201
    .line 202
    iput-object v3, p0, Lefu;->k:Ldvx;

    .line 203
    .line 204
    :cond_c
    const/16 v3, 0x1000

    .line 205
    .line 206
    invoke-static {v0, v3}, Lefu;->b(II)Z

    .line 207
    .line 208
    .line 209
    move-result v3

    .line 210
    if-eqz v3, :cond_d

    .line 211
    .line 212
    iget-object v3, p1, Lefu;->q:Ljava/lang/Class;

    .line 213
    .line 214
    iput-object v3, p0, Lefu;->q:Ljava/lang/Class;

    .line 215
    .line 216
    :cond_d
    const/16 v3, 0x2000

    .line 217
    .line 218
    invoke-static {v0, v3}, Lefu;->b(II)Z

    .line 219
    .line 220
    .line 221
    move-result v0

    .line 222
    if-eqz v0, :cond_e

    .line 223
    .line 224
    iget-object v0, p1, Lefu;->n:Landroid/graphics/drawable/Drawable;

    .line 225
    .line 226
    iput-object v0, p0, Lefu;->n:Landroid/graphics/drawable/Drawable;

    .line 227
    .line 228
    iput v2, p0, Lefu;->x:I

    .line 229
    .line 230
    iget v0, p0, Lefu;->a:I

    .line 231
    .line 232
    and-int/lit16 v0, v0, -0x4001

    .line 233
    .line 234
    iput v0, p0, Lefu;->a:I

    .line 235
    .line 236
    :cond_e
    iget v0, p1, Lefu;->a:I

    .line 237
    .line 238
    const/16 v3, 0x4000

    .line 239
    .line 240
    invoke-static {v0, v3}, Lefu;->b(II)Z

    .line 241
    .line 242
    .line 243
    move-result v0

    .line 244
    if-eqz v0, :cond_f

    .line 245
    .line 246
    iget v0, p1, Lefu;->x:I

    .line 247
    .line 248
    iput v2, p0, Lefu;->x:I

    .line 249
    .line 250
    iput-object v1, p0, Lefu;->n:Landroid/graphics/drawable/Drawable;

    .line 251
    .line 252
    iget v0, p0, Lefu;->a:I

    .line 253
    .line 254
    and-int/lit16 v0, v0, -0x2001

    .line 255
    .line 256
    iput v0, p0, Lefu;->a:I

    .line 257
    .line 258
    :cond_f
    iget v0, p1, Lefu;->a:I

    .line 259
    .line 260
    const v1, 0x8000

    .line 261
    .line 262
    .line 263
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 264
    .line 265
    .line 266
    move-result v1

    .line 267
    if-eqz v1, :cond_10

    .line 268
    .line 269
    iget-object v1, p1, Lefu;->r:Landroid/content/res/Resources$Theme;

    .line 270
    .line 271
    iput-object v1, p0, Lefu;->r:Landroid/content/res/Resources$Theme;

    .line 272
    .line 273
    :cond_10
    const/high16 v1, 0x10000

    .line 274
    .line 275
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 276
    .line 277
    .line 278
    move-result v1

    .line 279
    if-eqz v1, :cond_11

    .line 280
    .line 281
    iget-boolean v1, p1, Lefu;->m:Z

    .line 282
    .line 283
    iput-boolean v1, p0, Lefu;->m:Z

    .line 284
    .line 285
    :cond_11
    const/high16 v1, 0x20000

    .line 286
    .line 287
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 288
    .line 289
    .line 290
    move-result v1

    .line 291
    if-eqz v1, :cond_12

    .line 292
    .line 293
    iget-boolean v1, p1, Lefu;->l:Z

    .line 294
    .line 295
    iput-boolean v1, p0, Lefu;->l:Z

    .line 296
    .line 297
    :cond_12
    const/16 v1, 0x800

    .line 298
    .line 299
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 300
    .line 301
    .line 302
    move-result v0

    .line 303
    if-eqz v0, :cond_13

    .line 304
    .line 305
    iget-object v0, p0, Lefu;->p:Ljava/util/Map;

    .line 306
    .line 307
    iget-object v1, p1, Lefu;->p:Ljava/util/Map;

    .line 308
    .line 309
    invoke-interface {v0, v1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 310
    .line 311
    .line 312
    iget-boolean v0, p1, Lefu;->u:Z

    .line 313
    .line 314
    iput-boolean v0, p0, Lefu;->u:Z

    .line 315
    .line 316
    :cond_13
    iget v0, p1, Lefu;->a:I

    .line 317
    .line 318
    const/high16 v1, 0x80000

    .line 319
    .line 320
    invoke-static {v0, v1}, Lefu;->b(II)Z

    .line 321
    .line 322
    .line 323
    move-result v0

    .line 324
    if-eqz v0, :cond_14

    .line 325
    .line 326
    iget-boolean v0, p1, Lefu;->t:Z

    .line 327
    .line 328
    iput-boolean v0, p0, Lefu;->t:Z

    .line 329
    .line 330
    :cond_14
    iget-boolean v0, p0, Lefu;->m:Z

    .line 331
    .line 332
    if-nez v0, :cond_15

    .line 333
    .line 334
    iget-object v0, p0, Lefu;->p:Ljava/util/Map;

    .line 335
    .line 336
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 337
    .line 338
    .line 339
    iget v0, p0, Lefu;->a:I

    .line 340
    .line 341
    iput-boolean v2, p0, Lefu;->l:Z

    .line 342
    .line 343
    const v1, -0x20801

    .line 344
    .line 345
    .line 346
    and-int/2addr v0, v1

    .line 347
    iput v0, p0, Lefu;->a:I

    .line 348
    .line 349
    const/4 v0, 0x1

    .line 350
    iput-boolean v0, p0, Lefu;->u:Z

    .line 351
    .line 352
    :cond_15
    iget v0, p0, Lefu;->a:I

    .line 353
    .line 354
    iget v1, p1, Lefu;->a:I

    .line 355
    .line 356
    or-int/2addr v0, v1

    .line 357
    iput v0, p0, Lefu;->a:I

    .line 358
    .line 359
    iget-object v0, p0, Lefu;->o:Ldwb;

    .line 360
    .line 361
    iget-object p1, p1, Lefu;->o:Ldwb;

    .line 362
    .line 363
    invoke-virtual {v0, p1}, Ldwb;->c(Ldwb;)V

    .line 364
    .line 365
    .line 366
    invoke-virtual {p0}, Lefu;->Z()V

    .line 367
    .line 368
    .line 369
    return-object p0
.end method

.method public q()Lefu;
    .locals 3

    .line 1
    :try_start_0
    invoke-super {p0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lefu;

    .line 6
    .line 7
    new-instance v1, Ldwb;

    .line 8
    .line 9
    invoke-direct {v1}, Ldwb;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, v0, Lefu;->o:Ldwb;

    .line 13
    .line 14
    iget-object v2, p0, Lefu;->o:Ldwb;

    .line 15
    .line 16
    invoke-virtual {v1, v2}, Ldwb;->c(Ldwb;)V

    .line 17
    .line 18
    .line 19
    new-instance v1, Legy;

    .line 20
    .line 21
    invoke-direct {v1}, Lazo;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v1, v0, Lefu;->p:Ljava/util/Map;

    .line 25
    .line 26
    iget-object p0, p0, Lefu;->p:Ljava/util/Map;

    .line 27
    .line 28
    invoke-interface {v1, p0}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 29
    .line 30
    .line 31
    const/4 p0, 0x0

    .line 32
    iput-boolean p0, v0, Lefu;->y:Z

    .line 33
    .line 34
    iput-boolean p0, v0, Lefu;->s:Z
    :try_end_0
    .catch Ljava/lang/CloneNotSupportedException; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    .line 36
    return-object v0

    .line 37
    :catch_0
    move-exception p0

    .line 38
    new-instance v0, Ljava/lang/RuntimeException;

    .line 39
    .line 40
    invoke-direct {v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    throw v0
.end method

.method public u()Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->y:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lefu;->s:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 10
    .line 11
    const-string v0, "You cannot auto lock an already locked options object, try clone() first"

    .line 12
    .line 13
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    throw p0

    .line 17
    :cond_0
    const/4 v0, 0x1

    .line 18
    iput-boolean v0, p0, Lefu;->s:Z

    .line 19
    .line 20
    invoke-virtual {p0}, Lefu;->ab()V

    .line 21
    .line 22
    .line 23
    return-object p0
.end method

.method public v()Lefu;
    .locals 3

    .line 1
    sget-object v0, Lecl;->c:Lecl;

    .line 2
    .line 3
    new-instance v1, Leby;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    invoke-direct {p0, v0, v1, v2}, Lefu;->a(Lecl;Ldwf;Z)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public w()Lefu;
    .locals 2

    .line 1
    sget-object v0, Lecl;->c:Lecl;

    .line 2
    .line 3
    new-instance v1, Lebz;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0, v1}, Lefu;->T(Lecl;Ldwf;)Lefu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public x(Ljava/lang/Class;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->x(Ljava/lang/Class;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Lefu;->q:Ljava/lang/Class;

    .line 15
    .line 16
    iget p1, p0, Lefu;->a:I

    .line 17
    .line 18
    or-int/lit16 p1, p1, 0x1000

    .line 19
    .line 20
    iput p1, p0, Lefu;->a:I

    .line 21
    .line 22
    invoke-virtual {p0}, Lefu;->Z()V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public y(Ldxv;)Lefu;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lefu;->s:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lefu;->q()Lefu;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Lefu;->y(Ldxv;)Lefu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iput-object p1, p0, Lefu;->c:Ldxv;

    .line 15
    .line 16
    iget p1, p0, Lefu;->a:I

    .line 17
    .line 18
    or-int/lit8 p1, p1, 0x4

    .line 19
    .line 20
    iput p1, p0, Lefu;->a:I

    .line 21
    .line 22
    invoke-virtual {p0}, Lefu;->Z()V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public z(Lecl;)Lefu;
    .locals 1

    .line 1
    sget-object v0, Lecl;->g:Ldwa;

    .line 2
    .line 3
    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0, p1}, Lefu;->O(Ldwa;Ljava/lang/Object;)Lefu;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method
