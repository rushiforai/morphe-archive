package dev.rea.morphe.patches.desktop

import com.reandroid.arsc.chunk.xml.ResXmlDocument
import com.reandroid.arsc.chunk.xml.ResXmlElement
import com.reandroid.arsc.value.DataType
import dev.rea.morphe.patches.common.SsmSpec
import dev.rea.morphe.patches.desktop.FrameworkAttribute.COMPILE_SDK
import dev.rea.morphe.patches.desktop.FrameworkAttribute.COMPILE_SDK_CODENAME
import dev.rea.morphe.patches.desktop.FrameworkAttribute.MIN_SDK
import dev.rea.morphe.patches.desktop.FrameworkAttribute.NAME
import dev.rea.morphe.patches.desktop.FrameworkAttribute.TARGET_SDK
import dev.rea.morphe.patches.desktop.FrameworkAttribute.VERSION_CODE
import dev.rea.morphe.patches.desktop.FrameworkAttribute.VERSION_NAME

internal class InvalidManifestResourceMapping : Exception()

internal sealed interface ManifestChange {
    val scrub: Set<String>
}

internal data class ManifestEdit(
    val decoyValue: String,
    val originalApplication: String,
    val application: String,
    val versionCode: Int,
    val minSdk: Int,
    val permission: String,
    val service: String,
    override val scrub: Set<String>,
) : ManifestChange

internal data class SsmManifestEdit(
    val spec: SsmSpec,
    val bumpVersionCode: Boolean,
) : ManifestChange {
    override val scrub: Set<String> get() = spec.manifest.scrubStrings
}

internal interface ManifestValidation {
    fun validate(bytes: ByteArray)
}

internal class ManifestPostconditions(
    private val metadata: ManifestMetadata,
    private val nodes: List<XmlNode>,
    private val scrub: Set<String>,
) : ManifestValidation {
    override fun validate(bytes: ByteArray) {
        val actual = BinaryManifest.inspect(bytes)
        require(actual.metadata == metadata && actual.nodes == nodes)
        require(actual.strings.none { value -> scrub.any(value::contains) })
    }
}

private class SsmManifestPostconditions(
    private val metadata: ManifestMetadata,
    private val nodes: List<XmlNode>,
    private val decoy: XmlName,
    private val scrub: Set<String>,
) : ManifestValidation {
    override fun validate(bytes: ByteArray) {
        val actual = BinaryManifest.inspect(bytes)
        require(actual.metadata == metadata) { "SSM manifest metadata changed" }
        require(actual.nodes == nodes) { "SSM manifest postconditions changed" }
        for (node in actual.nodes) {
            require(decoy !in node.attributes) { "SSM manifest still contains a decoy attribute" }
            for (value in node.attributes.values) {
                require(value.text == null || value.text !in scrub) {
                    "SSM manifest still references a scrubbed string"
                }
            }
            require(node.text.none { it in scrub }) { "SSM manifest still references a scrubbed string" }
        }
        require(actual.strings.none { it in scrub }) { "SSM manifest string pool still contains a scrubbed string" }
    }
}

internal class ManifestDocument(bytes: ByteArray) {
    private val document = ResXmlDocument().apply { bytes.inputStream().use(::readBytes) }
    val root: ResXmlElement get() = document.documentElement

    fun elements(): Sequence<ResXmlElement> = sequence {
        val stack = ArrayDeque<ResXmlElement>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val element = stack.removeLast()
            yield(element)
            val children = element.elements.asSequence().toList()
            for (index in children.indices.reversed()) stack.addLast(children[index])
        }
    }

    fun bytes(): ByteArray {
        document.stringPool.removeUnusedStrings()
        document.refreshFull()
        return document.bytes
    }
}

internal object ManifestEditor {
    private const val TYPE_STRING = 0x03
    private const val TYPE_INT_DEC = 0x10
    private val decoy = XmlName(null, "android:name")
    private val application = XmlName(null, "application")
    private val usesSdk = XmlName(null, "uses-sdk")
    private val platformBuildVersionCode = XmlName(null, "platformBuildVersionCode")
    private val platformBuildVersionName = XmlName(null, "platformBuildVersionName")
    private val frameworkByName = FrameworkAttribute.entries.associateBy { it.xmlName }
    private val frameworkById = FrameworkAttribute.entries.associateBy { it.id }

    fun edit(input: ByteArray, change: ManifestChange): Pair<ReplaceOuter, ManifestValidation> =
        when (change) {
            is ManifestEdit -> editSynthetic(input, change)
            is SsmManifestEdit -> editSsm(input, change)
        }

