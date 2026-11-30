package br.com.novameridiana

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Black = Color(0xFF000000)
private val Ink = Color(0xFF080808)
private val Panel = Color(0xFF171717)
private val Edge = Color(0xFF383838)
private val White = Color(0xFFF4F4F4)
private val Muted = Color(0xFFAAAAAA)
private val Red = Color(0xFFFF646B)
private val Yellow = Color(0xFFFFD66A)
private val Blue = Color(0xFF9ED9FF)
private val Shape = RoundedCornerShape(10.dp)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = HeroStore(applicationContext)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = White, onPrimary = Black,
                background = Ink, onBackground = White, surface = Panel, onSurface = White,
                secondary = Muted, error = Red, outline = Edge)) {
                Surface(Modifier.fillMaxSize(), color = Black) { NovaMeridiana(store) }
            }
        }
    }
}

@Composable
private fun NovaMeridiana(store: HeroStore) {
    var hero by remember { mutableStateOf(store.load()) }
    var screen by rememberSaveable { mutableStateOf("splash") }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var feedback by rememberSaveable { mutableStateOf("") }
    var defeat by rememberSaveable { mutableStateOf("") }
    var exitBroken by rememberSaveable { mutableStateOf(false) }
    var switching by remember { mutableStateOf(false) }
    var outgoingHero by remember { mutableStateOf<Hero?>(null) }
    val opacity = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    fun go(next: String, fade: Boolean = false) {
        if (switching) return
        switching = true
        scope.launch {
            if (fade) opacity.animateTo(0f, tween(420))
            else opacity.snapTo(0f)
            feedback = ""
            screen = next
            outgoingHero = null
            if (fade) delay(180)
            opacity.animateTo(1f, tween(if (fade) 420 else 220))
            switching = false
        }
    }
    fun resume(current: Hero) = when {
        !current.introSeen -> go("intro", true)
        current.finished && !current.endingSeen -> go("ending", true)
        current.finished -> go("final", true)
        else -> go("mission")
    }
    // A introdução e o epílogo são obrigatórios. O botão Sair é uma brincadeira
    // dentro do jogo; o Android continua permitindo sair pelo botão/gesto do sistema.
    BackHandler(enabled = screen != "home" || switching) {
        if (!switching && screen !in setOf("splash", "intro", "ending")) go("home")
    }
    if (screen == "splash") {
        SplashScreen { go("home", true) }
    } else {
        val narrative = screen in setOf("intro", "ending", "extra")
        Column(Modifier.fillMaxSize().graphicsLayer { alpha = opacity.value }
            .background(if (narrative || screen == "defeat" || screen == "final") Black else Ink)) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (screen) {
                    "home" -> HomeScreen(hero, exitBroken, { exitBroken = true },
                        onCreate = { if (!switching) { if (hero == null) go("create") else confirm = true } },
                        onContinue = { if (!switching) hero?.let { resume(it) } },
                        onExtra = { go("extra", true) })
                    "create" -> CreateScreen(onBack = { go("home") }, onSave = { candidate ->
                        if (switching) false else if (store.save(candidate)) {
                            hero = candidate; go("intro", true); true
                        } else false
                    })
                    "intro" -> StoryScreen("CAPÍTULO I", Story.intro, "Continuar →", switching, feedback) {
                        val current = hero
                        if (!switching && current != null) {
                            val updated = current.copy(introSeen = true)
                            if (store.save(updated)) { hero = updated; go("mission", true) }
                            else feedback = "Não foi possível salvar. Tente novamente."
                        } else if (current == null) go("home")
                    }
                    "mission" -> {
                        val current = outgoingHero ?: hero
                        if (current != null && current.introSeen && !current.finished) {
                            MissionScreen(current, feedback, switching, { go("home") }) { index, choice ->
                                val latest = hero
                                if (!switching && latest != null) {
                                    val result = Game.answer(latest, index, choice)
                                    when (result.kind) {
                                        ResultKind.INVALID -> feedback = result.message
                                        ResultKind.DEFEAT -> {
                                            if (store.clear()) {
                                                outgoingHero = latest; defeat = result.message; hero = null; go("defeat", true)
                                            } else feedback = "Não foi possível registrar a derrota. Tente novamente."
                                        }
                                        ResultKind.SUCCESS -> {
                                            val updated = result.hero!!
                                            if (store.save(updated)) {
                                                hero = updated; feedback = ""
                                                if (updated.finished) { outgoingHero = latest; go("ending", true) }
                                            } else feedback = "Não foi possível salvar. Tente novamente."
                                        }
                                    }
                                }
                            }
                        } else {
                            // A última resposta altera o herói antes do fade de saída.
                            if (switching) Box(Modifier.fillMaxSize())
                            else LaunchedEffect(current) { if (current == null) go("home") else resume(current) }
                        }
                    }
                    "ending" -> StoryScreen("SOBREVIVA", Story.ending, "Continuar →", switching, feedback) {
                        val current = hero
                        if (!switching && current != null && current.finished) {
                            val updated = current.copy(endingSeen = true)
                            if (store.save(updated)) { hero = updated; go("final", true) }
                            else feedback = "Não foi possível salvar. Tente novamente."
                        } else if (!switching) go("home")
                    }
                    "defeat" -> ResultScreen(false, defeat, null) { go("home", true) }
                    "final" -> ResultScreen(true, "Fim do capítulo 1", hero) { go("home", true) }
                    "extra" -> StoryScreen("EXTRA", Story.extra, "Voltar para a tela inicial →", switching, "") { go("home", true) }
                    else -> LaunchedEffect(Unit) { go("home") }
                }
            }
            Footer()
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Iniciar uma nova jornada?") },
        text = { Text("Seu progresso atual será substituído quando você salvar o novo personagem.") },
        confirmButton = { TextButton(onClick = { confirm = false; go("create") }) { Text("Iniciar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}

@Composable
private fun Footer() {
    Text("Ajudante: GPT 6-2  ·  v1.1", color = Muted, fontSize = 11.sp,
        letterSpacing = 0.6.sp, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp))
}

@Composable
private fun Logo(modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.meridiana_logo), "Símbolo de Nova Meridiana", modifier)
}

@Composable
private fun SplashScreen(onDone: () -> Unit) {
    val appear = remember { Animatable(0f) }
    val zoom = remember { Animatable(0.86f) }
    val currentDone by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) {
        launch { zoom.animateTo(1f, tween(1250, easing = FastOutSlowInEasing)) }
        appear.animateTo(1f, tween(900)); delay(750)
        appear.animateTo(0f, tween(500)); currentDone()
    }
    Box(Modifier.fillMaxSize().background(Black), contentAlignment = Alignment.Center) {
        Column(Modifier.graphicsLayer { alpha = appear.value; scaleX = zoom.value; scaleY = zoom.value },
            horizontalAlignment = Alignment.CenterHorizontally) {
            Logo(Modifier.size(210.dp))
            Spacer(Modifier.height(15.dp))
            Text("NOVA MERIDIANA", color = White, fontFamily = FontFamily.Serif, fontSize = 24.sp,
                letterSpacing = 3.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp), content = content)
}

@Composable
private fun Heading(kicker: String, title: String, subtitle: String = "") {
    Text(kicker, color = Muted, fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.SemiBold)
    Text(title, color = White, fontFamily = FontFamily.Serif, fontSize = 31.sp, fontWeight = FontWeight.Normal)
    if (subtitle.isNotEmpty()) Text(subtitle, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
}

@Composable
private fun Primary(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 49.dp), shape = Shape) {
        Text(label, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Secondary(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = Shape) { Text(label, textAlign = TextAlign.Center) }
}

@Composable
private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, Shape).border(1.dp, Edge, Shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
}

@Composable
private fun Stats(hero: Hero) {
    val progress by animateFloatAsState(hero.progress, tween(520), label = "xp")
    PanelCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(hero.name, color = White, fontFamily = FontFamily.Serif, fontSize = 23.sp)
                Text(hero.role.label, color = Muted, fontSize = 13.sp)
            }
            Text("NÍVEL ${hero.level}", fontSize = 12.sp, letterSpacing = 1.sp, color = if (hero.finished) Yellow else White)
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(5.dp),
            color = Blue, trackColor = Edge)
        Text("${hero.xp} / ${Missions.totalXp} XP", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun HomeScreen(hero: Hero?, exitBroken: Boolean, onBreak: () -> Unit,
                       onCreate: () -> Unit, onContinue: () -> Unit, onExtra: () -> Unit) = Page {
    Column(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Logo(Modifier.size(155.dp))
        Spacer(Modifier.height(6.dp))
        Text("Nova Meridiana", fontSize = 34.sp, color = White, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
        Spacer(Modifier.height(7.dp))
        Text("S O B R E V I V A", fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center)
    }
    Spacer(Modifier.height(10.dp))
    if (hero != null) {
        Stats(hero)
        Primary(if (hero.finished) "Ver final" else "Continuar", onContinue)
        Secondary("Iniciar", onClick = onCreate)
    } else Primary("Iniciar", onCreate)
    Secondary("Extra", onClick = onExtra)
    ExitButton(exitBroken, onBreak)
    Text("CAPÍTULO I  /  OFFLINE", modifier = Modifier.fillMaxWidth(), color = Muted,
        textAlign = TextAlign.Center, fontSize = 10.sp, letterSpacing = 2.sp)
}

@Composable
private fun ExitButton(broken: Boolean, onBreak: () -> Unit) {
    val shake = remember { Animatable(0f) }
    val cut = remember { Animatable(if (broken) 1f else 0f) }
    val scope = rememberCoroutineScope()
    var animating by remember { mutableStateOf(false) }
    val fill by androidx.compose.animation.animateColorAsState(if (broken) Color(0xFF3A1114) else Color.Transparent, tween(250), label = "exit fill")
    val tint by androidx.compose.animation.animateColorAsState(if (broken) Red else White, tween(250), label = "exit color")
    Box(Modifier.fillMaxWidth().heightIn(min = 52.dp).graphicsLayer { translationX = shake.value; rotationZ = shake.value / 8f }
        .background(fill, Shape).border(1.dp, if (broken) Red.copy(alpha = .65f) else Edge, Shape)
        .clickable(enabled = !broken && !animating, role = Role.Button) {
            animating = true
            scope.launch {
                shake.animateTo(0f, keyframes {
                    durationMillis = 500
                    -13f at 55; 12f at 110; -10f at 165; 9f at 220; -7f at 275; 5f at 330; -3f at 390; 0f at 500
                })
                onBreak()
                cut.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
                animating = false
            }
        }.padding(14.dp), contentAlignment = Alignment.Center) {
        Text("Sair", color = tint, fontWeight = FontWeight.Medium)
        Canvas(Modifier.matchParentSize()) {
            if (cut.value > 0f) {
                val start = Offset(size.width * .16f, size.height * .90f)
                val end = Offset(size.width * .84f, size.height * .10f)
                val current = start + (end - start) * cut.value
                drawLine(Red.copy(alpha = .3f), start, current, 7.dp.toPx())
                drawLine(Red, start, current, 2.dp.toPx())
            }
        }
    }
}

@Composable
private fun CreateScreen(onBack: () -> Unit, onSave: (Hero) -> Boolean) = Page {
    var name by rememberSaveable { mutableStateOf("") }
    var roleName by rememberSaveable { mutableStateOf(HeroClass.WARRIOR.name) }
    var error by rememberSaveable { mutableStateOf("") }
    Heading("NOVA MERIDIANA / I", "Criar personagem", "Antes de despertar, escolha quem você é.")
    OutlinedTextField(value = name, onValueChange = { name = it; error = "" },
        label = { Text("Nome do personagem") }, singleLine = true, isError = error.isNotEmpty(),
        modifier = Modifier.fillMaxWidth(), supportingText = { Text(if (error.isEmpty()) "2 a 20 caracteres" else error) })
    Text("ESCOLHA SUA CLASSE", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
    HeroClass.values().forEach { role ->
        val selected = roleName == role.name
        val border by androidx.compose.animation.animateColorAsState(if (selected) White else Edge, tween(200), label = "class")
        Row(Modifier.fillMaxWidth().background(Panel, Shape).border(1.dp, border, Shape)
            .clickable(role = Role.RadioButton) { roleName = role.name }.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(role.symbol, fontFamily = FontFamily.Serif, fontSize = 23.sp, color = if (selected) White else Muted,
                textAlign = TextAlign.Center, modifier = Modifier.width(45.dp))
            Column(Modifier.weight(1f)) {
                Text(role.label, fontWeight = FontWeight.SemiBold)
                Text(role.description, color = Muted, fontSize = 13.sp)
            }
            RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(8.dp))
        }
    }
    Primary("Salvar personagem") {
        val candidate = Game.create(name, HeroClass.valueOf(roleName))
        error = if (candidate == null) Game.nameError(name).orEmpty()
        else if (!onSave(candidate)) "Não foi possível salvar. Tente novamente." else ""
    }
    Secondary("Voltar para a tela inicial", onClick = onBack)
}

@Composable
private fun MissionScreen(hero: Hero, feedback: String, switching: Boolean, onBack: () -> Unit,
                          onAnswer: (Int, Int) -> Unit) = Page {
    Heading("NOVA MERIDIANA", "Missão: Sobreviva")
    Stats(hero)
    val index = hero.completed
    val mission = Missions.all[index]
    key(index) {
        val reveal = remember { Animatable(0f) }
        LaunchedEffect(Unit) { reveal.animateTo(1f, tween(340)) }
        Column(Modifier.fillMaxWidth().alpha(reveal.value), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PanelCard {
                Text(mission.title, color = White, fontFamily = FontFamily.Serif, fontSize = 25.sp)
                Text(mission.story, color = Muted, lineHeight = 24.sp)
                Spacer(Modifier.height(2.dp))
                Text(mission.question, fontWeight = FontWeight.Medium, color = White, lineHeight = 23.sp)
            }
            mission.answers.forEachIndexed { choice, answer ->
                Secondary(answer, enabled = !switching) { onAnswer(index, choice) }
            }
        }
    }
    if (feedback.isNotEmpty()) Text(feedback, color = Red)
    Secondary("Voltar para a tela inicial", enabled = !switching, onClick = onBack)
}

@Composable
private fun StoryScreen(kicker: String, story: String, nextLabel: String, switching: Boolean,
                        feedback: String, onNext: () -> Unit) {
    var count by rememberSaveable(story) { mutableIntStateOf(0) }
    val scroll = rememberScrollState()
    val context = LocalContext.current
    var audioReady by remember { mutableStateOf(false) }
    val pool = remember {
        SoundPool.Builder().setMaxStreams(3).setAudioAttributes(AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    }
    val sound = remember(pool) {
        pool.setOnLoadCompleteListener { _, _, status -> audioReady = status == 0 }
        pool.load(context, R.raw.key_click, 1)
    }
    DisposableEffect(pool) { onDispose { pool.release() } }
    LaunchedEffect(story) {
        if (count == 0) delay(680)
        while (count < story.length) {
            val ch = story[count]
            count++
            if (!ch.isWhitespace() && audioReady) pool.play(sound, .20f, .20f, 0, 0, 1f)
            delay(when (ch) { '.', '!', '?' -> 180L; ',', ';' -> 80L; else -> 29L })
        }
    }
    LaunchedEffect(count, scroll.maxValue) {
        if (count > 0) scroll.scrollTo(scroll.maxValue)
    }
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 27.dp, vertical = 30.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(kicker, color = Muted, fontSize = 11.sp, letterSpacing = 3.sp)
        Text(story.take(count), color = White, fontSize = 18.sp, lineHeight = 28.sp, fontFamily = FontFamily.Serif)
        AnimatedVisibility(visible = count == story.length, enter = fadeIn(tween(400))) {
            GlowLink(nextLabel, enabled = !switching, onClick = onNext)
        }
        if (feedback.isNotEmpty()) Text(feedback, color = Red)
    }
}

@Composable
private fun GlowLink(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    val pulse = rememberInfiniteTransition(label = "continue")
    val glow by pulse.animateFloat(.0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "glow")
    Text(label, color = White.copy(alpha = .74f + .26f * glow),
        style = TextStyle(fontSize = 17.sp, fontFamily = FontFamily.Serif,
            shadow = Shadow(White.copy(alpha = .55f * glow), Offset.Zero, 2f + 9f * glow)),
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 13.dp), textAlign = TextAlign.Center)
}

@Composable
private fun ResultScreen(won: Boolean, message: String, hero: Hero?, onHome: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Logo(Modifier.size(105.dp))
        Spacer(Modifier.height(24.dp))
        Text(if (won) "Obrigado por jogar" else "Derrota, você morreu", fontFamily = FontFamily.Serif,
            fontSize = 32.sp, lineHeight = 37.sp, color = if (won) Yellow else Red, textAlign = TextAlign.Center)
        Spacer(Modifier.height(15.dp))
        Text(message, color = if (won) White else Muted, fontSize = 17.sp, lineHeight = 25.sp, textAlign = TextAlign.Center)
        if (won && hero != null) {
            Spacer(Modifier.height(24.dp)); Stats(hero)
        }
        Spacer(Modifier.height(25.dp))
        GlowLink("Voltar para a tela inicial", onClick = onHome)
    }
}
