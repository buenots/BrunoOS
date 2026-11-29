package com.brunoos.launcher.utils

import java.util.Calendar

object DateText {
    private val MONTHS = arrayOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")
    private val DAYS = arrayOf("Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb")

    fun time(c: Calendar): String =
        "%02d:%02d".format(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))

    fun date(c: Calendar): String =
        "${c.get(Calendar.DAY_OF_MONTH)} de ${MONTHS[c.get(Calendar.MONTH)]} de ${c.get(Calendar.YEAR)} • ${DAYS[c.get(Calendar.DAY_OF_WEEK) - 1]}"

    fun greeting(hour: Int): String = when (hour) {
        in 5..11 -> "Bom dia!"
        in 12..17 -> "Boa tarde!"
        else -> "Boa noite!"
    }
}
