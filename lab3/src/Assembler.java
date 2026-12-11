public final class Assembler extends Staff {

    public Assembler(String name) {
        super(name);
    }

    @Override
    public String role() {
        return "сборщик";
    }
    
    public long pack(Order order) {
        if (order.getAssembler() != this) {
            throw new IllegalStateException(
                    "заказ №" + order.getNumber() + " закреплён не за этим сборщиком");
        }
        if (order.getState() != Order.State.PLACED) {
            throw new IllegalStateException("собирать можно только новый заказ");
        }
        if (!isOnDuty()) {
            throw new IllegalStateException("сборщик " + getName() + " не на смене");
        }

        hold(order);
        long duration = 45L * order.lineCount();
        Time.advance(duration);
        order.setState(Order.State.PACKED);
        release();
        return duration;
    }
}
