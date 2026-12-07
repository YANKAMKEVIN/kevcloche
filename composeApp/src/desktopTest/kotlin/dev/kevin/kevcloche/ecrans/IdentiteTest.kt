package dev.kevin.kevcloche.ecrans

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import dev.kevin.kevcloche.App
import dev.kevin.kevcloche.di.appModules
import dev.kevin.kevcloche.domain.model.Progress
import dev.kevin.kevcloche.domain.repository.ProgressRepository
import dev.kevin.kevcloche.presentation.AppConfig
import dev.kevin.kevcloche.presentation.home.HomeUiState
import dev.kevin.kevcloche.ui.components.LocalAnimated
import dev.kevin.kevcloche.ui.components.Press
import dev.kevin.kevcloche.ui.home.HomeScreenContent
import dev.kevin.kevcloche.ui.theme.ClocheTheme
import dev.kevin.kit.i18n.AppLanguage
import dev.kevin.kit.i18n.LanguagePreference
import dev.kevin.kit.save.MemoryStore
import dev.kevin.kit.ui.NoHaptics
import dev.kevin.kit.ui.NoSounds
import dev.kevin.kit.ui.PlatformServices
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import java.awt.image.BufferedImage
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * L'identité « page de journal en deux couleurs » : le verbe et les entrées de la une, le bandeau lu
 * comme titre, l'accessibilité des nouvelles commandes (coupons, encadrés, objets de la rubrique jeux),
 * et le mouvement signature (les plaques se recalent et la cloche tinte une fois, puis plus rien ne
 * bouge ; immobile dès la première image quand les animations sont coupées).
 */
@OptIn(ExperimentalTestApi::class)
class IdentiteTest {
    private fun start(language: AppLanguage = AppLanguage.FRENCH) {
        stopKoin()
        val store = MemoryStore().also { LanguagePreference(it).select(language) }
        startKoin {
            modules(appModules(PlatformServices(store, NoHaptics, NoSounds, edgeSwipeBack = false), AppConfig(fast = true, version = "t")))
        }
        GlobalContext.get().get<ProgressRepository>().update { Progress(level = LEVEL, stars = List(LEVEL - 1) { 2 }) }
    }

    @AfterTest
    fun stop() = stopKoin()

    @Test
    fun `la une dit Chercher l erreur et n offre que ses quatre entrees`() =
        runDesktopComposeUiTest(WIDTH * 2, HEIGHT * 2) {
            start()
            setContent { Phone(WIDTH, HEIGHT) { App() } }
            waitTag("ecran-accueil")
            onNodeWithTag("jouer").assert(hasText("Chercher l’erreur", substring = true))
            onNodeWithTag("jouer").assert(hasText("Scène $LEVEL", substring = true))
            val entries =
                onAllNodes(hasClickAction())
                    .fetchSemanticsNodes()
                    .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
                    .toSet()
            assertEquals(setOf("jouer", "jour", "carnet", "reglages"), entries)
            // Le bandeau du journal est le titre de l'écran, lu d'un seul tenant ; le numéro suit la scène.
            assertTrue(onAllNodes(isHeading() and hasText("Ça cloche")).fetchSemanticsNodes().isNotEmpty())
            assertTrue(onAllNodes(hasText("N° $LEVEL", substring = true)).fetchSemanticsNodes().isNotEmpty())
            assertTrue(onAllNodes(hasTestTag("jeu-des-erreurs")).fetchSemanticsNodes().isNotEmpty())
            assertTrue(onAllNodes(hasText("pages", substring = true)).fetchSemanticsNodes().isNotEmpty())
        }

    @Test
    fun `le verbe est traduit`() =
        runDesktopComposeUiTest(WIDTH * 2, HEIGHT * 2) {
            start(AppLanguage.ENGLISH)
            setContent { Phone(WIDTH, HEIGHT) { App() } }
            waitTag("ecran-accueil")
            onNodeWithTag("jouer").assert(hasText("Find the mistake", substring = true))
            // Le nom du journal reste « Ça cloche » dans toutes les langues.
            assertTrue(onAllNodes(isHeading() and hasText("Ça cloche")).fetchSemanticsNodes().isNotEmpty())
        }

