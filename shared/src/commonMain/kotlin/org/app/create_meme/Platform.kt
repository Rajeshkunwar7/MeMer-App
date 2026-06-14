package org.app.create_meme

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform