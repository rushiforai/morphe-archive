.class final Lkgm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lfyq;

.field private final c:Lkgp;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/downloader/ThemeIndicesSlicingStrategy"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkgm;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lfyq;Lkgp;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkgm;->b:Lfyq;

    .line 5
    .line 6
    iput-object p2, p0, Lkgm;->c:Lkgp;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Luhz;Lukc;Lucn;)Luhw;
    .locals 2

    .line 1
    const-string p3, "device_locale"

    .line 2
    .line 3
    const-string v0, ""

    .line 4
    .line 5
    invoke-virtual {p2, p3, v0}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-static {p2}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-static {p2, p1}, Lkgp;->a(Ljava/lang/String;Ljava/util/Collection;)Lulo;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-static {}, Luhw;->e()Luhv;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    if-eqz p1, :cond_0

    .line 26
    .line 27
    invoke-static {}, Luls;->g()Lulr;

    .line 28
    .line 29
    .line 30
    move-result-object p3

    .line 31
    invoke-virtual {p3, p1}, Lulr;->f(Lulo;)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lkgm;->b:Lfyq;

    .line 35
    .line 36
    invoke-interface {p0}, Lfyq;->a()Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    invoke-virtual {p3, p0}, Lulr;->g(I)V

    .line 41
    .line 42
    .line 43
    const/4 p0, 0x2

    .line 44
    invoke-virtual {p3, p0}, Lulr;->d(I)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p3}, Lulr;->a()Luls;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-virtual {p2, p0}, Luhv;->c(Luls;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    sget-object p0, Lkgm;->a:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const/16 p1, 0x2e

    .line 64
    .line 65
    const-string p3, "ThemeIndicesSlicingStrategy.java"

    .line 66
    .line 67
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/downloader/ThemeIndicesSlicingStrategy"

    .line 68
    .line 69
    const-string v1, "getSlices"

    .line 70
    .line 71
    invoke-interface {p0, v0, v1, p1, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    check-cast p0, Lxhd;

    .line 76
    .line 77
    const-string p1, "ThemeSlicingStrat() : No matching manifest."

    .line 78
    .line 79
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    :goto_0
    invoke-virtual {p2}, Luhv;->a()Luhw;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    return-object p0
.end method
