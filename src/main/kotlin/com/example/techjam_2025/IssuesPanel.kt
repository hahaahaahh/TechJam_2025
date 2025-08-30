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

class IssuesPanel : JPanel(BorderLayout()) {
    private val searchField = JTextField()
    private val tableModel = DefaultTableModel(
        arrayOf("Severity", "Code", "Message", "Location"), 0
    )
    private val issuesTable = JTable(tableModel)
    private val rowSorter = TableRowSorter(tableModel)
    private var issues: List<KnitIssue> = emptyList()
    private var model: KnitModel = KnitModel()

    init {
        issuesTable.rowSorter = rowSorter
        issuesTable.fillsViewportHeight = true
        issuesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION)
        issuesTable.setDefaultRenderer(Any::class.java, object : DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(
                table: JTable, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, column: Int
            ): Component {
                val c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column)
                val modelRow = table.convertRowIndexToModel(row)
                val code = tableModel.getValueAt(modelRow, 1) as? String ?: ""
                if (!isSelected && (code == "unresolved" || code == "ambiguous")) {
                    c.background = Color(255, 240, 200) // light orange for unresolved/ambiguous
                } else {
                    c.background = if (isSelected) table.selectionBackground else table.background
                }
                return c
            }
        })
        searchField.toolTipText = "Filter issues (message / code / location)"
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
        add(JScrollPane(issuesTable), BorderLayout.CENTER)
    }

    fun setModel(model: KnitModel) {
        this.model = model
        this.issues = model.issues
        tableModel.setRowCount(0)
        for (issue in issues) {
            tableModel.addRow(arrayOf(issue.severity, issue.code, issue.message, issue.locationFqName))
        }
    }
}
