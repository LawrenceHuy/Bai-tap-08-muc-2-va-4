# Mục 2 - CRUD API Category (Spring Boot 3.3.5, Java 17, SQL Server)

Chạy: tạo database `shop_api`, sửa `application.properties`, chạy `ShopApiGraphqlApplication` (port 8082).

| Method | URL | Tham số |
|---|---|---|
| GET | /api/category | |
| GET | /api/category/search | keyword, page, size |
| POST | /api/category/getCategory | id |
| POST | /api/category/addCategory | categoryName, icon (file, tùy chọn) |
| PUT | /api/category/updateCategory | categoryId, categoryName, icon (tùy chọn) |
| DELETE | /api/category/deleteCategory | categoryId |

Test bằng Postman (form-data) hoặc Swagger: http://localhost:8082/swagger-ui.html
