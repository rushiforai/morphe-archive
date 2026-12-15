.class public final Lgep;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxin;


# instance fields
.field public final b:Lfza;

.field public final c:Lqhw;

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Landroid/content/Context;

.field public volatile f:Lfyv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "SuperDelight"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgep;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lfza;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lfyv;->a:Lfyv;

    .line 5
    .line 6
    iput-object v0, p0, Lgep;->f:Lfyv;

    .line 7
    .line 8
    iput-object p1, p0, Lgep;->e:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p2, p0, Lgep;->c:Lqhw;

    .line 11
    .line 12
    iput-object p3, p0, Lgep;->b:Lfza;

    .line 13
    .line 14
    iput-object p4, p0, Lgep;->d:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    return-void
.end method
