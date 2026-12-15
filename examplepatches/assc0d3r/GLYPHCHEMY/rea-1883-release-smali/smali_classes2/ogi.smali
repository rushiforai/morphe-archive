.class public final Logi;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Loeu;

.field public final b:Lwyx;

.field public final c:Lj$/util/Optional;

.field public final d:Z

.field public final e:Loen;

.field public final f:Z

.field public final g:Lj$/util/Optional;

.field public final h:Lj$/util/Optional;

.field private final i:Lohc;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 24
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Loeu;Lwyx;Lj$/util/Optional;ZLoen;ZLj$/util/Optional;Lj$/util/Optional;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Logi;->a:Loeu;

    .line 5
    .line 6
    iput-object p2, p0, Logi;->b:Lwyx;

    .line 7
    .line 8
    iput-object p3, p0, Logi;->c:Lj$/util/Optional;

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    iput-object p1, p0, Logi;->i:Lohc;

    .line 12
    .line 13
    iput-boolean p4, p0, Logi;->d:Z

    .line 14
    .line 15
    iput-object p5, p0, Logi;->e:Loen;

    .line 16
    .line 17
    iput-boolean p6, p0, Logi;->f:Z

    .line 18
    .line 19
    iput-object p7, p0, Logi;->g:Lj$/util/Optional;

    .line 20
    .line 21
    iput-object p8, p0, Logi;->h:Lj$/util/Optional;

    .line 22
    .line 23
    return-void
.end method

