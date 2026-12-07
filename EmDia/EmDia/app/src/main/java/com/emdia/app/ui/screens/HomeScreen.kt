package com.emdia.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emdia.app.ui.components.BarraProgresso
import com.emdia.app.ui.components.BotaoPrimario
import com.emdia.app.ui.components.CartaoBranco
import com.emdia.app.ui.components.IconeContexto
import com.emdia.app.ui.components.SeloPrazo
import com.emdia.app.ui.components.corDestaque
import com.emdia.app.ui.theme.Cores
import com.emdia.app.ui.viewmodel.AppViewModelProvider
import com.emdia.app.ui.viewmodel.CargaContexto
import com.emdia.app.ui.viewmodel.HomeUiState
import com.emdia.app.ui.viewmodel.HomeViewModel
import com.emdia.app.ui.viewmodel.PrazoDestaque

@Composable
fun HomeScreen(
    aoNovaPendencia: () -> Unit,
    aoAbrirPendencia: (String) -> Unit,
    vm: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val s by vm.estado.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(Cores.Fundo)
            .statusBarsPadding()
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            CabecalhoHome(s)
            Spacer(Modifier.height(4.dp))
            Text("Visão geral", style = MaterialTheme.typography.headlineLarge, color = Cores.VerdeEscuro)
            Spacer(Modifier.height(16.dp))

            ResumoCard(s)
            Spacer(Modifier.height(20.dp))

            CargaPorContexto(s.cargas)
            Spacer(Modifier.height(20.dp))

            PrazosEmDestaque(s.prazos, aoAbrirPendencia)
            Spacer(Modifier.height(16.dp))
        }
        Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            BotaoPrimario("Nova pendência", aoNovaPendencia, icone = Icons.Filled.Add)
        }
    }
}

@Composable
private fun CabecalhoHome(s: HomeUiState) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val cor = if (s.emDia) Cores.VerdeMedio else Cores.Erro
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (s.emDia) Cores.VerdeClaro else Cores.ErroFundo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (s.emDia) Icons.Filled.Check else Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = cor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (s.emDia) "em dia." else if (s.atrasadas == 1) "1 atrasada" else "${s.atrasadas} atrasadas",
                style = MaterialTheme.typography.titleMedium,
                color = if (s.emDia) Cores.VerdeEscuro else Cores.Erro
            )
        }
        Text(
            text = s.cabecalhoData,
            style = MaterialTheme.typography.labelSmall,
            color = Cores.VerdeMedio
        )
    }
}

@Composable
private fun ResumoCard(s: HomeUiState) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Cores.VerdeEscuro)
            .padding(16.dp)
    ) {
        Text(
            "RESUMO DA SEMANA",
            style = MaterialTheme.typography.labelSmall,
            color = Cores.Lima.copy(alpha = 0.8f)
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            Indicador("${s.resumo.emAberto}", "Em aberto", Color.White, Modifier.weight(1f))
            Indicador("${s.resumo.concluidasNaSemana}", "Concluídas\nna semana", Color.White, Modifier.weight(1f))
            Indicador("${s.resumo.taxaResolucao}%", "Taxa de\nresolução", Cores.Lima, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Indicador(valor: String, rotulo: String, corValor: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            valor,
            color = corValor,
            style = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 30.sp)
        )
        Text(
            rotulo,
            color = Color.White.copy(alpha = 0.75f),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun CargaPorContexto(cargas: List<CargaContexto>) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Carga por contexto", style = MaterialTheme.typography.titleMedium, color = Cores.VerdeEscuro)
        Text("Concluídas / total", style = MaterialTheme.typography.labelMedium, color = Cores.VerdeMedio)
    }
    Spacer(Modifier.height(10.dp))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        cargas.forEach { carga ->
            CartaoBranco {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconeContexto(carga.contexto)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            carga.contexto.rotulo,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = Cores.TextoPrimario,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${carga.percentual}%",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = Cores.TextoPrimario
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    BarraProgresso(carga.percentual)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${carga.concluidas} de ${carga.total} concluídas",
                            style = MaterialTheme.typography.bodySmall,
                            color = Cores.TextoSecundario
                        )
                        Text(
                            "${carga.ativas}/${carga.limite} ativas",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = if (carga.noLimite) Cores.Ambar else Cores.VerdeMedio
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrazosEmDestaque(prazos: List<PrazoDestaque>, aoAbrir: (String) -> Unit) {
    Text("Prazos em destaque", style = MaterialTheme.typography.titleMedium, color = Cores.VerdeEscuro)
    Spacer(Modifier.height(10.dp))
    if (prazos.isEmpty()) {
        Text(
            "Nenhuma pendência ativa por enquanto. Aproveite!",
            style = MaterialTheme.typography.bodyMedium,
            color = Cores.TextoSecundario
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        prazos.forEach { prazo ->
            CartaoBranco(Modifier.clickable { aoAbrir(prazo.id) }) {
                Row(
                    Modifier
                        .height(IntrinsicSize.Min)
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(prazo.rotulo.tom.corDestaque())
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            prazo.titulo,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Cores.TextoPrimario,
                            maxLines = 1
                        )
                        Text(
                            prazo.contexto.rotulo,
                            style = MaterialTheme.typography.bodySmall,
                            color = Cores.TextoSecundario
                        )
                    }
                    SeloPrazo(prazo.rotulo)
                }
            }
        }
    }
}
