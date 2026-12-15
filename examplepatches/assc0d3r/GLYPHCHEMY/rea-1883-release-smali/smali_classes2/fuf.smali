.class public final Lfuf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;


# instance fields
.field public final b:Lwsj;

.field public final c:Lrfe;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "pix_package_name_allowlist"

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lfuf;->a:Lomh;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lfue;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, p1, v1}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, p0, Lfuf;->b:Lwsj;

    .line 15
    .line 16
    sget-object p1, Lfuf;->a:Lomh;

    .line 17
    .line 18
    const/4 v0, 0x2

    .line 19
    invoke-static {p1, v0}, Lrfe;->e(Lomh;I)Lrfe;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iput-object p1, p0, Lfuf;->c:Lrfe;

    .line 24
    .line 25
    return-void
.end method
