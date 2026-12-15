.class public final synthetic Lvnm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;JLjava/lang/Object;I)V
    .locals 0

    .line 1
    iput p5, p0, Lvnm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvnm;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-wide p2, p0, Lvnm;->a:J

    .line 9
    .line 10
    iput-object p4, p0, Lvnm;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 6

    .line 1
    iget v0, p0, Lvnm;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    check-cast p1, Ltyb;

    .line 6
    .line 7
    iget-wide v0, p1, Ltyb;->f:J

    .line 8
    .line 9
    iget-wide v2, p0, Lvnm;->a:J

    .line 10
    .line 11
    cmp-long v0, v2, v0

    .line 12
    .line 13
    if-lez v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lvnm;->c:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object p0, p0, Lvnm;->b:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p1}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v1, Ltyb;

    .line 29
    .line 30
    iget v4, v1, Ltyb;->b:I

    .line 31
    .line 32
    or-int/lit8 v4, v4, 0x8

    .line 33
    .line 34
    iput v4, v1, Ltyb;->b:I

    .line 35
    .line 36
    iput-wide v2, v1, Ltyb;->f:J

    .line 37
    .line 38
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Ltyb;

    .line 43
    .line 44
    check-cast p0, Lubv;

    .line 45
    .line 46
    iget-object p0, p0, Lubv;->b:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v0, Ltya;

    .line 49
    .line 50
    invoke-interface {p0, v0, p1}, Lubx;->h(Ltya;Ltyb;)Lycb;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 56
    .line 57
    new-instance p1, Lybx;

    .line 58
    .line 59
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    move-object p0, p1

    .line 63
    goto :goto_0

    .line 64
    :cond_1
    check-cast p1, Ljava/lang/Long;

    .line 65
    .line 66
    iget-wide v0, p0, Lvnm;->a:J

    .line 67
    .line 68
    const-wide/16 v2, 0x0

    .line 69
    .line 70
    cmp-long v2, v0, v2

    .line 71
    .line 72
    const/4 v3, 0x0

    .line 73
    if-ltz v2, :cond_2

    .line 74
    .line 75
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 76
    .line 77
    .line 78
    move-result-wide v4

    .line 79
    cmp-long v2, v0, v4

    .line 80
    .line 81
    if-gtz v2, :cond_2

    .line 82
    .line 83
    const/4 v3, 0x1

    .line 84
    :cond_2
    iget-object v2, p0, Lvnm;->c:Ljava/lang/Object;

    .line 85
    .line 86
    iget-object p0, p0, Lvnm;->b:Ljava/lang/Object;

    .line 87
    .line 88
    const-string v4, "Offset for write (%s) out of range of existing file size (%s bytes)"

    .line 89
    .line 90
    invoke-static {v3, v4, v0, v1, p1}, Lwcs;->bo(ZLjava/lang/String;JLjava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    new-instance p1, Lvni;

    .line 94
    .line 95
    check-cast p0, Lvnn;

    .line 96
    .line 97
    check-cast v2, Llav;

    .line 98
    .line 99
    invoke-direct {p1, p0, v2, v0, v1}, Lvni;-><init>(Lvnn;Llav;J)V

    .line 100
    .line 101
    .line 102
    iget-object v0, p0, Lvnn;->b:Ljava/util/concurrent/Executor;

    .line 103
    .line 104
    iget-object p0, p0, Lvnn;->c:Lybg;

    .line 105
    .line 106
    invoke-virtual {p0, p1, v0}, Lybg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0
.end method
