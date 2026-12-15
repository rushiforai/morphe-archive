package local.moovit.misc.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import local.moovit.MOOVIT_COMPATIBILITY
import local.moovit.MOOVIT_ORIGINAL_CERT_SHA1
import local.moovit.MOOVIT_PACKAGE_NAME

@Suppress("unused")
val spoofGoogleSearchHeadersPatch = patch(
    name = "Spoof Google search headers",
    description = "Spoofs Moovit's original package and certificate headers for Google location search requests.",
    default = true,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        GoogleApiRequestHeadersMethod.method.addInstructions(
            0,
            """
                invoke-super {p0, p1}, Lb27;->G(Ljava/net/HttpURLConnection;)V

                const-string v0, "X-Android-Package"
                const-string v1, "$MOOVIT_PACKAGE_NAME"
                invoke-virtual {p1, v0, v1}, Ljava/net/URLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

                const-string v0, "X-Android-Cert"
                const-string v1, "$MOOVIT_ORIGINAL_CERT_SHA1"
                invoke-virtual {p1, v0, v1}, Ljava/net/URLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

                iget-boolean v0, p0, Ltr5;->x:Z
                if-nez v0, :skip_api_key

                iget-object v0, p0, Li3c;->a:Landroid/content/Context;
                invoke-static {v0}, Ltr5;->j0(Landroid/content/Context;)Ljava/lang/String;
                move-result-object v1
                if-eqz v1, :skip_api_key

                const-string v0, "X-Goog-Api-Key"
                invoke-virtual {p1, v0, v1}, Ljava/net/URLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

                :skip_api_key
                return-void
            """,
        )
    }
}
