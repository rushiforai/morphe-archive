.class public final Loua;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loue;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lomh;

.field private static final g:Lppj;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lwsj;

.field public final e:Lotv;

.field public final f:Lppj;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/genai/context/HistoryContextReader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loua;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "writing_tools_context_max_messages"

    .line 10
    .line 11
    const-wide/16 v1, 0xc8

    .line 12
    .line 13
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Loua;->b:Lomh;

    .line 18
    .line 19
    new-instance v0, Lppj;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    sput-object v0, Loua;->g:Lppj;

    .line 25
    .line 26
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 3

    .line 1
    new-instance v0, Lepn;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lepn;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Loua;->g:Lppj;

    .line 9
    .line 10
    sget-object v2, Lotu;->a:Lotv;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Loua;->c:Landroid/content/Context;

    .line 16
    .line 17
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iput-object p1, p0, Loua;->d:Lwsj;

    .line 22
    .line 23
    iput-object v1, p0, Loua;->f:Lppj;

    .line 24
    .line 25
    iput-object v2, p0, Loua;->e:Lotv;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/inputmethod/EditorInfo;)Lycb;
    .locals 7

    .line 1
    new-instance v2, Lnve;

    .line 2
    .line 3
    const/16 v0, 0x11

    .line 4
    .line 5
    invoke-direct {v2, v0}, Lnve;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v5, Lnve;

    .line 9
    .line 10
    const/16 v0, 0x12

    .line 11
    .line 12
    invoke-direct {v5, v0}, Lnve;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sget-object v0, Lotw;->e:Lomh;

    .line 16
    .line 17
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/lang/Boolean;

    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget-object v0, p0, Loua;->c:Landroid/content/Context;

    .line 30
    .line 31
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sget-object v1, Loum;->c:Lomh;

    .line 36
    .line 37
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Ljava/lang/Number;

    .line 42
    .line 43
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 44
    .line 45
    .line 46
    move-result-wide v3

    .line 47
    long-to-int v1, v3

    .line 48
    invoke-static {v1}, Lpjh;->bQ(I)I

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    const-wide/16 v3, -0x1

    .line 53
    .line 54
    invoke-virtual {v0, v1, v3, v4}, Lcgm;->m(IJ)J

    .line 55
    .line 56
    .line 57
    move-result-wide v0

    .line 58
    cmp-long v3, v0, v3

    .line 59
    .line 60
    if-eqz v3, :cond_0

    .line 61
    .line 62
    const-wide/16 v3, 0x0

    .line 63
    .line 64
    cmp-long v3, v0, v3

    .line 65
    .line 66
    if-eqz v3, :cond_0

    .line 67
    .line 68
    invoke-static {v0, v1}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    goto :goto_0

    .line 77
    :cond_0
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    :goto_0
    move-object v3, v0

    .line 82
    iget-object v0, p0, Loua;->c:Landroid/content/Context;

    .line 83
    .line 84
    invoke-static {v0}, Lscp;->b(Landroid/content/Context;)Lscp;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    invoke-virtual {v0}, Lscp;->d()Lycb;

    .line 89
    .line 90
    .line 91
    move-result-object v6

    .line 92
    new-instance v0, Lotz;

    .line 93
    .line 94
    move-object v1, p0

    .line 95
    move-object v4, p1

    .line 96
    invoke-direct/range {v0 .. v5}, Lotz;-><init>(Loua;Ljava/util/function/Function;Lj$/util/Optional;Landroid/view/inputmethod/EditorInfo;Ljava/util/function/Function;)V

    .line 97
    .line 98
    .line 99
    sget-object p0, Lyav;->a:Lyav;

    .line 100
    .line 101
    invoke-static {v6, v0, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    return-object p0
.end method
