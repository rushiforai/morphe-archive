.class public final Lksy;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static b:Ljava/lang/Boolean;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lqhw;

.field public final e:Ljava/io/File;

.field public final f:Lksu;

.field public final g:Lsmz;

.field public final h:Ljava/lang/String;

.field public final i:Lkst;

.field public volatile j:Lksz;

.field public k:Lktt;

.field public l:I

.field public volatile m:Lmmr;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/SodaRecognizer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lksy;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 10
    .line 11
    sput-object v0, Lksy;->b:Ljava/lang/Boolean;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Ljava/io/File;Lksu;Lkst;Lsmz;Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lksy;->l:I

    .line 6
    .line 7
    iput-object p1, p0, Lksy;->c:Landroid/content/Context;

    .line 8
    .line 9
    iput-object p2, p0, Lksy;->d:Lqhw;

    .line 10
    .line 11
    iput-object p3, p0, Lksy;->e:Ljava/io/File;

    .line 12
    .line 13
    iput-object p4, p0, Lksy;->f:Lksu;

    .line 14
    .line 15
    iput-object p5, p0, Lksy;->i:Lkst;

    .line 16
    .line 17
    iput-object p6, p0, Lksy;->g:Lsmz;

    .line 18
    .line 19
    iput-object p7, p0, Lksy;->h:Ljava/lang/String;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lksy;->l:I

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    if-ne v0, v1, :cond_1

    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lksy;->i:Lkst;

    .line 11
    .line 12
    invoke-virtual {v0}, Lkst;->close()V

    .line 13
    .line 14
    .line 15
    :cond_1
    const/4 v0, 0x3

    .line 16
    iput v0, p0, Lksy;->l:I

    .line 17
    .line 18
    monitor-exit p0

    .line 19
    return-void

    .line 20
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    throw v0

    .line 22
    :catchall_0
    move-exception v0

    .line 23
    goto :goto_0
.end method
