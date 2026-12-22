package com.example.drivenext.ui.lessor

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.drivenext.R
import com.example.drivenext.presentation.lessor.CarDraftViewModel
import com.example.drivenext.ui.main.MainActivity
import java.io.File
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.drivenext.presentation.lessor.AddCarSubmitState
import androidx.core.net.toUri

class AddCarPhotosFragment : Fragment() {

    private val draftViewModel: CarDraftViewModel by lazy {
        ViewModelProvider(requireActivity())[CarDraftViewModel::class.java]
    }

    private val currentPhotos = mutableListOf<Uri>()
    private val cameraQueue = ArrayDeque<Uri>()
    private var pendingCameraUri: Uri? = null

    private lateinit var btnNext: TextView
    private val slotViews = mutableListOf<PhotoSlotView>()

    private data class PhotoSlotView(
        val container: View,
        val ivPhoto: ImageView,
        val ivPlus: ImageView
    )

    private val pickMultipleImages =
        registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MAX_PHOTOS)) { uris ->
            if (uris.isNotEmpty()) {
                val remaining = MAX_PHOTOS - currentPhotos.size
                uris.take(remaining).forEach { currentPhotos.add(it) }
                saveDraftPhotos()
                updateSlots()
            }
        }

    private val takePhoto =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val uri = pendingCameraUri
            pendingCameraUri = null
            if (success && uri != null) {
                currentPhotos.add(uri)
                saveDraftPhotos()
                updateSlots()
                askNextCameraShot()
            } else {
                cameraQueue.clear()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_add_car_photos, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnNext = view.findViewById(R.id.btnNext)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val slotIds = listOf(R.id.slot0, R.id.slot1, R.id.slot2, R.id.slot3, R.id.slot4)
        slotIds.forEach { id ->
            val slot = view.findViewById<View>(id)
            val slotView = PhotoSlotView(
                container = slot,
                ivPhoto = slot.findViewById(R.id.ivPhoto),
                ivPlus = slot.findViewById(R.id.ivPlus)
            )
            slotView.container.setOnClickListener {
                if (currentPhotos.size >= MAX_PHOTOS) {
                    Toast.makeText(requireContext(), R.string.add_car_photos_max_toast, Toast.LENGTH_SHORT).show()
                } else {
                    showPhotoChooser()
                }
            }
            slotViews.add(slotView)
        }

        draftViewModel.draft.photoUris.forEach { uriStr ->
            if (currentPhotos.size < MAX_PHOTOS) currentPhotos.add(uriStr.toUri())
        }
        updateSlots()

        viewLifecycleOwner.lifecycleScope.launch {
            draftViewModel.submitState.collect { state ->
                when (state) {
                    AddCarSubmitState.Idle -> Unit
                    AddCarSubmitState.Submitting -> {
                        btnNext.isEnabled = false
                        btnNext.text = getString(R.string.submitting)
                    }
                    is AddCarSubmitState.Success -> {
                        draftViewModel.reset()
                        openSuccessScreen()
                    }
                    is AddCarSubmitState.Error -> {
                        btnNext.isEnabled = currentPhotos.isNotEmpty()
                        btnNext.text = getString(R.string.next)
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                        draftViewModel.resetSubmitState()
                    }
                }
            }
        }

        btnNext.setOnClickListener {
            if (currentPhotos.isEmpty()) return@setOnClickListener

            saveDraftPhotos()
            btnNext.isEnabled = false
            btnNext.text = getString(R.string.submitting)

            viewLifecycleOwner.lifecycleScope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    currentPhotos.mapNotNull { uri ->
                        try {
                            requireContext().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
                if (bytes.isEmpty()) {
                    btnNext.isEnabled = true
                    btnNext.text = getString(R.string.next)
                    Toast.makeText(requireContext(), R.string.error_load, Toast.LENGTH_SHORT).show()
                    return@launch
                }
                draftViewModel.submitCar(bytes)
            }
        }
    }

    private fun showPhotoChooser() {
        val remaining = MAX_PHOTOS - currentPhotos.size
        if (remaining <= 0) return

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.add_car_photos_add)
            .setItems(
                arrayOf(
                    getString(R.string.photo_source_gallery),
                    getString(R.string.photo_source_camera)
                )
            ) { _, which ->
                if (which == 0) {
                    pickMultipleImages.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    startCameraSequence(remaining)
                }
            }
            .show()
    }

    private fun startCameraSequence(remaining: Int) {
        cameraQueue.clear()
        repeat(remaining) {
            cameraQueue.addLast(createCameraUri())
        }
        launchNextCamera()
    }

    private fun launchNextCamera() {
        if (cameraQueue.isEmpty() || currentPhotos.size >= MAX_PHOTOS) {
            cameraQueue.clear()
            return
        }
        val uri = cameraQueue.removeFirst()
        pendingCameraUri = uri
        takePhoto.launch(uri)
    }

    private fun askNextCameraShot() {
        if (cameraQueue.isEmpty() || currentPhotos.size >= MAX_PHOTOS) {
            cameraQueue.clear()
            return
        }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.add_car_photos_next_title)
            .setMessage(R.string.add_car_photos_next_message)
            .setPositiveButton(R.string.add_car_photos_more) { _, _ ->
                launchNextCamera()
            }
            .setNegativeButton(R.string.add_car_photos_done) { _, _ ->
                cameraQueue.clear()
            }
            .setOnCancelListener { cameraQueue.clear() }
            .show()
    }

    private fun createCameraUri(): Uri {
        val dir = File(requireContext().cacheDir, "car_images")
        dir.mkdirs()
        val file = File(dir, "car_photo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
    }

    private fun saveDraftPhotos() {
        draftViewModel.setPhotos(currentPhotos.map { it.toString() })
    }

    private fun updateSlots() {
        slotViews.forEachIndexed { index, slot ->
            val uri = currentPhotos.getOrNull(index)
            if (uri != null) {
                slot.ivPlus.visibility = View.GONE
                slot.ivPhoto.visibility = View.VISIBLE
                slot.ivPhoto.load(uri) { crossfade(true) }
            } else {
                slot.ivPhoto.setImageDrawable(null)
                slot.ivPhoto.visibility = View.GONE
                slot.ivPlus.visibility = View.VISIBLE
            }
        }
        btnNext.isEnabled = currentPhotos.isNotEmpty()
    }

    private fun openSuccessScreen() {
        val fragment = AddCarSuccessFragment()
        val activity = requireActivity()
        if (activity is MainActivity) {
            activity.openSubScreenClearStack(fragment)
        } else {
            parentFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }
    }

    companion object {
        private const val MAX_PHOTOS = 5
    }
}