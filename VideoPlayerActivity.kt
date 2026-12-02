package com.personal.tempgallery

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.personal.tempgallery.databinding.ActivityVideoPlayerBinding

class VideoPlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoPlayerBinding
    private val handler = Handler(Looper.getMainLooper())
    private var dragging = false
    private var fullscreen = false
    private var landscapeVideo = false
    private var resumePosition = 0

    private val ticker = object : Runnable {
        override fun run() {
            if (!dragging && binding.video.duration > 0) {
                val pos = binding.video.currentPosition
                binding.seek.progress = pos
                binding.position.text = format(pos)
            }
            updatePlayIcon()
            handler.postDelayed(this, 250)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val items = SessionStore.list(video = true)
        val index = intent.getIntExtra(MainActivity.EXTRA_POSITION, 0)
        if (index !in items.indices) {
            finish()
            return
        }
        fullscreen = savedInstanceState?.getBoolean(KEY_FULLSCREEN, false) ?: false
        resumePosition = savedInstanceState?.getInt(KEY_POSITION, 0) ?: 0

        binding.video.setVideoURI(items[index].uri)
        binding.video.setOnPreparedListener { mp ->
            landscapeVideo = mp.videoWidth >= mp.videoHeight
            binding.seek.max = binding.video.duration
            binding.duration.text = format(binding.video.duration)
            if (resumePosition > 0) binding.video.seekTo(resumePosition)
            binding.video.start()
            applyFullscreen()
        }
        binding.video.setOnCompletionListener { updatePlayIcon() }
        binding.video.setOnErrorListener { _, _, _ ->
            Toast.makeText(this, R.string.cannot_open, Toast.LENGTH_SHORT).show()
            finish()
            true
        }

        binding.playPause.setOnClickListener {
            if (binding.video.isPlaying) {
                binding.video.pause()
            } else {
                // Restart from the beginning if the video has finished.
                if (binding.video.duration > 0 &&
                    binding.video.currentPosition >= binding.video.duration - 200
                ) {
                    binding.video.seekTo(0)
                }
                binding.video.start()
            }
            updatePlayIcon()
        }

        binding.seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    binding.position.text = format(progress)
                    binding.video.seekTo(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                dragging = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                dragging = false
            }
        })

        binding.fullscreen.setOnClickListener {
            fullscreen = !fullscreen
            applyFullscreen()
        }

        // Tap the video to show or hide the controls.
        binding.video.setOnClickListener {
            binding.controls.visibility =
                if (binding.controls.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (fullscreen) {
                    fullscreen = false
                    applyFullscreen()
                } else {
                    finish()
                }
            }
        })

        applyFullscreen()
    }

    private fun applyFullscreen() {
        val controller = WindowCompat.getInsetsController(window, binding.root)
        if (fullscreen) {
            if (landscapeVideo) {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            binding.fullscreen.setImageResource(R.drawable.ic_fullscreen_exit)
        } else {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller.show(WindowInsetsCompat.Type.systemBars())
            binding.fullscreen.setImageResource(R.drawable.ic_fullscreen)
        }
    }

    private fun updatePlayIcon() {
        val playing = binding.video.isPlaying
        binding.playPause.setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
        binding.playPause.contentDescription =
            getString(if (playing) R.string.pause else R.string.play)
    }

    private fun format(ms: Int): String {
        val totalSeconds = ms / 1000
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    override fun onStart() {
        super.onStart()
        handler.post(ticker)
    }

    override fun onStop() {
        super.onStop()
        handler.removeCallbacks(ticker)
        if (binding.video.isPlaying) binding.video.pause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_FULLSCREEN, fullscreen)
        outState.putInt(KEY_POSITION, binding.video.currentPosition)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(ticker)
        binding.video.stopPlayback()
    }

    companion object {
        private const val KEY_FULLSCREEN = "fullscreen"
        private const val KEY_POSITION = "position_ms"
    }
}
