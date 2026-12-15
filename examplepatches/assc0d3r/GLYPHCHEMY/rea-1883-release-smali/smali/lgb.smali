.class public final Llgb;
.super Llfw;
.source "PG"


# static fields
.field public static final m:Ljava/util/List;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Llgb;->m:Ljava/util/List;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
    .locals 8

    .line 1
    sget-object v4, Llha;->a:Llha;

    .line 2
    .line 3
    new-instance v5, Llhh;

    .line 4
    .line 5
    invoke-direct {v5, p1}, Llhh;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    new-instance v6, Llho;

    .line 9
    .line 10
    invoke-direct {v6, p1}, Llho;-><init>(Landroid/content/Context;)V

    .line 11
    .line 12
    .line 13
    const/4 v7, 0x0

    .line 14
    move-object v0, p0

    .line 15
    move-object v1, p1

    .line 16
    move-object v2, p2

    .line 17
    move-object v3, p3

    .line 18
    invoke-direct/range {v0 .. v7}, Llfw;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Llha;Llgc;Llgx;Llhc;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Llha;Llgc;Llgx;Llhc;)V
    .locals 0

    const/4 p5, 0x0

    const/4 p6, 0x0

    const/4 p3, 0x0

    .line 22
    invoke-direct/range {p0 .. p7}, Llfw;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Llha;Llgc;Llgx;Llhc;)V

    return-void
.end method

.method public static g(Landroid/content/Context;Ljava/lang/String;)Llgb;
    .locals 1

    .line 1
    new-instance v0, Llfv;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Llfv;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Llha;->b:Llha;

    .line 7
    .line 8
    invoke-virtual {v0, p0}, Llfv;->b(Llha;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Llfv;->a()Llgb;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method


# virtual methods
.method public final f(Laayi;)Llga;
    .locals 1

    .line 1
    new-instance v0, Llga;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-direct {v0, p0, p1}, Llga;-><init>(Llgb;Laayi;)V

    .line 6
    .line 7
    .line 8
    return-object v0

    .line 9
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 10
    .line 11
    const-string p1, "null reference"

    .line 12
    .line 13
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    throw p0
.end method
