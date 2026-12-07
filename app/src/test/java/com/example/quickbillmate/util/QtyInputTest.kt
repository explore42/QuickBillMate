package com.example.quickbillmate.util

import org.junit.Assert.assertEquals
import org.junit.Test

class QtyInputTest {

    @Test
    fun `负数只允许前导负号`() {
        assertEquals("-2", QtyInput.sanitize("-2"))
        assertEquals("-12", QtyInput.sanitize("-12"))
        assertEquals("12", QtyInput.sanitize("12-"))
        assertEquals("-1", QtyInput.sanitize("--1"))
        assertEquals("-12", QtyInput.sanitize("-1-2"))
    }

    @Test
    fun `单独负号与空串作为中间态保留`() {
        assertEquals("-", QtyInput.sanitize("-"))
        assertEquals("", QtyInput.sanitize(""))
        assertEquals("", QtyInput.sanitize("abc"))
        assertEquals("-", QtyInput.sanitize("-abc"))
    }

    @Test
    fun `支持一位小数与小数输入中间态`() {
        assertEquals("1.5", QtyInput.sanitize("1.5"))
        assertEquals("-1.5", QtyInput.sanitize("-1.5"))
        assertEquals("1.", QtyInput.sanitize("1."))
        assertEquals("-1.", QtyInput.sanitize("-1."))
        assertEquals("0.", QtyInput.sanitize("."))
        assertEquals("0.5", QtyInput.sanitize(".5"))
        assertEquals("-0.", QtyInput.sanitize("-."))
        assertEquals("-0.5", QtyInput.sanitize("-.5"))
        assertEquals("1.5", QtyInput.sanitize("1.56"))
        assertEquals("1.2", QtyInput.sanitize("1.2.3"))
        assertEquals("-0.5", QtyInput.sanitize("-0.59"))
    }

    @Test
    fun `数字位数上限四位`() {
        assertEquals("9999", QtyInput.sanitize("99999"))
        assertEquals("1234", QtyInput.sanitize("12345"))
        assertEquals("1234.5", QtyInput.sanitize("1234.56"))
    }

    @Test
    fun `超出上下限时收敛到边界`() {
        assertEquals("-999", QtyInput.sanitize("-9999"))
        assertEquals("9999", QtyInput.sanitize("99999"))
        assertEquals("-999", QtyInput.sanitize("-12345"))
        assertEquals("9999", QtyInput.sanitize("9999."))
        assertEquals("9999", QtyInput.sanitize("9999.5"))
        assertEquals("-999", QtyInput.sanitize("-999."))
        assertEquals("-999", QtyInput.sanitize("-999.5"))
        assertEquals("9998.9", QtyInput.sanitize("9998.9"))
        assertEquals("-998.9", QtyInput.sanitize("-998.9"))
    }

    @Test
    fun `按上下限收敛并四舍五入一位小数与归一化负零`() {
        assertEquals(-999.0, QtyInput.clamp(-9999.0), 1e-9)
        assertEquals(9999.0, QtyInput.clamp(99999.0), 1e-9)
        assertEquals(0.0, QtyInput.clamp(-0.0), 1e-9)
        assertEquals(-2.0, QtyInput.clamp(-2.0), 1e-9)
        assertEquals(1.5, QtyInput.clamp(1.54), 1e-9)
        assertEquals(1.6, QtyInput.clamp(1.55), 1e-9)
        assertEquals(-1.5, QtyInput.clamp(-1.5), 1e-9)
    }

    @Test
    fun `步进保持加减一且无浮点误差`() {
        assertEquals(2.5, QtyInput.step(1.5, 1), 1e-9)
        assertEquals(0.5, QtyInput.step(1.5, -1), 1e-9)
        assertEquals(-0.5, QtyInput.step(0.5, -1), 1e-9)
        assertEquals(0.5, QtyInput.step(-0.5, 1), 1e-9)
        assertEquals(0.0, QtyInput.step(1.0, -1), 1e-9)
        assertEquals(9999.0, QtyInput.step(9998.5, 1), 1e-9)
        assertEquals(-999.0, QtyInput.step(-998.5, -1), 1e-9)
    }

    @Test
    fun `格式化整数省略点零且小数保留一位`() {
        assertEquals("0", QtyInput.format(0.0))
        assertEquals("0", QtyInput.format(-0.0))
        assertEquals("2", QtyInput.format(2.0))
        assertEquals("-3", QtyInput.format(-3.0))
        assertEquals("1.5", QtyInput.format(1.5))
        assertEquals("-1.5", QtyInput.format(-1.5))
        assertEquals("2", QtyInput.format(1.99))
        assertEquals("12500.5", QtyInput.format(12500.5))
    }
}
