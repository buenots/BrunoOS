package com.brunoos.launcher.utils

import java.text.Normalizer

private val MARKS = Regex("\\p{M}+")

fun norm(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD).replace(MARKS, "").lowercase()
