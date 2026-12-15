.class public final Lqnf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lwsj;

.field public final c:Lwqn;

.field public final d:Ljava/io/File;

.field public final e:Lj$/time/Duration;

.field public final f:Lj$/time/Duration;

.field public final g:Lycf;

.field public h:Lorm;

.field public i:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/net/cache/BackupCache"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqnf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lwsj;Lwqn;Ljava/io/File;Lj$/time/Duration;Lj$/time/Duration;Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqnf;->b:Lwsj;

    .line 5
    .line 6
    iput-object p2, p0, Lqnf;->c:Lwqn;

    .line 7
    .line 8
    iput-object p3, p0, Lqnf;->d:Ljava/io/File;

    .line 9
    .line 10
    iput-object p4, p0, Lqnf;->e:Lj$/time/Duration;

    .line 11
    .line 12
    iput-object p5, p0, Lqnf;->f:Lj$/time/Duration;

    .line 13
    .line 14
    iput-object p6, p0, Lqnf;->g:Lycf;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final close()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqnf;->h:Lorm;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Lqnf;->h:Lorm;

    .line 8
    .line 9
    iget-object v1, p0, Lqnf;->i:Lorm;

    .line 10
    .line 11
    invoke-static {v1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lqnf;->i:Lorm;

    .line 15
    .line 16
    return-void
.end method
