.class public final Lvfp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Z

.field public final b:Ljava/util/List;

.field public final c:Laawg;

.field public final d:Ljava/lang/String;

.field public final e:Ljava/lang/String;

.field public final f:Ljava/util/List;

.field public final g:Ljava/util/List;

.field public final h:Z

.field public final i:Z

.field public final j:Z

.field private final k:Lvdw;


# direct methods
.method public constructor <init>(ZLjava/util/List;Laawg;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;ZZZLvdw;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "enabledBackings"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p3, :cond_1

    .line 9
    .line 10
    const-string v0, "secret"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p4, :cond_2

    .line 16
    .line 17
    const-string v0, "dirPath"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    if-nez p5, :cond_3

    .line 23
    .line 24
    const-string v0, "gmsCoreDirPath"

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :cond_3
    if-nez p6, :cond_4

    .line 30
    .line 31
    const-string v0, "includeStaticConfigPackages"

    .line 32
    .line 33
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    :cond_4
    if-nez p7, :cond_5

    .line 37
    .line 38
    const-string v0, "excludeStaticConfigPackages"

    .line 39
    .line 40
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :cond_5
    if-nez p11, :cond_6

    .line 44
    .line 45
    const-string v0, "clientFlags"

    .line 46
    .line 47
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    :cond_6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 51
    .line 52
    .line 53
    iput-boolean p1, p0, Lvfp;->a:Z

    .line 54
    .line 55
    iput-object p2, p0, Lvfp;->b:Ljava/util/List;

    .line 56
    .line 57
    iput-object p3, p0, Lvfp;->c:Laawg;

    .line 58
    .line 59
    iput-object p4, p0, Lvfp;->d:Ljava/lang/String;

    .line 60
    .line 61
    iput-object p5, p0, Lvfp;->e:Ljava/lang/String;

    .line 62
    .line 63
    iput-object p6, p0, Lvfp;->f:Ljava/util/List;

    .line 64
    .line 65
    iput-object p7, p0, Lvfp;->g:Ljava/util/List;

    .line 66
    .line 67
    iput-boolean p8, p0, Lvfp;->h:Z

    .line 68
    .line 69
    iput-boolean p9, p0, Lvfp;->i:Z

    .line 70
    .line 71
    iput-boolean p10, p0, Lvfp;->j:Z

    .line 72
    .line 73
    iput-object p11, p0, Lvfp;->k:Lvdw;

    .line 74
    .line 75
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
    instance-of v1, p1, Lvfp;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lvfp;

    .line 10
    .line 11
    iget-boolean v1, p0, Lvfp;->a:Z

    .line 12
    .line 13
    iget-boolean v3, p1, Lvfp;->a:Z

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Lvfp;->b:Ljava/util/List;

    .line 18
    .line 19
    iget-object v3, p1, Lvfp;->b:Ljava/util/List;

    .line 20
    .line 21
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object v1, p0, Lvfp;->c:Laawg;

    .line 28
    .line 29
    iget-object v3, p1, Lvfp;->c:Laawg;

    .line 30
    .line 31
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    iget-object v1, p0, Lvfp;->d:Ljava/lang/String;

    .line 38
    .line 39
    iget-object v3, p1, Lvfp;->d:Ljava/lang/String;

    .line 40
    .line 41
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-eqz v1, :cond_0

    .line 46
    .line 47
    iget-object v1, p0, Lvfp;->e:Ljava/lang/String;

    .line 48
    .line 49
    iget-object v3, p1, Lvfp;->e:Ljava/lang/String;

    .line 50
    .line 51
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-eqz v1, :cond_0

    .line 56
    .line 57
    iget-object v1, p0, Lvfp;->f:Ljava/util/List;

    .line 58
    .line 59
    iget-object v3, p1, Lvfp;->f:Ljava/util/List;

    .line 60
    .line 61
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-eqz v1, :cond_0

    .line 66
    .line 67
    iget-object v1, p0, Lvfp;->g:Ljava/util/List;

    .line 68
    .line 69
    iget-object v3, p1, Lvfp;->g:Ljava/util/List;

    .line 70
    .line 71
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-eqz v1, :cond_0

    .line 76
    .line 77
    iget-boolean v1, p0, Lvfp;->h:Z

    .line 78
    .line 79
    iget-boolean v3, p1, Lvfp;->h:Z

    .line 80
    .line 81
    if-ne v1, v3, :cond_0

    .line 82
    .line 83
    iget-boolean v1, p0, Lvfp;->i:Z

    .line 84
    .line 85
    iget-boolean v3, p1, Lvfp;->i:Z

    .line 86
    .line 87
    if-ne v1, v3, :cond_0

    .line 88
    .line 89
    iget-boolean v1, p0, Lvfp;->j:Z

    .line 90
    .line 91
    iget-boolean v3, p1, Lvfp;->j:Z

    .line 92
    .line 93
    if-ne v1, v3, :cond_0

    .line 94
    .line 95
    iget-object p0, p0, Lvfp;->k:Lvdw;

    .line 96
    .line 97
    iget-object p1, p1, Lvfp;->k:Lvdw;

    .line 98
    .line 99
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    move-result p0

    .line 103
    if-nez p0, :cond_1

    .line 104
    .line 105
    :cond_0
    move v0, v2

    .line 106
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 9

    .line 1
    iget-boolean v0, p0, Lvfp;->a:Z

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0xa

    .line 8
    .line 9
    new-array v1, v1, [Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    aput-object v0, v1, v2

    .line 13
    .line 14
    iget-object v0, p0, Lvfp;->b:Ljava/util/List;

    .line 15
    .line 16
    iget-object v2, p0, Lvfp;->c:Laawg;

    .line 17
    .line 18
    iget-object v3, p0, Lvfp;->d:Ljava/lang/String;

    .line 19
    .line 20
    iget-object v4, p0, Lvfp;->e:Ljava/lang/String;

    .line 21
    .line 22
    iget-object v5, p0, Lvfp;->f:Ljava/util/List;

    .line 23
    .line 24
    iget-object v6, p0, Lvfp;->g:Ljava/util/List;

    .line 25
    .line 26
    iget-boolean v7, p0, Lvfp;->h:Z

    .line 27
    .line 28
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 29
    .line 30
    .line 31
    move-result-object v7

    .line 32
    const/4 v8, 0x7

    .line 33
    aput-object v7, v1, v8

    .line 34
    .line 35
    iget-boolean v7, p0, Lvfp;->i:Z

    .line 36
    .line 37
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 38
    .line 39
    .line 40
    move-result-object v7

    .line 41
    const/16 v8, 0x8

    .line 42
    .line 43
    aput-object v7, v1, v8

    .line 44
    .line 45
    iget-boolean p0, p0, Lvfp;->j:Z

    .line 46
    .line 47
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    const/4 v7, 0x1

    .line 52
    aput-object v0, v1, v7

    .line 53
    .line 54
    const/4 v0, 0x2

    .line 55
    aput-object v2, v1, v0

    .line 56
    .line 57
    const/4 v0, 0x3

    .line 58
    aput-object v3, v1, v0

    .line 59
    .line 60
    const/4 v0, 0x4

    .line 61
    aput-object v4, v1, v0

    .line 62
    .line 63
    const/4 v0, 0x5

    .line 64
    aput-object v5, v1, v0

    .line 65
    .line 66
    const/4 v0, 0x6

    .line 67
    aput-object v6, v1, v0

    .line 68
    .line 69
    const/16 v0, 0x9

    .line 70
    .line 71
    aput-object p0, v1, v0

    .line 72
    .line 73
    invoke-static {v1}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 74
    .line 75
    .line 76
    move-result p0

    .line 77
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "SharedStorageInfo(shouldUseSharedStorage="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-boolean v1, p0, Lvfp;->a:Z

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", enabledBackings="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Lvfp;->b:Ljava/util/List;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", secret="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lvfp;->c:Laawg;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, ", dirPath="

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget-object v1, p0, Lvfp;->d:Ljava/lang/String;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v1, ", gmsCoreDirPath="

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    iget-object v1, p0, Lvfp;->e:Ljava/lang/String;

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    const-string v1, ", includeStaticConfigPackages="

    .line 54
    .line 55
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    iget-object v1, p0, Lvfp;->f:Ljava/util/List;

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v1, ", excludeStaticConfigPackages="

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    iget-object v1, p0, Lvfp;->g:Ljava/util/List;

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const-string v1, ", hasStorageInfoFromGms="

    .line 74
    .line 75
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    iget-boolean v1, p0, Lvfp;->h:Z

    .line 79
    .line 80
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    const-string v1, ", allowEmptySnapshotToken="

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    iget-boolean v1, p0, Lvfp;->i:Z

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    const-string v1, ", enableCommitV2Api="

    .line 94
    .line 95
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    iget-boolean v1, p0, Lvfp;->j:Z

    .line 99
    .line 100
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    const-string v1, ", clientFlags="

    .line 104
    .line 105
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    iget-object p0, p0, Lvfp;->k:Lvdw;

    .line 109
    .line 110
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    const/16 p0, 0x29

    .line 114
    .line 115
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    return-object p0
.end method
