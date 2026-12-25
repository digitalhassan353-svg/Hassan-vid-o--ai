package com.hassan.videoai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
                                if (isFr) "Prépare des vidéos et réalise tes montages depuis ton téléphone." else "Shirya bidiyo kuma gyara su daga wayarka.",
                                color = Color.LightGray
                            )
                            Button(onClick = { page = "ai" }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (isFr) "Créer une vidéo avec l'IA" else "Ƙirƙiri bidiyo da AI")
                            }
                            OutlinedButton(onClick = { page = "studio" }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (isFr) "Ouvrir le studio de montage" else "Buɗe ɗakin gyara")
                            }
                        }
                    }
                    MenuButton(if (isFr) "Ma bibliothèque" else "Taskar bidiyo") { page = "library" }
                    MenuButton(if (isFr) "Mon compte" else "Asusuna") { page = "account" }
                }
                "ai" -> AiVideoPage(isFr = isFr, back = { page = "home" })
                "studio" -> PlaceholderPage(
                    if (isFr) "Studio de montage" else "Wurin gyaran bidiyo",
                    if (isFr) "L'importation, la timeline, les effets et l'export MP4 seront ajoutés dans les prochaines étapes." else "Za a ƙara shigar da bidiyo, timeline, tasiri da fitarwa a matakai na gaba.",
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
            Text("Version 0.2.0 • Espace de création IA en préparation", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AiVideoPage(isFr: Boolean, back: () -> Unit) {
    var subject by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("2") }
    var voice by remember { mutableStateOf("FR") }
    var prepared by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(if (isFr) "Créer une vidéo avec l'IA" else "Ƙirƙiri bidiyo da AI",
            color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            if (isFr) "Décris simplement ton idée. L'objectif est que l'IA prépare le scénario, les scènes, les images et la narration automatiquement."
            else "Bayyana ra'ayinka. Manufar ita ce AI ta shirya labari, hotuna da murya kai tsaye.",
            color = Color.LightGray
        )
        Text(if (isFr) "Ton sujet ou ton texte" else "Maudu'i ko rubutunka", color = Color.White, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it; prepared = false },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            placeholder = { Text(if (isFr) "Exemple : Présente les avantages de l'intelligence artificielle pour les jeunes Africains..." else "Misali: Bayyana amfanin AI ga matasan Afirka...") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Emerald,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Emerald
            )
        )
        Text(if (isFr) "Durée souhaitée" else "Tsawon lokaci", color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(selected = duration == "2", onClick = { duration = "2"; prepared = false }, label = { Text(if (isFr) "2 minutes" else "Minti 2") })
            FilterChip(selected = duration == "3", onClick = { duration = "3"; prepared = false }, label = { Text(if (isFr) "3 minutes" else "Minti 3") })
        }
        Text(if (isFr) "Langue de la narration" else "Harshen murya", color = Color.White, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(selected = voice == "FR", onClick = { voice = "FR"; prepared = false }, label = { Text("Français") })
            FilterChip(selected = voice == "HA", onClick = { voice = "HA"; prepared = false }, label = { Text("Hausa") })
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(if (isFr) "Mode automatique prévu" else "Tsarin atomatik", color = Gold, fontWeight = FontWeight.Bold)
                Text(
                    if (isFr) "L'IA proposera les scènes, les visuels, la voix, les sous-titres et la musique. Tu pourras ensuite modifier le résultat."
                    else "AI za ta samar da hotuna, murya, rubutun ƙasa da kiɗa. Za ka iya gyara sakamakon daga baya.",
                    color = Color.LightGray
                )
            }
        }
        Button(
            onClick = { prepared = subject.isNotBlank() },
            enabled = subject.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (isFr) "Préparer mon projet" else "Shirya aikina") }
        if (prepared) {
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isFr) "Projet préparé" else "An shirya aikin", color = Emerald, fontWeight = FontWeight.Bold)
                    Text(if (isFr) "Durée : $duration minutes" else "Tsawon lokaci: minti $duration", color = Color.White)
                    Text(if (isFr) "Narration : ${if (voice == "FR") "Français" else "Hausa"}" else "Murya: ${if (voice == "FR") "Faransanci" else "Hausa"}", color = Color.White)
                    Text(if (isFr) "Sujet enregistré dans cet écran. La connexion au moteur IA pour produire les scènes et le fichier vidéo sera développée ensuite." else "An shirya maudu'in. Za a haɗa injin AI domin samar da bidiyo a mataki na gaba.", color = Color.LightGray)
                }
            }
        }
        OutlinedButton(onClick = back, modifier = Modifier.fillMaxWidth()) {
            Text(if (isFr) "Retour à l'accueil" else "Komawa gida")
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
