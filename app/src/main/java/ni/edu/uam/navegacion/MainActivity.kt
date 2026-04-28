package ni.edu.uam.navegacion

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter

// --- CONFIGURACIÓN DE COLORES CONRAP ---
val CelesteConrap = Color(0xFF4FC3F7)
val CelesteOscuro = Color(0xFF0288D1)

// Estados globales (se mantienen)
var nombreGlobal by mutableStateOf("")
var edadGlobal by mutableStateOf("")
var cifGlobal by mutableStateOf("")
var facultadGlobal by mutableStateOf("FIA")
var fotoUriGlobal by mutableStateOf<Uri?>(null)
var planSeleccionado by mutableStateOf("")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(primary = CelesteOscuro, secondary = CelesteConrap)
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavegacion()
                }
            }
        }
    }
}

@Composable
fun AppNavegacion() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "registro") {
        composable("registro") { PantallaRegistro(navController) }
        composable("planes") { PantallaPlanes(navController) }
        composable("detalle") { PantallaDetalle(navController) }
        composable("perfil") { PantallaPerfil(navController) }
    }
}

// --- PANTALLA 1: REGISTRO (SIN CAMBIOS FUNCIONALES) ---
@Composable
fun PantallaRegistro(navController: NavHostController) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoUriGlobal = it }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Registro Clientes", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = CelesteOscuro)
            Spacer(modifier = Modifier.height(24.dp))
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(modifier = Modifier.size(130.dp).clip(CircleShape).background(Color.LightGray).border(3.dp, CelesteConrap, CircleShape), contentAlignment = Alignment.Center) {
                    if (fotoUriGlobal != null) Image(painter = rememberAsyncImagePainter(fotoUriGlobal), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    else Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(60.dp))
                }
                SmallFloatingActionButton(onClick = { launcher.launch("image/*") }, containerColor = CelesteConrap) { Icon(Icons.Default.AddAPhoto, "") }
            }
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(value = nombreGlobal, onValueChange = { nombreGlobal = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(12.dp))
            Row {
                OutlinedTextField(value = edadGlobal, onValueChange = { if(it.all { c -> c.isDigit() }) edadGlobal = it }, label = { Text("Edad") }, modifier = Modifier.weight(1f), singleLine = true)
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(value = cifGlobal, onValueChange = { cifGlobal = it }, label = { Text("CIF") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Spacer(modifier = Modifier.height(30.dp))
            Button(onClick = { navController.navigate("planes") }, enabled = nombreGlobal.isNotEmpty(), modifier = Modifier.fillMaxWidth().height(55.dp), colors = ButtonDefaults.buttonColors(containerColor = CelesteOscuro)) {
                Text("SIGUIENTE")
            }
        }
    }
}

// --- PANTALLA DE PLANES CONRAP (DISEÑO Y ANIMACIÓN) ---
@Composable
fun PantallaPlanes(navController: NavHostController) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true } // Dispara la animación al entrar

    Column(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(CelesteConrap.copy(0.2f), Color.White))).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(visible = visible, enter = fadeIn(tween(1000)) + expandVertically()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Wifi, contentDescription = null, tint = CelesteOscuro, modifier = Modifier.size(60.dp))
                Text("Bienvenido a CONRAP", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = CelesteOscuro)
                Text(
                    "Ofreciendo los mejores planes de internet del norte del país. ¡Conéctate con nosotros!",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val planes = listOf(
            Plan("Básico Hogar", "20 Mbps", "$25", Icons.Default.Home),
            Plan("Plan Pro", "60 Mbps", "$45", Icons.Default.Speed),
            Plan("Gamer Ultra", "150 Mbps", "$75", Icons.Default.RocketLaunch)
        )

        planes.forEachIndexed { index, plan ->
            AnimatedVisibility(visible = visible, enter = slideInHorizontally(tween(500 + (index * 200)))) {
                Card(
                    onClick = { planSeleccionado = plan.nombre },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (planSeleccionado == plan.nombre) CelesteConrap else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(if (planSeleccionado == plan.nombre) 10.dp else 2.dp)
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(plan.icono, contentDescription = null, tint = if (planSeleccionado == plan.nombre) Color.White else CelesteOscuro, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.nombre, fontWeight = FontWeight.Bold, color = if (planSeleccionado == plan.nombre) Color.White else Color.Black)
                            Text(plan.velocidad, color = if (planSeleccionado == plan.nombre) Color.White.copy(0.8f) else Color.Gray)
                        }
                        Text(plan.precio, fontSize = 20.sp, fontWeight = FontWeight.Black, color = if (planSeleccionado == plan.nombre) Color.White else CelesteOscuro)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { navController.navigate("detalle") },
            enabled = planSeleccionado.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CelesteOscuro)
        ) {
            Text("CONTRATAR AHORA", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

data class Plan(val nombre: String, val velocidad: String, val precio: String, val icono: androidx.compose.ui.graphics.vector.ImageVector)

// --- PANTALLAS RESTANTES (SE MANTIENEN CON EL NUEVO TEMA) ---
@Composable
fun PantallaDetalle(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.VerifiedUser, "", modifier = Modifier.size(100.dp), tint = CelesteOscuro)
            Text("¡Confirmado!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(40.dp))
            Button(onClick = { navController.navigate("perfil") }) { Text("VER PERFIL FINAL") }
        }
    }
}

@Composable
fun PantallaPerfil(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize().background(CelesteConrap.copy(0.1f)), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.fillMaxWidth().padding(24.dp), elevation = CardDefaults.cardElevation(15.dp), shape = RoundedCornerShape(30.dp)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Perfil del Usuario para iniciar", color = Color.Gray)
                Divider(modifier = Modifier.padding(vertical = 12.dp), color = CelesteConrap)
                Image(painter = rememberAsyncImagePainter(fotoUriGlobal), contentDescription = null, modifier = Modifier.size(140.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                Spacer(modifier = Modifier.height(16.dp))
                Text(nombreGlobal.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp, color = CelesteOscuro)
                Text("Plan: $planSeleccionado", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("CIF", fontSize = 12.sp, color = Color.Gray)
                        Text(cifGlobal, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("FACULTAD", fontSize = 12.sp, color = Color.Gray)
                        Text(facultadGlobal, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
                Button(onClick = { navController.navigate("registro") { popUpTo(0) } }, modifier = Modifier.fillMaxWidth()) { Text("SALIR") }
            }
        }
    }
}