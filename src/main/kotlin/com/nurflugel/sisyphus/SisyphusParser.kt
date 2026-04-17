package com.nurflugel.sisyphus

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

class SisyphusParser {
    lateinit var playlists: Map<String, Playlist>
    lateinit var tracks: Map<String, Track>

    val json = Json {
        ignoreUnknownKeys = true
        allowStructuredMapKeys = true
        explicitNulls = false
        isLenient = true
    }

    fun begin() {
        readSettingsJsonFile()
//        readImgDir()
//        readTracksDir()
//        constructUi()
    }

    private fun constructUi() {
        TODO("Not yet implemented")
    }

    private fun readTracksDir() {
        TODO("Not yet implemented")
    }

    private fun readImgDir() {
        TODO("Not yet implemented")
    }

    private fun readSettingsJsonFile() {
        val settingsFile = File(BASE_DIR_NAME, "/sisbot-server/sisbot/content/status.json")
        val jsonString = settingsFile.readText()
        val data = json.parseToJsonElement(jsonString)
        println("SisyphusParser.readSettingsJsonFile")

        val jsonArray = data.jsonArray

        tracks = jsonArray
                .filter { it.jsonObject["t"]?.jsonPrimitive?.content?.contains("track") == true }
                .associate {
                    val id = it.jsonObject["i"]?.jsonPrimitive?.content!!
                    val name = it.jsonObject["n"]?.jsonPrimitive?.content!!
                    val isReversable = it.jsonObject["rvs"]?.jsonPrimitive?.boolean
                            ?: false
                    val author = it.jsonObject["cbn"]?.jsonPrimitive?.content
                    val smallImagePath = "$BASE_DIR_NAME/sisbot-server/siscloud/img/tracks/${id}_100.png"
                    val fullImagePath = "$BASE_DIR_NAME/sisbot-server/siscloud/img/tracks/${id}_400.png"
                    val reversedImagePath = "$BASE_DIR_NAME/sisbot-server/siscloud/img/tracks/${id}_R_400.png"
                    val track = Track(id, name, isReversable, author, smallImagePath, fullImagePath, reversedImagePath)
                    id to track
                }

        playlists = jsonArray
                .filter { it.jsonObject["t"]?.jsonPrimitive?.content?.contains("playlist") == true }
                .associate {
                    val id = it.jsonObject["i"]?.jsonPrimitive?.content!!
                    val name = it.jsonObject["n"]?.jsonPrimitive?.content!!
                    // todo iterate through this - for each, get the ID of the track - use that to key in track from above map
                    val tracks = it.jsonObject["tr"]?.jsonArray
                            ?.map { jsonData ->
                                val element = jsonData.jsonObject["id"]!!
                                element.jsonPrimitive.content
                            }!!

                    val playlist = Playlist(id, name, tracks)
                    id to playlist
                }

        println("Found ${playlists.size} playlists")
        println("Found ${tracks.size} tracks")

    }

    companion object {
          val BASE_DIR_NAME = "/Users/douglasbullard/Documents/Sisyphus_Backups/2026-04-13"
    }
}

fun main() {
    SisyphusParser()
}
