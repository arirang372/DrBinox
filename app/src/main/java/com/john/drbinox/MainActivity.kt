package com.john.drbinox

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = ""
        }
        ViewCompat.setOnApplyWindowInsetsListener(toolbar) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top)
            insets
        }

        webView = findViewById(R.id.webView)
        ViewCompat.setOnApplyWindowInsetsListener(webView) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(bottom = bars.bottom)
            insets
        }
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url.toString()

                // Block non-web schemes (intent://, etc.)
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    return true
                }

                if (isAllowedUrl(url)) {
                    return false // let the WebView load it
                }

                // Outside the channel — block and notify
                Toast.makeText(
                    this@MainActivity,
                    "Only Peekaboo Kidz content is available in this app.",
                    Toast.LENGTH_SHORT
                ).show()
                return true
            }
        }
        webView.webChromeClient = WebChromeClient()
        webView.loadUrl("https://www.youtube.com/@Peekaboo_Kidz")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    moveTaskToBack(true)
                }
            }
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            moveTaskToBack(true)
        }
        return true
    }

    private fun isAllowedUrl(url: String): Boolean {
        val lower = url.lowercase()
        // Must be a YouTube domain — block everything else entirely
        if (!lower.contains("youtube.com")) return false
        // Block search results pages
        if (lower.contains("youtube.com/results")) return false
        // Block explicit navigation to any other channel handle
        if (lower.contains("youtube.com/@") && !lower.contains("youtube.com/@peekaboo_kidz")) return false
        // Allow all other YouTube paths (channel pages, watch, internal SPA routes, etc.)
        return true
    }
}
