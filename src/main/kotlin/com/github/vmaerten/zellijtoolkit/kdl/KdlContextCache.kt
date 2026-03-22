package com.github.vmaerten.zellijtoolkit.kdl

import com.intellij.openapi.editor.Document

/**
 * File-level cache for KDL context parsing.
 * Keyed on document modification stamp — invalidated automatically on every edit.
 * Reduces parsing from O(tokens × fileSize) to O(fileSize) per edit cycle.
 */
object KdlContextCache {
    @Volatile
    private var cachedStamp: Long = -1

    @Volatile
    private var cachedResult: KdlContextParser.KdlFileContext? = null

    @Volatile
    private var cachedDocIdentity: Int = 0

    fun get(document: Document): KdlContextParser.KdlFileContext {
        val stamp = document.modificationStamp
        val identity = System.identityHashCode(document)
        val cached = cachedResult
        if (cached != null && cachedStamp == stamp && cachedDocIdentity == identity) {
            return cached
        }
        val result = KdlContextParser.parseFile(document.text)
        cachedResult = result
        cachedStamp = stamp
        cachedDocIdentity = identity
        return result
    }
}