    private fun editSynthetic(input: ByteArray, edit: ManifestEdit): Pair<ReplaceOuter, ManifestPostconditions> {
        require(edit.versionCode >= 0 && edit.minSdk > 0 && edit.scrub.none(String::isEmpty))
        val before = BinaryManifest.inspect(input)
        validateFrameworkMappings(before)
        val app = before.nodes.single { it.name == application && it.depth == 1 }
        val original = app.attributes[NAME.xmlName] ?: throw InvalidManifestResourceMapping()
        val literal = app.attributes.getValue(decoy)
        require(original.type == 3 && original.text == edit.originalApplication &&
            literal.resourceId == 0 && literal.text == edit.decoyValue)
        val permission = before.nodes.indexOfUniqueChild(0, "uses-permission", edit.permission)
        val service = before.nodes.indexOfUniqueChild(before.nodes.indexOf(app), "service", edit.service)
        val sdk = before.nodes.single { it.depth == 1 && it.name == usesSdk }
        if (MIN_SDK.xmlName !in sdk.attributes) throw InvalidManifestResourceMapping()
        val removed = listOf(permission, service).flatMap { index ->
            val depth = before.nodes[index].depth
            val end = (index + 1 until before.nodes.size).firstOrNull { before.nodes[it].depth <= depth }
                ?: before.nodes.size
            (index until end).toList()
        }.toSet()
        val nodes = before.nodes.mapIndexedNotNull { index, node ->
            when {
                index in removed -> null
                index == 0 -> node.copy(attributes = node.attributes + (VERSION_CODE.xmlName to
                    XmlValue(0x10, edit.versionCode, null, VERSION_CODE.id)))
                node === sdk -> node.copy(attributes = node.attributes + (MIN_SDK.xmlName to
                    XmlValue(0x10, edit.minSdk, null, MIN_SDK.id)))
                node === app -> node.copy(attributes = (node.attributes - decoy) +
                    (NAME.xmlName to XmlValue(3, 0, edit.application, NAME.id)))
                else -> node
            }
        }
        val document = ManifestDocument(input)
        val appElement = document.root.elements.asSequence().single { it.uri.isNullOrEmpty() && it.name == "application" }
        fun ResXmlElement.attribute(name: XmlName) = attributes.asSequence().single {
            it.uri?.ifEmpty { null } == name.namespace && it.getName(false) == name.local
        }
        check(appElement.removeAttribute(appElement.attribute(decoy)))
        appElement.attribute(NAME.xmlName).setDataAsString(edit.application)
        document.root.attribute(VERSION_CODE.xmlName).apply { setDataType(DataType.DEC); data = edit.versionCode }
        document.root.elements.asSequence().single { it.uri.isNullOrEmpty() && it.name == "uses-sdk" }
            .attribute(MIN_SDK.xmlName).apply { setDataType(DataType.DEC); data = edit.minSdk }
        fun ResXmlElement.removeNamedChild(tag: String, value: String) {
            check(elements.asSequence().single {
                it.uri.isNullOrEmpty() && it.name == tag && it.attribute(NAME.xmlName).dataAsString == value
            }.removeSelf())
        }
        appElement.removeNamedChild("service", edit.service)
        document.root.removeNamedChild("uses-permission", edit.permission)
        val output = document.bytes()
        val postconditions = ManifestPostconditions(before.metadata.copy(versionCode = edit.versionCode), nodes, edit.scrub)
        return ReplaceOuter(MANIFEST_ENTRY, digestHex("SHA-256", input), output, digestHex("SHA-256", output)) to
            postconditions
    }

