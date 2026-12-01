package dev.kevin.kevcloche.android

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.solver.Verdict
import dev.kevin.kevcloche.domain.solver.Verifier
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Parcours complet sur un vrai Android : accueil, première affaire gagnée en un geste, affaires
 * suivantes, accusation sans preuve, fausse accusation reprise, retour système (pause), reprise après
 * fermeture, indice, carnet et réglages.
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
        onNodeWithTag(tag).performClick()
        waitForIdle()
    }

    private fun capture(name: String) {
        rule.waitForIdle()
        val shot: Bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        val dir = File(context.getExternalFilesDir(null), "captures").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { shot.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
    }

    private fun answer(number: Int): Verdict.Unique = checkNotNull(Verifier.solve(Campaign.level(number)))

    /** Résout l'affaire : le détail qui cloche (s'il n'est pas déjà entouré), puis le menteur. */
    private fun win(number: Int) {
        val case = Campaign.level(number)
        val a = answer(number)
        if (!case.given) rule.tap("detail-${a.key}")
        if (case.witnesses.size > 1) rule.tap("cloche-${a.liar}")
        rule.waitTag("victoire")
    }

    private fun next() {
        rule.tap("suivant")
        rule.waitGone("victoire")
    }

    @Test
    fun deLAccueilALaSixiemeAffaire() {
        // Premier geste : accueil, un bouton, la photo. Moins de dix secondes, deux écrans.
        rule.waitTag("ecran-accueil")
        capture("01-accueil")
        rule.tap("jouer")
        val key = answer(1).key
        rule.waitTag("detail-$key")
        val firstGesture = SystemClock.elapsedRealtime() - launchedAt
        assertTrue("Premier geste possible après $firstGesture ms", firstGesture < FIRST_GESTURE_MS)
        capture("02-affaire-1")
        rule.tap("detail-$key")
        rule.waitTag("victoire")
        capture("03-victoire")
        next()

        // Affaire 2 : le détail est entouré, on désigne le menteur.
        capture("04-detail-donne")
        win(2)
        next()
        // Affaire 3 : accuser sans preuve, le carnet de l'inspectrice explique quoi faire.
        rule.tap("cloche-${answer(3).liar}")
        capture("05-sans-preuve")
        win(3)
        next()
        win(LAST_LESSON)
        next()

        // Affaire 5 : fausse accusation, expliquée, reprise d'un toucher.
        val five = answer(WRONG_CASE)
        rule.tap("detail-${five.key}")
        rule.tap("cloche-${(five.liar + 1) % Campaign.level(WRONG_CASE).witnesses.size}")
        rule.waitTag("echec")
        capture("06-echec")
        rule.tap("annuler-dernier")
        rule.waitGone("echec")
        rule.tap("cloche-${five.liar}")
        rule.waitTag("victoire")
        next()

        // Affaire 6 : le détail trouvé, retour système (pause), puis l'appli se ferme et reprend l'enquête.
        val six = answer(WRONG_CASE + 1)
        rule.tap("detail-${six.key}")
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
        capture("09-reprise-indice")
        rule.tap("cloche-${six.liar}")
        rule.waitTag("victoire")
        rule.tap("victoire-accueil")
        rule.waitTag("ecran-accueil")

        // Carnet d'enquêtes et réglages.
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
        const val WRONG_CASE = 5
    }
}
