.class public final Lbsl;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:Ljava/lang/Object;

.field e:I

.field synthetic f:Ljava/lang/Object;

.field final synthetic g:Ljava/util/List;

.field final synthetic h:Ljava/util/List;


# direct methods
.method public constructor <init>(Ljava/util/List;Ljava/util/List;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbsl;->g:Ljava/util/List;

    .line 2
    .line 3
    iput-object p2, p0, Lbsl;->h:Ljava/util/List;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p2, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lbsl;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lbsl;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget-object v0, p0, Lbsl;->f:Ljava/lang/Object;

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, p0, Lbsl;->e:I

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    if-eqz v2, :cond_1

    .line 10
    .line 11
    if-eq v2, v3, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lbsl;->b:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v2, p0, Lbsl;->a:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v0, p0, Lbsl;->d:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v2, p0, Lbsl;->c:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v5, p0, Lbsl;->b:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v6, p0, Lbsl;->a:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    move-object v8, v2

    .line 33
    move-object v2, v0

    .line 34
    move-object v0, v5

    .line 35
    move-object v5, v8

    .line 36
    goto :goto_1

    .line 37
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    iget-object p1, p0, Lbsl;->g:Ljava/util/List;

    .line 41
    .line 42
    iget-object v2, p0, Lbsl;->h:Ljava/util/List;

    .line 43
    .line 44
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    move-object v8, v0

    .line 49
    move-object v0, p1

    .line 50
    move-object p1, v8

    .line 51
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    if-eqz v5, :cond_3

    .line 56
    .line 57
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v5

    .line 61
    check-cast v5, Lbsj;

    .line 62
    .line 63
    iput-object v4, p0, Lbsl;->f:Ljava/lang/Object;

    .line 64
    .line 65
    iput-object v2, p0, Lbsl;->a:Ljava/lang/Object;

    .line 66
    .line 67
    iput-object v0, p0, Lbsl;->b:Ljava/lang/Object;

    .line 68
    .line 69
    iput-object v5, p0, Lbsl;->c:Ljava/lang/Object;

    .line 70
    .line 71
    iput-object p1, p0, Lbsl;->d:Ljava/lang/Object;

    .line 72
    .line 73
    iput v3, p0, Lbsl;->e:I

    .line 74
    .line 75
    invoke-interface {v5, p1}, Lbsj;->c(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    if-eq v6, v1, :cond_4

    .line 80
    .line 81
    move-object v8, v2

    .line 82
    move-object v2, p1

    .line 83
    move-object p1, v6

    .line 84
    move-object v6, v8

    .line 85
    :goto_1
    check-cast p1, Ljava/lang/Boolean;

    .line 86
    .line 87
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    if-eqz p1, :cond_2

    .line 92
    .line 93
    new-instance p1, Ladd;

    .line 94
    .line 95
    const/4 v7, 0x2

    .line 96
    invoke-direct {p1, v5, v4, v7}, Ladd;-><init>(Lbsj;Lacvx;I)V

    .line 97
    .line 98
    .line 99
    invoke-interface {v6, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    iput-object v4, p0, Lbsl;->f:Ljava/lang/Object;

    .line 103
    .line 104
    iput-object v6, p0, Lbsl;->a:Ljava/lang/Object;

    .line 105
    .line 106
    iput-object v0, p0, Lbsl;->b:Ljava/lang/Object;

    .line 107
    .line 108
    iput-object v4, p0, Lbsl;->c:Ljava/lang/Object;

    .line 109
    .line 110
    iput-object v4, p0, Lbsl;->d:Ljava/lang/Object;

    .line 111
    .line 112
    iput v7, p0, Lbsl;->e:I

    .line 113
    .line 114
    invoke-interface {v5, v2}, Lbsj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    if-eq p1, v1, :cond_4

    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_2
    move-object p1, v2

    .line 122
    :goto_2
    move-object v2, v6

    .line 123
    goto :goto_0

    .line 124
    :cond_3
    move-object v1, p1

    .line 125
    :cond_4
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance v0, Lbsl;

    .line 2
    .line 3
    iget-object v1, p0, Lbsl;->g:Ljava/util/List;

    .line 4
    .line 5
    iget-object p0, p0, Lbsl;->h:Ljava/util/List;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0, p2}, Lbsl;-><init>(Ljava/util/List;Ljava/util/List;Lacvx;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, v0, Lbsl;->f:Ljava/lang/Object;

    .line 11
    .line 12
    return-object v0
.end method
