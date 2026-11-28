package designPatterns.structural.decorator.order;

public class ExpressDeliveryDecorator extends OrderDecorator {
    private static final double EXPRESS_DELIVERY_PRICE = 50_000;

    public ExpressDeliveryDecorator(Order order) {
        super(order);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + tezkor yetkazib berish";
    }

    @Override
    public double getPrice() {
        return super.getPrice() + EXPRESS_DELIVERY_PRICE;
    }
}
