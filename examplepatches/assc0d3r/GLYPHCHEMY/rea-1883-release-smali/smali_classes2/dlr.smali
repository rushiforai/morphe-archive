.class public final Ldlr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/Set;

.field public final b:I

.field public final c:I

.field public final d:Landroid/graphics/Color;

.field public final e:I

.field public final f:Z

.field public final g:Z

.field public final h:I

.field public final i:Landroid/os/Bundle;

.field public final j:Landroid/content/res/Configuration;


# direct methods
.method public constructor <init>(Ljava/util/Set;IILandroid/graphics/Color;IZZILandroid/os/Bundle;Landroid/content/res/Configuration;)V
    .locals 1

    .line 1
    const-string v0, "hints"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "backgroundColor"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "extras"

    .line 12
    .line 13
    invoke-static {p9, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Ldlr;->a:Ljava/util/Set;

    .line 20
    .line 21
    iput p2, p0, Ldlr;->b:I

    .line 22
    .line 23
    iput p3, p0, Ldlr;->c:I

    .line 24
    .line 25
    iput-object p4, p0, Ldlr;->d:Landroid/graphics/Color;

    .line 26
    .line 27
    iput p5, p0, Ldlr;->e:I

    .line 28
    .line 29
    iput-boolean p6, p0, Ldlr;->f:Z

    .line 30
    .line 31
    iput-boolean p7, p0, Ldlr;->g:Z

    .line 32
    .line 33
    iput p8, p0, Ldlr;->h:I

    .line 34
    .line 35
    iput-object p9, p0, Ldlr;->i:Landroid/os/Bundle;

    .line 36
    .line 37
    iput-object p10, p0, Ldlr;->j:Landroid/content/res/Configuration;

    .line 38
    .line 39
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Ldlr;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ldlr;

    .line 10
    .line 11
    iget-object v1, p0, Ldlr;->a:Ljava/util/Set;

    .line 12
    .line 13
    iget-object v3, p1, Ldlr;->a:Ljava/util/Set;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget v1, p0, Ldlr;->b:I

    .line 22
    .line 23
    iget v3, p1, Ldlr;->b:I

    .line 24
    .line 25
    invoke-static {v1, v3}, Lrfl;->T(II)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget v1, p0, Ldlr;->c:I

    .line 32
    .line 33
    iget v3, p1, Ldlr;->c:I

    .line 34
    .line 35
    invoke-static {v1, v3}, Lrfl;->T(II)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iget-object v1, p0, Ldlr;->d:Landroid/graphics/Color;

    .line 42
    .line 43
    iget-object v3, p1, Ldlr;->d:Landroid/graphics/Color;

    .line 44
    .line 45
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    iget v1, p0, Ldlr;->e:I

    .line 52
    .line 53
    iget v3, p1, Ldlr;->e:I

    .line 54
    .line 55
    if-ne v1, v3, :cond_0

    .line 56
    .line 57
    iget-boolean v1, p0, Ldlr;->f:Z

    .line 58
    .line 59
    iget-boolean v3, p1, Ldlr;->f:Z

    .line 60
    .line 61
    if-ne v1, v3, :cond_0

    .line 62
    .line 63
    iget-boolean v1, p0, Ldlr;->g:Z

    .line 64
    .line 65
    iget-boolean v3, p1, Ldlr;->g:Z

    .line 66
    .line 67
    if-ne v1, v3, :cond_0

    .line 68
    .line 69
    iget v1, p0, Ldlr;->h:I

    .line 70
    .line 71
    iget v3, p1, Ldlr;->h:I

    .line 72
    .line 73
    if-ne v1, v3, :cond_0

    .line 74
    .line 75
    iget-object v1, p0, Ldlr;->i:Landroid/os/Bundle;

    .line 76
    .line 77
    iget-object v3, p1, Ldlr;->i:Landroid/os/Bundle;

    .line 78
    .line 79
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    if-eqz v1, :cond_0

    .line 84
    .line 85
    iget-object p0, p0, Ldlr;->j:Landroid/content/res/Configuration;

    .line 86
    .line 87
    iget-object p1, p1, Ldlr;->j:Landroid/content/res/Configuration;

    .line 88
    .line 89
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    if-nez p0, :cond_1

    .line 94
    .line 95
    :cond_0
    move v0, v2

    .line 96
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    iget-object v0, p0, Ldlr;->a:Ljava/util/Set;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Ldlr;->d:Landroid/graphics/Color;

    .line 10
    .line 11
    iget v2, p0, Ldlr;->b:I

    .line 12
    .line 13
    add-int/2addr v0, v2

    .line 14
    mul-int/lit8 v0, v0, 0x1f

    .line 15
    .line 16
    iget v2, p0, Ldlr;->c:I

    .line 17
    .line 18
    add-int/2addr v0, v2

    .line 19
    mul-int/lit8 v0, v0, 0x1f

    .line 20
    .line 21
    invoke-virtual {v1}, Landroid/graphics/Color;->hashCode()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    add-int/2addr v0, v1

    .line 26
    iget-object v1, p0, Ldlr;->i:Landroid/os/Bundle;

    .line 27
    .line 28
    iget-boolean v2, p0, Ldlr;->g:Z

    .line 29
    .line 30
    iget-boolean v3, p0, Ldlr;->f:Z

    .line 31
    .line 32
    mul-int/lit8 v0, v0, 0x1f

    .line 33
    .line 34
    iget v4, p0, Ldlr;->e:I

    .line 35
    .line 36
    add-int/2addr v0, v4

    .line 37
    mul-int/lit8 v0, v0, 0x1f

    .line 38
    .line 39
    invoke-static {v3}, La;->i(Z)I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    add-int/2addr v0, v3

    .line 44
    mul-int/lit8 v0, v0, 0x1f

    .line 45
    .line 46
    invoke-static {v2}, La;->i(Z)I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    add-int/2addr v0, v2

    .line 51
    mul-int/lit8 v0, v0, 0x1f

    .line 52
    .line 53
    iget v2, p0, Ldlr;->h:I

    .line 54
    .line 55
    add-int/2addr v0, v2

    .line 56
    mul-int/lit8 v0, v0, 0x1f

    .line 57
    .line 58
    invoke-virtual {v1}, Landroid/os/Bundle;->hashCode()I

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    add-int/2addr v0, v1

    .line 63
    iget-object p0, p0, Ldlr;->j:Landroid/content/res/Configuration;

    .line 64
    .line 65
    if-nez p0, :cond_0

    .line 66
    .line 67
    const/4 p0, 0x0

    .line 68
    goto :goto_0

    .line 69
    :cond_0
    invoke-virtual {p0}, Landroid/content/res/Configuration;->hashCode()I

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    :goto_0
    mul-int/lit8 v0, v0, 0x1f

    .line 74
    .line 75
    add-int/2addr v0, p0

    .line 76
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 11

    .line 1
    new-instance v0, Lcsk;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lcsk;-><init>(I)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Ldlr;->a:Ljava/util/Set;

    .line 9
    .line 10
    invoke-static {v1, v0}, Lfhf;->Y(Ljava/util/Collection;Lacxs;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v1, p0, Ldlr;->j:Landroid/content/res/Configuration;

    .line 15
    .line 16
    iget v2, p0, Ldlr;->c:I

    .line 17
    .line 18
    iget v3, p0, Ldlr;->b:I

    .line 19
    .line 20
    invoke-static {v3}, Ldls;->a(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    invoke-static {v2}, Ldls;->a(I)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    invoke-static {v1}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    const/4 v1, 0x0

    .line 40
    :goto_0
    iget-object v4, p0, Ldlr;->i:Landroid/os/Bundle;

    .line 41
    .line 42
    iget v5, p0, Ldlr;->h:I

    .line 43
    .line 44
    iget-boolean v6, p0, Ldlr;->g:Z

    .line 45
    .line 46
    iget-boolean v7, p0, Ldlr;->f:Z

    .line 47
    .line 48
    iget v8, p0, Ldlr;->e:I

    .line 49
    .line 50
    iget-object p0, p0, Ldlr;->d:Landroid/graphics/Color;

    .line 51
    .line 52
    new-instance v9, Ljava/lang/StringBuilder;

    .line 53
    .line 54
    const-string v10, "AceEmbeddedInputs(hints=("

    .line 55
    .line 56
    invoke-direct {v9, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v9, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    const-string v0, "), width="

    .line 63
    .line 64
    invoke-virtual {v9, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v9, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    const-string v0, ", height="

    .line 71
    .line 72
    invoke-virtual {v9, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    invoke-virtual {v9, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    const-string v0, ", backgroundColor="

    .line 79
    .line 80
    invoke-virtual {v9, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v9, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    const-string p0, ", nestedScrollAxes="

    .line 87
    .line 88
    invoke-virtual {v9, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    const-string p0, ", nestedScrollAxisLocked="

    .line 95
    .line 96
    invoke-virtual {v9, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v9, v7}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const-string p0, ", shouldBlur="

    .line 103
    .line 104
    invoke-virtual {v9, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    const-string p0, ", themeResourceId="

    .line 111
    .line 112
    invoke-virtual {v9, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    invoke-virtual {v9, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    const-string p0, ", extras="

    .line 119
    .line 120
    invoke-virtual {v9, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-virtual {v9, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 124
    .line 125
    .line 126
    const-string p0, ", configuration="

    .line 127
    .line 128
    invoke-virtual {v9, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    invoke-virtual {v9, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    const-string p0, ", )"

    .line 135
    .line 136
    invoke-virtual {v9, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 137
    .line 138
    .line 139
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    return-object p0
.end method
