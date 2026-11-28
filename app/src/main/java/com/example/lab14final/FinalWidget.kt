package com.example.lab14final

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class FinalWidget : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FinalWidgetContent()
}
