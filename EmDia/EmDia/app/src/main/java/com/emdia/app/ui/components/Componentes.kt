package com.emdia.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emdia.app.data.model.ContextoTipo
import com.emdia.app.data.model.Prioridade
import com.emdia.app.data.model.StatusPendencia
import com.emdia.app.ui.theme.Cores
import com.emdia.app.ui.util.PrazoRotulo
import com.emdia.app.ui.util.PrazoTom

// ------------------------------------------------------------ Textos

/** Rótulo pequeno em caixa alta ("EYEBROW") usado acima de títulos. */
@Composable
fun Eyebrow(texto: String, modifier: Modifier = Modifier, cor: Color = Cores.VerdeMedio) {
    Text(
        text = texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = cor,
        modifier = modifier
    )
}

@Composable
fun RotuloCampo(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelLarge,
        color = Cores.TextoPrimario,
        modifier = modifier
    )
}

// ------------------------------------------------------------ Botões

@Composable
fun BotaoPrimario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
    carregando: Boolean = false,
    habilitado: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = habilitado && !carregando,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cores.VerdeEscuro,
            contentColor = Color.White,
            disabledContainerColor = Cores.VerdeEscuro.copy(alpha = 0.6f),
            disabledContentColor = Color.White
        )
    ) {
        if (carregando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            if (icone != null) {
                Icon(icone, contentDescription = null, modifier = Modifier.size(18.dp))
                Box(Modifier.width(8.dp))
            }
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ------------------------------------------------------------ Campos

@Composable
fun coresCampo() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Cores.Superficie,
    unfocusedContainerColor = Cores.Superficie,
    errorContainerColor = Cores.Superficie,
    focusedBorderColor = Cores.VerdeMedio,
    unfocusedBorderColor = Cores.Borda,
    errorBorderColor = Cores.Erro,
    cursorColor = Cores.VerdeEscuro
)

@Composable
fun CampoTexto(
    valor: String,
    aoMudar: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    erro: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    iconeFinal: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true
) {
    Column(modifier) {
        OutlinedTextField(
            value = valor,
            onValueChange = aoMudar,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Cores.TextoSecundario) },
            singleLine = singleLine,
            isError = erro != null,
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Cores.TextoPrimario),
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            trailingIcon = iconeFinal,
            colors = coresCampo()
        )
        if (erro != null) {
            Text(
                text = erro,
                color = Cores.Erro,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// ------------------------------------------------------------ Segmentos / filtros

/** Linha de opções de mesmo peso; a selecionada fica com fundo verde-claro e borda verde. */
@Composable
fun <T> SegmentoOpcoes(
    opcoes: List<T>,
    selecionada: T?,
    rotulo: (T) -> String,
    aoSelecionar: (T) -> Unit,
    modifier: Modifier = Modifier,
    altura: Dp = 40.dp
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        opcoes.forEach { opcao ->
            val ativo = opcao == selecionada
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(altura)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (ativo) Cores.VerdeClaro else Cores.Superficie)
                    .border(
                        BorderStroke(1.dp, if (ativo) Cores.VerdeMedio else Cores.Borda),
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { aoSelecionar(opcao) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rotulo(opcao),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (ativo) Cores.VerdeEscuro else Cores.TextoSecundario,
                    maxLines = 1
                )
            }
        }
    }
}

// ------------------------------------------------------------ Cartões, selos, chips

@Composable
fun CartaoBranco(modifier: Modifier = Modifier, conteudo: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Cores.Superficie,
        border = BorderStroke(1.dp, Cores.Borda.copy(alpha = 0.6f)),
        shadowElevation = 1.dp
    ) { conteudo() }
}

@Composable
fun SeloPrazo(rotulo: PrazoRotulo, modifier: Modifier = Modifier) {
    val (fundo, texto, icone) = when (rotulo.tom) {
        PrazoTom.ATRASADO -> Triple(Cores.ErroFundo, Cores.Erro, Icons.Outlined.ErrorOutline)
        PrazoTom.HOJE, PrazoTom.AMANHA -> Triple(Cores.AmbarFundo, Cores.Ambar, Icons.Outlined.Schedule)
        PrazoTom.NORMAL -> Triple(Cores.SucessoFundo, Cores.VerdeMedio, Icons.Outlined.Schedule)
        PrazoTom.NEUTRO -> Triple(Cores.CinzaFundo, Cores.CinzaTexto, Icons.Outlined.Schedule)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(fundo)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icone, contentDescription = null, tint = texto, modifier = Modifier.size(12.dp))
        Box(Modifier.width(4.dp))
        Text(rotulo.texto, color = texto, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp))
    }
}

/** Cor da barra lateral nos "Prazos em destaque". */
fun PrazoTom.corDestaque(): Color = when (this) {
    PrazoTom.ATRASADO -> Cores.Erro
    PrazoTom.HOJE, PrazoTom.AMANHA -> Cores.Ambar
    PrazoTom.NORMAL -> Cores.VerdeMedio
    PrazoTom.NEUTRO -> Cores.TextoSecundario
}

