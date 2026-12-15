.class public final Lame;
.super Lans;
.source "PG"


# static fields
.field public static final synthetic f:I


# instance fields
.field public final a:I

.field public final b:Ljava/util/concurrent/atomic/AtomicReference;

.field public final c:I

.field public d:Lapa;

.field e:Lasn;

.field private t:I

.field private final u:Lavn;

.field private v:Laon;

.field private w:Laso;

.field private final x:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lalz;->a:Larn;

    .line 2
    .line 3
    return-void
.end method

.method public constructor <init>(Larn;)V
    .locals 3

    .line 1
    invoke-direct {p0, p1}, Lans;-><init>(Latk;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lame;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    const/4 p1, -0x1

    .line 13
    iput p1, p0, Lame;->t:I

    .line 14
    .line 15
    new-instance p1, Lacjv;

    .line 16
    .line 17
    invoke-direct {p1, p0, v0}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lame;->x:Lacjv;

    .line 21
    .line 22
    iget-object p1, p0, Lans;->j:Latk;

    .line 23
    .line 24
    check-cast p1, Larn;

    .line 25
    .line 26
    sget-object v1, Larn;->a:Laqw;

    .line 27
    .line 28
    invoke-static {p1, v1}, Lauh;->I(Lask;Laqw;)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_0

    .line 33
    .line 34
    invoke-virtual {p1}, Larn;->G()I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    iput v1, p0, Lame;->a:I

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const/4 v1, 0x1

    .line 42
    iput v1, p0, Lame;->a:I

    .line 43
    .line 44
    :goto_0
    sget-object v1, Larn;->h:Laqw;

    .line 45
    .line 46
    const/4 v2, 0x0

    .line 47
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    invoke-static {p1, v1, v2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Ljava/lang/Integer;

    .line 56
    .line 57
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    iput v1, p0, Lame;->c:I

    .line 62
    .line 63
    sget-object v1, Larn;->i:Laqw;

    .line 64
    .line 65
    invoke-static {p1, v1, v0}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lamc;

    .line 70
    .line 71
    new-instance v1, Lavn;

    .line 72
    .line 73
    invoke-direct {v1, v0}, Lavn;-><init>(Lamc;)V

    .line 74
    .line 75
    .line 76
    iput-object v1, p0, Lame;->u:Lavn;

    .line 77
    .line 78
    sget-object v0, Larn;->b:Laqw;

    .line 79
    .line 80
    invoke-static {p1, v0}, Lauh;->I(Lask;Laqw;)Z

    .line 81
    .line 82
    .line 83
    move-result v1

    .line 84
    if-eqz v1, :cond_1

    .line 85
    .line 86
    invoke-static {p1, v0}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    check-cast p1, Ljava/lang/Integer;

    .line 91
    .line 92
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    iput p1, p0, Lame;->t:I

    .line 97
    .line 98
    :cond_1
    return-void
.end method

.method private final U()V
    .locals 1

    .line 1
    iget-object v0, p0, Lame;->u:Lavn;

    .line 2
    .line 3
    invoke-virtual {v0}, Lavn;->d()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Lavn;->c()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lame;->d:Lapa;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lapa;->a()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method private final V(Lamc;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lans;->B()Lapz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lapz;->h(Lamc;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method private static W(Ljava/util/List;I)Z
    .locals 2

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Landroid/util/Pair;

    .line 16
    .line 17
    iget-object v0, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v0, Ljava/lang/Integer;

    .line 20
    .line 21
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    const/4 p0, 0x1

    .line 32
    goto :goto_1

    .line 33
    :cond_0
    goto :goto_0

    .line 34
    :cond_1
    const/4 p0, 0x0

    .line 35
    :goto_1
    return p0
.end method

.method private final X()Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0}, Laqf;->b()Lapt;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-interface {p0}, Lapt;->b()Lasv;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    :cond_0
    return v1
.end method

.method private static final Y(Ljava/util/Map;I)Z
    .locals 1

    .line 1
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-interface {p0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Ljava/util/List;

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public static s(Larz;)Z
    .locals 2

    .line 1
    sget-object v0, Larn;->e:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {p0, v0, v1}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const/4 v0, 0x2

    .line 9
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method public static t(Larz;)Z
    .locals 2

    .line 1
    sget-object v0, Larn;->e:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {p0, v0, v1}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const/4 v0, 0x3

    .line 9
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method public static u(Larz;)Z
    .locals 2

    .line 1
    sget-object v0, Larn;->e:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {p0, v0, v1}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const/4 v0, 0x1

    .line 9
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method


# virtual methods
.method public final Z(Laqz;)Lasz;
    .locals 1

    .line 1
    iget-object v0, p0, Lame;->e:Lasn;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lasn;->g(Laqz;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lame;->e:Lasn;

    .line 7
    .line 8
    invoke-virtual {v0}, Lasn;->a()Lasu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-static {v0}, Laakf;->r(Ljava/lang/Object;)Ljava/util/List;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-virtual {p0, v0}, Lans;->P(Ljava/util/List;)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lans;->k:Lasz;

    .line 20
    .line 21
    new-instance v0, Laaqb;

    .line 22
    .line 23
    invoke-direct {v0, p0}, Laaqb;-><init>(Lasz;)V

    .line 24
    .line 25
    .line 26
    iput-object p1, v0, Laaqb;->c:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {v0}, Laaqb;->b()Lasz;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0
.end method

.method public final a()I
    .locals 3

    .line 1
    iget-object v0, p0, Lame;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Lame;->t:I

    .line 5
    .line 6
    const/4 v2, -0x1

    .line 7
    if-ne v1, v2, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lans;->j:Latk;

    .line 10
    .line 11
    check-cast p0, Larn;

    .line 12
    .line 13
    sget-object v1, Larn;->b:Laqw;

    .line 14
    .line 15
    const/4 v2, 0x2

    .line 16
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-static {p0, v1, v2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Ljava/lang/Integer;

    .line 25
    .line 26
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    :cond_0
    monitor-exit v0

    .line 31
    return v1

    .line 32
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    throw p0

    .line 34
    :catchall_0
    move-exception p0

    .line 35
    goto :goto_0
.end method

.method protected final aa(Laqd;Latj;)Latk;
    .locals 10

    .line 1
    iget-object v0, p0, Lans;->i:Ljava/util/Set;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    move v3, v2

    .line 12
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    if-eqz v4, :cond_1

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    check-cast v4, Lanu;

    .line 23
    .line 24
    instance-of v5, v4, Laoc;

    .line 25
    .line 26
    if-eqz v5, :cond_0

    .line 27
    .line 28
    check-cast v4, Laoc;

    .line 29
    .line 30
    iget v3, v4, Laoc;->a:I

    .line 31
    .line 32
    move v3, v1

    .line 33
    :cond_0
    goto :goto_0

    .line 34
    :cond_1
    invoke-interface {p2}, Latj;->d()Larz;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    sget-object v4, Larn;->e:Laqw;

    .line 39
    .line 40
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    invoke-virtual {v0, v4, v3}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :cond_2
    invoke-interface {p1}, Laqd;->v()Lya;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const-class v3, Landroidx/camera/core/internal/compat/quirk/SoftwareJpegEncodingPreferredQuirk;

    .line 52
    .line 53
    invoke-virtual {v0, v3}, Lya;->m(Ljava/lang/Class;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    const-string v3, "ImageCapture"

    .line 58
    .line 59
    if-eqz v0, :cond_4

    .line 60
    .line 61
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 62
    .line 63
    invoke-interface {p2}, Latj;->d()Larz;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    sget-object v5, Larn;->g:Laqw;

    .line 68
    .line 69
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 70
    .line 71
    invoke-virtual {v4, v5, v6}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-virtual {v0, v4}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_3

    .line 80
    .line 81
    const-string v0, "Device quirk suggests software JPEG encoder, but it has been explicitly disabled."

    .line 82
    .line 83
    invoke-static {v3, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_3
    const-string v0, "Requesting software JPEG due to device quirk."

    .line 88
    .line 89
    invoke-static {v3, v0}, Lamq;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    invoke-interface {p2}, Latj;->d()Larz;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    invoke-virtual {v0, v5, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    :cond_4
    :goto_1
    invoke-interface {p2}, Latj;->d()Larz;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 104
    .line 105
    sget-object v5, Larn;->g:Laqw;

    .line 106
    .line 107
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 108
    .line 109
    invoke-virtual {v0, v5, v6}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    invoke-virtual {v4, v7}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v4

    .line 117
    const/4 v7, 0x0

    .line 118
    const/16 v8, 0x100

    .line 119
    .line 120
    if-eqz v4, :cond_7

    .line 121
    .line 122
    invoke-direct {p0}, Lame;->X()Z

    .line 123
    .line 124
    .line 125
    move-result v4

    .line 126
    if-eqz v4, :cond_5

    .line 127
    .line 128
    const-string v4, "Software JPEG cannot be used with Extensions."

    .line 129
    .line 130
    invoke-static {v3, v4}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    move v4, v2

    .line 134
    goto :goto_2

    .line 135
    :cond_5
    move v4, v1

    .line 136
    :goto_2
    sget-object v9, Larn;->d:Laqw;

    .line 137
    .line 138
    invoke-virtual {v0, v9, v7}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v9

    .line 142
    check-cast v9, Ljava/lang/Integer;

    .line 143
    .line 144
    if-eqz v9, :cond_6

    .line 145
    .line 146
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 147
    .line 148
    .line 149
    move-result v9

    .line 150
    if-eq v9, v8, :cond_6

    .line 151
    .line 152
    const-string v4, "Software JPEG cannot be used with non-JPEG output buffer format."

    .line 153
    .line 154
    invoke-static {v3, v4}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    move v4, v2

    .line 158
    :cond_6
    if-nez v4, :cond_8

    .line 159
    .line 160
    const-string v9, "Unable to support software JPEG. Disabling."

    .line 161
    .line 162
    invoke-static {v3, v9}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v0, v5, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    goto :goto_3

    .line 169
    :cond_7
    move v4, v2

    .line 170
    :cond_8
    :goto_3
    invoke-interface {p2}, Latj;->d()Larz;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    sget-object v3, Larn;->d:Laqw;

    .line 175
    .line 176
    invoke-virtual {v0, v3, v7}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    check-cast v0, Ljava/lang/Integer;

    .line 181
    .line 182
    const/16 v3, 0x23

    .line 183
    .line 184
    if-eqz v0, :cond_b

    .line 185
    .line 186
    invoke-direct {p0}, Lame;->X()Z

    .line 187
    .line 188
    .line 189
    move-result p0

    .line 190
    if-eqz p0, :cond_9

    .line 191
    .line 192
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 193
    .line 194
    .line 195
    move-result p0

    .line 196
    if-eq p0, v8, :cond_9

    .line 197
    .line 198
    move v1, v2

    .line 199
    :cond_9
    const-string p0, "Cannot set non-JPEG buffer format with Extensions enabled."

    .line 200
    .line 201
    invoke-static {v1, p0}, Lbou;->h(ZLjava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    invoke-interface {p2}, Latj;->d()Larz;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    sget-object v1, Laro;->l:Laqw;

    .line 209
    .line 210
    if-nez v4, :cond_a

    .line 211
    .line 212
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 213
    .line 214
    .line 215
    move-result v3

    .line 216
    :cond_a
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    invoke-virtual {p0, v1, v0}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 221
    .line 222
    .line 223
    goto/16 :goto_4

    .line 224
    .line 225
    :cond_b
    invoke-interface {p2}, Latj;->d()Larz;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    invoke-static {p0}, Lame;->s(Larz;)Z

    .line 230
    .line 231
    .line 232
    move-result p0

    .line 233
    const/16 v0, 0x20

    .line 234
    .line 235
    if-eqz p0, :cond_c

    .line 236
    .line 237
    invoke-interface {p2}, Latj;->d()Larz;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    sget-object v1, Laro;->l:Laqw;

    .line 242
    .line 243
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    invoke-virtual {p0, v1, v0}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 248
    .line 249
    .line 250
    goto/16 :goto_4

    .line 251
    .line 252
    :cond_c
    invoke-interface {p2}, Latj;->d()Larz;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    invoke-static {p0}, Lame;->t(Larz;)Z

    .line 257
    .line 258
    .line 259
    move-result p0

    .line 260
    if-eqz p0, :cond_d

    .line 261
    .line 262
    invoke-interface {p2}, Latj;->d()Larz;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    sget-object v1, Laro;->l:Laqw;

    .line 267
    .line 268
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    invoke-virtual {p0, v1, v0}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    invoke-interface {p2}, Latj;->d()Larz;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    sget-object v0, Laro;->m:Laqw;

    .line 280
    .line 281
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 282
    .line 283
    .line 284
    move-result-object v1

    .line 285
    invoke-virtual {p0, v0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 286
    .line 287
    .line 288
    goto/16 :goto_4

    .line 289
    .line 290
    :cond_d
    invoke-interface {p2}, Latj;->d()Larz;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    invoke-static {p0}, Lame;->u(Larz;)Z

    .line 295
    .line 296
    .line 297
    move-result p0

    .line 298
    if-eqz p0, :cond_e

    .line 299
    .line 300
    invoke-interface {p2}, Latj;->d()Larz;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    sget-object v0, Laro;->l:Laqw;

    .line 305
    .line 306
    const/16 v1, 0x1005

    .line 307
    .line 308
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 309
    .line 310
    .line 311
    move-result-object v1

    .line 312
    invoke-virtual {p0, v0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 313
    .line 314
    .line 315
    invoke-interface {p2}, Latj;->d()Larz;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    sget-object v0, Laro;->n:Laqw;

    .line 320
    .line 321
    sget-object v1, Lalf;->a:Lalf;

    .line 322
    .line 323
    invoke-virtual {p0, v0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 324
    .line 325
    .line 326
    goto :goto_4

    .line 327
    :cond_e
    if-eqz v4, :cond_f

    .line 328
    .line 329
    invoke-interface {p2}, Latj;->d()Larz;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    sget-object v0, Laro;->l:Laqw;

    .line 334
    .line 335
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 336
    .line 337
    .line 338
    move-result-object v1

    .line 339
    invoke-virtual {p0, v0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 340
    .line 341
    .line 342
    goto :goto_4

    .line 343
    :cond_f
    invoke-interface {p2}, Latj;->d()Larz;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    sget-object v0, Larn;->P:Laqw;

    .line 348
    .line 349
    invoke-virtual {p0, v0, v7}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    check-cast p0, Ljava/util/List;

    .line 354
    .line 355
    if-nez p0, :cond_10

    .line 356
    .line 357
    invoke-interface {p2}, Latj;->d()Larz;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    sget-object v0, Laro;->l:Laqw;

    .line 362
    .line 363
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 364
    .line 365
    .line 366
    move-result-object v1

    .line 367
    invoke-virtual {p0, v0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 368
    .line 369
    .line 370
    goto :goto_4

    .line 371
    :cond_10
    invoke-static {p0, v8}, Lame;->W(Ljava/util/List;I)Z

    .line 372
    .line 373
    .line 374
    move-result v0

    .line 375
    if-eqz v0, :cond_11

    .line 376
    .line 377
    invoke-interface {p2}, Latj;->d()Larz;

    .line 378
    .line 379
    .line 380
    move-result-object p0

    .line 381
    sget-object v0, Laro;->l:Laqw;

    .line 382
    .line 383
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 384
    .line 385
    .line 386
    move-result-object v1

    .line 387
    invoke-virtual {p0, v0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    goto :goto_4

    .line 391
    :cond_11
    invoke-static {p0, v3}, Lame;->W(Ljava/util/List;I)Z

    .line 392
    .line 393
    .line 394
    move-result p0

    .line 395
    if-eqz p0, :cond_12

    .line 396
    .line 397
    invoke-interface {p2}, Latj;->d()Larz;

    .line 398
    .line 399
    .line 400
    move-result-object p0

    .line 401
    sget-object v0, Laro;->l:Laqw;

    .line 402
    .line 403
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 404
    .line 405
    .line 406
    move-result-object v1

    .line 407
    invoke-virtual {p0, v0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 408
    .line 409
    .line 410
    :cond_12
    :goto_4
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 411
    .line 412
    invoke-interface {p2}, Latj;->d()Larz;

    .line 413
    .line 414
    .line 415
    move-result-object v0

    .line 416
    sget-object v1, Latk;->y:Laqw;

    .line 417
    .line 418
    invoke-virtual {v0, v1, v6}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 419
    .line 420
    .line 421
    move-result-object v0

    .line 422
    invoke-virtual {p0, v0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 423
    .line 424
    .line 425
    move-result p0

    .line 426
    if-nez p0, :cond_13

    .line 427
    .line 428
    invoke-interface {p1}, Laqd;->e()Landroid/graphics/Rect;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    new-instance v0, Landroid/util/Size;

    .line 433
    .line 434
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 435
    .line 436
    .line 437
    move-result v2

    .line 438
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 439
    .line 440
    .line 441
    move-result p0

    .line 442
    invoke-direct {v0, v2, p0}, Landroid/util/Size;-><init>(II)V

    .line 443
    .line 444
    .line 445
    new-instance p0, Laxn;

    .line 446
    .line 447
    invoke-direct {p0, p1, v0}, Laxn;-><init>(Laqd;Landroid/util/Size;)V

    .line 448
    .line 449
    .line 450
    invoke-interface {p2}, Latj;->b()Latk;

    .line 451
    .line 452
    .line 453
    move-result-object v0

    .line 454
    invoke-virtual {p0, v0}, Laxn;->c(Latk;)Ljava/util/List;

    .line 455
    .line 456
    .line 457
    move-result-object p0

    .line 458
    invoke-interface {p1, p0}, Laqd;->r(Ljava/util/List;)Z

    .line 459
    .line 460
    .line 461
    move-result p0

    .line 462
    if-nez p0, :cond_13

    .line 463
    .line 464
    invoke-interface {p2}, Latj;->d()Larz;

    .line 465
    .line 466
    .line 467
    move-result-object p0

    .line 468
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 469
    .line 470
    invoke-virtual {p0, v1, p1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 471
    .line 472
    .line 473
    :cond_13
    invoke-interface {p2}, Latj;->b()Latk;

    .line 474
    .line 475
    .line 476
    move-result-object p0

    .line 477
    return-object p0
.end method

.method public final ab()Ljava/util/Set;
    .locals 1

    .line 1
    new-instance p0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x4

    .line 7
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-interface {p0, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    return-object p0
.end method

.method public final ac()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "Attached camera cannot be null"

    .line 6
    .line 7
    invoke-static {v0, v1}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lame;->a()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    const/4 v1, 0x3

    .line 15
    if-ne v0, v1, :cond_1

    .line 16
    .line 17
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-interface {p0}, Lakj;->a()Laks;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-interface {p0}, Laks;->b()I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-eqz p0, :cond_1

    .line 32
    .line 33
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 34
    .line 35
    const-string v0, "Not a front camera despite setting FLASH_MODE_SCREEN in ImageCapture"

    .line 36
    .line 37
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0

    .line 41
    :cond_1
    return-void
.end method

.method protected final b(Lasz;Lasz;)Lasz;
    .locals 1

    .line 1
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    const-string p2, "ImageCapture"

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    invoke-static {p2, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lans;->F()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    iget-object v0, p0, Lans;->j:Latk;

    .line 18
    .line 19
    check-cast v0, Larn;

    .line 20
    .line 21
    invoke-virtual {p0, p2, v0, p1}, Lame;->r(Ljava/lang/String;Larn;Lasz;)Lasn;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    iput-object p2, p0, Lame;->e:Lasn;

    .line 26
    .line 27
    invoke-virtual {p2}, Lasn;->a()Lasu;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    invoke-static {p2}, Laakf;->r(Ljava/lang/Object;)Ljava/util/List;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    invoke-virtual {p0, p2}, Lans;->P(Ljava/util/List;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Lans;->J()V

    .line 39
    .line 40
    .line 41
    return-object p1
.end method

.method public final c(Laqz;)Latj;
    .locals 0

    .line 1
    invoke-static {p1}, Laly;->a(Laqz;)Laly;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final d(ZLato;)Latk;
    .locals 2

    .line 1
    sget-object v0, Lalz;->a:Larn;

    .line 2
    .line 3
    invoke-static {v0}, Lauh;->o(Latk;)Latm;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget p0, p0, Lame;->a:I

    .line 8
    .line 9
    invoke-interface {p2, v1, p0}, Lato;->a(Latm;I)Laqz;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-static {p0, v0}, Lauh;->N(Laqz;Laqz;)Laqz;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    :cond_0
    if-nez p0, :cond_1

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    invoke-static {p0}, Laly;->a(Laqz;)Laly;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {p0}, Laly;->c()Larn;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    :goto_0
    return-object p0
.end method

.method public final e()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lame;->U()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p0, v0}, Lame;->m(Z)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-direct {p0, v0}, Lame;->V(Lamc;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final h()I
    .locals 2

    .line 1
    iget-object p0, p0, Lans;->j:Latk;

    .line 2
    .line 3
    sget-object v0, Larn;->e:Laqw;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Ljava/lang/Integer;

    .line 15
    .line 16
    invoke-static {p0}, Lbou;->m(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    return p0
.end method

.method public final l()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final m(Z)V
    .locals 2

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lame;->w:Laso;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Laso;->b()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lame;->w:Laso;

    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Lame;->v:Laon;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0}, Laon;->a()V

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Lame;->v:Laon;

    .line 22
    .line 23
    :cond_1
    if-nez p1, :cond_2

    .line 24
    .line 25
    iget-object p1, p0, Lame;->d:Lapa;

    .line 26
    .line 27
    if-eqz p1, :cond_2

    .line 28
    .line 29
    invoke-virtual {p1}, Lapa;->a()V

    .line 30
    .line 31
    .line 32
    iput-object v1, p0, Lame;->d:Lapa;

    .line 33
    .line 34
    :cond_2
    invoke-virtual {p0}, Lans;->B()Lapz;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-interface {p0}, Lapz;->f()V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final o()V
    .locals 2

    .line 1
    const-string v0, "ImageCapture"

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lame;->q()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lame;->u:Lavn;

    .line 11
    .line 12
    invoke-direct {p0, v0}, Lame;->V(Lamc;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final p()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lame;->U()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final q()V
    .locals 2

    .line 1
    iget-object v0, p0, Lame;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    monitor-exit v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0}, Lans;->B()Lapz;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {p0}, Lame;->a()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    invoke-interface {v1, p0}, Lapz;->g(I)V

    .line 21
    .line 22
    .line 23
    monitor-exit v0

    .line 24
    :goto_0
    return-void

    .line 25
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_1
.end method

.method public final r(Ljava/lang/String;Larn;Lasz;)Lasn;
    .locals 12

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x2

    .line 5
    new-array v0, v1, [Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 9
    .line 10
    .line 11
    move-result-object v3

    .line 12
    aput-object p1, v0, v2

    .line 13
    .line 14
    const/4 p1, 0x1

    .line 15
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    aput-object p3, v0, p1

    .line 20
    .line 21
    const-string v5, "createPipeline(cameraId: %s, streamSpec: %s)"

    .line 22
    .line 23
    invoke-static {v5, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Laqf;

    .line 35
    .line 36
    invoke-interface {v0}, Laqf;->r()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    xor-int/lit8 v9, v0, 0x1

    .line 41
    .line 42
    iget-object v0, p0, Lame;->v:Laon;

    .line 43
    .line 44
    const/4 v5, 0x0

    .line 45
    if-eqz v0, :cond_0

    .line 46
    .line 47
    invoke-static {v9, v5}, Lbou;->i(ZLjava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lame;->v:Laon;

    .line 51
    .line 52
    invoke-virtual {v0}, Laon;->a()V

    .line 53
    .line 54
    .line 55
    :cond_0
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-interface {v0}, Laqf;->a()Laks;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    instance-of v6, v0, Lapg;

    .line 64
    .line 65
    const/16 v7, 0x1005

    .line 66
    .line 67
    if-eqz v6, :cond_2

    .line 68
    .line 69
    move-object v6, v0

    .line 70
    check-cast v6, Lapg;

    .line 71
    .line 72
    iget-object v6, v6, Lapg;->b:Lapt;

    .line 73
    .line 74
    invoke-interface {v6}, Lapt;->a()Lato;

    .line 75
    .line 76
    .line 77
    move-result-object v6

    .line 78
    sget-object v8, Latm;->a:Latm;

    .line 79
    .line 80
    invoke-interface {v6, v8, p1}, Lato;->a(Latm;I)Laqz;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    if-eqz v6, :cond_2

    .line 85
    .line 86
    sget-object v8, Larn;->P:Laqw;

    .line 87
    .line 88
    invoke-interface {v6, v8}, Laqz;->v(Laqw;)Z

    .line 89
    .line 90
    .line 91
    move-result v10

    .line 92
    if-eqz v10, :cond_2

    .line 93
    .line 94
    new-instance v10, Ljava/util/HashSet;

    .line 95
    .line 96
    invoke-direct {v10}, Ljava/util/HashSet;-><init>()V

    .line 97
    .line 98
    .line 99
    invoke-interface {v10, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    invoke-interface {v6, v8}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v6

    .line 106
    check-cast v6, Ljava/util/List;

    .line 107
    .line 108
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 109
    .line 110
    .line 111
    move-result-object v6

    .line 112
    :goto_0
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 113
    .line 114
    .line 115
    move-result v8

    .line 116
    if-eqz v8, :cond_3

    .line 117
    .line 118
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v8

    .line 122
    check-cast v8, Landroid/util/Pair;

    .line 123
    .line 124
    iget-object v8, v8, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast v8, Ljava/lang/Integer;

    .line 127
    .line 128
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 129
    .line 130
    .line 131
    move-result v8

    .line 132
    if-ne v8, v7, :cond_1

    .line 133
    .line 134
    invoke-interface {v10, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_1
    goto :goto_0

    .line 139
    :cond_2
    move-object v10, v5

    .line 140
    :cond_3
    :goto_1
    if-nez v10, :cond_5

    .line 141
    .line 142
    new-instance v10, Ljava/util/HashSet;

    .line 143
    .line 144
    invoke-direct {v10}, Ljava/util/HashSet;-><init>()V

    .line 145
    .line 146
    .line 147
    invoke-interface {v10, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    instance-of v3, v0, Laqd;

    .line 151
    .line 152
    if-eqz v3, :cond_4

    .line 153
    .line 154
    invoke-interface {v0}, Laqd;->q()Ljava/util/Set;

    .line 155
    .line 156
    .line 157
    move-result-object v6

    .line 158
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 159
    .line 160
    .line 161
    move-result-object v8

    .line 162
    invoke-interface {v6, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v6

    .line 166
    if-eqz v6, :cond_4

    .line 167
    .line 168
    invoke-interface {v10, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    :cond_4
    if-eqz v3, :cond_5

    .line 172
    .line 173
    invoke-interface {v0}, Laqd;->o()Ljava/util/Set;

    .line 174
    .line 175
    .line 176
    move-result-object v3

    .line 177
    const/4 v4, 0x3

    .line 178
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 179
    .line 180
    .line 181
    move-result-object v4

    .line 182
    invoke-interface {v3, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 183
    .line 184
    .line 185
    move-result v3

    .line 186
    if-eqz v3, :cond_5

    .line 187
    .line 188
    invoke-interface {v0}, Laqd;->q()Ljava/util/Set;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    const/16 v3, 0x20

    .line 193
    .line 194
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    invoke-interface {v0, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    move-result v0

    .line 202
    if-eqz v0, :cond_5

    .line 203
    .line 204
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    invoke-interface {v10, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    const-class v0, Landroidx/camera/core/internal/compat/quirk/SimultaneousRawJpegNotSupportedQuirk;

    .line 212
    .line 213
    invoke-static {v0}, Lavv;->a(Ljava/lang/Class;)Lase;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    if-nez v0, :cond_5

    .line 218
    .line 219
    invoke-interface {v10, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    :cond_5
    invoke-virtual {p0}, Lame;->h()I

    .line 223
    .line 224
    .line 225
    move-result v0

    .line 226
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    invoke-interface {v10, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    move-result v0

    .line 234
    new-instance v3, Ljava/lang/StringBuilder;

    .line 235
    .line 236
    const-string v4, "The specified output format ("

    .line 237
    .line 238
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    invoke-virtual {p0}, Lame;->h()I

    .line 242
    .line 243
    .line 244
    move-result v4

    .line 245
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 246
    .line 247
    .line 248
    const-string v4, ") is not supported by current configuration. Supported output formats: "

    .line 249
    .line 250
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 251
    .line 252
    .line 253
    invoke-virtual {v3, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 254
    .line 255
    .line 256
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v3

    .line 260
    invoke-static {v0, v3}, Lbou;->h(ZLjava/lang/Object;)V

    .line 261
    .line 262
    .line 263
    iget-object v0, p0, Lans;->j:Latk;

    .line 264
    .line 265
    sget-object v3, Larn;->k:Laqw;

    .line 266
    .line 267
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 268
    .line 269
    invoke-interface {v0, v3, v4}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    check-cast v0, Ljava/lang/Boolean;

    .line 274
    .line 275
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 276
    .line 277
    .line 278
    move-result v0

    .line 279
    if-eqz v0, :cond_c

    .line 280
    .line 281
    invoke-virtual {p2}, Larn;->b()I

    .line 282
    .line 283
    .line 284
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    invoke-interface {v0}, Laqf;->b()Lapt;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    invoke-interface {v0}, Lapt;->b()Lasv;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    if-eqz v0, :cond_c

    .line 297
    .line 298
    invoke-interface {v0}, Lasv;->e()Ljava/util/Map;

    .line 299
    .line 300
    .line 301
    move-result-object v0

    .line 302
    new-instance v3, Ljava/util/ArrayList;

    .line 303
    .line 304
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 305
    .line 306
    .line 307
    const/16 v4, 0x23

    .line 308
    .line 309
    invoke-static {v0, v4}, Lame;->Y(Ljava/util/Map;I)Z

    .line 310
    .line 311
    .line 312
    move-result v6

    .line 313
    if-eqz v6, :cond_6

    .line 314
    .line 315
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 316
    .line 317
    .line 318
    move-result-object v4

    .line 319
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 320
    .line 321
    .line 322
    :cond_6
    const/16 v4, 0x100

    .line 323
    .line 324
    invoke-static {v0, v4}, Lame;->Y(Ljava/util/Map;I)Z

    .line 325
    .line 326
    .line 327
    move-result v6

    .line 328
    if-eqz v6, :cond_7

    .line 329
    .line 330
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 331
    .line 332
    .line 333
    move-result-object v4

    .line 334
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 335
    .line 336
    .line 337
    :cond_7
    invoke-static {v0, v7}, Lame;->Y(Ljava/util/Map;I)Z

    .line 338
    .line 339
    .line 340
    move-result v4

    .line 341
    if-eqz v4, :cond_8

    .line 342
    .line 343
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 344
    .line 345
    .line 346
    move-result-object v4

    .line 347
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 348
    .line 349
    .line 350
    :cond_8
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 351
    .line 352
    .line 353
    move-result v4

    .line 354
    if-nez v4, :cond_9

    .line 355
    .line 356
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 357
    .line 358
    .line 359
    move-result-object v4

    .line 360
    invoke-interface {v4}, Laqf;->b()Lapt;

    .line 361
    .line 362
    .line 363
    move-result-object v4

    .line 364
    sget v6, Lapr;->a:I

    .line 365
    .line 366
    sget-object v6, Lapt;->e:Laqw;

    .line 367
    .line 368
    sget-object v7, Lapt;->g:Laps;

    .line 369
    .line 370
    invoke-static {v4, v6, v7}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object v4

    .line 374
    check-cast v4, Laps;

    .line 375
    .line 376
    invoke-interface {v4, v3}, Laps;->a(Ljava/util/List;)I

    .line 377
    .line 378
    .line 379
    move-result v3

    .line 380
    goto :goto_2

    .line 381
    :cond_9
    move v3, v2

    .line 382
    :goto_2
    if-eqz v3, :cond_c

    .line 383
    .line 384
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 385
    .line 386
    .line 387
    move-result-object v4

    .line 388
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 389
    .line 390
    .line 391
    move-result-object v0

    .line 392
    check-cast v0, Ljava/util/List;

    .line 393
    .line 394
    iget-object v4, p0, Lans;->j:Latk;

    .line 395
    .line 396
    sget-object v6, Larn;->j:Laqw;

    .line 397
    .line 398
    invoke-interface {v4, v6, v5}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v4

    .line 402
    check-cast v4, Laxn;

    .line 403
    .line 404
    if-eqz v4, :cond_b

    .line 405
    .line 406
    new-instance v6, Latt;

    .line 407
    .line 408
    invoke-direct {v6, p1}, Latt;-><init>(Z)V

    .line 409
    .line 410
    .line 411
    invoke-static {v0, v6}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 412
    .line 413
    .line 414
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 415
    .line 416
    .line 417
    move-result-object v6

    .line 418
    invoke-interface {v6}, Laqf;->d()Laqd;

    .line 419
    .line 420
    .line 421
    move-result-object v7

    .line 422
    invoke-interface {v7}, Laqd;->e()Landroid/graphics/Rect;

    .line 423
    .line 424
    .line 425
    move-result-object v7

    .line 426
    invoke-interface {v6}, Laqf;->d()Laqd;

    .line 427
    .line 428
    .line 429
    move-result-object v6

    .line 430
    new-instance v8, Landroid/util/Rational;

    .line 431
    .line 432
    invoke-virtual {v7}, Landroid/graphics/Rect;->width()I

    .line 433
    .line 434
    .line 435
    move-result v10

    .line 436
    invoke-virtual {v7}, Landroid/graphics/Rect;->height()I

    .line 437
    .line 438
    .line 439
    move-result v7

    .line 440
    invoke-direct {v8, v10, v7}, Landroid/util/Rational;-><init>(II)V

    .line 441
    .line 442
    .line 443
    invoke-virtual {p0}, Lans;->z()I

    .line 444
    .line 445
    .line 446
    invoke-interface {v6}, Laqd;->c()I

    .line 447
    .line 448
    .line 449
    invoke-interface {v6}, Laqd;->b()I

    .line 450
    .line 451
    .line 452
    invoke-static {v4, v0, v5, v8, v5}, Laxn;->f(Laxn;Ljava/util/List;Landroid/util/Size;Landroid/util/Rational;Lbmy;)Ljava/util/List;

    .line 453
    .line 454
    .line 455
    move-result-object v0

    .line 456
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 457
    .line 458
    .line 459
    move-result v4

    .line 460
    if-nez v4, :cond_a

    .line 461
    .line 462
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    check-cast v0, Landroid/util/Size;

    .line 467
    .line 468
    new-instance v4, Laoq;

    .line 469
    .line 470
    invoke-direct {v4, v0, v3}, Laoq;-><init>(Landroid/util/Size;I)V

    .line 471
    .line 472
    .line 473
    goto :goto_3

    .line 474
    :cond_a
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 475
    .line 476
    const-string p1, "The postview ResolutionSelector cannot select a valid size for the postview."

    .line 477
    .line 478
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    throw p0

    .line 482
    :cond_b
    new-instance v4, Latt;

    .line 483
    .line 484
    invoke-direct {v4, v2}, Latt;-><init>(Z)V

    .line 485
    .line 486
    .line 487
    invoke-static {v0, v4}, Ljava/util/Collections;->max(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    check-cast v0, Landroid/util/Size;

    .line 492
    .line 493
    new-instance v4, Laoq;

    .line 494
    .line 495
    invoke-direct {v4, v0, v3}, Laoq;-><init>(Landroid/util/Size;I)V

    .line 496
    .line 497
    .line 498
    :goto_3
    move-object v10, v4

    .line 499
    goto :goto_4

    .line 500
    :cond_c
    move-object v10, v5

    .line 501
    :goto_4
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    if-eqz v0, :cond_d

    .line 506
    .line 507
    :try_start_0
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 508
    .line 509
    .line 510
    move-result-object v0

    .line 511
    invoke-interface {v0}, Laqf;->d()Laqd;

    .line 512
    .line 513
    .line 514
    move-result-object v0

    .line 515
    invoke-interface {v0}, Laqd;->j()Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    move-result-object v0

    .line 519
    instance-of v3, v0, Landroid/hardware/camera2/CameraCharacteristics;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 520
    .line 521
    if-ne p1, v3, :cond_d

    .line 522
    .line 523
    move-object v5, v0

    .line 524
    goto :goto_5

    .line 525
    :catch_0
    move-exception v0

    .line 526
    const-string v3, "ImageCapture"

    .line 527
    .line 528
    const-string v4, "getCameraCharacteristics failed"

    .line 529
    .line 530
    invoke-static {v3, v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 531
    .line 532
    .line 533
    :cond_d
    :goto_5
    iget-object v7, p3, Lasz;->b:Landroid/util/Size;

    .line 534
    .line 535
    move-object v0, v5

    .line 536
    new-instance v5, Laon;

    .line 537
    .line 538
    iget-object v11, p0, Lans;->o:Ljava/lang/String;

    .line 539
    .line 540
    move-object v8, v0

    .line 541
    check-cast v8, Landroid/hardware/camera2/CameraCharacteristics;

    .line 542
    .line 543
    move-object v6, p2

    .line 544
    invoke-direct/range {v5 .. v11}, Laon;-><init>(Larn;Landroid/util/Size;Landroid/hardware/camera2/CameraCharacteristics;ZLaoq;Ljava/lang/String;)V

    .line 545
    .line 546
    .line 547
    iput-object v5, p0, Lame;->v:Laon;

    .line 548
    .line 549
    iget-object p2, p0, Lame;->d:Lapa;

    .line 550
    .line 551
    if-nez p2, :cond_e

    .line 552
    .line 553
    iget-object p2, p0, Lans;->j:Latk;

    .line 554
    .line 555
    invoke-interface {p2}, Latk;->h()Laoz;

    .line 556
    .line 557
    .line 558
    move-result-object p2

    .line 559
    iget-object v0, p0, Lame;->x:Lacjv;

    .line 560
    .line 561
    invoke-interface {p2, v0}, Laoz;->a(Lacjv;)Lapa;

    .line 562
    .line 563
    .line 564
    move-result-object p2

    .line 565
    iput-object p2, p0, Lame;->d:Lapa;

    .line 566
    .line 567
    :cond_e
    iget-object v0, p0, Lame;->v:Laon;

    .line 568
    .line 569
    invoke-static {}, Laus;->h()V

    .line 570
    .line 571
    .line 572
    iput-object v0, p2, Lapa;->b:Laon;

    .line 573
    .line 574
    iget-object v0, p2, Lapa;->b:Laon;

    .line 575
    .line 576
    invoke-static {}, Laus;->h()V

    .line 577
    .line 578
    .line 579
    iget-object v0, v0, Laon;->f:Laaqb;

    .line 580
    .line 581
    invoke-static {}, Laus;->h()V

    .line 582
    .line 583
    .line 584
    iget-object v3, v0, Laaqb;->d:Ljava/lang/Object;

    .line 585
    .line 586
    if-eqz v3, :cond_f

    .line 587
    .line 588
    move v2, p1

    .line 589
    :cond_f
    const-string v3, "The ImageReader is not initialized."

    .line 590
    .line 591
    invoke-static {v2, v3}, Lbou;->i(ZLjava/lang/String;)V

    .line 592
    .line 593
    .line 594
    iget-object v0, v0, Laaqb;->d:Ljava/lang/Object;

    .line 595
    .line 596
    move-object v2, v0

    .line 597
    check-cast v2, Lane;

    .line 598
    .line 599
    iget-object v2, v2, Lane;->a:Ljava/lang/Object;

    .line 600
    .line 601
    monitor-enter v2

    .line 602
    :try_start_1
    check-cast v0, Lane;

    .line 603
    .line 604
    iput-object p2, v0, Lane;->e:Lalh;

    .line 605
    .line 606
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 607
    iget-object p2, p0, Lame;->v:Laon;

    .line 608
    .line 609
    iget-object v0, p3, Lasz;->b:Landroid/util/Size;

    .line 610
    .line 611
    iget-object v2, p2, Laon;->b:Larn;

    .line 612
    .line 613
    invoke-static {v2, v0}, Lasn;->b(Latk;Landroid/util/Size;)Lasn;

    .line 614
    .line 615
    .line 616
    move-result-object v0

    .line 617
    iget-object v2, p2, Laon;->d:Laoi;

    .line 618
    .line 619
    invoke-virtual {v2}, Laoi;->a()Lard;

    .line 620
    .line 621
    .line 622
    move-result-object v3

    .line 623
    iget-object p2, p2, Laon;->e:Ljava/lang/String;

    .line 624
    .line 625
    invoke-virtual {v0, v3, p2}, Lasn;->h(Lard;Ljava/lang/String;)V

    .line 626
    .line 627
    .line 628
    iget-object v3, v2, Laoi;->f:Ljava/util/List;

    .line 629
    .line 630
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 631
    .line 632
    .line 633
    move-result v3

    .line 634
    if-le v3, p1, :cond_10

    .line 635
    .line 636
    iget-object v3, v2, Laoi;->b:Lard;

    .line 637
    .line 638
    if-eqz v3, :cond_10

    .line 639
    .line 640
    invoke-virtual {v0, v3, p2}, Lasn;->h(Lard;Ljava/lang/String;)V

    .line 641
    .line 642
    .line 643
    :cond_10
    iget-object v2, v2, Laoi;->c:Lard;

    .line 644
    .line 645
    if-eqz v2, :cond_11

    .line 646
    .line 647
    invoke-static {v2}, Lass;->a(Lard;)Lasr;

    .line 648
    .line 649
    .line 650
    move-result-object v2

    .line 651
    iput-object p2, v2, Lasr;->c:Ljava/lang/String;

    .line 652
    .line 653
    invoke-virtual {v2}, Lasr;->a()Lass;

    .line 654
    .line 655
    .line 656
    move-result-object p2

    .line 657
    iput-object p2, v0, Lasn;->h:Lass;

    .line 658
    .line 659
    :cond_11
    iget p2, p3, Lasz;->e:I

    .line 660
    .line 661
    iput p2, v0, Lasn;->g:I

    .line 662
    .line 663
    iget p2, p0, Lame;->a:I

    .line 664
    .line 665
    if-ne p2, v1, :cond_12

    .line 666
    .line 667
    iget-boolean p2, p3, Lasz;->h:Z

    .line 668
    .line 669
    if-nez p2, :cond_12

    .line 670
    .line 671
    invoke-virtual {p0}, Lans;->B()Lapz;

    .line 672
    .line 673
    .line 674
    move-result-object p2

    .line 675
    invoke-interface {p2, v0}, Lapz;->i(Lasn;)V

    .line 676
    .line 677
    .line 678
    :cond_12
    iget-object p2, p3, Lasz;->g:Laqz;

    .line 679
    .line 680
    if-eqz p2, :cond_13

    .line 681
    .line 682
    invoke-virtual {v0, p2}, Lasn;->g(Laqz;)V

    .line 683
    .line 684
    .line 685
    :cond_13
    iget-object p2, p0, Lame;->w:Laso;

    .line 686
    .line 687
    if-eqz p2, :cond_14

    .line 688
    .line 689
    invoke-virtual {p2}, Laso;->b()V

    .line 690
    .line 691
    .line 692
    :cond_14
    new-instance p2, Laso;

    .line 693
    .line 694
    new-instance p3, Lamt;

    .line 695
    .line 696
    invoke-direct {p3, p0, p1}, Lamt;-><init>(Ljava/lang/Object;I)V

    .line 697
    .line 698
    .line 699
    invoke-direct {p2, p3}, Laso;-><init>(Lasp;)V

    .line 700
    .line 701
    .line 702
    iput-object p2, p0, Lame;->w:Laso;

    .line 703
    .line 704
    iput-object p2, v0, Lasn;->e:Lasp;

    .line 705
    .line 706
    return-object v0

    .line 707
    :goto_6
    :try_start_2
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 708
    throw p0

    .line 709
    :catchall_0
    move-exception v0

    .line 710
    move-object p0, v0

    .line 711
    goto :goto_6
.end method

.method public final toString()Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lans;->G()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "ImageCapture:"

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method
