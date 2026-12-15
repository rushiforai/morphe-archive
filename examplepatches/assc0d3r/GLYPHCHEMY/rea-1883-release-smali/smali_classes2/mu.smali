.class public final Lmu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:I = -0x19000001

.field private static final b:I = -0x7fe4e4e5

.field private static c:Lnb;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public static final a(Lmr;)V
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {v0, v0}, Lkz;->b(II)Lni;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    sget v0, Lmu;->a:I

    .line 7
    .line 8
    sget v2, Lmu;->b:I

    .line 9
    .line 10
    invoke-static {v0, v2}, Lkz;->b(II)Lni;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {p0}, Lmr;->getWindow()Landroid/view/Window;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    const-string v0, "getDecorView(...)"

    .line 23
    .line 24
    invoke-static {v4, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    sget-object v0, Lmu;->c:Lnb;

    .line 28
    .line 29
    if-nez v0, :cond_4

    .line 30
    .line 31
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 32
    .line 33
    const/16 v3, 0x23

    .line 34
    .line 35
    if-lt v0, v3, :cond_0

    .line 36
    .line 37
    new-instance v0, Lmz;

    .line 38
    .line 39
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 44
    .line 45
    const/16 v3, 0x1e

    .line 46
    .line 47
    if-lt v0, v3, :cond_1

    .line 48
    .line 49
    new-instance v0, Lmy;

    .line 50
    .line 51
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 56
    .line 57
    const/16 v3, 0x1d

    .line 58
    .line 59
    if-lt v0, v3, :cond_2

    .line 60
    .line 61
    new-instance v0, Lmx;

    .line 62
    .line 63
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_2
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 68
    .line 69
    const/16 v3, 0x1c

    .line 70
    .line 71
    if-lt v0, v3, :cond_3

    .line 72
    .line 73
    new-instance v0, Lmw;

    .line 74
    .line 75
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_3
    new-instance v0, Lmv;

    .line 80
    .line 81
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 82
    .line 83
    .line 84
    :goto_0
    sput-object v0, Lmu;->c:Lnb;

    .line 85
    .line 86
    :cond_4
    invoke-virtual {p0}, Lmr;->getWindow()Landroid/view/Window;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    const-string v7, "getWindow(...)"

    .line 91
    .line 92
    invoke-static {v3, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    iget-object v5, v1, Lni;->c:Ljava/lang/Object;

    .line 96
    .line 97
    invoke-virtual {v4}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 98
    .line 99
    .line 100
    move-result-object v6

    .line 101
    const-string v8, "getResources(...)"

    .line 102
    .line 103
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v5, v6}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    check-cast v5, Ljava/lang/Boolean;

    .line 111
    .line 112
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    iget-object v6, v2, Lni;->c:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-virtual {v4}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 119
    .line 120
    .line 121
    move-result-object v9

    .line 122
    invoke-static {v9, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-interface {v6, v9}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v6

    .line 129
    check-cast v6, Ljava/lang/Boolean;

    .line 130
    .line 131
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 132
    .line 133
    .line 134
    move-result v6

    .line 135
    invoke-interface/range {v0 .. v6}, Lnb;->a(Lni;Lni;Landroid/view/Window;Landroid/view/View;ZZ)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {p0}, Lmr;->getWindow()Landroid/view/Window;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    invoke-static {p0, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    invoke-interface {v0, p0}, Lnb;->b(Landroid/view/Window;)V

    .line 146
    .line 147
    .line 148
    return-void
.end method
