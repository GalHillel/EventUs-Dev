package com.example.eventus.ui.screens.EditProfile;

import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia;
import androidx.annotation.Nullable;

import com.example.eventus.R;
import com.example.eventus.data.Async;
import com.example.eventus.data.Database;
import com.example.eventus.data.Session;
import com.example.eventus.data.model.LoggedInUser;
import com.example.eventus.databinding.ActivityEditProfileBinding;
import com.example.eventus.ui.common.Avatars;
import com.example.eventus.ui.common.BaseActivity;
import com.example.eventus.ui.common.Fields;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends BaseActivity {
    private static final int PICTURE_SIZE = 512;
    private static final int JPEG_QUALITY = 88;

    private ActivityEditProfileBinding binding;
    @Nullable
    private byte[] newPicture;
    // The system photo picker. The app sees only the picture that the user picks and needs no permission.
    private final ActivityResultLauncher<PickVisualMediaRequest> picker =
            registerForActivityResult(new PickVisualMedia(), this::onPicked);

    @Override
    protected void create(@Nullable Bundle savedInstanceState) {
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        LoggedInUser user = Session.user();
        Avatars.show(binding.avatar, user.getName(), user.getProfile_pic());
        if (savedInstanceState == null) {
            binding.name.setText(user.getName());
            binding.bio.setText(user.getBio());
        }
        Fields.clearErrorsOnEdit(binding.nameLayout, binding.emailLayout, binding.oldPasswordLayout, binding.newPasswordLayout);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.picture.setOnClickListener(v -> picker.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(PickVisualMedia.ImageOnly.INSTANCE).build()));
        binding.saveButton.setOnClickListener(v -> save());
    }

    private void onPicked(@Nullable Uri uri) {
        if (uri == null) {
            return;
        }
        Async.run(this, () -> square(uri), bitmap -> {
            ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, jpeg);
            newPicture = jpeg.toByteArray();
            binding.avatar.setImageBitmap(bitmap);
        }, error -> toast(R.string.picture_failed));
    }

    /** The middle of the picture, scaled down, so the upload stays far below the limit of the server. */
    private Bitmap square(Uri uri) throws IOException {
        Bitmap source = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                ? ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), uri),
                        (decoder, info, src) -> decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE))
                : MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
        int side = Math.min(source.getWidth(), source.getHeight());
        Bitmap middle = Bitmap.createBitmap(source, (source.getWidth() - side) / 2, (source.getHeight() - side) / 2, side, side);
        return Bitmap.createScaledBitmap(middle, PICTURE_SIZE, PICTURE_SIZE, true);
    }

    private void save() {
        String name = Fields.text(binding.name);
        String bio = Fields.text(binding.bio);
        String email = Fields.text(binding.email);
        String oldPassword = binding.oldPassword.getText().toString();
        String newPassword = binding.newPassword.getText().toString();
        boolean changesPassword = !oldPassword.isEmpty() || !newPassword.isEmpty();
        boolean valid = Fields.check(binding.nameLayout, name.length() < 2 ? R.string.name_short : null)
                & Fields.check(binding.emailLayout, email.isEmpty() ? null : Fields.emailError(email))
                & Fields.check(binding.oldPasswordLayout, changesPassword && oldPassword.isEmpty() ? R.string.field_required : null)
                & Fields.check(binding.newPasswordLayout, changesPassword && newPassword.length() < 6 ? R.string.password_short : null);
        if (!valid) {
            return;
        }
        Map<String, String> changes = new HashMap<>();
        if (!name.equals(Session.user().getName())) {
            changes.put("name", name);
        }
        if (!bio.equals(Session.user().getBio())) {
            changes.put("bio", bio);
        }
        if (!email.isEmpty()) {
            changes.put("email", email);
        }
        if (changesPassword) {
            changes.put("oldPassword", oldPassword);
            changes.put("password", newPassword);
        }
        if (changes.isEmpty() && newPicture == null) {
            finish();
            return;
        }
        setBusy(true);
        byte[] picture = newPicture;
        Async.run(this, () -> {
            if (picture != null) {
                changes.put("profile_pic", Database.uploadProfilePic(picture));
            }
            return Database.editUser(changes);
        }, user -> finish(), error -> {
            setBusy(false);
            toast(error);
        });
    }

    private void setBusy(boolean busy) {
        binding.progress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE);
        binding.saveButton.setEnabled(!busy);
    }
}
