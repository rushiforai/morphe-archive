.class abstract Lxgl;
.super Lxgo;
.source "PG"


# instance fields
.field protected final a:Lwqz;


# direct methods
.method protected constructor <init>(Lwqz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lxgo;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxgl;->a:Lwqz;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public abstract a(I)I
.end method

.method public final b(Ljava/lang/Object;)Lxyw;
    .locals 8

    .line 1
    iget-object v0, p0, Lxgl;->a:Lwqz;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lxyw;

    .line 8
    .line 9
    iget v0, p1, Lxyw;->d:I

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    move v2, v1

    .line 13
    :goto_0
    if-ge v2, v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1, v2}, Lxyw;->a(I)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    invoke-virtual {p0, v3}, Lxgl;->a(I)I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    if-ne v4, v3, :cond_0

    .line 24
    .line 25
    add-int/lit8 v2, v2, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    if-eq v2, v0, :cond_3

    .line 29
    .line 30
    invoke-static {v0}, Lxyw;->f(I)Laeaf;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    invoke-static {v1, v2, v0}, Lwcs;->bs(III)V

    .line 35
    .line 36
    .line 37
    if-nez v2, :cond_1

    .line 38
    .line 39
    sget-object v4, Lxyw;->a:Lxyw;

    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    iget-object v4, p1, Lxyw;->b:[I

    .line 43
    .line 44
    iget v5, p1, Lxyw;->c:I

    .line 45
    .line 46
    new-instance v5, Lxyw;

    .line 47
    .line 48
    invoke-direct {v5, v4, v2}, Lxyw;-><init>([II)V

    .line 49
    .line 50
    .line 51
    move-object v4, v5

    .line 52
    :goto_1
    iget v5, v4, Lxyw;->d:I

    .line 53
    .line 54
    invoke-virtual {v3, v5}, Laeaf;->e(I)V

    .line 55
    .line 56
    .line 57
    iget-object v6, v3, Laeaf;->b:Ljava/lang/Object;

    .line 58
    .line 59
    iget v7, v3, Laeaf;->a:I

    .line 60
    .line 61
    iget-object v4, v4, Lxyw;->b:[I

    .line 62
    .line 63
    invoke-static {v4, v1, v6, v7, v5}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 64
    .line 65
    .line 66
    iget v1, v3, Laeaf;->a:I

    .line 67
    .line 68
    add-int/2addr v1, v5

    .line 69
    iput v1, v3, Laeaf;->a:I

    .line 70
    .line 71
    :goto_2
    if-ge v2, v0, :cond_2

    .line 72
    .line 73
    invoke-virtual {p1, v2}, Lxyw;->a(I)I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    invoke-virtual {p0, v1}, Lxgl;->a(I)I

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    invoke-virtual {v3, v1}, Laeaf;->f(I)V

    .line 82
    .line 83
    .line 84
    add-int/lit8 v2, v2, 0x1

    .line 85
    .line 86
    goto :goto_2

    .line 87
    :cond_2
    invoke-virtual {v3}, Laeaf;->d()Lxyw;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    :cond_3
    return-object p1
.end method
