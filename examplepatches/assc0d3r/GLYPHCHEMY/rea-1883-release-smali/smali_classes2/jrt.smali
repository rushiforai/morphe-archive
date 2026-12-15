.class public final Ljrt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lomh;


# instance fields
.field public final b:Lqzm;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "max_feature_header_pack_impressions"

    .line 2
    .line 3
    const-wide/16 v1, 0x0

    .line 4
    .line 5
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Ljrt;->a:Lomh;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lqzm;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljrt;->b:Lqzm;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 2

    .line 1
    iget-object p0, p0, Ljrt;->b:Lqzm;

    .line 2
    .line 3
    const-string v0, "pref_key_feature_pack_shown_count_key"

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {p0, v0, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final b(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Ljrt;->b:Lqzm;

    .line 2
    .line 3
    const-string v0, "pref_key_feature_pack_shown_count_key"

    .line 4
    .line 5
    invoke-virtual {p0, v0, p1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final c(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object p0, p0, Ljrt;->b:Lqzm;

    .line 2
    .line 3
    const-string v0, "pref_key_last_interacted_feature_pack_id_key"

    .line 4
    .line 5
    invoke-virtual {p0, v0, p1}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string p1, "pref_key_feature_pack_shown_count_key"

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p0, p1, v0}, Lcgm;->g(Ljava/lang/String;I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final d(Lwrk;)Z
    .locals 6

    .line 1
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iget-object v0, p0, Ljrt;->b:Lqzm;

    .line 13
    .line 14
    const-string v2, "pref_key_last_interacted_feature_pack_id_key"

    .line 15
    .line 16
    const-string v3, ""

    .line 17
    .line 18
    invoke-virtual {v0, v2, v3}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast p1, Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    sget-object p1, Ljrt;->a:Lomh;

    .line 31
    .line 32
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Ljava/lang/Long;

    .line 37
    .line 38
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 39
    .line 40
    .line 41
    move-result-wide v2

    .line 42
    const-wide/16 v4, 0x0

    .line 43
    .line 44
    cmp-long v0, v2, v4

    .line 45
    .line 46
    if-lez v0, :cond_0

    .line 47
    .line 48
    invoke-virtual {p0}, Ljrt;->a()I

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    int-to-long v2, p0

    .line 53
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Ljava/lang/Long;

    .line 58
    .line 59
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 60
    .line 61
    .line 62
    move-result-wide p0

    .line 63
    cmp-long p0, v2, p0

    .line 64
    .line 65
    if-gez p0, :cond_1

    .line 66
    .line 67
    :cond_0
    const/4 v1, 0x1

    .line 68
    :cond_1
    return v1
.end method

.method public final e(Lhbk;Lqhw;)V
    .locals 8

    .line 1
    iget-object v0, p0, Ljrt;->b:Lqzm;

    .line 2
    .line 3
    iget-object p1, p1, Lhbk;->b:Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "pref_key_last_feature_pack_id_key"

    .line 6
    .line 7
    const-string v2, ""

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v3, 0x1

    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0, v3}, Ljrt;->b(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1, p1}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {p0}, Ljrt;->a()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    add-int/2addr v0, v3

    .line 32
    invoke-virtual {p0, v0}, Ljrt;->b(I)V

    .line 33
    .line 34
    .line 35
    sget-object v1, Ljrt;->a:Lomh;

    .line 36
    .line 37
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    check-cast v2, Ljava/lang/Long;

    .line 42
    .line 43
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 44
    .line 45
    .line 46
    move-result-wide v4

    .line 47
    const-wide/16 v6, 0x0

    .line 48
    .line 49
    cmp-long v2, v4, v6

    .line 50
    .line 51
    if-lez v2, :cond_1

    .line 52
    .line 53
    int-to-long v4, v0

    .line 54
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    check-cast v0, Ljava/lang/Long;

    .line 59
    .line 60
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 61
    .line 62
    .line 63
    move-result-wide v0

    .line 64
    cmp-long v0, v4, v0

    .line 65
    .line 66
    if-ltz v0, :cond_1

    .line 67
    .line 68
    sget-object v0, Lgyq;->a:Lgyq;

    .line 69
    .line 70
    new-array v1, v3, [Ljava/lang/Object;

    .line 71
    .line 72
    sget-object v2, Lgys;->i:Lgys;

    .line 73
    .line 74
    const/4 v3, 0x0

    .line 75
    aput-object v2, v1, v3

    .line 76
    .line 77
    invoke-interface {p2, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p0, p1}, Ljrt;->c(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    :cond_1
    :goto_0
    return-void
.end method
