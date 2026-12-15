.class public final Lyvo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labzc;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lyvo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lacce;Labyz;Labza;)Lzwz;
    .locals 4

    .line 1
    iget v0, p0, Lyvo;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    if-eq v0, v2, :cond_1

    .line 8
    .line 9
    sget-object p0, Lyvf;->a:Labyy;

    .line 10
    .line 11
    invoke-virtual {p2, p0}, Labyz;->f(Labyy;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    move v1, v2

    .line 18
    :cond_0
    const-string p0, "AuthContext was set, but no AuthContextManager was bound"

    .line 19
    .line 20
    invoke-static {v1, p0}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p3, p1, p2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    new-instance v0, Labzz;

    .line 29
    .line 30
    sget-object v1, Lyvb;->a:Labyy;

    .line 31
    .line 32
    sget-object v2, Linh;->a:Lomh;

    .line 33
    .line 34
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    check-cast v2, Ljava/lang/String;

    .line 39
    .line 40
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    const-string v3, ":443"

    .line 45
    .line 46
    invoke-virtual {v2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-virtual {p2, v1, v2}, Labyz;->e(Labyy;Ljava/lang/Object;)Labyz;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    invoke-virtual {p3, p1, p2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    invoke-direct {v0, p1}, Labzz;-><init>(Lzwz;)V

    .line 62
    .line 63
    .line 64
    move-object p0, v0

    .line 65
    goto :goto_0

    .line 66
    :cond_2
    sget-object p0, Lyvh;->a:Labyy;

    .line 67
    .line 68
    invoke-virtual {p2, p0}, Labyz;->f(Labyy;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lyvh;

    .line 73
    .line 74
    if-eqz p0, :cond_3

    .line 75
    .line 76
    new-instance v0, Lsr;

    .line 77
    .line 78
    const/16 v3, 0xa

    .line 79
    .line 80
    invoke-direct {v0, p0, v3}, Lsr;-><init>(Ljava/lang/Object;I)V

    .line 81
    .line 82
    .line 83
    invoke-static {v0}, Lyxc;->f(Lactd;)Labzc;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    new-array v0, v2, [Labzc;

    .line 88
    .line 89
    aput-object p0, v0, v1

    .line 90
    .line 91
    invoke-static {p3, v0}, Lzwz;->v(Labza;[Labzc;)Labza;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    invoke-virtual {p0, p1, p2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    goto :goto_0

    .line 100
    :cond_3
    invoke-virtual {p3, p1, p2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    :goto_0
    return-object p0
.end method
