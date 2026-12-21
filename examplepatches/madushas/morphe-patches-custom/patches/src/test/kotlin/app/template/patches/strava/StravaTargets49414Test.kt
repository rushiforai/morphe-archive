package app.template.patches.strava

import app.template.patches.strava.shared.StravaMethodSpec
import app.template.patches.strava.shared.StravaTargets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The 494.14 anchor catalogue.
 *
 * Strava renames every obfuscated class in each release, so each target list
 * carries one spec per supported version and the resolver picks the single
 * class that exists in the APK under patch. These tests pin the 494.14
 * entries and the list invariants (exactly one spec per class type, no empty
 * parameter shapes) so an anchor cannot silently drop out of a release.
 */
class StravaTargets49414Test {
    /** Every spec list must carry at most one identical spec. */
    private fun assertOneSpecPerClassType(label: String, specs: List<StravaMethodSpec>) {
        val duplicates = specs
            .groupBy { spec ->
                listOf(spec.classType, spec.name, spec.returnType) + spec.parameterTypes
            }
            .filter { it.value.size > 1 }
            .keys
        assertTrue(
            "$label lists more than one identical spec for $duplicates",
            duplicates.isEmpty(),
        )
    }

    private fun assertCarries(
        label: String,
        specs: List<StravaMethodSpec>,
        classType: String,
        name: String,
        returnType: String,
        parameterTypes: List<String>,
    ) {
        val spec = specs.singleOrNull {
            it.classType == classType && it.parameterTypes == parameterTypes
        }
        assertTrue("$label has no spec for $classType with $parameterTypes", spec != null)
        spec!!
        assertEquals("$label ($classType) name", name, spec.name)
        assertEquals("$label ($classType) return type", returnType, spec.returnType)
        assertEquals(
            "$label ($classType) parameters",
            parameterTypes,
            spec.parameterTypes,
        )
        assertOneSpecPerClassType(label, specs)
    }

    @Test
    fun `dispatcher carries the 494-14 spec`() {
        assertCarries(
            label = "dispatcher",
            specs = StravaTargets.dispatcher,
            classType = "Lduu;",
            name = "a",
            returnType = "Lcom/strava/modularframework/data/Module;",
            parameterTypes = listOf("Lcom/strava/modularframework/data/GenericLayoutModule;"),
        )
    }

    @Test
    fun `upsell sheet carries the 494-14 spec`() {
        assertCarries(
            label = "upsellSheet",
            specs = StravaTargets.upsellSheet,
            classType = "Lla5;",
            name = "a",
            returnType = "V",
            parameterTypes = listOf(
                "Landroidx/fragment/app/FragmentManager;",
                "Lcom/strava/subscriptions/data/models/SubscriptionsUpsellLocation;",
            ),
        )
    }

    @Test
    fun `viewHolder bindView carries the 494-14 spec`() {
        assertCarries(
            label = "viewHolder",
            specs = StravaTargets.viewHolder,
            classType = "Lzsu;",
            name = "bindView",
            returnType = "V",
            parameterTypes = listOf(
                "Lcom/strava/modularframework/data/Module;",
                "Lbvg;",
            ),
        )
    }

    @Test
    fun `settings renderer carries the 494-14 spec`() {
        assertCarries(
            label = "settingsRenderer",
            specs = StravaTargets.settingsRenderer,
            classType = "Lbu50;",
            name = "e",
            returnType = "V",
            parameterTypes = listOf(
                "Lkotlin/jvm/functions/Function0;",
                "Lcom/strava/settings/view/settings/c\$b\$a;",
                "Ldou;",
                "Landroidx/compose/runtime/a;",
                "I",
            ),
        )
    }

    @Test
    fun `settings header carries the 494-14 spec`() {
        assertCarries(
            label = "settingsHeader",
            specs = StravaTargets.settingsHeader,
            classType = "Lbu50;",
            name = "i",
            returnType = "V",
            parameterTypes = listOf(
                "I",
                "Ldou;",
                "Landroidx/compose/runtime/a;",
                "Ljava/lang/String;",
            ),
        )
    }

