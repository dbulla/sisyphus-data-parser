package com.nurflugel.sisyphus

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
import javafx.scene.control.TextField

class Display : Application() {

    override fun start(primaryStage: Stage) {
        val parser = SisyphusParser()
        parser.begin()
        val tracks = parser.tracks
        val playLists = parser.playlists
        val stage = Stage()
        stage.title = "Sisyphus Data"
        val borderPane = BorderPane()

        val allImages = mutableListOf<Pair<String, Image>>()

        tracks.forEach { (id, track) ->
            val url = File(track.fullImagePath).toURI().toURL()
            val image: Image = Image(url.toString())
            allImages.add(id to image)
        }

        val imageList: ObservableList<Image> = FXCollections.observableArrayList()
        imageList.addAll(allImages.map { it.second })
        val filteredData = FilteredList(imageList, Predicate { p: Image -> true })


        val imageGrid = getImageGrid(filteredData)
        borderPane.center = imageGrid
        val comboBox = ComboBox(FXCollections.observableArrayList(playLists.values.sortedBy { it.name }))

        //        comboBox.focusedProperty().addListener(ChangeListener { o: ObservableValue<out Boolean>, oldValue: Boolean, newValue: Boolean ->
        //            if (newValue) comboBox.show() else comboBox.hide()
        //        })

        comboBox.selectionModel.selectedItemProperty().addListener { _, _, newPlaylist ->
            if (newPlaylist != null) {
                filteredData.setPredicate { it ->
                    newPlaylist.tracks
                            .mapNotNull { tracks[it] }
                            .map { "file:${it.fullImagePath}" }.contains(it.url) }
            }
            else {
                imageList.setAll(allImages.map { it.second })
            }
        }

        val gridPane= GridPane()
        gridPane.vgap = 10.0
        gridPane.hgap = 10.0
        gridPane.padding = Insets(30.0, 30.0, 0.0, 30.0)
        gridPane.add(comboBox, 0, 0)
        // image size - reversed - tantalus mode
        val imageTextField = TextField("Image Size:")
        gridPane.add(imageTextField, 1, 0)
        gridPane.add(Label("Track"), 2, 0)

        borderPane.top = gridPane
        val scene = Scene(borderPane, 1000.0, 1400.0)
        stage.scene = scene
        stage.show()
    }

    private fun getImageGrid(imageList: ObservableList<Image>): GridView<*> {
        val colorGrid: GridView<Image> = GridView<Image>(imageList)
        val cellSize = 200.0
        colorGrid.cellWidth = cellSize
        colorGrid.cellHeight = cellSize
        colorGrid.cellFactory = Callback {
            val cell = ImageGridCell(true)
            cell.setOnMouseClicked { event ->
                val clickedImage = cell.item
                if (clickedImage != null) {
                    println("Cell clicked with image: ${clickedImage.url}")
                }
            }
            cell
        }
        return colorGrid
    }


    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            launch(Display::class.java)
        }
    }
}