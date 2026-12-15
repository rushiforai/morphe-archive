.class public final Luoq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Landroid/content/Context;

.field public b:Ljava/util/concurrent/Executor;

.field public c:Lurx;

.field public d:Z

.field private final e:Ljava/lang/String;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Luoq;->d:Z

    .line 6
    .line 7
    const-string v0, "superpacks"

    .line 8
    .line 9
    iput-object v0, p0, Luoq;->e:Ljava/lang/String;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Lvft;
    .locals 6

    .line 1
    new-instance v0, Laeaf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Laeaf;-><init>([B)V

    .line 5
    .line 6
    .line 7
    const/4 v1, 0x3

    .line 8
    iput v1, v0, Laeaf;->a:I

    .line 9
    .line 10
    iget-object v1, p0, Luoq;->e:Ljava/lang/String;

    .line 11
    .line 12
    iput-object v1, v0, Laeaf;->b:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object v1, p0, Luoq;->c:Lurx;

    .line 15
    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    new-instance v1, Lurz;

    .line 19
    .line 20
    sget-wide v2, Luou;->a:J

    .line 21
    .line 22
    new-instance v2, Ladsv;

    .line 23
    .line 24
    invoke-direct {v2}, Ladsv;-><init>()V

    .line 25
    .line 26
    .line 27
    sget-object v3, Luot;->a:Luot;

    .line 28
    .line 29
    sget-object v4, Ladtq;->a:Ljava/util/TimeZone;

    .line 30
    .line 31
    new-instance v4, Ladxy;

    .line 32
    .line 33
    invoke-direct {v4, v3}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    iput-object v4, v2, Ladsv;->y:Ladxy;

    .line 37
    .line 38
    sget-wide v3, Luou;->a:J

    .line 39
    .line 40
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 41
    .line 42
    invoke-virtual {v2, v3, v4, v5}, Ladsv;->a(JLjava/util/concurrent/TimeUnit;)V

    .line 43
    .line 44
    .line 45
    sget-wide v3, Luou;->b:J

    .line 46
    .line 47
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 48
    .line 49
    invoke-virtual {v2, v3, v4, v5}, Ladsv;->b(JLjava/util/concurrent/TimeUnit;)V

    .line 50
    .line 51
    .line 52
    sget-wide v3, Luou;->c:J

    .line 53
    .line 54
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 55
    .line 56
    invoke-virtual {v2, v3, v4, v5}, Ladsv;->d(JLjava/util/concurrent/TimeUnit;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v2}, Ladsv;->c()V

    .line 60
    .line 61
    .line 62
    new-instance v3, Ladsw;

    .line 63
    .line 64
    invoke-direct {v3, v2}, Ladsw;-><init>(Ladsv;)V

    .line 65
    .line 66
    .line 67
    invoke-direct {v1, v3}, Lurz;-><init>(Ladsw;)V

    .line 68
    .line 69
    .line 70
    new-instance v2, Lurx;

    .line 71
    .line 72
    iget-object v3, p0, Luoq;->a:Landroid/content/Context;

    .line 73
    .line 74
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 75
    .line 76
    .line 77
    iget-object v4, p0, Luoq;->b:Ljava/util/concurrent/Executor;

    .line 78
    .line 79
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 80
    .line 81
    .line 82
    invoke-direct {v2, v1, v3, v4, v0}, Lurx;-><init>(Lury;Landroid/content/Context;Ljava/util/concurrent/Executor;Laeaf;)V

    .line 83
    .line 84
    .line 85
    iput-object v2, p0, Luoq;->c:Lurx;

    .line 86
    .line 87
    :cond_0
    new-instance v0, Lvft;

    .line 88
    .line 89
    invoke-direct {v0, p0}, Lvft;-><init>(Luoq;)V

    .line 90
    .line 91
    .line 92
    return-object v0
.end method
