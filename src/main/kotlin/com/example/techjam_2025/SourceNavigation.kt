package com.example.techjam_2025

import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.openapi.ui.Messages

object SourceNavigation {
    fun openFileAtLine(project: Project, filePath: String, line: Int) {
        val vFile = LocalFileSystem.getInstance().findFileByPath(filePath)
        if (vFile != null) {
            val editor = FileEditorManager.getInstance(project).openFile(vFile, true).firstOrNull()
            if (editor is com.intellij.openapi.fileEditor.TextEditor && line > 0) {
                val doc = editor.editor.document
                val lineIdx = (line - 1).coerceIn(0, doc.lineCount - 1)
                val offset = doc.getLineStartOffset(lineIdx)
                editor.editor.caretModel.moveToOffset(offset)
                editor.editor.scrollingModel.scrollToCaret(com.intellij.openapi.editor.ScrollType.CENTER)
            }
        } else {
            Messages.showWarningDialog(project, "File not found: $filePath", "Navigation Error")
        }
    }
}
