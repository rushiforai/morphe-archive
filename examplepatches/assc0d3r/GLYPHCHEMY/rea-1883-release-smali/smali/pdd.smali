.class public Lpdd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static final a:Lwze;


# instance fields
.field public final b:Lqhs;

.field private c:Lqia;


# direct methods
.method static constructor <clinit>()V
    .locals 10

    .line 1
    const-string v8, "com.google.android.googlequicksearchbox"

    .line 2
    .line 3
    const-string v9, "Agsa"

    .line 4
    .line 5
    const-string v0, "com.google.android.gm"

    .line 6
    .line 7
    const-string v1, "Gmail"

    .line 8
    .line 9
    const-string v2, "com.google.android.apps.messaging"

    .line 10
    .line 11
    const-string v3, "Messaging"

    .line 12
    .line 13
    const-string v4, "com.google.android.apps.nexuslauncher"

    .line 14
    .line 15
    const-string v5, "Launcher"

    .line 16
    .line 17
    const-string v6, "com.google.android.apps.dynamite"

    .line 18
    .line 19
    const-string v7, "Chat"

    .line 20
    .line 21
    invoke-static/range {v0 .. v9}, Lwze;->o(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lpdd;->a:Lwze;

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Lqhs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpdd;->b:Lqhs;

    .line 5
    .line 6
    return-void
.end method

.method private final c()Lqia;
    .locals 1

    .line 1
    iget-object v0, p0, Lpdd;->c:Lqia;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lpde;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lpde;-><init>(Lpdd;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lpdd;->c:Lqia;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lpdd;->c:Lqia;

    .line 13
    .line 14
    return-object p0
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lpdd;->c()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    invoke-direct {p0}, Lpdd;->c()Lqia;

    .line 2
    .line 3
    .line 4
    sget-object p0, Lpde;->a:[Lqic;

    .line 5
    .line 6
    return-object p0
.end method
