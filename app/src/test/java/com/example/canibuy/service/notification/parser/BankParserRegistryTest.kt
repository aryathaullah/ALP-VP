package com.example.canibuy.service.notification.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BankParserRegistryTest {

    private val expense = "Pengeluaran sebesar IDR 20,000.00 di kategori Belanja."

    @Test
    fun myBcaPackageGoesToTheBcaParser() {
        val parsed = BankParserRegistry.parse(BankNotification("com.bca.mybca.omni.android", "Catatan Finansial", expense))
        assertNotNull(parsed)
        assertEquals("bca", parsed!!.source)
        assertEquals(20_000L, parsed.amount)
    }

    @Test
    fun chatMessageMentioningBcaIsIgnored() {
        // Before the registry, any app whose text said "myBCA" plus an amount was saved as a transaction.
        val chat = BankNotification("com.whatsapp", "Budi", "Udah aku transfer Rp50.000 lewat myBCA ya")
        assertNull(BankParserRegistry.parse(chat))
    }

    @Test
    fun parserIdsAreValidAndUnique() {
        val ids = BankParserRegistry.parsers.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { Regex("^[A-Za-z0-9_-]{1,30}$").matches(it) })
    }

    @Test
    fun aNewParserOnlyNeedsItsOwnFormats() {
        // Shows how little a new bank needs: its packages, plus the shared keyword fallback.
        val demoBank = object : BankNotificationParser {
            override val id = "demo"
            override val displayName = "Demo Bank"
            override val packageNames = setOf("com.demo.bank")
            override fun parse(notification: BankNotification) =
                NotificationText.parseByKeywords(notification, id, displayName)
        }
        val parsed = demoBank.parse(BankNotification("com.demo.bank", "Demo Bank", "Transfer masuk Rp75.000 dari ANDI"))!!
        assertEquals(75_000L, parsed.amount)
        assertEquals(TransactionDirection.INCOME, parsed.direction)
        assertEquals("ANDI", parsed.counterparty)
        assertEquals("demo", parsed.source)
    }
}
