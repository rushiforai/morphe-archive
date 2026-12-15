package local.moovit.misc.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.cloneMutable
import local.moovit.MOOVIT_COMPATIBILITY
import local.moovit.asSequence
import local.moovit.getNode
import org.w3c.dom.Element

private const val NEW_TRIP_PLAN_ACTIVITY = "com.moovit.feature.tripplan.TripPlanActivity"
private const val LEGACY_TRIP_PLAN_ACTIVITY = "com.moovit.app.suggestedroutes.SuggestRoutesActivity"

private val legacyTripPlannerSearchCallbackPatch = patch {
    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        val callback = SuggestedRoutesSearchCallbackMethod.match()
        val callbackMethod = callback.method
        val legacyCallbackMethod = callbackMethod.cloneMutable(additionalRegisters = 9)
        callback.classDef.methods.apply {
            remove(callbackMethod)
            add(legacyCallbackMethod)
        }

        legacyCallbackMethod.addInstructions(
            0,
            """
                move-object/from16 v9, p0
                move-object/from16 v10, p1
                move-object/from16 v11, p2
                move-object/from16 v12, p3
                move-object/from16 v13, p4
                sget-object v0, Lcom/moovit/search/SearchAction;->DEFAULT:Lcom/moovit/search/SearchAction;
                invoke-virtual {v0, v13}, Lcom/moovit/search/SearchAction;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :default_action
                invoke-super {v9, v10, v11, v12, v13}, Lcom/moovit/app/search/AppSearchLocationCallback;->K0(Lcom/moovit/search/SearchLocationActivity;Ljava/lang/String;Lcom/moovit/transit/LocationDescriptor;Lcom/moovit/search/SearchAction;)V
                return-void
                :default_action
                const/4 v0, 0x0
                new-instance v1, Lcom/moovit/suggestedroutes/TripPlanParams;
                move-object v2, v0
                move-object v3, v12
                move-object v4, v0
                move-object v5, v0
                move-object v6, v0
                move-object v7, v0
                move-object v8, v0
                invoke-direct/range {v1 .. v8}, Lcom/moovit/suggestedroutes/TripPlanParams;-><init>(Lcom/moovit/transit/LocationDescriptor;Lcom/moovit/transit/LocationDescriptor;Lcom/moovit/tripplanner/TripPlannerRouteSequence;Lcom/moovit/tripplanner/TripPlannerTime;Lcom/moovit/tripplanner/TripPlannerRouteType;Ljava/util/HashSet;Ljava/util/ArrayList;)V
                move-object v8, v1
                new-instance v2, Landroid/content/Intent;
                const-class v3, Lcom/moovit/app/suggestedroutes/SuggestRoutesActivity;
                invoke-direct {v2, v10, v3}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
                const-string v1, "extra_trip_plan_params"
                invoke-virtual {v2, v1, v8}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;
                const-string v1, "extra_auto_search"
                const-string v3, "favorite_locations"
                invoke-virtual {v3, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v3
                if-nez v3, :set_auto_search
                const-string v3, "recent_locations"
                invoke-virtual {v3, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v3
                :set_auto_search
                invoke-virtual {v2, v1, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;
                invoke-virtual {v10, v2}, Lcom/moovit/search/SearchLocationActivity;->startActivity(Landroid/content/Intent;)V
                invoke-virtual {v10}, Lcom/moovit/search/SearchLocationActivity;->finish()V
                return-void
            """,
        )
    }
}

@Suppress("unused")
val useLegacyTripPlannerPatch = patch(
    name = "Use legacy trip planner",
    description = "Routes Moovit's new trip planner activity to the legacy Fragment-based trip planner.",
    default = true,
) {
    dependsOn(legacyTripPlannerSearchCallbackPatch)

    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getNode("application") as Element
            val tripPlanActivity = document.getElementsByTagName("activity").asSequence()
                .map { it as Element }
                .firstOrNull { it.getAttribute("android:name") == NEW_TRIP_PLAN_ACTIVITY }
                ?: throw PatchException("Could not find $NEW_TRIP_PLAN_ACTIVITY in AndroidManifest.xml")

            val legacyActivity = document.getElementsByTagName("activity").asSequence()
                .map { it as Element }
                .firstOrNull { it.getAttribute("android:name") == LEGACY_TRIP_PLAN_ACTIVITY }
                ?: throw PatchException("Could not find $LEGACY_TRIP_PLAN_ACTIVITY in AndroidManifest.xml")

            legacyActivity.setAttribute("android:exported", "false")

            val alias = document.createElement("activity-alias").apply {
                setAttribute("android:name", NEW_TRIP_PLAN_ACTIVITY)
                setAttribute("android:targetActivity", LEGACY_TRIP_PLAN_ACTIVITY)
                setAttribute("android:enabled", "true")
                setAttribute("android:exported", tripPlanActivity.getAttribute("android:exported").ifBlank { "true" })

                while (tripPlanActivity.hasChildNodes()) {
                    appendChild(tripPlanActivity.firstChild)
                }
            }

            application.replaceChild(alias, tripPlanActivity)
        }
    }
}
