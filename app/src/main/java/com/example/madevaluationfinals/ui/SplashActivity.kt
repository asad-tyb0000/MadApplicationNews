package com.example.madevaluationfinals.ui

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.madevaluationfinals.R

class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val tvBreaking = findViewById<TextView>(R.id.tvBreaking)
        val tvName = findViewById<TextView>(R.id.tvNewspaperName)
        val tvTagline = findViewById<TextView>(R.id.tvTagline)
        val dividerTop = findViewById<View>(R.id.dividerTop)
        val dividerBottom = findViewById<View>(R.id.dividerBottom)
        val llDots = findViewById<LinearLayout>(R.id.llDots)
        val dot1 = findViewById<View>(R.id.dot1)
        val dot2 = findViewById<View>(R.id.dot2)
        val dot3 = findViewById<View>(R.id.dot3)

        // Step 1 (300ms): Animate top divider expanding
        handler.postDelayed({
            val dividerAnim = ValueAnimator.ofInt(0, resources.displayMetrics.widthPixels - 128.dpToPx())
            dividerAnim.duration = 500
            dividerAnim.interpolator = AccelerateDecelerateInterpolator()
            dividerAnim.addUpdateListener {
                dividerTop.layoutParams.width = it.animatedValue as Int
                dividerTop.requestLayout()
            }
            dividerAnim.start()
        }, 300)

        // Step 2 (400ms): BREAKING NEWS fades in + slides up
        handler.postDelayed({
            tvBreaking.translationY = 30f
            val fadeIn = ObjectAnimator.ofFloat(tvBreaking, "alpha", 0f, 1f)
            val slideUp = ObjectAnimator.ofFloat(tvBreaking, "translationY", 30f, 0f)
            AnimatorSet().apply {
                playTogether(fadeIn, slideUp)
                duration = 500
                start()
            }
        }, 400)

        // Step 3 (700ms): Newspaper name pops in with overshoot
        handler.postDelayed({
            tvName.scaleX = 0.3f
            tvName.scaleY = 0.3f
            val scaleX = ObjectAnimator.ofFloat(tvName, "scaleX", 0.3f, 1f)
            val scaleY = ObjectAnimator.ofFloat(tvName, "scaleY", 0.3f, 1f)
            val fadeIn = ObjectAnimator.ofFloat(tvName, "alpha", 0f, 1f)
            AnimatorSet().apply {
                playTogether(scaleX, scaleY, fadeIn)
                duration = 700
                interpolator = OvershootInterpolator(1.5f)
                start()
            }
        }, 700)

        // Step 4 (1000ms): Tagline fades in
        handler.postDelayed({
            ObjectAnimator.ofFloat(tvTagline, "alpha", 0f, 1f).apply {
                duration = 500
                start()
            }
        }, 1000)

        // Step 5 (1100ms): Bottom divider expands
        handler.postDelayed({
            val dividerAnim = ValueAnimator.ofInt(0, resources.displayMetrics.widthPixels - 128.dpToPx())
            dividerAnim.duration = 400
            dividerAnim.addUpdateListener {
                dividerBottom.layoutParams.width = it.animatedValue as Int
                dividerBottom.requestLayout()
            }
            dividerAnim.start()
        }, 1100)

        // Step 6 (1400ms): Loading dots appear and pulse
        handler.postDelayed({
            llDots.alpha = 1f
            animateDots(dot1, dot2, dot3)
        }, 1400)

        // Step 7 (2800ms): Navigate to NewsActivity
        handler.postDelayed({
            startActivity(Intent(this, NewsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2800)
    }

    private fun animateDots(vararg dots: View) {
        dots.forEachIndexed { index, dot ->
            val anim = ObjectAnimator.ofFloat(dot, "scaleY", 1f, 1.8f, 1f).apply {
                duration = 500
                repeatCount = ValueAnimator.INFINITE
                startDelay = (index * 150).toLong()
                interpolator = AccelerateDecelerateInterpolator()
            }
            anim.start()
        }
    }

    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
