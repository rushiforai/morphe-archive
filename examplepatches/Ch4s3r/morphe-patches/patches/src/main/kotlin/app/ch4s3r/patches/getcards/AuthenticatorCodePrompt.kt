package app.ch4s3r.patches.getcards

const val CODE_PROMPT_TITLE_KEY = "profile_mfa_enter_code"
const val CODE_PROMPT_MESSAGE_KEY = "profile_mfa_enter_code_description"
const val WRONG_CODE_MESSAGE_KEY = "short_code_input_error_wrong"
const val CANCEL_BUTTON_KEY = "cancel"
const val CONFIRM_BUTTON_KEY = "login_button"
private const val GENERIC_LOGIN_ERROR_KEY = "email_password_no_match_error"

private val loginErrorHandler =
    Regex("""if\((\w+)\)return this\.twoFactor\.handleLoginError\(\1,(\w+)=>this\.retryWithToken\(\2\)\)""")

fun addAuthenticatorCodePrompt(script: String): String =
    loginErrorHandler.replace(script) { handler -> authenticatorCodePrompt(handler.groupValues[1]) + handler.value }

private fun translated(key: String) = """this._i18n.t("$key")"""

private fun authenticatorCodePrompt(loginError: String): String {
    val codeMissing = """$loginError.error==="no-2fa-code""""
    val codeWrong = """$loginError.error==="invalid-2fa-code""""
    val showLoginError = """this._zone.run(()=>{this.loading=!1,this.error="$GENERIC_LOGIN_ERROR_KEY"})"""
    val retryWithEnteredCode =
        """authenticatorAnswer=>{const authenticatorCode=((authenticatorAnswer&&authenticatorAnswer.code)||"").replace(/\s+/g,"");""" +
            """authenticatorCode?this.retryWithToken(authenticatorCode):$showLoginError}"""
    val codeInput =
        """{name:"code",type:"text",placeholder:"123456",attributes:{inputmode:"numeric",autocomplete:"one-time-code"}}"""
    val buttons =
        "[{text:${translated(CANCEL_BUTTON_KEY)},role:\"cancel\",handler:()=>{$showLoginError}}," +
            "{text:${translated(CONFIRM_BUTTON_KEY)},handler:$retryWithEnteredCode}]"
    val message = "$codeWrong?${translated(WRONG_CODE_MESSAGE_KEY)}:${translated(CODE_PROMPT_MESSAGE_KEY)}"
    return "if($loginError&&($codeMissing||$codeWrong)){" +
        """this.clearTimeout(),this._zone.run(()=>{this.loading=!1,this.error=""});""" +
        "return void this._alertCtrl.create({header:${translated(CODE_PROMPT_TITLE_KEY)},message:$message," +
        "backdropDismiss:!1,inputs:[$codeInput],buttons:$buttons})" +
        ".then(authenticatorCodeAlert=>authenticatorCodeAlert.present())}"
}
