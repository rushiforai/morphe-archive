.class public final Ltzp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltzg;


# instance fields
.field public final a:Lurx;

.field private final b:Landroid/content/Context;

.field private final c:Lysr;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lurx;Lysr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltzp;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Ltzp;->a:Lurx;

    .line 7
    .line 8
    iput-object p3, p0, Ltzp;->c:Lysr;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ltzf;)Lycb;
    .locals 9

    .line 1
    const-string v1, "OffroadFileDownloader"

    .line 2
    .line 3
    iget-object v0, p1, Ltzf;->a:Landroid/net/Uri;

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/net/Uri;->getLastPathSegment()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v6

    .line 9
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 10
    .line 11
    .line 12
    const/4 v2, 0x2

    .line 13
    :try_start_0
    iget-object v3, p0, Ltzp;->b:Landroid/content/Context;

    .line 14
    .line 15
    new-instance v4, Lzww;

    .line 16
    .line 17
    const/4 v5, 0x0

    .line 18
    invoke-direct {v4, v3, v5}, Lzww;-><init>(Ljava/lang/Object;[B)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0, v4}, Lvki;->w(Landroid/net/Uri;Lzww;)Ljava/io/File;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-virtual {v0}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 26
    .line 27
    .line 28
    move-result-object v5
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 29
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 30
    .line 31
    .line 32
    const/4 v3, 0x1

    .line 33
    :try_start_1
    iget-object v0, p0, Ltzp;->c:Lysr;

    .line 34
    .line 35
    iget-object v4, p1, Ltzf;->a:Landroid/net/Uri;

    .line 36
    .line 37
    new-instance v7, Lvnu;

    .line 38
    .line 39
    invoke-direct {v7, v3}, Lvnu;-><init>(I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, v4, v7}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    move-object v7, v0

    .line 47
    check-cast v7, Lusa;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 48
    .line 49
    new-instance v2, Ltzo;

    .line 50
    .line 51
    const/4 v8, 0x0

    .line 52
    move-object v3, p0

    .line 53
    move-object v4, p1

    .line 54
    invoke-direct/range {v2 .. v8}, Ltzo;-><init>(Ltzp;Ltzf;Ljava/io/File;Ljava/lang/String;Lusa;I)V

    .line 55
    .line 56
    .line 57
    invoke-static {v2}, Lbou;->C(Lbdk;)Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    goto :goto_1

    .line 62
    :catch_0
    move-exception v0

    .line 63
    move-object v4, p1

    .line 64
    move-object p0, v0

    .line 65
    iget-object p1, v4, Ltzf;->a:Landroid/net/Uri;

    .line 66
    .line 67
    new-array v0, v2, [Ljava/lang/Object;

    .line 68
    .line 69
    const/4 v4, 0x0

    .line 70
    aput-object v1, v0, v4

    .line 71
    .line 72
    aput-object p1, v0, v3

    .line 73
    .line 74
    const-string p1, "%s: Unable to create mobstore ResponseWriter for file %s"

    .line 75
    .line 76
    invoke-static {p0, p1, v0}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    new-instance p1, Ltxc;

    .line 80
    .line 81
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 82
    .line 83
    .line 84
    iput v2, p1, Ltxc;->d:I

    .line 85
    .line 86
    sget-object v0, Ltxd;->y:Ltxd;

    .line 87
    .line 88
    iput-object v0, p1, Ltxc;->a:Ltxd;

    .line 89
    .line 90
    iput-object p0, p1, Ltxc;->c:Ljava/lang/Throwable;

    .line 91
    .line 92
    invoke-virtual {p1}, Ltxc;->a()Ltxe;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    new-instance p1, Lyco;

    .line 97
    .line 98
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :catch_1
    move-exception v0

    .line 103
    move-object v4, p1

    .line 104
    move-object p0, v0

    .line 105
    iget-object p1, v4, Ltzf;->a:Landroid/net/Uri;

    .line 106
    .line 107
    const-string v0, "%s: The file uri is malformed, uri = %s"

    .line 108
    .line 109
    invoke-static {v0, v1, p1}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    new-instance p1, Ltxc;

    .line 113
    .line 114
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 115
    .line 116
    .line 117
    iput v2, p1, Ltxc;->d:I

    .line 118
    .line 119
    sget-object v0, Ltxd;->x:Ltxd;

    .line 120
    .line 121
    iput-object v0, p1, Ltxc;->a:Ltxd;

    .line 122
    .line 123
    iput-object p0, p1, Ltxc;->c:Ljava/lang/Throwable;

    .line 124
    .line 125
    invoke-virtual {p1}, Ltxc;->a()Ltxe;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    new-instance p1, Lyco;

    .line 130
    .line 131
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 132
    .line 133
    .line 134
    :goto_0
    move-object p0, p1

    .line 135
    :goto_1
    return-object p0
.end method
