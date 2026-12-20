package com.nuvio.app

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import com.nuvio.app.features.profiles.ProfileAvatarHandoff
import com.nuvio.app.features.profiles.ProfileAvatarVisual
import com.nuvio.app.features.profiles.profileAvatarInitial
import com.nuvio.app.features.profiles.profileAvatarWaitingBounds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LaunchProfileAnimationTest {
    @Test fun introIsLimitedToOneDesktopAppGateEntry() {
        assertTrue(startupIntroShouldShow(desktop = true, ownsRuntime = true, finished = false))
        assertFalse(startupIntroShouldShow(desktop = true, ownsRuntime = true, finished = true))
        assertFalse(startupIntroShouldShow(desktop = true, ownsRuntime = false, finished = false))
        assertFalse(startupIntroShouldShow(desktop = false, ownsRuntime = true, finished = false))
    }

    @Test fun brandAnimationPassesFromIconThroughArcsToWordmark() {
        val start = startupBrandFrame(0f)
        val middle = startupBrandFrame(.44f)
        val end = startupBrandFrame(1f)
        assertEquals(1f, start.iconScale)
        assertEquals(0f, start.wordmarkAlpha)
        assertTrue(middle.arcAlpha > .9f)
        assertTrue(end.iconScale < .35f)
        assertTrue(end.arcAlpha < .001f)
        assertEquals(1f, end.wordmarkAlpha)
    }

    @Test fun oneFlightUsesTheSameImageAndAcceptsOnlyItsOwnDestination() {
        val handoff = ProfileAvatarHandoff()
        val painter = ColorPainter(Color.Cyan)
        val source = ProfileAvatarVisual(Rect(30f, 90f, 130f, 190f), Color.Black, Color.Cyan, "A", painter)
        val destination = Rect(860f, 12f, 888f, 40f)
        handoff.updateSource(2) { source }
        handoff.updateSource(3) { source.copy(initial = "B") }
        handoff.start(2)
        handoff.start(3)
        handoff.removeSource(2)
        assertEquals(2, handoff.flight?.profileIndex)
        assertSame(painter, handoff.flight?.visual?.painter)
        handoff.updateDestination(3, destination)
        assertNull(handoff.destination)
        handoff.updateDestination(2, destination)
        assertEquals(destination, handoff.destination)
        assertFalse(assertNotNull(handoff.flight).homeReady)
        handoff.homeIsReady()
        assertTrue(assertNotNull(handoff.flight).homeReady)
    }

    @Test fun waitingAvatarEasesFromTheCardToTheCenterOfTheLoadingScreen() {
        val source = Rect(1120f, 530f, 1220f, 630f)
        val center = Offset(960f, 576f)
        assertEquals(source, profileAvatarWaitingBounds(source, center, 108f, 0f))
        val settled = profileAvatarWaitingBounds(source, center, 108f, 1f)
        assertEquals(center, settled.center)
        assertEquals(108f, settled.width)
        val half = profileAvatarWaitingBounds(source, center, 108f, .5f)
        assertEquals(Offset(1065f, 578f), half.center)
    }

    @Test fun missingImageCanFlyWithAnInitialAndFailedActivationClearsTheFlight() {
        val handoff = ProfileAvatarHandoff()
        handoff.start(4)
        assertNull(handoff.flight)
        val visual = ProfileAvatarVisual(Rect(10f, 10f, 90f, 90f), Color.Black, Color.White,
            profileAvatarInitial("  خالد"), null)
        handoff.updateSource(4) { visual }
        handoff.start(4)
        assertEquals("خ", handoff.flight?.visual?.initial)
        assertNull(handoff.flight?.visual?.painter)
        assertNull(profileAvatarInitial(" "))
        handoff.reset()
        assertNull(handoff.flight)
        assertNull(handoff.destination)
        handoff.start(4)
        assertNotNull(handoff.flight)
    }
}
