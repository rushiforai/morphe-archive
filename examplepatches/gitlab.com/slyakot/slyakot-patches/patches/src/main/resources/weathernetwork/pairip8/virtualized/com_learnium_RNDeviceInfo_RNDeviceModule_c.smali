iget-object v0, p0, Lcom/learnium/RNDeviceInfo/RNDeviceModule$c;->a:Lcom/learnium/RNDeviceInfo/RNDeviceModule;
invoke-virtual {v0}, Lcom/learnium/RNDeviceInfo/RNDeviceModule;->isWiredHeadphonesConnectedSync()Z
move-result v1
invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
move-result-object v1
invoke-static {v0}, Lcom/learnium/RNDeviceInfo/RNDeviceModule;->access$400(Lcom/learnium/RNDeviceInfo/RNDeviceModule;)Lcom/facebook/react/bridge/ReactApplicationContext;
move-result-object v2
const-string v3, "RNDeviceInfo_headphoneWiredConnectionDidChange"
invoke-static {v0, v2, v3, v1}, Lcom/learnium/RNDeviceInfo/RNDeviceModule;->j(Lcom/learnium/RNDeviceInfo/RNDeviceModule;Lcom/facebook/react/bridge/ReactContext;Ljava/lang/String;Ljava/lang/Object;)V
return-void
