package dev.kevin.kevcloche.ecrans

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.kevin.kevcloche.App
import dev.kevin.kevcloche.di.appModules
import dev.kevin.kevcloche.domain.campaign.Campaign
import dev.kevin.kevcloche.domain.model.Progress
import dev.kevin.kevcloche.domain.repository.ProgressRepository
import dev.kevin.kevcloche.presentation.AppConfig
import dev.kevin.kit.i18n.AppLanguage
import dev.kevin.kit.i18n.LanguagePreference
import dev.kevin.kit.save.MemoryStore
import dev.kevin.kit.ui.NoHaptics
import dev.kevin.kit.ui.NoSounds
import dev.kevin.kit.ui.PlatformServices
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Captures d'écran de l'appli entière (densité 2, comme un téléphone) : l'accueil dans plusieurs langues,
 * largeurs et en paysage, la partie et son HUD, la loupe, la pause, la victoire, l'échec, le carnet et les
 * réglages. Les PNG vont dans `build/reports/captures` (la CI les joint à ses rapports) pour qu'on les
 * regarde ; le test vérifie seulement qu'ils ne sont pas vides (une image d'une seule couleur trahit un
 * écran qui ne s'est pas dessiné).
 */
@OptIn(ExperimentalTestApi::class)
class CapturesTest {
    @AfterTest
    fun stop() = stopKoin()

    @Test
    fun `accueil - langues - largeurs et paysage`() {
        capture("accueil", progress = Progress(level = 3, stars = listOf(3, 2)))
        capture("accueil-debut")
        capture("accueil-paysage", width = HEIGHT, height = WIDTH, progress = Progress(level = 3, stars = listOf(3, 2)))
        capture("accueil-320", width = NARROW, progress = Progress(level = 14, stars = List(13) { 2 }))
        capture("accueil-ar", language = AppLanguage.ARABIC, progress = Progress(level = 14, stars = List(13) { 2 }))
        capture("accueil-ru", language = AppLanguage.RUSSIAN, progress = Progress(level = 14, stars = List(13) { 2 }))
        capture("accueil-zh", language = AppLanguage.MANDARIN, progress = Progress(level = 14, stars = List(13) { 3 }))
        capture("accueil-hi", language = AppLanguage.HINDI, progress = Progress(level = 3, stars = listOf(3, 2)))
        capture("accueil-en", language = AppLanguage.ENGLISH, progress = Progress(level = 14, stars = List(13) { 3 }))
    }

    @Test
    fun `partie - loupe - pause - paysage`() {
        val village = Campaign.level(PLAYED_LEVEL)
        capture("partie", progress = played()) {
            tap("jouer")
            waitTag("ecran-partie")
            tap("element-${village.anomalies.first()}")
        }
        capture("partie-loupe", progress = played()) {
            tap("jouer")
            waitTag("ecran-partie")
            tap("indice")
        }
        capture("partie-alerte", progress = played()) {
            tap("jouer")
            waitTag("ecran-partie")
            tap("element-${normals(PLAYED_LEVEL).first()}")
        }
        capture("partie-paysage", width = HEIGHT, height = WIDTH, progress = played()) {
            tap("jouer")
            waitTag("ecran-partie")
        }
        capture("partie-lecon") {
            tap("jouer")
            waitTag("ecran-partie")
        }
        capture("pause", progress = played()) {
            tap("jouer")
            waitTag("ecran-partie")
            tap("pause")
            waitTag("pause-fenetre")
        }
    }

    @Test
    fun `victoire - echec - carnet - reglages`() {
        capture("victoire") {
            tap("jouer")
            waitTag("ecran-partie")
            tap("element-${Campaign.level(1).anomalies.single()}")
            waitTag("victoire")
        }
        capture("victoire-coffre", progress = Progress(level = Campaign.STAGE, stars = List(Campaign.STAGE - 1) { 2 })) {
            tap("jouer")
            waitTag("ecran-partie")
            Campaign.level(Campaign.STAGE).anomalies.forEach { tap("element-$it") }
            waitTag("victoire")
        }
        capture("echec", progress = played()) {
            tap("jouer")
            waitTag("ecran-partie")
            normals(PLAYED_LEVEL).take(Campaign.level(PLAYED_LEVEL).alerts).forEach { tap("element-$it") }
            waitTag("echec")
        }
        capture("carnet", progress = Progress(level = 14, stars = List(13) { 2 })) {
            tap("carnet")
            waitTag("ecran-carnet")
        }
        capture("reglages") {
            tap("reglages")
            waitTag("ecran-reglages")
        }
    }

    private fun played() = Progress(level = PLAYED_LEVEL, stars = List(PLAYED_LEVEL - 1) { 2 })

    private fun normals(level: Int): List<Int> {
        val village = Campaign.level(level)
        return village.props.indices - village.anomalies.toSet()
    }

    private fun capture(
        name: String,
        width: Int = WIDTH,
        height: Int = HEIGHT,
        language: AppLanguage = AppLanguage.FRENCH,
        progress: Progress? = null,
        steps: ComposeUiTest.() -> Unit = {},
    ) {
        stopKoin()
        val store = MemoryStore().also { LanguagePreference(it).select(language) }
        startKoin {
            modules(
                appModules(PlatformServices(store, NoHaptics, NoSounds, edgeSwipeBack = false), AppConfig(fast = true, version = "1.0")),
            )
        }
        if (progress != null) GlobalContext.get().get<ProgressRepository>().update { progress }
        runDesktopComposeUiTest(width * SCALE, height * SCALE) {
            setContent { Phone(width, height) { App() } }
            waitTag("ecran-accueil")
            steps()
            waitForIdle()
            val image = onRoot().captureToImage().toAwtImage()
            val pixels =
                (0 until image.width step STRIDE).flatMap { x ->
                    (0 until image.height step STRIDE).map { y -> image.getRGB(x, y) }
                }
            assertTrue(pixels.toSet().size > MIN_COLORS, "$name : capture vide")
            ImageIO.write(image, "png", File("build/reports/captures/$name.png").apply { parentFile.mkdirs() })
        }
        stopKoin()
    }

    private fun ComposeUiTest.exists(tag: String) = onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.waitTag(tag: String) = waitUntil(timeoutMillis = TIMEOUT) { exists(tag) }

    private fun ComposeUiTest.tap(tag: String) {
        waitTag(tag)
        if (onAllNodes(hasTestTag(tag) and hasAnyAncestor(hasScrollAction())).fetchSemanticsNodes().isNotEmpty()) {
            onNodeWithTag(tag).performScrollTo()
        }
        onNodeWithTag(tag).performClick()
        waitForIdle()
    }

    private companion object {
        const val WIDTH = 360
        const val NARROW = 320
        const val HEIGHT = 800
        const val SCALE = 2
        const val TIMEOUT = 20_000L
        const val PLAYED_LEVEL = 25
        const val STRIDE = 16
        const val MIN_COLORS = 8
    }
}

/** Cycle de vie « au premier plan » : la fenêtre de bureau le fournit, pas l'hôte de test. */
private class ResumedOwner : LifecycleOwner {
    private val registry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry

    init {
        registry.currentState = Lifecycle.State.RESUMED
    }
}

/** Un téléphone de [width] x [height] dp, à la densité 2. */
@Composable
internal fun Phone(
    width: Int,
    height: Int,
    content: @Composable () -> Unit,
) {
    val owner = remember { ResumedOwner() }
    CompositionLocalProvider(LocalLifecycleOwner provides owner, LocalDensity provides Density(2f)) {
        Box(Modifier.size(width.dp, height.dp)) { content() }
    }
}
