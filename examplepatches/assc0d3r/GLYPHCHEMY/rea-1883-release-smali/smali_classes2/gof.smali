.class public final Lgof;
.super Lfxw;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static volatile b:Lgof;


# instance fields
.field public i:Ljava/util/Locale;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgof;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lfza;Lyce;)V
    .locals 1

    .line 1
    const-string v0, "EmojifyModelManager"

    .line 2
    .line 3
    invoke-direct {p0, v0, p1, p2}, Lfxw;-><init>(Ljava/lang/String;Lfza;Lyce;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lgof;->i:Ljava/util/Locale;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method protected final b()Lfzt;
    .locals 1

    .line 1
    new-instance p0, Lfzs;

    .line 2
    .line 3
    const-string v0, "emojify"

    .line 4
    .line 5
    invoke-direct {p0, v0}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/16 v0, 0x12c

    .line 9
    .line 10
    iput v0, p0, Lfzs;->e:I

    .line 11
    .line 12
    iput v0, p0, Lfzs;->f:I

    .line 13
    .line 14
    new-instance v0, Lfzt;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lfzt;-><init>(Lfzs;)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method

.method public final c()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lgnw;->s:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final d()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lgnw;->w:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final e()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lgnw;->u:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final f()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lgnw;->v:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final g()Luhx;
    .locals 1

    .line 1
    new-instance v0, Lfys;

    .line 2
    .line 3
    iget-object p0, p0, Lgof;->i:Ljava/util/Locale;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lfys;-><init>(Ljava/util/Locale;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method protected final h()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "emojify"

    .line 2
    .line 3
    return-object p0
.end method

.method public final i()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "emojify"

    .line 2
    .line 3
    return-object p0
.end method
