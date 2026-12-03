package com.Baxmimo4.Tollid.core.ui

fun formatScore(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val builder = StringBuilder()
    for (index in digits.indices) {
        if (index > 0 && (digits.length - index) % 3 == 0) builder.append(',')
        builder.append(digits[index])
    }
    return builder.toString()
}

fun formatMultiplier(value: Float): String {
    val whole = value.toInt()
    val tenth = ((value - whole) * 10f).toInt()
    return whole.toString() + "." + tenth.toString()
}
