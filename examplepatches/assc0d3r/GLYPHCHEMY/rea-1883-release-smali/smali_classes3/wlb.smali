.class public final Lwlb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public A:F

.field public B:F

.field public a:F

.field public b:F

.field public c:F

.field public d:F

.field public e:Z

.field public f:F

.field public g:F

.field public h:Z

.field public i:F

.field public j:F

.field public k:F

.field public l:F

.field public m:F

.field public n:F

.field public o:F

.field public p:F

.field public q:F

.field public r:F

.field public s:F

.field public t:F

.field public u:F

.field public v:F

.field public w:F

.field public x:F

.field public y:F

.field public z:F


# direct methods
.method public constructor <init>()V
    .locals 29

    .line 117
    new-instance v0, Lwjp;

    const/high16 v27, 0x3f000000    # 0.5f

    const/high16 v28, 0x40000000    # 2.0f

    const v1, 0x3f19999a    # 0.6f

    const/high16 v2, 0x3f800000    # 1.0f

    const/high16 v3, 0x3f800000    # 1.0f

    const/high16 v4, 0x41f00000    # 30.0f

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/high16 v7, 0x3f800000    # 1.0f

    const/4 v8, 0x1

    const/4 v9, 0x0

    const/high16 v10, 0x42200000    # 40.0f

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    const/high16 v15, 0x41f00000    # 30.0f

    const/high16 v16, 0x3f800000    # 1.0f

    const/high16 v17, 0x41a00000    # 20.0f

    const/high16 v19, 0x3f000000    # 0.5f

    const/high16 v20, 0x42400000    # 48.0f

    const/high16 v21, 0x41800000    # 16.0f

    const v22, 0x3d4ccccd    # 0.05f

    const/high16 v23, 0x41000000    # 8.0f

    const v24, 0x3f99999a    # 1.2f

    const/high16 v25, 0x3fc00000    # 1.5f

    const/high16 v26, 0x40c00000    # 6.0f

    move/from16 v18, v17

    invoke-direct/range {v0 .. v28}, Lwjp;-><init>(FFFFZFFZFFFFFFFFFFFFFFFFFFFF)V

    move-object v1, v0

    move-object/from16 v0, p0

    .line 118
    invoke-direct {v0, v1}, Lwlb;-><init>(Lwjp;)V

    return-void
.end method

.method public constructor <init>(Lwjp;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget v0, p1, Lwjp;->a:F

    .line 5
    .line 6
    iput v0, p0, Lwlb;->a:F

    .line 7
    .line 8
    iget v0, p1, Lwjp;->b:F

    .line 9
    .line 10
    iput v0, p0, Lwlb;->b:F

    .line 11
    .line 12
    iget v0, p1, Lwjp;->c:F

    .line 13
    .line 14
    iput v0, p0, Lwlb;->c:F

    .line 15
    .line 16
    iget v0, p1, Lwjp;->d:F

    .line 17
    .line 18
    iput v0, p0, Lwlb;->d:F

    .line 19
    .line 20
    iget-boolean v0, p1, Lwjp;->e:Z

    .line 21
    .line 22
    iput-boolean v0, p0, Lwlb;->e:Z

    .line 23
    .line 24
    iget v0, p1, Lwjp;->f:F

    .line 25
    .line 26
    iput v0, p0, Lwlb;->f:F

    .line 27
    .line 28
    iget v0, p1, Lwjp;->g:F

    .line 29
    .line 30
    iput v0, p0, Lwlb;->g:F

    .line 31
    .line 32
    iget-boolean v0, p1, Lwjp;->h:Z

    .line 33
    .line 34
    iput-boolean v0, p0, Lwlb;->h:Z

    .line 35
    .line 36
    iget v0, p1, Lwjp;->i:F

    .line 37
    .line 38
    iput v0, p0, Lwlb;->i:F

    .line 39
    .line 40
    iget v0, p1, Lwjp;->j:F

    .line 41
    .line 42
    iput v0, p0, Lwlb;->j:F

    .line 43
    .line 44
    iget v0, p1, Lwjp;->k:F

    .line 45
    .line 46
    iput v0, p0, Lwlb;->k:F

    .line 47
    .line 48
    iget v0, p1, Lwjp;->l:F

    .line 49
    .line 50
    iput v0, p0, Lwlb;->l:F

    .line 51
    .line 52
    iget v0, p1, Lwjp;->m:F

    .line 53
    .line 54
    iput v0, p0, Lwlb;->m:F

    .line 55
    .line 56
    iget v0, p1, Lwjp;->n:F

    .line 57
    .line 58
    iput v0, p0, Lwlb;->n:F

    .line 59
    .line 60
    iget v0, p1, Lwjp;->o:F

    .line 61
    .line 62
    iput v0, p0, Lwlb;->o:F

    .line 63
    .line 64
    iget v0, p1, Lwjp;->p:F

    .line 65
    .line 66
    iput v0, p0, Lwlb;->p:F

    .line 67
    .line 68
    iget v0, p1, Lwjp;->q:F

    .line 69
    .line 70
    iput v0, p0, Lwlb;->q:F

    .line 71
    .line 72
    iget v0, p1, Lwjp;->r:F

    .line 73
    .line 74
    iput v0, p0, Lwlb;->r:F

    .line 75
    .line 76
    iget v0, p1, Lwjp;->s:F

    .line 77
    .line 78
    iput v0, p0, Lwlb;->s:F

    .line 79
    .line 80
    iget v0, p1, Lwjp;->t:F

    .line 81
    .line 82
    iput v0, p0, Lwlb;->t:F

    .line 83
    .line 84
    iget v0, p1, Lwjp;->u:F

    .line 85
    .line 86
    iput v0, p0, Lwlb;->u:F

    .line 87
    .line 88
    iget v0, p1, Lwjp;->v:F

    .line 89
    .line 90
    iput v0, p0, Lwlb;->v:F

    .line 91
    .line 92
    iget v0, p1, Lwjp;->w:F

    .line 93
    .line 94
    iput v0, p0, Lwlb;->w:F

    .line 95
    .line 96
    iget v0, p1, Lwjp;->x:F

    .line 97
    .line 98
    iput v0, p0, Lwlb;->x:F

    .line 99
    .line 100
    iget v0, p1, Lwjp;->y:F

    .line 101
    .line 102
    iput v0, p0, Lwlb;->y:F

    .line 103
    .line 104
    iget v0, p1, Lwjp;->z:F

    .line 105
    .line 106
    iput v0, p0, Lwlb;->z:F

    .line 107
    .line 108
    iget v0, p1, Lwjp;->A:F

    .line 109
    .line 110
    iput v0, p0, Lwlb;->A:F

    .line 111
    .line 112
    iget p1, p1, Lwjp;->B:F

    .line 113
    .line 114
    iput p1, p0, Lwlb;->B:F

    .line 115
    .line 116
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lwlb;->a:F

    .line 3
    .line 4
    iput v0, p0, Lwlb;->b:F

    .line 5
    .line 6
    const/high16 v0, 0x3f800000    # 1.0f

    .line 7
    .line 8
    iput v0, p0, Lwlb;->c:F

    .line 9
    .line 10
    return-void
.end method
