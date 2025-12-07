package com.project.code.Controller;

import ch.qos.logback.core.util.StringUtil;
import com.project.code.Model.CombinedRequest;
import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
// 1. Set Up the Controller Class:
//    - Annotate the class with `@RestController` to indicate that this is a REST controller, which handles HTTP requests and responses.
//    - Use `@RequestMapping("/inventory")` to set the base URL path for all methods in this controller. All endpoints related to inventory will be prefixed with `/inventory`.

// 2. Autowired Dependencies:
//    - Autowire necessary repositories and services:
//      - `ProductRepository` will be used to interact with product data (i.e., finding, updating products).
//      - `InventoryRepository` will handle CRUD operations related to the inventory.
//      - `ServiceClass` will help with the validation logic (e.g., validating product IDs and inventory data).
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

// 3. Define the `updateInventory` Method:
//    - This method handles HTTP PUT requests to update inventory for a product.
//    - It takes a `CombinedRequest` (containing `Product` and `Inventory`) in the request body.
//    - The product ID is validated, and if valid, the inventory is updated in the database.
//    - If the inventory exists, update it and return a success message. If not, return a message indicating no data available.
    @PutMapping("/updateInventory")
    public String updateInventory(@RequestBody CombinedRequest combinedRequest) {
        if (!serviceClass.validateProductId(combinedRequest.getProduct().getId())) {
            return "Product id invalid";
        }
        if (serviceClass.validateInventory(combinedRequest.getInventory())) {
            inventoryRepository.save(combinedRequest.getInventory());
            return "Inventory updated successfully!";
        }
        return "Inventory is not exist!";
    }
// 4. Define the `saveInventory` Method:
//    - This method handles HTTP POST requests to save a new inventory entry.
//    - It accepts an `Inventory` object in the request body.
//    - It first validates whether the inventory already exists.
//    If it exists, it returns a message stating so.
//    If it doesn’t exist, it saves the inventory and returns a success message.
    @PostMapping("/saveInventory")
    public String saveInventory(@RequestBody Inventory inventory) {
        if (serviceClass.validateInventory(inventory)) {
            return "Inventory is already exist!";
        }
        inventoryRepository.save(inventory);
        return "Inventory save successfully";
    }

// 5. Define the `getAllProducts` Method:
//    - This method handles HTTP GET requests to retrieve products for a specific store.
//    - It uses the `storeId` as a path variable and fetches the list of products from the database for the given store.
//    - The products are returned in a `Map` with the key `"products"`.
    @GetMapping("/getAllProducts/{storeId}")
    public Map<String, Object> getAllProducts(@PathVariable Long storeId) {
        if (storeId == null) {
            return Collections.singletonMap("message", "Store id can not be null");
        }
        List<Product> productList = serviceClass.findProductByStoreId(storeId);
        return Collections.singletonMap("products", productList);
    }

// 6. Define the `getProductName` Method:
//    - This method handles HTTP GET requests to filter products by category and name.
//    - If either the category or name is `"null"`, adjust the filtering logic accordingly.
//    - Return the filtered products in the response with the key `"product"`.
    @GetMapping("/filter/{category}/{name}/{storeId}")
    public Map<String, Object> getProductName(@PathVariable(required = false) String category, @PathVariable(required = false) String name, @PathVariable(required = false) Long storeId) {
        if (StringUtil.isNullOrEmpty(category) && StringUtil.isNullOrEmpty(name)) {
            return Collections.singletonMap("message", "Category and name can not be null together");
        }
        List<Product> productList;
        if (StringUtil.notNullNorEmpty(category)) {
            productList = productRepository.findByCategory(category);
            if (StringUtil.notNullNorEmpty(name)) {
                productList = productList.stream().filter(product -> product.getName().contains(name)).toList();
            }
        }
        else {
            productList = productRepository.findByNameLike(storeId, name);
            if (CollectionUtils.isEmpty(productList)) {
                return Collections.singletonMap("message", "Category is null, product find by name is also null");
            }
        }
        return Collections.singletonMap("product", productList);
    }
// 7. Define the `searchProduct` Method:
//    - This method handles HTTP GET requests to search for products by name within a specific store.
//    - It uses `name` and `storeId` as parameters and searches for products that match the `name` in the specified store.
//    - The search results are returned in the response with the key `"product"`.
    @GetMapping("/searchProduct")
    public Map<String, Object> searchProduct(@RequestParam Long storeId, @RequestParam String name) {
        List<Product> productList = serviceClass.findProductByStoreId(storeId);
        if (!CollectionUtils.isEmpty(productList)) {
            productList = productList.stream().filter(product -> product.getName().equalsIgnoreCase(name)).toList();
        }
        return Collections.singletonMap("product", productList);
    }

// 8. Define the `removeProduct` Method:
//    - This method handles HTTP DELETE requests to delete a product by its ID.
//    - It first validates if the product exists. If it does, it deletes the product from the `ProductRepository` and also removes the related inventory entry from the `InventoryRepository`.
//    - Returns a success message with the key `"message"` indicating successful deletion.
    @GetMapping("/removeProduct")
    public Map<String, Object> removeProduct(@RequestParam Long productId) {
        if (productId == null) {
            return Collections.singletonMap("message", "Product id can not be null");
        }
        if (serviceClass.validateProductId(productId)) {
            return Collections.singletonMap("message", "Product id invalid");
        }

        productRepository.deleteById(productId);
        return Collections.singletonMap("message", "Product success");
    }

// 9. Define the `validateQuantity` Method:
//    - This method handles HTTP GET requests
//      to validate if a specified quantity of a product is available
//      in stock for a given store.
//    - It checks the inventory for the product in the specified store and compares it to the requested quantity.
//    - If sufficient stock is available, return `true`; otherwise, return `false`.
    @GetMapping("/validate/{quantity}/{storeId}/{productId}")
    public Boolean validateQuantity(@PathVariable Long storeId, @PathVariable Long productId, @PathVariable Integer quantity) {
        List<Inventory> inventoryList = inventoryRepository.findByStore_Id(storeId);

        if (CollectionUtils.isEmpty(inventoryList)) {
            return false;
        }
        Optional<Inventory> inventoryOptional = inventoryList.stream().filter(inventory -> productId.equals(inventory.getProduct().getId())).findFirst();
        if (inventoryOptional.isEmpty()) {
            return false;
        }
        Inventory inventory = inventoryOptional.get();

        return inventory.getStockLevel() > quantity;
    }
}
