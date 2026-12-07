package com.emdia.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emdia.app.ui.components.BannerErro
import com.emdia.app.ui.components.BotaoPrimario
import com.emdia.app.ui.components.CabecalhoAuth
import com.emdia.app.ui.components.CampoTexto
import com.emdia.app.ui.components.RotuloCampo
import com.emdia.app.ui.theme.Cores
import com.emdia.app.ui.viewmodel.AppViewModelProvider
import com.emdia.app.ui.viewmodel.CadastroViewModel
import com.emdia.app.ui.viewmodel.LoginViewModel

@Composable
private fun CampoSenha(
    valor: String,
    aoMudar: (String) -> Unit,
    placeholder: String,
    visivel: Boolean,
    aoAlternar: () -> Unit,
    erro: String?
) {
    CampoTexto(
        valor = valor,
        aoMudar = aoMudar,
        placeholder = placeholder,
        erro = erro,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (visivel) VisualTransformation.None else PasswordVisualTransformation(),
        iconeFinal = {
            IconButton(onClick = aoAlternar) {
                Icon(
                    imageVector = if (visivel) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visivel) "Ocultar senha" else "Mostrar senha",
                    tint = Cores.TextoSecundario
                )
            }
        }
    )
}

@Composable
private fun RodapeLink(pergunta: String, acao: String, aoClicar: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(pergunta, style = MaterialTheme.typography.bodyMedium, color = Cores.TextoSecundario)
        Text(
            text = " $acao",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Cores.VerdeMedio,
            modifier = Modifier.clickable(onClick = aoClicar)
        )
    }
}

@Composable
fun LoginScreen(
    aoCriarConta: () -> Unit,
    vm: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val s by vm.estado.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(Cores.Fundo)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        CabecalhoAuth()
        Spacer(Modifier.height(32.dp))
        Text("Boas-vindas", style = MaterialTheme.typography.headlineMedium, color = Cores.VerdeEscuro)
        Spacer(Modifier.height(4.dp))
        Text(
            "Entre para acompanhar suas pendências.",
            style = MaterialTheme.typography.bodyMedium,
            color = Cores.TextoSecundario
        )
        Spacer(Modifier.height(20.dp))

        RotuloCampo("E-mail")
        Spacer(Modifier.height(6.dp))
        CampoTexto(
            valor = s.email,
            aoMudar = vm::aoMudarEmail,
            placeholder = "voce@exemplo.com",
            erro = s.erroEmail,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(14.dp))

        RotuloCampo("Senha")
        Spacer(Modifier.height(6.dp))
        CampoSenha(
            valor = s.senha,
            aoMudar = vm::aoMudarSenha,
            placeholder = "Digite sua senha",
            visivel = s.senhaVisivel,
            aoAlternar = vm::alternarSenhaVisivel,
            erro = s.erroSenha
        )

        s.erroGeral?.let {
            Spacer(Modifier.height(14.dp))
            BannerErro(it)
        }

        Spacer(Modifier.height(20.dp))
        BotaoPrimario(
            texto = "Entrar",
            onClick = vm::entrar,
            icone = Icons.AutoMirrored.Filled.ArrowForward,
            carregando = s.carregando
        )
        Spacer(Modifier.height(16.dp))
        RodapeLink("Ainda não tem conta?", "Criar conta", aoCriarConta)
    }
}

@Composable
fun CadastroScreen(
    aoVoltarParaLogin: () -> Unit,
    vm: CadastroViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val s by vm.estado.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(Cores.Fundo)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        CabecalhoAuth()
        Spacer(Modifier.height(32.dp))
        Text("Crie sua conta", style = MaterialTheme.typography.headlineMedium, color = Cores.VerdeEscuro)
        Spacer(Modifier.height(4.dp))
        Text(
            "Comece a organizar suas pendências por contexto.",
            style = MaterialTheme.typography.bodyMedium,
            color = Cores.TextoSecundario
        )
        Spacer(Modifier.height(20.dp))

        RotuloCampo("E-mail")
        Spacer(Modifier.height(6.dp))
        CampoTexto(
            valor = s.email,
            aoMudar = vm::aoMudarEmail,
            placeholder = "voce@exemplo.com",
            erro = s.erroEmail,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(14.dp))

        RotuloCampo("Senha")
        Spacer(Modifier.height(6.dp))
        CampoSenha(
            valor = s.senha,
            aoMudar = vm::aoMudarSenha,
            placeholder = "No mínimo 6 caracteres",
            visivel = s.senhaVisivel,
            aoAlternar = vm::alternarSenhaVisivel,
            erro = s.erroSenha
        )
        Spacer(Modifier.height(14.dp))

        RotuloCampo("Confirmar senha")
        Spacer(Modifier.height(6.dp))
        CampoSenha(
            valor = s.confirmarSenha,
            aoMudar = vm::aoMudarConfirmar,
            placeholder = "Repita sua senha",
            visivel = s.confirmarVisivel,
            aoAlternar = vm::alternarConfirmarVisivel,
            erro = s.erroConfirmar
        )

        s.erroGeral?.let {
            Spacer(Modifier.height(14.dp))
            BannerErro(it)
        }

        Spacer(Modifier.height(20.dp))
        BotaoPrimario(
            texto = "Criar conta",
            onClick = vm::criarConta,
            icone = Icons.AutoMirrored.Filled.ArrowForward,
            carregando = s.carregando
        )
        Spacer(Modifier.height(16.dp))
        RodapeLink("Já tem uma conta?", "Entrar", aoVoltarParaLogin)
    }
}
