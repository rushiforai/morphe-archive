.class public final synthetic Lvph;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyak;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lvph;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvph;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lzww;Ljava/lang/Object;)Lyap;
    .locals 3

    .line 1
    iget p1, p0, Lvph;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    if-eq p1, v0, :cond_0

    .line 7
    .line 8
    check-cast p2, Ljava/lang/Void;

    .line 9
    .line 10
    new-instance p1, Lyap;

    .line 11
    .line 12
    iget-object p0, p0, Lvph;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p1, p0}, Lyap;-><init>(Lycb;)V

    .line 15
    .line 16
    .line 17
    return-object p1

    .line 18
    :cond_0
    check-cast p2, Lvpe;

    .line 19
    .line 20
    invoke-virtual {p2}, Lvpe;->a()V

    .line 21
    .line 22
    .line 23
    iget-object p0, p0, Lvph;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Luci;

    .line 26
    .line 27
    iget-object p1, p0, Luci;->b:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object p0, p0, Luci;->a:Ljava/lang/Object;

    .line 30
    .line 31
    new-instance v1, Lvpd;

    .line 32
    .line 33
    check-cast p0, [Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p1, Ljava/lang/String;

    .line 36
    .line 37
    invoke-direct {v1, p2, p0, p1}, Lvpd;-><init>(Lvpe;[Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    sget p0, Lvpp;->a:I

    .line 41
    .line 42
    new-instance p0, Lvpo;

    .line 43
    .line 44
    invoke-direct {p0, v1}, Lvpo;-><init>(Lvpd;)V

    .line 45
    .line 46
    .line 47
    iget-object p1, p2, Lvpe;->b:Ljava/util/concurrent/Executor;

    .line 48
    .line 49
    sget p2, Lwnx;->a:I

    .line 50
    .line 51
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 52
    .line 53
    .line 54
    move-result-object p2

    .line 55
    new-instance v1, Lacyx;

    .line 56
    .line 57
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 58
    .line 59
    .line 60
    new-instance v2, Lacdk;

    .line 61
    .line 62
    invoke-direct {v2, v1, p2, p0, v0}, Lacdk;-><init>(Lacyx;Lwnp;Ljava/lang/Runnable;I)V

    .line 63
    .line 64
    .line 65
    invoke-interface {p1, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 66
    .line 67
    .line 68
    sget-object p1, Lyav;->a:Lyav;

    .line 69
    .line 70
    new-instance p2, Lyap;

    .line 71
    .line 72
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-direct {p2, v0}, Lyap;-><init>(Lycb;)V

    .line 77
    .line 78
    .line 79
    new-instance v0, Lgex;

    .line 80
    .line 81
    const/16 v1, 0x9

    .line 82
    .line 83
    invoke-direct {v0, p2, p1, v1}, Lgex;-><init>(Lyap;Ljava/util/concurrent/Executor;I)V

    .line 84
    .line 85
    .line 86
    new-instance v1, Lybp;

    .line 87
    .line 88
    invoke-direct {v1, p0, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 89
    .line 90
    .line 91
    invoke-interface {p0, v1, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 92
    .line 93
    .line 94
    move-object p1, p2

    .line 95
    goto :goto_1

    .line 96
    :cond_1
    check-cast p2, Landroid/database/sqlite/SQLiteDatabase;

    .line 97
    .line 98
    invoke-virtual {p2}, Landroid/database/sqlite/SQLiteDatabase;->isWriteAheadLoggingEnabled()Z

    .line 99
    .line 100
    .line 101
    move-result p1

    .line 102
    iget-object p0, p0, Lvph;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast p0, Lvpn;

    .line 105
    .line 106
    iget-object v1, p0, Lvpn;->i:Ljava/util/concurrent/Executor;

    .line 107
    .line 108
    if-eqz p1, :cond_2

    .line 109
    .line 110
    iget-object p1, p0, Lvpn;->j:Ljava/util/concurrent/Executor;

    .line 111
    .line 112
    iget-object p0, p0, Lvpn;->o:Ladxy;

    .line 113
    .line 114
    new-instance v2, Lvpe;

    .line 115
    .line 116
    invoke-direct {v2, p2, p1, v1, p0}, Lvpe;-><init>(Landroid/database/sqlite/SQLiteDatabase;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ladxy;)V

    .line 117
    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_2
    iget-object p0, p0, Lvpn;->o:Ladxy;

    .line 121
    .line 122
    new-instance v2, Lvpe;

    .line 123
    .line 124
    invoke-direct {v2, p2, v1, v1, p0}, Lvpe;-><init>(Landroid/database/sqlite/SQLiteDatabase;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ladxy;)V

    .line 125
    .line 126
    .line 127
    :goto_0
    new-instance p0, Lybx;

    .line 128
    .line 129
    invoke-direct {p0, v2}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    new-array p1, v0, [Ljava/io/Closeable;

    .line 133
    .line 134
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    new-instance p2, Lvpg;

    .line 138
    .line 139
    invoke-direct {p2, v2, v0}, Lvpg;-><init>(Ljava/lang/Object;I)V

    .line 140
    .line 141
    .line 142
    const/4 v0, 0x0

    .line 143
    aput-object p2, p1, v0

    .line 144
    .line 145
    invoke-static {p0, p1}, Lvpn;->b(Lycb;[Ljava/io/Closeable;)Lyap;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    :goto_1
    return-object p1
.end method
