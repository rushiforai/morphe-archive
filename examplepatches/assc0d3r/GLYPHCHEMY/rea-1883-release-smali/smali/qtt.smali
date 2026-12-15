.class public abstract Lqtt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Landroid/database/sqlite/SQLiteTransactionListener;


# static fields
.field protected static final a:Ljava/lang/String;

.field public static final synthetic c:I


# instance fields
.field public final b:Lqtq;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Ljava/util/Locale;->JAPANESE:Ljava/util/Locale;

    .line 2
    .line 3
    invoke-static {v0}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const-string v1, "_ext"

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lqtt;->a:Ljava/lang/String;

    .line 22
    .line 23
    return-void
.end method

.method protected constructor <init>(Lqtq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqtt;->b:Lqtq;

    .line 5
    .line 6
    return-void
.end method

.method static f()V
    .locals 3

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lqts;->a:Lqts;

    .line 6
    .line 7
    const-string v2, "PersonalDictionaryDatabase.onChanged->NotificationCenter.notify"

    .line 8
    .line 9
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :catchall_0
    move-exception v0

    .line 20
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 21
    .line 22
    .line 23
    throw v0
.end method


# virtual methods
.method public abstract a(Lqtn;)J
.end method

.method public abstract b(Lqtn;)J
.end method

.method public abstract c()Lqtr;
.end method

.method public abstract close()V
.end method

.method public abstract d(Lskw;)Lqtr;
.end method

.method public abstract e(J)V
.end method

.method public final onBegin()V
    .locals 0

    .line 1
    return-void
.end method

.method public final onCommit()V
    .locals 0

    .line 1
    invoke-static {}, Lqtt;->f()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final onRollback()V
    .locals 0

    .line 1
    return-void
.end method
