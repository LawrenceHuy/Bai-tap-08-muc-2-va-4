package vn.iotstar.model;

import java.util.List;

import org.springframework.data.domain.Page;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Kết quả phân trang dùng chung cho REST và GraphQL. */
@Getter
@AllArgsConstructor
public class PageDto<T> {
	private List<T> content;
	private int page;
	private int size;
	private int totalPages;
	private long totalElements;

	public static <T> PageDto<T> of(Page<T> p) {
		return new PageDto<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalPages(), p.getTotalElements());
	}
}