    private fun editSsm(input: ByteArray, edit: SsmManifestEdit): Pair<ReplaceOuter, ManifestValidation> {
        val spec = edit.spec
        val manifest = spec.manifest
        val before = BinaryManifest.inspect(input)
        validateFrameworkMappings(before)
        require(before.metadata.packageName == spec.packageName) { "Unexpected manifest package" }
        require(before.metadata.versionName == spec.versionName) { "Unexpected manifest versionName" }
        require(before.nodes.isNotEmpty() && before.nodes[0].name == XmlName(null, "manifest") &&
            before.nodes[0].depth == 0) { "Unexpected manifest root element" }
        val root = before.nodes[0]
        for (attribute in listOf(COMPILE_SDK, COMPILE_SDK_CODENAME, VERSION_CODE, VERSION_NAME)) {
            require(root.attributes[attribute.xmlName]?.resourceId == attribute.id) {
                "Manifest root is missing framework attribute ${attribute.name}"
            }
        }
        require(root.attributes[platformBuildVersionCode]?.resourceId == 0 &&
            root.attributes[platformBuildVersionName]?.resourceId == 0) {
            "Manifest root is missing a platform build attribute"
        }
        val appIndex = before.nodes.indexOfFirst { it.depth == 1 && it.name == application }
        require(appIndex >= 0 && before.nodes.indexOfLast { it.depth == 1 && it.name == application } == appIndex) {
            "Expected one <application> element"
        }
        val appName = before.nodes[appIndex].attributes[NAME.xmlName] ?: throw InvalidManifestResourceMapping()
        require(appName.resourceId == NAME.id && appName.type == TYPE_STRING &&
            appName.text == manifest.applicationClassFrom) { "Unexpected application class" }
        val sdkIndex = before.nodes.indexOfFirst { it.depth == 1 && it.name == usesSdk }
        require(sdkIndex >= 0 && before.nodes.indexOfLast { it.depth == 1 && it.name == usesSdk } == sdkIndex) {
            "Expected one <uses-sdk> element"
        }
        require(before.nodes[sdkIndex].attributes[TARGET_SDK.xmlName]?.resourceId == TARGET_SDK.id) {
            "Manifest uses-sdk is missing framework attribute targetSdkVersion"
        }

        val removed = BooleanArray(before.nodes.size)
        val removedPermissions = HashSet<String>()
        val removedServices = HashSet<String>()
        for (index in before.nodes.indices) {
            if (removed[index]) continue
            val node = before.nodes[index]
            val name = node.attributes[NAME.xmlName]?.takeIf { it.type == TYPE_STRING }?.text ?: continue
            when {
                node.name == XmlName(null, "uses-permission") && name in manifest.removedPermissions -> {
                    removedPermissions += name
                    markSubtree(before.nodes, index, removed)
                }
                node.name == XmlName(null, "service") && name in manifest.removedServices -> {
                    removedServices += name
                    markSubtree(before.nodes, index, removed)
                }
            }
        }
        require(removedPermissions == manifest.removedPermissions) {
            "Manifest permission removals did not match the spec"
        }
        require(removedServices == manifest.removedServices) {
            "Manifest service removals did not match the spec"
        }

        val decoyName = XmlName(null, manifest.decoyAttributeName)
        val rootAttributes = LinkedHashMap(root.attributes).apply {
            remove(decoyName)
            put(COMPILE_SDK.xmlName, XmlValue(TYPE_INT_DEC, manifest.compileSdkVersion, null, COMPILE_SDK.id))
            put(
                COMPILE_SDK_CODENAME.xmlName,
                XmlValue(TYPE_STRING, 0, manifest.compileSdkVersionCodename, COMPILE_SDK_CODENAME.id),
            )
            put(platformBuildVersionCode, XmlValue(TYPE_INT_DEC, manifest.platformBuildVersionCode, null, 0))
            put(platformBuildVersionName, XmlValue(TYPE_INT_DEC, manifest.platformBuildVersionName, null, 0))
            if (edit.bumpVersionCode) {
                put(VERSION_CODE.xmlName, XmlValue(TYPE_INT_DEC, manifest.inPlaceVersionCode, null, VERSION_CODE.id))
            }
        }
        val expectedNodes = ArrayList<XmlNode>(before.nodes.size)
        for (index in before.nodes.indices) {
            if (removed[index]) continue
            val node = before.nodes[index]
            val attributes = LinkedHashMap<XmlName, XmlValue>()
            for ((name, value) in node.attributes) if (name != decoyName) attributes[name] = value
            val updated = when (index) {
                0 -> node.copy(attributes = rootAttributes)
                appIndex -> node.copy(attributes = attributes + (NAME.xmlName to
                    XmlValue(TYPE_STRING, 0, manifest.applicationClassTo, NAME.id)))
                sdkIndex -> node.copy(attributes = attributes + (TARGET_SDK.xmlName to
                    XmlValue(TYPE_INT_DEC, manifest.targetSdkVersion, null, TARGET_SDK.id)))
                else -> node.copy(attributes = attributes)
            }
            expectedNodes += updated
        }
        val expectedMetadata = ManifestMetadata(
            spec.packageName,
            spec.versionName,
            if (edit.bumpVersionCode) manifest.inPlaceVersionCode else before.metadata.versionCode,
        )
        for (node in expectedNodes) {
            for (value in node.attributes.values) {
                require(value.text == null || value.text !in manifest.scrubStrings) {
                    "Manifest still references scrubbed string: ${value.text}"
                }
            }
            require(node.text.none { it in manifest.scrubStrings }) { "Manifest still references scrubbed string" }
        }

        val document = ManifestDocument(input)
        fun ResXmlElement.attribute(name: XmlName) = attributes.asSequence().single {
            it.uri?.ifEmpty { null } == name.namespace && it.getName(false) == name.local
        }
        fun ResXmlElement.optionalAttribute(name: XmlName) = attributes.asSequence().singleOrNull {
            it.uri?.ifEmpty { null } == name.namespace && it.getName(false) == name.local
        }

        val documentRoot = document.root
        for (element in document.elements().toList()) {
            while (true) {
                val attribute = element.optionalAttribute(decoyName) ?: break
                check(element.removeAttribute(attribute))
            }
        }

        val removalElements = ArrayList<ResXmlElement>()
        for (element in document.elements().toList()) {
            if (!element.uri.isNullOrEmpty()) continue
            val tag = element.name
            if (tag != "uses-permission" && tag != "service") continue
            val nameAttribute = element.optionalAttribute(NAME.xmlName) ?: continue
            if (nameAttribute.dataType() != TYPE_STRING) continue
            val name = nameAttribute.dataAsString
            if (tag == "uses-permission" && name in manifest.removedPermissions) removalElements += element
            if (tag == "service" && name in manifest.removedServices) removalElements += element
        }
        for (element in removalElements) check(element.removeSelf())

        val appElement = documentRoot.elements.asSequence().single {
            it.uri.isNullOrEmpty() && it.name == "application"
        }
        appElement.attribute(NAME.xmlName).apply {
            require(dataType() == TYPE_STRING && dataAsString == manifest.applicationClassFrom)
            setDataAsString(manifest.applicationClassTo)
        }
        documentRoot.attribute(VERSION_NAME.xmlName).apply {
            require(dataType() == TYPE_STRING && dataAsString == spec.versionName)
        }
        documentRoot.attribute(COMPILE_SDK.xmlName).apply {
            setDataType(DataType.DEC)
            data = manifest.compileSdkVersion
        }
        documentRoot.attribute(COMPILE_SDK_CODENAME.xmlName).apply {
            setDataAsString(manifest.compileSdkVersionCodename)
        }
        documentRoot.attribute(platformBuildVersionCode).apply {
            setDataType(DataType.DEC)
            data = manifest.platformBuildVersionCode
        }
        documentRoot.attribute(platformBuildVersionName).apply {
            setDataType(DataType.DEC)
            data = manifest.platformBuildVersionName
        }
        if (edit.bumpVersionCode) {
            documentRoot.attribute(VERSION_CODE.xmlName).apply {
                setDataType(DataType.DEC)
                data = manifest.inPlaceVersionCode
            }
        }
        documentRoot.elements.asSequence().single { it.uri.isNullOrEmpty() && it.name == "uses-sdk" }
            .attribute(TARGET_SDK.xmlName).apply {
                setDataType(DataType.DEC)
                data = manifest.targetSdkVersion
            }

        val output = document.bytes()
        val postconditions = SsmManifestPostconditions(expectedMetadata, expectedNodes, decoyName, manifest.scrubStrings)
        return ReplaceOuter(MANIFEST_ENTRY, digestHex("SHA-256", input), output, digestHex("SHA-256", output)) to
            postconditions
    }

    private fun validateFrameworkMappings(before: ManifestInspection) {
        for (node in before.nodes) {
            for ((name, value) in node.attributes) {
                if (frameworkByName[name] != frameworkById[value.resourceId]) {
                    throw InvalidManifestResourceMapping()
                }
            }
        }
    }

    private fun markSubtree(nodes: List<XmlNode>, index: Int, removed: BooleanArray) {
        val depth = nodes[index].depth
        var cursor = index
        while (cursor < nodes.size && (cursor == index || nodes[cursor].depth > depth)) {
            removed[cursor] = true
            cursor++
        }
    }

    private fun List<XmlNode>.indexOfUniqueChild(parent: Int, tag: String, value: String): Int {
        val parentDepth = this[parent].depth
        return (parent + 1 until size).asSequence()
            .takeWhile { this[it].depth > parentDepth }
            .single { index ->
                val node = this[index]
                node.depth == parentDepth + 1 && node.name == XmlName(null, tag) &&
                    node.attributes[NAME.xmlName]?.text == value
            }
    }
}
