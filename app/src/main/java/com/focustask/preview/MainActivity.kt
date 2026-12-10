package com.focustask.preview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.focustask.preview.data.preferences.Appearance
import com.focustask.preview.data.preferences.AppearanceStore
import com.focustask.preview.ui.theme.FocusTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = AppearanceStore(applicationContext)
        setContent {
            val appearance by store.flow.collectAsState(initial = Appearance())
            val scope = rememberCoroutineScope()
            var error by rememberSaveable { mutableStateOf(false) }
            FocusTheme(appearance) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    App(appearance, error) { value -> scope.launch {
                        try { store.save(value); error=false } catch (e: java.io.IOException) { error=true }
                    } }
                }
            }
        }
    }
}
private data class Destination(val route: String, val title: String, val glyph: String, val hint: String)
private val destinations = listOf(
    Destination("today", "امروز", "◉", "موتور تمرکز روزانه در فازهای بعد اضافه می‌شود."),
    Destination("tasks", "کارها", "☑", "تسک‌ها، صندوق ورودی، لیست‌ها و ماتریس"),
    Destination("timeline", "تقویم", "▦", "برنامه‌ریزی روزانه، هفتگی و ماهانه"),
    Destination("goals", "اهداف", "◎", "اهداف، پروژه‌ها و تمرکز هفتگی"),
    Destination("notes", "یادداشت‌ها", "≡", "یادداشت‌های مستقل، چک‌لیست و برچسب‌ها")
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun App(appearance: Appearance, error: Boolean, onSave: (Appearance)->Unit) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "today"
    val current = destinations.find { it.route == route }
    Scaffold(
        topBar={ TopAppBar(title={ Text(current?.title ?: "تنظیمات") }, actions={
            if(route != "settings") TextButton(onClick={nav.navigate("settings") { launchSingleTop=true }}) { Text("تنظیمات") }
            else TextButton(onClick={nav.popBackStack()}) { Text("بازگشت") }
        }) },
        bottomBar={ if(current != null) NavigationBar {
            destinations.forEach { item -> NavigationBarItem(selected=route==item.route, onClick={
                nav.navigate(item.route) { popUpTo(nav.graph.findStartDestination().id) { saveState=true }; launchSingleTop=true; restoreState=true }
            }, icon={ Text(item.glyph) }, label={ Text(item.title, maxLines=2) }) }
        } }
    ) { padding ->
        NavHost(navController=nav, startDestination="today", modifier=Modifier.padding(padding).fillMaxSize()) {
            destinations.forEach { destination -> composable(destination.route) { Placeholder(destination) } }
            composable("settings") { Settings(appearance,error,onSave) }
        }
    }
}
@Composable private fun Placeholder(destination: Destination) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Text("Focus Task", style=MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(destination.title, style=MaterialTheme.typography.titleLarge)
            Text(destination.hint)
            Text("نسخه آزمایشی زیرساخت؛ این بخش هنوز به دیتابیس متصل نیست.", style=MaterialTheme.typography.bodySmall)
        } }
    }
}
@Composable private fun Settings(appearance: Appearance, error: Boolean, onSave: (Appearance)->Unit) {
    var mode by rememberSaveable(appearance.mode) { mutableStateOf(appearance.mode) }
    var scale by rememberSaveable(appearance.scale) { mutableFloatStateOf(appearance.scale) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("ظاهر و شخصی‌سازی", style=MaterialTheme.typography.titleLarge)
        Text("تم")
        listOf("SYSTEM" to "مطابق گوشی", "LIGHT" to "روشن", "DARK" to "تاریک").forEach { (key,label) ->
            Row { RadioButton(selected=mode==key,onClick={mode=key}); Text(label,Modifier.padding(top=12.dp)) }
        }
        Text("اندازه قلم: ${ (scale * 100).toInt() }٪")
        Slider(value=scale,onValueChange={scale=it},valueRange=0.85f..1.6f)
        Button(onClick={onSave(Appearance(mode,scale))}) { Text("اعمال") }
        OutlinedButton(onClick={mode="SYSTEM"; scale=1f; onSave(Appearance())}) { Text("بازنشانی") }
        if(error) Text("ذخیره تنظیمات انجام نشد. دوباره تلاش کنید.",color=MaterialTheme.colorScheme.error)
        Text("در این نسخه فقط تم و اندازه کلی قلم فعال‌اند. انتخاب فونت، پالت سفارشی و سایر گزینه‌ها در فاز تکمیل تنظیمات اضافه می‌شوند.",style=MaterialTheme.typography.bodySmall)
    }
}
