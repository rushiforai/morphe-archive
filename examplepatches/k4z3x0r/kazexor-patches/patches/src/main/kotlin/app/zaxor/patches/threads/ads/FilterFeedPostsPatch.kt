/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.ads

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.threads.comments.LINK_PREVIEW
import app.zaxor.patches.threads.comments.captionRead
import app.zaxor.patches.threads.comments.linkRead
import app.zaxor.patches.threads.comments.mediaTextGetter
import app.zaxor.patches.threads.comments.previewUrlGetter
import app.zaxor.patches.threads.comments.textBodyGetter
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.extension.writeStub
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.misc.sharelinks.PostAuthorFingerprint
import app.zaxor.patches.threads.misc.sharelinks.USER
import app.zaxor.patches.threads.misc.sharelinks.UsernameFingerprint
import app.zaxor.patches.threads.util.getReference
import app.zaxor.patches.threads.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Filter feed posts"
private const val FILTER_CLASS = "$EXTENSION_PACKAGE/feed/FeedPostFilter;"
private const val STRING = "Ljava/lang/String;"
private const val BOOLEAN_OBJ = "Ljava/lang/Boolean;"

@Suppress("unused")
val filterFeedPostsPatch = bytecodePatch(
    name = PATCH,
    description = "Filters feed posts locally by custom keywords, #hashtags, @usernames, /regex/, reposts, quote posts, " +
        "external links, AI-labeled content, ghost posts, or verified accounts. All switches start off in Threads X0R settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("filterFeedPosts")

        // Reuse proven Media text/caption/link/user resolvers from FilterComments & SanitizeSharingLinks
        val mediaText = mediaTextGetter()
        val textBody = textBodyGetter(mediaText.returnType)
        val caption = captionRead()
        val link = linkRead()
        val previewUrl = previewUrlGetter()
        val authorGetter = PostAuthorFingerprint.method
        val usernameGetter = UsernameFingerprint.method

        // Pando hash-resolved getters on Media, text_post_app_info, share_info, and User
        val genAiGetter = findMediaMethodWithHash("gen_ai_detection_method")
        val genAiType = classDefBy(genAiGetter.returnType)
        val genAiInvoke = if (AccessFlags.INTERFACE.isSet(genAiType.accessFlags)) "invoke-interface" else "invoke-virtual"
        val genAiStringCandidates = genAiType.methods
            .filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == STRING && it.name != "getTypeName" && it.name != "toString" }
            .ifEmpty {
                allTypesInHierarchy(genAiType)
                    .flatMap { it.methods }
                    .filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == STRING && it.name != "getTypeName" && it.name != "toString" }
            }
            .distinctBy { it.name }
        val genAiStringGetter = genAiStringCandidates
            .singleOrPatchException("$PATCH: GenAI detection_method String getter on ${genAiType.type}")

        val textPostInfoGetter = link.info
        val textPostInfoType = classDefBy(textPostInfoGetter.returnType)
        val textPostInfoInvoke = link.invoke
        val textPostPandoImpl = findPandoImpl(textPostInfoType)

        val isGhostGetter = findInterfaceMethodByPandoHash(textPostInfoType, textPostPandoImpl, "is_ghost_post", BOOLEAN_OBJ)
        val shareInfoGetter = findInterfaceMethodByPandoHash(textPostInfoType, textPostPandoImpl, "share_info", null)
        val shareInfoType = classDefBy(shareInfoGetter.returnType)
        val shareInfoInvoke = if (AccessFlags.INTERFACE.isSet(shareInfoType.accessFlags)) "invoke-interface" else "invoke-virtual"
        val shareInfoPandoImpl = findPandoImpl(shareInfoType)

        val repostedGetter = findShareMediaGetter(shareInfoType, shareInfoPandoImpl, "reposted_post")
        val quotedGetter = findShareMediaGetter(shareInfoType, shareInfoPandoImpl, "quoted_post")
        val quotedAttachGetter = findShareMediaGetter(shareInfoType, shareInfoPandoImpl, "quoted_attachment_post")

        val isVerifiedGetter = classDefBy(USER).methods.filter { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.isEmpty() &&
                m.returnType == BOOLEAN_OBJ &&
                m.hasNarrowLiteral("is_verified".hashCode())
        }.singleOrPatchException("$PATCH: User.is_verified getter in $USER")

        writeStub(
            FILTER_CLASS, "mediaText", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :nothing
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${mediaText.name}()${mediaText.returnType}
                move-result-object v0
                if-eqz v0, :nothing
                invoke-interface { v0 }, ${mediaText.returnType}->${textBody.name}()$STRING
                move-result-object v0
                return-object v0
                :nothing
                const/4 v0, 0x0
                return-object v0
            """,
        )

        writeStub(
            FILTER_CLASS, "mediaCaption", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :nothing
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${caption.getter.name}()${caption.getter.returnType}
                move-result-object v0
                if-eqz v0, :nothing
                invoke-interface { v0 }, ${caption.getter.returnType}->${caption.text}()$STRING
                move-result-object v0
                return-object v0
                :nothing
                const/4 v0, 0x0
                return-object v0
            """,
        )

        writeStub(
            FILTER_CLASS, "mediaLink", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :nothing
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${link.info.name}()${link.info.returnType}
                move-result-object v0
                if-eqz v0, :nothing
                ${link.invoke} { v0 }, ${link.info.returnType}->${link.preview.name}()$LINK_PREVIEW
                move-result-object v0
                if-eqz v0, :nothing
                invoke-interface { v0 }, $LINK_PREVIEW->${previewUrl.name}()$STRING
                move-result-object v0
                return-object v0
                :nothing
                const/4 v0, 0x0
                return-object v0
            """,
        )

        writeStub(
            FILTER_CLASS, "mediaUsername", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :nothing
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${authorGetter.name}()$USER
                move-result-object v0
                if-eqz v0, :nothing
                invoke-virtual { v0 }, $USER->${usernameGetter.name}()$STRING
                move-result-object v0
                return-object v0
                :nothing
                const/4 v0, 0x0
                return-object v0
            """,
        )

        writeStub(
            FILTER_CLASS, "mediaGenAiMethod", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :nothing
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${genAiGetter.name}()${genAiGetter.returnType}
                move-result-object v0
                if-eqz v0, :nothing
                $genAiInvoke { v0 }, ${genAiType.type}->${genAiStringGetter.name}()$STRING
                move-result-object v0
                return-object v0
                :nothing
                const/4 v0, 0x0
                return-object v0
            """,
        )

        writeStub(
            FILTER_CLASS, "isGhostPost", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :no
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${textPostInfoGetter.name}()${textPostInfoGetter.returnType}
                move-result-object v0
                if-eqz v0, :no
                $textPostInfoInvoke { v0 }, ${textPostInfoType.type}->${isGhostGetter.name}()$BOOLEAN_OBJ
                move-result-object v0
                if-eqz v0, :no
                invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                return v0
                :no
                const/4 v0, 0x0
                return v0
            """,
        )

        writeStub(
            FILTER_CLASS, "isRepost", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :no
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${textPostInfoGetter.name}()${textPostInfoGetter.returnType}
                move-result-object v0
                if-eqz v0, :no
                $textPostInfoInvoke { v0 }, ${textPostInfoType.type}->${shareInfoGetter.name}()${shareInfoType.type}
                move-result-object v0
                if-eqz v0, :no
                $shareInfoInvoke { v0 }, ${shareInfoType.type}->${repostedGetter.name}()$MEDIA
                move-result-object v0
                if-eqz v0, :no
                const/4 v0, 0x1
                return v0
                :no
                const/4 v0, 0x0
                return v0
            """,
        )

        writeStub(
            FILTER_CLASS, "isQuotePost", 3,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :no
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${textPostInfoGetter.name}()${textPostInfoGetter.returnType}
                move-result-object v0
                if-eqz v0, :no
                $textPostInfoInvoke { v0 }, ${textPostInfoType.type}->${shareInfoGetter.name}()${shareInfoType.type}
                move-result-object v0
                if-eqz v0, :no
                $shareInfoInvoke { v0 }, ${shareInfoType.type}->${quotedGetter.name}()$MEDIA
                move-result-object v1
                if-eqz v1, :check_attach
                const/4 v1, 0x1
                return v1
                :check_attach
                $shareInfoInvoke { v0 }, ${shareInfoType.type}->${quotedAttachGetter.name}()$MEDIA
                move-result-object v1
                if-eqz v1, :no
                const/4 v1, 0x1
                return v1
                :no
                const/4 v0, 0x0
                return v0
            """,
        )

        writeStub(
            FILTER_CLASS, "isAuthorVerified", 2,
            """
                instance-of v0, p0, $MEDIA
                if-eqz v0, :no
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, $MEDIA->${authorGetter.name}()$USER
                move-result-object v0
                if-eqz v0, :no
                invoke-virtual { v0 }, $USER->${isVerifiedGetter.name}()$BOOLEAN_OBJ
                move-result-object v0
                if-eqz v0, :no
                invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                return v0
                :no
                const/4 v0, 0x0
                return v0
            """,
        )

        enableStatus("filterFeedPosts")
    }
}

