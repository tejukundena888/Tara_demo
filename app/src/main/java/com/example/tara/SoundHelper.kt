package com.example.tara.utils

import android.content.Context
import android.media.MediaPlayer

/**
 * SoundHelper
 * -----------
 * A utility object for playing short sound effects in the Tāra app.
 *
 * Usage Example:
 * SoundHelper.playSound(context, R.raw.save_sound)
 *
 * Notes:
 * - Best for short sounds (button clicks, save confirmation, alerts, etc.)
 * - Automatically releases MediaPlayer resources after playback finishes
 */
object SoundHelper {

    /**
     * Plays a given sound resource once.
     *
     * @param context Context from which the method is called (needed to access resources).
     * @param soundResId The resource ID of the sound (e.g., R.raw.sound_name).
     */
    fun playSound(context: Context, soundResId: Int) {
        // Create a MediaPlayer instance for the provided sound resource
        val mp = MediaPlayer.create(context, soundResId)

        // Release the MediaPlayer when the sound finishes playing to free resources
        mp.setOnCompletionListener { player ->
            player.release()
        }

        // Start playing the sound
        mp.start()
    }
}
