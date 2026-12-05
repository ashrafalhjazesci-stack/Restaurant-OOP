package com.restaurant.model;

import java.time.format.DateTimeFormatter;

/** الإيصال الذي يُنشأ بعد نجاح الدفع. */
public class Receipt implements Printable {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Payment payment;

    public Receipt(Payment payment) { this.payment = payment; }

    public Payment getPayment() { return payment; }

    @Override
    public String print() {
        Order order = payment.getOrder();
        String line = "-".repeat(40) + "\n";
        StringBuilder sb = new StringBuilder();
        sb.append("مطعم - إيصال دفع\n").append(line);
        sb.append("رقم الطلب: ").append(order.getId()).append("\n");
        sb.append("التاريخ: ").append(payment.getPaymentDate().format(FMT)).append("\n");
        sb.append("الموظف: ").append(order.getEmployee().getFullName()).append("\n");
        sb.append(line);
        for (OrderItem item : order.getItems()) {
            sb.append(String.format("%s  ×%d  =  %.2f د.ل%n",
                    item.getMenuItem().getDisplayName(), item.getQuantity(), item.getSubtotal()));
        }
        sb.append(line);
        sb.append(String.format("الإجمالي: %.2f د.ل%n", order.getTotal()));
        sb.append("طريقة الدفع: ").append(payment.getMethod()).append("\n");
        sb.append(String.format("المدفوع: %.2f د.ل%n", payment.getAmountPaid()));
        sb.append(String.format("الباقي: %.2f د.ل%n", payment.getChange()));
        sb.append(line).append("شكراً لزيارتكم!\n");
        return sb.toString();
    }
}
