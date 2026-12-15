.class public final synthetic Lhze;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BooleanSupplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhze;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhze;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final getAsBoolean()Z
    .locals 10

    .line 1
    iget v0, p0, Lhze;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-object p0, p0, Lhze;->a:Ljava/lang/Object;

    .line 8
    .line 9
    if-eq v0, v2, :cond_2

    .line 10
    .line 11
    check-cast p0, Ltjc;

    .line 12
    .line 13
    iget-object v0, p0, Ltjc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    check-cast v3, Lkxe;

    .line 20
    .line 21
    iget-object p0, p0, Ltjc;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 22
    .line 23
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lwyx;

    .line 28
    .line 29
    invoke-virtual {p0, v3}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 30
    .line 31
    .line 32
    move-result v4

    .line 33
    const/4 v5, -0x1

    .line 34
    const-string v6, "fallbackToNextProvider"

    .line 35
    .line 36
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/shared/AsrProviderChoice"

    .line 37
    .line 38
    const-string v8, "AsrProviderChoice.java"

    .line 39
    .line 40
    if-eq v4, v5, :cond_1

    .line 41
    .line 42
    invoke-virtual {p0}, Lwyx;->size()I

    .line 43
    .line 44
    .line 45
    move-result v9

    .line 46
    add-int/2addr v9, v5

    .line 47
    if-ge v4, v9, :cond_1

    .line 48
    .line 49
    add-int/2addr v4, v2

    .line 50
    invoke-virtual {p0, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lkxe;

    .line 55
    .line 56
    invoke-static {v0, v3, p0}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_0

    .line 61
    .line 62
    sget-object v0, Ltjc;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Lxhd;

    .line 69
    .line 70
    const/16 v1, 0xb1

    .line 71
    .line 72
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lxhd;

    .line 77
    .line 78
    const-string v1, "Falling back from %s to %s [SD]"

    .line 79
    .line 80
    invoke-interface {v0, v1, v3, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_0
    sget-object v0, Ltjc;->a:Lxhg;

    .line 85
    .line 86
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    check-cast v0, Lxhd;

    .line 91
    .line 92
    const/16 v2, 0xb4

    .line 93
    .line 94
    invoke-interface {v0, v7, v6, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lxhd;

    .line 99
    .line 100
    const-string v2, "Fallback from %s to %s failed due to concurrent update [SD]"

    .line 101
    .line 102
    invoke-interface {v0, v2, v3, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_1
    sget-object p0, Ltjc;->a:Lxhg;

    .line 107
    .line 108
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    check-cast p0, Lxhd;

    .line 113
    .line 114
    const/16 v0, 0xb7

    .line 115
    .line 116
    invoke-interface {p0, v7, v6, v0, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p0, Lxhd;

    .line 121
    .line 122
    const-string v0, "No more fallback providers available. Current was %s [SD]"

    .line 123
    .line 124
    invoke-interface {p0, v0, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_2
    check-cast p0, Lhzh;

    .line 129
    .line 130
    invoke-virtual {p0}, Lhzh;->b()Lovb;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    if-eqz p0, :cond_4

    .line 135
    .line 136
    goto :goto_0

    .line 137
    :cond_3
    iget-object p0, p0, Lhze;->a:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast p0, Lhzh;

    .line 140
    .line 141
    invoke-virtual {p0}, Lhzh;->b()Lovb;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    if-eqz p0, :cond_4

    .line 146
    .line 147
    :goto_0
    move v1, v2

    .line 148
    :cond_4
    :goto_1
    return v1
.end method
