package vn.iotstar.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import vn.iotstar.model.Response;

@RestControllerAdvice(basePackages = "vn.iotstar.controller.api")
public class ApiExceptionHandler {

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Response> handle(Exception e) {
		return ResponseEntity.badRequest().body(new Response(false, e.getMessage(), null));
	}
}
