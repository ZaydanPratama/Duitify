package com.example.duitify.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

object ThousandsSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val rawText = text.text
        val formattedText = rawText.reversed()
            .chunked(3)
            .joinToString(".")
            .reversed()

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, rawText.length)
                return safeOffset + separatorCountBefore(safeOffset, rawText.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, formattedText.length)
                return formattedText.take(safeOffset).count { it != '.' }
            }
        }

        return TransformedText(
            text = AnnotatedString(formattedText),
            offsetMapping = offsetMapping
        )
    }

    private fun separatorCountBefore(offset: Int, textLength: Int): Int {
        if (textLength < 4 || offset <= 1) return 0

        var boundary = textLength % 3
        if (boundary == 0) boundary = 3

        var count = 0
        while (boundary < offset && boundary < textLength) {
            count++
            boundary += 3
        }
        return count
    }
}
