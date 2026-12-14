package com.example.canibuy.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class BcaNotificationParserTest {

    private val myBca = "com.bca.mybca.omni.android"

    private fun parse(title: String, text: String, pkg: String = myBca) =
        BcaNotificationParser.parse(pkg, title, text)

    // ---- Amount parsing ----

    @Test
    fun parsesIndonesianFormatWithSen() {
        assertEquals(1_250_000L, BcaNotificationParser.parseRupiahNumber("1.250.000,00"))
    }

    @Test
    fun parsesEnglishFormatWithCents() {
        assertEquals(1_250_000L, BcaNotificationParser.parseRupiahNumber("1,250,000.00"))
    }

    @Test
    fun parsesThousandsWithoutDecimals() {
        assertEquals(150_000L, BcaNotificationParser.parseRupiahNumber("150.000"))
        assertEquals(1_250L, BcaNotificationParser.parseRupiahNumber("1.250"))
        assertEquals(2_500_000L, BcaNotificationParser.parseRupiahNumber("2,500,000"))
    }

    @Test
    fun parsesPlainNumber() {
        assertEquals(150_000L, BcaNotificationParser.parseRupiahNumber("150000"))
    }

    @Test
    fun roundsSenHalfUp() {
        assertEquals(51L, BcaNotificationParser.parseRupiahNumber("50,50"))
        assertEquals(1_250_001L, BcaNotificationParser.parseRupiahNumber("1.250.000,75"))
        assertEquals(1_250_000L, BcaNotificationParser.parseRupiahNumber("1.250.000,25"))
    }

    @Test
    fun amountWithSpaceAndRpDot() {
        val r = parse("myBCA", "Pembayaran QRIS Rp. 75.000 di WARUNG PAK DE berhasil")
        assertEquals(75_000L, r!!.amount)
    }

    @Test
    fun amountWithIdrPrefix() {
        val r = parse("myBCA", "Transfer IDR 1,000,000.00 to JANE DOE successful")
        assertEquals(1_000_000L, r!!.amount)
        assertEquals("JANE DOE", r.counterparty)
    }

    @Test
    fun sentenceEndingDotIsNotADecimal() {
        val r = parse("GoPay", "You paid Rp28.000.", pkg = "com.gojek.app")
        assertEquals(28_000L, r!!.amount)
    }

    // ---- Real myBCA "Catatan Finansial" notifications (captured from a device) ----

    @Test
    fun realExpenseNotification() {
        val r = parse("Catatan Finansial", "Pengeluaran sebesar IDR 20,000.00 di kategori Belanja.")!!
        assertTrue(r.matchedMyBcaTemplate)
        assertTrue(r.isFromBca)
        assertEquals(20_000L, r.amount)
        assertEquals(TransactionDirection.EXPENSE, r.direction)
        assertEquals(BankTransactionType.PURCHASE, r.type)
        assertEquals("Belanja", r.category)
        assertNull(r.counterparty)
    }

    @Test
    fun realIncomeNotification() {
        val r = parse(
            "Catatan Finansial",
            "Pemasukan sebesar IDR 5,000.00 dari ***PAY INTE*****ON di kategori Transfer Rekening."
        )!!
        assertTrue(r.matchedMyBcaTemplate)
        assertEquals(5_000L, r.amount)
        assertEquals(TransactionDirection.INCOME, r.direction)
        assertEquals(BankTransactionType.TRANSFER_IN, r.type)
        assertEquals("Transfer Rekening", r.category)
        assertEquals("***PAY INTE*****ON", r.counterparty)
    }

    @Test
    fun realIncomeNotificationTruncated() {
        // Collapsed notification text as shown in the shade
        val r = parse("Catatan Finansial", "Pemasukan sebesar IDR 5,000.00 dari ***PAY INTE*****ON di kategori Transf...")!!
        assertEquals(5_000L, r.amount)
        assertEquals(TransactionDirection.INCOME, r.direction)
        assertEquals(BankTransactionType.TRANSFER_IN, r.type)
        assertEquals("Transf", r.category)
        assertEquals("***PAY INTE*****ON", r.counterparty)
    }

    @Test
    fun realFormatOutgoingTransferWithRecipient() {
        val r = parse("Catatan Finansial", "Pengeluaran sebesar IDR 1,250,000.00 ke ***BUDI SA****O di kategori Transfer Rekening.")!!
        assertEquals(1_250_000L, r.amount)
        assertEquals(TransactionDirection.EXPENSE, r.direction)
        assertEquals(BankTransactionType.TRANSFER_OUT, r.type)
        assertEquals("***BUDI SA****O", r.counterparty)
    }

    @Test
    fun realFormatOtherCategories() {
        fun typeOf(text: String) = parse("Catatan Finansial", text)!!.type
        assertEquals(BankTransactionType.BILL_PAYMENT, typeOf("Pengeluaran sebesar IDR 150,000.00 di kategori Tagihan."))
        assertEquals(BankTransactionType.TOP_UP, typeOf("Pengeluaran sebesar IDR 50,000.00 di kategori Top Up E-Wallet."))
        assertEquals(BankTransactionType.PURCHASE, typeOf("Pengeluaran sebesar IDR 35,000.00 di kategori Makanan & Minuman."))
        val salary = parse("Catatan Finansial", "Pemasukan sebesar IDR 3,000,000.00 di kategori Gaji.")!!
        assertEquals(TransactionDirection.INCOME, salary.direction)
        assertEquals("Gaji", salary.category)
    }

    @Test
    fun realFormatDetectedByPackageEvenWithoutBcaInText() {
        val r = BcaNotificationParser.parse(
            "com.bca.mybca.omni.android",
            "Catatan Finansial",
            "Pengeluaran sebesar IDR 20,000.00 di kategori Belanja."
        )!!
        assertTrue(r.isFromBca)
        val fromOtherApp = BcaNotificationParser.parse(
            "com.example.canibuy",
            "Catatan Finansial",
            "Pengeluaran sebesar IDR 20,000.00 di kategori Belanja."
        )!!
        assertFalse(fromOtherApp.isFromBca)
        assertEquals(20_000L, fromOtherApp.amount)
    }

    // ---- Official myBCA templates (bca.co.id) ----

    @Test
    fun officialIncomingTemplate() {
        val r = parse(
            "myBCA",
            "Dana masuk sebesar Rp1.250.000,00 ke rekening 1234 dari BUDI SANTOSO pada 07/12/2026 14:32:10."
        )!!
        assertTrue(r.matchedMyBcaTemplate)
        assertEquals(1_250_000L, r.amount)
        assertEquals(TransactionDirection.INCOME, r.direction)
        assertEquals(BankTransactionType.TRANSFER_IN, r.type)
        assertEquals("BUDI SANTOSO", r.counterparty)
        assertEquals("1234", r.accountNumber)
        assertEquals(LocalDate.of(2026, 12, 7), r.date)
        assertEquals(LocalTime.of(14, 32, 10), r.time)
    }

    @Test
    fun officialIncomingTemplateWithTextDateAndMaskedAccount() {
        val r = parse(
            "myBCA",
            "Dana masuk sebesar Rp50.000 ke rekening ****5678 dari PT. MAJU JAYA, TBK pada 07 Desember 2026 08.15 WIB."
        )!!
        assertEquals(50_000L, r.amount)
        assertEquals("****5678", r.accountNumber)
        assertEquals("PT. MAJU JAYA, TBK", r.counterparty)
        assertEquals(LocalDate.of(2026, 12, 7), r.date)
        assertEquals(LocalTime.of(8, 15), r.time)
    }

    @Test
    fun officialOutgoingTemplateQris() {
        val r = parse("myBCA", "Transaksi QRIS sebesar Rp28.500,00 ke KOPI KENANGAN berhasil.")!!
        assertTrue(r.matchedMyBcaTemplate)
        assertEquals(28_500L, r.amount)
        assertEquals(TransactionDirection.EXPENSE, r.direction)
        assertEquals(BankTransactionType.QRIS_PAYMENT, r.type)
        assertEquals("QRIS", r.transactionLabel)
        assertEquals("KOPI KENANGAN", r.counterparty)
        assertNull(r.date)
    }

    @Test
    fun officialOutgoingTemplateTypes() {
        fun typeOf(jenis: String, to: String = "PENERIMA") =
            parse("myBCA", "Transaksi $jenis sebesar Rp100.000,00 ke $to berhasil.")!!.type
        assertEquals(BankTransactionType.TRANSFER_OUT, typeOf("Transfer"))
        assertEquals(BankTransactionType.TRANSFER_OUT, typeOf("Transfer BI-FAST"))
        assertEquals(BankTransactionType.TOP_UP, typeOf("Top Up GoPay"))
        assertEquals(BankTransactionType.BILL_PAYMENT, typeOf("Pembayaran Tagihan PLN"))
        assertEquals(BankTransactionType.CASH_WITHDRAWAL, typeOf("Tarik Tunai"))
        assertEquals(BankTransactionType.PURCHASE, typeOf("Debit"))
        // Merchant name must not change the type: "PULSA" in the name is not a bill payment
        assertEquals(BankTransactionType.QRIS_PAYMENT, typeOf("QRIS", "TOKO PULSA JAYA"))
    }

    @Test
    fun officialOutgoingTemplateMerchantWithPunctuation() {
        val r = parse("myBCA", "Transaksi Transfer sebesar Rp1.500.000,00 ke CV. SUMBER REJEKI, SBY berhasil.")!!
        assertEquals(1_500_000L, r.amount)
        assertEquals("CV. SUMBER REJEKI, SBY", r.counterparty)
    }

    @Test
    fun officialTemplateBelowATitleLine() {
        val r = BcaNotificationParser.parse(
            "com.bca.mybca.omni.android",
            "Transaksi Berhasil",
            "Transaksi QRIS sebesar Rp10.000 ke WARUNG BU TINI berhasil."
        )!!
        assertEquals("QRIS", r.transactionLabel)
        assertEquals("WARUNG BU TINI", r.counterparty)
    }

    // ---- Other myBCA-style wordings (fallback heuristics) ----

    @Test
    fun incomingTransfer() {
        val r = parse(
            "myBCA · Dana Masuk",
            "Kamu menerima Rp1.250.000,00 dari BUDI SANTOSO pada 07/12/2026 14:32:10."
        )!!
        assertEquals(1_250_000L, r.amount)
        assertEquals(TransactionDirection.INCOME, r.direction)
        assertEquals(BankTransactionType.TRANSFER_IN, r.type)
        assertEquals("BUDI SANTOSO", r.counterparty)
        assertEquals(LocalDate.of(2026, 12, 7), r.date)
        assertEquals(LocalTime.of(14, 32, 10), r.time)
        assertTrue(r.isFromBca)
        assertTrue(r.isIncome)
    }

    @Test
    fun outgoingTransferWithAccountNameAndBalance() {
        val r = parse(
            "myBCA · Transfer Berhasil",
            "Transfer Rp150.000,00 ke 0123456789 a.n. KOS IBU SARI berhasil. Saldo: Rp2.350.000,00"
        )!!
        assertEquals(150_000L, r.amount)
        assertEquals(TransactionDirection.EXPENSE, r.direction)
        assertEquals(BankTransactionType.TRANSFER_OUT, r.type)
        assertEquals("KOS IBU SARI", r.counterparty)
        assertEquals(2_350_000L, r.balanceAfter)
    }

    @Test
    fun qrisPaymentWithTextDateAndWibTime() {
        val r = parse(
            "myBCA · Pembayaran QRIS",
            "Pembayaran QRIS Rp28.500,00 di KOPI KENANGAN berhasil pada 07 Des 2026 08.15 WIB"
        )!!
        assertEquals(28_500L, r.amount)
        assertEquals(BankTransactionType.QRIS_PAYMENT, r.type)
        assertEquals(TransactionDirection.EXPENSE, r.direction)
        assertEquals("KOPI KENANGAN", r.counterparty)
        assertEquals(LocalDate.of(2026, 12, 7), r.date)
        assertEquals(LocalTime.of(8, 15), r.time)
    }

    @Test
    fun qrisTransferReceivedIsIncome() {
        val r = parse("myBCA", "QRIS Transfer: Kamu menerima Rp50.000 dari ANDI WIJAYA")!!
        assertEquals(TransactionDirection.INCOME, r.direction)
        assertEquals(BankTransactionType.TRANSFER_IN, r.type)
        assertEquals("ANDI WIJAYA", r.counterparty)
    }

    @Test
    fun labeledMerchantField() {
        val r = parse("myBCA · Transaksi Berhasil", "Pembayaran QRIS Rp45.000,00\nMerchant: Indomaret Pakuwon\nTanggal: 06/12/2026")!!
        assertEquals("Indomaret Pakuwon", r.counterparty)
        assertEquals(LocalDate.of(2026, 12, 6), r.date)
    }

    @Test
    fun topUpIgnoresAdminFee() {
        val r = parse("myBCA · Top Up Berhasil", "Top Up GoPay Rp100.000,00 berhasil. Biaya admin Rp1.000,00")!!
        assertEquals(100_000L, r.amount)
        assertEquals(BankTransactionType.TOP_UP, r.type)
        assertEquals(TransactionDirection.EXPENSE, r.direction)
    }

    @Test
    fun feeBeforeAmountIsSkipped() {
        val r = parse("myBCA", "Biaya Rp2.500 untuk transfer BI-FAST Rp300.000 ke RINA berhasil")!!
        assertEquals(300_000L, r.amount)
    }

    @Test
    fun billPayment() {
        val r = parse("myBCA · Pembayaran Tagihan", "Pembayaran tagihan PLN Rp345.670,00 berhasil")!!
        assertEquals(345_670L, r.amount)
        assertEquals(BankTransactionType.BILL_PAYMENT, r.type)
        assertEquals(TransactionDirection.EXPENSE, r.direction)
    }

    @Test
    fun cashWithdrawal() {
        val r = parse("myBCA", "Tarik Tunai tanpa kartu Rp500.000 berhasil")!!
        assertEquals(BankTransactionType.CASH_WITHDRAWAL, r.type)
        assertEquals(TransactionDirection.EXPENSE, r.direction)
    }

    @Test
    fun creditSuffixMeansIncome() {
        val r = parse("BCA", "Rp 2.000.000,00 CR 05/12/26")!!
        assertEquals(2_000_000L, r.amount)
        assertEquals(TransactionDirection.INCOME, r.direction)
        assertEquals(LocalDate.of(2026, 12, 5), r.date)
    }

    @Test
    fun debitSuffixMeansExpense() {
        val r = parse("BCA", "Rp 80.000,00 DB")!!
        assertEquals(TransactionDirection.EXPENSE, r.direction)
    }

    // ---- Non-transactions ----

    @Test
    fun otpReturnsNull() {
        assertNull(parse("myBCA", "Kode OTP kamu 123456. Jangan berikan kode ini. Transaksi Rp500.000"))
    }

    @Test
    fun noAmountReturnsNull() {
        assertNull(parse("myBCA", "Promo spesial akhir tahun! Cek sekarang."))
    }

    // ---- Other sources ----

    @Test
    fun nonBcaPackageIsFlagged() {
        val r = parse("GoPay · Payment Successful", "You paid Rp28.000 at Kopi Kenangan via QRIS.", pkg = "com.gojek.app")!!
        assertFalse(r.isFromBca)
        assertEquals(BankTransactionType.QRIS_PAYMENT, r.type)
        assertEquals("Kopi Kenangan", r.counterparty)
    }

    @Test
    fun bcaDetectedFromTextWhenPackageUnknown() {
        assertTrue(BcaNotificationParser.isBcaSource("com.example.canibuy", "myBCA", "Dana masuk"))
        assertFalse(BcaNotificationParser.isBcaSource("com.example.canibuy", "GoPay", "Abcarian"))
    }

    @Test
    fun formatsRupiah() {
        assertEquals("Rp1.250.000", BcaNotificationParser.formatRupiah(1_250_000))
        assertEquals("Rp500", BcaNotificationParser.formatRupiah(500))
        assertNotNull(BcaNotificationParser.formatRupiah(0))
    }
}
