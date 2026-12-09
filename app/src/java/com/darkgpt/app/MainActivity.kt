package com.darkgpt.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ProgressBar
import android.widget.Button
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewStartUpConfig
import androidx.webkit.WebViewStartUpResult
import androidx.webkit.WebViewStartupException
import androidx.webkit.WebViewOutcomeReceiver
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private val website = "https://darkgptt.vercel.app"
    private lateinit var root: FrameLayout
    private var webView: WebView? = null

    private val executor = Executors.newSingleThreadExecutor()
    private var initialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        showSplash()
        initializeWebView()
    }

    private fun showSplash() {
        root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 30, 30, 30)
        }

        val logo = TextView(this).apply {
            text = "D"
            textSize = 64f
            setTextColor(Color.RED)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val title = TextView(this).apply {
            text = "DARK GPT"
            textSize = 28f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "SECRET AI SYSTEM"
            textSize = 11f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }

        val progress = ProgressBar(this).apply {
            indeterminateTintList =
                android.content.res.ColorStateList.valueOf(Color.RED)
        }

        val loading = TextView(this).apply {
            text = "Initializing Dark GPT"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        layout.addView(logo)
        layout.addView(title)
        layout.addView(subtitle)

        layout.addView(
            progress,
            LinearLayout.LayoutParams(
                50,
                50
            ).apply {
                topMargin = 45
            }
        )

        layout.addView(
            loading,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 15
            }
        )

        root.addView(
            layout,
            FrameLayout.LayoutParams(
                -1,
                -1
            )
        )

        setContentView(root)
    }

    private fun initializeWebView() {

        val config = WebViewStartUpConfig.Builder(executor)
            .build()

        WebViewCompat.startUpWebView(
            applicationContext,
            config,
            object : WebViewOutcomeReceiver<
                WebViewStartUpResult,
                WebViewStartupException
            > {

                override fun onResult(result: WebViewStartUpResult) {
                    runOnUiThread {
                        setupWebView()
                    }
                }

                override fun onError(error: WebViewStartupException) {
                    Log.e("DarkGPT", "WebView startup failed", error)

                    runOnUiThread {
                        showError(
                            "WebView initialization failed.\nPlease update Android System WebView."
                        )
                    }
                }
            }
        )
    }

    private fun setupWebView() {

        if (isFinishing || initialized) return

        initialized = true

        try {
            val browser = WebView(this)
            webView = browser

            browser.setBackgroundColor(Color.BLACK)

            browser.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                loadsImagesAutomatically = true
                cacheMode = WebSettings.LOAD_DEFAULT
                javaScriptCanOpenWindowsAutomatically = true
                setSupportMultipleWindows(false)
                mixedContentMode =
                    WebSettings.MIXED_CONTENT_NEVER_ALLOW
                allowFileAccess = false
                allowContentAccess = false
            }

            browser.webViewClient = object : WebViewClient() {

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {

                    val uri = request?.url ?: return false
                    val host = uri.host ?: return false

                    if (
                        host == "darkgptt.vercel.app" ||
                        host.endsWith(".vercel.app")
                    ) {
                        return false
                    }

                    try {
                        startActivity(
                            Intent(Intent.ACTION_VIEW, uri)
                        )
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            "Cannot open link",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    return true
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        Log.e(
                            "DarkGPT",
                            "Website error: ${error?.description}"
                        )
                    }
                }
            }

            browser.webChromeClient = WebChromeClient()

            root.removeAllViews()

            root.addView(
                browser,
                FrameLayout.LayoutParams(-1, -1)
            )

            browser.loadUrl(website)

        } catch (e: Exception) {
            Log.e("DarkGPT", "WebView error", e)
            showError("Unable to start Dark GPT: ${e.message}")
        }
    }

    private fun showError(message: String) {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 30, 30, 30)
        }

        val title = TextView(this).apply {
            text = "DARK GPT"
            textSize = 26f
            setTextColor(Color.RED)
            gravity = Gravity.CENTER
        }

        val error = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val retry = Button(this).apply {
            text = "RETRY"
            setOnClickListener {
                initialized = false
                showSplash()
                initializeWebView()
            }
        }

        layout.addView(title)
        layout.addView(error)
        layout.addView(retry)

        root.removeAllViews()

        root.addView(
            layout,
            FrameLayout.LayoutParams(-1, -1)
        )

        setContentView(root)
    }

    override fun onBackPressed() {
        val browser = webView

        if (browser != null && browser.canGoBack()) {
            browser.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        webView?.stopLoading()
        webView?.destroy()
        webView = null

        executor.shutdown()
        super.onDestroy()
    }
}
