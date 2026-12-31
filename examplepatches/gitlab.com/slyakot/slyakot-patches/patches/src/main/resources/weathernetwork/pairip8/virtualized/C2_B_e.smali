iget-object v0, p0, LC2/B$e;->a:LC2/B;
invoke-static {v0}, LC2/B;->b(LC2/B;)Ljava/util/concurrent/Executor;
move-result-object v0
new-instance v1, LC2/D;
invoke-direct {v1, p0, p1}, LC2/D;-><init>(LC2/B$e;Landroid/content/Context;)V
invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
return-void
