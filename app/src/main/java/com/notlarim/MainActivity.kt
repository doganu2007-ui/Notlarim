package com.notlarim
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import org.json.*
import java.text.*
import java.util.*

data class N(val id: Long, val t: String, val b: String, val c: Long, val u: Long, val p: Boolean = false, val d: Long = 0, val k: Int = 0)
class Dl(val t: String, val m: String, val ok: String, val f: () -> Unit)

val BG = Color(0xFF070708); val S1 = Color(0xFF0E0E10); val S2 = Color(0xFF161618); val S3 = Color(0xFF1F1F22)
val LN = Color(0x26FFFFFF); val T2 = Color(0xFFA0A0A6); val T3 = Color(0xFF63636A); val RD = Color(0xFFFF453A)
val GR = listOf(S2, Color(0xFF050506), Color(0xFF450E13), Color(0xFF0F254A), Color(0xFF0C3A20))
val CO: Collator = Collator.getInstance(Locale("tr"))

fun br(k: Int): Brush = if (k == 0) SolidColor(S2) else Brush.horizontalGradient(listOf(GR[k], Color(0xFF2E2E33)))
fun tl(n: N) = n.t.ifBlank { "Başlıksız Not" }
fun cmp(s: Int): Comparator<N> = when (s) { 0 -> Comparator { a, b -> CO.compare(tl(a), tl(b)) }; 1 -> compareByDescending { it.c }; else -> compareByDescending { it.u } }
fun ago(t: Long): String { val d = (System.currentTimeMillis() - t) / 1000; return when { d < 45 -> "az önce"; d < 3600 -> "${d / 60} dk önce"; d < 86400 -> "${d / 3600} sa önce"; d < 604800 -> "${d / 86400} gün önce"; else -> SimpleDateFormat("d MMM yyyy", Locale("tr")).format(Date(t)) } }
fun ld(c: Context): List<N> {
    val a = JSONArray(c.getSharedPreferences("n", 0).getString("d", "[]")!!); val now = System.currentTimeMillis()
    return List(a.length()) { a.getJSONObject(it).let { o -> N(o.getLong("i"), o.getString("t"), o.getString("b"), o.getLong("c"), o.getLong("u"), o.getBoolean("p"), o.getLong("d"), o.getInt("k")) } }
        .filter { it.d == 0L || now - it.d < 30 * 86400000L }
}
fun sv(c: Context, l: List<N>) {
    val a = JSONArray(); l.forEach { a.put(JSONObject().put("i", it.id).put("t", it.t).put("b", it.b).put("c", it.c).put("u", it.u).put("p", it.p).put("d", it.d).put("k", it.k)) }
    c.getSharedPreferences("n", 0).edit().putString("d", a.toString()).apply()
}

fun Modifier.ps(f: () -> Unit) = composed {
    val i = remember { MutableInteractionSource() }; val p by i.collectIsPressedAsState()
    val a by animateFloatAsState(if (p) .9f else 1f, spring(.5f, 800f), label = "")
    scale(a).clickable(i, null, onClick = f)
}
@Composable fun T(s: String, c: Color = Color.White, z: Int = 15, w: FontWeight = FontWeight.Bold, m: Modifier = Modifier, o: TextOverflow = TextOverflow.Clip, l: Int = Int.MAX_VALUE) = Text(s, m, c, z.sp, fontWeight = w, overflow = o, maxLines = l)
@Composable fun Ib(i: ImageVector, c: Color = T2, on: Boolean = false, f: () -> Unit) =
    Box(Modifier.size(42.dp).ps(f).clip(CircleShape).background(if (on) S3 else Color.Transparent), Alignment.Center) { Icon(i, null, tint = c, modifier = Modifier.size(22.dp)) }

class MainActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b); enableEdgeToEdge(); setContent { MaterialTheme(colorScheme = darkColorScheme()) { App(this) } } }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable fun NC(n: N, s: Boolean, sm: Boolean, click: () -> Unit, long: () -> Unit) {
    val i = remember { MutableInteractionSource() }; val p by i.collectIsPressedAsState()
    val a by animateFloatAsState(if (p) .97f else 1f, spring(.5f, 700f), label = ""); val sh = RoundedCornerShape(15.dp)
    Box(Modifier.fillMaxWidth().padding(bottom = 8.dp).scale(a).clip(sh).background(br(n.k)).border(1.dp, if (s) Color.White else LN, sh)
        .combinedClickable(interactionSource = i, indication = null, onClick = click, onLongClick = long).padding(16.dp, 14.dp)) {
        Column(Modifier.padding(end = if (sm) 30.dp else 0.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (n.p) { Icon(Icons.Default.PushPin, null, tint = T2, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(6.dp)) }
                T(tl(n), z = 15, w = FontWeight.ExtraBold, o = TextOverflow.Ellipsis, l = 1)
            }
            Spacer(Modifier.height(6.dp)); T(ago(n.u), Color(0xAAFFFFFF), 12)
        }
        if (sm) Box(Modifier.align(Alignment.CenterEnd).size(22.dp).clip(CircleShape).background(if (s) Color.White else Color.Transparent).border(1.5.dp, if (s) Color.White else LN, CircleShape), Alignment.Center) {
            if (s) Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable fun Ed(n: N?, id: Long, ask: (Dl) -> Unit, save: (N) -> Unit, onTrash: () -> Unit, onRestore: () -> Unit, onPurge: () -> Unit, back: () -> Unit) {
    val ro = (n?.d ?: 0L) > 0
    var t by remember { mutableStateOf(n?.t ?: "") }; var b by remember { mutableStateOf(TextFieldValue(n?.b ?: "")) }
    var k by remember { mutableIntStateOf(n?.k ?: 0) }; var pal by remember { mutableStateOf(false) }
    val h = remember { mutableStateListOf(Pair(t, b.text)) }; var hi by remember { mutableIntStateOf(0) }
    fun cm() { if (h[hi] != Pair(t, b.text)) { while (h.size > hi + 1) h.removeAt(h.lastIndex); h.add(Pair(t, b.text)); hi = h.lastIndex } }
    fun go(d: Int) { cm(); val j = hi + d; if (j in h.indices) { hi = j; t = h[j].first; b = TextFieldValue(h[j].second, TextRange(h[j].second.length)) } }
    LaunchedEffect(t, b.text) { delay(500); cm() }
    LaunchedEffect(t, b.text, k) {
        delay(300)
        if (!ro && (t.isNotBlank() || b.text.isNotBlank()) && !(n != null && n.t == t && n.b == b.text && n.k == k)) {
            val o = n ?: N(id, "", "", id, id)
            save(o.copy(t = t, b = b.text, k = k, u = if (o.t == t && o.b == b.text) o.u else System.currentTimeMillis()))
        }
    }
    Column(Modifier.fillMaxSize().background(BG).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Ib(Icons.AutoMirrored.Filled.ArrowBack, Color.White) { back() }; Spacer(Modifier.weight(1f))
            if (!ro) {
                Ib(Icons.AutoMirrored.Filled.Undo, if (hi > 0) T2 else T3) { go(-1) }
                Ib(Icons.AutoMirrored.Filled.Redo, if (hi < h.lastIndex) T2 else T3) { go(1) }
                Ib(Icons.Default.Palette, on = pal) { pal = !pal }
                Ib(Icons.Default.Delete, RD) { if (n == null) back() else ask(Dl("Bu not çöpe taşınsın mı?", "${tl(n)} çöp kutusuna taşınacak. İstersen sonra geri yükleyebilirsin.", "Çöpe taşı", onTrash)) }
            } else {
                Ib(Icons.Default.Restore) { onRestore() }
                Ib(Icons.Default.Delete, RD) { ask(Dl("Kalıcı olarak silinsin mi?", "Bu not tamamen silinecek ve geri getirilemeyecek.", "Kalıcı sil", onPurge)) }
            }
        }
        AnimatedVisibility(pal && !ro) {
            Row(Modifier.padding(22.dp, 10.dp), Arrangement.spacedBy(10.dp)) {
                listOf("Yok", "Siyah", "Kırmızı", "Mavi", "Yeşil").forEachIndexed { i, s ->
                    Column(Modifier.weight(1f).ps { k = i }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(10.dp)).background(br(i)).border(1.5.dp, if (k == i) Color.White else LN, RoundedCornerShape(10.dp)))
                        T(s, if (k == i) Color.White else T2, 11)
                    }
                }
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            BasicTextField(t, { t = it }, Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp), readOnly = ro,
                textStyle = TextStyle(Color.White, 30.sp, FontWeight.Black), cursorBrush = SolidColor(Color.White),
                decorationBox = { f -> if (t.isEmpty()) T("Başlık", T3, 30, FontWeight.Black); f() })
            BasicTextField(b, { b = it }, Modifier.fillMaxWidth().heightIn(min = 400.dp), readOnly = ro,
                textStyle = TextStyle(Color(0xFFDCDCE0), 16.sp, FontWeight.Medium, lineHeight = 28.sp), cursorBrush = SolidColor(Color.White),
                decorationBox = { f -> if (b.text.isEmpty()) T("Yazmaya başlayın...", T3, 16, FontWeight.Medium); f() })
        }
        Row(Modifier.fillMaxWidth().padding(22.dp, 10.dp)) {
            T("${b.text.trim().split(Regex("\\s+")).count { it.isNotEmpty() }} kelime", T3, 12); Spacer(Modifier.width(16.dp)); T("${b.text.length} karakter", T3, 12)
            Spacer(Modifier.weight(1f)); T("Oluşturma: " + SimpleDateFormat("d.M.yyyy HH:mm", Locale("tr")).format(Date(n?.c ?: id)), T3, 12)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable fun App(c: Context) {
    val pf = remember { c.getSharedPreferences("n", 0) }
    var notes by remember { mutableStateOf(ld(c)) }
    fun upd(l: List<N>) { notes = l; sv(c, l) }
    var tab by remember { mutableIntStateOf(0) }; var q by remember { mutableStateOf("") }; var so by remember { mutableIntStateOf(pf.getInt("s", 2)) }
    var menu by remember { mutableStateOf(false) }; var ed by remember { mutableLongStateOf(0L) }; var show by remember { mutableStateOf(false) }
    var sel by remember { mutableStateOf(setOf<Long>()) }; var dl by remember { mutableStateOf<Dl?>(null) }; var sp by remember { mutableStateOf(true) }
    val ime = WindowInsets.isImeVisible; val tr = Locale("tr")
    val vis = notes.filter { (tab == 2) == (it.d > 0) && (tab != 1 || it.p) && (q.isBlank() || tl(it).lowercase(tr).contains(q.trim().lowercase(tr))) }
        .sortedWith(compareByDescending<N> { tab == 0 && it.p }.then(cmp(so)))
    BackHandler(show || sel.isNotEmpty()) { if (show) show = false else sel = emptySet() }
    val sh = RoundedCornerShape(12.dp)
    Box(Modifier.fillMaxSize().background(S1)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(18.dp, 20.dp, 18.dp, 0.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Crossfade(tab, label = "") { T(listOf("Notlarım", "Sabitlenenler", "Çöp kutusu")[it], z = 28, w = FontWeight.Black) }
                Box(Modifier.size(40.dp).ps { ed = System.currentTimeMillis(); show = true; sel = emptySet() }.clip(sh)
                    .background(Brush.linearGradient(listOf(Color.White, Color(0xFF8E8E94)))), Alignment.Center) { Icon(Icons.Default.Add, null, tint = Color.Black) }
            }
            Row(Modifier.fillMaxWidth().padding(18.dp, 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).height(40.dp).clip(sh).background(S2).border(1.dp, LN, sh).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = T3, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp))
                    BasicTextField(q, { q = it }, Modifier.fillMaxWidth(), singleLine = true, textStyle = TextStyle(Color.White, 15.sp, FontWeight.Bold),
                        cursorBrush = SolidColor(Color.White), decorationBox = { f -> if (q.isEmpty()) T("Başlıkta ara…", T3); f() })
                }
                Spacer(Modifier.width(8.dp))
                Box {
                    Ib(Icons.AutoMirrored.Filled.Sort, on = menu) { menu = true }
                    DropdownMenu(menu, { menu = false }, Modifier.background(S2)) {
                        listOf("Alfabetik sıra", "Oluşturulma tarihi", "Son düzenlenenler").forEachIndexed { i, s ->
                            DropdownMenuItem({ T(s, if (i == so) Color.White else T2, 14) }, { so = i; pf.edit().putInt("s", i).apply(); menu = false },
                                trailingIcon = { if (i == so) Icon(Icons.Default.Check, null, tint = Color.White) })
                        }
                    }
                }
            }
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(18.dp, 4.dp, 18.dp, 100.dp)) {
                if (vis.isEmpty()) item { Box(Modifier.fillMaxWidth().padding(60.dp), Alignment.Center) { T(if (q.isNotBlank()) "Eşleşen not yok" else if (tab == 2) "Çöp kutusu boş" else if (tab == 1) "Sabitlenmiş not yok" else "Henüz not yok", T3) } }
                items(vis, key = { it.id }) { n ->
                    NC(n, n.id in sel, sel.isNotEmpty(), { if (sel.isNotEmpty()) sel = if (n.id in sel) sel - n.id else sel + n.id else { ed = n.id; show = true } }, { sel = sel + n.id })
                }
            }
        }
        AnimatedVisibility(!ime && sel.isEmpty(), Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
            Row(Modifier.padding(bottom = 14.dp).navigationBarsPadding().clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF232327), Color(0xFF0C0C0E))))
                .border(1.dp, LN, CircleShape).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(Icons.Default.Description, Icons.Default.PushPin, Icons.Default.Delete).forEachIndexed { i, ic ->
                    val cnt = when (i) { 0 -> notes.count { it.d == 0L }; 1 -> notes.count { it.d == 0L && it.p }; else -> notes.count { it.d > 0 } }
                    Box(Modifier.size(62.dp, 54.dp).ps { tab = i; sel = emptySet() }.clip(CircleShape).background(if (tab == i) S3 else Color.Transparent), Alignment.Center) {
                        Icon(ic, null, tint = if (i == 2) RD else if (tab == i) Color.White else T3, modifier = Modifier.size(26.dp))
                        if (cnt > 0) Box(Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 9.dp).defaultMinSize(17.dp, 17.dp).background(Color.White, CircleShape).padding(horizontal = 4.dp), Alignment.Center) { T("$cnt", Color.Black, 10, FontWeight.Black) }
                    }
                }
            }
        }
        AnimatedVisibility(sel.isNotEmpty(), Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
            val s16 = RoundedCornerShape(16.dp)
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(36.dp, 0.dp, 36.dp, 12.dp).clip(s16).background(S2).border(1.dp, LN, s16).padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
                Ib(Icons.Default.Close) { sel = emptySet() }
                T("${sel.size} seçildi", m = Modifier.weight(1f).padding(start = 6.dp), z = 14, w = FontWeight.ExtraBold)
                T("Tümü", T2, 14, m = Modifier.ps { sel = vis.map { it.id }.toSet() }.padding(8.dp))
                if (tab != 2) { val all = notes.filter { it.id in sel }.all { it.p }; Ib(Icons.Default.PushPin) { upd(notes.map { if (it.id in sel) it.copy(p = !all) else it }); sel = emptySet() } }
                Ib(Icons.Default.Delete, RD) {
                    dl = if (tab == 2) Dl("Kalıcı olarak silinsin mi?", "${sel.size} not tamamen silinecek ve geri getirilemeyecek.", "Kalıcı sil") { upd(notes.filter { it.id !in sel }); sel = emptySet() }
                    else Dl("Notlar çöpe taşınsın mı?", "${sel.size} not çöp kutusuna taşınacak. İstersen sonra geri yükleyebilirsin.", "Çöpe taşı") { upd(notes.map { if (it.id in sel) it.copy(d = System.currentTimeMillis()) else it }); sel = emptySet() }
                }
            }
        }
        AnimatedVisibility(show, enter = slideInHorizontally { it } + fadeIn(), exit = slideOutHorizontally { it } + fadeOut()) {
            key(ed) {
                Ed(notes.find { it.id == ed }, ed, { dl = it }, { x -> upd(if (notes.any { it.id == x.id }) notes.map { if (it.id == x.id) x else it } else notes + x) },
                    { upd(notes.map { if (it.id == ed) it.copy(d = System.currentTimeMillis()) else it }); show = false },
                    { upd(notes.map { if (it.id == ed) it.copy(d = 0, u = System.currentTimeMillis()) else it }); show = false; tab = 0 },
                    { upd(notes.filter { it.id != ed }); show = false }, { show = false })
            }
        }
        dl?.let { d ->
            AlertDialog({ dl = null }, confirmButton = { TextButton({ dl = null; d.f() }) { T(d.ok, RD, 15, FontWeight.ExtraBold) } },
                dismissButton = { TextButton({ dl = null }) { T("Vazgeç", T2, 15, FontWeight.ExtraBold) } },
                title = { T(d.t, z = 18, w = FontWeight.Black) }, text = { T(d.m, T2, 14, FontWeight.SemiBold) }, containerColor = S2)
        }
        val sc = remember { Animatable(.78f) }
        LaunchedEffect(Unit) { launch { sc.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }; delay(1600); sp = false }
        val sa by animateFloatAsState(if (sp) 1f else 0f, tween(500), label = "")
        if (sa > 0f) Box(Modifier.fillMaxSize().alpha(sa).background(Brush.radialGradient(listOf(Color(0xFF1C1C20), Color(0xFF050506)))).pointerInput(Unit) {}, Alignment.Center) {
            Text("Notlarım", Modifier.scale(sc.value).alpha(((sc.value - .78f) / .22f).coerceIn(0f, 1f)), Color.White, 48.sp, fontWeight = FontWeight.Black)
        }
    }
}
