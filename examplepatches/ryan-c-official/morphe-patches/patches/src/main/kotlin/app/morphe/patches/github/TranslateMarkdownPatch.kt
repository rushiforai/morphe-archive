/*
 * GitHub (com.github.android) - auto translate markdown pages (READMEs, issue and pull
 * request bodies, comments, releases) into the device language.
 *
 * SURFACE
 *   The app renders markdown in a single WebView (com.github.android class `a0k`): the
 *   assets/webview/template.html page loads assets/webview/markdown.js, and native calls
 *   `github.load(id, html, ...)` which sets #content.innerHTML and then calls
 *   GitHub.prototype._didLoad(). Every README / issue / PR body / comment goes through
 *   that one method, so appending to markdown.js and wrapping _didLoad covers all of
 *   them without touching any app bytecode.
 *
 * WHAT THE INJECTED SCRIPT DOES
 *   - names the source language from its script without any network call when possible
 *     (Chinese, Japanese, Korean, Arabic, Hebrew, Hindi, Thai, Greek), otherwise asks the
 *     engine's auto-detect, and skips pages already in the target language;
 *   - translates every text node outside pre/code/kbd/svg (Google Translate's keyless
 *     endpoints, trying translate.googleapis.com, translate.google.com and
 *     clients5.google.com in order, or the configured OpenAI / Gemini API), preserving
 *     leading and trailing whitespace and inline markup;
 *   - shows a small "文A" settings button at the top right of each page with an in-page
 *     panel: on/off (default on), target language (default device language), engine,
 *     API key, model and OpenAI-compatible base URL, persisted in localStorage, with
 *     explicit light/dark colors driven by the template's data-color-mode;
 *   - a restoration pass keeps originals so turning translation off restores the page.
 *
 * NATIVE SIDE (extension dex `app.morphe.extensions.github.GithubTranslate`)
 *   - bridges the Settings screen switch to the page: isEnabled/setEnabled over the
 *     "ghTranslate" JavaScript interface, backed by the app's settings_preferences file;
 *   - the Settings screen gets a "Translate READMEs" switch row (key gh_translate_readmes)
 *     appended to the preference screen SettingsFragment builds, so the feature is
 *     toggleable from Settings as well as from the in-page panel.
 *
 * FOUR PATCHES, all anchored on stable shapes:
 *   - asset append (resourcePatch) to assets/webview/markdown.js;
 *   - WebSettings.setDomStorageEnabled(Z) right after setJavaScriptEnabled(Z) in the
 *     markdown WebView constructor (fingerprint: <init> carrying "/android_asset/" and
 *     "native"), reusing that call's own receiver and boolean registers;
 *   - addJavascriptInterface("native") call in the same constructor -> attach(WebView);
 *   - the setPreferenceScreen call at the end of SettingsFragment's screen builder
 *     (found by its "key_dark_mode" literal and PreferenceScreen NEW_INSTANCE), inserting
 *     the SwitchPreferenceCompat row just before it attaches.
 */
package app.morphe.patches.github

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val COMPATIBLE_PACKAGE = "com.github.android"
private const val MARKDOWN_SCRIPT = "assets/webview/markdown.js"
private const val MARKER = "/* Translate READMEs (Morphe patch) */"
private const val SETTINGS_FRAGMENT = "Lcom/github/android/settings/SettingsFragment;"
private const val EXTENSION = "Lapp/morphe/extension/github/GithubTranslate;"
private const val WEBVIEW = "Landroid/webkit/WebView;"
private const val SETTINGS_KEY = "gh_translate_readmes"

internal val COMPATIBILITY_GITHUB = Compatibility(
    packageName = COMPATIBLE_PACKAGE,
    name = "GitHub",
    apkFileType = ApkFileType.APK,
    targets = listOf(AppTarget(version = "1.289.1", versionCode = 961)),
)

/**
 * The WebView constructor that creates the markdown WebView: the only <init> holding both
 * the "/android_asset/" asset handler path and the "native" JavaScript interface name.
 */
internal object MarkdownWebViewFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("/android_asset/", "native"),
)

private fun MethodReference.matches(owner: String, name: String, vararg params: String): Boolean =
    definingClass == owner && this.name == name &&
        parameterTypes.map(CharSequence::toString).toList() == params.toList()

private fun instructionsOf(method: com.android.tools.smali.dexlib2.iface.Method): List<com.android.tools.smali.dexlib2.iface.instruction.Instruction> =
    method.implementation!!.instructions.toList()

