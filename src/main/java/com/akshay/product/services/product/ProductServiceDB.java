package com.akshay.product.services.product;

import com.akshay.product.constants.CacheTypes;
import com.akshay.product.dtos.product.ProductCreateRequestDTO;
import com.akshay.product.dtos.product.ProductResponseDTO;
import com.akshay.product.dtos.product.ProductUpdateRequestDTO;
import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.exceptions.ProductExceptions;
import com.akshay.product.mapper.ProductMapper;
import com.akshay.product.model.category.Category;
import com.akshay.product.model.product.Product;
import com.akshay.product.repositories.category.CategoryRepository;
import com.akshay.product.repositories.products.ProductRepository;
import com.akshay.product.repositories.projections.ProductProjection;
import com.akshay.product.services.cache.CacheService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static com.akshay.product.constants.CacheConstants.*;
import static com.akshay.product.mapper.ProductMapper.mapToResponse;

@Service("productServiceViaDB")
public class ProductServiceDB implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CacheService cacheService;

    public ProductServiceDB(ProductRepository productRepository, CategoryRepository categoryRepository, CacheService cacheService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.cacheService = cacheService;
    }

    @Override
    public ProductResponseDTO getAProduct(Long id) throws ProductExceptions {
        String key = PRODUCT_KEY_PREFIX + id;
        //storing cache permanently
//        Product redisProduct = (Product) redisTemplate.opsForHash().get("PRODUCT", key);
        //updating caching Time to Leave - TTL. So it's like after certain time, data will get delete permanently
//        Product redisProduct = (Product) productRedisTemplate.opsForValue().get(PRODUCT_KEY_PREFIX + id);

        ProductResponseDTO cachedProduct = cacheService.get(key, ProductResponseDTO.class, CacheTypes.PRODUCT.name());
//        if(redisProduct!=null){
//            //cache hit
//            return redisProduct;
//        }
        if (cachedProduct != null) {
            //Cache Hit
            return cachedProduct;
        }

        //Else add into cache

//        Optional<Product> product = productRepository.findById(id);
//        if(product.isEmpty()){
//            throw new ProductExceptions("Product with give id not found - "+id);
//        }
//        Product product = productRepository.findById(id)
//                .orElseThrow(() -> new ProductExceptions("Product not found - " + id));


        //Set Cache hardcoded values
//        redisTemplate.opsForHash().put("PRODUCT", "PRODUCT_"+id, product.get());

        //Set timeout value for cache. Once 10mins passed, the cache will be deleted and will get refreshed once its called
//        productRedisTemplate.opsForValue().set(PRODUCT_KEY_PREFIX + id , product.get(), Duration.ofMinutes(10));

//        ProductResponse productResponse = mapToResponse(product);
//        cacheService.set(key, productResponse, PRODUCT_TTL);
//        return productResponse;


        //TOpic - Cache Stempede

        String lockKey = "LOCK::PRODUCT::" + id;

        // Step 2: Try acquiring lock
        Boolean lockAcquired = cacheService.acquireLock(lockKey, Duration.ofSeconds(10));

        if (lockAcquired) {

            try {
                System.out.println("LOCK ACQUIRED → fetching from DB");

                Product product = productRepository.findById(id)
                        .orElseThrow(() ->
                                new ProductExceptions("Product not found - " + id));

                ProductResponseDTO productResponseDTO = mapToResponse(product);

                // rebuild cache
                cacheService.set(key, productResponseDTO, PRODUCT_TTL);

                return productResponseDTO;

            } finally {
                // always release lock
                cacheService.releaseLock(lockKey);
                System.out.println("LOCK RELEASED");
            }

        } else {

            // Step 3: Another request is rebuilding cache
            System.out.println("LOCK NOT ACQUIRED → waiting...");

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // retry cache
            ProductResponseDTO retryCache =
                    cacheService.get(key, ProductResponseDTO.class, CacheTypes.PRODUCT.name());

            if (retryCache != null) {
                System.out.println("CACHE HIT AFTER WAIT");
                return retryCache;
            }

            // fallback if still null
            throw new ProductExceptions("Please retry. Cache is rebuilding.");
        }
    }

    @Override
    public Page<ProductResponseDTO> getAllProducts(int pageNumber, int pageSize, String fieldName, String sortDir) {

        String key = String.format(PRODUCT_KEY_PREFIX + "%d::%d::%s::%s", pageNumber, pageSize, fieldName, sortDir);
        List<ProductResponseDTO> cachedProductList = cacheService.get(key, List.class, CacheTypes.PRODUCT.name());
        if (cachedProductList != null) {
            //Cache Hit
//            return new PageImpl<>(cachedProductList); // this line only returns product details but losses pagination details. hence below line
            return new PageImpl<>(cachedProductList, PageRequest.of(pageNumber, pageSize), cachedProductList.size());
        }

        //Else Cache miss and search in DB
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(fieldName).descending()
                : Sort.by(fieldName).ascending();

        Page<Product> products = productRepository.findAll(PageRequest.of(pageNumber, pageSize, sort));

//        Page<Product> products = productRepository.findAll(PageRequest.of(pageNumber, pageSize, Sort.by(fieldName).ascending()));
        Page<ProductResponseDTO> productResponses = products.map(ProductMapper::mapToResponse);
        cacheService.set(key, productResponses.getContent(), PRODUCT_TTL);
        return productResponses;
    }

    @Override
    public ProductResponseDTO createAProduct(String title, BigDecimal price, String imageUrl, String category, String description) throws CategoryExcaptions, ProductExceptions {
        Optional<Category> availableCategory = categoryRepository.findByTitle(category);
        if (availableCategory.isEmpty()) {
            throw new CategoryExcaptions("Provide valid category");
        }
        Optional<Product> availableProduct = productRepository.findByTitle(title);
        if (availableProduct.isPresent()) {
            throw new ProductExceptions("Product already exists. Unique Product title required!");
        }
        Product product = new Product();
        product.setTitle(title);
        product.setDescription(description);
//        product.setCreatedAt(Instant.now());
        product.setImageUrl(imageUrl);
        product.setPrice(price);
        product.setCategory(availableCategory.get());

        Product newlyCreatedProduct = productRepository.save(product);

        ProductResponseDTO productResponseDTO = mapToResponse(newlyCreatedProduct);

        cacheService.deleteByPattern(PRODUCT_KEY_PREFIX + "*");
        String key = PRODUCT_KEY_PREFIX + newlyCreatedProduct.getId();
        cacheService.set(key, productResponseDTO, PRODUCT_TTL);
        return productResponseDTO;
    }

    @Override
    public void deleteAProduct(Long id) throws ProductExceptions {
        Product product = productRepository.findById(id).orElseThrow(() ->
                new ProductExceptions("Product not found")
        );
        productRepository.delete(product);

        //cache invalidaiton and then building
        String key = PRODUCT_KEY_PREFIX + id;
        cacheService.delete(key);
        cacheService.deleteByPattern(PRODUCT_KEY_PREFIX + "*");
    }

    @Override
    public ProductResponseDTO updateAProduct(Long id, ProductUpdateRequestDTO request) throws ProductExceptions, CategoryExcaptions {
        //Check of product exists
        Product existingProduct = productRepository.findById(id).orElseThrow(() ->
                new ProductExceptions("Product Not found!"));

        if (!existingProduct.getVersion().equals(request.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(Product.class, id);
        }
        //Check if New Category mentioned exists
        Category existingCategory = categoryRepository.findByTitle(request.getCategory()).orElseThrow(() ->
                new CategoryExcaptions("Category doen't exists"));

        existingProduct.setTitle(request.getTitle());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setImageUrl(request.getImageUrl());
        existingProduct.setCategory(existingCategory);

        Product updatedProduct = productRepository.save(existingProduct);
        //Delete Cache - Cache invalidation concept
//        redisTemplate.delete(PRODUCT_KEY_PREFIX+id);
        //Or instead of deleting, we can directly update the value in Cache
//        productRedisTemplate.opsForValue().set(PRODUCT_KEY_PREFIX + id, updatedProduct);
        ProductResponseDTO productResponseDTO = mapToResponse(updatedProduct);

        //Cache Invalidation for updated product, then building new
        cacheService.delete("PRODUCT::" + id);
        cacheService.deleteByPattern("PRODUCT_PAGE::*");
        cacheService.deleteByPattern("CATEGORY_PRODUCTS::*");
        String key = PRODUCT_KEY_PREFIX + id;
        cacheService.set(key, productResponseDTO, PRODUCT_TTL);
        return productResponseDTO;
    }

    @Override
    public List<ProductResponseDTO> getProductsByCategoryId(Long categoryId) throws CategoryExcaptions, ProductExceptions {
        //Cache key
        String key = "CATEGORY::" + categoryId;

        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new CategoryExcaptions("Category not found"));

        List<ProductResponseDTO> cachedResponses = cacheService.get(key, List.class, CacheTypes.CATEGORY.name());
        if (cachedResponses != null && !cachedResponses.isEmpty()) {
            //cache hit
            return cachedResponses;
        }

        //else cache missed

        List<Product> productList = productRepository.getProductByCategoryIdNativeQueries(categoryId);
        if (productList == null || productList.isEmpty()) {
            throw new ProductExceptions("No products found for this Category");
        }
        //Cache invalidation
        cacheService.deleteByPattern(PRODUCT_KEY_PREFIX + "CATEGORY::*");
        List<ProductResponseDTO> productResponsDTOS = productList.stream().map(ProductMapper::mapToResponse).toList();

        cacheService.set(key, productResponsDTOS, PRODUCT_TTL);
        return productResponsDTOS;
    }

    @Override
    public List<ProductProjection> getProductsByCategoryIdUsingProjections(Long categoryId) throws CategoryExcaptions, ProductExceptions {
        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new CategoryExcaptions("Category not found"));

        List<ProductProjection> productProjectionList = productRepository.getProductByCategoryIdProjections(categoryId);
        if (productProjectionList == null || productProjectionList.isEmpty()) {
            throw new ProductExceptions("No products found for this Category");
        }
        return productProjectionList;
    }

    @Override
    public ProductResponseDTO createAProduct(ProductCreateRequestDTO request) throws CategoryExcaptions, ProductExceptions {

        Category category = categoryRepository.findByTitle(request.getCategoryTitle())
                .orElseThrow(() -> new CategoryExcaptions("Category not found"));

        // idempotency key
        String idempotencyKey = IDEMPOTENCY_KEY_PREFIX + request.getIdempotencyKey();

        // lock key
        String lockKey = "LOCK::" + idempotencyKey;

        // Step 1: Check if request already processed
        ProductResponseDTO cachedResponse = cacheService.get(idempotencyKey, ProductResponseDTO.class, CacheTypes.PRODUCT.name());

        if (cachedResponse != null) {
            System.out.println("Duplicate request detected");
            return cachedResponse;
        }

        // Step 2: Acquire lock
        Boolean lockAcquired = cacheService.acquireLock(lockKey, Duration.ofSeconds(10));

        if (lockAcquired) {

            try {
                Product product = new Product();
                product.setTitle(request.getTitle());
                product.setImageUrl(request.getImageUrl());
                product.setPrice(request.getPrice());
                product.setStockQuantity(request.getStockQuantity());
                product.setDescription(request.getDescription());
                product.setCategory(category);

                Product saved = productRepository.save(product);

                ProductResponseDTO productResponseDTO = mapToResponse(saved);

                // store idempotency result
                cacheService.set(idempotencyKey, productResponseDTO, IDEMPOTENCY_TTL);

                // normal product cache
                String productKey = PRODUCT_KEY_PREFIX + saved.getId();

                cacheService.set(productKey, productResponseDTO, PRODUCT_TTL);

                return productResponseDTO;

            } finally {
                cacheService.releaseLock(lockKey);
            }

        } else {

            // another request is already processing same request
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            ProductResponseDTO retryResponse = cacheService.get(idempotencyKey, ProductResponseDTO.class, CacheTypes.PRODUCT.name());

            if (retryResponse != null) {
                return retryResponse;
            }

            throw new ProductExceptions("Duplicate request is being processed. Retry later.");
        }
    }
}