@Composable
private fun ChipSimples(texto: String, fundo: Color, corTexto: Color, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        color = corTexto,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(fundo)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
fun ChipStatus(status: StatusPendencia) {
    when (status) {
        StatusPendencia.PENDENTE -> ChipSimples(status.rotulo, Cores.CinzaFundo, Cores.CinzaTexto)
        StatusPendencia.EM_ANDAMENTO -> ChipSimples(status.rotulo, Cores.SucessoFundo, Cores.VerdeMedio)
        StatusPendencia.CONCLUIDA -> ChipSimples(status.rotulo, Cores.VerdeEscuro, Color.White)
    }
}

@Composable
fun ChipPrioridade(prioridade: Prioridade) {
    when (prioridade) {
        Prioridade.ALTA -> ChipSimples(prioridade.rotulo, Cores.RoxoFundo, Cores.RoxoTexto)
        Prioridade.MEDIA -> ChipSimples(prioridade.rotulo, Cores.AzulFundo, Cores.AzulTexto)
        Prioridade.BAIXA -> ChipSimples(prioridade.rotulo, Cores.CinzaFundo, Cores.CinzaTexto)
    }
}

// ------------------------------------------------------------ Contexto

fun ContextoTipo.icone(): ImageVector = when (this) {
    ContextoTipo.ESTUDOS_TRABALHO -> Icons.Outlined.Work
    ContextoTipo.CASA_PESSOAL -> Icons.Outlined.Home
    ContextoTipo.URGENCIAS -> Icons.Outlined.Bolt
}

fun ContextoTipo.corFundoIcone(): Color = when (this) {
    ContextoTipo.ESTUDOS_TRABALHO -> Cores.VerdeClaro
    ContextoTipo.CASA_PESSOAL -> Cores.RoxoFundo
    ContextoTipo.URGENCIAS -> Color(0xFFF3F5C9)
}

fun ContextoTipo.corIcone(): Color = when (this) {
    ContextoTipo.ESTUDOS_TRABALHO -> Cores.VerdeMedio
    ContextoTipo.CASA_PESSOAL -> Cores.RoxoTexto
    ContextoTipo.URGENCIAS -> Cores.Ambar
}

@Composable
fun IconeContexto(contexto: ContextoTipo, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(contexto.corFundoIcone()),
        contentAlignment = Alignment.Center
    ) {
        Icon(contexto.icone(), contentDescription = null, tint = contexto.corIcone(), modifier = Modifier.size(18.dp))
    }
}

// ------------------------------------------------------------ Progresso

@Composable
fun BarraProgresso(percentual: Int, modifier: Modifier = Modifier) {
    val fracao = (percentual / 100f).coerceIn(0f, 1f)
    Box(
        modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(Cores.CinzaFundo)
    ) {
        Box(
            Modifier
                .fillMaxWidth(fracao)
                .height(4.dp)
                .clip(CircleShape)
                .background(Cores.VerdeEscuro)
        )
    }
}

// ------------------------------------------------------------ Avisos

@Composable
fun BannerErro(texto: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Cores.ErroFundo)
            .border(1.dp, Cores.Erro.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = Cores.Erro, modifier = Modifier.size(18.dp))
        Box(Modifier.width(8.dp))
        Text(texto, color = Cores.Erro, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun AvisoVaga(ocupadas: Int, limite: Int, semVaga: Boolean, modifier: Modifier = Modifier) {
    val cor = if (semVaga) Cores.Erro else Cores.VerdeMedio
    val texto = if (semVaga) {
        "Contexto cheio: $ocupadas de $limite vagas ocupadas."
    } else {
        "$ocupadas de $limite vagas ocupadas neste contexto."
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (semVaga) Icons.Outlined.ErrorOutline else Icons.Filled.Check,
            contentDescription = null,
            tint = cor,
            modifier = Modifier.size(14.dp)
        )
        Box(Modifier.width(6.dp))
        Text(texto, color = cor, style = MaterialTheme.typography.bodySmall)
    }
}

/** Cabeçalho verde-escuro das telas de login e cadastro. */
@Composable
fun CabecalhoAuth(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Cores.VerdeEscuro)
            .padding(20.dp)
    ) {
        Column {
            Eyebrow("Em dia", cor = Cores.Lima)
            Box(Modifier.height(14.dp))
            Text(
                text = "Tudo em dia,\num passo de cada vez.",
                color = Color.White,
                style = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 28.sp)
            )
            Box(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.width(56.dp).height(4.dp).clip(CircleShape).background(Cores.Lima))
                Box(Modifier.width(36.dp).height(4.dp).clip(CircleShape).background(Cores.Lima.copy(alpha = 0.55f)))
                Box(Modifier.width(24.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Cores.Lima),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Cores.VerdeEscuro, modifier = Modifier.size(18.dp))
        }
    }
}
