package com.nurflugel.sisyphus

import com.nurflugel.sisyphus.SisyphusParser.Companion.BASE_DIR_NAME
import javafx.application.Application
import javafx.collections.FXCollections
import javafx.collections.ObservableList
import javafx.collections.transformation.FilteredList
import javafx.scene.Scene
import javafx.scene.control.ComboBox
import javafx.scene.image.Image
import javafx.scene.layout.BorderPane
import javafx.scene.layout.GridPane
import javafx.stage.Stage
import javafx.util.Callback
import org.controlsfx.control.GridView
import org.controlsfx.control.cell.ImageGridCell
import java.io.File
import java.util.function.Predicate
import javafx.geometry.Insets;
import javafx.scene.control.Label


class Display : Application() {
    var currentPlaylist: Playlist? = null
    // create the dialog only once, so we can only have 1 instance
    val detailsDialog: DetailsDialog = DetailsDialog()

    override fun start(primaryStage: Stage) {
        val parser = SisyphusParser()
        parser.begin()
        val tracks = parser.tracks
        val playLists = parser.playlists
        val stage = Stage()
        stage.title = "Sisyphus Data"
        val borderPane = BorderPane()

        val allImages = mutableListOf<Pair<String, Image>>()
        val imageTrackMap = mutableMapOf<String, Track>()

        tracks.forEach { (id, track) ->
            val url = File(track.fullImagePath).toURI().toURL()
            val image: Image = Image(url.toString())
            allImages.add(id to image)
            imageTrackMap[image.url] = track
        }

        val imageList: ObservableList<Image> = FXCollections.observableArrayList()
        imageList.addAll(allImages.map { it.second })
        val filteredData = FilteredList(imageList, Predicate { p: Image -> true })

        val imageGrid = createImageGrid(filteredData, imageTrackMap)
        borderPane.center = imageGrid
        val comboBox = ComboBox(FXCollections.observableArrayList(playLists.values.sortedBy { it.name }))

        comboBox.selectionModel.selectedItemProperty().addListener { _, _, newPlaylist ->
            if (newPlaylist != null) {
                println(">>>>Selected playlist: ${newPlaylist.name}")
                currentPlaylist = newPlaylist
                filteredData.setPredicate { it ->
                    newPlaylist.tracks
                            .mapNotNull { tracks[it] }
                            .map { "file:${it.fullImagePath}" }
                            .contains(it.url)
                } //todo inelegant, figure out a way to use the track id
            }
            else {
                imageList.setAll(allImages.map { it.second })
            }
        }

        val gridPane = GridPane()
        gridPane.vgap = 10.0
        gridPane.hgap = 10.0
        gridPane.padding = Insets(30.0, 30.0, 0.0, 30.0)
        gridPane.add(Label("Playlist:"), 0, 0)
        gridPane.add(comboBox, 1, 0)
        borderPane.top = gridPane
        val scene = Scene(borderPane, 1000.0, 1400.0)
        stage.scene = scene
        stage.show()
    }

    private fun createImageGrid(imageList: ObservableList<Image>, imageTrackMap: MutableMap<String, Track>): GridView<*> {
        val colorGrid: GridView<Image> = GridView(imageList)
        val cellSize = 200.0
        colorGrid.cellWidth = cellSize
        colorGrid.cellHeight = cellSize
        colorGrid.cellFactory = Callback {
            val cell = ImageGridCell(true)
            cell.setOnMouseClicked { event ->
                val clickedImage = cell.item
                if (clickedImage != null) {
                    showDetailsDialog(clickedImage, imageTrackMap, currentPlaylist)
                }
            }
            cell
        }
        return colorGrid
    }

    private fun showDetailsDialog(clickedImage: Image, imageTrackMap: MutableMap<String, Track>, currentPlaylist: Playlist?) {
        println("Cell clicked with image: ${clickedImage.url}")
        val track = imageTrackMap[clickedImage.url]!!
        // todo make this configurable?
        val trackPath = File(BASE_DIR_NAME, "/sisbot-server/sisbot/content/tracks/${track.id}.thr").absolutePath

        detailsDialog.populateAndShowDialog(clickedImage, imageTrackMap, currentPlaylist, track, trackPath)

    }

    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            launch(Display::class.java)
        }
    }
}