.class public final Ljg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljs;

.field public b:I

.field public c:I

.field public d:Z

.field public e:Z


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Ljg;->d()V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Ljg;->d:Z

    .line 2
    .line 3
    iget-object v1, p0, Ljg;->a:Ljs;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v1}, Ljs;->f()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {v1}, Ljs;->j()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    :goto_0
    iput v0, p0, Ljg;->c:I

    .line 17
    .line 18
    return-void
.end method

.method public final b(Landroid/view/View;I)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Ljg;->d:Z

    .line 2
    .line 3
    iget-object v1, p0, Ljg;->a:Ljs;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v1, p1}, Ljs;->a(Landroid/view/View;)I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    iget-object v0, p0, Ljg;->a:Ljs;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljs;->o()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    add-int/2addr p1, v0

    .line 18
    iput p1, p0, Ljg;->c:I

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {v1, p1}, Ljs;->d(Landroid/view/View;)I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    iput p1, p0, Ljg;->c:I

    .line 26
    .line 27
    :goto_0
    iput p2, p0, Ljg;->b:I

    .line 28
    .line 29
    return-void
.end method

.method public final c(Landroid/view/View;I)V
    .locals 4

    .line 1
    iget-object v0, p0, Ljg;->a:Ljs;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljs;->o()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-ltz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Ljg;->b(Landroid/view/View;I)V

    .line 10
    .line 11
    .line 12
    return-void

    .line 13
    :cond_0
    iput p2, p0, Ljg;->b:I

    .line 14
    .line 15
    iget-boolean p2, p0, Ljg;->d:Z

    .line 16
    .line 17
    iget-object v1, p0, Ljg;->a:Ljs;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    if-eqz p2, :cond_1

    .line 21
    .line 22
    invoke-virtual {v1}, Ljs;->f()I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    sub-int/2addr p2, v0

    .line 27
    iget-object v0, p0, Ljg;->a:Ljs;

    .line 28
    .line 29
    invoke-virtual {v0, p1}, Ljs;->a(Landroid/view/View;)I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    sub-int/2addr p2, v0

    .line 34
    iget-object v0, p0, Ljg;->a:Ljs;

    .line 35
    .line 36
    invoke-virtual {v0}, Ljs;->f()I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    sub-int/2addr v0, p2

    .line 41
    iput v0, p0, Ljg;->c:I

    .line 42
    .line 43
    if-lez p2, :cond_2

    .line 44
    .line 45
    iget-object v0, p0, Ljg;->a:Ljs;

    .line 46
    .line 47
    invoke-virtual {v0, p1}, Ljs;->b(Landroid/view/View;)I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    iget v1, p0, Ljg;->c:I

    .line 52
    .line 53
    sub-int/2addr v1, v0

    .line 54
    iget-object v0, p0, Ljg;->a:Ljs;

    .line 55
    .line 56
    invoke-virtual {v0}, Ljs;->j()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    iget-object v3, p0, Ljg;->a:Ljs;

    .line 61
    .line 62
    invoke-virtual {v3, p1}, Ljs;->d(Landroid/view/View;)I

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    sub-int/2addr p1, v0

    .line 67
    invoke-static {p1, v2}, Ljava/lang/Math;->min(II)I

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    add-int/2addr v0, p1

    .line 72
    sub-int/2addr v1, v0

    .line 73
    if-gez v1, :cond_2

    .line 74
    .line 75
    iget p1, p0, Ljg;->c:I

    .line 76
    .line 77
    neg-int v0, v1

    .line 78
    invoke-static {p2, v0}, Ljava/lang/Math;->min(II)I

    .line 79
    .line 80
    .line 81
    move-result p2

    .line 82
    add-int/2addr p1, p2

    .line 83
    iput p1, p0, Ljg;->c:I

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_1
    invoke-virtual {v1, p1}, Ljs;->d(Landroid/view/View;)I

    .line 87
    .line 88
    .line 89
    move-result p2

    .line 90
    iget-object v1, p0, Ljg;->a:Ljs;

    .line 91
    .line 92
    invoke-virtual {v1}, Ljs;->j()I

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    sub-int v1, p2, v1

    .line 97
    .line 98
    iput p2, p0, Ljg;->c:I

    .line 99
    .line 100
    if-lez v1, :cond_2

    .line 101
    .line 102
    iget-object v3, p0, Ljg;->a:Ljs;

    .line 103
    .line 104
    invoke-virtual {v3, p1}, Ljs;->b(Landroid/view/View;)I

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    add-int/2addr p2, v3

    .line 109
    iget-object v3, p0, Ljg;->a:Ljs;

    .line 110
    .line 111
    invoke-virtual {v3}, Ljs;->f()I

    .line 112
    .line 113
    .line 114
    move-result v3

    .line 115
    sub-int/2addr v3, v0

    .line 116
    iget-object v0, p0, Ljg;->a:Ljs;

    .line 117
    .line 118
    invoke-virtual {v0, p1}, Ljs;->a(Landroid/view/View;)I

    .line 119
    .line 120
    .line 121
    move-result p1

    .line 122
    sub-int/2addr v3, p1

    .line 123
    iget-object p1, p0, Ljg;->a:Ljs;

    .line 124
    .line 125
    invoke-virtual {p1}, Ljs;->f()I

    .line 126
    .line 127
    .line 128
    move-result p1

    .line 129
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    sub-int/2addr p1, v0

    .line 134
    sub-int/2addr p1, p2

    .line 135
    if-gez p1, :cond_2

    .line 136
    .line 137
    iget p2, p0, Ljg;->c:I

    .line 138
    .line 139
    neg-int p1, p1

    .line 140
    invoke-static {v1, p1}, Ljava/lang/Math;->min(II)I

    .line 141
    .line 142
    .line 143
    move-result p1

    .line 144
    sub-int/2addr p2, p1

    .line 145
    iput p2, p0, Ljg;->c:I

    .line 146
    .line 147
    :cond_2
    :goto_0
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    const/4 v0, -0x1

    .line 2
    iput v0, p0, Ljg;->b:I

    .line 3
    .line 4
    const/high16 v0, -0x80000000

    .line 5
    .line 6
    iput v0, p0, Ljg;->c:I

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Ljg;->d:Z

    .line 10
    .line 11
    iput-boolean v0, p0, Ljg;->e:Z

    .line 12
    .line 13
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "AnchorInfo{mPosition="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget v1, p0, Ljg;->b:I

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", mCoordinate="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget v1, p0, Ljg;->c:I

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", mLayoutFromEnd="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget-boolean v1, p0, Ljg;->d:Z

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, ", mValid="

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget-boolean p0, p0, Ljg;->e:Z

    .line 39
    .line 40
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const/16 p0, 0x7d

    .line 44
    .line 45
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    return-object p0
.end method
