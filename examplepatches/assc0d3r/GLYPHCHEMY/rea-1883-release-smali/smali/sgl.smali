.class public final Lsgl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbsj;


# static fields
.field public static final a:Lqev;


# instance fields
.field private final b:Lqzm;

.field private final c:Lmph;

.field private final d:J


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lsgl;->a:Lqev;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqzm;Lmph;J)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "clock"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lsgl;->b:Lqzm;

    .line 12
    .line 13
    iput-object p2, p0, Lsgl;->c:Lmph;

    .line 14
    .line 15
    iput-wide p3, p0, Lsgl;->d:J

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 2

    .line 1
    const-string v0, "undo_access_point_promotion_banner_shown"

    .line 2
    .line 3
    const-string v1, "undo_access_point_already_used"

    .line 4
    .line 5
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object p0, p0, Lsgl;->b:Lqzm;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Lqzm;->ad(Ljava/util/Collection;)V

    .line 16
    .line 17
    .line 18
    sget-object p0, Lactx;->a:Lactx;

    .line 19
    .line 20
    return-object p0
.end method

.method public final synthetic b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget-object v0, p0, Lsgl;->c:Lmph;

    .line 2
    .line 3
    check-cast p1, Lsgp;

    .line 4
    .line 5
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    const-string v1, "toBuilder(...)"

    .line 14
    .line 15
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Lsgl;->b:Lqzm;

    .line 19
    .line 20
    const-string v2, "undo_access_point_promotion_banner_shown"

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    invoke-virtual {v1, v2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    if-eqz v4, :cond_0

    .line 28
    .line 29
    new-instance v4, Lsfs;

    .line 30
    .line 31
    invoke-direct {v4}, Lsfs;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v2, v4, Lsfs;->a:Ljava/lang/String;

    .line 35
    .line 36
    invoke-virtual {v4}, Lsfs;->c()V

    .line 37
    .line 38
    .line 39
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v4, v0}, Lsfs;->d(Lj$/time/Instant;)V

    .line 43
    .line 44
    .line 45
    iget-wide v5, p0, Lsgl;->d:J

    .line 46
    .line 47
    iput-wide v5, v4, Lsfs;->b:J

    .line 48
    .line 49
    invoke-virtual {v4, v0}, Lsfs;->e(Lj$/time/Instant;)V

    .line 50
    .line 51
    .line 52
    iput-wide v5, v4, Lsfs;->c:J

    .line 53
    .line 54
    invoke-virtual {v4, v0}, Lsfs;->b(Lj$/time/Instant;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v4}, Lsfs;->a()Lsft;

    .line 58
    .line 59
    .line 60
    move-result-object v4

    .line 61
    iget-object v4, v4, Lsft;->a:Lsgo;

    .line 62
    .line 63
    invoke-virtual {p1, v2, v4}, Laawz;->aJ(Ljava/lang/String;Lsgo;)V

    .line 64
    .line 65
    .line 66
    :cond_0
    const-string v2, "undo_access_point_already_used"

    .line 67
    .line 68
    invoke-virtual {v1, v2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    if-eqz v1, :cond_1

    .line 73
    .line 74
    new-instance v1, Lsfs;

    .line 75
    .line 76
    invoke-direct {v1}, Lsfs;-><init>()V

    .line 77
    .line 78
    .line 79
    iput-object v2, v1, Lsfs;->a:Ljava/lang/String;

    .line 80
    .line 81
    invoke-virtual {v1}, Lsfs;->c()V

    .line 82
    .line 83
    .line 84
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v1, v0}, Lsfs;->d(Lj$/time/Instant;)V

    .line 88
    .line 89
    .line 90
    iget-wide v3, p0, Lsgl;->d:J

    .line 91
    .line 92
    iput-wide v3, v1, Lsfs;->b:J

    .line 93
    .line 94
    invoke-virtual {v1, v0}, Lsfs;->e(Lj$/time/Instant;)V

    .line 95
    .line 96
    .line 97
    iput-wide v3, v1, Lsfs;->c:J

    .line 98
    .line 99
    invoke-virtual {v1, v0}, Lsfs;->b(Lj$/time/Instant;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v1}, Lsfs;->a()Lsft;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    iget-object p0, p0, Lsft;->a:Lsgo;

    .line 107
    .line 108
    invoke-virtual {p1, v2, p0}, Laawz;->aJ(Ljava/lang/String;Lsgo;)V

    .line 109
    .line 110
    .line 111
    :cond_1
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    const-string p1, "build(...)"

    .line 116
    .line 117
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    return-object p0
.end method

.method public final bridge synthetic c(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    check-cast p1, Lsgp;

    .line 2
    .line 3
    iget-object p0, p0, Lsgl;->b:Lqzm;

    .line 4
    .line 5
    const-string p1, "undo_access_point_promotion_banner_shown"

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lqzm;->al(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    const/4 v0, 0x1

    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    const-string p1, "undo_access_point_already_used"

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lqzm;->al(Ljava/lang/String;)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-nez p0, :cond_0

    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    :cond_0
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    instance-of p0, p1, Lsgl;

    .line 2
    .line 3
    return p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    const p0, 0xbeaf

    .line 2
    .line 3
    .line 4
    return p0
.end method
