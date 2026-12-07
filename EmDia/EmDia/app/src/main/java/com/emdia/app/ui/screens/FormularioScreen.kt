package com.emdia.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emdia.app.data.model.ContextoTipo
import com.emdia.app.data.model.Prioridade
import com.emdia.app.data.model.StatusPendencia
import com.emdia.app.ui.components.AvisoVaga
import com.emdia.app.ui.components.BannerErro
import com.emdia.app.ui.components.BotaoPrimario
import com.emdia.app.ui.components.CampoTexto
import com.emdia.app.ui.components.Eyebrow
import com.emdia.app.ui.components.PrazoVisualTransformation
import com.emdia.app.ui.components.RotuloCampo
import com.emdia.app.ui.components.SegmentoOpcoes
import com.emdia.app.ui.components.coresCampo
import com.emdia.app.ui.theme.Cores
import com.emdia.app.ui.util.Datas
import com.emdia.app.ui.util.PrazoInterpretado
import com.emdia.app.ui.viewmodel.AppViewModelProvider
import com.emdia.app.ui.viewmodel.FormularioViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@Composable
fun FormularioScreen(
    aoVoltar: () -> Unit,
    vm: FormularioViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val s by vm.estado.collectAsStateWithLifecycle()
    var mostrarSeletor by remember { mutableStateOf(false) }
    var confirmarExclusao by remember { mutableStateOf(false) }

    LaunchedEffect(s.concluido) {
        if (s.concluido) aoVoltar()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Cores.Fundo)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Topo: voltar + eyebrow
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Cores.Superficie)
                        .border(1.dp, Cores.Borda, RoundedCornerShape(10.dp))
                        .clickable(onClick = aoVoltar),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Cores.VerdeEscuro,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Eyebrow("Cadastro rápido", cor = Cores.TextoSecundario)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                if (s.editando) "Editar pendência" else "Nova pendência",
                style = MaterialTheme.typography.headlineLarge,
                color = Cores.VerdeEscuro
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "Organize o próximo passo antes de começar.",
                style = MaterialTheme.typography.bodyMedium,
                color = Cores.TextoSecundario
            )
            Spacer(Modifier.height(16.dp))

            if (s.mostrarBanner) {
                BannerErro("Revise os campos destacados.")
                Spacer(Modifier.height(14.dp))
            }
            s.erroGeral?.let {
                BannerErro(it)
                Spacer(Modifier.height(14.dp))
            }

            RotuloCampo("Título *")
            Spacer(Modifier.height(6.dp))
            CampoTexto(
                valor = s.titulo,
                aoMudar = vm::aoMudarTitulo,
                placeholder = "Ex.: Revisar apresentação",
                erro = s.erroTitulo
            )
            Spacer(Modifier.height(14.dp))

            RotuloCampo("Contexto *")
            Spacer(Modifier.height(6.dp))
            SeletorContexto(s.contexto, vm::aoMudarContexto, erro = s.tentouSalvar && s.semVaga)
            Spacer(Modifier.height(6.dp))
            AvisoVaga(
                ocupadas = s.vagasOcupadas,
                limite = s.vagasLimite,
                semVaga = s.semVaga
            )
            Spacer(Modifier.height(14.dp))

            RotuloCampo("Prioridade *")
            Spacer(Modifier.height(6.dp))
            SegmentoOpcoes(
                opcoes = Prioridade.entries,
                selecionada = s.prioridade,
                rotulo = { it.rotulo },
                aoSelecionar = vm::aoMudarPrioridade
            )
            Spacer(Modifier.height(14.dp))

            RotuloCampo("Prazo limite *")
            Spacer(Modifier.height(6.dp))
            CampoTexto(
                valor = s.prazoDigitos,
                aoMudar = vm::aoMudarPrazo,
                placeholder = "dd/mm/aaaa · hh:mm",
                erro = s.erroPrazo,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = PrazoVisualTransformation,
                iconeFinal = {
                    IconButton(onClick = { mostrarSeletor = true }) {
                        Icon(
                            Icons.Outlined.CalendarMonth,
                            contentDescription = "Escolher data e hora",
                            tint = if (s.erroPrazo != null) Cores.Erro else Cores.TextoSecundario
                        )
                    }
                }
            )
            Spacer(Modifier.height(14.dp))

            RotuloCampo("Status *")
            Spacer(Modifier.height(6.dp))
            SegmentoOpcoes(
                opcoes = StatusPendencia.entries,
                selecionada = s.status,
                rotulo = { it.rotulo },
                aoSelecionar = vm::aoMudarStatus
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "* Campos obrigatórios",
                style = MaterialTheme.typography.bodySmall,
                color = Cores.TextoSecundario
            )

            if (s.editando) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { confirmarExclusao = true }) {
                    Text("Excluir pendência", color = Cores.Erro)
                }
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            BotaoPrimario(
                texto = "Salvar pendência",
                onClick = vm::salvar,
                icone = Icons.Filled.Check,
                carregando = s.salvando,
                habilitado = !s.carregandoInicial
            )
        }
    }

    if (mostrarSeletor) {
        SeletorDataHora(
            digitosAtuais = s.prazoDigitos,
            aoConfirmar = {
                vm.aoEscolherDataHora(it)
                mostrarSeletor = false
            },
            aoCancelar = { mostrarSeletor = false }
        )
    }

    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir pendência?") },
            text = { Text("Essa ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarExclusao = false
                    vm.excluir()
                }) { Text("Excluir", color = Cores.Erro) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorContexto(
    selecionado: ContextoTipo,
    aoSelecionar: (ContextoTipo) -> Unit,
    erro: Boolean
) {
    var expandido by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }) {
        OutlinedTextField(
            value = selecionado.rotulo,
            onValueChange = {},
            readOnly = true,
            isError = erro,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Cores.TextoPrimario),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            colors = coresCampo(),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            ContextoTipo.entries.forEach { contexto ->
                DropdownMenuItem(
                    text = { Text(contexto.rotulo) },
                    onClick = {
                        aoSelecionar(contexto)
                        expandido = false
                    }
                )
            }
        }
    }
}

