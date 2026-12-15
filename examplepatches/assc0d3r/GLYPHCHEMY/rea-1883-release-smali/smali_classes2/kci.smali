.class public final synthetic Lkci;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lngt;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkci;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkci;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget v0, p0, Lkci;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_5

    .line 7
    .line 8
    iget-object p0, p0, Lkci;->a:Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-eq v0, v1, :cond_4

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    check-cast v0, Lmrr;

    .line 15
    .line 16
    iget-object v0, v0, Lmrr;->d:Lmsv;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-boolean v0, v0, Lmsv;->i:Z

    .line 21
    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    sget-object v0, Lmto;->c:Lmto;

    .line 25
    .line 26
    invoke-static {v0}, Lmtu;->a(Lmto;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    invoke-static {}, Lmtq;->y()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    invoke-static {}, Lmtq;->A()Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    if-nez v1, :cond_3

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    if-nez v1, :cond_3

    .line 43
    .line 44
    invoke-static {}, Lojy;->a()Ljava/lang/Class;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    if-eqz v0, :cond_2

    .line 49
    .line 50
    check-cast p0, Lojv;

    .line 51
    .line 52
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    const/16 v0, -0x274c

    .line 57
    .line 58
    const/4 v1, 0x0

    .line 59
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_2
    check-cast p0, Lojv;

    .line 68
    .line 69
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-virtual {v0}, Loki;->B()Lqge;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    sget-object v1, Lqge;->j:Lqge;

    .line 78
    .line 79
    if-eq v0, v1, :cond_7

    .line 80
    .line 81
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    const/16 v0, -0x2714

    .line 86
    .line 87
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_3
    invoke-static {}, Lmtq;->j()V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_4
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;

    .line 100
    .line 101
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->Q()V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_5
    iget-object p0, p0, Lkci;->a:Ljava/lang/Object;

    .line 106
    .line 107
    check-cast p0, Ljvv;

    .line 108
    .line 109
    iget-object p0, p0, Ljvv;->g:Logv;

    .line 110
    .line 111
    check-cast p0, Lhaf;

    .line 112
    .line 113
    invoke-virtual {p0}, Lhaf;->c()V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_6
    iget-object p0, p0, Lkci;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;

    .line 120
    .line 121
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->r:Ljava/lang/Runnable;

    .line 122
    .line 123
    if-eqz p0, :cond_7

    .line 124
    .line 125
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 126
    .line 127
    .line 128
    :cond_7
    :goto_0
    return-void
.end method
