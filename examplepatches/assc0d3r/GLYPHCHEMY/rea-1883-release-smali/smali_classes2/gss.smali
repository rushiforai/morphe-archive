.class public final Lgss;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic f:I


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/lang/String;

.field public final c:J

.field public final d:J

.field public final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    const-string v2, "SELECT emoji, base_variant_emoji, truncated_timestamp_millis, last_event_millis, shares FROM emoji_shares"

    .line 12
    .line 13
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 14
    .line 15
    .line 16
    invoke-static {v0, v1}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;JJI)V
    .locals 0

    .line 56
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgss;->a:Ljava/lang/String;

    iput-object p2, p0, Lgss;->b:Ljava/lang/String;

    iput-wide p3, p0, Lgss;->c:J

    iput-wide p5, p0, Lgss;->d:J

    iput p7, p0, Lgss;->e:I

    return-void
.end method

.method public constructor <init>(Lrin;)V
    .locals 8

    .line 1
    const-string v0, "emoji"

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-virtual {p1, v0}, Lrin;->c(I)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const-string v0, "base_variant_emoji"

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    invoke-virtual {p1, v0}, Lrin;->c(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    const-string v0, "truncated_timestamp_millis"

    .line 22
    .line 23
    invoke-virtual {p1, v0}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    invoke-virtual {p1, v0}, Lrin;->getLong(I)J

    .line 28
    .line 29
    .line 30
    move-result-wide v3

    .line 31
    const-string v0, "last_event_millis"

    .line 32
    .line 33
    invoke-virtual {p1, v0}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    invoke-virtual {p1, v0}, Lrin;->getLong(I)J

    .line 38
    .line 39
    .line 40
    move-result-wide v5

    .line 41
    const-string v0, "shares"

    .line 42
    .line 43
    invoke-virtual {p1, v0}, Lrin;->getColumnIndexOrThrow(Ljava/lang/String;)I

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    invoke-virtual {p1, v0}, Lrin;->getInt(I)I

    .line 48
    .line 49
    .line 50
    move-result v7

    .line 51
    move-object v0, p0

    .line 52
    invoke-direct/range {v0 .. v7}, Lgss;-><init>(Ljava/lang/String;Ljava/lang/String;JJI)V

    .line 53
    .line 54
    .line 55
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 6

    .line 1
    instance-of v0, p1, Lgss;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lgss;

    .line 7
    .line 8
    iget-object v0, p0, Lgss;->a:Ljava/lang/String;

    .line 9
    .line 10
    iget-object v2, p1, Lgss;->a:Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lgss;->b:Ljava/lang/String;

    .line 19
    .line 20
    iget-object v2, p1, Lgss;->b:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    iget-wide v2, p0, Lgss;->c:J

    .line 29
    .line 30
    iget-wide v4, p1, Lgss;->c:J

    .line 31
    .line 32
    cmp-long v0, v2, v4

    .line 33
    .line 34
    if-nez v0, :cond_0

    .line 35
    .line 36
    iget-wide v2, p0, Lgss;->d:J

    .line 37
    .line 38
    iget-wide v4, p1, Lgss;->d:J

    .line 39
    .line 40
    cmp-long v0, v2, v4

    .line 41
    .line 42
    if-nez v0, :cond_0

    .line 43
    .line 44
    iget p0, p0, Lgss;->e:I

    .line 45
    .line 46
    iget p1, p1, Lgss;->e:I

    .line 47
    .line 48
    if-ne p0, p1, :cond_0

    .line 49
    .line 50
    const/4 v1, 0x1

    .line 51
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 6

    .line 1
    iget-object v0, p0, Lgss;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Lgss;->b:Ljava/lang/String;

    .line 4
    .line 5
    iget-wide v2, p0, Lgss;->c:J

    .line 6
    .line 7
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x5

    .line 12
    new-array v3, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v4, 0x2

    .line 15
    aput-object v2, v3, v4

    .line 16
    .line 17
    iget-wide v4, p0, Lgss;->d:J

    .line 18
    .line 19
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    const/4 v4, 0x3

    .line 24
    aput-object v2, v3, v4

    .line 25
    .line 26
    iget p0, p0, Lgss;->e:I

    .line 27
    .line 28
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    const/4 v2, 0x0

    .line 33
    aput-object v0, v3, v2

    .line 34
    .line 35
    const/4 v0, 0x1

    .line 36
    aput-object v1, v3, v0

    .line 37
    .line 38
    const/4 v0, 0x4

    .line 39
    aput-object p0, v3, v0

    .line 40
    .line 41
    invoke-static {v3}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "emoji"

    .line 6
    .line 7
    iget-object v2, p0, Lgss;->a:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    const-string v1, "baseVariantEmoji"

    .line 13
    .line 14
    iget-object v2, p0, Lgss;->b:Ljava/lang/String;

    .line 15
    .line 16
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    const-string v1, "truncatedTimestamp"

    .line 20
    .line 21
    iget-wide v2, p0, Lgss;->c:J

    .line 22
    .line 23
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 24
    .line 25
    .line 26
    const-string v1, "timestamp"

    .line 27
    .line 28
    iget-wide v2, p0, Lgss;->d:J

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 31
    .line 32
    .line 33
    const-string v1, "shares"

    .line 34
    .line 35
    iget p0, p0, Lgss;->e:I

    .line 36
    .line 37
    invoke-virtual {v0, v1, p0}, Lwrj;->f(Ljava/lang/String;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method
