.class public final Lile;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnqq;


# static fields
.field public static final a:Lxin;

.field public static volatile b:Lile;


# instance fields
.field public final c:Lqtv;

.field public final d:Limq;

.field public e:[B

.field private final f:Ljava/util/concurrent/Executor;

.field private final g:Ljava/util/ArrayList;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "MozcShortcutsData"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lile;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/Executor;Lqtv;Limq;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lile;->g:Ljava/util/ArrayList;

    .line 10
    .line 11
    iput-object p1, p0, Lile;->f:Ljava/util/concurrent/Executor;

    .line 12
    .line 13
    iput-object p2, p0, Lile;->c:Lqtv;

    .line 14
    .line 15
    iput-object p3, p0, Lile;->d:Limq;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lile;->g:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/util/ArrayList;->trimToSize()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final c()V
    .locals 6

    .line 1
    iget-object v0, p0, Lile;->g:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/util/ArrayList;->trimToSize()V

    .line 15
    .line 16
    .line 17
    sget-object v0, Lile;->a:Lxin;

    .line 18
    .line 19
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lxij;

    .line 24
    .line 25
    const/16 v2, 0x7a

    .line 26
    .line 27
    const-string v3, "MozcShortcutsDataHandler.java"

    .line 28
    .line 29
    const-string v4, "com/google/android/apps/inputmethod/libs/mozc/ime/MozcShortcutsDataHandler"

    .line 30
    .line 31
    const-string v5, "endProcess"

    .line 32
    .line 33
    invoke-interface {v0, v4, v5, v2, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxij;

    .line 38
    .line 39
    const-string v2, "Scheduling import task"

    .line 40
    .line 41
    invoke-interface {v0, v2}, Lxij;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    new-instance v0, Lhyj;

    .line 45
    .line 46
    const/16 v2, 0xd

    .line 47
    .line 48
    const/4 v3, 0x0

    .line 49
    invoke-direct {v0, p0, v1, v2, v3}, Lhyj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lile;->f:Ljava/util/concurrent/Executor;

    .line 53
    .line 54
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method public final d([Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget-object p0, p0, Lile;->g:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0x30d40

    .line 8
    .line 9
    .line 10
    if-ge v0, v1, :cond_3

    .line 11
    .line 12
    invoke-static {p1}, Lqtv;->z([Ljava/lang/Object;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {p1}, Lqtv;->y([Ljava/lang/Object;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-static {p1}, Lqtv;->x([Ljava/lang/Object;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    array-length v3, p1

    .line 25
    const/4 v4, 0x5

    .line 26
    if-ge v3, v4, :cond_0

    .line 27
    .line 28
    const/4 p1, 0x0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 v3, 0x4

    .line 31
    aget-object p1, p1, v3

    .line 32
    .line 33
    check-cast p1, Ljava/lang/String;

    .line 34
    .line 35
    :goto_0
    invoke-static {v0}, Lilg;->e(Ljava/lang/String;)Z

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    if-eqz v3, :cond_3

    .line 40
    .line 41
    invoke-static {v1}, Lilg;->d(Ljava/lang/String;)Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-eqz v3, :cond_3

    .line 46
    .line 47
    const-string v3, ""

    .line 48
    .line 49
    if-nez p1, :cond_1

    .line 50
    .line 51
    move-object p1, v3

    .line 52
    :cond_1
    new-instance v4, Lilf;

    .line 53
    .line 54
    const/4 v5, 0x1

    .line 55
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 56
    .line 57
    .line 58
    move-result v6

    .line 59
    if-ne v5, v6, :cond_2

    .line 60
    .line 61
    move-object v2, v3

    .line 62
    :cond_2
    invoke-direct {v4, v1, v0, v2, p1}, Lilf;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p0, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    :cond_3
    return-void
.end method

.method public final g()V
    .locals 0

    .line 1
    iget-object p0, p0, Lile;->g:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
