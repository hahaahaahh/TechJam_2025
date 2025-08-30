package com.example.techjam_2025

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory
import javax.swing.JPanel
import javax.swing.JTabbedPane
import java.awt.BorderLayout
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.ui.content.Content
import javax.swing.SwingUtilities

class KnitToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val tabbedPane = JTabbedPane()
        val overviewPanel = OverviewPanel()
        val providersPanel = ProvidersPanel(project)
        val injectionsPanel = InjectionsPanel()
        val issuesPanel = IssuesPanel()
        tabbedPane.addTab("Overview", overviewPanel)
        tabbedPane.addTab("Providers", providersPanel)
        tabbedPane.addTab("Injections", injectionsPanel)
        tabbedPane.addTab("Issues", issuesPanel)

        val rootPanel = JPanel(BorderLayout())
        rootPanel.add(tabbedPane, BorderLayout.CENTER)

        val contentFactory = ContentFactory.SERVICE.getInstance()
        val content = contentFactory.createContent(rootPanel, "", false)
        toolWindow.contentManager.addContent(content)

        // Model service
        val modelService = KnitModelService.getInstance(project)
        modelService.addListener { model ->
            SwingUtilities.invokeLater {
                overviewPanel.update(model)
                providersPanel.setModel(model)
                injectionsPanel.setModel(model)
                issuesPanel.setModel(model)
                toolWindow.stripeTitle = "Knit (${model.providers.size}P/${model.injections.size}I/${model.issues.count { it.code == "unresolved" }}U)"
            }
        }
        modelService.refresh(async = true)

        // Add Refresh action to toolbar
        val actionGroup = DefaultActionGroup()
        actionGroup.add(object : AnAction("Refresh") {
            override fun actionPerformed(e: AnActionEvent) {
                modelService.refresh(async = true)
            }
        })
        toolWindow.setTitleActions(actionGroup.getChildren(null).toList())
    }
}
