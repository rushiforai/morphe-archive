package local.moovit.misc.search

import app.morphe.patcher.Fingerprint

internal object ConfigureLocationSearchProvidersMethod : Fingerprint(
    definingClass = "Lcom/moovit/search/DefaultSearchLocationCallback;",
    name = "d",
    parameters = listOf(
        "Lcom/moovit/search/SearchLocationActivity;",
        "Lenc;",
        "Lw19;",
        "Luo2;",
    ),
    returnType = "V",
)

internal object GoogleApiRequestHeadersMethod : Fingerprint(
    definingClass = "Ltr5;",
    name = "G",
    parameters = listOf("Ljava/net/HttpURLConnection;"),
    returnType = "V",
)
