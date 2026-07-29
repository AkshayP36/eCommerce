package com.akshay.product.services.category;

import com.akshay.product.constants.CacheTypes;
import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.model.category.Category;
import com.akshay.product.repositories.category.CategoryRepository;
import com.akshay.product.repositories.products.ProductRepository;
import com.akshay.product.services.cache.CacheService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

import static com.akshay.product.constants.CacheConstants.CATEGORY_KEY_PREFIX;
import static com.akshay.product.constants.CacheConstants.CATEGORY_TTL;

@Service("categoryServiceDB")
public class CategoryServiceDB implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CacheService cacheService;

    public CategoryServiceDB(CategoryRepository categoryRepository, ProductRepository productRepository, CacheService cacheService) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.cacheService = cacheService;
    }

    @Override
    public Category getACategory(Long id) throws CategoryExcaptions {
        //Implementing Redis to Category using TTL
        String key = "CATEGORY_" + id;
//        Category redisCategory = (Category) redisTemplate.opsForValue().get(key);
        Category cachedCategory = cacheService.get(key, Category.class, CacheTypes.CATEGORY.name());

//        if(redisCategory!=null){
//            //Cache hit
//            return redisCategory;
//        }
        if (cachedCategory != null) {
            //Cache Hit
            return cachedCategory;
        }

        //Else Cache Missed and get data from DB
//        Optional<Category> category = categoryRepository.findById(id);
//        if(category.isEmpty()){
//            throw new CategoryExcaptions("Category with id = " + id + " + not found");
//        }
        Category category = categoryRepository.findById(id).orElseThrow(() -> new CategoryExcaptions("Category with Id - " + id + " not found"));
//        redisTemplate.opsForValue().set(key, category, Duration.ofMinutes(10));
        cacheService.set(key, category, CATEGORY_TTL);
        return category;
    }

    @Override
    public Category getACategory(String catagoryTitle) throws CategoryExcaptions {
//        Optional<Category> category = categoryRepository.findByTitle(catagoryTitle);
//        if(category.isEmpty()){
//            throw new CategoryExcaptions("Category with title not found = "+catagoryTitle);
//        }
        Category category = categoryRepository.findByTitle(catagoryTitle).orElseThrow(() -> new CategoryExcaptions("Category not found"));
        String key = "CATEGORY_" + catagoryTitle;
        cacheService.set(key, category, CATEGORY_TTL);
        return category;
    }

    @Override
    public List<Category> getAllCatagories() throws CategoryExcaptions {
        List<Category> categories = categoryRepository.findAll();
        if (categories.isEmpty()) {
            throw new CategoryExcaptions("No Category available now");
        }
        // To implement Cache service here


        return categories;
    }

    @Override
    public Category createACategory(String title) throws CategoryExcaptions {
        //Add a validation if a category already exists, dont create a duplicate one
//        Optional<Category> category = categoryRepository.findByTitle(title);
//        if (category.isPresent()) {
//            return category.get();
//        }

        String key = CATEGORY_KEY_PREFIX + title;
        Category cachedCategory = cacheService.get(key, Category.class, CacheTypes.CATEGORY.name());
        if(cachedCategory!=null){
            //Cache Hit
            return cachedCategory;
        }
        //Else create a new Category
        Category newCategory = new Category();
        //create a new catagory as it doesn't exist at all in existing database
        newCategory.setTitle(title);
        newCategory.setCreatedAt(Instant.now());
        newCategory.setDeleted(false);
        Category p = categoryRepository.save(newCategory);

        cacheService.set(key, p, CATEGORY_TTL);
        return p;

    }

    @Override
    public Category updateACategory(Category category) {
        Category updatedCategory = categoryRepository.save(category);
        return updatedCategory;
    }

    @Override
    public boolean deleteACategory(Long id) throws CategoryExcaptions {
        // To check first if Category exist to delete
        Category category = getACategory(id);
        category.setDeleted(true);
        categoryRepository.delete(category);

        String key = CATEGORY_KEY_PREFIX + id;
        cacheService.delete(key);
        return true;
    }
}
