.class public final Lhdf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lsbd;


# instance fields
.field public final a:Landroid/content/Context;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhdf;->a:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 2

    .line 1
    new-instance v0, Lsbc;

    .line 2
    .line 3
    new-instance v1, Lhde;

    .line 4
    .line 5
    invoke-direct {v1, p0}, Lhde;-><init>(Lhdf;)V

    .line 6
    .line 7
    .line 8
    const-string p0, "expression_personalization_evaluation_handler"

    .line 9
    .line 10
    invoke-direct {v0, p0, v1}, Lsbc;-><init>(Ljava/lang/String;Lwqz;)V

    .line 11
    .line 12
    .line 13
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "ExpressionLocalComputationResultHandlerModuleProvider$ExpressionLocalComputationResultHandlerModule.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final gc()V
    .locals 0

    .line 1
    const-string p0, "ExpressionLocalComputationResultHandlerModuleProvider$ExpressionLocalComputationResultHandlerModule.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
