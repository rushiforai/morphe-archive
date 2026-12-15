.class public final Lnwl;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Lnvu;

.field public final b:I

.field public final c:Z

.field public final d:Z

.field public final e:Lnvo;

.field public final f:I

.field public final g:I

.field public final h:Ljava/util/function/Supplier;

.field public final i:Lnoi;


# direct methods
.method public constructor <init>(Lnvu;ZZLnvo;IILnoi;Ljava/util/function/Supplier;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnwl;->a:Lnvu;

    .line 5
    .line 6
    const p1, 0x7f150286

    .line 7
    .line 8
    .line 9
    iput p1, p0, Lnwl;->b:I

    .line 10
    .line 11
    iput-boolean p2, p0, Lnwl;->c:Z

    .line 12
    .line 13
    iput-boolean p3, p0, Lnwl;->d:Z

    .line 14
    .line 15
    iput-object p4, p0, Lnwl;->e:Lnvo;

    .line 16
    .line 17
    iput p5, p0, Lnwl;->f:I

    .line 18
    .line 19
    iput p6, p0, Lnwl;->g:I

    .line 20
    .line 21
    iput-object p7, p0, Lnwl;->i:Lnoi;

    .line 22
    .line 23
    iput-object p8, p0, Lnwl;->h:Ljava/util/function/Supplier;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lnwl;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lnwl;

    .line 7
    .line 8
    iget-boolean v0, p0, Lnwl;->c:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lnwl;->c:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget-boolean v0, p0, Lnwl;->d:Z

    .line 15
    .line 16
    iget-boolean v2, p1, Lnwl;->d:Z

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget v0, p1, Lnwl;->b:I

    .line 21
    .line 22
    iget v0, p0, Lnwl;->f:I

    .line 23
    .line 24
    iget v2, p1, Lnwl;->f:I

    .line 25
    .line 26
    if-ne v0, v2, :cond_0

    .line 27
    .line 28
    iget v0, p0, Lnwl;->g:I

    .line 29
    .line 30
    iget v2, p1, Lnwl;->g:I

    .line 31
    .line 32
    if-ne v0, v2, :cond_0

    .line 33
    .line 34
    iget-object v0, p0, Lnwl;->a:Lnvu;

    .line 35
    .line 36
    iget-object v2, p1, Lnwl;->a:Lnvu;

    .line 37
    .line 38
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-eqz v0, :cond_0

    .line 43
    .line 44
    iget-object v0, p0, Lnwl;->e:Lnvo;

    .line 45
    .line 46
    iget-object v2, p1, Lnwl;->e:Lnvo;

    .line 47
    .line 48
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eqz v0, :cond_0

    .line 53
    .line 54
    iget-object v0, p0, Lnwl;->i:Lnoi;

    .line 55
    .line 56
    iget-object v2, p1, Lnwl;->i:Lnoi;

    .line 57
    .line 58
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-eqz v0, :cond_0

    .line 63
    .line 64
    iget-object p0, p0, Lnwl;->h:Ljava/util/function/Supplier;

    .line 65
    .line 66
    iget-object p1, p1, Lnwl;->h:Ljava/util/function/Supplier;

    .line 67
    .line 68
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    if-eqz p0, :cond_0

    .line 73
    .line 74
    const/4 v1, 0x1

    .line 75
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-boolean v0, p0, Lnwl;->c:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-boolean v1, p0, Lnwl;->d:Z

    .line 8
    .line 9
    mul-int/lit8 v0, v0, 0x1f

    .line 10
    .line 11
    invoke-static {v1}, La;->i(Z)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    mul-int/lit8 v0, v0, 0x1f

    .line 17
    .line 18
    const v1, 0x7f150286

    .line 19
    .line 20
    .line 21
    add-int/2addr v0, v1

    .line 22
    mul-int/lit8 v0, v0, 0x1f

    .line 23
    .line 24
    iget v1, p0, Lnwl;->f:I

    .line 25
    .line 26
    add-int/2addr v0, v1

    .line 27
    mul-int/lit8 v0, v0, 0x1f

    .line 28
    .line 29
    iget-object v1, p0, Lnwl;->a:Lnvu;

    .line 30
    .line 31
    iget v2, p0, Lnwl;->g:I

    .line 32
    .line 33
    add-int/2addr v0, v2

    .line 34
    mul-int/lit8 v0, v0, 0x1f

    .line 35
    .line 36
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    add-int/2addr v0, v1

    .line 41
    iget-object v1, p0, Lnwl;->e:Lnvo;

    .line 42
    .line 43
    mul-int/lit8 v0, v0, 0x1f

    .line 44
    .line 45
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    add-int/2addr v0, v1

    .line 50
    iget-object v1, p0, Lnwl;->i:Lnoi;

    .line 51
    .line 52
    mul-int/lit8 v0, v0, 0x1f

    .line 53
    .line 54
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    add-int/2addr v0, v1

    .line 59
    iget-object p0, p0, Lnwl;->h:Ljava/util/function/Supplier;

    .line 60
    .line 61
    mul-int/lit8 v0, v0, 0x1f

    .line 62
    .line 63
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    add-int/2addr v0, p0

    .line 68
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Lnwl;->a:Lnvu;

    .line 2
    .line 3
    const v1, 0x7f150286

    .line 4
    .line 5
    .line 6
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    const/16 v2, 0x9

    .line 11
    .line 12
    new-array v2, v2, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v3, 0x1

    .line 15
    aput-object v1, v2, v3

    .line 16
    .line 17
    iget-boolean v1, p0, Lnwl;->c:Z

    .line 18
    .line 19
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    const/4 v3, 0x2

    .line 24
    aput-object v1, v2, v3

    .line 25
    .line 26
    iget-boolean v1, p0, Lnwl;->d:Z

    .line 27
    .line 28
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    const/4 v3, 0x3

    .line 33
    aput-object v1, v2, v3

    .line 34
    .line 35
    iget-object v1, p0, Lnwl;->e:Lnvo;

    .line 36
    .line 37
    iget v3, p0, Lnwl;->f:I

    .line 38
    .line 39
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    const/4 v4, 0x5

    .line 44
    aput-object v3, v2, v4

    .line 45
    .line 46
    iget v3, p0, Lnwl;->g:I

    .line 47
    .line 48
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    const/4 v4, 0x6

    .line 53
    aput-object v3, v2, v4

    .line 54
    .line 55
    iget-object v3, p0, Lnwl;->i:Lnoi;

    .line 56
    .line 57
    iget-object p0, p0, Lnwl;->h:Ljava/util/function/Supplier;

    .line 58
    .line 59
    const/4 v4, 0x0

    .line 60
    aput-object v0, v2, v4

    .line 61
    .line 62
    const/4 v0, 0x4

    .line 63
    aput-object v1, v2, v0

    .line 64
    .line 65
    const/4 v0, 0x7

    .line 66
    aput-object v3, v2, v0

    .line 67
    .line 68
    const/16 v0, 0x8

    .line 69
    .line 70
    aput-object p0, v2, v0

    .line 71
    .line 72
    const-string p0, "emojiKitchenSettingOptions;themeResourceId;animatedEmojisEnabled;playEmojiKitchenMixAnimation;emojiKitchenBrowseEntryPointOptions;maxFetchedPrimaryResults;maxRenderedPrimaryResults;contentProviderEventListener;displayLoadingStatusDelaySupplier"

    .line 73
    .line 74
    const-string v0, ";"

    .line 75
    .line 76
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    new-instance v0, Ljava/lang/StringBuilder;

    .line 81
    .line 82
    const-string v1, "nwl["

    .line 83
    .line 84
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    :goto_0
    array-length v1, p0

    .line 88
    if-ge v4, v1, :cond_1

    .line 89
    .line 90
    aget-object v3, p0, v4

    .line 91
    .line 92
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    const/16 v3, 0x3d

    .line 96
    .line 97
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    aget-object v3, v2, v4

    .line 101
    .line 102
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    add-int/lit8 v1, v1, -0x1

    .line 106
    .line 107
    if-eq v4, v1, :cond_0

    .line 108
    .line 109
    const-string v1, ", "

    .line 110
    .line 111
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_1
    const/16 p0, 0x5d

    .line 118
    .line 119
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    return-object p0
.end method
