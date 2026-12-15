.class public final Lgwn;
.super Lacwr;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field private synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/view/View;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lgwn;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lgwn;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0, p2}, Lacwr;-><init>(Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Lgwo;Lacvx;I)V
    .locals 0

    .line 9
    iput p3, p0, Lgwn;->$cid:I

    iput-object p1, p0, Lgwn;->b:Ljava/lang/Object;

    invoke-direct {p0, p2}, Lacwr;-><init>(Lacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lgwn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladaj;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lgwn;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lgwn;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladaj;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lgwn;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lgwn;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lgwn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    iget-object v0, p0, Lgwn;->c:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Ladaj;

    .line 9
    .line 10
    sget-object v2, Lacwf;->a:Lacwf;

    .line 11
    .line 12
    iget v3, p0, Lgwn;->a:I

    .line 13
    .line 14
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    if-eq v3, v1, :cond_1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object p1, p0, Lgwn;->b:Ljava/lang/Object;

    .line 23
    .line 24
    iput-object v0, p0, Lgwn;->c:Ljava/lang/Object;

    .line 25
    .line 26
    iput v1, p0, Lgwn;->a:I

    .line 27
    .line 28
    invoke-virtual {v0, p1, p0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    if-eq p1, v2, :cond_9

    .line 33
    .line 34
    :cond_1
    iget-object p1, p0, Lgwn;->b:Ljava/lang/Object;

    .line 35
    .line 36
    instance-of v1, p1, Landroid/view/ViewGroup;

    .line 37
    .line 38
    if-eqz v1, :cond_3

    .line 39
    .line 40
    check-cast p1, Landroid/view/ViewGroup;

    .line 41
    .line 42
    new-instance v1, Lbpd;

    .line 43
    .line 44
    const/4 v3, 0x0

    .line 45
    invoke-direct {v1, p1, v3}, Lbpd;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    const/4 p1, 0x0

    .line 49
    iput-object p1, p0, Lgwn;->c:Ljava/lang/Object;

    .line 50
    .line 51
    const/4 p1, 0x2

    .line 52
    iput p1, p0, Lgwn;->a:I

    .line 53
    .line 54
    invoke-interface {v1}, Ladah;->a()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-virtual {v0, p1, p0}, Ladaj;->d(Ljava/util/Iterator;Lacvx;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    if-eq p0, v2, :cond_2

    .line 63
    .line 64
    sget-object p0, Lactx;->a:Lactx;

    .line 65
    .line 66
    :cond_2
    if-eq p0, v2, :cond_9

    .line 67
    .line 68
    :cond_3
    :goto_0
    sget-object v2, Lactx;->a:Lactx;

    .line 69
    .line 70
    goto :goto_3

    .line 71
    :cond_4
    sget-object v2, Lacwf;->a:Lacwf;

    .line 72
    .line 73
    iget v0, p0, Lgwn;->a:I

    .line 74
    .line 75
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    if-nez v0, :cond_8

    .line 79
    .line 80
    iget-object p1, p0, Lgwn;->c:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast p1, Ladaj;

    .line 83
    .line 84
    iget-object v0, p0, Lgwn;->b:Ljava/lang/Object;

    .line 85
    .line 86
    new-instance v3, Ljava/util/ArrayList;

    .line 87
    .line 88
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 89
    .line 90
    .line 91
    check-cast v0, Lgwo;

    .line 92
    .line 93
    iget-object v0, v0, Lgwo;->a:Ljava/util/List;

    .line 94
    .line 95
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 100
    .line 101
    .line 102
    move-result v4

    .line 103
    if-eqz v4, :cond_5

    .line 104
    .line 105
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v4

    .line 109
    check-cast v4, Lgve;

    .line 110
    .line 111
    iget-object v4, v4, Lgve;->b:Ljava/util/List;

    .line 112
    .line 113
    invoke-static {v3, v4}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_5
    iput v1, p0, Lgwn;->a:I

    .line 118
    .line 119
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    if-eqz v0, :cond_6

    .line 124
    .line 125
    sget-object p0, Lactx;->a:Lactx;

    .line 126
    .line 127
    goto :goto_2

    .line 128
    :cond_6
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    invoke-virtual {p1, v0, p0}, Ladaj;->d(Ljava/util/Iterator;Lacvx;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    if-eq p0, v2, :cond_7

    .line 137
    .line 138
    sget-object p0, Lactx;->a:Lactx;

    .line 139
    .line 140
    :cond_7
    :goto_2
    if-eq p0, v2, :cond_9

    .line 141
    .line 142
    :cond_8
    sget-object v2, Lactx;->a:Lactx;

    .line 143
    .line 144
    :cond_9
    :goto_3
    return-object v2
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget v0, p0, Lgwn;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lgwn;->b:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Lgwn;

    .line 8
    .line 9
    check-cast p0, Landroid/view/View;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-direct {v0, p0, p2, v1}, Lgwn;-><init>(Landroid/view/View;Lacvx;I)V

    .line 13
    .line 14
    .line 15
    iput-object p1, v0, Lgwn;->c:Ljava/lang/Object;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Lgwn;

    .line 19
    .line 20
    check-cast p0, Lgwo;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-direct {v0, p0, p2, v1}, Lgwn;-><init>(Lgwo;Lacvx;I)V

    .line 24
    .line 25
    .line 26
    iput-object p1, v0, Lgwn;->c:Ljava/lang/Object;

    .line 27
    .line 28
    :goto_0
    return-object v0
.end method
