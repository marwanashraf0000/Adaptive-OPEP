package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.example.domain.ClosedLoopController
import com.example.domain.PhysicsEngine
import com.example.domain.StatisticsEngine
import com.example.ui.components.TargetGaugeView
import com.example.ui.localization.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context matches AEROPIK`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AEROPIK", appName)
    }

    @Test
    fun `test PhysicsEngine airflow calculation with Bernoulli equation`() {
        // DeltaP = 2.0 cmH2O
        val flow = PhysicsEngine.estimateAirflow(
            deltaPCmH2O = 2.0f,
            areaY_mm2 = 380.13f,
            areaX_mm2 = 113.10f,
            dischargeCoeffCd = 0.92f
        )
        // Flow should be positive and approximately 1.5 - 3.0 L/s
        assertTrue("Flow should be greater than 1.0 L/s", flow > 1.0f)
        assertTrue("Flow should be less than 4.5 L/s", flow < 4.5f)
    }

    @Test
    fun `test ClosedLoopController PID valve response to pressure deficit`() {
        val controller = ClosedLoopController(
            controllerType = ClosedLoopController.ControllerType.CLOSED_LOOP_PID,
            targetPressure = 15.0f
        )
        controller.reset()

        // If pressure is too low (8 cmH2O), valve should close (increase position %) to raise backpressure
        val valvePos = controller.update(
            currentPressure = 8.0f,
            currentFlow = 2.0f,
            timestamp = 0.05
        )
        assertTrue("Valve position should increase from initial 45% when pressure is below target", valvePos > 45f)
    }

    @Test
    fun `test StatisticsEngine descriptive stats computation`() {
        val samples = listOf(10f, 12f, 15f, 18f, 20f)
        val stats = StatisticsEngine.calculateStats(samples)

        assertEquals(5, stats.count)
        assertEquals(15.0f, stats.mean, 0.01f)
        assertEquals(15.0f, stats.median, 0.01f)
        assertEquals(10.0f, stats.min, 0.01f)
        assertEquals(20.0f, stats.max, 0.01f)
        assertEquals(10.0f, stats.range, 0.01f)
    }

    @Test
    fun `test TargetGaugeView UI renders within target zone badge`() {
        composeTestRule.setContent {
            TargetGaugeView(
                currentPressure = 15.0f,
                targetMin = 10f,
                targetMax = 20f,
                maxGaugeRange = 35f,
                lang = AppLanguage.ENGLISH
            )
        }

        composeTestRule.onNodeWithTag("target_zone_gauge_card").assertExists()
        composeTestRule.onNodeWithTag("target_status_badge").assertExists()
        composeTestRule.onNodeWithText("WITHIN TARGET RANGE").assertExists()
    }
}
