package com.nurflugel.sisyphus

data class Playlist(
    val id: String,
    val name: String,
    val tracks: List<String>,
) {
    override fun toString(): String {
        return name
    }
}