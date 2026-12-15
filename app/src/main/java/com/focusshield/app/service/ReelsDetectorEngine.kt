package com.focusshield.app.service

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/**
 * 3-Layer Update-Resilient Reels/Shorts Detection Engine.
 *
 * Layer 1: Suffix/keyword matching on viewIdResourceName (survives minor refactors).
 * Layer 2: Semantic contentDescription & text matching across English + Bengali + selected tab state.
 * Layer 3: Structural & geometric heuristic (full-screen vertical pager + right-edge action stack),
 *          ensuring blocking continues working even after major YouTube/IG/FB app updates obfuscate IDs.
 */
object ReelsDetectorEngine {

    private const val MAX_NODES_TO_VISIT = 140

    private val ytIdTokens = listOf(
        "reel_recycler", "reel_watch_player", "shorts_player",
        "reel_player_page_container", "reel_pivot_button"
    )
    private val igIdTokens = listOf(
        "clips_viewer_view_pager", "clips_video_container", "reel_viewer_root"
    )
    private val fbIdTokens = listOf(
        "reels_viewer", "fb_shorts", "short_form_video"
    )

    fun isShortFormFeedActive(
        root: AccessibilityNodeInfo?,
        target: PlatformTarget,
        screenWidth: Int,
        screenHeight: Int
    ): Boolean {
        if (root == null) return false

        // TikTok itself is a dedicated short-form vertical feed app
        if (target == PlatformTarget.TIKTOK) return true

        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0

        var hasFullScreenVerticalPager = false
        var rightEdgeActionButtons = 0
        var hasShortsOrReelsSemanticCue = false

        val rect = Rect()

        while (queue.isNotEmpty() && visited < MAX_NODES_TO_VISIT) {
            val node = queue.removeFirst()
            visited++

            val id = node.viewIdResourceName?.lowercase().orEmpty()
            val desc = node.contentDescription?.toString()?.lowercase().orEmpty()
            val text = node.text?.toString()?.lowercase().orEmpty()
            val cls = node.className?.toString().orEmpty()

            // LAYER 1: Resource ID substring check
            when (target) {
                PlatformTarget.YOUTUBE_SHORTS -> {
                    if (ytIdTokens.any { id.contains(it) }) return true
                    if (node.isSelected && (desc.contains("shorts") || text == "shorts" || text == "শর্টস")) {
                        return true
                    }
                    if (desc.contains("remix this short") || desc.contains("shorts player") || desc.contains("subscribe to")) {
                        hasShortsOrReelsSemanticCue = true
                    }
                }
                PlatformTarget.INSTAGRAM_REELS -> {
                    if (igIdTokens.any { id.contains(it) }) return true
                    if (node.isSelected && (desc == "reels" || text == "reels" || desc.contains("reels tab"))) {
                        return true
                    }
                    if (desc.contains("reel by") || desc.contains("remix") || desc.contains("original audio")) {
                        hasShortsOrReelsSemanticCue = true
                    }
                }
                PlatformTarget.FACEBOOK_REELS -> {
                    if (fbIdTokens.any { id.contains(it) }) return true
                    if (desc.contains("reels") && (desc.contains("like") || desc.contains("comment") || desc.contains("share"))) {
                        hasShortsOrReelsSemanticCue = true
                    }
                    if (text == "reels" && node.isSelected) return true
                }
                PlatformTarget.TIKTOK -> return true
            }

            // LAYER 3: Geometric full-screen vertical pager + right-side action column
            if (screenWidth > 0 && screenHeight > 0) {
                node.getBoundsInScreen(rect)
                val coversMostlyFullScreen = rect.width() >= screenWidth * 0.88 && rect.height() >= screenHeight * 0.72
                if (coversMostlyFullScreen && (cls.contains("ViewPager") || cls.contains("RecyclerView"))) {
                    hasFullScreenVerticalPager = true
                }
                val isOnRightEdge = rect.left >= screenWidth * 0.78 && rect.top >= screenHeight * 0.35 && rect.bottom <= screenHeight * 0.92
                if (isOnRightEdge && node.isClickable && rect.width() in 48..220 && rect.height() in 48..220) {
                    rightEdgeActionButtons++
                }
            }

            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }

        // Combined heuristic verdict (resistant to obfuscated View IDs after app updates)
        return hasFullScreenVerticalPager && (hasShortsOrReelsSemanticCue || rightEdgeActionButtons >= 3)
    }
}
