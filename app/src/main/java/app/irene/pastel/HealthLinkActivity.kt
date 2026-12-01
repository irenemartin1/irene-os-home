package app.irene.pastel

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

/**
 * One-tap health sync: Irene OS (Settings → Health sync → "Connect this phone") opens
 * ireneos://health?key=… — the key is saved, Health Connect asks for permission once, and the first sync runs.
 * No copying or pasting.
 */
class HealthLinkActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val key = intent?.data?.getQueryParameter("key").orEmpty().trim()
        if (key.length < 16) { toast("that link is missing the key. Make a new one in Irene OS"); finish(); return }
        when (HealthSync.availability(this)) {
            1 -> { toast("install / update Health Connect, then tap Connect again ♡"); HealthSync.openStore(this); finish(); return }
            2 -> { toast("Health Connect isn't available on this phone"); finish(); return }
        }
        HealthSync.setKey(this, key)
        HealthSync.requestPermissions(this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == HealthSync.REQUEST_CODE) {
            toast("connected ♡ syncing your health data…")
            HealthSync.sync(this) { _, msg -> runOnUiThread { toast(msg) } }
            finish()
        }
    }

    private fun toast(t: String) = Toast.makeText(applicationContext, t, Toast.LENGTH_LONG).show()
}