private fun Method.hasNarrowLiteral(value: Int): Boolean =
    implementation?.instructions?.any {
        (it as? NarrowLiteralInstruction)?.narrowLiteral == value
    } == true

private fun ClassDef.callsPandoTreeJni(): Boolean =
    methods.any { m ->
        m.implementation?.instructions?.any {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                it.getReference<MethodReference>()?.definingClass == "Lcom/facebook/pando/TreeJNI;"
        } == true
    }

private fun BytecodePatchContext.allTypesInHierarchy(root: ClassDef): List<ClassDef> {
    val visited = LinkedHashSet<String>()
    val result = mutableListOf<ClassDef>()
    val queue = ArrayDeque<ClassDef>()
    queue += root
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        if (!visited.add(cur.type)) continue
        result += cur
        cur.superclass?.let { sup -> classDefByOrNull(sup)?.let { queue += it } }
        cur.interfaces.forEach { iface -> classDefByOrNull(iface)?.let { queue += it } }
    }
    return result
}

private fun BytecodePatchContext.findMediaMethodWithHash(fieldName: String): Method {
    val hash = fieldName.hashCode()
    return classDefBy(MEDIA).methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.parameterTypes.isEmpty() &&
            m.returnType.startsWith("L") &&
            m.hasNarrowLiteral(hash)
    }.singleOrPatchException("$PATCH: Media.$fieldName getter (hash 0x${Integer.toHexString(hash)})")
}

