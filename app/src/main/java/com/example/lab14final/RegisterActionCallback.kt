package com.example.lab14final

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegisterActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val hora = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        ActionsRepository.addAction(context, "$hora · Registro guardado")
        FinalWidgetContent().updateAll(context)
    }
}
