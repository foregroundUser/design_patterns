package designPatterns.structural.decorator.order;

public class Main {
    public static void main(String[] args) {
        Order basic = new BasicOrder("Telefon", 5_000_000);
        print(basic);

        Order gift = new GiftWrapDecorator(new BasicOrder("Soat", 1_200_000));
        print(gift);

        Order express = new ExpressDeliveryDecorator(new BasicOrder("Noutbuk", 9_000_000));
        print(express);

        Order full = new ExpressDeliveryDecorator(
                new GiftWrapDecorator(
                        new BasicOrder("Telefon", 5_000_000)));
        print(full);

        Order order = new BasicOrder("Atir", 800_000);
        order = new GiftWrapDecorator(order);
        order = new GiftWrapDecorator(order);
        order = new ExpressDeliveryDecorator(order);
        print(order);
    }

    static void print(Order order) {
        System.out.println(order.getDescription());
        System.out.printf("  Jami: %,.0f so'm%n%n", order.getPrice());
    }
}
