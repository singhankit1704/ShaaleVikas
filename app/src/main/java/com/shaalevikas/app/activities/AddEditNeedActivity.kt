package com.shaalevikas.app.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.firebase.auth.FirebaseAuth
import com.shaalevikas.app.R
import com.shaalevikas.app.databinding.ActivityAddEditNeedBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import com.shaalevikas.app.utils.toast
import kotlinx.coroutines.launch

/**
 * Admin-only activity to add or edit a school need.
 * Supports image upload for before/after photos.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class AddEditNeedActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NEED = "extra_need"
        const val REQ_BEFORE_IMG = 101
        const val REQ_AFTER_IMG  = 102
    }

    private lateinit var binding: ActivityAddEditNeedBinding
    private var existingNeed: SchoolNeed? = null
    private var beforeImageUri: Uri? = null
    private var afterImageUri: Uri? = null
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditNeedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        existingNeed = intent.getParcelableExtra(EXTRA_NEED)
        val isEdit = existingNeed != null

        supportActionBar?.title = if (isEdit) "Edit Need" else "Add New Need"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupSpinners()
        if (isEdit) populateFields(existingNeed!!)
        setupImagePickers()
        setupSaveButton(isEdit)
    }

    private fun setupSpinners() {
        // Category spinner
        val categoryAdapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, SchoolNeed.CATEGORIES)
        binding.spinnerCategory.adapter = categoryAdapter

        // Priority spinner
        val priorityAdapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, SchoolNeed.PRIORITIES)
        binding.spinnerPriority.adapter = priorityAdapter

        // Status spinner
        val statusAdapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, SchoolNeed.STATUSES)
        binding.spinnerStatus.adapter = statusAdapter
    }

    private fun populateFields(need: SchoolNeed) {
        with(binding) {
            etTitle.setText(need.title)
            etDescription.setText(need.description)
            etSchoolName.setText(need.schoolName)
            etLocation.setText(need.location)
            etTargetAmount.setText(need.targetAmount.toString())
            etRaisedAmount.setText(need.raisedAmount.toString())

            spinnerCategory.setSelection(SchoolNeed.CATEGORIES.indexOf(need.category))
            spinnerPriority.setSelection(SchoolNeed.PRIORITIES.indexOf(need.priority))
            spinnerStatus.setSelection(SchoolNeed.STATUSES.indexOf(need.status))
        }
    }

    private fun setupImagePickers() {
        binding.btnPickBefore.setOnClickListener {
            ImagePicker.with(this)
                .cropSquare()
                .compress(512)
                .maxResultSize(1080, 1080)
                .start(REQ_BEFORE_IMG)
        }
        binding.btnPickAfter.setOnClickListener {
            ImagePicker.with(this)
                .cropSquare()
                .compress(512)
                .maxResultSize(1080, 1080)
                .start(REQ_AFTER_IMG)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && data != null) {
            val uri = data.data!!
            when (requestCode) {
                REQ_BEFORE_IMG -> {
                    beforeImageUri = uri
                    binding.ivBeforePreview.setImageURI(uri)
                    binding.ivBeforePreview.show()
                }
                REQ_AFTER_IMG -> {
                    afterImageUri = uri
                    binding.ivAfterPreview.setImageURI(uri)
                    binding.ivAfterPreview.show()
                }
            }
        }
    }

    private fun setupSaveButton(isEdit: Boolean) {
        binding.btnSave.setOnClickListener {
            val title      = binding.etTitle.text.toString().trim()
            val desc       = binding.etDescription.text.toString().trim()
            val school     = binding.etSchoolName.text.toString().trim()
            val location   = binding.etLocation.text.toString().trim()
            val target     = binding.etTargetAmount.text.toString().toDoubleOrNull() ?: 0.0
            val raised     = binding.etRaisedAmount.text.toString().toDoubleOrNull() ?: 0.0
            val category   = binding.spinnerCategory.selectedItem.toString()
            val priority   = binding.spinnerPriority.selectedItem.toString()
            val status     = binding.spinnerStatus.selectedItem.toString()

            if (title.isEmpty() || desc.isEmpty() || school.isEmpty()) {
                toast("Fill in all required fields"); return@setOnClickListener
            }

            binding.progressBar.show()
            binding.btnSave.isEnabled = false

            if (!FirebaseRepository.isCloudinaryReady()) {
                toast("Cloudinary not initialized. Check ShaaleVikasApp.kt")
                binding.progressBar.hide()
                binding.btnSave.isEnabled = true
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val beforeUrl = beforeImageUri?.let { uri ->
                    val result = uploadImageWithResult(uri, "before")
                    result.getOrElse { 
                        toast("Before image upload failed: ${it.message}")
                        binding.progressBar.hide()
                        binding.btnSave.isEnabled = true
                        return@launch 
                    }
                } ?: existingNeed?.beforeImageUrl ?: ""

                val afterUrl = afterImageUri?.let { uri ->
                    val result = uploadImageWithResult(uri, "after")
                    result.getOrElse { 
                        toast("After image upload failed: ${it.message}")
                        binding.progressBar.hide()
                        binding.btnSave.isEnabled = true
                        return@launch 
                    }
                } ?: existingNeed?.afterImageUrl ?: ""

                val need = SchoolNeed(
                    id           = existingNeed?.id ?: "",
                    title        = title,
                    description  = desc,
                    category     = category,
                    priority     = priority,
                    status       = status,
                    targetAmount = target,
                    raisedAmount = raised,
                    schoolName   = school,
                    location     = location,
                    beforeImageUrl = beforeUrl,
                    afterImageUrl  = afterUrl,
                    schoolId     = auth.currentUser?.uid ?: "",
                    createdAt    = existingNeed?.createdAt ?: System.currentTimeMillis(),
                    updatedAt    = System.currentTimeMillis(),
                    pledgeCount  = existingNeed?.pledgeCount ?: 0
                )

                val result = if (isEdit) FirebaseRepository.updateNeed(need)
                else FirebaseRepository.addNeed(need).map { Unit }

                result.fold(
                    onSuccess = { toast("Saved successfully!"); finish() },
                    onFailure = {
                        toast("Error: ${it.message}")
                        binding.progressBar.hide()
                        binding.btnSave.isEnabled = true
                    }
                )
            }
        }
    }

    private suspend fun uploadImageWithResult(uri: Uri, type: String): Result<String> {
        val bytes = contentResolver.openInputStream(uri)?.readBytes() 
            ?: return Result.failure(Exception("Could not read image bytes"))
        val path  = "needs/$type/${System.currentTimeMillis()}.jpg"
        return FirebaseRepository.uploadImage(path, bytes)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish(); return true
    }
}
