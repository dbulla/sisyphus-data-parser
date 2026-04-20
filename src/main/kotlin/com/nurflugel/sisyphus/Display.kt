package com.nurflugel.sisyphus

import com.nurflugel.showthr.ShowTHR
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
import javafx.scene.control.Button
import javafx.scene.control.CheckBox
import javafx.scene.control.Label
import javafx.scene.image.ImageView

// todo make these persistent using Java Preferences
data class DialogSettings(
    var tableDiameter: String = "500",
    var reversed: Boolean = false,
    var tantalusMode: Boolean = false,
    var skipValue: String = "4",
) {

}

class Display : Application() {
    var currentPlaylist: Playlist? = null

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

        val dialog = Stage()
        dialog.title = "Track Details - ${track.name}"
        val showThrDialogTitle = when (currentPlaylist) {
            null -> track.name
            else -> "${currentPlaylist.name}/${track.name}"
        }

        val dialogPane = BorderPane()
        dialogPane.padding = Insets(20.0)

        // Images section
        val imagesPane = GridPane()
        imagesPane.hgap = 20.0
        imagesPane.vgap = 10.0

        val normalImageView = ImageView(clickedImage)
        normalImageView.fitWidth = 400.0
        normalImageView.isPreserveRatio = true
        imagesPane.add(Label("Normal:"), 0, 0)
        imagesPane.add(normalImageView, 0, 1)

        if (track.isReversable && File(track.reversedImagePath).exists()) {
            val reversedImage = Image(File(track.reversedImagePath).toURI().toString())
            val reversedImageView = ImageView(reversedImage)
            reversedImageView.fitWidth = 400.0
            reversedImageView.isPreserveRatio = true
            imagesPane.add(Label("Reversed:"), 1, 0)
            imagesPane.add(reversedImageView, 1, 1)
        }

        dialogPane.top = imagesPane

        // Metadata section
        val metadataPane = GridPane()
        metadataPane.hgap = 10.0
        metadataPane.vgap = 5.0
        metadataPane.padding = Insets(20.0, 0.0, 20.0, 0.0)

        var row = 0
        metadataPane.add(Label("Track ID:"), 0, row)
        metadataPane.add(Label(track.id), 1, row++)
        metadataPane.add(Label("Name:"), 0, row)
        metadataPane.add(Label(track.name), 1, row++)
        metadataPane.add(Label("Author:"), 0, row)
        metadataPane.add(
            Label(
                track.author
                        ?: "Unknown"
            ), 1, row++
        )
        metadataPane.add(Label("Reversable:"), 0, row)
        metadataPane.add(Label(if (track.isReversable) "Yes" else "No"), 1, row++)

        dialogPane.center = metadataPane

        // Options section
        val optionsPane = GridPane()
        optionsPane.hgap = 10.0
        optionsPane.vgap = 10.0

        val tableDiameterCombo = ComboBox(FXCollections.observableArrayList("100", "200", "300", "400", "500", "1000", "1500", "2000", "3000"))
        tableDiameterCombo.selectionModel.select(dialogSettings.tableDiameter)
        tableDiameterCombo.selectionModel.selectedItemProperty().addListener { _, _, newValue ->
            if (newValue != null) dialogSettings.tableDiameter = newValue
        }
        optionsPane.add(Label("Table Diameter:"), 0, 0)
        optionsPane.add(tableDiameterCombo, 1, 0)

        val skipCombo = ComboBox(FXCollections.observableArrayList("1", "2", "4", "10", "20", "40", "100", "200"))
        skipCombo.selectionModel.select(dialogSettings.skipValue)
        skipCombo.selectionModel.selectedItemProperty().addListener { _, _, newValue ->
            if (newValue != null) dialogSettings.skipValue = newValue
        }
        optionsPane.add(Label("Skip:"), 2, 0)
        optionsPane.add(skipCombo, 3, 0)

        val reversedCheckBox = CheckBox("Reversed")
        //        reversedCheckBox.isDisable = !track.isReversable
        reversedCheckBox.isSelected = dialogSettings.reversed && track.isReversable
        reversedCheckBox.selectedProperty().addListener { _, _, newValue ->
            dialogSettings.reversed = newValue
        }
        optionsPane.add(reversedCheckBox, 0, 1)

        val tantalusCheckBox = CheckBox("Tantalus Mode")
        tantalusCheckBox.isSelected = dialogSettings.tantalusMode
        tantalusCheckBox.selectedProperty().addListener { _, _, newValue ->
            dialogSettings.tantalusMode = newValue
        }
        optionsPane.add(tantalusCheckBox, 1, 1)

        val showButton = Button("Show Track")
        showButton.setOnAction {
            val args = mutableListOf("-i", trackPath, "-quit", "-tableDiameter", tableDiameterCombo.value, "-skip", skipCombo.value, "-dialogTitle", showThrDialogTitle)
            if (reversedCheckBox.isSelected) args.add("-reversed")
            if (tantalusCheckBox.isSelected) args.add("-tantalus")
            args.add("-dontQuitOnClose") // tell the ShowTHR UI to NOT quit when the window is closed, as this kills the JavaFX UI for THIS app!
            args.add("-dontSaveImage") // just show the image, don't save it'
            Thread {
                ShowTHR.main(args.toTypedArray())
            }.start()
            dialog.close()
        }
        optionsPane.add(showButton, 0, 2)

        val closeButton = Button("Close")
        closeButton.setOnAction { dialog.close() }
        optionsPane.add(closeButton, 1, 2)

        dialogPane.bottom = optionsPane

        val dialogScene = Scene(dialogPane)
        dialog.scene = dialogScene
        dialog.show()
    }


    companion object {
        private val dialogSettings = DialogSettings("500", false, false, "1")

        @JvmStatic
        fun main(args: Array<String>) {
            launch(Display::class.java)
        }
    }
}