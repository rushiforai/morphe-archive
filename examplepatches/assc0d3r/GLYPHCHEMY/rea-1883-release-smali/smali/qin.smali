.class public final synthetic Lqin;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lqip;

.field public final synthetic b:Lxqz;

.field public final synthetic c:I

.field public final synthetic d:J

.field public final synthetic e:J


# direct methods
.method public synthetic constructor <init>(Lqip;Lxqz;IJJ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqin;->a:Lqip;

    .line 5
    .line 6
    iput-object p2, p0, Lqin;->b:Lxqz;

    .line 7
    .line 8
    iput p3, p0, Lqin;->c:I

    .line 9
    .line 10
    iput-wide p4, p0, Lqin;->d:J

    .line 11
    .line 12
    iput-wide p6, p0, Lqin;->e:J

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 8

    .line 1
    iget-object v0, p0, Lqin;->a:Lqip;

    .line 2
    .line 3
    iget-object v1, v0, Lqip;->d:Llgb;

    .line 4
    .line 5
    iget-object v2, p0, Lqin;->b:Lxqz;

    .line 6
    .line 7
    invoke-virtual {v1, v2}, Llgb;->f(Laayi;)Llga;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget v2, p0, Lqin;->c:I

    .line 12
    .line 13
    invoke-virtual {v1, v2}, Llfx;->h(I)V

    .line 14
    .line 15
    .line 16
    iget-object v0, v0, Lqip;->f:Ljava/lang/String;

    .line 17
    .line 18
    iput-object v0, v1, Llfx;->h:Ljava/lang/String;

    .line 19
    .line 20
    iget-wide v2, p0, Lqin;->d:J

    .line 21
    .line 22
    const-wide/16 v4, 0x0

    .line 23
    .line 24
    cmp-long v0, v2, v4

    .line 25
    .line 26
    if-lez v0, :cond_0

    .line 27
    .line 28
    iget-wide v6, p0, Lqin;->e:J

    .line 29
    .line 30
    cmp-long p0, v6, v4

    .line 31
    .line 32
    if-lez p0, :cond_0

    .line 33
    .line 34
    iget-object p0, v1, Llfx;->m:Laaxb;

    .line 35
    .line 36
    invoke-virtual {p0}, Laawz;->O()V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Laaxb;->b:Laaxe;

    .line 40
    .line 41
    check-cast v0, Labpv;

    .line 42
    .line 43
    sget-object v4, Labpv;->a:Labpv;

    .line 44
    .line 45
    iget v4, v0, Labpv;->b:I

    .line 46
    .line 47
    or-int/lit8 v4, v4, 0x1

    .line 48
    .line 49
    iput v4, v0, Labpv;->b:I

    .line 50
    .line 51
    iput-wide v2, v0, Labpv;->c:J

    .line 52
    .line 53
    invoke-virtual {p0}, Laawz;->O()V

    .line 54
    .line 55
    .line 56
    iget-object v0, p0, Laaxb;->b:Laaxe;

    .line 57
    .line 58
    check-cast v0, Labpv;

    .line 59
    .line 60
    iget v2, v0, Labpv;->b:I

    .line 61
    .line 62
    or-int/lit8 v2, v2, 0x2

    .line 63
    .line 64
    iput v2, v0, Labpv;->b:I

    .line 65
    .line 66
    iput-wide v6, v0, Labpv;->d:J

    .line 67
    .line 68
    iget-wide v2, v0, Labpv;->c:J

    .line 69
    .line 70
    invoke-static {}, Ljava/util/TimeZone;->getDefault()Ljava/util/TimeZone;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-virtual {v0, v2, v3}, Ljava/util/TimeZone;->getOffset(J)I

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    int-to-long v2, v0

    .line 79
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 80
    .line 81
    const-wide/16 v4, 0x3e8

    .line 82
    .line 83
    div-long/2addr v2, v4

    .line 84
    invoke-virtual {p0}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 88
    .line 89
    check-cast p0, Labpv;

    .line 90
    .line 91
    iget v0, p0, Labpv;->b:I

    .line 92
    .line 93
    const/high16 v4, 0x20000

    .line 94
    .line 95
    or-int/2addr v0, v4

    .line 96
    iput v0, p0, Labpv;->b:I

    .line 97
    .line 98
    iput-wide v2, p0, Labpv;->g:J

    .line 99
    .line 100
    :cond_0
    invoke-virtual {v1}, Llfx;->c()Lmgt;

    .line 101
    .line 102
    .line 103
    return-void
.end method
