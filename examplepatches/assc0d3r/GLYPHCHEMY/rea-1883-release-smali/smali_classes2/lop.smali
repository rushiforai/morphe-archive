.class public final Llop;
.super Lljl;
.source "PG"

# interfaces
.implements Llml;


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
    sput-object v0, Llop;->m:Lktq;

    .line 7
    .line 8
    new-instance v1, Lloo;

    .line 9
    .line 10
    invoke-direct {v1}, Lloo;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Llop;->l:Lktq;

    .line 14
    .line 15
    new-instance v2, Lrig;

    .line 16
    .line 17
    const-string v3, "ClientNotification.API"

    .line 18
    .line 19
    invoke-direct {v2, v3, v1, v0}, Lrig;-><init>(Ljava/lang/String;Lktq;Lktq;)V

    .line 20
    .line 21
    .line 22
    sput-object v2, Llop;->n:Lrig;

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 6

    .line 1
    sget-object v3, Llop;->n:Lrig;

    .line 2
    .line 3
    sget-object v4, Lljd;->a:Lljb;

    .line 4
    .line 5
    sget-object v5, Lljk;->a:Lljk;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    move-object v0, p0

    .line 9
    move-object v1, p1

    .line 10
    invoke-direct/range {v0 .. v5}, Lljl;-><init>(Landroid/content/Context;Landroid/app/Activity;Lrig;Lljd;Lljk;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Llmk;)V
    .locals 5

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
    new-array v2, v1, [Llhz;

    .line 8
    .line 9
    sget-object v3, Llhv;->b:Llhz;

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    aput-object v3, v2, v4

    .line 13
    .line 14
    iput-object v2, v0, Lllz;->b:[Llhz;

    .line 15
    .line 16
    invoke-virtual {v0, v4}, Lllz;->b(Z)V

    .line 17
    .line 18
    .line 19
    new-instance v2, Lloq;

    .line 20
    .line 21
    invoke-direct {v2, p1, v1}, Lloq;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    iput-object v2, v0, Lllz;->a:Lllv;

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
    return-void
.end method
