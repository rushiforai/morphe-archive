.class public Lbbr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lbbh;

.field public final b:Lbbs;


# direct methods
.method public constructor <init>(Ljava/lang/Object;Lbbh;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbbi;

    .line 5
    .line 6
    invoke-direct {v0}, Lbbi;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Lbbr;->a:Lbbh;

    .line 10
    .line 11
    sget-object p2, Lbbq;->d:Lya;

    .line 12
    .line 13
    invoke-virtual {p2}, Lya;->g()V

    .line 14
    .line 15
    .line 16
    sget-object p2, Lbbq;->c:Lbbl;

    .line 17
    .line 18
    new-instance v0, Lbbs;

    .line 19
    .line 20
    iget-wide v1, p2, Lbbm;->b:J

    .line 21
    .line 22
    invoke-direct {v0, v1, v2, p1}, Lbbs;-><init>(JLjava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    instance-of p2, p2, Lbbl;

    .line 26
    .line 27
    if-nez p2, :cond_0

    .line 28
    .line 29
    new-instance p2, Lbbs;

    .line 30
    .line 31
    const-wide/16 v1, 0x1

    .line 32
    .line 33
    invoke-direct {p2, v1, v2, p1}, Lbbs;-><init>(JLjava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    iput-object p2, v0, Lbbs;->b:Lbbs;

    .line 37
    .line 38
    :cond_0
    iput-object v0, p0, Lbbr;->b:Lbbs;

    .line 39
    .line 40
    return-void
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 6

    .line 1
    sget-object v0, Lbbq;->d:Lya;

    .line 2
    .line 3
    invoke-virtual {v0}, Lya;->g()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lbbq;->c:Lbbl;

    .line 7
    .line 8
    iget-object v2, p0, Lbbr;->b:Lbbs;

    .line 9
    .line 10
    iget-wide v3, v1, Lbbm;->b:J

    .line 11
    .line 12
    iget-object v5, v1, Lbbm;->a:Lbbp;

    .line 13
    .line 14
    invoke-static {v2, v3, v4}, Lbbq;->a(Lbbs;J)Lbbs;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    if-nez v2, :cond_1

    .line 19
    .line 20
    sget-object v2, Lbbq;->a:Ljava/lang/Object;

    .line 21
    .line 22
    monitor-enter v2

    .line 23
    :try_start_0
    invoke-virtual {v0}, Lya;->g()V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lbbr;->b:Lbbs;

    .line 27
    .line 28
    iget-wide v3, v1, Lbbm;->b:J

    .line 29
    .line 30
    iget-object v1, v1, Lbbm;->a:Lbbp;

    .line 31
    .line 32
    invoke-static {v0, v3, v4}, Lbbq;->a(Lbbs;J)Lbbs;

    .line 33
    .line 34
    .line 35
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 36
    monitor-exit v2

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    move-object v2, v0

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string v0, "Reading a state that was created after the snapshot was taken or in a snapshot that has not yet been applied"

    .line 44
    .line 45
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :catchall_0
    move-exception p0

    .line 50
    monitor-exit v2

    .line 51
    throw p0

    .line 52
    :cond_1
    :goto_0
    iget-object v0, v2, Lbbs;->c:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-virtual {p0}, Lbbr;->hashCode()I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    new-instance v1, Ljava/lang/StringBuilder;

    .line 59
    .line 60
    const-string v2, "MutableState(value="

    .line 61
    .line 62
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    const-string v0, ")@"

    .line 69
    .line 70
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    return-object p0
.end method
