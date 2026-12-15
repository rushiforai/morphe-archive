.class public final Lfih;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/compliance/AgenticDictationFeedbackAccessPointProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfih;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 0

    .line 1
    new-instance p0, Lfig;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 4

    .line 1
    const-class p0, Lfig;

    .line 2
    .line 3
    sget-object v0, Lqku;->b:Lqku;

    .line 4
    .line 5
    new-instance v1, Lqkt;

    .line 6
    .line 7
    const/16 v2, 0x186

    .line 8
    .line 9
    invoke-direct {v1, v2, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 10
    .line 11
    .line 12
    sget-object p0, Lqkq;->a:Lxhg;

    .line 13
    .line 14
    new-instance p0, Lqkn;

    .line 15
    .line 16
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    new-array v0, v0, [Lqpc;

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    sget-object v3, Lmvj;->a:Lqpc;

    .line 24
    .line 25
    aput-object v3, v0, v2

    .line 26
    .line 27
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 28
    .line 29
    .line 30
    sget-object v0, Lndf;->a:Lomh;

    .line 31
    .line 32
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 33
    .line 34
    .line 35
    sget-object v0, Lndf;->aB:Lomh;

    .line 36
    .line 37
    invoke-virtual {p0, v0}, Lqkn;->l(Lomh;)V

    .line 38
    .line 39
    .line 40
    sget v0, Lndi;->a:I

    .line 41
    .line 42
    const v0, 0x7f140956

    .line 43
    .line 44
    .line 45
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 53
    .line 54
    new-instance p0, Lqkv;

    .line 55
    .line 56
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 57
    .line 58
    .line 59
    return-object p0
.end method
