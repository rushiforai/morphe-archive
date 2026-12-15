.class public final Lsyh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/Map;

.field public final b:Ljava/util/Map;

.field public final c:Z

.field private final d:Lkxh;

.field private final e:Lkxw;

.field private final f:Lj$/time/Instant;

.field private final g:Lj$/time/Instant;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 48
    const/4 v0, 0x0

    invoke-direct {p0, v0}, Lsyh;-><init>([B)V

    return-void
.end method

.method public constructor <init>(Ljava/util/Map;Ljava/util/Map;Lkxw;ZLj$/time/Instant;Lj$/time/Instant;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "lpVersionPerLocale"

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
    const-string v0, "unformattedDictatedText"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p5, :cond_2

    .line 16
    .line 17
    const-string v0, "lastKeyboardOpenTime"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    if-nez p6, :cond_3

    .line 23
    .line 24
    const-string v0, "lastKeyboardCloseTime"

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :cond_3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 30
    .line 31
    .line 32
    const/4 v0, 0x0

    .line 33
    iput-object v0, p0, Lsyh;->d:Lkxh;

    .line 34
    .line 35
    iput-object p1, p0, Lsyh;->a:Ljava/util/Map;

    .line 36
    .line 37
    iput-object p2, p0, Lsyh;->b:Ljava/util/Map;

    .line 38
    .line 39
    iput-object p3, p0, Lsyh;->e:Lkxw;

    .line 40
    .line 41
    iput-boolean p4, p0, Lsyh;->c:Z

    .line 42
    .line 43
    iput-object p5, p0, Lsyh;->f:Lj$/time/Instant;

    .line 44
    .line 45
    iput-object p6, p0, Lsyh;->g:Lj$/time/Instant;

    .line 46
    .line 47
    return-void
.end method

.method public synthetic constructor <init>([B)V
    .locals 7

    .line 49
    sget-object v2, Lacup;->a:Lacup;

    sget-object v3, Lkxw;->a:Lkxw;

    const-string p1, "getDefaultInstance(...)"

    invoke-static {v3, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 50
    sget-object v5, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    const-string p1, "EPOCH"

    invoke-static {v5, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    sget-object v6, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 51
    invoke-static {v6, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const/4 v1, 0x0

    const/4 v4, 0x0

    move-object v0, p0

    .line 52
    invoke-direct/range {v0 .. v6}, Lsyh;-><init>(Ljava/util/Map;Ljava/util/Map;Lkxw;ZLj$/time/Instant;Lj$/time/Instant;)V

    return-void
.end method

.method public static synthetic a(Lsyh;Ljava/util/Map;Ljava/util/Map;Lkxw;ZLj$/time/Instant;Lj$/time/Instant;I)Lsyh;
    .locals 1

    .line 1
    and-int/lit8 v0, p7, 0x1

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lsyh;->d:Lkxh;

    .line 6
    .line 7
    :cond_0
    and-int/lit8 v0, p7, 0x2

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-object p1, p0, Lsyh;->a:Ljava/util/Map;

    .line 12
    .line 13
    :cond_1
    and-int/lit8 v0, p7, 0x4

    .line 14
    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    iget-object p2, p0, Lsyh;->b:Ljava/util/Map;

    .line 18
    .line 19
    :cond_2
    and-int/lit8 v0, p7, 0x8

    .line 20
    .line 21
    if-eqz v0, :cond_3

    .line 22
    .line 23
    iget-object p3, p0, Lsyh;->e:Lkxw;

    .line 24
    .line 25
    :cond_3
    and-int/lit8 v0, p7, 0x10

    .line 26
    .line 27
    if-eqz v0, :cond_4

    .line 28
    .line 29
    iget-boolean p4, p0, Lsyh;->c:Z

    .line 30
    .line 31
    :cond_4
    and-int/lit8 v0, p7, 0x20

    .line 32
    .line 33
    if-eqz v0, :cond_5

    .line 34
    .line 35
    iget-object p5, p0, Lsyh;->f:Lj$/time/Instant;

    .line 36
    .line 37
    :cond_5
    and-int/lit8 p7, p7, 0x40

    .line 38
    .line 39
    if-eqz p7, :cond_6

    .line 40
    .line 41
    iget-object p6, p0, Lsyh;->g:Lj$/time/Instant;

    .line 42
    .line 43
    :cond_6
    if-nez p2, :cond_7

    .line 44
    .line 45
    const-string p0, "lpVersionPerLocale"

    .line 46
    .line 47
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    :cond_7
    if-nez p3, :cond_8

    .line 51
    .line 52
    const-string p0, "unformattedDictatedText"

    .line 53
    .line 54
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    :cond_8
    if-nez p5, :cond_9

    .line 58
    .line 59
    const-string p0, "lastKeyboardOpenTime"

    .line 60
    .line 61
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :cond_9
    if-nez p6, :cond_a

    .line 65
    .line 66
    const-string p0, "lastKeyboardCloseTime"

    .line 67
    .line 68
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    :cond_a
    new-instance p0, Lsyh;

    .line 72
    .line 73
    invoke-direct/range {p0 .. p6}, Lsyh;-><init>(Ljava/util/Map;Ljava/util/Map;Lkxw;ZLj$/time/Instant;Lj$/time/Instant;)V

    .line 74
    .line 75
    .line 76
    return-object p0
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
    instance-of v1, p1, Lsyh;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lsyh;

    .line 10
    .line 11
    iget-object v1, p1, Lsyh;->d:Lkxh;

    .line 12
    .line 13
    iget-object v1, p0, Lsyh;->a:Ljava/util/Map;

    .line 14
    .line 15
    iget-object v3, p1, Lsyh;->a:Ljava/util/Map;

    .line 16
    .line 17
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    iget-object v1, p0, Lsyh;->b:Ljava/util/Map;

    .line 24
    .line 25
    iget-object v3, p1, Lsyh;->b:Ljava/util/Map;

    .line 26
    .line 27
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_0

    .line 32
    .line 33
    iget-object v1, p0, Lsyh;->e:Lkxw;

    .line 34
    .line 35
    iget-object v3, p1, Lsyh;->e:Lkxw;

    .line 36
    .line 37
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-eqz v1, :cond_0

    .line 42
    .line 43
    iget-boolean v1, p0, Lsyh;->c:Z

    .line 44
    .line 45
    iget-boolean v3, p1, Lsyh;->c:Z

    .line 46
    .line 47
    if-ne v1, v3, :cond_0

    .line 48
    .line 49
    iget-object v1, p0, Lsyh;->f:Lj$/time/Instant;

    .line 50
    .line 51
    iget-object v3, p1, Lsyh;->f:Lj$/time/Instant;

    .line 52
    .line 53
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-eqz v1, :cond_0

    .line 58
    .line 59
    iget-object p0, p0, Lsyh;->g:Lj$/time/Instant;

    .line 60
    .line 61
    iget-object p1, p1, Lsyh;->g:Lj$/time/Instant;

    .line 62
    .line 63
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    if-nez p0, :cond_1

    .line 68
    .line 69
    :cond_0
    move v0, v2

    .line 70
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object v0, p0, Lsyh;->a:Ljava/util/Map;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    :goto_0
    iget-object v1, p0, Lsyh;->b:Ljava/util/Map;

    .line 12
    .line 13
    mul-int/lit8 v0, v0, 0x1f

    .line 14
    .line 15
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    add-int/2addr v0, v1

    .line 20
    iget-object v1, p0, Lsyh;->e:Lkxw;

    .line 21
    .line 22
    mul-int/lit8 v0, v0, 0x1f

    .line 23
    .line 24
    invoke-virtual {v1}, Laaxe;->hashCode()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    add-int/2addr v0, v1

    .line 29
    iget-boolean v1, p0, Lsyh;->c:Z

    .line 30
    .line 31
    iget-object v2, p0, Lsyh;->f:Lj$/time/Instant;

    .line 32
    .line 33
    mul-int/lit8 v0, v0, 0x1f

    .line 34
    .line 35
    invoke-static {v1}, La;->i(Z)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    add-int/2addr v0, v1

    .line 40
    mul-int/lit8 v0, v0, 0x1f

    .line 41
    .line 42
    invoke-virtual {v2}, Lj$/time/Instant;->hashCode()I

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    add-int/2addr v0, v1

    .line 47
    iget-object p0, p0, Lsyh;->g:Lj$/time/Instant;

    .line 48
    .line 49
    mul-int/lit8 v0, v0, 0x1f

    .line 50
    .line 51
    invoke-virtual {p0}, Lj$/time/Instant;->hashCode()I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    add-int/2addr v0, p0

    .line 56
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "Snapshot(configEligibility=null, configEligibilityPerLocale="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lsyh;->a:Ljava/util/Map;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", lpVersionPerLocale="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Lsyh;->b:Ljava/util/Map;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", unformattedDictatedText="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lsyh;->e:Lkxw;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, ", userMetricsDisabled="

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget-boolean v1, p0, Lsyh;->c:Z

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v1, ", lastKeyboardOpenTime="

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    iget-object v1, p0, Lsyh;->f:Lj$/time/Instant;

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    const-string v1, ", lastKeyboardCloseTime="

    .line 54
    .line 55
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    iget-object p0, p0, Lsyh;->g:Lj$/time/Instant;

    .line 59
    .line 60
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const/16 p0, 0x29

    .line 64
    .line 65
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0
.end method
