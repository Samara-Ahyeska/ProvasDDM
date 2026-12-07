package com.emdia.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emdia.app.data.model.Prioridade
import com.emdia.app.data.model.StatusPendencia
import com.emdia.app.ui.components.BotaoPrimario
import com.emdia.app.ui.components.CartaoBranco
import com.emdia.app.ui.components.ChipPrioridade
import com.emdia.app.ui.components.ChipStatus
import com.emdia.app.ui.components.Eyebrow
import com.emdia.app.ui.components.SegmentoOpcoes
import com.emdia.app.ui.components.SeloPrazo
import com.emdia.app.ui.theme.Cores
import com.emdia.app.ui.viewmodel.AppViewModelProvider
import com.emdia.app.ui.viewmodel.ItemLista
import com.emdia.app.ui.viewmodel.ListaViewModel

@Composable
fun ListaScreen(
    aoNovaPendencia: () -> Unit,
    aoAbrirPendencia: (String) -> Unit,
    vm: ListaViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val s by vm.estado.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(Cores.Fundo)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column {
                    Eyebrow("Minha lista")
                    Spacer(Modifier.height(4.dp))
                    Text("Pendências", style = MaterialTheme.typography.headlineLarge, color = Cores.VerdeEscuro)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Filtre para decidir o que fazer primeiro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Cores.TextoSecundario
                    )
                    Spacer(Modifier.height(16.dp))

                    Text("Status", style = MaterialTheme.typography.labelLarge, color = Cores.TextoPrimario)
                    Spacer(Modifier.height(6.dp))
                    SegmentoOpcoes<StatusPendencia?>(
                        opcoes = listOf(null) + StatusPendencia.entries,
                        selecionada = s.filtroStatus,
                        rotulo = { it?.rotulo ?: "Todos" },
                        aoSelecionar = vm::filtrarStatus,
                        altura = 36.dp
                    )
                    Spacer(Modifier.height(12.dp))

                    Text("Prioridade", style = MaterialTheme.typography.labelLarge, color = Cores.TextoPrimario)
                    Spacer(Modifier.height(6.dp))
                    SegmentoOpcoes<Prioridade?>(
                        opcoes = listOf(null) + Prioridade.entries,
                        selecionada = s.filtroPrioridade,
                        rotulo = { it?.rotulo ?: "Todas" },
                        aoSelecionar = vm::filtrarPrioridade,
                        altura = 36.dp
                    )
                    Spacer(Modifier.height(16.dp))

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val n = s.itens.size
                        Text(
                            if (n == 1) "1 pendência" else "$n pendências",
                            style = MaterialTheme.typography.titleMedium,
                            color = Cores.VerdeEscuro
                        )
                        Text("Por prazo", style = MaterialTheme.typography.labelMedium, color = Cores.VerdeMedio)
                    }
                    Spacer(Modifier.height(2.dp))
                }
            }

            if (s.itens.isEmpty() && !s.carregando) {
                item {
                    Text(
                        "Nada por aqui com esses filtros.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Cores.TextoSecundario,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }

            items(s.itens, key = { it.id }) { item ->
                CartaoPendencia(item, onClick = { aoAbrirPendencia(item.id) })
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            BotaoPrimario("Nova pendência", aoNovaPendencia, icone = Icons.Filled.Add)
        }
    }
}

@Composable
private fun CartaoPendencia(item: ItemLista, onClick: () -> Unit) {
    CartaoBranco(Modifier.clickable(onClick = onClick)) {
        Column(Modifier.padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Eyebrow(item.contexto.rotulo, cor = Cores.TextoSecundario)
                SeloPrazo(item.rotulo)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                item.titulo,
                style = MaterialTheme.typography.titleMedium,
                color = Cores.TextoPrimario
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipStatus(item.status)
                ChipPrioridade(item.prioridade)
            }
        }
    }
}