.method public static a()Logh;
    .locals 2

    .line 1
    new-instance v0, Logh;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Logh;-><init>([B)V

    .line 5
    .line 6
    .line 7
    new-instance v1, Loeu;

    .line 8
    .line 9
    invoke-direct {v1}, Loeu;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, v0, Logh;->a:Loeu;

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    invoke-virtual {v0, v1}, Logh;->d(Z)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Logh;->c()V

    .line 19
    .line 20
    .line 21
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_3

    .line 3
    .line 4
    instance-of v1, p1, Logi;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_2

    .line 8
    .line 9
    check-cast p1, Logi;

    .line 10
    .line 11
    iget-object v1, p1, Logi;->a:Loeu;

    .line 12
    .line 13
    invoke-static {v1}, Loeu;->a(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_2

    .line 18
    .line 19
    iget-object v1, p0, Logi;->b:Lwyx;

    .line 20
    .line 21
    if-nez v1, :cond_0

    .line 22
    .line 23
    iget-object v1, p1, Logi;->b:Lwyx;

    .line 24
    .line 25
    if-nez v1, :cond_2

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object v3, p1, Logi;->b:Lwyx;

    .line 29
    .line 30
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_2

    .line 35
    .line 36
    :goto_0
    iget-object v1, p0, Logi;->c:Lj$/util/Optional;

    .line 37
    .line 38
    iget-object v3, p1, Logi;->c:Lj$/util/Optional;

    .line 39
    .line 40
    invoke-virtual {v1, v3}, Lj$/util/Optional;->equals(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-eqz v1, :cond_2

    .line 45
    .line 46
    iget-boolean v1, p0, Logi;->d:Z

    .line 47
    .line 48
    iget-boolean v3, p1, Logi;->d:Z

    .line 49
    .line 50
    if-ne v1, v3, :cond_2

    .line 51
    .line 52
    iget-object v1, p0, Logi;->e:Loen;

    .line 53
    .line 54
    if-nez v1, :cond_1

    .line 55
    .line 56
    iget-object v1, p1, Logi;->e:Loen;

    .line 57
    .line 58
    if-nez v1, :cond_2

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_1
    iget-object v3, p1, Logi;->e:Loen;

    .line 62
    .line 63
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_2

    .line 68
    .line 69
    :goto_1
    iget-boolean v1, p0, Logi;->f:Z

    .line 70
    .line 71
    iget-boolean v3, p1, Logi;->f:Z

    .line 72
    .line 73
    if-ne v1, v3, :cond_2

    .line 74
    .line 75
    iget-object v1, p0, Logi;->g:Lj$/util/Optional;

    .line 76
    .line 77
    iget-object v3, p1, Logi;->g:Lj$/util/Optional;

    .line 78
    .line 79
    invoke-virtual {v1, v3}, Lj$/util/Optional;->equals(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    if-eqz v1, :cond_2

    .line 84
    .line 85
    iget-object p0, p0, Logi;->h:Lj$/util/Optional;

    .line 86
    .line 87
    iget-object p1, p1, Logi;->h:Lj$/util/Optional;

    .line 88
    .line 89
    invoke-virtual {p0, p1}, Lj$/util/Optional;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    if-nez p0, :cond_3

    .line 94
    .line 95
    :cond_2
    move v0, v2

    .line 96
    :cond_3
    return v0
.end method

.method public final hashCode()I
    .locals 8

    .line 1
    iget-object v0, p0, Logi;->b:Lwyx;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    move v0, v1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {v0}, Lwyx;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    :goto_0
    iget-object v2, p0, Logi;->c:Lj$/util/Optional;

    .line 13
    .line 14
    const v3, -0x2aff6277

    .line 15
    .line 16
    .line 17
    xor-int/2addr v0, v3

    .line 18
    const v4, 0xf4243

    .line 19
    .line 20
    .line 21
    mul-int/2addr v0, v4

    .line 22
    invoke-virtual {v2}, Lj$/util/Optional;->hashCode()I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    xor-int/2addr v0, v2

    .line 27
    iget-boolean v2, p0, Logi;->d:Z

    .line 28
    .line 29
    const/16 v5, 0x4d5

    .line 30
    .line 31
    const/16 v6, 0x4cf

    .line 32
    .line 33
    const/4 v7, 0x1

    .line 34
    if-eq v7, v2, :cond_1

    .line 35
    .line 36
    move v2, v5

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    move v2, v6

    .line 39
    :goto_1
    mul-int/2addr v0, v3

    .line 40
    xor-int/2addr v0, v2

    .line 41
    mul-int/2addr v0, v4

    .line 42
    iget-object v2, p0, Logi;->e:Loen;

    .line 43
    .line 44
    if-eqz v2, :cond_2

    .line 45
    .line 46
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    :cond_2
    xor-int/2addr v0, v1

    .line 51
    mul-int/2addr v0, v4

    .line 52
    iget-boolean v1, p0, Logi;->f:Z

    .line 53
    .line 54
    if-ne v7, v1, :cond_3

    .line 55
    .line 56
    move v5, v6

    .line 57
    :cond_3
    xor-int/2addr v0, v5

    .line 58
    mul-int/2addr v0, v4

    .line 59
    iget-object v1, p0, Logi;->g:Lj$/util/Optional;

    .line 60
    .line 61
    invoke-virtual {v1}, Lj$/util/Optional;->hashCode()I

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    xor-int/2addr v0, v1

    .line 66
    mul-int/2addr v0, v4

    .line 67
    iget-object p0, p0, Logi;->h:Lj$/util/Optional;

    .line 68
    .line 69
    invoke-virtual {p0}, Lj$/util/Optional;->hashCode()I

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    xor-int/2addr v0, p0

    .line 74
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 8

    .line 1
    iget-object v0, p0, Logi;->h:Lj$/util/Optional;

    .line 2
    .line 3
    iget-object v1, p0, Logi;->g:Lj$/util/Optional;

    .line 4
    .line 5
    iget-object v2, p0, Logi;->e:Loen;

    .line 6
    .line 7
    iget-object v3, p0, Logi;->c:Lj$/util/Optional;

    .line 8
    .line 9
    iget-object v4, p0, Logi;->b:Lwyx;

    .line 10
    .line 11
    iget-object v5, p0, Logi;->a:Loeu;

    .line 12
    .line 13
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v5

    .line 17
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    new-instance v6, Ljava/lang/StringBuilder;

    .line 38
    .line 39
    const-string v7, "EmojiPickerDataOptions{emojiPickerCoreDataOptions="

    .line 40
    .line 41
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    const-string v5, ", recentEmojiProviders="

    .line 48
    .line 49
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    const-string v4, ", pageableItemProvider="

    .line 56
    .line 57
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v3, ", imageLoader=null, stickyVariantsEnabled="

    .line 64
    .line 65
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    iget-boolean v3, p0, Logi;->d:Z

    .line 69
    .line 70
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const-string v3, ", emojiVariantsController="

    .line 74
    .line 75
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    const-string v2, ", saveToRecentAfterCommit="

    .line 82
    .line 83
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    iget-boolean p0, p0, Logi;->f:Z

    .line 87
    .line 88
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    const-string p0, ", availableEmojis="

    .line 92
    .line 93
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    const-string p0, ", emojiBlockList="

    .line 100
    .line 101
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    const/16 p0, 0x7d

    .line 108
    .line 109
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 110
    .line 111
    .line 112
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    return-object p0
.end method
