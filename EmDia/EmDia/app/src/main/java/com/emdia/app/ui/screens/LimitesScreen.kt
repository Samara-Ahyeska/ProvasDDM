package com.emdia.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emdia.app.ui.components.BotaoPrimario
import com.emdia.app.ui.components.CartaoBranco
import com.emdia.app.ui.components.Eyebrow
import com.emdia.app.ui.components.IconeContexto
import com.emdia.app.ui.theme.Cores
import com.emdia.app.ui.viewmodel.AppViewModelProvider
import com.emdia.app.ui.viewmodel.LimitesViewModel
import com.emdia.app.ui.viewmodel.LinhaLimite

@Composable
fun LimitesScreen(
    aoSair: () -> Unit,
    vm: LimitesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val s by vm.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(s.mensagem) {
        s.mensagem?.let {
            snackbar.showSnackbar(it)
            vm.mensagemExibida()
        }
    }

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
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Eyebrow("Controle de carga", cor = Cores.TextoSecundario)
            Spacer(Modifier.height(4.dp))
            Text("Capacidade diária", style = MaterialTheme.typography.headlineLarge, color = Cores.VerdeEscuro)
            Spacer(Modifier.height(2.dp))
            Text(
                "Defina quantas pendências podem ficar ativas em cada contexto.",
                style = MaterialTheme.typography.bodyMedium,
                color = Cores.TextoSecundario
            )
            Spacer(Modifier.height(16.dp))

            AvisoRegra()
            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                s.linhas.forEach { linha ->
                    CartaoLimite(
                        linha = linha,
                        aoDiminuir = { vm.alterar(linha.contexto, -1) },
                        aoAumentar = { vm.alterar(linha.contexto, +1) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = aoSair) {
                Text("Sair da conta", color = Cores.TextoSecundario)
            }
        }

        SnackbarHost(snackbar, modifier = Modifier.padding(horizontal = 12.dp))
        Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            BotaoPrimario(
                texto = "Salvar limites",
                onClick = vm::salvar,
                icone = Icons.Filled.Check,
                carregando = s.salvando,
                habilitado = !s.carregando
            )
        }
    }
}

@Composable
private fun AvisoRegra() {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Cores.VerdeClaro)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Tune, contentDescription = null, tint = Cores.VerdeMedio, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            "Pendentes e em andamento ocupam vagas. Concluídas liberam espaço.",
            style = MaterialTheme.typography.bodySmall,
            color = Cores.VerdeEscuro
        )
    }
}

@Composable
private fun CartaoLimite(linha: LinhaLimite, aoDiminuir: () -> Unit, aoAumentar: () -> Unit) {
    CartaoBranco {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconeContexto(linha.contexto)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        linha.contexto.rotulo,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        color = Cores.TextoPrimario
                    )
                    Text(
                        text = when {
                            linha.noLimite -> "Limite atingido"
                            linha.vagasLivres == 1 -> "1 vaga disponível"
                            else -> "${linha.vagasLivres} vagas disponíveis"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = if (linha.noLimite) Cores.Ambar else Cores.VerdeMedio
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Limite diário",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Cores.TextoPrimario
                    )
                    Text(
                        "${linha.ocupadas} de ${linha.limite} vagas ocupadas",
                        style = MaterialTheme.typography.bodySmall,
                        color = Cores.TextoSecundario
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BotaoStepper(Icons.Filled.Remove, "Diminuir limite", linha.podeDiminuir, destaque = false, aoDiminuir)
                    Text(
                        "${linha.limite}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Cores.TextoPrimario,
                        modifier = Modifier.width(36.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    BotaoStepper(Icons.Filled.Add, "Aumentar limite", linha.podeAumentar, destaque = true, aoAumentar)
                }
            }
        }
    }
}

@Composable
private fun BotaoStepper(
    icone: androidx.compose.ui.graphics.vector.ImageVector,
    descricao: String,
    habilitado: Boolean,
    destaque: Boolean,
    aoClicar: () -> Unit
) {
    val forma = RoundedCornerShape(8.dp)
    Box(
        Modifier
            .size(30.dp)
            .clip(forma)
            .background(if (destaque) Cores.Lima else Cores.Superficie)
            .then(if (destaque) Modifier else Modifier.border(1.dp, Cores.Borda, forma))
            .clickable(enabled = habilitado, onClick = aoClicar),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icone,
            contentDescription = descricao,
            tint = if (habilitado) Cores.VerdeEscuro else Cores.VerdeEscuro.copy(alpha = 0.3f),
            modifier = Modifier.size(16.dp)
        )
    }
}
