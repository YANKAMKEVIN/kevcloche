package dev.kevin.kevcloche.android

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.model.Village
import dev.kevin.kit.i18n.AppLanguage
import dev.kevin.kit.i18n.LanguagePreference
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Parcours complet sur un vrai Android : accueil, première scène gagnée en un geste, scènes
 * suivantes, fausse alerte expliquée, trop de fausses alertes puis reprise, retour système (pause),
 * reprise après fermeture, loupe d'indice, carnet et réglages.
 * Mesure le temps jusqu'au premier geste et prend une capture à chaque étape (récupérées par la CI).
 */
@RunWith(AndroidJUnit4::class)
class GameJourneyTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private var launchedAt = 0L

    @Before
    fun launch() {
        context
            .getSharedPreferences("kevcloche", 0)
            .edit()
            .clear()
            .putString(LanguagePreference.KEY, AppLanguage.FRENCH.code)
            .commit()
        launchedAt = SystemClock.elapsedRealtime()
        scenario = ActivityScenario.launch(Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_FAST, true))
    }

    @After
    fun close() = scenario.close()

    private fun ComposeTestRule.exists(tag: String) = onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeTestRule.waitTag(tag: String) = waitUntil(TIMEOUT) { exists(tag) }

    private fun ComposeTestRule.waitGone(tag: String) = waitUntil(TIMEOUT) { !exists(tag) }

    private fun ComposeTestRule.tap(tag: String) {
        waitTag(tag)
        // Un bouton au bas d'un écran qui défile doit d'abord être amené à l'écran.
        if (onAllNodes(hasTestTag(tag) and hasAnyAncestor(hasScrollAction())).fetchSemanticsNodes().isNotEmpty()) {
            onNodeWithTag(tag).performScrollTo()
        }
        onNodeWithTag(tag).performClick()
        waitForIdle()
    }

    private fun capture(name: String) {
        rule.waitForIdle()
        val shot: Bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        val dir = File(context.getExternalFilesDir(null), "captures").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { shot.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
    }

    private fun normals(village: Village): List<Int> = village.props.indices - village.anomalies.toSet()

    /** Gagne la scène : touche chaque anomalie pas encore trouvée. */
    private fun win(
        number: Int,
        found: Set<Int> = emptySet(),
    ) {
        Campaign
            .level(number)
            .anomalies
            .filter { it !in found }
            .forEach { rule.tap("element-$it") }
        rule.waitTag("victoire")
    }

    private fun next() {
        rule.tap("suivant")
        rule.waitGone("victoire")
    }

    @Test
    fun deLAccueilALaSixiemeScene() {
        // Premier geste : accueil, un bouton, la scène. Moins de dix secondes, deux écrans.
        rule.waitTag("ecran-accueil")
        capture("01-accueil")
        rule.tap("jouer")
        val key = Campaign.level(1).anomalies.single()
        rule.waitTag("element-$key")
        val firstGesture = SystemClock.elapsedRealtime() - launchedAt
        assertTrue("Premier geste possible après $firstGesture ms", firstGesture < FIRST_GESTURE_MS)
        capture("02-scene-1")
        rule.tap("element-$key")
        rule.waitTag("victoire")
        capture("03-victoire")
        next()

        // Scène 2 : deux anomalies, deux cloches.
        capture("04-deux-cloches")
        win(2)
        next()
        // Scène 3 : une fausse alerte, que Jaco explique.
        rule.tap("element-${normals(Campaign.level(3)).first()}")
        capture("05-fausse-alerte")
        win(3)
        next()
        win(LAST_LESSON)
        next()

        // Scène 5 : trop de fausses alertes, expliqué ; on reprend en gardant ses cloches.
        val five = Campaign.level(LOST_SCENE)
        val first = five.anomalies.first()
        rule.tap("element-$first")
        normals(five).take(five.alerts).forEach { rule.tap("element-$it") }
        rule.waitTag("echec")
        capture("06-echec")
        rule.tap("reprendre-partie")
        rule.waitGone("echec")
        win(LOST_SCENE, setOf(first))
        next()

        // Scène 6 : une anomalie trouvée, retour système (pause), puis l'appli se ferme et reprend la partie.
        val six = Campaign.level(LOST_SCENE + 1).anomalies.first()
        rule.tap("element-$six")
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitTag("pause-fenetre")
        capture("07-pause")
        rule.tap("accueil")
        rule.waitTag("ecran-accueil")
        capture("08-accueil-en-cours")
        scenario.recreate()
        rule.waitTag("ecran-accueil")
        rule.tap("jouer")
        rule.waitTag("ecran-partie")
        rule.tap("indice")
        capture("09-reprise-loupe")
        win(LOST_SCENE + 1, setOf(six))
        rule.tap("victoire-accueil")
        rule.waitTag("ecran-accueil")

        // Carnet de tournée (et cabinet des bizarreries), puis réglages.
        rule.tap("carnet")
        rule.waitTag("ecran-carnet")
        capture("10-carnet")
        rule.tap("retour")
        rule.waitTag("ecran-accueil")
        rule.tap("reglages")
        rule.waitTag("ecran-reglages")
        capture("11-reglages")
        rule.tap("retour")
        rule.waitTag("ecran-accueil")
    }

    private companion object {
        const val TIMEOUT = 30_000L
        const val PNG_QUALITY = 100
        const val FIRST_GESTURE_MS = 10_000L
        const val LAST_LESSON = 4
        const val LOST_SCENE = 5
    }
}