    @Test
    fun `coupons - encadres et objets de la rubrique sont des boutons nommes d au moins 48 dp`() =
        runDesktopComposeUiTest(WIDTH * 2, HEIGHT * 2) {
            start()
            setContent { Phone(WIDTH, HEIGHT) { App() } }
            waitTag("ecran-accueil")
            listOf("jouer", "jour", "carnet", "reglages").forEach { assertNamedButton(it) }
            onNodeWithTag("jouer").performClick()
            waitTag("ecran-partie")
            listOf("pause", "indice", "recommencer").forEach { assertNamedButton(it) }
            onNodeWithTag("pause").performClick()
            waitTag("pause-fenetre")
            listOf("reprendre", "accueil").forEach { assertNamedButton(it) }
        }

    @Test
    fun `sans animations la une est imprimee et immobile des la premiere image`() =
        runDesktopComposeUiTest(WIDTH * 2, HEIGHT * 2) {
            mainClock.autoAdvance = false
            home(animated = false)
            settleFonts()
            val first = shot()
            mainClock.advanceTimeBy(Press.TOTAL_MS * 2L)
            assertTrue(same(first, shot()), "la une bouge alors que les animations sont coupées")
        }

    @Test
    fun `les plaques se recalent et la cloche tinte une fois puis plus rien ne bouge`() =
        runDesktopComposeUiTest(WIDTH * 2, HEIGHT * 2) {
            mainClock.autoAdvance = false
            home(animated = true)
            settleFonts()
            val opening = shot()
            mainClock.advanceTimeBy(Press.TOTAL_MS + MARGIN_MS)
            val rested = shot()
            assertFalse(same(opening, rested), "rien n'a bougé à l'ouverture")
            mainClock.advanceTimeBy(Press.TOTAL_MS * 2L)
            assertTrue(same(rested, shot()), "la une bouge encore au repos")
        }

    private fun ComposeUiTest.home(animated: Boolean) {
        setContent {
            Phone(WIDTH, HEIGHT) {
                ClocheTheme {
                    CompositionLocalProvider(LocalAnimated provides animated) {
                        HomeScreenContent(HomeUiState(level = LEVEL, stars = 5, toChest = 3, dailyOpen = true), {})
                    }
                }
            }
        }
    }

    /** Laisse aux polices le temps d'arriver (chargement hors du fil de l'horloge de test). */
    private fun ComposeUiTest.settleFonts() {
        repeat(WARM_FRAMES) {
            Thread.sleep(WARM_SLEEP_MS)
            mainClock.advanceTimeByFrame()
        }
    }

    private fun ComposeUiTest.assertNamedButton(tag: String) {
        val node = onNodeWithTag(tag)
        node.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        node.assertWidthIsAtLeast(MIN_TARGET.dp).assertHeightIsAtLeast(MIN_TARGET.dp)
        val config = node.fetchSemanticsNode().config
        val named =
            config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.isNotBlank() } ||
                config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.isNotBlank() }
        assertTrue(named, "$tag : bouton sans nom")
    }

    private fun ComposeUiTest.waitTag(tag: String) =
        waitUntil(timeoutMillis = TIMEOUT) { onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty() }

    private fun ComposeUiTest.shot(): BufferedImage = onRoot().captureToImage().toAwtImage()

    private fun same(
        a: BufferedImage,
        b: BufferedImage,
    ): Boolean =
        a.width == b.width &&
            a.height == b.height &&
            (0 until a.width).all { x -> (0 until a.height).all { y -> a.getRGB(x, y) == b.getRGB(x, y) } }

    private companion object {
        const val WIDTH = 360
        const val HEIGHT = 800
        const val LEVEL = 8
        const val MIN_TARGET = 48
        const val TIMEOUT = 20_000L
        const val MARGIN_MS = 300L
        const val WARM_FRAMES = 20
        const val WARM_SLEEP_MS = 50L
    }
}
