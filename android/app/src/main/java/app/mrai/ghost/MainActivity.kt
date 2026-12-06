package app.mrai.ghost

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.net.HttpURLConnection
import java.net.URL
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import app.mrai.ghost.databinding.ActivityMainBinding
import org.json.JSONObject

/**
 * Proj Ghost v1.0.7 — WhatsApp ban checker, Ghost theme.
 *
 * The whole UI is a self-contained local web page
 * (android/app/src/main/assets/ghost/index.html) loaded in this WebView,
 * so it works offline. The checker calls go out over HTTPS from NATIVE
 * Kotlin (HttpURLConnection via GhostBridge.httpGet/httpPostJson) — NOT
 * as JS fetch() from the file:// page: a cross-origin fetch from a null
 * origin needs a CORS preflight, and both Baron (POST + JSON) and
 * Malvryx (custom X-API-Key header) trigger one, so on the phone both
 * checks died with "could not be reached" / "network error" while curl
 * worked. Native has no CORS/preflight, 15s timeouts, and a browser
 * User-Agent so Cloudflare error 1010 (bot-signature block) does not
 * eat the call.
 *
 * Checker honesty: API keys live in SharedPreferences
 * ("proj-ghost", keys "baron_key" / "malvryx_key") — on this phone only, never logged,
 * never committed. The web UI reads it through GhostBridge below.
 * With no key saved, the UI reports Unknown and never fakes a verdict.
 * Ban date / reason are only shown when the checker returns them, or
 * when this app itself first saw the number banned (local history,
 * also in SharedPreferences, key "history").
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val prefs by lazy { getSharedPreferences("proj-ghost", Context.MODE_PRIVATE) }

    /** JS bridge: the web UI's only way to reach SharedPreferences. */
    inner class GhostBridge {
        @JavascriptInterface
        fun getPref(key: String): String = prefs.getString(key, "") ?: ""

        @JavascriptInterface
        fun setPref(key: String, value: String) {
            prefs.edit().putString(key, value).apply()
        }

        @JavascriptInterface
        fun getVersion(): String = try {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.8"
        } catch (_: Exception) {
            "1.0.8"
        }

        /**
         * Built-in default Malvryx key (v1.0.3): injected at build time
         * from the MALVRYX_API_KEY Actions secret into BuildConfig.
         * Empty when the build had no secret. The web UI uses it only
         * when the user has saved no key of their own and has not
         * opted out in Settings.
         */
        @JavascriptInterface
        fun getDefaultKey(): String = try {
            BuildConfig.MALVRYX_API_KEY
        } catch (_: Exception) {
            ""
        }

        /**
         * Built-in default Baron key (v1.0.4): injected at build time
         * from the BARON_API_KEY Actions secret into BuildConfig.
         * Same rule as the Malvryx key: default only, overridable in
         * Settings, never shown on screen.
         */
        @JavascriptInterface
        fun getDefaultBaronKey(): String = try {
            BuildConfig.BARON_API_KEY
        } catch (_: Exception) {
            ""
        }

        /**
         * Smart paste (v1.0.7): the clipboard text for the JS parser.
         * JS clipboard from a file:// WebView is unreliable, so the app
         * reads it natively. "" when the clipboard is empty / not text.
         * Called only when the user taps PASTE (foreground), so the
         * Android 10+ background-clipboard restriction does not apply.
         */
        @JavascriptInterface
        fun getClipboardText(): String = try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = cm.primaryClip
            if (clip != null && clip.itemCount > 0) {
                clip.getItemAt(0)?.coerceToText(this@MainActivity)?.toString() ?: ""
            } else ""
        } catch (_: Exception) {
            ""
        }

        /**
         * Updater download (v1.0.7): the Settings CHECK FOR UPDATES flow
         * hands the release APK URL here; UpdateChecker downloads it and
         * opens the system installer. Only ever called from a user tap.
         */
        @JavascriptInterface
        fun downloadUpdate(apkUrl: String, version: String) {
            UpdateChecker.downloadAndInstall(
                this@MainActivity, UpdateChecker.Update(version, apkUrl, "")
            )
        }

        /**
         * Native HTTP for the checker calls (v1.0.5). Runs on the
         * WebView bridge thread, never the main thread. Returns
         * "<http status>\n<body>" — status 0 means no connection /
         * timeout / DNS failure. The browser User-Agent matters:
         * Cloudflare blocks bot-signature UAs on baron0.com with
         * error 1010, and HttpURLConnection's default UA is one.
         *
         * v1.0.8 — ASYNC variants (the ones JS actually uses now).
         * The sync methods above block the JS thread for the whole
         * call (up to 15s): that froze the checking screen in v1.0.6
         * and froze Settings when Mrai tapped CHECK FOR UPDATES in
         * v1.0.7 — the "Checking…" text could not even paint. The
         * async methods run the call on a background thread and call
         * back into JS (window.__ghostHttpDone) on the UI thread, so
         * the JS thread is never blocked and the UI stays alive.
         * The sync methods stay only as a fallback for a bridge
         * without the async ones.
         */
        @JavascriptInterface
        fun httpGet(url: String, authHeader: String, authValue: String): String =
            httpCall("GET", url, authHeader, authValue, null)

        @JavascriptInterface
        fun httpPostJson(url: String, authHeader: String, authValue: String, body: String): String =
            httpCall("POST", url, authHeader, authValue, body)

        @JavascriptInterface
        fun httpGetAsync(url: String, authHeader: String, authValue: String, callbackId: Int) {
            Thread {
                val res = httpCall("GET", url, authHeader, authValue, null)
                postHttpResult(callbackId, res)
            }.start()
        }

        @JavascriptInterface
        fun httpPostJsonAsync(url: String, authHeader: String, authValue: String, body: String, callbackId: Int) {
            Thread {
                val res = httpCall("POST", url, authHeader, authValue, body)
                postHttpResult(callbackId, res)
            }.start()
        }

        private fun postHttpResult(callbackId: Int, result: String) {
            val nl = result.indexOf('\n')
            val code = if (nl < 0) result else result.substring(0, nl)
            val body = if (nl < 0) "" else result.substring(nl + 1)
            val escaped = JSONObject.quote(body)
            runOnUiThread {
                binding.webView.evaluateJavascript(
                    "window.__ghostHttpDone && window.__ghostHttpDone($callbackId, $code, $escaped)",
                    null
                )
            }
        }

        private fun httpCall(
            method: String, urlStr: String,
            authHeader: String, authValue: String, body: String?
        ): String {
            return try {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = method
                    connectTimeout = 15000
                    readTimeout = 15000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 15; SM-A065F) AppleWebKit/537.36 " +
                        "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                    )
                    if (authHeader.isNotEmpty() && authValue.isNotEmpty()) {
                        setRequestProperty(authHeader, authValue)
                    }
                    if (body != null) {
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                    }
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                conn.disconnect()
                "$code\n$text"
            } catch (_: Exception) {
                "0\n"
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // v1.0.8: the native splash wears the same gene as the web UI —
        // same background, same serif, same texts. The texts are the
        // user's own custom header/footer when set in Settings (stored
        // in SharedPreferences by the web UI), otherwise the defaults.
        // It is only a curtain until the WebView paints; the web
        // onboarding overlay takes over from there with no visual jump.
        binding.splashTitle.text =
            prefs.getString("custom_header", "")?.takeIf { it.isNotBlank() } ?: "BAN BY MRAI"
        binding.splashSub.text =
            prefs.getString("custom_footer", "")?.takeIf { it.isNotBlank() }
                ?: "REVENGE CAN BE DELAYED BUT CAN'T BE FORGOTTEN — MRAI"

        binding.webView.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            // Dark from the first frame: a WebView defaults to white.
            setBackgroundColor(android.graphics.Color.parseColor("#060614"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            addJavascriptInterface(GhostBridge(), "GhostBridge")
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean = false // stay inside the app

                override fun onPageFinished(view: WebView, url: String) {
                    binding.splash.animate().alpha(0f).setDuration(500).withEndAction {
                        binding.splash.visibility = View.GONE
                    }
                }
            }
            loadUrl("file:///android_asset/ghost/index.html")
        }

        // v1.0.7: NO automatic update check. Updates are Settings-only —
        // the user taps CHECK FOR UPDATES; nothing phones home on launch.
        // UpdateChecker is still used for the manual download (bridge).

        // v1.0.8 — device back guard: Android back must NEVER close the
        // whole app from an inner page. The web UI owns the back stack
        // (window.__ghostHandleBack): it returns true when it navigated
        // somewhere (settings → input, result → input, checking →
        // cancel, pop-up/menu closed) and false ONLY on the home input
        // screen — that is the one place back exits the app.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                binding.webView.evaluateJavascript(
                    "(function(){ try { return window.__ghostHandleBack ? window.__ghostHandleBack() : false; } catch(e){ return false; } })()"
                ) { result ->
                    if (result != "true") {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })
    }
}
