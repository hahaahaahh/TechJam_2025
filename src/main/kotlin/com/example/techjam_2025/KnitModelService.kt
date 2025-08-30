package com.example.techjam_2025

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.openapi.application.ApplicationManager
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import java.util.Timer
import java.util.TimerTask
import java.util.concurrent.atomic.AtomicBoolean

@Service
class KnitModelService(val project: Project) {
    @Volatile private var model: KnitModel = KnitModel()
    private val listeners = CopyOnWriteArrayList<(KnitModel) -> Unit>()
    private val gson = Gson()
    private val debounceTimer = Timer()
    private val refreshScheduled = AtomicBoolean(false)

    init {
        // Watch for dependency-tree.json changes
        val connection = ApplicationManager.getApplication().messageBus.connect(project)
        connection.subscribe(VirtualFileManager.VFS_CHANGES, object : com.intellij.openapi.vfs.newvfs.BulkFileListener {
            override fun after(events: List<com.intellij.openapi.vfs.newvfs.events.VFileEvent>) {
                if (events.any { it.path.endsWith("dependency-tree.json") }) {
                    debounceRefresh()
                }
            }
        })
    }

    private fun debounceRefresh() {
        if (refreshScheduled.getAndSet(true)) return
        debounceTimer.schedule(object : TimerTask() {
            override fun run() {
                refresh(async = true)
                refreshScheduled.set(false)
            }
        }, 500)
    }

    fun getModel(): KnitModel = model

    fun addListener(listener: (KnitModel) -> Unit) {
        listeners.add(listener)
    }
    fun removeListener(listener: (KnitModel) -> Unit) {
        listeners.remove(listener)
    }

    fun refresh(async: Boolean = true) {
        val runRefresh = {
            val newModel = loadModel()
            model = newModel
            listeners.forEach { it(newModel) }
        }
        if (async) thread { runRefresh() } else runRefresh()
    }

    private fun loadModel(): KnitModel {
        // Find dependency-tree.json in build/**/knit/
        val root = project.basePath ?: return KnitModel()
        val files = Files.walk(Paths.get(root)).filter {
            it.fileName.toString() == "dependency-tree.json"
        }.toList()
        if (files.isEmpty()) return KnitModel()
        val file = files.first().toFile()
        return try {
            val json = file.readText()
            gson.fromJson(json, KnitModel::class.java) ?: KnitModel()
        } catch (e: Exception) {
            KnitModel()
        }
    }

    companion object {
        fun getInstance(project: Project): KnitModelService = project.service()
    }
}
