.class public final Ljdt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljdn;


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljdf;

.field public static final j:Lkvl;


# instance fields
.field public final c:Ljcc;

.field public final d:Lgto;

.field public final e:Lqhw;

.field public final f:Ladci;

.field public final g:Ladjb;

.field public final h:Ladgf;

.field public final i:Ladjd;

.field private final k:Lacwc;

.field private final l:Lacwc;

.field private final m:Ladci;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lkvl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ljdt;->j:Lkvl;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/search/customsticker/ui/viewmodel/CustomStickerTabViewModelProd"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ljdt;->a:Lxhg;

    .line 15
    .line 16
    new-instance v0, Ljdf;

    .line 17
    .line 18
    sget-object v2, Ljde;->a:Ljde;

    .line 19
    .line 20
    sget-object v3, Lacuo;->a:Lacuo;

    .line 21
    .line 22
    sget-object v4, Lacuq;->a:Lacuq;

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    move-object v5, v4

    .line 26
    invoke-direct/range {v0 .. v5}, Ljdf;-><init>(ZLjde;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Ljdt;->b:Ljdf;

    .line 30
    .line 31
    return-void
.end method

.method public constructor <init>(Lacwc;Lacwc;Ljcc;Lgto;Lqhw;)V
    .locals 1

    .line 1
    const-string v0, "mainContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "backgroundContext"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "customStickerRepository"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Ljdt;->k:Lacwc;

    .line 20
    .line 21
    iput-object p2, p0, Ljdt;->l:Lacwc;

    .line 22
    .line 23
    iput-object p3, p0, Ljdt;->c:Ljcc;

    .line 24
    .line 25
    iput-object p4, p0, Ljdt;->d:Lgto;

    .line 26
    .line 27
    iput-object p5, p0, Ljdt;->e:Lqhw;

    .line 28
    .line 29
    invoke-static {p2}, Ladcl;->g(Lacwc;)Ladci;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    iput-object p2, p0, Ljdt;->f:Ladci;

    .line 34
    .line 35
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    iput-object p1, p0, Ljdt;->m:Ladci;

    .line 40
    .line 41
    sget-object p2, Ljdt;->b:Ljdf;

    .line 42
    .line 43
    invoke-static {p2}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    iput-object p2, p0, Ljdt;->i:Ladjd;

    .line 48
    .line 49
    new-instance p3, Ladin;

    .line 50
    .line 51
    const/4 p4, 0x0

    .line 52
    invoke-direct {p3, p2, p4}, Ladin;-><init>(Ladjb;Ladds;)V

    .line 53
    .line 54
    .line 55
    iput-object p3, p0, Ljdt;->g:Ladjb;

    .line 56
    .line 57
    const/4 p3, -0x1

    .line 58
    const/4 p5, 0x0

    .line 59
    const/4 v0, 0x6

    .line 60
    invoke-static {p3, p5, p4, v0}, Lacyz;->x(IILacxs;I)Ladgf;

    .line 61
    .line 62
    .line 63
    move-result-object p3

    .line 64
    iput-object p3, p0, Ljdt;->h:Ladgf;

    .line 65
    .line 66
    new-instance p3, Ljcr;

    .line 67
    .line 68
    invoke-direct {p3, p0, p4, v0}, Ljcr;-><init>(Ljdt;Lacvx;I)V

    .line 69
    .line 70
    .line 71
    new-instance p0, Lixe;

    .line 72
    .line 73
    const/4 p5, 0x2

    .line 74
    invoke-direct {p0, p1, p2, p5}, Lixe;-><init>(Ladci;Ladil;I)V

    .line 75
    .line 76
    .line 77
    new-instance p2, Lwi;

    .line 78
    .line 79
    const/16 p5, 0xb

    .line 80
    .line 81
    invoke-direct {p2, p0, p3, p4, p5}, Lwi;-><init>(Lixe;Lacxw;Lacvx;I)V

    .line 82
    .line 83
    .line 84
    const/4 p0, 0x1

    .line 85
    const/4 p3, 0x4

    .line 86
    invoke-static {p1, p4, p3, p2, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 87
    .line 88
    .line 89
    return-void
.end method

.method public static final b(Ljdf;Ljbu;)Ljdf;
    .locals 8

    .line 1
    iget-object v0, p0, Ljdf;->d:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-static {v0, p1}, Lzws;->V(Ljava/util/Set;Ljava/lang/Object;)Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object v4

    .line 13
    const/4 v5, 0x0

    .line 14
    const/16 v6, 0x17

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    const/4 v2, 0x0

    .line 18
    const/4 v3, 0x0

    .line 19
    move-object v0, p0

    .line 20
    invoke-static/range {v0 .. v6}, Ljdf;->b(Ljdf;ZLjde;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;I)Ljdf;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move-object v1, p0

    .line 26
    invoke-static {v0, p1}, Lzws;->X(Ljava/util/Set;Ljava/lang/Object;)Ljava/util/Set;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    const/4 v6, 0x0

    .line 31
    const/16 v7, 0x17

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    const/4 v3, 0x0

    .line 35
    const/4 v4, 0x0

    .line 36
    invoke-static/range {v1 .. v7}, Ljdf;->b(Ljdf;ZLjde;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;I)Ljdf;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a(Ljbw;Landroid/view/inputmethod/EditorInfo;Ljava/util/function/Consumer;Lxqo;)V
    .locals 10

    .line 1
    const-string v0, "sticker"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v1, "editorInfo"

    .line 7
    .line 8
    invoke-static {p2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    :goto_0
    iget-object v1, p0, Ljdt;->i:Ladjd;

    .line 12
    .line 13
    invoke-virtual {v1}, Ladjd;->c()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    move-object v3, v2

    .line 18
    check-cast v3, Ljdf;

    .line 19
    .line 20
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-object v4, v3, Ljdf;->e:Ljava/util/Set;

    .line 24
    .line 25
    invoke-static {v4, p1}, Lzws;->X(Ljava/util/Set;Ljava/lang/Object;)Ljava/util/Set;

    .line 26
    .line 27
    .line 28
    move-result-object v8

    .line 29
    const/16 v9, 0xf

    .line 30
    .line 31
    const/4 v4, 0x0

    .line 32
    const/4 v5, 0x0

    .line 33
    const/4 v6, 0x0

    .line 34
    const/4 v7, 0x0

    .line 35
    invoke-static/range {v3 .. v9}, Ljdf;->b(Ljdf;ZLjde;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;I)Ljdf;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-virtual {v1, v2, v3}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-eqz v1, :cond_0

    .line 44
    .line 45
    iget-object v0, p0, Ljdt;->f:Ladci;

    .line 46
    .line 47
    new-instance v1, Ljdq;

    .line 48
    .line 49
    const/4 v7, 0x0

    .line 50
    move-object v2, p0

    .line 51
    move-object v3, p1

    .line 52
    move-object v4, p2

    .line 53
    move-object v5, p3

    .line 54
    move-object v6, p4

    .line 55
    invoke-direct/range {v1 .. v7}, Ljdq;-><init>(Ljdt;Ljbw;Landroid/view/inputmethod/EditorInfo;Ljava/util/function/Consumer;Lxqo;Lacvx;)V

    .line 56
    .line 57
    .line 58
    const/4 p0, 0x3

    .line 59
    const/4 p1, 0x0

    .line 60
    const/4 p2, 0x0

    .line 61
    invoke-static {v0, p1, p2, v1, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :cond_0
    goto :goto_0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object p0, p0, Ljdt;->f:Ladci;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
