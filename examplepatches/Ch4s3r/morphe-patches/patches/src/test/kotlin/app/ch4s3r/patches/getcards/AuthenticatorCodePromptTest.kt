package app.ch4s3r.patches.getcards

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AuthenticatorCodePromptTest {
    private val startLoginHandler =
        """afterLoginAttempt(t){return(0,u.mG)(this,void 0,void 0,function*(){let i=this;if(t)return this.twoFactor.handleLoginError(t,n=>this.retryWithToken(n))?void i._zone.run(()=>{}):void 0})}"""
    private val loginPageHandler =
        """afterLoginAttempt(e){let i=this;if(e)return this.twoFactor.handleLoginError(e,s=>this.retryWithToken(s))?void 0:void 0;i.dismiss()}"""

    @Test
    fun `opens the app's own alert for the authenticator code before the email confirmation handling`() {
        val patched = addAuthenticatorCodePrompt(startLoginHandler)

        val alertPosition = patched.indexOf("this._alertCtrl.create(")
        val emailFlowPosition = patched.indexOf("this.twoFactor.handleLoginError")
        assertTrue(alertPosition in 0 until emailFlowPosition)
        assertTrue(patched.contains("""t.error==="no-2fa-code""""))
        assertTrue(patched.contains("""t.error==="invalid-2fa-code""""))
        assertTrue(patched.contains("this.retryWithToken(authenticatorCode)"))
        assertTrue(patched.contains("""this._i18n.t("profile_mfa_enter_code")"""))
        assertFalse(patched.contains("window.prompt"))
    }

    @Test
    fun `uses the minified error variable of each login screen`() {
        val patched = addAuthenticatorCodePrompt(startLoginHandler + loginPageHandler)

        assertEquals(2, Regex("this\\._alertCtrl\\.create\\(").findAll(patched).count())
        assertTrue(patched.contains("""if(e&&(e.error==="no-2fa-code""""))
    }

    @Test
    fun `leaves scripts without the login error handler unchanged`() {
        val unrelatedScript = "function other(t){return this.twoFactor.waiting}"

        assertEquals(unrelatedScript, addAuthenticatorCodePrompt(unrelatedScript))
    }
}
