package com.nightmarehospital.game.gameplay

import com.nightmarehospital.game.core.EndingType

data class EndingSequence(
    val ending: EndingType,
    val documentsFound: Int,
    val elapsedSeconds: Float
) {
    fun formattedTime(): String {
        val total = elapsedSeconds.toInt()
        val mins = total / 60
        val secs = total % 60
        return String.format("%02d:%02d", mins, secs)
    }

    fun getDetailText(): String {
        return "${ending.summary}\n\nTime: ${formattedTime()}  |  Files Found: $documentsFound / 4"
    }
}
