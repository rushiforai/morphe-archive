.class final Lmyb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmum;


# instance fields
.field final synthetic a:I

.field final synthetic b:Lmyf;

.field private c:Lmuo;


# direct methods
.method public constructor <init>(Lmyf;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmyb;->a:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmyb;->b:Lmyf;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lmvd;)Lmvd;
    .locals 4

    .line 1
    iget-object v0, p0, Lmyb;->c:Lmuo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lmyb;->b:Lmyf;

    .line 6
    .line 7
    iget-object v1, v1, Lmyf;->j:Lmuo;

    .line 8
    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    invoke-interface {v0}, Lmuo;->D()V

    .line 12
    .line 13
    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lmyb;->c:Lmuo;

    .line 16
    .line 17
    iget-object v1, p0, Lmyb;->b:Lmyf;

    .line 18
    .line 19
    iget-object v2, v1, Lmyf;->j:Lmuo;

    .line 20
    .line 21
    if-eqz v2, :cond_2

    .line 22
    .line 23
    iget-boolean p0, v1, Lmyf;->n:Z

    .line 24
    .line 25
    if-nez p0, :cond_1

    .line 26
    .line 27
    invoke-virtual {v1}, Lmyf;->w()Ljava/util/List;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-virtual {v1, p0}, Lmyf;->E(Ljava/util/List;)V

    .line 32
    .line 33
    .line 34
    :cond_1
    invoke-interface {v2, p1}, Lmuo;->C(Lmvd;)I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    invoke-interface {v2}, Lmuo;->c()I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    goto :goto_1

    .line 43
    :cond_2
    iget-object v2, v1, Lmyf;->g:Lmxq;

    .line 44
    .line 45
    iget p0, p0, Lmyb;->a:I

    .line 46
    .line 47
    invoke-virtual {v2, p0}, Lmxq;->b(I)I

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    invoke-virtual {v1}, Lmyf;->w()Ljava/util/List;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    if-ge v2, p0, :cond_3

    .line 64
    .line 65
    move v3, v2

    .line 66
    goto :goto_0

    .line 67
    :cond_3
    add-int/lit8 v3, v2, -0x1

    .line 68
    .line 69
    :goto_0
    if-ge v2, p0, :cond_4

    .line 70
    .line 71
    add-int/lit8 v2, v2, 0x1

    .line 72
    .line 73
    :cond_4
    move p0, v3

    .line 74
    :goto_1
    iget-object v3, v1, Lmyf;->g:Lmxq;

    .line 75
    .line 76
    invoke-virtual {v3, v2}, Lmxq;->f(I)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v1, p1}, Lmyf;->B(Lmvd;)V

    .line 80
    .line 81
    .line 82
    iget-object p1, p1, Lmvd;->b:Ljava/lang/String;

    .line 83
    .line 84
    const/4 v2, 0x0

    .line 85
    invoke-virtual {v1, p1, p0, v2}, Lmyf;->x(Ljava/lang/String;IZ)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v1}, Lmyf;->G()V

    .line 89
    .line 90
    .line 91
    return-object v0
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmyb;->c:Lmuo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lmuo;->D()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmyb;->c:Lmuo;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final c(Lmvd;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmyb;->b:Lmyf;

    .line 2
    .line 3
    iget-object v1, v0, Lmyf;->j:Lmuo;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Lmyf;->w()Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {v0, v2}, Lmyf;->E(Ljava/util/List;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {v1, p1}, Lmuo;->E(Lmvd;)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Lmyb;->c:Lmuo;

    .line 18
    .line 19
    :cond_0
    return-void
.end method
