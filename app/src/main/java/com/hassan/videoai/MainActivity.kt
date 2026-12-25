package com.hassan.videoai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF090D0B)
private val Emerald = Color(0xFF00B879)
private val Gold = Color(0xFFE3B341)
private val Panel = Color(0xFF151D19)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HassanVideoApp() }
    }
}

@Composable
fun HassanVideoApp() {
    var language by remember { mutableStateOf("FR") }
    var page by remember { mutableStateOf("home") }
    val isFr = language == "FR"
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Emerald, secondary = Gold, background = Black, surface = Panel
    )) {
        Column(
            modifier = Modifier.fillMaxSize().background(Black).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("HASSAN VIDEO AI", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(if (isFr) "Crée. Monte. Inspire." else "Ƙirƙira. Gyara. Ƙarfafa.", color = Color.LightGray)
                }
                OutlinedButton(onClick = { language = if (isFr) "HA" else "FR" }) { Text(language) }
            }
            when (page) {
                "home" -> {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                if (isFr) "Bienvenue dans ton studio vidéo" else "Barka da zuwa ɗakin bidiyo",
                                color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isFr) "Une première version de ton application Android." else "Farkon sigar manhajarka ta Android.",
                                color = Color.LightGray
                            )
                            Button(onClick = { page = "studio" }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (isFr) "Ouvrir le studio" else "Buɗe ɗakin gyara")
                            }
                        }
                    }
                    MenuButton(if (isFr) "Ma bibliothèque" else "Taskar bidiyo") { page = "library" }
                    MenuButton(if (isFr) "Mon compte" else "Asusuna") { page = "account" }
                }
                "studio" -> PlaceholderPage(
                    if (isFr) "Studio de montage" else "Wurin gyaran bidiyo",
                    if (isFr) "L'importation, la timeline, les effets et l'export seront ajoutés dans les prochaines étapes." else "Za a ƙara shigar da bidiyo, tasiri da fitarwa a matakai na gaba.",
                    isFr
                ) { page = "home" }
                "library" -> PlaceholderPage(
                    if (isFr) "Bibliothèque" else "Taska",
                    if (isFr) "Tes projets vidéo apparaîtront ici." else "Ayyukan bidiyoyinka za su bayyana a nan.",
                    isFr
                ) { page = "home" }
                else -> PlaceholderPage(
                    if (isFr) "Compte utilisateur" else "Asusun mai amfani",
                    if (isFr) "L'inscription par e-mail sera intégrée dans une prochaine version." else "Za a ƙara rajista ta imel a sigar gaba.",
                    isFr
                ) { page = "home" }
            }
            Spacer(Modifier.weight(1f))
            Text("Version 0.1.0 • Prototype de démarrage", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun MenuButton(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
}

@Composable
private fun PlaceholderPage(title: String, description: String, isFr: Boolean, back: () -> Unit) {
    Text(title, color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text(description, color = Color.LightGray)
    Button(onClick = back) { Text(if (isFr) "Retour à l'accueil" else "Komawa gida") }
}
