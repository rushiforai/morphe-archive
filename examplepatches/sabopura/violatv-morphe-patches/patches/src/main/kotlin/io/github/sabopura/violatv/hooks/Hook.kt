package io.github.sabopura.violatv.hooks

/** A value handed to the extension method. */
sealed interface Arg {
    /** The receiver. Pristine wherever the hook sits, even when the app reuses its register. */
    data object This : Arg

    /** Declared parameter [index] (0 is the first parameter after `this`). Pristine like [This]. */
    data class Param(val index: Int) : Arg

    /** The value at the hook site: the returned value, or the anchored instruction's result. */
    data object Value : Arg
}

/** What a skipped method returns. */
sealed interface Result {
    data object Void : Result
    data class Bool(val value: Boolean) : Result
    data class Int32(val value: Int) : Result
    data object Null : Result
}

/** A static method of the extension, such as `Lio/github/sabopura/violatv/ads/Ads;` and `skipAd`. */
data class Ext(val owner: String, val name: String)

/**
 * Every way ViolaTV changes the app's code. Patches never write smali or pick registers: the layer
 * derives the call from the hook, adds its own scratch registers, and checks the result.
 *
 * Each shape has a natural "do nothing" answer, which the extension returns when it is switched
 * off or fails: [SkipIf] returns false, [ReplaceReturn] and [ReplaceResult] return the value they got,
 * [ReplaceCalls] makes the original call.
 */
sealed interface Hook {
    val ext: Ext

    /** At every return: return ext(args) instead. [args] holds [Arg.Value] at most once. */
    data class ReplaceReturn(override val ext: Ext, val args: List<Arg> = listOf(Arg.Value)) : Hook

    /** At entry: if ext(args) is true, return [result] without running the method. */
    data class SkipIf(override val ext: Ext, val args: List<Arg>, val result: Result) : Hook

    /** At entry: replace declared parameter [param] with ext(args). Works in constructors too (never skips super.<init>). */
    data class ReplaceParam(val param: Int, override val ext: Ext, val args: List<Arg> = listOf(Arg.Param(param))) : Hook

    /** Right after the move-result at [anchor]: replace its value with ext(args). */
    data class ReplaceResult(val anchor: Int, override val ext: Ext, val args: List<Arg> = listOf(Arg.Value)) : Hook

    /**
     * Every call of [target] in the method, such as
     * `Ljava/net/URLConnection;->addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V`, calls ext
     * instead with the same registers: the receiver first (unless [target] is static), then the arguments.
     * One hook however many calls there are, so the method still takes only one. With [at], only the call at
     * that instruction: a method that asks the same thing again later, for something else, keeps those answers.
     * With [withThis], ext takes the hooked method's own receiver first (pristine, as for [Arg.This]), so it can tell
     * which object of the app's asks; the method then gets fresh registers.
     */
    data class ReplaceCalls(val target: String, override val ext: Ext, val at: Int? = null, val withThis: Boolean = false) : Hook
}
