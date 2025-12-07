package com.project.code.Controller;

import ch.qos.logback.core.util.StringUtil;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@RestController
@RequestMapping("/product")
public class ProductController {

    Logger logger = LoggerFactory.getLogger(ProductController.class);
// 1. Set Up the Controller Class:
//    - Annotate the class with `@RestController` to designate it as a REST controller for handling HTTP requests.
//    - Map the class to the `/product` URL using `@RequestMapping("/product")`.

// 2. Autowired Dependencies:
//    - Inject the following dependencies via `@Autowired`:
//        - `ProductRepository` for CRUD operations on products.
//        - `ServiceClass` for product validation and business logic.
//        - `InventoryRepository` for managing the inventory linked to products.
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

// 3. Define the `addProduct` Method:
//    - Annotate with `@PostMapping` to handle POST requests for adding a new product.
//    - Accept `Product` object in the request body.
//    - Validate product existence using `validateProduct()` in `ServiceClass`.
//    - Save the valid product using `save()` method of `ProductRepository`.
//    - Catch exceptions (e.g., `DataIntegrityViolationException`)
//          and return appropriate error message.
    @PostMapping("/addProduct")
    public String addProduct(@RequestBody Product product) {
        String message = "Success add product: " + product.getName();
        if (serviceClass.validateProduct(product)) {
            message = "Product is already exist";
            logger.warn(message);
            return message;
        }
        try {
            productRepository.save(product);
        }
        catch (DataIntegrityViolationException e) {
            message = "Product update fail";
            logger.error(message);
            return message;
        }
        logger.info(message);
        return message;
    }

// 4. Define the `getProductbyId` Method:
//    - Annotate with `@GetMapping("/product/{id}")` to handle GET requests for retrieving a product by ID.
//    - Accept product ID via `@PathVariable`.
//    - Use `findById(id)` method from `ProductRepository` to fetch the product.
//    - Return the product in a `Map<String, Object>` with key `products`.
    @GetMapping("/product/{id}")
    public ResponseEntity<Map<String, Object>> getProductbyId(@PathVariable Long id) {
        Optional<Product> productOptional = productRepository.findById(id);
        if (productOptional.isPresent()) {
            return ResponseEntity.ok(Collections.singletonMap("product", productOptional.orElseGet(Product::new)));
        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("product", productOptional.orElseGet(Product::new)));
        }
    }

 // 5. Define the `updateProduct` Method:
//    - Annotate with `@PutMapping` to handle PUT requests for updating an existing product.
//    - Accept updated `Product` object in the request body.
//    - Use `save()` method from `ProductRepository` to update the product.
//    - Return a success message with key `message` after updating the product.
    @PutMapping("/updateProduct")
    public Map<String, Object> updateProduct(@RequestBody Product product) {
        if (serviceClass.validateProductId(product.getId())) {
            productRepository.save(product);
            return Collections.singletonMap("message", "success");
        }
        return Collections.singletonMap("message", "Invalid product");
    }

// 6. Define the `filterbyCategoryProduct` Method:
//    - Annotate with `@GetMapping("/category/{name}/{category}")` to handle GET requests
//      for filtering products by `name` and `category`.
//    - Use conditional filtering logic if `name` or `category` is `"null"`.
//    - Fetch products based on category using methods like `findByCategory()` or `findProductBySubNameAndCategory()`.
//    - Return filtered products in a `Map<String, Object>` with key `products`.
    @GetMapping("/category/{name}/{category}")
    public Map<String, Object> filterByCategoryProduct(@PathVariable String name, @PathVariable String category) {
        if (StringUtil.isNullOrEmpty(category) && StringUtil.notNullNorEmpty(name)) {
            return Collections.singletonMap("message", "Invalid params");
        }
        List<Product> productList;
        if (StringUtil.notNullNorEmpty(category)) {
            productList  = productRepository.findByCategory(category);
            if (StringUtil.notNullNorEmpty(name) && !CollectionUtils.isEmpty(productList)) {
                productList = productList.stream().filter(product -> product.getName().equals(name)).toList();
            }
        } else {
            productList  = Collections.singletonList(productRepository.findByName(name));
        }
        return Collections.singletonMap("products", productList);
    }

 // 7. Define the `listProduct` Method:
//    - Annotate with `@GetMapping` to handle GET requests to fetch all products.
//    - Fetch all products using `findAll()` method from `ProductRepository`.
//    - Return all products in a `Map<String, Object>` with key `products`.
    @GetMapping("/listProduct")
    public Map<String, Object> listProduct() {
        return Collections.singletonMap("products", productRepository.findAll());
    }

// 8. Define the `getProductbyCategoryAndStoreId` Method:
//    - Annotate with `@GetMapping("filter/{category}/{storeid}")` to filter products by `category` and `storeId`.
//    - Use `findProductByCategory()` method from `ProductRepository` to retrieve products.
//    - Return filtered products in a `Map<String, Object>` with key `product`.
    @GetMapping("/filter/{category}/{storeId}")
    public Map<String, Object> getProductbyCategoryAndStoreId(@PathVariable String category, @PathVariable Long storeId) {
        List<Product> productList = productRepository.findByCategory(category);
        List<Product> productListByStoreId = serviceClass.findProductByStoreId(storeId);
        productList.retainAll(productListByStoreId);
        return Collections.singletonMap("product", productList);
    }

// 9. Define the `deleteProduct` Method:
//    - Annotate with `@DeleteMapping("/{id}")` to handle DELETE requests for removing a product by its ID.
//    - Validate product existence using `ValidateProductId()` in `ServiceClass`.
//    - Remove product from `Inventory` first using `deleteByProductId(id)` in `InventoryRepository`.
//    - Remove product from `Product` using `deleteById(id)` in `ProductRepository`.
//    - Return a success message with key `message` indicating product deletion.
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable Long id) {
        if (serviceClass.validateProductId(id)) {
            try {
                inventoryRepository.deleteByProductId(id);
                productRepository.deleteById(id);
                return ResponseEntity.ok(Collections.singletonMap("message", "success"));
            }
            catch (RuntimeException e) {
                e.printStackTrace();
                return ResponseEntity.internalServerError().body(Collections.singletonMap("message", e.getMessage()));
            }
        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Invalid id"));
        }
    }

 // 10. Define the `searchProduct` Method:
//    - Annotate with `@GetMapping("/searchProduct/{name}")` to search for products by `name`.
//    - Use `findProductBySubName()` method from `ProductRepository` to search products by name.
//    - Return search results in a `Map<String, Object>` with key `products`.
    @GetMapping("/searchProduct/{name}")
    public Map<String, Object> searchProduct(@PathVariable String name) {
        List<Product> productList = productRepository.findProductBySubName(name);
        return Collections.singletonMap("products", productList);
    }

  
    
}
