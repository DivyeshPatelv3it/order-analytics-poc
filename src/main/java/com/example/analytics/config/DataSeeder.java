package com.example.analytics.config;

import com.example.analytics.model.Customer;
import com.example.analytics.model.CustomerOrder;
import com.example.analytics.model.OrderItem;
import com.example.analytics.model.Product;
import com.example.analytics.repository.CustomerRepository;
import com.example.analytics.repository.OrderRepository;
import com.example.analytics.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final long RANDOM_SEED = 42L;
    private static final int CUSTOMER_COUNT = 800;
    private static final int PRODUCT_COUNT = 1000;
    private static final int ORDER_COUNT = 4000;

    private static final String[] FIRST_NAMES = {
            "Aarav", "Maria", "Liam", "Sofia", "Noah", "Emma", "Ravi", "Chen", "Fatima", "Lucas",
            "Olivia", "Mateo", "Aisha", "Hiro", "Ines", "Omar", "Priya", "Jonas", "Zoe", "Diego"};
    private static final String[] LAST_NAMES = {
            "Patel", "Garcia", "Smith", "Kim", "Silva", "Nguyen", "Brown", "Khan", "Rossi", "Muller",
            "Sato", "Ivanov", "Lopez", "Cohen", "Dubois", "Singh", "Jones", "Costa", "Novak", "Haddad"};
    private static final String[] COUNTRIES = {"IN", "US", "DE", "BR", "JP", "FR", "GB", "AU"};
    private static final String[] TIERS = {"STANDARD", "SILVER", "GOLD"};
    private static final String[] CATEGORIES = {
            "Electronics", "Home", "Garden", "Toys", "Sports", "Books", "Beauty", "Automotive"};
    private static final String[] ADJECTIVES = {
            "Compact", "Deluxe", "Eco", "Smart", "Classic", "Premium", "Portable", "Rugged", "Slim", "Turbo"};
    private static final String[] NOUNS = {
            "Lamp", "Speaker", "Backpack", "Kettle", "Drone", "Chair", "Mixer", "Camera", "Charger", "Router"};

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public DataSeeder(CustomerRepository customerRepository,
                      ProductRepository productRepository,
                      OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }
        Random random = new Random(RANDOM_SEED);
        List<Customer> customers = customerRepository.saveAll(buildCustomers(random));
        List<Product> products = productRepository.saveAll(buildProducts(random));
        orderRepository.saveAll(buildOrders(random, customers, products));
    }

    private List<Customer> buildCustomers(Random random) {
        List<Customer> customers = new ArrayList<>();
        for (int i = 0; i < CUSTOMER_COUNT; i++) {
            String first = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
            String last = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            customers.add(new Customer(
                    first + " " + last,
                    first.toLowerCase() + "." + last.toLowerCase() + i + "@example.com",
                    COUNTRIES[random.nextInt(COUNTRIES.length)],
                    TIERS[random.nextInt(TIERS.length)]));
        }
        return customers;
    }

    private List<Product> buildProducts(Random random) {
        List<Product> products = new ArrayList<>();
        for (int i = 0; i < PRODUCT_COUNT; i++) {
            String name = ADJECTIVES[i % ADJECTIVES.length] + " "
                    + NOUNS[(i / ADJECTIVES.length) % NOUNS.length] + " " + (i + 1);
            BigDecimal price = BigDecimal.valueOf(5 + random.nextInt(49500) / 100.0).setScale(2, java.math.RoundingMode.HALF_UP);
            products.add(new Product(
                    String.format("SKU-%05d", i + 1),
                    name,
                    CATEGORIES[random.nextInt(CATEGORIES.length)],
                    price,
                    10 + random.nextInt(490)));
        }
        return products;
    }

    private List<CustomerOrder> buildOrders(Random random, List<Customer> customers, List<Product> products) {
        List<Product> sellable = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            if (i % 7 != 0) {
                sellable.add(products.get(i));
            }
        }

        List<CustomerOrder> orders = new ArrayList<>();
        LocalDate startDate = LocalDate.of(2026, 1, 1);
        for (int i = 0; i < ORDER_COUNT; i++) {
            Customer customer = customers.get(random.nextInt(customers.size()));
            CustomerOrder order = new CustomerOrder(
                    customer,
                    startDate.plusDays(random.nextInt(365)),
                    pickStatus(random));
            int itemCount = 2 + random.nextInt(5);
            for (int j = 0; j < itemCount; j++) {
                Product product = sellable.get(random.nextInt(sellable.size()));
                order.addItem(new OrderItem(product, 1 + random.nextInt(5), product.getPrice()));
            }
            orders.add(order);
        }
        return orders;
    }

    private String pickStatus(Random random) {
        int roll = random.nextInt(100);
        if (roll < 10) {
            return "NEW";
        }
        if (roll < 30) {
            return "PAID";
        }
        if (roll < 55) {
            return "SHIPPED";
        }
        if (roll < 92) {
            return "DELIVERED";
        }
        return "CANCELLED";
    }
}
