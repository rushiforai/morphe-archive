.class public final Lpck;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnil;


# static fields
.field private static final D:Lbmv;

.field private static final E:Ljava/lang/Object;


# instance fields
.field public A:Z

.field public B:I

.field public C:I

.field public a:Ljava/lang/Object;

.field public b:Landroid/view/inputmethod/EditorInfo;

.field public c:Z

.field public d:Lqge;

.field public e:Lpgc;

.field public f:I

.field public g:I

.field public h:I

.field public i:Lojj;

.field public j:Lozm;

.field public k:Z

.field public l:Z

.field public m:I

.field public n:J

.field public o:[Landroid/view/inputmethod/CompletionInfo;

.field public p:Ljava/lang/CharSequence;

.field public q:I

.field public r:Z

.field public s:Ljava/util/List;

.field public t:Lozm;

.field public u:I

.field public v:I

.field public w:J

.field public x:Z

.field public y:Lqec;

.field public z:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lbmx;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lbmx;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lpck;->D:Lbmv;

    .line 9
    .line 10
    new-instance v0, Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lpck;->E:Ljava/lang/Object;

    .line 16
    .line 17
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lpck;->l:Z

    .line 6
    .line 7
    return-void
.end method

.method public static a(Ljava/util/List;Lozm;ZLjava/lang/Object;)Lpck;
    .locals 1

    .line 1
    const/16 v0, 0x9

    .line 2
    .line 3
    invoke-static {v0, p3}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 4
    .line 5
    .line 6
    move-result-object p3

    .line 7
    iput-object p0, p3, Lpck;->s:Ljava/util/List;

    .line 8
    .line 9
    iput-object p1, p3, Lpck;->t:Lozm;

    .line 10
    .line 11
    iput-boolean p2, p3, Lpck;->r:Z

    .line 12
    .line 13
    return-object p3
.end method

.method public static b(Ljava/lang/CharSequence;Ljava/lang/Object;)Lpck;
    .locals 1

    .line 1
    const/16 v0, 0x1b

    .line 2
    .line 3
    invoke-static {v0, p1}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iput-object p0, p1, Lpck;->p:Ljava/lang/CharSequence;

    .line 8
    .line 9
    return-object p1
.end method

.method public static c(Lojj;Ljava/lang/Object;)Lpck;
    .locals 1

    .line 1
    const/16 v0, 0xf

    .line 2
    .line 3
    invoke-static {v0, p1}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iput-object p0, p1, Lpck;->i:Lojj;

    .line 8
    .line 9
    return-object p1
.end method

.method public static d(IILjava/lang/CharSequence;Ljava/lang/Object;)Lpck;
    .locals 1

    .line 1
    const/16 v0, 0x18

    .line 2
    .line 3
    invoke-static {v0, p3}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 4
    .line 5
    .line 6
    move-result-object p3

    .line 7
    iput p0, p3, Lpck;->u:I

    .line 8
    .line 9
    iput p1, p3, Lpck;->v:I

    .line 10
    .line 11
    iput-object p2, p3, Lpck;->p:Ljava/lang/CharSequence;

    .line 12
    .line 13
    return-object p3
.end method

.method public static f(Lojj;Ljava/lang/Object;)Lpck;
    .locals 1

    .line 1
    const/16 v0, 0xd

    .line 2
    .line 3
    invoke-static {v0, p1}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iput-object p0, p1, Lpck;->i:Lojj;

    .line 8
    .line 9
    return-object p1
.end method

.method public static g(ZLjava/lang/Object;)Lpck;
    .locals 1

    .line 1
    const/4 v0, 0x6

    .line 2
    invoke-static {v0, p1}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 3
    .line 4
    .line 5
    move-result-object p1

    .line 6
    iput-boolean p0, p1, Lpck;->r:Z

    .line 7
    .line 8
    return-object p1
.end method

.method public static h(ILjava/lang/Object;)Lpck;
    .locals 1

    .line 1
    sget-object v0, Lpck;->D:Lbmv;

    .line 2
    .line 3
    invoke-interface {v0}, Lbmv;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lpck;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lpck;

    .line 12
    .line 13
    invoke-direct {v0}, Lpck;-><init>()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iput p0, v0, Lpck;->B:I

    .line 17
    .line 18
    iput-object p1, v0, Lpck;->a:Ljava/lang/Object;

    .line 19
    .line 20
    return-object v0
.end method

.method public static i(Ljava/lang/CharSequence;ILjava/lang/Object;)Lpck;
    .locals 1

    .line 1
    const/16 v0, 0xb

    .line 2
    .line 3
    invoke-static {v0, p2}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    iput-object p0, p2, Lpck;->p:Ljava/lang/CharSequence;

    .line 8
    .line 9
    iput p1, p2, Lpck;->C:I

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    iput p0, p2, Lpck;->q:I

    .line 13
    .line 14
    return-object p2
.end method

.method public static j(Ljava/lang/CharSequence;Ljava/lang/Object;)Lpck;
    .locals 1

    .line 1
    const/4 v0, 0x5

    .line 2
    invoke-static {v0, p1}, Lpck;->h(ILjava/lang/Object;)Lpck;

    .line 3
    .line 4
    .line 5
    move-result-object p1

    .line 6
    iput-object p0, p1, Lpck;->p:Ljava/lang/CharSequence;

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    iput p0, p1, Lpck;->q:I

    .line 10
    .line 11
    return-object p1
.end method


# virtual methods
.method public final e()V
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    iput v0, p0, Lpck;->B:I

    .line 3
    .line 4
    sget-object v1, Lpck;->E:Ljava/lang/Object;

    .line 5
    .line 6
    iput-object v1, p0, Lpck;->a:Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-object v1, p0, Lpck;->b:Landroid/view/inputmethod/EditorInfo;

    .line 10
    .line 11
    iput-object v1, p0, Lpck;->d:Lqge;

    .line 12
    .line 13
    iput-object v1, p0, Lpck;->e:Lpgc;

    .line 14
    .line 15
    const/4 v2, -0x1

    .line 16
    iput v2, p0, Lpck;->f:I

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    iput v2, p0, Lpck;->g:I

    .line 20
    .line 21
    iput v2, p0, Lpck;->h:I

    .line 22
    .line 23
    iput-object v1, p0, Lpck;->i:Lojj;

    .line 24
    .line 25
    iput-object v1, p0, Lpck;->j:Lozm;

    .line 26
    .line 27
    iput-boolean v2, p0, Lpck;->k:Z

    .line 28
    .line 29
    iput v2, p0, Lpck;->m:I

    .line 30
    .line 31
    const-wide/16 v3, 0x0

    .line 32
    .line 33
    iput-wide v3, p0, Lpck;->n:J

    .line 34
    .line 35
    iput-object v1, p0, Lpck;->o:[Landroid/view/inputmethod/CompletionInfo;

    .line 36
    .line 37
    iput-object v1, p0, Lpck;->p:Ljava/lang/CharSequence;

    .line 38
    .line 39
    iput v2, p0, Lpck;->q:I

    .line 40
    .line 41
    iput v0, p0, Lpck;->C:I

    .line 42
    .line 43
    iput-boolean v2, p0, Lpck;->r:Z

    .line 44
    .line 45
    iput-object v1, p0, Lpck;->s:Ljava/util/List;

    .line 46
    .line 47
    iput-object v1, p0, Lpck;->t:Lozm;

    .line 48
    .line 49
    iput v2, p0, Lpck;->u:I

    .line 50
    .line 51
    iput v2, p0, Lpck;->v:I

    .line 52
    .line 53
    iput-wide v3, p0, Lpck;->w:J

    .line 54
    .line 55
    iput-boolean v2, p0, Lpck;->x:Z

    .line 56
    .line 57
    sget-object v1, Lqec;->a:Lqec;

    .line 58
    .line 59
    iput-object v1, p0, Lpck;->y:Lqec;

    .line 60
    .line 61
    iput-boolean v2, p0, Lpck;->z:Z

    .line 62
    .line 63
    iput-boolean v2, p0, Lpck;->A:Z

    .line 64
    .line 65
    iput-boolean v0, p0, Lpck;->l:Z

    .line 66
    .line 67
    sget-object v0, Lpck;->D:Lbmv;

    .line 68
    .line 69
    invoke-interface {v0, p0}, Lbmv;->b(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    return-void
.end method
