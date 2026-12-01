package com.motocare.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

/** Cambia entre las pestañas inferiores sin apilar pantallas repetidas. */
fun NavController.irTab(ruta: String) {
    navigate(ruta) {
        popUpTo("home") { inclusive = ruta == "home" }
        launchSingleTop = true
    }
}

private fun argId() = listOf(navArgument("id") { type = NavType.LongType })

@Composable
fun AppNav(vm: MainViewModel) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = if (vm.onboarded) "home" else "bienvenida") {
        composable("bienvenida") {
            BienvenidaScreen(vm) {
                nav.navigate("home") { popUpTo("bienvenida") { inclusive = true } }
            }
        }
        composable("home") { HomeScreen(vm, nav) }
        composable("profile") { PerfilScreen(vm, nav) }
        composable("agregar") { AgregarMotoScreen(vm, nav) }
        composable("editar/{id}", arguments = argId()) { e ->
            EditarMotoScreen(vm, nav, e.arguments?.getLong("id") ?: -1L)
        }

        composable("configurar/{id}", arguments = argId()) { e ->
            ConfigurarScreen(vm, nav, e.arguments?.getLong("id") ?: -1L)
        }
        composable("consumible/{id}", arguments = argId()) { e ->
            ConsumibleScreen(vm, e.arguments?.getLong("id") ?: -1L) { nav.popBackStack() }
        }
        composable("historial/{id}", arguments = argId()) { e ->
            HistorialScreen(vm, e.arguments?.getLong("id") ?: -1L) { nav.popBackStack() }
        }
        composable("recordatorios/{id}", arguments = argId()) { e ->
            RecordatoriosScreen(vm, e.arguments?.getLong("id") ?: -1L) { nav.popBackStack() }
        }
        composable("menu/{id}", arguments = argId()) { e ->
            MenuPrincipalScreen(vm, e.arguments?.getLong("id") ?: -1L) { nav.popBackStack() }
        }

        composable("notificaciones") { NotificacionesScreen(vm) { nav.popBackStack() } }
        composable("respaldo") { RespaldoScreen(vm) { nav.popBackStack() } }
        composable("terminos") { TerminosScreen { nav.popBackStack() } }
    }
}
