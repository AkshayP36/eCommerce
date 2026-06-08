package com.akshay.product.controllers.product;

import com.akshay.product.dtos.errors.ErrorDTO;
import com.akshay.product.dtos.product.ProductResponseDTO;
import com.akshay.product.dtos.product.ProductUpdateRequestDTO;
import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.exceptions.ProductExceptions;
import com.akshay.product.model.product.Product;
import com.akshay.product.services.product.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController_FakeStore {

    @Autowired
    @Qualifier("productServiceViaFakeStore")
    private ProductService productService;

    @GetMapping("/{id}")
    public ResponseEntity<Product> getAProduct(@PathVariable("id") Long id) throws ProductExceptions {
        ProductResponseDTO product = productService.getAProduct(id);
        return null;
    }

    @PostMapping("/")
    public ProductResponseDTO createAProduct(@RequestBody Product newProduct) throws CategoryExcaptions , ProductExceptions{
        ProductResponseDTO product = productService.createAProduct(newProduct.getTitle(), newProduct.getPrice(),
                newProduct.getImageUrl(), newProduct.getCategory().getTitle(), newProduct.getDescription());
        return product;
    }

    @GetMapping("/")
    public List<Product> getAllProducts(){

//        List<Product> productList = productService.getAllProducts(2,1,"title");
//        return productList;
        return null;
    }

    @DeleteMapping("/{id}")
    public void deleteAProduct(@PathVariable Long id) throws ProductExceptions {
        productService.deleteAProduct(id);
    }

    @PutMapping("/{id}")
    public ProductResponseDTO updateAProduct(@PathVariable("id") Long id, @RequestBody ProductUpdateRequestDTO product) throws ProductExceptions, CategoryExcaptions {
        ProductResponseDTO updatedProduct =  productService.updateAProduct(id, product);
        return updatedProduct;
    }

    @ExceptionHandler(ProductExceptions.class)
    public ResponseEntity<ErrorDTO> productNotFoundExceptionHandler(Exception e){
        ErrorDTO errorDTO = new ErrorDTO();
        errorDTO.setMessage(e.getMessage());

        ResponseEntity<ErrorDTO> response = new ResponseEntity<>(errorDTO, HttpStatus.OK);
        return response;
    }
}