    @Test
    fun `settings caller carries the 494-14 spec`() {
        assertCarries(
            label = "settingsCaller",
            specs = StravaTargets.settingsCaller,
            classType = "Lgt50;",
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameterTypes = listOf(
                "Ljava/lang/Object;",
                "Ljava/lang/Object;",
                "Ljava/lang/Object;",
            ),
        )
    }

    @Test
    fun `predictions renderer carries the 494-14 spec`() {
        assertCarries(
            label = "predictionsRenderer",
            specs = StravaTargets.predictionsRenderer,
            classType = "Lse90;",
            name = "c",
            returnType = "V",
            parameterTypes = listOf("Ldou;", "Landroidx/compose/runtime/a;", "I"),
        )
    }

    @Test
    fun `telemetry dao carries the 494-14 spec`() {
        assertCarries(
            label = "telemetryDao",
            specs = StravaTargets.telemetryDao,
            classType = "Lhc1;",
            name = "c",
            returnType = "V",
            parameterTypes = listOf("Lyc1;"),
        )
    }

    @Test
    fun `snowplow emitter accept carries the 494-14 spec`() {
        assertCarries(
            label = "snowplowEmitterAccept",
            specs = StravaTargets.snowplowEmitterAccept,
            classType = "Lbpf;",
            name = "a",
            returnType = "V",
            parameterTypes = listOf("Lerv;"),
        )
    }

    @Test
    fun `feature switch read carries the 494-14 spec`() {
        assertCarries(
            label = "featureSwitchRead",
            specs = StravaTargets.featureSwitchRead,
            classType = "Ljoh;",
            name = "d",
            returnType = "Z",
            parameterTypes = listOf("Lgoh;"),
        )
    }

    @Test
    fun `race repository carries the 494-14 spec`() {
        assertCarries(
            label = "raceRepository",
            specs = StravaTargets.raceRepository,
            classType = "Lcom/strava/performancepredictions/data/RaceBannerRepositoryImpl;",
            name = "getSuggestedRaces",
            returnType = "Ljava/lang/Object;",
            parameterTypes = listOf("Lz5c;"),
        )
    }

    @Test
    fun `logger field classes carry the 494-14 spec`() {
        assertTrue(
            "loggerFieldClasses lost the 494.14 class",
            StravaTargets.loggerFieldClasses.contains("Lltu;"),
        )
    }

    @Test
    fun `coroutine marker classes carry the 494-14 spec`() {
        assertTrue(
            "coroutineMarkerClasses lost the 494.14 class",
            StravaTargets.coroutineMarkerClasses.contains("Lqbc;"),
        )
    }

    @Test
    fun `older versions stay supported`() {
        val expected = mapOf(
            "dispatcher" to listOf("Lhts;", "Lq0u;"),
            "upsellSheet" to listOf("Lww4;", "Lh95;"),
            "viewHolder" to listOf("Ldss;", "Lmzt;"),
            "settingsRenderer" to listOf("Lpr5;", "Lm46;"),
            "settingsCaller" to listOf("Lb130;", "Lki40;"),
            "settingsHeader" to listOf("Le130;", "Loi40;"),
            "predictionsRenderer" to listOf("Lfg60;", "Lw080;"),
            "telemetryDao" to listOf("Lwy0;", "Lxa1;"),
            "snowplowEmitterAccept" to listOf("Lzwe;", "Lwff;"),
        )
        val actual = mapOf(
            "dispatcher" to StravaTargets.dispatcher,
            "upsellSheet" to StravaTargets.upsellSheet,
            "viewHolder" to StravaTargets.viewHolder,
            "settingsRenderer" to StravaTargets.settingsRenderer,
            "settingsCaller" to StravaTargets.settingsCaller,
            "settingsHeader" to StravaTargets.settingsHeader,
            "predictionsRenderer" to StravaTargets.predictionsRenderer,
            "telemetryDao" to StravaTargets.telemetryDao,
            "snowplowEmitterAccept" to StravaTargets.snowplowEmitterAccept,
        )

        expected.forEach { (label, classTypes) ->
            assertOneSpecPerClassType(label, actual.getValue(label))
            classTypes.forEach { classType ->
                assertTrue(
                    "$label lost the older class $classType",
                    actual.getValue(label).any { it.classType == classType },
                )
            }
        }
    }
}