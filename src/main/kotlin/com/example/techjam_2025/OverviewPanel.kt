package com.example.techjam_2025

import javax.swing.*
import java.awt.BorderLayout
import java.awt.GridLayout
import java.text.SimpleDateFormat
import java.util.Date

class OverviewPanel : JPanel(BorderLayout()) {
    private val componentsLabel = JLabel()
    private val providersLabel = JLabel()
    private val injectionsLabel = JLabel()
    private val unresolvedLabel = JLabel()
    private val issuesLabel = JLabel()
    private val timestampLabel = JLabel()
    private val issuesList = JTextArea()
    private val noDataLabel = JLabel("No data loaded.", SwingConstants.CENTER)

    init {
        val metricsPanel = JPanel(GridLayout(1, 5, 8, 8))
        metricsPanel.add(componentsLabel)
        metricsPanel.add(providersLabel)
        metricsPanel.add(injectionsLabel)
        metricsPanel.add(unresolvedLabel)
        metricsPanel.add(issuesLabel)
        val topPanel = JPanel(BorderLayout())
        topPanel.add(metricsPanel, BorderLayout.NORTH)
        topPanel.add(timestampLabel, BorderLayout.SOUTH)
        add(topPanel, BorderLayout.NORTH)
        add(noDataLabel, BorderLayout.CENTER)
        issuesList.isEditable = false
        issuesList.background = null
        issuesList.border = null
        add(JScrollPane(issuesList), BorderLayout.SOUTH)
        update(KnitModel())
    }

    fun update(model: KnitModel) {
        if (model.providers.isEmpty() && model.injections.isEmpty() && model.components.isEmpty()) {
            noDataLabel.isVisible = true
        } else {
            noDataLabel.isVisible = false
        }
        componentsLabel.text = "<html><b>Components:</b> ${model.components.size}</html>"
        providersLabel.text = "<html><b>Providers:</b> ${model.providers.size}</html>"
        injectionsLabel.text = "<html><b>Injections:</b> ${model.injections.size}</html>"
        val unresolved = model.issues.count { it.code == "unresolved" }
        unresolvedLabel.text = "<html><b>Unresolved:</b> $unresolved</html>"
        issuesLabel.text = "<html><b>Issues:</b> ${model.issues.size}</html>"
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        timestampLabel.text = "<html><i>Last refresh:</i> ${sdf.format(Date(model.timestamp))}</html>"
        val issues = model.issues.take(5)
        if (issues.isNotEmpty()) {
            issuesList.text = issues.joinToString("\n") { "[${it.severity}] ${it.message}" }
        } else {
            issuesList.text = ""
        }
    }
}
