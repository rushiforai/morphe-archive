.class public final Lopv;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field private synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Lopw;Lacvx;I)V
    .locals 0

    .line 1
    iput p4, p0, Lopv;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lopv;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lopv;->c:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lctw;Landroid/content/Context;Lacvx;I)V
    .locals 0

    .line 12
    iput p4, p0, Lopv;->$cid:I

    iput-object p1, p0, Lopv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lopv;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lopv;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladgp;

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
    check-cast p0, Lopv;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lopv;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladci;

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
    check-cast p0, Lopv;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lopv;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lopv;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lopv;->d:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast v0, Ladgp;

    .line 10
    .line 11
    sget-object v3, Lacwf;->a:Lacwf;

    .line 12
    .line 13
    iget v4, p0, Lopv;->a:I

    .line 14
    .line 15
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    if-nez v4, :cond_0

    .line 19
    .line 20
    new-instance p1, Lgw;

    .line 21
    .line 22
    const/16 v4, 0x9

    .line 23
    .line 24
    invoke-direct {p1, v0, v4}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    iget-object v4, p0, Lopv;->b:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object v5, p0, Lopv;->c:Ljava/lang/Object;

    .line 30
    .line 31
    move-object v6, v4

    .line 32
    check-cast v6, Lctw;

    .line 33
    .line 34
    iget-object v6, v6, Lctw;->a:Lcui;

    .line 35
    .line 36
    check-cast v5, Landroid/content/Context;

    .line 37
    .line 38
    invoke-interface {v6, v5, p1}, Lcui;->b(Landroid/content/Context;Lbmr;)V

    .line 39
    .line 40
    .line 41
    new-instance v5, Lqm;

    .line 42
    .line 43
    const/4 v6, 0x7

    .line 44
    invoke-direct {v5, v4, p1, v6, v2}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 45
    .line 46
    .line 47
    iput-object v2, p0, Lopv;->d:Ljava/lang/Object;

    .line 48
    .line 49
    iput v1, p0, Lopv;->a:I

    .line 50
    .line 51
    invoke-static {v0, v5, p0}, Ladzx;->A(Ladgp;Lacxh;Lacvx;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    if-eq p0, v3, :cond_4

    .line 56
    .line 57
    :cond_0
    sget-object v3, Lactx;->a:Lactx;

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_1
    sget-object v3, Lacwf;->a:Lacwf;

    .line 61
    .line 62
    iget v0, p0, Lopv;->a:I

    .line 63
    .line 64
    if-eqz v0, :cond_2

    .line 65
    .line 66
    iget-object v0, p0, Lopv;->d:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast v0, Ladci;

    .line 69
    .line 70
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    iget-object p1, p0, Lopv;->d:Ljava/lang/Object;

    .line 78
    .line 79
    move-object v0, p1

    .line 80
    check-cast v0, Ladci;

    .line 81
    .line 82
    :goto_0
    invoke-static {v0}, Ladcl;->l(Ladci;)Z

    .line 83
    .line 84
    .line 85
    move-result p1

    .line 86
    if-eqz p1, :cond_3

    .line 87
    .line 88
    iget-object p1, p0, Lopv;->b:Ljava/lang/Object;

    .line 89
    .line 90
    iget-object v4, p0, Lopv;->c:Ljava/lang/Object;

    .line 91
    .line 92
    sget-wide v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->a:J

    .line 93
    .line 94
    check-cast v4, Lopw;

    .line 95
    .line 96
    iget v5, v4, Lopw;->a:I

    .line 97
    .line 98
    check-cast p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 99
    .line 100
    invoke-virtual {p1, v5, v2, v1, v2}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p(ILjava/lang/Long;ILjava/lang/Double;)V

    .line 101
    .line 102
    .line 103
    iput-object v0, p0, Lopv;->d:Ljava/lang/Object;

    .line 104
    .line 105
    iput v1, p0, Lopv;->a:I

    .line 106
    .line 107
    iget-wide v4, v4, Lopw;->b:J

    .line 108
    .line 109
    invoke-static {v4, v5, p0}, Lacyo;->aU(JLacvx;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    if-eq p1, v3, :cond_4

    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_3
    sget-object v3, Lactx;->a:Lactx;

    .line 117
    .line 118
    :cond_4
    :goto_1
    return-object v3
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    iget v0, p0, Lopv;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Lopv;->b:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lopv;->c:Ljava/lang/Object;

    .line 8
    .line 9
    new-instance v0, Lopv;

    .line 10
    .line 11
    check-cast p0, Landroid/content/Context;

    .line 12
    .line 13
    check-cast v1, Lctw;

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    invoke-direct {v0, v1, p0, p2, v2}, Lopv;-><init>(Lctw;Landroid/content/Context;Lacvx;I)V

    .line 17
    .line 18
    .line 19
    iput-object p1, v0, Lopv;->d:Ljava/lang/Object;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object p0, p0, Lopv;->c:Ljava/lang/Object;

    .line 23
    .line 24
    new-instance v0, Lopv;

    .line 25
    .line 26
    check-cast p0, Lopw;

    .line 27
    .line 28
    check-cast v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    invoke-direct {v0, v1, p0, p2, v2}, Lopv;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Lopw;Lacvx;I)V

    .line 32
    .line 33
    .line 34
    iput-object p1, v0, Lopv;->d:Ljava/lang/Object;

    .line 35
    .line 36
    :goto_0
    return-object v0
.end method
