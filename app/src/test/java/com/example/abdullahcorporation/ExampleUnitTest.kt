package com.example.abdullahcorporation

import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun billing_logic_isCorrect() {
        val quantity = 5
        val rate = 10.0
        val calculatedTotal = quantity * rate
        
        assertEquals(50.0, calculatedTotal, 0.001)
        
        val amountReceived = 30.0
        val remainingBalance = calculatedTotal - amountReceived
        
        assertEquals(20.0, remainingBalance, 0.001)
    }
}
