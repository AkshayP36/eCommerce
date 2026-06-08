package com.akshay.product.controllers.product;

import com.akshay.product.dtos.*;
import com.akshay.product.dtos.product.ProductCreateRequestDTO;
import com.akshay.product.dtos.product.ProductResponseDTO;
import com.akshay.product.dtos.product.ProductUpdateRequestDTO;
import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.exceptions.ProductExceptions;
import com.akshay.product.services.product.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/ecommerce/product")
public class ProductController_DB {

    @Qualifier("productServiceViaDB")
    @Autowired
    private ProductService productService;

//    @GetMapping("/{id}")
//    public ResponseEntity<Product> getAProduct(@PathVariable("id") Long id) throws ProductExceptions {
//        Product product = productService.getAProduct(id);
//        if(product == null) {
//            throw new ProductExceptions("Product with id not found: " + id);
//        }
//        ResponseEntity<Product> response = new ResponseEntity<>(product, HttpStatus.OK);
//        return response;
//    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> getAProduct(@PathVariable("id") Long id) throws ProductExceptions {
        ProductResponseDTO product = productService.getAProduct(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(product, "PRODUCT FOUND", 200));
    }

    //pageSize, pageNumber, fieldName, sort order
    //Page Number starts with index 0
    @GetMapping("/")
    public ResponseEntity<ApiResponse<Page<ProductResponseDTO>>> getAllProducts(@RequestParam("pageSize") int pageSize, @RequestParam("pageNumber") int pageNumber,
                                                                                @RequestParam("fieldName") String fieldName, @RequestParam("sortDir") String sortDir) throws ProductExceptions {
        //Page number validations
        if(pageNumber<0) pageNumber = 0;
        if(pageSize<0 || pageSize>50 ) pageSize = 10;
        List<String> allowedFieldName = List.of("id", "title", "price", "description");
        if(!allowedFieldName.contains(fieldName)){
            fieldName = "price";
        }
        if(sortDir.isBlank() || sortDir.equalsIgnoreCase("asc")){
            sortDir = "asc";
        }else{
            sortDir = "desc";
        }

        Page<ProductResponseDTO> products = productService.getAllProducts(pageNumber, pageSize, fieldName, sortDir);
        if(products == null || products.getSize()==0) {
            throw new ProductExceptions("Products not found");
        }

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(products, "PRODUCTS FOUND", 200));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<ProductResponseDTO>>> getProductsByCategoryId(@PathVariable("categoryId") Long categoryId) throws ProductExceptions, CategoryExcaptions {
        List<ProductResponseDTO> products = productService.getProductsByCategoryId(categoryId);

        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(products, "PRODUCTS FOUND", 200));
    }

//    @GetMapping("/category/projections/{categoryId}")
//    public ResponseEntity<List<ProductProjection>> getProductsByCategoryIdUsingProjections(@PathVariable("categoryId") Long categoryId) throws ProductExceptions, CategoryExcaptions {
//        List<ProductProjection> products = productService.getProductsByCategoryIdUsingProjections(categoryId);
//        ResponseEntity<List<ProductProjection>> response = new ResponseEntity<>(products, HttpStatus.OK);
//        return response;
//    }

//    @PostMapping("/")
//    public ResponseEntity<Product> createAProduct(@RequestBody Product product) throws ProductExceptions, CategoryExcaptions {
//        if(product.getTitle() == null || product.getCategory() == null || product.getPrice() == null)
//            throw new ProductExceptions("Mandatory fields missing - Title, Category, Price");
//
//        if (product.getPrice() < 5.0 || BigDecimal.valueOf(product.getPrice()).scale()>2) {
//            throw new ProductExceptions("Price must be >= 5 & Price must have at most 2 decimal places");
//        }
//
//        Product createdProduct = productService.createAProduct(product.getTitle(), product.getPrice(), product.getImageUrl(),
//                product.getCategory().getTitle(), product.getDescription());
//        ResponseEntity<Product> response = new ResponseEntity<>(createdProduct, HttpStatus.CREATED) ;
//        return response;
//    }
    @PostMapping("/")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> createAProduct(@Valid @RequestBody ProductCreateRequestDTO request) throws ProductExceptions, CategoryExcaptions {

        ProductResponseDTO response = productService.createAProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(response, "Product created", 201));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> updateAProduct(@PathVariable("id") Long id, @RequestBody ProductUpdateRequestDTO product) throws ProductExceptions, CategoryExcaptions {
        if(id==null) throw new ProductExceptions("Invalid id");

        ProductResponseDTO response = productService.updateAProduct(id, product);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(response, "PRODUCT UPDATED", 200));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deleteAProduct(@PathVariable("id") Long id) throws ProductExceptions {
        productService.deleteAProduct(id);
        return ResponseEntity.noContent().build();
    }

//    @ExceptionHandler(ProductExceptions.class)
//    public ResponseEntity<ErrorDTO> productNotFoundErrorHandler(Exception e){
//        ErrorDTO errorDTO = new ErrorDTO();
//        errorDTO.setMessage(e.getMessage());
//        ResponseEntity<ErrorDTO> response = new ResponseEntity<>(errorDTO, HttpStatus.NOT_FOUND);
//        return response;
//    }
}
