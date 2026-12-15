.class public final Lnvl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Ljava/lang/String;

.field public c:Z

.field public final d:Lnwj;

.field public final e:Lnyp;

.field private final f:Landroid/content/Context;

.field private final g:Loen;

.field private final h:Ljava/util/concurrent/Executor;

.field private final i:Landroid/icu/text/BreakIterator;

.field private final j:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/data/ContentSuggestionQueriesDispatcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnvl;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lnwj;Lnyp;Loen;Z)V
    .locals 2

    .line 1
    sget-object v0, Lnqi;->b:Lnqi;

    .line 2
    .line 3
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/text/BreakIterator;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lnvl;->f:Landroid/content/Context;

    .line 11
    .line 12
    iput-object p2, p0, Lnvl;->d:Lnwj;

    .line 13
    .line 14
    iput-object p4, p0, Lnvl;->g:Loen;

    .line 15
    .line 16
    iput-object v0, p0, Lnvl;->h:Ljava/util/concurrent/Executor;

    .line 17
    .line 18
    iput-object p3, p0, Lnvl;->e:Lnyp;

    .line 19
    .line 20
    iput-object v1, p0, Lnvl;->i:Landroid/icu/text/BreakIterator;

    .line 21
    .line 22
    iput-boolean p5, p0, Lnvl;->j:Z

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Z)V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lnvl;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lnvl;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0x51

    .line 14
    .line 15
    const-string p2, "ContentSuggestionQueriesDispatcher.java"

    .line 16
    .line 17
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/data/ContentSuggestionQueriesDispatcher"

    .line 18
    .line 19
    const-string v1, "onChanged"

    .line 20
    .line 21
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "Received text changed notification after deactivation."

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_0
    iget-object v0, p0, Lnvl;->b:Ljava/lang/String;

    .line 34
    .line 35
    if-nez p2, :cond_1

    .line 36
    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    if-eqz p1, :cond_1

    .line 40
    .line 41
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 42
    .line 43
    .line 44
    move-result p2

    .line 45
    if-nez p2, :cond_1

    .line 46
    .line 47
    invoke-virtual {p1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    if-eqz p2, :cond_1

    .line 52
    .line 53
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result p2

    .line 57
    if-nez p2, :cond_1

    .line 58
    .line 59
    iget-object v0, p0, Lnvl;->f:Landroid/content/Context;

    .line 60
    .line 61
    iget-object v1, p0, Lnvl;->i:Landroid/icu/text/BreakIterator;

    .line 62
    .line 63
    iget-object v2, p0, Lnvl;->g:Loen;

    .line 64
    .line 65
    iget-boolean v4, p0, Lnvl;->j:Z

    .line 66
    .line 67
    iget-object v5, p0, Lnvl;->h:Ljava/util/concurrent/Executor;

    .line 68
    .line 69
    move-object v3, p1

    .line 70
    invoke-static/range {v0 .. v5}, Lnsx;->a(Landroid/content/Context;Landroid/icu/text/BreakIterator;Loen;Ljava/lang/String;ZLjava/util/concurrent/Executor;)Lorm;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    new-instance p2, Lmap;

    .line 75
    .line 76
    const/16 v0, 0xb

    .line 77
    .line 78
    invoke-direct {p2, p0, v0}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    new-instance v0, Lmta;

    .line 82
    .line 83
    const/4 v1, 0x2

    .line 84
    invoke-direct {v0, v1}, Lmta;-><init>(I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1, p2, v0, v5}, Lorm;->G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_1
    move-object v3, p1

    .line 92
    :goto_0
    iput-object v3, p0, Lnvl;->b:Ljava/lang/String;

    .line 93
    .line 94
    :goto_1
    return-void
.end method
