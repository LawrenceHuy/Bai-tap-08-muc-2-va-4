package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.ProductRepository;

@Service
@RequiredArgsConstructor
public class ProductService {

	private final ProductRepository repo;

	public List<Product> findAll() {
		return repo.findAll(Sort.by("productId"));
	}

	/** Tất cả sản phẩm, giá từ thấp đến cao (trang home). */
	public List<Product> findAllByPriceAsc() {
		return repo.findAll(Sort.by("unitPrice").ascending());
	}

	/** Sản phẩm của 1 category, giá từ thấp đến cao (trang home). */
	public List<Product> findByCategory(Long categoryId) {
		return repo.findByCategory_CategoryId(categoryId, Sort.by("unitPrice").ascending());
	}

	public Optional<Product> findById(Long id) {
		return repo.findById(id);
	}

	public Optional<Product> findByName(String name) {
		return repo.findByProductName(name);
	}

	public Page<Product> search(String keyword, Integer page, Integer size) {
		int p = page == null || page < 0 ? 0 : page;
		int s = size == null || size < 1 ? 5 : Math.min(size, 100);
		return repo.findByProductNameContaining(keyword == null ? "" : keyword.trim(),
				PageRequest.of(p, s, Sort.by("productId").descending()));
	}

	public Product save(Product p) {
		return repo.save(p);
	}

	public void delete(Product p) {
		repo.delete(p);
	}
}
