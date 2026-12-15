.class public final Llat;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Llat;

.field public static final b:Llat;


# instance fields
.field public final c:Z

.field public final d:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    invoke-static {}, Llat;->a()Llar;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lxej;->a:Lxej;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Llar;->d(Ljava/util/Set;)V

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Llar;->c(Z)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Llar;->a()Llat;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Llat;->a:Llat;

    .line 19
    .line 20
    invoke-static {}, Llat;->a()Llar;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sget-object v2, Llas;->a:Llas;

    .line 25
    .line 26
    new-instance v3, Lxev;

    .line 27
    .line 28
    invoke-direct {v3, v2}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, v3}, Llar;->d(Ljava/util/Set;)V

    .line 32
    .line 33
    .line 34
    const/4 v2, 0x1

    .line 35
    invoke-virtual {v0, v2}, Llar;->c(Z)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Llar;->a()Llat;

    .line 39
    .line 40
    .line 41
    invoke-static {}, Llat;->a()Llar;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sget-object v2, Llas;->a:Llas;

    .line 46
    .line 47
    new-instance v3, Lxev;

    .line 48
    .line 49
    invoke-direct {v3, v2}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0, v3}, Llar;->d(Ljava/util/Set;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0, v1}, Llar;->c(Z)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0}, Llar;->a()Llat;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    sput-object v0, Llat;->b:Llat;

    .line 63
    .line 64
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 9
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(ZLxaf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Llat;->c:Z

    .line 5
    .line 6
    iput-object p2, p0, Llat;->d:Lxaf;

    .line 7
    .line 8
    return-void
.end method

.method public static a()Llar;
    .locals 2

    .line 1
    new-instance v0, Llar;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Llar;->c(Z)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Llat;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Llat;

    .line 10
    .line 11
    iget-boolean v1, p0, Llat;->c:Z

    .line 12
    .line 13
    iget-boolean v3, p1, Llat;->c:Z

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Llat;->d:Lxaf;

    .line 18
    .line 19
    iget-object p1, p1, Llat;->d:Lxaf;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-nez p0, :cond_1

    .line 26
    .line 27
    :cond_0
    move v0, v2

    .line 28
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iget-boolean v1, p0, Llat;->c:Z

    .line 3
    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const/16 v0, 0x4d5

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/16 v0, 0x4cf

    .line 10
    .line 11
    :goto_0
    iget-object p0, p0, Llat;->d:Lxaf;

    .line 12
    .line 13
    const v1, 0xf4243

    .line 14
    .line 15
    .line 16
    xor-int/2addr v0, v1

    .line 17
    mul-int/2addr v0, v1

    .line 18
    invoke-virtual {p0}, Lxaf;->hashCode()I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    xor-int/2addr v0, p0

    .line 23
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Llat;->d:Lxaf;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v2, "DownloadConstraints{requireUnmeteredNetwork="

    .line 10
    .line 11
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    iget-boolean p0, p0, Llat;->c:Z

    .line 15
    .line 16
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    const-string p0, ", requiredNetworkTypes="

    .line 20
    .line 21
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    const/16 p0, 0x7d

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method
