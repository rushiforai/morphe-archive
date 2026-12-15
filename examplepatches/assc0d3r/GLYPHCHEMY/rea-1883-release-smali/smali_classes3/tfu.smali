.class final Ltfu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacsc;


# instance fields
.field final synthetic a:Ltfx;


# direct methods
.method public constructor <init>(Ltfx;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltfu;->a:Ltfx;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    new-instance v0, Ltfh;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, p0, v1}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltfu;->a:Ltfx;

    .line 8
    .line 9
    const-string v1, "Handling onCompleted"

    .line 10
    .line 11
    invoke-virtual {p0, v1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    iget-object p0, p0, Ltfu;->a:Ltfx;

    .line 2
    .line 3
    iget-object v0, p0, Ltfx;->j:Lbdi;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    sget-object v0, Ltfw;->i:Ltfw;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final bridge synthetic c(Ljava/lang/Object;)V
    .locals 6

    .line 1
    check-cast p1, Lkzc;

    .line 2
    .line 3
    iget v0, p1, Lkzc;->b:I

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x5

    .line 7
    const/4 v3, 0x3

    .line 8
    const/4 v4, 0x4

    .line 9
    const/4 v5, 0x1

    .line 10
    if-eqz v0, :cond_4

    .line 11
    .line 12
    if-eq v0, v5, :cond_3

    .line 13
    .line 14
    if-eq v0, v3, :cond_2

    .line 15
    .line 16
    if-eq v0, v4, :cond_1

    .line 17
    .line 18
    if-eq v0, v2, :cond_0

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move v2, v4

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    move v2, v3

    .line 25
    goto :goto_0

    .line 26
    :cond_2
    move v2, v1

    .line 27
    goto :goto_0

    .line 28
    :cond_3
    move v2, v5

    .line 29
    :cond_4
    :goto_0
    if-eqz v2, :cond_c

    .line 30
    .line 31
    add-int/lit8 v2, v2, -0x1

    .line 32
    .line 33
    if-eqz v2, :cond_9

    .line 34
    .line 35
    if-eq v2, v5, :cond_7

    .line 36
    .line 37
    if-eq v2, v1, :cond_5

    .line 38
    .line 39
    if-ne v2, v4, :cond_b

    .line 40
    .line 41
    sget-object p0, Ltfx;->a:Lxhg;

    .line 42
    .line 43
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lxhd;

    .line 48
    .line 49
    const/16 p1, 0x222

    .line 50
    .line 51
    const-string v0, "Oration.java"

    .line 52
    .line 53
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration$KeyboardResponseObserver"

    .line 54
    .line 55
    const-string v2, "onNext"

    .line 56
    .line 57
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string p1, "Ignoring a malformed OrationResponse [SD]"

    .line 64
    .line 65
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto :goto_4

    .line 69
    :cond_5
    iget-object p0, p0, Ltfu;->a:Ltfx;

    .line 70
    .line 71
    if-ne v0, v4, :cond_6

    .line 72
    .line 73
    iget-object p1, p1, Lkzc;->c:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast p1, Lkxv;

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_6
    sget-object p1, Lkxv;->a:Lkxv;

    .line 79
    .line 80
    :goto_1
    new-instance v0, Lsqg;

    .line 81
    .line 82
    const/16 v1, 0x13

    .line 83
    .line 84
    invoke-direct {v0, p0, p1, v1}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    const-string p1, "Handling context update"

    .line 88
    .line 89
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 90
    .line 91
    .line 92
    goto :goto_4

    .line 93
    :cond_7
    iget-object p0, p0, Ltfu;->a:Ltfx;

    .line 94
    .line 95
    if-ne v0, v3, :cond_8

    .line 96
    .line 97
    iget-object p1, p1, Lkzc;->c:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast p1, Lkyx;

    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_8
    sget-object p1, Lkyx;->a:Lkyx;

    .line 103
    .line 104
    :goto_2
    new-instance v0, Lsqg;

    .line 105
    .line 106
    const/16 v1, 0x12

    .line 107
    .line 108
    invoke-direct {v0, p0, p1, v1}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 109
    .line 110
    .line 111
    const-string p1, "Handling final params"

    .line 112
    .line 113
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 114
    .line 115
    .line 116
    goto :goto_4

    .line 117
    :cond_9
    iget-object p0, p0, Ltfu;->a:Ltfx;

    .line 118
    .line 119
    if-ne v0, v5, :cond_a

    .line 120
    .line 121
    iget-object p1, p1, Lkzc;->c:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p1, Lkyy;

    .line 124
    .line 125
    goto :goto_3

    .line 126
    :cond_a
    sget-object p1, Lkyy;->a:Lkyy;

    .line 127
    .line 128
    :goto_3
    new-instance v0, Lsqg;

    .line 129
    .line 130
    const/16 v1, 0x14

    .line 131
    .line 132
    invoke-direct {v0, p0, p1, v1}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 133
    .line 134
    .line 135
    const-string p1, "Handling init params"

    .line 136
    .line 137
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 138
    .line 139
    .line 140
    :cond_b
    :goto_4
    return-void

    .line 141
    :cond_c
    const/4 p0, 0x0

    .line 142
    throw p0
.end method
