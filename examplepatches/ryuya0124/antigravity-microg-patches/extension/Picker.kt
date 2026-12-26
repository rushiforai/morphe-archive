package app.antigravitypatch

import android.accounts.AccountManager
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

/** 本体の結果処理とリクエスト番号を共有しない、非公開の選択画面。 */
class Picker : Activity() {
    private val chooseRequest = 1

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        // 画面回転後はシステムが選択結果を引き継ぐ。
        if (state != null) return
        if (!available(this)) {
            fail("Morphe MicroG または microG RE をインストールして有効にしてください。",
                "Install and enable Morphe MicroG or microG RE.")
            return
        }
        try {
            // 種別を一つに限定すると、対象が 0 件のときは Android が直接追加画面を開く。
            val picker = AccountManager.newChooseAccountIntent(null, null, arrayOf(microgAccountType()), null, null, null, null)
            startActivityForResult(picker, chooseRequest)
        } catch (_: ActivityNotFoundException) {
            chooserUnavailable()
        } catch (_: SecurityException) {
            chooserUnavailable()
        }
    }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        if (request != chooseRequest) return
        if (result != RESULT_OK || data == null) {
            clearPendingCallback()
            finish()
            return
        }
        val name = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
        initialize(this)
        val type = microgAccountType()
        if (name != null && name.length != 0 && type.equals(data.getStringExtra(AccountManager.KEY_ACCOUNT_TYPE))) {
            deliverChoice(name, type)
            finish()
            return
        }
        fail("アカウントを確認できません。もう一度選択してください。", "Account unavailable. Please select it again.")
    }

    private fun chooserUnavailable() {
        fail("アカウント選択画面を開けません。", "Could not open the account chooser.")
    }

    private fun fail(ja: String, en: String) {
        clearPendingCallback()
        val japanese = "ja".equals(resources.configuration.locales[0].language)
        Toast.makeText(this, if (japanese) ja else en, Toast.LENGTH_LONG).show()
        finish()
    }
}
