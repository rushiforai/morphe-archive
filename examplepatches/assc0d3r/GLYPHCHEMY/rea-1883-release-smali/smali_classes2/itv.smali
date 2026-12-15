.class public final Litv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Litv;

.field public static final b:Lxhg;


# instance fields
.field public volatile c:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Litv;

    .line 2
    .line 3
    invoke-direct {v0}, Litv;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Litv;->a:Litv;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/shared/NgaKeyboardLanguageSwitcher"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Litv;->b:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Litv;->c:Z

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a(Lskw;Landroid/content/Context;)V
    .locals 4

    .line 1
    invoke-static {p2}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-static {}, Lphn;->a()Lwyx;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Lima;

    .line 14
    .line 15
    const/4 v2, 0x3

    .line 16
    invoke-direct {v1, p1, v2}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-interface {v0}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    new-instance v1, Lght;

    .line 28
    .line 29
    const/16 v2, 0x11

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    invoke-direct {v1, p0, p2, v2, v3}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 33
    .line 34
    .line 35
    new-instance p0, Lilk;

    .line 36
    .line 37
    const/16 p2, 0xf

    .line 38
    .line 39
    invoke-direct {p0, p1, p2}, Lilk;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, v1, p0}, Lj$/util/Optional;->ifPresentOrElse(Ljava/util/function/Consumer;Ljava/lang/Runnable;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final b(Lskw;Landroid/content/Context;Ljava/util/function/Consumer;)V
    .locals 5

    .line 1
    const-string v0, "switchKeyboardLanguage"

    .line 2
    .line 3
    const-string v1, "com/google/android/apps/inputmethod/libs/nga/impl/shared/NgaKeyboardLanguageSwitcher"

    .line 4
    .line 5
    const-string v2, "NgaKeyboardLanguageSwitcher.java"

    .line 6
    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    sget-object p0, Litv;->b:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 p2, 0x29

    .line 18
    .line 19
    invoke-interface {p0, v1, v0, p2, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const-string p2, "Could not switch IME to %s, context was null [SDG]"

    .line 26
    .line 27
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    sget-object v3, Litv;->b:Lxhg;

    .line 32
    .line 33
    if-eqz p3, :cond_1

    .line 34
    .line 35
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    check-cast v3, Lxhd;

    .line 40
    .line 41
    const/16 v4, 0x2e

    .line 42
    .line 43
    invoke-interface {v3, v1, v0, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Lxhd;

    .line 48
    .line 49
    const-string v1, "Performing keyboard language switch using RUN_ON_IME_IDLE [SDG]"

    .line 50
    .line 51
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    new-instance v0, Lqey;

    .line 55
    .line 56
    new-instance v1, Lhrg;

    .line 57
    .line 58
    const/16 v2, 0xf

    .line 59
    .line 60
    invoke-direct {v1, p0, p1, p2, v2}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    const p0, 0x7fffffff

    .line 64
    .line 65
    .line 66
    const/16 p1, -0x27b5

    .line 67
    .line 68
    const/4 p2, 0x0

    .line 69
    invoke-direct {v0, p1, p2, v1, p0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 70
    .line 71
    .line 72
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-static {p3, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_1
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p3

    .line 84
    check-cast p3, Lxhd;

    .line 85
    .line 86
    const/16 v3, 0x3a

    .line 87
    .line 88
    invoke-interface {p3, v1, v0, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object p3

    .line 92
    check-cast p3, Lxhd;

    .line 93
    .line 94
    const-string v0, "Performing keyboard language switch directly [SDG]"

    .line 95
    .line 96
    invoke-interface {p3, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p0, p1, p2}, Litv;->a(Lskw;Landroid/content/Context;)V

    .line 100
    .line 101
    .line 102
    :goto_0
    return-void
.end method
