package com.tabletennis.portal.user.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class AvatarStorageService {

	@Value("${app.avatars.dir:/app-data/avatars}")
	private String avatarsDir;

	/**
	 * Saves the provided avatar file for a user.
	 * @param file the multipart file representing the avatar to be saved
	 * @param userId the ID of the user to whom the avatar belongs
	 * @return the filename of the saved avatar
	 * @throws IllegalArgumentException if the file is empty, the avatar path is invalid, or the file fails validation checks
	 * @throws RuntimeException if an error occurs while creating the avatars directory or saving the file
	 */
	public String saveAvatar(MultipartFile file, Long userId) {
		if (file.isEmpty()) {
			throw new IllegalArgumentException("File is empty");
		}

		validateAvatarFile(file);

		String originalFilename = file.getOriginalFilename();
		String ext = getExtension(originalFilename, file.getContentType());

		String filename = userId + "-" + UUID.randomUUID() + ext;
		Path dir = Path.of(avatarsDir);

		if (!Files.exists(dir)) {
			try {
				Files.createDirectories(dir);
			} catch (IOException e) {
				throw new RuntimeException("Cannot create avatars directory", e);
			}
		}

		Path target = dir.resolve(filename).normalize();

		if (!target.startsWith(dir.normalize())) {
			throw new IllegalArgumentException("Invalid avatar path");
		}

		try {
			file.transferTo(target);
		} catch (IOException e) {
			throw new RuntimeException("Failed to save avatar file", e);
		}

		return filename;
	}

	/**
	 * Validates the provided avatar file to ensure it meets the required criteria.
	 * @param file the multipart file representing the avatar to be validated
	 * @throws IllegalArgumentException if the file size exceeds the limit, it is not an image, or it does not contain a valid image header
	 */
	private void validateAvatarFile(MultipartFile file) {
		long maxSize = 5 * 1024 * 1024;
		if (file.getSize() > maxSize) {
			throw new IllegalArgumentException("File too large (max 5MB)");
		}

		String ct = file.getContentType();
		if (ct == null || !ct.startsWith("image/")) {
			throw new IllegalArgumentException("Only image files are allowed");
		}

		try (var inputStream = file.getInputStream()) {
			byte[] header = new byte[12];
			int bytesRead = inputStream.read(header);
			if (bytesRead < 12 || !isValidImageSignature(header)) {
				throw new IllegalArgumentException("The uploaded file does not contain a valid image header");
			}
		} catch (IOException e) {
			throw new IllegalArgumentException("Failed to read image file", e);
		}
	}

	/**
	 * Validates whether the provided image header contains a supported image file signature.
	 * @param header the byte array containing the image file header, typically the first 12 bytes of the file
	 * @return {@code true} if the header contains a valid signature for a supported image format; {@code false} otherwise
	 */
	private boolean isValidImageSignature(byte[] header) {
		if (header.length < 12) {
			return false;
		}

		if ((header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
			return true;
		}

		if ((header[0] & 0xFF) == 0x89
				&& header[1] == 0x50
				&& header[2] == 0x4E
				&& header[3] == 0x47
				&& header[4] == 0x0D
				&& header[5] == 0x0A
				&& header[6] == 0x1A
				&& header[7] == 0x0A) {
			return true;
		}

		if (header[0] == 0x47 && header[1] == 0x49 && header[2] == 0x46 && header[3] == 0x38) {
			return true;
		}

		return header[0] == 0x52
				&& header[1] == 0x49
				&& header[2] == 0x46
				&& header[3] == 0x46
				&& header[8] == 0x57
				&& header[9] == 0x45
				&& header[10] == 0x42
				&& header[11] == 0x50;
	}

	/**
	 * Determines the file extension for a given file based on its original filename or content type.
	 * @param originalFilename the original name of the file, which may include its extension
	 * @param contentType the MIME type of the file, such as "image/png" or "image/jpeg"
	 * @return the inferred file extension starting with a dot, or ".jpg" as the default if neither the filename nor the content type provides a valid extension
	 */
	private String getExtension(String originalFilename, String contentType) {
		if (originalFilename != null && originalFilename.contains(".")) {
			String ext = originalFilename.substring(originalFilename.lastIndexOf('.'));
			if (ext.matches("\\.(jpg|jpeg|png|webp|gif)")) {
				return ext.toLowerCase();
			}
		}

		if (contentType != null) {
			return switch (contentType) {
				case "image/png" -> ".png";
				case "image/webp" -> ".webp";
				case "image/gif" -> ".gif";
				default -> ".jpg";
			};
		}

		return ".jpg";
	}

	/**
	 * Deletes the specified previous avatar file if it is no longer used and exists within the configured avatar directory.
	 * @param previousAvatar the filename of the previous avatar to be deleted; ignored if null, blank, or the same as the current avatar
	 * @param currentAvatar the filename of the current avatar in use; used to ensure the previous avatar is not the same as the current avatar
	 */
	public void deleteAvatar(String previousAvatar, String currentAvatar) {
		if (previousAvatar == null || previousAvatar.isBlank() || previousAvatar.equals(currentAvatar)) {
			return;
		}

		Path base = Path.of(avatarsDir).toAbsolutePath().normalize();

		Path avatarPath = base.resolve(previousAvatar).normalize();

		if (!avatarPath.startsWith(base)) {
			log.warn("Refusing to delete avatar outside avatar directory: {}", previousAvatar);
			return;
		}

		try {
			Files.deleteIfExists(avatarPath);
		} catch (IOException exception) {
			log.warn("Unable to delete previous avatar: {}", previousAvatar, exception);
		}
	}
}
