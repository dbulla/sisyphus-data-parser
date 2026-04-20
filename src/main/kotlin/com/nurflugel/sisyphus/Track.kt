package com.nurflugel.sisyphus

data class Track(
    val id: String,
    val name: String,
    val isReversable: Boolean,
    val author: String?,
    val smallImagePath: String,
    val fullImagePath: String,
    val reversedImagePath: String,
) {
    override fun toString(): String {
        return name
    }
}