.class public final Ledi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwd;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ledi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ledi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ledi;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;IILdwb;)Ldyk;
    .locals 10

    .line 1
    iget v0, p0, Ledi;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Ledi;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p1, Landroid/net/Uri;

    .line 8
    .line 9
    check-cast v0, Ledz;

    .line 10
    .line 11
    invoke-virtual {v0, p1, p4}, Ledz;->c(Landroid/net/Uri;Ldwb;)Ldyk;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_1

    .line 19
    :cond_0
    iget-object p0, p0, Ledi;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p1, Ledx;

    .line 22
    .line 23
    invoke-virtual {p1}, Ledx;->f()Landroid/graphics/drawable/Drawable;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-static {p0, p1, p2, p3}, Lecq;->a(Ldys;Landroid/graphics/drawable/Drawable;II)Ldyk;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_1

    .line 32
    :cond_1
    check-cast p1, Ljava/io/InputStream;

    .line 33
    .line 34
    instance-of v0, p1, Ledg;

    .line 35
    .line 36
    const/4 v1, 0x1

    .line 37
    if-eqz v0, :cond_2

    .line 38
    .line 39
    check-cast p1, Ledg;

    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    move v2, v0

    .line 43
    goto :goto_0

    .line 44
    :cond_2
    iget-object v0, p0, Ledi;->b:Ljava/lang/Object;

    .line 45
    .line 46
    new-instance v2, Ledg;

    .line 47
    .line 48
    check-cast v0, Ldyz;

    .line 49
    .line 50
    invoke-direct {v2, p1, v0}, Ledg;-><init>(Ljava/io/InputStream;Ldyz;)V

    .line 51
    .line 52
    .line 53
    move-object p1, v2

    .line 54
    move v2, v1

    .line 55
    :goto_0
    sget-object v3, Leha;->a:Ljava/util/Queue;

    .line 56
    .line 57
    monitor-enter v3

    .line 58
    :try_start_0
    invoke-interface {v3}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Leha;

    .line 63
    .line 64
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 65
    if-nez v0, :cond_3

    .line 66
    .line 67
    new-instance v0, Leha;

    .line 68
    .line 69
    invoke-direct {v0}, Ljava/io/InputStream;-><init>()V

    .line 70
    .line 71
    .line 72
    :cond_3
    move-object v3, v0

    .line 73
    iput-object p1, v3, Leha;->b:Ljava/io/InputStream;

    .line 74
    .line 75
    new-instance v0, Lehh;

    .line 76
    .line 77
    invoke-direct {v0, v3}, Lehh;-><init>(Ljava/io/InputStream;)V

    .line 78
    .line 79
    .line 80
    new-instance v9, Ledh;

    .line 81
    .line 82
    invoke-direct {v9, p1, v3}, Ledh;-><init>(Ledg;Leha;)V

    .line 83
    .line 84
    .line 85
    :try_start_1
    iget-object p0, p0, Ledi;->a:Ljava/lang/Object;

    .line 86
    .line 87
    new-instance v5, Lecz;

    .line 88
    .line 89
    move-object v4, p0

    .line 90
    check-cast v4, Leco;

    .line 91
    .line 92
    iget-object v4, v4, Leco;->h:Ljava/util/List;

    .line 93
    .line 94
    move-object v6, p0

    .line 95
    check-cast v6, Leco;

    .line 96
    .line 97
    iget-object v6, v6, Leco;->i:Ldyz;

    .line 98
    .line 99
    invoke-direct {v5, v0, v4, v6, v1}, Lecz;-><init>(Ljava/io/InputStream;Ljava/util/List;Ldyz;I)V

    .line 100
    .line 101
    .line 102
    move-object v4, p0

    .line 103
    check-cast v4, Leco;

    .line 104
    .line 105
    move v6, p2

    .line 106
    move v7, p3

    .line 107
    move-object v8, p4

    .line 108
    invoke-virtual/range {v4 .. v9}, Leco;->a(Leda;IILdwb;Lecn;)Ldyk;

    .line 109
    .line 110
    .line 111
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 112
    invoke-virtual {v3}, Leha;->a()V

    .line 113
    .line 114
    .line 115
    if-eqz v2, :cond_4

    .line 116
    .line 117
    invoke-virtual {p1}, Ledg;->b()V

    .line 118
    .line 119
    .line 120
    :cond_4
    :goto_1
    return-object p0

    .line 121
    :catchall_0
    move-exception v0

    .line 122
    move-object p0, v0

    .line 123
    invoke-virtual {v3}, Leha;->a()V

    .line 124
    .line 125
    .line 126
    if-eqz v2, :cond_5

    .line 127
    .line 128
    invoke-virtual {p1}, Ledg;->b()V

    .line 129
    .line 130
    .line 131
    :cond_5
    throw p0

    .line 132
    :goto_2
    :try_start_2
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 133
    throw p0

    .line 134
    :catchall_1
    move-exception v0

    .line 135
    move-object p0, v0

    .line 136
    goto :goto_2
.end method

.method public final synthetic b(Ljava/lang/Object;Ldwb;)Z
    .locals 0

    .line 1
    iget p0, p0, Ledi;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    check-cast p1, Landroid/net/Uri;

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/net/Uri;->getScheme()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string p1, "android.resource"

    .line 12
    .line 13
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    check-cast p1, Ljava/io/InputStream;

    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    :goto_0
    return p0
.end method
