package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;

@Service
@RequiredArgsConstructor
public class CategoryService {

	private final CategoryRepository repo;

	public List<Category> findAll() {
		return repo.findAll(Sort.by("categoryId"));
	}

	public Optional<Category> findById(Long id) {
		return repo.findById(id);
	}

	public Optional<Category> findByName(String name) {
		return repo.findByCategoryName(name);
	}

	public Page<Category> search(String keyword, Integer page, Integer size) {
		int p = page == null || page < 0 ? 0 : page;
		int s = size == null || size < 1 ? 5 : Math.min(size, 100);
		return repo.findByCategoryNameContaining(keyword == null ? "" : keyword.trim(),
				PageRequest.of(p, s, Sort.by("categoryId").descending()));
	}

	public Category save(Category c) {
		return repo.save(c);
	}

	public void delete(Category c) {
		repo.delete(c);
	}
}
