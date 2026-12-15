package local.moovit.misc.maps

import app.morphe.patcher.Fingerprint

internal object GoogleMapsFactoryIsSupportedMethod : Fingerprint(
    definingClass = "Lcom/moovit/map/google/GoogleMapsFactory;",
    name = "isSupported",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z",
)

internal object SuggestedRoutesSearchCallbackMethod : Fingerprint(
    definingClass = "Lcom/moovit/app/suggestedroutes/SuggestedRoutesDelegationSearchLocationCallback;",
    name = "K0",
    parameters = listOf(
        "Lcom/moovit/search/SearchLocationActivity;",
        "Ljava/lang/String;",
        "Lcom/moovit/transit/LocationDescriptor;",
        "Lcom/moovit/search/SearchAction;",
    ),
    returnType = "V",
)
