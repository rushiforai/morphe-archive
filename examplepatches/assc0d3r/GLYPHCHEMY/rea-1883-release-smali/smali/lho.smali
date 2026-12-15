.class public final Llho;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llgx;


# static fields
.field public static final a:Lj$/util/concurrent/ConcurrentHashMap;

.field static b:Ljava/lang/Boolean;

.field static c:Ljava/lang/Long;

.field public static final e:Lysr;


# instance fields
.field public final d:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lysr;

    .line 2
    .line 3
    sget-object v1, Lmet;->a:Lrig;

    .line 4
    .line 5
    const-string v1, "com.google.android.gms.clearcut.public"

    .line 6
    .line 7
    invoke-static {v1}, Lvcw;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const-string v2, ""

    .line 12
    .line 13
    invoke-direct {v0, v1, v2, v2}, Lysr;-><init>(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-object v1, v0, Lysr;->c:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object v0, v0, Lysr;->a:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance v2, Lysr;

    .line 21
    .line 22
    check-cast v0, Ljava/lang/String;

    .line 23
    .line 24
    check-cast v1, Landroid/net/Uri;

    .line 25
    .line 26
    const-string v3, "gms:playlog:service:samplingrules_"

    .line 27
    .line 28
    invoke-direct {v2, v1, v3, v0}, Lysr;-><init>(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object v0, v2, Lysr;->c:Ljava/lang/Object;

    .line 32
    .line 33
    iget-object v1, v2, Lysr;->b:Ljava/lang/Object;

    .line 34
    .line 35
    new-instance v2, Lysr;

    .line 36
    .line 37
    check-cast v1, Ljava/lang/String;

    .line 38
    .line 39
    check-cast v0, Landroid/net/Uri;

    .line 40
    .line 41
    const-string v3, "LogSamplingRulesV2__"

    .line 42
    .line 43
    invoke-direct {v2, v0, v1, v3}, Lysr;-><init>(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    sput-object v2, Llho;->e:Lysr;

    .line 47
    .line 48
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 49
    .line 50
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 51
    .line 52
    .line 53
    sput-object v0, Llho;->a:Lj$/util/concurrent/ConcurrentHashMap;

    .line 54
    .line 55
    const/4 v0, 0x0

    .line 56
    sput-object v0, Llho;->b:Ljava/lang/Boolean;

    .line 57
    .line 58
    sput-object v0, Llho;->c:Ljava/lang/Long;

    .line 59
    .line 60
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Llho;->d:Landroid/content/Context;

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    invoke-static {p1}, Lvde;->f(Landroid/content/Context;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method
