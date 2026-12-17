package com.app.pixelcraft.domain.editor

/**
 * Alignment commands for a single layer. Lives in domain.editor because
 * LayerOperations consumes it; presentation re-exports it via typealias
 * so UI code keeps using the same name.
 */
enum class AlignmentAction {
    CENTER_HORIZONTAL,
    CENTER_VERTICAL,
    ALIGN_LEFT,
    ALIGN_RIGHT,
    ALIGN_TOP,
    ALIGN_BOTTOM
}
