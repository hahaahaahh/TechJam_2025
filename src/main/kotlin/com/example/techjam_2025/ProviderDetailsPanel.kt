package com.example.techjam_2025

import javax.swing.*
import java.awt.Component

class ProviderDetailsPanel : JPanel() {
    private val typeLabel = JLabel()
    private val qualifiersLabel = JLabel()
    private val scopeLabel = JLabel()
    private val moduleLabel = JLabel()
    private val consumersLabel = JLabel()
    private val emptyLabel = JLabel("<html><b>Select a provider</b></html>")

    init {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)
        alignmentX = Component.LEFT_ALIGNMENT
        add(typeLabel)
        add(qualifiersLabel)
        add(scopeLabel)
        add(moduleLabel)
        add(consumersLabel)
        add(emptyLabel)
        updateDetails(null)
    }

    fun updateDetails(provider: KnitProvider?) {
        if (provider == null) {
            typeLabel.isVisible = false
            qualifiersLabel.isVisible = false
            scopeLabel.isVisible = false
            moduleLabel.isVisible = false
            consumersLabel.isVisible = false
            emptyLabel.isVisible = true
        } else {
            typeLabel.text = "<html><b>Type:</b> ${provider.providedType}</html>"
            qualifiersLabel.text = "<html><b>Qualifiers:</b> ${provider.qualifiers}</html>"
            scopeLabel.text = "<html><b>Scope:</b> ${provider.scope}</html>"
            moduleLabel.text = "<html><b>Module:</b> ${provider.module}</html>"
            consumersLabel.text = "<html><b>Consumers:</b> ${provider.consumerCount}</html>"
            typeLabel.isVisible = true
            qualifiersLabel.isVisible = true
            scopeLabel.isVisible = true
            moduleLabel.isVisible = true
            consumersLabel.isVisible = true
            emptyLabel.isVisible = false
        }
    }
}
