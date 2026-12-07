package vn.iotstar.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.config.StorageProperties;

@Service
public class StorageService {

	private final Path root;

	public StorageService(StorageProperties properties) {
		this.root = Paths.get(properties.getLocation()).toAbsolutePath().normalize();
		try {
			Files.createDirectories(root);
		} catch (IOException e) {
			throw new UncheckedIOException("Không tạo được thư mục upload", e);
		}
	}

	public Path getRoot() {
		return root;
	}

	/** Lưu file ảnh, trả về tên file mới (null nếu không có file). */
	public String store(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return null;
		}
		String type = file.getContentType();
		if (type == null || !type.startsWith("image/")) {
			throw new IllegalArgumentException("Chỉ cho phép upload file ảnh");
		}
		String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
		String name = UUID.randomUUID() + (ext != null ? "." + ext : "");
		try (InputStream in = file.getInputStream()) {
			Files.copy(in, root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new IllegalStateException("Lưu file thất bại", e);
		}
		return name;
	}

	public void delete(String filename) {
		if (filename == null || filename.isBlank()) {
			return;
		}
		try {
			Path target = root.resolve(filename).normalize();
			if (target.startsWith(root)) {
				Files.deleteIfExists(target);
			}
		} catch (IOException ignored) {
			// bỏ qua lỗi xóa file
		}
	}
}
