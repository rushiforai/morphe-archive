package local.moovit.misc.maps

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import local.moovit.MOOVIT_COMPATIBILITY

@Suppress("unused")
val useNutiteqMapsPatch = patch(
    name = "Use Nutiteq maps",
    description = "Forces Moovit to use Nutiteq maps instead of Google Maps.",
    default = true,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        GoogleMapsFactoryIsSupportedMethod.method.returnEarly(false)
    }
}
