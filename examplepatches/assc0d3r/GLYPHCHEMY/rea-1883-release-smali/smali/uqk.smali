.class final Luqk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:I

.field private final b:I


# direct methods
.method public constructor <init>(II)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    and-int/lit16 v0, p1, 0x3fff

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    move v0, v1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    move v0, v2

    .line 13
    :goto_0
    const-string v3, "%s expected to have the %s least significant bits equal to 0"

    .line 14
    .line 15
    const/16 v4, 0xe

    .line 16
    .line 17
    invoke-static {v0, v3, p1, v4}, Lwcs;->bn(ZLjava/lang/String;II)V

    .line 18
    .line 19
    .line 20
    add-int/lit16 v0, p1, 0x3fff

    .line 21
    .line 22
    if-le v0, p2, :cond_1

    .line 23
    .line 24
    move v1, v2

    .line 25
    :cond_1
    const-string v2, "%s expected to be at least %s"

    .line 26
    .line 27
    invoke-static {v1, v2, p2, v0}, Lwcs;->bn(ZLjava/lang/String;II)V

    .line 28
    .line 29
    .line 30
    iput p1, p0, Luqk;->a:I

    .line 31
    .line 32
    iput p2, p0, Luqk;->b:I

    .line 33
    .line 34
    return-void
.end method

.method static b(I)Lukj;
    .locals 4

    .line 1
    new-instance v0, Luki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Luki;->d(Z)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Luki;->b(Z)V

    .line 11
    .line 12
    .line 13
    and-int/lit8 v2, p0, 0x8

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    if-lez v2, :cond_0

    .line 17
    .line 18
    move v2, v3

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move v2, v1

    .line 21
    :goto_0
    invoke-virtual {v0, v2}, Luki;->e(Z)V

    .line 22
    .line 23
    .line 24
    and-int/lit8 v2, p0, 0x10

    .line 25
    .line 26
    if-lez v2, :cond_1

    .line 27
    .line 28
    move v2, v3

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    move v2, v1

    .line 31
    :goto_1
    invoke-virtual {v0, v2}, Luki;->c(Z)V

    .line 32
    .line 33
    .line 34
    and-int/lit8 v2, p0, 0x20

    .line 35
    .line 36
    if-lez v2, :cond_2

    .line 37
    .line 38
    move v2, v3

    .line 39
    goto :goto_2

    .line 40
    :cond_2
    move v2, v1

    .line 41
    :goto_2
    invoke-virtual {v0, v2}, Luki;->d(Z)V

    .line 42
    .line 43
    .line 44
    and-int/lit8 p0, p0, 0x40

    .line 45
    .line 46
    if-lez p0, :cond_3

    .line 47
    .line 48
    move v1, v3

    .line 49
    :cond_3
    invoke-virtual {v0, v1}, Luki;->b(Z)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0}, Luki;->a()Lukj;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0
.end method


# virtual methods
.method final a(Lukj;I)I
    .locals 3

    .line 1
    check-cast p1, Luja;

    .line 2
    .line 3
    iget-boolean v0, p1, Luja;->a:Z

    .line 4
    .line 5
    iget v1, p0, Luqk;->a:I

    .line 6
    .line 7
    or-int/2addr p2, v1

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    or-int/lit8 p2, p2, 0x8

    .line 11
    .line 12
    :cond_0
    iget-boolean v0, p1, Luja;->b:Z

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    or-int/lit8 p2, p2, 0x10

    .line 17
    .line 18
    :cond_1
    iget-boolean v0, p1, Luja;->c:Z

    .line 19
    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    or-int/lit8 p2, p2, 0x20

    .line 23
    .line 24
    :cond_2
    iget-boolean p1, p1, Luja;->d:Z

    .line 25
    .line 26
    if-eqz p1, :cond_3

    .line 27
    .line 28
    or-int/lit8 p2, p2, 0x40

    .line 29
    .line 30
    :cond_3
    if-lt p2, v1, :cond_4

    .line 31
    .line 32
    iget p1, p0, Luqk;->b:I

    .line 33
    .line 34
    if-gt p2, p1, :cond_4

    .line 35
    .line 36
    return p2

    .line 37
    :cond_4
    new-instance p1, Lwsr;

    .line 38
    .line 39
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    const/4 v0, 0x3

    .line 44
    new-array v0, v0, [Ljava/lang/Object;

    .line 45
    .line 46
    const/4 v2, 0x0

    .line 47
    aput-object p2, v0, v2

    .line 48
    .line 49
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    const/4 v1, 0x1

    .line 54
    aput-object p2, v0, v1

    .line 55
    .line 56
    iget p0, p0, Luqk;->b:I

    .line 57
    .line 58
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    const/4 p2, 0x2

    .line 63
    aput-object p0, v0, p2

    .line 64
    .line 65
    const-string p0, "Invalid job ID: %d. The valid range is between %d and %d"

    .line 66
    .line 67
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-direct {p1, p0}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw p1
.end method
