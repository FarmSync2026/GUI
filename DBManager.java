package Gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBManager {
    private List<Product> products = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();
    private List<GroupPurchase> groupPurchases = new ArrayList<>();

    private final Map<Integer, RefundRequest> refundRequests = new HashMap<>();
    private final Map<Integer, Order> orderMap = new HashMap<>();
    private final Map<Integer, UserProfile> users = new HashMap<>();

    public DBManager() {
        products.add(new Product("P1", "Βιολογικές Ντομάτες", 50, 3.50, "1-10: 3.5€", true, 4.8, "delivery", 12.0));
        orders.add(new Order(5005, 1, "Φράουλες Μανωλάδας", 45.0));
        groupPurchases.add(new GroupPurchase("GP001", "Πατάτες Νάξου", 500, 320, "Αθήνα"));
        users.put(1, new UserProfile(1, "Γιάννης Παπαδόπουλος", "giannis@email.com", "CUSTOMER"));
        orderMap.put(5005, new Order(5005, 1, "Φράουλες Μανωλάδας", 45.0));
    }
    public List<Product> readProducts() { return products; }
    public boolean validateProductDetails(Product p) { return p.getQuantity() >= 0; }
    public boolean checkPricingRules(Product p) { return p.getPricingRules() != null; }
    public void saveProduct(Product p) { products.add(p); }

    public List<Order> queryOrders() { return orders; }
    public boolean checkQuantity() { return true; }
    public void reduceQuantity() { System.out.println("[DBManager] Το απόθεμα μειώθηκε."); }
    public void validateOrderDetails() { System.out.println("[DBManager] Η παραγγελία επικυρώθηκε."); }
    public List<Product> searchProducts(String keyword) { return products; }

    public boolean checkAvailability(Product p, int qty) { return p.getQuantity() >= qty; }
    public void reserveStock(Product p, int qty) { p.setQuantity(p.getQuantity() - qty); }
    public void storeRecurringOrder(Object ro) { System.out.println("[DBManager] Η συνδρομή αποθηκεύτηκε."); }

    public void findAvailableProducers() { System.out.println("[DBManager] Αναζήτηση παραγωγών..."); }
    public void sendRequestToProducers() { System.out.println("[DBManager] Το αίτημα εστάλη στους παραγωγούς."); }

    public List<GroupPurchase> findGroupPurchasesByLocation(String location) { return groupPurchases; }
    public boolean validateQuantity(double qty) { return qty > 0; }
    public void registerUserToGroupPurchase(Object u, GroupPurchase gp, double qty) {
        gp.setCurrentQuantity(gp.getCurrentQuantity() + qty);
    }
    public void lockOrders(Object o) { System.out.println("[DBManager] Παραγγελίες κλειδώθηκαν για διανομή."); }
    public boolean checkQRCode(String code) { return true; }

    public void saveRefundRequest(RefundRequest request) {
        refundRequests.put(request.getRefundId(), request);
    }
    public List<RefundRequest> getAllRefundRequests() {
        return new ArrayList<>(refundRequests.values());
    }
    public Order getOrder(int orderId) {
        return orderMap.get(orderId);
    }
    public UserProfile getUserProfile(int userId) {
        return users.get(userId);
    }
    public void updateRefundStatus(int refundId, RefundStatus status) {
        RefundRequest req = refundRequests.get(refundId);
        if (req != null) req.setStatus(status);
    }
    public void addOrder(Order order) {
        orders.add(order);
        System.out.println("[DBManager] Νέα παραγγελία προστέθηκε: ID " + order.getOrderId());
    }
}