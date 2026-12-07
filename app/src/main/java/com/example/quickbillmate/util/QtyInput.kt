package com.example.quickbillmate.util

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * 单据商品行数量输入规则：允许一位小数，可为负数（退货场景用负数量表达）。
 * - 仅保留数字、最多一个前导负号与一个小数点，整数位不超过 [MAX_DIGITS]、小数位不超过 [MAX_DECIMALS]；
 * - 单独一个 "-" 以及 "0."、"1."、"-0." 等属于可用的中间态（继续输入即成为完整数值）；
 * - 数值范围收敛在 [MIN]～[MAX]（-999～9999），入库与步进统一走 [clamp]，避免浮点误差和 -0 显示。
 */
object QtyInput {
    /** 数量上限（含）。 */
    const val MAX = 9999

    /** 数量下限（含）。 */
    const val MIN = -999

    /** 整数数字位数上限：上限 9999 为 4 位。 */
    const val MAX_DIGITS = 4

    /** 小数位数上限：允许 1 位小数（如 1.5）。 */
    const val MAX_DECIMALS = 1

    /**
     * 输入过滤：负数只允许前导负号，最多保留一个小数点与 [MAX_DECIMALS] 位小数，
     * 整数位截断到 [MAX_DIGITS] 位，并把数值收敛到 [MIN]/[MAX]，
     * 保证界面显示的数值与实际生效数值始终一致。
     */
    fun sanitize(raw: String): String {
        val negative = raw.startsWith("-")
        val body = raw.filter { it.isDigit() || it == '.' }
        val dot = body.indexOf('.')
        val limit = if (negative) -MIN.toLong() else MAX.toLong()

        if (dot < 0) {
            val digits = body.take(MAX_DIGITS)
            if (digits.isEmpty()) return if (negative) "-" else ""
            val value = digits.toLongOrNull() ?: return if (negative) "-" else ""
            val clamped = minOf(value, limit)
            return if (negative) "-$clamped" else clamped.toString()
        }

        val rawInt = body.take(dot).take(MAX_DIGITS)
        val decDigits = body.substring(dot + 1).filter(Char::isDigit).take(MAX_DECIMALS)
        val intVal = if (rawInt.isEmpty()) 0L else (rawInt.toLongOrNull() ?: 0L)
        if (intVal >= limit) {
            return if (negative) "-$limit" else limit.toString()
        }
        val prefix = if (negative) "-" else ""
        return "$prefix$intVal.$decDigits"
    }

    /** 四舍五入到一位小数，并归一化负零（-0.0 → 0.0）。 */
    fun round1(value: Double): Double {
        if (!value.isFinite()) return 0.0
        val rounded = BigDecimal.valueOf(value).setScale(MAX_DECIMALS, RoundingMode.HALF_UP).toDouble()
        return if (rounded == 0.0) 0.0 else rounded
    }

    /** 四舍五入到一位小数、按上下限收敛并归一化负零（-0 → 0）。 */
    fun clamp(value: Double): Double {
        val bounded = round1(value).coerceIn(MIN.toDouble(), MAX.toDouble())
        return if (bounded == 0.0) 0.0 else bounded
    }

    /** 精确步进（默认 ±1），避免 Double 加减产生浮点误差，并按上下限收敛。 */
    fun step(current: Double, delta: Int): Double {
        val next = BigDecimal.valueOf(round1(current))
            .add(BigDecimal.valueOf(delta.toLong()))
            .toDouble()
        return clamp(next)
    }

    /**
     * 数量格式化：整数省略 .0（如 2、-3、0），小数保留 1 位（如 1.5、-1.5）。
     * 不做上下限截断，便于报表汇总大数量时复用。
     */
    fun format(value: Double): String {
        val rounded = round1(value)
        val bd = BigDecimal.valueOf(rounded).setScale(MAX_DECIMALS, RoundingMode.HALF_UP)
        return if (bd.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) == 0) {
            bd.toBigInteger().toString()
        } else {
            bd.toPlainString()
        }
    }
}
