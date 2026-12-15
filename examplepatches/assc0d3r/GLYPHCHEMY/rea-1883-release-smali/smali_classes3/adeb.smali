.class final Ladeb;
.super Lacwr;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field final synthetic d:Ladef;

.field private synthetic e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladef;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladeb;->d:Ladef;

    .line 2
    .line 3
    invoke-direct {p0, p2}, Lacwr;-><init>(Lacvx;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladaj;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Ladeb;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ladeb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ladeb;->c:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    if-eq v1, v2, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Ladeb;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v2, p0, Ladeb;->a:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object v3, p0, Ladeb;->e:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v3, Ladaj;

    .line 17
    .line 18
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    goto :goto_1

    .line 22
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    goto :goto_2

    .line 26
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Ladeb;->e:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Ladaj;

    .line 32
    .line 33
    iget-object v1, p0, Ladeb;->d:Ladef;

    .line 34
    .line 35
    invoke-virtual {v1}, Ladef;->F()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    if-eqz v1, :cond_4

    .line 40
    .line 41
    instance-of v3, v1, Ladbx;

    .line 42
    .line 43
    if-eqz v3, :cond_2

    .line 44
    .line 45
    check-cast v1, Ladbx;

    .line 46
    .line 47
    iget-object v1, v1, Ladbx;->a:Ladef;

    .line 48
    .line 49
    iput v2, p0, Ladeb;->c:I

    .line 50
    .line 51
    invoke-virtual {p1, v1, p0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    if-ne p0, v0, :cond_4

    .line 56
    .line 57
    goto :goto_3

    .line 58
    :cond_2
    instance-of v2, v1, Laddo;

    .line 59
    .line 60
    if-eqz v2, :cond_4

    .line 61
    .line 62
    check-cast v1, Laddo;

    .line 63
    .line 64
    invoke-interface {v1}, Laddo;->jz()Ladek;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    if-eqz v1, :cond_4

    .line 69
    .line 70
    invoke-virtual {v1}, Ladlv;->f()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    const-string v3, "null cannot be cast to non-null type kotlinx.coroutines.internal.LockFreeLinkedListNode"

    .line 75
    .line 76
    invoke-static {v2, v3}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    check-cast v2, Ladlv;

    .line 80
    .line 81
    move-object v3, v2

    .line 82
    move-object v2, v1

    .line 83
    move-object v1, v3

    .line 84
    move-object v3, p1

    .line 85
    :goto_0
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    if-nez p1, :cond_4

    .line 90
    .line 91
    instance-of p1, v1, Ladbx;

    .line 92
    .line 93
    if-eqz p1, :cond_3

    .line 94
    .line 95
    invoke-virtual {v1}, Ladlv;->jC()Z

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    if-nez p1, :cond_3

    .line 100
    .line 101
    move-object p1, v1

    .line 102
    check-cast p1, Ladbx;

    .line 103
    .line 104
    iget-object p1, p1, Ladbx;->a:Ladef;

    .line 105
    .line 106
    iput-object v3, p0, Ladeb;->e:Ljava/lang/Object;

    .line 107
    .line 108
    iput-object v2, p0, Ladeb;->a:Ljava/lang/Object;

    .line 109
    .line 110
    iput-object v1, p0, Ladeb;->b:Ljava/lang/Object;

    .line 111
    .line 112
    const/4 v4, 0x2

    .line 113
    iput v4, p0, Ladeb;->c:I

    .line 114
    .line 115
    invoke-virtual {v3, p1, p0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    if-eq p1, v0, :cond_5

    .line 120
    .line 121
    :cond_3
    :goto_1
    check-cast v1, Ladlv;

    .line 122
    .line 123
    invoke-virtual {v1}, Ladlv;->g()Ladlv;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    goto :goto_0

    .line 128
    :cond_4
    :goto_2
    sget-object v0, Lactx;->a:Lactx;

    .line 129
    .line 130
    :cond_5
    :goto_3
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    new-instance v0, Ladeb;

    .line 2
    .line 3
    iget-object p0, p0, Ladeb;->d:Ladef;

    .line 4
    .line 5
    invoke-direct {v0, p0, p2}, Ladeb;-><init>(Ladef;Lacvx;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, v0, Ladeb;->e:Ljava/lang/Object;

    .line 9
    .line 10
    return-object v0
.end method
