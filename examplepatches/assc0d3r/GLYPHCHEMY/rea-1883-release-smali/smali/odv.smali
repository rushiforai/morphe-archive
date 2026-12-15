.class public final Lodv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loep;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ljava/util/concurrent/Executor;

.field public final c:Loef;

.field public final d:Lluk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/data/DefaultGlobalPreferencesProtoProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lodv;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Llut;->p()Lycf;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lodv;->b:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    sget-object v2, Loei;->a:Loei;

    .line 19
    .line 20
    sget-object v3, Lnzx;->a:Lxhg;

    .line 21
    .line 22
    new-instance v3, Lnzv;

    .line 23
    .line 24
    const-string v4, "protodatastore"

    .line 25
    .line 26
    const-string v5, "shared/global_variant_prefs.pb"

    .line 27
    .line 28
    invoke-direct {v3, v1, v4, v5, v2}, Lnzv;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Laayi;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v3, v0}, Lnzv;->b(Ljava/util/concurrent/Executor;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v3}, Lnzv;->c()Lluk;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iput-object v0, p0, Lodv;->d:Lluk;

    .line 39
    .line 40
    new-instance v0, Loef;

    .line 41
    .line 42
    invoke-direct {v0, p1}, Loef;-><init>(Landroid/content/Context;)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lodv;->c:Loef;

    .line 46
    .line 47
    return-void
.end method

.method public static b(Lwyx;)I
    .locals 2

    .line 1
    new-instance v0, Lfzb;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfzb;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-static {v1, v0}, Lwcs;->ag(Ljava/util/Iterator;Lwrm;)I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-gez v0, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-virtual {p0, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Loeq;

    .line 25
    .line 26
    iget v0, p0, Loeq;->b:I

    .line 27
    .line 28
    const/4 v1, 0x2

    .line 29
    if-ne v0, v1, :cond_1

    .line 30
    .line 31
    iget-object p0, p0, Loeq;->c:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Ljava/lang/Integer;

    .line 34
    .line 35
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    invoke-static {p0}, La;->av(I)I

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    if-nez p0, :cond_2

    .line 44
    .line 45
    :cond_1
    const/4 p0, 0x1

    .line 46
    :cond_2
    :goto_0
    return p0
.end method

.method public static c(Lwyx;)I
    .locals 2

    .line 1
    new-instance v0, Lfzb;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, v1}, Lfzb;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-static {v1, v0}, Lwcs;->ag(Ljava/util/Iterator;Lwrm;)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-gez v0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-virtual {p0, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Loeq;

    .line 24
    .line 25
    iget v0, p0, Loeq;->b:I

    .line 26
    .line 27
    const/4 v1, 0x1

    .line 28
    if-ne v0, v1, :cond_1

    .line 29
    .line 30
    iget-object p0, p0, Loeq;->c:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Ljava/lang/Integer;

    .line 33
    .line 34
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    invoke-static {p0}, La;->ay(I)I

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    if-nez p0, :cond_2

    .line 43
    .line 44
    :cond_1
    move p0, v1

    .line 45
    :cond_2
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(Loei;)V
    .locals 3

    .line 1
    new-instance v0, Lfld;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p1, v1}, Lfld;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lodv;->d:Lluk;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lluk;->i(Lbms;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Liwe;

    .line 14
    .line 15
    const/16 v2, 0xb

    .line 16
    .line 17
    invoke-direct {v1, p0, p1, v2}, Liwe;-><init>(Lodv;Loei;I)V

    .line 18
    .line 19
    .line 20
    new-instance p1, Lybp;

    .line 21
    .line 22
    invoke-direct {p1, v0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Lodv;->b:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method