private fun methodRefOf(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference

/** Appends the translator script to assets/webview/markdown.js. */
private val translateScriptPatch = resourcePatch {
    execute {
        val script = resourceFile(MARKDOWN_SCRIPT)
        check(script.exists()) { "GitHub: $MARKDOWN_SCRIPT is missing from the APK" }
        val existing = script.readText()
        check(!existing.contains(MARKER)) { "GitHub: $MARKDOWN_SCRIPT is already patched" }
        script.appendText("\n" + MARKER + "\n" + TRANSLATOR_SCRIPT + "\n")
    }
}

/**
 * Enables DOM storage on the markdown WebView so the translator's localStorage settings
 * survive app restarts (the app enables only JavaScript on that WebView), and registers the
 * ghTranslate JavaScript interface right after the app's own "native" one.
 */
private val webViewPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        val method = MarkdownWebViewFingerprint.method

        // Bridge first, so the instruction indexes of the list scanned below are current.
        val bridgeIndex = instructionsOf(method).indexOfFirst { instruction ->
            val ref = methodRefOf(instruction)
            ref != null && ref.definingClass == WEBVIEW && ref.name == "addJavascriptInterface"
        }
        if (bridgeIndex < 0) throw PatchException("GitHub: addJavascriptInterface call not found")
        val bridgeInvoke = instructionsOf(method)[bridgeIndex] as? FiveRegisterInstruction
            ?: throw PatchException("GitHub: addJavascriptInterface is not a register-list invoke")
        method.addInstructions(
            bridgeIndex + 1,
            "invoke-static {v${bridgeInvoke.registerC}}, $EXTENSION->attach($WEBVIEW)V",
        )

        val instructions = instructionsOf(method)
        val jsIndex = instructions.indexOfFirst { instruction ->
            val ref = methodRefOf(instruction)
            ref != null && ref.definingClass == "Landroid/webkit/WebSettings;" && ref.name == "setJavaScriptEnabled"
        }
        if (jsIndex < 0) throw PatchException("GitHub: WebSettings.setJavaScriptEnabled call not found")
        val jsInvoke = instructions[jsIndex] as? FiveRegisterInstruction
            ?: throw PatchException("GitHub: setJavaScriptEnabled is not a register-list invoke")
        method.addInstructions(
            jsIndex + 1,
            "invoke-virtual {v${jsInvoke.registerC}, v${jsInvoke.registerD}}, " +
                "Landroid/webkit/WebSettings;->setDomStorageEnabled(Z)V",
        )
    }
}

/**
 * Adds a "Translate READMEs" switch row at the end of the GitHub Settings screen. The switch
 * key lives in the app's settings_preferences file, where the ghTranslate bridge reads it.
 */
private val settingsSwitchPatch = bytecodePatch {
    execute {
        val fragment = mutableClassDefBy(SETTINGS_FRAGMENT)
        val build = fragment.methods.firstOrNull { method ->
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "key_dark_mode"
            } && instructions.any { instruction ->
                instruction.opcode == Opcode.NEW_INSTANCE &&
                    ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                    "Landroidx/preference/PreferenceScreen;"
            }
        } ?: throw PatchException("GitHub: SettingsFragment screen builder not found")

        val instructions = instructionsOf(build)
        val attachIndex = instructions.indexOfFirst { instruction ->
            val ref = methodRefOf(instruction)
            ref != null && ref.definingClass == "Landroidx/preference/PreferenceFragmentCompat;" &&
                ref.returnType == "V" &&
                ref.parameterTypes.map(CharSequence::toString).toList() == listOf("Landroidx/preference/PreferenceScreen;")
        }
        if (attachIndex < 0) throw PatchException("GitHub: setPreferenceScreen call not found")

        val attachInvoke = instructions[attachIndex] as? FiveRegisterInstruction
            ?: throw PatchException("GitHub: setPreferenceScreen is not a register-list invoke")
        val fragmentRegister = attachInvoke.registerC
        val screenRegister = attachInvoke.registerD

        val localCount = build.implementation!!.registerCount - build.parameterTypes.size
        val scratch = (0 until localCount).filter { it != screenRegister }.take(3)
        if (scratch.size < 3) throw PatchException("GitHub: not enough free registers for the settings row")
        val (contextReg, rowReg, scratchReg) = scratch

        build.addInstructions(
            attachIndex,
            """
                invoke-virtual {v$fragmentRegister}, Lndi;->g3()Landroid/content/Context;
                move-result-object v$contextReg
                new-instance v$rowReg, Landroidx/preference/SwitchPreferenceCompat;
                const/4 v$scratchReg, 0x0
                invoke-direct {v$rowReg, v$contextReg, v$scratchReg}, Landroidx/preference/SwitchPreferenceCompat;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
                const-string v$scratchReg, "$SETTINGS_KEY"
                invoke-virtual {v$rowReg, v$scratchReg}, Landroidx/preference/Preference;->x(Ljava/lang/String;)V
                const-string v$scratchReg, "Translate READMEs"
                invoke-virtual {v$rowReg, v$scratchReg}, Landroidx/preference/Preference;->A(Ljava/lang/String;)V
                const-string v$scratchReg, "Automatically translate READMEs and markdown pages into your language."
                invoke-virtual {v$rowReg, v$scratchReg}, Landroidx/preference/Preference;->z(Ljava/lang/CharSequence;)V
                sget-object v$scratchReg, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                iput-object v$scratchReg, v$rowReg, Landroidx/preference/Preference;->K:Ljava/lang/Object;
                invoke-virtual {v$screenRegister, v$rowReg}, Landroidx/preference/PreferenceGroup;->F(Landroidx/preference/Preference;)V
            """.trimIndent(),
        )
    }
}

/**
 * Adds an automatic translator to every markdown page the GitHub app renders (READMEs,
 * issue and pull request bodies, comments, releases). Pages whose language is not the device
 * language are translated into the device language with Google Translate (no key) or an
 * OpenAI / Gemini API configured from the in-page 文A panel; the feature can also be switched
 * on and off from the app's Settings screen.
 */
@Suppress("unused")
val translateMarkdownPatch: Patch = bytecodePatch(
    name = "Translate READMEs",
    description = "Automatically translates markdown pages - READMEs, issue and pull request bodies, " +
        "comments and releases - into the device language when they are in another language. Uses " +
        "Google Translate (no key) or an OpenAI or Gemini API configured from the in-page 文A button; " +
        "a Translate READMEs switch is added to Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    dependsOn(translateScriptPatch, webViewPatch, settingsSwitchPatch)

    execute {
        // The asset append, the WebView calls and the Settings row are the entire patch.
    }
}

