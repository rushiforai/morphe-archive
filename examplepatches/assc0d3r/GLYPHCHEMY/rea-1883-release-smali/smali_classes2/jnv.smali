.class final Ljnv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llox;


# instance fields
.field final synthetic a:Ljnw;


# direct methods
.method public constructor <init>(Ljnw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljnv;->a:Ljnw;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Llpd;)V
    .locals 7

    .line 1
    iget v0, p1, Llpd;->b:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    const-string v4, "onInstallStatusUpdated"

    .line 7
    .line 8
    const-string v5, "com/google/android/apps/inputmethod/libs/search/ocr/MlKitModuleManager$1"

    .line 9
    .line 10
    const-string v6, "MlKitModuleManager.java"

    .line 11
    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    if-ne v0, v1, :cond_2

    .line 19
    .line 20
    sget-object v0, Ljnw;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const/16 v1, 0x70

    .line 29
    .line 30
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lxhd;

    .line 35
    .line 36
    iget p1, p1, Llpd;->e:I

    .line 37
    .line 38
    const-string v1, "Modules download failed. Error code: %d"

    .line 39
    .line 40
    invoke-interface {v0, v1, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 41
    .line 42
    .line 43
    iget-object p1, p0, Ljnv;->a:Ljnw;

    .line 44
    .line 45
    iget-object v0, p1, Ljnw;->b:Lloz;

    .line 46
    .line 47
    invoke-interface {v0, p0}, Lloz;->b(Llox;)V

    .line 48
    .line 49
    .line 50
    sget-object p0, Ljow;->n:Ljow;

    .line 51
    .line 52
    new-array v0, v3, [Ljava/lang/Object;

    .line 53
    .line 54
    sget-object v1, Ljoy;->j:Ljoy;

    .line 55
    .line 56
    aput-object v1, v0, v2

    .line 57
    .line 58
    iget-object p1, p1, Ljnw;->c:Lqhw;

    .line 59
    .line 60
    invoke-interface {p1, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    sget-object p1, Ljnw;->a:Lxhg;

    .line 65
    .line 66
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    check-cast p1, Lxhd;

    .line 71
    .line 72
    const/16 v0, 0x77

    .line 73
    .line 74
    invoke-interface {p1, v5, v4, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    check-cast p1, Lxhd;

    .line 79
    .line 80
    const-string v0, "MlKit modules are installed."

    .line 81
    .line 82
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    iget-object p1, p0, Ljnv;->a:Ljnw;

    .line 86
    .line 87
    iget-object v0, p1, Ljnw;->b:Lloz;

    .line 88
    .line 89
    invoke-interface {v0, p0}, Lloz;->b(Llox;)V

    .line 90
    .line 91
    .line 92
    sget-object p0, Ljny;->a:Lqpc;

    .line 93
    .line 94
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 95
    .line 96
    .line 97
    sget-object p0, Ljow;->n:Ljow;

    .line 98
    .line 99
    new-array v0, v3, [Ljava/lang/Object;

    .line 100
    .line 101
    sget-object v1, Ljoy;->k:Ljoy;

    .line 102
    .line 103
    aput-object v1, v0, v2

    .line 104
    .line 105
    iget-object p1, p1, Ljnw;->c:Lqhw;

    .line 106
    .line 107
    invoke-interface {p1, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_1
    sget-object v0, Ljnw;->a:Lxhg;

    .line 112
    .line 113
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    check-cast v0, Lxhd;

    .line 118
    .line 119
    const/16 v1, 0x69

    .line 120
    .line 121
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    check-cast v0, Lxhd;

    .line 126
    .line 127
    iget p1, p1, Llpd;->e:I

    .line 128
    .line 129
    const-string v1, "Modules download canceled. Error code: %d"

    .line 130
    .line 131
    invoke-interface {v0, v1, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 132
    .line 133
    .line 134
    iget-object p1, p0, Ljnv;->a:Ljnw;

    .line 135
    .line 136
    iget-object v0, p1, Ljnw;->b:Lloz;

    .line 137
    .line 138
    invoke-interface {v0, p0}, Lloz;->b(Llox;)V

    .line 139
    .line 140
    .line 141
    sget-object p0, Ljow;->n:Ljow;

    .line 142
    .line 143
    new-array v0, v3, [Ljava/lang/Object;

    .line 144
    .line 145
    sget-object v1, Ljoy;->i:Ljoy;

    .line 146
    .line 147
    aput-object v1, v0, v2

    .line 148
    .line 149
    iget-object p1, p1, Ljnw;->c:Lqhw;

    .line 150
    .line 151
    invoke-interface {p1, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    :cond_2
    :goto_0
    return-void
.end method
