package com.darkgpt.app

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import android.widget.Toast
import android.app.DownloadManager
import android.net.Uri
import android.content.Context
import android.content.Intent
import android.os.Environment

class MainActivity : Activity() {

    private lateinit var root: FrameLayout
    private lateinit var webView: WebView

    private val website = "https://darkgptt.vercel.app"

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        showSplash()

        handler.postDelayed({
            loadWebsite()
        }, 1800)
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
            setTextColor(Color.rgb(255, 35, 35))
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
        }

        val title = TextView(this).apply {
            text = "DARK GPT"
            textSize = 28f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "SECRET AI SYSTEM"
            textSize = 11f
            letterSpacing = 0.3f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }

        val loading = ProgressBar(this).apply {
            indeterminateTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.rgb(255, 35, 35)
                )
        }

        val initializing = TextView(this).apply {
            text = "Initializing Dark GPT"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        layout.addView(logo)
        layout.addView(title)

        layout.addView(
            subtitle,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 45
            }
        )

        layout.addView(loading)

        layout.addView(
            initializing,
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
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)
    }

    private fun loadWebsite() {

        webView = WebView(this)

        webView.setBackgroundColor(Color.BLACK)

        val settings = webView.settings

        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.javaScriptCanOpenWindowsAutomatically = true
        settings.setSupportMultipleWindows(false)
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.allowFileAccess = false
        settings.allowContentAccess = false

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {

                val url = request?.url ?: return false
                val host = url.host ?: return false

                if (
                    host == "darkgptt.vercel.app" ||
                    host.endsWith(".vercel.app")
                ) {
                    return false
                }

                try {
                    startActivity(
                        Intent(Intent.ACTION_VIEW, url)
                    )
                } catch (e: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        "Cannot open this link",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                return true
            }
        }

        webView.webChromeClient = WebChromeClient()

        webView.setDownloadListener {
            url, userAgent, contentDisposition, mimeType, _ ->

            try {
                val request = DownloadManager.Request(Uri.parse(url))

                request.setMimeType(mimeType)

                request.addRequestHeader(
                    "User-Agent",
                    userAgent
                )

                request.setTitle(
                    "Dark GPT Download"
                )

                request.setDescription(
                    "Downloading file..."
                )

                request.setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )

                request.setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "DarkGPT.apk"
                )

                val manager = getSystemService(
                    Context.DOWNLOAD_SERVICE
                ) as DownloadManager

                manager.enqueue(request)

                Toast.makeText(
                    this,
                    "Download started",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Download failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        root.removeAllViews()

        root.addView(
            webView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)

        webView.loadUrl(website)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {

        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)

        if (::webView.isInitialized) {
            webView.destroy()
        }

        super.onDestroy()
    }
}
