package app.morphe.patches.shared.morphe.kotlin

object Result {
    override fun toString() = "Lkotlin/Result;"

    object Companion {
        override fun toString() = $$"Lkotlin/Result$Companion;"
    }

    object Failure {
        override fun toString(): String = $$"Lkotlin/Result$Failure;"
    }
}
