package com.project.code.Controller;

import com.project.code.Model.PlaceOrderRequestDTO;
import com.project.code.Model.Store;
import com.project.code.Repo.StoreRepository;
import com.project.code.Service.OrderService;
import com.project.code.exception.StoreNotExistException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/store")
public class StoreController {

// 1. Set Up the Controller Class:
//    - Annotate the class with `@RestController` to designate it as a REST controller for handling HTTP requests.
//    - Map the class to the `/store` URL using `@RequestMapping("/store")`.


 // 2. Autowired Dependencies:
//    - Inject the following dependencies via `@Autowired`:
//        - `StoreRepository` for managing store data.
//        - `OrderService` for handling order-related functionality.
    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderService orderService;
    Logger logger = LoggerFactory.getLogger(StoreController.class);
 // 3. Define the `addStore` Method:
//    - Annotate with `@PostMapping` to create an endpoint for adding a new store.
//    - Accept `Store` object in the request body.
//    - Return a success message in a `Map<String, String>` with the key `message` containing store creation confirmation.
    @PostMapping("/addStore")
    public Map<String, Object> addStore(@RequestBody Store store) {
       try{
           storeRepository.save(store);
       }
       catch (Exception e) {
           logger.error("Fail to save store" + e.getMessage());
           e.printStackTrace();
           return Collections.singletonMap("message", "Fail to save store");
       }
       return Collections.singletonMap("message", "success");
    }
 // 4. Define the `validateStore` Method:
//    - Annotate with `@GetMapping("validate/{storeId}")`
//      to check if a store exists by its `storeId`.
//    - Return a **boolean** indicating if the store exists.
 @GetMapping("/exists/{storeId}")
 public ResponseEntity<Boolean> checkStoreExists(@PathVariable Long storeId) {
     boolean exists = storeRepository.findById(storeId).isPresent();
     if (exists) {
         return ResponseEntity.ok(true);
     } else {
         return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
     }
 }
 // 5. Define the `placeOrder` Method:
//    - Annotate with `@PostMapping("/placeOrder")` to handle order placement.
//    - Accept `PlaceOrderRequestDTO` in the request body.
//    - Return a success message with key `message` if the order is successfully placed.
//    - Return an error message with key `Error` if there is an issue processing the order.
    @PostMapping("/placeOrder")
    public ResponseEntity<Map<String, Object>> placeOrder(@RequestBody PlaceOrderRequestDTO placeOrderRequest) {
        try {
            orderService.saveOrder(placeOrderRequest);
            return ResponseEntity.ok(Collections.singletonMap("message", "Order placed successfully"));
        }
        catch (StoreNotExistException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("Error", e.getMessage()));
        }
    }

   
}
