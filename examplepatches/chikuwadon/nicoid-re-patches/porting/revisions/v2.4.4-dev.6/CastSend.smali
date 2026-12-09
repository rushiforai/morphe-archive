# Return whether the SDK accepted the call for submission. The session's
# result callback reports asynchronous delivery failures.
.method public trySend(Ljava/lang/String;Ljava/lang/String;)Z
    .registers 5
    const-string v0, "urn:x-cast:com.sauzask.nicoid"
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :rejected

    :try_start
    iget-object v0, p0, Lapp/nicoid/castmigration/NicoidCastServiceConnection;->session:Lapp/nicoid/castmigration/NicoidCastSession;
    invoke-virtual {v0, p2}, Lapp/nicoid/castmigration/NicoidCastSession;->send(Ljava/lang/String;)Z
    move-result v0
    :try_end
    .catch Ljava/lang/RuntimeException; {:try_start .. :try_end} :send_error

    if-eqz v0, :rejected
    const/4 v0, 0x1
    return v0

    :rejected
    const-string v0, "NicoidCast"
    const-string v1, "Cast command not sent: session or channel unavailable"
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    const/4 v0, 0x0
    return v0

    :send_error
    move-exception v0
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;
    move-result-object v0
    const-string v1, "Cast command failed: "
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    const-string v1, "NicoidCast"
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    const/4 v0, 0x0
    return v0
.end method
