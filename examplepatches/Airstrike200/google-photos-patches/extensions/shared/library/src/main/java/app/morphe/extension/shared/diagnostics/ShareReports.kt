package app.morphe.extension.shared.diagnostics

/** Where shared reports live and what they are called; [DiagnosticProvider] serves only these. */
internal object ShareReports {
    /** Directory under the cache dir. */
    const val DIRECTORY = "morphe_share"

    /** Appended to the package name to form the provider authority. */
    const val AUTHORITY_SUFFIX = ".morphe.diagnostics"

    const val PREFIX = "report_"

    private val NAME = Regex("""report_[A-Za-z0-9_-]+\.(log|md)""")

    fun isReportName(name: String): Boolean = NAME.matches(name)
}
