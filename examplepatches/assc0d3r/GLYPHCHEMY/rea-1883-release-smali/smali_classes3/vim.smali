.class public final Lvim;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ljava/util/concurrent/ExecutorService;

.field public final c:Ljava/util/concurrent/Executor;

.field public final d:Landroid/content/Context;

.field public final e:Lcdh;

.field public final f:Landroid/util/Size;

.field public g:I

.field public h:Layk;

.field public i:Lalq;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/signlanguage/CameraManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lvim;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcdh;Ljava/util/concurrent/ExecutorService;Landroid/util/Size;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/16 v0, 0x1e

    .line 5
    .line 6
    iput v0, p0, Lvim;->g:I

    .line 7
    .line 8
    iput-object p1, p0, Lvim;->d:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p3, p0, Lvim;->b:Ljava/util/concurrent/ExecutorService;

    .line 11
    .line 12
    invoke-static {p1}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lvim;->c:Ljava/util/concurrent/Executor;

    .line 17
    .line 18
    iput-object p2, p0, Lvim;->e:Lcdh;

    .line 19
    .line 20
    iput-object p4, p0, Lvim;->f:Landroid/util/Size;

    .line 21
    .line 22
    return-void
.end method
