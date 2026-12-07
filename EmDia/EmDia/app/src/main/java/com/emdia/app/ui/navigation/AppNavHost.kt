package com.emdia.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.emdia.app.ui.screens.CadastroScreen
import com.emdia.app.ui.screens.FormularioScreen
import com.emdia.app.ui.screens.HomeScreen
import com.emdia.app.ui.screens.LimitesScreen
import com.emdia.app.ui.screens.ListaScreen
import com.emdia.app.ui.screens.LoginScreen
import com.emdia.app.ui.theme.Cores
import com.emdia.app.ui.viewmodel.AppViewModelProvider
import com.emdia.app.ui.viewmodel.SessaoViewModel

object Rotas {
    const val LOGIN = "login"
    const val CADASTRO = "cadastro"
    const val HOME = "home"
    const val LISTA = "pendencias"
    const val LIMITES = "limites"
    const val FORMULARIO = "formulario?id={id}"

    fun formulario(id: String? = null): String = if (id == null) "formulario" else "formulario?id=$id"
}

private data class ItemBarra(val rota: String, val rotulo: String, val icone: ImageVector)

private val itensBarra = listOf(
    ItemBarra(Rotas.HOME, "Início", Icons.Outlined.GridView),
    ItemBarra(Rotas.LISTA, "Pendências", Icons.Outlined.Checklist),
    ItemBarra(Rotas.LIMITES, "Limites", Icons.Outlined.Tune)
)

@Composable
fun AppNavHost(
    sessao: SessaoViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val navController = rememberNavController()
    val logado by sessao.logado.collectAsStateWithLifecycle()
    val destinoInicial = remember { if (logado) Rotas.HOME else Rotas.LOGIN }

    // Login/logout acontecem fora das telas (AuthStateListener): a navegação apenas reage.
    LaunchedEffect(logado) {
        val rota = navController.currentDestination?.route ?: return@LaunchedEffect
        val emAuth = rota == Rotas.LOGIN || rota == Rotas.CADASTRO
        if (logado && emAuth) {
            navController.navigate(Rotas.HOME) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        } else if (!logado && !emAuth) {
            navController.navigate(Rotas.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    val mostrarBarra = rotaAtual in itensBarra.map { it.rota }

    Scaffold(
        containerColor = Cores.Fundo,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (mostrarBarra) {
                BarraNavegacao(rotaAtual = rotaAtual, navController = navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = destinoInicial,
            modifier = Modifier.padding(padding)
        ) {
            composable(Rotas.LOGIN) {
                LoginScreen(aoCriarConta = { navController.navigate(Rotas.CADASTRO) })
            }
            composable(Rotas.CADASTRO) {
                CadastroScreen(aoVoltarParaLogin = { navController.popBackStack() })
            }
            composable(Rotas.HOME) {
                HomeScreen(
                    aoNovaPendencia = { navController.navigate(Rotas.formulario()) },
                    aoAbrirPendencia = { navController.navigate(Rotas.formulario(it)) }
                )
            }
            composable(Rotas.LISTA) {
                ListaScreen(
                    aoNovaPendencia = { navController.navigate(Rotas.formulario()) },
                    aoAbrirPendencia = { navController.navigate(Rotas.formulario(it)) }
                )
            }
            composable(Rotas.LIMITES) {
                LimitesScreen(aoSair = sessao::sair)
            }
            composable(
                route = Rotas.FORMULARIO,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                FormularioScreen(aoVoltar = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun BarraNavegacao(rotaAtual: String?, navController: NavHostController) {
    NavigationBar(containerColor = Cores.Superficie) {
        itensBarra.forEach { item ->
            NavigationBarItem(
                selected = rotaAtual == item.rota,
                onClick = {
                    navController.navigate(item.rota) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icone, contentDescription = item.rotulo) },
                label = { Text(item.rotulo) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Cores.VerdeEscuro,
                    selectedTextColor = Cores.VerdeEscuro,
                    unselectedIconColor = Cores.TextoSecundario,
                    unselectedTextColor = Cores.TextoSecundario,
                    indicatorColor = Cores.VerdeClaro
                )
            )
        }
    }
}
