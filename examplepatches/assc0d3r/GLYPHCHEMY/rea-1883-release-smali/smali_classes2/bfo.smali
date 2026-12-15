.class public final Lbfo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:I


# instance fields
.field public b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lagg;)V
    .locals 0

    .line 24
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbfo;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lbfr;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lbfo;->b:Ljava/lang/Object;

    .line 6
    .line 7
    new-instance v0, Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v0, p0, Lbfo;->c:Ljava/lang/Object;

    .line 13
    .line 14
    sget v0, Lbfo;->a:I

    .line 15
    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    sput v0, Lbfo;->a:I

    .line 19
    .line 20
    iput-object p1, p0, Lbfo;->b:Ljava/lang/Object;

    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>(Lpn;)V
    .locals 1

    .line 23
    const-string v0, "cameraStateAdapter"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbfo;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lbfi;J)J
    .locals 9

    .line 1
    iget-object v0, p1, Lbfi;->d:Lbfr;

    .line 2
    .line 3
    instance-of v1, v0, Lbfm;

    .line 4
    .line 5
    if-nez v1, :cond_3

    .line 6
    .line 7
    iget-object v1, p1, Lbfi;->j:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, 0x0

    .line 14
    move-wide v4, p2

    .line 15
    :goto_0
    if-ge v3, v2, :cond_1

    .line 16
    .line 17
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v6

    .line 21
    check-cast v6, Lbfg;

    .line 22
    .line 23
    instance-of v7, v6, Lbfi;

    .line 24
    .line 25
    if-eqz v7, :cond_0

    .line 26
    .line 27
    check-cast v6, Lbfi;

    .line 28
    .line 29
    iget-object v7, v6, Lbfi;->d:Lbfr;

    .line 30
    .line 31
    if-eq v7, v0, :cond_0

    .line 32
    .line 33
    iget v7, v6, Lbfi;->e:I

    .line 34
    .line 35
    int-to-long v7, v7

    .line 36
    add-long/2addr v7, p2

    .line 37
    invoke-virtual {p0, v6, v7, v8}, Lbfo;->a(Lbfi;J)J

    .line 38
    .line 39
    .line 40
    move-result-wide v6

    .line 41
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->min(JJ)J

    .line 42
    .line 43
    .line 44
    move-result-wide v4

    .line 45
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    iget-object v1, v0, Lbfr;->k:Lbfi;

    .line 49
    .line 50
    if-ne p1, v1, :cond_2

    .line 51
    .line 52
    invoke-virtual {v0}, Lbfr;->a()J

    .line 53
    .line 54
    .line 55
    move-result-wide v1

    .line 56
    iget-object p1, v0, Lbfr;->j:Lbfi;

    .line 57
    .line 58
    sub-long/2addr p2, v1

    .line 59
    invoke-virtual {p0, p1, p2, p3}, Lbfo;->a(Lbfi;J)J

    .line 60
    .line 61
    .line 62
    move-result-wide v0

    .line 63
    invoke-static {v4, v5, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 64
    .line 65
    .line 66
    move-result-wide v0

    .line 67
    iget p0, p1, Lbfi;->e:I

    .line 68
    .line 69
    int-to-long p0, p0

    .line 70
    sub-long/2addr p2, p0

    .line 71
    invoke-static {v0, v1, p2, p3}, Ljava/lang/Math;->min(JJ)J

    .line 72
    .line 73
    .line 74
    move-result-wide p2

    .line 75
    goto :goto_1

    .line 76
    :cond_2
    move-wide p2, v4

    .line 77
    :cond_3
    :goto_1
    return-wide p2
.end method

.method public final b(Lbfi;J)J
    .locals 9

    .line 1
    iget-object v0, p1, Lbfi;->d:Lbfr;

    .line 2
    .line 3
    instance-of v1, v0, Lbfm;

    .line 4
    .line 5
    if-nez v1, :cond_3

    .line 6
    .line 7
    iget-object v1, p1, Lbfi;->j:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, 0x0

    .line 14
    move-wide v4, p2

    .line 15
    :goto_0
    if-ge v3, v2, :cond_1

    .line 16
    .line 17
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v6

    .line 21
    check-cast v6, Lbfg;

    .line 22
    .line 23
    instance-of v7, v6, Lbfi;

    .line 24
    .line 25
    if-eqz v7, :cond_0

    .line 26
    .line 27
    check-cast v6, Lbfi;

    .line 28
    .line 29
    iget-object v7, v6, Lbfi;->d:Lbfr;

    .line 30
    .line 31
    if-eq v7, v0, :cond_0

    .line 32
    .line 33
    iget v7, v6, Lbfi;->e:I

    .line 34
    .line 35
    int-to-long v7, v7

    .line 36
    add-long/2addr v7, p2

    .line 37
    invoke-virtual {p0, v6, v7, v8}, Lbfo;->b(Lbfi;J)J

    .line 38
    .line 39
    .line 40
    move-result-wide v6

    .line 41
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->max(JJ)J

    .line 42
    .line 43
    .line 44
    move-result-wide v4

    .line 45
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    iget-object v1, v0, Lbfr;->j:Lbfi;

    .line 49
    .line 50
    if-ne p1, v1, :cond_2

    .line 51
    .line 52
    invoke-virtual {v0}, Lbfr;->a()J

    .line 53
    .line 54
    .line 55
    move-result-wide v1

    .line 56
    iget-object p1, v0, Lbfr;->k:Lbfi;

    .line 57
    .line 58
    add-long/2addr p2, v1

    .line 59
    invoke-virtual {p0, p1, p2, p3}, Lbfo;->b(Lbfi;J)J

    .line 60
    .line 61
    .line 62
    move-result-wide v0

    .line 63
    invoke-static {v4, v5, v0, v1}, Ljava/lang/Math;->max(JJ)J

    .line 64
    .line 65
    .line 66
    move-result-wide v0

    .line 67
    iget p0, p1, Lbfi;->e:I

    .line 68
    .line 69
    int-to-long p0, p0

    .line 70
    sub-long/2addr p2, p0

    .line 71
    invoke-static {v0, v1, p2, p3}, Ljava/lang/Math;->max(JJ)J

    .line 72
    .line 73
    .line 74
    move-result-wide p2

    .line 75
    goto :goto_1

    .line 76
    :cond_2
    move-wide p2, v4

    .line 77
    :cond_3
    :goto_1
    return-wide p2
.end method

.method public final c()Lahd;
    .locals 0

    .line 1
    iget-object p0, p0, Lbfo;->b:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lahd;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const-string p0, "cameraGraph"

    .line 9
    .line 10
    invoke-static {p0}, Lacyo;->j(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    :goto_0
    return-object p0
.end method