private fun BytecodePatchContext.findPandoImpl(targetType: ClassDef): ClassDef {
    if (!AccessFlags.INTERFACE.isSet(targetType.accessFlags) && targetType.callsPandoTreeJni()) {
        return targetType
    }
    val matches = mutableListOf<ClassDef>()
    classDefForEach { cd ->
        val implementsOrExtends = targetType.type in cd.interfaces || cd.superclass == targetType.type
        if (implementsOrExtends && cd.callsPandoTreeJni()) {
            matches += cd
        }
    }
    return matches.singleOrPatchException("$PATCH: Pando implementation of ${targetType.type}")
}

private fun BytecodePatchContext.findInterfaceMethodByPandoHash(
    iface: ClassDef,
    pandoImpl: ClassDef,
    fieldName: String,
    expectedReturnType: String?,
): Method {
    val hash = fieldName.hashCode()
    val pandoMethod = pandoImpl.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.parameterTypes.isEmpty() &&
            (expectedReturnType == null || m.returnType == expectedReturnType) &&
            m.hasNarrowLiteral(hash)
    }.singleOrPatchException("$PATCH: Pando getter for $fieldName on ${pandoImpl.type}")
    return allTypesInHierarchy(iface)
        .flatMap { it.methods }
        .filter { it.name == pandoMethod.name && it.parameterTypes.isEmpty() }
        .distinctBy { it.name }
        .singleOrPatchException("$PATCH: interface method ${pandoMethod.name} on ${iface.type}")
}

/**
 * Resolves a cached Media getter on ShareInfo (e.g. reposted_post / quoted_post / quoted_attachment_post)
 * by finding which instance field receives getTreeValueByHashCode(fieldName.hashCode()) in the Pando
 * hydration method, then locating the getter returning that field.
 */
private fun BytecodePatchContext.findShareMediaGetter(
    iface: ClassDef,
    pandoImpl: ClassDef,
    fieldName: String,
): Method {
    val hash = fieldName.hashCode()
    val hydrator = pandoImpl.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.hasNarrowLiteral(hash)
    }.singleOrPatchException("$PATCH: ShareInfo hydrator referencing $fieldName on ${pandoImpl.type}")

    val insns = hydrator.implementation!!.instructions.toList()
    val hashIdx = insns.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == hash }
    val fieldRef = (hashIdx + 1 until minOf(insns.size, hashIdx + 12))
        .firstNotNullOfOrNull { idx ->
            if (insns[idx].opcode == Opcode.IPUT_OBJECT) {
                insns[idx].getReference<FieldReference>()?.takeIf {
                    it.definingClass == pandoImpl.type && it.type == MEDIA
                }
            } else {
                null
            }
        } ?: throw PatchException("$PATCH: no Media field store after hash $fieldName in ${pandoImpl.type}->${hydrator.name}")

    val pandoGetter = pandoImpl.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.parameterTypes.isEmpty() &&
            m.returnType == MEDIA &&
            m.implementation?.instructions?.any {
                it.opcode == Opcode.IGET_OBJECT &&
                    it.getReference<FieldReference>()?.let { f ->
                        f.definingClass == fieldRef.definingClass && f.name == fieldRef.name
                    } == true
            } == true
    }.singleOrPatchException("$PATCH: Media getter reading ${fieldRef.name} for $fieldName on ${pandoImpl.type}")

    return allTypesInHierarchy(iface)
        .flatMap { it.methods }
        .filter { it.name == pandoGetter.name && it.parameterTypes.isEmpty() && it.returnType == MEDIA }
        .distinctBy { it.name }
        .singleOrPatchException("$PATCH: interface getter ${pandoGetter.name} on ${iface.type}")
}
