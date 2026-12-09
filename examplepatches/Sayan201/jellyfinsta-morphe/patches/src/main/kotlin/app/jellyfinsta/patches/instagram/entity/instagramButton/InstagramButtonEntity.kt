/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.entity.instagramButton

import app.jellyfinsta.patches.instagram.utils.changeFirstString
import app.jellyfinsta.patches.instagram.utils.classNameToExtension
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

val instagramButtonEntity =
    patch(
        description = "Resolves obfuscated IgdsButton style enum",
    ) {
        execute {
            val buttonStyleClass = IgdsButtonSetStyleFingerprint.originalMethod.parameterTypes.first().toString()

            SetStyleExtensionFingerprint.changeFirstString(classNameToExtension(buttonStyleClass))

            SetStyleObjectExtensionFingerprint.method.apply {
                addInstructions(
                    0,
                    """
                    iget-object v0, p0, $EXTENSION_CLASS_DESCRIPTOR->igdsButton:$IGDS_BUTTON_CLASS_DESCRIPTOR
                    check-cast p1, $buttonStyleClass
                    invoke-virtual {v0, p1}, $IGDS_BUTTON_CLASS_DESCRIPTOR->setStyle($buttonStyleClass)V
                    """.trimIndent(),
                )
            }
        }
    }
