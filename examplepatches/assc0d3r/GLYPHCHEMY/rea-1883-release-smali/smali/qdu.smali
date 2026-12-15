.class public final Lqdu;
.super Lqdm;
.source "PG"


# direct methods
.method public constructor <init>([I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lqdm;-><init>(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final synthetic a(Landroid/content/Context;Ljava/lang/String;Lwsg;)Ljava/lang/Object;
    .locals 0

    .line 1
    const-string p0, "attrValue"

    .line 2
    .line 3
    invoke-static {p2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1, p2, p3}, Lslx;->q(Landroid/content/Context;Ljava/lang/String;Lwsg;)[I

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final b(Landroid/content/Context;Landroid/util/AttributeSet;ILjava/lang/String;Lwsg;)V
    .locals 0

    .line 1
    const-string p4, "attrs"

    .line 2
    .line 3
    invoke-static {p2, p4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1, p2, p3, p5}, Lslx;->p(Landroid/content/Context;Landroid/util/AttributeSet;ILwsg;)[I

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const-string p2, "getResourceIdArrayAttribute(...)"

    .line 11
    .line 12
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lqdu;->a:Ljava/lang/Object;

    .line 16
    .line 17
    return-void
.end method
