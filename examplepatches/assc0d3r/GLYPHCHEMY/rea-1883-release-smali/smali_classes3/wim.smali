.class public final Lwim;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field public final b:I

.field public final c:I

.field public final d:J

.field public final e:J

.field public final f:Ljava/util/List;

.field public final g:Ljava/util/List;

.field public final h:Landroid/app/PendingIntent;

.field public final i:Ljava/util/List;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 23
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(IIIJJLjava/util/List;Ljava/util/List;Landroid/app/PendingIntent;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lwim;->a:I

    .line 5
    .line 6
    iput p2, p0, Lwim;->b:I

    .line 7
    .line 8
    iput p3, p0, Lwim;->c:I

    .line 9
    .line 10
    iput-wide p4, p0, Lwim;->d:J

    .line 11
    .line 12
    iput-wide p6, p0, Lwim;->e:J

    .line 13
    .line 14
    iput-object p8, p0, Lwim;->f:Ljava/util/List;

    .line 15
    .line 16
    iput-object p9, p0, Lwim;->g:Ljava/util/List;

    .line 17
    .line 18
    iput-object p10, p0, Lwim;->h:Landroid/app/PendingIntent;

    .line 19
    .line 20
    iput-object p11, p0, Lwim;->i:Ljava/util/List;

    .line 21
    .line 22
    return-void
.end method

.method public static a(Landroid/os/Bundle;)Lwim;
    .locals 12

    .line 1
    new-instance v0, Lwim;

    .line 2
    .line 3
    const-string v1, "session_id"

    .line 4
    .line 5
    invoke-virtual {p0, v1}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const-string v2, "status"

    .line 10
    .line 11
    invoke-virtual {p0, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    const-string v3, "error_code"

    .line 16
    .line 17
    invoke-virtual {p0, v3}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    const-string v4, "bytes_downloaded"

    .line 22
    .line 23
    invoke-virtual {p0, v4}, Landroid/os/Bundle;->getLong(Ljava/lang/String;)J

    .line 24
    .line 25
    .line 26
    move-result-wide v4

    .line 27
    const-string v6, "total_bytes_to_download"

    .line 28
    .line 29
    invoke-virtual {p0, v6}, Landroid/os/Bundle;->getLong(Ljava/lang/String;)J

    .line 30
    .line 31
    .line 32
    move-result-wide v6

    .line 33
    const-string v8, "module_names"

    .line 34
    .line 35
    invoke-virtual {p0, v8}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 36
    .line 37
    .line 38
    move-result-object v8

    .line 39
    const-string v9, "languages"

    .line 40
    .line 41
    invoke-virtual {p0, v9}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 42
    .line 43
    .line 44
    move-result-object v9

    .line 45
    const-string v10, "user_confirmation_intent"

    .line 46
    .line 47
    invoke-virtual {p0, v10}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 48
    .line 49
    .line 50
    move-result-object v10

    .line 51
    check-cast v10, Landroid/app/PendingIntent;

    .line 52
    .line 53
    const-string v11, "split_file_intents"

    .line 54
    .line 55
    invoke-virtual {p0, v11}, Landroid/os/Bundle;->getParcelableArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 56
    .line 57
    .line 58
    move-result-object v11

    .line 59
    invoke-direct/range {v0 .. v11}, Lwim;-><init>(IIIJJLjava/util/List;Ljava/util/List;Landroid/app/PendingIntent;Ljava/util/List;)V

    .line 60
    .line 61
    .line 62
    return-object v0
.end method


# virtual methods
.method public final b()Ljava/util/List;
    .locals 1

    .line 1
    iget-object p0, p0, Lwim;->g:Ljava/util/List;

    .line 2
    .line 3
    new-instance v0, Ljava/util/ArrayList;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-object v0
.end method

.method public final c()Ljava/util/List;
    .locals 1

    .line 1
    iget-object p0, p0, Lwim;->f:Ljava/util/List;

    .line 2
    .line 3
    new-instance v0, Ljava/util/ArrayList;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-object v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_5

    .line 3
    .line 4
    instance-of v1, p1, Lwim;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_4

    .line 8
    .line 9
    check-cast p1, Lwim;

    .line 10
    .line 11
    iget v1, p0, Lwim;->a:I

    .line 12
    .line 13
    iget v3, p1, Lwim;->a:I

    .line 14
    .line 15
    if-ne v1, v3, :cond_4

    .line 16
    .line 17
    iget v1, p0, Lwim;->b:I

    .line 18
    .line 19
    iget v3, p1, Lwim;->b:I

    .line 20
    .line 21
    if-ne v1, v3, :cond_4

    .line 22
    .line 23
    iget v1, p0, Lwim;->c:I

    .line 24
    .line 25
    iget v3, p1, Lwim;->c:I

    .line 26
    .line 27
    if-ne v1, v3, :cond_4

    .line 28
    .line 29
    iget-wide v3, p0, Lwim;->d:J

    .line 30
    .line 31
    iget-wide v5, p1, Lwim;->d:J

    .line 32
    .line 33
    cmp-long v1, v3, v5

    .line 34
    .line 35
    if-nez v1, :cond_4

    .line 36
    .line 37
    iget-wide v3, p0, Lwim;->e:J

    .line 38
    .line 39
    iget-wide v5, p1, Lwim;->e:J

    .line 40
    .line 41
    cmp-long v1, v3, v5

    .line 42
    .line 43
    if-nez v1, :cond_4

    .line 44
    .line 45
    iget-object v1, p0, Lwim;->f:Ljava/util/List;

    .line 46
    .line 47
    if-nez v1, :cond_0

    .line 48
    .line 49
    iget-object v1, p1, Lwim;->f:Ljava/util/List;

    .line 50
    .line 51
    if-nez v1, :cond_4

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    iget-object v3, p1, Lwim;->f:Ljava/util/List;

    .line 55
    .line 56
    invoke-interface {v1, v3}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    if-eqz v1, :cond_4

    .line 61
    .line 62
    :goto_0
    iget-object v1, p0, Lwim;->g:Ljava/util/List;

    .line 63
    .line 64
    if-nez v1, :cond_1

    .line 65
    .line 66
    iget-object v1, p1, Lwim;->g:Ljava/util/List;

    .line 67
    .line 68
    if-nez v1, :cond_4

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_1
    iget-object v3, p1, Lwim;->g:Ljava/util/List;

    .line 72
    .line 73
    invoke-interface {v1, v3}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-eqz v1, :cond_4

    .line 78
    .line 79
    :goto_1
    iget-object v1, p0, Lwim;->h:Landroid/app/PendingIntent;

    .line 80
    .line 81
    if-nez v1, :cond_2

    .line 82
    .line 83
    iget-object v1, p1, Lwim;->h:Landroid/app/PendingIntent;

    .line 84
    .line 85
    if-nez v1, :cond_4

    .line 86
    .line 87
    goto :goto_2

    .line 88
    :cond_2
    iget-object v3, p1, Lwim;->h:Landroid/app/PendingIntent;

    .line 89
    .line 90
    invoke-virtual {v1, v3}, Landroid/app/PendingIntent;->equals(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    if-eqz v1, :cond_4

    .line 95
    .line 96
    :goto_2
    iget-object p0, p0, Lwim;->i:Ljava/util/List;

    .line 97
    .line 98
    if-nez p0, :cond_3

    .line 99
    .line 100
    iget-object p0, p1, Lwim;->i:Ljava/util/List;

    .line 101
    .line 102
    if-nez p0, :cond_4

    .line 103
    .line 104
    goto :goto_3

    .line 105
    :cond_3
    iget-object p1, p1, Lwim;->i:Ljava/util/List;

    .line 106
    .line 107
    invoke-interface {p0, p1}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    if-nez p0, :cond_5

    .line 112
    .line 113
    :cond_4
    move v0, v2

    .line 114
    :cond_5
    :goto_3
    return v0
.end method

.method public final hashCode()I
    .locals 13

    .line 1
    iget-object v0, p0, Lwim;->f:Ljava/util/List;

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
    invoke-interface {v0}, Ljava/util/List;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    :goto_0
    iget v2, p0, Lwim;->a:I

    .line 13
    .line 14
    iget v3, p0, Lwim;->b:I

    .line 15
    .line 16
    iget-wide v4, p0, Lwim;->d:J

    .line 17
    .line 18
    iget v6, p0, Lwim;->c:I

    .line 19
    .line 20
    iget-wide v7, p0, Lwim;->e:J

    .line 21
    .line 22
    iget-object v9, p0, Lwim;->g:Ljava/util/List;

    .line 23
    .line 24
    if-nez v9, :cond_1

    .line 25
    .line 26
    move v9, v1

    .line 27
    goto :goto_1

    .line 28
    :cond_1
    invoke-interface {v9}, Ljava/util/List;->hashCode()I

    .line 29
    .line 30
    .line 31
    move-result v9

    .line 32
    :goto_1
    const v10, 0xf4243

    .line 33
    .line 34
    .line 35
    xor-int/2addr v2, v10

    .line 36
    mul-int/2addr v2, v10

    .line 37
    xor-int/2addr v2, v3

    .line 38
    const/16 v3, 0x20

    .line 39
    .line 40
    ushr-long v11, v4, v3

    .line 41
    .line 42
    xor-long/2addr v11, v4

    .line 43
    mul-int/2addr v2, v10

    .line 44
    xor-int/2addr v2, v6

    .line 45
    ushr-long v3, v7, v3

    .line 46
    .line 47
    xor-long/2addr v3, v7

    .line 48
    mul-int/2addr v2, v10

    .line 49
    long-to-int v5, v11

    .line 50
    xor-int/2addr v2, v5

    .line 51
    mul-int/2addr v2, v10

    .line 52
    long-to-int v3, v3

    .line 53
    xor-int/2addr v2, v3

    .line 54
    mul-int/2addr v2, v10

    .line 55
    xor-int/2addr v2, v0

    .line 56
    iget-object v0, p0, Lwim;->h:Landroid/app/PendingIntent;

    .line 57
    .line 58
    if-nez v0, :cond_2

    .line 59
    .line 60
    move v0, v1

    .line 61
    goto :goto_2

    .line 62
    :cond_2
    invoke-virtual {v0}, Landroid/app/PendingIntent;->hashCode()I

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    :goto_2
    mul-int/2addr v2, v10

    .line 67
    xor-int/2addr v2, v9

    .line 68
    mul-int/2addr v2, v10

    .line 69
    xor-int/2addr v2, v0

    .line 70
    mul-int/2addr v2, v10

    .line 71
    iget-object p0, p0, Lwim;->i:Ljava/util/List;

    .line 72
    .line 73
    if-eqz p0, :cond_3

    .line 74
    .line 75
    invoke-interface {p0}, Ljava/util/List;->hashCode()I

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    :cond_3
    xor-int/2addr v2, v1

    .line 80
    return v2
.end method

.method public final toString()Ljava/lang/String;
    .locals 7

    .line 1
    iget-object v0, p0, Lwim;->i:Ljava/util/List;

    .line 2
    .line 3
    iget-object v1, p0, Lwim;->h:Landroid/app/PendingIntent;

    .line 4
    .line 5
    iget-object v2, p0, Lwim;->g:Ljava/util/List;

    .line 6
    .line 7
    iget-object v3, p0, Lwim;->f:Ljava/util/List;

    .line 8
    .line 9
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    new-instance v4, Ljava/lang/StringBuilder;

    .line 26
    .line 27
    const-string v5, "SplitInstallSessionState{sessionId="

    .line 28
    .line 29
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget v5, p0, Lwim;->a:I

    .line 33
    .line 34
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    const-string v5, ", status="

    .line 38
    .line 39
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    iget v5, p0, Lwim;->b:I

    .line 43
    .line 44
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    const-string v5, ", errorCode="

    .line 48
    .line 49
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    iget v5, p0, Lwim;->c:I

    .line 53
    .line 54
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    const-string v5, ", bytesDownloaded="

    .line 58
    .line 59
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    iget-wide v5, p0, Lwim;->d:J

    .line 63
    .line 64
    invoke-virtual {v4, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    const-string v5, ", totalBytesToDownload="

    .line 68
    .line 69
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    iget-wide v5, p0, Lwim;->e:J

    .line 73
    .line 74
    invoke-virtual {v4, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    const-string p0, ", moduleNamesNullable="

    .line 78
    .line 79
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    const-string p0, ", languagesNullable="

    .line 86
    .line 87
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 88
    .line 89
    .line 90
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    const-string p0, ", resolutionIntent="

    .line 94
    .line 95
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    const-string p0, ", splitFileIntents="

    .line 102
    .line 103
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    const/16 p0, 0x7d

    .line 110
    .line 111
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    return-object p0
.end method
