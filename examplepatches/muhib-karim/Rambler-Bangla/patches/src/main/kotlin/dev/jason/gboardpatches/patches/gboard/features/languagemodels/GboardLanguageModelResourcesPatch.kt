package dev.jason.gboardpatches.patches.gboard.features.languagemodels

import app.morphe.patcher.patch.resourcePatch
import com.google.gson.Gson
import dev.jason.gboardpatches.patches.gboard.features.languagemodels.GboardLanguageModelTargets as T
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal fun languageModelRuntimeBindings(): Map<String, String> = mapOf(
    "flag_name_field" to GboardVersionBindings.flagNameField.reference,
    "language_models_baked_getter" to T.languageModelsBakedGetter.reference, "language_models_hmm_enroll" to T.languageModelsHmmEnroll.reference,
    "language_models_hmm_pack" to T.languageModelsHmmPack.reference, "language_models_hmm_provider" to T.languageModelsHmmProvider.reference,
    "language_models_hmm_version" to T.languageModelsHmmVersion.reference, "language_models_decoder_load" to T.languageModelsDecoderLoad.reference,
    "language_models_decoder_unload" to T.languageModelsDecoderUnload.reference, "language_models_decoder_add_engine" to T.languageModelsDecoderAddEngine.reference,
    "language_models_decoder_remove_engine" to T.languageModelsDecoderRemoveEngine.reference, "language_models_decoder_reset" to T.languageModelsDecoderReset.reference,
    "language_models_decoder_dump" to T.languageModelsDecoderDump.reference, "language_models_descriptor" to T.languageModelsDescriptor.reference,
    "language_models_model_type" to T.languageModelsModelType.reference, "language_models_model_language" to T.languageModelsModelLanguage.reference,
    "language_models_model_country" to T.languageModelsModelCountry.reference, "language_models_model_file" to T.languageModelsModelFile.reference,
    "language_models_model_version" to T.languageModelsModelVersion.reference, "language_models_engine_type" to T.languageModelsEngineType.reference,
    "language_models_engine_models" to T.languageModelsEngineModels.reference, "language_models_engine_model_file" to T.languageModelsEngineModelFile.reference,
    "language_models_engine_model_version" to T.languageModelsEngineModelVersion.reference, "language_models_nwp_open" to T.languageModelsNwpOpen.reference,
    "language_models_nwp_manager_factory" to T.languageModelsNwpManagerFactory.reference, "language_models_pack_metadata" to T.languageModelsPackMetadata.reference,
    "language_models_pack_parent" to T.languageModelsPackParent.reference, "language_models_parent_version" to T.languageModelsParentVersion.reference,
)

internal val gboardLanguageModelResourcesPatch = resourcePatch(description = "Copy dictionary catalogs and reviewed runtime member identities.") {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        listOf("delight-versions.json", "hmm-versions.json").forEach { name ->
            val bytes = object {}.javaClass.classLoader.getResourceAsStream("language-models/$name")?.use { it.readBytes() } ?: error("Missing dictionary catalog: $name")
            this["assets/language-models/$name", false].apply { parentFile.mkdirs(); writeBytes(bytes) }
        }
        this["assets/language-models/target-bindings.json", false].apply { parentFile.mkdirs(); writeText(Gson().toJson(languageModelRuntimeBindings()), Charsets.UTF_8) }
    }
}
