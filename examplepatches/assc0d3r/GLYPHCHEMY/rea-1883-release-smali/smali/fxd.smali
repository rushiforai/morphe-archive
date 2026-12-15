.class public final Lfxd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lwsg;

.field public static final b:Lwrg;


# instance fields
.field public final c:Ljava/lang/Object;

.field public d:Lwze;

.field public e:Lwze;

.field private final f:Ljava/lang/Object;

.field private g:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lwqj;->b:Lwqk;

    .line 2
    .line 3
    invoke-static {v0}, Lwsg;->c(Lwqk;)Lwsg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfxd;->a:Lwsg;

    .line 16
    .line 17
    const/16 v0, 0x20

    .line 18
    .line 19
    invoke-static {v0}, Lwrg;->d(C)Lwrg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lfxd;->b:Lwrg;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfxd;->c:Ljava/lang/Object;

    .line 10
    .line 11
    sget-object v0, Lxei;->b:Lwze;

    .line 12
    .line 13
    iput-object v0, p0, Lfxd;->d:Lwze;

    .line 14
    .line 15
    new-instance v1, Ljava/lang/Object;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lfxd;->f:Ljava/lang/Object;

    .line 21
    .line 22
    iput-object v0, p0, Lfxd;->g:Lwze;

    .line 23
    .line 24
    iput-object v0, p0, Lfxd;->e:Lwze;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ljava/util/Locale;)Lwyx;
    .locals 6

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lfxd;->f:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v1

    .line 10
    :try_start_0
    iget-object v2, p0, Lfxd;->g:Lwze;

    .line 11
    .line 12
    invoke-virtual {v2, p2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/icu/text/BreakIterator;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    if-nez v2, :cond_0

    .line 21
    .line 22
    invoke-static {p2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/Locale;)Landroid/icu/text/BreakIterator;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-static {p2, v2}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    iput-object p2, p0, Lfxd;->g:Lwze;

    .line 31
    .line 32
    :cond_0
    invoke-static {v2, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 40
    .line 41
    .line 42
    move-result p2

    .line 43
    goto :goto_1

    .line 44
    :goto_0
    const/4 v3, -0x1

    .line 45
    if-eq p0, v3, :cond_2

    .line 46
    .line 47
    invoke-virtual {p1, p2, p0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    if-nez v4, :cond_1

    .line 60
    .line 61
    new-instance v4, Lfxc;

    .line 62
    .line 63
    invoke-direct {v4, v3, p2, p0}, Lfxc;-><init>(Ljava/lang/String;II)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v0, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    :cond_1
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 70
    .line 71
    .line 72
    move-result p2
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 73
    :goto_1
    move v5, p2

    .line 74
    move p2, p0

    .line 75
    move p0, v5

    .line 76
    goto :goto_0

    .line 77
    :cond_2
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 78
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    return-object p0

    .line 83
    :catch_0
    move-exception p0

    .line 84
    :try_start_2
    throw p0

    .line 85
    :goto_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 86
    throw p0

    .line 87
    :catchall_0
    move-exception p0

    .line 88
    goto :goto_2
.end method
