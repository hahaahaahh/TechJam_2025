package com.example.techjam_2025

import com.intellij.ui.JBSplitter
import java.awt.BorderLayout
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import javax.swing.*
import javax.swing.table.DefaultTableModel
import javax.swing.table.TableRowSorter
import javax.swing.SwingUtilities
import com.intellij.openapi.project.Project
import com.example.techjam_2025.SourceNavigation
import javax.swing.JPopupMenu
import javax.swing.JMenuItem
import javax.swing.JOptionPane
import java.awt.datatransfer.StringSelection
import java.awt.Toolkit

class ProvidersPanel(val project: Project) : JPanel(BorderLayout()) {
    private val searchField = JTextField()
    private val tableModel = DefaultTableModel(
        arrayOf("Provided Type", "Qualifiers", "Scope", "Module", "#C"), 0
    )
    private val providerTable = JTable(tableModel)
    private val rowSorter = TableRowSorter(tableModel)
    private val statusLabel = JLabel()

    // Replace sample data with KnitProvider list
    private var model: KnitModel = KnitModel()
    private var providers: List<KnitProvider> = emptyList()
    private val detailsPanel = ProviderDetailsPanel()

    init {
        providerTable.rowSorter = rowSorter
        providerTable.fillsViewportHeight = true
        providerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION)

        // Populate table
        setProviders(providers)

        // Search/filter logic
        searchField.toolTipText = "Filter providers (type / qualifier / scope)"
        searchField.addKeyListener(object : KeyAdapter() {
            override fun keyReleased(e: KeyEvent) {
                val text = searchField.text.trim()
                if (text.isEmpty()) {
                    rowSorter.rowFilter = null
                } else {
                    rowSorter.rowFilter = RowFilter.regexFilter("(?i)" + Regex.escape(text))
                }
                updateStatus()
            }
        })

        val topPanel = JPanel(BorderLayout())
        topPanel.add(searchField, BorderLayout.CENTER)

        val tablePanel = JPanel(BorderLayout())
        tablePanel.add(topPanel, BorderLayout.NORTH)
        tablePanel.add(JScrollPane(providerTable), BorderLayout.CENTER)
        tablePanel.add(statusLabel, BorderLayout.SOUTH)
        updateStatus()

        // Context menu for consumers and more
        val popupMenu = JPopupMenu()
        val navigateItem = JMenuItem("Navigate to Source")
        navigateItem.addActionListener {
            val selectedRow = providerTable.selectedRow
            if (selectedRow >= 0) {
                val modelRow = providerTable.convertRowIndexToModel(selectedRow)
                val provider = providers[modelRow]
                SourceNavigation.openFileAtLine(project, provider.sourceFile, provider.line)
            }
        }
        val copyTypeItem = JMenuItem("Copy Provided Type")
        copyTypeItem.addActionListener {
            val selectedRow = providerTable.selectedRow
            if (selectedRow >= 0) {
                val modelRow = providerTable.convertRowIndexToModel(selectedRow)
                val provider = providers[modelRow]
                val clipboard = Toolkit.getDefaultToolkit().systemClipboard
                clipboard.setContents(StringSelection(provider.providedType), null)
            }
        }
        val showConsumersItem = JMenuItem("Show Consumers")
        showConsumersItem.addActionListener {
            val selectedRow = providerTable.selectedRow
            if (selectedRow >= 0) {
                val modelRow = providerTable.convertRowIndexToModel(selectedRow)
                val provider = providers[modelRow]
                val consumers = model.injections.filter { it.provider == provider.fqName }
                if (consumers.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No consumers found.", "Consumers", JOptionPane.INFORMATION_MESSAGE)
                } else {
                    val msg = consumers.joinToString("\n") { it.site }
                    JOptionPane.showMessageDialog(this, msg, "Consumers of ${provider.providedType}", JOptionPane.INFORMATION_MESSAGE)
                }
            }
        }
        popupMenu.add(navigateItem)
        popupMenu.add(copyTypeItem)
        popupMenu.add(showConsumersItem)
        providerTable.componentPopupMenu = popupMenu

        // Selection listener stub
        providerTable.selectionModel.addListSelectionListener { e ->
            if (!e.valueIsAdjusting) {
                val selectedRow = providerTable.selectedRow
                if (selectedRow >= 0) {
                    val modelRow = providerTable.convertRowIndexToModel(selectedRow)
                    val provider = providers[modelRow]
                    detailsPanel.updateDetails(provider)
                    println("Selected provider: ${provider.providedType}, Qualifiers: ${provider.qualifiers}")
                } else {
                    detailsPanel.updateDetails(null)
                }
            }
        }

        // Double-click navigation stub
        providerTable.addMouseListener(object : java.awt.event.MouseAdapter() {
            override fun mouseClicked(e: java.awt.event.MouseEvent) {
                if (e.clickCount == 2 && providerTable.selectedRow >= 0) {
                    val selectedRow = providerTable.selectedRow
                    val modelRow = providerTable.convertRowIndexToModel(selectedRow)
                    val provider = providers[modelRow]
                    SourceNavigation.openFileAtLine(project, provider.sourceFile, provider.line)
                }
            }
        })

        // Splitter
        val splitter = JBSplitter(false, 0.7f)
        splitter.firstComponent = tablePanel
        splitter.secondComponent = detailsPanel

        add(splitter, BorderLayout.CENTER)
    }

    fun setModel(model: KnitModel) {
        this.model = model
        providers = model.providers
        setProviders(providers)
        providerTable.clearSelection()
        detailsPanel.updateDetails(null)
    }

    fun setProviders(data: List<KnitProvider>) {
        tableModel.setRowCount(0)
        for (row in data) {
            tableModel.addRow(arrayOf(row.providedType, row.qualifiers.joinToString(), row.scope, row.module, row.consumerCount))
        }
        updateStatus()
    }

    fun providerCount(): Int {
        return providers.size
    }

    private fun updateStatus() {
        val total = providers.size
        val filtered = providerTable.rowCount
        statusLabel.text = if (filtered == total) {
            "Showing $total providers"
        } else {
            "Showing $filtered (filtered from $total) providers"
        }
    }
}
