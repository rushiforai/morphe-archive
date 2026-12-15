.class public final Llov;
.super Lljl;
.source "PG"

# interfaces
.implements Lloe;


# static fields
.field public static final synthetic a:I

.field private static final l:Lktq;

.field private static final m:Lktq;

.field private static final n:Lrig;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lktq;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Llov;->m:Lktq;

    .line 7
    .line 8
    new-instance v1, Llou;

    .line 9
    .line 10
    invoke-direct {v1}, Llou;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Llov;->l:Lktq;

    .line 14
    .line 15
    new-instance v2, Lrig;

    .line 16
    .line 17
    const-string v3, "ClientTelemetry.API"

    .line 18
    .line 19
    invoke-direct {v2, v3, v1, v0}, Lrig;-><init>(Ljava/lang/String;Lktq;Lktq;)V

    .line 20
    .line 21
    .line 22
    sput-object v2, Llov;->n:Lrig;

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Llof;)V
    .locals 6

    .line 1
    sget-object v3, Llov;->n:Lrig;

    .line 2
    .line 3
    sget-object v5, Lljk;->a:Lljk;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    move-object v0, p0

    .line 7
    move-object v1, p1

    .line 8
    move-object v4, p2

    .line 9
    invoke-direct/range {v0 .. v5}, Lljl;-><init>(Landroid/content/Context;Landroid/app/Activity;Lrig;Lljd;Lljk;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Llod;)Lmgt;
    .locals 4

    .line 1
    new-instance v0, Lllz;

    .line 2
    .line 3
    invoke-direct {v0}, Lllz;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    new-array v1, v1, [Llhz;

    .line 8
    .line 9
    sget-object v2, Llhv;->a:Llhz;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    aput-object v2, v1, v3

    .line 13
    .line 14
    iput-object v1, v0, Lllz;->b:[Llhz;

    .line 15
    .line 16
    invoke-virtual {v0, v3}, Lllz;->b(Z)V

    .line 17
    .line 18
    .line 19
    new-instance v1, Llot;

    .line 20
    .line 21
    invoke-direct {v1, p1}, Llot;-><init>(Llod;)V

    .line 22
    .line 23
    .line 24
    iput-object v1, v0, Lllz;->a:Lllv;

    .line 25
    .line 26
    invoke-virtual {v0}, Lllz;->a()Llma;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    const/4 v0, 0x2

    .line 31
    invoke-super {p0, v0, p1}, Lljl;->i(ILlma;)Lmgt;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method
