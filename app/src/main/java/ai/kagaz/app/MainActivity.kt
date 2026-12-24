package ai.kagaz.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import ai.kagaz.app.billing.Billing
import ai.kagaz.app.ui.*

sealed interface Route {
    data object Home : Route
    data class Detail(val id: String) : Route
    data class Check(val id: String) : Route
    data class Ready(val id: String) : Route
}

class MainActivity : ComponentActivity() {

    private lateinit var billing: Billing

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        billing = Billing(this).also { it.start() }

        setContent {
            var route by remember { mutableStateOf<Route>(Route.Home) }
            val prefs = getSharedPreferences(Lang.PREFS, Context.MODE_PRIVATE)
            var lang by remember { mutableStateOf(prefs.getString(Lang.KEY_LANG, "hi") ?: "hi") }
            var isPro by remember { mutableStateOf(prefs.getBoolean(Lang.KEY_PRO, false)) }

            KagazTheme {
                when (val r = route) {
                    is Route.Home -> HomeScreen(lang, { l ->
                        lang = l
                        prefs.edit().putString(Lang.KEY_LANG, l).apply()
                    }, { route = Route.Detail(it) })

                    is Route.Detail -> ServiceScreen(r.id, lang, { route = Route.Home }, { route = Route.Check(r.id) })

                    is Route.Check -> ChecklistScreen(r.id, lang, { route = Route.Detail(r.id) }, { route = Route.Ready(r.id) })

                    is Route.Ready -> ReadyScreen(
                        r.id,
                        lang,
                        isPro,
                        { route = Route.Check(r.id) },
                        {
                            billing.buy(this@MainActivity)
                            isPro = prefs.getBoolean(Lang.KEY_PRO, false)
                        }
                    )
                }
            }
        }
    }
}
