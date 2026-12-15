.class public final Lsoj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lnqu;

.field public final c:Lsok;

.field public final d:Lnqx;

.field public final e:Lsom;

.field public final f:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final g:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/contactsaccessor/impl/ContactsAccessorImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsoj;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsok;Lsom;Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lsoj;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    invoke-static {p1}, Lnqu;->y(Landroid/content/Context;)Lnqu;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iput-object v0, p0, Lsoj;->b:Lnqu;

    .line 17
    .line 18
    sget-object v0, Lnqx;->b:Lnqx;

    .line 19
    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    const-class v1, Lnqx;

    .line 23
    .line 24
    monitor-enter v1

    .line 25
    :try_start_0
    sget-object v0, Lnqx;->b:Lnqx;

    .line 26
    .line 27
    if-nez v0, :cond_0

    .line 28
    .line 29
    new-instance v0, Lnqx;

    .line 30
    .line 31
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-direct {v0, p1}, Lnqx;-><init>(Landroid/content/Context;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Lnqt;->m()V

    .line 39
    .line 40
    .line 41
    sput-object v0, Lnqx;->b:Lnqx;

    .line 42
    .line 43
    :cond_0
    monitor-exit v1

    .line 44
    goto :goto_1

    .line 45
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    throw p0

    .line 47
    :catchall_0
    move-exception p0

    .line 48
    goto :goto_0

    .line 49
    :cond_1
    :goto_1
    iput-object v0, p0, Lsoj;->d:Lnqx;

    .line 50
    .line 51
    iput-object p2, p0, Lsoj;->c:Lsok;

    .line 52
    .line 53
    iput-object p3, p0, Lsoj;->e:Lsom;

    .line 54
    .line 55
    iput-object p4, p0, Lsoj;->g:Lqhw;

    .line 56
    .line 57
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 6

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lsoj;->c:Lsok;

    .line 8
    .line 9
    iget-object v2, v1, Lsok;->b:Ljava/util/Set;

    .line 10
    .line 11
    invoke-virtual {v0, v2}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 12
    .line 13
    .line 14
    iget-object v1, v1, Lsok;->a:Ljava/util/Set;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sget-object v1, Lsoj;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Lxhd;

    .line 30
    .line 31
    const/16 v2, 0x3f

    .line 32
    .line 33
    const-string v3, "ContactsAccessorImpl.java"

    .line 34
    .line 35
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/contactsaccessor/impl/ContactsAccessorImpl"

    .line 36
    .line 37
    const-string v5, "getContacts"

    .line 38
    .line 39
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Lxhd;

    .line 44
    .line 45
    move-object v2, v0

    .line 46
    check-cast v2, Lxed;

    .line 47
    .line 48
    iget v2, v2, Lxed;->d:I

    .line 49
    .line 50
    const-string v3, "Number of contacts returned by ContactsDataManager: %d [SD]"

    .line 51
    .line 52
    invoke-interface {v1, v3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 53
    .line 54
    .line 55
    sget-object v1, Lsni;->av:Lsni;

    .line 56
    .line 57
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    const/4 v3, 0x1

    .line 62
    new-array v3, v3, [Ljava/lang/Object;

    .line 63
    .line 64
    const/4 v4, 0x0

    .line 65
    aput-object v2, v3, v4

    .line 66
    .line 67
    iget-object p0, p0, Lsoj;->g:Lqhw;

    .line 68
    .line 69
    invoke-interface {p0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    return-object v0
.end method

.method public final b()Lwyx;
    .locals 5

    .line 1
    sget-object v0, Lsoj;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x47

    .line 10
    .line 11
    const-string v2, "ContactsAccessorImpl.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/contactsaccessor/impl/ContactsAccessorImpl"

    .line 14
    .line 15
    const-string v4, "getDeviceUserNames"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    iget-object p0, p0, Lsoj;->e:Lsom;

    .line 24
    .line 25
    invoke-virtual {p0}, Lsom;->e()Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-virtual {v1}, Lwyx;->size()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    const-string v2, "Number of device user names returned by ProfileDataManager: %d [SD]"

    .line 34
    .line 35
    invoke-interface {v0, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Lsom;->e()Lwyx;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0
.end method
