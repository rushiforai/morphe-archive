.class public abstract Lrpf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrpm;


# static fields
.field static final l:Ljava/lang/String;

.field public static final synthetic m:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lrpk;->c:Lrpk;

    .line 2
    .line 3
    iget-object v0, v0, Lrpk;->g:Ljava/lang/String;

    .line 4
    .line 5
    sput-object v0, Lrpf;->l:Ljava/lang/String;

    .line 6
    .line 7
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public abstract a()Lqnt;
.end method

.method public bridge synthetic b()Lrpl;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public abstract c()Lwrk;
.end method

.method public abstract d()Lwrk;
.end method

.method public abstract f()Lwrk;
.end method

.method public abstract g()Lwrk;
.end method

.method public final synthetic h()Lj$/time/Duration;
    .locals 0

    .line 1
    sget-object p0, Lqnu;->b:Lj$/time/Duration;

    .line 2
    .line 3
    return-object p0
.end method

.method public abstract i()Ljava/lang/String;
.end method

.method public final synthetic iW()Landroid/net/Uri;
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->bM(Lrpo;)Landroid/net/Uri;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic iX(Landroid/content/Context;)Lqnu;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lpjh;->bN(Lrpo;Landroid/content/Context;)Lqnu;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final iY()Lqnz;
    .locals 0

    .line 1
    sget-object p0, Lqnz;->i:Lqnz;

    .line 2
    .line 3
    return-object p0
.end method

.method public final iZ()Lwze;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lrpf;->i()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lrpf;->k()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v0, v1}, Lrpq;->a(Ljava/lang/String;Ljava/lang/String;)Lrpp;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const-string v1, "q"

    .line 14
    .line 15
    invoke-virtual {p0}, Lrpf;->m()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v0, v1, v2}, Lrpp;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const-string v1, "contentfilter"

    .line 23
    .line 24
    invoke-virtual {p0}, Lrpf;->l()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-virtual {v0, v1, v2}, Lrpp;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    const-string v1, "media_filter"

    .line 32
    .line 33
    sget-object v2, Lrpf;->l:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v0, v1, v2}, Lrpp;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    const-string v1, "ar_range"

    .line 39
    .line 40
    invoke-virtual {p0}, Lrpf;->c()Lwrk;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-virtual {v0, v1, v2}, Lrpp;->b(Ljava/lang/String;Lwrk;)V

    .line 45
    .line 46
    .line 47
    const-string v1, "pos"

    .line 48
    .line 49
    invoke-virtual {p0}, Lrpf;->g()Lwrk;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    invoke-virtual {v0, v1, v2}, Lrpp;->b(Ljava/lang/String;Lwrk;)V

    .line 54
    .line 55
    .line 56
    const-string v1, "limit"

    .line 57
    .line 58
    invoke-virtual {p0}, Lrpf;->f()Lwrk;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    invoke-virtual {v0, v1, v2}, Lrpp;->b(Ljava/lang/String;Lwrk;)V

    .line 63
    .line 64
    .line 65
    const-string v1, "component"

    .line 66
    .line 67
    invoke-virtual {p0}, Lrpf;->d()Lwrk;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-virtual {v0, v1, p0}, Lrpp;->b(Ljava/lang/String;Lwrk;)V

    .line 72
    .line 73
    .line 74
    invoke-static {}, Lrpq;->b()Lwze;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    invoke-virtual {v0, p0}, Lrpp;->e(Ljava/util/Map;)V

    .line 79
    .line 80
    .line 81
    const/4 p0, 0x1

    .line 82
    invoke-virtual {v0, p0}, Lwza;->f(Z)Lwze;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    return-object p0
.end method

.method public abstract j()Ljava/lang/String;
.end method

.method public abstract k()Ljava/lang/String;
.end method

.method public abstract l()Ljava/lang/String;
.end method

.method public abstract m()Ljava/lang/String;
.end method
