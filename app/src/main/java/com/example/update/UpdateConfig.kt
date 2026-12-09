package com.example.update

const val GITHUB_OWNER = "mhdasjidp"
const val GITHUB_REPO = "VidTube"
const val UPDATE_JSON_URL = "https://$GITHUB_OWNER.github.io/$GITHUB_REPO/update.json"

object UpdateConfig {
    val githubOwner: String
        get() = GITHUB_OWNER

    val githubRepo: String
        get() = GITHUB_REPO

    val updateJsonUrl: String
        get() = UPDATE_JSON_URL

    fun isPlaceholderRepository(): Boolean {
        val owner = GITHUB_OWNER.trim()
        val repo = GITHUB_REPO.trim()
        return owner.isEmpty() ||
            repo.isEmpty() ||
            owner.equals("YOUR_GITHUB_USERNAME", ignoreCase = true) ||
            repo.equals("YOUR_REPO_NAME", ignoreCase = true)
    }
}
