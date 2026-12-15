package local.moovit.misc.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import local.moovit.MOOVIT_COMPATIBILITY

@Suppress("unused")
val useMoovitLocationSearchPatch = patch(
    name = "Use Moovit location search",
    description = "Forces location search to use Moovit's server search instead of Google Places.",
    default = false,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        ConfigureLocationSearchProvidersMethod.method.addInstructions(
            0,
            """
                new-instance v0, Lbs5;
                const/4 v1, 0x0
                invoke-direct {v0, p0, v1}, Lbs5;-><init>(Lcom/moovit/search/SearchLocationActivity;Luo2;)V
                invoke-virtual {p1, v0}, Lenc;->d(Lwmc;)V
                return-void
            """,
        )
    }
}
