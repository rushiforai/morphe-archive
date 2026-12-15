.class final Loka;
.super Lqki;
.source "PG"


# instance fields
.field final synthetic a:Lokc;


# direct methods
.method public constructor <init>(Lokc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loka;->a:Lokc;

    .line 5
    .line 6
    invoke-direct {p0}, Lqki;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic ej(Lqph;)V
    .locals 8

    .line 1
    const-string v0, "ExtensionManager$1.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lqkj;

    .line 7
    .line 8
    const-string v0, "Expected in UI thread, but not."

    .line 9
    .line 10
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Loka;->a:Lokc;

    .line 14
    .line 15
    new-instance v0, Lwza;

    .line 16
    .line 17
    const/4 v1, 0x4

    .line 18
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 19
    .line 20
    .line 21
    const-class v1, Lpns;

    .line 22
    .line 23
    invoke-virtual {p1, v1}, Lqkj;->c(Ljava/lang/Class;)Lxaf;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    check-cast v2, Ljava/lang/Class;

    .line 42
    .line 43
    invoke-virtual {p1, v2}, Lqkj;->a(Ljava/lang/Class;)Lqkv;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    if-nez v3, :cond_0

    .line 48
    .line 49
    sget-object v3, Lokc;->a:Lxhg;

    .line 50
    .line 51
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    check-cast v3, Lxhd;

    .line 56
    .line 57
    const-string v4, "updateKeyboardTypeToExtensionMap"

    .line 58
    .line 59
    const-string v5, "com/google/android/libraries/inputmethod/extension/ExtensionManager"

    .line 60
    .line 61
    const-string v6, "ExtensionManager.java"

    .line 62
    .line 63
    const/16 v7, 0xd8

    .line 64
    .line 65
    invoke-interface {v3, v5, v4, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    check-cast v3, Lxhd;

    .line 70
    .line 71
    invoke-virtual {v2}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    const-string v4, "Can\'t find the module def for %s"

    .line 76
    .line 77
    invoke-interface {v3, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_0
    iget-object v3, v3, Lqkv;->d:Lwyx;

    .line 82
    .line 83
    move-object v4, v3

    .line 84
    check-cast v4, Lxed;

    .line 85
    .line 86
    iget v4, v4, Lxed;->d:I

    .line 87
    .line 88
    const/4 v5, 0x0

    .line 89
    :goto_1
    if-ge v5, v4, :cond_1

    .line 90
    .line 91
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v6

    .line 95
    check-cast v6, Lqge;

    .line 96
    .line 97
    invoke-virtual {v0, v6, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    add-int/lit8 v5, v5, 0x1

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_1
    :goto_2
    goto :goto_0

    .line 104
    :cond_2
    const/4 v1, 0x1

    .line 105
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    iput-object v0, p0, Lokc;->c:Lwze;

    .line 110
    .line 111
    invoke-virtual {p0, p1}, Lokc;->v(Lqkj;)V

    .line 112
    .line 113
    .line 114
    iget-boolean p1, p0, Lokc;->m:Z

    .line 115
    .line 116
    if-eqz p1, :cond_3

    .line 117
    .line 118
    invoke-virtual {p0}, Lokc;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 119
    .line 120
    .line 121
    :cond_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 122
    .line 123
    .line 124
    return-void

    .line 125
    :catchall_0
    move-exception p0

    .line 126
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 127
    .line 128
    .line 129
    throw p0
.end method
