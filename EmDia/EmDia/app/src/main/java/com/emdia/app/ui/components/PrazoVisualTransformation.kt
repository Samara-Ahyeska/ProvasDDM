package com.emdia.app.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Mostra os dígitos "ddMMyyyyHHmm" como "dd/MM/yyyy · HH:mm".
 * Os separadores só aparecem quando já existe o dígito seguinte, o que mantém o apagar natural.
 */
object PrazoVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digitos = text.text
        val formatado = buildString {
            digitos.forEachIndexed { i, c ->
                when (i) {
                    2, 4 -> append('/')
                    8 -> append(" · ")
                    10 -> append(':')
                }
                append(c)
            }
        }

        val mapeamento = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                var extra = 0
                if (offset > 2) extra += 1
                if (offset > 4) extra += 1
                if (offset > 8) extra += 3
                if (offset > 10) extra += 1
                return offset + extra
            }

            override fun transformedToOriginal(offset: Int): Int {
                var o = offset
                if (offset > 2) o -= 1
                if (offset > 5) o -= 1
                if (offset > 10) o -= minOf(offset - 10, 3)
                if (offset > 15) o -= 1
                return o.coerceIn(0, digitos.length)
            }
        }
        return TransformedText(AnnotatedString(formatado), mapeamento)
    }
}
