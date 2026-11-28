package designPatterns.structural.decorator.order;

public class GiftWrapDecorator extends OrderDecorator {
    private static final double GIFT_WRAP_PRICE = 30_000;

    public GiftWrapDecorator(Order order) {
        super(order);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + sovg'a qadoqlash";
    }

    @Override
    public double getPrice() {
        return super.getPrice() + GIFT_WRAP_PRICE;
    }
}
