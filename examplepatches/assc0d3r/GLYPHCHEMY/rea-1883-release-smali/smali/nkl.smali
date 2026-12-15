.class public final Lnkl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lrfe;


# instance fields
.field public final b:Lnkh;

.field public c:Lnkj;

.field public final d:Landroid/content/Context;

.field public final e:Lsqe;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Lmsb;->h:Lomh;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-static {v0, v1}, Lrfe;->e(Lomh;I)Lrfe;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lnkl;->a:Lrfe;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsqe;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnkl;->d:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lnkl;->e:Lsqe;

    .line 7
    .line 8
    new-instance v0, Lnkh;

    .line 9
    .line 10
    new-instance v1, Lnki;

    .line 11
    .line 12
    invoke-direct {v1, p2, p1}, Lnki;-><init>(Lsqe;Landroid/content/Context;)V

    .line 13
    .line 14
    .line 15
    invoke-direct {v0, p1, v1}, Lnkh;-><init>(Landroid/content/Context;Lnki;)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lnkl;->b:Lnkh;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a(Lmsa;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Lpjh;->bi(Lmsa;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lnkl;->c:Lnkj;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
