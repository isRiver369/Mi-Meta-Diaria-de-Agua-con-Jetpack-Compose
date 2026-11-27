package com.riveraisrael.mimetadiariadeagua
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Pantalla { Configuracion, Principal }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Preferencias(this)

        // REINICIO DE CONTADOR - CAMBIO DE DIA
        val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (prefs.fecha() != hoy) {
            prefs.guardarVasos(0)
            prefs.guardarFecha(hoy)
        }

        setContent { AguaApp(prefs) }
    }
}

// COMPOSABLE RAIZ
@Composable
fun AguaApp(prefs: Preferencias) {
    var pantalla by remember {
        mutableStateOf(
            if (prefs.nombre().isBlank()) Pantalla.Configuracion else Pantalla.Principal
        )
    }
    var nombre by remember { mutableStateOf(prefs.nombre()) }
    var meta by remember { mutableStateOf(prefs.meta()) }
    var vasos by remember { mutableStateOf(prefs.vasos()) }
    var oscuro by remember { mutableStateOf(prefs.modoOscuro()) }

    MaterialTheme(colorScheme = if (oscuro) darkColorScheme() else lightColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize()) {
            when (pantalla) {
                Pantalla.Configuracion -> ConfiguracionScreen(
                    nombre = nombre,
                    meta = meta,
                    oscuro = oscuro,
                    onNombre = { nombre = it },
                    onSumarMeta = {
                        meta = (meta + 1).coerceAtMost(15)
                        prefs.guardarMeta(meta)
                    },
                    onRestarMeta = {
                        meta = (meta - 1).coerceAtLeast(1)
                        prefs.guardarMeta(meta)
                    },
                    onOscuro = {
                        oscuro = it
                        prefs.guardarModoOscuro(it)
                    },
                    onGuardar = {
                        if (nombre.isNotBlank()) {
                            prefs.guardarNombre(nombre)
                            pantalla = Pantalla.Principal
                        }
                    },
                    onCerrarSesion = {
                        prefs.borrarTodo()
                        nombre = ""
                        meta = 8
                        vasos = 0
                        oscuro = false
                    }
                )

                Pantalla.Principal -> PrincipalScreen(
                    nombre = nombre,
                    vasos = vasos,
                    meta = meta,
                    onSumar = {
                        vasos += 1
                        prefs.guardarVasos(vasos)
                    },
                    onRestar = {
                        vasos = (vasos - 1).coerceAtLeast(0)
                        prefs.guardarVasos(vasos)
                    },
                    onReiniciar = {
                        vasos = 0
                        prefs.guardarVasos(0)
                    },
                    onAjustes = { pantalla = Pantalla.Configuracion }
                )
            }
        }
    }
}

// PANTALLA CONFIGURACION
@Composable
fun ConfiguracionScreen(
    nombre: String,
    meta: Int,
    oscuro: Boolean,
    onNombre: (String) -> Unit,
    onSumarMeta: () -> Unit,
    onRestarMeta: () -> Unit,
    onOscuro: (Boolean) -> Unit,
    onGuardar: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Configuración", fontSize = 28.sp)

        OutlinedTextField(
            value = nombre,
            onValueChange = onNombre,
            label = { Text("Tu nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Meta diaria: $meta vasos")
        BotonesMasMenos(onRestarMeta, onSumarMeta)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Modo oscuro")
            Switch(checked = oscuro, onCheckedChange = onOscuro)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onGuardar, enabled = nombre.isNotBlank()) { Text("Guardar") }
            OutlinedButton(onClick = onCerrarSesion) { Text("Cerrar sesión") }
        }
    }
}

// PANTALLA PRINCIPAL
@Composable
fun PrincipalScreen(
    nombre: String,
    vasos: Int,
    meta: Int,
    onSumar: () -> Unit,
    onRestar: () -> Unit,
    onReiniciar: () -> Unit,
    onAjustes: () -> Unit
) {
    val progreso = (vasos.toFloat() / meta).coerceIn(0f, 1f)

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hola, $nombre", fontSize = 24.sp)
            Button(onClick = onAjustes) { Text("Ajustes") }
        }

        Text("Hoy has tomado")
        Text(
            "$vasos / $meta",
            fontSize = 48.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        LinearProgressIndicator(progress = { progreso }, modifier = Modifier.fillMaxWidth())

        if (vasos >= meta) {
            Text("¡Meta cumplida!", fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
        }

        BotonesMasMenos(onRestar, onSumar)

        OutlinedButton(onClick = onReiniciar) { Text("Reiniciar día") }
    }
}

// BUTONES + -
@Composable
fun BotonesMasMenos(onMenos: () -> Unit, onMas: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Button(onClick = onMenos) { Text("−") }
        Button(onClick = onMas) { Text("+") }
    }
}

// PREVIEWS
@Preview(showBackground = true)
@Composable
fun ConfiguracionPreview() {
    MaterialTheme {
        ConfiguracionScreen("Ana", 8, false, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
fun PrincipalPreview() {
    MaterialTheme {
        PrincipalScreen("Ana", 5, 8, {}, {}, {}, {})
    }
}