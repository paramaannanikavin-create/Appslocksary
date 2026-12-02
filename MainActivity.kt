package com.personal.tempgallery

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.tabs.TabLayout
import com.personal.tempgallery.databinding.ActivityMainBinding
import kotlin.math.max

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MediaAdapter
    private var showingVideos = false
    private var spanCount = 3

    // System Photo Picker: returns URIs with temporary read access to only the
    // items chosen. No storage permission is needed and nothing is copied.
    private val photoPicker =
        registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
            if (uris.isNotEmpty()) {
                SessionStore.add(uris, video = false)
                refresh()
            }
        }

    private val videoPicker =
        registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
            if (uris.isNotEmpty()) {
                SessionStore.add(uris, video = true)
                refresh()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showingVideos = savedInstanceState?.getBoolean(KEY_VIDEOS, false) ?: false

        val widthDp = resources.displayMetrics.widthPixels / resources.displayMetrics.density
        spanCount = max(3, (widthDp / 120f).toInt())

        adapter = MediaAdapter(
            thumbSizePx = { resources.displayMetrics.widthPixels / spanCount },
            onClick = { position -> openViewer(position) }
        )
        binding.grid.layoutManager = GridLayoutManager(this, spanCount)
        binding.grid.adapter = adapter
        binding.grid.setHasFixedSize(true)

        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_photos), !showingVideos)
        binding.tabs.addTab(binding.tabs.newTab().setText(R.string.tab_videos), showingVideos)
        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                showingVideos = tab.position == 1
                refresh()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        binding.add.setOnClickListener {
            if (showingVideos) {
                videoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            } else {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        }

        refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_VIDEOS, showingVideos)
    }

    private fun refresh() {
        val items = SessionStore.list(showingVideos)
        adapter.submit(items)
        binding.add.setText(if (showingVideos) R.string.add_videos else R.string.add_photos)
        binding.empty.setText(if (showingVideos) R.string.empty_videos else R.string.empty_photos)
        binding.empty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openViewer(position: Int) {
        val target = if (showingVideos) VideoPlayerActivity::class.java
        else PhotoViewerActivity::class.java
        startActivity(Intent(this, target).putExtra(EXTRA_POSITION, position))
    }

    override fun onDestroy() {
        super.onDestroy()
        // Closing the app (not just rotating) wipes every trace of the session.
        if (isFinishing) TempCleanup.clearAll(this)
    }

    companion object {
        const val EXTRA_POSITION = "position"
        private const val KEY_VIDEOS = "showing_videos"
    }
}
