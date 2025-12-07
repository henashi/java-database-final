package com.project.code.Service;

import com.project.code.Model.Customer;
import com.project.code.Model.Inventory;
import com.project.code.Model.OrderDetails;
import com.project.code.Model.OrderItem;
import com.project.code.Model.PlaceOrderRequestDTO;
import com.project.code.Model.PurchaseProductDTO;
import com.project.code.Model.Store;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.OrderDetailsRepository;
import com.project.code.Repo.OrderItemRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Repo.StoreRepository;
import com.project.code.exception.StoreNotExistException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

// 1. **saveOrder Method**:
//    - Processes a customer's order, including saving the order details and associated items.
//    - Parameters: `PlaceOrderRequestDTO placeOrderRequest` (Request data for placing an order)
//    - Return Type: `void` (This method doesn't return anything, it just processes the order)
    public void saveOrder(PlaceOrderRequestDTO placeOrderRequest) throws StoreNotExistException{
        // 2. **Retrieve or Create the Customer**:
        //    - Check if the customer exists by their email using `findByEmail`.
        //    - If the customer exists, use the existing customer; otherwise, create and save a new customer using `customerRepository.save()`.
        Customer customer = customerRepository.findByEmail(placeOrderRequest.getCustomerEmail());
        if (customer == null) {
            customer = new Customer();
            customer.setEmail(placeOrderRequest.getCustomerEmail());
            customer.setName(placeOrderRequest.getCustomerName());
            customer.setPhone(placeOrderRequest.getCustomerPhone());
            customerRepository.save(customer);
        }
        // 3. **Retrieve the Store**:
        //    - Fetch the store by ID from `storeRepository`.
        //    - If the store doesn't exist, throw an exception. Use `storeRepository.findById()`.
        Optional<Store> storeOptional = storeRepository.findById(placeOrderRequest.getStoreId());
        if (storeOptional.isEmpty()) {
            throw new StoreNotExistException("Store doesn't exist");
        }
        Store store = storeOptional.get();
        // 4. **Create OrderDetails**:
        //    - Create a new `OrderDetails` object and set customer, store, total price, and the current timestamp.
        //    - Set the order date using `java.time.LocalDateTime.now()` and save the order with `orderDetailsRepository.save()`.
        OrderDetails orderDetails = new OrderDetails();
        orderDetails.setCustomer(customer);
        orderDetails.setStore(store);
        orderDetails.setTotalPrice(placeOrderRequest.getTotalPrice());
        orderDetails.setDate(LocalDateTime.now());
        orderDetailsRepository.save(orderDetails);
        orderDetails.setOrderItems(new ArrayList<>());
        // 5. **Create and Save OrderItems**:
        //    - For each product purchased,
        //          find the corresponding inventory,
        //          update stock levels,
        //          and save the changes using `inventoryRepository.save()`.
        //    - Create and save `OrderItem` for each product and associate it with the `OrderDetails` using `orderItemRepository.save()`.
        List<PurchaseProductDTO> purchaseProductList = placeOrderRequest.getPurchaseProduct();
        if (!CollectionUtils.isEmpty(purchaseProductList)) {
            purchaseProductList.forEach(purchaseProduct -> {
                Inventory inventory = inventoryRepository.findByProductIdandStoreId(purchaseProduct.getId(), placeOrderRequest.getStoreId());
                if (inventory == null) {
                    return;
                }
                inventory.setStockLevel(inventory.getStockLevel() - purchaseProduct.getQuantity());
                inventoryRepository.save(inventory);
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(orderDetails);
                orderItem.setProduct(inventory.getProduct());
                orderItem.setPrice(purchaseProduct.getPrice());
                orderItem.setQuantity(purchaseProduct.getQuantity());
                orderItemRepository.save(orderItem);
                orderDetails.getOrderItems().add(orderItem);
            });
        }
    }




   
}
