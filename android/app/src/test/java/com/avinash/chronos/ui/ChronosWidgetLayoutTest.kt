package com.avinash.chronos.ui

import com.avinash.chronos.R
import com.avinash.chronos.data.WidgetDesignItem
import org.junit.Assert.assertEquals
import org.junit.Test

class ChronosWidgetLayoutTest {
    @Test
    fun savedSansSerifWeightSelectsMatchingLauncherLayout() {
        assertEquals(
            R.layout.chronos_clock_widget_sans_light,
            ChronosClockWidgetProvider.widgetLayoutFor(WidgetDesignItem(font = "Manrope", fontWeight = 300))
        )
        assertEquals(
            R.layout.chronos_clock_widget_sans_medium,
            ChronosClockWidgetProvider.widgetLayoutFor(WidgetDesignItem(font = "Manrope", fontWeight = 500))
        )
        assertEquals(
            R.layout.chronos_clock_widget_sans_bold,
            ChronosClockWidgetProvider.widgetLayoutFor(WidgetDesignItem(font = "Manrope", fontWeight = 700))
        )
        assertEquals(
            R.layout.chronos_clock_widget,
            ChronosClockWidgetProvider.widgetLayoutFor(WidgetDesignItem(font = "Manrope", fontWeight = 400))
        )
    }

    @Test
    fun savedSerifAndMonospaceSelectMatchingLauncherLayouts() {
        assertEquals(
            R.layout.chronos_clock_widget_serif,
            ChronosClockWidgetProvider.widgetLayoutFor(WidgetDesignItem(font = "Georgia", fontWeight = 400))
        )
        assertEquals(
            R.layout.chronos_clock_widget_serif_bold,
            ChronosClockWidgetProvider.widgetLayoutFor(WidgetDesignItem(font = "Georgia", fontWeight = 700))
        )
        assertEquals(
            R.layout.chronos_clock_widget_mono,
            ChronosClockWidgetProvider.widgetLayoutFor(WidgetDesignItem(font = "monospace", fontWeight = 400))
        )
        assertEquals(
            R.layout.chronos_clock_widget_mono_bold,
            ChronosClockWidgetProvider.widgetLayoutFor(WidgetDesignItem(font = "monospace", fontWeight = 700))
        )
    }
}
