.class public final Lmwa;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Z

.field public b:Z

.field public c:Z


# direct methods
.method public constructor <init>(Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lmwa;->a:Z

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmwa;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lmwa;->b:Z

    .line 7
    .line 8
    iget-boolean p0, p0, Lmwa;->a:Z

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    if-eq v0, p0, :cond_0

    .line 12
    .line 13
    const-string p0, "access_points_customization_banner"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const-string p0, "open_access_points_panel_banner"

    .line 17
    .line 18
    :goto_0
    invoke-static {p0, v0, p1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 19
    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method public final b(Ljava/lang/Runnable;Ljava/lang/Runnable;Ljava/util/function/Consumer;Z)V
    .locals 11

    .line 1
    iget-boolean v0, p0, Lmwa;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_5

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lmwa;->b:Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-boolean v1, p0, Lmwa;->c:Z

    .line 10
    .line 11
    iget-boolean v2, p0, Lmwa;->a:Z

    .line 12
    .line 13
    if-eq v0, v2, :cond_0

    .line 14
    .line 15
    const-string v3, "access_points_customization_banner"

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const-string v3, "open_access_points_panel_banner"

    .line 19
    .line 20
    :goto_0
    invoke-static {}, Lnrp;->I()Loyq;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    invoke-virtual {v4, v3}, Loyq;->s(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    sget-object v3, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 28
    .line 29
    invoke-virtual {v4, v3}, Loyq;->p(Lj$/time/Duration;)V

    .line 30
    .line 31
    .line 32
    if-eq v0, v2, :cond_1

    .line 33
    .line 34
    const v3, 0x7f140508

    .line 35
    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_1
    const v3, 0x7f1404fd

    .line 39
    .line 40
    .line 41
    :goto_1
    move v9, v3

    .line 42
    if-eq v0, v2, :cond_2

    .line 43
    .line 44
    const v3, 0x7f140025

    .line 45
    .line 46
    .line 47
    goto :goto_2

    .line 48
    :cond_2
    const v3, 0x7f140856

    .line 49
    .line 50
    .line 51
    :goto_2
    move v8, v3

    .line 52
    if-eq v0, v2, :cond_3

    .line 53
    .line 54
    const v0, 0x7f080449

    .line 55
    .line 56
    .line 57
    goto :goto_3

    .line 58
    :cond_3
    const v0, 0x7f080469

    .line 59
    .line 60
    .line 61
    :goto_3
    move v7, v0

    .line 62
    new-instance v5, Lmvy;

    .line 63
    .line 64
    move-object v6, p0

    .line 65
    move-object v10, p1

    .line 66
    invoke-direct/range {v5 .. v10}, Lmvy;-><init>(Lmwa;IIILjava/lang/Runnable;)V

    .line 67
    .line 68
    .line 69
    iput-object v5, v4, Loyq;->b:Loyy;

    .line 70
    .line 71
    invoke-virtual {v4, v8}, Loyq;->i(I)V

    .line 72
    .line 73
    .line 74
    new-instance p0, Llxj;

    .line 75
    .line 76
    const/16 p1, 0xc

    .line 77
    .line 78
    invoke-direct {p0, v6, p2, p1}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    iput-object p0, v4, Loyq;->k:Ljava/lang/Runnable;

    .line 82
    .line 83
    new-instance p0, Lmvz;

    .line 84
    .line 85
    invoke-direct {p0, v6, p3}, Lmvz;-><init>(Lmwa;Ljava/util/function/Consumer;)V

    .line 86
    .line 87
    .line 88
    iput-object p0, v4, Loyq;->j:Ljava/util/function/Consumer;

    .line 89
    .line 90
    new-instance p0, Lftp;

    .line 91
    .line 92
    const/4 p1, 0x5

    .line 93
    invoke-direct {p0, v6, p1}, Lftp;-><init>(Ljava/lang/Object;I)V

    .line 94
    .line 95
    .line 96
    iput-object p0, v4, Loyq;->m:Loyt;

    .line 97
    .line 98
    if-nez p4, :cond_4

    .line 99
    .line 100
    invoke-virtual {v4, v1}, Loyq;->o(I)V

    .line 101
    .line 102
    .line 103
    :cond_4
    invoke-virtual {v4}, Loyq;->a()Loyz;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 108
    .line 109
    .line 110
    :cond_5
    return-void
.end method
