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

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderService orderService;
    Logger logger = LoggerFactory.getLogger(StoreController.class);

    /**
    * @param store The new store content
    * @return Return a success message in a `Map<String, String>` with the key `message` containing store creation confirmation.
    */
    @PostMapping("/addStore")
    public Map<String, Object> addStore(@RequestBody Store store) {
       try{
           storeRepository.save(store);
           // If everything goes well, return a success message
           return Collections.singletonMap("message", "success");
       }
       catch (Exception e) {
           // If an exception occurs, print the stack trace and return a message to front end
           logger.error("Fail to save store" + e.getMessage());
           e.printStackTrace();
           return Collections.singletonMap("message", "Fail to save store");
       }
    }

    /**
     * Check if a store exists by its `storeId`
     * @param storeId the id of store
     * @return if a store exists by its `storeId`
     */
     @GetMapping("/exists/{storeId}")
     public ResponseEntity<Boolean> checkStoreExists(@PathVariable Long storeId) {
         boolean exists = storeRepository.findById(storeId).isPresent();
         if (exists) {
             return ResponseEntity.ok(true);
         } else {
             return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
         }
     }

    /**
     * Place orders in the DTO object
     * @param placeOrderRequest Customer and order product info
     * @return Order place result
     */
    @PostMapping("/placeOrder")
    public ResponseEntity<Map<String, Object>> placeOrder(@RequestBody PlaceOrderRequestDTO placeOrderRequest) {
        try {
            orderService.saveOrder(placeOrderRequest);
            // If everything goes well, return a success message
            return ResponseEntity.ok(Collections.singletonMap("message", "Order placed successfully"));
        }
        catch (StoreNotExistException e) {
            // If an exception occurs, print the stack trace and return a message to front end
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("Error", e.getMessage()));
        }
    }
   
}