/** Duas etapas: escolhe a data e, em seguida, a hora. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorDataHora(
    digitosAtuais: String,
    aoConfirmar: (Long) -> Unit,
    aoCancelar: () -> Unit
) {
    val zona = ZoneId.systemDefault()
    val inicial = (Datas.interpretar(digitosAtuais) as? PrazoInterpretado.Ok)?.millis
        ?: Datas.prazoPadrao(System.currentTimeMillis())
    val dataHoraInicial = Instant.ofEpochMilli(inicial).atZone(zona).toLocalDateTime()

    var etapa by remember { mutableStateOf(0) }
    val dataState = rememberDatePickerState(
        initialSelectedDateMillis = dataHoraInicial.toLocalDate()
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    val horaState = rememberTimePickerState(
        initialHour = dataHoraInicial.hour,
        initialMinute = dataHoraInicial.minute,
        is24Hour = true
    )

    if (etapa == 0) {
        DatePickerDialog(
            onDismissRequest = aoCancelar,
            confirmButton = {
                TextButton(
                    onClick = { etapa = 1 },
                    enabled = dataState.selectedDateMillis != null
                ) { Text("Próximo") }
            },
            dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
        ) {
            DatePicker(state = dataState)
        }
    } else {
        AlertDialog(
            onDismissRequest = aoCancelar,
            confirmButton = {
                TextButton(onClick = {
                    val dataMillis = dataState.selectedDateMillis ?: return@TextButton
                    val data = Instant.ofEpochMilli(dataMillis).atZone(ZoneOffset.UTC).toLocalDate()
                    val millis = data.atTime(horaState.hour, horaState.minute)
                        .atZone(zona).toInstant().toEpochMilli()
                    aoConfirmar(millis)
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { etapa = 0 }) { Text("Voltar") } },
            text = { TimePicker(state = horaState) }
        )
    }
}
