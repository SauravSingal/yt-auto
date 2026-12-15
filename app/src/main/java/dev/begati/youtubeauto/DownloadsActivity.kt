package dev.begati.youtubeauto

import android.app.Activity
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView

/**
 * Phone "Baixados" screen (spec offline-download): space used on top; every download, newest first, with thumbnail,
 * title, MB and state; "Apagar" on each, "Tentar de novo" on failed ones. Framework views, no AppCompat.
 * ponytail: re-reads the list every second while open (states change live); a listener if it ever shows up in a profile.
 */
class DownloadsActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private val thumbs = HashMap<String, android.graphics.Bitmap?>()
    private lateinit var total: TextView
    private lateinit var rows: ArrayAdapter<Download>
    private val tick = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 1_000)
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTitle(R.string.dl_title)
        actionBar?.setDisplayHomeAsUpEnabled(true)
        total = TextView(this).apply {
            setPadding(dp(16), dp(12), dp(16), dp(12))
            textSize = 16f
        }
        rows = object : ArrayAdapter<Download>(this, 0) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup) = row(getItem(position)!!)
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(total)
            addView(ListView(this@DownloadsActivity).apply { adapter = rows }, LinearLayout.LayoutParams(-1, -1))
        })
    }

    override fun onResume() {
        super.onResume()
        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tick)
    }

    override fun onNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun refresh() {
        // A finished video whose file vanished leaves the list (and the total) for good, its thumbnail with it.
        val exists = { id: String -> downloadFile(this, id).exists() }
        val list = loadDownloads(this).let { all -> withFiles(all, exists).also { kept -> (all - kept.toSet()).forEach { deleteDownload(this, it.id) } } }
            .sortedByDescending { it.addedAt }
        total.text = getString(R.string.dl_total, totalMb(list))
        rows.clear()
        rows.addAll(list)
    }

    private fun row(d: Download): View {
        // Size: the finished file, or what the .part files hold so far.
        val bytes = if (d.state == State.DONE) d.bytes
            else downloadFile(this, d.id, "video.part").length() + downloadFile(this, d.id, "audio.part").length()
        val status = statusLabel(d) { id, arg -> getString(id, arg) }
        val text = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = d.title.ifEmpty { d.id }
                textSize = 16f
                maxLines = 2
            })
            addView(TextView(context).apply { text = getString(R.string.dl_size, mb(bytes), status) })
            addView(LinearLayout(context).apply {
                if (d.state == State.FAILED) addView(button(R.string.dl_retry) {
                    updateDownloads(this@DownloadsActivity) { retry(it, d.id, System.currentTimeMillis()) }
                    startDownloads(this@DownloadsActivity)
                })
                addView(button(R.string.dl_delete) { deleteDownload(this@DownloadsActivity, d.id) })
            })
        }
        return LinearLayout(this).apply {
            setPadding(dp(16), dp(8), dp(16), dp(8))
            gravity = Gravity.CENTER_VERTICAL
            addView(ImageView(context).apply {
                setImageBitmap(thumbs.getOrPut(d.id) { BitmapFactory.decodeFile(downloadFile(context, d.id, "jpg").path) })
                scaleType = ImageView.ScaleType.CENTER_CROP
            }, LinearLayout.LayoutParams(dp(128), dp(72)).apply { marginEnd = dp(12) })
            addView(text, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }

    private fun button(label: Int, click: () -> Unit) = Button(this, null, android.R.attr.borderlessButtonStyle).apply {
        setText(label)
        setOnClickListener {
            click()
            refresh()
        }
    }
}
