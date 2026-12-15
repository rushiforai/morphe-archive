.class public final Lozj;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/CharSequence;

.field public b:Ljava/lang/CharSequence;

.field public c:Ljava/lang/String;

.field public d:Ljava/lang/CharSequence;

.field public e:Lozl;

.field public f:Z

.field public g:Z

.field public h:Z

.field public i:Z

.field public j:Z

.field public k:I

.field public l:I

.field public m:Ljava/lang/Object;

.field public n:Ljava/lang/Object;

.field public o:Z

.field public p:I

.field public q:I

.field public r:I

.field public s:I

.field public t:I

.field public u:Lozk;

.field public v:Z

.field public w:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lozl;->a:Lozl;

    .line 5
    .line 6
    iput-object v0, p0, Lozj;->e:Lozl;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput v0, p0, Lozj;->w:I

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Lozm;
    .locals 4

    .line 1
    iget v0, p0, Lozj;->w:I

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    const/16 v1, 0xa

    .line 9
    .line 10
    if-ne v0, v1, :cond_2

    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lozj;->n:Ljava/lang/Object;

    .line 13
    .line 14
    instance-of v1, v0, Ljava/lang/Integer;

    .line 15
    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_2

    .line 27
    .line 28
    :cond_1
    instance-of v1, v0, Landroid/graphics/Bitmap;

    .line 29
    .line 30
    if-nez v1, :cond_2

    .line 31
    .line 32
    instance-of v1, v0, Landroid/graphics/drawable/Drawable;

    .line 33
    .line 34
    if-nez v1, :cond_2

    .line 35
    .line 36
    instance-of v0, v0, Ldut;

    .line 37
    .line 38
    if-nez v0, :cond_2

    .line 39
    .line 40
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 43
    .line 44
    iget-object p0, p0, Lozj;->n:Ljava/lang/Object;

    .line 45
    .line 46
    new-array v2, v2, [Ljava/lang/Object;

    .line 47
    .line 48
    aput-object p0, v2, v3

    .line 49
    .line 50
    const-string p0, "Image model %s is not supported"

    .line 51
    .line 52
    invoke-static {v1, p0, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw v0

    .line 60
    :cond_2
    iget v0, p0, Lozj;->w:I

    .line 61
    .line 62
    const/4 v1, 0x4

    .line 63
    if-ne v0, v1, :cond_4

    .line 64
    .line 65
    iget-object v0, p0, Lozj;->n:Ljava/lang/Object;

    .line 66
    .line 67
    instance-of v1, v0, [Lozm;

    .line 68
    .line 69
    if-eqz v1, :cond_3

    .line 70
    .line 71
    check-cast v0, [Lozm;

    .line 72
    .line 73
    array-length v0, v0

    .line 74
    const/4 v1, 0x2

    .line 75
    if-ge v0, v1, :cond_4

    .line 76
    .line 77
    :cond_3
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 78
    .line 79
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 80
    .line 81
    iget-object p0, p0, Lozj;->n:Ljava/lang/Object;

    .line 82
    .line 83
    new-array v2, v2, [Ljava/lang/Object;

    .line 84
    .line 85
    aput-object p0, v2, v3

    .line 86
    .line 87
    const-string p0, "Emoji group ui model %s must be Candidate[2+]"

    .line 88
    .line 89
    invoke-static {v1, p0, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    throw v0

    .line 97
    :cond_4
    new-instance v0, Lozm;

    .line 98
    .line 99
    invoke-direct {v0, p0}, Lozm;-><init>(Lozj;)V

    .line 100
    .line 101
    .line 102
    return-object v0
.end method

.method public final b(Lozm;)V
    .locals 1

    .line 1
    iget-object v0, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 2
    .line 3
    iput-object v0, p0, Lozj;->a:Ljava/lang/CharSequence;

    .line 4
    .line 5
    iget-object v0, p1, Lozm;->b:Ljava/lang/CharSequence;

    .line 6
    .line 7
    iput-object v0, p0, Lozj;->b:Ljava/lang/CharSequence;

    .line 8
    .line 9
    iget-object v0, p1, Lozm;->c:Ljava/lang/String;

    .line 10
    .line 11
    iput-object v0, p0, Lozj;->c:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v0, p1, Lozm;->d:Ljava/lang/CharSequence;

    .line 14
    .line 15
    iput-object v0, p0, Lozj;->d:Ljava/lang/CharSequence;

    .line 16
    .line 17
    iget-object v0, p1, Lozm;->e:Lozl;

    .line 18
    .line 19
    iput-object v0, p0, Lozj;->e:Lozl;

    .line 20
    .line 21
    iget v0, p1, Lozm;->w:I

    .line 22
    .line 23
    iput v0, p0, Lozj;->w:I

    .line 24
    .line 25
    iget-boolean v0, p1, Lozm;->f:Z

    .line 26
    .line 27
    iput-boolean v0, p0, Lozj;->f:Z

    .line 28
    .line 29
    iget-boolean v0, p1, Lozm;->g:Z

    .line 30
    .line 31
    iput-boolean v0, p0, Lozj;->g:Z

    .line 32
    .line 33
    iget-boolean v0, p1, Lozm;->h:Z

    .line 34
    .line 35
    iput-boolean v0, p0, Lozj;->h:Z

    .line 36
    .line 37
    iget-boolean v0, p1, Lozm;->i:Z

    .line 38
    .line 39
    iput-boolean v0, p0, Lozj;->i:Z

    .line 40
    .line 41
    iget-boolean v0, p1, Lozm;->j:Z

    .line 42
    .line 43
    iput-boolean v0, p0, Lozj;->j:Z

    .line 44
    .line 45
    iget v0, p1, Lozm;->k:I

    .line 46
    .line 47
    iput v0, p0, Lozj;->k:I

    .line 48
    .line 49
    iget v0, p1, Lozm;->l:I

    .line 50
    .line 51
    iput v0, p0, Lozj;->l:I

    .line 52
    .line 53
    iget-object v0, p1, Lozm;->m:Ljava/lang/Object;

    .line 54
    .line 55
    iput-object v0, p0, Lozj;->m:Ljava/lang/Object;

    .line 56
    .line 57
    iget-object v0, p1, Lozm;->n:Ljava/lang/Object;

    .line 58
    .line 59
    iput-object v0, p0, Lozj;->n:Ljava/lang/Object;

    .line 60
    .line 61
    iget-boolean v0, p1, Lozm;->o:Z

    .line 62
    .line 63
    iput-boolean v0, p0, Lozj;->o:Z

    .line 64
    .line 65
    iget v0, p1, Lozm;->p:I

    .line 66
    .line 67
    iput v0, p0, Lozj;->p:I

    .line 68
    .line 69
    iget v0, p1, Lozm;->q:I

    .line 70
    .line 71
    iput v0, p0, Lozj;->q:I

    .line 72
    .line 73
    iget v0, p1, Lozm;->r:I

    .line 74
    .line 75
    iput v0, p0, Lozj;->r:I

    .line 76
    .line 77
    iget v0, p1, Lozm;->s:I

    .line 78
    .line 79
    iput v0, p0, Lozj;->s:I

    .line 80
    .line 81
    iget v0, p1, Lozm;->t:I

    .line 82
    .line 83
    iput v0, p0, Lozj;->t:I

    .line 84
    .line 85
    iget-object v0, p1, Lozm;->u:Lozk;

    .line 86
    .line 87
    iput-object v0, p0, Lozj;->u:Lozk;

    .line 88
    .line 89
    iget-boolean p1, p1, Lozm;->v:Z

    .line 90
    .line 91
    iput-boolean p1, p0, Lozj;->v:Z

    .line 92
    .line 93
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lozj;->a:Ljava/lang/CharSequence;

    .line 3
    .line 4
    iput-object v0, p0, Lozj;->b:Ljava/lang/CharSequence;

    .line 5
    .line 6
    iput-object v0, p0, Lozj;->c:Ljava/lang/String;

    .line 7
    .line 8
    iput-object v0, p0, Lozj;->d:Ljava/lang/CharSequence;

    .line 9
    .line 10
    sget-object v1, Lozl;->a:Lozl;

    .line 11
    .line 12
    iput-object v1, p0, Lozj;->e:Lozl;

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    iput v1, p0, Lozj;->w:I

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    iput-boolean v1, p0, Lozj;->f:Z

    .line 19
    .line 20
    iput-boolean v1, p0, Lozj;->g:Z

    .line 21
    .line 22
    iput-boolean v1, p0, Lozj;->h:Z

    .line 23
    .line 24
    iput-boolean v1, p0, Lozj;->i:Z

    .line 25
    .line 26
    iput-boolean v1, p0, Lozj;->j:Z

    .line 27
    .line 28
    iput v1, p0, Lozj;->k:I

    .line 29
    .line 30
    iput v1, p0, Lozj;->l:I

    .line 31
    .line 32
    iput-object v0, p0, Lozj;->m:Ljava/lang/Object;

    .line 33
    .line 34
    iput-object v0, p0, Lozj;->n:Ljava/lang/Object;

    .line 35
    .line 36
    iput-boolean v1, p0, Lozj;->o:Z

    .line 37
    .line 38
    iput v1, p0, Lozj;->p:I

    .line 39
    .line 40
    iput v1, p0, Lozj;->q:I

    .line 41
    .line 42
    iput v1, p0, Lozj;->r:I

    .line 43
    .line 44
    iput v1, p0, Lozj;->s:I

    .line 45
    .line 46
    iput v1, p0, Lozj;->t:I

    .line 47
    .line 48
    iput-object v0, p0, Lozj;->u:Lozk;

    .line 49
    .line 50
    iput-boolean v1, p0, Lozj;->v:Z

    .line 51
    .line 52
    return-void
.end method
