package io.github.mariuszprzeczek.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class EvaluatorTest {
    // --- Order of operations ---

    @Test
    fun twoPlusThreeTimesFour_isFourteen() {
        assertEquals(14.0, calculate("2+3×4"), 0.0)
    }

    @Test
    fun equationOrder_isLeftToRight() {
        assertEquals(5.0, calculate("10-2-3"), 0.0)
    }

    @Test
    fun eightDividedByTwoDividedByTwo_isTwo() {
        assertEquals(2.0, calculate("8÷2÷2"), 0.0)
    }

    // --- Brackets ---

    @Test
    fun equationWithBrackets_isCalculatedCorrectly() {
        assertEquals(14.0, calculate("2×(3+4)"), 0.0)
    }

    @Test
    fun equationWithMultipleBrackets_isCalculatedCorrectly() {
        assertEquals(15.0, calculate("(2+3)×(4-1)"), 0.0)
    }

    @Test
    fun twoInTwoPairsOfBrackets_isTwo() {
        assertEquals(2.0, calculate("((2))"), 0.0)
    }

    // --- Division by zero (no throw, Double gives Infinity) ---

    @Test
    fun divisionByZero_isInfinite() {
        assertTrue(calculate("5÷0").isInfinite())
    }

    // --- Broken input throws ---

    @Test
    fun operatorAtStart_throws() {
        assertThrows(IllegalStateException::class.java) { calculate("×2") }
    }

    @Test
    fun operatorAtEnd_throws() {
        assertThrows(IllegalStateException::class.java) { calculate("2+") }
    }

    @Test
    fun missingCloseBracket_throws() {
        assertThrows(IllegalStateException::class.java) { calculate("(2+3") }
    }

    @Test
    fun extraCloseBracket_throws() {
        assertThrows(IllegalStateException::class.java) { calculate("2)") }
    }

    @Test
    fun bracketsWithoutOperator_throws() {
        assertThrows(IllegalStateException::class.java) { calculate("2(3)") }
    }

    @Test
    fun standaloneMinus_throws() {
        assertThrows(IllegalStateException::class.java) { calculate("-") }
    }

    // --- Operations with negative numbers ---
    @Test
    fun minusThreePlusOne_givesMinusTwo() {
        assertEquals(-2.0, calculate("-3+1"), 0.0)
    }

    @Test
    fun twoTimesMinusThree_givesMinusSix() {
        assertEquals(-6.0, calculate("2×-3"), 0.0)
    }

    @Test
    fun twoMinusMinusOne_givesThree() {
        assertEquals(3.0, calculate("2--1"), 0.0)
    }

    @Test
    fun minusTwoInBracketsTimesMinusFourInBrackets_givesEight() {
        assertEquals(8.0, calculate("(-2)×(-4)"), 0.0)
    }

    // --- Powers and Roots ---
    @Test
    fun multiplePowers_readRightToLeft() {
        assertEquals(512.0, calculate("2^3^2"), 0.0)
    }

    @Test
    fun power_calculatedBeforeMultiplication() {
        assertEquals(18.0, calculate("2×3^2"), 0.0)
    }

    @Test
    fun powersOfNegativeNumbers_withAndWithoutBrackets() {
        assertEquals(-4.0, calculate("-2^2"), 0.0)
        assertEquals(4.0, calculate("(-2)^2"), 0.0)
    }

    @Test
    fun squareRoots_withAndWithoutBrackets() {
        assertEquals(13.0, calculate("√16+9"), 0.0)
        assertEquals(5.0, calculate("√(16+9)"), 0.0)
    }

    // --- PI ---
    @Test
    fun twoTimesPI() {
        assertEquals(2 * PI, calculate("2×π"), 1e-9)
    }
}
