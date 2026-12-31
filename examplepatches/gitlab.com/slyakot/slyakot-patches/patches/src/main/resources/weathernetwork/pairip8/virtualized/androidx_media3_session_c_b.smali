iget-object v0, p0, Landroidx/media3/session/c$b;->a:Landroidx/media3/session/c;
invoke-static {v0}, Landroidx/media3/session/c;->c(Landroidx/media3/session/c;)Ljava/util/concurrent/Executor;
move-result-object v1
new-instance v2, Landroidx/media3/session/d;
invoke-direct {v2, v0}, Landroidx/media3/session/d;-><init>(Landroidx/media3/session/c;)V
invoke-interface {v1, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
return-void
