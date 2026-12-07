package com.emdia.app.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emdia.app.data.repository.AuthRepository
import com.emdia.app.data.repository.mensagemAmigavel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private fun validarEmail(email: String): String? =
    if (Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) null else "Informe um e-mail válido."

// ---------------------------------------------------------------- Login

data class LoginUiState(
    val email: String = "",
    val senha: String = "",
    val senhaVisivel: Boolean = false,
    val carregando: Boolean = false,
    val erroEmail: String? = null,
    val erroSenha: String? = null,
    val erroGeral: String? = null
)

class LoginViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun aoMudarEmail(valor: String) =
        _estado.update { it.copy(email = valor, erroEmail = null, erroGeral = null) }

    fun aoMudarSenha(valor: String) =
        _estado.update { it.copy(senha = valor, erroSenha = null, erroGeral = null) }

    fun alternarSenhaVisivel() = _estado.update { it.copy(senhaVisivel = !it.senhaVisivel) }

    fun entrar() {
        val atual = _estado.value
        if (atual.carregando) return

        val erroEmail = validarEmail(atual.email)
        val erroSenha = if (atual.senha.isEmpty()) "Informe sua senha." else null
        if (erroEmail != null || erroSenha != null) {
            _estado.update { it.copy(erroEmail = erroEmail, erroSenha = erroSenha) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(carregando = true, erroGeral = null) }
            // Em caso de sucesso o AuthStateListener dispara e a navegação troca de tela.
            auth.entrar(atual.email, atual.senha).onFailure { erro ->
                _estado.update { it.copy(erroGeral = erro.mensagemAmigavel()) }
            }
            _estado.update { it.copy(carregando = false) }
        }
    }
}

// ---------------------------------------------------------------- Cadastro

data class CadastroUiState(
    val email: String = "",
    val senha: String = "",
    val confirmarSenha: String = "",
    val senhaVisivel: Boolean = false,
    val confirmarVisivel: Boolean = false,
    val carregando: Boolean = false,
    val erroEmail: String? = null,
    val erroSenha: String? = null,
    val erroConfirmar: String? = null,
    val erroGeral: String? = null
)

class CadastroViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _estado = MutableStateFlow(CadastroUiState())
    val estado: StateFlow<CadastroUiState> = _estado.asStateFlow()

    fun aoMudarEmail(valor: String) =
        _estado.update { it.copy(email = valor, erroEmail = null, erroGeral = null) }

    fun aoMudarSenha(valor: String) =
        _estado.update { it.copy(senha = valor, erroSenha = null, erroGeral = null) }

    fun aoMudarConfirmar(valor: String) =
        _estado.update { it.copy(confirmarSenha = valor, erroConfirmar = null, erroGeral = null) }

    fun alternarSenhaVisivel() = _estado.update { it.copy(senhaVisivel = !it.senhaVisivel) }
    fun alternarConfirmarVisivel() = _estado.update { it.copy(confirmarVisivel = !it.confirmarVisivel) }

    fun criarConta() {
        val atual = _estado.value
        if (atual.carregando) return

        val erroEmail = validarEmail(atual.email)
        val erroSenha = if (atual.senha.length < 6) "A senha precisa ter no mínimo 6 caracteres." else null
        val erroConfirmar = if (atual.confirmarSenha != atual.senha) "As senhas não conferem." else null
        if (erroEmail != null || erroSenha != null || erroConfirmar != null) {
            _estado.update {
                it.copy(erroEmail = erroEmail, erroSenha = erroSenha, erroConfirmar = erroConfirmar)
            }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(carregando = true, erroGeral = null) }
            auth.cadastrar(atual.email, atual.senha).onFailure { erro ->
                _estado.update { it.copy(erroGeral = erro.mensagemAmigavel()) }
            }
            _estado.update { it.copy(carregando = false) }
        }
    }
}
