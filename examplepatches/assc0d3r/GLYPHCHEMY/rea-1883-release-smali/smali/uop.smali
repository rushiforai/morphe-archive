.class public final Luop;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lurm;


# instance fields
.field final synthetic a:Lyco;

.field final synthetic b:Ljava/lang/String;

.field final synthetic c:Ljava/io/File;

.field final synthetic d:Lvpd;


# direct methods
.method public constructor <init>(Lvft;Lyco;Ljava/lang/String;Lvpd;Ljava/io/File;)V
    .locals 0

    .line 1
    iput-object p2, p0, Luop;->a:Lyco;

    .line 2
    .line 3
    iput-object p3, p0, Luop;->b:Ljava/lang/String;

    .line 4
    .line 5
    iput-object p4, p0, Luop;->d:Lvpd;

    .line 6
    .line 7
    iput-object p5, p0, Luop;->c:Ljava/io/File;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Ljava/io/File;Lurl;)V
    .locals 2

    .line 1
    new-instance p1, Luor;

    .line 2
    .line 3
    iget-object v0, p0, Luop;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-direct {p1, v0, p2}, Luor;-><init>(Ljava/lang/String;Lurl;)V

    .line 6
    .line 7
    .line 8
    iget-object p2, p0, Luop;->d:Lvpd;

    .line 9
    .line 10
    iget-object v1, p0, Luop;->c:Ljava/io/File;

    .line 11
    .line 12
    invoke-virtual {p2, v0, v1, p1}, Lvpd;->a(Ljava/lang/String;Ljava/io/File;Ljava/lang/Exception;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Luop;->a:Lyco;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lyco;->o(Ljava/lang/Throwable;)Z

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final b(Ljava/io/File;)V
    .locals 8

    .line 1
    invoke-virtual {p1}, Ljava/io/File;->exists()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object p1, p0, Luop;->a:Lyco;

    .line 8
    .line 9
    iget-object v2, p0, Luop;->b:Ljava/lang/String;

    .line 10
    .line 11
    new-instance v0, Lulj;

    .line 12
    .line 13
    invoke-direct {v0, v2}, Lulj;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, v0}, Lyco;->n(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Luop;->d:Lvpd;

    .line 20
    .line 21
    iget-object p0, p0, Luop;->c:Ljava/io/File;

    .line 22
    .line 23
    iget-object v0, p1, Lvpd;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v0, Lulo;

    .line 26
    .line 27
    invoke-virtual {v0}, Lulo;->o()Lukd;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    move-object v0, v1

    .line 32
    check-cast v0, Luix;

    .line 33
    .line 34
    iget-object v3, v0, Luix;->a:Ljava/lang/String;

    .line 35
    .line 36
    sget-object v4, Lujt;->a:Lxin;

    .line 37
    .line 38
    sget-object v4, Lulc;->b:Ljava/lang/Object;

    .line 39
    .line 40
    monitor-enter v4

    .line 41
    :try_start_0
    sget-object v5, Lulc;->a:Ljava/util/Set;

    .line 42
    .line 43
    invoke-interface {v5, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    monitor-exit v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 47
    const/4 v4, 0x1

    .line 48
    invoke-virtual {v1, v4}, Lukd;->e(Z)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    iget-object v5, p1, Lvpd;->b:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v5, Ljava/io/File;

    .line 54
    .line 55
    invoke-virtual {v5}, Ljava/io/File;->length()J

    .line 56
    .line 57
    .line 58
    sget-object v5, Lulc;->b:Ljava/lang/Object;

    .line 59
    .line 60
    monitor-enter v5

    .line 61
    :try_start_1
    sget-object v6, Lulc;->a:Ljava/util/Set;

    .line 62
    .line 63
    invoke-interface {v6, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    monitor-exit v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 67
    invoke-virtual {p0}, Ljava/io/File;->length()J

    .line 68
    .line 69
    .line 70
    move-result-wide v5

    .line 71
    sget-object p0, Lujr;->a:Lujr;

    .line 72
    .line 73
    invoke-virtual {p0, v3}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    iget-object v0, v0, Luix;->b:Ljava/lang/String;

    .line 78
    .line 79
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    new-array v4, v4, [Ljava/lang/Object;

    .line 84
    .line 85
    const/4 v7, 0x0

    .line 86
    aput-object v3, v4, v7

    .line 87
    .line 88
    const-string v3, "download_end"

    .line 89
    .line 90
    invoke-interface {p0, v0, v3, v4}, Lujm;->b(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    iget-object p0, p1, Lvpd;->c:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast p0, Luoe;

    .line 96
    .line 97
    iget-object p0, p0, Luoe;->h:Luof;

    .line 98
    .line 99
    iget-object v3, p1, Lvpd;->a:Ljava/lang/Object;

    .line 100
    .line 101
    new-instance v0, Luod;

    .line 102
    .line 103
    move-wide v4, v5

    .line 104
    const/4 v6, 0x0

    .line 105
    invoke-direct/range {v0 .. v6}, Luod;-><init>(Lukd;Ljava/lang/String;Ljava/lang/Object;JI)V

    .line 106
    .line 107
    .line 108
    iget-object p0, p0, Luof;->e:Lucg;

    .line 109
    .line 110
    invoke-virtual {p0, v0}, Lucg;->r(Luen;)V

    .line 111
    .line 112
    .line 113
    goto :goto_2

    .line 114
    :goto_0
    :try_start_2
    monitor-exit v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 115
    throw p0

    .line 116
    :catchall_0
    move-exception v0

    .line 117
    move-object p0, v0

    .line 118
    goto :goto_0

    .line 119
    :goto_1
    :try_start_3
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 120
    throw p0

    .line 121
    :catchall_1
    move-exception v0

    .line 122
    move-object p0, v0

    .line 123
    goto :goto_1

    .line 124
    :cond_0
    new-instance p1, Ljava/io/IOException;

    .line 125
    .line 126
    const-string v0, "Downloaded file does not exist."

    .line 127
    .line 128
    invoke-direct {p1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    iget-object v0, p0, Luop;->a:Lyco;

    .line 132
    .line 133
    invoke-virtual {v0, p1}, Lyco;->o(Ljava/lang/Throwable;)Z

    .line 134
    .line 135
    .line 136
    iget-object v0, p0, Luop;->d:Lvpd;

    .line 137
    .line 138
    iget-object v1, p0, Luop;->b:Ljava/lang/String;

    .line 139
    .line 140
    iget-object p0, p0, Luop;->c:Ljava/io/File;

    .line 141
    .line 142
    invoke-virtual {v0, v1, p0, p1}, Lvpd;->a(Ljava/lang/String;Ljava/io/File;Ljava/lang/Exception;)V

    .line 143
    .line 144
    .line 145
    :goto_2
    return-void
.end method
