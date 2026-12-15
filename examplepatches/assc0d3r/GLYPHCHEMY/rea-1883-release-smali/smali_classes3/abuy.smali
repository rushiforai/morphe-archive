.class public final Labuy;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Ljava/lang/String;

.field public static final b:Luci;

.field private static final c:Lachp;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lwno;

    .line 2
    .line 3
    new-instance v1, Lvnj;

    .line 4
    .line 5
    const/16 v2, 0x13

    .line 6
    .line 7
    invoke-direct {v1, v2}, Lvnj;-><init>(I)V

    .line 8
    .line 9
    .line 10
    invoke-direct {v0, v1}, Lwno;-><init>(Lwqz;)V

    .line 11
    .line 12
    .line 13
    new-instance v1, Lxev;

    .line 14
    .line 15
    const-string v2, "ANDROID_AUTH"

    .line 16
    .line 17
    invoke-direct {v1, v2}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lwno;->a(Ljava/util/Set;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Lwno;->d()Lachp;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Labuy;->c:Lachp;

    .line 28
    .line 29
    new-instance v1, Luci;

    .line 30
    .line 31
    const-string v2, "com.google.android.gms.auth_account_client"

    .line 32
    .line 33
    invoke-direct {v1, v2, v0}, Luci;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    sput-object v1, Labuy;->b:Luci;

    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    sput-object v0, Labuy;->a:Ljava/lang/String;

    .line 40
    .line 41
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method
