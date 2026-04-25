package com.nurflugel.sisyphus

import com.nurflugel.showthr.ShowTHR
import javafx.collections.FXCollections
import javafx.geometry.Insets
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.control.CheckBox
import javafx.scene.control.ComboBox
import javafx.scene.control.Label
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.scene.layout.BorderPane
import javafx.scene.layout.GridPane
import javafx.stage.Stage
import java.io.File

/** Dialog that shows the details of a track and lets the user generate images with options */
class DetailsDialog {
    val dialog = Stage()
    val metadataPane = GridPane()
    val imagesPane = GridPane()
    val optionsPane = GridPane()
    val dialogPane = BorderPane()
    val reversedCheckBox = CheckBox("Reversed")
    val tableDiameterCombo = ComboBox(FXCollections.observableArrayList("100", "200", "300", "400", "500", "1000", "1500", "2000", "3000"))
    val skipCombo = ComboBox(FXCollections.observableArrayList("1", "2", "4", "10", "20", "40", "100", "200"))
    val tantalusCheckBox = CheckBox("Tantalus Mode")
    val showButton = Button("Show Track")
    val dialogSettings = DialogSettings("1000", false, false, "4")
    val dialogScene = Scene(dialogPane)

    init {
        dialog.scene = dialogScene
        dialogPane.padding = Insets(20.0)
        imagesPane.hgap = 20.0
        imagesPane.vgap = 10.0
        imagesPane.add(Label("Normal:"), 0, 0)
        dialogPane.top = imagesPane

        // Metadata section
        metadataPane.hgap = 10.0
        metadataPane.vgap = 5.0
        metadataPane.padding = Insets(20.0, 0.0, 20.0, 0.0)

        var row = 0
        metadataPane.add(Label("Track ID:"), 0, row++)
        metadataPane.add(Label("Name:"), 0, row++)
        metadataPane.add(Label("Author:"), 0, row++)
        metadataPane.add(Label("Reversable:"), 0, row++)

        dialogPane.center = metadataPane

        // Options section
        optionsPane.hgap = 10.0
        optionsPane.vgap = 10.0

        tableDiameterCombo.selectionModel.select(dialogSettings.tableDiameter)
        tableDiameterCombo.selectionModel.selectedItemProperty().addListener { _, _, newValue ->
            if (newValue != null) dialogSettings.tableDiameter = newValue
        }
        optionsPane.add(Label("Table Diameter:"), 0, 0)
        optionsPane.add(tableDiameterCombo, 1, 0)

        skipCombo.selectionModel.select(dialogSettings.skipValue)
        skipCombo.selectionModel.selectedItemProperty().addListener { _, _, newValue ->
            if (newValue != null) dialogSettings.skipValue = newValue
        }
        optionsPane.add(Label("Skip:"), 2, 0)
        optionsPane.add(skipCombo, 3, 0)

        reversedCheckBox.selectedProperty().addListener { _, _, newValue ->
            dialogSettings.reversed = newValue
        }
        optionsPane.add(reversedCheckBox, 0, 1)


        tantalusCheckBox.isSelected = dialogSettings.tantalusMode
        tantalusCheckBox.selectedProperty().addListener { _, _, newValue ->
            dialogSettings.tantalusMode = newValue
        }
        optionsPane.add(tantalusCheckBox, 1, 1)

        optionsPane.add(showButton, 0, 2)

        val closeButton = Button("Close")
        closeButton.setOnAction { dialog.close() }
        optionsPane.add(closeButton, 1, 2)

        dialogPane.bottom = optionsPane
    }

    fun populateAndShowDialog(clickedImage: Image, imageTrackMap: MutableMap<String, Track>, currentPlaylist: Playlist?, track: Track, trackPath: String) {
        //        val dialog = Stage()
        dialog.title = "Track Details - ${track.name}"
        val normalImageView = ImageView(clickedImage)
        normalImageView.fitWidth = 400.0
        normalImageView.isPreserveRatio = true
        imagesPane.children.clear()
        imagesPane.add(normalImageView, 0, 1)

        if (track.isReversable && File(track.reversedImagePath).exists()) {
            val reversedImage = Image(File(track.reversedImagePath).toURI().toString())
            val reversedImageView = ImageView(reversedImage)
            reversedImageView.fitWidth = 400.0
            reversedImageView.isPreserveRatio = true
            imagesPane.add(Label("Reversed:"), 1, 0)
            imagesPane.add(reversedImageView, 1, 1)
        }

        var row = 0
        
        removeAndReplaceItem(metadataPane, 1, row++, Label(track.id))
        removeAndReplaceItem(metadataPane, 1, row++, Label(track.name))

        removeAndReplaceItem(metadataPane, 1, row++, Label(track.author ?: "Unknown"))
        removeAndReplaceItem(metadataPane, 1, row++, Label(if (track.isReversable) "Yes" else "No"))

        reversedCheckBox.isDisable = !track.isReversable
        reversedCheckBox.isSelected = dialogSettings.reversed && track.isReversable
        tantalusCheckBox.isSelected = dialogSettings.tantalusMode
        tantalusCheckBox.selectedProperty().addListener { _, _, newValue ->
            dialogSettings.tantalusMode = newValue
        }

        val showButton = Button("Show Track")
        showButton.setOnAction {

            var showThrDialogTitle = when (currentPlaylist) {
                null -> track.name
                else -> "${currentPlaylist.name}/${track.name}"
            }
            val args = mutableListOf("-i", trackPath, "-quit", "-tableDiameter", tableDiameterCombo.value, "-skip", skipCombo.value,)
            if (reversedCheckBox.isSelected) {
                args.add("-reversed")
                showThrDialogTitle += " Reversed"
            }
            if (tantalusCheckBox.isSelected) {
                args.add("-tantalus")
                showThrDialogTitle += " Tantalus"
            }

            args.add("-dialogTitle")
            args.add(showThrDialogTitle)
            args.add("-dontQuitOnClose") // tell the ShowTHR UI to NOT quit when the window is closed, as this kills the JavaFX UI for THIS app!
            args.add("-dontSaveImage") // just show the image, don't save it
            args.add("-ignoreRho") // Maybe make this an option in the GUI with it set as the default (slows down Tantalus rendering when the main ball rho is small so the secondary ball doesn't "skip" too much)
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

        dialog.show()
    }

    private fun removeAndReplaceItem(metadataPane: GridPane, col: Int, row: Int, item:  Label) {
        metadataPane.children.removeIf { GridPane.getColumnIndex(it) == col && GridPane.getRowIndex(it) == row }
        metadataPane.add(item, 1, row)

    }


}


// todo make these persistent using Java Preferences
data class DialogSettings(
    var tableDiameter: String = "500",
    var reversed: Boolean = false,
    var tantalusMode: Boolean = false,
    var skipValue: String = "4",
) {

}