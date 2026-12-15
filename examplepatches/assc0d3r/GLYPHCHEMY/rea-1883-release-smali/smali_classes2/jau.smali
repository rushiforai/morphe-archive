.class public final Ljau;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnvw;


# static fields
.field public static final a:Lwze;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Ljay;

.field public final d:Lqhw;

.field public final e:Lpnq;

.field private final f:Lgto;

.field private final g:Lgtt;

.field private final h:Lcdh;

.field private final i:Ljava/util/function/Supplier;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const/16 v0, 0xe

    .line 2
    .line 3
    new-array v0, v0, [Ljava/lang/Object;

    .line 4
    .line 5
    sget-object v1, Lnss;->c:Lnss;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    aput-object v1, v0, v2

    .line 9
    .line 10
    sget-object v1, Lxqk;->b:Lxqk;

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    aput-object v1, v0, v2

    .line 14
    .line 15
    sget-object v1, Lnss;->d:Lnss;

    .line 16
    .line 17
    const/4 v2, 0x2

    .line 18
    aput-object v1, v0, v2

    .line 19
    .line 20
    sget-object v1, Lxqk;->c:Lxqk;

    .line 21
    .line 22
    const/4 v2, 0x3

    .line 23
    aput-object v1, v0, v2

    .line 24
    .line 25
    sget-object v1, Lnss;->e:Lnss;

    .line 26
    .line 27
    const/4 v2, 0x4

    .line 28
    aput-object v1, v0, v2

    .line 29
    .line 30
    sget-object v1, Lxqk;->d:Lxqk;

    .line 31
    .line 32
    const/4 v2, 0x5

    .line 33
    aput-object v1, v0, v2

    .line 34
    .line 35
    sget-object v1, Lnss;->a:Lnss;

    .line 36
    .line 37
    const/4 v2, 0x6

    .line 38
    aput-object v1, v0, v2

    .line 39
    .line 40
    sget-object v1, Lxqk;->s:Lxqk;

    .line 41
    .line 42
    const/4 v2, 0x7

    .line 43
    aput-object v1, v0, v2

    .line 44
    .line 45
    sget-object v1, Lnss;->b:Lnss;

    .line 46
    .line 47
    const/16 v3, 0x8

    .line 48
    .line 49
    aput-object v1, v0, v3

    .line 50
    .line 51
    sget-object v1, Lxqk;->r:Lxqk;

    .line 52
    .line 53
    const/16 v3, 0x9

    .line 54
    .line 55
    aput-object v1, v0, v3

    .line 56
    .line 57
    sget-object v1, Lnss;->g:Lnss;

    .line 58
    .line 59
    const/16 v3, 0xa

    .line 60
    .line 61
    aput-object v1, v0, v3

    .line 62
    .line 63
    sget-object v1, Lxqk;->e:Lxqk;

    .line 64
    .line 65
    const/16 v3, 0xb

    .line 66
    .line 67
    aput-object v1, v0, v3

    .line 68
    .line 69
    sget-object v1, Lnss;->h:Lnss;

    .line 70
    .line 71
    const/16 v3, 0xc

    .line 72
    .line 73
    aput-object v1, v0, v3

    .line 74
    .line 75
    sget-object v1, Lxqk;->i:Lxqk;

    .line 76
    .line 77
    const/16 v3, 0xd

    .line 78
    .line 79
    aput-object v1, v0, v3

    .line 80
    .line 81
    const/4 v1, 0x0

    .line 82
    invoke-static {v2, v0, v1}, Lxei;->a(I[Ljava/lang/Object;Lwza;)Lxei;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    sput-object v0, Ljau;->a:Lwze;

    .line 87
    .line 88
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lcdh;Lgto;Ljay;Lqhw;Lgtt;Ljava/util/function/Supplier;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljau;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Ljau;->e:Lpnq;

    .line 7
    .line 8
    iput-object p3, p0, Ljau;->h:Lcdh;

    .line 9
    .line 10
    iput-object p4, p0, Ljau;->f:Lgto;

    .line 11
    .line 12
    iput-object p5, p0, Ljau;->c:Ljay;

    .line 13
    .line 14
    iput-object p6, p0, Ljau;->d:Lqhw;

    .line 15
    .line 16
    iput-object p7, p0, Ljau;->g:Lgtt;

    .line 17
    .line 18
    iput-object p8, p0, Ljau;->i:Ljava/util/function/Supplier;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a(Lnst;ILnsu;Lnyp;)V
    .locals 8

    .line 1
    iget-object v0, p0, Ljau;->i:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    move-object v4, v0

    .line 8
    check-cast v4, Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    iget-object v0, p1, Lnst;->a:Lozf;

    .line 11
    .line 12
    invoke-virtual {p4, v0}, Lnyp;->d(Lozf;)V

    .line 13
    .line 14
    .line 15
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-virtual {v1, v0}, Lgtj;->f(Lozf;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1, p2}, Lgtj;->h(I)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v1, v4}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 26
    .line 27
    .line 28
    iget-object p2, p0, Ljau;->g:Lgtt;

    .line 29
    .line 30
    invoke-virtual {v1, p2}, Lgtj;->i(Lgtt;)V

    .line 31
    .line 32
    .line 33
    iget-object p2, p0, Ljau;->e:Lpnq;

    .line 34
    .line 35
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    new-instance v0, Lirf;

    .line 39
    .line 40
    const/16 v2, 0x11

    .line 41
    .line 42
    invoke-direct {v0, p2, v2}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    iput-object v0, v1, Lgtj;->c:Ljava/util/function/Consumer;

    .line 46
    .line 47
    invoke-virtual {v1}, Lgtj;->a()Lgtk;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    iget-object v0, p0, Ljau;->f:Lgto;

    .line 52
    .line 53
    invoke-virtual {v0, p2}, Lgto;->a(Lgtk;)Lorm;

    .line 54
    .line 55
    .line 56
    move-result-object p2

    .line 57
    new-instance v7, Lorv;

    .line 58
    .line 59
    invoke-direct {v7}, Lorv;-><init>()V

    .line 60
    .line 61
    .line 62
    new-instance v0, Ljsk;

    .line 63
    .line 64
    const/4 v6, 0x1

    .line 65
    move-object v1, p0

    .line 66
    move-object v2, p1

    .line 67
    move-object v3, p3

    .line 68
    move-object v5, p4

    .line 69
    invoke-direct/range {v0 .. v6}, Ljsk;-><init>(Ljau;Lnst;Lnsu;Landroid/view/inputmethod/EditorInfo;Lnyp;I)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v7, v0}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 73
    .line 74
    .line 75
    iget-object p0, v1, Ljau;->h:Lcdh;

    .line 76
    .line 77
    iput-object p0, v7, Lorv;->b:Lcdh;

    .line 78
    .line 79
    sget-object p0, Lnqi;->b:Lnqi;

    .line 80
    .line 81
    iput-object p0, v7, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 82
    .line 83
    invoke-virtual {v7}, Lorv;->a()Lorh;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-virtual {p2, p0}, Lorm;->E(Lorh;)V

    .line 88
    .line 89
    .line 90
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljau;->c:Ljay;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljay;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
