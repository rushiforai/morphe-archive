.class public final Lvbt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lvbu;


# instance fields
.field private final b:Ljava/util/Random;

.field private final c:Lxzd;

.field private final d:Lvba;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lvbb;

    .line 2
    .line 3
    sget-object v1, Ladql;->a:Ladql;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    invoke-direct {v0, v1, v2}, Lvbb;-><init>(Ladql;Z)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lvbt;->a:Lvbu;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/util/Random;Lvba;Lxzd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvbt;->b:Ljava/util/Random;

    .line 5
    .line 6
    iput-object p3, p0, Lvbt;->c:Lxzd;

    .line 7
    .line 8
    iput-object p2, p0, Lvbt;->d:Lvba;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ladql;)Lvbu;
    .locals 6

    .line 1
    iget v0, p1, Ladql;->e:I

    .line 2
    .line 3
    invoke-static {v0}, La;->az(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    move v0, v1

    .line 11
    :cond_0
    add-int/lit8 v0, v0, -0x1

    .line 12
    .line 13
    if-eq v0, v1, :cond_4

    .line 14
    .line 15
    const/4 v2, 0x3

    .line 16
    if-eq v0, v2, :cond_3

    .line 17
    .line 18
    const/4 v2, 0x4

    .line 19
    if-eq v0, v2, :cond_1

    .line 20
    .line 21
    new-instance p0, Lvbb;

    .line 22
    .line 23
    invoke-direct {p0, p1, v1}, Lvbb;-><init>(Ladql;Z)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget-object v4, p0, Lvbt;->d:Lvba;

    .line 28
    .line 29
    if-eqz v4, :cond_2

    .line 30
    .line 31
    iget-object v5, p0, Lvbt;->c:Lxzd;

    .line 32
    .line 33
    if-eqz v5, :cond_2

    .line 34
    .line 35
    iget-object v3, p0, Lvbt;->b:Ljava/util/Random;

    .line 36
    .line 37
    new-instance v0, Lvbd;

    .line 38
    .line 39
    invoke-static {p1}, Lvbs;->b(Ladql;)Lvbs;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    move-object v1, p1

    .line 44
    invoke-direct/range {v0 .. v5}, Lvbd;-><init>(Ladql;Lvbs;Ljava/util/Random;Lvba;Lxzd;)V

    .line 45
    .line 46
    .line 47
    move-object p0, v0

    .line 48
    goto :goto_0

    .line 49
    :cond_2
    sget-object p0, Lvbt;->a:Lvbu;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_3
    move-object v1, p1

    .line 53
    iget-object p0, p0, Lvbt;->b:Ljava/util/Random;

    .line 54
    .line 55
    new-instance p1, Lvbj;

    .line 56
    .line 57
    invoke-virtual {p0}, Ljava/util/Random;->nextDouble()D

    .line 58
    .line 59
    .line 60
    move-result-wide v2

    .line 61
    invoke-direct {p1, v1, v2, v3}, Lvbj;-><init>(Ladql;D)V

    .line 62
    .line 63
    .line 64
    move-object p0, p1

    .line 65
    goto :goto_0

    .line 66
    :cond_4
    move-object v1, p1

    .line 67
    new-instance p0, Lvbe;

    .line 68
    .line 69
    invoke-static {v1}, Lvbs;->b(Ladql;)Lvbs;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-virtual {p1}, Lvbs;->d()Z

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    invoke-direct {p0, v1, p1}, Lvbe;-><init>(Ladql;Z)V

    .line 78
    .line 79
    .line 80
    :goto_0
    return-object p0
.end method
