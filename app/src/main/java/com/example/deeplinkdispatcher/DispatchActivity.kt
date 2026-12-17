package com.example.deeplinkdispatcher

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast

class DispatchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dispatch(intent?.data)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatch(intent.data)
    }

    private fun dispatch(uri: Uri?) {
        val packageName = uri?.pathSegments?.firstOrNull()
            ?.takeIf { it.isNotBlank() && it.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) }

        if (uri?.scheme != "dispatcher" || uri.host != "open" || packageName == null) {
            showError("Invalid link. Expected dispatcher://open/package.name")
            return
        }

        try {
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent == null) {
                showError("App not installed or has no launcher activity: $packageName")
                return
            }
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
            finish()
        } catch (_: ActivityNotFoundException) {
            showError("Cannot launch: $packageName")
        } catch (_: SecurityException) {
            showError("Launch not permitted: $packageName")
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
