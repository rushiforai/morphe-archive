.class public final Lhbm;
.super Ldtk;
.source "PG"


# static fields
.field public static final a:Lhbm;


# instance fields
.field public final b:Lwyx;

.field public final c:Lwyx;

.field public final d:Lwyx;

.field public final e:Lwrk;

.field public final f:Lwrk;

.field public final g:Z

.field public final h:Lwrk;

.field public final i:Lwrk;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lhbl;

    .line 2
    .line 3
    invoke-direct {v0}, Lhbl;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lxed;->a:Lwyx;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lhbl;->c(Ljava/util/List;)V

    .line 9
    .line 10
    .line 11
    sget-object v1, Lxed;->a:Lwyx;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lhbl;->h(Ljava/util/List;)V

    .line 14
    .line 15
    .line 16
    sget-object v1, Lxed;->a:Lwyx;

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lhbl;->d(Ljava/util/List;)V

    .line 19
    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-virtual {v0, v1}, Lhbl;->g(Z)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Lhbl;->a()Lhbm;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lhbm;->a:Lhbm;

    .line 30
    .line 31
    return-void
.end method

.method public constructor <init>(Lwyx;Lwyx;Lwyx;Lwrk;Lwrk;ZLwrk;Lwrk;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhbm;->b:Lwyx;

    .line 5
    .line 6
    iput-object p2, p0, Lhbm;->c:Lwyx;

    .line 7
    .line 8
    iput-object p3, p0, Lhbm;->d:Lwyx;

    .line 9
    .line 10
    iput-object p4, p0, Lhbm;->e:Lwrk;

    .line 11
    .line 12
    iput-object p5, p0, Lhbm;->f:Lwrk;

    .line 13
    .line 14
    iput-boolean p6, p0, Lhbm;->g:Z

    .line 15
    .line 16
    iput-object p7, p0, Lhbm;->h:Lwrk;

    .line 17
    .line 18
    iput-object p8, p0, Lhbm;->i:Lwrk;

    .line 19
    .line 20
    return-void
.end method

.method public static s(Ljava/util/List;Lxaf;)Lwyx;
    .locals 2

    .line 1
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lfum;

    .line 6
    .line 7
    const/16 v1, 0xe

    .line 8
    .line 9
    invoke-direct {v0, p1, v1}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 17
    .line 18
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lwyx;

    .line 23
    .line 24
    return-object p0
.end method


# virtual methods
.method public final a()Lhbm;
    .locals 2

    .line 1
    iget-object v0, p0, Lhbm;->d:Lwyx;

    .line 2
    .line 3
    iget-object v1, p0, Lhbm;->b:Lwyx;

    .line 4
    .line 5
    invoke-static {v0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v1, v0}, Lhbm;->s(Ljava/util/List;Lxaf;)Lwyx;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Lhbl;

    .line 14
    .line 15
    invoke-direct {v1, p0}, Lhbl;-><init>(Lhbm;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v1, v0}, Lhbl;->h(Ljava/util/List;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v1}, Lhbl;->a()Lhbm;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lhbm;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lhbm;

    .line 7
    .line 8
    iget-boolean v0, p0, Lhbm;->g:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lhbm;->g:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lhbm;->b:Lwyx;

    .line 15
    .line 16
    iget-object v2, p1, Lhbm;->b:Lwyx;

    .line 17
    .line 18
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object v0, p0, Lhbm;->c:Lwyx;

    .line 25
    .line 26
    iget-object v2, p1, Lhbm;->c:Lwyx;

    .line 27
    .line 28
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    iget-object v0, p0, Lhbm;->d:Lwyx;

    .line 35
    .line 36
    iget-object v2, p1, Lhbm;->d:Lwyx;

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
    iget-object v0, p0, Lhbm;->e:Lwrk;

    .line 45
    .line 46
    iget-object v2, p1, Lhbm;->e:Lwrk;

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
    iget-object v0, p0, Lhbm;->f:Lwrk;

    .line 55
    .line 56
    iget-object v2, p1, Lhbm;->f:Lwrk;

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
    iget-object v0, p0, Lhbm;->h:Lwrk;

    .line 65
    .line 66
    iget-object v2, p1, Lhbm;->h:Lwrk;

    .line 67
    .line 68
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_0

    .line 73
    .line 74
    iget-object p0, p0, Lhbm;->i:Lwrk;

    .line 75
    .line 76
    iget-object p1, p1, Lhbm;->i:Lwrk;

    .line 77
    .line 78
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    if-eqz p0, :cond_0

    .line 83
    .line 84
    const/4 v1, 0x1

    .line 85
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-boolean v0, p0, Lhbm;->g:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lhbm;->b:Lwyx;

    .line 8
    .line 9
    mul-int/lit8 v0, v0, 0x1f

    .line 10
    .line 11
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-object v1, p0, Lhbm;->c:Lwyx;

    .line 17
    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    add-int/2addr v0, v1

    .line 25
    iget-object v1, p0, Lhbm;->d:Lwyx;

    .line 26
    .line 27
    mul-int/lit8 v0, v0, 0x1f

    .line 28
    .line 29
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    add-int/2addr v0, v1

    .line 34
    iget-object v1, p0, Lhbm;->e:Lwrk;

    .line 35
    .line 36
    mul-int/lit8 v0, v0, 0x1f

    .line 37
    .line 38
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    add-int/2addr v0, v1

    .line 43
    iget-object v1, p0, Lhbm;->f:Lwrk;

    .line 44
    .line 45
    mul-int/lit8 v0, v0, 0x1f

    .line 46
    .line 47
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    add-int/2addr v0, v1

    .line 52
    iget-object v1, p0, Lhbm;->h:Lwrk;

    .line 53
    .line 54
    mul-int/lit8 v0, v0, 0x1f

    .line 55
    .line 56
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    add-int/2addr v0, v1

    .line 61
    iget-object p0, p0, Lhbm;->i:Lwrk;

    .line 62
    .line 63
    mul-int/lit8 v0, v0, 0x1f

    .line 64
    .line 65
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    add-int/2addr v0, p0

    .line 70
    return v0
.end method

.method public final r(Lhba;)Lhbm;
    .locals 1

    .line 1
    new-instance v0, Lhbl;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lhbl;-><init>(Lhbm;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p1, Lhba;->e:Lhbc;

    .line 7
    .line 8
    iget-object p0, p0, Lhbc;->c:Lwrk;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Lhbl;->e(Lwrk;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Lhbl;->a()Lhbm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final t(Ldis;)Lhbm;
    .locals 1

    .line 1
    iget-object v0, p0, Lhbm;->b:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ldis;->k(Ljava/util/List;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance v0, Lhbl;

    .line 8
    .line 9
    invoke-direct {v0, p0}, Lhbl;-><init>(Lhbm;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lhbl;->d(Ljava/util/List;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0}, Lhbl;->a()Lhbm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 8

    .line 1
    iget-object v0, p0, Lhbm;->b:Lwyx;

    .line 2
    .line 3
    iget-object v1, p0, Lhbm;->c:Lwyx;

    .line 4
    .line 5
    iget-object v2, p0, Lhbm;->d:Lwyx;

    .line 6
    .line 7
    iget-object v3, p0, Lhbm;->e:Lwrk;

    .line 8
    .line 9
    iget-object v4, p0, Lhbm;->f:Lwrk;

    .line 10
    .line 11
    iget-boolean v5, p0, Lhbm;->g:Z

    .line 12
    .line 13
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 14
    .line 15
    .line 16
    move-result-object v5

    .line 17
    const/16 v6, 0x8

    .line 18
    .line 19
    new-array v6, v6, [Ljava/lang/Object;

    .line 20
    .line 21
    const/4 v7, 0x5

    .line 22
    aput-object v5, v6, v7

    .line 23
    .line 24
    iget-object v5, p0, Lhbm;->h:Lwrk;

    .line 25
    .line 26
    iget-object p0, p0, Lhbm;->i:Lwrk;

    .line 27
    .line 28
    const/4 v7, 0x0

    .line 29
    aput-object v0, v6, v7

    .line 30
    .line 31
    const/4 v0, 0x1

    .line 32
    aput-object v1, v6, v0

    .line 33
    .line 34
    const/4 v0, 0x2

    .line 35
    aput-object v2, v6, v0

    .line 36
    .line 37
    const/4 v0, 0x3

    .line 38
    aput-object v3, v6, v0

    .line 39
    .line 40
    const/4 v0, 0x4

    .line 41
    aput-object v4, v6, v0

    .line 42
    .line 43
    const/4 v0, 0x6

    .line 44
    aput-object v5, v6, v0

    .line 45
    .line 46
    const/4 v0, 0x7

    .line 47
    aput-object p0, v6, v0

    .line 48
    .line 49
    const-string p0, "all;unfavorites;favorites;featuredHeaderId;featuredHeaderPack;shouldShowFeatureHeader;featuredBrowseIds;featuredBrowsePacks"

    .line 50
    .line 51
    const-string v0, ";"

    .line 52
    .line 53
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    new-instance v0, Ljava/lang/StringBuilder;

    .line 58
    .line 59
    const-string v1, "hbm["

    .line 60
    .line 61
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :goto_0
    array-length v1, p0

    .line 65
    if-ge v7, v1, :cond_1

    .line 66
    .line 67
    aget-object v2, p0, v7

    .line 68
    .line 69
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    const/16 v2, 0x3d

    .line 73
    .line 74
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    aget-object v2, v6, v7

    .line 78
    .line 79
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    add-int/lit8 v1, v1, -0x1

    .line 83
    .line 84
    if-eq v7, v1, :cond_0

    .line 85
    .line 86
    const-string v1, ", "

    .line 87
    .line 88
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    :cond_0
    add-int/lit8 v7, v7, 0x1

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_1
    const/16 p0, 0x5d

    .line 95
    .line 96
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    return-object p0
.end method
