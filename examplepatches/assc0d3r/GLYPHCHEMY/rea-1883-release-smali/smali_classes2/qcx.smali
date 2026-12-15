.class public final Lqcx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static final a:Lnrp;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:Lqhs;

.field private final d:Lacth;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lnrp;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lqcx;->a:Lnrp;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhs;)V
    .locals 1

    .line 1
    const-string v0, "clearcutAdapter"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lqcx;->b:Landroid/content/Context;

    .line 10
    .line 11
    iput-object p2, p0, Lqcx;->c:Lqhs;

    .line 12
    .line 13
    new-instance p1, Lkmv;

    .line 14
    .line 15
    const/16 p2, 0xd

    .line 16
    .line 17
    invoke-direct {p1, p0, p2}, Lkmv;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    new-instance p2, Lacto;

    .line 21
    .line 22
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 23
    .line 24
    .line 25
    iput-object p2, p0, Lqcx;->d:Lacth;

    .line 26
    .line 27
    return-void
.end method

.method private final d()Lqia;
    .locals 0

    .line 1
    iget-object p0, p0, Lqcx;->d:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lqia;

    .line 8
    .line 9
    return-object p0
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Lxsy;I)V
    .locals 7

    .line 1
    sget-object v0, Lxqz;->a:Lxqz;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "builder"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v1, "value"

    .line 13
    .line 14
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Laawz;->O()V

    .line 18
    .line 19
    .line 20
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 21
    .line 22
    check-cast v2, Lxqz;

    .line 23
    .line 24
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    iput-object p1, v2, Lxqz;->br:Lxsy;

    .line 28
    .line 29
    iget p1, v2, Lxqz;->g:I

    .line 30
    .line 31
    or-int/lit8 p1, p1, 0x8

    .line 32
    .line 33
    iput p1, v2, Lxqz;->g:I

    .line 34
    .line 35
    iget-object p1, p0, Lqcx;->b:Landroid/content/Context;

    .line 36
    .line 37
    invoke-static {p1}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    iget-object p1, p1, Lqjq;->a:Lxtr;

    .line 42
    .line 43
    const-string v2, "getDefaultProductInfo(...)"

    .line 44
    .line 45
    invoke-static {p1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v1, Lxqz;

    .line 57
    .line 58
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    iput-object p1, v1, Lxqz;->E:Lxtr;

    .line 62
    .line 63
    iget p1, v1, Lxqz;->b:I

    .line 64
    .line 65
    const/high16 v2, 0x40000000    # 2.0f

    .line 66
    .line 67
    or-int/2addr p1, v2

    .line 68
    iput p1, v1, Lxqz;->b:I

    .line 69
    .line 70
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    const-string v0, "build(...)"

    .line 75
    .line 76
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    move-object v1, p1

    .line 80
    check-cast v1, Lxqz;

    .line 81
    .line 82
    invoke-direct {p0}, Lqcx;->d()Lqia;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    invoke-interface {p1}, Lqia;->c()J

    .line 87
    .line 88
    .line 89
    move-result-wide v3

    .line 90
    invoke-direct {p0}, Lqcx;->d()Lqia;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-interface {p1}, Lqia;->d()J

    .line 95
    .line 96
    .line 97
    move-result-wide v5

    .line 98
    iget-object v0, p0, Lqcx;->c:Lqhs;

    .line 99
    .line 100
    move v2, p2

    .line 101
    invoke-interface/range {v0 .. v6}, Lqhs;->f(Lxqz;IJJ)V

    .line 102
    .line 103
    .line 104
    return-void
.end method

.method public final f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "sessionInfo"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lqcx;->d()Lqia;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    invoke-direct {p0}, Lqcx;->d()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lqia;->a()[Lqic;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
