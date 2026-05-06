package com.example.labo3pdm

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.labo3pdm.ui.theme.Labo3PDMTheme


val nombresGlobal = mutableStateListOf<String>()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Labo3PDMTheme {
                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "main_graph",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        navigation(
                            startDestination = "menu",
                            route = "main_graph"
                        ) {
                            composable("menu") {
                                MenuScreen(
                                    onIrLista = { navController.navigate("lista") },
                                    onIrSensores = { navController.navigate("sensores") }
                                )
                            }

                            composable("lista") {
                                NameListScreen(
                                    onVolver = { navController.popBackStack() },
                                    onVerDetalle = { id -> navController.navigate("detail/$id") }
                                )
                            }

                            composable("sensores") {
                                SensorScreen(
                                    onVolver = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = "detail/{itemId}",
                                arguments = listOf(
                                    navArgument("itemId") { type = NavType.IntType }
                                )
                            ) { entry ->
                                val itemId = entry.arguments?.getInt("itemId") ?: 0
                                DetailScreen(
                                    itemId = itemId,
                                    onVolver = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuScreen(onIrLista: () -> Unit, onIrSensores: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Menú Principal - Labo 3", fontSize = 24.sp, color = Color(0xFF333333))
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onIrLista,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
        ) { Text("Ir a Lista", color = Color.White) }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onIrSensores,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
        ) { Text("Ir a Sensores", color = Color.White) }
    }
}

@Composable
fun NameListScreen(onVolver: () -> Unit, onVerDetalle: (Int) -> Unit) {
    val usuario = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Lista de Nombres", fontSize = 22.sp, color = Color(0xFF333333))
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = usuario.value,
            onValueChange = { usuario.value = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "Nombre") },
            label = { Text("Nombre") }
        )
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (usuario.value.isNotBlank()) {
                    nombresGlobal.add(usuario.value)
                    usuario.value = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
        ) {
            Text(text = "Guardar", color = Color.White)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Listado de nombres y\nposición en la lista", color = Color(0xFF333333))
            Button(
                onClick = { nombresGlobal.clear() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373))
            ) {
                Text(text = "Limpiar", color = Color.White)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFE0E0E0))
                .padding(4.dp)
        ) {
            itemsIndexed(nombresGlobal) { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "${index + 1}. $item", color = Color(0xFF333333))
                    Button(
                        onClick = { onVerDetalle(index + 1) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
                    ) {
                        Text(text = "Ver detalle", color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onVolver,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
        ) { Text("Volver", color = Color.White) }
    }
}

@Composable
fun SensorScreen(onVolver: () -> Unit) {
    val context = LocalContext.current
    val x = remember { mutableFloatStateOf(0f) }
    val y = remember { mutableFloatStateOf(0f) }
    val z = remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                x.floatValue = event.values[0]
                y.floatValue = event.values[1]
                z.floatValue = event.values[2]
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, acelerometro, SensorManager.SENSOR_DELAY_UI)

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Pantalla de Sensores", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Giroscópio", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "X: ${"%.2f".format(x.floatValue)}")
        Text(text = "Y: ${"%.2f".format(y.floatValue)}")
        Text(text = "Z: ${"%.2f".format(z.floatValue)}")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onVolver) { Text("Volver") }
    }
}


@Composable
fun DetailScreen(itemId: Int, onVolver: () -> Unit) {
    val nombre = nombresGlobal.getOrNull(itemId - 1) ?: "Desconocido"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Detalle #$itemId", fontSize = 24.sp, color = Color(0xFF333333))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Nombre: $nombre", fontSize = 18.sp, color = Color(0xFF4A90E2))
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onVolver,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2))
        ) { Text("Volver", color = Color.White) }
    }
}

@Preview(showBackground = true)
@Composable
fun MenuScreenPreview() {
    Labo3PDMTheme {
        MenuScreen(onIrLista = {}, onIrSensores = {})
    }
}

@Preview(showBackground = true)
@Composable
fun NameListScreenPreview() {
    Labo3PDMTheme {
        NameListScreen(onVolver = {}, onVerDetalle = {})
    }
}

@Preview(showBackground = true)
@Composable
fun SensorScreenPreview() {
    Labo3PDMTheme {
        SensorScreen(onVolver = {})
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    Labo3PDMTheme {
        DetailScreen(itemId = 1, onVolver = {})
    }
}