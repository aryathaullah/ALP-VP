package com.example.canibuy.repository

import com.example.canibuy.service.notification.parser.BankNotification
import com.example.canibuy.service.notification.parser.BankParserRegistry
import com.example.canibuy.service.notification.parser.bca.BcaNotificationParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class NotificationTransactionSyncTest {
    private val jakarta = ZoneId.of("Asia/Jakarta")
    private val postTime = ZonedDateTime.of(2026, 12, 7, 13, 45, 30, 0, jakarta).toInstant().toEpochMilli()

    private fun parse(text: String) =
        BcaNotificationParser.parse("com.bca.mybca.omni.android", "myBCA", text)!!

    @Test
    fun expenseFromCatatanFinansialUsesPostTimeAndCategory() {
        val dto = NotificationTransactionSync.toNewTransaction(
            parse("Pengeluaran sebesar IDR 20,000.00 di kategori Belanja."), postTime, jakarta
        )!!
        assertEquals("EXPENSE", dto.type)
        assertEquals(20_000L, dto.amount)
        assertEquals("Belanja", dto.category)
        assertEquals("2026-12-07T13:45:30+07:00", dto.date)
        assertEquals("bca", dto.source)
        // No merchant in the notification, so the category names it.
        assertEquals("Belanja", dto.description)
    }

    @Test
    fun externalIdIsPassedThrough() {
        val dto = NotificationTransactionSync.toNewTransaction(
            parse("Pengeluaran sebesar IDR 20,000.00 di kategori Belanja."), postTime, jakarta, externalId = "key@123"
        )!!
        assertEquals("key@123", dto.externalId)
    }

    @Test
    fun incomeKeepsCounterpartyAsDescription() {
        val dto = NotificationTransactionSync.toNewTransaction(
            parse("Pemasukan sebesar IDR 5,000.00 dari BUDI SANTOSO di kategori Transfer Rekening."), postTime, jakarta
        )!!
        assertEquals("INCOME", dto.type)
        assertEquals("BUDI SANTOSO", dto.description)
        assertEquals("Transfer Rekening", dto.category)
    }

    @Test
    fun appsWithoutAParserAreNeverParsed() {
        assertNull(BankParserRegistry.parse(BankNotification("com.gojek.app", "GoPay", "Pembayaran Rp25.000 ke Kopi Kenangan berhasil")))
    }

    @Test
    fun unknownDirectionIsSkipped() {
        val parsed = parse("Info rekening Rp25.000")
        assertNull(NotificationTransactionSync.toNewTransaction(parsed, postTime, jakarta))
    }
}
