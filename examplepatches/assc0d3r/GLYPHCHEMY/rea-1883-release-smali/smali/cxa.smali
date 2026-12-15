.class public final Lcxa;
.super Lcjs;
.source "PG"


# static fields
.field public static final c:Lcxa;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lcxa;

    .line 2
    .line 3
    invoke-direct {v0}, Lcxa;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcxa;->c:Lcxa;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    const/4 v0, 0x7

    .line 2
    const/16 v1, 0x8

    .line 3
    .line 4
    invoke-direct {p0, v0, v1}, Lcjs;-><init>(II)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a(Lckz;)V
    .locals 0

    .line 1
    const-string p0, "\n    CREATE INDEX IF NOT EXISTS `index_WorkSpec_period_start_time` ON `workspec`(`period_start_time`)\n    "

    .line 2
    .line 3
    invoke-interface {p1, p0}, Lckz;->g(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
