package com.nightmarehospital.game.gameplay

import com.nightmarehospital.game.core.ItemType

class InventorySystem(val maxSlots: Int = 8) {
    private val items = ArrayList<ItemType>()
    val documents = LinkedHashSet<ItemType>()

    fun add(item: ItemType): Boolean {
        if (isDocument(item)) {
            documents.add(item)
            return true
        }
        if (items.size >= maxSlots) return false
        items.add(item)
        return true
    }

    fun has(item: ItemType): Boolean = items.contains(item) || documents.contains(item)

    fun remove(item: ItemType): Boolean = items.remove(item)

    fun dropLast(): ItemType? {
        if (items.isEmpty()) return null
        return items.removeAt(items.size - 1)
    }

    fun getItems(): List<ItemType> = items.toList()

    fun getDocumentCount(): Int = documents.size

    fun clear() {
        items.clear()
        documents.clear()
    }

    fun restore(itemNames: List<String>, docNames: List<String>) {
        items.clear()
        documents.clear()
        for (n in itemNames) {
            runCatching { ItemType.valueOf(n) }.getOrNull()?.let { items.add(it) }
        }
        for (n in docNames) {
            runCatching { ItemType.valueOf(n) }.getOrNull()?.let { documents.add(it) }
        }
    }

    companion object {
        fun isDocument(item: ItemType): Boolean =
            item == ItemType.DOCUMENT_1 || item == ItemType.DOCUMENT_2 ||
            item == ItemType.DOCUMENT_3 || item == ItemType.DOCUMENT_4
    }
}
