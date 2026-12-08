.class public final Le/e/a/VideoBack;
.super Ljava/lang/Object;
.implements Ljava/lang/reflect/InvocationHandler;

.field private final activity:Landroid/app/Activity;

.method public constructor <init>(Landroid/app/Activity;)V
    .registers 2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Le/e/a/VideoBack;->activity:Landroid/app/Activity;
    return-void
.end method

.method public invoke(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;
    .registers 7
    invoke-virtual {p2}, Ljava/lang/reflect/Method;->getName()Ljava/lang/String;
    move-result-object v0
    const-string v1, "onBackInvoked"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :object_method
    iget-object v1, p0, Le/e/a/VideoBack;->activity:Landroid/app/Activity;
    invoke-virtual {v1}, Landroid/app/Activity;->onBackPressed()V
    const/4 v1, 0x0
    return-object v1

    :object_method
    const-string v1, "hashCode"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :try_equals
    invoke-static {p1}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I
    move-result v1
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    return-object v1

    :try_equals
    const-string v1, "equals"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :description
    const/4 v1, 0x0
    aget-object v2, p3, v1
    if-ne p1, v2, :box
    const/4 v1, 0x1
    :box
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object v1
    return-object v1

    :description
    const-string v1, "nicoid player Back callback"
    return-object v1
.end method
