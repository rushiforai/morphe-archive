.class public final Lnvn;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Lwyx;

.field public final b:Lwrk;

.field public final c:Lwrk;

.field public final d:I

.field public final e:I

.field private final f:Z


# direct methods
.method public constructor <init>(Lwyx;Lwrk;Lwrk;II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnvn;->a:Lwyx;

    .line 5
    .line 6
    iput-object p2, p0, Lnvn;->b:Lwrk;

    .line 7
    .line 8
    iput-object p3, p0, Lnvn;->c:Lwrk;

    .line 9
    .line 10
    iput p4, p0, Lnvn;->d:I

    .line 11
    .line 12
    iput p5, p0, Lnvn;->e:I

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    iput-boolean p1, p0, Lnvn;->f:Z

    .line 16
    .line 17
    return-void
.end method

.method public static a()Lnvm;
    .locals 2

    .line 1
    new-instance v0, Lnvm;

    .line 2
    .line 3
    invoke-direct {v0}, Lnvm;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lxed;->a:Lwyx;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lnvm;->e(Lwyx;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Lnvm;->f()V

    .line 12
    .line 13
    .line 14
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lnvn;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lnvn;

    .line 7
    .line 8
    iget-boolean v0, p1, Lnvn;->f:Z

    .line 9
    .line 10
    iget v0, p0, Lnvn;->d:I

    .line 11
    .line 12
    iget v2, p1, Lnvn;->d:I

    .line 13
    .line 14
    if-ne v0, v2, :cond_0

    .line 15
    .line 16
    iget v0, p0, Lnvn;->e:I

    .line 17
    .line 18
    iget v2, p1, Lnvn;->e:I

    .line 19
    .line 20
    if-ne v0, v2, :cond_0

    .line 21
    .line 22
    iget-object v0, p0, Lnvn;->a:Lwyx;

    .line 23
    .line 24
    iget-object v2, p1, Lnvn;->a:Lwyx;

    .line 25
    .line 26
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    iget-object v0, p0, Lnvn;->b:Lwrk;

    .line 33
    .line 34
    iget-object v2, p1, Lnvn;->b:Lwrk;

    .line 35
    .line 36
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    iget-object p0, p0, Lnvn;->c:Lwrk;

    .line 43
    .line 44
    iget-object p1, p1, Lnvn;->c:Lwrk;

    .line 45
    .line 46
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-eqz p0, :cond_0

    .line 51
    .line 52
    const/4 v1, 0x1

    .line 53
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget v0, p0, Lnvn;->d:I

    .line 2
    .line 3
    const v1, 0x95cb

    .line 4
    .line 5
    .line 6
    add-int/2addr v0, v1

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Lnvn;->a:Lwyx;

    .line 10
    .line 11
    iget v2, p0, Lnvn;->e:I

    .line 12
    .line 13
    add-int/2addr v0, v2

    .line 14
    mul-int/lit8 v0, v0, 0x1f

    .line 15
    .line 16
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    add-int/2addr v0, v1

    .line 21
    iget-object v1, p0, Lnvn;->b:Lwrk;

    .line 22
    .line 23
    mul-int/lit8 v0, v0, 0x1f

    .line 24
    .line 25
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    add-int/2addr v0, v1

    .line 30
    iget-object p0, p0, Lnvn;->c:Lwrk;

    .line 31
    .line 32
    mul-int/lit8 v0, v0, 0x1f

    .line 33
    .line 34
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    add-int/2addr v0, p0

    .line 39
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 6

    .line 1
    iget-object v0, p0, Lnvn;->a:Lwyx;

    .line 2
    .line 3
    iget-object v1, p0, Lnvn;->b:Lwrk;

    .line 4
    .line 5
    iget-object v2, p0, Lnvn;->c:Lwrk;

    .line 6
    .line 7
    iget v3, p0, Lnvn;->d:I

    .line 8
    .line 9
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    const/4 v4, 0x6

    .line 14
    new-array v4, v4, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v5, 0x3

    .line 17
    aput-object v3, v4, v5

    .line 18
    .line 19
    iget p0, p0, Lnvn;->e:I

    .line 20
    .line 21
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const/4 v3, 0x4

    .line 26
    aput-object p0, v4, v3

    .line 27
    .line 28
    const/4 p0, 0x0

    .line 29
    aput-object v0, v4, p0

    .line 30
    .line 31
    const/4 v0, 0x1

    .line 32
    aput-object v1, v4, v0

    .line 33
    .line 34
    const/4 v0, 0x2

    .line 35
    aput-object v2, v4, v0

    .line 36
    .line 37
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 38
    .line 39
    const/4 v1, 0x5

    .line 40
    aput-object v0, v4, v1

    .line 41
    .line 42
    const-string v0, "emojiKitchenStickers;emojiKitchenQueries;searchQuery;contentSuggestionVisibleItemPosition;contentSuggestionVisibleItemOffset;ignoreInitialEmojiKitchenStickers"

    .line 43
    .line 44
    const-string v1, ";"

    .line 45
    .line 46
    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    new-instance v1, Ljava/lang/StringBuilder;

    .line 51
    .line 52
    const-string v2, "nvn["

    .line 53
    .line 54
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    :goto_0
    array-length v2, v0

    .line 58
    if-ge p0, v2, :cond_1

    .line 59
    .line 60
    aget-object v3, v0, p0

    .line 61
    .line 62
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    const/16 v3, 0x3d

    .line 66
    .line 67
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    aget-object v3, v4, p0

    .line 71
    .line 72
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    add-int/lit8 v2, v2, -0x1

    .line 76
    .line 77
    if-eq p0, v2, :cond_0

    .line 78
    .line 79
    const-string v2, ", "

    .line 80
    .line 81
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    :cond_0
    add-int/lit8 p0, p0, 0x1

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_1
    const/16 p0, 0x5d

    .line 88
    .line 89
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    return-object p0
.end method
