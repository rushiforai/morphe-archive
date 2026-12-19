package app.mattermost.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.AccessFlags

private const val HELPER = "Lcom/mattermost/networkclient/helpers/TrustManagerHelper;"
private const val WRAPPER = "Lcom/mattermost/networkclient/NetworkClient\$getTrustManager\$1;"
private const val NETWORK = "Lcom/mattermost/networkclient/NetworkClient;"

/**
 * Доверие корню Russian Trusted Root CA (Минцифры России / НУЦ):
 * 1) добавляет в TrustManagerHelper статический метод ручной верификации цепочки;
 * 2) в обёртке доверия (NetworkClient$getTrustManager$1.checkServerTrusted) перед
 *    вызовом emitInvalidCertificateError делает фолбэк: цепочка, верифицированная
 *    встроенным корнем, принимается; фолбэк обёрнут в try/catch (на уровне вызова,
 *    т.к. Morphe-компилятор вырезает .catch внутри addMethod-смазла);
 * 3) generic-клиент (HEAD-проба URL сервера) получает тот же пропатченный SSL-стек;
 * 4) диагностика: логи MM_PATCH_TRUST в logcat.
 */
val trustMintsifryRootPatch = patch(
    name = "Trust Минцифры root CA",
    description = "Ручная верификация цепочек, подписанных корнем Russian Trusted Root CA (Минцифры России / НУЦ).",
    default = true
) {
    compatibleWith(COMPATIBILITY_MATTERMOST_RNBETA, COMPATIBILITY_MATTERMOST_RN)

    execute {
        // --- 1) метод ручной верификации в TrustManagerHelper ---
        // ВАЖНО: без try/catch внутри — Morphe-компилятор их вырезает;
        // исключения перехватываются на месте вызова (см. пункт 2).
        mutableClassDefBy(HELPER).addMethod(
            name = "patch_isTrustedByEmbeddedRoot",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = "Z",
            parameters = listOf("[Ljava/security/cert/X509Certificate;"),
            smali = """
                const-string v0, "X.509"
                invoke-static { v0 }, Ljava/security/cert/CertificateFactory;->getInstance(Ljava/lang/String;)Ljava/security/cert/CertificateFactory;
                move-result-object v0
                const-string v1, "MIIFwjCCA6qgAwIBAgICEAAwDQYJKoZIhvcNAQELBQAwcDELMAkGA1UEBhMCUlUxPzA9BgNVBAoMNlRoZSBNaW5pc3RyeSBvZiBEaWdpdGFsIERldmVsb3BtZW50IGFuZCBDb21tdW5pY2F0aW9uczEgMB4GA1UEAwwXUnVzc2lhbiBUcnVzdGVkIFJvb3QgQ0EwHhcNMjIwMzAxMjEwNDE1WhcNMzIwMjI3MjEwNDE1WjBwMQswCQYDVQQGEwJSVTE/MD0GA1UECgw2VGhlIE1pbmlzdHJ5IG9mIERpZ2l0YWwgRGV2ZWxvcG1lbnQgYW5kIENvbW11bmljYXRpb25zMSAwHgYDVQQDDBdSdXNzaWFuIFRydXN0ZWQgUm9vdCBDQTCCAiIwDQYJKoZIhvcNAQEBBQADggIPADCCAgoCggIBAMfFOZ8pUAL3+r2nqqE0Zp52selXsKGFYoG0GM5bwz1bSFtCt+AZQMhkWQheI3poZAToYJu69pHLKS6QXBiwBC1cvzYmUYKMYZC7jE5YhEU2bSL0mX7NaMxMDmH2/NwuOVRj8OImVa5s1F4Uzn4Kv3PFlDBjjSjXKVY9kmjUBsXQrIHeaqmUIsPIlNWUnimXS0I0abExqkbdrXbXYwCOXhOO2pDUx3ckmJlCMUGacUTnylyQW2VsJIyIGA8V0xzdaeUXg0VZ6ZmNUr5YBer/EAOLPb8NYpsAhJe2mXjMB/J9HNsoFMBFJ0lLOT/+dQvjbdRZoOT8eqJpWnVDU+QL/qEZnz57N88OWM3rabJkRNdU/Z7x5SFIM9FrqtN8xewsiBWBI0K6XFuOBOTD4V08o4TzJ8+Ccq5XlCUW2L48pZNCYuBDfBh7FxkB7qDgGDiaftEkZZfApRg2E+M9G8wkNKTPLDc4wH0FDTijhgxR3Y4PiS1HL2Zhw7bD3CbslmEGgfnnZojNkJtcLeBHBLa52/dSwNU4WWLubaYSiAmA9IUMX1/RpfpxOxd4Ykmhz97oFbUaDJFipIggx5sXePAlkTdWnv+RWBxlJwMQ25oEHmRguNYf4Zr/Rxr9cS93Y+mdXIZaBEE0KS2iLRqaOiWBki9IMQU4phqPOBAaG7A+eP8PAgMBAAGjZjBkMB0GA1UdDgQWBBTh0YHlzlpfBKrS6badZrHF+qwshzAfBgNVHSMEGDAWgBTh0YHlzlpfBKrS6badZrHF+qwshzASBgNVHRMBAf8ECDAGAQH/AgEEMA4GA1UdDwEB/wQEAwIBhjANBgkqhkiG9w0BAQsFAAOCAgEAALIY1wkilt/urfEVM5vKzr6utOeDWCUczmWX/RX4ljpRdgF+5fAIS4vHtmXkqpSCOVeWUrJV9QvZn6L227ZwuE15cWi8DCDal3Ue90WgAJJZMfTshN4OI8cqW9E4EG9wglbEtMnObHlms8F3CHmrw3k6KmUkWGoa+/ENmcVl68u/cMRl1JbW2bM+/3A+SAg2c6iPDlehczKx2oa95QW0SkPPWGuNA/CE8CpyANIhu9XFrj3RQ3EqeRcSAQQod1RNuHpfETLU/A2gMmvn/w/sx7TB3W5BPs6rprOA37tutPq9u6FTZOcG1OqjC/B7yTqgI7rbyvox7DEXoX7rIiEqyNNUguTk/u3SZ4VXE2kmxdmSh3TQvybfbnXV4JbCZVaqiZraqc7oZMnRoWrXRG3ztbnbes/9qhRGI7PqXqeKJBztxRTEVj8ONs1dWN5szTwaPIvhkhO3CO5ErU2rVdUr89wKpNXbBODFKRtgxUT70YpmJ46VVaqdAhOZD9EUUn4YaeLaS8AjSF/h7UkjOibNc4qVDiPP+rkehFWM66PVnP1Msh93tc+taIfCEYVMxjh8zNbFuoc7fzvvrFILLe7ifvEIUqSVIC/AzplM/Jxw7buXFeGP1qVCBEHq391d/9RAfaZ12zkwFsl+IKwE/OZxW8AHa9i1p4GO0YSNuczzEm4="
                const/4 v2, 0x0
                invoke-static { v1, v2 }, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
                move-result-object v1
                new-instance v2, Ljava/io/ByteArrayInputStream;
                invoke-direct { v2, v1 }, Ljava/io/ByteArrayInputStream;-><init>([B)V
                invoke-virtual { v0, v2 }, Ljava/security/cert/CertificateFactory;->generateCertificate(Ljava/io/InputStream;)Ljava/security/cert/Certificate;
                move-result-object v0
                check-cast v0, Ljava/security/cert/X509Certificate;
                const/4 v1, 0x0
                :loop_sig
                array-length v2, p0
                add-int/lit8 v3, v2, -0x1
                if-lt v1, v3, :loop_body
                goto :top_check
                :loop_body
                aget-object v2, p0, v1
                add-int/lit8 v3, v1, 0x1
                aget-object v3, p0, v3
                invoke-virtual { v3 }, Ljava/security/cert/X509Certificate;->getPublicKey()Ljava/security/PublicKey;
                move-result-object v3
                invoke-virtual { v2, v3 }, Ljava/security/cert/X509Certificate;->verify(Ljava/security/PublicKey;)V
                add-int/lit8 v1, v1, 0x1
                goto :loop_sig
                :top_check
                array-length v2, p0
                add-int/lit8 v2, v2, -0x1
                aget-object v2, p0, v2
                invoke-virtual { v0 }, Ljava/security/cert/X509Certificate;->getPublicKey()Ljava/security/PublicKey;
                move-result-object v3
                invoke-virtual { v2, v3 }, Ljava/security/cert/X509Certificate;->verify(Ljava/security/PublicKey;)V
                const/4 v0, 0x1
                return v0
            """
        )

        // --- 2) фолбэк в обёртке доверия: try/catch на месте вызова + диагностика ---
        val checkMethod = mutableClassDefBy(WRAPPER).methods.single { it.name == "checkServerTrusted" }
        val emitIndex = checkMethod.findInstructionIndicesReversed(
            methodCall(
                "$NETWORK->emitInvalidCertificateError\$mattermost_react_native_network_client_release" +
                    "([Ljava/security/cert/X509Certificate;Ljava/security/cert/CertificateException;)V"
            )
        ).first()
        checkMethod.addInstructions(
            emitIndex,
            """
                :try_start_patch
                const-string t1, "MM_PATCH_TRUST"
                const-string t2, "checkServerTrusted rejected; fallback to embedded root"
                invoke-static { t1, t2 }, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
                invoke-static { p1 }, $HELPER->patch_isTrustedByEmbeddedRoot([Ljava/security/cert/X509Certificate;)Z
                move-result t0
                :try_end_patch
                .catch Ljava/lang/Throwable; {:try_start_patch .. :try_end_patch} :skip_trust
                if-eqz t0, :skip_trust
                const-string t1, "MM_PATCH_TRUST"
                const-string t2, "ACCEPTED via embedded Russian Trusted Root CA"
                invoke-static { t1, t2 }, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
                return-void
                :skip_trust
                nop
            """
        )

        // --- 3) generic-клиент (HEAD-проба getServerUrlAfterRedirect) получает
        // пропатченный SSL-стек: без configureSsl() у него остаётся дефолтный
        // платформенный доверенный список, и проба падает с SSLHandshakeException
        // до нашего фолбэка. Индекс 0 = начало метода: там p0 = this (NetworkClient);
        // после iget-object p0, p0, ->builder регистр p0 перезаписан на OkHttpClient$Builder
        // и invoke-direct { p0 } с ним даёт ART VerifyError (проверено на устройстве).
        val genMethod = mutableClassDefBy(NETWORK).methods.single { it.name == "applyGenericClientBuilderConfiguration" }
        genMethod.addInstructions(0, "invoke-direct { p0 }, $NETWORK->configureSsl()V")
    }
}
