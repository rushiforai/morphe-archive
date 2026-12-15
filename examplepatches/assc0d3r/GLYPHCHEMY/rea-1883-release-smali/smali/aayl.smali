.class final Laayl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laayx;


# static fields
.field public static final a:[I

.field public static final b:Lsun/misc/Unsafe;


# instance fields
.field private final c:[I

.field private final d:[Ljava/lang/Object;

.field private final e:I

.field private final f:I

.field private final g:Laayi;

.field private final h:Z

.field private final i:Z

.field private final j:[I

.field private final k:I

.field private final l:I

.field private final m:Laazi;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [I

    .line 3
    .line 4
    sput-object v0, Laayl;->a:[I

    .line 5
    .line 6
    invoke-static {}, Laazn;->f()Lsun/misc/Unsafe;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    sput-object v0, Laayl;->b:Lsun/misc/Unsafe;

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>([I[Ljava/lang/Object;IILaayi;[IIILaazi;Laatr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laayl;->c:[I

    .line 5
    .line 6
    iput-object p2, p0, Laayl;->d:[Ljava/lang/Object;

    .line 7
    .line 8
    iput p3, p0, Laayl;->e:I

    .line 9
    .line 10
    iput p4, p0, Laayl;->f:I

    .line 11
    .line 12
    instance-of p1, p5, Laaxe;

    .line 13
    .line 14
    iput-boolean p1, p0, Laayl;->i:Z

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    if-eqz p10, :cond_0

    .line 18
    .line 19
    instance-of p2, p5, Laaxc;

    .line 20
    .line 21
    if-eqz p2, :cond_0

    .line 22
    .line 23
    const/4 p1, 0x1

    .line 24
    :cond_0
    iput-boolean p1, p0, Laayl;->h:Z

    .line 25
    .line 26
    iput-object p6, p0, Laayl;->j:[I

    .line 27
    .line 28
    iput p7, p0, Laayl;->k:I

    .line 29
    .line 30
    iput p8, p0, Laayl;->l:I

    .line 31
    .line 32
    iput-object p9, p0, Laayl;->m:Laazi;

    .line 33
    .line 34
    iput-object p5, p0, Laayl;->g:Laayi;

    .line 35
    .line 36
    return-void
.end method

.method private static A(Ljava/lang/Object;)V
    .locals 2

    .line 1
    invoke-static {p0}, Laayl;->L(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 9
    .line 10
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const-string v1, "Mutating immutable message: "

    .line 19
    .line 20
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw v0
.end method

.method private final B(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 5

    .line 1
    invoke-direct {p0, p2, p3}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    invoke-direct {p0, p3}, Laayl;->s(I)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const v1, 0xfffff

    .line 12
    .line 13
    .line 14
    and-int/2addr v0, v1

    .line 15
    sget-object v1, Laayl;->b:Lsun/misc/Unsafe;

    .line 16
    .line 17
    int-to-long v2, v0

    .line 18
    invoke-virtual {v1, p2, v2, v3}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    if-eqz v0, :cond_4

    .line 23
    .line 24
    invoke-direct {p0, p3}, Laayl;->w(I)Laayx;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-direct {p0, p1, p3}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    if-nez v4, :cond_1

    .line 33
    .line 34
    invoke-static {v0}, Laayl;->L(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-nez v4, :cond_0

    .line 39
    .line 40
    invoke-virtual {v1, p1, v2, v3, v0}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    invoke-interface {p2}, Laayx;->e()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    invoke-interface {p2, v4, v0}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1, p1, v2, v3, v4}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    :goto_0
    invoke-direct {p0, p1, p3}, Laayl;->E(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    invoke-virtual {v1, p1, v2, v3}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    invoke-static {p0}, Laayl;->L(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result p3

    .line 66
    if-nez p3, :cond_2

    .line 67
    .line 68
    invoke-interface {p2}, Laayx;->e()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p3

    .line 72
    invoke-interface {p2, p3, p0}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v1, p1, v2, v3, p3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    move-object p0, p3

    .line 79
    :cond_2
    invoke-interface {p2, p0, v0}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    :cond_3
    :goto_1
    return-void

    .line 83
    :cond_4
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 84
    .line 85
    invoke-direct {p0, p3}, Laayl;->n(I)I

    .line 86
    .line 87
    .line 88
    move-result p0

    .line 89
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p2

    .line 93
    new-instance p3, Ljava/lang/StringBuilder;

    .line 94
    .line 95
    const-string v0, "Source subfield "

    .line 96
    .line 97
    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    const-string p0, " is present but null: "

    .line 104
    .line 105
    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    throw p1
.end method

.method private final C(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 6

    .line 1
    invoke-direct {p0, p3}, Laayl;->n(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0, p2, v0, p3}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    invoke-direct {p0, p3}, Laayl;->s(I)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    const v2, 0xfffff

    .line 16
    .line 17
    .line 18
    and-int/2addr v1, v2

    .line 19
    sget-object v2, Laayl;->b:Lsun/misc/Unsafe;

    .line 20
    .line 21
    int-to-long v3, v1

    .line 22
    invoke-virtual {v2, p2, v3, v4}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    if-eqz v1, :cond_4

    .line 27
    .line 28
    invoke-direct {p0, p3}, Laayl;->w(I)Laayx;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    invoke-direct {p0, p1, v0, p3}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    if-nez v5, :cond_1

    .line 37
    .line 38
    invoke-static {v1}, Laayl;->L(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v5

    .line 42
    if-nez v5, :cond_0

    .line 43
    .line 44
    invoke-virtual {v2, p1, v3, v4, v1}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    invoke-interface {p2}, Laayx;->e()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    invoke-interface {p2, v5, v1}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2, p1, v3, v4, v5}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    :goto_0
    invoke-direct {p0, p1, v0, p3}, Laayl;->F(Ljava/lang/Object;II)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_1
    invoke-virtual {v2, p1, v3, v4}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-static {p0}, Laayl;->L(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result p3

    .line 70
    if-nez p3, :cond_2

    .line 71
    .line 72
    invoke-interface {p2}, Laayx;->e()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p3

    .line 76
    invoke-interface {p2, p3, p0}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v2, p1, v3, v4, p3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    move-object p0, p3

    .line 83
    :cond_2
    invoke-interface {p2, p0, v1}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    :cond_3
    :goto_1
    return-void

    .line 87
    :cond_4
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 88
    .line 89
    invoke-direct {p0, p3}, Laayl;->n(I)I

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object p2

    .line 97
    new-instance p3, Ljava/lang/StringBuilder;

    .line 98
    .line 99
    const-string v0, "Source subfield "

    .line 100
    .line 101
    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    const-string p0, " is present but null: "

    .line 108
    .line 109
    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 110
    .line 111
    .line 112
    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    throw p1
.end method

.method private final D(Ljava/lang/Object;ILaawk;)V
    .locals 3

    .line 1
    const/high16 v0, 0x20000000

    .line 2
    .line 3
    and-int/2addr v0, p2

    .line 4
    const v1, 0xfffff

    .line 5
    .line 6
    .line 7
    and-int/2addr p2, v1

    .line 8
    int-to-long v1, p2

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p3}, Laawk;->u()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object p2, Laazn;->a:Laazm;

    .line 16
    .line 17
    invoke-virtual {p2, p1, v1, v2, p0}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-boolean p0, p0, Laayl;->i:Z

    .line 22
    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    invoke-virtual {p3}, Laawk;->t()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    sget-object p2, Laazn;->a:Laazm;

    .line 30
    .line 31
    invoke-virtual {p2, p1, v1, v2, p0}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    invoke-virtual {p3}, Laawk;->o()Laawg;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    sget-object p2, Laazn;->a:Laazm;

    .line 40
    .line 41
    invoke-virtual {p2, p1, v1, v2, p0}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    :goto_0
    return-void
.end method

.method private final E(Ljava/lang/Object;I)V
    .locals 4

    .line 1
    invoke-direct {p0, p2}, Laayl;->q(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const p2, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr p2, p0

    .line 9
    int-to-long v0, p2

    .line 10
    const-wide/32 v2, 0xfffff

    .line 11
    .line 12
    .line 13
    cmp-long p2, v0, v2

    .line 14
    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    ushr-int/lit8 p0, p0, 0x14

    .line 18
    .line 19
    sget-object p2, Laazn;->a:Laazm;

    .line 20
    .line 21
    invoke-virtual {p2, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    const/4 v3, 0x1

    .line 26
    shl-int/2addr v3, p0

    .line 27
    or-int/2addr v2, v3

    .line 28
    invoke-virtual {p2, p1, v0, v1, v2}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method private final F(Ljava/lang/Object;II)V
    .locals 2

    .line 1
    invoke-direct {p0, p3}, Laayl;->q(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const p3, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr p0, p3

    .line 9
    sget-object p3, Laazn;->a:Laazm;

    .line 10
    .line 11
    int-to-long v0, p0

    .line 12
    invoke-virtual {p3, p1, v0, v1, p2}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final G(Ljava/lang/Object;ILjava/lang/Object;)V
    .locals 3

    .line 1
    sget-object v0, Laayl;->b:Lsun/misc/Unsafe;

    .line 2
    .line 3
    invoke-direct {p0, p2}, Laayl;->s(I)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const v2, 0xfffff

    .line 8
    .line 9
    .line 10
    and-int/2addr v1, v2

    .line 11
    int-to-long v1, v1

    .line 12
    invoke-virtual {v0, p1, v1, v2, p3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    invoke-direct {p0, p1, p2}, Laayl;->E(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method private final H(Ljava/lang/Object;IILjava/lang/Object;)V
    .locals 3

    .line 1
    sget-object v0, Laayl;->b:Lsun/misc/Unsafe;

    .line 2
    .line 3
    invoke-direct {p0, p3}, Laayl;->s(I)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const v2, 0xfffff

    .line 8
    .line 9
    .line 10
    and-int/2addr v1, v2

    .line 11
    int-to-long v1, v1

    .line 12
    invoke-virtual {v0, p1, v1, v2, p4}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    invoke-direct {p0, p1, p2, p3}, Laayl;->F(Ljava/lang/Object;II)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method private final I(Ljava/lang/Object;Ljava/lang/Object;I)Z
    .locals 0

    .line 1
    invoke-direct {p0, p1, p3}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    invoke-direct {p0, p2, p3}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-ne p1, p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method private final J(Ljava/lang/Object;I)Z
    .locals 7

    .line 1
    invoke-direct {p0, p2}, Laayl;->q(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int v2, v0, v1

    .line 9
    .line 10
    int-to-long v2, v2

    .line 11
    const-wide/32 v4, 0xfffff

    .line 12
    .line 13
    .line 14
    cmp-long v4, v2, v4

    .line 15
    .line 16
    const/4 v5, 0x0

    .line 17
    const/4 v6, 0x1

    .line 18
    if-nez v4, :cond_2

    .line 19
    .line 20
    invoke-direct {p0, p2}, Laayl;->s(I)I

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    and-int/2addr v1, p2

    .line 25
    ushr-int/lit8 p2, p2, 0x14

    .line 26
    .line 27
    and-int/lit16 p2, p2, 0xff

    .line 28
    .line 29
    int-to-long v0, v1

    .line 30
    const-wide/16 v2, 0x0

    .line 31
    .line 32
    packed-switch p2, :pswitch_data_0

    .line 33
    .line 34
    .line 35
    invoke-direct {p0}, Laayl;->O()Z

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    return v5

    .line 40
    :pswitch_0
    sget-object p0, Laazn;->a:Laazm;

    .line 41
    .line 42
    invoke-virtual {p0, p1, v0, v1}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    if-eqz p0, :cond_3

    .line 47
    .line 48
    goto/16 :goto_0

    .line 49
    .line 50
    :pswitch_1
    sget-object p0, Laazn;->a:Laazm;

    .line 51
    .line 52
    invoke-virtual {p0, p1, v0, v1}, Laazm;->h(Ljava/lang/Object;J)J

    .line 53
    .line 54
    .line 55
    move-result-wide p0

    .line 56
    cmp-long p0, p0, v2

    .line 57
    .line 58
    if-eqz p0, :cond_3

    .line 59
    .line 60
    goto/16 :goto_0

    .line 61
    .line 62
    :pswitch_2
    sget-object p0, Laazn;->a:Laazm;

    .line 63
    .line 64
    invoke-virtual {p0, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    if-eqz p0, :cond_3

    .line 69
    .line 70
    goto/16 :goto_0

    .line 71
    .line 72
    :pswitch_3
    sget-object p0, Laazn;->a:Laazm;

    .line 73
    .line 74
    invoke-virtual {p0, p1, v0, v1}, Laazm;->h(Ljava/lang/Object;J)J

    .line 75
    .line 76
    .line 77
    move-result-wide p0

    .line 78
    cmp-long p0, p0, v2

    .line 79
    .line 80
    if-eqz p0, :cond_3

    .line 81
    .line 82
    goto/16 :goto_0

    .line 83
    .line 84
    :pswitch_4
    sget-object p0, Laazn;->a:Laazm;

    .line 85
    .line 86
    invoke-virtual {p0, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    if-eqz p0, :cond_3

    .line 91
    .line 92
    goto/16 :goto_0

    .line 93
    .line 94
    :pswitch_5
    sget-object p0, Laazn;->a:Laazm;

    .line 95
    .line 96
    invoke-virtual {p0, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    if-eqz p0, :cond_3

    .line 101
    .line 102
    goto/16 :goto_0

    .line 103
    .line 104
    :pswitch_6
    sget-object p0, Laazn;->a:Laazm;

    .line 105
    .line 106
    invoke-virtual {p0, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    if-eqz p0, :cond_3

    .line 111
    .line 112
    goto/16 :goto_0

    .line 113
    .line 114
    :pswitch_7
    sget-object p0, Laawg;->d:Laawg;

    .line 115
    .line 116
    sget-object p2, Laazn;->a:Laazm;

    .line 117
    .line 118
    invoke-virtual {p2, p1, v0, v1}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    invoke-virtual {p0, p1}, Laawg;->equals(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result p0

    .line 126
    if-nez p0, :cond_3

    .line 127
    .line 128
    goto/16 :goto_0

    .line 129
    .line 130
    :pswitch_8
    sget-object p0, Laazn;->a:Laazm;

    .line 131
    .line 132
    invoke-virtual {p0, p1, v0, v1}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    if-eqz p0, :cond_3

    .line 137
    .line 138
    goto/16 :goto_0

    .line 139
    .line 140
    :pswitch_9
    sget-object p2, Laazn;->a:Laazm;

    .line 141
    .line 142
    invoke-virtual {p2, p1, v0, v1}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    instance-of p2, p1, Ljava/lang/String;

    .line 147
    .line 148
    if-eqz p2, :cond_0

    .line 149
    .line 150
    check-cast p1, Ljava/lang/String;

    .line 151
    .line 152
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 153
    .line 154
    .line 155
    move-result p0

    .line 156
    if-nez p0, :cond_3

    .line 157
    .line 158
    goto/16 :goto_0

    .line 159
    .line 160
    :cond_0
    instance-of p2, p1, Laawg;

    .line 161
    .line 162
    if-eqz p2, :cond_1

    .line 163
    .line 164
    sget-object p0, Laawg;->d:Laawg;

    .line 165
    .line 166
    invoke-virtual {p0, p1}, Laawg;->equals(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    move-result p0

    .line 170
    if-nez p0, :cond_3

    .line 171
    .line 172
    goto/16 :goto_0

    .line 173
    .line 174
    :cond_1
    invoke-direct {p0}, Laayl;->O()Z

    .line 175
    .line 176
    .line 177
    move-result v5

    .line 178
    goto :goto_1

    .line 179
    :pswitch_a
    sget-object p0, Laazn;->a:Laazm;

    .line 180
    .line 181
    invoke-virtual {p0, p1, v0, v1}, Laazm;->f(Ljava/lang/Object;J)Z

    .line 182
    .line 183
    .line 184
    move-result v5

    .line 185
    goto :goto_1

    .line 186
    :pswitch_b
    sget-object p0, Laazn;->a:Laazm;

    .line 187
    .line 188
    invoke-virtual {p0, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 189
    .line 190
    .line 191
    move-result p0

    .line 192
    if-eqz p0, :cond_3

    .line 193
    .line 194
    goto :goto_0

    .line 195
    :pswitch_c
    sget-object p0, Laazn;->a:Laazm;

    .line 196
    .line 197
    invoke-virtual {p0, p1, v0, v1}, Laazm;->h(Ljava/lang/Object;J)J

    .line 198
    .line 199
    .line 200
    move-result-wide p0

    .line 201
    cmp-long p0, p0, v2

    .line 202
    .line 203
    if-eqz p0, :cond_3

    .line 204
    .line 205
    goto :goto_0

    .line 206
    :pswitch_d
    sget-object p0, Laazn;->a:Laazm;

    .line 207
    .line 208
    invoke-virtual {p0, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 209
    .line 210
    .line 211
    move-result p0

    .line 212
    if-eqz p0, :cond_3

    .line 213
    .line 214
    goto :goto_0

    .line 215
    :pswitch_e
    sget-object p0, Laazn;->a:Laazm;

    .line 216
    .line 217
    invoke-virtual {p0, p1, v0, v1}, Laazm;->h(Ljava/lang/Object;J)J

    .line 218
    .line 219
    .line 220
    move-result-wide p0

    .line 221
    cmp-long p0, p0, v2

    .line 222
    .line 223
    if-eqz p0, :cond_3

    .line 224
    .line 225
    goto :goto_0

    .line 226
    :pswitch_f
    sget-object p0, Laazn;->a:Laazm;

    .line 227
    .line 228
    invoke-virtual {p0, p1, v0, v1}, Laazm;->h(Ljava/lang/Object;J)J

    .line 229
    .line 230
    .line 231
    move-result-wide p0

    .line 232
    cmp-long p0, p0, v2

    .line 233
    .line 234
    if-eqz p0, :cond_3

    .line 235
    .line 236
    goto :goto_0

    .line 237
    :pswitch_10
    sget-object p0, Laazn;->a:Laazm;

    .line 238
    .line 239
    invoke-virtual {p0, p1, v0, v1}, Laazm;->b(Ljava/lang/Object;J)F

    .line 240
    .line 241
    .line 242
    move-result p0

    .line 243
    invoke-static {p0}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 244
    .line 245
    .line 246
    move-result p0

    .line 247
    if-eqz p0, :cond_3

    .line 248
    .line 249
    goto :goto_0

    .line 250
    :pswitch_11
    sget-object p0, Laazn;->a:Laazm;

    .line 251
    .line 252
    invoke-virtual {p0, p1, v0, v1}, Laazm;->a(Ljava/lang/Object;J)D

    .line 253
    .line 254
    .line 255
    move-result-wide p0

    .line 256
    invoke-static {p0, p1}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 257
    .line 258
    .line 259
    move-result-wide p0

    .line 260
    cmp-long p0, p0, v2

    .line 261
    .line 262
    if-eqz p0, :cond_3

    .line 263
    .line 264
    goto :goto_0

    .line 265
    :cond_2
    ushr-int/lit8 v0, v0, 0x14

    .line 266
    .line 267
    shl-int p0, v6, v0

    .line 268
    .line 269
    sget-object p2, Laazn;->a:Laazm;

    .line 270
    .line 271
    invoke-virtual {p2, p1, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 272
    .line 273
    .line 274
    move-result p1

    .line 275
    and-int/2addr p1, p0

    .line 276
    if-eqz p1, :cond_3

    .line 277
    .line 278
    :goto_0
    move v5, v6

    .line 279
    :cond_3
    :goto_1
    return v5

    .line 280
    nop

    .line 281
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private final K(Ljava/lang/Object;IIII)Z
    .locals 1

    .line 1
    const v0, 0xfffff

    .line 2
    .line 3
    .line 4
    if-ne p3, v0, :cond_0

    .line 5
    .line 6
    invoke-direct {p0, p1, p2}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    and-int/2addr p4, p5

    .line 12
    if-eqz p4, :cond_1

    .line 13
    .line 14
    const/4 p0, 0x1

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method private static L(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p0, Laaxe;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p0, Laaxe;

    .line 10
    .line 11
    invoke-virtual {p0}, Laaxe;->R()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const/4 p0, 0x1

    .line 17
    :goto_0
    return p0
.end method

.method private final M(Ljava/lang/Object;Ljava/lang/Object;I)Z
    .locals 2

    .line 1
    invoke-direct {p0, p3}, Laayl;->q(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const p3, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr p0, p3

    .line 9
    sget-object p3, Laazn;->a:Laazm;

    .line 10
    .line 11
    int-to-long v0, p0

    .line 12
    invoke-virtual {p3, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    invoke-virtual {p3, p2, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-ne p0, p1, :cond_0

    .line 21
    .line 22
    const/4 p0, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x0

    .line 25
    :goto_0
    return p0
.end method

.method private final N(Ljava/lang/Object;II)Z
    .locals 2

    .line 1
    invoke-direct {p0, p3}, Laayl;->q(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const p3, 0xfffff

    .line 6
    .line 7
    .line 8
    and-int/2addr p0, p3

    .line 9
    sget-object p3, Laazn;->a:Laazm;

    .line 10
    .line 11
    int-to-long v0, p0

    .line 12
    invoke-virtual {p3, p1, v0, v1}, Laazm;->g(Ljava/lang/Object;J)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-ne p0, p2, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x1

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method private O()Z
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 4
    .line 5
    .line 6
    throw p0
.end method

.method private static final P([BIILaazq;Ljava/lang/Class;Laavt;)I
    .locals 2

    .line 1
    sget-object v0, Laazq;->a:Laazq;

    .line 2
    .line 3
    invoke-virtual {p3}, Laazq;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p3

    .line 7
    const/4 v0, 0x1

    .line 8
    packed-switch p3, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    :pswitch_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 12
    .line 13
    const-string p1, "unsupported field type."

    .line 14
    .line 15
    invoke-direct {p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw p0

    .line 19
    :pswitch_1
    invoke-static {p0, p1, p5}, Laavu;->o([BILaavt;)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    iget-wide p1, p5, Laavt;->b:J

    .line 24
    .line 25
    sget p3, Laawj;->l:I

    .line 26
    .line 27
    ushr-long p3, p1, v0

    .line 28
    .line 29
    const-wide/16 v0, 0x1

    .line 30
    .line 31
    and-long/2addr p1, v0

    .line 32
    neg-long p1, p1

    .line 33
    xor-long/2addr p3, p1

    .line 34
    invoke-static {p3, p4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iput-object p1, p5, Laavt;->c:Ljava/lang/Object;

    .line 39
    .line 40
    return p0

    .line 41
    :pswitch_2
    invoke-static {p0, p1, p5}, Laavu;->l([BILaavt;)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    iget p1, p5, Laavt;->a:I

    .line 46
    .line 47
    sget p2, Laawj;->l:I

    .line 48
    .line 49
    ushr-int/lit8 p2, p1, 0x1

    .line 50
    .line 51
    and-int/2addr p1, v0

    .line 52
    neg-int p1, p1

    .line 53
    xor-int/2addr p2, p1

    .line 54
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    iput-object p1, p5, Laavt;->c:Ljava/lang/Object;

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :pswitch_3
    invoke-static {p0, p1, p5}, Laavu;->b([BILaavt;)I

    .line 62
    .line 63
    .line 64
    move-result p0

    .line 65
    goto :goto_1

    .line 66
    :pswitch_4
    sget-object p3, Laayq;->a:Laayq;

    .line 67
    .line 68
    invoke-virtual {p3, p4}, Laayq;->b(Ljava/lang/Class;)Laayx;

    .line 69
    .line 70
    .line 71
    move-result-object p3

    .line 72
    invoke-static {p3, p0, p1, p2, p5}, Laavu;->f(Laayx;[BIILaavt;)I

    .line 73
    .line 74
    .line 75
    move-result p0

    .line 76
    goto :goto_1

    .line 77
    :pswitch_5
    invoke-static {p0, p1, p5}, Laavu;->j([BILaavt;)I

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    goto :goto_1

    .line 82
    :pswitch_6
    invoke-static {p0, p1, p5}, Laavu;->o([BILaavt;)I

    .line 83
    .line 84
    .line 85
    move-result p0

    .line 86
    iget-wide p1, p5, Laavt;->b:J

    .line 87
    .line 88
    const-wide/16 p3, 0x0

    .line 89
    .line 90
    cmp-long p1, p1, p3

    .line 91
    .line 92
    if-nez p1, :cond_0

    .line 93
    .line 94
    const/4 v0, 0x0

    .line 95
    :cond_0
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    iput-object p1, p5, Laavt;->c:Ljava/lang/Object;

    .line 100
    .line 101
    goto :goto_1

    .line 102
    :pswitch_7
    add-int/lit8 p2, p1, 0x4

    .line 103
    .line 104
    invoke-static {p0, p1}, Laavu;->c([BI)I

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    iput-object p0, p5, Laavt;->c:Ljava/lang/Object;

    .line 113
    .line 114
    goto :goto_0

    .line 115
    :pswitch_8
    add-int/lit8 p2, p1, 0x8

    .line 116
    .line 117
    invoke-static {p0, p1}, Laavu;->s([BI)J

    .line 118
    .line 119
    .line 120
    move-result-wide p0

    .line 121
    invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    iput-object p0, p5, Laavt;->c:Ljava/lang/Object;

    .line 126
    .line 127
    goto :goto_0

    .line 128
    :pswitch_9
    invoke-static {p0, p1, p5}, Laavu;->l([BILaavt;)I

    .line 129
    .line 130
    .line 131
    move-result p0

    .line 132
    iget p1, p5, Laavt;->a:I

    .line 133
    .line 134
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    iput-object p1, p5, Laavt;->c:Ljava/lang/Object;

    .line 139
    .line 140
    goto :goto_1

    .line 141
    :pswitch_a
    invoke-static {p0, p1, p5}, Laavu;->o([BILaavt;)I

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    iget-wide p1, p5, Laavt;->b:J

    .line 146
    .line 147
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    iput-object p1, p5, Laavt;->c:Ljava/lang/Object;

    .line 152
    .line 153
    goto :goto_1

    .line 154
    :pswitch_b
    add-int/lit8 p2, p1, 0x4

    .line 155
    .line 156
    invoke-static {p0, p1}, Laavu;->c([BI)I

    .line 157
    .line 158
    .line 159
    move-result p0

    .line 160
    invoke-static {p0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 161
    .line 162
    .line 163
    move-result p0

    .line 164
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    iput-object p0, p5, Laavt;->c:Ljava/lang/Object;

    .line 169
    .line 170
    goto :goto_0

    .line 171
    :pswitch_c
    add-int/lit8 p2, p1, 0x8

    .line 172
    .line 173
    invoke-static {p0, p1}, Laavu;->a([BI)D

    .line 174
    .line 175
    .line 176
    move-result-wide p0

    .line 177
    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    iput-object p0, p5, Laavt;->c:Ljava/lang/Object;

    .line 182
    .line 183
    :goto_0
    move p0, p2

    .line 184
    :goto_1
    return p0

    .line 185
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_0
        :pswitch_4
        :pswitch_3
        :pswitch_9
        :pswitch_9
        :pswitch_7
        :pswitch_8
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method

.method private final Q(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    invoke-direct {p0, p2}, Laayl;->n(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0, p2}, Laayl;->s(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const v2, 0xfffff

    .line 10
    .line 11
    .line 12
    and-int/2addr v1, v2

    .line 13
    sget-object v2, Laazn;->a:Laazm;

    .line 14
    .line 15
    int-to-long v3, v1

    .line 16
    invoke-virtual {v2, p1, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    if-eqz p1, :cond_2

    .line 21
    .line 22
    invoke-direct {p0, p2}, Laayl;->v(I)Laaxj;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    if-eqz v1, :cond_2

    .line 27
    .line 28
    check-cast p1, Laayf;

    .line 29
    .line 30
    invoke-direct {p0, p2}, Laayl;->x(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lzxb;

    .line 35
    .line 36
    iget-object p0, p0, Lzxb;->a:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result p2

    .line 50
    if-eqz p2, :cond_2

    .line 51
    .line 52
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    check-cast p2, Ljava/util/Map$Entry;

    .line 57
    .line 58
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    check-cast v2, Ljava/lang/Integer;

    .line 63
    .line 64
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    invoke-interface {v1, v2}, Laaxj;->a(I)Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-nez v2, :cond_1

    .line 73
    .line 74
    if-nez p3, :cond_0

    .line 75
    .line 76
    invoke-static {p4}, Laazi;->g(Ljava/lang/Object;)Laazj;

    .line 77
    .line 78
    .line 79
    move-result-object p3

    .line 80
    :cond_0
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    move-object v4, p0

    .line 89
    check-cast v4, Laegx;

    .line 90
    .line 91
    invoke-static {v4, v2, v3}, Lzxb;->t(Laegx;Ljava/lang/Object;Ljava/lang/Object;)I

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    sget-object v3, Laawg;->d:Laawg;

    .line 96
    .line 97
    new-array v3, v2, [B

    .line 98
    .line 99
    new-instance v4, Laawl;

    .line 100
    .line 101
    const/4 v5, 0x0

    .line 102
    invoke-direct {v4, v3, v5, v2}, Laawl;-><init>([BII)V

    .line 103
    .line 104
    .line 105
    :try_start_0
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object p2

    .line 113
    move-object v5, p0

    .line 114
    check-cast v5, Laegx;

    .line 115
    .line 116
    invoke-static {v4, v5, v2, p2}, Lzxb;->u(Laawo;Laegx;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 117
    .line 118
    .line 119
    invoke-virtual {v4}, Laawo;->O()V

    .line 120
    .line 121
    .line 122
    new-instance p2, Laawe;

    .line 123
    .line 124
    invoke-direct {p2, v3}, Laawe;-><init>([B)V

    .line 125
    .line 126
    .line 127
    invoke-static {p3, v0, p2}, Laazi;->b(Ljava/lang/Object;ILaawg;)V

    .line 128
    .line 129
    .line 130
    invoke-interface {p1}, Ljava/util/Iterator;->remove()V

    .line 131
    .line 132
    .line 133
    goto :goto_1

    .line 134
    :catch_0
    move-exception p0

    .line 135
    new-instance p1, Ljava/lang/RuntimeException;

    .line 136
    .line 137
    invoke-direct {p1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 138
    .line 139
    .line 140
    throw p1

    .line 141
    :cond_1
    :goto_1
    goto :goto_0

    .line 142
    :cond_2
    return-object p3
.end method

.method private static final R(ILjava/lang/Object;Lzxb;)V
    .locals 1

    .line 1
    instance-of v0, p1, Ljava/lang/String;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {p2, p0, p1}, Lzxb;->q(ILjava/lang/String;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    check-cast p1, Laawg;

    .line 12
    .line 13
    invoke-virtual {p2, p0, p1}, Lzxb;->b(ILaawg;)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method

.method static d(Ljava/lang/Object;)Laazj;
    .locals 2

    .line 1
    check-cast p0, Laaxe;

    .line 2
    .line 3
    iget-object v0, p0, Laaxe;->cR:Laazj;

    .line 4
    .line 5
    sget-object v1, Laazj;->a:Laazj;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    new-instance v0, Laazj;

    .line 10
    .line 11
    invoke-direct {v0}, Laazj;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Laaxe;->cR:Laazj;

    .line 15
    .line 16
    :cond_0
    return-object v0
.end method

.method public static f(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;
    .locals 6

    .line 1
    :try_start_0
    invoke-virtual {p0, p1}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/NoSuchFieldException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_1

    .line 6
    :catch_0
    move-exception v0

    .line 7
    invoke-virtual {p0}, Ljava/lang/Class;->getDeclaredFields()[Ljava/lang/reflect/Field;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    array-length v2, v1

    .line 12
    const/4 v3, 0x0

    .line 13
    :goto_0
    if-ge v3, v2, :cond_1

    .line 14
    .line 15
    aget-object v4, v1, v3

    .line 16
    .line 17
    invoke-virtual {v4}, Ljava/lang/reflect/Field;->getName()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    invoke-virtual {p1, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    if-eqz v5, :cond_0

    .line 26
    .line 27
    move-object p0, v4

    .line 28
    :goto_1
    return-object p0

    .line 29
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    new-instance v2, Ljava/lang/RuntimeException;

    .line 33
    .line 34
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-static {v1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    new-instance v3, Ljava/lang/StringBuilder;

    .line 43
    .line 44
    const-string v4, "Field "

    .line 45
    .line 46
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    const-string p1, " for "

    .line 53
    .line 54
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    const-string p0, " not found. Known fields are "

    .line 61
    .line 62
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-direct {v2, p0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 73
    .line 74
    .line 75
    throw v2
.end method

.method private final n(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Laayl;->c:[I

    .line 2
    .line 3
    aget p0, p0, p1

    .line 4
    .line 5
    return p0
.end method

.method private static o(Ljava/lang/Object;J)I
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Laazn;->d(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ljava/lang/Integer;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method private final p(I)I
    .locals 1

    .line 1
    iget v0, p0, Laayl;->e:I

    .line 2
    .line 3
    if-lt p1, v0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Laayl;->f:I

    .line 6
    .line 7
    if-gt p1, v0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-direct {p0, p1, v0}, Laayl;->r(II)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, -0x1

    .line 16
    :goto_0
    return p0
.end method

.method private final q(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Laayl;->c:[I

    .line 2
    .line 3
    add-int/lit8 p1, p1, 0x2

    .line 4
    .line 5
    aget p0, p0, p1

    .line 6
    .line 7
    return p0
.end method

.method private final r(II)I
    .locals 5

    .line 1
    iget-object v0, p0, Laayl;->c:[I

    .line 2
    .line 3
    array-length v0, v0

    .line 4
    div-int/lit8 v0, v0, 0x3

    .line 5
    .line 6
    const/4 v1, -0x1

    .line 7
    add-int/2addr v0, v1

    .line 8
    :goto_0
    if-gt p2, v0, :cond_2

    .line 9
    .line 10
    add-int v2, v0, p2

    .line 11
    .line 12
    ushr-int/lit8 v2, v2, 0x1

    .line 13
    .line 14
    mul-int/lit8 v3, v2, 0x3

    .line 15
    .line 16
    invoke-direct {p0, v3}, Laayl;->n(I)I

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    if-ne p1, v4, :cond_0

    .line 21
    .line 22
    move v1, v3

    .line 23
    goto :goto_2

    .line 24
    :cond_0
    if-ge p1, v4, :cond_1

    .line 25
    .line 26
    add-int/lit8 v2, v2, -0x1

    .line 27
    .line 28
    move v0, v2

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 31
    .line 32
    move p2, v2

    .line 33
    :goto_1
    goto :goto_0

    .line 34
    :cond_2
    :goto_2
    return v1
.end method

.method private final s(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Laayl;->c:[I

    .line 2
    .line 3
    add-int/lit8 p1, p1, 0x1

    .line 4
    .line 5
    aget p0, p0, p1

    .line 6
    .line 7
    return p0
.end method

.method private static t(I)J
    .locals 2

    .line 1
    const v0, 0xfffff

    .line 2
    .line 3
    .line 4
    and-int/2addr p0, v0

    .line 5
    int-to-long v0, p0

    .line 6
    return-wide v0
.end method

.method private static u(Ljava/lang/Object;J)J
    .locals 1

    .line 1
    sget-object v0, Laazn;->a:Laazm;

    .line 2
    .line 3
    invoke-virtual {v0, p0, p1, p2}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide p0

    .line 13
    return-wide p0
.end method

.method private final v(I)Laaxj;
    .locals 0

    .line 1
    div-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    shl-int/lit8 p1, p1, 0x1

    .line 4
    .line 5
    iget-object p0, p0, Laayl;->d:[Ljava/lang/Object;

    .line 6
    .line 7
    add-int/lit8 p1, p1, 0x1

    .line 8
    .line 9
    aget-object p0, p0, p1

    .line 10
    .line 11
    check-cast p0, Laaxj;

    .line 12
    .line 13
    return-object p0
.end method

.method private final w(I)Laayx;
    .locals 2

    .line 1
    iget-object p0, p0, Laayl;->d:[Ljava/lang/Object;

    .line 2
    .line 3
    div-int/lit8 p1, p1, 0x3

    .line 4
    .line 5
    shl-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    aget-object v0, p0, p1

    .line 8
    .line 9
    check-cast v0, Laayx;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    add-int/lit8 v0, p1, 0x1

    .line 14
    .line 15
    sget-object v1, Laayq;->a:Laayq;

    .line 16
    .line 17
    aget-object v0, p0, v0

    .line 18
    .line 19
    check-cast v0, Ljava/lang/Class;

    .line 20
    .line 21
    invoke-virtual {v1, v0}, Laayq;->b(Ljava/lang/Class;)Laayx;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    aput-object v0, p0, p1

    .line 26
    .line 27
    :cond_0
    return-object v0
.end method

.method private final x(I)Ljava/lang/Object;
    .locals 0

    .line 1
    div-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    iget-object p0, p0, Laayl;->d:[Ljava/lang/Object;

    .line 4
    .line 5
    shl-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    aget-object p0, p0, p1

    .line 8
    .line 9
    return-object p0
.end method

.method private final y(Ljava/lang/Object;I)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-direct {p0, p2}, Laayl;->w(I)Laayx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, p2}, Laayl;->s(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const v2, 0xfffff

    .line 10
    .line 11
    .line 12
    and-int/2addr v1, v2

    .line 13
    invoke-direct {p0, p1, p2}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    invoke-interface {v0}, Laayx;->e()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    int-to-long v1, v1

    .line 25
    sget-object p0, Laayl;->b:Lsun/misc/Unsafe;

    .line 26
    .line 27
    invoke-virtual {p0, p1, v1, v2}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Laayl;->L(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-nez p1, :cond_2

    .line 36
    .line 37
    invoke-interface {v0}, Laayx;->e()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    if-eqz p0, :cond_1

    .line 42
    .line 43
    invoke-interface {v0, p1, p0}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    :cond_1
    move-object p0, p1

    .line 47
    :cond_2
    :goto_0
    return-object p0
.end method

.method private final z(Ljava/lang/Object;II)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-direct {p0, p3}, Laayl;->w(I)Laayx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, p1, p2, p3}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    if-nez p2, :cond_0

    .line 10
    .line 11
    invoke-interface {v0}, Laayx;->e()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object p2, Laayl;->b:Lsun/misc/Unsafe;

    .line 17
    .line 18
    invoke-direct {p0, p3}, Laayl;->s(I)I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    const p3, 0xfffff

    .line 23
    .line 24
    .line 25
    and-int/2addr p0, p3

    .line 26
    int-to-long v1, p0

    .line 27
    invoke-virtual {p2, p1, v1, v2}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Laayl;->L(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-nez p1, :cond_2

    .line 36
    .line 37
    invoke-interface {v0}, Laayx;->e()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    if-eqz p0, :cond_1

    .line 42
    .line 43
    invoke-interface {v0, p1, p0}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    :cond_1
    move-object p0, p1

    .line 47
    :cond_2
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)I
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v6, Laayl;->b:Lsun/misc/Unsafe;

    .line 6
    .line 7
    const v8, 0xfffff

    .line 8
    .line 9
    .line 10
    move v3, v8

    .line 11
    const/4 v2, 0x0

    .line 12
    const/4 v4, 0x0

    .line 13
    const/4 v9, 0x0

    .line 14
    :goto_0
    iget-object v5, v0, Laayl;->c:[I

    .line 15
    .line 16
    array-length v10, v5

    .line 17
    if-ge v2, v10, :cond_17

    .line 18
    .line 19
    invoke-direct {v0, v2}, Laayl;->s(I)I

    .line 20
    .line 21
    .line 22
    move-result v10

    .line 23
    ushr-int/lit8 v11, v10, 0x14

    .line 24
    .line 25
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 26
    .line 27
    .line 28
    move-result v12

    .line 29
    add-int/lit8 v13, v2, 0x2

    .line 30
    .line 31
    aget v5, v5, v13

    .line 32
    .line 33
    and-int v13, v5, v8

    .line 34
    .line 35
    and-int/lit16 v11, v11, 0xff

    .line 36
    .line 37
    const/16 v14, 0x11

    .line 38
    .line 39
    const/4 v15, 0x1

    .line 40
    if-gt v11, v14, :cond_2

    .line 41
    .line 42
    if-eq v13, v3, :cond_1

    .line 43
    .line 44
    if-ne v13, v8, :cond_0

    .line 45
    .line 46
    const/4 v3, 0x0

    .line 47
    goto :goto_1

    .line 48
    :cond_0
    int-to-long v3, v13

    .line 49
    invoke-virtual {v6, v1, v3, v4}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    :goto_1
    move v4, v3

    .line 54
    move v3, v13

    .line 55
    :cond_1
    ushr-int/lit8 v5, v5, 0x14

    .line 56
    .line 57
    shl-int v5, v15, v5

    .line 58
    .line 59
    goto :goto_2

    .line 60
    :cond_2
    const/4 v5, 0x0

    .line 61
    :goto_2
    invoke-static {v10}, Laayl;->t(I)J

    .line 62
    .line 63
    .line 64
    move-result-wide v13

    .line 65
    sget-object v10, Laaww;->J:Laaww;

    .line 66
    .line 67
    iget v10, v10, Laaww;->Z:I

    .line 68
    .line 69
    if-lt v11, v10, :cond_3

    .line 70
    .line 71
    sget-object v10, Laaww;->W:Laaww;

    .line 72
    .line 73
    iget v10, v10, Laaww;->Z:I

    .line 74
    .line 75
    :cond_3
    packed-switch v11, :pswitch_data_0

    .line 76
    .line 77
    .line 78
    goto/16 :goto_18

    .line 79
    .line 80
    :pswitch_0
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 81
    .line 82
    .line 83
    move-result v5

    .line 84
    if-eqz v5, :cond_16

    .line 85
    .line 86
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    check-cast v5, Laayi;

    .line 91
    .line 92
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 93
    .line 94
    .line 95
    move-result-object v10

    .line 96
    invoke-static {v12, v5, v10}, Laayy;->a(ILaayi;Laayx;)I

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    goto/16 :goto_14

    .line 101
    .line 102
    :pswitch_1
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    if-eqz v5, :cond_16

    .line 107
    .line 108
    invoke-static {v1, v13, v14}, Laayl;->u(Ljava/lang/Object;J)J

    .line 109
    .line 110
    .line 111
    move-result-wide v10

    .line 112
    invoke-static {v12, v10, v11}, Laawo;->J(IJ)I

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    goto/16 :goto_14

    .line 117
    .line 118
    :pswitch_2
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 119
    .line 120
    .line 121
    move-result v5

    .line 122
    if-eqz v5, :cond_16

    .line 123
    .line 124
    invoke-static {v1, v13, v14}, Laayl;->o(Ljava/lang/Object;J)I

    .line 125
    .line 126
    .line 127
    move-result v5

    .line 128
    invoke-static {v12, v5}, La;->aN(II)I

    .line 129
    .line 130
    .line 131
    move-result v5

    .line 132
    goto/16 :goto_14

    .line 133
    .line 134
    :pswitch_3
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    if-eqz v5, :cond_16

    .line 139
    .line 140
    shl-int/lit8 v12, v12, 0x3

    .line 141
    .line 142
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 143
    .line 144
    .line 145
    move-result v5

    .line 146
    goto/16 :goto_4

    .line 147
    .line 148
    :pswitch_4
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 149
    .line 150
    .line 151
    move-result v5

    .line 152
    if-eqz v5, :cond_16

    .line 153
    .line 154
    shl-int/lit8 v12, v12, 0x3

    .line 155
    .line 156
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 157
    .line 158
    .line 159
    move-result v5

    .line 160
    goto/16 :goto_3

    .line 161
    .line 162
    :pswitch_5
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 163
    .line 164
    .line 165
    move-result v5

    .line 166
    if-eqz v5, :cond_16

    .line 167
    .line 168
    invoke-static {v1, v13, v14}, Laayl;->o(Ljava/lang/Object;J)I

    .line 169
    .line 170
    .line 171
    move-result v5

    .line 172
    invoke-static {v12, v5}, Laawo;->G(II)I

    .line 173
    .line 174
    .line 175
    move-result v5

    .line 176
    goto/16 :goto_14

    .line 177
    .line 178
    :pswitch_6
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 179
    .line 180
    .line 181
    move-result v5

    .line 182
    if-eqz v5, :cond_16

    .line 183
    .line 184
    invoke-static {v1, v13, v14}, Laayl;->o(Ljava/lang/Object;J)I

    .line 185
    .line 186
    .line 187
    move-result v5

    .line 188
    invoke-static {v12, v5}, Laawo;->M(II)I

    .line 189
    .line 190
    .line 191
    move-result v5

    .line 192
    goto/16 :goto_14

    .line 193
    .line 194
    :pswitch_7
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 195
    .line 196
    .line 197
    move-result v5

    .line 198
    if-eqz v5, :cond_16

    .line 199
    .line 200
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v5

    .line 204
    check-cast v5, Laawg;

    .line 205
    .line 206
    invoke-static {v12, v5}, Laawo;->E(ILaawg;)I

    .line 207
    .line 208
    .line 209
    move-result v5

    .line 210
    goto/16 :goto_14

    .line 211
    .line 212
    :pswitch_8
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 213
    .line 214
    .line 215
    move-result v5

    .line 216
    if-eqz v5, :cond_16

    .line 217
    .line 218
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v5

    .line 222
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 223
    .line 224
    .line 225
    move-result-object v10

    .line 226
    invoke-static {v12, v5, v10}, Laayy;->b(ILjava/lang/Object;Laayx;)I

    .line 227
    .line 228
    .line 229
    move-result v5

    .line 230
    goto/16 :goto_14

    .line 231
    .line 232
    :pswitch_9
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 233
    .line 234
    .line 235
    move-result v5

    .line 236
    if-eqz v5, :cond_16

    .line 237
    .line 238
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v5

    .line 242
    instance-of v10, v5, Laawg;

    .line 243
    .line 244
    if-eqz v10, :cond_4

    .line 245
    .line 246
    check-cast v5, Laawg;

    .line 247
    .line 248
    invoke-static {v12, v5}, Laawo;->E(ILaawg;)I

    .line 249
    .line 250
    .line 251
    move-result v5

    .line 252
    goto/16 :goto_14

    .line 253
    .line 254
    :cond_4
    check-cast v5, Ljava/lang/String;

    .line 255
    .line 256
    invoke-static {v12, v5}, Laawo;->K(ILjava/lang/String;)I

    .line 257
    .line 258
    .line 259
    move-result v5

    .line 260
    goto/16 :goto_14

    .line 261
    .line 262
    :pswitch_a
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 263
    .line 264
    .line 265
    move-result v5

    .line 266
    if-eqz v5, :cond_16

    .line 267
    .line 268
    shl-int/lit8 v12, v12, 0x3

    .line 269
    .line 270
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 271
    .line 272
    .line 273
    move-result v5

    .line 274
    mul-int/lit8 v5, v5, 0x9

    .line 275
    .line 276
    rsub-int v5, v5, 0x160

    .line 277
    .line 278
    ushr-int/lit8 v5, v5, 0x6

    .line 279
    .line 280
    add-int/2addr v5, v15

    .line 281
    goto/16 :goto_14

    .line 282
    .line 283
    :pswitch_b
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 284
    .line 285
    .line 286
    move-result v5

    .line 287
    if-eqz v5, :cond_16

    .line 288
    .line 289
    shl-int/lit8 v12, v12, 0x3

    .line 290
    .line 291
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 292
    .line 293
    .line 294
    move-result v5

    .line 295
    goto :goto_3

    .line 296
    :pswitch_c
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 297
    .line 298
    .line 299
    move-result v5

    .line 300
    if-eqz v5, :cond_16

    .line 301
    .line 302
    shl-int/lit8 v12, v12, 0x3

    .line 303
    .line 304
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 305
    .line 306
    .line 307
    move-result v5

    .line 308
    goto :goto_4

    .line 309
    :pswitch_d
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 310
    .line 311
    .line 312
    move-result v5

    .line 313
    if-eqz v5, :cond_16

    .line 314
    .line 315
    invoke-static {v1, v13, v14}, Laayl;->o(Ljava/lang/Object;J)I

    .line 316
    .line 317
    .line 318
    move-result v5

    .line 319
    invoke-static {v12, v5}, Laawo;->H(II)I

    .line 320
    .line 321
    .line 322
    move-result v5

    .line 323
    goto/16 :goto_14

    .line 324
    .line 325
    :pswitch_e
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 326
    .line 327
    .line 328
    move-result v5

    .line 329
    if-eqz v5, :cond_16

    .line 330
    .line 331
    invoke-static {v1, v13, v14}, Laayl;->u(Ljava/lang/Object;J)J

    .line 332
    .line 333
    .line 334
    move-result-wide v10

    .line 335
    invoke-static {v12, v10, v11}, Laawo;->N(IJ)I

    .line 336
    .line 337
    .line 338
    move-result v5

    .line 339
    goto/16 :goto_14

    .line 340
    .line 341
    :pswitch_f
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 342
    .line 343
    .line 344
    move-result v5

    .line 345
    if-eqz v5, :cond_16

    .line 346
    .line 347
    invoke-static {v1, v13, v14}, Laayl;->u(Ljava/lang/Object;J)J

    .line 348
    .line 349
    .line 350
    move-result-wide v10

    .line 351
    invoke-static {v12, v10, v11}, Laawo;->I(IJ)I

    .line 352
    .line 353
    .line 354
    move-result v5

    .line 355
    goto/16 :goto_14

    .line 356
    .line 357
    :pswitch_10
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 358
    .line 359
    .line 360
    move-result v5

    .line 361
    if-eqz v5, :cond_16

    .line 362
    .line 363
    shl-int/lit8 v12, v12, 0x3

    .line 364
    .line 365
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 366
    .line 367
    .line 368
    move-result v5

    .line 369
    :goto_3
    mul-int/lit8 v5, v5, 0x9

    .line 370
    .line 371
    rsub-int v5, v5, 0x160

    .line 372
    .line 373
    ushr-int/lit8 v5, v5, 0x6

    .line 374
    .line 375
    add-int/lit8 v5, v5, 0x4

    .line 376
    .line 377
    goto/16 :goto_14

    .line 378
    .line 379
    :pswitch_11
    invoke-direct {v0, v1, v12, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 380
    .line 381
    .line 382
    move-result v5

    .line 383
    if-eqz v5, :cond_16

    .line 384
    .line 385
    shl-int/lit8 v12, v12, 0x3

    .line 386
    .line 387
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 388
    .line 389
    .line 390
    move-result v5

    .line 391
    :goto_4
    mul-int/lit8 v5, v5, 0x9

    .line 392
    .line 393
    rsub-int v5, v5, 0x160

    .line 394
    .line 395
    ushr-int/lit8 v5, v5, 0x6

    .line 396
    .line 397
    add-int/lit8 v5, v5, 0x8

    .line 398
    .line 399
    goto/16 :goto_14

    .line 400
    .line 401
    :pswitch_12
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    move-result-object v5

    .line 405
    invoke-direct {v0, v2}, Laayl;->x(I)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object v10

    .line 409
    check-cast v5, Laayf;

    .line 410
    .line 411
    check-cast v10, Lzxb;

    .line 412
    .line 413
    invoke-virtual {v5}, Laayf;->isEmpty()Z

    .line 414
    .line 415
    .line 416
    move-result v11

    .line 417
    if-nez v11, :cond_7

    .line 418
    .line 419
    invoke-virtual {v5}, Laayf;->entrySet()Ljava/util/Set;

    .line 420
    .line 421
    .line 422
    move-result-object v5

    .line 423
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 424
    .line 425
    .line 426
    move-result-object v5

    .line 427
    const/4 v11, 0x0

    .line 428
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 429
    .line 430
    .line 431
    move-result v13

    .line 432
    if-eqz v13, :cond_9

    .line 433
    .line 434
    shl-int/lit8 v13, v12, 0x3

    .line 435
    .line 436
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v14

    .line 440
    check-cast v14, Ljava/util/Map$Entry;

    .line 441
    .line 442
    invoke-interface {v14}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 443
    .line 444
    .line 445
    move-result-object v15

    .line 446
    invoke-interface {v14}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-result-object v14

    .line 450
    invoke-static {v13}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 451
    .line 452
    .line 453
    move-result v13

    .line 454
    mul-int/lit8 v13, v13, 0x9

    .line 455
    .line 456
    iget-object v7, v10, Lzxb;->a:Ljava/lang/Object;

    .line 457
    .line 458
    check-cast v7, Laegx;

    .line 459
    .line 460
    invoke-static {v7, v15, v14}, Lzxb;->t(Laegx;Ljava/lang/Object;Ljava/lang/Object;)I

    .line 461
    .line 462
    .line 463
    move-result v7

    .line 464
    invoke-static {v7}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 465
    .line 466
    .line 467
    move-result v14

    .line 468
    mul-int/lit8 v14, v14, 0x9

    .line 469
    .line 470
    rsub-int v14, v14, 0x160

    .line 471
    .line 472
    ushr-int/lit8 v14, v14, 0x6

    .line 473
    .line 474
    add-int/2addr v14, v7

    .line 475
    rsub-int v7, v13, 0x160

    .line 476
    .line 477
    ushr-int/lit8 v7, v7, 0x6

    .line 478
    .line 479
    add-int/2addr v7, v14

    .line 480
    add-int/2addr v11, v7

    .line 481
    goto :goto_5

    .line 482
    :pswitch_13
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 483
    .line 484
    .line 485
    move-result-object v5

    .line 486
    check-cast v5, Ljava/util/List;

    .line 487
    .line 488
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 489
    .line 490
    .line 491
    move-result-object v7

    .line 492
    sget-object v10, Laayy;->a:Laazi;

    .line 493
    .line 494
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 495
    .line 496
    .line 497
    move-result v10

    .line 498
    if-nez v10, :cond_5

    .line 499
    .line 500
    const/4 v13, 0x0

    .line 501
    goto :goto_7

    .line 502
    :cond_5
    const/4 v11, 0x0

    .line 503
    const/4 v13, 0x0

    .line 504
    :goto_6
    if-ge v11, v10, :cond_6

    .line 505
    .line 506
    invoke-interface {v5, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 507
    .line 508
    .line 509
    move-result-object v14

    .line 510
    check-cast v14, Laayi;

    .line 511
    .line 512
    invoke-static {v12, v14, v7}, Laayy;->a(ILaayi;Laayx;)I

    .line 513
    .line 514
    .line 515
    move-result v14

    .line 516
    add-int/2addr v13, v14

    .line 517
    add-int/lit8 v11, v11, 0x1

    .line 518
    .line 519
    goto :goto_6

    .line 520
    :cond_6
    :goto_7
    add-int/2addr v9, v13

    .line 521
    goto/16 :goto_18

    .line 522
    .line 523
    :pswitch_14
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    move-result-object v5

    .line 527
    check-cast v5, Ljava/util/List;

    .line 528
    .line 529
    invoke-static {v5}, Laayy;->d(Ljava/util/List;)I

    .line 530
    .line 531
    .line 532
    move-result v5

    .line 533
    if-lez v5, :cond_16

    .line 534
    .line 535
    shl-int/lit8 v12, v12, 0x3

    .line 536
    .line 537
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 538
    .line 539
    .line 540
    move-result v7

    .line 541
    mul-int/lit8 v7, v7, 0x9

    .line 542
    .line 543
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 544
    .line 545
    .line 546
    move-result v10

    .line 547
    goto/16 :goto_8

    .line 548
    .line 549
    :pswitch_15
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v5

    .line 553
    check-cast v5, Ljava/util/List;

    .line 554
    .line 555
    invoke-static {v5}, Laayy;->c(Ljava/util/List;)I

    .line 556
    .line 557
    .line 558
    move-result v5

    .line 559
    if-lez v5, :cond_16

    .line 560
    .line 561
    shl-int/lit8 v12, v12, 0x3

    .line 562
    .line 563
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 564
    .line 565
    .line 566
    move-result v7

    .line 567
    mul-int/lit8 v7, v7, 0x9

    .line 568
    .line 569
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 570
    .line 571
    .line 572
    move-result v10

    .line 573
    goto/16 :goto_8

    .line 574
    .line 575
    :pswitch_16
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 576
    .line 577
    .line 578
    move-result-object v5

    .line 579
    check-cast v5, Ljava/util/List;

    .line 580
    .line 581
    sget-object v7, Laayy;->a:Laazi;

    .line 582
    .line 583
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 584
    .line 585
    .line 586
    move-result v5

    .line 587
    shl-int/lit8 v5, v5, 0x3

    .line 588
    .line 589
    if-lez v5, :cond_16

    .line 590
    .line 591
    shl-int/lit8 v12, v12, 0x3

    .line 592
    .line 593
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 594
    .line 595
    .line 596
    move-result v7

    .line 597
    mul-int/lit8 v7, v7, 0x9

    .line 598
    .line 599
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 600
    .line 601
    .line 602
    move-result v10

    .line 603
    goto/16 :goto_8

    .line 604
    .line 605
    :pswitch_17
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 606
    .line 607
    .line 608
    move-result-object v5

    .line 609
    check-cast v5, Ljava/util/List;

    .line 610
    .line 611
    sget-object v7, Laayy;->a:Laazi;

    .line 612
    .line 613
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 614
    .line 615
    .line 616
    move-result v5

    .line 617
    shl-int/lit8 v5, v5, 0x2

    .line 618
    .line 619
    if-lez v5, :cond_16

    .line 620
    .line 621
    shl-int/lit8 v12, v12, 0x3

    .line 622
    .line 623
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 624
    .line 625
    .line 626
    move-result v7

    .line 627
    mul-int/lit8 v7, v7, 0x9

    .line 628
    .line 629
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 630
    .line 631
    .line 632
    move-result v10

    .line 633
    goto/16 :goto_8

    .line 634
    .line 635
    :pswitch_18
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 636
    .line 637
    .line 638
    move-result-object v5

    .line 639
    check-cast v5, Ljava/util/List;

    .line 640
    .line 641
    invoke-static {v5}, Laayy;->i(Ljava/util/List;)I

    .line 642
    .line 643
    .line 644
    move-result v5

    .line 645
    if-lez v5, :cond_16

    .line 646
    .line 647
    shl-int/lit8 v12, v12, 0x3

    .line 648
    .line 649
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 650
    .line 651
    .line 652
    move-result v7

    .line 653
    mul-int/lit8 v7, v7, 0x9

    .line 654
    .line 655
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 656
    .line 657
    .line 658
    move-result v10

    .line 659
    goto/16 :goto_8

    .line 660
    .line 661
    :pswitch_19
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 662
    .line 663
    .line 664
    move-result-object v5

    .line 665
    check-cast v5, Ljava/util/List;

    .line 666
    .line 667
    invoke-static {v5}, Laayy;->e(Ljava/util/List;)I

    .line 668
    .line 669
    .line 670
    move-result v5

    .line 671
    if-lez v5, :cond_16

    .line 672
    .line 673
    shl-int/lit8 v12, v12, 0x3

    .line 674
    .line 675
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 676
    .line 677
    .line 678
    move-result v7

    .line 679
    mul-int/lit8 v7, v7, 0x9

    .line 680
    .line 681
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 682
    .line 683
    .line 684
    move-result v10

    .line 685
    goto/16 :goto_8

    .line 686
    .line 687
    :pswitch_1a
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 688
    .line 689
    .line 690
    move-result-object v5

    .line 691
    check-cast v5, Ljava/util/List;

    .line 692
    .line 693
    sget-object v7, Laayy;->a:Laazi;

    .line 694
    .line 695
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 696
    .line 697
    .line 698
    move-result v5

    .line 699
    if-lez v5, :cond_16

    .line 700
    .line 701
    shl-int/lit8 v12, v12, 0x3

    .line 702
    .line 703
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 704
    .line 705
    .line 706
    move-result v7

    .line 707
    mul-int/lit8 v7, v7, 0x9

    .line 708
    .line 709
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 710
    .line 711
    .line 712
    move-result v10

    .line 713
    goto/16 :goto_8

    .line 714
    .line 715
    :pswitch_1b
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 716
    .line 717
    .line 718
    move-result-object v5

    .line 719
    check-cast v5, Ljava/util/List;

    .line 720
    .line 721
    sget-object v7, Laayy;->a:Laazi;

    .line 722
    .line 723
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 724
    .line 725
    .line 726
    move-result v5

    .line 727
    shl-int/lit8 v5, v5, 0x2

    .line 728
    .line 729
    if-lez v5, :cond_16

    .line 730
    .line 731
    shl-int/lit8 v12, v12, 0x3

    .line 732
    .line 733
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 734
    .line 735
    .line 736
    move-result v7

    .line 737
    mul-int/lit8 v7, v7, 0x9

    .line 738
    .line 739
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 740
    .line 741
    .line 742
    move-result v10

    .line 743
    goto/16 :goto_8

    .line 744
    .line 745
    :pswitch_1c
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 746
    .line 747
    .line 748
    move-result-object v5

    .line 749
    check-cast v5, Ljava/util/List;

    .line 750
    .line 751
    sget-object v7, Laayy;->a:Laazi;

    .line 752
    .line 753
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 754
    .line 755
    .line 756
    move-result v5

    .line 757
    shl-int/lit8 v5, v5, 0x3

    .line 758
    .line 759
    if-lez v5, :cond_16

    .line 760
    .line 761
    shl-int/lit8 v12, v12, 0x3

    .line 762
    .line 763
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 764
    .line 765
    .line 766
    move-result v7

    .line 767
    mul-int/lit8 v7, v7, 0x9

    .line 768
    .line 769
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 770
    .line 771
    .line 772
    move-result v10

    .line 773
    goto/16 :goto_8

    .line 774
    .line 775
    :pswitch_1d
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 776
    .line 777
    .line 778
    move-result-object v5

    .line 779
    check-cast v5, Ljava/util/List;

    .line 780
    .line 781
    invoke-static {v5}, Laayy;->i(Ljava/util/List;)I

    .line 782
    .line 783
    .line 784
    move-result v5

    .line 785
    if-lez v5, :cond_16

    .line 786
    .line 787
    shl-int/lit8 v12, v12, 0x3

    .line 788
    .line 789
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 790
    .line 791
    .line 792
    move-result v7

    .line 793
    mul-int/lit8 v7, v7, 0x9

    .line 794
    .line 795
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 796
    .line 797
    .line 798
    move-result v10

    .line 799
    goto :goto_8

    .line 800
    :pswitch_1e
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 801
    .line 802
    .line 803
    move-result-object v5

    .line 804
    check-cast v5, Ljava/util/List;

    .line 805
    .line 806
    invoke-static {v5}, Laayy;->j(Ljava/util/List;)I

    .line 807
    .line 808
    .line 809
    move-result v5

    .line 810
    if-lez v5, :cond_16

    .line 811
    .line 812
    shl-int/lit8 v12, v12, 0x3

    .line 813
    .line 814
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 815
    .line 816
    .line 817
    move-result v7

    .line 818
    mul-int/lit8 v7, v7, 0x9

    .line 819
    .line 820
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 821
    .line 822
    .line 823
    move-result v10

    .line 824
    goto :goto_8

    .line 825
    :pswitch_1f
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 826
    .line 827
    .line 828
    move-result-object v5

    .line 829
    check-cast v5, Ljava/util/List;

    .line 830
    .line 831
    invoke-static {v5}, Laayy;->j(Ljava/util/List;)I

    .line 832
    .line 833
    .line 834
    move-result v5

    .line 835
    if-lez v5, :cond_16

    .line 836
    .line 837
    shl-int/lit8 v12, v12, 0x3

    .line 838
    .line 839
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 840
    .line 841
    .line 842
    move-result v7

    .line 843
    mul-int/lit8 v7, v7, 0x9

    .line 844
    .line 845
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 846
    .line 847
    .line 848
    move-result v10

    .line 849
    goto :goto_8

    .line 850
    :pswitch_20
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 851
    .line 852
    .line 853
    move-result-object v5

    .line 854
    check-cast v5, Ljava/util/List;

    .line 855
    .line 856
    sget-object v7, Laayy;->a:Laazi;

    .line 857
    .line 858
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 859
    .line 860
    .line 861
    move-result v5

    .line 862
    shl-int/lit8 v5, v5, 0x2

    .line 863
    .line 864
    if-lez v5, :cond_16

    .line 865
    .line 866
    shl-int/lit8 v12, v12, 0x3

    .line 867
    .line 868
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 869
    .line 870
    .line 871
    move-result v7

    .line 872
    mul-int/lit8 v7, v7, 0x9

    .line 873
    .line 874
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 875
    .line 876
    .line 877
    move-result v10

    .line 878
    goto :goto_8

    .line 879
    :pswitch_21
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 880
    .line 881
    .line 882
    move-result-object v5

    .line 883
    check-cast v5, Ljava/util/List;

    .line 884
    .line 885
    sget-object v7, Laayy;->a:Laazi;

    .line 886
    .line 887
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 888
    .line 889
    .line 890
    move-result v5

    .line 891
    shl-int/lit8 v5, v5, 0x3

    .line 892
    .line 893
    if-lez v5, :cond_16

    .line 894
    .line 895
    shl-int/lit8 v12, v12, 0x3

    .line 896
    .line 897
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 898
    .line 899
    .line 900
    move-result v7

    .line 901
    mul-int/lit8 v7, v7, 0x9

    .line 902
    .line 903
    invoke-static {v5}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 904
    .line 905
    .line 906
    move-result v10

    .line 907
    :goto_8
    mul-int/lit8 v10, v10, 0x9

    .line 908
    .line 909
    rsub-int v7, v7, 0x160

    .line 910
    .line 911
    ushr-int/lit8 v7, v7, 0x6

    .line 912
    .line 913
    rsub-int v10, v10, 0x160

    .line 914
    .line 915
    ushr-int/lit8 v10, v10, 0x6

    .line 916
    .line 917
    add-int/2addr v7, v10

    .line 918
    goto/16 :goto_12

    .line 919
    .line 920
    :pswitch_22
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 921
    .line 922
    .line 923
    move-result-object v5

    .line 924
    check-cast v5, Ljava/util/List;

    .line 925
    .line 926
    sget-object v7, Laayy;->a:Laazi;

    .line 927
    .line 928
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 929
    .line 930
    .line 931
    move-result v7

    .line 932
    if-eqz v7, :cond_f

    .line 933
    .line 934
    shl-int/lit8 v12, v12, 0x3

    .line 935
    .line 936
    invoke-static {v5}, Laayy;->d(Ljava/util/List;)I

    .line 937
    .line 938
    .line 939
    move-result v5

    .line 940
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 941
    .line 942
    .line 943
    move-result v10

    .line 944
    goto/16 :goto_11

    .line 945
    .line 946
    :pswitch_23
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 947
    .line 948
    .line 949
    move-result-object v5

    .line 950
    check-cast v5, Ljava/util/List;

    .line 951
    .line 952
    sget-object v7, Laayy;->a:Laazi;

    .line 953
    .line 954
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 955
    .line 956
    .line 957
    move-result v7

    .line 958
    if-eqz v7, :cond_f

    .line 959
    .line 960
    shl-int/lit8 v12, v12, 0x3

    .line 961
    .line 962
    invoke-static {v5}, Laayy;->c(Ljava/util/List;)I

    .line 963
    .line 964
    .line 965
    move-result v5

    .line 966
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 967
    .line 968
    .line 969
    move-result v10

    .line 970
    goto/16 :goto_11

    .line 971
    .line 972
    :pswitch_24
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 973
    .line 974
    .line 975
    move-result-object v5

    .line 976
    check-cast v5, Ljava/util/List;

    .line 977
    .line 978
    invoke-static {v12, v5}, Laayy;->h(ILjava/util/List;)I

    .line 979
    .line 980
    .line 981
    move-result v5

    .line 982
    goto/16 :goto_14

    .line 983
    .line 984
    :pswitch_25
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 985
    .line 986
    .line 987
    move-result-object v5

    .line 988
    check-cast v5, Ljava/util/List;

    .line 989
    .line 990
    invoke-static {v12, v5}, Laayy;->g(ILjava/util/List;)I

    .line 991
    .line 992
    .line 993
    move-result v5

    .line 994
    goto/16 :goto_14

    .line 995
    .line 996
    :pswitch_26
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 997
    .line 998
    .line 999
    move-result-object v5

    .line 1000
    check-cast v5, Ljava/util/List;

    .line 1001
    .line 1002
    sget-object v7, Laayy;->a:Laazi;

    .line 1003
    .line 1004
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1005
    .line 1006
    .line 1007
    move-result v7

    .line 1008
    if-eqz v7, :cond_f

    .line 1009
    .line 1010
    shl-int/lit8 v12, v12, 0x3

    .line 1011
    .line 1012
    invoke-static {v5}, Laayy;->i(Ljava/util/List;)I

    .line 1013
    .line 1014
    .line 1015
    move-result v5

    .line 1016
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1017
    .line 1018
    .line 1019
    move-result v10

    .line 1020
    goto/16 :goto_11

    .line 1021
    .line 1022
    :pswitch_27
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1023
    .line 1024
    .line 1025
    move-result-object v5

    .line 1026
    check-cast v5, Ljava/util/List;

    .line 1027
    .line 1028
    sget-object v7, Laayy;->a:Laazi;

    .line 1029
    .line 1030
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1031
    .line 1032
    .line 1033
    move-result v7

    .line 1034
    if-eqz v7, :cond_f

    .line 1035
    .line 1036
    shl-int/lit8 v12, v12, 0x3

    .line 1037
    .line 1038
    invoke-static {v5}, Laayy;->e(Ljava/util/List;)I

    .line 1039
    .line 1040
    .line 1041
    move-result v5

    .line 1042
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1043
    .line 1044
    .line 1045
    move-result v10

    .line 1046
    goto/16 :goto_11

    .line 1047
    .line 1048
    :pswitch_28
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v5

    .line 1052
    check-cast v5, Ljava/util/List;

    .line 1053
    .line 1054
    sget-object v7, Laayy;->a:Laazi;

    .line 1055
    .line 1056
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1057
    .line 1058
    .line 1059
    move-result v7

    .line 1060
    if-eqz v7, :cond_11

    .line 1061
    .line 1062
    shl-int/lit8 v12, v12, 0x3

    .line 1063
    .line 1064
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1065
    .line 1066
    .line 1067
    move-result v10

    .line 1068
    mul-int/lit8 v10, v10, 0x9

    .line 1069
    .line 1070
    rsub-int v10, v10, 0x160

    .line 1071
    .line 1072
    ushr-int/lit8 v10, v10, 0x6

    .line 1073
    .line 1074
    mul-int/2addr v7, v10

    .line 1075
    const/4 v10, 0x0

    .line 1076
    :goto_9
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1077
    .line 1078
    .line 1079
    move-result v11

    .line 1080
    if-ge v10, v11, :cond_13

    .line 1081
    .line 1082
    invoke-interface {v5, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1083
    .line 1084
    .line 1085
    move-result-object v11

    .line 1086
    check-cast v11, Laawg;

    .line 1087
    .line 1088
    invoke-virtual {v11}, Laawg;->c()I

    .line 1089
    .line 1090
    .line 1091
    move-result v11

    .line 1092
    invoke-static {v11}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1093
    .line 1094
    .line 1095
    move-result v12

    .line 1096
    mul-int/lit8 v12, v12, 0x9

    .line 1097
    .line 1098
    rsub-int v12, v12, 0x160

    .line 1099
    .line 1100
    ushr-int/lit8 v12, v12, 0x6

    .line 1101
    .line 1102
    add-int/2addr v12, v11

    .line 1103
    add-int/2addr v7, v12

    .line 1104
    add-int/lit8 v10, v10, 0x1

    .line 1105
    .line 1106
    goto :goto_9

    .line 1107
    :pswitch_29
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1108
    .line 1109
    .line 1110
    move-result-object v5

    .line 1111
    check-cast v5, Ljava/util/List;

    .line 1112
    .line 1113
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 1114
    .line 1115
    .line 1116
    move-result-object v7

    .line 1117
    sget-object v10, Laayy;->a:Laazi;

    .line 1118
    .line 1119
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1120
    .line 1121
    .line 1122
    move-result v10

    .line 1123
    if-nez v10, :cond_8

    .line 1124
    .line 1125
    :cond_7
    const/4 v11, 0x0

    .line 1126
    goto :goto_b

    .line 1127
    :cond_8
    shl-int/lit8 v12, v12, 0x3

    .line 1128
    .line 1129
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1130
    .line 1131
    .line 1132
    move-result v11

    .line 1133
    mul-int/lit8 v11, v11, 0x9

    .line 1134
    .line 1135
    rsub-int v11, v11, 0x160

    .line 1136
    .line 1137
    ushr-int/lit8 v11, v11, 0x6

    .line 1138
    .line 1139
    mul-int/2addr v11, v10

    .line 1140
    const/4 v12, 0x0

    .line 1141
    :goto_a
    if-ge v12, v10, :cond_9

    .line 1142
    .line 1143
    invoke-interface {v5, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1144
    .line 1145
    .line 1146
    move-result-object v13

    .line 1147
    check-cast v13, Laavp;

    .line 1148
    .line 1149
    invoke-virtual {v13, v7}, Laavp;->g(Laayx;)I

    .line 1150
    .line 1151
    .line 1152
    move-result v13

    .line 1153
    invoke-static {v13}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1154
    .line 1155
    .line 1156
    move-result v14

    .line 1157
    mul-int/lit8 v14, v14, 0x9

    .line 1158
    .line 1159
    rsub-int v14, v14, 0x160

    .line 1160
    .line 1161
    ushr-int/lit8 v14, v14, 0x6

    .line 1162
    .line 1163
    add-int/2addr v14, v13

    .line 1164
    add-int/2addr v11, v14

    .line 1165
    add-int/lit8 v12, v12, 0x1

    .line 1166
    .line 1167
    goto :goto_a

    .line 1168
    :cond_9
    :goto_b
    add-int/2addr v9, v11

    .line 1169
    goto/16 :goto_18

    .line 1170
    .line 1171
    :pswitch_2a
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1172
    .line 1173
    .line 1174
    move-result-object v5

    .line 1175
    check-cast v5, Ljava/util/List;

    .line 1176
    .line 1177
    sget-object v7, Laayy;->a:Laazi;

    .line 1178
    .line 1179
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1180
    .line 1181
    .line 1182
    move-result v7

    .line 1183
    if-nez v7, :cond_a

    .line 1184
    .line 1185
    const/4 v10, 0x0

    .line 1186
    goto :goto_10

    .line 1187
    :cond_a
    shl-int/lit8 v12, v12, 0x3

    .line 1188
    .line 1189
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1190
    .line 1191
    .line 1192
    move-result v10

    .line 1193
    mul-int/lit8 v10, v10, 0x9

    .line 1194
    .line 1195
    instance-of v11, v5, Laayd;

    .line 1196
    .line 1197
    rsub-int v10, v10, 0x160

    .line 1198
    .line 1199
    ushr-int/lit8 v10, v10, 0x6

    .line 1200
    .line 1201
    mul-int/2addr v10, v7

    .line 1202
    if-eqz v11, :cond_c

    .line 1203
    .line 1204
    check-cast v5, Laayd;

    .line 1205
    .line 1206
    const/4 v11, 0x0

    .line 1207
    :goto_c
    if-ge v11, v7, :cond_e

    .line 1208
    .line 1209
    invoke-interface {v5}, Laayd;->c()Ljava/lang/Object;

    .line 1210
    .line 1211
    .line 1212
    move-result-object v12

    .line 1213
    instance-of v13, v12, Laawg;

    .line 1214
    .line 1215
    if-eqz v13, :cond_b

    .line 1216
    .line 1217
    check-cast v12, Laawg;

    .line 1218
    .line 1219
    invoke-static {v12}, Laawo;->F(Laawg;)I

    .line 1220
    .line 1221
    .line 1222
    move-result v12

    .line 1223
    goto :goto_d

    .line 1224
    :cond_b
    check-cast v12, Ljava/lang/String;

    .line 1225
    .line 1226
    invoke-static {v12}, Laawo;->L(Ljava/lang/String;)I

    .line 1227
    .line 1228
    .line 1229
    move-result v12

    .line 1230
    :goto_d
    add-int/2addr v10, v12

    .line 1231
    add-int/lit8 v11, v11, 0x1

    .line 1232
    .line 1233
    goto :goto_c

    .line 1234
    :cond_c
    const/4 v11, 0x0

    .line 1235
    :goto_e
    if-ge v11, v7, :cond_e

    .line 1236
    .line 1237
    invoke-interface {v5, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1238
    .line 1239
    .line 1240
    move-result-object v12

    .line 1241
    instance-of v13, v12, Laawg;

    .line 1242
    .line 1243
    if-eqz v13, :cond_d

    .line 1244
    .line 1245
    check-cast v12, Laawg;

    .line 1246
    .line 1247
    invoke-static {v12}, Laawo;->F(Laawg;)I

    .line 1248
    .line 1249
    .line 1250
    move-result v12

    .line 1251
    goto :goto_f

    .line 1252
    :cond_d
    check-cast v12, Ljava/lang/String;

    .line 1253
    .line 1254
    invoke-static {v12}, Laawo;->L(Ljava/lang/String;)I

    .line 1255
    .line 1256
    .line 1257
    move-result v12

    .line 1258
    :goto_f
    add-int/2addr v10, v12

    .line 1259
    add-int/lit8 v11, v11, 0x1

    .line 1260
    .line 1261
    goto :goto_e

    .line 1262
    :cond_e
    :goto_10
    add-int/2addr v9, v10

    .line 1263
    goto/16 :goto_18

    .line 1264
    .line 1265
    :pswitch_2b
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1266
    .line 1267
    .line 1268
    move-result-object v5

    .line 1269
    check-cast v5, Ljava/util/List;

    .line 1270
    .line 1271
    sget-object v7, Laayy;->a:Laazi;

    .line 1272
    .line 1273
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1274
    .line 1275
    .line 1276
    move-result v5

    .line 1277
    if-eqz v5, :cond_f

    .line 1278
    .line 1279
    shl-int/lit8 v12, v12, 0x3

    .line 1280
    .line 1281
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1282
    .line 1283
    .line 1284
    move-result v7

    .line 1285
    mul-int/lit8 v7, v7, 0x9

    .line 1286
    .line 1287
    rsub-int v7, v7, 0x160

    .line 1288
    .line 1289
    ushr-int/lit8 v7, v7, 0x6

    .line 1290
    .line 1291
    add-int/2addr v7, v15

    .line 1292
    mul-int/2addr v5, v7

    .line 1293
    goto/16 :goto_14

    .line 1294
    .line 1295
    :pswitch_2c
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1296
    .line 1297
    .line 1298
    move-result-object v5

    .line 1299
    check-cast v5, Ljava/util/List;

    .line 1300
    .line 1301
    invoke-static {v12, v5}, Laayy;->g(ILjava/util/List;)I

    .line 1302
    .line 1303
    .line 1304
    move-result v5

    .line 1305
    goto/16 :goto_14

    .line 1306
    .line 1307
    :pswitch_2d
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1308
    .line 1309
    .line 1310
    move-result-object v5

    .line 1311
    check-cast v5, Ljava/util/List;

    .line 1312
    .line 1313
    invoke-static {v12, v5}, Laayy;->h(ILjava/util/List;)I

    .line 1314
    .line 1315
    .line 1316
    move-result v5

    .line 1317
    goto/16 :goto_14

    .line 1318
    .line 1319
    :pswitch_2e
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1320
    .line 1321
    .line 1322
    move-result-object v5

    .line 1323
    check-cast v5, Ljava/util/List;

    .line 1324
    .line 1325
    sget-object v7, Laayy;->a:Laazi;

    .line 1326
    .line 1327
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1328
    .line 1329
    .line 1330
    move-result v7

    .line 1331
    if-eqz v7, :cond_f

    .line 1332
    .line 1333
    shl-int/lit8 v12, v12, 0x3

    .line 1334
    .line 1335
    invoke-static {v5}, Laayy;->i(Ljava/util/List;)I

    .line 1336
    .line 1337
    .line 1338
    move-result v5

    .line 1339
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1340
    .line 1341
    .line 1342
    move-result v10

    .line 1343
    goto :goto_11

    .line 1344
    :pswitch_2f
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1345
    .line 1346
    .line 1347
    move-result-object v5

    .line 1348
    check-cast v5, Ljava/util/List;

    .line 1349
    .line 1350
    sget-object v7, Laayy;->a:Laazi;

    .line 1351
    .line 1352
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1353
    .line 1354
    .line 1355
    move-result v7

    .line 1356
    if-nez v7, :cond_10

    .line 1357
    .line 1358
    :cond_f
    const/4 v5, 0x0

    .line 1359
    goto/16 :goto_14

    .line 1360
    .line 1361
    :cond_10
    shl-int/lit8 v12, v12, 0x3

    .line 1362
    .line 1363
    invoke-static {v5}, Laayy;->j(Ljava/util/List;)I

    .line 1364
    .line 1365
    .line 1366
    move-result v5

    .line 1367
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1368
    .line 1369
    .line 1370
    move-result v10

    .line 1371
    :goto_11
    mul-int/lit8 v10, v10, 0x9

    .line 1372
    .line 1373
    rsub-int v10, v10, 0x160

    .line 1374
    .line 1375
    ushr-int/lit8 v10, v10, 0x6

    .line 1376
    .line 1377
    mul-int/2addr v7, v10

    .line 1378
    add-int/2addr v5, v7

    .line 1379
    goto/16 :goto_14

    .line 1380
    .line 1381
    :pswitch_30
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1382
    .line 1383
    .line 1384
    move-result-object v5

    .line 1385
    check-cast v5, Ljava/util/List;

    .line 1386
    .line 1387
    sget-object v7, Laayy;->a:Laazi;

    .line 1388
    .line 1389
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1390
    .line 1391
    .line 1392
    move-result v7

    .line 1393
    if-nez v7, :cond_12

    .line 1394
    .line 1395
    :cond_11
    const/4 v7, 0x0

    .line 1396
    goto :goto_13

    .line 1397
    :cond_12
    shl-int/lit8 v12, v12, 0x3

    .line 1398
    .line 1399
    invoke-static {v5}, Laayy;->j(Ljava/util/List;)I

    .line 1400
    .line 1401
    .line 1402
    move-result v7

    .line 1403
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 1404
    .line 1405
    .line 1406
    move-result v5

    .line 1407
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1408
    .line 1409
    .line 1410
    move-result v10

    .line 1411
    mul-int/lit8 v10, v10, 0x9

    .line 1412
    .line 1413
    rsub-int v10, v10, 0x160

    .line 1414
    .line 1415
    ushr-int/lit8 v10, v10, 0x6

    .line 1416
    .line 1417
    mul-int/2addr v5, v10

    .line 1418
    :goto_12
    add-int/2addr v7, v5

    .line 1419
    :cond_13
    :goto_13
    add-int/2addr v9, v7

    .line 1420
    goto/16 :goto_18

    .line 1421
    .line 1422
    :pswitch_31
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1423
    .line 1424
    .line 1425
    move-result-object v5

    .line 1426
    check-cast v5, Ljava/util/List;

    .line 1427
    .line 1428
    invoke-static {v12, v5}, Laayy;->g(ILjava/util/List;)I

    .line 1429
    .line 1430
    .line 1431
    move-result v5

    .line 1432
    goto/16 :goto_14

    .line 1433
    .line 1434
    :pswitch_32
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1435
    .line 1436
    .line 1437
    move-result-object v5

    .line 1438
    check-cast v5, Ljava/util/List;

    .line 1439
    .line 1440
    invoke-static {v12, v5}, Laayy;->h(ILjava/util/List;)I

    .line 1441
    .line 1442
    .line 1443
    move-result v5

    .line 1444
    goto/16 :goto_14

    .line 1445
    .line 1446
    :pswitch_33
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1447
    .line 1448
    .line 1449
    move-result v5

    .line 1450
    if-eqz v5, :cond_16

    .line 1451
    .line 1452
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1453
    .line 1454
    .line 1455
    move-result-object v5

    .line 1456
    check-cast v5, Laayi;

    .line 1457
    .line 1458
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 1459
    .line 1460
    .line 1461
    move-result-object v7

    .line 1462
    invoke-static {v12, v5, v7}, Laayy;->a(ILaayi;Laayx;)I

    .line 1463
    .line 1464
    .line 1465
    move-result v5

    .line 1466
    goto/16 :goto_14

    .line 1467
    .line 1468
    :pswitch_34
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1469
    .line 1470
    .line 1471
    move-result v5

    .line 1472
    if-eqz v5, :cond_15

    .line 1473
    .line 1474
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1475
    .line 1476
    .line 1477
    move-result-wide v10

    .line 1478
    invoke-static {v12, v10, v11}, Laawo;->J(IJ)I

    .line 1479
    .line 1480
    .line 1481
    move-result v0

    .line 1482
    goto/16 :goto_17

    .line 1483
    .line 1484
    :pswitch_35
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1485
    .line 1486
    .line 1487
    move-result v5

    .line 1488
    if-eqz v5, :cond_15

    .line 1489
    .line 1490
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1491
    .line 1492
    .line 1493
    move-result v0

    .line 1494
    invoke-static {v12, v0}, La;->aN(II)I

    .line 1495
    .line 1496
    .line 1497
    move-result v0

    .line 1498
    goto/16 :goto_17

    .line 1499
    .line 1500
    :pswitch_36
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1501
    .line 1502
    .line 1503
    move-result v5

    .line 1504
    if-eqz v5, :cond_15

    .line 1505
    .line 1506
    shl-int/lit8 v12, v12, 0x3

    .line 1507
    .line 1508
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1509
    .line 1510
    .line 1511
    move-result v0

    .line 1512
    goto/16 :goto_15

    .line 1513
    .line 1514
    :pswitch_37
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1515
    .line 1516
    .line 1517
    move-result v5

    .line 1518
    if-eqz v5, :cond_15

    .line 1519
    .line 1520
    shl-int/lit8 v12, v12, 0x3

    .line 1521
    .line 1522
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1523
    .line 1524
    .line 1525
    move-result v0

    .line 1526
    goto/16 :goto_16

    .line 1527
    .line 1528
    :pswitch_38
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1529
    .line 1530
    .line 1531
    move-result v5

    .line 1532
    if-eqz v5, :cond_15

    .line 1533
    .line 1534
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1535
    .line 1536
    .line 1537
    move-result v0

    .line 1538
    invoke-static {v12, v0}, Laawo;->G(II)I

    .line 1539
    .line 1540
    .line 1541
    move-result v0

    .line 1542
    goto/16 :goto_17

    .line 1543
    .line 1544
    :pswitch_39
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1545
    .line 1546
    .line 1547
    move-result v5

    .line 1548
    if-eqz v5, :cond_15

    .line 1549
    .line 1550
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1551
    .line 1552
    .line 1553
    move-result v0

    .line 1554
    invoke-static {v12, v0}, Laawo;->M(II)I

    .line 1555
    .line 1556
    .line 1557
    move-result v0

    .line 1558
    goto/16 :goto_17

    .line 1559
    .line 1560
    :pswitch_3a
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1561
    .line 1562
    .line 1563
    move-result v5

    .line 1564
    if-eqz v5, :cond_15

    .line 1565
    .line 1566
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1567
    .line 1568
    .line 1569
    move-result-object v0

    .line 1570
    check-cast v0, Laawg;

    .line 1571
    .line 1572
    invoke-static {v12, v0}, Laawo;->E(ILaawg;)I

    .line 1573
    .line 1574
    .line 1575
    move-result v0

    .line 1576
    goto/16 :goto_17

    .line 1577
    .line 1578
    :pswitch_3b
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1579
    .line 1580
    .line 1581
    move-result v5

    .line 1582
    if-eqz v5, :cond_16

    .line 1583
    .line 1584
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1585
    .line 1586
    .line 1587
    move-result-object v5

    .line 1588
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 1589
    .line 1590
    .line 1591
    move-result-object v7

    .line 1592
    invoke-static {v12, v5, v7}, Laayy;->b(ILjava/lang/Object;Laayx;)I

    .line 1593
    .line 1594
    .line 1595
    move-result v5

    .line 1596
    :goto_14
    add-int/2addr v9, v5

    .line 1597
    goto/16 :goto_18

    .line 1598
    .line 1599
    :pswitch_3c
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1600
    .line 1601
    .line 1602
    move-result v5

    .line 1603
    if-eqz v5, :cond_15

    .line 1604
    .line 1605
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1606
    .line 1607
    .line 1608
    move-result-object v0

    .line 1609
    instance-of v5, v0, Laawg;

    .line 1610
    .line 1611
    if-eqz v5, :cond_14

    .line 1612
    .line 1613
    check-cast v0, Laawg;

    .line 1614
    .line 1615
    invoke-static {v12, v0}, Laawo;->E(ILaawg;)I

    .line 1616
    .line 1617
    .line 1618
    move-result v0

    .line 1619
    goto/16 :goto_17

    .line 1620
    .line 1621
    :cond_14
    check-cast v0, Ljava/lang/String;

    .line 1622
    .line 1623
    invoke-static {v12, v0}, Laawo;->K(ILjava/lang/String;)I

    .line 1624
    .line 1625
    .line 1626
    move-result v0

    .line 1627
    goto/16 :goto_17

    .line 1628
    .line 1629
    :pswitch_3d
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1630
    .line 1631
    .line 1632
    move-result v5

    .line 1633
    if-eqz v5, :cond_15

    .line 1634
    .line 1635
    shl-int/lit8 v12, v12, 0x3

    .line 1636
    .line 1637
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1638
    .line 1639
    .line 1640
    move-result v0

    .line 1641
    mul-int/lit8 v0, v0, 0x9

    .line 1642
    .line 1643
    rsub-int v0, v0, 0x160

    .line 1644
    .line 1645
    ushr-int/lit8 v0, v0, 0x6

    .line 1646
    .line 1647
    add-int/2addr v0, v15

    .line 1648
    goto :goto_17

    .line 1649
    :pswitch_3e
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1650
    .line 1651
    .line 1652
    move-result v5

    .line 1653
    if-eqz v5, :cond_15

    .line 1654
    .line 1655
    shl-int/lit8 v12, v12, 0x3

    .line 1656
    .line 1657
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1658
    .line 1659
    .line 1660
    move-result v0

    .line 1661
    goto :goto_16

    .line 1662
    :pswitch_3f
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1663
    .line 1664
    .line 1665
    move-result v5

    .line 1666
    if-eqz v5, :cond_15

    .line 1667
    .line 1668
    shl-int/lit8 v12, v12, 0x3

    .line 1669
    .line 1670
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1671
    .line 1672
    .line 1673
    move-result v0

    .line 1674
    :goto_15
    mul-int/lit8 v0, v0, 0x9

    .line 1675
    .line 1676
    rsub-int v0, v0, 0x160

    .line 1677
    .line 1678
    ushr-int/lit8 v0, v0, 0x6

    .line 1679
    .line 1680
    add-int/lit8 v0, v0, 0x8

    .line 1681
    .line 1682
    goto :goto_17

    .line 1683
    :pswitch_40
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1684
    .line 1685
    .line 1686
    move-result v5

    .line 1687
    if-eqz v5, :cond_15

    .line 1688
    .line 1689
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1690
    .line 1691
    .line 1692
    move-result v0

    .line 1693
    invoke-static {v12, v0}, Laawo;->H(II)I

    .line 1694
    .line 1695
    .line 1696
    move-result v0

    .line 1697
    goto :goto_17

    .line 1698
    :pswitch_41
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1699
    .line 1700
    .line 1701
    move-result v5

    .line 1702
    if-eqz v5, :cond_15

    .line 1703
    .line 1704
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1705
    .line 1706
    .line 1707
    move-result-wide v10

    .line 1708
    invoke-static {v12, v10, v11}, Laawo;->N(IJ)I

    .line 1709
    .line 1710
    .line 1711
    move-result v0

    .line 1712
    goto :goto_17

    .line 1713
    :pswitch_42
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1714
    .line 1715
    .line 1716
    move-result v5

    .line 1717
    if-eqz v5, :cond_15

    .line 1718
    .line 1719
    invoke-virtual {v6, v1, v13, v14}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1720
    .line 1721
    .line 1722
    move-result-wide v10

    .line 1723
    invoke-static {v12, v10, v11}, Laawo;->I(IJ)I

    .line 1724
    .line 1725
    .line 1726
    move-result v0

    .line 1727
    goto :goto_17

    .line 1728
    :pswitch_43
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1729
    .line 1730
    .line 1731
    move-result v5

    .line 1732
    if-eqz v5, :cond_15

    .line 1733
    .line 1734
    shl-int/lit8 v12, v12, 0x3

    .line 1735
    .line 1736
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1737
    .line 1738
    .line 1739
    move-result v0

    .line 1740
    :goto_16
    mul-int/lit8 v0, v0, 0x9

    .line 1741
    .line 1742
    rsub-int v0, v0, 0x160

    .line 1743
    .line 1744
    ushr-int/lit8 v0, v0, 0x6

    .line 1745
    .line 1746
    add-int/lit8 v0, v0, 0x4

    .line 1747
    .line 1748
    :goto_17
    add-int/2addr v9, v0

    .line 1749
    :cond_15
    move-object/from16 v0, p0

    .line 1750
    .line 1751
    goto :goto_18

    .line 1752
    :pswitch_44
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1753
    .line 1754
    .line 1755
    move-result v5

    .line 1756
    if-eqz v5, :cond_16

    .line 1757
    .line 1758
    shl-int/lit8 v12, v12, 0x3

    .line 1759
    .line 1760
    invoke-static {v12}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 1761
    .line 1762
    .line 1763
    move-result v1

    .line 1764
    mul-int/lit8 v1, v1, 0x9

    .line 1765
    .line 1766
    rsub-int v1, v1, 0x160

    .line 1767
    .line 1768
    ushr-int/lit8 v1, v1, 0x6

    .line 1769
    .line 1770
    add-int/lit8 v1, v1, 0x8

    .line 1771
    .line 1772
    add-int/2addr v9, v1

    .line 1773
    :cond_16
    :goto_18
    add-int/lit8 v2, v2, 0x3

    .line 1774
    .line 1775
    move-object/from16 v1, p1

    .line 1776
    .line 1777
    goto/16 :goto_0

    .line 1778
    .line 1779
    :cond_17
    invoke-static/range {p1 .. p1}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 1780
    .line 1781
    .line 1782
    move-result-object v1

    .line 1783
    invoke-virtual {v1}, Laazj;->a()I

    .line 1784
    .line 1785
    .line 1786
    move-result v1

    .line 1787
    add-int/2addr v9, v1

    .line 1788
    iget-boolean v0, v0, Laayl;->h:Z

    .line 1789
    .line 1790
    if-eqz v0, :cond_19

    .line 1791
    .line 1792
    invoke-static/range {p1 .. p1}, Laatr;->a(Ljava/lang/Object;)Laawv;

    .line 1793
    .line 1794
    .line 1795
    move-result-object v0

    .line 1796
    iget-object v0, v0, Laawv;->b:Laazc;

    .line 1797
    .line 1798
    invoke-virtual {v0}, Laazc;->size()I

    .line 1799
    .line 1800
    .line 1801
    move-result v1

    .line 1802
    const/4 v7, 0x0

    .line 1803
    const/16 v16, 0x0

    .line 1804
    .line 1805
    :goto_19
    if-ge v7, v1, :cond_18

    .line 1806
    .line 1807
    invoke-virtual {v0, v7}, Laazc;->a(I)Ljava/util/Map$Entry;

    .line 1808
    .line 1809
    .line 1810
    move-result-object v2

    .line 1811
    check-cast v2, Laayz;

    .line 1812
    .line 1813
    iget-object v3, v2, Laayz;->c:Laaxd;

    .line 1814
    .line 1815
    iget-object v2, v2, Laayz;->a:Ljava/lang/Object;

    .line 1816
    .line 1817
    invoke-static {v3, v2}, Laawv;->i(Laaxd;Ljava/lang/Object;)I

    .line 1818
    .line 1819
    .line 1820
    move-result v2

    .line 1821
    add-int v16, v16, v2

    .line 1822
    .line 1823
    add-int/lit8 v7, v7, 0x1

    .line 1824
    .line 1825
    goto :goto_19

    .line 1826
    :cond_18
    add-int v9, v9, v16

    .line 1827
    .line 1828
    :cond_19
    return v9

    .line 1829
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_44
        :pswitch_43
        :pswitch_42
        :pswitch_41
        :pswitch_40
        :pswitch_3f
        :pswitch_3e
        :pswitch_3d
        :pswitch_3c
        :pswitch_3b
        :pswitch_3a
        :pswitch_39
        :pswitch_38
        :pswitch_37
        :pswitch_36
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final b(Ljava/lang/Object;)I
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    move v2, v1

    .line 4
    :goto_0
    iget-object v3, p0, Laayl;->c:[I

    .line 5
    .line 6
    array-length v3, v3

    .line 7
    const v4, 0xfffff

    .line 8
    .line 9
    .line 10
    if-ge v1, v3, :cond_4

    .line 11
    .line 12
    invoke-direct {p0, v1}, Laayl;->s(I)I

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    ushr-int/lit8 v5, v3, 0x14

    .line 17
    .line 18
    and-int/lit16 v5, v5, 0xff

    .line 19
    .line 20
    const/16 v6, 0x32

    .line 21
    .line 22
    if-le v5, v6, :cond_0

    .line 23
    .line 24
    const/16 v6, 0x45

    .line 25
    .line 26
    if-lt v5, v6, :cond_3

    .line 27
    .line 28
    :cond_0
    and-int/2addr v3, v4

    .line 29
    int-to-long v3, v3

    .line 30
    const/16 v6, 0x25

    .line 31
    .line 32
    const/16 v7, 0x20

    .line 33
    .line 34
    packed-switch v5, :pswitch_data_0

    .line 35
    .line 36
    .line 37
    goto/16 :goto_4

    .line 38
    .line 39
    :pswitch_0
    mul-int/lit8 v2, v2, 0x35

    .line 40
    .line 41
    sget-object v5, Laazn;->a:Laazm;

    .line 42
    .line 43
    invoke-virtual {v5, p1, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    goto/16 :goto_3

    .line 52
    .line 53
    :pswitch_1
    mul-int/lit8 v2, v2, 0x35

    .line 54
    .line 55
    sget-object v5, Laazn;->a:Laazm;

    .line 56
    .line 57
    invoke-virtual {v5, p1, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    goto/16 :goto_3

    .line 66
    .line 67
    :pswitch_2
    mul-int/lit8 v2, v2, 0x35

    .line 68
    .line 69
    sget-object v5, Laazn;->a:Laazm;

    .line 70
    .line 71
    invoke-virtual {v5, p1, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    if-eqz v3, :cond_1

    .line 76
    .line 77
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 78
    .line 79
    .line 80
    move-result v6

    .line 81
    goto :goto_1

    .line 82
    :pswitch_3
    mul-int/lit8 v2, v2, 0x35

    .line 83
    .line 84
    sget-object v5, Laazn;->a:Laazm;

    .line 85
    .line 86
    invoke-virtual {v5, p1, v3, v4}, Laazm;->h(Ljava/lang/Object;J)J

    .line 87
    .line 88
    .line 89
    move-result-wide v3

    .line 90
    sget-object v5, Laaxv;->a:[B

    .line 91
    .line 92
    goto/16 :goto_2

    .line 93
    .line 94
    :pswitch_4
    mul-int/lit8 v2, v2, 0x35

    .line 95
    .line 96
    sget-object v5, Laazn;->a:Laazm;

    .line 97
    .line 98
    invoke-virtual {v5, p1, v3, v4}, Laazm;->g(Ljava/lang/Object;J)I

    .line 99
    .line 100
    .line 101
    move-result v3

    .line 102
    goto/16 :goto_3

    .line 103
    .line 104
    :pswitch_5
    mul-int/lit8 v2, v2, 0x35

    .line 105
    .line 106
    sget-object v5, Laazn;->a:Laazm;

    .line 107
    .line 108
    invoke-virtual {v5, p1, v3, v4}, Laazm;->h(Ljava/lang/Object;J)J

    .line 109
    .line 110
    .line 111
    move-result-wide v3

    .line 112
    sget-object v5, Laaxv;->a:[B

    .line 113
    .line 114
    goto/16 :goto_2

    .line 115
    .line 116
    :pswitch_6
    mul-int/lit8 v2, v2, 0x35

    .line 117
    .line 118
    sget-object v5, Laazn;->a:Laazm;

    .line 119
    .line 120
    invoke-virtual {v5, p1, v3, v4}, Laazm;->g(Ljava/lang/Object;J)I

    .line 121
    .line 122
    .line 123
    move-result v3

    .line 124
    goto/16 :goto_3

    .line 125
    .line 126
    :pswitch_7
    mul-int/lit8 v2, v2, 0x35

    .line 127
    .line 128
    sget-object v5, Laazn;->a:Laazm;

    .line 129
    .line 130
    invoke-virtual {v5, p1, v3, v4}, Laazm;->g(Ljava/lang/Object;J)I

    .line 131
    .line 132
    .line 133
    move-result v3

    .line 134
    goto/16 :goto_3

    .line 135
    .line 136
    :pswitch_8
    mul-int/lit8 v2, v2, 0x35

    .line 137
    .line 138
    sget-object v5, Laazn;->a:Laazm;

    .line 139
    .line 140
    invoke-virtual {v5, p1, v3, v4}, Laazm;->g(Ljava/lang/Object;J)I

    .line 141
    .line 142
    .line 143
    move-result v3

    .line 144
    goto/16 :goto_3

    .line 145
    .line 146
    :pswitch_9
    mul-int/lit8 v2, v2, 0x35

    .line 147
    .line 148
    sget-object v5, Laazn;->a:Laazm;

    .line 149
    .line 150
    invoke-virtual {v5, p1, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 155
    .line 156
    .line 157
    move-result v3

    .line 158
    goto/16 :goto_3

    .line 159
    .line 160
    :pswitch_a
    mul-int/lit8 v2, v2, 0x35

    .line 161
    .line 162
    sget-object v5, Laazn;->a:Laazm;

    .line 163
    .line 164
    invoke-virtual {v5, p1, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    if-eqz v3, :cond_1

    .line 169
    .line 170
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 171
    .line 172
    .line 173
    move-result v6

    .line 174
    :cond_1
    :goto_1
    add-int/2addr v2, v6

    .line 175
    goto/16 :goto_4

    .line 176
    .line 177
    :pswitch_b
    mul-int/lit8 v2, v2, 0x35

    .line 178
    .line 179
    sget-object v5, Laazn;->a:Laazm;

    .line 180
    .line 181
    invoke-virtual {v5, p1, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v3

    .line 185
    check-cast v3, Ljava/lang/String;

    .line 186
    .line 187
    invoke-virtual {v3}, Ljava/lang/String;->hashCode()I

    .line 188
    .line 189
    .line 190
    move-result v3

    .line 191
    goto :goto_3

    .line 192
    :pswitch_c
    mul-int/lit8 v2, v2, 0x35

    .line 193
    .line 194
    sget-object v5, Laazn;->a:Laazm;

    .line 195
    .line 196
    invoke-virtual {v5, p1, v3, v4}, Laazm;->f(Ljava/lang/Object;J)Z

    .line 197
    .line 198
    .line 199
    move-result v3

    .line 200
    sget-object v4, Laaxv;->a:[B

    .line 201
    .line 202
    const/4 v4, 0x1

    .line 203
    if-eq v4, v3, :cond_2

    .line 204
    .line 205
    const/16 v3, 0x4d5

    .line 206
    .line 207
    goto :goto_3

    .line 208
    :cond_2
    const/16 v3, 0x4cf

    .line 209
    .line 210
    goto :goto_3

    .line 211
    :pswitch_d
    mul-int/lit8 v2, v2, 0x35

    .line 212
    .line 213
    sget-object v5, Laazn;->a:Laazm;

    .line 214
    .line 215
    invoke-virtual {v5, p1, v3, v4}, Laazm;->g(Ljava/lang/Object;J)I

    .line 216
    .line 217
    .line 218
    move-result v3

    .line 219
    goto :goto_3

    .line 220
    :pswitch_e
    mul-int/lit8 v2, v2, 0x35

    .line 221
    .line 222
    sget-object v5, Laazn;->a:Laazm;

    .line 223
    .line 224
    invoke-virtual {v5, p1, v3, v4}, Laazm;->h(Ljava/lang/Object;J)J

    .line 225
    .line 226
    .line 227
    move-result-wide v3

    .line 228
    sget-object v5, Laaxv;->a:[B

    .line 229
    .line 230
    goto :goto_2

    .line 231
    :pswitch_f
    mul-int/lit8 v2, v2, 0x35

    .line 232
    .line 233
    sget-object v5, Laazn;->a:Laazm;

    .line 234
    .line 235
    invoke-virtual {v5, p1, v3, v4}, Laazm;->g(Ljava/lang/Object;J)I

    .line 236
    .line 237
    .line 238
    move-result v3

    .line 239
    goto :goto_3

    .line 240
    :pswitch_10
    mul-int/lit8 v2, v2, 0x35

    .line 241
    .line 242
    sget-object v5, Laazn;->a:Laazm;

    .line 243
    .line 244
    invoke-virtual {v5, p1, v3, v4}, Laazm;->h(Ljava/lang/Object;J)J

    .line 245
    .line 246
    .line 247
    move-result-wide v3

    .line 248
    sget-object v5, Laaxv;->a:[B

    .line 249
    .line 250
    goto :goto_2

    .line 251
    :pswitch_11
    mul-int/lit8 v2, v2, 0x35

    .line 252
    .line 253
    sget-object v5, Laazn;->a:Laazm;

    .line 254
    .line 255
    invoke-virtual {v5, p1, v3, v4}, Laazm;->h(Ljava/lang/Object;J)J

    .line 256
    .line 257
    .line 258
    move-result-wide v3

    .line 259
    sget-object v5, Laaxv;->a:[B

    .line 260
    .line 261
    goto :goto_2

    .line 262
    :pswitch_12
    mul-int/lit8 v2, v2, 0x35

    .line 263
    .line 264
    sget-object v5, Laazn;->a:Laazm;

    .line 265
    .line 266
    invoke-virtual {v5, p1, v3, v4}, Laazm;->b(Ljava/lang/Object;J)F

    .line 267
    .line 268
    .line 269
    move-result v3

    .line 270
    invoke-static {v3}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 271
    .line 272
    .line 273
    move-result v3

    .line 274
    goto :goto_3

    .line 275
    :pswitch_13
    mul-int/lit8 v2, v2, 0x35

    .line 276
    .line 277
    sget-object v5, Laazn;->a:Laazm;

    .line 278
    .line 279
    invoke-virtual {v5, p1, v3, v4}, Laazm;->a(Ljava/lang/Object;J)D

    .line 280
    .line 281
    .line 282
    move-result-wide v3

    .line 283
    invoke-static {v3, v4}, Ljava/lang/Double;->doubleToLongBits(D)J

    .line 284
    .line 285
    .line 286
    move-result-wide v3

    .line 287
    sget-object v5, Laaxv;->a:[B

    .line 288
    .line 289
    :goto_2
    ushr-long v5, v3, v7

    .line 290
    .line 291
    xor-long/2addr v3, v5

    .line 292
    long-to-int v3, v3

    .line 293
    :goto_3
    add-int/2addr v2, v3

    .line 294
    :cond_3
    :goto_4
    add-int/lit8 v1, v1, 0x3

    .line 295
    .line 296
    goto/16 :goto_0

    .line 297
    .line 298
    :cond_4
    iget v1, p0, Laayl;->l:I

    .line 299
    .line 300
    :goto_5
    iget-object v3, p0, Laayl;->j:[I

    .line 301
    .line 302
    array-length v5, v3

    .line 303
    if-ge v1, v5, :cond_6

    .line 304
    .line 305
    aget v3, v3, v1

    .line 306
    .line 307
    invoke-direct {p0, p1, v0, v3}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 308
    .line 309
    .line 310
    move-result v5

    .line 311
    if-nez v5, :cond_5

    .line 312
    .line 313
    mul-int/lit8 v2, v2, 0x35

    .line 314
    .line 315
    invoke-direct {p0, v3}, Laayl;->s(I)I

    .line 316
    .line 317
    .line 318
    move-result v3

    .line 319
    and-int/2addr v3, v4

    .line 320
    sget-object v5, Laazn;->a:Laazm;

    .line 321
    .line 322
    int-to-long v6, v3

    .line 323
    invoke-virtual {v5, p1, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v3

    .line 327
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 328
    .line 329
    .line 330
    move-result v3

    .line 331
    add-int/2addr v2, v3

    .line 332
    :cond_5
    add-int/lit8 v1, v1, 0x1

    .line 333
    .line 334
    goto :goto_5

    .line 335
    :cond_6
    mul-int/lit8 v2, v2, 0x35

    .line 336
    .line 337
    move-object v0, p1

    .line 338
    check-cast v0, Laaxe;

    .line 339
    .line 340
    iget-object v0, v0, Laaxe;->cR:Laazj;

    .line 341
    .line 342
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 343
    .line 344
    .line 345
    move-result v0

    .line 346
    add-int/2addr v2, v0

    .line 347
    iget-boolean p0, p0, Laayl;->h:Z

    .line 348
    .line 349
    if-eqz p0, :cond_7

    .line 350
    .line 351
    mul-int/lit8 v2, v2, 0x35

    .line 352
    .line 353
    check-cast p1, Laaxc;

    .line 354
    .line 355
    iget-object p0, p1, Laaxc;->w:Laawv;

    .line 356
    .line 357
    invoke-virtual {p0}, Laawv;->hashCode()I

    .line 358
    .line 359
    .line 360
    move-result p0

    .line 361
    add-int/2addr v2, p0

    .line 362
    :cond_7
    return v2

    .line 363
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method final c(Ljava/lang/Object;[BIIILaavt;)I
    .locals 35

    move-object/from16 v0, p0

    move-object/from16 v2, p1

    move-object/from16 v7, p2

    move/from16 v8, p4

    move-object/from16 v10, p6

    .line 1
    invoke-static {v2}, Laayl;->A(Ljava/lang/Object;)V

    sget-object v1, Laayl;->b:Lsun/misc/Unsafe;

    move/from16 v3, p3

    const/4 v4, -0x1

    const/4 v5, 0x0

    const/4 v6, 0x0

    const v14, 0xfffff

    const/4 v15, 0x0

    :goto_0
    const-string v11, "Failed to parse the message."

    const/16 v16, 0x0

    if-ge v3, v8, :cond_6f

    add-int/lit8 v6, v3, 0x1

    .line 2
    aget-byte v3, v7, v3

    if-gez v3, :cond_0

    .line 3
    invoke-static {v3, v7, v6, v10}, Laavu;->m(I[BILaavt;)I

    move-result v6

    iget v3, v10, Laavt;->a:I

    :cond_0
    const v17, 0xfffff

    ushr-int/lit8 v13, v3, 0x3

    const/4 v12, 0x3

    if-le v13, v4, :cond_2

    div-int/2addr v5, v12

    iget v4, v0, Laayl;->e:I

    if-lt v13, v4, :cond_1

    iget v4, v0, Laayl;->f:I

    if-gt v13, v4, :cond_1

    .line 4
    invoke-direct {v0, v13, v5}, Laayl;->r(II)I

    move-result v4

    goto :goto_1

    :cond_1
    const/4 v4, -0x1

    goto :goto_1

    .line 5
    :cond_2
    invoke-direct {v0, v13}, Laayl;->p(I)I

    move-result v4

    :goto_1
    const-wide/16 v18, 0x1

    const-wide/16 v20, 0x0

    const/4 v12, -0x1

    if-ne v4, v12, :cond_3

    move-object v8, v1

    move-object v9, v10

    move-object/from16 v30, v11

    move/from16 v27, v14

    move/from16 v28, v15

    const/16 v24, 0x0

    move/from16 v11, p5

    move-object v14, v2

    move v10, v3

    move v3, v6

    move v15, v13

    goto/16 :goto_50

    :cond_3
    and-int/lit8 v12, v3, 0x7

    const/16 v22, 0x1

    .line 6
    iget-object v5, v0, Laayl;->c:[I

    add-int/lit8 v23, v4, 0x1

    move/from16 v24, v3

    .line 7
    aget v3, v5, v23

    move/from16 v23, v4

    ushr-int/lit8 v4, v3, 0x14

    move-object/from16 v25, v5

    and-int v5, v3, v17

    and-int/lit16 v4, v4, 0xff

    int-to-long v8, v5

    const/16 v5, 0x11

    const/high16 v26, 0x20000000

    move-wide/from16 v27, v8

    if-gt v4, v5, :cond_12

    add-int/lit8 v5, v23, 0x2

    .line 8
    aget v5, v25, v5

    ushr-int/lit8 v25, v5, 0x14

    shl-int v25, v22, v25

    and-int v5, v5, v17

    if-eq v5, v14, :cond_6

    move/from16 v8, v17

    if-eq v14, v8, :cond_4

    int-to-long v9, v14

    .line 9
    invoke-virtual {v1, v2, v9, v10, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    :cond_4
    if-ne v5, v8, :cond_5

    const/4 v15, 0x0

    goto :goto_2

    :cond_5
    int-to-long v8, v5

    .line 10
    invoke-virtual {v1, v2, v8, v9}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    move-result v8

    move v15, v8

    :goto_2
    move v14, v5

    :cond_6
    move-object/from16 v10, p6

    packed-switch v4, :pswitch_data_0

    move-object v8, v1

    move v2, v6

    move/from16 v9, v23

    const/4 v3, 0x3

    if-ne v12, v3, :cond_11

    shl-int/lit8 v3, v13, 0x3

    or-int v15, v15, v25

    or-int/lit8 v6, v3, 0x4

    move-object/from16 v3, p1

    .line 11
    invoke-direct {v0, v3, v9}, Laayl;->y(Ljava/lang/Object;I)Ljava/lang/Object;

    move-result-object v1

    move v4, v2

    .line 12
    invoke-direct {v0, v9}, Laayl;->w(I)Laayx;

    move-result-object v2

    move-object v5, v10

    move-object v10, v3

    move-object v3, v7

    move-object v7, v5

    move/from16 v5, p4

    .line 13
    invoke-static/range {v1 .. v7}, Laavu;->p(Ljava/lang/Object;Laayx;[BIIILaavt;)I

    move-result v2

    .line 14
    invoke-direct {v0, v10, v9, v1}, Laayl;->G(Ljava/lang/Object;ILjava/lang/Object;)V

    move v3, v2

    move/from16 v27, v14

    move/from16 v28, v15

    move/from16 v1, v24

    goto/16 :goto_14

    :pswitch_0
    if-nez v12, :cond_7

    or-int v15, v15, v25

    move-object/from16 v10, p6

    .line 15
    invoke-static {v7, v6, v10}, Laavu;->o([BILaavt;)I

    move-result v8

    iget-wide v3, v10, Laavt;->b:J

    .line 16
    sget v5, Laawj;->l:I

    ushr-long v5, v3, v22

    and-long v3, v3, v18

    neg-long v3, v3

    xor-long/2addr v5, v3

    move/from16 v9, v23

    move-wide/from16 v3, v27

    .line 17
    invoke-virtual/range {v1 .. v6}, Lsun/misc/Unsafe;->putLong(Ljava/lang/Object;JJ)V

    move-object/from16 v34, v2

    move-object v2, v1

    move-object/from16 v1, v34

    move/from16 v5, p4

    move v3, v8

    move/from16 v27, v14

    move/from16 v28, v15

    move-object v14, v1

    move-object v8, v2

    goto/16 :goto_f

    :cond_7
    move-object v9, v2

    move-object v2, v1

    move-object v1, v9

    move/from16 v9, v23

    move-object v10, v1

    goto/16 :goto_6

    :pswitch_1
    move-object v4, v2

    move-object v2, v1

    move-object v1, v4

    move-object/from16 v10, p6

    move/from16 v9, v23

    move/from16 v8, v24

    move-wide/from16 v4, v27

    if-nez v12, :cond_9

    or-int v15, v15, v25

    .line 18
    invoke-static {v7, v6, v10}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v6, v10, Laavt;->a:I

    .line 19
    sget v11, Laawj;->l:I

    ushr-int/lit8 v11, v6, 0x1

    and-int/lit8 v6, v6, 0x1

    neg-int v6, v6

    xor-int/2addr v11, v6

    .line 20
    invoke-virtual {v2, v1, v4, v5, v11}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto :goto_4

    :pswitch_2
    move-object v4, v2

    move-object v2, v1

    move-object v1, v4

    move-object/from16 v10, p6

    move/from16 v9, v23

    move/from16 v8, v24

    move-wide/from16 v4, v27

    if-nez v12, :cond_9

    .line 21
    invoke-static {v7, v6, v10}, Laavu;->l([BILaavt;)I

    move-result v6

    iget v11, v10, Laavt;->a:I

    .line 22
    invoke-direct {v0, v9}, Laayl;->v(I)Laaxj;

    move-result-object v12

    const/high16 v16, -0x80000000

    and-int v3, v3, v16

    if-eqz v3, :cond_8

    if-eqz v12, :cond_8

    invoke-interface {v12, v11}, Laaxj;->a(I)Z

    move-result v3

    if-nez v3, :cond_8

    .line 23
    invoke-static {v1}, Laayl;->d(Ljava/lang/Object;)Laazj;

    move-result-object v3

    int-to-long v4, v11

    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    invoke-virtual {v3, v8, v4}, Laazj;->e(ILjava/lang/Object;)V

    goto :goto_3

    :cond_8
    or-int v15, v15, v25

    .line 24
    invoke-virtual {v2, v1, v4, v5, v11}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    :goto_3
    move/from16 v5, p4

    move v3, v6

    goto :goto_5

    :pswitch_3
    move-object v3, v2

    move-object v2, v1

    move-object v1, v3

    move-object/from16 v10, p6

    move/from16 v9, v23

    move/from16 v8, v24

    move-wide/from16 v4, v27

    const/4 v3, 0x2

    if-ne v12, v3, :cond_9

    or-int v15, v15, v25

    .line 25
    invoke-static {v7, v6, v10}, Laavu;->b([BILaavt;)I

    move-result v3

    iget-object v6, v10, Laavt;->c:Ljava/lang/Object;

    .line 26
    invoke-virtual {v2, v1, v4, v5, v6}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    :goto_4
    move/from16 v5, p4

    :goto_5
    move/from16 v27, v14

    move/from16 v28, v15

    move-object v14, v1

    move v1, v8

    move v15, v13

    move-object v8, v2

    goto/16 :goto_58

    :cond_9
    move-object v10, v1

    move/from16 v24, v8

    :goto_6
    move-object v8, v2

    move v2, v6

    goto/16 :goto_12

    :pswitch_4
    move-object v3, v2

    move-object v2, v1

    move-object v1, v3

    move-object/from16 v10, p6

    move/from16 v9, v23

    move/from16 v8, v24

    const/4 v3, 0x2

    if-ne v12, v3, :cond_a

    or-int v15, v15, v25

    move-object v3, v1

    .line 27
    invoke-direct {v0, v3, v9}, Laayl;->y(Ljava/lang/Object;I)Ljava/lang/Object;

    move-result-object v1

    move-object v4, v2

    .line 28
    invoke-direct {v0, v9}, Laayl;->w(I)Laayx;

    move-result-object v2

    move-object v5, v7

    move-object v7, v3

    move-object v3, v5

    move-object v5, v10

    move-object v10, v4

    move v4, v6

    move-object v6, v5

    move/from16 v5, p4

    .line 29
    invoke-static/range {v1 .. v6}, Laavu;->q(Ljava/lang/Object;Laayx;[BIILaavt;)I

    move-result v2

    move-object v3, v1

    .line 30
    invoke-direct {v0, v7, v9, v3}, Laayl;->G(Ljava/lang/Object;ILjava/lang/Object;)V

    move v3, v2

    move v1, v8

    move-object v8, v10

    move/from16 v27, v14

    move/from16 v28, v15

    goto/16 :goto_b

    :cond_a
    move-object v7, v1

    move-object v10, v2

    move v2, v6

    move/from16 v24, v8

    goto/16 :goto_c

    :pswitch_5
    move-object v10, v1

    move-object v1, v7

    move/from16 v9, v23

    move-wide/from16 v4, v27

    const/4 v8, 0x2

    move-object v7, v2

    move v2, v6

    move-object/from16 v6, p6

    if-ne v12, v8, :cond_d

    or-int v15, v15, v25

    and-int v3, v3, v26

    if-eqz v3, :cond_b

    .line 31
    invoke-static {v1, v2, v6}, Laavu;->j([BILaavt;)I

    move-result v2

    goto :goto_7

    .line 32
    :cond_b
    invoke-static {v1, v2, v6}, Laavu;->i([BILaavt;)I

    move-result v2

    .line 33
    :goto_7
    iget-object v3, v6, Laavt;->c:Ljava/lang/Object;

    .line 34
    invoke-virtual {v10, v7, v4, v5, v3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    goto :goto_9

    :pswitch_6
    move-object v10, v1

    move-object v1, v7

    move/from16 v9, v23

    move-wide/from16 v4, v27

    move-object v7, v2

    move v2, v6

    move-object/from16 v6, p6

    if-nez v12, :cond_d

    or-int v15, v15, v25

    .line 35
    invoke-static {v1, v2, v6}, Laavu;->o([BILaavt;)I

    move-result v2

    iget-wide v11, v6, Laavt;->b:J

    cmp-long v3, v11, v20

    if-eqz v3, :cond_c

    move/from16 v3, v22

    goto :goto_8

    :cond_c
    const/4 v3, 0x0

    .line 36
    :goto_8
    sget-object v8, Laazn;->a:Laazm;

    .line 37
    invoke-virtual {v8, v7, v4, v5, v3}, Laazm;->c(Ljava/lang/Object;JZ)V

    :goto_9
    move/from16 v5, p4

    move v3, v2

    goto :goto_a

    :pswitch_7
    move-object v10, v1

    move-object v1, v7

    move/from16 v9, v23

    move-wide/from16 v4, v27

    const/4 v3, 0x5

    move-object v7, v2

    move v2, v6

    if-ne v12, v3, :cond_d

    add-int/lit8 v3, v2, 0x4

    or-int v15, v15, v25

    .line 38
    invoke-static {v1, v2}, Laavu;->c([BI)I

    move-result v2

    invoke-virtual {v10, v7, v4, v5, v2}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    move/from16 v5, p4

    :goto_a
    move-object v8, v10

    move/from16 v27, v14

    move/from16 v28, v15

    move/from16 v1, v24

    :goto_b
    move-object v14, v7

    goto/16 :goto_15

    :cond_d
    :goto_c
    move-object v8, v10

    move-object v10, v7

    goto/16 :goto_12

    :pswitch_8
    move-object v10, v1

    move-object v1, v7

    move/from16 v3, v22

    move/from16 v9, v23

    move-wide/from16 v4, v27

    move-object v7, v2

    move v2, v6

    if-ne v12, v3, :cond_e

    add-int/lit8 v8, v2, 0x8

    or-int v15, v15, v25

    move-wide v3, v4

    .line 39
    invoke-static {v1, v2}, Laavu;->s([BI)J

    move-result-wide v5

    move-object v2, v7

    move-object v1, v10

    invoke-virtual/range {v1 .. v6}, Lsun/misc/Unsafe;->putLong(Ljava/lang/Object;JJ)V

    goto :goto_d

    :cond_e
    move-object v4, v7

    move-object v1, v4

    move-object v4, v10

    goto/16 :goto_10

    :pswitch_9
    move-object v4, v1

    move-object v1, v2

    move v2, v6

    move/from16 v9, v23

    move-wide/from16 v5, v27

    if-nez v12, :cond_f

    or-int v15, v15, v25

    .line 40
    invoke-static {v7, v2, v10}, Laavu;->l([BILaavt;)I

    move-result v2

    iget v3, v10, Laavt;->a:I

    .line 41
    invoke-virtual {v4, v1, v5, v6, v3}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    move/from16 v5, p4

    move v3, v2

    goto :goto_e

    :pswitch_a
    move-object v4, v1

    move-object v1, v2

    move v2, v6

    move/from16 v9, v23

    move-wide/from16 v5, v27

    if-nez v12, :cond_f

    or-int v15, v15, v25

    .line 42
    invoke-static {v7, v2, v10}, Laavu;->o([BILaavt;)I

    move-result v8

    move-wide/from16 v27, v5

    iget-wide v5, v10, Laavt;->b:J

    move-object v2, v1

    move-object v1, v4

    move-wide/from16 v3, v27

    .line 43
    invoke-virtual/range {v1 .. v6}, Lsun/misc/Unsafe;->putLong(Ljava/lang/Object;JJ)V

    :goto_d
    move/from16 v5, p4

    move v3, v8

    move/from16 v27, v14

    move/from16 v28, v15

    move-object v8, v1

    move-object v14, v2

    goto :goto_f

    :pswitch_b
    move-object v4, v1

    move-object v1, v2

    move v2, v6

    move/from16 v9, v23

    move-wide/from16 v5, v27

    const/4 v3, 0x5

    if-ne v12, v3, :cond_f

    add-int/lit8 v3, v2, 0x4

    or-int v15, v15, v25

    .line 44
    invoke-static {v7, v2}, Laavu;->c([BI)I

    move-result v2

    invoke-static {v2}, Ljava/lang/Float;->intBitsToFloat(I)F

    move-result v2

    .line 45
    sget-object v8, Laazn;->a:Laazm;

    .line 46
    invoke-virtual {v8, v1, v5, v6, v2}, Laazm;->e(Ljava/lang/Object;JF)V

    move/from16 v5, p4

    :goto_e
    move-object v8, v4

    move/from16 v27, v14

    move/from16 v28, v15

    move-object v14, v1

    :goto_f
    move v15, v13

    move/from16 v1, v24

    goto/16 :goto_58

    :cond_f
    :goto_10
    move-object v10, v1

    goto :goto_11

    :pswitch_c
    move-object v4, v1

    move v2, v6

    move/from16 v3, v22

    move/from16 v9, v23

    move-wide/from16 v5, v27

    if-ne v12, v3, :cond_10

    add-int/lit8 v8, v2, 0x8

    or-int v15, v15, v25

    move-wide/from16 v27, v5

    .line 47
    invoke-static {v7, v2}, Laavu;->a([BI)D

    move-result-wide v5

    sget-object v1, Laazn;->a:Laazm;

    move-object/from16 v2, p1

    move-object v12, v4

    move-wide/from16 v3, v27

    .line 48
    invoke-virtual/range {v1 .. v6}, Laazm;->d(Ljava/lang/Object;JD)V

    move/from16 v5, p4

    move v3, v8

    move-object v8, v12

    move/from16 v27, v14

    move/from16 v28, v15

    move/from16 v1, v24

    move-object/from16 v14, p1

    goto/16 :goto_15

    :cond_10
    move-object/from16 v10, p1

    :goto_11
    move-object v8, v4

    goto :goto_12

    :cond_11
    move-object/from16 v10, p1

    :goto_12
    move-object/from16 v7, p2

    move v3, v2

    move-object/from16 v30, v11

    move/from16 v27, v14

    move/from16 v28, v15

    move/from16 v11, p5

    move-object v14, v10

    move v15, v13

    move/from16 v10, v24

    move/from16 v24, v9

    move-object/from16 v9, p6

    goto/16 :goto_50

    :cond_12
    move-object v8, v1

    move-object v10, v2

    move v2, v6

    move/from16 v9, v23

    move-wide/from16 v5, v27

    const/16 v1, 0x1b

    if-ne v4, v1, :cond_16

    const/4 v1, 0x2

    if-ne v12, v1, :cond_15

    .line 49
    invoke-virtual {v8, v10, v5, v6}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Laaxu;

    .line 50
    invoke-interface {v1}, Laaxu;->c()Z

    move-result v3

    if-nez v3, :cond_14

    .line 51
    invoke-interface {v1}, Laaxu;->size()I

    move-result v3

    if-nez v3, :cond_13

    const/16 v7, 0xa

    goto :goto_13

    :cond_13
    shl-int/lit8 v7, v3, 0x1

    .line 52
    :goto_13
    invoke-interface {v1, v7}, Laaxu;->e(I)Laaxu;

    move-result-object v1

    .line 53
    invoke-virtual {v8, v10, v5, v6, v1}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    :cond_14
    move-object v6, v1

    .line 54
    invoke-direct {v0, v9}, Laayl;->w(I)Laayx;

    move-result-object v1

    move-object/from16 v3, p2

    move/from16 v5, p4

    move-object/from16 v7, p6

    move v4, v2

    move/from16 v2, v24

    .line 55
    invoke-static/range {v1 .. v7}, Laavu;->g(Laayx;I[BIILaaxu;Laavt;)I

    move-result v1

    move v3, v1

    move v1, v2

    move/from16 v27, v14

    move/from16 v28, v15

    :goto_14
    move-object v14, v10

    :goto_15
    move v15, v13

    goto/16 :goto_58

    :cond_15
    move-object/from16 v4, p2

    move-object/from16 v5, p6

    move-object v7, v10

    move/from16 v27, v14

    move/from16 v28, v15

    move/from16 v10, v24

    move v14, v2

    move/from16 v24, v13

    move-object v13, v11

    goto/16 :goto_43

    :cond_16
    move/from16 v7, p4

    move/from16 v27, v14

    move/from16 v28, v15

    move/from16 v1, v24

    move v14, v2

    move/from16 v24, v13

    move-object/from16 v2, p2

    move-object/from16 v13, p6

    const/16 v15, 0x31

    move-object/from16 v30, v11

    const-string v11, "Protocol message had invalid UTF-8."

    move-object/from16 v31, v11

    const-string v11, ""

    if-gt v4, v15, :cond_53

    move v15, v4

    int-to-long v3, v3

    .line 56
    invoke-virtual {v8, v10, v5, v6}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    move-result-object v25

    move-wide/from16 v32, v3

    move-object/from16 v3, v25

    check-cast v3, Laaxu;

    .line 57
    invoke-interface {v3}, Laaxu;->c()Z

    move-result v4

    if-nez v4, :cond_17

    .line 58
    invoke-interface {v3}, Laaxu;->size()I

    move-result v4

    const/16 v22, 0x1

    shl-int/lit8 v4, v4, 0x1

    .line 59
    invoke-interface {v3, v4}, Laaxu;->e(I)Laaxu;

    move-result-object v3

    .line 60
    invoke-virtual {v8, v10, v5, v6, v3}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    :cond_17
    move-object v5, v3

    const-string v3, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    const/4 v4, 0x2

    packed-switch v15, :pswitch_data_1

    move v10, v1

    move-object v11, v5

    move v4, v7

    move-object v6, v13

    move v7, v14

    const/4 v3, 0x3

    if-ne v12, v3, :cond_51

    and-int/lit8 v3, v10, -0x8

    or-int/lit8 v5, v3, 0x4

    .line 61
    invoke-direct {v0, v9}, Laayl;->w(I)Laayx;

    move-result-object v1

    move v3, v7

    .line 62
    invoke-static/range {v1 .. v6}, Laavu;->d(Laayx;[BIIILaavt;)I

    move-result v7

    move v14, v3

    move v3, v5

    move v5, v4

    iget-object v4, v6, Laavt;->c:Ljava/lang/Object;

    .line 63
    invoke-interface {v11, v4}, Laaxu;->add(Ljava/lang/Object;)Z

    goto/16 :goto_39

    :pswitch_d
    if-ne v12, v4, :cond_19

    .line 64
    sget v4, Laavu;->a:I

    .line 65
    check-cast v5, Laaye;

    .line 66
    array-length v4, v2

    invoke-static {v2, v14, v4, v13}, Laavu;->e([BIILaavt;)I

    move-result v4

    iget v6, v13, Laavt;->a:I

    add-int/2addr v6, v4

    :goto_16
    if-ge v4, v6, :cond_18

    .line 67
    invoke-static {v2, v4, v13}, Laavu;->o([BILaavt;)I

    move-result v4

    iget-wide v11, v13, Laavt;->b:J

    .line 68
    sget v15, Laawj;->l:I

    const/16 v22, 0x1

    ushr-long v25, v11, v22

    and-long v11, v11, v18

    neg-long v11, v11

    xor-long v11, v25, v11

    invoke-virtual {v5, v11, v12}, Laaye;->f(J)V

    goto :goto_16

    :cond_18
    if-eq v4, v6, :cond_1b

    .line 69
    new-instance v0, Laaya;

    .line 70
    invoke-direct {v0, v3}, Laaya;-><init>(Ljava/lang/String;)V

    .line 71
    throw v0

    :cond_19
    if-nez v12, :cond_1f

    .line 72
    sget v3, Laavu;->a:I

    .line 73
    check-cast v5, Laaye;

    .line 74
    invoke-static {v2, v14, v13}, Laavu;->o([BILaavt;)I

    move-result v3

    iget-wide v11, v13, Laavt;->b:J

    .line 75
    sget v4, Laawj;->l:I

    const/16 v22, 0x1

    ushr-long v25, v11, v22

    and-long v11, v11, v18

    neg-long v11, v11

    xor-long v11, v25, v11

    invoke-virtual {v5, v11, v12}, Laaye;->f(J)V

    move v6, v3

    :goto_17
    if-ge v6, v7, :cond_1e

    .line 76
    invoke-static {v2, v6, v13}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v4, v13, Laavt;->a:I

    if-ne v1, v4, :cond_1e

    .line 77
    invoke-static {v2, v3, v13}, Laavu;->o([BILaavt;)I

    move-result v6

    iget-wide v3, v13, Laavt;->b:J

    const/16 v22, 0x1

    ushr-long v11, v3, v22

    and-long v3, v3, v18

    neg-long v3, v3

    xor-long/2addr v11, v3

    .line 78
    invoke-virtual {v5, v11, v12}, Laaye;->f(J)V

    goto :goto_17

    :pswitch_e
    if-ne v12, v4, :cond_1d

    .line 79
    sget v4, Laavu;->a:I

    .line 80
    check-cast v5, Laaxf;

    .line 81
    array-length v4, v2

    invoke-static {v2, v14, v4, v13}, Laavu;->e([BIILaavt;)I

    move-result v4

    iget v6, v13, Laavt;->a:I

    add-int/2addr v6, v4

    :goto_18
    if-ge v4, v6, :cond_1a

    .line 82
    invoke-static {v2, v4, v13}, Laavu;->l([BILaavt;)I

    move-result v4

    iget v11, v13, Laavt;->a:I

    .line 83
    sget v12, Laawj;->l:I

    ushr-int/lit8 v12, v11, 0x1

    const/16 v22, 0x1

    and-int/lit8 v11, v11, 0x1

    neg-int v11, v11

    xor-int/2addr v12, v11

    invoke-virtual {v5, v12}, Laaxf;->g(I)V

    goto :goto_18

    :cond_1a
    if-ne v4, v6, :cond_1c

    :cond_1b
    move v10, v1

    move v6, v4

    goto :goto_1a

    .line 84
    :cond_1c
    new-instance v0, Laaya;

    .line 85
    invoke-direct {v0, v3}, Laaya;-><init>(Ljava/lang/String;)V

    .line 86
    throw v0

    :cond_1d
    if-nez v12, :cond_1f

    .line 87
    sget v3, Laavu;->a:I

    .line 88
    check-cast v5, Laaxf;

    .line 89
    invoke-static {v2, v14, v13}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v4, v13, Laavt;->a:I

    .line 90
    sget v6, Laawj;->l:I

    ushr-int/lit8 v6, v4, 0x1

    const/16 v22, 0x1

    and-int/lit8 v4, v4, 0x1

    neg-int v4, v4

    xor-int/2addr v6, v4

    invoke-virtual {v5, v6}, Laaxf;->g(I)V

    move v6, v3

    :goto_19
    if-ge v6, v7, :cond_1e

    .line 91
    invoke-static {v2, v6, v13}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v4, v13, Laavt;->a:I

    if-ne v1, v4, :cond_1e

    .line 92
    invoke-static {v2, v3, v13}, Laavu;->l([BILaavt;)I

    move-result v6

    iget v3, v13, Laavt;->a:I

    ushr-int/lit8 v4, v3, 0x1

    const/16 v22, 0x1

    and-int/lit8 v3, v3, 0x1

    neg-int v3, v3

    xor-int/2addr v4, v3

    .line 93
    invoke-virtual {v5, v4}, Laaxf;->g(I)V

    goto :goto_19

    :cond_1e
    move v10, v1

    :goto_1a
    move v4, v7

    goto/16 :goto_3c

    :cond_1f
    move v10, v1

    move v4, v7

    goto/16 :goto_3b

    :pswitch_f
    if-ne v12, v4, :cond_20

    .line 94
    invoke-static {v2, v14, v5, v13}, Laavu;->h([BILaaxu;Laavt;)I

    move-result v3

    move v15, v1

    move v12, v14

    move v14, v7

    move-object v7, v13

    move/from16 v22, v3

    goto :goto_1b

    :cond_20
    if-nez v12, :cond_21

    move v4, v7

    move-object v6, v13

    move v3, v14

    .line 95
    invoke-static/range {v1 .. v6}, Laavu;->n(I[BIILaaxu;Laavt;)I

    move-result v7

    move v15, v1

    move v12, v3

    move v14, v4

    move v1, v7

    move-object v7, v6

    move/from16 v22, v1

    :goto_1b
    move-object v11, v2

    .line 96
    invoke-direct {v0, v9}, Laayl;->v(I)Laaxj;

    move-result-object v4

    move-object v3, v5

    const/4 v5, 0x0

    iget-object v6, v0, Laayl;->m:Laazi;

    move-object v1, v10

    move/from16 v2, v24

    .line 97
    invoke-static/range {v1 .. v6}, Laayy;->f(Ljava/lang/Object;ILjava/util/List;Laaxj;Ljava/lang/Object;Laazi;)Ljava/lang/Object;

    move-object v13, v7

    move-object v2, v11

    move v4, v14

    move v10, v15

    move/from16 v6, v22

    move v14, v12

    goto/16 :goto_3c

    :cond_21
    move v12, v14

    move v14, v7

    move v10, v1

    move v4, v14

    move v14, v12

    goto/16 :goto_3b

    :pswitch_10
    move v15, v1

    move-object v11, v2

    move v4, v14

    move/from16 v10, v24

    const/4 v1, 0x2

    move v14, v7

    move-object v7, v13

    if-ne v12, v1, :cond_25

    .line 98
    sget v1, Laavu;->a:I

    .line 99
    array-length v1, v11

    invoke-static {v11, v4, v1, v7}, Laavu;->e([BIILaavt;)I

    move-result v2

    iget v3, v7, Laavt;->a:I

    const-string v6, "Expected no InvalidProtocolBufferException as data UTF8 validity is not checked."

    if-nez v3, :cond_22

    .line 100
    sget-object v3, Laawg;->d:Laawg;

    invoke-interface {v5, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    goto :goto_1c

    .line 101
    :cond_22
    sget-object v12, Laawg;->d:Laawg;

    .line 102
    :try_start_0
    invoke-static {v11, v2, v3}, Laawg;->B([BII)Laawg;

    move-result-object v12
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_1

    .line 103
    invoke-interface {v5, v12}, Laaxu;->add(Ljava/lang/Object;)Z

    add-int/2addr v2, v3

    :goto_1c
    if-ge v2, v14, :cond_24

    .line 104
    invoke-static {v11, v2, v7}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v12, v7, Laavt;->a:I

    if-ne v15, v12, :cond_24

    .line 105
    invoke-static {v11, v3, v1, v7}, Laavu;->e([BIILaavt;)I

    move-result v2

    iget v3, v7, Laavt;->a:I

    if-nez v3, :cond_23

    sget-object v3, Laawg;->d:Laawg;

    .line 106
    invoke-interface {v5, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    goto :goto_1d

    .line 107
    :cond_23
    :try_start_1
    invoke-static {v11, v2, v3}, Laawg;->B([BII)Laawg;

    move-result-object v12
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    .line 108
    invoke-interface {v5, v12}, Laaxu;->add(Ljava/lang/Object;)Z

    add-int/2addr v2, v3

    :goto_1d
    goto :goto_1c

    :catch_0
    move-exception v0

    .line 109
    new-instance v1, Ljava/lang/AssertionError;

    .line 110
    invoke-direct {v1, v6, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw v1

    :cond_24
    move v6, v14

    move v14, v4

    move v4, v6

    move v6, v2

    move-object v13, v7

    move/from16 v24, v10

    move-object v2, v11

    goto/16 :goto_30

    :catch_1
    move-exception v0

    new-instance v1, Ljava/lang/AssertionError;

    .line 111
    invoke-direct {v1, v6, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw v1

    :pswitch_11
    move v15, v1

    move-object v11, v2

    move v4, v14

    move/from16 v10, v24

    const/4 v1, 0x2

    move v14, v7

    move-object v7, v13

    if-ne v12, v1, :cond_25

    .line 112
    invoke-direct {v0, v9}, Laayl;->w(I)Laayx;

    move-result-object v1

    move-object v6, v5

    move-object v3, v11

    move v5, v14

    move v2, v15

    .line 113
    invoke-static/range {v1 .. v7}, Laavu;->g(Laayx;I[BIILaaxu;Laavt;)I

    move-result v6

    move v14, v4

    move v4, v5

    move-object v13, v7

    move/from16 v24, v10

    move v10, v2

    move-object v2, v3

    goto/16 :goto_3c

    :cond_25
    move v2, v14

    move v14, v4

    move v4, v2

    move-object v13, v7

    move/from16 v24, v10

    move-object v2, v11

    goto/16 :goto_2e

    :pswitch_12
    move v15, v1

    move-object v6, v5

    move v5, v7

    move-object v7, v13

    move v4, v14

    move/from16 v10, v24

    const/4 v1, 0x2

    if-ne v12, v1, :cond_2e

    const-wide/32 v22, 0x20000000

    and-long v22, v32, v22

    cmp-long v1, v22, v20

    if-nez v1, :cond_28

    .line 114
    sget v1, Laavu;->a:I

    .line 115
    array-length v1, v2

    invoke-static {v2, v4, v1, v7}, Laavu;->e([BIILaavt;)I

    move-result v3

    iget v12, v7, Laavt;->a:I

    if-nez v12, :cond_26

    .line 116
    invoke-interface {v6, v11}, Laaxu;->add(Ljava/lang/Object;)Z

    move/from16 v24, v10

    goto :goto_1e

    .line 117
    :cond_26
    new-instance v13, Ljava/lang/String;

    move/from16 v24, v10

    .line 118
    sget-object v10, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {v13, v2, v3, v12, v10}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 119
    invoke-interface {v6, v13}, Laaxu;->add(Ljava/lang/Object;)Z

    add-int/2addr v3, v12

    :goto_1e
    if-ge v3, v5, :cond_2c

    .line 120
    invoke-static {v2, v3, v7}, Laavu;->l([BILaavt;)I

    move-result v10

    iget v12, v7, Laavt;->a:I

    if-ne v15, v12, :cond_2c

    .line 121
    invoke-static {v2, v10, v1, v7}, Laavu;->e([BIILaavt;)I

    move-result v3

    iget v10, v7, Laavt;->a:I

    if-nez v10, :cond_27

    .line 122
    invoke-interface {v6, v11}, Laaxu;->add(Ljava/lang/Object;)Z

    goto :goto_1f

    :cond_27
    new-instance v12, Ljava/lang/String;

    .line 123
    sget-object v13, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {v12, v2, v3, v10, v13}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 124
    invoke-interface {v6, v12}, Laaxu;->add(Ljava/lang/Object;)Z

    add-int/2addr v3, v10

    :goto_1f
    goto :goto_1e

    :cond_28
    move/from16 v24, v10

    .line 125
    sget v1, Laavu;->a:I

    .line 126
    array-length v1, v2

    invoke-static {v2, v4, v1, v7}, Laavu;->e([BIILaavt;)I

    move-result v3

    iget v10, v7, Laavt;->a:I

    if-nez v10, :cond_29

    .line 127
    invoke-interface {v6, v11}, Laaxu;->add(Ljava/lang/Object;)Z

    goto :goto_20

    :cond_29
    add-int v12, v3, v10

    .line 128
    invoke-static {v2, v3, v12}, Lzwz;->p([BII)Z

    move-result v13

    if-eqz v13, :cond_2d

    .line 129
    new-instance v13, Ljava/lang/String;

    move/from16 p3, v12

    .line 130
    sget-object v12, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {v13, v2, v3, v10, v12}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 131
    invoke-interface {v6, v13}, Laaxu;->add(Ljava/lang/Object;)Z

    move/from16 v3, p3

    :goto_20
    if-ge v3, v5, :cond_2c

    .line 132
    invoke-static {v2, v3, v7}, Laavu;->l([BILaavt;)I

    move-result v10

    iget v12, v7, Laavt;->a:I

    if-ne v15, v12, :cond_2c

    .line 133
    invoke-static {v2, v10, v1, v7}, Laavu;->e([BIILaavt;)I

    move-result v3

    iget v10, v7, Laavt;->a:I

    if-nez v10, :cond_2a

    .line 134
    invoke-interface {v6, v11}, Laaxu;->add(Ljava/lang/Object;)Z

    move/from16 v23, v1

    goto :goto_21

    :cond_2a
    add-int v12, v3, v10

    .line 135
    invoke-static {v2, v3, v12}, Lzwz;->p([BII)Z

    move-result v13

    if-eqz v13, :cond_2b

    .line 136
    new-instance v13, Ljava/lang/String;

    move/from16 v23, v1

    .line 137
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {v13, v2, v3, v10, v1}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 138
    invoke-interface {v6, v13}, Laaxu;->add(Ljava/lang/Object;)Z

    move v3, v12

    :goto_21
    move/from16 v1, v23

    goto :goto_20

    .line 139
    :cond_2b
    new-instance v0, Laaya;

    move-object/from16 v1, v31

    .line 140
    invoke-direct {v0, v1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 141
    throw v0

    :cond_2c
    move v6, v3

    goto/16 :goto_2f

    :cond_2d
    move-object/from16 v1, v31

    .line 142
    new-instance v0, Laaya;

    .line 143
    invoke-direct {v0, v1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 144
    throw v0

    :cond_2e
    move/from16 v24, v10

    goto/16 :goto_2d

    :pswitch_13
    move v15, v1

    move-object v6, v5

    move v5, v7

    move-object v7, v13

    move v4, v14

    const/4 v1, 0x2

    const/16 v22, 0x1

    if-ne v12, v1, :cond_31

    .line 145
    sget v1, Laavu;->a:I

    .line 146
    move-object v1, v6

    check-cast v1, Laavx;

    .line 147
    array-length v6, v2

    invoke-static {v2, v4, v6, v7}, Laavu;->e([BIILaavt;)I

    move-result v6

    iget v10, v7, Laavt;->a:I

    add-int/2addr v10, v6

    :goto_22
    if-ge v6, v10, :cond_30

    .line 148
    invoke-static {v2, v6, v7}, Laavu;->o([BILaavt;)I

    move-result v6

    iget-wide v11, v7, Laavt;->b:J

    cmp-long v11, v11, v20

    if-eqz v11, :cond_2f

    move/from16 v11, v22

    goto :goto_23

    :cond_2f
    const/4 v11, 0x0

    .line 149
    :goto_23
    invoke-virtual {v1, v11}, Laavx;->f(Z)V

    goto :goto_22

    :cond_30
    if-eq v6, v10, :cond_3f

    .line 150
    new-instance v0, Laaya;

    .line 151
    invoke-direct {v0, v3}, Laaya;-><init>(Ljava/lang/String;)V

    .line 152
    throw v0

    :cond_31
    if-nez v12, :cond_3e

    .line 153
    sget v1, Laavu;->a:I

    .line 154
    move-object v1, v6

    check-cast v1, Laavx;

    .line 155
    invoke-static {v2, v4, v7}, Laavu;->o([BILaavt;)I

    move-result v3

    iget-wide v10, v7, Laavt;->b:J

    cmp-long v6, v10, v20

    if-eqz v6, :cond_32

    move/from16 v6, v22

    goto :goto_24

    :cond_32
    const/4 v6, 0x0

    .line 156
    :goto_24
    invoke-virtual {v1, v6}, Laavx;->f(Z)V

    move v6, v3

    :goto_25
    if-ge v6, v5, :cond_3f

    .line 157
    invoke-static {v2, v6, v7}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v10, v7, Laavt;->a:I

    if-ne v15, v10, :cond_3f

    .line 158
    invoke-static {v2, v3, v7}, Laavu;->o([BILaavt;)I

    move-result v6

    iget-wide v10, v7, Laavt;->b:J

    cmp-long v3, v10, v20

    if-eqz v3, :cond_33

    move/from16 v3, v22

    goto :goto_26

    :cond_33
    const/4 v3, 0x0

    .line 159
    :goto_26
    invoke-virtual {v1, v3}, Laavx;->f(Z)V

    goto :goto_25

    :pswitch_14
    move v15, v1

    move-object v6, v5

    move v5, v7

    move-object v7, v13

    move v4, v14

    const/4 v1, 0x2

    const/16 v22, 0x1

    if-ne v12, v1, :cond_38

    .line 160
    sget v1, Laavu;->a:I

    .line 161
    move-object v1, v6

    check-cast v1, Laaxf;

    .line 162
    array-length v6, v2

    invoke-static {v2, v4, v6, v7}, Laavu;->e([BIILaavt;)I

    move-result v6

    iget v10, v7, Laavt;->a:I

    add-int v11, v6, v10

    iget v12, v1, Laaxf;->c:I

    div-int/lit8 v10, v10, 0x4

    add-int/2addr v12, v10

    iget-object v10, v1, Laaxf;->b:[I

    .line 163
    array-length v10, v10

    if-le v12, v10, :cond_36

    const/16 v13, 0xa

    if-nez v10, :cond_34

    .line 164
    invoke-static {v12, v13}, Ljava/lang/Math;->max(II)I

    move-result v10

    new-array v10, v10, [I

    iput-object v10, v1, Laaxf;->b:[I

    goto :goto_28

    :cond_34
    :goto_27
    if-ge v10, v12, :cond_35

    mul-int/lit8 v10, v10, 0x3

    const/16 v29, 0x2

    div-int/lit8 v10, v10, 0x2

    add-int/lit8 v10, v10, 0x1

    .line 165
    invoke-static {v10, v13}, Ljava/lang/Math;->max(II)I

    move-result v10

    goto :goto_27

    :cond_35
    iget-object v12, v1, Laaxf;->b:[I

    .line 166
    invoke-static {v12, v10}, Ljava/util/Arrays;->copyOf([II)[I

    move-result-object v10

    iput-object v10, v1, Laaxf;->b:[I

    :cond_36
    :goto_28
    if-ge v6, v11, :cond_37

    .line 167
    invoke-static {v2, v6}, Laavu;->c([BI)I

    move-result v10

    invoke-virtual {v1, v10}, Laaxf;->g(I)V

    add-int/lit8 v6, v6, 0x4

    goto :goto_28

    :cond_37
    if-eq v6, v11, :cond_3f

    .line 168
    new-instance v0, Laaya;

    .line 169
    invoke-direct {v0, v3}, Laaya;-><init>(Ljava/lang/String;)V

    .line 170
    throw v0

    :cond_38
    const/4 v3, 0x5

    if-ne v12, v3, :cond_3e

    add-int/lit8 v1, v4, 0x4

    .line 171
    sget v3, Laavu;->a:I

    .line 172
    move-object v3, v6

    check-cast v3, Laaxf;

    .line 173
    invoke-static {v2, v4}, Laavu;->c([BI)I

    move-result v6

    invoke-virtual {v3, v6}, Laaxf;->g(I)V

    move v6, v1

    :goto_29
    if-ge v6, v5, :cond_3f

    .line 174
    invoke-static {v2, v6, v7}, Laavu;->l([BILaavt;)I

    move-result v1

    iget v10, v7, Laavt;->a:I

    if-ne v15, v10, :cond_3f

    .line 175
    invoke-static {v2, v1}, Laavu;->c([BI)I

    move-result v6

    invoke-virtual {v3, v6}, Laaxf;->g(I)V

    add-int/lit8 v6, v1, 0x4

    goto :goto_29

    :pswitch_15
    move v15, v1

    move-object v6, v5

    move v5, v7

    move-object v7, v13

    move v4, v14

    const/4 v1, 0x2

    const/16 v22, 0x1

    if-ne v12, v1, :cond_3d

    .line 176
    sget v1, Laavu;->a:I

    .line 177
    move-object v1, v6

    check-cast v1, Laaye;

    .line 178
    array-length v6, v2

    invoke-static {v2, v4, v6, v7}, Laavu;->e([BIILaavt;)I

    move-result v6

    iget v10, v7, Laavt;->a:I

    add-int v11, v6, v10

    iget v12, v1, Laaye;->c:I

    div-int/lit8 v10, v10, 0x8

    add-int/2addr v12, v10

    iget-object v10, v1, Laaye;->b:[J

    .line 179
    array-length v10, v10

    if-le v12, v10, :cond_3b

    const/16 v13, 0xa

    if-nez v10, :cond_39

    .line 180
    invoke-static {v12, v13}, Ljava/lang/Math;->max(II)I

    move-result v10

    new-array v10, v10, [J

    iput-object v10, v1, Laaye;->b:[J

    goto :goto_2b

    :cond_39
    :goto_2a
    if-ge v10, v12, :cond_3a

    mul-int/lit8 v10, v10, 0x3

    const/16 v29, 0x2

    div-int/lit8 v10, v10, 0x2

    add-int/lit8 v10, v10, 0x1

    .line 181
    invoke-static {v10, v13}, Ljava/lang/Math;->max(II)I

    move-result v10

    goto :goto_2a

    :cond_3a
    iget-object v12, v1, Laaye;->b:[J

    .line 182
    invoke-static {v12, v10}, Ljava/util/Arrays;->copyOf([JI)[J

    move-result-object v10

    iput-object v10, v1, Laaye;->b:[J

    :cond_3b
    :goto_2b
    if-ge v6, v11, :cond_3c

    .line 183
    invoke-static {v2, v6}, Laavu;->s([BI)J

    move-result-wide v12

    invoke-virtual {v1, v12, v13}, Laaye;->f(J)V

    add-int/lit8 v6, v6, 0x8

    goto :goto_2b

    :cond_3c
    if-eq v6, v11, :cond_3f

    .line 184
    new-instance v0, Laaya;

    .line 185
    invoke-direct {v0, v3}, Laaya;-><init>(Ljava/lang/String;)V

    .line 186
    throw v0

    :cond_3d
    move/from16 v3, v22

    if-ne v12, v3, :cond_3e

    add-int/lit8 v1, v4, 0x8

    .line 187
    sget v3, Laavu;->a:I

    .line 188
    move-object v3, v6

    check-cast v3, Laaye;

    .line 189
    invoke-static {v2, v4}, Laavu;->s([BI)J

    move-result-wide v10

    invoke-virtual {v3, v10, v11}, Laaye;->f(J)V

    move v6, v1

    :goto_2c
    if-ge v6, v5, :cond_3f

    .line 190
    invoke-static {v2, v6, v7}, Laavu;->l([BILaavt;)I

    move-result v1

    iget v10, v7, Laavt;->a:I

    if-ne v15, v10, :cond_3f

    .line 191
    invoke-static {v2, v1}, Laavu;->s([BI)J

    move-result-wide v10

    invoke-virtual {v3, v10, v11}, Laaye;->f(J)V

    add-int/lit8 v6, v1, 0x8

    goto :goto_2c

    :cond_3e
    :goto_2d
    move v14, v4

    move v4, v5

    move-object v13, v7

    :goto_2e
    move v10, v15

    goto/16 :goto_3b

    :pswitch_16
    move v15, v1

    move-object v6, v5

    move v5, v7

    move-object v7, v13

    move v4, v14

    const/4 v1, 0x2

    if-ne v12, v1, :cond_40

    .line 192
    invoke-static {v2, v4, v6, v7}, Laavu;->h([BILaaxu;Laavt;)I

    move-result v6

    :cond_3f
    :goto_2f
    move v14, v4

    move v4, v5

    move-object v13, v7

    :goto_30
    move v10, v15

    goto/16 :goto_3c

    :cond_40
    if-nez v12, :cond_41

    move v3, v4

    move v4, v5

    move-object v5, v6

    move-object v6, v7

    move v1, v15

    .line 193
    invoke-static/range {v1 .. v6}, Laavu;->n(I[BIILaaxu;Laavt;)I

    move-result v5

    move v10, v1

    move v14, v3

    move-object v13, v6

    move v6, v5

    goto/16 :goto_3c

    :cond_41
    move-object v6, v7

    move v10, v15

    move v14, v4

    move v4, v5

    move-object v13, v6

    goto/16 :goto_3b

    :pswitch_17
    move v10, v1

    move-object v11, v5

    move v4, v7

    move-object v6, v13

    move v7, v14

    const/4 v1, 0x2

    if-ne v12, v1, :cond_43

    .line 194
    sget v1, Laavu;->a:I

    .line 195
    move-object v5, v11

    check-cast v5, Laaye;

    .line 196
    array-length v1, v2

    invoke-static {v2, v7, v1, v6}, Laavu;->e([BIILaavt;)I

    move-result v1

    iget v11, v6, Laavt;->a:I

    add-int/2addr v11, v1

    :goto_31
    if-ge v1, v11, :cond_42

    .line 197
    invoke-static {v2, v1, v6}, Laavu;->o([BILaavt;)I

    move-result v1

    iget-wide v12, v6, Laavt;->b:J

    .line 198
    invoke-virtual {v5, v12, v13}, Laaye;->f(J)V

    goto :goto_31

    :cond_42
    if-eq v1, v11, :cond_4e

    .line 199
    new-instance v0, Laaya;

    .line 200
    invoke-direct {v0, v3}, Laaya;-><init>(Ljava/lang/String;)V

    .line 201
    throw v0

    :cond_43
    if-nez v12, :cond_51

    .line 202
    sget v1, Laavu;->a:I

    .line 203
    move-object v5, v11

    check-cast v5, Laaye;

    .line 204
    invoke-static {v2, v7, v6}, Laavu;->o([BILaavt;)I

    move-result v1

    iget-wide v11, v6, Laavt;->b:J

    .line 205
    invoke-virtual {v5, v11, v12}, Laaye;->f(J)V

    :goto_32
    if-ge v1, v4, :cond_4e

    .line 206
    invoke-static {v2, v1, v6}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v11, v6, Laavt;->a:I

    if-ne v10, v11, :cond_4e

    .line 207
    invoke-static {v2, v3, v6}, Laavu;->o([BILaavt;)I

    move-result v1

    iget-wide v11, v6, Laavt;->b:J

    .line 208
    invoke-virtual {v5, v11, v12}, Laaye;->f(J)V

    goto :goto_32

    :pswitch_18
    move v10, v1

    move-object v11, v5

    move v4, v7

    move-object v6, v13

    move v7, v14

    const/4 v1, 0x2

    if-ne v12, v1, :cond_48

    .line 209
    sget v1, Laavu;->a:I

    .line 210
    move-object v5, v11

    check-cast v5, Laawx;

    .line 211
    array-length v1, v2

    invoke-static {v2, v7, v1, v6}, Laavu;->e([BIILaavt;)I

    move-result v1

    iget v11, v6, Laavt;->a:I

    add-int v12, v1, v11

    iget v13, v5, Laawx;->c:I

    div-int/lit8 v11, v11, 0x4

    add-int/2addr v13, v11

    iget-object v11, v5, Laawx;->b:[F

    .line 212
    array-length v11, v11

    if-le v13, v11, :cond_46

    const/16 v15, 0xa

    if-nez v11, :cond_44

    .line 213
    invoke-static {v13, v15}, Ljava/lang/Math;->max(II)I

    move-result v11

    new-array v11, v11, [F

    iput-object v11, v5, Laawx;->b:[F

    goto :goto_34

    :cond_44
    :goto_33
    if-ge v11, v13, :cond_45

    mul-int/lit8 v11, v11, 0x3

    const/16 v29, 0x2

    div-int/lit8 v11, v11, 0x2

    const/16 v22, 0x1

    add-int/lit8 v11, v11, 0x1

    .line 214
    invoke-static {v11, v15}, Ljava/lang/Math;->max(II)I

    move-result v11

    goto :goto_33

    :cond_45
    iget-object v13, v5, Laawx;->b:[F

    .line 215
    invoke-static {v13, v11}, Ljava/util/Arrays;->copyOf([FI)[F

    move-result-object v11

    iput-object v11, v5, Laawx;->b:[F

    :cond_46
    :goto_34
    if-ge v1, v12, :cond_47

    .line 216
    invoke-static {v2, v1}, Laavu;->c([BI)I

    move-result v11

    invoke-static {v11}, Ljava/lang/Float;->intBitsToFloat(I)F

    move-result v11

    .line 217
    invoke-virtual {v5, v11}, Laawx;->g(F)V

    add-int/lit8 v1, v1, 0x4

    goto :goto_34

    :cond_47
    if-eq v1, v12, :cond_4e

    .line 218
    new-instance v0, Laaya;

    .line 219
    invoke-direct {v0, v3}, Laaya;-><init>(Ljava/lang/String;)V

    .line 220
    throw v0

    :cond_48
    const/4 v3, 0x5

    if-ne v12, v3, :cond_51

    add-int/lit8 v1, v7, 0x4

    .line 221
    sget v3, Laavu;->a:I

    .line 222
    move-object v5, v11

    check-cast v5, Laawx;

    .line 223
    invoke-static {v2, v7}, Laavu;->c([BI)I

    move-result v3

    invoke-static {v3}, Ljava/lang/Float;->intBitsToFloat(I)F

    move-result v3

    .line 224
    invoke-virtual {v5, v3}, Laawx;->g(F)V

    :goto_35
    if-ge v1, v4, :cond_4e

    .line 225
    invoke-static {v2, v1, v6}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v11, v6, Laavt;->a:I

    if-ne v10, v11, :cond_4e

    .line 226
    invoke-static {v2, v3}, Laavu;->c([BI)I

    move-result v1

    invoke-static {v1}, Ljava/lang/Float;->intBitsToFloat(I)F

    move-result v1

    .line 227
    invoke-virtual {v5, v1}, Laawx;->g(F)V

    add-int/lit8 v1, v3, 0x4

    goto :goto_35

    :pswitch_19
    move v10, v1

    move-object v11, v5

    move v4, v7

    move-object v6, v13

    move v7, v14

    const/4 v1, 0x2

    if-ne v12, v1, :cond_4d

    .line 228
    sget v1, Laavu;->a:I

    .line 229
    move-object v5, v11

    check-cast v5, Laawp;

    .line 230
    array-length v1, v2

    invoke-static {v2, v7, v1, v6}, Laavu;->e([BIILaavt;)I

    move-result v1

    iget v11, v6, Laavt;->a:I

    add-int v12, v1, v11

    iget v13, v5, Laawp;->c:I

    div-int/lit8 v11, v11, 0x8

    add-int/2addr v13, v11

    iget-object v11, v5, Laawp;->b:[D

    .line 231
    array-length v11, v11

    if-le v13, v11, :cond_4b

    const/16 v15, 0xa

    if-nez v11, :cond_49

    .line 232
    invoke-static {v13, v15}, Ljava/lang/Math;->max(II)I

    move-result v11

    new-array v11, v11, [D

    iput-object v11, v5, Laawp;->b:[D

    goto :goto_37

    :cond_49
    :goto_36
    if-ge v11, v13, :cond_4a

    mul-int/lit8 v11, v11, 0x3

    const/16 v29, 0x2

    div-int/lit8 v11, v11, 0x2

    const/16 v22, 0x1

    add-int/lit8 v11, v11, 0x1

    .line 233
    invoke-static {v11, v15}, Ljava/lang/Math;->max(II)I

    move-result v11

    goto :goto_36

    :cond_4a
    iget-object v13, v5, Laawp;->b:[D

    .line 234
    invoke-static {v13, v11}, Ljava/util/Arrays;->copyOf([DI)[D

    move-result-object v11

    iput-object v11, v5, Laawp;->b:[D

    :cond_4b
    :goto_37
    if-ge v1, v12, :cond_4c

    .line 235
    invoke-static {v2, v1}, Laavu;->a([BI)D

    move-result-wide v13

    invoke-virtual {v5, v13, v14}, Laawp;->g(D)V

    add-int/lit8 v1, v1, 0x8

    goto :goto_37

    :cond_4c
    if-eq v1, v12, :cond_4e

    .line 236
    new-instance v0, Laaya;

    .line 237
    invoke-direct {v0, v3}, Laaya;-><init>(Ljava/lang/String;)V

    .line 238
    throw v0

    :cond_4d
    const/4 v3, 0x1

    if-ne v12, v3, :cond_51

    add-int/lit8 v1, v7, 0x8

    .line 239
    sget v3, Laavu;->a:I

    .line 240
    move-object v5, v11

    check-cast v5, Laawp;

    .line 241
    invoke-static {v2, v7}, Laavu;->a([BI)D

    move-result-wide v11

    invoke-virtual {v5, v11, v12}, Laawp;->g(D)V

    :goto_38
    if-ge v1, v4, :cond_4e

    .line 242
    invoke-static {v2, v1, v6}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v11, v6, Laavt;->a:I

    if-ne v10, v11, :cond_4e

    .line 243
    invoke-static {v2, v3}, Laavu;->a([BI)D

    move-result-wide v11

    invoke-virtual {v5, v11, v12}, Laawp;->g(D)V

    add-int/lit8 v1, v3, 0x8

    goto :goto_38

    :cond_4e
    move-object v13, v6

    move v14, v7

    move v6, v1

    goto :goto_3c

    :goto_39
    if-ge v7, v5, :cond_50

    move v5, v3

    .line 244
    invoke-static {v2, v7, v6}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v4, v6, Laavt;->a:I

    if-ne v10, v4, :cond_4f

    move/from16 v4, p4

    .line 245
    invoke-static/range {v1 .. v6}, Laavu;->d(Laayx;[BIIILaavt;)I

    move-result v7

    move-object v13, v6

    iget-object v3, v13, Laavt;->c:Ljava/lang/Object;

    .line 246
    invoke-interface {v11, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    move v3, v5

    move v5, v4

    goto :goto_39

    :cond_4f
    move/from16 v4, p4

    goto :goto_3a

    :cond_50
    move v4, v5

    :goto_3a
    move-object v13, v6

    move v6, v7

    goto :goto_3c

    :cond_51
    move-object v13, v6

    move v14, v7

    :goto_3b
    move v6, v14

    :goto_3c
    if-eq v6, v14, :cond_52

    move-object/from16 v14, p1

    move v5, v4

    move v3, v6

    move v1, v10

    goto/16 :goto_42

    :cond_52
    move-object/from16 v14, p1

    move/from16 v11, p5

    move-object v7, v2

    move v3, v6

    move/from16 v15, v24

    move/from16 v24, v9

    move-object v9, v13

    goto/16 :goto_50

    :cond_53
    move v10, v1

    move v15, v4

    move v4, v7

    move-object/from16 v1, v31

    const/16 v7, 0x32

    if-ne v15, v7, :cond_5e

    const/4 v7, 0x2

    if-ne v12, v7, :cond_5d

    .line 247
    invoke-direct {v0, v9}, Laayl;->x(I)Ljava/lang/Object;

    move-result-object v1

    move-object/from16 v7, p1

    .line 248
    invoke-virtual {v8, v7, v5, v6}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    move-result-object v3

    .line 249
    invoke-static {v3}, Lzws;->h(Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_54

    .line 250
    sget-object v11, Laayf;->a:Laayf;

    invoke-virtual {v11}, Laayf;->a()Laayf;

    move-result-object v11

    .line 251
    invoke-static {v11, v3}, Lzws;->g(Ljava/lang/Object;Ljava/lang/Object;)Laayf;

    .line 252
    invoke-virtual {v8, v7, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    move-object v3, v11

    .line 253
    :cond_54
    check-cast v1, Lzxb;

    iget-object v1, v1, Lzxb;->a:Ljava/lang/Object;

    .line 254
    move-object v11, v3

    check-cast v11, Laayf;

    .line 255
    invoke-static {v2, v14, v4, v13}, Laavu;->e([BIILaavt;)I

    move-result v3

    iget v5, v13, Laavt;->a:I

    add-int v12, v3, v5

    move-object v15, v1

    check-cast v15, Laegx;

    iget-object v1, v15, Laegx;->c:Ljava/lang/Object;

    iget-object v5, v15, Laegx;->d:Ljava/lang/Object;

    move-object v6, v5

    :goto_3d
    if-ge v3, v12, :cond_5a

    move-object/from16 p3, v1

    add-int/lit8 v1, v3, 0x1

    .line 256
    aget-byte v3, v2, v3

    if-gez v3, :cond_55

    .line 257
    invoke-static {v3, v2, v1, v13}, Laavu;->m(I[BILaavt;)I

    move-result v1

    iget v3, v13, Laavt;->a:I

    :cond_55
    move/from16 v23, v1

    ushr-int/lit8 v1, v3, 0x3

    and-int/lit8 v2, v3, 0x7

    const/4 v4, 0x1

    if-eq v1, v4, :cond_58

    const/4 v4, 0x2

    if-eq v1, v4, :cond_56

    move-object v1, v13

    move-object/from16 v13, p3

    move-object/from16 p3, v5

    move-object v5, v1

    move-object/from16 v4, p2

    move/from16 v1, p4

    move-object v2, v6

    move/from16 v6, v23

    goto/16 :goto_40

    .line 258
    :cond_56
    iget-object v1, v15, Laegx;->b:Ljava/lang/Object;

    move-object v4, v1

    check-cast v4, Laazq;

    iget v1, v4, Laazq;->t:I

    if-ne v2, v1, :cond_57

    move-object v1, v5

    .line 259
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v5

    move/from16 v3, p4

    move-object v6, v13

    move/from16 v2, v23

    move-object/from16 v13, p3

    move-object/from16 p3, v1

    move-object/from16 v1, p2

    .line 260
    invoke-static/range {v1 .. v6}, Laayl;->P([BIILaazq;Ljava/lang/Class;Laavt;)I

    move-result v2

    move-object v1, v6

    iget-object v3, v1, Laavt;->c:Ljava/lang/Object;

    move-object/from16 v4, p2

    move-object v5, v1

    move-object v6, v3

    move/from16 v1, p4

    goto :goto_3e

    :cond_57
    move-object v1, v13

    move-object/from16 v13, p3

    move-object/from16 p3, v5

    goto :goto_3f

    :cond_58
    move-object v1, v13

    move-object/from16 v13, p3

    move-object/from16 p3, v5

    iget-object v4, v15, Laegx;->a:Ljava/lang/Object;

    check-cast v4, Laazq;

    iget v5, v4, Laazq;->t:I

    if-ne v2, v5, :cond_59

    const/4 v5, 0x0

    move/from16 v3, p4

    move-object v13, v6

    move/from16 v2, v23

    move-object v6, v1

    move-object/from16 v1, p2

    .line 261
    invoke-static/range {v1 .. v6}, Laayl;->P([BIILaazq;Ljava/lang/Class;Laavt;)I

    move-result v2

    move-object v4, v1

    move v1, v3

    move-object v5, v6

    iget-object v3, v5, Laavt;->c:Ljava/lang/Object;

    move-object v6, v13

    move-object v13, v3

    :goto_3e
    move v3, v2

    goto :goto_41

    :cond_59
    :goto_3f
    move-object/from16 v4, p2

    move-object v5, v1

    move-object v2, v6

    move/from16 v6, v23

    move/from16 v1, p4

    .line 262
    :goto_40
    invoke-static {v3, v4, v6, v1, v5}, Laavu;->r(I[BIILaavt;)I

    move-result v3

    move-object v6, v2

    :goto_41
    move-object v2, v4

    move v4, v1

    move-object v1, v13

    move-object v13, v5

    move-object/from16 v5, p3

    goto/16 :goto_3d

    :cond_5a
    move-object v5, v13

    move-object v13, v1

    move v1, v4

    move-object v4, v2

    move-object v2, v6

    if-ne v3, v12, :cond_5c

    .line 263
    invoke-interface {v11, v13, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    if-eq v12, v14, :cond_5b

    move v5, v1

    move-object v14, v7

    move v1, v10

    move v3, v12

    :goto_42
    move/from16 v15, v24

    goto/16 :goto_58

    :cond_5b
    move/from16 v11, p5

    move-object v14, v7

    move v3, v12

    move/from16 v15, v24

    move-object v7, v4

    move/from16 v24, v9

    goto :goto_44

    .line 264
    :cond_5c
    new-instance v0, Laaya;

    move-object/from16 v13, v30

    .line 265
    invoke-direct {v0, v13}, Laaya;-><init>(Ljava/lang/String;)V

    .line 266
    throw v0

    :cond_5d
    move-object/from16 v7, p1

    move-object v5, v13

    move-object/from16 v13, v30

    move-object v4, v2

    :goto_43
    move/from16 v11, p5

    move-object/from16 v30, v13

    move v3, v14

    move/from16 v15, v24

    move-object v14, v7

    move/from16 v24, v9

    move-object v7, v4

    :goto_44
    move-object v9, v5

    goto/16 :goto_50

    :cond_5e
    move-object/from16 v7, p1

    move-object v4, v2

    move-object/from16 v13, v30

    add-int/lit8 v2, v9, 0x2

    .line 267
    aget v2, v25, v2

    const v17, 0xfffff

    and-int v2, v2, v17

    move/from16 v23, v3

    int-to-long v2, v2

    packed-switch v15, :pswitch_data_2

    move-object v15, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v15

    move-object/from16 v30, v13

    move/from16 v15, v24

    move/from16 v24, v9

    goto/16 :goto_4a

    :pswitch_1a
    const/4 v15, 0x3

    if-ne v12, v15, :cond_5f

    and-int/lit8 v3, v10, -0x8

    or-int/lit8 v6, v3, 0x4

    move/from16 v15, v24

    .line 268
    invoke-direct {v0, v7, v15, v9}, Laayl;->z(Ljava/lang/Object;II)Ljava/lang/Object;

    move-result-object v1

    .line 269
    invoke-direct {v0, v9}, Laayl;->w(I)Laayx;

    move-result-object v2

    move/from16 v5, p4

    move-object v3, v4

    move v4, v14

    move-object v14, v7

    move-object/from16 v7, p6

    .line 270
    invoke-static/range {v1 .. v7}, Laavu;->p(Ljava/lang/Object;Laayx;[BIIILaavt;)I

    move-result v6

    move-object v2, v1

    move-object v1, v3

    .line 271
    invoke-direct {v0, v14, v15, v9, v2}, Laayl;->H(Ljava/lang/Object;IILjava/lang/Object;)V

    goto/16 :goto_46

    :cond_5f
    move-object v1, v4

    move v4, v14

    move/from16 v15, v24

    move-object v14, v7

    goto/16 :goto_49

    :pswitch_1b
    move-object v1, v4

    move v4, v14

    move/from16 v15, v24

    move-object v14, v7

    move-object/from16 v7, p6

    if-nez v12, :cond_61

    .line 272
    invoke-static {v1, v4, v7}, Laavu;->o([BILaavt;)I

    move-result v11

    move/from16 p3, v11

    iget-wide v11, v7, Laavt;->b:J

    .line 273
    sget v23, Laawj;->l:I

    const/16 v22, 0x1

    ushr-long v23, v11, v22

    and-long v11, v11, v18

    neg-long v11, v11

    xor-long v23, v23, v11

    invoke-static/range {v23 .. v24}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 274
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto :goto_45

    :pswitch_1c
    move-object v1, v4

    move v4, v14

    move/from16 v15, v24

    move-object v14, v7

    move-object/from16 v7, p6

    if-nez v12, :cond_61

    .line 275
    invoke-static {v1, v4, v7}, Laavu;->l([BILaavt;)I

    move-result v11

    iget v12, v7, Laavt;->a:I

    .line 276
    sget v23, Laawj;->l:I

    ushr-int/lit8 v23, v12, 0x1

    const/16 v22, 0x1

    and-int/lit8 v12, v12, 0x1

    neg-int v12, v12

    xor-int v23, v23, v12

    invoke-static/range {v23 .. v23}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v12

    invoke-virtual {v8, v14, v5, v6, v12}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 277
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto :goto_47

    :pswitch_1d
    move-object v1, v4

    move v4, v14

    move/from16 v15, v24

    move-object v14, v7

    move-object/from16 v7, p6

    if-nez v12, :cond_61

    .line 278
    invoke-static {v1, v4, v7}, Laavu;->l([BILaavt;)I

    move-result v11

    iget v12, v7, Laavt;->a:I

    move/from16 p3, v11

    .line 279
    invoke-direct {v0, v9}, Laayl;->v(I)Laaxj;

    move-result-object v11

    if-eqz v11, :cond_60

    invoke-interface {v11, v12}, Laaxj;->a(I)Z

    move-result v11

    if-nez v11, :cond_60

    .line 280
    invoke-static {v14}, Laayl;->d(Ljava/lang/Object;)Laazj;

    move-result-object v2

    int-to-long v5, v12

    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v3

    invoke-virtual {v2, v10, v3}, Laazj;->e(ILjava/lang/Object;)V

    goto :goto_45

    .line 281
    :cond_60
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 282
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    :goto_45
    move/from16 v6, p3

    :goto_46
    move/from16 v24, v9

    goto :goto_48

    :pswitch_1e
    move-object v1, v4

    move v4, v14

    move/from16 v15, v24

    const/4 v11, 0x2

    move-object v14, v7

    move-object/from16 v7, p6

    if-ne v12, v11, :cond_61

    .line 283
    invoke-static {v1, v4, v7}, Laavu;->b([BILaavt;)I

    move-result v11

    iget-object v12, v7, Laavt;->c:Ljava/lang/Object;

    .line 284
    invoke-virtual {v8, v14, v5, v6, v12}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 285
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    :goto_47
    move/from16 v24, v9

    move v6, v11

    :goto_48
    move-object/from16 v30, v13

    move-object v9, v7

    move-object v7, v1

    goto/16 :goto_4f

    :cond_61
    move/from16 v24, v9

    move-object/from16 v30, v13

    move-object v9, v7

    move-object v7, v1

    goto/16 :goto_4e

    :pswitch_1f
    move-object v1, v4

    move v4, v14

    move/from16 v15, v24

    const/4 v11, 0x2

    move-object v14, v7

    move-object/from16 v7, p6

    if-ne v12, v11, :cond_62

    .line 286
    invoke-direct {v0, v14, v15, v9}, Laayl;->z(Ljava/lang/Object;II)Ljava/lang/Object;

    move-result-object v1

    .line 287
    invoke-direct {v0, v9}, Laayl;->w(I)Laayx;

    move-result-object v2

    move-object/from16 v3, p2

    move/from16 v5, p4

    move-object v6, v7

    .line 288
    invoke-static/range {v1 .. v6}, Laavu;->q(Ljava/lang/Object;Laayx;[BIILaavt;)I

    move-result v2

    move-object v7, v3

    .line 289
    invoke-direct {v0, v14, v15, v9, v1}, Laayl;->H(Ljava/lang/Object;IILjava/lang/Object;)V

    move v6, v2

    move/from16 v24, v9

    move-object/from16 v30, v13

    move-object/from16 v9, p6

    goto/16 :goto_4f

    :cond_62
    :goto_49
    move-object v7, v1

    move/from16 v24, v9

    move-object/from16 v30, v13

    :goto_4a
    move-object/from16 v9, p6

    goto/16 :goto_4e

    :pswitch_20
    move-object v15, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v15

    move-object/from16 v30, v13

    move/from16 v15, v24

    const/4 v13, 0x2

    move/from16 v24, v9

    move-object/from16 v9, p6

    if-ne v12, v13, :cond_66

    .line 290
    array-length v12, v7

    invoke-static {v7, v4, v12, v9}, Laavu;->e([BIILaavt;)I

    move-result v12

    iget v13, v9, Laavt;->a:I

    if-nez v13, :cond_63

    .line 291
    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    move v6, v12

    goto :goto_4b

    :cond_63
    and-int v11, v23, v26

    move/from16 p3, v11

    add-int v11, v12, v13

    if-eqz p3, :cond_64

    .line 292
    invoke-static {v7, v12, v11}, Lzwz;->p([BII)Z

    move-result v23

    if-nez v23, :cond_64

    new-instance v0, Laaya;

    .line 293
    invoke-direct {v0, v1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 294
    throw v0

    :cond_64
    new-instance v1, Ljava/lang/String;

    move/from16 p3, v11

    .line 295
    sget-object v11, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {v1, v7, v12, v13, v11}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 296
    invoke-virtual {v8, v14, v5, v6, v1}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    move/from16 v6, p3

    .line 297
    :goto_4b
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto/16 :goto_4f

    :pswitch_21
    move-object v15, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v15

    move-object/from16 v30, v13

    move/from16 v15, v24

    move/from16 v24, v9

    move-object/from16 v9, p6

    if-nez v12, :cond_66

    .line 298
    invoke-static {v7, v4, v9}, Laavu;->o([BILaavt;)I

    move-result v1

    iget-wide v11, v9, Laavt;->b:J

    cmp-long v11, v11, v20

    if-eqz v11, :cond_65

    const/4 v11, 0x1

    goto :goto_4c

    :cond_65
    const/4 v11, 0x0

    .line 299
    :goto_4c
    invoke-static {v11}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 300
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto/16 :goto_4d

    :pswitch_22
    move-object v1, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v1

    move-object/from16 v30, v13

    move/from16 v15, v24

    const/4 v1, 0x5

    move/from16 v24, v9

    move-object/from16 v9, p6

    if-ne v12, v1, :cond_66

    add-int/lit8 v1, v4, 0x4

    .line 301
    invoke-static {v7, v4}, Laavu;->c([BI)I

    move-result v11

    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 302
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto/16 :goto_4d

    :pswitch_23
    move-object v15, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v15

    move-object/from16 v30, v13

    move/from16 v15, v24

    const/4 v13, 0x1

    move/from16 v24, v9

    move-object/from16 v9, p6

    if-ne v12, v13, :cond_66

    add-int/lit8 v1, v4, 0x8

    .line 303
    invoke-static {v7, v4}, Laavu;->s([BI)J

    move-result-wide v11

    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 304
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto/16 :goto_4d

    :pswitch_24
    move-object v15, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v15

    move-object/from16 v30, v13

    move/from16 v15, v24

    move/from16 v24, v9

    move-object/from16 v9, p6

    if-nez v12, :cond_66

    .line 305
    invoke-static {v7, v4, v9}, Laavu;->l([BILaavt;)I

    move-result v1

    iget v11, v9, Laavt;->a:I

    .line 306
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 307
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto/16 :goto_4d

    :pswitch_25
    move-object v15, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v15

    move-object/from16 v30, v13

    move/from16 v15, v24

    move/from16 v24, v9

    move-object/from16 v9, p6

    if-nez v12, :cond_66

    .line 308
    invoke-static {v7, v4, v9}, Laavu;->o([BILaavt;)I

    move-result v1

    iget-wide v11, v9, Laavt;->b:J

    .line 309
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 310
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto :goto_4d

    :pswitch_26
    move-object v1, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v1

    move-object/from16 v30, v13

    move/from16 v15, v24

    const/4 v1, 0x5

    move/from16 v24, v9

    move-object/from16 v9, p6

    if-ne v12, v1, :cond_66

    add-int/lit8 v1, v4, 0x4

    .line 311
    invoke-static {v7, v4}, Laavu;->c([BI)I

    move-result v11

    invoke-static {v11}, Ljava/lang/Float;->intBitsToFloat(I)F

    move-result v11

    .line 312
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 313
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    goto :goto_4d

    :pswitch_27
    move-object v15, v7

    move-object v7, v4

    move v4, v14

    move-object v14, v15

    move-object/from16 v30, v13

    move/from16 v15, v24

    const/4 v13, 0x1

    move/from16 v24, v9

    move-object/from16 v9, p6

    if-ne v12, v13, :cond_66

    add-int/lit8 v1, v4, 0x8

    .line 314
    invoke-static {v7, v4}, Laavu;->a([BI)D

    move-result-wide v11

    invoke-static {v11, v12}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v11

    invoke-virtual {v8, v14, v5, v6, v11}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 315
    invoke-virtual {v8, v14, v2, v3, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    :goto_4d
    move v6, v1

    goto :goto_4f

    :cond_66
    :goto_4e
    move v6, v4

    :goto_4f
    if-eq v6, v4, :cond_67

    move/from16 v5, p4

    move v3, v6

    goto/16 :goto_56

    :cond_67
    move/from16 v11, p5

    move v3, v6

    :goto_50
    if-ne v10, v11, :cond_68

    if-eqz v11, :cond_68

    move/from16 v5, p4

    move v6, v10

    move/from16 v1, v27

    move/from16 v15, v28

    goto/16 :goto_59

    .line 316
    :cond_68
    iget-boolean v1, v0, Laayl;->h:Z

    if-eqz v1, :cond_6e

    iget-object v1, v9, Laavt;->d:Laawt;

    sget-object v2, Laawt;->a:Laawt;

    if-eq v1, v2, :cond_6e

    iget-object v2, v0, Laayl;->g:Laayi;

    .line 317
    sget v4, Laavu;->a:I

    .line 318
    invoke-virtual {v1, v2, v15}, Laawt;->b(Laayi;I)Laegx;

    move-result-object v1

    if-nez v1, :cond_69

    .line 319
    invoke-static {v14}, Laayl;->d(Ljava/lang/Object;)Laazj;

    move-result-object v5

    move/from16 v4, p4

    move-object v2, v7

    move-object v6, v9

    move v1, v10

    .line 320
    invoke-static/range {v1 .. v6}, Laavu;->k(I[BIILaazj;Laavt;)I

    move-result v3

    move/from16 v5, p4

    goto/16 :goto_57

    :cond_69
    move-object v2, v7

    move-object v6, v9

    .line 321
    move-object v4, v14

    check-cast v4, Laaxc;

    .line 322
    invoke-virtual {v4}, Laaxc;->c()Laawv;

    .line 323
    iget-object v4, v4, Laaxc;->w:Laawv;

    invoke-virtual {v1}, Laegx;->a()Laazq;

    move-result-object v5

    .line 324
    sget-object v7, Laazq;->n:Laazq;

    if-eq v5, v7, :cond_6d

    .line 325
    invoke-virtual {v1}, Laegx;->a()Laazq;

    move-result-object v5

    .line 326
    invoke-virtual {v5}, Laazq;->ordinal()I

    move-result v5

    packed-switch v5, :pswitch_data_3

    goto/16 :goto_54

    .line 327
    :pswitch_28
    invoke-static {v2, v3, v6}, Laavu;->o([BILaavt;)I

    move-result v3

    iget-wide v12, v6, Laavt;->b:J

    .line 328
    sget v5, Laawj;->l:I

    const/16 v22, 0x1

    ushr-long v20, v12, v22

    and-long v12, v12, v18

    neg-long v12, v12

    xor-long v20, v20, v12

    invoke-static/range {v20 .. v21}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v16

    goto/16 :goto_54

    :pswitch_29
    const/16 v22, 0x1

    .line 329
    invoke-static {v2, v3, v6}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v5, v6, Laavt;->a:I

    .line 330
    sget v7, Laawj;->l:I

    ushr-int/lit8 v7, v5, 0x1

    and-int/lit8 v5, v5, 0x1

    neg-int v5, v5

    xor-int/2addr v7, v5

    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v16

    goto/16 :goto_54

    .line 331
    :pswitch_2a
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "Shouldn\'t reach here."

    .line 332
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 333
    :pswitch_2b
    invoke-static {v2, v3, v6}, Laavu;->b([BILaavt;)I

    move-result v3

    iget-object v5, v6, Laavt;->c:Ljava/lang/Object;

    goto/16 :goto_55

    .line 334
    :pswitch_2c
    iget-object v5, v1, Laegx;->c:Ljava/lang/Object;

    .line 335
    sget-object v7, Laayq;->a:Laayq;

    .line 336
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v5

    .line 337
    invoke-virtual {v7, v5}, Laayq;->b(Ljava/lang/Class;)Laayx;

    move-result-object v5

    iget-object v1, v1, Laegx;->a:Ljava/lang/Object;

    check-cast v1, Laaxd;

    .line 338
    invoke-virtual {v4, v1}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    move-result-object v7

    if-nez v7, :cond_6a

    .line 339
    invoke-interface {v5}, Laayx;->e()Ljava/lang/Object;

    move-result-object v7

    .line 340
    invoke-virtual {v4, v1, v7}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    :cond_6a
    move v4, v3

    move-object v1, v7

    move-object v3, v2

    move-object v2, v5

    move/from16 v5, p4

    .line 341
    invoke-static/range {v1 .. v6}, Laavu;->q(Ljava/lang/Object;Laayx;[BIILaavt;)I

    move-result v1

    goto :goto_51

    :pswitch_2d
    shl-int/lit8 v13, v15, 0x3

    or-int/lit8 v6, v13, 0x4

    iget-object v2, v1, Laegx;->c:Ljava/lang/Object;

    .line 342
    sget-object v5, Laayq;->a:Laayq;

    .line 343
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    .line 344
    invoke-virtual {v5, v2}, Laayq;->b(Ljava/lang/Class;)Laayx;

    move-result-object v2

    iget-object v1, v1, Laegx;->a:Ljava/lang/Object;

    check-cast v1, Laaxd;

    .line 345
    invoke-virtual {v4, v1}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    move-result-object v5

    if-nez v5, :cond_6b

    .line 346
    invoke-interface {v2}, Laayx;->e()Ljava/lang/Object;

    move-result-object v5

    .line 347
    invoke-virtual {v4, v1, v5}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    :cond_6b
    move-object/from16 v7, p6

    move v4, v3

    move-object v1, v5

    move-object/from16 v3, p2

    move/from16 v5, p4

    .line 348
    invoke-static/range {v1 .. v7}, Laavu;->p(Ljava/lang/Object;Laayx;[BIIILaavt;)I

    move-result v1

    :goto_51
    move/from16 v5, p4

    move v3, v1

    goto/16 :goto_56

    .line 349
    :pswitch_2e
    invoke-static {v2, v3, v6}, Laavu;->i([BILaavt;)I

    move-result v3

    iget-object v5, v6, Laavt;->c:Ljava/lang/Object;

    goto :goto_55

    :pswitch_2f
    const/16 v22, 0x1

    .line 350
    invoke-static {v2, v3, v6}, Laavu;->o([BILaavt;)I

    move-result v3

    iget-wide v12, v6, Laavt;->b:J

    cmp-long v5, v12, v20

    if-eqz v5, :cond_6c

    move/from16 v5, v22

    goto :goto_52

    :cond_6c
    const/4 v5, 0x0

    .line 351
    :goto_52
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v16

    goto :goto_54

    :pswitch_30
    add-int/lit8 v5, v3, 0x4

    .line 352
    invoke-static {v2, v3}, Laavu;->c([BI)I

    move-result v3

    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v16

    goto :goto_53

    :pswitch_31
    add-int/lit8 v5, v3, 0x8

    .line 353
    invoke-static {v2, v3}, Laavu;->s([BI)J

    move-result-wide v12

    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v16

    goto :goto_53

    .line 354
    :pswitch_32
    invoke-static {v2, v3, v6}, Laavu;->l([BILaavt;)I

    move-result v3

    iget v5, v6, Laavt;->a:I

    .line 355
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v16

    goto :goto_54

    .line 356
    :pswitch_33
    invoke-static {v2, v3, v6}, Laavu;->o([BILaavt;)I

    move-result v3

    iget-wide v12, v6, Laavt;->b:J

    .line 357
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v16

    goto :goto_54

    :pswitch_34
    add-int/lit8 v5, v3, 0x4

    .line 358
    invoke-static {v2, v3}, Laavu;->c([BI)I

    move-result v3

    invoke-static {v3}, Ljava/lang/Float;->intBitsToFloat(I)F

    move-result v3

    .line 359
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v16

    goto :goto_53

    :pswitch_35
    add-int/lit8 v5, v3, 0x8

    .line 360
    invoke-static {v2, v3}, Laavu;->a([BI)D

    move-result-wide v12

    invoke-static {v12, v13}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v16

    :goto_53
    move v3, v5

    :goto_54
    move-object/from16 v5, v16

    .line 361
    :goto_55
    iget-object v1, v1, Laegx;->a:Ljava/lang/Object;

    check-cast v1, Laaxd;

    .line 362
    invoke-virtual {v4, v1, v5}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    move/from16 v5, p4

    :goto_56
    move v1, v10

    goto :goto_57

    .line 363
    :cond_6d
    invoke-static {v2, v3, v6}, Laavu;->l([BILaavt;)I

    .line 364
    throw v16

    :cond_6e
    move-object v2, v7

    move-object v6, v9

    .line 365
    invoke-static {v14}, Laayl;->d(Ljava/lang/Object;)Laazj;

    move-result-object v5

    move/from16 v4, p4

    move v1, v10

    .line 366
    invoke-static/range {v1 .. v6}, Laavu;->k(I[BIILaazj;Laavt;)I

    move-result v3

    move v5, v4

    :goto_57
    move/from16 v9, v24

    :goto_58
    move-object/from16 v7, p2

    move-object/from16 v10, p6

    move v6, v1

    move-object v1, v8

    move-object v2, v14

    move v4, v15

    move/from16 v14, v27

    move/from16 v15, v28

    move v8, v5

    move v5, v9

    goto/16 :goto_0

    :cond_6f
    move v5, v8

    move-object/from16 v30, v11

    move/from16 v27, v14

    move/from16 v11, p5

    move-object v8, v1

    move-object v14, v2

    move/from16 v1, v27

    :goto_59
    const v2, 0xfffff

    if-eq v1, v2, :cond_70

    int-to-long v1, v1

    .line 367
    invoke-virtual {v8, v14, v1, v2, v15}, Lsun/misc/Unsafe;->putInt(Ljava/lang/Object;JI)V

    :cond_70
    iget v1, v0, Laayl;->k:I

    move-object/from16 v2, v16

    :goto_5a
    iget v4, v0, Laayl;->l:I

    if-ge v1, v4, :cond_71

    iget-object v4, v0, Laayl;->j:[I

    .line 368
    aget v4, v4, v1

    .line 369
    invoke-direct {v0, v14, v4, v2, v14}, Laayl;->Q(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laazj;

    add-int/lit8 v1, v1, 0x1

    goto :goto_5a

    :cond_71
    if-eqz v2, :cond_72

    .line 370
    invoke-static {v14, v2}, Laazi;->i(Ljava/lang/Object;Ljava/lang/Object;)V

    :cond_72
    if-nez v11, :cond_73

    if-eq v3, v5, :cond_74

    new-instance v0, Laaya;

    move-object/from16 v13, v30

    .line 371
    invoke-direct {v0, v13}, Laaya;-><init>(Ljava/lang/String;)V

    .line 372
    throw v0

    :cond_73
    move-object/from16 v13, v30

    if-gt v3, v5, :cond_75

    if-ne v6, v11, :cond_75

    :cond_74
    return v3

    :cond_75
    new-instance v0, Laaya;

    .line 373
    invoke-direct {v0, v13}, Laaya;-><init>(Ljava/lang/String;)V

    .line 374
    throw v0

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_9
        :pswitch_2
        :pswitch_7
        :pswitch_8
        :pswitch_1
        :pswitch_0
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x12
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_16
        :pswitch_f
        :pswitch_14
        :pswitch_15
        :pswitch_e
        :pswitch_d
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_16
        :pswitch_f
        :pswitch_14
        :pswitch_15
        :pswitch_e
        :pswitch_d
    .end packed-switch

    :pswitch_data_2
    .packed-switch 0x33
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_24
        :pswitch_1d
        :pswitch_22
        :pswitch_23
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
    .end packed-switch

    :pswitch_data_3
    .packed-switch 0x0
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_32
        :pswitch_2a
        :pswitch_30
        :pswitch_31
        :pswitch_29
        :pswitch_28
    .end packed-switch
.end method

.method public final e()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Laayl;->g:Laayi;

    .line 2
    .line 3
    check-cast p0, Laaxe;

    .line 4
    .line 5
    invoke-virtual {p0}, Laaxe;->t()Laaxe;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final g(Ljava/lang/Object;)V
    .locals 7

    .line 1
    invoke-static {p1}, Laayl;->L(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    instance-of v0, p1, Laaxe;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    move-object v0, p1

    .line 13
    check-cast v0, Laaxe;

    .line 14
    .line 15
    const v2, 0x7fffffff

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v2}, Laaxe;->M(I)V

    .line 19
    .line 20
    .line 21
    iput v1, v0, Laaxe;->cQ:I

    .line 22
    .line 23
    invoke-virtual {v0}, Laaxe;->K()V

    .line 24
    .line 25
    .line 26
    :cond_0
    iget-object v0, p0, Laayl;->c:[I

    .line 27
    .line 28
    :goto_0
    array-length v2, v0

    .line 29
    if-ge v1, v2, :cond_4

    .line 30
    .line 31
    invoke-direct {p0, v1}, Laayl;->s(I)I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    invoke-static {v2}, Laayl;->t(I)J

    .line 36
    .line 37
    .line 38
    move-result-wide v3

    .line 39
    ushr-int/lit8 v2, v2, 0x14

    .line 40
    .line 41
    and-int/lit16 v2, v2, 0xff

    .line 42
    .line 43
    const/16 v5, 0x9

    .line 44
    .line 45
    if-eq v2, v5, :cond_2

    .line 46
    .line 47
    const/16 v5, 0x3c

    .line 48
    .line 49
    if-eq v2, v5, :cond_1

    .line 50
    .line 51
    const/16 v5, 0x44

    .line 52
    .line 53
    if-eq v2, v5, :cond_1

    .line 54
    .line 55
    packed-switch v2, :pswitch_data_0

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :pswitch_0
    sget-object v2, Laayl;->b:Lsun/misc/Unsafe;

    .line 60
    .line 61
    invoke-virtual {v2, p1, v3, v4}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    if-eqz v5, :cond_3

    .line 66
    .line 67
    move-object v6, v5

    .line 68
    check-cast v6, Laayf;

    .line 69
    .line 70
    invoke-virtual {v6}, Laayf;->c()V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v2, p1, v3, v4, v5}, Lsun/misc/Unsafe;->putObject(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :pswitch_1
    sget-object v2, Laazn;->a:Laazm;

    .line 78
    .line 79
    invoke-virtual {v2, p1, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    check-cast v2, Laaxu;

    .line 84
    .line 85
    invoke-interface {v2}, Laaxu;->b()V

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_1
    invoke-direct {p0, v1}, Laayl;->n(I)I

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    invoke-direct {p0, p1, v2, v1}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    if-eqz v2, :cond_3

    .line 98
    .line 99
    invoke-direct {p0, v1}, Laayl;->w(I)Laayx;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    sget-object v5, Laayl;->b:Lsun/misc/Unsafe;

    .line 104
    .line 105
    invoke-virtual {v5, p1, v3, v4}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    invoke-interface {v2, v3}, Laayx;->g(Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_2
    :pswitch_2
    invoke-direct {p0, p1, v1}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    if-eqz v2, :cond_3

    .line 118
    .line 119
    invoke-direct {p0, v1}, Laayl;->w(I)Laayx;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    sget-object v5, Laayl;->b:Lsun/misc/Unsafe;

    .line 124
    .line 125
    invoke-virtual {v5, p1, v3, v4}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    invoke-interface {v2, v3}, Laayx;->g(Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    :cond_3
    :goto_1
    add-int/lit8 v1, v1, 0x3

    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_4
    invoke-static {p1}, Laazi;->h(Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    iget-boolean p0, p0, Laayl;->h:Z

    .line 139
    .line 140
    if-eqz p0, :cond_5

    .line 141
    .line 142
    invoke-static {p1}, Laatr;->d(Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    :cond_5
    return-void

    .line 146
    nop

    .line 147
    :pswitch_data_0
    .packed-switch 0x11
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final h(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 10

    .line 1
    invoke-static {p1}, Laayl;->A(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    :goto_0
    iget-object v1, p0, Laayl;->c:[I

    .line 9
    .line 10
    array-length v1, v1

    .line 11
    if-ge v0, v1, :cond_5

    .line 12
    .line 13
    invoke-direct {p0, v0}, Laayl;->s(I)I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const v2, 0xfffff

    .line 18
    .line 19
    .line 20
    and-int/2addr v2, v1

    .line 21
    invoke-direct {p0, v0}, Laayl;->n(I)I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    ushr-int/lit8 v1, v1, 0x14

    .line 26
    .line 27
    int-to-long v6, v2

    .line 28
    and-int/lit16 v1, v1, 0xff

    .line 29
    .line 30
    move-object v5, p1

    .line 31
    packed-switch v1, :pswitch_data_0

    .line 32
    .line 33
    .line 34
    goto/16 :goto_1

    .line 35
    .line 36
    :pswitch_0
    invoke-direct {p0, p1, p2, v0}, Laayl;->C(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    goto/16 :goto_1

    .line 40
    .line 41
    :pswitch_1
    invoke-direct {p0, p2, v3, v0}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-eqz v1, :cond_3

    .line 46
    .line 47
    sget-object v1, Laazn;->a:Laazm;

    .line 48
    .line 49
    invoke-virtual {v1, p2, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    invoke-virtual {v1, p1, v6, v7, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    invoke-direct {p0, p1, v3, v0}, Laayl;->F(Ljava/lang/Object;II)V

    .line 57
    .line 58
    .line 59
    goto/16 :goto_1

    .line 60
    .line 61
    :pswitch_2
    invoke-direct {p0, p1, p2, v0}, Laayl;->C(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    goto/16 :goto_1

    .line 65
    .line 66
    :pswitch_3
    invoke-direct {p0, p2, v3, v0}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    if-eqz v1, :cond_3

    .line 71
    .line 72
    sget-object v1, Laazn;->a:Laazm;

    .line 73
    .line 74
    invoke-virtual {v1, p2, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    invoke-virtual {v1, p1, v6, v7, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    invoke-direct {p0, p1, v3, v0}, Laayl;->F(Ljava/lang/Object;II)V

    .line 82
    .line 83
    .line 84
    goto :goto_1

    .line 85
    :pswitch_4
    sget-object v1, Laayy;->a:Laazi;

    .line 86
    .line 87
    sget-object v1, Laazn;->a:Laazm;

    .line 88
    .line 89
    invoke-virtual {v1, p1, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    invoke-virtual {v1, p2, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    invoke-static {v2, v3}, Lzws;->g(Ljava/lang/Object;Ljava/lang/Object;)Laayf;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    invoke-virtual {v1, p1, v6, v7, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    goto :goto_1

    .line 105
    :pswitch_5
    sget-object v1, Laazn;->a:Laazm;

    .line 106
    .line 107
    invoke-virtual {v1, p1, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    check-cast v2, Laaxu;

    .line 112
    .line 113
    invoke-virtual {v1, p2, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    check-cast v3, Laaxu;

    .line 118
    .line 119
    invoke-interface {v2}, Laaxu;->size()I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    invoke-interface {v3}, Laaxu;->size()I

    .line 124
    .line 125
    .line 126
    move-result v5

    .line 127
    if-lez v4, :cond_1

    .line 128
    .line 129
    if-lez v5, :cond_1

    .line 130
    .line 131
    invoke-interface {v2}, Laaxu;->c()Z

    .line 132
    .line 133
    .line 134
    move-result v8

    .line 135
    if-nez v8, :cond_0

    .line 136
    .line 137
    add-int/2addr v5, v4

    .line 138
    invoke-interface {v2, v5}, Laaxu;->e(I)Laaxu;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    :cond_0
    invoke-interface {v2, v3}, Laaxu;->addAll(Ljava/util/Collection;)Z

    .line 143
    .line 144
    .line 145
    :cond_1
    if-lez v4, :cond_2

    .line 146
    .line 147
    move-object v3, v2

    .line 148
    :cond_2
    invoke-virtual {v1, p1, v6, v7, v3}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    goto :goto_1

    .line 152
    :pswitch_6
    invoke-direct {p0, p1, p2, v0}, Laayl;->B(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 153
    .line 154
    .line 155
    goto :goto_1

    .line 156
    :pswitch_7
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    if-eqz v1, :cond_3

    .line 161
    .line 162
    sget-object v4, Laazn;->a:Laazm;

    .line 163
    .line 164
    invoke-virtual {v4, p2, v6, v7}, Laazm;->h(Ljava/lang/Object;J)J

    .line 165
    .line 166
    .line 167
    move-result-wide v8

    .line 168
    move-object v5, p1

    .line 169
    invoke-virtual/range {v4 .. v9}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 170
    .line 171
    .line 172
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 173
    .line 174
    .line 175
    goto/16 :goto_2

    .line 176
    .line 177
    :cond_3
    :goto_1
    move-object v5, p1

    .line 178
    goto/16 :goto_2

    .line 179
    .line 180
    :pswitch_8
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 181
    .line 182
    .line 183
    move-result p1

    .line 184
    if-eqz p1, :cond_4

    .line 185
    .line 186
    sget-object p1, Laazn;->a:Laazm;

    .line 187
    .line 188
    invoke-virtual {p1, p2, v6, v7}, Laazm;->g(Ljava/lang/Object;J)I

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 193
    .line 194
    .line 195
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 196
    .line 197
    .line 198
    goto/16 :goto_2

    .line 199
    .line 200
    :pswitch_9
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 201
    .line 202
    .line 203
    move-result p1

    .line 204
    if-eqz p1, :cond_4

    .line 205
    .line 206
    sget-object v4, Laazn;->a:Laazm;

    .line 207
    .line 208
    invoke-virtual {v4, p2, v6, v7}, Laazm;->h(Ljava/lang/Object;J)J

    .line 209
    .line 210
    .line 211
    move-result-wide v8

    .line 212
    invoke-virtual/range {v4 .. v9}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 213
    .line 214
    .line 215
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 216
    .line 217
    .line 218
    goto/16 :goto_2

    .line 219
    .line 220
    :pswitch_a
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 221
    .line 222
    .line 223
    move-result p1

    .line 224
    if-eqz p1, :cond_4

    .line 225
    .line 226
    sget-object p1, Laazn;->a:Laazm;

    .line 227
    .line 228
    invoke-virtual {p1, p2, v6, v7}, Laazm;->g(Ljava/lang/Object;J)I

    .line 229
    .line 230
    .line 231
    move-result v1

    .line 232
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 233
    .line 234
    .line 235
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 236
    .line 237
    .line 238
    goto/16 :goto_2

    .line 239
    .line 240
    :pswitch_b
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 241
    .line 242
    .line 243
    move-result p1

    .line 244
    if-eqz p1, :cond_4

    .line 245
    .line 246
    sget-object p1, Laazn;->a:Laazm;

    .line 247
    .line 248
    invoke-virtual {p1, p2, v6, v7}, Laazm;->g(Ljava/lang/Object;J)I

    .line 249
    .line 250
    .line 251
    move-result v1

    .line 252
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 253
    .line 254
    .line 255
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 256
    .line 257
    .line 258
    goto/16 :goto_2

    .line 259
    .line 260
    :pswitch_c
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 261
    .line 262
    .line 263
    move-result p1

    .line 264
    if-eqz p1, :cond_4

    .line 265
    .line 266
    sget-object p1, Laazn;->a:Laazm;

    .line 267
    .line 268
    invoke-virtual {p1, p2, v6, v7}, Laazm;->g(Ljava/lang/Object;J)I

    .line 269
    .line 270
    .line 271
    move-result v1

    .line 272
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 273
    .line 274
    .line 275
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 276
    .line 277
    .line 278
    goto/16 :goto_2

    .line 279
    .line 280
    :pswitch_d
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 281
    .line 282
    .line 283
    move-result p1

    .line 284
    if-eqz p1, :cond_4

    .line 285
    .line 286
    sget-object p1, Laazn;->a:Laazm;

    .line 287
    .line 288
    invoke-virtual {p1, p2, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v1

    .line 292
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 293
    .line 294
    .line 295
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 296
    .line 297
    .line 298
    goto/16 :goto_2

    .line 299
    .line 300
    :pswitch_e
    invoke-direct {p0, v5, p2, v0}, Laayl;->B(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 301
    .line 302
    .line 303
    goto/16 :goto_2

    .line 304
    .line 305
    :pswitch_f
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 306
    .line 307
    .line 308
    move-result p1

    .line 309
    if-eqz p1, :cond_4

    .line 310
    .line 311
    sget-object p1, Laazn;->a:Laazm;

    .line 312
    .line 313
    invoke-virtual {p1, p2, v6, v7}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 318
    .line 319
    .line 320
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 321
    .line 322
    .line 323
    goto/16 :goto_2

    .line 324
    .line 325
    :pswitch_10
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 326
    .line 327
    .line 328
    move-result p1

    .line 329
    if-eqz p1, :cond_4

    .line 330
    .line 331
    sget-object p1, Laazn;->a:Laazm;

    .line 332
    .line 333
    invoke-virtual {p1, p2, v6, v7}, Laazm;->f(Ljava/lang/Object;J)Z

    .line 334
    .line 335
    .line 336
    move-result v1

    .line 337
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->c(Ljava/lang/Object;JZ)V

    .line 338
    .line 339
    .line 340
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 341
    .line 342
    .line 343
    goto/16 :goto_2

    .line 344
    .line 345
    :pswitch_11
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 346
    .line 347
    .line 348
    move-result p1

    .line 349
    if-eqz p1, :cond_4

    .line 350
    .line 351
    sget-object p1, Laazn;->a:Laazm;

    .line 352
    .line 353
    invoke-virtual {p1, p2, v6, v7}, Laazm;->g(Ljava/lang/Object;J)I

    .line 354
    .line 355
    .line 356
    move-result v1

    .line 357
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 358
    .line 359
    .line 360
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 361
    .line 362
    .line 363
    goto/16 :goto_2

    .line 364
    .line 365
    :pswitch_12
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 366
    .line 367
    .line 368
    move-result p1

    .line 369
    if-eqz p1, :cond_4

    .line 370
    .line 371
    sget-object v4, Laazn;->a:Laazm;

    .line 372
    .line 373
    invoke-virtual {v4, p2, v6, v7}, Laazm;->h(Ljava/lang/Object;J)J

    .line 374
    .line 375
    .line 376
    move-result-wide v8

    .line 377
    invoke-virtual/range {v4 .. v9}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 378
    .line 379
    .line 380
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 381
    .line 382
    .line 383
    goto :goto_2

    .line 384
    :pswitch_13
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 385
    .line 386
    .line 387
    move-result p1

    .line 388
    if-eqz p1, :cond_4

    .line 389
    .line 390
    sget-object p1, Laazn;->a:Laazm;

    .line 391
    .line 392
    invoke-virtual {p1, p2, v6, v7}, Laazm;->g(Ljava/lang/Object;J)I

    .line 393
    .line 394
    .line 395
    move-result v1

    .line 396
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 397
    .line 398
    .line 399
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 400
    .line 401
    .line 402
    goto :goto_2

    .line 403
    :pswitch_14
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 404
    .line 405
    .line 406
    move-result p1

    .line 407
    if-eqz p1, :cond_4

    .line 408
    .line 409
    sget-object v4, Laazn;->a:Laazm;

    .line 410
    .line 411
    invoke-virtual {v4, p2, v6, v7}, Laazm;->h(Ljava/lang/Object;J)J

    .line 412
    .line 413
    .line 414
    move-result-wide v8

    .line 415
    invoke-virtual/range {v4 .. v9}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 416
    .line 417
    .line 418
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 419
    .line 420
    .line 421
    goto :goto_2

    .line 422
    :pswitch_15
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 423
    .line 424
    .line 425
    move-result p1

    .line 426
    if-eqz p1, :cond_4

    .line 427
    .line 428
    sget-object v4, Laazn;->a:Laazm;

    .line 429
    .line 430
    invoke-virtual {v4, p2, v6, v7}, Laazm;->h(Ljava/lang/Object;J)J

    .line 431
    .line 432
    .line 433
    move-result-wide v8

    .line 434
    invoke-virtual/range {v4 .. v9}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 435
    .line 436
    .line 437
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 438
    .line 439
    .line 440
    goto :goto_2

    .line 441
    :pswitch_16
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 442
    .line 443
    .line 444
    move-result p1

    .line 445
    if-eqz p1, :cond_4

    .line 446
    .line 447
    sget-object p1, Laazn;->a:Laazm;

    .line 448
    .line 449
    invoke-virtual {p1, p2, v6, v7}, Laazm;->b(Ljava/lang/Object;J)F

    .line 450
    .line 451
    .line 452
    move-result v1

    .line 453
    invoke-virtual {p1, v5, v6, v7, v1}, Laazm;->e(Ljava/lang/Object;JF)V

    .line 454
    .line 455
    .line 456
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 457
    .line 458
    .line 459
    goto :goto_2

    .line 460
    :pswitch_17
    invoke-direct {p0, p2, v0}, Laayl;->J(Ljava/lang/Object;I)Z

    .line 461
    .line 462
    .line 463
    move-result p1

    .line 464
    if-eqz p1, :cond_4

    .line 465
    .line 466
    sget-object v4, Laazn;->a:Laazm;

    .line 467
    .line 468
    invoke-virtual {v4, p2, v6, v7}, Laazm;->a(Ljava/lang/Object;J)D

    .line 469
    .line 470
    .line 471
    move-result-wide v8

    .line 472
    invoke-virtual/range {v4 .. v9}, Laazm;->d(Ljava/lang/Object;JD)V

    .line 473
    .line 474
    .line 475
    invoke-direct {p0, v5, v0}, Laayl;->E(Ljava/lang/Object;I)V

    .line 476
    .line 477
    .line 478
    :cond_4
    :goto_2
    add-int/lit8 v0, v0, 0x3

    .line 479
    .line 480
    move-object p1, v5

    .line 481
    goto/16 :goto_0

    .line 482
    .line 483
    :cond_5
    move-object v5, p1

    .line 484
    sget-object p1, Laayy;->a:Laazi;

    .line 485
    .line 486
    move-object p1, v5

    .line 487
    check-cast p1, Laaxe;

    .line 488
    .line 489
    iget-object v0, p1, Laaxe;->cR:Laazj;

    .line 490
    .line 491
    move-object v1, p2

    .line 492
    check-cast v1, Laaxe;

    .line 493
    .line 494
    iget-object v1, v1, Laaxe;->cR:Laazj;

    .line 495
    .line 496
    invoke-static {v0, v1}, Laazi;->e(Laazj;Laazj;)Laazj;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    iput-object v0, p1, Laaxe;->cR:Laazj;

    .line 501
    .line 502
    iget-boolean p0, p0, Laayl;->h:Z

    .line 503
    .line 504
    if-eqz p0, :cond_6

    .line 505
    .line 506
    invoke-static {v5, p2}, Laayy;->k(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 507
    .line 508
    .line 509
    :cond_6
    return-void

    .line 510
    nop

    .line 511
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final i(Ljava/lang/Object;Laawk;Laawt;)V
    .locals 19

    move-object/from16 v1, p0

    move-object/from16 v3, p1

    move-object/from16 v8, p2

    move-object/from16 v9, p3

    .line 1
    invoke-virtual {v9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    invoke-static {v3}, Laayl;->A(Ljava/lang/Object;)V

    const/4 v10, 0x0

    move-object v6, v10

    move-object v11, v6

    .line 3
    :goto_0
    :try_start_0
    invoke-virtual {v8}, Laawk;->c()I

    move-result v0

    .line 4
    invoke-direct {v1, v0}, Laayl;->p(I)I

    move-result v12
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    iget-object v7, v1, Laayl;->m:Laazi;

    const/4 v2, 0x3

    const v4, 0x7fffffff

    const/4 v13, 0x0

    if-gez v12, :cond_c

    if-ne v0, v4, :cond_0

    iget v0, v1, Laayl;->k:I

    :goto_1
    iget v2, v1, Laayl;->l:I

    if-ge v0, v2, :cond_24

    iget-object v2, v1, Laayl;->j:[I

    .line 5
    aget v2, v2, v0

    .line 6
    invoke-direct {v1, v3, v2, v6, v3}, Laayl;->Q(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    add-int/lit8 v0, v0, 0x1

    goto :goto_1

    .line 7
    :cond_0
    :try_start_1
    iget-boolean v4, v1, Laayl;->h:Z

    if-nez v4, :cond_1

    move-object v0, v10

    goto :goto_2

    .line 8
    :cond_1
    iget-object v4, v1, Laayl;->g:Laayi;

    .line 9
    invoke-virtual {v9, v4, v0}, Laawt;->b(Laayi;I)Laegx;

    move-result-object v0

    :goto_2
    if-eqz v0, :cond_a

    if-nez v11, :cond_2

    .line 10
    invoke-static {v3}, Laatr;->b(Ljava/lang/Object;)Laawv;

    move-result-object v11

    :cond_2
    iget-object v4, v0, Laegx;->a:Ljava/lang/Object;

    invoke-virtual {v0}, Laegx;->a()Laazq;

    move-result-object v5

    .line 11
    sget-object v7, Laazq;->n:Laazq;

    if-eq v5, v7, :cond_9

    .line 12
    invoke-virtual {v0}, Laegx;->a()Laazq;

    move-result-object v5

    .line 13
    invoke-virtual {v5}, Laazq;->ordinal()I

    move-result v5

    packed-switch v5, :pswitch_data_0

    move-object v2, v10

    goto/16 :goto_3

    .line 14
    :pswitch_0
    invoke-virtual {v8}, Laawk;->m()J

    move-result-wide v12

    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    goto/16 :goto_3

    .line 15
    :pswitch_1
    invoke-virtual {v8}, Laawk;->h()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    goto/16 :goto_3

    .line 16
    :pswitch_2
    invoke-virtual {v8}, Laawk;->l()J

    move-result-wide v12

    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    goto/16 :goto_3

    .line 17
    :pswitch_3
    invoke-virtual {v8}, Laawk;->g()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    goto/16 :goto_3

    .line 18
    :pswitch_4
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v2, "Shouldn\'t reach here."

    .line 19
    invoke-direct {v0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 20
    :pswitch_5
    invoke-virtual {v8}, Laawk;->i()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    goto/16 :goto_3

    .line 21
    :pswitch_6
    invoke-virtual {v8}, Laawk;->o()Laawg;

    move-result-object v2

    goto/16 :goto_3

    .line 22
    :pswitch_7
    move-object v2, v4

    check-cast v2, Laaxd;

    .line 23
    invoke-virtual {v11, v2}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    move-result-object v2

    instance-of v5, v2, Laaxe;

    if-eqz v5, :cond_4

    .line 24
    sget-object v0, Laayq;->a:Laayq;

    move-object v5, v2

    check-cast v5, Laaxe;

    invoke-virtual {v0, v5}, Laayq;->a(Laaxe;)Laayx;

    move-result-object v0

    .line 25
    invoke-virtual {v5}, Laaxe;->R()Z

    move-result v5

    if-nez v5, :cond_3

    .line 26
    invoke-interface {v0}, Laayx;->e()Ljava/lang/Object;

    move-result-object v5

    .line 27
    invoke-interface {v0, v5, v2}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    check-cast v4, Laaxd;

    .line 28
    invoke-virtual {v11, v4, v5}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    move-object v2, v5

    .line 29
    :cond_3
    invoke-virtual {v8, v2, v0, v9}, Laawk;->w(Ljava/lang/Object;Laayx;Laawt;)V

    goto/16 :goto_5

    :cond_4
    iget-object v2, v0, Laegx;->c:Ljava/lang/Object;

    .line 30
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    .line 31
    invoke-virtual {v8, v2, v9}, Laawk;->s(Ljava/lang/Class;Laawt;)Ljava/lang/Object;

    move-result-object v2

    goto/16 :goto_3

    .line 32
    :pswitch_8
    move-object v5, v4

    check-cast v5, Laaxd;

    .line 33
    invoke-virtual {v11, v5}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    move-result-object v5

    instance-of v7, v5, Laaxe;

    if-eqz v7, :cond_6

    .line 34
    sget-object v0, Laayq;->a:Laayq;

    move-object v2, v5

    check-cast v2, Laaxe;

    invoke-virtual {v0, v2}, Laayq;->a(Laaxe;)Laayx;

    move-result-object v0

    .line 35
    invoke-virtual {v2}, Laaxe;->R()Z

    move-result v2

    if-nez v2, :cond_5

    .line 36
    invoke-interface {v0}, Laayx;->e()Ljava/lang/Object;

    move-result-object v2

    .line 37
    invoke-interface {v0, v2, v5}, Laayx;->h(Ljava/lang/Object;Ljava/lang/Object;)V

    check-cast v4, Laaxd;

    .line 38
    invoke-virtual {v11, v4, v2}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    move-object v5, v2

    .line 39
    :cond_5
    invoke-virtual {v8, v5, v0, v9}, Laawk;->v(Ljava/lang/Object;Laayx;Laawt;)V

    goto/16 :goto_5

    :cond_6
    iget-object v5, v0, Laegx;->c:Ljava/lang/Object;

    .line 40
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v5

    .line 41
    invoke-virtual {v8, v2}, Laawk;->M(I)V

    .line 42
    sget-object v2, Laayq;->a:Laayq;

    invoke-virtual {v2, v5}, Laayq;->b(Ljava/lang/Class;)Laayx;

    move-result-object v2

    .line 43
    invoke-virtual {v8, v2, v9}, Laawk;->q(Laayx;Laawt;)Ljava/lang/Object;

    move-result-object v2

    goto :goto_3

    .line 44
    :pswitch_9
    invoke-virtual {v8}, Laawk;->t()Ljava/lang/String;

    move-result-object v2

    goto :goto_3

    .line 45
    :pswitch_a
    invoke-virtual {v8}, Laawk;->N()Z

    move-result v2

    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    goto :goto_3

    .line 46
    :pswitch_b
    invoke-virtual {v8}, Laawk;->e()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    goto :goto_3

    .line 47
    :pswitch_c
    invoke-virtual {v8}, Laawk;->j()J

    move-result-wide v12

    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    goto :goto_3

    .line 48
    :pswitch_d
    invoke-virtual {v8}, Laawk;->f()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    goto :goto_3

    .line 49
    :pswitch_e
    invoke-virtual {v8}, Laawk;->n()J

    move-result-wide v12

    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    goto :goto_3

    .line 50
    :pswitch_f
    invoke-virtual {v8}, Laawk;->k()J

    move-result-wide v12

    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    goto :goto_3

    .line 51
    :pswitch_10
    invoke-virtual {v8}, Laawk;->b()F

    move-result v2

    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v2

    goto :goto_3

    .line 52
    :pswitch_11
    invoke-virtual {v8}, Laawk;->a()D

    move-result-wide v12

    invoke-static {v12, v13}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v2

    .line 53
    :goto_3
    invoke-virtual {v0}, Laegx;->a()Laazq;

    move-result-object v0

    .line 54
    invoke-virtual {v0}, Laazq;->ordinal()I

    move-result v0

    const/16 v5, 0x9

    if-eq v0, v5, :cond_7

    const/16 v5, 0xa

    if-ne v0, v5, :cond_8

    :cond_7
    move-object v0, v4

    check-cast v0, Laaxd;

    .line 55
    invoke-virtual {v11, v0}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_8

    .line 56
    sget-object v5, Laaxv;->a:[B

    .line 57
    check-cast v0, Laayi;

    invoke-interface {v0}, Laayi;->G()Laayh;

    move-result-object v0

    check-cast v2, Laayi;

    invoke-interface {v0, v2}, Laayh;->A(Laayi;)Laayh;

    move-result-object v0

    invoke-interface {v0}, Laayh;->M()Laayi;

    move-result-object v2

    :cond_8
    check-cast v4, Laaxd;

    .line 58
    invoke-virtual {v11, v4, v2}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    goto/16 :goto_5

    .line 59
    :cond_9
    invoke-virtual {v8}, Laawk;->f()I

    .line 60
    throw v10

    :cond_a
    if-nez v6, :cond_b

    .line 61
    invoke-static {v3}, Laazi;->g(Ljava/lang/Object;)Laazj;

    move-result-object v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    .line 62
    :cond_b
    :try_start_2
    invoke-virtual {v7, v6, v8, v13}, Laazi;->a(Ljava/lang/Object;Laawk;I)Z

    move-result v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    if-nez v0, :cond_d

    iget v0, v1, Laayl;->k:I

    :goto_4
    iget v2, v1, Laayl;->l:I

    if-ge v0, v2, :cond_24

    iget-object v2, v1, Laayl;->j:[I

    .line 63
    aget v2, v2, v0

    .line 64
    invoke-direct {v1, v3, v2, v6, v3}, Laayl;->Q(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    add-int/lit8 v0, v0, 0x1

    goto :goto_4

    .line 65
    :cond_c
    :try_start_3
    invoke-direct {v1, v12}, Laayl;->s(I)I

    move-result v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    ushr-int/lit8 v14, v5, 0x14

    and-int/lit16 v14, v14, 0xff

    const/4 v15, 0x2

    const/4 v13, 0x1

    const v16, 0xfffff

    packed-switch v14, :pswitch_data_1

    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    if-nez v10, :cond_22

    .line 66
    :try_start_4
    invoke-static {v3}, Laazi;->g(Ljava/lang/Object;)Laazj;

    move-result-object v6
    :try_end_4
    .catch Laaxz; {:try_start_4 .. :try_end_4} :catch_8
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    goto/16 :goto_14

    .line 67
    :pswitch_12
    :try_start_5
    invoke-direct {v1, v3, v0, v12}, Laayl;->z(Ljava/lang/Object;II)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laayi;

    .line 68
    invoke-direct {v1, v12}, Laayl;->w(I)Laayx;

    move-result-object v4

    .line 69
    invoke-virtual {v8, v2, v4, v9}, Laawk;->v(Ljava/lang/Object;Laayx;Laawt;)V

    .line 70
    invoke-direct {v1, v3, v0, v12, v2}, Laayl;->H(Ljava/lang/Object;IILjava/lang/Object;)V

    goto/16 :goto_6

    :pswitch_13
    and-int v5, v5, v16

    .line 71
    invoke-virtual {v8}, Laawk;->m()J

    move-result-wide v13

    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    .line 72
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 73
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 74
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    :pswitch_14
    and-int v5, v5, v16

    .line 75
    invoke-virtual {v8}, Laawk;->h()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 76
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 77
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 78
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    :pswitch_15
    and-int v5, v5, v16

    .line 79
    invoke-virtual {v8}, Laawk;->l()J

    move-result-wide v13

    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    .line 80
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 81
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 82
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    :pswitch_16
    and-int v5, v5, v16

    .line 83
    invoke-virtual {v8}, Laawk;->g()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 84
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 85
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 86
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    .line 87
    :pswitch_17
    invoke-virtual {v8}, Laawk;->d()I

    move-result v2

    .line 88
    invoke-direct {v1, v12}, Laayl;->v(I)Laaxj;

    move-result-object v4

    if-eqz v4, :cond_e

    invoke-interface {v4, v2}, Laaxj;->a(I)Z

    move-result v4

    if-nez v4, :cond_e

    .line 89
    invoke-static {v3, v0, v2, v6}, Laayy;->l(Ljava/lang/Object;IILjava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    :cond_d
    :goto_5
    move-object v13, v10

    goto/16 :goto_19

    :cond_e
    and-int v5, v5, v16

    .line 90
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 91
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 92
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    :pswitch_18
    and-int v5, v5, v16

    .line 93
    invoke-virtual {v8}, Laawk;->i()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 94
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 95
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 96
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    :pswitch_19
    and-int v5, v5, v16

    .line 97
    invoke-virtual {v8}, Laawk;->o()Laawg;

    move-result-object v2

    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 98
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 99
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    .line 100
    :pswitch_1a
    invoke-direct {v1, v3, v0, v12}, Laayl;->z(Ljava/lang/Object;II)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laayi;

    .line 101
    invoke-direct {v1, v12}, Laayl;->w(I)Laayx;

    move-result-object v4

    .line 102
    invoke-virtual {v8, v2, v4, v9}, Laawk;->w(Ljava/lang/Object;Laayx;Laawt;)V

    .line 103
    invoke-direct {v1, v3, v0, v12, v2}, Laayl;->H(Ljava/lang/Object;IILjava/lang/Object;)V

    goto/16 :goto_6

    .line 104
    :pswitch_1b
    invoke-direct {v1, v3, v5, v8}, Laayl;->D(Ljava/lang/Object;ILaawk;)V

    .line 105
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    :pswitch_1c
    and-int v5, v5, v16

    .line 106
    invoke-virtual {v8}, Laawk;->N()Z

    move-result v2

    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    .line 107
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 108
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 109
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    :pswitch_1d
    and-int v5, v5, v16

    .line 110
    invoke-virtual {v8}, Laawk;->e()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 111
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 112
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 113
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto/16 :goto_6

    :pswitch_1e
    and-int v5, v5, v16

    .line 114
    invoke-virtual {v8}, Laawk;->j()J

    move-result-wide v13

    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    .line 115
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 116
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 117
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto :goto_6

    :pswitch_1f
    and-int v5, v5, v16

    .line 118
    invoke-virtual {v8}, Laawk;->f()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 119
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 120
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 121
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto :goto_6

    :pswitch_20
    and-int v5, v5, v16

    .line 122
    invoke-virtual {v8}, Laawk;->n()J

    move-result-wide v13

    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    .line 123
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 124
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 125
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto :goto_6

    :pswitch_21
    and-int v5, v5, v16

    .line 126
    invoke-virtual {v8}, Laawk;->k()J

    move-result-wide v13

    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    .line 127
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 128
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 129
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto :goto_6

    :pswitch_22
    and-int v5, v5, v16

    .line 130
    invoke-virtual {v8}, Laawk;->b()F

    move-result v2

    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v2

    .line 131
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 132
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 133
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    goto :goto_6

    :pswitch_23
    and-int v5, v5, v16

    .line 134
    invoke-virtual {v8}, Laawk;->a()D

    move-result-wide v13

    invoke-static {v13, v14}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v2

    .line 135
    sget-object v4, Laazn;->a:Laazm;

    int-to-long v13, v5

    .line 136
    invoke-virtual {v4, v3, v13, v14, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 137
    invoke-direct {v1, v3, v0, v12}, Laayl;->F(Ljava/lang/Object;II)V

    :goto_6
    move-object v13, v10

    move-object v14, v11

    goto/16 :goto_e

    .line 138
    :pswitch_24
    invoke-direct {v1, v12}, Laayl;->x(I)Ljava/lang/Object;

    move-result-object v0

    .line 139
    invoke-direct {v1, v12}, Laayl;->s(I)I

    move-result v2

    and-int v2, v2, v16

    .line 140
    sget-object v5, Laazn;->a:Laazm;
    :try_end_5
    .catch Laaxz; {:try_start_5 .. :try_end_5} :catch_4
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    move-object v14, v11

    int-to-long v10, v2

    .line 141
    :try_start_6
    invoke-virtual {v5, v3, v10, v11}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    move-result-object v2
    :try_end_6
    .catch Laaxz; {:try_start_6 .. :try_end_6} :catch_3
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    if-nez v2, :cond_f

    .line 142
    :try_start_7
    sget-object v2, Laayf;->a:Laayf;

    invoke-virtual {v2}, Laayf;->a()Laayf;

    move-result-object v2

    .line 143
    invoke-virtual {v5, v3, v10, v11, v2}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V
    :try_end_7
    .catch Laaxz; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    goto :goto_7

    .line 144
    :cond_f
    :try_start_8
    invoke-static {v2}, Lzws;->h(Ljava/lang/Object;)Z

    move-result v12
    :try_end_8
    .catch Laaxz; {:try_start_8 .. :try_end_8} :catch_3
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    if-eqz v12, :cond_10

    .line 145
    :try_start_9
    sget-object v12, Laayf;->a:Laayf;

    invoke-virtual {v12}, Laayf;->a()Laayf;

    move-result-object v12

    .line 146
    invoke-static {v12, v2}, Lzws;->g(Ljava/lang/Object;Ljava/lang/Object;)Laayf;

    .line 147
    invoke-virtual {v5, v3, v10, v11, v12}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V
    :try_end_9
    .catch Laaxz; {:try_start_9 .. :try_end_9} :catch_0
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    move-object v2, v12

    goto :goto_7

    :catch_0
    move-object v10, v6

    move-object v11, v7

    const/4 v13, 0x0

    goto/16 :goto_13

    .line 148
    :cond_10
    :goto_7
    :try_start_a
    check-cast v2, Laayf;

    .line 149
    check-cast v0, Lzxb;

    iget-object v5, v0, Lzxb;->a:Ljava/lang/Object;

    .line 150
    invoke-virtual {v8, v15}, Laawk;->M(I)V

    iget-object v10, v8, Laawk;->a:Laawj;

    .line 151
    invoke-virtual {v10}, Laawj;->o()I

    move-result v0

    .line 152
    invoke-virtual {v10, v0}, Laawj;->f(I)I

    move-result v11

    move-object v0, v5

    check-cast v0, Laegx;

    iget-object v0, v0, Laegx;->c:Ljava/lang/Object;

    move-object v12, v5

    check-cast v12, Laegx;

    iget-object v12, v12, Laegx;->d:Ljava/lang/Object;
    :try_end_a
    .catch Laaxz; {:try_start_a .. :try_end_a} :catch_3
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    move-object/from16 v17, v0

    move-object/from16 v18, v12

    .line 153
    :goto_8
    :try_start_b
    invoke-virtual {v8}, Laawk;->c()I

    move-result v0

    if-eq v0, v4, :cond_16

    .line 154
    invoke-virtual {v10}, Laawj;->C()Z

    move-result v16
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    if-eqz v16, :cond_11

    move-object/from16 v4, v17

    move-object/from16 v12, v18

    const/4 v13, 0x0

    goto :goto_b

    .line 155
    :cond_11
    const-string v4, "Unable to parse map entry."

    if-eq v0, v13, :cond_13

    if-eq v0, v15, :cond_12

    .line 156
    :try_start_c
    invoke-virtual {v8}, Laawk;->O()Z

    move-result v0

    if-nez v0, :cond_14

    .line 157
    new-instance v0, Laaya;

    .line 158
    invoke-direct {v0, v4}, Laaya;-><init>(Ljava/lang/String;)V

    throw v0

    .line 159
    :cond_12
    move-object v0, v5

    check-cast v0, Laegx;

    iget-object v0, v0, Laegx;->b:Ljava/lang/Object;

    .line 160
    invoke-virtual {v12}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v13

    check-cast v0, Laazq;

    .line 161
    invoke-virtual {v8, v0, v13, v9}, Laawk;->p(Laazq;Ljava/lang/Class;Laawt;)Ljava/lang/Object;

    move-result-object v18

    goto :goto_a

    :cond_13
    move-object v0, v5

    check-cast v0, Laegx;

    iget-object v0, v0, Laegx;->a:Ljava/lang/Object;

    check-cast v0, Laazq;
    :try_end_c
    .catch Laaxz; {:try_start_c .. :try_end_c} :catch_2
    .catchall {:try_start_c .. :try_end_c} :catchall_1

    const/4 v13, 0x0

    .line 162
    :try_start_d
    invoke-virtual {v8, v0, v13, v13}, Laawk;->p(Laazq;Ljava/lang/Class;Laawt;)Ljava/lang/Object;

    move-result-object v0
    :try_end_d
    .catch Laaxz; {:try_start_d .. :try_end_d} :catch_1
    .catchall {:try_start_d .. :try_end_d} :catchall_0

    move-object/from16 v17, v0

    goto :goto_a

    :catch_1
    move-exception v0

    goto :goto_9

    :catch_2
    move-exception v0

    const/4 v13, 0x0

    .line 163
    :goto_9
    :try_start_e
    invoke-virtual {v8}, Laawk;->O()Z

    move-result v16

    if-eqz v16, :cond_15

    :cond_14
    :goto_a
    const v4, 0x7fffffff

    const/4 v13, 0x1

    goto :goto_8

    .line 164
    :cond_15
    new-instance v2, Laaya;

    .line 165
    invoke-direct {v2, v4, v0}, Laaya;-><init>(Ljava/lang/String;Ljava/io/IOException;)V

    throw v2

    :cond_16
    const/4 v13, 0x0

    move-object/from16 v4, v17

    move-object/from16 v12, v18

    .line 166
    :goto_b
    invoke-interface {v2, v4, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    iget-object v0, v8, Laawk;->a:Laawj;

    invoke-virtual {v0}, Laawj;->d()I

    move-result v2
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_0

    if-nez v2, :cond_17

    .line 167
    :try_start_f
    invoke-virtual {v0, v11}, Laawj;->A(I)V
    :try_end_f
    .catch Laaxz; {:try_start_f .. :try_end_f} :catch_7
    .catchall {:try_start_f .. :try_end_f} :catchall_5

    goto/16 :goto_e

    .line 168
    :cond_17
    :try_start_10
    new-instance v0, Laaya;

    const-string v2, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 169
    invoke-direct {v0, v2}, Laaya;-><init>(Ljava/lang/String;)V

    .line 170
    throw v0
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_0

    :catchall_0
    move-exception v0

    goto :goto_c

    :catchall_1
    move-exception v0

    const/4 v13, 0x0

    .line 171
    :goto_c
    :try_start_11
    iget-object v2, v8, Laawk;->a:Laawj;

    .line 172
    invoke-virtual {v2, v11}, Laawj;->A(I)V

    .line 173
    throw v0

    :catch_3
    const/4 v13, 0x0

    goto/16 :goto_f

    :catch_4
    move-object v13, v10

    move-object v14, v11

    goto/16 :goto_f

    :pswitch_25
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    .line 174
    invoke-direct {v1, v12}, Laayl;->w(I)Laayx;

    move-result-object v0

    int-to-long v4, v5

    .line 175
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v4

    iget v5, v8, Laawk;->b:I

    and-int/lit8 v10, v5, 0x7

    if-ne v10, v2, :cond_19

    .line 176
    :goto_d
    invoke-virtual {v8, v0, v9}, Laawk;->q(Laayx;Laawt;)Ljava/lang/Object;

    move-result-object v2

    invoke-interface {v4, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    iget-object v2, v8, Laawk;->a:Laawj;

    .line 177
    invoke-virtual {v2}, Laawj;->C()Z

    move-result v10

    if-nez v10, :cond_1a

    iget v10, v8, Laawk;->c:I

    if-nez v10, :cond_1a

    .line 178
    invoke-virtual {v2}, Laawj;->n()I

    move-result v2

    if-eq v2, v5, :cond_18

    iput v2, v8, Laawk;->c:I

    goto/16 :goto_e

    :cond_18
    goto :goto_d

    .line 179
    :cond_19
    new-instance v0, Laaxz;

    .line 180
    invoke-direct {v0}, Laaxz;-><init>()V

    .line 181
    throw v0

    :pswitch_26
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 182
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 183
    invoke-virtual {v8, v0}, Laawk;->I(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_27
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 184
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 185
    invoke-virtual {v8, v0}, Laawk;->H(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_28
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 186
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 187
    invoke-virtual {v8, v0}, Laawk;->G(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_29
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 188
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 189
    invoke-virtual {v8, v0}, Laawk;->F(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_2a
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 190
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v4

    .line 191
    invoke-virtual {v8, v4}, Laawk;->z(Ljava/util/List;)V

    .line 192
    invoke-direct {v1, v12}, Laayl;->v(I)Laaxj;

    move-result-object v5
    :try_end_11
    .catch Laaxz; {:try_start_11 .. :try_end_11} :catch_7
    .catchall {:try_start_11 .. :try_end_11} :catchall_5

    move-object v2, v3

    move v3, v0

    .line 193
    :try_start_12
    invoke-static/range {v2 .. v7}, Laayy;->f(Ljava/lang/Object;ILjava/util/List;Laaxj;Ljava/lang/Object;Laazi;)Ljava/lang/Object;

    move-result-object v6
    :try_end_12
    .catch Laaxz; {:try_start_12 .. :try_end_12} :catch_5
    .catchall {:try_start_12 .. :try_end_12} :catchall_2

    move-object v3, v2

    goto/16 :goto_18

    :catch_5
    move-object v3, v2

    goto/16 :goto_f

    :pswitch_2b
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 194
    :try_start_13
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 195
    invoke-virtual {v8, v0}, Laawk;->K(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_2c
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 196
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 197
    invoke-virtual {v8, v0}, Laawk;->x(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_2d
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 198
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 199
    invoke-virtual {v8, v0}, Laawk;->A(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_2e
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 200
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 201
    invoke-virtual {v8, v0}, Laawk;->B(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_2f
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 202
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 203
    invoke-virtual {v8, v0}, Laawk;->D(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_30
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 204
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 205
    invoke-virtual {v8, v0}, Laawk;->L(Ljava/util/List;)V

    goto/16 :goto_e

    :pswitch_31
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 206
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 207
    invoke-virtual {v8, v0}, Laawk;->E(Ljava/util/List;)V

    goto :goto_e

    :pswitch_32
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 208
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 209
    invoke-virtual {v8, v0}, Laawk;->C(Ljava/util/List;)V

    goto :goto_e

    :pswitch_33
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 210
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 211
    invoke-virtual {v8, v0}, Laawk;->y(Ljava/util/List;)V

    goto :goto_e

    :pswitch_34
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 212
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 213
    invoke-virtual {v8, v0}, Laawk;->I(Ljava/util/List;)V

    goto :goto_e

    :pswitch_35
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 214
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 215
    invoke-virtual {v8, v0}, Laawk;->H(Ljava/util/List;)V

    goto :goto_e

    :pswitch_36
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 216
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 217
    invoke-virtual {v8, v0}, Laawk;->G(Ljava/util/List;)V

    goto :goto_e

    :pswitch_37
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 218
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 219
    invoke-virtual {v8, v0}, Laawk;->F(Ljava/util/List;)V

    :cond_1a
    :goto_e
    move-object v10, v6

    goto/16 :goto_12

    :pswitch_38
    move-object v13, v10

    move-object v14, v11

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 220
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v4

    .line 221
    invoke-virtual {v8, v4}, Laawk;->z(Ljava/util/List;)V

    .line 222
    invoke-direct {v1, v12}, Laayl;->v(I)Laaxj;

    move-result-object v5
    :try_end_13
    .catch Laaxz; {:try_start_13 .. :try_end_13} :catch_7
    .catchall {:try_start_13 .. :try_end_13} :catchall_5

    move-object v2, v3

    move v3, v0

    .line 223
    :try_start_14
    invoke-static/range {v2 .. v7}, Laayy;->f(Ljava/lang/Object;ILjava/util/List;Laaxj;Ljava/lang/Object;Laazi;)Ljava/lang/Object;

    move-result-object v6
    :try_end_14
    .catch Laaxz; {:try_start_14 .. :try_end_14} :catch_6
    .catchall {:try_start_14 .. :try_end_14} :catchall_2

    move-object v3, v2

    goto/16 :goto_18

    :catchall_2
    move-exception v0

    move-object v3, v2

    goto/16 :goto_1a

    :catch_6
    move-object v10, v6

    move-object v11, v7

    move-object v3, v2

    goto/16 :goto_13

    :catch_7
    :goto_f
    move-object v10, v6

    move-object v11, v7

    goto/16 :goto_13

    :pswitch_39
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 224
    :try_start_15
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 225
    invoke-virtual {v8, v0}, Laawk;->K(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_3a
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 226
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    iget v2, v8, Laawk;->b:I

    and-int/lit8 v2, v2, 0x7

    if-ne v2, v15, :cond_1c

    .line 227
    :goto_10
    invoke-virtual {v8}, Laawk;->o()Laawg;

    move-result-object v2

    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    iget-object v2, v8, Laawk;->a:Laawj;

    .line 228
    invoke-virtual {v2}, Laawj;->C()Z

    move-result v4

    if-nez v4, :cond_21

    .line 229
    invoke-virtual {v2}, Laawj;->n()I

    move-result v2

    iget v4, v8, Laawk;->b:I

    if-eq v2, v4, :cond_1b

    iput v2, v8, Laawk;->c:I

    goto/16 :goto_12

    :cond_1b
    goto :goto_10

    .line 230
    :cond_1c
    new-instance v0, Laaxz;

    .line 231
    invoke-direct {v0}, Laaxz;-><init>()V

    .line 232
    throw v0

    :pswitch_3b
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    .line 233
    invoke-direct {v1, v12}, Laayl;->w(I)Laayx;

    move-result-object v0

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 234
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v2

    iget v4, v8, Laawk;->b:I

    and-int/lit8 v5, v4, 0x7

    if-ne v5, v15, :cond_1e

    .line 235
    :goto_11
    invoke-virtual {v8, v0, v9}, Laawk;->r(Laayx;Laawt;)Ljava/lang/Object;

    move-result-object v5

    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    iget-object v5, v8, Laawk;->a:Laawj;

    .line 236
    invoke-virtual {v5}, Laawj;->C()Z

    move-result v6

    if-nez v6, :cond_21

    iget v6, v8, Laawk;->c:I

    if-nez v6, :cond_21

    .line 237
    invoke-virtual {v5}, Laawj;->n()I

    move-result v5

    if-eq v5, v4, :cond_1d

    iput v5, v8, Laawk;->c:I

    goto/16 :goto_12

    :cond_1d
    goto :goto_11

    .line 238
    :cond_1e
    new-instance v0, Laaxz;

    .line 239
    invoke-direct {v0}, Laaxz;-><init>()V

    .line 240
    throw v0

    :pswitch_3c
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    const/high16 v0, 0x20000000

    and-int/2addr v0, v5

    and-int v5, v5, v16

    int-to-long v4, v5

    if-eqz v0, :cond_1f

    .line 241
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    const/4 v2, 0x1

    .line 242
    invoke-virtual {v8, v0, v2}, Laawk;->J(Ljava/util/List;Z)V

    goto/16 :goto_12

    .line 243
    :cond_1f
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    const/4 v2, 0x0

    .line 244
    invoke-virtual {v8, v0, v2}, Laawk;->J(Ljava/util/List;Z)V

    goto/16 :goto_12

    :pswitch_3d
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 245
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 246
    invoke-virtual {v8, v0}, Laawk;->x(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_3e
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 247
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 248
    invoke-virtual {v8, v0}, Laawk;->A(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_3f
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 249
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 250
    invoke-virtual {v8, v0}, Laawk;->B(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_40
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 251
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 252
    invoke-virtual {v8, v0}, Laawk;->D(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_41
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 253
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 254
    invoke-virtual {v8, v0}, Laawk;->L(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_42
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 255
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 256
    invoke-virtual {v8, v0}, Laawk;->E(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_43
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 257
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 258
    invoke-virtual {v8, v0}, Laawk;->C(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_44
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    int-to-long v4, v5

    .line 259
    invoke-static {v3, v4, v5}, Lzws;->i(Ljava/lang/Object;J)Ljava/util/List;

    move-result-object v0

    .line 260
    invoke-virtual {v8, v0}, Laawk;->y(Ljava/util/List;)V

    goto/16 :goto_12

    :pswitch_45
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    .line 261
    invoke-direct {v1, v3, v12}, Laayl;->y(Ljava/lang/Object;I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Laayi;

    .line 262
    invoke-direct {v1, v12}, Laayl;->w(I)Laayx;

    move-result-object v2

    .line 263
    invoke-virtual {v8, v0, v2, v9}, Laawk;->v(Ljava/lang/Object;Laayx;Laawt;)V

    .line 264
    invoke-direct {v1, v3, v12, v0}, Laayl;->G(Ljava/lang/Object;ILjava/lang/Object;)V

    goto/16 :goto_12

    :pswitch_46
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 265
    invoke-virtual {v8}, Laawk;->m()J

    move-result-wide v6

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 266
    invoke-virtual/range {v2 .. v7}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 267
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_47
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 268
    invoke-virtual {v8}, Laawk;->h()I

    move-result v0

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 269
    invoke-virtual {v2, v3, v4, v5, v0}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 270
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_48
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 271
    invoke-virtual {v8}, Laawk;->l()J

    move-result-wide v6

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 272
    invoke-virtual/range {v2 .. v7}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 273
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_49
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 274
    invoke-virtual {v8}, Laawk;->g()I

    move-result v0

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 275
    invoke-virtual {v2, v3, v4, v5, v0}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 276
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_4a
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    .line 277
    invoke-virtual {v8}, Laawk;->d()I

    move-result v2

    .line 278
    invoke-direct {v1, v12}, Laayl;->v(I)Laaxj;

    move-result-object v4

    if-eqz v4, :cond_20

    invoke-interface {v4, v2}, Laaxj;->a(I)Z

    move-result v4

    if-nez v4, :cond_20

    .line 279
    invoke-static {v3, v0, v2, v10}, Laayy;->l(Ljava/lang/Object;IILjava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    goto/16 :goto_18

    :cond_20
    and-int v5, v5, v16

    .line 280
    sget-object v0, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 281
    invoke-virtual {v0, v3, v4, v5, v2}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 282
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_4b
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 283
    invoke-virtual {v8}, Laawk;->i()I

    move-result v0

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 284
    invoke-virtual {v2, v3, v4, v5, v0}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 285
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_4c
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 286
    invoke-virtual {v8}, Laawk;->o()Laawg;

    move-result-object v0

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 287
    invoke-virtual {v2, v3, v4, v5, v0}, Laazm;->l(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 288
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_4d
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    .line 289
    invoke-direct {v1, v3, v12}, Laayl;->y(Ljava/lang/Object;I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Laayi;

    .line 290
    invoke-direct {v1, v12}, Laayl;->w(I)Laayx;

    move-result-object v2

    .line 291
    invoke-virtual {v8, v0, v2, v9}, Laawk;->w(Ljava/lang/Object;Laayx;Laawt;)V

    .line 292
    invoke-direct {v1, v3, v12, v0}, Laayl;->G(Ljava/lang/Object;ILjava/lang/Object;)V

    goto/16 :goto_12

    :pswitch_4e
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    .line 293
    invoke-direct {v1, v3, v5, v8}, Laayl;->D(Ljava/lang/Object;ILaawk;)V

    .line 294
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_4f
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 295
    invoke-virtual {v8}, Laawk;->N()Z

    move-result v0

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 296
    invoke-virtual {v2, v3, v4, v5, v0}, Laazm;->c(Ljava/lang/Object;JZ)V

    .line 297
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_50
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 298
    invoke-virtual {v8}, Laawk;->e()I

    move-result v0

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 299
    invoke-virtual {v2, v3, v4, v5, v0}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 300
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_51
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 301
    invoke-virtual {v8}, Laawk;->j()J

    move-result-wide v6

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 302
    invoke-virtual/range {v2 .. v7}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 303
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto/16 :goto_12

    :pswitch_52
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 304
    invoke-virtual {v8}, Laawk;->f()I

    move-result v0

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 305
    invoke-virtual {v2, v3, v4, v5, v0}, Laazm;->j(Ljava/lang/Object;JI)V

    .line 306
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto :goto_12

    :pswitch_53
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 307
    invoke-virtual {v8}, Laawk;->n()J

    move-result-wide v6

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 308
    invoke-virtual/range {v2 .. v7}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 309
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto :goto_12

    :pswitch_54
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 310
    invoke-virtual {v8}, Laawk;->k()J

    move-result-wide v6

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 311
    invoke-virtual/range {v2 .. v7}, Laazm;->k(Ljava/lang/Object;JJ)V

    .line 312
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto :goto_12

    :pswitch_55
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 313
    invoke-virtual {v8}, Laawk;->b()F

    move-result v0

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 314
    invoke-virtual {v2, v3, v4, v5, v0}, Laazm;->e(Ljava/lang/Object;JF)V

    .line 315
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V

    goto :goto_12

    :pswitch_56
    move-object v13, v10

    move-object v14, v11

    move-object v10, v6

    move-object v11, v7

    and-int v5, v5, v16

    .line 316
    invoke-virtual {v8}, Laawk;->a()D

    move-result-wide v6

    sget-object v2, Laazn;->a:Laazm;

    int-to-long v4, v5

    .line 317
    invoke-virtual/range {v2 .. v7}, Laazm;->d(Ljava/lang/Object;JD)V

    .line 318
    invoke-direct {v1, v3, v12}, Laayl;->E(Ljava/lang/Object;I)V
    :try_end_15
    .catch Laaxz; {:try_start_15 .. :try_end_15} :catch_8
    .catchall {:try_start_15 .. :try_end_15} :catchall_3

    :cond_21
    :goto_12
    move-object v6, v10

    goto :goto_18

    :catchall_3
    move-exception v0

    goto :goto_1b

    :catch_8
    :goto_13
    move-object v6, v10

    goto :goto_16

    :cond_22
    move-object v6, v10

    :goto_14
    const/4 v2, 0x0

    .line 319
    :try_start_16
    invoke-virtual {v11, v6, v8, v2}, Laazi;->a(Ljava/lang/Object;Laawk;I)Z

    move-result v0
    :try_end_16
    .catch Laaxz; {:try_start_16 .. :try_end_16} :catch_9
    .catchall {:try_start_16 .. :try_end_16} :catchall_4

    if-nez v0, :cond_26

    iget v0, v1, Laayl;->k:I

    :goto_15
    iget v2, v1, Laayl;->l:I

    if-ge v0, v2, :cond_24

    iget-object v2, v1, Laayl;->j:[I

    .line 320
    aget v2, v2, v0

    .line 321
    invoke-direct {v1, v3, v2, v6, v3}, Laayl;->Q(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    add-int/lit8 v0, v0, 0x1

    goto :goto_15

    :catch_9
    :goto_16
    if-nez v6, :cond_23

    .line 322
    :try_start_17
    invoke-static {v3}, Laazi;->g(Ljava/lang/Object;)Laazj;

    move-result-object v0

    move-object v6, v0

    :cond_23
    const/4 v2, 0x0

    .line 323
    invoke-virtual {v11, v6, v8, v2}, Laazi;->a(Ljava/lang/Object;Laawk;I)Z

    move-result v0
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_4

    if-nez v0, :cond_26

    iget v0, v1, Laayl;->k:I

    :goto_17
    iget v2, v1, Laayl;->l:I

    if-ge v0, v2, :cond_24

    iget-object v2, v1, Laayl;->j:[I

    .line 324
    aget v2, v2, v0

    .line 325
    invoke-direct {v1, v3, v2, v6, v3}, Laayl;->Q(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    add-int/lit8 v0, v0, 0x1

    goto :goto_17

    :cond_24
    if-eqz v6, :cond_25

    .line 326
    invoke-static {v3, v6}, Laazi;->i(Ljava/lang/Object;Ljava/lang/Object;)V

    :cond_25
    return-void

    :cond_26
    :goto_18
    move-object v11, v14

    :goto_19
    move-object v10, v13

    goto/16 :goto_0

    :catchall_4
    move-exception v0

    goto :goto_1c

    :catchall_5
    move-exception v0

    :goto_1a
    move-object v10, v6

    :goto_1b
    move-object v6, v10

    .line 327
    :goto_1c
    iget v2, v1, Laayl;->k:I

    :goto_1d
    iget v4, v1, Laayl;->l:I

    if-ge v2, v4, :cond_27

    iget-object v4, v1, Laayl;->j:[I

    .line 328
    aget v4, v4, v2

    .line 329
    invoke-direct {v1, v3, v4, v6, v3}, Laayl;->Q(Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    add-int/lit8 v2, v2, 0x1

    goto :goto_1d

    :cond_27
    if-eqz v6, :cond_28

    .line 330
    invoke-static {v3, v6}, Laazi;->i(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 331
    :cond_28
    throw v0

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x0
        :pswitch_56
        :pswitch_55
        :pswitch_54
        :pswitch_53
        :pswitch_52
        :pswitch_51
        :pswitch_50
        :pswitch_4f
        :pswitch_4e
        :pswitch_4d
        :pswitch_4c
        :pswitch_4b
        :pswitch_4a
        :pswitch_49
        :pswitch_48
        :pswitch_47
        :pswitch_46
        :pswitch_45
        :pswitch_44
        :pswitch_43
        :pswitch_42
        :pswitch_41
        :pswitch_40
        :pswitch_3f
        :pswitch_3e
        :pswitch_3d
        :pswitch_3c
        :pswitch_3b
        :pswitch_3a
        :pswitch_39
        :pswitch_38
        :pswitch_37
        :pswitch_36
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
    .end packed-switch
.end method

.method public final j(Ljava/lang/Object;[BIILaavt;)V
    .locals 7

    .line 1
    const/4 v5, 0x0

    .line 2
    move-object v0, p0

    .line 3
    move-object v1, p1

    .line 4
    move-object v2, p2

    .line 5
    move v3, p3

    .line 6
    move v4, p4

    .line 7
    move-object v6, p5

    .line 8
    invoke-virtual/range {v0 .. v6}, Laayl;->c(Ljava/lang/Object;[BIIILaavt;)I

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final k(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Laayl;->c:[I

    .line 4
    .line 5
    array-length v2, v2

    .line 6
    const v3, 0xfffff

    .line 7
    .line 8
    .line 9
    if-ge v1, v2, :cond_2

    .line 10
    .line 11
    invoke-direct {p0, v1}, Laayl;->s(I)I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    ushr-int/lit8 v4, v2, 0x14

    .line 16
    .line 17
    and-int/lit16 v4, v4, 0xff

    .line 18
    .line 19
    const/16 v5, 0x32

    .line 20
    .line 21
    if-le v4, v5, :cond_0

    .line 22
    .line 23
    const/16 v5, 0x45

    .line 24
    .line 25
    if-lt v4, v5, :cond_1

    .line 26
    .line 27
    :cond_0
    and-int/2addr v2, v3

    .line 28
    int-to-long v2, v2

    .line 29
    packed-switch v4, :pswitch_data_0

    .line 30
    .line 31
    .line 32
    goto/16 :goto_2

    .line 33
    .line 34
    :pswitch_0
    invoke-direct {p0, p1, p2, v1}, Laayl;->M(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-eqz v4, :cond_6

    .line 39
    .line 40
    sget-object v4, Laazn;->a:Laazm;

    .line 41
    .line 42
    invoke-virtual {v4, p1, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    invoke-virtual {v4, p2, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    sget-object v3, Laayy;->a:Laazi;

    .line 51
    .line 52
    invoke-static {v5, v2}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-eqz v2, :cond_6

    .line 57
    .line 58
    goto/16 :goto_2

    .line 59
    .line 60
    :pswitch_1
    sget-object v4, Laazn;->a:Laazm;

    .line 61
    .line 62
    invoke-virtual {v4, p1, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    invoke-virtual {v4, p2, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    sget-object v3, Laayy;->a:Laazi;

    .line 71
    .line 72
    invoke-static {v5, v2}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v2

    .line 76
    goto :goto_1

    .line 77
    :pswitch_2
    sget-object v4, Laazn;->a:Laazm;

    .line 78
    .line 79
    invoke-virtual {v4, p1, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    invoke-virtual {v4, p2, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    sget-object v3, Laayy;->a:Laazi;

    .line 88
    .line 89
    invoke-static {v5, v2}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    :goto_1
    if-nez v2, :cond_1

    .line 94
    .line 95
    return v0

    .line 96
    :pswitch_3
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    if-eqz v4, :cond_6

    .line 101
    .line 102
    sget-object v4, Laazn;->a:Laazm;

    .line 103
    .line 104
    invoke-virtual {v4, p1, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v5

    .line 108
    invoke-virtual {v4, p2, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    sget-object v3, Laayy;->a:Laazi;

    .line 113
    .line 114
    invoke-static {v5, v2}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    if-eqz v2, :cond_6

    .line 119
    .line 120
    goto/16 :goto_2

    .line 121
    .line 122
    :pswitch_4
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 123
    .line 124
    .line 125
    move-result v4

    .line 126
    if-eqz v4, :cond_6

    .line 127
    .line 128
    sget-object v4, Laazn;->a:Laazm;

    .line 129
    .line 130
    invoke-virtual {v4, p1, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 131
    .line 132
    .line 133
    move-result-wide v5

    .line 134
    invoke-virtual {v4, p2, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 135
    .line 136
    .line 137
    move-result-wide v2

    .line 138
    cmp-long v2, v5, v2

    .line 139
    .line 140
    if-nez v2, :cond_6

    .line 141
    .line 142
    goto/16 :goto_2

    .line 143
    .line 144
    :pswitch_5
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 145
    .line 146
    .line 147
    move-result v4

    .line 148
    if-eqz v4, :cond_6

    .line 149
    .line 150
    sget-object v4, Laazn;->a:Laazm;

    .line 151
    .line 152
    invoke-virtual {v4, p1, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 153
    .line 154
    .line 155
    move-result v5

    .line 156
    invoke-virtual {v4, p2, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 157
    .line 158
    .line 159
    move-result v2

    .line 160
    if-ne v5, v2, :cond_6

    .line 161
    .line 162
    goto/16 :goto_2

    .line 163
    .line 164
    :pswitch_6
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 165
    .line 166
    .line 167
    move-result v4

    .line 168
    if-eqz v4, :cond_6

    .line 169
    .line 170
    sget-object v4, Laazn;->a:Laazm;

    .line 171
    .line 172
    invoke-virtual {v4, p1, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 173
    .line 174
    .line 175
    move-result-wide v5

    .line 176
    invoke-virtual {v4, p2, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 177
    .line 178
    .line 179
    move-result-wide v2

    .line 180
    cmp-long v2, v5, v2

    .line 181
    .line 182
    if-nez v2, :cond_6

    .line 183
    .line 184
    goto/16 :goto_2

    .line 185
    .line 186
    :pswitch_7
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 187
    .line 188
    .line 189
    move-result v4

    .line 190
    if-eqz v4, :cond_6

    .line 191
    .line 192
    sget-object v4, Laazn;->a:Laazm;

    .line 193
    .line 194
    invoke-virtual {v4, p1, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 195
    .line 196
    .line 197
    move-result v5

    .line 198
    invoke-virtual {v4, p2, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 199
    .line 200
    .line 201
    move-result v2

    .line 202
    if-ne v5, v2, :cond_6

    .line 203
    .line 204
    goto/16 :goto_2

    .line 205
    .line 206
    :pswitch_8
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 207
    .line 208
    .line 209
    move-result v4

    .line 210
    if-eqz v4, :cond_6

    .line 211
    .line 212
    sget-object v4, Laazn;->a:Laazm;

    .line 213
    .line 214
    invoke-virtual {v4, p1, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 215
    .line 216
    .line 217
    move-result v5

    .line 218
    invoke-virtual {v4, p2, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 219
    .line 220
    .line 221
    move-result v2

    .line 222
    if-ne v5, v2, :cond_6

    .line 223
    .line 224
    goto/16 :goto_2

    .line 225
    .line 226
    :pswitch_9
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 227
    .line 228
    .line 229
    move-result v4

    .line 230
    if-eqz v4, :cond_6

    .line 231
    .line 232
    sget-object v4, Laazn;->a:Laazm;

    .line 233
    .line 234
    invoke-virtual {v4, p1, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 235
    .line 236
    .line 237
    move-result v5

    .line 238
    invoke-virtual {v4, p2, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 239
    .line 240
    .line 241
    move-result v2

    .line 242
    if-ne v5, v2, :cond_6

    .line 243
    .line 244
    goto/16 :goto_2

    .line 245
    .line 246
    :pswitch_a
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 247
    .line 248
    .line 249
    move-result v4

    .line 250
    if-eqz v4, :cond_6

    .line 251
    .line 252
    sget-object v4, Laazn;->a:Laazm;

    .line 253
    .line 254
    invoke-virtual {v4, p1, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v5

    .line 258
    invoke-virtual {v4, p2, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v2

    .line 262
    sget-object v3, Laayy;->a:Laazi;

    .line 263
    .line 264
    invoke-static {v5, v2}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 265
    .line 266
    .line 267
    move-result v2

    .line 268
    if-eqz v2, :cond_6

    .line 269
    .line 270
    goto/16 :goto_2

    .line 271
    .line 272
    :pswitch_b
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 273
    .line 274
    .line 275
    move-result v4

    .line 276
    if-eqz v4, :cond_6

    .line 277
    .line 278
    sget-object v4, Laazn;->a:Laazm;

    .line 279
    .line 280
    invoke-virtual {v4, p1, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v5

    .line 284
    invoke-virtual {v4, p2, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v2

    .line 288
    sget-object v3, Laayy;->a:Laazi;

    .line 289
    .line 290
    invoke-static {v5, v2}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 291
    .line 292
    .line 293
    move-result v2

    .line 294
    if-eqz v2, :cond_6

    .line 295
    .line 296
    goto/16 :goto_2

    .line 297
    .line 298
    :pswitch_c
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 299
    .line 300
    .line 301
    move-result v4

    .line 302
    if-eqz v4, :cond_6

    .line 303
    .line 304
    sget-object v4, Laazn;->a:Laazm;

    .line 305
    .line 306
    invoke-virtual {v4, p1, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v5

    .line 310
    invoke-virtual {v4, p2, v2, v3}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v2

    .line 314
    sget-object v3, Laayy;->a:Laazi;

    .line 315
    .line 316
    invoke-static {v5, v2}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 317
    .line 318
    .line 319
    move-result v2

    .line 320
    if-eqz v2, :cond_6

    .line 321
    .line 322
    goto/16 :goto_2

    .line 323
    .line 324
    :pswitch_d
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 325
    .line 326
    .line 327
    move-result v4

    .line 328
    if-eqz v4, :cond_6

    .line 329
    .line 330
    sget-object v4, Laazn;->a:Laazm;

    .line 331
    .line 332
    invoke-virtual {v4, p1, v2, v3}, Laazm;->f(Ljava/lang/Object;J)Z

    .line 333
    .line 334
    .line 335
    move-result v5

    .line 336
    invoke-virtual {v4, p2, v2, v3}, Laazm;->f(Ljava/lang/Object;J)Z

    .line 337
    .line 338
    .line 339
    move-result v2

    .line 340
    if-ne v5, v2, :cond_6

    .line 341
    .line 342
    goto/16 :goto_2

    .line 343
    .line 344
    :pswitch_e
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 345
    .line 346
    .line 347
    move-result v4

    .line 348
    if-eqz v4, :cond_6

    .line 349
    .line 350
    sget-object v4, Laazn;->a:Laazm;

    .line 351
    .line 352
    invoke-virtual {v4, p1, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 353
    .line 354
    .line 355
    move-result v5

    .line 356
    invoke-virtual {v4, p2, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 357
    .line 358
    .line 359
    move-result v2

    .line 360
    if-ne v5, v2, :cond_6

    .line 361
    .line 362
    goto/16 :goto_2

    .line 363
    .line 364
    :pswitch_f
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 365
    .line 366
    .line 367
    move-result v4

    .line 368
    if-eqz v4, :cond_6

    .line 369
    .line 370
    sget-object v4, Laazn;->a:Laazm;

    .line 371
    .line 372
    invoke-virtual {v4, p1, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 373
    .line 374
    .line 375
    move-result-wide v5

    .line 376
    invoke-virtual {v4, p2, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 377
    .line 378
    .line 379
    move-result-wide v2

    .line 380
    cmp-long v2, v5, v2

    .line 381
    .line 382
    if-nez v2, :cond_6

    .line 383
    .line 384
    goto/16 :goto_2

    .line 385
    .line 386
    :pswitch_10
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 387
    .line 388
    .line 389
    move-result v4

    .line 390
    if-eqz v4, :cond_6

    .line 391
    .line 392
    sget-object v4, Laazn;->a:Laazm;

    .line 393
    .line 394
    invoke-virtual {v4, p1, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 395
    .line 396
    .line 397
    move-result v5

    .line 398
    invoke-virtual {v4, p2, v2, v3}, Laazm;->g(Ljava/lang/Object;J)I

    .line 399
    .line 400
    .line 401
    move-result v2

    .line 402
    if-ne v5, v2, :cond_6

    .line 403
    .line 404
    goto :goto_2

    .line 405
    :pswitch_11
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 406
    .line 407
    .line 408
    move-result v4

    .line 409
    if-eqz v4, :cond_6

    .line 410
    .line 411
    sget-object v4, Laazn;->a:Laazm;

    .line 412
    .line 413
    invoke-virtual {v4, p1, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 414
    .line 415
    .line 416
    move-result-wide v5

    .line 417
    invoke-virtual {v4, p2, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 418
    .line 419
    .line 420
    move-result-wide v2

    .line 421
    cmp-long v2, v5, v2

    .line 422
    .line 423
    if-nez v2, :cond_6

    .line 424
    .line 425
    goto :goto_2

    .line 426
    :pswitch_12
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 427
    .line 428
    .line 429
    move-result v4

    .line 430
    if-eqz v4, :cond_6

    .line 431
    .line 432
    sget-object v4, Laazn;->a:Laazm;

    .line 433
    .line 434
    invoke-virtual {v4, p1, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 435
    .line 436
    .line 437
    move-result-wide v5

    .line 438
    invoke-virtual {v4, p2, v2, v3}, Laazm;->h(Ljava/lang/Object;J)J

    .line 439
    .line 440
    .line 441
    move-result-wide v2

    .line 442
    cmp-long v2, v5, v2

    .line 443
    .line 444
    if-nez v2, :cond_6

    .line 445
    .line 446
    goto :goto_2

    .line 447
    :pswitch_13
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 448
    .line 449
    .line 450
    move-result v4

    .line 451
    if-eqz v4, :cond_6

    .line 452
    .line 453
    sget-object v4, Laazn;->a:Laazm;

    .line 454
    .line 455
    invoke-virtual {v4, p1, v2, v3}, Laazm;->b(Ljava/lang/Object;J)F

    .line 456
    .line 457
    .line 458
    move-result v5

    .line 459
    invoke-static {v5}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 460
    .line 461
    .line 462
    move-result v5

    .line 463
    invoke-virtual {v4, p2, v2, v3}, Laazm;->b(Ljava/lang/Object;J)F

    .line 464
    .line 465
    .line 466
    move-result v2

    .line 467
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 468
    .line 469
    .line 470
    move-result v2

    .line 471
    if-ne v5, v2, :cond_6

    .line 472
    .line 473
    goto :goto_2

    .line 474
    :pswitch_14
    invoke-direct {p0, p1, p2, v1}, Laayl;->I(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 475
    .line 476
    .line 477
    move-result v4

    .line 478
    if-eqz v4, :cond_6

    .line 479
    .line 480
    sget-object v4, Laazn;->a:Laazm;

    .line 481
    .line 482
    invoke-virtual {v4, p1, v2, v3}, Laazm;->a(Ljava/lang/Object;J)D

    .line 483
    .line 484
    .line 485
    move-result-wide v5

    .line 486
    invoke-static {v5, v6}, Ljava/lang/Double;->doubleToLongBits(D)J

    .line 487
    .line 488
    .line 489
    move-result-wide v5

    .line 490
    invoke-virtual {v4, p2, v2, v3}, Laazm;->a(Ljava/lang/Object;J)D

    .line 491
    .line 492
    .line 493
    move-result-wide v2

    .line 494
    invoke-static {v2, v3}, Ljava/lang/Double;->doubleToLongBits(D)J

    .line 495
    .line 496
    .line 497
    move-result-wide v2

    .line 498
    cmp-long v2, v5, v2

    .line 499
    .line 500
    if-nez v2, :cond_6

    .line 501
    .line 502
    :cond_1
    :goto_2
    add-int/lit8 v1, v1, 0x3

    .line 503
    .line 504
    goto/16 :goto_0

    .line 505
    .line 506
    :cond_2
    iget v1, p0, Laayl;->l:I

    .line 507
    .line 508
    :goto_3
    iget-object v2, p0, Laayl;->j:[I

    .line 509
    .line 510
    array-length v4, v2

    .line 511
    if-ge v1, v4, :cond_4

    .line 512
    .line 513
    aget v2, v2, v1

    .line 514
    .line 515
    invoke-direct {p0, p1, p2, v2}, Laayl;->M(Ljava/lang/Object;Ljava/lang/Object;I)Z

    .line 516
    .line 517
    .line 518
    move-result v4

    .line 519
    if-eqz v4, :cond_6

    .line 520
    .line 521
    invoke-direct {p0, p1, v0, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 522
    .line 523
    .line 524
    move-result v4

    .line 525
    if-nez v4, :cond_3

    .line 526
    .line 527
    invoke-direct {p0, v2}, Laayl;->s(I)I

    .line 528
    .line 529
    .line 530
    move-result v2

    .line 531
    and-int/2addr v2, v3

    .line 532
    sget-object v4, Laazn;->a:Laazm;

    .line 533
    .line 534
    int-to-long v5, v2

    .line 535
    invoke-virtual {v4, p1, v5, v6}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 536
    .line 537
    .line 538
    move-result-object v2

    .line 539
    invoke-virtual {v4, p2, v5, v6}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 540
    .line 541
    .line 542
    move-result-object v4

    .line 543
    sget-object v5, Laayy;->a:Laazi;

    .line 544
    .line 545
    invoke-static {v2, v4}, La;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 546
    .line 547
    .line 548
    move-result v2

    .line 549
    if-eqz v2, :cond_6

    .line 550
    .line 551
    :cond_3
    add-int/lit8 v1, v1, 0x1

    .line 552
    .line 553
    goto :goto_3

    .line 554
    :cond_4
    move-object v1, p1

    .line 555
    check-cast v1, Laaxe;

    .line 556
    .line 557
    iget-object v1, v1, Laaxe;->cR:Laazj;

    .line 558
    .line 559
    move-object v2, p2

    .line 560
    check-cast v2, Laaxe;

    .line 561
    .line 562
    iget-object v2, v2, Laaxe;->cR:Laazj;

    .line 563
    .line 564
    invoke-virtual {v1, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 565
    .line 566
    .line 567
    move-result v1

    .line 568
    if-eqz v1, :cond_6

    .line 569
    .line 570
    iget-boolean p0, p0, Laayl;->h:Z

    .line 571
    .line 572
    if-eqz p0, :cond_5

    .line 573
    .line 574
    check-cast p1, Laaxc;

    .line 575
    .line 576
    iget-object p0, p1, Laaxc;->w:Laawv;

    .line 577
    .line 578
    check-cast p2, Laaxc;

    .line 579
    .line 580
    iget-object p1, p2, Laaxc;->w:Laawv;

    .line 581
    .line 582
    invoke-virtual {p0, p1}, Laawv;->equals(Ljava/lang/Object;)Z

    .line 583
    .line 584
    .line 585
    move-result v0

    .line 586
    goto :goto_4

    .line 587
    :cond_5
    const/4 v0, 0x1

    .line 588
    :cond_6
    :goto_4
    return v0

    .line 589
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final l(Ljava/lang/Object;)Z
    .locals 13

    .line 1
    const/4 v0, 0x0

    .line 2
    const v1, 0xfffff

    .line 3
    .line 4
    .line 5
    move v2, v0

    .line 6
    move v4, v2

    .line 7
    move v3, v1

    .line 8
    :goto_0
    iget v5, p0, Laayl;->k:I

    .line 9
    .line 10
    const/4 v6, 0x1

    .line 11
    if-ge v2, v5, :cond_8

    .line 12
    .line 13
    iget-object v5, p0, Laayl;->j:[I

    .line 14
    .line 15
    aget v9, v5, v2

    .line 16
    .line 17
    invoke-direct {p0, v9}, Laayl;->s(I)I

    .line 18
    .line 19
    .line 20
    move-result v5

    .line 21
    iget-object v7, p0, Laayl;->c:[I

    .line 22
    .line 23
    add-int/lit8 v8, v9, 0x2

    .line 24
    .line 25
    aget v7, v7, v8

    .line 26
    .line 27
    and-int v8, v7, v1

    .line 28
    .line 29
    ushr-int/lit8 v7, v7, 0x14

    .line 30
    .line 31
    shl-int v12, v6, v7

    .line 32
    .line 33
    if-eq v8, v3, :cond_1

    .line 34
    .line 35
    if-eq v8, v1, :cond_0

    .line 36
    .line 37
    int-to-long v3, v8

    .line 38
    sget-object v6, Laayl;->b:Lsun/misc/Unsafe;

    .line 39
    .line 40
    invoke-virtual {v6, p1, v3, v4}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    :cond_0
    move v11, v4

    .line 45
    move v10, v8

    .line 46
    goto :goto_1

    .line 47
    :cond_1
    move v10, v3

    .line 48
    move v11, v4

    .line 49
    :goto_1
    const/high16 v3, 0x10000000

    .line 50
    .line 51
    and-int/2addr v3, v5

    .line 52
    move-object v7, p0

    .line 53
    move-object v8, p1

    .line 54
    if-eqz v3, :cond_2

    .line 55
    .line 56
    invoke-direct/range {v7 .. v12}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_a

    .line 61
    .line 62
    :cond_2
    ushr-int/lit8 p0, v5, 0x14

    .line 63
    .line 64
    and-int/lit16 p0, p0, 0xff

    .line 65
    .line 66
    const/16 p1, 0x9

    .line 67
    .line 68
    if-eq p0, p1, :cond_6

    .line 69
    .line 70
    const/16 p1, 0x11

    .line 71
    .line 72
    if-eq p0, p1, :cond_6

    .line 73
    .line 74
    const/16 p1, 0x1b

    .line 75
    .line 76
    if-eq p0, p1, :cond_5

    .line 77
    .line 78
    const/16 p1, 0x3c

    .line 79
    .line 80
    if-eq p0, p1, :cond_4

    .line 81
    .line 82
    const/16 p1, 0x44

    .line 83
    .line 84
    if-eq p0, p1, :cond_4

    .line 85
    .line 86
    const/16 p1, 0x31

    .line 87
    .line 88
    if-eq p0, p1, :cond_5

    .line 89
    .line 90
    const/16 p1, 0x32

    .line 91
    .line 92
    if-ne p0, p1, :cond_7

    .line 93
    .line 94
    and-int/2addr v5, v1

    .line 95
    int-to-long p0, v5

    .line 96
    sget-object v3, Laazn;->a:Laazm;

    .line 97
    .line 98
    invoke-virtual {v3, v8, p0, p1}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    check-cast p0, Laayf;

    .line 103
    .line 104
    invoke-interface {p0}, Ljava/util/Map;->isEmpty()Z

    .line 105
    .line 106
    .line 107
    move-result p1

    .line 108
    if-nez p1, :cond_7

    .line 109
    .line 110
    invoke-direct {v7, v9}, Laayl;->x(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    check-cast p1, Lzxb;

    .line 115
    .line 116
    iget-object p1, p1, Lzxb;->a:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p1, Laegx;

    .line 119
    .line 120
    iget-object p1, p1, Laegx;->b:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p1, Laazq;

    .line 123
    .line 124
    iget-object p1, p1, Laazq;->s:Laazr;

    .line 125
    .line 126
    sget-object v3, Laazr;->i:Laazr;

    .line 127
    .line 128
    if-ne p1, v3, :cond_7

    .line 129
    .line 130
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    const/4 p1, 0x0

    .line 139
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 140
    .line 141
    .line 142
    move-result v3

    .line 143
    if-eqz v3, :cond_7

    .line 144
    .line 145
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    if-nez p1, :cond_3

    .line 150
    .line 151
    sget-object p1, Laayq;->a:Laayq;

    .line 152
    .line 153
    move-object v4, v3

    .line 154
    check-cast v4, Laaxe;

    .line 155
    .line 156
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    invoke-virtual {p1, v4}, Laayq;->b(Ljava/lang/Class;)Laayx;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    :cond_3
    invoke-interface {p1, v3}, Laayx;->l(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    move-result v3

    .line 168
    if-eqz v3, :cond_a

    .line 169
    .line 170
    goto :goto_2

    .line 171
    :cond_4
    invoke-direct {v7, v9}, Laayl;->n(I)I

    .line 172
    .line 173
    .line 174
    move-result p0

    .line 175
    invoke-direct {v7, v8, p0, v9}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 176
    .line 177
    .line 178
    move-result p0

    .line 179
    if-eqz p0, :cond_7

    .line 180
    .line 181
    and-int/2addr v5, v1

    .line 182
    invoke-direct {v7, v9}, Laayl;->w(I)Laayx;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    int-to-long v3, v5

    .line 187
    sget-object p1, Laazn;->a:Laazm;

    .line 188
    .line 189
    invoke-virtual {p1, v8, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object p1

    .line 193
    invoke-interface {p0, p1}, Laayx;->l(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result p0

    .line 197
    if-nez p0, :cond_7

    .line 198
    .line 199
    goto :goto_4

    .line 200
    :cond_5
    and-int/2addr v5, v1

    .line 201
    int-to-long p0, v5

    .line 202
    sget-object v3, Laazn;->a:Laazm;

    .line 203
    .line 204
    invoke-virtual {v3, v8, p0, p1}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    check-cast p0, Ljava/util/List;

    .line 209
    .line 210
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 211
    .line 212
    .line 213
    move-result p1

    .line 214
    if-nez p1, :cond_7

    .line 215
    .line 216
    invoke-direct {v7, v9}, Laayl;->w(I)Laayx;

    .line 217
    .line 218
    .line 219
    move-result-object p1

    .line 220
    move v3, v0

    .line 221
    :goto_3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 222
    .line 223
    .line 224
    move-result v4

    .line 225
    if-ge v3, v4, :cond_7

    .line 226
    .line 227
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    move-result-object v4

    .line 231
    invoke-interface {p1, v4}, Laayx;->l(Ljava/lang/Object;)Z

    .line 232
    .line 233
    .line 234
    move-result v4

    .line 235
    if-eqz v4, :cond_a

    .line 236
    .line 237
    add-int/lit8 v3, v3, 0x1

    .line 238
    .line 239
    goto :goto_3

    .line 240
    :cond_6
    invoke-direct/range {v7 .. v12}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 241
    .line 242
    .line 243
    move-result p0

    .line 244
    if-eqz p0, :cond_7

    .line 245
    .line 246
    and-int/2addr v5, v1

    .line 247
    invoke-direct {v7, v9}, Laayl;->w(I)Laayx;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    int-to-long v3, v5

    .line 252
    sget-object p1, Laazn;->a:Laazm;

    .line 253
    .line 254
    invoke-virtual {p1, v8, v3, v4}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object p1

    .line 258
    invoke-interface {p0, p1}, Laayx;->l(Ljava/lang/Object;)Z

    .line 259
    .line 260
    .line 261
    move-result p0

    .line 262
    if-eqz p0, :cond_a

    .line 263
    .line 264
    :cond_7
    add-int/lit8 v2, v2, 0x1

    .line 265
    .line 266
    move-object p0, v7

    .line 267
    move-object p1, v8

    .line 268
    move v3, v10

    .line 269
    move v4, v11

    .line 270
    goto/16 :goto_0

    .line 271
    .line 272
    :cond_8
    move-object v7, p0

    .line 273
    move-object v8, p1

    .line 274
    iget-boolean p0, v7, Laayl;->h:Z

    .line 275
    .line 276
    if-eqz p0, :cond_9

    .line 277
    .line 278
    move-object p1, v8

    .line 279
    check-cast p1, Laaxc;

    .line 280
    .line 281
    iget-object p0, p1, Laaxc;->w:Laawv;

    .line 282
    .line 283
    invoke-virtual {p0}, Laawv;->h()Z

    .line 284
    .line 285
    .line 286
    move-result p0

    .line 287
    if-eqz p0, :cond_a

    .line 288
    .line 289
    :cond_9
    move v0, v6

    .line 290
    :cond_a
    :goto_4
    return v0
.end method

.method public final m(Ljava/lang/Object;Lzxb;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v6, p2

    .line 6
    .line 7
    iget-boolean v2, v0, Laayl;->h:Z

    .line 8
    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    invoke-static {v1}, Laatr;->a(Ljava/lang/Object;)Laawv;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-virtual {v2}, Laawv;->g()Z

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-nez v3, :cond_0

    .line 20
    .line 21
    invoke-virtual {v2}, Laawv;->d()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Ljava/util/Map$Entry;

    .line 30
    .line 31
    move-object v8, v2

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/4 v3, 0x0

    .line 34
    const/4 v8, 0x0

    .line 35
    :goto_0
    iget-object v9, v0, Laayl;->c:[I

    .line 36
    .line 37
    sget-object v10, Laayl;->b:Lsun/misc/Unsafe;

    .line 38
    .line 39
    const v11, 0xfffff

    .line 40
    .line 41
    .line 42
    move v4, v11

    .line 43
    const/4 v2, 0x0

    .line 44
    const/4 v5, 0x0

    .line 45
    :goto_1
    array-length v13, v9

    .line 46
    if-ge v2, v13, :cond_a

    .line 47
    .line 48
    invoke-direct {v0, v2}, Laayl;->s(I)I

    .line 49
    .line 50
    .line 51
    move-result v13

    .line 52
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 53
    .line 54
    .line 55
    move-result v14

    .line 56
    ushr-int/lit8 v15, v13, 0x14

    .line 57
    .line 58
    and-int/lit16 v15, v15, 0xff

    .line 59
    .line 60
    const/16 v7, 0x11

    .line 61
    .line 62
    if-gt v15, v7, :cond_3

    .line 63
    .line 64
    add-int/lit8 v7, v2, 0x2

    .line 65
    .line 66
    aget v7, v9, v7

    .line 67
    .line 68
    const/16 v16, 0x1

    .line 69
    .line 70
    and-int v12, v7, v11

    .line 71
    .line 72
    if-eq v12, v4, :cond_2

    .line 73
    .line 74
    if-ne v12, v11, :cond_1

    .line 75
    .line 76
    const/4 v5, 0x0

    .line 77
    goto :goto_2

    .line 78
    :cond_1
    int-to-long v4, v12

    .line 79
    invoke-virtual {v10, v1, v4, v5}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 80
    .line 81
    .line 82
    move-result v4

    .line 83
    move v5, v4

    .line 84
    :goto_2
    move v4, v12

    .line 85
    :cond_2
    ushr-int/lit8 v7, v7, 0x14

    .line 86
    .line 87
    shl-int v7, v16, v7

    .line 88
    .line 89
    move/from16 v19, v7

    .line 90
    .line 91
    move-object v7, v3

    .line 92
    move v3, v4

    .line 93
    move v4, v5

    .line 94
    move/from16 v5, v19

    .line 95
    .line 96
    goto :goto_3

    .line 97
    :cond_3
    const/16 v16, 0x1

    .line 98
    .line 99
    move-object v7, v3

    .line 100
    move v3, v4

    .line 101
    move v4, v5

    .line 102
    const/4 v5, 0x0

    .line 103
    :goto_3
    if-eqz v7, :cond_5

    .line 104
    .line 105
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v12

    .line 109
    check-cast v12, Laaxd;

    .line 110
    .line 111
    iget v12, v12, Laaxd;->a:I

    .line 112
    .line 113
    if-gt v12, v14, :cond_5

    .line 114
    .line 115
    invoke-static {v6, v7}, Laatr;->e(Lzxb;Ljava/util/Map$Entry;)V

    .line 116
    .line 117
    .line 118
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 119
    .line 120
    .line 121
    move-result v7

    .line 122
    if-eqz v7, :cond_4

    .line 123
    .line 124
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v7

    .line 128
    check-cast v7, Ljava/util/Map$Entry;

    .line 129
    .line 130
    goto :goto_4

    .line 131
    :cond_4
    const/4 v7, 0x0

    .line 132
    :goto_4
    goto :goto_3

    .line 133
    :cond_5
    invoke-static {v13}, Laayl;->t(I)J

    .line 134
    .line 135
    .line 136
    move-result-wide v12

    .line 137
    packed-switch v15, :pswitch_data_0

    .line 138
    .line 139
    .line 140
    goto/16 :goto_d

    .line 141
    .line 142
    :pswitch_0
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 143
    .line 144
    .line 145
    move-result v5

    .line 146
    if-eqz v5, :cond_9

    .line 147
    .line 148
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v5

    .line 152
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 153
    .line 154
    .line 155
    move-result-object v12

    .line 156
    invoke-virtual {v6, v14, v5, v12}, Lzxb;->h(ILjava/lang/Object;Laayx;)V

    .line 157
    .line 158
    .line 159
    goto/16 :goto_d

    .line 160
    .line 161
    :pswitch_1
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 162
    .line 163
    .line 164
    move-result v5

    .line 165
    if-eqz v5, :cond_9

    .line 166
    .line 167
    invoke-static {v1, v12, v13}, Laayl;->u(Ljava/lang/Object;J)J

    .line 168
    .line 169
    .line 170
    move-result-wide v12

    .line 171
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->p(IJ)V

    .line 172
    .line 173
    .line 174
    goto/16 :goto_d

    .line 175
    .line 176
    :pswitch_2
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 177
    .line 178
    .line 179
    move-result v5

    .line 180
    if-eqz v5, :cond_9

    .line 181
    .line 182
    invoke-static {v1, v12, v13}, Laayl;->o(Ljava/lang/Object;J)I

    .line 183
    .line 184
    .line 185
    move-result v5

    .line 186
    invoke-virtual {v6, v14, v5}, Lzxb;->o(II)V

    .line 187
    .line 188
    .line 189
    goto/16 :goto_d

    .line 190
    .line 191
    :pswitch_3
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 192
    .line 193
    .line 194
    move-result v5

    .line 195
    if-eqz v5, :cond_9

    .line 196
    .line 197
    invoke-static {v1, v12, v13}, Laayl;->u(Ljava/lang/Object;J)J

    .line 198
    .line 199
    .line 200
    move-result-wide v12

    .line 201
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->n(IJ)V

    .line 202
    .line 203
    .line 204
    goto/16 :goto_d

    .line 205
    .line 206
    :pswitch_4
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 207
    .line 208
    .line 209
    move-result v5

    .line 210
    if-eqz v5, :cond_9

    .line 211
    .line 212
    invoke-static {v1, v12, v13}, Laayl;->o(Ljava/lang/Object;J)I

    .line 213
    .line 214
    .line 215
    move-result v5

    .line 216
    invoke-virtual {v6, v14, v5}, Lzxb;->m(II)V

    .line 217
    .line 218
    .line 219
    goto/16 :goto_d

    .line 220
    .line 221
    :pswitch_5
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 222
    .line 223
    .line 224
    move-result v5

    .line 225
    if-eqz v5, :cond_9

    .line 226
    .line 227
    invoke-static {v1, v12, v13}, Laayl;->o(Ljava/lang/Object;J)I

    .line 228
    .line 229
    .line 230
    move-result v5

    .line 231
    invoke-virtual {v6, v14, v5}, Lzxb;->d(II)V

    .line 232
    .line 233
    .line 234
    goto/16 :goto_d

    .line 235
    .line 236
    :pswitch_6
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 237
    .line 238
    .line 239
    move-result v5

    .line 240
    if-eqz v5, :cond_9

    .line 241
    .line 242
    invoke-static {v1, v12, v13}, Laayl;->o(Ljava/lang/Object;J)I

    .line 243
    .line 244
    .line 245
    move-result v5

    .line 246
    invoke-virtual {v6, v14, v5}, Lzxb;->r(II)V

    .line 247
    .line 248
    .line 249
    goto/16 :goto_d

    .line 250
    .line 251
    :pswitch_7
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 252
    .line 253
    .line 254
    move-result v5

    .line 255
    if-eqz v5, :cond_9

    .line 256
    .line 257
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object v5

    .line 261
    check-cast v5, Laawg;

    .line 262
    .line 263
    invoke-virtual {v6, v14, v5}, Lzxb;->b(ILaawg;)V

    .line 264
    .line 265
    .line 266
    goto/16 :goto_d

    .line 267
    .line 268
    :pswitch_8
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 269
    .line 270
    .line 271
    move-result v5

    .line 272
    if-eqz v5, :cond_9

    .line 273
    .line 274
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v5

    .line 278
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 279
    .line 280
    .line 281
    move-result-object v12

    .line 282
    invoke-virtual {v6, v14, v5, v12}, Lzxb;->k(ILjava/lang/Object;Laayx;)V

    .line 283
    .line 284
    .line 285
    goto/16 :goto_d

    .line 286
    .line 287
    :pswitch_9
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 288
    .line 289
    .line 290
    move-result v5

    .line 291
    if-eqz v5, :cond_9

    .line 292
    .line 293
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v5

    .line 297
    invoke-static {v14, v5, v6}, Laayl;->R(ILjava/lang/Object;Lzxb;)V

    .line 298
    .line 299
    .line 300
    goto/16 :goto_d

    .line 301
    .line 302
    :pswitch_a
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 303
    .line 304
    .line 305
    move-result v5

    .line 306
    if-eqz v5, :cond_9

    .line 307
    .line 308
    sget-object v5, Laazn;->a:Laazm;

    .line 309
    .line 310
    invoke-virtual {v5, v1, v12, v13}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v5

    .line 314
    check-cast v5, Ljava/lang/Boolean;

    .line 315
    .line 316
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 317
    .line 318
    .line 319
    move-result v5

    .line 320
    invoke-virtual {v6, v14, v5}, Lzxb;->a(IZ)V

    .line 321
    .line 322
    .line 323
    goto/16 :goto_d

    .line 324
    .line 325
    :pswitch_b
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 326
    .line 327
    .line 328
    move-result v5

    .line 329
    if-eqz v5, :cond_9

    .line 330
    .line 331
    invoke-static {v1, v12, v13}, Laayl;->o(Ljava/lang/Object;J)I

    .line 332
    .line 333
    .line 334
    move-result v5

    .line 335
    invoke-virtual {v6, v14, v5}, Lzxb;->e(II)V

    .line 336
    .line 337
    .line 338
    goto/16 :goto_d

    .line 339
    .line 340
    :pswitch_c
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 341
    .line 342
    .line 343
    move-result v5

    .line 344
    if-eqz v5, :cond_9

    .line 345
    .line 346
    invoke-static {v1, v12, v13}, Laayl;->u(Ljava/lang/Object;J)J

    .line 347
    .line 348
    .line 349
    move-result-wide v12

    .line 350
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->f(IJ)V

    .line 351
    .line 352
    .line 353
    goto/16 :goto_d

    .line 354
    .line 355
    :pswitch_d
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 356
    .line 357
    .line 358
    move-result v5

    .line 359
    if-eqz v5, :cond_9

    .line 360
    .line 361
    invoke-static {v1, v12, v13}, Laayl;->o(Ljava/lang/Object;J)I

    .line 362
    .line 363
    .line 364
    move-result v5

    .line 365
    invoke-virtual {v6, v14, v5}, Lzxb;->i(II)V

    .line 366
    .line 367
    .line 368
    goto/16 :goto_d

    .line 369
    .line 370
    :pswitch_e
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 371
    .line 372
    .line 373
    move-result v5

    .line 374
    if-eqz v5, :cond_9

    .line 375
    .line 376
    invoke-static {v1, v12, v13}, Laayl;->u(Ljava/lang/Object;J)J

    .line 377
    .line 378
    .line 379
    move-result-wide v12

    .line 380
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->s(IJ)V

    .line 381
    .line 382
    .line 383
    goto/16 :goto_d

    .line 384
    .line 385
    :pswitch_f
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 386
    .line 387
    .line 388
    move-result v5

    .line 389
    if-eqz v5, :cond_9

    .line 390
    .line 391
    invoke-static {v1, v12, v13}, Laayl;->u(Ljava/lang/Object;J)J

    .line 392
    .line 393
    .line 394
    move-result-wide v12

    .line 395
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->j(IJ)V

    .line 396
    .line 397
    .line 398
    goto/16 :goto_d

    .line 399
    .line 400
    :pswitch_10
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 401
    .line 402
    .line 403
    move-result v5

    .line 404
    if-eqz v5, :cond_9

    .line 405
    .line 406
    sget-object v5, Laazn;->a:Laazm;

    .line 407
    .line 408
    invoke-virtual {v5, v1, v12, v13}, Laazm;->i(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v5

    .line 412
    check-cast v5, Ljava/lang/Float;

    .line 413
    .line 414
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 415
    .line 416
    .line 417
    move-result v5

    .line 418
    invoke-virtual {v6, v14, v5}, Lzxb;->g(IF)V

    .line 419
    .line 420
    .line 421
    goto/16 :goto_d

    .line 422
    .line 423
    :pswitch_11
    invoke-direct {v0, v1, v14, v2}, Laayl;->N(Ljava/lang/Object;II)Z

    .line 424
    .line 425
    .line 426
    move-result v5

    .line 427
    if-eqz v5, :cond_9

    .line 428
    .line 429
    invoke-static {v1, v12, v13}, Laazn;->d(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object v5

    .line 433
    check-cast v5, Ljava/lang/Double;

    .line 434
    .line 435
    invoke-virtual {v5}, Ljava/lang/Double;->doubleValue()D

    .line 436
    .line 437
    .line 438
    move-result-wide v12

    .line 439
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->c(ID)V

    .line 440
    .line 441
    .line 442
    goto/16 :goto_d

    .line 443
    .line 444
    :pswitch_12
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 445
    .line 446
    .line 447
    move-result-object v5

    .line 448
    if-eqz v5, :cond_9

    .line 449
    .line 450
    invoke-direct {v0, v2}, Laayl;->x(I)Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    move-result-object v12

    .line 454
    check-cast v12, Lzxb;

    .line 455
    .line 456
    iget-object v12, v12, Lzxb;->a:Ljava/lang/Object;

    .line 457
    .line 458
    iget-object v13, v6, Lzxb;->a:Ljava/lang/Object;

    .line 459
    .line 460
    check-cast v5, Laayf;

    .line 461
    .line 462
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 463
    .line 464
    .line 465
    move-result-object v5

    .line 466
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 467
    .line 468
    .line 469
    move-result-object v5

    .line 470
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 471
    .line 472
    .line 473
    move-result v15

    .line 474
    if-eqz v15, :cond_9

    .line 475
    .line 476
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    move-result-object v15

    .line 480
    check-cast v15, Ljava/util/Map$Entry;

    .line 481
    .line 482
    move-object v11, v13

    .line 483
    check-cast v11, Laawo;

    .line 484
    .line 485
    move/from16 v17, v3

    .line 486
    .line 487
    const/4 v3, 0x2

    .line 488
    invoke-virtual {v11, v14, v3}, Laawo;->t(II)V

    .line 489
    .line 490
    .line 491
    invoke-interface {v15}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    move-result-object v3

    .line 495
    move/from16 v18, v4

    .line 496
    .line 497
    invoke-interface {v15}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 498
    .line 499
    .line 500
    move-result-object v4

    .line 501
    move-object/from16 v16, v5

    .line 502
    .line 503
    move-object v5, v12

    .line 504
    check-cast v5, Laegx;

    .line 505
    .line 506
    invoke-static {v5, v3, v4}, Lzxb;->t(Laegx;Ljava/lang/Object;Ljava/lang/Object;)I

    .line 507
    .line 508
    .line 509
    move-result v3

    .line 510
    invoke-virtual {v11, v3}, Laawo;->v(I)V

    .line 511
    .line 512
    .line 513
    invoke-interface {v15}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 514
    .line 515
    .line 516
    move-result-object v3

    .line 517
    invoke-interface {v15}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 518
    .line 519
    .line 520
    move-result-object v4

    .line 521
    invoke-static {v11, v5, v3, v4}, Lzxb;->u(Laawo;Laegx;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 522
    .line 523
    .line 524
    move-object/from16 v5, v16

    .line 525
    .line 526
    move/from16 v3, v17

    .line 527
    .line 528
    move/from16 v4, v18

    .line 529
    .line 530
    goto :goto_5

    .line 531
    :pswitch_13
    move/from16 v17, v3

    .line 532
    .line 533
    move/from16 v18, v4

    .line 534
    .line 535
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 536
    .line 537
    .line 538
    move-result v3

    .line 539
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 540
    .line 541
    .line 542
    move-result-object v4

    .line 543
    check-cast v4, Ljava/util/List;

    .line 544
    .line 545
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 546
    .line 547
    .line 548
    move-result-object v5

    .line 549
    sget-object v11, Laayy;->a:Laazi;

    .line 550
    .line 551
    if-eqz v4, :cond_8

    .line 552
    .line 553
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 554
    .line 555
    .line 556
    move-result v11

    .line 557
    if-nez v11, :cond_8

    .line 558
    .line 559
    const/4 v11, 0x0

    .line 560
    :goto_6
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 561
    .line 562
    .line 563
    move-result v12

    .line 564
    if-ge v11, v12, :cond_8

    .line 565
    .line 566
    invoke-interface {v4, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 567
    .line 568
    .line 569
    move-result-object v12

    .line 570
    invoke-virtual {v6, v3, v12, v5}, Lzxb;->h(ILjava/lang/Object;Laayx;)V

    .line 571
    .line 572
    .line 573
    add-int/lit8 v11, v11, 0x1

    .line 574
    .line 575
    goto :goto_6

    .line 576
    :pswitch_14
    move/from16 v17, v3

    .line 577
    .line 578
    move/from16 v18, v4

    .line 579
    .line 580
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 581
    .line 582
    .line 583
    move-result v3

    .line 584
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    move-result-object v4

    .line 588
    check-cast v4, Ljava/util/List;

    .line 589
    .line 590
    move/from16 v5, v16

    .line 591
    .line 592
    invoke-static {v3, v4, v6, v5}, Laayy;->q(ILjava/util/List;Lzxb;Z)V

    .line 593
    .line 594
    .line 595
    goto/16 :goto_c

    .line 596
    .line 597
    :pswitch_15
    move/from16 v17, v3

    .line 598
    .line 599
    move/from16 v18, v4

    .line 600
    .line 601
    move/from16 v5, v16

    .line 602
    .line 603
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 604
    .line 605
    .line 606
    move-result v3

    .line 607
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 608
    .line 609
    .line 610
    move-result-object v4

    .line 611
    check-cast v4, Ljava/util/List;

    .line 612
    .line 613
    invoke-static {v3, v4, v6, v5}, Laayy;->p(ILjava/util/List;Lzxb;Z)V

    .line 614
    .line 615
    .line 616
    goto/16 :goto_c

    .line 617
    .line 618
    :pswitch_16
    move/from16 v17, v3

    .line 619
    .line 620
    move/from16 v18, v4

    .line 621
    .line 622
    move/from16 v5, v16

    .line 623
    .line 624
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 625
    .line 626
    .line 627
    move-result v3

    .line 628
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    move-result-object v4

    .line 632
    check-cast v4, Ljava/util/List;

    .line 633
    .line 634
    invoke-static {v3, v4, v6, v5}, Laayy;->u(ILjava/util/List;Lzxb;Z)V

    .line 635
    .line 636
    .line 637
    goto/16 :goto_c

    .line 638
    .line 639
    :pswitch_17
    move/from16 v17, v3

    .line 640
    .line 641
    move/from16 v18, v4

    .line 642
    .line 643
    move/from16 v5, v16

    .line 644
    .line 645
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 646
    .line 647
    .line 648
    move-result v3

    .line 649
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    move-result-object v4

    .line 653
    check-cast v4, Ljava/util/List;

    .line 654
    .line 655
    invoke-static {v3, v4, v6, v5}, Laayy;->t(ILjava/util/List;Lzxb;Z)V

    .line 656
    .line 657
    .line 658
    goto/16 :goto_c

    .line 659
    .line 660
    :pswitch_18
    move/from16 v17, v3

    .line 661
    .line 662
    move/from16 v18, v4

    .line 663
    .line 664
    move/from16 v5, v16

    .line 665
    .line 666
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 667
    .line 668
    .line 669
    move-result v3

    .line 670
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 671
    .line 672
    .line 673
    move-result-object v4

    .line 674
    check-cast v4, Ljava/util/List;

    .line 675
    .line 676
    invoke-static {v3, v4, v6, v5}, Laayy;->s(ILjava/util/List;Lzxb;Z)V

    .line 677
    .line 678
    .line 679
    goto/16 :goto_c

    .line 680
    .line 681
    :pswitch_19
    move/from16 v17, v3

    .line 682
    .line 683
    move/from16 v18, v4

    .line 684
    .line 685
    move/from16 v5, v16

    .line 686
    .line 687
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 688
    .line 689
    .line 690
    move-result v3

    .line 691
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    move-result-object v4

    .line 695
    check-cast v4, Ljava/util/List;

    .line 696
    .line 697
    invoke-static {v3, v4, v6, v5}, Laayy;->r(ILjava/util/List;Lzxb;Z)V

    .line 698
    .line 699
    .line 700
    goto/16 :goto_c

    .line 701
    .line 702
    :pswitch_1a
    move/from16 v17, v3

    .line 703
    .line 704
    move/from16 v18, v4

    .line 705
    .line 706
    move/from16 v5, v16

    .line 707
    .line 708
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 709
    .line 710
    .line 711
    move-result v3

    .line 712
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    move-result-object v4

    .line 716
    check-cast v4, Ljava/util/List;

    .line 717
    .line 718
    invoke-static {v3, v4, v6, v5}, Laayy;->m(ILjava/util/List;Lzxb;Z)V

    .line 719
    .line 720
    .line 721
    goto/16 :goto_c

    .line 722
    .line 723
    :pswitch_1b
    move/from16 v17, v3

    .line 724
    .line 725
    move/from16 v18, v4

    .line 726
    .line 727
    move/from16 v5, v16

    .line 728
    .line 729
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 730
    .line 731
    .line 732
    move-result v3

    .line 733
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 734
    .line 735
    .line 736
    move-result-object v4

    .line 737
    check-cast v4, Ljava/util/List;

    .line 738
    .line 739
    invoke-static {v3, v4, v6, v5}, Laayy;->t(ILjava/util/List;Lzxb;Z)V

    .line 740
    .line 741
    .line 742
    goto/16 :goto_c

    .line 743
    .line 744
    :pswitch_1c
    move/from16 v17, v3

    .line 745
    .line 746
    move/from16 v18, v4

    .line 747
    .line 748
    move/from16 v5, v16

    .line 749
    .line 750
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 751
    .line 752
    .line 753
    move-result v3

    .line 754
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 755
    .line 756
    .line 757
    move-result-object v4

    .line 758
    check-cast v4, Ljava/util/List;

    .line 759
    .line 760
    invoke-static {v3, v4, v6, v5}, Laayy;->u(ILjava/util/List;Lzxb;Z)V

    .line 761
    .line 762
    .line 763
    goto/16 :goto_c

    .line 764
    .line 765
    :pswitch_1d
    move/from16 v17, v3

    .line 766
    .line 767
    move/from16 v18, v4

    .line 768
    .line 769
    move/from16 v5, v16

    .line 770
    .line 771
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 772
    .line 773
    .line 774
    move-result v3

    .line 775
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 776
    .line 777
    .line 778
    move-result-object v4

    .line 779
    check-cast v4, Ljava/util/List;

    .line 780
    .line 781
    invoke-static {v3, v4, v6, v5}, Laayy;->s(ILjava/util/List;Lzxb;Z)V

    .line 782
    .line 783
    .line 784
    goto/16 :goto_c

    .line 785
    .line 786
    :pswitch_1e
    move/from16 v17, v3

    .line 787
    .line 788
    move/from16 v18, v4

    .line 789
    .line 790
    move/from16 v5, v16

    .line 791
    .line 792
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 793
    .line 794
    .line 795
    move-result v3

    .line 796
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 797
    .line 798
    .line 799
    move-result-object v4

    .line 800
    check-cast v4, Ljava/util/List;

    .line 801
    .line 802
    invoke-static {v3, v4, v6, v5}, Laayy;->v(ILjava/util/List;Lzxb;Z)V

    .line 803
    .line 804
    .line 805
    goto/16 :goto_c

    .line 806
    .line 807
    :pswitch_1f
    move/from16 v17, v3

    .line 808
    .line 809
    move/from16 v18, v4

    .line 810
    .line 811
    move/from16 v5, v16

    .line 812
    .line 813
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 814
    .line 815
    .line 816
    move-result v3

    .line 817
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 818
    .line 819
    .line 820
    move-result-object v4

    .line 821
    check-cast v4, Ljava/util/List;

    .line 822
    .line 823
    invoke-static {v3, v4, v6, v5}, Laayy;->v(ILjava/util/List;Lzxb;Z)V

    .line 824
    .line 825
    .line 826
    goto/16 :goto_c

    .line 827
    .line 828
    :pswitch_20
    move/from16 v17, v3

    .line 829
    .line 830
    move/from16 v18, v4

    .line 831
    .line 832
    move/from16 v5, v16

    .line 833
    .line 834
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 835
    .line 836
    .line 837
    move-result v3

    .line 838
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 839
    .line 840
    .line 841
    move-result-object v4

    .line 842
    check-cast v4, Ljava/util/List;

    .line 843
    .line 844
    invoke-static {v3, v4, v6, v5}, Laayy;->o(ILjava/util/List;Lzxb;Z)V

    .line 845
    .line 846
    .line 847
    goto/16 :goto_c

    .line 848
    .line 849
    :pswitch_21
    move/from16 v17, v3

    .line 850
    .line 851
    move/from16 v18, v4

    .line 852
    .line 853
    move/from16 v5, v16

    .line 854
    .line 855
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 856
    .line 857
    .line 858
    move-result v3

    .line 859
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 860
    .line 861
    .line 862
    move-result-object v4

    .line 863
    check-cast v4, Ljava/util/List;

    .line 864
    .line 865
    invoke-static {v3, v4, v6, v5}, Laayy;->n(ILjava/util/List;Lzxb;Z)V

    .line 866
    .line 867
    .line 868
    goto/16 :goto_c

    .line 869
    .line 870
    :pswitch_22
    move/from16 v17, v3

    .line 871
    .line 872
    move/from16 v18, v4

    .line 873
    .line 874
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 875
    .line 876
    .line 877
    move-result v3

    .line 878
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 879
    .line 880
    .line 881
    move-result-object v4

    .line 882
    check-cast v4, Ljava/util/List;

    .line 883
    .line 884
    const/4 v5, 0x0

    .line 885
    invoke-static {v3, v4, v6, v5}, Laayy;->q(ILjava/util/List;Lzxb;Z)V

    .line 886
    .line 887
    .line 888
    goto/16 :goto_c

    .line 889
    .line 890
    :pswitch_23
    move/from16 v17, v3

    .line 891
    .line 892
    move/from16 v18, v4

    .line 893
    .line 894
    const/4 v5, 0x0

    .line 895
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 896
    .line 897
    .line 898
    move-result v3

    .line 899
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 900
    .line 901
    .line 902
    move-result-object v4

    .line 903
    check-cast v4, Ljava/util/List;

    .line 904
    .line 905
    invoke-static {v3, v4, v6, v5}, Laayy;->p(ILjava/util/List;Lzxb;Z)V

    .line 906
    .line 907
    .line 908
    goto/16 :goto_c

    .line 909
    .line 910
    :pswitch_24
    move/from16 v17, v3

    .line 911
    .line 912
    move/from16 v18, v4

    .line 913
    .line 914
    const/4 v5, 0x0

    .line 915
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 916
    .line 917
    .line 918
    move-result v3

    .line 919
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 920
    .line 921
    .line 922
    move-result-object v4

    .line 923
    check-cast v4, Ljava/util/List;

    .line 924
    .line 925
    invoke-static {v3, v4, v6, v5}, Laayy;->u(ILjava/util/List;Lzxb;Z)V

    .line 926
    .line 927
    .line 928
    goto/16 :goto_c

    .line 929
    .line 930
    :pswitch_25
    move/from16 v17, v3

    .line 931
    .line 932
    move/from16 v18, v4

    .line 933
    .line 934
    const/4 v5, 0x0

    .line 935
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 936
    .line 937
    .line 938
    move-result v3

    .line 939
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 940
    .line 941
    .line 942
    move-result-object v4

    .line 943
    check-cast v4, Ljava/util/List;

    .line 944
    .line 945
    invoke-static {v3, v4, v6, v5}, Laayy;->t(ILjava/util/List;Lzxb;Z)V

    .line 946
    .line 947
    .line 948
    goto/16 :goto_c

    .line 949
    .line 950
    :pswitch_26
    move/from16 v17, v3

    .line 951
    .line 952
    move/from16 v18, v4

    .line 953
    .line 954
    const/4 v5, 0x0

    .line 955
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 956
    .line 957
    .line 958
    move-result v3

    .line 959
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 960
    .line 961
    .line 962
    move-result-object v4

    .line 963
    check-cast v4, Ljava/util/List;

    .line 964
    .line 965
    invoke-static {v3, v4, v6, v5}, Laayy;->s(ILjava/util/List;Lzxb;Z)V

    .line 966
    .line 967
    .line 968
    goto/16 :goto_c

    .line 969
    .line 970
    :pswitch_27
    move/from16 v17, v3

    .line 971
    .line 972
    move/from16 v18, v4

    .line 973
    .line 974
    const/4 v5, 0x0

    .line 975
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 976
    .line 977
    .line 978
    move-result v3

    .line 979
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 980
    .line 981
    .line 982
    move-result-object v4

    .line 983
    check-cast v4, Ljava/util/List;

    .line 984
    .line 985
    invoke-static {v3, v4, v6, v5}, Laayy;->r(ILjava/util/List;Lzxb;Z)V

    .line 986
    .line 987
    .line 988
    goto/16 :goto_c

    .line 989
    .line 990
    :pswitch_28
    move/from16 v17, v3

    .line 991
    .line 992
    move/from16 v18, v4

    .line 993
    .line 994
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 995
    .line 996
    .line 997
    move-result v3

    .line 998
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 999
    .line 1000
    .line 1001
    move-result-object v4

    .line 1002
    check-cast v4, Ljava/util/List;

    .line 1003
    .line 1004
    sget-object v5, Laayy;->a:Laazi;

    .line 1005
    .line 1006
    if-eqz v4, :cond_8

    .line 1007
    .line 1008
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 1009
    .line 1010
    .line 1011
    move-result v5

    .line 1012
    if-nez v5, :cond_8

    .line 1013
    .line 1014
    const/4 v5, 0x0

    .line 1015
    :goto_7
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1016
    .line 1017
    .line 1018
    move-result v11

    .line 1019
    if-ge v5, v11, :cond_8

    .line 1020
    .line 1021
    iget-object v11, v6, Lzxb;->a:Ljava/lang/Object;

    .line 1022
    .line 1023
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1024
    .line 1025
    .line 1026
    move-result-object v12

    .line 1027
    check-cast v12, Laawg;

    .line 1028
    .line 1029
    check-cast v11, Laawo;

    .line 1030
    .line 1031
    invoke-virtual {v11, v3, v12}, Laawo;->g(ILaawg;)V

    .line 1032
    .line 1033
    .line 1034
    add-int/lit8 v5, v5, 0x1

    .line 1035
    .line 1036
    goto :goto_7

    .line 1037
    :pswitch_29
    move/from16 v17, v3

    .line 1038
    .line 1039
    move/from16 v18, v4

    .line 1040
    .line 1041
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1042
    .line 1043
    .line 1044
    move-result v3

    .line 1045
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1046
    .line 1047
    .line 1048
    move-result-object v4

    .line 1049
    check-cast v4, Ljava/util/List;

    .line 1050
    .line 1051
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v5

    .line 1055
    sget-object v11, Laayy;->a:Laazi;

    .line 1056
    .line 1057
    if-eqz v4, :cond_8

    .line 1058
    .line 1059
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 1060
    .line 1061
    .line 1062
    move-result v11

    .line 1063
    if-nez v11, :cond_8

    .line 1064
    .line 1065
    const/4 v11, 0x0

    .line 1066
    :goto_8
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1067
    .line 1068
    .line 1069
    move-result v12

    .line 1070
    if-ge v11, v12, :cond_8

    .line 1071
    .line 1072
    invoke-interface {v4, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1073
    .line 1074
    .line 1075
    move-result-object v12

    .line 1076
    invoke-virtual {v6, v3, v12, v5}, Lzxb;->k(ILjava/lang/Object;Laayx;)V

    .line 1077
    .line 1078
    .line 1079
    add-int/lit8 v11, v11, 0x1

    .line 1080
    .line 1081
    goto :goto_8

    .line 1082
    :pswitch_2a
    move/from16 v17, v3

    .line 1083
    .line 1084
    move/from16 v18, v4

    .line 1085
    .line 1086
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1087
    .line 1088
    .line 1089
    move-result v3

    .line 1090
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1091
    .line 1092
    .line 1093
    move-result-object v4

    .line 1094
    check-cast v4, Ljava/util/List;

    .line 1095
    .line 1096
    sget-object v5, Laayy;->a:Laazi;

    .line 1097
    .line 1098
    if-eqz v4, :cond_8

    .line 1099
    .line 1100
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 1101
    .line 1102
    .line 1103
    move-result v5

    .line 1104
    if-nez v5, :cond_8

    .line 1105
    .line 1106
    instance-of v5, v4, Laayd;

    .line 1107
    .line 1108
    if-eqz v5, :cond_7

    .line 1109
    .line 1110
    move-object v5, v4

    .line 1111
    check-cast v5, Laayd;

    .line 1112
    .line 1113
    const/4 v11, 0x0

    .line 1114
    :goto_9
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1115
    .line 1116
    .line 1117
    move-result v12

    .line 1118
    if-ge v11, v12, :cond_8

    .line 1119
    .line 1120
    invoke-interface {v5}, Laayd;->c()Ljava/lang/Object;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v12

    .line 1124
    instance-of v13, v12, Ljava/lang/String;

    .line 1125
    .line 1126
    if-eqz v13, :cond_6

    .line 1127
    .line 1128
    iget-object v13, v6, Lzxb;->a:Ljava/lang/Object;

    .line 1129
    .line 1130
    check-cast v12, Ljava/lang/String;

    .line 1131
    .line 1132
    check-cast v13, Laawo;

    .line 1133
    .line 1134
    invoke-virtual {v13, v3, v12}, Laawo;->r(ILjava/lang/String;)V

    .line 1135
    .line 1136
    .line 1137
    goto :goto_a

    .line 1138
    :cond_6
    iget-object v13, v6, Lzxb;->a:Ljava/lang/Object;

    .line 1139
    .line 1140
    check-cast v12, Laawg;

    .line 1141
    .line 1142
    check-cast v13, Laawo;

    .line 1143
    .line 1144
    invoke-virtual {v13, v3, v12}, Laawo;->g(ILaawg;)V

    .line 1145
    .line 1146
    .line 1147
    :goto_a
    add-int/lit8 v11, v11, 0x1

    .line 1148
    .line 1149
    goto :goto_9

    .line 1150
    :cond_7
    const/4 v5, 0x0

    .line 1151
    :goto_b
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1152
    .line 1153
    .line 1154
    move-result v11

    .line 1155
    if-ge v5, v11, :cond_8

    .line 1156
    .line 1157
    iget-object v11, v6, Lzxb;->a:Ljava/lang/Object;

    .line 1158
    .line 1159
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1160
    .line 1161
    .line 1162
    move-result-object v12

    .line 1163
    check-cast v12, Ljava/lang/String;

    .line 1164
    .line 1165
    check-cast v11, Laawo;

    .line 1166
    .line 1167
    invoke-virtual {v11, v3, v12}, Laawo;->r(ILjava/lang/String;)V

    .line 1168
    .line 1169
    .line 1170
    add-int/lit8 v5, v5, 0x1

    .line 1171
    .line 1172
    goto :goto_b

    .line 1173
    :pswitch_2b
    move/from16 v17, v3

    .line 1174
    .line 1175
    move/from16 v18, v4

    .line 1176
    .line 1177
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1178
    .line 1179
    .line 1180
    move-result v3

    .line 1181
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1182
    .line 1183
    .line 1184
    move-result-object v4

    .line 1185
    check-cast v4, Ljava/util/List;

    .line 1186
    .line 1187
    const/4 v11, 0x0

    .line 1188
    invoke-static {v3, v4, v6, v11}, Laayy;->m(ILjava/util/List;Lzxb;Z)V

    .line 1189
    .line 1190
    .line 1191
    goto/16 :goto_c

    .line 1192
    .line 1193
    :pswitch_2c
    move/from16 v17, v3

    .line 1194
    .line 1195
    move/from16 v18, v4

    .line 1196
    .line 1197
    const/4 v11, 0x0

    .line 1198
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1199
    .line 1200
    .line 1201
    move-result v3

    .line 1202
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1203
    .line 1204
    .line 1205
    move-result-object v4

    .line 1206
    check-cast v4, Ljava/util/List;

    .line 1207
    .line 1208
    invoke-static {v3, v4, v6, v11}, Laayy;->t(ILjava/util/List;Lzxb;Z)V

    .line 1209
    .line 1210
    .line 1211
    goto/16 :goto_c

    .line 1212
    .line 1213
    :pswitch_2d
    move/from16 v17, v3

    .line 1214
    .line 1215
    move/from16 v18, v4

    .line 1216
    .line 1217
    const/4 v11, 0x0

    .line 1218
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1219
    .line 1220
    .line 1221
    move-result v3

    .line 1222
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1223
    .line 1224
    .line 1225
    move-result-object v4

    .line 1226
    check-cast v4, Ljava/util/List;

    .line 1227
    .line 1228
    invoke-static {v3, v4, v6, v11}, Laayy;->u(ILjava/util/List;Lzxb;Z)V

    .line 1229
    .line 1230
    .line 1231
    goto :goto_c

    .line 1232
    :pswitch_2e
    move/from16 v17, v3

    .line 1233
    .line 1234
    move/from16 v18, v4

    .line 1235
    .line 1236
    const/4 v11, 0x0

    .line 1237
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1238
    .line 1239
    .line 1240
    move-result v3

    .line 1241
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1242
    .line 1243
    .line 1244
    move-result-object v4

    .line 1245
    check-cast v4, Ljava/util/List;

    .line 1246
    .line 1247
    invoke-static {v3, v4, v6, v11}, Laayy;->s(ILjava/util/List;Lzxb;Z)V

    .line 1248
    .line 1249
    .line 1250
    goto :goto_c

    .line 1251
    :pswitch_2f
    move/from16 v17, v3

    .line 1252
    .line 1253
    move/from16 v18, v4

    .line 1254
    .line 1255
    const/4 v11, 0x0

    .line 1256
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1257
    .line 1258
    .line 1259
    move-result v3

    .line 1260
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1261
    .line 1262
    .line 1263
    move-result-object v4

    .line 1264
    check-cast v4, Ljava/util/List;

    .line 1265
    .line 1266
    invoke-static {v3, v4, v6, v11}, Laayy;->v(ILjava/util/List;Lzxb;Z)V

    .line 1267
    .line 1268
    .line 1269
    goto :goto_c

    .line 1270
    :pswitch_30
    move/from16 v17, v3

    .line 1271
    .line 1272
    move/from16 v18, v4

    .line 1273
    .line 1274
    const/4 v11, 0x0

    .line 1275
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1276
    .line 1277
    .line 1278
    move-result v3

    .line 1279
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1280
    .line 1281
    .line 1282
    move-result-object v4

    .line 1283
    check-cast v4, Ljava/util/List;

    .line 1284
    .line 1285
    invoke-static {v3, v4, v6, v11}, Laayy;->v(ILjava/util/List;Lzxb;Z)V

    .line 1286
    .line 1287
    .line 1288
    goto :goto_c

    .line 1289
    :pswitch_31
    move/from16 v17, v3

    .line 1290
    .line 1291
    move/from16 v18, v4

    .line 1292
    .line 1293
    const/4 v11, 0x0

    .line 1294
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1295
    .line 1296
    .line 1297
    move-result v3

    .line 1298
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1299
    .line 1300
    .line 1301
    move-result-object v4

    .line 1302
    check-cast v4, Ljava/util/List;

    .line 1303
    .line 1304
    invoke-static {v3, v4, v6, v11}, Laayy;->o(ILjava/util/List;Lzxb;Z)V

    .line 1305
    .line 1306
    .line 1307
    goto :goto_c

    .line 1308
    :pswitch_32
    move/from16 v17, v3

    .line 1309
    .line 1310
    move/from16 v18, v4

    .line 1311
    .line 1312
    const/4 v11, 0x0

    .line 1313
    invoke-direct {v0, v2}, Laayl;->n(I)I

    .line 1314
    .line 1315
    .line 1316
    move-result v3

    .line 1317
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1318
    .line 1319
    .line 1320
    move-result-object v4

    .line 1321
    check-cast v4, Ljava/util/List;

    .line 1322
    .line 1323
    invoke-static {v3, v4, v6, v11}, Laayy;->n(ILjava/util/List;Lzxb;Z)V

    .line 1324
    .line 1325
    .line 1326
    :cond_8
    :goto_c
    move/from16 v3, v17

    .line 1327
    .line 1328
    move/from16 v4, v18

    .line 1329
    .line 1330
    goto/16 :goto_d

    .line 1331
    .line 1332
    :pswitch_33
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1333
    .line 1334
    .line 1335
    move-result v5

    .line 1336
    if-eqz v5, :cond_9

    .line 1337
    .line 1338
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1339
    .line 1340
    .line 1341
    move-result-object v5

    .line 1342
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v12

    .line 1346
    invoke-virtual {v6, v14, v5, v12}, Lzxb;->h(ILjava/lang/Object;Laayx;)V

    .line 1347
    .line 1348
    .line 1349
    goto/16 :goto_d

    .line 1350
    .line 1351
    :pswitch_34
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1352
    .line 1353
    .line 1354
    move-result v5

    .line 1355
    if-eqz v5, :cond_9

    .line 1356
    .line 1357
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1358
    .line 1359
    .line 1360
    move-result-wide v12

    .line 1361
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->p(IJ)V

    .line 1362
    .line 1363
    .line 1364
    goto/16 :goto_d

    .line 1365
    .line 1366
    :pswitch_35
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1367
    .line 1368
    .line 1369
    move-result v5

    .line 1370
    if-eqz v5, :cond_9

    .line 1371
    .line 1372
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1373
    .line 1374
    .line 1375
    move-result v0

    .line 1376
    invoke-virtual {v6, v14, v0}, Lzxb;->o(II)V

    .line 1377
    .line 1378
    .line 1379
    goto/16 :goto_d

    .line 1380
    .line 1381
    :pswitch_36
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1382
    .line 1383
    .line 1384
    move-result v5

    .line 1385
    if-eqz v5, :cond_9

    .line 1386
    .line 1387
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1388
    .line 1389
    .line 1390
    move-result-wide v12

    .line 1391
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->n(IJ)V

    .line 1392
    .line 1393
    .line 1394
    goto/16 :goto_d

    .line 1395
    .line 1396
    :pswitch_37
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1397
    .line 1398
    .line 1399
    move-result v5

    .line 1400
    if-eqz v5, :cond_9

    .line 1401
    .line 1402
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1403
    .line 1404
    .line 1405
    move-result v0

    .line 1406
    invoke-virtual {v6, v14, v0}, Lzxb;->m(II)V

    .line 1407
    .line 1408
    .line 1409
    goto/16 :goto_d

    .line 1410
    .line 1411
    :pswitch_38
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1412
    .line 1413
    .line 1414
    move-result v5

    .line 1415
    if-eqz v5, :cond_9

    .line 1416
    .line 1417
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1418
    .line 1419
    .line 1420
    move-result v0

    .line 1421
    invoke-virtual {v6, v14, v0}, Lzxb;->d(II)V

    .line 1422
    .line 1423
    .line 1424
    goto/16 :goto_d

    .line 1425
    .line 1426
    :pswitch_39
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1427
    .line 1428
    .line 1429
    move-result v5

    .line 1430
    if-eqz v5, :cond_9

    .line 1431
    .line 1432
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1433
    .line 1434
    .line 1435
    move-result v0

    .line 1436
    invoke-virtual {v6, v14, v0}, Lzxb;->r(II)V

    .line 1437
    .line 1438
    .line 1439
    goto/16 :goto_d

    .line 1440
    .line 1441
    :pswitch_3a
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1442
    .line 1443
    .line 1444
    move-result v5

    .line 1445
    if-eqz v5, :cond_9

    .line 1446
    .line 1447
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1448
    .line 1449
    .line 1450
    move-result-object v0

    .line 1451
    check-cast v0, Laawg;

    .line 1452
    .line 1453
    invoke-virtual {v6, v14, v0}, Lzxb;->b(ILaawg;)V

    .line 1454
    .line 1455
    .line 1456
    goto/16 :goto_d

    .line 1457
    .line 1458
    :pswitch_3b
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1459
    .line 1460
    .line 1461
    move-result v5

    .line 1462
    if-eqz v5, :cond_9

    .line 1463
    .line 1464
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1465
    .line 1466
    .line 1467
    move-result-object v5

    .line 1468
    invoke-direct {v0, v2}, Laayl;->w(I)Laayx;

    .line 1469
    .line 1470
    .line 1471
    move-result-object v12

    .line 1472
    invoke-virtual {v6, v14, v5, v12}, Lzxb;->k(ILjava/lang/Object;Laayx;)V

    .line 1473
    .line 1474
    .line 1475
    goto/16 :goto_d

    .line 1476
    .line 1477
    :pswitch_3c
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1478
    .line 1479
    .line 1480
    move-result v5

    .line 1481
    if-eqz v5, :cond_9

    .line 1482
    .line 1483
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 1484
    .line 1485
    .line 1486
    move-result-object v0

    .line 1487
    invoke-static {v14, v0, v6}, Laayl;->R(ILjava/lang/Object;Lzxb;)V

    .line 1488
    .line 1489
    .line 1490
    goto/16 :goto_d

    .line 1491
    .line 1492
    :pswitch_3d
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1493
    .line 1494
    .line 1495
    move-result v5

    .line 1496
    if-eqz v5, :cond_9

    .line 1497
    .line 1498
    sget-object v0, Laazn;->a:Laazm;

    .line 1499
    .line 1500
    invoke-virtual {v0, v1, v12, v13}, Laazm;->f(Ljava/lang/Object;J)Z

    .line 1501
    .line 1502
    .line 1503
    move-result v0

    .line 1504
    invoke-virtual {v6, v14, v0}, Lzxb;->a(IZ)V

    .line 1505
    .line 1506
    .line 1507
    goto :goto_d

    .line 1508
    :pswitch_3e
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1509
    .line 1510
    .line 1511
    move-result v5

    .line 1512
    if-eqz v5, :cond_9

    .line 1513
    .line 1514
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1515
    .line 1516
    .line 1517
    move-result v0

    .line 1518
    invoke-virtual {v6, v14, v0}, Lzxb;->e(II)V

    .line 1519
    .line 1520
    .line 1521
    goto :goto_d

    .line 1522
    :pswitch_3f
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1523
    .line 1524
    .line 1525
    move-result v5

    .line 1526
    if-eqz v5, :cond_9

    .line 1527
    .line 1528
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1529
    .line 1530
    .line 1531
    move-result-wide v12

    .line 1532
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->f(IJ)V

    .line 1533
    .line 1534
    .line 1535
    goto :goto_d

    .line 1536
    :pswitch_40
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1537
    .line 1538
    .line 1539
    move-result v5

    .line 1540
    if-eqz v5, :cond_9

    .line 1541
    .line 1542
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getInt(Ljava/lang/Object;J)I

    .line 1543
    .line 1544
    .line 1545
    move-result v0

    .line 1546
    invoke-virtual {v6, v14, v0}, Lzxb;->i(II)V

    .line 1547
    .line 1548
    .line 1549
    goto :goto_d

    .line 1550
    :pswitch_41
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1551
    .line 1552
    .line 1553
    move-result v5

    .line 1554
    if-eqz v5, :cond_9

    .line 1555
    .line 1556
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1557
    .line 1558
    .line 1559
    move-result-wide v12

    .line 1560
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->s(IJ)V

    .line 1561
    .line 1562
    .line 1563
    goto :goto_d

    .line 1564
    :pswitch_42
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1565
    .line 1566
    .line 1567
    move-result v5

    .line 1568
    if-eqz v5, :cond_9

    .line 1569
    .line 1570
    invoke-virtual {v10, v1, v12, v13}, Lsun/misc/Unsafe;->getLong(Ljava/lang/Object;J)J

    .line 1571
    .line 1572
    .line 1573
    move-result-wide v12

    .line 1574
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->j(IJ)V

    .line 1575
    .line 1576
    .line 1577
    goto :goto_d

    .line 1578
    :pswitch_43
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1579
    .line 1580
    .line 1581
    move-result v5

    .line 1582
    if-eqz v5, :cond_9

    .line 1583
    .line 1584
    sget-object v0, Laazn;->a:Laazm;

    .line 1585
    .line 1586
    invoke-virtual {v0, v1, v12, v13}, Laazm;->b(Ljava/lang/Object;J)F

    .line 1587
    .line 1588
    .line 1589
    move-result v0

    .line 1590
    invoke-virtual {v6, v14, v0}, Lzxb;->g(IF)V

    .line 1591
    .line 1592
    .line 1593
    goto :goto_d

    .line 1594
    :pswitch_44
    invoke-direct/range {v0 .. v5}, Laayl;->K(Ljava/lang/Object;IIII)Z

    .line 1595
    .line 1596
    .line 1597
    move-result v5

    .line 1598
    if-eqz v5, :cond_9

    .line 1599
    .line 1600
    sget-object v0, Laazn;->a:Laazm;

    .line 1601
    .line 1602
    invoke-virtual {v0, v1, v12, v13}, Laazm;->a(Ljava/lang/Object;J)D

    .line 1603
    .line 1604
    .line 1605
    move-result-wide v12

    .line 1606
    invoke-virtual {v6, v14, v12, v13}, Lzxb;->c(ID)V

    .line 1607
    .line 1608
    .line 1609
    :cond_9
    :goto_d
    add-int/lit8 v2, v2, 0x3

    .line 1610
    .line 1611
    const v11, 0xfffff

    .line 1612
    .line 1613
    .line 1614
    move-object/from16 v0, p0

    .line 1615
    .line 1616
    move v5, v4

    .line 1617
    move v4, v3

    .line 1618
    move-object v3, v7

    .line 1619
    goto/16 :goto_1

    .line 1620
    .line 1621
    :cond_a
    :goto_e
    if-eqz v3, :cond_c

    .line 1622
    .line 1623
    invoke-static {v6, v3}, Laatr;->e(Lzxb;Ljava/util/Map$Entry;)V

    .line 1624
    .line 1625
    .line 1626
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 1627
    .line 1628
    .line 1629
    move-result v0

    .line 1630
    if-eqz v0, :cond_b

    .line 1631
    .line 1632
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1633
    .line 1634
    .line 1635
    move-result-object v0

    .line 1636
    check-cast v0, Ljava/util/Map$Entry;

    .line 1637
    .line 1638
    move-object v3, v0

    .line 1639
    goto :goto_f

    .line 1640
    :cond_b
    const/4 v3, 0x0

    .line 1641
    :goto_f
    goto :goto_e

    .line 1642
    :cond_c
    invoke-static {v1}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 1643
    .line 1644
    .line 1645
    move-result-object v0

    .line 1646
    invoke-virtual {v0, v6}, Laazj;->f(Lzxb;)V

    .line 1647
    .line 1648
    .line 1649
    return-void

    .line 1650
    nop

    .line 1651
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_44
        :pswitch_43
        :pswitch_42
        :pswitch_41
        :pswitch_40
        :pswitch_3f
        :pswitch_3e
        :pswitch_3d
        :pswitch_3c
        :pswitch_3b
        :pswitch_3a
        :pswitch_39
        :pswitch_38
        :pswitch_37
        :pswitch_36
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
