package vn.iotstar.controller.api;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.PageDto;
import vn.iotstar.model.Response;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.StorageService;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductApiController {

	private final ProductService productService;
	private final CategoryService categoryService;
	private final StorageService storageService;

	private ResponseEntity<Response> ok(String msg, Object body) {
		return ResponseEntity.ok(new Response(true, msg, body));
	}

	private Product find(Long id) {
		return productService.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
	}

	private void fill(Product p, String name, Double price, Double discount, Integer qty, String desc, Long categoryId,
			Integer status, MultipartFile image) {
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("Tên sản phẩm không được để trống");
		}
		if (price == null || price < 0) {
			throw new IllegalArgumentException("Giá không hợp lệ");
		}
		Category c = categoryService.findById(categoryId)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category"));
		p.setProductName(name.trim());
		p.setUnitPrice(price);
		p.setDiscount(discount == null ? 0 : discount);
		p.setQuantity(qty == null ? 0 : qty);
		p.setDescription(desc == null ? "" : desc);
		p.setStatus(status == null ? 1 : status);
		p.setCategory(c);
		if (image != null && !image.isEmpty()) {
			String newImage = storageService.store(image);
			storageService.delete(p.getImages());
			p.setImages(newImage);
		}
	}

	@GetMapping
	public ResponseEntity<Response> getAll() {
		return ok("Thành công", productService.findAll());
	}

	/** Tìm kiếm + phân trang: /api/product/search?keyword=&page=0&size=5 */
	@GetMapping("/search")
	public ResponseEntity<Response> search(@RequestParam(value = "keyword", defaultValue = "") String keyword,
			@RequestParam(value = "page", defaultValue = "0") int page,
			@RequestParam(value = "size", defaultValue = "5") int size) {
		return ok("Thành công", PageDto.of(productService.search(keyword, page, size)));
	}

	@PostMapping("/getProduct")
	public ResponseEntity<Response> getProduct(@RequestParam("id") Long id) {
		return ok("Thành công", find(id));
	}

	@PostMapping("/addProduct")
	public ResponseEntity<Response> addProduct(@RequestParam("productName") String productName,
			@RequestParam("unitPrice") Double unitPrice,
			@RequestParam(value = "discount", defaultValue = "0") Double discount,
			@RequestParam(value = "quantity", defaultValue = "0") Integer quantity,
			@RequestParam(value = "description", defaultValue = "") String description,
			@RequestParam("categoryId") Long categoryId,
			@RequestParam(value = "status", defaultValue = "1") Integer status,
			@RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
		if (productService.findByName(productName.trim()).isPresent()) {
			throw new IllegalArgumentException("Sản phẩm này đã tồn tại trong hệ thống");
		}
		Product p = new Product();
		fill(p, productName, unitPrice, discount, quantity, description, categoryId, status, imageFile);
		p.setCreateDate(LocalDateTime.now());
		return ok("Thêm thành công", productService.save(p));
	}

	@PutMapping("/updateProduct")
	public ResponseEntity<Response> updateProduct(@RequestParam("productId") Long productId,
			@RequestParam("productName") String productName, @RequestParam("unitPrice") Double unitPrice,
			@RequestParam(value = "discount", defaultValue = "0") Double discount,
			@RequestParam(value = "quantity", defaultValue = "0") Integer quantity,
			@RequestParam(value = "description", defaultValue = "") String description,
			@RequestParam("categoryId") Long categoryId,
			@RequestParam(value = "status", defaultValue = "1") Integer status,
			@RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
		Product p = find(productId);
		fill(p, productName, unitPrice, discount, quantity, description, categoryId, status, imageFile);
		return ok("Cập nhật thành công", productService.save(p));
	}

	@DeleteMapping("/deleteProduct")
	public ResponseEntity<Response> deleteProduct(@RequestParam("productId") Long productId) {
		Product p = find(productId);
		productService.delete(p);
		storageService.delete(p.getImages());
		return ok("Xóa thành công", p);
	}
}
