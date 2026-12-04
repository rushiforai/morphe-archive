.class public final Lhaodh/NativeDbCallback;
.super Lsth;
.implements Lgu7;

.field private final operation:Ljava/lang/Object;

.method public constructor <init>(Ljava/lang/Object;)V
    .locals 2
    const/4 v0, 0x2
    const/4 v1, 0x0
    invoke-direct {p0, v0, v1}, Lsth;-><init>(ILkotlin/coroutines/Continuation;)V
    iput-object p1, p0, Lhaodh/NativeDbCallback;->operation:Ljava/lang/Object;
    return-void
.end method

.method public invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1
    iget-object v0, p0, Lhaodh/NativeDbCallback;->operation:Ljava/lang/Object;
    invoke-static {v0, p1}, Lhaodh/NativeAiStorage;->performOperation(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    return-object v0
.end method

.method public invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1
    iget-object v0, p0, Lhaodh/NativeDbCallback;->operation:Ljava/lang/Object;
    invoke-static {v0, p1}, Lhaodh/NativeAiStorage;->performOperation(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    return-object v0
.end method
