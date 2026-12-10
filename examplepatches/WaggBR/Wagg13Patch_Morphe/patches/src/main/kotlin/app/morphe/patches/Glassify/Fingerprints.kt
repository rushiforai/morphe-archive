package app.morphe.patches.glassify

import app.morphe.patcher.Fingerprint

// Nomes de classe/método são ofuscados (hk4, n3, c, d...). Por isso o encaixe é feito por
// string literal + tipo de retorno + parâmetros, nunca pelo nome ofuscado.
// Sem accessFlags: o Morphe exige igualdade exata e os modificadores variam.

// SecureModel (hk4 na 1.6.1) é o "estado Pro" do app: data class serializada em
// SharedPreferences ("secure_config") com isProUser / isPlaySecure / unlockedExclusiveWidgetIds.
// O toString() é a âncora mais estável: contém "SecureModel(isProUser=".
// Os getters públicos (isProUser, isAppInProMode, isExclusiveWidgetUnlocked) NÃO são
// ofuscados, então o patch os acha pelo nome dentro da classe encontrada aqui.
internal object SecureModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("SecureModel(isProUser="),
)

// Verificação de licença do PairIP (Google Play). É chamada em
// Application.attachBaseContext e em LicenseContentProvider.onCreate; um return-void aqui
// cobre as duas entradas. A classe é da biblioteca PairIP e não é ofuscada.
internal object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

// n3.c(n3, Context): carrega o anúncio intersticial (AdMob). É a única classe do app que
// usa o ID de bloco "ca-app-pub-7045599981384660/8881735059" com retorno V; o lambda cm
// usa a mesma string mas retorna Object, então o tipo de retorno diferencia os dois.
internal object InterstitialLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Landroid/content/Context;"),
    strings = listOf("ca-app-pub-7045599981384660/8881735059"),
)
