# Mantém os nomes dos métodos: o patch localiza getGmsCoreVendorGroupId e checkGmsCore pelo nome.
# Sem isso o R8 renomeia membros privados e o fingerprint não encontra nada.
-dontobfuscate
-dontoptimize
-keepattributes *
-keep class hoodles.morphe.** {
    *;
}
-keep class app.morphe.** {
    *;
}
