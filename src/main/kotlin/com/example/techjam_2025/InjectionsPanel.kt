package com.example.techjam_2025

import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import javax.swing.*
import javax.swing.table.DefaultTableCellRenderer
import javax.swing.table.DefaultTableModel
import javax.swing.table.TableRowSorter

class InjectionsPanel : JPanel(BorderLayout()) {
    private val searchField = JTextField()
    private val tableModel = DefaultTableModel(
        arrayOf("Injected Type", "Qualifier", "Resolved Provider", "Site", "Scope", "Source"), 0
    )
    private val injectionsTable = JTable(tableModel)
    private val rowSorter = TableRowSorter(tableModel)
    private var injections: List<KnitInjection> = emptyList()
    private var model: KnitModel = KnitModel()

    init {
        injectionsTable.rowSorter = rowSorter
        injectionsTable.fillsViewportHeight = true
        injectionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION)
        injectionsTable.setDefaultRenderer(Any::class.java, object : DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(
                table: JTable, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, column: Int
            ): Component {
                val c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column)
                val modelRow = table.convertRowIndexToModel(row)
                val resolvedProvider = tableModel.getValueAt(modelRow, 2) as? String ?: ""
                if (!isSelected && (resolvedProvider.isEmpty() || resolvedProvider == "—")) {
                    c.background = Color(255, 230, 230) // light red for unresolved
                } else {
                    c.background = if (isSelected) table.selectionBackground else table.background
                }
                return c
            }
        })
        searchField.toolTipText = "Filter injections (type / qualifier / site)"
        searchField.addKeyListener(object : KeyAdapter() {
            override fun keyReleased(e: KeyEvent) {
                val text = searchField.text.trim()
                if (text.isEmpty()) {
                    rowSorter.rowFilter = null
                } else {
                    rowSorter.rowFilter = RowFilter.regexFilter("(?i)" + Regex.escape(text))
                }
            }
        })
        val topPanel = JPanel(BorderLayout())
        topPanel.add(searchField, BorderLayout.CENTER)
        add(topPanel, BorderLayout.NORTH)
        add(JScrollPane(injectionsTable), BorderLayout.CENTER)
    }

    fun setModel(model: KnitModel) {
        this.model = model
        this.injections = model.injections
        tableModel.setRowCount(0)
        for (inj in injections) {
            val resolved = inj.provider ?: "—"
            tableModel.addRow(arrayOf(inj.type, inj.qualifier, resolved, inj.site, inj.scope, "${inj.sourceFile}:${inj.line}"))
        }
    }
}
