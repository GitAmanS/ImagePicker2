package com.aman.imagepicker2

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialog

class ImagePicker(private val activity: AppCompatActivity) {

    private var callback: ((Uri) -> Unit)? = null
    private lateinit var tempImageUri: Uri

    // --- Gallery picker ---
    private val galleryLauncher =
        activity.registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) callback?.invoke(uri)
        }

    // --- Camera ---
    private val cameraLauncher =
        activity.registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) callback?.invoke(tempImageUri)
        }

    // --- Permission for camera ---
    private val cameraPermissionLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) cameraLauncher.launch(tempImageUri)
        }

    // --- Permission for gallery ---
    private val storagePermissionLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                // open gallery now that permission is granted
                galleryLauncher.launch("image/*")
            }
        }

    fun showImagePickerDialog(imageUri: Uri, callback: (Uri) -> Unit) {
        this.callback = callback
        this.tempImageUri = imageUri

        val dialog = BottomSheetDialog(activity)
        val view = LayoutInflater.from(activity).inflate(R.layout.image_picker_bottom_sheet, null)

        val galleryOption = view.findViewById<LinearLayout>(R.id.galleryOption)
        val cameraOption = view.findViewById<LinearLayout>(R.id.cameraOption)
        val closeButton = view.findViewById<ImageView>(R.id.closeButton)

        galleryOption.setOnClickListener {
            dialog.dismiss()
            openGalleryWithPermission()
        }

        cameraOption.setOnClickListener {
            dialog.dismiss()
            openCameraWithPermission()
        }

        closeButton.setOnClickListener { dialog.dismiss() }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun openGalleryWithPermission() {
        val permission =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

        if (ContextCompat.checkSelfPermission(activity, permission)
            == PackageManager.PERMISSION_GRANTED
        ) {
            galleryLauncher.launch("image/*")
        } else {
            storagePermissionLauncher.launch(permission)
        }
    }

    private fun openCameraWithPermission() {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            cameraLauncher.launch(tempImageUri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
}
