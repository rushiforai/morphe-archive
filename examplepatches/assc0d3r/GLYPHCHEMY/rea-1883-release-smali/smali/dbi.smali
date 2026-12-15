.class public final synthetic Ldbi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:I

.field public final synthetic c:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(ILjava/lang/String;I)V
    .locals 0

    .line 1
    iput p3, p0, Ldbi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p3, "UPDATE workspec SET stop_reason=? WHERE id=?"

    .line 7
    .line 8
    iput-object p3, p0, Ldbi;->a:Ljava/lang/String;

    .line 9
    .line 10
    iput p1, p0, Ldbi;->b:I

    .line 11
    .line 12
    iput-object p2, p0, Ldbi;->c:Ljava/lang/String;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 15
    iput p3, p0, Ldbi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p3, "SELECT * FROM SystemIdInfo WHERE work_spec_id=? AND generation=?"

    iput-object p3, p0, Ldbi;->a:Ljava/lang/String;

    iput-object p1, p0, Ldbi;->c:Ljava/lang/String;

    iput p2, p0, Ldbi;->b:I

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Ldbi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const-string v3, "_connection"

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    check-cast p1, Lclq;

    .line 10
    .line 11
    iget v0, p0, Ldbi;->b:I

    .line 12
    .line 13
    iget-object v4, p0, Ldbi;->c:Ljava/lang/String;

    .line 14
    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Ldbi;->a:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :try_start_0
    invoke-interface {p0, v2, v4}, Lckx;->j(ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    int-to-long v2, v0

    .line 30
    invoke-interface {p0, v1, v2, v3}, Lckx;->h(IJ)V

    .line 31
    .line 32
    .line 33
    const-string p1, "work_spec_id"

    .line 34
    .line 35
    invoke-static {p0, p1}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    const-string v0, "generation"

    .line 40
    .line 41
    invoke-static {p0, v0}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    const-string v1, "system_id"

    .line 46
    .line 47
    invoke-static {p0, v1}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    invoke-interface {p0}, Lckx;->m()Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    if-eqz v2, :cond_1

    .line 56
    .line 57
    invoke-interface {p0, p1}, Lckx;->e(I)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-interface {p0, v0}, Lckx;->c(I)J

    .line 62
    .line 63
    .line 64
    move-result-wide v2

    .line 65
    long-to-int v0, v2

    .line 66
    invoke-interface {p0, v1}, Lckx;->c(I)J

    .line 67
    .line 68
    .line 69
    move-result-wide v1

    .line 70
    long-to-int v1, v1

    .line 71
    new-instance v2, Ldav;

    .line 72
    .line 73
    invoke-direct {v2, p1, v0, v1}, Ldav;-><init>(Ljava/lang/String;II)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    const/4 v2, 0x0

    .line 78
    :goto_0
    invoke-interface {p0}, Lckx;->close()V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :catchall_0
    move-exception p1

    .line 83
    invoke-interface {p0}, Lckx;->close()V

    .line 84
    .line 85
    .line 86
    throw p1

    .line 87
    :cond_2
    check-cast p1, Lclq;

    .line 88
    .line 89
    iget-object v0, p0, Ldbi;->c:Ljava/lang/String;

    .line 90
    .line 91
    iget v4, p0, Ldbi;->b:I

    .line 92
    .line 93
    if-nez p1, :cond_3

    .line 94
    .line 95
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    :cond_3
    iget-object p0, p0, Ldbi;->a:Ljava/lang/String;

    .line 99
    .line 100
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    int-to-long v3, v4

    .line 105
    :try_start_1
    invoke-interface {p0, v2, v3, v4}, Lckx;->h(IJ)V

    .line 106
    .line 107
    .line 108
    invoke-interface {p0, v1, v0}, Lckx;->j(ILjava/lang/String;)V

    .line 109
    .line 110
    .line 111
    invoke-interface {p0}, Lckx;->m()Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 112
    .line 113
    .line 114
    invoke-interface {p0}, Lckx;->close()V

    .line 115
    .line 116
    .line 117
    sget-object v2, Lactx;->a:Lactx;

    .line 118
    .line 119
    :goto_1
    return-object v2

    .line 120
    :catchall_1
    move-exception p1

    .line 121
    invoke-interface {p0}, Lckx;->close()V

    .line 122
    .line 123
    .line 124
    throw p1
.end method
