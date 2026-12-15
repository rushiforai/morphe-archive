.class public final Lcua;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final synthetic a:Lcua;

.field public static final synthetic b:I

.field private static final c:Lacxs;

.field private static final d:Lcuc;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lcua;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcua;->a:Lcua;

    .line 7
    .line 8
    new-instance v0, Lcsk;

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    invoke-direct {v0, v1}, Lcsk;-><init>(I)V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lcua;->c:Lacxs;

    .line 15
    .line 16
    new-instance v0, Lcuc;

    .line 17
    .line 18
    invoke-direct {v0}, Lcuc;-><init>()V

    .line 19
    .line 20
    .line 21
    sput-object v0, Lcua;->d:Lcuc;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/WindowMetrics;F)Lctz;
    .locals 0

    .line 1
    const-string p0, "windowMetrics"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lfhf;->aT()Lcvc;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-interface {p0, p1, p2}, Lcvc;->c(Landroid/view/WindowMetrics;F)Lctz;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final b()Lcub;
    .locals 1

    .line 1
    sget-object p0, Lcua;->c:Lacxs;

    .line 2
    .line 3
    sget-object v0, Lcua;->d:Lcuc;

    .line 4
    .line 5
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
