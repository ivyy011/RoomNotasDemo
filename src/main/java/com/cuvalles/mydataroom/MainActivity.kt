package com.cuvalles.mydataroom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cuvalles.mydataroom.data.local.AppDatabase
import com.cuvalles.mydataroom.data.local.entity.Tarea
import com.cuvalles.mydataroom.data.local.entity.Usuario
import com.cuvalles.mydataroom.ui.theme.MyDataRoomTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getDatabase(this)

        setContent {
            MyDataRoomTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DataRoomScreen(
                        db = db,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun DataRoomScreen(db: AppDatabase, modifier: Modifier = Modifier) {
    val coroutineScope = rememberCoroutineScope()
    val usuarios by db.usuarioDao().getUsuarios().collectAsState(initial = emptyList())
    val tareas by db.tareaDao().getTareas().collectAsState(initial = emptyList())

    var usuarioActualId by remember { mutableStateOf<Int?>(null) }
    var tituloTarea by remember { mutableStateOf("") }
    var paginasText by remember { mutableStateOf("1") }




    LaunchedEffect(usuarios) {
        if (usuarios.isEmpty()) {
            coroutineScope.launch {
                val newId = db.usuarioDao().insert(
                    Usuario(
                        nombre = "Usuario",
                        apellido = "Ejemplo",
                        edad = 25,
                        estatura = 1.75f,
                        peso = 70.0f
                    )
                )
                usuarioActualId = newId.toInt()
            }
        } else if (usuarioActualId == null) {
            usuarioActualId = usuarios.first().uid
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Gestor de Tareas (Room DB)",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))


        OutlinedTextField(
            value = tituloTarea,
            onValueChange = { tituloTarea = it },
            label = { Text("Título de la tarea") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = paginasText,
            onValueChange = { paginasText = it },
            label = { Text("Número de páginas") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val currentUserId = usuarioActualId ?: return@Button
                val paginas = paginasText.toIntOrNull() ?: 1
                if (tituloTarea.isNotBlank()) {
                    coroutineScope.launch {
                        db.tareaDao().insert(
                            Tarea(
                                titulo = tituloTarea,
                                completado = false,
                                paginas = paginas,
                                usuarioId = currentUserId
                            )
                        )
                        tituloTarea = ""
                        paginasText = "1"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar Tarea")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Lista de Tareas:",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(tareas, key = { it.id }) { tarea ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = tarea.completado,
                            onCheckedChange = { isChecked ->
                                coroutineScope.launch {
                                    db.tareaDao().update(tarea.copy(completado = isChecked))
                                }
                            }
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        ) {
                            Text(
                                text = tarea.titulo,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Páginas: ${tarea.paginas}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    db.tareaDao().delete(tarea)
                                }
                            }
                        ) {
                            Text("❌")
                        }
                    }
                }
            }
        }
    }
}