private val TRANSLATOR_SCRIPT = """
/* GitHub markdown pages - auto translate into the device language.
 *
 * Injected into assets/webview/markdown.js by the "Translate READMEs" Morphe patch.
 * Wraps GitHub.prototype._didLoad (called after every content load) and translates
 * the rendered text into the device language when the page is in another language.
 * Engines: Google Translate (no key), OpenAI, or Gemini - chosen from the in-page
 * settings panel (the "文A" button at the top right of each page) or from the
 * "Translate READMEs" switch in the app's Settings screen.
 */
;(() => {
  'use strict'
  if (window.__ghTranslateLoaded) return
  window.__ghTranslateLoaded = true

  const STORAGE_KEY = 'gh-translate-settings'
  const GOOGLE_CHUNK = 1400
  const GOOGLE_SAMPLE = 400
  const BATCH_CHARS = 4000
  const BATCH_ITEMS = 24
  const CACHE_LIMIT = 500
  const FETCH_TIMEOUT = 15000

  const SKIP_TAGS = {
    PRE: 1, CODE: 1, KBD: 1, SAMP: 1, SCRIPT: 1, STYLE: 1, NOSCRIPT: 1,
    TEXTAREA: 1, SVG: 1, MATH: 1, IMG: 1, CANVAS: 1, VIDEO: 1, AUDIO: 1
  }

  const LANGUAGES = [
    ['en', 'English'], ['es', 'Spanish'], ['fr', 'French'], ['de', 'German'], ['it', 'Italian'],
    ['pt', 'Portuguese'], ['nl', 'Dutch'], ['sv', 'Swedish'], ['nb', 'Norwegian'], ['da', 'Danish'],
    ['fi', 'Finnish'], ['pl', 'Polish'], ['cs', 'Czech'], ['sk', 'Slovak'], ['hu', 'Hungarian'],
    ['ro', 'Romanian'], ['bg', 'Bulgarian'], ['el', 'Greek'], ['tr', 'Turkish'], ['ru', 'Russian'],
    ['uk', 'Ukrainian'], ['sr', 'Serbian'], ['hr', 'Croatian'], ['he', 'Hebrew'], ['ar', 'Arabic'],
    ['fa', 'Persian'], ['hi', 'Hindi'], ['bn', 'Bengali'], ['ur', 'Urdu'], ['th', 'Thai'],
    ['vi', 'Vietnamese'], ['id', 'Indonesian'], ['ms', 'Malay'], ['zh-CN', 'Chinese (Simplified)'],
    ['zh-TW', 'Chinese (Traditional)'], ['ja', 'Japanese'], ['ko', 'Korean']
  ]

  const DEFAULT_SETTINGS = {
    enabled: true,
    target: '',
    provider: 'google',
    apiKey: '',
    model: '',
    endpoint: ''
  }

  // ---- language helpers -----------------------------------------------------

  function deviceLanguage () {
    const langs = (navigator.languages && navigator.languages.length) ? navigator.languages : null
    return (langs && langs[0]) || navigator.language || 'en'
  }

  function normLang (code) {
    return String(code == null ? '' : code).trim().toLowerCase().replace(/_/g, '-')
  }

  function baseLang (code) {
    return normLang(code).split('-')[0]
  }

  function zhVariant (code) {
    code = normLang(code)
    if (/cn|sg|hans/.test(code)) return 'hans'
    if (/tw|hk|mo|hant/.test(code)) return 'hant'
    return ''
  }

  function sameLanguage (a, b) {
    const na = normLang(a)
    const nb = normLang(b)
    if (!na || !nb) return false
    if (na === nb) return true
    if (baseLang(na) !== baseLang(nb)) return false
    if (baseLang(na) === 'zh') {
      const va = zhVariant(na)
      const vb = zhVariant(nb)
      if (!va || !vb) return true
      return va === vb
    }
    return true
  }

  function languageName (code) {
    const n = normLang(code)
    if (n === 'zh') return 'Chinese'
    for (let i = 0; i < LANGUAGES.length; i++) {
      if (LANGUAGES[i][0].toLowerCase() === n) return LANGUAGES[i][1]
    }
    const base = baseLang(n)
    for (let i = 0; i < LANGUAGES.length; i++) {
      if (LANGUAGES[i][0].toLowerCase() === base) return LANGUAGES[i][1]
    }
    return n || 'the target language'
  }

  function languageFromName (value) {
    const v = normLang(value).replace(/[^a-z\s-]/g, '').trim()
    if (!v) return ''
    if (/^[a-z]{2,3}(-[a-z0-9]+)?${'$'}/.test(v)) return v
    for (let i = 0; i < LANGUAGES.length; i++) {
      if (LANGUAGES[i][1].toLowerCase() === v) return LANGUAGES[i][0].toLowerCase()
    }
    return ''
  }

  /**
   * Names the language from its script when the script maps to one language
   * (Chinese, Japanese, Korean, Arabic, Hebrew, Hindi, Thai, Greek) so detection
   * works without a network call. Returns '' for Latin/Cyrillic text, where the
   * engine's own auto-detect decides.
   */
  function detectScript (text) {
    let han = 0, kana = 0, hangul = 0, arabic = 0, hebrew = 0
    let devanagari = 0, thai = 0, greek = 0, latin = 0
    for (let i = 0; i < text.length; i++) {
      const cp = text.codePointAt(i)
      if (cp > 0xffff) i++
      if (cp >= 0x3040 && cp <= 0x30ff) kana++
      else if (cp >= 0x4e00 && cp <= 0x9fff) han++
      else if (cp >= 0xac00 && cp <= 0xd7af) hangul++
      else if (cp >= 0x0600 && cp <= 0x06ff) arabic++
      else if (cp >= 0x0590 && cp <= 0x05ff) hebrew++
      else if (cp >= 0x0900 && cp <= 0x097f) devanagari++
      else if (cp >= 0x0e00 && cp <= 0x0e7f) thai++
      else if (cp >= 0x0370 && cp <= 0x03ff) greek++
      else if ((cp >= 0x41 && cp <= 0x5a) || (cp >= 0x61 && cp <= 0x7a) ||
               (cp >= 0xc0 && cp <= 0x24f)) latin++
    }
    const total = han + kana + hangul + arabic + hebrew + devanagari + thai + greek + latin
    if (total === 0) return ''
    if (kana > total * 0.05) return 'ja'
    if (han > total * 0.3) return 'zh'
    if (hangul > total * 0.3) return 'ko'
    if (arabic > total * 0.5) return 'ar'
    if (hebrew > total * 0.5) return 'he'
    if (devanagari > total * 0.5) return 'hi'
    if (thai > total * 0.5) return 'th'
    if (greek > total * 0.5) return 'el'
    return ''
  }

  // ---- settings -------------------------------------------------------------

  const settings = loadSettings()

  function nativeEnabled () {
    try {
      if (window.ghTranslate && typeof window.ghTranslate.isEnabled === 'function') {
        return !!window.ghTranslate.isEnabled()
      }
    } catch (e) {}
    return null
  }

  function loadSettings () {
    const out = Object.assign({}, DEFAULT_SETTINGS)
    try {
      const raw = localStorage.getItem(STORAGE_KEY)
      if (raw) Object.assign(out, JSON.parse(raw))
    } catch (e) {}
    out.enabled = out.enabled !== false
    const native = nativeEnabled()
    if (native !== null) out.enabled = native
    out.provider = (['google', 'openai', 'gemini'].indexOf(String(out.provider)) >= 0)
      ? String(out.provider) : 'google'
    return out
  }

  function saveSettings () {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(settings))
    } catch (e) {}
    try {
      if (window.ghTranslate && typeof window.ghTranslate.setEnabled === 'function') {
        window.ghTranslate.setEnabled(!!settings.enabled)
      }
    } catch (e) {}
  }

  function targetLanguage () {
    return normLang(settings.target) || normLang(deviceLanguage())
  }

  // ---- page state -----------------------------------------------------------

  const originals = new WeakMap()   // translated text node -> original text
  const cache = new Map()           // "provider|target|text" -> translation
  let generation = 0
  let busy = false
  let translatedFrom = ''
  let lastMessage = ''
  let lastError = ''

  function setCache (key, value) {
    if (cache.size >= CACHE_LIMIT) {
      const first = cache.keys().next()
      if (!first.done) cache.delete(first.value)
    }
    cache.set(key, value)
  }

  // ---- HTTP -----------------------------------------------------------------

  function fetchJson (url, init) {
    const controller = (typeof AbortController === 'function') ? new AbortController() : null
    const options = Object.assign({}, init || {})
    if (controller) {
      options.signal = controller.signal
      setTimeout(function () { try { controller.abort() } catch (e) {} }, FETCH_TIMEOUT)
    }
    return fetch(url, options).then(function (res) {
      return res.text().then(function (body) {
        if (!res.ok) {
          let detail = body ? body.slice(0, 160) : ''
          try { detail = JSON.parse(body).error.message || detail } catch (e) {}
          throw new Error('HTTP ' + res.status + (detail ? ': ' + detail : ''))
        }
        try {
          return JSON.parse(body)
        } catch (e) {
          throw new Error('The translation service returned invalid JSON')
        }
      })
    }, function (err) {
      throw new Error('Network error: ' + ((err && err.message) ? err.message : 'could not reach the translation service'))
    })
  }

  // Google Translate's keyless endpoint; mirrors are tried in order from the last
  // host that worked. Different hosts return different JSON shapes - all handled here.
  const GOOGLE_HOSTS = [
    'https://translate.googleapis.com',
    'https://translate.google.com',
    'https://clients5.google.com'
  ]

  function googleSingle (host, text, target) {
    if (host === 'https://clients5.google.com') {
      const url = host + '/translate_a/t?client=dict-chrome-ex&sl=auto&tl=' +
        encodeURIComponent(target) + '&q=' + encodeURIComponent(text)
      return fetchJson(url).then(function (data) {
        if (!data || !data[0]) throw new Error('Empty Google response')
        const first = data[0]
        if (typeof first === 'string') return { text: first, detected: normLang(data[1] || '') }
        if (Array.isArray(first)) return { text: first[0], detected: normLang(first[1] || '') }
        let out = ''
        for (let i = 0; i < data.length; i++) {
          if (Array.isArray(data[i]) && typeof data[i][0] === 'string') out += data[i][0]
        }
        if (!out) throw new Error('Empty Google response')
        return { text: out, detected: '' }
      })
    }
    const url = host + '/translate_a/single?client=gtx&sl=auto&tl=' +
      encodeURIComponent(target) + '&dt=t&q=' + encodeURIComponent(text)
    return fetchJson(url).then(function (data) {
      const segs = (data && data[0]) || []
      let out = ''
      for (let i = 0; i < segs.length; i++) {
        out += (segs[i] && typeof segs[i][0] === 'string') ? segs[i][0] : ''
      }
      if (!out) throw new Error('Empty Google response')
      return { text: out, detected: normLang(typeof data[2] === 'string' ? data[2] : '') }
    })
  }

  let googleHostIndex = 0

  function googleCall (text, target) {
    let lastError = null
    function attempt (n) {
      if (n >= GOOGLE_HOSTS.length) {
        throw lastError || new Error('Google Translate is unreachable')
      }
      const index = (googleHostIndex + n) % GOOGLE_HOSTS.length
      return googleSingle(GOOGLE_HOSTS[index], text, target).then(function (out) {
        googleHostIndex = index
        return out
      }, function (err) {
        lastError = err
        return attempt(n + 1)
      })
    }
    return attempt(0)
  }

  function splitChunks (text, max) {
    if (text.length <= max) return [text]
    const parts = []
    let rest = text
    while (rest.length > max) {
      let cut = rest.lastIndexOf('. ', max)
      if (cut < max * 0.4) cut = rest.lastIndexOf(' ', max)
      if (cut < max * 0.4) cut = max - 1
      parts.push(rest.slice(0, cut + 1))
      rest = rest.slice(cut + 1)
    }
    if (rest.length > 0) parts.push(rest)
    return parts
  }

  function googleTranslate (text, target) {
    if (text.length <= GOOGLE_CHUNK) {
      return googleCall(text, target).then(function (out) { return out.text })
    }
    const chunks = splitChunks(text, GOOGLE_CHUNK)
    return Promise.all(chunks.map(function (chunk) {
      return googleCall(chunk, target).then(function (out) { return out.text })
    })).then(function (outs) { return outs.join('') })
  }

  function googleDetect (sample, target) {
    return googleCall(sample.slice(0, GOOGLE_SAMPLE), target).then(function (out) {
      return out.detected || ''
    })
  }

  function openaiBase () {
    let ep = String(settings.endpoint || '').trim()
    if (!ep) ep = 'https://api.openai.com/v1'
    return ep.replace(/\/+${'$'}/, '')
  }

  function openaiModel () {
    return String(settings.model || '').trim() || 'gpt-4o-mini'
  }

  function geminiModel () {
    return String(settings.model || '').trim() || 'gemini-2.0-flash'
  }

  function requireKey () {
    if (!String(settings.apiKey || '').trim()) {
      throw new Error('No API key set - tap 文A and add one')
    }
  }

  function openaiRequest (messages, maxTokens) {
    requireKey()
    return fetchJson(openaiBase() + '/chat/completions', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + String(settings.apiKey).trim()
      },
      body: JSON.stringify({
        model: openaiModel(),
        temperature: 0,
        max_tokens: maxTokens,
        messages: messages
      })
    }).then(function (data) {
      const choice = data && data.choices && data.choices[0]
      const message = choice && choice.message
      return message && typeof message.content === 'string' ? message.content : ''
    })
  }

  function openaiDetect (sample) {
    return openaiRequest([
      {
        role: 'system',
        content: 'Identify the language of the text supplied by the user. Reply with only its ISO 639-1 ' +
          'language code in lowercase, for example "en" or "es". Reply "unknown" when unsure.'
      },
      { role: 'user', content: sample }
    ], 8).then(function (content) {
      return languageFromName(String(content).trim().split(/\s+/)[0] || '')
    })
  }

  function openaiTranslateBatch (items, target) {
    const lang = languageName(target)
    return openaiRequest([
      {
        role: 'system',
        content: 'You are a translation engine. Translate every string of the JSON array sent by the user ' +
          'into ' + lang + '. Keep inline markdown, code, URLs and numbers intact. If a string is already in ' +
          lang + ', return it unchanged. Reply with only a JSON array of the same length and order.'
      },
      { role: 'user', content: JSON.stringify(items) }
    ], 4096).then(function (content) {
      const arr = parseJsonArray(content)
      if (!arr) throw new Error('The model did not answer with a JSON array')
      return arr
    })
  }

  function geminiRequest (prompt, json) {
    requireKey()
    const url = 'https://generativelanguage.googleapis.com/v1beta/models/' +
      encodeURIComponent(geminiModel()) + ':generateContent?key=' +
      encodeURIComponent(String(settings.apiKey).trim())
    const generationConfig = { temperature: 0 }
    if (json) generationConfig.responseMimeType = 'application/json'
    return fetchJson(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        contents: [{ role: 'user', parts: [{ text: prompt }] }],
        generationConfig: generationConfig
      })
    }).then(function (data) {
      const candidates = data && data.candidates
      const content = candidates && candidates[0] && candidates[0].content
      const parts = content && content.parts
      return (parts && parts[0] && typeof parts[0].text === 'string') ? parts[0].text.trim() : ''
    })
  }

  function geminiDetect (sample) {
    return geminiRequest('Identify the language of the following text. Reply with only its ISO 639-1 ' +
      'language code in lowercase and nothing else. Reply "unknown" when unsure.\n\n' + sample, false)
      .then(function (text) {
        return languageFromName(String(text).trim().split(/\s+/)[0] || '')
      })
  }

  function geminiTranslateBatch (items, target) {
    const lang = languageName(target)
    return geminiRequest('You are a translation engine. Translate every string of the JSON array below into ' +
      lang + '. Keep inline markdown, code, URLs and numbers intact. If a string is already in ' + lang +
      ', return it unchanged. Reply with only a JSON array of the same length and order, nothing else.\n\n' +
      JSON.stringify(items), true).then(function (text) {
      const arr = parseJsonArray(text)
      if (!arr) throw new Error('Gemini did not answer with a JSON array')
      return arr
    })
  }

  function parseJsonArray (raw) {
    let text = String(raw == null ? '' : raw).trim()
    text = text.replace(/^```[a-zA-Z]*\s*/, '').replace(/```\s*${'$'}/, '').trim()
    try {
      const parsed = JSON.parse(text)
      if (Array.isArray(parsed)) return parsed
      if (parsed && Array.isArray(parsed.t)) return parsed.t
      if (parsed && Array.isArray(parsed.translations)) return parsed.translations
      return null
    } catch (e) {}
    const start = text.indexOf('[')
    const end = text.lastIndexOf(']')
    if (start >= 0 && end > start) {
      try {
        const arr = JSON.parse(text.slice(start, end + 1))
        if (Array.isArray(arr)) return arr
      } catch (e) {}
    }
    return null
  }

  // ---- engine dispatch --------------------------------------------------------

  function detectLanguage (sample, target) {
    if (settings.provider === 'openai') return openaiDetect(sample)
    if (settings.provider === 'gemini') return geminiDetect(sample)
    return googleDetect(sample, target)
  }

  function translateBlocks (blocks, target) {
    if (settings.provider === 'openai') return llmTranslateBlocks(blocks, target, openaiTranslateBatch)
    if (settings.provider === 'gemini') return llmTranslateBlocks(blocks, target, geminiTranslateBatch)
    return googleTranslateBlocks(blocks, target)
  }

  function googleTranslateBlocks (blocks, target) {
    const results = new Array(blocks.length).fill(null)
    let next = 0
    let failure = null
    function worker () {
      if (next >= blocks.length) return Promise.resolve()
      const index = next
      next++
      const key = 'google|' + target + '|' + blocks[index]
      if (cache.has(key)) {
        results[index] = cache.get(key)
        return worker()
      }
      return googleTranslate(blocks[index], target).then(function (out) {
        if (typeof out === 'string' && out.length > 0) {
          results[index] = out
          setCache(key, out)
        }
        return worker()
      }, function (err) {
        if (!failure) failure = err
        return worker()
      })
    }
    const workers = []
    for (let i = 0; i < 4; i++) workers.push(worker())
    return Promise.all(workers).then(function () {
      if (failure && results.every(function (x) { return x == null })) throw failure
      return results
    })
  }

  function llmTranslateBlocks (blocks, target, batchFn) {
    const results = new Array(blocks.length).fill(null)
    const misses = []
    for (let i = 0; i < blocks.length; i++) {
      const key = settings.provider + '|' + target + '|' + blocks[i]
      if (cache.has(key)) results[i] = cache.get(key)
      else misses.push(i)
    }
    let at = 0
    function nextBatch () {
      if (at >= misses.length) return Promise.resolve()
      const indices = []
      let chars = 0
      while (at < misses.length && indices.length < BATCH_ITEMS) {
        const text = blocks[misses[at]]
        if (indices.length > 0 && chars + text.length > BATCH_CHARS) break
        indices.push(misses[at])
        chars += text.length
        at++
      }
      const items = indices.map(function (i) { return blocks[i] })
      return batchFn(items, target).then(function (out) {
        if (Array.isArray(out) && out.length === items.length) {
          for (let j = 0; j < indices.length; j++) {
            const value = typeof out[j] === 'string' ? out[j] : ''
            if (value) {
              results[indices[j]] = value
              setCache(settings.provider + '|' + target + '|' + items[j], value)
            }
          }
        }
        return nextBatch()
      })
    }
    return nextBatch().then(function () { return results })
  }

  // ---- DOM ------------------------------------------------------------------

  function isTranslatableNode (node) {
    const text = node.nodeValue
    if (!text) return false
    const trimmed = text.trim()
    if (trimmed.length < 2) return false
    if (!/\p{L}/u.test(trimmed)) return false
    if (/^(https?:\/\/|www\.)/i.test(trimmed)) return false
    if (/^[0-9a-f]{7,40}${'$'}/i.test(trimmed)) return false
    let el = node.parentElement
    while (el) {
      if (SKIP_TAGS[el.tagName]) return false
      if (el.id === 'gh-tr-bar' || el.id === 'gh-tr-panel') return false
      el = el.parentElement
    }
    return true
  }

  function collectNodes (root) {
    const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null)
    const out = []
    let node
    while ((node = walker.nextNode())) {
      if (originals.has(node)) continue
      if (isTranslatableNode(node)) out.push(node)
    }
    return out
  }

  function keepWhitespace (original, translated) {
    const match = /^(\s*)([\s\S]*?)(\s*)${'$'}/.exec(original)
    if (!match) return translated
    return match[1] + String(translated).trim() + match[3]
  }

  function restoreOriginals (content) {
    if (!content) return
    const walker = document.createTreeWalker(content, NodeFilter.SHOW_TEXT, null)
    const nodes = []
    let node
    while ((node = walker.nextNode())) nodes.push(node)
    for (let i = 0; i < nodes.length; i++) {
      if (originals.has(nodes[i])) {
        nodes[i].nodeValue = originals.get(nodes[i])
        originals.delete(nodes[i])
      }
    }
  }

  function updateHeight () {
    try {
      if (window.github && typeof window.github._updateHeight === 'function') {
        window.github._updateHeight()
      }
    } catch (e) {}
  }

  // ---- translation driver ----------------------------------------------------

  function translateCurrentPage () {
    if (!settings.enabled) return Promise.resolve()
    const content = document.getElementById('content')
    if (!content) return Promise.resolve()
    const gen = ++generation
    const nodes = collectNodes(content)
    if (nodes.length === 0) {
      translatedFrom = ''
      lastMessage = ''
      renderStatus()
      return Promise.resolve()
    }
    const target = targetLanguage()
    const sample = nodes.map(function (n) { return n.nodeValue.trim() }).join(' ').slice(0, 800)
    const byScript = detectScript(sample)
    lastError = ''
    lastMessage = ''
    busy = true
    renderStatus()

    // A script named locally settles the language with no network call. Otherwise ask the
    // engine; if that request fails, still try to translate (the engine auto-detects too).
    const detect = byScript
      ? Promise.resolve(byScript)
      : detectLanguage(sample.slice(0, GOOGLE_SAMPLE), target).catch(function () { return '' })

    return detect.then(function (detected) {
      if (gen !== generation) return null
      if (detected && sameLanguage(detected, target)) {
        translatedFrom = ''
        lastMessage = 'Already in ' + languageName(target)
        return null
      }
      translatedFrom = detected || ''
      const texts = nodes.map(function (n) { return n.nodeValue })
      return translateBlocks(texts, target).then(function (results) {
        if (gen !== generation) return null
        let changed = 0
        for (let i = 0; i < nodes.length; i++) {
          const value = results[i]
          if (typeof value !== 'string' || value.length === 0) continue
          const node = nodes[i]
          if (!node.parentNode) continue
          const original = texts[i]
          const translated = keepWhitespace(original, value)
          if (translated && translated !== original) {
            if (!originals.has(node)) originals.set(node, original)
            node.nodeValue = translated
            changed++
          }
        }
        if (changed > 0) {
          lastMessage = translatedFrom
            ? 'Translated from ' + languageName(translatedFrom)
            : 'Translated'
          updateHeight()
        } else {
          lastMessage = translatedFrom ? 'Translated from ' + languageName(translatedFrom) : 'Translated'
        }
        return null
      })
    }).catch(function (err) {
      if (gen !== generation) return
      let message = err && err.message ? err.message : String(err)
      if (settings.provider === 'google' && /network error|unreachable/i.test(message)) {
        message += ' (Google Translate unreachable - pick OpenAI or Gemini in the 文A settings)'
      }
      lastError = message
      lastMessage = ''
    }).then(function () {
      if (gen !== generation) return
      busy = false
      renderStatus()
    })
  }

  function refresh () {
    const content = document.getElementById('content')
    if (!content) return
    const native = nativeEnabled()
    if (native !== null) settings.enabled = native
    if (settings.enabled) {
      translateCurrentPage()
    } else {
      generation++
      restoreOriginals(content)
      translatedFrom = ''
      lastMessage = ''
      lastError = ''
      busy = false
      renderStatus()
      updateHeight()
    }
  }

  // ---- in-page settings UI ---------------------------------------------------

  const CSS = [
    '#gh-tr-bar,#gh-tr-panel{--gt-bg:#ffffff;--gt-fg:#1f2328;--gt-dim:#57606a;',
    '--gt-border:#d0d7de;--gt-field:#ffffff;--gt-accent:#0969da;color-scheme:light}',
    'html[data-color-mode="dark"] #gh-tr-bar,html[data-color-mode="dark"] #gh-tr-panel{',
    '--gt-bg:#161b22;--gt-fg:#e6edf3;--gt-dim:#9198a1;--gt-border:#30363d;',
    '--gt-field:#0d1117;--gt-accent:#58a6ff;color-scheme:dark}',
    '#gh-tr-bar{display:flex;align-items:center;justify-content:flex-end;gap:8px;',
    'padding:4px 8px;font:12px -apple-system-body,system-ui,sans-serif;line-height:1.2;color:var(--gt-fg)}',
    '#gh-tr-bar .gh-tr-status{color:var(--gt-dim);overflow:hidden;',
    'text-overflow:ellipsis;white-space:nowrap;flex:1;text-align:right}',
    '#gh-tr-bar button{border:1px solid var(--gt-border);background:transparent;',
    'color:var(--gt-accent);border-radius:999px;padding:2px 9px;font:inherit;cursor:pointer}',
    '#gh-tr-panel{border:1px solid var(--gt-border);border-radius:10px;margin:4px 8px 10px;',
    'padding:10px;font:13px -apple-system-body,system-ui,sans-serif;',
    'color:var(--gt-fg);background:var(--gt-bg)}',
    '#gh-tr-panel label{display:block;margin:8px 0;color:var(--gt-fg)}',
    '#gh-tr-panel input[type=text],#gh-tr-panel input[type=password],#gh-tr-panel input[type=url],',
    '#gh-tr-panel select{display:block;width:100%;box-sizing:border-box;margin-top:4px;padding:7px 8px;',
    'border-radius:6px;border:1px solid var(--gt-border);background:var(--gt-field);',
    'color:var(--gt-fg);font:inherit;color-scheme:inherit}',
    '#gh-tr-panel input[type=checkbox]{accent-color:var(--gt-accent)}',
    '#gh-tr-panel option{background:var(--gt-field);color:var(--gt-fg)}',
    '#gh-tr-panel .gh-tr-row{display:flex;gap:8px;align-items:center;margin-top:10px}',
    '#gh-tr-panel .gh-tr-note{color:var(--gt-dim);font-size:12px;margin-top:6px;word-break:break-word}',
    '#gh-tr-panel button{border:1px solid var(--gt-border);background:transparent;color:var(--gt-accent);',
    'border-radius:6px;padding:6px 12px;font:inherit;cursor:pointer}'
  ].join('')

  function ensureUi () {
    if (document.getElementById('gh-tr-bar')) return
    const style = document.createElement('style')
    style.id = 'gh-tr-style'
    style.textContent = CSS
    document.head.appendChild(style)

    const bar = document.createElement('div')
    bar.id = 'gh-tr-bar'
    bar.innerHTML =
      '<span class="gh-tr-status" id="gh-tr-status"></span>' +
      '<button type="button" id="gh-tr-button" aria-label="Translate settings">文A</button>'
    document.body.insertBefore(bar, document.body.firstChild)

    const panel = document.createElement('div')
    panel.id = 'gh-tr-panel'
    panel.style.display = 'none'
    let options = '<option value="">Device language (' + languageName(deviceLanguage()) + ')</option>'
    for (let i = 0; i < LANGUAGES.length; i++) {
      options += '<option value="' + LANGUAGES[i][0] + '">' + LANGUAGES[i][1] + ' (' + LANGUAGES[i][0] + ')</option>'
    }
    panel.innerHTML =
      '<label><input type="checkbox" id="gh-tr-on"> Translate pages automatically</label>' +
      '<label>Target language<select id="gh-tr-target">' + options + '</select></label>' +
      '<label>Engine<select id="gh-tr-provider">' +
        '<option value="google">Google Translate (no key)</option>' +
        '<option value="openai">OpenAI</option>' +
        '<option value="gemini">Gemini</option>' +
      '</select></label>' +
      '<label id="gh-tr-key-label">API key<input type="password" id="gh-tr-key" autocomplete="off" spellcheck="false"></label>' +
      '<label id="gh-tr-model-label">Model<input type="text" id="gh-tr-model" spellcheck="false"></label>' +
      '<label id="gh-tr-endpoint-label">OpenAI-compatible base URL<input type="url" id="gh-tr-endpoint" spellcheck="false"></label>' +
      '<div class="gh-tr-row"><button type="button" id="gh-tr-save">Save</button>' +
      '<button type="button" id="gh-tr-close">Close</button></div>' +
      '<div class="gh-tr-note" id="gh-tr-note"></div>'
    document.body.insertBefore(panel, bar.nextSibling)

    document.getElementById('gh-tr-button').addEventListener('click', function () {
      const open = panel.style.display === 'none'
      panel.style.display = open ? 'block' : 'none'
      if (open) syncPanel()
    })
    document.getElementById('gh-tr-close').addEventListener('click', function () {
      panel.style.display = 'none'
    })
    document.getElementById('gh-tr-provider').addEventListener('change', syncPanelVisibility)
    document.getElementById('gh-tr-save').addEventListener('click', function () {
      const provider = document.getElementById('gh-tr-provider').value
      const target = document.getElementById('gh-tr-target').value
      settings.enabled = document.getElementById('gh-tr-on').checked
      settings.target = target
      settings.provider = provider
      settings.apiKey = document.getElementById('gh-tr-key').value.trim()
      settings.model = document.getElementById('gh-tr-model').value.trim()
      settings.endpoint = document.getElementById('gh-tr-endpoint').value.trim()
      saveSettings()
      panel.style.display = 'none'
      refresh()
    })
    syncPanel()
  }

  function syncPanel () {
    document.getElementById('gh-tr-on').checked = !!settings.enabled
    document.getElementById('gh-tr-target').value = normLang(settings.target)
    document.getElementById('gh-tr-provider').value = settings.provider
    document.getElementById('gh-tr-key').value = settings.apiKey || ''
    document.getElementById('gh-tr-model').value = settings.model || ''
    document.getElementById('gh-tr-endpoint').value = settings.endpoint || ''
    syncPanelVisibility()
  }

  function syncPanelVisibility () {
    const provider = document.getElementById('gh-tr-provider').value
    const needsKey = provider !== 'google'
    document.getElementById('gh-tr-key-label').style.display = needsKey ? 'block' : 'none'
    document.getElementById('gh-tr-model-label').style.display = needsKey ? 'block' : 'none'
    document.getElementById('gh-tr-endpoint-label').style.display = provider === 'openai' ? 'block' : 'none'
    const model = document.getElementById('gh-tr-model')
    model.placeholder = provider === 'gemini' ? 'gemini-2.0-flash' : 'gpt-4o-mini'
    document.getElementById('gh-tr-note').textContent = needsKey
      ? 'The API key is saved on this device only.'
      : 'Uses the public Google Translate endpoint - no key needed.'
    renderStatus()
  }

  function renderStatus () {
    const status = document.getElementById('gh-tr-status')
    const note = document.getElementById('gh-tr-note')
    if (!status) return
    let text = ''
    if (settings.enabled) {
      if (busy) text = 'Translating…'
      else if (lastError) text = 'Translation failed: ' + lastError
      else if (lastMessage) text = lastMessage
    }
    status.textContent = text
    if (note && lastError) note.textContent = lastError
  }

  // ---- hook ------------------------------------------------------------------

  if (typeof GitHub !== 'undefined' && GitHub.prototype && typeof GitHub.prototype._didLoad === 'function') {
    const originalDidLoad = GitHub.prototype._didLoad
    GitHub.prototype._didLoad = function () {
      const result = originalDidLoad.apply(this, arguments)
      try {
        ensureUi()
        refresh()
      } catch (e) {}
      return result
    }
  }
})()

"""
