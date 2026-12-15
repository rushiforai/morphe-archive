.class public abstract Ladjp;
.super Ladjo;
.source "PG"


# instance fields
.field protected final d:Ladhd;


# direct methods
.method public constructor <init>(Ladhd;Lacwc;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p2, p3, p4}, Ladjo;-><init>(Lacwc;II)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladjp;->d:Ladhd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method protected final b(Ladgp;Lacvx;)Ljava/lang/Object;
    .locals 1

    .line 1
    new-instance v0, Ladki;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Ladki;-><init>(Ladgs;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0, p2}, Ladjp;->g(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    sget-object p1, Lacwf;->a:Lacwf;

    .line 11
    .line 12
    if-eq p0, p1, :cond_0

    .line 13
    .line 14
    sget-object p0, Lactx;->a:Lactx;

    .line 15
    .line 16
    :cond_0
    return-object p0
.end method

.method public abstract g(Ladhe;Lacvx;)Ljava/lang/Object;
.end method

.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Ladjp;->b:I

    .line 2
    .line 3
    const/4 v1, -0x3

    .line 4
    if-ne v0, v1, :cond_3

    .line 5
    .line 6
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, p0, Ladjp;->a:Lacwc;

    .line 11
    .line 12
    invoke-static {v0, v1}, Ladce;->a(Lacwc;Lacwc;)Lacwc;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-static {v1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    invoke-virtual {p0, p1, p2}, Ladjp;->g(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    sget-object p1, Lacwf;->a:Lacwf;

    .line 27
    .line 28
    if-ne p0, p1, :cond_4

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    sget-object v2, Lacvy;->b:Lcin;

    .line 32
    .line 33
    invoke-interface {v1, v2}, Lacwc;->get(Lacwb;)Lacwa;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-interface {v0, v2}, Lacwc;->get(Lacwb;)Lacwa;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {v3, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_3

    .line 46
    .line 47
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    if-eqz p1, :cond_1

    .line 52
    .line 53
    instance-of v2, p1, Ladki;

    .line 54
    .line 55
    if-nez v2, :cond_2

    .line 56
    .line 57
    instance-of v2, p1, Ladkd;

    .line 58
    .line 59
    if-nez v2, :cond_2

    .line 60
    .line 61
    :cond_1
    new-instance v2, Ladkl;

    .line 62
    .line 63
    invoke-direct {v2, p1, v0}, Ladkl;-><init>(Ladhe;Lacwc;)V

    .line 64
    .line 65
    .line 66
    move-object p1, v2

    .line 67
    :cond_2
    new-instance v0, Lcka;

    .line 68
    .line 69
    const/4 v2, 0x0

    .line 70
    const/4 v3, 0x5

    .line 71
    invoke-direct {v0, p0, v2, v3}, Lcka;-><init>(Ladjp;Lacvx;I)V

    .line 72
    .line 73
    .line 74
    invoke-static {v1}, Ladmg;->a(Lacwc;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    invoke-static {v1, p1, p0, v0, p2}, Lzzb;->d(Lacwc;Ljava/lang/Object;Ljava/lang/Object;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    sget-object p1, Lacwf;->a:Lacwf;

    .line 83
    .line 84
    if-ne p0, p1, :cond_4

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_3
    invoke-static {p0, p1, p2}, Ladjo;->h(Ladjo;Ladhe;Lacvx;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    sget-object p1, Lacwf;->a:Lacwf;

    .line 92
    .line 93
    if-eq p0, p1, :cond_5

    .line 94
    .line 95
    :cond_4
    sget-object p0, Lactx;->a:Lactx;

    .line 96
    .line 97
    :cond_5
    :goto_0
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    invoke-super {p0}, Ladjo;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Ljava/lang/StringBuilder;

    .line 6
    .line 7
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Ladjp;->d:Ladhd;

    .line 11
    .line 12
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    const-string p0, " -> "

    .line 16
    .line 17
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method
