.class public final Lbwo;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private a:I

.field private b:I

.field private c:I

.field private final d:Lgdv;

.field private e:Lgdv;

.field private f:Lgdv;


# direct methods
.method public constructor <init>(Lgdv;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lbwo;->a:I

    .line 6
    .line 7
    iput-object p1, p0, Lbwo;->d:Lgdv;

    .line 8
    .line 9
    iput-object p1, p0, Lbwo;->e:Lgdv;

    .line 10
    .line 11
    return-void
.end method

.method private static e(I)Z
    .locals 1

    .line 1
    const v0, 0xfe0f

    .line 2
    .line 3
    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method private final f()Z
    .locals 4

    .line 1
    iget-object v0, p0, Lbwo;->e:Lgdv;

    .line 2
    .line 3
    iget-object v0, v0, Lgdv;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lbwm;

    .line 6
    .line 7
    invoke-virtual {v0}, Lbwm;->e()Lcmo;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x6

    .line 12
    invoke-virtual {v0, v1}, Lcmo;->a(I)I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    const/4 v2, 0x1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    iget-object v3, v0, Lcmo;->b:Ljava/nio/ByteBuffer;

    .line 20
    .line 21
    iget v0, v0, Lcmo;->a:I

    .line 22
    .line 23
    add-int/2addr v1, v0

    .line 24
    invoke-virtual {v3, v1}, Ljava/nio/ByteBuffer;->get(I)B

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-nez v0, :cond_1

    .line 29
    .line 30
    :cond_0
    iget p0, p0, Lbwo;->b:I

    .line 31
    .line 32
    invoke-static {p0}, Lbwo;->e(I)Z

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-nez p0, :cond_1

    .line 37
    .line 38
    const/4 v2, 0x0

    .line 39
    :cond_1
    return v2
.end method

.method private final g()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput v0, p0, Lbwo;->a:I

    .line 3
    .line 4
    iget-object v0, p0, Lbwo;->d:Lgdv;

    .line 5
    .line 6
    iput-object v0, p0, Lbwo;->e:Lgdv;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput v0, p0, Lbwo;->c:I

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(I)I
    .locals 4

    .line 1
    iget-object v0, p0, Lbwo;->e:Lgdv;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lgdv;->e(I)Lgdv;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget v1, p0, Lbwo;->a:I

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    const/4 v3, 0x2

    .line 11
    if-eq v1, v3, :cond_1

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-direct {p0}, Lbwo;->g()V

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_0
    iput v3, p0, Lbwo;->a:I

    .line 20
    .line 21
    iput-object v0, p0, Lbwo;->e:Lgdv;

    .line 22
    .line 23
    iput v2, p0, Lbwo;->c:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    if-eqz v0, :cond_2

    .line 27
    .line 28
    iput-object v0, p0, Lbwo;->e:Lgdv;

    .line 29
    .line 30
    iget v0, p0, Lbwo;->c:I

    .line 31
    .line 32
    add-int/2addr v0, v2

    .line 33
    iput v0, p0, Lbwo;->c:I

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_2
    const v0, 0xfe0e

    .line 37
    .line 38
    .line 39
    if-ne p1, v0, :cond_3

    .line 40
    .line 41
    invoke-direct {p0}, Lbwo;->g()V

    .line 42
    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_3
    invoke-static {p1}, Lbwo;->e(I)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_6

    .line 50
    .line 51
    iget-object v0, p0, Lbwo;->e:Lgdv;

    .line 52
    .line 53
    iget-object v1, v0, Lgdv;->a:Ljava/lang/Object;

    .line 54
    .line 55
    if-eqz v1, :cond_7

    .line 56
    .line 57
    iget v1, p0, Lbwo;->c:I

    .line 58
    .line 59
    const/4 v3, 0x3

    .line 60
    if-ne v1, v2, :cond_5

    .line 61
    .line 62
    invoke-direct {p0}, Lbwo;->f()Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_4

    .line 67
    .line 68
    iget-object v0, p0, Lbwo;->e:Lgdv;

    .line 69
    .line 70
    iput-object v0, p0, Lbwo;->f:Lgdv;

    .line 71
    .line 72
    invoke-direct {p0}, Lbwo;->g()V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_4
    invoke-direct {p0}, Lbwo;->g()V

    .line 77
    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_5
    iput-object v0, p0, Lbwo;->f:Lgdv;

    .line 81
    .line 82
    invoke-direct {p0}, Lbwo;->g()V

    .line 83
    .line 84
    .line 85
    :cond_6
    :goto_0
    move v2, v3

    .line 86
    goto :goto_1

    .line 87
    :cond_7
    invoke-direct {p0}, Lbwo;->g()V

    .line 88
    .line 89
    .line 90
    :goto_1
    iput p1, p0, Lbwo;->b:I

    .line 91
    .line 92
    return v2
.end method

.method public final b()Lbwm;
    .locals 0

    .line 1
    iget-object p0, p0, Lbwo;->e:Lgdv;

    .line 2
    .line 3
    iget-object p0, p0, Lgdv;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Lbwm;

    .line 6
    .line 7
    return-object p0
.end method

.method final c()Lbwm;
    .locals 0

    .line 1
    iget-object p0, p0, Lbwo;->f:Lgdv;

    .line 2
    .line 3
    iget-object p0, p0, Lgdv;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Lbwm;

    .line 6
    .line 7
    return-object p0
.end method

.method public final d()Z
    .locals 3

    .line 1
    iget v0, p0, Lbwo;->a:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ne v0, v1, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lbwo;->e:Lgdv;

    .line 8
    .line 9
    iget-object v0, v0, Lgdv;->a:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    iget v0, p0, Lbwo;->c:I

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    if-gt v0, v1, :cond_0

    .line 17
    .line 18
    invoke-direct {p0}, Lbwo;->f()Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_1

    .line 23
    .line 24
    :cond_0
    move v2, v1

    .line 25
    :cond_1
    return v2
.end method
