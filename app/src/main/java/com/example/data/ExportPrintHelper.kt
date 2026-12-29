package com.example.data

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.BirthdayCycleEntity
import com.example.data.local.MarketOrderEntity
import com.example.data.local.SavingsTransactionEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportPrintHelper {
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    fun buildCsv(
        transactions: List<SavingsTransactionEntity>,
        cycles: List<BirthdayCycleEntity>,
        orders: List<MarketOrderEntity>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Wampa Unity Accounting Ledger Export")
        sb.appendLine("Generated,${dateFmt.format(Date())}")
        sb.appendLine()
        sb.appendLine("Section,Ref ID,Member/Party,Category/Pot,Amount (USD),Status,Date,Notes")

        transactions.forEach { tx ->
            sb.appendLine(
                listOf(
                    "Savings",
                    tx.transactionId,
                    "${tx.memberName} (${tx.memberCode})",
                    tx.pot,
                    "%.2f".format(Locale.US, tx.amount),
                    tx.status,
                    dateFmt.format(Date(tx.createdAt)),
                    csvEscape(tx.note)
                ).joinToString(",")
            )
        }
        cycles.forEach { c ->
            sb.appendLine(
                listOf(
                    "Birthday Circle",
                    "CYCLE-${c.cycleNumber}",
                    "${c.recipientName} (${c.recipientCode})",
                    "Target ${"%.2f".format(Locale.US, c.targetAmount)}",
                    "%.2f".format(Locale.US, c.collectedAmount),
                    c.status,
                    c.birthdayDateLabel,
                    "${c.paidMemberIds().size} paid"
                ).joinToString(",")
            )
        }
        orders.forEach { o ->
            sb.appendLine(
                listOf(
                    "Marketplace",
                    "ORD-${o.id}",
                    "${o.buyerName} -> ${o.sellerName}",
                    csvEscape(o.itemName),
                    "%.2f".format(Locale.US, o.amount),
                    o.status,
                    dateFmt.format(Date(o.createdAt)),
                    "Escrow order"
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }

    fun shareCsv(
        context: Context,
        transactions: List<SavingsTransactionEntity>,
        cycles: List<BirthdayCycleEntity>,
        orders: List<MarketOrderEntity>
    ) {
        val csvContent = buildCsv(transactions, cycles, orders)
        val outFile = File(context.cacheDir, "wampa_unity_ledger.csv")
        outFile.writeText(csvContent)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Wampa Unity Accounting Ledger (CSV)")
            putExtra(Intent.EXTRA_TEXT, csvContent)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Export CSV Ledger"))
    }

    fun printStatement(
        context: Context,
        memberLabel: String,
        totalUnionFunds: Double,
        totalApprovedSavings: Double,
        totalBirthdayCollected: Double,
        totalMarketSales: Double,
        transactions: List<SavingsTransactionEntity>,
        cycles: List<BirthdayCycleEntity>,
        orders: List<MarketOrderEntity>
    ) {
        val txRows = transactions.joinToString("") { tx ->
            val color = when (tx.status) {
                "APPROVED" -> "#008069"
                "REJECTED" -> "#C62828"
                else -> "#B8821B"
            }
            "<tr><td>${escapeHtml(tx.transactionId)}</td><td>${escapeHtml(tx.memberName)}</td><td>${escapeHtml(tx.pot)}</td>" +
                "<td style='text-align:right;'>$${"%.2f".format(Locale.US, tx.amount)}</td>" +
                "<td style='color:$color;font-weight:bold;'>${tx.status}</td>" +
                "<td>${dateFmt.format(Date(tx.createdAt))}</td></tr>"
        }

        val cycleRows = cycles.joinToString("") { c ->
            "<tr><td>#${c.cycleNumber}</td><td>${escapeHtml(c.recipientName)} (${escapeHtml(c.recipientCode)})</td>" +
                "<td>${escapeHtml(c.birthdayDateLabel)}</td>" +
                "<td style='text-align:right;'>$${"%.2f".format(Locale.US, c.collectedAmount)} / $${"%.2f".format(Locale.US, c.targetAmount)}</td>" +
                "<td>${c.status}</td></tr>"
        }

        val orderRows = orders.joinToString("") { o ->
            "<tr><td>ORD-${o.id}</td><td>${escapeHtml(o.itemName)}</td><td>${escapeHtml(o.buyerName)}</td>" +
                "<td style='text-align:right;'>$${"%.2f".format(Locale.US, o.amount)}</td><td>${o.status}</td></tr>"
        }

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <style>
                body { font-family: sans-serif; color: #111B21; padding: 24px; }
                h1 { color: #075E54; margin-bottom: 4px; }
                .sub { color: #54656F; font-size: 13px; margin-bottom: 20px; }
                .grid { display: flex; gap: 12px; margin-bottom: 20px; }
                .card { flex: 1; background: #E7F5EF; padding: 12px; border-radius: 8px; }
                .card label { font-size: 11px; color: #54656F; display: block; }
                .card strong { font-size: 16px; color: #075E54; }
                h2 { font-size: 15px; color: #075E54; margin-top: 22px; border-bottom: 2px solid #E7F5EF; padding-bottom: 4px; }
                table { width: 100%; border-collapse: collapse; font-size: 12px; }
                th, td { border-bottom: 1px solid #E0E5E3; padding: 6px 8px; text-align: left; }
                th { background: #F4F6F5; }
              </style>
            </head>
            <body>
              <h1>Wampa Unity — Accounting Statement</h1>
              <div class="sub">Prepared for ${escapeHtml(memberLabel)} • ${dateFmt.format(Date())}</div>
              <div class="grid">
                <div class="card"><label>Total Union Funds</label><strong>$${"%.2f".format(Locale.US, totalUnionFunds)}</strong></div>
                <div class="card"><label>Savings Approved</label><strong>$${"%.2f".format(Locale.US, totalApprovedSavings)}</strong></div>
                <div class="card"><label>Birthday Pool</label><strong>$${"%.2f".format(Locale.US, totalBirthdayCollected)}</strong></div>
                <div class="card"><label>Market Sales</label><strong>$${"%.2f".format(Locale.US, totalMarketSales)}</strong></div>
              </div>
              <h2>Savings Transactions</h2>
              <table><thead><tr><th>Ref</th><th>Member</th><th>Pot</th><th style='text-align:right;'>Amount</th><th>Status</th><th>Date</th></tr></thead><tbody>$txRows</tbody></table>
              <h2>Birthday Contribution Circles</h2>
              <table><thead><tr><th>Cycle</th><th>Recipient</th><th>Date</th><th style='text-align:right;'>Progress</th><th>Status</th></tr></thead><tbody>$cycleRows</tbody></table>
              <h2>Marketplace Escrow Orders</h2>
              <table><thead><tr><th>Order</th><th>Item</th><th>Buyer</th><th style='text-align:right;'>Amount</th><th>Status</th></tr></thead><tbody>$orderRows</tbody></table>
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = false
            override fun onPageFinished(view: WebView, url: String) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val jobName = "WampaUnity_Statement"
                val adapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escapeHtml(input: String): String =
        input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
