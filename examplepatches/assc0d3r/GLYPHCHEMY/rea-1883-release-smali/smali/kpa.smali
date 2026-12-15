.class public final Lkpa;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lhgf;

.field public final c:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ui/suggestions/VoiceChipTooltipManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkpa;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V
    .locals 6

    .line 1
    new-instance v0, Lhgf;

    .line 2
    .line 3
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    sget-object v2, Lhgb;->a:Lhgb;

    .line 14
    .line 15
    sget-object v3, Lnzx;->a:Lxhg;

    .line 16
    .line 17
    new-instance v3, Lnzv;

    .line 18
    .line 19
    const-string v4, "protodatastore"

    .line 20
    .line 21
    const-string v5, "shared/SmartEditManualPromoInfo.pb"

    .line 22
    .line 23
    invoke-direct {v3, p1, v4, v5, v2}, Lnzv;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Laayi;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v3, v1}, Lnzv;->b(Ljava/util/concurrent/Executor;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v3}, Lnzv;->c()Lluk;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-direct {v0, p1, p2}, Lhgf;-><init>(Lluk;Ljava/util/concurrent/Executor;)V

    .line 34
    .line 35
    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 37
    .line 38
    .line 39
    iput-object v0, p0, Lkpa;->b:Lhgf;

    .line 40
    .line 41
    iput-object p2, p0, Lkpa;->c:Ljava/util/concurrent/Executor;

    .line 42
    .line 43
    return-void
.end method
