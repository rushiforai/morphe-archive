.class public final Ladsv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public A:Lzxb;

.field public a:Ladsk;

.field public final b:Ljava/util/List;

.field public final c:Ljava/util/List;

.field public d:Z

.field public final e:Ladrr;

.field public f:Z

.field public final g:Ladsj;

.field public h:Ladrx;

.field public final i:Ladsn;

.field public j:Ljava/net/Proxy;

.field public k:Ljava/net/ProxySelector;

.field public final l:Ladrr;

.field public m:Ljavax/net/SocketFactory;

.field public n:Ljavax/net/ssl/SSLSocketFactory;

.field public o:Ljavax/net/ssl/X509TrustManager;

.field public final p:Ljava/util/List;

.field public final q:Ljava/util/List;

.field public r:Ljavax/net/ssl/HostnameVerifier;

.field public final s:Ladsc;

.field public t:Ladyj;

.field public u:I

.field public v:I

.field public w:I

.field public x:Laduf;

.field public y:Ladxy;

.field public z:Lzxb;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 119
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ladsk;

    invoke-direct {v0}, Ladsk;-><init>()V

    iput-object v0, p0, Ladsv;->a:Ladsk;

    new-instance v0, Ljava/util/ArrayList;

    .line 120
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Ladsv;->b:Ljava/util/List;

    new-instance v0, Ljava/util/ArrayList;

    .line 121
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Ladsv;->c:Ljava/util/List;

    sget-object v0, Ladso;->b:Ladso;

    .line 122
    sget-object v1, Ladtq;->a:Ljava/util/TimeZone;

    new-instance v1, Ladxy;

    invoke-direct {v1, v0}, Ladxy;-><init>(Ljava/lang/Object;)V

    iput-object v1, p0, Ladsv;->y:Ladxy;

    const/4 v0, 0x1

    iput-boolean v0, p0, Ladsv;->d:Z

    sget-object v1, Ladrr;->a:Ladrr;

    iput-object v1, p0, Ladsv;->e:Ladrr;

    iput-boolean v0, p0, Ladsv;->f:Z

    sget-object v0, Ladsj;->a:Ladsj;

    iput-object v0, p0, Ladsv;->g:Ladsj;

    sget-object v0, Ladsn;->a:Ladsn;

    iput-object v0, p0, Ladsv;->i:Ladsn;

    iput-object v1, p0, Ladsv;->l:Ladrr;

    .line 123
    sget-object v0, Ladxs;->c:Ladxs;

    .line 124
    invoke-static {}, Ljavax/net/SocketFactory;->getDefault()Ljavax/net/SocketFactory;

    move-result-object v0

    const-string v1, "getDefault(...)"

    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    iput-object v0, p0, Ladsv;->m:Ljavax/net/SocketFactory;

    .line 125
    sget-object v0, Ladsw;->b:Ljava/util/List;

    iput-object v0, p0, Ladsv;->p:Ljava/util/List;

    sget-object v0, Ladsw;->a:Ljava/util/List;

    iput-object v0, p0, Ladsv;->q:Ljava/util/List;

    sget-object v0, Ladyk;->a:Ladyk;

    iput-object v0, p0, Ladsv;->r:Ljavax/net/ssl/HostnameVerifier;

    .line 126
    sget-object v0, Ladsc;->a:Ladsc;

    iput-object v0, p0, Ladsv;->s:Ladsc;

    const/16 v0, 0x2710

    iput v0, p0, Ladsv;->u:I

    iput v0, p0, Ladsv;->v:I

    iput v0, p0, Ladsv;->w:I

    return-void
.end method

