package com.focusshield.app.service

enum class PlatformTarget(
    val id: String,
    val displayNameBn: String,
    val subtitleBn: String,
    val packages: Set<String>
) {
    YOUTUBE_SHORTS(
        id = "youtube_shorts",
        displayNameBn = "YouTube Shorts",
        subtitleBn = "শুধু Shorts ব্লক হবে, সাধারণ ভিডিও চালু থাকবে",
        packages = setOf("com.google.android.youtube")
    ),
    INSTAGRAM_REELS(
        id = "instagram_reels",
        displayNameBn = "Instagram Reels",
        subtitleBn = "Reels ট্যাব ও রিলস ফিড ব্লক, মেসেজ ও পোস্ট চালু",
        packages = setOf("com.instagram.android")
    ),
    FACEBOOK_REELS(
        id = "facebook_reels",
        displayNameBn = "Facebook Reels",
        subtitleBn = "Facebook Reels প্লেয়ার অটো-ব্লক হবে",
        packages = setOf("com.facebook.katana")
    ),
    TIKTOK(
        id = "tiktok",
        displayNameBn = "TikTok",
        subtitleBn = "সম্পূর্ণ শর্ট-ভিডিও ফিড তাৎক্ষণিক ব্লক",
        packages = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
    );

    companion object {
        fun fromPackage(pkg: String?): PlatformTarget? {
            if (pkg.isNullOrBlank()) return null
            return entries.firstOrNull { pkg in it.packages }
        }
    }
}
