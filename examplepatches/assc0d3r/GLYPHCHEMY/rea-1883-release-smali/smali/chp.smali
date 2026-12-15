.class public final synthetic Lchp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lchp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 7

    .line 1
    iget p0, p0, Lchp;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x4

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch p0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    sget-object p0, Lrme;->j:Lomh;

    .line 12
    .line 13
    invoke-static {p0, v0}, Lrfe;->e(Lomh;I)Lrfe;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    goto :goto_0

    .line 18
    :pswitch_0
    new-instance p0, Lqgs;

    .line 19
    .line 20
    invoke-direct {p0}, Lqgs;-><init>()V

    .line 21
    .line 22
    .line 23
    const v0, 0x7f0b0fcd

    .line 24
    .line 25
    .line 26
    iput v0, p0, Lqgs;->a:I

    .line 27
    .line 28
    invoke-virtual {p0}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    goto :goto_0

    .line 33
    :pswitch_1
    sget-object p0, Lkng;->a:Lxhg;

    .line 34
    .line 35
    sget-object p0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 36
    .line 37
    new-instance v4, Ltru;

    .line 38
    .line 39
    const-string v0, "width"

    .line 40
    .line 41
    const-class v1, Landroid/view/ViewGroup$LayoutParams;

    .line 42
    .line 43
    invoke-direct {v4, v0, v1, p0}, Ltru;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Class;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :pswitch_2
    new-instance p0, Lwza;

    .line 48
    .line 49
    invoke-direct {p0, v2}, Lwza;-><init>(I)V

    .line 50
    .line 51
    .line 52
    new-instance v0, Lexy;

    .line 53
    .line 54
    invoke-direct {v0, p0, v3}, Lexy;-><init>(Lwza;I)V

    .line 55
    .line 56
    .line 57
    invoke-static {v0}, Ldtk;->k(Lexw;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0, v1}, Lwza;->f(Z)Lwze;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    goto :goto_0

    .line 65
    :pswitch_3
    sget-object p0, Lcli;->a:[Ljava/lang/String;

    .line 66
    .line 67
    :try_start_0
    invoke-static {}, Lcii;->B()Ljava/lang/reflect/Method;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    if-eqz p0, :cond_0

    .line 72
    .line 73
    invoke-virtual {p0}, Ljava/lang/reflect/Method;->getReturnType()Ljava/lang/Class;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    if-eqz p0, :cond_0

    .line 78
    .line 79
    const-string v5, "beginTransaction"

    .line 80
    .line 81
    new-array v2, v2, [Ljava/lang/Class;

    .line 82
    .line 83
    sget-object v6, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 84
    .line 85
    aput-object v6, v2, v1

    .line 86
    .line 87
    const-class v1, Landroid/database/sqlite/SQLiteTransactionListener;

    .line 88
    .line 89
    aput-object v1, v2, v3

    .line 90
    .line 91
    const/4 v1, 0x2

    .line 92
    aput-object v6, v2, v1

    .line 93
    .line 94
    const-class v1, Landroid/os/CancellationSignal;

    .line 95
    .line 96
    aput-object v1, v2, v0

    .line 97
    .line 98
    invoke-virtual {p0, v5, v2}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 99
    .line 100
    .line 101
    move-result-object v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 102
    goto :goto_0

    .line 103
    :pswitch_4
    sget-object p0, Lcli;->a:[Ljava/lang/String;

    .line 104
    .line 105
    :try_start_1
    const-class p0, Landroid/database/sqlite/SQLiteDatabase;

    .line 106
    .line 107
    const-string v0, "getThreadSession"

    .line 108
    .line 109
    invoke-virtual {p0, v0, v4}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-virtual {p0, v3}, Ljava/lang/reflect/Method;->setAccessible(Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 114
    .line 115
    .line 116
    move-object v4, p0

    .line 117
    goto :goto_0

    .line 118
    :pswitch_5
    sget p0, Lcjd;->f:I

    .line 119
    .line 120
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 121
    .line 122
    goto :goto_0

    .line 123
    :pswitch_6
    sget-object v4, Lactx;->a:Lactx;

    .line 124
    .line 125
    :catchall_0
    :cond_0
    :goto_0
    return-object v4

    .line 126
    nop

    .line 127
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
