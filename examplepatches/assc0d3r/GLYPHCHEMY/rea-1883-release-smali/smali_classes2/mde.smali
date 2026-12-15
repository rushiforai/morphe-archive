.class final Lmde;
.super Lktq;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lktq;-><init>([C)V

    .line 3
    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final synthetic c(Landroid/content/Context;Landroid/os/Looper;Llmn;Ljava/lang/Object;Llkr;Llls;)Llje;
    .locals 0

    .line 1
    check-cast p4, Lljc;

    .line 2
    .line 3
    new-instance p0, Lmee;

    .line 4
    .line 5
    move-object p4, p5

    .line 6
    move-object p5, p6

    .line 7
    invoke-direct/range {p0 .. p5}, Lmee;-><init>(Landroid/content/Context;Landroid/os/Looper;Llmn;Llkr;Llls;)V

    .line 8
    .line 9
    .line 10
    return-object p0
.end method
