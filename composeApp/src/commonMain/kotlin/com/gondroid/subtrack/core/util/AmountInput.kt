package com.gondroid.subtrack.core.util

/** A typed amount with a dot as decimal separator (comma keyboards included), or null when it isn't one. */
fun amountInputOrNull(text: String): String? =
    text.replace(',', '.').takeIf { v -> v.count { it == '.' } <= 1 && v.all { it in '0'..'9' || it == '.' } }