.method public constructor <init>(Ladsw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ladsv;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Ladsw;->c:Ladsk;

    .line 5
    .line 6
    iput-object v0, p0, Ladsv;->a:Ladsk;

    .line 7
    .line 8
    iget-object v0, p1, Ladsw;->C:Lzxb;

    .line 9
    .line 10
    iput-object v0, p0, Ladsv;->A:Lzxb;

    .line 11
    .line 12
    iget-object v0, p0, Ladsv;->b:Ljava/util/List;

    .line 13
    .line 14
    iget-object v1, p1, Ladsw;->d:Ljava/util/List;

    .line 15
    .line 16
    invoke-static {v0, v1}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Ladsv;->c:Ljava/util/List;

    .line 20
    .line 21
    iget-object v1, p1, Ladsw;->e:Ljava/util/List;

    .line 22
    .line 23
    invoke-static {v0, v1}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p1, Ladsw;->A:Ladxy;

    .line 27
    .line 28
    iput-object v0, p0, Ladsv;->y:Ladxy;

    .line 29
    .line 30
    iget-boolean v0, p1, Ladsw;->f:Z

    .line 31
    .line 32
    iput-boolean v0, p0, Ladsv;->d:Z

    .line 33
    .line 34
    iget-object v0, p1, Ladsw;->g:Ladrr;

    .line 35
    .line 36
    iput-object v0, p0, Ladsv;->e:Ladrr;

    .line 37
    .line 38
    iget-boolean v0, p1, Ladsw;->h:Z

    .line 39
    .line 40
    iput-boolean v0, p0, Ladsv;->f:Z

    .line 41
    .line 42
    iget-object v0, p1, Ladsw;->i:Ladsj;

    .line 43
    .line 44
    iput-object v0, p0, Ladsv;->g:Ladsj;

    .line 45
    .line 46
    iget-object v0, p1, Ladsw;->j:Ladrx;

    .line 47
    .line 48
    iput-object v0, p0, Ladsv;->h:Ladrx;

    .line 49
    .line 50
    iget-object v0, p1, Ladsw;->k:Ladsn;

    .line 51
    .line 52
    iput-object v0, p0, Ladsv;->i:Ladsn;

    .line 53
    .line 54
    iget-object v0, p1, Ladsw;->l:Ljava/net/Proxy;

    .line 55
    .line 56
    iput-object v0, p0, Ladsv;->j:Ljava/net/Proxy;

    .line 57
    .line 58
    iget-object v0, p1, Ladsw;->m:Ljava/net/ProxySelector;

    .line 59
    .line 60
    iput-object v0, p0, Ladsv;->k:Ljava/net/ProxySelector;

    .line 61
    .line 62
    iget-object v0, p1, Ladsw;->n:Ladrr;

    .line 63
    .line 64
    iput-object v0, p0, Ladsv;->l:Ladrr;

    .line 65
    .line 66
    iget-object v0, p1, Ladsw;->o:Ljavax/net/SocketFactory;

    .line 67
    .line 68
    iput-object v0, p0, Ladsv;->m:Ljavax/net/SocketFactory;

    .line 69
    .line 70
    iget-object v0, p1, Ladsw;->p:Ljavax/net/ssl/SSLSocketFactory;

    .line 71
    .line 72
    iput-object v0, p0, Ladsv;->n:Ljavax/net/ssl/SSLSocketFactory;

    .line 73
    .line 74
    iget-object v0, p1, Ladsw;->q:Ljavax/net/ssl/X509TrustManager;

    .line 75
    .line 76
    iput-object v0, p0, Ladsv;->o:Ljavax/net/ssl/X509TrustManager;

    .line 77
    .line 78
    iget-object v0, p1, Ladsw;->r:Ljava/util/List;

    .line 79
    .line 80
    iput-object v0, p0, Ladsv;->p:Ljava/util/List;

    .line 81
    .line 82
    iget-object v0, p1, Ladsw;->s:Ljava/util/List;

    .line 83
    .line 84
    iput-object v0, p0, Ladsv;->q:Ljava/util/List;

    .line 85
    .line 86
    iget-object v0, p1, Ladsw;->t:Ljavax/net/ssl/HostnameVerifier;

    .line 87
    .line 88
    iput-object v0, p0, Ladsv;->r:Ljavax/net/ssl/HostnameVerifier;

    .line 89
    .line 90
    iget-object v0, p1, Ladsw;->u:Ladsc;

    .line 91
    .line 92
    iput-object v0, p0, Ladsv;->s:Ladsc;

    .line 93
    .line 94
    iget-object v0, p1, Ladsw;->v:Ladyj;

    .line 95
    .line 96
    iput-object v0, p0, Ladsv;->t:Ladyj;

    .line 97
    .line 98
    iget v0, p1, Ladsw;->w:I

    .line 99
    .line 100
    iput v0, p0, Ladsv;->u:I

    .line 101
    .line 102
    iget v0, p1, Ladsw;->x:I

    .line 103
    .line 104
    iput v0, p0, Ladsv;->v:I

    .line 105
    .line 106
    iget v0, p1, Ladsw;->y:I

    .line 107
    .line 108
    iput v0, p0, Ladsv;->w:I

    .line 109
    .line 110
    iget-object v0, p1, Ladsw;->B:Lzxb;

    .line 111
    .line 112
    iput-object v0, p0, Ladsv;->z:Lzxb;

    .line 113
    .line 114
    iget-object p1, p1, Ladsw;->z:Laduf;

    .line 115
    .line 116
    iput-object p1, p0, Ladsv;->x:Laduf;

    .line 117
    .line 118
    return-void
.end method


# virtual methods
.method public final a(JLjava/util/concurrent/TimeUnit;)V
    .locals 1

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    const-string v0, "unit"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {p1, p2, p3}, Ladtq;->m(JLjava/util/concurrent/TimeUnit;)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iput p1, p0, Ladsv;->u:I

    .line 13
    .line 14
    return-void
.end method

.method public final b(JLjava/util/concurrent/TimeUnit;)V
    .locals 1

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    const-string v0, "unit"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {p1, p2, p3}, Ladtq;->m(JLjava/util/concurrent/TimeUnit;)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iput p1, p0, Ladsv;->v:I

    .line 13
    .line 14
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Ladsv;->d:Z

    .line 3
    .line 4
    return-void
.end method

.method public final d(JLjava/util/concurrent/TimeUnit;)V
    .locals 1

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    const-string v0, "unit"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {p1, p2, p3}, Ladtq;->m(JLjava/util/concurrent/TimeUnit;)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iput p1, p0, Ladsv;->w:I

    .line 13
    .line 14
    return-void
.end method
