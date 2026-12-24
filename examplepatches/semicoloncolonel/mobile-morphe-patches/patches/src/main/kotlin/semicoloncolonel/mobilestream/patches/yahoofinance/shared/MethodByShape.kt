package semicoloncolonel.mobilestream.patches.yahoofinance.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.Method

// Yahoo Finance's code is renamed by R8, and the letters shift between
// releases: the Sponsored Moments fetcher was fetcher/g in 26.22.2 and is
// fetcher/f in 26.23.0. Method names and the shape of each signature mostly
// stay the same, so these patches find a method by its package, name, and
// signature, where a package ("Lcom/example/") stands for any class directly in
// it. A method name can shift too (the fetcher's v in 26.23.0 is w in 26.24.0),
// so a method whose signature is unique is found without its name. When
// several methods share a signature and the names shift (the fetcher's h, i,
// and m in 26.24.0 are i, j, and n in 26.24.1), a check on the method's code
// picks the one.

private fun String.fits(type: String): Boolean =
    if (endsWith("/")) type.startsWith(this) && type.indexOf('/', length) < 0 else type == this

/**
 * The one method named [name] (any name when null), in a class directly in [packageName], whose
 * parameters and return type fit [parameters] and [returnType]. Each type is a descriptor, or a
 * package for any class directly in it. When [body] is given, the method must also pass it.
 */
internal fun BytecodePatchContext.methodByShape(
    packageName: String,
    name: String?,
    parameters: List<String>,
    returnType: String,
    body: ((Method) -> Boolean)? = null,
): MutableMethod {
    data class Match(val type: String, val name: String, val types: List<String>, val returns: String)
    val matches = mutableListOf<Match>()
    classDefForEach { classDef ->
        if (!packageName.fits(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val types = method.parameterTypes.map { it.toString() }
            if ((name == null || method.name == name) && types.size == parameters.size &&
                parameters.zip(types).all { (expected, type) -> expected.fits(type) } &&
                returnType.fits(method.returnType) && (body == null || body(method))
            ) {
                matches += Match(classDef.type, method.name, types, method.returnType)
            }
        }
    }
    val (type, found, types, returns) = matches.singleOrNull()
        ?: throw PatchException("$packageName${name ?: "*"}: expected 1 method, found ${matches.size}")
    // The return type too: a bridge method can share the name and parameters.
    return mutableClassDefBy(type).methods.first { method ->
        method.name == found && method.returnType == returns && method.parameterTypes.map { it.toString() } == types
    }
}

/**
 * Every method in a class directly in [packageName] whose parameters fit [parameters], followed by
 * any number of ints. A composable ends with one int per 10 parameters and one more when it has
 * default values, so that count changes between releases while the rest of its signature stays.
 */
internal fun BytecodePatchContext.composablesByShape(
    packageName: String,
    parameters: List<String>,
    count: IntRange,
): List<MutableMethod> {
    val matches = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (!packageName.fits(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val types = method.parameterTypes.map { it.toString() }
            if (method.returnType == "V" && types.size > parameters.size &&
                parameters.zip(types).all { (expected, type) -> expected.fits(type) } &&
                types.drop(parameters.size).all { it == "I" }
            ) {
                matches += classDef.type to method
            }
        }
    }
    if (matches.size !in count) throw PatchException("$packageName: expected $count composables, found ${matches.size}")
    return matches.map { (type, match) ->
        val types = match.parameterTypes.map { it.toString() }
        mutableClassDefBy(type).methods.first { method ->
            method.name == match.name && method.returnType == "V" && method.parameterTypes.map { it.toString() } == types
        }
    }
}
