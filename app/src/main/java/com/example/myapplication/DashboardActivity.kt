import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.Button

private fun startSOSPulse(button: Button) {

    val scale = ScaleAnimation(
        1f, 1.2f,
        1f, 1.2f,
        Animation.RELATIVE_TO_SELF, 0.5f,
        Animation.RELATIVE_TO_SELF, 0.5f
    )

    scale.duration = 600
    scale.repeatMode = Animation.REVERSE
    scale.repeatCount = Animation.INFINITE

    button.startAnimation(scale)
}