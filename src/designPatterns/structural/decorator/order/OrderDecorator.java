package designPatterns.structural.decorator.order;

public abstract class OrderDecorator implements Order {
    private final Order order;

    protected OrderDecorator(Order order) {
        this.order = order;
    }

    @Override
    public String getDescription() {
        return order.getDescription();
    }

    @Override
    public double getPrice() {
        return order.getPrice();
    }
}
