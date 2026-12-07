package vn.iotstar.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.model.PageDto;
import vn.iotstar.model.Response;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.StorageService;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryApiController {

	private final CategoryService categoryService;
	private final StorageService storageService;

	private ResponseEntity<Response> ok(String msg, Object body) {
		return ResponseEntity.ok(new Response(true, msg, body));
	}

	private Category find(Long id) {
		return categoryService.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category"));
	}

	@GetMapping
	public ResponseEntity<Response> getAll() {
		return ok("Thành công", categoryService.findAll());
	}

	/** Tìm kiếm + phân trang: /api/category/search?keyword=&page=0&size=5 */
	@GetMapping("/search")
	public ResponseEntity<Response> search(@RequestParam(value = "keyword", defaultValue = "") String keyword,
			@RequestParam(value = "page", defaultValue = "0") int page,
			@RequestParam(value = "size", defaultValue = "5") int size) {
		return ok("Thành công", PageDto.of(categoryService.search(keyword, page, size)));
	}

	@PostMapping("/getCategory")
	public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
		return ok("Thành công", find(id));
	}

	@PostMapping("/addCategory")
	public ResponseEntity<Response> addCategory(@RequestParam("categoryName") String categoryName,
			@RequestParam(value = "icon", required = false) MultipartFile icon) {
		if (categoryName == null || categoryName.isBlank()) {
			throw new IllegalArgumentException("Tên Category không được để trống");
		}
		if (categoryService.findByName(categoryName.trim()).isPresent()) {
			throw new IllegalArgumentException("Category đã tồn tại trong hệ thống");
		}
		Category c = new Category();
		c.setCategoryName(categoryName.trim());
		c.setIcon(storageService.store(icon));
		return ok("Thêm thành công", categoryService.save(c));
	}

	@PutMapping("/updateCategory")
	public ResponseEntity<Response> updateCategory(@RequestParam("categoryId") Long categoryId,
			@RequestParam("categoryName") String categoryName,
			@RequestParam(value = "icon", required = false) MultipartFile icon) {
		Category c = find(categoryId);
		if (categoryName == null || categoryName.isBlank()) {
			throw new IllegalArgumentException("Tên Category không được để trống");
		}
		if (icon != null && !icon.isEmpty()) {
			String newIcon = storageService.store(icon);
			storageService.delete(c.getIcon());
			c.setIcon(newIcon);
		}
		c.setCategoryName(categoryName.trim());
		return ok("Cập nhật thành công", categoryService.save(c));
	}

	@DeleteMapping("/deleteCategory")
	public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
		Category c = find(categoryId);
		categoryService.delete(c);
		storageService.delete(c.getIcon());
		return ok("Xóa thành công", c);
	}
}
