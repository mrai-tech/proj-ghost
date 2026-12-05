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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import app.mrai.ghost.databinding.ActivityMainBinding

/**
 * Proj Ghost v1.0.4 — WhatsApp ban checker, Ghost theme.
 *
 * The whole UI is a self-contained local web page
 * (android/app/src/main/assets/ghost/index.html) loaded in this WebView,
 * so it works offline. Only the checker call itself goes out over HTTPS,
 * to the Malvryx wp-ban-checker API.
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
            packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.4"
        } catch (_: Exception) {
            "1.0.4"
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
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

        // --- Auto update check: silent unless an update exists ------------
        if (prefs.getBoolean("auto_update", true)) {
            UpdateChecker.check(this) { update ->
                if (update != null) showUpdateDialog(update)
            }
        }
    }

    private fun showUpdateDialog(update: UpdateChecker.Update) {
        AlertDialog.Builder(this)
            .setTitle("Update available — v${update.versionName}")
            .setMessage("A new Proj Ghost is out." + if (update.notes.isNotBlank()) "\n\n${update.notes}" else "")
            .setPositiveButton("Update") { _, _ -> UpdateChecker.downloadAndInstall(this, update) }
            .setNegativeButton("Later", null)
            .show()
    }

    override fun onBackPressed() {
        if (binding.webView.canGoBack()) binding.webView.goBack()
        else super.onBackPressed()
    }
}
